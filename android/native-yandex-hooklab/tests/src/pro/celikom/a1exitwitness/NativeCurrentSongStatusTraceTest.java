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

    private static boolean appendIfNew(NativeCurrentSongStatusTrace trace,
            DiagnosticSessionBuffer buffer,NativeCurrentSongStatusTrace.Context context,
            String stage,String outcome,String reason) {
        if(!trace.shouldEmit(context,stage,outcome,reason))return false;
        String line=trace.format(context,stage,outcome,1000L+context.correlationId,
            1L,reason,"MAIN");
        if(!line.isEmpty())buffer.append(line);
        return true;
    }

    private static int occurrences(String value,String needle) {
        int count=0,from=0;
        while((from=value.indexOf(needle,from))>=0) {
            count++;
            from+=needle.length();
        }
        return count;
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
        check(DiagnosticSessionBuffer.SESSION_CAP_BYTES==512*1024,
            "Diagnostic session cap is bounded at 512 KiB");
        check(quality.contains("_TAIL_DROPPED_BYTES_0_TAIL_DROPPED_EVENTS_0_COMPACTED_EVENTS_0_COMPACTED_BYTES_0_TRUNCATED_EVENTS_0"),
            "Targeted trace volume does not drop or truncate events");
        check(quality.contains("_SESSION_CAP_BYTES_524288"),
            "Exporter reports the retained 512 KiB cap");
        check(output.size()<DiagnosticSessionBuffer.SESSION_CAP_BYTES+1024,"Export stays within bounded session plus footer");
        check(!exported.contains(publisherId)&&!exported.contains(mediaId),
            "Diagnostic export contains no raw MediaSession or Publisher IDs");
        check(!exported.contains("Sensitive Title")&&!exported.contains("owner@example.com"),
            "Diagnostic export contains no title, artist or account email");
        NativeCurrentSongStatusTrace.Context noIdFirst=new NativeCurrentSongStatusTrace.Context(
            100L,8L,2L,31L,5L,6L,4L,
            context.sessionDigest,mediaDigest,"NONE",false,1000L);
        NativeCurrentSongStatusTrace.Context noIdRepeat=new NativeCurrentSongStatusTrace.Context(
            101L,8L,2L,32L,5L,7L,4L,
            context.sessionDigest,mediaDigest,"NONE",false,1001L);
        check(traceA.shouldEmit(noIdFirst,"PRESENCE_DECISION","SKIPPED",
                "NO_EXACT_PUBLISHER_TRACK_ID"),
            "first missing Publisher ID decision is retained");
        check(!traceA.shouldEmit(noIdRepeat,"PRESENCE_DECISION","SKIPPED",
                "NO_EXACT_PUBLISHER_TRACK_ID"),
            "repeated missing-ID decisions collapse within the same revision");
        check(traceA.shouldEmit(noIdFirst,"MEDIASESSION_SNAPSHOT","PUBLISHED",
                "CURRENT_SNAPSHOT"),
            "first MediaSession snapshot is retained");
        check(!traceA.shouldEmit(noIdRepeat,"MEDIASESSION_SNAPSHOT","PUBLISHED",
                "CURRENT_SNAPSHOT"),
            "identical snapshot is deduped despite playback callback sequence changes");
        NativeCurrentSongStatusTrace.Context boundSnapshot=
            new NativeCurrentSongStatusTrace.Context(102L,8L,2L,33L,5L,8L,4L,
                context.sessionDigest,mediaDigest,publisherDigest,false,1002L);
        check(traceA.shouldEmit(boundSnapshot,"MEDIASESSION_SNAPSHOT","PUBLISHED",
                "CURRENT_SNAPSHOT"),
            "new exact Publisher digest remains a distinct snapshot");
        NativeCurrentSongStatusTrace.Context noMatchFirst=
            new NativeCurrentSongStatusTrace.Context(0L,8L,2L,31L,5L,6L,4L,
                context.sessionDigest,mediaDigest,"NONE",false,1000L);
        NativeCurrentSongStatusTrace.Context noMatchRepeat=
            new NativeCurrentSongStatusTrace.Context(0L,8L,2L,32L,5L,7L,4L,
                context.sessionDigest,mediaDigest,"NONE",false,1001L);
        check(traceA.shouldEmit(noMatchFirst,"FILEINFO_BIND","NO_MATCH",
                "NO_UNIQUE_CANDIDATE"),
            "first NO_MATCH for a revision is retained");
        check(!traceA.shouldEmit(noMatchRepeat,"FILEINFO_BIND","NO_MATCH",
                "NO_UNIQUE_CANDIDATE"),
            "repeated callback NO_MATCH is deduped");
        NativeCurrentSongStatusTrace.Context newRequestNoMatch=
            new NativeCurrentSongStatusTrace.Context(103L,8L,2L,34L,5L,9L,4L,
                context.sessionDigest,mediaDigest,"NONE",false,1003L);
        check(traceA.shouldEmit(newRequestNoMatch,"FILEINFO_BIND","NO_MATCH",
                "NO_UNIQUE_CANDIDATE"),
            "a distinct captured FileInfo request keeps its own NO_MATCH result");
        check(traceA.shouldEmit(noMatchFirst,"FILEINFO_BIND","NO_MATCH",
                "NO_UNIQUE_CURRENT_REVISION_CANDIDATE"),
            "production NO_MATCH is retained");
        check(!traceA.shouldEmit(noMatchRepeat,"FILEINFO_BIND","NO_MATCH",
                "NO_UNIQUE_CURRENT_REVISION_CANDIDATE"),
            "actual production callback-storm reason is deduplicated");
        NativeCurrentSongStatusTrace.Context changedPublisherNoMatch =
            new NativeCurrentSongStatusTrace.Context(0L,8L,2L,33L,5L,8L,4L,
                context.sessionDigest,mediaDigest,publisherDigest,false,1002L);
        check(traceA.shouldEmit(changedPublisherNoMatch,"FILEINFO_BIND","NO_MATCH",
                "NO_UNIQUE_CURRENT_REVISION_CANDIDATE"),
            "publisher identity correction must not be hidden");
        check(traceA.shouldEmit(noIdFirst,"PRESENCE_REQUEST","STARTED",
                "EXACT_PUBLISHER_ID"),
            "meaningful non-repeat events are never suppressed");

        // A realistic 12+ transition run with callback storms. Only the first
        // no-ID/no-match snapshot per revision is retained, then a changed
        // Publisher digest, binding and final presence result are all preserved.
        DiagnosticSessionBuffer transitionBuffer=new DiagnosticSessionBuffer();
        transitionBuffer.start();
        int suppressedRepeats=0;
        for(int i=0;i<12;i++) {
            long revision=100L+i;
            long metadataSequence=200L+i;
            long metadataCallbackSequence=300L+i;
            String sessionDigest=traceA.digest("MEDIA_SESSION","session-"+i);
            String trackDigest=traceA.digest("MEDIA_TRACK","media-"+i);
            for(int j=0;j<20;j++) {
                NativeCurrentSongStatusTrace.Context repeated=new NativeCurrentSongStatusTrace.Context(
                    1000L+i*20L+j,revision,44L,500L+i*20L+j,
                    metadataSequence,600L+i*20L+j,metadataCallbackSequence,
                    sessionDigest,trackDigest,"NONE",false,2000L+i*100L+j);
                if(!appendIfNew(traceA,transitionBuffer,repeated,"PRESENCE_DECISION",
                        "SKIPPED","NO_EXACT_PUBLISHER_TRACK_ID"))suppressedRepeats++;
                if(!appendIfNew(traceA,transitionBuffer,repeated,"MEDIASESSION_SNAPSHOT",
                        "PUBLISHED","CURRENT_SNAPSHOT"))suppressedRepeats++;
                NativeCurrentSongStatusTrace.Context noMatch=new NativeCurrentSongStatusTrace.Context(
                    0L,revision,44L,500L+i*20L+j,metadataSequence,
                    600L+i*20L+j,metadataCallbackSequence,
                    sessionDigest,trackDigest,"NONE",false,2000L+i*100L+j);
                if(!appendIfNew(traceA,transitionBuffer,noMatch,"FILEINFO_BIND",
                        "NO_MATCH","NO_UNIQUE_CANDIDATE"))suppressedRepeats++;
            }
            String nextPublisherDigest=traceA.digest("PUBLISHER_TRACK",
                String.valueOf(700000L+i));
            NativeCurrentSongStatusTrace.Context boundContext=
                new NativeCurrentSongStatusTrace.Context(9000L+i,revision,44L,
                    900L+i,metadataSequence,900L+i,metadataCallbackSequence,
                    sessionDigest,trackDigest,nextPublisherDigest,false,4000L+i);
            check(appendIfNew(traceA,transitionBuffer,boundContext,"MEDIASESSION_SNAPSHOT",
                    "PUBLISHED","CURRENT_SNAPSHOT"),
                "bound snapshot is preserved for transition "+i);
            check(appendIfNew(traceA,transitionBuffer,boundContext,"FILEINFO_BIND",
                    "BOUND","CLAIM_CURRENT"),
                "exact binding is preserved for transition "+i);
            check(appendIfNew(traceA,transitionBuffer,boundContext,"PRESENCE_REQUEST",
                    "STARTED","EXACT_PUBLISHER_ID"),
                "presence start is preserved for transition "+i);
            check(appendIfNew(traceA,transitionBuffer,boundContext,"PRESENCE_CALLBACK",
                    "APPLIED","NONE"),
                "presence result is preserved for transition "+i);
        }
        ByteArrayOutputStream transitionOutput=new ByteArrayOutputStream();
        transitionBuffer.writeTo(transitionOutput,"MAIN");
        String transitionText=new String(transitionOutput.toByteArray(),StandardCharsets.UTF_8);
        String transitionQuality=transitionBuffer.qualityLine("MAIN");
        String mainOnly=transitionText.substring(0,
            transitionText.indexOf("event=MAINLINE_SWITCH_PRIORITY_SECTION;"));
        check(transitionText.contains("event=MAINLINE_SWITCH_PRIORITY_SECTION"),
            "A1-492 critical status decisions have independent priority copy");
        check(suppressedRepeats==12*19*3,
            "callback storms are deduped while all 12 transitions remain");
        check(occurrences(mainOnly,
                "stage=PRESENCE_DECISION;outcome=SKIPPED")==12,
            "first missing-ID decision is retained once for each of 12 revisions");
        check(occurrences(mainOnly,
                "stage=FILEINFO_BIND;outcome=NO_MATCH")==12,
            "first NO_MATCH is retained once for each of 12 revisions");
        check(occurrences(mainOnly,
                "stage=MEDIASESSION_SNAPSHOT;outcome=PUBLISHED")==24,
            "pre-bind and changed post-bind snapshots are both retained");
        check(occurrences(mainOnly,
                "stage=FILEINFO_BIND;outcome=BOUND")==12,
            "all exact Publisher ID bindings remain visible");
        check(occurrences(mainOnly,
                "stage=PRESENCE_REQUEST;outcome=STARTED")==12
                &&occurrences(mainOnly,
                    "stage=PRESENCE_CALLBACK;outcome=APPLIED")==12,
            "all presence starts and final results remain visible");
        check(transitionQuality.contains(
                "_TAIL_DROPPED_BYTES_0_TAIL_DROPPED_EVENTS_0_COMPACTED_EVENTS_0_COMPACTED_BYTES_0_TRUNCATED_EVENTS_0"),
            "12+ transition trace retains zero diagnostic loss or truncation");
        check(transitionOutput.size()<=DiagnosticSessionBuffer.SESSION_CAP_BYTES
                    +DiagnosticSessionBuffer.PRIORITY_CAP_BYTES+4096,
            "12+ transition diagnostic export stays within the unchanged cap");

        System.out.println("PASS: "+cases+" current-song trace, correlation, privacy, dedup and buffer cases");
    }
}
