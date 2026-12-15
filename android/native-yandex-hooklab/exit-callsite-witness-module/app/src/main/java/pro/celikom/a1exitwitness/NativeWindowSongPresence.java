package pro.celikom.a1exitwitness;

import java.util.Objects;

/**
 * Read-only CELIKOM presence consumer for the song ALREADY displayed by the window.
 * Does not observe FileInfo, infer playback identity, or control audio/Passport.
 * The optional publisher ID is used only when it was already bound to this exact
 * displayed snapshot by the existing state; it is never inferred from metadata.
 */
final class NativeWindowSongPresence {
    interface Reply { void done(String status, String error); }
    interface Provider { void query(String yandexTrackId, Reply reply); }

    static final class View {
        final String status;
        final boolean refreshing;
        final String error;

        View(String status, boolean refreshing, String error) {
            this.status=status;
            this.refreshing=refreshing;
            this.error=error;
        }

        String label(boolean signedIn) {
            if(!signedIn)return "Войдите, чтобы проверить версию песни CELIKOM";
            if(refreshing||"checking".equals(status))
                return "Проверяем наличие версии CELIKOM…";
            if("approved".equals(status))return "Версия CELIKOM доступна";
            if("pending".equals(status))return "На рассмотрении";
            if("none".equals(status))return "Версии CELIKOM нет";
            if("login_required".equals(error))
                return "Проверка версии требует повторного входа в CELIKOM";
            if("http_404".equals(error))
                return "Сервер CELIKOM не поддерживает проверку версии";
            if("http_429".equals(error))
                return "Проверка версии временно ограничена";
            if("http_5xx".equals(error))
                return "Сервер CELIKOM временно недоступен";
            if("invalid_track".equals(error))
                return "Не удалось проверить ID текущей песни CELIKOM";
            return "Не удалось проверить версию песни CELIKOM. Повторите проверку.";
        }
    }

    private final Provider provider;
    private final Runnable changed;
    private String songId;
    private String exactPublisherId;
    private long revision=-1L, ownerEpoch=-1L;
    private boolean signedIn, closed, localPending;
    private long generation;
    private View view=new View("unknown",false,"");

    NativeWindowSongPresence(Provider provider,Runnable changed) {
        this.provider=Objects.requireNonNull(provider);
        this.changed=Objects.requireNonNull(changed);
    }

    /**
     * Called for every window event, but requests only on identity/account changes.
     * stateSequence, pause, buffering and duplicate events never trigger polling.
     */
    void observe(String displayedId,String publisherId,long revision,long ownerEpoch,
            boolean signedIn) {
        String id=NativeYandexTrackLink.trackId(displayedId);
        String alias=NativeYandexTrackLink.trackId(publisherId);
        if(Objects.equals(id,alias))alias=null;
        final long request;
        synchronized(this) {
            if(closed)return;
            if(Objects.equals(songId,id)&&Objects.equals(exactPublisherId,alias)
                    &&this.revision==revision&&this.ownerEpoch==ownerEpoch
                    &&this.signedIn==signedIn)return;
            boolean sameDisplayedSong=Objects.equals(songId,id)
                &&this.revision==revision&&this.ownerEpoch==ownerEpoch
                &&this.signedIn==signedIn;
            songId=id;
            exactPublisherId=alias;
            this.revision=revision;
            this.ownerEpoch=ownerEpoch;
            this.signedIn=signedIn;
            if(!sameDisplayedSong)localPending=false;
            request=++generation;
            view=id==null||!signedIn
                ?new View("unknown",false,id==null?"invalid_track":"")
                :new View("checking",true,"");
        }
        if(id!=null&&signedIn)query(request,id,alias);
    }

    /** Explicit manual refresh; not used for every stateSequence. */
    void refresh() {
        final long request;
        final String id,alias;
        synchronized(this) {
            if(closed)return;
            request=++generation;
            id=songId;
            alias=exactPublisherId;
            view=id==null||!signedIn
                ?new View("unknown",false,id==null?"invalid_track":"")
                :new View("checking",true,"");
        }
        changed.run();
        if(id!=null&&isSignedIn())query(request,id,alias);
    }

    synchronized View view() {return view;}

    synchronized boolean matches(String id,long revision,long ownerEpoch) {
        return !closed&&Objects.equals(songId,NativeYandexTrackLink.trackId(id))
            &&this.revision==revision&&this.ownerEpoch==ownerEpoch;
    }

    /** A successful user submission is pending for this identity, even if an old
     * request finishes after it. The backend remains authoritative for approval. */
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

    private synchronized boolean isSignedIn() {return signedIn&&!closed;}

    private void query(long request,String id,String alias) {
        try {
            provider.query(id,(primary,firstError)->{
                if(!isCurrent(request))return;
                // Two confirmed identifiers can refer to the displayed revision.
                // Compare exact-ID presence only; never join via title/artist.
                if(alias==null||"approved".equals(primary)
                        &&(firstError==null||firstError.isEmpty())) {
                    apply(request,primary,firstError);
                    return;
                }
                try {
                    provider.query(alias,(secondary,secondError)->
                        apply(request,combine(primary,firstError,secondary,secondError),
                            combinedError(primary,firstError,secondary,secondError)));
                }catch(RuntimeException rejected) {
                    apply(request,
                        combine(primary,firstError,null,"network_or_response_error"),
                        combinedError(primary,firstError,null,"network_or_response_error"));
                }
            });
        }catch(RuntimeException rejected) {
            apply(request,null,"network_or_response_error");
        }
    }

    private synchronized boolean isCurrent(long request) {
        return !closed&&signedIn&&request==generation;
    }

    private void apply(long request,String status,String error) {
        boolean notify=false;
        synchronized(this) {
            if(!isCurrent(request))return;
            if(!valid(status)||error!=null&&!error.isEmpty()) {
                if(localPending) {
                    view=new View("pending",false,"");
                }else {
                    view=new View("unknown",false,
                        error!=null&&!error.isEmpty()?error:"invalid_status");
                }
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
        return "approved".equals(status)||"pending".equals(status)||"none".equals(status);
    }

    private static String combine(String a,String aError,String b,String bError) {
        boolean aOk=valid(a)&&(aError==null||aError.isEmpty());
        boolean bOk=valid(b)&&(bError==null||bError.isEmpty());
        if(aOk&&"approved".equals(a)||bOk&&"approved".equals(b))return "approved";
        if(aOk&&"pending".equals(a)||bOk&&"pending".equals(b))return "pending";
        return aOk&&bOk?"none":"unknown";
    }

    private static String combinedError(String a,String aError,String b,String bError) {
        String status=combine(a,aError,b,bError);
        if(valid(status))return "";
        if(aError!=null&&!aError.isEmpty())return aError;
        if(bError!=null&&!bError.isEmpty())return bError;
        return "invalid_status";
    }
}
