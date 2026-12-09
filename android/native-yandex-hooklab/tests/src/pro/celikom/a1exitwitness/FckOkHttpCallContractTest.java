package pro.celikom.a1exitwitness;

import java.lang.reflect.Method;
import java.util.List;

public final class FckOkHttpCallContractTest {
    private static class FakeCall implements retrofit2.Call {
        private retrofit2.Response a(okhttp3.Response raw) {
            return null;
        }
        private retrofit2.Response parseResponse(String wrongArgument) {
            return null;
        }
        private retrofit2.Response parseResponse(okhttp3.Response raw,
                boolean wrongArity) {
            return null;
        }
    }
    private static final class ChildCall extends FakeCall {}
    private static final class CallWrapper implements retrofit2.Call {
        private final retrofit2.Call delegate;
        CallWrapper(retrofit2.Call delegate) { this.delegate=delegate; }
    }
    private static final class StaticCall {
        private static retrofit2.Response parseResponse(okhttp3.Response raw) {
            return null;
        }
    }
    private static final class WrongCall {
        private String parseResponse(okhttp3.Response raw) {
            return null;
        }
    }

    private static void check(boolean value, String label) {
        if (!value) throw new AssertionError(label);
    }

    public static void main(String[] args) {
        List<Method> selected =
            FckOkHttpCallContract.matchingParseResponseMethods(ChildCall.class);
        check(selected.size() == 1, "ONE_EXACT_PARSE_RESPONSE_METHOD");
        Method method = selected.get(0);
        check(method.getName().equals("a"), "OBFUSCATED_METHOD_NAME_ACCEPTED");
        check(method.getDeclaringClass() == FakeCall.class, "INHERITED_METHOD_FOUND");
        check(method.getParameterTypes()[0].getName().equals("okhttp3.Response"),
            "EXACT_RAW_RESPONSE_ARGUMENT");
        check(method.getReturnType().getName().equals("retrofit2.Response"),
            "EXACT_RETROFIT_RESPONSE_RETURN");

        List<Method> unwrapped =
            FckOkHttpCallContract.matchingParseResponseMethodsForInstance(
                new CallWrapper(new ChildCall()));
        check(unwrapped.size() == 1, "WRAPPED_CALL_DELEGATE_UNWRAPPED");
        check(unwrapped.get(0).getDeclaringClass() == FakeCall.class,
            "PARSE_METHOD_FOUND_ON_DELEGATE");

        check(FckOkHttpCallContract.matchingParseResponseMethods(null).isEmpty(),
            "NULL_CALL_CLASS_REJECTED");
        check(FckOkHttpCallContract.matchingParseResponseMethods(WrongCall.class).isEmpty(),
            "WRONG_RETURN_TYPE_REJECTED");
        check(FckOkHttpCallContract.matchingParseResponseMethods(StaticCall.class).isEmpty(),
            "STATIC_METHOD_REJECTED");
        check(FckOkHttpCallContract.matchingParseResponseMethodsForInstance(null).isEmpty(),
            "NULL_CALL_INSTANCE_REJECTED");
        System.out.println("FCK_OKHTTP_PARSE_RESPONSE_CONTRACT_PASS");
    }
}
