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

/** Selects Retrofit's parsed-response boundary, including Call adapter delegates. */
final class FckOkHttpCallContract {
    private static final int MAX_DELEGATE_DEPTH = 4;
    private static final int MAX_CALL_INSTANCES = 8;

    private FckOkHttpCallContract() {}

    static List<Method> matchingParseResponseMethods(Class<?> callClass) {
        if (callClass == null) return Collections.emptyList();
        List<Method> matches = new ArrayList<>();
        for (Class<?> current = callClass;
                current != null && current != Object.class;
                current = current.getSuperclass()) {
            for (Method method : current.getDeclaredMethods()) {
                // R8 may rename the implementation method. Match the exact
                // OkHttp -> Retrofit ABI, not the method's source-level name.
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

    /** Exact bounded delegate objects whose parseResponse methods are hooked. */
    static List<Object> callDelegateInstances(Object callInstance) {
        return Collections.unmodifiableList(callDelegateChain(callInstance));
    }

    static List<Method> matchingParseResponseMethodsForInstance(Object callInstance) {
        if (callInstance == null) return Collections.emptyList();
        List<Method> matches = new ArrayList<>();
        Set<Method> seen = new LinkedHashSet<>();
        for (Object candidate : callDelegateChain(callInstance)) {
            for (Method method : matchingParseResponseMethods(candidate.getClass())) {
                if (seen.add(method)) matches.add(method);
            }
        }
        return Collections.unmodifiableList(matches);
    }

    private static List<Object> callDelegateChain(Object root) {
        if (root == null) return Collections.emptyList();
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
