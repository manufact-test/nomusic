package pro.celikom.a1exitwitness;

import pro.celikom.yandex.nativehooklab.NativeSourceGate;
import java.lang.reflect.Field;
import java.lang.ref.WeakReference;
import java.util.concurrent.atomic.AtomicInteger;

/** Real original object references, no original Album/Edition ever asserted. */
public final class NativeRamilTrackOnlyLineageTest {
    private static final class TestPeriod { Object source; }
    private static final class TestWrapper { TestPeriod period; }
    private static final class TestHolder { Object nested; }
    private static final class NestedSourceFactoryFixture { }
    private static final class OuterSourceFactoryFixture {
        final NestedSourceFactoryFixture nested;
        OuterSourceFactoryFixture(NestedSourceFactoryFixture nested) {
            this.nested=nested;
        }
    }

    private static void check(boolean ok,String message) {
        if(!ok)throw new AssertionError(message);
    }
    private static StageBAudioEvidence fresh(String publisherId,Object track,
            Object wrapper,boolean signedConstructor,boolean issuerCalled) {
        StageBAudioEvidence evidence=new StageBAudioEvidence();
        if(issuerCalled) {
            evidence.enterNativeTrackSourceRequest(track,null);
            evidence.onPublisherAnnotatedTrackId(publisherId);
            evidence.exitNativeTrackSourceRequest();
        }
        evidence.enterNativeTcaCreatorOwner(new Object());
        evidence.enterNativeTcaCreatorTrackScope(track,1);
        evidence.onNativeTrackWrapperCreated(wrapper,
            signedConstructor?publisherId:"321321321");
        evidence.exitNativeTcaCreatorTrackScope();
        evidence.exitNativeTcaCreatorOwner();
        return evidence;
    }
    private static int lateFlowRequests(boolean prepareBeforeFlow) {
        final String ramil=NativeTrackIdBetaPolicy.RAMIL_AU;
        StageBAudioEvidence stage=new StageBAudioEvidence(()->1000L);
        Object track=new Object(),album=new Object(),wrapper=new Object();
        Object source=new Object();
        stage.onNativeTrackAlbumConstructed(track,album);
        stage.enterNativeTcaCreatorOwner(new Object());
        stage.enterNativeTcaCreatorTrackScope(track,1);
        stage.onNativeTrackWrapperCreated(wrapper,ramil);
        stage.exitNativeTcaCreatorTrackScope();
        stage.exitNativeTcaCreatorOwner();

        NativeRendererStreamEvidence renderer=new NativeRendererStreamEvidence();
        NativeEarlySourceLifecycleBridge bridge=new NativeEarlySourceLifecycleBridge(
            ()->1000L);
        renderer.setEarlyOriginalSourceEvidence(
            stage::exactCreatorTrackAlbumOrBetaBeforeSourceSet);
        renderer.setExactPublisherTrackIdEvidence(
            stage::exactPublisherTrackIdForCreatorOrBeta);
        renderer.setPublisherTrackIdPendingEvidence(
            stage::mayResolvePublisherTrackIdAfterFlow);
        renderer.setEarlyOriginalSourceObserver(bridge);
        AtomicInteger requests=new AtomicInteger();
        bridge.setLimitedBetaGrantRequester((generation,t,a,s,id)->{
            check(generation==1 && t==track && a==album && s==source
                && ramil.equals(id),"LATE_FLOW_RETAINS_EXACT_ORIGINAL_SETTER");
            requests.incrementAndGet();
        });
        bridge.startForAuthenticatedOwner();
        NativeRendererStreamEvidence.TrackPlayerScope player=
            renderer.enterTrackPlayerSource(wrapper);
        NativeRendererStreamEvidence.EarlyOriginalSourceFrame frame=
            renderer.beginEarlyOriginalSourceSet(source);
        check(frame!=null && frame.track==track && frame.album==album
            && frame.originalPublisherTrackIdCandidate==null
            && frame.publisherTrackIdCandidatePending,
            "CREATOR_KEY_WITHHELD_BUT_EXACT_FLOW_IS_PENDING");
        renderer.finishEarlyOriginalSourceSet(frame,true);
        check(requests.get()==0,"NO_BETA_REQUEST_BEFORE_CREATOR_FLOW");
        if(prepareBeforeFlow)
            bridge.beforeOriginalPeriodPrepare(1,track,album,source,new Object(),null);
        stage.onNativeTrackFlowEmission(track);
        renderer.refreshEarlyOriginalPublisherTrackIdCandidate();
        renderer.exitTrackPlayerSource(player);
        return requests.get();
    }

    private static int lateFlowDuringPrepareWait() {
        final String ramil=NativeTrackIdBetaPolicy.RAMIL_AU;
        StageBAudioEvidence stage=new StageBAudioEvidence(()->1000L);
        Object track=new Object(),album=new Object(),wrapper=new Object();
        Object source=new Object();
        stage.onNativeTrackAlbumConstructed(track,album);
        stage.enterNativeTcaCreatorOwner(new Object());
        stage.enterNativeTcaCreatorTrackScope(track,1);
        stage.onNativeTrackWrapperCreated(wrapper,ramil);
        stage.exitNativeTcaCreatorTrackScope();
        stage.exitNativeTcaCreatorOwner();

        NativeRendererStreamEvidence renderer=new NativeRendererStreamEvidence();
        NativeEarlySourceLifecycleBridge bridge=new NativeEarlySourceLifecycleBridge(
            ()->1000L);
        renderer.setEarlyOriginalSourceEvidence(
            stage::exactCreatorTrackAlbumOrBetaBeforeSourceSet);
        renderer.setExactPublisherTrackIdEvidence(
            stage::exactPublisherTrackIdForCreatorOrBeta);
        renderer.setPublisherTrackIdPendingEvidence(
            stage::mayResolvePublisherTrackIdAfterFlow);
        renderer.setEarlyOriginalSourceObserver(bridge);
        AtomicInteger requests=new AtomicInteger();
        bridge.setLimitedBetaGrantRequester((generation,t,a,s,id)->{
            check(generation==1 && t==track && a==album && s==source
                && ramil.equals(id),"PREPARE_WAIT_USES_EXACT_CREATOR_ID");
            requests.incrementAndGet();
        });
        bridge.startForAuthenticatedOwner();
        NativeRendererStreamEvidence.TrackPlayerScope player=
            renderer.enterTrackPlayerSource(wrapper);
        NativeRendererStreamEvidence.EarlyOriginalSourceFrame frame=
            renderer.beginEarlyOriginalSourceSet(source);
        check(frame!=null && frame.publisherTrackIdCandidatePending,
            "PREPARE_WAIT_HAS_EXACT_PENDING_CREATOR");
        renderer.finishEarlyOriginalSourceSet(frame,true);

        // No independently certified Album/Edition/duration receipt exists,
        // so prepare must not spend time waiting on a trackId-only ticket.
        bridge.awaitLimitedBetaGrantAtPrepare(250);
        stage.onNativeTrackFlowEmission(track);
        renderer.refreshEarlyOriginalPublisherTrackIdCandidate();
        check(requests.get()==0,
            "TRACKID_FLOW_WITHOUT_SEMANTIC_RECEIPT_MUST_NOT_DISPATCH_GRANT_REQUEST");
        renderer.exitTrackPlayerSource(player);
        return requests.get();
    }

    private static void clearWeakFactoryWitnesses(StageBAudioEvidence evidence,
            Object wrapper) {
        try {
            Field linksField=StageBAudioEvidence.class
                .getDeclaredField("nativeTrackSourceLinks");
            linksField.setAccessible(true);
            java.util.List<?> links=(java.util.List<?>)linksField.get(evidence);
            Object found=null;
            for(Object candidate:links) {
                Field wrapperField=candidate.getClass().getDeclaredField("wrapper");
                wrapperField.setAccessible(true);
                WeakReference<?> ref=(WeakReference<?>)wrapperField.get(candidate);
                if(ref!=null && ref.get()==wrapper) {
                    if(found!=null)throw new AssertionError("DUPLICATE_WRAPPER_LINK");
                    found=candidate;
                }
            }
            check(found!=null,"EXACT_WRAPPER_LINK_PRESENT");
            for(String name:new String[]{"descriptor","factoryResult"}) {
                Field field=found.getClass().getDeclaredField(name);
                field.setAccessible(true);
                field.set(found,new WeakReference<Object>(null));
            }
        } catch(ReflectiveOperationException failure) {
            throw new AssertionError("WEAK_FACTORY_WITNESS_FIXTURE",failure);
        }
    }

    private static void clearCreatorProofHistory(StageBAudioEvidence evidence) {
        try {
            for(String name:new String[]{"wrapperBirths","betaTrackIds"}) {
                Field field=StageBAudioEvidence.class.getDeclaredField(name);
                field.setAccessible(true);
                ((java.util.List<?>)field.get(evidence)).clear();
            }
        } catch(ReflectiveOperationException failure) {
            throw new AssertionError("CREATOR_HISTORY_EVICTION_FIXTURE",failure);
        }
    }
    private static void clearCommittedWrapperReference(StageBAudioEvidence evidence) {
        try {
            Field field=StageBAudioEvidence.class.getDeclaredField("committedDataSourceLinks");
            field.setAccessible(true);
            java.util.List<?> links=(java.util.List<?>)field.get(evidence);
            check(links.size()==1,"ONE_COMMITTED_SOURCE_LINK");
            Object saved=links.get(0);
            Field wrapper=saved.getClass().getDeclaredField("wrapper");
            wrapper.setAccessible(true);
            wrapper.set(saved,new WeakReference<Object>(null));
        } catch(ReflectiveOperationException failure) {
            throw new AssertionError("COMMITTED_WRAPPER_WEAK_LOSS_FIXTURE",failure);
        }
    }
    private static void addBetaWrapper(StageBAudioEvidence evidence,String id,
            Object track,Object wrapper) {
        evidence.enterNativeTcaCreatorOwner(new Object());
        evidence.enterNativeTcaCreatorTrackScope(track,1);
        evidence.onNativeTrackWrapperCreated(wrapper,id);
        evidence.exitNativeTcaCreatorTrackScope();
        evidence.exitNativeTcaCreatorOwner();
    }
    private static void committedFirstOpenSurvivesWrapperRecreation(String id) {
        Object track=new Object(),wrapper=new Object(),siblingWrapper=new Object();
        Object descriptor=new Object(),factory=new Object(),dataSource=new Object();
        Object playerSource=new Object();
        StageBAudioEvidence stage=fresh(id,track,wrapper,true,true);
        stage.enterNativePlayerSourceSelection(wrapper,playerSource);
        stage.onNativeExoDescriptorBuiltForCurrentWrapper(descriptor);
        stage.exitNativePlayerSourceSelection();
        stage.onExoFactoryCreated(descriptor,factory);
        stage.onExoSourceInstanceCreated(dataSource,factory);
        Object[] creator=stage.exactFreshCreatorOrBetaAtFirstOpen(dataSource);
        check(creator!=null && creator[0]==wrapper && creator[1]==track
                && creator[2]==wrapper,"NAV59_ORIGINAL_BETA_CREATOR_FOR_COMMIT");
        check(stage.verifyFirstOpenPlayerSourceBinding(dataSource,wrapper,playerSource),
            "NAV61_FIRST_OPEN_PLAYER_SOURCE_MATCH");
        stage.onExoFirstOpenDeferredArmResult(true,dataSource,playerSource,
            wrapper,track,wrapper);
        stage.onExoSourceInstanceOpenAttempt(dataSource);
        stage.onExoSourceInstanceOpen(dataSource);
        stage.onExoSourceInstanceRead(dataSource,7);
        addBetaWrapper(stage,id,track,siblingWrapper);
        clearCreatorProofHistory(stage);
        check(stage.linkedSourceInstanceForCreatorOrBeta(siblingWrapper,playerSource)
                ==dataSource,"NAV59_EXACT_PLAYER_SOURCE_AND_TRACK_SURVIVE_WRAPPER_REBUILD");
        check(String.join("\n",stage.exportLines()).contains(
            "origin=LIVE_PERIOD_SOURCE_COMMITTED_WRAPPER_REBOUND_MATCH;error=ONE"),
            "NAV59_WRAPPER_REBOUND_MATCH_COUNTER");

        Object differentTrack=new Object(),differentWrapper=new Object();
        addBetaWrapper(stage,id,differentTrack,differentWrapper);
        check(stage.linkedSourceInstanceForCreatorOrBeta(differentWrapper,playerSource)==null,
            "NAV59_DIFFERENT_TRACK_CANNOT_BORROW_COMMITTED_DATASOURCE");
        check(stage.linkedSourceInstanceForCreatorOrBeta(siblingWrapper,new Object())==null,
            "NAV59_DIFFERENT_PLAYER_SOURCE_CANNOT_BORROW_COMMITTED_DATASOURCE");
    }

    private static void committedTrackOnlyWhenFlowPrecedesWrapper(String id) {
        Object track=new Object(),wrapper=new Object(),siblingWrapper=new Object();
        Object descriptor=new Object(),factory=new Object(),dataSource=new Object();
        Object playerSource=new Object();
        StageBAudioEvidence stage=new StageBAudioEvidence();
        // Real phone ordering: Track is already in original Flow before tCa
        // creates its wrapper, and this wrapper has no original Album link.
        stage.onNativeTrackFlowEmission(track);
        addBetaWrapper(stage,id,track,wrapper);
        check(stage.exactCreatorTrackAlbumBeforeSourceSet(wrapper)==null,
            "FLOW_AT_BIRTH_DOES_NOT_INVENT_ALBUM");
        Object[] beta=stage.exactBetaCreatorWithoutAlbum(wrapper);
        check(beta!=null && beta[0]==track && beta[1]==wrapper,
            "FLOW_AT_BIRTH_RETAINS_EXACT_TRACK_ONLY_CREATOR");

        stage.enterNativePlayerSourceSelection(wrapper,playerSource);
        stage.onNativeExoDescriptorBuiltForCurrentWrapper(descriptor);
        stage.exitNativePlayerSourceSelection();
        stage.onExoFactoryCreated(descriptor,factory);
        stage.onExoSourceInstanceCreated(dataSource,factory);
        Object[] candidate=stage.exactFreshCreatorOrBetaAtFirstOpen(dataSource);
        check(candidate!=null && candidate[0]==wrapper && candidate[1]==track
                && candidate[2]==wrapper,
            "FLOW_AT_BIRTH_FIRST_OPEN_USES_EXACT_BETA_TOKEN");
        check(stage.verifyFirstOpenPlayerSourceBinding(dataSource,wrapper,playerSource),
            "NAV61_FIRST_OPEN_PLAYER_SOURCE_MATCH");
        stage.onExoFirstOpenDeferredArmResult(true,dataSource,playerSource,
            wrapper,track,wrapper);
        check(String.join("\n",stage.exportLines()).contains(
            "origin=FIRST_OPEN_COMMITTED_LINK_SAVED;error=ONE"),
            "FLOW_AT_BIRTH_COMMITTED_LINK_SAVED");
        stage.onExoSourceInstanceOpenAttempt(dataSource);
        stage.onExoSourceInstanceOpen(dataSource);
        stage.onExoSourceInstanceRead(dataSource,7);
        check(stage.linkedSourceInstanceForCreatorOrBeta(wrapper,playerSource)
                ==dataSource,
            "FLOW_AT_BIRTH_EXACT_PLAYER_SOURCE_RESOLVES_COMMITTED_DATA_SOURCE");

        // Wrapper rebuild is allowed only for the same exact Track-only birth.
        addBetaWrapper(stage,id,track,siblingWrapper);
        check(stage.linkedSourceInstanceForCreatorOrBeta(siblingWrapper,playerSource)
                ==dataSource,
            "FLOW_AT_BIRTH_TRACK_ONLY_WRAPPER_REBOUND_MATCH");
        Object differentTrack=new Object(),differentWrapper=new Object();
        addBetaWrapper(stage,id,differentTrack,differentWrapper);
        check(stage.linkedSourceInstanceForCreatorOrBeta(differentWrapper,playerSource)
                ==null,
            "FLOW_AT_BIRTH_DIFFERENT_TRACK_CANNOT_BORROW_COMMITTED_SOURCE");
        check(stage.linkedSourceInstanceForCreatorOrBeta(siblingWrapper,new Object())
                ==null,
            "FLOW_AT_BIRTH_DIFFERENT_PLAYER_SOURCE_CANNOT_BORROW_COMMITTED_SOURCE");
    }

    private static void committedFirstOpenSurvivesCreatorHistoryEviction(String id) {
        Object track=new Object(),wrapper=new Object(),descriptor=new Object();
        Object factory=new Object(),dataSource=new Object(),playerSource=new Object();
        StageBAudioEvidence committed=fresh(id,track,wrapper,true,true);
        committed.enterNativePlayerSourceSelection(wrapper,playerSource);
        committed.onNativeExoDescriptorBuiltForCurrentWrapper(descriptor);
        committed.exitNativePlayerSourceSelection();
        committed.onExoFactoryCreated(descriptor,factory);
        committed.onExoSourceInstanceCreated(dataSource,factory);
        Object[] creator=committed.exactFreshCreatorOrBetaAtFirstOpen(dataSource);
        check(creator!=null && creator[0]==wrapper && creator[1]==track,
            "NAV56_EXACT_CREATOR_ACCEPTED_BEFORE_FIRST_OPEN");
        check(committed.verifyFirstOpenPlayerSourceBinding(dataSource,wrapper,playerSource),
            "NAV61_HISTORY_EVICTION_FIRST_OPEN_SOURCE_MATCH");
        committed.onExoFirstOpenDeferredArmResult(true,dataSource,playerSource,wrapper,track,wrapper);
        committed.onExoSourceInstanceOpenAttempt(dataSource);
        committed.onExoSourceInstanceOpen(dataSource);
        committed.onExoSourceInstanceRead(dataSource,7);
        committed.enterNativePlayerSourceSelection(wrapper,playerSource);
        committed.onNativeExoDescriptorBuiltForCurrentWrapper(new Object());
        committed.exitNativePlayerSourceSelection();
        clearCreatorProofHistory(committed);
        check(committed.exactCreatorTrackAlbumOrBetaBeforeSourceSet(wrapper)==null,
            "NAV56_TRANSIENT_CREATOR_REGISTRIES_EVICTED");
        check(committed.linkedSourceInstanceForCreatorOrBeta(wrapper)==null,
            "WRAPPER_ONLY_LOOKUP_CANNOT_BORROW_AFTER_DESCRIPTOR_REBUILD");
        clearCommittedWrapperReference(committed);
        check(committed.linkedSourceInstanceForCreatorOrBeta(wrapper,playerSource)==dataSource,
            "NAV59_COMMITTED_DATASOURCE_SURVIVES_COLLECTED_WRAPPER_REFERENCE");
        check(committed.linkedSourceInstanceForCreatorOrBeta(wrapper,new Object())==null,
            "NAV59_DIFFERENT_PLAYER_SOURCE_CANNOT_BORROW_COMMITTED_DATASOURCE");

        Object failedTrack=new Object(),failedWrapper=new Object();
        Object failedDescriptor=new Object(),failedFactory=new Object();
        Object failedSource=new Object(),failedPlayerSource=new Object();
        StageBAudioEvidence failed=fresh(id,failedTrack,failedWrapper,true,true);
        failed.enterNativePlayerSourceSelection(failedWrapper,failedPlayerSource);
        failed.onNativeExoDescriptorBuiltForCurrentWrapper(failedDescriptor);
        failed.exitNativePlayerSourceSelection();
        failed.onExoFactoryCreated(failedDescriptor,failedFactory);
        failed.onExoSourceInstanceCreated(failedSource,failedFactory);
        check(failed.exactFreshCreatorOrBetaAtFirstOpen(failedSource)!=null,
            "NAV56_FAILED_FIXTURE_HAS_EXACT_FIRST_OPEN");
        failed.onExoFirstOpenDeferredArmResult(false,failedSource,failedPlayerSource,failedWrapper,failedTrack,failedWrapper);
        clearCreatorProofHistory(failed);
        check(failed.linkedSourceInstanceForCreatorOrBeta(failedWrapper,failedPlayerSource)==null,
            "NAV56_FAILED_ARM_CANNOT_USE_EVICTED_CREATOR_PROOF");
    }

    private static void pause(long millis) {
        try {Thread.sleep(millis);}
        catch(InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            throw new AssertionError("TEST_INTERRUPTED",interrupted);
        }
    }

    /**
     * A valid signed Retrofit @Query("trackId") value for a different Yandex
     * edition must not disappear just because it is not in our beta trial ID
     * allowlist. It can be bound to the exact original Track+Album birth but
     * it MUST NOT gain the owner-trial alternate-audio permission.
     */
    private static void unlistedIssuerExactOriginalLineage() {
        final String signedId="9753108642";
        check(!NativeTrackIdBetaPolicy.allows(signedId),
            "UNLISTED_ID_IS_NOT_OWNER_APPROVED_BETA");
        Object track=new Object(),album=new Object(),wrapper=new Object();
        StageBAudioEvidence stage=new StageBAudioEvidence(()->1000L);
        // Original issuer API may run on a different Retrofit thread.
        stage.onPublisherAnnotatedTrackId(signedId);
        stage.onNativeTrackAlbumConstructed(track,album);
        stage.enterNativeTcaCreatorOwner(new Object());
        stage.enterNativeTcaCreatorTrackScope(track,1);
        stage.onNativeTrackWrapperCreated(wrapper,signedId);
        stage.exitNativeTcaCreatorTrackScope();
        stage.exitNativeTcaCreatorOwner();
        stage.onNativeTrackFlowEmission(track);
        check(signedId.equals(stage.exactPublisherTrackIdForCreatorOrBeta(
            wrapper,track,album)),
            "SIGNED_UNKNOWN_ID_CAN_FOLLOW_EXACT_ORIGINAL_ALBUM_LINEAGE");
        // The original Player setter may carry this publisher ID and these
        // exact objects without entering the unrelated trial grant path.
        NativeRendererStreamEvidence originalPlayer=new NativeRendererStreamEvidence();
        originalPlayer.setEarlyOriginalSourceEvidence(
            stage::exactCreatorTrackAlbumOrBetaBeforeSourceSet);
        originalPlayer.setExactPublisherTrackIdEvidence(
            stage::exactPublisherTrackIdForCreatorOrBeta);
        Object playerSource=new Object();
        NativeRendererStreamEvidence.TrackPlayerScope selected=
            originalPlayer.enterTrackPlayerSource(wrapper);
        NativeRendererStreamEvidence.EarlyOriginalSourceFrame proof=
            originalPlayer.beginEarlyOriginalSourceSet(playerSource);
        check(proof!=null && proof.track==track && proof.album==album
                && signedId.equals(proof.originalPublisherTrackIdCandidate),
            "UNLISTED_ISSUER_ID_BINDS_EXACT_ORIGINAL_PLAYER_SOURCE");
        originalPlayer.finishEarlyOriginalSourceSet(proof,true);
        originalPlayer.exitTrackPlayerSource(selected);
        check(originalPlayer.exactEarlySetterSourceAtGeneration(playerSource,1)!=null,
            "UNLISTED_ID_NO_STALE_SETTER_REUSE");
        check(stage.exactBetaCreatorWithoutAlbum(wrapper)==null,
            "UNLISTED_ID_NEVER_BECOMES_BETA_TRACK_ONLY_ADMISSION");

        // A different original creator key must not borrow a nearby ticket.
        Object wrongTrack=new Object(),wrongAlbum=new Object(),
            wrongWrapper=new Object();
        StageBAudioEvidence mismatch=new StageBAudioEvidence(()->1000L);
        mismatch.onPublisherAnnotatedTrackId(signedId);
        mismatch.onNativeTrackAlbumConstructed(wrongTrack,wrongAlbum);
        mismatch.enterNativeTcaCreatorOwner(new Object());
        mismatch.enterNativeTcaCreatorTrackScope(wrongTrack,1);
        mismatch.onNativeTrackWrapperCreated(wrongWrapper,"9753108643");
        mismatch.exitNativeTcaCreatorTrackScope();
        mismatch.exitNativeTcaCreatorOwner();
        mismatch.onNativeTrackFlowEmission(wrongTrack);
        check(mismatch.exactPublisherTrackIdForCreatorOrBeta(
            wrongWrapper,wrongTrack,wrongAlbum)==null,
            "ISSUER_TICKET_MUST_EQUAL_EXACT_ORIGINAL_CREATOR_KEY");

        // A handful of unrelated publisher prefetches must not starve
        // the REAL same-key issuer ticket for the selected original Track.
        StageBAudioEvidence prefetched=new StageBAudioEvidence(()->1000L);
        for(int i=0;i<8;i++)
            prefetched.onPublisherAnnotatedTrackId(String.valueOf(9753108700L+i));
        prefetched.onPublisherAnnotatedTrackId(signedId);
        Object selectedTrack=new Object(),selectedAlbum=new Object(),
            selectedWrapper=new Object();
        prefetched.onNativeTrackAlbumConstructed(selectedTrack,selectedAlbum);
        prefetched.enterNativeTcaCreatorOwner(new Object());
        prefetched.enterNativeTcaCreatorTrackScope(selectedTrack,1);
        prefetched.onNativeTrackWrapperCreated(selectedWrapper,signedId);
        prefetched.exitNativeTcaCreatorTrackScope();
        prefetched.exitNativeTcaCreatorOwner();
        prefetched.onNativeTrackFlowEmission(selectedTrack);
        check(signedId.equals(prefetched.exactPublisherTrackIdForCreatorOrBeta(
            selectedWrapper,selectedTrack,selectedAlbum)),
            "SELECTED_ISSUER_ID_SURVIVES_EIGHT_UNRELATED_PREFETCH_IDS");
        // An expired exact-key observation cannot be revived by the Track
        // constructor, even if its key text happens to match.
        java.util.concurrent.atomic.AtomicLong clock=
            new java.util.concurrent.atomic.AtomicLong(1000L);
        StageBAudioEvidence expired=new StageBAudioEvidence(clock::get);
        expired.onPublisherAnnotatedTrackId(signedId);
        clock.set(33_000L);
        Object staleTrack=new Object(),staleAlbum=new Object(),staleWrapper=new Object();
        expired.onNativeTrackAlbumConstructed(staleTrack,staleAlbum);
        expired.enterNativeTcaCreatorOwner(new Object());
        expired.enterNativeTcaCreatorTrackScope(staleTrack,1);
        expired.onNativeTrackWrapperCreated(staleWrapper,signedId);
        expired.exitNativeTcaCreatorTrackScope();
        expired.exitNativeTcaCreatorOwner();
        expired.onNativeTrackFlowEmission(staleTrack);
        check(expired.exactPublisherTrackIdForCreatorOrBeta(
            staleWrapper,staleTrack,staleAlbum)==null,
            "EXPIRED_ISSUER_TICKET_NEVER_ATTESTS_NEW_SOURCE");

        // No API ticket: an unapproved random creator key cannot self-attest.
        Object noTrack=new Object(),noAlbum=new Object(),
            noWrapper=new Object();
        StageBAudioEvidence noIssuer=new StageBAudioEvidence(()->1000L);
        noIssuer.onNativeTrackAlbumConstructed(noTrack,noAlbum);
        noIssuer.enterNativeTcaCreatorOwner(new Object());
        noIssuer.enterNativeTcaCreatorTrackScope(noTrack,1);
        noIssuer.onNativeTrackWrapperCreated(noWrapper,signedId);
        noIssuer.exitNativeTcaCreatorTrackScope();
        noIssuer.exitNativeTcaCreatorOwner();
        noIssuer.onNativeTrackFlowEmission(noTrack);
        check(noIssuer.exactPublisherTrackIdForCreatorOrBeta(
            noWrapper,noTrack,noAlbum)==null,
            "NO_ISSUER_NO_UNLISTED_ID_PROMOTION");
    }


    /**
     * BETA86 regression: an original async FileInfo ticket can arrive after
     * the selected original setter and its last first-open callback. No new
     * Player/Factory event is required to upgrade READ-ONLY provenance.
     */
    private static void lateUnscopedIssuerReconcilesOnlyCurrentSource() {
        // The bounded source report exports only the owner's 2010 test ID.
        final String signedId=NativeSourceBatchTrace.TARGET_PUBLISHER_TRACK_ID;
        final java.util.concurrent.atomic.AtomicLong clock=
            new java.util.concurrent.atomic.AtomicLong(1000L);
        Object track=new Object(),album=new Object(),wrapper=new Object(),
            source=new Object(),descriptor=new Object();
        StageBAudioEvidence stage=new StageBAudioEvidence(clock::get);
        NativeSourceBatchTrace trace=new NativeSourceBatchTrace(clock::get);
        stage.setSourceBatchTrace(trace);
        stage.onNativeTrackAlbumConstructed(track,album);
        stage.enterNativeTcaCreatorOwner(new Object());
        stage.enterNativeTcaCreatorTrackScope(track,1);
        stage.onNativeTrackWrapperCreated(wrapper,signedId);
        stage.exitNativeTcaCreatorTrackScope();
        stage.exitNativeTcaCreatorOwner();
        stage.onNativeTrackFlowEmission(track);
        stage.enterNativePlayerSourceSelection(wrapper,source);
        stage.onNativeExoDescriptorBuiltForCurrentWrapper(descriptor);
        stage.exitNativePlayerSourceSelection();
        trace.begin(86);
        trace.pending(86,wrapper,track,album,source);
        trace.identified(86,signedId);
        trace.completed(86,true);
        trace.exactChild(track,album,source,null,false,
            NativeSourceBatchTrace.ItemRelation.DERIVED_CHILD_ITEM,
            NativeSourceBatchTrace.AlbumScope.ORIGINAL_ALBUM_REF,
            NativeSourceBatchTrace.IdOrigin.ORIGINAL_CREATOR_KEY);
        check(String.join("\\n",trace.exportLines()).contains(
            "SESSION_1_ID_PROVENANCE;error=ORIGINAL_CREATOR_KEY"),
            "LATE_TICKET_FIXTURE_HAS_ONLY_ORIGINAL_CREATOR");
        stage.onPublisherAnnotatedTrackId("9753108643");
        check(String.join("\\n",trace.exportLines()).contains(
            "SESSION_1_ID_PROVENANCE;error=ORIGINAL_CREATOR_KEY"),
            "UNRELATED_LATE_PREFETCH_CANNOT_PROMOTE");
        stage.onPublisherAnnotatedTrackId(signedId);
        check(String.join("\\n",trace.exportLines()).contains(
            "SESSION_1_ID_PROVENANCE;error=ISSUER_ASYNC"),
            "EXACT_LATE_PUBLISHER_TICKET_RECONCILES_CURRENT_SOURCE");

        // A fresh successful Next makes the older wrapper/source historical.
        Object otherTrack=new Object(),otherAlbum=new Object(),
            otherWrapper=new Object(),otherSource=new Object();
        trace.begin(87);
        trace.pending(87,otherWrapper,otherTrack,otherAlbum,otherSource);
        trace.identified(87,signedId);
        trace.completed(87,true);
        trace.exactChild(otherTrack,otherAlbum,otherSource,null,false,
            NativeSourceBatchTrace.ItemRelation.DERIVED_CHILD_ITEM,
            NativeSourceBatchTrace.AlbumScope.ORIGINAL_ALBUM_REF,
            NativeSourceBatchTrace.IdOrigin.ORIGINAL_CREATOR_KEY);
        stage.onPublisherAnnotatedTrackId(signedId);
        check(String.join("\\n",trace.exportLines()).contains(
            "SESSION_2_ID_PROVENANCE;error=ORIGINAL_CREATOR_KEY"),
            "NEXT_CANNOT_REUSE_PREVIOUS_WRAPPER_AND_SOURCE_TICKET");

        // A ticket after the original constructor window cannot promote.
        StageBAudioEvidence stale=new StageBAudioEvidence(clock::get);
        NativeSourceBatchTrace staleTrace=new NativeSourceBatchTrace(clock::get);
        stale.setSourceBatchTrace(staleTrace);
        Object st=new Object(),sa=new Object(),sw=new Object(),ss=new Object();
        stale.onNativeTrackAlbumConstructed(st,sa);
        stale.enterNativeTcaCreatorOwner(new Object());
        stale.enterNativeTcaCreatorTrackScope(st,1);
        stale.onNativeTrackWrapperCreated(sw,signedId);
        stale.exitNativeTcaCreatorTrackScope();
        stale.exitNativeTcaCreatorOwner();
        stale.onNativeTrackFlowEmission(st);
        stale.enterNativePlayerSourceSelection(sw,ss);
        stale.onNativeExoDescriptorBuiltForCurrentWrapper(new Object());
        stale.exitNativePlayerSourceSelection();
        staleTrace.begin(1);
        staleTrace.pending(1,sw,st,sa,ss);
        staleTrace.identified(1,signedId);
        staleTrace.completed(1,true);
        staleTrace.exactChild(st,sa,ss,null,false,
            NativeSourceBatchTrace.ItemRelation.DERIVED_CHILD_ITEM,
            NativeSourceBatchTrace.AlbumScope.ORIGINAL_ALBUM_REF,
            NativeSourceBatchTrace.IdOrigin.ORIGINAL_CREATOR_KEY);
        clock.set(33_000L);
        stale.onPublisherAnnotatedTrackId(signedId);
        check(String.join("\\n",staleTrace.exportLines()).contains(
            "SESSION_1_ID_PROVENANCE;error=ORIGINAL_CREATOR_KEY"),
            "EXPIRED_LATE_TICKET_CANNOT_PROMOTE_CURRENT_SOURCE");
    }

    /**
     * Owner-only 2010 encoded Exo trial must never activate any global
     * source batch, PCM, or unrelated song. Approval is the CELIKOM signed
     * owner catalog token (NOT publisher AlbumId/edition), while the real
     * first-open host separately checks original current Timeline/Factory.
     */
    /**
     * The owner-consented trackId-only ticket is not publisher Album/Edition
     * evidence and must never arm the native Exo route.
     */
    private static void oneOwner2010DeferredNativeExo() throws Exception {
        final String id=NativeTrackIdBetaPolicy.TATEM_2010;
        final long now=1795160000000L,expires=now+300000L;
        final String origin="https://audio.example";
        final String url=origin+"/api/v1/audio/42?token="
                +"a".repeat(64)+"&expires="+expires/1000L+"&sid=8";
        pro.celikom.yandex.nativehooklab.NativeGrantContract.Grant server=
                new pro.celikom.yandex.nativehooklab.NativeGrantContract.Grant(
                    id,null,null,180000L,2,true,true,url,expires,"audio/mpeg");
        NativeExoAlternateByteRoute route=new NativeExoAlternateByteRoute(
            (signed,mime)->{
                throw new AssertionError(
                    "TRACKID_ONLY_OWNER_TICKET_MUST_NEVER_OPEN_ALT_CURSOR");
            });
        NativeEarlySourceLifecycleBridge single=
                new NativeEarlySourceLifecycleBridge(
                    ()->1000L,route,()->now);
        single.enableSourceBatchReadOnly();
        single.enableOneOwner2010NativeExoTrial();
        single.startForAuthenticatedOwner();
        Object wrapper=new Object(),track=new Object(),source=new Object();
        Object originalDataSource=new Object(),originalPeriod=new Object();
        java.util.concurrent.atomic.AtomicInteger requests=
                new java.util.concurrent.atomic.AtomicInteger();
        single.setLimitedBetaGrantRequester((generation,t,a,s,trackId)->{
            check(generation==101 && t==track && a==wrapper && s==source
                    && id.equals(trackId),
                    "ONLY_EXACT_CURRENT_SETTER_REQUESTS_SIGNED_OWNER_2010");
            requests.incrementAndGet();
            check(!single.offerLimitedBetaSignedAudio(
                    generation,t,a,s,trackId,server,origin),
                    "SIGNED_TRACKID_ONLY_OWNER_GRANT_CANNOT_MINT_PUBLISHER_RECEIPT");
        });
        single.invalidated(101);
        single.pending(101,wrapper,track,wrapper,source);
        single.originalPublisherTrackIdCandidate(101,id);
        single.completed(101,true);
        check(requests.get()==0,
                "OWNER_TRACKID_ONLY_WITHOUT_PUBLISHER_RECEIPT_NEVER_REQUESTS_TICKET");
        single.beforeOriginalPeriodPrepare(
                101,track,wrapper,source,originalPeriod,originalDataSource);
        check(single.wasPrePrepareOriginalSourceInstance(
                    101,originalPeriod,originalDataSource),
                "ONE_ORIGINAL_PREPREPARE_PRODUCT_STILL_PRESENT");
        check(route.readStatusForSource(originalDataSource)!=2,
                "SIGNED_OWNER_TICKET_NEVER_ARMS_AT_PREPARE_OR_PREFETCH");
        check(!single.armDeferredOriginalDataSource(
                    101,track,wrapper,source,originalDataSource),
                "NO_PUBLISHER_ALBUM_EDITION_RECEIPT_NO_FIRST_OPEN_ARM");
        check(!route.isArmed(originalDataSource)
                    && route.openIfApproved(originalDataSource,0,-1L)==null,
                "ORIGINAL_EXO_SOURCE_REMAINS_UNMODIFIED");
        check(single.chosenSource()==NativeSourceGate.Choice.ORIGINAL,
                "OWNER_TRACKID_TICKET_PRESERVES_ORIGINAL_FALLBACK");

        // A separate publisher track cannot borrow the one-song trial.
        NativeExoAlternateByteRoute unrelatedRoute=
                new NativeExoAlternateByteRoute((u,m)->{
                    throw new AssertionError("ANOTHER_SONG_NEVER_GETS_ALT_CURSOR");
                });
        NativeEarlySourceLifecycleBridge other=
                new NativeEarlySourceLifecycleBridge(
                    ()->1000L,unrelatedRoute,()->now);
        other.enableSourceBatchReadOnly();
        other.enableOneOwner2010NativeExoTrial();
        other.startForAuthenticatedOwner();
        Object another=new Object();
        java.util.concurrent.atomic.AtomicInteger wrongRequests=
                new java.util.concurrent.atomic.AtomicInteger();
        other.setLimitedBetaGrantRequester((generation,t,a,s,trackId)->
                wrongRequests.incrementAndGet());
        other.invalidated(201);
        other.pending(201,new Object(),new Object(),new Object(),another);
        other.originalPublisherTrackIdCandidate(
                201,NativeTrackIdBetaPolicy.RAMIL_AU);
        other.completed(201,true);
        check(wrongRequests.get()==0 && other.chosenSource()==
                NativeSourceGate.Choice.ORIGINAL,
                "UNRELATED_RAMIL_AND_ALL_OTHER_SONGS_REMAIN_ORIGINAL_READONLY");
        other.stopForAuthenticatedOwner();
        single.stopForAuthenticatedOwner();
    }

    /**
     * The single READ_ONLY exception remains available only after an
     * independent original publisher semantic receipt already exists.
     */
    private static void oneOwner2010StrictReceiptCanArm() throws Exception {
        final String id=NativeTrackIdBetaPolicy.TATEM_2010;
        final String albumId="publisher-album-fixture";
        final String editionId="publisher-edition-fixture";
        final long durationMs=180000L;
        final long now=1795160000000L,expires=now+300000L;
        final String origin="https://audio.example";
        final String url=origin+"/api/v1/audio/42?token="
                +"a".repeat(64)+"&expires="+expires/1000L+"&sid=8";
        final byte[] sound="CELIKOM-STRICT-OWNER-2010"
                .getBytes(java.nio.charset.StandardCharsets.US_ASCII);
        NativeExoAlternateByteRoute route=new NativeExoAlternateByteRoute(
            (signed,mime)->new NativeExoAlternateByteRoute.Cursor() {
                int position;
                public long open(long start) {
                    position=(int)start;
                    return sound.length-start;
                }
                public int read(byte[] out,int offset,int len) {
                    if(position==sound.length)return -1;
                    int count=Math.min(len,sound.length-position);
                    System.arraycopy(sound,position,out,offset,count);
                    position+=count;
                    return count;
                }
                public void close() { }
            });
        NativeEarlySourceLifecycleBridge bridge=
            new NativeEarlySourceLifecycleBridge(()->1000L,route,()->now);
        bridge.enableSourceBatchReadOnly();
        bridge.enableOneOwner2010NativeExoTrial();
        bridge.startForAuthenticatedOwner();
        Object wrapper=new Object(),track=new Object(),album=new Object();
        Object source=new Object(),period=new Object(),dataSource=new Object();
        bridge.setAuthenticatedSourceGrantRequester(
            (generation,t,a,s,trackId,originalAlbumId,originalEditionId,
                    originalDurationMs)->{
                check(generation==301 && t==track && a==album && s==source
                        && id.equals(trackId) && albumId.equals(originalAlbumId)
                        && editionId.equals(originalEditionId)
                        && durationMs==originalDurationMs,
                        "STRICT_GRANT_REQUEST_USES_EXISTING_ORIGINAL_RECEIPT");
                pro.celikom.yandex.nativehooklab.NativeGrantContract.Grant full=
                    new pro.celikom.yandex.nativehooklab.NativeGrantContract.Grant(
                        trackId,originalAlbumId,originalEditionId,
                        originalDurationMs,2,true,true,url,expires,"audio/mpeg");
                NativeSourceGate.Candidate candidate=new NativeSourceGate.Candidate(
                    trackId,originalAlbumId,originalEditionId,
                    true,true,true,true,true,true);
                check(bridge.offerAuthenticatedApprovedAudio(
                    generation,t,a,s,candidate,full,origin,originalDurationMs),
                    "ONE_OWNER_READONLY_EXCEPTION_REQUIRES_STRICT_RECEIPT");
            });
        bridge.invalidated(301);
        bridge.pending(301,wrapper,track,album,source);
        bridge.originalPublisherTrackIdCandidate(301,id);
        bridge.completed(301,true);
        check(bridge.onCertifiedOriginalSourceWithDuration(
            301,track,album,source,id,albumId,editionId,durationMs),
            "INDEPENDENT_ORIGINAL_SEMANTIC_RECEIPT_CERTIFIED");
        bridge.beforeOriginalPeriodPrepare(
            301,track,album,source,period,null);
        check(bridge.armDeferredOriginalDataSource(
            301,track,album,source,dataSource),
            "STRICT_RECEIPT_ALLOWS_ONLY_ONE_OWNER_EXO_ARM");
        check(route.isArmed(dataSource)
                && bridge.chosenSource()==NativeSourceGate.Choice.ALTERNATE,
            "READONLY_EXCEPTION_REMAINS_TRACK_SCOPED_AND_FIRST_OPEN_ONLY");
        check(Long.valueOf(sound.length).equals(
                route.openIfApproved(dataSource,0,-1L)),
            "STRICT_OWNER_ROUTE_OPENS_ONLY_AFTER_RECEIPT");
        check(route.closeIfApproved(dataSource),
            "STRICT_OWNER_ROUTE_CLOSES_EXCLUSIVELY");
        bridge.stopForAuthenticatedOwner();
    }

    private static void addCurrentPeriodSourceForTest(StageBAudioEvidence stage,
            NativeSourceBatchTrace trace,String id,Object track,Object album,
            Object wrapper,Object source,long setterEpoch,boolean wrapperTokenAlbum) {
        if(album!=null)stage.onNativeTrackAlbumConstructed(track,album);
        stage.onNativeTrackFlowEmission(track);
        stage.enterNativeTcaCreatorOwner(new Object());
        stage.enterNativeTcaCreatorTrackScope(track,1);
        stage.onNativeTrackWrapperCreated(wrapper,id);
        stage.exitNativeTcaCreatorTrackScope();
        stage.exitNativeTcaCreatorOwner();
        stage.enterNativePlayerSourceSelection(wrapper,source);
        stage.onNativeExoDescriptorBuiltForCurrentWrapper(new Object());
        stage.exitNativePlayerSourceSelection();
        trace.begin(setterEpoch);
        Object setterAlbum=wrapperTokenAlbum || album==null?wrapper:album;
        trace.pending(setterEpoch,wrapper,track,setterAlbum,source);
        trace.identified(setterEpoch,id);
        trace.completed(setterEpoch,true);
    }

    private static void lateIssuerBindsIdBOnlyForExactCurrentSource(boolean trackScoped) {
        final String id="9753108642"; // deliberately outside the owner trial allowlist
        check(!NativeTrackIdBetaPolicy.allows(id),"A1_512_IDB_IS_NOT_TRIAL_ALLOWLIST");
        java.util.concurrent.atomic.AtomicLong clock=
            new java.util.concurrent.atomic.AtomicLong(1000L);
        Object track=new Object(),album=new Object(),wrapper=new Object(),source=new Object();
        StageBAudioEvidence stage=new StageBAudioEvidence(clock::get);
        NativeSourceBatchTrace trace=new NativeSourceBatchTrace(clock::get);
        stage.setSourceBatchTrace(trace);
        stage.onNativeTrackAlbumConstructed(track,album);
        stage.onNativeTrackFlowEmission(track);
        stage.enterNativeTcaCreatorOwner(new Object());
        stage.enterNativeTcaCreatorTrackScope(track,1);
        stage.onNativeTrackWrapperCreated(wrapper,id);
        stage.exitNativeTcaCreatorTrackScope();
        stage.exitNativeTcaCreatorOwner();
        stage.enterNativePlayerSourceSelection(wrapper,source);
        stage.onNativeExoDescriptorBuiltForCurrentWrapper(new Object());
        stage.exitNativePlayerSourceSelection();
        trace.begin(86L);
        trace.pending(86L,wrapper,track,album,source);
        trace.completed(86L,true);
        StageBAudioEvidence.CurrentPeriodSourceTrackId before=
            stage.inspectCurrentPeriodSourceTrackId(source);
        check("SOURCE_SETTER_ID_UNAVAILABLE".equals(before.status),
            "A1_512_IDB_STARTS_WITH_MISSING_SETTER_ID");
        if(trackScoped)stage.enterNativeTrackSourceRequest(track,null);
        stage.onPublisherAnnotatedTrackId(id);
        if(trackScoped)stage.exitNativeTrackSourceRequest();
        StageBAudioEvidence.CurrentPeriodSourceTrackId after=
            stage.inspectCurrentPeriodSourceTrackId(source);
        check("EXACT_CURRENT_PERIOD_CREATOR_ID".equals(after.status)
                && id.equals(after.candidateId) && id.equals(after.creatorKey)
                && id.equals(after.setterId) && after.setterEpoch==86L
                && "IDB_ISSUER_ASYNC".equals(after.setterIdOrigin),
            trackScoped
                ?"A1_512_SCOPED_LATE_ISSUER_BINDS_EXACT_IDB"
                :"A1_512_UNSCOPED_LATE_ISSUER_BINDS_EXACT_IDB");
        check("CURRENT_SOURCE_ID_UNAVAILABLE".equals(
            trace.classifyCurrentSourceIssuerRelation(id)),
            "A1_512_IDA_CLASSIFICATION_IS_UNCHANGED");
        check(!String.join("\n",trace.exportLines()).contains(id),
            "A1_512_RAW_IDB_IS_NOT_EXPORTED_FROM_SOURCE_BATCH");
    }

    private static void lateIssuerBindsIdBOnlyForExactCurrentSource() {
        lateIssuerBindsIdBOnlyForExactCurrentSource(false);
        lateIssuerBindsIdBOnlyForExactCurrentSource(true);
    }

    private static void currentPeriodSourceTrackIdUsesExactHistoricalSourceNotLatestSetter() {
        StageBAudioEvidence stage=new StageBAudioEvidence();
        NativeSourceBatchTrace trace=new NativeSourceBatchTrace();
        stage.setSourceBatchTrace(trace);
        Object trackA=new Object(),albumA=new Object(),wrapperA=new Object(),sourceA=new Object();
        Object trackB=new Object(),albumB=new Object(),wrapperB=new Object(),sourceB=new Object();
        addCurrentPeriodSourceForTest(stage,trace,"123456789",
            trackA,albumA,wrapperA,sourceA,201L,false);
        addCurrentPeriodSourceForTest(stage,trace,"987654321",
            trackB,albumB,wrapperB,sourceB,202L,false);

        StageBAudioEvidence.CurrentPeriodSourceTrackId selectedA=
            stage.inspectCurrentPeriodSourceTrackId(sourceA);
        check("EXACT_CURRENT_PERIOD_CREATOR_ID".equals(selectedA.status)
                && "123456789".equals(selectedA.candidateId)
                && selectedA.track==trackA && selectedA.wrapper==wrapperA
                && selectedA.setterEpoch==201L,
            "A1_511_CURRENT_PERIOD_SOURCE_A_IGNORES_NEXT_TRACK_SETTER");
        StageBAudioEvidence.CurrentPeriodSourceTrackId selectedB=
            stage.inspectCurrentPeriodSourceTrackId(sourceB);
        check("EXACT_CURRENT_PERIOD_CREATOR_ID".equals(selectedB.status)
                && "987654321".equals(selectedB.candidateId)
                && selectedB.track==trackB && selectedB.setterEpoch==202L,
            "A1_511_CURRENT_PERIOD_SOURCE_B_OWN_ID");

        Object tokenTrack=new Object(),tokenAlbum=new Object(),
            tokenWrapper=new Object(),tokenSource=new Object();
        addCurrentPeriodSourceForTest(stage,trace,"111222333",
            tokenTrack,tokenAlbum,tokenWrapper,tokenSource,203L,true);
        StageBAudioEvidence.CurrentPeriodSourceTrackId token=
            stage.inspectCurrentPeriodSourceTrackId(tokenSource);
        check("EXACT_CURRENT_PERIOD_CREATOR_ID".equals(token.status)
                && "111222333".equals(token.candidateId)
                && "WRAPPER_TOKEN".equals(token.setterAlbumKind),
            "A1_511_WRAPPER_TOKEN_SOURCE_ID_JOIN");

        Object trackOnly=new Object(),wrapperOnly=new Object(),sourceOnly=new Object();
        addCurrentPeriodSourceForTest(stage,trace,"444555666",
            trackOnly,null,wrapperOnly,sourceOnly,204L,true);
        StageBAudioEvidence.CurrentPeriodSourceTrackId noAlbum=
            stage.inspectCurrentPeriodSourceTrackId(sourceOnly);
        check("EXACT_CURRENT_PERIOD_CREATOR_ID".equals(noAlbum.status)
                && "444555666".equals(noAlbum.candidateId)
                && noAlbum.album==null
                && "WRAPPER_TOKEN".equals(noAlbum.setterAlbumKind),
            "A1_511_TRACK_ONLY_SOURCE_ID_JOIN");

        Object mismatchTrack=new Object(),mismatchAlbum=new Object(),
            mismatchWrapper=new Object(),mismatchSource=new Object();
        addCurrentPeriodSourceForTest(stage,trace,"777888999",
            mismatchTrack,mismatchAlbum,mismatchWrapper,mismatchSource,205L,false);
        NativeSourceBatchTrace mismatchTrace=new NativeSourceBatchTrace();
        mismatchTrace.begin(206L);
        mismatchTrace.pending(206L,mismatchWrapper,mismatchTrack,mismatchAlbum,mismatchSource);
        mismatchTrace.identified(206L,"999888777");
        mismatchTrace.completed(206L,true);
        stage.setSourceBatchTrace(mismatchTrace);
        StageBAudioEvidence.CurrentPeriodSourceTrackId mismatch=
            stage.inspectCurrentPeriodSourceTrackId(mismatchSource);
        check("CREATOR_KEY_SETTER_ID_MISMATCH".equals(mismatch.status)
                && mismatch.candidateId==null
                && "777888999".equals(mismatch.creatorKey)
                && "999888777".equals(mismatch.setterId),
            "A1_511_CREATOR_AND_SOURCE_SETTER_ID_MUST_AGREE");
    }

    public static void main(String[] args) throws Exception {
        lateIssuerBindsIdBOnlyForExactCurrentSource();
        currentPeriodSourceTrackIdUsesExactHistoricalSourceNotLatestSetter();
        unlistedIssuerExactOriginalLineage();
        lateUnscopedIssuerReconcilesOnlyCurrentSource();
        check(NativeTrackIdBetaPolicy.allows(NativeTrackIdBetaPolicy.TATEM_2010),
                "TATEM_2010_ALLOWED_ONLY_WITH_EXACT_SIGNED_GRANT");
        check(NativeTrackIdBetaPolicy.originalExoOnly(NativeTrackIdBetaPolicy.TATEM_2010),
                "TATEM_MUST_KEEP_ORIGINAL_EXO_FOR_SEEK");
        check(!NativeTrackIdBetaPolicy.originalExoOnly(NativeTrackIdBetaPolicy.RAMIL_AU),
                "BETA48_AU_REFERENCE_LEGACY_PRESERVED");
        check(!NativeTrackIdBetaPolicy.allows("132465316"),
                "CLOSE_ID_NOT_ALLOWED");
        final String ramil=NativeTrackIdBetaPolicy.RAMIL_AU;
        Object track=new Object(), wrapper=new Object(), nativeSource=new Object();
        StageBAudioEvidence stage=fresh(ramil,track,wrapper,true,true);
        check(stage.exactCreatorTrackAlbumBeforeSourceSet(wrapper)==null,
            "NO_FAKE_ORIGINAL_ALBUM_PERMITTED");
        Object[] scope=stage.exactBetaCreatorWithoutAlbum(wrapper);
        check(scope!=null && scope[0]==track && scope[1]==wrapper,
            "EXACT_SOURCE_CREATOR_AND_BETA_TOKEN");
        check(ramil.equals(stage.exactPublisherTrackIdForCreatorOrBeta(
            wrapper,track,wrapper)),"SAME_ISSUER_API_AND_TCA_CONSTRUCTOR_ID");

        NativeRendererStreamEvidence renderer=new NativeRendererStreamEvidence();
        NativeEarlySourceLifecycleBridge bridge=new NativeEarlySourceLifecycleBridge(
            ()->1000L);
        renderer.setEarlyOriginalSourceEvidence(
            stage::exactCreatorTrackAlbumOrBetaBeforeSourceSet);
        renderer.setExactPublisherTrackIdEvidence(
            stage::exactPublisherTrackIdForCreatorOrBeta);
        renderer.setPublisherTrackIdPendingEvidence(
            stage::mayResolvePublisherTrackIdAfterFlow);
        renderer.setEarlyOriginalSourceObserver(bridge);
        bridge.startForAuthenticatedOwner();
        NativeRendererStreamEvidence.TrackPlayerScope player=
            renderer.enterTrackPlayerSource(wrapper);
        NativeRendererStreamEvidence.EarlyOriginalSourceFrame frame=
            renderer.beginEarlyOriginalSourceSet(nativeSource);
        check(frame!=null && frame.track==track && frame.album==wrapper
            && ramil.equals(frame.originalPublisherTrackIdCandidate),
            "ORIGINAL_PUBLISHER_ID_AND_SOURCE_REFERENCES_ON_SETTER");
        renderer.finishEarlyOriginalSourceSet(frame,true);
        renderer.exitTrackPlayerSource(player);
        try {
            Field holderWrapper=TestHolder.class.getDeclaredField("nested");
            Field wrapperPeriod=TestWrapper.class.getDeclaredField("period");
            Field periodSource=TestPeriod.class.getDeclaredField("source");
            renderer.setExactActivePeriodFields(holderWrapper,wrapperPeriod,
                periodSource,TestWrapper.class,TestPeriod.class,Object.class);
            TestPeriod exactPeriod=new TestPeriod();
            exactPeriod.source=nativeSource;
            check(renderer.exactOriginalWrapperForPeriod(exactPeriod)==wrapper,
                "PERIOD_SOURCE_RETAINS_EXACT_PLAYER_WRAPPER");
            Object[] exactSelection=renderer.exactOriginalSelectionForPeriod(exactPeriod);
            check(exactSelection!=null && exactSelection[0]==wrapper
                    && exactSelection[1]==nativeSource,
                "NAV61_PERIOD_SELECTION_RETAINS_EXACT_PLAYER_SOURCE");
            TestPeriod unrelatedPeriod=new TestPeriod();
            unrelatedPeriod.source=new Object();
            check(renderer.exactOriginalWrapperForPeriod(unrelatedPeriod)==null,
                "UNRELATED_PERIOD_CANNOT_INHERIT_PLAYER_WRAPPER");
        } catch(ReflectiveOperationException failure) {
            throw new AssertionError("EXACT_PERIOD_SOURCE_TEST_SETUP",failure);
        }
        check(bridge.isSuccessfulOriginalSource(1,track,wrapper,nativeSource),
            "SUCCESSFUL_NATIVE_PLAYER_SOURCE_SETTER");
        check(renderer.exactEarlySetterSourceAtGeneration(nativeSource,1)!=null,
            "EXACT_EARLY_SETTER_SURVIVES_PREPARE");

        Object descriptor=new Object(),factory=new Object(),dataSource=new Object();
        stage.enterNativePlayerSourceSelection(wrapper,nativeSource);
        stage.onNativeExoDescriptorBuiltForCurrentWrapper(descriptor);
        stage.exitNativePlayerSourceSelection();
        check(stage.linkedSourceInstanceForCreatorOrBeta(wrapper)==null,
            "DESCRIPTOR_WITHOUT_FACTORY_PRODUCT_CANNOT_RESOLVE");
        stage.onExoFactoryCreated(descriptor,factory);
        check(stage.linkedSourceInstanceForCreatorOrBeta(wrapper)==null,
            "FACTORY_WITHOUT_DATASOURCE_CANNOT_RESOLVE");
        stage.onExoSourceInstanceCreated(dataSource,factory);
        Object[] link=stage.exactFreshCreatorOrBetaForDataSource(dataSource);
        check(link!=null && link[0]==wrapper && link[1]==track
            && link[2]==wrapper,"EXACT_EXO_FACTORY_SOURCE_WITHOUT_ALBUM");
        Object[] firstOpen=stage.exactFreshCreatorOrBetaAtFirstOpen(dataSource);
        check(firstOpen!=null && firstOpen[0]==wrapper && firstOpen[1]==track
            && firstOpen[2]==wrapper,"NAV53_EXACT_FIRST_OPEN_SELECTS_PENDING_SOURCE");
        Object pendingSibling=new Object();
        stage.onExoSourceInstanceCreated(pendingSibling,factory);
        check(stage.linkedSourceInstanceForCreatorOrBeta(wrapper)==dataSource,
            "NAV53_PENDING_ARM_PROTECTS_SOURCE_FROM_SIBLING_PRODUCT");
        check(stage.exactFreshCreatorOrBetaAtFirstOpen(pendingSibling)==null,
            "NAV53_PENDING_SOURCE_REJECTS_COMPETING_SIBLING_OPEN");
        check(stage.verifyFirstOpenPlayerSourceBinding(dataSource,wrapper,nativeSource),
            "NAV61_LIVE_PERIOD_FIRST_OPEN_SOURCE_MATCH");
        stage.onExoFirstOpenDeferredArmResult(true,dataSource,nativeSource,wrapper,track,wrapper);
        Object[] publisher=renderer.exactSetterForFreshSourceCreator(
            link[0],link[1],link[2]);
        check(publisher!=null && ((Long)publisher[0])==1
            && publisher[1]==nativeSource,"EXACT_PLAYER_SOURCE_TO_EXO_DATA_SOURCE");
        stage.onExoSourceInstanceOpenAttempt(dataSource);
        stage.onExoSourceInstanceOpen(dataSource);
        stage.onExoSourceInstanceRead(dataSource,7);
        check(stage.exactFreshCreatorOrBetaForDataSource(dataSource)==null,
            "OPENED_ORIGINAL_SOURCE_CANNOT_BE_ARMED");
        check(stage.linkedSourceInstanceForCreatorOrBeta(wrapper)==dataSource,
            "LIVE_RENDERER_RESOLVES_EXACT_BETA_DATASOURCE_AFTER_READ");
        check(stage.linkedSourceInstanceForCreatorOrBeta(wrapper,nativeSource)==dataSource,
            "NAV58_LIVE_PERIOD_PLAYER_SOURCE_RESOLVES_COMMITTED_DATASOURCE");
        Object laterSiblingDataSource=new Object();
        stage.onExoSourceInstanceCreated(laterSiblingDataSource,factory);
        check(stage.linkedSourceInstanceForCreatorOrBeta(wrapper)==dataSource,
            "NAV53_FIRST_OPEN_SOURCE_PIN_SURVIVES_LATER_FACTORY_PRODUCT");
        check(stage.exactFreshCreatorOrBetaAtFirstOpen(laterSiblingDataSource)==null,
            "NAV53_LATER_SIBLING_CANNOT_REPLACE_OR_REARM_COMMITTED_SOURCE");
        check(stage.linkedSourceInstanceForCreatorOrBeta(wrapper)==dataSource,
            "NAV53_REJECTED_SIBLING_DOES_NOT_REBIND_LIVE_SOURCE");

        Object delayedTrack=new Object(),delayedWrapper=new Object();
        StageBAudioEvidence delayedBirth=fresh(ramil,delayedTrack,
            delayedWrapper,true,true);
        Object delayedDescriptor=new Object(),delayedSource=new Object();
        delayedBirth.enterNativePlayerSourceSelection(delayedWrapper);
        delayedBirth.onNativeExoDescriptorBuiltForCurrentWrapper(delayedDescriptor);
        delayedBirth.exitNativePlayerSourceSelection();
        NestedSourceFactoryFixture nestedFactory=new NestedSourceFactoryFixture();
        OuterSourceFactoryFixture outerFactory=
            new OuterSourceFactoryFixture(nestedFactory);
        java.util.function.BiPredicate<Object,Object> exactNestedPath=
            (candidateOuter,candidateNested)->
                candidateOuter==outerFactory && candidateNested==nestedFactory;
        StageBAudioEvidence.ExactNestedFactorySourceScope nestedScope=
            delayedBirth.beginExactNestedFactorySourceScope();
        check(!delayedBirth.onExoNestedSourceInstanceCreated(delayedSource,
                nestedFactory,
                exactNestedPath,exactNestedPath),
            "NAV54_NESTED_SOURCE_CAPTURED_BEFORE_OUTER_LINK");
        check(delayedBirth.exactFreshCreatorOrBetaAtFirstOpen(delayedSource)==null,
            "NAV54_UNBOUND_NESTED_SOURCE_NOT_ADMITTED");
        delayedBirth.onExoFactoryCreated(delayedDescriptor,outerFactory);
        check(delayedBirth.finishExactNestedFactorySourceScope(nestedScope,
                outerFactory,
                exactNestedPath,exactNestedPath)==1,
            "NAV54_OUTER_FACTORY_BACKFILLS_EARLY_NESTED_SOURCE");
        Object[] delayedCreator=
            delayedBirth.exactFreshCreatorOrBetaAtFirstOpen(delayedSource);
        check(delayedCreator!=null && delayedCreator[0]==delayedWrapper
                && delayedCreator[1]==delayedTrack
                && delayedCreator[2]==delayedWrapper,
            "NAV54_FIRST_OPEN_ACCEPTS_EXACT_BACKFILLED_BIRTH");
        delayedBirth.onExoSourceInstanceOpenAttempt(delayedSource);
        check(delayedBirth.exactFreshCreatorOrBetaAtFirstOpen(delayedSource)==null,
            "NAV54_FIRST_ORIGINAL_OPEN_STILL_MAKES_SOURCE_INELIGIBLE");

        clearWeakFactoryWitnesses(stage,wrapper);
        check(stage.linkedSourceInstanceForCreatorOrBeta(wrapper)==dataSource,
            "LIVE_RENDERER_SOURCE_IDENTITY_SURVIVES_WEAK_DESCRIPTOR_FACTORY_LOSS");

        Object failedTrack=new Object(),failedWrapper=new Object();
        StageBAudioEvidence failedArm=fresh(ramil,failedTrack,failedWrapper,true,true);
        Object failedDescriptor=new Object(),failedFactory=new Object();
        Object failedSource=new Object(),failedPlayerSource=new Object();
        failedArm.enterNativePlayerSourceSelection(failedWrapper,failedPlayerSource);
        failedArm.onNativeExoDescriptorBuiltForCurrentWrapper(failedDescriptor);
        failedArm.exitNativePlayerSourceSelection();
        failedArm.onExoFactoryCreated(failedDescriptor,failedFactory);
        failedArm.onExoSourceInstanceCreated(failedSource,failedFactory);
        check(failedArm.exactFreshCreatorOrBetaAtFirstOpen(failedSource)!=null,
            "NAV53_FAILED_ARM_FIXTURE_HAS_EXACT_FIRST_OPEN");
        failedArm.onExoFirstOpenDeferredArmResult(false,failedSource,failedPlayerSource,failedWrapper,failedTrack,failedWrapper);
        Object unarmedSibling=new Object();
        failedArm.onExoSourceInstanceCreated(unarmedSibling,failedFactory);
        check(failedArm.linkedSourceInstanceForCreatorOrBeta(failedWrapper)
                ==unarmedSibling,
            "NAV53_REJECTED_ARM_DOES_NOT_PIN_UNARMED_SOURCE");

        Object replacementDescriptor=new Object(),replacementFactory=new Object();
        Object replacementDataSource=new Object();
        stage.enterNativePlayerSourceSelection(wrapper,nativeSource);
        stage.onNativeExoDescriptorBuiltForCurrentWrapper(replacementDescriptor);
        stage.exitNativePlayerSourceSelection();
        check(stage.linkedSourceInstanceForCreatorOrBeta(wrapper)==null,
            "DESCRIPTOR_REBIND_INVALIDATES_OLD_SOURCE_IDENTITY");
        stage.onExoFactoryCreated(replacementDescriptor,replacementFactory);
        check(stage.linkedSourceInstanceForCreatorOrBeta(wrapper)==null,
            "REBOUND_FACTORY_WITHOUT_PRODUCT_REMAINS_UNRESOLVED");
        stage.onExoSourceInstanceCreated(replacementDataSource,replacementFactory);
        check(stage.linkedSourceInstanceForCreatorOrBeta(wrapper)==replacementDataSource,
            "REBOUND_EXACT_FACTORY_SOURCE_RESOLVES");
        check(String.join("\n",stage.exportLines()).contains(
            "origin=LIVE_PERIOD_SOURCE_LOOKUP_RESOLVED;error=FEW"),
            "LIVE_SOURCE_LOOKUP_RESOLUTION_COUNTER");
        check(stage.linkedSourceInstanceForCreatorOrBeta(new Object())==null,
            "LIVE_RENDERER_NEVER_GUESSES_ANOTHER_WRAPPER_DATASOURCE");

        StageBAudioEvidence wrongIssuer=fresh(ramil,new Object(),new Object(),
            true,false);
        check(wrongIssuer.exactBetaCreatorWithoutAlbum(wrapper)==null,
            "DIFFERENT_WRAPPER_MUST_NOT_PROMOTE");
        Object deniedWrapper=new Object(),deniedTrack=new Object();
        StageBAudioEvidence missingIssuer=fresh(ramil,deniedTrack,deniedWrapper,
            true,false);
        check(missingIssuer.exactBetaCreatorWithoutAlbum(deniedWrapper)==null,
            "NO_ISSUER_ANNOTATION_NEVER_BETA");
        StageBAudioEvidence wrongKey=fresh(ramil,new Object(),
            deniedWrapper,false,true);
        check(wrongKey.exactBetaCreatorWithoutAlbum(deniedWrapper)==null,
            "MISMATCHED_PUBLISHER_TCA_KEY_NEVER_BETA");
        Object unrelatedWrapper=new Object(),unrelatedTrack=new Object();
        StageBAudioEvidence unrelated=fresh("1234567",unrelatedTrack,
            unrelatedWrapper,true,true);
        check(unrelated.exactBetaCreatorWithoutAlbum(unrelatedWrapper)==null,
            "ALL_OTHERS_REMAIN_ORIGINAL");

        NativeRendererStreamEvidence.TrackPlayerScope next=
            renderer.enterTrackPlayerSource(wrapper);
        renderer.beginEarlyOriginalSourceSet(new Object());
        renderer.exitTrackPlayerSource(next);
        check(renderer.exactSetterForFreshSourceCreator(
            wrapper,track,wrapper)==null,
            "NEXT_INVALIDATES_ORIGINAL_BETA_TRACKID_SOURCE");
        check(bridge.chosenSource()==NativeSourceGate.Choice.ORIGINAL,
            "STILL_ORIGINAL_WITHOUT_SIGNED_AUDIO_AND_REAL_PREPARE");
        check(lateFlowRequests(false)==0,
            "LATE_CREATOR_TRACKID_WITHOUT_SEMANTIC_RECEIPT_STAYS_ORIGINAL");
        check(lateFlowRequests(true)==0,
            "LATE_CREATOR_FLOW_AFTER_PREPARE_CANNOT_UPGRADE");
        check(lateFlowDuringPrepareWait()==0,
            "PREPARE_GRACE_SKIPS_WAIT_WITHOUT_SEMANTIC_RECEIPT");
        committedTrackOnlyWhenFlowPrecedesWrapper(ramil);
        committedFirstOpenSurvivesCreatorHistoryEviction(ramil);
        committedFirstOpenSurvivesWrapperRecreation(ramil);
        oneOwner2010DeferredNativeExo();
        oneOwner2010StrictReceiptCanArm();
        System.out.println("RAMIL_AU_ORIGINAL_TRACK_ONLY_BETA_LINEAGE_PASS");
    }
}
