package pro.celikom.a1exitwitness;

// Recovery 24025559: exact owner-tested 24025557 status resolver behavior; audio hooks untouched.

import java.text.Normalizer;
import java.util.LinkedHashSet;
import java.util.Objects;

/**
 * Window-only status observer for the song ALREADY selected by CELIKOM.
 * No music hooks, FileInfo, audio source changes, or second song detector.
 */
final class NativeWindowSongPresence {
    interface Reply { void done(String status,String error); }
    interface MetadataReply { void done(String publisherId,String status,String error); }
    interface Provider {
        void query(String publisherTrackId,Reply reply);
        /** Optional status-catalogue-only lookup; older provider tests remain valid. */
        default void resolve(String title,String artist,String album,long durationMs,
                MetadataReply reply) {
            reply.done(null,null,"identity_pending");
        }
    }

    static final class View {
        final String status;
        final boolean refreshing;
        final String error;

        View(String status,boolean refreshing,String error) {
            this.status=status;this.refreshing=refreshing;this.error=error;
        }

        String label(boolean signedIn) {
            if(!signedIn)return "Войдите, чтобы проверить версию песни CELIKOM";
            if(refreshing||"checking".equals(status))
                return "Проверяем наличие версии CELIKOM…";
            if("approved".equals(status))
                return "Версия песни CELIKOM доступна для подмены";
            if("pending".equals(status))
                return "Версия песни CELIKOM на проверке";
            if("none".equals(status))
                return "Версия песни CELIKOM ещё не загружена";
            if("login_required".equals(error))
                return "Войдите, чтобы проверить версию песни CELIKOM";
            if("http_404".equals(error))
                return "Сервер CELIKOM не поддерживает проверку версии. Обратитесь в поддержку.";
            if("http_429".equals(error))
                return "Проверка версии временно ограничена. Повторите позже.";
            if("http_5xx".equals(error))
                return "Сервер CELIKOM временно недоступен. Повторите проверку.";
            // A successful metadata lookup with no unique catalogue row is NOT
            // a network failure and NOT a verified NONE. Never imply that the
            // replacement definitely does not exist when identity is unproven.
            if("not_indexed".equalsIgnoreCase(error))
                return "Песня пока не найдена в каталоге CELIKOM";
            return "Не удалось проверить версию песни CELIKOM";
        }
    }

    // Verified STATUS evidence only; never used for owner permissions or audio.
    // Keep a small, short-lived, process-local cache across popup instances.
    private static final long VERIFIED_STATUS_TTL_MS=600_000L;
    private static final int VERIFIED_STATUS_MAX=24;
    private static final Object VERIFIED_LOCK=new Object();
    private static final java.util.LinkedHashMap<String,Verified> VERIFIED =
        new java.util.LinkedHashMap<String,Verified>(32,0.75f,true);
    private static final class Verified {
        final String status,metadataId,fallbackId;
        final boolean pending;
        final long atMs;
        Verified(String status,String metadataId,String fallbackId,
                boolean pending,long atMs) {
            this.status=status;this.metadataId=metadataId;
            this.fallbackId=fallbackId;this.pending=pending;this.atMs=atMs;
        }
    }
    private static String keyPart(String value) {
        String v=value==null?"":value;
        return v.length()+":"+v;
    }
    private static String verifiedKey(String scope,String id,String exact,long revision,
            String title,String artist,String album,long duration) {
        if(scope==null||scope.isEmpty()||id==null)return null;
        // Status is about a stable catalogue identity, not a transient
        // MediaSession revision. Pause, screen-off and session reattachment may
        // change revision without changing this exact title/edition/ID tuple.
        // Every live callback is still gated by generation and current revision.
        return keyPart(scope)+keyPart(id)+keyPart(exact)
            +keyPart(title)+keyPart(artist)+keyPart(album)+":"+duration;
    }
    private static Verified cached(String key) {
        if(key==null)return null;
        synchronized(VERIFIED_LOCK) {
            Verified old=VERIFIED.get(key);
            if(old==null)return null;
            long age=System.currentTimeMillis()-old.atMs;
            if(age<0||age>VERIFIED_STATUS_TTL_MS) {
                VERIFIED.remove(key);return null;
            }
            return old;
        }
    }
    private void rememberVerifiedLocked() {
        if(cacheKey==null||view.refreshing||!valid(view.status)
                ||exactTrackId==null&&metadataTrackId==null
                    &&currentTrackFallbackId==null)return;
        Verified entry=new Verified(view.status,metadataTrackId,
            currentTrackFallbackId,localPending,System.currentTimeMillis());
        synchronized(VERIFIED_LOCK) {
            VERIFIED.put(cacheKey,entry);
            while(VERIFIED.size()>VERIFIED_STATUS_MAX)
                VERIFIED.remove(VERIFIED.keySet().iterator().next());
        }
    }

    private final Provider provider;
    private final Runnable changed;
    private String cacheScope,cacheKey;
    private String songId,exactTrackId,metadataTrackId,currentTrackFallbackId;
    private String title="",artist="",album="";
    private long durationMs,revision=-1L,ownerEpoch=-1L,generation;
    private boolean signedIn,closed,localPending;
    private View view=new View("unknown",false,"identity_pending");

    NativeWindowSongPresence(Provider provider,Runnable changed) {
        this.provider=Objects.requireNonNull(provider);
        this.changed=Objects.requireNonNull(changed);
    }

    /** Legacy exact-Publisher call; cannot guess a song from labels. */
    boolean observe(String displayedId,String publisherId,long revision,long ownerEpoch,
            boolean signedIn) {
        return observe(displayedId,publisherId,revision,ownerEpoch,signedIn,"","","",0L);
    }

    /** Observes only already-displayed metadata. Never changes the song itself. */
    boolean observe(String displayedId,String publisherId,long revision,long ownerEpoch,
            boolean signedIn,String title,String artist,String album,long durationMs) {
        return observe(displayedId,publisherId,revision,ownerEpoch,signedIn,
            title,artist,album,durationMs,null);
    }

    /** Session-scoped reuse of verified catalogue results; never an audio grant. */
    boolean observe(String displayedId,String publisherId,long revision,long ownerEpoch,
            boolean signedIn,String title,String artist,String album,long durationMs,
            String accountScope) {
        // Keep the exact source-bound Publisher ID as the first choice.
        // Otherwise resolve the already-displayed metadata against the catalogue;
        // only a definitive NOT_INDEXED result may fall back to the current Yandex ID.
        String id=displayedId==null?null:displayedId.trim();
        if(id!=null&&id.isEmpty())id=null;
        String exact=NativeYandexTrackLink.trackId(publisherId);
        String nextTitle=title==null?"":title.trim();
        String nextArtist=artist==null?"":artist.trim();
        String nextAlbum=album==null?"":album.trim();
        final long request;
        boolean exactQuery=false,metadataQuery=false;
        final boolean cacheHit;
        synchronized(this) {
            if(closed)return false;
            boolean sameIdentity=Objects.equals(songId,id)
                &&Objects.equals(exactTrackId,exact)&&this.revision==revision
                &&this.signedIn==signedIn
                &&Objects.equals(this.cacheScope,accountScope)
                &&Objects.equals(this.title,nextTitle)
                &&Objects.equals(this.artist,nextArtist)
                &&Objects.equals(this.album,nextAlbum)
                &&this.durationMs==durationMs;
            if(sameIdentity && (this.ownerEpoch==ownerEpoch || accountScope!=null)) {
                // A manual Start/Stop changes ownerEpoch, not catalogue truth.
                // The latest ownerEpoch still governs all CTA/action checks.
                this.ownerEpoch=ownerEpoch;
                return false;
            }
            songId=id;exactTrackId=exact;metadataTrackId=null;
            this.title=nextTitle;this.artist=nextArtist;this.album=nextAlbum;
            this.durationMs=durationMs;this.revision=revision;
            this.ownerEpoch=ownerEpoch;this.signedIn=signedIn;
            this.cacheScope=accountScope;
            this.cacheKey=signedIn?verifiedKey(accountScope,id,exact,
                revision,nextTitle,nextArtist,nextAlbum,durationMs):null;
            localPending=false;
            currentTrackFallbackId=null;
            request=++generation;
            Verified existing=cached(cacheKey);
            cacheHit=existing!=null;
            if(cacheHit) {
                metadataTrackId=existing.metadataId;
                currentTrackFallbackId=existing.fallbackId;
                localPending=existing.pending;
                view=new View(existing.status,false,"");
            } else {
                exactQuery=id!=null&&signedIn&&exact!=null;
                metadataQuery=id!=null&&signedIn&&exact==null&&canResolveMetadata();
                view=initialView(id,signedIn,exactQuery||metadataQuery,localPending);
            }
        }
        changed.run();
        if(!cacheHit) {
            if(exactQuery)query(request,exact);
            else if(metadataQuery)resolve(request,nextTitle,nextArtist,nextAlbum,durationMs);
        }
        return true;
    }

    private boolean canResolveMetadata() {
        return !title.isEmpty()&&!artist.isEmpty()&&durationMs>=1000L
            &&durationMs<=86400000L&&title.length()<=240&&artist.length()<=240
            &&album.length()<=240;
    }

    /** Refreshes status only; never invokes playback/FileInfo. */
    void refresh() {
        final long request,metadataDuration;
        final String publisherId,t,a,al;
        final boolean exactQuery,metadataQuery;
        synchronized(this) {
            if(closed)return;
            request=++generation;
            // A previous numeric fallback proves only status for that numeric ID,
            // not that it still names the current edition. Always retry metadata
            // first on refresh so newly catalogued aliases can replace it.
            publisherId=exactTrackId;
            currentTrackFallbackId=null;
            t=title;a=artist;al=album;metadataDuration=durationMs;
            exactQuery=songId!=null&&signedIn&&publisherId!=null;
            metadataQuery=songId!=null&&signedIn&&publisherId==null&&canResolveMetadata();
            metadataTrackId=null;
            view=initialView(songId,signedIn,exactQuery||metadataQuery,localPending);
        }
        changed.run();
        if(exactQuery)query(request,publisherId);
        else if(metadataQuery)resolve(request,t,a,al,metadataDuration);
    }

    private static View initialView(String id,boolean signed,boolean canQuery,
            boolean localPending) {
        if(id==null)return new View("unknown",false,"invalid_track");
        if(!signed)return new View("unknown",false,"login_required");
        if(localPending)return new View("pending",false,"");
        return canQuery?new View("checking",true,"")
            :new View("unknown",false,"identity_pending");
    }

    synchronized View view() {return view;}

    /** Read-only status request generation, for stale-result diagnostics. */
    synchronized long generation() {return generation;}

    synchronized boolean matches(String id,long revision,long ownerEpoch) {
        return !closed&&Objects.equals(songId,id==null?null:id.trim())
            &&this.revision==revision&&this.ownerEpoch==ownerEpoch;
    }

    /** Exact Publisher, metadata-resolved, or NOT_INDEXED current-song ID for status/actions; never audio. */
    synchronized String publisherForStatus(String displayedId,long revision,long ownerEpoch) {
        if(!matches(displayedId,revision,ownerEpoch))return null;
        return exactTrackId!=null?exactTrackId:
            metadataTrackId!=null?metadataTrackId:currentTrackFallbackId;
    }

    synchronized boolean matchesPublisher(String displayedId,String publisherId,
            long revision,long ownerEpoch) {
        return publisherId!=null&&Objects.equals(
            publisherForStatus(displayedId,revision,ownerEpoch),
            NativeYandexTrackLink.trackId(publisherId));
    }

    /** Keep a successful submission pending until newer proof exists. */
    void markPending(String id,long revision,long ownerEpoch) {
        boolean notify=false;
        synchronized(this) {
            if(matches(id,revision,ownerEpoch)&&signedIn
                    &&publisherForStatus(id,revision,ownerEpoch)!=null
                    &&!"approved".equals(view.status)) {
                ++generation;localPending=true;
                view=new View("pending",false,"");
                rememberVerifiedLocked();
                notify=true;
            }
        }
        if(notify)changed.run();
    }

    synchronized void close() {
        closed=true;++generation;
    }

    private void query(long request,String publisherId) {
        try {
            provider.query(publisherId,(status,error)->applyExact(request,status,error));
        }catch(RuntimeException failure) {
            applyExact(request,null,"network_or_response_error");
        }
    }

    private void resolve(long request,String title,String artist,String album,long duration) {
        try {
            provider.resolve(title,artist,album,duration,
                (publisherId,status,error)->applyMetadata(request,publisherId,status,error));
        }catch(RuntimeException failure) {
            applyMetadata(request,null,null,"network_or_response_error");
        }
    }

    private void applyExact(long request,String status,String error) {
        boolean notify;
        synchronized(this) {
            if(closed||!signedIn||request!=generation)return;
            if(error!=null&&!error.isEmpty()||!valid(status)) {
                view=localPending?new View("pending",false,"")
                    :new View("unknown",false,error!=null&&!error.isEmpty()
                        ?error:"invalid_status");
            }else {
                if("approved".equals(status))localPending=false;
                view=new View(localPending&&"none".equals(status)?"pending":status,
                    false,"");
            }
            rememberVerifiedLocked();
            notify=true;
        }
        if(notify)changed.run();
    }

    private void applyMetadata(long request,String publisherId,String status,String error) {
        boolean notify;
        String currentTrackFallback=null;
        synchronized(this) {
            if(closed||!signedIn||request!=generation||exactTrackId!=null
                    ||currentTrackFallbackId!=null)return;
            String candidate=NativeYandexTrackLink.trackId(publisherId);
            if(candidate==null&&"not_indexed".equalsIgnoreCase(error)) {
                // Metadata is already the first choice: preserve a unique
                // catalogue match (including APPROVED/PENDING). Only when the
                // server confirms NOT_INDEXED do we use the canonical Yandex
                // track ID already carried by this exact current-song snapshot.
                currentTrackFallback=NativeYandexTrackLink.trackId(songId);
            }
            if(currentTrackFallback!=null) {
                currentTrackFallbackId=currentTrackFallback;
                metadataTrackId=null;
                view=new View("checking",true,"");
            }else if(candidate==null||error!=null&&!error.isEmpty()||!valid(status)) {
                metadataTrackId=null;
                view=localPending?new View("pending",false,"")
                    :new View("unknown",false,error!=null&&!error.isEmpty()
                        ?error:"identity_pending");
            }else {
                metadataTrackId=candidate;
                if("approved".equals(status))localPending=false;
                view=new View(localPending&&"none".equals(status)?"pending":status,
                    false,"");
            }
            rememberVerifiedLocked();
            notify=true;
        }
        if(notify)changed.run();
        if(currentTrackFallback!=null)query(request,currentTrackFallback);
    }

    /** Status-only URL, shared verbatim by Android and the JVM HTTP-fixture tests. */
    static String metadataStatusPath(String title,String artist,String album,long durationMs) {
        return "tracks/version-status-by-metadata?service=yandex"
            +"&title="+encodeMetadataField(title)
            +"&artist="+encodeMetadataField(artist)
            +"&album="+encodeMetadataField(album)
            +"&duration_ms="+durationMs;
    }

    private static String encodeMetadataField(String value) {
        return java.net.URLEncoder.encode(value==null?"":value,
            java.nio.charset.StandardCharsets.UTF_8).replace("+","%20");
    }

    interface MetadataTransport {
        void get(String path,MetadataReply reply);
    }

    /**
     * Status-only lookup for already-displayed metadata. Keep raw/NFC/NFD first.
     * Comma-separated artist credits are unordered display data: after a miss,
     * try other orders of two or three distinct, nonempty components. This is
     * general catalogue matching, not a special case for one known track.
     * Title, album, duration and the spelling/case of artist names are pinned.
     * Four-plus credits are not permuted (24+ HTTP calls would be excessive).
     * Each candidate still uses the existing exact four-field server lookup.
     */
    static String[] metadataStatusPaths(String title,String artist,String album,long durationMs) {
        LinkedHashSet<String> paths=new LinkedHashSet<>();
        addMetadataForArtistOrders(paths,title,artist,album,durationMs);

        // A Yandex display suffix "(feat. Artist)" is a separate version credit
        // only if that artist is ALSO explicitly in the displayed artist credits.
        // Never remove an arbitrary parenthetical title fragment.
        String featuredBase=verifiedFeaturedBaseTitle(title,artist);
        if(featuredBase!=null)
            addMetadataForArtistOrders(paths,featuredBase,artist,album,durationMs);

        // A single often has its own title as the display album; older CELIKOM
        // catalogue rows may have no album at all. Preserve FULL title, artist
        // and duration. Exact titled albums and all edition-specific candidates
        // remain first and the server still requires one unique row.
        if(title!=null&&album!=null&&!album.trim().isEmpty()
                &&title.trim().equals(album.trim()))
            addMetadataForArtistOrders(paths,title,artist,"",durationMs);

        // An explicitly tagged alternative edition can have its qualifier in
        // the Yandex display title but NOT in the source catalogue title. Only
        // probe this edition's unchanged NONEMPTY album, complete artist credits
        // and duration; do not strip Live/Remix/Acoustic/Remastered tags.
        String alternateBase=verifiedAlternativeEditionBaseTitle(title,album);
        if(alternateBase!=null)
            addMetadataForArtistOrders(paths,alternateBase,artist,album,durationMs);

        // A remaster label can be a display edition suffix. Preserve its year
        // and all other title characters. The album can be omitted in a legacy
        // catalogue row, but only for a year-qualified remaster candidate and
        // only after raw exact/album-bound probes. Server still checks the exact
        // 4 fields, unique record and duration ±1500 ms for every candidate.
        String remasterBase=yearQualifiedRemasterBaseTitle(title);
        if(remasterBase!=null) {
            addMetadataForArtistOrders(paths,remasterBase,artist,album,durationMs);
            if(album!=null&&!album.trim().isEmpty())
                addMetadataForArtistOrders(paths,remasterBase,artist,"",durationMs);
            // Legacy catalogue titles may contain additional internal spaces
            // while Android collapses them. Try one additional boundary at a
            // time, never an unbounded spelling or edition search.
            int spaceCandidates=0;
            for(int i=1;i<remasterBase.length()-1&&spaceCandidates<3;i++) {
                if(remasterBase.charAt(i)!=' '||remasterBase.charAt(i-1)==' '
                        ||remasterBase.charAt(i+1)==' ')continue;
                String spaced=remasterBase.substring(0,i)+"  "+remasterBase.substring(i+1);
                addMetadataForArtistOrders(paths,spaced,artist,album,durationMs);
                if(album!=null&&!album.trim().isEmpty())
                    addMetadataForArtistOrders(paths,spaced,artist,"",durationMs);
                spaceCandidates++;
            }
        }
        // Legacy imports on the canonical Floki catalogue sometimes stored
        // album="" even though Yandex presents a named album. Try an exact
        // title+complete credits+duration match with empty catalogue album
        // only for edition-neutral display titles, never suffix-labelled
        // live/remix/remaster/alternate editions. Conflicting candidate IDs
        // still fail closed in MetadataFanout.
        if(album!=null&&!album.trim().isEmpty()
                &&validLegacyAlbumArtistCredits(artist)
                &&safeUnqualifiedDisplayTitle(title))
            addMetadataForArtistOrders(paths,title,artist,"",durationMs);
        return paths.toArray(new String[0]);
    }

    private static boolean validLegacyAlbumArtistCredits(String artist) {
        if(artist==null||artist.trim().isEmpty())return false;
        return !artist.contains(",")||separateArtistCredits(artist)!=null;
    }

    private static boolean safeUnqualifiedDisplayTitle(String title) {
        if(title==null||title.trim().isEmpty())return false;
        String lower=title.toLowerCase(java.util.Locale.ROOT);
        // Edition modifiers cannot inherit a legacy, albumless version.
        return !lower.matches(".*\\([^)]*(?:live|remix|remaster|acoustic|demo|version|версия|лайв|микс)[^)]*\\).*")
            && !lower.matches(".*(?:\\b(?:live|remix|remastered|acoustic)\\b|\\b(?:лайв|ремикс|версия)\\b).*");
    }

    private static void addMetadataForArtistOrders(LinkedHashSet<String> paths,
            String title,String artist,String album,long durationMs) {
        addExactMetadataVariants(paths,title,artist,album,durationMs);
        String[] parts=separateArtistCredits(artist);
        if(parts!=null) {
            addArtistCreditOrders(paths,title,album,durationMs,parts,
                new String[parts.length],new boolean[parts.length],0);
        }
    }

    private static String verifiedFeaturedBaseTitle(String title,String artist) {
        if(title==null||artist==null)return null;
        java.util.regex.Matcher suffix=java.util.regex.Pattern.compile(
            "^(.*?)\\s+\\((?i:feat\\.?|featuring)\\s+([^()]+)\\)$")
            .matcher(title.trim());
        if(!suffix.matches())return null;
        String base=suffix.group(1).trim();
        String credited=suffix.group(2).trim();
        if(base.isEmpty()||credited.isEmpty())return null;
        for(String part:artist.split(",",-1)) {
            if(part.trim().equalsIgnoreCase(credited))return base;
        }
        return null;
    }

    private static String verifiedAlternativeEditionBaseTitle(String title,String album) {
        if(title==null||album==null||album.trim().isEmpty())return null;
        java.util.regex.Matcher suffix=java.util.regex.Pattern.compile(
            "^(.*?)\\s+\\((?i:Другая версия|Альтернативная версия)\\)$")
            .matcher(title.trim());
        if(!suffix.matches())return null;
        String base=suffix.group(1).trim();
        return base.isEmpty()?null:base;
    }

    private static String yearQualifiedRemasterBaseTitle(String title) {
        if(title==null)return null;
        java.util.regex.Matcher suffix=java.util.regex.Pattern.compile(
            "^(.*?)\\s+\\((?i:remastered)\\)$")
            .matcher(title.trim());
        if(!suffix.matches())return null;
        String base=suffix.group(1).trim();
        // An explicitly preserved release year is an edition identity anchor,
        // not permission to fold unrelated remasters into studio recordings.
        return java.util.regex.Pattern.compile(
            "(?<![0-9])(?:19|20)[0-9]{2}(?![0-9])").matcher(base).find()
            ?base:null;
    }

    private static void addExactMetadataVariants(LinkedHashSet<String> paths,
            String title,String artist,String album,long durationMs) {
        paths.add(metadataStatusPath(title,artist,album,durationMs));
        paths.add(metadataStatusPath(
            canonicalMetadataField(title,Normalizer.Form.NFC),
            canonicalMetadataField(artist,Normalizer.Form.NFC),
            canonicalMetadataField(album,Normalizer.Form.NFC),durationMs));
        paths.add(metadataStatusPath(
            canonicalMetadataField(title,Normalizer.Form.NFD),
            canonicalMetadataField(artist,Normalizer.Form.NFD),
            canonicalMetadataField(album,Normalizer.Form.NFD),durationMs));
    }

    private static String[] separateArtistCredits(String artist) {
        if(artist==null)return null;
        String[] parts=artist.split(",",-1);
        if(parts.length<2||parts.length>3)return null;
        for(int i=0;i<parts.length;i++) {
            parts[i]=parts[i].trim();
            if(parts[i].isEmpty())return null;
            // Do not generate duplicate artist permutations or infer a new credit.
            for(int j=0;j<i;j++)if(parts[j].equals(parts[i]))return null;
        }
        return parts;
    }

    private static void addArtistCreditOrders(LinkedHashSet<String> paths,
            String title,String album,long durationMs,String[] parts,
            String[] order,boolean[] used,int depth) {
        if(depth==order.length) {
            addExactMetadataVariants(paths,title,String.join(", ",order),
                album,durationMs);
            return;
        }
        for(int i=0;i<parts.length;i++) {
            if(used[i])continue;
            used[i]=true;
            order[depth]=parts[i];
            addArtistCreditOrders(paths,title,album,durationMs,parts,
                order,used,depth+1);
            used[i]=false;
        }
    }

    private static String canonicalMetadataField(String value,Normalizer.Form form) {
        String normalized=Normalizer.normalize(value==null?"":value,form);
        StringBuilder out=new StringBuilder(normalized.length());
        boolean pendingSpace=false;
        for(int offset=0;offset<normalized.length();) {
            int codePoint=normalized.codePointAt(offset);
            offset+=Character.charCount(codePoint);
            if(Character.isWhitespace(codePoint)||Character.isSpaceChar(codePoint)) {
                if(out.length()>0)pendingSpace=true;
            }else {
                if(pendingSpace){out.append(' ');pendingSpace=false;}
                out.appendCodePoint(codePoint);
            }
        }
        return out.toString();
    }

    /**
     * Retry after an exact raw miss with Unicode/whitespace forms and bounded
     * reordered artist credits. All normalized variants must agree on one catalogue
     * ID and status; conflicting or ambiguous results stay UNKNOWN.
     */
    /**
     * A1-489: only the RAW exact tuple is a single authoritative reply.
     * Canonical/artist/edition variants must still be cross-checked against
     * each other so two distinct Yandex editions never inherit approval.
     * Previously up to 24 SERIAL HTTP reads added several seconds on «Крылья».
     * Bounded status-only fanout avoids that UI delay, with no audio hook,
     * writable endpoint, source identity, or approval semantics changed.
     */
    /**
     * A1-493: one authenticated status-only HTTP read for all edition-safe
     * candidates. On an older Floki deployment (404/400), keep the proven
     * A1-492 local resolver. No candidate becomes an audio grant or a trusted
     * publisher ID until the server confirms the unique catalogue identity.
     */
    static String metadataBatchStatusPath(String[] paths) {
        if(paths==null||paths.length<2||paths.length>36)return null;
        final String prefix="tracks/version-status-by-metadata?service=yandex&";
        for(String path:paths)if(path==null||!path.startsWith(prefix)
                ||path.indexOf('\n')>=0||path.indexOf('\r')>=0)return null;
        byte[] bytes=String.join("\n",paths).getBytes(
            java.nio.charset.StandardCharsets.UTF_8);
        if(bytes.length>30000)return null;
        // Album and artist appear repeatedly in strict candidate permutations.
        // GZIP makes one bounded GET safely fit the request-line limit.
        final byte[] zipped;
        try {
            java.io.ByteArrayOutputStream out=new java.io.ByteArrayOutputStream();
            try(java.util.zip.GZIPOutputStream gzip=new java.util.zip.GZIPOutputStream(out)) {
                gzip.write(bytes);
            }
            zipped=out.toByteArray();
        }catch(java.io.IOException failure) {
            return null;
        }
        String encoded=java.util.Base64.getUrlEncoder().withoutPadding()
            .encodeToString(zipped);
        if(encoded.length()>7800)return null;
        return "tracks/version-status-by-metadata-batch?service=yandex&candidates="
            +encoded;
    }

    static void resolveMetadataBatched(MetadataTransport transport,String title,
            String artist,String album,long durationMs,MetadataReply reply) {
        Objects.requireNonNull(transport);Objects.requireNonNull(reply);
        String[] paths=metadataStatusPaths(title,artist,album,durationMs);
        String batch=metadataBatchStatusPath(paths);
        if(batch==null) {
            new MetadataFanout(transport,paths,reply).start();
            return;
        }
        java.util.concurrent.atomic.AtomicBoolean delivered=
            new java.util.concurrent.atomic.AtomicBoolean(false);
        try {
            transport.get(batch,(publisherId,status,error)->{
                if(!delivered.compareAndSet(false,true))return;
                if("http_404".equals(error)||"http_rejected".equals(error)) {
                    // Safe compatibility with Floki prior to the new route.
                    new MetadataFanout(transport,paths,reply).start();
                } else {
                    reply.done(publisherId,status,error);
                }
            });
        } catch(RuntimeException failure) {
            if(delivered.compareAndSet(false,true))
                new MetadataFanout(transport,paths,reply).start();
        }
    }

    static void resolveMetadata(MetadataTransport transport,String title,String artist,
            String album,long durationMs,MetadataReply reply) {
        Objects.requireNonNull(transport);
        Objects.requireNonNull(reply);
        new MetadataFanout(transport,
            metadataStatusPaths(title,artist,album,durationMs),reply).start();
    }

    private static final int METADATA_MAX_INFLIGHT=6;

    private static final class MetadataFanout {
        final MetadataTransport transport;
        final String[] paths;
        final MetadataReply reply;
        int nextIndex=1;
        int pending;
        boolean finished;
        String matchingId;
        String matchingStatus;

        MetadataFanout(MetadataTransport transport,String[] paths,MetadataReply reply) {
            this.transport=transport;this.paths=paths;this.reply=reply;
        }

        void start() {request(0);}

        private void request(int index) {
            synchronized(this) {
                if(finished)return;
            }
            try {
                transport.get(paths[index],(publisherId,status,error)->
                    received(index,publisherId,status,error));
            }catch(RuntimeException failure) {
                received(index,null,null,"network_or_response_error");
            }
        }

        private void received(int index,String publisherId,String status,String error) {
            java.util.ArrayList<Integer> launch=new java.util.ArrayList<>(METADATA_MAX_INFLIGHT);
            boolean deliver=false;
            String answerId=null,answerStatus=null,answerError="";
            synchronized(this) {
                if(finished)return;
                if(index>0)--pending;
                String failure=error==null?"":error;
                boolean missing="not_indexed".equals(failure)
                    &&"unknown".equals(status);
                if(!missing) {
                    if(!failure.isEmpty()) {
                        finished=true;
                        answerStatus="unknown".equals(status)?"unknown":null;
                        answerError=failure;
                    }else if("unknown".equals(status)) {
                        finished=true;answerStatus="unknown";
                        answerError="identity_pending";
                    }else if(!valid(status)) {
                        finished=true;answerStatus="unknown";
                        answerError="invalid_status";
                    }else {
                        String candidate=NativeYandexTrackLink.trackId(publisherId);
                        if(candidate==null) {
                            finished=true;answerStatus="unknown";
                            answerError="invalid_catalogue_id";
                        }else if(index==0) {
                            // Original exact metadata is already authoritative.
                            finished=true;answerId=candidate;
                            answerStatus=status;
                        }else if(matchingId==null) {
                            matchingId=candidate;matchingStatus=status;
                        }else if(!matchingId.equals(candidate)
                                ||!matchingStatus.equals(status)) {
                            finished=true;answerStatus="unknown";
                            answerError="ambiguous";
                        }
                    }
                }
                if(!finished) {
                    // After a raw NOT_INDEXED, issue up to six status-only
                    // probes at once. Responses may arrive in any order.
                    while(pending<METADATA_MAX_INFLIGHT &&nextIndex<paths.length) {
                        launch.add(nextIndex++);
                        ++pending;
                    }
                    if(pending==0&&nextIndex>=paths.length) {
                        finished=true;
                        answerId=matchingId;
                        answerStatus=matchingId==null?"unknown":matchingStatus;
                        answerError=matchingId==null?"not_indexed":"";
                    }
                }
                deliver=finished;
            }
            if(deliver) {
                reply.done(answerId,answerStatus,answerError);
                return;
            }
            for(int next:launch)request(next);
        }
    }

    /**
     * Evidence only: compare the immutable, already-displayed Android tuple with
     * the 2026-12-16 read-only catalogue reference for service_track_id 42498648.
     * This NEVER resolves presence, assigns IDs, changes playback or opens CTAs.
     * The diagnostic contains comparison bits only, not owner metadata or tokens.
     * Equality is byte-/case-sensitive after the same field trim as observe().
     */
    static String known42498648MetadataAudit(String title,String artist,String album,
            long durationMs) {
        String actualTitle=title==null?"":title.trim();
        String actualArtist=artist==null?"":artist.trim();
        String actualAlbum=album==null?"":album.trim();
        return "K42498648_T"+("Хлоп-Хлоп".equals(actualTitle)?"1":"0")
            +"_A"+("GUF, Птаха".equals(actualArtist)?"1":"0")
            +"_L"+("Город дорог".equals(actualAlbum)?"1":"0")
            +"_D"+(Math.abs(durationMs-163360L)<=1500L?"1":"0")
            +"_E"+(actualAlbum.isEmpty()?"1":"0");
    }

    /**
     * Privacy-safe read-only classification of the status source. Used for the
     * second owner case: My Wave songs without a verified catalogue identity.
     * Never changes status, creates a Publisher ID or controls playback.
     */
    static String statusInputAudit(boolean signedIn,boolean hasTrack,
            boolean exactTrackId,String title,String artist,String album,long durationMs) {
        if(!hasTrack)return "NO_VISIBLE_SONG";
        if(!signedIn)return "SIGNED_OUT";
        if(exactTrackId)return "EXACT_TRACK_ID";
        if(title==null||title.trim().isEmpty())return "METADATA_MISSING_TITLE";
        if(artist==null||artist.trim().isEmpty())return "METADATA_MISSING_ARTIST";
        if(durationMs<1000L||durationMs>86400000L)return "METADATA_INVALID_DURATION";
        if(album==null||album.trim().isEmpty())return "METADATA_EMPTY_ALBUM";
        return "METADATA_WITH_ALBUM";
    }

    /** A proposal request must not masquerade as an uploaded audio version. */
    static String exactCatalogueStatus(String status,String requestStatus,String state) {
        return status; // request_status is queried and shown inside Suggest only.
    }

    /**
     * The owner audio path has already verified the current selected song via a
     * source-bound Publisher ID or signed FileInfo grant. That positive presence
     * must never be downgraded by the UI's independent metadata/numeric lookup.
     * This is a read-only status merge: NO player/decoder/source modifications.
     */
    static String selectedVersionStatus(String catalogueStatus,
            String exactPublisherStatus,boolean exactPublisherCurrent,
            boolean selectedSignedGrant) {
        if(selectedSignedGrant)return "approved";
        if(exactPublisherCurrent
                &&("approved".equals(exactPublisherStatus)
                    ||"pending".equals(exactPublisherStatus)))
            return exactPublisherStatus;
        return catalogueStatus;
    }

    /** Single fail-closed CTA predicate used by the real Android status consumer. */
    static boolean allowsSuggest(String status,boolean refreshing,boolean hasVisibleSong,
            boolean signedIn,boolean suspended,boolean correctOwner,
            boolean verifiedPublisher,boolean conflictingGrant) {
        return hasVisibleSong&&signedIn&&!suspended&&correctOwner
            &&verifiedPublisher&&!conflictingGrant&&!refreshing
            &&"none".equals(status);
    }

    private static boolean valid(String status) {
        return "approved".equals(status)||"pending".equals(status)
            ||"none".equals(status);
    }
}
