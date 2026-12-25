package pro.celikom.a1exitwitness;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.function.LongSupplier;
import pro.celikom.yandex.nativehooklab.NativeGrantContract;

/**
 * BETA57 read-only, bounded eight-stage source-first diagnostic.
 *
 * Only the owner-selected publisher ID for "Как в 2010" is reportable.
 * Earlier signed publisher setter, descriptor, factory, child and renderer
 * witnesses are reused; this adds NO player, hooks, seek, audio reads or
 * source mutation. A Stage SEEN is never promoted to SAME_SELECTION without
 * the identical publisher Track + original Player source Java references.
 * Multiple live frames sharing one Track are AMBIGUOUS, never "latest wins".
 */
final class NativeSourceBatchTrace {
    static final String TARGET_PUBLISHER_TRACK_ID="132465315";
    private final LongSupplier monotonicNanos;
    NativeSourceBatchTrace() { this(System::nanoTime); }
    NativeSourceBatchTrace(LongSupplier monotonicNanos) {
        if(monotonicNanos==null)throw new IllegalArgumentException("MONOTONIC_CLOCK_REQUIRED");
        this.monotonicNanos=monotonicNanos;
    }
    enum Stage {
        S01_FILEINFO, S02_DESCRIPTOR, S03_FACTORY, S04_CHILD_SOURCE,
        S05_PLAYER_SETTER, S06_PERIOD_PREPARE, S07_DATASOURCE_OPEN,
        S08_RENDERER
    }
    private enum State { MISSING, SEEN, SAME_SELECTION, AMBIGUOUS, ERROR }
    // Read-only differential evidence, never admission or audio routing.
    enum BuilderCause { NO_WRAPPER_SCOPE, NULL_DESCRIPTOR, NO_WRAPPER_LINK,
        SOURCE_SCOPE_MISSING, EXACT_REOBSERVED, NEW_DESCRIPTOR,
        CHILD_DESCRIPTOR_EXACT_BOUND, SOURCE_IDENTITY_CONFLICT }
    private final int[] builderCounts=new int[BuilderCause.values().length];
    private int currentReadNoSetter;
    // Independent construction ledger: strictly diagnostic, weak refs only.
    private static final int MAX_DESCRIPTOR_OBSERVATIONS=128;
    private static final class DescriptorObservation {
        final WeakReference<Object> descriptor;
        WeakReference<Object> constructorWrapper;
        boolean constructed,builderReturned,conflict,childSeen,builderAfterChild;
        int wrapperStatusAtBirth=Integer.MIN_VALUE;
        String constructorTrackScope="UNOBSERVED";
        String constructorWrapperScope="UNOBSERVED";
        WeakReference<Object> constructorTrack,constructorAlbum;
        String order="MISSING";
        DescriptorObservation(Object descriptor) {
            this.descriptor=new WeakReference<>(descriptor);
        }
    }
    private final ArrayList<DescriptorObservation> descriptors=new ArrayList<>();
    private boolean descriptorHistoryEvicted;
    private int constructorCount,builderCount;
    // BETA64: independent scoped-child observations. Not tied to any song or
    // playback epoch. Weak references are for deduplication only.
    private static final int MAX_SCOPED_CHILD=16;
    private static final class ScopedChild {
        final WeakReference<Object> track,source,wrapper,descriptor;
        final DescriptorObservation born;
        final String[] categories,epochAtCapture;
        ScopedChild(Object track,Object source,Object wrapper,Object descriptor,
                DescriptorObservation born,String[] categories,String[] epochAtCapture) {
            this.track=new WeakReference<>(track);
            this.source=new WeakReference<>(source);
            this.wrapper=new WeakReference<>(wrapper);
            this.descriptor=new WeakReference<>(descriptor);
            this.born=born;
            this.categories=categories;
            this.epochAtCapture=epochAtCapture;
        }
    }
    private final ArrayList<ScopedChild> scopedChildren=new ArrayList<>();
    private boolean scopedChildrenEvicted;
    private int scopedChildrenSeen;
    private DescriptorObservation descriptorObservation(Object descriptor,boolean create) {
        if(descriptor==null)return null;
        DescriptorObservation match=null;
        for(int i=descriptors.size()-1;i>=0;i--) {
            DescriptorObservation entry=descriptors.get(i);
            Object observed=entry.descriptor.get();
            if(observed==null)descriptors.remove(i);
            else if(observed==descriptor)match=entry;
        }
        if(match!=null || !create)return match;
        if(descriptors.size()>=MAX_DESCRIPTOR_OBSERVATIONS) {
            descriptors.remove(0);
            descriptorHistoryEvicted=true;
        }
        match=new DescriptorObservation(descriptor);
        descriptors.add(match);
        return match;
    }
    synchronized void descriptorConstructed(Object descriptor,Object wrapper) {
        descriptorConstructed(descriptor,wrapper,Integer.MIN_VALUE);
    }
    synchronized void descriptorConstructed(Object descriptor,Object wrapper,int wrapperStatus) {
        descriptorConstructed(descriptor,wrapper,wrapperStatus,"UNOBSERVED","UNOBSERVED");
    }
    synchronized void descriptorConstructed(Object descriptor,Object wrapper,int wrapperStatus,
            String trackScope,String wrapperScope) {
        descriptorConstructed(descriptor,wrapper,wrapperStatus,trackScope,wrapperScope,null,null);
    }
    synchronized void descriptorConstructed(Object descriptor,Object wrapper,int wrapperStatus,
            String trackScope,String wrapperScope,Object constructorTrack,Object constructorAlbum) {
        DescriptorObservation entry=descriptorObservation(descriptor,true);
        if(entry==null)return;
        if(entry.constructed) {
            if(entry.constructorWrapper==null || entry.constructorWrapper.get()!=wrapper)
                entry.conflict=true;
            if(constructorTrack!=null || constructorAlbum!=null) {
                Object oldTrack=entry.constructorTrack==null?null:entry.constructorTrack.get();
                Object oldAlbum=entry.constructorAlbum==null?null:entry.constructorAlbum.get();
                // Never rebind a constructor's weak creator pair after GC:
                // the later callback cannot prove the expired Java identities.
                if(oldTrack==null || oldAlbum==null
                        || oldTrack!=constructorTrack || oldAlbum!=constructorAlbum)
                    entry.conflict=true;
            }
            return;
        }
        entry.constructed=true;
        entry.wrapperStatusAtBirth=wrapperStatus;
        entry.constructorTrackScope=trackScope==null?"UNOBSERVED":trackScope;
        entry.constructorWrapperScope=wrapperScope==null?"UNOBSERVED":wrapperScope;
        entry.constructorWrapper=new WeakReference<>(wrapper);
        if(constructorTrack!=null && constructorAlbum!=null) {
            entry.constructorTrack=new WeakReference<>(constructorTrack);
            entry.constructorAlbum=new WeakReference<>(constructorAlbum);
        }
        entry.order=entry.builderReturned?"BUILDER_BEFORE_CTOR":"CTOR_OBSERVED_FIRST";
        if(constructorCount<64)constructorCount++;
    }
    synchronized Object constructorWrapperFor(Object descriptor) {
        DescriptorObservation entry=descriptorObservation(descriptor,false);
        return entry==null || !entry.constructed || entry.conflict
                || entry.constructorWrapper==null?null:entry.constructorWrapper.get();
    }
    synchronized void descriptorBuilderReturned(Object descriptor) {
        DescriptorObservation entry=descriptorObservation(descriptor,true);
        if(entry==null || entry.builderReturned)return;
        entry.builderReturned=true;
        if(entry.childSeen)entry.builderAfterChild=true;
        if(!entry.constructed)entry.order="BUILDER_OBSERVED_FIRST";
        if(builderCount<64)builderCount++;
        // Later builder must be the identical descriptor that the original
        // selected child captured; no Match by ID, Track alone or a latest setter.
        int matches=0;Frame candidate=null;
        for(Frame f:frames) {
            if(f.invalid || !f.successful || !f.target
                    || f.sourceChildDescriptor==null)continue;
            if(f.sourceChildDescriptor.get()==descriptor) {
                matches++;candidate=f;
            }
        }
        if(matches==1 && candidate!=null) {
            candidate.sourceDescriptorBuilderLater=merge(
                candidate.sourceDescriptorBuilderLater,"MATCHED_AFTER_CHILD");
        } else if(matches>1) {
            for(Frame f:frames)
                if(!f.invalid && f.sourceChildDescriptor!=null
                        && f.sourceChildDescriptor.get()==descriptor)
                    f.sourceDescriptorBuilderLater="AMBIGUOUS_SHARED_DESCRIPTOR";
        }
    }
    synchronized void builderCause(BuilderCause cause) {
        if(cause!=null && builderCounts[cause.ordinal()]<64)builderCounts[cause.ordinal()]++;
    }
    synchronized void noCurrentSetter() { if(currentReadNoSetter<64)currentReadNoSetter++; }
    /**
     * Independent witness for an already checked original child/descriptor/
     * selected Player source tuple. No publisher ID or epoch is inferred;
     * no audio admission can read this ledger. A reused Track spanning
     * multiple setter epochs must not suppress all constructor evidence.
     */
    synchronized void scopedCtorChildBirth(Object track,Object source,
            Object childWrapper,Object descriptor,String ctorScope,
            String ctorOwner,String ctorTrack,String ctorFlow,
            String childScope,String childOwner,String childTrack,
            String childFlow,String pair) {
        if(track==null || source==null || childWrapper==null || descriptor==null)return;
        DescriptorObservation d=descriptorObservation(descriptor,false);
        if(d==null || !d.constructed || d.conflict || d.constructorWrapper==null
                || d.constructorWrapper.get()==null)return;
        for(int i=scopedChildren.size()-1;i>=0;i--) {
            ScopedChild prior=scopedChildren.get(i);
            if(prior.track.get()==null || prior.source.get()==null ||
                    prior.wrapper.get()==null || prior.descriptor.get()==null) {
                scopedChildren.remove(i);
            } else if(prior.track.get()==track && prior.source.get()==source &&
                    prior.wrapper.get()==childWrapper &&
                    prior.descriptor.get()==descriptor)return;
        }
        // Capture at the independently proven child callback, not export time.
        d.childSeen=true;
        if(scopedChildren.size()>=MAX_SCOPED_CHILD) {
            scopedChildren.remove(0);
            scopedChildrenEvicted=true;
        }
        String wrapperState=d.constructorWrapper.get()==childWrapper
            ?"SAME_REF":"DIFFERENT_REF";
        String[] statuses=new String[]{
            wrapperState,d.constructorTrackScope,d.constructorWrapperScope,
            d.order,d.builderReturned?"BUILDER_ALREADY_SEEN":"BUILDER_NOT_YET_SEEN",
            ctorScope,ctorOwner,ctorTrack,ctorFlow,
            childScope,childOwner,childTrack,childFlow,pair
        };
        // BETA65: read-only snapshot at this original callback; not epoch attribution.
        scopedChildren.add(new ScopedChild(track,source,childWrapper,descriptor,d,
            statuses,captureSetterMatches(track,source)));
        if(scopedChildrenSeen<64)scopedChildrenSeen++;
    }
    private String[] captureSetterMatches(Object track,Object source) {
        int sameTrack=0,sameSource=0,otherSource=0,lostSource=0,matchedTarget=0,albumLive=0;
        for(Frame f:frames) {
            if(f.invalid || !f.successful || f.track==null || f.track.get()!=track)continue;
            sameTrack++;
            Object live=f.source==null?null:f.source.get();
            if(live==null)lostSource++;
            else if(live==source) {
                sameSource++;
                if(f.identified && f.target)matchedTarget++;
                if(f.album!=null && f.album.get()!=null)albumLive++;
            } else otherSource++;
        }
        String relation=sameSource>1?"MULTIPLE_EXACT_SOURCE_EPOCHS":
            sameSource==1?(lostSource>0?"EXACT_SOURCE_WITH_EXPIRED_PRIORS":
                "ONE_EXACT_SOURCE_EPOCH"):
            sameTrack==0?"NO_SETTER_EPOCH_FOR_TRACK":
            lostSource>0?"SOURCE_UNRESOLVED_AFTER_EXPIRY":"NO_EXACT_SOURCE_EPOCH";
        return new String[]{prepareVolume(sameTrack),prepareVolume(sameSource),
            prepareVolume(otherSource),prepareVolume(lostSource),
            prepareVolume(matchedTarget),prepareVolume(albumLive),relation,
            "NOT_ATTESTED"};
    }
    private static String volume(int n) { return n==0?"NONE":n<=3?"FEW":"MANY"; }
    private static String prepareVolume(int n) { return n==0?"NONE":n==1?"ONE":n<=3?"FEW":"MANY"; }
    private static final int MAX_SELECTIONS=12;
    private static final int MAX_PRESETTER_EVENTS=32;
    private static final class PreSetterEvent {
        final Stage stage;
        final WeakReference<Object> track,album,source;
        PreSetterEvent(Stage stage,Object track,Object album,Object source) {
            this.stage=stage;
            this.track=new WeakReference<>(track);
            this.album=album==null?null:new WeakReference<>(album);
            this.source=new WeakReference<>(source);
        }
    }
    private final ArrayList<PreSetterEvent> preSetterEvents=new ArrayList<>();
    private static final class Frame {
        final long epoch;
        WeakReference<Object> track,album,source,setterWrapper;
        final State[] stages=new State[Stage.values().length];
        // NAV86: parallel SOURCE-qualified witnesses; never read by gates.
        final int[] sourceEvents=new int[Stage.values().length];
        final int[] preSetterSourceEvents=new int[Stage.values().length];
        int sourceQualifiedOpen,sourceQualifiedRead,periodEpochMatch;
        int sourceQualifiedChildCount;
        String sourceChildLinkAlbum="MISSING",sourceChildInputAlbum="MISSING";
        String sourceChildSetterAlbumBridge="MISSING";
        String sourceChildBuilderLedger="MISSING",currentSourceAlbum="MISSING";
        String childDescriptorCtor="MISSING",childDescriptorBuilder="MISSING";
        String childDescriptorWrapper="MISSING",childLateCreatorAlbum="MISSING";
        // NAV89: exact Descriptor->Factory->Child->successful Open ledger, Source scoped.
        // Weak object refs only. No audio, grant, S02 or S08 promotion.
        WeakReference<Object> sourceChildDescriptor,sourceFactoryDescriptor;
        WeakReference<Object> sourceFactoryEntryDescriptor,sourceFactoryResult,sourceOpenDescriptor;
        int sourceFactoryEntryCallbacks,sourceFactoryCallbacks;
        long sourceFactoryEntrySequence,sourceChildSequence,sourceFactoryReturnSequence;
        boolean sourceFirstOpenDescriptorObserved;
        String sourceFactoryChildOrder="MISSING",sourceFactoryChildDescriptor="MISSING";
        String sourceFactoryEntryChildDescriptor="MISSING",sourceFactoryInvocationOrder="MISSING";
        String sourceFactoryCtor="MISSING",sourceFactoryBuilder="MISSING";
        String sourceFactoryAlbum="MISSING",sourceDescriptorBuilderLater="MISSING";
        String sourceOpenChildDescriptor="MISSING",sourceOpenFactoryDescriptor="MISSING";
        String sourceOpenFactoryPresence="MISSING",sourceOpenAlbum="MISSING";
        String sourceOpenFactoryRelation="MISSING",sourceOpenInstanceRelation="MISSING";
        int sourceFirstOpenAttemptCount;
        WeakReference<Object> sourceFirstOpenAttemptDataSource;
        String sourceFirstOpenAttemptDataSourceRelation="MISSING";
        String sourceFirstOpenAttemptDescriptorChildRelation="MISSING";
        String sourceFirstOpenAttemptDescriptorFactoryRelation="MISSING";
        String sourceFirstOpenAttemptOuterFactoryRelation="MISSING";
        String sourceFirstOpenAttemptNestedFactoryRelation="MISSING";
        String sourceFirstOpenAttemptSetterGeneration="MISSING";
        String sourceFirstOpenAttemptCurrentFrame="MISSING";
        String sourceFirstOpenAttemptFactoryGate="MISSING";
        String sourceFirstOpenAttemptCurrentGate="MISSING";
        String sourceFirstOpenAttemptPublisherPeriodGate="MISSING";
        String sourceFirstOpenAttemptPublisherItemGate="MISSING";
        String sourceFirstOpenAttemptUidChildRelation="MISSING";
        String sourceFirstOpenAttemptUidParentPair="MISSING";
        String sourceFirstOpenAttemptSpecGate="MISSING";
        String sourceFirstOpenAttemptArmGate="MISSING";
        String sourceFirstOpenOutcome="MISSING";
        boolean sourceFirstOpenAttemptConflict;
        WeakReference<Object> sourceNestedBirthSource,sourceNestedBirthOuterFactory,
            sourceNestedBirthFactory,sourceNestedOpenFactory;
        int sourceNestedBirthCount,sourceNestedOpenCount;
        String sourceNestedBirthRelation="MISSING",sourceNestedOpenRelation="MISSING";
        String sourceS02ConstructorLineage="MISSING",sourceS08CurrentChain="MISSING";
        String sourceChildTrackAlbumBirth="MISSING",sourceS02TrackAlbumProof="MISSING";
        String originalTokenIndependentAlbumAtChild="MISSING";
        WeakReference<Object> originalTokenIndependentChildDescriptor;
        boolean originalTokenIndependentChildConflict;
        String currentCreatorSourceJoin="MISSING";
        String sourceCreatorTupleJoin="MISSING";
        int rendererCurrentCallbacks,sourceJoinExpiredAlbumProbes;
        // NAV87: GC-cleared previous weak refs are NOT live Source duplicates.
        // Counts are observations only, never admission or current playback.
        int sourceJoinLivePriorProbes,sourceJoinExpiredPriorProbes,sourceCreatorCallbacks;
        String sourceCreatorChildOrder="MISSING";
        boolean target,identified,successful,invalid;
        // Exact publisher identity is retained IN MEMORY only. A boolean
        // "is the known trial target" cannot detect two different unlisted
        // issuer IDs arriving in the same setter epoch.
        String originalPublisherId;
        String currentCreator="MISSING";
        String descriptorJoin="MISSING",childItem="MISSING";
        String albumScope="UNKNOWN",idOrigin="UNKNOWN",warmAtPrepare="MISSING";
        String firstPosition="MISSING",requestLength="MISSING",openLength="MISSING";
        String lengthRelation="MISSING",reopenMovement="MISSING",reopenInstance="MISSING";
        int originalOpenCount;
        Long priorPosition;
        WeakReference<Object> priorDataSource;
        boolean detailAmbiguous;
        WeakReference<Object> selectedDescriptor,selectedFactory;
        String descriptorBirth="MISSING",descriptorWrapper="MISSING";
        String descriptorOrder="MISSING",descriptorChildPhase="MISSING";
        String descriptorFactoryPhase="MISSING",descriptorFactoryRef="MISSING";
        String ctorCreatorTrack="MISSING",ctorCreatorAlbum="MISSING";
        String ctorDescriptorTrackContext="MISSING",ctorDescriptorWrapperContext="MISSING";
        String ctorBirthScope="MISSING",ctorBirthCreator="MISSING";
        String ctorBirthTrack="MISSING",ctorBirthLaterFlow="MISSING";
        String childBirthScope="MISSING",childBirthCreator="MISSING";
        String childBirthTrack="MISSING",childBirthLaterFlow="MISSING";
        String ctorChildBirthPair="MISSING";
        String ctorFlowTrack="MISSING",ctorFlowAlbum="MISSING";
        String ctorFlowReason="MISSING";
        String ctorFlowReasonAtBirth="MISSING";
        long firstPrepareNanos=Long.MIN_VALUE;
        String prepareToOpen="MISSING",openToFirstRead="MISSING";
        long firstOriginalOpenNanos=Long.MIN_VALUE;
        WeakReference<Object> firstOriginalOpenInstance;
        int prepareCount;
        int previousSameTrack,previousSourceSame,previousSourceOther,previousSourceLost;
        int previousAlbumSame,previousAlbumOther,previousAlbumLost;
        boolean setterSnapshotCaptured;
        int descriptorChildCount,descriptorFactoryCount;
        boolean descriptorConflict;
        Frame(long epoch) {
            this.epoch=epoch;
            for(int i=0;i<stages.length;i++)stages[i]=State.MISSING;
        }
    }
    static final class SourceSetterIdentity {
        final String status,publisherTrackId,albumKind,idOrigin;
        final long epoch;
        SourceSetterIdentity(String status,String publisherTrackId,long epoch,
                String albumKind,String idOrigin) {
            this.status=status;this.publisherTrackId=publisherTrackId;this.epoch=epoch;
            this.albumKind=albumKind;this.idOrigin=idOrigin;
        }
    }
    private final ArrayList<Frame> frames=new ArrayList<>();
    private long eventSequence;
    private int creatorTupleUnresolved,rendererTupleUnresolved,creatorSourceJoinRejected;
    private String creatorSourceJoinLastStatus="NOT_ATTEMPTED";
    private long nextEventSequence() {
        if(eventSequence<Long.MAX_VALUE)return ++eventSequence;
        return Long.MAX_VALUE;
    }
    /** NAV87: read-only exact Source-reference comparison across successful
     * setter epochs for the SAME original Track. An already-cleared weak ref
     * cannot designate the live event Source (Java GC reachability), so it is
     * NOT a live duplicate. Retain the GC gap separately, never promote the
     * strict S01-S08 chain and NEVER infer which renderer is audible.
     * Two LIVE matching Source refs remain ambiguous; zero matches is null.
     */
    private Frame uniqueSourceEpoch(Object track,Object source) {
        if(track==null || source==null)return null;
        int matches=0;boolean clearedPrior=false;Frame candidate=null;
        for(Frame f:frames) {
            if(f.invalid || !f.successful || f.track==null || f.track.get()!=track)continue;
            Object ref=f.source==null?null:f.source.get();
            if(ref==null)clearedPrior=true;
            else if(ref==source) {matches++;candidate=f;}
        }
        if(matches!=1)return null;
        if(clearedPrior) {
            if(candidate.sourceJoinExpiredPriorProbes<64)candidate.sourceJoinExpiredPriorProbes++;
        } else if(candidate.sourceJoinLivePriorProbes<64) {
            candidate.sourceJoinLivePriorProbes++;
        }
        return candidate;
    }
    /** Exact Track + Album + Source epoch. GC-cleared Sources are expired
     * priors, not live duplicates. A live same-Source candidate with a lost
     * Album blocks attribution; different known Albums do not steal the tuple. */
    private Frame uniqueTupleEpoch(Object track,Object album,Object source) {
        if(track==null || album==null || source==null)return null;
        int tupleMatches=0,liveSourceMatches=0;
        boolean clearedPriorSource=false,liveSourceAlbumLost=false;
        Frame candidate=null;
        for(Frame f:frames) {
            if(f.invalid || !f.successful || f.track==null || f.track.get()!=track)continue;
            Object liveSource=f.source==null?null:f.source.get();
            if(liveSource==null) {clearedPriorSource=true;continue;}
            if(liveSource!=source)continue;
            liveSourceMatches++;
            Object liveAlbum=f.album==null?null:f.album.get();
            if(liveAlbum==null) {
                liveSourceAlbumLost=true;
                if(f.sourceJoinExpiredAlbumProbes<64)f.sourceJoinExpiredAlbumProbes++;
            } else if(liveAlbum==album) {tupleMatches++;candidate=f;}
        }
        if(liveSourceAlbumLost || tupleMatches!=1)return null;
        if(clearedPriorSource) {
            if(candidate.sourceJoinExpiredPriorProbes<64)candidate.sourceJoinExpiredPriorProbes++;
        } else if(liveSourceMatches>1 && candidate.sourceJoinLivePriorProbes<64) {
            candidate.sourceJoinLivePriorProbes++;
        }
        return candidate;
    }
    /**
     * Resolve the already-proven target Track+Album from its exact original
     * source batch, but only for the latest successful setter generation.
     * This is a read-only join: it does not infer a Track from a renderer,
     * does not choose a prior epoch, and cannot authorize alternate audio.
     */
    synchronized Object[] exactCurrentTargetTrackAlbumForSource(
            long generation,Object source) {
        Frame current=frame(generation);
        String status;
        Object track=null,album=null;
        if(source==null) status="SOURCE_NULL";
        else if(frames.isEmpty() || frames.get(frames.size()-1).epoch!=generation)
            status="GENERATION_NOT_CURRENT";
        else if(current==null || current.invalid || !current.successful)
            status="SETTER_EPOCH_NOT_SUCCESSFUL";
        else if(!current.identified || !current.target)
            status="SETTER_EPOCH_NOT_TARGET";
        else {
            track=current.track==null?null:current.track.get();
            album=current.album==null?null:current.album.get();
            Object savedSource=current.source==null?null:current.source.get();
            if(track==null || album==null || savedSource==null)
                status="SOURCE_TUPLE_WEAK_LOST";
            else if(savedSource!=source)
                status="SOURCE_REF_DIFFERENT";
            else {
                int sameSourceEpochs=0;
                for(Frame candidate:frames) {
                    if(candidate.invalid || !candidate.successful
                            || candidate.source==null)continue;
                    if(candidate.source.get()==source)sameSourceEpochs++;
                }
                if(sameSourceEpochs!=1)
                    status="SOURCE_EPOCH_AMBIGUOUS";
                else if(!"PASS".equals(current.sourceS02ConstructorLineage))
                    status="S02_NOT_PASS";
                else if(!"SAME_REF".equals(current.sourceChildLinkAlbum)
                        || !"SAME_REF".equals(current.sourceFactoryAlbum)
                        || !"SAME_REF".equals(current.sourceOpenAlbum))
                    status="TRACK_ALBUM_LINK_INCOMPLETE";
                else if(!"SAME_REF".equals(current.sourceOpenFactoryRelation)
                        || !"SAME_REF".equals(current.sourceOpenInstanceRelation))
                    status="FACTORY_SOURCE_LINK_INCOMPLETE";
                else {
                    String openStatus=firstOpenReopenStatus(current);
                    if(!"PASS".equals(openStatus))status=openStatus;
                    else if(current.sourceQualifiedOpen==0)
                        status="ORIGINAL_OPEN_MISSING";
                    else if(current.sourceQualifiedRead==0
                            || "MISSING".equals(current.openToFirstRead))
                        status="POSITIVE_READ_MISSING";
                    else if(current.periodEpochMatch==0)
                        status="PERIOD_EPOCH_MISSING";
                    else if(current.sourceNestedBirthCount!=1
                            || !"EXACT_BIRTH".equals(current.sourceNestedBirthRelation))
                        status="NESTED_FACTORY_BIRTH_INCOMPLETE";
                    else if(current.sourceNestedOpenCount!=1
                            || !"SAME_REF".equals(current.sourceNestedOpenRelation))
                        status="NESTED_FACTORY_OPEN_INCOMPLETE";
                    else if(!"CHILD_ENTRY_RETURN".equals(sourceFactoryInvocationOrder(current)))
                        status="FACTORY_ORDER_INCOMPLETE";
                    else status="EXACT_CURRENT_TARGET_SOURCE_GENERATION";
                }
            }
        }
        creatorSourceJoinLastStatus=status;
        if(current!=null && current.target)current.currentCreatorSourceJoin=status;
        if(!"EXACT_CURRENT_TARGET_SOURCE_GENERATION".equals(status)) {
            if(creatorSourceJoinRejected<64)creatorSourceJoinRejected++;
            return null;
        }
        return new Object[]{track,album};
    }
    synchronized void noteCurrentCreatorSourceJoinMismatch() {
        creatorSourceJoinLastStatus="FLOW_TUPLE_DIFFERS_FROM_EXACT_SOURCE";
        if(creatorSourceJoinRejected<64)creatorSourceJoinRejected++;
        if(!frames.isEmpty()) {
            Frame current=frames.get(frames.size()-1);
            if(current.target)current.currentCreatorSourceJoin=creatorSourceJoinLastStatus;
        }
    }

    /** Side-effect-free exact successful setter tuple check for read-only creator-birth attribution. */
    synchronized boolean hasUniqueSuccessfulTuple(Object track,Object album,Object source) {
        if(track==null || album==null || source==null)return false;
        int tupleMatches=0;
        boolean liveSourceAlbumLost=false;
        for(Frame f:frames) {
            if(f.invalid || !f.successful || f.track==null || f.track.get()!=track)continue;
            Object liveSource=f.source==null?null:f.source.get();
            if(liveSource==null || liveSource!=source)continue;
            Object liveAlbum=f.album==null?null:f.album.get();
            if(liveAlbum==null)liveSourceAlbumLost=true;
            else if(liveAlbum==album)tupleMatches++;
        }
        return !liveSourceAlbumLost && tupleMatches==1;
    }

    /**
     * A1-511 read-only lookup of a successful historical original setter for
     * the exact Track + Source currently selected by the renderer. Unlike the
     * current-setter gate above, this deliberately scans the bounded history:
     * a later prefetched setter must not steal the active Period's identity.
     * It never changes frame state, admission, audio or the S01-S08 ledger.
     */
    synchronized SourceSetterIdentity inspectSuccessfulSetterForSourceReadOnly(
            Object wrapper,Object track,Object independentAlbum,Object source) {
        if(wrapper==null || track==null || source==null)
            return new SourceSetterIdentity("SOURCE_INPUT_MISSING",null,-1L,null,null);
        int matches=0;
        boolean wrapperMismatch=false,albumWeakLost=false,albumMismatch=false;
        Frame selected=null;
        Object selectedAlbum=null;
        for(Frame candidate:frames) {
            if(candidate.track==null || candidate.track.get()!=track)continue;
            Object candidateSource=candidate.source==null?null:candidate.source.get();
            if(candidateSource!=source || candidate.invalid || !candidate.successful)continue;
            matches++;
            Object candidateWrapper=candidate.setterWrapper==null
                ?null:candidate.setterWrapper.get();
            Object candidateAlbum=candidate.album==null?null:candidate.album.get();
            if(candidateWrapper!=wrapper) {
                wrapperMismatch=true;
                continue;
            }
            if(candidateAlbum==null) {
                albumWeakLost=true;
                continue;
            }
            if(candidateAlbum!=wrapper && candidateAlbum!=independentAlbum) {
                albumMismatch=true;
                continue;
            }
            selected=candidate;
            selectedAlbum=candidateAlbum;
        }
        if(matches==0)
            return new SourceSetterIdentity("NO_SUCCESSFUL_SETTER_FOR_SOURCE",
                null,-1L,null,null);
        if(matches>1)
            return new SourceSetterIdentity("MULTIPLE_SUCCESSFUL_SETTERS_FOR_SOURCE",
                null,-1L,null,null);
        if(selected==null) {
            String reason=wrapperMismatch?"SETTER_WRAPPER_MISMATCH":
                albumWeakLost?"SETTER_ALBUM_WEAK_LOST":
                albumMismatch?"SETTER_ALBUM_MISMATCH":"SETTER_TUPLE_UNRESOLVED";
            return new SourceSetterIdentity(reason,null,-1L,null,null);
        }
        String albumKind=selectedAlbum==wrapper?"WRAPPER_TOKEN":"REAL_ALBUM";
        if(!selected.identified || selected.originalPublisherId==null)
            return new SourceSetterIdentity("SOURCE_SETTER_ID_UNAVAILABLE",null,
                selected.epoch,albumKind,selected.idOrigin);
        if(!NativeGrantContract.isExactTrackId(selected.originalPublisherId))
            return new SourceSetterIdentity("SOURCE_SETTER_ID_INVALID",null,
                selected.epoch,albumKind,selected.idOrigin);
        return new SourceSetterIdentity("EXACT_SOURCE_SETTER",
            selected.originalPublisherId,selected.epoch,albumKind,selected.idOrigin);
    }

    /**
     * Source/Track/Album matches across sessions are NOT evidence of the
     * exact original #120 setter generation. Only a completed, successful
     * ORIGINAL setter for this very epoch and wrapper may attest its tuple.
     * This is a read-only provenance check, not an admission or queue proof.
     */
    synchronized boolean hasExactSuccessfulTupleInSetterGeneration(long generation,
            Object wrapper,Object track,Object album,Object source) {
        if(generation<0 || wrapper==null || track==null || album==null
                || source==null)return false;
        Frame f=frame(generation);
        return f!=null && !f.invalid && f.successful
            && f.setterWrapper!=null && f.setterWrapper.get()==wrapper
            && f.track!=null && f.track.get()==track
            && f.album!=null && f.album.get()==album
            && f.source!=null && f.source.get()==source;
    }

    /**
     * A successful historical setter can stay alive after Next begins, but
     * it is no longer an active selected candidate even before the next
     * source setter returns. This exact current-epoch check cannot admit
     * playback; it only blocks stale Ir8 at birth/prepare/renderer.
     */
    synchronized boolean hasCurrentSuccessfulTupleInSetterGeneration(long generation,
            Object wrapper,Object track,Object album,Object source) {
        if(frames.isEmpty() || frames.get(frames.size()-1).epoch!=generation)
            return false;
        return hasExactSuccessfulTupleInSetterGeneration(
            generation,wrapper,track,album,source);
    }

    /**
     * A native Track+Flow may witness a real constructed Album even though
     * the original issuer source setter stores only its wrapper TOKEN in the
     * same Album parameter position. Do not equate the objects: prove the
     * independent real Album in the caller, then check precisely the latest
     * successful issuer setter and its ACTUAL stored Album or wrapper token.
     *
     * Historical same-source setter epochs (including different Album or
     * token references) remain ambiguous. This is original-reference
     * evidence ONLY, never publisher albumId/edition/queue, S02/S08, source
     * replacement admission or alternate decoder evidence.
     */
    synchronized boolean hasCurrentOriginalSetterForIndependentAlbum(
            Object wrapper,Object track,Object independentAlbum,Object source) {
        if(wrapper==null || track==null || independentAlbum==null
                || source==null || independentAlbum==wrapper
                || frames.isEmpty())return false;
        Frame current=frames.get(frames.size()-1);
        if(current.invalid || !current.successful || current.track==null
                || current.track.get()!=track || current.source==null
                || current.source.get()!=source || current.album==null)
            return false;
        Object actual=current.album.get();
        if(current.setterWrapper==null) {
            // Historical four-argument ORIGINAL setter observations never
            // captured a wrapper. Preserve their existing independent-Album
            // read-only Flow classification ONLY if the original setter
            // stored the ACTUAL real Album; a wrapper-token is impossible
            // to validate without its captured owner reference.
            if(actual!=independentAlbum)return false;
        } else if(current.setterWrapper.get()!=wrapper
                || actual!=wrapper && actual!=independentAlbum) {
            return false;
        }
        for(Frame other:frames) {
            if(other==current || other.invalid || !other.successful
                    || other.track==null || other.track.get()!=track)continue;
            Object oldSource=other.source==null?null:other.source.get();
            if(oldSource==source)return false; // Another live original owner.
        }
        return hasUniqueSuccessfulTuple(track,actual,source);
    }

    private Frame sourceEpoch(Object track,Object album,Object source) {
        return album==null?uniqueSourceEpoch(track,source):uniqueTupleEpoch(track,album,source);
    }
    private static void bump(int[] counts,Stage stage) {
        int i=stage.ordinal();if(counts[i]<64)counts[i]++;
    }
    private static String albumRelation(Object observed,Object expected) {
        return observed==null?"UNAVAILABLE":expected==null?"SETTER_ALBUM_WEAK_LOST":
            observed==expected?"SAME_REF":"DIFFERENT_REF";
    }
    /** Existing original callback; read-only summary, not S02 or S08. */
    synchronized void sourceScopedChild(Object track,Object source,Object linkAlbum,
            Object childAlbumOrToken,Object childWrapper,boolean builderLedgerExact) {
        sourceScopedChild(track,source,linkAlbum,childAlbumOrToken,childWrapper,
            builderLedgerExact,null,false);
    }
    synchronized void sourceScopedChild(Object track,Object source,Object linkAlbum,
            Object childAlbumOrToken,Object childWrapper,boolean builderLedgerExact,
            Object descriptor) {
        sourceScopedChild(track,source,linkAlbum,childAlbumOrToken,childWrapper,
            builderLedgerExact,descriptor,false);
    }
    synchronized void sourceScopedChild(Object track,Object source,Object linkAlbum,
            Object childAlbumOrToken,Object childWrapper,boolean builderLedgerExact,
            Object descriptor,boolean exactChildTrackAlbumBirth) {
        Frame f=sourceEpoch(track,linkAlbum,source);
        if(f==null)return;
        if(f.sourceQualifiedChildCount==0)f.sourceChildSequence=nextEventSequence();
        if(f.sourceQualifiedChildCount<64)f.sourceQualifiedChildCount++;
        if(descriptor!=null) {
            if(f.sourceChildDescriptor==null)
                f.sourceChildDescriptor=new WeakReference<>(descriptor);
            else {
                Object older=f.sourceChildDescriptor.get();
                if(older==null)
                    f.sourceFactoryChildDescriptor=merge(
                        f.sourceFactoryChildDescriptor,"CHILD_DESCRIPTOR_WEAK_LOST");
                else if(older!=descriptor)
                    f.sourceFactoryChildDescriptor=merge(
                        f.sourceFactoryChildDescriptor,"CHILD_DESCRIPTOR_CONFLICT");
            }
            if(f.sourceFactoryDescriptor!=null) {
                Object factoryDesc=f.sourceFactoryDescriptor.get();
                f.sourceFactoryChildDescriptor=merge(
                    f.sourceFactoryChildDescriptor,
                    factoryDesc==null?"FACTORY_DESCRIPTOR_WEAK_LOST":
                    factoryDesc==descriptor?"SAME_REF":"DIFFERENT_REF");
            }
        }
        // Was an exact source+album creator already observed before this child?
        f.sourceCreatorChildOrder=merge(f.sourceCreatorChildOrder,
            f.sourceCreatorCallbacks>0?"CREATOR_BEFORE_CHILD":"CHILD_BEFORE_CREATOR");
        Object album=f.album==null?null:f.album.get();
        f.sourceChildLinkAlbum=merge(f.sourceChildLinkAlbum,albumRelation(linkAlbum,album));
        String childRel=childAlbumOrToken==null?"INPUT_UNAVAILABLE":
            childAlbumOrToken==childWrapper?"WRAPPER_TOKEN_ONLY":
            albumRelation(childAlbumOrToken,album);
        f.sourceChildInputAlbum=merge(f.sourceChildInputAlbum,childRel);
        f.sourceChildBuilderLedger=merge(f.sourceChildBuilderLedger,
            builderLedgerExact?"EXACT_DESCRIPTOR_SEEN_IN_BUILDER_LEDGER":"BUILDER_NOT_ATTESTED");
        f.sourceChildTrackAlbumBirth=merge(f.sourceChildTrackAlbumBirth,
            exactChildTrackAlbumBirth?"EXACT_FLOW_CREATOR_BIRTH":"UNATTESTED");
        // Source-qualified state AT original child callback, never a later promotion.
        DescriptorObservation d=descriptorObservation(descriptor,false);
        f.childDescriptorCtor=merge(f.childDescriptorCtor,
            d==null?"NOT_OBSERVED":d.conflict?"CONFLICT":
            d.constructed?"CONSTRUCTED":"CONSTRUCTOR_NOT_OBSERVED");
        f.childDescriptorBuilder=merge(f.childDescriptorBuilder,
            d==null?"NOT_OBSERVED":d.conflict?"CONFLICT":
            d.builderReturned?"OBSERVED_BEFORE_CHILD":"NOT_YET_SEEN");
        Object ctorWrapper=d==null || d.constructorWrapper==null
            ?null:d.constructorWrapper.get();
        f.childDescriptorWrapper=merge(f.childDescriptorWrapper,
            d==null?"NOT_OBSERVED":d.conflict?"CONFLICT":
            !d.constructed?"CONSTRUCTOR_NOT_OBSERVED":
            ctorWrapper==null?"WEAK_LOST":ctorWrapper==childWrapper
            ?"SAME_REF":"DIFFERENT_REF");
    }

    /**
     * Precisely the original #120 token/constructor-Album gap: the saved
     * source setter's Album is a WRAPPER TOKEN, while the independent original
     * creator/Flow has an actual Album object. Record this separate evidence
     * on that SAME successful current setter, not in S02/S08 or grant state.
     * Never assume token == Album; never claim publisher albumId/edition.
     */
    synchronized String observeCurrentOriginalTokenIndependentAlbumAtChild(
            Object wrapper,Object track,Object independentAlbum,Object source,
            Object descriptor,boolean exactOriginalChild) {
        if(wrapper==null || track==null || independentAlbum==null
                || source==null || descriptor==null || !exactOriginalChild)
            return "ORIGINAL_CHILD_OR_ALBUM_NOT_ATTESTED";
        if(!hasCurrentOriginalSetterForIndependentAlbum(
                wrapper,track,independentAlbum,source))
            return "CURRENT_ORIGINAL_SETTER_NOT_ATTESTED";
        Frame f=frames.get(frames.size()-1);
        Object actual=f.album==null?null:f.album.get();
        if(actual!=wrapper)return "ORIGINAL_SETTER_ALREADY_REAL_ALBUM";
        if(f.setterWrapper==null || f.setterWrapper.get()!=wrapper)
            return "ORIGINAL_WRAPPER_TOKEN_OWNER_NOT_ATTESTED";
        DescriptorObservation d=descriptorObservation(descriptor,false);
        if(d!=null && d.conflict)return "ORIGINAL_DESCRIPTOR_CONFLICT";
        // Multiple child descriptors may be prefetch siblings for one setter.
        // Never keep a positive selected-child-looking trace when a second
        // exact but DIFFERENT child is born for that same source generation.
        if(f.originalTokenIndependentChildConflict)
            return "MULTIPLE_ORIGINAL_CHILD_DESCRIPTORS";
        if(f.originalTokenIndependentChildDescriptor!=null) {
            Object prior=f.originalTokenIndependentChildDescriptor.get();
            if(prior!=descriptor) {
                f.originalTokenIndependentChildConflict=true;
                f.originalTokenIndependentAlbumAtChild=
                    "MULTIPLE_ORIGINAL_CHILD_DESCRIPTORS";
                return f.originalTokenIndependentAlbumAtChild;
            }
        } else {
            f.originalTokenIndependentChildDescriptor=
                new WeakReference<>(descriptor);
        }
        if(f.originalTokenIndependentAlbumAtChild.equals("MISSING")) {
            f.originalTokenIndependentAlbumAtChild=
                "CURRENT_SETTER_TOKEN_INDEPENDENT_FLOW_ALBUM_NO_ISSUER_IDS";
            return f.originalTokenIndependentAlbumAtChild;
        }
        // A second observation is not a second track; this remains a
        // read-only no-albumId/no-S02 witness, not a source admission.
        return f.originalTokenIndependentAlbumAtChild;
    }

    /**
     * Read-only BETA72 hypothesis check. The successful original setter's
     * real Album must belong to the same exact Track + Source + Wrapper and
     * selected Child Descriptor. A wrapper token is never treated as Album.
     * This observation does not alter S02/S08 or playback/admission state.
     */
    /**
     * Read-only BETA73 join of the exact Child callback and successful
     * original Player setter. The Child creator token (Album or wrapper token)
     * is independent from the real Album in the selected setter tuple.
     * This observation never promotes S02/S08 or changes playback/admission.
     */
    synchronized String sourceSetterAlbumBridge(Object track,Object source,
            Object childWrapper,Object descriptor,Object childLinkAlbum,
            Object childAlbumOrToken,Object expectedSetterWrapper,
            Object expectedSetterAlbum) {
        int matches=0;
        Frame candidate=null;
        for(Frame f:frames) {
            if(f.invalid || !f.successful || f.track==null || f.track.get()!=track)
                continue;
            Object liveSource=f.source==null?null:f.source.get();
            if(liveSource==null || liveSource!=source)continue;
            matches++;
            candidate=f;
        }
        String result;
        if(matches==0)result="NO_EXACT_SUCCESSFUL_SOURCE_EPOCH";
        else if(matches>1)result="AMBIGUOUS_TRACK_SOURCE_EPOCH";
        else {
            Object setterWrapper=candidate.setterWrapper==null
                ?null:candidate.setterWrapper.get();
            Object setterAlbum=candidate.album==null?null:candidate.album.get();
            Object childDescriptor=candidate.sourceChildDescriptor==null
                ?null:candidate.sourceChildDescriptor.get();
            DescriptorObservation descriptorBirth=descriptorObservation(descriptor,false);
            if(!candidate.identified || !candidate.target)
                result="SETTER_NOT_TARGET_TRACK";
            else if(setterWrapper==null)result="SETTER_WRAPPER_WEAK_LOST";
            else if(expectedSetterWrapper==null)
                result="EXPECTED_SETTER_WRAPPER_UNAVAILABLE";
            else if(setterWrapper!=expectedSetterWrapper)
                result="SETTER_WRAPPER_EPOCH_DIFFERENT";
            else if(setterWrapper!=childWrapper)result="SETTER_WRAPPER_DIFFERENT";
            else if(setterAlbum==null)result="SETTER_ALBUM_WEAK_LOST";
            else if(setterAlbum==setterWrapper)result="SETTER_ALBUM_WRAPPER_TOKEN_ONLY";
            else if(expectedSetterAlbum==null || expectedSetterAlbum==childWrapper)
                result="EXPECTED_SETTER_ALBUM_UNAVAILABLE";
            else if(setterAlbum!=expectedSetterAlbum)result="SETTER_ALBUM_DIFFERENT";
            else if(candidate.sourceQualifiedChildCount!=1)
                result="CHILD_CALLBACKS_NOT_UNIQUE";
            else if(childDescriptor==null)result="CHILD_DESCRIPTOR_WEAK_LOST";
            else if(childDescriptor!=descriptor)result="CHILD_DESCRIPTOR_DIFFERENT";
            else if(candidate.descriptorConflict
                    || (descriptorBirth!=null && descriptorBirth.conflict))
                result="DESCRIPTOR_CONFLICT";
            else if(childLinkAlbum!=null && childLinkAlbum!=setterAlbum)
                result="CHILD_LINK_ALBUM_DIFFERENT";
            else if(childAlbumOrToken==null)
                result="CHILD_INPUT_ALBUM_UNAVAILABLE";
            else if(childAlbumOrToken!=childWrapper && childAlbumOrToken!=setterAlbum)
                result="CHILD_INPUT_ALBUM_DIFFERENT";
            else result="EXACT_SUCCESSFUL_SETTER_ALBUM";
        }
        if(matches>1) {
            for(Frame f:frames) {
                if(f.invalid || !f.successful || f.track==null || f.track.get()!=track)
                    continue;
                Object liveSource=f.source==null?null:f.source.get();
                if(liveSource==source)
                    f.sourceChildSetterAlbumBridge=merge(
                        f.sourceChildSetterAlbumBridge,result);
            }
        } else if(candidate!=null) {
            candidate.sourceChildSetterAlbumBridge=merge(
                candidate.sourceChildSetterAlbumBridge,result);
        }
        return result;
    }

    /** c.for entry, immediately before the unchanged vendor call. */
    synchronized void sourceScopedFactoryEntry(Object track,Object source,Object descriptor,
            Object linkAlbum) {
        Frame f=sourceEpoch(track,linkAlbum,source);
        if(f==null || descriptor==null)return;
        if(f.sourceFactoryEntryCallbacks==0) {
            f.sourceFactoryEntrySequence=nextEventSequence();
            f.sourceFactoryEntryDescriptor=new WeakReference<>(descriptor);
        } else {
            Object prior=f.sourceFactoryEntryDescriptor==null?null:f.sourceFactoryEntryDescriptor.get();
            f.sourceFactoryEntryChildDescriptor=merge(f.sourceFactoryEntryChildDescriptor,
                prior==null?"ENTRY_DESCRIPTOR_WEAK_LOST":prior==descriptor?"SAME_REF":"DIFFERENT_REF");
        }
        if(f.sourceFactoryEntryCallbacks<64)f.sourceFactoryEntryCallbacks++;
    }
    /** c.for return, exact descriptor and outer factory identity. */
    synchronized void sourceScopedFactory(Object track,Object source,Object descriptor,
            Object linkAlbum) {
        sourceScopedFactory(track,source,descriptor,linkAlbum,null);
    }
    synchronized void sourceScopedFactory(Object track,Object source,Object descriptor,
            Object linkAlbum,Object factoryResult) {
        Frame f=sourceEpoch(track,linkAlbum,source);
        if(f==null || descriptor==null)return;
        if(f.sourceFactoryCallbacks==0) {
            f.sourceFactoryReturnSequence=nextEventSequence();
            f.sourceFactoryDescriptor=new WeakReference<>(descriptor);
        }
        if(f.sourceFactoryCallbacks<64)f.sourceFactoryCallbacks++;
        f.sourceFactoryChildOrder=merge(f.sourceFactoryChildOrder,
            f.sourceQualifiedChildCount>0?"CHILD_BEFORE_FACTORY":"FACTORY_BEFORE_CHILD");
        if(f.sourceFactoryDescriptor==null)
            f.sourceFactoryDescriptor=new WeakReference<>(descriptor);
        else {
            Object old=f.sourceFactoryDescriptor.get();
            if(old==null)
                f.sourceFactoryChildDescriptor=merge(
                    f.sourceFactoryChildDescriptor,"FACTORY_DESCRIPTOR_WEAK_LOST");
            else if(old!=descriptor)
                f.sourceFactoryChildDescriptor=merge(
                    f.sourceFactoryChildDescriptor,"FACTORY_DESCRIPTOR_CONFLICT");
        }
        if(factoryResult!=null) {
            if(f.sourceFactoryResult==null)f.sourceFactoryResult=new WeakReference<>(factoryResult);
            else {
                Object old=f.sourceFactoryResult.get();
                f.sourceFactoryChildDescriptor=merge(f.sourceFactoryChildDescriptor,
                    old==null?"FACTORY_RESULT_WEAK_LOST":old==factoryResult?"FACTORY_RESULT_SAME_REF":"FACTORY_RESULT_DIFFERENT_REF");
            }
        }
        Object entryDescriptor=f.sourceFactoryEntryDescriptor==null?null:f.sourceFactoryEntryDescriptor.get();
        f.sourceFactoryEntryChildDescriptor=merge(f.sourceFactoryEntryChildDescriptor,
            entryDescriptor==null?"ENTRY_DESCRIPTOR_UNAVAILABLE":
            entryDescriptor==descriptor?"SAME_REF":"DIFFERENT_REF");
        if(f.sourceChildDescriptor!=null) {
            Object child=f.sourceChildDescriptor.get();
            f.sourceFactoryChildDescriptor=merge(f.sourceFactoryChildDescriptor,
                child==null?"CHILD_DESCRIPTOR_WEAK_LOST":
                child==descriptor?"SAME_REF":"DIFFERENT_REF");
        }
        DescriptorObservation d=descriptorObservation(descriptor,false);
        f.sourceFactoryCtor=merge(f.sourceFactoryCtor,
            d==null?"NOT_OBSERVED":d.conflict?"CONFLICT":
            d.constructed?"CONSTRUCTED":"CONSTRUCTOR_NOT_OBSERVED");
        f.sourceFactoryBuilder=merge(f.sourceFactoryBuilder,
            d==null?"NOT_OBSERVED":d.conflict?"CONFLICT":
            d.builderReturned?"OBSERVED_AT_FACTORY":"NOT_YET_SEEN");
        f.sourceFactoryAlbum=merge(f.sourceFactoryAlbum,
            albumRelation(linkAlbum,f.album==null?null:f.album.get()));
    }
    /** First successful original open only; pure reference snapshots, no DataSpec. */
    synchronized void sourceScopedFirstOpenDescriptor(Object track,Object source,
            Object descriptor,Object factory,Object linkAlbum,boolean exactInstance) {
        sourceScopedFirstOpenDescriptor(track,linkAlbum,source,descriptor,factory,null,"NOT_OBSERVED",exactInstance);
    }
    synchronized void sourceScopedFirstOpenDescriptor(Object track,Object album,Object source,
            Object descriptor,Object factory,Object nestedFactory,String nestedFactoryRelation,
            boolean exactInstance) {
        sourceScopedFirstOpenDescriptor(track,album,source,descriptor,factory,nestedFactory,
            nestedFactoryRelation,null,exactInstance);
    }
    synchronized void sourceScopedFirstOpenDescriptor(Object track,Object album,Object source,
            Object descriptor,Object factory,Object nestedFactory,String nestedFactoryRelation,
            Object dataSource,boolean exactInstance) {
        Frame f=sourceEpoch(track,album,source);
        if(f==null || f.sourceFirstOpenDescriptorObserved)return;
        f.sourceFirstOpenDescriptorObserved=true;
        f.sourceOpenInstanceRelation=exactInstance?"SAME_REF":"NOT_EXACT";
        f.sourceOpenFactoryPresence=factory==null?"MISSING":"PRESENT";
        f.sourceOpenAlbum=albumRelation(album,f.album==null?null:f.album.get());
        f.sourceOpenFactoryRelation=factory==null?"MISSING":
            f.sourceFactoryResult==null?"FACTORY_RETURN_NOT_OBSERVED":
            f.sourceFactoryResult.get()==null?"FACTORY_RESULT_WEAK_LOST":
            f.sourceFactoryResult.get()==factory?"SAME_REF":"DIFFERENT_REF";
        f.sourceOpenDescriptor=descriptor==null?null:new WeakReference<>(descriptor);
        Object child=f.sourceChildDescriptor==null
            ?null:f.sourceChildDescriptor.get();
        Object factoryDesc=f.sourceFactoryDescriptor==null
            ?null:f.sourceFactoryDescriptor.get();
        f.sourceOpenChildDescriptor=descriptor==null?"DESCRIPTOR_UNAVAILABLE":
            f.sourceChildDescriptor==null?"CHILD_NOT_OBSERVED":
            child==null?"CHILD_WEAK_LOST":
            child==descriptor?"SAME_REF":"DIFFERENT_REF";
        f.sourceOpenFactoryDescriptor=descriptor==null?"DESCRIPTOR_UNAVAILABLE":
            f.sourceFactoryDescriptor==null?"FACTORY_NOT_OBSERVED":
            factoryDesc==null?"FACTORY_WEAK_LOST":
            factoryDesc==descriptor?"SAME_REF":"DIFFERENT_REF";
        sourceScopedNestedFactoryOpen(track,album,source,factory,nestedFactory,dataSource,nestedFactoryRelation);
        f.sourceS02ConstructorLineage=constructorLineageStatus(f,track,album,source,descriptor);
        if("PASS".equals(f.sourceS02ConstructorLineage))setEvidence(f,Stage.S02_DESCRIPTOR,source);
    }

    /**
     * Read-only snapshot at the exact first-open gate, before vendor open().
     * This never promotes S07/S02 and never changes the publisher source.
     */
    synchronized String sourceScopedFirstOpenAttempt(long generation,
            Object track,Object album,Object source,Object dataSource,Object descriptor,
            Object outerFactory,Object nestedFactory,String nestedFactoryRelation,
            String factoryGate,String currentGate,String publisherPeriodGate,
            String publisherItemGate,String uidChildRelation,
            String uidParentPair,String specGate,String armGate) {
        if(generation<0 || track==null || source==null || dataSource==null)
            return "FIRST_OPEN_ATTEMPT_TUPLE_INCOMPLETE";
        Frame f=sourceEpoch(track,album,source);
        if(f==null)return "NO_EXACT_SOURCE_FRAME";
        if(f.invalid || !f.successful || !f.identified || !f.target)
            return "NOT_SUCCESSFUL_OWNER_TARGET_FRAME";
        if(f.sourceFirstOpenAttemptCount==0) {
            f.sourceFirstOpenAttemptCount=1;
            f.sourceFirstOpenAttemptDataSource=new WeakReference<>(dataSource);
            f.sourceFirstOpenAttemptDataSourceRelation=referenceRelation(
                f.sourceNestedBirthSource,dataSource);
            f.sourceFirstOpenAttemptDescriptorChildRelation=referenceRelation(
                f.sourceChildDescriptor,descriptor);
            f.sourceFirstOpenAttemptDescriptorFactoryRelation=referenceRelation(
                f.sourceFactoryDescriptor,descriptor);
            f.sourceFirstOpenAttemptOuterFactoryRelation=referenceRelation(
                f.sourceFactoryResult,outerFactory);
            f.sourceFirstOpenAttemptNestedFactoryRelation=nestedFactory==null
                ?diagnosticStatus(nestedFactoryRelation)
                :referenceRelation(f.sourceNestedBirthFactory,nestedFactory);
            f.sourceFirstOpenAttemptSetterGeneration=f.epoch==generation?"SAME":"DIFFERENT";
            f.sourceFirstOpenAttemptCurrentFrame=!frames.isEmpty()
                && frames.get(frames.size()-1)==f?"LATEST":"NOT_LATEST";
            f.sourceFirstOpenAttemptFactoryGate=diagnosticStatus(factoryGate);
            f.sourceFirstOpenAttemptCurrentGate=diagnosticStatus(currentGate);
            f.sourceFirstOpenAttemptPublisherPeriodGate=diagnosticStatus(publisherPeriodGate);
            f.sourceFirstOpenAttemptPublisherItemGate=diagnosticStatus(publisherItemGate);
            f.sourceFirstOpenAttemptUidChildRelation=diagnosticStatus(uidChildRelation);
            f.sourceFirstOpenAttemptUidParentPair=diagnosticStatus(uidParentPair);
            f.sourceFirstOpenAttemptSpecGate=diagnosticStatus(specGate);
            f.sourceFirstOpenAttemptArmGate=diagnosticStatus(armGate);
            f.sourceFirstOpenOutcome="PENDING";
            return "RECORDED";
        }
        if(f.sourceFirstOpenAttemptCount<64)f.sourceFirstOpenAttemptCount++;
        Object prior=f.sourceFirstOpenAttemptDataSource==null
            ?null:f.sourceFirstOpenAttemptDataSource.get();
        if(prior==null) {
            f.sourceFirstOpenAttemptConflict=true;
            f.sourceFirstOpenAttemptDataSourceRelation="FIRST_ATTEMPT_WEAK_LOST";
            return "FIRST_ATTEMPT_WEAK_LOST";
        }
        if(prior!=dataSource) {
            f.sourceFirstOpenAttemptConflict=true;
            f.sourceFirstOpenAttemptDataSourceRelation="MULTIPLE_DATASOURCES";
            return "MULTIPLE_DATASOURCES";
        }
        return "SAME_DATASOURCE_REOBSERVED";
    }

    synchronized String sourceScopedFirstOpenOutcome(Object track,Object album,
            Object source,Object dataSource,String outcome) {
        Frame f=sourceEpoch(track,album,source);
        if(f==null)return "NO_EXACT_SOURCE_FRAME";
        if(f.sourceFirstOpenAttemptDataSource==null)return "ATTEMPT_NOT_RECORDED";
        Object prior=f.sourceFirstOpenAttemptDataSource.get();
        if(prior==null)return "ATTEMPT_WEAK_LOST";
        if(prior!=dataSource)return "DIFFERENT_DATASOURCE";
        if("PENDING".equals(f.sourceFirstOpenOutcome))
            f.sourceFirstOpenOutcome=diagnosticStatus(outcome);
        return f.sourceFirstOpenOutcome;
    }

    private static String referenceRelation(WeakReference<Object> expected,Object actual) {
        if(expected==null)return "NOT_OBSERVED";
        Object value=expected.get();
        if(value==null)return "WEAK_LOST";
        return value==actual?"SAME_REF":"DIFFERENT_REF";
    }

    private static String diagnosticStatus(String value) {
        return value==null || value.length()==0?"UNAVAILABLE":value;
    }

    synchronized void sourceScopedNestedFactoryBirth(Object track,Object album,Object source,
            Object outerFactory,Object nestedFactory,Object dataSource,boolean exactBirth) {
        Frame f=sourceEpoch(track,album,source);
        if(f==null)return;
        if(f.sourceNestedBirthCount==0) {
            f.sourceNestedBirthSource=dataSource==null?null:new WeakReference<>(dataSource);
            f.sourceNestedBirthOuterFactory=outerFactory==null?null:new WeakReference<>(outerFactory);
            f.sourceNestedBirthFactory=nestedFactory==null?null:new WeakReference<>(nestedFactory);
            f.sourceNestedBirthRelation=exactBirth?"EXACT_BIRTH":"NOT_EXACT";
        } else {
            Object oldSource=f.sourceNestedBirthSource==null?null:f.sourceNestedBirthSource.get();
            Object oldOuter=f.sourceNestedBirthOuterFactory==null?null:f.sourceNestedBirthOuterFactory.get();
            Object oldNested=f.sourceNestedBirthFactory==null?null:f.sourceNestedBirthFactory.get();
            f.sourceNestedBirthRelation=merge(f.sourceNestedBirthRelation,
                oldSource==null || oldOuter==null || oldNested==null?"WEAK_LOST":
                oldSource==dataSource && oldOuter==outerFactory && oldNested==nestedFactory && exactBirth
                    ?"EXACT_BIRTH":"CONFLICT");
        }
        if(f.sourceNestedBirthCount<64)f.sourceNestedBirthCount++;
    }
    synchronized void sourceScopedNestedFactoryOpen(Object track,Object album,Object source,
            Object outerFactory,Object nestedFactory,Object dataSource,String relation) {
        Frame f=sourceEpoch(track,album,source);
        if(f==null)return;
        if(f.sourceNestedOpenCount==0) {
            f.sourceNestedOpenFactory=nestedFactory==null?null:new WeakReference<>(nestedFactory);
            Object birthSource=f.sourceNestedBirthSource==null?null:f.sourceNestedBirthSource.get();
            Object birthOuter=f.sourceNestedBirthOuterFactory==null?null:f.sourceNestedBirthOuterFactory.get();
            Object birthNested=f.sourceNestedBirthFactory==null?null:f.sourceNestedBirthFactory.get();
            if(birthSource==null || birthOuter==null || birthNested==null)
                f.sourceNestedOpenRelation="BIRTH_WEAK_LOST_OR_MISSING";
            else if(birthSource!=dataSource || birthOuter!=outerFactory)
                f.sourceNestedOpenRelation="SOURCE_OR_OUTER_FACTORY_DIFFERENT";
            else if(nestedFactory==null)
                f.sourceNestedOpenRelation="OPEN_NESTED_FACTORY_UNAVAILABLE";
            else f.sourceNestedOpenRelation=birthNested==nestedFactory && "SAME_REF".equals(relation)
                ?"SAME_REF":"DIFFERENT_REF";
        } else {
            Object old=f.sourceNestedOpenFactory==null?null:f.sourceNestedOpenFactory.get();
            f.sourceNestedOpenRelation=merge(f.sourceNestedOpenRelation,
                old==null?"OPEN_FACTORY_WEAK_LOST":old==nestedFactory?"SAME_REF":"DIFFERENT_REF");
        }
        if(f.sourceNestedOpenCount<64)f.sourceNestedOpenCount++;
    }
    /**
     * Read-only proof of the complete original Child -> Descriptor ->
     * Factory -> nested Factory -> exact DataSource birth at the actual
     * first-open boundary. This is a narrow alternative to reflecting a
     * particular wrapper field: every edge is an exact reference, the
     * factory call must occur inside the exact Child callback, and the
     * current successful target setter and prepared Period epoch must agree.
     *
     * It deliberately does not require the later currentCreator Flow callback
     * or a completed DataSource open/read. The caller separately verifies the
     * current publisher Timeline item/PeriodID before allowing the one-shot
     * deferred arm. This method never opens or changes a source.
     */
    synchronized String classifyMode0PreOpenChildFactorySourceChain(
            long generation,Object wrapper,Object track,Object album,Object source,
            Object descriptor,Object outerFactory,Object nestedFactory,Object dataSource) {
        if(generation<0 || wrapper==null || track==null || album==null
                || source==null || descriptor==null || outerFactory==null
                || nestedFactory==null || dataSource==null)
            return "MODE0_PREOPEN_CHAIN_TUPLE_INCOMPLETE";
        Frame f=uniqueTupleEpoch(track,album,source);
        if(f==null)return "MODE0_PREOPEN_CHAIN_TUPLE_NOT_UNIQUE";
        if(frames.isEmpty() || frames.get(frames.size()-1)!=f
                || f.epoch!=generation)
            return "MODE0_PREOPEN_CHAIN_NOT_LATEST_SETTER";
        if(f.invalid || !f.successful || !f.identified || !f.target)
            return "MODE0_PREOPEN_CHAIN_NOT_OWNER_TARGET";
        if(!hasCurrentSuccessfulTupleInSetterGeneration(
                generation,wrapper,track,album,source))
            return "MODE0_PREOPEN_CHAIN_SETTER_NOT_CURRENT";
        if(f.setterWrapper==null || f.setterWrapper.get()!=wrapper)
            return "MODE0_PREOPEN_CHAIN_WRAPPER_MISMATCH";
        if(f.sourceQualifiedChildCount!=1)
            return "MODE0_PREOPEN_CHAIN_CHILD_NOT_UNIQUE";
        if(f.sourceFactoryEntryCallbacks!=1 || f.sourceFactoryCallbacks!=1)
            return "MODE0_PREOPEN_CHAIN_FACTORY_NOT_UNIQUE";
        if(!"CHILD_ENTRY_RETURN".equals(sourceFactoryInvocationOrder(f)))
            return "MODE0_PREOPEN_CHAIN_FACTORY_ORDER_NOT_EXACT";
        if(!"EXACT_FLOW_CREATOR_BIRTH".equals(f.sourceChildTrackAlbumBirth))
            return "MODE0_PREOPEN_CHAIN_CHILD_BIRTH_NOT_EXACT";
        Object childDescriptor=f.sourceChildDescriptor==null
                ?null:f.sourceChildDescriptor.get();
        Object entryDescriptor=f.sourceFactoryEntryDescriptor==null
                ?null:f.sourceFactoryEntryDescriptor.get();
        Object returnedDescriptor=f.sourceFactoryDescriptor==null
                ?null:f.sourceFactoryDescriptor.get();
        boolean exactBuilderLedger=
            "EXACT_DESCRIPTOR_SEEN_IN_BUILDER_LEDGER".equals(f.sourceChildBuilderLedger);
        // BETA91 direct-reference fallback: the separate builder-return hook
        // may be absent, but the selected Child, the unique c.for entry and the
        // c.for return must all carry this exact same Descriptor object. The
        // unique callback/order, setter Album, constructor, nested Factory/
        // DataSource birth and prepared Period checks below remain mandatory.
        // A mixed, ambiguous or different Descriptor never qualifies.
        boolean directChildFactoryDescriptorChain=
            "BUILDER_NOT_ATTESTED".equals(f.sourceChildBuilderLedger)
            && ("MISSING".equals(f.sourceDescriptorBuilderLater)
                || "MATCHED_AFTER_CHILD".equals(f.sourceDescriptorBuilderLater))
            && childDescriptor==descriptor
            && entryDescriptor==descriptor
            && returnedDescriptor==descriptor;
        if(!exactBuilderLedger && !directChildFactoryDescriptorChain)
            return "MODE0_PREOPEN_CHAIN_BUILDER_LEDGER_NOT_EXACT";
        if(!"EXACT_SUCCESSFUL_SETTER_ALBUM".equals(
                f.sourceChildSetterAlbumBridge))
            return "MODE0_PREOPEN_CHAIN_SETTER_ALBUM_NOT_EXACT";
        if(!"SAME_REF".equals(f.sourceChildLinkAlbum)
                || !"SAME_REF".equals(f.sourceChildInputAlbum)
                || !"SAME_REF".equals(f.sourceFactoryAlbum))
            return "MODE0_PREOPEN_CHAIN_ALBUM_REFERENCE_MISMATCH";
        if(!"CONSTRUCTED".equals(f.childDescriptorCtor)
                || !"CONSTRUCTED".equals(f.sourceFactoryCtor))
            return "MODE0_PREOPEN_CHAIN_DESCRIPTOR_CONSTRUCTOR_NOT_EXACT";
        if(childDescriptor!=descriptor || entryDescriptor!=descriptor
                || returnedDescriptor!=descriptor)
            return "MODE0_PREOPEN_CHAIN_DESCRIPTOR_REFERENCE_MISMATCH";
        DescriptorObservation observed=descriptorObservation(descriptor,false);
        if(observed==null || !observed.constructed)
            return "MODE0_PREOPEN_CHAIN_DESCRIPTOR_CONSTRUCTOR_UNAVAILABLE";
        if(observed.conflict)
            return "MODE0_PREOPEN_CHAIN_DESCRIPTOR_CONSTRUCTOR_CONFLICT";
        Object constructorTrack=observed.constructorTrack==null
                ?null:observed.constructorTrack.get();
        Object constructorAlbum=observed.constructorAlbum==null
                ?null:observed.constructorAlbum.get();
        if(observed.constructorTrack==null && observed.constructorAlbum==null) {
            if(!"EXACT_FLOW_CREATOR_BIRTH".equals(f.sourceChildTrackAlbumBirth))
                return "MODE0_PREOPEN_CHAIN_CONSTRUCTOR_TRACK_ALBUM_UNAVAILABLE";
        } else if(constructorTrack==null || constructorAlbum==null) {
            return "MODE0_PREOPEN_CHAIN_CONSTRUCTOR_TRACK_ALBUM_WEAK_LOST";
        } else if(constructorTrack!=track || constructorAlbum!=album) {
            return "MODE0_PREOPEN_CHAIN_CONSTRUCTOR_TRACK_ALBUM_MISMATCH";
        }
        Object observedOuter=f.sourceFactoryResult==null
                ?null:f.sourceFactoryResult.get();
        if(observedOuter!=outerFactory)
            return "MODE0_PREOPEN_CHAIN_OUTER_FACTORY_MISMATCH";
        if(f.sourceNestedBirthCount!=1
                || !"EXACT_BIRTH".equals(f.sourceNestedBirthRelation))
            return "MODE0_PREOPEN_CHAIN_NESTED_FACTORY_BIRTH_NOT_EXACT";
        Object birthSource=f.sourceNestedBirthSource==null
                ?null:f.sourceNestedBirthSource.get();
        Object birthOuter=f.sourceNestedBirthOuterFactory==null
                ?null:f.sourceNestedBirthOuterFactory.get();
        Object birthNested=f.sourceNestedBirthFactory==null
                ?null:f.sourceNestedBirthFactory.get();
        if(birthSource!=dataSource || birthOuter!=outerFactory
                || birthNested!=nestedFactory)
            return "MODE0_PREOPEN_CHAIN_NESTED_FACTORY_SOURCE_MISMATCH";
        if(f.periodEpochMatch==0)
            return "MODE0_PREOPEN_CHAIN_PERIOD_EPOCH_MISSING";
        return "MODE0_PREOPEN_CHILD_DESCRIPTOR_FACTORY_NESTED_SOURCE_CHAIN_EXACT";
    }


    /**
     * A1-513 ID-B read-only variant. It validates the historical setter tuple
     * and the already-recorded child/descriptor/album references without
     * requiring the legacy publisher-ID target flag.
     */
    private static final class A1513IdbChildBindingLedger {
        private static final java.util.WeakHashMap<Frame,String> BY_FRAME=
            new java.util.WeakHashMap<>();
        static synchronized void record(Frame frame,String binding) {
            if(frame==null||binding==null)return;
            String prior=BY_FRAME.get(frame);
            BY_FRAME.put(frame,prior==null||"MISSING".equals(prior)||prior.equals(binding)
                ?binding:"MIXED");
        }
        static synchronized String get(Frame frame) {
            String binding=BY_FRAME.get(frame);
            return binding==null?"MISSING":binding;
        }
    }

    /**
     * A1-518 ID-B ONLY. The QAa constructor and selected child may carry
     * distinct tCa wrappers. The descriptor reference, NOT the constructor
     * wrapper, links the child to its Source. The distinct result is only a
     * provisional birth: ID-B needs the full selected Period/Factory/DataSource
     * chain at renderer read. Never assert these wrappers are equal.
     */
    private String a1518IdbConstructorDescriptorRelation(Frame f,
            Object descriptor,Object selectedWrapper,Object selectedTrack,Object selectedAlbum) {
        if(f==null||descriptor==null||selectedWrapper==null
                ||selectedTrack==null||selectedAlbum==null)
            return "A1518_IDB_CONSTRUCTOR_INPUT_INCOMPLETE";
        DescriptorObservation d=descriptorObservation(descriptor,false);
        if(d==null||!d.constructed)
            return "A1518_IDB_DESCRIPTOR_CONSTRUCTOR_NOT_OBSERVED";
        if(d.conflict)return "A1518_IDB_DESCRIPTOR_CONSTRUCTOR_CONFLICT";
        Object ctorWrapper=d.constructorWrapper==null?null:d.constructorWrapper.get();
        if(ctorWrapper==null)return "A1518_IDB_CONSTRUCTOR_WRAPPER_REFERENCE_LOST";
        boolean trackKnown=d.constructorTrack!=null,albumKnown=d.constructorAlbum!=null;
        if(trackKnown!=albumKnown)
            return "A1518_IDB_CONSTRUCTOR_CREATOR_PAIR_INCOMPLETE";
        if(trackKnown) {
            Object t=d.constructorTrack.get(),a=d.constructorAlbum.get();
            if(t==null||a==null)return "A1518_IDB_CONSTRUCTOR_CREATOR_PAIR_EXPIRED";
            if(t!=selectedTrack||a!=selectedAlbum)
                return "A1518_IDB_CONSTRUCTOR_CREATOR_PAIR_DIFFERENT";
        } else if(!"EXACT_FLOW_CREATOR_BIRTH".equals(f.sourceChildTrackAlbumBirth)
                &&!"EXACT_SOURCE_SETTER_CHILD_BINDING".equals(
                    A1513IdbChildBindingLedger.get(f))) {
            // A1-549: when Child precedes Flow, the exact successful Source
            // setter + unique Child/Descriptor is only a provisional ID-B anchor.
            // The selected-Period caller still rechecks live creator/Flow.
            return "A1518_IDB_SELECTED_CHILD_CREATOR_BIRTH_NOT_EXACT";
        } else {
            A1513IdbChildBindingLedger.record(f,
                "EXACT_FLOW_CREATOR_BIRTH".equals(f.sourceChildTrackAlbumBirth)
                    ?"EXACT_FLOW_CREATOR_BIRTH":"EXACT_SOURCE_SETTER_CHILD_BINDING");
        }
        if(ctorWrapper==selectedWrapper)
            return "SAME_REF".equals(f.childDescriptorWrapper)
                ?"A1518_IDB_SAME_CTOR_AND_CHILD_WRAPPER"
                :"A1518_IDB_SAME_WRAPPER_LEDGER_CONTRADICTION";
        if(!"DIFFERENT_REF".equals(f.childDescriptorWrapper))
            return "A1518_IDB_DISTINCT_CTOR_WRAPPER_LEDGER_CONTRADICTION";
        if(f.sourceQualifiedChildCount!=1||f.sourceChildDescriptor==null
                ||f.sourceChildDescriptor.get()!=descriptor)
            return "A1518_IDB_DISTINCT_CTOR_DESCRIPTOR_SOURCE_NOT_UNIQUE";
        return "A1518_IDB_DISTINCT_CTOR_WRAPPER_SAME_DESCRIPTOR";
    }

    synchronized String sourceSetterAlbumBridgeForA1513IdB(
            long generation,Object track,Object source,Object childWrapper,Object descriptor,
            Object childLinkAlbum,Object childAlbumOrToken,
            Object expectedSetterWrapper,Object expectedSetterAlbum) {
        Frame candidate=frame(generation);
        if(candidate==null)return "A1513_IDB_SETTER_FRAME_UNAVAILABLE";
        if(!candidate.successful)return "A1513_IDB_SETTER_NOT_SUCCESSFUL";
        if(candidate.invalid)return "A1513_IDB_SETTER_FRAME_INVALID";
        if(!hasExactSuccessfulTupleInSetterGeneration(generation,
                expectedSetterWrapper,track,expectedSetterAlbum,source))
            return "A1513_IDB_HISTORICAL_SETTER_TUPLE_NOT_EXACT";
        Object setterWrapper=candidate.setterWrapper==null?null:candidate.setterWrapper.get();
        Object setterTrack=candidate.track==null?null:candidate.track.get();
        Object setterAlbum=candidate.album==null?null:candidate.album.get();
        Object setterSource=candidate.source==null?null:candidate.source.get();
        if(setterWrapper!=expectedSetterWrapper||expectedSetterWrapper!=childWrapper
                ||setterTrack!=track||setterAlbum!=expectedSetterAlbum||setterSource!=source)
            return "A1513_IDB_SETTER_REFERENCE_MISMATCH";
        if(childLinkAlbum==null||childLinkAlbum!=setterAlbum)
            return "A1513_IDB_CHILD_LINK_ALBUM_NOT_EXACT";
        if(childAlbumOrToken!=childWrapper&&childAlbumOrToken!=setterAlbum)
            return "A1513_IDB_CHILD_ALBUM_TOKEN_NOT_EXACT";
        if(candidate.sourceQualifiedChildCount!=1)
            return "A1513_IDB_CHILD_SOURCE_NOT_UNIQUE";
        Object childDescriptor=candidate.sourceChildDescriptor==null
            ?null:candidate.sourceChildDescriptor.get();
        if(childDescriptor!=descriptor||!"CONSTRUCTED".equals(candidate.childDescriptorCtor))
            return "A1513_IDB_CHILD_DESCRIPTOR_NOT_EXACT";
        String ctorRelation=a1518IdbConstructorDescriptorRelation(
            candidate,descriptor,childWrapper,track,childLinkAlbum);
        if(!"A1518_IDB_SAME_CTOR_AND_CHILD_WRAPPER".equals(ctorRelation)
                &&!"A1518_IDB_DISTINCT_CTOR_WRAPPER_SAME_DESCRIPTOR".equals(ctorRelation))
            return ctorRelation;
        if(!"SAME_REF".equals(candidate.sourceChildLinkAlbum))
            return "A1513_IDB_CHILD_LINK_ALBUM_REFERENCE_NOT_EXACT";
        if(!"SAME_REF".equals(candidate.sourceChildInputAlbum)
                &&!"WRAPPER_TOKEN_ONLY".equals(candidate.sourceChildInputAlbum))
            return "A1513_IDB_CHILD_INPUT_ALBUM_REFERENCE_NOT_EXACT";
        // Child may be created before the exact same Track's later Flow emission.
        // This is a provisional ID-B-only anchor; the selected-Period resolver
        // still rechecks the live exact creator/Flow birth before accepting ID-B.
        String childTrackAlbumBinding="EXACT_FLOW_CREATOR_BIRTH".equals(
                candidate.sourceChildTrackAlbumBirth)
            ?"EXACT_FLOW_CREATOR_BIRTH"
            :"UNATTESTED".equals(candidate.sourceChildTrackAlbumBirth)
                ?"EXACT_SOURCE_SETTER_CHILD_BINDING":null;
        if(childTrackAlbumBinding==null)
            return "A1513_IDB_CHILD_TRACK_ALBUM_BINDING_NOT_EXACT";
        A1513IdbChildBindingLedger.record(candidate,childTrackAlbumBinding);
        // A distinct ctor wrapper is provisional, not a confirmed ID-B.
        return "A1518_IDB_DISTINCT_CTOR_WRAPPER_SAME_DESCRIPTOR".equals(ctorRelation)
            ?"A1518_IDB_PROVISIONAL_DISTINCT_CTOR_WRAPPER_EXACT_DESCRIPTOR"
            :"A1513_IDB_EXACT_SUCCESSFUL_SETTER_ALBUM";
    }

    /**
     * A1-513 ID-B read-only variant. It validates the exact historical setter
     * frame for this Source epoch; unlike the audio admission gate it does not
     * require the frame to be latest, identified, or a fixed allowlisted ID.
     * Public-ID provenance is independently required by the Stage-B ID-B join.
     */
    synchronized String classifyA1513IdBSourceFactoryChain(
            long generation,Object wrapper,Object track,Object album,Object source,
            Object descriptor,Object outerFactory,Object nestedFactory,Object dataSource) {
        if(generation<0||wrapper==null||track==null||album==null||source==null
                ||descriptor==null||outerFactory==null||nestedFactory==null||dataSource==null)
            return "A1513_IDB_FACTORY_CHAIN_INPUT_INCOMPLETE";
        Frame f=frame(generation);
        if(f==null||f.epoch!=generation)return "A1513_IDB_HISTORICAL_SETTER_FRAME_NOT_RETAINED";
        if(f.invalid)return "A1513_IDB_HISTORICAL_SETTER_FRAME_INVALID";
        if(!f.successful)return "A1513_IDB_HISTORICAL_SETTER_NOT_SUCCESSFUL";
        if(!hasExactSuccessfulTupleInSetterGeneration(generation,wrapper,track,album,source))
            return "A1513_IDB_HISTORICAL_SETTER_TUPLE_NOT_EXACT";
        if(f.setterWrapper==null||f.setterWrapper.get()!=wrapper
                ||f.track==null||f.track.get()!=track
                ||f.album==null||f.album.get()!=album
                ||f.source==null||f.source.get()!=source)
            return "A1513_IDB_HISTORICAL_SETTER_REFERENCE_MISMATCH";
        if(f.sourceQualifiedChildCount!=1)return "A1513_IDB_CHILD_NOT_UNIQUE";
        if(f.sourceFactoryEntryCallbacks!=1||f.sourceFactoryCallbacks!=1)
            return "A1513_IDB_FACTORY_CALLBACK_NOT_UNIQUE";
        if(!"CHILD_ENTRY_RETURN".equals(sourceFactoryInvocationOrder(f)))
            return "A1513_IDB_FACTORY_ORDER_NOT_EXACT";
        if(!"EXACT_FLOW_CREATOR_BIRTH".equals(f.sourceChildTrackAlbumBirth)
                &&!"EXACT_SOURCE_SETTER_CHILD_BINDING".equals(
                    A1513IdbChildBindingLedger.get(f)))
            return "A1513_IDB_CHILD_CREATOR_BIRTH_NOT_EXACT";
        Object childDescriptor=f.sourceChildDescriptor==null?null:f.sourceChildDescriptor.get();
        Object entryDescriptor=f.sourceFactoryEntryDescriptor==null?null:f.sourceFactoryEntryDescriptor.get();
        Object returnedDescriptor=f.sourceFactoryDescriptor==null?null:f.sourceFactoryDescriptor.get();
        boolean exactBuilderLedger="EXACT_DESCRIPTOR_SEEN_IN_BUILDER_LEDGER".equals(f.sourceChildBuilderLedger);
        boolean directChildFactoryDescriptorChain="BUILDER_NOT_ATTESTED".equals(f.sourceChildBuilderLedger)
            &&("MISSING".equals(f.sourceDescriptorBuilderLater)||"MATCHED_AFTER_CHILD".equals(f.sourceDescriptorBuilderLater))
            &&childDescriptor==descriptor&&entryDescriptor==descriptor&&returnedDescriptor==descriptor;
        if(!exactBuilderLedger&&!directChildFactoryDescriptorChain)
            return "A1513_IDB_BUILDER_DESCRIPTOR_LEDGER_NOT_EXACT";
        // ID-B must not depend on the legacy publisher-ID bridge. Constructor
        // and child wrappers can differ; require exact descriptor identity
        // across original Child, Factory, nested DataSource and selected Period.
        boolean exactChildAlbumInput="SAME_REF".equals(f.sourceChildInputAlbum)
            ||"WRAPPER_TOKEN_ONLY".equals(f.sourceChildInputAlbum);
        if(!"SAME_REF".equals(f.sourceChildLinkAlbum)||!exactChildAlbumInput
                ||!"SAME_REF".equals(f.sourceFactoryAlbum))
            return "A1513_IDB_ALBUM_REFERENCE_MISMATCH";
        if(!"CONSTRUCTED".equals(f.childDescriptorCtor)||!"CONSTRUCTED".equals(f.sourceFactoryCtor))
            return "A1513_IDB_DESCRIPTOR_CONSTRUCTOR_NOT_EXACT";
        if(childDescriptor!=descriptor||entryDescriptor!=descriptor||returnedDescriptor!=descriptor)
            return "A1513_IDB_DESCRIPTOR_REFERENCE_MISMATCH";
        DescriptorObservation observed=descriptorObservation(descriptor,false);
        if(observed==null||!observed.constructed)return "A1513_IDB_DESCRIPTOR_CONSTRUCTOR_UNAVAILABLE";
        if(observed.conflict)return "A1513_IDB_DESCRIPTOR_CONSTRUCTOR_CONFLICT";
        String ctorRelation=a1518IdbConstructorDescriptorRelation(
            f,descriptor,wrapper,track,album);
        if(!"A1518_IDB_SAME_CTOR_AND_CHILD_WRAPPER".equals(ctorRelation)
                &&!"A1518_IDB_DISTINCT_CTOR_WRAPPER_SAME_DESCRIPTOR".equals(ctorRelation))
            return ctorRelation;
        Object observedOuter=f.sourceFactoryResult==null?null:f.sourceFactoryResult.get();
        if(observedOuter!=outerFactory)return "A1513_IDB_OUTER_FACTORY_MISMATCH";
        if(f.sourceNestedBirthCount!=1||!"EXACT_BIRTH".equals(f.sourceNestedBirthRelation))
            return "A1513_IDB_NESTED_FACTORY_BIRTH_NOT_EXACT";
        Object birthSource=f.sourceNestedBirthSource==null?null:f.sourceNestedBirthSource.get();
        Object birthOuter=f.sourceNestedBirthOuterFactory==null?null:f.sourceNestedBirthOuterFactory.get();
        Object birthNested=f.sourceNestedBirthFactory==null?null:f.sourceNestedBirthFactory.get();
        if(birthSource!=dataSource||birthOuter!=outerFactory||birthNested!=nestedFactory)
            return "A1513_IDB_NESTED_FACTORY_DATASOURCE_MISMATCH";
        if(f.periodEpochMatch==0)return "A1513_IDB_PERIOD_EPOCH_NOT_OBSERVED";
        return "A1513_IDB_SOURCE_FACTORY_CHAIN_EXACT";
    }

    private String descriptorConstructorTrackRelation(Frame f) {
        if(f.selectedDescriptor==null)return "DESCRIPTOR_UNAVAILABLE";
        DescriptorObservation d=descriptorObservation(f.selectedDescriptor.get(),false);
        if(d==null || !d.constructed)return "CONSTRUCTOR_NOT_OBSERVED";
        Object track=d.constructorTrack==null?null:d.constructorTrack.get();
        return referenceMatch(track,f.track==null?null:f.track.get());
    }
    private String descriptorConstructorAlbumRelation(Frame f) {
        if(f.selectedDescriptor==null)return "DESCRIPTOR_UNAVAILABLE";
        DescriptorObservation d=descriptorObservation(f.selectedDescriptor.get(),false);
        if(d==null || !d.constructed)return "CONSTRUCTOR_NOT_OBSERVED";
        Object album=d.constructorAlbum==null?null:d.constructorAlbum.get();
        return referenceMatch(album,f.album==null?null:f.album.get());
    }
    private String sourceFactoryInvocationOrder(Frame f) {
        if(f.sourceFactoryEntryCallbacks>1 || f.sourceFactoryCallbacks>1 || f.sourceQualifiedChildCount>1)return "AMBIGUOUS";
        if(f.sourceFactoryEntryCallbacks==0)return "ENTRY_MISSING";
        if(f.sourceFactoryCallbacks==0)return "RETURN_MISSING";
        if(f.sourceQualifiedChildCount==0)return "CHILD_MISSING";
        if(f.sourceFactoryEntrySequence<=0 || f.sourceFactoryReturnSequence<=0
                || f.sourceFactoryEntrySequence>=f.sourceFactoryReturnSequence)return "INVALID_ENTRY_RETURN_ORDER";
        if(f.sourceChildSequence<=0)return "CHILD_ORDER_UNAVAILABLE";
        if(f.sourceChildSequence<f.sourceFactoryEntrySequence)return "CHILD_ENTRY_RETURN";
        if(f.sourceChildSequence<f.sourceFactoryReturnSequence)return "ENTRY_CHILD_RETURN";
        return "ENTRY_RETURN_CHILD";
    }
    private String constructorLineageStatus(Frame f,Object track,Object album,Object source,Object descriptor) {
        if(f.sourceQualifiedChildCount==0)return "CHILD_MISSING";
        if(f.sourceQualifiedChildCount>1)return "CHILD_AMBIGUOUS";
        if(f.sourceFactoryEntryCallbacks==0)return "FACTORY_ENTRY_MISSING";
        if(f.sourceFactoryEntryCallbacks>1)return "FACTORY_ENTRY_AMBIGUOUS";
        if(f.sourceFactoryCallbacks==0)return "FACTORY_RETURN_MISSING";
        if(f.sourceFactoryCallbacks>1)return "FACTORY_RETURN_AMBIGUOUS";
        if(!f.sourceFirstOpenDescriptorObserved)return "FIRST_OPEN_MISSING";
        String order=sourceFactoryInvocationOrder(f);
        if("INVALID_ENTRY_RETURN_ORDER".equals(order) || "AMBIGUOUS".equals(order))return "FACTORY_ORDER_"+order;
        Object child=f.sourceChildDescriptor==null?null:f.sourceChildDescriptor.get();
        Object entry=f.sourceFactoryEntryDescriptor==null?null:f.sourceFactoryEntryDescriptor.get();
        Object returned=f.sourceFactoryDescriptor==null?null:f.sourceFactoryDescriptor.get();
        Object opened=f.sourceOpenDescriptor==null?null:f.sourceOpenDescriptor.get();
        if(child==null || entry==null || returned==null || opened==null)return "DESCRIPTOR_WEAK_LOST";
        if(child!=descriptor || entry!=descriptor || returned!=descriptor || opened!=descriptor)return "DESCRIPTOR_DIFFERENT_REF";
        DescriptorObservation d=descriptorObservation(descriptor,false);
        if(d==null || !d.constructed)return "CONSTRUCTOR_NOT_OBSERVED";
        if(d.conflict)return "CONSTRUCTOR_CONFLICT";
        Object ctorTrack=d.constructorTrack==null?null:d.constructorTrack.get();
        Object ctorAlbum=d.constructorAlbum==null?null:d.constructorAlbum.get();
        f.sourceS02TrackAlbumProof="MISSING";
        if(d.constructorTrack==null && d.constructorAlbum==null) {
            if(!"EXACT_FLOW_CREATOR_BIRTH".equals(f.sourceChildTrackAlbumBirth))
                return "CONSTRUCTOR_TRACK_ALBUM_UNAVAILABLE";
            f.sourceS02TrackAlbumProof="EXACT_CHILD_FLOW_BIRTH";
        } else {
            if(ctorTrack==null || ctorAlbum==null)
                return "CONSTRUCTOR_TRACK_ALBUM_WEAK_LOST";
            if(ctorTrack!=track)return "CONSTRUCTOR_TRACK_DIFFERENT_REF";
            if(ctorAlbum!=album)return "CONSTRUCTOR_ALBUM_DIFFERENT_REF";
            f.sourceS02TrackAlbumProof="CONSTRUCTOR_TRACK_ALBUM";
        }
        if(!"SAME_REF".equals(f.sourceChildLinkAlbum))return "CHILD_ALBUM_"+f.sourceChildLinkAlbum;
        if(!"SAME_REF".equals(f.sourceFactoryAlbum))return "FACTORY_ALBUM_"+f.sourceFactoryAlbum;
        if(!"SAME_REF".equals(f.sourceOpenAlbum))return "OPEN_ALBUM_"+f.sourceOpenAlbum;
        if(!"SAME_REF".equals(f.sourceOpenFactoryRelation))return "OUTER_FACTORY_DIFFERENT_REF";
        if(!"SAME_REF".equals(f.sourceOpenInstanceRelation))return "OPEN_DATASOURCE_DIFFERENT_REF";
        return "PASS";
    }
    private String firstOpenReopenStatus(Frame f) {
        if(f==null || !f.sourceFirstOpenDescriptorObserved || f.originalOpenCount==0)
            return "ORIGINAL_OPEN_MISSING";
        if(f.originalOpenCount>=32)return "REOPEN_COUNT_CAPPED";
        if(f.originalOpenCount>1) {
            // Exo may reopen one DataSource instance for seeks. Accept only
            // same-instance reopens with a stable positive range contract;
            // the first positive read must already have happened before them.
            if(!"SAME_INSTANCE".equals(f.reopenInstance))
                return "REOPEN_INSTANCE_"+f.reopenInstance;
            if(!"SAME".equals(f.lengthRelation))
                return "REOPEN_LENGTH_"+f.lengthRelation;
            if(!"POSITIVE".equals(f.requestLength)
                    || !"POSITIVE".equals(f.openLength))
                return "REOPEN_RANGE_UNPROVEN";
        }
        return "PASS";
    }
    private String sourceS08ChainStatus(Frame f,Object track,Object album,Object source) {
        if(!"PASS".equals(f.sourceS02ConstructorLineage))return "S02_"+f.sourceS02ConstructorLineage;
        if(!"SAME_REF".equals(f.sourceChildLinkAlbum))return "CHILD_ALBUM_"+f.sourceChildLinkAlbum;
        if(!"SAME_REF".equals(f.sourceFactoryAlbum))return "FACTORY_ALBUM_"+f.sourceFactoryAlbum;
        if(!"SAME_REF".equals(f.sourceOpenAlbum))return "OPEN_ALBUM_"+f.sourceOpenAlbum;
        if(!"SAME_TRACK_ALBUM_SOURCE".equals(f.sourceCreatorTupleJoin))return "CREATOR_TUPLE_"+f.sourceCreatorTupleJoin;
        if(!"SAME_REF".equals(f.currentSourceAlbum))return "CREATOR_ALBUM_"+f.currentSourceAlbum;
        if(f.periodEpochMatch==0)return "PERIOD_EPOCH_MISSING";
        if(f.sourceQualifiedOpen==0)return "ORIGINAL_OPEN_MISSING";
        String openStatus=firstOpenReopenStatus(f);
        if(!"PASS".equals(openStatus))return openStatus;
        if(f.sourceQualifiedRead==0 || "MISSING".equals(f.openToFirstRead))return "FIRST_OPEN_POSITIVE_READ_MISSING";
        if(f.sourceNestedBirthCount!=1 || !"EXACT_BIRTH".equals(f.sourceNestedBirthRelation))return "NESTED_FACTORY_BIRTH_"+f.sourceNestedBirthRelation;
        if(f.sourceNestedOpenCount!=1 || !"SAME_REF".equals(f.sourceNestedOpenRelation))return "NESTED_FACTORY_OPEN_"+f.sourceNestedOpenRelation;
        if(!"SAME_REF".equals(f.sourceOpenFactoryRelation))return "OUTER_FACTORY_OPEN_MISMATCH";
        if(!"SAME_REF".equals(f.sourceOpenInstanceRelation))return "OPEN_INSTANCE_MISMATCH";
        String order=sourceFactoryInvocationOrder(f);
        // The pinned signed Child method directly invokes the exact Factory.
        // The Child hook records sourceScopedChild at method entry, before its
        // unchanged chain.proceed(); the Factory hook records Entry before its
        // chain.proceed() and Return after it. Therefore the only valid nested
        // order is Child Entry -> Factory Entry -> Factory Return -> Child Return.
        // This is a chronology correction only; all Album/Source/Read/Renderer
        // identity gates below and above remain mandatory.
        if(!"CHILD_ENTRY_RETURN".equals(order))return "FACTORY_ORDER_"+order;
        return "PASS";
    }
    private void noteBeforeSetter(Stage stage,Object track,Object source) {
        noteBeforeSetter(stage,track,null,source);
    }
    private void noteBeforeSetter(Stage stage,Object track,Object album,Object source) {
        if(stage!=Stage.S02_DESCRIPTOR && stage!=Stage.S03_FACTORY
                && stage!=Stage.S04_CHILD_SOURCE)return;
        for(int i=preSetterEvents.size()-1;i>=0;i--) {
            PreSetterEvent p=preSetterEvents.get(i);
            if(p.track.get()==null)preSetterEvents.remove(i);
            else if(p.stage==stage && p.track.get()==track && p.source.get()==source
                    && (p.album==null?album==null:p.album.get()==album))
                return;
        }
        if(preSetterEvents.size()>=MAX_PRESETTER_EVENTS) {
            preSetterEvents.remove(0);
            rejectedOverCapacity++;
        }
        preSetterEvents.add(new PreSetterEvent(stage,track,album,source));
    }
    private static void setEvidence(Frame f,Stage stage,Object source) {
        State prev=f.stages[stage.ordinal()];
        if(prev==State.AMBIGUOUS || prev==State.ERROR)return;
        Object expected=f.source==null?null:f.source.get();
        State incoming=source==null || expected==null?State.SEEN
            :source==expected?State.SAME_SELECTION:State.AMBIGUOUS;
        if(incoming==State.AMBIGUOUS || prev!=State.SAME_SELECTION)
            f.stages[stage.ordinal()]=incoming;
    }
    private long rejectedOverCapacity;
    private Frame frame(long epoch) {
        for(int i=frames.size()-1;i>=0;i--)
            if(frames.get(i).epoch==epoch)return frames.get(i);
        return null;
    }
    synchronized void begin(long epoch) {
        if(epoch<0)return;
        if(frame(epoch)!=null) {
            frame(epoch).invalid=true;
            return;
        }
        // Never allow an evicted generation to inherit subsequent evidence.
        if(frames.size()>=MAX_SELECTIONS) {
            frames.remove(0);
            rejectedOverCapacity++;
        }
        frames.add(new Frame(epoch));
    }
    synchronized void pending(long epoch,Object track,Object album,Object source) {
        pending(epoch,null,track,album,source);
    }
    synchronized void pending(long epoch,Object wrapper,Object track,Object album,Object source) {
        Frame f=frame(epoch);
        if(f==null || f.invalid || track==null || album==null || source==null)return;
        if(f.track!=null && (f.track.get()!=track || f.album.get()!=album
                || f.source.get()!=source)) {
            f.invalid=true;
            return;
        }
        if(f.setterWrapper!=null && wrapper!=null) {
            Object priorWrapper=f.setterWrapper.get();
            if(priorWrapper==null || priorWrapper!=wrapper) {
                f.invalid=true;
                return;
            }
        }
        f.track=new WeakReference<>(track);
        f.album=new WeakReference<>(album);
        f.source=new WeakReference<>(source);
        if(wrapper!=null)f.setterWrapper=new WeakReference<>(wrapper);
        if(!f.setterSnapshotCaptured) {
            f.setterSnapshotCaptured=true;
            for(Frame prior:frames) {
                if(prior==f)break;
                if(prior.invalid || !prior.successful || prior.track==null
                    || prior.track.get()!=track)continue;
                f.previousSameTrack++;
                Object oldSource=prior.source==null?null:prior.source.get();
                if(oldSource==null)f.previousSourceLost++;
                else if(oldSource==source)f.previousSourceSame++;
                else f.previousSourceOther++;
                Object oldAlbum=prior.album==null?null:prior.album.get();
                if(oldAlbum==null)f.previousAlbumLost++;
                else if(oldAlbum==album)f.previousAlbumSame++;
                else f.previousAlbumOther++;
            }
        }
        // Builder and Exo factory may run before original Player source
        // setter. Retain only bounded weak same-Track observations and
        // resolve their exact source identity now; NEVER pick "last seen".
        for(int i=preSetterEvents.size()-1;i>=0;i--) {
            PreSetterEvent p=preSetterEvents.get(i);
            Object observedTrack=p.track.get();
            if(observedTrack==null) {
                preSetterEvents.remove(i);
            } else if(observedTrack==track) {
                Object beforeSource=p.source.get();
                // Historical same-source evidence is explicitly pre-setter,
                // never a CURRENT epoch or a late S02 promotion.
                Object beforeAlbum=p.album==null?null:p.album.get();
                if(beforeSource!=null && beforeSource==source && beforeAlbum!=null && beforeAlbum==album) {
                    boolean reused=false,expired=false;
                    for(Frame prior:frames) {
                        if(prior==f)break;
                        if(prior.invalid || !prior.successful || prior.track==null || prior.track.get()!=track)continue;
                        Object old=prior.source==null?null:prior.source.get();
                        if(old==null)expired=true;
                        else if(old==source && prior.album!=null && prior.album.get()==album)reused=true;
                    }
                    if(!reused && !expired)bump(f.preSetterSourceEvents,p.stage);
                    if(p.stage!=Stage.S02_DESCRIPTOR && p.stage!=Stage.S08_RENDERER)setEvidence(f,p.stage,beforeSource);
                }
                preSetterEvents.remove(i);
            }
        }
    }
    synchronized void completed(long epoch,boolean succeeded) {
        Frame f=frame(epoch);
        if(f==null)return;
        if(!succeeded || f.invalid || f.track==null || f.source==null
                || f.track.get()==null || f.source.get()==null) {
            f.invalid=true;
            return;
        }
        f.successful=true;
        f.stages[Stage.S05_PLAYER_SETTER.ordinal()]=State.SAME_SELECTION;
        if(f.identified && f.target)
            f.stages[Stage.S01_FILEINFO.ordinal()]=State.SAME_SELECTION;
    }
    /**
     * Late issuer @Query("trackId") may bind its original creator AFTER
     * source selection. A global ISSUER_ASYNC_CREATOR_BOUND counter cannot
     * assert that it belongs to the currently selected source. Upgrade only
     * the read-only provenance of the LATEST exact successful setter tuple
     * whose already observed publisher ID matches this independent API
     * ticket byte-for-byte. Never changes source stages, target, grants or
     * pre-prepare decisions. No original ID is exported.
     */
    /** A1-341: pure read-only reason codes; never promotes a frame or changes issuer provenance. */
    synchronized String classifyExactIssuerForCurrentOriginalSource(
            Object wrapper,Object track,Object album,Object source,String issuerId) {
        if(wrapper==null || track==null || album==null || source==null || issuerId==null)
            return "SOURCE_INPUT_MISSING";
        if(frames.isEmpty())return "NO_CURRENT_SETTER_FRAME";
        Frame f=frames.get(frames.size()-1);
        if(f.invalid || !f.successful)return "CURRENT_SETTER_NOT_SUCCESSFUL";
        if(!f.identified || f.originalPublisherId==null)
            return "CURRENT_SOURCE_ID_UNIDENTIFIED";
        if(!issuerId.equals(f.originalPublisherId))
            return "CURRENT_SOURCE_ISSUER_ID_DIFFERENT";
        if(f.setterWrapper==null || f.setterWrapper.get()!=wrapper)
            return "CURRENT_SETTER_WRAPPER_MISMATCH";
        if(f.track==null || f.track.get()!=track)
            return "CURRENT_SETTER_TRACK_MISMATCH";
        Object currentAlbum=f.album==null?null:f.album.get();
        if(currentAlbum!=album)
            return currentAlbum==wrapper?"CURRENT_SETTER_WRAPPER_TOKEN_NOT_ALBUM":
                "CURRENT_SETTER_ALBUM_MISMATCH";
        if(f.source==null || f.source.get()!=source)
            return "CURRENT_SETTER_SOURCE_MISMATCH";
        if(!"ORIGINAL_CREATOR_KEY".equals(f.idOrigin)
                && !"ISSUER_ASYNC".equals(f.idOrigin))
            return "CURRENT_SETTER_ID_ORIGIN_UNSUPPORTED";
        return "EXACT_CURRENT_ISSUER_GATES_PASS";
    }
    /** Compares the annotated FileInfo issuer only with the selected source's known ID. */
    synchronized String classifyCurrentSourceIssuerRelation(String issuerId) {
        if(issuerId==null || frames.isEmpty())return "CURRENT_SOURCE_ID_UNAVAILABLE";
        Frame f=frames.get(frames.size()-1);
        if(f.invalid || !f.successful || !f.identified || f.originalPublisherId==null)
            return "CURRENT_SOURCE_ID_UNAVAILABLE";
        return issuerId.equals(f.originalPublisherId)
            ?"MATCH_CURRENT_SOURCE_ISSUER_ID":"OTHER_SOURCE_ISSUER_ID";
    }

    synchronized boolean confirmExactIssuerForCurrentOriginalSource(
            Object wrapper,Object track,Object album,Object source,String issuerId) {
        if(wrapper==null || track==null || album==null || source==null
                || issuerId==null || frames.isEmpty())return false;
        Frame f=frames.get(frames.size()-1);
        if(f.invalid || !f.successful || !f.identified
                || !issuerId.equals(f.originalPublisherId)
                || f.setterWrapper==null || f.setterWrapper.get()!=wrapper
                || f.track==null || f.track.get()!=track
                || f.album==null || f.album.get()!=album
                || f.source==null || f.source.get()!=source)
            return false;
        if(!"ORIGINAL_CREATOR_KEY".equals(f.idOrigin)
                && !"ISSUER_ASYNC".equals(f.idOrigin))
            return false; // no mixed/unknown provenance promotion
        f.idOrigin="ISSUER_ASYNC";
        return true;
    }

    synchronized void identified(long epoch,String exactPublisherId) {
        Frame f=frame(epoch);
        if(f==null || f.invalid || exactPublisherId==null)return;
        // Two distinct REAL publisher IDs can both be outside our owner-trial
        // allowlist. Comparing only the boolean f.target would silently
        // accept such a conflicting same-epoch rebinding. Compare the exact
        // original value, and never leak it into exported diagnostics.
        if(f.identified && !exactPublisherId.equals(f.originalPublisherId)) {
            f.invalid=true;
            return;
        }
        f.originalPublisherId=exactPublisherId;
        f.identified=true;
        f.target=TARGET_PUBLISHER_TRACK_ID.equals(exactPublisherId);
        if(f.target) {
            f.stages[Stage.S01_FILEINFO.ordinal()]=f.successful
                ?State.SAME_SELECTION:State.SEEN;
        }
    }
    synchronized void rejected(long epoch) {
        Frame f=frame(epoch);
        if(f!=null)f.invalid=true;
    }
    /**
     * Only exact original objects. No guesses based on trackId alone, title,
     * a sibling source, global counters or previous playback generations.
     * Null source means the stage was seen for the same Track but its actual
     * source binding was not proven; this is SEEN, not SAME_SELECTION.
     */
    synchronized void observe(Stage stage,Object track,Object originalPlayerSource) {
        if(stage==null || stage==Stage.S01_FILEINFO
                || stage==Stage.S05_PLAYER_SETTER || track==null)return;
        Frame match=null;
        int matches=0;
        for(Frame f:frames) {
            if(f.invalid || f.track==null || f.track.get()!=track)continue;
            matches++;
            match=f;
        }
        if(match==null) {
            noteBeforeSetter(stage,track,originalPlayerSource);
            return;
        }
        // Parallel exact-source read-only counter. The strict stage below
        // still rejects reused Track; no promotion is possible from this.
        Frame bySource=uniqueSourceEpoch(track,originalPlayerSource);
        if(bySource!=null)bump(bySource.sourceEvents,stage);
        if(matches!=1) {
            for(Frame f:frames)
                if(!f.invalid && f.track!=null && f.track.get()==track)
                    f.stages[stage.ordinal()]=State.AMBIGUOUS;
            return;
        }
        if(stage!=Stage.S02_DESCRIPTOR && stage!=Stage.S08_RENDERER)setEvidence(match,stage,originalPlayerSource);
    }
    synchronized void observe(Stage stage,Object track,Object album,Object originalPlayerSource) {
        if(stage==null || stage==Stage.S01_FILEINFO || stage==Stage.S05_PLAYER_SETTER || track==null)return;
        Frame match=sourceEpoch(track,album,originalPlayerSource);
        if(match==null) {noteBeforeSetter(stage,track,album,originalPlayerSource);return;}
        bump(match.sourceEvents,stage);
        if(stage!=Stage.S02_DESCRIPTOR && stage!=Stage.S08_RENDERER)setEvidence(match,stage,originalPlayerSource);
    }
    /** Separate from S08: exact current source and successful setter, no late Flow claim. */
    synchronized void currentCreator(Object track,Object album,Object source,int albumReason) {
        if(track==null || album==null || source==null)return;
        Frame one=uniqueTupleEpoch(track,album,source);
        if(one==null) {if(creatorTupleUnresolved<64)creatorTupleUnresolved++;return;}
        if(one.sourceCreatorCallbacks<64)one.sourceCreatorCallbacks++;
        one.sourceCreatorTupleJoin=merge(one.sourceCreatorTupleJoin,"SAME_TRACK_ALBUM_SOURCE");
        one.sourceCreatorChildOrder=merge(one.sourceCreatorChildOrder,
            one.sourceQualifiedChildCount>0?"CHILD_BEFORE_CREATOR":"CREATOR_BEFORE_CHILD");
        one.currentSourceAlbum=merge(one.currentSourceAlbum,
            albumRelation(album,one.album==null?null:one.album.get()));
        if(one.sourceQualifiedChildCount>0)
            one.childLateCreatorAlbum=merge(one.childLateCreatorAlbum,
                albumRelation(album,one.album==null?null:one.album.get()));
        String reason;
        switch(albumReason) {
            case 16: case 20: reason="FLOW_SAME";break;
            case 21: reason="FLOW_TRACK_REUSED_ALBUM";break;
            case 5: case 17: reason="ALBUM_UNSET";break;
            case 7: reason="FLOW_MISSING";break;
            case 18: reason="ALBUM_DIFFERENT";break;
            case 19: reason="REFERENCE_LOST";break;
            case 0: reason="CLASSIFIER_UNAVAILABLE";break;
            case 22: reason="SOURCE_BATCH_EXACT_CURRENT_GENERATION";break;
            default: reason="FLOW_UNRESOLVED";break;
        }
        String status="CURRENT_SETTER_"+reason;
        if(one.currentCreator.equals("MISSING") || one.currentCreator.equals(status))
            one.currentCreator=status;
        else one.currentCreator="MIXED_READS";
    }
    synchronized void observeRendererCurrent(Object track,Object album,Object source) {
        if(track==null || album==null || source==null)return;
        Frame f=uniqueTupleEpoch(track,album,source);
        if(f==null) {if(rendererTupleUnresolved<64)rendererTupleUnresolved++;return;}
        if(f.rendererCurrentCallbacks<64)f.rendererCurrentCallbacks++;
        f.sourceS08CurrentChain=sourceS08ChainStatus(f,track,album,source);
        if("PASS".equals(f.sourceS08CurrentChain))setEvidence(f,Stage.S08_RENDERER,source);
    }

    /** BETA59: proof for the exact existing source; no new audio route. */
    private Frame exactDetailFrame(Object track,Object source) {
        if(track==null || source==null)return null;
        Frame one=null;int n=0;
        for(Frame f:frames) {
            if(f.invalid || !f.successful || f.track==null || f.track.get()!=track)continue;
            one=f;n++;
        }
        if(n>1) {
            for(Frame f:frames)if(!f.invalid && f.track!=null && f.track.get()==track)f.detailAmbiguous=true;
            return null;
        }
        if(one==null || one.source==null || one.source.get()!=source)return null;
        return one.detailAmbiguous?null:one;
    }
    private Frame exactDetailFrame(Object track,Object album,Object source) {
        Frame one=uniqueTupleEpoch(track,album,source);
        if(one==null) {
            for(Frame f:frames) {
                if(f.invalid || !f.successful || f.track==null || f.track.get()!=track)continue;
                if(f.source==null || f.source.get()!=source)continue;
                Object liveAlbum=f.album==null?null:f.album.get();
                if(liveAlbum==null || liveAlbum==album)f.detailAmbiguous=true;
            }
            return null;
        }
        return one.detailAmbiguous?null:one;
    }
    private static String merge(String prior,String next) {
        return "MISSING".equals(prior) || "UNKNOWN".equals(prior) || prior.equals(next)
            ?next:"MIXED";
    }
    enum IdOrigin { UNKNOWN, ISSUER_SCOPED, ISSUER_ASYNC, ORIGINAL_CREATOR_KEY, MIXED }
    enum AlbumScope { ORIGINAL_ALBUM_REF, WRAPPER_TOKEN_ONLY, UNRESOLVED }
    enum ItemRelation { SAME_PARENT_ITEM, DERIVED_CHILD_ITEM, UNRESOLVED }
    enum WarmStatus { NONE, PENDING, OTHER_TRACK, STALE, MPEG_READY, MP4_READY, UNAVAILABLE }
    synchronized void exactChild(Object track,Object source,boolean exactBuilderRef,
            ItemRelation item,AlbumScope album,IdOrigin identity) {
        exactChild(track,null,source,null,exactBuilderRef,item,album,identity);
    }
    synchronized void exactChild(Object track,Object selectedAlbum,Object source,Object descriptor,
            boolean exactBuilderRef,ItemRelation item,AlbumScope album,IdOrigin identity) {
        Frame f=selectedAlbum==null?exactDetailFrame(track,source):exactDetailFrame(track,selectedAlbum,source);
        if(f==null)return;
        if(exactBuilderRef)f.descriptorJoin=merge(f.descriptorJoin,"BUILDER_CHILD_SAME_REF");
        else if(!"BUILDER_CHILD_SAME_REF".equals(f.descriptorJoin))f.descriptorJoin=merge(f.descriptorJoin,"CHILD_REF_ONLY");
        if(descriptor!=null) {
            if(f.sourceChildDescriptor==null)f.sourceChildDescriptor=new WeakReference<>(descriptor);
            else {
                Object prior=f.sourceChildDescriptor.get();
                if(prior==null || prior!=descriptor)
                    f.sourceFactoryChildDescriptor=merge(f.sourceFactoryChildDescriptor,
                        prior==null?"CHILD_DESCRIPTOR_WEAK_LOST":"CHILD_DESCRIPTOR_CONFLICT");
            }
        }
        f.childItem=merge(f.childItem,item.name());
        f.albumScope=merge(f.albumScope,album.name());
        f.idOrigin=merge(f.idOrigin,identity.name());
    }

    /** Separate from S02 and issuer/album proof; never used for admission. */
    synchronized void exactDescriptorChild(Object track,Object source,Object wrapper,Object descriptor) {
        exactDescriptorChild(track,null,source,wrapper,descriptor);
    }
    synchronized void exactDescriptorChild(Object track,Object album,Object source,Object wrapper,Object descriptor) {
        Frame f=album==null?exactDetailFrame(track,source):exactDetailFrame(track,album,source);
        if(f==null || wrapper==null || descriptor==null)return;
        if(f.selectedDescriptor!=null && f.selectedDescriptor.get()!=descriptor) {
            f.descriptorConflict=true;
            return;
        }
        if(f.descriptorConflict)return;
        if(f.selectedDescriptor==null)f.selectedDescriptor=new WeakReference<>(descriptor);
        if(f.descriptorChildCount<64)f.descriptorChildCount++;
        DescriptorObservation entry=descriptorObservation(descriptor,false);
        if(entry!=null)entry.childSeen=true;
        if(entry!=null && entry.constructed && entry.wrapperStatusAtBirth!=Integer.MIN_VALUE) {
            f.ctorFlowReasonAtBirth=merge(f.ctorFlowReasonAtBirth,
                flowReason(entry.wrapperStatusAtBirth));
            f.ctorDescriptorTrackContext=merge(f.ctorDescriptorTrackContext,entry.constructorTrackScope);
            f.ctorDescriptorWrapperContext=merge(f.ctorDescriptorWrapperContext,entry.constructorWrapperScope);
        }
        String birth=entry==null?(descriptorHistoryEvicted?"UNSEEN_EVICTED":"UNSEEN"):
            entry.conflict?"CONFLICT":
            entry.constructed?(entry.builderReturned?"CTOR_AND_BUILDER":"CTOR_ONLY"):
            entry.builderReturned?"BUILDER_ONLY":"UNSEEN";
        String wrapperState="UNSEEN";
        if(entry!=null && entry.constructed) {
            Object observed=entry.constructorWrapper==null?null:entry.constructorWrapper.get();
            wrapperState=entry.conflict?"CONFLICT":observed==null?"REFERENCE_LOST":
                observed==wrapper?"SAME_REF":"DIFFERENT_REF";
        }
        f.descriptorBirth=merge(f.descriptorBirth,birth);
        f.descriptorWrapper=merge(f.descriptorWrapper,wrapperState);
        f.descriptorOrder=merge(f.descriptorOrder,entry==null?"UNSEEN":entry.order);
        f.descriptorChildPhase=merge(f.descriptorChildPhase,
            f.stages[Stage.S06_PERIOD_PREPARE.ordinal()]==State.SAME_SELECTION?
                "PREPARE_ALREADY_OBSERVED":"PREPARE_NOT_YET_OBSERVED");
    }
    synchronized void exactDescriptorFactory(Object track,Object source,Object descriptor,Object factory) {
        exactDescriptorFactory(track,null,source,descriptor,factory);
    }
    synchronized void exactDescriptorFactory(Object track,Object album,Object source,Object descriptor,Object factory) {
        Frame f=album==null?exactDetailFrame(track,source):exactDetailFrame(track,album,source);
        if(f==null || descriptor==null || factory==null || f.descriptorConflict)return;
        if(f.selectedDescriptor==null)return; // child must be independently linked first
        if(f.selectedDescriptor.get()!=descriptor) {
            f.descriptorConflict=true;
            return;
        }
        if(f.descriptorFactoryCount<64)f.descriptorFactoryCount++;
        if(f.selectedFactory==null) {
            f.selectedFactory=new WeakReference<>(factory);
            f.descriptorFactoryRef="FIRST";
        } else {
            Object prior=f.selectedFactory.get();
            String next=prior==null?"REFERENCE_LOST":prior==factory?"SAME_REF":"DIFFERENT_REF";
            if("FIRST".equals(f.descriptorFactoryRef))f.descriptorFactoryRef=next;
            else f.descriptorFactoryRef=merge(f.descriptorFactoryRef,next);
        }
        f.descriptorFactoryPhase=merge(f.descriptorFactoryPhase,
            f.stages[Stage.S06_PERIOD_PREPARE.ordinal()]==State.SAME_SELECTION?
                "PREPARE_ALREADY_OBSERVED":"PREPARE_NOT_YET_OBSERVED");
    }

    /** Separate read-only constructor-vs-selected-child birth evidence: no S02/S08 grant. */
    synchronized void exactCtorChildBirth(Object selectedTrack,Object source,
            String ctorScope,String ctorOwner,String ctorTrack,String ctorFlow,
            String childScope,String childOwner,String childTrack,String childFlow,String pair) {
        exactCtorChildBirth(selectedTrack,null,source,ctorScope,ctorOwner,ctorTrack,ctorFlow,
            childScope,childOwner,childTrack,childFlow,pair);
    }
    synchronized void exactCtorChildBirth(Object selectedTrack,Object album,Object source,
            String ctorScope,String ctorOwner,String ctorTrack,String ctorFlow,
            String childScope,String childOwner,String childTrack,String childFlow,String pair) {
        Frame f=album==null?exactDetailFrame(selectedTrack,source):exactDetailFrame(selectedTrack,album,source);
        if(f==null || f.selectedDescriptor==null || f.descriptorConflict)return;
        f.ctorBirthScope=merge(f.ctorBirthScope,ctorScope);
        f.ctorBirthCreator=merge(f.ctorBirthCreator,ctorOwner);
        f.ctorBirthTrack=merge(f.ctorBirthTrack,ctorTrack);
        f.ctorBirthLaterFlow=merge(f.ctorBirthLaterFlow,ctorFlow);
        f.childBirthScope=merge(f.childBirthScope,childScope);
        f.childBirthCreator=merge(f.childBirthCreator,childOwner);
        f.childBirthTrack=merge(f.childBirthTrack,childTrack);
        f.childBirthLaterFlow=merge(f.childBirthLaterFlow,childFlow);
        f.ctorChildBirthPair=merge(f.ctorChildBirthPair,pair);
    }
    private static String referenceMatch(Object observed,Object expected) {
        if(observed==null)return "UNRESOLVED";
        if(expected==null)return "SELECTED_REFERENCE_UNAVAILABLE";
        return observed==expected?"SAME_REF":"DIFFERENT_REF";
    }
    private static String flowReason(int status) {
        switch(status) {
            case 1:return "ORIGINAL_FLOW_MATCH";
            case 16:return "LATER_FLOW_MATCH";
            case 20:return "BIRTH_FLOW_MATCH";
            case -1:return "ORIGINAL_ALBUM_CONFLICT";
            case 2:return "WRAPPER_NOT_FOUND";
            case 3:return "WRAPPER_AMBIGUOUS";
            case 4:return "TRACK_REFERENCE_LOST";
            case 5:return "WRAPPER_ALBUM_UNSET";
            case 6:return "ALBUM_REFERENCE_LOST";
            case 7:return "TRACK_NOT_IN_FLOW";
            case 8:return "TRACK_ALBUM_UNRESOLVED";
            case 10:return "CREATOR_BIRTH_NOT_OBSERVED";
            case 11:return "OTHER_BIRTH_SCOPE_11";
            case 12:return "CREATOR_NOT_YET_IN_FLOW";
            case 13:return "OTHER_BIRTH_SCOPE_13";
            case 14:return "FLOW_BIRTH_CREATOR_MISSING";
            case 15:return "CREATOR_BIRTH_AMBIGUOUS";
            case 17:return "CREATOR_ALBUM_MISSING";
            case 18:return "CREATOR_ALBUM_DIFFERENT";
            case 19:return "CREATOR_TRACK_NOT_IN_FLOW";
            default:return "UNRECOGNIZED_STATUS";
        }
    }
    /** The caller has already checked the exact selected child/source. Neither
     * historical creator nor later Flow is promoted to edition/renderer proof. */
    synchronized void exactCtorLineage(Object selectedTrack,Object source,Object descriptor,
            Object creatorTrack,Object creatorAlbum,Object flowTrack,Object flowAlbum,
            Object selectedLinkAlbum,int wrapperFlowReason) {
        exactCtorLineage(selectedTrack,null,source,descriptor,creatorTrack,creatorAlbum,
            flowTrack,flowAlbum,selectedLinkAlbum,wrapperFlowReason);
    }
    synchronized void exactCtorLineage(Object selectedTrack,Object album,Object source,Object descriptor,
            Object creatorTrack,Object creatorAlbum,Object flowTrack,Object flowAlbum,
            Object selectedLinkAlbum,int wrapperFlowReason) {
        Frame f=album==null?exactDetailFrame(selectedTrack,source):exactDetailFrame(selectedTrack,album,source);
        if(f==null || descriptor==null || f.selectedDescriptor==null
                || f.selectedDescriptor.get()!=descriptor || f.descriptorConflict)return;
        f.ctorCreatorTrack=merge(f.ctorCreatorTrack,
                referenceMatch(creatorTrack,selectedTrack));
        f.ctorCreatorAlbum=merge(f.ctorCreatorAlbum,
                referenceMatch(creatorAlbum,selectedLinkAlbum));
        f.ctorFlowTrack=merge(f.ctorFlowTrack,
                referenceMatch(flowTrack,selectedTrack));
        f.ctorFlowAlbum=merge(f.ctorFlowAlbum,
                referenceMatch(flowAlbum,selectedLinkAlbum));
        f.ctorFlowReason=merge(f.ctorFlowReason,flowReason(wrapperFlowReason));
    }
    private static String latencyClass(long nanos) {
        if(nanos<0)return "INVALID_MONOTONIC";
        if(nanos<250_000_000L)return "UNDER_250MS";
        if(nanos<1_000_000_000L)return "UNDER_1S";
        if(nanos<3_000_000_000L)return "UNDER_3S";
        return "THREE_PLUS_SECONDS";
    }

    synchronized void warmAtPrepare(long epoch,Object track,Object album,Object source,
            WarmStatus warm) {
        Frame f=frame(epoch);
        if(f==null || f.invalid || !f.successful || f.track==null || f.album==null
                || f.source==null || f.track.get()!=track || f.album.get()!=album
                || f.source.get()!=source || warm==null)return;
        f.warmAtPrepare=merge(f.warmAtPrepare,warm.name());
        if(f.prepareCount==0)f.firstPrepareNanos=monotonicNanos.getAsLong();
        if(f.prepareCount<64)f.prepareCount++;
    }

    private static String positionClass(Long value) {
        return value==null?"UNAVAILABLE":value<0?"INVALID":value==0?"ZERO":"NONZERO";
    }
    private static String lengthClass(Long value) {
        return value==null?"UNAVAILABLE":value < -1?"INVALID":value==-1?"UNKNOWN_LENGTH":
            value==0?"ZERO":"POSITIVE";
    }
    synchronized void originalOpen(Object track,Object source,Object dataSource,
            Long position,Long length,Long returnedLength) {
        originalOpen(track,null,source,dataSource,position,length,returnedLength);
    }
    synchronized void originalOpen(Object track,Object album,Object source,Object dataSource,
            Long position,Long length,Long returnedLength) {
        Frame bySource=sourceEpoch(track,album,source);
        if(bySource!=null && dataSource!=null && bySource.sourceQualifiedOpen<64)
            bySource.sourceQualifiedOpen++;
        Frame f=album==null?exactDetailFrame(track,source):exactDetailFrame(track,album,source);
        if(f==null || dataSource==null || f.originalOpenCount>=32)return;
        if(f.originalOpenCount==0) {
            f.firstPosition=positionClass(position);
            long now=monotonicNanos.getAsLong();
            f.firstOriginalOpenNanos=now;
            f.firstOriginalOpenInstance=new WeakReference<>(dataSource);
            f.prepareToOpen=f.firstPrepareNanos==Long.MIN_VALUE
                ?"PREPARE_NOT_OBSERVED":latencyClass(now-f.firstPrepareNanos);
        }
        else {
            Object prior=f.priorDataSource==null?null:f.priorDataSource.get();
            f.reopenInstance=merge(f.reopenInstance,prior==null?"WEAK_LOST":
                prior==dataSource?"SAME_INSTANCE":"DIFFERENT_INSTANCE");
            String movement=position==null || f.priorPosition==null
                    || position<0 || f.priorPosition<0?"UNAVAILABLE":
                position.equals(f.priorPosition)?"SAME_POSITION":
                position>f.priorPosition?"FORWARD":"BACKWARD";
            f.reopenMovement=merge(f.reopenMovement,movement);
        }
        f.originalOpenCount++;
        f.priorPosition=position;
        f.priorDataSource=new WeakReference<>(dataSource);
        f.requestLength=merge(f.requestLength,lengthClass(length));
        f.openLength=merge(f.openLength,lengthClass(returnedLength));
        String relation=length==null || returnedLength==null || length<0
                || returnedLength<0?"UNAVAILABLE":length.equals(returnedLength)?"SAME":
            returnedLength<length?"SHORTER":"LONGER";
        f.lengthRelation=merge(f.lengthRelation,relation);
    }

    synchronized void originalPositiveRead(Object track,Object source,Object dataSource) {
        originalPositiveRead(track,null,source,dataSource);
    }
    synchronized void originalPositiveRead(Object track,Object album,Object source,Object dataSource) {
        Frame bySource=sourceEpoch(track,album,source);
        if(bySource!=null && dataSource!=null && bySource.sourceQualifiedRead<64)
            bySource.sourceQualifiedRead++;
        Frame f=album==null?exactDetailFrame(track,source):exactDetailFrame(track,album,source);
        if(f==null || dataSource==null || f.firstOriginalOpenNanos==Long.MIN_VALUE
                || !"MISSING".equals(f.openToFirstRead))return;
        // Only positive result on the VERY FIRST successful open instance,
        // before any later reopen. No other source or prefetched sibling.
        if(f.originalOpenCount!=1 || f.firstOriginalOpenInstance==null
                || f.firstOriginalOpenInstance.get()!=dataSource)return;
        f.openToFirstRead=latencyClass(monotonicNanos.getAsLong()-f.firstOriginalOpenNanos);
    }
    private static void detailLine(ArrayList<String> out,String prefix,String key,String value) {
        out.add("event=A1_SOURCE_CONTRACT;origin="+prefix+"_"+key+";error="+value+";thread=OTHER");
    }
    private void exportDetail(ArrayList<String> out,String prefix,Frame f) {
        if(f.invalid || f.detailAmbiguous) {
            detailLine(out,prefix,"DETAIL",f.invalid?"ERROR":"AMBIGUOUS_EPOCH");
            return;
        }
        detailLine(out,prefix,"BUILDER_CHILD",f.descriptorJoin);
        // Keep the new reference ledger separate from strict S02/S08.
        detailLine(out,prefix,"DESCRIPTOR_BIRTH",f.descriptorConflict?"CONFLICT":f.descriptorBirth);
        // The builder may return AFTER the selected child was observed.
        // Show final same-object evidence separately, never promote S02.
        DescriptorObservation current=f.selectedDescriptor==null?null:
            descriptorObservation(f.selectedDescriptor.get(),false);
        String finalBirth=current==null
            ?(f.selectedDescriptor==null?"MISSING":
                descriptorHistoryEvicted?"UNSEEN_EVICTED":"WEAK_OR_UNOBSERVED"):
            current.conflict?"CONFLICT":
            current.constructed?(current.builderReturned?"CTOR_AND_BUILDER":"CTOR_ONLY"):
            current.builderReturned?"BUILDER_ONLY":"UNSEEN";
        detailLine(out,prefix,"DESCRIPTOR_BIRTH_AT_EXPORT",
            f.descriptorConflict?"CONFLICT":finalBirth);
        Object constructorTrack=current==null || current.constructorTrack==null
            ?null:current.constructorTrack.get();
        Object constructorAlbum=current==null || current.constructorAlbum==null
            ?null:current.constructorAlbum.get();
        detailLine(out,prefix,"DESCRIPTOR_CTOR_TRACK_REF",
            f.descriptorConflict?"CONFLICT":referenceMatch(constructorTrack,
                f.track==null?null:f.track.get()));
        detailLine(out,prefix,"DESCRIPTOR_CTOR_ALBUM_REF",
            f.descriptorConflict?"CONFLICT":referenceMatch(constructorAlbum,
                f.album==null?null:f.album.get()));
        detailLine(out,prefix,"BUILDER_RELATIVE_TO_CHILD",f.descriptorConflict?"CONFLICT":
            current==null?"UNOBSERVED":
            !current.builderReturned?"BUILDER_NOT_OBSERVED":
            current.builderAfterChild?"BUILDER_AFTER_CHILD":"BUILDER_BEFORE_OR_AT_CHILD");
        detailLine(out,prefix,"CTOR_WRAPPER",f.descriptorConflict?"CONFLICT":f.descriptorWrapper);
        detailLine(out,prefix,"CTOR_BUILDER_ORDER",f.descriptorConflict?"CONFLICT":f.descriptorOrder);
        detailLine(out,prefix,"CTOR_CREATOR_TRACK",f.descriptorConflict?"CONFLICT":f.ctorCreatorTrack);
        detailLine(out,prefix,"CTOR_CREATOR_ALBUM",f.descriptorConflict?"CONFLICT":f.ctorCreatorAlbum);
        detailLine(out,prefix,"CTOR_FLOW_TRACK",f.descriptorConflict?"CONFLICT":f.ctorFlowTrack);
        detailLine(out,prefix,"CTOR_FLOW_ALBUM",f.descriptorConflict?"CONFLICT":f.ctorFlowAlbum);
        detailLine(out,prefix,"CTOR_FLOW_REASON",f.descriptorConflict?"CONFLICT":f.ctorFlowReason);
        detailLine(out,prefix,"CTOR_FLOW_AT_BIRTH",f.descriptorConflict?"CONFLICT":f.ctorFlowReasonAtBirth);
        detailLine(out,prefix,"CTOR_DESCRIPTOR_TRACK_SCOPE",f.ctorDescriptorTrackContext);
        detailLine(out,prefix,"CTOR_DESCRIPTOR_WRAPPER_SCOPE",f.ctorDescriptorWrapperContext);
        detailLine(out,prefix,"CTOR_BIRTH_SCOPE",f.ctorBirthScope);
        detailLine(out,prefix,"CTOR_BIRTH_CREATOR",f.ctorBirthCreator);
        detailLine(out,prefix,"CTOR_BIRTH_TRACK",f.ctorBirthTrack);
        detailLine(out,prefix,"CTOR_BIRTH_LATER_FLOW",f.ctorBirthLaterFlow);
        detailLine(out,prefix,"CHILD_BIRTH_SCOPE",f.childBirthScope);
        detailLine(out,prefix,"CHILD_BIRTH_CREATOR",f.childBirthCreator);
        detailLine(out,prefix,"CHILD_BIRTH_TRACK",f.childBirthTrack);
        detailLine(out,prefix,"CHILD_BIRTH_LATER_FLOW",f.childBirthLaterFlow);
        detailLine(out,prefix,"CTOR_CHILD_BIRTH_TRACK_PAIR",f.ctorChildBirthPair);
        detailLine(out,prefix,"DESCRIPTOR_CHILD_PHASE",f.descriptorChildPhase);
        detailLine(out,prefix,"DESCRIPTOR_FACTORY_PHASE",f.descriptorFactoryPhase);
        detailLine(out,prefix,"DESCRIPTOR_FACTORY_REF",f.descriptorConflict?"CONFLICT":f.descriptorFactoryRef);
        detailLine(out,prefix,"DESCRIPTOR_CHILD_COUNT",volume(f.descriptorChildCount));
        detailLine(out,prefix,"DESCRIPTOR_FACTORY_COUNT",volume(f.descriptorFactoryCount));
        detailLine(out,prefix,"CHILD_MEDIAITEM",f.childItem);
        detailLine(out,prefix,"ALBUM_SCOPE",f.albumScope);
        detailLine(out,prefix,"ID_PROVENANCE",f.idOrigin);
        detailLine(out,prefix,"WARM_AT_PREPARE",f.warmAtPrepare);
        detailLine(out,prefix,"PREPARE_COUNT",prepareVolume(f.prepareCount));
        detailLine(out,prefix,"PREPARE_TO_FIRST_OPEN",f.prepareToOpen);
        detailLine(out,prefix,"FIRST_OPEN_TO_FIRST_READ",f.openToFirstRead);
        detailLine(out,prefix,"ORIGINAL_OPEN_COUNT",f.originalOpenCount==0?"NONE":
            f.originalOpenCount==1?"ONE":f.originalOpenCount==32?"CAPPED":"REPEATED");
        detailLine(out,prefix,"FIRST_OPEN_REOPEN_CONTRACT",firstOpenReopenStatus(f));
        detailLine(out,prefix,"ORIGINAL_FIRST_POSITION",f.firstPosition);
        detailLine(out,prefix,"ORIGINAL_REQUEST_LENGTH",f.requestLength);
        detailLine(out,prefix,"ORIGINAL_OPEN_LENGTH",f.openLength);
        detailLine(out,prefix,"ORIGINAL_LENGTH_RELATION",f.lengthRelation);
        detailLine(out,prefix,"ORIGINAL_REOPEN_MOVEMENT",f.reopenMovement);
        detailLine(out,prefix,"ORIGINAL_REOPEN_INSTANCE",f.reopenInstance);
    }

    synchronized void observePeriod(long epoch,Object track,Object album,
            Object originalPlayerSource) {
        Frame f=frame(epoch);
        if(f==null || f.invalid || f.track==null || f.album==null
                || f.track.get()!=track || f.album.get()!=album)return;
        if(f.successful && f.source!=null && originalPlayerSource!=null
                && f.source.get()==originalPlayerSource && f.periodEpochMatch<64)
            f.periodEpochMatch++; // exact epoch + album at period callback only
        observe(Stage.S06_PERIOD_PREPARE,track,album,originalPlayerSource);
    }
    // Only describes reference reuse across independently verified 2010 setter
    // epochs. It NEVER resolves S02/S08 or chooses a "current" epoch.
    private String targetReferenceReuse(int kind) {
        Object baseline=null;
        int n=0;
        for(Frame f:frames) {
            if(!f.target || f.invalid || !f.successful)continue;
            Object ref=kind==0?(f.track==null?null:f.track.get()):
                kind==1?(f.source==null?null:f.source.get()):
                (f.album==null?null:f.album.get());
            if(ref==null)return "REFERENCE_UNAVAILABLE";
            if(n>0 && baseline!=ref)return "NOT_ALL_SAME_REFERENCE";
            baseline=ref;
            n++;
        }
        return n<2?"UNDER_TWO_SUCCESSFUL_EPOCHS":"ALL_SAME_REFERENCE";
    }
    private static String availability(WeakReference<Object> ref) {
        return ref==null?"NOT_STORED":ref.get()==null?"WEAK_LOST":"LIVE";
    }
    private static void epochLine(ArrayList<String> out,int session,String name,String value) {
        out.add("event=A1_SOURCE_PROBE;origin=SESSION_"+session+"_"+name
            +";error="+value+";thread=OTHER");
    }
    private static void scopedLine(ArrayList<String> out,int index,String name,String value) {
        out.add("event=A1_SOURCE_PROBE;origin=UNATTRIBUTED_SCOPED_CHILD_"
            +index+"_"+name+";error="+value+";thread=OTHER");
    }
    private static final String[] SCOPED_NAMES = {
        "CTOR_WRAPPER_REF","CTOR_TRACK_SCOPE_AT_CONSTRUCT",
        "CTOR_WRAPPER_SCOPE_AT_CONSTRUCT","CTOR_ORDER","BUILDER_AT_CHILD",
        "CTOR_BIRTH_SCOPE","CTOR_BIRTH_CREATOR","CTOR_BIRTH_TRACK",
        "CTOR_LATER_FLOW","CHILD_BIRTH_SCOPE","CHILD_BIRTH_CREATOR",
        "CHILD_BIRTH_TRACK","CHILD_LATER_FLOW","BIRTH_TRACK_PAIR"
    };
    private static final String[] SCOPED_EPOCH_NAMES={
        "SETTER_TRACK_EPOCHS_AT_CAPTURE","SETTER_EXACT_SOURCE_EPOCHS_AT_CAPTURE",
        "SETTER_OTHER_SOURCE_EPOCHS_AT_CAPTURE","SETTER_EXPIRED_SOURCE_EPOCHS_AT_CAPTURE",
        "SETTER_TARGET_SOURCE_EPOCHS_AT_CAPTURE","SETTER_ALBUM_REF_LIVE_AT_CAPTURE",
        "SETTER_SOURCE_JOIN_AT_CAPTURE","SETTER_ALBUM_RELATION_AT_CAPTURE"
    };
    private static String label(Frame f,Stage stage) {
        State state=f.stages[stage.ordinal()];
        if(f.invalid)return "ERROR";
        return state.name();
    }
    synchronized String[] exportLines() {
        ArrayList<String> out=new ArrayList<>();
        int count=0;
        for(Frame f:frames)if(f.target)count++;
        out.add("event=A1_SOURCE_BATCH;origin=TARGET_2010;error="
            +(count==0?"NO_EXACT_TARGET_ID":count==1?"ONE_SESSION":"MULTIPLE_SESSIONS")
            +";thread=OTHER");
        out.add("event=A1_SOURCE_PROBE;origin=TARGET_TRACK_REF_REUSE;error="
            +targetReferenceReuse(0)+";thread=OTHER");
        out.add("event=A1_SOURCE_PROBE;origin=TARGET_SOURCE_REF_REUSE;error="
            +targetReferenceReuse(1)+";thread=OTHER");
        out.add("event=A1_SOURCE_PROBE;origin=TARGET_ALBUM_REF_REUSE;error="
            +targetReferenceReuse(2)+";thread=OTHER");
        out.add("event=A1_SOURCE_PROBE;origin=CREATOR_TUPLE_UNRESOLVED;error="
            +volume(creatorTupleUnresolved)+";thread=OTHER");
        out.add("event=A1_SOURCE_PROBE;origin=RENDERER_TUPLE_UNRESOLVED;error="
            +volume(rendererTupleUnresolved)+";thread=OTHER");
        out.add("event=A1_SOURCE_PROBE;origin=CURRENT_CREATOR_SOURCE_JOIN;error="
            +creatorSourceJoinLastStatus+";thread=OTHER");
        out.add("event=A1_SOURCE_PROBE;origin=CURRENT_CREATOR_SOURCE_JOIN_REJECTIONS;error="
            +volume(creatorSourceJoinRejected)+";thread=OTHER");
        out.add("event=A1_SOURCE_BATCH;origin=CAPACITY;error="
            +(rejectedOverCapacity==0?"OK":"HISTORY_EVICTED")
            +";thread=OTHER");
        int session=0;
        for(Frame f:frames) {
            if(!f.target)continue; // do not export other songs or their IDs
            session++;
            for(Stage stage:Stage.values()) {
                out.add("event=A1_SOURCE_BATCH;origin=SESSION_"+session+"_"+stage.name()
                    +";error="+label(f,stage)+";thread=OTHER");
            }
            out.add("event=A1_SOURCE_PROBE;origin=SESSION_"+session+"_CURRENT_CREATOR;error="
                +(f.invalid?"ERROR":f.currentCreator)+";thread=OTHER");
            epochLine(out,session,"CURRENT_CREATOR_SOURCE_JOIN",f.currentCreatorSourceJoin);
            epochLine(out,session,"TRACK_REF_AT_EXPORT",availability(f.track));
            epochLine(out,session,"SOURCE_REF_AT_EXPORT",availability(f.source));
            epochLine(out,session,"ALBUM_REF_AT_EXPORT",availability(f.album));
            epochLine(out,session,"PREVIOUS_SAME_TRACK_AT_SETTER",prepareVolume(f.previousSameTrack));
            epochLine(out,session,"PREVIOUS_SOURCE_SAME_AT_SETTER",prepareVolume(f.previousSourceSame));
            epochLine(out,session,"PREVIOUS_SOURCE_OTHER_AT_SETTER",prepareVolume(f.previousSourceOther));
            epochLine(out,session,"PREVIOUS_SOURCE_LOST_AT_SETTER",prepareVolume(f.previousSourceLost));
            epochLine(out,session,"PREVIOUS_ALBUM_SAME_AT_SETTER",prepareVolume(f.previousAlbumSame));
            epochLine(out,session,"PREVIOUS_ALBUM_OTHER_AT_SETTER",prepareVolume(f.previousAlbumOther));
            epochLine(out,session,"PREVIOUS_ALBUM_LOST_AT_SETTER",prepareVolume(f.previousAlbumLost));
            epochLine(out,session,"EPOCH_PREPARE_COUNT",prepareVolume(f.prepareCount));
            epochLine(out,session,"EPOCH_WARM_AT_PREPARE",f.warmAtPrepare);
            for(Stage stage:Stage.values()) {
                if(stage==Stage.S01_FILEINFO || stage==Stage.S05_PLAYER_SETTER)continue;
                epochLine(out,session,"SOURCE_EVENT_"+stage.name(),
                    prepareVolume(f.sourceEvents[stage.ordinal()]));
                if(stage==Stage.S02_DESCRIPTOR || stage==Stage.S03_FACTORY
                        || stage==Stage.S04_CHILD_SOURCE)
                    epochLine(out,session,"PRESETTER_SOURCE_EVENT_"+stage.name(),
                        prepareVolume(f.preSetterSourceEvents[stage.ordinal()]));
            }
            epochLine(out,session,"SOURCE_EXO_OPEN_CALLBACKS",prepareVolume(f.sourceQualifiedOpen));
            epochLine(out,session,"SOURCE_EXO_POSITIVE_READ_CALLBACKS",
                prepareVolume(f.sourceQualifiedRead));
            epochLine(out,session,"PERIOD_EXPLICIT_EPOCH_SOURCE_MATCH",
                prepareVolume(f.periodEpochMatch));
            epochLine(out,session,"SOURCE_CHILD_CALLBACKS",
                prepareVolume(f.sourceQualifiedChildCount));
            epochLine(out,session,"SOURCE_CHILD_LINK_ALBUM",f.sourceChildLinkAlbum);
            epochLine(out,session,"SOURCE_CHILD_SETTER_ALBUM_BRIDGE",
                f.sourceChildSetterAlbumBridge);
            epochLine(out,session,"SOURCE_CHILD_TRACK_ALBUM_BIRTH",f.sourceChildTrackAlbumBirth);
            epochLine(out,session,"ORIGINAL_TOKEN_INDEPENDENT_FLOW_ALBUM_AT_CHILD",
                f.originalTokenIndependentAlbumAtChild);
            epochLine(out,session,"SOURCE_CHILD_INPUT_ALBUM",f.sourceChildInputAlbum);
            epochLine(out,session,"SOURCE_CHILD_BUILDER_LEDGER",f.sourceChildBuilderLedger);
            epochLine(out,session,"SOURCE_CHILD_DESCRIPTOR_CTOR_AT_CHILD",f.childDescriptorCtor);
            epochLine(out,session,"SOURCE_CHILD_DESCRIPTOR_BUILDER_AT_CHILD",f.childDescriptorBuilder);
            epochLine(out,session,"SOURCE_CHILD_DESCRIPTOR_CTOR_WRAPPER",f.childDescriptorWrapper);
            epochLine(out,session,"SOURCE_CHILD_LATE_CREATOR_ALBUM",f.childLateCreatorAlbum);
            epochLine(out,session,"SOURCE_FACTORY_ENTRY_CALLBACKS",prepareVolume(f.sourceFactoryEntryCallbacks));
            epochLine(out,session,"SOURCE_FACTORY_ENTRY_CHILD_DESCRIPTOR",f.sourceFactoryEntryChildDescriptor);
            epochLine(out,session,"SOURCE_FACTORY_ENTRY_TO_RETURN_ORDER",sourceFactoryInvocationOrder(f));
            epochLine(out,session,"SOURCE_FACTORY_CALLBACKS",prepareVolume(f.sourceFactoryCallbacks));
            epochLine(out,session,"SOURCE_FACTORY_CHILD_ORDER",f.sourceFactoryChildOrder);
            epochLine(out,session,"SOURCE_FACTORY_CHILD_DESCRIPTOR",f.sourceFactoryChildDescriptor);
            epochLine(out,session,"SOURCE_FACTORY_DESCRIPTOR_CTOR",f.sourceFactoryCtor);
            epochLine(out,session,"SOURCE_DESCRIPTOR_CTOR_TRACK",f.descriptorConflict?"CONFLICT":
                descriptorConstructorTrackRelation(f));
            epochLine(out,session,"SOURCE_DESCRIPTOR_CTOR_ALBUM",f.descriptorConflict?"CONFLICT":
                descriptorConstructorAlbumRelation(f));
            epochLine(out,session,"SOURCE_FACTORY_DESCRIPTOR_BUILDER",f.sourceFactoryBuilder);
            epochLine(out,session,"SOURCE_FACTORY_ALBUM_AT_CALLBACK",f.sourceFactoryAlbum);
            epochLine(out,session,"SOURCE_DESCRIPTOR_BUILDER_AFTER_CHILD",f.sourceDescriptorBuilderLater);
            epochLine(out,session,"SOURCE_FIRST_OPEN_DESCRIPTOR_CHILD",f.sourceOpenChildDescriptor);
            epochLine(out,session,"SOURCE_FIRST_OPEN_DESCRIPTOR_FACTORY",f.sourceOpenFactoryDescriptor);
            epochLine(out,session,"SOURCE_FIRST_OPEN_FACTORY",f.sourceOpenFactoryPresence);
            epochLine(out,session,"SOURCE_FIRST_OPEN_FACTORY_RELATION",f.sourceOpenFactoryRelation);
            epochLine(out,session,"SOURCE_FIRST_OPEN_ALBUM",f.sourceOpenAlbum);
            epochLine(out,session,"SOURCE_FIRST_OPEN_INSTANCE",f.sourceOpenInstanceRelation);
            epochLine(out,session,"SOURCE_FIRST_OPEN_ATTEMPT_COUNT",
                prepareVolume(f.sourceFirstOpenAttemptCount));
            epochLine(out,session,"SOURCE_FIRST_OPEN_ATTEMPT_DATASOURCE",
                f.sourceFirstOpenAttemptDataSourceRelation);
            epochLine(out,session,"SOURCE_FIRST_OPEN_ATTEMPT_DESCRIPTOR_CHILD",
                f.sourceFirstOpenAttemptDescriptorChildRelation);
            epochLine(out,session,"SOURCE_FIRST_OPEN_ATTEMPT_DESCRIPTOR_FACTORY",
                f.sourceFirstOpenAttemptDescriptorFactoryRelation);
            epochLine(out,session,"SOURCE_FIRST_OPEN_ATTEMPT_OUTER_FACTORY",
                f.sourceFirstOpenAttemptOuterFactoryRelation);
            epochLine(out,session,"SOURCE_FIRST_OPEN_ATTEMPT_NESTED_FACTORY",
                f.sourceFirstOpenAttemptNestedFactoryRelation);
            epochLine(out,session,"SOURCE_FIRST_OPEN_ATTEMPT_SETTER_GENERATION",
                f.sourceFirstOpenAttemptSetterGeneration);
            epochLine(out,session,"SOURCE_FIRST_OPEN_ATTEMPT_CURRENT_FRAME",
                f.sourceFirstOpenAttemptCurrentFrame);
            epochLine(out,session,"SOURCE_FIRST_OPEN_ATTEMPT_FACTORY_GATE",
                f.sourceFirstOpenAttemptFactoryGate);
            epochLine(out,session,"SOURCE_FIRST_OPEN_ATTEMPT_CURRENT_GATE",
                f.sourceFirstOpenAttemptCurrentGate);
            epochLine(out,session,"SOURCE_FIRST_OPEN_ATTEMPT_PUBLISHER_PERIOD_GATE",
                f.sourceFirstOpenAttemptPublisherPeriodGate);
            epochLine(out,session,"SOURCE_FIRST_OPEN_ATTEMPT_PUBLISHER_ITEM_GATE",
                f.sourceFirstOpenAttemptPublisherItemGate);
            epochLine(out,session,"SOURCE_FIRST_OPEN_ATTEMPT_UID_CHILD_RELATION",
                f.sourceFirstOpenAttemptUidChildRelation);
            epochLine(out,session,"SOURCE_FIRST_OPEN_ATTEMPT_UID_PARENT_PAIR",
                f.sourceFirstOpenAttemptUidParentPair);
            epochLine(out,session,"SOURCE_FIRST_OPEN_ATTEMPT_SPEC_GATE",
                f.sourceFirstOpenAttemptSpecGate);
            epochLine(out,session,"SOURCE_FIRST_OPEN_ATTEMPT_ARM_GATE",
                f.sourceFirstOpenAttemptArmGate);
            epochLine(out,session,"SOURCE_FIRST_OPEN_ATTEMPT_OUTCOME",
                f.sourceFirstOpenOutcome);
            epochLine(out,session,"SOURCE_FIRST_OPEN_ATTEMPT_CONFLICT",
                f.sourceFirstOpenAttemptConflict?"YES":"NO");
            epochLine(out,session,"SOURCE_NESTED_FACTORY_BIRTH_COUNT",prepareVolume(f.sourceNestedBirthCount));
            epochLine(out,session,"SOURCE_NESTED_FACTORY_BIRTH",f.sourceNestedBirthRelation);
            epochLine(out,session,"SOURCE_NESTED_FACTORY_OPEN_COUNT",prepareVolume(f.sourceNestedOpenCount));
            epochLine(out,session,"SOURCE_NESTED_FACTORY_OPEN",f.sourceNestedOpenRelation);
            epochLine(out,session,"S02_CONSTRUCTOR_TRACK_ALBUM_LINEAGE",f.sourceS02ConstructorLineage);
            epochLine(out,session,"S02_TRACK_ALBUM_PROOF",f.sourceS02TrackAlbumProof);
            epochLine(out,session,"S08_CURRENT_TRACK_ALBUM_SOURCE_CHAIN",f.sourceS08CurrentChain);
            epochLine(out,session,"S08_GUARDED_RENDERER_CALLBACKS",prepareVolume(f.rendererCurrentCallbacks));
            epochLine(out,session,"CURRENT_CREATOR_EXACT_TUPLE",f.sourceCreatorTupleJoin);
            epochLine(out,session,"SOURCE_JOIN_EXPIRED_ALBUM_PROBES",prepareVolume(f.sourceJoinExpiredAlbumProbes));
            epochLine(out,session,"CURRENT_CREATOR_SOURCE_ALBUM",f.currentSourceAlbum);
            epochLine(out,session,"SOURCE_JOIN_LIVE_PRIOR_PROBES",
                prepareVolume(f.sourceJoinLivePriorProbes));
            epochLine(out,session,"SOURCE_JOIN_EXPIRED_PRIOR_PROBES",
                prepareVolume(f.sourceJoinExpiredPriorProbes));
            epochLine(out,session,"CURRENT_CREATOR_SOURCE_CALLBACKS",
                prepareVolume(f.sourceCreatorCallbacks));
            epochLine(out,session,"SOURCE_CREATOR_CHILD_ORDER",
                f.sourceCreatorChildOrder);
            exportDetail(out,"SESSION_"+session,f);
        }
        // If publisher ID was never attested, still export the two newest
        // unidentified scoped selections. These are NEVER labeled "2010";
        // this prevents the exact diagnostic we need from being empty merely
        // because FileInfo/Flow identity is the broken upstream boundary.
        if(count==0) {
            int unknown=0;
            for(int i=frames.size()-1;i>=0 && unknown<2;i--) {
                Frame f=frames.get(i);
                if(f.identified || f.track==null)continue; // other proven ID hidden
                unknown++;
                for(Stage stage:Stage.values()) {
                    out.add("event=A1_SOURCE_BATCH;origin=UNVERIFIED_SESSION_"
                        +unknown+"_"+stage.name()+";error="+label(f,stage)
                        +";thread=OTHER");
                }
                out.add("event=A1_SOURCE_PROBE;origin=UNVERIFIED_SESSION_"+unknown+
                    "_CURRENT_CREATOR;error="+(f.invalid?"ERROR":f.currentCreator)
                    +";thread=OTHER");
                // Owner's FileInfo/Track ID may be the MISSING upstream link.
                // Keep the new original Token→Flow Album reference witness
                // visible on up to two anonymous sessions, WITHOUT ever
                // attributing them to the target song or promoting S02/S08.
                out.add("event=A1_SOURCE_PROBE;origin=UNVERIFIED_SESSION_"+unknown+
                    "_ORIGINAL_TOKEN_INDEPENDENT_FLOW_ALBUM_AT_CHILD;error="+
                    (f.invalid?"ERROR":f.originalTokenIndependentAlbumAtChild)
                    +";thread=OTHER");
                exportDetail(out,"UNVERIFIED_SESSION_"+unknown,f);
            }
        }
        // BETA64 independent summaries are intentionally NOT 2010 or current
        // epoch claims. Preserve them even if a Track spans three epochs.
        out.add("event=A1_SOURCE_PROBE;origin=UNATTRIBUTED_SCOPED_CHILD_COUNT;error="
            +prepareVolume(scopedChildrenSeen)+";thread=OTHER");
        out.add("event=A1_SOURCE_PROBE;origin=UNATTRIBUTED_SCOPED_CHILD_CAPACITY;error="
            +(scopedChildrenEvicted?"EVICTED":"OK")+";thread=OTHER");
        int scopedIndex=0;
        for(int i=Math.max(0,scopedChildren.size()-6);i<scopedChildren.size();i++) {
            ScopedChild scoped=scopedChildren.get(i);
            scopedIndex++;
            for(int j=0;j<SCOPED_NAMES.length;j++)
                scopedLine(out,scopedIndex,SCOPED_NAMES[j],scoped.categories[j]);
            for(int j=0;j<SCOPED_EPOCH_NAMES.length;j++)
                scopedLine(out,scopedIndex,SCOPED_EPOCH_NAMES[j],
                    scoped.epochAtCapture[j]);
            // Time-relative builder information remains observational, not S02.
            scopedLine(out,scopedIndex,"BUILDER_AFTER_CHILD",
                scoped.born.conflict?"CONFLICT":
                !scoped.born.builderReturned?"BUILDER_NOT_OBSERVED":
                scoped.born.builderAfterChild?"BUILDER_AFTER_CHILD":
                "BUILDER_BEFORE_OR_AT_CHILD");
        }
        // Global counters are explicitly not per-selection identity.
        out.add("event=A1_SOURCE_PROBE;origin=DESCRIPTOR_CTOR_COUNT;error="+volume(constructorCount)+";thread=OTHER");
        out.add("event=A1_SOURCE_PROBE;origin=DESCRIPTOR_BUILDER_COUNT;error="+volume(builderCount)+";thread=OTHER");
        out.add("event=A1_SOURCE_PROBE;origin=DESCRIPTOR_HISTORY;error="+
            (descriptorHistoryEvicted?"EVICTED":"OK")+";thread=OTHER");
        // Process-wide builder callback reasons must never become selected-track proof.
        for(BuilderCause cause:BuilderCause.values()) {
            out.add("event=A1_SOURCE_PROBE;origin=BUILDER_"+cause.name()
                +";error="+volume(builderCounts[cause.ordinal()])+";thread=OTHER");
        }
        out.add("event=A1_SOURCE_PROBE;origin=CURRENT_READ_NO_EXACT_SETTER;error="
            +volume(currentReadNoSetter)+";thread=OTHER");
        out.add("event=A1_SOURCE_BATCH;origin=SOURCE_FIRST;error=NOT_CONNECTED;thread=OTHER");
        out.add("event=A1_SOURCE_BATCH;origin=SEEK;error=NOT_VERIFIED;thread=OTHER");
        return out.toArray(new String[0]);
    }
}
