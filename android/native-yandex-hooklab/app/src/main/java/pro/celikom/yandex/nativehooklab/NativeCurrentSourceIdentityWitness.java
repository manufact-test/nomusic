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
        // Exact #170 Lfxc field read before original setter invocation.
        // Must remain the same after setter returns; no late engine rebinding.
        private final Object setterEngine;
        private final long generation;
        private boolean eligible;
        private int factoryCalls;
        private int exactArguments;
        private int producedSources;
        // Only transient strong references within the ORIGINAL setter frame.
        // Reconstruction must be Wzi.a()->same Ezi.a()->Wzi within Lal8.c.
        // The composite Gdj.e() must then return this exact resulting Wzi.
        private boolean routerActive,routerCompleted,normalizationBad;
        private Object builder,rebuilt,expectedWzi,composite,expectedNzi,
                providerChild;
        private int providerChildReads;
        private int builderCalls,rebuildCalls,sourceItemMatches,nziComparisons;
        private boolean nziEqual;

        private Scope(Scope parent, Object player, Object inputWzi,
                Object setterEngine,long generation, boolean eligible) {
            this.parent=parent;
            this.player=player;
            this.inputWzi=inputWzi;
            this.setterEngine=setterEngine;
            this.generation=generation;
            this.eligible=eligible;
        }
    }

    private final ThreadLocal<Scope> active=new ThreadLocal<>();
    private WeakReference<Object> committedPlayer=new WeakReference<>(null);
    private WeakReference<Object> committedWzi=new WeakReference<>(null);
    private WeakReference<Object> committedExpectedWzi=new WeakReference<>(null);
    private WeakReference<Object> committedComposite=new WeakReference<>(null);
    private WeakReference<Object> committedProviderChild=new WeakReference<>(null);
    private int providerChildBound,providerChildMissing,providerChildAmbiguous;
    private WeakReference<Object> lastGetterItem=new WeakReference<>(null);
    // Previous returned M0 result, including one that was NOT admitted.
    // Switching the returned reference invalidates a prior queue callback.
    private WeakReference<Object> lastObservedGetterItem=new WeakReference<>(null);
    private WeakReference<Object> lastGetterPlayer=new WeakReference<>(null);
    private long sourceWziConfirmedEpoch=-1,sourceWziPoisonedEpoch=-1;
    private int directRouterWzi,rebuiltRouterWzi,ambiguousRouterWzi;
    private int compositeWziMatched,compositeWziRejected;
    private int getterNormalizedReference;
    // Exact Lyzt.Lfxc instance only. Identifies a queue-owner receiver,
    // NEVER proves which Track/queue element/MediaPeriod supplied audio.
    private WeakReference<Object> observedEngine=new WeakReference<>(null);
    // M0 may run before original Gdj.e; keep this original-engine ref
    // pending, not authorized, until the same source confirms its Wzi.
    private WeakReference<Object> pendingGetterEngine=new WeakReference<>(null);
    private WeakReference<Object> committedEngine=new WeakReference<>(null);
    private int queueCalls,queueSameEngine,queueOtherEngine,queueUnbound;
    private int setterEngineMatched,setterEngineMissing,setterEngineChanged;
    // Weak, exact reference observations only; never source authorization.
    private WeakReference<Object> queueCallbackEngine=new WeakReference<>(null);
    private final java.util.ArrayList<WeakReference<Object>> queueItems=
            new java.util.ArrayList<>();
    private WeakReference<Object> confirmedItem=new WeakReference<>(null);
    private long queueCallbackEpoch=-1,queueSequence,matchedQueueSequence=-1;
    private int queuePayloadSeen,queuePayloadRejected,queueSelectedExact;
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
    /** Unarmed probe compatibility path; without exact engine, queue gate denies. */
    public Scope begin(Object player,Object inputWzi) {
        return begin(player,inputWzi,null);
    }

    /** Caller passes only the exact pinned Lfxc field, never an inferred owner. */
    public Scope begin(Object player,Object inputWzi,Object exactEngine) {
        Scope parent=active.get();
        synchronized(this) {
            epoch++;
            starts++;
            acceptedEpoch=-1;
            getterConfirmedEpoch=-1;
            sourceWziConfirmedEpoch=-1;
            sourceWziPoisonedEpoch=-1;
            lastGetterPlayer=new WeakReference<>(null);
            lastGetterItem=new WeakReference<>(null);
            lastObservedGetterItem=new WeakReference<>(null);
            confirmedItem=new WeakReference<>(null);
            queueCallbackEngine=new WeakReference<>(null);
            queueItems.clear();
            queueCallbackEpoch=-1;
            matchedQueueSequence=-1;
            committedPlayer=new WeakReference<>(null);
            committedWzi=new WeakReference<>(null);
            committedExpectedWzi=new WeakReference<>(null);
            committedComposite=new WeakReference<>(null);
            committedProviderChild=new WeakReference<>(null);
            observedEngine=new WeakReference<>(null);
            pendingGetterEngine=new WeakReference<>(null);
            committedEngine=new WeakReference<>(null);
            if(parent!=null) {
                parent.eligible=false;
                nested++;
            }
            Scope current=new Scope(parent,player,inputWzi,exactEngine,epoch,
                    parent==null && player!=null && inputWzi!=null);
            active.set(current);
            return current;
        }
    }

    /**
     * Bracket exactly one original Lal8.c invocation under Lyzt.U/y.
     * This is a passive same-thread call frame, never a Proxy admission.
     */
    /** Unarmed historic probe: no Nzi branch => no accepted source. */
    public void routerStarted(Object inputWzi) {
        routerStarted(inputWzi,null);
    }

    /** Expect only original selected Wzi's typed Nzi field (object reference). */
    public void routerStarted(Object inputWzi,Object selectedNzi) {
        Scope scope=active.get();
        synchronized(this) {
            if(scope==null || !scope.eligible)return;
            if(scope.routerActive || scope.routerCompleted
                    || scope.inputWzi!=inputWzi) {
                scope.normalizationBad=true;
                return;
            }
            scope.routerActive=true;
            scope.expectedNzi=selectedNzi;
        }
    }

    /** Exact Lal8 Nzi.equals(configuredNzi, inputWzi.Nzi) outcome. */
    public void nziCompared(Object configured,Object inputNzi,boolean equal) {
        Scope scope=active.get();
        synchronized(this) {
            if(scope==null || !scope.routerActive
                    || scope.expectedNzi==null
                    || inputNzi!=scope.expectedNzi
                    || configured==null)return;
            scope.nziComparisons++;
            if(scope.nziComparisons!=1) {
                scope.normalizationBad=true;
                return;
            }
            scope.nziEqual=equal;
        }
    }

    /** Observe Wzi.a() on the *exact* original setter Wzi. */
    public void builderReturned(Object wzi,Object builder) {
        Scope scope=active.get();
        synchronized(this) {
            if(scope==null || !scope.routerActive
                    || scope.inputWzi!=wzi)return;
            scope.builderCalls++;
            if(scope.builderCalls!=1 || builder==null) {
                scope.normalizationBad=true;
                return;
            }
            scope.builder=builder;
        }
    }

    /** Observe Ezi.a() only on the exact Ezi from original Wzi.a(). */
    public void rebuiltWziReturned(Object builder,Object rebuilt) {
        Scope scope=active.get();
        synchronized(this) {
            if(scope==null || !scope.routerActive
                    || scope.builder==null || scope.builder!=builder)return;
            scope.rebuildCalls++;
            if(scope.rebuildCalls!=1 || rebuilt==null
                    || rebuilt==scope.inputWzi) {
                scope.normalizationBad=true;
                return;
            }
            scope.rebuilt=rebuilt;
        }
    }

    /**
     * One unmodified Lal8.c return. Original Wzi is retained on equal
     * Nzi; rebuilt Wzi only if the exact Wzi.a/Ezi.a nesting occurred.
     * A partial or repeated builder cannot ever become source identity.
     */
    public void routerReturned(Object inputWzi,Object source) {
        Scope scope=active.get();
        synchronized(this) {
            routerCalls++;
            if(scope==null) {
                unscopedFactory++;
                return;
            }
            scope.factoryCalls++;
            if(inputWzi==scope.inputWzi) {
                scope.exactArguments++;
                routerIdentityMatches++;
            } else scope.eligible=false;
            if(source!=null)scope.producedSources++;
            if(!scope.routerActive || scope.routerCompleted
                    || inputWzi!=scope.inputWzi || source==null
                    || scope.nziComparisons!=1) {
                scope.normalizationBad=true;
            } else if(scope.nziEqual
                    && scope.builderCalls==0 && scope.rebuildCalls==0) {
                scope.expectedWzi=scope.inputWzi;
                directRouterWzi++;
            } else if(!scope.nziEqual
                    && scope.builderCalls==1 && scope.rebuildCalls==1
                    && scope.builder!=null && scope.rebuilt!=null) {
                scope.expectedWzi=scope.rebuilt;
                rebuiltRouterWzi++;
            } else {
                scope.normalizationBad=true;
            }
            scope.composite=source;
            scope.routerActive=false;
            scope.routerCompleted=true;
            if(scope.normalizationBad)ambiguousRouterWzi++;
        }
    }

    /**
     * Original Gdj's typed child[0] provider source from the exact
     * Lal8.c returned composite. This is a builder lineage witness,
     * NOT a claim that renderer/MediaPeriod later selected child 0.
     */
    public void compositeChildObserved(Object composite,Object childZero) {
        Scope scope=active.get();
        synchronized(this) {
            if(scope==null || !scope.routerCompleted
                    || scope.composite!=composite)return;
            scope.providerChildReads++;
            if(scope.providerChildReads!=1 || childZero==null) {
                providerChildAmbiguous++;
                scope.providerChild=null;
                return;
            }
            scope.providerChild=childZero;
        }
    }

    /** Original Lal8.c failed; no successor may inherit its local builder. */
    public void routerThrew() {
        Scope scope=active.get();
        synchronized(this) {
            if(scope==null)return;
            scope.routerActive=false;
            scope.normalizationBad=true;
            ambiguousRouterWzi++;
        }
    }

    /**
     * Observe the exact original Gdj.e() return (child-0 Wzi) without
     * invoking the getter ourselves. The same Lal8 composite reference
     * must have produced the Wzi; no URI, title or equals() comparison.
     */
    public void compositeItemReturned(Object composite,Object item) {
        Scope activeScope=active.get();
        synchronized(this) {
            if(activeScope!=null && activeScope.routerCompleted
                    && activeScope.composite==composite) {
                if(!activeScope.normalizationBad && item!=null
                        && item==activeScope.expectedWzi) {
                    activeScope.sourceItemMatches++;
                } else {
                    activeScope.normalizationBad=true;
                    compositeWziRejected++;
                }
            }
            if(acceptedEpoch<0 || committedComposite.get()!=composite
                    || committedExpectedWzi.get()==null
                    || sourceWziPoisonedEpoch==acceptedEpoch)return;
            if(item==committedExpectedWzi.get()) {
                compositeWziMatched++;
                sourceWziConfirmedEpoch=acceptedEpoch;
                confirmGetterForCurrentSource();
            } else {
                compositeWziRejected++;
                sourceWziPoisonedEpoch=acceptedEpoch;
                sourceWziConfirmedEpoch=-1;
                getterConfirmedEpoch=-1;
                confirmedItem=new WeakReference<>(null);
                observedEngine=new WeakReference<>(null);
                pendingGetterEngine=new WeakReference<>(null);
            }
        }
    }

    private void confirmGetterForCurrentSource() {
        Object expected=committedExpectedWzi.get();
        if(acceptedEpoch<0 || sourceWziConfirmedEpoch!=acceptedEpoch
                || sourceWziPoisonedEpoch==acceptedEpoch || expected==null || lastGetterItem.get()!=expected
                || lastGetterPlayer.get()!=committedPlayer.get())return;
        getterConfirmedEpoch=acceptedEpoch;
        confirmedItem=new WeakReference<>(expected);
        // pendingGetterEngine was sampled from the pinned Lyzt.Lfxc
        // inside the original M0 callback, not inferred from queue metadata.
        if(pendingGetterEngine.get()!=null
                && pendingGetterEngine.get()==committedEngine.get())
            observedEngine=new WeakReference<>(committedEngine.get());
        tryConfirmSelectedQueue();
    }

    /**
     * Call in finally on both success and thrown original setter. No
     * telemetry may turn a failed/ambiguous setter into a valid binding.
     */
    /** Unarmed probe compatibility; cannot certify any queue engine. */
    public void finish(Scope scope,boolean originalReturned) {
        finish(scope,originalReturned,null);
    }

    /** exactEngineAfter comes from the same Lyzt engine Field after proceed(). */
    public void finish(Scope scope,boolean originalReturned,Object exactEngineAfter) {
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
                        && !scope.normalizationBad && scope.routerCompleted
                        && !scope.routerActive && scope.expectedWzi!=null
                        && scope.composite!=null && scope.factoryCalls==1
                        && scope.exactArguments==1
                        && scope.producedSources==1
                        && scope.parent==null
                        && epoch==scope.generation) {
                    uniqueRouterLinks++;
                    // Setter-router nesting alone is never a valid
                    // player-type/source credential. Do not mark an accepted
                    // current-source epoch without a stable original Exo
                    // engine across the unmodified setter invocation.
                    if(scope.setterEngine!=null
                            && scope.setterEngine==exactEngineAfter) {
                        acceptedEpoch=scope.generation;
                        committedPlayer=new WeakReference<>(scope.player);
                        committedWzi=new WeakReference<>(scope.inputWzi);
                        committedExpectedWzi=new WeakReference<>(scope.expectedWzi);
                        committedComposite=new WeakReference<>(scope.composite);
                        if(scope.providerChildReads==1
                                && scope.providerChild!=null) {
                            committedProviderChild=new WeakReference<>(
                                    scope.providerChild);
                            providerChildBound++;
                        } else providerChildMissing++;
                        committedEngine=new WeakReference<>(exactEngineAfter);
                        setterEngineMatched++;
                        if(scope.sourceItemMatches==1) {
                            sourceWziConfirmedEpoch=acceptedEpoch;
                            compositeWziMatched++;
                        }
                    } else if(scope.setterEngine==null
                            || exactEngineAfter==null) {
                        setterEngineMissing++;
                    } else {
                        setterEngineChanged++;
                    }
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
        pendingGetterEngine=new WeakReference<>(null);
        if(player==null || engine==null || acceptedEpoch<0
                || committedPlayer.get()!=player
                || committedEngine.get()!=engine
                || lastGetterPlayer.get()!=player
                || lastGetterItem.get()!=committedExpectedWzi.get()) {
            observedEngine=new WeakReference<>(null);
            return;
        }
        pendingGetterEngine=new WeakReference<>(engine);
        // The real M0 callback can precede the original Gdj.e() callback.
        // Do not admit a queue identity before that exact source.e proof.
        if(getterConfirmedEpoch!=acceptedEpoch) {
            observedEngine=new WeakReference<>(null);
            return;
        }
        observedEngine=new WeakReference<>(engine);
        tryConfirmSelectedQueue();
    }

    /**
     * Only after the original Zaj.f returns normally: observe its typed
     * Wzi list by reference. Never infer a track ID or an Album from this.
     */
    public synchronized void queuePayloadObserved(
            Object engineArgument,java.util.List<?> items) {
        queueSequence++;
        queueItems.clear();
        queueCallbackEngine=new WeakReference<>(null);
        queueCallbackEpoch=-1;
        if(engineArgument==null || items==null
                || items.isEmpty() || items.size()>256) {
            queuePayloadRejected++;
            return;
        }
        java.util.IdentityHashMap<Object,Boolean> seen=
                new java.util.IdentityHashMap<>();
        for(Object item:items) {
            if(item==null || seen.put(item,Boolean.TRUE)!=null) {
                queueItems.clear();
                queuePayloadRejected++;
                return;
            }
            queueItems.add(new WeakReference<>(item));
        }
        queueCallbackEngine=new WeakReference<>(engineArgument);
        queueCallbackEpoch=epoch;
        queuePayloadSeen++;
        tryConfirmSelectedQueue();
    }

    private void tryConfirmSelectedQueue() {
        if(acceptedEpoch<0 || acceptedEpoch!=getterConfirmedEpoch
                || queueCallbackEpoch!=acceptedEpoch
                || matchedQueueSequence==queueSequence
                || observedEngine.get()==null
                || observedEngine.get()!=queueCallbackEngine.get()
                || confirmedItem.get()==null
                || committedExpectedWzi.get()!=confirmedItem.get()
                || committedWzi.get()==null)return;
        int matches=0;
        for(WeakReference<Object> ref:queueItems) {
            Object value=ref.get();
            if(value==null)return; // incomplete collection fails closed
            // The original Zaj.f queue contains the setter's Wzi. Lal8
            // may construct a distinct Wzi for the source timeline, which
            // M0 then returns. The exact builder->source.e->M0 chain is
            // required before this legitimate original queue item matches.
            if(value==committedWzi.get())matches++;
        }
        if(matches==1) {
            queueSelectedExact++;
            matchedQueueSequence=queueSequence;
        }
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

    /**
     * Original M0 may return the original setter Wzi OR the new Lal8
     * normalized Wzi; comparison of Java refs alone would reject the
     * latter. Never infer identity from equality or the Wzi's String field.
     * Successful source.e observation is mandatory before queue admission.
     */
    public synchronized void currentItemReturned(Object player,Object item) {
        Object prior=lastObservedGetterItem.get();
        if(prior!=null && prior!=item) {
            queueItems.clear();
            queueCallbackEngine=new WeakReference<>(null);
            queueCallbackEpoch=-1;
            matchedQueueSequence=-1;
        }
        lastObservedGetterItem=new WeakReference<>(item);
        getterConfirmedEpoch=-1;
        confirmedItem=new WeakReference<>(null);
        observedEngine=new WeakReference<>(null);
        pendingGetterEngine=new WeakReference<>(null);
        lastGetterItem=new WeakReference<>(null);
        lastGetterPlayer=new WeakReference<>(null);
        if(acceptedEpoch<0 || player==null || item==null
                || committedPlayer.get()!=player
                || committedWzi.get()==null
                || committedExpectedWzi.get()==null) {
            getterUnbound++;
            return;
        }
        Object selectedSourceItem=committedExpectedWzi.get();
        if(item==committedWzi.get()) {
            getterSameReference++;
        } else if(item==selectedSourceItem) {
            getterNormalizedReference++;
        } else {
            getterDifferentReference++;
            return;
        }
        if(item!=selectedSourceItem)return; // direct input while normalized
        lastGetterItem=new WeakReference<>(item);
        lastGetterPlayer=new WeakReference<>(player);
        confirmGetterForCurrentSource();
    }

    /**
     * Read-only exact original source/queue selection certificate.
     * NO TrackId, AlbumId, edition, grant, file, active sample stream,
     * or audio authorization is stored or inferred here.
     *
     * A caller may use this narrow ticket only as one prerequisite for
     * independent, genuine publisher Track+Album+edition attestation. It
     * is invalidated on any new original setter or changed queue snapshot.
     */
    public static final class SelectedSourceProof {
        public final long generation;
        private final long queueSequence;
        private final WeakReference<Object> player,engine,queueItem,timelineItem,
                composite;
        private SelectedSourceProof(long generation,long queueSequence,
                Object player,Object engine,Object queueItem,Object timelineItem,
                Object composite) {
            this.generation=generation;
            this.queueSequence=queueSequence;
            this.player=new WeakReference<>(player);
            this.engine=new WeakReference<>(engine);
            this.queueItem=new WeakReference<>(queueItem);
            this.timelineItem=new WeakReference<>(timelineItem);
            this.composite=new WeakReference<>(composite);
        }

        /**
         * Exact selected publisher identity, including the SAME committed
         * setter epoch and queue revision. A fresh proof object from a
         * repeated getter is not a new song/period. Weak references must
         * all still be alive; this does not independently grant audio rights.
         */
        public boolean sameOriginalSelection(SelectedSourceProof other) {
            if(other==null || generation!=other.generation
                    || queueSequence!=other.queueSequence)return false;
            Object p=player.get(),e=engine.get(),q=queueItem.get();
            Object t=timelineItem.get(),c=composite.get();
            return p!=null && e!=null && q!=null && t!=null && c!=null
                    && p==other.player.get() && e==other.engine.get()
                    && q==other.queueItem.get() && t==other.timelineItem.get()
                    && c==other.composite.get();
        }

        /** Identity only; validity still requires witness.stillVerified(this). */
        public boolean sameOriginalTimelineItem(Object item) {
            return item!=null && timelineItem.get()==item;
        }

        /** Identity only; validity still requires witness.stillVerified(this). */
        public boolean sameOriginalQueueAndSource(Object queue,Object source) {
            return queue!=null && source!=null
                    && queueItem.get()==queue && composite.get()==source;
        }
    }

    /**
     * Same references are mandatory. In particular, when Lal8 normalized
     * Wzi, original queueItem != timelineItem is expected. Both are pinned
     * to one original Lal8 builder and Gdj.e, not equated by String/equals().
     */
    public synchronized SelectedSourceProof verifiedSelectedSource(
            Object player,Object engine,Object originalQueueItem,
            Object timelineItem,Object composite) {
        if(player==null || engine==null || originalQueueItem==null
                || timelineItem==null || composite==null
                || acceptedEpoch<0 || getterConfirmedEpoch!=acceptedEpoch
                || sourceWziConfirmedEpoch!=acceptedEpoch
                || sourceWziPoisonedEpoch==acceptedEpoch
                || matchedQueueSequence!=queueSequence
                || queueCallbackEpoch!=acceptedEpoch
                || committedPlayer.get()!=player
                || committedEngine.get()!=engine
                || observedEngine.get()!=engine
                || queueCallbackEngine.get()!=engine
                || committedWzi.get()!=originalQueueItem
                || confirmedItem.get()!=timelineItem
                || committedExpectedWzi.get()!=timelineItem
                || committedComposite.get()!=composite)return null;
        int matches=0;
        for(WeakReference<Object> weak:queueItems) {
            Object value=weak.get();
            if(value==null)return null;
            if(value==originalQueueItem)matches++;
        }
        if(matches!=1)return null;
        return new SelectedSourceProof(acceptedEpoch,queueSequence,
                player,engine,originalQueueItem,timelineItem,composite);
    }

    /**
     * Strictly ONE original queue/current-source lineage only. This gate
     * is intentionally not an Album/edition/selected SampleStream witness.
     */
    /**
     * Original source-setter epoch, *without* claiming current decoder or
     * media item. Gdj.o may create its period before later M0/queue proof.
     */
    public synchronized long originalEpochForComposite(Object source) {
        if(source==null)return -1;
        if(acceptedEpoch>=0 && committedComposite.get()==source
                && committedPlayer.get()!=null
                && committedEngine.get()!=null)
            return acceptedEpoch;
        // The original Gdj period may be created synchronously inside
        // Lyzt.U/y BEFORE that same original setter returns. This is a
        // provisional period BIRTH only, NOT permission for audio or selected
        // child status. If the setter fails, its epoch cannot be revalidated.
        Scope frame=active.get();
        return frame!=null && frame.parent==null
                && frame.eligible && !frame.normalizationBad
                && frame.routerCompleted && !frame.routerActive
                && frame.composite==source
                && frame.expectedWzi!=null
                && frame.setterEngine!=null
                && frame.generation==epoch ?frame.generation:-1;
    }

    /**
     * A provider's original Q9j.c(Wzi) argument is the exact normalized
     * Wzi of the live Gdj, never a title/URI or neighboring queue item.
     * This is only object identity evidence, NOT semantic Track/Album proof.
     */
    public synchronized boolean isVerifiedTimelineItem(Object source,Object item) {
        return item!=null && committedExpectedWzi.get()==item
                && isVerifiedComposite(source);
    }

    public synchronized boolean isVerifiedComposite(Object source) {
        Object p=committedPlayer.get(),e=committedEngine.get();
        Object q=committedWzi.get(),t=committedExpectedWzi.get();
        return source!=null
                && verifiedSelectedSource(p,e,q,t,source)!=null;
    }

    public synchronized boolean stillVerified(SelectedSourceProof proof) {
        if(proof==null || proof.generation!=acceptedEpoch
                || proof.queueSequence!=queueSequence)return false;
        Object p=proof.player.get(),e=proof.engine.get(),q=proof.queueItem.get();
        Object t=proof.timelineItem.get(),c=proof.composite.get();
        return p!=null && e!=null && q!=null && t!=null && c!=null
                && verifiedSelectedSource(p,e,q,t,c)!=null;
    }

    public synchronized Snapshot snapshot() {
        return new Snapshot(starts,nested,unscopedFactory,routerCalls,
                routerIdentityMatches,setterReturned,setterThrown,
                uniqueRouterLinks,ambiguous,getterSameReference,
                getterDifferentReference,getterUnbound,queueCalls,
                queueSameEngine,queueOtherEngine,queueUnbound,
                factoryBuilderCalls,factoryBuilderNullArgs,
                factoryBuilderNullResults,factoryBuilderThrown,
                queuePayloadSeen,queuePayloadRejected,queueSelectedExact,
                setterEngineMatched,setterEngineMissing,setterEngineChanged,
                directRouterWzi,rebuiltRouterWzi,ambiguousRouterWzi,
                compositeWziMatched,compositeWziRejected,getterNormalizedReference,
                providerChildBound,providerChildMissing,providerChildAmbiguous);
    }

    public static final class Snapshot {
        public final int starts,nested,unscopedFactory,routerCalls,
                routerIdentityMatches,setterReturned,setterThrown,
                uniqueRouterLinks,ambiguous,getterSameReference,
                getterDifferentReference,getterUnbound,
                queueCalls,queueSameEngine,queueOtherEngine,queueUnbound,
                factoryBuilderCalls,factoryBuilderNullArgs,
                factoryBuilderNullResults,factoryBuilderThrown;
        public final int queuePayloadSeen,queuePayloadRejected,queueSelectedExact;
        public final int setterEngineMatched,setterEngineMissing,setterEngineChanged;
        public final int directRouterWzi,rebuiltRouterWzi,ambiguousRouterWzi,
                compositeWziMatched,compositeWziRejected,getterNormalizedReference;
        public final int providerChildBound,providerChildMissing,
                providerChildAmbiguous;

        private Snapshot(int starts,int nested,int unscoped,int routers,
                int refs,int returned,int thrown,int unique,int ambiguous,
                int getterSame,int getterDifferent,int getterUnbound,
                int queueCalls,int queueSame,int queueOther,int queueUnbound,
                int factoryBuilderCalls,int factoryBuilderNullArgs,
                int factoryBuilderNullResults,int factoryBuilderThrown,
                int queuePayloadSeen,int queuePayloadRejected,int queueSelectedExact,
                int setterEngineMatched,int setterEngineMissing,int setterEngineChanged,
                int directRouterWzi,int rebuiltRouterWzi,int ambiguousRouterWzi,
                int compositeWziMatched,int compositeWziRejected,
                int getterNormalizedReference,
                int providerChildBound,int providerChildMissing,
                int providerChildAmbiguous) {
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
            this.queuePayloadSeen=queuePayloadSeen;
            this.queuePayloadRejected=queuePayloadRejected;
            this.queueSelectedExact=queueSelectedExact;
            this.setterEngineMatched=setterEngineMatched;
            this.setterEngineMissing=setterEngineMissing;
            this.setterEngineChanged=setterEngineChanged;
            this.directRouterWzi=directRouterWzi;
            this.rebuiltRouterWzi=rebuiltRouterWzi;
            this.ambiguousRouterWzi=ambiguousRouterWzi;
            this.compositeWziMatched=compositeWziMatched;
            this.compositeWziRejected=compositeWziRejected;
            this.getterNormalizedReference=getterNormalizedReference;
            this.providerChildBound=providerChildBound;
            this.providerChildMissing=providerChildMissing;
            this.providerChildAmbiguous=providerChildAmbiguous;
        }
    }
}
