package pro.celikom.a1exitwitness;

import pro.celikom.yandex.nativehooklab.NativeGrantContract;
import java.util.concurrent.atomic.AtomicIntegerArray;
import java.net.URI;
import java.net.URISyntaxException;
import java.util.HashSet;
import java.util.Set;
import java.util.Map;

/**
 * OWNER-APPROVED LIMITED TRIAL ONLY: the original publisher's trackId and
 * exact same original Track/Album/source object lineage are the sole source
 * identities. Neither the CELIKOM server album/edition nor these synthetic
 * gate tags are evidence of a publisher album/edition. Never enable globally.
 */
final class NativeTrackIdBetaPolicy {
    private static final String RASKOL="42884423";
    private static final String LESHA_SVIK="39949113";
    // Issuer Yandex Music 10AGE & Ramil' — «Ау», owner confirmed in
    // October CELIKOM library: 144530503 (not album track 38436680).
    static final String RAMIL_AU="144530503";
    // "Как в 2010" — Татем / Ямыч Восточный Округ.
    // 132465315 is a candidate from the MTS music listing; it can authorize
    // nothing without the exact real publisher ID, signed approved/entitled
    // CELIKOM grant and exact original source lineage.
    static final String TATEM_2010="132465315";
    static boolean audiblePcmTrial(String id) {
        return RAMIL_AU.equals(id) || TATEM_2010.equals(id);
    }
    static boolean originalExoOnly(String id) {
        return TATEM_2010.equals(id);
    }
    static final String BETA_ALBUM="CELIKOM_BETA_ALBUM_UNVERIFIED";
    static final String BETA_EDITION="CELIKOM_BETA_EDITION_UNVERIFIED";
    /** Privacy-safe event counters; NEVER record IDs, signed URLs or tokens. */
    enum Step {
        ISSUER_PROXY_HOOK_REGISTERED, ISSUER_PROXY_CREATED, ISSUER_METHOD_SELECTED,
        ISSUER_HANDLER_INVOKE, ISSUER_TRACK_SCOPE_MISSING,
        ISSUER_HANDLER_ARGS_PRESENT, ISSUER_HANDLER_ARGS_MISSING,
        ISSUER_PROCESSING_EXCEPTION,
        ISSUER_VALUE_NULL, ISSUER_VALUE_NONNUMERIC,
        ISSUER_VALUE_TARGET_ALLOWLISTED, ISSUER_VALUE_KNOWN_OTHER_VERSION,
        ISSUER_VALUE_OTHER_NUMERIC, ISSUER_VALUE_SCOPE_PRESENT,
        ISSUER_VALUE_SCOPE_ABSENT,
        ISSUER_ASYNC_ID_OBSERVED, ISSUER_ASYNC_CREATOR_BOUND,
        ISSUER_ASYNC_CREATOR_STALE,
        ISSUER_TRACKID, ISSUER_CODEC_MP3_REQUESTED,
        ORIGINAL_CREATOR_KEY_CONFIRMED,
        EXACT_BETA_CREATOR, ORIGINAL_SETTER, OWNER_ENABLED,
        PREFETCH_STARTED, SIGNED_MPEG_READY, OWNER_RESOLVE_REQUEST,
        OWNER_RESOLVE_APPROVED, OWNER_RESOLVE_NOT_APPROVED,
        OWNER_RESOLVE_NOT_FOUND, OWNER_RESOLVE_NOT_APPROVED_FLAG,
        OWNER_RESOLVE_NOT_ENTITLED, OWNER_RESOLVE_UNSUPPORTED_MIME,
        OWNER_RESOLVE_MPEG, OWNER_RESOLVE_MP4, SIGNED_AUDIO_READY,
        OWNER_RESPONSE_INVALID, OWNER_SIGNED_GRANT_VALID,
        OWNER_AUDIO_RANGE_VALID, OWNER_AUDIO_RANGE_REJECTED,
        OWNER_PREFETCH_SUPERSEDED, OWNER_SOURCE_WINDOW_CLOSED,
        OWNER_OFFER_REJECTED, OWNER_NETWORK_OR_RESPONSE_ERROR,
        OWNER_RESOLVE_JSON_INVALID, OWNER_RESOLVE_TRANSPORT_ERROR,
        OWNER_RESOLVE_CONSTRUCTION_ERROR, OWNER_LEGACY_REQUEST_BOUND,
        FILEINFO_PREFETCH_CALLBACK_BOUND,
        FILEINFO_CREATOR_PREFETCH_DIRECT, FILEINFO_CREATOR_PREFETCH_REPLAYED,
        FILEINFO_CREATOR_PREFETCH_CALLBACK_MISSING, FILEINFO_CREATOR_PREFETCH_REPLAY_EMPTY,
        FILEINFO_REQUEST_PREFETCH_CALL, FILEINFO_PREFETCH_OWNER_MISSING,
        FILEINFO_PREFETCH_DISABLED, FILEINFO_PREFETCH_INVALID_ID,
        FILEINFO_PREFETCH_CACHE_HIT, FILEINFO_PREFETCH_PENDING_JOIN,
        FILEINFO_PREFETCH_START_REJECTED, FILEINFO_PREFETCH_STARTED,
        FILEINFO_PREFETCH_SUPERSEDED, FILEINFO_RESOLVE_NOT_FOUND,
        FILEINFO_RESOLVE_REJECTED, FILEINFO_RESOLVE_APPROVED,
        FILEINFO_GRANT_PARSE_REJECTED, FILEINFO_SIGNED_GRANT_REJECTED,
        FILEINFO_RANGE_REJECTED, FILEINFO_CACHE_COMPLETE_ACCEPTED,
        FILEINFO_CACHE_COMPLETE_REJECTED, FILEINFO_RESOLVE_ERROR,
        FILEINFO_RESPONSE_DISABLED, FILEINFO_RESPONSE_INVALID_ID,
        FILEINFO_RESPONSE_CACHE_HIT, FILEINFO_RESPONSE_PENDING_FOUND,
        FILEINFO_RESPONSE_WAIT_COMPLETED, FILEINFO_RESPONSE_WAIT_TIMEOUT,
        FILEINFO_RESPONSE_WAIT_INTERRUPTED, FILEINFO_RESPONSE_NO_PENDING,
        FILEINFO_RESPONSE_MAIN_THREAD_NO_WAIT, FILEINFO_RESPONSE_CACHE_HIT_AFTER_WAIT,
        FILEINFO_RESPONSE_CACHE_MISS, FILEINFO_RESPONSE_OWNER_CHANGED,
        FILEINFO_RESPONSE_GRANT_REJECTED,
        GRANT_ADMITTED, EXACT_PREPARE, DECISION_ALTERNATE,
        DATASOURCE_ARMED, AUDIO_OPEN, AUDIO_READ,
        CODEC_CONFIG_MPEG, CODEC_CONFIG_AAC, CODEC_CONFIG_OTHER_AUDIO,
        CODEC_AUDIO_START, PLATFORM_AUDIOTRACK_PLAY,
        SETTER_INVALIDATED, SETTER_CONFIRMED, SETTER_REJECTED, PREPARE_UNVERIFIED,
        ALT_OPEN_FAILURE, ALT_READ_FAILURE, ALT_CLOSE,
        LIVE_PERIOD_NO_READ_WITNESS, LIVE_PERIOD_EXACT,
        LIVE_PERIOD_OTHER_SAME_SOURCE, LIVE_PERIOD_SAME_OTHER_SOURCE,
        LIVE_PERIOD_OTHER_SOURCE_OTHER, LIVE_PERIOD_AMBIGUOUS,
        ALT_EOF, LATE_DIAG_WINDOW, LATE_DIAG_READ_NO_LINK,
        LATE_DIAG_READ_NOT_AUDIO, LATE_DIAG_READ_NOT_SAMPLE,
        LATE_DIAG_READ_PERIOD_UNVERIFIED, LATE_DIAG_READ_SOURCE_UNVERIFIED,
        LATE_DIAG_READ_SELECTED_UNVERIFIED, LATE_DIAG_READ_OBSERVER_MISSING,
        LATE_DIAG_READ_REFLECTION_FAILURE, LATE_DIAG_READ_EPOCH_CHANGED,
        LATE_DIAG_WITNESS_STARTED, LATE_DIAG_WITNESS_PRESTARTED,
        PREPARE_WAIT_SUPERSEDED
    }
    private static final AtomicIntegerArray counts=
        new AtomicIntegerArray(Step.values().length);
    private static final Object PROXY_SHAPE_LOCK = new Object();
    private static final java.util.ArrayList<String> proxyShapeDetails =
        new java.util.ArrayList<>();
    private static final int MAX_PROXY_SHAPE_DETAILS = 64;

    // Bounded ordered diagnostic of already existing, privacy-safe enum events.
    // No Track IDs, URLs, accounts, object hashes, payload or wall-clock time.
    // Adjacent repeated events are compressed; never write files on audio reads.
    private static final int MAX_ORDERED_RUNS=192;
    private static final java.util.ArrayDeque<TraceRun> orderedRuns=new java.util.ArrayDeque<>();
    private static long orderedSequence,orderedDropped;
    // A diagnostic-only epoch; no admission, grant or route can depend on it.
    private static volatile long lateDiagnosticEpoch;
    static long lateDiagnosticEpoch() { return lateDiagnosticEpoch; }
    private static boolean newDiagnosticPhase(Step step) {
        switch(step) {
            case DATASOURCE_ARMED: case AUDIO_OPEN: case ALT_CLOSE:
            case SETTER_INVALIDATED: case SETTER_CONFIRMED:
            case CODEC_CONFIG_AAC: case CODEC_CONFIG_MPEG:
            case CODEC_AUDIO_START: case PLATFORM_AUDIOTRACK_PLAY:
                return true;
            default:return false;
        }
    }
    private static final class TraceRun {
        final Step step;
        final long first;
        long repeats=1;
        TraceRun(Step step,long first){this.step=step;this.first=first;}
    }
    private static boolean ordered(Step step) {
        switch(step) {
            case SETTER_INVALIDATED: case SETTER_CONFIRMED: case SETTER_REJECTED:
            case OWNER_ENABLED: case ORIGINAL_SETTER: case PREFETCH_STARTED:
            case OWNER_RESOLVE_REQUEST: case OWNER_RESOLVE_APPROVED:
            case OWNER_RESOLVE_NOT_FOUND: case OWNER_RESOLVE_NOT_ENTITLED:
            case OWNER_NETWORK_OR_RESPONSE_ERROR: case OWNER_AUDIO_RANGE_VALID:
            case OWNER_AUDIO_RANGE_REJECTED:
            case FILEINFO_PREFETCH_CALLBACK_BOUND:
            case FILEINFO_CREATOR_PREFETCH_DIRECT:
            case FILEINFO_CREATOR_PREFETCH_REPLAYED:
            case FILEINFO_CREATOR_PREFETCH_CALLBACK_MISSING:
            case FILEINFO_CREATOR_PREFETCH_REPLAY_EMPTY:
            case FILEINFO_REQUEST_PREFETCH_CALL: case FILEINFO_PREFETCH_OWNER_MISSING:
            case FILEINFO_PREFETCH_DISABLED: case FILEINFO_PREFETCH_INVALID_ID:
            case FILEINFO_PREFETCH_CACHE_HIT: case FILEINFO_PREFETCH_PENDING_JOIN:
            case FILEINFO_PREFETCH_START_REJECTED: case FILEINFO_PREFETCH_STARTED:
            case FILEINFO_PREFETCH_SUPERSEDED: case FILEINFO_RESOLVE_NOT_FOUND:
            case FILEINFO_RESOLVE_REJECTED: case FILEINFO_RESOLVE_APPROVED:
            case FILEINFO_GRANT_PARSE_REJECTED: case FILEINFO_SIGNED_GRANT_REJECTED:
            case FILEINFO_RANGE_REJECTED: case FILEINFO_CACHE_COMPLETE_ACCEPTED:
            case FILEINFO_CACHE_COMPLETE_REJECTED: case FILEINFO_RESOLVE_ERROR:
            case FILEINFO_RESPONSE_DISABLED: case FILEINFO_RESPONSE_INVALID_ID:
            case FILEINFO_RESPONSE_CACHE_HIT: case FILEINFO_RESPONSE_PENDING_FOUND:
            case FILEINFO_RESPONSE_WAIT_COMPLETED: case FILEINFO_RESPONSE_WAIT_TIMEOUT:
            case FILEINFO_RESPONSE_WAIT_INTERRUPTED: case FILEINFO_RESPONSE_NO_PENDING:
            case FILEINFO_RESPONSE_MAIN_THREAD_NO_WAIT:
            case FILEINFO_RESPONSE_CACHE_HIT_AFTER_WAIT:
            case FILEINFO_RESPONSE_CACHE_MISS: case FILEINFO_RESPONSE_OWNER_CHANGED:
            case FILEINFO_RESPONSE_GRANT_REJECTED:
            case GRANT_ADMITTED: case EXACT_PREPARE:
            case PREPARE_UNVERIFIED: case DECISION_ALTERNATE: case DATASOURCE_ARMED:
            case AUDIO_OPEN: case AUDIO_READ: case ALT_OPEN_FAILURE:
            case ALT_READ_FAILURE: case ALT_CLOSE:
            case CODEC_CONFIG_AAC: case CODEC_CONFIG_MPEG: case CODEC_CONFIG_OTHER_AUDIO:
            case CODEC_AUDIO_START: case PLATFORM_AUDIOTRACK_PLAY:
            case LIVE_PERIOD_NO_READ_WITNESS: case LIVE_PERIOD_EXACT:
            case LIVE_PERIOD_OTHER_SAME_SOURCE: case LIVE_PERIOD_SAME_OTHER_SOURCE:
            case LIVE_PERIOD_OTHER_SOURCE_OTHER: case LIVE_PERIOD_AMBIGUOUS:
            case ALT_EOF: case LATE_DIAG_WINDOW: case LATE_DIAG_READ_NO_LINK:
            case LATE_DIAG_READ_NOT_AUDIO: case LATE_DIAG_READ_NOT_SAMPLE:
            case LATE_DIAG_READ_PERIOD_UNVERIFIED: case LATE_DIAG_READ_SOURCE_UNVERIFIED:
            case LATE_DIAG_READ_SELECTED_UNVERIFIED: case LATE_DIAG_READ_OBSERVER_MISSING:
            case LATE_DIAG_READ_REFLECTION_FAILURE: case LATE_DIAG_READ_EPOCH_CHANGED:
            case LATE_DIAG_WITNESS_STARTED: case LATE_DIAG_WITNESS_PRESTARTED:
            case PREPARE_WAIT_SUPERSEDED:
                return true;
            default:return false;
        }
    }
    static void mark(Step step) {
        if(step==null)return;
        counts.incrementAndGet(step.ordinal());
        if(!ordered(step))return;
        synchronized(orderedRuns) {
            if(step==Step.DATASOURCE_ARMED
                    || (lateDiagnosticEpoch>0 && newDiagnosticPhase(step))) lateDiagnosticEpoch++;
            long seq=++orderedSequence;
            TraceRun last=orderedRuns.peekLast();
            if(last!=null && last.step==step){last.repeats++;return;}
            if(orderedRuns.size()>=MAX_ORDERED_RUNS) {
                orderedDropped+=orderedRuns.removeFirst().repeats;
            }
            orderedRuns.addLast(new TraceRun(step,seq));
        }
    }
    static String[] orderedDiagnosticSummary() {
        synchronized(orderedRuns) {
            java.util.ArrayList<String> lines=new java.util.ArrayList<>();
            lines.add("event=AUDIO_ORDERED_TRACE;origin=DROPPED_EVENTS;error="+orderedDropped+";thread=OTHER");
            for(TraceRun run:orderedRuns) {
                lines.add("event=AUDIO_ORDERED_TRACE;origin="+run.step.name()
                    +";error=SEQ_"+run.first+"_COUNT_"+run.repeats+";thread=OTHER");
            }
            return lines.toArray(new String[0]);
        }
    }

    /**
     * Retain bounded, non-secret reflection metadata even when the proxy is
     * created before Application.onCreate opens the local diagnostic file.
     * Only class/interface/method/annotation metadata is accepted here.
     */
    static void recordProxyShape(String category, String detail) {
        if (category == null || detail == null) return;
        String safeCategory = safeShapeToken(category);
        String safeDetail = safeShapeToken(detail);
        synchronized (PROXY_SHAPE_LOCK) {
            if (proxyShapeDetails.size() >= MAX_PROXY_SHAPE_DETAILS) return;
            proxyShapeDetails.add(
                "event=AUDIO_ISSUER_PROXY_SHAPE;origin=" + safeCategory
                + ";error=" + safeDetail + ";thread=OTHER");
        }
    }

    static String[] proxyShapeSummary() {
        synchronized (PROXY_SHAPE_LOCK) {
            return proxyShapeDetails.toArray(new String[0]);
        }
    }

    private static String safeShapeToken(String value) {
        String clean = value.toUpperCase(java.util.Locale.ROOT)
            .replaceAll("[^A-Z0-9_.$#():<>]", "_");
        if (clean.length() > 96) clean = clean.substring(0, 96);
        return clean.isEmpty() ? "UNKNOWN" : clean;
    }
    static String replacementStatus() {
        if(counts.get(Step.AUDIO_READ.ordinal())>0)return "LEGACY_EXO_AUDIO_READ";
        if(counts.get(Step.DATASOURCE_ARMED.ordinal())>0)return "LEGACY_SOURCE_ARMED";
        return "LEGACY_EXO_ROUTE_NOT_USED";
    }
    static String[] diagnosticSummary() {
        Step[] steps=Step.values();
        String[] lines=new String[steps.length];
        for(int i=0;i<steps.length;i++) {
            int n=counts.get(i);
            String bucket=n==0?"NONE":n==1?"ONE":n<10?"FEW":"MANY";
            lines[i]="event=AUDIO_MAINLINE_1_LEGACY_COUNTERS;origin="+steps[i].name()
                +";error="+bucket+";thread=OTHER";
        }
        return lines;
    }
    private NativeTrackIdBetaPolicy(){}
    static boolean allows(String publisherTrackId) {
        return RASKOL.equals(publisherTrackId)
            || LESHA_SVIK.equals(publisherTrackId)
            || RAMIL_AU.equals(publisherTrackId)
            || TATEM_2010.equals(publisherTrackId);
    }

    /**
     * The deployed CELIKOM resolve v1 returns no approved/entitled booleans.
     * Its positive result is produced only by an approved, active catalogue
     * lookup AFTER the authenticated account/entitlement gate. A missing
     * boolean is acceptable only for THAT legacy shape, with a session-bound
     * signed audio ticket. Explicit false, partial schemas and test-token
     * responses without sid remain rejected. NativeGrantContract and the
     * actual server-verified audio Range still validate the ticket afterwards.
     */
    static boolean legacyAuthenticatedPositiveResolve(boolean found,
            boolean hasApproved,boolean hasEntitled,String relativeAudioUrl) {
        if(!found || hasApproved || hasEntitled || relativeAudioUrl==null
                || relativeAudioUrl.length()>1024)return false;
        try {
            URI u=new URI(relativeAudioUrl);
            if(u.isAbsolute() || u.getRawAuthority()!=null
                    || u.getRawFragment()!=null || u.getRawPath()==null
                    || !u.getRawPath().matches("/api/v1/audio/[1-9][0-9]{0,17}"))
                return false;
            String q=u.getRawQuery();
            if(q==null || q.length()>512)return false;
            String[] parts=q.split("&",-1);
            if(parts.length!=3)return false;
            Set<String> seen=new HashSet<>();
            for(String part:parts) {
                int eq=part.indexOf('=');
                if(eq<=0 || eq!=part.lastIndexOf('='))return false;
                String key=part.substring(0,eq),value=part.substring(eq+1);
                if(!seen.add(key))return false;
                switch(key) {
                    case "token":
                        if(!value.matches("[a-f0-9]{64}"))return false;
                        break;
                    case "expires":
                        if(!value.matches("[0-9]{9,12}"))return false;
                        break;
                    case "sid":
                        if(!value.matches("[1-9][0-9]{0,17}"))return false;
                        break;
                    default:return false;
                }
            }
            return seen.contains("token") && seen.contains("expires")
                && seen.contains("sid");
        } catch(URISyntaxException ignored) {return false;}
    }

    /**
     * Parse only the result of the authenticated, uncached, nonredirecting
     * CELIKOM resolve GET for this exact allowlisted track. Deployed v1
     * selects on service+track_id but does not echo track_id. For that
     * specific legacy schema the request scope is the catalogue identity,
     * NOT independent publisher identity or proof of audio access.
     * A present mismatched ID, a partial approval schema, and an unknown
     * legacy shape fail closed. The exact original source, session-bound
     * signature/expiry and actual Range validation remain mandatory.
     */
    static NativeGrantContract.Grant parseTrialResolve(
            String requestedTrackId,Map<String,?> fields,String allowedOrigin) {
        if(!allows(requestedTrackId) || fields==null
                || !Boolean.TRUE.equals(fields.get("found")))return null;
        Object rawUrl=fields.get("audio_url");
        if(!(rawUrl instanceof String))return null;
        String relative=(String)rawUrl;
        boolean legacy=legacyAuthenticatedPositiveResolve(true,
            fields.containsKey("approved"),fields.containsKey("entitled"),relative);
        if(!legacy && !(Boolean.TRUE.equals(fields.get("approved"))
                && Boolean.TRUE.equals(fields.get("entitled"))))return null;
        if(fields.containsKey("track_id")) {
            if(!requestedTrackId.equals(fields.get("track_id")))return null;
        } else {
            if(!legacy || fields.containsKey("album_id") || fields.containsKey("edition_id"))
                return null;
            Set<String> known=Set.of("found","replacement_id","audio_url",
                "duration_ms","mime_type","version","gain_db","gain_applied",
                "expires_at","cache_ttl_seconds");
            if(!known.containsAll(fields.keySet()))return null;
            // Exact deployed v1 response, not an arbitrary positive JSON.
            if(!Boolean.FALSE.equals(fields.get("gain_applied")))return null;
        }
        long duration=positiveInteger(fields.get("duration_ms"));
        long version=positiveInteger(fields.get("version"));
        long expiry=positiveInteger(fields.get("expires_at"));
        long replacement=positiveInteger(fields.get("replacement_id"));
        if(duration<=0 || version<=0 || expiry<=0 || expiry>Long.MAX_VALUE/1000L)
            return null;
        Object mime=fields.get("mime_type");
        if(!"audio/mpeg".equals(mime) && !"audio/mp4".equals(mime))return null;
        try {
            URI url=new URI(allowedOrigin).resolve(relative);
            if(legacy && (replacement<=0 ||
                    !("/api/v1/audio/"+replacement).equals(url.getRawPath())))
                return null;
            Object album=fields.get("album_id"),edition=fields.get("edition_id");
            // Only explicit metadata is carried; no album/edition synthesis.
            if(album!=null && !(album instanceof String)
                    || edition!=null && !(edition instanceof String))return null;
            return new NativeGrantContract.Grant(requestedTrackId,
                (String)album,(String)edition,duration,version,true,true,
                url.toString(),expiry*1000L,(String)mime);
        } catch(URISyntaxException | IllegalArgumentException | NullPointerException e) {
            return null;
        }
    }

    private static long positiveInteger(Object value) {
        if(!(value instanceof Integer) && !(value instanceof Long))return -1L;
        long number=((Number)value).longValue();
        return number>0?number:-1L;
    }

    /**
     * Validate issuer-approved CELIKOM audio against original publisher trackId
     * WITHOUT pretending the server provided original Album/Edition. The tags
     * are only a local, explicitly consented admission token for the allowlisted trial IDs.
     * The duration belongs to the signed server audio, NOT Yandex metadata.
     */
    static NativeGrantContract.Grant signedTrialGrant(
            String publisherTrackId,NativeGrantContract.Grant serverGrant,
            String allowedOrigin,long unixNowMs) {
        if(!allows(publisherTrackId) || serverGrant==null
                || !publisherTrackId.equals(serverGrant.trackId))return null;
        NativeGrantContract.Grant scoped=new NativeGrantContract.Grant(
            publisherTrackId,BETA_ALBUM,BETA_EDITION,
            serverGrant.durationMs,serverGrant.version,serverGrant.approved,
            serverGrant.entitled,serverGrant.audioUrl,
            serverGrant.expiresAtMs,serverGrant.mimeType);
        return NativeGrantContract.isAcceptable(
            scoped,publisherTrackId,BETA_ALBUM,BETA_EDITION,
            scoped.durationMs,allowedOrigin,unixNowMs)?scoped:null;
    }
}
