package pro.celikom.a1exitwitness;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

/** Finds Retrofit-style zero-argument body accessors, including inherited typed getters. */
final class FckResponseBodyContract {
    private FckResponseBodyContract() {}

    static List<Method> matchingBodyMethods(Class<?> responseClass) {
        if (responseClass == null) return Collections.emptyList();
        List<Method> matches = new ArrayList<>();
        Set<String> seen = new LinkedHashSet<>();
        for (Class<?> current = responseClass;
                current != null && current != Object.class;
                current = current.getSuperclass()) {
            addMethods(current.getDeclaredMethods(), matches, seen);
            for (Class<?> iface : current.getInterfaces())
                addInterfaceMethods(iface, matches, seen);
        }
        addMethods(responseClass.getMethods(), matches, seen);
        return Collections.unmodifiableList(matches);
    }

    private static void addInterfaceMethods(Class<?> iface,
            List<Method> out, Set<String> seen) {
        if (iface == null) return;
        addMethods(iface.getDeclaredMethods(), out, seen);
        for (Class<?> parent : iface.getInterfaces())
            addInterfaceMethods(parent, out, seen);
    }

    private static void addMethods(Method[] methods,
            List<Method> out, Set<String> seen) {
        for (Method method : methods) {
            if (!"body".equals(method.getName())
                    || method.getParameterCount() != 0
                    || method.getReturnType() == void.class
                    || Modifier.isStatic(method.getModifiers())) continue;
            String key = method.getDeclaringClass().getName() + "#"
                + method.getName() + ":" + method.getReturnType().getName();
            if (seen.add(key)) out.add(method);
        }
    }
}
