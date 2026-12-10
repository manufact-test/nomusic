package pro.celikom.a1exitwitness;

/**
 * Read-only, app-local identification of the CURRENT MediaSession song.
 * A FileInfo request is NOT a current-song signal: it can belong to prefetch.
 * A session's published MediaMetadata is current playback presentation state.
 * Unknown/ambiguous identity fails closed: NEVER suggest/upload a guessed song.
 */
final class NativeCurrentSong {
    static final class Snapshot {
        final String id, title, artist, album;
        final long durationMs, revision;
        Snapshot(String id,String title,String artist,String album,
                long durationMs,long revision) {
            this.id=id;
            this.title=title;
            this.artist=artist;
            this.album=album;
            this.durationMs=durationMs;
            this.revision=revision;
        }
        boolean canSuggest() {return id!=null;}
        boolean canUpload() {return id!=null &&
            durationMs>=1000L && durationMs<=86400000L;}
        String display() {
            if(id==null)return "Текущая песня не определена";
            if(!title.isEmpty())
                return title+(artist.isEmpty()?"":" — "+artist);
            return "Песня Яндекс Музыки · Track ID "+id;
        }
    }

    private Snapshot current;
    private long revision;

    /** Only explicit publisher track identifiers count. */
    synchronized void observe(String mediaId,String mediaUri,
            long durationMs,String title,String artist,String album) {
        revision++;
        String id=NativeYandexTrackLink.trackId(mediaId);
        if(id==null)id=NativeYandexTrackLink.trackId(mediaUri);
        if(id==null) {
            current=null;
            return;
        }
        current=new Snapshot(id,label(title),label(artist),label(album),
            durationMs>=1000L&&durationMs<=86400000L?durationMs:0L,revision);
    }

    synchronized void clear() {revision++;current=null;}

    synchronized Snapshot snapshot() {return current;}

    synchronized boolean same(Snapshot pinned,boolean requiresDuration) {
        Snapshot now=current;
        return pinned!=null && now!=null && pinned.revision==now.revision
            && pinned.id.equals(now.id)
            && (!requiresDuration || now.canUpload());
    }

    private static String label(String s) {
        if(s==null)return "";
        String clean=s.trim().replaceAll("[\\p{Cntrl}]+"," ");
        return clean.length()<=240?clean:clean.substring(0,240);
    }
}
