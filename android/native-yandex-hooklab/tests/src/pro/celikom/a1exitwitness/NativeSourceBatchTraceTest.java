package pro.celikom.a1exitwitness;

import java.util.Arrays;

public final class NativeSourceBatchTraceTest {
    private static void verify(boolean condition,String name) {
        if(!condition)throw new AssertionError(name);
    }
    private static String export(NativeSourceBatchTrace trace) {
        return String.join("\n",trace.exportLines());
    }
    private static void testPreSetterFactoryIsKeptWithoutGuessing() {
        NativeSourceBatchTrace trace=new NativeSourceBatchTrace();
        Object track=new Object(),source=new Object(),album=new Object();
        trace.observe(NativeSourceBatchTrace.Stage.S02_DESCRIPTOR,track,album,source);
        trace.observe(NativeSourceBatchTrace.Stage.S03_FACTORY,track,album,source);
        trace.begin(5);
        trace.pending(5,track,album,source);
        trace.identified(5,"132465315");
        trace.completed(5,true);
        String out=export(trace);
        verify(out.contains("S02_DESCRIPTOR;error=MISSING"),"pre_setter_cannot_prove_constructor_lineage");
        verify(out.contains("S03_FACTORY;error=SAME_SELECTION"),"pre_setter_exact_factory");
        // Even a same-Track wrong Player source never proves same selection.
        NativeSourceBatchTrace bad=new NativeSourceBatchTrace();
        bad.observe(NativeSourceBatchTrace.Stage.S03_FACTORY,track,album,new Object());
        bad.begin(6);bad.pending(6,track,album,source);
        bad.identified(6,"132465315");bad.completed(6,true);
        verify(export(bad).contains("S03_FACTORY;error=MISSING"),
            "pre_setter_wrong_source_rejected");
    }
    private static void testNoPublisherIdStillReportsUnverifiedChain() {
        NativeSourceBatchTrace trace=new NativeSourceBatchTrace();
        Object track=new Object(),source=new Object(),album=new Object();
        trace.observe(NativeSourceBatchTrace.Stage.S02_DESCRIPTOR,track,album,source);
        trace.begin(44);trace.pending(44,track,album,source);
        trace.completed(44,true);
        String out=export(trace);
        verify(out.contains("TARGET_2010;error=NO_EXACT_TARGET_ID"),
            "missing_issuer_id_is_not_claimed");
        verify(out.contains("UNVERIFIED_SESSION_1_S02_DESCRIPTOR;error=MISSING"),
            "no_id_still_reports_exact_source");
        verify(!out.contains(";origin=SESSION_1_S01_FILEINFO;"),"unverified_not_named_target");
    }
    private static void testOneExactTarget() {
        NativeSourceBatchTrace trace=new NativeSourceBatchTrace();
        Object track=new Object(),album=new Object(),source=new Object();
        trace.begin(11);
        trace.pending(11,track,album,source);
        trace.completed(11,true);
        trace.identified(11,"132465315");
        trace.observe(NativeSourceBatchTrace.Stage.S02_DESCRIPTOR,track,album,source);
        trace.observe(NativeSourceBatchTrace.Stage.S03_FACTORY,track,album,source);
        trace.observe(NativeSourceBatchTrace.Stage.S04_CHILD_SOURCE,track,album,source);
        trace.observePeriod(11,track,album,source);
        trace.observe(NativeSourceBatchTrace.Stage.S07_DATASOURCE_OPEN,track,album,source);
        trace.observe(NativeSourceBatchTrace.Stage.S08_RENDERER,track,album,source);
        String out=export(trace);
        verify(out.contains("TARGET_2010;error=ONE_SESSION"),"target_present");
        verify(out.contains("S01_FILEINFO;error=SAME_SELECTION"),"signed_id");
        verify(out.contains("S02_DESCRIPTOR;error=MISSING"),"descriptor_requires_full_constructor_chain");
        verify(out.contains("S03_FACTORY;error=SAME_SELECTION"),"factory_exact");
        verify(out.contains("S04_CHILD_SOURCE;error=SAME_SELECTION"),"child_exact");
        verify(out.contains("S05_PLAYER_SETTER;error=SAME_SELECTION"),"successful_setter");
        verify(out.contains("S06_PERIOD_PREPARE;error=SAME_SELECTION"),"prepare_exact");
        verify(out.contains("S07_DATASOURCE_OPEN;error=SAME_SELECTION"),"open_exact");
        verify(out.contains("S08_RENDERER;error=MISSING"),"renderer_requires_current_complete_chain");
        verify(out.contains("SOURCE_FIRST;error=NOT_CONNECTED"),"no_fake_audio_claim");
        verify(out.contains("SEEK;error=NOT_VERIFIED"),"no_fake_seek_claim");
    }
    private static void testNoOtherSongReported() {
        NativeSourceBatchTrace trace=new NativeSourceBatchTrace();
        Object track=new Object();
        trace.begin(11);
        trace.pending(11,track,new Object(),new Object());
        trace.identified(11,"144530503"); // 'Ау' excluded from BETA57 report
        trace.completed(11,true);
        trace.observe(NativeSourceBatchTrace.Stage.S02_DESCRIPTOR,track,null);
        String out=export(trace);
        verify(out.contains("TARGET_2010;error=NO_EXACT_TARGET_ID"),"other_no_report");
        verify(!out.contains("SESSION_1_"),"no_other_song_export");
        verify(!out.contains("144530503"),"no_sensitive_ids");
        verify(!out.contains("132465315"),"no_target_id_leak");
    }
    private static void testWrongSourceAndWrongAlbumCannotPromote() {
        NativeSourceBatchTrace trace=new NativeSourceBatchTrace();
        Object track=new Object(), album=new Object(), source=new Object();
        trace.begin(20);
        trace.pending(20,track,album,source);
        trace.identified(20,"132465315");
        trace.completed(20,true);
        trace.observePeriod(20,track,new Object(),source);
        trace.observe(NativeSourceBatchTrace.Stage.S07_DATASOURCE_OPEN,track,new Object());
        String out=export(trace);
        verify(out.contains("S06_PERIOD_PREPARE;error=MISSING"),"wrong_album");
        verify(out.contains("S07_DATASOURCE_OPEN;error=AMBIGUOUS"),"wrong_source");
    }
    private static void testRepeatedSelectionSharedTrackAmbiguous() {
        NativeSourceBatchTrace trace=new NativeSourceBatchTrace();
        Object track=new Object(),album=new Object(),source1=new Object();
        trace.begin(1);trace.pending(1,track,album,source1);
        trace.identified(1,"132465315");trace.completed(1,true);
        trace.begin(2);trace.pending(2,track,album,new Object());
        trace.identified(2,"132465315");trace.completed(2,true);
        trace.observe(NativeSourceBatchTrace.Stage.S02_DESCRIPTOR,track,null);
        String out=export(trace);
        verify(out.contains("TARGET_2010;error=MULTIPLE_SESSIONS"),"two_epochs");
        verify(out.contains("SESSION_1_S02_DESCRIPTOR;error=AMBIGUOUS"),"first_ambiguous");
        verify(out.contains("SESSION_2_S02_DESCRIPTOR;error=AMBIGUOUS"),"second_ambiguous");
    }
    private static void testRejectedSelectionNeverBecomesSuccessful() {
        NativeSourceBatchTrace trace=new NativeSourceBatchTrace();
        Object track=new Object(), album=new Object(), source=new Object();
        trace.begin(3);trace.pending(3,track,album,source);
        trace.identified(3,"132465315");trace.completed(3,false);
        trace.observe(NativeSourceBatchTrace.Stage.S08_RENDERER,track,source);
        String out=export(trace);
        verify(out.contains("SESSION_1_S05_PLAYER_SETTER;error=ERROR"),"failed_setter");
        verify(out.contains("SESSION_1_S08_RENDERER;error=ERROR"),"failed_renderer");
    }
    private static void testNoStagePromotedByForeignTrack() {
        NativeSourceBatchTrace trace=new NativeSourceBatchTrace();
        Object track=new Object(),source=new Object(),album=new Object();
        trace.begin(1);trace.pending(1,track,album,source);
        trace.identified(1,"132465315");trace.completed(1,true);
        trace.observe(NativeSourceBatchTrace.Stage.S03_FACTORY,new Object(),source);
        trace.observe(NativeSourceBatchTrace.Stage.S04_CHILD_SOURCE,track,null);
        String out=export(trace);
        verify(out.contains("S03_FACTORY;error=MISSING"),"foreign_track_ignored");
        verify(out.contains("S04_CHILD_SOURCE;error=SEEN"),"no_source_not_promoted");
    }
    private static void testCurrentCreatorDoesNotPromoteRenderer() {
        NativeSourceBatchTrace trace=new NativeSourceBatchTrace();
        Object track=new Object(),album=new Object(),source=new Object();
        trace.begin(5);trace.pending(5,track,album,source);
        trace.identified(5,"132465315");trace.completed(5,true);
        trace.currentCreator(track,album,source,5);
        trace.builderCause(NativeSourceBatchTrace.BuilderCause.NO_WRAPPER_SCOPE);
        trace.builderCause(NativeSourceBatchTrace.BuilderCause.EXACT_REOBSERVED);
        String out=export(trace);
        verify(out.contains("SESSION_1_CURRENT_CREATOR;error=CURRENT_SETTER_ALBUM_UNSET"),
            "current_creator_with_missing_flow_is_classified");
        verify(out.contains("SESSION_1_S08_RENDERER;error=MISSING"),
            "current_creator_must_not_promote_S08");
        verify(out.contains("BUILDER_NO_WRAPPER_SCOPE;error=FEW"),
            "missing_wrapper_scope_is_visible");
        verify(out.contains("BUILDER_EXACT_REOBSERVED;error=FEW"),
            "descriptor_same_object_is_reported");
    }
    private static void testCurrentCreatorAmbiguityAndMismatch() {
        NativeSourceBatchTrace trace=new NativeSourceBatchTrace();
        Object track=new Object(),album=new Object(),source=new Object();
        trace.begin(7);trace.pending(7,track,album,source);
        trace.completed(7,true);trace.identified(7,"132465315");
        trace.currentCreator(track,new Object(),source,20);
        verify(export(trace).contains("CURRENT_CREATOR;error=MISSING"),
            "foreign_album_is_not_attributed_to_any_epoch");
        verify(export(trace).contains("CREATOR_TUPLE_UNRESOLVED;error=FEW"),
            "foreign_album_tuple_unresolved_is_counted");
        NativeSourceBatchTrace replay=new NativeSourceBatchTrace();
        replay.begin(1);replay.pending(1,track,album,source);replay.completed(1,true);
        replay.identified(1,"132465315");
        replay.begin(2);replay.pending(2,track,album,new Object());
        replay.completed(2,true);replay.identified(2,"132465315");
        replay.currentCreator(track,album,source,16);
        String out=export(replay);
        verify(out.contains("SESSION_1_CURRENT_CREATOR;error=CURRENT_SETTER_FLOW_SAME"),
            "exact_tuple_selects_first_album_source_epoch");
        verify(out.contains("SESSION_2_CURRENT_CREATOR;error=MISSING"),
            "sibling_source_epoch_is_not_backfilled");
        verify(out.contains("SESSION_1_S08_RENDERER;error=MISSING"),
            "two_epoch_does_not_promote_strict_renderer");
    }
    private static void testSourceContractJoinsOnlyExactBuilderAndSelectedChild() {
        NativeSourceBatchTrace trace=new NativeSourceBatchTrace();
        Object track=new Object(),token=new Object(),source=new Object();
        trace.begin(5);trace.pending(5,track,token,source);
        trace.identified(5,"132465315");trace.completed(5,true);
        trace.exactChild(track,new Object(),true,
            NativeSourceBatchTrace.ItemRelation.SAME_PARENT_ITEM,
            NativeSourceBatchTrace.AlbumScope.ORIGINAL_ALBUM_REF,
            NativeSourceBatchTrace.IdOrigin.ISSUER_SCOPED);
        verify(export(trace).contains("S02_DESCRIPTOR;error=MISSING"),
            "foreign_source_never_promoted");
        trace.exactChild(track,source,false,
            NativeSourceBatchTrace.ItemRelation.DERIVED_CHILD_ITEM,
            NativeSourceBatchTrace.AlbumScope.WRAPPER_TOKEN_ONLY,
            NativeSourceBatchTrace.IdOrigin.ORIGINAL_CREATOR_KEY);
        String out=export(trace);
        verify(out.contains("S02_DESCRIPTOR;error=MISSING"),"child_only_not_builder");
        verify(out.contains("BUILDER_CHILD;error=CHILD_REF_ONLY"),"child_ref_report");
        verify(out.contains("ALBUM_SCOPE;error=WRAPPER_TOKEN_ONLY"),"token_not_album");
        verify(out.contains("ID_PROVENANCE;error=ORIGINAL_CREATOR_KEY"),"key_not_issuer");
        trace.exactChild(track,source,true,
            NativeSourceBatchTrace.ItemRelation.DERIVED_CHILD_ITEM,
            NativeSourceBatchTrace.AlbumScope.WRAPPER_TOKEN_ONLY,
            NativeSourceBatchTrace.IdOrigin.ORIGINAL_CREATOR_KEY);
        out=export(trace);
        verify(out.contains("S02_DESCRIPTOR;error=MISSING"),"builder_child_alone_not_s02_proof");
        verify(out.contains("S08_RENDERER;error=MISSING"),"not_renderer_proof");
        verify(out.contains("CHILD_MEDIAITEM;error=DERIVED_CHILD_ITEM"),"derived_item_not_same");
    }
    private static void testRangeObservationsAndWarmTimingAreOriginalOnly() {
        NativeSourceBatchTrace trace=new NativeSourceBatchTrace();
        Object track=new Object(),album=new Object(),source=new Object(),ds=new Object();
        trace.begin(9);trace.pending(9,track,album,source);
        trace.completed(9,true);trace.identified(9,"132465315");
        trace.warmAtPrepare(9,track,new Object(),source,
            NativeSourceBatchTrace.WarmStatus.MPEG_READY);
        verify(export(trace).contains("WARM_AT_PREPARE;error=MISSING"),
            "wrong_album_does_not_record_warm");
        trace.warmAtPrepare(9,track,album,source,
            NativeSourceBatchTrace.WarmStatus.PENDING);
        trace.originalOpen(track,new Object(),ds,1234567L,3456789L,3456789L);
        verify(export(trace).contains("ORIGINAL_OPEN_COUNT;error=NONE"),
            "foreign_source_open_rejected");
        trace.originalOpen(track,source,ds,0L,-1L,3456789L);
        trace.originalOpen(track,source,ds,1234567L,2222222L,2222222L);
        String out=export(trace);
        verify(out.contains("WARM_AT_PREPARE;error=PENDING"),"warm_snapshot_exact");
        verify(out.contains("ORIGINAL_FIRST_POSITION;error=ZERO"),"first_position");
        verify(out.contains("ORIGINAL_OPEN_COUNT;error=REPEATED"),"reopen_count");
        verify(out.contains("ORIGINAL_REOPEN_MOVEMENT;error=FORWARD"),"position_change");
        verify(out.contains("ORIGINAL_REOPEN_INSTANCE;error=SAME_INSTANCE"),"same_instance");
        verify(!out.contains("1234567") && !out.contains("3456789"),"no_raw_offsets_lengths");
        verify(out.contains("SEEK;error=NOT_VERIFIED"),"reopen_not_seek_proof");
        trace.begin(10);trace.pending(10,track,album,new Object());
        trace.identified(10,"132465315");trace.completed(10,true);
        trace.originalOpen(track,source,ds,0L,-1L,1L);
        verify(export(trace).contains("SESSION_1_DETAIL;error=AMBIGUOUS_EPOCH"),
            "old_source_cannot_transfer_to_replay");
    }
    private static void testIndependentConstructorLedger() {
        NativeSourceBatchTrace trace=new NativeSourceBatchTrace();
        Object track=new Object(),album=new Object(),source=new Object(),
            wrapper=new Object(),descriptor=new Object(),factory=new Object();
        trace.descriptorConstructed(descriptor,wrapper);
        trace.descriptorConstructed(descriptor,wrapper);
        trace.descriptorBuilderReturned(new Object()); // unrelated builder
        trace.begin(30);trace.pending(30,track,album,source);
        trace.completed(30,true);trace.identified(30,"132465315");
        trace.exactDescriptorChild(track,new Object(),wrapper,descriptor);
        verify(export(trace).contains("DESCRIPTOR_BIRTH;error=MISSING"),"wrong source not joined");
        trace.exactDescriptorFactory(track,source,descriptor,factory);
        verify(export(trace).contains("DESCRIPTOR_FACTORY_COUNT;error=NONE"),"factory cannot preempt exact child");
        trace.exactDescriptorChild(track,source,wrapper,descriptor);
        String out=export(trace);
        verify(out.contains("DESCRIPTOR_BIRTH;error=CTOR_ONLY"),"constructor is independent of old builder");
        verify(out.contains("CTOR_WRAPPER;error=SAME_REF"),"same ctor wrapper");
        verify(out.contains("CTOR_BUILDER_ORDER;error=CTOR_OBSERVED_FIRST"),"ctor first");
        verify(out.contains("DESCRIPTOR_CHILD_PHASE;error=PREPARE_NOT_YET_OBSERVED"),"before observed prepare");
        verify(out.contains("S02_DESCRIPTOR;error=MISSING"),"ctor does not imply builder");
        verify(out.contains("S08_RENDERER;error=MISSING"),"ctor does not imply renderer");
        trace.observePeriod(30,track,album,source);
        trace.exactDescriptorFactory(track,source,descriptor,factory);
        trace.exactDescriptorFactory(track,source,descriptor,factory);
        out=export(trace);
        verify(out.contains("DESCRIPTOR_FACTORY_PHASE;error=PREPARE_ALREADY_OBSERVED"),"phase classified");
        verify(out.contains("DESCRIPTOR_FACTORY_REF;error=SAME_REF"),"factory repeated exact ref");
        trace.exactDescriptorFactory(track,source,descriptor,new Object());
        verify(export(trace).contains("DESCRIPTOR_FACTORY_REF;error=MIXED"),"multiple products classified");
        trace.exactDescriptorChild(track,source,wrapper,new Object());
        verify(export(trace).contains("DESCRIPTOR_BIRTH;error=CONFLICT"),"different descriptor rejected");
    }
    private static void testConstructorWrapperConflictAndBuilderOrder() {
        NativeSourceBatchTrace trace=new NativeSourceBatchTrace();
        Object track=new Object(),album=new Object(),source=new Object(),
            wrapper=new Object(),descriptor=new Object();
        Object wrongWrapper=new Object();
        trace.descriptorBuilderReturned(descriptor);
        trace.descriptorConstructed(descriptor,wrongWrapper);
        trace.begin(1);trace.pending(1,track,album,source);
        trace.completed(1,true);trace.identified(1,"132465315");
        trace.exactDescriptorChild(track,source,wrapper,descriptor);
        String out=export(trace);
        verify(out.contains("DESCRIPTOR_BIRTH;error=CTOR_AND_BUILDER"),"both witnesses");
        verify(out.contains("CTOR_WRAPPER;error=DIFFERENT_REF"),"wrong wrapper cannot be promoted");
        verify(out.contains("CTOR_BUILDER_ORDER;error=BUILDER_BEFORE_CTOR"),"unexpected observed order");
        verify(wrongWrapper!=wrapper,"fixture wrapper kept live");
        trace.descriptorConstructed(descriptor,wrapper);
        trace.exactDescriptorChild(track,source,wrapper,descriptor);
        verify(export(trace).contains("CTOR_WRAPPER;error=MIXED"),"contradiction visible");
        trace.begin(2);trace.pending(2,track,album,new Object());
        trace.completed(2,true);trace.identified(2,"132465315");
        trace.exactDescriptorChild(track,source,wrapper,descriptor);
        verify(export(trace).contains("SESSION_1_DETAIL;error=AMBIGUOUS_EPOCH"),"replay cannot inherit ledger");
    }
    private static void testConstructorLedgerBoundedAndReferenceOnly() {
        NativeSourceBatchTrace trace=new NativeSourceBatchTrace();
        class NoEquals {
            @Override public boolean equals(Object other) { throw new AssertionError("equals"); }
            @Override public int hashCode() { throw new AssertionError("hashCode"); }
            @Override public String toString() { throw new AssertionError("toString"); }
        }
        Object wrapper=new NoEquals(),first=new NoEquals();
        java.util.ArrayList<Object> keep=new java.util.ArrayList<>();
        trace.descriptorConstructed(first,wrapper);
        for(int i=0;i<128;i++) {
            Object value=new NoEquals();keep.add(value);
            trace.descriptorConstructed(value,wrapper);
        }
        Object track=new Object(),album=new Object(),source=new Object();
        trace.begin(9);trace.pending(9,track,album,source);
        trace.completed(9,true);trace.identified(9,"132465315");
        trace.exactDescriptorChild(track,source,wrapper,first);
        String out=export(trace);
        verify(out.contains("DESCRIPTOR_HISTORY;error=EVICTED"),"capacity explicit");
        verify(out.contains("DESCRIPTOR_BIRTH;error=UNSEEN_EVICTED"),"eviction is not proof of no constructor");
        verify(keep.size()==128,"strong test refs kept");
    }
    private static void testCtorProvenanceAcrossSelectedSource() {
        NativeSourceBatchTrace trace=new NativeSourceBatchTrace();
        Object track=new Object(),album=new Object(),source=new Object(),
            selectedWrapper=new Object(),ctorWrapper=new Object(),descriptor=new Object();
        trace.descriptorConstructed(descriptor,ctorWrapper);
        verify(trace.constructorWrapperFor(descriptor)==ctorWrapper,"exact constructor wrapper available");
        trace.begin(11);trace.pending(11,track,album,source);
        trace.completed(11,true);trace.identified(11,"132465315");
        trace.exactDescriptorChild(track,source,selectedWrapper,descriptor);
        // Distinct wrapper references can still refer to the SAME original
        // Track/Album objects, but not to a proven edition or active renderer.
        trace.exactCtorLineage(track,source,descriptor,track,album,track,album,album,16);
        String out=export(trace);
        verify(out.contains("CTOR_WRAPPER;error=DIFFERENT_REF"),"distinct wrapper observed");
        verify(out.contains("CTOR_CREATOR_TRACK;error=SAME_REF"),"creator track same");
        verify(out.contains("CTOR_CREATOR_ALBUM;error=SAME_REF"),"creator album same");
        verify(out.contains("CTOR_FLOW_TRACK;error=SAME_REF"),"flow track same");
        verify(out.contains("CTOR_FLOW_ALBUM;error=SAME_REF"),"flow album same");
        verify(out.contains("CTOR_FLOW_REASON;error=LATER_FLOW_MATCH"),"strict flow reason");
        verify(out.contains("S08_RENDERER;error=MISSING"),"no renderer promotion");
        trace.exactCtorLineage(track,source,descriptor,new Object(),
                new Object(),new Object(),new Object(),album,-1);
        out=export(trace);
        verify(out.contains("CTOR_CREATOR_TRACK;error=MIXED"),"conflicting identity visible");
        verify(out.contains("CTOR_FLOW_REASON;error=MIXED"),"flow contradiction visible");
    }
    private static void testCtorUnresolvedAndSourceMismatch() {
        NativeSourceBatchTrace trace=new NativeSourceBatchTrace();
        Object track=new Object(),album=new Object(),source=new Object(),
            ctorWrapper=new Object(),desc=new Object();
        trace.descriptorConstructed(desc,ctorWrapper);
        trace.begin(1);trace.pending(1,track,album,source);
        trace.completed(1,true);trace.identified(1,"132465315");
        trace.exactDescriptorChild(track,source,new Object(),desc);
        trace.exactCtorLineage(track,new Object(),desc,track,album,track,album,album,20);
        verify(export(trace).contains("CTOR_CREATOR_TRACK;error=MISSING"),"wrong source excluded");
        trace.exactCtorLineage(track,source,desc,null,null,null,null,null,5);
        String out=export(trace);
        verify(out.contains("CTOR_CREATOR_TRACK;error=UNRESOLVED"),"not wrongly matched");
        verify(out.contains("CTOR_CREATOR_ALBUM;error=UNRESOLVED"),"no creator album");
        verify(out.contains("CTOR_FLOW_REASON;error=WRAPPER_ALBUM_UNSET"),"explicit reason");
        trace.descriptorConstructed(desc,new Object());
        verify(trace.constructorWrapperFor(desc)==null,"conflicted constructor never returned");
    }
    private static void testPrepareToFirstOpenCoarseMonotonicBuckets() {
        java.util.concurrent.atomic.AtomicLong clock=new java.util.concurrent.atomic.AtomicLong(1L);
        NativeSourceBatchTrace trace=new NativeSourceBatchTrace(clock::get);
        Object track=new Object(),album=new Object(),source=new Object(),ds=new Object();
        trace.begin(1);trace.pending(1,track,album,source);
        trace.completed(1,true);trace.identified(1,"132465315");
        trace.warmAtPrepare(1,track,album,source,
            NativeSourceBatchTrace.WarmStatus.PENDING);
        clock.set(700_000_001L);
        trace.originalOpen(track,source,ds,0L,300L,300L);
        String out=export(trace);
        verify(out.contains("PREPARE_TO_FIRST_OPEN;error=UNDER_1S"),"coarse first open");
        verify(out.contains("PREPARE_COUNT;error=ONE"),"count exact prepare");
        trace.warmAtPrepare(1,track,album,source,
            NativeSourceBatchTrace.WarmStatus.MPEG_READY);
        verify(export(trace).contains("PREPARE_COUNT;error=FEW"),"multiple prepares visible");
        verify(export(trace).contains("PREPARE_TO_FIRST_OPEN;error=UNDER_1S"),"first sample immutable");
        NativeSourceBatchTrace slow=new NativeSourceBatchTrace(clock::get);
        slow.begin(2);slow.pending(2,track,album,source);
        slow.completed(2,true);slow.identified(2,"132465315");
        clock.set(1_000_000_000L);
        slow.warmAtPrepare(2,track,album,source,NativeSourceBatchTrace.WarmStatus.NONE);
        clock.set(4_000_000_010L);
        slow.originalOpen(track,source,ds,11L,300L,300L);
        verify(export(slow).contains("PREPARE_TO_FIRST_OPEN;error=THREE_PLUS_SECONDS"),"slow open class");
        NativeSourceBatchTrace unobserved=new NativeSourceBatchTrace(clock::get);
        unobserved.begin(3);unobserved.pending(3,track,album,source);
        unobserved.completed(3,true);unobserved.identified(3,"132465315");
        unobserved.originalOpen(track,source,ds,0L,1L,1L);
        verify(export(unobserved).contains("PREPARE_TO_FIRST_OPEN;error=PREPARE_NOT_OBSERVED"),"missing prepare not guessed");
    }

    private static void testLateBuilderDoesNotRetroactivelyPromoteS02() {
        NativeSourceBatchTrace trace=new NativeSourceBatchTrace();
        Object track=new Object(),album=new Object(),source=new Object(),
            wrapper=new Object(),descriptor=new Object();
        trace.descriptorConstructed(descriptor,wrapper,12);
        trace.begin(1);trace.pending(1,track,album,source);
        trace.completed(1,true);trace.identified(1,"132465315");
        trace.exactDescriptorChild(track,source,wrapper,descriptor);
        trace.exactCtorLineage(track,source,descriptor,null,null,
                null,null,album,12);
        String out=export(trace);
        verify(out.contains("DESCRIPTOR_BIRTH;error=CTOR_ONLY"),"ctor at child");
        verify(out.contains("DESCRIPTOR_BIRTH_AT_EXPORT;error=CTOR_ONLY"),"ctor at export");
        verify(out.contains("BUILDER_RELATIVE_TO_CHILD;error=BUILDER_NOT_OBSERVED"),"builder still unknown");
        verify(out.contains("CTOR_FLOW_REASON;error=CREATOR_NOT_YET_IN_FLOW"),"late Flow reason");
        verify(out.contains("CTOR_FLOW_AT_BIRTH;error=CREATOR_NOT_YET_IN_FLOW"),"constructor birth state");
        verify(out.contains("S02_DESCRIPTOR;error=MISSING"),"no false same builder");
        trace.descriptorBuilderReturned(descriptor);
        out=export(trace);
        verify(out.contains("DESCRIPTOR_BIRTH;error=CTOR_ONLY"),"original child snapshot preserved");
        verify(out.contains("DESCRIPTOR_BIRTH_AT_EXPORT;error=CTOR_AND_BUILDER"),"late builder identity observed");
        verify(out.contains("BUILDER_RELATIVE_TO_CHILD;error=BUILDER_AFTER_CHILD"),"late builder ordering");
        verify(out.contains("S02_DESCRIPTOR;error=MISSING"),"still no retrospective S02 promotion");
    }
    private static void testMissingCreatorFlowReasonCategories() {
        final int[] statuses={10,12,14,15,17,18,19};
        final String[] names={"CREATOR_BIRTH_NOT_OBSERVED","CREATOR_NOT_YET_IN_FLOW",
            "FLOW_BIRTH_CREATOR_MISSING","CREATOR_BIRTH_AMBIGUOUS",
            "CREATOR_ALBUM_MISSING","CREATOR_ALBUM_DIFFERENT","CREATOR_TRACK_NOT_IN_FLOW"};
        for(int i=0;i<statuses.length;i++) {
            NativeSourceBatchTrace trace=new NativeSourceBatchTrace();
            Object track=new Object(),album=new Object(),source=new Object(),
                wrapper=new Object(),descriptor=new Object();
            trace.descriptorConstructed(descriptor,wrapper,statuses[i]);
            trace.begin(i+1);trace.pending(i+1,track,album,source);
            trace.completed(i+1,true);trace.identified(i+1,"132465315");
            trace.exactDescriptorChild(track,source,wrapper,descriptor);
            trace.exactCtorLineage(track,source,descriptor,null,null,null,null,album,statuses[i]);
            String out=export(trace);
            verify(out.contains("CTOR_FLOW_REASON;error="+names[i]),"flow reason exact "+statuses[i]);
            verify(out.contains("CTOR_FLOW_AT_BIRTH;error="+names[i]),"birth reason exact "+statuses[i]);
            verify(out.contains("CTOR_CREATOR_TRACK;error=UNRESOLVED"),"not guessed creator");
            verify(out.contains("S08_RENDERER;error=MISSING"),"not promoted renderer");
        }
    }
    private static void testFirstOpenToFirstPositiveReadCoarseAndStrict() {
        java.util.concurrent.atomic.AtomicLong clock=new java.util.concurrent.atomic.AtomicLong(1L);
        NativeSourceBatchTrace trace=new NativeSourceBatchTrace(clock::get);
        Object track=new Object(),album=new Object(),source=new Object(),ds=new Object();
        trace.begin(1);trace.pending(1,track,album,source);
        trace.completed(1,true);trace.identified(1,"132465315");
        trace.warmAtPrepare(1,track,album,source,NativeSourceBatchTrace.WarmStatus.PENDING);
        clock.set(200_000_001L);
        trace.originalOpen(track,source,ds,0L,300L,300L);
        clock.set(800_000_001L);
        trace.originalPositiveRead(track,new Object(),ds);
        trace.originalPositiveRead(track,source,new Object());
        verify(export(trace).contains("FIRST_OPEN_TO_FIRST_READ;error=MISSING"),"foreign reads ignored");
        trace.originalPositiveRead(track,source,ds);
        verify(export(trace).contains("FIRST_OPEN_TO_FIRST_READ;error=UNDER_1S"),"same first open only");
        clock.set(4_000_000_001L);
        trace.originalOpen(track,source,ds,0L,300L,300L);
        trace.originalPositiveRead(track,source,ds);
        verify(export(trace).contains("FIRST_OPEN_TO_FIRST_READ;error=UNDER_1S"),"first read immutable");
        NativeSourceBatchTrace missing=new NativeSourceBatchTrace(clock::get);
        missing.begin(9);missing.pending(9,track,album,source);
        missing.completed(9,true);missing.identified(9,"132465315");
        missing.originalOpen(track,source,ds,0L,300L,300L);
        missing.originalOpen(track,source,ds,0L,300L,300L);
        missing.originalPositiveRead(track,source,ds);
        verify(export(missing).contains("FIRST_OPEN_TO_FIRST_READ;error=MISSING"),"do not bind after reopen");
    }
    private static void testCtorChildBirthBundleKeepsUnprovenStagesMissing() {
        NativeSourceBatchTrace trace=new NativeSourceBatchTrace();
        Object track=new Object(),source=new Object(),album=new Object();
        Object ctorWrapper=new Object(),childWrapper=new Object(),descriptor=new Object();
        trace.descriptorConstructed(descriptor,ctorWrapper,11,
            "NO_TRACK_SCOPE","OTHER_WRAPPER_SCOPE");
        trace.begin(5);trace.pending(5,track,album,source);
        trace.completed(5,true);trace.identified(5,"132465315");
        trace.exactDescriptorChild(track,source,childWrapper,descriptor);
        trace.exactCtorChildBirth(track,source,
            "NO_TRACK_SCOPE_11","OTHER_CREATOR_SCOPE","NO_BIRTH_TRACK",
            "NO_LATER_FLOW_WITNESS","PRE_FLOW_12","EXACT_CREATOR_SCOPE",
            "SAME_SELECTED_REFERENCE","LATER_FLOW_OBSERVED","ONE_OR_BOTH_TRACKS_MISSING");
        String out=export(trace);
        verify(out.contains("CTOR_DESCRIPTOR_TRACK_SCOPE;error=NO_TRACK_SCOPE"),
            "constructor scope captured, not borrowed");
        verify(out.contains("CTOR_DESCRIPTOR_WRAPPER_SCOPE;error=OTHER_WRAPPER_SCOPE"),
            "constructor active wrapper differs");
        verify(out.contains("CTOR_BIRTH_SCOPE;error=NO_TRACK_SCOPE_11"),
            "constructor wrapper birth without track");
        verify(out.contains("CTOR_BIRTH_CREATOR;error=OTHER_CREATOR_SCOPE"),
            "constructor wrapper not trusted creator");
        verify(out.contains("CTOR_BIRTH_TRACK;error=NO_BIRTH_TRACK"),
            "do not invent constructor Track");
        verify(out.contains("CHILD_BIRTH_SCOPE;error=PRE_FLOW_12"),
            "selected child has independent birth");
        verify(out.contains("CHILD_BIRTH_CREATOR;error=EXACT_CREATOR_SCOPE"),
            "selected child birth creator separate");
        verify(out.contains("CHILD_BIRTH_TRACK;error=SAME_SELECTED_REFERENCE"),
            "selected child birth exact reference");
        verify(out.contains("CTOR_CHILD_BIRTH_TRACK_PAIR;error=ONE_OR_BOTH_TRACKS_MISSING"),
            "no false same track proof");
        verify(out.contains("S02_DESCRIPTOR;error=MISSING"),"not a builder join");
        verify(out.contains("S08_RENDERER;error=MISSING"),"not renderer evidence");
        NativeSourceBatchTrace unrelated=new NativeSourceBatchTrace();
        unrelated.begin(6);unrelated.pending(6,track,album,new Object());
        unrelated.completed(6,true);unrelated.identified(6,"132465315");
        unrelated.exactCtorChildBirth(track,source,"X","Y","Z","X","Y","Z","X","Y","Z");
        verify(export(unrelated).contains("CTOR_BIRTH_SCOPE;error=MISSING"),
            "foreign source cannot set birth evidence");
    }
    private static void testRepeatedTargetEpochsPreserveUnattributedScopedBirth() {
        NativeSourceBatchTrace trace=new NativeSourceBatchTrace();
        Object track=new Object(),source=new Object(),album=new Object();
        Object ctorWrapper=new Object(),childWrapper=new Object(),descriptor=new Object();
        trace.descriptorConstructed(descriptor,ctorWrapper,11,
            "NO_TRACK_SCOPE","OTHER_WRAPPER_SCOPE");
        trace.begin(5);trace.pending(5,track,album,source);
        trace.completed(5,true);trace.identified(5,"132465315");
        trace.begin(6);trace.pending(6,track,album,source);
        trace.completed(6,true);trace.identified(6,"132465315");
        trace.observe(NativeSourceBatchTrace.Stage.S03_FACTORY,track,source);
        trace.exactDescriptorChild(track,source,childWrapper,descriptor);
        trace.scopedCtorChildBirth(track,source,childWrapper,descriptor,
            "NO_TRACK_SCOPE_11","OTHER_CREATOR_SCOPE","NO_BIRTH_TRACK",
            "NO_LATER_FLOW_WITNESS","PRE_FLOW_12","EXACT_CREATOR_SCOPE",
            "SAME_SELECTED_REFERENCE","LATER_FLOW_OBSERVED",
            "ONE_OR_BOTH_TRACKS_MISSING");
        trace.scopedCtorChildBirth(track,source,childWrapper,descriptor,
            "NO_TRACK_SCOPE_11","OTHER_CREATOR_SCOPE","NO_BIRTH_TRACK",
            "NO_LATER_FLOW_WITNESS","PRE_FLOW_12","EXACT_CREATOR_SCOPE",
            "SAME_SELECTED_REFERENCE","LATER_FLOW_OBSERVED",
            "ONE_OR_BOTH_TRACKS_MISSING");
        String before=export(trace);
        verify(before.contains("TARGET_2010;error=MULTIPLE_SESSIONS"),
            "multiple real setter epochs preserved");
        verify(before.contains("TARGET_TRACK_REF_REUSE;error=ALL_SAME_REFERENCE"),
            "the reused Track reference is measured");
        verify(before.contains("TARGET_SOURCE_REF_REUSE;error=ALL_SAME_REFERENCE"),
            "the reused source reference is measured");
        verify(before.contains("SESSION_1_S03_FACTORY;error=AMBIGUOUS"),
            "no same-current-epoch guess");
        verify(before.contains("SESSION_1_DETAIL;error=AMBIGUOUS_EPOCH"),
            "per epoch detail stays withheld");
        verify(before.contains("UNATTRIBUTED_SCOPED_CHILD_COUNT;error=ONE"),
            "exact tuple deduplicated without assignment to epoch");
        verify(before.contains("UNATTRIBUTED_SCOPED_CHILD_1_CTOR_WRAPPER_REF;error=DIFFERENT_REF"),
            "historical ctor reference different");
        verify(before.contains("UNATTRIBUTED_SCOPED_CHILD_1_CTOR_BIRTH_TRACK;error=NO_BIRTH_TRACK"),
            "we do not invent missing constructor Track");
        verify(before.contains("UNATTRIBUTED_SCOPED_CHILD_1_CHILD_BIRTH_TRACK;error=SAME_SELECTED_REFERENCE"),
            "child identity captured at callback only");
        verify(before.contains("UNATTRIBUTED_SCOPED_CHILD_1_BUILDER_AFTER_CHILD;error=BUILDER_NOT_OBSERVED"),
            "pre-builder snapshot does not claim S02");
        trace.descriptorBuilderReturned(descriptor);
        String after=export(trace);
        verify(after.contains("UNATTRIBUTED_SCOPED_CHILD_1_BUILDER_AFTER_CHILD;error=BUILDER_AFTER_CHILD"),
            "late builder classified without changing stage");
        verify(after.contains("SESSION_1_S02_DESCRIPTOR;error=MISSING"),
            "late builder may not retroactively grant S02");
        verify(after.contains("SESSION_1_S08_RENDERER;error=MISSING"),
            "no renderer claim");
        NativeSourceBatchTrace unrelated=new NativeSourceBatchTrace();
        unrelated.scopedCtorChildBirth(track,source,childWrapper,descriptor,
            "X","X","X","X","X","X","X","X","X");
        verify(export(unrelated).contains("UNATTRIBUTED_SCOPED_CHILD_COUNT;error=NONE"),
            "no constructor ledger means no snapshot");
    }
    private static void testDistinctSourceEpochsAreNotCollapsed() {
        NativeSourceBatchTrace trace=new NativeSourceBatchTrace();
        Object track=new Object(),album=new Object();
        Object a=new Object(),b=new Object();
        trace.begin(1);trace.pending(1,track,album,a);
        trace.completed(1,true);trace.identified(1,"132465315");
        trace.begin(2);trace.pending(2,track,album,b);
        trace.completed(2,true);trace.identified(2,"132465315");
        String out=export(trace);
        verify(out.contains("TARGET_TRACK_REF_REUSE;error=ALL_SAME_REFERENCE"),
            "reused Track recognized");
        verify(out.contains("TARGET_SOURCE_REF_REUSE;error=NOT_ALL_SAME_REFERENCE"),
            "distinct source reference recognized");
        verify(out.contains("SESSION_1_S08_RENDERER;error=MISSING"),
            "no false renderer promotion");
    }
    private static void testB65SetterSnapshotAndOriginalChildEpoch() {
        NativeSourceBatchTrace x=new NativeSourceBatchTrace();
        Object track=new Object(),sourceA=new Object(),sourceB=new Object();
        Object albumA=new Object(),albumB=new Object();
        x.begin(1);x.pending(1,track,albumA,sourceA);
        x.identified(1,"132465315");x.completed(1,true);
        x.begin(2);x.pending(2,track,albumB,sourceB);
        x.identified(2,"132465315");x.completed(2,true);
        String out=export(x);
        verify(out.contains("SESSION_2_PREVIOUS_SOURCE_OTHER_AT_SETTER;error=ONE"),
            "b65_source_distinct_at_callback");
        verify(out.contains("SESSION_2_PREVIOUS_ALBUM_OTHER_AT_SETTER;error=ONE"),
            "b65_album_distinct_at_callback");
        Object d=new Object(),cw=new Object(),w=new Object();
        x.descriptorConstructed(d,cw);
        x.scopedCtorChildBirth(track,sourceB,w,d,"X","X","X","X","X","X","X","X","X");
        out=export(x);
        verify(out.contains("SETTER_SOURCE_JOIN_AT_CAPTURE;error=ONE_EXACT_SOURCE_EPOCH"),
            "b65_exact_original_source_at_capture");
        verify(out.contains("SETTER_ALBUM_RELATION_AT_CAPTURE;error=NOT_ATTESTED"),
            "b65_no_album_inference");
        verify(out.contains("SESSION_2_S02_DESCRIPTOR;error=MISSING"),
            "b65_no_builder_promotion");
        verify(out.contains("SESSION_2_S08_RENDERER;error=MISSING"),
            "b65_no_renderer_promotion");
        NativeSourceBatchTrace y=new NativeSourceBatchTrace();
        y.begin(1);y.pending(1,track,albumA,sourceA);
        y.identified(1,"132465315");y.completed(1,true);
        y.begin(2);y.pending(2,track,albumA,sourceA);
        y.identified(2,"132465315");y.completed(2,true);
        y.descriptorConstructed(d,cw);
        y.scopedCtorChildBirth(track,sourceA,w,d,"X","X","X","X","X","X","X","X","X");
        verify(export(y).contains("SETTER_SOURCE_JOIN_AT_CAPTURE;error=MULTIPLE_EXACT_SOURCE_EPOCHS"),
            "b65_reused_source_does_not_assign_epoch");
    }
    private static void testB66UniqueSourceCapturesParallelEventsButNeverPromotesStages() {
        NativeSourceBatchTrace x=new NativeSourceBatchTrace();
        Object track=new Object(),oldSource=new Object(),newSource=new Object(),
            oldAlbum=new Object(),newAlbum=new Object();
        x.begin(1);x.pending(1,track,oldAlbum,oldSource);
        x.identified(1,"132465315");x.completed(1,true);
        x.begin(2);x.pending(2,track,newAlbum,newSource);
        x.identified(2,"132465315");x.completed(2,true);
        x.observe(NativeSourceBatchTrace.Stage.S03_FACTORY,track,newSource);
        x.observe(NativeSourceBatchTrace.Stage.S04_CHILD_SOURCE,track,newSource);
        x.originalOpen(track,newSource,new Object(),0L,-1L,100L);
        x.originalPositiveRead(track,newSource,new Object());
        x.observePeriod(2,track,newAlbum,newSource);
        x.currentCreator(track,newAlbum,newSource,20);
        x.sourceScopedChild(track,newSource,newAlbum,newAlbum,new Object(),false);
        String out=export(x);
        verify(out.contains("SESSION_2_SOURCE_EVENT_S03_FACTORY;error=ONE"),
            "b66_source_scoped_factory");
        verify(out.contains("SESSION_2_SOURCE_EVENT_S04_CHILD_SOURCE;error=ONE"),
            "b66_source_scoped_child");
        verify(out.contains("SESSION_2_SOURCE_EVENT_S06_PERIOD_PREPARE;error=ONE"),
            "b66_source_scoped_period");
        verify(out.contains("SESSION_2_SOURCE_EXO_OPEN_CALLBACKS;error=ONE"),
            "b66_source_scoped_open");
        verify(out.contains("SESSION_2_SOURCE_EXO_POSITIVE_READ_CALLBACKS;error=ONE"),
            "b66_source_scoped_read");
        verify(out.contains("SESSION_2_PERIOD_EXPLICIT_EPOCH_SOURCE_MATCH;error=ONE"),
            "b66_period_exact_epoch");
        verify(out.contains("SESSION_2_CURRENT_CREATOR_SOURCE_ALBUM;error=SAME_REF"),
            "b66_current_creator_source_and_album");
        verify(out.contains("SESSION_2_SOURCE_CHILD_LINK_ALBUM;error=SAME_REF"),
            "b66_child_setter_album");
        verify(out.contains("SESSION_2_SOURCE_CHILD_INPUT_ALBUM;error=SAME_REF"),
            "b66_child_album_value");
        verify(out.contains("SESSION_2_SOURCE_CHILD_BUILDER_LEDGER;error=BUILDER_NOT_ATTESTED"),
            "b66_no_builder_grant");
        verify(out.contains("SESSION_2_S03_FACTORY;error=AMBIGUOUS"),
            "b66_strict_ambiguous_stays");
        verify(out.contains("SESSION_2_S08_RENDERER;error=MISSING"),
            "b66_renderer_not_proven");
        verify(out.contains("SOURCE_FIRST;error=NOT_CONNECTED"),
            "b66_no_source_admission");
    }
    private static void testB66SharedSourceFailsClosed() {
        NativeSourceBatchTrace x=new NativeSourceBatchTrace();
        Object track=new Object(),source=new Object(),album=new Object();
        x.begin(1);x.pending(1,track,album,source);
        x.identified(1,"132465315");x.completed(1,true);
        x.begin(2);x.pending(2,track,album,source);
        x.identified(2,"132465315");x.completed(2,true);
        x.observe(NativeSourceBatchTrace.Stage.S03_FACTORY,track,source);
        x.sourceScopedChild(track,source,album,album,new Object(),true);
        String out=export(x);
        verify(out.contains("SESSION_1_SOURCE_EVENT_S03_FACTORY;error=NONE"),
            "b66_reused_source_does_not_assign_first");
        verify(out.contains("SESSION_2_SOURCE_EVENT_S03_FACTORY;error=NONE"),
            "b66_reused_source_does_not_assign_second");
        verify(out.contains("SESSION_2_SOURCE_CHILD_CALLBACKS;error=NONE"),
            "b66_child_cannot_choose_reused_source");
        verify(out.contains("SESSION_1_S03_FACTORY;error=AMBIGUOUS"),
            "b66_old_strict_guard");
    }
    private static void testB66UnattestedAlbumAndPresettedFactory() {
        NativeSourceBatchTrace x=new NativeSourceBatchTrace();
        Object track=new Object(),source=new Object(),album=new Object();
        x.observe(NativeSourceBatchTrace.Stage.S03_FACTORY,track,source);
        x.begin(1);x.pending(1,track,album,source);
        x.identified(1,"132465315");x.completed(1,true);
        x.sourceScopedChild(track,source,null,new Object(),new Object(),true);
        String out=export(x);
        verify(out.contains("SESSION_1_PRESETTER_SOURCE_EVENT_S03_FACTORY;error=NONE"),
            "b66_albumless_presetter_not_backfilled_into_album_epoch");
        verify(out.contains("SESSION_1_SOURCE_CHILD_LINK_ALBUM;error=UNAVAILABLE"),
            "b66_link_album_missing");
        verify(out.contains("SESSION_1_SOURCE_CHILD_INPUT_ALBUM;error=DIFFERENT_REF"),
            "b66_child_album_not_assumed");
        verify(out.contains("SESSION_1_SOURCE_CHILD_BUILDER_LEDGER;error=EXACT_DESCRIPTOR_SEEN_IN_BUILDER_LEDGER"),
            "b66_builder_ledger_only");
        verify(out.contains("SESSION_1_S08_RENDERER;error=MISSING"),
            "b66_no_renderer_grant_from_presetter");
    }

    // The test controls only its own WeakReference: source/album are not
    // retained by our production trace after the successful setter.
    private static void clearOldSourceWeakForTest(NativeSourceBatchTrace trace) {
        try {
            java.lang.reflect.Field frames=NativeSourceBatchTrace.class.getDeclaredField("frames");
            frames.setAccessible(true);
            java.util.ArrayList<?> values=(java.util.ArrayList<?>)frames.get(trace);
            Object first=values.get(0);
            java.lang.reflect.Field source=first.getClass().getDeclaredField("source");
            source.setAccessible(true);
            ((java.lang.ref.WeakReference<?>)source.get(first)).clear();
            java.lang.reflect.Field album=first.getClass().getDeclaredField("album");
            album.setAccessible(true);
            ((java.lang.ref.WeakReference<?>)album.get(first)).clear();
        } catch(ReflectiveOperationException e) {
            throw new IllegalStateException("test-only weak expiry",e);
        }
    }
    private static void clearAlbumWeakForTest(NativeSourceBatchTrace trace,int index) {
        try {
            java.lang.reflect.Field frames=NativeSourceBatchTrace.class.getDeclaredField("frames");
            frames.setAccessible(true);
            java.util.ArrayList<?> values=(java.util.ArrayList<?>)frames.get(trace);
            Object frame=values.get(index);
            java.lang.reflect.Field album=frame.getClass().getDeclaredField("album");
            album.setAccessible(true);
            ((java.lang.ref.WeakReference<?>)album.get(frame)).clear();
        } catch(ReflectiveOperationException e) {
            throw new IllegalStateException("test-only Album weak expiry",e);
        }
    }
    private static void testB70PreSetterRequiresExactAlbumTuple() {
        NativeSourceBatchTrace exact=new NativeSourceBatchTrace();
        Object track=new Object(),album=new Object(),source=new Object();
        exact.observe(NativeSourceBatchTrace.Stage.S03_FACTORY,track,album,source);
        exact.begin(1);exact.pending(1,track,album,source);
        exact.identified(1,"132465315");exact.completed(1,true);
        String out=export(exact);
        verify(out.contains("SESSION_1_PRESETTER_SOURCE_EVENT_S03_FACTORY;error=ONE"),
            "b70_exact_track_album_source_presetter_retained");
        verify(out.contains("SESSION_1_S03_FACTORY;error=SAME_SELECTION"),
            "b70_exact_presetter_stage_source_qualified");
        verify(out.contains("SESSION_1_S02_DESCRIPTOR;error=MISSING"),
            "b70_presetter_factory_does_not_invent_descriptor");
    }

    private static void testB67ExpiredPriorDoesNotMaskLiveSelectedSource() {
        NativeSourceBatchTrace x=new NativeSourceBatchTrace();
        Object track=new Object(),oldSource=new Object(),newSource=new Object(),
            oldAlbum=new Object(),newAlbum=new Object();
        x.begin(1);x.pending(1,track,oldAlbum,oldSource);
        x.identified(1,"132465315");x.completed(1,true);
        clearOldSourceWeakForTest(x);
        x.begin(2);x.pending(2,track,newAlbum,newSource);
        x.identified(2,"132465315");x.completed(2,true);
        x.observe(NativeSourceBatchTrace.Stage.S03_FACTORY,track,newSource);
        x.observe(NativeSourceBatchTrace.Stage.S04_CHILD_SOURCE,track,newSource);
        Object dataSource=new Object();
        x.originalOpen(track,newSource,dataSource,0L,-1L,100L);
        x.originalPositiveRead(track,newSource,dataSource);
        x.observePeriod(2,track,newAlbum,newSource);
        x.currentCreator(track,newAlbum,newSource,20);
        x.sourceScopedChild(track,newSource,null,new Object(),new Object(),false);
        String out=export(x);
        verify(out.contains("SESSION_2_PREVIOUS_SOURCE_LOST_AT_SETTER;error=ONE"),
            "b67_setter_saw_gced_prior");
        verify(out.contains("SESSION_2_SOURCE_EVENT_S03_FACTORY;error=ONE"),
            "b67_factory_same_live_source");
        verify(out.contains("SESSION_2_SOURCE_EVENT_S04_CHILD_SOURCE;error=ONE"),
            "b67_child_same_live_source");
        verify(out.contains("SESSION_2_SOURCE_EVENT_S06_PERIOD_PREPARE;error=ONE"),
            "b67_explicit_prepare_same_live_source");
        verify(out.contains("SESSION_2_SOURCE_EXO_OPEN_CALLBACKS;error=ONE"),
            "b67_open_same_live_source");
        verify(out.contains("SESSION_2_SOURCE_EXO_POSITIVE_READ_CALLBACKS;error=ONE"),
            "b67_read_same_live_source");
        verify(out.contains("SESSION_2_SOURCE_JOIN_EXPIRED_PRIOR_PROBES;error=MANY"),
            "b67_gced_prior_marked_separately");
        verify(out.contains("SESSION_2_SOURCE_JOIN_LIVE_PRIOR_PROBES;error=NONE"),
            "b67_provenance_never_rebranded_all_live");
        verify(out.contains("SESSION_2_CURRENT_CREATOR_SOURCE_ALBUM;error=SAME_REF"),
            "b67_live_album_identity_at_creator");
        verify(out.contains("SESSION_2_SOURCE_CREATOR_CHILD_ORDER;error=CREATOR_BEFORE_CHILD"),
            "b67_callback_order_not_inferred");
        verify(out.contains("SESSION_2_SOURCE_CHILD_INPUT_ALBUM;error=DIFFERENT_REF"),
            "b67_child_input_is_not_selected_album");
        verify(out.contains("SESSION_2_S02_DESCRIPTOR;error=MISSING"),
            "b67_builder_not_promoted");
        verify(out.contains("SESSION_2_S03_FACTORY;error=AMBIGUOUS"),
            "b67_strict_stage_still_ambiguous");
        verify(out.contains("SESSION_2_S08_RENDERER;error=MISSING"),
            "b67_renderer_no_grant");
        verify(out.contains("SOURCE_FIRST;error=NOT_CONNECTED"),
            "b67_no_substitution");
    }
    private static void testB67ChildBeforeCreatorAndDuplicatedSourceRemainDistinct() {
        NativeSourceBatchTrace x=new NativeSourceBatchTrace();
        Object track=new Object(),source=new Object(),album=new Object();
        x.begin(1);x.pending(1,track,album,source);
        x.identified(1,"132465315");x.completed(1,true);
        x.sourceScopedChild(track,source,null,new Object(),new Object(),false);
        x.currentCreator(track,album,source,20);
        String out=export(x);
        verify(out.contains("SESSION_1_SOURCE_CREATOR_CHILD_ORDER;error=CHILD_BEFORE_CREATOR"),
            "b67_child_before_creator_visible");
        verify(out.contains("SESSION_1_SOURCE_CHILD_LINK_ALBUM;error=UNAVAILABLE"),
            "b67_child_album_not_guessed_from_later_creator");
        verify(out.contains("SESSION_1_CURRENT_CREATOR_SOURCE_ALBUM;error=SAME_REF"),
            "b67_later_creator_does_not_promote_child_album");
        x.begin(2);x.pending(2,track,album,source);
        x.identified(2,"132465315");x.completed(2,true);
        x.observe(NativeSourceBatchTrace.Stage.S04_CHILD_SOURCE,track,source);
        x.sourceScopedChild(track,source,album,album,new Object(),true);
        out=export(x);
        verify(out.contains("SESSION_1_SOURCE_EVENT_S04_CHILD_SOURCE;error=NONE"),
            "b67_two_live_source_epochs_stop_new_stage_proof");
        verify(out.contains("SESSION_2_SOURCE_EVENT_S04_CHILD_SOURCE;error=NONE"),
            "b67_two_live_source_epochs_stop_sibling_proof");
        verify(out.contains("SESSION_2_SOURCE_CHILD_CALLBACKS;error=NONE"),
            "b67_two_live_source_epochs_stop_child_proof");
        verify(out.contains("SESSION_2_S08_RENDERER;error=MISSING"),
            "b67_renderer_guard");
    }
    private static void testB67NoSourceNoMatchingEpochAndNoStaleReplay() {
        NativeSourceBatchTrace x=new NativeSourceBatchTrace();
        Object track=new Object(),source=new Object(),album=new Object(),
            outsider=new Object();
        x.begin(1);x.pending(1,track,album,source);
        x.identified(1,"132465315");x.completed(1,true);
        x.observe(NativeSourceBatchTrace.Stage.S03_FACTORY,track,outsider);
        x.sourceScopedChild(track,outsider,album,album,new Object(),true);
        x.originalOpen(track,outsider,new Object(),0L,-1L,20L);
        String out=export(x);
        verify(out.contains("SESSION_1_SOURCE_EVENT_S03_FACTORY;error=NONE"),
            "b67_no_foreign_source_attribution");
        verify(out.contains("SESSION_1_SOURCE_CHILD_CALLBACKS;error=NONE"),
            "b67_no_foreign_child_attribution");
        verify(out.contains("SESSION_1_SOURCE_EXO_OPEN_CALLBACKS;error=NONE"),
            "b67_no_foreign_open_attribution");
        verify(out.contains("SESSION_1_S08_RENDERER;error=MISSING"),
            "b67_no_foreign_renderer_proof");
    }
    private static void testB68SourceChildBirthAndFirstReadAfterOldEpochGC() {
        NativeSourceBatchTrace trace=new NativeSourceBatchTrace();
        Object track=new Object(),oldAlbum=new Object(),oldSource=new Object(),
            album=new Object(),source=new Object(),ds=new Object(),
            descriptor=new Object(),ctorWrapper=new Object(),childWrapper=new Object();
        trace.begin(1);trace.pending(1,track,oldAlbum,oldSource);
        trace.identified(1,"132465315");trace.completed(1,true);
        clearOldSourceWeakForTest(trace);
        trace.begin(2);trace.pending(2,track,album,source);
        trace.identified(2,"132465315");trace.completed(2,true);
        trace.descriptorConstructed(descriptor,ctorWrapper,11,"NO_TRACK_SCOPE","NO_WRAPPER_SCOPE");
        trace.sourceScopedChild(track,source,null,childWrapper,childWrapper,false,descriptor);
        trace.currentCreator(track,album,source,20);
        trace.descriptorBuilderReturned(descriptor); // later is not child birth proof
        trace.originalOpen(track,source,ds,0L,-1L,100L);
        StageBAudioEvidence evidence=new StageBAudioEvidence();
        evidence.setSourceBatchTrace(trace);
        evidence.rememberPendingFirstRead(ds,track,source);
        evidence.onExoSourceInstanceRead(ds,24);
        evidence.onExoSourceInstanceRead(ds,24); // no duplicate credit
        String out=export(trace);
        verify(out.contains("SESSION_2_SOURCE_CHILD_DESCRIPTOR_CTOR_AT_CHILD;error=CONSTRUCTED"),
            "b68_exact_constructor_birth");
        verify(out.contains("SESSION_2_SOURCE_CHILD_DESCRIPTOR_BUILDER_AT_CHILD;error=NOT_YET_SEEN"),
            "b68_late_builder_not_backfilled");
        verify(out.contains("SESSION_2_SOURCE_CHILD_DESCRIPTOR_CTOR_WRAPPER;error=DIFFERENT_REF"),
            "b68_constructor_wrapper_not_child");
        verify(out.contains("SESSION_2_SOURCE_CHILD_LATE_CREATOR_ALBUM;error=SAME_REF"),
            "b68_later_creator_album_not_birth_album");
        verify(out.contains("SESSION_2_SOURCE_CHILD_LINK_ALBUM;error=UNAVAILABLE"),
            "b68_no_child_album_inference");
        verify(out.contains("SESSION_2_SOURCE_EXO_POSITIVE_READ_CALLBACKS;error=ONE"),
            "b68_one_original_positive_read_attested");
        verify(out.contains("SESSION_2_SOURCE_JOIN_EXPIRED_PRIOR_PROBES;error=MANY"),
            "b68_expired_prior_tracked_separately");
        verify(out.contains("SESSION_2_S02_DESCRIPTOR;error=MISSING"),
            "b68_no_s02_promotion");
        verify(out.contains("SESSION_2_S08_RENDERER;error=MISSING"),
            "b68_no_s08_promotion");
    }
    private static void testB68PendingReadInvalidationNeverCreditsOldOpen() {
        NativeSourceBatchTrace trace=new NativeSourceBatchTrace();
        Object track=new Object(),album=new Object(),source=new Object(),ds=new Object();
        trace.begin(1);trace.pending(1,track,album,source);
        trace.identified(1,"132465315");trace.completed(1,true);
        StageBAudioEvidence evidence=new StageBAudioEvidence();
        evidence.setSourceBatchTrace(trace);
        evidence.rememberPendingFirstRead(ds,track,source);
        evidence.onExoSourceInstanceOpenFailure(ds);
        evidence.onExoSourceInstanceRead(ds,20);
        String out=export(trace);
        verify(out.contains("SESSION_1_SOURCE_EXO_POSITIVE_READ_CALLBACKS;error=NONE"),
            "b68_failed_open_must_not_credit_read");
        evidence.rememberPendingFirstRead(ds,track,source);
        evidence.onExoSourceInstanceClose(ds);
        evidence.onExoSourceInstanceRead(ds,20);
        out=export(trace);
        verify(out.contains("SESSION_1_SOURCE_EXO_POSITIVE_READ_CALLBACKS;error=NONE"),
            "b68_close_must_not_credit_read");
    }

    private static void testB69FactoryBeforeChildThenExactOriginalOpen() {
        NativeSourceBatchTrace t=new NativeSourceBatchTrace();
        Object track=new Object(),oldAlbum=new Object(),oldSource=new Object(),
            source=new Object(),album=new Object(),descriptor=new Object(),
            ctorWrapper=new Object(),childWrapper=new Object(),factory=new Object();
        t.begin(1);t.pending(1,track,oldAlbum,oldSource);
        t.identified(1,"132465315");t.completed(1,true);
        clearOldSourceWeakForTest(t);
        t.begin(2);t.pending(2,track,album,source);
        t.identified(2,"132465315");t.completed(2,true);
        t.descriptorConstructed(descriptor,ctorWrapper,11,"NO_TRACK_SCOPE","NO_WRAPPER_SCOPE");
        t.sourceScopedFactory(track,source,descriptor,null);
        t.sourceScopedChild(track,source,null,childWrapper,childWrapper,false,descriptor);
        t.sourceScopedFirstOpenDescriptor(track,source,descriptor,factory,null,true);
        t.currentCreator(track,album,source,20);
        String out=export(t);
        verify(out.contains("SESSION_2_SOURCE_FACTORY_CALLBACKS;error=ONE"),
            "b69_source_factory_count");
        verify(out.contains("SESSION_2_SOURCE_FACTORY_CHILD_ORDER;error=FACTORY_BEFORE_CHILD"),
            "b69_factory_before_child");
        verify(out.contains("SESSION_2_SOURCE_FACTORY_CHILD_DESCRIPTOR;error=SAME_REF"),
            "b69_original_descriptor_identity_child_factory");
        verify(out.contains("SESSION_2_SOURCE_FACTORY_DESCRIPTOR_CTOR;error=CONSTRUCTED"),
            "b69_ctor_at_factory");
        verify(out.contains("SESSION_2_SOURCE_FACTORY_DESCRIPTOR_BUILDER;error=NOT_YET_SEEN"),
            "b69_no_auto_builder_credit");
        verify(out.contains("SESSION_2_SOURCE_FACTORY_ALBUM_AT_CALLBACK;error=UNAVAILABLE"),
            "b69_factory_album_does_not_infer_late_creator");
        verify(out.contains("SESSION_2_SOURCE_FIRST_OPEN_DESCRIPTOR_CHILD;error=SAME_REF"),
            "b69_first_open_exact_child_descriptor");
        verify(out.contains("SESSION_2_SOURCE_FIRST_OPEN_DESCRIPTOR_FACTORY;error=SAME_REF"),
            "b69_first_open_exact_factory_descriptor");
        verify(out.contains("SESSION_2_SOURCE_FIRST_OPEN_FACTORY;error=PRESENT"),
            "b69_factory_at_open");
        verify(out.contains("SESSION_2_SOURCE_FIRST_OPEN_INSTANCE;error=SAME_REF"),
            "b69_exact_datasource_at_open");
        verify(out.contains("SESSION_2_SOURCE_FIRST_OPEN_ALBUM;error=UNAVAILABLE"),
            "b69_album_unproven_at_open");
        verify(out.contains("SESSION_2_SOURCE_CHILD_LATE_CREATOR_ALBUM;error=SAME_REF"),
            "b69_later_album_separate");
        verify(out.contains("SESSION_2_S02_DESCRIPTOR;error=MISSING"),
            "b69_constructor_is_not_strict_builder");
        verify(out.contains("SESSION_2_S08_RENDERER;error=MISSING"),
            "b69_no_renderer_grant");
        verify(out.contains("SOURCE_FIRST;error=NOT_CONNECTED"),
            "b69_source_first_still_off");
    }
    private static void testB69ChildBeforeFactoryAndLateBuilderNotPromoted() {
        NativeSourceBatchTrace t=new NativeSourceBatchTrace();
        Object track=new Object(),source=new Object(),album=new Object(),
            descriptor=new Object(),ctorWrapper=new Object(),childWrapper=new Object(),
            factory=new Object();
        t.begin(1);t.pending(1,track,album,source);
        t.identified(1,"132465315");t.completed(1,true);
        t.descriptorConstructed(descriptor,ctorWrapper);
        t.sourceScopedChild(track,source,null,childWrapper,childWrapper,false,descriptor);
        t.sourceScopedFactory(track,source,descriptor,null);
        t.descriptorBuilderReturned(descriptor);
        t.sourceScopedFirstOpenDescriptor(track,source,descriptor,factory,null,true);
        String out=export(t);
        verify(out.contains("SESSION_1_SOURCE_FACTORY_CHILD_ORDER;error=CHILD_BEFORE_FACTORY"),
            "b69_child_before_factory");
        verify(out.contains("SESSION_1_SOURCE_FACTORY_CHILD_DESCRIPTOR;error=SAME_REF"),
            "b69_later_factory_exact");
        verify(out.contains("SESSION_1_SOURCE_CHILD_DESCRIPTOR_BUILDER_AT_CHILD;error=NOT_YET_SEEN"),
            "b69_late_builder_not_retroactive");
        verify(out.contains("SESSION_1_SOURCE_DESCRIPTOR_BUILDER_AFTER_CHILD;error=MATCHED_AFTER_CHILD"),
            "b69_late_builder_exact_identity");
        verify(out.contains("SESSION_1_S02_DESCRIPTOR;error=MISSING"),
            "b69_late_builder_still_no_strict_s02");
    }
    private static void testB69WrongDescriptorAndDuplicatedSourceFailClosed() {
        NativeSourceBatchTrace t=new NativeSourceBatchTrace();
        Object track=new Object(),source=new Object(),album=new Object(),
            childDesc=new Object(),wrongDesc=new Object(),wrapper=new Object(),factory=new Object();
        t.begin(1);t.pending(1,track,album,source);
        t.identified(1,"132465315");t.completed(1,true);
        t.sourceScopedFactory(track,source,wrongDesc,null);
        t.sourceScopedChild(track,source,null,wrapper,wrapper,false,childDesc);
        t.sourceScopedFirstOpenDescriptor(track,source,wrongDesc,factory,null,false);
        String out=export(t);
        verify(out.contains("SESSION_1_SOURCE_FACTORY_CHILD_DESCRIPTOR;error=DIFFERENT_REF"),
            "b69_foreign_factory_descriptor_mismatch");
        verify(out.contains("SESSION_1_SOURCE_FIRST_OPEN_DESCRIPTOR_CHILD;error=DIFFERENT_REF"),
            "b69_open_desc_different_selected_child");
        verify(out.contains("SESSION_1_SOURCE_FIRST_OPEN_DESCRIPTOR_FACTORY;error=SAME_REF"),
            "b69_open_desc_matches_only_wrong_factory");
        verify(out.contains("SESSION_1_SOURCE_FIRST_OPEN_INSTANCE;error=NOT_EXACT"),
            "b69_wrong_source_instance_no_credit");
        verify(out.contains("SESSION_1_S02_DESCRIPTOR;error=MISSING"),
            "b69_wrong_descriptor_no_stage");
        t.begin(2);t.pending(2,track,album,source);
        t.identified(2,"132465315");t.completed(2,true);
        t.sourceScopedFactory(track,source,wrongDesc,null);
        t.sourceScopedChild(track,source,null,wrapper,wrapper,false,wrongDesc);
        t.sourceScopedFirstOpenDescriptor(track,source,wrongDesc,factory,album,true);
        out=export(t);
        verify(out.contains("SESSION_1_SOURCE_FACTORY_CALLBACKS;error=ONE"),
            "b69_duplicated_source_cannot_add_old_factory");
        verify(out.contains("SESSION_2_SOURCE_FACTORY_CALLBACKS;error=NONE"),
            "b69_duplicated_source_cannot_claim_second_epoch");
        verify(out.contains("SESSION_2_SOURCE_FIRST_OPEN_DESCRIPTOR_CHILD;error=MISSING"),
            "b69_no_cross_epoch_open_proof");
        verify(out.contains("SESSION_2_S08_RENDERER;error=MISSING"),
            "b69_no_s08_grant");
    }
    private static void testB70ExactTrackSourceAlbumSelectsOnlyMatchingEpoch() {
        NativeSourceBatchTrace t=new NativeSourceBatchTrace();
        Object track=new Object(),source=new Object(),album1=new Object(),album2=new Object();
        t.begin(1);t.pending(1,track,album1,source);t.identified(1,"132465315");t.completed(1,true);
        t.begin(2);t.pending(2,track,album2,source);t.identified(2,"132465315");t.completed(2,true);
        t.observe(NativeSourceBatchTrace.Stage.S03_FACTORY,track,album2,source);
        t.sourceScopedChild(track,source,album2,album2,new Object(),false,new Object());
        t.currentCreator(track,album2,source,20);
        String out=export(t);
        verify(out.contains("SESSION_1_SOURCE_EVENT_S03_FACTORY;error=NONE"),"b70_sibling_album_no_factory_event");
        verify(out.contains("SESSION_2_SOURCE_EVENT_S03_FACTORY;error=ONE"),"b70_exact_album_factory_event");
        verify(out.contains("SESSION_1_SOURCE_CHILD_CALLBACKS;error=NONE"),"b70_sibling_album_no_child");
        verify(out.contains("SESSION_2_SOURCE_CHILD_CALLBACKS;error=ONE"),"b70_exact_album_child");
        verify(out.contains("SESSION_1_CURRENT_CREATOR;error=MISSING"),"b70_no_creator_backfill_to_sibling");
        verify(out.contains("SESSION_2_CURRENT_CREATOR;error=CURRENT_SETTER_FLOW_SAME"),"b70_creator_exact_tuple");
    }

    private static void testB70LostCompetingAlbumFailsClosed() {
        NativeSourceBatchTrace t=new NativeSourceBatchTrace();
        Object track=new Object(),source=new Object(),album1=new Object(),album2=new Object();
        t.begin(1);t.pending(1,track,album1,source);t.identified(1,"132465315");t.completed(1,true);
        t.begin(2);t.pending(2,track,album2,source);t.identified(2,"132465315");t.completed(2,true);
        clearAlbumWeakForTest(t,1);
        t.observe(NativeSourceBatchTrace.Stage.S03_FACTORY,track,album1,source);
        t.sourceScopedChild(track,source,album1,album1,new Object(),false,new Object());
        t.currentCreator(track,album1,source,20);
        String out=export(t);
        verify(out.contains("SESSION_1_SOURCE_EVENT_S03_FACTORY;error=NONE"),"b70_lost_album_competitor_blocks_event");
        verify(out.contains("SESSION_1_SOURCE_CHILD_CALLBACKS;error=NONE"),"b70_lost_album_competitor_blocks_child");
        verify(out.contains("SESSION_1_CURRENT_CREATOR;error=MISSING"),"b70_lost_album_competitor_blocks_creator");
        verify(out.contains("SESSION_2_SOURCE_JOIN_EXPIRED_ALBUM_PROBES;error=FEW"),"b70_repeated_exact_tuple_probes_report_lost_album_competitor");
        verify(out.contains("CREATOR_TUPLE_UNRESOLVED;error=FEW"),"b70_unresolved_creator_counted");
    }

    private static void testB70RepeatedExactTupleRemainsAmbiguous() {
        NativeSourceBatchTrace t=new NativeSourceBatchTrace();
        Object track=new Object(),source=new Object(),album=new Object();
        t.begin(1);t.pending(1,track,album,source);t.identified(1,"132465315");t.completed(1,true);
        t.begin(2);t.pending(2,track,album,source);t.identified(2,"132465315");t.completed(2,true);
        t.observe(NativeSourceBatchTrace.Stage.S03_FACTORY,track,album,source);
        t.currentCreator(track,album,source,20);
        t.sourceScopedChild(track,source,album,album,new Object(),false,new Object());
        String out=export(t);
        verify(out.contains("SESSION_1_SOURCE_EVENT_S03_FACTORY;error=NONE"),"b70_repeated_tuple_not_first");
        verify(out.contains("SESSION_2_SOURCE_EVENT_S03_FACTORY;error=NONE"),"b70_repeated_tuple_not_latest");
        verify(out.contains("SESSION_1_CURRENT_CREATOR;error=MISSING"),"b70_repeated_tuple_no_creator_first");
        verify(out.contains("SESSION_2_CURRENT_CREATOR;error=MISSING"),"b70_repeated_tuple_no_creator_second");
        verify(out.contains("CREATOR_TUPLE_UNRESOLVED;error=FEW"),"b70_repeated_tuple_unresolved");
    }

    private static void testB70FactoryEntryChildReturnOrder() {
        NativeSourceBatchTrace inside=new NativeSourceBatchTrace();
        Object track=new Object(),album=new Object(),source=new Object(),descriptor=new Object(),outer=new Object();
        inside.begin(1);inside.pending(1,track,album,source);inside.identified(1,"132465315");inside.completed(1,true);
        inside.sourceScopedFactoryEntry(track,source,descriptor,album);
        inside.sourceScopedChild(track,source,album,album,new Object(),false,descriptor);
        inside.sourceScopedFactory(track,source,descriptor,album,outer);
        String out=export(inside);
        verify(out.contains("SOURCE_FACTORY_ENTRY_TO_RETURN_ORDER;error=ENTRY_CHILD_RETURN"),"b70_factory_entry_child_return");
        verify(out.contains("SOURCE_FACTORY_ENTRY_CHILD_DESCRIPTOR;error=SAME_REF"),"b70_factory_entry_descriptor_identity");

        NativeSourceBatchTrace before=new NativeSourceBatchTrace();
        before.begin(1);before.pending(1,track,album,source);before.identified(1,"132465315");before.completed(1,true);
        before.sourceScopedChild(track,source,album,album,new Object(),false,descriptor);
        before.sourceScopedFactoryEntry(track,source,descriptor,album);
        before.sourceScopedFactory(track,source,descriptor,album,outer);
        verify(export(before).contains("SOURCE_FACTORY_ENTRY_TO_RETURN_ORDER;error=CHILD_ENTRY_RETURN"),"b70_child_before_factory_entry");

        NativeSourceBatchTrace after=new NativeSourceBatchTrace();
        after.begin(1);after.pending(1,track,album,source);after.identified(1,"132465315");after.completed(1,true);
        after.sourceScopedFactoryEntry(track,source,descriptor,album);
        after.sourceScopedFactory(track,source,descriptor,album,outer);
        after.sourceScopedChild(track,source,album,album,new Object(),false,descriptor);
        verify(export(after).contains("SOURCE_FACTORY_ENTRY_TO_RETURN_ORDER;error=ENTRY_RETURN_CHILD"),"b70_child_after_factory_return");

        NativeSourceBatchTrace duplicate=new NativeSourceBatchTrace();
        duplicate.begin(1);duplicate.pending(1,track,album,source);duplicate.identified(1,"132465315");duplicate.completed(1,true);
        duplicate.sourceScopedFactoryEntry(track,source,descriptor,album);
        duplicate.sourceScopedFactoryEntry(track,source,descriptor,album);
        duplicate.sourceScopedChild(track,source,album,album,new Object(),false,descriptor);
        duplicate.sourceScopedFactory(track,source,descriptor,album,outer);
        verify(export(duplicate).contains("SOURCE_FACTORY_ENTRY_TO_RETURN_ORDER;error=AMBIGUOUS"),"b70_duplicate_factory_entry_fails_closed");
    }

    private static NativeSourceBatchTrace completeCurrentTargetSourceTrace(
            Object track,Object album,Object source,Object descriptor,Object childWrapper,
            Object outerFactory,Object nestedFactory,Object dataSource) {
        NativeSourceBatchTrace trace=new NativeSourceBatchTrace();
        trace.begin(1L);
        trace.pending(1L,childWrapper,track,album,source);
        trace.identified(1L,"132465315");
        trace.completed(1L,true);
        trace.descriptorConstructed(descriptor,childWrapper,11,
            "HAS_TRACK_SCOPE","SAME_WRAPPER_SCOPE",track,album);
        trace.sourceScopedChild(track,source,album,album,childWrapper,false,descriptor);
        trace.sourceScopedFactoryEntry(track,source,descriptor,album);
        trace.sourceScopedFactory(track,source,descriptor,album,outerFactory);
        trace.sourceScopedNestedFactoryBirth(track,album,source,
            outerFactory,nestedFactory,dataSource,true);
        trace.originalOpen(track,album,source,dataSource,0L,300L,300L);
        trace.sourceScopedFirstOpenDescriptor(track,album,source,descriptor,
            outerFactory,nestedFactory,"SAME_REF",dataSource,true);
        trace.observePeriod(1L,track,album,source);
        trace.originalPositiveRead(track,album,source,dataSource);
        // Same DataSource instance and same positive length; positions move
        // after the first positive read, as they do during seek/reopen.
        trace.originalOpen(track,album,source,dataSource,100L,300L,300L);
        trace.originalOpen(track,album,source,dataSource,0L,300L,300L);
        return trace;
    }

    private static void testB81CurrentCreatorUsesExactCurrentTargetSourceBatch() {
        Object track=new Object(),album=new Object(),source=new Object(),
            descriptor=new Object(),wrapper=new Object(),outer=new Object(),
            nested=new Object(),dataSource=new Object();
        NativeSourceBatchTrace trace=completeCurrentTargetSourceTrace(
            track,album,source,descriptor,wrapper,outer,nested,dataSource);
        Object[] pair=trace.exactCurrentTargetTrackAlbumForSource(1L,source);
        verify(pair!=null && pair.length==2 && pair[0]==track && pair[1]==album,
            "b81_exact_current_target_source_resolves_track_album");
        trace.currentCreator(pair[0],pair[1],source,22);
        trace.observeRendererCurrent(pair[0],pair[1],source);
        String out=export(trace);
        verify(out.contains("SESSION_1_CURRENT_CREATOR_SOURCE_JOIN;error=EXACT_CURRENT_TARGET_SOURCE_GENERATION"),
            "b81_current_source_join_is_generation_scoped");
        verify(out.contains("SESSION_1_CURRENT_CREATOR;error=CURRENT_SETTER_SOURCE_BATCH_EXACT_CURRENT_GENERATION"),
            "b81_current_creator_names_exact_source_batch_reason");
        verify(out.contains("SESSION_1_FIRST_OPEN_REOPEN_CONTRACT;error=PASS"),
            "b81_same_instance_reopens_preserve_first_open_contract");
        verify(out.contains("SESSION_1_ORIGINAL_OPEN_COUNT;error=REPEATED"),
            "b81_repeated_open_count_is_reported_not_hidden");
        verify(out.contains("SESSION_1_S08_CURRENT_TRACK_ALBUM_SOURCE_CHAIN;error=PASS"),
            "b81_exact_source_batch_completes_s08_chain");
        verify(out.contains("SESSION_1_S08_RENDERER;error=SAME_SELECTION"),
            "b81_s08_only_promotes_after_guarded_renderer_callback");

        trace.begin(2L); // unresolved Next immediately revokes the old source epoch
        verify(trace.exactCurrentTargetTrackAlbumForSource(1L,source)==null,
            "b81_previous_generation_cannot_be_reused_after_next");
        verify(export(trace).contains("CURRENT_CREATOR_SOURCE_JOIN;error=GENERATION_NOT_CURRENT"),
            "b81_stale_generation_reason_is_exported");

        NativeSourceBatchTrace duplicate=completeCurrentTargetSourceTrace(
            track,album,source,new Object(),new Object(),new Object(),new Object(),new Object());
        duplicate.begin(2L);
        duplicate.pending(2L,new Object(),track,album,source);
        duplicate.identified(2L,"132465315");
        duplicate.completed(2L,true);
        verify(duplicate.exactCurrentTargetTrackAlbumForSource(2L,source)==null,
            "b81_same_source_across_successful_epochs_is_ambiguous");
        verify(export(duplicate).contains("CURRENT_CREATOR_SOURCE_JOIN;error=SOURCE_EPOCH_AMBIGUOUS"),
            "b81_ambiguous_source_epoch_reason_is_exported");

        NativeSourceBatchTrace incomplete=new NativeSourceBatchTrace();
        incomplete.begin(1L);incomplete.pending(1L,wrapper,track,album,source);
        incomplete.identified(1L,"132465315");incomplete.completed(1L,true);
        verify(incomplete.exactCurrentTargetTrackAlbumForSource(1L,source)==null,
            "b81_source_only_join_requires_s02_s07_lineage");
        verify(export(incomplete).contains("CURRENT_CREATOR_SOURCE_JOIN;error=S02_NOT_PASS"),
            "b81_incomplete_lineage_reason_is_exported");

        NativeSourceBatchTrace nonTarget=new NativeSourceBatchTrace();
        nonTarget.begin(1L);nonTarget.pending(1L,wrapper,track,album,source);
        nonTarget.identified(1L,"144530503");nonTarget.completed(1L,true);
        verify(nonTarget.exactCurrentTargetTrackAlbumForSource(1L,source)==null,
            "b81_non_target_track_cannot_use_target_source_join");
        verify(export(nonTarget).contains("CURRENT_CREATOR_SOURCE_JOIN;error=SETTER_EPOCH_NOT_TARGET"),
            "b81_non_target_reason_is_exported");

        NativeSourceBatchTrace changedInstance=completeCurrentTargetSourceTrace(
            track,album,source,new Object(),new Object(),new Object(),new Object(),new Object());
        changedInstance.originalOpen(track,album,source,new Object(),100L,300L,300L);
        verify(changedInstance.exactCurrentTargetTrackAlbumForSource(1L,source)==null,
            "b81_reopen_with_new_datasource_instance_is_rejected");
        verify(export(changedInstance).contains("CURRENT_CREATOR_SOURCE_JOIN;error=REOPEN_INSTANCE_MIXED"),
            "b81_changed_instance_reason_is_exported");

        Object stableDataSource=new Object();
        NativeSourceBatchTrace changedLength=completeCurrentTargetSourceTrace(
            track,album,source,new Object(),new Object(),new Object(),new Object(),stableDataSource);
        changedLength.originalOpen(track,album,source,stableDataSource,100L,300L,200L);
        verify(changedLength.exactCurrentTargetTrackAlbumForSource(1L,source)==null,
            "b81_reopen_with_changed_length_is_rejected");
        verify(export(changedLength).contains("CURRENT_CREATOR_SOURCE_JOIN;error=REOPEN_LENGTH_MIXED"),
            "b81_changed_length_reason_is_exported");
    }

    private static void testB70CompleteConstructorDescriptorOpenReadRendererChain() {
        NativeSourceBatchTrace t=new NativeSourceBatchTrace();
        Object track=new Object(),album=new Object(),source=new Object(),descriptor=new Object(),
            ctorWrapper=new Object(),childWrapper=new Object(),outerFactory=new Object(),
            nestedFactory=new Object(),dataSource=new Object();
        t.begin(1);t.pending(1,track,album,source);t.identified(1,"132465315");t.completed(1,true);
        t.descriptorConstructed(descriptor,ctorWrapper,11,"HAS_TRACK_SCOPE","SAME_WRAPPER_SCOPE",track,album);
        t.sourceScopedChild(track,source,album,album,childWrapper,false,descriptor);
        t.sourceScopedFactoryEntry(track,source,descriptor,album);
        t.sourceScopedFactory(track,source,descriptor,album,outerFactory);
        t.sourceScopedNestedFactoryBirth(track,album,source,outerFactory,nestedFactory,dataSource,true);
        t.originalOpen(track,album,source,dataSource,0L,-1L,100L);
        t.sourceScopedFirstOpenDescriptor(track,album,source,descriptor,outerFactory,nestedFactory,"SAME_REF",dataSource,true);
        t.observePeriod(1,track,album,source);
        t.currentCreator(track,album,source,20);
        t.originalPositiveRead(track,album,source,dataSource);
        t.observeRendererCurrent(track,album,source);
        String out=export(t);
        verify(out.contains("SESSION_1_SOURCE_FACTORY_ENTRY_TO_RETURN_ORDER;error=CHILD_ENTRY_RETURN"),"b70_signed_nested_factory_order");
        verify(out.contains("SESSION_1_S02_CONSTRUCTOR_TRACK_ALBUM_LINEAGE;error=PASS"),"b70_s02_constructor_and_tuple_proof");
        verify(out.contains("SESSION_1_SOURCE_NESTED_FACTORY_BIRTH;error=EXACT_BIRTH"),"b70_nested_factory_data_source_birth");
        verify(out.contains("SESSION_1_SOURCE_NESTED_FACTORY_OPEN;error=SAME_REF"),"b70_nested_factory_same_at_open");
        verify(out.contains("SESSION_1_SOURCE_FIRST_OPEN_FACTORY_RELATION;error=SAME_REF"),"b70_outer_factory_same_at_open");
        verify(out.contains("SESSION_1_S08_CURRENT_TRACK_ALBUM_SOURCE_CHAIN;error=PASS"),"b70_s08_full_live_renderer_chain");
        verify(out.contains("SESSION_1_S02_DESCRIPTOR;error=SAME_SELECTION"),"b70_s02_promoted_only_after_constructor_chain");
        verify(out.contains("SESSION_1_S08_RENDERER;error=SAME_SELECTION"),"b70_s08_promoted_only_after_current_guarded_renderer_chain");
    }

    private static void testB70WrongConstructorAlbumAndDescriptorFailClosed() {
        NativeSourceBatchTrace wrongAlbum=new NativeSourceBatchTrace();
        Object track=new Object(),album=new Object(),otherAlbum=new Object(),source=new Object(),
            descriptor=new Object(),ctor=new Object(),child=new Object(),outer=new Object(),
            nested=new Object(),ds=new Object();
        wrongAlbum.begin(1);wrongAlbum.pending(1,track,album,source);
        wrongAlbum.identified(1,"132465315");wrongAlbum.completed(1,true);
        wrongAlbum.descriptorConstructed(descriptor,ctor,11,"HAS_TRACK_SCOPE","SAME_WRAPPER_SCOPE",track,otherAlbum);
        wrongAlbum.sourceScopedFactoryEntry(track,source,descriptor,album);
        wrongAlbum.sourceScopedChild(track,source,album,album,child,false,descriptor);
        wrongAlbum.sourceScopedFactory(track,source,descriptor,album,outer);
        wrongAlbum.sourceScopedNestedFactoryBirth(track,album,source,outer,nested,ds,true);
        wrongAlbum.originalOpen(track,album,source,ds,0L,-1L,100L);
        wrongAlbum.sourceScopedFirstOpenDescriptor(track,album,source,descriptor,outer,nested,"SAME_REF",ds,true);
        String out=export(wrongAlbum);
        verify(out.contains("SESSION_1_S02_CONSTRUCTOR_TRACK_ALBUM_LINEAGE;error=CONSTRUCTOR_ALBUM_DIFFERENT_REF"),"b70_wrong_constructor_album_rejected");
        verify(out.contains("SESSION_1_S02_DESCRIPTOR;error=MISSING"),"b70_wrong_constructor_album_no_s02");

        NativeSourceBatchTrace wrongDescriptor=new NativeSourceBatchTrace();
        Object d2=new Object(),wrong=new Object(),ctor2=new Object(),child2=new Object(),outer2=new Object();
        wrongDescriptor.begin(1);wrongDescriptor.pending(1,track,album,source);
        wrongDescriptor.identified(1,"132465315");wrongDescriptor.completed(1,true);
        wrongDescriptor.descriptorConstructed(d2,ctor2,11,"HAS_TRACK_SCOPE","SAME_WRAPPER_SCOPE",track,album);
        wrongDescriptor.sourceScopedFactoryEntry(track,source,wrong,album);
        wrongDescriptor.sourceScopedChild(track,source,album,album,child2,false,d2);
        wrongDescriptor.sourceScopedFactory(track,source,wrong,album,outer2);
        wrongDescriptor.originalOpen(track,album,source,ds,0L,-1L,100L);
        wrongDescriptor.sourceScopedFirstOpenDescriptor(track,album,source,wrong,outer2,null,"NOT_EXACT",ds,true);
        out=export(wrongDescriptor);
        verify(out.contains("SESSION_1_S02_CONSTRUCTOR_TRACK_ALBUM_LINEAGE;error=DESCRIPTOR_DIFFERENT_REF"),"b70_wrong_descriptor_rejected");
        verify(out.contains("SESSION_1_S02_DESCRIPTOR;error=MISSING"),"b70_wrong_descriptor_no_s02");
    }

    private static void testB70S08RejectsWrongFactoryChronology() {
        NativeSourceBatchTrace signedNested=new NativeSourceBatchTrace();
        Object t1=new Object(),a1=new Object(),s1=new Object(),d1=new Object(),
            c1=new Object(),w1=new Object(),o1=new Object(),n1=new Object(),ds1=new Object();
        signedNested.begin(1);signedNested.pending(1,t1,a1,s1);
        signedNested.identified(1,"132465315");signedNested.completed(1,true);
        signedNested.descriptorConstructed(d1,c1,11,"HAS_TRACK_SCOPE","SAME_WRAPPER_SCOPE",t1,a1);
        // Exact signed lLb.if enters first and directly invokes c.for inside chain.proceed().
        signedNested.sourceScopedChild(t1,s1,a1,a1,w1,false,d1);
        signedNested.sourceScopedFactoryEntry(t1,s1,d1,a1);
        signedNested.sourceScopedFactory(t1,s1,d1,a1,o1);
        signedNested.sourceScopedNestedFactoryBirth(t1,a1,s1,o1,n1,ds1,true);
        signedNested.originalOpen(t1,a1,s1,ds1,0L,-1L,100L);
        signedNested.sourceScopedFirstOpenDescriptor(t1,a1,s1,d1,o1,n1,"SAME_REF",ds1,true);
        signedNested.observePeriod(1,t1,a1,s1);
        signedNested.currentCreator(t1,a1,s1,20);
        signedNested.originalPositiveRead(t1,a1,s1,ds1);
        signedNested.observeRendererCurrent(t1,a1,s1);
        String out=export(signedNested);
        verify(out.contains("SESSION_1_SOURCE_FACTORY_ENTRY_TO_RETURN_ORDER;error=CHILD_ENTRY_RETURN"),
            "b70_signed_child_factory_nested_order");
        verify(out.contains("SESSION_1_S08_CURRENT_TRACK_ALBUM_SOURCE_CHAIN;error=PASS"),
            "b70_signed_nested_order_all_other_s08_gates_pass");
        verify(out.contains("SESSION_1_S08_RENDERER;error=SAME_SELECTION"),
            "b70_signed_nested_order_renderer_requires_full_live_chain");

        NativeSourceBatchTrace factoryThenChild=new NativeSourceBatchTrace();
        Object t2=new Object(),a2=new Object(),s2=new Object(),d2=new Object(),
            c2=new Object(),w2=new Object(),o2=new Object(),n2=new Object(),ds2=new Object();
        factoryThenChild.begin(1);factoryThenChild.pending(1,t2,a2,s2);
        factoryThenChild.identified(1,"132465315");factoryThenChild.completed(1,true);
        factoryThenChild.descriptorConstructed(d2,c2,11,"HAS_TRACK_SCOPE","SAME_WRAPPER_SCOPE",t2,a2);
        factoryThenChild.sourceScopedFactoryEntry(t2,s2,d2,a2);
        factoryThenChild.sourceScopedChild(t2,s2,a2,a2,w2,false,d2);
        factoryThenChild.sourceScopedFactory(t2,s2,d2,a2,o2);
        factoryThenChild.sourceScopedNestedFactoryBirth(t2,a2,s2,o2,n2,ds2,true);
        factoryThenChild.originalOpen(t2,s2,ds2,0L,-1L,100L);
        factoryThenChild.sourceScopedFirstOpenDescriptor(t2,a2,s2,d2,o2,n2,"SAME_REF",ds2,true);
        factoryThenChild.observePeriod(1,t2,a2,s2);
        factoryThenChild.currentCreator(t2,a2,s2,20);
        factoryThenChild.originalPositiveRead(t2,a2,s2,ds2);
        factoryThenChild.observeRendererCurrent(t2,a2,s2);
        out=export(factoryThenChild);
        verify(out.contains("SESSION_1_S08_CURRENT_TRACK_ALBUM_SOURCE_CHAIN;error=FACTORY_ORDER_ENTRY_CHILD_RETURN"),
            "b70_factory_entry_child_return_rejected");
        verify(out.contains("SESSION_1_S08_RENDERER;error=MISSING"),
            "b70_no_renderer_promotion_for_impossible_nested_order");

        NativeSourceBatchTrace childAfter=new NativeSourceBatchTrace();
        Object t3=new Object(),a3=new Object(),s3=new Object(),d3=new Object(),
            c3=new Object(),w3=new Object(),o3=new Object(),n3=new Object(),ds3=new Object();
        childAfter.begin(1);childAfter.pending(1,t3,a3,s3);
        childAfter.identified(1,"132465315");childAfter.completed(1,true);
        childAfter.descriptorConstructed(d3,c3,11,"HAS_TRACK_SCOPE","SAME_WRAPPER_SCOPE",t3,a3);
        childAfter.sourceScopedFactoryEntry(t3,s3,d3,a3);
        childAfter.sourceScopedFactory(t3,s3,d3,a3,o3);
        childAfter.sourceScopedChild(t3,s3,a3,a3,w3,false,d3);
        childAfter.sourceScopedNestedFactoryBirth(t3,a3,s3,o3,n3,ds3,true);
        childAfter.originalOpen(t3,s3,ds3,0L,-1L,100L);
        childAfter.sourceScopedFirstOpenDescriptor(t3,a3,s3,d3,o3,n3,"SAME_REF",ds3,true);
        childAfter.observePeriod(1,t3,a3,s3);
        childAfter.currentCreator(t3,a3,s3,20);
        childAfter.originalPositiveRead(t3,a3,s3,ds3);
        childAfter.observeRendererCurrent(t3,a3,s3);
        out=export(childAfter);
        verify(out.contains("SESSION_1_S08_CURRENT_TRACK_ALBUM_SOURCE_CHAIN;error=FACTORY_ORDER_ENTRY_RETURN_CHILD"),
            "b70_child_after_factory_return_rejected");
        verify(out.contains("SESSION_1_S08_RENDERER;error=MISSING"),
            "b70_no_renderer_promotion_child_after_factory_return");
    }

    private static void testB70S08NeedsNestedFactoryAndPositiveRead() {
        NativeSourceBatchTrace t=new NativeSourceBatchTrace();
        Object track=new Object(),album=new Object(),source=new Object(),descriptor=new Object(),
            ctor=new Object(),child=new Object(),outer=new Object(),nested=new Object(),ds=new Object();
        t.begin(1);t.pending(1,track,album,source);t.identified(1,"132465315");t.completed(1,true);
        t.descriptorConstructed(descriptor,ctor,11,"HAS_TRACK_SCOPE","SAME_WRAPPER_SCOPE",track,album);
        t.sourceScopedChild(track,source,album,album,child,false,descriptor);
        t.sourceScopedFactoryEntry(track,source,descriptor,album);
        t.sourceScopedFactory(track,source,descriptor,album,outer);
        t.sourceScopedNestedFactoryBirth(track,album,source,outer,nested,ds,true);
        t.originalOpen(track,album,source,ds,0L,-1L,100L);
        t.sourceScopedFirstOpenDescriptor(track,album,source,descriptor,outer,nested,"SAME_REF",ds,true);
        t.observePeriod(1,track,album,source);
        t.currentCreator(track,album,source,20);
        t.observeRendererCurrent(track,album,source);
        String out=export(t);
        verify(out.contains("SESSION_1_S02_DESCRIPTOR;error=SAME_SELECTION"),"b70_s02_can_be_proven_without_nested_open_read");
        verify(out.contains("SESSION_1_S08_CURRENT_TRACK_ALBUM_SOURCE_CHAIN;error=FIRST_OPEN_POSITIVE_READ_MISSING"),"b70_s08_requires_positive_read");
        verify(out.contains("SESSION_1_S08_RENDERER;error=MISSING"),"b70_no_s08_without_positive_read");
    }

    private static void testB71ExactChildBirthBridgesMissingConstructorTrackAlbum() {
        NativeSourceBatchTrace t=new NativeSourceBatchTrace();
        Object track=new Object(),album=new Object(),source=new Object(),descriptor=new Object(),
            ctorWrapper=new Object(),childWrapper=new Object(),outer=new Object(),
            nested=new Object(),ds=new Object();
        t.begin(1);t.pending(1,track,album,source);t.identified(1,"132465315");t.completed(1,true);
        t.descriptorConstructed(descriptor,ctorWrapper,11,
            "NO_TRACK_SCOPE","OTHER_CREATOR_SCOPE",null,null);
        t.sourceScopedChild(track,source,album,childWrapper,childWrapper,false,descriptor,true);
        t.sourceScopedFactoryEntry(track,source,descriptor,album);
        t.sourceScopedFactory(track,source,descriptor,album,outer);
        t.sourceScopedNestedFactoryBirth(track,album,source,outer,nested,ds,true);
        t.originalOpen(track,album,source,ds,0L,-1L,100L);
        t.sourceScopedFirstOpenDescriptor(track,album,source,descriptor,
            outer,nested,"SAME_REF",ds,true);
        t.observePeriod(1,track,album,source);
        t.currentCreator(track,album,source,21);
        t.originalPositiveRead(track,album,source,ds);
        t.observeRendererCurrent(track,album,source);
        String out=export(t);
        verify(out.contains("SESSION_1_S02_CONSTRUCTOR_TRACK_ALBUM_LINEAGE;error=PASS"),
            "b71_exact_child_birth_bridges_unscoped_constructor");
        verify(out.contains("SESSION_1_SOURCE_CHILD_TRACK_ALBUM_BIRTH;error=EXACT_FLOW_CREATOR_BIRTH"),
            "b71_exact_child_birth_is_explicit");
        verify(out.contains("SESSION_1_S02_TRACK_ALBUM_PROOF;error=EXACT_CHILD_FLOW_BIRTH"),
            "b71_s02_names_the_alternate_exact_proof");
        verify(out.contains("SESSION_1_S02_DESCRIPTOR;error=SAME_SELECTION"),
            "b71_s02_promotes_only_after_exact_descriptor_chain");
        verify(out.contains("SESSION_1_S08_CURRENT_TRACK_ALBUM_SOURCE_CHAIN;error=PASS"),
            "b71_s08_requires_the_complete_live_chain");
        verify(out.contains("SESSION_1_S08_RENDERER;error=SAME_SELECTION"),
            "b71_s08_promotes_only_after_guarded_renderer_read");
        verify(out.contains("SESSION_1_CURRENT_CREATOR;error=CURRENT_SETTER_FLOW_TRACK_REUSED_ALBUM"),
            "b71_reused_track_album_reason_is_explicit");

        NativeSourceBatchTrace missing=new NativeSourceBatchTrace();
        missing.begin(1);missing.pending(1,track,album,source);
        missing.identified(1,"132465315");missing.completed(1,true);
        missing.descriptorConstructed(descriptor,ctorWrapper,11,
            "NO_TRACK_SCOPE","OTHER_CREATOR_SCOPE",null,null);
        missing.sourceScopedFactoryEntry(track,source,descriptor,album);
        missing.sourceScopedChild(track,source,album,childWrapper,childWrapper,false,descriptor,false);
        missing.sourceScopedFactory(track,source,descriptor,album,outer);
        missing.sourceScopedNestedFactoryBirth(track,album,source,outer,nested,ds,true);
        missing.originalOpen(track,album,source,ds,0L,-1L,100L);
        missing.sourceScopedFirstOpenDescriptor(track,album,source,descriptor,
            outer,nested,"SAME_REF",ds,true);
        missing.observePeriod(1,track,album,source);
        missing.currentCreator(track,album,source,21);
        missing.originalPositiveRead(track,album,source,ds);
        missing.observeRendererCurrent(track,album,source);
        out=export(missing);
        verify(out.contains("SESSION_1_S02_CONSTRUCTOR_TRACK_ALBUM_LINEAGE;error=CONSTRUCTOR_TRACK_ALBUM_UNAVAILABLE"),
            "b71_missing_child_birth_fails_closed");
        verify(out.contains("SESSION_1_S02_DESCRIPTOR;error=MISSING"),
            "b71_missing_child_birth_no_s02");
        verify(out.contains("SESSION_1_S08_RENDERER;error=MISSING"),
            "b71_missing_child_birth_no_s08");
    }

    private static void testB71SourceTupleHelperRejectsAmbiguousAndWrongEpochs() {
        NativeSourceBatchTrace t=new NativeSourceBatchTrace();
        Object track=new Object(),album=new Object(),otherAlbum=new Object(),
            source=new Object(),otherSource=new Object();
        t.begin(1);t.pending(1,track,album,source);t.identified(1,"132465315");t.completed(1,true);
        verify(t.hasUniqueSuccessfulTuple(track,album,source),"b71_exact_successful_tuple");
        verify(!t.hasUniqueSuccessfulTuple(track,otherAlbum,source),"b71_wrong_album_rejected");
        verify(!t.hasUniqueSuccessfulTuple(track,album,otherSource),"b71_wrong_source_rejected");
        t.begin(2);t.pending(2,track,album,source);t.identified(2,"132465315");t.completed(2,true);
        verify(!t.hasUniqueSuccessfulTuple(track,album,source),"b71_duplicate_exact_tuple_rejected");
    }


    private static void clearWeakFieldForTest(NativeSourceBatchTrace trace,
            int frameIndex,String fieldName) {
        try {
            java.lang.reflect.Field frames=NativeSourceBatchTrace.class.getDeclaredField("frames");
            frames.setAccessible(true);
            java.util.ArrayList<?> values=(java.util.ArrayList<?>)frames.get(trace);
            Object frame=values.get(frameIndex);
            java.lang.reflect.Field field=frame.getClass().getDeclaredField(fieldName);
            field.setAccessible(true);
            Object value=field.get(frame);
            if(!(value instanceof java.lang.ref.WeakReference))
                throw new AssertionError("EXPECTED_WEAK_REFERENCE_"+fieldName);
            ((java.lang.ref.WeakReference<?>)value).clear();
        } catch(ReflectiveOperationException failure) {
            throw new AssertionError("WEAK_REFERENCE_FIXTURE_"+fieldName,failure);
        }
    }

    private static void testB73ExactSetterAlbumBridgeRequiresSelectedChildAndSetterTuple() {
        Object track=new Object(),album=new Object(),source=new Object(),
            wrapper=new Object(),descriptor=new Object();
        NativeSourceBatchTrace exact=new NativeSourceBatchTrace();
        exact.begin(1);exact.pending(1,wrapper,track,album,source);
        exact.identified(1,"132465315");exact.completed(1,true);
        exact.sourceScopedChild(track,source,null,wrapper,wrapper,false,descriptor);
        verify("EXACT_SUCCESSFUL_SETTER_ALBUM".equals(
            exact.sourceSetterAlbumBridge(track,source,wrapper,descriptor,null,wrapper,wrapper,album)),
            "b73_exact_successful_setter_album_same_wrapper_source_descriptor");
        String out=export(exact);
        verify(out.contains("SESSION_1_SOURCE_CHILD_SETTER_ALBUM_BRIDGE;error=EXACT_SUCCESSFUL_SETTER_ALBUM"),
            "b73_exact_setter_album_is_exported_separately");
        verify(out.contains("SESSION_1_S02_DESCRIPTOR;error=MISSING"),
            "b73_readonly_album_bridge_does_not_promote_s02");
        verify(out.contains("SESSION_1_S08_RENDERER;error=MISSING"),
            "b73_readonly_album_bridge_does_not_promote_s08");

        NativeSourceBatchTrace reusedTrack=new NativeSourceBatchTrace();
        Object oldSource=new Object(),oldAlbum=new Object(),oldWrapper=new Object();
        reusedTrack.begin(1);reusedTrack.pending(1,oldWrapper,track,oldAlbum,oldSource);
        reusedTrack.completed(1,true);
        reusedTrack.begin(2);reusedTrack.pending(2,wrapper,track,album,source);
        reusedTrack.identified(2,"132465315");reusedTrack.completed(2,true);
        reusedTrack.sourceScopedChild(track,source,null,wrapper,wrapper,false,descriptor);
        verify("EXACT_SUCCESSFUL_SETTER_ALBUM".equals(
            reusedTrack.sourceSetterAlbumBridge(track,source,wrapper,descriptor,null,wrapper,wrapper,album)),
            "b73_different_source_and_album_on_reused_track_do_not_steal_exact_epoch");

        NativeSourceBatchTrace expiredPrior=new NativeSourceBatchTrace();
        expiredPrior.begin(1);expiredPrior.pending(1,oldWrapper,track,oldAlbum,oldSource);
        expiredPrior.completed(1,true);
        clearWeakFieldForTest(expiredPrior,0,"source");
        expiredPrior.begin(2);expiredPrior.pending(2,wrapper,track,album,source);
        expiredPrior.identified(2,"132465315");expiredPrior.completed(2,true);
        expiredPrior.sourceScopedChild(track,source,null,wrapper,wrapper,false,descriptor);
        verify("EXACT_SUCCESSFUL_SETTER_ALBUM".equals(
            expiredPrior.sourceSetterAlbumBridge(track,source,wrapper,descriptor,null,wrapper,wrapper,album)),
            "b73_expired_different_source_prior_does_not_mask_live_exact_source");

        NativeSourceBatchTrace duplicate=new NativeSourceBatchTrace();
        duplicate.begin(1);duplicate.pending(1,wrapper,track,album,source);
        duplicate.identified(1,"132465315");
        duplicate.completed(1,true);
        duplicate.begin(2);duplicate.pending(2,wrapper,track,new Object(),source);
        duplicate.completed(2,true);
        verify("AMBIGUOUS_TRACK_SOURCE_EPOCH".equals(
            duplicate.sourceSetterAlbumBridge(track,source,wrapper,descriptor,null,wrapper,wrapper,album)),
            "b73_duplicate_track_source_epochs_rejected");

        NativeSourceBatchTrace token=new NativeSourceBatchTrace();
        token.begin(1);token.pending(1,wrapper,track,wrapper,source);
        token.identified(1,"132465315");
        token.completed(1,true);
        token.sourceScopedChild(track,source,null,wrapper,wrapper,false,descriptor);
        verify("SETTER_ALBUM_WRAPPER_TOKEN_ONLY".equals(
            token.sourceSetterAlbumBridge(track,source,wrapper,descriptor,null,wrapper,wrapper,album)),
            "b73_wrapper_token_never_masquerades_as_album");

        NativeSourceBatchTrace lostAlbum=new NativeSourceBatchTrace();
        lostAlbum.begin(1);lostAlbum.pending(1,wrapper,track,album,source);
        lostAlbum.identified(1,"132465315");
        lostAlbum.completed(1,true);
        clearWeakFieldForTest(lostAlbum,0,"album");
        lostAlbum.sourceScopedChild(track,source,null,wrapper,wrapper,false,descriptor);
        verify("SETTER_ALBUM_WEAK_LOST".equals(
            lostAlbum.sourceSetterAlbumBridge(track,source,wrapper,descriptor,null,wrapper,wrapper,album)),
            "b73_lost_album_reference_rejected");

        NativeSourceBatchTrace lostWrapper=new NativeSourceBatchTrace();
        lostWrapper.begin(1);lostWrapper.pending(1,wrapper,track,album,source);
        lostWrapper.identified(1,"132465315");
        lostWrapper.completed(1,true);
        clearWeakFieldForTest(lostWrapper,0,"setterWrapper");
        lostWrapper.sourceScopedChild(track,source,null,wrapper,wrapper,false,descriptor);
        verify("SETTER_WRAPPER_WEAK_LOST".equals(
            lostWrapper.sourceSetterAlbumBridge(track,source,wrapper,descriptor,null,wrapper,wrapper,album)),
            "b73_lost_setter_wrapper_reference_rejected");

        NativeSourceBatchTrace wrongWrapper=new NativeSourceBatchTrace();
        Object childWrapper=new Object();
        wrongWrapper.begin(1);wrongWrapper.pending(1,wrapper,track,album,source);
        wrongWrapper.identified(1,"132465315");
        wrongWrapper.completed(1,true);
        wrongWrapper.sourceScopedChild(track,source,null,childWrapper,childWrapper,false,descriptor);
        verify("SETTER_WRAPPER_DIFFERENT".equals(
            wrongWrapper.sourceSetterAlbumBridge(track,source,childWrapper,descriptor,null,childWrapper,wrapper,album)),
            "b73_different_child_wrapper_rejected");

        verify("NO_EXACT_SUCCESSFUL_SOURCE_EPOCH".equals(
            exact.sourceSetterAlbumBridge(new Object(),source,wrapper,descriptor,null,wrapper,wrapper,album)),
            "b73_wrong_track_rejected");
        verify("NO_EXACT_SUCCESSFUL_SOURCE_EPOCH".equals(
            exact.sourceSetterAlbumBridge(track,new Object(),wrapper,descriptor,null,wrapper,wrapper,album)),
            "b73_wrong_source_rejected");

        NativeSourceBatchTrace wrongDescriptor=new NativeSourceBatchTrace();
        wrongDescriptor.begin(1);wrongDescriptor.pending(1,wrapper,track,album,source);
        wrongDescriptor.identified(1,"132465315");
        wrongDescriptor.completed(1,true);
        wrongDescriptor.sourceScopedChild(track,source,null,wrapper,wrapper,false,descriptor);
        verify("CHILD_DESCRIPTOR_DIFFERENT".equals(
            wrongDescriptor.sourceSetterAlbumBridge(track,source,wrapper,new Object(),null,wrapper,wrapper,album)),
            "b73_conflicting_child_descriptor_rejected");

        NativeSourceBatchTrace conflictDescriptor=new NativeSourceBatchTrace();
        conflictDescriptor.begin(1);conflictDescriptor.pending(1,wrapper,track,album,source);
        conflictDescriptor.identified(1,"132465315");
        conflictDescriptor.completed(1,true);
        conflictDescriptor.descriptorConstructed(descriptor,wrapper);
        conflictDescriptor.descriptorConstructed(descriptor,new Object());
        conflictDescriptor.sourceScopedChild(track,source,null,wrapper,wrapper,false,descriptor);
        verify("DESCRIPTOR_CONFLICT".equals(
            conflictDescriptor.sourceSetterAlbumBridge(track,source,wrapper,descriptor,null,wrapper,wrapper,album)),
            "b73_descriptor_constructor_conflict_rejected");

        NativeSourceBatchTrace wrongLinkAlbum=new NativeSourceBatchTrace();
        wrongLinkAlbum.begin(1);wrongLinkAlbum.pending(1,wrapper,track,album,source);
        wrongLinkAlbum.identified(1,"132465315");
        wrongLinkAlbum.completed(1,true);
        wrongLinkAlbum.sourceScopedChild(track,source,null,wrapper,wrapper,false,descriptor);
        verify("CHILD_LINK_ALBUM_DIFFERENT".equals(
            wrongLinkAlbum.sourceSetterAlbumBridge(track,source,wrapper,descriptor,new Object(),wrapper,wrapper,album)),
            "b73_conflicting_explicit_child_link_album_rejected");

        NativeSourceBatchTrace wrongInputAlbum=new NativeSourceBatchTrace();
        wrongInputAlbum.begin(1);wrongInputAlbum.pending(1,wrapper,track,album,source);
        wrongInputAlbum.identified(1,"132465315");
        wrongInputAlbum.completed(1,true);
        Object wrongChildAlbum=new Object();
        wrongInputAlbum.sourceScopedChild(track,source,null,wrongChildAlbum,wrapper,false,descriptor);
        verify("CHILD_INPUT_ALBUM_DIFFERENT".equals(
            wrongInputAlbum.sourceSetterAlbumBridge(track,source,wrapper,descriptor,null,wrongChildAlbum,wrapper,album)),
            "b73_conflicting_child_album_argument_rejected");

        NativeSourceBatchTrace duplicateChild=new NativeSourceBatchTrace();
        duplicateChild.begin(1);duplicateChild.pending(1,wrapper,track,album,source);
        duplicateChild.identified(1,"132465315");
        duplicateChild.completed(1,true);
        duplicateChild.sourceScopedChild(track,source,null,wrapper,wrapper,false,descriptor);
        duplicateChild.sourceScopedChild(track,source,null,wrapper,wrapper,false,descriptor);
        verify("CHILD_CALLBACKS_NOT_UNIQUE".equals(
            duplicateChild.sourceSetterAlbumBridge(track,source,wrapper,descriptor,null,wrapper,wrapper,album)),
            "b73_duplicate_child_callback_rejected");

        NativeSourceBatchTrace lostChildDescriptor=new NativeSourceBatchTrace();
        lostChildDescriptor.begin(1);lostChildDescriptor.pending(1,wrapper,track,album,source);
        lostChildDescriptor.identified(1,"132465315");
        lostChildDescriptor.completed(1,true);
        lostChildDescriptor.sourceScopedChild(track,source,null,wrapper,wrapper,false,descriptor);
        clearWeakFieldForTest(lostChildDescriptor,0,"sourceChildDescriptor");
        verify("CHILD_DESCRIPTOR_WEAK_LOST".equals(
            lostChildDescriptor.sourceSetterAlbumBridge(track,source,wrapper,descriptor,null,wrapper,wrapper,album)),
            "b73_lost_child_descriptor_rejected");

        NativeSourceBatchTrace failedSetter=new NativeSourceBatchTrace();
        failedSetter.begin(1);failedSetter.pending(1,wrapper,track,album,source);
        failedSetter.completed(1,false);
        verify("NO_EXACT_SUCCESSFUL_SOURCE_EPOCH".equals(
            failedSetter.sourceSetterAlbumBridge(track,source,wrapper,descriptor,null,wrapper,wrapper,album)),
            "b73_failed_setter_never_supplies_album");

        NativeSourceBatchTrace wrongExpectedWrapper=new NativeSourceBatchTrace();
        wrongExpectedWrapper.begin(1);wrongExpectedWrapper.pending(1,wrapper,track,album,source);
        wrongExpectedWrapper.identified(1,"132465315");wrongExpectedWrapper.completed(1,true);
        wrongExpectedWrapper.sourceScopedChild(track,source,null,wrapper,wrapper,false,descriptor);
        verify("SETTER_WRAPPER_EPOCH_DIFFERENT".equals(
            wrongExpectedWrapper.sourceSetterAlbumBridge(track,source,wrapper,descriptor,null,wrapper,
                new Object(),album)),
            "b73_native_setter_wrapper_must_match_source_trace");

        NativeSourceBatchTrace wrongExpectedAlbum=new NativeSourceBatchTrace();
        wrongExpectedAlbum.begin(1);wrongExpectedAlbum.pending(1,wrapper,track,album,source);
        wrongExpectedAlbum.identified(1,"132465315");wrongExpectedAlbum.completed(1,true);
        wrongExpectedAlbum.sourceScopedChild(track,source,null,wrapper,wrapper,false,descriptor);
        verify("SETTER_ALBUM_DIFFERENT".equals(
            wrongExpectedAlbum.sourceSetterAlbumBridge(track,source,wrapper,descriptor,null,wrapper,
                wrapper,new Object())),
            "b73_native_setter_album_must_match_source_trace");

        NativeSourceBatchTrace missingExpectedAlbum=new NativeSourceBatchTrace();
        missingExpectedAlbum.begin(1);missingExpectedAlbum.pending(1,wrapper,track,album,source);
        missingExpectedAlbum.identified(1,"132465315");missingExpectedAlbum.completed(1,true);
        missingExpectedAlbum.sourceScopedChild(track,source,null,wrapper,wrapper,false,descriptor);
        verify("EXPECTED_SETTER_ALBUM_UNAVAILABLE".equals(
            missingExpectedAlbum.sourceSetterAlbumBridge(track,source,wrapper,descriptor,null,wrapper,
                wrapper,null)),
            "b73_missing_expected_setter_album_rejected");

        NativeSourceBatchTrace unidentified=new NativeSourceBatchTrace();
        unidentified.begin(1);unidentified.pending(1,wrapper,track,album,source);
        unidentified.completed(1,true);
        unidentified.sourceScopedChild(track,source,null,wrapper,wrapper,false,descriptor);
        verify("SETTER_NOT_TARGET_TRACK".equals(
            unidentified.sourceSetterAlbumBridge(track,source,wrapper,descriptor,null,wrapper,
                wrapper,album)),
            "b73_non_target_setter_never_supplies_album");

        NativeSourceBatchTrace missingChildToken=new NativeSourceBatchTrace();
        missingChildToken.begin(1);missingChildToken.pending(1,wrapper,track,album,source);
        missingChildToken.identified(1,"132465315");missingChildToken.completed(1,true);
        missingChildToken.sourceScopedChild(track,source,null,null,wrapper,false,descriptor);
        verify("CHILD_INPUT_ALBUM_UNAVAILABLE".equals(
            missingChildToken.sourceSetterAlbumBridge(track,source,wrapper,descriptor,null,null,
                wrapper,album)),
            "b73_missing_child_album_token_rejected");
    }

    private static void testB73ObserverCarriesExactSetterWrapper() {
        Object track=new Object(),album=new Object(),source=new Object(),wrapper=new Object();
        NativeRendererStreamEvidence renderer=new NativeRendererStreamEvidence();
        NativeEarlySourceLifecycleBridge bridge=new NativeEarlySourceLifecycleBridge(
            ()->1000L);
        renderer.setEarlyOriginalSourceEvidence(ignored->new Object[]{track,album});
        renderer.setEarlyOriginalSourceObserver(bridge);
        bridge.startForAuthenticatedOwner();
        NativeRendererStreamEvidence.TrackPlayerScope scope=
            renderer.enterTrackPlayerSource(wrapper);
        NativeRendererStreamEvidence.EarlyOriginalSourceFrame frame=
            renderer.beginEarlyOriginalSourceSet(source);
        verify(frame!=null,"b73_original_setter_frame_created");
        bridge.originalPublisherTrackIdCandidate(frame.generation,"132465315");
        renderer.finishEarlyOriginalSourceSet(frame,true);
        renderer.exitTrackPlayerSource(scope);
        NativeSourceBatchTrace trace=bridge.sourceBatchTrace();
        Object descriptor=new Object();
        trace.sourceScopedChild(track,source,null,wrapper,wrapper,false,descriptor);
        verify("EXACT_SUCCESSFUL_SETTER_ALBUM".equals(
            trace.sourceSetterAlbumBridge(track,source,wrapper,descriptor,null,wrapper,wrapper,album)),
            "b73_production_observer_passes_exact_setter_wrapper_to_trace");
    }


    private static void testCurrentMode0SetterEpochCannotBeReusedAfterNextBegins() {
        NativeSourceBatchTrace t=new NativeSourceBatchTrace();
        Object wrapper=new Object(),track=new Object(),token=wrapper,source=new Object();
        t.begin(42L);
        t.pending(42L,wrapper,track,token,source);
        t.completed(42L,true);
        verify(t.hasExactSuccessfulTupleInSetterGeneration(
            42L,wrapper,track,token,source),
            "mode0_historical_successful_original_setter_exists");
        verify(t.hasCurrentSuccessfulTupleInSetterGeneration(
            42L,wrapper,track,token,source),
            "mode0_current_original_setter_pre_next");
        // Even an unresolved Next supersedes the older selected original
        // before any new source succeeds. Historical success is not current.
        t.begin(43L);
        verify(t.hasExactSuccessfulTupleInSetterGeneration(
            42L,wrapper,track,token,source),
            "mode0_historical_setter_preserved_for_readonly_diagnostics");
        verify(!t.hasCurrentSuccessfulTupleInSetterGeneration(
            42L,wrapper,track,token,source),
            "mode0_pending_next_revokes_prior_selected_birth");
        t.pending(43L,wrapper,track,token,source);
        verify(!t.hasCurrentSuccessfulTupleInSetterGeneration(
            43L,wrapper,track,token,source),
            "mode0_pending_new_setter_not_successful");
        t.completed(43L,true);
        verify(t.hasCurrentSuccessfulTupleInSetterGeneration(
            43L,wrapper,track,token,source),
            "mode0_new_successful_setter_has_own_epoch");
        t.rejected(43L);
        verify(!t.hasCurrentSuccessfulTupleInSetterGeneration(
            43L,wrapper,track,token,source),
            "mode0_rejected_new_setter_never_selected");
    }

    private static void testCurrentIndependentAlbumFromOriginalWrapperToken() {
        Object wrapper=new Object(),track=new Object(),realAlbum=new Object(),
            source=new Object(),wrongSource=new Object();
        NativeSourceBatchTrace token=new NativeSourceBatchTrace();
        token.begin(71L);
        token.pending(71L,wrapper,track,wrapper,source);
        verify(!token.hasCurrentOriginalSetterForIndependentAlbum(
            wrapper,track,realAlbum,source),
            "mode0_real_album_not_allowed_before_original_setter_success");
        token.completed(71L,true);
        verify(token.hasCurrentOriginalSetterForIndependentAlbum(
            wrapper,track,realAlbum,source),
            "mode0_original_token_does_not_replace_independent_real_album");
        verify(!token.hasCurrentOriginalSetterForIndependentAlbum(
            wrapper,track,wrapper,source),
            "mode0_wrapper_token_is_not_real_album");
        verify(!token.hasCurrentOriginalSetterForIndependentAlbum(
            new Object(),track,realAlbum,source),
            "mode0_wrong_original_wrapper_not_current");
        verify(!token.hasCurrentOriginalSetterForIndependentAlbum(
            wrapper,track,realAlbum,wrongSource),
            "mode0_wrong_original_source_not_current");
        token.begin(72L);
        verify(!token.hasCurrentOriginalSetterForIndependentAlbum(
            wrapper,track,realAlbum,source),
            "mode0_pending_next_revokes_prior_token_album_bridge");
        token.pending(72L,wrapper,track,wrapper,wrongSource);
        token.completed(72L,true);
        verify(token.hasCurrentOriginalSetterForIndependentAlbum(
            wrapper,track,realAlbum,wrongSource),
            "mode0_independent_album_follows_only_new_original_source");

        NativeSourceBatchTrace realSetter=new NativeSourceBatchTrace();
        realSetter.begin(8L);
        realSetter.pending(8L,wrapper,track,realAlbum,source);
        realSetter.completed(8L,true);
        verify(realSetter.hasCurrentOriginalSetterForIndependentAlbum(
            wrapper,track,realAlbum,source),
            "mode0_real_album_original_setter_remains_supported");

        NativeSourceBatchTrace duplicate=new NativeSourceBatchTrace();
        duplicate.begin(3L);
        duplicate.pending(3L,wrapper,track,realAlbum,source);
        duplicate.completed(3L,true);
        duplicate.begin(4L);
        duplicate.pending(4L,wrapper,track,wrapper,source);
        duplicate.completed(4L,true);
        verify(!duplicate.hasCurrentOriginalSetterForIndependentAlbum(
            wrapper,track,realAlbum,source),
            "mode0_mixed_historical_real_album_and_token_same_source_ambiguous");
        // Legacy source setter observation (four args) can support the
        // old READ-ONLY real Album attribution, but never a wrapper-token
        // claim because no scoped original wrapper was ever captured.
        NativeSourceBatchTrace legacyReal=new NativeSourceBatchTrace();
        legacyReal.begin(2L);
        legacyReal.pending(2L,track,realAlbum,source);
        legacyReal.completed(2L,true);
        verify(legacyReal.hasCurrentOriginalSetterForIndependentAlbum(
            wrapper,track,realAlbum,source),
            "legacy_real_album_current_source_remains_readonly_observable");
        NativeSourceBatchTrace legacyToken=new NativeSourceBatchTrace();
        legacyToken.begin(2L);
        legacyToken.pending(2L,track,wrapper,source);
        legacyToken.completed(2L,true);
        verify(!legacyToken.hasCurrentOriginalSetterForIndependentAlbum(
            wrapper,track,realAlbum,source),
            "legacy_setter_without_wrapper_cannot_upgrade_token_album");
        NativeSourceBatchTrace rejected=new NativeSourceBatchTrace();
        rejected.begin(5L);
        rejected.pending(5L,wrapper,track,wrapper,source);
        rejected.completed(5L,true);
        rejected.rejected(5L);
        verify(!rejected.hasCurrentOriginalSetterForIndependentAlbum(
            wrapper,track,realAlbum,source),
            "mode0_rejected_original_token_cannot_promote_real_album");
    }

    private static void testOriginalMode0TokenAlbumProbeRejectsPrefetchSibling() {
        NativeSourceBatchTrace t=new NativeSourceBatchTrace();
        Object wrapper=new Object(),track=new Object(),realAlbum=new Object(),
            source=new Object(),firstDescriptor=new Object(),prefetch=new Object();
        t.begin(1L);
        t.pending(1L,wrapper,track,wrapper,source);
        t.completed(1L,true);
        verify("ORIGINAL_CHILD_OR_ALBUM_NOT_ATTESTED".equals(
            t.observeCurrentOriginalTokenIndependentAlbumAtChild(
                wrapper,track,realAlbum,source,firstDescriptor,false)),
            "mode0_original_child_requires_explicit_child_scope");
        String exact="CURRENT_SETTER_TOKEN_INDEPENDENT_FLOW_ALBUM_NO_ISSUER_IDS";
        verify(exact.equals(t.observeCurrentOriginalTokenIndependentAlbumAtChild(
            wrapper,track,realAlbum,source,firstDescriptor,true)),
            "mode0_exact_first_token_child_born");
        verify(exact.equals(t.observeCurrentOriginalTokenIndependentAlbumAtChild(
            wrapper,track,realAlbum,source,firstDescriptor,true)),
            "mode0_same_exact_descriptor_idempotent");
        verify("MULTIPLE_ORIGINAL_CHILD_DESCRIPTORS".equals(
            t.observeCurrentOriginalTokenIndependentAlbumAtChild(
                wrapper,track,realAlbum,source,prefetch,true)),
            "mode0_prefetch_sibling_must_conflict");
        verify("MULTIPLE_ORIGINAL_CHILD_DESCRIPTORS".equals(
            t.observeCurrentOriginalTokenIndependentAlbumAtChild(
                wrapper,track,realAlbum,source,firstDescriptor,true)),
            "mode0_prefetch_conflict_sticky_cannot_restore_first");
        String log=String.join("\\n",t.exportLines());
        verify(log.contains(
            "UNVERIFIED_SESSION_1_ORIGINAL_TOKEN_INDEPENDENT_FLOW_ALBUM_AT_CHILD;"+
            "error=MULTIPLE_ORIGINAL_CHILD_DESCRIPTORS"),
            "mode0_anonymous_export_marks_multiple_prefetch_children");
        t.begin(2L);
        verify("CURRENT_ORIGINAL_SETTER_NOT_ATTESTED".equals(
            t.observeCurrentOriginalTokenIndependentAlbumAtChild(
                wrapper,track,realAlbum,source,firstDescriptor,true)),
            "mode0_next_pending_never_revives_old_first_child");
    }

    private static void testUnlistedPublisherIdConflictIsNotSameTargetBoolean() {
        Object wrapper=new Object(),track=new Object(),album=new Object(),
            source=new Object();
        NativeSourceBatchTrace same=new NativeSourceBatchTrace();
        same.begin(41);
        same.pending(41,wrapper,track,album,source);
        same.identified(41,"9753108642");
        same.identified(41,"9753108642");
        same.completed(41,true);
        verify(same.hasCurrentSuccessfulTupleInSetterGeneration(
            41,wrapper,track,album,source),
            "DUPLICATE_EXACT_ISSUER_ID_IS_IDEMPOTENT");

        NativeSourceBatchTrace conflicting=new NativeSourceBatchTrace();
        conflicting.begin(41);
        conflicting.pending(41,wrapper,track,album,source);
        conflicting.identified(41,"9753108642");
        conflicting.identified(41,"9753108643");
        conflicting.completed(41,true);
        verify(!conflicting.hasCurrentSuccessfulTupleInSetterGeneration(
            41,wrapper,track,album,source),
            "TWO_UNKNOWN_IDS_MUST_REVOKE_ONE_SETTER_EPOCH");
        String privacy=String.join("\\n",conflicting.exportLines());
        verify(!privacy.contains("9753108642")
                && !privacy.contains("9753108643"),
            "ORIGINAL_ISSUER_IDS_NEVER_EXPORTED");
    }

    private static void testLateIssuerMustMatchCurrentOriginalSourceAndCannotPromoteGrant() {
        Object wrapper=new Object(),track=new Object(),
            album=new Object(),source=new Object();
        NativeSourceBatchTrace trace=new NativeSourceBatchTrace();
        trace.begin(81);
        trace.pending(81,wrapper,track,album,source);
        trace.identified(81,"132465315");
        trace.completed(81,true);
        trace.exactChild(track,album,source,null,false,
            NativeSourceBatchTrace.ItemRelation.DERIVED_CHILD_ITEM,
            NativeSourceBatchTrace.AlbumScope.ORIGINAL_ALBUM_REF,
            NativeSourceBatchTrace.IdOrigin.ORIGINAL_CREATOR_KEY);
        verify(export(trace).contains("SESSION_1_ID_PROVENANCE;error=ORIGINAL_CREATOR_KEY"),
            "ORIGINAL_ONLY_PROVENANCE_REMAINS_UNVERIFIED");
        verify(!trace.confirmExactIssuerForCurrentOriginalSource(
            wrapper,track,album,source,"132465316"),
            "OTHER_PUBLISHER_ID_CANNOT_ATTEST_CURRENT_SOURCE");
        verify(!trace.confirmExactIssuerForCurrentOriginalSource(
            new Object(),track,album,source,"132465315"),
            "SIBLING_WRAPPER_CANNOT_BORROW_ISSUER_PROOF");
        verify(!trace.confirmExactIssuerForCurrentOriginalSource(
            wrapper,track,new Object(),source,"132465315"),
            "DIFFERENT_ALBUM_CANNOT_BORROW_ISSUER_PROOF");
        verify(!trace.confirmExactIssuerForCurrentOriginalSource(
            wrapper,track,album,new Object(),"132465315"),
            "DIFFERENT_SOURCE_CANNOT_BORROW_ISSUER_PROOF");
        verify(export(trace).contains("SESSION_1_ID_PROVENANCE;error=ORIGINAL_CREATOR_KEY"),
            "INVALID_ISSUER_TICKET_MUST_NOT_PROMOTE_READONLY_PROVENANCE");
        verify(trace.confirmExactIssuerForCurrentOriginalSource(
            wrapper,track,album,source,"132465315"),
            "EXACT_ORIGINAL_SOURCE_AND_PUBLISHER_TICKET_CAN_ATTEST");
        verify(trace.confirmExactIssuerForCurrentOriginalSource(
            wrapper,track,album,source,"132465315"),
            "SAME_ISSUER_PROOF_IS_IDEMPOTENT");
        String attested=export(trace);
        verify(attested.contains("SESSION_1_ID_PROVENANCE;error=ISSUER_ASYNC"),
            "SELECTED_SOURCE_NOT_GLOBAL_PROXY_CAN_REACH_ISSUER_ASYNC");
        verify(!attested.contains("132465315"),
            "PROVENANCE_IS_ENUM_ONLY_NO_ACTUAL_PUBLISHER_ID");
        trace.begin(82);
        trace.pending(82,new Object(),new Object(),new Object(),new Object());
        trace.identified(82,"9753108642");
        trace.completed(82,true);
        verify(!trace.confirmExactIssuerForCurrentOriginalSource(
            wrapper,track,album,source,"132465315"),
            "OLD_SOURCE_ISSUER_PROOF_REVOKED_ON_NEXT_GENERATION");
        NativeSourceBatchTrace noChild=new NativeSourceBatchTrace();
        noChild.begin(81);
        noChild.pending(81,wrapper,track,album,source);
        noChild.identified(81,"132465315");
        noChild.completed(81,true);
        verify(!noChild.confirmExactIssuerForCurrentOriginalSource(
            wrapper,track,album,source,"132465315"),
            "API_TICKET_ALONE_CANNOT_INVENT_SELECTED_CHILD_PROOF");
    }

    private static void testB82DirectChildFactoryDescriptorChainWithoutBuilderReturn() {
        Object track=new Object(),album=new Object(),source=new Object(),
            descriptor=new Object(),wrapper=new Object(),outer=new Object(),
            nested=new Object(),dataSource=new Object();
        NativeSourceBatchTrace trace=new NativeSourceBatchTrace();
        trace.begin(82L);
        trace.pending(82L,wrapper,track,album,source);
        trace.identified(82L,"132465315");
        trace.completed(82L,true);
        trace.descriptorConstructed(descriptor,wrapper,11,
            "HAS_TRACK_SCOPE","SAME_WRAPPER_SCOPE",track,album);
        trace.sourceScopedChild(track,source,album,album,wrapper,false,
            descriptor,true);
        String albumBridge=trace.sourceSetterAlbumBridge(track,source,
            wrapper,descriptor,album,album,wrapper,album);
        verify("EXACT_SUCCESSFUL_SETTER_ALBUM".equals(albumBridge),
            "b82_direct_descriptor_chain_exact_setter_album");
        trace.sourceScopedFactoryEntry(track,source,descriptor,album);
        trace.sourceScopedFactory(track,source,descriptor,album,outer);
        trace.sourceScopedNestedFactoryBirth(track,album,source,
            outer,nested,dataSource,true);
        trace.observePeriod(82L,track,album,source);
        String out=export(trace);
        verify(out.contains(
            "SOURCE_CHILD_BUILDER_LEDGER;error=BUILDER_NOT_ATTESTED"),
            "b82_builder_absence_remains_explicit");
        String exact=trace.classifyMode0PreOpenChildFactorySourceChain(
            82L,wrapper,track,album,source,descriptor,outer,nested,dataSource);
        verify("MODE0_PREOPEN_CHILD_DESCRIPTOR_FACTORY_NESTED_SOURCE_CHAIN_EXACT"
            .equals(exact),
            "b82_direct_child_factory_descriptor_chain_passes_without_builder_return_"+exact);

        NativeSourceBatchTrace mismatch=new NativeSourceBatchTrace();
        Object wrongFactoryDescriptor=new Object(),outer2=new Object(),
            nested2=new Object(),dataSource2=new Object();
        mismatch.begin(83L);
        mismatch.pending(83L,wrapper,track,album,source);
        mismatch.identified(83L,"132465315");
        mismatch.completed(83L,true);
        mismatch.descriptorConstructed(descriptor,wrapper,11,
            "HAS_TRACK_SCOPE","SAME_WRAPPER_SCOPE",track,album);
        mismatch.descriptorConstructed(wrongFactoryDescriptor,wrapper,12,
            "HAS_TRACK_SCOPE","SAME_WRAPPER_SCOPE",track,album);
        mismatch.sourceScopedChild(track,source,album,album,wrapper,false,
            descriptor,true);
        mismatch.sourceSetterAlbumBridge(track,source,wrapper,descriptor,
            album,album,wrapper,album);
        mismatch.sourceScopedFactoryEntry(track,source,
            wrongFactoryDescriptor,album);
        mismatch.sourceScopedFactory(track,source,
            wrongFactoryDescriptor,album,outer2);
        mismatch.sourceScopedNestedFactoryBirth(track,album,source,
            outer2,nested2,dataSource2,true);
        mismatch.observePeriod(83L,track,album,source);
        String rejected=mismatch.classifyMode0PreOpenChildFactorySourceChain(
            83L,wrapper,track,album,source,descriptor,outer2,nested2,dataSource2);
        verify(!"MODE0_PREOPEN_CHILD_DESCRIPTOR_FACTORY_NESTED_SOURCE_CHAIN_EXACT"
            .equals(rejected),
            "b82_different_factory_descriptor_still_fails_closed_"+rejected);
    }


    private static void testA1513IdBHistoricalFactoryChainDoesNotNeedLatestOrSetterId() {
        Object track=new Object(),album=new Object(),source=new Object(),wrapper=new Object();
        Object descriptor=new Object(),outer=new Object(),nested=new Object(),dataSource=new Object();
        NativeSourceBatchTrace trace=new NativeSourceBatchTrace();
        trace.begin(90L);
        trace.pending(90L,wrapper,track,album,source);
        // Deliberately do not call identified(): ID-B gets its public ID from
        // the independently retained exact FileInfo API argument evidence.
        trace.completed(90L,true);
        trace.descriptorConstructed(descriptor,wrapper,11,"HAS_TRACK_SCOPE","SAME_WRAPPER_SCOPE",track,album);
        trace.sourceScopedChild(track,source,album,wrapper,wrapper,false,descriptor,true);
        verify("SETTER_NOT_TARGET_TRACK".equals(trace.sourceSetterAlbumBridge(
            track,source,wrapper,descriptor,album,wrapper,wrapper,album)),
            "a1513_legacy_album_bridge_does_not_get_setter_id_fallback");
        verify("A1513_IDB_EXACT_SUCCESSFUL_SETTER_ALBUM".equals(
            trace.sourceSetterAlbumBridgeForA1513IdB(
                90L,track,source,wrapper,descriptor,album,wrapper,wrapper,album)),
            "a1513_independent_album_bridge_without_setter_id");
        trace.sourceScopedFactoryEntry(track,source,descriptor,album);
        trace.sourceScopedFactory(track,source,descriptor,album,outer);
        trace.sourceScopedNestedFactoryBirth(track,album,source,outer,nested,dataSource,true);
        trace.observePeriod(90L,track,album,source);
        String withoutId=trace.classifyA1513IdBSourceFactoryChain(
            90L,wrapper,track,album,source,descriptor,outer,nested,dataSource);
        verify("A1513_IDB_SOURCE_FACTORY_CHAIN_EXACT".equals(withoutId),
            "a1513_exact_historical_source_chain_without_setter_id_"+withoutId);

        Object nextTrack=new Object(),nextAlbum=new Object(),nextSource=new Object(),nextWrapper=new Object();
        trace.begin(91L);trace.pending(91L,nextWrapper,nextTrack,nextAlbum,nextSource);trace.completed(91L,true);
        String historical=trace.classifyA1513IdBSourceFactoryChain(
            90L,wrapper,track,album,source,descriptor,outer,nested,dataSource);
        verify("A1513_IDB_SOURCE_FACTORY_CHAIN_EXACT".equals(historical),
            "a1513_historical_epoch_survives_newer_prefetch_setter_"+historical);
        verify("MODE0_PREOPEN_CHAIN_NOT_LATEST_SETTER".equals(
            trace.classifyMode0PreOpenChildFactorySourceChain(
                90L,wrapper,track,album,source,descriptor,outer,nested,dataSource)),
            "existing_audio_admission_gate_remains_latest_only");
        verify(!"A1513_IDB_SOURCE_FACTORY_CHAIN_EXACT".equals(
            trace.classifyA1513IdBSourceFactoryChain(
                90L,wrapper,track,album,source,descriptor,outer,nested,new Object())),
            "a1513_wrong_datasource_fails_closed");
    }


    /**
     * A1-518: real QAa constructor uses a DISTINCT tCa wrapper, with no
     * selected child creator scope. Only an exact descriptor plus the whole
     * original Child -> Factory -> opened DataSource -> Period chain can join.
     */
    private static void testA1518DistinctCtorWrapperWithExactDescriptorSourceChain() {
        Object track=new Object(),album=new Object(),source=new Object(),
            wrapper=new Object(),ctorWrapper=new Object(),descriptor=new Object(),
            outer=new Object(),nested=new Object(),dataSource=new Object();
        NativeSourceBatchTrace trace=new NativeSourceBatchTrace();
        trace.begin(518L);
        trace.pending(518L,wrapper,track,album,source);
        trace.completed(518L,true);
        trace.descriptorConstructed(descriptor,ctorWrapper,11,
            "NO_TRACK_SCOPE","NO_WRAPPER_SCOPE");
        trace.sourceScopedChild(track,source,album,wrapper,wrapper,false,
            descriptor,true);
        verify("SETTER_NOT_TARGET_TRACK".equals(trace.sourceSetterAlbumBridge(
            track,source,wrapper,descriptor,album,wrapper,wrapper,album)),
            "a1518_original_audio_bridge_kept_intact");
        String pre=trace.sourceSetterAlbumBridgeForA1513IdB(
            518L,track,source,wrapper,descriptor,album,wrapper,wrapper,album);
        verify("A1518_IDB_PROVISIONAL_DISTINCT_CTOR_WRAPPER_EXACT_DESCRIPTOR".equals(pre),
            "a1518_distinct_constructor_only_provisional_at_child_"+pre);
        verify(!"A1513_IDB_SOURCE_FACTORY_CHAIN_EXACT".equals(
            trace.classifyA1513IdBSourceFactoryChain(518L,wrapper,track,
                album,source,descriptor,outer,nested,dataSource)),
            "a1518_provisional_child_alone_does_not_confirm_idb");
        trace.sourceScopedFactoryEntry(track,source,descriptor,album);
        trace.sourceScopedFactory(track,source,descriptor,album,outer);
        trace.sourceScopedNestedFactoryBirth(track,album,source,outer,nested,dataSource,true);
        trace.observePeriod(518L,track,album,source);
        String exact=trace.classifyA1513IdBSourceFactoryChain(
            518L,wrapper,track,album,source,descriptor,outer,nested,dataSource);
        verify("A1513_IDB_SOURCE_FACTORY_CHAIN_EXACT".equals(exact),
            "a1518_full_exact_selected_source_chain_"+exact);
        verify(!"A1513_IDB_SOURCE_FACTORY_CHAIN_EXACT".equals(
            trace.classifyA1513IdBSourceFactoryChain(518L,wrapper,track,
                album,source,descriptor,outer,nested,new Object())),
            "a1518_foreign_datasource_rejected");
        verify(!"A1513_IDB_SOURCE_FACTORY_CHAIN_EXACT".equals(
            trace.classifyA1513IdBSourceFactoryChain(518L,wrapper,track,
                album,source,new Object(),outer,nested,dataSource)),
            "a1518_foreign_descriptor_rejected");
        verify(!"A1513_IDB_SOURCE_FACTORY_CHAIN_EXACT".equals(
            trace.classifyA1513IdBSourceFactoryChain(518L,wrapper,track,
                album,new Object(),descriptor,outer,nested,dataSource)),
            "a1518_foreign_source_rejected");
        verify(!"A1513_IDB_SOURCE_FACTORY_CHAIN_EXACT".equals(
            trace.classifyA1513IdBSourceFactoryChain(518L,wrapper,track,
                album,source,descriptor,outer,new Object(),dataSource)),
            "a1518_foreign_nested_factory_rejected");
        Object nextSource=new Object(),nextWrapper=new Object(),
            nextTrack=new Object(),nextAlbum=new Object();
        trace.begin(519L);
        trace.pending(519L,nextWrapper,nextTrack,nextAlbum,nextSource);
        trace.completed(519L,true);
        verify("A1513_IDB_SOURCE_FACTORY_CHAIN_EXACT".equals(
            trace.classifyA1513IdBSourceFactoryChain(518L,wrapper,track,
                album,source,descriptor,outer,nested,dataSource)),
            "a1518_next_prefetch_cannot_rebind_exact_old_source");

        NativeSourceBatchTrace contradictory=new NativeSourceBatchTrace();
        Object badDescriptor=new Object(),badCtorWrapper=new Object();
        contradictory.begin(520L);
        contradictory.pending(520L,wrapper,track,album,source);
        contradictory.completed(520L,true);
        contradictory.descriptorConstructed(badDescriptor,badCtorWrapper,11,
            "HAS_TRACK_SCOPE","NO_WRAPPER_SCOPE",new Object(),album);
        contradictory.sourceScopedChild(track,source,album,wrapper,wrapper,
            false,badDescriptor,true);
        String wrong=contradictory.sourceSetterAlbumBridgeForA1513IdB(
            520L,track,source,wrapper,badDescriptor,album,wrapper,wrapper,album);
        verify(!"A1518_IDB_PROVISIONAL_DISTINCT_CTOR_WRAPPER_EXACT_DESCRIPTOR".equals(wrong),
            "a1518_wrong_constructor_track_rejected_"+wrong);

        NativeSourceBatchTrace duplicate=new NativeSourceBatchTrace();
        Object d3=new Object(),cw3=new Object();
        duplicate.begin(521L);
        duplicate.pending(521L,wrapper,track,album,source);
        duplicate.completed(521L,true);
        duplicate.descriptorConstructed(d3,cw3,11,"NO_TRACK_SCOPE","NO_WRAPPER_SCOPE");
        duplicate.sourceScopedChild(track,source,album,wrapper,wrapper,false,d3,true);
        duplicate.sourceScopedChild(track,source,album,wrapper,wrapper,false,d3,true);
        verify(!"A1518_IDB_PROVISIONAL_DISTINCT_CTOR_WRAPPER_EXACT_DESCRIPTOR".equals(
            duplicate.sourceSetterAlbumBridgeForA1513IdB(
                521L,track,source,wrapper,d3,album,wrapper,wrapper,album)),
            "a1518_duplicate_source_child_rejected");

        NativeSourceBatchTrace missingFlow=new NativeSourceBatchTrace();
        Object d4=new Object(),cw4=new Object();
        missingFlow.begin(522L);
        missingFlow.pending(522L,wrapper,track,album,source);
        missingFlow.completed(522L,true);
        missingFlow.descriptorConstructed(d4,cw4,11,"NO_TRACK_SCOPE","NO_WRAPPER_SCOPE");
        missingFlow.sourceScopedChild(track,source,album,wrapper,wrapper,false,d4,false);
        String missingFlowPre=missingFlow.sourceSetterAlbumBridgeForA1513IdB(
            522L,track,source,wrapper,d4,album,wrapper,wrapper,album);
        verify("A1518_IDB_PROVISIONAL_DISTINCT_CTOR_WRAPPER_EXACT_DESCRIPTOR".equals(
            missingFlowPre),
            "a1518_exact_source_setter_child_binding_pins_provisional_idb_"+missingFlowPre);
        missingFlow.sourceScopedFactoryEntry(track,source,d4,album);
        missingFlow.sourceScopedFactory(track,source,d4,album,outer);
        missingFlow.sourceScopedNestedFactoryBirth(track,album,source,outer,nested,dataSource,true);
        missingFlow.observePeriod(522L,track,album,source);
        String missingFlowChain=missingFlow.classifyA1513IdBSourceFactoryChain(
            522L,wrapper,track,album,source,d4,outer,nested,dataSource);
        verify("A1513_IDB_SOURCE_FACTORY_CHAIN_EXACT".equals(missingFlowChain),
            "a1518_child_before_flow_can_join_only_after_full_idb_chain_"+missingFlowChain);
        String audioGate=missingFlow.classifyMode0PreOpenChildFactorySourceChain(
            522L,wrapper,track,album,source,d4,outer,nested,dataSource);
        verify(!"MODE0_PREOPEN_CHILD_DESCRIPTOR_FACTORY_NESTED_SOURCE_CHAIN_EXACT".equals(
            audioGate),
            "a1518_idb_source_setter_fallback_never_authorizes_audio_preopen_"+audioGate);

        NativeSourceBatchTrace wrongChildWrapper=new NativeSourceBatchTrace();
        Object d5=new Object(),cw5=new Object(),otherWrapper=new Object();
        wrongChildWrapper.begin(523L);
        wrongChildWrapper.pending(523L,wrapper,track,album,source);
        wrongChildWrapper.completed(523L,true);
        wrongChildWrapper.descriptorConstructed(d5,cw5,11,"NO_TRACK_SCOPE","NO_WRAPPER_SCOPE");
        wrongChildWrapper.sourceScopedChild(track,source,album,otherWrapper,otherWrapper,false,d5,false);
        String wrongChild=wrongChildWrapper.sourceSetterAlbumBridgeForA1513IdB(
            523L,track,source,otherWrapper,d5,album,otherWrapper,wrapper,album);
        verify("A1513_IDB_SETTER_REFERENCE_MISMATCH".equals(wrongChild),
            "a1518_wrong_child_wrapper_cannot_use_source_setter_fallback_"+wrongChild);

        NativeSourceBatchTrace unrecordedFlowFallback=new NativeSourceBatchTrace();
        Object d6=new Object(),cw6=new Object();
        unrecordedFlowFallback.begin(524L);
        unrecordedFlowFallback.pending(524L,wrapper,track,album,source);
        unrecordedFlowFallback.completed(524L,true);
        unrecordedFlowFallback.descriptorConstructed(d6,cw6,11,"NO_TRACK_SCOPE","NO_WRAPPER_SCOPE");
        unrecordedFlowFallback.sourceScopedChild(track,source,album,wrapper,wrapper,false,d6,false);
        unrecordedFlowFallback.sourceScopedFactoryEntry(track,source,d6,album);
        unrecordedFlowFallback.sourceScopedFactory(track,source,d6,album,outer);
        unrecordedFlowFallback.sourceScopedNestedFactoryBirth(track,album,source,outer,nested,dataSource,true);
        unrecordedFlowFallback.observePeriod(524L,track,album,source);
        String unrecorded=unrecordedFlowFallback.classifyA1513IdBSourceFactoryChain(
            524L,wrapper,track,album,source,d6,outer,nested,dataSource);
        verify("A1513_IDB_CHILD_CREATOR_BIRTH_NOT_EXACT".equals(unrecorded),
            "a1518_full_chain_cannot_create_child_setter_anchor_itself_"+unrecorded);
    }

    /**
     * A1-522: exact original Source parent is allowed to be a different Java
     * object from the signed Child-call item, but only with the same Source,
     * Wrapper and exact caller owner/configuration. Prefetch and ambiguity
     * must never be treated as an ID-B identity grant.
     */
    private static void testA1522IdbExactSourceParentDistinctFromChildCallItem() {
        Object source=new Object(),wrapper=new Object(),childCallItem=new Object();
        Object sourceParentItem=new Object(),owner=new Object(),configuration=new Object();
        String exact=StageBAudioEvidence.classifyA1522IdbSourceParent(
            source,wrapper,childCallItem,owner,configuration,
            source,wrapper,sourceParentItem,owner,configuration,false);
        verify("CHILD_BIRTH_SOURCE_PARENT_DISTINCT_ITEM_EXACT".equals(exact),
            "a1522_distinct_source_parent_needs_exact_caller_context_"+exact);
        verify("CHILD_BIRTH_SOURCE_PARENT_SAME_ITEM_EXACT".equals(
            StageBAudioEvidence.classifyA1522IdbSourceParent(
                source,wrapper,childCallItem,owner,configuration,
                source,wrapper,childCallItem,owner,configuration,false)),
            "a1522_same_item_still_permitted");
        verify("CHILD_BIRTH_SOURCE_PARENT_SOURCE_NOT_EXACT".equals(
            StageBAudioEvidence.classifyA1522IdbSourceParent(
                source,wrapper,childCallItem,owner,configuration,
                new Object(),wrapper,sourceParentItem,owner,configuration,false)),
            "a1522_prefetch_other_source_rejected_even_with_same_caller");
        verify("CHILD_BIRTH_SOURCE_PARENT_WRAPPER_NOT_EXACT".equals(
            StageBAudioEvidence.classifyA1522IdbSourceParent(
                source,wrapper,childCallItem,owner,configuration,
                source,new Object(),sourceParentItem,owner,configuration,false)),
            "a1522_foreign_wrapper_rejected");
        verify("CHILD_BIRTH_SOURCE_PARENT_CALLER_CONTEXT_NOT_EXACT".equals(
            StageBAudioEvidence.classifyA1522IdbSourceParent(
                source,wrapper,childCallItem,owner,configuration,
                source,wrapper,sourceParentItem,new Object(),configuration,false)),
            "a1522_foreign_owner_rejected");
        verify("CHILD_BIRTH_SOURCE_PARENT_CALLER_CONTEXT_NOT_EXACT".equals(
            StageBAudioEvidence.classifyA1522IdbSourceParent(
                source,wrapper,childCallItem,owner,configuration,
                source,wrapper,sourceParentItem,owner,new Object(),false)),
            "a1522_foreign_config_rejected");
        verify("CHILD_BIRTH_SOURCE_PARENT_ANCHOR_CONFLICT".equals(
            StageBAudioEvidence.classifyA1522IdbSourceParent(
                source,wrapper,childCallItem,owner,configuration,
                source,wrapper,sourceParentItem,owner,configuration,true)),
            "a1522_conflicted_anchor_rejected");
        verify("CHILD_BIRTH_SOURCE_PARENT_CONTEXT_INCOMPLETE".equals(
            StageBAudioEvidence.classifyA1522IdbSourceParent(
                source,wrapper,childCallItem,owner,configuration,
                source,wrapper,null,owner,configuration,false)),
            "a1522_weak_expired_parent_rejected");
        verify("CHILD_BIRTH_SOURCE_PARENT_CONTEXT_INCOMPLETE".equals(
            StageBAudioEvidence.classifyA1522IdbSourceParent(
                source,wrapper,childCallItem,owner,configuration,
                source,wrapper,sourceParentItem,null,configuration,false)),
            "a1522_weak_expired_owner_rejected");
    }

    private static void testB94FirstOpenAttemptIsCorrelatedWithoutStagePromotion() {
        Object track=new Object(),album=new Object(),source=new Object(),wrapper=new Object();
        Object descriptor=new Object(),outer=new Object(),nested=new Object(),dataSource=new Object();
        NativeSourceBatchTrace trace=new NativeSourceBatchTrace();
        trace.begin(84L);
        trace.pending(84L,wrapper,track,album,source);
        trace.identified(84L,"132465315");
        trace.completed(84L,true);
        trace.descriptorConstructed(descriptor,wrapper,11,
            "HAS_TRACK_SCOPE","SAME_WRAPPER_SCOPE",track,album);
        trace.sourceScopedChild(track,source,album,album,wrapper,false,descriptor,true);
        trace.sourceScopedFactoryEntry(track,source,descriptor,album);
        trace.sourceScopedFactory(track,source,descriptor,album,outer);
        trace.sourceScopedNestedFactoryBirth(track,album,source,outer,nested,dataSource,true);
        trace.observePeriod(84L,track,album,source);
        String factoryGate=
            "MODE0_CHILD_FACTORY_SOURCE_CHAIN_REJECTED_MODE0_PREOPEN_CHAIN_NOT_LATEST_SETTER";
        String decision=trace.sourceScopedFirstOpenAttempt(84L,track,album,source,
            dataSource,descriptor,outer,nested,"SAME_REF",factoryGate,
            "MODE0_FIRST_OPEN_CURRENT_CHILD_OR_EPOCH_NOT_ATTESTED",
            "MODE0_FACTORY_PLAYER_CURRENT_UID_DIFFERENT",
            "MODE0_EARLY_ITEM_NO_CURRENT_FACTORY_PLAYER_PERIOD",
            "UID_FACTORY_ABSENT_PLAYER_PRESENT_INTS_SAME_DIFFERENT_CHILD_REF",
            "MODE0_UID_PAIR_SECOND_CHAIN_NOT_FACTORY_UID",
            "WHOLE_START","CURRENT_SOURCE_NOT_ATTESTED");
        verify("RECORDED".equals(decision),"b94_first_open_attempt_attaches_to_exact_target_frame");
        String out=export(trace);
        verify(out.contains("SESSION_1_SOURCE_FIRST_OPEN_ATTEMPT_COUNT;error=ONE"),
            "b94_attempt_count_is_per_target_session");
        verify(out.contains("SESSION_1_SOURCE_FIRST_OPEN_ATTEMPT_DATASOURCE;error=SAME_REF"),
            "b94_attempt_datasource_matches_exact_child_factory_birth");
        verify(out.contains("SESSION_1_SOURCE_FIRST_OPEN_ATTEMPT_DESCRIPTOR_CHILD;error=SAME_REF"),
            "b94_attempt_descriptor_matches_selected_child");
        verify(out.contains("SESSION_1_SOURCE_FIRST_OPEN_ATTEMPT_DESCRIPTOR_FACTORY;error=SAME_REF"),
            "b94_attempt_descriptor_matches_factory");
        verify(out.contains("SESSION_1_SOURCE_FIRST_OPEN_ATTEMPT_OUTER_FACTORY;error=SAME_REF"),
            "b94_attempt_outer_factory_matches_child_factory_result");
        verify(out.contains("SESSION_1_SOURCE_FIRST_OPEN_ATTEMPT_NESTED_FACTORY;error=SAME_REF"),
            "b94_attempt_nested_factory_matches_birth");
        verify(out.contains("SESSION_1_SOURCE_FIRST_OPEN_ATTEMPT_SETTER_GENERATION;error=SAME"),
            "b94_attempt_setter_generation_is_explicit");
        verify(out.contains("SESSION_1_SOURCE_FIRST_OPEN_ATTEMPT_CURRENT_FRAME;error=LATEST"),
            "b94_attempt_current_frame_is_explicit");
        verify(out.contains("SESSION_1_SOURCE_FIRST_OPEN_ATTEMPT_FACTORY_GATE;error="+factoryGate),
            "b94_exact_factory_veto_reason_is_session_scoped");
        verify(out.contains("SESSION_1_SOURCE_FIRST_OPEN_ATTEMPT_CURRENT_GATE;error=MODE0_FIRST_OPEN_CURRENT_CHILD_OR_EPOCH_NOT_ATTESTED"),
            "b94_current_period_veto_is_session_scoped");
        verify(out.contains("SESSION_1_SOURCE_FIRST_OPEN_ATTEMPT_PUBLISHER_PERIOD_GATE;error=MODE0_FACTORY_PLAYER_CURRENT_UID_DIFFERENT"),
            "b95_exact_publisher_period_veto_is_session_scoped");
        verify(out.contains("SESSION_1_SOURCE_FIRST_OPEN_ATTEMPT_PUBLISHER_ITEM_GATE;error=MODE0_EARLY_ITEM_NO_CURRENT_FACTORY_PLAYER_PERIOD"),
            "b95_current_timeline_item_veto_is_session_scoped");
        verify(out.contains("SESSION_1_SOURCE_FIRST_OPEN_ATTEMPT_UID_CHILD_RELATION;error=UID_FACTORY_ABSENT_PLAYER_PRESENT_INTS_SAME_DIFFERENT_CHILD_REF"),
            "b96_current_child_veto_attached_to_exact_first_open_frame");
        verify(out.contains("SESSION_1_SOURCE_FIRST_OPEN_ATTEMPT_UID_PARENT_PAIR;error=MODE0_UID_PAIR_SECOND_CHAIN_NOT_FACTORY_UID"),
            "b97_pair_child_source_scoped_no_inferred_fallback");
        verify(out.contains("SESSION_1_SOURCE_FIRST_OPEN_ATTEMPT_SPEC_GATE;error=WHOLE_START"),
            "b94_uc2_gate_is_session_scoped");
        verify(out.contains("SESSION_1_SOURCE_FIRST_OPEN_ATTEMPT_ARM_GATE;error=CURRENT_SOURCE_NOT_ATTESTED"),
            "b94_arm_veto_is_session_scoped");
        verify(out.contains("SESSION_1_SOURCE_FIRST_OPEN_ATTEMPT_OUTCOME;error=PENDING"),
            "b94_attempt_does_not_claim_original_open_returned");
        verify(out.contains("SESSION_1_S02_DESCRIPTOR;error=MISSING"),
            "b94_attempt_does_not_promote_s02");
        verify(out.contains("SESSION_1_S07_DATASOURCE_OPEN;error=MISSING"),
            "b94_attempt_does_not_promote_s07");
        verify(out.contains("SOURCE_FIRST;error=NOT_CONNECTED"),
            "b94_attempt_does_not_enable_source_first");

        trace.sourceScopedFirstOpenOutcome(track,album,source,dataSource,"ORIGINAL_OPEN_THROWN");
        out=export(trace);
        verify(out.contains("SESSION_1_SOURCE_FIRST_OPEN_ATTEMPT_OUTCOME;error=ORIGINAL_OPEN_THROWN"),
            "b94_original_open_throw_is_captured_on_same_source_frame");

        Object siblingDataSource=new Object();
        String conflict=trace.sourceScopedFirstOpenAttempt(84L,track,album,source,
            siblingDataSource,descriptor,outer,nested,"SAME_REF",factoryGate,
            "MODE0_FIRST_OPEN_CURRENT_CHILD_OR_EPOCH_NOT_ATTESTED",
            "MODE0_FACTORY_PLAYER_CURRENT_UID_DIFFERENT",
            "MODE0_EARLY_ITEM_NO_CURRENT_FACTORY_PLAYER_PERIOD",
            "UID_FACTORY_ABSENT_PLAYER_PRESENT_INTS_SAME_DIFFERENT_CHILD_REF",
            "MODE0_UID_PAIR_SECOND_CHAIN_NOT_FACTORY_UID",
            "WHOLE_START","CURRENT_SOURCE_NOT_ATTESTED");
        verify("MULTIPLE_DATASOURCES".equals(conflict),
            "b94_two_datasources_cannot_be_collapsed_into_one_first_open");
        out=export(trace);
        verify(out.contains("SESSION_1_SOURCE_FIRST_OPEN_ATTEMPT_DATASOURCE;error=MULTIPLE_DATASOURCES"),
            "b94_multiple_first_open_datasources_are_explicit_conflict");
        verify(out.contains("SESSION_1_SOURCE_FIRST_OPEN_ATTEMPT_CONFLICT;error=YES"),
            "b94_multiple_first_open_datasources_fail_closed");
        NativeSourceBatchTrace returned=new NativeSourceBatchTrace();
        returned.begin(86L);
        returned.pending(86L,wrapper,track,album,source);
        returned.identified(86L,"132465315");
        returned.completed(86L,true);
        returned.sourceScopedFirstOpenAttempt(86L,track,album,source,
            dataSource,descriptor,outer,nested,"SAME_REF",factoryGate,
            "MODE0_FIRST_OPEN_CURRENT_CHILD_OR_EPOCH_NOT_ATTESTED",
            "MODE0_FACTORY_PLAYER_CURRENT_UID_DIFFERENT",
            "MODE0_EARLY_ITEM_NO_CURRENT_FACTORY_PLAYER_PERIOD",
            "UID_FACTORY_ABSENT_PLAYER_PRESENT_INTS_SAME_DIFFERENT_CHILD_REF",
            "MODE0_UID_PAIR_SECOND_CHAIN_NOT_FACTORY_UID",
            "WHOLE_START","CURRENT_SOURCE_NOT_ATTESTED");
        verify(export(returned).contains("SESSION_1_SOURCE_FIRST_OPEN_ATTEMPT_OUTCOME;error=PENDING"),
            "b95_before_terminal_original_open_must_be_pending");
        returned.sourceScopedFirstOpenOutcome(track,album,source,dataSource,
            "ORIGINAL_OPEN_RETURNED");
        verify(export(returned).contains("SESSION_1_SOURCE_FIRST_OPEN_ATTEMPT_OUTCOME;error=ORIGINAL_OPEN_RETURNED"),
            "b95_real_successful_original_open_is_not_falsely_reported_thrown");
        returned.sourceScopedFirstOpenOutcome(track,album,source,dataSource,
            "ORIGINAL_OPEN_THROWN");
        verify(export(returned).contains("SESSION_1_SOURCE_FIRST_OPEN_ATTEMPT_OUTCOME;error=ORIGINAL_OPEN_RETURNED"),
            "b95_later_reopen_cannot_rewrite_first_successful_outcome");

        NativeSourceBatchTrace unmatched=new NativeSourceBatchTrace();
        unmatched.begin(85L);
        unmatched.pending(85L,wrapper,track,album,source);
        unmatched.identified(85L,"132465315");
        unmatched.completed(85L,true);
        String noFrame=unmatched.sourceScopedFirstOpenAttempt(85L,track,album,
            new Object(),new Object(),descriptor,outer,nested,"SAME_REF",
            factoryGate,"CURRENT_CHILD_NOT_ATTESTED",
            "MODE0_FACTORY_PLAYER_CURRENT_UID_DIFFERENT",
            "MODE0_EARLY_ITEM_NO_CURRENT_FACTORY_PLAYER_PERIOD",
            "UID_FACTORY_ABSENT_PLAYER_PRESENT_INTS_SAME_DIFFERENT_CHILD_REF",
            "MODE0_UID_PAIR_SECOND_CHAIN_NOT_FACTORY_UID",
            "WHOLE_START","CURRENT_SOURCE_NOT_ATTESTED");
        verify("NO_EXACT_SOURCE_FRAME".equals(noFrame),
            "b94_unrelated_source_cannot_be_attributed_to_target_frame");
        verify(export(unmatched).contains("SESSION_1_SOURCE_FIRST_OPEN_ATTEMPT_COUNT;error=NONE"),
            "b94_unrelated_first_open_does_not_change_target_session");
    }

    private static void testA1511HistoricalCurrentPeriodSourceSetterLookup() {
        Object track=new Object(),album=new Object(),wrapper=new Object(),source=new Object();
        Object nextTrack=new Object(),nextAlbum=new Object(),nextWrapper=new Object();
        Object nextSource=new Object();
        NativeSourceBatchTrace trace=new NativeSourceBatchTrace();
        trace.begin(101L);
        trace.pending(101L,wrapper,track,album,source);
        trace.identified(101L,"123456789");
        trace.completed(101L,true);
        trace.begin(102L);
        trace.pending(102L,nextWrapper,nextTrack,nextAlbum,nextSource);
        trace.identified(102L,"987654321");
        trace.completed(102L,true);

        NativeSourceBatchTrace.SourceSetterIdentity selected=
            trace.inspectSuccessfulSetterForSourceReadOnly(wrapper,track,album,source);
        verify("EXACT_SOURCE_SETTER".equals(selected.status),
            "a1511_historical_source_frame_found_after_next_prefetch");
        verify("123456789".equals(selected.publisherTrackId)
                && selected.epoch==101L && "REAL_ALBUM".equals(selected.albumKind),
            "a1511_current_period_keeps_its_own_creator_id_not_latest_setter");

        NativeSourceBatchTrace tokenTrace=new NativeSourceBatchTrace();
        tokenTrace.begin(103L);
        tokenTrace.pending(103L,wrapper,track,wrapper,source);
        tokenTrace.identified(103L,"123456789");
        tokenTrace.completed(103L,true);
        NativeSourceBatchTrace.SourceSetterIdentity token=
            tokenTrace.inspectSuccessfulSetterForSourceReadOnly(
                wrapper,track,album,source);
        verify("EXACT_SOURCE_SETTER".equals(token.status)
                && "WRAPPER_TOKEN".equals(token.albumKind),
            "a1511_original_wrapper_token_is_not_mislabelled_real_album");

        NativeSourceBatchTrace ambiguous=new NativeSourceBatchTrace();
        ambiguous.begin(104L);
        ambiguous.pending(104L,wrapper,track,album,source);
        ambiguous.identified(104L,"123456789");
        ambiguous.completed(104L,true);
        ambiguous.begin(105L);
        ambiguous.pending(105L,nextWrapper,track,nextAlbum,source);
        ambiguous.identified(105L,"123456789");
        ambiguous.completed(105L,true);
        verify("MULTIPLE_SUCCESSFUL_SETTERS_FOR_SOURCE".equals(
            ambiguous.inspectSuccessfulSetterForSourceReadOnly(
                wrapper,track,album,source).status),
            "a1511_duplicate_live_source_frames_fail_closed");
    }

    private static void testA1341FileInfoSourceReasonLabelsStayReadOnly() {
        Object wrapper=new Object(), track=new Object(), source=new Object(),
            realAlbum=new Object();
        NativeSourceBatchTrace token=new NativeSourceBatchTrace();
        token.begin(201L);
        token.pending(201L,wrapper,track,wrapper,source);
        token.identified(201L,"132465315");
        token.completed(201L,true);
        verify("MATCH_CURRENT_SOURCE_ISSUER_ID".equals(
            token.classifyCurrentSourceIssuerRelation("132465315")),
            "a1341_exact_current_source_id_relation");
        verify("OTHER_SOURCE_ISSUER_ID".equals(
            token.classifyCurrentSourceIssuerRelation("132465316")),
            "a1341_sibling_request_not_selected_source");
        String before=export(token);
        verify("CURRENT_SETTER_WRAPPER_TOKEN_NOT_ALBUM".equals(
            token.classifyExactIssuerForCurrentOriginalSource(
                wrapper,track,realAlbum,source,"132465315")),
            "a1341_token_setter_and_independent_album_have_distinct_identity");
        verify(before.equals(export(token)),
            "a1341_diagnostic_does_not_promote_or_change_source_frame");
    }

    public static void main(String[] args) {
        testA1511HistoricalCurrentPeriodSourceSetterLookup();
        testA1341FileInfoSourceReasonLabelsStayReadOnly();
        testB94FirstOpenAttemptIsCorrelatedWithoutStagePromotion();
        testLateIssuerMustMatchCurrentOriginalSourceAndCannotPromoteGrant();
        testUnlistedPublisherIdConflictIsNotSameTargetBoolean();
        testNoPublisherIdStillReportsUnverifiedChain();
        testPreSetterFactoryIsKeptWithoutGuessing();
        testOneExactTarget();
        testNoOtherSongReported();
        testWrongSourceAndWrongAlbumCannotPromote();
        testRepeatedSelectionSharedTrackAmbiguous();
        testRejectedSelectionNeverBecomesSuccessful();
        testNoStagePromotedByForeignTrack();
        testCurrentCreatorDoesNotPromoteRenderer();
        testCurrentCreatorAmbiguityAndMismatch();
        testSourceContractJoinsOnlyExactBuilderAndSelectedChild();
        testRangeObservationsAndWarmTimingAreOriginalOnly();
        testIndependentConstructorLedger();
        testConstructorWrapperConflictAndBuilderOrder();
        testConstructorLedgerBoundedAndReferenceOnly();
        testCtorProvenanceAcrossSelectedSource();
        testCtorUnresolvedAndSourceMismatch();
        testPrepareToFirstOpenCoarseMonotonicBuckets();
        testLateBuilderDoesNotRetroactivelyPromoteS02();
        testMissingCreatorFlowReasonCategories();
        testFirstOpenToFirstPositiveReadCoarseAndStrict();
        testCtorChildBirthBundleKeepsUnprovenStagesMissing();
        testRepeatedTargetEpochsPreserveUnattributedScopedBirth();
        testDistinctSourceEpochsAreNotCollapsed();
        testB65SetterSnapshotAndOriginalChildEpoch();
        testB66UniqueSourceCapturesParallelEventsButNeverPromotesStages();
        testB66SharedSourceFailsClosed();
        testB66UnattestedAlbumAndPresettedFactory();
        testB70PreSetterRequiresExactAlbumTuple();
        testB67ExpiredPriorDoesNotMaskLiveSelectedSource();
        testB67ChildBeforeCreatorAndDuplicatedSourceRemainDistinct();
        testB67NoSourceNoMatchingEpochAndNoStaleReplay();
        testB68SourceChildBirthAndFirstReadAfterOldEpochGC();
        testB68PendingReadInvalidationNeverCreditsOldOpen();
        testB69FactoryBeforeChildThenExactOriginalOpen();
        testB69ChildBeforeFactoryAndLateBuilderNotPromoted();
        testB69WrongDescriptorAndDuplicatedSourceFailClosed();
        testB70ExactTrackSourceAlbumSelectsOnlyMatchingEpoch();
        testB70LostCompetingAlbumFailsClosed();
        testB70RepeatedExactTupleRemainsAmbiguous();
        testB70FactoryEntryChildReturnOrder();
        testB70CompleteConstructorDescriptorOpenReadRendererChain();
        testB81CurrentCreatorUsesExactCurrentTargetSourceBatch();
        testB71ExactChildBirthBridgesMissingConstructorTrackAlbum();
        testB71SourceTupleHelperRejectsAmbiguousAndWrongEpochs();
        testB73ExactSetterAlbumBridgeRequiresSelectedChildAndSetterTuple();
        testB73ObserverCarriesExactSetterWrapper();
        testCurrentMode0SetterEpochCannotBeReusedAfterNextBegins();
        testCurrentIndependentAlbumFromOriginalWrapperToken();
        testOriginalMode0TokenAlbumProbeRejectsPrefetchSibling();
        testB70WrongConstructorAlbumAndDescriptorFailClosed();
        testB70S08RejectsWrongFactoryChronology();
        testB70S08NeedsNestedFactoryAndPositiveRead();
        testB82DirectChildFactoryDescriptorChainWithoutBuilderReturn();
        testA1513IdBHistoricalFactoryChainDoesNotNeedLatestOrSetterId();
        testA1518DistinctCtorWrapperWithExactDescriptorSourceChain();
        testA1522IdbExactSourceParentDistinctFromChildCallItem();
        System.out.println("BETA97_EXACT_PAIR_PARENT_UID_SOURCE_SCOPED_PASS");
    }
}
