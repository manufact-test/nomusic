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
        c.playback=new PlaybackState(PlaybackState.STATE_PLAYING,actions,12000L);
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
