package pro.celikom.a1exitwitness;

import pro.celikom.yandex.nativehooklab.NativeGrantContract;
import pro.celikom.yandex.nativehooklab.NativeSourceGate;

/** The original Exo factory may create a DataSource after MediaPeriod.prepare. */
public final class NativeDeferredExoArmTest {
    static void check(boolean ok,String message) {
        if(!ok)throw new AssertionError(message);
    }
    public static void main(String[] args) throws java.io.IOException {
        final long unix=1795160000000L;
        final String trackId="42884423",albumId="77",edition="studio-edition-v1";
        final long expires=(unix/1000+300)*1000;
        final String audio="https://audio.example/api/v1/audio/42?token="
            +"aaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaaa"
            +"&expires="+expires/1000+"&sid=8";
        NativeGrantContract.Grant grant=new NativeGrantContract.Grant(
            trackId,albumId,edition,180000,2,true,true,audio,expires,"audio/mpeg");
        NativeSourceGate.Candidate candidate=new NativeSourceGate.Candidate(
            trackId,albumId,edition,true,true,true,true,true,true);
        NativeExoAlternateByteRoute route=new NativeExoAlternateByteRoute(
            (url,mime)->new NativeExoAlternateByteRoute.Cursor() {
                public long open(long start){return 16-start;}
                public int read(byte[] b,int off,int len){if(len==0)return 0;b[off]=1;return 1;}
                public void close(){}
            });
        NativeEarlySourceLifecycleBridge bridge=
            new NativeEarlySourceLifecycleBridge(()->1000L,route,()->unix);
        Object track=new Object(),album=new Object(),source=new Object();
        Object period=new Object(),actualDataSource=new Object();
        bridge.startForAuthenticatedOwner();
        bridge.invalidated(1);
        bridge.pending(1,track,album,source);
        bridge.originalPublisherTrackIdCandidate(1,trackId);
        bridge.completed(1,true);
        check(bridge.onCertifiedOriginalSourceWithDuration(
            1,track,album,source,trackId,albumId,edition,180000),
            "ORIGINAL_MODEL_RECEIPT_CERTIFIED");
        check(bridge.offerAuthenticatedApprovedAudio(1,track,album,source,
            candidate,grant,"https://audio.example",180000),
            "AUTHORIZED_GRANT_READY_BEFORE_ORIGINAL_PREPARE");
        bridge.beforeOriginalPeriodPrepare(1,track,album,source,period,null);
        check(bridge.chosenSource()==NativeSourceGate.Choice.ORIGINAL,
            "DEFERRED_NOT_YET_AUDIBLE");
        check(!bridge.armDeferredOriginalDataSource(1,track,album,new Object(),
            new Object()),"DIFFERENT_ORIGINAL_SOURCE_REJECTED");
        check(!bridge.armDeferredOriginalDataSource(0,track,album,source,
            new Object()),"OLD_GENERATION_REJECTED");
        check(bridge.armDeferredOriginalDataSource(1,track,album,source,
            actualDataSource),"SAME_FRESH_FACTORY_SOURCE_ARMED");
        check(route.isArmed(actualDataSource),"ORIGINAL_EXO_DATASOURCE_ARMED");
        check(bridge.chosenSource()==NativeSourceGate.Choice.ALTERNATE,
            "ONLY_ACTUAL_ROUTE_CAN_REPORT_ALTERNATE");
        check(bridge.observeArmedPeriodRead(period,source)==0,
            "ARM_ALONE_IS_NOT_READ_WITNESS");
        check(route.openIfApproved(actualDataSource,0)!=null
            && route.readIfApproved(actualDataSource,new byte[1],0,1)==1,
            "OWN_FIXTURE_ACTUAL_POSITIVE_READ");
        check(bridge.observeArmedPeriodRead(period,source)==1,"EXACT_ARM_PERIOD_AND_SOURCE");
        check(bridge.observeArmedPeriodRead(new Object(),source)==2,"SAME_SOURCE_DIFFERENT_PERIOD");
        check(bridge.observeArmedPeriodRead(period,new Object())==3,"SAME_PERIOD_DIFFERENT_SOURCE");
        check(bridge.observeArmedPeriodRead(new Object(),new Object())==4,"UNRELATED_PERIOD_AND_SOURCE");
        check(!bridge.armDeferredOriginalDataSource(1,track,album,source,
            new Object()),"NO_SECOND_SOURCE_FROM_SAME_PREPARE");
        bridge.invalidated(2);
        check(!route.isArmed(actualDataSource),"NEXT_RETIRES_ARMED_SOURCE");
        check(bridge.chosenSource()==NativeSourceGate.Choice.ORIGINAL,
            "NEXT_CANNOT_KEEP_OLD_ALTERNATE_STATUS");
        check(bridge.observeArmedPeriodRead(period,source)==1,
            "HISTORICAL_READ_WITNESS_SURVIVES_SUPERSESSION_WITHOUT_ADMISSION");
        check(!route.isArmed(actualDataSource),"HISTORICAL_WITNESS_NEVER_REARMS");
        route.cancelForNext();
        check(bridge.observeArmedPeriodRead(period,source)==0,"CANCELLED_ROUTE_NOT_READ_WITNESS");

        NativeExoAlternateByteRoute ambiguousRoute=new NativeExoAlternateByteRoute();
        NativeEarlySourceLifecycleBridge ambiguous=new NativeEarlySourceLifecycleBridge(
            ()->1000L,ambiguousRoute,()->unix);
        ambiguous.startForAuthenticatedOwner();
        ambiguous.invalidated(1);
        ambiguous.pending(1,track,album,source);
        ambiguous.originalPublisherTrackIdCandidate(1,trackId);
        ambiguous.completed(1,true);
        check(ambiguous.onCertifiedOriginalSourceWithDuration(
            1,track,album,source,trackId,albumId,edition,180000),
            "AMBIGUOUS_FIXTURE_MODEL_RECEIPT_CERTIFIED");
        check(ambiguous.offerAuthenticatedApprovedAudio(1,track,album,source,
            candidate,grant,"https://audio.example",180000),
            "AMBIGUOUS_FIXTURE_GRANT_PENDING");
        ambiguous.beforeOriginalPeriodPrepare(1,track,album,source,period,null);
        ambiguous.beforeOriginalPeriodPrepare(1,track,album,source,
            new Object(),null);
        check(!ambiguous.armDeferredOriginalDataSource(1,track,album,source,
            new Object()),"SECOND_PERIOD_NEVER_ARMED");
        check(ambiguous.chosenSource()==NativeSourceGate.Choice.ORIGINAL,
            "AMBIGUOUS_PERIOD_CANNOT_CLAIM_AUDIO");

        String ordered=String.join("\n",NativeTrackIdBetaPolicy.orderedDiagnosticSummary());
        check(ordered.indexOf("origin=SETTER_INVALIDATED")>=0
            && ordered.indexOf("origin=SETTER_CONFIRMED")>ordered.indexOf("origin=SETTER_INVALIDATED")
            && ordered.indexOf("origin=DATASOURCE_ARMED")>ordered.indexOf("origin=SETTER_CONFIRMED")
            && ordered.indexOf("origin=LIVE_PERIOD_EXACT")>ordered.indexOf("origin=DATASOURCE_ARMED"),
            "ORDERED_DIAGNOSTIC_PRESERVES_EVENT_ORDER");
        check(ordered.contains("origin=LIVE_PERIOD_OTHER_SAME_SOURCE")
            && ordered.contains("origin=LIVE_PERIOD_OTHER_SOURCE_OTHER")
            && !ordered.contains(trackId) && !ordered.contains(audio),
            "ORDERED_DIAGNOSTIC_IS_ENUM_ONLY");
        for(int i=0;i<240;i++) {
            NativeTrackIdBetaPolicy.mark(NativeTrackIdBetaPolicy.Step.LIVE_PERIOD_EXACT);
            NativeTrackIdBetaPolicy.mark(NativeTrackIdBetaPolicy.Step.LIVE_PERIOD_OTHER_SOURCE_OTHER);
        }
        String[] bounded=NativeTrackIdBetaPolicy.orderedDiagnosticSummary();
        check(bounded.length==193 && !bounded[0].contains("error=0;"),
            "ORDERED_DIAGNOSTIC_BOUNDED_WITH_DROPPED_COUNT");
        // BETA57 contract: owner-enabled diagnostic does not authorize either
        // encoded alternate, deferred arm or late PCM even with a valid grant.
        NativeExoAlternateByteRoute readOnlyRoute=new NativeExoAlternateByteRoute();
        NativeEarlySourceLifecycleBridge diagnostic=
            new NativeEarlySourceLifecycleBridge(()->1000L,readOnlyRoute,()->unix);
        diagnostic.enableSourceBatchReadOnly();
        diagnostic.startForAuthenticatedOwner();
        diagnostic.invalidated(77);
        diagnostic.pending(77,track,album,source);
        diagnostic.originalPublisherTrackIdCandidate(77,trackId);
        diagnostic.completed(77,true);
        check(diagnostic.onSourceBoundPublisherFileInfo(77,track,album,source,
            trackId,albumId,edition),"DIAG_CANNOT_CORRUPT_ORIGINAL_IDENTITY");
        check(!diagnostic.offerAuthenticatedApprovedAudio(77,track,album,source,
            candidate,grant,"https://audio.example",180000),
            "DIAG_CERTIFIED_GRANT_REJECTED");
        check(!diagnostic.offerLimitedBetaSignedAudio(77,track,album,source,
            trackId,grant,"https://audio.example"),
            "DIAG_LEGACY_GRANT_REJECTED");
        diagnostic.beforeOriginalPeriodPrepare(77,track,album,source,
            new Object(),actualDataSource);
        check(diagnostic.chosenSource()==NativeSourceGate.Choice.ORIGINAL,
            "DIAG_ALWAYS_ONE_ORIGINAL_EXO_SOURCE");
        check(!diagnostic.armDeferredOriginalDataSource(77,track,album,source,
            actualDataSource),"DIAG_CANNOT_ARM_ENCODED_SWAP");
        check(!readOnlyRoute.isArmed(actualDataSource),
            "DIAG_NO_ENCODED_ALTERNATE_ROUTE");
        check(diagnostic.approvedOwnerPcmGeneration()<0,
            "DIAG_NO_PCM_REPLACEMENT_PERMISSION");
        check(String.join("\n",diagnostic.exportLines()).contains(
            "SOURCE_BATCH_READ_ONLY;error=ONE"),
            "DIAG_READONLY_FLAG_EXPORTED");

        System.out.println("NATIVE_DEFERRED_EXO_AFTER_PREPARE_EXACT_SOURCE_PASS");
    }
}
