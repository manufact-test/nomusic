package pro.celikom.a1exitwitness;

import pro.celikom.yandex.nativehooklab.NativeGrantContract;

import java.lang.ref.WeakReference;
import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Constructor;
import java.util.ArrayList;

/**
 * NAV17 / signed 2025.10.4. Primarily passive, in-process identities for exact
 * LmQ8.catch -> androidx.media3.exoplayer.b.package -> b.g -> LR29.read.
 *
 * This never opens, reads or persists stream contents or private metadata.
 * Reference equality is ONLY Java ==; no equals/hashCode/toString is called.
 * This is NOT a currently selected track/edition or audible decoder proof.
 */
final class NativeRendererStreamEvidence {
    private static final int MAX_HANDLES = 12;
    private static final int MAX_HOT_READ_OBSERVATIONS = 256;
    private static final int MAX_READS_PER_ATTACH = 8;
    private static final int MAX_LATE_READ_OBSERVATIONS = 128;
    private static final int MAX_LATE_READS_PER_PHASE = 8;
    private static final int MAX_COUNT = 1000;

    static final class Scope {
        final Object renderer, holder;
        final Scope parent;
        Scope(Object renderer, Object holder, Scope parent) {
            this.renderer=renderer;
            this.holder=holder;
            this.parent=parent;
        }
    }
    /**
     * A second, exact 2025 renderer attachment caller: b.super(lQ8, formats,
     * LR29, flags...). Counts callsite relation only, never source contents.
     * This is a caller discriminator, NOT an active-audio assertion.
     */
    static final class CallerFrame {
        final Object renderer, stream;
        final CallerFrame parent;
        CallerFrame(Object renderer,Object stream,CallerFrame parent) {
            this.renderer=renderer;
            this.stream=stream;
            this.parent=parent;
        }
    }
    /** Signed 2025 Exo engine e.catch(Lxh6;IZJ)V holder lifetime only. */
    static final class EngineFrame {
        final Object engine,holder;
        final EngineFrame parent;
        EngineFrame(Object engine,Object holder,EngineFrame parent) {
            this.engine=engine;
            this.holder=holder;
            this.parent=parent;
        }
    }
    private static final class Link {
        final WeakReference<Object> renderer, holder, stream;
        Link(Object renderer,Object holder,Object stream) {
            this.renderer=new WeakReference<>(renderer);
            this.holder=new WeakReference<>(holder);
            this.stream=new WeakReference<>(stream);
        }
    }
    // NAV28: one live native e.h.SLOT_B (queue-holder) -> renderer/stream
    // association, never promoted to selected-song/audio-content identity.
    private static final class LiveQueueLink {
        final WeakReference<Object> engine,holder,renderer,stream;
        LiveQueueLink(Object engine,Object holder,Object renderer,Object stream) {
            this.engine=new WeakReference<>(engine);
            this.holder=new WeakReference<>(holder);
            this.renderer=new WeakReference<>(renderer);
            this.stream=new WeakReference<>(stream);
        }
    }
    // Result of the exact signed LmQ8.try(holder, renderer) comparator.
    // Weak identity only; never exported. Stream is captured through the
    // already-proven renderer getter so reattach/reuse cannot inherit a stale
    // true result for a different stream.
    private static final class ComparatorLink {
        final WeakReference<Object> holder, renderer, stream;
        final boolean result;
        ComparatorLink(Object holder,Object renderer,Object stream,boolean result) {
            this.holder=new WeakReference<>(holder);
            this.renderer=new WeakReference<>(renderer);
            this.stream=new WeakReference<>(stream);
            this.result=result;
        }
    }

    // NAV29: source lineage from exact TrackWrapper-bearing cA9 method
    // through the native Player source setter into the CURRENT live Lo96.
    // Only bounded weak Java reference identity; no IDs, metadata or bytes.
    static final class TrackPlayerScope {
        final Object wrapper;
        final TrackPlayerScope parent;
        TrackPlayerScope(Object wrapper,TrackPlayerScope parent) {
            this.wrapper=wrapper;
            this.parent=parent;
        }
    }
    private static final class PlayerSourceLink {
        final WeakReference<Object> wrapper,source;
        boolean conflicted;
        PlayerSourceLink(Object wrapper,Object source) {
            this.wrapper=new WeakReference<>(wrapper);
            this.source=new WeakReference<>(source);
        }
    }
    // NAV30 signed candidate: associate the original Lp96.goto returned
    // Lwh6 adapter with the exact Lo96 returned by its own synchronous
    // Lp96.transient call on the SAME receiver. No class-name guesses or
    // reading media values. A stale/ambiguous frame never becomes evidence.
    static final class NativePeriodAdapterScope {
        final Object owner,requestedPeriodId;
        final NativePeriodAdapterScope parent;
        Object factoryPeriod,factoryPeriodId;
        boolean ambiguous;
        NativePeriodAdapterScope(Object owner,Object requestedPeriodId,
                NativePeriodAdapterScope parent) {
            this.owner=owner;
            this.requestedPeriodId=requestedPeriodId;
            this.parent=parent;
        }
    }
    private static final class NativePeriodAdapterLink {
        final WeakReference<Object> returnedPeriod, exactLo96,periodId,sourceAtCreation;
        final long originalSetterGenerationAtFactory;
        boolean periodIdConflicted;
        NativePeriodAdapterLink(Object returned,Object inner,Object originalPeriodId,
                Object originalSourceAtCreation,long originalSetterGenerationAtFactory) {
            this.returnedPeriod=new WeakReference<>(returned);
            this.exactLo96=new WeakReference<>(inner);
            this.periodId=new WeakReference<>(originalPeriodId);
            this.sourceAtCreation=new WeakReference<>(originalSourceAtCreation);
            this.originalSetterGenerationAtFactory=originalSetterGenerationAtFactory;
        }
    }
    // Some signed #120 periods reach o96 through a constructor path that does
    // not execute the observed p96 adapter pair. Capture only the exact
    // constructor PeriodID reference; source/selection are revalidated later
    // from o96's signed source field and the current successful setter epoch.
    private static final class NativeOriginalPeriodBirth {
        final WeakReference<Object> period,periodId;
        final long setterGenerationAtBirth;
        boolean conflicted;
        NativeOriginalPeriodBirth(Object period,Object periodId,long generation) {
            this.period=new WeakReference<>(period);
            this.periodId=new WeakReference<>(periodId);
            this.setterGenerationAtBirth=generation;
        }
    }
    private static final class PeriodIdEvidence {
        final Object periodId;
        final long setterGeneration;
        final boolean fromFactory;
        PeriodIdEvidence(Object periodId,long generation,boolean fromFactory) {
            this.periodId=periodId;
            this.setterGeneration=generation;
            this.fromFactory=fromFactory;
        }
    }
    private final ThreadLocal<NativePeriodAdapterScope> inPeriodAdapter=new ThreadLocal<>();
    private final ArrayList<NativePeriodAdapterLink> periodAdapters=new ArrayList<>();
    private final ArrayList<NativeOriginalPeriodBirth> originalPeriodBirths=new ArrayList<>();
    private int periodAdapterHook,periodFactoryHook;
    private int periodAdapterScopeEnter,periodFactoryInScope,periodFactoryConflict;
    private int periodAdapterLinkCreated,periodAdapterMapped,periodAdapterUnmapped;
    private int livePeriodHolderMissing,livePeriodWrappedMissing,livePeriodNonLo96;
    private int livePeriodDirectLo96,livePeriodSourceNull,livePeriodReflectionFailed;
    // NAV33: exact publisher Lo96 held directly, without Lup1 wrapper.
    private int directHolderSourcePresent,directHolderSourceNull;
    // NAV31: sampled ONLY at exact publisher-proven Lxh6.if() selection
    // and on the already live slot/renderer reference. Phase observations
    // are diagnostics, never proof of selected track/edition or PCM.
    private int holderSelectHook;
    private int selectEnterExact,selectEnterNull,selectEnterOther,selectEnterFail;
    private int selectExitExact,selectExitNull,selectExitOther,selectExitFail;
    private int attachPeriodExact,attachPeriodNull,attachPeriodOther,attachPeriodFail;
    private int livePeriodHolderNull,livePeriodHolderOther;
    private int priorSelectedExactCleared,priorSelectedExactPresent,priorSelectedWeakLost;
    private static final class HolderSelectionLink {
        final WeakReference<Object> holder,wrapper;
        HolderSelectionLink(Object holder,Object wrapper) {
            this.holder=new WeakReference<>(holder);
            this.wrapper=new WeakReference<>(wrapper);
        }
    }
    private final ArrayList<HolderSelectionLink> holderSelectionLinks=new ArrayList<>();
    // NAV32: owner NAV31 phone observed OTHER (not NULL, not Lup1)
    // at select ENTER/EXIT, live SLOT_B attach and started audio read.
    // Classify only known publisher interface wh6 and exact Lo96.
    // Weak identity is restricted to one exact original holder reference;
    // matching NEVER proves selected Track/Album/edition/queue generation.
    private Class<?> publisherMediaPeriodInterface;
    private int otherSelectEnterPeriod,otherSelectExitPeriod,otherAttachPeriod;
    private int otherReadPeriod,otherReadNotPeriod,otherReadLo96;
    private int otherReadSameNameDifferentLoader;
    private int otherSelectReadSame,otherSelectReadDifferent;
    private int otherSelectReadWeakLost,otherSelectReadNoHistory;
    private int otherAttachReadSame,otherAttachReadDifferent;
    private int otherAttachReadWeakLost,otherAttachReadNoHistory;
    private final ArrayList<HolderSelectionLink> otherSelectedLinks=new ArrayList<>();
    private final ArrayList<HolderSelectionLink> otherAttachedLinks=new ArrayList<>();
    private final ThreadLocal<TrackPlayerScope> inPlayerTrack=new ThreadLocal<>();
    private final ArrayList<PlayerSourceLink> playerSources=new ArrayList<>();
    private Field holderWrapperField,wrapperPeriodField,periodSourceField;
    private Field wrapperAdaptersField,adapterChildStreamField;
    private Class<?> exactWrapperClass,exactPeriodClass,exactPeriodIdClass,
        exactAdapterClass,sampleStreamClass;
    private int periodStreamAdapterHook;
    private int periodAdapterRendererStreamMatch,periodAdapterRendererStreamDifferent;
    private int periodAdapterRendererStreamUnavailable,periodAdapterChildStreamPresent;
    // BETA82: direct signed Lo96 has no Lup1 adapter. The signed static
    // verifier proves Lo96.case forwards the ORIGINAL holder LR29[] unchanged.
    // These are reference-only same-callback buckets, not decoder or audio GO.
    private int directLo96CurrentStreamEosUnknown,directLo96CurrentStreamNonEos;
    private int directLo96CurrentStreamDifferent,directLo96CurrentStreamUnavailable;
    private int directLo96CurrentStreamNotSelected,directLo96CurrentStreamNotTarget;
    interface ExactCurrentTargetSourceBatchEvidence { boolean exact(Object source); }
    private ExactCurrentTargetSourceBatchEvidence exactCurrentTargetSourceBatchEvidence;
    synchronized void setExactCurrentTargetSourceBatchEvidence(
            ExactCurrentTargetSourceBatchEvidence proof) {
        exactCurrentTargetSourceBatchEvidence=proof;
    }
    private int periodAdapterChildStreamMissing,periodAdapterStartedNonEosSourceMatch;
    private int originalPeriodPrepareHook;
    interface OriginalPeriodBeforePrepareObserver {
        void beforeOriginalPeriodPrepare(long generation,Object originalTrack,
                Object originalAlbum,Object originalSource,Object originalPeriod,
                Object originalDataSourceCandidate);
        // Read-only overload. Existing observers remain source-compatible and
        // admission continues to use the exact same original callback.
        default void beforeOriginalPeriodPrepare(long generation,Object originalTrack,
                Object originalAlbum,Object originalSource,Object originalPeriod,
                Object originalDataSourceCandidate,long positionUs) {
            beforeOriginalPeriodPrepare(generation,originalTrack,originalAlbum,
                originalSource,originalPeriod,originalDataSourceCandidate);
        }
        void beforeUnverifiedOriginalPeriodPrepare();
    }
    interface OriginalPrePrepareSourceInstanceEvidence {
        Object exact(Object wrapper,Object originalTrack,Object originalAlbum);
    }
    private OriginalPrePrepareSourceInstanceEvidence originalPrePrepareSourceEvidence;
    synchronized void setOriginalPrePrepareSourceInstanceEvidence(
            OriginalPrePrepareSourceInstanceEvidence evidence) {
        originalPrePrepareSourceEvidence=evidence;
    }
    private OriginalPeriodBeforePrepareObserver originalPeriodBeforePrepareObserver;
    synchronized void setOriginalPeriodBeforePrepareObserver(
            OriginalPeriodBeforePrepareObserver observer) {
        originalPeriodBeforePrepareObserver=observer;
    }
    // Existing publisher before-prepare boundary, but an INDEPENDENT read-only
    // observer: cannot seal, alter, or approve an original period. Not selected
    // queue identity; a prefetch period can also prepare.
    private OriginalPeriodBeforePrepareObserver mode0OriginalPrepareObserver;
    synchronized void setMode0OriginalPrepareObserver(
            OriginalPeriodBeforePrepareObserver observer) {
        mode0OriginalPrepareObserver=observer;
    }

    /**
     * Resolve the wrapper only from the exact MediaPeriod source field that
     * equals the SAME successful original Player setter source reference.
     * Used solely to carry that wrapper through this period's factory work.
     */
    synchronized Object[] exactOriginalSelectionForPeriod(Object period) {
        if(poisoned || period==null || exactPeriodClass==null
                || !exactPeriodClass.isInstance(period) || periodSourceField==null
                || earlySourceInFlight!=null)return null;
        final Object source;
        try {source=periodSourceField.get(period);}
        catch(Throwable ignored) {return null;}
        OriginalSetterLineage saved=exactOriginalSetterLineage;
        if(saved==null || source==null || saved.source.get()!=source)return null;
        Object[] evidence=exactEarlySetterSourceAtGeneration(source,saved.generation);
        if(evidence==null)return null;
        Object wrapper=saved.wrapper.get();
        return wrapper==null?null:new Object[]{wrapper,source};
    }

    synchronized Object exactOriginalWrapperForPeriod(Object period) {
        Object[] selection=exactOriginalSelectionForPeriod(period);
        return selection==null?null:selection[0];
    }

    /**
     * Called immediately BEFORE the signed original concrete MediaPeriod
     * prepare method. Same original source reference as the last successful
     * publisher Player setter is required. This is NOT necessarily selected
     * (prefetch is possible) and cannot authorize alternate audio alone.
     */
    synchronized boolean onOriginalPeriodBeforePrepare(Object period) {
        return onOriginalPeriodBeforePrepare(period,Long.MIN_VALUE);
    }

    synchronized boolean onOriginalPeriodBeforePrepare(Object period,long positionUs) {
        if(originalPeriodPrepareHook<=0 || originalPeriodBeforePrepareObserver==null)
            return false;
        // A real publisher prepare with NO provably matching original source
        // still closes any unresolved CELIKOM candidate for this generation.
        // This prevents a delayed ID/grant from upgrading a player that may
        // already be preparing an unknown/prefetched period.
        if(poisoned || period==null || exactPeriodClass==null
                || !exactPeriodClass.isInstance(period) || periodSourceField==null
                || earlySourceInFlight!=null) {
            sealUnverifiedOriginalPeriodPrepare();
            return false;
        }
        final Object source;
        try {source=periodSourceField.get(period);}
        catch(Throwable ignored) {
            sealUnverifiedOriginalPeriodPrepare();
            return false;
        }
        OriginalSetterLineage saved=exactOriginalSetterLineage;
        if(saved==null || source==null || saved.source.get()!=source) {
            sealUnverifiedOriginalPeriodPrepare();
            return false;
        }
        Object[] evidence=exactEarlySetterSourceAtGeneration(source,saved.generation);
        if(evidence==null) {
            sealUnverifiedOriginalPeriodPrepare();
            return false;
        }
        try {
            Object dataSourceCandidate=null;
            if(originalPrePrepareSourceEvidence!=null) {
                Object wrapper=saved.wrapper.get();
                if(wrapper!=null) {
                    try {
                        dataSourceCandidate=originalPrePrepareSourceEvidence.exact(
                            wrapper,evidence[0],evidence[1]);
                    } catch(Throwable ignored) { }
                }
            }
            originalPeriodBeforePrepareObserver.beforeOriginalPeriodPrepare(
                saved.generation,evidence[0],evidence[1],source,period,
                dataSourceCandidate,positionUs);
            // Never make this optional diagnostic observer responsible for
            // production admission, exceptions or sealing.
            if(mode0OriginalPrepareObserver!=null) {
                try {
                    mode0OriginalPrepareObserver.beforeOriginalPeriodPrepare(
                        saved.generation,evidence[0],evidence[1],source,
                        period,dataSourceCandidate,positionUs);
                } catch(Throwable ignored) { }
            }
            return true;
        } catch(Throwable ignored) {
            sealUnverifiedOriginalPeriodPrepare();
            return false;
        }
    }
    private void sealUnverifiedOriginalPeriodPrepare() {
        try { originalPeriodBeforePrepareObserver.beforeUnverifiedOriginalPeriodPrepare(); }
        catch(Throwable ignored) { }
    }
    private int trackPlayerScopeHook,nativeSourceSetterHook,livePeriodSourceHook;
    private int trackPlayerScopeEnter,playerSourceSameScope,playerSourceUnscoped;
    private int playerSourceConflict,livePeriodResolved,livePeriodUnavailable;
    private int livePeriodSourceMatched,livePeriodSourceDifferent,livePeriodSourceNoLink;
    // NAV50: join the live SLOT_B MediaPeriod's exact wrapper to its already
    // created Exo DataSource, then compare that identity with the route that
    // has actually returned alternate bytes. This is observation only.
    private int liveRendererAlternateSourceReadSame;
    private int liveRendererAlternateSourceReadSameCurrentPeriod;
    private int liveRendererAlternateSourceReadSameCurrentPeriodNonEos;
    private int liveRendererAlternateSourceReadSameCurrentPeriodEosUnknown;
    private int liveRendererAlternateSourceReadSameNoPeriodId;
    private int liveRendererAlternateSourceArmedNoReadCurrentPeriod;
    private int liveRendererAlternateSourceArmedNoReadNoPeriodId;
    private int liveRendererAlternateSourceDifferentCurrentPeriod;
    private int liveRendererAlternateSourceDifferentNoPeriodId;
    private int liveRendererAlternateSourceNoRouteCurrentPeriod;
    private int liveRendererAlternateSourceNoRouteNoPeriodId;
    private int liveRendererAlternateSourceDataSourceUnresolvedCurrentPeriod;
    private int liveRendererAlternateSourceDataSourceUnresolvedNoPeriodId;
    private int liveRendererAlternateSourceSlotOrPeriodChanged;
    private int liveRendererAlternateSourceEvidenceError;
    // BETA98: -3 means RESULT_NOTHING_READ, never a decoder sample.
    // The following counters observe only exact prestarted current holder
    // source-vs-ALT-route identity without changing source/admission state.
    private int prestartMinus3AltReadSameCurrentPeriod;
    private int prestartMinus3AltArmedCurrentPeriod;
    private int prestartMinus3AltDifferentCurrentPeriod;
    private int prestartMinus3AltNoRouteCurrentPeriod;
    private int prestartMinus3AltDataSourceUnresolved;
    private int prestartMinus3AltStatusError;
    private int prestartMinus3AltNotCurrentPeriod;
    private int prestartMinus3AltSlotOrSourceChanged;
    private int prestartMinus3AltSourceUnlinked;
    private int prestartMinus3AltPeriodNotSelected;

    // BETA99: bounded readonly snapshots at the positive ALT read boundary,
    // before close(). These counters are never audio admission or S08.
    private final java.util.concurrent.atomic.AtomicInteger b99ReadsSeen=
        new java.util.concurrent.atomic.AtomicInteger();
    private int b99ProbeSamples,b99NoCurrentSlot,b99AmbiguousSlot,b99PeriodMissing;
    private int b99SelectedPeriodMissing,b99SourceUnlinked,b99DataSourceUnresolved;
    private int b99SameCurrentDataSource,b99DifferentCurrentDataSource;
    private int b99SlotOrPeriodChanged,b99ProbeUnavailable;
    // BETA100: readonly reasons when the B99 renderer-attach ledger has no
    // current SLOT_B. An un-attached owner period is never S08 or PCM proof.
    private int b100NoSlotNoAttachHistory,b100NoSlotUnmatchedAttachHistory;
    private int b100NoSlotOwnerEngineUnlinked,b100NoSlotOwnerSlotMissing;
    private int b100NoSlotOwnerPeriodOther,b100NoSlotOwnerSourceUnresolved;
    private int b100NoSlotOwnerSourceOther,b100NoSlotOwnerDataSourceUnresolved;
    private int b100NoSlotOwnerAltDataSourceSame,b100NoSlotOwnerAltDataSourceOther;
    private int b100NoSlotOwnerSlotChanged;
    // BETA101: one source-owned queue-slot snapshot at the already bounded
    // B99/B100 positive ALT read; plus a snapshot at the next original
    // source-setter attempt. Strictly observational: not S08 or PCM evidence.
    private int b101AltOwnerStreamsPresent,b101AltOwnerStreamsEmpty;
    private int b101AltOwnerStreamsUnavailable,b101AltOwnerStreamsChanged;
    private long b101LastMatchedAltGeneration=-1,b101PendingSwitchGeneration=-1;
    private int b101NextSetterAfterAltAttempt,b101NextSetterTrackAlbumSame;
    private int b101NextSetterTrackAlbumOther,b101NextSetterTrackAlbumUnavailable;
    private int b101NextSetterSourceSame,b101NextSetterSourceOther;
    private int b101NextSetterOldSlotCurrent,b101NextSetterOldSlotOther;
    private int b101NextSetterOldSlotUnavailable,b101NextSetterCommitted;
    private int b101NextSetterRejected;
    // BETA102: only the exact committed next original setter following a
    // B100 same-ALT source read AND same Track/Album, different source,
    // is eligible for later read-only renderer source comparison.
    // These are weak Java references; never route/audio-admission credentials.
    private long b102PendingNextGeneration=-1,b102FollowingGeneration=-1;
    private WeakReference<Object> b102PendingAltSource,b102PendingNextSource;
    private WeakReference<Object> b102AltSource,b102NextSource;
    private int b102FollowupAttachNextSource,b102FollowupAttachOldAltSource;
    private int b102FollowupAttachOtherSource,b102FollowupAttachUnavailable;
    private int b102FollowupStartedNonEosNextSource,b102FollowupStartedNonEosOldAltSource;
    private int b102FollowupStartedNonEosOtherSource,b102FollowupStartedNonEosUnavailable;
    // BETA103: bounded callback census for the single verified B102
    // NEXT_SOURCE renderer+SampleStream attach. All weak, source-epoch
    // scoped, read-only; these are NOT decoder output credentials.
    private WeakReference<Object> b103NextRenderer,b103NextStream;
    private WeakReference<Object> b103NextEngine,b103NextHolder;
    private long b103NextGeneration=-1;
    private boolean b103SawStartedNonEos;
    private int b103PostSetterReadBudget=0;
    private int b103PostSetterAudioCallbacks,b103PostSetterOtherRenderer;
    private int b103NextExactStreamCallbacks,b103NextNotAudio;
    private int b103NextNotStarted,b103NextStartedNoSample;
    private int b103NextStartedEosUnknown,b103NextStartedEosTrue;
    private int b103NextStartedNonEos,b103NextCurrentSlot;
    private int b103NextSlotOrPeriodOther,b103NextSlotOrPeriodUnavailable;
    private int b103NextDetachedBeforeStarted,b103NextReattachedDifferent;
    private int b103NextSupersededBeforeStarted;
    // BETA104: only exact B103 NEXT_SOURCE not-STARTED samples; no hooks/admission.
    private int b104NextState0,b104NextState1,b104NextStateOther;
    private int b104NextPrestartMinus3,b104NextPrestartMinus5;
    private int b104NextPrestartMinus4NonEos,b104NextPrestartMinus4Eos;
    private int b104NextPrestartMinus4Unknown,b104NextPrestartOtherResult;
    private int b104NextPrestartCurrentSlot,b104NextPrestartOtherSlot;
    private int b104NextPrestartSlotUnavailable;
    private int b104NextPrestartSourceNext,b104NextPrestartSourceOldAlt;
    private int b104NextPrestartSourceOther,b104NextPrestartSourceUnavailable;
    interface B99ExactSourceInstance {
        Object exact(Object originalWrapper,Object originalPlayerSource);
    }
    private B99ExactSourceInstance b99ExactSourceInstance;
    synchronized void setB99ExactSourceInstance(B99ExactSourceInstance witness) {
        b99ExactSourceInstance=witness;
    }
    // NAV34: ONLY after a strict live-original-source == scoped native
    // Player setter source, inspect the SAME tCa wrapper's Stage B album link.
    // Historical structural link; NEVER selected track, queue generation or PCM.
    interface ScOpedAlbumEvidence { int classify(Object scopedWrapper); }
    private ScOpedAlbumEvidence scopedAlbumEvidence;
    private int scopedAlbumMatch,scopedAlbumNoLink,scopedAlbumConflict;
    // NAV35: separate mutually exclusive reasons under the same exact
    // live-source guard. No identities, content, URLs or durations logged.
    private int scopedReasonWrapperAbsent,scopedReasonWrapperAmbiguous;
    private int scopedReasonTrackWeakLost,scopedReasonAlbumUnset;
    private int scopedReasonAlbumWeakLost,scopedReasonFlowMissing;
    private int scopedReasonTrackAlbumMissing,scopedReasonUnknown;
    // NAV36: finer reasons exclusively UNDER strict-source WRAPPER_ABSENT.
    private int scopedBirthNotInWindow,scopedBirthNoTrackScope;
    private int scopedBirthTrackNotInFlow,scopedBirthFlowNoAlbum;
    private int scopedBirthFlowAlbumButLinkMissing,scopedBirthAmbiguous;
    // NAV40: strictly gated by same live original period/setter source.
    private int scopedLateFlowAlbumSame,scopedLateFlowAlbumMissing;
    private int scopedLateFlowAlbumDifferent,scopedLateFlowReferenceLost;
    private int scopedCreatorBirthFlowAlbumSame;
    private int scopedCreatorBirthFlowAlbumTrackReused;
    synchronized void setScopedAlbumEvidence(ScOpedAlbumEvidence evidence) {
        scopedAlbumEvidence=evidence;
    }
    // One original-reference-only path from NAV40 creator Track+Album to
    // the exact selected native source on the SAME renderer callback.
    // No retained track/album, ID reading, PCM, replacement or second Player.
    interface ExactOriginalTrackAlbumEvidence { Object[] exact(Object wrapper); }
    interface ActiveOriginalTrackObserver {
        void observe(Object originalTrack,Object originalAlbum,Object liveSource);
    }
    interface AlternateSourceReadEvidence {
        // 1=same DataSource has positive alternate reads; 2=same but unread;
        // -1=route belongs to another DataSource; 0=no route; -2=DataSource
        // lineage unresolved. The exact original Player Source is passed only
        // as a local identity key; no source identity or media values are exported.
        int status(Object originalTrackWrapper,Object originalPlayerSource);
    }
    private ExactOriginalTrackAlbumEvidence exactOriginalTrackAlbumEvidence;
    private ActiveOriginalTrackObserver activeOriginalTrackObserver;
    // Same exact callback, but REQUIRE the actual selected wh6, current
    // PeriodID, attached child SampleStream and explicit non-EOS. This is
    // a strictly stronger read-only provenance, NOT another admission gate.
    private ActiveOriginalTrackObserver mode0StrictCurrentReadObserver;
    synchronized void setMode0StrictCurrentReadObserver(
            ActiveOriginalTrackObserver observer) {
        mode0StrictCurrentReadObserver=observer;
    }
    // BETA58: read-only independent current original-setter witness; never S08.
    interface CurrentCreatorReadProbe {
        void observe(Object track,Object album,Object source,int scopedAlbumReason);
    }
    private CurrentCreatorReadProbe currentCreatorReadProbe;
    synchronized void setCurrentCreatorReadProbe(CurrentCreatorReadProbe probe) {
        currentCreatorReadProbe=probe;
    }
    // BETA105: exact current-period Source identity only. Called from the
    // existing strict current PeriodID + SLOT_B renderer read; no new hook.
    interface CurrentPeriodSourceProbe { void observe(Object source); }
    private CurrentPeriodSourceProbe currentPeriodSourceProbe;
    synchronized void setCurrentPeriodSourceProbe(CurrentPeriodSourceProbe probe) {
        currentPeriodSourceProbe=probe;
    }
    private static final class CurrentMediaItemSourceWitness {
        final WeakReference<Object> engine,holder,period,source,item,playbackId,holderId;
        final long sourceGeneration;
        CurrentMediaItemSourceWitness(Object engine,Object holder,Object period,Object source,
                Object item,Object playbackId,Object holderId,long sourceGeneration) {
            this.engine=new WeakReference<>(engine);
            this.holder=new WeakReference<>(holder);
            this.period=new WeakReference<>(period);
            this.source=new WeakReference<>(source);
            this.item=new WeakReference<>(item);
            this.playbackId=new WeakReference<>(playbackId);
            this.holderId=new WeakReference<>(holderId);
            this.sourceGeneration=sourceGeneration;
        }
    }
    private volatile CurrentMediaItemSourceWitness currentMediaItemSourceWitness;
    private AlternateSourceReadEvidence alternateSourceReadEvidence;
    interface AdmissionPeriodReadObserver { void observe(Object period,Object source); }
    private AdmissionPeriodReadObserver admissionPeriodReadObserver;
    synchronized void setAdmissionPeriodReadObserver(AdmissionPeriodReadObserver observer) {
        admissionPeriodReadObserver=observer;
    }

    // Early original Exo Player source SETTER boundary, before vendor method
    // execution. This is not by itself source prepare/decoder or permission.
    // The only early identity is the exact creator-owned Java Track+Album.
    interface EarlyOriginalSourceEvidence { Object[] exact(Object wrapper); }
    // Only the actual issuer-annotated FileInfo/DownloadInfo proxy trackId
    // already matched to original Gp0 Track + Album + tCa key may supply it.
    // This is a candidate, NOT edition/album/decoder/grant authorisation.
    interface ExactPublisherTrackIdEvidence {
        String exact(Object wrapper,Object originalTrack,Object originalAlbum);
    }
    // True only when this exact creator-owned Track+Album has an allowlisted
    // original constructor key and its same-Track Flow emission is still pending.
    interface PublisherTrackIdPendingEvidence {
        boolean mayArriveAfterFlow(Object wrapper,Object originalTrack,Object originalAlbum);
    }
    interface EarlyOriginalSourceObserver {
        // This is invoked on EVERY original setter attempt, including a
        // missing Track/Album or an overlapping setter. No stale generation
        // may survive Next, replay or an unscoped original source.
        default void invalidated(long generation) { }
        // A rejected early attempt (unknown wrapper, overlapping setter,
        // missing original album) has no finish callback. It must still
        // cancel the unresolved native selection reserved by invalidated().
        default void rejected(long generation) { }
        // Production observers receive the exact setter wrapper as well as
        // Track/Album/Source. Keep the four-argument overload for existing
        // read-only JVM observers.
        default void pending(long generation,Object wrapper,Object track,
                Object album,Object source) {
            pending(generation,track,album,source);
        }
        default void pending(long generation,Object track,Object album,Object source) { }
        // Exact source-bound original Retrofit ID candidate if and ONLY if
        // publisher Track+Album+tCa numeric key all agree. Still no edition.
        default void originalPublisherTrackIdCandidate(long generation,String trackId) { }
        // Display-only late resolution. Must not authorize or mutate audio admission.
        default void uiPublisherTrackIdCandidate(long generation,String trackId) { }
        default void publisherTrackIdCandidatePending(long generation,boolean pending) { }
        void completed(long generation,boolean originalSetterSucceeded);
    }
    static final class EarlyOriginalSourceFrame {
        final Object wrapper,track,album,source;
        final long generation;
        final String originalPublisherTrackIdCandidate;
        final boolean publisherTrackIdCandidatePending;
        boolean invalid;
        EarlyOriginalSourceFrame(Object wrapper,Object track,Object album,
                Object source,long generation,String publisherTrackIdCandidate,
                boolean publisherTrackIdPending) {
            this.wrapper=wrapper;this.track=track;this.album=album;
            this.source=source;this.generation=generation;
            originalPublisherTrackIdCandidate=publisherTrackIdCandidate;
            publisherTrackIdCandidatePending=publisherTrackIdPending;
        }
    }
    private EarlyOriginalSourceEvidence earlyOriginalSourceEvidence;
    private ExactPublisherTrackIdEvidence exactPublisherTrackIdEvidence;
    private PublisherTrackIdPendingEvidence publisherTrackIdPendingEvidence;
    private EarlyOriginalSourceObserver earlyOriginalSourceObserver;
    private EarlyOriginalSourceFrame earlySourceInFlight;
    private long earlySourceGeneration;
    // Strong Track/Album/source refs live ONLY in the synchronous hook frame;
    // after a successful original setter only weak identity lineage is kept.
    // Never label this object as current PCM or decoder pre-prepare proof.
    private static final class OriginalSetterLineage {
        final WeakReference<Object> wrapper,track,album,source;
        final long generation;
        // Exact publisher identity candidate from the SAME successful setter;
        // never used to authorize a write to player or a grant decision.
        final String publisherTrackId;
        final boolean publisherTrackIdCandidatePending;
        volatile String latePublisherTrackId;
        OriginalSetterLineage(EarlyOriginalSourceFrame frame) {
            wrapper=new WeakReference<>(frame.wrapper);
            track=new WeakReference<>(frame.track);
            album=new WeakReference<>(frame.album);
            source=new WeakReference<>(frame.source);
            generation=frame.generation;
            publisherTrackId=frame.originalPublisherTrackIdCandidate;
            publisherTrackIdCandidatePending=frame.publisherTrackIdCandidatePending;
        }
    }
    private OriginalSetterLineage exactOriginalSetterLineage;
    // The exact publisher ExoPlayerImpl d has an OPTIONAL uniquely typed
    // internal engine e. If signed runtime shape matches, capture only its
    // Java reference at the SAME successful original source setter. This
    // allows a safe current PlaybackInfo PeriodID check before any holder is
    // attached. No guessed fields or source/queue/metadata publication.
    private Field originalPlayerEngineField;
    private static final class OriginalPlayerEngineLink {
        final WeakReference<Object> player,engine,source;
        final long setterGeneration;
        OriginalPlayerEngineLink(Object player,Object engine,Object source,long generation) {
            this.player=new WeakReference<>(player);
            this.engine=new WeakReference<>(engine);
            this.source=new WeakReference<>(source);
            this.setterGeneration=generation;
        }
    }
    private OriginalPlayerEngineLink originalPlayerEngineLink;

    /**
     * A1-367: read-only evidence for the missing same-track ORIGINAL reprepare.
     * A last successful setter is not necessarily the currently selected
     * media period. No original player/source is invoked or mutated here.
     * Emit only bounded categories, never TrackID, URLs or Java identities.
     */
    // A1-368: opt-in owner command on the EXACT publisher ExoPlayer source setter.
    // The successful signed source setter is stored only after its runtime shape
    // has been verified. A previous selection, prefetch, or unmatched holder
    // is never a valid target for a same-song original reprepare.
    private Method ownerOriginalSourceSetter;
    // A1-386: the signed Player.stop() contract is admitted only after the
    // actual publisher class exposes an unambiguous void/no-arg method.
    // The receiver is rechecked against live SLOT_B / Period / Source on click.
    private Method ownerExactPlayerStop;
    private Method ownerPlayerApplicationLooper;
    private boolean ownerOriginalReprepareInFlight;
    private Object ownerRepreparePlayer, ownerReprepareSource;

    // Inside this exact owner-only reflective invocation, the ordinary signed
    // publisher TrackWrapper scope is absent. Do not poison/advance the saved
    // source generation as if the user selected a DIFFERENT track.
    synchronized boolean isExactOwnerSourceReprepareInvocation(
            Object player,Object source) {
        return ownerOriginalReprepareInFlight
            && player!=null && player==ownerRepreparePlayer
            && source!=null && source==ownerReprepareSource;
    }

    synchronized void setOwnerOriginalSourceSetter(Method setter) {
        if(setter==null || setter.getReturnType()!=void.class
                || setter.getParameterCount()!=2
                || setter.getParameterTypes()[1]!=long.class
                || setter.getParameterTypes()[0].isPrimitive()
                || !setter.getDeclaringClass().getName()
                    .equals("androidx.media3.exoplayer.d"))
            throw new IllegalArgumentException("ORIGINAL_SETTER_SHAPE_REQUIRED");
        setter.setAccessible(true);
        ownerOriginalSourceSetter=setter;
    }

    synchronized void setOwnerExactPlayerStop(Method method) {
        setOwnerExactPlayerStop(method,null);
    }

    synchronized void setOwnerExactPlayerStop(Method method,Method applicationLooper) {
        if(method==null || ownerOriginalSourceSetter==null
                || java.lang.reflect.Modifier.isStatic(method.getModifiers())
                || method.getParameterCount()!=0
                || method.getReturnType()!=void.class
                || !method.getDeclaringClass().isAssignableFrom(
                    ownerOriginalSourceSetter.getDeclaringClass()))
            throw new IllegalArgumentException("ORIGINAL_PLAYER_STOP_SHAPE_REQUIRED");
        if(applicationLooper!=null
                &&(java.lang.reflect.Modifier.isStatic(applicationLooper.getModifiers())
                    ||applicationLooper.getParameterCount()!=0
                    ||!"android.os.Looper".equals(
                        applicationLooper.getReturnType().getName())
                    ||!applicationLooper.getDeclaringClass().isAssignableFrom(
                        ownerOriginalSourceSetter.getDeclaringClass())))
            throw new IllegalArgumentException("ORIGINAL_PLAYER_LOOPER_SHAPE_REQUIRED");
        method.setAccessible(true);
        if(applicationLooper!=null)applicationLooper.setAccessible(true);
        ownerExactPlayerStop=method;
        ownerPlayerApplicationLooper=applicationLooper;
    }

    /**
     * Stop only the publisher Player behind the CURRENT signed setter and
     * the live queue's SLOT_B/Period/Source, never a merely selected Session.
     * This is a dispatch result, not an acoustic attestation.
     */
    // Stop must run on the exact ExoPlayer application's Looper, not an
    // assumed Android main thread. Media3 exposes this through Player API.
    private boolean onExactPlayerApplicationLooper(Object player) {
        Method method=ownerPlayerApplicationLooper;
        if(player==null||method==null)return false;
        try {
            Object playerLooper=method.invoke(player);
            Class<?> looper=Class.forName("android.os.Looper");
            Object current=looper.getMethod("myLooper").invoke(null);
            return playerLooper!=null&&current==playerLooper;
        } catch(Throwable unavailable) {return false;}
    }

    /**
     * A1-408: the original cA9 selector may only be replayed for the exact
     * TrackWrapper that created the CURRENT selected original Source on this
     * exact original ExoPlayer. No MediaSession ID, sibling prefetch or
     * historical source can authorize a new source setter.
     */
    /** Read-only owner admission witness. No sensitive identifiers leave this object. */
    static final class PublisherSelectionCheck {
        final Object player;
        final String reason;
        final int depth;
        PublisherSelectionCheck(Object player,String reason,int depth) {
            this.player=player;
            this.reason=reason;
            this.depth=depth;
        }
        boolean ready() {return "READY".equals(reason) && player!=null;}
    }

    private PublisherSelectionCheck selectionRejected(String reason,int depth) {
        return new PublisherSelectionCheck(null,reason,depth);
    }

    /**
     * Only diagnose an already-denied current PeriodID. This never repairs
     * equality using names, timeline indices or a guessed parent/child UID.
     * The ordinary exact identity guard still decides admission.
     */
    private String rejectedOwnerPeriodIdReason(Object engine,Object holder) {
        if(currentEnginePlaybackInfoField==null||currentPlaybackIdField==null
                ||currentHolderInfoField==null||currentHolderIdField==null
                ||currentPeriodUidField==null||currentPeriodFirstIntField==null
                ||currentPeriodSecondIntField==null)
            return "SELECTED_PERIOD_ID_FIELDS_MISSING";
        try {
            Object info=currentEnginePlaybackInfoField.get(engine);
            Object holderInfo=currentHolderInfoField.get(holder);
            if(info==null||holderInfo==null)
                return "SELECTED_PERIOD_INFO_MISSING";
            Object a=currentPlaybackIdField.get(info);
            Object b=currentHolderIdField.get(holderInfo);
            if(a==null||b==null)return "SELECTED_PERIOD_ID_MISSING";
            Object uid=currentPeriodUidField.get(a);
            Object holderUid=currentPeriodUidField.get(b);
            if(uid==null||holderUid==null)
                return "SELECTED_PERIOD_UID_MISSING";
            if(!uid.equals(holderUid))return "SELECTED_PERIOD_UID_DIFFERENT";
            if(currentPeriodFirstIntField.getInt(a)
                    !=currentPeriodFirstIntField.getInt(b)
                    ||currentPeriodSecondIntField.getInt(a)
                    !=currentPeriodSecondIntField.getInt(b))
                return "SELECTED_PERIOD_SEQUENCE_DIFFERENT";
            return "SELECTED_PERIOD_ID_CHANGED_DURING_READ";
        }catch(Throwable ignored) {
            return "SELECTED_PERIOD_ID_REFLECTION_UNAVAILABLE";
        }
    }

    /** Diagnose a denied holder source without accepting any wrapper alias. */
    private String rejectedOwnerHolderSourceReason(Object holder,Object source) {
        if(holderWrapperField==null||wrapperPeriodField==null
                ||periodSourceField==null||exactPeriodClass==null)
            return "SELECTED_HOLDER_SOURCE_FIELDS_MISSING";
        try {
            Object nested=holderWrapperField.get(holder);
            Object period=null;
            if(exactPeriodClass.isInstance(nested))period=nested;
            else if(exactWrapperClass!=null
                    &&exactWrapperClass.isInstance(nested)) {
                Object child=wrapperPeriodField.get(nested);
                if(exactPeriodClass.isInstance(child))period=child;
            }
            if(period==null)return "SELECTED_HOLDER_PERIOD_SHAPE_UNRESOLVED";
            if(periodSourceField.get(period)!=source)
                return "SELECTED_HOLDER_ORIGINAL_SOURCE_DIFFERENT";
            return "SELECTED_HOLDER_SOURCE_CHANGED_DURING_READ";
        }catch(Throwable ignored) {
            return "SELECTED_HOLDER_SOURCE_REFLECTION_UNAVAILABLE";
        }
    }

    /**
     * One synchronized, bounded inspection per captured signed selector.
     * The result carries the already-attested original player or ONE fixed
     * reason; no metadata, IDs, positions or object identity hashes.
     *
     * A launch-time result is NOT permission to dispatch later: the owner
     * token, current song, Looper and this complete check are revalidated
     * immediately before invoking the signed selector on the player Looper.
     */
    synchronized PublisherSelectionCheck inspectExactCurrentPublisherSelection(
            String trackId,Object originalTrackWrapper,
            FreshPublisherSourceTicket before) {
        if(before==null)return selectionRejected("FRESH_TICKET_MISSING",0);
        if(originalTrackWrapper==null)
            return selectionRejected("SELECTOR_TRACK_WRAPPER_MISSING",1);
        if(trackId==null||!before.trackId.equals(trackId))
            return selectionRejected("TICKET_TRACK_ID_MISMATCH",2);
        if(poisoned||earlySourceInFlight!=null)
            return selectionRejected("SOURCE_EPOCH_UNSTABLE",3);
        String link=ownerCurrentOriginalSourceLink(trackId);
        if(!isExactCurrentSourceTrackIdentity(link))
            return selectionRejected("CURRENT_SOURCE_"+link,4);
        OriginalSetterLineage setter=exactOriginalSetterLineage;
        OriginalPlayerEngineLink owner=originalPlayerEngineLink;
        if(setter==null)return selectionRejected("SETTER_LINEAGE_MISSING",5);
        if(owner==null)return selectionRejected("PLAYER_ENGINE_LINEAGE_MISSING",5);
        Object setterWrapper=setter.wrapper.get();
        if(setterWrapper==null)
            return selectionRejected("SETTER_TRACK_WRAPPER_WEAK_LOST",6);
        if(setterWrapper!=originalTrackWrapper)
            return selectionRejected("SELECTOR_TRACK_WRAPPER_DIFFERENT",6);
        if(setter.generation!=before.previousGeneration)
            return selectionRejected("SETTER_GENERATION_DIFFERENT",7);
        Object source=setter.source.get();
        if(source==null||owner.source.get()==null)
            return selectionRejected("SETTER_SOURCE_WEAK_LOST",8);
        if(source!=before.previousSource||owner.source.get()!=before.previousSource)
            return selectionRejected("SETTER_SOURCE_DIFFERENT",8);
        if(owner.setterGeneration!=setter.generation)
            return selectionRejected("PLAYER_ENGINE_GENERATION_DIFFERENT",9);
        Object player=owner.player.get();
        Object engine=owner.engine.get();
        if(player==null)return selectionRejected("ORIGINAL_PLAYER_WEAK_LOST",10);
        if(engine==null)return selectionRejected("ORIGINAL_ENGINE_WEAK_LOST",10);
        if(originalPlayerEngineField==null)
            return selectionRejected("TYPED_ORIGINAL_ENGINE_FIELD_MISSING",11);
        if(engineQueueField==null||queueSlotBField==null||liveQueueSlotHook<=0)
            return selectionRejected("CURRENT_SLOT_B_FIELDS_MISSING",11);
        try {
            if(originalPlayerEngineField.get(player)!=engine)
                return selectionRejected("ORIGINAL_PLAYER_ENGINE_DIFFERENT",12);
            Object queue=engineQueueField.get(engine);
            if(queue==null)return selectionRejected("CURRENT_QUEUE_MISSING",13);
            Object holder=queueSlotBField.get(queue);
            if(holder==null)return selectionRejected("CURRENT_SLOT_B_MISSING",14);
            String period=ownerSelectedPeriodStatus(engine,holder,before.previousSource);
            if(!"MATCH".equals(period)) {
                if("PERIOD_ID_UNPROVEN".equals(period))
                    return selectionRejected(rejectedOwnerPeriodIdReason(engine,holder),15);
                if("SOURCE_UNPROVEN".equals(period))
                    return selectionRejected(
                        rejectedOwnerHolderSourceReason(holder,before.previousSource),15);
                return selectionRejected("SELECTED_"+period,15);
            }
            if(exactOriginalSetterLineage!=setter||originalPlayerEngineLink!=owner)
                return selectionRejected("SOURCE_LINEAGE_CHANGED_DURING_READ",16);
            return new PublisherSelectionCheck(player,"READY",17);
        }catch(Throwable ignored) {
            return selectionRejected("CURRENT_SELECTION_REFLECTION_UNAVAILABLE",15);
        }
    }

    /** Kept for older call sites; the A1-408 path uses the single result above. */
    synchronized boolean exactCurrentPublisherSelectionTarget(
            String trackId,Object originalTrackWrapper,Object publisherPlayer,
            FreshPublisherSourceTicket before) {
        PublisherSelectionCheck checked=inspectExactCurrentPublisherSelection(
            trackId,originalTrackWrapper,before);
        return checked.ready()&&checked.player==publisherPlayer;
    }

    synchronized Object currentExactPublisherSelectionPlayer(
            String trackId,Object originalTrackWrapper,
            FreshPublisherSourceTicket before) {
        PublisherSelectionCheck checked=inspectExactCurrentPublisherSelection(
            trackId,originalTrackWrapper,before);
        return checked.ready()?checked.player:null;
    }

    synchronized Object currentOwnerPlayerApplicationLooper() {
        OriginalPlayerEngineLink owner=originalPlayerEngineLink;
        Object player=owner==null?null:owner.player.get();
        Method method=ownerPlayerApplicationLooper;
        if(player==null||method==null)return null;
        try {return method.invoke(player);}
        catch(Throwable unavailable) {return null;}
    }

    synchronized String stopExactCurrentPlayerOnApplicationLooper(String currentTrackId) {
        OriginalPlayerEngineLink owner=originalPlayerEngineLink;
        Object player=owner==null?null:owner.player.get();
        if(ownerPlayerApplicationLooper!=null
                &&!onExactPlayerApplicationLooper(player))
            return "PLAYER_APPLICATION_LOOPER_MISMATCH";
        return stopExactCurrentPlayerBounded(currentTrackId,true);
    }

    synchronized String stopExactCurrentPlayer(String currentTrackId) {
        return stopExactCurrentPlayerOnApplicationLooper(currentTrackId);
    }

    // Private deterministic seam: the real entrypoint ALWAYS checks Android's
    // main Looper. Tests may simulate that guard to verify receiver identity.
    private synchronized String stopExactCurrentPlayerBounded(
            String currentTrackId,boolean verifiedMainThread) {
        if(!verifiedMainThread)return "PLAYER_THREAD_UNVERIFIED";
        if(!isExactCurrentSourceTrackIdentity(
                ownerCurrentOriginalSourceLink(currentTrackId)))
            return "NO_EXACT_CURRENT_SOURCE";
        if(poisoned || earlySourceInFlight!=null)
            return "SOURCE_EPOCH_UNSTABLE";
        OriginalSetterLineage setter=exactOriginalSetterLineage;
        OriginalPlayerEngineLink owner=originalPlayerEngineLink;
        Method stopMethod=ownerExactPlayerStop;
        if(setter==null || owner==null || stopMethod==null
                || owner.setterGeneration!=earlySourceGeneration
                || setter.generation!=earlySourceGeneration
                || originalPlayerEngineField==null
                || engineQueueField==null || queueSlotBField==null
                || liveQueueSlotHook<=0)
            return "EXACT_PLAYER_STOP_NOT_READY";
        Object player=owner.player.get();
        Object engine=owner.engine.get();
        Object source=owner.source.get();
        if(player==null || engine==null || source==null
                || setter.source.get()!=source)
            return "PLAYER_SOURCE_WEAK_LOST";
        try {
            if(ownerPlayerApplicationLooper!=null
                    &&!onExactPlayerApplicationLooper(player))
                return "PLAYER_APPLICATION_LOOPER_MISMATCH";
            if(!stopMethod.getDeclaringClass().isInstance(player)
                    || originalPlayerEngineField.get(player)!=engine)
                return "PLAYER_IDENTITY_CHANGED";
            Object queue=engineQueueField.get(engine);
            if(queue==null)return "CURRENT_QUEUE_UNAVAILABLE";
            Object holder=queueSlotBField.get(queue);
            if(!"MATCH".equals(ownerSelectedPeriodStatus(engine,holder,source)))
                return "CURRENT_SELECTED_PERIOD_NOT_MATCHED";
            if(originalPlayerEngineLink!=owner || exactOriginalSetterLineage!=setter
                    || owner.setterGeneration!=earlySourceGeneration
                    || originalPlayerEngineField.get(player)!=engine
                    || !isExactCurrentSourceTrackIdentity(
                        ownerCurrentOriginalSourceLink(currentTrackId))
                    || !"MATCH".equals(ownerSelectedPeriodStatus(
                        engine,holder,source)))
                return "PLAYER_OR_PERIOD_CHANGED";
            stopMethod.invoke(player);
            return "EXACT_ACTIVE_PLAYER_STOP_DISPATCHED";
        } catch(Throwable rejected) {
            return "EXACT_ACTIVE_PLAYER_STOP_REJECTED";
        }
    }

    /** Immutable pre-stop source identity used to prove a real Yandex reselect. */
    static final class FreshPublisherSourceTicket {
        final String trackId;
        final long previousGeneration;
        final Object previousSource;
        FreshPublisherSourceTicket(String trackId,long generation,Object source) {
            this.trackId=trackId;
            this.previousGeneration=generation;
            this.previousSource=source;
        }
    }

    /**
     * A1-408: an owner-initiated same-source setter is NOT a fresh-source
     * generation. Pin the exact live player/engine/source and old selected
     * holder, then require a DIFFERENT selected period after the publisher
     * setter call. This is separate from fresh-source MediaSession verification.
     * Alternate bytes are proved only by a new selected-period ALT read.
     */
    static final class OwnerReprepareTicket {
        final String trackId;
        final long sourceGeneration;
        final WeakReference<Object> player, engine, source, previousHolder;
        final long positionMs;
        boolean dispatched, alternateReadOnNewSelectedPeriod;
        boolean originalReadOnNewSelectedPeriod;
        int targetedReadProbes,originalReadProbes;
        OwnerReprepareTicket(String id,long gen,Object p,Object e,Object s,
                Object h,long position) {
            trackId=id; sourceGeneration=gen;
            player=new WeakReference<>(p); engine=new WeakReference<>(e);
            source=new WeakReference<>(s); previousHolder=new WeakReference<>(h);
            positionMs=position;
        }
    }
    private OwnerReprepareTicket pendingOwnerReprepareTicket;

    synchronized OwnerReprepareTicket armOwnerSameSourceReprepare(
            String trackId,long positionMs) {
        if(positionMs<0L||positionMs>86400000L
                ||poisoned||earlySourceInFlight!=null
                ||!isExactCurrentSourceTrackIdentity(
                    ownerCurrentOriginalSourceLink(trackId)))return null;
        OriginalSetterLineage setter=exactOriginalSetterLineage;
        OriginalPlayerEngineLink owner=originalPlayerEngineLink;
        if(setter==null||owner==null||sourceSetterUnavailableForOwner(owner,setter))
            return null;
        Object p=owner.player.get(),e=owner.engine.get(),s=owner.source.get();
        if(p==null||e==null||s==null||engineQueueField==null
                ||queueSlotBField==null||liveQueueSlotHook<=0)return null;
        try {
            if(originalPlayerEngineField.get(p)!=e)return null;
            Object queue=engineQueueField.get(e);
            Object holder=queue==null?null:queueSlotBField.get(queue);
            if(!"MATCH".equals(ownerSelectedPeriodStatus(e,holder,s)))return null;
            OwnerReprepareTicket ticket=new OwnerReprepareTicket(
                trackId,setter.generation,p,e,s,holder,positionMs);
            pendingOwnerReprepareTicket=ticket;
            return ticket;
        }catch(Throwable ignored){return null;}
    }

    private boolean sourceSetterUnavailableForOwner(
            OriginalPlayerEngineLink owner,OriginalSetterLineage setter) {
        return ownerOriginalSourceSetter==null||ownerPlayerApplicationLooper==null
            ||originalPlayerEngineField==null
            ||owner.setterGeneration!=earlySourceGeneration
            ||setter.generation!=earlySourceGeneration
            ||owner.source.get()!=setter.source.get();
    }

    synchronized void completeOwnerSameSourceDispatch(
            OwnerReprepareTicket ticket,String result) {
        if(ticket==null||pendingOwnerReprepareTicket!=ticket)return;
        if("EXACT_SOURCE_REPREPARE_REQUESTED".equals(result))ticket.dispatched=true;
        else pendingOwnerReprepareTicket=null;
    }

    synchronized void abandonOwnerSameSourceTicket(OwnerReprepareTicket ticket) {
        if(pendingOwnerReprepareTicket==ticket)pendingOwnerReprepareTicket=null;
    }

    synchronized String verifyOwnerSameSourceReprepare(
            OwnerReprepareTicket ticket,boolean requireAlternateRead) {
        if(ticket==null||pendingOwnerReprepareTicket!=ticket)
            return "OWNER_REPREPARE_TICKET_SUPERSEDED";
        if(!ticket.dispatched)return "WAITING_OWNER_SOURCE_SETTER_DISPATCH";
        if(poisoned||earlySourceInFlight!=null
                ||earlySourceGeneration!=ticket.sourceGeneration)
            return "SOURCE_SETTER_EPOCH_CHANGED";
        if(!isExactCurrentSourceTrackIdentity(
                ownerCurrentOriginalSourceLink(ticket.trackId)))
            return "CURRENT_PUBLISHER_TRACK_CHANGED";
        OriginalPlayerEngineLink owner=originalPlayerEngineLink;
        Object player=ticket.player.get(),engine=ticket.engine.get();
        Object source=ticket.source.get(),prior=ticket.previousHolder.get();
        if(owner==null||player==null||engine==null||source==null||prior==null
                ||owner.player.get()!=player||owner.engine.get()!=engine
                ||owner.source.get()!=source||originalPlayerEngineField==null)
            return "OWNER_PLAYER_SOURCE_CHANGED";
        try {
            if(originalPlayerEngineField.get(player)!=engine)
                return "OWNER_ENGINE_CHANGED";
            Object queue=engineQueueField.get(engine);
            Object selected=queue==null?null:queueSlotBField.get(queue);
            if(selected==null||selected==prior)
                return "WAITING_NEW_SELECTED_PERIOD";
            if(!"MATCH".equals(ownerSelectedPeriodStatus(engine,selected,source)))
                return "WAITING_EXACT_NEW_SELECTED_PERIOD";
            if(!requireAlternateRead)
                return ticket.originalReadOnNewSelectedPeriod
                    ?"NEW_ORIGINAL_PERIOD_SELECTED_WITH_ORIGINAL_READ"
                    :"NEW_ORIGINAL_PERIOD_SELECTED_WAITING_ORIGINAL_READ";
            return ticket.alternateReadOnNewSelectedPeriod
                ?"NEW_CELIKOM_PERIOD_SELECTED_WITH_ALTERNATE_READ"
                :"NEW_CELIKOM_PERIOD_SELECTED_WAITING_ALTERNATE_READ";
        }catch(Throwable ignored){return "OWNER_REPREPARE_PROOF_UNAVAILABLE";}
    }

    /**
     * A1-408: an owner-initiated switch only earns an audio verdict after a
     * NEW original setter generation, a DIFFERENT selected Source instance,
     * and a positive read from that current Source's exact DataSource.
     * This is a read-only ticket; it never creates or mutates a MediaSource.
     */
    static final class OwnerFreshAudioTicket {
        final FreshPublisherSourceTicket before;
        final WeakReference<Object> initialPlayer,initialEngine;
        boolean selectedOriginalRead, selectedAlternateRead;
        int originalProbeCount, alternateProbeCount;
        OwnerFreshAudioTicket(FreshPublisherSourceTicket before,
                Object player,Object engine) {
            this.before=before;
            this.initialPlayer=new WeakReference<>(player);
            this.initialEngine=new WeakReference<>(engine);
        }
    }
    private OwnerFreshAudioTicket ownerFreshAudioTicket;
    // The accepted FileInfo DTO patch sends CELIKOM bytes through the
    // publisher's ORIGINAL DataSource.read (chain.proceed), not through the
    // separate owner-trial alternate cursor. Identify the actual DataSpec
    // URL on a successful publisher open before attributing any positive
    // selected read to ORIGINAL or CELIKOM. No URL/track/token is logged.
    private static final class OwnerDataSourceOrigin {
        final WeakReference<Object> dataSource;
        final boolean celikom;
        OwnerDataSourceOrigin(Object source,boolean isCelikom) {
            dataSource=new WeakReference<>(source);
            celikom=isCelikom;
        }
    }
    private final ArrayList<OwnerDataSourceOrigin> ownerOpenedOrigins=
        new ArrayList<>();
    private static final int OWNER_OPENED_ORIGIN_LIMIT=64;

    synchronized void recordOwnerOpenedFileInfoDataSource(
            Object source,Object spec) {
        if(source==null||spec==null||!"UC2".equals(spec.getClass().getName()))
            return;
        try {
            Field unique=null;
            for(Class<?> cls=spec.getClass();cls!=null&&cls!=Object.class;
                    cls=cls.getSuperclass())
                for(Field field:cls.getDeclaredFields()) {
                    if(java.lang.reflect.Modifier.isStatic(field.getModifiers())
                            ||!"android.net.Uri".equals(field.getType().getName()))
                        continue;
                    if(unique!=null)return; // Ambiguous signed DataSpec ABI.
                    unique=field;
                }
            if(unique==null)return;
            unique.setAccessible(true);
            Object uriObject=unique.get(spec);
            if(uriObject==null)return;
            java.net.URI uri=new java.net.URI(String.valueOf(uriObject));
            if(!"https".equalsIgnoreCase(uri.getScheme())
                    ||uri.getHost()==null||uri.getRawUserInfo()!=null
                    ||uri.getRawFragment()!=null)return;
            boolean celikom="api.celikom.com".equalsIgnoreCase(uri.getHost());
            if(celikom && (uri.getRawPath()==null
                    ||!uri.getRawPath().matches("/api/v1/audio/[1-9][0-9]{0,17}")))
                return;
            for(int i=ownerOpenedOrigins.size()-1;i>=0;i--) {
                Object old=ownerOpenedOrigins.get(i).dataSource.get();
                if(old==null||old==source)ownerOpenedOrigins.remove(i);
            }
            ownerOpenedOrigins.add(new OwnerDataSourceOrigin(source,celikom));
            while(ownerOpenedOrigins.size()>OWNER_OPENED_ORIGIN_LIMIT)
                ownerOpenedOrigins.remove(0);
        }catch(Throwable ignored) { /* Unverified origin is not audio proof. */ }
    }

    private Boolean currentOpenedFileInfoOrigin(Object source) {
        if(source==null)return null;
        for(int i=ownerOpenedOrigins.size()-1;i>=0;i--) {
            Object tracked=ownerOpenedOrigins.get(i).dataSource.get();
            if(tracked==null)ownerOpenedOrigins.remove(i);
            else if(tracked==source)return ownerOpenedOrigins.get(i).celikom;
        }
        return null;
    }


    synchronized OwnerFreshAudioTicket armOwnerFreshAudioTicket(String trackId) {
        FreshPublisherSourceTicket before=armFreshPublisherSourceReload(trackId);
        OriginalPlayerEngineLink current=originalPlayerEngineLink;
        if(before==null||current==null||current.player.get()==null
                ||current.engine.get()==null)return null;
        OwnerFreshAudioTicket ticket=new OwnerFreshAudioTicket(before,
            current.player.get(),current.engine.get());
        ownerFreshAudioTicket=ticket;
        return ticket;
    }

    synchronized void abandonOwnerFreshAudioTicket(OwnerFreshAudioTicket ticket) {
        if(ownerFreshAudioTicket==ticket)ownerFreshAudioTicket=null;
    }

    /** Hot-path-only proof. Never infer current audio from the old Source. */
    private boolean exactFreshOwnerSourceAtPositiveRead(
            OwnerFreshAudioTicket ticket,Object engine,Object holder,Object source) {
        if(ticket==null||ownerFreshAudioTicket!=ticket||poisoned
                ||earlySourceInFlight!=null||engine==null||holder==null||source==null
                ||source==ticket.before.previousSource
                ||earlySourceGeneration<=ticket.before.previousGeneration)return false;
        OriginalSetterLineage setter=exactOriginalSetterLineage;
        OriginalPlayerEngineLink player=originalPlayerEngineLink;
        if(setter==null||player==null
                ||setter.generation!=earlySourceGeneration
                ||player.setterGeneration!=setter.generation
                ||setter.source.get()!=source||player.source.get()!=source
                ||player.engine.get()!=engine
                ||player.player.get()!=ticket.initialPlayer.get()
                ||engine!=ticket.initialEngine.get()
                ||!isExactCurrentSourceTrackIdentity(
                    ownerCurrentOriginalSourceLink(ticket.before.trackId)))return false;
        return "MATCH".equals(ownerSelectedPeriodStatus(engine,holder,source));
    }

    synchronized String verifyOwnerFreshAudioRead(
            OwnerFreshAudioTicket ticket,boolean requireAlternate,long minAfterResponse) {
        if(ticket==null||ticket!=ownerFreshAudioTicket)
            return "OWNER_FRESH_AUDIO_TICKET_SUPERSEDED";
        String fresh=verifyFreshPublisherSourceReload(
            ticket.before,minAfterResponse);
        if(!"FRESH_SOURCE_CURRENT_TRACK_SELECTED".equals(fresh))
            return fresh;
        OriginalPlayerEngineLink samePlayer=originalPlayerEngineLink;
        if(samePlayer==null||samePlayer.player.get()==null
                ||samePlayer.player.get()!=ticket.initialPlayer.get()
                ||samePlayer.engine.get()!=ticket.initialEngine.get())
            return "FRESH_SOURCE_DIFFERENT_PLAYER_OR_ENGINE";
        if(requireAlternate)
            return ticket.selectedAlternateRead
                ?"FRESH_CELIKOM_SOURCE_AND_POSITIVE_ALT_READ"
                :"FRESH_SOURCE_WAITING_SELECTED_ALT_READ";
        return ticket.selectedOriginalRead
            ?"FRESH_ORIGINAL_SOURCE_AND_POSITIVE_ORIGINAL_READ"
            :"FRESH_SOURCE_WAITING_SELECTED_ORIGINAL_READ";
    }

    synchronized FreshPublisherSourceTicket armFreshPublisherSourceReload(
            String currentTrackId) {
        if(poisoned||earlySourceInFlight!=null
                ||!isExactCurrentSourceTrackIdentity(
                    ownerCurrentOriginalSourceLink(currentTrackId)))return null;
        OriginalSetterLineage setter=exactOriginalSetterLineage;
        OriginalPlayerEngineLink player=originalPlayerEngineLink;
        if(setter==null||player==null
                ||setter.generation!=earlySourceGeneration
                ||player.setterGeneration!=setter.generation
                ||setter.source.get()==null
                ||setter.source.get()!=player.source.get())return null;
        return new FreshPublisherSourceTicket(
            currentTrackId,setter.generation,setter.source.get());
    }

    /**
     * A reselect is accepted only after a NEW successful original Yandex
     * source setter for the same Track ID, a different Source object, a fresh
     * player/engine link and the new Source in the currently selected SLOT_B
     * Period. Merely accepting MediaSession transport is not enough.
     */
    synchronized long currentOriginalSourceGeneration() {
        // Includes a setter already in flight. A later successful setter must
        // advance beyond this value before it can satisfy a post-FileInfo reload.
        return earlySourceGeneration;
    }

    synchronized String verifyFreshPublisherSourceReload(
            FreshPublisherSourceTicket ticket) {
        return verifyFreshPublisherSourceReload(ticket,
            ticket==null?-1L:ticket.previousGeneration);
    }

    synchronized String verifyFreshPublisherSourceReload(
            FreshPublisherSourceTicket ticket,long minimumSourceGenerationExclusive) {
        if(ticket==null)return "NO_FRESH_SOURCE_TICKET";
        long minimumGeneration=Math.max(
            ticket.previousGeneration,minimumSourceGenerationExclusive);
        boolean afterOriginalFileInfo=minimumGeneration>ticket.previousGeneration;
        String waiting=afterOriginalFileInfo
            ?"WAITING_SOURCE_SETTER_AFTER_FILEINFO_RESPONSE"
            :"WAITING_NEW_SOURCE_SETTER";
        if(poisoned||earlySourceInFlight!=null)return "SOURCE_EPOCH_UNSTABLE";
        if(earlySourceGeneration<=minimumGeneration)return waiting;
        OriginalSetterLineage setter=exactOriginalSetterLineage;
        if(setter==null||setter.generation<=minimumGeneration)
            return afterOriginalFileInfo
                ?"WAITING_SUCCESSFUL_SOURCE_SETTER_AFTER_FILEINFO_RESPONSE"
                :"WAITING_SUCCESSFUL_SOURCE_SETTER";
        Object source=setter.source.get();
        if(source==null)return "NEW_SOURCE_WEAK_LOST";
        if(source==ticket.previousSource)return "PREVIOUS_SOURCE_REUSED";
        String identity=ownerCurrentOriginalSourceLink(ticket.trackId);
        if(!isExactCurrentSourceTrackIdentity(identity))
            return "NEW_SOURCE_TRACK_ID_"+identity;
        OriginalPlayerEngineLink player=originalPlayerEngineLink;
        if(player==null||player.setterGeneration!=setter.generation
                ||player.source.get()!=source)
            return "WAITING_NEW_PLAYER_ENGINE_LINK";
        Object playerObject=player.player.get(),engine=player.engine.get();
        if(playerObject==null||engine==null||originalPlayerEngineField==null
                ||engineQueueField==null||queueSlotBField==null||liveQueueSlotHook<=0)
            return "NEW_PLAYER_ENGINE_UNAVAILABLE";
        try {
            if(!originalPlayerEngineField.getDeclaringClass().isInstance(playerObject)
                    ||originalPlayerEngineField.get(playerObject)!=engine)
                return "NEW_PLAYER_ENGINE_IDENTITY_CHANGED";
            Object queue=engineQueueField.get(engine);
            if(queue==null)return "WAITING_NEW_CURRENT_QUEUE";
            Object holder=queueSlotBField.get(queue);
            String selected=ownerSelectedPeriodStatus(engine,holder,source);
            if(!"MATCH".equals(selected))return "WAITING_NEW_SELECTED_PERIOD_"+selected;
            if(exactOriginalSetterLineage!=setter||originalPlayerEngineLink!=player
                    ||earlySourceGeneration!=setter.generation
                    ||originalPlayerEngineField.get(playerObject)!=engine
                    ||!isExactCurrentSourceTrackIdentity(
                        ownerCurrentOriginalSourceLink(ticket.trackId))
                    ||!"MATCH".equals(ownerSelectedPeriodStatus(engine,holder,source)))
                return "NEW_SELECTED_SOURCE_CHANGED_DURING_CHECK";
            return "FRESH_SOURCE_CURRENT_TRACK_SELECTED";
        } catch(Throwable rejected) {
            return "NEW_SELECTED_SOURCE_UNAVAILABLE";
        }
    }

    /**
     * The owner's chosen mode (CELIKOM enabled or disabled) is established
     * BEFORE entry. This asks the genuine signed Yandex ExoPlayer to re-open
     * the SAME CURRENT SOURCE from a bounded
     * publisher MediaSession position. No synthetic seek/skip/pause, no second
     * player, no mutation of FileInfo/Cipher/decoder. Fail closed if there is
     * no unique current queue/period/source and live host player.
     *
     * Request dispatch alone is NOT proof that original bytes became audible.
     */
    synchronized String reprepareCurrentOriginalSource(String currentTrackId,
            long publisherPositionMs) {
        if(ownerOriginalReprepareInFlight)return "REPREPARE_IN_FLIGHT";
        if(publisherPositionMs<0L || publisherPositionMs>86400000L)
            return "NO_EXACT_POSITION";
        // The source setter's exact publisher TrackID may arrive late. The
        // same-setter resolver must bind it before reprepare; Period/SLOT_B
        // and weak source checks below are additional guards, not substitutes.
        String identity=ownerCurrentOriginalSourceLink(currentTrackId);
        if(!isExactCurrentSourceTrackIdentity(identity))
            return "NO_EXACT_CURRENT_SOURCE";
        if(poisoned || earlySourceInFlight!=null)
            return "SOURCE_EPOCH_UNSTABLE";
        OriginalSetterLineage setter=exactOriginalSetterLineage;
        OriginalPlayerEngineLink owner=originalPlayerEngineLink;
        if(setter==null || owner==null
                || owner.setterGeneration!=earlySourceGeneration
                || setter.generation!=earlySourceGeneration
                || ownerOriginalSourceSetter==null
                || engineQueueField==null || queueSlotBField==null
                || liveQueueSlotHook<=0)
            return "PLAYER_SOURCE_NOT_READY";
        Object player=owner.player.get();
        Object engine=owner.engine.get();
        Object source=owner.source.get();
        if(player==null || engine==null || source==null
                || setter.source.get()!=source)
            return "PLAYER_SOURCE_WEAK_LOST";
        try {
            Method originalMethod=ownerOriginalSourceSetter;
            if(!onExactPlayerApplicationLooper(player))
                return "PLAYER_APPLICATION_LOOPER_MISMATCH";
            if(!originalMethod.getDeclaringClass().isInstance(player)
                    || !originalMethod.getParameterTypes()[0].isInstance(source)
                    || originalPlayerEngineField==null
                    || originalPlayerEngineField.get(player)!=engine)
                return "PLAYER_OR_SOURCE_TYPE_CHANGED";
            Object queue=engineQueueField.get(engine);
            if(queue==null)return "CURRENT_SELECTED_PERIOD_QUEUE_UNAVAILABLE";
            Object holder=queueSlotBField.get(queue);
            String selectedPeriod=ownerSelectedPeriodStatus(engine,holder,source);
            if(!"MATCH".equals(selectedPeriod))
                return "CURRENT_SELECTED_PERIOD_"+selectedPeriod;
            // Avoid replaying an obsolete source if the publisher advanced
            // while checking its exact current holder.
            if(originalPlayerEngineLink!=owner || exactOriginalSetterLineage!=setter
                    || owner.setterGeneration!=earlySourceGeneration
                    || originalPlayerEngineField.get(player)!=engine)
                return "CURRENT_SELECTED_PERIOD_CHANGED";
            String selectedAgain=ownerSelectedPeriodStatus(engine,holder,source);
            if(!"MATCH".equals(selectedAgain))
                return "CURRENT_SELECTED_PERIOD_CHANGED_"+selectedAgain;
            ownerOriginalReprepareInFlight=true;
            ownerRepreparePlayer=player;
            ownerReprepareSource=source;
            try {
                originalMethod.invoke(player,source,Long.valueOf(publisherPositionMs));
                return "EXACT_SOURCE_REPREPARE_REQUESTED";
            } catch(Throwable rejected) {
                return "PUBLISHER_REPREPARE_REJECTED";
            } finally {
                ownerRepreparePlayer=null;
                ownerReprepareSource=null;
                ownerOriginalReprepareInFlight=false;
            }
        } catch(Throwable unavailable) {
            return "PUBLISHER_SOURCE_UNAVAILABLE";
        }
    }

    static boolean isExactCurrentSourceTrackIdentity(String identity) {
        return "SAME_TRACK_SETTER_STRUCTURAL_ONLY".equals(identity)
            ||"SAME_TRACK_SETTER_LATE_ID_STRUCTURAL_ONLY".equals(identity);
    }

    synchronized String ownerCurrentOriginalSourceLink(String currentTrackId) {
        if(currentTrackId==null||!currentTrackId.matches("[1-9][0-9]{0,23}"))
            return "NO_PINNED_TRACK";
        OriginalSetterLineage setter=exactOriginalSetterLineage;
        OriginalPlayerEngineLink player=originalPlayerEngineLink;
        if(setter==null)return "NO_SUCCESSFUL_SETTER";
        if(player==null)return "NO_EXACT_PLAYER_LINK";
        if(setter.generation!=earlySourceGeneration
                ||player.setterGeneration!=setter.generation)
            return "STALE_SETTER_GENERATION";
        Object original=setter.source.get();
        if(original==null||player.source.get()!=original
                ||player.player.get()==null||player.engine.get()==null)
            return "SOURCE_OR_PLAYER_WEAK_LOST";
        // A missing synchronous setter TrackID is not a different song.
        // Preserve whether this exact Track+Album was waiting for its issuer
        // key; the selected PeriodID/source gate below remains mandatory.
        String exactTrackId=setter.publisherTrackId;
        boolean late= false;
        if(exactTrackId==null) {
            exactTrackId=setter.latePublisherTrackId;
            late=exactTrackId!=null;
        }
        if(exactTrackId==null)
            return setter.publisherTrackIdCandidatePending
                ?"NO_EXACT_SOURCE_TRACK_ID_PENDING":"NO_EXACT_SOURCE_TRACK_ID";
        if(!currentTrackId.equals(exactTrackId))
            return "SOURCE_TRACK_ID_MISMATCH";
        // Still not a selected-period or acoustic proof. Source refresh is
        // NOT safe until live queue/period identity is independently verified.
        return late?"SAME_TRACK_SETTER_LATE_ID_STRUCTURAL_ONLY"
            :"SAME_TRACK_SETTER_STRUCTURAL_ONLY";
    }

    /**
     * Return the publisher TrackID bound to the current original source setter.
     * This is safe for grant prefetch even before the player/Period link is
     * attested. Source-reload tickets still apply their stronger player/Period
     * checks. A MediaSession ID is never a substitute here.
     */
    synchronized String currentExactPublisherTrackIdForSource() {
        if(poisoned||earlySourceInFlight!=null)return null;
        OriginalSetterLineage setter=exactOriginalSetterLineage;
        if(setter==null||setter.generation!=earlySourceGeneration
                ||setter.source==null||setter.source.get()==null)return null;
        String exactTrackId=setter.publisherTrackId!=null
            ?setter.publisherTrackId:setter.latePublisherTrackId;
        return NativeGrantContract.isExactTrackId(exactTrackId)?exactTrackId:null;
    }

    /**
     * Resolve a publisher TrackID that was explicitly pending at this exact
     * source setter. Snapshot the same weak Track/Album/Wrapper under our lock,
     * ask Stage B outside the lock, then revalidate the setter generation
     * before caching. This avoids lock inversion and never guesses by metadata.
     */
    String refreshLatePublisherTrackIdEvidence() {
        final OriginalSetterLineage setter;
        final ExactPublisherTrackIdEvidence evidence;
        final EarlyOriginalSourceObserver observer;
        final Object wrapper,track,album;
        synchronized(this) {
            setter=exactOriginalSetterLineage;
            observer=earlyOriginalSourceObserver;
            if(setter==null)return "NO_CURRENT_SETTER";
            if(setter.publisherTrackId!=null || setter.latePublisherTrackId!=null)
                return "TRACK_ID_ALREADY_PRESENT";
            if(!setter.publisherTrackIdCandidatePending)return "NOT_PENDING";
            evidence=exactPublisherTrackIdEvidence;
            wrapper=setter.wrapper.get();
            track=setter.track.get();
            album=setter.album.get();
            if(evidence==null || wrapper==null || track==null || album==null)
                return "SOURCE_REFS_UNAVAILABLE";
        }
        final String candidate;
        try { candidate=evidence.exact(wrapper,track,album); }
        catch(Throwable ignored) { return "LATE_RESOLVER_FAILED"; }
        if(candidate==null)return "LATE_ID_NOT_READY";
        if(!candidate.matches("[1-9][0-9]{0,23}"))return "LATE_ID_INVALID";
        synchronized(this) {
            if(exactOriginalSetterLineage!=setter
                    || setter.generation!=earlySourceGeneration)
                return "SOURCE_SETTER_CHANGED";
            if(setter.wrapper.get()!=wrapper || setter.track.get()!=track
                    || setter.album.get()!=album)
                return "SOURCE_SETTER_REFS_CHANGED";
            if(setter.publisherTrackId!=null || setter.latePublisherTrackId!=null)
                return "TRACK_ID_ALREADY_PRESENT";
            setter.latePublisherTrackId=candidate;
        }
        // This UI-only notification is separate from the pre-prepare admission
        // callback above. It cannot change the selected source or audio route.
        if(observer!=null) {
            try { observer.uiPublisherTrackIdCandidate(setter.generation,candidate); }
            catch(Throwable ignored) { }
        }
        return "LATE_EXACT_TRACK_ID_CAPTURED";
    }

    synchronized String ownerSelectedPeriodStatus(Object engine,Object holder,Object source) {
        if(engine==null)return "ENGINE_UNAVAILABLE";
        if(holder==null)return "HOLDER_UNAVAILABLE";
        if(source==null)return "SOURCE_UNAVAILABLE";
        int slot=liveQueueSlotMatches(engine,holder);
        if(slot!=1)return slot<0?"SLOT_DIFFERENT":"SLOT_UNAVAILABLE";
        // The signed 2025 engine e.break compares the playback and current
        // holder UID with Object.equals, not UID reference identity. The
        // A1-408 owner-only gate must honor that exact issuer contract while
        // retaining the SAME slot, TrackID, Source, Player and both ID ints.
        if(!ownerSignedPeriodIdStillCurrent(engine,holder))return "PERIOD_ID_UNPROVEN";
        if(!holderStillHasOriginalSource(holder,source))return "SOURCE_UNPROVEN";
        return "MATCH";
    }

    synchronized void setOriginalPlayerEngineField(Field exact) {
        if(exact==null || java.lang.reflect.Modifier.isStatic(exact.getModifiers())
                || exact.getDeclaringClass()==exact.getType())
            throw new IllegalArgumentException("ORIGINAL_PLAYER_ENGINE_SHAPE_REQUIRED");
        exact.setAccessible(true);
        originalPlayerEngineField=exact;
    }

    /**
     * Called AFTER, never before, publisher d.e(Sl6,J) returns successfully.
     * A pending/failed/reentered setter, a different source or a stale Track
     * cannot attach an engine to the new generation.
     */
    synchronized boolean observeOriginalPlayerEngineAfterSetter(
            Object originalPlayer,Object originalSource) {
        OriginalSetterLineage saved=exactOriginalSetterLineage;
        Field exact=originalPlayerEngineField;
        if(poisoned || earlySourceInFlight!=null || saved==null
                || exact==null || originalPlayer==null || originalSource==null
                || !exact.getDeclaringClass().isInstance(originalPlayer)
                || saved.generation!=earlySourceGeneration
                || saved.source.get()!=originalSource
                || exactEarlySetterSourceAtGeneration(
                    originalSource,saved.generation)==null)
            return false;
        try {
            Object engine=exact.get(originalPlayer);
            if(engine==null || !exact.getType().isInstance(engine))return false;
            originalPlayerEngineLink=new OriginalPlayerEngineLink(
                originalPlayer,engine,originalSource,saved.generation);
            return true;
        } catch(Throwable ignored) {return false;}
    }

    // BETA25: reason-coded, read-only gate trace for the exact first-open setter.
    private int freshSetterChecks,freshSetterPoisoned,freshSetterInFlight;
    private int freshSetterNoLineage,freshSetterGenerationMismatch;
    private int freshSetterNullInput,freshSetterWrapperMismatch;
    private int freshSetterTrackMismatch,freshSetterAlbumMismatch;
    private int freshSetterSourceLost,freshSetterSourceProofRejected;
    private int freshSetterAccepted;

    synchronized void setEarlyOriginalSourceEvidence(EarlyOriginalSourceEvidence evidence) {
        earlyOriginalSourceEvidence=evidence;
    }
    synchronized void setExactPublisherTrackIdEvidence(
            ExactPublisherTrackIdEvidence evidence) {
        exactPublisherTrackIdEvidence=evidence;
    }
    synchronized void setPublisherTrackIdPendingEvidence(
            PublisherTrackIdPendingEvidence evidence) {
        publisherTrackIdPendingEvidence=evidence;
    }
    synchronized void setEarlyOriginalSourceObserver(EarlyOriginalSourceObserver observer) {
        earlyOriginalSourceObserver=observer;
    }
    private void rejectEarlyOriginalSelection(long generation) {
        if(earlyOriginalSourceObserver!=null) {
            try {earlyOriginalSourceObserver.rejected(generation);}
            catch(Throwable ignored) { }
        }
    }
    synchronized EarlyOriginalSourceFrame beginEarlyOriginalSourceSet(Object source) {
        // BETA101: sample the OLD successful setter before it is invalidated.
        // Never carry this evidence into the new admission or source decision.
        OriginalSetterLineage priorB101=exactOriginalSetterLineage;
        OriginalPlayerEngineLink oldOwnerB101=originalPlayerEngineLink;
        boolean afterMatchedAlt=priorB101!=null
            && priorB101.generation==earlySourceGeneration
            && b101LastMatchedAltGeneration==earlySourceGeneration
            && priorB101.source.get()!=null;
        int oldSlotB101=afterMatchedAlt
            ? classifyB101OldSlotBeforeSetter(oldOwnerB101,priorB101):0;
        if(b103NextGeneration==earlySourceGeneration
                && b103NextRenderer!=null && !b103SawStartedNonEos)
            b103NextSupersededBeforeStarted=inc(b103NextSupersededBeforeStarted);
        // No later generation can borrow a prior source/renderer relation.
        b102PendingNextGeneration=-1;
        b102FollowingGeneration=-1;
        b102PendingAltSource=null;b102PendingNextSource=null;
        b102AltSource=null;b102NextSource=null;
        b103NextGeneration=-1;b103NextRenderer=null;b103NextStream=null;
        b103NextEngine=null;b103NextHolder=null;
        b103SawStartedNonEos=false;b103PostSetterReadBudget=0;
        // Every selection attempt, even one without proof, invalidates prior
        // pending generations. No repeat/Next may inherit the old candidate.
        long generation=++earlySourceGeneration;
        exactOriginalSetterLineage=null; // Next/replay/unscoped setter invalidates it.
        originalPlayerEngineLink=null; // Old Exo engine cannot bless new source epoch.
        if(earlyOriginalSourceObserver!=null) {
            try {earlyOriginalSourceObserver.invalidated(generation);}
            catch(Throwable ignored) { }
        }
        if(earlySourceInFlight!=null) {
            earlySourceInFlight.invalid=true;
            rejectEarlyOriginalSelection(generation);
            return null; // overlapping/nested setters are never admitted
        }
        TrackPlayerScope scope=inPlayerTrack.get();
        if(poisoned || source==null || scope==null || scope.wrapper==null
                || earlyOriginalSourceEvidence==null) {
            rejectEarlyOriginalSelection(generation);
            return null;
        }
        Object[] pair;
        try {pair=earlyOriginalSourceEvidence.exact(scope.wrapper);}
        catch(Throwable ignored) {
            rejectEarlyOriginalSelection(generation);
            return null;
        }
        if(pair==null || pair.length!=2 || pair[0]==null || pair[1]==null) {
            rejectEarlyOriginalSelection(generation);
            return null;
        }
        String publisherTrackId=null;
        if(exactPublisherTrackIdEvidence!=null) {
            try {
                String candidate=exactPublisherTrackIdEvidence.exact(
                    scope.wrapper,pair[0],pair[1]);
                if(candidate!=null && candidate.matches("[1-9][0-9]{0,23}"))
                    publisherTrackId=candidate;
            } catch(Throwable ignored) { }
        }
        boolean publisherTrackIdPending=false;
        if(publisherTrackId==null && publisherTrackIdPendingEvidence!=null) {
            try {
                publisherTrackIdPending=publisherTrackIdPendingEvidence
                    .mayArriveAfterFlow(scope.wrapper,pair[0],pair[1]);
            } catch(Throwable ignored) { }
        }
        EarlyOriginalSourceFrame frame=new EarlyOriginalSourceFrame(
            scope.wrapper,pair[0],pair[1],source,generation,publisherTrackId,
            publisherTrackIdPending);
        earlySourceInFlight=frame;
        if(afterMatchedAlt) {
            b101NextSetterAfterAltAttempt=inc(b101NextSetterAfterAltAttempt);
            b101PendingSwitchGeneration=generation;
            if(source==priorB101.source.get())
                b101NextSetterSourceSame=inc(b101NextSetterSourceSame);
            else b101NextSetterSourceOther=inc(b101NextSetterSourceOther);
            Object oldTrack=priorB101.track.get(),oldAlbum=priorB101.album.get();
            if(oldTrack==null || oldAlbum==null)
                b101NextSetterTrackAlbumUnavailable=inc(b101NextSetterTrackAlbumUnavailable);
            else if(oldTrack==frame.track && oldAlbum==frame.album)
                b101NextSetterTrackAlbumSame=inc(b101NextSetterTrackAlbumSame);
            else b101NextSetterTrackAlbumOther=inc(b101NextSetterTrackAlbumOther);
            if(oldSlotB101==1)
                b101NextSetterOldSlotCurrent=inc(b101NextSetterOldSlotCurrent);
            else if(oldSlotB101==2)
                b101NextSetterOldSlotOther=inc(b101NextSetterOldSlotOther);
            else b101NextSetterOldSlotUnavailable=inc(b101NextSetterOldSlotUnavailable);
            if(oldTrack!=null && oldAlbum!=null
                    && oldTrack==frame.track && oldAlbum==frame.album
                    && priorB101.source.get()!=source) {
                b102PendingNextGeneration=generation;
                b102PendingAltSource=new WeakReference<>(priorB101.source.get());
                b102PendingNextSource=new WeakReference<>(source);
            }
        }
        // This notification is PENDING, never a source replacement decision.
        // A failed original setter must revoke it in finishEarlyOriginalSourceSet.
        if(earlyOriginalSourceObserver!=null) {
            try {earlyOriginalSourceObserver.pending(
                generation,frame.wrapper,frame.track,frame.album,frame.source);
                earlyOriginalSourceObserver.originalPublisherTrackIdCandidate(
                    generation,frame.originalPublisherTrackIdCandidate);
                earlyOriginalSourceObserver.publisherTrackIdCandidatePending(
                    generation,frame.publisherTrackIdCandidatePending);}
            catch(Throwable ignored) {frame.invalid=true;}
        }
        return frame;
    }
    synchronized void finishEarlyOriginalSourceSet(EarlyOriginalSourceFrame frame,
                                                    boolean originalSucceeded) {
        if(frame==null)return;
        boolean succeeded=originalSucceeded && !frame.invalid
            && earlySourceInFlight==frame
            && earlySourceGeneration==frame.generation
            && inPlayerTrack.get()!=null
            && inPlayerTrack.get().wrapper==frame.wrapper;
        if(earlySourceInFlight==frame)earlySourceInFlight=null;
        if(frame.generation==b101PendingSwitchGeneration) {
            if(succeeded)b101NextSetterCommitted=inc(b101NextSetterCommitted);
            else b101NextSetterRejected=inc(b101NextSetterRejected);
            b101PendingSwitchGeneration=-1;
        }
        if(succeeded)exactOriginalSetterLineage=new OriginalSetterLineage(frame);
        if(frame.generation==b102PendingNextGeneration) {
            if(succeeded && b102PendingAltSource!=null
                    && b102PendingNextSource!=null
                    && b102PendingAltSource.get()!=null
                    && b102PendingNextSource.get()==frame.source) {
                b102FollowingGeneration=frame.generation;
                b102AltSource=b102PendingAltSource;
                b102NextSource=b102PendingNextSource;
            }
            b102PendingNextGeneration=-1;
            b102PendingAltSource=null;b102PendingNextSource=null;
        }
        if(earlyOriginalSourceObserver!=null) {
            try {earlyOriginalSourceObserver.completed(frame.generation,succeeded);}
            catch(Throwable ignored) { }
        }
        // The issuer proxy may complete on another executor. If the exact
        // creator Track enters Flow while this setter is in flight, re-check
        // once the successful original setter lineage has been retained.
        if(succeeded)refreshEarlyOriginalPublisherTrackIdCandidate();
    }

    /**
     * Re-evaluate the publisher ID only for the SAME successful original
     * Player setter after its creator Track has entered the original Flow.
     * This preserves the no-Flow fail-closed rule while avoiding a one-shot
     * lookup that ran too early at setter entry.
     */
    synchronized void refreshEarlyOriginalPublisherTrackIdCandidate() {
        OriginalSetterLineage saved=exactOriginalSetterLineage;
        EarlyOriginalSourceObserver observer=earlyOriginalSourceObserver;
        ExactPublisherTrackIdEvidence evidence=exactPublisherTrackIdEvidence;
        if(poisoned || earlySourceInFlight!=null || saved==null
                || observer==null || evidence==null
                || saved.generation!=earlySourceGeneration)return;
        Object wrapper=saved.wrapper.get(),track=saved.track.get();
        Object album=saved.album.get(),source=saved.source.get();
        if(wrapper==null || track==null || album==null || source==null)return;
        Object[] same=exactEarlySetterSourceAtGeneration(source,saved.generation);
        if(same==null || same[0]!=track || same[1]!=album || same[2]!=source)return;
        final String candidate;
        try {candidate=evidence.exact(wrapper,track,album);}
        catch(Throwable ignored) {return;}
        if(candidate==null || !candidate.matches("[1-9][0-9]{0,23}"))return;
        try {observer.originalPublisherTrackIdCandidate(saved.generation,candidate);}
        catch(Throwable ignored) { }
    }

    /**
     * Exact immutable original setter lineage for one successful selection
     * attempt, never a current-player, PCM, edition or ID assertion.
     * Any later source setter invalidates the previous generation first.
     */
    synchronized Object[] exactEarlySetterSourceAtGeneration(
            Object originalSource,long expectedGeneration) {
        OriginalSetterLineage saved=exactOriginalSetterLineage;
        if(poisoned || earlySourceInFlight!=null || originalSource==null
                || saved==null || expectedGeneration!=earlySourceGeneration
                || expectedGeneration!=saved.generation
                || saved.source.get()!=originalSource
                || earlyOriginalSourceEvidence==null)return null;
        Object wrapper=saved.wrapper.get(),track=saved.track.get(),album=saved.album.get();
        if(wrapper==null || track==null || album==null)return null;
        Object[] still;
        try {still=earlyOriginalSourceEvidence.exact(wrapper);}
        catch(Throwable ignored) {return null;}
        if(still==null || still.length!=2
                || still[0]!=track || still[1]!=album)return null;
        return new Object[]{track,album,originalSource};
    }

    /**
     * A just-created original Exo DataSource is linked to the exact same
     * publisher setter wrapper, Track, Album, Sl6 source and generation.
     * This does not provide a grant, IDs, or a pre-prepare decision.
     */
    synchronized Object[] exactSetterForFreshSourceCreator(Object wrapper,
            Object track,Object album) {
        freshSetterChecks=inc(freshSetterChecks);
        if(poisoned) {
            freshSetterPoisoned=inc(freshSetterPoisoned);
            return null;
        }
        if(earlySourceInFlight!=null) {
            freshSetterInFlight=inc(freshSetterInFlight);
            return null;
        }
        OriginalSetterLineage saved=exactOriginalSetterLineage;
        if(saved==null) {
            freshSetterNoLineage=inc(freshSetterNoLineage);
            return null;
        }
        if(saved.generation!=earlySourceGeneration) {
            freshSetterGenerationMismatch=inc(freshSetterGenerationMismatch);
            return null;
        }
        if(wrapper==null || track==null || album==null) {
            freshSetterNullInput=inc(freshSetterNullInput);
            return null;
        }
        if(saved.wrapper.get()!=wrapper) {
            freshSetterWrapperMismatch=inc(freshSetterWrapperMismatch);
            return null;
        }
        if(saved.track.get()!=track) {
            freshSetterTrackMismatch=inc(freshSetterTrackMismatch);
            return null;
        }
        if(saved.album.get()!=album) {
            freshSetterAlbumMismatch=inc(freshSetterAlbumMismatch);
            return null;
        }
        Object nativeSource=saved.source.get();
        if(nativeSource==null) {
            freshSetterSourceLost=inc(freshSetterSourceLost);
            return null;
        }
        if(exactEarlySetterSourceAtGeneration(nativeSource,
                saved.generation)==null) {
            freshSetterSourceProofRejected=inc(freshSetterSourceProofRejected);
            return null;
        }
        freshSetterAccepted=inc(freshSetterAccepted);
        return new Object[]{Long.valueOf(saved.generation),nativeSource};
    }


    /**
     * The current successful original Player setter is the only source
     * credential for this bridge. Next/replay or an overlapping setter
     * invalidates it. No ID or guessed playlist item is inferred.
     */
    synchronized Object[] exactSelectedOriginalSetterForSource(Object source) {
        OriginalSetterLineage saved=exactOriginalSetterLineage;
        if(poisoned || earlySourceInFlight!=null || saved==null ||
                source==null || saved.source.get()!=source ||
                saved.generation!=earlySourceGeneration)return null;
        Object wrapper=saved.wrapper.get(),track=saved.track.get(),album=saved.album.get();
        if(wrapper==null || track==null || album==null)return null;
        Object[] again=exactEarlySetterSourceAtGeneration(source,saved.generation);
        if(again==null || again[0]!=track || again[1]!=album ||
                again[2]!=source)return null;
        return new Object[]{wrapper,track,album,source};
    }


    /**
     * Exact successful original source-setter epoch only; NOT a current
     * renderer/queue assertion. Every Next/replay invalidates this generation.
     */
    synchronized Object[] exactOriginalSetterGenerationAtMode0(Object source) {
        Object[] exact=exactSelectedOriginalSetterForSource(source);
        OriginalSetterLineage saved=exactOriginalSetterLineage;
        if(exact==null || saved==null || saved.generation!=earlySourceGeneration
                || saved.generation<0 || saved.source.get()!=source)return null;
        return new Object[]{exact[0],exact[1],exact[2],exact[3],
                Long.valueOf(saved.generation)};
    }

    synchronized void setExactOriginalTrackAlbumEvidence(ExactOriginalTrackAlbumEvidence evidence) {
        exactOriginalTrackAlbumEvidence=evidence;
    }
    synchronized void setActiveOriginalTrackObserver(ActiveOriginalTrackObserver observer) {
        activeOriginalTrackObserver=observer;
    }
    synchronized void setAlternateSourceReadEvidence(AlternateSourceReadEvidence evidence) {
        alternateSourceReadEvidence=evidence;
    }
    private static final class ExactOriginalSourceRead {
        final Object source,track,album;
        ExactOriginalSourceRead(Object source,Object track,Object album) {
            this.source=source;this.track=track;this.album=album;
        }
    }
    private static final class ActivePeriodSourceRead {
        final boolean selectedWh6Same;
        final ExactOriginalSourceRead exactLateSource;
        // Current period's directly observed source for read-only Timeline
        // comparison. Never passed to admission, identity or audio routing.
        final Object readonlyCurrentSource;
        final int scopedAlbumReason;
        ActivePeriodSourceRead(boolean selectedWh6Same,
                ExactOriginalSourceRead exactLateSource,Object readonlyCurrentSource,
                int scopedAlbumReason) {
            this.selectedWh6Same=selectedWh6Same;
            this.exactLateSource=exactLateSource;
            this.readonlyCurrentSource=readonlyCurrentSource;
            this.scopedAlbumReason=scopedAlbumReason;
        }
    }
    private final ThreadLocal<Scope> inAttach = new ThreadLocal<>();
    private final ThreadLocal<CallerFrame> inSecondaryCaller = new ThreadLocal<>();
    private final ThreadLocal<EngineFrame> inEngineEnable = new ThreadLocal<>();
    private Field engineHolderStreamArrayField;
    private Field engineQueueField,queueSlotBField;
    private final ArrayList<LiveQueueLink> liveQueueLinks=new ArrayList<>();

    // NAV41 candidate, no vendor mutation: exact publisher e.PlaybackInfo
    // current-period ID versus the already verified live SLOT_B period ID,
    // sampled only on the *same* non-EOS (-4) renderer read.
    // This never declares selected MediaItem, audible PCM or queue generation.
    private Field currentEnginePlaybackInfoField,currentPlaybackIdField;
    private Field currentHolderInfoField,currentHolderIdField;
    private Field currentPeriodUidField,currentPeriodFirstIntField,currentPeriodSecondIntField;
    private int currentPeriodAtReadHook,currentPeriodSameReferenceAtRead;
    private int currentPeriodUidAndIntsAtRead,currentPeriodUidOnlyAtRead;
    private int currentPeriodDifferentAtRead,currentPeriodUnavailableAtRead;
    // NAV42: unknown EOS is NOT promoted to a non-EOS audio sample.
    // On the same strict SLOT_B read, separately classify only structural
    // PlaybackInfo<->holder PeriodID reference/field relationships.
    private int periodUnknownEosSame,periodUnknownEosUidInts;
    private int periodUnknownEosUidOnly,periodUnknownEosDifferent;
    private int periodUnknownEosUnavailable;
    // Same sampled callback only: a current PlaybackInfo-to-SLOT_B ID
    // equality and one unique late-Flow original-source TrackWrapper.
    // Structural evidence only; EOS unknown, not selected edition/audio.
    private int jointUnknownEosPeriodFlowSame;
    private int jointUnknownEosPeriodNoFlow;
    private int jointUnknownEosPeriodSlotChanged;

    // NAV44: strictly same-current-PeriodID / SLOT_B callback, compare the
    // signed original Timeline Window MediaItem reference against the SAME
    // uniquely scoped original LiLb source's MediaItem field. Never read
    // track IDs, titles, URLs, editions, PCM or arbitrary objects.
    private Field selectedPlaybackTimelineField,selectedPeriodWindowIndexField;
    private Field selectedWindowMediaItemField,selectedSourceMediaItemField;
    private Method selectedPeriodByUid,selectedWindowByIndex,selectedPeriodIndexByUid;
    private Constructor<?> selectedPeriodConstructor,selectedWindowConstructor;
    private int selectedItemSourceHook,selectedItemSame,selectedItemDifferent;
    private int selectedItemUnavailable,selectedItemSlotChanged;
    // NAV45: publisher-signed unique final String field of the very same
    // two MediaItem objects. String values NEVER enter counters, logs or
    // persistent data; blank/default IDs are not a match.
    private Field selectedLogicalItemIdField;
    private int selectedLogicalIdHook,selectedLogicalIdMatch;
    private int selectedLogicalIdDifferent,selectedLogicalIdBlank;
    private int selectedLogicalIdUnavailable;
    // NAV66: a blank current Timeline ID and a blank source ID lead to
    // different integration decisions. Only enum categories, never values.
    private int selectedLogicalIdSelectedBlankOnly;
    private int selectedLogicalIdSourceBlankOnly;
    private int selectedLogicalIdBothBlank;
    synchronized void setSelectedLogicalMediaIdField(Field logicalId) {
        if(logicalId==null || selectedSourceMediaItemField==null
                || selectedWindowMediaItemField==null
                || logicalId.getDeclaringClass()!=selectedSourceMediaItemField.getType()
                || logicalId.getDeclaringClass()!=selectedWindowMediaItemField.getType()
                || logicalId.getType()!=String.class
                || !java.lang.reflect.Modifier.isFinal(logicalId.getModifiers())
                || java.lang.reflect.Modifier.isStatic(logicalId.getModifiers()))
            throw new IllegalArgumentException("NAV45 exact signed immutable MediaItem ID required");
        logicalId.setAccessible(true);
        selectedLogicalItemIdField=logicalId;
    }
    private static final class SelectedItemProbe {
        final WeakReference<Object> holder,source;
        int tries;
        boolean finalResult;
        SelectedItemProbe(Object holder,Object source) {
            this.holder=new WeakReference<>(holder);
            this.source=new WeakReference<>(source);
        }
    }
    private final ArrayList<SelectedItemProbe> selectedItemProbes=new ArrayList<>();

    synchronized void setSelectedMediaItemSourceFields(
            Field playbackTimeline,Field periodWindowIndex,Field windowMediaItem,
            Field sourceMediaItem,Method periodByUid,Method windowByIndex,
            Constructor<?> periodConstructor,Constructor<?> windowConstructor) {
        if(currentPlaybackIdField==null || playbackTimeline==null
                || periodWindowIndex==null || windowMediaItem==null
                || sourceMediaItem==null || periodByUid==null || windowByIndex==null
                || periodConstructor==null || windowConstructor==null
                || playbackTimeline.getDeclaringClass()!=currentPlaybackIdField.getDeclaringClass()
                || periodWindowIndex.getType()!=int.class
                || windowMediaItem.getType()!=sourceMediaItem.getType()
                || periodByUid.getParameterCount()!=2
                || periodByUid.getParameterTypes()[0]!=Object.class
                || periodByUid.getParameterTypes()[1]!=periodWindowIndex.getDeclaringClass()
                || periodByUid.getReturnType()!=periodWindowIndex.getDeclaringClass()
                || !periodByUid.getDeclaringClass().isAssignableFrom(playbackTimeline.getType())
                || windowByIndex.getParameterCount()!=3
                || windowByIndex.getParameterTypes()[0]!=int.class
                || windowByIndex.getParameterTypes()[1]!=windowMediaItem.getDeclaringClass()
                || windowByIndex.getParameterTypes()[2]!=long.class
                || windowByIndex.getReturnType()!=windowMediaItem.getDeclaringClass()
                || !windowByIndex.getDeclaringClass().isAssignableFrom(playbackTimeline.getType())
                || periodConstructor.getDeclaringClass()!=periodWindowIndex.getDeclaringClass()
                || windowConstructor.getDeclaringClass()!=windowMediaItem.getDeclaringClass()) {
            throw new IllegalArgumentException("NAV44 exact original Timeline/MediaItem target required");
        }
        for(Field f:new Field[]{playbackTimeline,periodWindowIndex,
                windowMediaItem,sourceMediaItem}) f.setAccessible(true);
        periodByUid.setAccessible(true);
        windowByIndex.setAccessible(true);
        periodConstructor.setAccessible(true);
        windowConstructor.setAccessible(true);
        selectedPlaybackTimelineField=playbackTimeline;
        selectedPeriodWindowIndexField=periodWindowIndex;
        selectedWindowMediaItemField=windowMediaItem;
        selectedSourceMediaItemField=sourceMediaItem;
        selectedPeriodByUid=periodByUid;
        selectedWindowByIndex=windowByIndex;
        selectedPeriodConstructor=periodConstructor;
        selectedWindowConstructor=windowConstructor;
    }

    // Resolve only the signed Timeline contract shape getIndexOfPeriod(Object):int.
    // The obfuscated method name is irrelevant; ambiguity disables this optional
    // structural fallback and leaves the original reference-only gate unchanged.
    synchronized void setSelectedPeriodIndexByUidMethod(Method method) {
        if(method==null || selectedPlaybackTimelineField==null
                || method.getParameterCount()!=1
                || method.getParameterTypes()[0]!=Object.class
                || method.getReturnType()!=int.class
                || java.lang.reflect.Modifier.isStatic(method.getModifiers())
                || !method.getDeclaringClass().isAssignableFrom(
                    selectedPlaybackTimelineField.getType()))
            throw new IllegalArgumentException("NAV92 exact Timeline period-index method required");
        method.setAccessible(true);
        selectedPeriodIndexByUid=method;
    }

    private int timelinePeriodIndex(Object timeline,Object uid) {
        if(timeline==null || uid==null || selectedPeriodIndexByUid==null)
            return -1;
        try {
            if(!selectedPeriodIndexByUid.getDeclaringClass().isInstance(timeline))
                return -1;
            Object result=selectedPeriodIndexByUid.invoke(timeline,uid);
            return result instanceof Integer?((Integer)result).intValue():-1;
        } catch(Throwable ignored) { return -1; }
    }

    private SelectedItemProbe sampleSelectedSource(Object holder,Object source) {
        if(selectedItemSourceHook<=0 || selectedPlaybackTimelineField==null
                || holder==null || source==null)return null;
        for(int i=selectedItemProbes.size()-1;i>=0;i--) {
            SelectedItemProbe prior=selectedItemProbes.get(i);
            if(prior.holder.get()==null || prior.source.get()==null) {
                selectedItemProbes.remove(i);continue;
            }
            if(prior.holder.get()==holder && prior.source.get()==source) {
                if(prior.finalResult || prior.tries>=3)return null;
                prior.tries++;
                return prior;
            }
        }
        if(selectedItemProbes.size()>=24)selectedItemProbes.remove(0);
        SelectedItemProbe fresh=new SelectedItemProbe(holder,source);
        fresh.tries=1;
        selectedItemProbes.add(fresh);
        return fresh;
    }

    private void observeSelectedMediaItemSameRead(Object engine,Object holder,Object source) {
        SelectedItemProbe probe=sampleSelectedSource(holder,source);
        if(probe==null || engine==null)return;
        currentMediaItemSourceWitness=null;
        try {
            if(!selectedSourceMediaItemField.getDeclaringClass().isInstance(source))
                throw new IllegalStateException("NAV44_SOURCE_CLASS_OTHER");
            Object info=currentEnginePlaybackInfoField.get(engine);
            Object holderInfo=currentHolderInfoField.get(holder);
            if(info==null || holderInfo==null)throw new IllegalStateException();
            Object playbackId=currentPlaybackIdField.get(info);
            Object holderId=currentHolderIdField.get(holderInfo);
            if(playbackId==null || holderId==null)throw new IllegalStateException();
            Object uid=currentPeriodUidField.get(playbackId);
            if(uid==null || uid!=currentPeriodUidField.get(holderId)
                    || currentPeriodFirstIntField.getInt(playbackId)
                        !=currentPeriodFirstIntField.getInt(holderId)
                    || currentPeriodSecondIntField.getInt(playbackId)
                        !=currentPeriodSecondIntField.getInt(holderId))
                throw new IllegalStateException();
            int first=currentPeriodFirstIntField.getInt(playbackId);
            int second=currentPeriodSecondIntField.getInt(playbackId);
            Object timeline=selectedPlaybackTimelineField.get(info);
            if(timeline==null)throw new IllegalStateException();
            Object periodScratch=selectedPeriodConstructor.newInstance();
            Object period=selectedPeriodByUid.invoke(timeline,uid,periodScratch);
            if(period!=periodScratch)throw new IllegalStateException();
            int windowIndex=selectedPeriodWindowIndexField.getInt(period);
            if(windowIndex<0)throw new IllegalStateException();
            Object windowScratch=selectedWindowConstructor.newInstance();
            Object window=selectedWindowByIndex.invoke(timeline,windowIndex,windowScratch,0L);
            if(window!=windowScratch)throw new IllegalStateException();
            Object selected=selectedWindowMediaItemField.get(window);
            Object sourceItem=selectedSourceMediaItemField.get(source);
            if(selected==null || sourceItem==null)throw new IllegalStateException();
            // The sampled Player/PeriodID, current Timeline and live holder
            // MUST still be unchanged after both original read-only lookups.
            if(currentEnginePlaybackInfoField.get(engine)!=info
                    || currentPlaybackIdField.get(info)!=playbackId
                    || currentHolderInfoField.get(holder)!=holderInfo
                    || currentHolderIdField.get(holderInfo)!=holderId
                    || selectedPlaybackTimelineField.get(info)!=timeline
                    || currentPeriodUidField.get(playbackId)!=uid
                    || currentPeriodUidField.get(holderId)!=uid
                    || currentPeriodFirstIntField.getInt(playbackId)!=first
                    || currentPeriodFirstIntField.getInt(holderId)!=first
                    || currentPeriodSecondIntField.getInt(playbackId)!=second
                    || currentPeriodSecondIntField.getInt(holderId)!=second
                    || selectedSourceMediaItemField.get(source)!=sourceItem
                    || liveQueueSlotMatches(engine,holder)!=1) {
                selectedItemSlotChanged=inc(selectedItemSlotChanged);
                return;
            }
            // A stable SLOT_B pointer is not enough if its period's
            // underlying source changes without changing the queue holder.
            // Only the signed-direct period/wrapper paths can be re-read;
            // adapter ambiguity fails closed, never borrows an old link.
            Object nested=holderWrapperField.get(holder);
            Object exactPeriod=null;
            if(exactPeriodClass.isInstance(nested))exactPeriod=nested;
            else if(exactWrapperClass.isInstance(nested)) {
                Object original=wrapperPeriodField.get(nested);
                if(exactPeriodClass.isInstance(original))exactPeriod=original;
            }
            if(exactPeriod==null || periodSourceField.get(exactPeriod)!=source) {
                selectedItemSlotChanged=inc(selectedItemSlotChanged);
                return;
            }
            probe.finalResult=true;
            if(selected==sourceItem) {
                Object[] setter=exactOriginalSetterGenerationAtMode0(source);
                if(setter!=null&&setter.length==5&&setter[3]==source
                        &&setter[4] instanceof Long) {
                    long generation=((Long)setter[4]).longValue();
                    if(generation>=0L&&generation==earlySourceGeneration
                            &&exactCurrentOriginalMediaItemForPeriod(exactPeriod,source,selected))
                        currentMediaItemSourceWitness=new CurrentMediaItemSourceWitness(
                            engine,holder,exactPeriod,source,selected,playbackId,holderId,generation);
                }
                selectedItemSame=inc(selectedItemSame);
            } else selectedItemDifferent=inc(selectedItemDifferent);
            if(selectedLogicalIdHook>0 && selectedLogicalItemIdField!=null) {
                // Only two immutable String fields; comparison is local.
                // Nonempty equality is candidate logical item identity,
                // NOT a selected edition/generation/PCM proof.
                try {
                    Object a=selectedLogicalItemIdField.get(selected);
                    Object b=selectedLogicalItemIdField.get(sourceItem);
                    boolean selectedBlank=!(a instanceof String) || ((String)a).isEmpty();
                    boolean sourceBlank=!(b instanceof String) || ((String)b).isEmpty();
                    if(selectedBlank || sourceBlank) {
                        selectedLogicalIdBlank=inc(selectedLogicalIdBlank);
                        if(selectedBlank && sourceBlank)
                            selectedLogicalIdBothBlank=inc(selectedLogicalIdBothBlank);
                        else if(selectedBlank)
                            selectedLogicalIdSelectedBlankOnly=inc(selectedLogicalIdSelectedBlankOnly);
                        else
                            selectedLogicalIdSourceBlankOnly=inc(selectedLogicalIdSourceBlankOnly);
                    } else if(((String)a).equals((String)b)) {
                        selectedLogicalIdMatch=inc(selectedLogicalIdMatch);
                    } else selectedLogicalIdDifferent=inc(selectedLogicalIdDifferent);
                } catch(Throwable ignoredId) {
                    selectedLogicalIdUnavailable=inc(selectedLogicalIdUnavailable);
                }
            }
        } catch(Throwable ignored) {
            selectedItemUnavailable=inc(selectedItemUnavailable);
        }
    }

    synchronized void setCurrentPlaybackPeriodFields(
            Field engineInfo,Field playbackId,Field holderInfo,Field holderId,
            Field uid,Field first,Field second) {
        if(engineInfo==null || playbackId==null || holderInfo==null
                || holderId==null || uid==null || first==null || second==null
                || engineInfo.getType()!=playbackId.getDeclaringClass()
                || holderInfo.getType()!=holderId.getDeclaringClass()
                || playbackId.getType()!=holderId.getType()
                || uid.getDeclaringClass()!=playbackId.getType()
                || first.getDeclaringClass()!=playbackId.getType()
                || second.getDeclaringClass()!=playbackId.getType()
                || uid.getType()!=Object.class
                || first.getType()!=int.class || second.getType()!=int.class
                || first.equals(second))
            throw new IllegalArgumentException("Exact signed PlaybackInfo/holder PeriodID fields required");
        for(Field f:new Field[]{engineInfo,playbackId,holderInfo,holderId,uid,first,second})
            f.setAccessible(true);
        currentEnginePlaybackInfoField=engineInfo;
        currentPlaybackIdField=playbackId;
        currentHolderInfoField=holderInfo;
        currentHolderIdField=holderId;
        currentPeriodUidField=uid;
        currentPeriodFirstIntField=first;
        currentPeriodSecondIntField=second;
    }

    private void observeCurrentPlaybackPeriodAtRead(Object engine,Object holder,boolean eosUnverified) {
        if(currentPeriodAtReadHook<=0 || currentEnginePlaybackInfoField==null
                || engine==null || holder==null)return;
        try {
            Object info=currentEnginePlaybackInfoField.get(engine);
            Object holderInfo=currentHolderInfoField.get(holder);
            if(info==null || holderInfo==null) {
                if(eosUnverified)periodUnknownEosUnavailable=inc(periodUnknownEosUnavailable);
                else currentPeriodUnavailableAtRead=inc(currentPeriodUnavailableAtRead);
                return;
            }
            Object playbackId=currentPlaybackIdField.get(info);
            Object activeId=currentHolderIdField.get(holderInfo);
            if(playbackId==null || activeId==null) {
                if(eosUnverified)periodUnknownEosUnavailable=inc(periodUnknownEosUnavailable);
                else currentPeriodUnavailableAtRead=inc(currentPeriodUnavailableAtRead);
                return;
            }
            Object playerUid=currentPeriodUidField.get(playbackId);
            Object holderUid=currentPeriodUidField.get(activeId);
            int playerFirst=currentPeriodFirstIntField.getInt(playbackId);
            int holderFirst=currentPeriodFirstIntField.getInt(activeId);
            int playerSecond=currentPeriodSecondIntField.getInt(playbackId);
            int holderSecond=currentPeriodSecondIntField.getInt(activeId);
            // Reject replaced PlaybackInfo, holder info or MediaPeriodId during
            // sampling; immutable identity alone is not a generation stamp.
            if(currentEnginePlaybackInfoField.get(engine)!=info
                    || currentHolderInfoField.get(holder)!=holderInfo
                    || currentPlaybackIdField.get(info)!=playbackId
                    || currentHolderIdField.get(holderInfo)!=activeId
                    || currentPeriodUidField.get(playbackId)!=playerUid
                    || currentPeriodUidField.get(activeId)!=holderUid
                    || currentPeriodFirstIntField.getInt(playbackId)!=playerFirst
                    || currentPeriodFirstIntField.getInt(activeId)!=holderFirst
                    || currentPeriodSecondIntField.getInt(playbackId)!=playerSecond
                    || currentPeriodSecondIntField.getInt(activeId)!=holderSecond) {
                if(eosUnverified)periodUnknownEosUnavailable=inc(periodUnknownEosUnavailable);
                else currentPeriodUnavailableAtRead=inc(currentPeriodUnavailableAtRead);
                return;
            }
            // The queue pointer may move while fields are sampled.
            // Never count a stale holder after the second live-slot check.
            if(liveQueueSlotMatches(engine,holder)!=1) {
                if(eosUnverified)periodUnknownEosUnavailable=inc(periodUnknownEosUnavailable);
                else currentPeriodUnavailableAtRead=inc(currentPeriodUnavailableAtRead);
                return;
            }
            if(playbackId==activeId) {
                if(eosUnverified)periodUnknownEosSame=inc(periodUnknownEosSame);
                else currentPeriodSameReferenceAtRead=inc(currentPeriodSameReferenceAtRead);
            } else if(playerUid!=null && playerUid==holderUid
                    && playerFirst==holderFirst && playerSecond==holderSecond) {
                if(eosUnverified)periodUnknownEosUidInts=inc(periodUnknownEosUidInts);
                else currentPeriodUidAndIntsAtRead=inc(currentPeriodUidAndIntsAtRead);
            } else if(playerUid!=null && playerUid==holderUid) {
                if(eosUnverified)periodUnknownEosUidOnly=inc(periodUnknownEosUidOnly);
                else currentPeriodUidOnlyAtRead=inc(currentPeriodUidOnlyAtRead);
            } else {
                if(eosUnverified)periodUnknownEosDifferent=inc(periodUnknownEosDifferent);
                else currentPeriodDifferentAtRead=inc(currentPeriodDifferentAtRead);
            }
        } catch(Throwable ignored) {
            if(eosUnverified)periodUnknownEosUnavailable=inc(periodUnknownEosUnavailable);
            else currentPeriodUnavailableAtRead=inc(currentPeriodUnavailableAtRead);
        }
    }

    /**
     * Candidate selected original PeriodID at the instant of consumption.
     * Fail closed across queue moves, source rebinding, MediaPeriod adapters
     * and replacement of PlaybackInfo/period objects. Never call equals().
     */
    private boolean originalPeriodIdStillCurrent(Object engine,Object holder) {
        if(engine==null || holder==null || currentEnginePlaybackInfoField==null
                || currentPlaybackIdField==null || currentHolderInfoField==null
                || currentHolderIdField==null || currentPeriodUidField==null
                || currentPeriodFirstIntField==null
                || currentPeriodSecondIntField==null)return false;
        try {
            Object info=currentEnginePlaybackInfoField.get(engine);
            Object holderInfo=currentHolderInfoField.get(holder);
            if(info==null || holderInfo==null)return false;
            Object a=currentPlaybackIdField.get(info);
            Object b=currentHolderIdField.get(holderInfo);
            if(a==null || b==null)return false;
            Object uid=currentPeriodUidField.get(a);
            if(uid==null || uid!=currentPeriodUidField.get(b))return false;
            int first=currentPeriodFirstIntField.getInt(a);
            int second=currentPeriodSecondIntField.getInt(a);
            if(first!=currentPeriodFirstIntField.getInt(b)
                    || second!=currentPeriodSecondIntField.getInt(b))return false;
            return currentEnginePlaybackInfoField.get(engine)==info
                && currentHolderInfoField.get(holder)==holderInfo
                && currentPlaybackIdField.get(info)==a
                && currentHolderIdField.get(holderInfo)==b
                && currentPeriodUidField.get(a)==uid
                && currentPeriodUidField.get(b)==uid
                && currentPeriodFirstIntField.getInt(a)==first
                && currentPeriodFirstIntField.getInt(b)==first
                && currentPeriodSecondIntField.getInt(a)==second
                && currentPeriodSecondIntField.getInt(b)==second
                && liveQueueSlotMatches(engine,holder)==1;
        } catch(Throwable ignored) { return false; }
    }

    /**
     * A1-408 owner buttons ONLY. Signed 2025 e.break PC1272 invokes
     * Object.equals(player UID, selected holder UID); using reference equality
     * here rejects a legitimately recreated, value-equal platform Pair UID.
     * This DOES NOT grant same-track/Source/current-period ownership on its
     * own: ownerSelectedPeriodStatus additionally requires exact SLOT_B and
     * original Source; caller requires exact signed TrackWrapper/Player/epoch.
     *
     * Ordinary CELIKOM read/admission retains its historical stricter
     * originalPeriodIdStillCurrent() policy.
     */
    private boolean ownerSignedPeriodIdStillCurrent(Object engine,Object holder) {
        if(engine==null||holder==null||currentEnginePlaybackInfoField==null
                ||currentPlaybackIdField==null||currentHolderInfoField==null
                ||currentHolderIdField==null||currentPeriodUidField==null
                ||currentPeriodFirstIntField==null
                ||currentPeriodSecondIntField==null)return false;
        try {
            Object info=currentEnginePlaybackInfoField.get(engine);
            Object holderInfo=currentHolderInfoField.get(holder);
            if(info==null||holderInfo==null)return false;
            Object playbackId=currentPlaybackIdField.get(info);
            Object selectedId=currentHolderIdField.get(holderInfo);
            if(playbackId==null||selectedId==null)return false;
            Object playerUid=currentPeriodUidField.get(playbackId);
            Object holderUid=currentPeriodUidField.get(selectedId);
            if(playerUid==null||holderUid==null
                    ||!playerUid.equals(holderUid))return false;
            int first=currentPeriodFirstIntField.getInt(playbackId);
            int second=currentPeriodSecondIntField.getInt(playbackId);
            if(first!=currentPeriodFirstIntField.getInt(selectedId)
                    ||second!=currentPeriodSecondIntField.getInt(selectedId))
                return false;
            // Do not accept an equal UID from a stale/other queue epoch.
            return currentEnginePlaybackInfoField.get(engine)==info
                && currentHolderInfoField.get(holder)==holderInfo
                && currentPlaybackIdField.get(info)==playbackId
                && currentHolderIdField.get(holderInfo)==selectedId
                && currentPeriodUidField.get(playbackId)==playerUid
                && currentPeriodUidField.get(selectedId)==holderUid
                && currentPeriodFirstIntField.getInt(playbackId)==first
                && currentPeriodFirstIntField.getInt(selectedId)==first
                && currentPeriodSecondIntField.getInt(playbackId)==second
                && currentPeriodSecondIntField.getInt(selectedId)==second
                && liveQueueSlotMatches(engine,holder)==1;
        }catch(Throwable ignored) {return false;}
    }

    private boolean holderStillHasOriginalSource(Object holder,Object expectedSource) {
        if(holder==null || expectedSource==null || holderWrapperField==null
                || wrapperPeriodField==null || periodSourceField==null
                || exactPeriodClass==null)return false;
        try {
            Object nested=holderWrapperField.get(holder);
            Object period=null;
            if(exactPeriodClass.isInstance(nested))period=nested;
            else if(exactWrapperClass!=null && exactWrapperClass.isInstance(nested)) {
                Object underlying=wrapperPeriodField.get(nested);
                if(exactPeriodClass.isInstance(underlying))period=underlying;
            }
            return period!=null && periodSourceField.get(period)==expectedSource
                    && holderWrapperField.get(holder)==nested;
        } catch(Throwable ignored) { return false; }
    }

    // Require the same period object, not just another period of the same
    // source. No broad traversal or fallback to a guessed source.
    private boolean holderStillHasExactPeriod(Object holder,Object expectedPeriod,Object expectedSource) {
        if(holder==null || expectedPeriod==null || expectedSource==null
                || holderWrapperField==null || wrapperPeriodField==null
                || periodSourceField==null || exactPeriodClass==null)return false;
        try {
            Object nested=holderWrapperField.get(holder);
            Object observed=nested;
            boolean wrapped=exactWrapperClass!=null && exactWrapperClass.isInstance(nested);
            if(wrapped)observed=wrapperPeriodField.get(nested);
            // Do not attribute an indirect adapter unless independently
            // resolved; this new witness is deliberately direct-only.
            return exactPeriodClass.isInstance(observed) && observed==expectedPeriod
                && periodSourceField.get(observed)==expectedSource
                && holderWrapperField.get(holder)==nested
                && (!wrapped || wrapperPeriodField.get(nested)==observed);
        } catch(Throwable ignored) {return false;}
    }

    private int liveQueueSlotHook,queueSlotAttachSame,queueSlotAttachOther;
    private int queueSlotAttachUnavailable,queueSlotReadSame,queueSlotReadOther;
    private int queueSlotReadUnavailable,queueSlotReadMinus4;
    // NAV57: enabled/pre-start renderer reads still carry the selected live period.
    // These bins never imply STATE_STARTED or audible output.
    private int queueSlotReadNotStartedSame,queueSlotReadNotStartedOther;
    private int queueSlotReadNotStartedUnavailable;
    private int queueSlotReadNotStartedPeriodIdSame,queueSlotReadNotStartedPeriodIdOther;
    private int queueSlotReadNotStartedPeriodIdUnavailable;
    private final ArrayList<Link> engineHolderLinks = new ArrayList<>();
    private final ArrayList<ComparatorLink> comparatorLinks = new ArrayList<>();
    private final ArrayList<Link> links = new ArrayList<>();
    // Unscoped renderer/stream observations are separate: never infer holder identity.
    private final ArrayList<Link> unscopedLinks = new ArrayList<>();
    // 0 not attempted/guarded, 1 registered, -1 failed.
    private int queueHook, attachHook, readHook, detachHook, secondaryCallerHook, engineScopeHook;
    private int engineEnters, engineHolderStreamMatch, engineHolderStreamDifferent;
    private int engineHolderArrayUnavailable, engineReadMinus4, engineReadMinus5;
    private int engineReadMinus3, engineReadOther;
    // NAV24 additional *original method* values: renderer kind 1 and state 2
    // observed on the exact same strict engine-holder-to-read link.
    // Numbers alone do not attest audible PCM, selected track or edition.
    private int typeStateAccessHook, bufferEosAccessHook, rendererComparatorHook;
    private int rendererComparatorTrue, rendererComparatorFalse, rendererComparatorUnavailable;
    // NAV27: read-only timing/alias discriminator. At-call cohorts never
    // upgrade the comparator boolean to selected-track identity.
    private int comparatorAtEngineMatch, comparatorAtEngineOther, comparatorAtNoEngine;
    private int comparatorAtAttachedStream, comparatorAtNoAttachedStream;
    private int comparatorClearedAttachSameTrio, comparatorClearedAttachDifferentStream;
    private int comparatorClearedAttachDifferentHolder, comparatorClearedAttachUnscoped;
    private int engineComparatorType1State2ReadTrue, engineComparatorType1State2ReadFalse;
    private int engineComparatorType1State2ReadTrueMinus4, engineComparatorType1State2ReadFalseMinus4;
    private int engineRendererType1, engineRendererTypeOther;
    private int engineType1State2, engineType1StateOther, engineTypeStateUnavailable;
    private int engineAudioState2Minus4, engineAudioState2Minus5;
    private int engineAudioState2Minus3, engineAudioState2Other;
    // NAV25: the original RF2 buffer's inherited EOS flag, never payload.
    // Non-EOS is a read-buffer witness only, NOT audible PCM or track identity.
    private int engineAudioState2BufferNonEos, engineAudioState2BufferEos;
    private int engineAudioState2BufferUnavailable;
    private int secondaryCallerEnters, secondaryCallerStreamMatches, secondaryCallerStreamDiffers;
    private int unscopedSecondaryMatches, unscopedOutsideSecondary, unscopedSecondaryDiffers;
    private int scopeEnters, pairedAttaches, unknownAttaches, attachConflicts;
    private int readSame, readDifferent, readUnknown, detachCount;
    private int unscopedReadSame, unscopedReadDifferent;
    // Return code of original b.g(), only after a matching attached stream
    // remains present across the call. -4 can also be EOS; never claim audible PCM.
    private int returnMinus4,returnMinus5,returnMinus3,returnOther,returnUnlinked;
    // Separate real queue-holder-scoped returns from weaker unscoped aliases.
    // NAV20 aggregated these, so its MANY(-4) could all be unscoped.
    private int strongMinus4,strongMinus5,strongMinus3,strongOther;
    private int weakMinus4,weakMinus5,weakMinus3,weakOther;
    private int totalReadObservations;
    private int readSamplesRemaining = 8;
    private int baseReadAttachLimited,baseReadSessionLimited,baseReadPoisoned;
    private long lateReadEpoch;
    private int lateReadRemaining,lateReadObservations,lateReadWindows,lateReadSessionLimited;
    private boolean poisoned;

    Scope enter(Object renderer,Object holder) {
        Scope frame=new Scope(renderer,holder,inAttach.get());
        inAttach.set(frame);
        synchronized(this) { scopeEnters=inc(scopeEnters); }
        return frame;
    }
    void exit(Scope scope) {
        Scope active=inAttach.get();
        if (active==scope) {
            if (scope.parent==null) inAttach.remove();
            else inAttach.set(scope.parent);
        } else {
            // Fail closed. Never let an incomplete scope attest identity.
            inAttach.remove();
            synchronized(this) { poisoned=true; }
        }
    }

    CallerFrame enterSecondaryCaller(Object renderer,Object stream) {
        CallerFrame frame=new CallerFrame(renderer,stream,inSecondaryCaller.get());
        inSecondaryCaller.set(frame);
        synchronized(this) { secondaryCallerEnters=inc(secondaryCallerEnters); }
        return frame;
    }

    void exitSecondaryCaller(CallerFrame frame) {
        CallerFrame active=inSecondaryCaller.get();
        if(active==frame) {
            if(frame.parent==null) inSecondaryCaller.remove();
            else inSecondaryCaller.set(frame.parent);
        } else {
            // Never allow broken nested callsite lifetimes to attest identity.
            inSecondaryCaller.remove();
            synchronized(this) { poisoned=true; }
        }
    }

    /**
     * A version-locked, one-time reflection handle to the Lxh6.[LR29 field.
     * Caller verifies its exact declared type and uniqueness before install.
     * No stream contents or private member values are serialized.
     */
    TrackPlayerScope enterTrackPlayerSource(Object wrapper) {
        TrackPlayerScope frame=new TrackPlayerScope(wrapper,inPlayerTrack.get());
        inPlayerTrack.set(frame);
        synchronized(this) {
            if(wrapper!=null)trackPlayerScopeEnter=inc(trackPlayerScopeEnter);
        }
        return frame;
    }

    void exitTrackPlayerSource(TrackPlayerScope frame) {
        TrackPlayerScope active=inPlayerTrack.get();
        if(active==frame) {
            if(frame.parent==null)inPlayerTrack.remove();
            else inPlayerTrack.set(frame.parent);
        } else {
            inPlayerTrack.remove();
            synchronized(this) { poisoned=true; }
        }
    }

    synchronized void onNativePlayerSourceSetter(Object source) {
        TrackPlayerScope scope=inPlayerTrack.get();
        if(poisoned || source==null)return;
        if(scope==null || scope.wrapper==null) {
            playerSourceUnscoped=inc(playerSourceUnscoped);
            return;
        }
        playerSourceSameScope=inc(playerSourceSameScope);
        for(int i=playerSources.size()-1;i>=0;i--) {
            PlayerSourceLink prior=playerSources.get(i);
            Object oldSource=prior.source.get(),oldWrapper=prior.wrapper.get();
            if(oldSource==null || oldWrapper==null) {
                playerSources.remove(i);
                continue;
            }
            if(oldSource==source) {
                if(oldWrapper!=scope.wrapper) {
                    prior.conflicted=true;
                    playerSourceConflict=inc(playerSourceConflict);
                }
                return;
            }
        }
        if(playerSources.size()>=MAX_HANDLES)playerSources.remove(0);
        playerSources.add(new PlayerSourceLink(scope.wrapper,source));
    }

    NativePeriodAdapterScope enterNativePeriodAdapter(Object owner) {
        return enterNativePeriodAdapter(owner,null); // historical read-only fixtures
    }
    NativePeriodAdapterScope enterNativePeriodAdapter(
            Object owner,Object originalPeriodId) {
        NativePeriodAdapterScope frame=new NativePeriodAdapterScope(
            owner,originalPeriodId,inPeriodAdapter.get());
        inPeriodAdapter.set(frame);
        synchronized(this) {
            if(owner!=null)periodAdapterScopeEnter=inc(periodAdapterScopeEnter);
        }
        return frame;
    }

    void exitNativePeriodAdapter(NativePeriodAdapterScope frame) {
        NativePeriodAdapterScope current=inPeriodAdapter.get();
        if(current==frame) {
            if(frame.parent==null)inPeriodAdapter.remove();
            else inPeriodAdapter.set(frame.parent);
        } else {
            inPeriodAdapter.remove();
            synchronized(this) { poisoned=true; }
        }
    }

    synchronized void onNativePeriodFactoryResult(Object owner,Object originalPeriod) {
        onNativePeriodFactoryResult(owner,null,originalPeriod); // legacy fixture
    }
    synchronized void onNativePeriodFactoryResult(
            Object owner,Object originalPeriodId,Object originalPeriod) {
        NativePeriodAdapterScope frame=inPeriodAdapter.get();
        if(frame==null || frame.owner==null || frame.owner!=owner
                || originalPeriod==null || exactPeriodClass==null
                || !exactPeriodClass.isInstance(originalPeriod)
                || poisoned || periodFactoryHook<=0)return;
        periodFactoryInScope=inc(periodFactoryInScope);
        if(frame.factoryPeriod!=null) {
            frame.ambiguous=true;
            periodFactoryConflict=inc(periodFactoryConflict);
        } else {
            frame.factoryPeriod=originalPeriod;
            frame.factoryPeriodId=originalPeriodId;
            // Original p96.goto / p96.transient typed arguments must be the
            // SAME instance, not a cloned or prefetched sibling PeriodID.
            if(frame.requestedPeriodId!=originalPeriodId
                    && (frame.requestedPeriodId!=null || originalPeriodId!=null)) {
                frame.ambiguous=true;
                periodFactoryConflict=inc(periodFactoryConflict);
            }
        }
    }

    synchronized void onNativePeriodAdapterReturn(
            NativePeriodAdapterScope frame,Object originalReturn) {
        if(frame==null || inPeriodAdapter.get()!=frame
                || periodAdapterHook<=0 || periodFactoryHook<=0
                || poisoned || frame.ambiguous || frame.factoryPeriod==null
                || originalReturn==null || exactPeriodClass==null)return;
        // Temporal same-frame factory / adapter calls alone do NOT establish
        // an alias. Reject unrelated factory results and prefetch. Require
        // direct Java == OR exact previously signer-verified Lup1 stored
        // Lwh6 field == that original factory period; no type guessing.
        boolean exactAlias=originalReturn==frame.factoryPeriod;
        if(!exactAlias && exactWrapperClass!=null
                && exactWrapperClass.isInstance(originalReturn)
                && wrapperPeriodField!=null) {
            try {
                exactAlias=wrapperPeriodField.get(originalReturn)==frame.factoryPeriod;
            } catch(Throwable ignored) { exactAlias=false; }
        }
        if(!exactAlias)return;
        // A period created under a different successful original Player
        // setter (even if it reuses the same Java source and PeriodID) can
        // never be an early selected continuation of this generation.
        Object sourceAtCreation=null;
        if(periodSourceField!=null) {
            try {sourceAtCreation=periodSourceField.get(frame.factoryPeriod);}
            catch(Throwable ignored) { }
        }
        long setterAtFactory=-1;
        OriginalSetterLineage original=exactOriginalSetterLineage;
        if(sourceAtCreation!=null && original!=null
                && original.source.get()==sourceAtCreation
                && original.generation==earlySourceGeneration
                && exactEarlySetterSourceAtGeneration(
                    sourceAtCreation,original.generation)!=null)
            setterAtFactory=original.generation;
        for(int i=periodAdapters.size()-1;i>=0;i--) {
            NativePeriodAdapterLink old=periodAdapters.get(i);
            Object ret=old.returnedPeriod.get(),inner=old.exactLo96.get();
            if(ret==null || inner==null) { periodAdapters.remove(i); continue; }
            if(ret==originalReturn) {
                if(inner!=frame.factoryPeriod) {
                    frame.ambiguous=true;
                    periodFactoryConflict=inc(periodFactoryConflict);
                    periodAdapters.remove(i);
                } else if(old.periodId.get()!=frame.requestedPeriodId
                        || old.originalSetterGenerationAtFactory!=setterAtFactory) {
                    // Same period reused for a different queue ID or setter
                    // generation cannot retain the previous positive marker.
                    old.periodIdConflicted=true;
                }
                return;
            }
        }
        if(periodAdapters.size()>=MAX_HANDLES)periodAdapters.remove(0);
        periodAdapters.add(new NativePeriodAdapterLink(
            originalReturn,frame.factoryPeriod,
            frame.factoryPeriodId==frame.requestedPeriodId
                ?frame.requestedPeriodId:null,sourceAtCreation,setterAtFactory));
        periodAdapterLinkCreated=inc(periodAdapterLinkCreated);
    }

    /**
     * Original p96.goto(PeriodID) -> p96.transient(PeriodID) -> o96, observed
     * BEFORE prepare. The same source and ID references are mandatory. This
     * is factory lineage only, NEVER selected PlaybackInfo, current queue,
     * publisher Album/edition ID, signed grant or replacement permission.
     * No ID value is exported; references are weak.
     */
    synchronized String classifyMode0OriginalFactoryPeriodIdBeforePrepare(
            Object originalPeriod,Object originalSource) {
        if(poisoned || originalPeriod==null || originalSource==null
                || exactPeriodClass==null
                || !exactPeriodClass.isInstance(originalPeriod)
                || periodSourceField==null)
            return "MODE0_FACTORY_PERIOD_ID_UNAVAILABLE";
        try {
            if(periodSourceField.get(originalPeriod)!=originalSource)
                return "MODE0_FACTORY_PERIOD_ID_SOURCE_MISMATCH";
        } catch(Throwable ignored) {
            return "MODE0_FACTORY_PERIOD_ID_SOURCE_UNAVAILABLE";
        }
        NativePeriodAdapterLink unique=null;
        for(NativePeriodAdapterLink candidate:periodAdapters) {
            if(candidate.exactLo96.get()!=originalPeriod)continue;
            if(unique!=null)return "MODE0_FACTORY_PERIOD_ID_AMBIGUOUS_PERIOD";
            unique=candidate;
        }
        if(unique!=null) {
            if(unique.periodIdConflicted)
                return "MODE0_FACTORY_PERIOD_ID_REUSED_OR_CONFLICT";
            if(unique.sourceAtCreation.get()!=originalSource)
                return "MODE0_FACTORY_PERIOD_ID_SOURCE_CHANGED_OR_WEAK_LOST";
            if(unique.periodId.get()!=null && unique.returnedPeriod.get()!=null) {
                return exactPeriodIdEvidence(originalPeriod,originalSource)!=null
                    ?"MODE0_FACTORY_PERIOD_ID_EXACT_FACTORY_ONLY_NOT_SELECTED"
                    :"MODE0_FACTORY_PERIOD_ID_REUSED_OR_CONFLICT";
            }
        }
        NativeOriginalPeriodBirth birth=uniqueOriginalPeriodBirth(originalPeriod);
        if(birth==null) {
            if(unique==null)return "MODE0_FACTORY_PERIOD_ID_NO_ORIGINAL_FACTORY_LINK";
            if(unique.periodId.get()==null)
                return "MODE0_FACTORY_PERIOD_ID_UNCAPTURED_OR_WEAK_LOST";
            if(unique.returnedPeriod.get()==null)
                return "MODE0_FACTORY_PERIOD_ID_ADAPTER_WEAK_LOST";
            return "MODE0_FACTORY_PERIOD_ID_REUSED_OR_CONFLICT";
        }
        if(birth.conflicted)
            return "MODE0_PERIOD_ID_CONSTRUCTOR_BIRTH_CONFLICT";
        if(birth.periodId.get()==null)
            return "MODE0_PERIOD_ID_CONSTRUCTOR_BIRTH_WEAK_LOST";
        if(birth.setterGenerationAtBirth<0)
            return "MODE0_PERIOD_ID_CONSTRUCTOR_BIRTH_SETTER_GENERATION_UNPROVEN";
        long currentGeneration=exactOriginalSetterGenerationForPeriod(originalPeriod);
        if(currentGeneration<0)
            return "MODE0_PERIOD_ID_CONSTRUCTOR_BIRTH_SOURCE_NOT_CURRENT";
        if(birth.setterGenerationAtBirth!=currentGeneration)
            return "MODE0_PERIOD_ID_CONSTRUCTOR_BIRTH_SETTER_GENERATION_CHANGED";
        return exactPeriodIdEvidence(originalPeriod,originalSource)!=null
            ?"MODE0_PERIOD_ID_EXACT_CONSTRUCTOR_BIRTH_SOURCE_BOUND_NOT_SELECTED"
            :"MODE0_PERIOD_ID_CONSTRUCTOR_BIRTH_SOURCE_OR_ID_MISMATCH";
    }


    /**
     * Optional strengthening of mode0's early PeriodID: at the exact
     * publisher o96.beforePrepare callback, require the same source-bound
     * p96 factory PeriodID or exact o96 constructor-birth PeriodID, an attached
     * live SLOT_B holder and a
     * stable publisher PlaybackInfo current PeriodID key.
     *
     * A same UID/index key is STRUCTURAL evidence only. It cannot prove the
     * selected Track, Album/edition, queue epoch, authorization, first open
     * or decoder. On first prepare there may be NO attached holder at all;
     * this observer must never invent one from the last Player setter.
     */
    synchronized String classifyMode0FactoryPeriodIdAtCurrentPrepare(
            Object originalPeriod,Object originalSource) {
        String factory=classifyMode0OriginalFactoryPeriodIdBeforePrepare(
            originalPeriod,originalSource);
        if(!isExactPeriodIdEvidenceStatus(factory))return factory;
        PeriodIdEvidence periodEvidence=
            exactPeriodIdEvidence(originalPeriod,originalSource);
        if(periodEvidence==null || periodEvidence.periodId==null)
            return "MODE0_FACTORY_CURRENT_PERIOD_ID_LOST";
        Object factoryId=periodEvidence.periodId;
        long factoryGeneration=periodEvidence.setterGeneration;
        if(factoryGeneration<0)
            return "MODE0_FACTORY_CURRENT_SETTER_GENERATION_UNPROVEN";
        OriginalSetterLineage currentSetter=exactOriginalSetterLineage;
        if(currentSetter==null || earlySourceInFlight!=null
                || currentSetter.generation!=earlySourceGeneration
                || currentSetter.generation!=factoryGeneration
                || currentSetter.source.get()!=originalSource
                || exactEarlySetterSourceAtGeneration(
                    originalSource,currentSetter.generation)==null)
            return "MODE0_FACTORY_CURRENT_SETTER_SUPERSEDED";
        if(currentEnginePlaybackInfoField==null || currentPlaybackIdField==null
                || currentHolderInfoField==null || currentHolderIdField==null
                || currentPeriodUidField==null || currentPeriodFirstIntField==null
                || currentPeriodSecondIntField==null)
            return "MODE0_FACTORY_CURRENT_PLAYBACK_FIELDS_UNAVAILABLE";
        if(!currentPlaybackIdField.getType().isInstance(factoryId))
            return "MODE0_FACTORY_CURRENT_PERIOD_ID_TYPE_MISMATCH";
        Object currentEngine=null,currentHolder=null;
        for(LiveQueueLink link:liveQueueLinks) {
            Object engine=link.engine.get(),holder=link.holder.get();
            if(engine==null || holder==null || liveQueueSlotMatches(engine,holder)!=1)
                continue;
            if(currentEngine!=null
                    && (currentEngine!=engine || currentHolder!=holder))
                return "MODE0_FACTORY_CURRENT_LIVE_SLOT_AMBIGUOUS";
            currentEngine=engine;
            currentHolder=holder;
        }
        if(currentEngine==null)return "MODE0_FACTORY_CURRENT_NO_ATTACHED_SLOT";
        if(!holderStillHasExactPeriod(currentHolder,originalPeriod,originalSource))
            return "MODE0_FACTORY_CURRENT_DIFFERENT_PERIOD";
        try {
            Object info=currentEnginePlaybackInfoField.get(currentEngine);
            Object holderInfo=currentHolderInfoField.get(currentHolder);
            if(info==null || holderInfo==null)
                return "MODE0_FACTORY_CURRENT_INFO_UNAVAILABLE";
            Object playbackId=currentPlaybackIdField.get(info);
            Object holderId=currentHolderIdField.get(holderInfo);
            if(playbackId==null || holderId==null)
                return "MODE0_FACTORY_CURRENT_PLAYER_OR_HOLDER_ID_MISSING";
            Object factoryUid=currentPeriodUidField.get(factoryId);
            Object playerUid=currentPeriodUidField.get(playbackId);
            Object holderUid=currentPeriodUidField.get(holderId);
            if(factoryUid==null || factoryUid!=playerUid
                    || factoryUid!=holderUid)
                return "MODE0_FACTORY_CURRENT_PERIOD_UID_DIFFERENT";
            int first=currentPeriodFirstIntField.getInt(factoryId);
            int second=currentPeriodSecondIntField.getInt(factoryId);
            if(first!=currentPeriodFirstIntField.getInt(playbackId)
                    || first!=currentPeriodFirstIntField.getInt(holderId)
                    || second!=currentPeriodSecondIntField.getInt(playbackId)
                    || second!=currentPeriodSecondIntField.getInt(holderId))
                return "MODE0_FACTORY_CURRENT_PERIOD_INDEX_DIFFERENT";
            // Protect against queued Next/replay or reused Java period/ID
            // while examining signed-original reflection fields.
            if(currentEnginePlaybackInfoField.get(currentEngine)!=info
                    || currentHolderInfoField.get(currentHolder)!=holderInfo
                    || currentPlaybackIdField.get(info)!=playbackId
                    || currentHolderIdField.get(holderInfo)!=holderId
                    || currentPeriodUidField.get(factoryId)!=factoryUid
                    || currentPeriodUidField.get(playbackId)!=factoryUid
                    || currentPeriodUidField.get(holderId)!=factoryUid
                    || currentPeriodFirstIntField.getInt(factoryId)!=first
                    || currentPeriodSecondIntField.getInt(factoryId)!=second
                    || currentPeriodFirstIntField.getInt(playbackId)!=first
                    || currentPeriodSecondIntField.getInt(playbackId)!=second
                    || currentPeriodFirstIntField.getInt(holderId)!=first
                    || currentPeriodSecondIntField.getInt(holderId)!=second
                    || liveQueueSlotMatches(currentEngine,currentHolder)!=1
                    || !holderStillHasExactPeriod(
                        currentHolder,originalPeriod,originalSource)
                    || !originalPeriodIdStillCurrent(currentEngine,currentHolder)
                    || exactOriginalSetterLineage!=currentSetter
                    || currentSetter.generation!=earlySourceGeneration
                    || currentSetter.generation!=factoryGeneration
                    || exactEarlySetterSourceAtGeneration(
                        originalSource,currentSetter.generation)==null
                    || !isExactPeriodIdEvidenceStatus(
                        classifyMode0OriginalFactoryPeriodIdBeforePrepare(
                            originalPeriod,originalSource)))
                return "MODE0_FACTORY_CURRENT_CHANGED_DURING_OBSERVE";
            // Same object reference can be stronger than structural key, but
            // neither can upgrade the read-only admission or issuer edition.
            return factoryId==playbackId && factoryId==holderId
                ? "MODE0_FACTORY_CURRENT_PERIOD_REFERENCE_STRUCTURAL_ONLY"
                : "MODE0_FACTORY_CURRENT_PERIOD_KEY_STRUCTURAL_ONLY";
        } catch(Throwable ignored) {
            return "MODE0_FACTORY_CURRENT_REFLECTION_UNAVAILABLE";
        }
    }


    /**
     * Source-owned original ExoPlayerImpl d -> exact engine e -> current CD7
     * PeriodID, against the exact p96 factory link or source-bound o96 constructor
     * PeriodID BEFORE prepare.
     * It works without a live renderer/SLOT_B yet but is deliberately only
     * structural playback-info evidence: pending Next, a duplicated PeriodID,
     * missing publisher Album/edition or prefetch can still exist. NEVER
     * authorize alternate bytes, S02/S08, owner grant or a decoder from this.
     */
    synchronized String classifyMode0FactoryPeriodIdAtSetterPlaybackBeforePrepare(
            Object originalPeriod,Object originalSource) {
        String factory=classifyMode0OriginalFactoryPeriodIdBeforePrepare(
            originalPeriod,originalSource);
        if(!isExactPeriodIdEvidenceStatus(factory))return factory;
        PeriodIdEvidence periodEvidence=
            exactPeriodIdEvidence(originalPeriod,originalSource);
        if(periodEvidence==null || periodEvidence.periodId==null)
            return "MODE0_FACTORY_PLAYER_PERIOD_ID_WEAK_LOST";
        Object factoryId=periodEvidence.periodId;
        long factoryGeneration=periodEvidence.setterGeneration;
        if(factoryGeneration<0)
            return "MODE0_FACTORY_PLAYER_SETTER_AT_FACTORY_UNVERIFIED";
        OriginalSetterLineage currentSetter=exactOriginalSetterLineage;
        OriginalPlayerEngineLink owner=originalPlayerEngineLink;
        if(poisoned || earlySourceInFlight!=null || currentSetter==null
                || currentSetter.generation!=earlySourceGeneration
                || currentSetter.generation!=factoryGeneration
                || currentSetter.source.get()!=originalSource
                || exactEarlySetterSourceAtGeneration(
                    originalSource,currentSetter.generation)==null)
            return "MODE0_FACTORY_PLAYER_SETTER_SUPERSEDED";
        if(owner==null || owner.setterGeneration!=currentSetter.generation
                || owner.source.get()!=originalSource
                || originalPlayerEngineField==null)
            return "MODE0_FACTORY_PLAYER_ENGINE_NOT_LINKED";
        Object player=owner.player.get(),engine=owner.engine.get();
        if(player==null || engine==null)
            return "MODE0_FACTORY_PLAYER_ENGINE_WEAK_LOST";
        if(currentEnginePlaybackInfoField==null || currentPlaybackIdField==null
                || currentPeriodUidField==null || currentPeriodFirstIntField==null
                || currentPeriodSecondIntField==null)
            return "MODE0_FACTORY_PLAYER_PLAYBACK_FIELDS_UNAVAILABLE";
        if(!currentPlaybackIdField.getType().isInstance(factoryId))
            return "MODE0_FACTORY_PLAYER_PERIOD_ID_TYPE_MISMATCH";
        try {
            if(originalPlayerEngineField.get(player)!=engine)
                return "MODE0_FACTORY_PLAYER_ENGINE_REBOUND";
            Object info=currentEnginePlaybackInfoField.get(engine);
            if(info==null)return "MODE0_FACTORY_PLAYER_PLAYBACK_INFO_MISSING";
            Object playerId=currentPlaybackIdField.get(info);
            if(playerId==null)return "MODE0_FACTORY_PLAYER_CURRENT_ID_MISSING";
            Object factoryUid=currentPeriodUidField.get(factoryId);
            Object playerUid=currentPeriodUidField.get(playerId);
            if(factoryUid==null || playerUid==null)
                return "MODE0_FACTORY_PLAYER_CURRENT_UID_DIFFERENT";
            boolean sameUidReference=factoryUid==playerUid;
            Object timeline=null;
            int factoryTimelineIndex=-1,playerTimelineIndex=-1;
            if(!sameUidReference) {
                if(selectedPlaybackTimelineField==null
                        || selectedPeriodIndexByUid==null)
                    return "MODE0_FACTORY_PLAYER_CURRENT_UID_DIFFERENT";
                timeline=selectedPlaybackTimelineField.get(info);
                factoryTimelineIndex=timelinePeriodIndex(timeline,factoryUid);
                playerTimelineIndex=timelinePeriodIndex(timeline,playerUid);
                if(factoryTimelineIndex<0
                        || factoryTimelineIndex!=playerTimelineIndex)
                    return "MODE0_FACTORY_PLAYER_CURRENT_UID_DIFFERENT";
            }
            int first=currentPeriodFirstIntField.getInt(factoryId);
            int second=currentPeriodSecondIntField.getInt(factoryId);
            if(first!=currentPeriodFirstIntField.getInt(playerId)
                    || second!=currentPeriodSecondIntField.getInt(playerId))
                return "MODE0_FACTORY_PLAYER_CURRENT_INDEX_DIFFERENT";
            if(originalPlayerEngineField.get(player)!=engine
                    || currentEnginePlaybackInfoField.get(engine)!=info
                    || currentPlaybackIdField.get(info)!=playerId
                    || currentPeriodUidField.get(factoryId)!=factoryUid
                    || currentPeriodUidField.get(playerId)!=playerUid
                    || currentPeriodFirstIntField.getInt(factoryId)!=first
                    || currentPeriodSecondIntField.getInt(factoryId)!=second
                    || currentPeriodFirstIntField.getInt(playerId)!=first
                    || currentPeriodSecondIntField.getInt(playerId)!=second
                    || (!sameUidReference
                        && (selectedPlaybackTimelineField.get(info)!=timeline
                            || timelinePeriodIndex(timeline,factoryUid)!=factoryTimelineIndex
                            || timelinePeriodIndex(timeline,playerUid)!=playerTimelineIndex
                            || factoryTimelineIndex!=playerTimelineIndex))
                    || originalPlayerEngineLink!=owner
                    || exactOriginalSetterLineage!=currentSetter
                    || currentSetter.generation!=earlySourceGeneration
                    || currentSetter.source.get()!=originalSource
                    || owner.setterGeneration!=factoryGeneration
                    || exactEarlySetterSourceAtGeneration(
                        originalSource,currentSetter.generation)==null
                    || !isExactPeriodIdEvidenceStatus(
                        classifyMode0OriginalFactoryPeriodIdBeforePrepare(
                            originalPeriod,originalSource)))
                return "MODE0_FACTORY_PLAYER_CURRENT_CHANGED_DURING_OBSERVE";
            if(playerId==factoryId)
                return "MODE0_FACTORY_PLAYER_CURRENT_ID_SAME_REF_STRUCTURAL_ONLY";
            return sameUidReference
                ? "MODE0_FACTORY_PLAYER_CURRENT_ID_SAME_KEY_STRUCTURAL_ONLY"
                : "MODE0_FACTORY_PLAYER_CURRENT_ID_SAME_TIMELINE_PERIOD_INDEX_STRUCTURAL_ONLY";
        } catch(Throwable ignored) {
            return "MODE0_FACTORY_PLAYER_REFLECTION_UNAVAILABLE";
        }
    }


    /**
     * Read-only exact original source MediaItem ↔ current publisher Timeline
     * BEFORE MediaPeriod.prepare. Only a source-bound, setter-epoch-bound
     * p96 factory PeriodID and the actual d-owned Exo engine may enter this.
     * A same logical ID without SAME Java MediaItem reference is NOT accepted.
     * A same item is NOT publisher AlbumId/edition, authorization or decoder
     * evidence; never authorize audio from this marker.
     */
    interface Mode0ExactCurrentItemObserver {
        String originalSelectedSourceItem(Object originalSource,Object originalMediaItem);
        default String originalSelectedSourceItem(Object originalSource,
                Object originalMediaItem,Object dataSource) {
            return originalSelectedSourceItem(originalSource,originalMediaItem);
        }
    }
    interface Mode0ExactCurrentItemObserverWithDataSource
            extends Mode0ExactCurrentItemObserver {
        @Override default String originalSelectedSourceItem(
                Object originalSource,Object originalMediaItem) {
            return originalSelectedSourceItem(originalSource,originalMediaItem,null);
        }
        @Override String originalSelectedSourceItem(Object originalSource,
                Object originalMediaItem,Object dataSource);
    }
    private Mode0ExactCurrentItemObserver mode0ExactCurrentItemObserver;
    synchronized void setMode0ExactCurrentItemObserver(
            Mode0ExactCurrentItemObserver observer) {
        mode0ExactCurrentItemObserver=observer;
    }
    synchronized void setMode0ExactCurrentItemObserverWithDataSource(
            Mode0ExactCurrentItemObserverWithDataSource observer) {
        mode0ExactCurrentItemObserver=observer;
    }


    /**
     * Read-only exact first-open UID / Child comparison (BETA96).
     * BETA95 saw a factory PeriodUID different from PlaybackInfo current UID.
     * That can be true prefetch OR a parent Timeline / derived child UID.
     * This classifier NEVER authorizes audio or changes selected PeriodID checks.
     * It uses only pinned original publisher reflectors and the exact Child
     * source observer; categories contain no UID, URL or media identifiers.
     */
    synchronized String classifyMode0CurrentUidChildAtFirstOpen(
            Object originalPeriod,Object originalSource,Object dataSource) {
        if(!"MODE0_FACTORY_PLAYER_CURRENT_UID_DIFFERENT".equals(
                classifyMode0FactoryPeriodIdAtSetterPlaybackBeforePrepare(
                    originalPeriod,originalSource)))
            return "UID_CHILD_NO_EXACT_PERIOD_MISMATCH";
        PeriodIdEvidence proof=exactPeriodIdEvidence(originalPeriod,originalSource);
        OriginalSetterLineage setter=exactOriginalSetterLineage;
        OriginalPlayerEngineLink owner=originalPlayerEngineLink;
        if(proof==null || proof.periodId==null || setter==null || owner==null
                || owner.source.get()!=originalSource
                || proof.setterGeneration!=setter.generation
                || owner.setterGeneration!=setter.generation)
            return "UID_CHILD_SOURCE_EPOCH_UNAVAILABLE";
        Object player=owner.player.get(),engine=owner.engine.get();
        if(player==null || engine==null
                || currentPlaybackIdField==null || currentPeriodUidField==null
                || selectedPlaybackTimelineField==null)
            return "UID_CHILD_ENGINE_OR_FIELDS_UNAVAILABLE";
        try {
            if(originalPlayerEngineField.get(player)!=engine)
                return "UID_CHILD_ENGINE_REBOUND";
            Object info=currentEnginePlaybackInfoField.get(engine);
            Object playerId=info==null?null:currentPlaybackIdField.get(info);
            if(playerId==null)return "UID_CHILD_PLAYBACK_ID_MISSING";
            Object factoryUid=currentPeriodUidField.get(proof.periodId);
            Object playerUid=currentPeriodUidField.get(playerId);
            Object timeline=selectedPlaybackTimelineField.get(info);
            if(factoryUid==null || playerUid==null || timeline==null)
                return "UID_CHILD_UID_OR_TIMELINE_MISSING";
            if(factoryUid==playerUid)
                return "UID_CHILD_UID_CHANGED_TO_SAME_REFERENCE";
            String membership;
            if(selectedPeriodIndexByUid==null)membership="NO_INDEX_METHOD";
            else {
                int f=timelinePeriodIndex(timeline,factoryUid);
                int p=timelinePeriodIndex(timeline,playerUid);
                membership=f<0 && p>=0?"FACTORY_ABSENT_PLAYER_PRESENT":
                    f>=0 && p<0?"FACTORY_PRESENT_PLAYER_ABSENT":
                    f<0?"BOTH_ABSENT":
                    f!=p?"DIFFERENT_INDEX":"SAME_INDEX";
            }
            boolean intsSame=currentPeriodFirstIntField.getInt(proof.periodId)
                    ==currentPeriodFirstIntField.getInt(playerId)
                && currentPeriodSecondIntField.getInt(proof.periodId)
                    ==currentPeriodSecondIntField.getInt(playerId);
            String childStatus="NOT_OBSERVED";
            if(selectedPeriodByUid!=null && selectedWindowByIndex!=null
                    && selectedPeriodConstructor!=null
                    && selectedWindowConstructor!=null
                    && selectedPeriodWindowIndexField!=null
                    && selectedWindowMediaItemField!=null) {
                Object scratch=selectedPeriodConstructor.newInstance();
                Object selectedPeriod=selectedPeriodByUid.invoke(timeline,playerUid,scratch);
                if(selectedPeriod!=scratch)childStatus="PLAYER_UID_LOOKUP_FAILED";
                else {
                    int wi=selectedPeriodWindowIndexField.getInt(scratch);
                    if(wi<0)childStatus="WINDOW_INDEX_INVALID";
                    else {
                        Object windowScratch=selectedWindowConstructor.newInstance();
                        Object selectedWindow=selectedWindowByIndex.invoke(
                            timeline,wi,windowScratch,0L);
                        if(selectedWindow!=windowScratch)
                            childStatus="WINDOW_LOOKUP_FAILED";
                        else {
                            Object currentItem=selectedWindowMediaItemField
                                .get(windowScratch);
                            if(currentItem==null)childStatus="CURRENT_ITEM_NULL";
                            else if(mode0ExactCurrentItemObserver==null)
                                childStatus="CHILD_OBSERVER_UNAVAILABLE";
                            else {
                                String verdict=mode0ExactCurrentItemObserver
                                    .originalSelectedSourceItem(
                                        originalSource,currentItem,dataSource);
                                childStatus=
                                    "MODE0_CURRENT_ITEM_EXACT_CHILD_FACTORY_SELECTED_OF6_NO_ISSUER_EDITION"
                                        .equals(verdict)?"SAME_CHILD_REF":
                                    "MODE0_CURRENT_ITEM_SELECTED_OF6_NOT_ORIGINAL_CHILD"
                                        .equals(verdict)?"DIFFERENT_CHILD_REF":"CHILD_NOT_ATTESTED";
                            }
                        }
                    }
                }
            }
            // Reflection can execute vendor methods. Discard all positive
            // observations if anything changed while examining it.
            if(originalPlayerEngineField.get(player)!=engine
                    || originalPlayerEngineLink!=owner
                    || exactOriginalSetterLineage!=setter
                    || currentEnginePlaybackInfoField.get(engine)!=info
                    || currentPlaybackIdField.get(info)!=playerId
                    || currentPeriodUidField.get(proof.periodId)!=factoryUid
                    || currentPeriodUidField.get(playerId)!=playerUid
                    || selectedPlaybackTimelineField.get(info)!=timeline
                    || !"MODE0_FACTORY_PLAYER_CURRENT_UID_DIFFERENT".equals(
                        classifyMode0FactoryPeriodIdAtSetterPlaybackBeforePrepare(
                            originalPeriod,originalSource)))
                return "UID_CHILD_CHANGED_DURING_OBSERVE";
            return "UID_"+membership+(intsSame?"_INTS_SAME_":"_INTS_OTHER_")
                +childStatus;
        } catch(Throwable ignored) {
            return "UID_CHILD_REFLECTION_UNAVAILABLE";
        }
    }


    /**
     * BETA97: the real 2010 source-open uses the SAME original publisher
     * Child MediaItem as PlaybackInfo's current Timeline Window, but its
     * factory-local PeriodUID is absent from the outer Timeline. The only
     * bounded additional proof permitted is an exact Android platform Pair
     * parent->child UID path ending at that very factory UID by Java ==.
     * Same MediaItem alone is insufficient (duplicate/prefetch/Next).
     * No vendor equals(), class name guesses, arbitrary wrapper walking or
     * unbounded recursion. Never infers album/edition or a signed grant.
     */
    synchronized String classifyMode0ParentPairCurrentChildAtFirstOpen(
            Object originalPeriod,Object originalSource,Object dataSource) {
        if(dataSource==null)
            return "MODE0_UID_PAIR_DATASOURCE_NOT_PRESENT";
        if(!"UID_FACTORY_ABSENT_PLAYER_PRESENT_INTS_SAME_SAME_CHILD_REF".equals(
                classifyMode0CurrentUidChildAtFirstOpen(
                    originalPeriod,originalSource,dataSource)))
            return "MODE0_UID_PAIR_EXACT_CURRENT_CHILD_NOT_ATTESTED";
        PeriodIdEvidence proof=exactPeriodIdEvidence(originalPeriod,originalSource);
        OriginalSetterLineage setter=exactOriginalSetterLineage;
        OriginalPlayerEngineLink owner=originalPlayerEngineLink;
        if(proof==null || proof.periodId==null || setter==null || owner==null
                || proof.setterGeneration!=setter.generation
                || owner.setterGeneration!=setter.generation
                || owner.source.get()!=originalSource
                || setter.source.get()!=originalSource
                || setter.generation!=earlySourceGeneration
                || exactEarlySetterSourceAtGeneration(
                    originalSource,setter.generation)==null)
            return "MODE0_UID_PAIR_SOURCE_EPOCH_NOT_ATTESTED";
        Object player=owner.player.get(),engine=owner.engine.get();
        if(player==null || engine==null)
            return "MODE0_UID_PAIR_ENGINE_LOST";
        try {
            if(originalPlayerEngineField.get(player)!=engine)
                return "MODE0_UID_PAIR_ENGINE_REBOUND";
            Object info=currentEnginePlaybackInfoField.get(engine);
            Object playerId=info==null?null:currentPlaybackIdField.get(info);
            if(playerId==null)return "MODE0_UID_PAIR_PLAYBACK_ID_MISSING";
            Object factoryUid=currentPeriodUidField.get(proof.periodId);
            Object parentUid=currentPeriodUidField.get(playerId);
            Object timeline=selectedPlaybackTimelineField.get(info);
            if(factoryUid==null || parentUid==null || timeline==null
                    || selectedPeriodIndexByUid==null)
                return "MODE0_UID_PAIR_UID_TIMELINE_UNAVAILABLE";
            if(timelinePeriodIndex(timeline,factoryUid)>=0
                    || timelinePeriodIndex(timeline,parentUid)<0)
                return "MODE0_UID_PAIR_NOT_LOCAL_CHILD_OF_CURRENT";
            if(currentPeriodFirstIntField.getInt(proof.periodId)
                    !=currentPeriodFirstIntField.getInt(playerId)
                    || currentPeriodSecondIntField.getInt(proof.periodId)
                    !=currentPeriodSecondIntField.getInt(playerId))
                return "MODE0_UID_PAIR_PERIOD_INDEX_DIFFERENT";
            Object cursor=parentUid;
            boolean found=false;
            java.util.IdentityHashMap<Object,Boolean> seen=
                new java.util.IdentityHashMap<>();
            for(int depth=0;depth<4;depth++) {
                if(cursor==null || seen.put(cursor,Boolean.TRUE)!=null)
                    return "MODE0_UID_PAIR_NESTED_CYCLE";
                if(!"android.util.Pair".equals(cursor.getClass().getName()))
                    return depth==0?"MODE0_UID_PAIR_PARENT_NOT_PLATFORM_PAIR"
                        :"MODE0_UID_PAIR_SECOND_CHAIN_NOT_FACTORY_UID";
                java.lang.reflect.Field first=cursor.getClass().getField("first");
                java.lang.reflect.Field second=cursor.getClass().getField("second");
                Object firstValue=first.get(cursor),childValue=second.get(cursor);
                if(firstValue==null || childValue==null
                        || firstValue==factoryUid || firstValue==childValue)
                    return "MODE0_UID_PAIR_AMBIGUOUS_NESTED_PAIR";
                if(childValue==factoryUid) {found=true;break;}
                cursor=childValue;
            }
            if(!found)return "MODE0_UID_PAIR_SECOND_CHAIN_NOT_FACTORY_UID";
            // Revalidate after all foreign reflection/Timeline/Child callbacks.
            if(originalPlayerEngineField.get(player)!=engine
                    || originalPlayerEngineLink!=owner
                    || exactOriginalSetterLineage!=setter
                    || currentEnginePlaybackInfoField.get(engine)!=info
                    || currentPlaybackIdField.get(info)!=playerId
                    || currentPeriodUidField.get(proof.periodId)!=factoryUid
                    || currentPeriodUidField.get(playerId)!=parentUid
                    || selectedPlaybackTimelineField.get(info)!=timeline
                    || timelinePeriodIndex(timeline,factoryUid)>=0
                    || timelinePeriodIndex(timeline,parentUid)<0
                    || currentPeriodFirstIntField.getInt(proof.periodId)
                        !=currentPeriodFirstIntField.getInt(playerId)
                    || currentPeriodSecondIntField.getInt(proof.periodId)
                        !=currentPeriodSecondIntField.getInt(playerId)
                    || setter.generation!=earlySourceGeneration
                    || setter.source.get()!=originalSource
                    || owner.source.get()!=originalSource
                    || !"UID_FACTORY_ABSENT_PLAYER_PRESENT_INTS_SAME_SAME_CHILD_REF".equals(
                        classifyMode0CurrentUidChildAtFirstOpen(
                            originalPeriod,originalSource,dataSource)))
                return "MODE0_UID_PAIR_CURRENT_CHANGED_DURING_OBSERVE";
            return "MODE0_UID_PAIR_CURRENT_SECOND_EXACT_FACTORY_CHILD_READONLY";
        } catch(Throwable ignored) {
            return "MODE0_UID_PAIR_REFLECTION_UNAVAILABLE";
        }
    }

    synchronized String classifyMode0PublisherCurrentItemAtOriginalPrepare(
            Object originalPeriod,Object originalSource) {
        return classifyMode0PublisherCurrentItemAtOriginalPrepare(
            originalPeriod,originalSource,null);
    }

    synchronized String classifyMode0PublisherCurrentItemAtOriginalPrepare(
            Object originalPeriod,Object originalSource,Object dataSource) {
        String period=classifyMode0FactoryPeriodIdAtSetterPlaybackBeforePrepare(
            originalPeriod,originalSource);
        // Strictly gated first-open only: the original factory Child UID
        // is the exact platform Pair.second child of the player-selected
        // parent UID. Same MediaItem without this parent/child relation
        // never upgrades a prefetch or duplicate to current.
        boolean exactParentPair=dataSource!=null
            && "MODE0_FACTORY_PLAYER_CURRENT_UID_DIFFERENT".equals(period)
            && "MODE0_UID_PAIR_CURRENT_SECOND_EXACT_FACTORY_CHILD_READONLY".equals(
                classifyMode0ParentPairCurrentChildAtFirstOpen(
                    originalPeriod,originalSource,dataSource));
        if(!"MODE0_FACTORY_PLAYER_CURRENT_ID_SAME_REF_STRUCTURAL_ONLY".equals(period)
                && !"MODE0_FACTORY_PLAYER_CURRENT_ID_SAME_KEY_STRUCTURAL_ONLY"
                    .equals(period)
                && !"MODE0_FACTORY_PLAYER_CURRENT_ID_SAME_TIMELINE_PERIOD_INDEX_STRUCTURAL_ONLY"
                    .equals(period)
                && !exactParentPair)
            return "MODE0_EARLY_ITEM_NO_CURRENT_FACTORY_PLAYER_PERIOD";
        if(selectedPlaybackTimelineField==null || selectedPeriodByUid==null
                || selectedWindowByIndex==null || selectedPeriodWindowIndexField==null
                || selectedWindowMediaItemField==null
                || selectedSourceMediaItemField==null
                || selectedPeriodConstructor==null || selectedWindowConstructor==null)
            return "MODE0_EARLY_ITEM_SIGNED_TIMELINE_FIELDS_UNAVAILABLE";
        // The signed Sl6 source of the concrete o96 Period may be a
        // wrapper/child MediaSource rather than the parent iLb declaring
        // the Of6 field used by NAV44's late read. Do NOT discard the
        // actual pre-prepare period merely for not being that iLb class:
        // the original Child birth ledger separately attests its Of6.
        final boolean sourceHasDirectPublisherItem=
            selectedSourceMediaItemField.getDeclaringClass()
                .isInstance(originalSource);
        OriginalPlayerEngineLink owner=originalPlayerEngineLink;
        if(owner==null || owner.engine.get()==null)
            return "MODE0_EARLY_ITEM_OWNER_ENGINE_MISSING";
        Object engine=owner.engine.get(),player=owner.player.get();
        if(player==null || originalPlayerEngineField==null)
            return "MODE0_EARLY_ITEM_PLAYER_WEAK_LOST";
        try {
            Object info=currentEnginePlaybackInfoField.get(engine);
            Object playerId=info==null?null:currentPlaybackIdField.get(info);
            if(info==null || playerId==null)
                return "MODE0_EARLY_ITEM_PLAYER_PERIOD_UNAVAILABLE";
            Object uid=currentPeriodUidField.get(playerId);
            Object timeline=selectedPlaybackTimelineField.get(info);
            if(uid==null || timeline==null)
                return "MODE0_EARLY_ITEM_PLAYER_TIMELINE_UNAVAILABLE";
            // Capture source MediaItem BEFORE calling original Timeline
            // methods. Their callbacks may mutate the owner/source; reading
            // it only afterwards could disguise a mid-query replacement.
            Object sourceItemBefore=sourceHasDirectPublisherItem
                ?selectedSourceMediaItemField.get(originalSource):null;
            Object periodScratch=selectedPeriodConstructor.newInstance();
            Object timelinePeriod=selectedPeriodByUid.invoke(
                timeline,uid,periodScratch);
            if(timelinePeriod!=periodScratch)
                return "MODE0_EARLY_ITEM_PERIOD_LOOKUP_NOT_EXACT";
            int windowIndex=selectedPeriodWindowIndexField.getInt(timelinePeriod);
            if(windowIndex<0)
                return "MODE0_EARLY_ITEM_WINDOW_INDEX_INVALID";
            Object windowScratch=selectedWindowConstructor.newInstance();
            Object window=selectedWindowByIndex.invoke(
                timeline,windowIndex,windowScratch,0L);
            if(window!=windowScratch)
                return "MODE0_EARLY_ITEM_WINDOW_LOOKUP_NOT_EXACT";
            Object currentItem=selectedWindowMediaItemField.get(window);
            Object sourceItem=sourceHasDirectPublisherItem
                ?selectedSourceMediaItemField.get(originalSource):null;
            if(currentItem==null)
                return "MODE0_EARLY_ITEM_CURRENT_ITEM_MISSING";
            // The original Timeline lookups can run code. A transition,
            // source mutation, engine rebind or reused PeriodID in those
            // callbacks must discard the observation before any equality.
            if(originalPlayerEngineField.get(player)!=engine
                    || originalPlayerEngineLink!=owner
                    || currentEnginePlaybackInfoField.get(engine)!=info
                    || currentPlaybackIdField.get(info)!=playerId
                    || currentPeriodUidField.get(playerId)!=uid
                    || selectedPlaybackTimelineField.get(info)!=timeline
                    || sourceHasDirectPublisherItem
                        && (sourceItem!=sourceItemBefore
                            || selectedSourceMediaItemField.get(originalSource)
                                !=sourceItemBefore)
                    || !holderFreeOriginalPeriodSourceStillExact(
                        originalPeriod,originalSource)
                    || !period.equals(
                        classifyMode0FactoryPeriodIdAtSetterPlaybackBeforePrepare(
                            originalPeriod,originalSource)))
                return "MODE0_EARLY_ITEM_CHANGED_DURING_LOOKUP";
            // The original iLb parent may contain a DIFFERENT Of6 from
            // the derived mode0 Child. Positive child evidence must come
            // from Stage B's previously authenticated original birth ledger,
            // not equality with iLb's parent item or a logical ID string.
            String childVerdict=null;
            Mode0ExactCurrentItemObserver observer=mode0ExactCurrentItemObserver;
            if(observer!=null) {
                try {childVerdict=observer.originalSelectedSourceItem(
                    originalSource,currentItem,dataSource);}
                catch(Throwable ignored) {
                    return "MODE0_EARLY_ITEM_OBSERVER_REJECTED";
                }
                if(originalPlayerEngineField.get(player)!=engine
                        || originalPlayerEngineLink!=owner
                        || currentEnginePlaybackInfoField.get(engine)!=info
                        || currentPlaybackIdField.get(info)!=playerId
                        || selectedPlaybackTimelineField.get(info)!=timeline
                        || currentPeriodUidField.get(playerId)!=uid
                        || sourceHasDirectPublisherItem
                            && selectedSourceMediaItemField.get(originalSource)
                                !=sourceItemBefore
                        || !holderFreeOriginalPeriodSourceStillExact(
                            originalPeriod,originalSource)
                        || !period.equals(
                            classifyMode0FactoryPeriodIdAtSetterPlaybackBeforePrepare(
                                originalPeriod,originalSource)))
                    return "MODE0_EARLY_ITEM_CHANGED_DURING_OBSERVER";
            }
            // Recheck the narrow parent-Pair relation *after* original
            // Timeline/Child callbacks. An expired or changed source/UID
            // must never be allowed to arm alternate bytes.
            if(exactParentPair && !"MODE0_UID_PAIR_CURRENT_SECOND_EXACT_FACTORY_CHILD_READONLY".equals(
                    classifyMode0ParentPairCurrentChildAtFirstOpen(
                        originalPeriod,originalSource,dataSource)))
                return "MODE0_EARLY_ITEM_PARENT_PAIR_CHANGED_DURING_LOOKUP";
            // Only a whitelisted Stage B result is allowed to strengthen
            // the original selected-child claim. All others remain structural
            // or unavailable; NO alternative audio can be admitted here.
            if("MODE0_CURRENT_ITEM_EXACT_CHILD_FACTORY_SELECTED_OF6_NO_ISSUER_EDITION"
                    .equals(childVerdict))
                return "MODE0_EARLY_ITEM_EXACT_CHILD_REF_NO_ISSUER_EDITION";
            if(sourceHasDirectPublisherItem) {
                if(currentItem==sourceItem)
                    return "MODE0_EARLY_ITEM_SAME_ORIGINAL_REFERENCE_STRUCTURAL_ONLY";
                return "MODE0_EARLY_ITEM_DIFFERENT_ORIGINAL_REFERENCE";
            }
            return "MODE0_EARLY_ITEM_CHILD_NOT_PROVEN_FOR_WRAPPED_SOURCE";
        } catch(Throwable ignored) {
            return "MODE0_EARLY_ITEM_SIGNED_TIMELINE_LOOKUP_UNAVAILABLE";
        }
    }

    private boolean holderFreeOriginalPeriodSourceStillExact(
            Object originalPeriod,Object source) {
        if(originalPeriod==null || source==null || exactPeriodClass==null
                || !exactPeriodClass.isInstance(originalPeriod)
                || periodSourceField==null)return false;
        try {return periodSourceField.get(originalPeriod)==source;}
        catch(Throwable ignored) {return false;}
    }

    synchronized void setExactActivePeriodFields(Field holderWrapper,Field wrapperPeriod,
            Field periodSource,Class<?> wrapperClass,Class<?> periodClass,
            Class<?> sourceClass) {
        if(holderWrapper==null || wrapperPeriod==null || periodSource==null
                || wrapperClass==null || periodClass==null || sourceClass==null
                || holderWrapper.getType()!=Object.class
                || wrapperPeriod.getDeclaringClass()!=wrapperClass
                || !wrapperPeriod.getType().isAssignableFrom(periodClass)
                || periodSource.getDeclaringClass()!=periodClass
                || periodSource.getType()!=sourceClass)
            throw new IllegalArgumentException("Publisher-exact period source fields required");
        holderWrapper.setAccessible(true);
        wrapperPeriod.setAccessible(true);
        periodSource.setAccessible(true);
        holderWrapperField=holderWrapper;
        wrapperPeriodField=wrapperPeriod;
        periodSourceField=periodSource;
        exactWrapperClass=wrapperClass;
        exactPeriodClass=periodClass;
    }

    synchronized void setExactPeriodIdClass(Class<?> periodIdClass) {
        if(periodIdClass==null)
            throw new IllegalArgumentException("Publisher-exact PeriodID class required");
        exactPeriodIdClass=periodIdClass;
    }

    private long currentOriginalSetterGenerationAtBirth() {
        OriginalSetterLineage current=exactOriginalSetterLineage;
        if(current==null || current.source==null || current.source.get()==null
                || earlySourceInFlight!=null
                || current.generation!=earlySourceGeneration)return -1L;
        return current.generation;
    }

    private long exactOriginalSetterGenerationForPeriod(Object period) {
        if(period==null || exactPeriodClass==null || period.getClass()!=exactPeriodClass
                || periodSourceField==null || earlySourceInFlight!=null)return -1L;
        try {
            Object source=periodSourceField.get(period);
            if(source==null)return -1L;
            OriginalSetterLineage current=exactOriginalSetterLineage;
            if(current==null || current.source==null || current.source.get()!=source
                    || current.generation!=earlySourceGeneration
                    || exactEarlySetterSourceAtGeneration(source,current.generation)==null)
                return -1L;
            return current.generation;
        } catch(Throwable ignored) {
            return -1L;
        }
    }

    synchronized String onNativePeriodConstructorReturn(Object period,Object periodId) {
        if(period==null || periodId==null)
            return "MODE0_PERIOD_CONSTRUCTOR_BIRTH_NULL_INPUT";
        if(exactPeriodClass==null || period.getClass()!=exactPeriodClass)
            return "MODE0_PERIOD_CONSTRUCTOR_BIRTH_PERIOD_CLASS_MISMATCH";
        if(exactPeriodIdClass==null || periodId.getClass()!=exactPeriodIdClass)
            return "MODE0_PERIOD_CONSTRUCTOR_BIRTH_PERIOD_ID_CLASS_MISMATCH";
        long generation=currentOriginalSetterGenerationAtBirth();
        for(int i=originalPeriodBirths.size()-1;i>=0;i--) {
            NativeOriginalPeriodBirth prior=originalPeriodBirths.get(i);
            Object priorPeriod=prior.period.get();
            Object priorId=prior.periodId.get();
            if(priorPeriod==null || priorId==null) {
                originalPeriodBirths.remove(i);
                continue;
            }
            if(priorPeriod==period) {
                if(priorId!=periodId || prior.setterGenerationAtBirth!=generation) {
                    prior.conflicted=true;
                    return "MODE0_PERIOD_CONSTRUCTOR_BIRTH_CONFLICT";
                }
                return prior.conflicted
                    ?"MODE0_PERIOD_CONSTRUCTOR_BIRTH_CONFLICT"
                    :generation<0
                        ?"MODE0_PERIOD_CONSTRUCTOR_BIRTH_NO_CURRENT_SETTER"
                        :"MODE0_PERIOD_CONSTRUCTOR_BIRTH_EXACT";
            }
        }
        if(originalPeriodBirths.size()>=MAX_HANDLES)originalPeriodBirths.remove(0);
        originalPeriodBirths.add(new NativeOriginalPeriodBirth(period,periodId,generation));
        return generation<0
            ?"MODE0_PERIOD_CONSTRUCTOR_BIRTH_NO_CURRENT_SETTER"
            :"MODE0_PERIOD_CONSTRUCTOR_BIRTH_EXACT";
    }

    private NativeOriginalPeriodBirth uniqueOriginalPeriodBirth(Object period) {
        NativeOriginalPeriodBirth found=null;
        for(int i=originalPeriodBirths.size()-1;i>=0;i--) {
            NativeOriginalPeriodBirth candidate=originalPeriodBirths.get(i);
            Object candidatePeriod=candidate.period.get();
            Object candidateId=candidate.periodId.get();
            if(candidatePeriod==null || candidateId==null) {
                originalPeriodBirths.remove(i);
                continue;
            }
            if(candidatePeriod==period) {
                if(found!=null)return null;
                found=candidate;
            }
        }
        return found;
    }

    private PeriodIdEvidence exactPeriodIdEvidence(Object period,Object source) {
        if(period==null || source==null || exactPeriodIdClass==null)return null;
        NativePeriodAdapterLink adapter=null;
        for(NativePeriodAdapterLink candidate:periodAdapters) {
            if(candidate.exactLo96.get()!=period)continue;
            if(adapter!=null)return null;
            adapter=candidate;
        }
        NativeOriginalPeriodBirth birth=uniqueOriginalPeriodBirth(period);
        if(adapter!=null) {
            if(adapter.periodIdConflicted || adapter.sourceAtCreation.get()!=source)
                return null;
            Object id=adapter.periodId.get();
            if(id!=null && adapter.returnedPeriod.get()!=null) {
                if(id.getClass()!=exactPeriodIdClass)return null;
                if(birth!=null && (birth.conflicted || birth.periodId.get()!=id
                        || birth.setterGenerationAtBirth
                            !=adapter.originalSetterGenerationAtFactory))return null;
                return new PeriodIdEvidence(id,
                    adapter.originalSetterGenerationAtFactory,true);
            }
            // A weakly lost adapter ID may still be observed from the exact
            // o96 constructor birth; never use that fallback across a source
            // or setter-generation mismatch.
        }
        if(birth==null || birth.conflicted)return null;
        Object id=birth.periodId.get();
        long currentGeneration=exactOriginalSetterGenerationForPeriod(period);
        if(id==null || id.getClass()!=exactPeriodIdClass || currentGeneration<0
                || birth.setterGenerationAtBirth!=currentGeneration)return null;
        return new PeriodIdEvidence(id,birth.setterGenerationAtBirth,false);
    }

    private static boolean isExactPeriodIdEvidenceStatus(String status) {
        return "MODE0_FACTORY_PERIOD_ID_EXACT_FACTORY_ONLY_NOT_SELECTED".equals(status)
            || "MODE0_PERIOD_ID_EXACT_CONSTRUCTOR_BIRTH_SOURCE_BOUND_NOT_SELECTED"
                .equals(status);
    }

    synchronized void setExactActivePeriodStreamFields(Field wrapperAdapters,
            Field adapterChildStream,Class<?> wrapperClass,Class<?> adapterClass,
            Class<?> streamClass) {
        if(wrapperAdapters==null || adapterChildStream==null || wrapperClass==null
                || adapterClass==null || streamClass==null
                || wrapperClass!=exactWrapperClass
                || wrapperAdapters.getDeclaringClass()!=wrapperClass
                || !wrapperAdapters.getType().isArray()
                || wrapperAdapters.getType().getComponentType()!=adapterClass
                || adapterChildStream.getDeclaringClass()!=adapterClass
                || adapterChildStream.getType()!=streamClass
                || !streamClass.isAssignableFrom(adapterClass))
            throw new IllegalArgumentException("Publisher-exact stream adapter fields required");
        wrapperAdapters.setAccessible(true);
        adapterChildStream.setAccessible(true);
        wrapperAdaptersField=wrapperAdapters;
        adapterChildStreamField=adapterChildStream;
        exactAdapterClass=adapterClass;
        sampleStreamClass=streamClass;
    }

    synchronized void setPublisherMediaPeriodInterface(Class<?> periodInterface) {
        if(periodInterface==null || !periodInterface.isInterface())
            throw new IllegalArgumentException("Publisher MediaPeriod interface required");
        publisherMediaPeriodInterface=periodInterface;
    }

    private void rememberOtherHolderObject(ArrayList<HolderSelectionLink> history,
            Object holder,Object object) {
        if(holder==null || object==null)return;
        for(int i=history.size()-1;i>=0;i--) {
            Object previous=history.get(i).holder.get();
            if(previous==null || previous==holder)history.remove(i);
        }
        if(history.size()>=MAX_HANDLES)history.remove(0);
        history.add(new HolderSelectionLink(holder,object));
    }

    // Strict original holder + Java reference equality ONLY. Multiple audio
    // reads can sample the same link, so these are bounded evidence bins,
    // not counts of selected songs, generations or independently unique links.
    private int otherReferenceRelation(ArrayList<HolderSelectionLink> history,
            Object holder,Object observed) {
        for(int i=history.size()-1;i>=0;i--) {
            HolderSelectionLink previous=history.get(i);
            Object oldHolder=previous.holder.get();
            if(oldHolder==null) {history.remove(i);continue;}
            if(oldHolder!=holder)continue;
            Object oldObject=previous.wrapper.get();
            if(oldObject==null)return 2; // weak lost
            return oldObject==observed?1:-1;
        }
        return 0; // no same-holder history, NEVER a negative identity proof
    }

    private void observeHolderWrapperPhase(Object holder,int phase) {
        // phase 0=exact signed select ENTER, 1=select EXIT,
        // 2=already verified current queue holder at stream ATTACH.
        // Never inspect nested fields unless the private field descriptor
        // was validated against the exact issuer-signed DEX.
        if(holder==null || holderWrapperField==null || exactWrapperClass==null)return;
        int state;
        Object nested=null;
        try {
            nested=holderWrapperField.get(holder);
            state=nested==null?0:exactWrapperClass.isInstance(nested)?1:2;
        } catch(Throwable ignored) { state=3; }
        if(phase==0) {
            if(state==0)selectEnterNull=inc(selectEnterNull);
            else if(state==1)selectEnterExact=inc(selectEnterExact);
            else if(state==2)selectEnterOther=inc(selectEnterOther);
            else selectEnterFail=inc(selectEnterFail);
        } else if(phase==1) {
            if(state==0)selectExitNull=inc(selectExitNull);
            else if(state==1)selectExitExact=inc(selectExitExact);
            else if(state==2)selectExitOther=inc(selectExitOther);
            else selectExitFail=inc(selectExitFail);
        } else if(phase==2) {
            if(state==0)attachPeriodNull=inc(attachPeriodNull);
            else if(state==1)attachPeriodExact=inc(attachPeriodExact);
            else if(state==2)attachPeriodOther=inc(attachPeriodOther);
            else attachPeriodFail=inc(attachPeriodFail);
        }
        if(state==2 && nested!=null && holderSelectHook>0) {
            if(publisherMediaPeriodInterface!=null
                    && publisherMediaPeriodInterface.isInstance(nested)) {
                if(phase==0)otherSelectEnterPeriod=inc(otherSelectEnterPeriod);
                else if(phase==1)otherSelectExitPeriod=inc(otherSelectExitPeriod);
                else if(phase==2)otherAttachPeriod=inc(otherAttachPeriod);
            }
            if(phase==1)rememberOtherHolderObject(otherSelectedLinks,holder,nested);
            else if(phase==2)rememberOtherHolderObject(otherAttachedLinks,holder,nested);
        }
        // A weak earlier exact wrapper is only evidence it WAS present
        // on the same holder at a previous select boundary, not that it
        // is the current media period when the audio renderer reads.
        if((phase==0 || phase==1) && state==1
                && holderSelectHook>0 && nested!=null) {
            for(int i=holderSelectionLinks.size()-1;i>=0;i--) {
                HolderSelectionLink prior=holderSelectionLinks.get(i);
                Object old=prior.holder.get();
                if(old==null || old==holder)holderSelectionLinks.remove(i);
            }
            if(holderSelectionLinks.size()>=MAX_HANDLES)holderSelectionLinks.remove(0);
            holderSelectionLinks.add(new HolderSelectionLink(holder,nested));
        }
    }

    synchronized void onExactHolderSelectPhase(Object holder,boolean after) {
        if(holderSelectHook<=0 || poisoned)return;
        observeHolderWrapperPhase(holder,after?1:0);
    }

    private void observePriorSelectWhenLiveRead(Object holder,Object nested) {
        if(holderSelectHook<=0 || poisoned || holder==null)return;
        for(int i=holderSelectionLinks.size()-1;i>=0;i--) {
            HolderSelectionLink old=holderSelectionLinks.get(i);
            Object priorHolder=old.holder.get(),priorWrapper=old.wrapper.get();
            if(priorHolder==null) {holderSelectionLinks.remove(i);continue;}
            if(priorHolder!=holder)continue;
            if(priorWrapper==null)priorSelectedWeakLost=inc(priorSelectedWeakLost);
            else if(priorWrapper==nested)priorSelectedExactPresent=inc(priorSelectedExactPresent);
            else if(nested==null)priorSelectedExactCleared=inc(priorSelectedExactCleared);
            // Different non-null wrapper is a new generation: no promotion.
            break;
        }
    }

    // At read the holder may contain Lup1, while its signed wh6 field still
    // contains the exact object observed at select/attach. Compare that inner
    // object by Java reference and classify its concrete Lo96 class.
    private boolean observeOtherPublisherPeriodAtRead(Object holder,Object observed) {
        if(observed==null)return false;
        boolean publisherPeriod=publisherMediaPeriodInterface!=null
            && publisherMediaPeriodInterface.isInstance(observed);
        if(publisherPeriod)otherReadPeriod=inc(otherReadPeriod);
        else otherReadNotPeriod=inc(otherReadNotPeriod);
        if(exactPeriodClass!=null && observed.getClass()==exactPeriodClass)
            otherReadLo96=inc(otherReadLo96);
        int selectRelation=otherReferenceRelation(otherSelectedLinks,holder,observed);
        if(selectRelation==1)otherSelectReadSame=inc(otherSelectReadSame);
        else if(selectRelation==-1)otherSelectReadDifferent=inc(otherSelectReadDifferent);
        else if(selectRelation==2)otherSelectReadWeakLost=inc(otherSelectReadWeakLost);
        else otherSelectReadNoHistory=inc(otherSelectReadNoHistory);
        int attachRelation=otherReferenceRelation(otherAttachedLinks,holder,observed);
        if(attachRelation==1)otherAttachReadSame=inc(otherAttachReadSame);
        else if(attachRelation==-1)otherAttachReadDifferent=inc(otherAttachReadDifferent);
        else if(attachRelation==2)otherAttachReadWeakLost=inc(otherAttachReadWeakLost);
        else otherAttachReadNoHistory=inc(otherAttachReadNoHistory);
        return publisherPeriod && selectRelation==1 && attachRelation==1;
    }

    // NAV47: compare the exact renderer stream reference with the adapter array
    // retained by this exact live holder's Lup1 wrapper. Read only object
    // references; no sample bytes, metadata, IDs or decoder buffers are touched.
    private boolean observeRendererStreamAdapter(Object currentHolder,Object rendererStream) {
        if(periodStreamAdapterHook<=0)return false;
        if(currentHolder==null || rendererStream==null || holderWrapperField==null
                || wrapperAdaptersField==null || adapterChildStreamField==null
                || exactWrapperClass==null || exactAdapterClass==null
                || sampleStreamClass==null) {
            periodAdapterRendererStreamUnavailable=inc(periodAdapterRendererStreamUnavailable);
            return false;
        }
        try {
            Object wrapper=holderWrapperField.get(currentHolder);
            if(wrapper==null || !exactWrapperClass.isInstance(wrapper)) {
                periodAdapterRendererStreamUnavailable=inc(periodAdapterRendererStreamUnavailable);
                return false;
            }
            Object raw=wrapperAdaptersField.get(wrapper);
            if(raw==null || !raw.getClass().isArray()
                    || raw.getClass().getComponentType()!=exactAdapterClass) {
                periodAdapterRendererStreamUnavailable=inc(periodAdapterRendererStreamUnavailable);
                return false;
            }
            int n=Array.getLength(raw);
            if(n>32) {
                periodAdapterRendererStreamUnavailable=inc(periodAdapterRendererStreamUnavailable);
                return false;
            }
            int hits=0;
            for(int i=0;i<n;i++)if(Array.get(raw,i)==rendererStream)hits++;
            if(hits==0) {
                periodAdapterRendererStreamDifferent=inc(periodAdapterRendererStreamDifferent);
                return false;
            }
            if(hits!=1) {
                periodAdapterRendererStreamUnavailable=inc(periodAdapterRendererStreamUnavailable);
                return false;
            }
            periodAdapterRendererStreamMatch=inc(periodAdapterRendererStreamMatch);
            Object child=adapterChildStreamField.get(rendererStream);
            if(child==null || !sampleStreamClass.isInstance(child)) {
                periodAdapterChildStreamMissing=inc(periodAdapterChildStreamMissing);
                return false;
            }
            periodAdapterChildStreamPresent=inc(periodAdapterChildStreamPresent);
            return true;
        } catch(Throwable ignored) {
            periodAdapterRendererStreamUnavailable=inc(periodAdapterRendererStreamUnavailable);
            return false;
        }
    }

    /**
     * Direct Lo96 owner-phone route. Unlike the pre-existing Lup1 adapter
     * probe, the original signed Lo96.case forwards its incoming LR29[] to
     * its original child select without allocating an adapter stream array.
     * Compare ONLY the signed holder's LR29[] with the already attached
     * renderer stream in the SAME selected-target, PeriodID and SLOT_B read.
     * No inference about actual decoder input bytes or audible sound.
     */
    private boolean observeDirectLo96CurrentStream(Object engine,Object holder,
            Object rendererStream,Object source,boolean selectedPeriodSame,
            Boolean endOfStream) {
        if(holder==null || rendererStream==null || source==null
                || holderWrapperField==null || periodSourceField==null
                || exactPeriodClass==null || publisherMediaPeriodInterface==null
                || engineHolderStreamArrayField==null || sampleStreamClass==null)
            return false;
        try {
            Object period=holderWrapperField.get(holder);
            if(period==null || period.getClass()!=exactPeriodClass)return false;
            if(!selectedPeriodSame || !publisherMediaPeriodInterface.isInstance(period)
                    || otherReferenceRelation(otherSelectedLinks,holder,period)!=1
                    || otherReferenceRelation(otherAttachedLinks,holder,period)!=1
                    || periodSourceField.get(period)!=source) {
                directLo96CurrentStreamNotSelected=inc(directLo96CurrentStreamNotSelected);
                return false;
            }
            ExactCurrentTargetSourceBatchEvidence proof=exactCurrentTargetSourceBatchEvidence;
            if(proof==null || !proof.exact(source)) {
                directLo96CurrentStreamNotTarget=inc(directLo96CurrentStreamNotTarget);
                return false;
            }
            if(!sampleStreamClass.isInstance(rendererStream)
                    || !engineHolderStreamArrayField.getDeclaringClass().isInstance(holder)) {
                directLo96CurrentStreamUnavailable=inc(directLo96CurrentStreamUnavailable);
                return false;
            }
            Object array=engineHolderStreamArrayField.get(holder);
            if(array==null || !array.getClass().isArray()
                    || Array.getLength(array)>32 || Array.getLength(array)==0) {
                directLo96CurrentStreamUnavailable=inc(directLo96CurrentStreamUnavailable);
                return false;
            }
            int matches=0;
            for(int i=0;i<Array.getLength(array);i++)
                if(Array.get(array,i)==rendererStream)matches++;
            if(matches>1) {
                directLo96CurrentStreamUnavailable=inc(directLo96CurrentStreamUnavailable);
                return false; // duplicated stream reference cannot identify one slot
            }
            if(matches==0) {
                directLo96CurrentStreamDifferent=inc(directLo96CurrentStreamDifferent);
                return false;
            }
            // Revalidate after the target-proof callback. A concurrent Next,
            // stream reattach or period switch must never count as current.
            if(holderWrapperField.get(holder)!=period
                    || periodSourceField.get(period)!=source
                    || liveQueueSlotMatches(engine,holder)!=1
                    || !originalPeriodIdStillCurrent(engine,holder)
                    || !holderStillHasOriginalSource(holder,source)
                    || otherReferenceRelation(otherSelectedLinks,holder,period)!=1
                    || otherReferenceRelation(otherAttachedLinks,holder,period)!=1) {
                directLo96CurrentStreamUnavailable=inc(directLo96CurrentStreamUnavailable);
                return false;
            }
            Object recheck=engineHolderStreamArrayField.get(holder);
            if(recheck!=array || Array.getLength(recheck)>32) {
                directLo96CurrentStreamUnavailable=inc(directLo96CurrentStreamUnavailable);
                return false;
            }
            int after=0;
            for(int i=0;i<Array.getLength(recheck);i++)
                if(Array.get(recheck,i)==rendererStream)after++;
            if(after!=1) {
                directLo96CurrentStreamUnavailable=inc(directLo96CurrentStreamUnavailable);
                return false;
            }
            if(Boolean.FALSE.equals(endOfStream)) {
                directLo96CurrentStreamNonEos=inc(directLo96CurrentStreamNonEos);
                return true; // Strict same-callback NON-EOS reference proof only.
            }
            if(endOfStream==null)
                directLo96CurrentStreamEosUnknown=inc(directLo96CurrentStreamEosUnknown);
        } catch(Throwable ignored) {
            directLo96CurrentStreamUnavailable=inc(directLo96CurrentStreamUnavailable);
        }
        return false; // EOS/unknown/changed period never promotes child evidence.
    }

    private void observeAlternateSourceReadEvidence(Object wrapper,Object source,
            Object currentEngine,Object currentHolder,boolean currentPeriodMatched,
            Boolean endOfStream) {
        if(alternateSourceReadEvidence==null)return;
        int status;
        try {status=alternateSourceReadEvidence.status(wrapper,source);}
        catch(Throwable ignored) {status=-3;}
        // Recheck the exact holder, source and current PeriodID after the
        // Stage B lookup. A Next/queue transition during this callback cannot
        // be promoted to a current-renderer source match.
        boolean stable=liveQueueSlotMatches(currentEngine,currentHolder)==1
            && holderStillHasOriginalSource(currentHolder,source);
        if(stable && currentPeriodMatched)
            stable=originalPeriodIdStillCurrent(currentEngine,currentHolder);
        if(!stable) {
            liveRendererAlternateSourceSlotOrPeriodChanged=
                inc(liveRendererAlternateSourceSlotOrPeriodChanged);
            return;
        }
        if(status==1) {
            liveRendererAlternateSourceReadSame=
                inc(liveRendererAlternateSourceReadSame);
            if(currentPeriodMatched) {
                liveRendererAlternateSourceReadSameCurrentPeriod=
                    inc(liveRendererAlternateSourceReadSameCurrentPeriod);
                if(Boolean.FALSE.equals(endOfStream))
                    liveRendererAlternateSourceReadSameCurrentPeriodNonEos=
                        inc(liveRendererAlternateSourceReadSameCurrentPeriodNonEos);
                else if(endOfStream==null)
                    liveRendererAlternateSourceReadSameCurrentPeriodEosUnknown=
                        inc(liveRendererAlternateSourceReadSameCurrentPeriodEosUnknown);
            } else liveRendererAlternateSourceReadSameNoPeriodId=
                inc(liveRendererAlternateSourceReadSameNoPeriodId);
        } else if(status==2) {
            if(currentPeriodMatched)
                liveRendererAlternateSourceArmedNoReadCurrentPeriod=
                    inc(liveRendererAlternateSourceArmedNoReadCurrentPeriod);
            else liveRendererAlternateSourceArmedNoReadNoPeriodId=
                inc(liveRendererAlternateSourceArmedNoReadNoPeriodId);
        } else if(status==-1) {
            if(currentPeriodMatched)
                liveRendererAlternateSourceDifferentCurrentPeriod=
                    inc(liveRendererAlternateSourceDifferentCurrentPeriod);
            else liveRendererAlternateSourceDifferentNoPeriodId=
                inc(liveRendererAlternateSourceDifferentNoPeriodId);
        } else if(status==-2) {
            if(currentPeriodMatched)
                liveRendererAlternateSourceDataSourceUnresolvedCurrentPeriod=
                    inc(liveRendererAlternateSourceDataSourceUnresolvedCurrentPeriod);
            else liveRendererAlternateSourceDataSourceUnresolvedNoPeriodId=
                inc(liveRendererAlternateSourceDataSourceUnresolvedNoPeriodId);
        } else if(status==0) {
            if(currentPeriodMatched)
                liveRendererAlternateSourceNoRouteCurrentPeriod=
                    inc(liveRendererAlternateSourceNoRouteCurrentPeriod);
            else liveRendererAlternateSourceNoRouteNoPeriodId=
                inc(liveRendererAlternateSourceNoRouteNoPeriodId);
        } else liveRendererAlternateSourceEvidenceError=
            inc(liveRendererAlternateSourceEvidenceError);
    }


    /**
     * BETA99: compare the DataSource actually returning ALT bytes against the
     * DataSource of the exactly selected source at this read callback. At most
     * 15 geometric probes (1,2,4,...,16384 positive reads) on the hot path.
     * Same identity here never proves a SampleStream/PCM/audio handoff.
     */
    void onB99PositiveAlternateRead(Object justReadDataSource) {
        int n=b99ReadsSeen.incrementAndGet();
        boolean regular=n>0&&n<=16384&&(n&(n-1))==0;
        boolean ownerTargeted=false;
        synchronized(this) {
            OwnerReprepareTicket ticket=pendingOwnerReprepareTicket;
            if(ticket!=null&&ticket.dispatched
                    &&!ticket.alternateReadOnNewSelectedPeriod
                    &&ticket.targetedReadProbes<32) {
                ticket.targetedReadProbes++;
                ownerTargeted=true;
            }
            OwnerFreshAudioTicket fresh=ownerFreshAudioTicket;
            if(fresh!=null&&!fresh.selectedAlternateRead
                    &&fresh.alternateProbeCount<32) {
                fresh.alternateProbeCount++;
                ownerTargeted=true;
            }
        }
        if(!regular&&!ownerTargeted)return;
        synchronized(this) {
            b99ProbeSamples=inc(b99ProbeSamples);
            if(poisoned || justReadDataSource==null || liveQueueSlotHook<=0
                    || holderWrapperField==null || periodSourceField==null
                    || exactPeriodClass==null || b99ExactSourceInstance==null) {
                b99ProbeUnavailable=inc(b99ProbeUnavailable);
                return;
            }
            Object engine=null,holder=null;
            for(LiveQueueLink live:liveQueueLinks) {
                Object e=live.engine.get(),h=live.holder.get();
                if(liveQueueSlotMatches(e,h)!=1)continue;
                if(engine!=null && (engine!=e || holder!=h)) {
                    b99AmbiguousSlot=inc(b99AmbiguousSlot);
                    return;
                }
                engine=e;holder=h;
            }
            if(engine==null) {
                b99NoCurrentSlot=inc(b99NoCurrentSlot);
                probeB100UnattachedOwnerSlotAtAlternateRead(justReadDataSource);
                return;
            }
            // Retain the old reference-strict B99 read-only proof for
            // ordinary CELIKOM playback. Only a live owner fresh-source
            // ticket may use the issuer-signed UID equals() comparison.
            // Source/TrackID/Player/selected Period and actual DataSource
            // must still pass exactFreshOwnerSourceAtPositiveRead below.
            boolean ordinaryPeriod=originalPeriodIdStillCurrent(engine,holder);
            boolean ownerPeriod=!ordinaryPeriod&&ownerFreshAudioTicket!=null
                &&ownerSignedPeriodIdStillCurrent(engine,holder);
            if(!ordinaryPeriod&&!ownerPeriod) {
                b99PeriodMissing=inc(b99PeriodMissing);
                return;
            }
            try {
                Object nested=holderWrapperField.get(holder);
                Object period=nested;
                if(exactWrapperClass!=null && exactWrapperClass.isInstance(nested))
                    period=wrapperPeriodField==null?null:wrapperPeriodField.get(nested);
                if(period==null || !exactPeriodClass.isInstance(period)
                        || otherReferenceRelation(otherSelectedLinks,holder,period)!=1
                        || otherReferenceRelation(otherAttachedLinks,holder,period)!=1) {
                    b99SelectedPeriodMissing=inc(b99SelectedPeriodMissing);
                    return;
                }
                Object source=periodSourceField.get(period);
                if(source==null || !holderStillHasExactPeriod(holder,period,source)) {
                    b99SourceUnlinked=inc(b99SourceUnlinked);
                    return;
                }
                Object wrapper=null;int matches=0;
                for(PlayerSourceLink link:playerSources) {
                    if(link.source.get()!=source)continue;
                    Object candidate=link.wrapper.get();
                    if(link.conflicted || candidate==null) {
                        matches=2;break;
                    }
                    matches++;wrapper=candidate;
                }
                if(matches!=1) {
                    b99SourceUnlinked=inc(b99SourceUnlinked);
                    return;
                }
                Object linked=b99ExactSourceInstance.exact(wrapper,source);
                // Discard positive AND negative assertions after Next/seek,
                // renderer reattach or callback-induced period/source mutation.
                if(liveQueueSlotMatches(engine,holder)!=1
                        || !(ordinaryPeriod
                            ?originalPeriodIdStillCurrent(engine,holder)
                            :ownerFreshAudioTicket!=null
                                &&ownerSignedPeriodIdStillCurrent(engine,holder))
                        || !holderStillHasExactPeriod(holder,period,source)
                        || otherReferenceRelation(otherSelectedLinks,holder,period)!=1
                        || otherReferenceRelation(otherAttachedLinks,holder,period)!=1) {
                    b99SlotOrPeriodChanged=inc(b99SlotOrPeriodChanged);
                    return;
                }
                if(linked==null)b99DataSourceUnresolved=inc(b99DataSourceUnresolved);
                else if(linked==justReadDataSource) {
                    b99SameCurrentDataSource=inc(b99SameCurrentDataSource);
                    OwnerReprepareTicket ticket=pendingOwnerReprepareTicket;
                    if(ticket!=null&&ticket.dispatched
                            &&ticket.engine.get()==engine
                            &&ticket.source.get()==source
                            &&ticket.previousHolder.get()!=holder
                            &&"MATCH".equals(ownerSelectedPeriodStatus(
                                engine,holder,source)))
                        ticket.alternateReadOnNewSelectedPeriod=true;
                    OwnerFreshAudioTicket fresh=ownerFreshAudioTicket;
                    if(exactFreshOwnerSourceAtPositiveRead(
                            fresh,engine,holder,source))
                        fresh.selectedAlternateRead=true;
                } else b99DifferentCurrentDataSource=inc(b99DifferentCurrentDataSource);
            } catch(Throwable ignored) {
                b99ProbeUnavailable=inc(b99ProbeUnavailable);
            }
        }
    }

    /**
     * A1-408: positive bytes returned by the ORIGINAL read() delegate, not
     * the CELIKOM alternate route, on the newly selected current Period.
     * This observes source selection; it does not claim decoded PCM.
     */
    synchronized void onOwnerPositiveOriginalRead(Object dataSource) {
        // A CELIKOM URL served by Yandex's own read() is still ALT bytes.
        // Never classify it as original merely because chain.proceed() ran.
        Boolean fileInfoAlt=currentOpenedFileInfoOrigin(dataSource);
        if(fileInfoAlt!=null)
            recordFreshOwnerPositiveFileInfoRead(dataSource,fileInfoAlt);
        // Keep the older same-source reprepare witness for non-FileInfo
        // candidates. A known CELIKOM URL must NEVER count as original.
        if(Boolean.TRUE.equals(fileInfoAlt))return;
        OwnerReprepareTicket ticket=pendingOwnerReprepareTicket;
        if(ticket==null||!ticket.dispatched||ticket.originalReadOnNewSelectedPeriod
                ||ticket.originalReadProbes++>=32||dataSource==null
                ||poisoned||b99ExactSourceInstance==null)return;
        Object engine=ticket.engine.get(),source=ticket.source.get();
        Object prior=ticket.previousHolder.get();
        if(engine==null||source==null||prior==null
                ||engineQueueField==null||queueSlotBField==null)return;
        try {
            Object queue=engineQueueField.get(engine);
            Object holder=queue==null?null:queueSlotBField.get(queue);
            if(holder==null||holder==prior
                    ||!"MATCH".equals(ownerSelectedPeriodStatus(engine,holder,source)))
                return;
            Object nested=holderWrapperField.get(holder);
            Object period=nested;
            if(exactWrapperClass!=null&&exactWrapperClass.isInstance(nested))
                period=wrapperPeriodField==null?null:wrapperPeriodField.get(nested);
            if(period==null||!exactPeriodClass.isInstance(period)
                    ||otherReferenceRelation(otherSelectedLinks,holder,period)!=1
                    ||otherReferenceRelation(otherAttachedLinks,holder,period)!=1
                    ||!holderStillHasExactPeriod(holder,period,source))return;
            Object wrapper=null;int matches=0;
            for(PlayerSourceLink link:playerSources) {
                if(link.source.get()!=source)continue;
                Object w=link.wrapper.get();
                if(link.conflicted||w==null){matches=2;break;}
                wrapper=w;matches++;
            }
            if(matches!=1)return;
            Object linked=b99ExactSourceInstance.exact(wrapper,source);
            if(linked!=dataSource)return;
            if(!"MATCH".equals(ownerSelectedPeriodStatus(engine,holder,source))
                    ||!holderStillHasExactPeriod(holder,period,source)
                    ||otherReferenceRelation(otherSelectedLinks,holder,period)!=1
                    ||otherReferenceRelation(otherAttachedLinks,holder,period)!=1)
                return;
            ticket.originalReadOnNewSelectedPeriod=true;
        }catch(Throwable ignored){ }
    }

    /** Read-only original-byte check on a truly NEW current selected Source.
     * Same-source reprepare does not qualify, even if a different period opens.
     */
    private void recordFreshOwnerPositiveFileInfoRead(
            Object dataSource,boolean alternate) {
        OwnerFreshAudioTicket ticket=ownerFreshAudioTicket;
        if(ticket==null||dataSource==null
                ||(alternate?ticket.selectedAlternateRead:ticket.selectedOriginalRead)
                ||(alternate?ticket.alternateProbeCount++:ticket.originalProbeCount++)>=32
                ||poisoned||b99ExactSourceInstance==null
                ||engineQueueField==null||queueSlotBField==null
                ||holderWrapperField==null||periodSourceField==null
                ||exactPeriodClass==null)return;
        OriginalPlayerEngineLink player=originalPlayerEngineLink;
        if(player==null)return;
        Object engine=player.engine.get(),source=player.source.get();
        if(engine==null||source==null)return;
        try {
            Object queue=engineQueueField.get(engine);
            Object holder=queue==null?null:queueSlotBField.get(queue);
            if(!exactFreshOwnerSourceAtPositiveRead(ticket,engine,holder,source))
                return;
            Object nested=holderWrapperField.get(holder);
            Object period=nested;
            if(exactWrapperClass!=null&&exactWrapperClass.isInstance(nested))
                period=wrapperPeriodField==null?null:wrapperPeriodField.get(nested);
            if(period==null||!exactPeriodClass.isInstance(period)
                    ||!holderStillHasExactPeriod(holder,period,source)
                    ||otherReferenceRelation(otherSelectedLinks,holder,period)!=1
                    ||otherReferenceRelation(otherAttachedLinks,holder,period)!=1)
                return;
            Object wrapper=null;int matches=0;
            for(PlayerSourceLink link:playerSources) {
                if(link.source.get()!=source)continue;
                Object w=link.wrapper.get();
                if(link.conflicted||w==null){matches=2;break;}
                wrapper=w;matches++;
            }
            if(matches!=1)return;
            Object linked=b99ExactSourceInstance.exact(wrapper,source);
            if(linked!=dataSource
                    ||!exactFreshOwnerSourceAtPositiveRead(
                        ticket,engine,holder,source)
                    ||!holderStillHasExactPeriod(holder,period,source)
                    ||otherReferenceRelation(otherSelectedLinks,holder,period)!=1
                    ||otherReferenceRelation(otherAttachedLinks,holder,period)!=1)
                return;
            if(alternate)ticket.selectedAlternateRead=true;
            else ticket.selectedOriginalRead=true;
        }catch(Throwable ignored){ }
    }

    // BETA98 exact -3 read-only route status: no audio-sample promotion.
    private void observePrestartMinus3AlternateRoute(Object wrapper,Object source,
            Object engine,Object holder,boolean periodMatched) {
        if(!periodMatched) {
            prestartMinus3AltNotCurrentPeriod=inc(prestartMinus3AltNotCurrentPeriod);
            return;
        }
        if(alternateSourceReadEvidence==null) {
            prestartMinus3AltDataSourceUnresolved=inc(prestartMinus3AltDataSourceUnresolved);
            return;
        }
        int status;
        try {status=alternateSourceReadEvidence.status(wrapper,source);}
        catch(Throwable ignored) {status=-3;}
        if(liveQueueSlotMatches(engine,holder)!=1
                || !holderStillHasOriginalSource(holder,source)
                || !originalPeriodIdStillCurrent(engine,holder)) {
            prestartMinus3AltSlotOrSourceChanged=inc(prestartMinus3AltSlotOrSourceChanged);
            return;
        }
        if(status==1)
            prestartMinus3AltReadSameCurrentPeriod=inc(prestartMinus3AltReadSameCurrentPeriod);
        else if(status==2)
            prestartMinus3AltArmedCurrentPeriod=inc(prestartMinus3AltArmedCurrentPeriod);
        else if(status==-1)
            prestartMinus3AltDifferentCurrentPeriod=inc(prestartMinus3AltDifferentCurrentPeriod);
        else if(status==0)
            prestartMinus3AltNoRouteCurrentPeriod=inc(prestartMinus3AltNoRouteCurrentPeriod);
        else if(status==-2)
            prestartMinus3AltDataSourceUnresolved=inc(prestartMinus3AltDataSourceUnresolved);
        else prestartMinus3AltStatusError=inc(prestartMinus3AltStatusError);
    }

    private ActivePeriodSourceRead observeActivePeriodSource(Object currentEngine,
            Object currentHolder,boolean eligibleRendererRead,
            boolean currentPeriodMatched,Boolean endOfStream,
            boolean prestartMinus3NoSample) {
        if(livePeriodSourceHook<=0 || currentHolder==null)return null;
        if(holderWrapperField==null || wrapperPeriodField==null
                || periodSourceField==null)return null;
        Object source=null;
        Object admissionObservedPeriod=null;
        boolean selectedWh6SameAtRead=false;
        Object exactLateFlowSource=null;
        Object exactLateFlowTrack=null,exactLateFlowAlbum=null;
        try {
            Object nested=holderWrapperField.get(currentHolder);
            observePriorSelectWhenLiveRead(currentHolder,nested);
            if(nested==null) {
                livePeriodHolderNull=inc(livePeriodHolderNull);
                livePeriodHolderMissing=inc(livePeriodHolderMissing);
                livePeriodUnavailable=inc(livePeriodUnavailable);
                return null;
            }
            if(!exactWrapperClass.isInstance(nested)) {
                // NAV32: classify the non-Lup1 holder object by exact interface
                // and reference identity. The same helper also handles Lup1's
                // inner wh6 object below.
                selectedWh6SameAtRead=
                    observeOtherPublisherPeriodAtRead(currentHolder,nested);
                if(exactWrapperClass!=null
                        && exactWrapperClass.getName().equals(nested.getClass().getName()))
                    otherReadSameNameDifferentLoader=inc(otherReadSameNameDifferentLoader);
                livePeriodHolderOther=inc(livePeriodHolderOther);
                // NAV33: exact direct Lo96 observed across owner select,
                // live attach and started read. Use ONLY signed-pinned Sl6
                // field of that very same original period object.
                if(exactPeriodClass!=null && exactPeriodClass.isInstance(nested)) {
                    livePeriodDirectLo96=inc(livePeriodDirectLo96);
                    admissionObservedPeriod=nested;
                    source=periodSourceField.get(nested);
                    if(source==null) {
                        directHolderSourceNull=inc(directHolderSourceNull);
                        livePeriodSourceNull=inc(livePeriodSourceNull);
                        livePeriodUnavailable=inc(livePeriodUnavailable);
                        return null;
                    }
                    directHolderSourcePresent=inc(directHolderSourcePresent);
                } else {
                    livePeriodHolderMissing=inc(livePeriodHolderMissing);
                    livePeriodUnavailable=inc(livePeriodUnavailable);
                    return null;
                }
            } else {
            Object observed=wrapperPeriodField.get(nested);
            if(observed==null) {
                livePeriodWrappedMissing=inc(livePeriodWrappedMissing);
                livePeriodUnavailable=inc(livePeriodUnavailable);
                return null;
            }
            // The outer Lup1 is not the selected wh6. Its exact inner period is.
            selectedWh6SameAtRead=
                observeOtherPublisherPeriodAtRead(currentHolder,observed);
            Object exactPeriod=observed;
            if(!exactPeriodClass.isInstance(observed)) {
                // NAV29 assumed the underlying Lwh6 always IS Lo96. It
                // need not be; never make an unsafe cast or scan fields.
                livePeriodNonLo96=inc(livePeriodNonLo96);
                exactPeriod=null;
                int hits=0;
                for(NativePeriodAdapterLink link:periodAdapters) {
                    if(link.returnedPeriod.get()!=observed)continue;
                    Object inner=link.exactLo96.get();
                    if(inner!=null && exactPeriodClass.isInstance(inner)) {
                        hits++;
                        exactPeriod=inner;
                    }
                }
                if(hits!=1 || periodAdapterHook<=0 || periodFactoryHook<=0) {
                    periodAdapterUnmapped=inc(periodAdapterUnmapped);
                    livePeriodUnavailable=inc(livePeriodUnavailable);
                    return null;
                }
                periodAdapterMapped=inc(periodAdapterMapped);
            } else livePeriodDirectLo96=inc(livePeriodDirectLo96);
            admissionObservedPeriod=exactPeriod;
            source=periodSourceField.get(exactPeriod);
            if(source==null) {
                livePeriodSourceNull=inc(livePeriodSourceNull);
                livePeriodUnavailable=inc(livePeriodUnavailable);
                return null;
            }
            } // existing Lup1 wrapper and adapter path unchanged
        } catch(Throwable ignored) {
            livePeriodReflectionFailed=inc(livePeriodReflectionFailed);
            livePeriodUnavailable=inc(livePeriodUnavailable);
            return null;
        }
        livePeriodResolved=inc(livePeriodResolved);
        // Independent of the wrapper->DataSource registry that failed to
        // resolve in BETA42. Never use the result to authorize audio.
        if(admissionPeriodReadObserver!=null && eligibleRendererRead
                && selectedWh6SameAtRead && currentPeriodMatched
                && originalPeriodIdStillCurrent(currentEngine,currentHolder)
                && holderStillHasExactPeriod(currentHolder,admissionObservedPeriod,source)) {
            try {admissionPeriodReadObserver.observe(admissionObservedPeriod,source);}
            catch(Throwable ignored) { }
        }
        int matches=0;
        boolean conflicting=false;
        int scopedAlbumReason=0;
        Object uniquelyScopedWrapper=null;
        for(PlayerSourceLink link:playerSources) {
            if(link.source.get()!=source)continue;
            Object wrapper=link.wrapper.get();
            if(link.conflicted || wrapper==null)conflicting=true;
            else {
                matches++;
                uniquelyScopedWrapper=wrapper;
            }
        }
        if(!conflicting && matches==1) {
            livePeriodSourceMatched=inc(livePeriodSourceMatched);
            if(prestartMinus3NoSample) {
                if(selectedWh6SameAtRead)
                    observePrestartMinus3AlternateRoute(uniquelyScopedWrapper,source,
                        currentEngine,currentHolder,currentPeriodMatched);
                else prestartMinus3AltPeriodNotSelected=
                    inc(prestartMinus3AltPeriodNotSelected);
            }
            if(eligibleRendererRead && selectedWh6SameAtRead)
                observeAlternateSourceReadEvidence(uniquelyScopedWrapper,source,
                    currentEngine,currentHolder,currentPeriodMatched,endOfStream);
            // No classification if source is unresolved, conflicted, stale,
            // matched to multiple scopes or read from a non-live queue holder.
            if(scopedAlbumEvidence!=null && uniquelyScopedWrapper!=null) {
                int result=0;
                try { result=scopedAlbumEvidence.classify(uniquelyScopedWrapper); }
                catch(Throwable ignored) { result=0; }
                scopedAlbumReason=result;
                if(result==1)scopedAlbumMatch=inc(scopedAlbumMatch);
                else if(result==-1)scopedAlbumConflict=inc(scopedAlbumConflict);
                else if(result==20) {
                    scopedAlbumMatch=inc(scopedAlbumMatch);
                    scopedCreatorBirthFlowAlbumSame=inc(scopedCreatorBirthFlowAlbumSame);
                    exactLateFlowSource=source;
                    if(exactOriginalTrackAlbumEvidence!=null) {
                        try {
                            Object[] same=exactOriginalTrackAlbumEvidence.exact(
                                uniquelyScopedWrapper);
                            if(same!=null && same.length==2
                                    && same[0]!=null && same[1]!=null) {
                                exactLateFlowTrack=same[0];
                                exactLateFlowAlbum=same[1];
                            }
                        } catch(Throwable ignored) { }
                    }
                } else if(result==21) {
                    scopedAlbumMatch=inc(scopedAlbumMatch);
                    scopedCreatorBirthFlowAlbumTrackReused=
                        inc(scopedCreatorBirthFlowAlbumTrackReused);
                    exactLateFlowSource=source;
                    if(exactOriginalTrackAlbumEvidence!=null) {
                        try {
                            Object[] same=exactOriginalTrackAlbumEvidence.exact(
                                uniquelyScopedWrapper);
                            if(same!=null && same.length==2
                                    && same[0]!=null && same[1]!=null) {
                                exactLateFlowTrack=same[0];
                                exactLateFlowAlbum=same[1];
                            }
                        } catch(Throwable ignored) { }
                    }
                } else {
                    scopedAlbumNoLink=inc(scopedAlbumNoLink);
                    switch(result) {
                        case 2:
                        case 10:
                        case 11:
                        case 12:
                        case 13:
                        case 14:
                        case 15:
                            scopedReasonWrapperAbsent=inc(scopedReasonWrapperAbsent);
                            switch(result) {
                                case 10:scopedBirthNotInWindow=inc(scopedBirthNotInWindow);break;
                                case 11:scopedBirthNoTrackScope=inc(scopedBirthNoTrackScope);break;
                                case 12:scopedBirthTrackNotInFlow=inc(scopedBirthTrackNotInFlow);break;
                                case 13:scopedBirthFlowNoAlbum=inc(scopedBirthFlowNoAlbum);break;
                                case 14:scopedBirthFlowAlbumButLinkMissing=inc(scopedBirthFlowAlbumButLinkMissing);break;
                                case 15:scopedBirthAmbiguous=inc(scopedBirthAmbiguous);break;
                                default:scopedBirthNotInWindow=inc(scopedBirthNotInWindow);break;
                            }
                            break;
                        case 16:scopedLateFlowAlbumSame=inc(scopedLateFlowAlbumSame);
                            exactLateFlowSource=source;
                            if(exactOriginalTrackAlbumEvidence!=null) {
                                try {
                                    Object[] same=exactOriginalTrackAlbumEvidence.exact(
                                        uniquelyScopedWrapper);
                                    if(same!=null && same.length==2
                                            && same[0]!=null && same[1]!=null) {
                                        exactLateFlowTrack=same[0];
                                        exactLateFlowAlbum=same[1];
                                    }
                                } catch(Throwable ignored) { }
                            }
                            break;
                        case 17:scopedLateFlowAlbumMissing=inc(scopedLateFlowAlbumMissing);break;
                        case 18:scopedLateFlowAlbumDifferent=inc(scopedLateFlowAlbumDifferent);break;
                        case 19:scopedLateFlowReferenceLost=inc(scopedLateFlowReferenceLost);break;
                        case 3:scopedReasonWrapperAmbiguous=inc(scopedReasonWrapperAmbiguous);break;
                        case 4:scopedReasonTrackWeakLost=inc(scopedReasonTrackWeakLost);break;
                        case 5:scopedReasonAlbumUnset=inc(scopedReasonAlbumUnset);break;
                        case 6:scopedReasonAlbumWeakLost=inc(scopedReasonAlbumWeakLost);break;
                        case 7:scopedReasonFlowMissing=inc(scopedReasonFlowMissing);break;
                        case 8:scopedReasonTrackAlbumMissing=inc(scopedReasonTrackAlbumMissing);break;
                        default:scopedReasonUnknown=inc(scopedReasonUnknown);break;
                    }
                }
            }
        } else if(matches==0 && !conflicting) {
            livePeriodSourceNoLink=inc(livePeriodSourceNoLink);
            if(prestartMinus3NoSample)
                prestartMinus3AltSourceUnlinked=inc(prestartMinus3AltSourceUnlinked);
        } else {
            livePeriodSourceDifferent=inc(livePeriodSourceDifferent);
            if(prestartMinus3NoSample)
                prestartMinus3AltSourceUnlinked=inc(prestartMinus3AltSourceUnlinked);
        }
        ExactOriginalSourceRead lateSource=exactLateFlowSource==null ? null :
            new ExactOriginalSourceRead(
                exactLateFlowSource,exactLateFlowTrack,exactLateFlowAlbum);
        // NAV67 diagnostic gap: NAV44's Timeline/MediaItem read was gated by
        // late Track/Album Flow. BETA46 had an exact current PeriodID+source,
        // but no late album link; therefore all NAV66 blank-ID counters stayed
        // NONE without ever comparing two items. This path is READ-ONLY, and
        // requires a stable selected holder and exact signed source fields.
        Object readonlySource=eligibleRendererRead && currentPeriodMatched
                && originalPeriodIdStillCurrent(currentEngine,currentHolder)
                && holderStillHasOriginalSource(currentHolder,source)
            ?source:null;
        return new ActivePeriodSourceRead(
            selectedWh6SameAtRead,lateSource,readonlySource,scopedAlbumReason);
    }

    /**
     * BETA100: observe only the exact engine captured at successful original
     * source setter. Detect a current queue slot before renderer attachment;
     * never promote this lower-strength evidence to B99/S08/SOURCE_FIRST.
     */
    private void probeB100UnattachedOwnerSlotAtAlternateRead(Object altDataSource) {
        if(liveQueueLinks.isEmpty())
            b100NoSlotNoAttachHistory=inc(b100NoSlotNoAttachHistory);
        else b100NoSlotUnmatchedAttachHistory=
            inc(b100NoSlotUnmatchedAttachHistory);
        OriginalPlayerEngineLink owner=originalPlayerEngineLink;
        OriginalSetterLineage setter=exactOriginalSetterLineage;
        if(owner==null || setter==null
                || owner.setterGeneration!=earlySourceGeneration
                || setter.generation!=earlySourceGeneration
                || owner.source.get()==null
                || owner.source.get()!=setter.source.get()) {
            b100NoSlotOwnerEngineUnlinked=inc(b100NoSlotOwnerEngineUnlinked);
            return;
        }
        try {
            Object engine=owner.engine.get(),source=owner.source.get();
            Object player=owner.player.get();
            if(engine==null || source==null || player==null
                    || originalPlayerEngineField==null
                    || originalPlayerEngineField.get(player)!=engine
                    || engineQueueField==null || queueSlotBField==null) {
                b100NoSlotOwnerEngineUnlinked=inc(b100NoSlotOwnerEngineUnlinked);
                return;
            }
            Object queue=engineQueueField.get(engine);
            Object holder=queue==null?null:queueSlotBField.get(queue);
            if(holder==null) {
                b100NoSlotOwnerSlotMissing=inc(b100NoSlotOwnerSlotMissing);
                return;
            }
            if(!originalPeriodIdStillCurrent(engine,holder)) {
                b100NoSlotOwnerPeriodOther=inc(b100NoSlotOwnerPeriodOther);
                return;
            }
            Object nested=holderWrapperField.get(holder),period=nested;
            if(exactWrapperClass!=null && exactWrapperClass.isInstance(nested))
                period=wrapperPeriodField==null?null:wrapperPeriodField.get(nested);
            if(period==null || !exactPeriodClass.isInstance(period)) {
                b100NoSlotOwnerSourceUnresolved=inc(b100NoSlotOwnerSourceUnresolved);
                return;
            }
            Object observed=periodSourceField.get(period);
            if(observed==null) {
                b100NoSlotOwnerSourceUnresolved=inc(b100NoSlotOwnerSourceUnresolved);
                return;
            }
            if(observed!=source) {
                b100NoSlotOwnerSourceOther=inc(b100NoSlotOwnerSourceOther);
                return;
            }
            Object wrapper=null;int n=0;
            for(PlayerSourceLink link:playerSources) {
                if(link.source.get()!=source)continue;
                Object w=link.wrapper.get();
                if(link.conflicted || w==null){n=2;break;}
                n++;wrapper=w;
            }
            if(n!=1) {
                b100NoSlotOwnerDataSourceUnresolved=
                    inc(b100NoSlotOwnerDataSourceUnresolved);
                return;
            }
            Object exact=b99ExactSourceInstance.exact(wrapper,source);
            if(originalPlayerEngineLink!=owner || exactOriginalSetterLineage!=setter
                    || earlySourceGeneration!=owner.setterGeneration
                    || owner.engine.get()!=engine || owner.source.get()!=source
                    || originalPlayerEngineField.get(player)!=engine
                    || !originalPeriodIdStillCurrent(engine,holder)
                    || !holderStillHasExactPeriod(holder,period,source)) {
                b100NoSlotOwnerSlotChanged=inc(b100NoSlotOwnerSlotChanged);
                return;
            }
            if(exact==null) b100NoSlotOwnerDataSourceUnresolved=
                inc(b100NoSlotOwnerDataSourceUnresolved);
            else if(exact==altDataSource) {
                b100NoSlotOwnerAltDataSourceSame=
                    inc(b100NoSlotOwnerAltDataSourceSame);
                b101LastMatchedAltGeneration=earlySourceGeneration;
                probeB101OwnerStreamsAtAltRead(engine,holder,period,source,owner);
            } else b100NoSlotOwnerAltDataSourceOther=
                inc(b100NoSlotOwnerAltDataSourceOther);
        } catch(Throwable ignored) {
            b100NoSlotOwnerSourceUnresolved=inc(b100NoSlotOwnerSourceUnresolved);
        }
    }

    // BETA101: this array is an existing signed #120 Lxh6 LR29[] handle;
    // a nonnull SampleStream is only a prepared-slot witness, NOT renderer
    // attach, renderer STARTED, non-EOS sample, or audible alternative audio.
    private void probeB101OwnerStreamsAtAltRead(Object engine,Object holder,
            Object period,Object source,OriginalPlayerEngineLink owner) {
        Field field=engineHolderStreamArrayField;
        if(field==null || !field.getDeclaringClass().isInstance(holder)
                || !field.getType().isArray()) {
            b101AltOwnerStreamsUnavailable=inc(b101AltOwnerStreamsUnavailable);
            return;
        }
        try {
            Object array=field.get(holder);
            if(array==null || !array.getClass().isArray()) {
                b101AltOwnerStreamsUnavailable=inc(b101AltOwnerStreamsUnavailable);
                return;
            }
            boolean present=false;
            for(int i=0;i<Array.getLength(array);i++) {
                if(Array.get(array,i)!=null){present=true;break;}
            }
            if(originalPlayerEngineLink!=owner
                    || owner.setterGeneration!=earlySourceGeneration
                    || !originalPeriodIdStillCurrent(engine,holder)
                    || !holderStillHasExactPeriod(holder,period,source)
                    || field.get(holder)!=array) {
                b101AltOwnerStreamsChanged=inc(b101AltOwnerStreamsChanged);
                return;
            }
            if(present)b101AltOwnerStreamsPresent=inc(b101AltOwnerStreamsPresent);
            else b101AltOwnerStreamsEmpty=inc(b101AltOwnerStreamsEmpty);
        } catch(Throwable ignored) {
            b101AltOwnerStreamsUnavailable=inc(b101AltOwnerStreamsUnavailable);
        }
    }

    // Snapshot strictly before new source setter invalidation. Only the
    // source-owned previous Player engine, same current PeriodID and exact
    // old source can make this a CURRENT_OLD_SLOT result. No admission changes.
    private int classifyB101OldSlotBeforeSetter(
            OriginalPlayerEngineLink owner,OriginalSetterLineage old) {
        if(owner==null || old==null || owner.setterGeneration!=old.generation
                || originalPlayerEngineField==null || engineQueueField==null
                || queueSlotBField==null)return 0;
        try {
            Object player=owner.player.get(),engine=owner.engine.get();
            Object source=old.source.get();
            if(player==null || engine==null || source==null
                    || originalPlayerEngineField.get(player)!=engine
                    || owner.source.get()!=source)return 0;
            Object queue=engineQueueField.get(engine);
            Object holder=queue==null?null:queueSlotBField.get(queue);
            if(holder==null)return 0;
            return originalPeriodIdStillCurrent(engine,holder)
                    && holderStillHasOriginalSource(holder,source)?1:2;
        } catch(Throwable ignored){return 0;}
    }

    /**
     * BETA102: exact attached renderer's native current-slot source versus
     * the first ALT source and the *committed* different-source next setter.
     * Only the original source-owned Player engine, current PeriodID and the
     * same signed holder SampleStream array are eligible. No source bytes,
     * titles, IDs, toString/equals or decoder promises.
     */
    private void observeB102FollowingRenderer(Object engine,Object holder,
            Object stream,boolean startedNonEos) {
        if(b102FollowingGeneration<=0
                || b102FollowingGeneration!=earlySourceGeneration)return;
        boolean unavailable=true;
        Object actual=null,old=null,next=null;
        try {
            OriginalPlayerEngineLink owner=originalPlayerEngineLink;
            if(owner!=null && owner.setterGeneration==b102FollowingGeneration
                    && owner.engine.get()==engine
                    && owner.source.get()!=null
                    && b102AltSource!=null && b102NextSource!=null) {
                Object player=owner.player.get();
                old=b102AltSource.get();next=b102NextSource.get();
                if(player!=null && old!=null && next!=null && old!=next
                        && owner.source.get()==next
                        && originalPlayerEngineField!=null
                        && originalPlayerEngineField.get(player)==engine
                        && liveQueueSlotMatches(engine,holder)==1
                        && originalPeriodIdStillCurrent(engine,holder)
                        && holderArrayHasStream(holder,stream)==1
                        && holderWrapperField!=null
                        && periodSourceField!=null && exactPeriodClass!=null) {
                    Object nested=holderWrapperField.get(holder);
                    Object period=nested;
                    if(exactWrapperClass!=null && exactWrapperClass.isInstance(nested))
                        period=wrapperPeriodField==null?null:wrapperPeriodField.get(nested);
                    if(period!=null && exactPeriodClass.isInstance(period))
                        actual=periodSourceField.get(period);
                    if(actual!=null && holderStillHasExactPeriod(holder,period,actual)
                            && originalPlayerEngineLink==owner
                            && b102FollowingGeneration==earlySourceGeneration
                            && originalPeriodIdStillCurrent(engine,holder)
                            && holderArrayHasStream(holder,stream)==1)
                        unavailable=false;
                }
            }
        } catch(Throwable ignored) {unavailable=true;}
        if(unavailable) {
            if(startedNonEos)b102FollowupStartedNonEosUnavailable=
                inc(b102FollowupStartedNonEosUnavailable);
            else b102FollowupAttachUnavailable=inc(b102FollowupAttachUnavailable);
        } else if(actual==next) {
            if(startedNonEos)b102FollowupStartedNonEosNextSource=
                inc(b102FollowupStartedNonEosNextSource);
            else b102FollowupAttachNextSource=inc(b102FollowupAttachNextSource);
        } else if(actual==old) {
            if(startedNonEos)b102FollowupStartedNonEosOldAltSource=
                inc(b102FollowupStartedNonEosOldAltSource);
            else b102FollowupAttachOldAltSource=inc(b102FollowupAttachOldAltSource);
        } else {
            if(startedNonEos)b102FollowupStartedNonEosOtherSource=
                inc(b102FollowupStartedNonEosOtherSource);
            else b102FollowupAttachOtherSource=inc(b102FollowupAttachOtherSource);
        }
    }

    /**
     * BETA103: follow the exact NEXT_SOURCE attached renderer and stream in
     * the existing sampled original read callback, including ENABLED / -3 /
     * EOS unknown. Never turn this weak structural evidence into S08/PCM.
     * Budget also counts OTHER renderer callbacks after the setter so a
     * missing matching read can be distinguished from no reads at all.
     */
    private void observeB103NextAttachedRead(Object renderer,Object stream,
            int trackType,int state,int result,Boolean eos) {
        if(b103NextGeneration<=0 || b103NextGeneration!=earlySourceGeneration
                || b103PostSetterReadBudget>=64)return;
        b103PostSetterReadBudget++;
        if(trackType!=1)return;
        b103PostSetterAudioCallbacks=inc(b103PostSetterAudioCallbacks);
        Object exactRenderer=b103NextRenderer==null?null:b103NextRenderer.get();
        Object exactStream=b103NextStream==null?null:b103NextStream.get();
        if(exactRenderer==null || exactStream==null
                || exactRenderer!=renderer || exactStream!=stream) {
            b103PostSetterOtherRenderer=inc(b103PostSetterOtherRenderer);
            return;
        }
        b103NextExactStreamCallbacks=inc(b103NextExactStreamCallbacks);
        if(state!=2) {
            b103NextNotStarted=inc(b103NextNotStarted);
            observeB104NextPrestarted(stream,state,result,eos);
            return;
        }
        if(result!=-4) {
            b103NextStartedNoSample=inc(b103NextStartedNoSample);
            return;
        }
        if(eos==null) {
            b103NextStartedEosUnknown=inc(b103NextStartedEosUnknown);
            return;
        }
        if(eos.booleanValue()) {
            b103NextStartedEosTrue=inc(b103NextStartedEosTrue);
            return;
        }
        b103NextStartedNonEos=inc(b103NextStartedNonEos);
        b103SawStartedNonEos=true;
        Object engine=b103NextEngine==null?null:b103NextEngine.get();
        Object holder=b103NextHolder==null?null:b103NextHolder.get();
        if(engine==null || holder==null) {
            b103NextSlotOrPeriodUnavailable=inc(b103NextSlotOrPeriodUnavailable);
            return;
        }
        int slot=liveQueueSlotMatches(engine,holder);
        if(slot==0) {
            b103NextSlotOrPeriodUnavailable=inc(b103NextSlotOrPeriodUnavailable);
        } else if(slot<0 || holderArrayHasStream(holder,stream)!=1
                || !originalPeriodIdStillCurrent(engine,holder)) {
            b103NextSlotOrPeriodOther=inc(b103NextSlotOrPeriodOther);
        } else b103NextCurrentSlot=inc(b103NextCurrentSlot);
    }

    /**
     * BETA104: original callbacks only. Exact B103 NEXT_SOURCE renderer+stream
     * has NOT STARTED; recheck current owner slot/PeriodID and period source.
     * Never infer decoded bytes, S08 or PCM from this structural evidence.
     */
    private void observeB104NextPrestarted(Object stream,int state,
            int result,Boolean eos) {
        if(state==0)b104NextState0=inc(b104NextState0);
        else if(state==1)b104NextState1=inc(b104NextState1);
        else b104NextStateOther=inc(b104NextStateOther);
        if(result==-3)b104NextPrestartMinus3=inc(b104NextPrestartMinus3);
        else if(result==-5)b104NextPrestartMinus5=inc(b104NextPrestartMinus5);
        else if(result==-4) {
            if(eos==null)b104NextPrestartMinus4Unknown=
                inc(b104NextPrestartMinus4Unknown);
            else if(eos.booleanValue())b104NextPrestartMinus4Eos=
                inc(b104NextPrestartMinus4Eos);
            else b104NextPrestartMinus4NonEos=
                inc(b104NextPrestartMinus4NonEos);
        } else b104NextPrestartOtherResult=inc(b104NextPrestartOtherResult);
        Object engine=b103NextEngine==null?null:b103NextEngine.get();
        Object holder=b103NextHolder==null?null:b103NextHolder.get();
        if(engine==null || holder==null) {
            b104NextPrestartSlotUnavailable=inc(b104NextPrestartSlotUnavailable);
            b104NextPrestartSourceUnavailable=inc(b104NextPrestartSourceUnavailable);
            return;
        }
        int slot=liveQueueSlotMatches(engine,holder);
        int member=holderArrayHasStream(holder,stream);
        if(slot==0 || member==0) {
            b104NextPrestartSlotUnavailable=inc(b104NextPrestartSlotUnavailable);
            b104NextPrestartSourceUnavailable=inc(b104NextPrestartSourceUnavailable);
            return;
        }
        if(slot!=1 || member!=1 || !originalPeriodIdStillCurrent(engine,holder)) {
            b104NextPrestartOtherSlot=inc(b104NextPrestartOtherSlot);
            b104NextPrestartSourceUnavailable=inc(b104NextPrestartSourceUnavailable);
            return;
        }
        b104NextPrestartCurrentSlot=inc(b104NextPrestartCurrentSlot);
        boolean exact=false;
        Object actual=null,old=null,next=null;
        try {
            OriginalPlayerEngineLink owner=originalPlayerEngineLink;
            if(owner!=null && owner.setterGeneration==b103NextGeneration
                    && b102FollowingGeneration==b103NextGeneration
                    && owner.engine.get()==engine
                    && b102AltSource!=null && b102NextSource!=null
                    && originalPlayerEngineField!=null
                    && holderWrapperField!=null && periodSourceField!=null
                    && exactPeriodClass!=null) {
                Object player=owner.player.get();
                old=b102AltSource.get();next=b102NextSource.get();
                if(player!=null && old!=null && next!=null && old!=next
                        && owner.source.get()==next
                        && originalPlayerEngineField.get(player)==engine) {
                    Object nested=holderWrapperField.get(holder);
                    Object period=nested;
                    if(exactWrapperClass!=null && exactWrapperClass.isInstance(nested))
                        period=wrapperPeriodField==null?null:wrapperPeriodField.get(nested);
                    if(period!=null && exactPeriodClass.isInstance(period))
                        actual=periodSourceField.get(period);
                    if(actual!=null && holderStillHasExactPeriod(holder,period,actual)
                            && originalPlayerEngineLink==owner
                            && b103NextGeneration==earlySourceGeneration
                            && originalPeriodIdStillCurrent(engine,holder)
                            && holderArrayHasStream(holder,stream)==1
                            && liveQueueSlotMatches(engine,holder)==1)
                        exact=true;
                }
            }
        } catch(Throwable ignored) {exact=false;}
        if(!exact)b104NextPrestartSourceUnavailable=
            inc(b104NextPrestartSourceUnavailable);
        else if(actual==next)b104NextPrestartSourceNext=
            inc(b104NextPrestartSourceNext);
        else if(actual==old)b104NextPrestartSourceOldAlt=
            inc(b104NextPrestartSourceOldAlt);
        else b104NextPrestartSourceOther=inc(b104NextPrestartSourceOther);
    }

    synchronized void setLiveQueueSlotFields(Field engineField,Field slotField) {
        if(engineField==null || slotField==null
                || engineField.getType()!=slotField.getDeclaringClass())
            throw new IllegalArgumentException("Exact native engine/queue layout required");
        engineField.setAccessible(true);
        slotField.setAccessible(true);
        engineQueueField=engineField;
        queueSlotBField=slotField;
    }

    // 1 live same identity; -1 available and definitely different; 0
    // unavailable/ambiguous. No toString/equals/value/export ever.
    private int liveQueueSlotMatches(Object engine,Object holder) {
        if(engine==null || holder==null || engineQueueField==null
                || queueSlotBField==null || liveQueueSlotHook<=0)return 0;
        try {
            Object queue=engineQueueField.get(engine);
            if(queue==null)return 0;
            Object selectedSlot=queueSlotBField.get(queue);
            if(selectedSlot==null)return 0;
            return selectedSlot==holder ? 1 : -1;
        } catch(Throwable ignored) { return 0; }
    }


    /**
     * #120 mode0: read-only relation of the original PREPARING period to an
     * already attached exact SLOT_B holder and current PlaybackInfo PeriodID.
     * No inference from the last setter, URI or a prefetched sibling child.
     * Even a match is NOT an issuer Album/edition/queue authorization and
     * must never arm the alternative audio source.
     */
    synchronized String classifyMode0CurrentOriginalPeriodBeforePrepare(
            Object originalPeriod,Object originalSource) {
        if(poisoned || originalPeriod==null || originalSource==null)
            return "MODE0_PREPARE_QUEUE_READONLY_UNAVAILABLE";
        if(liveQueueSlotHook<=0 || engineQueueField==null
                || queueSlotBField==null || currentEnginePlaybackInfoField==null
                || holderWrapperField==null || periodSourceField==null
                || exactPeriodClass==null || !exactPeriodClass.isInstance(originalPeriod))
            return "MODE0_PREPARE_QUEUE_READONLY_NOT_CONFIGURED";
        Object currentEngine=null,currentHolder=null;
        for(LiveQueueLink link:liveQueueLinks) {
            Object engine=link.engine.get(),holder=link.holder.get();
            if(engine==null || holder==null || liveQueueSlotMatches(engine,holder)!=1)
                continue;
            if(currentEngine!=null
                    && (currentEngine!=engine || currentHolder!=holder))
                return "MODE0_PREPARE_QUEUE_READONLY_AMBIGUOUS_CURRENT_SLOT";
            currentEngine=engine;
            currentHolder=holder;
        }
        if(currentEngine==null)
            return "MODE0_PREPARE_QUEUE_READONLY_NO_LIVE_SLOT";
        if(!originalPeriodIdStillCurrent(currentEngine,currentHolder))
            return "MODE0_PREPARE_QUEUE_READONLY_PERIOD_ID_NOT_CURRENT";
        if(!holderStillHasExactPeriod(currentHolder,originalPeriod,originalSource))
            return "MODE0_PREPARE_QUEUE_READONLY_OTHER_PERIOD_OR_SOURCE";
        if(liveQueueSlotMatches(currentEngine,currentHolder)!=1
                || !originalPeriodIdStillCurrent(currentEngine,currentHolder)
                || !holderStillHasExactPeriod(
                        currentHolder,originalPeriod,originalSource))
            return "MODE0_PREPARE_QUEUE_READONLY_CHANGED_DURING_OBSERVE";
        return "MODE0_PREPARE_QUEUE_READONLY_ALREADY_ATTACHED_CURRENT_PERIOD_ONLY";
    }

    /**
     * A source-scoped CURRENT queue-holder reference, not a string ID and
     * not a replacement entitlement. The original source must be from the
     * SAME completed successful setter generation and its preparing Period
     * must be the current SLOT_B holder with an unchanged PlaybackInfo
     * PeriodID. Prefetch, unattached child, overlapping holders, Next,
     * changed source, or a stale PeriodID all return null.
     *
     * This intentionally grants NO album/edition semantic ID, approved file,
     * Factory installation or ALT. It may be combined only with independent
     * issuer certification in a later first-open integration.
     */
    synchronized Object exactCurrentOriginalQueueHolderForPeriod(
            Object originalPeriod,Object originalSource) {
        if(poisoned || originalPeriod==null || originalSource==null
                || liveQueueSlotHook<=0 || engineQueueField==null
                || queueSlotBField==null || currentEnginePlaybackInfoField==null
                || holderWrapperField==null || periodSourceField==null
                || exactPeriodClass==null
                || !exactPeriodClass.isInstance(originalPeriod)
                || exactSelectedOriginalSetterForSource(originalSource)==null)
            return null;
        Object selectedEngine=null,selectedHolder=null;
        for(LiveQueueLink link:liveQueueLinks) {
            Object engine=link.engine.get(),holder=link.holder.get();
            if(engine==null || holder==null
                    || liveQueueSlotMatches(engine,holder)!=1)continue;
            if(selectedHolder!=null
                    && (engine!=selectedEngine || holder!=selectedHolder))
                return null;
            selectedEngine=engine;
            selectedHolder=holder;
        }
        if(selectedEngine==null || selectedHolder==null
                || !originalPeriodIdStillCurrent(selectedEngine,selectedHolder)
                || !holderStillHasExactPeriod(
                        selectedHolder,originalPeriod,originalSource))
            return null;
        // The metadata/queue can mutate concurrently with the lookup. Every
        // reference must still be identical before exporting this holder.
        if(liveQueueSlotMatches(selectedEngine,selectedHolder)!=1
                || !originalPeriodIdStillCurrent(selectedEngine,selectedHolder)
                || !holderStillHasExactPeriod(
                        selectedHolder,originalPeriod,originalSource)
                || exactSelectedOriginalSetterForSource(originalSource)==null)
            return null;
        return selectedHolder;
    }

    /**
     * Exact original Child Of6 -> current Timeline Window MediaItem -> source
     * MediaItem identity join, on the same live SLOT_B holder and PeriodID.
     * This is a read-only identity gate, not Album/edition/issuer evidence.
     */
    synchronized boolean exactCurrentOriginalMediaItemForPeriod(
            Object originalPeriod,Object originalSource,Object expectedItem) {
        return "MATCH".equals(exactCurrentOriginalMediaItemStatus(
            originalPeriod,originalSource,expectedItem));
    }

    /**
     * Revalidate the exact MediaItem/PeriodID object tuple last observed by
     * the guarded renderer read. A caller must supply that same MediaItem object.
     */
    synchronized Object[] currentExactSourceMediaItemWitness(Object expectedItem) {
        CurrentMediaItemSourceWitness witness=currentMediaItemSourceWitness;
        if(witness==null||expectedItem==null)return null;
        Object engine=witness.engine.get(),holder=witness.holder.get();
        Object period=witness.period.get(),source=witness.source.get();
        Object item=witness.item.get(),playbackId=witness.playbackId.get();
        Object holderId=witness.holderId.get();
        if(engine==null||holder==null||period==null||source==null||item==null
                ||playbackId==null||holderId==null||item!=expectedItem)return null;
        if(liveQueueSlotMatches(engine,holder)!=1
                ||!originalPeriodIdStillCurrent(engine,holder)
                ||!holderStillHasExactPeriod(holder,period,source)
                ||!exactCurrentOriginalMediaItemForPeriod(period,source,item))return null;
        try {
            Object info=currentEnginePlaybackInfoField.get(engine);
            Object holderInfo=currentHolderInfoField.get(holder);
            if(info==null||holderInfo==null
                    ||currentPlaybackIdField.get(info)!=playbackId
                    ||currentHolderIdField.get(holderInfo)!=holderId)return null;
        } catch(Throwable ignored) {return null;}
        Object[] setter=exactOriginalSetterGenerationAtMode0(source);
        if(setter==null||setter.length!=5||setter[3]!=source
                ||!(setter[4] instanceof Long))return null;
        long generation=((Long)setter[4]).longValue();
        if(generation!=witness.sourceGeneration||generation!=earlySourceGeneration)return null;
        return new Object[]{period,source,item,playbackId,holderId,
            Long.valueOf(generation),engine,holder};
    }

    /**
     * Re-read the exact MediaItem already retained by the existing renderer
     * witness. This adds no observer and never infers an item from metadata.
     */
    synchronized Object[] currentExactSourceMediaItemWitness() {
        CurrentMediaItemSourceWitness witness=currentMediaItemSourceWitness;
        Object item=witness==null?null:witness.item.get();
        return item==null?null:currentExactSourceMediaItemWitness(item);
    }

    /** Finite internal reason for the source/JVM fixture; never exported. */
    synchronized String exactCurrentOriginalMediaItemStatus(
            Object originalPeriod,Object originalSource,Object expectedItem) {
        if(poisoned || originalPeriod==null || originalSource==null
                || expectedItem==null || selectedItemSourceHook<=0
                || selectedPlaybackTimelineField==null
                || selectedPeriodWindowIndexField==null
                || selectedWindowMediaItemField==null
                || selectedSourceMediaItemField==null
                || selectedPeriodByUid==null || selectedWindowByIndex==null
                || selectedPeriodConstructor==null || selectedWindowConstructor==null
                || currentEnginePlaybackInfoField==null
                || currentPlaybackIdField==null || currentHolderInfoField==null
                || currentHolderIdField==null || currentPeriodUidField==null
                || currentPeriodFirstIntField==null || currentPeriodSecondIntField==null
                || liveQueueSlotHook<=0 || holderWrapperField==null
                || periodSourceField==null || exactPeriodClass==null
                || !exactPeriodClass.isInstance(originalPeriod))
            return "NOT_CONFIGURED";
        Object[] setter=exactOriginalSetterGenerationAtMode0(originalSource);
        if(setter==null || setter.length!=5 || setter[3]!=originalSource
                || !(setter[4] instanceof Long))return "NO_EXACT_SETTER";
        Object engine=null,holder=null;
        for(LiveQueueLink link:liveQueueLinks) {
            Object candidateEngine=link.engine.get(),candidateHolder=link.holder.get();
            if(candidateEngine==null || candidateHolder==null
                    || liveQueueSlotMatches(candidateEngine,candidateHolder)!=1)
                continue;
            if(engine!=null && (engine!=candidateEngine || holder!=candidateHolder))
                return "AMBIGUOUS_CURRENT_SLOT";
            engine=candidateEngine;
            holder=candidateHolder;
        }
        if(engine==null || holder==null)return "NO_CURRENT_SLOT";
        if(!originalPeriodIdStillCurrent(engine,holder))return "CURRENT_PERIOD_ID_OTHER";
        if(!holderStillHasExactPeriod(holder,originalPeriod,originalSource))
            return "CURRENT_HOLDER_PERIOD_SOURCE_OTHER";
        try {
            Object info=currentEnginePlaybackInfoField.get(engine);
            Object holderInfo=currentHolderInfoField.get(holder);
            if(info==null || holderInfo==null)return "PLAYBACK_OR_HOLDER_INFO_MISSING";
            Object playbackId=currentPlaybackIdField.get(info);
            Object holderId=currentHolderIdField.get(holderInfo);
            if(playbackId==null || holderId==null)return "PLAYBACK_OR_HOLDER_ID_MISSING";
            Object uid=currentPeriodUidField.get(playbackId);
            int first=currentPeriodFirstIntField.getInt(playbackId);
            int second=currentPeriodSecondIntField.getInt(playbackId);
            if(uid==null || uid!=currentPeriodUidField.get(holderId)
                    || first!=currentPeriodFirstIntField.getInt(holderId)
                    || second!=currentPeriodSecondIntField.getInt(holderId))
                return "PLAYER_HOLDER_PERIOD_ID_DIFFERENT";
            Object timeline=selectedPlaybackTimelineField.get(info);
            if(timeline==null)return "TIMELINE_MISSING";
            Object periodScratch=selectedPeriodConstructor.newInstance();
            Object period=selectedPeriodByUid.invoke(timeline,uid,periodScratch);
            if(period!=periodScratch)return "TIMELINE_PERIOD_LOOKUP_FAILED";
            int windowIndex=selectedPeriodWindowIndexField.getInt(periodScratch);
            if(windowIndex<0)return "TIMELINE_WINDOW_INDEX_MISSING";
            Object windowScratch=selectedWindowConstructor.newInstance();
            Object window=selectedWindowByIndex.invoke(
                timeline,windowIndex,windowScratch,0L);
            if(window!=windowScratch)return "TIMELINE_WINDOW_LOOKUP_FAILED";
            Object timelineItem=selectedWindowMediaItemField.get(windowScratch);
            Object sourceItem=selectedSourceMediaItemField.get(originalSource);
            if(timelineItem!=expectedItem)return "CURRENT_TIMELINE_MEDIAITEM_DIFFERENT";
            if(sourceItem!=expectedItem)return "SOURCE_MEDIAITEM_DIFFERENT";
            // Re-resolve the Timeline window after the identity read; the same
            // Timeline object may still mutate its current window contents.
            Object finalPeriodScratch=selectedPeriodConstructor.newInstance();
            Object finalPeriod=selectedPeriodByUid.invoke(
                timeline,uid,finalPeriodScratch);
            if(finalPeriod!=finalPeriodScratch
                    || selectedPeriodWindowIndexField.getInt(finalPeriodScratch)
                        !=windowIndex)
                return "TIMELINE_PERIOD_CHANGED_DURING_OBSERVE";
            Object finalWindowScratch=selectedWindowConstructor.newInstance();
            Object finalWindow=selectedWindowByIndex.invoke(
                timeline,windowIndex,finalWindowScratch,0L);
            if(finalWindow!=finalWindowScratch
                    || selectedWindowMediaItemField.get(finalWindowScratch)
                        !=expectedItem)
                return "TIMELINE_MEDIAITEM_CHANGED_DURING_OBSERVE";
            Object[] currentSetter=exactOriginalSetterGenerationAtMode0(originalSource);
            boolean stable=currentSetter!=null && currentSetter.length==5
                && currentSetter[0]==setter[0] && currentSetter[1]==setter[1]
                && currentSetter[2]==setter[2] && currentSetter[3]==setter[3]
                && currentSetter[4] instanceof Long
                && ((Long)currentSetter[4]).longValue()
                    ==((Long)setter[4]).longValue()
                && currentEnginePlaybackInfoField.get(engine)==info
                && currentPlaybackIdField.get(info)==playbackId
                && currentHolderInfoField.get(holder)==holderInfo
                && currentHolderIdField.get(holderInfo)==holderId
                && selectedPlaybackTimelineField.get(info)==timeline
                && currentPeriodUidField.get(playbackId)==uid
                && currentPeriodUidField.get(holderId)==uid
                && currentPeriodFirstIntField.getInt(playbackId)==first
                && currentPeriodSecondIntField.getInt(playbackId)==second
                && selectedSourceMediaItemField.get(originalSource)==sourceItem
                && liveQueueSlotMatches(engine,holder)==1
                && originalPeriodIdStillCurrent(engine,holder)
                && holderStillHasExactPeriod(holder,originalPeriod,originalSource);
            return stable?"MATCH":"IDENTITY_CHANGED_DURING_OBSERVE";
        } catch(Throwable ignored) {
            return "REFLECTION_FAILED";
        }
    }

    synchronized void setEngineHolderStreamArrayField(Field field) {
        if(field==null || !field.getType().isArray())
            throw new IllegalArgumentException("Exact holder stream array required");
        engineHolderStreamArrayField=field;
    }

    EngineFrame enterEngine(Object holder) {
        return enterEngine(null,holder); // old read-only JVM fixtures
    }
    EngineFrame enterEngine(Object engine,Object holder) {
        EngineFrame frame=new EngineFrame(engine,holder,inEngineEnable.get());
        inEngineEnable.set(frame);
        synchronized(this) { engineEnters=inc(engineEnters); }
        return frame;
    }

    void exitEngine(EngineFrame frame) {
        EngineFrame active=inEngineEnable.get();
        if(active==frame) {
            if(frame.parent==null) inEngineEnable.remove();
            else inEngineEnable.set(frame.parent);
        } else {
            inEngineEnable.remove();
            synchronized(this) { poisoned=true; }
        }
    }

    // Result: 1 exact object member, -1 safely checked but different,
    // 0 unavailable/ambiguous; never infer membership from call nesting alone.
    private int holderArrayHasStream(Object holder,Object stream) {
        Field field=engineHolderStreamArrayField;
        if(holder==null || stream==null || field==null) return 0;
        try {
            Object array=field.get(holder);
            if(array==null || !array.getClass().isArray())return 0;
            int n=Array.getLength(array);
            if(n>32)return 0;
            for(int i=0;i<n;i++)if(Array.get(array,i)==stream)return 1;
            return -1;
        } catch (Throwable ignored) { return 0; }
    }

    synchronized void onHookRegistration(String kind, boolean ok) {
        int status=ok?1:-1;
        switch(kind) {
            case "QUEUE_SCOPE": queueHook=status; break;
            case "STREAM_ATTACH": attachHook=status; break;
            case "SAMPLE_READ": readHook=status; break;
            case "STREAM_DETACH": detachHook=status; break;
            case "SECONDARY_CALLER": secondaryCallerHook=status; break;
            case "ENGINE_HOLDER_SCOPE": engineScopeHook=status; break;
            case "LIVE_QUEUE_SLOT_B": liveQueueSlotHook=status; break;
            case "PLAYER_PERIOD_AT_AUDIO_READ": currentPeriodAtReadHook=status; break;
            case "CURRENT_MEDIAITEM_SOURCE": selectedItemSourceHook=status; break;
            case "CURRENT_MEDIAITEM_LOGICAL_ID": selectedLogicalIdHook=status; break;
            case "TRACK_PLAYER_SOURCE_SCOPE": trackPlayerScopeHook=status; break;
            case "NATIVE_PLAYER_SOURCE_SETTER": nativeSourceSetterHook=status; break;
            case "LIVE_PERIOD_ORIGINAL_SOURCE": livePeriodSourceHook=status; break;
            case "PERIOD_STREAM_ADAPTER": periodStreamAdapterHook=status; break;
            case "ORIGINAL_PERIOD_PREPARE": originalPeriodPrepareHook=status; break;
            case "HOLDER_SELECT_PHASE": holderSelectHook=status; break;
            case "NATIVE_PERIOD_ADAPTER": periodAdapterHook=status; break;
            case "NATIVE_PERIOD_FACTORY": periodFactoryHook=status; break;
            case "RENDERER_TYPE_STATE_ACCESS": typeStateAccessHook=status; break;
            case "BUFFER_EOS_ACCESS": bufferEosAccessHook=status; break;
            case "RENDERER_COMPARATOR": rendererComparatorHook=status; break;
            default: throw new IllegalArgumentException("Unrecognized hook kind");
        }
    }

    synchronized void onAttach(Object renderer,Object stream) {
        if(b103NextGeneration==earlySourceGeneration
                && b103NextRenderer!=null
                && b103NextRenderer.get()==renderer
                && b103NextStream!=null
                && b103NextStream.get()!=stream
                && !b103SawStartedNonEos) {
            b103NextReattachedDifferent=inc(b103NextReattachedDifferent);
            b103NextRenderer=null;b103NextStream=null;
            b103NextEngine=null;b103NextHolder=null;
        }
        Scope scope=inAttach.get();
        boolean strongScope=!poisoned && scope!=null && renderer!=null && stream!=null
            && scope.renderer==renderer && scope.holder!=null;
        CallerFrame secondary=inSecondaryCaller.get();
        EngineFrame engine=inEngineEnable.get();
        // Any reattach invalidates the previous engine-to-holder reference.
        // Only a fresh exact membership check may create a new engine link.
        if(renderer!=null) {
            // NAV27: classify any comparator witness still pending *before*
            // the existing attach invalidation. Do not retain it as evidence
            // after this transition, even when identical Java refs reappear.
            for(ComparatorLink previous:comparatorLinks) {
                if(previous.renderer.get()!=renderer)continue;
                Object oldHolder=previous.holder.get();
                Object oldStream=previous.stream.get();
                if(oldHolder==null || oldStream==null)continue;
                if(engine==null || engine.holder==null || secondary==null
                        || secondary.renderer!=renderer || secondary.stream!=stream
                        || holderArrayHasStream(engine.holder,stream)!=1) {
                    comparatorClearedAttachUnscoped=inc(comparatorClearedAttachUnscoped);
                } else if(oldStream!=stream) {
                    comparatorClearedAttachDifferentStream=inc(
                        comparatorClearedAttachDifferentStream);
                } else if(oldHolder!=engine.holder) {
                    comparatorClearedAttachDifferentHolder=inc(
                        comparatorClearedAttachDifferentHolder);
                } else {
                    comparatorClearedAttachSameTrio=inc(
                        comparatorClearedAttachSameTrio);
                }
            }
            removeRenderer(engineHolderLinks,renderer);
            removeLiveQueueRenderer(renderer);
            // A new attachment transition invalidates any earlier comparator
            // outcome for this renderer, even if Java references are reused.
            removeComparatorRenderer(renderer);
        }
        if(!poisoned && engineScopeHook>0 && engine!=null
                && secondary!=null && secondary.renderer==renderer
                && secondary.stream==stream && renderer!=null && stream!=null) {
            int member=holderArrayHasStream(engine.holder,stream);
            if(member==1) {
                engineHolderStreamMatch=inc(engineHolderStreamMatch);
                if(engineHolderLinks.size()>=MAX_HANDLES)engineHolderLinks.remove(0);
                engineHolderLinks.add(new Link(renderer,engine.holder,stream));
                if(liveQueueSlotHook>0) {
                    int live=liveQueueSlotMatches(engine.engine,engine.holder);
                    if(live==1) {
                        queueSlotAttachSame=inc(queueSlotAttachSame);
                        observeHolderWrapperPhase(engine.holder,2);
                        if(liveQueueLinks.size()>=MAX_HANDLES)liveQueueLinks.remove(0);
                        liveQueueLinks.add(new LiveQueueLink(
                            engine.engine,engine.holder,renderer,stream));
                        int beforeNext=b102FollowupAttachNextSource;
                        observeB102FollowingRenderer(
                            engine.engine,engine.holder,stream,false);
                        if(b102FollowupAttachNextSource>beforeNext
                                && b102FollowingGeneration==earlySourceGeneration) {
                            b103NextRenderer=new WeakReference<>(renderer);
                            b103NextStream=new WeakReference<>(stream);
                            b103NextEngine=new WeakReference<>(engine.engine);
                            b103NextHolder=new WeakReference<>(engine.holder);
                            b103NextGeneration=earlySourceGeneration;
                            b103PostSetterReadBudget=0;
                            b103SawStartedNonEos=false;
                        }
                    } else if(live<0) {
                        queueSlotAttachOther=inc(queueSlotAttachOther);
                    } else {
                        queueSlotAttachUnavailable=inc(queueSlotAttachUnavailable);
                    }
                }
            } else if(member<0) {
                engineHolderStreamDifferent=inc(engineHolderStreamDifferent);
            } else {
                engineHolderArrayUnavailable=inc(engineHolderArrayUnavailable);
            }
        }
        // The secondary caller has no queue-holder identity by itself.
        // Its same-reference link tells us which exact attach route ran.
        if(!poisoned && secondary!=null && secondary.renderer==renderer) {
            if(stream!=null && secondary.stream==stream) {
                secondaryCallerStreamMatches=inc(secondaryCallerStreamMatches);
                if(!strongScope) unscopedSecondaryMatches=inc(unscopedSecondaryMatches);
            } else {
                secondaryCallerStreamDiffers=inc(secondaryCallerStreamDiffers);
                if(!strongScope) unscopedSecondaryDiffers=inc(unscopedSecondaryDiffers);
            }
        } else if(!poisoned && !strongScope && secondary==null
                  && secondaryCallerHook>0 && renderer!=null && stream!=null) {
            // With the second caller hook registered, this was outside that
            // observed scope. It is not proof of an unknown third caller.
            unscopedOutsideSecondary=inc(unscopedOutsideSecondary);
        }
        if (!strongScope) {
            unknownAttaches=inc(unknownAttaches);
            // Attaches without an observed queue scope still allow a weaker
            // renderer→stream→read same-reference check, never holder identity.
            if(!poisoned && renderer!=null && stream!=null) {
                removeRenderer(unscopedLinks,renderer);
                removeRenderer(links,renderer);
                if(unscopedLinks.size()>=MAX_HANDLES)unscopedLinks.remove(0);
                unscopedLinks.add(new Link(renderer,null,stream));
                readSamplesRemaining=MAX_READS_PER_ATTACH;
            }
            return;
        }
        removeRenderer(unscopedLinks,renderer);
        for(int i=links.size()-1;i>=0;i--) {
            Link old=links.get(i);
            Object candidate=old.renderer.get();
            if(candidate==null || old.holder.get()==null || old.stream.get()==null) {
                links.remove(i); continue;
            }
            if(candidate==renderer) {
                // Transition and prepare may attach a different stream.
                if(old.holder.get()!=scope.holder || old.stream.get()!=stream)
                    attachConflicts=inc(attachConflicts);
                links.remove(i);
            }
        }
        if (links.size()>=MAX_HANDLES) links.remove(0);
        links.add(new Link(renderer,scope.holder,stream));
        pairedAttaches=inc(pairedAttaches);
        readSamplesRemaining=MAX_READS_PER_ATTACH;
    }

    private static void removeRenderer(ArrayList<Link> list,Object renderer) {
        for(int i=list.size()-1;i>=0;i--) {
            Object existing=list.get(i).renderer.get();
            if(existing==null || existing==renderer)list.remove(i);
        }
    }

    private void removeLiveQueueRenderer(Object renderer) {
        for(int i=liveQueueLinks.size()-1;i>=0;i--) {
            Object existing=liveQueueLinks.get(i).renderer.get();
            if(existing==null || existing==renderer)liveQueueLinks.remove(i);
        }
    }

    private void removeComparatorRenderer(Object renderer) {
        for(int i=comparatorLinks.size()-1;i>=0;i--) {
            Object existing=comparatorLinks.get(i).renderer.get();
            if(existing==null || existing==renderer)comparatorLinks.remove(i);
        }
    }

    synchronized boolean shouldSampleRead() {
        if(poisoned) {baseReadPoisoned=inc(baseReadPoisoned);return false;}
        if(totalReadObservations>=MAX_HOT_READ_OBSERVATIONS) {
            baseReadSessionLimited=inc(baseReadSessionLimited);return false;
        }
        if(readSamplesRemaining<=0) {
            baseReadAttachLimited=inc(baseReadAttachLimited);return false;
        }
        totalReadObservations++;
        readSamplesRemaining--;
        return true;
    }

    // Independent bounded reserve for observation AFTER the normal budget
    // is exhausted. It never renews the original sampling/admission path.
    synchronized boolean shouldSampleLateDiagnosticRead(long epoch) {
        if(poisoned || epoch<=0 || epoch<lateReadEpoch)return false;
        if(lateReadObservations>=MAX_LATE_READ_OBSERVATIONS) {
            lateReadSessionLimited=inc(lateReadSessionLimited);return false;
        }
        if(epoch>lateReadEpoch) {
            lateReadEpoch=epoch;lateReadRemaining=MAX_LATE_READS_PER_PHASE;
            lateReadWindows=inc(lateReadWindows);
            NativeTrackIdBetaPolicy.mark(NativeTrackIdBetaPolicy.Step.LATE_DIAG_WINDOW);
        }
        if(lateReadRemaining<=0)return false;
        lateReadRemaining--;lateReadObservations++;
        return true;
    }

    // Extra observations have no path to the normal active-track callback,
    // Stage B lookup, admission setter, source selection or route. Reuse
    // the existing strict reference and current-period checks only.
    synchronized void onLateDiagnosticRead(Object renderer,Object stream,
            int trackType,int state,int originalResult,Boolean endOfStream,
            long sampledEpoch,long currentEpoch) {
        if(sampledEpoch<=0 || sampledEpoch!=currentEpoch) {
            NativeTrackIdBetaPolicy.mark(NativeTrackIdBetaPolicy.Step.LATE_DIAG_READ_EPOCH_CHANGED);return;
        }
        if(poisoned || typeStateAccessHook<=0 || renderer==null || stream==null) {
            NativeTrackIdBetaPolicy.mark(NativeTrackIdBetaPolicy.Step.LATE_DIAG_READ_NO_LINK);return;
        }
        if(trackType!=1) {
            NativeTrackIdBetaPolicy.mark(NativeTrackIdBetaPolicy.Step.LATE_DIAG_READ_NOT_AUDIO);return;
        }
        if(originalResult!=-4 || Boolean.TRUE.equals(endOfStream)) {
            NativeTrackIdBetaPolicy.mark(NativeTrackIdBetaPolicy.Step.LATE_DIAG_READ_NOT_SAMPLE);return;
        }
        Object holder=null;
        for(Link link:engineHolderLinks) {
            Object candidate=link.holder.get();
            if(link.renderer.get()!=renderer || candidate==null || link.stream.get()!=stream)continue;
            if(holder!=null && holder!=candidate) {
                NativeTrackIdBetaPolicy.mark(NativeTrackIdBetaPolicy.Step.LATE_DIAG_READ_NO_LINK);return;
            }
            holder=candidate;
        }
        boolean attached=false;
        for(Link link:links)if(link.renderer.get()==renderer && link.stream.get()==stream
                && link.holder.get()==holder && holder!=null) {attached=true;break;}
        if(!attached)for(Link link:unscopedLinks)if(link.renderer.get()==renderer
                && link.stream.get()==stream) {attached=true;break;}
        if(holder==null || !attached) {
            NativeTrackIdBetaPolicy.mark(NativeTrackIdBetaPolicy.Step.LATE_DIAG_READ_NO_LINK);return;
        }
        Object engine=null;
        for(LiveQueueLink live:liveQueueLinks) {
            if(live.renderer.get()!=renderer || live.stream.get()!=stream || live.holder.get()!=holder)continue;
            Object candidate=live.engine.get();
            if(candidate==null || liveQueueSlotMatches(candidate,holder)!=1)continue;
            if(engine!=null && engine!=candidate) {
                NativeTrackIdBetaPolicy.mark(NativeTrackIdBetaPolicy.Step.LATE_DIAG_READ_PERIOD_UNVERIFIED);return;
            }
            engine=candidate;
        }
        if(engine==null || !originalPeriodIdStillCurrent(engine,holder)) {
            NativeTrackIdBetaPolicy.mark(NativeTrackIdBetaPolicy.Step.LATE_DIAG_READ_PERIOD_UNVERIFIED);return;
        }
        if(livePeriodSourceHook<=0 || holderWrapperField==null || wrapperPeriodField==null
                || periodSourceField==null || exactPeriodClass==null) {
            NativeTrackIdBetaPolicy.mark(NativeTrackIdBetaPolicy.Step.LATE_DIAG_READ_SOURCE_UNVERIFIED);return;
        }
        try {
            Object nested=holderWrapperField.get(holder);
            Object period=nested;
            if(exactWrapperClass!=null && exactWrapperClass.isInstance(nested))
                period=wrapperPeriodField.get(nested);
            if(!exactPeriodClass.isInstance(period)) {
                NativeTrackIdBetaPolicy.mark(NativeTrackIdBetaPolicy.Step.LATE_DIAG_READ_SOURCE_UNVERIFIED);return;
            }
            Object source=periodSourceField.get(period);
            if(source==null || !holderStillHasExactPeriod(holder,period,source)) {
                NativeTrackIdBetaPolicy.mark(NativeTrackIdBetaPolicy.Step.LATE_DIAG_READ_SOURCE_UNVERIFIED);return;
            }
            if(publisherMediaPeriodInterface==null || !publisherMediaPeriodInterface.isInstance(period)
                    || otherReferenceRelation(otherSelectedLinks,holder,period)!=1
                    || otherReferenceRelation(otherAttachedLinks,holder,period)!=1) {
                NativeTrackIdBetaPolicy.mark(NativeTrackIdBetaPolicy.Step.LATE_DIAG_READ_SELECTED_UNVERIFIED);return;
            }
            if(admissionPeriodReadObserver==null) {
                NativeTrackIdBetaPolicy.mark(NativeTrackIdBetaPolicy.Step.LATE_DIAG_READ_OBSERVER_MISSING);return;
            }
            if(!originalPeriodIdStillCurrent(engine,holder)
                    || !holderStillHasExactPeriod(holder,period,source)) {
                NativeTrackIdBetaPolicy.mark(NativeTrackIdBetaPolicy.Step.LATE_DIAG_READ_PERIOD_UNVERIFIED);return;
            }
            admissionPeriodReadObserver.observe(period,source);
            NativeTrackIdBetaPolicy.mark(state==2
                ?NativeTrackIdBetaPolicy.Step.LATE_DIAG_WITNESS_STARTED
                :NativeTrackIdBetaPolicy.Step.LATE_DIAG_WITNESS_PRESTARTED);
        } catch(Throwable ignored) {
            NativeTrackIdBetaPolicy.mark(NativeTrackIdBetaPolicy.Step.LATE_DIAG_READ_REFLECTION_FAILURE);
        }
    }

    synchronized void onRead(Object renderer,Object actualFieldStream) {
        if (poisoned || renderer==null || actualFieldStream==null) {
            readUnknown=inc(readUnknown);
            return;
        }
        Link matched=null;
        for(int i=links.size()-1;i>=0;i--) {
            Link link=links.get(i);
            Object candidate=link.renderer.get();
            if(candidate==null || link.stream.get()==null || link.holder.get()==null) {
                links.remove(i);
            } else if(candidate==renderer) {
                if(matched!=null) { poisoned=true; return; }
                matched=link;
            }
        }
        if(matched==null) {
            // A weaker unscoped match cannot increment QUEUED_HOLDER_ATTACHED
            // or ATTACHED_STREAM_READ_MATCH: holder is not established.
            Link unscoped=null;
            for(int i=unscopedLinks.size()-1;i>=0;i--) {
                Link link=unscopedLinks.get(i);
                Object candidate=link.renderer.get();
                if(candidate==null || link.stream.get()==null) {
                    unscopedLinks.remove(i);
                } else if(candidate==renderer) {
                    if(unscoped!=null) { poisoned=true; return; }
                    unscoped=link;
                }
            }
            if(unscoped==null)readUnknown=inc(readUnknown);
            else if(unscoped.stream.get()==actualFieldStream)
                unscopedReadSame=inc(unscopedReadSame);
            else unscopedReadDifferent=inc(unscopedReadDifferent);
        } else if(matched.stream.get()==actualFieldStream) {
            readSame=inc(readSame);
        } else {
            readDifferent=inc(readDifferent);
        }
    }

    synchronized void onReadReturn(Object renderer,Object observedStream,int originalResult) {
        if (poisoned || renderer==null || observedStream==null) {
            returnUnlinked=inc(returnUnlinked);
            return;
        }
        boolean strong=false,weak=false;
        for (Link link:links) {
            if (link.renderer.get()==renderer && link.holder.get()!=null
                    && link.stream.get()==observedStream) { strong=true; break; }
        }
        if (!strong) for (Link link:unscopedLinks) {
            if (link.renderer.get()==renderer
                    && link.stream.get()==observedStream) { weak=true; break; }
        }
        if(!strong && !weak) {
            returnUnlinked=inc(returnUnlinked);
            return;
        }
        // Engine holder is an independent proof cohort: never elevate it to
        // QUEUE_SCOPED counters or audible PCM. Exact holder-array membership,
        // secondary stream alias, and unchanged renderer stream must all match.
        boolean engineMatch=false;
        for(Link link:engineHolderLinks) {
            if(link.renderer.get()==renderer && link.holder.get()!=null
                    && link.stream.get()==observedStream) {
                engineMatch=true;
                break;
            }
        }
        if(engineMatch) {
            switch(originalResult) {
                case -4:engineReadMinus4=inc(engineReadMinus4);break;
                case -5:engineReadMinus5=inc(engineReadMinus5);break;
                case -3:engineReadMinus3=inc(engineReadMinus3);break;
                default:engineReadOther=inc(engineReadOther);break;
            }
        }
        // Preserve NAV20 aggregate read-return bins, but never use them
        // as proof of a queue-scoped holder. A queued holder is strict only
        // if it remains bound at the exact return point.
        switch(originalResult) {
            case -4:
                returnMinus4=inc(returnMinus4);
                if(strong)strongMinus4=inc(strongMinus4);
                else weakMinus4=inc(weakMinus4);
                break;
            case -5:
                returnMinus5=inc(returnMinus5);
                if(strong)strongMinus5=inc(strongMinus5);
                else weakMinus5=inc(weakMinus5);
                break;
            case -3:
                returnMinus3=inc(returnMinus3);
                if(strong)strongMinus3=inc(strongMinus3);
                else weakMinus3=inc(weakMinus3);
                break;
            default:
                returnOther=inc(returnOther);
                if(strong)strongOther=inc(strongOther);
                else weakOther=inc(weakOther);
                break;
        }
    }

    /**
     * NAV24: READ-ONLY status of the original 2025 b.default()I and
     * b.getState()I after untouched original b.g. Only an already verified
     * matching engine holder/renderer stream may count.
     * Track type 1 and state 2 are *numbers*, not audible output assertions.
     */
    synchronized void onRendererTypeStateRead(Object renderer,Object stream,
            int trackType,int state,int originalResult) {
        onRendererTypeStateRead(renderer,stream,trackType,state,originalResult,null);
    }

    synchronized void onRendererComparatorResult(Object holder,Object renderer,
            Object stream,boolean result) {
        if(poisoned || rendererComparatorHook<=0) {
            rendererComparatorUnavailable=inc(rendererComparatorUnavailable);
            return;
        }
        if(holder==null || renderer==null || stream==null) {
            rendererComparatorUnavailable=inc(rendererComparatorUnavailable);
            return;
        }
        if(result)rendererComparatorTrue=inc(rendererComparatorTrue);
        else rendererComparatorFalse=inc(rendererComparatorFalse);
        // Snapshot strictly from already observed references at this instant.
        // Do not infer method semantics, queue generation, or sound output.
        boolean engineSame=false, engineOther=false;
        for(Link link:engineHolderLinks) {
            if(link.renderer.get()!=renderer)continue;
            if(link.holder.get()==holder && link.stream.get()==stream)
                engineSame=true;
            else if(link.holder.get()!=null && link.stream.get()!=null)
                engineOther=true;
        }
        if(engineSame && !engineOther)
            comparatorAtEngineMatch=inc(comparatorAtEngineMatch);
        else if(engineSame || engineOther)
            comparatorAtEngineOther=inc(comparatorAtEngineOther);
        else comparatorAtNoEngine=inc(comparatorAtNoEngine);
        boolean attached=false;
        for(Link link:links) {
            if(link.renderer.get()==renderer && link.stream.get()==stream) {
                attached=true;
                break;
            }
        }
        if(!attached)for(Link link:unscopedLinks) {
            if(link.renderer.get()==renderer && link.stream.get()==stream) {
                attached=true;
                break;
            }
        }
        if(attached)comparatorAtAttachedStream=inc(comparatorAtAttachedStream);
        else comparatorAtNoAttachedStream=inc(comparatorAtNoAttachedStream);
        for(int i=comparatorLinks.size()-1;i>=0;i--) {
            ComparatorLink old=comparatorLinks.get(i);
            if(old.holder.get()==holder && old.renderer.get()==renderer) {
                comparatorLinks.remove(i);
            }
        }
        if(comparatorLinks.size()>=MAX_HANDLES)comparatorLinks.remove(0);
        comparatorLinks.add(new ComparatorLink(holder,renderer,stream,result));
    }

    synchronized void onRendererComparatorUnavailable() {
        if(!poisoned)rendererComparatorUnavailable=inc(rendererComparatorUnavailable);
    }

    // NAV57: selected MediaPeriod/source lineage is useful during ENABLED
    // buffering too. This is strictly structural: state2-only renderer/audio
    // counters remain in onRendererTypeStateRead below and are never promoted.
    private void observePrestartedCurrentPeriodSource(Object renderer,Object stream,
            Object matchedHolder,int originalResult,Boolean endOfStream) {
        for(LiveQueueLink live:liveQueueLinks) {
            if(live.renderer.get()!=renderer || live.stream.get()!=stream
                    || live.holder.get()!=matchedHolder)continue;
            int fresh=liveQueueSlotMatches(live.engine.get(),live.holder.get());
            if(fresh==1) {
                queueSlotReadNotStartedSame=inc(queueSlotReadNotStartedSame);
                boolean eligibleRendererRead=
                    originalResult==-4 && !Boolean.TRUE.equals(endOfStream);
                boolean periodFieldsReady=currentEnginePlaybackInfoField!=null
                    && currentPlaybackIdField!=null && currentHolderInfoField!=null
                    && currentHolderIdField!=null && currentPeriodUidField!=null
                    && currentPeriodFirstIntField!=null && currentPeriodSecondIntField!=null;
                // Use the same exact UID + both PeriodID ints + current SLOT_B
                // check without writing to the STATE_STARTED-only read cohorts.
                boolean currentPeriodMatched=periodFieldsReady
                    && originalPeriodIdStillCurrent(live.engine.get(),live.holder.get());
                if(!periodFieldsReady)
                    queueSlotReadNotStartedPeriodIdUnavailable=
                        inc(queueSlotReadNotStartedPeriodIdUnavailable);
                else if(currentPeriodMatched)
                    queueSlotReadNotStartedPeriodIdSame=
                        inc(queueSlotReadNotStartedPeriodIdSame);
                else
                    queueSlotReadNotStartedPeriodIdOther=
                        inc(queueSlotReadNotStartedPeriodIdOther);
                // Read-only source identity/alternate-byte correlation. Even
                // a positive result is NOT proof that the renderer has started
                // or that the alternate bytes reached audible PCM.
                observeActivePeriodSource(live.engine.get(),live.holder.get(),
                    eligibleRendererRead,currentPeriodMatched,endOfStream,
                    originalResult==-3);
            } else if(fresh<0) {
                queueSlotReadNotStartedOther=inc(queueSlotReadNotStartedOther);
            } else {
                queueSlotReadNotStartedUnavailable=
                    inc(queueSlotReadNotStartedUnavailable);
            }
            break;
        }
    }

    synchronized void onRendererTypeStateRead(Object renderer,Object stream,
            int trackType,int state,int originalResult,Boolean endOfStream) {
        if(poisoned || typeStateAccessHook<=0 || renderer==null || stream==null)return;
        observeB103NextAttachedRead(renderer,stream,trackType,state,
            originalResult,endOfStream);
        Object matchedHolder=null;
        for(Link link:engineHolderLinks) {
            if(link.renderer.get()==renderer && link.holder.get()!=null
                    && link.stream.get()==stream) {
                matchedHolder=link.holder.get();
                break;
            }
        }
        if(matchedHolder==null)return;
        // A stale engine-only link cannot be counted if the actually sampled
        // original b.g stream no longer matches an attached stream alias.
        boolean attached=false;
        for(Link link:links) {
            if(link.renderer.get()==renderer && link.stream.get()==stream) {
                attached=true;
                break;
            }
        }
        if(!attached)for(Link link:unscopedLinks) {
            if(link.renderer.get()==renderer && link.stream.get()==stream) {
                attached=true;
                break;
            }
        }
        if(!attached)return;
        if(trackType!=1) {
            engineRendererTypeOther=inc(engineRendererTypeOther);
            return;
        }
        engineRendererType1=inc(engineRendererType1);
        // This is a reference-only check, deliberately recorded even while
        // STATE_ENABLED. It is not promoted to active playback unless the
        // same callback also proves STARTED + non-EOS + live SLOT_B + source.
        boolean periodAdapterStreamMatch=
            observeRendererStreamAdapter(matchedHolder,stream);
        if(state!=2) {
            engineType1StateOther=inc(engineType1StateOther);
            // NAV57: Exo may read/buffer the selected period while ENABLED,
            // before the renderer reaches STARTED. Resolve the exact live
            // SLOT_B period/source here too, but do not promote any STATE2,
            // decoder or audible-output evidence.
            observePrestartedCurrentPeriodSource(
                renderer,stream,matchedHolder,originalResult,endOfStream);
            return;
        }
        engineType1State2=inc(engineType1State2);
        // NAV28: re-read current live queue slot at original started-audio
        // sample time. A prior match at attach cannot survive changed slot.
        for(LiveQueueLink live:liveQueueLinks) {
            if(live.renderer.get()!=renderer || live.stream.get()!=stream
                    || live.holder.get()!=matchedHolder)continue;
            int fresh=liveQueueSlotMatches(live.engine.get(),live.holder.get());
            if(fresh==1) {
                queueSlotReadSame=inc(queueSlotReadSame);
                if(originalResult==-4 && Boolean.FALSE.equals(endOfStream))
                    observeB102FollowingRenderer(
                        live.engine.get(),live.holder.get(),stream,true);
                if(originalResult==-4)queueSlotReadMinus4=inc(queueSlotReadMinus4);
                // Keep unknown-EOS results segregated from true non-EOS.
                // Snapshot counters before the SAME sampled renderer call,
                // never join two positives from unrelated past tracks.
                int beforeUidInts=periodUnknownEosUidInts;
                int beforeSameRef=periodUnknownEosSame;
                int beforeCurrentSameRef=currentPeriodSameReferenceAtRead;
                int beforeCurrentUidInts=currentPeriodUidAndIntsAtRead;
                int beforeFlowSame=scopedLateFlowAlbumSame;
                int beforeSourceSame=livePeriodSourceMatched;
                boolean eligibleRendererRead=
                    originalResult==-4 && !Boolean.TRUE.equals(endOfStream);
                if(eligibleRendererRead)
                    observeCurrentPlaybackPeriodAtRead(
                        live.engine.get(),live.holder.get(),endOfStream==null);
                boolean currentPeriodMatched=
                    currentPeriodSameReferenceAtRead>beforeCurrentSameRef
                    || currentPeriodUidAndIntsAtRead>beforeCurrentUidInts
                    || periodUnknownEosUidInts>beforeUidInts
                    || periodUnknownEosSame>beforeSameRef;
                // Only independently proven exact holder + live SLOT_B.
                // NAV50 additionally joins that period's wrapper to the exact
                // DataSource that has already returned alternate bytes.
                ActivePeriodSourceRead activePeriodRead=
                    observeActivePeriodSource(live.engine.get(),live.holder.get(),
                        eligibleRendererRead,currentPeriodMatched,endOfStream,false);
                ExactOriginalSourceRead exactLateSource=activePeriodRead==null
                    ?null:activePeriodRead.exactLateSource;
                boolean selectedWh6SameAtRead=activePeriodRead!=null
                    && activePeriodRead.selectedWh6Same;
                // NAV67: read-only selected Timeline vs current MediaPeriod
                // MediaItem, even when the independent late Flow/Album identity
                // is unavailable. This NEVER promotes replacement eligibility,
                // renderer ownership or selected track/edition proof.
                if(activePeriodRead!=null
                        && activePeriodRead.readonlyCurrentSource!=null
                        && livePeriodSourceMatched>beforeSourceSame)
                    observeSelectedMediaItemSameRead(
                        live.engine.get(),live.holder.get(),
                        activePeriodRead.readonlyCurrentSource);
                // BETA70: both creator and S08 observers consume the exact
                // current Track+Album+Source tuple from THIS guarded renderer
                // read. No latest-setter fallback and no additional read/hook.
                boolean exactCurrentSourceRead=eligibleRendererRead && currentPeriodMatched
                    && activePeriodRead!=null
                    && activePeriodRead.readonlyCurrentSource!=null
                    && livePeriodSourceMatched>beforeSourceSame
                    && originalPeriodIdStillCurrent(
                        live.engine.get(),live.holder.get())
                    && liveQueueSlotMatches(
                        live.engine.get(),live.holder.get())==1
                    && holderStillHasOriginalSource(
                        live.holder.get(),activePeriodRead.readonlyCurrentSource);
                if(exactCurrentSourceRead) {
                    if(currentPeriodSourceProbe!=null) {
                        try {
                            currentPeriodSourceProbe.observe(
                                activePeriodRead.readonlyCurrentSource);
                        } catch(Throwable ignored) { }
                    }
                    Object creatorTrack=null,creatorAlbum=null;
                    boolean lateTuplePresent=exactLateSource!=null
                        && exactLateSource.track!=null && exactLateSource.album!=null
                        && exactLateSource.source==activePeriodRead.readonlyCurrentSource;
                    boolean lateTupleConflict=exactLateSource!=null
                        && exactLateSource.track!=null && exactLateSource.album!=null
                        && exactLateSource.source!=activePeriodRead.readonlyCurrentSource;
                    if(lateTuplePresent) {
                        creatorTrack=exactLateSource.track;
                        creatorAlbum=exactLateSource.album;
                    }
                    // If late Flow did not yield an Album on this same read,
                    // the observers may resolve it only from the exact current
                    // target source-batch generation. No latest/previous fallback.
                    if(!lateTupleConflict && currentCreatorReadProbe!=null) {
                        try {
                            currentCreatorReadProbe.observe(
                                creatorTrack,creatorAlbum,
                                activePeriodRead.readonlyCurrentSource,
                                activePeriodRead.scopedAlbumReason);
                        } catch(Throwable ignored) { }
                    }
                    if(!lateTupleConflict && activeOriginalTrackObserver!=null) {
                        try {
                            activeOriginalTrackObserver.observe(
                                creatorTrack,creatorAlbum,
                                activePeriodRead.readonlyCurrentSource);
                        } catch(Throwable ignored) { }
                    }
                    // BETA82 read-only direct Lo96→signed holder LR29[] route.
                    // Requires the exact target epoch and all current guards
                    // already met on THIS renderer read. EOS UNKNOWN stays so.
                    boolean directLo96CurrentNonEos=observeDirectLo96CurrentStream(
                        live.engine.get(),live.holder.get(),stream,
                        activePeriodRead.readonlyCurrentSource,
                        selectedWh6SameAtRead,endOfStream);
                    // Do not call a merely late source / unknown-EOS sample
                    // the selected #120 mode0 child. This callback is a
                    // subset of the existing original S08/current observer,
                    // not a new source selector. Re-read all active period /
                    // queue references after other observers may have run.
                    if(mode0StrictCurrentReadObserver!=null
                            && (periodAdapterStreamMatch || directLo96CurrentNonEos)
                            && selectedWh6SameAtRead
                            && exactLateSource!=null
                            && Boolean.FALSE.equals(endOfStream)
                            && originalResult==-4
                            && originalPeriodIdStillCurrent(
                                live.engine.get(),live.holder.get())
                            && liveQueueSlotMatches(
                                live.engine.get(),live.holder.get())==1
                            && holderStillHasOriginalSource(
                                live.holder.get(),exactLateSource.source)) {
                        try {
                            mode0StrictCurrentReadObserver.observe(
                                exactLateSource.track,exactLateSource.album,
                                exactLateSource.source);
                        } catch(Throwable ignored) { }
                    }
                }
                // NAV47 full same-callback identity: renderer's exact stream
                // is the adapter retained by this holder's active MediaPeriod,
                // its child stream exists, and the same period source resolves
                // to the current player source while the live slot is unchanged.
                if(periodAdapterStreamMatch && selectedWh6SameAtRead
                        && originalResult==-4 && Boolean.FALSE.equals(endOfStream)
                        && livePeriodSourceMatched>beforeSourceSame
                        && originalPeriodIdStillCurrent(live.engine.get(),live.holder.get())
                        && liveQueueSlotMatches(live.engine.get(),live.holder.get())==1) {
                    periodAdapterStartedNonEosSourceMatch=
                        inc(periodAdapterStartedNonEosSourceMatch);
                }
                // NAV43 narrow admission *witness*, NOT audio replacement:
                // source+late Flow and PlaybackInfo PeriodID must BOTH have
                // advanced on this exact original -4 renderer callback.
                if(originalResult==-4 && endOfStream==null
                        && (periodUnknownEosUidInts>beforeUidInts
                            || periodUnknownEosSame>beforeSameRef)) {
                    if(scopedLateFlowAlbumSame>beforeFlowSame
                            && livePeriodSourceMatched>beforeSourceSame) {
                        // Retest queue after source classification to reject
                        // playback / Next changes during this callback.
                        if(liveQueueSlotMatches(live.engine.get(),live.holder.get())==1) {
                            jointUnknownEosPeriodFlowSame=inc(jointUnknownEosPeriodFlowSame);
                            // BETA70 exact Track+Album+Source observation was
                            // already emitted from this same guarded read above.
                        } else jointUnknownEosPeriodSlotChanged=inc(jointUnknownEosPeriodSlotChanged);
                    } else jointUnknownEosPeriodNoFlow=inc(jointUnknownEosPeriodNoFlow);
                }
            } else if(fresh<0)queueSlotReadOther=inc(queueSlotReadOther);
            else queueSlotReadUnavailable=inc(queueSlotReadUnavailable);
            break;
        }
        // Correlate the exact comparator boolean outcome with this same
        // holder/renderer/attached-stream started-audio read. Do not label
        // TRUE as equality until the signed return semantics are independently
        // confirmed; both outcomes remain visible.
        for(ComparatorLink link:comparatorLinks) {
            if(link.holder.get()==matchedHolder && link.renderer.get()==renderer
                    && link.stream.get()==stream) {
                if(link.result) {
                    engineComparatorType1State2ReadTrue=
                        inc(engineComparatorType1State2ReadTrue);
                    if(originalResult==-4)
                        engineComparatorType1State2ReadTrueMinus4=
                            inc(engineComparatorType1State2ReadTrueMinus4);
                } else {
                    engineComparatorType1State2ReadFalse=
                        inc(engineComparatorType1State2ReadFalse);
                    if(originalResult==-4)
                        engineComparatorType1State2ReadFalseMinus4=
                            inc(engineComparatorType1State2ReadFalseMinus4);
                }
                break;
            }
        }
        if(originalResult==-4) {
            // Only the original buffer flag, after a strict same-reference
            // started audio renderer+holder+stream match. Null means unreadable.
            if(bufferEosAccessHook<=0 || endOfStream==null)
                engineAudioState2BufferUnavailable=inc(engineAudioState2BufferUnavailable);
            else if(endOfStream.booleanValue())engineAudioState2BufferEos=inc(engineAudioState2BufferEos);
            else engineAudioState2BufferNonEos=inc(engineAudioState2BufferNonEos);
        }
        switch(originalResult) {
            case -4:engineAudioState2Minus4=inc(engineAudioState2Minus4);break;
            case -5:engineAudioState2Minus5=inc(engineAudioState2Minus5);break;
            case -3:engineAudioState2Minus3=inc(engineAudioState2Minus3);break;
            default:engineAudioState2Other=inc(engineAudioState2Other);break;
        }
    }

    synchronized void onRendererTypeStateUnavailable(Object renderer,Object stream) {
        if(poisoned || typeStateAccessHook<=0 || renderer==null || stream==null)return;
        for(Link link:engineHolderLinks) {
            if(link.renderer.get()==renderer && link.holder.get()!=null
                    && link.stream.get()==stream) {
                engineTypeStateUnavailable=inc(engineTypeStateUnavailable);
                return;
            }
        }
    }

    synchronized void onDetach(Object renderer) {
        if(renderer==null)return;
        if(b103NextGeneration==earlySourceGeneration
                && b103NextRenderer!=null
                && b103NextRenderer.get()==renderer
                && !b103SawStartedNonEos) {
            b103NextDetachedBeforeStarted=inc(b103NextDetachedBeforeStarted);
            b103NextRenderer=null;b103NextStream=null;
            b103NextEngine=null;b103NextHolder=null;
        }
        removeRenderer(links,renderer);
        removeRenderer(unscopedLinks,renderer);
        removeRenderer(engineHolderLinks,renderer);
        removeLiveQueueRenderer(renderer);
        removeComparatorRenderer(renderer);
        detachCount=inc(detachCount);
    }

    private static int inc(int value) { return Math.min(MAX_COUNT,value+1); }
    private static String band(int value) {
        if(value==0)return "NONE";
        if(value==1)return "ONE";
        if(value<=8)return "FEW";
        return "MANY";
    }
    private static String registrationLine(String category,int status) {
        return "event=AUDIO_NATIVE_RENDERER_HOOK_STATUS;origin="+category
            +";error="+(status>0?"REGISTERED":status<0?"NO_HOOK":"NOT_SEEN")
            +";thread=OTHER";
    }
    private static String line(String category,int value) {
        return "event=AUDIO_NATIVE_RENDERER_SUMMARY;origin=" + category
            + ";error=" + band(value) + ";thread=OTHER";
    }

    synchronized String[] exportLines() {
        // Only fixed finite enums leave MAIN. No raw objects, names or audio.
        return new String[] {
            registrationLine("QUEUE_SCOPE",queueHook),
            registrationLine("STREAM_ATTACH",attachHook),
            registrationLine("SAMPLE_READ",readHook),
            registrationLine("STREAM_DETACH",detachHook),
            registrationLine("SECONDARY_CALLER",secondaryCallerHook),
            registrationLine("ENGINE_HOLDER_SCOPE",engineScopeHook),
            registrationLine("LIVE_QUEUE_SLOT_B",liveQueueSlotHook),
            registrationLine("PLAYER_PERIOD_AT_AUDIO_READ",currentPeriodAtReadHook),
            registrationLine("CURRENT_MEDIAITEM_SOURCE",selectedItemSourceHook),
            registrationLine("CURRENT_MEDIAITEM_LOGICAL_ID",selectedLogicalIdHook),
            registrationLine("TRACK_PLAYER_SOURCE_SCOPE",trackPlayerScopeHook),
            registrationLine("NATIVE_PLAYER_SOURCE_SETTER",nativeSourceSetterHook),
            registrationLine("LIVE_PERIOD_ORIGINAL_SOURCE",livePeriodSourceHook),
            registrationLine("PERIOD_STREAM_ADAPTER",periodStreamAdapterHook),
            registrationLine("HOLDER_SELECT_PHASE",holderSelectHook),
            registrationLine("NATIVE_PERIOD_ADAPTER",periodAdapterHook),
            registrationLine("NATIVE_PERIOD_FACTORY",periodFactoryHook),
            registrationLine("RENDERER_TYPE_STATE_ACCESS",typeStateAccessHook),
            registrationLine("BUFFER_EOS_ACCESS",bufferEosAccessHook),
            registrationLine("RENDERER_COMPARATOR",rendererComparatorHook),
            line("BASE_READ_SAMPLED",totalReadObservations),
            line("BASE_READ_ATTACH_LIMITED",baseReadAttachLimited),
            line("BASE_READ_SESSION_LIMITED",baseReadSessionLimited),
            line("BASE_READ_POISONED",baseReadPoisoned),
            line("LATE_READ_SAMPLED",lateReadObservations),
            line("LATE_READ_WINDOWS",lateReadWindows),
            line("LATE_READ_SESSION_LIMITED",lateReadSessionLimited),
            line("RENDERER_COMPARATOR_TRUE",rendererComparatorTrue),
            line("RENDERER_COMPARATOR_FALSE",rendererComparatorFalse),
            line("RENDERER_COMPARATOR_UNAVAILABLE",rendererComparatorUnavailable),
            line("COMPARATOR_AT_CALL_ENGINE_MATCH",comparatorAtEngineMatch),
            line("COMPARATOR_AT_CALL_ENGINE_OTHER",comparatorAtEngineOther),
            line("COMPARATOR_AT_CALL_NO_ENGINE",comparatorAtNoEngine),
            line("COMPARATOR_AT_CALL_ATTACHED_STREAM",comparatorAtAttachedStream),
            line("COMPARATOR_AT_CALL_NO_ATTACHED_STREAM",comparatorAtNoAttachedStream),
            line("COMPARATOR_CLEARED_ATTACH_SAME_TRIO",comparatorClearedAttachSameTrio),
            line("COMPARATOR_CLEARED_ATTACH_DIFFERENT_STREAM",
                comparatorClearedAttachDifferentStream),
            line("COMPARATOR_CLEARED_ATTACH_DIFFERENT_HOLDER",
                comparatorClearedAttachDifferentHolder),
            line("COMPARATOR_CLEARED_ATTACH_UNSCOPED",comparatorClearedAttachUnscoped),
            line("ENGINE_COMPARATOR_TYPE1_STATE2_READ_RESULT_TRUE",engineComparatorType1State2ReadTrue),
            line("ENGINE_COMPARATOR_TYPE1_STATE2_READ_RESULT_FALSE",engineComparatorType1State2ReadFalse),
            line("ENGINE_COMPARATOR_TYPE1_STATE2_READ_RESULT_TRUE_MINUS4",engineComparatorType1State2ReadTrueMinus4),
            line("ENGINE_COMPARATOR_TYPE1_STATE2_READ_RESULT_FALSE_MINUS4",engineComparatorType1State2ReadFalseMinus4),
            line("QUEUE_SCOPE_ENTER",scopeEnters),
            line("SECONDARY_CALLER_ENTER",secondaryCallerEnters),
            line("ENGINE_HOLDER_SCOPE_ENTER",engineEnters),
            line("ENGINE_HOLDER_STREAM_ARRAY_MATCH",engineHolderStreamMatch),
            line("ENGINE_HOLDER_STREAM_ARRAY_DIFFERENT",engineHolderStreamDifferent),
            line("ENGINE_HOLDER_STREAM_ARRAY_UNAVAILABLE",engineHolderArrayUnavailable),
            line("LIVE_QUEUE_SLOT_B_ATTACH_MATCH",queueSlotAttachSame),
            line("LIVE_QUEUE_SLOT_B_ATTACH_OTHER",queueSlotAttachOther),
            line("LIVE_QUEUE_SLOT_B_ATTACH_UNAVAILABLE",queueSlotAttachUnavailable),
            line("LIVE_QUEUE_SLOT_B_TYPE1_STATE2_READ_MATCH",queueSlotReadSame),
            line("LIVE_QUEUE_SLOT_B_TYPE1_STATE2_READ_OTHER",queueSlotReadOther),
            line("LIVE_QUEUE_SLOT_B_TYPE1_STATE2_READ_UNAVAILABLE",queueSlotReadUnavailable),
            line("LIVE_QUEUE_SLOT_B_TYPE1_STATE2_READ_MINUS4",queueSlotReadMinus4),
            line("LIVE_QUEUE_SLOT_B_TYPE1_NOT2_READ_MATCH",queueSlotReadNotStartedSame),
            line("LIVE_QUEUE_SLOT_B_TYPE1_NOT2_READ_OTHER",queueSlotReadNotStartedOther),
            line("LIVE_QUEUE_SLOT_B_TYPE1_NOT2_READ_UNAVAILABLE",queueSlotReadNotStartedUnavailable),
            line("LIVE_QUEUE_SLOT_B_TYPE1_NOT2_PERIOD_ID_SAME",queueSlotReadNotStartedPeriodIdSame),
            line("LIVE_QUEUE_SLOT_B_TYPE1_NOT2_PERIOD_ID_OTHER",queueSlotReadNotStartedPeriodIdOther),
            line("LIVE_QUEUE_SLOT_B_TYPE1_NOT2_PERIOD_ID_UNAVAILABLE",queueSlotReadNotStartedPeriodIdUnavailable),
            line("PLAYER_PERIOD_AT_READ_SAME_REFERENCE",currentPeriodSameReferenceAtRead),
            line("PLAYER_PERIOD_AT_READ_UID_AND_INDEX_MATCH",currentPeriodUidAndIntsAtRead),
            line("PLAYER_PERIOD_AT_READ_UID_ONLY",currentPeriodUidOnlyAtRead),
            line("PLAYER_PERIOD_AT_READ_DIFFERENT",currentPeriodDifferentAtRead),
            line("PLAYER_PERIOD_AT_READ_UNAVAILABLE",currentPeriodUnavailableAtRead),
            line("PLAYER_PERIOD_EOS_UNKNOWN_SAME_REF",periodUnknownEosSame),
            line("PLAYER_PERIOD_EOS_UNKNOWN_UID_INTS",periodUnknownEosUidInts),
            line("PLAYER_PERIOD_EOS_UNKNOWN_UID_ONLY",periodUnknownEosUidOnly),
            line("PLAYER_PERIOD_EOS_UNKNOWN_DIFFERENT",periodUnknownEosDifferent),
            line("PLAYER_PERIOD_EOS_UNKNOWN_UNAVAILABLE",periodUnknownEosUnavailable),
            line("PLAYER_PERIOD_EOS_UNKNOWN_LATE_FLOW_SAME_CALLBACK",jointUnknownEosPeriodFlowSame),
            line("PLAYER_PERIOD_EOS_UNKNOWN_LATE_FLOW_NO_LINK",jointUnknownEosPeriodNoFlow),
            line("PLAYER_PERIOD_EOS_UNKNOWN_LATE_FLOW_SLOT_CHANGED",jointUnknownEosPeriodSlotChanged),
            line("PLAYER_MEDIAITEM_SOURCE_SAME_CALLBACK_SAME_REF",selectedItemSame),
            line("PLAYER_MEDIAITEM_SOURCE_SAME_CALLBACK_DIFFERENT",selectedItemDifferent),
            line("PLAYER_MEDIAITEM_SOURCE_SAME_CALLBACK_UNAVAILABLE",selectedItemUnavailable),
            line("PLAYER_MEDIAITEM_SOURCE_SAME_CALLBACK_SLOT_CHANGED",selectedItemSlotChanged),
            line("PLAYER_MEDIAITEM_NONEMPTY_ID_SAME_CALLBACK_MATCH",selectedLogicalIdMatch),
            line("PLAYER_MEDIAITEM_NONEMPTY_ID_SAME_CALLBACK_DIFFERENT",selectedLogicalIdDifferent),
            line("PLAYER_MEDIAITEM_NONEMPTY_ID_SAME_CALLBACK_BLANK",selectedLogicalIdBlank),
            line("PLAYER_MEDIAITEM_ID_BLANK_SELECTED_ONLY",selectedLogicalIdSelectedBlankOnly),
            line("PLAYER_MEDIAITEM_ID_BLANK_SOURCE_ONLY",selectedLogicalIdSourceBlankOnly),
            line("PLAYER_MEDIAITEM_ID_BLANK_BOTH",selectedLogicalIdBothBlank),
            line("PLAYER_MEDIAITEM_NONEMPTY_ID_SAME_CALLBACK_UNAVAILABLE",selectedLogicalIdUnavailable),
            line("TRACK_PLAYER_SOURCE_SCOPE_ENTER",trackPlayerScopeEnter),
            line("TRACK_PLAYER_SOURCE_SAME_SCOPE",playerSourceSameScope),
            line("TRACK_PLAYER_SOURCE_UNSCOPED",playerSourceUnscoped),
            line("TRACK_PLAYER_SOURCE_CONFLICT",playerSourceConflict),
            line("LIVE_PERIOD_ORIGINAL_SOURCE_RESOLVED",livePeriodResolved),
            line("LIVE_PERIOD_ORIGINAL_SOURCE_UNAVAILABLE",livePeriodUnavailable),
            line("NATIVE_PERIOD_ADAPTER_SCOPE_ENTER",periodAdapterScopeEnter),
            line("NATIVE_PERIOD_FACTORY_IN_SCOPE",periodFactoryInScope),
            line("NATIVE_PERIOD_FACTORY_CONFLICT",periodFactoryConflict),
            line("NATIVE_PERIOD_ADAPTER_LINK_CREATED",periodAdapterLinkCreated),
            line("LIVE_PERIOD_HOLDER_WRAPPER_MISSING",livePeriodHolderMissing),
            line("LIVE_PERIOD_HOLDER_WRAPPER_NULL_AT_READ",livePeriodHolderNull),
            line("LIVE_PERIOD_HOLDER_WRAPPER_OTHER_AT_READ",livePeriodHolderOther),
            line("HOLDER_OTHER_WH6_SELECT_ENTER",otherSelectEnterPeriod),
            line("HOLDER_OTHER_WH6_SELECT_EXIT",otherSelectExitPeriod),
            line("HOLDER_OTHER_WH6_ATTACH",otherAttachPeriod),
            line("HOLDER_OTHER_WH6_AT_READ",otherReadPeriod),
            line("HOLDER_OTHER_NON_WH6_AT_READ",otherReadNotPeriod),
            line("HOLDER_OTHER_LO96_AT_READ",otherReadLo96),
            line("HOLDER_OTHER_UP1_NAME_DIFFERENT_LOADER_AT_READ",otherReadSameNameDifferentLoader),
            line("HOLDER_OTHER_SELECT_SAME_AT_READ",otherSelectReadSame),
            line("HOLDER_OTHER_SELECT_DIFFERENT_AT_READ",otherSelectReadDifferent),
            line("HOLDER_OTHER_SELECT_WEAK_LOST_AT_READ",otherSelectReadWeakLost),
            line("HOLDER_OTHER_SELECT_NO_HISTORY_AT_READ",otherSelectReadNoHistory),
            line("HOLDER_OTHER_ATTACH_SAME_AT_READ",otherAttachReadSame),
            line("HOLDER_OTHER_ATTACH_DIFFERENT_AT_READ",otherAttachReadDifferent),
            line("HOLDER_OTHER_ATTACH_WEAK_LOST_AT_READ",otherAttachReadWeakLost),
            line("HOLDER_OTHER_ATTACH_NO_HISTORY_AT_READ",otherAttachReadNoHistory),
            line("HOLDER_SELECT_ENTER_EXACT",selectEnterExact),
            line("HOLDER_SELECT_ENTER_NULL",selectEnterNull),
            line("HOLDER_SELECT_ENTER_OTHER",selectEnterOther),
            line("HOLDER_SELECT_ENTER_FAILED",selectEnterFail),
            line("HOLDER_SELECT_EXIT_EXACT",selectExitExact),
            line("HOLDER_SELECT_EXIT_NULL",selectExitNull),
            line("HOLDER_SELECT_EXIT_OTHER",selectExitOther),
            line("HOLDER_SELECT_EXIT_FAILED",selectExitFail),
            line("HOLDER_ATTACH_EXACT",attachPeriodExact),
            line("HOLDER_ATTACH_NULL",attachPeriodNull),
            line("HOLDER_ATTACH_OTHER",attachPeriodOther),
            line("HOLDER_ATTACH_FAILED",attachPeriodFail),
            line("LIVE_HOLDER_PRIOR_SELECT_EXACT_CLEARED",priorSelectedExactCleared),
            line("LIVE_HOLDER_PRIOR_SELECT_EXACT_PRESENT",priorSelectedExactPresent),
            line("LIVE_HOLDER_PRIOR_SELECT_WEAK_LOST",priorSelectedWeakLost),
            line("LIVE_PERIOD_WRAPPED_PERIOD_MISSING",livePeriodWrappedMissing),
            line("LIVE_PERIOD_WRAPPED_NON_LO96",livePeriodNonLo96),
            line("LIVE_PERIOD_DIRECT_LO96",livePeriodDirectLo96),
            line("LIVE_PERIOD_DIRECT_HOLDER_LO96_SOURCE_PRESENT",directHolderSourcePresent),
            line("LIVE_PERIOD_DIRECT_HOLDER_LO96_SOURCE_NULL",directHolderSourceNull),
            line("LIVE_PERIOD_ADAPTER_MAPPED",periodAdapterMapped),
            line("LIVE_PERIOD_ADAPTER_UNMAPPED",periodAdapterUnmapped),
            line("LIVE_PERIOD_SOURCE_NULL",livePeriodSourceNull),
            line("LIVE_PERIOD_REFLECTION_FAILED",livePeriodReflectionFailed),
            line("LIVE_PERIOD_TRACK_WRAPPER_SOURCE_MATCH",livePeriodSourceMatched),
            line("LIVE_RENDERER_ALT_SOURCE_READ_SAME",liveRendererAlternateSourceReadSame),
            line("LIVE_RENDERER_ALT_SOURCE_READ_SAME_CURRENT_PERIOD",liveRendererAlternateSourceReadSameCurrentPeriod),
            line("LIVE_RENDERER_ALT_SOURCE_READ_SAME_CURRENT_PERIOD_NON_EOS",liveRendererAlternateSourceReadSameCurrentPeriodNonEos),
            line("LIVE_RENDERER_ALT_SOURCE_READ_SAME_CURRENT_PERIOD_EOS_UNKNOWN",liveRendererAlternateSourceReadSameCurrentPeriodEosUnknown),
            line("LIVE_RENDERER_ALT_SOURCE_READ_SAME_NO_PERIOD_ID",liveRendererAlternateSourceReadSameNoPeriodId),
            line("LIVE_RENDERER_ALT_SOURCE_ARMED_NO_READ_CURRENT_PERIOD",liveRendererAlternateSourceArmedNoReadCurrentPeriod),
            line("LIVE_RENDERER_ALT_SOURCE_ARMED_NO_READ_NO_PERIOD_ID",liveRendererAlternateSourceArmedNoReadNoPeriodId),
            line("LIVE_RENDERER_ALT_SOURCE_DIFFERENT_CURRENT_PERIOD",liveRendererAlternateSourceDifferentCurrentPeriod),
            line("LIVE_RENDERER_ALT_SOURCE_DIFFERENT_NO_PERIOD_ID",liveRendererAlternateSourceDifferentNoPeriodId),
            line("LIVE_RENDERER_ALT_SOURCE_NO_ROUTE_CURRENT_PERIOD",liveRendererAlternateSourceNoRouteCurrentPeriod),
            line("LIVE_RENDERER_ALT_SOURCE_NO_ROUTE_NO_PERIOD_ID",liveRendererAlternateSourceNoRouteNoPeriodId),
            line("LIVE_RENDERER_ALT_SOURCE_DATASOURCE_UNRESOLVED_CURRENT_PERIOD",liveRendererAlternateSourceDataSourceUnresolvedCurrentPeriod),
            line("LIVE_RENDERER_ALT_SOURCE_DATASOURCE_UNRESOLVED_NO_PERIOD_ID",liveRendererAlternateSourceDataSourceUnresolvedNoPeriodId),
            line("LIVE_RENDERER_ALT_SOURCE_SLOT_OR_PERIOD_CHANGED",liveRendererAlternateSourceSlotOrPeriodChanged),
            line("LIVE_RENDERER_ALT_SOURCE_EVIDENCE_ERROR",liveRendererAlternateSourceEvidenceError),
            line("B99_ALT_READ_PROBES",b99ProbeSamples),
            line("B99_ALT_READ_NO_CURRENT_SLOT",b99NoCurrentSlot),
            line("B99_ALT_READ_AMBIGUOUS_SLOT",b99AmbiguousSlot),
            line("B99_ALT_READ_CURRENT_PERIOD_MISSING",b99PeriodMissing),
            line("B99_ALT_READ_SELECTED_PERIOD_MISSING",b99SelectedPeriodMissing),
            line("B99_ALT_READ_SOURCE_UNLINKED",b99SourceUnlinked),
            line("B99_ALT_READ_DATASOURCE_UNRESOLVED",b99DataSourceUnresolved),
            line("B99_ALT_READ_SAME_CURRENT_DATASOURCE",b99SameCurrentDataSource),
            line("B99_ALT_READ_DIFFERENT_CURRENT_DATASOURCE",b99DifferentCurrentDataSource),
            line("B99_ALT_READ_SLOT_OR_PERIOD_CHANGED",b99SlotOrPeriodChanged),
            line("B99_ALT_READ_PROBE_UNAVAILABLE",b99ProbeUnavailable),
            line("B100_NO_SLOT_NO_ATTACH_HISTORY",b100NoSlotNoAttachHistory),
            line("B100_NO_SLOT_UNMATCHED_ATTACH_HISTORY",b100NoSlotUnmatchedAttachHistory),
            line("B100_NO_SLOT_OWNER_ENGINE_UNLINKED",b100NoSlotOwnerEngineUnlinked),
            line("B100_NO_SLOT_OWNER_SLOT_MISSING",b100NoSlotOwnerSlotMissing),
            line("B100_NO_SLOT_OWNER_PERIOD_OTHER",b100NoSlotOwnerPeriodOther),
            line("B100_NO_SLOT_OWNER_SOURCE_UNRESOLVED",b100NoSlotOwnerSourceUnresolved),
            line("B100_NO_SLOT_OWNER_SOURCE_OTHER",b100NoSlotOwnerSourceOther),
            line("B100_NO_SLOT_OWNER_DATASOURCE_UNRESOLVED",b100NoSlotOwnerDataSourceUnresolved),
            line("B100_NO_SLOT_OWNER_ALT_DATASOURCE_SAME",b100NoSlotOwnerAltDataSourceSame),
            line("B100_NO_SLOT_OWNER_ALT_DATASOURCE_OTHER",b100NoSlotOwnerAltDataSourceOther),
            line("B100_NO_SLOT_OWNER_SLOT_CHANGED",b100NoSlotOwnerSlotChanged),
            line("B101_ALT_OWNER_STREAMS_PRESENT",b101AltOwnerStreamsPresent),
            line("B101_ALT_OWNER_STREAMS_EMPTY",b101AltOwnerStreamsEmpty),
            line("B101_ALT_OWNER_STREAMS_UNAVAILABLE",b101AltOwnerStreamsUnavailable),
            line("B101_ALT_OWNER_STREAMS_CHANGED",b101AltOwnerStreamsChanged),
            line("B101_NEXT_SETTER_AFTER_ALT_ATTEMPT",b101NextSetterAfterAltAttempt),
            line("B101_NEXT_SETTER_TRACK_ALBUM_SAME",b101NextSetterTrackAlbumSame),
            line("B101_NEXT_SETTER_TRACK_ALBUM_OTHER",b101NextSetterTrackAlbumOther),
            line("B101_NEXT_SETTER_TRACK_ALBUM_UNAVAILABLE",b101NextSetterTrackAlbumUnavailable),
            line("B101_NEXT_SETTER_SOURCE_SAME",b101NextSetterSourceSame),
            line("B101_NEXT_SETTER_SOURCE_OTHER",b101NextSetterSourceOther),
            line("B101_NEXT_SETTER_OLD_SLOT_CURRENT",b101NextSetterOldSlotCurrent),
            line("B101_NEXT_SETTER_OLD_SLOT_OTHER",b101NextSetterOldSlotOther),
            line("B101_NEXT_SETTER_OLD_SLOT_UNAVAILABLE",b101NextSetterOldSlotUnavailable),
            line("B101_NEXT_SETTER_COMMITTED",b101NextSetterCommitted),
            line("B101_NEXT_SETTER_REJECTED",b101NextSetterRejected),
            line("B102_FOLLOWUP_ATTACH_NEXT_SOURCE",b102FollowupAttachNextSource),
            line("B102_FOLLOWUP_ATTACH_OLD_ALT_SOURCE",b102FollowupAttachOldAltSource),
            line("B102_FOLLOWUP_ATTACH_OTHER_SOURCE",b102FollowupAttachOtherSource),
            line("B102_FOLLOWUP_ATTACH_UNAVAILABLE",b102FollowupAttachUnavailable),
            line("B102_FOLLOWUP_STARTED_NON_EOS_NEXT_SOURCE",b102FollowupStartedNonEosNextSource),
            line("B102_FOLLOWUP_STARTED_NON_EOS_OLD_ALT_SOURCE",b102FollowupStartedNonEosOldAltSource),
            line("B102_FOLLOWUP_STARTED_NON_EOS_OTHER_SOURCE",b102FollowupStartedNonEosOtherSource),
            line("B102_FOLLOWUP_STARTED_NON_EOS_UNAVAILABLE",b102FollowupStartedNonEosUnavailable),
            line("B103_POST_SETTER_AUDIO_CALLBACKS",b103PostSetterAudioCallbacks),
            line("B103_POST_SETTER_OTHER_RENDERER",b103PostSetterOtherRenderer),
            line("B103_NEXT_EXACT_STREAM_CALLBACKS",b103NextExactStreamCallbacks),
            line("B103_NEXT_NOT_STARTED",b103NextNotStarted),
            line("B103_NEXT_STARTED_NO_SAMPLE",b103NextStartedNoSample),
            line("B103_NEXT_STARTED_EOS_UNKNOWN",b103NextStartedEosUnknown),
            line("B103_NEXT_STARTED_EOS_TRUE",b103NextStartedEosTrue),
            line("B103_NEXT_STARTED_NON_EOS",b103NextStartedNonEos),
            line("B103_NEXT_CURRENT_SLOT",b103NextCurrentSlot),
            line("B103_NEXT_SLOT_OR_PERIOD_OTHER",b103NextSlotOrPeriodOther),
            line("B103_NEXT_SLOT_OR_PERIOD_UNAVAILABLE",b103NextSlotOrPeriodUnavailable),
            line("B103_NEXT_DETACHED_BEFORE_STARTED",b103NextDetachedBeforeStarted),
            line("B103_NEXT_REATTACHED_DIFFERENT",b103NextReattachedDifferent),
            line("B103_NEXT_SUPERSEDED_BEFORE_STARTED",b103NextSupersededBeforeStarted),
            line("B104_NEXT_STATE_0",b104NextState0),
            line("B104_NEXT_STATE_1",b104NextState1),
            line("B104_NEXT_STATE_OTHER",b104NextStateOther),
            line("B104_NEXT_PRESTART_MINUS3",b104NextPrestartMinus3),
            line("B104_NEXT_PRESTART_MINUS5",b104NextPrestartMinus5),
            line("B104_NEXT_PRESTART_MINUS4_NON_EOS",b104NextPrestartMinus4NonEos),
            line("B104_NEXT_PRESTART_MINUS4_EOS",b104NextPrestartMinus4Eos),
            line("B104_NEXT_PRESTART_MINUS4_UNKNOWN",b104NextPrestartMinus4Unknown),
            line("B104_NEXT_PRESTART_OTHER_RESULT",b104NextPrestartOtherResult),
            line("B104_NEXT_PRESTART_CURRENT_SLOT",b104NextPrestartCurrentSlot),
            line("B104_NEXT_PRESTART_OTHER_SLOT",b104NextPrestartOtherSlot),
            line("B104_NEXT_PRESTART_SLOT_UNAVAILABLE",b104NextPrestartSlotUnavailable),
            line("B104_NEXT_PRESTART_SOURCE_NEXT",b104NextPrestartSourceNext),
            line("B104_NEXT_PRESTART_SOURCE_OLD_ALT",b104NextPrestartSourceOldAlt),
            line("B104_NEXT_PRESTART_SOURCE_OTHER",b104NextPrestartSourceOther),
            line("B104_NEXT_PRESTART_SOURCE_UNAVAILABLE",b104NextPrestartSourceUnavailable),
            line("B98_PRESTART_MINUS3_ALT_READ_SAME_CURRENT",prestartMinus3AltReadSameCurrentPeriod),
            line("B98_PRESTART_MINUS3_ALT_ARMED_CURRENT",prestartMinus3AltArmedCurrentPeriod),
            line("B98_PRESTART_MINUS3_ALT_DIFFERENT_CURRENT",prestartMinus3AltDifferentCurrentPeriod),
            line("B98_PRESTART_MINUS3_ALT_NO_ROUTE_CURRENT",prestartMinus3AltNoRouteCurrentPeriod),
            line("B98_PRESTART_MINUS3_ALT_DATASOURCE_UNRESOLVED",prestartMinus3AltDataSourceUnresolved),
            line("B98_PRESTART_MINUS3_ALT_STATUS_ERROR",prestartMinus3AltStatusError),
            line("B98_PRESTART_MINUS3_ALT_NOT_CURRENT_PERIOD",prestartMinus3AltNotCurrentPeriod),
            line("B98_PRESTART_MINUS3_ALT_SLOT_OR_SOURCE_CHANGED",prestartMinus3AltSlotOrSourceChanged),
            line("B98_PRESTART_MINUS3_ALT_SOURCE_UNLINKED",prestartMinus3AltSourceUnlinked),
            line("B98_PRESTART_MINUS3_ALT_PERIOD_NOT_SELECTED",prestartMinus3AltPeriodNotSelected),
            line("LIVE_PERIOD_SCOPED_WRAPPER_FLOW_ALBUM_MATCH",scopedAlbumMatch),
            line("LIVE_PERIOD_SCOPED_WRAPPER_FLOW_ALBUM_NO_LINK",scopedAlbumNoLink),
            line("LIVE_PERIOD_SCOPED_ALBUM_NO_LINK_WRAPPER_ABSENT",scopedReasonWrapperAbsent),
            line("LIVE_PERIOD_SCOPED_TCA_BIRTH_NOT_IN_WINDOW",scopedBirthNotInWindow),
            line("LIVE_PERIOD_SCOPED_TCA_BIRTH_NO_TRACK_SCOPE",scopedBirthNoTrackScope),
            line("LIVE_PERIOD_SCOPED_TCA_BIRTH_TRACK_NOT_IN_FLOW",scopedBirthTrackNotInFlow),
            line("LIVE_PERIOD_SCOPED_TCA_BIRTH_FLOW_NO_ALBUM",scopedBirthFlowNoAlbum),
            line("LIVE_PERIOD_SCOPED_TCA_BIRTH_FLOW_ALBUM_LINK_MISSING",scopedBirthFlowAlbumButLinkMissing),
            line("LIVE_PERIOD_SCOPED_TCA_BIRTH_FLOW_ALBUM_SAME",scopedCreatorBirthFlowAlbumSame),
            line("LIVE_PERIOD_SCOPED_TCA_BIRTH_FLOW_ALBUM_TRACK_REUSED",scopedCreatorBirthFlowAlbumTrackReused),
            line("LIVE_PERIOD_SCOPED_TCA_BIRTH_DUPLICATE_AMBIGUOUS",scopedBirthAmbiguous),
            line("LIVE_PERIOD_SCOPED_TCA_LATE_FLOW_ALBUM_SAME",scopedLateFlowAlbumSame),
            line("LIVE_PERIOD_SCOPED_TCA_LATE_FLOW_ALBUM_MISSING",scopedLateFlowAlbumMissing),
            line("LIVE_PERIOD_SCOPED_TCA_LATE_FLOW_ALBUM_DIFFERENT",scopedLateFlowAlbumDifferent),
            line("LIVE_PERIOD_SCOPED_TCA_LATE_FLOW_REFERENCE_LOST",scopedLateFlowReferenceLost),
            line("LIVE_PERIOD_SCOPED_ALBUM_NO_LINK_WRAPPER_AMBIGUOUS",scopedReasonWrapperAmbiguous),
            line("LIVE_PERIOD_SCOPED_ALBUM_NO_LINK_TRACK_WEAK_LOST",scopedReasonTrackWeakLost),
            line("LIVE_PERIOD_SCOPED_ALBUM_NO_LINK_ALBUM_UNSET",scopedReasonAlbumUnset),
            line("LIVE_PERIOD_SCOPED_ALBUM_NO_LINK_ALBUM_WEAK_LOST",scopedReasonAlbumWeakLost),
            line("LIVE_PERIOD_SCOPED_ALBUM_NO_LINK_FLOW_MISSING",scopedReasonFlowMissing),
            line("LIVE_PERIOD_SCOPED_ALBUM_NO_LINK_TRACK_ALBUM_MISSING",scopedReasonTrackAlbumMissing),
            line("LIVE_PERIOD_SCOPED_ALBUM_NO_LINK_UNKNOWN",scopedReasonUnknown),
            line("LIVE_PERIOD_SCOPED_WRAPPER_FLOW_ALBUM_CONFLICT",scopedAlbumConflict),
            line("LIVE_PERIOD_TRACK_WRAPPER_SOURCE_OTHER",livePeriodSourceDifferent),
            line("LIVE_PERIOD_TRACK_WRAPPER_SOURCE_NO_LINK",livePeriodSourceNoLink),
            line("PERIOD_ADAPTER_RENDERER_STREAM_MATCH",periodAdapterRendererStreamMatch),
            line("PERIOD_ADAPTER_RENDERER_STREAM_DIFFERENT",periodAdapterRendererStreamDifferent),
            line("PERIOD_ADAPTER_RENDERER_STREAM_UNAVAILABLE",periodAdapterRendererStreamUnavailable),
            line("DIRECT_LO96_TARGET_STREAM_EOS_UNKNOWN",directLo96CurrentStreamEosUnknown),
            line("DIRECT_LO96_TARGET_STREAM_NON_EOS",directLo96CurrentStreamNonEos),
            line("DIRECT_LO96_TARGET_STREAM_DIFFERENT",directLo96CurrentStreamDifferent),
            line("DIRECT_LO96_TARGET_STREAM_UNAVAILABLE",directLo96CurrentStreamUnavailable),
            line("DIRECT_LO96_TARGET_STREAM_NOT_SELECTED",directLo96CurrentStreamNotSelected),
            line("DIRECT_LO96_TARGET_STREAM_NOT_ATTESTED",directLo96CurrentStreamNotTarget),
            line("PERIOD_ADAPTER_CHILD_STREAM_PRESENT",periodAdapterChildStreamPresent),
            line("PERIOD_ADAPTER_CHILD_STREAM_MISSING",periodAdapterChildStreamMissing),
            line("PERIOD_ADAPTER_STARTED_NON_EOS_SOURCE_MATCH",periodAdapterStartedNonEosSourceMatch),
            line("ENGINE_HOLDER_READ_RETURN_MINUS4",engineReadMinus4),
            line("ENGINE_HOLDER_READ_RETURN_MINUS5",engineReadMinus5),
            line("ENGINE_HOLDER_READ_RETURN_MINUS3",engineReadMinus3),
            line("ENGINE_HOLDER_READ_RETURN_OTHER",engineReadOther),
            line("ENGINE_HOLDER_RENDERER_TYPE1",engineRendererType1),
            line("ENGINE_HOLDER_RENDERER_TYPE_OTHER",engineRendererTypeOther),
            line("ENGINE_HOLDER_TYPE1_STATE2",engineType1State2),
            line("ENGINE_HOLDER_TYPE1_STATE_NOT2",engineType1StateOther),
            line("ENGINE_HOLDER_TYPE_STATE_UNAVAILABLE",engineTypeStateUnavailable),
            line("ENGINE_AUDIO_TYPE1_STATE2_RETURN_MINUS4",engineAudioState2Minus4),
            line("ENGINE_AUDIO_TYPE1_STATE2_RETURN_MINUS5",engineAudioState2Minus5),
            line("ENGINE_AUDIO_TYPE1_STATE2_RETURN_MINUS3",engineAudioState2Minus3),
            line("ENGINE_AUDIO_TYPE1_STATE2_RETURN_OTHER",engineAudioState2Other),
            line("ENGINE_AUDIO_TYPE1_STATE2_BUFFER_NON_EOS",engineAudioState2BufferNonEos),
            line("ENGINE_AUDIO_TYPE1_STATE2_BUFFER_EOS",engineAudioState2BufferEos),
            line("ENGINE_AUDIO_TYPE1_STATE2_BUFFER_UNAVAILABLE",engineAudioState2BufferUnavailable),
            line("SECONDARY_CALLER_STREAM_MATCH",secondaryCallerStreamMatches),
            line("SECONDARY_CALLER_STREAM_DIFFERENT",secondaryCallerStreamDiffers),
            line("UNSCOPED_ATTACH_SECONDARY_MATCH",unscopedSecondaryMatches),
            line("UNSCOPED_ATTACH_SECONDARY_DIFFERENT",unscopedSecondaryDiffers),
            line("UNSCOPED_ATTACH_OUTSIDE_SECONDARY",unscopedOutsideSecondary),
            line("QUEUED_HOLDER_ATTACHED",pairedAttaches),
            line("UNSCOPED_ATTACH",unknownAttaches),
            line("STREAM_REATTACH_TRANSITION",attachConflicts),
            line("ATTACHED_STREAM_READ_MATCH",readSame),
            line("ATTACHED_STREAM_READ_DIFFERENT",readDifferent),
            line("UNSCOPED_ATTACHED_STREAM_READ_MATCH",unscopedReadSame),
            line("UNSCOPED_ATTACHED_STREAM_READ_DIFFERENT",unscopedReadDifferent),
            line("READ_NO_MATCHED_ATTACHMENT",readUnknown),
            line("STREAM_ALIASED_READ_RETURN_MINUS4",returnMinus4),
            line("STREAM_ALIASED_READ_RETURN_MINUS5",returnMinus5),
            line("STREAM_ALIASED_READ_RETURN_MINUS3",returnMinus3),
            line("STREAM_ALIASED_READ_RETURN_OTHER",returnOther),
            line("READ_RETURN_LINK_LOST",returnUnlinked),
            line("QUEUE_SCOPED_READ_RETURN_MINUS4",strongMinus4),
            line("QUEUE_SCOPED_READ_RETURN_MINUS5",strongMinus5),
            line("QUEUE_SCOPED_READ_RETURN_MINUS3",strongMinus3),
            line("QUEUE_SCOPED_READ_RETURN_OTHER",strongOther),
            line("UNSCOPED_READ_RETURN_MINUS4",weakMinus4),
            line("UNSCOPED_READ_RETURN_MINUS5",weakMinus5),
            line("UNSCOPED_READ_RETURN_MINUS3",weakMinus3),
            line("UNSCOPED_READ_RETURN_OTHER",weakOther),
            line("RENDERER_DETACHED",detachCount),
            "event=AUDIO_NATIVE_RENDERER_SUMMARY;origin=IDENTITY_STATUS;error="
              + (poisoned ? "INVALID" : "STRUCTURAL_ONLY") + ";thread=OTHER",
            line("FIRST_OPEN_SETTER_CHECK",freshSetterChecks),
            line("FIRST_OPEN_SETTER_POISONED",freshSetterPoisoned),
            line("FIRST_OPEN_SETTER_IN_FLIGHT",freshSetterInFlight),
            line("FIRST_OPEN_SETTER_NO_LINEAGE",freshSetterNoLineage),
            line("FIRST_OPEN_SETTER_GENERATION_MISMATCH",freshSetterGenerationMismatch),
            line("FIRST_OPEN_SETTER_NULL_INPUT",freshSetterNullInput),
            line("FIRST_OPEN_SETTER_WRAPPER_MISMATCH",freshSetterWrapperMismatch),
            line("FIRST_OPEN_SETTER_TRACK_MISMATCH",freshSetterTrackMismatch),
            line("FIRST_OPEN_SETTER_ALBUM_MISMATCH",freshSetterAlbumMismatch),
            line("FIRST_OPEN_SETTER_SOURCE_LOST",freshSetterSourceLost),
            line("FIRST_OPEN_SETTER_SOURCE_PROOF_REJECTED",freshSetterSourceProofRejected),
            line("FIRST_OPEN_SETTER_ACCEPTED",freshSetterAccepted)
        };
    }
}
