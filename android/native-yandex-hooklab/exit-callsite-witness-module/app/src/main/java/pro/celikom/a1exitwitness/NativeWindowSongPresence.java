package pro.celikom.a1exitwitness;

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
        /** Read-only lookup using the exact Yandex ID from the selected MediaSession. */
        default void queryCurrentSong(String yandexTrackId,Reply reply) {
            query(yandexTrackId,reply);
        }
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
            if("identity_pending".equals(error)||"not_indexed".equals(error)
                    ||"ambiguous".equals(error)||"invalid_catalogue_id".equals(error))
                return "Статус песни CELIKOM пока не определён";
            return "Не удалось проверить версию песни CELIKOM";
        }
    }

    private final Provider provider;
    private final Runnable changed;
    private String songId,exactPublisherId,metadataPublisherId;
    // Exact Yandex ID from Snapshot.id is a status-only lookup key. It is never
    // exposed as an action ID unless metadata independently confirms the same row.
    private String mediaSessionLookupId,mediaSessionDirectStatus;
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
        // MediaSession's displayed ID identifies the visible song, never a catalogue key.
        String id=displayedId==null?null:displayedId.trim();
        if(id!=null&&id.isEmpty())id=null;
        String exact=NativeYandexTrackLink.trackId(publisherId);
        String mediaSessionId=exact==null?NativeYandexTrackLink.trackId(id):null;
        String nextTitle=title==null?"":title.trim();
        String nextArtist=artist==null?"":artist.trim();
        String nextAlbum=album==null?"":album.trim();
        final long request;
        final boolean exactQuery,mediaSessionQuery,metadataQuery;
        synchronized(this) {
            if(closed)return false;
            if(Objects.equals(songId,id)&&Objects.equals(exactPublisherId,exact)
                    &&this.revision==revision&&this.ownerEpoch==ownerEpoch
                    &&this.signedIn==signedIn&&Objects.equals(this.title,nextTitle)
                    &&Objects.equals(this.artist,nextArtist)&&Objects.equals(this.album,nextAlbum)
                    &&this.durationMs==durationMs)return false;
            boolean sameSong=Objects.equals(songId,id)&&this.revision==revision
                &&this.ownerEpoch==ownerEpoch&&this.signedIn==signedIn
                &&Objects.equals(this.title,nextTitle)
                &&Objects.equals(this.artist,nextArtist)
                &&Objects.equals(this.album,nextAlbum)&&this.durationMs==durationMs;
            boolean sameKey=Objects.equals(exactPublisherId,exact);
            songId=id;exactPublisherId=exact;metadataPublisherId=null;
            mediaSessionLookupId=mediaSessionId;mediaSessionDirectStatus=null;
            this.title=nextTitle;this.artist=nextArtist;this.album=nextAlbum;
            this.durationMs=durationMs;this.revision=revision;
            this.ownerEpoch=ownerEpoch;this.signedIn=signedIn;
            if(!sameSong||!sameKey)localPending=false;
            request=++generation;
            exactQuery=id!=null&&signedIn&&exact!=null;
            mediaSessionQuery=id!=null&&signedIn&&mediaSessionLookupId!=null;
            metadataQuery=id!=null&&signedIn&&exact==null
                &&mediaSessionLookupId==null&&canResolveMetadata();
            view=initialView(id,signedIn,exactQuery||mediaSessionQuery||metadataQuery,localPending);
        }
        changed.run();
        if(exactQuery)query(request,exact);
        else if(mediaSessionQuery)queryCurrentSong(request,mediaSessionLookupId);
        else if(metadataQuery)resolve(request,nextTitle,nextArtist,nextAlbum,durationMs);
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
        final String publisherId,mediaSessionId,t,a,al;
        final boolean exactQuery,mediaSessionQuery,metadataQuery;
        synchronized(this) {
            if(closed)return;
            request=++generation;
            publisherId=exactPublisherId;
            mediaSessionId=mediaSessionLookupId;
            t=title;a=artist;al=album;metadataDuration=durationMs;
            exactQuery=songId!=null&&signedIn&&publisherId!=null;
            mediaSessionQuery=songId!=null&&signedIn&&publisherId==null
                &&mediaSessionId!=null;
            metadataQuery=songId!=null&&signedIn&&publisherId==null
                &&mediaSessionId==null&&canResolveMetadata();
            metadataPublisherId=null;
            mediaSessionDirectStatus=null;
            view=initialView(songId,signedIn,
                exactQuery||mediaSessionQuery||metadataQuery,localPending);
        }
        changed.run();
        if(exactQuery)query(request,publisherId);
        else if(mediaSessionQuery)queryCurrentSong(request,mediaSessionId);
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

    /** Metadata-matched ID belongs to this current status revision, never audio. */
    synchronized String publisherForStatus(String displayedId,long revision,long ownerEpoch) {
        if(!matches(displayedId,revision,ownerEpoch))return null;
        return exactPublisherId!=null?exactPublisherId:metadataPublisherId;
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
                view=new View("pending",false,"");notify=true;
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

    private void queryCurrentSong(long request,String yandexTrackId) {
        try {
            provider.queryCurrentSong(yandexTrackId,
                (status,error)->applyMediaSessionId(request,status,error));
        }catch(RuntimeException failure) {
            applyMediaSessionId(request,null,"network_or_response_error");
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

    /**
     * A direct MediaSession-ID result is status-only. Positive catalogue states
     * are authoritative; NONE is accepted only after the metadata resolver
     * independently confirms the same catalogue ID and the same status.
     */
    private void applyMediaSessionId(long request,String status,String error) {
        boolean resolveNone=false,notify=false;
        String t="",a="",al="";
        long duration=0L;
        synchronized(this) {
            if(closed||!signedIn||request!=generation)return;
            if(error!=null&&!error.isEmpty()||!valid(status)) {
                view=localPending?new View("pending",false,"")
                    :new View("unknown",false,error!=null&&!error.isEmpty()
                        ?error:"invalid_status");
                notify=true;
            }else if("approved".equals(status)||"pending".equals(status)) {
                mediaSessionDirectStatus=status;
                if("approved".equals(status))localPending=false;
                view=new View(localPending&&"none".equals(status)?"pending":status,
                    false,"");
                notify=true;
            }else {
                mediaSessionDirectStatus="none";
                if(canResolveMetadata()) {
                    t=title;a=artist;al=album;duration=durationMs;
                    view=new View("checking",true,"");
                    resolveNone=true;
                }else {
                    view=localPending?new View("pending",false,"")
                        :new View("unknown",false,"identity_pending");
                    notify=true;
                }
            }
        }
        if(resolveNone)resolve(request,t,a,al,duration);
        else if(notify)changed.run();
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
            notify=true;
        }
        if(notify)changed.run();
    }

    private void applyMetadata(long request,String publisherId,String status,String error) {
        boolean notify;
        synchronized(this) {
            if(closed||!signedIn||request!=generation||exactPublisherId!=null)return;
            String candidate=NativeYandexTrackLink.trackId(publisherId);
            if(candidate==null||error!=null&&!error.isEmpty()||!valid(status)) {
                metadataPublisherId=null;
                view=localPending?new View("pending",false,"")
                    :new View("unknown",false,error!=null&&!error.isEmpty()
                        ?error:"identity_pending");
            }else if(mediaSessionLookupId!=null
                    &&!mediaSessionLookupId.equals(candidate)) {
                metadataPublisherId=null;
                view=new View("unknown",false,"identity_mismatch");
            }else if(mediaSessionDirectStatus!=null
                    &&!mediaSessionDirectStatus.equals(status)) {
                metadataPublisherId=null;
                view=new View("unknown",false,"status_conflict");
            }else {
                metadataPublisherId=candidate;
                if("approved".equals(status))localPending=false;
                view=new View(localPending&&"none".equals(status)?"pending":status,
                    false,"");
            }
            notify=true;
        }
        if(notify)changed.run();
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
     * Exact metadata lookup variants for canonical Unicode/whitespace only.
     * Every request still goes through the same server-side exact four-field
     * match and unique-candidate fence. No title-only or fuzzy matching.
     */
    static String[] metadataStatusPaths(String title,String artist,String album,long durationMs) {
        LinkedHashSet<String> paths=new LinkedHashSet<>();
        paths.add(metadataStatusPath(title,artist,album,durationMs));
        paths.add(metadataStatusPath(
            canonicalMetadataField(title,Normalizer.Form.NFC),
            canonicalMetadataField(artist,Normalizer.Form.NFC),
            canonicalMetadataField(album,Normalizer.Form.NFC),durationMs));
        paths.add(metadataStatusPath(
            canonicalMetadataField(title,Normalizer.Form.NFD),
            canonicalMetadataField(artist,Normalizer.Form.NFD),
            canonicalMetadataField(album,Normalizer.Form.NFD),durationMs));
        return paths.toArray(new String[0]);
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
     * Retry only after an exact raw miss, using canonically equivalent Unicode
     * and whitespace forms. All normalized variants must agree on one catalogue
     * ID and status; conflicting or ambiguous results stay UNKNOWN.
     */
    static void resolveMetadata(MetadataTransport transport,String title,String artist,
            String album,long durationMs,MetadataReply reply) {
        Objects.requireNonNull(transport);
        Objects.requireNonNull(reply);
        resolveMetadataPath(transport,
            metadataStatusPaths(title,artist,album,durationMs),0,null,null,reply);
    }

    private static void resolveMetadataPath(MetadataTransport transport,String[] paths,
            int index,String matchedId,String matchedStatus,MetadataReply reply) {
        if(index>=paths.length) {
            if(matchedId!=null)reply.done(matchedId,matchedStatus,"");
            else reply.done(null,"unknown","not_indexed");
            return;
        }
        try {
            transport.get(paths[index],(publisherId,status,error)->{
                String failure=error==null?"":error;
                if("not_indexed".equals(failure)&&"unknown".equals(status)) {
                    resolveMetadataPath(transport,paths,index+1,
                        matchedId,matchedStatus,reply);
                    return;
                }
                if(!failure.isEmpty()) {
                    reply.done(null,"unknown".equals(status)?"unknown":null,failure);
                    return;
                }
                if("unknown".equals(status)) {
                    reply.done(null,"unknown","identity_pending");
                    return;
                }
                if(!valid(status)) {
                    reply.done(null,"unknown","invalid_status");
                    return;
                }
                String candidate=NativeYandexTrackLink.trackId(publisherId);
                if(candidate==null) {
                    reply.done(null,"unknown","invalid_catalogue_id");
                    return;
                }
                // A raw exact match is already authoritative. Only fallback
                // variants need cross-checking against each other.
                if(index==0) {
                    reply.done(candidate,status,"");
                    return;
                }
                if(matchedId==null) {
                    resolveMetadataPath(transport,paths,index+1,candidate,status,reply);
                    return;
                }
                if(!matchedId.equals(candidate)||!matchedStatus.equals(status)) {
                    reply.done(null,"unknown","ambiguous");
                    return;
                }
                resolveMetadataPath(transport,paths,index+1,
                    matchedId,matchedStatus,reply);
            });
        }catch(RuntimeException failure) {
            reply.done(null,null,"network_or_response_error");
        }
    }

    /** Exact GET can carry pending track_requests separately from audio status. */
    static String exactCatalogueStatus(String status,String requestStatus,String state) {
        if("none".equals(status)
                &&("pending".equals(requestStatus)||"requested".equals(state)))
            return "pending";
        return status;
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
