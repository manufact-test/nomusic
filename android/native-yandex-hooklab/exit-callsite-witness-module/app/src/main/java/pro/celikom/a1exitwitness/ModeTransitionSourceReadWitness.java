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
 * when its own read returned > 0. No URL, track ID, payload or credential is
 * logged or retained (only ephemeral SHA-256 digests and weak object identity).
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
    private static volatile ModeTransitionSourceReadWitness active;
    private static volatile Runnable uiStatusListener;

    private static final class GrantDigest {
        final byte[] digest;
        final long epoch;
        final long ordinal;
        GrantDigest(byte[] digest,long epoch,long ordinal) {
            this.digest=digest; this.epoch=epoch;this.ordinal=ordinal;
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
        long lastRecordedEpoch=Long.MIN_VALUE;
        long lastRecordedGeneration=Long.MIN_VALUE;
        int recordedOpens;
        boolean recordThisOpen;
        Source(Object obj,long id) { this.ref=new WeakReference<>(obj); this.id=id; }
    }

    private final ArrayList<GrantDigest> grants=new ArrayList<>();
    private final ArrayList<Source> sources=new ArrayList<>();
    private final ArrayList<SetterBirth> setterBirths=new ArrayList<>();
    private Source selectedSource;
    private long selectedGeneration=-1L;

    ModeTransitionSourceReadWitness() {
        active=this;
    }

    static void setUiStatusListener(Runnable listener) {
        uiStatusListener=listener;
    }

    static boolean hasCurrentSelectedCelikomPositiveRead(long expectedOwnerEpoch) {
        ModeTransitionSourceReadWitness current=active;
        return current!=null&&current.hasCurrentSelectedCelikomPositiveReadLocked(
            expectedOwnerEpoch);
    }

    private synchronized boolean hasCurrentSelectedCelikomPositiveReadLocked(
            long expectedOwnerEpoch) {
        if(expectedOwnerEpoch<0L||selectedGeneration<0L)return false;
        Source source=selectedSource;
        return source!=null&&source.ref.get()!=null
            &&source.selectionGeneration==selectedGeneration
            &&source.openedEpoch==expectedOwnerEpoch&&source.openedEnabled
            &&source.readObserved&&"CELIKOM".equals(source.kind)
            &&source.patchOrdinal>0L&&source.patchEpoch==expectedOwnerEpoch;
    }

    private static void notifyUiStatusListener() {
        Runnable listener=uiStatusListener;
        if(listener!=null) {
            try {listener.run();}catch(Throwable ignored) {}
        }
    }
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
        byte[] value=digest(url);
        if(value==null) return;
        for(int i=grants.size()-1;i>=0;i--)
            if(Arrays.equals(grants.get(i).digest,value)) grants.remove(i);
        grants.add(new GrantDigest(value,epoch,++nextPatch));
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
        boolean selectedChanged=selectedSource!=source
            ||selectedGeneration!=setterGeneration;
        if(source.selectionGeneration!=setterGeneration) {
            // A new selected-source generation cannot inherit bytes consumed
            // by the previous generation, even when Exo reuses the DataSource.
            source.openObserved=false;
            source.readObserved=false;
            source.openedEpoch=-1L;
            source.openedEnabled=false;
            source.kind="UNKNOWN";
            source.patchOrdinal=0L;
            source.patchEpoch=-1L;
            source.recordThisOpen=false;
        }
        source.selectionGeneration=setterGeneration;
        source.setterBirthEpoch=-1L;
        for(SetterBirth birth:setterBirths)
            if(birth.source.get()==nativeSource) {
                source.setterBirthEpoch=birth.epoch;
                break;
            }
        selectedSource=source;
        selectedGeneration=setterGeneration;
        if(selectedChanged)notifyUiStatusListener();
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

    /** Called only for a positive actual byte read; reports each open once. */
    synchronized String firstPositiveRead(Object dataSource,int bytes,
            boolean nativeAlternate,long observedEpoch,boolean ownerEnabled) {
        if(dataSource==null || bytes<=0)return null;
        Source source=ensure(dataSource);
        if(source==null || source.readObserved)return null;
        source.readObserved=true;
        if(source==selectedSource&&source.selectionGeneration==selectedGeneration)
            notifyUiStatusListener();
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
