package pro.celikom.a1exitwitness;

// BETA112 owner-only HONOR50 export checkpoint; runtime behavior is unchanged.

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;

/**
 * Request-scoped short-lived grants for the F_ckCensor-style FileInfo path.
 * Each publisher TrackId owns an independent cached grant and pending request.
 * Tokens prevent a late completion from replacing a newer request for that ID.
 */
final class FileInfoGrantCache<T> {
    static final int MAX_GRANTS = 64;
    static final int MAX_PENDING = 32;

    static final class Pending {
        final String trackId;
        final long ownerEpoch;
        final long sequence;
        private final CountDownLatch done = new CountDownLatch(1);

        Pending(String trackId, long ownerEpoch, long sequence) {
            this.trackId = trackId;
            this.ownerEpoch = ownerEpoch;
            this.sequence = sequence;
        }

        boolean await(long timeout, TimeUnit unit) throws InterruptedException {
            return done.await(timeout, unit);
        }

        void release() {
            done.countDown();
        }
    }

    static final class Request<T> {
        final T cachedGrant;
        final Pending pending;
        final boolean shouldStart;

        Request(T cachedGrant, Pending pending, boolean shouldStart) {
            this.cachedGrant = cachedGrant;
            this.pending = pending;
            this.shouldStart = shouldStart;
        }
    }

    private static final class Stored<T> {
        final long ownerEpoch;
        final long storedAtMs;
        final T grant;

        Stored(long ownerEpoch, long storedAtMs, T grant) {
            this.ownerEpoch = ownerEpoch;
            this.storedAtMs = storedAtMs;
            this.grant = grant;
        }
    }

    private final Map<String, Stored<T>> grants = new LinkedHashMap<>();
    private final Map<String, Pending> pending = new LinkedHashMap<>();
    private long nextSequence;

    synchronized Request<T> acquire(
            String trackId, long ownerEpoch, long nowMs, long ttlMs) {
        if (trackId == null || trackId.isEmpty() || ttlMs <= 0L)
            return new Request<>(null, null, false);

        Stored<T> stored = grants.get(trackId);
        if (stored != null) {
            if (stored.ownerEpoch == ownerEpoch) {
                if (nowMs >= stored.storedAtMs
                        && nowMs - stored.storedAtMs < ttlMs) {
                    return new Request<>(stored.grant, null, false);
                }
                grants.remove(trackId);
            } else if (stored.ownerEpoch > ownerEpoch) {
                // A late caller from an older owner epoch cannot evict newer state.
                return new Request<>(null, null, false);
            } else {
                grants.remove(trackId);
            }
        }

        Pending inFlight = pending.get(trackId);
        if (inFlight != null && inFlight.ownerEpoch == ownerEpoch)
            return new Request<>(null, inFlight, false);
        if (inFlight != null) {
            if (inFlight.ownerEpoch > ownerEpoch)
                return new Request<>(null, null, false);
            pending.remove(trackId);
            inFlight.release();
        }

        Pending created = new Pending(trackId, ownerEpoch, ++nextSequence);
        pending.put(trackId, created);
        trimPending();
        return new Request<>(null, created, pending.get(trackId) == created);
    }

    synchronized T get(String trackId, long ownerEpoch, long nowMs, long ttlMs) {
        Stored<T> stored = grants.get(trackId);
        if (stored == null) return null;
        if (stored.ownerEpoch != ownerEpoch) {
            // Reads from a stale caller are misses, never destructive to a newer epoch.
            if (stored.ownerEpoch < ownerEpoch) grants.remove(trackId);
            return null;
        }
        if (nowMs < stored.storedAtMs || nowMs - stored.storedAtMs >= ttlMs) {
            grants.remove(trackId);
            return null;
        }
        return stored.grant;
    }

    synchronized Pending pending(String trackId, long ownerEpoch) {
        Pending current = pending.get(trackId);
        return current != null && current.ownerEpoch == ownerEpoch ? current : null;
    }

    boolean complete(Pending token, T grant, long nowMs) {
        boolean accepted = false;
        synchronized (this) {
            if (token != null && grant != null
                    && pending.get(token.trackId) == token) {
                pending.remove(token.trackId);
                grants.put(token.trackId,
                    new Stored<>(token.ownerEpoch, nowMs, grant));
                trimGrants();
                accepted = true;
            }
        }
        if (token != null) token.release();
        return accepted;
    }

    void fail(Pending token) {
        if (token == null) return;
        synchronized (this) {
            if (pending.get(token.trackId) == token)
                pending.remove(token.trackId);
        }
        token.release();
    }

    synchronized void invalidate(
            String trackId, long ownerEpoch, T expectedGrant) {
        Stored<T> stored = grants.get(trackId);
        if (stored != null && stored.ownerEpoch == ownerEpoch
                && stored.grant == expectedGrant) {
            grants.remove(trackId);
        }
    }

    void clear() {
        Pending[] waiting;
        synchronized (this) {
            waiting = pending.values().toArray(new Pending[0]);
            pending.clear();
            grants.clear();
        }
        for (Pending item : waiting) item.release();
    }

    synchronized int grantCount() {
        return grants.size();
    }

    synchronized int pendingCount() {
        return pending.size();
    }

    private void trimGrants() {
        while (grants.size() > MAX_GRANTS) {
            String oldest = grants.keySet().iterator().next();
            grants.remove(oldest);
        }
    }

    private void trimPending() {
        while (pending.size() > MAX_PENDING) {
            String oldest = pending.keySet().iterator().next();
            Pending removed = pending.remove(oldest);
            if (removed != null) removed.release();
        }
    }
}
