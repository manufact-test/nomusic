package pro.celikom.a1exitwitness;

import java.lang.reflect.Constructor;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Retrofit Response class selector for the pinned #120 runtime.
 *
 * The host's constructor ABI varies. Restrict by the exact Response class name,
 * hook every declared constructor, and inspect live arguments before processing.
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
        // The pinned Yandex runtime does not use the assumed standard Retrofit
        // constructor ABI. Hook every declared constructor, then identify the
        // actual raw response and parsed DTO from the live arguments.
        Collections.addAll(matches, responseClass.getDeclaredConstructors());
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
