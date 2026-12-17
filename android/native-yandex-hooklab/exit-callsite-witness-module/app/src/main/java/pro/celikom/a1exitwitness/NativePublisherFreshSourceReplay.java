package pro.celikom.a1exitwitness;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * One narrowly captured issuer-owned source-selection call, not a second
 * player or an invented MediaSource factory. The original signed cA9 method
 * allocates a NEW LiLb and calls LA14.e(LSl6,J) once.
 *
 * Only the owner-dispatched, synchronous LA14.e invocation may have its
 * position replaced by the current publisher position. Ordinary Yandex
 * selection calls remain byte-for-byte unchanged.
 */
final class NativePublisherFreshSourceReplay {
    static final class Selection {
        final Method original;
        final Object[] arguments;
        Selection(Method original,Object[] arguments) {
            this.original=original;
            this.arguments=arguments.clone();
        }
        Object playerWrapper() {return arguments[1];}
        Object trackWrapper() {return arguments[2];}
        Object[] freshArguments() {return arguments.clone();}
        Object exactPublisherPlayer() {
            try {
                Class<?> wrapperType=original.getParameterTypes()[1];
                Method getter=wrapperType.getDeclaredMethod("v0");
                if(getter.getParameterCount()!=0
                        ||!getter.getReturnType().getName()
                            .equals("androidx.media3.exoplayer.ExoPlayer"))
                    return null;
                getter.setAccessible(true);
                return getter.invoke(playerWrapper());
            }catch(Throwable ignored){return null;}
        }
    }

    static final class Dispatch {
        final Selection selected;
        final long positionMs;
        final Object previousSource;
        final Object ownerAttemptToken;
        int adjustedCalls;
        boolean invalid;
        Object freshSource;
        Dispatch(Selection selected,long positionMs,Object previousSource,
                Object ownerAttemptToken) {
            this.selected=selected;
            this.positionMs=positionMs;
            this.previousSource=previousSource;
            this.ownerAttemptToken=ownerAttemptToken;
        }
    }

    // The last signed selection can belong to Yandex's NEXT/PREFETCH track,
    // not to the current SLOT_B. Retain a bounded set of candidate calls;
    // the caller MUST still prove exact current Source/Period/Player identity.
    private static final int RECENT_SELECTION_LIMIT=12;
    private volatile Selection latest;
    private final ArrayDeque<Selection> recentSelections=new ArrayDeque<>();
    private final ThreadLocal<Dispatch> currentDispatch=new ThreadLocal<>();

    static boolean signedSelectionShape(Method method,List<Object> args) {
        if(method==null||args==null||args.size()!=10
                ||!Modifier.isStatic(method.getModifiers())
                ||method.getReturnType()!=void.class
                ||!"cA9".equals(method.getDeclaringClass().getName())
                ||!"extends".equals(method.getName()))return false;
        Class<?>[] params=method.getParameterTypes();
        String[] classes={"cA9","A14","tCa","java.lang.Long",null,null,
            null,"n26","nk0","java.lang.String"};
        for(int i=0;i<params.length;i++) {
            if(i==4||i==5) {
                if(params[i]!=long.class||!(args.get(i) instanceof Long))
                    return false;
            } else if(i==6) {
                if(params[i]!=boolean.class||!(args.get(i) instanceof Boolean))
                    return false;
            } else if(!params[i].getName().equals(classes[i])
                    ||args.get(i)!=null&&!params[i].isInstance(args.get(i)))
                return false;
        }
        // Optional publisher policy/context parameters may legitimately be
        // null in the original call. Replay their ORIGINAL values unchanged.
        return args.get(0)!=null&&args.get(1)!=null&&args.get(2)!=null;
    }

    /** Called only after the real signed publisher selector returns normally. */
    synchronized void recordOriginalSelection(Method method,List<Object> args) {
        if(currentDispatch.get()!=null || !signedSelectionShape(method,args))
            return;
        Selection selection=new Selection(method,args.toArray(new Object[0]));
        recentSelections.addFirst(selection);
        while(recentSelections.size()>RECENT_SELECTION_LIMIT)
            recentSelections.removeLast();
        latest=selection;
    }

    Selection latest() {return latest;}

    synchronized List<Selection> candidatesNewestFirst() {
        if(recentSelections.isEmpty())
            return latest==null?Collections.emptyList():Collections.singletonList(latest);
        return new ArrayList<>(recentSelections);
    }

    /** Exact scope of one reflective replay. Never store a reusable Chain. */
    Dispatch enter(Selection selected,long positionMs,Object previousSource,
            Object ownerAttemptToken) {
        if(selected==null||(selected!=latest&&!recentSelections.contains(selected))
                ||currentDispatch.get()!=null
                ||previousSource==null||ownerAttemptToken==null
                ||positionMs<0L||positionMs>86400000L)
            return null;
        Dispatch dispatch=new Dispatch(
            selected,positionMs,previousSource,ownerAttemptToken);
        currentDispatch.set(dispatch);
        return dispatch;
    }

    Dispatch currentOnCallingThread() {return currentDispatch.get();}

    boolean shouldAdjust(Dispatch dispatch,Object playerWrapper,Object freshSource) {
        if(dispatch==null||dispatch!=currentDispatch.get()
                ||dispatch.invalid||dispatch.adjustedCalls!=0
                ||playerWrapper!=dispatch.selected.playerWrapper()
                ||freshSource==null||freshSource==dispatch.previousSource) {
            if(dispatch!=null)dispatch.invalid=true;
            return false;
        }
        dispatch.adjustedCalls++;
        dispatch.freshSource=freshSource;
        return true;
    }

    void leave(Dispatch dispatch) {
        if(currentDispatch.get()==dispatch)currentDispatch.remove();
    }

    boolean dispatchedExactlyOnce(Dispatch dispatch) {
        return dispatch!=null&&!dispatch.invalid&&dispatch.adjustedCalls==1
            &&dispatch.freshSource!=null
            &&dispatch.freshSource!=dispatch.previousSource;
    }
}
