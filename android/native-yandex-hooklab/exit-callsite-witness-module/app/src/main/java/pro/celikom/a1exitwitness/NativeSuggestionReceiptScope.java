package pro.celikom.a1exitwitness;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

final class NativeSuggestionReceiptScope {
    private static final String ACCOUNT_PREFIX = "celikom-suggest-receipt-account-v1|";

    private NativeSuggestionReceiptScope() {}

    static String fromUserId(long userId) {
        if (userId <= 0L) return null;
        return digest(ACCOUNT_PREFIX + userId);
    }

    static String fromSessionCiphertext(String encrypted) {
        if (encrypted == null || encrypted.isEmpty()) return null;
        return digest(encrypted);
    }

    private static String digest(String value) {
        try {
            byte[] bytes = MessageDigest.getInstance("SHA-256")
                    .digest(value.getBytes(StandardCharsets.UTF_8));
            StringBuilder out = new StringBuilder(bytes.length * 2);
            for (byte b : bytes) out.append(String.format(java.util.Locale.ROOT, "%02x", b & 0xff));
            return out.toString();
        } catch (Exception e) {
            return null;
        }
    }
}
