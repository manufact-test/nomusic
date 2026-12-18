package pro.celikom.a1exitwitness;

public final class A1417FileInfoDeliveryAuditTest {
    private static final class Dto {
        final String codec;
        Dto(String codec) { this.codec = codec; }
    }
    private static final class Response {
        final Object body;
        Response(Object body) { this.body = body; }
    }
    private static final class Envelope {
        final Object result;
        Envelope(Object result) { this.result = result; }
    }
    private static final class Continuation {
        void resumeWith(Object ignored) {}
    }
    private static void same(String expected, String actual) {
        if (!expected.equals(actual))
            throw new AssertionError(expected + " != " + actual);
    }
    public static void main(String[] args) {
        Dto patched = new Dto("mp3");
        Dto copy = new Dto("mp3");
        Continuation continuation = new Continuation();
        A1417FileInfoDeliveryAudit.rememberPatchedBody(patched);
        same("EXACT_PATCHED_BODY_IN_RESPONSE",
            A1417FileInfoDeliveryAudit.constructorDelivery(new Response(patched)));
        same("PATCHED_BODY_NOT_FOUND_IN_RESPONSE",
            A1417FileInfoDeliveryAudit.constructorDelivery(new Response(copy)));
        same("EXACT_PATCHED_BODY_DISPATCHED",
            A1417FileInfoDeliveryAudit.continuationDelivery(
                new Envelope(new Response(patched))));
        same("NO_EXACT_PATCHED_BODY_DISPATCHED",
            A1417FileInfoDeliveryAudit.continuationDelivery(
                new Envelope(new Response(copy))));
        A1417FileInfoDeliveryAudit.rememberFileInfoContinuation(continuation);
        if (!A1417FileInfoDeliveryAudit.takeFileInfoContinuation(continuation))
            throw new AssertionError("continuation identity lost");
        if (A1417FileInfoDeliveryAudit.takeFileInfoContinuation(continuation))
            throw new AssertionError("continuation emitted twice");
        if (A1417FileInfoDeliveryAudit.takeFileInfoContinuation(new Continuation()))
            throw new AssertionError("unrelated continuation admitted");
        same("CONTINUATION_VALUE_NULL",
            A1417FileInfoDeliveryAudit.continuationDelivery(null));
        System.out.println("A1_417_READ_ONLY_DELIVERY_IDENTITY_PASS");
    }
}
