package pro.celikom.a1exitwitness;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public final class PublisherFileInfoRevisionJoinTest {
    private static void check(boolean value,String name) {
        if(!value)throw new AssertionError(name);
    }

    private static final class FakeToken {
        final int uid;
        final Object binder;
        FakeToken(int uid,Object binder){this.uid=uid;this.binder=binder;}
        @Override public boolean equals(Object other) {
            if(!(other instanceof FakeToken))return false;
            FakeToken token=(FakeToken)other;
            return uid==token.uid&&binder==token.binder;
        }
        @Override public int hashCode(){return uid*31+System.identityHashCode(binder);}
    }

    private static NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request request(
            Object session,boolean prefetch) {
        return request(session,prefetch,null);
    }

    private static NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request request(
            Object session,boolean prefetch,Object mediaItem) {
        NativeCurrentSong.PublisherFileInfoRevisionCorrelation correlation=
            new NativeCurrentSong.PublisherFileInfoRevisionCorrelation();
        NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request request=
            correlation.recordAndGet("digest","123456",session,7L,11L,13L,
                17L,19L,1000L,prefetch);
        if(mediaItem!=null)
            check(correlation.attachMediaItemWitness(request,mediaItem,7L,23L),
                "exact producer MediaItem witness attaches");
        return request;
    }

    private static PublisherFileInfoRevisionJoin.Context context(
            Object session,Object track,Object wrapper,Object album,Object source,
            Object item,Object period) {
        return new PublisherFileInfoRevisionJoin.Context(session,7L,11L,13L,
            17L,19L,true,true,true,true,true,track,wrapper,album,source,item,23L,period);
    }

    private static PublisherFileInfoRevisionJoin.Candidate candidate(
            Object track,Object wrapper,Object album,Object source,Object item,Object period) {
        return new PublisherFileInfoRevisionJoin.Candidate("123456",track,wrapper,album,
            source,item,23L,period,true,true,true,true,false);
    }

    private static void positiveAndOrderIndependence() {
        Object session=new Object(),track=new Object(),wrapper=new Object(),album=new Object();
        Object source=new Object(),item=new Object(),period=new Object();
        NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request request=request(session,false,item);
        PublisherFileInfoRevisionJoin.Context context=context(
            session,track,wrapper,album,source,item,period);
        PublisherFileInfoRevisionJoin.Candidate candidate=candidate(
            track,wrapper,album,source,item,period);
        check(PublisherFileInfoRevisionJoin.UNAVAILABLE.equals(
            PublisherFileInfoRevisionJoin.evaluate(request,context,Collections.emptyList())),
            "request before WrapperBirth stays unavailable");
        check(PublisherFileInfoRevisionJoin.MATCH.equals(
            PublisherFileInfoRevisionJoin.evaluate(request,context,Arrays.asList(candidate))),
            "same Request joins when exact WrapperBirth arrives");
        NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request later=request(session,false,item);
        check(PublisherFileInfoRevisionJoin.MATCH.equals(
            PublisherFileInfoRevisionJoin.evaluate(later,context,Arrays.asList(candidate))),
            "WrapperBirth before Request joins without time-window matching");
    }

    private static void sessionAndTokenIdentity() {
        Object session=new Object(),otherSession=new Object();
        Object track=new Object(),wrapper=new Object(),album=new Object();
        Object source=new Object(),item=new Object(),period=new Object();
        NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request request=request(session,false);
        PublisherFileInfoRevisionJoin.Context other=context(
            otherSession,track,wrapper,album,source,item,period);
        check(PublisherFileInfoRevisionJoin.DIFFERENT.equals(
            PublisherFileInfoRevisionJoin.evaluate(request,other,Arrays.asList(
                candidate(track,wrapper,album,source,item,period)))),
            "different MediaSession instance rejected");

        Object binderA=new Object(),binderB=new Object();
        check(!PublisherFileInfoRevisionJoin.sameSessionToken(
            new FakeToken(1000,binderA),new FakeToken(1000,binderB)),
            "same UID but different Binder endpoint rejected");
        check(PublisherFileInfoRevisionJoin.sameSessionToken(
            new FakeToken(1000,binderA),new FakeToken(1000,binderA)),
            "Token wrapper reconstructed around same Binder endpoint accepted");
    }

    private static void prefetchAndMissingProofsFailClosed() {
        Object session=new Object(),track=new Object(),wrapper=new Object(),album=new Object();
        Object source=new Object(),item=new Object(),period=new Object();
        PublisherFileInfoRevisionJoin.Candidate candidate=candidate(
            track,wrapper,album,source,item,period);
        check(PublisherFileInfoRevisionJoin.PREFETCH.equals(
            PublisherFileInfoRevisionJoin.evaluate(request(session,true),
                context(session,track,wrapper,album,source,item,period),
                Arrays.asList(candidate))),"proven prefetch rejected");
        PublisherFileInfoRevisionJoin.Context noController=new PublisherFileInfoRevisionJoin.Context(
            session,7L,11L,13L,17L,19L,false,false,true,true,true,
            track,wrapper,album,source,item,23L,period);
        check(PublisherFileInfoRevisionJoin.UNAVAILABLE.equals(
            PublisherFileInfoRevisionJoin.evaluate(request(session,false),noController,
                Arrays.asList(candidate))),"missing controller-token witness unavailable");
        PublisherFileInfoRevisionJoin.Context noMetadata=new PublisherFileInfoRevisionJoin.Context(
            session,7L,11L,13L,17L,19L,true,true,false,true,true,
            track,wrapper,album,source,item,23L,period);
        check(PublisherFileInfoRevisionJoin.UNAVAILABLE.equals(
            PublisherFileInfoRevisionJoin.evaluate(request(session,false),noMetadata,
                Arrays.asList(candidate))),"missing metadata revision proof unavailable");
        PublisherFileInfoRevisionJoin.Context noSource=new PublisherFileInfoRevisionJoin.Context(
            session,7L,11L,13L,17L,19L,true,true,true,false,false,
            track,wrapper,album,source,item,23L,period);
        check(PublisherFileInfoRevisionJoin.UNAVAILABLE.equals(
            PublisherFileInfoRevisionJoin.evaluate(request(session,false),noSource,
                Arrays.asList(candidate))),"prefetchProven=false is not current-source proof");
    }

    private static void everyRevisionMismatchIsStale() {
        Object session=new Object(),track=new Object(),wrapper=new Object(),album=new Object();
        Object source=new Object(),item=new Object(),period=new Object();
        NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request request=request(session,false);
        List<PublisherFileInfoRevisionJoin.Candidate> candidates=Arrays.asList(
            candidate(track,wrapper,album,source,item,period));
        PublisherFileInfoRevisionJoin.Context[] contexts={
            new PublisherFileInfoRevisionJoin.Context(session,8L,11L,13L,17L,19L,true,true,true,true,true,track,wrapper,album,source,item,23L,period),
            new PublisherFileInfoRevisionJoin.Context(session,7L,12L,13L,17L,19L,true,true,true,true,true,track,wrapper,album,source,item,23L,period),
            new PublisherFileInfoRevisionJoin.Context(session,7L,11L,14L,17L,19L,true,true,true,true,true,track,wrapper,album,source,item,23L,period),
            new PublisherFileInfoRevisionJoin.Context(session,7L,11L,13L,16L,19L,true,true,true,true,true,track,wrapper,album,source,item,23L,period),
            new PublisherFileInfoRevisionJoin.Context(session,7L,11L,13L,18L,19L,true,true,true,true,true,track,wrapper,album,source,item,23L,period),
            new PublisherFileInfoRevisionJoin.Context(session,7L,11L,13L,17L,20L,true,true,true,true,true,track,wrapper,album,source,item,23L,period)
        };
        for(int i=0;i<contexts.length;i++)
            check(PublisherFileInfoRevisionJoin.STALE.equals(
                PublisherFileInfoRevisionJoin.evaluate(request,contexts[i],candidates)),
                "revision/epoch mismatch "+i);
    }

    private static void sourceIdentityAndAmbiguity() {
        Object session=new Object(),track=new Object(),wrapper=new Object(),album=new Object();
        Object source=new Object(),item=new Object(),period=new Object();
        NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request request=request(session,false,item);
        PublisherFileInfoRevisionJoin.Context context=context(
            session,track,wrapper,album,source,item,period);
        check(PublisherFileInfoRevisionJoin.DIFFERENT.equals(
            PublisherFileInfoRevisionJoin.evaluate(request,context,Arrays.asList(
                candidate(new Object(),wrapper,album,source,item,period)))),
            "same ID on another Track object rejected");
        check(PublisherFileInfoRevisionJoin.AMBIGUOUS.equals(
            PublisherFileInfoRevisionJoin.evaluate(request,context,Arrays.asList(
                candidate(track,wrapper,album,source,item,period),
                candidate(new Object(),new Object(),new Object(),new Object(),
                    new Object(),new Object())))),
            "duplicate creator key is ambiguous");
        PublisherFileInfoRevisionJoin.Candidate staleGeneration=
            new PublisherFileInfoRevisionJoin.Candidate("123456",track,wrapper,album,
                source,item,24L,period,true,true,true,true,false);
        check(PublisherFileInfoRevisionJoin.STALE.equals(
            PublisherFileInfoRevisionJoin.evaluate(request,context,
                Arrays.asList(staleGeneration))),"source generation mismatch rejected");
        PublisherFileInfoRevisionJoin.Candidate stalePeriod=
            new PublisherFileInfoRevisionJoin.Candidate("123456",track,wrapper,album,
                source,item,23L,new Object(),true,true,true,true,false);
        check(PublisherFileInfoRevisionJoin.STALE.equals(
            PublisherFileInfoRevisionJoin.evaluate(request,context,
                Arrays.asList(stalePeriod))),"PeriodID mismatch rejected");
        PublisherFileInfoRevisionJoin.Candidate weakLost=
            new PublisherFileInfoRevisionJoin.Candidate("123456",null,wrapper,album,
                source,item,23L,period,true,true,true,true,false);
        check(PublisherFileInfoRevisionJoin.UNAVAILABLE.equals(
            PublisherFileInfoRevisionJoin.evaluate(request,context,
                Arrays.asList(weakLost))),"lost weak identity fails closed");
    }

    private static void mediaItemWitnessMustBeExactAndFailClosed() {
        Object session=new Object(),track=new Object(),wrapper=new Object(),album=new Object();
        Object source=new Object(),item=new Object(),period=new Object();
        PublisherFileInfoRevisionJoin.Context context=context(
            session,track,wrapper,album,source,item,period);
        PublisherFileInfoRevisionJoin.Candidate candidate=candidate(
            track,wrapper,album,source,item,period);
        check(PublisherFileInfoRevisionJoin.MATCH.equals(
            PublisherFileInfoRevisionJoin.evaluate(request(session,false,item),
                context,Arrays.asList(candidate))),
            "same exact producer MediaItem proves the creator/FileInfo semantic join");
        check(PublisherFileInfoRevisionJoin.UNAVAILABLE.equals(
            PublisherFileInfoRevisionJoin.evaluate(request(session,false),
                context,Arrays.asList(candidate))),
            "missing producer MediaItem witness is unavailable");
        check(PublisherFileInfoRevisionJoin.UNAVAILABLE.equals(
            PublisherFileInfoRevisionJoin.evaluate(request(session,false,new Object()),
                context,Arrays.asList(candidate))),
            "different producer MediaItem is unavailable");

        NativeCurrentSong.PublisherFileInfoRevisionCorrelation conflictCorrelation=
            new NativeCurrentSong.PublisherFileInfoRevisionCorrelation();
        NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request conflict=
            conflictCorrelation.recordAndGet("digest","123456",session,7L,11L,13L,
                17L,19L,1000L,false);
        check(conflictCorrelation.attachMediaItemWitness(conflict,item,7L,23L),
            "first exact producer frame attaches");
        check(!conflictCorrelation.attachMediaItemWitness(conflict,new Object(),7L,23L)
                &&conflict.mediaItemConflicted,
            "second different producer item permanently conflicts the request");
        check(PublisherFileInfoRevisionJoin.UNAVAILABLE.equals(
            PublisherFileInfoRevisionJoin.evaluate(conflict,context,Arrays.asList(candidate))),
            "conflicted producer item witness is unavailable");

        NativeCurrentSong.PublisherFileInfoRevisionCorrelation wrongOwnerCorrelation=
            new NativeCurrentSong.PublisherFileInfoRevisionCorrelation();
        NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request wrongOwner=
            wrongOwnerCorrelation.recordAndGet("digest","123456",session,7L,11L,13L,
                17L,19L,1000L,false);
        check(!wrongOwnerCorrelation.attachMediaItemWitness(wrongOwner,item,8L,23L),
            "different owner epoch cannot attach");
        check(PublisherFileInfoRevisionJoin.UNAVAILABLE.equals(
            PublisherFileInfoRevisionJoin.evaluate(wrongOwner,context,Arrays.asList(candidate))),
            "different owner epoch is unavailable");

        NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request noCallSequence;
        NativeCurrentSong.PublisherFileInfoRevisionCorrelation noCallSequenceCorrelation=
            new NativeCurrentSong.PublisherFileInfoRevisionCorrelation();
        noCallSequence=noCallSequenceCorrelation.recordAndGet(
            "digest","123456",session,7L,11L,13L,17L,19L,1000L,false);
        check(!noCallSequenceCorrelation.attachMediaItemWitness(noCallSequence,item,7L,0L),
            "zero producer call sequence cannot attach");
        check(PublisherFileInfoRevisionJoin.UNAVAILABLE.equals(
            PublisherFileInfoRevisionJoin.evaluate(noCallSequence,context,Arrays.asList(candidate))),
            "missing producer call sequence is unavailable");
    }

    private static void producerReturnThenAsyncFileInfoRequestUsesExactCurrentSourceWitness()
            throws Exception {
        Object session=new Object(),track=new Object(),wrapper=new Object(),album=new Object();
        Object source=new Object(),item=new Object(),period=new Object();
        MediaItemProducerWitnessRegistry registry=new MediaItemProducerWitnessRegistry();
        check(registry.remember(item,7L,23L,1000L),
            "successful producer return retains a weak exact MediaItem witness");

        NativeCurrentSong.PublisherFileInfoRevisionCorrelation correlation=
            new NativeCurrentSong.PublisherFileInfoRevisionCorrelation();
        NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request request=
            correlation.recordAndGet("digest","123456",session,7L,11L,13L,
                17L,19L,1001L,false);
        java.util.concurrent.atomic.AtomicReference<Throwable> failure=
            new java.util.concurrent.atomic.AtomicReference<>();
        Thread laterFileInfoExecutor=new Thread(() -> {
            try {
                MediaItemProducerWitnessRegistry.Witness witness=
                    registry.findExact(item,7L,1002L);
                check(witness!=null && witness.mediaItem==item
                        && witness.ownerEpoch==7L && witness.callSequence==23L,
                    "later executor resolves only the same current-source MediaItem object");
                check(correlation.attachMediaItemWitness(request,witness.mediaItem,
                        witness.ownerEpoch,witness.callSequence),
                    "later FileInfo request receives the exact retained producer witness");
            } catch(Throwable error) { failure.set(error); }
        });
        laterFileInfoExecutor.start();
        laterFileInfoExecutor.join();
        check(failure.get()==null,"producer-return to async FileInfo handoff has no failure");

        PublisherFileInfoRevisionJoin.Context context=context(
            session,track,wrapper,album,source,item,period);
        PublisherFileInfoRevisionJoin.Candidate candidate=candidate(
            track,wrapper,album,source,item,period);
        check(PublisherFileInfoRevisionJoin.MATCH.equals(
            PublisherFileInfoRevisionJoin.evaluate(request,context,Arrays.asList(candidate))),
            "same exact producer item joins after producer return and thread change");
        check(registry.findExact(new Object(),7L,1003L)==null,
            "different MediaItem object is never selected");
        check(registry.findExact(item,8L,1003L)==null,
            "different owner epoch cannot reuse retained producer evidence");

        MediaItemProducerWitnessRegistry expired=new MediaItemProducerWitnessRegistry();
        check(expired.remember(item,7L,23L,1000L),"expired fixture is retained initially");
        check(expired.findExact(item,7L,1000L+MediaItemProducerWitnessRegistry.TTL_MS+1L)==null,
            "expired weak producer witness is unavailable");
    }

    private static void missingCreatorFileInfoSemanticsFailClosed() {
        Object session=new Object(),track=new Object(),wrapper=new Object(),album=new Object();
        Object source=new Object(),item=new Object(),period=new Object();
        NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request request=request(session,false,item);
        PublisherFileInfoRevisionJoin.Context context=context(
            session,track,wrapper,album,source,item,period);
        PublisherFileInfoRevisionJoin.Candidate candidate=
            new PublisherFileInfoRevisionJoin.Candidate("123456",track,wrapper,album,
                source,item,23L,period,true,false,true,true,false);
        check(PublisherFileInfoRevisionJoin.UNAVAILABLE.equals(
            PublisherFileInfoRevisionJoin.evaluate(request,context,Arrays.asList(candidate))),
            "creator tCa(String) key alone cannot prove FileInfo Publisher Track ID semantics");
    }

    private static void suspensionAndMetadataObjectIdentity() {
        Object session=new Object(),track=new Object(),wrapper=new Object(),album=new Object();
        Object source=new Object(),item=new Object(),period=new Object();
        NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request request=request(session,false,item);
        PublisherFileInfoRevisionJoin.Candidate candidate=candidate(
            track,wrapper,album,source,item,period);
        PublisherFileInfoRevisionJoin.Context suspended=new PublisherFileInfoRevisionJoin.Context(
            session,7L,11L,13L,17L,19L,true,true,true,false,false,
            track,wrapper,album,source,item,23L,period);
        check(PublisherFileInfoRevisionJoin.UNAVAILABLE.equals(
            PublisherFileInfoRevisionJoin.evaluate(request,suspended,Arrays.asList(candidate))),
            "suspension does not turn stale source into current");
        check(PublisherFileInfoRevisionJoin.MATCH.equals(
            PublisherFileInfoRevisionJoin.evaluate(request,
                context(session,track,wrapper,album,source,item,period),
                Arrays.asList(candidate))),"same session/source can match after resume");

        Object readback=new Object(),compatCached=readback,parcelClone=new Object();
        check(PublisherFileInfoRevisionJoin.sameLocalMetadataReference(readback,compatCached),
            "MediaMetadataCompat local cache preserves same-process identity");
        check(!PublisherFileInfoRevisionJoin.sameLocalMetadataReference(readback,parcelClone),
            "MediaMetadata Parcel clone is not treated as same Java object");
        Object compatParcelRoundTrip=new Object();
        check(!PublisherFileInfoRevisionJoin.sameLocalMetadataReference(
            readback,compatParcelRoundTrip),"compat Parcel round-trip is unavailable");
    }

    private static void metadataReadbackRevisionReceipt() {
        Object session=new Object(),otherSession=new Object();
        Object binder=new Object(),otherBinder=new Object();
        FakeToken controllerToken=new FakeToken(1000,binder);
        FakeToken selectedToken=new FakeToken(1000,binder);
        Object metadata=new Object(),parcelClone=new Object();
        check(PublisherFileInfoRevisionJoin.matchesMetadataReadback(
            controllerToken,selectedToken,session,session,metadata,metadata,
            7L,7L,11L,11L,13L,13L,19L,19L,true,true),
            "exact controller token and local metadata reference accepted");
        check(!PublisherFileInfoRevisionJoin.matchesMetadataReadback(
            controllerToken,new FakeToken(1000,otherBinder),session,session,
            metadata,metadata,7L,7L,11L,11L,13L,13L,19L,19L,true,true),
            "same UID different session Binder rejected");
        check(!PublisherFileInfoRevisionJoin.matchesMetadataReadback(
            controllerToken,selectedToken,session,session,metadata,parcelClone,
            7L,7L,11L,11L,13L,13L,19L,19L,true,true),
            "Parcel clone is not local metadata identity");
        check(!PublisherFileInfoRevisionJoin.matchesMetadataReadback(
            controllerToken,selectedToken,session,otherSession,metadata,metadata,
            7L,7L,11L,11L,13L,13L,19L,19L,true,true),
            "different MediaSession instance rejected");
        check(!PublisherFileInfoRevisionJoin.matchesMetadataReadback(
            controllerToken,selectedToken,session,session,metadata,metadata,
            7L,8L,11L,11L,13L,13L,19L,19L,true,true),
            "owner epoch mismatch rejected");
        check(!PublisherFileInfoRevisionJoin.matchesMetadataReadback(
            controllerToken,selectedToken,session,session,metadata,metadata,
            7L,7L,11L,12L,13L,13L,19L,19L,true,true),
            "metadata sequence mismatch rejected");
        check(!PublisherFileInfoRevisionJoin.matchesMetadataReadback(
            controllerToken,selectedToken,session,session,metadata,metadata,
            7L,7L,11L,11L,13L,14L,19L,19L,true,true),
            "song revision mismatch rejected");
        check(!PublisherFileInfoRevisionJoin.matchesMetadataReadback(
            controllerToken,selectedToken,session,session,metadata,metadata,
            7L,7L,11L,11L,13L,13L,19L,20L,true,true),
            "metadata callback sequence mismatch rejected");
        check(!PublisherFileInfoRevisionJoin.matchesMetadataReadback(
            controllerToken,selectedToken,session,session,metadata,metadata,
            7L,7L,11L,11L,13L,13L,19L,19L,false,true),
            "non-selected session rejected");
        check(!PublisherFileInfoRevisionJoin.matchesMetadataReadback(
            controllerToken,selectedToken,session,session,metadata,metadata,
            7L,7L,11L,11L,13L,13L,19L,19L,true,false),
            "inactive session rejected");
        check(PublisherFileInfoRevisionJoin.matchesMetadataRevisionReceipt(
            session,session,controllerToken,selectedToken,7L,7L,
            12L,12L,13L,13L,20L,20L,true,true,true),
            "current metadata revision receipt accepted");
        check(!PublisherFileInfoRevisionJoin.matchesMetadataRevisionReceipt(
            session,session,controllerToken,selectedToken,7L,7L,
            12L,12L,13L,13L,20L,20L,true,true,false),
            "collected metadata reference invalidates receipt");
        check(!PublisherFileInfoRevisionJoin.matchesMetadataRevisionReceipt(
            session,otherSession,controllerToken,selectedToken,7L,7L,
            12L,12L,13L,13L,20L,20L,true,true,true),
            "receipt cannot migrate to another selected session");
    }

    private static void weakSessionLoss() {
        Object session=new Object();
        NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request request=request(session,false);
        request.mediaSession.clear();
        PublisherFileInfoRevisionJoin.Context context=new PublisherFileInfoRevisionJoin.Context(
            session,7L,11L,13L,17L,19L,true,true,true,true,true,
            new Object(),new Object(),new Object(),new Object(),new Object(),23L,new Object());
        check(PublisherFileInfoRevisionJoin.UNAVAILABLE.equals(
            PublisherFileInfoRevisionJoin.evaluate(request,context,Collections.emptyList())),
            "collected MediaSession weak reference unavailable");
    }

    public static void main(String[] args) throws Exception {
        positiveAndOrderIndependence();
        sessionAndTokenIdentity();
        prefetchAndMissingProofsFailClosed();
        everyRevisionMismatchIsStale();
        sourceIdentityAndAmbiguity();
        mediaItemWitnessMustBeExactAndFailClosed();
        producerReturnThenAsyncFileInfoRequestUsesExactCurrentSourceWitness();
        missingCreatorFileInfoSemanticsFailClosed();
        suspensionAndMetadataObjectIdentity();
        metadataReadbackRevisionReceipt();
        weakSessionLoss();
        System.out.println("A1_405_PUBLISHER_FILEINFO_REVISION_JOIN_TESTS_PASS");
    }
}
