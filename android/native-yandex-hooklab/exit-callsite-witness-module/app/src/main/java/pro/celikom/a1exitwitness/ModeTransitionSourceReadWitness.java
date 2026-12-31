package pro.celikom.a1exitwitness;

import java.lang.ref.WeakReference;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.Arrays;

/**
 * A1-476 passive per-DataSource first-positive-read witness.
 *
 * It neither calls the player nor reads bytes. Exact, process-local matching of
 * a URL from a SUCCESSFULLY patched FileInfo DTO against an opened UC2 Uri is
 * the only FileInfo-based proof of CELIKOM. Any other URL is UNKNOWN, NEVER
 * assumed ORIGINAL. The native alternate route is independently positive only
 * when its own read returned > 0. No URL, payload or credential is logged or retained. The presentation-only
 * correlation retains an exact publisher ID in memory, never exports it; URL
 * identity is only an ephemeral SHA-256 digest and weak object identity.
 *
 * A source setter generation is reported only after the existing exact
 * player/period/factory witness verifies that same DataSource reference.
 * Hook failures are fail-open with respect to the publisher, fail-UNKNOWN here.
 */
final class ModeTransitionSourceReadWitness {
    private static final int MAX_SOURCES = 96;
    private static final int MAX_GRANTS = 64;
    private static final int MAX_EVENTS = 128;
    private static final int MAX_EVENTS_PER_EPOCH = 48;

    private static final class GrantDigest {
        final byte[] digest;
        final long epoch;
        final long ordinal;
        final String publisherId;
        GrantDigest(byte[] digest,long epoch,long ordinal,String publisherId) {
            this.digest=digest; this.epoch=epoch;this.ordinal=ordinal;
            this.publisherId=publisherId;
        }
    }

    private static final class SetterBirth {
        final WeakReference<Object> source;
        final long epoch;
        SetterBirth(Object source,long epoch) {
            this.source=new WeakReference<>(source);this.epoch=epoch;
        }
    }

    private static final class Source {
        final WeakReference<Object> ref;
        final long id;
        long selectionGeneration=-1L;
        long setterBirthEpoch=-1L;
        long openedEpoch=-1L;
        boolean openedEnabled;
        boolean openObserved;
        boolean readObserved;
        String kind="UNKNOWN";
        long patchOrdinal;
        long patchEpoch=-1L;
        String uiPublisherId;
        long uiReadEpoch=-1L;
        boolean uiReadEnabled,uiWakeSent;
        // A1-607: UI-only proof of a nested exact signed read returned by
        // this instance. Legacy mode/refresh evidence above is not changed.
        long uiOpenSerial,uiOpenEpoch=-1L;
        boolean uiOpenEnabled,uiReturnedConflict,uiReturnedViaOpenChild;
        String uiDirectId,uiReturnedId;
        WeakReference<Object> uiOpenedChild;
        long uiOpenedChildSerial=-1L;
        String uiOpenedChildId;
        long uiReturnedEpoch=-1L;
        long lastRecordedEpoch=Long.MIN_VALUE;
        long lastRecordedGeneration=Long.MIN_VALUE;
        int recordedOpens;
        boolean recordThisOpen;
        String diagnosticOriginSuffix; // A1-615: enums/fingerprints only, never playback proof.
        Source(Object obj,long id) { this.ref=new WeakReference<>(obj); this.id=id; }
    }

    /** Only the live synchronous read stack; never retain audio buffers. */
    static final class UiReadCall {
        final UiReadCall parent;
        final Object source,buffer;
        final int offset,requested;
        final long openSerial,epoch;
        int positiveChildren;
        String childId,observedChildId;
        boolean conflictingChildren;
        int childBytes;
        UiReadCall(UiReadCall parent,Object source,Object buffer,int offset,
                int requested,long openSerial,long epoch) {
            this.parent=parent;this.source=source;this.buffer=buffer;this.offset=offset;
            this.requested=requested;this.openSerial=openSerial;this.epoch=epoch;
        }
    }
    private final ThreadLocal<UiReadCall> uiReadStack=new ThreadLocal<>();

    private final ArrayList<GrantDigest> grants=new ArrayList<>();
    private static final class UiResourceId {
        final String resource,id;final long epoch;
        UiResourceId(String resource,String id,long epoch){this.resource=resource;this.id=id;this.epoch=epoch;}
    }
    private final ArrayList<UiResourceId> uiResources=new ArrayList<>();
    private static final class UiCacheKey {
        final String key,id;final long epoch;
        UiCacheKey(String key,String id,long epoch){this.key=key;this.id=id;this.epoch=epoch;}
    }
    private final ArrayList<UiCacheKey> uiCacheKeys=new ArrayList<>();
    private final ArrayList<Source> sources=new ArrayList<>();
    // The additional CC2 observers must never evict a legacy mode/source
    // witness or increment a legacy diagnostic source ordinal.
    private final ArrayList<Source> uiOnlySources=new ArrayList<>();
    private final ArrayList<SetterBirth> setterBirths=new ArrayList<>();
    // Only the UI flushes these events to the existing durable mode timeline.
    // The audio read/open hooks never perform any filesystem I/O.
    private final ArrayList<String> pendingControlBoundaryEvidence=new ArrayList<>();
    private long nextSource;
    private long nextPatch;
    private long lastEpoch=Long.MIN_VALUE;
    private int epochEvents;
    private int totalEvents;

    private static byte[] digest(String url) {
        if(url==null || url.length()>2048) return null;
        try {
            return MessageDigest.getInstance("SHA-256")
                .digest(url.getBytes(StandardCharsets.UTF_8));
        } catch(Throwable failure) { return null; }
    }

    synchronized void successfulDtoPatch(String url,long epoch) {
        successfulDtoPatch(url,epoch,null);
    }

    synchronized void successfulDtoPatch(String url,long epoch,String publisherId) {
        byte[] value=digest(url);
        if(value==null) return;
        for(int i=grants.size()-1;i>=0;i--)
            if(Arrays.equals(grants.get(i).digest,value)) grants.remove(i);
        grants.add(new GrantDigest(value,epoch,++nextPatch,publisherId));
        if(grants.size()>MAX_GRANTS) grants.remove(0);
        String resource=uiResource(url);
        if(resource!=null&&publisherId!=null) {
            boolean found=false;
            for(int i=0;i<uiResources.size();i++) {
                UiResourceId prior=uiResources.get(i);
                if(prior.epoch!=epoch||!resource.equals(prior.resource))continue;
                found=true;
                if(!publisherId.equals(prior.id))uiResources.set(i,new UiResourceId(resource,null,epoch));
                break;
            }
            if(!found)uiResources.add(new UiResourceId(resource,publisherId,epoch));
            if(uiResources.size()>MAX_GRANTS)uiResources.remove(0);
        }
    }

    private GrantDigest exactlyPatched(String uri) {
        byte[] value=digest(uri);
        if(value==null) return null;
        for(GrantDigest grant:grants)
            if(Arrays.equals(grant.digest,value)) return grant;
        return null;
    }

    // A1-610: URI tokens may be renewed/reordered by the transport/cache.
    // The exact HTTPS audio resource ID is stable across signed URL renewals.
    // This is UI evidence ONLY after a successful positive read, never a
    // grant or a permission. The old full-URL witness remains unchanged.
    private static String uiResource(String uri) {
        if(uri==null||uri.length()>2048)return null;
        try {
            java.net.URI u=new java.net.URI(uri);
            String path=u.getRawPath();
            return "https".equalsIgnoreCase(u.getScheme())
                &&"api.celikom.com".equalsIgnoreCase(u.getHost())
                &&u.getPort()==-1&&u.getRawUserInfo()==null&&u.getRawFragment()==null
                &&path!=null&&path.matches("/api/v1/audio/[1-9][0-9]{0,17}")
                ?path:null;
        }catch(Exception invalid){return null;}
    }

    private String exactUiResourcePublisher(String uri,long epoch) {
        GrantDigest direct=exactlyPatched(uri);
        String resource=uiResource(uri);
        if(resource==null)return direct!=null&&direct.epoch==epoch?direct.publisherId:null;
        // Do not infer the publisher from the replacement resource number.
        // Only a successful same-epoch DTO patch can associate these IDs.
        // A conflict stays quarantined even if the exact URL is reissued.
        for(UiResourceId known:uiResources)
            if(known.epoch==epoch&&resource.equals(known.resource))return known.id;
        return null;
    }

    /** Only the existing exact signed CacheKeyFactory's own returned key. */
    synchronized void rememberUiCacheKey(String uri,String key,long epoch) {
        String id=exactUiResourcePublisher(uri,epoch);
        if(id==null||key==null||!key.matches("celikom-a1-mode-cache-v1-[0-9a-f]{64}"))return;
        // A collision/conflict never authorizes a different publisher.
        for(int i=0;i<uiCacheKeys.size();i++) {
            UiCacheKey k=uiCacheKeys.get(i);
            if(k.epoch!=epoch||!k.key.equals(key))continue;
            if(!java.util.Objects.equals(k.id,id))uiCacheKeys.set(i,new UiCacheKey(key,null,epoch));
            return;
        }
        uiCacheKeys.add(new UiCacheKey(key,id,epoch));
        if(uiCacheKeys.size()>MAX_GRANTS)uiCacheKeys.remove(0);
    }

    private String exactUiOpenPublisher(String uri,String key,long epoch) {
        String direct=exactUiResourcePublisher(uri,epoch);
        if(key==null)return direct;
        String cached=null;
        for(UiCacheKey k:uiCacheKeys)if(k.epoch==epoch&&k.key.equals(key)) {
            cached=k.id;break;
        }
        if(direct!=null)return cached==null||direct.equals(cached)?direct:null;
        // A file-backed cache open may carry the exact output cache key but
        // not the original signed URI. Never accept arbitrary network URLs.
        try {
            return uri!=null&&"file".equalsIgnoreCase(new java.net.URI(uri).getScheme())
                ?cached:null;
        }catch(Exception invalid){return null;}
    }

    private Source find(Object instance) {
        if(instance==null) return null;
        for(Source source:sources)
            if(source.ref.get()==instance) return source;
        return null;
    }

    private Source findUiSource(Object instance) {
        if(instance!=null)
            for(Source source:uiOnlySources)if(source.ref.get()==instance)return source;
        return find(instance);
    }

    private Source ensureUiOnlySource(Object instance) {
        if(instance==null)return null;
        Source found=findUiSource(instance);
        if(found!=null)return found;
        for(int i=uiOnlySources.size()-1;i>=0;i--)
            if(uiOnlySources.get(i).ref.get()==null)uiOnlySources.remove(i);
        if(uiOnlySources.size()>=MAX_SOURCES)uiOnlySources.remove(0);
        Source source=new Source(instance,0L);
        uiOnlySources.add(source);
        return source;
    }

    private Source ensure(Object instance) {
        if(instance==null) return null;
        Source found=find(instance);
        if(found!=null)return found;
        for(int i=sources.size()-1;i>=0;i--)
            if(sources.get(i).ref.get()==null) sources.remove(i);
        if(sources.size()>=MAX_SOURCES) sources.remove(0);
        Source source=new Source(instance,++nextSource);
        sources.add(source);
        return source;
    }

    /** Capture first SUCCESSFUL publisher source setter, not object creation. */
    synchronized void successfulPublisherSourceSetter(Object nativeSource,long epoch) {
        if(nativeSource==null)return;
        for(SetterBirth birth:setterBirths)
            if(birth.source.get()==nativeSource)return;
        for(int i=setterBirths.size()-1;i>=0;i--)
            if(setterBirths.get(i).source.get()==null)setterBirths.remove(i);
        if(setterBirths.size()>=MAX_SOURCES)setterBirths.remove(0);
        setterBirths.add(new SetterBirth(nativeSource,epoch));
    }

    /** Called only when existing exact setter + active Factory identity passed. */
    synchronized void exactSelectedSource(Object dataSource,Object nativeSource,
            long setterGeneration) {
        if(dataSource==null || nativeSource==null || setterGeneration<0L)return;
        Source source=ensure(dataSource);
        if(source==null)return;
        source.selectionGeneration=setterGeneration;
        source.setterBirthEpoch=-1L;
        for(SetterBirth birth:setterBirths)
            if(birth.source.get()==nativeSource) {
                source.setterBirthEpoch=birth.epoch;
                break;
            }
    }

    private boolean permit(long epoch) {
        if(epoch!=lastEpoch) {
            lastEpoch=epoch;
            epochEvents=0;
        }
        if(totalEvents>=MAX_EVENTS || epochEvents>=MAX_EVENTS_PER_EPOCH)
            return false;
        totalEvents++;epochEvents++;
        return true;
    }

    private static String mode(boolean enabled) { return enabled?"START":"STOP"; }

    /** Copy already-retained diagnostic evidence only on explicit support.
     * No draining, audio inspection or state change. */
    synchronized String[] snapshotForSupportReport() {
        return pendingControlBoundaryEvidence.toArray(new String[0]);
    }

    /** UI-only flush before explicit mode switch; bounded by MAX_EVENTS. */
    synchronized String[] drainForModeBoundary() {
        String[] result=pendingControlBoundaryEvidence.toArray(new String[0]);
        pendingControlBoundaryEvidence.clear();
        return result;
    }

    private String record(String event,String detail,String diagnosticSuffix) {
        String line=event+"_"+detail;
        // Existing durable writer rejects lines longer than 190 chars. Never
        // lose a legacy event to optional evidence, and keep the returned
        // legacy string (used by live ID-B diagnostics) byte-identical.
        if(diagnosticSuffix!=null&&line.length()+diagnosticSuffix.length()<=190)
            line+=diagnosticSuffix;
        if(pendingControlBoundaryEvidence.size()<MAX_EVENTS)
            pendingControlBoundaryEvidence.add(line);
        return detail;
    }

    /** A1-615: coarse observed route, not a proof of audible content. */
    private static String diagnosticRoute(String raw) {
        if(raw==null||raw.length()>2048)return "UNKNOWN";
        try {
            java.net.URI uri=new java.net.URI(raw);
            String scheme=uri.getScheme();
            if("file".equalsIgnoreCase(scheme))return "FILE";
            if("content".equalsIgnoreCase(scheme))return "CONTENT";
            if("https".equalsIgnoreCase(scheme)||"http".equalsIgnoreCase(scheme)) {
                if(uri.getHost()==null||uri.getRawUserInfo()!=null)return "UNKNOWN";
                if("https".equalsIgnoreCase(scheme)&&"api.celikom.com".equalsIgnoreCase(uri.getHost())
                        &&uri.getRawPath()!=null&&uri.getRawPath().matches("/api/v1/audio/[1-9][0-9]{0,17}"))
                    return "OWN_NET";
                return "OTHER_NET";
            }
            return "OTHER";
        }catch(Exception invalid){return "UNKNOWN";}
    }

    /** Bounded 48-bit diagnostic correlation only. No raw URI/key, account,
     * file contents or tokens leave this method. Never used to grant access. */
    private static String diagnosticFingerprint(String domain,String raw) {
        if(raw==null||raw.isEmpty()||raw.length()>4096)return "NONE";
        try {
            byte[] fingerprint=MessageDigest.getInstance("SHA-256")
                .digest((domain+"|"+raw).getBytes(StandardCharsets.UTF_8));
            char[] hex="0123456789ABCDEF".toCharArray(),out=new char[12];
            for(int i=0;i<6;i++) {
                out[2*i]=hex[(fingerprint[i]>>4)&15];
                out[2*i+1]=hex[fingerprint[i]&15];
            }
            return new String(out);
        }catch(Exception unavailable){return "NONE";}
    }

    /** Diagnostic-only correlation with the exact existing key factory.
     * Fits the existing 64-character event field; never returns raw values. */
    static String diagnosticCacheKeyDecision(String uri,String inputKey,String returnedKey) {
        return "U"+diagnosticFingerprint("A615_URI",uri)
            +"_I"+diagnosticFingerprint("A615_KEY",inputKey)
            +"_O"+diagnosticFingerprint("A615_KEY",returnedKey);
    }

    private static String diagnosticOrigin(String uri,String key) {
        String kind=key==null||key.isEmpty()||key.length()>4096?"X":
            key.matches("celikom-a1-mode-cache-v1-[0-9a-f]{64}")?"S":"P";
        return "_A615_R_"+diagnosticRoute(uri)+"_U"+diagnosticFingerprint("A615_URI",uri)
            +"_K"+kind+diagnosticFingerprint("A615_KEY",key);
    }

    /**
     * Called AFTER a successful original publisher open() or native alternate
     * open(), using the mode captured immediately BEFORE the I/O attempt.
     */
    synchronized String opened(Object dataSource,String actualUc2Uri,
            boolean nativeAlternate,long ownerEpoch,boolean ownerEnabled) {
        return opened(dataSource,actualUc2Uri,null,nativeAlternate,ownerEpoch,ownerEnabled);
    }
    synchronized String opened(Object dataSource,String actualUc2Uri,String cacheKey,
            boolean nativeAlternate,long ownerEpoch,boolean ownerEnabled) {
        return opened(dataSource,actualUc2Uri,cacheKey,nativeAlternate,
            ownerEpoch,ownerEnabled,ownerEnabled);
    }
    // A1-613: legacy mode trace still observes the original captured mode.
    // The additional START presentation observer has its own narrower gate.
    synchronized String opened(Object dataSource,String actualUc2Uri,String cacheKey,
            boolean nativeAlternate,long ownerEpoch,boolean ownerEnabled,boolean uiEnabled) {
        return opened(dataSource,actualUc2Uri,cacheKey,nativeAlternate,ownerEpoch,
            ownerEnabled,uiEnabled,null);
    }
    synchronized String opened(Object dataSource,String actualUc2Uri,String cacheKey,
            boolean nativeAlternate,long ownerEpoch,boolean ownerEnabled,boolean uiEnabled,
            java.util.function.Supplier<String> diagnosticKeyOnly) {
        Source source=ensure(dataSource);
        if(source==null)return null;
        source.diagnosticOriginSuffix=null;
        source.openObserved=true;
        source.readObserved=false;
        source.openedEpoch=ownerEpoch;
        source.openedEnabled=ownerEnabled;
        GrantDigest exact=nativeAlternate?null:exactlyPatched(actualUc2Uri);
        source.kind=nativeAlternate || exact!=null?"CELIKOM":"UNKNOWN";
        source.patchOrdinal=exact==null?0L:exact.ordinal;
        source.patchEpoch=exact==null?-1L:exact.epoch;
        if(ownerEnabled&&uiEnabled) {
            source.uiPublisherId=exact==null?null:exact.publisherId;
            source.uiReadEpoch=-1L;
            source.uiReadEnabled=false;
            source.uiWakeSent=false;
            rememberUiOpen(source,exactUiOpenPublisher(actualUc2Uri,cacheKey,ownerEpoch),ownerEpoch,true);
            Source ui=findUiSource(dataSource);
            if(ui!=source)rememberUiOpen(ui,exactUiOpenPublisher(actualUc2Uri,cacheKey,ownerEpoch),ownerEpoch,true);
        } else {
            // No new UI resource/key lookup or allocation in STOP.
            // Revoke only a surviving earlier START observation on a reused object.
            revokeUiOpen(source,ownerEpoch);
            if(!uiOnlySources.isEmpty()) {
                Source ui=findUiSource(dataSource);
                if(ui!=source)revokeUiOpen(ui,ownerEpoch);
            }
        }
        // A1-477: Exo repeatedly opens the same source/range. Before this
        // change it consumed the bounded 48-event epoch budget on a single
        // item, hiding later songs. Keep up to 3 open/read pairs per exact
        // source, setter generation and mode epoch, without suppressing a
        // genuine mode boundary or a new selection.
        if(source.lastRecordedEpoch!=ownerEpoch
                ||source.lastRecordedGeneration!=source.selectionGeneration) {
            source.lastRecordedEpoch=ownerEpoch;
            source.lastRecordedGeneration=source.selectionGeneration;
            source.recordedOpens=0;
        }
        source.recordThisOpen=source.recordedOpens<3;
        if(!source.recordThisOpen || !permit(ownerEpoch))return null;
        source.recordedOpens++;
        // The supplier is invoked ONLY for a bounded recorded legacy open,
        // when the START UI key was deliberately not read. No UI state can
        // consume this key. No extra hook, file I/O or audio inspection.
        try {
            String observedKey=cacheKey;
            if((!ownerEnabled||!uiEnabled)&&diagnosticKeyOnly!=null) {
                try { observedKey=diagnosticKeyOnly.get(); }
                catch(Throwable unavailable){observedKey=null;}
            }
            source.diagnosticOriginSuffix=diagnosticOrigin(actualUc2Uri,observedKey);
        }catch(Throwable ignored){source.diagnosticOriginSuffix=null;}
        return record("OPEN","SRC_"+source.id+"_SEL_"+source.selectionGeneration
            +"_OPEN_"+mode(ownerEnabled)+"_EPOCH_"+ownerEpoch
            +"_BIRTH_EPOCH_"+source.setterBirthEpoch+"_KIND_"+source.kind
            +"_PATCH_"+source.patchOrdinal+"_PATCH_EPOCH_"+source.patchEpoch
            +"_JOIN_"+(source.selectionGeneration>=0L?"EXACT":"UNBOUND"),
            source.diagnosticOriginSuffix);
    }

    /**
     * Strictly passive confirmation: after a verified fresh Yandex setter,
     * a selected DataSource actually opened the exact signed CELIKOM URL
     * AND delivered positive bytes for this owner epoch. Unknown != original.
     * Never returns raw URLs, source objects or audio bytes.
     */
    synchronized boolean hasSelectedCelikomPositiveRead(
            long selectedGeneration,long expectedOwnerEpoch) {
        if(selectedGeneration<0L||expectedOwnerEpoch<0L)return false;
        for(Source source:sources) {
            if(source.ref.get()!=null
                    &&source.selectionGeneration==selectedGeneration
                    &&source.openedEpoch==expectedOwnerEpoch
                    &&source.openedEnabled&&source.readObserved
                    &&"CELIKOM".equals(source.kind)
                    &&source.patchOrdinal>0L
                    &&source.patchEpoch==expectedOwnerEpoch)
                return true;
        }
        return false;
    }

    /**
     * A1-603 presentation-only evidence. The caller must independently verify
     * the live selected Period/source and MediaSession. A prefetch may have
     * read before being selected: join the exact object, never a generation-
     * wide search, and never an opaque log line or URI prefix.
     */
    /** Missing setter ID is not a match by itself; a verified current ID
     * independent of the creator is still compulsory. */
    static boolean exactUiPublisher(String creatorId,Object setterId,String verifiedId,String boundId) {
        return creatorId!=null&&!creatorId.isEmpty()&&creatorId.equals(verifiedId)
            &&(setterId==null||creatorId.equals(setterId))
            &&(boundId==null||creatorId.equals(boundId));
    }

    private boolean directUiRead(Source source,String publisherId,long ownerEpoch) {
        return source!=null&&publisherId!=null&&publisherId.equals(source.uiPublisherId)
            &&source.openObserved&&source.readObserved&&source.openedEnabled
            &&source.uiReadEnabled&&source.openedEpoch==ownerEpoch
            &&source.uiReadEpoch==ownerEpoch&&source.patchEpoch==ownerEpoch
            &&source.patchOrdinal>0L&&"CELIKOM".equals(source.kind)
            &&source.uiOpenEpoch==ownerEpoch&&publisherId.equals(source.uiDirectId)
            &&!source.uiReturnedConflict;
    }

    synchronized boolean hasExactUiRead(Object selectedDataSource,String publisherId,
            long ownerEpoch) {
        Source source=findUiSource(selectedDataSource);
        return directUiRead(source,publisherId,ownerEpoch)
            ||source!=null&&publisherId!=null&&publisherId.equals(source.uiReturnedId)
                &&source.uiOpenEnabled&&source.uiOpenEpoch==ownerEpoch
                &&source.uiReturnedEpoch==ownerEpoch&&!source.uiReturnedConflict
                &&(!source.uiReturnedViaOpenChild
                    ||publisherId.equals(exactPositiveOpenedChild(source,ownerEpoch)));
    }

    synchronized String uiReadRecheckReason(Object selected,String id,long epoch) {
        Source s=findUiSource(selected);
        if(s==null)return "UI_READ_NO_SOURCE_RECORD";
        if(s.uiOpenEpoch!=epoch||!s.uiOpenEnabled)return "UI_READ_NO_CURRENT_OPEN";
        if(s.uiReturnedConflict)return "UI_READ_CONFLICT";
        if(s.uiReturnedId!=null&&!s.uiReturnedId.equals(id))return "UI_READ_OTHER_PUBLISHER";
        if(s.uiOpenedChild!=null&&exactPositiveOpenedChild(s,epoch)==null)return "UI_READ_CHILD_NOT_CURRENT_POSITIVE";
        if(s.uiDirectId!=null||s.uiOpenedChildId!=null)return "UI_READ_EXACT_OPEN_NOT_POSITIVE";
        return "UI_READ_NO_EXACT_OPEN_RESOURCE";
    }

    private void rememberUiOpen(Source source,String exactId,long epoch,boolean enabled) {
        source.uiOpenSerial++;
        source.uiOpenEpoch=epoch;source.uiOpenEnabled=enabled;
        source.uiDirectId=exactId;
        source.uiOpenedChild=null;source.uiOpenedChildSerial=-1L;source.uiOpenedChildId=null;
        source.uiReturnedId=null;source.uiReturnedEpoch=-1L;
        source.uiReturnedConflict=false;source.uiReturnedViaOpenChild=false;source.uiWakeSent=false;
    }

    private void revokeUiOpen(Source source,long epoch) {
        if(source!=null&&source.uiOpenEnabled) {
            source.uiPublisherId=null;
            source.uiReadEpoch=-1L;
            source.uiReadEnabled=false;
            rememberUiOpen(source,null,epoch,false);
        }
    }

    /** Other publisher CC2 implementations use the existing read-only hook.
     * Do not change their legacy Mode/Start/Stop evidence at all. */
    synchronized void observeUiOnlyOpen(Object dataSource,String actualUri,
            long epoch,boolean enabled) {
        observeUiOnlyOpen(dataSource,actualUri,null,epoch,enabled);
    }
    synchronized void observeUiOnlyOpen(Object dataSource,String actualUri,String cacheKey,
            long epoch,boolean enabled) {
        if(!enabled) {
            revokeUiOpen(findUiSource(dataSource),epoch);
            return;
        }
        Source source=ensureUiOnlySource(dataSource);
        if(source!=null)rememberUiOpen(source,exactUiOpenPublisher(actualUri,cacheKey,epoch),epoch,true);
    }

    // A1-610: an exact successful nested open establishes the concrete
    // owning child for this new open. Unlike equal-buffer forwarding, this
    // also covers buffering/decryption wrappers that use their own arrays.
    // The parent must still actually return positive bytes, and the same
    // child/open must also have returned positive CELIKOM bytes. Never join
    // separate prefetch calls, unknown siblings, stale opens or failed opens.
    static final class UiOpenCall {
        final UiOpenCall parent;
        final Object source;
        final long epoch;
        int children;
        Object child;
        long childSerial;
        String childId;
        UiOpenCall(UiOpenCall parent,Object source,long epoch) {
            this.parent=parent;this.source=source;this.epoch=epoch;
        }
    }
    private final ThreadLocal<UiOpenCall> uiOpenStack=new ThreadLocal<>();

    synchronized UiOpenCall beginUiOpen(Object source,long epoch) {
        if(source==null||epoch<0)return null;
        Source ui=ensureUiOnlySource(source);
        // Invalidate prior presentation proof even if this open throws.
        rememberUiOpen(ui,null,epoch,false);
        UiOpenCall frame=new UiOpenCall(uiOpenStack.get(),source,epoch);
        uiOpenStack.set(frame);return frame;
    }

    void abandonUiOpen(UiOpenCall frame) {
        if(frame==null||uiOpenStack.get()!=frame)return;
        if(frame.parent==null)uiOpenStack.remove();else uiOpenStack.set(frame.parent);
    }
    void failUiOpen(UiOpenCall frame) {
        if(frame==null||uiOpenStack.get()!=frame)return;
        if(frame.parent!=null) {
            frame.parent.children++;frame.parent.child=null;frame.parent.childId=null;
        }
        abandonUiOpen(frame);
    }

    synchronized void completeUiOpen(UiOpenCall frame,long epoch,boolean enabled) {
        if(frame==null||uiOpenStack.get()!=frame)return;
        try {
            Source s=findUiSource(frame.source);
            if(s==null||!enabled||frame.epoch!=epoch||!s.uiOpenEnabled||s.uiOpenEpoch!=epoch) {
                failUiOpen(frame);return;
            }
            String effective=s.uiDirectId;
            if(frame.children==1&&frame.child!=null&&frame.childId!=null) {
                if(effective!=null&&!effective.equals(frame.childId))s.uiReturnedConflict=true;
                else {
                    s.uiOpenedChild=new WeakReference<>(frame.child);
                    s.uiOpenedChildSerial=frame.childSerial;s.uiOpenedChildId=frame.childId;
                    if(effective==null)effective=frame.childId;
                }
            }
            UiOpenCall parent=frame.parent;
            if(parent!=null) {
                parent.children++;
                if(parent.children==1&&parent.source!=frame.source&&parent.epoch==epoch
                        &&!s.uiReturnedConflict) {
                    parent.child=frame.source;parent.childSerial=s.uiOpenSerial;parent.childId=effective;
                }else{parent.child=null;parent.childId=null;}
            }
        }finally{abandonUiOpen(frame);}
    }

    private String exactPositiveOpenedChild(Source source,long epoch) {
        if(source.uiOpenedChild==null||source.uiOpenedChildId==null)return null;
        Source child=findUiSource(source.uiOpenedChild.get());
        if(child==null||child==source||child.uiOpenSerial!=source.uiOpenedChildSerial
                ||child.uiOpenEpoch!=epoch||!child.uiOpenEnabled||child.uiReturnedConflict
                ||child.uiReturnedEpoch!=epoch||!source.uiOpenedChildId.equals(child.uiReturnedId))return null;
        return child.uiReturnedId;
    }

    synchronized boolean hasUnobservedUiOpen(Object obj,long epoch) {
        Source s=findUiSource(obj);
        return uiReadStack.get()!=null||s!=null&&s.uiOpenEpoch==epoch&&s.uiOpenEnabled
            &&!s.uiReturnedConflict&&s.uiReturnedEpoch!=epoch
            &&(s.uiDirectId!=null||s.uiOpenedChildId!=null);
    }

    synchronized UiReadCall beginUiRead(Object dataSource,Object buffer,int offset,
            int requested,long epoch) {
        if(dataSource==null||!(buffer instanceof byte[])||offset<0||requested<=0
                ||offset>((byte[])buffer).length-requested)return null;
        Source source=findUiSource(dataSource);
        UiReadCall frame=new UiReadCall(uiReadStack.get(),dataSource,buffer,offset,
            requested,source==null?-1L:source.uiOpenSerial,epoch);
        uiReadStack.set(frame);
        return frame;
    }

    void abandonUiRead(UiReadCall frame) {
        if(frame==null||uiReadStack.get()!=frame)return;
        if(frame.parent==null)uiReadStack.remove();else uiReadStack.set(frame.parent);
    }

    /** Attribute only one positive child that returned the SAME byte array,
     * offset and count through the synchronous outer call. No content is
     * inspected, no timing/last-URL inference, and no positive prefetch alone. */
    synchronized void completeUiRead(UiReadCall frame,int bytes,long epoch,boolean enabled) {
        if(frame==null||uiReadStack.get()!=frame)return;
        try {
            if(bytes<=0||bytes>frame.requested)return;
            Source source=findUiSource(frame.source);
            String proof=null;
            if(enabled&&frame.epoch==epoch&&source!=null&&source.uiOpenEnabled
                    &&source.uiOpenEpoch==epoch&&source.uiOpenSerial==frame.openSerial) {
                if(source.uiDirectId!=null) {
                    proof=source.uiDirectId;
                    if(frame.conflictingChildren||frame.observedChildId!=null&&!proof.equals(frame.observedChildId))
                        source.uiReturnedConflict=true;
                } else if(frame.positiveChildren==1&&frame.childBytes==bytes)
                    proof=frame.childId;
                String openedChild=exactPositiveOpenedChild(source,epoch);
                boolean viaOpenedChild=proof==null&&openedChild!=null;
                if(proof==null)proof=openedChild;
                else if(openedChild!=null&&!proof.equals(openedChild))source.uiReturnedConflict=true;
                if(frame.conflictingChildren&&(proof!=null||source.uiReturnedId!=null))source.uiReturnedConflict=true;
                if(proof!=null&&frame.observedChildId!=null&&!proof.equals(frame.observedChildId))
                    source.uiReturnedConflict=true;
                if(proof!=null&&source.uiReturnedId!=null&&!proof.equals(source.uiReturnedId))
                    source.uiReturnedConflict=true;
                if(source.uiReturnedConflict)proof=null;
                if(proof!=null) {
                    source.uiReturnedId=proof;source.uiReturnedEpoch=epoch;
                    source.uiReturnedViaOpenChild=viaOpenedChild;
                }
            }
            UiReadCall parent=frame.parent;
            if(parent!=null) {
                parent.positiveChildren++;
                if(proof!=null) {
                    if(parent.observedChildId!=null&&!proof.equals(parent.observedChildId))
                        parent.conflictingChildren=true;
                    parent.observedChildId=proof;
                }
                if(parent.positiveChildren==1&&parent.source!=frame.source
                        &&parent.buffer==frame.buffer&&parent.offset==frame.offset
                        &&parent.epoch==epoch&&bytes<=parent.requested) {
                    parent.childId=proof;parent.childBytes=bytes;
                } else {parent.childId=null;parent.childBytes=0;}
            }
        }finally {abandonUiRead(frame);}
    }

    /** One UI wake per positive signed open, independent of bounded logging. */
    synchronized boolean takeUiReadWake(Object dataSource,long ownerEpoch) {
        Source source=findUiSource(dataSource);
        if(source==null||source.uiWakeSent)return false;
        String id=source.uiReturnedId!=null?source.uiReturnedId:source.uiPublisherId;
        if(!hasExactUiRead(dataSource,id,ownerEpoch))return false;
        source.uiWakeSent=true;
        return true;
    }

    /** A1-606: keep an observed audio moderation wait by verified Publisher
     * ID within the same authenticated session scope, independently of selection
     * revisions and Stop/Start. A first APPROVED for an untracked song remains normal.
     * Only the exact, current selected-playback witness may release a wait.
     * Request/proposal status is deliberately not an input. */
    static final class UiApprovalTransition {
        private static final int MAX_PENDING_TRACKS=512;
        // Only unresolved waits; value records whether approval was observed.
        private final java.util.LinkedHashMap<String,Boolean> waiting=
            new java.util.LinkedHashMap<>();
        private Object song;
        private long revision=-1L,ownerEpoch=-1L;
        private String id,scope;
        private boolean approvedSeen,completed;
        private volatile boolean hasWaiting;
        boolean hasWaiting() {return hasWaiting;}

        synchronized boolean shouldHold(Object song,long revision,long ownerEpoch,
                String id,String scope,String audioStatus,boolean playbackConfirmed) {
            if(ownerEpoch<0||scope==null||scope.isEmpty()) {
                this.song=null;this.id=null;this.scope=null;
                this.revision=-1L;this.ownerEpoch=-1L;
                approvedSeen=completed=false;waiting.clear();hasWaiting=false;
                return false;
            }
            if(!scope.equals(this.scope)) {
                waiting.clear();hasWaiting=false;
                this.song=null;this.id=null;this.revision=-1L;
                this.ownerEpoch=ownerEpoch;this.scope=scope;
                approvedSeen=completed=false;
            }
            if(this.song!=song||this.revision!=revision||this.ownerEpoch!=ownerEpoch
                    ||id!=null&&this.id!=null&&!id.equals(this.id)) {
                this.song=song;this.revision=revision;this.id=null;
                this.ownerEpoch=ownerEpoch;
                approvedSeen=completed=false;
            }
            // A navigation gap or missing exact ID cannot clear or transfer a wait.
            if(song==null||revision<0||id==null||id.isEmpty())return false;
            this.id=id;
            if(playbackConfirmed) {
                approvedSeen=true;completed=true;waiting.remove(id);
                hasWaiting=!waiting.isEmpty();
                return false;
            }
            if("approved".equals(audioStatus)) {
                approvedSeen=true;
                if(waiting.containsKey(id))waiting.put(id,true);
            } else if("pending".equals(audioStatus)&&!approvedSeen&&!completed
                    &&!waiting.containsKey(id)) {
                if(waiting.size()>=MAX_PENDING_TRACKS)
                    waiting.remove(waiting.keySet().iterator().next());
                waiting.put(id,false);
            } else if("none".equals(audioStatus)&&!approvedSeen
                    &&!Boolean.TRUE.equals(waiting.get(id))) {
                waiting.remove(id);
            }
            hasWaiting=!waiting.isEmpty();
            return waiting.containsKey(id)&&!completed;
        }
    }

    /** In-memory UI latch only. It cannot confer permission or affect audio. */
    static final class UiPlaybackLatch {
        private Object song,session;
        private long revision=-1L,ownerEpoch=-1L;
        private String id,scope;
        synchronized boolean confirm(Object song,long revision,long ownerEpoch,
                String id,String scope,Object session,boolean playing,boolean exactRead) {
            if(song==null||revision<0||ownerEpoch<0||id==null||scope==null
                    ||scope.isEmpty()||session==null||!playing||!exactRead)return false;
            if(matches(song,revision,ownerEpoch,id,scope)&&this.session==session)return false;
            this.song=song;this.revision=revision;this.ownerEpoch=ownerEpoch;
            this.id=id;this.scope=scope;this.session=session;
            return true;
        }
        synchronized boolean matches(Object song,long revision,long ownerEpoch,
                String id,String scope) {
            return song!=null&&this.song==song&&this.revision==revision
                &&this.ownerEpoch==ownerEpoch&&id!=null&&id.equals(this.id)
                &&scope!=null&&scope.equals(this.scope);
        }
        /** A1-611: read-only presentation evidence from the already proven
         * selected source. Catalogue/metadata candidates are NOT the authority
         * for this latch. A conflicting independently bound ID fails closed.
         * Never returns an ID for an action or a network/audio lookup. */
        synchronized String confirmedPublisherFor(Object song,long revision,long ownerEpoch,
                String scope,Object selectedSession,String exactBoundPublisher) {
            if(selectedSession==null||this.session!=selectedSession
                    ||!matches(song,revision,ownerEpoch,this.id,scope)
                    ||exactBoundPublisher!=null&&!exactBoundPublisher.equals(this.id))return null;
            return this.id;
        }
        synchronized boolean confirmedFor(Object song,long revision,long ownerEpoch,
                String id,String scope) {
            if(matches(song,revision,ownerEpoch,id,scope))return true;
            if(this.song==song&&this.revision==revision&&this.ownerEpoch==ownerEpoch
                    &&java.util.Objects.equals(this.scope,scope)
                    &&id!=null&&this.id!=null&&!id.equals(this.id)) {
                this.song=null;this.session=null;this.id=null;this.scope=null;
                this.revision=-1L;this.ownerEpoch=-1L;
            }
            return false;
        }
        synchronized void invalidateUnless(Object song,long revision,long ownerEpoch,
                String scope,Object session) {
            if(this.song==song&&this.revision==revision&&this.ownerEpoch==ownerEpoch
                    &&java.util.Objects.equals(this.scope,scope)&&this.session==session)return;
            this.song=null;this.session=null;this.id=null;this.scope=null;
            this.revision=-1L;this.ownerEpoch=-1L;
        }
    }

    /** Called only for a positive actual byte read; reports each open once. */
    synchronized String firstPositiveRead(Object dataSource,int bytes,
            boolean nativeAlternate,long observedEpoch,boolean ownerEnabled) {
        if(dataSource==null || bytes<=0)return null;
        Source source=ensure(dataSource);
        if(source==null || source.readObserved)return null;
        source.readObserved=true;
        if(ownerEnabled&&source.uiOpenEnabled) {
            source.uiReadEpoch=observedEpoch;
            source.uiReadEnabled=true;
        } else if(source.uiReadEnabled) {
            source.uiReadEnabled=false;
            source.uiReadEpoch=-1L;
        }
        String kind=nativeAlternate?"CELIKOM":source.kind;
        if(!source.recordThisOpen || !permit(observedEpoch))return null;
        return record("READ","SRC_"+source.id+"_SEL_"+source.selectionGeneration
            +"_OPEN_"+(source.openObserved?mode(source.openedEnabled):"UNKNOWN")
            +"_OPEN_EPOCH_"+source.openedEpoch
            +"_BIRTH_EPOCH_"+source.setterBirthEpoch
            +"_READ_"+mode(ownerEnabled)+"_READ_EPOCH_"+observedEpoch
            +"_KIND_"+kind
            +"_PATCH_"+source.patchOrdinal+"_PATCH_EPOCH_"+source.patchEpoch
            +"_JOIN_"+(source.selectionGeneration>=0L?"EXACT":"UNBOUND"),
            source.diagnosticOriginSuffix);
    }
}
