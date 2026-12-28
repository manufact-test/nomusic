package pro.celikom.a1exitwitness;

import java.util.Map;
import java.util.Objects;
import java.util.function.LongSupplier;

/**
 * One account/song-scoped view of the existing contribution API v2.
 * Only a proven current ID-B may be queried. No action eligibility is exposed.
 */
final class NativeTrackContributionPresence {
    interface Provider {
        void query(
                String idb,
                long revision,
                long ownerEpoch,
                String accountScope,
                Reply reply);
    }

    interface Reply {
        void done(Map<String, Object> data, String error);
    }

    static final class View {
        final boolean available;
        final boolean refreshing;
        final String requestStatus;
        final String audioStatus;
        final long revision;
        final long ownerEpoch;
        final String accountScope;
        final long verifiedSerial;

        View(
                boolean available,
                boolean refreshing,
                String requestStatus,
                String audioStatus,
                long revision,
                long ownerEpoch,
                String accountScope) {
            this(available,refreshing,requestStatus,audioStatus,
                revision,ownerEpoch,accountScope,0L);
        }

        View(boolean available,boolean refreshing,String requestStatus,
                String audioStatus,long revision,long ownerEpoch,
                String accountScope,long verifiedSerial) {
            this.verifiedSerial=verifiedSerial;
            this.available = available;
            this.refreshing = refreshing;
            this.requestStatus = requestStatus;
            this.audioStatus = audioStatus;
            this.revision = revision;
            this.ownerEpoch = ownerEpoch;
            this.accountScope = accountScope;
        }

        static View unknown(long revision, long ownerEpoch, String scope) {
            return new View(false, false, "unknown", "unknown",
                    revision, ownerEpoch, scope);
        }

        View withRefreshing(boolean value) {
            return new View(available, value, requestStatus, audioStatus,
                    revision, ownerEpoch, accountScope,verifiedSerial);
        }

        String suggestionLabel() {
            if (!available) return "";
            if ("pending".equals(requestStatus)) return "Песня уже предложена";
            if ("reviewed".equals(requestStatus)) return "Предложение рассмотрено";
            return "";
        }

        String uploadLabel() {
            if (!available) return "";
            if ("pending".equals(audioStatus)) return "Версия на проверке";
            if ("approved".equals(audioStatus)) return "Версия доступна";
            return "";
        }

        String notificationLabel() {
            String suggestion = suggestionLabel();
            String upload = uploadLabel();
            if (suggestion.isEmpty()) return upload;
            if (upload.isEmpty()) return suggestion;
            return suggestion + " · " + upload;
        }
    }

    /** A real, successful exact-ID-B server response; UI retention never grants POST. */
    static final class VerifiedGet {
        final String trackIdB,accountScope,requestStatus,audioStatus;
        final long revision,ownerEpoch,verifiedSerial,verifiedAtElapsedMs;
        VerifiedGet(String id,String scope,String request,String audio,
                long revision,long epoch,long serial,long at) {
            trackIdB=id;accountScope=scope;requestStatus=request;audioStatus=audio;
            this.revision=revision;ownerEpoch=epoch;verifiedSerial=serial;
            verifiedAtElapsedMs=at;
        }
    }

    private static final long SUGGEST_GET_MAX_AGE_MS=60_000L;
    private static final long FRESH_MS = 15_000L;
    private static final long REQUEST_TIMEOUT_MS = 20_000L;

    private static final class Parsed {
        final String requestStatus;
        final String audioStatus;

        Parsed(String requestStatus, String audioStatus) {
            this.requestStatus = requestStatus;
            this.audioStatus = audioStatus;
        }
    }

    private final Provider provider;
    private final Runnable changed;
    private final LongSupplier clock;

    private String trackId;
    private String accountScope;
    private long revision = -1L;
    private long ownerEpoch = -1L;
    private long generation;
    private long requestSequence;
    private long verifiedResponseSerial;
    private VerifiedGet lastVerifiedGet;
    private long lastAttemptAt;
    private boolean refreshing;
    private View view = View.unknown(-1L, -1L, null);

    NativeTrackContributionPresence(
            Provider provider,
            Runnable changed,
            LongSupplier clock) {
        if (provider == null || clock == null) {
            throw new IllegalArgumentException("provider/clock");
        }
        this.provider = provider;
        this.changed = changed;
        this.clock = clock;
    }

    /**
     * A null ID-B is a real UNKNOWN identity for this current song, not a
     * request key. It invalidates prior status but retains the song/account
     * fence so repeated unresolved reads do not churn the generation.
     */
    boolean observe(
            String idb,
            long nextRevision,
            long nextOwnerEpoch,
            String nextAccountScope,
            boolean signedIn) {
        boolean validSession = signedIn
                && nextRevision >= 0L
                && nextOwnerEpoch >= 0L
                && nextAccountScope != null
                && !nextAccountScope.isEmpty();
        String acceptedId = validSession && isExactId(idb) ? idb : null;
        String acceptedScope = validSession ? nextAccountScope : null;
        long acceptedRevision = validSession ? nextRevision : -1L;
        long acceptedOwnerEpoch = validSession ? nextOwnerEpoch : -1L;

        synchronized (this) {
            boolean same = Objects.equals(trackId, acceptedId)
                    && Objects.equals(accountScope, acceptedScope)
                    && revision == acceptedRevision
                    && ownerEpoch == acceptedOwnerEpoch;
            if (same) return false;

            generation++;
            requestSequence++;
            lastVerifiedGet=null;
            trackId = acceptedId;
            accountScope = acceptedScope;
            revision = acceptedRevision;
            ownerEpoch = acceptedOwnerEpoch;
            lastAttemptAt = 0L;
            refreshing = false;
            view = View.unknown(revision, ownerEpoch, accountScope);
        }
        notifyChanged();
        return true;
    }

    /**
     * Called only after the source-first coordinator proves that the same
     * formerly VERIFIED original source tuple is still current. A temporary
     * absence of the MediaSession publisher join must not erase a verified
     * request/audio status. The existing identity fence remains unchanged.
     */
    boolean retainTemporaryProofGap(
            String verifiedSourceId,long nextRevision,long nextOwnerEpoch,
            String nextAccountScope) {
        synchronized (this) {
            return isExactId(verifiedSourceId)
                    && Objects.equals(trackId,verifiedSourceId)
                    && Objects.equals(accountScope,nextAccountScope)
                    && nextRevision==revision
                    && nextOwnerEpoch==ownerEpoch;
        }
    }

    /**
     * A1-583: rebind an already verified server view after a MediaSession
     * revision bump ONLY when the caller has independently confirmed the
     * identical live original source and ID-B. Old GET generations are fenced
     * out; this does not authorize submission.
     */
    boolean reassociateVerifiedSameSource(
            String verifiedId,long nextRevision,long nextOwnerEpoch,
            String nextAccountScope) {
        synchronized(this) {
            if(!isExactId(verifiedId)||!verifiedId.equals(trackId)
                    ||!Objects.equals(nextAccountScope,accountScope)
                    ||nextOwnerEpoch!=ownerEpoch||nextRevision<0L
                    ||!view.available)return false;
            if(revision==nextRevision)return false;
            revision=nextRevision;
            generation++;
            requestSequence++;
            lastVerifiedGet=null; // Status may be shown, but not reused for new POST.
            refreshing=false;
            lastAttemptAt=0L;
            view=new View(true,false,view.requestStatus,view.audioStatus,
                nextRevision,nextOwnerEpoch,nextAccountScope,view.verifiedSerial);
        }
        notifyChanged();
        return true;
    }

    /**
     * A lost HTTP callback must not leave the UI in an eternal "checking"
     * state. Fence any late response without treating timeout as server NONE.
     * The next automatic retry stays behind the normal backoff.
     */
    private boolean expireTimedOutRequest(long nowElapsedMs) {
        synchronized(this) {
            if(!refreshing || nowElapsedMs-lastAttemptAt<REQUEST_TIMEOUT_MS)
                return false;
            requestSequence++;
            refreshing=false;
            lastVerifiedGet=null;
            lastAttemptAt=nowElapsedMs;
            view=view.withRefreshing(false);
        }
        notifyChanged();
        return true;
    }

    boolean refresh(long nowElapsedMs) {
        expireTimedOutRequest(nowElapsedMs);
        final String id;
        final String scope;
        final long expectedRevision;
        final long expectedOwnerEpoch;
        final long expectedGeneration;
        final long expectedRequestSequence;

        synchronized (this) {
            if (trackId == null || accountScope == null || refreshing) return false;
            id = trackId;
            scope = accountScope;
            expectedRevision = revision;
            expectedOwnerEpoch = ownerEpoch;
            expectedGeneration = generation;
            expectedRequestSequence = ++requestSequence;
            lastAttemptAt = nowElapsedMs;
            refreshing = true;
            view = view.withRefreshing(true);
        }
        notifyChanged();

        try {
            provider.query(id, expectedRevision, expectedOwnerEpoch, scope,
                    (data, error) -> finish(
                        id,
                        scope,
                        expectedRevision,
                        expectedOwnerEpoch,
                        expectedGeneration,
                        expectedRequestSequence,
                        data,
                        error));
        } catch (RuntimeException error) {
            finish(id, scope, expectedRevision, expectedOwnerEpoch,
                    expectedGeneration, expectedRequestSequence, null, "request_failed");
        }
        return true;
    }

    boolean refreshIfStale(long nowElapsedMs) {
        if(expireTimedOutRequest(nowElapsedMs))return false;
        synchronized (this) {
            if (trackId == null || refreshing
                    || nowElapsedMs - lastAttemptAt < FRESH_MS) {
                return false;
            }
        }
        return refresh(nowElapsedMs);
    }

    /**
     * A successful POST invalidates every older GET and hides its old result.
     * The caller then refreshes only through the currently proven ID-B.
     */
    void invalidatePending() {
        synchronized (this) {
            requestSequence++;
            refreshing = false;
            lastVerifiedGet=null;
            lastAttemptAt = 0L;
            view = View.unknown(revision, ownerEpoch, accountScope);
        }
        notifyChanged();
    }

    synchronized View viewFor(
            long expectedRevision,
            long expectedOwnerEpoch,
            String expectedAccountScope) {
        if (trackId == null
                || revision != expectedRevision
                || ownerEpoch != expectedOwnerEpoch
                || !Objects.equals(accountScope, expectedAccountScope)) {
            return View.unknown(expectedRevision, expectedOwnerEpoch, expectedAccountScope);
        }
        return view;
    }

    synchronized VerifiedGet verifiedNoneForSubmit(long expectedRevision,
            long expectedEpoch,String expectedScope,long expectedSerial,long now) {
        VerifiedGet get=lastVerifiedGet;
        if(get==null||expectedSerial<=0L||refreshing||!view.available
                ||get.verifiedSerial!=expectedSerial
                ||view.verifiedSerial!=expectedSerial
                ||!Objects.equals(trackId,get.trackIdB)
                ||get.revision!=revision||get.ownerEpoch!=ownerEpoch
                ||revision!=expectedRevision||ownerEpoch!=expectedEpoch
                ||!Objects.equals(get.accountScope,accountScope)
                ||!Objects.equals(accountScope,expectedScope)
                ||!"none".equals(get.requestStatus)
                ||!"none".equals(get.audioStatus)
                ||now<get.verifiedAtElapsedMs
                ||now-get.verifiedAtElapsedMs>SUGGEST_GET_MAX_AGE_MS)return null;
        return get;
    }

    /**
     * Upload uses the very same successful live Source ID-B GET as Suggest.
     * A pending/reviewed song request still permits a first audio version:
     * only an actual pending/approved audio version blocks a new upload.
     * Never infer NONE from the upload button or a retained UI label.
     */
    synchronized VerifiedGet verifiedUploadForSubmit(long expectedRevision,
            long expectedEpoch,String expectedScope,long now) {
        VerifiedGet get=lastVerifiedGet;
        if(get==null||refreshing||!view.available
                ||get.verifiedSerial<=0L||view.verifiedSerial!=get.verifiedSerial
                ||!Objects.equals(trackId,get.trackIdB)
                ||get.revision!=revision||get.ownerEpoch!=ownerEpoch
                ||revision!=expectedRevision||ownerEpoch!=expectedEpoch
                ||!Objects.equals(get.accountScope,accountScope)
                ||!Objects.equals(accountScope,expectedScope)
                ||!"none".equals(get.audioStatus)
                ||now<get.verifiedAtElapsedMs
                ||now-get.verifiedAtElapsedMs>SUGGEST_GET_MAX_AGE_MS)return null;
        return get;
    }

    void clear() {
        synchronized (this) {
            generation++;
            requestSequence++;
            lastVerifiedGet=null;
            trackId = null;
            accountScope = null;
            revision = -1L;
            ownerEpoch = -1L;
            lastAttemptAt = 0L;
            refreshing = false;
            view = View.unknown(-1L, -1L, null);
        }
        notifyChanged();
    }

    private void finish(
            String id,
            String scope,
            long expectedRevision,
            long expectedOwnerEpoch,
            long expectedGeneration,
            long expectedRequestSequence,
            Map<String, Object> data,
            String error) {
        synchronized (this) {
            if (expectedGeneration != generation
                    || expectedRequestSequence != requestSequence
                    || !Objects.equals(id, trackId)
                    || !Objects.equals(scope, accountScope)
                    || expectedRevision != revision
                    || expectedOwnerEpoch != ownerEpoch) {
                return;
            }

            refreshing = false;
            Parsed parsed = error == null || error.isEmpty() ? parse(data) : null;
            if (parsed == null) {
                lastVerifiedGet=null; // Display may survive a network error, POST may not.
                // A retriable network/VPN error is not server NONE. Retain the
                // last VERIFIED value for this same exact identity; a genuine
                // switch/logout already invalidates it via generation fences.
                // Invalid server payloads still fail closed.
                if (data == null && error != null && !error.isEmpty() && view.available)
                    view = view.withRefreshing(false);
                else view = View.unknown(revision, ownerEpoch, accountScope);
            } else {
                lastAttemptAt = clock.getAsLong();
                view = new View(true, false, parsed.requestStatus, parsed.audioStatus,
                        revision, ownerEpoch, accountScope,++verifiedResponseSerial);
                lastVerifiedGet=new VerifiedGet(id,scope,parsed.requestStatus,
                        parsed.audioStatus,revision,ownerEpoch,view.verifiedSerial,lastAttemptAt);
            }
        }
        notifyChanged();
    }

    private void notifyChanged() {
        if (changed != null) {
            try {
                changed.run();
            } catch (RuntimeException ignored) {
                // A presentation listener must not affect status ownership.
            }
        }
    }

    private static Parsed parse(Map<String, Object> data) {
        if (data == null) return null;

        Object audioValue = data.get("status");
        if (!(audioValue instanceof String)) return null;
        String audio = ((String) audioValue).trim();
        if (!"none".equals(audio)
                && !"pending".equals(audio)
                && !"approved".equals(audio)) {
            return null;
        }

        Object requestValue = data.get("request_status");
        if (!(requestValue instanceof String)) return null;
        String request = ((String) requestValue).trim();
        if (!"none".equals(request)
                && !"pending".equals(request)
                && !"reviewed".equals(request)) {
            return null;
        }

        String expectedState;
        if ("approved".equals(audio)) expectedState = "approved";
        else if ("pending".equals(audio)) expectedState = "pending";
        else if ("pending".equals(request)) expectedState = "requested";
        else expectedState = request;

        if (data.containsKey("state")) {
            Object stateValue = data.get("state");
            if (!(stateValue instanceof String)
                    || !expectedState.equals(((String) stateValue).trim())) {
                return null;
            }
        }

        // can_suggest/can_upload are deliberately not consumed here.
        // ID-B state is informational and never participates in action gates.
        return new Parsed(request, audio);
    }

    private static boolean isExactId(String value) {
        return value != null && value.matches("[1-9][0-9]{0,23}");
    }
}
