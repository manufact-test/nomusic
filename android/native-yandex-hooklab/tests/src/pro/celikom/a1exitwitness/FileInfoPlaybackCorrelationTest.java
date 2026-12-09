package pro.celikom.a1exitwitness;

import java.util.Locale;
import java.util.concurrent.atomic.AtomicInteger;

public final class FileInfoPlaybackCorrelationTest {
    private static void check(boolean value, String label) {
        if (!value) throw new AssertionError(label);
    }

    public static void main(String[] args) {
        long[] now = {1000L};
        AtomicInteger ids = new AtomicInteger();
        FileInfoPlaybackCorrelation trace = new FileInfoPlaybackCorrelation(
            () -> now[0],
            () -> String.format(Locale.ROOT, "%016X", ids.incrementAndGet()));
        trace.beginDiagnosticSession();

        FileInfoPlaybackCorrelation.Binding firstBinding = trace.beginTrack("144530503");
        String first = firstBinding.correlationId;
        check(first != null && first.length() == 16 && "NEW".equals(firstBinding.status),
            "NEW_RANDOM_GENERATION");
        check(!first.contains("144530503"), "NO_RAW_TRACK_ID_IN_GENERATION");
        check("REUSED".equals(trace.beginTrack("144530503").status),
            "SAME_TRACK_REUSES_GENERATION");
        trace.recordEvent(first, "FILEINFO_REQUEST");
        trace.markDtoPatched("144530503");

        Object cipher = new Object();
        FileInfoPlaybackCorrelation.Binding cipherBinding = trace.bindCipher(cipher);
        check(first.equals(cipherBinding.correlationId)
            && "UNIQUE_RECENT_PATCH".equals(cipherBinding.status),
            "CIPHER_BINDS_TO_UNIQUE_PATCH");
        check("FIRST".equals(trace.noteCipherPassThrough(cipher).status),
            "FIRST_CIPHER_PASSTHROUGH");
        check("REPEAT".equals(trace.noteCipherPassThrough(cipher).status),
            "REPEATED_CIPHER_PASSTHROUGH_COUNTED");

        Object codec = new Object();
        FileInfoPlaybackCorrelation.Binding codecBinding = trace.bindCodec(codec);
        check(first.equals(codecBinding.correlationId), "CODEC_BINDS_TO_CIPHER");
        check(first.equals(trace.codecStarted(codec).correlationId),
            "CODEC_START_RETAINS_CORRELATION");
        check(first.equals(trace.codecEvent(codec, "FLUSH").correlationId),
            "CODEC_FLUSH_RETAINS_CORRELATION");

        Object audioTrack = new Object();
        check(first.equals(trace.bindAudioTrack(audioTrack).correlationId),
            "AUDIOTRACK_BINDS_TO_CODEC");
        check(first.equals(trace.audioTrackEvent(audioTrack, "PLAY").correlationId),
            "AUDIOTRACK_PLAY_CORRELATED");
        check(first.equals(trace.currentAudioCorrelationId()),
            "CURRENT_AUDIO_CORRELATION");
        trace.audioTrackEvent(audioTrack, "PAUSE");
        check(first.equals(trace.currentAudioCorrelationId()),
            "PAUSED_TRACK_REMAINS_CONTROL_CONTEXT");
        trace.closeGeneration(first);
        FileInfoPlaybackCorrelation.Binding secondBinding = trace.beginTrack("202");
        String second = secondBinding.correlationId;
        trace.markDtoPatched("202");
        Object cipher2 = new Object();
        check(second.equals(trace.bindCipher(cipher2).correlationId),
            "NEXT_TRACK_CIPHER_BINDS");
        check("REBOUND_TO_NEW_TRACK".equals(trace.bindCodec(codec).status)
            && second.equals(trace.codecStarted(codec).correlationId),
            "REUSED_CODEC_REBINDS_TO_NEW_TRACK");
        check("REBOUND_TO_NEW_CODEC".equals(trace.bindAudioTrack(audioTrack).status)
            && second.equals(trace.audioTrackEvent(audioTrack,"PLAY").correlationId),
            "REUSED_AUDIOTRACK_REBINDS_TO_NEW_TRACK");
        trace.audioTrackEvent(audioTrack,"RELEASE");
        check(trace.currentAudioCorrelationId() == null,
            "RELEASE_CLOSES_AUDIO_GENERATION");
        FileInfoPlaybackCorrelation.Binding replay = trace.beginTrack("144530503");
        check(!first.equals(replay.correlationId) && "NEW".equals(replay.status),
            "CLOSED_TRACK_GETS_NEW_GENERATION");

        long[] ambiguousNow = {2000L};
        AtomicInteger ambiguousIds = new AtomicInteger();
        FileInfoPlaybackCorrelation ambiguous = new FileInfoPlaybackCorrelation(
            () -> ambiguousNow[0],
            () -> String.format(Locale.ROOT, "%016X", ambiguousIds.incrementAndGet()));
        ambiguous.markDtoPatched("101");
        ambiguous.markDtoPatched("202");
        FileInfoPlaybackCorrelation.Binding ambiguousCipher =
            ambiguous.bindCipher(new Object());
        check(ambiguousCipher.correlationId == null
            && "AMBIGUOUS_PATCHED_TRACKS".equals(ambiguousCipher.status),
            "AMBIGUOUS_TRACKS_ARE_NOT_GUESSED");

        long[] expiryNow = {3000L};
        FileInfoPlaybackCorrelation expiry = new FileInfoPlaybackCorrelation(
            () -> expiryNow[0],
            () -> "ABCDEF0123456789");
        expiry.markDtoPatched("303");
        expiryNow[0] += FileInfoPlaybackCorrelation.STAGE_WINDOW_MS + 1L;
        FileInfoPlaybackCorrelation.Binding expired = expiry.bindCipher(new Object());
        check(expired.correlationId == null
            && "NO_RECENT_DTO_PATCH".equals(expired.status),
            "STALE_PATCH_IS_NOT_CORRELATED");

        String[] summary = trace.summaryLines();
        String joined = String.join("\n", summary);
        check(joined.contains(first), "SUMMARY_HAS_CORRELATION_ID");
        check(!joined.contains("144530503"), "SUMMARY_HAS_NO_RAW_TRACK_ID");
        check(!joined.contains("https://"), "SUMMARY_HAS_NO_URL");

        long[] sessionNow = {4000L};
        AtomicInteger sessionIds = new AtomicInteger();
        FileInfoPlaybackCorrelation session = new FileInfoPlaybackCorrelation(
            () -> sessionNow[0],
            () -> String.format(Locale.ROOT, "%016X", sessionIds.incrementAndGet()));
        session.beginDiagnosticSession();
        String sessionTrack = session.beginTrack("404").correlationId;
        session.markDtoPatched("404");
        Object activeCipher = new Object();
        session.bindCipher(activeCipher);
        session.noteCipherPassThrough(activeCipher);
        session.beginDiagnosticSession();
        check(sessionTrack.equals(session.noteCipherPassThrough(activeCipher).correlationId),
            "SESSION_RESET_PRESERVES_ACTIVE_CIPHER_BINDING");
        Object sessionCodec = new Object();
        check(sessionTrack.equals(session.bindCodec(sessionCodec).correlationId),
            "SESSION_RESET_PRESERVES_ACTIVE_CODEC_BINDING");
        Object sessionAudioTrack = new Object();
        check(sessionTrack.equals(session.bindAudioTrack(sessionAudioTrack).correlationId),
            "SESSION_RESET_PRESERVES_ACTIVE_CODEC_LINEAGE");
        Object unboundCipher = new Object();
        session.noteCipherPassThrough(unboundCipher);
        session.noteCipherPassThrough(unboundCipher);
        session.noteCipherPassThrough(unboundCipher);
        session.recordEvent(null, "PLAYER_CONTROL");
        String[] sessionSummary = session.summaryLines();
        String sessionQuality = sessionSummary[0];
        String sessionJoined = String.join("\n", sessionSummary);
        check(sessionQuality.contains("UNBOUND_TRACE_EVENTS_1"),
            "SESSION_UNBOUND_TRACE_EVENTS_COUNTED");
        check(sessionQuality.contains("UNBOUND_BINDING_ATTEMPTS_0"),
            "SESSION_BINDING_ATTEMPTS_SEPARATE");
        check(sessionQuality.contains("UNBOUND_CIPHER_INSTANCES_1"),
            "UNBOUND_CIPHER_OBJECTS_DEDUPLICATED");
        check(sessionQuality.contains("UNBOUND_CIPHER_PASSTHROUGH_CALLS_3"),
            "UNBOUND_CIPHER_TRANSFORMS_COUNTED_SEPARATELY");
        check(sessionJoined.contains(sessionTrack), "SESSION_SUMMARY_HAS_ACTIVE_TRACK");
        check(sessionJoined.contains("CIPHER_PASSTHROUGH_1"),
            "SESSION_ENTRY_COUNTERS_RESET_WITHOUT_LOSING_BINDING");
        check(sessionJoined.contains("CODEC_INSTANCES_1"),
            "SESSION_CODEC_COUNT_RESTARTS_WITHOUT_BREAKING_BINDING");
        check(sessionJoined.contains("AUDIOTRACK_INSTANCES_1"),
            "SESSION_AUDIOTRACK_COUNT_RESTARTS_WITHOUT_BREAKING_BINDING");
        System.out.println("MAINLINE_FILEINFO_PLAYBACK_CORRELATION_PASS");
    }
}
