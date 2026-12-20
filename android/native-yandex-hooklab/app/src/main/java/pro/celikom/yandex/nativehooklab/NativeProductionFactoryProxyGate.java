package pro.celikom.yandex.nativehooklab;

/*
 * A1-333 RETIREMENT CANDIDATE: intentionally excluded from the MAINLINE-1
 * owner APK. Source and isolated JVM tests remain in the repository so the
 * next cleanup pass can review/delete them with provenance. Do not re-enable
 * by widening the Gradle include filters.
 */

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


    /**
     * #194 issuer-authorized bridge for the ORIGINAL public abstract g73.
     *
     * The signed #170 Lcuv.a(Lg73;,La58;,Z,I) callback cannot be satisfied
     * by a Proxy implementing only Lm48. An authorized host can embed the
     * separately staged CelikomLocalG73DataSource170 (real subclass) and
     * CelikomOriginalG73Factory170 (same e48 contract) into the ORIGINAL
     * app ClassLoader. This gate still verifies original selected lineage,
     * requires the exact signed ABI, and defers the first product choice to
     * DataSource.open(). It never installs a hook or mutates a Factory itself.
     *
     * The staged classes are NOT packaged in our current observer module,
     * so unapproved/unavailable hosts get back the exact original Factory.
     * Do not enable until publisher host access is permitted and the
     * selected SampleStream -> renderer/decoder/PCM relation is proven.
     */
    public static Object prepareOriginalG73Deferred(
            ClassLoader originalLoader,HookSpec.SourceFactoryContract contract,
            NativeFactorySourceLineageWitness lineage,
            NativeCurrentSourceIdentityWitness original,
            NativeCurrentSourceIdentityWitness.SelectedSourceProof proof,
            NativeAuthorizedLocalAssetStore store,
            NativeAuthorizedLocalAssetStore.Selection selection,
            Object originalFactory,Object queueItem,Object timelineItem,
            Object composite,Object childZero,Object session,
            Object trackRef,Object albumRef,
            NativeProxyDataSourceFactory.UriFactory uriFactory) {
        if(originalFactory==null)return null;
        try {
            if(originalLoader==null || contract==null || lineage==null
                    || original==null || proof==null || store==null
                    || selection==null || uriFactory==null
                    || !contract.dataSourceFactoryInterface.isInstance(originalFactory)
                    || contract.dataSourceFactoryInterface.getClassLoader()!=originalLoader
                    || contract.dataSourceInterface.getClassLoader()!=originalLoader
                    || contract.dataSpecClass.getClassLoader()!=originalLoader
                    || contract.mediaSourceFactoryBuilder.getDeclaringClass()
                        .getClassLoader()!=originalLoader
                    || !contract.createMediaSource.getParameterTypes()[0]
                        .isInstance(timelineItem)
                    || !contract.createMediaSource.getReturnType()
                        .isInstance(childZero)
                    || !selection.currentSelectedSource()
                    || lineage.originalFactoryForSelected(
                            original,proof,queueItem,timelineItem,composite,childZero)
                       !=originalFactory)
                return originalFactory;

            Class<?> sourceBase=Class.forName("g73",false,originalLoader);
            Class<?> local=Class.forName(
                    "CelikomLocalG73DataSource170",false,originalLoader);
            Class<?> selectedFactory=Class.forName(
                    "CelikomOriginalG73Factory170",false,originalLoader);
            Class<?> sourceType=contract.dataSourceInterface;
            Class<?> specType=contract.dataSpecClass;
            Class<?> listener=contract.addTransferListener.getParameterTypes()[0];
            if(sourceBase.getClassLoader()!=originalLoader
                    || local.getClassLoader()!=originalLoader
                    || selectedFactory.getClassLoader()!=originalLoader
                    || !java.lang.reflect.Modifier.isPublic(sourceBase.getModifiers())
                    || !java.lang.reflect.Modifier.isAbstract(sourceBase.getModifiers())
                    || !sourceType.isAssignableFrom(sourceBase)
                    || !sourceBase.isAssignableFrom(local)
                    || !sourceType.isAssignableFrom(local)
                    || !contract.dataSourceFactoryInterface
                        .isAssignableFrom(selectedFactory))
                return originalFactory;

            // Signed original 2026.10.3 g73 public final base helper ABI:
            // g(a58) initializing; h(a58) started; d(int) byte transfer;
            // f() ended; p(cuv) listener registration. The code calls the
            // original helpers, not guessed c/i/y callback implementations.
            for(java.lang.reflect.Method method:new java.lang.reflect.Method[]{
                    sourceBase.getMethod("g",specType),
                    sourceBase.getMethod("h",specType),
                    sourceBase.getMethod("d",int.class),
                    sourceBase.getMethod("f"),
                    sourceBase.getMethod("p",listener)}) {
                int flags=method.getModifiers();
                if(method.getReturnType()!=void.class
                        || !java.lang.reflect.Modifier.isPublic(flags)
                        || !java.lang.reflect.Modifier.isFinal(flags)
                        || method.getDeclaringClass()!=sourceBase)
                    return originalFactory;
            }
            sourceBase.getConstructor(boolean.class);
            // Real cuv.a bytes callback declares concrete g73, whereas the
            // three non-byte callbacks use m48. Never substitute interface.
            listener.getMethod("a",sourceBase,specType,boolean.class,int.class);
            for(String name:new String[]{"c","i","y"})
                listener.getMethod(name,sourceType,specType,boolean.class);

            java.lang.reflect.Constructor<?> ctor=selectedFactory.getConstructor(
                    contract.dataSourceFactoryInterface,
                    NativeProxyDataSourceFactory.BindingResolver.class,
                    NativeProxyDataSourceFactory.DataSpecRangeReader.class,
                    NativeProxyDataSourceFactory.UriFactory.class);
            NativeProxyDataSourceFactory.BindingResolver approved=()->{
                if(!selection.currentSelectedSource()
                        || !original.stillVerified(proof)
                        || lineage.originalFactoryForSelected(
                                original,proof,queueItem,timelineItem,
                                composite,childZero)!=originalFactory)return null;
                return store.binding(selection,session,queueItem,
                        trackRef,albumRef,composite);
            };
            Object exactFactory=ctor.newInstance(
                    originalFactory,approved,contract.dataSpecRangeReader,uriFactory);
            java.lang.reflect.Method select=selectedFactory.getMethod(
                    "selectForOriginalDataSpec",specType);
            return NativeDeferredDataSourceFactory.createWithVerifiedSourceSelector(
                    originalLoader,contract.dataSourceFactoryInterface,
                    sourceType,specType,originalDataSpec->{
                        try {return select.invoke(exactFactory,originalDataSpec);}
                        catch(java.lang.reflect.InvocationTargetException denied) {
                            throw denied.getCause();
                        }
                    });
        } catch(ReflectiveOperationException | RuntimeException denied) {
            // No class injection, no guessed ABI, no altered native source.
            return originalFactory;
        }
    }
}
