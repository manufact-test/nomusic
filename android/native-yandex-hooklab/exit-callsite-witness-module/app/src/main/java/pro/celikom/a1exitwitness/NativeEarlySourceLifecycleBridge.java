package pro.celikom.a1exitwitness;

import pro.celikom.yandex.nativehooklab.NativeReplacementLifecycle;
import pro.celikom.yandex.nativehooklab.NativeSourceGate;
import pro.celikom.yandex.nativehooklab.NativePrePrepareAdmission;
import pro.celikom.yandex.nativehooklab.NativeGrantContract;
import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.function.LongSupplier;

/**
 * The original publisher Player source setter -> existing CELIKOM lifecycle.
 *
 * This bridge keeps exact original Java reference lineage and an
 * in-memory original publisher TrackId candidate. It never logs or persists
 * raw IDs, titles, URLs, media bytes, account data or filenames.
 *
 * The explicit one-owner 2010 path has a separate CELIKOM OwnerGrantSource
 * contract. Its signed grant authorizes the replacement asset, while the
 * actual publisher TrackId and exact original Track/Album/Source references,
 * setter generation, current Period/SLOT_B holder, returned Child and installed
 * Factory are independently re-proven. CELIKOM album/edition/duration remain
 * owner-catalog asset fields and are never represented as Yandex metadata.
 * All other tracks retain the original publisher-semantic receipt gate.
 */
final class NativeEarlySourceLifecycleBridge
        implements NativeRendererStreamEvidence.EarlyOriginalSourceObserver,
                   NativeRendererStreamEvidence.ActiveOriginalTrackObserver,
                   NativeRendererStreamEvidence.OriginalPeriodBeforePrepareObserver {
    // A3s owner-only Exo grace must share the exact same source budget.
    // Otherwise valid first-download grants still expire at the old 850ms gate.
    private final NativeReplacementLifecycle lifecycle =
        new NativeReplacementLifecycle(3000);
    private final LongSupplier elapsedClock;
    private final LongSupplier unixClock;
    private final NativeExoAlternateByteRoute nativeExoBytes;
    // BETA57: read-only, one-2010-track source chain; never controls admission.
    private final NativeSourceBatchTrace sourceBatchTrace=new NativeSourceBatchTrace();
    private boolean sourceBatchReadOnly;
    // A PRIVATE owner-authenticated one-song trial NEVER turns off the
    // diagnostic read-only baseline for other tracks or the PCM bridge.
    // This does not claim issuer AlbumId/editionId: the CELIKOM signed grant
    // carries owner-catalog tags, while exact original selected Source is
    // verified separately at the existing first-open hook.
    private boolean oneOwner2010NativeExoTrial;
    private String oneOwnerGrantTrackId;
    synchronized void enableOneOwner2010NativeExoTrial() {
        oneOwner2010NativeExoTrial=true;
        oneOwnerGrantTrackId=null;
    }
    private boolean oneOwnerGrantTrialEnabled() {
        return oneOwner2010NativeExoTrial && sourceBatchReadOnly
                && lifecycle.isEnabled();
    }
    private boolean authorizedOneOwner2010(String track) {
        return oneOwnerGrantTrialEnabled() && oneOwnerGrantTrackId!=null
                && oneOwnerGrantTrackId.equals(track);
    }
    private void pinOneOwnerGrantTrackIdIfReady() {
        if(!oneOwnerGrantTrialEnabled() || !originalSetterSucceeded
                || ownerGrantFirstOpenSealed
                || !NativeGrantContract.isExactTrackId(originalPublisherTrackIdCandidate))
            return;
        if(oneOwnerGrantTrackId==null) {
            oneOwnerGrantTrackId=originalPublisherTrackIdCandidate;
        } else if(!oneOwnerGrantTrackId.equals(originalPublisherTrackIdCandidate)) {
            // The one-owner trial is pinned to one original publisher TrackId.
            // A later track cannot inherit its signed grant or source lineage.
            publisherTrackIdConflict=true;
            publisherTrackIdCandidatePending=false;
            originalPublisherTrackIdCandidate=null;
            ownerGrantSource=null;
            requestedLimitedBetaTrackId=null;
            sourceBatchTrace.rejected(latestSetterGeneration);
            lifecycle.cancelPendingNativeSelection(lifecycleGeneration);
        }
    }
    // Volatile owner-grant snapshot only. No network, waiting, admission or codec change.
    interface WarmGrantProbe {
        NativeSourceBatchTrace.WarmStatus atPrepare(String originalCandidateId);
    }
    private WarmGrantProbe warmGrantProbe;
    synchronized void setWarmGrantProbe(WarmGrantProbe probe) { warmGrantProbe=probe; }
    // Explicit owner diagnostic mode; not enabled by legacy JVM audio tests.
    synchronized void enableSourceBatchReadOnly() {
        sourceBatchReadOnly=true;
        nativeExoBytes.cancelForNext();
        deferredIssuedAudio=null;
        pendingApprovedAudio=null;
        pcmOnlyApproved=false;
        ownerPcmGrantGeneration=-1;
        exactAlternateDataSourceInstalled=false;
    }
    NativeSourceBatchTrace sourceBatchTrace() {return sourceBatchTrace;}
    // BETA82: exact target ID and same current successful source-batch epoch,
    // queried ONLY by a guarded renderer read-only observer. Not an offer,
    // grant, PCM permission, or source substitution.
    synchronized boolean hasExactReadOnlyCurrentTargetSource(Object source) {
        return source!=null && originalSetterSucceeded && sourceRef!=null
            && sourceRef.get()==source
            && sourceBatchTrace.exactCurrentTargetTrackAlbumForSource(
                latestSetterGeneration,source)!=null;
    }
    // Only a real original Retrofit trackId matched to same source creator
    // may enter this coordinator. Album+edition are still independently needed.
    /**
     * Only a successful ORIGINAL publisher-semantic Track+Album+edition and
     * independent duration certification may mint this source-scoped receipt.
     * No server placeholder, wrapper token or current-song guess can mint it.
     * A later first-open provider still needs exact selected Child/Factory,
     * current Period/queue and a separately verified owner file.
     */
    static final class CertifiedPublisherSource {
        final String trackId,albumId,editionId;
        final long durationMs,generation;
        CertifiedPublisherSource(String track,String album,String edition,
                long duration,long epoch) {
            trackId=track;albumId=album;editionId=edition;
            durationMs=duration;generation=epoch;
        }
    }
    private CertifiedPublisherSource certifiedPublisherSource;

    /** Immutable CELIKOM owner grant bound to the exact successful setter tuple. */
    static final class OwnerGrantSource
            implements NativeGrantContract.OwnerGrantSourceBinding {
        final Object track,album,source;
        final long generation,durationMs;
        final String trackId,albumId,editionId;
        final NativeGrantContract.Grant grant;
        OwnerGrantSource(Object track,Object album,Object source,long generation,
                NativeGrantContract.Grant grant) {
            this.track=track;this.album=album;this.source=source;
            this.generation=generation;this.grant=grant;
            trackId=grant.trackId;albumId=grant.albumId;editionId=grant.editionId;
            durationMs=grant.durationMs;
        }
        public boolean matches(Object selectedTrack,Object selectedAlbum,
                Object selectedSource,long selectedGeneration,String selectedTrackId,
                String selectedAlbumId,String selectedEditionId,long assetDurationMs,
                Object exactGrant) {
            if(selectedTrack!=track || selectedAlbum!=album || selectedSource!=source
                    || selectedGeneration!=generation || !trackId.equals(selectedTrackId)
                    || !albumId.equals(selectedAlbumId) || !editionId.equals(selectedEditionId)
                    || durationMs!=assetDurationMs || exactGrant==null)return false;
            try {
                Class<?> type=exactGrant.getClass();
                return trackId.equals(type.getField("trackId").get(exactGrant))
                    && albumId.equals(type.getField("albumId").get(exactGrant))
                    && editionId.equals(type.getField("editionId").get(exactGrant))
                    && durationMs==type.getField("durationMs").getLong(exactGrant)
                    && grant.version==type.getField("version").getLong(exactGrant)
                    && grant.approved==type.getField("approved").getBoolean(exactGrant)
                    && grant.entitled==type.getField("entitled").getBoolean(exactGrant)
                    && grant.audioUrl.equals(type.getField("audioUrl").get(exactGrant))
                    && grant.expiresAtMs==type.getField("expiresAtMs").getLong(exactGrant)
                    && grant.mimeType.equals(type.getField("mimeType").get(exactGrant));
            } catch(Throwable unavailable) {
                return false;
            }
        }
        boolean sameOriginalTuple(long epoch,Object selectedTrack,Object selectedAlbum,
                Object selectedSource,String selectedTrackId) {
            return generation==epoch && track==selectedTrack && album==selectedAlbum
                && source==selectedSource && trackId.equals(selectedTrackId);
        }
    }
    private OwnerGrantSource ownerGrantSource;
    private boolean ownerGrantFirstOpenSealed;

    static final class CertifiedCurrentOwnerGrantQueue {
        final OwnerGrantSource ownerGrant;
        final Object period,holder,track,album,source;
        final long generation;
        private CertifiedCurrentOwnerGrantQueue(OwnerGrantSource grant,
                Object period,Object holder,Object track,Object album,
                Object source,long epoch) {
            ownerGrant=grant;this.period=period;this.holder=holder;
            this.track=track;this.album=album;this.source=source;generation=epoch;
        }
    }

    /**
     * Intersection of TWO independently obtained facts: the original
     * publisher-certified semantic ID receipt, and the one currently selected
     * PlaybackInfo PeriodID/SLOT_B holder of the SAME original source.
     * This is not a grant, file, Factory swap, or S08 audio admission.
     */
    static final class CertifiedCurrentOriginalQueue {
        final CertifiedPublisherSource publisher;
        final Object period,holder,track,album,source;
        final long generation;
        private CertifiedCurrentOriginalQueue(CertifiedPublisherSource receipt,
                Object period,Object holder,Object track,Object album,
                Object source,long epoch) {
            publisher=receipt;
            this.period=period;
            this.holder=holder;
            this.track=track;
            this.album=album;
            this.source=source;
            generation=epoch;
        }
    }


    private String originalPublisherTrackIdCandidate;
    private String requestedLimitedBetaTrackId;
    private boolean publisherTrackIdConflict;
    private boolean publisherTrackIdCandidatePending;
    private static final class PendingApprovedAudio {
        final String track,album,edition,origin;
        final long durationMs;
        final NativeGrantContract.Grant grant;
        PendingApprovedAudio(String track,String album,String edition,
                String origin,long durationMs,NativeGrantContract.Grant grant) {
            this.track=track;this.album=album;this.edition=edition;
            this.origin=origin;this.durationMs=durationMs;this.grant=grant;
        }
    }
    private PendingApprovedAudio pendingApprovedAudio;
    // PCM output may only consume the same successful signed setter grant.
    private long ownerPcmGrantGeneration=-1;
    private boolean pcmOnlyApproved;
    // The native Exo factory may instantiate its first DataSource AFTER
    // MediaPeriod.prepare. The already committed pre-prepare ALTERNATE may be
    // armed only on the exact same original creator's first UNOPENED DataSource.
    private PendingApprovedAudio deferredIssuedAudio;
    private long deferredIssuedGeneration=-1;
    private boolean exactAlternateDataSourceInstalled;
    // BETA25: first-open deferred-arm rejection reasons; no private values.
    private long deferredArmEnter,deferredArmNoPending,deferredArmGenerationMismatch;
    private long deferredArmSourceNull,deferredArmPeriodAmbiguous;
    private long deferredArmPrepareNotSealed,deferredArmPeriodMissing;
    private long deferredArmPrepareNotProven,deferredArmSourceMismatch;
    private long deferredArmOwnerDisabled,deferredArmNativeRouteRejected;
    private long deferredArmAccepted;
    private long prepareWaitSuperseded;

    // Read-only historical admission-period witness, separate from the
    // mutable latest setter. It never authorizes or redirects a source.
    private static final class ArmWitness {
        final WeakReference<Object> period,source,dataSource;
        ArmWitness(Object p,Object s,Object d) {
            period=new WeakReference<>(p);source=new WeakReference<>(s);
            dataSource=new WeakReference<>(d);
        }
    }
    private final ArrayList<ArmWitness> armedPeriodHistory=new ArrayList<>();
    private long armPeriodNoReadWitness,armPeriodExact,armPeriodSameSourceOther;
    private long armPeriodSamePeriodOtherSource,armPeriodOther,armPeriodAmbiguous;
    private void rememberArmedPeriod(Object source,Object dataSource) {
        Object period=originalPeriodRef==null?null:originalPeriodRef.get();
        if(period==null || source==null || dataSource==null)return;
        for(int i=armedPeriodHistory.size()-1;i>=0;i--) {
            ArmWitness w=armedPeriodHistory.get(i);
            if(w.period.get()==null || w.source.get()==null || w.dataSource.get()==null)
                armedPeriodHistory.remove(i);
        }
        if(armedPeriodHistory.size()>=32)armedPeriodHistory.remove(0);
        armedPeriodHistory.add(new ArmWitness(period,source,dataSource));
    }
    /**
     * Called only after stable current holder/period checks. Compare the
     * historical period for which an alternate was admitted with the live
     * period, considering only routes that actually returned bytes.
     * This is NOT a sample-to-PCM or decoder ownership proof.
     */
    synchronized int observeArmedPeriodRead(Object livePeriod,Object liveSource) {
        int exact=0,sameSource=0,samePeriod=0,other=0;
        if(livePeriod!=null && liveSource!=null) {
            for(int i=armedPeriodHistory.size()-1;i>=0;i--) {
                ArmWitness w=armedPeriodHistory.get(i);
                Object p=w.period.get(),s=w.source.get(),d=w.dataSource.get();
                if(p==null || s==null || d==null) {
                    armedPeriodHistory.remove(i);
                    continue;
                }
                if(nativeExoBytes.readStatusForSource(d)!=1)continue;
                if(p==livePeriod && s==liveSource)exact++;
                else if(s==liveSource)sameSource++;
                else if(p==livePeriod)samePeriod++;
                else other++;
            }
        }
        if(exact>1 || samePeriod>0 && exact+sameSource>0) {
            armPeriodAmbiguous++;
            NativeTrackIdBetaPolicy.mark(NativeTrackIdBetaPolicy.Step.LIVE_PERIOD_AMBIGUOUS);
            return 5;
        }
        if(exact==1) {
            armPeriodExact++;
            NativeTrackIdBetaPolicy.mark(NativeTrackIdBetaPolicy.Step.LIVE_PERIOD_EXACT);
            return 1;
        }
        if(sameSource>0) {
            armPeriodSameSourceOther++;
            NativeTrackIdBetaPolicy.mark(NativeTrackIdBetaPolicy.Step.LIVE_PERIOD_OTHER_SAME_SOURCE);
            return 2;
        }
        if(samePeriod>0) {
            armPeriodSamePeriodOtherSource++;
            NativeTrackIdBetaPolicy.mark(NativeTrackIdBetaPolicy.Step.LIVE_PERIOD_SAME_OTHER_SOURCE);
            return 3;
        }
        if(other>0) {
            armPeriodOther++;
            NativeTrackIdBetaPolicy.mark(NativeTrackIdBetaPolicy.Step.LIVE_PERIOD_OTHER_SOURCE_OTHER);
            return 4;
        }
        armPeriodNoReadWitness++;
        NativeTrackIdBetaPolicy.mark(NativeTrackIdBetaPolicy.Step.LIVE_PERIOD_NO_READ_WITNESS);
        return 0;
    }
    interface AuthenticatedSourceGrantRequester {
        void request(long generation,Object originalTrack,Object originalAlbum,
            Object originalSource,String trackId,String albumId,
            String editionId,long originalDurationMs);
    }
    private AuthenticatedSourceGrantRequester authenticatedRequester;
    synchronized void setAuthenticatedSourceGrantRequester(
            AuthenticatedSourceGrantRequester requester) {
        authenticatedRequester=requester;
    }

    /** The user's two-ID beta is separate from exact-triple admission. */
    interface LimitedBetaGrantRequester {
        void request(long generation,Object originalTrack,Object originalAlbum,
            Object originalSource,String exactPublisherTrackId);
    }
    private LimitedBetaGrantRequester limitedBetaRequester;
    synchronized void setLimitedBetaGrantRequester(LimitedBetaGrantRequester requester) {
        limitedBetaRequester=requester;
    }
    private long latestSetterGeneration = -1;
    private long lifecycleGeneration;
    private boolean originalSetterSucceeded;
    // A late original player/PeriodID/SLOT_B renderer read must match the
    // SAME earlier original source generation, never a queue/prefetch guess.
    private long confirmedCurrentOriginalGeneration = -1;
    // This is a PRE-proceed original MediaPeriod event, distinct from the
    // late CURRENT player confirmation; prefetch must not count as selected.
    private long originalPeriodPrePrepareGeneration = -1;
    private WeakReference<Object> originalPeriodRef;
    private WeakReference<Object> prePrepareSourceInstanceRef;
    private boolean originalPeriodAmbiguous;
    private boolean originalPeriodPrepareSealed;
    // Exact MediaPeriod.prepare(positionUs), diagnostic only. A duplicate or
    // ambiguous prepare revokes this value; it never changes source admission.
    private long originalPeriodPreparePositionUs=Long.MIN_VALUE;
    private boolean originalPeriodPreparePositionKnown;
    private boolean originalPeriodPreparePositionAmbiguous;
    private WeakReference<Object> trackRef;
    private WeakReference<Object> albumRef;
    private WeakReference<Object> sourceRef;

    NativeEarlySourceLifecycleBridge() {
        this(() -> System.nanoTime() / 1_000_000L);
    }
    NativeEarlySourceLifecycleBridge(LongSupplier clock) {
        this(clock,new NativeExoAlternateByteRoute(),System::currentTimeMillis);
    }
    NativeEarlySourceLifecycleBridge(LongSupplier clock,
            NativeExoAlternateByteRoute route,LongSupplier unixMillis) {
        if(clock==null || route==null || unixMillis==null)
            throw new IllegalArgumentException("SOURCE_CLOCK_REQUIRED");
        elapsedClock=clock;
        unixClock=unixMillis;
        nativeExoBytes=route;
    }

    /** Only an explicit CELIKOM owner-authenticated UI action may call this. */
    synchronized void startForAuthenticatedOwner() {
        lifecycle.start();
        // If the exact original TrackId was observed before owner login,
        // pin that still-current source now; never pin after first open.
        pinOneOwnerGrantTrackIdIfReady();
        requestLimitedBetaIfReady(latestSetterGeneration);
    }
    synchronized void stopForAuthenticatedOwner() {
        lifecycle.stop();
        oneOwnerGrantTrackId=null;
        requestedLimitedBetaTrackId=null;
        pendingApprovedAudio=null;
        deferredIssuedAudio=null;
        deferredIssuedGeneration=-1;
        ownerPcmGrantGeneration=-1;
        pcmOnlyApproved=false;
        certifiedPublisherSource=null;
        ownerGrantSource=null;
        ownerGrantFirstOpenSealed=false;
        notifyAll();
        // Never cut already issued/native Exo bytes mid-song on Stop.
    }
    private void clear() {
        confirmedCurrentOriginalGeneration=-1;
        originalPeriodPrePrepareGeneration=-1;
        originalPeriodRef=null;
        prePrepareSourceInstanceRef=null;
        originalPeriodAmbiguous=false;
        originalPeriodPrepareSealed=false;
        originalPeriodPreparePositionUs=Long.MIN_VALUE;
        originalPeriodPreparePositionKnown=false;
        originalPeriodPreparePositionAmbiguous=false;
        originalSetterSucceeded=false;
        trackRef=null;
        albumRef=null;
        sourceRef=null;
        originalPublisherTrackIdCandidate=null;
        certifiedPublisherSource=null;
        ownerGrantSource=null;
        ownerGrantFirstOpenSealed=false;
        requestedLimitedBetaTrackId=null;
        publisherTrackIdConflict=false;
        publisherTrackIdCandidatePending=false;
        pendingApprovedAudio=null;
        deferredIssuedAudio=null;
        deferredIssuedGeneration=-1;
        ownerPcmGrantGeneration=-1;
        pcmOnlyApproved=false;
        exactAlternateDataSourceInstalled=false;
        notifyAll();
    }

    @Override public synchronized void invalidated(long generation) {
        // Even an unknown original selection supersedes the previous one.
        // No candidate can inherit another track's revision.
        latestSetterGeneration=generation;
        sourceBatchTrace.begin(generation);
        NativeTrackIdBetaPolicy.mark(NativeTrackIdBetaPolicy.Step.SETTER_INVALIDATED);
        // A source setter starts a new admission generation, not necessarily
        // a completed playback switch. Revoke the old open right immediately,
        // but let its already committed exact cursor finish until native close.
        nativeExoBytes.supersedeSelection();
        clear();
        lifecycleGeneration=lifecycle.beginUnresolvedNativeSelection(
            elapsedClock.getAsLong());
    }

    @Override public synchronized void rejected(long generation) {
        if(generation!=latestSetterGeneration)return;
        NativeTrackIdBetaPolicy.mark(NativeTrackIdBetaPolicy.Step.SETTER_REJECTED);
        sourceBatchTrace.rejected(generation);
        clear();
        lifecycle.cancelPendingNativeSelection(lifecycleGeneration);
    }

    // Legacy direct JVM callers have no wrapper argument. Preserve their
    // lifecycle semantics without inventing a wrapper identity; production
    // renderer callbacks use the five-argument overload below.
    @Override public synchronized void pending(long generation,Object originalTrack,
            Object originalAlbum,Object originalSource) {
        if(generation!=latestSetterGeneration || originalTrack==null
                || originalAlbum==null || originalSource==null)return;
        trackRef=new WeakReference<>(originalTrack);
        albumRef=new WeakReference<>(originalAlbum);
        sourceRef=new WeakReference<>(originalSource);
        sourceBatchTrace.pending(generation,originalTrack,originalAlbum,originalSource);
    }

    @Override public synchronized void pending(long generation,Object originalWrapper,
            Object originalTrack,Object originalAlbum,Object originalSource) {
        if(generation!=latestSetterGeneration || originalWrapper==null
                || originalTrack==null || originalAlbum==null || originalSource==null)return;
        trackRef=new WeakReference<>(originalTrack);
        albumRef=new WeakReference<>(originalAlbum);
        sourceRef=new WeakReference<>(originalSource);
        sourceBatchTrace.pending(generation,originalWrapper,originalTrack,
            originalAlbum,originalSource);
    }

    @Override public synchronized void originalPublisherTrackIdCandidate(
            long generation,String originalId) {
        boolean ownerGrantCandidate=oneOwnerGrantTrialEnabled()
                && NativeGrantContract.isExactTrackId(originalId);
        if(generation!=latestSetterGeneration || ownerGrantFirstOpenSealed
                || publisherTrackIdConflict
                || !NativeGrantContract.isExactTrackId(originalId))return;
        if(originalPublisherTrackIdCandidate!=null
                && !originalPublisherTrackIdCandidate.equals(originalId)) {
            // A second identity for one setter generation is ambiguity, not
            // a reason to replace the first grant candidate.
            publisherTrackIdConflict=true;
            sourceBatchTrace.rejected(generation);
            publisherTrackIdCandidatePending=false;
            originalPublisherTrackIdCandidate=null;
            pendingApprovedAudio=null;
            lifecycle.cancelPendingNativeSelection(lifecycleGeneration);
            notifyAll();
            return;
        }
        originalPublisherTrackIdCandidate=originalId;
        sourceBatchTrace.identified(generation,originalId);
        if(ownerGrantCandidate && originalSetterSucceeded)
            pinOneOwnerGrantTrackIdIfReady();
        publisherTrackIdCandidatePending=false;
        notifyAll();
        requestLimitedBetaIfReady(generation);
    }

    @Override public synchronized void publisherTrackIdCandidatePending(
            long generation,boolean pending) {
        if(generation!=latestSetterGeneration || originalPeriodPrepareSealed
                || originalPeriodRef!=null || publisherTrackIdConflict
                || originalPublisherTrackIdCandidate!=null)return;
        publisherTrackIdCandidatePending=pending;
        notifyAll();
    }

    @Override public synchronized void completed(long generation,boolean succeeded) {
        if(generation!=latestSetterGeneration)return;
        // A throwing/nested original setter is never a valid selection.
        originalSetterSucceeded=succeeded && trackRef!=null
                && albumRef!=null && sourceRef!=null
                && trackRef.get()!=null && albumRef.get()!=null
                && sourceRef.get()!=null;
        NativeTrackIdBetaPolicy.mark(originalSetterSucceeded
            ?NativeTrackIdBetaPolicy.Step.SETTER_CONFIRMED
            :NativeTrackIdBetaPolicy.Step.SETTER_REJECTED);
        sourceBatchTrace.completed(generation,originalSetterSucceeded);
        if(originalSetterSucceeded)pinOneOwnerGrantTrackIdIfReady();
        if(!originalSetterSucceeded) {
            clear();
            // A failed publisher setter must also abort an in-flight model
            // admission: a later FileInfo callback must not resurrect it.
            lifecycle.cancelPendingNativeSelection(lifecycleGeneration);
            return;
        }
        // The source setter may complete before its creator Track enters
        // Flow. A later exact same-Track Flow observation can supply the
        // publisher ID and will re-enter this same guarded request path.
        requestLimitedBetaIfReady(generation);
    }

    private void requestLimitedBetaIfReady(long generation) {
        boolean ownerGrantPath=authorizedOneOwner2010(originalPublisherTrackIdCandidate);
        if(sourceBatchReadOnly && !ownerGrantPath)
            return; // every non-trial publisher selection stays ORIGINAL
        if(!ownerGrantPath && certifiedPublisherSource==null)return;
        if(generation!=latestSetterGeneration || !originalSetterSucceeded
                || publisherTrackIdConflict || !lifecycle.isEnabled()
                || limitedBetaRequester==null
                || (ownerGrantPath && ownerGrantFirstOpenSealed)
                || (!ownerGrantPath
                    && (originalPeriodPrepareSealed || originalPeriodRef!=null))
                || (ownerGrantPath
                    ? !NativeGrantContract.isExactTrackId(originalPublisherTrackIdCandidate)
                    : !NativeTrackIdBetaPolicy.allows(originalPublisherTrackIdCandidate)))
            return;
        if(requestedLimitedBetaTrackId!=null) {
            if(requestedLimitedBetaTrackId.equals(originalPublisherTrackIdCandidate))return;
            publisherTrackIdConflict=true;
            publisherTrackIdCandidatePending=false;
            originalPublisherTrackIdCandidate=null;
            pendingApprovedAudio=null;
            ownerGrantSource=null;
            lifecycle.cancelPendingNativeSelection(lifecycleGeneration);
            notifyAll();
            return;
        }
        Object track=trackRef==null?null:trackRef.get();
        Object album=albumRef==null?null:albumRef.get();
        Object source=sourceRef==null?null:sourceRef.get();
        if(track==null || album==null || source==null)return;
        requestedLimitedBetaTrackId=originalPublisherTrackIdCandidate;
        NativeTrackIdBetaPolicy.mark(NativeTrackIdBetaPolicy.Step.ORIGINAL_SETTER);
        try {
            limitedBetaRequester.request(generation,track,album,source,
                requestedLimitedBetaTrackId);
        } catch(Throwable ignored) {
            requestedLimitedBetaTrackId=null;
            NativeTrackIdBetaPolicy.mark(
                NativeTrackIdBetaPolicy.Step.OWNER_NETWORK_OR_RESPONSE_ERROR);
        }
    }

    /**
     * Invoke ONLY when an independently inspected original native
     * FileInfo request proves the exact SAME source/Track/Album plus the
     * publisher's own numeric trackId, albumId and editionId values.
     * The current original Retrofit API only annotates trackId: this
     * method has NO production caller until the other two are proven.
     */
    synchronized boolean onSourceBoundPublisherFileInfo(
            long generation,Object originalTrack,Object originalAlbum,
            Object originalSource,String track,String album,String edition) {
        if(!isSuccessfulOriginalSource(generation,originalTrack,
                originalAlbum,originalSource)
                || originalPublisherTrackIdCandidate==null
                || !originalPublisherTrackIdCandidate.equals(track))
            return false;
        long elapsed=elapsedClock.getAsLong();
        return lifecycle.certifyNativeIdentity(lifecycleGeneration,
                track,album,edition,elapsed)
            && lifecycle.observeFileInfo(lifecycleGeneration,
                track,album,edition);
    }

    /**
     * Full original same-source identity AND separately proven original duration.
     * No caller may supply its duration or edition from CELIKOM's server reply.
     * Fail closed on absent/late proof. Network is asynchronous and cannot
     * upgrade a period once actual publisher prepare has begun.
     */
    synchronized boolean onCertifiedOriginalSourceWithDuration(
            long generation,Object originalTrack,Object originalAlbum,
            Object originalSource,String track,String album,String edition,
            long originalDurationMs) {
        if(originalDurationMs<=0 || originalDurationMs>86_400_000
                || originalPeriodPrepareSealed || publisherTrackIdConflict
                || originalPublisherTrackIdCandidate==null
                || !originalPublisherTrackIdCandidate.equals(track)
                || !isSuccessfulOriginalSource(generation,originalTrack,
                    originalAlbum,originalSource))return false;
        // Once certified, the native identity lifecycle may reject a second
        // certifyNativeIdentity() call. Check an existing receipt BEFORE
        // invoking that one-shot original provenance gate again.
        CertifiedPublisherSource old=certifiedPublisherSource;
        if(old!=null) {
            return old.generation==generation && old.durationMs==originalDurationMs
                && old.trackId.equals(track) && old.albumId.equals(album)
                && old.editionId.equals(edition);
        }
        if(!onSourceBoundPublisherFileInfo(generation,originalTrack,
                originalAlbum,originalSource,track,album,edition))return false;
        // This is the ONLY publisher-semantic receipt mint point: no owner
        // signed grant, warm prefetch or late renderer can manufacture it.
        certifiedPublisherSource=new CertifiedPublisherSource(
            track,album,edition,originalDurationMs,generation);
        AuthenticatedSourceGrantRequester requester=authenticatedRequester;
        if(requester!=null)requester.request(generation,originalTrack,
            originalAlbum,originalSource,track,album,edition,originalDurationMs);
        return true;
    }

    /**
     * Exact signed original setter scope only. This returns semantic issuer
     * evidence, NOT publisher queue/Period selection, not an approved source,
     * not a valid SignedAsset, and never authorizes switching original bytes.
     */
    synchronized CertifiedPublisherSource certifiedPublisherForExactSource(
            long generation,Object track,Object album,Object source) {
        CertifiedPublisherSource receipt=certifiedPublisherSource;
        return lifecycle.isEnabled() && receipt!=null
            && receipt.generation==generation
            && isSuccessfulOriginalSource(generation,track,album,source)
            && receipt.trackId.equals(originalPublisherTrackIdCandidate)
            ?receipt:null;
    }

    /**
     * Independent issuer identity + genuinely selected original queue at the
     * only permitted original first-open boundary. Do NOT infer album or
     * edition from the queue's Java references: a CertifiedPublisherSource
     * must have been minted by the separate signed issuer callback BEFORE
     * prepare. A selected holder alone cannot grant alternate bytes.
     *
     * Renderer callbacks can reenter this bridge, so never hold this lock
     * while checking the live queue. A future LiveSelection provider must
     * recompute this proof on every current()/read, not retain it across Next.
     */
    private static boolean sameIndependentRendererSetter(
            NativeRendererStreamEvidence renderer,long generation,
            Object track,Object album,Object source) {
        if(renderer==null || track==null || album==null || source==null)
            return false;
        Object[] setter=renderer.exactOriginalSetterGenerationAtMode0(source);
        return setter!=null && setter.length==5
            && setter[0]!=null && setter[1]==track
            && setter[2]==album && setter[3]==source
            && setter[4] instanceof Long
            && ((Long)setter[4]).longValue()==generation;
    }

    CertifiedCurrentOriginalQueue certifiedCurrentQueueAtFirstOpen(
            long generation,Object track,Object album,Object source,Object period,
            NativeRendererStreamEvidence renderer) {
        if(period==null || renderer==null)return null;
        final CertifiedPublisherSource receipt;
        synchronized(this) {
            receipt=certifiedPublisherForExactSource(
                generation,track,album,source);
            if(receipt==null || originalPeriodCandidateForFactoryFirstOpen(
                    generation,track,album,source)!=period)return null;
        }
        if(!sameIndependentRendererSetter(
                renderer,generation,track,album,source))return null;
        Object selectedHolder=renderer.exactCurrentOriginalQueueHolderForPeriod(
            period,source);
        if(selectedHolder==null)return null;
        synchronized(this) {
            if(certifiedPublisherForExactSource(
                    generation,track,album,source)!=receipt
                    || originalPeriodCandidateForFactoryFirstOpen(
                        generation,track,album,source)!=period)
                return null;
        }
        if(!sameIndependentRendererSetter(
                renderer,generation,track,album,source)
                || renderer.exactCurrentOriginalQueueHolderForPeriod(
                    period,source)!=selectedHolder)return null;
        return new CertifiedCurrentOriginalQueue(
            receipt,period,selectedHolder,track,album,source,generation);
    }

    synchronized boolean offerOwnerGrantSource(long generation,Object track,
            Object album,Object source,String publisherTrackId,
            NativeGrantContract.Grant grant,String allowedOrigin) {
        if(!authorizedOneOwner2010(publisherTrackId)
                || ownerGrantFirstOpenSealed || publisherTrackIdConflict
                || !isSuccessfulOriginalSource(generation,track,album,source)
                || originalPublisherTrackIdCandidate==null
                || !originalPublisherTrackIdCandidate.equals(publisherTrackId)
                || grant==null || !"audio/mpeg".equals(grant.mimeType)
                || !NativeGrantContract.isOwnerGrantAcceptable(
                    grant,publisherTrackId,allowedOrigin,unixClock.getAsLong()))
            return false;
        OwnerGrantSource prior=ownerGrantSource;
        if(prior!=null && !prior.sameOriginalTuple(
                generation,track,album,source,publisherTrackId))return false;
        if(prior!=null && prior.grant==grant)return true;
        ownerGrantSource=new OwnerGrantSource(track,album,source,generation,grant);
        NativeTrackIdBetaPolicy.mark(
            NativeTrackIdBetaPolicy.Step.OWNER_GRANT_SCOPE_BOUND);
        notifyAll();
        return true;
    }

    synchronized OwnerGrantSource ownerGrantSourceForExactSource(
            long generation,Object track,Object album,Object source) {
        OwnerGrantSource grant=ownerGrantSource;
        return authorizedOneOwner2010(originalPublisherTrackIdCandidate)
                && grant!=null && grant.sameOriginalTuple(generation,
                    track,album,source,originalPublisherTrackIdCandidate)
                && isSuccessfulOriginalSource(generation,track,album,source)
                ?grant:null;
    }

    synchronized boolean hasExactOwnerGrant(long generation,Object track,
            Object album,Object source,NativeGrantContract.Grant grant) {
        OwnerGrantSource current=ownerGrantSourceForExactSource(
            generation,track,album,source);
        return current!=null && current.grant==grant;
    }

    /** Seals grant issuance when the exact original Child begins its first DataSource open. */
    synchronized void closeOwnerGrantWindow(long generation,Object track,
            Object album,Object source) {
        if(isSuccessfulOriginalSource(generation,track,album,source))
            ownerGrantFirstOpenSealed=true;
    }

    CertifiedCurrentOwnerGrantQueue ownerGrantCurrentQueueAtFirstOpen(
            long generation,Object track,Object album,Object source,Object period,
            NativeRendererStreamEvidence renderer) {
        if(period==null || renderer==null)return null;
        final OwnerGrantSource grant;
        synchronized(this) {
            grant=ownerGrantSourceForExactSource(generation,track,album,source);
            if(grant==null || originalPeriodCandidateForFactoryFirstOpen(
                    generation,track,album,source)!=period)return null;
        }
        if(!sameIndependentRendererSetter(renderer,generation,track,album,source))
            return null;
        Object selectedHolder=renderer.exactCurrentOriginalQueueHolderForPeriod(
            period,source);
        if(selectedHolder==null)return null;
        synchronized(this) {
            if(ownerGrantSourceForExactSource(generation,track,album,source)!=grant
                    || originalPeriodCandidateForFactoryFirstOpen(
                        generation,track,album,source)!=period)return null;
        }
        if(!sameIndependentRendererSetter(renderer,generation,track,album,source)
                || renderer.exactCurrentOriginalQueueHolderForPeriod(
                    period,source)!=selectedHolder)return null;
        return new CertifiedCurrentOwnerGrantQueue(
            grant,period,selectedHolder,track,album,source,generation);
    }

    boolean authorizedOwnerGrantTrack(String trackId) {
        return authorizedOneOwner2010(trackId);
    }

    /**
     * Retired trackId-only admission path. A signed trial grant can no longer
     * arm audio directly; it must pass the original-model cross-witness and
     * the existing full certified-source grant path first.
     */
    @Deprecated
    synchronized boolean offerLimitedBetaSignedAudio(long generation,
            Object originalTrack,Object originalAlbum,Object originalSource,
            String exactPublisherTrackId,NativeGrantContract.Grant serverGrant,
            String allowedOrigin) {
        return false;
    }

    /** Optional bounded grace window on the native Exo worker, never UI thread. */
    synchronized void awaitLimitedBetaGrantAtPrepare(long maxMs) {
        if(sourceBatchReadOnly
                && !authorizedOneOwner2010(originalPublisherTrackIdCandidate))
            return; // no wait for unrelated songs
        if(!lifecycle.isEnabled() || !originalSetterSucceeded
                || publisherTrackIdConflict || limitedBetaRequester==null
                || pendingApprovedAudio!=null || originalPeriodPrepareSealed
                || maxMs<=0
                || (!publisherTrackIdCandidatePending
                    && !NativeTrackIdBetaPolicy.allows(originalPublisherTrackIdCandidate)))
            return;
        // Owner-only allowlisted first-prepare grace for the FULL certified
        // source grant. A trackId-only trial response is not publisher
        // metadata and cannot set pendingApprovedAudio by itself.
        // Still worker-only, capped and always fail-open to original audio.
        // A waiter belongs to the selection that entered it. A later
        // successful setter must not make an older prepare wait for its grant.
        final long waitingSetterGeneration=latestSetterGeneration;
        final long waitingLifecycleGeneration=lifecycleGeneration;
        long finish=System.nanoTime()+Math.min(maxMs,3000L)*1000000L;
        while(waitingSetterGeneration==latestSetterGeneration
                && waitingLifecycleGeneration==lifecycleGeneration
                && pendingApprovedAudio==null && !originalPeriodPrepareSealed
                && originalSetterSucceeded && lifecycle.isEnabled()
                && !publisherTrackIdConflict
                && (publisherTrackIdCandidatePending
                    || NativeTrackIdBetaPolicy.allows(originalPublisherTrackIdCandidate))) {
            long remaining=finish-System.nanoTime();
            if(remaining<=0)break;
            try {wait(Math.max(1L,(remaining+999999L)/1000000L));}
            catch(InterruptedException interrupted) {
                Thread.currentThread().interrupt();
                break;
            }
        }
        if(waitingSetterGeneration!=latestSetterGeneration
                || waitingLifecycleGeneration!=lifecycleGeneration) {
            prepareWaitSuperseded++;
            NativeTrackIdBetaPolicy.mark(NativeTrackIdBetaPolicy.Step.PREPARE_WAIT_SUPERSEDED);
        }
    }

    /**
     * ONLY after the separate CELIKOM authenticated resolve, original-model
     * receipt and real audio compatibility/range checks. No request or
     * credentials are handled here. Accepted means PENDING, not audible source
     * issuance.
     */
    synchronized boolean offerAuthenticatedApprovedAudio(
            long generation,Object originalTrack,Object originalAlbum,
            Object originalSource,NativeSourceGate.Candidate candidate,
            NativeGrantContract.Grant grant,String allowedOrigin,
            long originalDurationMs) {
        if(!isSuccessfulOriginalSource(generation,originalTrack,
                originalAlbum,originalSource)
                || candidate==null || grant==null
                || originalPublisherTrackIdCandidate==null
                || pendingApprovedAudio!=null)
            return false;
        CertifiedPublisherSource receipt=certifiedPublisherForExactSource(
            generation,originalTrack,originalAlbum,originalSource);
        if(receipt==null || !receipt.trackId.equals(candidate.track)
                || !receipt.albumId.equals(candidate.album)
                || !receipt.editionId.equals(candidate.edition)
                || receipt.durationMs!=originalDurationMs
                || !receipt.trackId.equals(grant.trackId)
                || !receipt.albumId.equals(grant.albumId)
                || !receipt.editionId.equals(grant.editionId)
                || Math.abs(receipt.durationMs-grant.durationMs)>2_000L)
            return false;
        // READ_ONLY remains the default. The one-owner trial is the sole
        // exception and now requires the same strict original-model receipt.
        if(sourceBatchReadOnly && !authorizedOneOwner2010(candidate.track))
            return false;
        if(lifecycle.offerValidated(lifecycleGeneration,candidate,grant,
                allowedOrigin,originalDurationMs,
                elapsedClock.getAsLong(),unixClock.getAsLong())
                !=NativePrePrepareAdmission.Offer.ACCEPTED_PENDING)
            return false;
        pendingApprovedAudio=new PendingApprovedAudio(
            candidate.track,candidate.album,candidate.edition,
            allowedOrigin,originalDurationMs,grant);
        ownerPcmGrantGeneration=generation;
        return true;
    }

    private boolean commitApprovedAtOriginalPrepare(
            long generation,Object originalTrack,Object originalAlbum,
            Object originalSource,Object unopenedOriginalDataSource) {
        PendingApprovedAudio approved=pendingApprovedAudio;
        if(sourceBatchReadOnly
                && (approved==null || !authorizedOneOwner2010(approved.track)))
            return false; // never admit unrelated songs or unauthenticated owner
        if(approved==null
                || !isSuccessfulOriginalSource(generation,originalTrack,
                    originalAlbum,originalSource))
            return false;
        pendingApprovedAudio=null;
        NativePrePrepareAdmission.Decision decision=lifecycle.atNativePrepare(
            lifecycleGeneration,approved.track,approved.album,
            approved.edition,elapsedClock.getAsLong());
        if(decision.source!=NativeSourceGate.Choice.ALTERNATE
                || !decision.applyOnce)
            return false;
        NativeTrackIdBetaPolicy.mark(NativeTrackIdBetaPolicy.Step.DECISION_ALTERNATE);
        if(NativeTrackIdBetaPolicy.originalExoOnly(approved.track)
                && !authorizedOneOwner2010(approved.track)) {
            // BETA56: do not replace encoded publisher Exo DataSource bytes.
            // Byte offsets from a different MP3's bitrate break native seek.
            // This preserves the original Exo source while retaining the
            // exact signed PCM grant and this original setter generation.
            pcmOnlyApproved=true;
            exactAlternateDataSourceInstalled=false;
            return true;
        }
        if(unopenedOriginalDataSource==null
                || authorizedOneOwner2010(approved.track)) {
            // One-owner 2010 native Exo trial MUST NEVER arm at prepare:
            // a prefetched original period may contain a perfectly genuine
            // yet NOT CURRENT original DataSource. First-open arming alone
            // can test the actual selected Timeline/PeriodID and the unique
            // original Child->nested Factory->DataSource before issuing ALT.
            // No vendor/ALT bytes are opened during this deferral.
            deferredIssuedAudio=approved;
            deferredIssuedGeneration=generation;
            return true;
        }
        boolean routed=nativeExoBytes.armApproved(
            lifecycleGeneration,unopenedOriginalDataSource,
            approved.track,approved.album,approved.edition,approved.durationMs,
            approved.grant,approved.origin,unixClock.getAsLong(),
            decision.source);
        exactAlternateDataSourceInstalled=routed;
        if(routed) {
            rememberArmedPeriod(originalSource,unopenedOriginalDataSource);
            NativeTrackIdBetaPolicy.mark(NativeTrackIdBetaPolicy.Step.DATASOURCE_ARMED);
        }
        if(!routed)lifecycle.stop(); // never report an uninstalled ALTERNATE
        return routed;
    }

    /**
     * A genuine publisher factory-return hook calls this BEFORE the first
     * original open, using the SAME creator Track/Album/source generation and
     * the exact newly constructed DataSource instance. Any prefetch, reused
     * object, Next, owner Stop or second prepare permanently fails closed.
     */
    synchronized boolean armDeferredOriginalDataSource(long generation,
            Object originalTrack,Object originalAlbum,Object originalSource,
            Object unopenedOriginalDataSource) {
        PendingApprovedAudio approved=deferredIssuedAudio;
        if(sourceBatchReadOnly
                && (approved==null || !authorizedOneOwner2010(approved.track)))
            return false; // same original setter, never cross-song ALT
        deferredArmEnter++;
        if(approved==null) {
            deferredArmNoPending++;
            return false;
        }
        if(deferredIssuedGeneration!=generation) {
            deferredArmGenerationMismatch++;
            return false;
        }
        if(unopenedOriginalDataSource==null) {
            deferredArmSourceNull++;
            return false;
        }
        if(originalPeriodAmbiguous) {
            deferredArmPeriodAmbiguous++;
            return false;
        }
        if(!originalPeriodPrepareSealed) {
            deferredArmPrepareNotSealed++;
            return false;
        }
        if(originalPeriodRef==null) {
            deferredArmPeriodMissing++;
            return false;
        }
        if(!sawOriginalPeriodPrePrepare(generation,originalPeriodRef.get())) {
            deferredArmPrepareNotProven++;
            return false;
        }
        if(!isSuccessfulOriginalSource(generation,originalTrack,
                originalAlbum,originalSource)) {
            deferredArmSourceMismatch++;
            return false;
        }
        if(!lifecycle.isEnabled()) {
            deferredArmOwnerDisabled++;
            return false;
        }
        // One opportunity only. An ambiguous second factory call cannot
        // reuse an earlier ticket; the native route itself checks exact grants.
        deferredIssuedAudio=null;
        deferredIssuedGeneration=-1;
        boolean routed=nativeExoBytes.armApproved(
            lifecycleGeneration,unopenedOriginalDataSource,
            approved.track,approved.album,approved.edition,approved.durationMs,
            approved.grant,approved.origin,unixClock.getAsLong(),
            NativeSourceGate.Choice.ALTERNATE);
        exactAlternateDataSourceInstalled=routed;
        if(routed) {
            rememberArmedPeriod(originalSource,unopenedOriginalDataSource);
            NativeTrackIdBetaPolicy.mark(NativeTrackIdBetaPolicy.Step.DATASOURCE_ARMED);
            deferredArmAccepted++;
        } else {
            deferredArmNativeRouteRejected++;
        }
        return routed;
    }

    private static String diagnosticBucket(long count) {
        return count==0?"NONE":count==1?"ONE":count<=4?"FEW":"MANY";
    }
    private static String diagnosticLine(String origin,long count) {
        return "event=AUDIO_EARLY_ADMISSION_SUMMARY;origin="+origin
            +";error="+diagnosticBucket(count)+";thread=OTHER";
    }
    synchronized String[] exportLines() {
        return new String[] {
            diagnosticLine("SOURCE_BATCH_READ_ONLY",sourceBatchReadOnly?1:0),
            diagnosticLine("PCM_ONLY_ORIGINAL_EXO",pcmOnlyApproved?1:0),
            diagnosticLine("PREPARE_WAIT_SUPERSEDED",prepareWaitSuperseded),
            diagnosticLine("DEFERRED_PENDING_AT_EXPORT",
                deferredIssuedAudio!=null && deferredIssuedGeneration==latestSetterGeneration ? 1:0),
            diagnosticLine("DEFERRED_ARM_ENTER",deferredArmEnter),
            diagnosticLine("DEFERRED_ARM_NO_PENDING_APPROVED",deferredArmNoPending),
            diagnosticLine("DEFERRED_ARM_GENERATION_MISMATCH",deferredArmGenerationMismatch),
            diagnosticLine("DEFERRED_ARM_SOURCE_NULL",deferredArmSourceNull),
            diagnosticLine("DEFERRED_ARM_PERIOD_AMBIGUOUS",deferredArmPeriodAmbiguous),
            diagnosticLine("DEFERRED_ARM_PREPARE_NOT_SEALED",deferredArmPrepareNotSealed),
            diagnosticLine("DEFERRED_ARM_PERIOD_MISSING",deferredArmPeriodMissing),
            diagnosticLine("DEFERRED_ARM_PREPARE_NOT_PROVEN",deferredArmPrepareNotProven),
            diagnosticLine("DEFERRED_ARM_SOURCE_MISMATCH",deferredArmSourceMismatch),
            diagnosticLine("DEFERRED_ARM_OWNER_DISABLED",deferredArmOwnerDisabled),
            diagnosticLine("DEFERRED_ARM_NATIVE_ROUTE_REJECTED",deferredArmNativeRouteRejected),
            diagnosticLine("DEFERRED_ARM_ACCEPTED",deferredArmAccepted),
            diagnosticLine("ARM_ADMISSION_PERIOD_NO_READ_WITNESS",armPeriodNoReadWitness),
            diagnosticLine("ARM_ADMISSION_PERIOD_EXACT_CURRENT",armPeriodExact),
            diagnosticLine("ARM_ADMISSION_PERIOD_OTHER_SAME_SOURCE",armPeriodSameSourceOther),
            diagnosticLine("ARM_ADMISSION_PERIOD_SAME_OTHER_SOURCE",armPeriodSamePeriodOtherSource),
            diagnosticLine("ARM_ADMISSION_PERIOD_OTHER_SOURCE_OTHER",armPeriodOther),
            diagnosticLine("ARM_ADMISSION_PERIOD_AMBIGUOUS",armPeriodAmbiguous),
            "event=AUDIO_ORIGINAL_PREPARE_POSITION;origin=EXACT_PERIOD;error="
                +(originalPeriodPreparePositionAmbiguous?"POSITION_AMBIGUOUS":
                    originalPeriodPreparePositionKnown
                        ?"POSITION_US_"+diagnosticPositionToken(originalPeriodPreparePositionUs)
                        :"POSITION_UNAVAILABLE")+";thread=OTHER"
        };
    }

    @Override public synchronized void beforeUnverifiedOriginalPeriodPrepare() {
        NativeTrackIdBetaPolicy.mark(NativeTrackIdBetaPolicy.Step.PREPARE_UNVERIFIED);
        // An unlinked original MediaPeriod has entered actual prepare.
        // Even if a same-source period later prepares, this generation is
        // no longer UNIQUE; revoke all historical pre-prepare candidates.
        originalPeriodAmbiguous=true;
        deferredIssuedAudio=null;
        deferredIssuedGeneration=-1;
        originalPeriodPrePrepareGeneration=-1;
        originalPeriodRef=null;
        prePrepareSourceInstanceRef=null;
        originalPeriodPreparePositionUs=Long.MIN_VALUE;
        originalPeriodPreparePositionKnown=false;
        originalPeriodPreparePositionAmbiguous=true;
        sealUnknownNativePrepare();
    }

    private void sealUnknownNativePrepare() {
        if(originalPeriodPrepareSealed)return;
        originalPeriodPrepareSealed=true;
        lifecycle.atNativePrepare(lifecycleGeneration,
            null,null,null,elapsedClock.getAsLong());
    }

    @Override public synchronized void beforeOriginalPeriodPrepare(
            long generation,Object track,Object album,Object source,Object period,
            Object originalDataSourceCandidate) {
        if(period==null || originalPeriodAmbiguous
                || !isSuccessfulOriginalSource(generation,track,album,source))
            return;
        // At most ONE exact original period for this setter generation.
        // A distinct period (prefetch/retry ambiguity) permanently revokes
        // this generation, even if the first period appears again later.
        if(originalPeriodRef!=null) {
            if(originalPeriodRef.get()!=period) {
                originalPeriodPrePrepareGeneration=-1;
                originalPeriodRef=null;
                prePrepareSourceInstanceRef=null;
                originalPeriodAmbiguous=true;
                originalPeriodPreparePositionUs=Long.MIN_VALUE;
                originalPeriodPreparePositionKnown=false;
                originalPeriodPreparePositionAmbiguous=true;
                deferredIssuedAudio=null;
                deferredIssuedGeneration=-1;
            } else {
                // Original prepare already executed on this same period;
                // the first pre-open candidate is NOT a reusable ticket.
                // A newly linked/opened source cannot promote a duplicate
                // prepare to a fresh alternate decision. Its position is also
                // ambiguous for first-open correlation and must not be reused.
                prePrepareSourceInstanceRef=null;
                originalPeriodPreparePositionUs=Long.MIN_VALUE;
                originalPeriodPreparePositionKnown=false;
                originalPeriodPreparePositionAmbiguous=true;
            }
            return;
        }
        NativeTrackIdBetaPolicy.mark(NativeTrackIdBetaPolicy.Step.EXACT_PREPARE);
        originalPeriodRef=new WeakReference<>(period);
        prePrepareSourceInstanceRef=originalDataSourceCandidate==null?null:
            new WeakReference<>(originalDataSourceCandidate);
        originalPeriodPrePrepareGeneration=generation;
        sourceBatchTrace.observePeriod(generation,track,album,source);
        if(sourceBatchReadOnly) {
            NativeSourceBatchTrace.WarmStatus ready=NativeSourceBatchTrace.WarmStatus.UNAVAILABLE;
            try {
                if(warmGrantProbe!=null && originalPublisherTrackIdCandidate!=null)
                    ready=warmGrantProbe.atPrepare(originalPublisherTrackIdCandidate);
            } catch(Throwable ignored) { }
            sourceBatchTrace.warmAtPrepare(generation,track,album,source,ready);
        }
        // Only an already authenticated, exact issuer triple can commit
        // the alternate BEFORE this actual publisher MediaPeriod prepare.
        // Without a fresh exact original Exo DataSource instance, original
        // playback proceeds and later grants cannot upgrade it.
        if(commitApprovedAtOriginalPrepare(generation,track,album,source,
                originalDataSourceCandidate)) {
            originalPeriodPrepareSealed=true;
        } else {
            sealUnknownNativePrepare();
        }
    }

    @Override public synchronized void beforeOriginalPeriodPrepare(
            long generation,Object track,Object album,Object source,Object period,
            Object originalDataSourceCandidate,long positionUs) {
        boolean firstPrepare=originalPeriodRef==null && !originalPeriodAmbiguous;
        beforeOriginalPeriodPrepare(generation,track,album,source,period,
            originalDataSourceCandidate);
        if(!firstPrepare || positionUs==Long.MIN_VALUE
                || originalPeriodAmbiguous
                || !isSuccessfulOriginalSource(generation,track,album,source)
                || !sawOriginalPeriodPrePrepare(generation,period))return;
        originalPeriodPreparePositionUs=positionUs;
        originalPeriodPreparePositionKnown=true;
        originalPeriodPreparePositionAmbiguous=false;
    }

    private static String diagnosticPositionToken(long value) {
        if(value==Long.MIN_VALUE)return "UNKNOWN";
        return value<0L?"NEG_"+Long.toString(-value):Long.toString(value);
    }

    synchronized String classifyOriginalPreparePositionAtFirstOpen(
            long generation,Object track,Object album,Object source,Object period) {
        if(!isSuccessfulOriginalSource(generation,track,album,source))
            return "POSITION_SOURCE_EPOCH_MISMATCH";
        if(originalPeriodAmbiguous)
            return "POSITION_PERIOD_AMBIGUOUS";
        if(!sawOriginalPeriodPrePrepare(generation,period))
            return "POSITION_PERIOD_NOT_EXACT";
        if(originalPeriodPreparePositionAmbiguous)
            return "POSITION_AMBIGUOUS";
        if(!originalPeriodPreparePositionKnown)
            return "POSITION_UNAVAILABLE";
        return "POSITION_US_"+diagnosticPositionToken(originalPeriodPreparePositionUs);
    }

    /** A structural, original-only candidate for this exact period, never a grant. */
    synchronized boolean wasPrePrepareOriginalSourceInstance(long generation,
            Object period,Object dataSource) {
        return dataSource!=null
            && sawOriginalPeriodPrePrepare(generation,period)
            && prePrepareSourceInstanceRef!=null
            && prePrepareSourceInstanceRef.get()==dataSource;
    }

    /**
     * The already-established original source/period binding carried from
     * BEFORE publisher MediaPeriod.prepare to the FIRST attempted Exo open.
     * The DataSource must be exactly the SAME unopened factory product
     * captured by that prepare; a later constructed sibling cannot enter.
     * Only returns a Java reference, never a grant or replacement permission.
     */
    /**
     * Read-only WHY for a missing exact pre-prepare DataSource at the
     * publisher's actual first open. No fallback, no guess about prefetch,
     * no alternate admission, no source metadata or object values exported.
     */
    synchronized String classifyMissingOriginalPeriodAtFirstOpen(
            long generation,Object track,Object album,Object source,Object dataSource) {
        if(dataSource==null)return "MODE0_FIRST_OPEN_DATASOURCE_NULL";
        if(originalPeriodAmbiguous)return "MODE0_FIRST_OPEN_PERIOD_AMBIGUOUS";
        if(!isSuccessfulOriginalSource(generation,track,album,source))
            return "MODE0_FIRST_OPEN_SETTER_TUPLE_OR_EPOCH_CHANGED";
        if(originalPeriodRef==null)return "MODE0_FIRST_OPEN_PERIOD_NOT_RECORDED";
        Object period=originalPeriodRef.get();
        if(period==null)return "MODE0_FIRST_OPEN_PERIOD_WEAK_LOST";
        if(!sawOriginalPeriodPrePrepare(generation,period))
            return "MODE0_FIRST_OPEN_PERIOD_PREPREPARE_UNATTESTED";
        if(prePrepareSourceInstanceRef==null)
            return "MODE0_FIRST_OPEN_DATASOURCE_NOT_PRESENT_AT_PREPREPARE";
        Object captured=prePrepareSourceInstanceRef.get();
        if(captured==null)return "MODE0_FIRST_OPEN_DATASOURCE_WEAK_LOST";
        if(captured!=dataSource)
            return "MODE0_FIRST_OPEN_DATASOURCE_DIFFERENT_FROM_PREPREPARE";
        return "MODE0_FIRST_OPEN_EXACT_ORIGINAL_EVIDENCE_PRESENT";
    }

    synchronized Object exactOriginalPeriodForFirstOpen(
            long generation,Object track,Object album,Object source,Object dataSource) {
        if(dataSource==null || originalPeriodAmbiguous
                || !isSuccessfulOriginalSource(generation,track,album,source)
                || originalPeriodRef==null)return null;
        Object period=originalPeriodRef.get();
        return period!=null && wasPrePrepareOriginalSourceInstance(
                generation,period,dataSource) ?period:null;
    }

    /**
     * Candidate ONLY for original factory products constructed AFTER the
     * publisher MediaPeriod.prepare. The old exactOriginalPeriodForFirstOpen
     * requires a DataSource already present at prepare; real Exo may not
     * instantiate it until this first open.
     *
     * Returning a Period here does NOT attest that the new DataSource belongs
     * to it or that it is selected. The caller must independently verify the
     * unique signed-original Child→nested Factory→THIS DataSource and the
     * SAME publisher current Timeline item/PeriodID BEFORE any ALT arm.
     * No owner rights, issuer album/edition or byte authorization here.
     */
    synchronized Object originalPeriodCandidateForFactoryFirstOpen(
            long generation,Object track,Object album,Object source) {
        if(originalPeriodAmbiguous || !originalPeriodPrepareSealed
                || !isSuccessfulOriginalSource(generation,track,album,source)
                || originalPeriodRef==null)return null;
        Object period=originalPeriodRef.get();
        return period!=null && sawOriginalPeriodPrePrepare(generation,period)
                ?period:null;
    }

    synchronized boolean sawOriginalPeriodPrePrepare(long generation,Object period) {
        return !originalPeriodAmbiguous
            && generation==originalPeriodPrePrepareGeneration
            && period!=null && originalPeriodRef!=null
            && originalPeriodRef.get()==period
            && originalSetterSucceeded;
    }

    /**
     * This is invoked ONLY by the pre-existing strict current PlaybackInfo
     * PeriodID + SLOT_B + -4 same-call read guard. It is intentionally late:
     * cannot authorize pre-prepare or upgrade the source mid-play.
     */
    @Override public synchronized void observe(
            Object originalTrack,Object originalAlbum,Object activeOriginalSource) {
        if(activeOriginalSource==null)return;
        // When late Flow has no same-callback Album, reuse only the exact
        // S01-S07 target tuple for this very Source and current setter epoch.
        Object[] targetTuple=sourceBatchTrace.exactCurrentTargetTrackAlbumForSource(
            latestSetterGeneration,activeOriginalSource);
        if(targetTuple!=null) {
            if((originalTrack!=null && originalTrack!=targetTuple[0])
                    || (originalAlbum!=null && originalAlbum!=targetTuple[1])) {
                sourceBatchTrace.noteCurrentCreatorSourceJoinMismatch();
                return;
            }
            originalTrack=targetTuple[0];
            originalAlbum=targetTuple[1];
        }
        if(originalTrack==null || originalAlbum==null
                || !isSuccessfulOriginalSource(latestSetterGeneration,
                    originalTrack,originalAlbum,activeOriginalSource))return;
        // The caller is the existing guarded live PeriodID + SLOT_B renderer
        // read. Resolve the exact Track+Album+Source setter tuple, not "latest".
        sourceBatchTrace.observeRendererCurrent(
            originalTrack,originalAlbum,activeOriginalSource);
        confirmedCurrentOriginalGeneration=latestSetterGeneration;
    }

    /**
     * Independent BETA58 original-current sample from the same renderer read.
     * This never sets confirmedCurrentOriginalGeneration or promotes S08.
     */
    synchronized void observeRendererCurrentCreatorProbe(
            Object originalTrack,Object originalAlbum,Object originalSource,
            int scopedAlbumReason) {
        if(originalSource==null)return;
        // Prefer the exact current target Track+Album already tied to this
        // Source by the completed read-only source batch. A Flow tuple may
        // supplement it, but may never contradict it.
        Object[] targetTuple=sourceBatchTrace.exactCurrentTargetTrackAlbumForSource(
            latestSetterGeneration,originalSource);
        if(targetTuple!=null) {
            if((originalTrack!=null && originalTrack!=targetTuple[0])
                    || (originalAlbum!=null && originalAlbum!=targetTuple[1])) {
                sourceBatchTrace.noteCurrentCreatorSourceJoinMismatch();
                return;
            }
            originalTrack=targetTuple[0];
            originalAlbum=targetTuple[1];
            scopedAlbumReason=22;
        }
        if(originalTrack==null || originalAlbum==null
                || !isSuccessfulOriginalSource(latestSetterGeneration,
                    originalTrack,originalAlbum,originalSource))return;
        // The SourceBatchTrace tuple resolver rejects sibling Album epochs,
        // repeated exact tuples and a live same-Source candidate with lost Album.
        sourceBatchTrace.currentCreator(
            originalTrack,originalAlbum,originalSource,scopedAlbumReason);
    }

    synchronized boolean wasCurrentOriginalSource(long generation,
            Object originalTrack,Object originalAlbum,Object originalSource) {
        return generation==confirmedCurrentOriginalGeneration
            && isSuccessfulOriginalSource(generation,
                originalTrack,originalAlbum,originalSource);
    }

    /** Weak same-original-source witness, not an admission/decoder decision. */
    synchronized boolean isSuccessfulOriginalSource(long generation,
            Object originalTrack,Object originalAlbum,Object originalSource) {
        return originalSetterSucceeded && generation==latestSetterGeneration
                && trackRef!=null && trackRef.get()==originalTrack
                && originalTrack!=null && albumRef!=null
                && albumRef.get()==originalAlbum && originalAlbum!=null
                && sourceRef!=null && sourceRef.get()==originalSource
                && originalSource!=null;
    }

    synchronized long generation() {return latestSetterGeneration;}

    /** No owner-enable or exact decoder source exists in this module yet. */
    synchronized boolean replacementEnabled() {return lifecycle.isEnabled();}
    // BETA48: only a real owner-enabled, already accepted signed grant may
    // arm the short private acoustic-output experiment. This never approves
    // additional tracks or changes the DataSource/MediaPeriod grant policy.
    synchronized boolean ownerApprovedOutputProbeEligible() {
        return approvedOwnerPcmGeneration()>=0;
    }
    synchronized long approvedOwnerPcmGeneration() {
        return lifecycle.isEnabled() && ownerPcmGrantGeneration>=0
            && ownerPcmGrantGeneration==latestSetterGeneration
            && (pendingApprovedAudio!=null || deferredIssuedAudio!=null
                || exactAlternateDataSourceInstalled || pcmOnlyApproved)
            ?ownerPcmGrantGeneration:-1;
    }
    synchronized NativeSourceGate.Choice chosenSource() {
        return exactAlternateDataSourceInstalled
            ?lifecycle.lastIssuedSource():NativeSourceGate.Choice.ORIGINAL;
    }
    synchronized long reservedNativeGeneration() {return lifecycleGeneration;}
    synchronized long currentNativeGeneration() {return lifecycle.generation();}
}
