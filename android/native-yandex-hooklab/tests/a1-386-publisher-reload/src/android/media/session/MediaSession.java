package android.media.session;
public final class MediaSession {
    public boolean active=true;
    public MediaController controller;
    public MediaSession(MediaController controller){this.controller=controller;}
    public boolean isActive(){return active;}
    public MediaController getController(){return controller;}
}
