package pro.celikom.yandex.nativehooklab;

/**
 * Future production Factory argument, prepared only for an exact, currently
 * selected ORIGINAL publisher source with an approved local CELIKOM asset.
 *
 * This method DOES NOT install a hook or mutate Lal8.f. Its result cannot be
 * inserted into playback until the missing selected DataSource -> SampleStream
 * -> decoder relation and a permitted native host are independently proven.
 */
public final class NativeProductionFactoryProxyGate {
    private NativeProductionFactoryProxyGate() {}

    public static Object prepare(
            ClassLoader originalLoader,HookSpec.SourceFactoryContract contract,
            NativeFactorySourceLineageWitness lineage,
            NativeCurrentSourceIdentityWitness original,
            NativeCurrentSourceIdentityWitness.SelectedSourceProof proof,
            NativeAuthorizedLocalAssetStore store,
            NativeAuthorizedLocalAssetStore.Selection selection,
            Object originalFactory,Object queueItem,Object timelineItem,
            Object composite,Object childZero,Object session,
            Object trackRef,Object albumRef,
            NativeProxyDataSourceFactory.UriFactory uriFactory,
            NativeProxyDataSourceFactory.TransferListenerBridge transferEvents) {
        if(originalFactory==null)return null;
        // Failure is transparent: return the very same original DataSource
        // Factory object. Do not construct another publisher Factory here.
        try {
            if(originalLoader==null || contract==null || lineage==null
                    || original==null || proof==null || store==null
                    || selection==null || uriFactory==null
                    || transferEvents==null
                    || !(transferEvents instanceof NativeExactTransferListenerBridge)
                    || !((NativeExactTransferListenerBridge)transferEvents)
                        .matchesOriginal(
                            contract.addTransferListener.getParameterTypes()[0],
                            contract.dataSourceInterface,contract.dataSpecClass)
                    || !contract.dataSourceFactoryInterface.isInstance(originalFactory)
                    || !contract.createMediaSource.getParameterTypes()[0]
                        .isInstance(timelineItem)
                    || !contract.createMediaSource.getReturnType()
                        .isInstance(childZero)
                    || contract.dataSourceFactoryInterface.getClassLoader()!=originalLoader
                    || contract.mediaSourceFactoryBuilder.getDeclaringClass()
                        .getClassLoader()!=originalLoader
                    || !selection.currentSelectedSource())
                return originalFactory;
            if(lineage.originalFactoryForSelected(original,proof,queueItem,
                    timelineItem,composite,childZero)!=originalFactory)
                return originalFactory;
            NativeProxyDataSourceFactory.Binding admitted=store.binding(
                    selection,session,queueItem,trackRef,albumRef,composite);
            if(admitted==null || !admitted.isCurrent())return originalFactory;
            return NativeProxyDataSourceFactory.createWithOriginalFallback(
                    originalLoader,contract.dataSourceFactoryInterface,
                    contract.dataSourceInterface,contract.dataSpecClass,
                    originalFactory,() -> {
                        if(lineage.originalFactoryForSelected(original,proof,
                                queueItem,timelineItem,composite,childZero)
                                !=originalFactory)return null;
                        return store.binding(selection,session,queueItem,
                                trackRef,albumRef,composite);
                    },contract.dataSpecRangeReader,uriFactory,transferEvents);
        } catch(RuntimeException denied) {
            return originalFactory;
        }
    }

    /**
     * Source-first timing variant for an already proved ORIGINAL selected
     * factory. The signed asset need NOT have completed downloading when
     * Factory.a() runs: the precise original/current/authorized binding is
     * rechecked at the FIRST DataSource.open(). No live hook is enabled here.
     *
     * Once opened, the DataSource permanently selects either whole publisher
     * or whole local bytes. A late server grant never flips an existing
     * source after playback has started.
     */
    public static Object prepareDeferred(
            ClassLoader originalLoader,HookSpec.SourceFactoryContract contract,
            NativeFactorySourceLineageWitness lineage,
            NativeCurrentSourceIdentityWitness original,
            NativeCurrentSourceIdentityWitness.SelectedSourceProof proof,
            NativeAuthorizedLocalAssetStore store,
            NativeAuthorizedLocalAssetStore.Selection selection,
            Object originalFactory,Object queueItem,Object timelineItem,
            Object composite,Object childZero,Object session,
            Object trackRef,Object albumRef,
            NativeProxyDataSourceFactory.UriFactory uriFactory,
            NativeProxyDataSourceFactory.TransferListenerBridge transferEvents) {
        if(originalFactory==null)return null;
        try {
            if(originalLoader==null || contract==null || lineage==null
                    || original==null || proof==null || store==null
                    || selection==null || uriFactory==null
                    || transferEvents==null
                    || !(transferEvents instanceof NativeExactTransferListenerBridge)
                    || !((NativeExactTransferListenerBridge)transferEvents)
                        .matchesOriginal(
                            contract.addTransferListener.getParameterTypes()[0],
                            contract.dataSourceInterface,contract.dataSpecClass)
                    || !contract.dataSourceFactoryInterface.isInstance(originalFactory)
                    || !contract.createMediaSource.getParameterTypes()[0]
                        .isInstance(timelineItem)
                    || !contract.createMediaSource.getReturnType()
                        .isInstance(childZero)
                    || contract.dataSourceFactoryInterface.getClassLoader()!=originalLoader
                    || contract.mediaSourceFactoryBuilder.getDeclaringClass()
                        .getClassLoader()!=originalLoader
                    || !selection.currentSelectedSource()
                    || lineage.originalFactoryForSelected(original,proof,
                            queueItem,timelineItem,composite,childZero)
                       !=originalFactory)
                return originalFactory;
            return NativeDeferredDataSourceFactory.createWithOriginalFallback(
                    originalLoader,contract.dataSourceFactoryInterface,
                    contract.dataSourceInterface,contract.dataSpecClass,
                    originalFactory,() -> {
                        if(!selection.currentSelectedSource()
                                || lineage.originalFactoryForSelected(original,
                                        proof,queueItem,timelineItem,composite,
                                        childZero)!=originalFactory)return null;
                        return store.binding(selection,session,queueItem,
                                trackRef,albumRef,composite);
                    },contract.dataSpecRangeReader,uriFactory,transferEvents);
        } catch(RuntimeException denied) {
            return originalFactory;
        }
    }
}
