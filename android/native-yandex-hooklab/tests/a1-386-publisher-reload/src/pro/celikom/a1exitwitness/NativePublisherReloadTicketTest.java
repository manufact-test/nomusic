package pro.celikom.a1exitwitness;
import android.media.MediaMetadata;
import android.media.session.MediaController;
import android.media.session.MediaSession;
import android.media.session.PlaybackState;
public final class NativePublisherReloadTicketTest {
    private static int cases;
    private static void check(boolean yes,String description){
        cases++;if(!yes)throw new AssertionError(description);
    }
    private static NativeCurrentSong.Snapshot pin(String id){
        return new NativeCurrentSong.Snapshot(id,"Song","Artist","Album",180000L,1L);
    }
    private static MediaSession session(String id,String uri,long actions){
        MediaController c=new MediaController();
        c.metadata=new MediaMetadata().put(MediaMetadata.METADATA_KEY_MEDIA_ID,id)
            .put(MediaMetadata.METADATA_KEY_MEDIA_URI,uri);
        c.playback=new PlaybackState(PlaybackState.STATE_PLAYING,
            actions|PlaybackState.ACTION_SEEK_TO,12000L);
        return new MediaSession(c);
    }
    public static void main(String[] args) {
        String id="123456";
        NativeCurrentSong.Snapshot pinned=pin(id);
        MediaSession live=session(id,null,PlaybackState.ACTION_PLAY_FROM_MEDIA_ID);
        NativePublisherTransport.ReloadTicket ticket=
            NativePublisherTransport.prepareRestore(live,pinned);
        check(ticket.available(),"exact publisher supports one-shot reload");
        check("onPlayFromMediaId".equals(ticket.callbackName()),
            "ticket binds exact PlayFromMediaId callback");
        check("AVAILABLE".equals(ticket.unavailableReason()),"preflight success");
        check(ticket.originalPositionMs()==12000L,
            "preflight pins the exact live publisher position");
        check("RELOAD_NOT_DISPATCHED".equals(ticket.seekToOriginalPosition()),
            "position cannot be changed before exact reselect");
        // Exact Player.stop() can make the platform Session inactive and erase
        // metadata BEFORE reload; the preflight ticket retains the pinned id.
        MediaController.TransportControls controls=live.controller.controls;
        live.active=false;
        live.controller.metadata=null;
        live.controller.playback=null;
        check("REPREPARE_REQUESTED".equals(ticket.dispatchOnce()),
            "pre-stopped exact media ID is dispatched once");
        check(id.equals(controls.selectedId)&&controls.reloadCount==1,
            "only original exact publisher media ID used");
        check("RELOAD_ALREADY_DISPATCHED".equals(ticket.dispatchOnce()),
            "duplicate Restore cannot resend control command");
        check(controls.reloadCount==1,"one-shot enforced");
        check("NO_EXACT_SESSION".equals(
            NativePublisherTransport.restore(live,pinned)),
            "old post-stop fresh lookup would lose current session");
        live.active=true;
        live.controller.metadata=new MediaMetadata()
            .put(MediaMetadata.METADATA_KEY_MEDIA_ID,id);
        live.controller.playback=new PlaybackState(PlaybackState.STATE_PAUSED,
            PlaybackState.ACTION_SEEK_TO|PlaybackState.ACTION_STOP,12000L);
        check("ORIGINAL_POSITION_SEEK_REQUESTED".equals(
            ticket.seekToOriginalPosition()),
            "reselected original source receives the captured seek position");
        check(controls.seekCount==1&&controls.lastSeekPositionMs==12000L,
            "only the captured same-track position is sent");
        check(ticket.isOriginalPositionRestored(live,pinned),
            "same-track position is verified after seek");
        check("ORIGINAL_POSITION_ALREADY_SEEKED".equals(
            ticket.seekToOriginalPosition()),
            "position restoration is one-shot");

        check(!NativePublisherTransport.prepareRestore(
            session("654321",null,PlaybackState.ACTION_PLAY_FROM_MEDIA_ID),
            pinned).available(),"other track ID rejected");
        check(!NativePublisherTransport.prepareRestore(
            session(id,"https://music.yandex.ru/track/999999",
                PlaybackState.ACTION_PLAY_FROM_MEDIA_ID),pinned).available(),
            "conflicting publisher mediaId and URI rejected");
        check("REPREPARE_NOT_SUPPORTED".equals(
            NativePublisherTransport.prepareRestore(session(id,null,
                PlaybackState.ACTION_PLAY),pinned).unavailableReason()),
            "absent publisher reload actions fail closed");
        MediaSession noSeek=session(id,null,PlaybackState.ACTION_PLAY_FROM_MEDIA_ID);
        noSeek.controller.playback=new PlaybackState(PlaybackState.STATE_PLAYING,
            PlaybackState.ACTION_PLAY_FROM_MEDIA_ID,12000L);
        check("ORIGINAL_POSITION_SEEK_NOT_SUPPORTED".equals(
            NativePublisherTransport.prepareRestore(noSeek,pinned).unavailableReason()),
            "restore fails closed when exact seek is not advertised");
        MediaSession noPosition=session(id,null,
            PlaybackState.ACTION_PLAY_FROM_MEDIA_ID|PlaybackState.ACTION_SEEK_TO);
        noPosition.controller.playback=new PlaybackState(PlaybackState.STATE_PLAYING,
            PlaybackState.ACTION_PLAY_FROM_MEDIA_ID|PlaybackState.ACTION_SEEK_TO,-1L);
        check("ORIGINAL_POSITION_UNAVAILABLE".equals(
            NativePublisherTransport.prepareRestore(noPosition,pinned).unavailableReason()),
            "restore fails closed without a real publisher position");
        MediaSession stoppable=session(id,null,
            PlaybackState.ACTION_STOP|PlaybackState.ACTION_PAUSE);
        check("STOP_REQUESTED".equals(NativePublisherTransport.stop(stoppable,pinned))
                &&stoppable.controller.controls.stopCount==1
                &&stoppable.controller.controls.pauseCount==0,
            "Stop dispatches real MediaSession STOP when advertised");
        MediaSession pauseOnly=session(id,null,PlaybackState.ACTION_PAUSE);
        check("STOP_NOT_SUPPORTED".equals(NativePublisherTransport.stop(pauseOnly,pinned))
                &&pauseOnly.controller.controls.pauseCount==0,
            "Stop never degrades into ordinary Pause");

        MediaSession prepare=session(id,null,
            PlaybackState.ACTION_PREPARE_FROM_MEDIA_ID|PlaybackState.ACTION_PLAY);
        NativePublisherTransport.ReloadTicket prepared=
            NativePublisherTransport.prepareRestore(prepare,pinned);
        check(prepared.available(),"advertised prepare and play accepted");
        check("onPrepareFromMediaId".equals(prepared.callbackName()),
            "ticket binds exact PrepareFromMediaId callback");
        prepare.active=false;
        check("PREPARE_AND_PLAY_REQUESTED".equals(prepared.dispatchOnce()),
            "pre-stopped prepare and play dispatched");
        check(id.equals(prepare.controller.controls.selectedId)
            &&prepare.controller.controls.prepareCount==1
            &&prepare.controller.controls.playCount==1,
            "prepare and play use exact same media ID");
        check("RELOAD_ALREADY_DISPATCHED".equals(prepared.dispatchOnce()),
            "prepare/play ticket is one-shot");
        check(prepare.controller.controls.prepareCount==1,
            "no duplicate prepare");
        System.out.println("PASS: "+cases+" exact publisher reload preflight cases");
    }
}
