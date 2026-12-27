package pro.celikom.a1exitwitness;

import java.util.PriorityQueue;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

public final class NativeIdBSubmissionWaitTest {
    private static final class Scheduled implements Comparable<Scheduled> {
        final long at,sequence;
        final Runnable task;
        Scheduled(long at,long sequence,Runnable task) {
            this.at=at;this.sequence=sequence;this.task=task;
        }
        @Override public int compareTo(Scheduled other) {
            int time=Long.compare(at,other.at);
            return time!=0?time:Long.compare(sequence,other.sequence);
        }
    }

    private static final class FakeScheduler
            implements NativeIdBSubmissionWait.Scheduler,NativeIdBSubmissionWait.Clock {
        final PriorityQueue<Scheduled> tasks=new PriorityQueue<>();
        long now,sequence;
        boolean rejectNext;
        @Override public boolean postDelayed(Runnable task,long delayMs) {
            if(rejectNext){rejectNext=false;return false;}
            tasks.add(new Scheduled(now+delayMs,++sequence,task));
            return true;
        }
        @Override public long now(){return now;}
        void runCurrent(){advanceBy(0L);}
        void advanceBy(long deltaMs) {
            long target=now+deltaMs;
            while(!tasks.isEmpty()&&tasks.peek().at<=target) {
                Scheduled next=tasks.remove();
                now=next.at;
                next.task.run();
            }
            now=target;
        }
    }

    public static void main(String[] args) {
        lateA1562ProofIsWaitedFor();
        missingProofTimesOutWithoutFallback();
        staleSongCancelsWait();
        malformedIdIsRejected();
        unavailableQueueFailsClosed();
        completedAttemptRepliesOnlyOnce();
    }

    private static void lateA1562ProofIsWaitedFor() {
        FakeScheduler scheduler=new FakeScheduler();
        AtomicReference<String> proof=new AtomicReference<>();
        AtomicReference<String> result=new AtomicReference<>();
        AtomicReference<String> reason=new AtomicReference<>();
        AtomicInteger attempts=new AtomicInteger();
        NativeIdBSubmissionWait.start(scheduler,scheduler,new NativeIdBSubmissionWait.Resolver() {
            @Override public boolean isCurrent(){return true;}
            @Override public String currentId(){attempts.incrementAndGet();return proof.get();}
        },(id,outcome)->{result.set(id);reason.set(outcome);});
        scheduler.runCurrent();
        scheduler.advanceBy(32_000L);
        proof.set("17198338");
        scheduler.advanceBy(NativeIdBSubmissionWait.DEFAULT_RETRY_INTERVAL_MS);
        equal("17198338",result.get(),"late exact ID-B must be returned");
        equal("EXACT_IDB_READY",reason.get(),"late proof result");
        if(attempts.get()<2)throw new AssertionError("resolver was not retried");
    }

    private static void missingProofTimesOutWithoutFallback() {
        FakeScheduler scheduler=new FakeScheduler();
        AtomicReference<String> result=new AtomicReference<>("unexpected");
        AtomicReference<String> reason=new AtomicReference<>();
        NativeIdBSubmissionWait.start(scheduler,scheduler,new NativeIdBSubmissionWait.Resolver() {
            @Override public boolean isCurrent(){return true;}
            @Override public String currentId(){return null;}
        },(id,outcome)->{result.set(id);reason.set(outcome);});
        scheduler.advanceBy(NativeIdBSubmissionWait.DEFAULT_TIMEOUT_MS);
        equal(null,result.get(),"missing ID-B must not fall back to another ID");
        equal("PROOF_TIMEOUT",reason.get(),"bounded timeout");
    }

    private static void staleSongCancelsWait() {
        FakeScheduler scheduler=new FakeScheduler();
        AtomicBoolean current=new AtomicBoolean(true);
        AtomicReference<String> result=new AtomicReference<>("unexpected");
        AtomicReference<String> reason=new AtomicReference<>();
        NativeIdBSubmissionWait.start(scheduler,scheduler,new NativeIdBSubmissionWait.Resolver() {
            @Override public boolean isCurrent(){return current.get();}
            @Override public String currentId(){return null;}
        },(id,outcome)->{result.set(id);reason.set(outcome);});
        scheduler.runCurrent();
        current.set(false);
        scheduler.advanceBy(NativeIdBSubmissionWait.DEFAULT_RETRY_INTERVAL_MS);
        equal(null,result.get(),"stale song must not be submitted");
        equal("STALE_IDENTITY",reason.get(),"stale song outcome");
    }

    private static void malformedIdIsRejected() {
        FakeScheduler scheduler=new FakeScheduler();
        AtomicReference<String> result=new AtomicReference<>("unexpected");
        AtomicReference<String> reason=new AtomicReference<>();
        NativeIdBSubmissionWait.start(scheduler,scheduler,new NativeIdBSubmissionWait.Resolver() {
            @Override public boolean isCurrent(){return true;}
            @Override public String currentId(){return "00123";}
        },(id,outcome)->{result.set(id);reason.set(outcome);});
        scheduler.runCurrent();
        equal(null,result.get(),"malformed ID must not be submitted");
        equal("INVALID_IDB",reason.get(),"malformed ID outcome");
    }

    private static void unavailableQueueFailsClosed() {
        FakeScheduler scheduler=new FakeScheduler();
        scheduler.rejectNext=true;
        AtomicReference<String> result=new AtomicReference<>("unexpected");
        AtomicReference<String> reason=new AtomicReference<>();
        NativeIdBSubmissionWait.start(scheduler,scheduler,new NativeIdBSubmissionWait.Resolver() {
            @Override public boolean isCurrent(){return true;}
            @Override public String currentId(){return "17198338";}
        },(id,outcome)->{result.set(id);reason.set(outcome);});
        equal(null,result.get(),"queue failure must not submit");
        equal("QUEUE_UNAVAILABLE",reason.get(),"queue failure outcome");
    }

    private static void completedAttemptRepliesOnlyOnce() {
        FakeScheduler scheduler=new FakeScheduler();
        AtomicInteger replies=new AtomicInteger();
        AtomicReference<String> result=new AtomicReference<>();
        NativeIdBSubmissionWait.start(scheduler,scheduler,new NativeIdBSubmissionWait.Resolver() {
            @Override public boolean isCurrent(){return true;}
            @Override public String currentId(){return "17198338";}
        },(id,outcome)->{
            replies.incrementAndGet();
            result.set(id);
        });
        scheduler.runCurrent();
        scheduler.advanceBy(10_000L);
        equal("17198338",result.get(),"successful wait result");
        equal(1,replies.get(),"one bounded attempt must complete only once");
    }

    private static void equal(Object expected,Object actual,String message) {
        if(expected==null?actual!=null:!expected.equals(actual))
            throw new AssertionError(message+": expected="+expected+" actual="+actual);
    }
}
