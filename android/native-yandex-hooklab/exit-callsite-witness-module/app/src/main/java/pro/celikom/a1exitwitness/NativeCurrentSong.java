package pro.celikom.a1exitwitness;

import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * One read-only source of current-song, version-presence and connection state.
 * Snapshot.id comes only from the selected active MediaSession. The exact
 * publisher FileInfo Track ID is stored separately and never replaces it.
 * FileInfo/prefetch and title/artist guesses never select the current song.
 */
final class NativeCurrentSong {
    interface Observer { void onChanged(State state); }

    static final class Metadata {
        final String id,metadataPublisherTrackId,title,artist,album;
        final long durationMs;

        private Metadata(String id,String metadataPublisherTrackId,
                String title,String artist,String album,long durationMs) {
            this.id=id;
            this.metadataPublisherTrackId=NativeYandexTrackLink.publicTrackId(
                metadataPublisherTrackId);
            this.title=label(title);
            this.artist=label(artist);
            this.album=label(album);
            this.durationMs=durationMs>=1000L&&durationMs<=86400000L?durationMs:0L;
        }

        static Metadata from(String mediaId,String mediaUri,long durationMs,
                String title,String artist,String album) {
            String idFromMediaId=NativeYandexTrackLink.trackId(mediaId);
            String idFromMediaUri=NativeYandexTrackLink.trackId(mediaUri);
            String publicMediaId=NativeYandexTrackLink.publicTrackIdFromUri(mediaId);
            String publicMediaUri=NativeYandexTrackLink.publicTrackIdFromUri(mediaUri);
            // MEDIA_ID may be a short app-local MediaSession key (for example 93).
            // Preserve it for snapshot pinning; keep a canonical long MEDIA_URI ID
            // separately for Yandex links and proposal requests.
            if(publicMediaId!=null&&publicMediaUri!=null
                    &&!publicMediaId.equals(publicMediaUri))return null;
            String id=idFromMediaId!=null?idFromMediaId:idFromMediaUri;
            String publicId=publicMediaId!=null?publicMediaId:publicMediaUri;
            return id==null?null:new Metadata(id,publicId,title,artist,album,durationMs);
        }
    }

    /**
     * Correlates FileInfo publisher IDs with metadata revisions without comparing
     * publisher IDs to MediaSession IDs. A late current-track request can be proven
     * by matching the already-bound publisher ID for the current revision; a
     * next-track prefetch can be proven by differing from the previous revision's
     * already-bound publisher ID and arriving before the next metadata callback;
     * if the next revision's publisher ID is already known, the request must match it.
     * If that publisher-to-publisher evidence is unavailable, the request stays
     * unbound rather than being guessed.
     *
     * FileInfo grant/cache prefetch remains independent from revision association.
     */
    static final class PublisherFileInfoRevisionCorrelation {
        static final long REQUEST_TTL_MS=120000L;
        static final class Request {
            final String key,publisherTrackId;
            final long sequence,capturedAtMs,ownerEpoch,metadataSequence,songRevision;
            final long callbackSequence,metadataCallbackSequence;
            final boolean prefetchProven;
            final java.lang.ref.WeakReference<Object> mediaSession;
            volatile java.lang.ref.WeakReference<Object> mediaItem;
            volatile long mediaItemOwnerEpoch=-1L,mediaItemCallSequence=-1L;
            volatile boolean mediaItemConflicted;
            volatile boolean responseCorrelationConflicted;
            boolean pending;
            long boundRevision=-1L;
            Request(String key,String publisherTrackId,long sequence,long capturedAtMs,
                    Object mediaSession,long ownerEpoch,long metadataSequence,long songRevision,
                    long callbackSequence,long metadataCallbackSequence,boolean prefetchProven) {
                this.key=key;this.publisherTrackId=publisherTrackId;this.sequence=sequence;
                this.capturedAtMs=capturedAtMs;
                this.mediaSession=mediaSession==null?null:
                    new java.lang.ref.WeakReference<>(mediaSession);
                this.ownerEpoch=ownerEpoch;this.metadataSequence=metadataSequence;
                this.songRevision=songRevision;this.callbackSequence=callbackSequence;
                this.metadataCallbackSequence=metadataCallbackSequence;
                this.prefetchProven=prefetchProven;
                this.pending=mediaSession!=null;
            }
        }
        private final java.util.LinkedHashMap<String,Request> requests=
            new java.util.LinkedHashMap<>();
        private long nextSequence;

        private static final Object UI_ACTION_LOCK=new Object();
        private static final java.util.LinkedHashMap<String,UiActionCandidate> UI_ACTION_CANDIDATES=
            new java.util.LinkedHashMap<>();

        private static final class UiActionCandidate {
            String publisherTrackId;
            final long ownerEpoch,songRevision;
            long capturedAtMs;
            final java.lang.ref.WeakReference<Object> mediaSession;
            boolean conflicted;
            UiActionCandidate(Request request,String publicId,Object session) {
                publisherTrackId=publicId;
                ownerEpoch=request.ownerEpoch;
                songRevision=request.songRevision;
                capturedAtMs=request.capturedAtMs;
                mediaSession=new java.lang.ref.WeakReference<>(session);
            }
        }

        private static String uiActionKey(long ownerEpoch,long songRevision) {
            return ownerEpoch+":"+songRevision;
        }

        private static void purgeUiActionCandidatesLocked(long nowMs) {
            java.util.Iterator<java.util.Map.Entry<String,UiActionCandidate>> iterator=
                UI_ACTION_CANDIDATES.entrySet().iterator();
            while(iterator.hasNext()) {
                UiActionCandidate candidate=iterator.next().getValue();
                long age=nowMs-candidate.capturedAtMs;
                if(candidate.mediaSession.get()==null||age<0L||age>REQUEST_TTL_MS)
                    iterator.remove();
            }
        }

        private static boolean recordUiActionCandidate(Request request) {
            if(request==null||request.songRevision<0L||request.ownerEpoch<0L
                    ||request.prefetchProven||request.mediaSession==null)return false;
            String publicId=NativeYandexTrackLink.publicTrackId(request.publisherTrackId);
            Object session=request.mediaSession.get();
            long nowMs=System.currentTimeMillis();
            long age=nowMs-request.capturedAtMs;
            if(publicId==null||session==null||age<0L||age>REQUEST_TTL_MS)return false;
            boolean changed=false;
            synchronized(UI_ACTION_LOCK) {
                purgeUiActionCandidatesLocked(nowMs);
                String key=uiActionKey(request.ownerEpoch,request.songRevision);
                UiActionCandidate previous=UI_ACTION_CANDIDATES.get(key);
                if(previous==null) {
                    UI_ACTION_CANDIDATES.put(key,new UiActionCandidate(request,publicId,session));
                    changed=true;
                } else if(!previous.conflicted) {
                    Object previousSession=previous.mediaSession.get();
                    if(previousSession!=session
                            ||!Objects.equals(previous.publisherTrackId,publicId)) {
                        previous.publisherTrackId=null;
                        previous.conflicted=true;
                        changed=true;
                    } else {
                        previous.capturedAtMs=request.capturedAtMs;
                    }
                }
                while(UI_ACTION_CANDIDATES.size()>64)
                    UI_ACTION_CANDIDATES.remove(UI_ACTION_CANDIDATES.keySet().iterator().next());
            }
            return changed;
        }

        static String uiActionPublicTrackIdForRevision(long revision,long ownerEpoch,long nowMs) {
            if(revision<0L||ownerEpoch<0L)return null;
            synchronized(UI_ACTION_LOCK) {
                purgeUiActionCandidatesLocked(nowMs);
                UiActionCandidate candidate=UI_ACTION_CANDIDATES.get(
                    uiActionKey(ownerEpoch,revision));
                if(candidate==null||candidate.conflicted)return null;
                return NativeYandexTrackLink.publicTrackId(candidate.publisherTrackId);
            }
        }

        static void clearUiActionCandidates() {
            synchronized(UI_ACTION_LOCK) {UI_ACTION_CANDIDATES.clear();}
        }

        static void clearUiActionCandidatesForOwnerEpoch(long ownerEpoch) {
            synchronized(UI_ACTION_LOCK) {
                if(ownerEpoch<0L) {UI_ACTION_CANDIDATES.clear();return;}
                java.util.Iterator<java.util.Map.Entry<String,UiActionCandidate>> iterator=
                    UI_ACTION_CANDIDATES.entrySet().iterator();
                while(iterator.hasNext()) {
                    if(iterator.next().getValue().ownerEpoch==ownerEpoch)iterator.remove();
                }
            }
        }

        static void clearUiActionCandidatesForSession(Object session) {
            if(session==null)return;
            synchronized(UI_ACTION_LOCK) {
                java.util.Iterator<java.util.Map.Entry<String,UiActionCandidate>> iterator=
                    UI_ACTION_CANDIDATES.entrySet().iterator();
                while(iterator.hasNext()) {
                    UiActionCandidate candidate=iterator.next().getValue();
                    if(candidate.mediaSession.get()==session)iterator.remove();
                }
            }
        }

        void record(String key,String publisherTrackId,Object mediaSession,
                long ownerEpoch,long metadataSequence,long songRevision,
                long callbackSequence,long metadataCallbackSequence,long nowMs) {
            record(key,publisherTrackId,mediaSession,ownerEpoch,metadataSequence,songRevision,
                callbackSequence,metadataCallbackSequence,nowMs,false);
        }

        /**
         * A request may enter the next-song path only when its caller has already
         * been proven to be an explicit next-song prefetch. Callback order alone is
         * never sufficient to classify a request as prefetch.
         */
        void record(String key,String publisherTrackId,Object mediaSession,
                long ownerEpoch,long metadataSequence,long songRevision,
                long callbackSequence,long metadataCallbackSequence,long nowMs,
                boolean prefetchProven) {
            recordAndGet(key,publisherTrackId,mediaSession,ownerEpoch,metadataSequence,
                songRevision,callbackSequence,metadataCallbackSequence,nowMs,prefetchProven);
        }

        Request recordAndGet(String key,String publisherTrackId,Object mediaSession,
                long ownerEpoch,long metadataSequence,long songRevision,
                long callbackSequence,long metadataCallbackSequence,long nowMs,
                boolean prefetchProven) {
            Request request;
            synchronized(this) {
                if(key==null||key.isEmpty()||publisherTrackId==null)return null;
                request=new Request(key,publisherTrackId,++nextSequence,nowMs,
                    mediaSession,ownerEpoch,metadataSequence,songRevision,
                    callbackSequence,metadataCallbackSequence,prefetchProven);
                requests.put(key,request);
                while(requests.size()>64)requests.remove(requests.keySet().iterator().next());
            }
            if(recordUiActionCandidate(request))
                NativeCurrentSong.publishActiveUiActionCandidateChange();
            return request;
        }

        /** Attach only the MediaItem observed in the exact signed producer call frame. */
        synchronized boolean attachMediaItemWitness(Request candidate,Object mediaItem,
                long ownerEpoch,long callSequence) {
            if(candidate==null||mediaItem==null||ownerEpoch<0L||callSequence<=0L
                    ||candidate.ownerEpoch!=ownerEpoch)return false;
            Request current=requests.get(candidate.key);
            if(current!=candidate||current.sequence!=candidate.sequence)return false;
            Object previous=current.mediaItem==null?null:current.mediaItem.get();
            if(current.mediaItemCallSequence>0L) {
                if(previous!=mediaItem||current.mediaItemCallSequence!=callSequence)
                    current.mediaItemConflicted=true;
                return !current.mediaItemConflicted;
            }
            current.mediaItem=new java.lang.ref.WeakReference<>(mediaItem);
            current.mediaItemOwnerEpoch=ownerEpoch;
            current.mediaItemCallSequence=callSequence;
            return true;
        }

        private boolean validPending(Request request,long ownerEpoch,long nowMs) {
            long age=nowMs-request.capturedAtMs;
            Object captured=request.mediaSession==null?null:request.mediaSession.get();
            if(captured==null||age<0L||age>REQUEST_TTL_MS
                    ||request.ownerEpoch!=ownerEpoch) {
                request.pending=false;request.boundRevision=-1L;return false;
            }
            return true;
        }

        private Request claimUnique(java.util.ArrayList<Request> candidates) {
            if(candidates.size()!=1) {
                for(Request candidate:candidates) {
                    candidate.pending=false;candidate.boundRevision=-1L;
                }
                return null;
            }
            Request selected=candidates.get(0);
            selected.pending=false;selected.boundRevision=-1L;
            return selected;
        }

        /**
         * Current-song path. The request remains attached to the exact metadata
         * callback/revision while playback-state callbacks may advance the broader
         * MediaSession activity sequence. Explicitly proven prefetches are excluded.
         * Once the current publisher ID is known, only that same publisher ID may
         * bind to this revision.
         */
        synchronized Request claimForCurrentMetadata(Object session,long metadataSequence,
                long currentRevision,long ownerEpoch,long currentMetadataCallbackSequence,
                String currentPublisherTrackId,long nowMs) {
            if(session==null||metadataSequence<=0L||currentRevision<0L)return null;
            java.util.ArrayList<Request> candidates=new java.util.ArrayList<>();
            for(Request request:requests.values()) {
                if(!request.pending||!validPending(request,ownerEpoch,nowMs))continue;
                if(request.prefetchProven)continue;
                if(request.mediaSession.get()!=session)continue;
                if(request.metadataSequence<metadataSequence) {
                    request.pending=false;request.boundRevision=-1L;continue;
                }
                if(request.metadataSequence!=metadataSequence)continue;
                if(request.songRevision!=currentRevision) {
                    request.pending=false;request.boundRevision=-1L;continue;
                }
                boolean sameKnownPublisher=currentPublisherTrackId!=null
                    &&currentPublisherTrackId.equals(request.publisherTrackId);
                if(currentPublisherTrackId!=null&&!sameKnownPublisher)continue;
                boolean exactCurrentMetadata=request.metadataCallbackSequence>0L
                    &&request.metadataCallbackSequence==currentMetadataCallbackSequence;
                if(!exactCurrentMetadata&&!sameKnownPublisher)continue;
                candidates.add(request);
            }
            return claimUnique(candidates);
        }

        /**
         * Next-song prefetch path. The request must carry explicit prefetch proof;
         * callback order and a different publisher ID are only secondary consistency
         * checks, never evidence that a request is a prefetch. The previous song's
         * publisher ID must be known, and any already-known next ID must match.
         */
        synchronized Request claimForNextMetadata(Object session,long metadataSequence,
                long currentRevision,long ownerEpoch,long currentCallbackSequence,
                long currentMetadataCallbackSequence,String previousPublisherTrackId,
                String currentPublisherTrackId,long nowMs) {
            if(session==null||metadataSequence<=0L||currentRevision<0L
                    ||previousPublisherTrackId==null||previousPublisherTrackId.isEmpty())return null;
            java.util.ArrayList<Request> candidates=new java.util.ArrayList<>();
            for(Request request:requests.values()) {
                if(!request.pending||!validPending(request,ownerEpoch,nowMs))continue;
                if(!request.prefetchProven)continue;
                if(request.mediaSession.get()!=session)continue;
                if(request.metadataSequence<metadataSequence-1L) {
                    request.pending=false;request.boundRevision=-1L;continue;
                }
                if(request.metadataSequence+1L!=metadataSequence
                        ||request.songRevision==currentRevision
                        ||request.callbackSequence<=request.metadataCallbackSequence
                        ||request.callbackSequence>=currentCallbackSequence
                        ||request.metadataCallbackSequence>=currentMetadataCallbackSequence
                        ||request.publisherTrackId.equals(previousPublisherTrackId)
                        ||currentPublisherTrackId!=null
                            &&!currentPublisherTrackId.equals(request.publisherTrackId))continue;
                candidates.add(request);
            }
            return claimUnique(candidates);
        }

        synchronized boolean markBound(Request candidate,long revision,long ownerEpoch) {
            if(candidate==null||revision<0L||candidate.ownerEpoch!=ownerEpoch)return false;
            Request current=requests.get(candidate.key);
            if(current!=candidate||current.sequence!=candidate.sequence||current.pending)return false;
            current.boundRevision=revision;return true;
        }
        synchronized void reject(Request candidate) {
            if(candidate==null)return;
            Request current=requests.get(candidate.key);
            if(current==candidate&&current.sequence==candidate.sequence) {
                current.pending=false;current.boundRevision=-1L;
            }
        }
        synchronized boolean restorePending(Request candidate,long ownerEpoch,long nowMs) {
            if(candidate==null || ownerEpoch<0L || candidate.ownerEpoch!=ownerEpoch)return false;
            Request current=requests.get(candidate.key);
            if(current!=candidate || current.sequence!=candidate.sequence
                    || current.ownerEpoch!=ownerEpoch)return false;
            long age=nowMs-current.capturedAtMs;
            if(age<0L || age>REQUEST_TTL_MS) {
                current.pending=false;current.boundRevision=-1L;
                return false;
            }
            current.pending=true;
            current.boundRevision=-1L;
            return true;
        }
        synchronized long revisionFor(String key,long ownerEpoch,long nowMs) {
            Request request=requests.get(key);
            if(request==null||request.pending||request.boundRevision<0L
                    ||request.ownerEpoch!=ownerEpoch)return -1L;
            long age=nowMs-request.capturedAtMs;
            return age>=0L&&age<=REQUEST_TTL_MS?request.boundRevision:-1L;
        }
        synchronized boolean hasRecent(String key,long nowMs) {
            Request request=requests.get(key);
            if(request==null)return false;
            long age=nowMs-request.capturedAtMs;
            return age>=0L&&age<=REQUEST_TTL_MS;
        }
        synchronized void discardPendingForSession(Object session) {
            if(session==null)return;
            java.util.Iterator<java.util.Map.Entry<String,Request>> iterator=
                requests.entrySet().iterator();
            while(iterator.hasNext()) {
                Request request=iterator.next().getValue();
                if(!request.pending||request.mediaSession==null
                        ||request.mediaSession.get()!=session)continue;
                iterator.remove();
            }
            clearUiActionCandidatesForSession(session);
        }
    }

    static final class Snapshot {
        final String id,title,artist,album,metadataPublisherTrackId;
        final long durationMs,revision;

        Snapshot(String id,String title,String artist,String album,
                long durationMs,long revision) {
            this(id,title,artist,album,durationMs,revision,null);
        }

        Snapshot(String id,String title,String artist,String album,
                long durationMs,long revision,String metadataPublisherTrackId) {
            this.id=id;
            this.title=title;
            this.artist=artist;
            this.album=album;
            this.durationMs=durationMs;
            this.revision=revision;
            this.metadataPublisherTrackId=NativeYandexTrackLink.publicTrackId(
                metadataPublisherTrackId);
        }

        boolean canSuggest() {return id!=null;}
        boolean canUpload() {
            return id!=null&&durationMs>=1000L&&durationMs<=86400000L;
        }

        String display() {
            if(!title.isEmpty())return title+(artist.isEmpty()?"":" — "+artist);
            return artist.isEmpty()?"Песня Яндекс Музыки":"Песня Яндекс Музыки — "+artist;
        }

        String durationText() {
            if(durationMs<1000L)return "";
            long seconds=durationMs/1000L;
            long hours=seconds/3600L;
            long minutes=(seconds%3600L)/60L;
            long remainder=seconds%60L;
            return hours>0
                ?String.format(java.util.Locale.ROOT,"%d:%02d:%02d",hours,minutes,remainder)
                :String.format(java.util.Locale.ROOT,"%02d:%02d",minutes,remainder);
        }
    }

    /**
     * Bind an accepted signed FileInfo grant to the exact MediaSession revision
     * captured by the existing FileInfo request hook. The publisher Track ID is
     * resolved to that revision before this method is called; it is not a
     * MediaSession ID. Missing or stale request revisions fail closed.
     */
    static long grantRevisionForCurrentSong(long requestRevision,Snapshot current) {
        if(requestRevision<0L || current==null
                || requestRevision!=current.revision)return -1L;
        return requestRevision;
    }

    static int mediaSessionPriority(String playbackStatus) {
        if("playing".equals(playbackStatus))return 4;
        if("buffering".equals(playbackStatus))return 3;
        if("paused".equals(playbackStatus))return 2;
        if("unknown".equals(playbackStatus))return 1;
        return 0;
    }

    static boolean shouldSelectMediaSession(String candidateStatus,long candidateSequence,
            String selectedStatus,long selectedSequence) {
        int candidate=mediaSessionPriority(candidateStatus);
        int selected=mediaSessionPriority(selectedStatus);
        return candidate>0 && (candidate>selected
            || candidate==selected && candidateSequence>selectedSequence);
    }

    static boolean shouldRetryPresenceAfterCancellation(String error,
            boolean sameSnapshot,boolean signedIn) {
        return "cancelled".equals(error)&&sameSnapshot&&signedIn;
    }

    static long preferredStopAction(long actions,long pauseAction,long stopAction) {
        if(stopAction!=0L&&(actions&stopAction)==stopAction)return stopAction;
        if(pauseAction!=0L&&(actions&pauseAction)==pauseAction)return pauseAction;
        return 0L;
    }

    static long expectedPositionMs(long originalPositionMs,long seekRequestedAtMs,
            long nowMs,boolean playing) {
        if(originalPositionMs<0L)return -1L;
        if(playing&&seekRequestedAtMs>=0L&&nowMs>seekRequestedAtMs)
            return originalPositionMs+(nowMs-seekRequestedAtMs);
        return originalPositionMs;
    }

    static boolean positionMatches(long actualPositionMs,long expectedPositionMs,
            long toleranceMs) {
        if(actualPositionMs<0L||expectedPositionMs<0L||toleranceMs<0L)return false;
        long delta=actualPositionMs-expectedPositionMs;
        return delta>=-toleranceMs&&delta<=toleranceMs;
    }

    static final class State {
        final Snapshot song;
        final String publisherTrackId;
        final String versionStatus, versionFailure, connectionStatus, playbackStatus;
        final boolean signedIn,versionStatusRefreshing,sessionSuspended;
        final long revision,ownerEpoch,stateSequence,publisherTrackIdOwnerEpoch;

        State(Snapshot song,String publisherTrackId,String versionStatus,String versionFailure,
                String connectionStatus,String playbackStatus,boolean signedIn,long revision) {
            this(song,publisherTrackId,versionStatus,versionFailure,connectionStatus,
                playbackStatus,signedIn,false,revision,0L,0L,-1L);
        }

        State(Snapshot song,String publisherTrackId,String versionStatus,String versionFailure,
                String connectionStatus,String playbackStatus,boolean signedIn,
                boolean versionStatusRefreshing,long revision) {
            this(song,publisherTrackId,versionStatus,versionFailure,connectionStatus,
                playbackStatus,signedIn,versionStatusRefreshing,revision,0L,0L,-1L);
        }

        State(Snapshot song,String publisherTrackId,String versionStatus,String versionFailure,
                String connectionStatus,String playbackStatus,boolean signedIn,
                boolean versionStatusRefreshing,long revision,long ownerEpoch,
                long stateSequence,long publisherTrackIdOwnerEpoch) {
            this(song,publisherTrackId,versionStatus,versionFailure,connectionStatus,
                playbackStatus,signedIn,versionStatusRefreshing,revision,ownerEpoch,
                stateSequence,publisherTrackIdOwnerEpoch,false);
        }

        State(Snapshot song,String publisherTrackId,String versionStatus,String versionFailure,
                String connectionStatus,String playbackStatus,boolean signedIn,
                boolean versionStatusRefreshing,long revision,long ownerEpoch,
                long stateSequence,long publisherTrackIdOwnerEpoch,boolean sessionSuspended) {
            this.song=song;
            this.publisherTrackId=publisherTrackId;
            this.versionStatus=versionStatus;
            this.versionFailure=versionFailure;
            this.connectionStatus=connectionStatus;
            this.playbackStatus=playbackStatus;
            this.signedIn=signedIn;
            this.versionStatusRefreshing=versionStatusRefreshing;
            this.revision=revision;
            this.ownerEpoch=ownerEpoch;
            this.stateSequence=stateSequence;
            this.publisherTrackIdOwnerEpoch=publisherTrackIdOwnerEpoch;
            this.sessionSuspended=sessionSuspended;
        }

        String publicTrackId() {
            if(song==null||!(revision==song.revision))return null;
            String exact=publisherTrackId!=null&&publisherTrackIdOwnerEpoch==ownerEpoch
                ?NativeYandexTrackLink.publicTrackId(publisherTrackId):null;
            String metadata=NativeYandexTrackLink.publicTrackId(
                song.metadataPublisherTrackId);
            if(exact!=null&&metadata!=null&&!exact.equals(metadata))return null;
            return exact!=null?exact:metadata;
        }

        /** UI/admin actions may use a current-revision FileInfo request ID; audio stays strict. */
        String uiActionPublicTrackId() {
            if(song==null||revision!=song.revision)return null;
            String exact=publisherTrackId!=null&&publisherTrackIdOwnerEpoch==ownerEpoch
                ?NativeYandexTrackLink.publicTrackId(publisherTrackId):null;
            String metadata=NativeYandexTrackLink.publicTrackId(song.metadataPublisherTrackId);
            if(exact!=null&&metadata!=null&&!exact.equals(metadata))return null;
            if(exact!=null)return exact;
            if(metadata!=null)return metadata;
            return PublisherFileInfoRevisionCorrelation.uiActionPublicTrackIdForRevision(
                revision,ownerEpoch,System.currentTimeMillis());
        }

        boolean hasPublisherIdentity() {
            return publicTrackId()!=null;
        }

        boolean canSuggest() {
            return hasPublisherIdentity()&&song.canSuggest()&&signedIn&&!sessionSuspended
                &&!versionStatusRefreshing&&"none".equals(versionStatus);
        }

        boolean canUpload() {
            return canSuggest()&&song.canUpload();
        }

        String connectionLabel() {
            if(sessionSuspended)return "Ожидаем подтверждения плеера";
            if("error".equals(connectionStatus))return "Сбой интеграции";
            if("connecting".equals(connectionStatus))return "Восстанавливаем связь…";
            if("working".equals(connectionStatus)) {
                if(song==null)return "Ищем трек…";
                if("paused".equals(playbackStatus))return "Пауза";
                if("buffering".equals(playbackStatus))return "Загрузка…";
                if("playing".equals(playbackStatus))return "Работает";
                return "Проверяем воспроизведение…";
            }
            if("original".equals(connectionStatus)) {
                if("playing".equals(playbackStatus))return "Играет оригинал";
                if("paused".equals(playbackStatus))return "Пауза · оригинал";
                if("buffering".equals(playbackStatus))return "Загрузка оригинала…";
            }
            return "Отключено";
        }

        String versionLabel() {
            if(song==null)return "";
            if(!signedIn)return "Войдите, чтобы проверить версию песни CELIKOM";
            // Missing UI action identity means that the song is still being correlated.
            // State.publicTrackId() remains strict for audio/grant identity.
            if(uiActionPublicTrackId()==null)
                return "Определяем песню для проверки версии CELIKOM…";
            if(versionStatusRefreshing)return "Проверяем наличие версии CELIKOM…";
            if("none".equals(versionStatus))return "Версия песни CELIKOM ещё не загружена";
            if("pending".equals(versionStatus))return "Версия песни CELIKOM на проверке";
            if("approved".equals(versionStatus))return "Версия песни CELIKOM доступна для подмены";
            if("checking".equals(versionStatus))return "Проверяем наличие версии CELIKOM…";
            if("login_required".equals(versionFailure))
                return "Проверка версии требует повторного входа в CELIKOM";
            if("http_404".equals(versionFailure))
                return "Сервер CELIKOM не поддерживает проверку версии. Обратитесь в поддержку.";
            if("http_429".equals(versionFailure))
                return "Проверка версии временно ограничена. Повторите позже.";
            if("http_5xx".equals(versionFailure))
                return "Сервер CELIKOM временно недоступен. Повторите проверку.";
            if("invalid_status".equals(versionFailure))
                return "Не удалось уточнить наличие версии CELIKOM.";
            return "Не удалось проверить версию песни CELIKOM. Повторите проверку.";
        }
    }

    private static volatile java.lang.ref.WeakReference<NativeCurrentSong> activeUiActionState;

    private final CopyOnWriteArrayList<Observer> observers=new CopyOnWriteArrayList<>();
    private Snapshot current;

    NativeCurrentSong() {
        activeUiActionState=new java.lang.ref.WeakReference<>(this);
        PublisherFileInfoRevisionCorrelation.clearUiActionCandidates();
    }

    private static void publishActiveUiActionCandidateChange() {
        java.lang.ref.WeakReference<NativeCurrentSong> active=activeUiActionState;
        NativeCurrentSong state=active==null?null:active.get();
        if(state!=null)state.publish();
    }
    private long revision;
    private long ownerEpoch;
    private long stateSequence;
    private String versionStatus="unknown";
    private String versionFailure="";
    private String connectionStatus="original";
    private String playbackStatus="unknown";
    private boolean signedIn;
    private boolean sessionSuspended;
    // Keep the last confirmed label while a background presence request is in flight.
    // Actions remain fail-closed until that request completes.
    private boolean versionStatusRefreshing;
    // A validated signed FileInfo grant is durable positive presence evidence
    // for this exact MediaSession snapshot and owner epoch. It is deliberately
    // separate from the short-lived audio grant cache.
    private boolean versionStatusFromSignedGrant;
    private long signedGrantOwnerEpoch=-1L;
    private long signedGrantRevision=-1L;
    /** Merge only independently verified public Yandex IDs for UI actions. */
    static String publicTrackIdForUi(String... candidates) {
        if(candidates==null)return null;
        String selected=null;
        for(String candidate:candidates) {
            String id=NativeYandexTrackLink.publicTrackId(candidate);
            if(id==null)continue;
            if(selected!=null&&!selected.equals(id))return null;
            selected=id;
        }
        return selected;
    }

    // Exact publisher FileInfo Track ID; never aliases Snapshot.id (MediaSession).
    private String publisherTrackId;
    private long publisherTrackIdRevision=-1L;
    private long publisherTrackIdOwnerEpoch=-1L;

    void observe(Metadata metadata) {
        observe(metadata,false);
    }

    /** A different selected MediaSession is a new identity boundary, even if its metadata matches. */
    void observeNewSession(Metadata metadata) {
        observe(metadata,true);
    }

    private void observe(Metadata metadata,boolean forceNewSession) {
        boolean changed=false,clearUiCandidates=false;
        long currentOwnerEpoch;
        synchronized(this) {
            currentOwnerEpoch=ownerEpoch;
            if(metadata==null) {
                clearUiCandidates=true;
                if(current!=null||!"unknown".equals(playbackStatus)||publisherTrackId!=null
                        ||sessionSuspended) {
                    current=null;
                    playbackStatus="unknown";
                    versionStatus="unknown";
                    versionFailure="";
                    versionStatusRefreshing=false;
                    sessionSuspended=false;
                    clearSignedGrantApprovalLocked();
                    clearPublisherTrackIdLocked();
                    revision++;
                    changed=true;
                }
            } else {
                boolean sameId=current!=null&&current.id.equals(metadata.id);
                boolean sameMetadata=sameId
                    &&current.title.equals(metadata.title)
                    &&current.artist.equals(metadata.artist)
                    &&current.album.equals(metadata.album)
                    &&current.durationMs==metadata.durationMs
                    &&Objects.equals(current.metadataPublisherTrackId,
                        metadata.metadataPublisherTrackId);
                if(!sameMetadata||forceNewSession) {
                    revision++;
                    playbackStatus="unknown";
                    current=new Snapshot(metadata.id,metadata.title,metadata.artist,
                        metadata.album,metadata.durationMs,revision,
                        metadata.metadataPublisherTrackId);
                    // Presence is pinned to the exact selected session and metadata revision.
                    versionStatus="unknown";
                    versionFailure="";
                    versionStatusRefreshing=false;
                    if(forceNewSession)sessionSuspended=false;
                    clearSignedGrantApprovalLocked();
                    clearPublisherTrackIdLocked();
                    clearUiCandidates=true;
                    changed=true;
                }
            }
        }
        if(clearUiCandidates)
            PublisherFileInfoRevisionCorrelation.clearUiActionCandidatesForOwnerEpoch(currentOwnerEpoch);
        if(changed)publish();
    }

    void clear() {observe(null);}

    synchronized Snapshot snapshot() {return current;}

    synchronized State state() {
        return stateLocked();
    }

    private State stateLocked() {
        boolean exactPublisherTrackId=current!=null
                &&publisherTrackIdRevision==current.revision
                &&publisherTrackIdOwnerEpoch==ownerEpoch;
        String exactPublisherId=exactPublisherTrackId?publisherTrackId:null;
        long exactPublisherOwnerEpoch=exactPublisherTrackId?publisherTrackIdOwnerEpoch:-1L;
        return new State(current,exactPublisherId,versionStatus,versionFailure,
            connectionStatus,playbackStatus,signedIn,versionStatusRefreshing,revision,
            ownerEpoch,stateSequence,exactPublisherOwnerEpoch,sessionSuspended);
    }

    synchronized boolean same(Snapshot pinned,boolean requiresDuration) {
        return pinned!=null&&current!=null&&pinned.revision==current.revision
            &&pinned.id.equals(current.id)
            &&(!requiresDuration||current.canUpload());
    }

    /** Store only the exact numeric publisher ID captured by the existing FileInfo API hook. */
    boolean setPublisherTrackId(Snapshot pinned,String exactTrackId,long ownerEpoch) {
        if(pinned==null||ownerEpoch<0L||!isExactPublisherTrackId(exactTrackId))return false;
        boolean changed=false;
        synchronized(this) {
            if(this.ownerEpoch!=ownerEpoch||!matchesCurrentSnapshotLocked(pinned))return false;
            changed=!Objects.equals(publisherTrackId,exactTrackId)
                ||publisherTrackIdRevision!=pinned.revision
                ||publisherTrackIdOwnerEpoch!=ownerEpoch;
            publisherTrackId=exactTrackId;
            publisherTrackIdRevision=pinned.revision;
            publisherTrackIdOwnerEpoch=ownerEpoch;
        }
        if(changed)publish();
        return true;
    }

    /** Roll back only the exact ID/revision/owner tuple after a failed post-bind recheck. */
    boolean clearPublisherTrackIdIfExact(Snapshot pinned,String exactTrackId,long ownerEpoch) {
        boolean changed=false;
        synchronized(this) {
            if(ownerEpoch<0L || this.ownerEpoch!=ownerEpoch
                    || !matchesCurrentSnapshotLocked(pinned)
                    || publisherTrackId==null || !publisherTrackId.equals(exactTrackId)
                    || publisherTrackIdRevision!=pinned.revision
                    || publisherTrackIdOwnerEpoch!=ownerEpoch)return false;
            clearPublisherTrackIdLocked();
            changed=true;
        }
        if(changed)publish();
        return changed;
    }

    /** Return the publisher ID only for the exact current revision and owner epoch. */
    synchronized String publisherTrackIdForRevision(long metadataRevision,long ownerEpoch) {
        if(publisherTrackId==null)return null;
        if(ownerEpoch<0L||this.ownerEpoch!=ownerEpoch||current==null
                ||publisherTrackIdRevision!=current.revision
                ||publisherTrackIdOwnerEpoch!=ownerEpoch) {
            clearPublisherTrackIdLocked();
            return null;
        }
        return publisherTrackIdRevision==metadataRevision?publisherTrackId:null;
    }

    /** Drop captured public IDs when the owner session generation changes. */
    void invalidatePublisherTrackIdForOwnerEpoch(long currentOwnerEpoch) {
        boolean changed=false,clearUiCandidates;
        synchronized(this) {
            clearUiCandidates=currentOwnerEpoch<0L||this.ownerEpoch!=currentOwnerEpoch;
            if(publisherTrackId!=null
                    &&(currentOwnerEpoch<0L||publisherTrackIdOwnerEpoch!=currentOwnerEpoch)) {
                clearPublisherTrackIdLocked();
                changed=true;
            }
        }
        if(clearUiCandidates)PublisherFileInfoRevisionCorrelation.clearUiActionCandidates();
        if(changed)publish();
    }

    private static boolean isExactPublisherTrackId(String value) {
        return value!=null&&value.matches("[1-9][0-9]{0,23}");
    }

    private boolean matchesCurrentSnapshotLocked(Snapshot pinned) {
        return pinned!=null&&current!=null&&pinned.revision==current.revision
            &&pinned.id.equals(current.id);
    }

    private boolean matchesCurrentSnapshotAndOwnerEpochLocked(
            Snapshot pinned,long expectedOwnerEpoch) {
        return matchesCurrentSnapshotLocked(pinned)
            &&(expectedOwnerEpoch==Long.MIN_VALUE
                ||(expectedOwnerEpoch>=0L&&ownerEpoch==expectedOwnerEpoch));
    }

    private boolean hasSignedGrantApprovalLocked(Snapshot pinned,long ownerEpoch) {
        return pinned!=null&&ownerEpoch>=0L&&ownerEpoch==this.ownerEpoch
            &&versionStatusFromSignedGrant
            &&signedGrantOwnerEpoch==ownerEpoch
            &&signedGrantRevision==pinned.revision
            &&matchesCurrentSnapshotLocked(pinned);
    }

    private void clearSignedGrantApprovalLocked() {
        versionStatusFromSignedGrant=false;
        signedGrantOwnerEpoch=-1L;
        signedGrantRevision=-1L;
    }

    private void clearPublisherTrackIdLocked() {
        publisherTrackId=null;
        publisherTrackIdRevision=-1L;
        publisherTrackIdOwnerEpoch=-1L;
    }

    /** Record positive presence only after the existing signed grant was accepted. */
    void setVersionApprovedFromSignedGrant(Snapshot pinned,long ownerEpoch) {
        if(ownerEpoch<0L)return;
        boolean changed=false;
        synchronized(this) {
            if(matchesCurrentSnapshotAndOwnerEpochLocked(pinned,ownerEpoch)) {
                if(!hasSignedGrantApprovalLocked(pinned,ownerEpoch)
                        ||!"approved".equals(versionStatus)||!versionFailure.isEmpty())
                    changed=true;
                versionStatusFromSignedGrant=true;
                signedGrantOwnerEpoch=ownerEpoch;
                signedGrantRevision=pinned.revision;
                versionStatus="approved";
                versionFailure="";
                versionStatusRefreshing=false;
            }
        }
        if(changed)publish();
    }

    synchronized boolean hasSignedGrantApproval(Snapshot pinned,long ownerEpoch) {
        return hasSignedGrantApprovalLocked(pinned,ownerEpoch);
    }

    /** Drop a positive proof when the owner session generation changes. */
    void invalidateSignedGrantApproval(long currentOwnerEpoch) {
        boolean changed=false;
        synchronized(this) {
            if(versionStatusFromSignedGrant
                    &&(currentOwnerEpoch<0L||signedGrantOwnerEpoch!=currentOwnerEpoch)) {
                clearSignedGrantApprovalLocked();
                if("approved".equals(versionStatus))versionStatus="unknown";
                versionFailure="";
                if(versionStatusRefreshing)versionStatusRefreshing=false;
                changed=true;
            }
        }
        if(changed)publish();
    }

    private static boolean isPositiveVersionStatus(String status) {
        return "pending".equals(status)||"approved".equals(status);
    }

    void beginVersionStatus(Snapshot pinned) {
        beginVersionStatus(pinned,Long.MIN_VALUE);
    }

    void beginVersionStatus(Snapshot pinned,long ownerEpoch) {
        boolean changed=false;
        synchronized(this) {
            if(matchesCurrentSnapshotAndOwnerEpochLocked(pinned,ownerEpoch)) {
                if(hasSignedGrantApprovalLocked(pinned,ownerEpoch)) {
                    if(!"approved".equals(versionStatus)||!versionFailure.isEmpty()) {
                        versionStatus="approved";
                        versionFailure="";
                        changed=true;
                    }
                } else if(!"none".equals(versionStatus)
                        &&!"pending".equals(versionStatus)
                        &&!"approved".equals(versionStatus)
                        &&!"checking".equals(versionStatus)) {
                    versionStatus="checking";
                    versionFailure="";
                    changed=true;
                }
                if(!versionFailure.isEmpty()) {
                    versionFailure="";
                    changed=true;
                }
                if(!versionStatusRefreshing) {
                    versionStatusRefreshing=true;
                    changed=true;
                }
            }
        }
        if(changed)publish();
    }

    /**
     * Apply the catalogue response without allowing NONE to erase a stronger
     * exact-ID signed-grant proof from the same owner epoch and metadata revision.
     */
    void setVersionStatusFromPresence(Snapshot pinned,String status,long ownerEpoch) {
        if(!"none".equals(status)&&!"pending".equals(status)
                &&!"approved".equals(status))status="unknown";
        boolean changed=false;
        synchronized(this) {
            if(matchesCurrentSnapshotAndOwnerEpochLocked(pinned,ownerEpoch)) {
                if(versionStatusRefreshing) {
                    versionStatusRefreshing=false;
                    changed=true;
                }
                if("none".equals(status)
                        &&hasSignedGrantApprovalLocked(pinned,ownerEpoch)) {
                    status="approved";
                } else {
                    clearSignedGrantApprovalLocked();
                }
                if(!Objects.equals(versionStatus,status)||!versionFailure.isEmpty()) {
                    versionStatus=status;
                    versionFailure="";
                    changed=true;
                }
            }
        }
        if(changed)publish();
    }

    /** Keep an exact signed-grant approval visible through a failed presence refresh. */
    void setVersionFailureFromPresence(Snapshot pinned,String failure,long ownerEpoch) {
        if(!"login_required".equals(failure)&&!"http_404".equals(failure)
                &&!"http_429".equals(failure)&&!"http_5xx".equals(failure)
                &&!"invalid_status".equals(failure))
            failure="network_or_response_error";
        boolean changed=false;
        synchronized(this) {
            if(matchesCurrentSnapshotAndOwnerEpochLocked(pinned,ownerEpoch)) {
                if(versionStatusRefreshing) {
                    versionStatusRefreshing=false;
                    changed=true;
                }
                if(hasSignedGrantApprovalLocked(pinned,ownerEpoch)) {
                    if(!"approved".equals(versionStatus)||!versionFailure.isEmpty())
                        changed=true;
                    versionStatus="approved";
                    versionFailure="";
                } else {
                    clearSignedGrantApprovalLocked();
                    if(!"unknown".equals(versionStatus)
                            ||!Objects.equals(versionFailure,failure))changed=true;
                    versionStatus="unknown";
                    versionFailure=failure;
                }
            }
        }
        if(changed)publish();
    }

    void setVersionStatus(Snapshot pinned,String status) {
        if(!"none".equals(status)&&!"pending".equals(status)
                &&!"approved".equals(status))status="unknown";
        boolean changed=false;
        synchronized(this) {
            if(matchesCurrentSnapshotLocked(pinned)) {
                clearSignedGrantApprovalLocked();
                if(versionStatusRefreshing) {
                    versionStatusRefreshing=false;
                    changed=true;
                }
                if(!Objects.equals(versionStatus,status)||!versionFailure.isEmpty()) {
                    // Direct state changes (for example upload pending) are
                    // authoritative; presence refreshes use the guarded method above.
                    versionStatus=status;
                    versionFailure="";
                    changed=true;
                }
            }
        }
        if(changed)publish();
    }

    /** UI-only transport failure; never grants permission to suggest/upload. */
    void setVersionFailure(Snapshot pinned,String failure) {
        if(!"login_required".equals(failure)&&!"http_404".equals(failure)
                &&!"http_429".equals(failure)&&!"http_5xx".equals(failure)
                &&!"invalid_status".equals(failure))
            failure="network_or_response_error";
        boolean changed=false;
        synchronized(this) {
            if(matchesCurrentSnapshotLocked(pinned)) {
                clearSignedGrantApprovalLocked();
                if(versionStatusRefreshing) {
                    versionStatusRefreshing=false;
                    changed=true;
                }
                if(!"unknown".equals(versionStatus)
                        ||!Objects.equals(versionFailure,failure)) {
                    versionStatus="unknown";
                    versionFailure=failure;
                    versionStatusRefreshing=false;
                    changed=true;
                }
            }
        }
        if(changed)publish();
    }

    void setConnectionStatus(String status) {
        if(!"working".equals(status)&&!"connecting".equals(status)
                &&!"error".equals(status))status="original";
        boolean changed=false;
        synchronized(this) {
            if(!Objects.equals(connectionStatus,status)) {
                connectionStatus=status;
                changed=true;
            }
        }
        if(changed)publish();
    }

    /** Playback state is observed from the selected Yandex MediaSession only. */
    void setPlaybackStatus(String status) {
        if(!"playing".equals(status)&&!"paused".equals(status)
                &&!"buffering".equals(status))status="unknown";
        boolean changed=false;
        synchronized(this) {
            if(!Objects.equals(playbackStatus,status)) {
                playbackStatus=status;
                changed=true;
            }
        }
        if(changed)publish();
    }

    /** Keep last-known identity while a MediaSession is temporarily inactive; actions stay locked. */
    void setSessionSuspended(boolean value) {
        boolean changed=false;
        synchronized(this) {
            if(sessionSuspended!=value) {
                sessionSuspended=value;
                changed=true;
            }
        }
        if(changed)publish();
    }

    /** Update the owner generation and discard all presence/identity state from its predecessor. */
    void setOwnerEpoch(long value) {
        if(value<0L)value=0L;
        boolean changed=false;
        long previousOwnerEpoch=-1L;
        synchronized(this) {
            if(ownerEpoch!=value) {
                previousOwnerEpoch=ownerEpoch;
                ownerEpoch=value;
                clearPublisherTrackIdLocked();
                clearSignedGrantApprovalLocked();
                versionStatus="unknown";
                versionFailure="";
                versionStatusRefreshing=false;
                changed=true;
            }
        }
        if(changed) {
            PublisherFileInfoRevisionCorrelation.clearUiActionCandidatesForOwnerEpoch(previousOwnerEpoch);
            PublisherFileInfoRevisionCorrelation.clearUiActionCandidatesForOwnerEpoch(value);
            publish();
        }
    }

    void setSignedIn(boolean value) {
        boolean changed=false,clearUiCandidates=false;
        long currentOwnerEpoch;
        synchronized(this) {
            currentOwnerEpoch=ownerEpoch;
            if(signedIn!=value) {
                signedIn=value;
                if(!value) {
                    versionStatus="unknown";
                    versionFailure="";
                    versionStatusRefreshing=false;
                    clearSignedGrantApprovalLocked();
                    clearPublisherTrackIdLocked();
                    clearUiCandidates=true;
                }
                changed=true;
            }
        }
        if(clearUiCandidates)
            PublisherFileInfoRevisionCorrelation.clearUiActionCandidatesForOwnerEpoch(currentOwnerEpoch);
        if(changed)publish();
    }

    void addObserver(Observer observer) {
        if(observer==null)return;
        observers.addIfAbsent(observer);
        try {observer.onChanged(state());}catch(Throwable ignored) {}
    }

    void removeObserver(Observer observer) {
        if(observer!=null)observers.remove(observer);
    }

    void refresh() {
        publish();
    }

    private void publish() {
        State snapshot;
        synchronized(this) {
            stateSequence++;
            snapshot=stateLocked();
        }
        for(Observer observer:observers) {
            try {observer.onChanged(snapshot);}catch(Throwable ignored) {}
        }
    }

    private static String label(String value) {
        if(value==null)return "";
        String clean=value.trim().replaceAll("[\\p{Cntrl}]+"," ");
        return clean.length()<=240?clean:clean.substring(0,240);
    }
}
