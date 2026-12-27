package pro.celikom.a1exitwitness;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.LinkedHashSet;

final class NativeSuggestionReceiptScope {
    private static final String ACCOUNT_PREFIX = "celikom-suggest-receipt-account-v1|";

    interface Preferences {
        String get(String key);
        boolean put(String key, String status);
        boolean remove(String key);
    }

    private NativeSuggestionReceiptScope() {}

    static String fromUserId(long userId) {
        if (userId <= 0L) return null;
        return digest(ACCOUNT_PREFIX + userId);
    }

    static String fromSessionCiphertext(String encrypted) {
        if (encrypted == null || encrypted.isEmpty()) return null;
        return digest(encrypted);
    }

    static boolean isAcceptedStatus(String status) {
        return "track_request_submitted".equals(status)
                || "track_pending".equals(status)
                || "track_already_approved".equals(status);
    }

    static String preferenceKeyForScope(String scope, String publisherId) {
        if (scope == null || !scope.matches("(?:account:)?[0-9a-f]{64}")
                || publisherId == null || !publisherId.matches("[1-9][0-9]{0,23}")) {
            return null;
        }
        return "receipt_" + digest(scope + "|" + publisherId);
    }

    static String read(
            Preferences preferences,
            String accountScope,
            String currentSessionScope,
            String[] rememberedLegacyScopes,
            String publisherId) {
        if (preferences == null) return "";
        String stableKey = accountScope == null ? null
                : preferenceKeyForScope("account:" + accountScope, publisherId);
        if (stableKey != null) {
            String stable = preferences.get(stableKey);
            if (isAcceptedStatus(stable)) {
                removeLegacy(preferences, currentSessionScope,
                        rememberedLegacyScopes, publisherId);
                return stable;
            }
        }

        for (String legacyScope : legacyScopes(currentSessionScope, rememberedLegacyScopes)) {
            String legacyKey = preferenceKeyForScope(legacyScope, publisherId);
            String legacy = legacyKey == null ? null : preferences.get(legacyKey);
            if (!isAcceptedStatus(legacy)) continue;
            if (stableKey != null && preferences.put(stableKey, legacy)) {
                removeLegacy(preferences, currentSessionScope,
                        rememberedLegacyScopes, publisherId);
            }
            return legacy;
        }
        return "";
    }

    /**
     * Persist immediately. When auth/me has not hydrated the stable account ID yet,
     * use the current encrypted-session fingerprint as a provisional key. This
     * survives WebView/activity destruction and is migrated after account hydration.
     */
    static boolean remember(
            Preferences preferences,
            String accountScope,
            String currentSessionScope,
            String[] rememberedLegacyScopes,
            String publisherId,
            String status) {
        if (preferences == null || !isAcceptedStatus(status)) return false;
        String stableKey = accountScope == null ? null
                : preferenceKeyForScope("account:" + accountScope, publisherId);
        if (stableKey != null && preferences.put(stableKey, status)) {
            removeLegacy(preferences, currentSessionScope,
                    rememberedLegacyScopes, publisherId);
            return true;
        }
        String provisionalKey = preferenceKeyForScope(currentSessionScope, publisherId);
        return provisionalKey != null && preferences.put(provisionalKey, status);
    }

    static void clear(
            Preferences preferences,
            String accountScope,
            String currentSessionScope,
            String[] rememberedLegacyScopes,
            String publisherId) {
        if (preferences == null) return;
        String stableKey = accountScope == null ? null
                : preferenceKeyForScope("account:" + accountScope, publisherId);
        if (stableKey != null) preferences.remove(stableKey);
        removeLegacy(preferences, currentSessionScope,
                rememberedLegacyScopes, publisherId);
    }

    private static LinkedHashSet<String> legacyScopes(
            String currentSessionScope, String[] rememberedLegacyScopes) {
        LinkedHashSet<String> scopes = new LinkedHashSet<>();
        if (currentSessionScope != null
                && currentSessionScope.matches("[0-9a-f]{64}")) {
            scopes.add(currentSessionScope);
        }
        if (rememberedLegacyScopes != null) {
            for (String scope : rememberedLegacyScopes) {
                if (scope != null && scope.matches("[0-9a-f]{64}")) scopes.add(scope);
            }
        }
        return scopes;
    }

    private static void removeLegacy(
            Preferences preferences,
            String currentSessionScope,
            String[] rememberedLegacyScopes,
            String publisherId) {
        for (String scope : legacyScopes(currentSessionScope, rememberedLegacyScopes)) {
            String key = preferenceKeyForScope(scope, publisherId);
            if (key != null) preferences.remove(key);
        }
    }

    private static String digest(String value) {
        try {
            byte[] bytes = MessageDigest.getInstance("SHA-256")
                    .digest(value.getBytes(StandardCharsets.US_ASCII));
            StringBuilder out = new StringBuilder(bytes.length * 2);
            for (byte b : bytes) out.append(String.format(java.util.Locale.ROOT, "%02x", b & 0xff));
            return out.toString();
        } catch (Exception e) {
            return null;
        }
    }
}
