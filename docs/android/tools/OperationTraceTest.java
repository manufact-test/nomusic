package pro.celikom.diagnostics;

import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicReference;
import static pro.celikom.diagnostics.OperationTrace.Kind.*;
import static pro.celikom.diagnostics.OperationTrace.Result.*;
import static pro.celikom.diagnostics.OperationTrace.Loss.*;

public final class OperationTraceTest {
    private static int passed;
    private static void has(List<String> rows, String expected) {
        if (rows.stream().noneMatch(r -> r.contains(expected))) throw new AssertionError(expected);
    }
    private static void check(boolean value) { if (!value) throw new AssertionError(); }
    private static void pass() { passed++; }
    private static void consistency(List<String> rows) {
        long begun = 0, pending = 0, ended = 0;
        for (String line : rows) {
            if (line.startsWith("TOTAL=")) {
                String[] fields = line.split(";");
                begun += Long.parseLong(fields[1].split("=")[1]);
                pending += Long.parseLong(fields[2].split("=")[1]);
            } else if (line.startsWith("OUTCOME=")) {
                ended += Long.parseLong(line.split(";COUNT=")[1]);
            }
        }
        check(begun == pending + ended);
    }
    public static void main(String[] args) throws Exception {
        OperationTrace t = new OperationTrace(4, 4);
        var a = t.begin(OWN_REQUEST); var b = t.begin(OWN_REQUEST);
        t.end(b, SUCCESS); t.end(a, SUPERSEDED);
        var rows = t.snapshot();
        has(rows, "OP=2;KIND=OWN_REQUEST"); has(rows, "END_SEQ=3");
        has(rows, "OP=1;KIND=OWN_REQUEST"); has(rows, "END_SEQ=4");
        has(rows, "RESULT=SUPERSEDED;COUNT=1"); consistency(rows); pass();

        t = new OperationTrace(1, 2);
        a = t.begin(OWN_TASK); b = t.begin(OWN_TASK);
        t.end(b, SUCCESS);
        rows = t.snapshot(); has(rows, "CAPACITY_UNRECORDED=1"); has(rows, "RESULT=PENDING");
        consistency(rows); t.end(a, CANCELLED); pass();

        t = new OperationTrace(2, 1);
        t.end(t.begin(OWN_TASK), SUCCESS); t.end(t.begin(OWN_TASK), IO_ERROR);
        rows = t.snapshot(); has(rows, "EVICTED=1"); has(rows, "RESULT=SUCCESS;COUNT=1");
        has(rows, "RESULT=IO_ERROR;COUNT=1"); consistency(rows); pass();

        t = new OperationTrace(2, 2);
        OperationTrace other = new OperationTrace(2, 2);
        a = t.begin(OWN_EXPORT); b = other.begin(OWN_EXPORT);
        t.end(b, SUCCESS); t.end(a, SUCCESS); t.end(a, SUCCESS);
        rows = t.snapshot(); has(rows, "INVALID=2"); has(rows, "RESULT=SUCCESS;COUNT=1");
        consistency(rows); pass();

        t = new OperationTrace(2, 2);
        t.noteLoss(FILTERED); t.noteLoss(WRITE_FAILED); t.noteLoss(OBSERVATION_UNAVAILABLE);
        rows = t.snapshot(); has(rows, "LOSS=FILTERED;COUNT=1");
        has(rows, "LOSS=WRITE_FAILED;COUNT=1"); has(rows, "LOSS=OBSERVATION_UNAVAILABLE;COUNT=1"); pass();

        t = new OperationTrace(2, 2);
        a = t.begin(OWN_TASK); rows = t.snapshot(); t.end(a, SKIPPED_MISSING_INPUT);
        has(rows, "RESULT=PENDING"); has(t.snapshot(), "RESULT=SKIPPED_MISSING_INPUT;COUNT=1");
        try { rows.add("bad"); throw new AssertionError(); } catch (UnsupportedOperationException expected) {}
        pass();

        final OperationTrace concurrent = new OperationTrace(16, 8);
        CountDownLatch start = new CountDownLatch(1);
        AtomicReference<Throwable> failure = new AtomicReference<>();
        Thread[] workers = new Thread[8];
        for (int i = 0; i < workers.length; i++) {
            workers[i] = new Thread(() -> {
                try { start.await();
                    for (int n = 0; n < 1000; n++) {
                        var token = concurrent.begin(OWN_TASK);
                        concurrent.end(token, SUCCESS);
                        if (n % 20 == 0) consistency(concurrent.snapshot());
                    }
                } catch (Throwable ex) { failure.compareAndSet(null, ex); }
            });
            workers[i].start();
        }
        start.countDown();
        for (Thread worker : workers) worker.join();
        if (failure.get() != null) throw new AssertionError(failure.get());
        rows = concurrent.snapshot(); consistency(rows);
        has(rows, "BEGUN=8000;PENDING=0;CAPACITY_UNRECORDED=0");
        has(rows, "RESULT=SUCCESS;COUNT=8000"); has(rows, "EVICTED=7992");
        has(rows, "INVALID=0"); pass();

        for (var method : OperationTrace.class.getDeclaredMethods())
            for (var type : method.getParameterTypes()) check(type != String.class);
        check(rows.stream().noneMatch(s -> s.contains("http") || s.contains("@")));
        pass();
        System.out.println("OWN_DIAGNOSTIC_CORE_PASS " + passed + "/8");
    }
}
