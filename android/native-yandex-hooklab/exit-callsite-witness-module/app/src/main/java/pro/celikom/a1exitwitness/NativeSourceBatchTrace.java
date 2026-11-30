package pro.celikom.a1exitwitness;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.function.LongSupplier;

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
        DescriptorObservation entry=descriptorObservation(descriptor,true);
        if(entry==null)return;
        if(entry.constructed) {
            // A second observation cannot silently replace the first wrapper.
            if(entry.constructorWrapper==null || entry.constructorWrapper.get()!=wrapper)
                entry.conflict=true;
            return;
        }
        entry.constructed=true;
        entry.wrapperStatusAtBirth=wrapperStatus;
        entry.constructorTrackScope=trackScope==null?"UNOBSERVED":trackScope;
        entry.constructorWrapperScope=wrapperScope==null?"UNOBSERVED":wrapperScope;
        entry.constructorWrapper=new WeakReference<>(wrapper);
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
        final WeakReference<Object> track,source;
        PreSetterEvent(Stage stage,Object track,Object source) {
            this.stage=stage;
            this.track=new WeakReference<>(track);
            this.source=new WeakReference<>(source);
        }
    }
    private final ArrayList<PreSetterEvent> preSetterEvents=new ArrayList<>();
    private static final class Frame {
        final long epoch;
        WeakReference<Object> track,album,source;
        final State[] stages=new State[Stage.values().length];
        // NAV86: parallel SOURCE-qualified witnesses; never read by gates.
        final int[] sourceEvents=new int[Stage.values().length];
        final int[] preSetterSourceEvents=new int[Stage.values().length];
        int sourceQualifiedOpen,sourceQualifiedRead,periodEpochMatch;
        int sourceQualifiedChildCount;
        String sourceChildLinkAlbum="MISSING",sourceChildInputAlbum="MISSING";
        String sourceChildBuilderLedger="MISSING",currentSourceAlbum="MISSING";
        String childDescriptorCtor="MISSING",childDescriptorBuilder="MISSING";
        String childDescriptorWrapper="MISSING",childLateCreatorAlbum="MISSING";
        // NAV89: exact Descriptor->Factory->Child->successful Open ledger, Source scoped.
        // Weak object refs only. No audio, grant, S02 or S08 promotion.
        WeakReference<Object> sourceChildDescriptor,sourceFactoryDescriptor;
        int sourceFactoryCallbacks;
        boolean sourceFirstOpenDescriptorObserved;
        String sourceFactoryChildOrder="MISSING",sourceFactoryChildDescriptor="MISSING";
        String sourceFactoryCtor="MISSING",sourceFactoryBuilder="MISSING";
        String sourceFactoryAlbum="MISSING",sourceDescriptorBuilderLater="MISSING";
        String sourceOpenChildDescriptor="MISSING",sourceOpenFactoryDescriptor="MISSING";
        String sourceOpenFactoryPresence="MISSING",sourceOpenAlbum="MISSING";
        String sourceOpenInstanceRelation="MISSING";
        // NAV87: GC-cleared previous weak refs are NOT live Source duplicates.
        // Counts are observations only, never admission or current playback.
        int sourceJoinLivePriorProbes,sourceJoinExpiredPriorProbes,sourceCreatorCallbacks;
        String sourceCreatorChildOrder="MISSING";
        boolean target,identified,successful,invalid;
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
    private final ArrayList<Frame> frames=new ArrayList<>();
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
        sourceScopedChild(track,source,linkAlbum,childAlbumOrToken,childWrapper,builderLedgerExact,null);
    }
    synchronized void sourceScopedChild(Object track,Object source,Object linkAlbum,
            Object childAlbumOrToken,Object childWrapper,boolean builderLedgerExact,
            Object descriptor) {
        Frame f=uniqueSourceEpoch(track,source);
        if(f==null)return;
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
    /** Existing original signed c.for result, exact original descriptor identity. */
    synchronized void sourceScopedFactory(Object track,Object source,Object descriptor,
            Object linkAlbum) {
        Frame f=uniqueSourceEpoch(track,source);
        if(f==null || descriptor==null)return;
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
        Frame f=uniqueSourceEpoch(track,source);
        if(f==null || f.sourceFirstOpenDescriptorObserved)return;
        f.sourceFirstOpenDescriptorObserved=true;
        f.sourceOpenInstanceRelation=exactInstance?"SAME_REF":"NOT_EXACT";
        f.sourceOpenFactoryPresence=factory==null?"MISSING":"PRESENT";
        f.sourceOpenAlbum=albumRelation(linkAlbum,
            f.album==null?null:f.album.get());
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
    }
    private void noteBeforeSetter(Stage stage,Object track,Object source) {
        if(stage!=Stage.S02_DESCRIPTOR && stage!=Stage.S03_FACTORY
                && stage!=Stage.S04_CHILD_SOURCE)return;
        for(int i=preSetterEvents.size()-1;i>=0;i--) {
            PreSetterEvent p=preSetterEvents.get(i);
            if(p.track.get()==null)preSetterEvents.remove(i);
            else if(p.stage==stage && p.track.get()==track && p.source.get()==source)
                return;
        }
        if(preSetterEvents.size()>=MAX_PRESETTER_EVENTS) {
            preSetterEvents.remove(0);
            rejectedOverCapacity++;
        }
        preSetterEvents.add(new PreSetterEvent(stage,track,source));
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
        Frame f=frame(epoch);
        if(f==null || f.invalid || track==null || album==null || source==null)return;
        if(f.track!=null && (f.track.get()!=track || f.album.get()!=album
                || f.source.get()!=source)) {
            f.invalid=true;
            return;
        }
        f.track=new WeakReference<>(track);
        f.album=new WeakReference<>(album);
        f.source=new WeakReference<>(source);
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
                if(beforeSource!=null && beforeSource==source) {
                    boolean reused=false,expired=false;
                    for(Frame prior:frames) {
                        if(prior==f)break;
                        if(prior.invalid || !prior.successful || prior.track==null
                                || prior.track.get()!=track)continue;
                        Object old=prior.source==null?null:prior.source.get();
                        if(old==null)expired=true;
                        else if(old==source)reused=true;
                    }
                    // A GC-cleared old weak Source cannot be == to the live
                    // callback Source. Count it read-only, with a separate
                    // prior-loss marker from the setter snapshot.
                    if(!reused)bump(f.preSetterSourceEvents,p.stage);
                }
                setEvidence(f,p.stage,beforeSource);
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
    synchronized void identified(long epoch,String exactPublisherId) {
        Frame f=frame(epoch);
        if(f==null || f.invalid || exactPublisherId==null)return;
        if(f.identified && f.target!=TARGET_PUBLISHER_TRACK_ID.equals(exactPublisherId)) {
            f.invalid=true;
            return;
        }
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
        setEvidence(match,stage,originalPlayerSource);
    }
    /** Separate from S08: exact current source and successful setter, no late Flow claim. */
    synchronized void currentCreator(Object track,Object album,Object source,int albumReason) {
        if(track==null || album==null || source==null)return;
        Frame one=null;int n=0;
        for(Frame f:frames) {
            if(f.invalid || !f.successful || f.track==null || f.track.get()!=track)continue;
            one=f;n++;
        }
        if(n==0)return;
        // Exact source plus Album equality, separate from strict currentCreator.
        Frame sourceScoped=uniqueSourceEpoch(track,source);
        if(sourceScoped!=null) {
            if(sourceScoped.sourceCreatorCallbacks<64)sourceScoped.sourceCreatorCallbacks++;
            sourceScoped.sourceCreatorChildOrder=merge(
                sourceScoped.sourceCreatorChildOrder,
                sourceScoped.sourceQualifiedChildCount>0
                    ?"CHILD_BEFORE_CREATOR":"CREATOR_BEFORE_CHILD");
            sourceScoped.currentSourceAlbum=merge(
                sourceScoped.currentSourceAlbum,albumRelation(album,
                    sourceScoped.album==null?null:sourceScoped.album.get()));
            if(sourceScoped.sourceQualifiedChildCount>0)
                sourceScoped.childLateCreatorAlbum=merge(
                    sourceScoped.childLateCreatorAlbum,albumRelation(album,
                        sourceScoped.album==null?null:sourceScoped.album.get()));
        }
        if(n>1) {
            for(Frame f:frames)
                if(!f.invalid && f.track!=null && f.track.get()==track)
                    f.currentCreator="AMBIGUOUS_EPOCH";
            return;
        }
        if(one.album==null || one.source==null
                || one.album.get()!=album || one.source.get()!=source) {
            one.currentCreator="DIFFERENT_SOURCE_OR_ALBUM";
            return;
        }
        String reason;
        switch(albumReason) {
            case 16: case 20: reason="FLOW_SAME";break;
            case 5: case 17: reason="ALBUM_UNSET";break;
            case 7: reason="FLOW_MISSING";break;
            case 18: reason="ALBUM_DIFFERENT";break;
            case 19: reason="REFERENCE_LOST";break;
            case 0: reason="CLASSIFIER_UNAVAILABLE";break;
            default: reason="FLOW_UNRESOLVED";break;
        }
        String status="CURRENT_SETTER_"+reason;
        if(one.currentCreator.equals("MISSING") || one.currentCreator.equals(status))
            one.currentCreator=status;
        else one.currentCreator="MIXED_READS";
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
            for(Frame f:frames)
                if(!f.invalid && f.track!=null && f.track.get()==track)
                    f.detailAmbiguous=true;
            return null;
        }
        if(one==null || one.source==null || one.source.get()!=source)return null;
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
        Frame f=exactDetailFrame(track,source);
        if(f==null)return;
        // Exact builder result == child input == unique selected descriptor.
        // A child-only observation NEVER becomes S02 builder proof.
        if(exactBuilderRef) {
            f.descriptorJoin=merge(f.descriptorJoin,"BUILDER_CHILD_SAME_REF");
            setEvidence(f,Stage.S02_DESCRIPTOR,source);
        } else if(!"BUILDER_CHILD_SAME_REF".equals(f.descriptorJoin)) {
            f.descriptorJoin=merge(f.descriptorJoin,"CHILD_REF_ONLY");
        }
        f.childItem=merge(f.childItem,item.name());
        f.albumScope=merge(f.albumScope,album.name());
        f.idOrigin=merge(f.idOrigin,identity.name());
    }

    /** Separate from S02 and issuer/album proof; never used for admission. */
    synchronized void exactDescriptorChild(Object track,Object source,Object wrapper,Object descriptor) {
        Frame f=exactDetailFrame(track,source);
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
        Frame f=exactDetailFrame(track,source);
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
        Frame f=exactDetailFrame(selectedTrack,source);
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
        Frame f=exactDetailFrame(selectedTrack,source);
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
        Frame bySource=uniqueSourceEpoch(track,source);
        if(bySource!=null && dataSource!=null && bySource.sourceQualifiedOpen<64)
            bySource.sourceQualifiedOpen++;
        Frame f=exactDetailFrame(track,source);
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
        Frame bySource=uniqueSourceEpoch(track,source);
        if(bySource!=null && dataSource!=null && bySource.sourceQualifiedRead<64)
            bySource.sourceQualifiedRead++;
        Frame f=exactDetailFrame(track,source);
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
        observe(Stage.S06_PERIOD_PREPARE,track,originalPlayerSource);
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
            epochLine(out,session,"SOURCE_CHILD_INPUT_ALBUM",f.sourceChildInputAlbum);
            epochLine(out,session,"SOURCE_CHILD_BUILDER_LEDGER",f.sourceChildBuilderLedger);
            epochLine(out,session,"SOURCE_CHILD_DESCRIPTOR_CTOR_AT_CHILD",f.childDescriptorCtor);
            epochLine(out,session,"SOURCE_CHILD_DESCRIPTOR_BUILDER_AT_CHILD",f.childDescriptorBuilder);
            epochLine(out,session,"SOURCE_CHILD_DESCRIPTOR_CTOR_WRAPPER",f.childDescriptorWrapper);
            epochLine(out,session,"SOURCE_CHILD_LATE_CREATOR_ALBUM",f.childLateCreatorAlbum);
            epochLine(out,session,"SOURCE_FACTORY_CALLBACKS",prepareVolume(f.sourceFactoryCallbacks));
            epochLine(out,session,"SOURCE_FACTORY_CHILD_ORDER",f.sourceFactoryChildOrder);
            epochLine(out,session,"SOURCE_FACTORY_CHILD_DESCRIPTOR",f.sourceFactoryChildDescriptor);
            epochLine(out,session,"SOURCE_FACTORY_DESCRIPTOR_CTOR",f.sourceFactoryCtor);
            epochLine(out,session,"SOURCE_FACTORY_DESCRIPTOR_BUILDER",f.sourceFactoryBuilder);
            epochLine(out,session,"SOURCE_FACTORY_ALBUM_AT_CALLBACK",f.sourceFactoryAlbum);
            epochLine(out,session,"SOURCE_DESCRIPTOR_BUILDER_AFTER_CHILD",f.sourceDescriptorBuilderLater);
            epochLine(out,session,"SOURCE_FIRST_OPEN_DESCRIPTOR_CHILD",f.sourceOpenChildDescriptor);
            epochLine(out,session,"SOURCE_FIRST_OPEN_DESCRIPTOR_FACTORY",f.sourceOpenFactoryDescriptor);
            epochLine(out,session,"SOURCE_FIRST_OPEN_FACTORY",f.sourceOpenFactoryPresence);
            epochLine(out,session,"SOURCE_FIRST_OPEN_ALBUM",f.sourceOpenAlbum);
            epochLine(out,session,"SOURCE_FIRST_OPEN_INSTANCE",f.sourceOpenInstanceRelation);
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
