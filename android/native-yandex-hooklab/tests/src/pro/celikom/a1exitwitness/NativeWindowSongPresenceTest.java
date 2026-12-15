package pro.celikom.a1exitwitness;

import java.util.ArrayList;

/** Contract regression: MediaSession ID alone must NEVER authorize a NONE. */
public final class NativeWindowSongPresenceTest {
    private static int assertions;
    private static void check(boolean value,String message) {
        assertions++;
        if(!value)throw new AssertionError(message);
    }

    private static final class Pending {
        final String publisherId;
        final NativeWindowSongPresence.Reply reply;
        Pending(String id,NativeWindowSongPresence.Reply reply) {
            publisherId=id;this.reply=reply;
        }
        void done(String status) {reply.done(status,"");}
        void fail(String error) {reply.done(null,error);}
    }

    private static final class FakeApi implements NativeWindowSongPresence.Provider {
        final ArrayList<Pending> calls=new ArrayList<>();
        @Override public void query(String id,NativeWindowSongPresence.Reply reply) {
            calls.add(new Pending(id,reply));
        }
        Pending last(){return calls.get(calls.size()-1);}
        int count(){return calls.size();}
    }

    private static String status(NativeWindowSongPresence c) {return c.view().status;}
    private static void checking(NativeWindowSongPresence c) {
        check("checking".equals(status(c))&&c.view().refreshing,
            "Publisher status in flight must be checking and fail closed");
    }

    public static void main(String[] args) {
        FakeApi api=new FakeApi();
        int[] notifications={0};
        NativeWindowSongPresence c=new NativeWindowSongPresence(
            api,()->notifications[0]++);
        c.observe(null,null,0,1,true);
        check("unknown".equals(status(c))&&api.count()==0,
            "No visible song must not make an API request");
        c.observe("100",null,1,1,false);
        check("unknown".equals(status(c))&&api.count()==0,
            "Logged-out account must not make an API request");

        // This was the exact 24025547 regression: a valid numeric MediaSession
        // ID gets NONE while the approved version is catalogued under another ID.
        c.observe("100",null,1,1,true);
        check("unknown".equals(status(c))&&api.count()==0,
            "No exact Publisher ID: NEVER query MediaSession ID and claim NONE");
        check(c.view().label(true).equals("Проверяем наличие версии CELIKOM…"),
            "Missing proof uses the shared non-committal label");
        c.refresh();
        check(api.count()==0&&"unknown".equals(status(c)),
            "Manual refresh cannot invent an authoritative Publisher ID");
        c.observe("100","900",1,1,true);
        checking(c);
        check(api.count()==1&&"900".equals(api.last().publisherId),
            "Only the exact publisher ID may reach the catalogue API");
        api.last().done("approved");
        check("approved".equals(status(c)),
            "Approved Publisher catalogue entry wins over unrelated MediaSession NONE");
        check(c.view().label(true).equals("Версия песни CELIKOM доступна для подмены"),
            "Approved wording must match Chrome/desktop");
        check(notifications[0]>0,"Status result must notify the UI");
        c.observe("100","900",1,1,true);
        check(api.count()==1,"Duplicate media state does not repeat the API read");
        c.refresh();
        checking(c);
        check(api.count()==2,"Explicit refresh sends a new Publisher-only request");
        Pending stale=api.calls.get(0);
        stale.done("none");
        checking(c);
        api.last().done("pending");
        check("pending".equals(status(c)),"Fresh verified response replaces prior result");
        check(c.view().label(true).equals("Версия песни CELIKOM на проверке"),
            "Pending wording must match Chrome/desktop");

        // The same song may reappear, but its OLD reply may not unlock buttons.
        c.observe("200","920",2,1,true);
        Pending b=api.last();
        checking(c);
        c.observe("100","900",3,1,true);
        Pending aNew=api.last();
        checking(c);
        b.done("approved");
        checking(c);
        aNew.done("none");
        check("none".equals(status(c))&&c.matches("100",3,1)
                &&!c.matches("100",1,1),
            "A -> B -> A requires fresh Publisher result and exact new revision");
        check(c.view().label(true).equals("Версия песни CELIKOM ещё не загружена"),
            "NONE wording must match Chrome/desktop");
        // A new MediaSession song must not inherit the previous approved status.
        c.observe("210",null,4,1,true);
        check("unknown".equals(status(c))&&api.count()==4,
            "Unproven My Wave song must stay unknown, never inherit approved/NONE");

        // Sixteen My Wave changes, with the old callbacks delivered backwards.
        ArrayList<Pending> oldReplies=new ArrayList<>();
        for(int i=0;i<16;i++) {
            c.observe(String.valueOf(300+i),String.valueOf(900+i),5+i,1,true);
            checking(c);
            oldReplies.add(api.last());
        }
        for(int i=0;i<15;i++)oldReplies.get(i).done(i%2==0?"approved":"none");
        checking(c);
        oldReplies.get(15).done("approved");
        check("approved".equals(status(c)),
            "The final My Wave own song gets its OWN approved status");
        c.observe("500","950",21,1,true);
        api.last().done("none");
        check("none".equals(status(c)),
            "My Wave ordinary song is NONE only after exact publisher proof");
        c.observe("501","951",22,1,true);
        api.last().done("pending");
        check("pending".equals(status(c)),
            "My Wave reviewing song gets the exact pending state");

        // Identity arrives late and differs from the numeric UI ID.
        c.observe("600",null,23,1,true);
        int before=api.count();
        check("unknown".equals(status(c))&&api.count()==before,
            "Unbound ID cannot be sent even when syntactically numeric");
        c.observe("600","960",23,1,true);
        check("960".equals(api.last().publisherId),
            "Late exact Publisher ID launches a status-only query");
        api.last().fail("http_5xx");
        check("unknown".equals(status(c))&&!c.view().refreshing,
            "HTTP failure is UNKNOWN, not a fake NONE");

        // Same displayed song / same revision with a corrected Publisher ID:
        // the older catalogue answer must not authorize the newly bound ID.
        c.observe("699","969",230,1,true);
        Pending wrongPublisher=api.last();
        c.observe("699","968",230,1,true);
        Pending correctedPublisher=api.last();
        check(!c.matchesPublisher("699","969",230,1)
                &&c.matchesPublisher("699","968",230,1),
            "Publisher correction must invalidate the previous status identity");
        wrongPublisher.done("none");
        checking(c);
        correctedPublisher.done("approved");
        check("approved".equals(status(c)),
            "Only the new publisher key may apply to same revision");

        // Pending belongs to one exact catalogue ID, never merely UI revision.
        c.observe("700","970",24,1,true);
        Pending beforeSubmit=api.last();
        c.markPending("700",24,1);
        check("pending".equals(status(c)),"Successful submission locks actions");
        beforeSubmit.done("none");
        check("pending".equals(status(c)),"Old pre-submission NONE is stale");
        int queryCount=api.count();
        c.observe("700","970",24,1,true);
        check("pending".equals(status(c))&&api.count()==queryCount,
            "Repeated same-ID observation preserves valid submitted pending");
        c.observe("700","971",24,1,true);
        checking(c);
        api.last().done("none");
        check("none".equals(status(c)),
            "New exact Publisher ID must not inherit previous row's pending");
        c.observe("710","980",25,1,true);
        api.last().done("approved");
        c.markPending("710",25,1);
        check("approved".equals(status(c)),
            "Successful approval cannot be downgraded by late submit");
        c.observe("720","990",26,1,true);
        api.last().fail("http_429");
        check("unknown".equals(status(c))
                &&c.view().label(true).contains("ограничена"),
            "Rate limit has no fake NONE and retains established error text");

        // Validate account change and old callback dropping.
        c.observe("not-a-yandex-track","999",27,1,true);
        check("unknown".equals(status(c))&&!c.view().refreshing,
            "Missing displayed canonical ID is not a valid status target");
        c.observe("800","1000",28,1,true);
        Pending oldOwner=api.last();
        c.observe("800","1000",28,2,true);
        Pending newOwner=api.last();
        oldOwner.done("approved");
        checking(c);
        newOwner.done("none");
        check("none".equals(status(c)),
            "Owner epoch invalidates prior status callbacks");
        c.observe("800","1000",28,2,false);
        check("unknown".equals(status(c))&&c.view().label(false).contains("Войдите"),
            "Logout discards state and disables actions");
        c.observe("801","1001",29,3,true);
        Pending closing=api.last();
        c.close();
        closing.done("approved");
        check(!c.matches("801",29,3)&&!"approved".equals(status(c)),
            "Closed window must not apply late responses");

        System.out.println("PASS: "+assertions+" publisher-only presence checks, "
            +"numeric MediaSession mismatch, original labels, A-B-A, My Wave "
            +"16 switches, stale callback/owner/logout/close/refresh");
    }
}
