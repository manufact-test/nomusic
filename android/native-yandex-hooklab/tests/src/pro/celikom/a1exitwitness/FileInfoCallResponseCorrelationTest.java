package pro.celikom.a1exitwitness;

import java.lang.ref.WeakReference;
import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.concurrent.atomic.AtomicReference;

public final class FileInfoCallResponseCorrelationTest {
    private static void check(boolean value, String label) {
        if (!value) throw new AssertionError(label);
    }

    private static NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request request(
            String id) {
        NativeCurrentSong.PublisherFileInfoRevisionCorrelation correlation =
            new NativeCurrentSong.PublisherFileInfoRevisionCorrelation();
        return correlation.recordAndGet("digest", id, new Object(), 7L, 11L, 13L,
            17L, 19L, 1000L, false);
    }

    private static void exactCallResponseSurvivesThreadBoundary() throws Exception {
        FileInfoCallResponseCorrelation correlation = new FileInfoCallResponseCorrelation();
        NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request request =
            request("123456");
        Object call = new Object();
        Object response = new Object();
        AtomicReference<Throwable> failure = new AtomicReference<>();

        Thread requestThread = new Thread(() -> {
            try {
                check(correlation.rememberOkHttpCall(call, request),
                    "exact raw OkHttp Call is recorded");
            } catch (Throwable error) { failure.set(error); }
        });
        requestThread.start();
        requestThread.join();

        Thread responseThread = new Thread(() -> {
            try {
                check(correlation.requestForOkHttpCall(call) == request,
                    "same Call identity resolves the same Request on another thread");
                check(correlation.rememberResponse(response, request),
                    "exact Response identity is recorded");
            } catch (Throwable error) { failure.set(error); }
        });
        responseThread.start();
        responseThread.join();

        check(failure.get() == null, "cross-thread exact handoff has no failure");
        check(correlation.requestForResponse(response) == request,
            "same Response identity resolves the exact Request");
        check(correlation.requestForResponse(new Object()) == null,
            "different Response object is never joined");
    }

    private static void transportLayersRemainSeparate() {
        FileInfoCallResponseCorrelation correlation = new FileInfoCallResponseCorrelation();
        NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request request =
            request("234567");
        Object retrofitCall = new Object();
        Object okHttpCall = new Object();
        Object rawResponse = new Object();
        Object retrofitResponse = new Object();

        check(correlation.rememberRetrofitCall(retrofitCall, request),
            "Retrofit Call wrapper is recorded");
        check(correlation.rememberOkHttpCall(okHttpCall, request),
            "raw OkHttp Call is independently recorded");
        check(correlation.requestForRetrofitCall(retrofitCall) == request,
            "Retrofit Call resolves exact Request");
        check(correlation.requestForOkHttpCall(okHttpCall) == request,
            "raw OkHttp Call resolves exact Request");
        check(correlation.rememberResponse(rawResponse, request),
            "raw OkHttp Response is recorded");
        check(correlation.rememberResponse(retrofitResponse, request),
            "Retrofit Response wrapper is separately recorded");
        check(correlation.requestForResponse(rawResponse) == request,
            "raw Response keeps exact Request");
        check(correlation.requestForResponse(retrofitResponse) == request,
            "Retrofit Response keeps exact Request");
        check(!request.responseCorrelationConflicted,
            "separate transport layers do not conflict");
    }

    private static void callAndResponseConflictsFailClosed() {
        FileInfoCallResponseCorrelation correlation = new FileInfoCallResponseCorrelation();
        NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request first =
            request("345678");
        NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request second =
            request("456789");
        Object call = new Object();
        Object response = new Object();

        check(correlation.rememberOkHttpCall(call, first), "first raw Call link");
        check(!correlation.rememberOkHttpCall(call, second),
            "same raw Call cannot be rebound to a different Request");
        check(first.responseCorrelationConflicted && second.responseCorrelationConflicted,
            "both conflicting Requests are invalidated");
        check(correlation.requestForOkHttpCall(call) == null,
            "conflicted raw Call never resolves");

        FileInfoCallResponseCorrelation responseCorrelation =
            new FileInfoCallResponseCorrelation();
        NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request third =
            request("567890");
        NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request fourth =
            request("678901");
        check(responseCorrelation.rememberResponse(response, third),
            "first Response link");
        check(!responseCorrelation.rememberResponse(response, fourth),
            "same Response cannot be rebound to a different Request");
        check(third.responseCorrelationConflicted && fourth.responseCorrelationConflicted,
            "both conflicting response Requests are invalidated");
        check(responseCorrelation.requestForResponse(response) == null,
            "conflicted Response never resolves");
    }

    private static void oneRequestMayHaveMultipleExactCallIdentities() {
        FileInfoCallResponseCorrelation correlation = new FileInfoCallResponseCorrelation();
        NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request request =
            request("789012");
        Object wrapper = new Object();
        Object delegate = new Object();
        check(correlation.rememberRetrofitCall(wrapper, request), "outer Call wrapper");
        check(correlation.rememberRetrofitCall(delegate, request), "exact inner Call delegate");
        check(correlation.requestForRetrofitCall(wrapper) == request,
            "outer wrapper resolves same Request");
        check(correlation.requestForRetrofitCall(delegate) == request,
            "inner delegate resolves same Request");
        check(!request.responseCorrelationConflicted,
            "related exact delegate identities do not poison Request");
    }

    private static void retrofitExecutionScopeCapturesOkHttpCallAfterApiReturns()
            throws Exception {
        FileInfoCallResponseCorrelation correlation = new FileInfoCallResponseCorrelation();
        NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request request =
            request("901234");
        Object retrofitCall = new Object();
        Object rawCall = new Object();
        Object rawResponse = new Object();

        check(correlation.rememberRetrofitCall(retrofitCall,request),
            "proxy return stores exact Retrofit Call -> Request");
        check(correlation.currentApiRequest() == null,
            "original API invocation has already returned before Call execution");
        check(correlation.requestForRetrofitCall(retrofitCall) == request,
            "later Retrofit enqueue resolves the original Request by Call identity");

        // Models the short scope around Retrofit Call.enqueue/execute. OkHttpClient.newCall()
        // is created synchronously inside this execution scope, not during proxy creation.
        correlation.pushApiRequest(correlation.requestForRetrofitCall(retrofitCall));
        check(correlation.currentApiRequest() == request,
            "exact Request is scoped during later Retrofit execution");
        check(correlation.rememberCurrentOkHttpCall(rawCall),
            "OkHttp Call created during Retrofit execution is linked by exact identity");
        correlation.popApiRequest(request);
        check(correlation.currentApiRequest() == null,
            "execution scope is cleared before asynchronous response callback");

        AtomicReference<Throwable> failure = new AtomicReference<>();
        Thread callbackThread = new Thread(() -> {
            try {
                NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request exact =
                    correlation.requestForOkHttpCall(rawCall);
                check(exact == request, "async callback resolves exact Call Request");
                check(correlation.rememberResponse(rawResponse, exact),
                    "async callback links exact raw Response");
            } catch (Throwable error) { failure.set(error); }
        });
        callbackThread.start();
        callbackThread.join();
        check(failure.get() == null, "async response callback has no failure");
        check(correlation.requestForResponse(rawResponse) == request,
            "exact raw Response resolves original Request after thread boundary");
    }

    private static void exactObfuscatedRetrofitCallbackCrossThreadJoin()
            throws Exception {
        FileInfoCallResponseCorrelation correlation = new FileInfoCallResponseCorrelation();
        NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request request =
            request("773311");
        Object call = new Object();
        Object callback = new Object();
        Object response = new Object();
        check(correlation.rememberRetrofitCall(call, request),
            "exact FileInfo Retrofit Call recorded");
        check(correlation.rememberRetrofitCallback(callback, request),
            "obfuscated callback instance bound to original request");
        AtomicReference<Throwable> failure = new AtomicReference<>();
        Thread async = new Thread(() -> {
            try {
                check(correlation.requestForRetrofitCall(call) == request,
                    "same Retrofit Call identity survives async dispatch");
                NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request exact =
                    correlation.requestForRetrofitCallback(callback);
                check(exact == request, "callback identity survives without ThreadLocal");
                check(correlation.rememberResponse(response, exact),
                    "callback Response is associated without mutating body");
            } catch (Throwable error) { failure.set(error); }
        });
        async.start();
        async.join();
        check(failure.get() == null, "exact callback handoff has no failure");
        check(correlation.requestForResponse(response) == request,
            "original callback Response identity maps back to FileInfo request");
        check(correlation.requestForRetrofitCallback(new Object()) == null,
            "unrelated callback cannot borrow exact FileInfo request");

        NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request next =
            request("884422");
        check(!correlation.rememberRetrofitCallback(callback,next),
            "reused callback bound to a different request fails closed");
        check(correlation.requestForRetrofitCallback(callback) == null,
            "conflicted callback never resolves");
        check(request.responseCorrelationConflicted && next.responseCorrelationConflicted,
            "callback conflict invalidates both requests");
    }

    @SuppressWarnings("unchecked")
    private static void collectedWeakCallReferenceIsPruned() throws Exception {
        FileInfoCallResponseCorrelation correlation = new FileInfoCallResponseCorrelation();
        NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request request =
            request("890123");
        Object call = new Object();
        check(correlation.rememberOkHttpCall(call, request), "Call link recorded");

        Field linksField = FileInfoCallResponseCorrelation.class
            .getDeclaredField("okHttpCallLinks");
        linksField.setAccessible(true);
        ArrayList<Object> links = (ArrayList<Object>) linksField.get(correlation);
        Object link = links.get(0);
        Field callField = link.getClass().getDeclaredField("call");
        callField.setAccessible(true);
        ((WeakReference<?>) callField.get(link)).clear();

        check(correlation.requestForOkHttpCall(call) == null,
            "collected weak Call reference is unavailable");
        check(links.isEmpty(), "collected weak Call link is pruned");
    }

    public static void main(String[] args) throws Exception {
        exactCallResponseSurvivesThreadBoundary();
        transportLayersRemainSeparate();
        callAndResponseConflictsFailClosed();
        oneRequestMayHaveMultipleExactCallIdentities();
        retrofitExecutionScopeCapturesOkHttpCallAfterApiReturns();
        exactObfuscatedRetrofitCallbackCrossThreadJoin();
        collectedWeakCallReferenceIsPruned();
        System.out.println("A1_405_FILEINFO_CALL_RESPONSE_CORRELATION_TESTS_PASS");
    }
}
