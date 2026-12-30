package pro.celikom.a1exitwitness;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public final class NativePendingDiagnosticEventsTest {
    private static void check(boolean value, String message) {
        if (!value) throw new AssertionError(message);
    }

    private static void testPreContextEventsFlushInOrderAndOnlyOnce() {
        NativePendingDiagnosticEvents events = new NativePendingDiagnosticEvents(4);
        List<String> written = new ArrayList<>();
        events.append("early-a");
        events.append("early-b");
        check(events.pendingCount() == 2, "PRECONTEXT_EVENTS_BUFFERED");
        check(events.bufferedCount() == 2, "PRECONTEXT_BUFFER_COUNT");
        check(written.isEmpty(), "NO_WRITE_BEFORE_CONTEXT");
        events.activate(written::add);
        check(written.equals(Arrays.asList("early-a", "early-b")),
            "PRECONTEXT_EVENTS_FLUSHED_IN_ORDER");
        check(events.pendingCount() == 0, "BUFFER_DRAINED");
        events.append("late-c");
        check(written.equals(Arrays.asList("early-a", "early-b", "late-c")),
            "POSTCONTEXT_EVENT_WRITTEN_DIRECTLY");
        events.activate(written::add);
        check(written.equals(Arrays.asList("early-a", "early-b", "late-c")),
            "REACTIVATION_DOES_NOT_DUPLICATE");
    }

    private static void testCapacityIsBoundedAndOverflowIsCounted() {
        NativePendingDiagnosticEvents events = new NativePendingDiagnosticEvents(2);
        events.append("keep-a");
        events.append("keep-b");
        events.append("drop-c");
        check(events.pendingCount() == 2, "BUFFER_CAPACITY_ENFORCED");
        check(events.bufferedCount() == 2, "BUFFERED_COUNT_EXACT");
        check(events.droppedCount() == 1, "OVERFLOW_COUNT_EXACT");
        List<String> written = new ArrayList<>();
        events.activate(written::add);
        check(written.equals(Arrays.asList("keep-a", "keep-b")),
            "OLDEST_EVENTS_RETAINED_WITHOUT_UNBOUNDED_GROWTH");
    }

    public static void main(String[] args) {
        testPreContextEventsFlushInOrderAndOnlyOnce();
        testCapacityIsBoundedAndOverflowIsCounted();
        System.out.println("NativePendingDiagnosticEventsTest: PASS");
    }
}
