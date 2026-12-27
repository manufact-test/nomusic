package pro.celikom.a1exitwitness;

import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Bounded wait for an already-existing exact ID-B proof to become available.
 * This class only retries the supplied proof resolver; it never derives an ID.
 */
final class NativeIdBSubmissionWait {
    static final long DEFAULT_TIMEOUT_MS=45_000L;
    static final long DEFAULT_RETRY_INTERVAL_MS=250L;

    interface Scheduler { boolean postDelayed(Runnable task,long delayMs); }
    interface Clock { long now(); }
    interface Resolver { boolean isCurrent(); String currentId(); }
    interface Reply { void done(String id,String reason); }

    private NativeIdBSubmissionWait() {}

    static void start(Scheduler scheduler,Clock clock,Resolver resolver,Reply reply) {
        start(scheduler,clock,resolver,DEFAULT_TIMEOUT_MS,DEFAULT_RETRY_INTERVAL_MS,reply);
    }

    static void start(Scheduler scheduler,Clock clock,Resolver resolver,
            long timeoutMs,long retryIntervalMs,Reply reply) {
        if(scheduler==null||clock==null||resolver==null||reply==null
                ||timeoutMs<=0L||retryIntervalMs<=0L)
            throw new IllegalArgumentException("invalid ID-B submission wait");
        new Attempt(scheduler,clock,resolver,reply,clock.now(),
            timeoutMs,retryIntervalMs).schedule(0L);
    }

    private static final class Attempt implements Runnable {
        private final Scheduler scheduler;
        private final Clock clock;
        private final Resolver resolver;
        private final Reply reply;
        private final long startedAtMs;
        private final long timeoutMs;
        private final long retryIntervalMs;
        private final AtomicBoolean completed=new AtomicBoolean();

        Attempt(Scheduler scheduler,Clock clock,Resolver resolver,Reply reply,
                long startedAtMs,long timeoutMs,long retryIntervalMs) {
            this.scheduler=scheduler;this.clock=clock;this.resolver=resolver;
            this.reply=reply;this.startedAtMs=startedAtMs;
            this.timeoutMs=timeoutMs;this.retryIntervalMs=retryIntervalMs;
        }

        void schedule(long delayMs) {
            if(completed.get())return;
            boolean queued;
            try {queued=scheduler.postDelayed(this,Math.max(0L,delayMs));}
            catch(RuntimeException unavailable) {queued=false;}
            if(!queued)finish(null,"QUEUE_UNAVAILABLE");
        }

        @Override public void run() {
            if(completed.get())return;
            long now;
            try {
                now=clock.now();
                if(!resolver.isCurrent()) {
                    finish(null,"STALE_IDENTITY");return;
                }
                String id=resolver.currentId();
                if(id!=null&&!id.isEmpty()) {
                    if(!isExactPublicId(id)) {
                        finish(null,"INVALID_IDB");return;
                    }
                    if(!resolver.isCurrent()) {
                        finish(null,"STALE_IDENTITY");return;
                    }
                    finish(id,"EXACT_IDB_READY");return;
                }
            } catch(RuntimeException unavailable) {
                finish(null,"IDENTITY_CHECK_FAILED");return;
            }
            long elapsed=Math.max(0L,now-startedAtMs);
            if(elapsed>=timeoutMs) {
                finish(null,"PROOF_TIMEOUT");return;
            }
            schedule(Math.min(retryIntervalMs,timeoutMs-elapsed));
        }

        private void finish(String id,String reason) {
            if(completed.compareAndSet(false,true))reply.done(id,reason);
        }
    }

    private static boolean isExactPublicId(String value) {
        return value!=null&&value.matches("[1-9][0-9]{0,23}");
    }
}
