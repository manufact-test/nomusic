package pro.celikom.a1exitwitness;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Selects exact Retrofit and OkHttp Call/Response boundaries without source names. */
final class FckOkHttpCallContract {
    private static final int MAX_DELEGATE_DEPTH = 4;
    private static final int MAX_CALL_INSTANCES = 8;

    private FckOkHttpCallContract() {}

    /** The publisher-signed 2025 origin remains pinned by the owner build.
     * Only the CELIKOM-owned outer clone manifest advances its versionCode.
     * A clone update must not disable the verified original audio observers.
     */
    static boolean supportsPinned2025OwnerCloneVersion(long versionCode) {
        return versionCode >= 24025542L;
    }

    static List<Method> matchingParseResponseMethods(Class<?> callClass) {
        if (callClass == null) return Collections.emptyList();
        List<Method> matches = new ArrayList<>();
        for (Class<?> current = callClass;
                current != null && current != Object.class;
                current = current.getSuperclass()) {
            for (Method method : current.getDeclaredMethods()) {
                if (Modifier.isStatic(method.getModifiers())
                        || method.getParameterCount() != 1) continue;
                if (!"okhttp3.Response".equals(
                            method.getParameterTypes()[0].getName())
                        || !"retrofit2.Response".equals(
                            method.getReturnType().getName())) continue;
                matches.add(method);
            }
        }
        return Collections.unmodifiableList(matches);
    }

    static boolean isRetrofitCallInstance(Object value) {
        return value != null && isRetrofitCallType(value.getClass());
    }

    /** Exact bounded Retrofit delegate objects whose parseResponse methods are hooked. */
    static List<Object> callDelegateInstances(Object callInstance) {
        return Collections.unmodifiableList(callDelegateChain(callInstance));
    }

    static List<Method> matchingParseResponseMethodsForInstance(Object callInstance) {
        if (!isRetrofitCallInstance(callInstance)) return Collections.emptyList();
        List<Method> matches = new ArrayList<>();
        Set<Method> seen = new LinkedHashSet<>();
        for (Object candidate : callDelegateChain(callInstance)) {
            for (Method method : matchingParseResponseMethods(candidate.getClass())) {
                if (seen.add(method)) matches.add(method);
            }
        }
        return Collections.unmodifiableList(matches);
    }

    static List<Method> matchingOkHttpCallFactoryMethods(Class<?> clientClass) {
        List<Method> matches = new ArrayList<>();
        if (clientClass == null) return Collections.emptyList();
        for (Method method : allMethods(clientClass)) {
            if (!"newCall".equals(method.getName())
                    || Modifier.isStatic(method.getModifiers())
                    || method.getParameterCount() != 1
                    || !"okhttp3.Request".equals(method.getParameterTypes()[0].getName())
                    || !"okhttp3.Call".equals(method.getReturnType().getName())) continue;
            matches.add(method);
        }
        return Collections.unmodifiableList(matches);
    }

    static List<Method> matchingOkHttpEnqueueMethodsForInstance(Object call) {
        return matchingInstanceMethod(call, "enqueue",
            new String[] {"okhttp3.Callback"}, "void");
    }

    static List<Method> matchingOkHttpExecuteMethodsForInstance(Object call) {
        return matchingInstanceMethod(call, "execute",
            new String[0], "okhttp3.Response");
    }

    static List<Method> matchingOkHttpCallbackResponseMethodsForInstance(Object callback) {
        return matchingInstanceMethod(callback, "onResponse",
            new String[] {"okhttp3.Call", "okhttp3.Response"}, "void");
    }

    static List<Method> matchingRetrofitEnqueueMethodsForInstance(Object call) {
        if (!isRetrofitCallInstance(call)) return Collections.emptyList();
        return matchingInstanceMethod(call, "enqueue",
            new String[] {"retrofit2.Callback"}, "void");
    }

    static List<Method> matchingRetrofitExecuteMethodsForInstance(Object call) {
        if (!isRetrofitCallInstance(call)) return Collections.emptyList();
        return matchingInstanceMethod(call, "execute",
            new String[0], "retrofit2.Response");
    }

    static List<Method> matchingRetrofitCallbackResponseMethodsForInstance(Object callback) {
        return matchingInstanceMethod(callback, "onResponse",
            new String[] {"retrofit2.Call", "retrofit2.Response"}, "void");
    }

    private static List<Method> matchingInstanceMethod(Object instance, String name,
            String[] parameterTypes, String returnType) {
        if (instance == null) return Collections.emptyList();
        List<Method> matches = new ArrayList<>();
        for (Method method : allMethods(instance.getClass())) {
            if (!name.equals(method.getName())
                    || Modifier.isStatic(method.getModifiers())
                    || method.getParameterCount() != parameterTypes.length
                    || !returnType.equals(method.getReturnType().getName())) continue;
            Class<?>[] actual = method.getParameterTypes();
            boolean exact = true;
            for (int i = 0; i < actual.length; i++) {
                if (!parameterTypes[i].equals(actual[i].getName())) {
                    exact = false;
                    break;
                }
            }
            if (exact) matches.add(method);
        }
        return Collections.unmodifiableList(matches);
    }

    private static List<Method> allMethods(Class<?> type) {
        Set<Method> methods = new LinkedHashSet<>();
        for (Class<?> current = type;
                current != null && current != Object.class;
                current = current.getSuperclass()) {
            for (Method method : current.getDeclaredMethods()) methods.add(method);
        }
        for (Method method : type.getMethods()) methods.add(method);
        return new ArrayList<>(methods);
    }

    private static List<Object> callDelegateChain(Object root) {
        if (!isRetrofitCallInstance(root)) return Collections.emptyList();
        final class Pending {
            final Object value;
            final int depth;
            Pending(Object value, int depth) { this.value=value; this.depth=depth; }
        }
        List<Object> result = new ArrayList<>();
        ArrayDeque<Pending> pending = new ArrayDeque<>();
        IdentityHashMap<Object,Boolean> seen = new IdentityHashMap<>();
        pending.addLast(new Pending(root,0));
        seen.put(root,Boolean.TRUE);
        while (!pending.isEmpty() && result.size() < MAX_CALL_INSTANCES) {
            Pending current = pending.removeFirst();
            result.add(current.value);
            if (current.depth >= MAX_DELEGATE_DEPTH) continue;
            for (Class<?> type = current.value.getClass();
                    type != null && type != Object.class;
                    type = type.getSuperclass()) {
                for (Field field : type.getDeclaredFields()) {
                    if (Modifier.isStatic(field.getModifiers())
                            || field.getType().isPrimitive()
                            || !isRetrofitCallType(field.getType())) continue;
                    try {
                        field.setAccessible(true);
                        Object nested = field.get(current.value);
                        if (nested != null && isRetrofitCallType(nested.getClass())
                                && !seen.containsKey(nested)) {
                            seen.put(nested,Boolean.TRUE);
                            pending.addLast(new Pending(nested,current.depth+1));
                        }
                    } catch (Throwable ignored) { }
                }
            }
        }
        return result;
    }

    private static boolean isRetrofitCallType(Class<?> type) {
        if (type == null) return false;
        if ("retrofit2.Call".equals(type.getName())) return true;
        for (Class<?> iface : type.getInterfaces())
            if (isRetrofitCallType(iface)) return true;
        return type.getSuperclass() != null
            && isRetrofitCallType(type.getSuperclass());
    }
}
