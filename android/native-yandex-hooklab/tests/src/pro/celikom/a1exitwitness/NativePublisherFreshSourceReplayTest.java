package pro.celikom.a1exitwitness;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicReference;

/** Executable no-Android owner-source replay ownership and race tests. */
public final class NativePublisherFreshSourceReplayTest {
    private static void check(boolean condition,String message) {
        if(!condition)throw new AssertionError(message);
    }

    private static NativePublisherFreshSourceReplay.Selection selection(
            Object player,Object track) throws Exception {
        Method method=Math.class.getDeclaredMethod("abs",int.class);
        Object[] args={new Object(),player,track,null,0L,0L,false,null,null,null};
        return new NativePublisherFreshSourceReplay.Selection(method,args);
    }

    private static void install(NativePublisherFreshSourceReplay replay,
            NativePublisherFreshSourceReplay.Selection value) throws Exception {
        Field field=NativePublisherFreshSourceReplay.class.getDeclaredField("latest");
        field.setAccessible(true);
        field.set(replay,value);
    }

    private static void normalFreshThenRevoke() throws Exception {
        NativePublisherFreshSourceReplay replay=new NativePublisherFreshSourceReplay();
        Object player=new Object(),old=new Object(),fresh=new Object(),token=new Object();
        NativePublisherFreshSourceReplay.Selection selected=selection(player,new Object());
        install(replay,selected);
        NativePublisherFreshSourceReplay.Dispatch call=replay.enter(
            selected,53241L,old,token);
        check(call!=null,"owner click must arm");
        check(call.positionMs==53241L,"fresh source starts at exact publisher position");
        check(call.ownerAttemptToken==token,"track/control owner identity");
        check(!replay.dispatchedExactlyOnce(call),"request alone is not audio");
        check(replay.shouldAdjust(call,player,fresh),"exact new source must pass once");
        check(!replay.shouldAdjust(call,player,new Object()),
            "second setter cannot be allowed");
        check(!replay.dispatchedExactlyOnce(call),"duplicate setter poisons attempt");
        replay.leave(call);
        check(replay.currentOnCallingThread()==null,"thread-local must be cleared");
    }

    private static void negativeIdentityAndPosition() throws Exception {
        NativePublisherFreshSourceReplay replay=new NativePublisherFreshSourceReplay();
        Object player=new Object(),old=new Object(),token=new Object();
        NativePublisherFreshSourceReplay.Selection selected=selection(player,new Object());
        install(replay,selected);
        check(replay.enter(selected,-1,old,token)==null,"no negative seek");
        check(replay.enter(selected,86400001,old,token)==null,"no unreasonable seek");
        check(replay.enter(selected,2000,null,token)==null,"old source required");
        check(replay.enter(selected,2000,old,null)==null,"owner token required");
        NativePublisherFreshSourceReplay.Dispatch call=replay.enter(
            selected,2000,old,token);
        check(!replay.shouldAdjust(call,new Object(),new Object()),
            "different player must fail");
        check(!replay.dispatchedExactlyOnce(call),
            "different player must poison attempt");
        replay.leave(call);
        NativePublisherFreshSourceReplay.Dispatch same=replay.enter(
            selected,2000,old,token);
        check(!replay.shouldAdjust(same,player,old),
            "reused Source cannot count as new Source");
        replay.leave(same);
    }

    private static void replacementAndThreadFencing() throws Exception {
        NativePublisherFreshSourceReplay replay=new NativePublisherFreshSourceReplay();
        Object player=new Object(),old=new Object(),token=new Object();
        NativePublisherFreshSourceReplay.Selection selected=selection(player,new Object());
        Object[] values=selected.freshArguments();
        values[1]=new Object();
        check(selected.playerWrapper()==player,"argument snapshot must be immutable");
        install(replay,selected);
        NativePublisherFreshSourceReplay.Dispatch call=replay.enter(
            selected,12000,old,token);
        check(call!=null,"initial arm");
        check(replay.enter(selected,12000,old,token)==null,
            "nested replay forbidden");
        CountDownLatch threadDone=new CountDownLatch(1);
        AtomicReference<Throwable> fail=new AtomicReference<>();
        Thread thread=new Thread(()->{
            try {
                check(replay.currentOnCallingThread()==null,
                    "other audio thread must not inherit owner replay");
                check(!replay.shouldAdjust(call,player,new Object()),
                    "other audio thread cannot apply owner source change");
            }catch(Throwable problem){fail.set(problem);}
            finally{threadDone.countDown();}
        });
        thread.start();threadDone.await();
        check(fail.get()==null,"thread confinement failure: "+fail.get());
        replay.leave(call);
        NativePublisherFreshSourceReplay.Selection next=selection(player,new Object());
        install(replay,next);
        check(replay.enter(selected,12000,old,token)==null,
            "old TrackWrapper/selection cannot be replayed after Next");
        NativePublisherFreshSourceReplay.Dispatch newCall=replay.enter(
            next,12001,old,token);
        check(replay.shouldAdjust(newCall,player,new Object()),
            "current owner fresh selection");
        check(replay.dispatchedExactlyOnce(newCall),
            "exactly one verified fresh setter should be accepted");
        replay.leave(newCall);
    }

    private static void prefetchSnapshotDoesNotDisplacePlayingSelection()
            throws Exception {
        NativePublisherFreshSourceReplay replay=new NativePublisherFreshSourceReplay();
        Object player=new Object(),old=new Object(),token=new Object();
        NativePublisherFreshSourceReplay.Selection playing=selection(player,new Object());
        NativePublisherFreshSourceReplay.Selection prefetched=selection(player,new Object());
        install(replay,prefetched);
        Field f=NativePublisherFreshSourceReplay.class.getDeclaredField("recentSelections");
        f.setAccessible(true);
        @SuppressWarnings("unchecked")
        java.util.ArrayDeque<NativePublisherFreshSourceReplay.Selection> candidates=
            (java.util.ArrayDeque<NativePublisherFreshSourceReplay.Selection>)f.get(replay);
        candidates.addFirst(prefetched);
        candidates.addLast(playing);
        check(replay.candidatesNewestFirst().size()==2,"must retain selected and prefetch");
        check(replay.candidatesNewestFirst().get(1)==playing,
            "current signed selection must survive subsequent prefetch");
        NativePublisherFreshSourceReplay.Dispatch call=
            replay.enter(playing,19000L,old,token);
        check(call!=null,"exact currently selected (not latest) may dispatch");
        check(replay.shouldAdjust(call,player,new Object()),"new Source may dispatch");
        check(replay.dispatchedExactlyOnce(call),"one new Source");
        replay.leave(call);
        candidates.removeLast();
        check(replay.enter(playing,19000L,old,token)==null,
            "evicted source snapshot cannot re-enter");
    }

    public static void main(String[] args) throws Exception {
        prefetchSnapshotDoesNotDisplacePlayingSelection();
        normalFreshThenRevoke();
        negativeIdentityAndPosition();
        replacementAndThreadFencing();
        System.out.println("A1_408_FRESH_SOURCE_REPLAY_JVM_PASS");
    }
}
