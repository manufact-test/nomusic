package pro.celikom.a1exitwitness;

import java.lang.reflect.Constructor;
import java.util.List;

public final class FckResponseConstructorContractTest {
    private static void check(boolean value, String label) {
        if (!value) throw new AssertionError(label);
    }

    public static void main(String[] args) throws Exception {
        List<Constructor<?>> matches =
            FckResponseConstructorContract.matchingConstructors(retrofit2.Response.class);
        check(matches.size() == 1, "EXACT_RESPONSE_CONSTRUCTOR_SELECTED");
        check(FckResponseConstructorContract.matches(matches.get(0)),
            "REFLECTED_CONSTRUCTOR_MATCHES");

        check(FckResponseConstructorContract.matchesParameterTypeNames(new String[] {
            "okhttp3.Response", "java.lang.Object", "okhttp3.ResponseBody"
        }), "BINARY_NAMES_MATCH_WITHOUT_CLASS_IDENTITY");
        check(!FckResponseConstructorContract.matchesParameterTypeNames(new String[] {
            "java.lang.String", "java.lang.Object", "okhttp3.ResponseBody"
        }), "WRONG_RAW_RESPONSE_TYPE_REJECTED");
        check(!FckResponseConstructorContract.matchesParameterTypeNames(new String[] {
            "okhttp3.Response", "java.lang.String", "okhttp3.ResponseBody"
        }), "WRONG_BODY_TYPE_REJECTED");
        check(!FckResponseConstructorContract.matchesParameterTypeNames(new String[] {
            "okhttp3.Response", "java.lang.Object"
        }), "WRONG_ARITY_REJECTED");
        check(FckResponseConstructorContract.matchingConstructors(String.class).isEmpty(),
            "UNRELATED_CLASS_REJECTED");
        System.out.println("FCK_RESPONSE_CONSTRUCTOR_BINARY_NAME_MATCH_PASS");
    }
}
