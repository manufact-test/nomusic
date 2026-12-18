package pro.celikom.a1exitwitness;

import java.lang.ref.WeakReference;
import java.util.ArrayList;

/**
 * Exact in-process Call -> Response correlation.
 * Each transport layer has its own Call namespace; no URL, ID, time or ordering joins.
 */
final class FileInfoCallResponseCorrelation {
    private static final int MAX_LINKS = 64;

    private static final class CallLink {
        final WeakReference<Object> call;
        final WeakReference<NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request> request;
        boolean conflicted;
        CallLink(Object call,
                 NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request request) {
            this.call = new WeakReference<>(call);
            this.request = new WeakReference<>(request);
        }
    }

    private static final class ResponseLink {
        final WeakReference<Object> response;
        final WeakReference<NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request> request;
        boolean conflicted;
        ResponseLink(Object response,
                     NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request request) {
            this.response = new WeakReference<>(response);
            this.request = new WeakReference<>(request);
        }
    }

    private final ThreadLocal<ArrayList<NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request>>
        apiRequestStack = new ThreadLocal<>();
    private final ArrayList<CallLink> okHttpCallLinks = new ArrayList<>();
    private final ArrayList<CallLink> retrofitCallLinks = new ArrayList<>();
    // Original Retrofit Callback is an obfuscated interface in the pinned app.
    // Keep an independent exact weak receiver reference across async dispatch.
    private final ArrayList<CallLink> retrofitCallbackLinks = new ArrayList<>();
    private final ArrayList<ResponseLink> responseLinks = new ArrayList<>();

    synchronized boolean rememberOkHttpCall(Object call,
            NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request request) {
        return rememberCall(okHttpCallLinks, call, request);
    }

    /** Short-lived scope around the exact Retrofit Call execution that creates OkHttp Call. */
    synchronized void pushApiRequest(
            NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request request) {
        if (request == null) return;
        ArrayList<NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request> stack =
            apiRequestStack.get();
        if (stack == null) {
            stack = new ArrayList<>();
            apiRequestStack.set(stack);
        }
        stack.add(request);
    }

    synchronized void popApiRequest(
            NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request request) {
        ArrayList<NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request> stack =
            apiRequestStack.get();
        if (stack == null || request == null) return;
        for (int i = stack.size() - 1; i >= 0; i--) {
            if (stack.get(i) == request) {
                stack.remove(i);
                break;
            }
        }
        if (stack.isEmpty()) apiRequestStack.remove();
    }

    synchronized NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request
            currentApiRequest() {
        ArrayList<NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request> stack =
            apiRequestStack.get();
        return stack == null || stack.isEmpty() ? null : stack.get(stack.size() - 1);
    }

    synchronized boolean rememberCurrentOkHttpCall(Object call) {
        NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request request =
            currentApiRequest();
        return request != null && rememberCall(okHttpCallLinks, call, request);
    }

    synchronized boolean rememberRetrofitCall(Object call,
            NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request request) {
        return rememberCall(retrofitCallLinks, call, request);
    }

    synchronized NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request
            requestForOkHttpCall(Object call) {
        return requestForCall(okHttpCallLinks, call);
    }

    synchronized NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request
            requestForRetrofitCall(Object call) {
        return requestForCall(retrofitCallLinks, call);
    }

    synchronized boolean rememberRetrofitCallback(Object callback,
            NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request request) {
        return rememberCall(retrofitCallbackLinks, callback, request);
    }

    synchronized NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request
            requestForRetrofitCallback(Object callback) {
        return requestForCall(retrofitCallbackLinks, callback);
    }

    synchronized boolean rememberResponse(Object response,
            NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request request) {
        if (response == null || request == null || request.responseCorrelationConflicted)
            return false;
        prune();
        for (ResponseLink link : responseLinks) {
            if (link.response.get() != response) continue;
            NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request previous =
                link.request.get();
            if (previous == request && !link.conflicted) return true;
            link.conflicted = true;
            markConflicted(previous);
            markConflicted(request);
            return false;
        }
        if (responseLinks.size() >= MAX_LINKS) responseLinks.remove(0);
        responseLinks.add(new ResponseLink(response, request));
        return true;
    }

    synchronized NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request
            requestForResponse(Object response) {
        if (response == null) return null;
        prune();
        NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request selected = null;
        for (ResponseLink link : responseLinks) {
            if (link.response.get() != response) continue;
            NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request request =
                link.request.get();
            if (link.conflicted || request == null || request.responseCorrelationConflicted)
                return null;
            if (selected != null && selected != request) {
                markConflicted(selected);
                markConflicted(request);
                return null;
            }
            selected = request;
        }
        return selected;
    }

    synchronized void markRequestConflicted(
            NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request request) {
        markConflicted(request);
    }

    private boolean rememberCall(ArrayList<CallLink> links, Object call,
            NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request request) {
        if (call == null || request == null || request.responseCorrelationConflicted)
            return false;
        prune();
        for (CallLink link : links) {
            Object existingCall = link.call.get();
            NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request existingRequest =
                link.request.get();
            if (existingCall == call) {
                if (existingRequest == request && !link.conflicted) return true;
                link.conflicted = true;
                markConflicted(existingRequest);
                markConflicted(request);
                return false;
            }
        }
        if (links.size() >= MAX_LINKS) links.remove(0);
        links.add(new CallLink(call, request));
        return true;
    }

    private NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request
            requestForCall(ArrayList<CallLink> links, Object call) {
        if (call == null) return null;
        prune();
        NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request selected = null;
        for (CallLink link : links) {
            if (link.call.get() != call) continue;
            NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request request =
                link.request.get();
            if (link.conflicted || request == null || request.responseCorrelationConflicted)
                return null;
            if (selected != null && selected != request) {
                markConflicted(selected);
                markConflicted(request);
                return null;
            }
            selected = request;
        }
        return selected;
    }

    private void prune() {
        for (int i = okHttpCallLinks.size() - 1; i >= 0; i--) {
            CallLink link = okHttpCallLinks.get(i);
            if (link.call.get() == null || link.request.get() == null)
                okHttpCallLinks.remove(i);
        }
        for (int i = retrofitCallLinks.size() - 1; i >= 0; i--) {
            CallLink link = retrofitCallLinks.get(i);
            if (link.call.get() == null || link.request.get() == null)
                retrofitCallLinks.remove(i);
        }
        for (int i = retrofitCallbackLinks.size() - 1; i >= 0; i--) {
            CallLink link = retrofitCallbackLinks.get(i);
            if (link.call.get() == null || link.request.get() == null)
                retrofitCallbackLinks.remove(i);
        }
        for (int i = responseLinks.size() - 1; i >= 0; i--) {
            ResponseLink link = responseLinks.get(i);
            if (link.response.get() == null || link.request.get() == null)
                responseLinks.remove(i);
        }
    }

    private static void markConflicted(
            NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request request) {
        if (request != null) request.responseCorrelationConflicted = true;
    }
}
