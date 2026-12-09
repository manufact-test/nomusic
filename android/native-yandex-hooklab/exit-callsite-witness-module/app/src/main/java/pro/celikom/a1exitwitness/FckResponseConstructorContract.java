package pro.celikom.a1exitwitness;

import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Exact Retrofit Response class selector for the pinned #120 runtime.
 *
 * Retrofit's constructor ABI can differ across the host's bundled versions.
 * Restrict by the exact Response class name, then inspect each constructor's
 * arguments at runtime instead of assuming one library signature.
 */
public final class FckResponseConstructorContract {
    private FckResponseConstructorContract() {}

    public static boolean isResponseClass(Class<?> responseClass) {
        return responseClass != null
            && "retrofit2.Response".equals(responseClass.getName());
    }

    public static List<Constructor<?>> matchingConstructors(Class<?> responseClass) {
        if (!isResponseClass(responseClass)) return Collections.emptyList();
        List<Constructor<?>> matches = new ArrayList<>();
        for (Constructor<?> candidate : responseClass.getDeclaredConstructors()) {
            Class<?>[] parameters = candidate.getParameterTypes();
            if (parameters.length != 3
                    || !"okhttp3.Response".equals(parameters[0].getName())
                    || !"okhttp3.ResponseBody".equals(parameters[2].getName())
                    || parameters[1].isPrimitive()) continue;
            matches.add(candidate);
        }
        return Collections.unmodifiableList(matches);
    }
    /** Successful, request-correlated FileInfo response eligible for replacement. */
    public static boolean eligibleForAudioReplacement(String trackId,
            boolean samePublisherRequest, int originalHttpCode, String dtoCategory) {
        return samePublisherRequest
            && trackId != null && trackId.matches("[1-9][0-9]{0,23}")
            && originalHttpCode >= 200 && originalHttpCode < 300
            && ("GET_FILE_INFO_DTO".equals(dtoCategory)
                || "FILE_INFO_DTO".equals(dtoCategory)
                || "FILEINFO_SHAPE".equals(dtoCategory));
    }

    /** Retained diagnostic name for the original selected-source correlation. */
    public static boolean eligibleForCurrentSourceRecheck(String trackId,
            boolean samePublisherRequest, int originalHttpCode, String dtoCategory) {
        return eligibleForAudioReplacement(
            trackId,samePublisherRequest,originalHttpCode,dtoCategory);
    }
}
