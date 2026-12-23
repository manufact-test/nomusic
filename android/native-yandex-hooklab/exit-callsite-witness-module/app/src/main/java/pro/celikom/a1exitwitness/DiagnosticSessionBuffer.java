package pro.celikom.a1exitwitness;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * In-memory bounded session log for the MAINLINE-1 playback process.
 *
 * The audio path only appends finite diagnostic lines to memory. It never
 * opens, rotates, flushes or waits for a file. Export is the only I/O point.
 * The retained session consists of its first 32 KiB and its most recent
 * 480 KiB, with an explicit gap record whenever old tail lines are discarded.
 */
final class DiagnosticSessionBuffer {
    static final int SESSION_CAP_BYTES = 512 * 1024;
    static final int PREFIX_CAP_BYTES = 32 * 1024;
    static final int TAIL_CAP_BYTES = SESSION_CAP_BYTES - PREFIX_CAP_BYTES;
    static final int MAX_LINE_BYTES = 4096;
    static final int PRIORITY_CAP_BYTES = 96 * 1024;

    private final java.io.ByteArrayOutputStream prefix =
        new java.io.ByteArrayOutputStream(PREFIX_CAP_BYTES);
    private final ArrayDeque<byte[]> tail = new ArrayDeque<>();
    // Independent exact control / FileInfo decisions: immune to noisy session tail eviction.
    private final ArrayDeque<byte[]> priority = new ArrayDeque<>();
    private int priorityBytes;
    private long priorityDropped;
    private int tailBytes;
    private long tailDroppedBytes;
    private long tailDroppedEvents;
    private long truncatedEvents;
    private long totalEvents;
    private long totalInputBytes;
    private boolean prefixClosed;
    private final LinkedHashMap<String, Integer> routineSeen = new LinkedHashMap<>();
    private final LinkedHashMap<String, Long> compactedByFamily = new LinkedHashMap<>();
    private long compactedEvents;
    private long compactedBytes;

    synchronized void start() {
        prefix.reset();
        tail.clear();
        priority.clear();
        priorityBytes = 0;
        priorityDropped = 0L;
        tailBytes = 0;
        tailDroppedBytes = 0L;
        tailDroppedEvents = 0L;
        truncatedEvents = 0L;
        totalEvents = 0L;
        totalInputBytes = 0L;
        prefixClosed = false;
        routineSeen.clear();
        compactedByFamily.clear();
        compactedEvents = 0L;
        compactedBytes = 0L;
        append("event=MAINLINE_DIAGNOSTIC_SESSION;origin=START;error=BOUNDED_PREFIX_AND_TAIL;thread=OTHER");
    }

    synchronized void append(String line) {
        if (line == null) return;
        byte[] encoded = (line + "\n").getBytes(StandardCharsets.UTF_8);
        totalEvents++;
        totalInputBytes += encoded.length;
        if (compactRoutine(line, encoded.length)) return;
        if (encoded.length > MAX_LINE_BYTES) {
            // Never cut a multi-byte UTF-8 code point.
            int cut = MAX_LINE_BYTES - 1;
            while (cut > 0 && (encoded[cut] & 0xC0) == 0x80) cut--;
            byte[] bounded = new byte[cut + 1];
            System.arraycopy(encoded, 0, bounded, 0, cut);
            bounded[cut] = '\n';
            encoded = bounded;
            truncatedEvents++;
        }

        if (priorityEvent(line)) {
            while (priorityBytes + encoded.length > PRIORITY_CAP_BYTES && !priority.isEmpty()) {
                priorityBytes -= priority.removeFirst().length;
                priorityDropped++;
            }
            priority.addLast(encoded);
            priorityBytes += encoded.length;
        }
        if (!prefixClosed && prefix.size() + encoded.length <= PREFIX_CAP_BYTES) {
            prefix.write(encoded, 0, encoded.length);
            return;
        }

        prefixClosed = true;
        while (tailBytes + encoded.length > TAIL_CAP_BYTES && !tail.isEmpty()) {
            byte[] removed = tail.removeFirst();
            tailBytes -= removed.length;
            tailDroppedBytes += removed.length;
            tailDroppedEvents++;
        }
        if (encoded.length > TAIL_CAP_BYTES) {
            tailDroppedBytes += encoded.length;
            tailDroppedEvents++;
            return;
        }
        tail.addLast(encoded);
        tailBytes += encoded.length;
    }

    synchronized boolean hasEvents() {
        return totalEvents > 0L;
    }

    synchronized void writeTo(OutputStream output, String section) throws IOException {
        if (output == null) throw new IllegalArgumentException("OUTPUT_REQUIRED");
        byte[] first = prefix.toByteArray();
        output.write(first);
        if (tailDroppedBytes > 0L) {
            line(output, "event=MAINLINE_DIAGNOSTIC_SESSION_GAP;origin=" + safeSection(section)
                + ";error=TAIL_DROPPED_BYTES_" + tailDroppedBytes
                + "_EVENTS_" + tailDroppedEvents + ";thread=OTHER");
        }
        for (byte[] event : tail) output.write(event);
        line(output, "event=MAINLINE_SWITCH_PRIORITY_SECTION;origin=" + safeSection(section)
            + ";error=BEGIN_RETAINED_" + priority.size()
            + "_EVICTED_" + priorityDropped + ";thread=OTHER");
        for (byte[] event : priority) output.write(event);
        line(output, "event=MAINLINE_SWITCH_PRIORITY_SECTION;origin=" + safeSection(section)
            + ";error=END;thread=OTHER");
        for (Map.Entry<String, Long> entry : compactedByFamily.entrySet()) {
            line(output, "event=MAINLINE_DIAGNOSTIC_COMPACT_SUMMARY;origin="
                + entry.getKey() + ";error=SUPPRESSED_" + entry.getValue()
                + ";thread=OTHER");
        }
        line(output, qualityLine(section));
    }

    synchronized String qualityLine(String section) {
        return "event=MAINLINE_DIAGNOSTIC_SESSION_QUALITY;origin=" + safeSection(section)
            + ";error=PREFIX_BYTES_" + prefix.size()
            + "_TAIL_BYTES_" + tailBytes
            + "_TAIL_DROPPED_BYTES_" + tailDroppedBytes
            + "_TAIL_DROPPED_EVENTS_" + tailDroppedEvents
            + "_COMPACTED_EVENTS_" + compactedEvents
            + "_COMPACTED_BYTES_" + compactedBytes
            + "_TRUNCATED_EVENTS_" + truncatedEvents
            + "_TOTAL_EVENTS_" + totalEvents
            + "_TOTAL_INPUT_BYTES_" + totalInputBytes
            + "_SESSION_CAP_BYTES_" + SESSION_CAP_BYTES
            + "_PRIORITY_EVENTS_" + priority.size()
            + "_PRIORITY_DROPPED_" + priorityDropped
            + "_PRIORITY_BYTES_" + priorityBytes
            + ";thread=OTHER";
    }

    /**
     * Only known routine/registration noise is compacted. Song identity,
     * correlation, HTTP, grant, audio lifecycle and failure events never pass
     * this filter. The first sample and each 64th routine sample are retained.
     */
    private boolean compactRoutine(String line, int encodedBytes) {
        String key = null;
        int cadence = 64;
        if (line.startsWith("event=METRICA_API;origin=API_GET_REPORTER;")
                && (line.contains(";error=ENTER;") || line.contains(";error=RETURN;"))) {
            key = line.substring(0, line.indexOf(";thread="));
        } else if ((line.startsWith("event=METRICA_API;origin=API_REPORT_EVENT;")
                || line.startsWith("event=METRICA_API;origin=API_DEVICE_ID;")
                || line.startsWith("event=REPORTER_CALL;origin=REPORTER_EVENT;"))
                && (line.contains(";error=ENTER;") || line.contains(";error=RETURN;"))) {
            // SDK success telemetry is hundreds of identical ENTER/RETURN pairs;
            // it is not crash evidence, playback or a status-correlation event.
            key = line.substring(0, line.indexOf(";thread="));
        } else if (line.startsWith(
                "event=OWN_RES_ROUTE;origin=CLONE;error=LATE_ALREADY_CACHED;")) {
            // Stable repeated resource-route witness; keep first and every 64th.
            key = "event=OWN_RES_ROUTE;origin=CLONE;error=LATE_ALREADY_CACHED";
        } else if (line.startsWith("event=ACCOUNT_QUERY;origin=CLONE_OWN;error=ONE;")) {
            key = "event=ACCOUNT_QUERY;origin=CLONE_OWN;error=ONE";
        } else if (line.contains(";error=REGISTERED;")
                && !line.contains(";corr=") && !line.contains(";revision=")
                && line.contains(";origin=") && line.contains(";thread=")) {
            key = line.substring(0, line.indexOf(";thread="));
            cadence = Integer.MAX_VALUE;
        }
        if (key == null || priorityEvent(line)) return false;
        Integer seen = routineSeen.get(key);
        if (seen == null && routineSeen.size() >= 128)
            routineSeen.remove(routineSeen.keySet().iterator().next());
        int count = seen == null ? 1 : (seen == Integer.MAX_VALUE ? 2 : seen + 1);
        routineSeen.put(key, count);
        if (count == 1 || cadence != Integer.MAX_VALUE && count % cadence == 0)
            return false;
        compactedEvents++;
        compactedBytes += encodedBytes;
        int end = line.indexOf(';');
        String family = end > 6 ? line.substring(6, end) : "UNKNOWN";
        compactedByFamily.put(family, compactedByFamily.getOrDefault(family, 0L) + 1L);
        return true;
    }

    private static boolean priorityEvent(String line) {
        // Keep owner-critical diagnosis independently from the routine tail.
        if (line.startsWith("event=CELIKOM_SONG_STATUS_TRACE;")
                && (line.contains(";stage=METADATA_RESOLUTION;")
                    || line.contains(";stage=WINDOW_EXACT_RESULT;")
                    || line.contains(";stage=PRESENCE_CALLBACK;")
                    || line.contains(";stage=FILEINFO_BIND;")
                    || line.contains(";stage=METADATA_HTTP_RESULT;")))
            return true;
        if (line.startsWith("event=CELIKOM_MODE_SWITCH;")
                || line.contains(";outcome=FAILED;")
                || line.contains(";outcome=TIMEOUT;")
                || line.startsWith("event=METRICA_EXCEPTION;")
                || line.startsWith("event=FATAL_")
                || line.startsWith("event=APP_LIFECYCLE;")
                || line.contains(";stage=PROCESS_RESTART;"))
            return true;
        if (line.startsWith("event=A1_CURRENT_PERIOD_TRACK_ID_JOIN;")) return true;
        if (line.startsWith("event=A1_PUBLIC_TRACK_ID_CANDIDATE;")
                && (line.contains(";source=FILEINFO_API_ARGUMENT;")
                    || line.contains(";source=FILEINFO_RESPONSE_URL;")
                    || line.contains(";source=TCA_CREATOR_CONSTRUCTOR_KEY;")
                    || line.contains(";source=ORIGINAL_TRACK_SOURCE_CREATOR_ID;")))
            return true;
        if (line.startsWith("event=CUSTOMER_PUBLISHER_TRANSPORT;")
                || line.startsWith("event=MAINLINE_OWNER_AUTO_START;")
                || line.startsWith("event=AUDIO_FCK_REPLACEMENT;")) return true;
        if (!line.startsWith("event=MAINLINE_PLAYBACK_TRACE;")) return false;
        return line.contains(";stage=FILEINFO_REQUEST;")
            || line.contains(";stage=FILEINFO_GRANT;")
            || line.contains(";stage=DTO_PATCH;")
            || line.contains(";stage=ORIGINAL_FALLBACK;")
            || line.contains(";stage=GRANT_CACHE;outcome=HIT;")
            || line.contains(";stage=GRANT_CACHE;outcome=COMPLETE_ACCEPTED;")
            || line.contains(";stage=PREFETCH;outcome=OWNER_DISABLED;");
    }

    private static void line(OutputStream output, String value) throws IOException {
        output.write((value + "\n").getBytes(StandardCharsets.UTF_8));
    }

    private static String safeSection(String section) {
        if (section == null) return "UNKNOWN";
        String value = section.toUpperCase(java.util.Locale.ROOT)
            .replaceAll("[^A-Z0-9_]", "_");
        return value.isEmpty() ? "UNKNOWN" : value;
    }
}
