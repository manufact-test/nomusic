package pro.celikom.a1exitwitness;

import java.util.ArrayDeque;

/**
 * Bounded, process-local buffer for finite diagnostic events emitted before
 * the clone Application context is available. Activation drains the original
 * event order and makes subsequent appends write directly to the sink.
 */
final class NativePendingDiagnosticEvents {
    interface Sink {
        void write(String line);
    }

    private final int capacity;
    private final ArrayDeque<String> pending = new ArrayDeque<>();
    private Sink sink;
    private long bufferedCount;
    private long droppedCount;

    NativePendingDiagnosticEvents(int capacity) {
        if (capacity < 1) throw new IllegalArgumentException("capacity");
        this.capacity = capacity;
    }

    synchronized void append(String line) {
        if (line == null) return;
        if (sink != null) {
            sink.write(line);
            return;
        }
        if (pending.size() >= capacity) {
            droppedCount++;
            return;
        }
        pending.addLast(line);
        bufferedCount++;
    }

    synchronized void activate(Sink nextSink) {
        if (nextSink == null) return;
        sink = nextSink;
        while (!pending.isEmpty()) {
            String line = pending.peekFirst();
            nextSink.write(line);
            pending.removeFirst();
        }
    }

    synchronized long bufferedCount() {
        return bufferedCount;
    }

    synchronized long droppedCount() {
        return droppedCount;
    }

    synchronized int pendingCount() {
        return pending.size();
    }
}
