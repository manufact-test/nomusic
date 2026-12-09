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
                // R8 may rename the implementation method. The concrete
                // Call instance plus exact OkHttp -> Retrofit ABI is the identity.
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
}
