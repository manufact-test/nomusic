package pro.celikom.a1exitwitness;

import java.util.ArrayList;

/** Deterministic API callbacks: no Android runtime or music hooks required. */
public final class NativeWindowSongPresenceTest {
    private static int cases;
    private static void check(boolean ok,String message) {
        cases++;
        if(!ok)throw new AssertionError(message);
    }

    private static final class Pending {
        final String id;
        final NativeWindowSongPresence.Reply reply;
        Pending(String id,NativeWindowSongPresence.Reply reply) {
            this.id=id;this.reply=reply;
        }
        void done(String status) {reply.done(status,"");}
        void fail(String error) {reply.done(null,error);}
    }

    private static final class FakeApi implements NativeWindowSongPresence.Provider {
        final ArrayList<Pending> calls=new ArrayList<>();
        @Override public void query(String id,NativeWindowSongPresence.Reply reply) {
            calls.add(new Pending(id,reply));
        }
        Pending last() {return calls.get(calls.size()-1);}
        int count() {return calls.size();}
    }

    private static String status(NativeWindowSongPresence c) {return c.view().status;}
    private static void checking(NativeWindowSongPresence c) {
        check("checking".equals(status(c))&&c.view().refreshing,
            "In-flight request must be checking and fail closed");
    }

    public static void main(String[] args) {
        FakeApi api=new FakeApi();
        int[] notifications={0};
        NativeWindowSongPresence c=new NativeWindowSongPresence(
            api,()->notifications[0]++);
        c.observe(null,null,0,1,true);
        check("unknown".equals(status(c))&&api.count()==0,
            "Missing selected song cannot be queried");
        c.observe("100",null,1,1,false);
        check("unknown".equals(status(c))&&api.count()==0,
            "Unsigned account cannot query or enable actions");
        c.observe("100",null,1,1,true);
        checking(c);
        check(api.count()==1&&"100".equals(api.last().id),
            "Displayed UI track ID is the primary server presence key");
        api.last().done("approved");
        check("approved".equals(status(c))&&notifications[0]>0,
            "Approved from backend is applied to displayed song");
        c.observe("100",null,1,1,true);
        check(api.count()==1,"Duplicate/pause/buffering/stateSequence cannot repoll");
        c.refresh();
        checking(c);
        check(api.count()==2,"Explicit refresh sends one new request");
        api.calls.get(0).done("none");
        checking(c);
        api.calls.get(1).done("pending");
        check("pending".equals(status(c)),"Later valid refresh wins");

        // A -> B -> A never resurrects the first A response or its status.
        c.observe("200",null,2,1,true);
        Pending b=api.last();
        checking(c);
        c.observe("100",null,3,1,true);
        Pending aNew=api.last();
        checking(c);
        b.done("approved");
        checking(c);
        aNew.done("none");
        check("none".equals(status(c)),"New A must use a fresh server result");
        check(c.matches("100",3,1)&&!c.matches("100",1,1),
            "Revision is part of the window action permission fence");

        // 16 switches including My Wave own/pending/ordinary songs.
        ArrayList<Pending> old=new ArrayList<>();
        for(int i=0;i<16;i++) {
            c.observe(String.valueOf(300+i),null,4+i,1,true);
            checking(c);
            old.add(api.last());
        }
        for(int i=0;i<15;i++)old.get(i).done(i%2==0?"approved":"pending");
        checking(c);
        old.get(15).done("approved");
        check("approved".equals(status(c)),"Final My Wave own song takes its own status");
        c.observe("500",null,20,1,true);
        api.last().done("none");
        check("none".equals(status(c)),"Ordinary My Wave song is not approved by predecessor");
        c.observe("501",null,21,1,true);
        api.last().done("pending");
        check("pending".equals(status(c)),"Reviewing My Wave song has pending state");

        // An existing exact per-revision Publisher association is ONLY an API
        // alias for this already-visible song; no title/artist/time guesses.
        c.observe("600","900",22,1,true);
        Pending primary=api.last();
        check("600".equals(primary.id),"MediaSession UI ID is queried first");
        primary.done("none");
        Pending alias=api.last();
        check("900".equals(alias.id),"Only exact publisher alias is queried second");
        checking(c);
        alias.done("approved");
        check("approved".equals(status(c)),
            "Own approved version under the proven alias wins over UI none");

        c.observe("601","901",23,1,true);
        api.last().done("none");
        api.last().done("pending");
        check("pending".equals(status(c)),"Second confirmed key pending is honored");
        c.observe("602","902",24,1,true);
        api.last().done("none");
        api.last().fail("http_5xx");
        check("unknown".equals(status(c))&&!c.view().refreshing,
            "Alias failure plus none must not claim no version");

        // Pending after successful upload/request is not replaced by a delayed
        // pre-submission API response, nor by a same-song alias arriving later.
        c.observe("700",null,25,1,true);
        Pending beforeSubmit=api.last();
        c.markPending("700",25,1);
        check("pending".equals(status(c)),"Successful submission locks actions");
        beforeSubmit.done("none");
        check("pending".equals(status(c)),"Pre-submission NONE is stale");
        c.observe("700","970",25,1,true);
        api.last().done("none");
        api.last().done("none");
        check("pending".equals(status(c)),
            "Same displayed revision preserves local pending across exact alias arrival");

        c.observe("710",null,26,1,true);
        api.last().done("approved");
        c.markPending("710",26,1);
        check("approved".equals(status(c)),
            "Late submit completion cannot downgrade a server approval");
        c.observe("720",null,27,1,true);
        api.last().fail("http_429");
        check("unknown".equals(status(c))&&c.view().label(true).contains("ограничена"),
            "API error stays unknown with useful text");

        // Bad ID, session/account switch and delayed old-epoch callbacks fail shut.
        c.observe("not-a-yandex-track",null,28,1,true);
        check("unknown".equals(status(c))&&!c.view().refreshing,
            "Noncanonical visible ID cannot be guessed from metadata");
        c.observe("800",null,29,1,true);
        Pending oldOwner=api.last();
        c.observe("800",null,29,2,true);
        Pending newOwner=api.last();
        oldOwner.done("approved");
        checking(c);
        newOwner.done("none");
        check("none".equals(status(c)),"Owner epoch invalidates prior owner response");
        c.observe("800",null,29,2,false);
        check("unknown".equals(status(c))&&c.view().label(false).contains("Войдите"),
            "Logout discards permission and labels");
        c.observe("801",null,30,3,true);
        Pending closing=api.last();
        c.close();
        closing.done("approved");
        check(!c.matches("801",30,3)&&!"approved".equals(status(c)),
            "Closing window invalidates in-flight callbacks");

        System.out.println("PASS: "+cases+" window-current-song presence checks; "
            +"ordinary/approved/pending My Wave; 16 transitions; A-B-A; alias; stale; "
            +"revision; owner epoch; refresh; pending; logout; close");
    }
}
