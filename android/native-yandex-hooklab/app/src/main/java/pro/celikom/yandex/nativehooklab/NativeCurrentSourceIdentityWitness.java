package pro.celikom.yandex.nativehooklab;

import java.lang.ref.WeakReference;

/**
 * Bounded, read-only identity witness for exact #170gpr Lyzt.U/y -> Lal8.c
 * and Lyzt.M0. No metadata, IDs, URIs or audio are inspected.
 *
 * A synchronous call nesting is evidence ONLY for setter -> outer router.
 * It is NOT evidence of the router's inner replacement Wzi, selected
 * Lavn/Ledj child, active DataSource or actual playback. No Proxy is armed.
 */
public final class NativeCurrentSourceIdentityWitness {
    public static final class Scope {
        private final Scope parent;
        private final Object player;
        private final Object inputWzi;
        private final long generation;
        private boolean eligible;
        private int factoryCalls;
        private int exactArguments;
        private int producedSources;

        private Scope(Scope parent, Object player, Object inputWzi,
                long generation, boolean eligible) {
            this.parent=parent;
            this.player=player;
            this.inputWzi=inputWzi;
            this.generation=generation;
            this.eligible=eligible;
        }
    }

    private final ThreadLocal<Scope> active=new ThreadLocal<>();
    private WeakReference<Object> committedPlayer=new WeakReference<>(null);
    private WeakReference<Object> committedWzi=new WeakReference<>(null);
    // Exact Lyzt.Lfxc instance only. Identifies a queue-owner receiver,
    // NEVER proves which Track/queue element/MediaPeriod supplied audio.
    private WeakReference<Object> observedEngine=new WeakReference<>(null);
    private int queueCalls,queueSameEngine,queueOtherEngine,queueUnbound;
    private int factoryBuilderCalls,factoryBuilderNullArgs,
            factoryBuilderNullResults,factoryBuilderThrown;
    private long epoch;
    private long acceptedEpoch=-1;
    // Queue-owner comparison is never valid until the SAME player returns
    // the exact selected Wzi in M0 after a successful setter/router call.
    private long getterConfirmedEpoch=-1;
    private int starts,nested,unscopedFactory,routerCalls,routerIdentityMatches;
    private int setterReturned,setterThrown,uniqueRouterLinks,ambiguous;
    private int getterSameReference,getterDifferentReference,getterUnbound;

    /**
     * Call directly before ORIGINAL Lyzt.U/y proceed. Never block or mutate
     * the original. A new setter attempt revokes the previous witness, even
     * if it later throws; stale M0 observations cannot authenticate it.
     */
    public Scope begin(Object player,Object inputWzi) {
        Scope parent=active.get();
        synchronized(this) {
            epoch++;
            starts++;
            acceptedEpoch=-1;
            getterConfirmedEpoch=-1;
            committedPlayer=new WeakReference<>(null);
            committedWzi=new WeakReference<>(null);
            observedEngine=new WeakReference<>(null);
            if(parent!=null) {
                parent.eligible=false;
                nested++;
            }
            Scope current=new Scope(parent,player,inputWzi,epoch,
                    parent==null && player!=null && inputWzi!=null);
            active.set(current);
            return current;
        }
    }

    /**
     * Invoke AFTER unmodified Lal8.c returns normally. The factory argument
     * comparison is Java reference identity, NEVER equals().
     */
    public void routerReturned(Object inputWzi,Object source) {
        Scope current=active.get();
        synchronized(this) {
            routerCalls++;
            if(current==null) {
                unscopedFactory++;
                return;
            }
            current.factoryCalls++;
            if(inputWzi==current.inputWzi) {
                current.exactArguments++;
                routerIdentityMatches++;
            } else {
                current.eligible=false;
            }
            if(source!=null)current.producedSources++;
        }
    }

    /**
     * Call in finally on both success and thrown original setter. No
     * telemetry may turn a failed/ambiguous setter into a valid binding.
     */
    public void finish(Scope scope,boolean originalReturned) {
        if(scope==null)return;
        try {
            synchronized(this) {
                if(originalReturned)setterReturned++;
                else setterThrown++;
                if(active.get()!=scope) {
                    ambiguous++;
                    return;
                }
                if(originalReturned && scope.eligible
                        && scope.factoryCalls==1
                        && scope.exactArguments==1
                        && scope.producedSources==1
                        && scope.parent==null
                        && epoch==scope.generation) {
                    uniqueRouterLinks++;
                    acceptedEpoch=scope.generation;
                    committedPlayer=new WeakReference<>(scope.player);
                    committedWzi=new WeakReference<>(scope.inputWzi);
                } else ambiguous++;
            }
        } finally {
            if(active.get()==scope) {
                if(scope.parent==null)active.remove();
                else active.set(scope.parent);
            }
        }
    }

    /**
     * Observe the exact concrete engine field used by Lyzt.M0 from this
     * verified Lyzt instance. No queue metadata is read or retained.
     */
    public synchronized void engineObserved(Object player,Object engine) {
        if(player==null || engine==null || acceptedEpoch<0
                || getterConfirmedEpoch!=acceptedEpoch
                || committedPlayer.get()!=player) {
            observedEngine=new WeakReference<>(null);
            return;
        }
        observedEngine=new WeakReference<>(engine);
    }

    /** Compare Zaj.f first Lc0n argument by reference only, not track ID. */
    public synchronized void queueCallerObserved(Object engineArgument) {
        queueCalls++;
        Object engine=observedEngine.get();
        if(getterConfirmedEpoch!=acceptedEpoch || acceptedEpoch<0
                || engine==null || engineArgument==null)queueUnbound++;
        else if(engine==engineArgument)queueSameEngine++;
        else queueOtherEngine++;
    }

    /** Read-only Lal8.f(Class,Le48) result observation; no args/results changed. */
    public synchronized void factoryBuilderReturned(Object factory,Object provider) {
        factoryBuilderCalls++;
        if(factory==null)factoryBuilderNullArgs++;
        if(provider==null)factoryBuilderNullResults++;
    }

    public synchronized void factoryBuilderThrew() {
        factoryBuilderThrown++;
    }

    /** M0 returns Wzi after the original getter. Observation only. */
    public synchronized void currentItemReturned(Object player,Object item) {
        if(acceptedEpoch<0 || player==null || item==null
                || committedPlayer.get()!=player
                || committedWzi.get()==null) {
            getterUnbound++;
            getterConfirmedEpoch=-1;
            observedEngine=new WeakReference<>(null);
            return;
        }
        if(committedWzi.get()==item) {
            getterSameReference++;
            getterConfirmedEpoch=acceptedEpoch;
        } else {
            getterDifferentReference++;
            getterConfirmedEpoch=-1;
            observedEngine=new WeakReference<>(null);
        }
    }

    public synchronized Snapshot snapshot() {
        return new Snapshot(starts,nested,unscopedFactory,routerCalls,
                routerIdentityMatches,setterReturned,setterThrown,
                uniqueRouterLinks,ambiguous,getterSameReference,
                getterDifferentReference,getterUnbound,queueCalls,
                queueSameEngine,queueOtherEngine,queueUnbound,
                factoryBuilderCalls,factoryBuilderNullArgs,
                factoryBuilderNullResults,factoryBuilderThrown);
    }

    public static final class Snapshot {
        public final int starts,nested,unscopedFactory,routerCalls,
                routerIdentityMatches,setterReturned,setterThrown,
                uniqueRouterLinks,ambiguous,getterSameReference,
                getterDifferentReference,getterUnbound,
                queueCalls,queueSameEngine,queueOtherEngine,queueUnbound,
                factoryBuilderCalls,factoryBuilderNullArgs,
                factoryBuilderNullResults,factoryBuilderThrown;

        private Snapshot(int starts,int nested,int unscoped,int routers,
                int refs,int returned,int thrown,int unique,int ambiguous,
                int getterSame,int getterDifferent,int getterUnbound,
                int queueCalls,int queueSame,int queueOther,int queueUnbound,
                int factoryBuilderCalls,int factoryBuilderNullArgs,
                int factoryBuilderNullResults,int factoryBuilderThrown) {
            this.starts=starts;
            this.nested=nested;
            this.unscopedFactory=unscoped;
            this.routerCalls=routers;
            this.routerIdentityMatches=refs;
            this.setterReturned=returned;
            this.setterThrown=thrown;
            this.uniqueRouterLinks=unique;
            this.ambiguous=ambiguous;
            this.getterSameReference=getterSame;
            this.getterDifferentReference=getterDifferent;
            this.getterUnbound=getterUnbound;
            this.queueCalls=queueCalls;
            this.queueSameEngine=queueSame;
            this.queueOtherEngine=queueOther;
            this.queueUnbound=queueUnbound;
            this.factoryBuilderCalls=factoryBuilderCalls;
            this.factoryBuilderNullArgs=factoryBuilderNullArgs;
            this.factoryBuilderNullResults=factoryBuilderNullResults;
            this.factoryBuilderThrown=factoryBuilderThrown;
        }
    }
}
