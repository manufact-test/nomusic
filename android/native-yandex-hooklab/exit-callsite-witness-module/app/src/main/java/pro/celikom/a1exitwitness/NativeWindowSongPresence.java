package pro.celikom.a1exitwitness;

import java.util.Objects;

/**
 * Status-only observer for the song ALREADY selected by CELIKOM's window.
 *
 * The displayed MediaSession ID identifies the UI snapshot, NOT the publisher
 * catalogue row. A negative catalogue response for a MediaSession ID would
 * incorrectly unlock Suggest and Upload for a song with an existing version.
 *
 * Only a publisher ID already bound by NativeCurrentSong to this same
 * revision/owner epoch may be sent to tracks/version-status. This class
 * never resolves audio, reads FileInfo, or guesses an ID from song labels.
 */
final class NativeWindowSongPresence {
    interface Reply { void done(String status,String error); }
    interface Provider { void query(String publisherTrackId,Reply reply); }

    static final class View {
        final String status;
        final boolean refreshing;
        final String error;

        View(String status,boolean refreshing,String error) {
            this.status=status;
            this.refreshing=refreshing;
            this.error=error;
        }

        String label(boolean signedIn) {
            if(!signedIn)return "Войдите, чтобы проверить версию песни CELIKOM";
            if(refreshing||"checking".equals(status)||"identity_pending".equals(error))
                return "Проверяем наличие версии CELIKOM…";
            if("approved".equals(status))
                return "Версия песни CELIKOM доступна для подмены";
            if("pending".equals(status))
                return "Версия песни CELIKOM на проверке";
            if("none".equals(status))
                return "Версия песни CELIKOM ещё не загружена";
            if("login_required".equals(error))
                return "Войдите, чтобы проверить версию песни CELIKOM";
            if("http_404".equals(error))
                return "Сервер CELIKOM не поддерживает проверку версии. Обратитесь в поддержку.";
            if("http_429".equals(error))
                return "Проверка версии временно ограничена. Повторите позже.";
            if("http_5xx".equals(error))
                return "Сервер CELIKOM временно недоступен. Повторите проверку.";
            return "Не удалось проверить версию песни CELIKOM";
        }
    }

    private final Provider provider;
    private final Runnable changed;
    private String songId,exactPublisherId;
    private long revision=-1L,ownerEpoch=-1L,generation;
    private boolean signedIn,closed,localPending;
    private View view=new View("unknown",false,"identity_pending");

    NativeWindowSongPresence(Provider provider,Runnable changed) {
        this.provider=Objects.requireNonNull(provider);
        this.changed=Objects.requireNonNull(changed);
    }

    /** Called whenever the already-selected current-song snapshot is published. */
    void observe(String displayedId,String publisherId,long revision,long ownerEpoch,
            boolean signedIn) {
        String id=NativeYandexTrackLink.trackId(displayedId);
        // Caller passes only publisherTrackIdForState(), which verifies BOTH the
        // revision and owner epoch; a mere numeric MediaSession ID is not a fallback.
        String exactPublisher=NativeYandexTrackLink.trackId(publisherId);
        final long request;
        final boolean shouldQuery;
        synchronized(this) {
            if(closed)return;
            if(Objects.equals(songId,id)&&Objects.equals(exactPublisherId,exactPublisher)
                    &&this.revision==revision&&this.ownerEpoch==ownerEpoch
                    &&this.signedIn==signedIn)return;
            boolean sameSong=Objects.equals(songId,id)
                &&this.revision==revision&&this.ownerEpoch==ownerEpoch
                &&this.signedIn==signedIn;
            // A successful submission is tied to a specific catalogue row.
            // If that verified publisher key changes, the old PENDING must not
            // leak onto the new row even when the displayed revision is equal.
            boolean sameCatalogueKey=Objects.equals(exactPublisherId,exactPublisher);
            songId=id;
            exactPublisherId=exactPublisher;
            this.revision=revision;
            this.ownerEpoch=ownerEpoch;
            this.signedIn=signedIn;
            if(!sameSong||!sameCatalogueKey)localPending=false;
            request=++generation;
            shouldQuery=id!=null&&signedIn&&exactPublisher!=null;
            view=initialView(id,signedIn,exactPublisher,localPending);
        }
        if(shouldQuery)query(request,exactPublisher);
    }

    /** Refreshes only the status API, never the source/renderer/FileInfo path. */
    void refresh() {
        final long request;
        final String publisherId;
        final boolean shouldQuery;
        synchronized(this) {
            if(closed)return;
            request=++generation;
            publisherId=exactPublisherId;
            shouldQuery=songId!=null&&signedIn&&publisherId!=null;
            view=initialView(songId,signedIn,publisherId,localPending);
        }
        changed.run();
        if(shouldQuery)query(request,publisherId);
    }

    private static View initialView(String id,boolean signed,String publisherId,
            boolean localPending) {
        if(id==null)return new View("unknown",false,"invalid_track");
        if(!signed)return new View("unknown",false,"login_required");
        if(localPending)return new View("pending",false,"");
        if(publisherId==null)return new View("unknown",false,"identity_pending");
        return new View("checking",true,"");
    }

    synchronized View view() {return view;}

    synchronized boolean matches(String id,long revision,long ownerEpoch) {
        return !closed&&Objects.equals(songId,NativeYandexTrackLink.trackId(id))
            &&this.revision==revision&&this.ownerEpoch==ownerEpoch;
    }

    /** The checked catalogue key must still match this exact displayed revision. */
    synchronized boolean matchesPublisher(String displayedId,String publisherId,
            long revision,long ownerEpoch) {
        return publisherId!=null&&matches(displayedId,revision,ownerEpoch)
            &&Objects.equals(exactPublisherId,NativeYandexTrackLink.trackId(publisherId));
    }

    /** A successful user submission remains pending until newer proof exists. */
    void markPending(String id,long revision,long ownerEpoch) {
        boolean notify=false;
        synchronized(this) {
            if(matches(id,revision,ownerEpoch)&&signedIn
                    &&!"approved".equals(view.status)) {
                ++generation;
                localPending=true;
                view=new View("pending",false,"");
                notify=true;
            }
        }
        if(notify)changed.run();
    }

    synchronized void close() {
        closed=true;
        ++generation;
    }

    private void query(long request,String publisherId) {
        try {
            provider.query(publisherId,(status,error)->apply(request,status,error));
        }catch(RuntimeException failure) {
            apply(request,null,"network_or_response_error");
        }
    }

    private void apply(long request,String status,String error) {
        boolean notify=false;
        synchronized(this) {
            if(closed||!signedIn||request!=generation)return;
            if(error!=null&&!error.isEmpty()||!valid(status)) {
                view=localPending?new View("pending",false,"")
                    :new View("unknown",false,error!=null&&!error.isEmpty()
                        ?error:"invalid_status");
            }else {
                if("approved".equals(status))localPending=false;
                view=new View(localPending&&"none".equals(status)?"pending":status,
                    false,"");
            }
            notify=true;
        }
        if(notify)changed.run();
    }

    private static boolean valid(String status) {
        return "approved".equals(status)||"pending".equals(status)
            ||"none".equals(status);
    }
}
