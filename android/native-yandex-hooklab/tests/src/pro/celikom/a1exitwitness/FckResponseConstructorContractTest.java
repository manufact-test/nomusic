package pro.celikom.a1exitwitness;

import java.lang.reflect.Constructor;
import java.util.List;

public final class FckResponseConstructorContractTest {
    private static final class TextOnlyResponse {
        private final String text;
        TextOnlyResponse(String text) { this.text = text; }
        @Override public String toString() { return text; }
    }

    private static final class MethodAndTextResponse {
        public int code() { return 206; }
        @Override public String toString() {
            return "Response{protocol=h2, code=500, message=Bad, url=https://music.test}";
        }
    }

    private static void check(boolean value, String label) {
        if (!value) throw new AssertionError(label);
    }

    public static void main(String[] args) throws Exception {
        Constructor<?>[] declared = retrofit2.Response.class.getDeclaredConstructors();
        List<Constructor<?>> candidates =
            FckResponseConstructorContract.matchingConstructors(retrofit2.Response.class);
        check(declared.length > 0, "RETROFIT_RESPONSE_HAS_DECLARED_CONSTRUCTORS");
        check(candidates.size() == declared.length,
            "ALL_DECLARED_CONSTRUCTORS_SELECTED");
        for (Constructor<?> candidate : declared) {
            check(candidates.contains(candidate),
                "RUNTIME_VARIANT_CONSTRUCTOR_NOT_FILTERED");
            check(candidate.getDeclaringClass() == retrofit2.Response.class,
                "EXACT_RESPONSE_DECLARING_CLASS");
        }
        check(FckResponseConstructorContract.matchingConstructors(String.class).isEmpty(),
            "UNRELATED_CLASS_REJECTED");
        check(!FckResponseConstructorContract.isResponseClass(null),
            "NULL_CLASS_REJECTED");

        check(FckResponseConstructorContract.originalHttpCode(
            new MethodAndTextResponse()) == 206, "PUBLIC_STATUS_METHOD_PREFERRED");
        check(FckResponseConstructorContract.originalHttpCode(
            new TextOnlyResponse("Response{protocol=h2, code=200, message=OK, url=https://music.test}")) == 200,
            "STATUS_PARSED_FROM_OKHTTP_RESPONSE_TEXT");
        check(FckResponseConstructorContract.originalHttpCode(
            new TextOnlyResponse("Response{protocol=h2, code=403, message=Forbidden, url=https://music.test}")) == 403,
            "NON_SUCCESS_STATUS_PARSED_FROM_RESPONSE_TEXT");
        check(FckResponseConstructorContract.originalHttpCode(
            new TextOnlyResponse("Response{protocol=h2, message=OK, url=https://music.test}")) == -1,
            "MISSING_STATUS_REMAINS_UNKNOWN");
        check(FckResponseConstructorContract.originalHttpCode(null) == -1,
            "NULL_RAW_RESPONSE_REMAINS_UNKNOWN");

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
