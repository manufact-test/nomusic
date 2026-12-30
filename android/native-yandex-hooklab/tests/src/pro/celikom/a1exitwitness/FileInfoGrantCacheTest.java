package pro.celikom.a1exitwitness;

import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

public final class FileInfoGrantCacheTest {
    public static void main(String[] args) throws Exception {
        independentTrackIds();
        duplicateTrackIdIsCoalesced();
        staleCompletionCannotReplaceNewRequest();
        ownerEpochIsBound();
        ttlExpires();
        clearReleasesWaiters();
        responseWaitObservesCompletedGrant();
        System.out.println("CELIKOM_FILEINFO_PER_TRACK_GRANT_CACHE_PASS");
    }

    private static void independentTrackIds() {
        FileInfoGrantCache<String> cache = new FileInfoGrantCache<>();
        FileInfoGrantCache.Request<String> a = cache.acquire("101", 7L, 1000L, 30000L);
        FileInfoGrantCache.Request<String> b = cache.acquire("202", 7L, 1000L, 30000L);
        check(a.shouldStart && b.shouldStart, "different IDs must start independently");
        check(cache.complete(a.pending, "grant-a", 1100L), "track A completion");
        check(cache.complete(b.pending, "grant-b", 1200L), "track B completion");
        check("grant-a".equals(cache.get("101", 7L, 1201L, 30000L)), "track A cache");
        check("grant-b".equals(cache.get("202", 7L, 1201L, 30000L)), "track B cache");
    }

    private static void duplicateTrackIdIsCoalesced() {
        FileInfoGrantCache<String> cache = new FileInfoGrantCache<>();
        FileInfoGrantCache.Request<String> first = cache.acquire("303", 4L, 1000L, 30000L);
        FileInfoGrantCache.Request<String> second = cache.acquire("303", 4L, 1001L, 30000L);
        check(first.shouldStart, "first request starts");
        check(!second.shouldStart, "duplicate request does not start");
        check(first.pending == second.pending, "duplicate joins same pending request");
    }

    private static void staleCompletionCannotReplaceNewRequest() throws Exception {
        FileInfoGrantCache<String> cache = new FileInfoGrantCache<>();
        FileInfoGrantCache.Request<String> old = cache.acquire("404", 1L, 1000L, 30000L);
        cache.clear();
        FileInfoGrantCache.Request<String> fresh = cache.acquire("404", 1L, 1001L, 30000L);
        check(old.pending.await(0L, TimeUnit.MILLISECONDS), "clear releases old waiter");
        check(!cache.complete(old.pending, "stale", 1100L), "stale completion rejected");
        check(cache.get("404", 1L, 1101L, 30000L) == null, "stale grant not cached");
        check(cache.complete(fresh.pending, "fresh", 1200L), "fresh completion accepted");
        check("fresh".equals(cache.get("404", 1L, 1201L, 30000L)), "fresh grant retained");
    }

    private static void ownerEpochIsBound() throws Exception {
        FileInfoGrantCache<String> cache = new FileInfoGrantCache<>();
        FileInfoGrantCache.Request<String> old = cache.acquire("505", 10L, 1000L, 30000L);
        FileInfoGrantCache.Request<String> fresh = cache.acquire("505", 11L, 1001L, 30000L);
        check(old.pending.await(0L, TimeUnit.MILLISECONDS), "epoch change releases old waiter");
        check(!cache.complete(old.pending, "old-session", 1100L), "old epoch completion rejected");
        check(cache.complete(fresh.pending, "new-session", 1200L), "new epoch completion accepted");
        check(cache.get("505", 10L, 1201L, 30000L) == null, "old epoch cannot read grant");
        FileInfoGrantCache.Request<String> lateOldCaller =
            cache.acquire("505", 10L, 1202L, 30000L);
        check(!lateOldCaller.shouldStart && lateOldCaller.pending == null,
            "old epoch cannot start over newer state");
        check("new-session".equals(cache.get("505", 11L, 1203L, 30000L)),
            "old epoch miss must not evict new epoch grant");
    }

    private static void ttlExpires() {
        FileInfoGrantCache<String> cache = new FileInfoGrantCache<>();
        FileInfoGrantCache.Request<String> request = cache.acquire("606", 2L, 1000L, 30000L);
        check(cache.complete(request.pending, "short-lived", 1000L), "grant stored");
        check("short-lived".equals(cache.get("606", 2L, 30999L, 30000L)), "grant valid before TTL");
        check(cache.get("606", 2L, 31000L, 30000L) == null, "grant expires at TTL");
    }

    private static void clearReleasesWaiters() throws Exception {
        FileInfoGrantCache<String> cache = new FileInfoGrantCache<>();
        FileInfoGrantCache.Request<String> request = cache.acquire("707", 3L, 1000L, 30000L);
        cache.clear();
        check(request.pending.await(0L, TimeUnit.MILLISECONDS), "clear releases pending waiter");
        check(cache.pending("707", 3L) == null, "clear removes pending entry");
        check(cache.grantCount() == 0 && cache.pendingCount() == 0, "clear empties cache");
    }

    private static void responseWaitObservesCompletedGrant() throws Exception {
        FileInfoGrantCache<String> cache = new FileInfoGrantCache<>();
        FileInfoGrantCache.Request<String> request =
            cache.acquire("808", 4L, 1000L, 30000L);
        AtomicBoolean accepted = new AtomicBoolean(false);
        Thread resolver = new Thread(() -> {
            try {
                Thread.sleep(25L);
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
                return;
            }
            accepted.set(cache.complete(request.pending, "response-grant", 1100L));
        });
        resolver.start();
        check(request.pending.await(1000L, TimeUnit.MILLISECONDS),
            "response wait is released by grant completion");
        resolver.join();
        check(accepted.get(), "response prefetch grant accepted");
        check("response-grant".equals(cache.get("808", 4L, 1200L, 30000L)),
            "response sees the completed exact-ID grant");
    }

    private static void check(boolean value, String message) {
        if (!value) throw new AssertionError(message);
    }
}
