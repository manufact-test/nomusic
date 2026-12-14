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
OWNER_WORKFLOW = (BASE.parents[1] / ".github" / "workflows" / "android-a1-388-owner-build-only.yml").read_text(encoding="utf-8")
WORKFLOW = (BASE.parents[1] / ".github" / "workflows" / "android-a1-metrica-init-state-observer-arm13.yml").read_text(encoding="utf-8")


class A1393PresenceStateUiStabilityTests(unittest.TestCase):
    @staticmethod
    def between(source: str, start: str, end: str) -> str:
        return source.split(start, 1)[1].split(end, 1)[0]

    def test_file_info_request_disambiguates_current_and_next_by_publisher_identity(self):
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
        correlation = self.between(
            SONG,
            "static final class PublisherFileInfoRevisionCorrelation",
            "static final class Snapshot",
        )
        self.assertRegex(capture, r"recentFileInfoRequests\.record(?:AndGet)?\(")
        self.assertIn("requestMetadataSequence", capture)
        self.assertIn("requestCallbackSequence", capture)
        self.assertIn("requestMetadataCallbackSequence", capture)
        self.assertRegex(capture, r"bindPendingFileInfoRequestTrackId\(requestSong,requestSession,null(?:,|\))")
        self.assertIn("claimForNextMetadata(session,metadataSequence", binding)
        self.assertIn("claimForCurrentMetadata(session,metadataSequence", binding)
        self.assertLess(binding.index("claimForNextMetadata("), binding.index("claimForCurrentMetadata("))
        self.assertIn("previousPublisherTrackId", binding)
        self.assertIn("publisherTrackIdForRevision(", binding)
        self.assertTrue(
            "currentCustomerMediaSession!=session" in binding
            or ("currentCustomerMediaSession==session" in binding and "if(!sessionCurrent)" in binding),
            "FileInfo binding must keep the same active MediaSession identity guard",
        )
        self.assertIn("current.id.equals(selectedMetadata.id)", binding)
        self.assertNotIn("publisherTrackId.equals(current.id)", binding)
        self.assertIn("CURRENT_CUSTOMER_SONG.setPublisherTrackId(", binding)
        self.assertIn("markBound(", binding)
        current_claim = self.between(
            correlation,
            "synchronized Request claimForCurrentMetadata",
            "synchronized Request claimForNextMetadata",
        )
        self.assertIn("request.metadataCallbackSequence==currentMetadataCallbackSequence", current_claim)
        self.assertNotIn("request.callbackSequence==request.metadataCallbackSequence", current_claim)
        next_claim = self.between(
            correlation,
            "synchronized Request claimForNextMetadata",
            "synchronized boolean markBound",
        )
        self.assertIn("if(request.metadataSequence<metadataSequence) {", current_claim)
        self.assertIn("request.pending=false;request.boundRevision=-1L;continue;", current_claim)
        self.assertIn("if(request.songRevision!=currentRevision)", current_claim)
        self.assertNotIn("request.callbackSequence!=currentCallbackSequence", current_claim)
        self.assertIn("currentPublisherTrackId.equals(request.publisherTrackId)", current_claim)
        self.assertIn("request.publisherTrackId.equals(previousPublisherTrackId)", next_claim)
        self.assertIn("if(!request.prefetchProven)continue;", next_claim)
        self.assertIn("if(request.prefetchProven)continue;", current_claim)
        self.assertIn("currentPublisherTrackId!=null", next_claim)
        self.assertIn("request.metadataSequence+1L!=metadataSequence", next_claim)
        self.assertIn("request.callbackSequence<=request.metadataCallbackSequence", next_claim)
        self.assertIn("request.callbackSequence>=currentCallbackSequence", next_claim)
        self.assertIn("request.metadataCallbackSequence>=currentMetadataCallbackSequence", next_claim)
        self.assertNotIn("currentCallbackSequence", current_claim)
        self.assertIn("currentCallbackSequence", next_claim)
        self.assertIn("currentMetadataCallbackSequence", binding)
        self.assertIn("metadataCallbackNow", binding)
        self.assertNotIn("callbackNow.longValue()==currentCallbackSequence", binding)
        self.assertIn("request.pending=false;request.boundRevision=-1L;continue;", current_claim.split("if(request.songRevision!=currentRevision)", 1)[0])
        self.assertIn("prefetchOwner.warmFileInfoGrantFromPublisherTrackId(", EXIT)
        self.assertIn("recentFileInfoRequests.hasRecent(digest,", EXIT)
        self.assertIn("candidates.size()!=1", correlation)
        self.assertIn("request.ownerEpoch!=ownerEpoch", correlation)
        self.assertIn("previousPublisherTrackId=previousSession==session", publish)
        self.assertIn("bindPendingFileInfoRequestTrackId(after,session,previousPublisherTrackId)", publish)
        self.assertIn("if(rebound)scheduleCustomerSongVersionStatusRefresh(false)", publish)
        self.assertLess(
            publish.index("bindPendingFileInfoRequestTrackId(after,session,previousPublisherTrackId)"),
            publish.index("if(rebound)scheduleCustomerSongVersionStatusRefresh(false)"),
        )

    def test_revision_lookup_is_bound_only_after_success_and_current_owner_epoch(self):
        lookup = self.between(
            EXIT,
            "private long recentFileInfoRequestSongRevision(String id)",
            "private boolean hasRecentFileInfoRequestTrackId(String id)",
        )
        self.assertIn("recentFileInfoRequests.revisionFor(", lookup)
        correlation = self.between(
            SONG,
            "static final class PublisherFileInfoRevisionCorrelation",
            "static final class Snapshot",
        )
        self.assertIn("request.pending", correlation)
        self.assertIn("request.ownerEpoch!=ownerEpoch", correlation)
        self.assertIn("REQUEST_TTL_MS", correlation)
        self.assertIn("markBound(Request candidate", correlation)
        owner = self.between(
            OWNER,
            "String currentPublisherTrackIdForRevision(long metadataRevision)",
            "boolean hasFreshFileInfoGrant(",
        )
        self.assertIn("ExitCallsiteWitness.customerPublisherTrackIdForRevision(", owner)
        self.assertIn("ownerEpoch!=epoch.get()", owner)
        self.assertNotIn("fileInfoRequestRevision.forPublisherTrackId(exactTrackId)", owner)
        self.assertNotIn("NativeCurrentSong.grantRevisionForCurrentSong(", owner)
        self.assertIn("fileInfoRequestRevision.forPublisherTrackId(trackId)", OWNER)
        self.assertIn("NativeCurrentSong.grantRevisionForCurrentSong(", OWNER)
        self.assertNotIn("bridge.currentPublisherTrackIdForUi()", owner)

    def test_refreshing_masks_cached_presence_label_but_actions_fail_closed(self):
        state = self.between(SONG, "static final class State", "private final CopyOnWriteArrayList")
        label = self.between(SONG, "String versionLabel()", "boolean canSuggest()")
        begin = self.between(
            SONG,
            "void beginVersionStatus(Snapshot pinned,long ownerEpoch)",
            "void setVersionStatusFromPresence(",
        )
        presence = self.between(
            SONG,
            "void setVersionStatusFromPresence(",
            "void setVersionFailureFromPresence(",
        )
        failure = self.between(
            SONG,
            "void setVersionFailureFromPresence(",
            "void setVersionStatus(Snapshot",
        )
        self.assertIn("!versionStatusRefreshing", state)
        self.assertIn("if(versionStatusRefreshing)return", label)
        self.assertIn("Проверяем наличие версии CELIKOM", label)
        self.assertIn("versionStatusRefreshing=true", begin)
        self.assertIn('"none".equals(versionStatus)', begin)
        self.assertIn('"pending".equals(versionStatus)', begin)
        self.assertIn('"approved".equals(versionStatus)', begin)
        self.assertIn("matchesCurrentSnapshotAndOwnerEpochLocked(pinned,ownerEpoch)", begin)
        self.assertIn("matchesCurrentSnapshotAndOwnerEpochLocked(pinned,ownerEpoch)", presence)
        self.assertIn("matchesCurrentSnapshotAndOwnerEpochLocked(pinned,ownerEpoch)", failure)
        self.assertIn("versionStatusRefreshing=false", presence)
        self.assertIn("versionStatusRefreshing=false", failure)

    def test_webpanel_publishes_one_owner_revision_state_sequence(self):
        state = self.between(SONG, "static final class State", "private final CopyOnWriteArrayList")
        self.assertIn("ownerEpoch", state)
        self.assertIn("stateSequence", state)
        self.assertIn("publisherTrackIdOwnerEpoch", state)
        self.assertIn("publisherTrackIdOwnerEpoch==ownerEpoch", SONG)
        self.assertIn("this.ownerEpoch!=ownerEpoch", SONG)
        self.assertIn("stateSequence++", SONG)

        sync = self.between(
            EXIT,
            "private void syncCustomerSongState()",
            "private void refreshCustomerSongStatus(boolean force)",
        )
        self.assertIn("CURRENT_CUSTOMER_SONG.setOwnerEpoch(control==null?0L:control.ownerEpoch())", sync)

        publish = self.between(
            PANEL,
            "private void publishSongState(NativeCurrentSong.State state,Runnable after)",
            "private void snapshot()",
        )
        self.assertIn("state=songState.state()", publish)
        self.assertIn("state.ownerEpoch!=ownerEpoch", publish)
        self.assertIn('"revision",state.revision', publish)
        self.assertIn('"ownerEpoch",state.ownerEpoch', publish)
        self.assertIn('"stateSequence",state.stateSequence', publish)
        self.assertIn('"publisherTrackIdOwnerEpoch",state.publisherTrackIdOwnerEpoch', publish)
        self.assertIn('"versionStatusRefreshing",state.versionStatusRefreshing', publish)
        self.assertIn("latest.stateSequence!=state.stateSequence", publish)

        js = PANEL.split("private static final String NATIVE_JS =", 1)[1]
        render = self.between(js, "function renderCurrentSong", "function accountView")
        self.assertIn("incomingOwnerEpoch<currentOwnerEpoch", render)
        self.assertIn("incomingSequence<currentSequence", render)
        self.assertIn("publisherTrackIdOwnerEpoch", render)
        self.assertIn("const refreshing=!!currentSongState.versionStatusRefreshing", render)
        self.assertIn("const effectiveStatus=refreshing?", render)
        self.assertIn("currentSongState.versionStatus", render)
        self.assertIn("const duplicate=!refreshing&&", render)
        self.assertIn(".includes(presence)", render)
        self.assertIn("effectiveStatus===", render)
        self.assertIn("suggestButton.disabled=!canSuggest", render)
        self.assertIn("uploadButton.disabled=!canUpload", render)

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

    def test_first_frame_hydration_uses_one_auth_request_and_stable_reserved_slots(self):
        page_finished = self.between(
            PANEL,
            "@Override public void onPageFinished(WebView view,String url)",
            "private void send(String event,JSONObject value)",
        )
        snapshot = self.between(
            PANEL,
            "private void snapshot(Runnable afterInitial)",
            "\n    private void ",
        )
        self.assertIn("initialHydrationInProgress=true", page_finished)
        self.assertIn("publishSongState(songState.state(),", page_finished)
        self.assertIn("snapshot(()->", page_finished)
        self.assertNotIn("dialog.show()", page_finished)
        self.assertNotIn("checkDiagnosticAccess", page_finished)
        self.assertEqual(snapshot.count('customerGet("auth/me"'), 1)
        self.assertLess(snapshot.index("sendCachedAccess("), snapshot.index('customerGet("auth/me"'))
        self.assertIn("rememberAccess(data,ownerEpoch)", snapshot)
        self.assertNotIn('send(\\\"admin-check\\\")', PANEL)
        js = PANEL.split("private static final String NATIVE_JS =", 1)[1]
        account_view = self.between(js, "function accountView", "function applySnapshot")
        self.assertIn('show(\\\"[data-auth-promo-panel]\\\",screen===\\\"signed\\\")', account_view)
        self.assertIn("control.diagnosticAccessAllowedForAccount(data)", snapshot)
        self.assertIn('customerGet("entitlement"', snapshot)
        self.assertIn('send("admin",json("allowed",false))', snapshot)
        self.assertIn("diagnostics-slot", PANEL)
        mobile_css = PANEL.split("private static final String MOBILE_CSS =", 1)[1].split("private static final String NATIVE_JS =", 1)[0]
        self.assertIn(".diagnostics-slot{height:24px", mobile_css)
        self.assertIn(".access-status{height:31px", mobile_css)
        self.assertNotIn("Загрузка доступа…", PANEL)
        self.assertIn("dialog.isShowing()||initialHydrationInProgress", PANEL)
        reveal = self.between(
            PANEL,
            "private void revealInitialPanel()",
            "private void publishSongState(",
        )
        self.assertIn("dialog.show()", reveal)
        self.assertIn("setLayout(", reveal)

    def test_notification_has_no_manual_version_check_action(self):
        self.assertNotIn("Проверить версию", NOTIFICATION)
        self.assertNotIn("REQUEST_CHECK", NOTIFICATION)
        self.assertIn('"Предложить"', NOTIFICATION)
        self.assertIn('"Загрузить"', NOTIFICATION)

    def test_required_a1_404_gates_and_draft_asset_are_in_existing_workflows(self):
        self.assertIn("test_a1_392_fileinfo_publisher_id_status_buttons.py", OWNER_WORKFLOW)
        self.assertIn("test_a1_393_presence_state_ui_stability.py", OWNER_WORKFLOW)
        self.assertIn("test_a1_396_upper_level_song_identity_promo_passport.py", OWNER_WORKFLOW)
        self.assertIn("test_a1_397_song_identity_correlation.py", OWNER_WORKFLOW)
        self.assertIn("NativeCurrentSongTest.java", OWNER_WORKFLOW)
        self.assertIn("webpanel-current-song.test.mjs", OWNER_WORKFLOW)
        self.assertIn("CELIKOM-A1-404-CURRENT-SONG-UI-HONOR50-20261214.apk", OWNER_WORKFLOW)
        self.assertIn("[build-only-a1-404]", OWNER_WORKFLOW)
        self.assertIn("--draft", OWNER_WORKFLOW)
        self.assertIn("NativeCurrentSongTest.java", WORKFLOW)
        self.assertIn("test_a1_393_presence_state_ui_stability.py", WORKFLOW)
        self.assertIn("test_a1_397_song_identity_correlation.py", WORKFLOW)


if __name__ == "__main__":
    unittest.main()
