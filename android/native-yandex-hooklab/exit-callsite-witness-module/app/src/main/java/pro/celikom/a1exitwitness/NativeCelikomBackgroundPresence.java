package pro.celikom.a1exitwitness;

import android.content.Context;
import android.os.Handler;
import android.os.HandlerThread;
import android.os.Looper;
import android.os.SystemClock;
import org.json.JSONObject;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Objects;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Status-only lifetime belongs to the application, not the WebView/Dialog.
 * Observe the already-selected Yandex MediaSession song on the MAIN queue even
 * with the CELIKOM panel closed or the Activity paused. Never controls audio,
 * foreground services, playback, permissions, or any MediaSession lifecycle.
 */
final class NativeCelikomBackgroundPresence {
    private static NativeCelikomBackgroundPresence shared;
    private static final Object LOCK=new Object();
    private final Context appContext;
    private final NativeOwnerControlPlane control;
    private final NativeCurrentSong songState;
    private final Handler main=new Handler(Looper.getMainLooper());
    private final AtomicBoolean updateQueued=new AtomicBoolean();
    private final AtomicBoolean identityWorkQueued=new AtomicBoolean();
    // A1-588: a proof/song event must not disappear behind an in-flight
    // identity read. Coalesce to one main-thread recheck, no timers or ID fallback.
    private final AtomicBoolean identityWakePending=new AtomicBoolean();
    private final HandlerThread identityThread;
    private final Handler identityHandler;
    private final NativeIdBCurrentSongIdentity idbIdentity=
        new NativeIdBCurrentSongIdentity(new NativeIdBCurrentSongIdentity.Resolver() {
            @Override public NativeIdBCurrentSongIdentity.Proof capture(
                    NativeCurrentSong.State state) {
                return ExitCallsiteWitness.captureCurrentIdBContributionProof(state);
            }
            @Override public boolean isCurrent(
                    NativeIdBCurrentSongIdentity.Proof proof,
                    NativeCurrentSong.State state) {
                return ExitCallsiteWitness.isCurrentIdBContributionProof(proof,state);
            }
            @Override public NativeIdBCurrentSongIdentity.Proof captureForSubmission(
                    NativeCurrentSong.State state) {
                return ExitCallsiteWitness.takeCurrentIdBContributionProof(state);
            }
        });
    private final NativeTrackContributionPresence contributionPresence;
    private static final class ContributionActionAnchor {
        final NativeCurrentSong.Snapshot song;
        final long revision,ownerEpoch;
        final String scope,id;
        final NativeRendererStreamEvidence.ContributionSelection selection;
        ContributionActionAnchor(NativeCurrentSong.State state,String scope,String id,
                NativeRendererStreamEvidence.ContributionSelection selection) {
            song=state.song;revision=state.revision;ownerEpoch=state.ownerEpoch;
            this.scope=scope;this.id=id;this.selection=selection;
        }
        boolean matches(NativeCurrentSong.State state,String scope,String id) {
            return state!=null&&song==state.song&&revision==state.revision
                &&ownerEpoch==state.ownerEpoch&&Objects.equals(this.scope,scope)
                &&Objects.equals(this.id,id);
        }
    }
    private volatile ContributionActionAnchor contributionActionAnchor;

    private void captureContributionActionAnchor(NativeCurrentSong.State state,
            String scope,String exactId) {
        if(state==null||state.song==null||exactId==null||scope==null||scope.isEmpty()
                ||!isCurrentContributionSubmission(state,state.song,scope))return;
        ContributionActionAnchor last=contributionActionAnchor;
        if(last!=null&&last.matches(state,scope,exactId)
                &&ExitCallsiteWitness.currentContributionSelectionMatches(state,exactId,last.selection))return;
        NativeRendererStreamEvidence.ContributionSelection selection=
            ExitCallsiteWitness.captureContributionSelection(state,exactId);
        if(selection!=null&&isCurrentContributionSubmission(state,state.song,scope))
            contributionActionAnchor=new ContributionActionAnchor(state,scope,exactId,selection);
    }

    private volatile boolean closed;
    private volatile boolean forceContributionRefresh;
    private long unresolvedRevision=-1L,unresolvedOwnerEpoch=-1L;
    private String unresolvedScope;
    private int unresolvedRetries;
    private final Runnable contributionRetry;
    private final Runnable contributionPoll=new Runnable() {
        @Override public void run() {
            if(closed)return;
            scheduleContributionWarm(songState.state());
            main.postDelayed(this,15_000L);
        }
    };
    private final CopyOnWriteArrayList<Runnable> listeners=new CopyOnWriteArrayList<>();
    private final NativeCurrentSong.Observer observer=state->scheduleWarm();
    private final NativeWindowSongPresence windowPresence;

    static NativeCelikomBackgroundPresence ensure(Context context,
            NativeOwnerControlPlane control,NativeCurrentSong song) {
        if(context==null||control==null||song==null)
            throw new IllegalArgumentException("Background status needs current session");
        synchronized(LOCK) {
            if(shared!=null&&shared.control==control&&shared.songState==song)
                return shared;
            if(shared!=null)shared.detach();
            NativeCelikomBackgroundPresence next=new NativeCelikomBackgroundPresence(
                context.getApplicationContext(),control,song);
            shared=next;
            // Do not register as an audio/source observer: only the already
            // published UI state wakes this independent status-only engine.
            song.addObserver(next.observer);
            return next;
        }
    }

    /** One read-only wake per new exact renderer source generation. */
    static void notifyExactStatusSourceCaptured() {
        NativeCelikomBackgroundPresence target;
        synchronized(LOCK) {target=shared;}
        if(target!=null&&!target.closed)
            target.main.post(()->{
                if(!target.closed)
                    target.scheduleContributionWarm(target.songState.state());
            });
    }

    private NativeCelikomBackgroundPresence(Context context,
            NativeOwnerControlPlane control,NativeCurrentSong song) {
        this.appContext=context;
        this.control=control;
        this.songState=song;
        this.contributionRetry=()->scheduleContributionWarm(this.songState.state());
        this.identityThread=new HandlerThread("celikom-idb-contribution");
        this.identityThread.start();
        this.identityHandler=new Handler(identityThread.getLooper());
        this.contributionPresence=new NativeTrackContributionPresence(
            (id,revision,ownerEpoch,scope,reply)->{
                NativeCurrentSongStatusTrace.Context trace=traceContext(id);
                traceContributionStatus(trace,"IDB_PRESENCE_PROVIDER","STARTED","EXACT_IDB_PROOF");
                this.control.customerGet(
                    "tracks/version-status?service=yandex&track_id="+id,
                    (data,error)->{
                        if(closed) {
                            traceContributionStatus(trace,"IDB_PRESENCE_PROVIDER",
                                "STALE_DROP","BACKGROUND_CLOSED");
                            return;
                        }
                        traceContributionStatus(trace,"IDB_PRESENCE_RESPONSE",
                            contributionRequestStatus(data,error),
                            error==null||error.isEmpty()?"JSON_RESPONSE":
                                error.toUpperCase(java.util.Locale.ROOT));
                        NativeCurrentSong.State responseState=this.songState.state();
                        String responseScope=sessionScope(appContext,control);
                        if(responseState==null
                                ||responseState.revision!=revision
                                ||responseState.ownerEpoch!=ownerEpoch
                                ||control.ownerEpoch()!=ownerEpoch
                                ||!Objects.equals(scope,responseScope)) {
                            traceContributionStatus(trace,"IDB_PRESENCE_IDENTITY_CHECK",
                                "STALE_DROP","SONG_OR_ACCOUNT_CHANGED");
                            reply.done(null,"stale_identity");
                            return;
                        }
                        boolean queued=identityHandler.post(()->{
                            String strictCurrentId=idbIdentity.currentId(
                                responseState,scope,SystemClock.elapsedRealtime());
                            String exactRead=strictCurrentId==null
                                ?ExitCallsiteWitness.currentA1513IdBForStatusRead(responseState)
                                :strictCurrentId;
                            if(exactRead!=null)captureContributionActionAnchor(responseState,scope,exactRead);
                            // Retain already verified identity for an existing
                            // in-flight GET during a brief same-source proof gap.
                            // This never authorizes a fresh GET or submission.
                            final String currentId=exactRead!=null?exactRead:
                                ExitCallsiteWitness.continuousA1513StatusSourceForRetention(
                                    responseState);
                            boolean posted=main.post(()->{
                                if(closed) {
                                    traceContributionStatus(trace,"IDB_PRESENCE_IDENTITY_CHECK",
                                        "STALE_DROP","BACKGROUND_CLOSED");
                                    return;
                                }
                                NativeCurrentSong.State latest=this.songState.state();
                                String latestScope=sessionScope(appContext,control);
                                boolean sameSongAndAccount=sameIdentitySnapshot(
                                    responseState,latest)
                                    &&latest.revision==revision
                                    &&latest.ownerEpoch==ownerEpoch
                                    &&control.ownerEpoch()==ownerEpoch
                                    &&Objects.equals(scope,latestScope);
                                if(!sameSongAndAccount||!id.equals(currentId)) {
                                    String reason=!sameSongAndAccount
                                        ?"SONG_OR_ACCOUNT_CHANGED"
                                        :currentId==null
                                            ?"CURRENT_IDB_PROOF_UNAVAILABLE"
                                            :"CURRENT_IDB_PROOF_MISMATCH";
                                    traceContributionStatus(trace,"IDB_PRESENCE_IDENTITY_CHECK",
                                        "STALE_DROP",reason);
                                    reply.done(null,"stale_identity");
                                } else {
                                    traceContributionStatus(trace,"IDB_PRESENCE_IDENTITY_CHECK",
                                        "ACCEPTED","SAME_SONG_OWNER_ACCOUNT_AND_IDB");
                                    reply.done(jsonMap(data),error);
                                    NativeTrackContributionPresence.View stored=
                                        storedContributionView(revision,ownerEpoch,scope);
                                    traceContributionStatus(trace,"IDB_PRESENCE_STORE",
                                        stored.available?"APPLIED":"NOT_AVAILABLE",
                                        stored.available
                                            ?stored.requestStatus.toUpperCase(java.util.Locale.ROOT)
                                            :error==null||error.isEmpty()
                                                ?"INVALID_OR_STALE_PAYLOAD"
                                                :error.toUpperCase(java.util.Locale.ROOT));
                                }
                            });
                            if(!posted)traceContributionStatus(trace,
                                "IDB_PRESENCE_IDENTITY_CHECK","STALE_DROP",
                                "MAIN_HANDLER_REJECTED");
                        });
                        if(!queued) {
                            traceContributionStatus(trace,"IDB_PRESENCE_IDENTITY_CHECK",
                                "STALE_DROP","IDENTITY_HANDLER_REJECTED");
                            reply.done(null,"stale_identity");
                        }
                    },trace);
            },
            this::notifyListeners,
            SystemClock::elapsedRealtime);
        this.windowPresence=new NativeWindowSongPresence(
            new NativeWindowSongPresence.Provider() {
                @Override public void query(String trackId,
                        NativeWindowSongPresence.Reply reply) {
                    NativeCurrentSongStatusTrace.Context trace=traceContext(trackId);
                    long generation=windowPresence.generation();
                    ExitCallsiteWitness.emitCustomerSongStatusTrace(trace,
                        "WINDOW_EXACT_QUERY","STARTED",0L,"CATALOGUE_STATUS");
                    control.customerGet(
                        "tracks/version-status?service=yandex&track_id="+trackId,
                        (data,error)->{
                            String status=data==null?null:
                                NativeWindowSongPresence.exactCatalogueStatus(
                                    data.optString("status",""),
                                    data.optString("request_status",""),
                                    data.optString("state",""));
                            reply.done(status,error);
                            traceReply(trace,generation,"WINDOW_EXACT_RESULT",
                                status,error,trackId);
                        },trace);
                }
                @Override public void resolve(String title,String artist,String album,
                        long durationMs,NativeWindowSongPresence.MetadataReply reply) {
                    NativeCurrentSongStatusTrace.Context trace=traceContext(null);
                    long generation=windowPresence.generation();
                    AtomicInteger attempts=new AtomicInteger();
                    NativeWindowSongPresence.resolveMetadata((path,response)->{
                        if(windowPresence.generation()!=generation) {
                            response.done(null,null,"stale_status_request");
                            return;
                        }
                        int attempt=attempts.getAndIncrement();
                        ExitCallsiteWitness.emitCustomerSongStatusTrace(trace,
                            "METADATA_QUERY_STARTED","STARTED",0L,
                            attempt==0?"DISPLAYED_METADATA":"CANONICAL_RETRY");
                        control.customerGet(path,(data,error)->{
                            String status=data==null?null:
                                NativeWindowSongPresence.exactCatalogueStatus(
                                    data.optString("status",""),
                                    data.optString("request_status",""),
                                    data.optString("state",""));
                            String id=data==null?null:data.optString("track_id","");
                            String lookupError;
                            if((error!=null&&!error.isEmpty())||data==null) {
                                lookupError=error==null||error.isEmpty()
                                    ?"network_or_response_error":error;
                            } else if("unknown".equals(status)) {
                                lookupError=data.optString("reason","identity_pending");
                                if(lookupError.isEmpty())lookupError="identity_pending";
                            } else lookupError="";
                            String outcome=(error!=null&&!error.isEmpty())||data==null
                                ?"FAILED":status==null?"FAILED":
                                    status.toUpperCase(java.util.Locale.ROOT);
                            ExitCallsiteWitness.emitCustomerSongStatusTrace(trace,
                                "METADATA_HTTP_RESULT",outcome,0L,
                                lookupError.isEmpty()?"STATUS_ONLY":lookupError);
                            response.done(id,status,lookupError);
                        },trace);
                    },title,artist,album,durationMs,(id,status,error)->{
                        ExitCallsiteWitness.emitCustomerSongStatusTrace(trace,
                            "METADATA_FANOUT_SUMMARY",
                            error==null||error.isEmpty()?"COMPLETED":"INCOMPLETE",
                            Math.max(0L,SystemClock.elapsedRealtime()
                                -trace.startedAtElapsedMs),
                            "HTTP_PROBES_"+attempts.get());
                        reply.done(id,status,error);
                        traceReply(trace,generation,"METADATA_RESOLUTION",
                            status,error,id);
                    });
                }
            },
            this::notifyListeners);
        this.main.postDelayed(contributionPoll,15_000L);
    }

    NativeWindowSongPresence presence() {return windowPresence;}
    void addListener(Runnable listener) {if(listener!=null)listeners.addIfAbsent(listener);}
    void removeListener(Runnable listener) {if(listener!=null)listeners.remove(listener);}

    private void detach() {
        closed=true;
        main.removeCallbacks(contributionRetry);
        main.removeCallbacks(contributionPoll);
        songState.removeObserver(observer);
        listeners.clear();
        contributionPresence.clear();
        identityHandler.removeCallbacksAndMessages(null);
        identityThread.quitSafely();
        windowPresence.close();
    }

    private void scheduleWarm() {
        if(closed||!updateQueued.compareAndSet(false,true))return;
        main.post(()->{
            updateQueued.set(false);
            if(closed)return;
            NativeCurrentSong.State current=songState.state();
            if(current.ownerEpoch!=control.ownerEpoch()) {
                identityHandler.post(idbIdentity::clear);
                contributionPresence.observe(null,current.revision,current.ownerEpoch,null,false);
                return;
            }

            // Existing ID-A presence path is intentionally unchanged.
            NativeCurrentSong.Snapshot song=current.song;
            String exact=current.publisherTrackIdOwnerEpoch==current.ownerEpoch
                &&song!=null&&current.revision==song.revision
                    ?current.publisherTrackId:null;
            boolean requested=windowPresence.observe(
                song==null?null:song.id,exact,current.revision,current.ownerEpoch,
                control.hasSession(),song==null?"":song.title,
                song==null?"":song.artist,song==null?"":song.album,
                song==null?0L:song.durationMs,sessionScope(appContext,control));
            if(requested)
                ExitCallsiteWitness.emitCurrentSongStatusTrace(current,
                    "BACKGROUND_STATUS_OBSERVER","UPDATED",0L,
                    windowPresence.view().refreshing?"PREFETCH_REQUESTED":"CACHED_STATUS");

            // ID-B is a separate, read-only annotation over the same already
            // selected NativeCurrentSong state; it never selects or detects a song.
            scheduleContributionWarm(current);
        });
    }

    private void scheduleContributionWarm(NativeCurrentSong.State pinned) {
        if(closed||pinned==null)return;
        NativeCurrentSongStatusTrace.Context trace=traceContext(pinned,null);
        traceContributionStatus(trace,"IDB_PRESENCE_WARM","STARTED","BACKGROUND_WARM");
        String scope=sessionScope(appContext,control);
        boolean signedIn=pinned.signedIn&&control.hasSession()
                &&scope!=null&&!scope.isEmpty()
                &&pinned.song!=null&&pinned.revision==pinned.song.revision
                &&pinned.ownerEpoch==control.ownerEpoch();
        if(!signedIn) {
            traceContributionStatus(trace,"IDB_PRESENCE_ID_RESOLVE",
                "SKIPPED","SESSION_OR_SONG_NOT_CURRENT");
            identityHandler.post(idbIdentity::clear);
            contributionPresence.observe(null,pinned.revision,pinned.ownerEpoch,scope,false);
            main.removeCallbacks(contributionRetry);
            return;
        }

        if(!identityWorkQueued.compareAndSet(false,true)) {
            identityWakePending.set(true);
            traceContributionStatus(trace,"IDB_PRESENCE_ID_RESOLVE",
                "DEFERRED","IDENTITY_EVENT_REPLAY_QUEUED");
            return;
        }
        identityHandler.post(()->{
            String strictIdb=idbIdentity.currentId(
                pinned,scope,SystemClock.elapsedRealtime());
            final String idb=strictIdb==null
                ?ExitCallsiteWitness.currentA1513IdBForStatusRead(pinned)
                :strictIdb;
            if(idb!=null)captureContributionActionAnchor(pinned,scope,idb);
            traceContributionStatus(trace,"IDB_PRESENCE_ID_RESOLVE",
                idb==null?"UNAVAILABLE":"READY",
                idb==null?"NO_EXACT_IDB_PROOF"
                    :strictIdb==null?"A1513_STATUS_ONLY_IDB":"EXACT_IDB_PROOF");
            main.post(()->{
                identityWorkQueued.set(false);
                final boolean replayWake=identityWakePending.getAndSet(false);
                try {
                if(closed)return;
                NativeCurrentSong.State latest=songState.state();
                String latestScope=sessionScope(appContext,control);
                if(!sameIdentitySnapshot(pinned,latest)
                        ||control.ownerEpoch()!=pinned.ownerEpoch
                        ||!Objects.equals(scope,latestScope)) {
                    traceContributionStatus(trace,"IDB_PRESENCE_ID_RESOLVE",
                        "STALE_DROP","SONG_OR_ACCOUNT_CHANGED");
                    scheduleWarm();
                    return;
                }

                boolean changed;
                if(idb==null) {
                    String sourceId=ExitCallsiteWitness
                        .continuousA1513StatusSourceForRetention(pinned);
                    boolean retained=contributionPresence.retainTemporaryProofGap(
                        sourceId,pinned.revision,pinned.ownerEpoch,scope);
                    String retentionReason="STATUS_RETAINED_TEMPORARY_GAP";
                    if(!retained&&sourceId==null) {
                        // The song object, revision, owner and account were matched above.
                        // A missing Source/MediaSession join is not evidence that the
                        // previous exact-ID-B server GET belongs to another song. Keep
                        // that fresh result across this gap; the final POST guard still
                        // rechecks the live ID-B immediately before the HTTP request.
                        NativeTrackContributionPresence.View prior=
                            contributionPresence.viewFor(pinned.revision,pinned.ownerEpoch,scope);
                        retained=prior.available&&prior.verifiedSerial>0L;
                        if(retained)retentionReason="SAME_SONG_VERIFIED_GET_RETAINED";
                    }
                    if(!retained)contributionPresence.observe(
                        null,pinned.revision,pinned.ownerEpoch,scope,true);
                    traceContributionStatus(trace,"IDB_PRESENCE_GET",
                        "SKIPPED",retained?retentionReason:
                            "SOURCE_READY_SESSION_NOT_JOINED");
                    if(unresolvedRevision!=pinned.revision
                            ||unresolvedOwnerEpoch!=pinned.ownerEpoch
                            ||!Objects.equals(unresolvedScope,scope)) {
                        unresolvedRevision=pinned.revision;
                        unresolvedOwnerEpoch=pinned.ownerEpoch;
                        unresolvedScope=scope;
                        unresolvedRetries=0;
                    }
                    // Maximum four event-driven fallbacks; normal song-state
                    // callbacks and the existing 15s poll are still active.
                    main.removeCallbacks(contributionRetry);
                    if(unresolvedRetries<4) {
                        long delay=1_000L<<unresolvedRetries++;
                        main.postDelayed(contributionRetry,delay);
                    }
                    // A1-584: a read-only Suggest form set local
                    // refreshing=true. Even if the native unknown View did
                    // not change, a completed fail-closed identity attempt
                    // must notify the WebView, otherwise the green checking
                    // note can remain forever without any HTTP request.
                    notifyListeners();
                    return;
                }
                unresolvedRetries=0;
                main.removeCallbacks(contributionRetry);
                String provenSameSource=ExitCallsiteWitness
                    .continuousA1513StatusSourceForRetention(pinned);
                boolean reassociated=idb.equals(provenSameSource)
                    &&contributionPresence.reassociateVerifiedSameSource(
                        idb,pinned.revision,pinned.ownerEpoch,scope);
                changed=reassociated||contributionPresence.observe(
                    idb,pinned.revision,pinned.ownerEpoch,scope,true);
                boolean requested;
                if(forceContributionRefresh||changed) {
                    forceContributionRefresh=false;
                    requested=contributionPresence.refresh(SystemClock.elapsedRealtime());
                } else {
                    requested=contributionPresence.refreshIfStale(SystemClock.elapsedRealtime());
                }
                traceContributionStatus(trace,"IDB_PRESENCE_GET",
                    requested?"STARTED":"SKIPPED",
                    requested?"EXACT_IDB_PROOF":"STATUS_FRESH_OR_IN_FLIGHT");
                } finally {
                    if(replayWake&&!closed) {
                        traceContributionStatus(trace,"IDB_PRESENCE_ID_RESOLVE",
                            "REPLAYED","COALESCED_CURRENT_SONG_EVENT");
                        scheduleContributionWarm(songState.state());
                    }
                }
            });
        });
    }

    private static boolean sameIdentitySnapshot(
            NativeCurrentSong.State left,NativeCurrentSong.State right) {
        return left!=null&&right!=null
                &&left.song==right.song
                &&left.revision==right.revision
                &&left.ownerEpoch==right.ownerEpoch
                &&left.signedIn==right.signedIn;
    }

    private void notifyListeners() {
        main.post(()->{
            if(closed)return;
            for(Runnable listener:listeners) {
                try {listener.run();} catch(Throwable ignored) {}
            }
        });
    }

    /**
     * A form opening is a read, not a mutation. Keep the currently verified
     * account/song status visible until an exact-ID-B refresh replaces it.
     * This never changes the POST/Upload invalidation path below.
     */
    void refreshContributionStatusForRead() {
        if(closed)return;
        NativeCurrentSong.State current=songState.state();
        traceContributionStatus(traceContext(current,null),
            "IDB_PRESENCE_REFRESH","STARTED","SUGGEST_FORM_READ_PRESERVE_VERIFIED");
        forceContributionRefresh=true;
        scheduleContributionWarm(current);
    }

    void refreshContributionStatus() {
        if(closed)return;
        NativeCurrentSong.State current=songState.state();
        NativeCurrentSongStatusTrace.Context trace=traceContext(current,null);
        traceContributionStatus(trace,"IDB_PRESENCE_REFRESH","STARTED","SUGGEST_FORM_OPEN");
        contributionPresence.invalidatePending();
        traceContributionStatus(trace,"IDB_PRESENCE_REFRESH","INVALIDATED","PREVIOUS_RESULT_CLEARED");
        forceContributionRefresh=true;
        scheduleContributionWarm(current);
    }

    /**
     * A1-592 Suggest-only handoff: reuse a successful same-song/server NONE GET,
     * not the stricter FileInfo/MediaItem issuer proof reserved for Upload.
     */
    void resolveVerifiedContributionForSuggest(NativeCurrentSong.Snapshot pinned,
            long verifiedSerial,
            java.util.function.BiConsumer<NativeTrackContributionPresence.VerifiedGet,String> reply) {
        if(reply==null)return;
        NativeCurrentSong.State before=songState.state();
        String scope=sessionScope(appContext,control);
        if(!isCurrentContributionSubmission(before,pinned,scope)) {
            main.post(()->reply.accept(null,"TRACK_OR_ACCOUNT_CHANGED"));
            return;
        }
        NativeTrackContributionPresence.VerifiedGet accepted=
            contributionPresence.verifiedNoneForSubmit(
                before.revision,before.ownerEpoch,scope,verifiedSerial,
                SystemClock.elapsedRealtime());
        if(accepted==null) {
            NativeTrackContributionPresence.View v=
                contributionPresence.viewFor(before.revision,before.ownerEpoch,scope);
            String reason=v.available
                &&(!"none".equals(v.requestStatus)||!"none".equals(v.audioStatus))
                    ?"SERVER_NOT_NONE":"NO_CURRENT_VERIFIED_GET";
            main.post(()->reply.accept(null,reason));
            return;
        }
        // Reuse the already successful exact-ID-B GET while its song/account
        // receipt is fresh. Do not resolve the same Source a second time here:
        // the one live ID-B check belongs at the final POST boundary, after
        // the authentication token is ready.
        main.post(()->{
            NativeCurrentSong.State latest=songState.state();
            if(!isCurrentContributionSubmission(before,pinned,scope)) {
                reply.accept(null,"TRACK_OR_ACCOUNT_CHANGED");
                return;
            }
            NativeTrackContributionPresence.VerifiedGet still=
                contributionPresence.verifiedNoneForSubmit(
                    latest.revision,latest.ownerEpoch,scope,verifiedSerial,
                    SystemClock.elapsedRealtime());
            if(still==null||!accepted.trackIdB.equals(still.trackIdB)) {
                reply.accept(null,"NO_CURRENT_VERIFIED_GET");
                return;
            }
            reply.accept(accepted,null);
        });
    }

    /** Source/account fence directly before the existing authenticated HTTP POST. */
    boolean currentSuggestSourceMatches(NativeCurrentSong.Snapshot pinned,
            NativeTrackContributionPresence.VerifiedGet accepted) {
        if(accepted==null)return false;
        NativeCurrentSong.State current=songState.state();
        if(!isCurrentContributionSubmission(current,pinned,accepted.accountScope))return false;
        String active=ExitCallsiteWitness.currentA1513IdBForStatusRead(current);
        if(active!=null)return accepted.trackIdB.equals(active)
            &&isCurrentContributionSubmission(current,pinned,accepted.accountScope);
        ContributionActionAnchor anchor=contributionActionAnchor;
        boolean exactAnchor=anchor!=null&&anchor.matches(current,accepted.accountScope,accepted.trackIdB)
            &&ExitCallsiteWitness.currentContributionSelectionMatches(current,accepted.trackIdB,anchor.selection)
            &&isCurrentContributionSubmission(current,pinned,accepted.accountScope);
        traceContributionStatus(traceContext(current,null),"A1_609_CONTRIBUTION_SOURCE_FENCE",
            exactAnchor?"ACCEPTED":"REJECTED",exactAnchor?"SAME_LIVE_SELECTED_SOURCE":"ANCHOR_NOT_EXACT");
        return exactAnchor;
    }

    /**
     * Upload-only handoff. A real exact-IDB GET must confirm no uploaded audio
     * for the current song/account; request PENDING/REVIEWED is not an audio upload.
     * No additional MediaItem/issuer graph or 45-second submission wait.
     */
    void resolveVerifiedContributionForUpload(NativeCurrentSong.Snapshot pinned,
            java.util.function.BiConsumer<NativeTrackContributionPresence.VerifiedGet,String> reply) {
        if(reply==null)return;
        NativeCurrentSong.State before=songState.state();
        String scope=sessionScope(appContext,control);
        if(!isCurrentContributionSubmission(before,pinned,scope)) {
            main.post(()->reply.accept(null,"TRACK_OR_ACCOUNT_CHANGED"));
            return;
        }
        NativeTrackContributionPresence.VerifiedGet accepted=
            contributionPresence.verifiedUploadForSubmit(before.revision,
                before.ownerEpoch,scope,SystemClock.elapsedRealtime());
        if(accepted==null) {
            NativeTrackContributionPresence.View v=
                contributionPresence.viewFor(before.revision,before.ownerEpoch,scope);
            String reason=v.available&&!"none".equals(v.audioStatus)
                ?"SERVER_AUDIO_EXISTS":"NO_CURRENT_VERIFIED_GET";
            main.post(()->reply.accept(null,reason));
            return;
        }
        boolean queued=identityHandler.post(()->{
            boolean active=currentSuggestSourceMatches(pinned,accepted);
            main.post(()->{
                NativeCurrentSong.State latest=songState.state();
                if(!isCurrentContributionSubmission(before,pinned,scope)) {
                    reply.accept(null,"TRACK_OR_ACCOUNT_CHANGED");
                    return;
                }
                NativeTrackContributionPresence.VerifiedGet still=
                    contributionPresence.verifiedUploadForSubmit(latest.revision,
                        latest.ownerEpoch,scope,SystemClock.elapsedRealtime());
                if(still==null||!accepted.trackIdB.equals(still.trackIdB)) {
                    reply.accept(null,"NO_CURRENT_VERIFIED_GET");
                    return;
                }
                if(!active) {
                    reply.accept(null,"WRONG_IDB");
                    return;
                }
                reply.accept(accepted,null);
            });
        });
        if(!queued)main.post(()->reply.accept(null,"NO_CURRENT_VERIFIED_GET"));
    }

    /**
     * Resolve exact A1-512/A1-513 ID-B for a single administrative POST.
     * This never falls back to the existing ID-A action identifier.
     */
    void resolveContributionIdForSubmit(
            NativeCurrentSong.Snapshot pinned,
            java.util.function.BiConsumer<String,String> reply) {
        if(reply==null)return;
        NativeCurrentSong.State before=songState.state();
        String scope=sessionScope(appContext,control);
        if(closed||pinned==null||before==null||before.song!=pinned
                ||before.revision!=pinned.revision
                ||before.ownerEpoch!=control.ownerEpoch()
                ||!before.signedIn||!control.hasSession()
                ||scope==null||scope.isEmpty()) {
            main.post(()->reply.accept(null,"STALE_IDENTITY"));
            return;
        }

        NativeIdBCurrentSongIdentity.Submission submission=
            idbIdentity.beginSubmission(before,scope,SystemClock.elapsedRealtime());
        if(submission==null) {
            main.post(()->reply.accept(null,"STALE_IDENTITY"));
            return;
        }

        NativeCurrentSongStatusTrace.Context trace=
            ExitCallsiteWitness.customerSongStatusTraceContext(
                before.stateSequence,before.song,before.ownerEpoch,before.stateSequence,
                null,0L,0L,0L,null,false,SystemClock.elapsedRealtime());
        ExitCallsiteWitness.emitCustomerSongStatusTrace(trace,
            "ADMIN_IDB_RESOLUTION","STARTED",0L,"BOUNDED_WAIT");
        NativeIdBSubmissionWait.start(
            (task,delayMs)->identityHandler.postDelayed(task,delayMs),
            SystemClock::elapsedRealtime,
            new NativeIdBSubmissionWait.Resolver() {
                @Override public boolean isCurrent() {
                    if(!isCurrentContributionSubmission(before,pinned,scope))
                        return false;
                    return idbIdentity.isCurrentSubmission(
                        submission,songState.state(),scope);
                }

                @Override public String currentId() {
                    NativeCurrentSong.State latest=songState.state();
                    if(!isCurrentContributionSubmission(before,pinned,scope))
                        return null;
                    return idbIdentity.currentIdForSubmission(
                        submission,latest,scope,SystemClock.elapsedRealtime());
                }
            },
            (id,reason)->{
                Runnable complete=()->{
                    NativeCurrentSong.State latest=songState.state();
                    boolean current=isCurrentContributionSubmission(before,pinned,scope)
                        &&idbIdentity.isCurrentSubmission(
                            submission,latest,scope);
                    String resolved=current?id:null;
                    String outcome=current?reason:"STALE_IDENTITY";
                    idbIdentity.finishSubmission(submission);
                    ExitCallsiteWitness.emitCustomerSongStatusTrace(trace,
                        "ADMIN_IDB_RESOLUTION",resolved==null?"FAILED":"READY",
                        Math.max(0L,SystemClock.elapsedRealtime()-trace.startedAtElapsedMs),
                        outcome);
                    reply.accept(resolved,outcome);
                };
                if(!main.post(complete))idbIdentity.finishSubmission(submission);
            });
    }

    private boolean isCurrentContributionSubmission(
            NativeCurrentSong.State before,
            NativeCurrentSong.Snapshot pinned,
            String scope) {
        NativeCurrentSong.State latest=songState.state();
        String latestScope=sessionScope(appContext,control);
        return !closed&&before!=null&&pinned!=null
                &&sameIdentitySnapshot(before,latest)
                &&latest.song==pinned
                &&latest.revision==pinned.revision
                &&latest.ownerEpoch==control.ownerEpoch()
                &&latest.signedIn&&control.hasSession()
                &&Objects.equals(scope,latestScope);
    }

    private NativeTrackContributionPresence.View storedContributionView(
            long revision,long ownerEpoch,String scope) {
        return contributionPresence.viewFor(revision,ownerEpoch,scope);
    }

    NativeTrackContributionPresence.View contributionViewFor(
            NativeCurrentSong.State state) {
        if(state==null)
            return NativeTrackContributionPresence.View.unknown(-1L,-1L,null);
        return contributionPresence.viewFor(
            state.revision,state.ownerEpoch,sessionScope(appContext,control));
    }

    private static Map<String,Object> jsonMap(JSONObject data) {
        if(data==null)return null;
        Map<String,Object> result=new HashMap<>();
        Iterator<String> keys=data.keys();
        while(keys.hasNext()) {
            String key=keys.next();
            Object value=data.opt(key);
            if(value==JSONObject.NULL)value=null;
            result.put(key,value);
        }
        return result;
    }

    private NativeCurrentSongStatusTrace.Context traceContext(String publisherId) {
        return traceContext(songState.state(),publisherId);
    }

    private NativeCurrentSongStatusTrace.Context traceContext(
            NativeCurrentSong.State current,String publisherId) {
        if(current==null)return null;
        return ExitCallsiteWitness.customerSongStatusTraceContext(
            current.stateSequence,current.song,current.ownerEpoch,current.stateSequence,
            null,0L,0L,0L,publisherId,false,SystemClock.elapsedRealtime());
    }

    private void traceContributionStatus(
            NativeCurrentSongStatusTrace.Context trace,
            String stage,String outcome,String reason) {
        if(trace==null)return;
        ExitCallsiteWitness.emitCustomerSongStatusTrace(trace,stage,outcome,
            Math.max(0L,SystemClock.elapsedRealtime()-trace.startedAtElapsedMs),reason);
    }

    private static String contributionRequestStatus(JSONObject data,String error) {
        if(error!=null&&!error.isEmpty())return "FAILED";
        if(data==null)return "UNKNOWN";
        String status=data.optString("request_status","").trim();
        if("pending".equalsIgnoreCase(status))return "PENDING";
        if("reviewed".equalsIgnoreCase(status))return "REVIEWED";
        if("none".equalsIgnoreCase(status))return "NONE";
        return "UNKNOWN";
    }

    private void traceReply(NativeCurrentSongStatusTrace.Context trace,
            long requestGeneration,String stage,String status,String error,String verifiedId) {
        boolean semanticUnknown="unknown".equals(status)&&(
            "not_indexed".equals(error)||"ambiguous".equals(error)
                ||"identity_pending".equals(error)||"invalid_catalogue_id".equals(error)
                ||"invalid_status".equals(error));
        String outcome=error!=null&&!error.isEmpty()&&!semanticUnknown
            ?"FAILED":status==null?"FAILED":status.toUpperCase(java.util.Locale.ROOT);
        String reason=error==null||error.isEmpty()?"STATUS_ONLY":error;
        ExitCallsiteWitness.emitCustomerSongStatusTrace(trace,stage,outcome,
            Math.max(0L,SystemClock.elapsedRealtime()
                -trace.startedAtElapsedMs),reason);
        NativeCurrentSong.State current=songState.state();
        boolean applied=windowPresence.generation()==requestGeneration
            &&current.ownerEpoch==trace.ownerEpoch&&current.revision==trace.revision
            &&windowPresence.matches(current.song==null?null:current.song.id,
                trace.revision,trace.ownerEpoch);
        if(applied&&(error==null||error.isEmpty())
                &&("approved".equals(status)||"pending".equals(status)
                    ||"none".equals(status))
                &&verifiedId!=null&&!verifiedId.isEmpty()
                &&windowPresence.matchesPublisher(
                    current.song==null?null:current.song.id,verifiedId,
                    trace.revision,trace.ownerEpoch)) {
            NativeCurrentSongStatusTrace.Context matched=
                ExitCallsiteWitness.customerSongStatusTraceContext(
                    trace.correlationId,current.song,trace.ownerEpoch,current.stateSequence,
                    null,0L,0L,0L,verifiedId,false,trace.startedAtElapsedMs);
            ExitCallsiteWitness.emitCustomerSongStatusTrace(matched,
                "WINDOW_MATCHED_ID","VERIFIED",0L,"CATALOGUE_STATUS_ONLY");
        }
        ExitCallsiteWitness.emitCustomerSongStatusTrace(trace,
            "WINDOW_STATUS_APPLY",applied?"APPLIED":"STALE_DROP",0L,reason);
    }

    /**
     * Only a hash of the existing encrypted per-account session can scope a
     * verified STATUS result. No bearer token, email or credentials are cached.
     */
    static String sessionScope(Context context,NativeOwnerControlPlane control) {
        if(context==null||control==null||!control.hasSession())return null;
        try {
            String sealed=context.getApplicationContext().getSharedPreferences(
                "celikom-a1-owner-session",0).getString("encrypted","");
            if(sealed==null||sealed.isEmpty())return null;
            byte[] fingerprint=MessageDigest.getInstance("SHA-256")
                .digest(sealed.getBytes(StandardCharsets.US_ASCII));
            StringBuilder hex=new StringBuilder(fingerprint.length*2);
            for(byte value:fingerprint) {
                hex.append(Character.forDigit((value>>>4)&15,16));
                hex.append(Character.forDigit(value&15,16));
            }
            return hex.toString();
        }catch(NoSuchAlgorithmException|RuntimeException unavailable) {
            return null;
        }
    }
}
