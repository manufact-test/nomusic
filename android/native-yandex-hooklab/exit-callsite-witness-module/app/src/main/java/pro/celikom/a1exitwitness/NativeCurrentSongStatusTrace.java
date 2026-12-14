package pro.celikom.a1exitwitness;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Locale;

/** Process-local, privacy-safe trace records for current-song status latency. */
final class NativeCurrentSongStatusTrace {
    static final int MAX_EVENT_CHARS = 512;

    static final class Context {
        final long correlationId, revision, ownerEpoch, stateSequence;
        final long metadataSequence, callbackSequence, metadataCallbackSequence;
        final long startedAtElapsedMs;
        final String sessionDigest, mediaTrackDigest, publisherTrackDigest;
        final boolean prefetchProven;

        Context(long correlationId, long revision, long ownerEpoch, long stateSequence,
                long metadataSequence, long callbackSequence, long metadataCallbackSequence,
                String sessionDigest, String mediaTrackDigest, String publisherTrackDigest,
                boolean prefetchProven, long startedAtElapsedMs) {
            this.correlationId = Math.max(0L, correlationId);
            this.revision = revision;
            this.ownerEpoch = ownerEpoch;
            this.stateSequence = stateSequence;
            this.metadataSequence = metadataSequence;
            this.callbackSequence = callbackSequence;
            this.metadataCallbackSequence = metadataCallbackSequence;
            this.sessionDigest = safeDigest(sessionDigest);
            this.mediaTrackDigest = safeDigest(mediaTrackDigest);
            this.publisherTrackDigest = safeDigest(publisherTrackDigest);
            this.prefetchProven = prefetchProven;
            this.startedAtElapsedMs = Math.max(0L, startedAtElapsedMs);
        }
    }

    private final byte[] processSalt;

    NativeCurrentSongStatusTrace() {
        processSalt = new byte[16];
        new SecureRandom().nextBytes(processSalt);
    }

    NativeCurrentSongStatusTrace(byte[] saltForTest) {
        if (saltForTest == null || saltForTest.length < 16)
            throw new IllegalArgumentException("TRACE_SALT_REQUIRED");
        processSalt = saltForTest.clone();
    }

    String digest(String namespace, String value) {
        if (value == null || value.isEmpty()) return "NONE";
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            digest.update(processSalt);
            digest.update((byte) 0);
            digest.update(safeCode(namespace).getBytes(StandardCharsets.UTF_8));
            digest.update((byte) 0);
            digest.update(value.getBytes(StandardCharsets.UTF_8));
            byte[] result = digest.digest();
            StringBuilder out = new StringBuilder(16);
            for (int i = 0; i < 8; i++)
                out.append(String.format(Locale.ROOT, "%02x", result[i] & 255));
            return out.toString();
        } catch (Exception unavailable) {
            return "NONE";
        }
    }

    String sessionDigest(Object session) {
        return session == null ? "NONE"
            : digest("MEDIA_SESSION", Integer.toHexString(System.identityHashCode(session)));
    }

    Context context(long correlationId, long revision, long ownerEpoch, long stateSequence,
            long metadataSequence, long callbackSequence, long metadataCallbackSequence,
            Object session, String mediaTrackId, String publisherTrackId,
            boolean prefetchProven, long startedAtElapsedMs) {
        return new Context(correlationId, revision, ownerEpoch, stateSequence,
            metadataSequence, callbackSequence, metadataCallbackSequence,
            sessionDigest(session),
            digest("MEDIA_TRACK", mediaTrackId),
            digest("PUBLISHER_TRACK", publisherTrackId),
            prefetchProven, startedAtElapsedMs);
    }

    String format(Context context, String stage, String outcome, long elapsedMs,
            long durationMs, String reason, String thread) {
        if (context == null) return "";
        String line = "event=CELIKOM_SONG_STATUS_TRACE"
            + ";corr=" + context.correlationId
            + ";stage=" + safeCode(stage)
            + ";outcome=" + safeCode(outcome)
            + ";elapsed_ms=" + Math.max(0L, elapsedMs)
            + ";started_ms=" + context.startedAtElapsedMs
            + ";duration_ms=" + durationMs
            + ";revision=" + context.revision
            + ";owner_epoch=" + context.ownerEpoch
            + ";state_seq=" + context.stateSequence
            + ";metadata_seq=" + context.metadataSequence
            + ";callback_seq=" + context.callbackSequence
            + ";metadata_callback_seq=" + context.metadataCallbackSequence
            + ";session_digest=" + context.sessionDigest
            + ";media_digest=" + context.mediaTrackDigest
            + ";publisher_digest=" + context.publisherTrackDigest
            + ";prefetch_proven=" + (context.prefetchProven ? "1" : "0")
            + ";reason=" + safeCode(reason)
            + ";thread=" + safeCode(thread);
        return line.length() <= MAX_EVENT_CHARS ? line : "";
    }

    private static String safeCode(String value) {
        if (value == null) return "NONE";
        String upper = value.toUpperCase(Locale.ROOT);
        return upper.matches("[A-Z0-9_]{1,40}") ? upper : "OTHER";
    }

    private static String safeDigest(String value) {
        return value != null && value.matches("[0-9a-f]{16}") ? value : "NONE";
    }
}
