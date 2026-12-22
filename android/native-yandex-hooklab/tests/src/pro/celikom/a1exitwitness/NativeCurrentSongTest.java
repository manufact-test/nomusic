package pro.celikom.a1exitwitness;

public final class NativeCurrentSongTest {
    private static int cases;
    private static void check(boolean value,String label) {
        cases++;
        if(!value)throw new AssertionError(label);
    }

    public static void main(String[] args) {
        check(NativeCurrentSong.mediaSessionPriority("playing")
                >NativeCurrentSong.mediaSessionPriority("paused"),
            "playing MediaSession outranks stale paused session");
        check(NativeCurrentSong.mediaSessionPriority("paused")
                >NativeCurrentSong.mediaSessionPriority("unknown"),
            "paused MediaSession outranks session without playback state");
        check(NativeCurrentSong.mediaSessionPriority("stopped")==0,
            "terminal MediaSession is excluded from current-song selection");
        check(NativeCurrentSong.shouldSelectMediaSession(
                "playing",1L,"paused",99L),
            "playing session wins even when another session has newer metadata");
        check(!NativeCurrentSong.shouldSelectMediaSession(
                "paused",99L,"playing",1L),
            "stale paused session cannot replace playing session");
        check(NativeCurrentSong.shouldSelectMediaSession(
                "paused",5L,"paused",4L),
            "newer session wins only within the same playback priority");
        check(!NativeCurrentSong.shouldSelectMediaSession(
                "stopped",100L,"unknown",1L),
            "terminal session never becomes a candidate");
        check(NativeCurrentSong.preferredStopAction(3L,2L,1L)==1L,
            "a real stop takes priority when the exact session advertises STOP");
        check(NativeCurrentSong.preferredStopAction(1L,2L,1L)==1L,
            "stop is used when pause is unavailable but stop is advertised");
        check(NativeCurrentSong.preferredStopAction(4L,2L,1L)==0L,
            "stop fails closed when the session advertises neither action");
        check(NativeCurrentSong.expectedPositionMs(12000L,1000L,2500L,true)==13500L,
            "playing position advances from the exact seek point");
        check(NativeCurrentSong.expectedPositionMs(12000L,1000L,2500L,false)==12000L,
            "paused position remains exact");
        check(NativeCurrentSong.positionMatches(13500L,13500L,250L),
            "restored position accepts only the configured drift window");
        check(!NativeCurrentSong.positionMatches(14000L,13500L,250L),
            "restored position rejects an audible jump");
        check(!NativeCurrentSong.positionMatches(-1L,13500L,250L),
            "unknown position cannot be accepted");
        check(NativeCurrentSong.shouldRetryPresenceAfterCancellation(
                "cancelled",true,true),
            "owner-epoch cancellation retries same signed-in track");
        check(!NativeCurrentSong.shouldRetryPresenceAfterCancellation(
                "cancelled",false,true),
            "cancelled old-track request is never retried for new snapshot");
        check(!NativeCurrentSong.shouldRetryPresenceAfterCancellation(
                "cancelled",true,false),
            "cancelled request does not retry after logout");
        String publisherTrackId="9876543210123";
        String mediaSessionId="1";
        NativeCurrentSong.Snapshot grantCurrent=new NativeCurrentSong.Snapshot(
            mediaSessionId,"Song A","Artist A","Album A",182000L,7L);
        check(!publisherTrackId.equals(mediaSessionId)
                &&NativeCurrentSong.grantRevisionForCurrentSong(
                    7L,grantCurrent)==7L,
            "accepted publisher grant binds by the captured request revision, not MediaSession ID");
        check(NativeCurrentSong.grantRevisionForCurrentSong(
                -1L,grantCurrent)==-1L,
            "missing FileInfo request revision cannot bind later to a current song");
        check(NativeCurrentSong.grantRevisionForCurrentSong(
                6L,grantCurrent)==-1L,
            "grant from an older known metadata revision cannot approve a newer revision");
        NativeCurrentSong.Snapshot grantNextRevision=new NativeCurrentSong.Snapshot(
            mediaSessionId,"Song A (remastered)","Artist A","Album A",182000L,8L);
        check(NativeCurrentSong.grantRevisionForCurrentSong(
                7L,grantNextRevision)==-1L,
            "late grant for revision R cannot approve current revision R+1");
        check(NativeCurrentSong.grantRevisionForCurrentSong(
                7L,null)==-1L,
            "grant cannot bind while no current MediaSession song exists");

        NativeCurrentSong state=new NativeCurrentSong();
        final int[] updates={0};
        NativeCurrentSong.Observer observer=ignored->updates[0]++;
        state.addObserver(observer);
        check(updates[0]==1,"observer receives initial state");

        check(NativeCurrentSong.Metadata.from("next:123","yandexmusic://track/123",
            180000L,"Song","Artist","Album")==null,
            "noncanonical media IDs fail closed");
        check(NativeCurrentSong.Metadata.from(null,"https://example.com/track/123",
            180000L,"Song","Artist","Album")==null,
            "foreign media URLs fail closed");
        check(NativeCurrentSong.Metadata.from(
            "https://music.yandex.ru/track/12345",
            "https://music.yandex.ru/track/67890",180000L,
            "Song","Artist","Album")==null,
            "conflicting canonical public URIs fail closed");

        NativeCurrentSong.Metadata url=NativeCurrentSong.Metadata.from(null,
            "https://music.yandex.ru/track/98765",182000L,"Song URL","Artist","Album");
        check(url!=null&&"98765".equals(url.id),"canonical Yandex track URI accepted");


        NativeCurrentSong orderedState=new NativeCurrentSong();
        NativeCurrentSong.State orderedInitial=orderedState.state();
        orderedState.setOwnerEpoch(41L);
        NativeCurrentSong.State orderedOwner=orderedState.state();
        check(orderedOwner.ownerEpoch==41L
                &&orderedOwner.stateSequence>orderedInitial.stateSequence,
            "owner epoch change advances the immutable UI state sequence");
        NativeCurrentSong.Metadata orderedMetadata=NativeCurrentSong.Metadata.from(
            "93",null,182000L,"Song A","Artist A","Album A");
        orderedState.observe(orderedMetadata);
        NativeCurrentSong.Snapshot orderedSong=orderedState.snapshot();
        NativeCurrentSong.State orderedMetadataState=orderedState.state();
        long orderedRevision=orderedSong.revision;
        orderedState.setPlaybackStatus("playing");
        NativeCurrentSong.State orderedPlayback=orderedState.state();
        check(orderedPlayback.revision==orderedRevision
                &&orderedPlayback.stateSequence>orderedMetadataState.stateSequence
                &&orderedPlayback.ownerEpoch==41L,
            "playback-state update advances state sequence without changing metadata revision");
        orderedState.setSignedIn(true);
        orderedState.setPublisherTrackId(orderedSong,"987654321",41L);
        NativeCurrentSong.State orderedPublisher=orderedState.state();
        check("987654321".equals(orderedPublisher.publisherTrackId)
                &&orderedPublisher.publisherTrackIdOwnerEpoch==41L,
            "published Publisher Track ID carries the exact owner epoch");
        orderedState.setOwnerEpoch(42L);
        NativeCurrentSong.State orderedNewOwner=orderedState.state();
        check(orderedNewOwner.ownerEpoch==42L
                &&orderedNewOwner.publisherTrackId==null
                &&orderedNewOwner.publisherTrackIdOwnerEpoch==-1L
                &&orderedNewOwner.stateSequence>orderedPublisher.stateSequence
                &&orderedNewOwner.revision==orderedRevision,
            "owner epoch change invalidates old Publisher Track ID without changing song revision");

        // A1-506: unbound FileInfo request candidates are never public UI/admin identity.
        NativeCurrentSong uiActionState=new NativeCurrentSong();
        uiActionState.setOwnerEpoch(51L);
        uiActionState.observe(NativeCurrentSong.Metadata.from(
            "93",null,182000L,"Song UI","Artist UI","Album UI"));
        uiActionState.setSignedIn(true);
        NativeCurrentSong.Snapshot uiActionSong=uiActionState.snapshot();
        NativeCurrentSong.PublisherFileInfoRevisionCorrelation uiRequests=
            new NativeCurrentSong.PublisherFileInfoRevisionCorrelation();
        Object uiSession=new Object();
        long uiOneHourAgo=System.currentTimeMillis()-3600000L;
        uiRequests.recordAndGet("ui-action-hour-old","9876543210123",uiSession,51L,
            1L,uiActionSong.revision,1L,1L,uiOneHourAgo,false);
        check(uiActionState.state().publicTrackId()==null
                &&uiActionState.state().uiActionPublicTrackId()==null
                &&uiActionState.publisherTrackIdForRevision(uiActionSong.revision,51L)==null,
            "an hour-old unbound FileInfo candidate cannot become a public UI/admin/audio ID");
        uiActionState.setVersionStatus(uiActionSong,"none");
        check(!uiActionState.state().canSuggest()&&!uiActionState.state().canUpload(),
            "NONE without a source-bound public ID keeps Suggest and Upload disabled");
        uiRequests.recordAndGet("ui-action-current-unbound","9876543210123",uiSession,51L,
            1L,uiActionSong.revision,2L,1L,System.currentTimeMillis(),false);
        check(uiActionState.state().publicTrackId()==null
                &&uiActionState.state().uiActionPublicTrackId()==null,
            "a fresh FileInfo candidate without an exact MediaItem/current-source join remains unbound");
        check(uiActionState.setPublisherTrackId(uiActionSong,"9876543210123",51L),
            "strict current-source Publisher identity is accepted for the pinned revision");
        check("9876543210123".equals(uiActionState.state().publicTrackId())
                &&"9876543210123".equals(uiActionState.state().uiActionPublicTrackId())
                &&"9876543210123".equals(uiActionState.publisherTrackIdForRevision(
                    uiActionSong.revision,51L))
                &&uiActionState.state().canSuggest()&&uiActionState.state().canUpload(),
            "only the exact source-bound public ID unlocks both current-song actions");
        uiRequests.recordAndGet("ui-action-short","93",uiSession,51L,
            1L,uiActionSong.revision,3L,1L,System.currentTimeMillis(),false);
        check("9876543210123".equals(uiActionState.state().publicTrackId())
                &&"9876543210123".equals(uiActionState.state().uiActionPublicTrackId()),
            "internal MediaSession ID 93 cannot replace the source-bound public ID");
        check(NativeYandexTrackLink.publicTrackId("93")==null,
            "internal MediaSession ID 93 is never a public Yandex Track ID");
        uiActionState.observe(NativeCurrentSong.Metadata.from(
            "94",null,182000L,"Song UI next","Artist UI","Album UI"));
        check(uiActionState.state().publicTrackId()==null
                &&uiActionState.state().uiActionPublicTrackId()==null,
            "a new song revision clears the previous source-bound public ID");
        uiRequests.recordAndGet("ui-action-late","1111111111111",uiSession,51L,
            1L,uiActionSong.revision,4L,1L,System.currentTimeMillis(),false);
        check(uiActionState.state().publicTrackId()==null
                &&uiActionState.state().uiActionPublicTrackId()==null,
            "late FileInfo candidate from the previous song cannot affect the next revision");
        NativeCurrentSong.Snapshot uiActionNext=uiActionState.snapshot();
        uiRequests.recordAndGet("ui-action-next-unbound","1111111111111",uiSession,51L,
            2L,uiActionNext.revision,5L,2L,System.currentTimeMillis(),false);
        check(uiActionState.state().publicTrackId()==null
                &&uiActionState.state().uiActionPublicTrackId()==null,
            "the next song's unbound FileInfo candidate also remains non-actionable");
        uiActionState.setVersionStatus(uiActionNext,"none");
        check(uiActionState.setPublisherTrackId(uiActionNext,"1111111111111",51L)
                &&"1111111111111".equals(uiActionState.state().publicTrackId())
                &&uiActionState.state().canSuggest()&&uiActionState.state().canUpload(),
            "the next song unlocks only after its own exact Publisher ID is bound");
        uiActionState.setOwnerEpoch(52L);
        check(uiActionState.state().publicTrackId()==null
                &&uiActionState.state().uiActionPublicTrackId()==null,
            "owner epoch change clears the public UI/admin identity");

        NativeCurrentSong uiConflictState=new NativeCurrentSong();
        uiConflictState.setOwnerEpoch(61L);
        uiConflictState.observe(NativeCurrentSong.Metadata.from(
            "95",null,182000L,"Song conflict","Artist","Album"));
        NativeCurrentSong.Snapshot uiConflictSong=uiConflictState.snapshot();
        NativeCurrentSong.PublisherFileInfoRevisionCorrelation uiConflictRequests=
            new NativeCurrentSong.PublisherFileInfoRevisionCorrelation();
        Object conflictSession=new Object();
        long conflictNow=System.currentTimeMillis();
        uiConflictRequests.recordAndGet("ui-conflict-a","2222222222222",conflictSession,61L,
            1L,uiConflictSong.revision,1L,1L,conflictNow,false);
        uiConflictRequests.recordAndGet("ui-conflict-b","3333333333333",conflictSession,61L,
            1L,uiConflictSong.revision,2L,1L,System.currentTimeMillis(),false);
        check(uiConflictState.state().publicTrackId()==null
                &&uiConflictState.state().uiActionPublicTrackId()==null,
            "conflicting unbound FileInfo IDs cannot authorize a current song");

        NativeCurrentSong uiUriState=new NativeCurrentSong();
        uiUriState.setOwnerEpoch(71L);
        uiUriState.observe(NativeCurrentSong.Metadata.from(
            "93","https://music.yandex.ru/track/4444444",182000L,
            "Song URI","Artist","Album"));
        uiUriState.setSignedIn(true);
        NativeCurrentSong.Snapshot uiUriSong=uiUriState.snapshot();
        NativeCurrentSong.PublisherFileInfoRevisionCorrelation uiUriRequests=
            new NativeCurrentSong.PublisherFileInfoRevisionCorrelation();
        uiUriRequests.recordAndGet("ui-uri","5555555555555",new Object(),71L,
            1L,uiUriSong.revision,1L,1L,System.currentTimeMillis(),false);
        check("93".equals(uiUriSong.id)
                &&"4444444".equals(uiUriState.state().publicTrackId())
                &&"4444444".equals(uiUriState.state().uiActionPublicTrackId())
                &&!uiUriState.state().hasPublisherIdentity(),
            "MediaSession ID 93 stays internal; URI ID is public data but not a Publisher join");
        uiUriState.setVersionStatus(uiUriSong,"none");
        check(!uiUriState.state().canSuggest()&&!uiUriState.state().canUpload(),
            "canonical URI alone does not bypass the 100.2 source-bound action gate");
        check(uiUriState.setPublisherTrackId(uiUriSong,"4444444",71L),
            "exact current-source Publisher ID joins the canonical URI identity");
        check(uiUriState.state().canSuggest()&&uiUriState.state().canUpload(),
            "the two contribution actions unlock after exact public Publisher join");

        NativeCurrentSong.Metadata first=NativeCurrentSong.Metadata.from(
            "12345",null,182000L,"Song A","Artist A","Album A");
        check(first!=null&&first.metadataPublisherTrackId==null,
            "long numeric MediaSession ID remains internal without a public URI");
        state.observe(first);
        NativeCurrentSong.Snapshot pinned=state.snapshot();
        check(pinned!=null&&"12345".equals(pinned.id),"exact ID stored");
        check("03:02".equals(pinned.durationText()),"duration formatting");
        check(pinned.canSuggest()&&pinned.canUpload(),"valid metadata supports actions");
        state.setConnectionStatus("working");
        check("Проверяем воспроизведение…".equals(state.state().connectionLabel()),
            "unknown Yandex playback is not mislabeled as working");
        state.setPlaybackStatus("playing");
        check("Работает".equals(state.state().connectionLabel()),
            "working label requires real Yandex PLAYING state");
        state.setPlaybackStatus("paused");
        check("Пауза".equals(state.state().connectionLabel()),
            "selected MediaSession pause is visible");
        state.setPlaybackStatus("playing");
        check("Работает".equals(state.state().connectionLabel()),
            "resume restores working label");
        state.setPlaybackStatus("paused");
        state.setConnectionStatus("original");
        check("Пауза · оригинал".equals(state.state().connectionLabel()),
            "disabled CELIKOM reports the actual original-player pause");
        state.setPlaybackStatus("playing");
        check("Играет оригинал".equals(state.state().connectionLabel()),
            "disabled CELIKOM reports when original Yandex audio is playing");
        state.setPlaybackStatus("buffering");
        check("Загрузка оригинала…".equals(state.state().connectionLabel()),
            "disabled CELIKOM reports original-player buffering");
        state.setConnectionStatus("working");
        state.setPlaybackStatus("buffering");
        check("Загрузка…".equals(state.state().connectionLabel()),
            "buffering is not mislabeled as playing");
        state.setPlaybackStatus("playing");

        state.setSignedIn(true);
        check(state.setPublisherTrackId(pinned,"9876543210123",0L),
            "exact Publisher Track ID is captured for the current metadata revision");
        state.beginVersionStatus(pinned);
        check("checking".equals(state.state().versionStatus),"version check is explicit");
        check(!state.state().canSuggest(),"unknown/checking never means none");
        state.setVersionFailure(pinned,"http_404");
        check("unknown".equals(state.state().versionStatus),
            "HTTP 404 remains fail-closed and cannot enable actions");
        check(state.state().versionLabel().contains("не поддерживает проверку"),
            "version endpoint unavailable has actionable text");
        check(!state.state().canSuggest()&&!state.state().canUpload(),
            "network errors cannot unlock submissions");
        state.beginVersionStatus(pinned);
        check("checking".equals(state.state().versionStatus),
            "retry resets the failed status to checking");
        state.setVersionStatus(pinned,"none");
        check(state.state().canSuggest()&&state.state().canUpload(),"none enables exact current actions");
        check("".equals(state.state().versionFailure),
            "successful presence verification clears stale error");
        state.setVersionStatus(pinned,"approved");
        check("approved".equals(state.state().versionStatus)
                &&!state.state().canSuggest()&&!state.state().canUpload(),
            "an exact approved grant blocks both duplicate actions");
        state.beginVersionStatus(pinned);
        check("approved".equals(state.state().versionStatus)
                &&state.state().versionStatusRefreshing
                &&state.state().versionLabel().contains("Проверяем наличие версии CELIKOM")
                &&!state.state().canSuggest()&&!state.state().canUpload(),
            "background refresh keeps APPROVED internally while UI displays checking");
        state.setVersionStatusFromPresence(pinned,"approved",0L);
        check("approved".equals(state.state().versionStatus)
                &&!state.state().versionStatusRefreshing,
            "presence response clears the refresh lock without changing approved");
        state.setVersionStatus(pinned,"pending");
        check("pending".equals(state.state().versionStatus)
                &&!state.state().canSuggest()&&!state.state().canUpload(),
            "fresh pending status replaces an older approved state");
        state.beginVersionStatus(pinned);
        check("pending".equals(state.state().versionStatus)
                &&state.state().versionStatusRefreshing
                &&!state.state().canSuggest()&&!state.state().canUpload(),
            "background refresh preserves pending label and blocks both actions");
        state.setVersionStatusFromPresence(pinned,"none",0L);
        check("none".equals(state.state().versionStatus)
                &&!state.state().versionStatusRefreshing
                &&state.state().canSuggest()&&state.state().canUpload(),
            "fresh catalogue NONE clears refresh lock and replaces pending for this revision");
        state.setVersionStatus(pinned,"approved");
        state.beginVersionStatus(pinned);
        state.setVersionFailure(pinned,"http_5xx");
        check("unknown".equals(state.state().versionStatus),
            "failed forced refresh clears stale positive status");
        check(!state.state().canSuggest()&&!state.state().canUpload(),
            "a failed refresh never unlocks duplicate actions");

        NativeCurrentSong refreshState=new NativeCurrentSong();
        refreshState.observe(NativeCurrentSong.Metadata.from(
            "13579",null,182000L,"Refresh song","Artist","Album"));
        refreshState.setSignedIn(true);
        NativeCurrentSong.Snapshot refreshSong=refreshState.snapshot();
        refreshState.setPublisherTrackId(refreshSong,"11112222",0L);
        refreshState.setVersionStatus(refreshSong,"none");
        refreshState.beginVersionStatus(refreshSong);
        check("none".equals(refreshState.state().versionStatus)
                &&refreshState.state().versionStatusRefreshing
                &&!refreshState.state().canSuggest()&&!refreshState.state().canUpload()
                &&refreshState.state().versionLabel().contains("Проверяем наличие версии CELIKOM"),
            "known NONE stays visible while background refresh disables both actions");
        refreshState.setVersionStatusFromPresence(refreshSong,"none",0L);
        check(!refreshState.state().versionStatusRefreshing
                &&refreshState.state().canSuggest()&&refreshState.state().canUpload(),
            "fresh NONE re-enables only the exact current actions");
        refreshState.setVersionStatus(refreshSong,"pending");
        refreshState.beginVersionStatus(refreshSong);
        check("pending".equals(refreshState.state().versionStatus)
                &&refreshState.state().versionStatusRefreshing
                &&!refreshState.state().canSuggest()&&!refreshState.state().canUpload()
                &&refreshState.state().versionLabel().contains("Проверяем наличие версии CELIKOM"),
            "known PENDING is masked by checking while both actions stay disabled");
        refreshState.setVersionStatusFromPresence(refreshSong,"pending",0L);
        check("pending".equals(refreshState.state().versionStatus)
                &&!refreshState.state().versionStatusRefreshing,
            "fresh PENDING completes refresh without a label flash");
        refreshState.setVersionStatus(refreshSong,"approved");
        refreshState.beginVersionStatus(refreshSong);
        check("approved".equals(refreshState.state().versionStatus)
                &&refreshState.state().versionStatusRefreshing
                &&!refreshState.state().canSuggest()&&!refreshState.state().canUpload()
                &&refreshState.state().versionLabel().contains("Проверяем наличие версии CELIKOM"),
            "known APPROVED is masked by checking while both actions stay disabled");
        refreshState.setVersionFailureFromPresence(refreshSong,"http_5xx",0L);
        check("unknown".equals(refreshState.state().versionStatus)
                &&!refreshState.state().versionStatusRefreshing
                &&!refreshState.state().canSuggest()&&!refreshState.state().canUpload(),
            "failed refresh ends the lock and remains fail-closed");
        NativeCurrentSong noLoginState=new NativeCurrentSong();
        noLoginState.observe(NativeCurrentSong.Metadata.from(
            "24680",null,182000L,"No login","Artist","Album"));
        noLoginState.setPublisherTrackId(noLoginState.snapshot(),"22223333",0L);
        noLoginState.setVersionStatus(noLoginState.snapshot(),"none");
        check(!noLoginState.state().canSuggest()&&!noLoginState.state().canUpload(),
            "NONE without CELIKOM login never enables either action");
        NativeCurrentSong uncorrelatedState=new NativeCurrentSong();
        uncorrelatedState.observe(NativeCurrentSong.Metadata.from(
            "24682",null,182000L,"Uncorrelated","Artist","Album"));
        uncorrelatedState.setSignedIn(true);
        NativeCurrentSong.Snapshot uncorrelatedSong=uncorrelatedState.snapshot();
        uncorrelatedState.setVersionStatus(uncorrelatedSong,"none");
        check("none".equals(uncorrelatedState.state().versionStatus)
                &&!uncorrelatedState.state().canSuggest()
                &&!uncorrelatedState.state().canUpload(),
            "NONE without Publisher Track ID correlation keeps both actions disabled");
        check(uncorrelatedState.setPublisherTrackId(uncorrelatedSong,"87654321",0L)
                &&uncorrelatedState.state().canSuggest()
                &&uncorrelatedState.state().canUpload(),
            "exact Publisher Track ID correlation unlocks both actions for current NONE");

        NativeCurrentSong noDurationState=new NativeCurrentSong();
        noDurationState.observe(NativeCurrentSong.Metadata.from(
            "24681",null,0L,"No duration","Artist","Album"));
        noDurationState.setSignedIn(true);
        noDurationState.setPublisherTrackId(noDurationState.snapshot(),"33334444",0L);
        noDurationState.setVersionStatus(noDurationState.snapshot(),"none");
        check(noDurationState.state().canSuggest()&&!noDurationState.state().canUpload(),
            "NONE allows suggestion but upload still requires a known duration");

        // Signed grant proof outlives the short-lived audio grant cache, but
        // remains pinned to the exact current MediaSession revision and owner epoch.
        NativeCurrentSong signedGrantState=new NativeCurrentSong();
        signedGrantState.setOwnerEpoch(41L);
        signedGrantState.observe(NativeCurrentSong.Metadata.from(
            "12345",null,182000L,"Song A","Artist A","Album A"));
        signedGrantState.setSignedIn(true);
        NativeCurrentSong.Snapshot signedGrantSong=signedGrantState.snapshot();
        signedGrantState.setPublisherTrackId(signedGrantSong,"44445555",41L);
        signedGrantState.setVersionApprovedFromSignedGrant(signedGrantSong,41L);
        check("approved".equals(signedGrantState.state().versionStatus)
                &&signedGrantState.hasSignedGrantApproval(signedGrantSong,41L),
            "accepted signed grant records exact-track positive presence");
        signedGrantState.beginVersionStatus(signedGrantSong,41L);
        check("approved".equals(signedGrantState.state().versionStatus)
                &&signedGrantState.state().versionStatusRefreshing,
            "refresh does not hide an already confirmed signed version");
        check(!signedGrantState.state().canSuggest()
                &&!signedGrantState.state().canUpload(),
            "signed approval remains non-actionable during refresh");
        signedGrantState.setVersionStatusFromPresence(signedGrantSong,"none",41L);
        check("approved".equals(signedGrantState.state().versionStatus)
                &&!signedGrantState.state().canSuggest()&&!signedGrantState.state().canUpload(),
            "negative catalogue response cannot erase same-revision signed proof after audio-cache expiry");
        signedGrantState.setVersionFailureFromPresence(signedGrantSong,"http_5xx",41L);
        check("approved".equals(signedGrantState.state().versionStatus)
                &&!signedGrantState.state().canSuggest(),
            "failed presence refresh preserves same-epoch signed approval");
        signedGrantState.setVersionStatusFromPresence(signedGrantSong,"pending",41L);
        check("pending".equals(signedGrantState.state().versionStatus)
                &&!signedGrantState.hasSignedGrantApproval(signedGrantSong,41L),
            "authoritative pending status supersedes an earlier signed approval");
        signedGrantState.setVersionStatusFromPresence(signedGrantSong,"none",41L);
        check("none".equals(signedGrantState.state().versionStatus)
                &&signedGrantState.state().canSuggest(),
            "fresh NONE unlocks actions after pending supersedes the grant proof");
        signedGrantState.setVersionApprovedFromSignedGrant(signedGrantSong,41L);
        signedGrantState.invalidateSignedGrantApproval(42L);
        signedGrantState.setOwnerEpoch(42L);
        check("unknown".equals(signedGrantState.state().versionStatus)
                &&!signedGrantState.hasSignedGrantApproval(signedGrantSong,42L),
            "owner epoch change invalidates signed presence proof");
        check(signedGrantState.setPublisherTrackId(signedGrantSong,"44445555",42L),
            "current publisher identity is rebound only under the new owner epoch");
        signedGrantState.setVersionStatusFromPresence(signedGrantSong,"none",42L);
        check("none".equals(signedGrantState.state().versionStatus)
                &&signedGrantState.state().canSuggest(),
            "new owner epoch can accept fresh NONE for the same Track ID");
        signedGrantState.setVersionApprovedFromSignedGrant(signedGrantSong,42L);
        signedGrantState.observe(NativeCurrentSong.Metadata.from(
            "12345",null,182000L,"Song A (remastered)","Artist A","Album A"));
        NativeCurrentSong.Snapshot signedGrantNextRevision=signedGrantState.snapshot();
        check(signedGrantState.setPublisherTrackId(
                signedGrantNextRevision,"44445555",42L),
            "new metadata revision receives its own exact Publisher Track ID");
        check(!signedGrantState.hasSignedGrantApproval(signedGrantNextRevision,42L)
                &&"unknown".equals(signedGrantState.state().versionStatus),
            "same-ID metadata revision invalidates prior signed presence proof");
        signedGrantState.setVersionStatusFromPresence(signedGrantNextRevision,"none",42L);
        check("none".equals(signedGrantState.state().versionStatus)
                &&signedGrantState.state().canSuggest(),
            "new metadata revision requires its own presence result before actions");

        NativeCurrentSong sourceGenerationState=new NativeCurrentSong();
        sourceGenerationState.setOwnerEpoch(43L);
        sourceGenerationState.observe(NativeCurrentSong.Metadata.from(
            "54321",null,182000L,"Song source","Artist source","Album source"));
        sourceGenerationState.setSignedIn(true);
        NativeCurrentSong.Snapshot sourceGenerationSong=sourceGenerationState.snapshot();
        sourceGenerationState.setVersionApprovedFromSignedGrant(sourceGenerationSong,43L);
        check(sourceGenerationState.hasSignedGrantApproval(sourceGenerationSong,43L),
            "confirmed publisher grant is pinned to the current revision");
        sourceGenerationState.setVersionStatus(sourceGenerationSong,"unknown");
        check("unknown".equals(sourceGenerationState.state().versionStatus)
                &&!sourceGenerationState.hasSignedGrantApproval(sourceGenerationSong,43L),
            "source-generation invalidation clears stale revision-bound approval");

        NativeCurrentSong.PublisherFileInfoRevisionCorrelation correlation=
            new NativeCurrentSong.PublisherFileInfoRevisionCorrelation();
        Object mediaSession=new Object();
        // A request after the current metadata callback, with no intervening
        // MediaSession callback, belongs to the current revision.
        correlation.record("digest-a","1234567890123",mediaSession,
            44L,10L,7L,100L,100L,1000L);
        NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request requestA=
            correlation.claimForCurrentMetadata(mediaSession,10L,7L,44L,100L,null,1001L);
        check(requestA!=null&&correlation.markBound(requestA,7L,44L)
                &&correlation.revisionFor("digest-a",44L,1002L)==7L,
            "current FileInfo request binds only when no session callback followed its metadata");

        NativeCurrentSong.PublisherFileInfoRevisionCorrelation frameCorrelation=
            new NativeCurrentSong.PublisherFileInfoRevisionCorrelation();
        Object frameSession=new Object(),mediaItemA=new Object();
        NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request frameRequest=
            frameCorrelation.recordAndGet("digest-frame","3333333333333",frameSession,
                44L,10L,7L,100L,100L,1003L,false);
        check(frameRequest!=null
                &&frameCorrelation.attachMediaItemWitness(frameRequest,mediaItemA,44L,9L)
                &&frameRequest.mediaItem!=null&&frameRequest.mediaItem.get()==mediaItemA
                &&frameRequest.mediaItemOwnerEpoch==44L
                &&frameRequest.mediaItemCallSequence==9L
                &&!frameRequest.mediaItemConflicted,
            "FileInfo Request retains the exact producer MediaItem call-frame witness");
        check(!frameCorrelation.attachMediaItemWitness(
                frameRequest,new Object(),44L,9L)
                &&frameRequest.mediaItemConflicted,
            "a second different MediaItem for the same FileInfo Request poisons the witness");
        NativeCurrentSong.PublisherFileInfoRevisionCorrelation wrongEpochCorrelation=
            new NativeCurrentSong.PublisherFileInfoRevisionCorrelation();
        NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request wrongEpochRequest=
            wrongEpochCorrelation.recordAndGet("digest-frame-epoch","4444444444444",
                frameSession,44L,10L,7L,100L,100L,1004L,false);
        check(wrongEpochRequest!=null
                &&!wrongEpochCorrelation.attachMediaItemWitness(
                    wrongEpochRequest,mediaItemA,45L,10L)
                &&wrongEpochRequest.mediaItem==null,
            "a producer MediaItem from a different owner epoch is never attached");

        // A current-track request captured before a playback-state callback remains
        // attached to the same metadata revision; playback state is not a new song.
        NativeCurrentSong.PublisherFileInfoRevisionCorrelation playbackCorrelation =
            new NativeCurrentSong.PublisherFileInfoRevisionCorrelation();
        Object playbackSession = new Object();
        playbackCorrelation.record("digest-current-after-playback","1111111111111",
            playbackSession,44L,20L,17L,200L,200L,2000L);
        NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request currentAfterPlayback =
            playbackCorrelation.claimForCurrentMetadata(
                playbackSession,20L,17L,44L,200L,null,2001L);
        check(currentAfterPlayback!=null
                &&playbackCorrelation.markBound(currentAfterPlayback,17L,44L)
                &&playbackCorrelation.revisionFor(
                    "digest-current-after-playback",44L,2002L)==17L,
            "playback-state callback after current FileInfo capture must not invalidate A");

        // A1-397 P0 (publisher-ID continuity owner build-only gate): a late FileInfo request for current A is recognized by the
        // already-bound Publisher Track ID, while a different-ID prefetch B is
        // held until B's metadata callback. No cross-namespace ID comparison occurs.
        NativeCurrentSong.PublisherFileInfoRevisionCorrelation postPlaybackCurrent =
            new NativeCurrentSong.PublisherFileInfoRevisionCorrelation();
        Object postPlaybackSession = new Object();
        postPlaybackCurrent.record("digest-current-a-baseline","1212121212121",
            postPlaybackSession,44L,20L,17L,200L,200L,1980L);
        NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request postPlaybackBaseline =
            postPlaybackCurrent.claimForCurrentMetadata(
                postPlaybackSession,20L,17L,44L,200L,null,1981L);
        check(postPlaybackBaseline!=null
                &&postPlaybackCurrent.markBound(postPlaybackBaseline,17L,44L),
            "A's exact metadata baseline establishes its publisher identity");

        postPlaybackCurrent.record("digest-current-a-after-playback","1212121212121",
            postPlaybackSession,44L,20L,17L,201L,200L,1990L);
        NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request lateCurrentA =
            postPlaybackCurrent.claimForCurrentMetadata(
                postPlaybackSession,20L,17L,44L,200L,"1212121212121",2001L);
        check(lateCurrentA!=null
                &&postPlaybackCurrent.markBound(lateCurrentA,17L,44L)
                &&postPlaybackCurrent.revisionFor(
                    "digest-current-a-after-playback",44L,2002L)==17L,
            "late current A request matches the already-bound Publisher Track ID and stays on A");

        postPlaybackCurrent.record("digest-prefetch-b","3333333333333",
            postPlaybackSession,44L,20L,17L,201L,200L,2003L,true);
        check(postPlaybackCurrent.claimForCurrentMetadata(
                postPlaybackSession,20L,17L,44L,200L,"1212121212121",2004L)==null,
            "different Publisher Track ID is not misbound to current A");
        // A1-400: a playback-state callback advances the broader activity sequence,
        // not the metadata callback/revision. The current A request therefore binds
        // to A; it is no longer pending when metadata B arrives.
        NativeCurrentSong.PublisherFileInfoRevisionCorrelation currentAfterPlaybackA =
            new NativeCurrentSong.PublisherFileInfoRevisionCorrelation();
        Object currentAfterPlaybackSession=new Object();
        currentAfterPlaybackA.record("current-a-after-playback","4444444444444",
            currentAfterPlaybackSession,44L,20L,17L,201L,200L,3000L);
        NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request currentAClaim =
            currentAfterPlaybackA.claimForCurrentMetadata(
                currentAfterPlaybackSession,20L,17L,44L,200L,null,3005L);
        check(currentAClaim!=null
                &&currentAfterPlaybackA.markBound(currentAClaim,17L,44L)
                &&currentAfterPlaybackA.revisionFor(
                    "current-a-after-playback",44L,3006L)==17L,
            "current A request after playback-state callback remains bound to A's unchanged metadata revision");
        NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request currentAClaimedAsB =
            currentAfterPlaybackA.claimForNextMetadata(
                currentAfterPlaybackSession,21L,18L,44L,202L,202L,
                "1212121212121",null,3010L);
        check(currentAClaimedAsB==null
                &&currentAfterPlaybackA.revisionFor(
                    "current-a-after-playback",44L,3011L)==17L,
            "A's bound Publisher Track ID cannot be rebound to B");
        // A request explicitly marked as a proven next-song prefetch is still
        // excluded from A and may bind only when B metadata arrives.
        currentAfterPlaybackA.record("true-prefetch-b-after-playback","5555555555555",
            currentAfterPlaybackSession,44L,20L,17L,201L,200L,3012L,true);
        check(currentAfterPlaybackA.claimForCurrentMetadata(
                currentAfterPlaybackSession,20L,17L,44L,200L,"4444444444444",3013L)==null,
            "proven B prefetch is not consumed by current A");
        NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request provenPrefetchB =
            currentAfterPlaybackA.claimForNextMetadata(
                currentAfterPlaybackSession,21L,18L,44L,202L,202L,
                "4444444444444",null,3020L);
        check(provenPrefetchB!=null
                &&currentAfterPlaybackA.markBound(provenPrefetchB,18L,44L)
                &&currentAfterPlaybackA.revisionFor(
                    "true-prefetch-b-after-playback",44L,3021L)==18L,
            "explicitly proven B prefetch binds only to B after B metadata arrives");

        NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request truePrefetchB =
            postPlaybackCurrent.claimForNextMetadata(
                postPlaybackSession,21L,18L,44L,202L,202L,"1212121212121",null,2020L);
        check(truePrefetchB!=null&&"3333333333333".equals(truePrefetchB.publisherTrackId)
                &&postPlaybackCurrent.markBound(truePrefetchB,18L,44L)
                &&postPlaybackCurrent.revisionFor("digest-prefetch-b",44L,2021L)==18L,
            "different-ID next-song prefetch binds only to B after B metadata arrives");

        // If B already has a known publisher ID, a different pending ID C cannot
        // be assigned to B merely because it arrived in A's previous generation.
        NativeCurrentSong.PublisherFileInfoRevisionCorrelation knownCurrentB =
            new NativeCurrentSong.PublisherFileInfoRevisionCorrelation();
        Object knownCurrentBSession=new Object();
        knownCurrentB.record("known-a","5555555555555",knownCurrentBSession,
            44L,40L,37L,400L,400L,4000L);
        NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request knownA=
            knownCurrentB.claimForCurrentMetadata(
                knownCurrentBSession,40L,37L,44L,400L,null,4001L);
        check(knownA!=null&&knownCurrentB.markBound(knownA,37L,44L),
            "known-current-B guard setup binds A");
        knownCurrentB.record("prefetch-c","7777777777777",knownCurrentBSession,
            44L,40L,37L,401L,400L,4010L,true);
        check(knownCurrentB.claimForCurrentMetadata(
                knownCurrentBSession,40L,37L,44L,400L,"5555555555555",4011L)==null
                &&knownCurrentB.claimForNextMetadata(
                    knownCurrentBSession,41L,38L,44L,402L,402L,
                    "5555555555555","6666666666666",4020L)==null
                &&knownCurrentB.claimForCurrentMetadata(
                    knownCurrentBSession,41L,38L,44L,402L,"6666666666666",4021L)==null
                &&knownCurrentB.revisionFor("prefetch-c",44L,4022L)==-1L,
            "a known B publisher ID prevents a different C prefetch from being assigned to B");

        // If A's publisher ID is not known, the same event shape remains ambiguous
        // and must not be assigned to either A or B.
        NativeCurrentSong.PublisherFileInfoRevisionCorrelation unknownPreviousId =
            new NativeCurrentSong.PublisherFileInfoRevisionCorrelation();
        Object unknownPreviousSession=new Object();
        unknownPreviousId.record("digest-unknown-prefetch","4444444444444",
            unknownPreviousSession,44L,30L,27L,301L,300L,3000L,true);
        check(unknownPreviousId.claimForCurrentMetadata(
                unknownPreviousSession,30L,27L,44L,300L,null,3001L)==null
                &&unknownPreviousId.claimForNextMetadata(
                    unknownPreviousSession,31L,28L,44L,302L,302L,null,null,3020L)==null
                &&unknownPreviousId.claimForCurrentMetadata(
                    unknownPreviousSession,31L,28L,44L,302L,null,3021L)==null
                &&unknownPreviousId.revisionFor("digest-unknown-prefetch",44L,3022L)==-1L
                &&unknownPreviousId.hasRecent("digest-unknown-prefetch",3022L),
            "without A's known publisher ID an ambiguous request remains unbound but recent");

        // The real production record() caller uses the legacy overload because no
        // exact next-song prefetch provenance exists. Such a request must stay
        // ambiguous across the next metadata callback.
        NativeCurrentSong.PublisherFileInfoRevisionCorrelation unprovenProductionPrefetch =
            new NativeCurrentSong.PublisherFileInfoRevisionCorrelation();
        Object unprovenProductionSession=new Object();
        unprovenProductionPrefetch.record("ambiguous-b-unproven","7777777777777",
            unprovenProductionSession,44L,50L,49L,501L,500L,5000L);
        check(unprovenProductionPrefetch.claimForCurrentMetadata(
                unprovenProductionSession,50L,49L,44L,500L,"6666666666666",5001L)==null
                &&unprovenProductionPrefetch.claimForNextMetadata(
                    unprovenProductionSession,51L,50L,44L,502L,502L,
                    "6666666666666",null,5002L)==null
                &&unprovenProductionPrefetch.revisionFor(
                    "ambiguous-b-unproven",44L,5003L)==-1L
                &&unprovenProductionPrefetch.hasRecent(
                    "ambiguous-b-unproven",5003L),
            "production-default ambiguous B prefetch remains unbound after B metadata");

        // Once a FileInfo request has been bound to the exact current revision,
        // its short request-provenance TTL must not erase the durable ID stored
        // in NativeCurrentSong.State or disable the same song's actions.
        NativeCurrentSong retainedPublisherState=new NativeCurrentSong();
        retainedPublisherState.setOwnerEpoch(44L);
        retainedPublisherState.observe(NativeCurrentSong.Metadata.from(
            "65432",null,182000L,"Song retained","Artist","Album"));
        retainedPublisherState.setSignedIn(true);
        NativeCurrentSong.Snapshot retainedPublisherSong=retainedPublisherState.snapshot();
        NativeCurrentSong.PublisherFileInfoRevisionCorrelation expiringRequest =
            new NativeCurrentSong.PublisherFileInfoRevisionCorrelation();
        Object expiringRequestSession=new Object();
        expiringRequest.record("bound-request-expiry","9090909090909",expiringRequestSession,
            44L,70L,retainedPublisherSong.revision,700L,700L,7000L);
        NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request retainedRequest =
            expiringRequest.claimForCurrentMetadata(expiringRequestSession,70L,
                retainedPublisherSong.revision,44L,700L,null,7001L);
        check(retainedRequest!=null
                &&expiringRequest.markBound(retainedRequest,retainedPublisherSong.revision,44L)
                &&retainedPublisherState.setPublisherTrackId(
                    retainedPublisherSong,"9090909090909",44L),
            "bound request establishes the exact durable publisher identity");
        retainedPublisherState.setVersionStatus(retainedPublisherSong,"none");
        long afterRequestTtl=7000L
            +NativeCurrentSong.PublisherFileInfoRevisionCorrelation.REQUEST_TTL_MS+1L;
        check(expiringRequest.revisionFor("bound-request-expiry",44L,afterRequestTtl)==-1L,
            "short-lived request provenance expires as designed");
        check("9090909090909".equals(retainedPublisherState.publisherTrackIdForRevision(
                    retainedPublisherSong.revision,44L))
                &&"9090909090909".equals(retainedPublisherState.state().publisherTrackId)
                &&retainedPublisherState.state().publisherTrackIdOwnerEpoch==44L
                &&retainedPublisherState.state().canSuggest()
                &&retainedPublisherState.state().canUpload(),
            "bound Publisher Track ID and same-song actions survive request TTL");

        // Closing a WebPanel detaches its observer; reopening must immediately
        // receive the latest B snapshot, never a late presence result for A.
        NativeCurrentSong panelLifecycleState=new NativeCurrentSong();
        panelLifecycleState.setOwnerEpoch(44L);
        panelLifecycleState.setSignedIn(true);
        java.util.List<NativeCurrentSong.State> firstPanelStates=
            new java.util.ArrayList<>();
        NativeCurrentSong.Observer firstPanelObserver=firstPanelStates::add;
        panelLifecycleState.addObserver(firstPanelObserver);
        panelLifecycleState.observe(NativeCurrentSong.Metadata.from(
            "54321",null,182000L,"Panel A","Artist","Album"));
        NativeCurrentSong.Snapshot panelA=panelLifecycleState.snapshot();
        panelLifecycleState.setVersionStatus(panelA,"none");
        panelLifecycleState.removeObserver(firstPanelObserver);
        panelLifecycleState.observe(NativeCurrentSong.Metadata.from(
            "65432",null,182000L,"Panel B","Artist","Album"));
        NativeCurrentSong.Snapshot panelB=panelLifecycleState.snapshot();
        panelLifecycleState.setVersionStatus(panelA,"approved");
        java.util.List<NativeCurrentSong.State> reopenedPanelStates=
            new java.util.ArrayList<>();
        NativeCurrentSong.Observer reopenedPanelObserver=reopenedPanelStates::add;
        panelLifecycleState.addObserver(reopenedPanelObserver);
        check(reopenedPanelStates.size()==1
                &&reopenedPanelStates.get(0).song!=null
                &&reopenedPanelStates.get(0).song.revision==panelB.revision
                &&"Panel B".equals(reopenedPanelStates.get(0).song.title)
                &&"unknown".equals(reopenedPanelStates.get(0).versionStatus)
                &&!reopenedPanelStates.get(0).canSuggest()
                &&!reopenedPanelStates.get(0).canUpload(),
            "reopened WebPanel immediately receives current B and ignores late A presence");
        panelLifecycleState.removeObserver(reopenedPanelObserver);

        // setActive(true) establishes a fresh current baseline for an already-known
        // metadata object; a request captured after activation is current.
        playbackCorrelation.record("digest-current-after-activation","4444444444444",
            playbackSession,44L,23L,20L,213L,213L,2050L);
        NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request currentAfterActivation =
            playbackCorrelation.claimForCurrentMetadata(
                playbackSession,23L,20L,44L,213L,null,2051L);
        check(currentAfterActivation!=null
                &&playbackCorrelation.markBound(currentAfterActivation,20L,44L)
                &&playbackCorrelation.revisionFor(
                    "digest-current-after-activation",44L,2052L)==20L,
            "request after setActive baseline binds to current metadata");

        // A -> B -> A: prefetches are assigned only when their Publisher Track ID
        // differs from the already-bound ID of the previous current song.
        correlation.record("digest-b","9876543210123",mediaSession,
            44L,10L,7L,101L,100L,1010L,true);
        check(correlation.claimForCurrentMetadata(
                mediaSession,10L,7L,44L,100L,"1234567890123",1011L)==null
                &&correlation.revisionFor("digest-b",44L,1012L)==-1L,
            "B prefetch with a different publisher ID cannot bind to A");
        NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request requestB=
            correlation.claimForNextMetadata(
                mediaSession,11L,8L,44L,102L,102L,"1234567890123",null,1019L);
        check(requestB!=null&&"9876543210123".equals(requestB.publisherTrackId)
                &&requestB.sequence>requestA.sequence
                &&correlation.markBound(requestB,8L,44L)
                &&correlation.revisionFor("digest-b",44L,1020L)==8L,
            "B prefetch is bound to B's exact metadata revision");

        correlation.record("digest-a-return","1234567890123",mediaSession,
            44L,11L,8L,103L,102L,1030L,true);
        check(correlation.claimForCurrentMetadata(
                mediaSession,11L,8L,44L,102L,"9876543210123",1031L)==null,
            "returned A prefetch is not misbound to current B");
        NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request returnedA=
            correlation.claimForNextMetadata(
                mediaSession,12L,9L,44L,104L,104L,"9876543210123",null,1040L);
        check(returnedA!=null&&"1234567890123".equals(returnedA.publisherTrackId)
                &&correlation.markBound(returnedA,9L,44L)
                &&correlation.revisionFor("digest-a-return",44L,1041L)==9L
                &&correlation.revisionFor("digest-b",44L,1041L)==8L,
            "A-B-A transitions retain separate publisher IDs and exact revisions");

        correlation.record("digest-c","2222222222222",mediaSession,
            44L,12L,9L,105L,104L,1050L,true);
        correlation.record("digest-d","3333333333333",mediaSession,
            44L,12L,9L,105L,104L,1051L,true);
        check(correlation.claimForCurrentMetadata(
                mediaSession,12L,9L,44L,104L,"1234567890123",1059L)==null
                &&correlation.claimForNextMetadata(
                    mediaSession,13L,10L,44L,106L,106L,"1234567890123",null,1060L)==null
                &&correlation.revisionFor("digest-c",44L,1061L)==-1L
                &&correlation.revisionFor("digest-d",44L,1061L)==-1L
                &&correlation.hasRecent("digest-c",1061L)
                &&correlation.hasRecent("digest-d",1061L),
            "multiple different-ID prefetch candidates remain ambiguous and neither is selected");

        Object otherSession=new Object();
        correlation.record("digest-e","4444444444444",mediaSession,
            44L,13L,10L,107L,107L,1070L);
        check(correlation.claimForCurrentMetadata(
                otherSession,13L,10L,44L,107L,null,1080L)==null,
            "a different MediaSession object cannot claim the captured request");
        NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request requestE=
            correlation.claimForCurrentMetadata(mediaSession,13L,10L,44L,107L,null,1081L);
        check(requestE!=null&&correlation.markBound(requestE,10L,44L),
            "the matching session and exact current metadata can claim the request");

        correlation.record("digest-f","5555555555555",mediaSession,
            44L,14L,11L,109L,109L,1090L);
        check(correlation.claimForCurrentMetadata(
                mediaSession,14L,11L,45L,109L,null,1100L)==null
                &&correlation.revisionFor("digest-f",45L,1101L)==-1L,
            "owner epoch mismatch invalidates a pending FileInfo correlation");

        correlation.record("digest-g","6666666666666",mediaSession,
            44L,14L,11L,110L,109L,1110L);
        check(correlation.claimForCurrentMetadata(
                mediaSession,16L,13L,44L,112L,null,1120L)==null
                &&correlation.claimForCurrentMetadata(
                    mediaSession,17L,14L,44L,113L,null,1130L)==null
                &&correlation.revisionFor("digest-g",44L,1131L)==-1L
                &&correlation.hasRecent("digest-g",1131L),
            "skipped metadata generations retire old revision binding without losing response recognition");

        correlation.record("digest-i","8888888888888",mediaSession,
            44L,18L,15L,116L,116L,1300L);
        check(correlation.claimForCurrentMetadata(
                mediaSession,18L,16L,44L,116L,null,1301L)==null
                &&correlation.revisionFor("digest-i",44L,1302L)==-1L
                &&correlation.claimForCurrentMetadata(
                    mediaSession,19L,17L,44L,117L,null,1303L)==null,
            "a request captured against a different revision in the same metadata generation is invalidated");

        correlation.record("digest-h","7777777777777",mediaSession,
            44L,17L,14L,114L,113L,1200L);
        check(correlation.claimForCurrentMetadata(
                mediaSession,18L,15L,44L,115L,null,121201L)==null
                &&correlation.revisionFor("digest-h",44L,121202L)==-1L,
            "expired FileInfo requests cannot bind to a later metadata revision");

        // Exercise a long run of consecutive prefetch transitions (10+). Every
        // prefetch is distinct from the known previous publisher ID and binds only
        // after the matching next metadata generation is supplied.
        NativeCurrentSong.PublisherFileInfoRevisionCorrelation longSeries =
            new NativeCurrentSong.PublisherFileInfoRevisionCorrelation();
        Object longSeriesSession=new Object();
        String seriesCurrentId="1000000000001";
        long seriesMetadata=100L,seriesRevision=100L,seriesCallback=500L,seriesNow=5000L;
        longSeries.record("series-current",seriesCurrentId,longSeriesSession,
            44L,seriesMetadata,seriesRevision,seriesCallback,seriesCallback,seriesNow);
        NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request seriesBaseline=
            longSeries.claimForCurrentMetadata(longSeriesSession,seriesMetadata,seriesRevision,
                44L,seriesCallback,null,seriesNow+1L);
        check(seriesBaseline!=null&&longSeries.markBound(seriesBaseline,seriesRevision,44L),
            "long-series starting song binds its exact current ID");
        for(int i=0;i<12;i++) {
            String nextId=String.valueOf(1000000000002L+i);
            long requestCallback=seriesCallback+1L;
            long requestAt=seriesNow+10L+i*10L;
            String key="series-prefetch-"+i;
            longSeries.record(key,nextId,longSeriesSession,44L,
                seriesMetadata,seriesRevision,requestCallback,seriesCallback,requestAt,true);
            check(longSeries.claimForCurrentMetadata(longSeriesSession,seriesMetadata,seriesRevision,
                    44L,seriesCallback,seriesCurrentId,requestAt+1L)==null,
                "long-series prefetch is not assigned to the previous current song "+i);
            long nextMetadata=seriesMetadata+1L;
            long nextRevision=seriesRevision+1L;
            long nextCallback=requestCallback+1L;
            NativeCurrentSong.PublisherFileInfoRevisionCorrelation.Request next=
                longSeries.claimForNextMetadata(longSeriesSession,nextMetadata,nextRevision,44L,
                    nextCallback,nextCallback,seriesCurrentId,null,requestAt+2L);
            check(next!=null&&nextId.equals(next.publisherTrackId)
                    &&longSeries.markBound(next,nextRevision,44L)
                    &&longSeries.revisionFor(key,44L,requestAt+3L)==nextRevision,
                "long-series prefetch binds only to its next metadata revision "+i);
            seriesCurrentId=nextId;
            seriesMetadata=nextMetadata;
            seriesRevision=nextRevision;
            seriesCallback=nextCallback;
        }

        // "My Wave -> our song -> My Wave -> our song" is a real-world
        // session/metadata cycle. Each appearance needs its own publisher ID
        // correlation and fresh presence result; no prior song state may leak.
        NativeCurrentSong waveCycle=new NativeCurrentSong();
        waveCycle.setOwnerEpoch(44L);
        waveCycle.setSignedIn(true);
        waveCycle.observe(NativeCurrentSong.Metadata.from(
            "12345",null,182000L,"Моя волна — трек 1","Artist A","Wave"));
        NativeCurrentSong.Snapshot waveOne=waveCycle.snapshot();
        check(waveCycle.setPublisherTrackId(waveOne,"910001",44L),
            "My Wave first track receives its own publisher identity");
        waveCycle.setVersionStatus(waveOne,"none");
        check(waveCycle.state().canSuggest()&&waveCycle.state().canUpload(),
            "My Wave first track enables actions only after exact correlation");

        waveCycle.observe(NativeCurrentSong.Metadata.from(
            "54321",null,182000L,"Наша песня","Artist B","Album B"));
        NativeCurrentSong.Snapshot ourSongOne=waveCycle.snapshot();
        check(ourSongOne.revision>waveOne.revision
                &&"unknown".equals(waveCycle.state().versionStatus)
                &&!waveCycle.state().canSuggest()&&!waveCycle.state().canUpload(),
            "My Wave -> our song invalidates the previous song identity and presence");
        check(waveCycle.setPublisherTrackId(ourSongOne,"920002",44L),
            "our song receives a separate publisher identity");
        waveCycle.setVersionStatus(ourSongOne,"none");
        check(waveCycle.state().canSuggest()&&waveCycle.state().canUpload(),
            "our song actions enable only after its own NONE result");

        waveCycle.observe(NativeCurrentSong.Metadata.from(
            "67890",null,182000L,"Моя волна — трек 2","Artist C","Wave"));
        NativeCurrentSong.Snapshot waveTwo=waveCycle.snapshot();
        check(waveTwo.revision>ourSongOne.revision
                &&"unknown".equals(waveCycle.state().versionStatus)
                &&!waveCycle.state().canSuggest()&&!waveCycle.state().canUpload(),
            "our song -> My Wave invalidates the prior song state");
        check(waveCycle.setPublisherTrackId(waveTwo,"930003",44L),
            "second My Wave track receives its own publisher identity");
        waveCycle.setVersionStatus(waveTwo,"none");
        check(waveCycle.state().canSuggest()&&waveCycle.state().canUpload(),
            "second My Wave track requires its own presence result");

        waveCycle.observe(NativeCurrentSong.Metadata.from(
            "54321",null,182000L,"Наша песня","Artist B","Album B"));
        NativeCurrentSong.Snapshot ourSongAgain=waveCycle.snapshot();
        check(ourSongAgain.revision>waveTwo.revision
                &&"unknown".equals(waveCycle.state().versionStatus)
                &&waveCycle.state().publisherTrackId==null
                &&!waveCycle.state().canSuggest()&&!waveCycle.state().canUpload(),
            "returning to our song creates a new revision without reusing the old publisher ID");
        check(waveCycle.setPublisherTrackId(ourSongAgain,"940004",44L),
            "returning our song receives a new exact publisher identity");
        waveCycle.setVersionStatus(ourSongAgain,"none");
        check(waveCycle.state().canSuggest()&&waveCycle.state().canUpload(),
            "returning our song unlocks only after its new NONE result");

        // A fresh NativeCurrentSong instance models a full CELIKOM process restart:
        // no previous Publisher Track ID, revision or NONE approval may survive.
        NativeCurrentSong beforeRestart=new NativeCurrentSong();
        beforeRestart.setOwnerEpoch(44L);
        beforeRestart.setSignedIn(true);
        beforeRestart.observe(NativeCurrentSong.Metadata.from(
            "76543",null,182000L,"Restart song","Artist","Album"));
        NativeCurrentSong.Snapshot beforeRestartSong=beforeRestart.snapshot();
        check(beforeRestart.setPublisherTrackId(beforeRestartSong,"950005",44L),
            "pre-restart song has an exact publisher identity");
        beforeRestart.setVersionStatus(beforeRestartSong,"none");
        check(beforeRestart.state().canSuggest()&&beforeRestart.state().canUpload(),
            "pre-restart song is actionable after exact NONE");
        NativeCurrentSong afterRestart=new NativeCurrentSong();
        afterRestart.setOwnerEpoch(44L);
        afterRestart.setSignedIn(true);
        check(afterRestart.state().publisherTrackId==null
                &&"unknown".equals(afterRestart.state().versionStatus)
                &&!afterRestart.state().canSuggest()&&!afterRestart.state().canUpload(),
            "fresh process starts without cached Publisher Track ID or presence approval");
        afterRestart.observe(NativeCurrentSong.Metadata.from(
            "76543",null,182000L,"Restart song","Artist","Album"));
        check("unknown".equals(afterRestart.state().versionStatus)
                &&afterRestart.state().publisherTrackId==null
                &&!afterRestart.state().canSuggest()&&!afterRestart.state().canUpload(),
            "restarted CELIKOM re-correlates current song instead of reusing stale state");

        NativeCurrentSong publisherTrackState=new NativeCurrentSong();
        publisherTrackState.setOwnerEpoch(44L);
        publisherTrackState.observe(NativeCurrentSong.Metadata.from(
            "54321",null,182000L,"Publisher ID song","Artist","Album"));
        NativeCurrentSong.Snapshot publisherSong=publisherTrackState.snapshot();
        check(publisherTrackState.setPublisherTrackId(publisherSong,"987654",44L),
            "exact FileInfo publisher ID binds to current snapshot revision");
        check("987654".equals(publisherTrackState.state().publisherTrackId),
            "publisher ID is present in internal current-song state");
        check("54321".equals(publisherSong.id),
            "MediaSession snapshot identity remains unchanged");
        check("987654".equals(publisherTrackState.publisherTrackIdForRevision(
                publisherSong.revision,44L)),
            "status path reads the exact publisher ID for the same revision");
        check(!"54321".equals(publisherTrackState.publisherTrackIdForRevision(
                publisherSong.revision,44L)),
            "MediaSession ID is never substituted for publisher Track ID");
        check(!publisherTrackState.setPublisherTrackId(publisherSong,"0",44L),
            "non-exact publisher IDs are rejected");
        publisherTrackState.invalidatePublisherTrackIdForOwnerEpoch(45L);
        check(publisherTrackState.publisherTrackIdForRevision(
                publisherSong.revision,44L)==null
                &&publisherTrackState.state().publisherTrackId==null,
            "owner epoch change clears the captured publisher ID");

        NativeCurrentSong revisionBoundPublisher=new NativeCurrentSong();
        revisionBoundPublisher.setOwnerEpoch(7L);
        revisionBoundPublisher.observe(NativeCurrentSong.Metadata.from(
            "54321",null,182000L,"Song A","Artist","Album"));
        NativeCurrentSong.Snapshot beforePublisherRevision=revisionBoundPublisher.snapshot();
        revisionBoundPublisher.setPublisherTrackId(beforePublisherRevision,"987654",7L);
        revisionBoundPublisher.observe(NativeCurrentSong.Metadata.from(
            "54321",null,182000L,"Song A remastered","Artist","Album"));
        NativeCurrentSong.Snapshot afterPublisherRevision=revisionBoundPublisher.snapshot();
        check(afterPublisherRevision.revision>beforePublisherRevision.revision
                &&revisionBoundPublisher.state().publisherTrackId==null
                &&revisionBoundPublisher.publisherTrackIdForRevision(
                    afterPublisherRevision.revision,7L)==null,
            "metadata revision change clears the previous publisher ID");

        NativeCurrentSong logoutPublisherState=new NativeCurrentSong();
        logoutPublisherState.setOwnerEpoch(8L);
        logoutPublisherState.observe(NativeCurrentSong.Metadata.from(
            "54321",null,182000L,"Song","Artist","Album"));
        logoutPublisherState.setSignedIn(true);
        NativeCurrentSong.Snapshot logoutPublisherSong=logoutPublisherState.snapshot();
        logoutPublisherState.setPublisherTrackId(logoutPublisherSong,"987654",8L);
        logoutPublisherState.setSignedIn(false);
        check(logoutPublisherState.state().publisherTrackId==null
                &&logoutPublisherState.publisherTrackIdForRevision(
                    logoutPublisherSong.revision,8L)==null,
            "logout clears the current publisher ID");

        NativeCurrentSong noPublisherFallback=new NativeCurrentSong();
        noPublisherFallback.observe(NativeCurrentSong.Metadata.from(
            "54321",null,182000L,"Song","Artist","Album"));
        check(noPublisherFallback.publisherTrackIdForRevision(
                noPublisherFallback.snapshot().revision,0L)==null,
            "MediaSession ID alone never supplies a publisher ID");

        long firstRevision=pinned.revision;
        state.observe(NativeCurrentSong.Metadata.from(
            "12345",null,182000L,"Song A","Artist A","Album A"));
        check(state.snapshot().revision==firstRevision,
            "identical metadata does not invalidate pinned track");

        state.observe(NativeCurrentSong.Metadata.from(
            "12345",null,182000L,"Song A (remastered)","Artist A","Album A"));
        NativeCurrentSong.Snapshot changedMetadata=state.snapshot();
        check(changedMetadata.revision>firstRevision,
            "metadata change creates new revision");
        check(!state.same(pinned,true),"stale action rejected after metadata revision");
        check("unknown".equals(state.state().versionStatus),
            "same ID metadata revision invalidates prior presence");
        check(!state.state().canSuggest()&&!state.state().canUpload(),
            "new metadata revision hides actions until fresh presence check");
        check(state.state().revision==changedMetadata.revision,
            "snapshot revision used across UI surfaces");
        state.setVersionStatus(pinned,"approved");
        check("unknown".equals(state.state().versionStatus),
            "late same-ID earlier revision ignored");
        state.beginVersionStatus(pinned);
        check("unknown".equals(state.state().versionStatus),
            "stale revision cannot trigger check");
        state.beginVersionStatus(changedMetadata);
        check("checking".equals(state.state().versionStatus),
            "fresh presence check starts for current metadata revision");
        state.setPublisherTrackId(changedMetadata,"55556666",0L);
        state.setVersionStatus(changedMetadata,"none");
        check("none".equals(state.state().versionStatus)
                &&state.state().canSuggest()&&state.state().canUpload(),
            "only current revision presence result can enable actions");

        NativeCurrentSong.Snapshot oldSong=changedMetadata;
        state.observe(NativeCurrentSong.Metadata.from(
            "67890",null,0L,"Song B","Artist B","Album B"));
        check(!state.same(oldSong,false),"next song invalidates pinned snapshot");
        check("unknown".equals(state.state().versionStatus),
            "new ID resets version status");
        check(!state.state().canSuggest(),"new ID cannot inherit old none");
        check(!state.state().canUpload(),"missing duration blocks upload");
        NativeCurrentSong.Snapshot songB=state.snapshot();
        state.setPublisherTrackId(songB,"77778888",0L);
        state.setVersionStatus(oldSong,"pending");
        check("unknown".equals(state.state().versionStatus),
            "late status for old ID is ignored");

        state.setVersionStatus(songB,"pending");
        check(!state.state().canSuggest(),"pending hides duplicate actions");
        state.setVersionStatus(songB,"none");
        check("none".equals(state.state().versionStatus)&&state.state().canSuggest(),
            "fresh exact status can remove a stale pending state");
        state.setVersionStatus(songB,"approved");
        check(!state.state().canSuggest(),"approved hides duplicate actions");

        state.setSignedIn(false);
        check("unknown".equals(state.state().versionStatus),
            "logout invalidates cached presence");
        check(!state.state().canSuggest(),"logout disables actions");
        state.clear();
        check(state.snapshot()==null,"clear removes current song");
        check(state.state().revision>songB.revision,"clear keeps monotonic revision");
        check("".equals(state.state().versionLabel()),"missing song hides version status");
        check(updates[0]>=10,"observers receive state changes");
        state.removeObserver(observer);

        // Owner generation changes clear every cached presence result, not only
        // signed-grant approvals. Late callbacks are rejected atomically even
        // when the MediaSession ID and metadata revision remain unchanged.
        for(String oldStatus:new String[]{"none","pending","approved"}) {
            NativeCurrentSong epochState=new NativeCurrentSong();
            epochState.setOwnerEpoch(51L);
            epochState.observe(NativeCurrentSong.Metadata.from(
                "86420",null,182000L,"Epoch song","Artist","Album"));
            epochState.setSignedIn(true);
            NativeCurrentSong.Snapshot epochSong=epochState.snapshot();
            check(epochState.setPublisherTrackId(epochSong,"51515151",51L),
                "owner epoch fixture captures exact Publisher Track ID for "+oldStatus);
            epochState.setVersionStatus(epochSong,oldStatus);
            epochState.beginVersionStatus(epochSong,51L);
            check(epochState.state().versionStatusRefreshing
                    &&epochState.state().versionLabel().contains("Проверяем наличие версии CELIKOM")
                    &&!epochState.state().canSuggest()&&!epochState.state().canUpload(),
                "refresh masks "+oldStatus+" before owner epoch changes");
            long oldSequence=epochState.state().stateSequence;
            epochState.setOwnerEpoch(52L);
            NativeCurrentSong.State resetEpoch=epochState.state();
            check(resetEpoch.ownerEpoch==52L
                    &&"unknown".equals(resetEpoch.versionStatus)
                    &&resetEpoch.versionFailure.isEmpty()
                    &&!resetEpoch.versionStatusRefreshing
                    &&resetEpoch.publisherTrackId==null
                    &&resetEpoch.publisherTrackIdOwnerEpoch==-1L
                    &&resetEpoch.stateSequence>oldSequence,
                "owner epoch change clears "+oldStatus+", failure, refreshing and Publisher ID");
            check(epochState.setPublisherTrackId(epochSong,"52525252",52L),
                "new owner epoch can bind a fresh exact Publisher Track ID");
            epochState.setVersionStatusFromPresence(epochSong,"none",52L);
            NativeCurrentSong.State freshEpoch=epochState.state();
            long freshSequence=freshEpoch.stateSequence;
            epochState.beginVersionStatus(epochSong,51L);
            epochState.setVersionStatusFromPresence(epochSong,"approved",51L);
            epochState.setVersionFailureFromPresence(epochSong,"http_5xx",51L);
            epochState.setVersionApprovedFromSignedGrant(epochSong,51L);
            NativeCurrentSong.State afterStaleCallbacks=epochState.state();
            check(afterStaleCallbacks.stateSequence==freshSequence
                    &&"none".equals(afterStaleCallbacks.versionStatus)
                    &&afterStaleCallbacks.versionFailure.isEmpty()
                    &&!afterStaleCallbacks.versionStatusRefreshing
                    &&afterStaleCallbacks.canSuggest()
                    &&!epochState.hasSignedGrantApproval(epochSong,51L),
                "old-epoch begin/status/failure/grant callbacks cannot mutate fresh NONE");
        }

        NativeCurrentSong failureEpochState=new NativeCurrentSong();
        failureEpochState.setOwnerEpoch(61L);
        failureEpochState.observe(NativeCurrentSong.Metadata.from(
            "86421",null,182000L,"Failure epoch song","Artist","Album"));
        NativeCurrentSong.Snapshot failureEpochSong=failureEpochState.snapshot();
        failureEpochState.setVersionFailure(failureEpochSong,"http_5xx");
        failureEpochState.setOwnerEpoch(62L);
        check("unknown".equals(failureEpochState.state().versionStatus)
                &&failureEpochState.state().versionFailure.isEmpty()
                &&!failureEpochState.state().versionStatusRefreshing,
            "owner epoch change clears cached presence failures");

        // A refresh retains the last verified catalogue status. Its explicit
        // in-flight flag must still prevent a duplicate same-revision request.
        for(String retainedStatus:new String[]{"none","pending","approved"}) {
            NativeCurrentSong inFlight=new NativeCurrentSong();
            inFlight.setOwnerEpoch(82L);
            inFlight.setSignedIn(true);
            inFlight.observe(NativeCurrentSong.Metadata.from(
                "86201",null,182000L,"In-flight","Artist","Album"));
            NativeCurrentSong.Snapshot inFlightSong=inFlight.snapshot();
            check(inFlight.setPublisherTrackId(inFlightSong,"86202001",82L),
                "in-flight fixture binds exact Publisher ID for "+retainedStatus);
            inFlight.setVersionStatus(inFlightSong,retainedStatus);
            check(!inFlight.state().versionStatusRefreshing,
                "catalogue status is idle before "+retainedStatus+" refresh");
            inFlight.beginVersionStatus(inFlightSong,82L);
            NativeCurrentSong.State refreshing=inFlight.state();
            check(retainedStatus.equals(refreshing.versionStatus)
                    &&refreshing.versionStatusRefreshing
                    &&"Проверяем наличие версии CELIKOM…".equals(refreshing.versionLabel())
                    &&!refreshing.canSuggest()&&!refreshing.canUpload(),
                "retained "+retainedStatus+" is in-flight and actions stay blocked");
            inFlight.setVersionStatusFromPresence(inFlightSong,retainedStatus,82L);
            check(!inFlight.state().versionStatusRefreshing,
                "completed "+retainedStatus+" request clears the in-flight flag");
        }

        NativeCurrentSong identityWait=new NativeCurrentSong();
        identityWait.setOwnerEpoch(71L);
        identityWait.setSignedIn(true);
        identityWait.observe(NativeCurrentSong.Metadata.from(
            "24680",null,182000L,"Identity wait","Artist","Album"));
        NativeCurrentSong.Snapshot identityWaitSong=identityWait.snapshot();
        NativeCurrentSong.State waitingForPublisher=identityWait.state();
        check(!waitingForPublisher.hasPublisherIdentity()
                &&"unknown".equals(waitingForPublisher.versionStatus)
                &&waitingForPublisher.versionFailure.isEmpty(),
            "missing Publisher Track ID is an unresolved identity, not an API failure");
        check("Определяем песню для проверки версии CELIKOM…".equals(
                waitingForPublisher.versionLabel()),
            "missing exact Publisher ID has a neutral waiting label");
        check(!waitingForPublisher.canSuggest()&&!waitingForPublisher.canUpload(),
            "both actions remain fail-closed while Publisher identity is missing");

        NativeCurrentSong.State stalePublisherLabel=new NativeCurrentSong.State(
            identityWaitSong,"71717171","approved","",
            "working","playing",true,false,identityWaitSong.revision,
            71L,waitingForPublisher.stateSequence,70L);
        check(!stalePublisherLabel.hasPublisherIdentity()
                &&"Определяем песню для проверки версии CELIKOM…".equals(
                    stalePublisherLabel.versionLabel())
                &&!stalePublisherLabel.canSuggest()&&!stalePublisherLabel.canUpload(),
            "stale-owner Publisher ID cannot expose a previous song status or actions");

        check(identityWait.setPublisherTrackId(identityWaitSong,"71717171",71L),
            "current exact Publisher ID can complete identity correlation");
        identityWait.beginVersionStatus(identityWaitSong);
        check("Проверяем наличие версии CELIKOM…".equals(
                identityWait.state().versionLabel()),
            "an actual exact-ID presence request displays checking");
        String[][] failures={
            {"login_required","Проверка версии требует повторного входа в CELIKOM"},
            {"http_404","Сервер CELIKOM не поддерживает проверку версии. Обратитесь в поддержку."},
            {"http_429","Проверка версии временно ограничена. Повторите позже."},
            {"http_5xx","Сервер CELIKOM временно недоступен. Повторите проверку."},
            {"invalid_status","Не удалось уточнить наличие версии CELIKOM."},
            {"network_error","Не удалось проверить версию песни CELIKOM. Повторите проверку."}
        };
        for(String[] failure:failures) {
            identityWait.setVersionFailure(identityWaitSong,failure[0]);
            check(failure[1].equals(identityWait.state().versionLabel()),
                "real API failure keeps its matching label: "+failure[0]);
            check(!identityWait.state().canSuggest()&&!identityWait.state().canUpload(),
                "real API failure remains fail-closed: "+failure[0]);
        }
        identityWait.setVersionStatus(identityWaitSong,"none");
        check("Версия песни CELIKOM ещё не загружена".equals(
                identityWait.state().versionLabel()),
            "NONE keeps its existing label");
        identityWait.setVersionStatus(identityWaitSong,"pending");
        check("Версия песни CELIKOM на проверке".equals(
                identityWait.state().versionLabel()),
            "PENDING keeps its existing label");
        identityWait.setVersionStatus(identityWaitSong,"approved");
        check("Версия песни CELIKOM доступна для подмены".equals(
                identityWait.state().versionLabel()),
            "APPROVED keeps its existing label");

        NativeCurrentSong sessionBoundary=new NativeCurrentSong();
        NativeCurrentSong.Metadata sameMetadata=NativeCurrentSong.Metadata.from(
            "54321",null,182000L,"Session song","Artist","Album");
        sessionBoundary.observe(sameMetadata);
        sessionBoundary.setSignedIn(true);
        NativeCurrentSong.Snapshot firstSession=sessionBoundary.snapshot();
        check(sessionBoundary.setPublisherTrackId(firstSession,"55556666",0L),
            "first selected MediaSession receives its exact Publisher ID");
        sessionBoundary.setVersionStatus(firstSession,"none");
        long firstSessionRevision=firstSession.revision;
        sessionBoundary.setSessionSuspended(true);
        NativeCurrentSong.State suspended=sessionBoundary.state();
        check(suspended.sessionSuspended
                &&"55556666".equals(suspended.publisherTrackId)
                &&"none".equals(suspended.versionStatus)
                &&!suspended.canSuggest()&&!suspended.canUpload()
                &&"Ожидаем подтверждения плеера".equals(suspended.connectionLabel()),
            "temporary inactive MediaSession retains known identity/status but locks actions");
        sessionBoundary.setSessionSuspended(false);
        check(!sessionBoundary.state().sessionSuspended
                &&sessionBoundary.state().canSuggest()&&sessionBoundary.state().canUpload(),
            "the same reactivated MediaSession restores actions without a new song revision");
        sessionBoundary.observe(sameMetadata);
        check(sessionBoundary.snapshot().revision==firstSessionRevision
                &&"55556666".equals(sessionBoundary.state().publisherTrackId),
            "duplicate metadata on the same MediaSession preserves exact identity");
        sessionBoundary.observeNewSession(sameMetadata);
        check(sessionBoundary.snapshot().revision==firstSessionRevision+1L
                &&sessionBoundary.state().publisherTrackId==null
                &&"unknown".equals(sessionBoundary.state().versionStatus)
                &&!sessionBoundary.state().canSuggest()
                &&!sessionBoundary.state().canUpload(),
            "a different MediaSession with identical metadata starts a new fail-closed identity");

        check(NativeYandexTrackLink.publicTrackId("93")==null,
            "short MediaSession ID is never a public Yandex track ID");
        check("987654321".equals(NativeYandexTrackLink.publicTrackId(
                "https://music.yandex.ru/track/987654321")),
            "canonical Yandex media URI exposes its public track ID");
        NativeCurrentSong.Metadata splitMetadata=NativeCurrentSong.Metadata.from(
            "93","https://music.yandex.ru/track/987654321",182000L,
            "Song URI","Artist URI","Album URI");
        check(splitMetadata!=null&&"93".equals(splitMetadata.id)
                &&"987654321".equals(splitMetadata.metadataPublisherTrackId),
            "short MediaSession ID and long public media URI remain separate");
        NativeCurrentSong splitState=new NativeCurrentSong();
        splitState.setOwnerEpoch(51L);
        splitState.observe(splitMetadata);
        splitState.setSignedIn(true);
        NativeCurrentSong.Snapshot splitPin=splitState.snapshot();
        check(splitPin!=null&&"93".equals(splitPin.id)
                &&"987654321".equals(splitState.state().publicTrackId()),
            "public URI ID is tied to the exact displayed MediaSession snapshot");
        check("987654321".equals(NativeCurrentSong.publicTrackIdForUi(
                "987654321")),
            "separate exact current-source public ID is accepted for UI actions");
        check(NativeCurrentSong.publicTrackIdForUi("93")==null,
            "a short internal MediaSession ID is rejected as a public UI link ID");
        NativeCurrentSong.Metadata internalOnlyMetadata=NativeCurrentSong.Metadata.from(
            "93",null,182000L,"Song internal","Artist","Album");
        NativeCurrentSong internalOnlyState=new NativeCurrentSong();
        internalOnlyState.setOwnerEpoch(52L);
        internalOnlyState.observe(internalOnlyMetadata);
        check("93".equals(internalOnlyState.snapshot().id)
                &&"987654321".equals(NativeCurrentSong.publicTrackIdForUi("987654321")),
            "verified source public ID is separate from internal MediaSession ID 93");
        check(NativeCurrentSong.publicTrackIdForUi(internalOnlyState.snapshot().id)==null,
            "internal MediaSession ID 93 is never emitted as a public Yandex ID");
        NativeCurrentSong fileInfoBoundState=new NativeCurrentSong();
        fileInfoBoundState.setOwnerEpoch(53L);
        fileInfoBoundState.observe(internalOnlyMetadata);
        fileInfoBoundState.setSignedIn(true);
        NativeCurrentSong.Snapshot fileInfoBoundPin=fileInfoBoundState.snapshot();
        check(fileInfoBoundState.setPublisherTrackId(
                fileInfoBoundPin,"9876543210123",53L),
            "strictly joined FileInfo publisher ID binds to the exact current revision");
        check("93".equals(fileInfoBoundState.state().song.id)
                &&"9876543210123".equals(fileInfoBoundState.state().publicTrackId()),
            "internal MediaSession 93 stays pinned while the exact public FileInfo ID drives actions");
        fileInfoBoundState.setVersionStatus(fileInfoBoundPin,"none");
        check(fileInfoBoundState.state().canSuggest()
                &&fileInfoBoundState.state().canUpload(),
            "a valid exact FileInfo public ID restores Suggest and Upload for a missing catalogue version");
        check(fileInfoBoundState.setPublisherTrackId(fileInfoBoundPin,"93",53L)
                &&fileInfoBoundState.state().publicTrackId()==null
                &&!fileInfoBoundState.state().canSuggest()
                &&!fileInfoBoundState.state().canUpload(),
            "short numeric FileInfo value 93 is never exposed as a public action ID");
        splitState.setVersionStatus(splitPin,"none");
        check(splitState.state().canSuggest(),
            "verified public URI ID can authorize a metadata-only suggestion");
        NativeCurrentSong.Metadata noPublicMetadata=NativeCurrentSong.Metadata.from(
            "93",null,182000L,"Song URI","Artist URI","Album URI");
        check(noPublicMetadata!=null&&"93".equals(noPublicMetadata.id)
                &&noPublicMetadata.metadataPublisherTrackId==null,
            "short internal ID without a public URI remains internal only");
        check(NativeCurrentSong.Metadata.from(
                "https://music.yandex.ru/track/123456",
                "https://music.yandex.ru/track/654321",182000L,
                "Conflict","Artist","Album")==null,
            "conflicting long public URI IDs fail closed");
        System.out.println("PASS: "+cases+" current-song, stale-action and version-state cases");
    }
}
