package pro.celikom.a1exitwitness;

import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** Exact #120 Retrofit Response constructor selector, independent of Class identity. */
public final class FckResponseConstructorContract {
    private FckResponseConstructorContract() {}

    public static boolean matches(Constructor<?> candidate) {
        if (candidate == null) return false;
        Class<?>[] parameters = candidate.getParameterTypes();
        String[] names = new String[parameters.length];
        for (int i = 0; i < parameters.length; i++) names[i] = parameters[i].getName();
        return matchesParameterTypeNames(names);
    }

    public static boolean matchesParameterTypeNames(String[] names) {
        return names != null
            && names.length == 3
            && "okhttp3.Response".equals(names[0])
            && Object.class.getName().equals(names[1])
            && "okhttp3.ResponseBody".equals(names[2]);
    }

    public static List<Constructor<?>> matchingConstructors(Class<?> responseClass) {
        if (responseClass == null
                || !"retrofit2.Response".equals(responseClass.getName()))
            return Collections.emptyList();
        List<Constructor<?>> matches = new ArrayList<>();
        for (Constructor<?> candidate : responseClass.getDeclaredConstructors()) {
            if (matches(candidate)) matches.add(candidate);
        }
        return Collections.unmodifiableList(matches);
    }
}
