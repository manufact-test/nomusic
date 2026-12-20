package pro.celikom.a1exitwitness;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.function.LongSupplier;
import java.util.function.Supplier;

/**
 * Privacy-safe correlation for the owner-accepted FileInfo/Cipher playback path.
 * Only SHA-256 TrackId digests stay in memory; raw IDs never enter diagnostics.
 * Object joins fail closed whenever more than one recent candidate exists.
 */
final class FileInfoPlaybackCorrelation {
    static final int MAX_ENTRIES = 64;
    static final long TRACK_WINDOW_MS = 120_000L;
    static final long STAGE_WINDOW_MS = 30_000L;
    private static final int MAX_EVENT_TYPES = 24;

    static final class Binding {
        final String correlationId;
        final String status;
        Binding(String correlationId, String status) {
            this.correlationId = correlationId;
            this.status = status;
        }
    }

    private static final class Entry {
        final String digest;
        final String id;
        final long createdAt;
        long lastSeenAt;
        long patchedAt = -1L;
        long lastCipherAt = -1L;
        long lastCodecAt = -1L;
        long lastAudioAt = -1L;
        long sequence;
        long cipherInstances;
        long sessionCipherInstances;
        long cipherPassThroughCalls;
        long codecInstances;
        long sessionCodecInstances;
        long codecStarts;
        long audioTrackInstances;
        boolean closed;
        boolean sessionTouched;
        final LinkedHashMap<String,Integer> events = new LinkedHashMap<>();

        Entry(String digest, String id, long now) {
            this.digest = digest;
            this.id = id;
            this.createdAt = now;
            this.lastSeenAt = now;
        }
    }

    private static final class AudioBinding {
        final String id;
        boolean active;
        AudioBinding(String id) { this.id = id; }
    }

    private final LongSupplier clock;
    private final Supplier<String> idFactory;
    private final LinkedHashMap<String,Entry> byDigest = new LinkedHashMap<>();
    private final LinkedHashMap<String,Entry> byId = new LinkedHashMap<>();
    private final WeakHashMap<Object,String> cipherIds = new WeakHashMap<>();
    private final WeakHashMap<Object,String> codecIds = new WeakHashMap<>();
    private final WeakHashMap<Object,AudioBinding> audioIds = new WeakHashMap<>();
    private String lastAudioId;
    private long unboundTraceEvents;
    private long unboundBindingAttempts;
    private long unboundCipherInstances;
    private long unboundCipherPassThroughCalls;
    private final WeakHashMap<Object,Boolean> unboundCipherObjects = new WeakHashMap<>();
    private long ambiguousBindings;
    private long evictedEntries;

    FileInfoPlaybackCorrelation() {
        this(() -> System.nanoTime() / 1_000_000L,
            () -> UUID.randomUUID().toString().replace("-", "")
                .substring(0, 16).toUpperCase(Locale.ROOT));
    }

    FileInfoPlaybackCorrelation(LongSupplier clock, Supplier<String> idFactory) {
        if (clock == null || idFactory == null)
            throw new IllegalArgumentException("CORRELATION_DEPENDENCIES_REQUIRED");
        this.clock = clock;
        this.idFactory = idFactory;
    }

    synchronized void beginDiagnosticSession() {
        unboundTraceEvents = 0L;
        unboundBindingAttempts = 0L;
        unboundCipherInstances = 0L;
        unboundCipherPassThroughCalls = 0L;
        unboundCipherObjects.clear();
        ambiguousBindings = 0L;
        evictedEntries = 0L;
        for (Entry entry : byId.values()) {
            entry.sessionTouched = false;
            entry.sequence = 0L;
            entry.sessionCipherInstances = 0L;
            entry.cipherPassThroughCalls = 0L;
            entry.sessionCodecInstances = 0L;
            entry.codecStarts = 0L;
            entry.audioTrackInstances = 0L;
            entry.events.clear();
        }
    }

    synchronized Binding beginTrack(String trackId) {
        String digest = digest(trackId);
        if (digest == null) return new Binding(null, "INVALID_TRACK_ID");
        long now = clock.getAsLong();
        Entry current = byDigest.get(digest);
        if (current != null && !current.closed
                && recent(now, current.lastSeenAt, TRACK_WINDOW_MS)) {
            current.lastSeenAt = now;
            byDigest.remove(digest);
            byDigest.put(digest, current);
            byId.remove(current.id);
            byId.put(current.id, current);
            return new Binding(current.id, "REUSED");
        }
        String id = nextId();
        Entry created = new Entry(digest, id, now);
        byDigest.put(digest, created);
        byId.put(id, created);
        trim();
        return new Binding(id, "NEW");
    }

    synchronized String beginForTrack(String trackId) {
        return beginTrack(trackId).correlationId;
    }

    synchronized void markDtoPatched(String trackId) {
        String id = beginForTrack(trackId);
        Entry entry = byId.get(id);
        if (entry != null) {
            entry.patchedAt = clock.getAsLong();
            entry.lastSeenAt = entry.patchedAt;
            entry.sessionTouched = true;
        }
    }

    synchronized long recordEvent(String correlationId, String stage) {
        Entry entry = byId.get(correlationId);
        if (entry == null) {
            unboundTraceEvents++;
            return -1L;
        }
        entry.sessionTouched = true;
        String token = safeStage(stage);
        if (!entry.events.containsKey(token) && entry.events.size() >= MAX_EVENT_TYPES) {
            entry.events.put("OTHER_EVENTS",
                entry.events.getOrDefault("OTHER_EVENTS", 0) + 1);
        } else {
            entry.events.put(token, entry.events.getOrDefault(token, 0) + 1);
        }
        entry.lastSeenAt = clock.getAsLong();
        return ++entry.sequence;
    }

    synchronized long elapsedRealtimeMs() {
        return clock.getAsLong();
    }

    synchronized Binding bindCipher(Object cipher) {
        if (cipher == null) return unbound("NO_CIPHER");
        cipherIds.remove(cipher);
        Candidate candidate = uniqueCandidate(1, clock.getAsLong());
        if (candidate.entry == null) {
            if (candidate.ambiguous) ambiguousBindings++;
            return unbound(candidate.ambiguous ? "AMBIGUOUS_PATCHED_TRACKS"
                : "NO_RECENT_DTO_PATCH");
        }
        Entry entry = candidate.entry;
        cipherIds.put(cipher, entry.id);
        entry.cipherInstances++;
        entry.sessionCipherInstances++;
        entry.lastCipherAt = clock.getAsLong();
        entry.sessionTouched = true;
        return new Binding(entry.id, "UNIQUE_RECENT_PATCH");
    }

    synchronized Binding clearCipher(Object cipher) {
        if (cipher != null) cipherIds.remove(cipher);
        return new Binding(null, "CLEARED");
    }

    synchronized Binding noteCipherPassThrough(Object cipher) {
        String id = cipher == null ? null : cipherIds.get(cipher);
        Entry entry = byId.get(id);
        if (entry == null || entry.closed) {
            unboundCipherPassThroughCalls++;
            if (cipher != null && !unboundCipherObjects.containsKey(cipher)) {
                unboundCipherObjects.put(cipher, Boolean.TRUE);
                unboundCipherInstances++;
            }
            return new Binding(null, "UNBOUND_CIPHER_PASSTHROUGH");
        }
        entry.cipherPassThroughCalls++;
        entry.lastSeenAt = clock.getAsLong();
        entry.sessionTouched = true;
        return new Binding(id, entry.cipherPassThroughCalls == 1L ? "FIRST" : "REPEAT");
    }

    synchronized Binding bindCodec(Object codec) {
        if (codec == null) return unbound("NO_CODEC");
        String existing = codecIds.get(codec);
        Candidate candidate = uniqueCandidate(2, clock.getAsLong());
        if (candidate.entry == null) {
            codecIds.remove(codec);
            if (candidate.ambiguous) ambiguousBindings++;
            return unbound(candidate.ambiguous ? "AMBIGUOUS_CIPHER_TRACKS"
                : "NO_RECENT_CIPHER");
        }
        Entry entry = candidate.entry;
        entry.lastCodecAt = clock.getAsLong();
        entry.sessionTouched = true;
        if (entry.id.equals(existing)) return new Binding(entry.id, "ALREADY_BOUND");
        codecIds.put(codec, entry.id);
        entry.codecInstances++;
        entry.sessionCodecInstances++;
        return new Binding(entry.id, existing == null
            ? "UNIQUE_RECENT_CIPHER" : "REBOUND_TO_NEW_TRACK");
    }

    synchronized Binding codecStarted(Object codec) {
        String id = codec == null ? null : codecIds.get(codec);
        Entry entry = byId.get(id);
        if (entry == null || entry.closed) return unbound("CODEC_NOT_CORRELATED");
        entry.codecStarts++;
        entry.lastSeenAt = clock.getAsLong();
        entry.sessionTouched = true;
        return new Binding(id, "BOUND");
    }

    synchronized Binding codecEvent(Object codec, String action) {
        String id = codec == null ? null : codecIds.get(codec);
        Entry entry = byId.get(id);
        if (entry == null || entry.closed) return unbound("CODEC_NOT_CORRELATED");
        entry.lastSeenAt = clock.getAsLong();
        entry.sessionTouched = true;
        return new Binding(id, safeStage(action));
    }

    synchronized Binding bindAudioTrack(Object audioTrack) {
        if (audioTrack == null) return unbound("NO_AUDIOTRACK");
        AudioBinding existing = audioIds.get(audioTrack);
        Candidate candidate = uniqueCandidate(3, clock.getAsLong());
        if (candidate.entry == null) {
            audioIds.remove(audioTrack);
            if (candidate.ambiguous) ambiguousBindings++;
            return unbound(candidate.ambiguous ? "AMBIGUOUS_CODEC_TRACKS"
                : "NO_RECENT_CODEC");
        }
        Entry entry = candidate.entry;
        entry.lastAudioAt = clock.getAsLong();
        entry.sessionTouched = true;
        if (existing != null && entry.id.equals(existing.id))
            return new Binding(entry.id, "ALREADY_BOUND");
        audioIds.put(audioTrack, new AudioBinding(entry.id));
        entry.audioTrackInstances++;
        return new Binding(entry.id, existing == null
            ? "UNIQUE_RECENT_CODEC" : "REBOUND_TO_NEW_CODEC");
    }

    synchronized Binding audioTrackEvent(Object audioTrack, String action) {
        AudioBinding binding = audioTrack == null ? null : audioIds.get(audioTrack);
        if (binding == null) return unbound("AUDIOTRACK_NOT_CORRELATED");
        Entry entry = byId.get(binding.id);
        if (entry == null || entry.closed) return unbound("CORRELATION_EVICTED");
        long now = clock.getAsLong();
        entry.lastSeenAt = now;
        entry.lastAudioAt = now;
        entry.sessionTouched = true;
        if ("PLAY".equals(action)) {
            binding.active = true;
            lastAudioId = binding.id;
        } else if ("PAUSE".equals(action) || "STOP".equals(action)
                || "RELEASE".equals(action)) {
            binding.active = false;
            lastAudioId = binding.id;
            if ("STOP".equals(action) || "RELEASE".equals(action))
                entry.closed = true;
        }
        return new Binding(binding.id, "BOUND");
    }

    synchronized String currentAudioCorrelationId() {
        String active = null;
        for (AudioBinding binding : audioIds.values()) {
            if (!binding.active) continue;
            Entry activeEntry = byId.get(binding.id);
            if (activeEntry == null || activeEntry.closed) continue;
            if (active != null && !active.equals(binding.id)) return null;
            active = binding.id;
        }
        if (active != null) return active;
        Entry last = byId.get(lastAudioId);
        long now = clock.getAsLong();
        return last != null && !last.closed
            && recent(now, last.lastAudioAt, TRACK_WINDOW_MS) ? last.id : null;
    }

    synchronized void closeGeneration(String correlationId) {
        Entry entry = byId.get(correlationId);
        if (entry == null) return;
        entry.closed = true;
        entry.sessionTouched = true;
        for (AudioBinding binding : audioIds.values())
            if (correlationId.equals(binding.id)) binding.active = false;
    }

    synchronized String[] summaryLines() {
        List<String> lines = new ArrayList<>();
        lines.add("event=MAINLINE_CORRELATION_QUALITY;origin=SESSION_COUNTERS;error=UNBOUND_TRACE_EVENTS_"
            + unboundTraceEvents + "_UNBOUND_BINDING_ATTEMPTS_" + unboundBindingAttempts
            + "_UNBOUND_CIPHER_INSTANCES_" + unboundCipherInstances
            + "_UNBOUND_CIPHER_PASSTHROUGH_CALLS_" + unboundCipherPassThroughCalls
            + "_AMBIGUOUS_" + ambiguousBindings
            + "_EVICTED_" + evictedEntries + ";thread=OTHER");
        for (Entry entry : byId.values()) {
            if (!entry.sessionTouched) continue;
            StringBuilder counts = new StringBuilder();
            for (Map.Entry<String,Integer> item : entry.events.entrySet()) {
                if (counts.length() > 0) counts.append('_');
                counts.append(item.getKey()).append('_').append(item.getValue());
                if (counts.length() > 1400) break;
            }
            lines.add("event=MAINLINE_PLAYBACK_CORRELATION;origin=GEN_"
                + entry.id + ";error=PATCHED_" + (entry.patchedAt >= 0L ? "YES" : "NO")
                + "_CIPHER_INSTANCES_" + entry.sessionCipherInstances
                + "_CIPHER_PASSTHROUGH_" + entry.cipherPassThroughCalls
                + "_CODEC_INSTANCES_" + entry.sessionCodecInstances
                + "_CODEC_STARTS_" + entry.codecStarts
                + "_AUDIOTRACK_INSTANCES_" + entry.audioTrackInstances
                + "_CLOSED_" + (entry.closed ? "YES" : "NO")
                + (counts.length() == 0 ? "" : "_" + counts)
                + ";thread=OTHER");
        }
        return lines.toArray(new String[0]);
    }

    private Candidate uniqueCandidate(int kind, long now) {
        Entry found = null;
        int matches = 0;
        for (Entry entry : byId.values()) {
            if (entry.closed) continue;
            boolean eligible;
            if (kind == 1) eligible = recent(now, entry.patchedAt, STAGE_WINDOW_MS);
            else if (kind == 2) eligible = entry.cipherInstances > 0
                && recent(now, entry.lastCipherAt, STAGE_WINDOW_MS);
            else eligible = entry.codecInstances > 0
                && recent(now, entry.lastCodecAt, STAGE_WINDOW_MS);
            if (eligible) {
                found = entry;
                matches++;
                if (matches > 1) return new Candidate(null, true);
            }
        }
        return new Candidate(found, false);
    }

    private static final class Candidate {
        final Entry entry;
        final boolean ambiguous;
        Candidate(Entry entry, boolean ambiguous) {
            this.entry = entry;
            this.ambiguous = ambiguous;
        }
    }

    private Binding unbound(String status) {
        unboundBindingAttempts++;
        return new Binding(null, status);
    }

    private String nextId() {
        for (int attempt = 0; attempt < 8; attempt++) {
            String id = idFactory.get();
            if (id != null && id.matches("[A-F0-9]{16}") && !byId.containsKey(id))
                return id;
        }
        throw new IllegalStateException("CORRELATION_ID_GENERATION_FAILED");
    }

    private void trim() {
        while (byDigest.size() > MAX_ENTRIES) {
            String oldest = byDigest.keySet().iterator().next();
            Entry removed = byDigest.remove(oldest);
            if (removed != null) {
                byId.remove(removed.id);
                evictedEntries++;
            }
        }
        while (byId.size() > MAX_ENTRIES) {
            String oldestId = byId.keySet().iterator().next();
            Entry removed = byId.remove(oldestId);
            if (removed != null && byDigest.get(removed.digest) == removed)
                byDigest.remove(removed.digest);
            evictedEntries++;
        }
    }

    private static boolean recent(long now, long then, long window) {
        return then >= 0L && now >= then && now - then <= window;
    }

    private static String safeStage(String value) {
        if (value == null) return "UNKNOWN";
        String token = value.toUpperCase(Locale.ROOT).replaceAll("[^A-Z0-9_]", "_");
        if (token.length() > 48) token = token.substring(0, 48);
        return token.isEmpty() ? "UNKNOWN" : token;
    }

    private static String digest(String trackId) {
        if (trackId == null || !trackId.matches("[1-9][0-9]{0,23}")) return null;
        try {
            byte[] hash = MessageDigest.getInstance("SHA-256")
                .digest(trackId.getBytes(StandardCharsets.UTF_8));
            StringBuilder out = new StringBuilder(64);
            for (byte value : hash) out.append(String.format(Locale.ROOT,
                "%02X", value & 0xff));
            return out.toString();
        } catch (Exception unavailable) {
            return null;
        }
    }
}
