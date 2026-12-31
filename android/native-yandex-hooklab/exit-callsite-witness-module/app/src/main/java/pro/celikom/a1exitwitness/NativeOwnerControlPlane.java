package pro.celikom.a1exitwitness;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import org.json.JSONObject;
import org.json.JSONException;
import pro.celikom.yandex.nativehooklab.NativeGrantContract;
import pro.celikom.yandex.nativehooklab.NativeSourceGate;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.IOException;
import java.net.URI;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;
import javax.net.ssl.HttpsURLConnection;

/**
 * CELIKOM owner account and signed-grant control plane INSIDE the independent
 * CELIKOM Yandex clone. No vendor credentials, no second audio player.
 *
 * Uses existing CELIKOM server contracts and clone-private AndroidKeyStore.
 * Work stays off the main thread. Every Next/Stop invalidates pending results.
 * The F_ckCensor-style response route uses a fresh signed CELIKOM URL only
 * after the original FileInfo request exposes its exact numeric TrackId.
 * It does not claim that the CELIKOM grant is publisher Album/edition metadata.
 */
final class NativeOwnerControlPlane {
    interface Status { void done(String code); }
    interface CustomerData { void done(JSONObject data,String status); }
    interface FileInfoRequestRevision {
        long forPublisherTrackId(String trackId);
    }
    private static final String ORIGIN =
        "https://api.celikom.com";
    private final NativeOwnerSession session;
    private final Context supportContext;
    private final NativeEarlySourceLifecycleBridge bridge;
    private final FileInfoRequestRevision fileInfoRequestRevision;
    private final ExecutorService network=Executors.newSingleThreadExecutor();
    // Customer uploads/support never occupy the signed audio grant network lane.
    private final ExecutorService customerNetwork=Executors.newFixedThreadPool(2);
    // Status-only lookups are independent of auth/support and audio grant lanes.
    // 24 strict edition candidates previously queued through just two workers.
    // Cap concurrent catalogue probes to six; never relax unique-ID proof.
    private final ExecutorService metadataStatusNetwork=Executors.newFixedThreadPool(6);
    // FileInfo grants are resolved independently from the legacy source-first worker.
    private final ExecutorService fileInfoNetwork=Executors.newFixedThreadPool(3);
    private final FileInfoGrantCache<NativeGrantContract.Grant> fileInfoGrantCache =
        new FileInfoGrantCache<>();
    private final java.util.concurrent.ConcurrentHashMap<String,Long>
        fileInfoGrantRevisions=new java.util.concurrent.ConcurrentHashMap<>();
    private static final long FILE_INFO_GRANT_TTL_MS=30000L;
    private final Handler main=new Handler(Looper.getMainLooper());
    private final AtomicLong epoch=new AtomicLong();
    private final AtomicLong latestPrefetch=new AtomicLong();
    private volatile boolean enabled;
    // Only a freshly server-authorized, single-use, short-lived restart lease
    // may set this. Revalidation never runs on Android application startup.
    private volatile boolean bootstrapRecheckPending;
    private volatile String ownerSessionId;
    private volatile String verifiedAccountEmail = "";
    private static final class WarmGrant {
        final long owner,atMs;
        final String track;
        final NativeGrantContract.Grant grant;
        WarmGrant(long owner,String track,NativeGrantContract.Grant grant,long atMs) {
            this.owner=owner;this.track=track;this.grant=grant;this.atMs=atMs;
        }
    }
    // One short-lived, owner-session-only speculative result. This is NEVER
    // native source identity and can never bypass exact original album/edition.
    private volatile WarmGrant warmGrant;
    private volatile String warmingId;
    private final Object warmLock=new Object();
    private volatile CountDownLatch warmingLatch;

    private void clearWarmPrefetchState() {
        CountDownLatch pending;
        synchronized(warmLock) {
            warmGrant=null;
            warmingId=null;
            pending=warmingLatch;
            warmingLatch=null;
            latestPrefetch.incrementAndGet();
        }
        if(pending!=null)pending.countDown();
        // Owner start/stop invalidates every FileInfo TrackId independently.
        fileInfoGrantCache.clear();
        fileInfoGrantRevisions.clear();
    }
    void warmFromPublisherTrackId(String originalTrackId) {
        if(!enabled || !NativeFileInfoReplacementPolicy.allowsTrackId(originalTrackId))return;
        final long owner=epoch.get();
        WarmGrant current=warmGrant;
        if(current!=null && current.owner==owner
                && current.track.equals(originalTrackId)
                && System.currentTimeMillis()-current.atMs<30000
                && "audio/mpeg".equals(current.grant.mimeType)
                && validFileInfoTrialGrant(originalTrackId,current.grant))return;
        final CountDownLatch latch;
        synchronized(warmLock) {
            if(originalTrackId.equals(warmingId) && warmingLatch!=null)return;
            warmingId=originalTrackId;
            latch=new CountDownLatch(1);
            warmingLatch=latch;
        }
        NativeTrackIdBetaPolicy.mark(NativeTrackIdBetaPolicy.Step.PREFETCH_STARTED);
        final long latest=latestPrefetch.incrementAndGet();
        try {
            network.execute(()->{
            try {
                if(owner!=epoch.get() || latest!=latestPrefetch.get()
                        || !enabled) {
                    NativeTrackIdBetaPolicy.mark(
                        NativeTrackIdBetaPolicy.Step.OWNER_PREFETCH_SUPERSEDED);
                    return;
                }
                JSONObject result=request(
                    "resolve?audio_formats=mp3&service=yandex&track_id="
                    +originalTrackId,null,access(owner));
                if(owner!=epoch.get() || latest!=latestPrefetch.get()
                        || !enabled) {
                    NativeTrackIdBetaPolicy.mark(
                        NativeTrackIdBetaPolicy.Step.OWNER_PREFETCH_SUPERSEDED);
                    return;
                }
                if(!approvedAudio(result))return;
                NativeGrantContract.Grant grant=readFileInfoTrialGrant(originalTrackId,result);
                if(grant==null)return;
                // Server grant is never an original Yandex track/source proof.
                if(!validFileInfoTrialGrant(originalTrackId,grant))return;
                if(!verifiedRange(grant.audioUrl,grant.mimeType))return;
                if(owner!=epoch.get() || latest!=latestPrefetch.get() || !enabled) {
                    NativeTrackIdBetaPolicy.mark(
                        NativeTrackIdBetaPolicy.Step.OWNER_PREFETCH_SUPERSEDED);
                    return;
                }
                warmGrant=new WarmGrant(owner,originalTrackId,grant,
                    System.currentTimeMillis());
                if(NativeTrackIdBetaPolicy.audiblePcmTrial(originalTrackId))
                    ExitCallsiteWitness.warmOwnerDecodedAudio(grant);
            } catch(Exception failure) {
                markResolveFailure(failure);
            } finally {
                synchronized(warmLock) {
                    if(originalTrackId.equals(warmingId) && warmingLatch==latch) {
                        warmingId=null;
                        warmingLatch=null;
                    }
                }
                latch.countDown();
            }
            });
        } catch(RuntimeException rejected) {
            synchronized(warmLock) {
                if(originalTrackId.equals(warmingId) && warmingLatch==latch) {
                    warmingId=null;
                    warmingLatch=null;
                }
            }
            latch.countDown();
            markResolveFailure(new IOException("owner_prefetch_rejected"));
        }
    }

    /**
     * BETA112 FileInfo prefetch: one independent request/cache entry per exact
     * publisher TrackId. A different song never supersedes this request.
     */
    void warmFileInfoGrantFromPublisherTrackId(String originalTrackId) {
        if(!enabled) {
            ExitCallsiteWitness.emitFileInfoCorrelation(originalTrackId,
                "PREFETCH","OWNER_DISABLED");
            NativeTrackIdBetaPolicy.mark(NativeTrackIdBetaPolicy.Step.FILEINFO_PREFETCH_DISABLED);
            return;
        }
        if(!NativeFileInfoReplacementPolicy.allowsTrackId(originalTrackId)) {
            ExitCallsiteWitness.emitFileInfoCorrelation(originalTrackId,
                "PREFETCH","INVALID_TRACK_ID");
            NativeTrackIdBetaPolicy.mark(NativeTrackIdBetaPolicy.Step.FILEINFO_PREFETCH_INVALID_ID);
            return;
        }
        ExitCallsiteWitness.emitFileInfoCorrelation(originalTrackId,
            "PREFETCH","REQUESTED");
        ExitCallsiteWitness.emitFileInfoCorrelation(originalTrackId,
            "GRANT_CACHE","ACQUIRE");
        final long owner=epoch.get();
        final long customerRevision=
            fileInfoRequestRevision.forPublisherTrackId(originalTrackId);
        FileInfoGrantCache.Request<NativeGrantContract.Grant> slot =
            fileInfoGrantCache.acquire(originalTrackId,owner,
                System.currentTimeMillis(),FILE_INFO_GRANT_TTL_MS);
        if(slot.cachedGrant!=null) {
            if(validFileInfoTrialGrant(originalTrackId,slot.cachedGrant)) {
                // MAINLINE-1 audio cache is scoped by the signed publisher Track ID,
                // owner epoch and grant TTL, NOT by UI MediaSession metadata revision.
                // A stale/unknown UI revision must never evict a valid audio grant.
                Long cachedRevision=fileInfoGrantRevisions.get(originalTrackId);
                if(customerRevision>=0L && cachedRevision!=null
                        &&cachedRevision.longValue()==customerRevision)
                    markCurrentCustomerSongVersionApprovedFromAcceptedGrant(
                        originalTrackId,customerRevision,owner,slot.cachedGrant);
                NativeTrackIdBetaPolicy.mark(NativeTrackIdBetaPolicy.Step.FILEINFO_PREFETCH_CACHE_HIT);
                ExitCallsiteWitness.emitFileInfoCorrelation(originalTrackId,
                    "GRANT_CACHE","HIT");
                return;
            } else {
                NativeTrackIdBetaPolicy.mark(NativeTrackIdBetaPolicy.Step.FILEINFO_SIGNED_GRANT_REJECTED);
                ExitCallsiteWitness.emitFileInfoCorrelation(originalTrackId,
                    "GRANT_CACHE","INVALIDATED");
                fileInfoGrantCache.invalidate(originalTrackId,owner,slot.cachedGrant);
                fileInfoGrantRevisions.remove(originalTrackId);
                slot=fileInfoGrantCache.acquire(originalTrackId,owner,
                    System.currentTimeMillis(),FILE_INFO_GRANT_TTL_MS);
            }
        }
        if(!slot.shouldStart || slot.pending==null) {
            boolean joined=slot.pending!=null;
            NativeTrackIdBetaPolicy.mark(joined
                ?NativeTrackIdBetaPolicy.Step.FILEINFO_PREFETCH_PENDING_JOIN
                :NativeTrackIdBetaPolicy.Step.FILEINFO_PREFETCH_START_REJECTED);
            ExitCallsiteWitness.emitFileInfoCorrelation(originalTrackId,
                "GRANT_CACHE",joined?"PENDING_JOIN":"START_REJECTED");
            return;
        }

        final FileInfoGrantCache.Pending pending=slot.pending;
        NativeTrackIdBetaPolicy.mark(NativeTrackIdBetaPolicy.Step.PREFETCH_STARTED);
        NativeTrackIdBetaPolicy.mark(NativeTrackIdBetaPolicy.Step.FILEINFO_PREFETCH_STARTED);
        ExitCallsiteWitness.emitFileInfoCorrelation(originalTrackId,
            "PREFETCH","STARTED");
        try {
            fileInfoNetwork.execute(()->{
                try {
                    if(owner!=epoch.get() || !enabled) {
                        ExitCallsiteWitness.emitFileInfoCorrelation(originalTrackId,
                            "RESOLVE","SUPERSEDED");
                        NativeTrackIdBetaPolicy.mark(NativeTrackIdBetaPolicy.Step.OWNER_PREFETCH_SUPERSEDED);
                        NativeTrackIdBetaPolicy.mark(NativeTrackIdBetaPolicy.Step.FILEINFO_PREFETCH_SUPERSEDED);
                        return;
                    }
                    ExitCallsiteWitness.emitFileInfoCorrelation(originalTrackId,
                        "RESOLVE","STARTED");
                    JSONObject result=request(
                        "resolve?audio_formats=mp3&service=yandex&track_id="
                        +originalTrackId,null,access(owner));
                    if(owner!=epoch.get() || !enabled) {
                        NativeTrackIdBetaPolicy.mark(NativeTrackIdBetaPolicy.Step.OWNER_PREFETCH_SUPERSEDED);
                        NativeTrackIdBetaPolicy.mark(NativeTrackIdBetaPolicy.Step.FILEINFO_PREFETCH_SUPERSEDED);
                        return;
                    }
                    if(!approvedAudio(result)) {
                        boolean found=result!=null && result.optBoolean("found");
                        NativeTrackIdBetaPolicy.mark(found
                            ?NativeTrackIdBetaPolicy.Step.FILEINFO_RESOLVE_REJECTED
                            :NativeTrackIdBetaPolicy.Step.FILEINFO_RESOLVE_NOT_FOUND);
                        ExitCallsiteWitness.emitFileInfoCorrelation(originalTrackId,
                            "RESOLVE",found?"NOT_APPROVED":"NOT_FOUND");
                        return;
                    }
                    NativeTrackIdBetaPolicy.mark(NativeTrackIdBetaPolicy.Step.FILEINFO_RESOLVE_APPROVED);
                    ExitCallsiteWitness.emitFileInfoCorrelation(originalTrackId,
                        "RESOLVE","APPROVED");
                    NativeGrantContract.Grant grant=readFileInfoTrialGrant(originalTrackId,result);
                    if(grant==null) {
                        NativeTrackIdBetaPolicy.mark(NativeTrackIdBetaPolicy.Step.FILEINFO_GRANT_PARSE_REJECTED);
                        ExitCallsiteWitness.emitFileInfoCorrelation(originalTrackId,
                            "SIGNED_GRANT","PARSE_REJECTED");
                        return;
                    }
                    if(!validFileInfoTrialGrant(originalTrackId,grant)) {
                        NativeTrackIdBetaPolicy.mark(NativeTrackIdBetaPolicy.Step.FILEINFO_SIGNED_GRANT_REJECTED);
                        ExitCallsiteWitness.emitFileInfoCorrelation(originalTrackId,
                            "SIGNED_GRANT","VALIDATION_REJECTED");
                        return;
                    }
                    ExitCallsiteWitness.emitFileInfoCorrelation(originalTrackId,
                        "SIGNED_GRANT","VALIDATED");
                    if(!verifiedRange(grant.audioUrl,grant.mimeType)) {
                        NativeTrackIdBetaPolicy.mark(NativeTrackIdBetaPolicy.Step.FILEINFO_RANGE_REJECTED);
                        ExitCallsiteWitness.emitFileInfoCorrelation(originalTrackId,
                            "AUDIO_RANGE","REJECTED");
                        return;
                    }
                    ExitCallsiteWitness.emitFileInfoCorrelation(originalTrackId,
                        "AUDIO_RANGE","VALIDATED");
                    if(owner!=epoch.get() || !enabled) {
                        NativeTrackIdBetaPolicy.mark(NativeTrackIdBetaPolicy.Step.OWNER_PREFETCH_SUPERSEDED);
                        NativeTrackIdBetaPolicy.mark(NativeTrackIdBetaPolicy.Step.FILEINFO_PREFETCH_SUPERSEDED);
                        return;
                    }
                    boolean accepted=fileInfoGrantCache.complete(pending,grant,System.currentTimeMillis());
                    NativeTrackIdBetaPolicy.mark(accepted
                        ?NativeTrackIdBetaPolicy.Step.FILEINFO_CACHE_COMPLETE_ACCEPTED
                        :NativeTrackIdBetaPolicy.Step.FILEINFO_CACHE_COMPLETE_REJECTED);
                    ExitCallsiteWitness.emitFileInfoCorrelation(originalTrackId,
                        "GRANT_CACHE",accepted?"COMPLETE_ACCEPTED":"COMPLETE_REJECTED");
                    if(!accepted) {
                        NativeTrackIdBetaPolicy.mark(NativeTrackIdBetaPolicy.Step.OWNER_PREFETCH_SUPERSEDED);
                        NativeTrackIdBetaPolicy.mark(NativeTrackIdBetaPolicy.Step.FILEINFO_PREFETCH_SUPERSEDED);
                        return;
                    }
                    // Stage B may start this prefetch before the FileInfo hook
                    // records its request revision. Resolve the saved revision
                    // again at acceptance, after rememberFileInfoRequestTrackId().
                    long acceptedRequestRevision=
                        fileInfoRequestRevision.forPublisherTrackId(originalTrackId);
                    long acceptedRevision=
                        NativeCurrentSong.grantRevisionForCurrentSong(
                            acceptedRequestRevision,ExitCallsiteWitness.customerCurrentSong());
                    if(acceptedRevision>=0L) {
                        fileInfoGrantRevisions.put(originalTrackId,acceptedRevision);
                        markCurrentCustomerSongVersionApprovedFromAcceptedGrant(
                            originalTrackId,acceptedRevision,owner,grant);
                    }
                    if(NativeTrackIdBetaPolicy.audiblePcmTrial(originalTrackId))
                        ExitCallsiteWitness.warmOwnerDecodedAudio(grant);
                } catch(Exception failure) {
                    NativeTrackIdBetaPolicy.mark(NativeTrackIdBetaPolicy.Step.FILEINFO_RESOLVE_ERROR);
                    ExitCallsiteWitness.emitFileInfoCorrelation(originalTrackId,
                        "RESOLVE","ERROR");
                    markResolveFailure(failure);
                } finally {
                    fileInfoGrantCache.fail(pending);
                    ExitCallsiteWitness.emitFileInfoCorrelation(originalTrackId,
                        "GRANT_CACHE","PENDING_RELEASED");
                }
            });
        } catch(RuntimeException rejected) {
            ExitCallsiteWitness.emitFileInfoCorrelation(originalTrackId,
                "PREFETCH","EXECUTOR_REJECTED");
            NativeTrackIdBetaPolicy.mark(NativeTrackIdBetaPolicy.Step.FILEINFO_PREFETCH_START_REJECTED);
            NativeTrackIdBetaPolicy.mark(NativeTrackIdBetaPolicy.Step.FILEINFO_RESOLVE_ERROR);
            fileInfoGrantCache.fail(pending);
            ExitCallsiteWitness.emitFileInfoCorrelation(originalTrackId,
                "GRANT_CACHE","PENDING_RELEASED");
            markResolveFailure(new IOException("fileinfo_prefetch_rejected"));
        }
    }

    /**
     * Current replacement URL for the competitor-style FileInfo response path.
     * This is a CELIKOM replacement grant, not publisher Album/edition proof.
     * The owner session, exact request TrackId, warm window, signature,
     * expiry and MP3 format are all revalidated at the response boundary.
     */
    NativeGrantContract.Grant grantForFileInfoResponse(String publisherTrackId) {
        if(!enabled) {
            ExitCallsiteWitness.emitFileInfoCorrelation(publisherTrackId,
                "RESPONSE_GRANT","OWNER_DISABLED");
            NativeTrackIdBetaPolicy.mark(NativeTrackIdBetaPolicy.Step.FILEINFO_RESPONSE_DISABLED);
            return null;
        }
        if(!NativeFileInfoReplacementPolicy.allowsTrackId(publisherTrackId)) {
            ExitCallsiteWitness.emitFileInfoCorrelation(publisherTrackId,
                "RESPONSE_GRANT","INVALID_TRACK_ID");
            NativeTrackIdBetaPolicy.mark(NativeTrackIdBetaPolicy.Step.FILEINFO_RESPONSE_INVALID_ID);
            return null;
        }
        ExitCallsiteWitness.emitFileInfoCorrelation(publisherTrackId,
            "RESPONSE_GRANT","LOOKUP");
        long owner=epoch.get();
        long now=System.currentTimeMillis();
        NativeGrantContract.Grant warm=fileInfoGrantCache.get(
            publisherTrackId,owner,now,FILE_INFO_GRANT_TTL_MS);
        if(warm!=null) {
            NativeTrackIdBetaPolicy.mark(
                NativeTrackIdBetaPolicy.Step.FILEINFO_RESPONSE_CACHE_HIT);
            ExitCallsiteWitness.emitFileInfoCorrelation(publisherTrackId,
                "GRANT_CACHE","RESPONSE_HIT");
        }
        if(warm==null) {
            boolean mainThread=Looper.myLooper()==Looper.getMainLooper();
            FileInfoGrantCache.Pending pending=fileInfoGrantCache.pending(
                publisherTrackId,owner);
            if(pending==null) {
                NativeTrackIdBetaPolicy.mark(
                    NativeTrackIdBetaPolicy.Step.FILEINFO_RESPONSE_NO_PENDING);
                ExitCallsiteWitness.emitFileInfoCorrelation(publisherTrackId,
                    "GRANT_CACHE","NO_PENDING_START_RESOLVE");
                // The response can outlive an earlier failed/expired prefetch.
                // Start a fresh resolve for this exact response TrackId before
                // returning the original DTO; never wait on Android's main thread.
                if(owner==epoch.get() && enabled)
                    warmFileInfoGrantFromPublisherTrackId(publisherTrackId);
                pending=fileInfoGrantCache.pending(publisherTrackId,owner);
            }
            boolean waited=false;
            if(pending!=null) {
                if(mainThread) {
                    NativeTrackIdBetaPolicy.mark(
                        NativeTrackIdBetaPolicy.Step.FILEINFO_RESPONSE_MAIN_THREAD_NO_WAIT);
                    ExitCallsiteWitness.emitFileInfoCorrelation(publisherTrackId,
                        "RESPONSE_WAIT","SKIPPED_MAIN_THREAD");
                } else {
                    NativeTrackIdBetaPolicy.mark(
                        NativeTrackIdBetaPolicy.Step.FILEINFO_RESPONSE_PENDING_FOUND);
                    ExitCallsiteWitness.emitFileInfoCorrelation(publisherTrackId,
                        "RESPONSE_WAIT","STARTED_OFF_MAIN");
                    waited=true;
                    try {
                        boolean completed=pending.await(3000L,TimeUnit.MILLISECONDS);
                        NativeTrackIdBetaPolicy.mark(completed
                            ?NativeTrackIdBetaPolicy.Step.FILEINFO_RESPONSE_WAIT_COMPLETED
                            :NativeTrackIdBetaPolicy.Step.FILEINFO_RESPONSE_WAIT_TIMEOUT);
                        ExitCallsiteWitness.emitFileInfoCorrelation(publisherTrackId,
                            "RESPONSE_WAIT",completed?"COMPLETED":"TIMEOUT");
                    } catch(InterruptedException interrupted) {
                        NativeTrackIdBetaPolicy.mark(
                            NativeTrackIdBetaPolicy.Step.FILEINFO_RESPONSE_WAIT_INTERRUPTED);
                        ExitCallsiteWitness.emitFileInfoCorrelation(publisherTrackId,
                            "RESPONSE_WAIT","INTERRUPTED");
                        Thread.currentThread().interrupt();
                    }
                }
            } else if(mainThread) {
                NativeTrackIdBetaPolicy.mark(
                    NativeTrackIdBetaPolicy.Step.FILEINFO_RESPONSE_MAIN_THREAD_NO_WAIT);
            }
            now=System.currentTimeMillis();
            warm=fileInfoGrantCache.get(publisherTrackId,owner,now,FILE_INFO_GRANT_TTL_MS);
            if(warm!=null) {
                NativeTrackIdBetaPolicy.mark(waited
                    ?NativeTrackIdBetaPolicy.Step.FILEINFO_RESPONSE_CACHE_HIT_AFTER_WAIT
                    :NativeTrackIdBetaPolicy.Step.FILEINFO_RESPONSE_CACHE_HIT);
                ExitCallsiteWitness.emitFileInfoCorrelation(publisherTrackId,
                    "GRANT_CACHE",waited?"RESPONSE_HIT_AFTER_WAIT":"RESPONSE_HIT");
            }
        }
        if(warm==null) {
            NativeTrackIdBetaPolicy.mark(NativeTrackIdBetaPolicy.Step.FILEINFO_RESPONSE_CACHE_MISS);
            ExitCallsiteWitness.emitFileInfoCorrelation(publisherTrackId,
                "GRANT_CACHE","RESPONSE_MISS");
            return null;
        }
        if(owner!=epoch.get() || !enabled) {
            NativeTrackIdBetaPolicy.mark(NativeTrackIdBetaPolicy.Step.FILEINFO_RESPONSE_OWNER_CHANGED);
            ExitCallsiteWitness.emitFileInfoCorrelation(publisherTrackId,
                "RESPONSE_GRANT","OWNER_CHANGED");
            return null;
        }
        NativeGrantContract.Grant scoped=NativeFileInfoReplacementPolicy.signedGrant(
            publisherTrackId,warm,ORIGIN,now);
        if(scoped==null || !"audio/mpeg".equals(scoped.mimeType)
                || owner!=epoch.get() || !enabled) {
            NativeTrackIdBetaPolicy.mark(NativeTrackIdBetaPolicy.Step.FILEINFO_RESPONSE_GRANT_REJECTED);
            ExitCallsiteWitness.emitFileInfoCorrelation(publisherTrackId,
                "RESPONSE_GRANT","REVALIDATION_REJECTED");
            fileInfoGrantCache.invalidate(publisherTrackId,owner,warm);
            return null;
        }
        ExitCallsiteWitness.emitFileInfoCorrelation(publisherTrackId,
            "RESPONSE_GRANT","REVALIDATED");
        long requestRevision=
            fileInfoRequestRevision.forPublisherTrackId(publisherTrackId);
        long currentRevision=NativeCurrentSong.grantRevisionForCurrentSong(
            requestRevision,ExitCallsiteWitness.customerCurrentSong());
        if(currentRevision>=0L)
            markCurrentCustomerSongVersionApprovedFromAcceptedGrant(
                publisherTrackId,currentRevision,owner,scoped);
        return scoped;
    }

    /**
     * The current-song state already contains a Publisher Track ID bound to its
     * exact metadata revision and owner epoch. The 120-second request registry
     * TTL applies only to pending correlation/grant acceptance; it must not
     * erase an already-bound current song from the UI or presence path.
     */
    String currentPublisherTrackIdForRevision(long metadataRevision) {
        if(metadataRevision<0L)return null;
        long ownerEpoch=epoch.get();
        String exactTrackId=ExitCallsiteWitness.customerPublisherTrackIdForRevision(
            metadataRevision,ownerEpoch);
        if(ownerEpoch!=epoch.get()||!NativeGrantContract.isExactTrackId(exactTrackId))
            return null;
        return exactTrackId;
    }

    boolean hasFreshFileInfoGrant(String trackId,long metadataRevision) {
        if(!enabled||metadataRevision<0L
                ||!NativeFileInfoReplacementPolicy.allowsTrackId(trackId))return false;
        Long pinnedRevision=fileInfoGrantRevisions.get(trackId);
        if(pinnedRevision==null||pinnedRevision.longValue()!=metadataRevision)return false;
        long owner=epoch.get();
        NativeGrantContract.Grant grant=fileInfoGrantCache.get(
            trackId,owner,System.currentTimeMillis(),FILE_INFO_GRANT_TTL_MS);
        if(grant==null) {
            fileInfoGrantRevisions.remove(trackId,pinnedRevision);
            return false;
        }
        if(!validFileInfoTrialGrant(trackId,grant)) {
            fileInfoGrantCache.invalidate(trackId,owner,grant);
            fileInfoGrantRevisions.remove(trackId,pinnedRevision);
            return false;
        }
        return enabled&&owner==epoch.get();
    }

    NativeOwnerControlPlane(Context context,NativeEarlySourceLifecycleBridge bridge,
            FileInfoRequestRevision fileInfoRequestRevision) {
        if(context==null || bridge==null || fileInfoRequestRevision==null)
            throw new IllegalArgumentException("OWNER_REQUIRED");
        this.session=new NativeOwnerSession(context);
        this.supportContext=context.getApplicationContext();
        this.bridge=bridge;
        this.fileInfoRequestRevision=fileInfoRequestRevision;
        bridge.setWarmGrantProbe(this::readOnlyWarmGrantAtPrepare);
    }
    /** One immutable warm-grant observation; never triggers a request or admits audio. */
    private NativeSourceBatchTrace.WarmStatus readOnlyWarmGrantAtPrepare(String id) {
        if(!enabled || !NativeTrackIdBetaPolicy.allows(id))
            return NativeSourceBatchTrace.WarmStatus.UNAVAILABLE;
        long owner=epoch.get();
        WarmGrant warm=warmGrant;
        if(warm==null || !id.equals(warm.track)) {
            if(id.equals(warmingId))return NativeSourceBatchTrace.WarmStatus.PENDING;
            return warm==null?NativeSourceBatchTrace.WarmStatus.NONE:
                NativeSourceBatchTrace.WarmStatus.OTHER_TRACK;
        }
        long now=System.currentTimeMillis();
        if(warm.owner!=owner || now<warm.atMs || now-warm.atMs>=30000
                || NativeTrackIdBetaPolicy.signedTrialGrant(id,warm.grant,ORIGIN,now)==null
                || owner!=epoch.get() || !enabled)
            return NativeSourceBatchTrace.WarmStatus.STALE;
        if("audio/mpeg".equals(warm.grant.mimeType))
            return NativeSourceBatchTrace.WarmStatus.MPEG_READY;
        if("audio/mp4".equals(warm.grant.mimeType))
            return NativeSourceBatchTrace.WarmStatus.MP4_READY;
        return NativeSourceBatchTrace.WarmStatus.UNAVAILABLE;
    }
    /** UI-only positive presence: SAME current track, SAME owner epoch,
     * signed+unexpired approved grant. No network, no source changes. */
    boolean hasVerifiedCurrentTrackReplacement(String exactTrackId) {
        if(!enabled || !NativeFileInfoReplacementPolicy.allowsTrackId(exactTrackId))
            return false;
        long generation=epoch.get(), now=System.currentTimeMillis();
        NativeGrantContract.Grant cached=fileInfoGrantCache.get(
            exactTrackId,generation,now,FILE_INFO_GRANT_TTL_MS);
        if(cached!=null && NativeFileInfoReplacementPolicy.signedGrant(
                exactTrackId,cached,ORIGIN,now)!=null
                &&generation==epoch.get() &&enabled)return true;
        WarmGrant warm=warmGrant;
        return warm!=null && warm.owner==generation
            && exactTrackId.equals(warm.track)
            && now>=warm.atMs && now-warm.atMs<30000L
            && NativeFileInfoReplacementPolicy.signedGrant(
                exactTrackId,warm.grant,ORIGIN,now)!=null
            &&generation==epoch.get() &&enabled;
    }

    /**
     * Preserve exact-track positive presence after the short-lived audio grant
     * cache expires. The proof is accepted only while the same owner epoch is
     * enabled and the current MediaSession revision still matches.
     */
    void markCurrentCustomerSongVersionApproved(String trackId,long metadataRevision) {
        if(!enabled || metadataRevision<0L
                || !NativeFileInfoReplacementPolicy.allowsTrackId(trackId))return;
        long owner=epoch.get();
        if(!hasVerifiedCurrentTrackReplacement(trackId)
                ||owner!=epoch.get()||!enabled)return;
        ExitCallsiteWitness.markCurrentCustomerSongVersionApproved(
            this,trackId,metadataRevision,owner);
    }

    /**
     * Record presence from the exact signed grant already accepted by this
     * owner request. This deliberately does not consult the 30-second audio
     * grant cache a second time: cache expiry must not erase a verified
     * current-track presence result.
     */
    void markCurrentCustomerSongVersionApprovedFromAcceptedGrant(
            String trackId,long metadataRevision,long expectedOwner,
            NativeGrantContract.Grant acceptedGrant) {
        if(!enabled || metadataRevision<0L || expectedOwner<0L
                || expectedOwner!=epoch.get()
                || !NativeFileInfoReplacementPolicy.allowsTrackId(trackId))return;
        long requestRevision=fileInfoRequestRevision.forPublisherTrackId(trackId);
        Long pinnedRevision=fileInfoGrantRevisions.get(trackId);
        if(requestRevision!=metadataRevision || pinnedRevision==null
                || pinnedRevision.longValue()!=metadataRevision)return;
        if(NativeFileInfoReplacementPolicy.signedGrant(
                trackId,acceptedGrant,ORIGIN,System.currentTimeMillis())==null)return;
        if(expectedOwner!=epoch.get() || !enabled)return;
        ExitCallsiteWitness.markCurrentCustomerSongVersionApprovedForRevision(
            this,metadataRevision,expectedOwner);
    }

    /** The owner presses Start: the exact publisher TrackID bound to the
     * current original source must get its own verified signed grant BEFORE
     * an exact native source restart. MediaSession IDs are not publisher IDs.
     * No UI-thread wait, speculative matching or auto-start of a new song. */
    void whenCurrentTrackAudioReady(String exactTrackId,Status callback) {
        final long generation=epoch.get();
        if(!enabled || !NativeFileInfoReplacementPolicy.allowsTrackId(exactTrackId)) {
            reply(callback,"grant_unavailable",generation);return;
        }
        ExitCallsiteWitness.emitFileInfoCorrelation(exactTrackId,
            "START_GRANT_WAIT","REQUESTED");
        warmFileInfoGrantFromPublisherTrackId(exactTrackId);
        customerNetwork.execute(()->{
            FileInfoGrantCache.Pending pending=
                fileInfoGrantCache.pending(exactTrackId,generation);
            boolean completed=pending==null;
            boolean interrupted=false;
            if(pending!=null)try {
                completed=pending.await(3000L,TimeUnit.MILLISECONDS);
            } catch(InterruptedException failure) {
                interrupted=true;
                Thread.currentThread().interrupt();
            }
            boolean ready=enabled && epoch.get()==generation
                && hasVerifiedCurrentTrackReplacement(exactTrackId);
            String waitResult=ready?"GRANT_READY"
                :pending==null?"NO_PENDING_GRANT"
                :!completed?(interrupted?"PENDING_INTERRUPTED":"PENDING_TIMEOUT")
                :"GRANT_UNAVAILABLE";
            ExitCallsiteWitness.emitFileInfoCorrelation(exactTrackId,
                "START_GRANT_WAIT",waitResult);
            reply(callback,ready?"grant_ready":"grant_unavailable",generation);
        });
    }

    boolean hasSession() {
        return !session.read().optString("refresh_token").isEmpty();
    }
    boolean enabled() {return enabled;}
    boolean needsBootstrapRecheck() {return bootstrapRecheckPending && enabled;}

    /**
     * A1-479: local-only restoration of an explicitly authorized recent START.
     * Caller MUST first consume the matching one-time, helper-verified private
     * lease. No network, vendor player/cache access, tokens or unsigned URL.
     * Every audio URL remains subject to a fresh server resolve+signed grant.
     */
    boolean bootstrapAfterAuthorizedRestart() {
        if(enabled || !hasSession())return false;
        final long generation=epoch.incrementAndGet();
        bootstrapRecheckPending=true;
        bridge.startForAuthenticatedOwner();
        enabled=true;
        NativeTrackIdBetaPolicy.mark(NativeTrackIdBetaPolicy.Step.OWNER_ENABLED);
        // Bounded authority, not indefinite permission from a stored boolean.
        main.postDelayed(()->{
            if(generation==epoch.get() && bootstrapRecheckPending) {
                stop();
                ExitCallsiteWitness.emitFileInfoCorrelation("BOOTSTRAP",
                    "SERVER_RECHECK","TIMED_OUT_DISABLED");
            }
        },20000L);
        return true;
    }

    /** Re-check server entitlement on the existing worker without invalidating
     * just-bootstrapped signed-grant prefetch or incrementing its generation.
     * Any failure => CELIKOM disabled, original Yandex remains available. */
    void recheckBootstrappedStart(Status callback) {
        final long generation=epoch.get();
        if(!bootstrapRecheckPending || !enabled) {
            reply(callback,"bootstrap_unavailable",generation);
            return;
        }
        network.execute(()->{
            String result;
            String verifiedSid=null;
            try {
                if(generation!=epoch.get() || !enabled)
                    throw new IOException("owner_changed");
                if(!hasSession())throw new SessionRequired();
                JSONObject config=request("config",null,null);
                if(config.optInt("api_version")!=1 || config.optBoolean("maintenance",true)
                        ||config.optJSONObject("features")==null
                        ||!config.getJSONObject("features").optBoolean("replacements")
                        ||config.optJSONObject("incident")!=null
                          &&config.optJSONObject("incident").optBoolean("active"))
                    result="service_unavailable";
                else {
                    String bearer=access(generation);
                    JSONObject activated=request("auth/activate",new JSONObject(),bearer);
                    JSONObject entitlement=activated.optJSONObject("entitlement");
                    if(entitlement==null || !entitlement.optBoolean("allowed"))
                        result="not_entitled";
                    else {
                        try {verifiedSid=currentOwnerSessionId(generation);}
                        catch(Exception ignored) {verifiedSid=null;}
                        result="enabled";
                    }
                }
            } catch(Exception failure) {
                result=sessionRejected(failure)?"login_required":"activation_failed";
            }
            final String outcome=result;
            final String sid=verifiedSid;
            main.post(()->{
                if(generation!=epoch.get() || !bootstrapRecheckPending)return;
                bootstrapRecheckPending=false;
                if("enabled".equals(outcome) && enabled)
                    ownerSessionId=sid;
                else stop();
                if(callback!=null)callback.done(outcome);
            });
        });
    }
    long ownerEpoch() {return epoch.get();}
    private void reply(Status callback,String code,long generation) {
        if(callback==null)return;
        main.post(()->{if(epoch.get()==generation)callback.done(code);});
    }
    private void action(Status callback,OwnerOperation operation) {
        final long generation=epoch.incrementAndGet();
        network.execute(()->{
            String result;
            try { result=operation.run(generation); }
            catch(Exception failure) {result="network_or_auth_error";}
            reply(callback,result,generation);
        });
    }
    interface OwnerOperation {String run(long generation) throws Exception;}
    void login(String email,String password,Status callback) {
        if(email==null || password==null || email.trim().isEmpty()
                || password.isEmpty()) {if(callback!=null)callback.done("login_required");return;}
        // An explicit owner login invalidates any earlier audio permission.
        stop();
        action(callback,g->{
            JSONObject body=new JSONObject().put("email",email.trim())
                .put("password",password).put("installation_id",session.installation());
            JSONObject response=request("auth/login",body,null);
            if(g!=epoch.get())return "cancelled";
            if(!response.optString("access_token").isEmpty()) {
                session.save(response);
                return "signed_in";
            }
            return response.optBoolean("verification_required")
                ?"verification_required":"login_required";
        });
    }
    /**
     * Customer registration uses the same server identity and encrypted session
     * store as the already accepted login; it never enables audio by itself.
     */
    void register(String email,String password,Status callback) {
        register(email,password,"",callback);
    }

    void register(String email,String password,String referralCode,Status callback) {
        if(referralCode==null || (!referralCode.isEmpty()
                && !referralCode.matches("[a-fA-F0-9]{32}"))) {
            if(callback!=null)callback.done("invalid_referral_code");
            return;
        }
        if(email==null || password==null || email.trim().isEmpty()
                || password.length()<12 || password.length()>128) {
            if(callback!=null)callback.done("invalid_registration");
            return;
        }
        stop();
        action(callback,g->{
            JSONObject response=request("auth/register",
                new JSONObject().put("email",email.trim())
                    .put("password",password)
                    .put("installation_id",session.installation())
                    .put("referral_code",referralCode),null);
            if(g!=epoch.get())return "cancelled";
            if(response.optBoolean("verification_required")) return "verification_required";
            return "registration_unavailable";
        });
    }

    /**
     * A fresh, server-authenticated identity check for the diagnostics menu
     * and AGAIN at the export action. Never trust a cached email/role or show
     * a diagnostic control to ordinary accounts. No owner epoch change, no
     * Resolve, no audio callbacks, and no secret in UI/logging.
     */
    String verifiedAccountEmail() {return verifiedAccountEmail;}

    /** Same read-only permission predicate, applied to an auth/me payload already fetched by the panel. */
    boolean diagnosticAccessAllowedForAccount(JSONObject account) {
        JSONObject user=account==null?null:account.optJSONObject("user");
        long userId=user==null?0L:user.optLong("id",0L);
        String status=user==null?"":user.optString("status","");
        String email=user==null?"":user.optString("email","");
        verifiedAccountEmail=userId>0L&&"active".equals(status)?email:"";
        return user!=null&&NativeDiagnosticAccess.allowed(userId,status,email);
    }

    void checkDiagnosticAccess(Status callback) {
        final long generation=epoch.get();
        customerNetwork.execute(()->{
            String decision="diagnostics_denied";
            String accountEmail="";
            try {
                String token=access(generation);
                JSONObject account=request("auth/me",null,token).optJSONObject("user");
                if(account!=null && account.optLong("id",0)>0
                        && "active".equals(account.optString("status","")))
                    accountEmail=account.optString("email","");
                if(account!=null && NativeDiagnosticAccess.allowed(
                        account.optLong("id",0),
                        account.optString("status",""),
                        account.optString("email",""))) {
                    decision="diagnostics_allowed";
                }
            } catch(Exception ignored) { /* Fail closed on network/session errors. */ }
            final String result=decision;
            final String email=accountEmail;
            main.post(()->{
                if(generation==epoch.get())verifiedAccountEmail=email;
                if(callback!=null)callback.done(generation==epoch.get()
                    ?result:"diagnostics_denied");
            });
        });
    }

    /** Read-only current entitlement; unlike start(), it does NOT activate a trial. */
    void checkCustomerAccess(Status callback) {
        final long generation=epoch.get();
        customerNetwork.execute(()->{
            String decision="access_unavailable";
            try {
                JSONObject result=request("entitlement",null,access(generation));
                String reason=result.optString("reason","");
                if(result.optBoolean("allowed")) {
                    String source=result.optString("source","");
                    decision="promo".equals(source)
                        ?(result.isNull("valid_until")?"promo_lifetime":"promo_active")
                        :"subscription".equals(source)?"subscription_active"
                        :"trial".equals(source)?"trial_active":"access_allowed";
                } else {
                    decision="trial_not_started".equals(reason)?"trial_not_started"
                        :"email_unverified".equals(reason)?"email_unverified"
                        :"service_incident".equals(reason)?"service_incident"
                        :"trial_inactive".equals(reason)?"trial_inactive"
                        :"access_denied";
                }
            } catch(Exception failure) {
                decision=sessionRejected(failure)?"login_required":"access_unavailable";
            }
            final String answer=decision;
            main.post(()->{
                if(callback!=null)callback.done(generation==epoch.get()
                    ?answer:"cancelled");
            });
        });
    }

    /** Customer promo redemption uses the existing authenticated service. */
    void redeemPromo(String rawCode,Status callback) {
        String code=rawCode==null?"":rawCode.trim().toUpperCase(java.util.Locale.ROOT);
        if(!code.matches("[A-Z0-9_-]{8,64}")) {
            if(callback!=null)callback.done("invalid_promo");
            return;
        }
        final long generation=epoch.get();
        customerNetwork.execute(()->{
            String result="promo_unavailable";
            try {
                JSONObject response=request("promos/redeem",
                    new JSONObject().put("code",code),access(generation));
                result=response.optBoolean("revoked")?"promo_revoked"
                    :response.optBoolean("already_activated")?"promo_existing"
                    :"promo_activated";
            } catch(Exception failure) {
                result=sessionRejected(failure)?"login_required":"promo_unavailable";
            }
            final String decision=result;
            main.post(()->{
                if(callback!=null)callback.done(generation==epoch.get()
                    ?decision:"cancelled");
            });
        });
    }

    /**
     * Submit a missing-song suggestion via existing multipart endpoint.
     * This carries only exact TrackId and optional customer-entered labels.
     * No vendor account, local file, diagnostic data or audio is transmitted.
     */
    void requestTrack(String input,String artist,String title,Status callback) {
        requestTrack(input,artist,title,null,callback);
    }

    /** Pin a one-tap request to the exact current MediaSession snapshot. */
    void requestTrack(String input,String artist,String title,
            java.util.function.BooleanSupplier stillCurrent,Status callback) {
        String trackId=NativeYandexTrackLink.trackId(input);
        if(trackId==null || !safeLabel(artist) || !safeLabel(title)) {
            if(callback!=null)callback.done("invalid_track_request");
            return;
        }
        final String author=artist.trim();
        final String song=title.trim();
        final long generation=epoch.get();
        customerNetwork.execute(()->{
            String decision="track_request_failed";
            try {
                String token=access(generation);
                // One live snapshot/ID-B guard after token acquisition, immediately before POST.
                if(stillCurrent!=null&&!stillCurrent.getAsBoolean())
                    throw new IOException("track_changed");
                decision=submitTrackMultipart(trackId,author,song,token);
            } catch(Exception failure) {
                decision="track_changed".equals(failure.getMessage())?"track_changed"
                    :sessionRejected(failure)?"login_required":"track_request_failed";
            }
            final String result=decision;
            main.post(()->{
                if(callback!=null)callback.done(generation==epoch.get()
                    ?result:"cancelled");
            });
        });
    }

    private static boolean safeLabel(String value) {
        return value!=null && value.getBytes(StandardCharsets.UTF_8).length<=240
            && !value.matches("(?s).*[\\p{Cntrl}].*");
    }

    private String submitTrackMultipart(String trackId,String artist,String title,
            String bearer) throws Exception {
        String boundary="celikom-a1-"+java.util.UUID.randomUUID().toString();
        String[] keys={"service","track_id","artist","title"};
        String[] values={"yandex",trackId,artist,title};
        StringBuilder form=new StringBuilder();
        for(int i=0;i<keys.length;i++) {
            form.append("--").append(boundary).append("\r\n")
                .append("Content-Disposition: form-data; name=\"")
                .append(keys[i]).append("\"\r\n\r\n")
                .append(values[i]).append("\r\n");
        }
        form.append("--").append(boundary).append("--\r\n");
        byte[] body=form.toString().getBytes(StandardCharsets.UTF_8);
        if(body.length>4096)throw new IOException("request_too_large");
        HttpsURLConnection c=(HttpsURLConnection)new URL(
            ORIGIN+"/api/v1/track-requests").openConnection();
        try {
            c.setConnectTimeout(3000);
            c.setReadTimeout(3500);
            c.setInstanceFollowRedirects(false);
            c.setUseCaches(false);
            c.setRequestMethod("POST");
            c.setDoOutput(true);
            c.setRequestProperty("Accept","application/json");
            c.setRequestProperty("Authorization","Bearer "+bearer);
            c.setRequestProperty("Content-Type","multipart/form-data; boundary="+boundary);
            c.setFixedLengthStreamingMode(body.length);
            try(java.io.OutputStream out=c.getOutputStream()) {out.write(body);}
            int status=c.getResponseCode();
            if(status==401)return "login_required";
            if(status==429)return "track_request_failed";
            if(status!=202&&status!=409)return "track_request_failed";
            JSONObject response=readTrackRequestResponse(c,status);
            JSONObject state=response.optJSONObject("track_state");
            return TrackRequestResponse.resolve(status,
                response.optBoolean("duplicate",false),
                response.optString("status",""),
                response.optLong("request_id",0L),
                state==null?"":state.optString("status",""),
                state==null?"":state.optString("request_status",""),
                response.optString("error",""));
        } finally {c.disconnect();}
    }

    private static JSONObject readTrackRequestResponse(
            HttpsURLConnection connection,int status) throws IOException {
        String mime=connection.getContentType();
        if(mime==null||!mime.toLowerCase(java.util.Locale.ROOT)
                .startsWith("application/json"))throw new IOException("not_json");
        InputStream source=status>=400?connection.getErrorStream():connection.getInputStream();
        if(source==null)throw new IOException("missing_response");
        ByteArrayOutputStream bytes=new ByteArrayOutputStream();
        try(InputStream in=source) {
            byte[] part=new byte[2048];
            int n;
            while((n=in.read(part))!=-1) {
                if(bytes.size()+n>16384)throw new IOException("response_too_large");
                bytes.write(part,0,n);
            }
        }
        try {
            return new JSONObject(new String(bytes.toByteArray(),StandardCharsets.UTF_8));
        } catch(JSONException invalid) {
            throw new IOException("invalid_json_response",invalid);
        }
    }

    /** Customer data APIs do not touch the audio route or activate a trial. */
    void customerGet(String path,CustomerData callback) {
        customerGet(path,callback,null);
    }

    void customerGet(String path,CustomerData callback,
            NativeCurrentSongStatusTrace.Context trace) {
        if(!customerGetAllowed(path)) {
            if(trace!=null)ExitCallsiteWitness.emitCustomerSongStatusTrace(
                trace,"NETWORK_QUEUE","REJECTED",0L,"INVALID_REQUEST");
            if(callback!=null)callback.done(null,"invalid_request");
            return;
        }
        final long generation=epoch.get();
        final long queueEnterAt=android.os.SystemClock.elapsedRealtime();
        final boolean statusOnly=path.startsWith("tracks/version-status?service=yandex&track_id=")
            ||path.startsWith("tracks/version-status-by-metadata?service=yandex&")
            ||path.startsWith("tracks/version-status-by-metadata-batch?service=yandex&");
        if(trace!=null)ExitCallsiteWitness.emitCustomerSongStatusTrace(
            trace,"NETWORK_QUEUE","ENQUEUED",
            queueEnterAt-trace.startedAtElapsedMs,statusOnly?"STATUS_POOL":"CUSTOMER_POOL");
        (statusOnly?metadataStatusNetwork:customerNetwork).execute(()->{
            final long workerStartAt=android.os.SystemClock.elapsedRealtime();
            if(trace!=null)ExitCallsiteWitness.emitCustomerSongStatusTrace(
                trace,"NETWORK_WORKER","STARTED",workerStartAt-queueEnterAt,"POOL_WAIT");
            JSONObject data=null;
            String error="";
            long authStartedAt=android.os.SystemClock.elapsedRealtime();
            boolean authReady=false;
            long httpStartedAt=-1L;
            try {
                String token=access(generation,trace);
                authReady=true;
                if(trace!=null)ExitCallsiteWitness.emitCustomerSongStatusTrace(
                    trace,"AUTH","READY",
                    android.os.SystemClock.elapsedRealtime()-authStartedAt,"TOKEN_READY");
                httpStartedAt=android.os.SystemClock.elapsedRealtime();
                if(trace!=null)ExitCallsiteWitness.emitCustomerSongStatusTrace(
                    trace,"HTTP","STARTED",0L,"PRESENCE_QUERY");
                data=request(path,null,token);
                if(trace!=null)ExitCallsiteWitness.emitCustomerSongStatusTrace(
                    trace,"HTTP","COMPLETED",
                    android.os.SystemClock.elapsedRealtime()-httpStartedAt,"JSON_RESPONSE");
            } catch(Exception failure) {
                if(sessionRejected(failure))error="login_required";
                else if(failure instanceof HttpRejected) {
                    int http=((HttpRejected)failure).status;
                    // Codes only, not response bodies, tokens or endpoints.
                    error=http==404?"http_404":http==429?"http_429":
                        http>=500?"http_5xx":"http_rejected";
                } else error="network_or_response_error";
                if(trace!=null)ExitCallsiteWitness.emitCustomerSongStatusTrace(
                    trace,authReady?"HTTP":"AUTH","FAILED",
                    android.os.SystemClock.elapsedRealtime()
                        -(authReady?httpStartedAt:authStartedAt),
                    error.toUpperCase(java.util.Locale.ROOT));
            }
            customerReply(callback,data,error,generation,trace);
        });
    }

    private static boolean customerGetAllowed(String path) {
        return "auth/me".equals(path) || "auth/sessions".equals(path)
            || "entitlement".equals(path) || "subscription".equals(path)
            || "support".equals(path) || "config".equals(path)
            || "referrals".equals(path) || "rewards".equals(path)
            || path!=null && path.matches("support\\?page=[1-9][0-9]{0,4}")
            || path!=null && path.matches("support/[1-9][0-9]{0,17}(\\?message_page=[1-9][0-9]{0,4})?")
            || path!=null && path.matches("tracks/version-status\\?service=yandex&track_id=[1-9][0-9]{0,23}")
            // Only percent-encoded title/artist/album from the existing displayed-song
            // status consumer; no generic API URL bypass or unrestricted query suffix.
            || path!=null && path.matches("tracks/version-status-by-metadata-batch\\?service=yandex"
                +"&candidates=[A-Za-z0-9_-]{1,7800}")
            || path!=null && path.matches("tracks/version-status-by-metadata\\?service=yandex"
                +"&title=(?:[A-Za-z0-9._~!'()*-]|%[0-9A-Fa-f]{2}){1,2880}"
                +"&artist=(?:[A-Za-z0-9._~!'()*-]|%[0-9A-Fa-f]{2}){1,2880}"
                +"&album=(?:[A-Za-z0-9._~!'()*-]|%[0-9A-Fa-f]{2}){0,2880}"
                +"&duration_ms=[1-9][0-9]{3,7}");
    }

    private void customerReply(CustomerData callback,JSONObject data,
            String error,long generation) {
        customerReply(callback,data,error,generation,null);
    }

    private void customerReply(CustomerData callback,JSONObject data,
            String error,long generation,NativeCurrentSongStatusTrace.Context trace) {
        if(callback==null) {
            if(trace!=null)ExitCallsiteWitness.emitCustomerSongStatusTrace(
                trace,"MAIN_CALLBACK","SKIPPED",0L,"NO_CALLBACK");
            return;
        }
        final JSONObject safeData=data;
        final String safeError=error;
        final long mainPostAt=android.os.SystemClock.elapsedRealtime();
        if(trace!=null)ExitCallsiteWitness.emitCustomerSongStatusTrace(
            trace,"MAIN_CALLBACK_QUEUE","POSTED",0L,"MAIN_HANDLER");
        boolean posted=main.post(()->{
            long callbackAt=android.os.SystemClock.elapsedRealtime();
            if(generation!=epoch.get()) {
                if(trace!=null)ExitCallsiteWitness.emitCustomerSongStatusTrace(
                    trace,"MAIN_CALLBACK","STALE_GENERATION",callbackAt-mainPostAt,
                    "OWNER_EPOCH_CHANGED");
                callback.done(null,"cancelled");
            } else {
                if(trace!=null)ExitCallsiteWitness.emitCustomerSongStatusTrace(
                    trace,"MAIN_CALLBACK","DELIVERED",callbackAt-mainPostAt,
                    "MAIN_HANDLER");
                callback.done(safeData,safeError);
            }
        });
        if(!posted&&trace!=null)ExitCallsiteWitness.emitCustomerSongStatusTrace(
            trace,"MAIN_CALLBACK_QUEUE","REJECTED",0L,"MAIN_HANDLER_REJECTED");
    }

    /** A user may revoke ONLY their own noncurrent session via the API. */
    /** Existing owner-controlled referral creation; no new billing entitlement. */
    void createCustomerReferral(CustomerData callback) {
        final long generation=epoch.get();
        customerNetwork.execute(()->{
            JSONObject response=null;
            String error="";
            try {
                response=request("referrals/code",new JSONObject(),access(generation));
            }catch(Exception failure) {
                error=sessionRejected(failure)?"login_required":"referrals_unavailable";
            }
            customerReply(callback,response,error,generation);
        });
    }

    void customerPublicConfig(CustomerData callback) {
        final long generation=epoch.get();
        customerNetwork.execute(()->{
            JSONObject response=null;
            String error="";
            try {response=request("config",null,null);}
            catch(Exception ignored) {error="config_unavailable";}
            customerReply(callback,response,error,generation);
        });
    }

    void revokeCustomerSession(long id,CustomerData callback) {
        if(id<=0) {
            if(callback!=null)callback.done(null,"invalid_request");
            return;
        }
        final long generation=epoch.get();
        customerNetwork.execute(()->{
            JSONObject response=null;
            String error="";
            try {
                response=request("auth/sessions/revoke",
                    new JSONObject().put("session_id",id),access(generation));
            }catch(Exception failure) {
                error=sessionRejected(failure)?"login_required":"network_or_response_error";
            }
            customerReply(callback,response,error,generation);
        });
    }

    /** Use the installed CELIKOM version just like the existing panel footer.
     * If unavailable, keep the old ticket path rather than invent a version. */
    private String supportVersion() {
        try {
            long code=supportContext.getPackageManager().getPackageInfo(
                supportContext.getPackageName(),0).getLongVersionCode();
            return code>=24025628L?NativeOwnerUpdateCenter.displayVersion(code):null;
        }catch(Exception unavailable){return null;}
    }

    private void attachSupportEvidence(JSONObject request,boolean song,
            NativeCurrentSong.Snapshot pinned,long generation) throws Exception {
        String version=supportVersion();
        JSONObject evidence=null;
        if(version!=null&&(!song||pinned!=null)) {
            try {
                evidence=ExitCallsiteWitness.collectSupportEvidence(
                    supportContext,this,pinned,generation);
            }catch(Exception unavailable) {
                // Optional evidence must not prevent ordinary support delivery.
            }
        }
        NativeSupportEvidence.attach(request,evidence,song,version);
        if(generation!=epoch.get())throw new IOException("owner_changed");
    }

    /** Extension-parity song report to the same support inbox; no raw diagnostics. */
    void customerSupportSong(String message,String suppliedTrack,String category,
            CustomerData callback) {
        String trackId=NativeYandexTrackLink.trackId(suppliedTrack);
        if(trackId==null || !java.util.Arrays.asList(
                "not_replacing","wrong_version","audio_issue","other").contains(category)
                || message==null || message.trim().length()<3
                || message.getBytes(StandardCharsets.UTF_8).length>6000) {
            if(callback!=null)callback.done(null,"invalid_request");
            return;
        }
        final String body=message.trim();
        final long generation=epoch.get();
        customerNetwork.execute(()->{
            JSONObject response=null;
            String error="";
            try {
                JSONObject track=new JSONObject().put("id",trackId)
                    .put("title","").put("artist","").put("album","");
                JSONObject report=new JSONObject().put("category",category)
                    .put("track",track).put("version","1.0.0")
                    .put("diagnostics",new JSONObject());
                JSONObject requestBody=new JSONObject().put("kind","song")
                    .put("message",body)
                    .put("request_key",java.util.UUID.randomUUID().toString())
                    .put("report",report);
                attachSupportEvidence(requestBody,true,null,generation);
                response=request("support",requestBody,access(generation));
            }catch(Exception failure) {
                error=sessionRejected(failure)?"login_required":"support_unavailable";
            }
            customerReply(callback,response,error,generation);
        });
    }

    /** Song support uses the same pinned ID and metadata as the visible track. */
    void customerSupportSong(String message,NativeCurrentSong.Snapshot song,
            String category,NativeCurrentSong.State songState,
            java.util.function.BooleanSupplier stillCurrent,
            CustomerData callback) {
        String trackId=song==null?null:NativeYandexTrackLink.trackId(song.id);
        if(trackId==null||song==null||!safeLabel(song.title)||!safeLabel(song.artist)
                ||!safeLabel(song.album)
                ||!java.util.Arrays.asList(
                    "not_replacing","wrong_version","audio_issue","other").contains(category)
                ||message==null||message.trim().length()<3
                ||message.getBytes(StandardCharsets.UTF_8).length>6000) {
            if(callback!=null)callback.done(null,"invalid_request");
            return;
        }
        final String body=message.trim();
        final long generation=epoch.get();
        customerNetwork.execute(()->{
            JSONObject response=null;
            String error="";
            try {
                if(stillCurrent!=null&&!stillCurrent.getAsBoolean())
                    throw new IOException("track_changed");
                String token=access(generation);
                if(stillCurrent!=null&&!stillCurrent.getAsBoolean())
                    throw new IOException("track_changed");
                JSONObject track=new JSONObject().put("id",trackId)
                    .put("title",song.title).put("artist",song.artist)
                    .put("album",song.album);
                // Extension-parity report: bounded categorical state only.
                // Never attach email, tokens, raw logs or audio bytes.
                JSONObject diagnostics=new JSONObject()
                    .put("enabled",enabled())
                    .put("phase",songState==null?"UNKNOWN":
                        "working".equals(songState.connectionStatus)?"READY":
                        "connecting".equals(songState.connectionStatus)?"CONNECTING":
                        "error".equals(songState.connectionStatus)?"ERROR":"STOPPED")
                    .put("controllerPresent",songState!=null&&songState.song!=null)
                    .put("durationMs",song.durationMs);
                JSONObject report=new JSONObject().put("category",category)
                    .put("track",track).put("version","1.0.0")
                    .put("diagnostics",diagnostics);
                JSONObject requestBody=new JSONObject().put("kind","song")
                    .put("message",body)
                    .put("request_key",java.util.UUID.randomUUID().toString())
                    .put("report",report);
                attachSupportEvidence(requestBody,true,song,generation);
                if(stillCurrent!=null&&!stillCurrent.getAsBoolean())
                    throw new IOException("track_changed");
                response=request("support",requestBody,token);
            }catch(Exception failure) {
                error="track_changed".equals(failure.getMessage())?"track_changed"
                    :sessionRejected(failure)?"login_required":"support_unavailable";
            }
            customerReply(callback,response,error,generation);
        });
    }

    void customerSupport(String message,CustomerData callback) {
        if(message==null || message.trim().length()<3
                || message.getBytes(StandardCharsets.UTF_8).length>6000) {
            if(callback!=null)callback.done(null,"invalid_request");
            return;
        }
        final String body=message.trim();
        final long generation=epoch.get();
        customerNetwork.execute(()->{
            JSONObject result=null;
            String error="";
            try {
                JSONObject requestBody=new JSONObject()
                    .put("kind","general")
                    .put("message",body)
                    .put("request_key",java.util.UUID.randomUUID().toString());
                attachSupportEvidence(requestBody,false,null,generation);
                result=request("support",requestBody,access(generation));
            } catch(Exception failure) {
                error=sessionRejected(failure)?"login_required"
                    :failure instanceof HttpRejected
                        && ((HttpRejected)failure).status==429?"rate_limited"
                    :"support_unavailable";
            }
            customerReply(callback,result,error,generation);
        });
    }

    /** Remote revoke attempted once; local credentials ALWAYS cleared. */
    void logout(Status callback) {
        JSONObject before=session.read();
        String refresh=before.optString("refresh_token","");
        String installation=session.installation();
        stop();
        session.clear();
        final long generation=epoch.get();
        customerNetwork.execute(()->{
            String outcome="signed_out_local";
            if(refresh.matches("[a-f0-9]{64}")) {
                try {
                    request("auth/logout",new JSONObject()
                        .put("refresh_token",refresh)
                        .put("installation_id",installation),null);
                    outcome="signed_out";
                }catch(Exception ignored) { /* Remote revoke is not guaranteed. */ }
            }
            reply(callback,outcome,generation);
        });
    }

    void requestPasswordReset(String email,Status callback) {
        if(!validCustomerEmail(email)){
            if(callback!=null)callback.done("invalid_email");
            return;
        }
        action(callback,g->{
            request("auth/request-reset",
                new JSONObject().put("email",email.trim()),null);
            return "reset_requested";
        });
    }

    void confirmPasswordReset(String email,String code,String newPassword,
            Status callback) {
        if(!validCustomerEmail(email) || code==null || !code.matches("[0-9]{6}")
                || newPassword==null || newPassword.length()<12
                || newPassword.length()>128){
            if(callback!=null)callback.done("invalid_reset");
            return;
        }
        action(callback,g->{
            request("auth/reset-password",
                new JSONObject().put("email",email.trim())
                    .put("code",code)
                    .put("new_password",newPassword),null);
            return "password_reset";
        });
    }

    void resendVerification(String email,String password,Status callback) {
        if(!validCustomerEmail(email) || password==null || password.isEmpty()){
            if(callback!=null)callback.done("invalid_request");
            return;
        }
        action(callback,g->{
            JSONObject response=request("auth/resend-verification",
                new JSONObject().put("email",email.trim())
                    .put("password",password)
                    .put("installation_id",session.installation()),null);
            return response.optBoolean("verification_required")
                ?"verification_resent":"verification_unavailable";
        });
    }

    private static boolean validCustomerEmail(String email) {
        return email!=null && email.length()<=254
            && email.trim().matches("[^\\s@]+@[^\\s@]+\\.[^\\s@]+");
    }

    /**
     * Server config and entitlement are rechecked before submitting a user
     * selected MP3. The file is spooled from SAF off the main thread.
     */
    void customerUpload(android.content.Context context,android.net.Uri uri,
            NativeCustomerUpload.Metadata metadata,CustomerData callback) {
        customerUpload(context,uri,metadata,null,callback);
    }

    /** Bound the upload to the same current-song revision selected before file picking. */
    void customerUpload(android.content.Context context,android.net.Uri uri,
            NativeCustomerUpload.Metadata metadata,
            java.util.function.BooleanSupplier stillCurrent,CustomerData callback) {
        customerUpload(context,uri,metadata,stillCurrent,null,callback);
    }

    /** Progress is display-only, tied to the same owner epoch and song. */
    void customerUpload(android.content.Context context,android.net.Uri uri,
            NativeCustomerUpload.Metadata metadata,
            java.util.function.BooleanSupplier stillCurrent,
            NativeCustomerUpload.Progress progress,CustomerData callback) {
        final long generation=epoch.get();
        final android.content.Context app=context.getApplicationContext();
        customerNetwork.execute(()->{
            JSONObject payload=null;
            String error="";
            try {
                if(stillCurrent!=null&&!stillCurrent.getAsBoolean())
                    throw new IOException("cancelled");
                String token=access(generation);
                if(stillCurrent!=null&&!stillCurrent.getAsBoolean())
                    throw new IOException("cancelled");
                JSONObject config=request("config",null,null);
                if(!config.optBoolean("upload_enabled")) {
                    error="uploads_disabled";
                } else {
                    JSONObject entitlement=request("entitlement",null,token);
                    if(!entitlement.optBoolean("allowed"))error="access_denied";
                    else {
                        long configured=config.optLong("max_upload_size",0);
                        if(generation!=epoch.get()
                                ||stillCurrent!=null&&!stillCurrent.getAsBoolean())
                            error="cancelled";
                        else payload=NativeCustomerUpload.send(app,uri,metadata,token,configured,
                            ()->generation==epoch.get()
                                &&(stillCurrent==null||stillCurrent.getAsBoolean()),
                            (stage,percent)->{
                                if(progress!=null && generation==epoch.get()
                                        &&(stillCurrent==null||stillCurrent.getAsBoolean()))
                                    progress.changed(stage,percent);
                            });
                    }
                }
            } catch(Exception failure) {
                if(sessionRejected(failure))error="login_required";
                else if(failure instanceof IOException
                        && failure.getMessage()!=null
                        && java.util.Arrays.asList("invalid_file","mp3_required",
                            "audio_format_required","file_permission_denied","upload_too_large",
                            "invalid_mp3","invalid_audio","file_unavailable","uploads_disabled","access_denied",
                            "track_pending","rate_limited","upload_failed",
                            "invalid_upload_metadata","cancelled").contains(failure.getMessage()))
                    error=failure.getMessage();
                else error="upload_failed";
            }
            customerReply(callback,payload,error,generation);
        });
    }

    void verify(String email,String code,Status callback) {
        if(email==null || email.trim().isEmpty() || code==null || code.trim().isEmpty())
            {if(callback!=null)callback.done("verification_required");return;}
        stop();
        action(callback,g->{
            JSONObject response=request("auth/verify-email",
                new JSONObject().put("email",email.trim()).put("code",code.trim())
                    .put("installation_id",session.installation()),null);
            if(g!=epoch.get())return "cancelled";
            session.save(response);
            return "signed_in";
        });
    }
    // Only fixed outcome categories leave the owner control plane. Never
    // expose response text, credentials, token values, or exception messages.
    static final class TrackRequestResponse {
        private TrackRequestResponse() {}
        static String resolve(int httpStatus,boolean duplicate,String responseStatus,
                long requestId,String audioStatus,String requestStatus,String error) {
            String result=responseStatus==null?"":responseStatus;
            String audio=audioStatus==null?"":audioStatus;
            String request=requestStatus==null?"":requestStatus;
            String failure=error==null?"":error;
            if(httpStatus==401)return "login_required";
            if(httpStatus==429)return "track_request_failed";
            if(httpStatus==409) {
                if("track_already_approved".equals(failure)
                        ||"already_approved".equals(failure))return "track_already_approved";
                if("track_pending".equals(failure))return "track_audio_pending";
                return "track_request_failed";
            }
            if(httpStatus!=202||requestId<=0L)return "track_request_failed";
            if(duplicate) {
                if("approved".equals(audio))return "track_already_approved";
                if("pending".equals(audio))return "track_audio_pending";
                if("pending".equals(request))return "track_pending";
                if("reviewed".equals(request))return "track_reviewed";
                return "track_request_failed";
            }
            if("pending".equals(result)&&"none".equals(audio)&&"pending".equals(request))
                return "track_request_submitted";
            return "track_request_failed";
        }
    }

    private static final class HttpRejected extends IOException {
        final int status;
        HttpRejected(int status) {super("http_rejected");this.status=status;}
    }
    private static final class SessionRequired extends IOException {
        SessionRequired() {super("login_required");}
    }
    private static boolean sessionRejected(Exception failure) {
        return failure instanceof SessionRequired
            || failure instanceof HttpRejected && ((HttpRejected)failure).status==401;
    }
    void start(Status callback) {
        clearWarmPrefetchState();
        action(callback,g->{
            if(!hasSession())return "login_required";
            JSONObject config;
            try {config=request("config",null,null);}
            catch(Exception failure) {return "config_failed";}
            if(config.optInt("api_version")!=1 || config.optBoolean("maintenance",true)
                    || config.optJSONObject("features")==null
                    || !config.getJSONObject("features").optBoolean("replacements")
                    || config.optJSONObject("incident")!=null
                        && config.optJSONObject("incident").optBoolean("active"))
                return "service_unavailable";
            String bearer;
            try {bearer=access(g);}
            catch(Exception failure) {
                return sessionRejected(failure)?"login_required":"refresh_failed";
            }
            JSONObject activated;
            try {activated=request("auth/activate",new JSONObject(),bearer);}
            catch(Exception failure) {
                return sessionRejected(failure)?"login_required":"activation_failed";
            }
            JSONObject entitlement=activated.optJSONObject("entitlement");
            if(entitlement==null || !entitlement.optBoolean("allowed"))
                return "not_entitled";
            // Cache only the numeric ID of the exact session that authenticated
            // this access token. Refresh keeps the same session row; Stop clears it.
            try { ownerSessionId=currentOwnerSessionId(g); }
            catch(Exception unavailable) { ownerSessionId=null; }
            // The owner lifecycle is activated only after a current authorized
            // server response, never merely because a token was saved locally.
            main.post(()->{
                if(g==epoch.get() && !enabled) {
                    bridge.startForAuthenticatedOwner();
                    enabled=true;
                    NativeTrackIdBetaPolicy.mark(
                        NativeTrackIdBetaPolicy.Step.OWNER_ENABLED);
                }
            });
            return "enabled";
        });
    }
    void stop() {
        epoch.incrementAndGet();
        bootstrapRecheckPending=false;
        clearWarmPrefetchState();
        ownerSessionId=null;
        verifiedAccountEmail="";
        enabled=false;
        bridge.stopForAuthenticatedOwner();
        Native120LiveChildFactory120.invalidate();
        ExitCallsiteWitness.revokeOwnerDecodedAudio();
        // Current native decoder/source is not rewritten mid-song.
    }
    private synchronized String access(long generation) throws Exception {
        return access(generation,null);
    }

    private synchronized String access(long generation,
            NativeCurrentSongStatusTrace.Context trace) throws Exception {
        if(generation!=epoch.get())throw new IOException("owner_changed");
        JSONObject stored=session.read();
        String refresh=stored.optString("refresh_token");
        if(!refresh.matches("[a-f0-9]{64}"))throw new SessionRequired();
        if(stored.optLong("access_until_ms")<System.currentTimeMillis()+30000) {
            long refreshStartedAt=android.os.SystemClock.elapsedRealtime();
            if(trace!=null)ExitCallsiteWitness.emitCustomerSongStatusTrace(
                trace,"AUTH_REFRESH","STARTED",0L,"ACCESS_TOKEN_EXPIRING");
            try {
                JSONObject newSession=request("auth/refresh",
                    new JSONObject().put("refresh_token",refresh)
                        .put("installation_id",session.installation()),null);
                if(generation!=epoch.get())throw new IOException("owner_changed");
                session.save(newSession);
                stored=newSession;
                if(trace!=null)ExitCallsiteWitness.emitCustomerSongStatusTrace(
                    trace,"AUTH_REFRESH","COMPLETED",
                    android.os.SystemClock.elapsedRealtime()-refreshStartedAt,
                    "TOKEN_REFRESHED");
            } catch(Exception failure) {
                if(trace!=null)ExitCallsiteWitness.emitCustomerSongStatusTrace(
                    trace,"AUTH_REFRESH","FAILED",
                    android.os.SystemClock.elapsedRealtime()-refreshStartedAt,
                    "REFRESH_FAILED");
                throw failure;
            }
        }
        String token=stored.optString("access_token");
        if(!token.matches("[a-f0-9]{64}"))throw new SessionRequired();
        return token;
    }
    private JSONObject request(String path,JSONObject body,String bearer) throws Exception {
        HttpsURLConnection c=(HttpsURLConnection)new URL(
            ORIGIN+"/api/v1/"+path).openConnection();
        try {
            c.setConnectTimeout(3000);
            c.setReadTimeout(3500);
            c.setInstanceFollowRedirects(false);
            c.setUseCaches(false);
            c.setRequestProperty("Accept","application/json");
            c.setRequestProperty("Cache-Control","no-store");
            if(bearer!=null)c.setRequestProperty("Authorization","Bearer "+bearer);
            if(body!=null) {
                byte[] payload=body.toString().getBytes(StandardCharsets.UTF_8);
                if(payload.length>8192)throw new IOException("request_too_large");
                c.setRequestMethod("POST");
                c.setDoOutput(true);
                c.setRequestProperty("Content-Type","application/json");
                c.setFixedLengthStreamingMode(payload.length);
                try(java.io.OutputStream out=c.getOutputStream()){out.write(payload);}
            }
            int status=c.getResponseCode();
            if(status<200 || status>=300)throw new HttpRejected(status);
            String mime=c.getContentType();
            if(mime==null || !mime.toLowerCase(java.util.Locale.ROOT)
                    .startsWith("application/json"))throw new IOException("not_json");
            ByteArrayOutputStream bytes=new ByteArrayOutputStream();
            try(InputStream in=c.getInputStream()) {
                byte[] part=new byte[2048];
                int n;
                while((n=in.read(part))!=-1){
                    if(bytes.size()+n>65536)throw new IOException("response_too_large");
                    bytes.write(part,0,n);
                }
            }
            return new JSONObject(new String(bytes.toByteArray(),StandardCharsets.UTF_8));
        } finally {c.disconnect();}
    }
    /**
     * Explicit owner-only trackId BETA for the IDs allowlisted by
     * NativeTrackIdBetaPolicy. The signed ID is already bound to THIS original Track/Album/source Java object lineage.
     * CELIKOM server album/edition are not publisher identity evidence.
     */
    void requestForTrackIdBeta(long generation,Object originalTrack,
            Object originalAlbum,Object originalSource,String publisherTrackId) {
        if(!enabled || !NativeTrackIdBetaPolicy.allows(publisherTrackId))return;
        NativeTrackIdBetaPolicy.mark(NativeTrackIdBetaPolicy.Step.OWNER_RESOLVE_REQUEST);
        final long owner=epoch.get();
        WarmGrant ready=warmGrant;
        long now=System.currentTimeMillis();
        if(ready!=null && ready.owner==owner
                && publisherTrackId.equals(ready.track)
                && now>=ready.atMs && now-ready.atMs<30000
                && validTrialGrant(publisherTrackId,ready.grant)) {
            // Fast synchronous path: same signed, previously range-checked grant.
            offerExactBeta(generation,originalTrack,originalAlbum,originalSource,
                publisherTrackId,ready.grant);
            return;
        }
        network.execute(()->{
            if(!enabled || owner!=epoch.get() || bridge.generation()!=generation) {
                NativeTrackIdBetaPolicy.mark(
                    NativeTrackIdBetaPolicy.Step.OWNER_SOURCE_WINDOW_CLOSED);
                return;
            }
            try {
                WarmGrant warmed=warmGrant;
                NativeGrantContract.Grant grant;
                boolean verified=warmed!=null && warmed.owner==owner
                    && publisherTrackId.equals(warmed.track)
                    && System.currentTimeMillis()>=warmed.atMs
                    && System.currentTimeMillis()-warmed.atMs<30000;
                if(verified) {
                    grant=warmed.grant;
                } else {
                    JSONObject response=request(
                        "resolve?audio_formats=mp3,m4a&service=yandex&track_id="
                            +publisherTrackId,null,access(owner));
                    if(!approvedAudio(response))return;
                    grant=readTrialGrant(publisherTrackId,response);
                    if(grant==null)return;
                }
                if(!validTrialGrant(publisherTrackId,grant))return;
                if(!verified && !verifiedRange(grant.audioUrl,grant.mimeType))return;
                if(!enabled || owner!=epoch.get()
                        || bridge.generation()!=generation) {
                    NativeTrackIdBetaPolicy.mark(
                        NativeTrackIdBetaPolicy.Step.OWNER_SOURCE_WINDOW_CLOSED);
                    return;
                }
                offerExactBeta(generation,originalTrack,originalAlbum,
                    originalSource,publisherTrackId,grant);
            } catch(Exception failure) {
                markResolveFailure(failure);
            }
        });
    }

    /**
     * Only the EXISTING certified triple/source caller may invoke this method.
     * An arbitrary server album/edition never certifies the Yandex source.
     */
    void requestForCertifiedSource(long generation,Object originalTrack,
            Object originalAlbum,Object originalSource,String originalTrackId,
            String originalAlbumId,String originalEditionId,long originalDurationMs) {
        if(!enabled || !NativeGrantContract.isExactTrackId(originalTrackId)
                || originalAlbumId==null || originalEditionId==null
                || originalDurationMs<=0)return;
        final long owner=epoch.get();
        network.execute(()->{
            try {
                if(!enabled || owner!=epoch.get()
                        || bridge.generation()!=generation)return;
                WarmGrant preflight=warmGrant;
                boolean prewarmed=preflight!=null && preflight.owner==owner
                    && preflight.track.equals(originalTrackId)
                    && System.currentTimeMillis()-preflight.atMs<30000;
                NativeGrantContract.Grant grant;
                if(prewarmed) {
                    grant=preflight.grant;
                } else {
                    JSONObject resolved=request(
                        "resolve?audio_formats=mp3,m4a&service=yandex&track_id="
                        +originalTrackId,null,access(owner));
                    if(!approvedAudio(resolved))return;
                    grant=readGrant(resolved);
                }
                long now=System.currentTimeMillis();
                if(!NativeGrantContract.isAcceptable(grant,originalTrackId,
                        originalAlbumId,originalEditionId,originalDurationMs,ORIGIN,now)
                        || !prewarmed && !verifyAudioRange(grant.audioUrl,grant.mimeType))return;
                if(!enabled || owner!=epoch.get() || bridge.generation()!=generation
                        || !bridge.isSuccessfulOriginalSource(generation,originalTrack,
                            originalAlbum,originalSource))return;
                // The exact current owner session ID is independently fetched
                // from the authenticated sessions endpoint; do not copy sid
                // out of the signed audio URL and thereby validate itself.
                String currentSid=ownerSessionId;
                if(currentSid==null)try {
                    currentSid=currentOwnerSessionId(owner);
                } catch(Exception unavailable) { currentSid=null; }
                boolean sealedFileReady=
                    ExitCallsiteWitness.materializeNative120OwnerApprovedFile(
                        generation,originalTrack,originalAlbum,originalSource,
                        originalTrackId,originalAlbumId,originalEditionId,
                        originalDurationMs,grant,currentSid);
                // Never retain an offer that could become admissible after a
                // future read-only-gate change unless the exact file is sealed.
                if(!sealedFileReady)return;
                NativeSourceGate.Candidate candidate=new NativeSourceGate.Candidate(
                    originalTrackId,originalAlbumId,originalEditionId,
                    true,true,true,true,true,true);
                if(bridge.offerAuthenticatedApprovedAudio(generation,originalTrack,
                        originalAlbum,originalSource,candidate,grant,ORIGIN,
                        originalDurationMs))
                    ExitCallsiteWitness.approvedOwnerDecodedAudio(grant,generation);
            } catch(Exception ignored) {
                // Any failure => original. Never log signed URL or credentials.
            }
        });
    }
    private String currentOwnerSessionId(long owner) throws Exception {
        JSONObject response=request("auth/sessions",null,access(owner));
        org.json.JSONArray sessions=response.optJSONArray("sessions");
        if(sessions==null)return null;
        String current=null;
        for(int i=0;i<sessions.length();i++) {
            JSONObject item=sessions.optJSONObject(i);
            if(item==null || !item.optBoolean("current"))continue;
            long id=item.optLong("id",0L);
            if(id<=0 || current!=null)return null;
            current=Long.toString(id);
        }
        return current;
    }
    private static boolean approvedAudio(JSONObject response) {
        boolean found=response.optBoolean("found");
        boolean legacy=NativeTrackIdBetaPolicy.legacyAuthenticatedPositiveResolve(
            found,response.has("approved"),response.has("entitled"),
            response.optString("audio_url",""));
        boolean approved=response.optBoolean("approved",legacy);
        boolean entitled=response.optBoolean("entitled",legacy);
        String mime=response.optString("mime_type","");
        boolean supportedMime="audio/mpeg".equals(mime) || "audio/mp4".equals(mime);
        if(!found)NativeTrackIdBetaPolicy.mark(NativeTrackIdBetaPolicy.Step.OWNER_RESOLVE_NOT_FOUND);
        else if(!approved)NativeTrackIdBetaPolicy.mark(NativeTrackIdBetaPolicy.Step.OWNER_RESOLVE_NOT_APPROVED_FLAG);
        else if(!entitled)NativeTrackIdBetaPolicy.mark(NativeTrackIdBetaPolicy.Step.OWNER_RESOLVE_NOT_ENTITLED);
        else if(!supportedMime)NativeTrackIdBetaPolicy.mark(NativeTrackIdBetaPolicy.Step.OWNER_RESOLVE_UNSUPPORTED_MIME);
        else if("audio/mpeg".equals(mime))NativeTrackIdBetaPolicy.mark(NativeTrackIdBetaPolicy.Step.OWNER_RESOLVE_MPEG);
        else NativeTrackIdBetaPolicy.mark(NativeTrackIdBetaPolicy.Step.OWNER_RESOLVE_MP4);
        boolean ok=found && approved && entitled && supportedMime;
        NativeTrackIdBetaPolicy.mark(ok ? NativeTrackIdBetaPolicy.Step.OWNER_RESOLVE_APPROVED
            : NativeTrackIdBetaPolicy.Step.OWNER_RESOLVE_NOT_APPROVED);
        return ok;
    }
    private static boolean validTrialGrant(String id,NativeGrantContract.Grant grant) {
        boolean ok=NativeTrackIdBetaPolicy.signedTrialGrant(
            id,grant,ORIGIN,System.currentTimeMillis())!=null;
        if(ok)NativeTrackIdBetaPolicy.mark(
            NativeTrackIdBetaPolicy.Step.OWNER_SIGNED_GRANT_VALID);
        else NativeTrackIdBetaPolicy.mark(
            NativeTrackIdBetaPolicy.Step.OWNER_RESPONSE_INVALID);
        return ok;
    }
    private static boolean validFileInfoTrialGrant(
            String id,NativeGrantContract.Grant grant) {
        boolean ok=NativeFileInfoReplacementPolicy.signedGrant(
            id,grant,ORIGIN,System.currentTimeMillis())!=null;
        if(ok)NativeTrackIdBetaPolicy.mark(
            NativeTrackIdBetaPolicy.Step.OWNER_SIGNED_GRANT_VALID);
        else NativeTrackIdBetaPolicy.mark(
            NativeTrackIdBetaPolicy.Step.OWNER_RESPONSE_INVALID);
        return ok;
    }
    private static boolean verifiedRange(String url,String mimeType) {
        boolean ok=verifyAudioRange(url,mimeType);
        NativeTrackIdBetaPolicy.mark(ok ? NativeTrackIdBetaPolicy.Step.OWNER_AUDIO_RANGE_VALID
            : NativeTrackIdBetaPolicy.Step.OWNER_AUDIO_RANGE_REJECTED);
        if(ok) {
            NativeTrackIdBetaPolicy.mark(NativeTrackIdBetaPolicy.Step.SIGNED_AUDIO_READY);
            if("audio/mpeg".equals(mimeType))
                NativeTrackIdBetaPolicy.mark(NativeTrackIdBetaPolicy.Step.SIGNED_MPEG_READY);
        }
        return ok;
    }
    private void offerExactBeta(long generation,Object originalTrack,Object originalAlbum,
            Object originalSource,String publisherTrackId,NativeGrantContract.Grant grant) {
        if(bridge.offerLimitedBetaSignedAudio(generation,originalTrack,
                originalAlbum,originalSource,publisherTrackId,grant,ORIGIN)) {
            ExitCallsiteWitness.approvedOwnerDecodedAudio(grant,generation);
        } else {
            NativeTrackIdBetaPolicy.mark(
                NativeTrackIdBetaPolicy.Step.OWNER_OFFER_REJECTED);
        }
    }
    private static void markResolveFailure(Exception failure) {
        NativeTrackIdBetaPolicy.mark(
            NativeTrackIdBetaPolicy.Step.OWNER_NETWORK_OR_RESPONSE_ERROR);
        // Only bounded failure categories, never exception messages / URLs.
        NativeTrackIdBetaPolicy.mark(failure instanceof JSONException
            ?NativeTrackIdBetaPolicy.Step.OWNER_RESOLVE_JSON_INVALID
            :failure instanceof IOException
                ?NativeTrackIdBetaPolicy.Step.OWNER_RESOLVE_TRANSPORT_ERROR
                :NativeTrackIdBetaPolicy.Step.OWNER_RESOLVE_CONSTRUCTION_ERROR);
    }
    private static NativeGrantContract.Grant readTrialGrant(
            String requestedTrackId,JSONObject response) throws JSONException {
        java.util.Map<String,Object> fields=new java.util.HashMap<>();
        java.util.Iterator<String> keys=response.keys();
        while(keys.hasNext()) {
            String key=keys.next();
            Object value=response.get(key);
            fields.put(key,value==JSONObject.NULL?null:value);
        }
        NativeGrantContract.Grant grant=NativeTrackIdBetaPolicy.parseTrialResolve(
            requestedTrackId,fields,ORIGIN);
        if(grant==null)NativeTrackIdBetaPolicy.mark(
            NativeTrackIdBetaPolicy.Step.OWNER_RESOLVE_JSON_INVALID);
        else if(!response.has("track_id"))NativeTrackIdBetaPolicy.mark(
            NativeTrackIdBetaPolicy.Step.OWNER_LEGACY_REQUEST_BOUND);
        return grant;
    }
    private static NativeGrantContract.Grant readFileInfoTrialGrant(
            String requestedTrackId,JSONObject response) throws JSONException {
        java.util.Map<String,Object> fields=new java.util.HashMap<>();
        java.util.Iterator<String> keys=response.keys();
        while(keys.hasNext()) {
            String key=keys.next();
            Object value=response.get(key);
            fields.put(key,value==JSONObject.NULL?null:value);
        }
        NativeGrantContract.Grant grant=NativeFileInfoReplacementPolicy.parseResolve(
            requestedTrackId,fields,ORIGIN);
        if(grant==null)NativeTrackIdBetaPolicy.mark(
            NativeTrackIdBetaPolicy.Step.OWNER_RESOLVE_JSON_INVALID);
        else if(!response.has("track_id"))NativeTrackIdBetaPolicy.mark(
            NativeTrackIdBetaPolicy.Step.OWNER_LEGACY_REQUEST_BOUND);
        return grant;
    }
    private static NativeGrantContract.Grant readGrant(JSONObject resolved)
            throws Exception {
        // Never fabricate approval from an explicit false/null response.
        // In deployed v1, both fields are absent and the authenticated
        // session-bound signed ticket is the equivalent positive evidence.
        boolean legacy=NativeTrackIdBetaPolicy.legacyAuthenticatedPositiveResolve(
            resolved.optBoolean("found"),resolved.has("approved"),
            resolved.has("entitled"),resolved.optString("audio_url",""));
        boolean approved=legacy || resolved.getBoolean("approved");
        boolean entitled=legacy || resolved.getBoolean("entitled");
        URI url=new URI(ORIGIN).resolve(resolved.getString("audio_url"));
        return new NativeGrantContract.Grant(
            resolved.getString("track_id"),resolved.optString("album_id",""),
            resolved.optString("edition_id",""),resolved.getLong("duration_ms"),
            resolved.getLong("version"),approved,
            entitled,url.toString(),
            Math.multiplyExact(resolved.getLong("expires_at"),1000),
            resolved.getString("mime_type"));
    }
    private static boolean verifyAudioRange(String url,String mimeType) {
        if(!"audio/mpeg".equals(mimeType) && !"audio/mp4".equals(mimeType))return false;
        HttpsURLConnection c=null;
        try {
            c=(HttpsURLConnection)new URL(url).openConnection();
            c.setConnectTimeout(2200); c.setReadTimeout(2200);
            c.setInstanceFollowRedirects(false); c.setUseCaches(false);
            c.setRequestProperty("Range","bytes=0-4095");
            c.setRequestProperty("Accept","audio/mpeg, audio/mp4");
            if(c.getResponseCode()!=206 || !mimeType.equals(c.getContentType()))return false;
            String range=c.getHeaderField("Content-Range");
            if(range==null || !range.matches("bytes 0-[0-9]+/[1-9][0-9]*"))return false;
            try(InputStream in=c.getInputStream()) {
                byte[] head=new byte[12]; int got=0;
                while(got<head.length) {int n=in.read(head,got,head.length-got);if(n<0)return false;got+=n;}
                if("audio/mpeg".equals(mimeType))
                    return head[0]=='I' && head[1]=='D' && head[2]=='3'
                        || (head[0]&255)==255 && ((head[1]&255)&224)==224;
                return head[4]=='f' && head[5]=='t' && head[6]=='y' && head[7]=='p';
            }
        } catch(Exception ignored) {return false;}
        finally {if(c!=null)c.disconnect();}
    }
}
