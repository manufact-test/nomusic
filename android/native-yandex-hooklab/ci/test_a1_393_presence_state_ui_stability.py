from __future__ import annotations

import unittest
from pathlib import Path

BASE = Path(__file__).resolve().parents[1]
APP = BASE / "exit-callsite-witness-module" / "app" / "src" / "main" / "java" / "pro" / "celikom" / "a1exitwitness"
EXIT = (APP / "ExitCallsiteWitness.java").read_text(encoding="utf-8")
OWNER = (APP / "NativeOwnerControlPlane.java").read_text(encoding="utf-8")
PANEL = (APP / "NativeCelikomWebPanel.java").read_text(encoding="utf-8")
SONG = (APP / "NativeCurrentSong.java").read_text(encoding="utf-8")
NOTIFICATION = (APP / "NativeCelikomNotification.java").read_text(encoding="utf-8")
WORKFLOW = (BASE.parents[1] / ".github" / "workflows" / "android-a1-metrica-init-state-observer-arm13.yml").read_text(encoding="utf-8")


class A1393PresenceStateUiStabilityTests(unittest.TestCase):
    @staticmethod
    def between(source: str, start: str, end: str) -> str:
        return source.split(start, 1)[1].split(end, 1)[0]

    def test_file_info_request_binds_only_to_exact_selected_session_and_revision(self):
        capture = self.between(
            EXIT,
            "private boolean rememberFileInfoRequestTrackId(Object value)",
            "private boolean bindPendingFileInfoRequestTrackId(",
        )
        binding = self.between(
            EXIT,
            "private boolean bindPendingFileInfoRequestTrackId(",
            "private void discardPendingFileInfoRequestsForMediaSession(",
        )
        publish = self.between(
            EXIT,
            "private void publishCurrentCustomerMediaSession(",
            "private void selectLatestActiveCustomerMediaSession(",
        )
        self.assertIn("recentFileInfoRequestPublisherTrackIds.put(digest,id)", capture)
        self.assertIn("recentFileInfoRequestOwnerEpochs.put(digest,ownerEpoch)", capture)
        self.assertIn("recentFileInfoRequestPending.put(digest,requestSession!=null)", capture)
        self.assertIn("new java.lang.ref.WeakReference<>(requestSession)", capture)
        self.assertIn("bindPendingFileInfoRequestTrackId(requestSong,requestSession)", capture)
        self.assertIn("currentCustomerMediaSession!=session", binding)
        self.assertIn("requestSession.get()!=session", binding)
        self.assertIn("publisherTrackId.equals(current.id)", binding)
        self.assertIn("requestOwnerEpoch.longValue()!=currentOwnerEpoch", binding)
        self.assertIn("CURRENT_CUSTOMER_SONG.setPublisherTrackId(", binding)
        self.assertIn("bindPendingFileInfoRequestTrackId(after,session)", publish)
        self.assertLess(
            publish.index("bindPendingFileInfoRequestTrackId(after,session)"),
            publish.index("refreshCustomerSongStatus(true)"),
        )

    def test_revision_correlation_rejects_pending_expired_or_old_owner_requests(self):
        lookup = self.between(
            EXIT,
            "private long recentFileInfoRequestSongRevision(String id)",
            "private boolean hasRecentFileInfoRequestTrackId(String id)",
        )
        self.assertIn("!Boolean.FALSE.equals(pending)", lookup)
        self.assertIn("requestOwnerEpoch.longValue()!=currentOwnerEpoch", lookup)
        self.assertIn("revision.longValue()<0L", lookup)
        self.assertIn("120000L", lookup)
        owner = self.between(
            OWNER,
            "String currentPublisherTrackIdForRevision(long metadataRevision)",
            "boolean hasFreshFileInfoGrant(",
        )
        self.assertIn("fileInfoRequestRevision.forPublisherTrackId(exactTrackId)", owner)
        self.assertIn("NativeCurrentSong.grantRevisionForCurrentSong(", owner)
        self.assertNotIn("bridge.currentPublisherTrackIdForUi()", owner)

    def test_known_presence_label_survives_refresh_but_actions_fail_closed(self):
        state = self.between(SONG, "static final class State", "private final CopyOnWriteArrayList")
        begin = self.between(
            SONG,
            "void beginVersionStatus(Snapshot pinned,long ownerEpoch)",
            "/**\\n     * Apply the catalogue response",
        )
        presence = self.between(
            SONG,
            "void setVersionStatusFromPresence(",
            "/** Keep an exact signed-grant approval",
        )
        failure = self.between(
            SONG,
            "void setVersionFailureFromPresence(",
            "void setVersionStatus(Snapshot",
        )
        self.assertIn("!versionStatusRefreshing", state)
        self.assertIn("versionStatusRefreshing=true", begin)
        self.assertIn('"none".equals(versionStatus)', begin)
        self.assertIn('"pending".equals(versionStatus)', begin)
        self.assertIn('"approved".equals(versionStatus)', begin)
        self.assertIn("versionStatusRefreshing=false", presence)
        self.assertIn("versionStatusRefreshing=false", failure)

    def test_primary_ctas_are_never_hidden_and_only_disabled_by_permissions(self):
        js = PANEL.split("private static final String NATIVE_JS =", 1)[1]
        render = self.between(js, "function renderCurrentSong", "function accountView")
        self.assertIn("suggestButton.hidden=false", render)
        self.assertIn("uploadButton.hidden=false", render)
        self.assertIn("suggestButton.disabled=!canSuggest", render)
        self.assertIn("uploadButton.disabled=!canUpload", render)
        self.assertIn("aria-disabled", render)
        self.assertNotIn("suggestButton.hidden=!canSuggest", render)
        self.assertNotIn("uploadButton.hidden=!canUpload", render)
        self.assertIn("submit.hidden=!canSuggest", render)
        self.assertIn("submit.hidden=!canUpload&&!uploading", render)

    def test_dialog_is_shown_only_after_initial_song_and_account_js_render(self):
        page_finished = self.between(
            PANEL,
            "@Override public void onPageFinished(WebView view,String url)",
            "private void send(String event,JSONObject value)",
        )
        send = self.between(
            PANEL,
            "private void send(String event,JSONObject value)",
            "private void publishSongState(",
        )
        reveal = self.between(
            PANEL,
            "private void revealInitialPanel()",
            "private void publishSongState(",
        )
        self.assertIn("initialHydrationInProgress=true", page_finished)
        self.assertIn("publishSongState(songState.state(),", page_finished)
        self.assertIn("snapshot(()->", page_finished)
        self.assertNotIn("dialog.show()", page_finished)
        self.assertIn("dialog.isShowing()||initialHydrationInProgress", send)
        self.assertIn("web.evaluateJavascript(code,ignored->{if(after!=null)after.run();});", send)
        self.assertIn("dialog.show()", reveal)
        self.assertIn("setLayout(", reveal)
        dispatch = self.between(
            PANEL,
            "private void dispatch(String action,JSONObject d)",
            "private void send(String event,JSONObject value)",
        )
        self.assertIn('boolean initialConfig="config".equals(action)', dispatch)
        self.assertIn("initialActionDispatchAllowed", dispatch)
        self.assertIn('"upload-config".equals(action)', dispatch)
        self.assertIn('"refresh-song-force".equals(action)', dispatch)
        load_index = PANEL.index('web.loadDataWithBaseURL(null,page,"text/html","UTF-8",null);')
        self.assertGreater(PANEL.rfind("initialHydrationInProgress=true", 0, load_index), 0)

    def test_notification_has_no_manual_version_check_action(self):
        self.assertNotIn("Проверить версию", NOTIFICATION)
        self.assertNotIn("REQUEST_CHECK", NOTIFICATION)
        self.assertIn('"Предложить"', NOTIFICATION)
        self.assertIn('"Загрузить"', NOTIFICATION)

    def test_required_a1_393_gates_are_in_the_owner_workflow(self):
        self.assertIn("test_a1_392_fileinfo_publisher_id_status_buttons.py", WORKFLOW)
        self.assertIn("test_a1_393_presence_state_ui_stability.py", WORKFLOW)
        self.assertIn("NativeCurrentSongTest.java", WORKFLOW)
        self.assertIn("CELIKOM-A1-393-STATUS-UI-STABILITY-HONOR50-20261213.apk", WORKFLOW)
        self.assertIn("--draft", WORKFLOW)


if __name__ == "__main__":
    unittest.main()
