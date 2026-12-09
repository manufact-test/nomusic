package pro.celikom.a1exitwitness;

import java.lang.reflect.Constructor;
import java.util.List;

public final class FckResponseConstructorContractTest {
    private static void check(boolean value, String label) {
        if (!value) throw new AssertionError(label);
    }

    public static void main(String[] args) throws Exception {
        Constructor<?>[] declared = retrofit2.Response.class.getDeclaredConstructors();
        List<Constructor<?>> candidates =
            FckResponseConstructorContract.matchingConstructors(retrofit2.Response.class);
        check(declared.length > 0, "RETROFIT_RESPONSE_HAS_DECLARED_CONSTRUCTORS");
        check(candidates.size() == 2,
            "ONLY_EXACT_THREE_ARGUMENT_OKHTTP_RESPONSE_CONSTRUCTORS_SELECTED");
        for (Constructor<?> candidate : candidates) {
            Class<?>[] parameters = candidate.getParameterTypes();
            check(parameters.length == 3, "THREE_ARGUMENT_RESPONSE_CONSTRUCTOR");
            check(parameters[0].getName().equals("okhttp3.Response"),
                "RAW_RESPONSE_IS_FIRST_ARGUMENT");
            check(parameters[2].getName().equals("okhttp3.ResponseBody"),
                "ERROR_BODY_IS_THIRD_ARGUMENT");
            check(candidate.getDeclaringClass() == retrofit2.Response.class,
                "EXACT_RESPONSE_DECLARING_CLASS");
        }
        for (Constructor<?> candidate : declared) {
            if (candidate.getParameterCount() == 2
                    || candidate.getParameterTypes()[0] == String.class)
                check(!candidates.contains(candidate), "NON_COMPETITOR_ABI_REJECTED");
        }
        check(FckResponseConstructorContract.matchingConstructors(String.class).isEmpty(),
            "UNRELATED_CLASS_REJECTED");
        check(!FckResponseConstructorContract.isResponseClass(null),
            "NULL_CLASS_REJECTED");

        check(FckResponseConstructorContract.eligibleForCurrentSourceRecheck(
            "123456", true, 200, "GET_FILE_INFO_DTO"), "MATCHING_SUCCESS_RECHECK");
        check(FckResponseConstructorContract.eligibleForAudioReplacement(
            "123456", true, 200, "GET_FILE_INFO_DTO"), "MATCHING_AUDIO_REPLACEMENT");
        check(FckResponseConstructorContract.eligibleForCurrentSourceRecheck(
            "123456", true, 206, "FILE_INFO_DTO"), "FILEINFO_DTO_RECHECK");
        check(!FckResponseConstructorContract.eligibleForCurrentSourceRecheck(
            "123456", false, 200, "GET_FILE_INFO_DTO"), "UNMATCHED_REQUEST_REJECTED");
        check(!FckResponseConstructorContract.eligibleForAudioReplacement(
            "123456", false, 200, "GET_FILE_INFO_DTO"), "UNMATCHED_AUDIO_REPLACEMENT_REJECTED");
        check(!FckResponseConstructorContract.eligibleForCurrentSourceRecheck(
            "123456", true, 403, "GET_FILE_INFO_DTO"), "SERVER_ERROR_REJECTED");
        check(!FckResponseConstructorContract.eligibleForCurrentSourceRecheck(
            "123456", true, 200, "BODY_OTHER"), "UNRECOGNIZED_DTO_REJECTED");
        check(!FckResponseConstructorContract.eligibleForCurrentSourceRecheck(
            "0", true, 200, "FILE_INFO_DTO"), "NONPOSITIVE_ID_REJECTED");
        System.out.println("FCK_RESPONSE_ALL_DECLARED_CONSTRUCTORS_SELECTED_PASS");
    }
}
