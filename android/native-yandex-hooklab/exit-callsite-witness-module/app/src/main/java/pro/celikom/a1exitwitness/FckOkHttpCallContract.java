package pro.celikom.a1exitwitness;

import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Selects Retrofit's concrete parsed-response return boundary by ABI. */
final class FckOkHttpCallContract {
    private FckOkHttpCallContract() {}

    static List<Method> matchingParseResponseMethods(Class<?> callClass) {
        if (callClass == null) return Collections.emptyList();
        List<Method> matches = new ArrayList<>();
        for (Class<?> current = callClass;
                current != null && current != Object.class;
                current = current.getSuperclass()) {
            for (Method method : current.getDeclaredMethods()) {
                if (!"parseResponse".equals(method.getName())
                        || Modifier.isStatic(method.getModifiers())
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
}
