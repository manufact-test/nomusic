package pro.celikom.a1exitwitness;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

public final class NativeTrackContributionPresenceTest {
    private static final class Pending {
        final String id;
        final NativeTrackContributionPresence.Reply reply;
        Pending(String id,NativeTrackContributionPresence.Reply reply) {
            this.id=id;this.reply=reply;
        }
    }

    private static final class Harness {
        final List<Pending> requests=new ArrayList<>();
        final AtomicLong now=new AtomicLong(100L);
        final NativeTrackContributionPresence presence=
            new NativeTrackContributionPresence(
                (id,revision,ownerEpoch,scope,reply)->requests.add(new Pending(id,reply)),
                ()->{},
                now::get);
    }

    public static void main(String[] args) {
        verifiedRefreshReceiptIsScopedAndMonotonic();
        apiNoneAndAllIndependentStates();
        bothMarksCanBeVisibleTogether();
        unknownIdbNeverQueriesOrDisplays();
        lateGetAfterSongSwitchIsIgnored();
        successfulPostInvalidatesOlderGet();
        failedReadRemainsUnknown();
        emptyErrorStringIsSuccessfulResponse();
        exactProofSurvivesMediaItemLossAndDrivesPendingCard();
        unlatchedNumericCandidateNeverStartsGet();
        accountAndOwnerChangesDropOldResponses();
        inconsistentPayloadFailsClosed();
        verifiedSameSourceSurvivesTemporaryProofGap();
        verifiedStatusSurvivesNetworkErrorButNotSwitch();
        sourceVerifiedRevisionBumpReassociatesWithoutOldGet();
        missingHttpCallbackTimesOutFailClosed();
        malformedResponseCannotRetainOldVerifiedStatus();
        suggestReusesOnlySameSourceServerNone();
        suggestRejectsWrongStatusStaleGetSwitchAndErrors();
        uploadReusesOnlyExactAudioNoneFromServer();
        uploadRejectsExistingAudioAndStaleOrFailedGet();
    }

    private static void uploadReusesOnlyExactAudioNoneFromServer() {
        Harness h=new Harness();
        h.presence.observe("56016655",1L,7L,"account-A",true);
        h.presence.refresh(h.now.get());
        h.requests.get(0).reply.done(state("none","none","none",true,true),null);
        NativeTrackContributionPresence.VerifiedGet get=
            h.presence.verifiedUploadForSubmit(1L,7L,"account-A",h.now.get());
        equal("56016655",get==null?null:get.trackIdB,
            "upload reuses a real server GET, not a Publisher ID-A");

        h.presence.refresh(h.now.addAndGet(1L));
        equal(null,h.presence.verifiedUploadForSubmit(1L,7L,"account-A",h.now.get()),
            "in-flight refresh must not authorize upload");
        h.requests.get(1).reply.done(state("none","pending","requested",false,true),null);
        get=h.presence.verifiedUploadForSubmit(1L,7L,"account-A",h.now.get());
        equal("56016655",get==null?null:get.trackIdB,
            "pending song suggestion does not block first audio upload");

        h.presence.refresh(h.now.addAndGet(1L));
        h.requests.get(2).reply.done(state("none","reviewed","reviewed",false,true),null);
        get=h.presence.verifiedUploadForSubmit(1L,7L,"account-A",h.now.get());
        equal("56016655",get==null?null:get.trackIdB,
            "reviewed song suggestion does not block first audio upload");
        equal(null,h.presence.verifiedUploadForSubmit(1L,7L,"account-B",h.now.get()),
            "account scope must match exact server GET");
        equal(null,h.presence.verifiedUploadForSubmit(2L,7L,"account-A",h.now.get()),
            "song revision must match exact server GET");
    }

    private static void uploadRejectsExistingAudioAndStaleOrFailedGet() {
        Harness h=new Harness();
        h.presence.observe("56016655",1L,7L,"account-A",true);
        equal(null,h.presence.verifiedUploadForSubmit(1L,7L,"account-A",h.now.get()),
            "no successful GET means no upload");
        h.presence.refresh(h.now.get());
        h.requests.get(0).reply.done(state("pending","pending","pending",false,false),null);
        equal(null,h.presence.verifiedUploadForSubmit(1L,7L,"account-A",h.now.get()),
            "pending audio must reject duplicate upload");
        h.presence.refresh(h.now.addAndGet(1L));
        h.requests.get(1).reply.done(state("approved","reviewed","approved",false,false),null);
        equal(null,h.presence.verifiedUploadForSubmit(1L,7L,"account-A",h.now.get()),
            "approved audio must reject duplicate upload");
        h.presence.refresh(h.now.addAndGet(1L));
        h.requests.get(2).reply.done(state("none","none","none",false,false),null);
        h.now.addAndGet(60_001L);
        equal(null,h.presence.verifiedUploadForSubmit(1L,7L,"account-A",h.now.get()),
            "expired GET must never authorize upload");
        h.presence.refresh(h.now.get());
        h.requests.get(3).reply.done(null,"network_error");
        equal(null,h.presence.verifiedUploadForSubmit(1L,7L,"account-A",h.now.get()),
            "failed GET must not reuse displayed NONE as upload permission");
        h.presence.refresh(h.now.addAndGet(1L));
        h.requests.get(4).reply.done(state("none","none","none",false,false),null);
        h.presence.observe("77777777",2L,7L,"account-A",true);
        equal(null,h.presence.verifiedUploadForSubmit(2L,7L,"account-A",h.now.get()),
            "switching songs drops prior audio-NONE proof");
    }

    private static void verifiedRefreshReceiptIsScopedAndMonotonic() {
        Harness h=new Harness();
        h.presence.observe("56016655",1L,7L,"account-A",true);
        h.presence.refresh(h.now.get());
        h.requests.get(0).reply.done(state("none","none","none",false,false),null);
        long first=h.presence.viewFor(1L,7L,"account-A").verifiedSerial;
        equal(true,first>0L,"successful exact GET creates freshness proof");
        h.presence.refresh(h.now.addAndGet(1L));
        equal(first,h.presence.viewFor(1L,7L,"account-A").verifiedSerial,
            "in-flight refresh preserves visible proof but not new freshness");
        h.requests.get(1).reply.done(null,"network_error");
        equal(first,h.presence.viewFor(1L,7L,"account-A").verifiedSerial,
            "failed GET must not mint a new submission receipt");
        h.presence.refresh(h.now.addAndGet(1L));
        h.requests.get(2).reply.done(state("none","pending","requested",false,false),null);
        long second=h.presence.viewFor(1L,7L,"account-A").verifiedSerial;
        equal(true,second>first,"only successful GET advances freshness receipt");
        h.presence.observe("56016655",1L,8L,"account-B",true);
        equal(0L,h.presence.viewFor(1L,8L,"account-B").verifiedSerial,
            "account/owner switch discards the old freshness receipt");
        h.presence.refresh(h.now.addAndGet(1L));
        h.requests.get(3).reply.done(state("none","none","none",false,false),null);
        equal(true,h.presence.viewFor(1L,8L,"account-B").verifiedSerial>second,
            "new account requires its own successful GET");
    }

    private static void apiNoneAndAllIndependentStates() {
        Harness h=new Harness();
        h.presence.observe("56016655",1L,7L,"account-A",true);
        h.presence.refresh(h.now.get());
        // Eligibility flags are intentionally irrelevant to this read-only view.
        h.requests.get(0).reply.done(state("none","none","none",false,false),null);
        NativeTrackContributionPresence.View view=h.presence.viewFor(1L,7L,"account-A");
        equal(true,view.available,"valid NONE payload");
        equal("",view.suggestionLabel(),"no proposal mark for none");
        equal("",view.uploadLabel(),"no upload mark for none");

        h.presence.observe("56016655",2L,7L,"account-A",true);
        h.presence.refresh(h.now.addAndGet(1_000L));
        h.requests.get(1).reply.done(state("none","pending","requested",false,false),null);
        view=h.presence.viewFor(2L,7L,"account-A");
        equal("Песня уже предложена",view.suggestionLabel(),"requested state");
        equal("",view.uploadLabel(),"requested does not mean audio upload");

        h.presence.observe("56016655",3L,7L,"account-A",true);
        h.presence.refresh(h.now.addAndGet(1_000L));
        h.requests.get(2).reply.done(state("none","reviewed","reviewed",false,false),null);
        view=h.presence.viewFor(3L,7L,"account-A");
        equal("Предложение рассмотрено",view.suggestionLabel(),"reviewed state");
        equal("",view.uploadLabel(),"reviewed does not mean audio upload");

        h.presence.observe("56016655",4L,7L,"account-A",true);
        h.presence.refresh(h.now.addAndGet(1_000L));
        h.requests.get(3).reply.done(state("pending","none","pending",false,false),null);
        view=h.presence.viewFor(4L,7L,"account-A");
        equal("",view.suggestionLabel(),"pending audio is independent of proposal");
        equal("Версия на проверке",view.uploadLabel(),"pending audio state");

        h.presence.observe("56016655",5L,7L,"account-A",true);
        h.presence.refresh(h.now.addAndGet(1_000L));
        h.requests.get(4).reply.done(state("approved","none","approved",false,false),null);
        view=h.presence.viewFor(5L,7L,"account-A");
        equal("",view.suggestionLabel(),"approved audio is independent of proposal");
        equal("Версия доступна",view.uploadLabel(),"approved audio state");
    }

    private static void bothMarksCanBeVisibleTogether() {
        Harness h=new Harness();
        h.presence.observe("56016655",8L,12L,"account-A",true);
        h.presence.refresh(h.now.get());
        h.requests.get(0).reply.done(
            state("pending","pending","pending",false,false),null);
        NativeTrackContributionPresence.View view=
            h.presence.viewFor(8L,12L,"account-A");
        equal("Песня уже предложена",view.suggestionLabel(),"proposal mark");
        equal("Версия на проверке",view.uploadLabel(),"upload mark");
        equal("Песня уже предложена · Версия на проверке",
            view.notificationLabel(),"both marks in notification");

        h.presence.observe("56016655",9L,12L,"account-A",true);
        h.presence.refresh(h.now.addAndGet(16_000L));
        h.requests.get(1).reply.done(
            state("approved","reviewed","approved",false,false),null);
        view=h.presence.viewFor(9L,12L,"account-A");
        equal("Предложение рассмотрено",view.suggestionLabel(),"reviewed with approved audio");
        equal("Версия доступна",view.uploadLabel(),"approved with reviewed proposal");
    }

    private static void unknownIdbNeverQueriesOrDisplays() {
        Harness h=new Harness();
        h.presence.observe(null,3L,4L,"account-A",true);
        equal(false,h.presence.refresh(h.now.get()),"unknown ID-B must not query");
        equal(0,h.requests.size(),"no fallback query");
        NativeTrackContributionPresence.View view=
            h.presence.viewFor(3L,4L,"account-A");
        equal(false,view.available,"unknown identity remains unavailable");
        equal("",view.suggestionLabel(),"no proposal mark without proven ID-B");
        equal("",view.uploadLabel(),"no upload mark without proven ID-B");
    }

    private static void lateGetAfterSongSwitchIsIgnored() {
        Harness h=new Harness();
        h.presence.observe("56016655",1L,7L,"account-A",true);
        h.presence.refresh(h.now.get());
        h.presence.observe("77777777",2L,7L,"account-A",true);
        h.requests.get(0).reply.done(
            state("approved","reviewed","approved",false,false),null);
        NativeTrackContributionPresence.View view=
            h.presence.viewFor(2L,7L,"account-A");
        equal(false,view.available,"old-song response discarded");

        h.presence.refresh(h.now.addAndGet(1_000L));
        equal("77777777",h.requests.get(1).id,"query uses the current exact ID-B");
        h.requests.get(1).reply.done(
            state("pending","none","pending",false,false),null);
        view=h.presence.viewFor(2L,7L,"account-A");
        equal("Версия на проверке",view.uploadLabel(),"new-song response applied");
    }

    private static void successfulPostInvalidatesOlderGet() {
        Harness h=new Harness();
        h.presence.observe("56016655",4L,9L,"account-A",true);
        h.presence.refresh(h.now.get());

        // The successful POST path invalidates the in-flight GET, then requests
        // the refreshed state using the same still-proven ID-B.
        h.presence.invalidatePending();
        NativeTrackContributionPresence.View invalidated=
            h.presence.viewFor(4L,9L,"account-A");
        equal(false,invalidated.available,"invalidated status is not authoritative");
        h.presence.refresh(h.now.addAndGet(10L));
        equal("56016655",h.requests.get(1).id,"POST refresh uses exact ID-B");

        h.requests.get(0).reply.done(
            state("approved","reviewed","approved",false,false),null);
        NativeTrackContributionPresence.View view=
            h.presence.viewFor(4L,9L,"account-A");
        equal(false,view.available,"pre-POST GET cannot overwrite refreshed state");

        h.requests.get(1).reply.done(
            state("none","pending","requested",false,false),null);
        view=h.presence.viewFor(4L,9L,"account-A");
        equal("Песня уже предложена",view.suggestionLabel(),"post-POST state applied");
        equal("",view.uploadLabel(),"audio state remains independent");
    }

    private static void failedReadRemainsUnknown() {
        Harness h=new Harness();
        h.presence.observe("56016655",1L,7L,"account-A",true);
        h.presence.refresh(h.now.get());
        h.requests.get(0).reply.done(null,"network_error");
        NativeTrackContributionPresence.View view=
            h.presence.viewFor(1L,7L,"account-A");
        equal(false,view.available,"failed server read is not authoritative");
        equal(false,view.refreshing,"failed read is no longer in progress");
        equal("unknown",view.requestStatus,"failed read does not become request none");
        equal("",view.suggestionLabel(),"failed read cannot show a proposal state");
    }

    private static void emptyErrorStringIsSuccessfulResponse() {
        Harness h=new Harness();
        h.presence.observe("1944608",3L,1L,"account-A",true);
        h.presence.refresh(h.now.get());
        h.requests.get(0).reply.done(
            state("none","pending","requested",false,false),"");
        NativeTrackContributionPresence.View view=
            h.presence.viewFor(3L,1L,"account-A");
        equal(true,view.available,
            "customerGet uses an empty error string for a successful JSON response");
        equal("pending",view.requestStatus,"empty error must allow payload parsing");
        equal("Песня уже предложена",view.suggestionLabel(),
            "successful pending response reaches the contribution view");
    }

    private static void exactProofSurvivesMediaItemLossAndDrivesPendingCard() {
        NativeCurrentSong.State song=currentSongState(
            "media-session-23","publisher-A",23L,1L);
        Object period=new Object(),source=new Object(),track=new Object();
        Object wrapper=new Object(),album=new Object(),mediaItem=new Object();
        Object dataSource=new Object();
        NativeIdBCurrentSongIdentity.Proof proof=
            new NativeIdBCurrentSongIdentity.Proof(
                "1944608",song.song,song.revision,song.ownerEpoch,
                period,source,track,wrapper,album,mediaItem,dataSource,3L);
        AtomicBoolean sourceTupleCurrent=new AtomicBoolean(true);
        AtomicInteger captures=new AtomicInteger();
        NativeIdBCurrentSongIdentity identity=new NativeIdBCurrentSongIdentity(
            new NativeIdBCurrentSongIdentity.Resolver() {
                @Override public NativeIdBCurrentSongIdentity.Proof capture(
                        NativeCurrentSong.State state) {
                    captures.incrementAndGet();
                    return proof;
                }
                @Override public boolean isCurrent(
                        NativeIdBCurrentSongIdentity.Proof candidate,
                        NativeCurrentSong.State state) {
                    return sourceTupleCurrent.get()&&candidate.matches(state);
                }
            });

        String idb=identity.currentId(song,"account-A",100L);
        equal("1944608",idb,"exact same-song proof authorizes the status lookup");
        proof.mediaItem.clear();
        equal("1944608",identity.currentId(song,"account-A",200L),
            "latched proof remains usable after selected MediaItem becomes unavailable");
        equal(1,captures.get(),"MediaItem loss must not trigger a fresh proof capture");

        Harness h=new Harness();
        h.presence.observe(idb,song.revision,song.ownerEpoch,"account-A",true);
        equal(true,h.presence.refresh(h.now.get()),
            "opening Suggest with a still-current exact proof starts GET");
        equal("1944608",h.requests.get(0).id,"GET uses the exact ID-B, not ID-A");
        h.requests.get(0).reply.done(
            state("none","pending","requested",false,false),"");
        NativeTrackContributionPresence.View view=
            h.presence.viewFor(song.revision,song.ownerEpoch,"account-A");
        equal(true,view.available,"pending response is accepted");
        equal("Песня уже предложена",view.suggestionLabel(),
            "pending response reaches the read-only status card model");
    }

    private static void unlatchedNumericCandidateNeverStartsGet() {
        NativeCurrentSong.State song=currentSongState(
            "1944608","1944608",3L,1L);
        NativeIdBCurrentSongIdentity identity=new NativeIdBCurrentSongIdentity(
            new NativeIdBCurrentSongIdentity.Resolver() {
                @Override public NativeIdBCurrentSongIdentity.Proof capture(
                        NativeCurrentSong.State state) {
                    return null;
                }
                @Override public boolean isCurrent(
                        NativeIdBCurrentSongIdentity.Proof proof,
                        NativeCurrentSong.State state) {
                    return false;
                }
            });
        String idb=identity.currentId(song,"account-A",100L);
        equal(null,idb,
            "a numeric diagnostic candidate without the complete proof is not ID-B");

        Harness h=new Harness();
        h.presence.observe(idb,song.revision,song.ownerEpoch,"account-A",true);
        equal(false,h.presence.refresh(h.now.get()),
            "unknown exact ID-B must skip GET");
        equal(0,h.requests.size(),"no request may use an unlatched candidate");
        NativeTrackContributionPresence.View view=
            h.presence.viewFor(song.revision,song.ownerEpoch,"account-A");
        equal(false,view.available,"unlatched candidate cannot display server state");
    }

    private static NativeCurrentSong.State currentSongState(
            String snapshotId,String publisherId,long revision,long ownerEpoch) {
        NativeCurrentSong.Snapshot snapshot=new NativeCurrentSong.Snapshot(
            snapshotId,"Нахуй","Зануда","Папиросы",180_000L,revision);
        return new NativeCurrentSong.State(snapshot,publisherId,"none","",
            "working","playing",true,false,revision,ownerEpoch,1L,-1L);
    }

    private static void accountAndOwnerChangesDropOldResponses() {
        Harness h=new Harness();
        h.presence.observe("56016655",1L,7L,"account-A",true);
        h.presence.refresh(h.now.get());
        h.presence.observe("56016655",1L,8L,"account-B",true);
        h.requests.get(0).reply.done(
            state("approved","reviewed","approved",false,false),null);
        NativeTrackContributionPresence.View view=
            h.presence.viewFor(1L,8L,"account-B");
        equal(false,view.available,"old owner/account response discarded");
    }

    private static void inconsistentPayloadFailsClosed() {
        Harness h=new Harness();
        h.presence.observe("56016655",1L,7L,"account-A",true);
        h.presence.refresh(h.now.get());
        h.requests.get(0).reply.done(
            state("none","pending","approved",false,true),null);
        NativeTrackContributionPresence.View view=
            h.presence.viewFor(1L,7L,"account-A");
        equal(false,view.available,"inconsistent API state fails closed");
        equal("",view.suggestionLabel(),"invalid payload has no green mark");
        equal("",view.uploadLabel(),"invalid payload has no upload mark");
    }

    /** A1-583: verified status must not blink on transient missing proof. */
    private static void verifiedSameSourceSurvivesTemporaryProofGap() {
        Harness h=new Harness();
        h.presence.observe("1944608",8L,3L,"account-A",true);
        h.presence.refresh(h.now.get());
        h.requests.get(0).reply.done(state("none","pending","requested",false,false),null);
        equal("pending",h.presence.viewFor(8L,3L,"account-A").requestStatus,
            "verified pending baseline");
        equal(true,h.presence.retainTemporaryProofGap(
            "1944608",8L,3L,"account-A"),"source-verified temporary gap");
        equal("pending",h.presence.viewFor(8L,3L,"account-A").requestStatus,
            "known pending survives same-source proof gap");
        equal(false,h.presence.retainTemporaryProofGap(
            "54161223",8L,3L,"account-A"),"different ID cannot retain");
        h.presence.observe(null,8L,3L,"account-A",true);
        equal(false,h.presence.viewFor(8L,3L,"account-A").available,
            "real unknown identity must still hide previous status");
    }

    private static void verifiedStatusSurvivesNetworkErrorButNotSwitch() {
        Harness h=new Harness();
        h.presence.observe("1944608",8L,3L,"account-A",true);
        h.presence.refresh(h.now.get());
        h.requests.get(0).reply.done(state("none","reviewed","reviewed",false,false),null);
        h.presence.refresh(h.now.addAndGet(16_000L));
        h.requests.get(1).reply.done(null,"network_error");
        equal("reviewed",h.presence.viewFor(8L,3L,"account-A").requestStatus,
            "retry error cannot downgrade verified reviewed to none/unknown");
        h.presence.observe("54161223",9L,3L,"account-A",true);
        equal(false,h.presence.viewFor(9L,3L,"account-A").available,
            "real track switch must drop old reviewed immediately");
        h.presence.observe("1944608",10L,4L,"account-B",true);
        equal(false,h.presence.viewFor(10L,4L,"account-B").available,
            "account and owner switch must not inherit result");
    }


    private static void sourceVerifiedRevisionBumpReassociatesWithoutOldGet() {
        Harness h=new Harness();
        h.presence.observe("1944608",8L,3L,"account-A",true);
        h.presence.refresh(h.now.get());
        h.requests.get(0).reply.done(state("none","pending","requested",false,false),null);
        h.presence.refresh(h.now.addAndGet(16_000L));
        equal(true,h.presence.reassociateVerifiedSameSource(
            "1944608",9L,3L,"account-A"),
            "independently verified same source may migrate server status");
        NativeTrackContributionPresence.View v=h.presence.viewFor(9L,3L,"account-A");
        equal(true,v.available,"verified status survives exact same-source revision");
        equal("pending",v.requestStatus,"verified pending not downgraded");
        h.requests.get(1).reply.done(state("none","none","none",true,true),null);
        equal("pending",h.presence.viewFor(9L,3L,"account-A").requestStatus,
            "stale GET from old revision must not override retained state");
        equal(false,h.presence.reassociateVerifiedSameSource(
            "54161223",10L,3L,"account-A"),"different ID cannot migrate view");
        equal(false,h.presence.reassociateVerifiedSameSource(
            "1944608",10L,4L,"account-B"),"different account cannot migrate view");
        h.presence.refresh(h.now.addAndGet(16_000L));
        h.requests.get(2).reply.done(state("none","reviewed","reviewed",false,false),null);
        equal("reviewed",h.presence.viewFor(9L,3L,"account-A").requestStatus,
            "fresh same-source GET eventually updates view");
    }


    private static void missingHttpCallbackTimesOutFailClosed() {
        Harness h=new Harness();
        h.presence.observe("1944608",8L,3L,"account-A",true);
        h.presence.refresh(h.now.get());
        equal(true,h.presence.viewFor(8L,3L,"account-A").refreshing,
            "initial ID-B status query in flight");
        equal(false,h.presence.refreshIfStale(h.now.addAndGet(21_000L)),
            "stuck GET times out without immediate retry storm");
        NativeTrackContributionPresence.View v=h.presence.viewFor(8L,3L,"account-A");
        equal(false,v.refreshing,"no infinite checking after callback loss");
        equal(false,v.available,"no verified data must remain unavailable");
        h.requests.get(0).reply.done(state("none","pending","requested",false,false),null);
        equal(false,h.presence.viewFor(8L,3L,"account-A").available,
            "late timed-out GET must be discarded");
        equal(true,h.presence.refreshIfStale(h.now.addAndGet(16_000L)),
            "bounded retry resumes after backoff");
        h.requests.get(1).reply.done(state("none","reviewed","reviewed",false,false),null);
        equal("reviewed",h.presence.viewFor(8L,3L,"account-A").requestStatus,
            "valid retry response restores verified state");
    }


    private static void malformedResponseCannotRetainOldVerifiedStatus() {
        Harness h=new Harness();
        h.presence.observe("1944608",8L,3L,"account-A",true);
        h.presence.refresh(h.now.get());
        h.requests.get(0).reply.done(state("none","pending","requested",false,false),null);
        h.presence.refresh(h.now.addAndGet(16_000L));
        h.requests.get(1).reply.done(
            state("none","pending","approved",false,true),"network_error");
        equal(false,h.presence.viewFor(8L,3L,"account-A").available,
            "a malformed server body is not a transport-only failure");
        equal("unknown",h.presence.viewFor(8L,3L,"account-A").requestStatus,
            "invalid response fails closed, never inferred pending/none");
    }

    private static void suggestReusesOnlySameSourceServerNone() {
        Harness h=new Harness();
        h.presence.observe("1944608",10L,2L,"account-A",true);
        h.presence.refresh(h.now.get());
        h.requests.get(0).reply.done(state("none","none","none",false,false),null);
        long serial=h.presence.viewFor(10L,2L,"account-A").verifiedSerial;
        NativeTrackContributionPresence.VerifiedGet get=h.presence.verifiedNoneForSubmit(
            10L,2L,"account-A",serial,h.now.get());
        equal("1944608",get.trackIdB,"POST ID-B comes from accepted exact GET, not ID-A");
        equal("none",get.requestStatus,"verified request NONE");
        equal("none",get.audioStatus,"verified audio NONE");
        equal(null,h.presence.verifiedNoneForSubmit(
            10L,2L,"account-A",serial+1,h.now.get()),"wrong serial rejected");
        h.presence.refresh(h.now.addAndGet(1L));
        equal(null,h.presence.verifiedNoneForSubmit(
            10L,2L,"account-A",serial,h.now.get()),"in-flight GET does not grant POST");
        h.requests.get(1).reply.done(state("none","none","none",false,false),null);
        long next=h.presence.viewFor(10L,2L,"account-A").verifiedSerial;
        equal("1944608",h.presence.verifiedNoneForSubmit(
            10L,2L,"account-A",next,h.now.get()).trackIdB,"new exact GET reopens POST");
        equal(null,h.presence.verifiedNoneForSubmit(
            10L,2L,"account-A",next,h.now.addAndGet(60_001L)),"stale GET cannot POST");
    }

    private static void suggestRejectsWrongStatusStaleGetSwitchAndErrors() {
        Harness h=new Harness();
        h.presence.observe("1944608",1L,4L,"account-A",true);
        h.presence.refresh(h.now.get());
        h.requests.get(0).reply.done(state("none","pending","requested",false,false),null);
        long pending=h.presence.viewFor(1L,4L,"account-A").verifiedSerial;
        equal(null,h.presence.verifiedNoneForSubmit(1L,4L,"account-A",pending,h.now.get()),
            "pending request cannot POST");
        h.presence.refresh(h.now.addAndGet(1L));
        h.requests.get(1).reply.done(state("approved","none","approved",false,false),null);
        equal(null,h.presence.verifiedNoneForSubmit(1L,4L,"account-A",
            h.presence.viewFor(1L,4L,"account-A").verifiedSerial,h.now.get()),
            "approved audio cannot POST");
        h.presence.refresh(h.now.addAndGet(1L));
        h.requests.get(2).reply.done(state("none","none","none",false,false),null);
        long verified=h.presence.viewFor(1L,4L,"account-A").verifiedSerial;
        h.presence.refresh(h.now.addAndGet(1L));
        h.requests.get(3).reply.done(null,"network_error");
        equal(null,h.presence.verifiedNoneForSubmit(1L,4L,"account-A",verified,h.now.get()),
            "network failure retains UI only, never POST");
        h.presence.refresh(h.now.addAndGet(1L));
        h.requests.get(4).reply.done(state("none","none","none",false,false),null);
        verified=h.presence.viewFor(1L,4L,"account-A").verifiedSerial;
        h.presence.reassociateVerifiedSameSource("1944608",2L,4L,"account-A");
        equal(null,h.presence.verifiedNoneForSubmit(2L,4L,"account-A",verified,h.now.get()),
            "A-B-A/seek revision display retention cannot POST");
        h.presence.observe("54161223",3L,4L,"account-A",true);
        equal(null,h.presence.verifiedNoneForSubmit(3L,4L,"account-A",verified,h.now.get()),
            "different original Source cannot reuse GET");
        h.presence.observe("1944608",4L,5L,"account-B",true);
        equal(null,h.presence.verifiedNoneForSubmit(4L,5L,"account-B",verified,h.now.get()),
            "another account cannot reuse GET");
    }

    private static Map<String,Object> state(
            String audio,String request,String combined,
            boolean canSuggest,boolean canUpload) {
        Map<String,Object> value=new HashMap<>();
        value.put("status",audio);
        value.put("request_status",request);
        value.put("state",combined);
        value.put("can_suggest",canSuggest);
        value.put("can_upload",canUpload);
        return value;
    }

    private static void equal(Object expected,Object actual,String message) {
        if(expected==null?actual!=null:!expected.equals(actual)) {
            throw new AssertionError(message+" expected="+expected+" actual="+actual);
        }
    }
}
