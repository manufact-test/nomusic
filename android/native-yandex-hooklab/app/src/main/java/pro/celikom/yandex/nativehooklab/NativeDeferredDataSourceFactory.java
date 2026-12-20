package pro.celikom.yandex.nativehooklab;

import java.io.IOException;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

/**
 * An optional two-stage #170 source-first adapter, NOT installed in a hook.
 *
 * The original Factory may be constructed before the native current queue
 * and its signed local asset are fully verified. Selecting ORIGINAL at
 * Factory.a() therefore irrevocably misses an asset that becomes ready
 * BEFORE DataSource.open(). This wrapper defers the ONE choice until the
 * first actual open, then never reselects or mixes sources after that.
 *
 * The BindingResolver MUST itself be scoped to the exact original selection
 * and generation. A fresh unrelated queue's grant is never interchangeable.
 * A late grant after first open cannot upgrade the source mid-play.
 */
public final class NativeDeferredDataSourceFactory implements InvocationHandler {
    private final Class<?> sourceInterface;
    private final Object validatedInnerFactory;
    private final SourceAtFirstOpenSelector sourceAtFirstOpen;
    private final Method createSource, open, read, close, getUri, getHeaders, addListener;

    /** Scoped issuer-selected source choice, invoked exactly once with the
     * original DataSpec before the FIRST actual DataSource.open(). */
    public interface SourceAtFirstOpenSelector {
        Object select(Object exactOriginalDataSpec) throws Throwable;
    }

    private NativeDeferredDataSourceFactory(Class<?> sourceInterface,
            Object inner,SourceAtFirstOpenSelector sourceAtFirstOpen,
            Method createSource, Method open, Method read,
            Method close, Method getUri, Method getHeaders, Method addListener) {
        this.sourceInterface=sourceInterface;
        this.validatedInnerFactory=inner;
        this.sourceAtFirstOpen=sourceAtFirstOpen;
        this.createSource=createSource;
        this.open=open;
        this.read=read;
        this.close=close;
        this.getUri=getUri;
        this.getHeaders=getHeaders;
        this.addListener=addListener;
    }

    private static Method unique(Method[] methods,Predicate<Method> matches)
            throws IllegalArgumentException {
        Method found=null;
        for(Method m:methods) {
            if(!matches.test(m))continue;
            if(found!=null && !found.equals(m))
                throw new IllegalArgumentException("DEFERRED_SOURCE_METHOD_AMBIGUOUS");
            found=m;
        }
        if(found==null)
            throw new IllegalArgumentException("DEFERRED_SOURCE_METHOD_MISSING");
        found.setAccessible(true);
        return found;
    }

    public static Object createWithOriginalFallback(ClassLoader loader,
            Class<?> factoryInterface,Class<?> sourceInterface,
            Class<?> dataSpecClass,Object originalFactory,
            NativeProxyDataSourceFactory.BindingResolver exactSelectionResolver,
            NativeProxyDataSourceFactory.DataSpecRangeReader rangeReader,
            NativeProxyDataSourceFactory.UriFactory uriFactory,
            NativeProxyDataSourceFactory.TransferListenerBridge transferEvents) {
        // This validates the precise original Factory, DataSource, DataSpec,
        // headers and listener contracts without calling the original Factory.
        Object inner=NativeProxyDataSourceFactory.createWithOriginalFallback(
                loader,factoryInterface,sourceInterface,dataSpecClass,
                originalFactory,exactSelectionResolver,rangeReader,
                uriFactory,transferEvents);
        return createWithVerifiedSourceFactory(loader,factoryInterface,
                sourceInterface,dataSpecClass,inner);
    }

    /**
     * Staged class-backed issuer integration route. The authorized caller
     * supplies one exact verified source factory; it may return the publisher's
     * ORIGINAL DataSource or a genuine signed-ABI-compatible g73 subclass.
     * This adapter defers its FIRST and ONLY Factory.a() choice to open().
     *
     * Never install without original selected Factory/Track/Album/edition +
     * signed grant attestation, lawful native issuer host and decoder proof.
     * This method is not itself a license, hook or audio authorization.
     */
    public static Object createWithVerifiedSourceFactory(ClassLoader loader,
            Class<?> factoryInterface,Class<?> sourceInterface,
            Class<?> dataSpecClass,Object verifiedSourceFactory) {
        if(verifiedSourceFactory==null
                || factoryInterface==null
                || !factoryInterface.isInstance(verifiedSourceFactory))
            throw new IllegalArgumentException("DEFERRED_VERIFIED_FACTORY_REQUIRED");
        return createValidatedDeferredFactory(loader,factoryInterface,
                sourceInterface,dataSpecClass,verifiedSourceFactory,null);
    }

    /**
     * #195: only an original approved issuer host may provide this callback.
     * The choice is made at the exact FIRST open with the original DataSpec,
     * so URI-position-offset or range-incompatible local sources may select
     * the unmodified publisher DataSource INSTEAD of cutting the song.
     * No reselect or publisher/local mixing after this choice.
     */
    public static Object createWithVerifiedSourceSelector(ClassLoader loader,
            Class<?> factoryInterface,Class<?> sourceInterface,
            Class<?> dataSpecClass,SourceAtFirstOpenSelector originalScopedSelector) {
        if(originalScopedSelector==null)
            throw new IllegalArgumentException("DEFERRED_SOURCE_SELECTOR_REQUIRED");
        return createValidatedDeferredFactory(loader,factoryInterface,
                sourceInterface,dataSpecClass,null,originalScopedSelector);
    }

    private static Object createValidatedDeferredFactory(ClassLoader loader,
            Class<?> factoryInterface,Class<?> sourceInterface,
            Class<?> dataSpecClass,Object verifiedSourceFactory,
            SourceAtFirstOpenSelector selector) {
        if(loader==null || factoryInterface==null
                || !factoryInterface.isInterface()
                || sourceInterface==null || !sourceInterface.isInterface()
                || dataSpecClass==null
                || ((verifiedSourceFactory==null)==(selector==null)))
            throw new IllegalArgumentException("DEFERRED_EXACT_CHOICE_REQUIRED");
        Method make=unique(factoryInterface.getMethods(),m->
                m.getParameterCount()==0 && m.getReturnType()==sourceInterface);
        Method open=unique(sourceInterface.getMethods(),m->
                m.getParameterCount()==1 && m.getParameterTypes()[0]==dataSpecClass
                        && m.getReturnType()==long.class);
        Method read=unique(sourceInterface.getMethods(),m->{
            Class<?>[] p=m.getParameterTypes();
            return p.length==3 && p[0]==byte[].class && p[1]==int.class
                    && p[2]==int.class && m.getReturnType()==int.class;
        });
        Method close=unique(sourceInterface.getMethods(),m->
                m.getName().equals("close") && m.getParameterCount()==0
                        && m.getReturnType()==void.class);
        Method getUri=unique(sourceInterface.getMethods(),m->
                (m.getName().equals("getUri") || m.getName().equals("new"))
                        && m.getParameterCount()==0
                        && !m.getReturnType().isPrimitive()
                        && m.getReturnType()!=void.class);
        Method getHeaders=unique(sourceInterface.getMethods(),m->
                m.getParameterCount()==0
                        && Map.class.isAssignableFrom(m.getReturnType()));
        Method addListener=unique(sourceInterface.getMethods(),m->
                m.getParameterCount()==1
                        && m.getParameterTypes()[0].isInterface()
                        && m.getReturnType()==void.class);
        NativeDeferredDataSourceFactory h=new NativeDeferredDataSourceFactory(
                sourceInterface,verifiedSourceFactory,selector,
                make,open,read,close,getUri,
                getHeaders,addListener);
        return Proxy.newProxyInstance(loader,new Class<?>[]{factoryInterface},h);
    }

    private static Object call(Method method,Object receiver,Object[] args)
            throws Throwable {
        try {
            // The pinned #170 DataSource interface may be package-private.
            // A Method received by the outer Proxy is a NEW reflection
            // object, not the accessible cached contract Method.
            method.setAccessible(true);
            return method.invoke(receiver,args);
        } catch(InvocationTargetException error) {
            throw error.getCause();
        }
    }

    @Override public Object invoke(Object proxy,Method method,Object[] args)
            throws Throwable {
        if(method.getDeclaringClass()==Object.class) {
            switch(method.getName()) {
                case "toString":return "CELIKOM-DeferredFactory";
                case "hashCode":return System.identityHashCode(proxy);
                case "equals":return proxy==(args==null?null:args[0]);
                default:throw new UnsupportedOperationException();
            }
        }
        if(!method.equals(createSource))
            throw new UnsupportedOperationException("DEFERRED_FACTORY_METHOD");
        DeferredSource source=new DeferredSource();
        ClassLoader sourceLoader=sourceInterface.getClassLoader();
        if(sourceLoader==null)sourceLoader=proxy.getClass().getClassLoader();
        return Proxy.newProxyInstance(sourceLoader,
                new Class<?>[]{sourceInterface},source);
    }

    private final class DeferredSource implements InvocationHandler {
        private final List<Object> listeners=new ArrayList<>();
        private final List<Object> registered=new ArrayList<>();
        private final List<Object> registering=new ArrayList<>();
        private Object selected;
        private boolean sourceCreationAttempted;
        private boolean inOpen;
        private boolean openCancelled;
        private boolean cancelCloseDelivered;

        private boolean containsIdentity(List<Object> values,Object item) {
            for(Object value:values)if(value==item)return true;
            return false;
        }

        private void removeIdentity(List<Object> values,Object item) {
            for(int i=values.size()-1;i>=0;i--)
                if(values.get(i)==item) {values.remove(i);break;}
        }

        private void registerOnce(Object listener) throws Throwable {
            if(containsIdentity(registered,listener)
                    || containsIdentity(registering,listener))return;
            registering.add(listener);
            try {
                // Commit only after the actual selected source acknowledges
                // listener registration. A transient failure must be retryable
                // on the SAME pinned DataSource, not silently lose callbacks.
                call(addListener,selected,new Object[]{listener});
                registered.add(listener);
            } finally {
                removeIdentity(registering,listener);
            }
        }

        private void abortIfCancelled() throws Throwable {
            if(!openCancelled)return;
            // Pause/Stop may have closed this wrapper while the inner Factory
            // was still constructing the selected DataSource. Close the newly
            // returned object before its first open rather than resurrecting
            // a source that the owner already stopped.
            if(selected!=null && !cancelCloseDelivered) {
                cancelCloseDelivered=true;
                call(close,selected,null);
            }
            throw new IOException("DEFERRED_OPEN_CANCELLED_BY_CLOSE");
        }

        @Override public synchronized Object invoke(Object proxy,Method method,Object[] args)
                throws Throwable {
            if(method.getDeclaringClass()==Object.class) {
                switch(method.getName()) {
                    case "toString":return "CELIKOM-DeferredSource";
                    case "hashCode":return System.identityHashCode(proxy);
                    case "equals":return proxy==(args==null?null:args[0]);
                    default:throw new UnsupportedOperationException();
                }
            }
            if(method.equals(open)) {
                if(inOpen)throw new IOException("REENTRANT_SOURCE_OPEN");
                inOpen=true;
                openCancelled=false;
                cancelCloseDelivered=false;
                try {
                    if(selected==null) {
                        if(sourceCreationAttempted)
                            throw new IOException("SOURCE_CREATION_ALREADY_FAILED");
                        sourceCreationAttempted=true;
                        // The ONLY resolver invocation at this level happens
                        // at open, not when the Factory or DataSource was made.
                        Object chosen=sourceAtFirstOpen!=null
                                ?sourceAtFirstOpen.select(
                                    args!=null && args.length==1?args[0]:null)
                                :call(createSource,validatedInnerFactory,null);
                        if(chosen==null || !sourceInterface.isInstance(chosen))
                            throw new IOException("DEFERRED_DATASOURCE_TYPE_MISMATCH");
                        selected=chosen;
                    }
                    abortIfCancelled();
                    // Replay missing listeners on every open attempt, but
                    // never double-register ones the source accepted earlier.
                    // Retry neither Factory creation nor source selection.
                    for(Object listener:new ArrayList<>(listeners)) {
                        registerOnce(listener);
                        abortIfCancelled();
                    }
                    Object result;
                    try {
                        result=call(open,selected,args);
                    } finally {
                        // A publisher DataSource can synchronously close via
                        // owner callback and then reopen its own handle BEFORE
                        // returning from open(). Its earlier close was not
                        // sufficient. After any in-open cancellation, close
                        // once more at the outer completion boundary so no
                        // still-open native stream survives failed admission.
                        if(openCancelled && selected!=null) {
                            cancelCloseDelivered=true;
                            call(close,selected,null);
                        }
                    }
                    // The pinned DataSource may call owner callbacks during
                    // open. Never report success after a reentrant close.
                    abortIfCancelled();
                    return result;
                } finally {
                    inOpen=false;
                }
            }
            if(method.equals(addListener)) {
                Object l=args==null?null:args[0];
                if(l!=null) {
                    boolean exists=containsIdentity(listeners,l);
                    if(!exists)listeners.add(l);
                    try {
                        if(selected!=null)registerOnce(l);
                    } catch(Throwable failure) {
                        // Only newly-added post-selection listeners roll back.
                        // A pre-open listener remains pending for the next
                        // open, so a failed callback replay is recoverable.
                        if(!exists)removeIdentity(listeners,l);
                        throw failure;
                    }
                }
                return null;
            }
            if(method.equals(close)) {
                if(inOpen) {
                    openCancelled=true;
                    if(selected==null || cancelCloseDelivered)return null;
                    cancelCloseDelivered=true;
                }
                return selected==null?null:call(close,selected,args);
            }
            if(selected!=null)return call(method,selected,args);
            if(method.equals(getUri))return null;
            if(method.equals(getHeaders))return Collections.emptyMap();
            if(method.equals(read))throw new IOException("DEFERRED_DATASOURCE_NOT_OPEN");
            throw new UnsupportedOperationException("DEFERRED_DATASOURCE_METHOD");
        }
    }
}
