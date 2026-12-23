package pro.celikom.a1exitwitness;

import java.io.ByteArrayOutputStream;
import java.nio.charset.StandardCharsets;

public final class DiagnosticSessionBufferTest {
    private static void check(boolean value, String label) {
        if (!value) throw new AssertionError(label);
    }

    public static void main(String[] args) throws Exception {
        DiagnosticSessionBuffer small = new DiagnosticSessionBuffer();
        small.start();
        small.append("event=FIRST;origin=TEST;error=ONE;thread=OTHER");
        small.append("event=LAST;origin=TEST;error=TWO;thread=OTHER");
        ByteArrayOutputStream smallOut = new ByteArrayOutputStream();
        small.writeTo(smallOut, "MAIN");
        String smallText = new String(smallOut.toByteArray(), StandardCharsets.UTF_8);
        check(smallText.contains("MAINLINE_DIAGNOSTIC_SESSION"), "SESSION_MARKER");
        check(smallText.indexOf("event=FIRST") < smallText.indexOf("event=LAST"),
            "SMALL_SESSION_ORDER");
        check(smallText.contains("_TAIL_DROPPED_BYTES_0_"), "NO_DROP_SUMMARY");
        check(!smallText.contains("SESSION_GAP"), "NO_GAP_FOR_SMALL_SESSION");

        DiagnosticSessionBuffer bounded = new DiagnosticSessionBuffer();
        bounded.start();
        bounded.append("event=PREFIX_SENTINEL;origin=TEST;error=FIRST;thread=OTHER");
        for (int i = 0; i < 7000; i++) {
            bounded.append(String.format(java.util.Locale.ROOT,
                "event=FILL_%05d;origin=TEST;error=%0100d;thread=OTHER", i, i));
        }
        bounded.append("event=TAIL_SENTINEL;origin=TEST;error=LAST;thread=OTHER");
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        bounded.writeTo(out, "MAIN");
        byte[] bytes = out.toByteArray();
        String text = new String(bytes, StandardCharsets.UTF_8);
        check(text.contains("event=PREFIX_SENTINEL"), "PRESERVE_SESSION_BEGINNING");
        check(text.contains("event=TAIL_SENTINEL"), "PRESERVE_SESSION_END");
        check(text.contains("MAINLINE_DIAGNOSTIC_SESSION_GAP"), "EXPLICIT_GAP");
        check(text.contains("_TAIL_DROPPED_EVENTS_"), "DROPPED_EVENT_COUNT");
        check(text.contains("_SESSION_CAP_BYTES_524288"), "BOUNDED_CAP_REPORTED");
        check(bytes.length <= DiagnosticSessionBuffer.SESSION_CAP_BYTES + 1024,
            "BOUNDED_EXPORT_SIZE");
        check(text.indexOf("event=PREFIX_SENTINEL")
            < text.indexOf("MAINLINE_DIAGNOSTIC_SESSION_GAP"), "PREFIX_BEFORE_GAP");
        check(text.indexOf("MAINLINE_DIAGNOSTIC_SESSION_GAP")
            < text.indexOf("event=TAIL_SENTINEL"), "GAP_BEFORE_TAIL");
        check(!text.contains("event=FILL_01000"), "MIDDLE_TAIL_WAS_TRIMMED");
        DiagnosticSessionBuffer compact = new DiagnosticSessionBuffer();
        compact.start();
        for (int i = 0; i < 5000; i++) {
            compact.append("event=METRICA_API;origin=API_GET_REPORTER;error=ENTER;thread=OTHER");
            compact.append("event=METRICA_API;origin=API_GET_REPORTER;error=RETURN;thread=OTHER");
            compact.append("event=ACCOUNT_QUERY;origin=CLONE_OWN;error=ONE;thread=OTHER");
            compact.append("event=METRICA_API;origin=API_REPORT_EVENT;error=ENTER;thread=MAIN");
            compact.append("event=METRICA_API;origin=API_REPORT_EVENT;error=RETURN;thread=MAIN");
            compact.append("event=REPORTER_CALL;origin=REPORTER_EVENT;error=ENTER;thread=MAIN");
            compact.append("event=REPORTER_CALL;origin=REPORTER_EVENT;error=RETURN;thread=MAIN");
            compact.append("event=OWN_RES_ROUTE;origin=CLONE;error=LATE_ALREADY_CACHED;thread=MAIN");
        }
        compact.append("event=CELIKOM_SONG_STATUS_TRACE;stage=METADATA_RESOLUTION;outcome=APPROVED;reason=UNIQUE;thread=MAIN");
        compact.append("event=CELIKOM_MODE_SWITCH;origin=OWNER;error=START;thread=MAIN");
        compact.append("event=METRICA_EXCEPTION;origin=SDK;error=FAILURE;thread=MAIN");
        compact.append("event=MAINLINE_PLAYBACK_TRACE;corr=COLDTEST;seq=1;elapsed_ms=1000;stage=PREFETCH;outcome=REQUESTED;thread=MAIN");
        compact.append("event=MAINLINE_PLAYBACK_TRACE;corr=COLDTEST;seq=26;elapsed_ms=2810;stage=AUDIOTRACK_PLAY;outcome=UNIQUE_RECENT_CODEC;thread=OTHER");
        ByteArrayOutputStream compactOut = new ByteArrayOutputStream();
        compact.writeTo(compactOut, "MAIN");
        String compactText = new String(compactOut.toByteArray(), StandardCharsets.UTF_8);
        check(!compactText.contains("MAINLINE_DIAGNOSTIC_SESSION_GAP"),
            "ROUTINE_STORM_MUST_NOT_EVICT_CRITICAL_EVENTS");
        check(compactText.contains("stage=METADATA_RESOLUTION;outcome=APPROVED")
                && compactText.contains("event=CELIKOM_MODE_SWITCH")
                && compactText.contains("event=METRICA_EXCEPTION"),
            "CRITICAL_STATUS_MODE_AND_EXCEPTION_RETAINED");
        check(compactText.contains("_COMPACTED_EVENTS_")
                && compactText.contains("origin=METRICA_API;error=SUPPRESSED_"),
            "SUPPRESSION_TRANSPARENT_IN_OWNER_EXPORT");
        check(compactText.contains("origin=REPORTER_CALL;error=SUPPRESSED_")
                && compactText.contains("origin=OWN_RES_ROUTE;error=SUPPRESSED_"),
            "A1_493_REPORTER_AND_ROUTING_NOISE_COUNTS");
        check(compactText.contains("corr=COLDTEST;seq=1;elapsed_ms=1000")
                && compactText.contains("corr=COLDTEST;seq=26;elapsed_ms=2810"),
            "A1_493_COLD_PIPELINE_EVENTS_RETAINED");
        DiagnosticSessionBuffer utf8 = new DiagnosticSessionBuffer();
        utf8.start();
        utf8.append("event=UTF8;origin=TEST;error="+"я".repeat(2200)+";thread=OTHER");
        ByteArrayOutputStream utf8Out = new ByteArrayOutputStream();
        utf8.writeTo(utf8Out,"MAIN");
        String utf8Text = new String(utf8Out.toByteArray(),StandardCharsets.UTF_8);
        check(!utf8Text.contains("\uFFFD") && utf8Text.contains("_TRUNCATED_EVENTS_1"),
            "TRUNCATION_KEEPS_VALID_UTF8");
        DiagnosticSessionBuffer identityPriority = new DiagnosticSessionBuffer();
        identityPriority.start();
        for (int i = 0; i < 7000; i++) {
            identityPriority.append(String.format(java.util.Locale.ROOT,
                "event=IDB_FILL_%05d;origin=TEST;error=%0100d;thread=OTHER", i, i));
        }
        identityPriority.append("event=A1_CURRENT_PERIOD_TRACK_ID_JOIN;build=A1_512;seq=1;outcome=EXACT_CURRENT_PERIOD_CREATOR_ID;thread=OTHER");
        identityPriority.append("event=A1_PUBLIC_TRACK_ID_CANDIDATE;source=FILEINFO_API_ARGUMENT;candidate=27323616;thread=OTHER");
        ByteArrayOutputStream identityOut = new ByteArrayOutputStream();
        identityPriority.writeTo(identityOut,"MAIN");
        String identityText = new String(identityOut.toByteArray(),StandardCharsets.UTF_8);
        check(identityText.contains("event=A1_CURRENT_PERIOD_TRACK_ID_JOIN;build=A1_512;seq=1"),
            "A1_512_CURRENT_PERIOD_JOIN_SURVIVES_TAIL_EVICTION");
        check(identityText.contains("source=FILEINFO_API_ARGUMENT;candidate=27323616"),
            "A1_512_FILEINFO_ISSUER_CANDIDATE_SURVIVES_TAIL_EVICTION");
        check(identityText.contains("BEGIN_RETAINED_2_EVICTED_0"),
            "A1_512_PRIORITY_EVENTS_HAVE_EXPLICIT_RETENTION_COUNT");
        System.out.println("MAINLINE_DIAGNOSTIC_SESSION_BUFFER_PASS");
    }
}
