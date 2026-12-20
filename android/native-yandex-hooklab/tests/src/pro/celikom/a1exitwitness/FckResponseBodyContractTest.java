package pro.celikom.a1exitwitness;

import java.lang.reflect.Method;
import java.util.List;

public final class FckResponseBodyContractTest {
    private static class TypedDto {}
    private static class ParentResponse {
        private TypedDto body() { return null; }
        private TypedDto body(String ignored) { return null; }
    }
    private static final class ChildResponse extends ParentResponse {
        private Object body(int ignored) { return null; }
    }
    private static final class ObfuscatedResponse {
        private TypedDto a() { return null; }
        private okhttp3.Response raw() { return null; }
        private okhttp3.ResponseBody errorBody() { return null; }
    }
    private static final class WrongResponse {
        private void body() {}
        private static Object bodyStatic() { return null; }
    }
    private static void check(boolean value, String label) {
        if (!value) throw new AssertionError(label);
    }
    public static void main(String[] args) {
        List<Method> methods =
            FckResponseBodyContract.matchingBodyMethods(ChildResponse.class);
        check(methods.size() == 1, "ONE_INHERITED_ZERO_ARG_BODY_METHOD");
        check(methods.get(0).getDeclaringClass() == ParentResponse.class,
            "INHERITED_TYPED_BODY_METHOD_FOUND");
        check(methods.get(0).getReturnType() == TypedDto.class,
            "TYPED_RETURN_ACCEPTED");

        List<Method> obfuscated =
            FckResponseBodyContract.matchingBodyMethods(ObfuscatedResponse.class);
        check(obfuscated.size() == 1, "ONE_STRUCTURAL_BODY_GETTER");
        check(obfuscated.get(0).getName().equals("a"),
            "OBFUSCATED_BODY_GETTER_NAME_ACCEPTED");
        check(obfuscated.get(0).getReturnType() == TypedDto.class,
            "OBFUSCATED_TYPED_BODY_RETURN_ACCEPTED");

        check(FckResponseBodyContract.matchingBodyMethods(WrongResponse.class).isEmpty(),
            "VOID_AND_STATIC_BODY_METHODS_REJECTED");
        check(FckResponseBodyContract.matchingBodyMethods(null).isEmpty(),
            "NULL_CLASS_REJECTED");
        System.out.println("FCK_RESPONSE_BODY_ABI_PASS");
    }
}
