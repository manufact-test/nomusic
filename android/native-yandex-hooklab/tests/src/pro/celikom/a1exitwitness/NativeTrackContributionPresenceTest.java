package pro.celikom.a1exitwitness;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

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
        apiNoneAndAllIndependentStates();
        bothMarksCanBeVisibleTogether();
        unknownIdbNeverQueriesOrDisplays();
        lateGetAfterSongSwitchIsIgnored();
        successfulPostInvalidatesOlderGet();
        failedReadRemainsUnknown();
        accountAndOwnerChangesDropOldResponses();
        inconsistentPayloadFailsClosed();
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
        equal(true,invalidated.refreshing,"refresh remains pending while exact ID-B is rechecked");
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
