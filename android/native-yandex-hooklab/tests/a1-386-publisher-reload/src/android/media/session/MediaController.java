package android.media.session;
import android.media.MediaMetadata;
public final class MediaController {
    public MediaMetadata metadata;
    public PlaybackState playback;
    public TransportControls controls=new TransportControls();
    public MediaController(){controls.owner=this;}
    public MediaMetadata getMetadata(){return metadata;}
    public PlaybackState getPlaybackState(){return playback;}
    public TransportControls getTransportControls(){return controls;}
    public static class TransportControls {
        MediaController owner;
        public String selectedId;
        public long lastSeekPositionMs=-1L;
        public int reloadCount,prepareCount,playCount,pauseCount,stopCount,seekCount;
        public void playFromMediaId(String id,Object extras){selectedId=id;reloadCount++;}
        public void prepareFromMediaId(String id,Object extras){selectedId=id;prepareCount++;}
        public void play(){playCount++;}
        public void pause(){pauseCount++;}
        public void stop(){stopCount++;}
        public void seekTo(long positionMs) {
            seekCount++;lastSeekPositionMs=positionMs;
            if(owner!=null&&owner.playback!=null)
                owner.playback=new PlaybackState(owner.playback.getState(),
                    owner.playback.getActions(),positionMs);
        }
    }
}
