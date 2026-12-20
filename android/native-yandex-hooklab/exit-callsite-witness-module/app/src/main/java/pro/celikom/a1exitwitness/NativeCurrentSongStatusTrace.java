package pro.celikom.a1exitwitness;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Locale;
import java.util.LinkedHashMap;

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

    private static final int MAX_DEDUPLICATED_EVENT_KEYS = 256;
    private final byte[] processSalt;
    // Keep only a small process-local set of already-emitted semantic repeats.
    private final LinkedHashMap<String, Boolean> emittedEventKeys = new LinkedHashMap<>();

    NativeCurrentSongStatusTrace() {
        processSalt = new byte[16];
        new SecureRandom().nextBytes(processSalt);
    }

    NativeCurrentSongStatusTrace(byte[] saltForTest) {
        if (saltForTest == null || saltForTest.length < 16)
            throw new IllegalArgumentException("TRACE_SALT_REQUIRED");
        processSalt = saltForTest.clone();
    }

    /**
     * Suppress only known high-volume repeats. The key is based on revision,
     * owner epoch, callback generations and salted digests; raw IDs never enter it.
     * A changed Publisher digest remains a distinct snapshot/binding event.
     */
    synchronized boolean shouldEmit(Context context,String stage,String outcome,String reason) {
        if(context==null)return false;
        String revisionKey=context.revision+"|"+context.ownerEpoch+"|"
            +context.sessionDigest+"|"+context.mediaTrackDigest+"|"
            +context.metadataSequence+"|"+context.metadataCallbackSequence;
        String key=null;
        if("MEDIASESSION_SNAPSHOT".equals(stage)&&"PUBLISHED".equals(outcome)) {
            key="SNAPSHOT|"+revisionKey+"|"+context.publisherTrackDigest+"|"+safeCode(reason);
        } else if("FILEINFO_BIND".equals(stage)&&"NO_MATCH".equals(outcome)
                &&("NO_UNIQUE_CANDIDATE".equals(safeCode(reason))
                    ||"NO_UNIQUE_CURRENT_REVISION_CANDIDATE".equals(safeCode(reason)))) {
            // Callback repeats use correlationId=0 and collapse to one per revision.
            // A distinct captured request has its own nonzero sequence and is retained.
            key="FILEINFO_NO_MATCH|"+revisionKey+"|"+context.publisherTrackDigest+"|"+safeCode(reason)+"|"
                +(context.correlationId>0L?context.correlationId:0L)+"|"
                +(context.prefetchProven?"1":"0");
        } else if("PRESENCE_DECISION".equals(stage)&&"SKIPPED".equals(outcome)
                &&"NO_EXACT_PUBLISHER_TRACK_ID".equals(safeCode(reason))) {
            key="NO_PUBLISHER_ID|"+revisionKey;
        }
        if(key==null)return true;
        if(emittedEventKeys.containsKey(key))return false;
        emittedEventKeys.put(key,Boolean.TRUE);
        while(emittedEventKeys.size()>MAX_DEDUPLICATED_EVENT_KEYS) {
            String oldest=emittedEventKeys.keySet().iterator().next();
            emittedEventKeys.remove(oldest);
        }
        return true;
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
