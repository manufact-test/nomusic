package pro.celikom.a1exitwitness;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.Arrays;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

import pro.celikom.yandex.nativehooklab.NativeGrantContract;

/**
 * FileInfo/Cipher replacement policy, separate from the retired Child/Factory
 * track allowlist. The exact numeric TrackId comes from the real FileInfo
 * request. A replacement is admitted only by a matching, fresh, signed
 * CELIKOM audio grant and a verified MP3 byte range.
 *
 * The local scope labels below are NOT Yandex AlbumId/editionId and must never
 * be used as publisher identity evidence.
 */
final class NativeFileInfoReplacementPolicy {
    private static final String LOCAL_SCOPE_ALBUM = "CELIKOM_FILEINFO_TRACK_ONLY";
    private static final String LOCAL_SCOPE_EDITION = "CELIKOM_SIGNED_AUDIO_GRANT";

    private NativeFileInfoReplacementPolicy() {}

    static boolean allowsTrackId(String trackId) {
        return NativeGrantContract.isExactTrackId(trackId);
    }

    /** Parse only the authenticated CELIKOM resolve response for this exact request TrackId. */
    static NativeGrantContract.Grant parseResolve(
            String requestedTrackId, Map<String, ?> fields, String allowedOrigin) {
        if (!allowsTrackId(requestedTrackId) || fields == null
                || !Boolean.TRUE.equals(fields.get("found"))) return null;
        Object rawUrl = fields.get("audio_url");
        if (!(rawUrl instanceof String)) return null;
        String relative = (String) rawUrl;
        boolean legacy = NativeTrackIdBetaPolicy.legacyAuthenticatedPositiveResolve(
            true, fields.containsKey("approved"), fields.containsKey("entitled"), relative);
        if (!legacy && !(Boolean.TRUE.equals(fields.get("approved"))
                && Boolean.TRUE.equals(fields.get("entitled")))) return null;

        if (fields.containsKey("track_id")) {
            if (!requestedTrackId.equals(fields.get("track_id"))) return null;
        } else {
            if (!legacy || fields.containsKey("album_id") || fields.containsKey("edition_id"))
                return null;
            Set<String> known = new HashSet<>(Arrays.asList(
                "found", "replacement_id", "audio_url", "duration_ms", "mime_type",
                "version", "gain_db", "gain_applied", "expires_at", "cache_ttl_seconds"));
            if (!known.containsAll(fields.keySet())
                    || !Boolean.FALSE.equals(fields.get("gain_applied"))) return null;
        }

        long duration = positiveInteger(fields.get("duration_ms"));
        long version = positiveInteger(fields.get("version"));
        long expiry = positiveInteger(fields.get("expires_at"));
        long replacement = positiveInteger(fields.get("replacement_id"));
        if (duration <= 0 || version <= 0 || expiry <= 0
                || expiry > Long.MAX_VALUE / 1000L || replacement <= 0) return null;
        Object mime = fields.get("mime_type");
        // The FileInfo patcher writes codec=mp3 and the Cipher marker is only
        // valid for a plaintext MP3 stream. Never relabel an MP4 response.
        if (!"audio/mpeg".equals(mime)) return null;

        try {
            URI url = new URI(allowedOrigin).resolve(relative);
            if (legacy && !("/api/v1/audio/" + replacement).equals(url.getRawPath()))
                return null;
            Object album = fields.get("album_id");
            Object edition = fields.get("edition_id");
            if (album != null && !(album instanceof String)
                    || edition != null && !(edition instanceof String)) return null;
            return new NativeGrantContract.Grant(
                requestedTrackId, (String) album, (String) edition,
                duration, version, true, true, url.toString(), expiry * 1000L,
                (String) mime);
        } catch (URISyntaxException | IllegalArgumentException | NullPointerException invalid) {
            return null;
        }
    }

    /** Bind the signed server ticket to the exact original FileInfo request ID. */
    static NativeGrantContract.Grant signedGrant(
            String trackId, NativeGrantContract.Grant serverGrant,
            String allowedOrigin, long nowMs) {
        if (!allowsTrackId(trackId) || serverGrant == null
                || !trackId.equals(serverGrant.trackId)
                || !"audio/mpeg".equals(serverGrant.mimeType)) return null;
        NativeGrantContract.Grant scoped = new NativeGrantContract.Grant(
            trackId, LOCAL_SCOPE_ALBUM, LOCAL_SCOPE_EDITION,
            serverGrant.durationMs, serverGrant.version, serverGrant.approved,
            serverGrant.entitled, serverGrant.audioUrl, serverGrant.expiresAtMs,
            serverGrant.mimeType);
        return NativeGrantContract.isAcceptable(
            scoped, trackId, LOCAL_SCOPE_ALBUM, LOCAL_SCOPE_EDITION,
            scoped.durationMs, allowedOrigin, nowMs) ? scoped : null;
    }

    private static long positiveInteger(Object value) {
        if (!(value instanceof Integer) && !(value instanceof Long)) return -1L;
        long number = ((Number) value).longValue();
        return number > 0 ? number : -1L;
    }
}
