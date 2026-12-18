package pro.celikom.a1exitwitness;

import android.media.MediaMetadata;
import android.media.session.MediaController;
import android.media.session.MediaSession;
import android.media.session.PlaybackState;

/**
 * User-requested publisher transport, distinct from CELIKOM grant activation.
 * A1-386 owner-test: exact STOP and same-position original-source reselect; no product-release claim.
 * Owner explicitly requested one limited private HONOR50 UPDATE_EXISTING test candidate; product release remains false.
 * Only public actions advertised by the selected ORIGINAL publisher MediaSession
 * may be dispatched. No synthetic seek, queue skip, audio/source rewrite or
 * guessed track ID is permitted. A successful dispatch is NOT acoustic proof.
 */
final class NativePublisherTransport {
    private NativePublisherTransport() {}

    /**
     * Stop replacement audio on the exact selected publisher MediaSession.
     * The caller separately revokes CELIKOM grants; Restore uses source reprepare.
     */
    /**
     * Exact publisher position is mandatory for source-level reprepare. Do not
     * use a guessed track position or seek another song. TransportCommands
     * dispatch alone did not restore original bytes in A1-366.
     */
    static long currentPositionMs(MediaSession session,
            NativeCurrentSong.Snapshot pinned) {
        MediaController controller=verified(session,pinned);
        if(controller==null)return -1L;
        try {
            PlaybackState state=controller.getPlaybackState();
            if(state==null)return -1L;
            int mode=state.getState();
            if(mode!=PlaybackState.STATE_PLAYING
                    &&mode!=PlaybackState.STATE_PAUSED
                    &&mode!=PlaybackState.STATE_BUFFERING)return -1L;
            long position=state.getPosition();
            if(position<0L||position>86400000L)return -1L;
            if(pinned.durationMs>0L && position>pinned.durationMs+5000L)
                return -1L;
            return position;
        }catch(Throwable ignored){return -1L;}
    }

    static String stop(MediaSession session,NativeCurrentSong.Snapshot pinned) {
        MediaController controller=verified(session,pinned);
        if(controller==null)return "NO_EXACT_SESSION";
        try {
            PlaybackState state=controller.getPlaybackState();
            if(state==null)return "NO_PLAYBACK_STATE";
            MediaController.TransportControls controls=controller.getTransportControls();
            if(controls==null)return "NO_TRANSPORT";
            if((state.getActions()&PlaybackState.ACTION_STOP)==PlaybackState.ACTION_STOP) {
                controls.stop();
                return "STOP_REQUESTED";
            }
            // Never downgrade Stop to Pause.
            return "STOP_NOT_SUPPORTED";
        }catch(Throwable ignored) {
            return "TRANSPORT_UNAVAILABLE";
        }
    }

    /**
     * Capture the exact Yandex MediaSession reselect command BEFORE stopping
     * its active ExoPlayer. Player.stop() can synchronously clear session
     * metadata/actions; post-stop lookup is too late and loses the track ID.
     * This is a one-shot, request-only ticket, NOT proof of fresh source/audio.
     */
    static final class ReloadTicket {
        private final MediaController.TransportControls controls;
        private final String mediaId;
        private final boolean playFromId,prepareAndPlay;
        private final long originalPositionMs;
        private final boolean seekSupported;
        private final boolean positionOptional;
        private final String failure;
        private boolean dispatched,positionSeekDispatched;
        private long positionSeekRequestedAtMs=-1L;
        private ReloadTicket(MediaController.TransportControls controls,String mediaId,
                boolean playFromId,boolean prepareAndPlay,long originalPositionMs,
                boolean seekSupported,boolean positionOptional,String failure) {
            this.controls=controls;this.mediaId=mediaId;this.playFromId=playFromId;
            this.prepareAndPlay=prepareAndPlay;this.originalPositionMs=originalPositionMs;
            this.seekSupported=seekSupported;this.positionOptional=positionOptional;
            this.failure=failure;
        }
        static ReloadTicket unavailable(String reason) {
            return new ReloadTicket(null,null,false,false,-1L,false,false,reason);
        }
        boolean available() {
            return failure==null&&controls!=null&&mediaId!=null&&!mediaId.isEmpty()
                &&(playFromId||prepareAndPlay)
                &&(positionOptional||(originalPositionMs>=0L&&seekSupported));
        }
        boolean canDispatch() { return available()&&!dispatched; }
        boolean canRestorePosition() {return originalPositionMs>=0L&&seekSupported;}
        String unavailableReason() {return failure==null?"AVAILABLE":failure;}
        String mediaId() {return mediaId;}
        String callbackName() {
            return playFromId?"onPlayFromMediaId"
                :prepareAndPlay?"onPrepareFromMediaId":null;
        }
        synchronized String dispatchOnce() {
            if(dispatched)return "RELOAD_ALREADY_DISPATCHED";
            dispatched=true;
            if(!available())return unavailableReason();
            try {
                if(playFromId) {
                    controls.playFromMediaId(mediaId,null);
                    return "REPREPARE_REQUESTED";
                }
                controls.prepareFromMediaId(mediaId,null);
                controls.play();
                return "PREPARE_AND_PLAY_REQUESTED";
            } catch(Throwable rejected) {
                return "TRANSPORT_UNAVAILABLE";
            }
        }
        synchronized String seekToOriginalPosition() {
            if(!available())return unavailableReason();
            if(!dispatched)return "RELOAD_NOT_DISPATCHED";
            if(!canRestorePosition())return "ORIGINAL_POSITION_UNAVAILABLE";
            if(positionSeekDispatched)return "ORIGINAL_POSITION_ALREADY_SEEKED";
            try {
                controls.seekTo(originalPositionMs);
                positionSeekRequestedAtMs=System.currentTimeMillis();
                positionSeekDispatched=true;
                return "ORIGINAL_POSITION_SEEK_REQUESTED";
            } catch(Throwable ignored) {
                return "ORIGINAL_POSITION_SEEK_FAILED";
            }
        }
        synchronized boolean isOriginalPositionRestored(MediaSession session,
                NativeCurrentSong.Snapshot pinned) {
            if(!positionSeekDispatched||positionSeekRequestedAtMs<0L)return false;
            MediaController controller=verified(session,pinned);
            if(controller==null)return false;
            PlaybackState state=controller.getPlaybackState();
            if(state==null)return false;
            long expected=NativeCurrentSong.expectedPositionMs(originalPositionMs,
                positionSeekRequestedAtMs,System.currentTimeMillis(),
                state.getState()==PlaybackState.STATE_PLAYING);
            return NativeCurrentSong.positionMatches(state.getPosition(),expected,2500L);
        }
        long originalPositionMs() { return originalPositionMs; }
    }

    /** Recreate the current source on an explicit Start even when position/seek
     * is unavailable. A verified callback + fresh FileInfo/DTO/open is still
     * required before the caller can call the result a source-level success.
     * Restore keeps its historical strict position requirement. */
    static ReloadTicket prepareReselect(MediaSession session,
            NativeCurrentSong.Snapshot pinned) {
        return prepareInternal(session,pinned,true);
    }

    static ReloadTicket prepareRestore(MediaSession session,
            NativeCurrentSong.Snapshot pinned) {
        return prepareInternal(session,pinned,false);
    }

    private static ReloadTicket prepareInternal(MediaSession session,
            NativeCurrentSong.Snapshot pinned,boolean positionOptional) {
        MediaController controller=verified(session,pinned);
        if(controller==null)return ReloadTicket.unavailable("NO_EXACT_SESSION");
        try {
            MediaMetadata metadata=controller.getMetadata();
            String rawMediaId=metadata==null?null:metadata.getString(
                MediaMetadata.METADATA_KEY_MEDIA_ID);
            if(rawMediaId==null||rawMediaId.isEmpty()||rawMediaId.length()>512
                    ||!pinned.id.equals(NativeYandexTrackLink.trackId(rawMediaId)))
                return ReloadTicket.unavailable("NO_EXACT_MEDIA_ID");
            PlaybackState state=controller.getPlaybackState();
            if(state==null)return ReloadTicket.unavailable("NO_PLAYBACK_STATE");
            MediaController.TransportControls controls=controller.getTransportControls();
            if(controls==null)return ReloadTicket.unavailable("NO_TRANSPORT");
            boolean playFromId=advertises(state,PlaybackState.ACTION_PLAY_FROM_MEDIA_ID);
            boolean prepareAndPlay=advertises(state,PlaybackState.ACTION_PREPARE_FROM_MEDIA_ID)
                &&advertises(state,PlaybackState.ACTION_PLAY);
            if(!playFromId && !prepareAndPlay)
                return ReloadTicket.unavailable("REPREPARE_NOT_SUPPORTED");
            long originalPositionMs=currentPositionMs(session,pinned);
            boolean canSeek=advertises(state,PlaybackState.ACTION_SEEK_TO);
            if(!positionOptional&&originalPositionMs<0L)
                return ReloadTicket.unavailable("ORIGINAL_POSITION_UNAVAILABLE");
            if(!positionOptional&&!canSeek)
                return ReloadTicket.unavailable("ORIGINAL_POSITION_SEEK_NOT_SUPPORTED");
            return new ReloadTicket(controls,rawMediaId,playFromId,prepareAndPlay,
                originalPositionMs,canSeek,positionOptional,null);
        } catch(Throwable ignored) {
            return ReloadTicket.unavailable("TRANSPORT_UNAVAILABLE");
        }
    }

    static String restore(MediaSession session,NativeCurrentSong.Snapshot pinned) {
        return prepareRestore(session,pinned).dispatchOnce();
    }

    private static MediaController verified(MediaSession session,
            NativeCurrentSong.Snapshot pinned) {
        if(session==null||pinned==null||pinned.id==null)return null;
        try {
            if(!session.isActive())return null;
            MediaController controller=session.getController();
            if(controller==null)return null;
            MediaMetadata metadata=controller.getMetadata();
            if(metadata==null)return null;
            String mediaId=metadata.getString(MediaMetadata.METADATA_KEY_MEDIA_ID);
            String mediaUri=metadata.getString(MediaMetadata.METADATA_KEY_MEDIA_URI);
            String idFromId=NativeYandexTrackLink.trackId(mediaId);
            String idFromUri=NativeYandexTrackLink.trackId(mediaUri);
            if(idFromId!=null&&idFromUri!=null&&!idFromId.equals(idFromUri))
                return null;
            String exact=idFromId!=null?idFromId:idFromUri;
            return pinned.id.equals(exact)?controller:null;
        }catch(Throwable ignored) {
            return null;
        }
    }

    private static boolean advertises(PlaybackState state,long action) {
        return state!=null&&(state.getActions()&action)==action;
    }
}
