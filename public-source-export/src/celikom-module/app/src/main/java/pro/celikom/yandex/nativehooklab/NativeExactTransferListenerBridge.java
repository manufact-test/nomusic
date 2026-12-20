package pro.celikom.yandex.nativehooklab;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.HashSet;
import java.util.Set;

/**
 * Explicit publisher TransferListener ABI adapter for an authorized host.
 *
 * The #170 cuv listener type has three same-shaped three-argument callbacks,
 * which CANNOT be assigned to init/start/end by reflection signature alone.
 * The authorized, version-pinned caller must supply their independently
 * verified ORIGINAL method names. Never guess or sort obfuscated methods.
 *
 * This is a dormant, exact-contract helper, not a hook or evidence of
 * selected Yandex audio/decoder/PCM. Local files are not network transfers.
 */
public final class NativeExactTransferListenerBridge
        implements NativeProxyDataSourceFactory.TransferListenerBridge {
    private final Class<?> listenerType,sourceType,dataSpecType;
    private final Method initializing,start,bytes,end;

    private NativeExactTransferListenerBridge(
            Class<?> listenerType,Class<?> sourceType,Class<?> dataSpecType,
            Method initializing,Method start,Method bytes,Method end) {
        this.listenerType=listenerType;
        this.sourceType=sourceType;
        this.dataSpecType=dataSpecType;
        this.initializing=initializing;
        this.start=start;
        this.bytes=bytes;
        this.end=end;
    }

    private static Method exact(Class<?> type,String name,Class<?>... params) {
        try {
            Method method=type.getMethod(name,params);
            if(method.getReturnType()!=void.class
                    || Modifier.isStatic(method.getModifiers()))
                throw new IllegalArgumentException("TRANSFER_LISTENER_METHOD_SHAPE");
            method.setAccessible(true);
            return method;
        } catch(NoSuchMethodException | SecurityException absent) {
            throw new IllegalArgumentException(
                    "TRANSFER_LISTENER_EXACT_DESCRIPTOR_MISSING",absent);
        }
    }

    public static NativeExactTransferListenerBridge resolve(
            Class<?> originalListenerInterface,Class<?> originalSourceInterface,
            Class<?> originalDataSpecClass,String initializeName,
            String startName,String bytesName,String endName) {
        return resolve(originalListenerInterface,originalSourceInterface,
                originalDataSpecClass,originalSourceInterface,
                initializeName,startName,bytesName,endName);
    }

    /**
     * Signed #170 cuv bytes callback takes a *different source ancestor*
     * from the three other callbacks: (Lg73;,La58;,Z,I). Never replace it
     * with Lm48 just because the local DataSource implements Lm48.
     * The exact bytes parameter must be an assignable supertype of the
     * original DataSource interface, verified by the classloader.
     */
    public static NativeExactTransferListenerBridge resolve(
            Class<?> originalListenerInterface,Class<?> originalSourceInterface,
            Class<?> originalDataSpecClass,Class<?> originalBytesSourceType,
            String initializeName,String startName,String bytesName,String endName) {
        if(originalListenerInterface==null
                || !originalListenerInterface.isInterface()
                || originalSourceInterface==null
                || !originalSourceInterface.isInterface()
                || originalDataSpecClass==null
                || originalBytesSourceType==null
                || !originalBytesSourceType.isAssignableFrom(originalSourceInterface)
                || initializeName==null || startName==null
                || bytesName==null || endName==null)
            throw new IllegalArgumentException("TRANSFER_LISTENER_ABI_REQUIRED");
        Set<String> names=new HashSet<>();
        for(String name:new String[]{initializeName,startName,bytesName,endName}) {
            if(name.isEmpty() || !names.add(name))
                throw new IllegalArgumentException("TRANSFER_LISTENER_NAMES_AMBIGUOUS");
        }
        // Do not infer semantically distinct init/start/end from the three
        // callbacks sharing (DataSource,DataSpec,boolean)->void.
        Class<?>[] first={
                originalSourceInterface,originalDataSpecClass,boolean.class};
        Method init=exact(originalListenerInterface,initializeName,first);
        Method started=exact(originalListenerInterface,startName,first);
        Method ended=exact(originalListenerInterface,endName,first);
        Method transferred=exact(originalListenerInterface,bytesName,
                originalBytesSourceType,originalDataSpecClass,
                boolean.class,int.class);
        return new NativeExactTransferListenerBridge(
                originalListenerInterface,originalSourceInterface,
                originalDataSpecClass,init,started,transferred,ended);
    }

    /**
     * Production admission must use the SAME signed original listener,
     * DataSource and DataSpec classes, not an arbitrary no-op callback
     * passed in place of publisher transfer events.
     */
    public boolean matchesOriginal(
            Class<?> exactListener,Class<?> exactSource,Class<?> exactDataSpec) {
        return listenerType==exactListener && sourceType==exactSource
                && dataSpecType==exactDataSpec;
    }

    private void invoke(Method method,Object listener,Object source,Object spec,
            int count) {
        if(!listenerType.isInstance(listener) || !sourceType.isInstance(source)
                || !dataSpecType.isInstance(spec))
            throw new IllegalArgumentException("TRANSFER_LISTENER_INSTANCE_MISMATCH");
        try {
            // Exo TransferListener isNetwork=false for an app-private file.
            if(method==bytes)
                method.invoke(listener,source,spec,false,count);
            else method.invoke(listener,source,spec,false);
        } catch(InvocationTargetException failure) {
            throw new IllegalStateException("TRANSFER_LISTENER_CALLBACK_FAILED",
                    failure.getCause());
        } catch(ReflectiveOperationException | IllegalArgumentException failure) {
            throw new IllegalStateException("TRANSFER_LISTENER_DISPATCH_FAILED",
                    failure);
        }
    }

    @Override public void onInitializing(Object listener,Object source,Object spec) {
        invoke(initializing,listener,source,spec,0);
    }
    @Override public void onStart(Object listener,Object source,Object spec) {
        invoke(start,listener,source,spec,0);
    }
    @Override public void onBytesTransferred(
            Object listener,Object source,Object spec,int count) {
        if(count<=0)throw new IllegalArgumentException("TRANSFER_LISTENER_NONPOSITIVE_BYTES");
        invoke(bytes,listener,source,spec,count);
    }
    @Override public void onEnd(Object listener,Object source,Object spec) {
        invoke(end,listener,source,spec,0);
    }
}
