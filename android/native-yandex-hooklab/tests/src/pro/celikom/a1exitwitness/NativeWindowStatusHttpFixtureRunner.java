package pro.celikom.a1exitwitness;

import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Test-only live-local HTTP fixture -> real Presence state/CTA -> JSON for actual NATIVE_JS.
 * Production WebPanel calls the same metadataStatusPath/allowsSuggest methods.
 * Does not touch production services, playback, Passport, or databases.
 */
public final class NativeWindowStatusHttpFixtureRunner {
    private static void must(boolean ok,String message) {
        if(!ok)throw new AssertionError(message);
    }

    private static String value(String json,String key) {
        Matcher match=Pattern.compile("\""+Pattern.quote(key)
            +"\"\\s*:\\s*\"([^\"\\\\]*)\"").matcher(json);
        return match.find()?match.group(1):null;
    }

    private static final class HttpProvider implements NativeWindowSongPresence.Provider {
        private final String origin;
        final AtomicInteger requests=new AtomicInteger();
        HttpProvider(String origin) {this.origin=origin;}

        private interface Consumer {void complete(String id,String status,String error,String requestStatus,String state);}
        private void get(String path,Consumer consumer) {
            requests.incrementAndGet();
            Thread worker=new Thread(()->{
                HttpURLConnection connection=null;
                try {
                    connection=(HttpURLConnection)new URL(origin+"/api/v1/"+path).openConnection();
                    connection.setRequestMethod("GET");
                    connection.setRequestProperty("Authorization","Bearer fixture-only");
                    connection.setConnectTimeout(4000);
                    connection.setReadTimeout(4000);
                    int http=connection.getResponseCode();
                    if(http!=200) {
                        consumer.complete(null,null,
                            http==401?"login_required":http==429?"http_429":
                            http>=500?"http_5xx":"http_rejected",null,null);
                        return;
                    }
                    String body=new String(connection.getInputStream().readAllBytes(),
                        StandardCharsets.UTF_8);
                    String status=NativeWindowSongPresence.exactCatalogueStatus(
                        value(body,"status"),value(body,"request_status"),value(body,"state"));
                    String id=value(body,"track_id");
                    String reason=value(body,"reason");
                    consumer.complete(id,status,"unknown".equals(status)?
                        (reason==null?"identity_pending":reason):"",
                        value(body,"request_status"),value(body,"state"));
                }catch(Exception e) {
                    consumer.complete(null,null,"network_or_response_error",null,null);
                }finally {if(connection!=null)connection.disconnect();}
            },"status-fixture-http");
            worker.setDaemon(true);
            worker.start();
        }

        @Override public void query(String id,NativeWindowSongPresence.Reply reply) {
            get("tracks/version-status?service=yandex&track_id="+id,
                (publisher,status,error,requestStatus,state)->reply.done(
                    NativeWindowSongPresence.exactCatalogueStatus(
                        status,requestStatus,state),error));
        }

        @Override public void resolve(String title,String artist,String album,
                long durationMs,NativeWindowSongPresence.MetadataReply reply) {
            NativeWindowSongPresence.resolveMetadata((path,callback)->
                get(path,(id,status,error,requestStatus,state)->
                    callback.done(id,status,error)),
                title,artist,album,durationMs,reply);
        }
    }

    private record Case(String id,String title,String artist,String album,long duration,
        String expected,String expectedPublisher,boolean signed,boolean grant,boolean upload) {}

    private static void waitForResult(NativeWindowSongPresence presence) throws Exception {
        long deadline=System.nanoTime()+6_000_000_000L;
        while(presence.view().refreshing&&System.nanoTime()<deadline)
            Thread.sleep(10);
        must(!presence.view().refreshing,"HTTP callback left an endless checking state");
    }

    private static String quote(String text) {
        if(text==null)return "\"\"";
        return "\""+text.replace("\\","\\\\").replace("\"","\\\"")
            .replace("\n","\\n").replace("\r","\\r")+"\"";
    }

    private static String payload(NativeWindowSongPresence presence,Case test,
            int sequence,long revision,long owner,boolean grant) {
        NativeWindowSongPresence.View view=presence.view();
        String id=presence.publisherForStatus(test.id,revision,owner);
        boolean matched=id!=null;
        boolean canSuggest=NativeWindowSongPresence.allowsSuggest(
            view.status,view.refreshing,true,test.signed,false,true,matched,grant);
        boolean canUpload=canSuggest&&test.duration>=1000&&test.duration<=86400000;
        must(canSuggest==("none".equals(view.status)&&matched&&test.signed&&!grant),
            "CTA safety mismatch");
        if(test.expectedPublisher!=null&&!grant)
            must(test.expectedPublisher.equals(id),"Verified Publisher ID not current");
        return "{"
            +"\"hasTrack\":true,"
            +"\"id\":"+quote(test.id)+","
            +"\"trackId\":"+quote(id)+","
            +"\"publisherTrackIdOwnerEpoch\":"+owner+","
            +"\"revision\":"+revision+","
            +"\"ownerEpoch\":"+owner+","
            +"\"stateSequence\":"+sequence+","
            +"\"title\":"+quote(test.title)+","
            +"\"artist\":"+quote(test.artist)+","
            +"\"duration\":"+quote(test.duration<1000?"":String.valueOf(test.duration))+","
            +"\"signed\":"+test.signed+","
            +"\"versionStatus\":"+quote(view.status)+","
            +"\"versionStatusRefreshing\":"+view.refreshing+","
            +"\"versionLabel\":"+quote(view.label(test.signed))+","
            +"\"connectionStatus\":\"working\","
            +"\"playbackStatus\":\"playing\","
            +"\"connectionLabel\":\"Работает\","
            +"\"canSuggest\":"+canSuggest+","
            +"\"canUpload\":"+canUpload
            +"}";
    }

    public static void main(String[] args) throws Exception {
        must(args.length==1,"Expected local HTTP fixture origin");
        HttpProvider api=new HttpProvider(args[0]);
        NativeWindowSongPresence presence=new NativeWindowSongPresence(api,()->{});
        List<Case> cases=new ArrayList<>(List.of(
            new Case("noncanonical-a","Свой трек","Свой артист","Альбом",185000,
                "approved","19100",true,false,false),
            new Case("noncanonical-b","На модерации","Артист","Альбом",190000,
                "pending","19101",true,false,false),
            new Case("noncanonical-c","Предложено","Артист","",191000,
                "pending","19102",true,false,false),
            new Case("noncanonical-d","Обычная & O'Connor","Сложный & Исполнитель","",200000,
                "none","19103",true,false,true),
            new Case("noncanonical-e","Нет в каталоге","Исполнитель","",180000,
                "unknown",null,true,false,false),
            new Case("noncanonical-f","Два издания","Исполнитель","",180000,
                "unknown",null,true,false,false),
            new Case("noncanonical-g","RateLimited","Исполнитель","",180000,
                "unknown",null,true,false,false),
            new Case("noncanonical-h","BadServer","Исполнитель","",180000,
                "unknown",null,true,false,false),
            new Case("noncanonical-i","NoSession","Исполнитель","",180000,
                "unknown",null,true,false,false),
            new Case("noncanonical-j","Обычная & O'Connor","Сложный & Исполнитель","",200000,
                "none","19103",true,true,false),
            new Case("noncanonical-k","Свой трек","Свой артист","Альбом",185000,
                "unknown",null,false,false,false),
            new Case("noncanonical-l","Моя песня","Исполнитель","Альбом",0,
                "unknown",null,true,false,false),
            new Case("noncanonical-m","Unicode Ё & '","O'Брайен","",184000,
                "none","19104",true,false,true),
            new Case("canonical-nfc","Cafe\u0301 déjà","Unicode","",185000,
                "approved","19105",true,false,false),
            new Case("canonical-whitespace","Трек\u00A0с\u00A0NBSP","Whitespace","",186000,
                "pending","19106",true,false,false),
            new Case("canonical-conflict","Café e\u0301","Conflict","",187000,
                "unknown",null,true,false,false),
            new Case("metadata-request-pending","Уже предложено","Artist","",188000,
                "none","19109",true,false,true),
            new Case("numeric-two-artists","Хлоп-Хлоп","Птаха, GUF","Город дорог",163360,
                "approved","42498648",true,false,false),
            new Case("owner-featured","Сверху видно всё (feat. TanDem Foundation)",
                "GUF, Tandem Foundation","Дома",233090,
                "approved","27323568",true,false,false),
            new Case("owner-remastered","Кокаин 2025 (Remastered)",
                "Не будите спящих","Олд клаб",226920,
                "approved","148475008",true,false,false),
            new Case("numeric-three-artists","Ансамбль","В, А, Б","Альбом",185000,
                "approved","19201",true,false,false),
            new Case("32100","Новая песня","Второй, Первый","Новый альбом",210000,
                "none","32100",true,false,true),
            new Case("floki-legacy-album","Всем берегам","CENTR, Баста","Баста+",303010,
                "approved","48591944",true,false,false),
            new Case("floki-legacy-live","Всем берегам (Live)","CENTR, Баста","Баста+",303010,
                "unknown",null,true,false,false)
        ));
        int seq=1;
        final long owner=5;
        for(Case test:cases) {
            boolean started=presence.observe(test.id,null,seq,owner,
                test.signed,test.title,test.artist,test.album,test.duration);
            must(started,"new song must be observed");
            waitForResult(presence);
            must(test.expected.equals(presence.view().status),
                "Expected "+test.expected+" for "+test.title+"; got "+presence.view().status);
            String publisher=presence.publisherForStatus(test.id,seq,owner);
            must(test.expectedPublisher==null?publisher==null:
                test.expectedPublisher.equals(publisher),"Publisher mismatch "+test.title);
            if(!test.signed||test.duration<1000)must(!presence.view().refreshing,
                "Unqueryable track cannot be checking");
            System.out.println(payload(presence,test,seq,seq,owner,test.grant));
            seq++;
        }

        // Return to a raw-exact metadata case before checking duplicate/refresh semantics.
        Case last=cases.get(12);
        presence.observe(last.id,null,seq,owner,last.signed,last.title,last.artist,
            last.album,last.duration);
        waitForResult(presence);

        // Real duplicate event: no duplicate network request.
        int before=api.requests.get();
        must(!presence.observe(last.id,null,seq,owner,last.signed,
            last.title,last.artist,last.album,last.duration),"duplicate must be inert");
        must(api.requests.get()==before,"duplicate sent a second HTTP call");

        // An explicit refresh must be one new HTTP request, not observe+refresh.
        presence.refresh();
        waitForResult(presence);
        must(api.requests.get()==before+1,"explicit refresh must issue exactly one query");
        must("none".equals(presence.view().status),"refresh changed the verified answer");

        // Successful native submission locks the status as PENDING, not old NONE.
        presence.markPending(last.id,seq,owner);
        must("pending".equals(presence.view().status),"Submission pending transition");
        System.out.println(payload(presence,
            new Case(last.id,last.title,last.artist,last.album,last.duration,
                "pending",last.expectedPublisher,true,false,false),
            seq+1,seq,owner,false));

        // Exact publisher path is independent of nonnumeric UI ID.
        Case exact=new Case("noncanonical-exact","Exact","Artist","Album",185000,
            "approved","19900",true,false,false);
        presence.observe(exact.id,"19900",seq+1,owner,true,exact.title,exact.artist,
            exact.album,exact.duration);
        waitForResult(presence);
        must("approved".equals(presence.view().status),"Exact contract lookup");
        System.out.println(payload(presence,exact,seq+1,seq+1,owner,false));

        // Exact catalogue NONE may permit Suggest even if duration is not known;
        // Upload remains disabled. No guessed metadata or audio identity.
        Case undurationed=new Case("noncanonical-exact-no-duration",
            "Нет длительности","Artist","",0,
            "none","19901",true,false,false);
        presence.observe(undurationed.id,"19901",seq+2,owner,true,
            undurationed.title,undurationed.artist,undurationed.album,
            undurationed.duration);
        waitForResult(presence);
        must("none".equals(presence.view().status),"Exact NONE with unknown duration");
        System.out.println(payload(presence,undurationed,seq+2,seq+2,owner,false));

        // A pending track request does not mean the audio version was uploaded.
        // Upload remains available, while Suggest checks request history separately.
        Case exactRequest=new Case("noncanonical-exact-request",
            "Уже предложена","Artist","",185000,
            "none","19902",true,false,true);
        presence.observe(exactRequest.id,"19902",seq+3,owner,true,
            exactRequest.title,exactRequest.artist,exactRequest.album,exactRequest.duration);
        waitForResult(presence);
        must("none".equals(presence.view().status),
            "Exact pending track_request must not mask uploadable missing version");
        System.out.println(payload(presence,exactRequest,seq+3,seq+3,owner,false));

        // Owner epoch invalidates any prior metadata response, including A->B->A.
        NativeWindowSongPresence stale=new NativeWindowSongPresence(api,()->{});
        stale.observe("slow-A",null,100,owner,true,
            "Slow_A","Artist","Album",180000);
        stale.observe("fast-B",null,101,owner,true,
            "Свой трек","Свой артист","Альбом",185000);
        stale.observe("slow-A",null,102,owner+1,true,
            "Свой трек","Свой артист","Альбом",185000);
        waitForResult(stale);
        Thread.sleep(400); // ensure the deliberately delayed old A reply arrived
        must("approved".equals(stale.view().status)
            &&stale.matches("slow-A",102,owner+1)
            &&!stale.matches("slow-A",100,owner),
            "Late A/B/owner callback corrupted current status");
        System.err.println("HTTP_STATUS_INTEGRATION_PASS requests="+api.requests.get());
    }
}
