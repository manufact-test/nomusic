package pro.celikom.a1exitwitness;

import java.lang.reflect.Method;
import java.util.List;

public final class FckOkHttpCallContractTest {
    // The pinned signed original has a Call callback method whose name and
    // callback descriptor were both obfuscated, while the interface remains
    // identifiable as retrofit2.Call. Exercise the unique ABI selector without
    // assuming the original method's name.
    private interface ObfuscatedCallback {}
    private interface ObfuscatedCallContract {
        void a(ObfuscatedCallback callback);
        retrofit2.Response b();
    }
    private interface AmbiguousCallContract {
        void a(ObfuscatedCallback callback);
        void b(ObfuscatedCallback callback);
    }
    private interface NonCallbackCallContract {
        void a(String value);
        void b(int value);
    }
    private static class FakeCall implements retrofit2.Call {
        private retrofit2.Response a(okhttp3.Response raw) { return null; }
        private retrofit2.Response parseResponse(String wrongArgument) { return null; }
        private retrofit2.Response parseResponse(okhttp3.Response raw, boolean wrongArity) {
            return null;
        }
        @Override public void enqueue(retrofit2.Callback callback) {}
        @Override public retrofit2.Response execute() { return null; }
    }
    private static final class ChildCall extends FakeCall {}
    private static final class CallWrapper implements retrofit2.Call {
        private final retrofit2.Call delegate;
        CallWrapper(retrofit2.Call delegate) { this.delegate=delegate; }
        @Override public void enqueue(retrofit2.Callback callback) {}
        @Override public retrofit2.Response execute() { return null; }
    }
    private static final class StaticCall {
        private static retrofit2.Response parseResponse(okhttp3.Response raw) { return null; }
    }
    private static final class WrongCall {
        private String parseResponse(okhttp3.Response raw) { return null; }
    }
    private static final class ObfuscatedRetrofitCallback {
        public void a(retrofit2.Call call, retrofit2.Response response) {}
        public void b(retrofit2.Call call, Throwable failure) {}
    }
    private static final class AmbiguousObfuscatedRetrofitCallback {
        public void a(retrofit2.Call call, retrofit2.Response response) {}
        public void b(retrofit2.Call call, retrofit2.Response response) {}
    }
    private static final class FakeRetrofitCallback implements retrofit2.Callback {
        @Override public void onResponse(retrofit2.Call call, retrofit2.Response response) {}
        @Override public void onFailure(retrofit2.Call call, Throwable error) {}
    }
    private static final class FakeOkHttpCall implements okhttp3.Call {
        @Override public void enqueue(okhttp3.Callback callback) {}
        @Override public okhttp3.Response execute() { return null; }
    }
    private static final class FakeOkHttpCallback implements okhttp3.Callback {
        @Override public void onResponse(okhttp3.Call call, okhttp3.Response response) {}
        @Override public void onFailure(okhttp3.Call call, Throwable error) {}
    }
    private static final class WrongOkHttpCallback {
        public void onResponse(Object call, okhttp3.Response response) {}
    }
    private static final class WrongOkHttpClient {
        public Object newCall(String request) { return null; }
    }

    private static void check(boolean value, String label) {
        if (!value) throw new AssertionError(label);
    }

    public static void main(String[] args) {
        check(!FckOkHttpCallContract.supportsPinned2025OwnerCloneVersion(-1L),
            "INVALID_HOST_VERSION_REJECTED");
        check(!FckOkHttpCallContract.supportsPinned2025OwnerCloneVersion(24025541L),
            "UNPINNED_OLDER_HOST_REJECTED");
        check(FckOkHttpCallContract.supportsPinned2025OwnerCloneVersion(24025542L),
            "SIGNED_ORIGINAL_VERSION_SUPPORTED");
        check(FckOkHttpCallContract.supportsPinned2025OwnerCloneVersion(24025543L),
            "CURRENT_OWNER_UPDATE_VERSION_SUPPORTED");
        check(FckOkHttpCallContract.supportsPinned2025OwnerCloneVersion(24025544L),
            "NEXT_OWNER_UPDATE_VERSION_SUPPORTED");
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

        CallWrapper wrapped = new CallWrapper(new ChildCall());
        List<Object> delegates = FckOkHttpCallContract.callDelegateInstances(wrapped);
        check(delegates.size() == 2, "EXACT_BOUNDED_CALL_DELEGATE_CHAIN");
        check(delegates.get(0) == wrapped, "ROOT_CALL_IDENTITY_PRESERVED");
        check(delegates.get(1) == ((CallWrapper) wrapped).delegate,
            "INNER_CALL_IDENTITY_PRESERVED");
        List<Method> unwrapped =
            FckOkHttpCallContract.matchingParseResponseMethodsForInstance(wrapped);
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
        check(!FckOkHttpCallContract.isRetrofitCallInstance(new Object()),
            "COROUTINE_SENTINEL_NOT_TREATED_AS_RETROFIT_CALL");
        check(FckOkHttpCallContract.callDelegateInstances(new Object()).isEmpty(),
            "NON_CALL_HAS_NO_DELEGATE_CHAIN");

        check(FckOkHttpCallContract.matchingOkHttpCallFactoryMethods(
            okhttp3.OkHttpClient.class).size() == 1, "EXACT_OKHTTP_NEW_CALL_FACTORY");
        check(FckOkHttpCallContract.matchingOkHttpCallFactoryMethods(
            WrongOkHttpClient.class).isEmpty(), "WRONG_CALL_FACTORY_SIGNATURE_REJECTED");
        check(FckOkHttpCallContract.matchingOkHttpEnqueueMethodsForInstance(
            new FakeOkHttpCall()).size() == 1, "EXACT_OKHTTP_ENQUEUE_METHOD");
        check(FckOkHttpCallContract.matchingOkHttpExecuteMethodsForInstance(
            new FakeOkHttpCall()).size() == 1, "EXACT_OKHTTP_EXECUTE_METHOD");
        check(FckOkHttpCallContract.matchingOkHttpCallbackResponseMethodsForInstance(
            new FakeOkHttpCallback()).size() == 1, "EXACT_OKHTTP_CALLBACK_RESPONSE");
        check(FckOkHttpCallContract.matchingOkHttpCallbackResponseMethodsForInstance(
            new WrongOkHttpCallback()).isEmpty(), "WRONG_OKHTTP_CALLBACK_SIGNATURE_REJECTED");
        check(FckOkHttpCallContract.matchingRetrofitEnqueueMethodsForInstance(
            new FakeCall()).size() == 1, "EXACT_RETROFIT_ENQUEUE_METHOD");
        Method obfuscated = FckOkHttpCallContract.uniqueOneObjectVoidApiMethod(
            ObfuscatedCallContract.class);
        check(obfuscated != null && obfuscated.getName().equals("a"),
            "SIGNED_OBFUSCATED_UNIQUE_CALLBACK_ABI");
        check(FckOkHttpCallContract.uniqueOneObjectVoidApiMethod(
            AmbiguousCallContract.class) == null,
            "AMBIGUOUS_CALLBACK_API_FAILS_CLOSED");
        check(FckOkHttpCallContract.uniqueOneObjectVoidApiMethod(
            NonCallbackCallContract.class) == null,
            "PLATFORM_OR_PRIMITIVE_METHOD_NOT_CALLBACK");
        check(FckOkHttpCallContract.uniqueOneObjectVoidApiMethod(
            FakeCall.class) == null,
            "NON_INTERFACE_CANNOT_FORGE_RETROFIT_CALLBACK_API");
        check(FckOkHttpCallContract.matchingRetrofitExecuteMethodsForInstance(
            new FakeCall()).size() == 1, "EXACT_RETROFIT_EXECUTE_METHOD");
        check(FckOkHttpCallContract.matchingRetrofitCallbackResponseMethodsForInstance(
            new FakeRetrofitCallback()).size() == 1, "EXACT_RETROFIT_CALLBACK_RESPONSE");
        List<Method> obfuscatedCallback =
            FckOkHttpCallContract.matchingRetrofitCallbackResponseMethodsForInstance(
                new ObfuscatedRetrofitCallback());
        check(obfuscatedCallback.size()==1
                && "a".equals(obfuscatedCallback.get(0).getName()),
            "OBFUSCATED_CALLBACK_RESPONSE_ABI_EXACT");
        check(FckOkHttpCallContract.matchingRetrofitCallbackResponseMethodsForInstance(
            new AmbiguousObfuscatedRetrofitCallback()).isEmpty(),
            "AMBIGUOUS_OBFUSCATED_RESPONSE_CALLBACK_FAILS_CLOSED");
        System.out.println("FCK_OKHTTP_CALL_RESPONSE_CONTRACT_PASS");
    }
}
