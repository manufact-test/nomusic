package pro.celikom.a1exitwitness;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

public final class NativeIdBCurrentSongIdentityTest {
    private static final class Fixture {
        final Object period=new Object();
        final Object source=new Object();
        final Object track=new Object();
        final Object wrapper=new Object();
        final Object album=new Object();
        final Object mediaItem=new Object();
        final Object dataSource=new Object();
        final NativeIdBCurrentSongIdentity.Proof proof;

        Fixture(String id,NativeCurrentSong.State state,long setterEpoch) {
            proof=new NativeIdBCurrentSongIdentity.Proof(
                id,state.song,state.revision,state.ownerEpoch,
                period,source,track,wrapper,album,mediaItem,dataSource,setterEpoch);
        }
    }

    public static void main(String[] args) {
        exactProofWinsOverDisplayAndPublisherIds();
        noProofMeansNoLookupEvenWhenOtherIdsLookNumeric();
        accountAndOwnerChangesRequireFreshProof();
        staleSourceProofFailsClosed();
    }

    private static void exactProofWinsOverDisplayAndPublisherIds() {
        NativeCurrentSong.State state=state("media-session-id","123456789",4L,9L);
        Fixture fixture=new Fixture("56016655",state,77L);
        AtomicReference<NativeIdBCurrentSongIdentity.Proof> candidate=
            new AtomicReference<>(fixture.proof);
        NativeIdBCurrentSongIdentity identity=new NativeIdBCurrentSongIdentity(
            resolver(candidate,new AtomicBoolean(true),new AtomicInteger()));

        equal("56016655",identity.currentId(state,"account-A",100L),
            "lookup identity must come only from the exact A1-512/A1-513 proof");
    }

    private static void noProofMeansNoLookupEvenWhenOtherIdsLookNumeric() {
        NativeCurrentSong.State state=state("56016655","56016655",5L,10L);
        AtomicReference<NativeIdBCurrentSongIdentity.Proof> candidate=
            new AtomicReference<>(null);
        NativeIdBCurrentSongIdentity identity=new NativeIdBCurrentSongIdentity(
            resolver(candidate,new AtomicBoolean(true),new AtomicInteger()));

        equal(null,identity.currentId(state,"account-A",100L),
            "MediaSession and publisher IDs must never be fallback ID-B values");
    }

    private static void accountAndOwnerChangesRequireFreshProof() {
        NativeCurrentSong.State first=state("media-A","12345",4L,9L);
        Fixture firstFixture=new Fixture("56016655",first,77L);
        AtomicReference<NativeIdBCurrentSongIdentity.Proof> candidate=
            new AtomicReference<>(firstFixture.proof);
        AtomicInteger captures=new AtomicInteger();
        NativeIdBCurrentSongIdentity identity=new NativeIdBCurrentSongIdentity(
            new NativeIdBCurrentSongIdentity.Resolver() {
                @Override public NativeIdBCurrentSongIdentity.Proof capture(
                        NativeCurrentSong.State state) {
                    captures.incrementAndGet();
                    return candidate.get();
                }
                @Override public boolean isCurrent(
                        NativeIdBCurrentSongIdentity.Proof proof,
                        NativeCurrentSong.State state) {
                    return proof.matches(state);
                }
            });

        equal("56016655",identity.currentId(first,"account-A",100L),"initial proof");
        NativeCurrentSong.State next=state("media-B","12345",6L,11L);
        Fixture nextFixture=new Fixture("77777777",next,81L);
        candidate.set(nextFixture.proof);
        equal("77777777",identity.currentId(next,"account-B",200L),
            "account and owner change must require a fresh exact proof");
        equal(2,captures.get(),"fresh proof capture count");
    }

    private static void staleSourceProofFailsClosed() {
        NativeCurrentSong.State state=state("media-A","12345",4L,9L);
        Fixture fixture=new Fixture("56016655",state,77L);
        NativeIdBCurrentSongIdentity identity=new NativeIdBCurrentSongIdentity(
            resolver(new AtomicReference<>(fixture.proof),
                new AtomicBoolean(false),new AtomicInteger()));

        equal(null,identity.currentId(state,"account-A",100L),
            "a stale Period/Source/DataSource proof must not produce an ID");
    }

    private static NativeIdBCurrentSongIdentity.Resolver resolver(
            AtomicReference<NativeIdBCurrentSongIdentity.Proof> proof,
            AtomicBoolean current,
            AtomicInteger captures) {
        return new NativeIdBCurrentSongIdentity.Resolver() {
            @Override public NativeIdBCurrentSongIdentity.Proof capture(
                    NativeCurrentSong.State state) {
                captures.incrementAndGet();
                return proof.get();
            }
            @Override public boolean isCurrent(
                    NativeIdBCurrentSongIdentity.Proof candidate,
                    NativeCurrentSong.State state) {
                return current.get()&&candidate.matches(state);
            }
        };
    }

    private static NativeCurrentSong.State state(
            String snapshotId,String publisherId,long revision,long ownerEpoch) {
        NativeCurrentSong.Snapshot snapshot=new NativeCurrentSong.Snapshot(
            snapshotId,"Title","Artist","Album",180_000L,revision);
        return new NativeCurrentSong.State(snapshot,publisherId,"none","",
            "working","playing",true,false,revision,ownerEpoch,1L,-1L);
    }

    private static void equal(Object expected,Object actual,String message) {
        if(expected==null?actual!=null:!expected.equals(actual)) {
            throw new AssertionError(message+" expected="+expected+" actual="+actual);
        }
    }
}
