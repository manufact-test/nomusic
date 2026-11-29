package pro.celikom.diagnostics;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Host-tested, process-local diagnostic ledger for owned application operations.
 * Observation only: a token or result must never authorize or control an operation.
 * No arbitrary text, identifiers from external systems, payloads, or wall clock.
 */
public final class OperationTrace {
    public enum Kind { OWN_REQUEST, OWN_TASK, OWN_EXPORT }
    public enum Result { SUCCESS, SKIPPED_NOT_REQUIRED, SKIPPED_MISSING_INPUT,
        REJECTED, CANCELLED, SUPERSEDED, TIMEOUT, IO_ERROR, INTERNAL_ERROR, UNCLASSIFIED }
    public enum Loss { FILTERED, WRITE_FAILED, OBSERVATION_UNAVAILABLE }
    private static final Token UNRECORDED = new Token(0, null, 0);
    public static final class Token {
        private final long begin, ms;
        private final Kind kind;
        private Token(long begin, Kind kind, long ms) {
            this.begin = begin; this.kind = kind; this.ms = ms;
        }
    }
    private static final class Finished {
        final Token token;
        final long end, ms;
        final Result result;
        Finished(Token token, long end, long ms, Result result) {
            this.token = token; this.end = end; this.ms = ms; this.result = result;
        }
    }
    private final int maxPending, maxFinished;
    private final long origin = System.nanoTime();
    private final Map<Long, Token> pending = new LinkedHashMap<>();
    private final ArrayDeque<Finished> finished = new ArrayDeque<>();
    private final EnumMap<Kind, Long> starts = new EnumMap<>(Kind.class);
    private final EnumMap<Kind, Long> skippedCapacity = new EnumMap<>(Kind.class);
    private final EnumMap<Kind, EnumMap<Result, Long>> outcomes = new EnumMap<>(Kind.class);
    private final EnumMap<Loss, Long> loss = new EnumMap<>(Loss.class);
    private long sequence, evicted, invalid;
    public OperationTrace(int maxPending, int maxFinished) {
        if (maxPending < 1 || maxPending > 4096 || maxFinished < 1 || maxFinished > 4096)
            throw new IllegalArgumentException("Invalid diagnostic capacity");
        this.maxPending = maxPending; this.maxFinished = maxFinished;
        for (Kind kind : Kind.values()) {
            starts.put(kind, 0L); skippedCapacity.put(kind, 0L);
            EnumMap<Result, Long> counts = new EnumMap<>(Result.class);
            for (Result result : Result.values()) counts.put(result, 0L);
            outcomes.put(kind, counts);
        }
        for (Loss reason : Loss.values()) loss.put(reason, 0L);
    }
    private long ms() { return Math.max(0L, (System.nanoTime() - origin) / 1_000_000L); }
    public synchronized Token begin(Kind kind) {
        if (kind == null) { invalid++; return UNRECORDED; }
        if (pending.size() >= maxPending) {
            skippedCapacity.put(kind, skippedCapacity.get(kind) + 1);
            return UNRECORDED;
        }
        Token token = new Token(++sequence, kind, ms());
        pending.put(token.begin, token);
        starts.put(kind, starts.get(kind) + 1);
        return token;
    }
    public synchronized void end(Token token, Result result) {
        if (token == UNRECORDED) return;
        if (token == null || result == null || pending.get(token.begin) != token) {
            invalid++; return;
        }
        pending.remove(token.begin);
        EnumMap<Result, Long> counts = outcomes.get(token.kind);
        counts.put(result, counts.get(result) + 1);
        if (finished.size() >= maxFinished) { finished.removeFirst(); evicted++; }
        finished.addLast(new Finished(token, ++sequence, ms(), result));
    }
    public synchronized void noteLoss(Loss reason) {
        if (reason == null) { invalid++; return; }
        loss.put(reason, loss.get(reason) + 1);
    }
    /** Immutable, consistent snapshot, serialized by caller after releasing the lock.
     * Each finished record retains both endpoints; pending records are explicit.
     * Totals are exact even when older complete records are evicted.
     * Ordering and IDs are valid only within this ledger instance.
     */
    public synchronized List<String> snapshot() {
        List<String> lines = new ArrayList<>();
        lines.add("SCHEMA=OWN_OPERATION_V1;SCOPE=PROCESS_LOCAL;SEQ=" + sequence
            + ";AT_MS=" + ms() + ";PENDING=" + pending.size() + ";RETAINED=" + finished.size()
            + ";EVICTED=" + evicted + ";INVALID=" + invalid);
        for (Kind kind : Kind.values()) {
            long active = pending.values().stream().filter(t -> t.kind == kind).count();
            lines.add("TOTAL=" + kind + ";BEGUN=" + starts.get(kind) + ";PENDING=" + active
                + ";CAPACITY_UNRECORDED=" + skippedCapacity.get(kind));
            for (Result result : Result.values()) {
                long n = outcomes.get(kind).get(result);
                if (n != 0) lines.add("OUTCOME=" + kind + ";RESULT=" + result + ";COUNT=" + n);
            }
        }
        for (Loss reason : Loss.values()) lines.add("LOSS=" + reason + ";COUNT=" + loss.get(reason));
        for (Finished f : finished) lines.add("OP=" + f.token.begin + ";KIND=" + f.token.kind
            + ";BEGIN_MS=" + f.token.ms + ";END_SEQ=" + f.end + ";END_MS=" + f.ms
            + ";RESULT=" + f.result);
        for (Token t : pending.values()) lines.add("OP=" + t.begin + ";KIND=" + t.kind
            + ";BEGIN_MS=" + t.ms + ";RESULT=PENDING");
        return List.copyOf(lines);
    }
}
