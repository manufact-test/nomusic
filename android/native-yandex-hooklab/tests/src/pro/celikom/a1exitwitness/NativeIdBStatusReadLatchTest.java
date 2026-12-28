package pro.celikom.a1exitwitness;

public final class NativeIdBStatusReadLatchTest {
    private static void check(boolean value,String reason) {
        if(!value)throw new AssertionError(reason);
    }
    private static Object[] owner(Object holder,Object source,Object wrapper,
            Object track,Object album,long setterEpoch) {
        return new Object[]{"MATCH",source,wrapper,track,album,
            Long.valueOf(setterEpoch),new Object(),holder};
    }
    public static void main(String[] args) {
        NativeIdBStatusReadLatch latch=new NativeIdBStatusReadLatch();
        Object song=new Object(),holder=new Object(),source=new Object(),
            wrapper=new Object(),track=new Object(),album=new Object();
        Object[] live=owner(holder,source,wrapper,track,album,3L);
        latch.record("1944608",song,7L,2L,3L,live);
        check("1944608".equals(latch.currentId(song,7L,2L,live)),
            "exact same song/account/live source must be readable");
        check(latch.currentId(new Object(),7L,2L,live)==null,
            "different song object cannot inherit old status");
        check(latch.currentId(song,8L,2L,live)==null,
            "revision change must invalidate status");
        check(latch.currentId(song,7L,3L,live)==null,
            "owner epoch change must invalidate status");
        check(latch.currentId(song,7L,2L,owner(new Object(),source,wrapper,track,album,3L))==null,
            "holder switch cannot inherit status");
        check(latch.currentId(song,7L,2L,owner(holder,new Object(),wrapper,track,album,3L))==null,
            "source switch cannot inherit status");
        check(latch.currentId(song,7L,2L,owner(holder,source,wrapper,track,album,4L))==null,
            "setter generation switch cannot inherit status");
        check(latch.currentId(song,7L,2L,owner(holder,source,new Object(),track,album,3L))==null,
            "wrapper switch cannot inherit status");
        latch.record("0",song,7L,2L,3L,live);
        check("1944608".equals(latch.currentId(song,7L,2L,live)),
            "invalid candidate cannot overwrite exact evidence");
        Object nextSong=new Object(),nextHolder=new Object(),nextSource=new Object();
        Object[] next=owner(nextHolder,nextSource,new Object(),new Object(),new Object(),4L);
        latch.record("25516994",nextSong,8L,2L,4L,next);
        check(latch.currentId(song,7L,2L,live)==null,
            "new exact song replaces old song's read-only witness");
        check("25516994".equals(latch.currentId(nextSong,8L,2L,next)),
            "next exact song remains addressable");
        sourceFirstRaceAndSafeReassociation();
        missingSelectedMediaItemReferenceDoesNotLoseExactReadProof();
        boundedThirtyTransitionSummaryHasNoRawIdentifiers();
        statusProofWithoutNeverPublishedFileInfoJoin();
        fastThreeSourceTransitionsNeverCrossJoin();
        unprovedFirstSourceCannotBindNextExactSourceToOldSession();
        lateFirstSourceCannotCaptureAfterOwnerChanged();
        lateSelectedSourceAndAlbumIssuerCannotBorrowSession();
        activeOriginalSourceReadWithoutIssuerOrMediaItem();
        System.out.println("A1_582_STATUS_READ_LATCH_PASS");
    }
    /**
     * A1-583: the source of B is exact while MediaSession still displays A.
     * Status proof must wait for an independent publisher-to-session join.
     */
    private static void sourceFirstRaceAndSafeReassociation() {
        NativeIdBStatusReadLatch latch=new NativeIdBStatusReadLatch();
        Object oldSong=new Object(),newSong=new Object();
        Object holderA=new Object(),sourceA=new Object();
        Object holderB=new Object(),sourceB=new Object();
        Object[] a=owner(holderA,sourceA,new Object(),new Object(),new Object(),4L);
        Object[] b=owner(holderB,sourceB,new Object(),new Object(),new Object(),5L);
        Object itemA=new Object(),itemB=new Object();
        latch.capture("1944608",7L,4L,a,itemA);
        check(latch.resolve("1944608",7L,a,itemA)!=null,
            "first song with exact independent publisher join must resolve");
        latch.capture("54161223",7L,5L,b,itemB);
        check(latch.resolve("1944608",7L,b,itemB)==null,
            "B source must not bind to still-displayed A publisher");
        check(latch.resolve("54161223",7L,b,itemB)!=null,
            "B exact source must join B published publisher ID");
        check("54161223".equals(latch.resolve("54161223",7L,b,itemB)),
            "B proof survives a MediaSession revision bump of the SAME source");
        check(latch.resolve(null,7L,b,itemB)==null,
            "missing corroborated publisher ID cannot authorize a fresh GET");
        check("54161223".equals(latch.continuousVerifiedSourceId(7L,b)),
            "temporary read gap retains already VERIFIED same-source identity");
        check(latch.resolve("54161223",7L,a,itemA)==null,
            "prefetched A and active B must not cross-bind");
        check(latch.resolve("54161223",8L,b,itemB)==null,
            "new owner epoch cannot use prior proof");
        check(latch.resolve("54161223",7L,
            owner(holderB,new Object(),b[2],b[3],b[4],5L),itemB)==null,
            "source conflict must reject");
        check(latch.resolve("54161223",7L,b,new Object())==null,
            "selected MediaItem conflict must reject");
        check(latch.resolve("54161223",7L,
            owner(holderB,sourceB,b[2],b[3],b[4],6L),itemB)==null,
            "stale setter generation must reject");

        Object[] c=owner(new Object(),new Object(),new Object(),new Object(),
            new Object(),6L);
        Object itemC=new Object();
        latch.capture("144547120",7L,6L,c,itemC);
        check(latch.resolve("54161223",7L,c,itemC)==null,
            "VATA exact source cannot be assigned to Biksa snapshot");
        check("144547120".equals(latch.resolve("144547120",7L,c,itemC)),
            "VATA must become available on its independent exact join");
        Object[] d=owner(new Object(),new Object(),new Object(),new Object(),
            new Object(),7L);
        Object itemD=new Object();
        latch.capture("148802604",7L,7L,d,itemD);
        check(latch.resolve("144547120",7L,d,itemD)==null,
            "next source cannot inherit VATA displayed publisher");
        check("148802604".equals(latch.resolve("148802604",7L,d,itemD)),
            "third source becomes queryable when joined");
        Object[] againA=owner(new Object(),new Object(),new Object(),
            new Object(),new Object(),8L);
        Object againItemA=new Object();
        latch.capture("1944608",7L,8L,againA,againItemA);
        check("1944608".equals(latch.resolve("1944608",7L,againA,againItemA)),
            "A-B-C-A replay may return to A with a new exact source capture");
    }

    private static void missingSelectedMediaItemReferenceDoesNotLoseExactReadProof() {
        NativeIdBStatusReadLatch latch=new NativeIdBStatusReadLatch();
        Object[] live=owner(new Object(),new Object(),new Object(),
            new Object(),new Object(),22L);
        Object exactItem=new Object();
        check(latch.capture("1944608",7L,22L,live,exactItem),
            "complete exact A1-513 proof captured at renderer read");
        check("1944608".equals(latch.resolve("1944608",7L,live,exactItem)),
            "bound publisher corroborates selected original source");
        try {
            java.lang.reflect.Field field=NativeIdBStatusReadLatch.class
                .getDeclaredField("sourceEvidence");
            field.setAccessible(true);
            java.util.ArrayDeque<?> evidence=(java.util.ArrayDeque<?>)field.get(latch);
            Object head=evidence.peekFirst();
            java.lang.reflect.Field selected=head.getClass().getDeclaredField("item");
            selected.setAccessible(true);
            ((java.lang.ref.WeakReference<?>)selected.get(head)).clear();
        } catch(ReflectiveOperationException error) {
            throw new AssertionError("deterministic selected-item-loss fixture",error);
        }
        check("1944608".equals(latch.resolve("1944608",7L,live,null)),
            "GC/loss of MediaItem cannot erase original-source proof for status GET");
        check(latch.resolve("1944608",7L,live,new Object())==null,
            "a newly visible different MediaItem must still fail closed");
        check("1944608".equals(latch.continuousVerifiedSourceId(7L,live)),
            "same-source verified status remains stable during witness gap");
    }

    private static void boundedThirtyTransitionSummaryHasNoRawIdentifiers() {
        NativeIdBStatusReadLatch latch=new NativeIdBStatusReadLatch();
        Object[] first=owner(new Object(),new Object(),new Object(),
            new Object(),new Object(),1L);
        Object item=new Object();
        check(latch.capture("1944608",7L,1L,first,item),"first capture");
        String initial=latch.consumeCompactTransitionSummary();
        check(initial!=null&&initial.contains("SESSION_JOIN_PENDING"),
            "source-first pending transition is recorded");
        check(initial.contains("ring_count=2"),"one capture gives two events");
        check(!initial.contains("1944608"),"no raw public ID in diagnostic ring");
        check(!latch.capture("1944608",7L,1L,first,item),
            "repeated exact evidence cannot create another wake");
        check(latch.consumeCompactTransitionSummary()==null,
            "no repeated diagnostic for unchanged source");
        check(latch.resolve("54161223",7L,first,null)==null,
            "stale session publisher cannot bind next source");
        String pending=latch.consumeCompactTransitionSummary();
        check(pending!=null&&pending.contains("JOIN_REJECTED_PUBLISHER_MISMATCH"),
            "first rejected session association is distinguished");
        check(latch.resolve("54161223",7L,first,null)==null,
            "repeat rejected session association remains fail closed");
        check(latch.consumeCompactTransitionSummary()==null,
            "repeat rejected GET does not flood the diagnostic");
        check("1944608".equals(latch.resolve("1944608",7L,first,null)),
            "independently proven source and publisher join");
        check(latch.consumeCompactTransitionSummary().contains("SESSION_JOIN_CONFIRMED"),
            "verified session join recorded once");
        for(int i=2;i<=50;i++) {
            Object[] next=owner(new Object(),new Object(),new Object(),
                new Object(),new Object(),i);
            check(latch.capture(String.valueOf(200000000+i),7L,i,next,
                new Object()),"bounded source generation "+i);
        }
        String report=latch.consumeCompactTransitionSummary();
        check(report!=null&&report.contains("ring_count=30"),
            "ring bounded to 30 transitions after many switches");
        check(!report.contains("1944608")&&!report.contains("200000050"),
            "summary must never leak raw original track ID");
    }

    /**
     * A1-584 from HONOR 50 TXT: 19 exact A1-513 source captures, zero
     * publisherTrackId joins, 53 GET skipped. Status GET must not depend
     * on the protected FileInfo/media-session binder, but must fence
     * the source-first B / old-displayed-A race with snapshot transitions.
     */
    private static void statusProofWithoutNeverPublishedFileInfoJoin() {
        NativeIdBStatusReadLatch latch=new NativeIdBStatusReadLatch();
        Object snapshotA=new Object(),snapshotB=new Object(),snapshotC=new Object();
        Object[] a=owner(new Object(),new Object(),new Object(),
            new Object(),new Object(),3L);
        Object[] b=owner(new Object(),new Object(),new Object(),
            new Object(),new Object(),4L);
        Object itemA=new Object(),itemB=new Object();
        check(latch.captureForStatus("1944608",1L,3L,a,itemA,snapshotA,7L),
            "exact first current Source A is captured with live snapshot");
        check("1944608".equals(latch.resolveCurrentStatusId(
            snapshotA,7L,1L,a,null)),
            "A's exact current source allows read-only GET with no publisherTrackId");
        check(latch.captureForStatus("54161223",1L,4L,b,itemB,snapshotA,7L),
            "next source B can be captured before MediaSession updates");
        check(latch.resolveCurrentStatusId(snapshotA,7L,1L,b,null)==null,
            "B must NOT bind to still-displayed A even though B source is current");
        check(latch.resolveCurrentStatusId(snapshotB,8L,1L,b,"1944608")==null,
            "a contradictory separately bound publisher ID rejects B");
        check("54161223".equals(latch.resolveCurrentStatusId(
            snapshotB,8L,1L,b,null)),
            "new snapshot + exact source B authorizes status-only GET");
        check(latch.resolveCurrentStatusId(snapshotA,7L,1L,b,null)==null,
            "stale A snapshot never receives B ID");
        check(latch.resolveCurrentStatusId(snapshotB,8L,2L,b,null)==null,
            "account/owner epoch switch fails closed");
        check(latch.resolveCurrentStatusId(snapshotB,8L,1L,
            owner(b[7],new Object(),b[2],b[3],b[4],4L),null)==null,
            "different original source invalidates status");
        check(latch.resolveCurrentStatusId(snapshotB,8L,1L,
            owner(b[7],b[1],b[2],b[3],b[4],5L),null)==null,
            "different setter epoch invalidates status");
        Object[] backA=owner(new Object(),new Object(),new Object(),
            new Object(),new Object(),5L);
        check(latch.captureForStatus("1944608",1L,5L,backA,new Object(),snapshotB,8L),
            "A->B->A new source generation captured while B still displayed");
        check(latch.resolveCurrentStatusId(snapshotB,8L,1L,backA,null)==null,
            "A->B->A must not display A against B");
        check("1944608".equals(latch.resolveCurrentStatusId(
            snapshotC,9L,1L,backA,null)),
            "A->B->A becomes available on real MediaSession revision advance");

        NativeIdBStatusReadLatch synced=new NativeIdBStatusReadLatch();
        Object[] direct=owner(new Object(),new Object(),new Object(),
            new Object(),new Object(),11L);
        check(synced.captureForStatus("1944608",3L,11L,direct,new Object(),snapshotC,13L),
            "metadata-first current source capture");
        check("1944608".equals(synced.resolveCurrentStatusId(
            snapshotC,13L,3L,direct,null)),
            "metadata-first source works without waiting for another revision");
        check(synced.resolveCurrentStatusId(snapshotC,12L,3L,direct,null)==null,
            "older MediaSession revision cannot receive proof");
        check(synced.resolveCurrentStatusId(snapshotC,13L,3L,direct,"999999")==null,
            "conflicting exact publisher never overridden");

        NativeIdBStatusReadLatch sameId=new NativeIdBStatusReadLatch();
        Object[] old=owner(new Object(),new Object(),new Object(),
            new Object(),new Object(),20L);
        Object[] seek=owner(new Object(),new Object(),new Object(),
            new Object(),new Object(),21L);
        check(sameId.captureForStatus("1944608",5L,20L,old,new Object(),snapshotA,30L),
            "first seek source");
        check(sameId.captureForStatus("1944608",5L,21L,seek,new Object(),snapshotA,30L),
            "same track new exact source after seek");
        check("1944608".equals(sameId.resolveCurrentStatusId(
            snapshotA,30L,5L,seek,null)),
            "same exact ID-B can survive a source refresh on the same song");
    }

    private static void fastThreeSourceTransitionsNeverCrossJoin() {
        NativeIdBStatusReadLatch latch=new NativeIdBStatusReadLatch();
        Object metadataA=new Object(),metadataB=new Object(),metadataC=new Object();
        Object[] a=owner(new Object(),new Object(),new Object(),new Object(),new Object(),4L);
        Object[] b=owner(new Object(),new Object(),new Object(),new Object(),new Object(),5L);
        Object[] c=owner(new Object(),new Object(),new Object(),new Object(),new Object(),6L);
        check(latch.captureForStatus("1944608",1L,4L,a,new Object(),metadataA,10L),
            "A first capture");
        check("1944608".equals(latch.resolveCurrentStatusId(
            metadataA,10L,1L,a,null)),"A join");
        check(latch.captureForStatus("54161223",1L,5L,b,new Object(),metadataA,10L),
            "B original Source appears while session A displays");
        check(latch.captureForStatus("144547120",1L,6L,c,new Object(),metadataA,10L),
            "C original Source appears while session STILL A displays");
        check(latch.resolveCurrentStatusId(metadataA,10L,1L,c,null)==null,
            "C cannot appear as A");
        check(latch.resolveCurrentStatusId(metadataB,11L,1L,c,null)==null,
            "C cannot consume B's delayed session metadata");
        check("144547120".equals(latch.resolveCurrentStatusId(
            metadataC,12L,1L,c,null)),
            "C exact current Source can resolve after two session revisions");

        NativeIdBStatusReadLatch afterB=new NativeIdBStatusReadLatch();
        Object[] a2=owner(new Object(),new Object(),new Object(),new Object(),new Object(),7L);
        Object[] b2=owner(new Object(),new Object(),new Object(),new Object(),new Object(),8L);
        Object[] c2=owner(new Object(),new Object(),new Object(),new Object(),new Object(),9L);
        check(afterB.captureForStatus("1944608",3L,7L,a2,new Object(),metadataA,20L),
            "second timeline A capture");
        check("1944608".equals(afterB.resolveCurrentStatusId(
            metadataA,20L,3L,a2,null)),"second timeline A join");
        check(afterB.captureForStatus("54161223",3L,8L,b2,new Object(),metadataA,20L),
            "B source first");
        check(afterB.captureForStatus("144547120",3L,9L,c2,new Object(),metadataB,21L),
            "C source after B session changed but B proof not verified");
        check(afterB.resolveCurrentStatusId(metadataB,21L,3L,c2,null)==null,
            "C cannot inherit B snapshot while B status was never joined");
        check("144547120".equals(afterB.resolveCurrentStatusId(
            metadataC,22L,3L,c2,null)),"C joins proper advanced session");
    }

    /** First played A has no A1-513 exact proof; B is the first captured ID-B. */
    private static void unprovedFirstSourceCannotBindNextExactSourceToOldSession() {
        Object snapshotA=new Object(),snapshotB=new Object(),snapshotC=new Object();
        NativeIdBStatusReadLatch latch=new NativeIdBStatusReadLatch();
        Object[] a=owner(new Object(),new Object(),new Object(),
            new Object(),new Object(),1L);
        Object[] b=owner(new Object(),new Object(),new Object(),
            new Object(),new Object(),2L);
        check(latch.observeSourceGeneration(9L,1L,a,snapshotA,1L),
            "first renderer Source is seen without selected MediaItem");
        check(latch.observeSourceGeneration(9L,2L,b,snapshotA,1L),
            "second original Source arrives while MediaSession still displays A");
        check(latch.captureForStatus("51039981",9L,2L,b,new Object(),snapshotA,1L),
            "B has independent exact A1-513 proof");
        check(latch.resolveCurrentStatusId(snapshotA,1L,9L,b,null)==null,
            "B must NEVER consume A's old metadata when A had no captured proof");
        check("51039981".equals(latch.resolveCurrentStatusId(
            snapshotB,2L,9L,b,null)),
            "B becomes readable after the real MediaSession revision advance");

        NativeIdBStatusReadLatch multi=new NativeIdBStatusReadLatch();
        Object[] c=owner(new Object(),new Object(),new Object(),
            new Object(),new Object(),3L);
        check(multi.observeSourceGeneration(9L,1L,a,snapshotA,1L),
            "unproved A seen");
        check(multi.observeSourceGeneration(9L,2L,b,snapshotA,1L),
            "unproved B seen");
        check(multi.observeSourceGeneration(9L,3L,c,snapshotA,1L),
            "exact C source after two unseen metadata transitions");
        check(multi.captureForStatus("144547120",9L,3L,c,
            new Object(),snapshotA,1L),"exact C captured");
        check(multi.resolveCurrentStatusId(snapshotA,1L,9L,c,null)==null,
            "C cannot bind to A");
        check(multi.resolveCurrentStatusId(snapshotB,2L,9L,c,null)==null,
            "C cannot bind to B");
        check("144547120".equals(multi.resolveCurrentStatusId(
            snapshotC,3L,9L,c,null)),"C requires two independent advances");

        NativeIdBStatusReadLatch cold=new NativeIdBStatusReadLatch();
        check(cold.observeSourceGeneration(9L,1L,a,snapshotA,1L),
            "first source observed");
        check(cold.captureForStatus("1944608",9L,1L,a,
            new Object(),snapshotA,1L),"first exact source captured");
        check("1944608".equals(cold.resolveCurrentStatusId(
            snapshotA,1L,9L,a,null)),
            "first genuine source must not wait for a fake extra revision");
        check(cold.resolveCurrentStatusId(snapshotA,1L,10L,a,null)==null,
            "account epoch invalidates source observations and proof");
    }
    private static void lateFirstSourceCannotCaptureAfterOwnerChanged() {
        NativeIdBStatusReadLatch latch=new NativeIdBStatusReadLatch();
        Object firstSource=new Object(),nextSource=new Object();
        Object[] a=owner(new Object(),firstSource,new Object(),
            new Object(),new Object(),1L);
        Object[] b=owner(new Object(),nextSource,new Object(),
            new Object(),new Object(),2L);
        Object sessionA=new Object(),sessionB=new Object();
        check(latch.observeSourceGeneration(1L,1L,a,sessionA,1L),
            "first positive audio read records original source without proof");
        check(latch.observeSourceGeneration(1L,2L,b,sessionA,1L),
            "next source observed while old session displayed");
        // Even a now-exact signed ID from old A cannot bind the NEW B owner.
        check(latch.resolveCurrentStatusId(sessionA,1L,1L,b,null)==null,
            "old signed read never authorizes B GET");
        check(latch.captureForStatus("27323620",1L,2L,b,
            new Object(),sessionA,1L),"B has its own exact media item");
        check(latch.resolveCurrentStatusId(sessionA,1L,1L,b,null)==null,
            "B rejects first song MediaSession");
        check("27323620".equals(latch.resolveCurrentStatusId(
            sessionB,2L,1L,b,null)),
            "B first GET allowed only after its own revision advances");
        check(latch.resolveCurrentStatusId(sessionB,2L,2L,b,null)==null,
            "switching account epoch invalidates even verified status");
    }
    /**
     * A1-589: an initially unproved selected child is not a blank permission
     * to bind some other Source. Album issuer absence is likewise no capture.
     * Only the eventual independent exact proof creates a status identity.
     */

    /**
     * A1-591: first track and seek do NOT require selected MediaItem or
     * issuer for a read-only server status. A real A->B->C or album switch
     * still must wait for the corresponding ID-A MediaSession revision.
     */
    private static void activeOriginalSourceReadWithoutIssuerOrMediaItem() {
        NativeIdBStatusReadLatch latch=new NativeIdBStatusReadLatch();
        Object snapshotA=new Object(),snapshotB=new Object(),snapshotC=new Object();
        Object[] a=owner(new Object(),new Object(),new Object(),
            new Object(),new Object(),1L);
        Object[] seek=owner(new Object(),new Object(),new Object(),
            new Object(),new Object(),2L);
        Object[] b=owner(new Object(),new Object(),new Object(),
            new Object(),new Object(),3L);
        Object[] c=owner(new Object(),new Object(),new Object(),
            new Object(),new Object(),4L);
        check(latch.observeSourceGeneration(5L,1L,a,snapshotA,10L,"1944608"),
            "first actual original Source observed, without selected item");
        check("1944608".equals(latch.resolveActiveOriginalSourceStatusIdB(
            "1944608",5L,1L,a,snapshotA,10L)),
            "first song ID-B is readable from the current Source without issuer");
        check(latch.observeSourceGeneration(5L,2L,seek,snapshotA,10L,"1944608"),
            "seek re-prepares a second Source for SAME song");
        check("1944608".equals(latch.resolveActiveOriginalSourceStatusIdB(
            "1944608",5L,2L,seek,snapshotA,10L)),
            "seek keeps same ID-B rather than making button disappear");
        check(latch.observeSourceGeneration(5L,3L,b,snapshotA,10L,"54161223"),
            "next song Source can arrive before MediaSession updates");
        check(latch.resolveActiveOriginalSourceStatusIdB(
            "54161223",5L,3L,b,snapshotA,10L)==null,
            "B must not steal A status while ID-A still displays A");
        check("54161223".equals(latch.resolveActiveOriginalSourceStatusIdB(
            "54161223",5L,3L,b,snapshotB,11L)),
            "B status appears as soon as ID-A reports the actual next revision");
        check(latch.observeSourceGeneration(5L,4L,c,snapshotB,11L,"6738271"),
            "album's Source observed before current ID-A MediaSession advances");
        check(latch.resolveActiveOriginalSourceStatusIdB(
            "6738271",5L,4L,c,snapshotB,11L)==null,
            "album may not inherit My Wave status");
        check("6738271".equals(latch.resolveActiveOriginalSourceStatusIdB(
            "6738271",5L,4L,c,snapshotC,12L)),
            "album status works with current Source and ID-A without issuer");
        check(latch.resolveActiveOriginalSourceStatusIdB(
            "54161223",5L,3L,b,snapshotC,12L)==null,
            "old wave Source cannot overwrite album status");
        check("6738271".equals(latch.resolveActiveOriginalSourceStatusIdB(
            "6738271",6L,4L,c,snapshotC,12L)),
            "account epoch starts a fresh read-only lookup of the SAME live source; HTTP scope remains independent");
        check(latch.resolveActiveOriginalSourceStatusIdB(
            "0",5L,4L,c,snapshotC,12L)==null,
            "invalid ID-B is not queried");
        check(latch.resolveActiveOriginalSourceStatusIdB(
            "6738271",5L,4L,owner(new Object(),c[1],c[2],c[3],c[4],5L),
            snapshotC,12L)==null,
            "setter epoch cannot disagree with current owner");
        NativeIdBStatusReadLatch multi=new NativeIdBStatusReadLatch();
        check(multi.observeSourceGeneration(8L,1L,a,snapshotA,20L,"1944608"),
            "three-song observation A");
        check(multi.observeSourceGeneration(8L,2L,b,snapshotA,20L,"54161223"),
            "three-song observation B before metadata");
        check(multi.observeSourceGeneration(8L,3L,c,snapshotA,20L,"6738271"),
            "three-song observation C before metadata");
        check(multi.resolveActiveOriginalSourceStatusIdB(
            "6738271",8L,3L,c,snapshotB,21L)==null,
            "C cannot consume B metadata even when no earlier ID-B was resolved");
        check("6738271".equals(multi.resolveActiveOriginalSourceStatusIdB(
            "6738271",8L,3L,c,snapshotC,22L)),
            "C joins its own revision only");
        NativeIdBStatusReadLatch afterLostCallback=new NativeIdBStatusReadLatch();
        check("1944608".equals(afterLostCallback.resolveActiveOriginalSourceStatusIdB(
            "1944608",2L,1L,a,snapshotA,1L)),
            "cold start can recover direct live owner when first observer was missed");
        check(afterLostCallback.resolveActiveOriginalSourceStatusIdB(
            "54161223",2L,2L,b,snapshotA,1L)==null,
            "even missed first observer cannot replace ID-B within one snapshot");
        NativeIdBStatusReadLatch unjoinedSeek=new NativeIdBStatusReadLatch();
        check(unjoinedSeek.observeSourceGeneration(2L,1L,a,snapshotA,1L,"1944608"),
            "first active source observed");
        check(unjoinedSeek.observeSourceGeneration(2L,2L,seek,snapshotA,1L,"1944608"),
            "same creator after seek remains on same ID-A snapshot");
        check("1944608".equals(unjoinedSeek.resolveActiveOriginalSourceStatusIdB(
            "1944608",2L,2L,seek,snapshotA,1L)),
            "missed first status GET no longer blocks same-track seek");
    }

    private static void lateSelectedSourceAndAlbumIssuerCannotBorrowSession() {
        NativeIdBStatusReadLatch latch=new NativeIdBStatusReadLatch();
        Object songA=new Object(),songB=new Object(),songAlbum=new Object();
        Object[] sourceA=owner(new Object(),new Object(),new Object(),
            new Object(),new Object(),1L);
        Object[] sourceB=owner(new Object(),new Object(),new Object(),
            new Object(),new Object(),2L);
        Object[] album=owner(new Object(),new Object(),new Object(),
            new Object(),new Object(),17L);
        check(latch.observeSourceGeneration(5L,1L,sourceA,songA,31L),
            "first positive source observed before selected child");
        check(latch.resolveCurrentStatusId(songA,31L,5L,sourceA,null)==null,
            "positive audio alone cannot create ID-B status");
        check(latch.captureForStatus("1944608",5L,1L,sourceA,
            new Object(),songA,31L),"late exact A1-513 selected proof captured");
        check("1944608".equals(latch.resolveCurrentStatusId(
            songA,31L,5L,sourceA,null)),"same live first source recovers");
        check(latch.observeSourceGeneration(5L,2L,sourceB,songA,31L),
            "new original source before MediaSession leaves first");
        check(latch.resolveCurrentStatusId(songA,31L,5L,sourceB,null)==null,
            "B may not consume A status");
        check(latch.captureForStatus("54161223",5L,2L,sourceB,
            new Object(),songA,31L),"B has its own selected proof");
        check(latch.resolveCurrentStatusId(songA,31L,5L,sourceB,null)==null,
            "old A MediaSession remains fenced");
        check("54161223".equals(latch.resolveCurrentStatusId(
            songB,32L,5L,sourceB,null)),"B joins only when its session advances");
        check(latch.observeSourceGeneration(5L,17L,album,songB,32L),
            "album original Source observed with no exact issuer/selected proof");
        check(latch.resolveCurrentStatusId(songB,32L,5L,album,null)==null,
            "unscoped issuer or a missing selected proof never authorizes GET");
        check(latch.captureForStatus("6738271",5L,17L,album,
            new Object(),songB,32L),"album later exact proof captured");
        check(latch.resolveCurrentStatusId(songB,32L,5L,album,null)==null,
            "album cannot inherit wave session");
        check("6738271".equals(latch.resolveCurrentStatusId(
            songAlbum,33L,5L,album,null)),"album status waits for its own revision");
        check(latch.resolveCurrentStatusId(songAlbum,33L,5L,sourceB,null)==null,
            "old wave Source does not receive album proof");
        check(latch.resolveCurrentStatusId(songAlbum,33L,6L,album,null)==null,
            "owner epoch still invalidates recovered status");
    }
}
