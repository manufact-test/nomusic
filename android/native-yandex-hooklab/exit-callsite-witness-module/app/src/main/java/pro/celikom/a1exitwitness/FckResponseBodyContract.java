package pro.celikom.a1exitwitness;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Finds Retrofit body accessors by name first, then by a bounded DTO-return ABI. */
final class FckResponseBodyContract {
    private FckResponseBodyContract() {}

    static List<Method> matchingBodyMethods(Class<?> responseClass) {
        if (responseClass == null) return Collections.emptyList();
        List<Method> named = new ArrayList<>();
        collect(responseClass, named, new LinkedHashSet<>(), false);
        if (!named.isEmpty()) return Collections.unmodifiableList(named);

        // R8 may rename body() while leaving Response and its generic DTO ABI.
        // Accept a single non-platform object-returning getter; ambiguity fails closed.
        List<Method> structural = new ArrayList<>();
        collect(responseClass, structural, new LinkedHashSet<>(), true);
        if (structural.size() != 1) return Collections.emptyList();
        return Collections.unmodifiableList(structural);
    }

    private static void collect(Class<?> responseClass,
            List<Method> out, Set<String> seen, boolean structural) {
        for (Class<?> current = responseClass;
                current != null && current != Object.class;
                current = current.getSuperclass()) {
            addMethods(current.getDeclaredMethods(), out, seen, structural);
            for (Class<?> iface : current.getInterfaces())
                addInterfaceMethods(iface, out, seen, structural);
        }
        addMethods(responseClass.getMethods(), out, seen, structural);
    }

    private static void addInterfaceMethods(Class<?> iface,
            List<Method> out, Set<String> seen, boolean structural) {
        if (iface == null) return;
        addMethods(iface.getDeclaredMethods(), out, seen, structural);
        for (Class<?> parent : iface.getInterfaces())
            addInterfaceMethods(parent, out, seen, structural);
    }

    private static void addMethods(Method[] methods,
            List<Method> out, Set<String> seen, boolean structural) {
        for (Method method : methods) {
            if (method.getParameterCount() != 0
                    || method.getReturnType() == void.class
                    || Modifier.isStatic(method.getModifiers())) continue;
            if (structural) {
                if (!isBodyLikeReturnType(method.getReturnType())) continue;
            } else if (!"body".equals(method.getName())) continue;
            String key = method.getDeclaringClass().getName() + "#"
                + method.getName() + ":" + method.getReturnType().getName();
            if (seen.add(key)) out.add(method);
        }
    }

    private static boolean isBodyLikeReturnType(Class<?> type) {
        if (type == Object.class) return true;
        if (type.isPrimitive() || type.isArray()) return false;
        String name = type.getName();
        return !(name.startsWith("java.")
            || name.startsWith("javax.")
            || name.startsWith("android.")
            || name.startsWith("kotlin.")
            || name.startsWith("okhttp3.")
            || name.startsWith("retrofit2."));
    }
}
