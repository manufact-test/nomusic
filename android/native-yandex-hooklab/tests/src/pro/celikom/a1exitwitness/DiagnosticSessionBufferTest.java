package pro.celikom.a1exitwitness;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;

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
        testSlowExportDoesNotBlockAppend();
        System.out.println("MAINLINE_DIAGNOSTIC_SESSION_BUFFER_PASS");
    }

    private static void testSlowExportDoesNotBlockAppend() throws Exception {
        DiagnosticSessionBuffer buffer = new DiagnosticSessionBuffer();
        buffer.start();
        buffer.append("event=MAINLINE_PLAYBACK_TRACE;stage=FILEINFO_REQUEST;outcome=OK;thread=OTHER");
        ByteArrayOutputStream expected = new ByteArrayOutputStream();
        buffer.writeTo(expected, "MAIN");

        CountDownLatch sinkEntered = new CountDownLatch(1);
        CountDownLatch releaseSink = new CountDownLatch(1);
        CountDownLatch appended = new CountDownLatch(1);
        AtomicReference<Throwable> failure = new AtomicReference<>();
        ByteArrayOutputStream actual = new ByteArrayOutputStream();
        OutputStream slowSink = new OutputStream() {
            private void awaitRelease() throws IOException {
                sinkEntered.countDown();
                try {
                    if (!releaseSink.await(10, TimeUnit.SECONDS))
                        throw new IOException("TEST_SINK_TIMEOUT");
                } catch (InterruptedException interrupted) {
                    Thread.currentThread().interrupt();
                    throw new IOException(interrupted);
                }
            }
            @Override public void write(int value) throws IOException {
                awaitRelease();
                actual.write(value);
            }
            @Override public void write(byte[] bytes, int offset, int count) throws IOException {
                awaitRelease();
                actual.write(bytes, offset, count);
            }
        };
        Thread exporter = new Thread(() -> {
            try { buffer.writeTo(slowSink, "MAIN"); }
            catch (Throwable problem) { failure.compareAndSet(null, problem); }
        }, "test-slow-diagnostic-output");
        String later = "event=MAINLINE_PLAYBACK_TRACE;stage=FILEINFO_GRANT;outcome=OK;thread=OTHER";
        Thread writer = new Thread(() -> {
            try { buffer.append(later); appended.countDown(); }
            catch (Throwable problem) { failure.compareAndSet(null, problem); }
        }, "test-continued-diagnostic-append");
        exporter.setDaemon(true);
        writer.setDaemon(true);
        exporter.start();
        boolean appendWhileSinkBlocked;
        try {
            check(sinkEntered.await(5, TimeUnit.SECONDS), "SLOW_SINK_ENTERED");
            writer.start();
            appendWhileSinkBlocked = appended.await(3, TimeUnit.SECONDS);
        } finally {
            releaseSink.countDown();
            exporter.join(5000);
            writer.join(5000);
        }
        check(!exporter.isAlive() && !writer.isAlive(), "EXPORT_THREADS_FINISHED");
        if (failure.get() != null) throw new AssertionError("EXPORT_THREAD_FAILURE", failure.get());
        check(appendWhileSinkBlocked, "A1_614_APPEND_MUST_NOT_WAIT_FOR_FILE_OUTPUT");
        check(Arrays.equals(expected.toByteArray(), actual.toByteArray()),
            "A1_614_EXPORT_IS_BYTE_EXACT_AT_SNAPSHOT_BOUNDARY");
        ByteArrayOutputStream after = new ByteArrayOutputStream();
        buffer.writeTo(after, "MAIN");
        check(after.toString(StandardCharsets.UTF_8.name()).contains(later),
            "A1_614_LATER_EVENT_RETAINED_FOR_NEXT_EXPORT");
        try {
            buffer.writeTo(new OutputStream() {
                @Override public void write(int value) throws IOException {
                    throw new IOException("TEST_OUTPUT_FAILURE");
                }
            }, "MAIN");
            throw new AssertionError("A1_614_OUTPUT_ERROR_MUST_PROPAGATE");
        } catch (IOException expectedFailure) {
            check("TEST_OUTPUT_FAILURE".equals(expectedFailure.getMessage()), "OUTPUT_FAILURE_UNCHANGED");
        }
        ByteArrayOutputStream retry = new ByteArrayOutputStream();
        buffer.writeTo(retry, "MAIN");
        check(Arrays.equals(after.toByteArray(), retry.toByteArray()), "A1_614_FAILED_EXPORT_DOES_NOT_MUTATE_BUFFER");
        System.out.println("A1_614_DIAGNOSTIC_SNAPSHOT_WITHOUT_OUTPUT_LOCK_PASS");
    }
}
