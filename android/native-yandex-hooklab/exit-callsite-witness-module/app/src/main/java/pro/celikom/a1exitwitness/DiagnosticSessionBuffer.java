package pro.celikom.a1exitwitness;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;

/**
 * In-memory bounded session log for the MAINLINE-1 playback process.
 *
 * The audio path only appends finite diagnostic lines to memory. It never
 * opens, rotates, flushes or waits for a file. Export is the only I/O point.
 * The retained session consists of its first 32 KiB and its most recent
 * 224 KiB, with an explicit gap record whenever old tail lines are discarded.
 */
final class DiagnosticSessionBuffer {
    static final int SESSION_CAP_BYTES = 256 * 1024;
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
        append("event=MAINLINE_DIAGNOSTIC_SESSION;origin=START;error=BOUNDED_PREFIX_AND_TAIL;thread=OTHER");
    }

    synchronized void append(String line) {
        if (line == null) return;
        byte[] encoded = (line + "\n").getBytes(StandardCharsets.UTF_8);
        totalEvents++;
        totalInputBytes += encoded.length;
        if (encoded.length > MAX_LINE_BYTES) {
            byte[] bounded = new byte[MAX_LINE_BYTES];
            System.arraycopy(encoded, 0, bounded, 0, MAX_LINE_BYTES - 1);
            bounded[MAX_LINE_BYTES - 1] = '\n';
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
        line(output, qualityLine(section));
    }

    synchronized String qualityLine(String section) {
        return "event=MAINLINE_DIAGNOSTIC_SESSION_QUALITY;origin=" + safeSection(section)
            + ";error=PREFIX_BYTES_" + prefix.size()
            + "_TAIL_BYTES_" + tailBytes
            + "_TAIL_DROPPED_BYTES_" + tailDroppedBytes
            + "_TAIL_DROPPED_EVENTS_" + tailDroppedEvents
            + "_PRIORITY_EVENTS_" + priority.size()
            + "_PRIORITY_DROPPED_" + priorityDropped
            + "_PRIORITY_BYTES_" + priorityBytes
            + "_TRUNCATED_EVENTS_" + truncatedEvents
            + "_TOTAL_EVENTS_" + totalEvents
            + "_TOTAL_INPUT_BYTES_" + totalInputBytes
            + "_SESSION_CAP_BYTES_" + SESSION_CAP_BYTES
            + ";thread=OTHER";
    }

    private static boolean priorityEvent(String line) {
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
