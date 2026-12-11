package pro.celikom.a1exitwitness;

import android.media.MediaMetadata;
import android.media.session.MediaController;
import android.media.session.MediaSession;
import android.media.session.PlaybackState;

/**
 * User-requested publisher transport, distinct from CELIKOM grant activation.
 * Only public actions advertised by the selected ORIGINAL publisher MediaSession
 * may be dispatched. No synthetic seek, queue skip, audio/source rewrite or
 * guessed track ID is permitted. A successful dispatch is NOT acoustic proof.
 */
final class NativePublisherTransport {
    private NativePublisherTransport() {}

    static String stop(MediaSession session,NativeCurrentSong.Snapshot pinned) {
        MediaController controller=verified(session,pinned);
        if(controller==null)return "NO_EXACT_SESSION";
        try {
            PlaybackState state=controller.getPlaybackState();
            if(state==null)return "NO_PLAYBACK_STATE";
            if(state.getState()==PlaybackState.STATE_PAUSED
                    ||state.getState()==PlaybackState.STATE_STOPPED)
                return "ALREADY_STOPPED";
            MediaController.TransportControls controls=controller.getTransportControls();
            if(controls==null)return "NO_TRANSPORT";
            if(advertises(state,PlaybackState.ACTION_PAUSE)) {
                controls.pause();
                return "PAUSE_DISPATCHED";
            }
            if(advertises(state,PlaybackState.ACTION_STOP)) {
                controls.stop();
                return "STOP_DISPATCHED";
            }
            return "PAUSE_NOT_SUPPORTED";
        }catch(Throwable ignored) {
            return "TRANSPORT_UNAVAILABLE";
        }
    }

    static String restore(MediaSession session,NativeCurrentSong.Snapshot pinned) {
        MediaController controller=verified(session,pinned);
        if(controller==null)return "NO_EXACT_SESSION";
        try {
            MediaMetadata metadata=controller.getMetadata();
            String rawMediaId=metadata==null?null:metadata.getString(
                MediaMetadata.METADATA_KEY_MEDIA_ID);
            // Do not feed a URL, a guessed numeric track or a cached next-song
            // key to publisher playback controls: dispatch the publisher's
            // *exact* currently advertised mediaId, or do nothing.
            if(rawMediaId==null||rawMediaId.isEmpty()||rawMediaId.length()>512
                    ||!pinned.id.equals(NativeYandexTrackLink.trackId(rawMediaId)))
                return "NO_EXACT_MEDIA_ID";
            PlaybackState state=controller.getPlaybackState();
            if(state==null||!advertises(state,PlaybackState.ACTION_PLAY_FROM_MEDIA_ID))
                return "REPREPARE_NOT_SUPPORTED";
            MediaController.TransportControls controls=controller.getTransportControls();
            if(controls==null)return "NO_TRANSPORT";
            controls.playFromMediaId(rawMediaId,null);
            // A transport request is not evidence that the publisher reopened
            // its source. Owner handset confirmation is still required.
            return "REPREPARE_REQUESTED";
        }catch(Throwable ignored) {
            return "TRANSPORT_UNAVAILABLE";
        }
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
