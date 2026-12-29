package pro.celikom.a1exitwitness;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.text.Normalizer;
import java.util.LinkedHashSet;
import java.util.Locale;

final class NativeSuggestionReceiptScope {
    private static final String ACCOUNT_PREFIX = "celikom-suggest-receipt-account-v1|";
    private static final String SONG_FINGERPRINT_PREFIX = "celikom-suggest-receipt-song-v1|";
    private static final String RECEIPT_V2_PREFIX = "receipt_v2_";
    private static final String VERIFIED_SERIAL_SUFFIX = "_verified_serial";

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
                || "track_reviewed".equals(status);
    }

    static String songFingerprint(String title,String artist,long durationMs) {
        if (title == null || title.trim().isEmpty()
                || artist == null || artist.trim().isEmpty()) return null;
        // Album is intentionally excluded: the same track can appear in
        // different albums/compilations and must keep the same receipt.
        String canonical = SONG_FINGERPRINT_PREFIX
                + canonicalField(title) + "|"
                + canonicalField(artist) + "|"
                + Math.max(0L,durationMs);
        return digestUtf8(canonical);
    }

    /** Legacy v1 key, retained only for guarded migration of old ID-only receipts. */
    static String preferenceKeyForScope(String scope, String publisherId) {
        if (scope == null || !scope.matches("(?:account:)?[0-9a-f]{64}")
                || publisherId == null || !publisherId.matches("[1-9][0-9]{0,23}")) {
            return null;
        }
        return "receipt_" + digest(scope + "|" + publisherId);
    }

    /** Song-bound v2 key. A reused or stale Publisher ID cannot carry another song's receipt. */
    static String preferenceKeyForScope(
            String scope,String publisherId,String songFingerprint) {
        if (scope == null || !scope.matches("(?:account:)?[0-9a-f]{64}")
                || publisherId == null || !publisherId.matches("[1-9][0-9]{0,23}")
                || !isFingerprint(songFingerprint)) return null;
        return RECEIPT_V2_PREFIX + digestUtf8(
                scope + "|" + publisherId + "|" + songFingerprint);
    }

    static String read(
            Preferences preferences,
            String accountScope,
            String currentSessionScope,
            String[] rememberedLegacyScopes,
            String publisherId,
            String songFingerprint,
            boolean allowLegacyIdOnly) {
        if (preferences == null || !isFingerprint(songFingerprint)) return "";
        String stableKey = accountScope == null ? null
                : preferenceKeyForScope("account:" + accountScope,publisherId,songFingerprint);
        if (stableKey != null) {
            String stable = preferences.get(stableKey);
            if (isAcceptedStatus(stable)) return stable;
        }

        for (String legacyScope : legacyScopes(currentSessionScope,rememberedLegacyScopes)) {
            String legacyKey = preferenceKeyForScope(
                    legacyScope,publisherId,songFingerprint);
            String legacy = legacyKey == null ? null : preferences.get(legacyKey);
            if (!isAcceptedStatus(legacy)) continue;
            if (stableKey != null && preferences.put(stableKey,legacy)) {
                copyVerifiedSerial(preferences,legacyKey,stableKey);
                removeLegacyStable(preferences,accountScope,publisherId);
                removeLegacyV2(preferences,currentSessionScope,
                        rememberedLegacyScopes,publisherId,songFingerprint);
                removeLegacy(preferences,currentSessionScope,
                        rememberedLegacyScopes,publisherId);
            }
            return legacy;
        }

        // A1-576 stored only Publisher ID. Such a receipt is ambiguous when the
        // current ID came from a metadata/numeric fallback, so migrate it only
        // when the caller has the exact source-bound ID-A for this current song.
        if (!allowLegacyIdOnly) return "";
        String legacyStableKey = accountScope == null ? null
                : preferenceKeyForScope("account:" + accountScope,publisherId);
        if (legacyStableKey != null) {
            String stableLegacy = preferences.get(legacyStableKey);
            if (isAcceptedStatus(stableLegacy)) {
                if (stableKey != null && preferences.put(stableKey,stableLegacy)) {
                    copyVerifiedSerial(preferences,legacyStableKey,stableKey);
                    preferences.remove(legacyStableKey);
                    preferences.remove(serialKey(legacyStableKey));
                    removeLegacy(preferences,currentSessionScope,
                            rememberedLegacyScopes,publisherId);
                }
                return stableLegacy;
            }
        }
        for (String legacyScope : legacyScopes(currentSessionScope,rememberedLegacyScopes)) {
            String legacyKey = preferenceKeyForScope(legacyScope,publisherId);
            String legacy = legacyKey == null ? null : preferences.get(legacyKey);
            if (!isAcceptedStatus(legacy)) continue;
            if (stableKey != null && preferences.put(stableKey,legacy)) {
                copyVerifiedSerial(preferences,legacyKey,stableKey);
                removeLegacy(preferences,currentSessionScope,
                        rememberedLegacyScopes,publisherId);
            }
            return legacy;
        }
        return "";
    }

    /** Persist immediately under the authenticated account or provisional session scope. */
    static boolean remember(
            Preferences preferences,
            String accountScope,
            String currentSessionScope,
            String[] rememberedLegacyScopes,
            String publisherId,
            String songFingerprint,
            String status) {
        return remember(preferences,accountScope,currentSessionScope,rememberedLegacyScopes,
                publisherId,songFingerprint,status,0L);
    }

    /**
     * Persist the verified ID-B serial used by the accepted POST beside its receipt.
     * A later NONE/NONE GET may clear this receipt only when its serial is newer.
     */
    static boolean remember(
            Preferences preferences,
            String accountScope,
            String currentSessionScope,
            String[] rememberedLegacyScopes,
            String publisherId,
            String songFingerprint,
            String status,
            long verifiedSerial) {
        if (preferences == null || !isAcceptedStatus(status)
                || !isFingerprint(songFingerprint) || verifiedSerial < 0L) return false;
        String stableKey = accountScope == null ? null
                : preferenceKeyForScope("account:" + accountScope,publisherId,songFingerprint);
        if (stableKey != null && preferences.put(stableKey,status)) {
            boolean serialStored=preferences.put(serialKey(stableKey),Long.toString(verifiedSerial));
            if(!serialStored)preferences.put(serialKey(stableKey),Long.toString(Long.MAX_VALUE));
            removeLegacyStable(preferences,accountScope,publisherId);
            removeLegacyV2(preferences,currentSessionScope,
                    rememberedLegacyScopes,publisherId,songFingerprint);
            removeLegacy(preferences,currentSessionScope,
                    rememberedLegacyScopes,publisherId);
            return serialStored;
        }
        String provisionalKey = preferenceKeyForScope(
                currentSessionScope,publisherId,songFingerprint);
        if (provisionalKey != null && preferences.put(provisionalKey,status)) {
            boolean serialStored=preferences.put(serialKey(provisionalKey),Long.toString(verifiedSerial));
            if(!serialStored)preferences.put(serialKey(provisionalKey),Long.toString(Long.MAX_VALUE));
            removeLegacy(preferences,currentSessionScope,
                    rememberedLegacyScopes,publisherId);
            return serialStored;
        }
        return false;
    }

    /** Serial associated with the exact persisted receipt; old receipts have baseline zero. */
    static long verifiedSerial(
            Preferences preferences,
            String accountScope,
            String currentSessionScope,
            String[] rememberedLegacyScopes,
            String publisherId,
            String songFingerprint,
            boolean allowLegacyIdOnly) {
        if (preferences == null || !isFingerprint(songFingerprint)) return 0L;
        String stableKey = accountScope == null ? null
                : preferenceKeyForScope("account:" + accountScope,publisherId,songFingerprint);
        if (stableKey != null && isAcceptedStatus(preferences.get(stableKey)))
            return parseVerifiedSerial(preferences.get(serialKey(stableKey)));
        for (String legacyScope : legacyScopes(currentSessionScope,rememberedLegacyScopes)) {
            String legacyKey = preferenceKeyForScope(
                    legacyScope,publisherId,songFingerprint);
            if (legacyKey != null && isAcceptedStatus(preferences.get(legacyKey)))
                return parseVerifiedSerial(preferences.get(serialKey(legacyKey)));
        }
        if (!allowLegacyIdOnly) return 0L;
        String legacyStableKey = accountScope == null ? null
                : preferenceKeyForScope("account:" + accountScope,publisherId);
        if (legacyStableKey != null && isAcceptedStatus(preferences.get(legacyStableKey)))
            return parseVerifiedSerial(preferences.get(serialKey(legacyStableKey)));
        for (String legacyScope : legacyScopes(currentSessionScope,rememberedLegacyScopes)) {
            String legacyKey = preferenceKeyForScope(legacyScope,publisherId);
            if (legacyKey != null && isAcceptedStatus(preferences.get(legacyKey)))
                return parseVerifiedSerial(preferences.get(serialKey(legacyKey)));
        }
        return 0L;
    }

    private static String serialKey(String receiptKey) {
        return receiptKey + VERIFIED_SERIAL_SUFFIX;
    }

    private static long parseVerifiedSerial(String value) {
        if (value == null || value.isEmpty()) return 0L;
        try { return Math.max(0L,Long.parseLong(value)); }
        catch (NumberFormatException invalid) { return Long.MAX_VALUE; }
    }

    private static void copyVerifiedSerial(
            Preferences preferences,String fromReceiptKey,String toReceiptKey) {
        String serial=preferences.get(serialKey(fromReceiptKey));
        if (serial != null && !preferences.put(serialKey(toReceiptKey),serial))
            preferences.put(serialKey(toReceiptKey),Long.toString(Long.MAX_VALUE));
    }

    static void clear(
            Preferences preferences,
            String accountScope,
            String currentSessionScope,
            String[] rememberedLegacyScopes,
            String publisherId,
            String songFingerprint,
            boolean clearLegacyIdOnly) {
        if (preferences == null) return;
        String stableKey = accountScope == null || !isFingerprint(songFingerprint) ? null
                : preferenceKeyForScope("account:" + accountScope,publisherId,songFingerprint);
        if (stableKey != null) {
            preferences.remove(stableKey);
            preferences.remove(serialKey(stableKey));
        }
        if (isFingerprint(songFingerprint))
            removeLegacyV2(preferences,currentSessionScope,
                    rememberedLegacyScopes,publisherId,songFingerprint);
        if (clearLegacyIdOnly) {
            String legacyStableKey = accountScope == null ? null
                    : preferenceKeyForScope("account:" + accountScope,publisherId);
            if (legacyStableKey != null) {
                preferences.remove(legacyStableKey);
                preferences.remove(serialKey(legacyStableKey));
            }
            removeLegacy(preferences,currentSessionScope,
                    rememberedLegacyScopes,publisherId);
        }
    }

    private static String canonicalField(String value) {
        if (value == null) return "";
        return Normalizer.normalize(value,Normalizer.Form.NFC)
                .trim().replaceAll("\\s+"," ");
    }

    private static boolean isFingerprint(String value) {
        return value != null && value.matches("[0-9a-f]{64}");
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

    private static void removeLegacyStable(
            Preferences preferences,String accountScope,String publisherId) {
        if (accountScope == null) return;
        String key = preferenceKeyForScope("account:" + accountScope,publisherId);
        if (key != null) {
                preferences.remove(key);
                preferences.remove(serialKey(key));
            }
    }

    private static void removeLegacyV2(
            Preferences preferences,
            String currentSessionScope,
            String[] rememberedLegacyScopes,
            String publisherId,
            String songFingerprint) {
        for (String scope : legacyScopes(currentSessionScope,rememberedLegacyScopes)) {
            String key = preferenceKeyForScope(scope,publisherId,songFingerprint);
            if (key != null) {
                preferences.remove(key);
                preferences.remove(serialKey(key));
            }
        }
    }

    private static void removeLegacy(
            Preferences preferences,
            String currentSessionScope,
            String[] rememberedLegacyScopes,
            String publisherId) {
        for (String scope : legacyScopes(currentSessionScope,rememberedLegacyScopes)) {
            String key = preferenceKeyForScope(scope,publisherId);
            if (key != null) {
                preferences.remove(key);
                preferences.remove(serialKey(key));
            }
        }
    }

    private static String digest(String value) {
        return digestBytes(value,StandardCharsets.US_ASCII);
    }

    private static String digestUtf8(String value) {
        return digestBytes(value,StandardCharsets.UTF_8);
    }

    private static String digestBytes(String value,java.nio.charset.Charset charset) {
        try {
            byte[] bytes = MessageDigest.getInstance("SHA-256")
                    .digest(value.getBytes(charset));
            StringBuilder out = new StringBuilder(bytes.length * 2);
            for (byte b : bytes)
                out.append(String.format(Locale.ROOT,"%02x",b & 0xff));
            return out.toString();
        } catch (Exception e) {
            return null;
        }
    }
}
