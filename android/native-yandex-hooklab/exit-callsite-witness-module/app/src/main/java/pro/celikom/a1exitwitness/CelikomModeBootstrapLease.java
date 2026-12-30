package pro.celikom.a1exitwitness;

/**
 * A1-479: pure, deterministic gate for an explicitly authorized mode handoff.
 * A local lease is never a replacement for a fresh signed audio grant.
 * No Android API, network calls, player calls or vendor state.
 */
final class CelikomModeBootstrapLease {
    static final long MAX_AGE_MS = 20000L;

    enum Verdict {
        ACCEPT_START, ACCEPT_STOP,
        NO_REQUEST, MODE_MISMATCH, AUTH_MISMATCH, NOT_CONSUMED,
        REPLAY, STALE, GENERATION_MISMATCH, PROCESS_MISMATCH, SESSION_REQUIRED
    }

    private CelikomModeBootstrapLease() {}

    static Verdict inspect(long requested, long authorized, long helperConsumed,
            long alreadyBootstrapped, long requestedAtMs, long nowMs,
            long requestedGeneration, long persistedGeneration,
            int requestedMainPid, int currentMainPid,
            String mode, boolean manualStopped, boolean hasOwnerSession) {
        if (requested <= 0L) return Verdict.NO_REQUEST;
        if (authorized != requested) return Verdict.AUTH_MISMATCH;
        if (helperConsumed != requested) return Verdict.NOT_CONSUMED;
        if (alreadyBootstrapped == requested) return Verdict.REPLAY;
        if (requestedAtMs <= 0L || nowMs < requestedAtMs
                || nowMs - requestedAtMs > MAX_AGE_MS) return Verdict.STALE;
        if (requestedGeneration <= 0L
                || requestedGeneration != persistedGeneration)
            return Verdict.GENERATION_MISMATCH;
        if (requestedMainPid <= 1 || currentMainPid <= 1
                || currentMainPid == requestedMainPid)
            return Verdict.PROCESS_MISMATCH;
        if ("STOP".equals(mode)) return manualStopped
                ? Verdict.ACCEPT_STOP : Verdict.MODE_MISMATCH;
        if (!"START".equals(mode) || manualStopped)
            return Verdict.MODE_MISMATCH;
        return hasOwnerSession ? Verdict.ACCEPT_START : Verdict.SESSION_REQUIRED;
    }
}
