package pro.celikom.a1exitwitness;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import org.json.JSONObject;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Objects;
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

    private NativeCelikomBackgroundPresence(Context context,
            NativeOwnerControlPlane control,NativeCurrentSong song) {
        this.appContext=context;
        this.control=control;
        this.songState=song;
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
            ()->main.post(()->{
                for(Runnable listener:listeners) {
                    try {listener.run();}catch(Throwable ignored) {}
                }
            }));
    }

    NativeWindowSongPresence presence() {return windowPresence;}
    void addListener(Runnable listener) {if(listener!=null)listeners.addIfAbsent(listener);}
    void removeListener(Runnable listener) {if(listener!=null)listeners.remove(listener);}

    private void detach() {
        songState.removeObserver(observer);
        listeners.clear();
        windowPresence.close();
    }

    private void scheduleWarm() {
        if(!updateQueued.compareAndSet(false,true))return;
        main.post(()->{
            updateQueued.set(false);
            NativeCurrentSong.State current=songState.state();
            if(current.ownerEpoch!=control.ownerEpoch())return;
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
        });
    }

    private NativeCurrentSongStatusTrace.Context traceContext(String publisherId) {
        NativeCurrentSong.State current=songState.state();
        return ExitCallsiteWitness.customerSongStatusTraceContext(
            current.stateSequence,current.song,current.ownerEpoch,current.stateSequence,
            null,0L,0L,0L,publisherId,false,SystemClock.elapsedRealtime());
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
