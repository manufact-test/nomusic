package android.media.session;
import android.media.MediaMetadata;
public final class MediaController {
    public MediaMetadata metadata;
    public PlaybackState playback;
    public TransportControls controls=new TransportControls();
    public MediaMetadata getMetadata(){return metadata;}
    public PlaybackState getPlaybackState(){return playback;}
    public TransportControls getTransportControls(){return controls;}
    public static class TransportControls {
        public String selectedId;
        public int reloadCount,prepareCount,playCount,pauseCount,stopCount;
        public void playFromMediaId(String id,Object extras){selectedId=id;reloadCount++;}
        public void prepareFromMediaId(String id,Object extras){selectedId=id;prepareCount++;}
        public void play(){playCount++;}
        public void pause(){pauseCount++;}
        public void stop(){stopCount++;}
    }
}
