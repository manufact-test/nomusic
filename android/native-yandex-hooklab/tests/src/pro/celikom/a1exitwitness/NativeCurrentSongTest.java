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
        check(NativeCurrentSong.shouldRetryPresenceAfterCancellation(
                "cancelled",true,true),
            "owner-epoch cancellation retries same signed-in track");
        check(!NativeCurrentSong.shouldRetryPresenceAfterCancellation(
                "cancelled",false,true),
            "cancelled old-track request is never retried for new snapshot");
        check(!NativeCurrentSong.shouldRetryPresenceAfterCancellation(
                "cancelled",true,false),
            "cancelled request does not retry after logout");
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
        check(NativeCurrentSong.Metadata.from("12345",
            "https://music.yandex.ru/track/67890",180000L,
            "Song","Artist","Album")==null,
            "conflicting exact publisher identifiers fail closed");

        NativeCurrentSong.Metadata url=NativeCurrentSong.Metadata.from(null,
            "https://music.yandex.ru/track/98765",182000L,"Song URL","Artist","Album");
        check(url!=null&&"98765".equals(url.id),"canonical Yandex track URI accepted");

        NativeCurrentSong.Metadata first=NativeCurrentSong.Metadata.from(
            "12345",null,182000L,"Song A","Artist A","Album A");
        check(first!=null,"exact numeric publisher ID accepted");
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
        check("Отключено".equals(state.state().connectionLabel()),
            "disabled CELIKOM takes priority over Yandex pause");
        state.setConnectionStatus("working");
        state.setPlaybackStatus("buffering");
        check("Загрузка…".equals(state.state().connectionLabel()),
            "buffering is not mislabeled as playing");
        state.setPlaybackStatus("playing");

        state.setSignedIn(true);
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
        check("approved".equals(state.state().versionStatus),
            "a refresh cannot expose an already-approved song as checking");
        state.setVersionStatus(pinned,"none");
        check("approved".equals(state.state().versionStatus),
            "a late NONE response cannot downgrade an approved grant");
        state.setVersionFailure(pinned,"http_5xx");
        check("approved".equals(state.state().versionStatus),
            "a failed late presence request cannot downgrade an approved grant");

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
        state.setVersionStatus(oldSong,"pending");
        check("unknown".equals(state.state().versionStatus),
            "late status for old ID is ignored");

        state.setVersionStatus(songB,"pending");
        check(!state.state().canSuggest(),"pending hides duplicate actions");
        state.setVersionStatus(songB,"none");
        check("pending".equals(state.state().versionStatus),
            "late NONE cannot downgrade a pending catalogue entry");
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
        System.out.println("PASS: "+cases+" current-song, stale-action and version-state cases");
    }
}
