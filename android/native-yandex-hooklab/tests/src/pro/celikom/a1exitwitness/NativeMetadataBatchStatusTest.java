package pro.celikom.a1exitwitness;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Base64;

/** A1-493: one HTTP request, immutable strict editions, old-server fallback. */
public final class NativeMetadataBatchStatusTest {
    private static int checks;
    private static void ok(boolean value,String reason) {
        checks++;
        if(!value)throw new AssertionError(reason);
    }
    private static final class Request {
        final String path;
        final NativeWindowSongPresence.MetadataReply reply;
        Request(String path,NativeWindowSongPresence.MetadataReply reply) {
            this.path=path;this.reply=reply;
        }
    }
    private static String decode(String path) {
        int i=path.indexOf("&candidates=");
        ok(i>0,"batch encoding");
        String encoded=path.substring(i+"&candidates=".length());
        try(java.util.zip.GZIPInputStream gzip=new java.util.zip.GZIPInputStream(
                new java.io.ByteArrayInputStream(
                    Base64.getUrlDecoder().decode(encoded)))) {
            return new String(gzip.readAllBytes(),StandardCharsets.UTF_8);
        }catch(java.io.IOException failure) {
            throw new AssertionError("bounded gzip batch required",failure);
        }
    }
    public static void main(String[] args) {
        final String title="Крылья (Другая версия)";
        final String artists="SLIMUS, Ай-Q, IGNAT BEATZ";
        final String album="Холодно";
        final long duration=284400L;
        final ArrayList<Request> requests=new ArrayList<>();
        final String[] result={null,null,null};
        NativeWindowSongPresence.resolveMetadataBatched(
            (path,reply)->requests.add(new Request(path,reply)),
            title,artists,album,duration,(id,status,error)->{
                result[0]=id;result[1]=status;result[2]=error;
            });
        ok(requests.size()==1,"only one outbound request for cold edition");
        String path=requests.get(0).path;
        ok(path.startsWith("tracks/version-status-by-metadata-batch?service=yandex&candidates="),
            "dedicated authenticated API");
        String candidateText=decode(path);
        ok(candidateText.contains(
            NativeWindowSongPresence.metadataStatusPath(
                title,artists,album,duration)), "exact raw first");
        ok(candidateText.contains(
            NativeWindowSongPresence.metadataStatusPath(
                "Крылья",artists,album,duration)),
            "safe qualified alternate retains album and duration");
        ok(!candidateText.contains("&album=%D0%9C%D0%B8%D0%BC%D0%B8%D0%BC%D0%B8"),
            "cannot combine with studio release");
        requests.get(0).reply.done("50163063","approved","");
        ok("50163063".equals(result[0])&&"approved".equals(result[1]),
            "unique server proof accepted");
        requests.get(0).reply.done("50163052","approved","");
        ok("50163063".equals(result[0]),"stale duplicate callback ignored");

        final ArrayList<Request> fallback=new ArrayList<>();
        final String[] legacy={null,null,null};
        NativeWindowSongPresence.resolveMetadataBatched(
            (p,r)->fallback.add(new Request(p,r)),title,artists,album,duration,
            (id,status,error)->{legacy[0]=id;legacy[1]=status;legacy[2]=error;});
        ok(fallback.size()==1,"one probe before fallback");
        fallback.get(0).reply.done(null,null,"http_404");
        ok(fallback.size()==2
            &&fallback.get(1).path.equals(NativeWindowSongPresence.metadataStatusPath(
                title,artists,album,duration)), "old server replays exact first");
        fallback.get(1).reply.done(null,"unknown","not_indexed");
        ok(fallback.size()>2,"old server follows bounded edition candidates");
        for(int i=2;i<fallback.size();i++) {
            Request p=fallback.get(i);
            p.reply.done(null,"unknown","not_indexed");
        }
        // The fanout may enqueue additional requests from each completed batch.
        int handled= fallback.size();
        while(legacy[1]==null&&handled<60) {
            int n=fallback.size();
            for(int i=handled;i<n;i++)
                fallback.get(i).reply.done(null,"unknown","not_indexed");
            handled=n;
            if(handled==fallback.size()&&legacy[1]==null)break;
        }
        ok("unknown".equals(legacy[1])&&"not_indexed".equals(legacy[2]),
            "old server UNKNOWN rather than false NONE");

        final ArrayList<Request> ambiguous=new ArrayList<>();
        final String[] failure={null,null,null};
        NativeWindowSongPresence.resolveMetadataBatched(
            (p,r)->ambiguous.add(new Request(p,r)),title,artists,album,duration,
            (id,status,error)->{failure[0]=id;failure[1]=status;failure[2]=error;});
        ambiguous.get(0).reply.done(null,"unknown","ambiguous");
        ok(failure[0]==null&&"unknown".equals(failure[1])
            &&"ambiguous".equals(failure[2])&&ambiguous.size()==1,
            "server ambiguity fails closed without legacy bypass");
        System.out.println("PASS: "+checks+" A1-493 batch status assertions");
    }
}
