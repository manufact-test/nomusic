package pro.celikom.a1exitwitness;

/** Pure-JDK security regression: public accounts cannot open admin TXT. */
public final class NativeDiagnosticAccessTest {
    private static int cases;
    private static void check(boolean value, String message) {
        cases++;
        if (!value) throw new AssertionError(message);
    }

    public static void main(String[] args) {
        check(!NativeDiagnosticAccess.allowed(0, "active", "unknown@example.com"),
            "missing authenticated user denied");
        check(!NativeDiagnosticAccess.allowed(9, "disabled", "unknown@example.com"),
            "disabled account denied");
        check(!NativeDiagnosticAccess.allowed(9, "active", null),
            "missing email denied");
        check(!NativeDiagnosticAccess.allowed(9, "active", "unknown@example.com"),
            "ordinary account denied even when active");
        check(!NativeDiagnosticAccess.allowed(9, "active", "not-an-email"),
            "invalid email denied");
        check(!NativeDiagnosticAccess.knownDigest(""),
            "empty digest denied");
        check(!NativeDiagnosticAccess.knownDigest("a".repeat(64)),
            "unlisted email hash denied");
        check(NativeDiagnosticAccess.knownDigest(
            "18e9af33bc55e691582e0495d6f9024611649a3342742ec7569cd565e28af572"),
            "first existing admin fingerprint retained");
        check(NativeDiagnosticAccess.knownDigest(
            "50bc7e488885f21b0af751f8e2ed3bc622d3bc097c6541817c9ef742cdf7777e"),
            "second existing admin fingerprint retained");
        System.out.println("PASS: " + cases + " two-admin fail-closed diagnostic policy checks");
    }
}
