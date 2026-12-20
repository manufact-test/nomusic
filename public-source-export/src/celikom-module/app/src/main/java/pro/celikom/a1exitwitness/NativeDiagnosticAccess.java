package pro.celikom.a1exitwitness;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Locale;

/**
 * Diagnostic export is not a consumer feature. Administrator email
 * fingerprints are private deployment configuration, never part of public code.
 * The caller MUST supply email, active status and user ID obtained from a
 * fresh authenticated /api/v1/auth/me response, never from local preferences.
 * An allowlisted email is NOT itself a session or playback entitlement.
 */
final class NativeDiagnosticAccess {
    // Optional, private build-time configuration. Empty means no local diagnostic
    // export allowlist, not a bypass of backend administrator authentication.
    private static final String[] ADMIN_EMAIL_SHA256 =
        BuildConfig.ADMIN_DIAGNOSTIC_EMAIL_SHA256.isEmpty()
            ? new String[0]
            : BuildConfig.ADMIN_DIAGNOSTIC_EMAIL_SHA256.split(",");

    private NativeDiagnosticAccess() {}

    static boolean allowed(long verifiedUserId, String status, String email) {
        if (verifiedUserId <= 0 || !"active".equals(status) || email == null
                || email.length() < 5 || email.length() > 254) return false;
        String normalized = email.trim().toLowerCase(Locale.ROOT);
        if (!normalized.matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+")) return false;
        try {
            byte[] fingerprint = MessageDigest.getInstance("SHA-256")
                .digest(normalized.getBytes(StandardCharsets.UTF_8));
            StringBuilder result = new StringBuilder(64);
            for (byte b : fingerprint) result.append(String.format(Locale.ROOT, "%02x", b & 255));
            return knownDigest(result.toString());
        } catch (Exception ignored) {
            return false;
        }
    }

    /** Package-private for synthetic policy regression; no owner emails here. */
    static boolean knownDigest(String hex) {
        if (hex == null || hex.length() != 64) return false;
        byte[] candidate = hex.getBytes(StandardCharsets.US_ASCII);
        boolean matched = false;
        for (String allowed : ADMIN_EMAIL_SHA256) {
            matched |= MessageDigest.isEqual(candidate,
                allowed.getBytes(StandardCharsets.US_ASCII));
        }
        return matched;
    }
}
