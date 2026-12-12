package android.media.session;
public final class PlaybackState {
    public static final long ACTION_PAUSE=1, ACTION_STOP=2, ACTION_PLAY=4,
        ACTION_PLAY_FROM_MEDIA_ID=8, ACTION_PREPARE_FROM_MEDIA_ID=16,
        ACTION_SEEK_TO=32;
    public static final int STATE_STOPPED=1, STATE_PAUSED=2,
        STATE_PLAYING=3, STATE_BUFFERING=6;
    private final int state;
    private final long actions,position;
    public PlaybackState(int state,long actions,long position) {
        this.state=state;this.actions=actions;this.position=position;
    }
    public int getState(){return state;}
    public long getActions(){return actions;}
    public long getPosition(){return position;}
}
