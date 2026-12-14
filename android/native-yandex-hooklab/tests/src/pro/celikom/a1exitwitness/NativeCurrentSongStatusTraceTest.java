package pro.celikom.a1exitwitness;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;

public final class NativeCurrentSongStatusTraceTest {
    private static int cases;

    private static void check(boolean value,String message) {
        cases++;
        if(!value)throw new AssertionError(message);
    }

    public static void main(String[] args) throws Exception {
        byte[] saltA=new byte[16];
        byte[] saltB=new byte[16];
        Arrays.fill(saltA,(byte)0x31);
        Arrays.fill(saltB,(byte)0x72);
        NativeCurrentSongStatusTrace traceA=new NativeCurrentSongStatusTrace(saltA);
        NativeCurrentSongStatusTrace traceB=new NativeCurrentSongStatusTrace(saltB);
        String publisherId="987654321012345";
        String mediaId="media-session-secret-123";
        String publisherDigest=traceA.digest("PUBLISHER_TRACK",publisherId);
        String mediaDigest=traceA.digest("MEDIA_TRACK",mediaId);
        check(publisherDigest.matches("[0-9a-f]{16}"),"Publisher ID digest is bounded hex");
        check(mediaDigest.matches("[0-9a-f]{16}"),"MediaSession ID digest is bounded hex");
        check(!publisherId.equals(publisherDigest),"Raw Publisher ID is never emitted as digest");
        check(publisherDigest.equals(traceA.digest("PUBLISHER_TRACK",publisherId)),
            "Same process salt correlates the same Publisher ID");
        check(!publisherDigest.equals(traceB.digest("PUBLISHER_TRACK",publisherId)),
            "Different process salt prevents cross-export correlation");

        NativeCurrentSongStatusTrace.Context context=new NativeCurrentSongStatusTrace.Context(
            17L,8L,2L,31L,5L,6L,4L,
            traceA.sessionDigest(new Object()),mediaDigest,publisherDigest,false,1000L);
        String event=traceA.format(context,"HTTP_END","OK",1125L,125L,
            "PRESENCE_QUERY","WORKER");
        check(event.length()<=NativeCurrentSongStatusTrace.MAX_EVENT_CHARS,
            "Trace event is bounded");
        check(event.contains("revision=8;owner_epoch=2;state_seq=31"),
            "Trace preserves revision, owner epoch and state sequence");
        check(event.contains("metadata_seq=5;callback_seq=6;metadata_callback_seq=4"),
            "Trace preserves metadata and callback sequences");
        for(String forbidden:new String[]{publisherId,mediaId,"Sensitive Title",
                "Sensitive Artist","owner@example.com","refresh_token","https://api.celikom.com"}) {
            check(!event.contains(forbidden),"Trace redacts "+forbidden);
        }
        String unsafe=traceA.format(context,"HTTP?token=secret","OK",1126L,1L,
            "token=secret","WORKER");
        check(!unsafe.contains("secret"),"Non-enum fields are reduced to OTHER");

        NativeCurrentSong.PublisherFileInfoRevisionCorrelation correlation=
            new NativeCurrentSong.PublisherFileInfoRevisionCorrelation();
        Object session=new Object();
        NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request recorded=
            correlation.recordAndGet("digest-key",publisherId,session,7L,3L,4L,
                10L,3L,2000L,false);
        check(recorded!=null&&recorded.sequence==1L&&!recorded.prefetchProven,
            "Captured request exposes its exact sequence without changing prefetch proof");
        check(correlation.claimForNextMetadata(session,4L,5L,7L,20L,4L,
                "111111111",null,2001L)==null,
            "Unproven request cannot be claimed as next-song prefetch");
        check(correlation.claimForCurrentMetadata(session,3L,4L,7L,3L,null,2001L)==recorded,
            "Exact current metadata request still binds to its own revision");

        DiagnosticSessionBuffer buffer=new DiagnosticSessionBuffer();
        buffer.start();
        for(int i=0;i<600;i++) {
            NativeCurrentSongStatusTrace.Context item=new NativeCurrentSongStatusTrace.Context(
                i+1,8L,2L,i+1,5L,6L,4L,
                context.sessionDigest,mediaDigest,publisherDigest,false,1000L+i);
            buffer.append(traceA.format(item,"WEB_EVAL_CALLBACK","COMPLETED",
                1100L+i,100L,"JAVASCRIPT_EVALUATED","MAIN"));
        }
        ByteArrayOutputStream output=new ByteArrayOutputStream();
        buffer.writeTo(output,"MAIN");
        String exported=new String(output.toByteArray(),StandardCharsets.UTF_8);
        String quality=buffer.qualityLine("MAIN");
        check(DiagnosticSessionBuffer.SESSION_CAP_BYTES==256*1024,
            "Diagnostic session cap remains exactly 256 KiB");
        check(quality.contains("_TAIL_DROPPED_BYTES_0_TAIL_DROPPED_EVENTS_0_TRUNCATED_EVENTS_0"),
            "Targeted trace volume does not drop or truncate events");
        check(quality.contains("_SESSION_CAP_BYTES_262144"),
            "Exporter reports the retained 256 KiB cap");
        check(output.size()<262144+1024,"Export stays within bounded session plus footer");
        check(!exported.contains(publisherId)&&!exported.contains(mediaId),
            "Diagnostic export contains no raw MediaSession or Publisher IDs");
        check(!exported.contains("Sensitive Title")&&!exported.contains("owner@example.com"),
            "Diagnostic export contains no title, artist or account email");
        System.out.println("PASS: "+cases+" current-song trace, correlation, privacy and buffer cases");
    }
}
