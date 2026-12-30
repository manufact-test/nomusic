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
        boolean uiOpenEnabled,uiReturnedConflict;
        String uiDirectId,uiReturnedId;
        long uiReturnedEpoch=-1L;
        long lastRecordedEpoch=Long.MIN_VALUE;
        long lastRecordedGeneration=Long.MIN_VALUE;
        int recordedOpens;
        boolean recordThisOpen;
        Source(Object obj,long id) { this.ref=new WeakReference<>(obj); this.id=id; }
    }

    /** Only the live synchronous read stack; never retain audio buffers. */
    static final class UiReadCall {
        final UiReadCall parent;
        final Object source,buffer;
        final int offset,requested;
        final long openSerial,epoch;
        int positiveChildren;
        String childId;
        int childBytes;
        UiReadCall(UiReadCall parent,Object source,Object buffer,int offset,
                int requested,long openSerial,long epoch) {
            this.parent=parent;this.source=source;this.buffer=buffer;this.offset=offset;
            this.requested=requested;this.openSerial=openSerial;this.epoch=epoch;
        }
    }
    private final ThreadLocal<UiReadCall> uiReadStack=new ThreadLocal<>();

    private final ArrayList<GrantDigest> grants=new ArrayList<>();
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
    }

    private GrantDigest exactlyPatched(String uri) {
        byte[] value=digest(uri);
        if(value==null) return null;
        for(GrantDigest grant:grants)
            if(Arrays.equals(grant.digest,value)) return grant;
        return null;
    }

    private Source find(Object instance) {
        if(instance==null) return null;
        for(Source source:sources)
            if(source.ref.get()==instance) return source;
        return null;
    }

    private Source findUiSource(Object instance) {
        Source legacy=find(instance);
        if(legacy!=null)return legacy;
        if(instance!=null)
            for(Source source:uiOnlySources)if(source.ref.get()==instance)return source;
        return null;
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

    /** UI-only flush before explicit mode switch; bounded by MAX_EVENTS. */
    synchronized String[] drainForModeBoundary() {
        String[] result=pendingControlBoundaryEvidence.toArray(new String[0]);
        pendingControlBoundaryEvidence.clear();
        return result;
    }

    private String record(String event,String detail) {
        String line=event+"_"+detail;
        if(pendingControlBoundaryEvidence.size()<MAX_EVENTS)
            pendingControlBoundaryEvidence.add(line);
        return detail;
    }

    /**
     * Called AFTER a successful original publisher open() or native alternate
     * open(), using the mode captured immediately BEFORE the I/O attempt.
     */
    synchronized String opened(Object dataSource,String actualUc2Uri,
            boolean nativeAlternate,long ownerEpoch,boolean ownerEnabled) {
        Source source=ensure(dataSource);
        if(source==null)return null;
        source.openObserved=true;
        source.readObserved=false;
        source.openedEpoch=ownerEpoch;
        source.openedEnabled=ownerEnabled;
        GrantDigest exact=nativeAlternate?null:exactlyPatched(actualUc2Uri);
        source.kind=nativeAlternate || exact!=null?"CELIKOM":"UNKNOWN";
        source.patchOrdinal=exact==null?0L:exact.ordinal;
        source.patchEpoch=exact==null?-1L:exact.epoch;
        source.uiPublisherId=exact==null?null:exact.publisherId;
        source.uiReadEpoch=-1L;
        source.uiReadEnabled=false;
        source.uiWakeSent=false;
        rememberUiOpen(source,exact,ownerEpoch,ownerEnabled);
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
        return record("OPEN","SRC_"+source.id+"_SEL_"+source.selectionGeneration
            +"_OPEN_"+mode(ownerEnabled)+"_EPOCH_"+ownerEpoch
            +"_BIRTH_EPOCH_"+source.setterBirthEpoch+"_KIND_"+source.kind
            +"_PATCH_"+source.patchOrdinal+"_PATCH_EPOCH_"+source.patchEpoch
            +"_JOIN_"+(source.selectionGeneration>=0L?"EXACT":"UNBOUND"));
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
        Source source=find(selectedDataSource);
        return directUiRead(source,publisherId,ownerEpoch)
            ||source!=null&&publisherId!=null&&publisherId.equals(source.uiReturnedId)
                &&source.uiOpenEnabled&&source.uiOpenEpoch==ownerEpoch
                &&source.uiReturnedEpoch==ownerEpoch&&!source.uiReturnedConflict;
    }

    private void rememberUiOpen(Source source,GrantDigest exact,long epoch,boolean enabled) {
        source.uiOpenSerial++;
        source.uiOpenEpoch=epoch;source.uiOpenEnabled=enabled;
        source.uiDirectId=exact!=null&&exact.epoch==epoch?exact.publisherId:null;
        source.uiReturnedId=null;source.uiReturnedEpoch=-1L;
        source.uiReturnedConflict=false;source.uiWakeSent=false;
    }

    /** Other publisher CC2 implementations use the existing read-only hook.
     * Do not change their legacy Mode/Start/Stop evidence at all. */
    synchronized void observeUiOnlyOpen(Object dataSource,String actualUri,
            long epoch,boolean enabled) {
        Source source=ensureUiOnlySource(dataSource);
        if(source!=null)rememberUiOpen(source,exactlyPatched(actualUri),epoch,enabled);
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
                    if(frame.positiveChildren==1&&frame.childId!=null&&!proof.equals(frame.childId))
                        source.uiReturnedConflict=true;
                } else if(frame.positiveChildren==1&&frame.childBytes==bytes)
                    proof=frame.childId;
                if(proof!=null&&source.uiReturnedId!=null&&!proof.equals(source.uiReturnedId))
                    source.uiReturnedConflict=true;
                if(source.uiReturnedConflict)proof=null;
                if(proof!=null) {
                    source.uiReturnedId=proof;source.uiReturnedEpoch=epoch;
                }
            }
            UiReadCall parent=frame.parent;
            if(parent!=null) {
                parent.positiveChildren++;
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
        source.uiReadEpoch=observedEpoch;
        source.uiReadEnabled=ownerEnabled;
        String kind=nativeAlternate?"CELIKOM":source.kind;
        if(!source.recordThisOpen || !permit(observedEpoch))return null;
        return record("READ","SRC_"+source.id+"_SEL_"+source.selectionGeneration
            +"_OPEN_"+(source.openObserved?mode(source.openedEnabled):"UNKNOWN")
            +"_OPEN_EPOCH_"+source.openedEpoch
            +"_BIRTH_EPOCH_"+source.setterBirthEpoch
            +"_READ_"+mode(ownerEnabled)+"_READ_EPOCH_"+observedEpoch
            +"_KIND_"+kind
            +"_PATCH_"+source.patchOrdinal+"_PATCH_EPOCH_"+source.patchEpoch
            +"_JOIN_"+(source.selectionGeneration>=0L?"EXACT":"UNBOUND"));
    }
}
