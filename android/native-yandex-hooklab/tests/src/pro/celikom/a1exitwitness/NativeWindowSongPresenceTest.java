package pro.celikom.a1exitwitness;

import java.util.ArrayList;

/** A1-491: only proven publisher identities are actionable; unknown MediaSession IDs fail closed. */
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

    private static final class AsyncMetadataRequest {
        final String path;
        final NativeWindowSongPresence.MetadataReply callback;
        boolean delivered;
        AsyncMetadataRequest(String path,NativeWindowSongPresence.MetadataReply callback) {
            this.path=path;this.callback=callback;
        }
        void done(String publisher,String status,String error) {
            if(delivered)throw new AssertionError("Double completion of one HTTP attempt");
            delivered=true;callback.done(publisher,status,error);
        }
    }

    private static String status(NativeWindowSongPresence c) {return c.view().status;}
    private static void checking(NativeWindowSongPresence c) {
        check("checking".equals(status(c))&&c.view().refreshing,
            "Publisher status in flight must be checking and fail closed");
    }

    private static void testSourceIdentityStatusGate() {
        NativeWindowSongPresence.View approved=new NativeWindowSongPresence.View("approved",false,"");
        NativeWindowSongPresence.View pending=new NativeWindowSongPresence.View("pending",false,"");
        NativeWindowSongPresence.View none=new NativeWindowSongPresence.View("none",false,"");
        NativeWindowSongPresence.View checking=new NativeWindowSongPresence.View("approved",true,"");
        check("approved".equals(NativeWindowSongPresence.statusForCurrentIdentity(approved,true)),
            "exact source-bound public ID keeps the approved catalogue status");
        check("pending".equals(NativeWindowSongPresence.statusForCurrentIdentity(pending,true)),
            "exact source-bound public ID keeps the pending catalogue status");
        check("unknown".equals(NativeWindowSongPresence.statusForCurrentIdentity(approved,false)),
            "metadata-only APPROVED cannot become the visible current-song status");
        check("unknown".equals(NativeWindowSongPresence.statusForCurrentIdentity(pending,false)),
            "metadata-only PENDING cannot become the visible current-song status");
        check("none".equals(NativeWindowSongPresence.statusForCurrentIdentity(none,false)),
            "metadata NOT_INDEXED may still report that no CELIKOM version is indexed");
        check("checking".equals(NativeWindowSongPresence.statusForCurrentIdentity(checking,false)),
            "a refresh remains checking instead of reusing an unverified positive status");
    }

    public static void main(String[] args) {
        testSourceIdentityStatusGate();
        check("none".equals(NativeWindowSongPresence.exactCatalogueStatus(
                "none","pending","requested")),
            "An already submitted proposal must not become an uploaded audio version");
        check("approved".equals(NativeWindowSongPresence.exactCatalogueStatus(
                "approved","none","approved")),
            "Pending request normalization must not overwrite approved audio status");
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
        check(c.view().label(true).equals("Не удалось проверить версию песни CELIKOM"),
            "Unknown identity must use the existing CELIKOM lookup-error label");
        c.refresh();
        check(api.count()==0&&"unknown".equals(status(c)),
            "Manual refresh cannot invent an authoritative Publisher ID");
        c.observe("100","90000",1,1,true);
        checking(c);
        check(api.count()==1&&"90000".equals(api.last().publisherId),
            "Only the exact publisher ID may reach the catalogue API");
        api.last().done("approved");
        check("approved".equals(status(c)),
            "Approved Publisher catalogue entry wins over unrelated MediaSession NONE");
        check(c.view().label(true).equals("Версия песни CELIKOM доступна для подмены"),
            "Approved wording must match Chrome/desktop");
        check(notifications[0]>0,"Status result must notify the UI");
        c.observe("100","90000",1,1,true);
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
        c.observe("200","92000",2,1,true);
        Pending b=api.last();
        checking(c);
        c.observe("100","90000",3,1,true);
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
            c.observe(String.valueOf(300+i),String.valueOf(90000+i),5+i,1,true);
            checking(c);
            oldReplies.add(api.last());
        }
        for(int i=0;i<15;i++)oldReplies.get(i).done(i%2==0?"approved":"none");
        checking(c);
        oldReplies.get(15).done("approved");
        check("approved".equals(status(c)),
            "The final My Wave own song gets its OWN approved status");
        c.observe("500","95000",21,1,true);
        api.last().done("none");
        check("none".equals(status(c)),
            "My Wave ordinary song is NONE only after exact publisher proof");
        c.observe("501","95100",22,1,true);
        api.last().done("pending");
        check("pending".equals(status(c)),
            "My Wave reviewing song gets the exact pending state");

        // Identity arrives late and differs from the numeric UI ID.
        c.observe("600",null,23,1,true);
        int before=api.count();
        check("unknown".equals(status(c))&&api.count()==before,
            "Unbound ID cannot be sent even when syntactically numeric");
        c.observe("600","96000",23,1,true);
        check("96000".equals(api.last().publisherId),
            "Late exact Publisher ID launches a status-only query");
        api.last().fail("http_5xx");
        check("unknown".equals(status(c))&&!c.view().refreshing,
            "HTTP failure is UNKNOWN, not a fake NONE");

        // Same displayed song / same revision with a corrected Publisher ID:
        // the older catalogue answer must not authorize the newly bound ID.
        c.observe("699","96900",230,1,true);
        Pending wrongPublisher=api.last();
        c.observe("699","96800",230,1,true);
        Pending correctedPublisher=api.last();
        check(!c.matchesPublisher("699","96900",230,1)
                &&c.matchesPublisher("699","96800",230,1),
            "Publisher correction must invalidate the previous status identity");
        wrongPublisher.done("none");
        checking(c);
        correctedPublisher.done("approved");
        check("approved".equals(status(c)),
            "Only the new publisher key may apply to same revision");

        // Pending belongs to one exact catalogue ID, never merely UI revision.
        c.observe("700","97000",24,1,true);
        Pending beforeSubmit=api.last();
        c.markPending("700",24,1);
        check("pending".equals(status(c)),"Successful submission locks actions");
        beforeSubmit.done("none");
        check("pending".equals(status(c)),"Old pre-submission NONE is stale");
        int queryCount=api.count();
        c.observe("700","97000",24,1,true);
        check("pending".equals(status(c))&&api.count()==queryCount,
            "Repeated same-ID observation preserves valid submitted pending");
        c.observe("700","97100",24,1,true);
        checking(c);
        api.last().done("none");
        check("none".equals(status(c)),
            "New exact Publisher ID must not inherit previous row's pending");
        c.observe("710","98000",25,1,true);
        api.last().done("approved");
        c.markPending("710",25,1);
        check("approved".equals(status(c)),
            "Successful approval cannot be downgraded by late submit");
        c.observe("720","99000",26,1,true);
        api.last().fail("http_429");
        check("unknown".equals(status(c))
                &&c.view().label(true).contains("ограничена"),
            "Rate limit has no fake NONE and retains established error text");

        // Validate account change and old callback dropping.
        c.observe("not-a-yandex-track","99900",27,1,true);
        checking(c);
        check("99900".equals(api.last().publisherId),
            "An exact Publisher ID is valid despite a noncanonical displayed UI ID");
        api.last().done("approved");
        check("approved".equals(status(c)),
            "A noncanonical UI ID must not mask proved catalogue approval");
        c.observe("800","10000",28,1,true);
        Pending oldOwner=api.last();
        c.observe("800","10000",28,2,true);
        Pending newOwner=api.last();
        oldOwner.done("approved");
        checking(c);
        newOwner.done("none");
        check("none".equals(status(c)),
            "Owner epoch invalidates prior status callbacks");
        c.observe("800","10000",28,2,false);
        check("unknown".equals(status(c))&&c.view().label(false).contains("Войдите"),
            "Logout discards state and disables actions");
        c.observe("801","10010",29,3,true);
        Pending closing=api.last();
        c.close();
        closing.done("approved");
        check(!c.matches("801",29,3)&&!"approved".equals(status(c)),
            "Closed window must not apply late responses");

        // Metadata fallback belongs only to the status UI, never the audio owner.
        final ArrayList<NativeWindowSongPresence.MetadataReply> metadataReplies
            =new ArrayList<>();
        final ArrayList<String> metadataQueries=new ArrayList<>();
        NativeWindowSongPresence.Provider metadataResolveApi=
            new NativeWindowSongPresence.Provider() {
                @Override public void query(String id,NativeWindowSongPresence.Reply reply) {
                    throw new AssertionError("Metadata fallback must not use MediaSession ID");
                }
                @Override public void resolve(String title,String artist,String album,
                        long duration,NativeWindowSongPresence.MetadataReply reply) {
                    metadataQueries.add(title+"|"+artist+"|"+album+"|"+duration);
                    metadataReplies.add(reply);
                }
            };
        NativeWindowSongPresence fallback=new NativeWindowSongPresence(
            metadataResolveApi,()->{});
        fallback.observe("media-session-5000",null,100,1,true,
            "Трек","Артист","Альбом",185000);
        checking(fallback);
        check(metadataQueries.size()==1&&metadataQueries.get(0)
                .equals("Трек|Артист|Альбом|185000"),
            "Missing Publisher ID triggers only status-side metadata resolver");
        metadataReplies.get(0).done("91000","approved","");
        check("approved".equals(status(fallback))
                &&fallback.matchesPublisher("media-session-5000","91000",100,1),
            "Unique catalogue metadata may display approved on this exact revision");
        fallback.observe("other-media-session",null,101,1,true,
            "Другая","Артист","Альбом",185000);
        checking(fallback);
        NativeWindowSongPresence.MetadataReply oldMetadata=metadataReplies.get(1);
        fallback.observe("media-session-5000",null,102,1,true,
            "Трек","Артист","Альбом",185000);
        checking(fallback);
        oldMetadata.done("91001","none","");
        checking(fallback);
        check(fallback.publisherForStatus("media-session-5000",102,1)==null,
            "A-B-A cannot inherit metadata resolver result from prior revision");
        metadataReplies.get(2).done("91000","none","");
        check("none".equals(status(fallback))&&fallback.matchesPublisher(
            "media-session-5000","91000",102,1),
            "Fresh current metadata catalogue NONE gives current checked ID");
        check(!fallback.observe("media-session-5000",null,102,1,true,
                "Трек","Артист","Альбом",185000),
            "Repeated same displayed snapshot cannot launch duplicate metadata HTTP");
        fallback.observe("media-session-5002",null,103,1,true,"Нет в каталоге","Артист","",185000);
        checking(fallback);
        metadataReplies.get(3).done(null,"unknown","not_indexed");
        check("none".equals(status(fallback))
                &&fallback.publisherForStatus("media-session-5002",103,1)==null,
            "Definitive NOT_INDEXED is a catalogue NONE without inventing a public ID");
        check("Версия песни CELIKOM ещё не загружена".equals(fallback.view().label(true)),
            "NOT_INDEXED is shown as no CELIKOM version while the song remains identified");
        check(!NativeWindowSongPresence.allowsSuggest(status(fallback),
                fallback.view().refreshing,true,true,false,true,false,false),
            "NOT_INDEXED must not unlock Suggest without a verified catalogue ID");
        check(!fallback.view().refreshing
                &&!fallback.view().label(true).contains("Проверяем"),
            "Unknown metadata match must not display endless checking");
        fallback.observe("media-session-5003",null,104,1,true,"Два издания","Артист","",185000);
        metadataReplies.get(4).done(null,"unknown","ambiguous");
        check("unknown".equals(status(fallback))
                &&fallback.publisherForStatus("media-session-5003",104,1)==null,
            "Ambiguous metadata cannot authorize arbitrary publisher key");
        check("Не удалось проверить версию песни CELIKOM".equals(fallback.view().label(true)),
            "Ambiguous metadata must reuse the existing CELIKOM lookup-error label");
        fallback.observe("media-session-5004",null,105,1,true,"Кандидат","Артист","Альбом",185000);
        NativeWindowSongPresence.MetadataReply switchedOwner=metadataReplies.get(5);
        fallback.observe("media-session-5004",null,105,2,true,"Кандидат","Артист","Альбом",185000);
        switchedOwner.done("91004","none","");
        checking(fallback);
        metadataReplies.get(6).done("91004","pending","");
        check("pending".equals(status(fallback))
                &&fallback.publisherForStatus("media-session-5004",105,1)==null,
            "Account generation must reject prior user metadata replies");
        fallback.markPending("media-session-5004",105,2);
        check("pending".equals(status(fallback)),"Successful metadata-bound submit locks CTA");
        fallback.observe("media-session-5004",null,105,2,true,
            "Кандидат другой","Артист","Альбом",185000);
        checking(fallback);
        metadataReplies.get(7).done("91005","none","");
        check("none".equals(status(fallback))
                &&fallback.matchesPublisher("media-session-5004","91005",105,2),
            "revised metadata in same displayed revision must clear old pending");
        // Unknown/failed lookups must terminate checking and never return NONE.
        fallback.observe("unicode-&&-О'Коннор",null,106,2,true,
            "Июль & Дождь","O'Connor","",198000);
        checking(fallback);
        check(metadataQueries.get(metadataQueries.size()-1).equals(
                "Июль & Дождь|O'Connor||198000"),
            "Unicode and empty album stay intact as displayed metadata");
        metadataReplies.get(metadataReplies.size()-1).done(null,null,"http_5xx");
        check("unknown".equals(status(fallback))&&!fallback.view().refreshing,
            "5xx is a bounded fail-closed UNKNOWN, never NONE or endless CHECKING");
        fallback.observe("metadata-no-session-identifier",null,107,2,true,
            "Июль & Дождь","O'Connor","",198000);
        checking(fallback);
        metadataReplies.get(metadataReplies.size()-1).done("91008","pending","");
        check("pending".equals(status(fallback))
                &&fallback.matchesPublisher("metadata-no-session-identifier","91008",107,2),
            "Pending works without a canonical displayed ID");
        fallback.close();
        check(!fallback.matches("metadata-no-session-identifier",107,2),
            "Closed status resolver does not own stale song");

        // Both owner scenarios must be diagnosable in one runtime/export:
        // a checked My Wave catalogue miss and «Хлоп-хлоп» mismatch.
        check("METADATA_WITH_ALBUM".equals(
                NativeWindowSongPresence.statusInputAudit(true,true,false,
                    "Случайная песня","Исполнитель","Альбом",185000)),
            "My Wave with complete metadata and no publisher ID follows metadata resolver");
        check("METADATA_EMPTY_ALBUM".equals(
                NativeWindowSongPresence.statusInputAudit(true,true,false,
                    "Случайная песня","Исполнитель","",185000)),
            "My Wave missing album must be distinguishable from a network failure");
        check("METADATA_MISSING_TITLE".equals(
                NativeWindowSongPresence.statusInputAudit(true,true,false,
                    "","Исполнитель","Альбом",185000)),
            "Missing title makes metadata lookup ineligible");
        check("METADATA_MISSING_ARTIST".equals(
                NativeWindowSongPresence.statusInputAudit(true,true,false,
                    "Песня","","Альбом",185000)),
            "Missing artist makes metadata lookup ineligible");
        check("METADATA_INVALID_DURATION".equals(
                NativeWindowSongPresence.statusInputAudit(true,true,false,
                    "Песня","Исполнитель","Альбом",0L)),
            "Invalid duration makes metadata lookup ineligible");
        check("EXACT_TRACK_ID".equals(
                NativeWindowSongPresence.statusInputAudit(true,true,true,
                    "Песня","Исполнитель","",185000)),
            "Exact Publisher status lookup must remain distinct from metadata-only");
        check("SIGNED_OUT".equals(
                NativeWindowSongPresence.statusInputAudit(false,true,false,
                    "Песня","Исполнитель","",185000)),
            "Signed-out My Wave cannot do status catalogue requests");
        check("NO_VISIBLE_SONG".equals(
                NativeWindowSongPresence.statusInputAudit(true,false,false,
                    "","","",0L)),
            "No visible track must not be interpreted as a missing CELIKOM version");

        // A unique catalogue match is positive proof; a numeric MediaSession
        // ID alone is NOT proof that this is the same Yandex publisher ID.
        final ArrayList<NativeWindowSongPresence.MetadataReply> numericReplies
            =new ArrayList<>();
        final ArrayList<Pending> numericQueries=new ArrayList<>();
        NativeWindowSongPresence.Provider numericApi=new NativeWindowSongPresence.Provider() {
            @Override public void query(String id,NativeWindowSongPresence.Reply reply) {
                numericQueries.add(new Pending(id,reply));
            }
            @Override public void resolve(String title,String artist,String album,long duration,
                    NativeWindowSongPresence.MetadataReply reply) {
                numericReplies.add(reply);
            }
        };
        NativeWindowSongPresence numeric=new NativeWindowSongPresence(numericApi,()->{});
        numeric.observe("12345",null,108,2,true,"Числовой ID","Артист","Альбом",185000);
        checking(numeric);
        check(numericReplies.size()==1&&numericQueries.isEmpty(),
            "Canonical song still checks existing catalogue metadata first");
        numericReplies.get(0).done("91009","approved","");
        check("approved".equals(status(numeric))
                &&numeric.matchesPublisher("12345","91009",108,2),
            "Unique catalogue metadata keeps its canonical service_track_id and APPROVED status");

        numeric.observe("12346",null,109,2,true,"Чужая песня","Артист","Альбом",185000);
        checking(numeric);
        numericReplies.get(1).done(null,"unknown","not_indexed");
        check("none".equals(status(numeric))&&numericQueries.isEmpty()
                &&numeric.publisherForStatus("12346",109,2)==null,
            "A definitive metadata miss returns NONE without querying internal MediaSession ID");
        check(!NativeWindowSongPresence.allowsSuggest(status(numeric),
                numeric.view().refreshing,true,true,false,true,false,false),
            "Metadata-only NONE without a public ID keeps Suggest and Upload locked");

        // 24025560 owner audio is frozen. This audit reports exact field
        // disagreement for the known catalogue reference but MUST NOT grant
        // status or ID by itself; the actual metadata resolver still runs first.
        check("K42498648_T1_A1_L1_D1_E0".equals(
                NativeWindowSongPresence.known42498648MetadataAudit(
                    "Хлоп-Хлоп","GUF, Птаха","Город дорог",163360)),
            "All exact reference fields must compare equal");
        check("K42498648_T1_A0_L1_D1_E0".equals(
                NativeWindowSongPresence.known42498648MetadataAudit(
                    "Хлоп-Хлоп","Птаха, Guf","Город дорог",163360)),
            "Artist reordering/casing is recorded as a mismatch, not guessed");
        check("K42498648_T1_A1_L0_D1_E1".equals(
                NativeWindowSongPresence.known42498648MetadataAudit(
                    "Хлоп-Хлоп","GUF, Птаха","",163360)),
            "Absent runtime album must be distinguishable from a correct album");
        check("K42498648_T0_A1_L1_D0_E0".equals(
                NativeWindowSongPresence.known42498648MetadataAudit(
                    "Хлоп-хлоп","GUF, Птаха","Город дорог",165000)),
            "Changed case and out-of-tolerance duration must not be silently normalized");
        check("K42498648_T1_A1_L1_D1_E0".equals(
                NativeWindowSongPresence.known42498648MetadataAudit(
                    " Хлоп-Хлоп "," GUF, Птаха "," Город дорог ",163360)),
            "Diagnostic trims fields exactly like the real observer");
        numeric.observe("42498648",null,110,2,true,
            "Хлоп-Хлоп","Птаха, GUF","Город дорог",163360);
        numericReplies.get(2).done(null,"unknown","not_indexed");
        check("none".equals(status(numeric))&&numericQueries.isEmpty()
                &&numeric.publisherForStatus("42498648",110,2)==null,
            "Known metadata miss cannot promote the displayed numeric ID to a public key");
        check(!NativeWindowSongPresence.allowsSuggest(status(numeric),
                numeric.view().refreshing,true,true,false,true,false,false),
            "A numeric MediaSession ID alone never unlocks Suggest or Upload");

        numeric.observe("12347",null,111,2,true,
            "Другая песня","Артист","Альбом",163360);
        numericReplies.get(3).done(null,"unknown","not_indexed");
        check("none".equals(status(numeric))&&numericQueries.isEmpty()
                &&numeric.publisherForStatus("12347",111,2)==null,
            "A new metadata NOT_INDEXED result remains NONE without a public ID");

        // A1-405: resolve any two-credit order using only the already-shown
        // metadata and the catalogue's unique-row response, not MediaSession ID.
        final ArrayList<String> artistPaths=new ArrayList<>();
        final int[] unsafeIdFallback={0};
        NativeWindowSongPresence.Provider creditsApi=new NativeWindowSongPresence.Provider() {
            @Override public void query(String id,NativeWindowSongPresence.Reply reply) {
                unsafeIdFallback[0]++;
                throw new AssertionError("A known catalogue row must preempt numeric fallback");
            }
            @Override public void resolve(String t,String a,String al,long duration,
                    NativeWindowSongPresence.MetadataReply reply) {
                NativeWindowSongPresence.resolveMetadata((path,response)->{
                    artistPaths.add(path);
                    if(path.equals(NativeWindowSongPresence.metadataStatusPath(
                            "Хлоп-Хлоп","GUF, Птаха","Город дорог",163360))) {
                        response.done("42498648","approved","");
                    } else {
                        response.done(null,"unknown","not_indexed");
                    }
                },t,a,al,duration,reply);
            }
        };
        NativeWindowSongPresence credits=new NativeWindowSongPresence(creditsApi,()->{});
        credits.observe("280",null,120,2,true,
            "Хлоп-Хлоп","Птаха, GUF","Город дорог",163360);
        check("approved".equals(status(credits))
                &&"42498648".equals(credits.publisherForStatus("280",120,2))
                &&unsafeIdFallback[0]==0,
            "Two-credit reordered catalogue match must use its returned ID, never UI alias");
        check(!NativeWindowSongPresence.allowsSuggest(status(credits),
                credits.view().refreshing,true,true,false,true,true,false),
            "Approved reorder must keep CTA closed");
        check(artistPaths.size()>=2
                &&artistPaths.get(0).equals(NativeWindowSongPresence.metadataStatusPath(
                    "Хлоп-Хлоп","Птаха, GUF","Город дорог",163360)),
            "Raw exact query must be first and reversed credits follow serially");

        // Three-credit rotation works by the same rule, not by a track fixture
        // or hardcoded artist names. No 4+ factorial expansion.
        final String[] three=NativeWindowSongPresence.metadataStatusPaths(
            "Общий трек","Первый, Второй, Третий","Альбом",190000);
        check(java.util.Arrays.asList(three).contains(
                NativeWindowSongPresence.metadataStatusPath(
                    "Общий трек","Третий, Первый, Второй","Альбом",190000)),
            "Any of three comma-separated artists may arrive in another order");
        check(NativeWindowSongPresence.metadataStatusPaths(
                "Трек","Первый, Второй, Третий, Четвёртый","Альбом",190000).length<=3,
            "Four or more artists must not fan out into unbounded requests");
        for(String invalid:new String[]{"Первый, "," , Второй","Первый,,Второй",
                "Первый, Первый"}) {
            check(NativeWindowSongPresence.metadataStatusPaths(
                    "Трек",invalid,"Альбом",190000).length<=3,
                "Empty/duplicate artist credits must not be permuted");
        }

        // A1-502: definitive NOT_INDEXED never promotes the MediaSession ID
        // to a public Yandex key; a later exact source-bound ID remains usable.
        final int[] missingMetadataRequests={0};
        final ArrayList<String> missingExactIds=new ArrayList<>();
        NativeWindowSongPresence missing=new NativeWindowSongPresence(
            new NativeWindowSongPresence.Provider() {
                @Override public void query(String id,NativeWindowSongPresence.Reply reply) {
                    missingExactIds.add(id);
                    reply.done("none","");
                }
                @Override public void resolve(String t,String a,String al,long d,
                        NativeWindowSongPresence.MetadataReply reply) {
                    NativeWindowSongPresence.resolveMetadata((path,response)->{
                        missingMetadataRequests[0]++;
                        response.done(null,"unknown","not_indexed");
                    },t,a,al,d,reply);
                }
            },()->{});
        missing.observe("32100",null,121,2,true,
            "Новая песня","Второй, Первый","Новый альбом",210000);
        check(missingMetadataRequests[0]>=2&&missingExactIds.isEmpty()
                &&"none".equals(status(missing))
                &&missing.publisherForStatus("32100",121,2)==null,
            "GOLDEN My Wave: NOT_INDEXED returns NONE without querying internal MediaSession ID");
        check(!NativeWindowSongPresence.allowsSuggest(status(missing),
                missing.view().refreshing,true,true,false,true,false,false),
            "A metadata-only NONE without a public Yandex ID keeps Suggest locked");
        missing.observe("32100","981234",122,2,true,
            "Новая песня","Второй, Первый","Новый альбом",210000);
        check(missingExactIds.size()==1&&"981234".equals(missingExactIds.get(0))
                &&"none".equals(status(missing)),
            "New independently source-bound public ID is queried exactly");
        check(NativeWindowSongPresence.allowsSuggest(status(missing),
                missing.view().refreshing,true,true,false,true,true,false),
            "Verified source-bound real NONE retains Suggest/Upload");

        // Conflicting unique catalogue rows or transport errors are UNKNOWN;
        // never downgrade a known song to an actionable NONE.
        final int[] conflictHits={0};
        NativeWindowSongPresence conflict=new NativeWindowSongPresence(
            new NativeWindowSongPresence.Provider() {
                @Override public void query(String id,NativeWindowSongPresence.Reply reply) {
                    throw new AssertionError("Conflicting metadata must not use numeric fallback");
                }
                @Override public void resolve(String t,String a,String al,long d,
                        NativeWindowSongPresence.MetadataReply reply) {
                    NativeWindowSongPresence.resolveMetadata((path,response)->{
                        if(path.equals(NativeWindowSongPresence.metadataStatusPath(
                                t,"Б, А, В",al,d))) {
                            conflictHits[0]++;
                            response.done("85000","approved","");
                        } else if(path.equals(NativeWindowSongPresence.metadataStatusPath(
                                t,"В, А, Б",al,d))) {
                            conflictHits[0]++;
                            response.done("85001","none","");
                        } else {
                            response.done(null,"unknown","not_indexed");
                        }
                    },t,a,al,d,reply);
                }
            },()->{});
        conflict.observe("300",null,122,2,true,"Песня","А, Б, В","Альбом",180000);
        check(conflictHits[0]==2&&"unknown".equals(status(conflict))
                &&conflict.publisherForStatus("300",122,2)==null,
            "Conflicting artist-order matches must fail closed");
        // 24025564 production evidence: the display may carry a featured
        // artist suffix while the active catalogue stores the same artist
        // separately. The suffix is removable ONLY when artist credits prove it.
        final String[] featuredPaths=NativeWindowSongPresence.metadataStatusPaths(
            "Сверху видно всё (feat. TanDem Foundation)",
            "GUF, Tandem Foundation","Дома",233090);
        check(java.util.Arrays.asList(featuredPaths).contains(
            NativeWindowSongPresence.metadataStatusPath(
                "Сверху видно всё","GUF, Tandem Foundation","Дома",233090)),
            "Verified featured artist must resolve to the approved catalogue title");
        check(!java.util.Arrays.asList(NativeWindowSongPresence.metadataStatusPaths(
            "Сверху видно всё (feat. Другой артист)",
            "GUF, Tandem Foundation","Дома",233090)).contains(
                NativeWindowSongPresence.metadataStatusPath(
                    "Сверху видно всё","GUF, Tandem Foundation","Дома",233090)),
            "Uncredited featured artist is NOT a safe alias");

        // Real SQL has a year-qualified title with two adjacent spaces and no
        // album; current Yandex display adds a remaster suffix and album.
        // Querying exact legacy bytes remains bounded and duration/artist-pinned.
        final String[] remasterPaths=NativeWindowSongPresence.metadataStatusPaths(
            "Кокаин 2025 (Remastered)","Не будите спящих","Олд клаб",226920);
        check(java.util.Arrays.asList(remasterPaths).contains(
            NativeWindowSongPresence.metadataStatusPath(
                "Кокаин  2025","Не будите спящих","",226920)),
            "Year-qualified remaster candidate must preserve the production catalogue spelling");
        check(!java.util.Arrays.asList(NativeWindowSongPresence.metadataStatusPaths(
            "Кокаин 2025 (Live)","Не будите спящих","Олд клаб",226920)).contains(
                NativeWindowSongPresence.metadataStatusPath(
                    "Кокаин  2025","Не будите спящих","",226920)),
            "Live edition must never be treated as a remaster");
        check(!java.util.Arrays.asList(NativeWindowSongPresence.metadataStatusPaths(
            "Кокаин (Remastered)","Не будите спящих","Олд клаб",226920)).contains(
                NativeWindowSongPresence.metadataStatusPath(
                    "Кокаин","Не будите спящих","",226920)),
            "Edition qualifier without year must not lose album certainty");

        // A1-488: read-only production data proved that these two exact
        // approved CELIKOM rows exist even though Yandex may display an album
        // for the single and a different-edition suffix for the triple credit.
        final String[] auPaths=NativeWindowSongPresence.metadataStatusPaths(
            "Ау","10AGE, Ramil'","Ау",180872);
        check(java.util.Arrays.asList(auPaths).contains(
            NativeWindowSongPresence.metadataStatusPath(
                "Ау","10AGE, Ramil'","",180872)),
            "A1-488: same-title single with legacy empty catalogue album resolves");
        final String[] krilyaPaths=NativeWindowSongPresence.metadataStatusPaths(
            "Крылья (Другая версия)","SLIMUS, Ай-Q, IGNAT BEATZ",
            "Холодно",284400);
        check(java.util.Arrays.asList(krilyaPaths).contains(
            NativeWindowSongPresence.metadataStatusPath(
                "Крылья","SLIMUS, Ай-Q, IGNAT BEATZ","Холодно",284400)),
            "A1-488: edition suffix must preserve exact album, all credits and duration");
        check(!java.util.Arrays.asList(krilyaPaths).contains(
            NativeWindowSongPresence.metadataStatusPath(
                "Крылья","SLIMUS, Ай-Q","Мимими",272700)),
            "A1-488: second distinct approved Крылья cannot be merged with other edition");
        check(!java.util.Arrays.asList(NativeWindowSongPresence.metadataStatusPaths(
            "Крылья (Live)","SLIMUS, Ай-Q, IGNAT BEATZ",
            "Холодно",284400)).contains(
            NativeWindowSongPresence.metadataStatusPath(
                "Крылья","SLIMUS, Ай-Q, IGNAT BEATZ","Холодно",284400)),
            "A1-488: Live must not be silently reclassified as the album edition");
        check(!java.util.Arrays.asList(NativeWindowSongPresence.metadataStatusPaths(
            "Крылья (Другая версия)","SLIMUS, Ай-Q, IGNAT BEATZ",
            "",284400)).contains(
            NativeWindowSongPresence.metadataStatusPath(
                "Крылья","SLIMUS, Ай-Q, IGNAT BEATZ","",284400)),
            "A1-488: edition suffix cannot be stripped when display album is unknown");

        // A1-491: canonical Floki 48591944 has no stored album, while
        // Yandex supplies a named album for the SAME title/credits/duration.
        // This is a last-resort catalogue probe, never a hard-coded Track ID.
        final String[] bergaPaths=NativeWindowSongPresence.metadataStatusPaths(
            "Всем берегам","CENTR, Баста","Баста+",303010);
        check(java.util.Arrays.asList(bergaPaths).contains(
            NativeWindowSongPresence.metadataStatusPath(
                "Всем берегам","Баста, CENTR","",303010)),
            "A1-491: legacy albumless Floki entry is reachable with reordered credits");
        check(!java.util.Arrays.asList(NativeWindowSongPresence.metadataStatusPaths(
            "Всем берегам (Live)","CENTR, Баста","Баста+",303010)).contains(
                NativeWindowSongPresence.metadataStatusPath(
                    "Всем берегам (Live)","Баста, CENTR","",303010)),
            "A1-491: Live edition cannot fall back to a legacy albumless record");
        check(!java.util.Arrays.asList(krilyaPaths).contains(
                NativeWindowSongPresence.metadataStatusPath(
                    "Крылья (Другая версия)","SLIMUS, Ай-Q, IGNAT BEATZ","",284400)),
            "A1-491: explicit alternative edition cannot drop album identity");

        // A1-488: owner FileInfo knows the correct approved version BEFORE
        // the independent UI lookup. A late numeric false NONE must not override
        // that source-bound or signed-current-song positive evidence.
        check("approved".equals(NativeWindowSongPresence.selectedVersionStatus(
            "none","approved",true,false)),
            "A1-488: exact selected Publisher APPROVED overrides numeric fallback NONE");
        check("approved".equals(NativeWindowSongPresence.selectedVersionStatus(
            "none","unknown",false,true)),
            "A1-488: selected signed grant overrides missing metadata and numeric NONE");
        check("pending".equals(NativeWindowSongPresence.selectedVersionStatus(
            "none","pending",true,false)),
            "A1-488: exact current pending cannot reopen an upload");
        check("none".equals(NativeWindowSongPresence.selectedVersionStatus(
            "none","approved",false,false)),
            "A1-488: UNBOUND approved from another song cannot leak into My Wave NONE");
        check("none".equals(NativeWindowSongPresence.selectedVersionStatus(
            "none","unknown",false,false)),
            "A1-488: verified genuinely missing track remains actionable NONE");
        check("checking".equals(NativeWindowSongPresence.selectedVersionStatus(
            "checking","approved",false,false)),
            "A1-488: unbound stale source approval never alters in-flight status");
        check(!NativeWindowSongPresence.allowsSuggest(
                NativeWindowSongPresence.selectedVersionStatus(
                    "none","approved",true,false),false,true,true,false,true,true,false),
            "A1-488: both actions remain locked on approved existing version");
        check(NativeWindowSongPresence.allowsSuggest(
                NativeWindowSongPresence.selectedVersionStatus(
                    "none","unknown",false,false),false,true,true,false,true,true,false),
            "A1-488: checked My Wave NONE retains existing contribution CTA semantics");

        // A1-489: actual HONOR 50 v24025614 took 24 serial HTTP attempts
        // over ~3544 ms for «Крылья (Другая версия)». Preserve the same
        // full 24-candidate strict-edition proof, but in six in-flight
        // status-only reads instead of blocking the UI on 24 serial reads.
        final java.util.ArrayList<AsyncMetadataRequest> asyncRequests=
            new java.util.ArrayList<>();
        final int[] asyncReplies={0};
        final String[] asyncResult={null,null,null};
        NativeWindowSongPresence.resolveMetadata((path,callback)->
                asyncRequests.add(new AsyncMetadataRequest(path,callback)),
            "Крылья (Другая версия)","SLIMUS, Ай-Q, IGNAT BEATZ",
            "Холодно",284400,(id,result,error)->{
                asyncReplies[0]++;
                asyncResult[0]=id;asyncResult[1]=result;asyncResult[2]=error;
            });
        check(asyncRequests.size()==1&&asyncReplies[0]==0,
            "A1-489 only raw exact probe is authorized before canonical fanout");
        check(asyncRequests.get(0).path.equals(
                NativeWindowSongPresence.metadataStatusPath(
                    "Крылья (Другая версия)","SLIMUS, Ай-Q, IGNAT BEATZ",
                    "Холодно",284400)),
            "A1-489 exact displayed tuple remains the first status query");
        asyncRequests.get(0).done(null,"unknown","not_indexed");
        check(asyncRequests.size()==7,
            "A1-489 raw NOT_INDEXED begins exactly six bounded status probes");
        final String matchingEdition=NativeWindowSongPresence.metadataStatusPath(
            "Крылья","SLIMUS, Ай-Q, IGNAT BEATZ","Холодно",284400);
        int waves=0;
        int found=0;
        for(int guard=0;guard<100&&asyncReplies[0]==0;guard++) {
            java.util.ArrayList<AsyncMetadataRequest> wave=new java.util.ArrayList<>();
            for(AsyncMetadataRequest request:asyncRequests)
                if(!request.delivered)wave.add(request);
            check(!wave.isEmpty()&&wave.size()<=6,
                "A1-489 never sends more than six HTTP metadata reads in flight");
            // Reverse-order callbacks ensure success is not tied to FIFO.
            java.util.Collections.reverse(wave);
            for(AsyncMetadataRequest request:wave) {
                if(request.path.equals(matchingEdition)) {
                    found++;
                    request.done("50163063","approved","");
                }else request.done(null,"unknown","not_indexed");
                int pending=0;
                for(AsyncMetadataRequest outstanding:asyncRequests)
                    if(!outstanding.delivered)pending++;
                check(pending<=6,"A1-489 bounded async fanout remains <=6");
            }
            waves++;
        }
        check(found==1&&asyncReplies[0]==1
                &&"50163063".equals(asyncResult[0])
                &&"approved".equals(asyncResult[1])
                &&"".equals(asyncResult[2]),
            "A1-489 24 unordered responses must retain ONE approved exact edition");
        check(asyncRequests.size()==krilyaPaths.length
                &&asyncRequests.size()>=20&&waves<=5,
            "A1-489 24 metadata requests complete in no more than five virtual waves");
        check(!java.util.Arrays.asList(krilyaPaths).contains(
            NativeWindowSongPresence.metadataStatusPath(
                "Крылья","SLIMUS, Ай-Q","Мимими",272700)),
            "A1-489 no aliasing across different Крылья album/artist/duration");

        // A conflicting canonical alias must never turn approved or NONE:
        // two positive responses from different metadata permutations are
        // ambiguous, including when the callbacks arrive in reverse order.
        final java.util.ArrayList<AsyncMetadataRequest> ambiguousRequests=
            new java.util.ArrayList<>();
        final int[] ambiguousReplies={0};
        final String[] ambiguousFinal={null,null,null};
        NativeWindowSongPresence.resolveMetadata((path,callback)->
                ambiguousRequests.add(new AsyncMetadataRequest(path,callback)),
            "Несколько исполнителей","А, Б, В","Альбом",185000,
            (id,result,error)->{
                ambiguousReplies[0]++;
                ambiguousFinal[0]=id;
                ambiguousFinal[1]=result;
                ambiguousFinal[2]=error;
            });
        ambiguousRequests.get(0).done(null,"unknown","not_indexed");
        check(ambiguousRequests.size()==7,
            "A1-492 conflicting responses run with bounded six read window");
        ambiguousRequests.get(2).done("80010","approved","");
        ambiguousRequests.get(1).done("80020","none","");
        check(ambiguousReplies[0]==1&&ambiguousFinal[0]==null
                &&"unknown".equals(ambiguousFinal[1])
                &&"ambiguous".equals(ambiguousFinal[2]),
            "A1-489 conflicting edition/artist aliases MUST fail closed");
        ambiguousRequests.get(3).done(null,"unknown","not_indexed");
        ambiguousRequests.get(4).done(null,"unknown","not_indexed");
        check(ambiguousReplies[0]==1,
            "A1-489 slow callbacks after an ambiguous terminal result cannot replay it");

        // The raw exact result remains immediate, without any extra requests.
        final java.util.ArrayList<AsyncMetadataRequest> rawRequests=
            new java.util.ArrayList<>();
        final int[] rawReplies={0};
        NativeWindowSongPresence.resolveMetadata((path,callback)->
                rawRequests.add(new AsyncMetadataRequest(path,callback)),
            "Точный трек","Автор","Альбом",205000,
            (id,result,error)->{
                rawReplies[0]++;
                check("approved".equals(result)&&"12345".equals(id),
                    "A1-489 raw exact metadata status is authoritative");
            });
        rawRequests.get(0).done("12345","approved","");
        check(rawRequests.size()==1&&rawReplies[0]==1,
            "A1-489 exact match must not create parallel or duplicated requests");

        // Transport failure after raw miss must stop with UNKNOWN, not enable
        // upload; late concurrent responses cannot reopen the callback.
        final java.util.ArrayList<AsyncMetadataRequest> failureRequests=
            new java.util.ArrayList<>();
        final int[] failures={0};
        NativeWindowSongPresence.resolveMetadata((path,callback)->
                failureRequests.add(new AsyncMetadataRequest(path,callback)),
            "Сетевая ошибка","А, Б","Альбом",220000,(id,result,error)->{
                failures[0]++;
                check(id==null&&"http_5xx".equals(error),
                    "A1-489 transport failures must stay fail-closed");
            });
        failureRequests.get(0).done(null,"unknown","not_indexed");
        failureRequests.get(1).done(null,null,"http_5xx");
        for(int i=2;i<failureRequests.size();i++)
            failureRequests.get(i).done(null,"unknown","not_indexed");
        check(failures[0]==1,
            "A1-489 callback after cancelled asynchronous fanout is delivered once");

        final int[] ownerAliasedFallback={0};
        NativeWindowSongPresence.Provider ownerAliases=new NativeWindowSongPresence.Provider() {
            @Override public void query(String id,NativeWindowSongPresence.Reply reply) {
                ownerAliasedFallback[0]++;
                throw new AssertionError("Owner active APPROVED metadata must preempt numeric NONE");
            }
            @Override public void resolve(String t,String a,String al,long d,
                    NativeWindowSongPresence.MetadataReply reply) {
                NativeWindowSongPresence.resolveMetadata((path,response)->{
                    if(path.equals(NativeWindowSongPresence.metadataStatusPath(
                            "Сверху видно всё","GUF, Tandem Foundation","Дома",233090))) {
                        response.done("27323568","approved","");
                    } else if(path.equals(NativeWindowSongPresence.metadataStatusPath(
                            "Кокаин  2025","Не будите спящих","",226920))) {
                        response.done("148475008","approved","");
                    } else response.done(null,"unknown","not_indexed");
                },t,a,al,d,reply);
            }
        };
        NativeWindowSongPresence ownerResolved=new NativeWindowSongPresence(ownerAliases,()->{});
        ownerResolved.observe("80001",null,301,7,true,
            "Сверху видно всё (feat. TanDem Foundation)",
            "GUF, Tandem Foundation","Дома",233090);
        check("approved".equals(status(ownerResolved))
                &&"27323568".equals(ownerResolved.publisherForStatus("80001",301,7))
                &&ownerAliasedFallback[0]==0,
            "Featured title must bind canonical catalogue ID and close both buttons");
        check(!NativeWindowSongPresence.allowsSuggest(status(ownerResolved),
                ownerResolved.view().refreshing,true,true,false,true,true,false),
            "Featured existing song must not offer duplicate upload");

        ownerResolved.observe("80002",null,302,7,true,
            "Кокаин 2025 (Remastered)","Не будите спящих","Олд клаб",226920);
        check("approved".equals(status(ownerResolved))
                &&"148475008".equals(ownerResolved.publisherForStatus("80002",302,7))
                &&ownerAliasedFallback[0]==0,
            "Year-remaster catalogue match must bind exact unique active service ID");
        check(!NativeWindowSongPresence.allowsSuggest(status(ownerResolved),
                ownerResolved.view().refreshing,true,true,false,true,true,false),
            "Approved remaster must keep both CTA buttons disabled");

        // A1-502: without a URI/FileInfo-bound public ID, refresh must never
        // promote the MediaSession ID to a public Yandex key.
        int numericMetadataBefore=numericReplies.size();
        int numericExactBefore=numericQueries.size();
        numeric.refresh();
        check(numericReplies.size()==numericMetadataBefore+1
                &&numericQueries.size()==numericExactBefore,
            "Refresh reruns metadata when no source-bound public ID exists");
        numericReplies.get(numericReplies.size()-1).done(null,"unknown","not_indexed");
        check(numericQueries.size()==numericExactBefore
                &&"none".equals(status(numeric))
                &&numeric.publisherForStatus("12347",111,2)==null,
            "NOT_INDEXED refresh never queries the internal MediaSession ID");

        final ArrayList<Pending> uriQueries=new ArrayList<>();
        NativeWindowSongPresence.Provider uriApi=new NativeWindowSongPresence.Provider() {
            @Override public void query(String id,NativeWindowSongPresence.Reply reply) {
                uriQueries.add(new Pending(id,reply));
            }
            @Override public void resolve(String title,String artist,String album,long duration,
                    NativeWindowSongPresence.MetadataReply reply) {
                throw new AssertionError("A canonical Media URI ID must bypass metadata guessing");
            }
        };
        NativeWindowSongPresence uriBacked=new NativeWindowSongPresence(uriApi,()->{});
        uriBacked.observe("93","987654321",112,2,true,
            "Song with split IDs","Artist","Album",182000L);
        check(uriQueries.size()==1
                &&"987654321".equals(uriQueries.get(0).publisherId),
            "Canonical URI-backed public ID is queried; internal MediaSession ID 93 is never sent");
        uriQueries.get(0).done("none");
        check("none".equals(status(uriBacked))
                &&"987654321".equals(uriBacked.publisherForStatus("93",112,2)),
            "URI-backed public ID remains available for the admin link after NOT_INDEXED");

        // A1-438: a fresh C popup must reuse a verified same-account status,
        // even after only the owner mode epoch changes. Different sessions,
        // display revisions and Publisher IDs can never inherit a CTA verdict.
        FakeApi cachedApi=new FakeApi();
        NativeWindowSongPresence firstPanel=new NativeWindowSongPresence(
            cachedApi,()->{});
        firstPanel.observe("same-display","99501",200,13,true,
            "Same song","Artist","Album",190000,"owner-session-A");
        check(cachedApi.count()==1,"First window must query a new exact publisher ID");
        cachedApi.last().done("approved");
        check("approved".equals(status(firstPanel)),"First window confirmed APPROVED");
        firstPanel.close();
        NativeWindowSongPresence secondPanel=new NativeWindowSongPresence(
            cachedApi,()->{});
        secondPanel.observe("same-display","99501",200,15,true,
            "Same song","Artist","Album",190000,"owner-session-A");
        check(cachedApi.count()==1&&"approved".equals(status(secondPanel))
                &&secondPanel.matchesPublisher("same-display","99501",200,15),
            "Reopened same song after Stop/Start retains exact verified APPROVED");
        secondPanel.observe("same-display","99501",200,16,true,
            "Same song","Artist","Album",190000,"owner-session-A");
        check(cachedApi.count()==1&&secondPanel.matchesPublisher(
                "same-display","99501",200,16),
            "An ownerEpoch-only transition must not produce CHECKING or HTTP");
        secondPanel.observe("same-display","99501",200,17,true,
            "Same song","Artist","Album",190000,"owner-session-B");
        check(cachedApi.count()==2&&"checking".equals(status(secondPanel)),
            "A different account must NOT reuse another account's approved version");
        cachedApi.last().done("none");
        check("none".equals(status(secondPanel)),
            "The new account gets only its own verified catalogue outcome");
        secondPanel.observe("same-display","99502",200,17,true,
            "Same song","Artist","Album",190000,"owner-session-B");
        check(cachedApi.count()==3&&"checking".equals(status(secondPanel)),
            "A changed Publisher ID must invalidate old NONE and request evidence");
        cachedApi.last().done("pending");
        // A1-495: a new MediaSession revision caused by screen lock is
        // NOT a new catalogue edition when Yandex ID+metadata+account are exact.
        secondPanel.observe("same-display","99502",201,17,true,
            "Same song","Artist","Album",190000,"owner-session-B");
        check(cachedApi.count()==3&&"pending".equals(status(secondPanel))
                &&secondPanel.matchesPublisher("same-display","99502",201,17),
            "Screen-lock revision change must preserve verified PENDING without HTTP");
        secondPanel.observe("same-display","99502",201,17,true,
            "Same song","Artist","Album",190000,"owner-session-B");
        check(cachedApi.count()==3&&"pending".equals(status(secondPanel)),
            "Pause/resume of the same song must not reset version status");
        // Even a temporary missing MediaSession must not force a new HTTP
        // request when the exact original song returns with a new revision.
        secondPanel.observe(null,null,202,17,true,
            "","","",0,"owner-session-B");
        secondPanel.observe("same-display","99502",203,17,true,
            "Same song","Artist","Album",190000,"owner-session-B");
        check(cachedApi.count()==3&&"pending".equals(status(secondPanel)),
            "Lock/unlock with transient absent session reuses the same verified track");
        secondPanel.observe("same-display","99502",204,17,true,
            "Same song","Artist","Different edition",190000,"owner-session-B");
        check(cachedApi.count()==4&&"checking".equals(status(secondPanel)),
            "A changed album/edition must require fresh proof, never stale PENDING");
        cachedApi.last().done("approved");
        check("approved".equals(status(secondPanel)),
            "New album obtains own accepted status without changing old edition");
        secondPanel.close();

        ownerResolved.close();
        credits.close();
        missing.close();
        conflict.close();

        numeric.close();
        check(!numeric.matches("12347",111,2),
            "Closed numeric-song resolver rejects stale ownership");

        System.out.println("PASS: "+assertions+" metadata-first status checks, "
            +"publisher-only CTA, original labels, A-B-A, My Wave "
            +"16 switches, stale callback/owner/logout/close/refresh");
    }
}
