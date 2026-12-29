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
OWNER_WORKFLOW = (BASE.parents[1] / ".github" / "workflows" / "android-a1-497-owner-private.yml").read_text(encoding="utf-8")
WORKFLOW = (BASE.parents[1] / ".github" / "workflows" / "android-a1-497-owner-update-check.yml").read_text(encoding="utf-8")


class A1393PresenceStateUiStabilityTests(unittest.TestCase):
    @staticmethod
    def between(source: str, start: str, end: str) -> str:
        return source.split(start, 1)[1].split(end, 1)[0]

    def test_file_info_request_uses_exact_current_revision_and_strict_join(self):
        capture = self.between(
            EXIT,
            "rememberFileInfoRequestTrackId(Object value)",
            "private PublisherFileInfoRevisionJoin.Context",
        )
        binding = self.between(
            EXIT,
            "private boolean bindPendingFileInfoRequestTrackId(\n            NativeCurrentSong.Snapshot current,Object session,String previousPublisherTrackId,\n            long triggeringRequestSequence",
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
        self.assertRegex(capture, r"recentFileInfoRequests\.recordAndGet\(")
        self.assertIn("requestMetadataSequence", capture)
        self.assertIn("requestCallbackSequence", capture)
        self.assertIn("requestMetadataCallbackSequence", capture)
        self.assertIn("id,false,capturedAtMs", capture)
        self.assertIn("STAGE_B_AUDIO.onPublisherAnnotatedTrackId(recorded)", capture)
        self.assertIn("bindPendingFileInfoRequestTrackId(", capture)
        self.assertIn("recorded.sequence", capture)
        self.assertIn("claimForCurrentMetadata(session,metadataSequence", binding)
        self.assertNotIn("claimForNextMetadata(", binding)
        self.assertIn("current.id.equals(selectedMetadata.id)", binding)
        self.assertIn("publisherTrackIdForRevision(", binding)
        self.assertIn("joinPublisherFileInfoRequest", binding)
        self.assertLess(binding.index("joinPublisherFileInfoRequest"),
                        binding.index("setPublisherTrackId"))
        self.assertGreater(binding.rindex("joinPublisherFileInfoRequest"),
                           binding.index("setPublisherTrackId"))
        self.assertIn("restorePending", binding)
        self.assertIn("clearPublisherTrackIdIfExact", binding)
        self.assertIn("CURRENT_CUSTOMER_SONG.snapshot()==current", binding)
        self.assertIn("markBound(", binding)
        self.assertIn("currentMetadataCallbackSequence", binding)
        self.assertIn("metadataCallbackNow", binding)
        self.assertIn("previousPublisherTrackId=previousSession==session", publish)
        self.assertIn("bindPendingFileInfoRequestTrackId(after,session,previousPublisherTrackId)", publish)
        current_claim = self.between(
            correlation,
            "synchronized Request claimForCurrentMetadata",
            "synchronized Request claimForNextMetadata",
        )
        next_claim = self.between(
            correlation,
            "synchronized Request claimForNextMetadata",
            "synchronized boolean markBound",
        )
        self.assertIn("request.metadataCallbackSequence==currentMetadataCallbackSequence", current_claim)
        self.assertIn("request.metadataSequence!=metadataSequence", current_claim)
        self.assertIn("request.songRevision!=currentRevision", current_claim)
        self.assertIn("if(request.prefetchProven)continue;", current_claim)
        self.assertIn("if(!request.prefetchProven)continue;", next_claim)
        self.assertIn("request.metadataSequence+1L!=metadataSequence", next_claim)
        self.assertIn("request.callbackSequence<=request.metadataCallbackSequence", next_claim)
        self.assertIn("request.callbackSequence>=currentCallbackSequence", next_claim)
        self.assertIn("request.metadataCallbackSequence>=currentMetadataCallbackSequence", next_claim)
        self.assertNotIn("recentFileInfoRequests.hasRecent(digest,", EXIT)
        self.assertIn("fileInfoRequestForResponse(response)", EXIT)
        self.assertIn("trackId.equals(exactRequest.publisherTrackId)", EXIT)
        self.assertIn("candidates.size()!=1", correlation)
        self.assertIn("request.ownerEpoch!=ownerEpoch", correlation)
    def test_revision_lookup_is_bound_only_after_success_and_current_owner_epoch(self):
        lookup = self.between(
            EXIT,
            "private long recentFileInfoRequestSongRevision(String id)",
            "private static String numericTrackId(Object value)",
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
        self.assertIn('"versionStatusRefreshing",refreshing', publish)
        self.assertIn("latest.stateSequence!=state.stateSequence", publish)

        js = PANEL.split("private static final String NATIVE_JS =", 1)[1]
        render = self.between(js, "function renderCurrentSong", "function accountView")
        self.assertIn("incomingOwnerEpoch<currentOwnerEpoch", render)
        self.assertIn("incomingSequence<currentSequence", render)
        self.assertIn("const displayedTrackId=hasTrack?", render)
        self.assertIn("const refreshing=!!currentSongState.versionStatusRefreshing", render)
        self.assertIn("const effectiveStatus=refreshing?", render)
        self.assertIn("currentSongState.versionStatus", render)
        self.assertIn("const duplicate=!refreshing&&", render)
        self.assertIn(".includes(presence)", render)
        self.assertIn("effectiveStatus===", render)
        self.assertIn("suggestButton.disabled=!canOpenSuggest", render)
        self.assertIn("uploadButton.disabled=!canOpenUpload", render)

    def test_primary_ctas_are_never_hidden_and_only_disabled_by_permissions(self):
        js = PANEL.split("private static final String NATIVE_JS =", 1)[1]
        render = self.between(js, "function renderCurrentSong", "function accountView")
        self.assertIn("suggestButton.hidden=false", render)
        self.assertIn("uploadButton.hidden=false", render)
        self.assertIn("suggestButton.disabled=!canOpenSuggest", render)
        self.assertIn("uploadButton.disabled=!canOpenUpload", render)
        self.assertIn("aria-disabled", render)
        self.assertNotIn("suggestButton.hidden=!canSuggest", render)
        self.assertNotIn("uploadButton.hidden=!canUpload", render)
        # A1-587 preserves one fixed Suggest submit slot; only fresh server proof
        # unlocks it. The two main CTAs remain visibility-stable as before.
        self.assertIn("submit.hidden=!showSubmitSlot", render)
        self.assertIn("submit.style.visibility=",render)
        self.assertIn("const showSubmitSlot=hasTrack&&allowedSigned&&!approved",render)
        self.assertIn("const freshSuggestAllowed=suggestionFreshForSubmit(currentSongState)",render)
        self.assertIn('submit.disabled=!canSuggest||!freshSuggestAllowed||suggestionSubmitting||duplicate||suggestionSubmitted',render)
        self.assertIn('const canOpenSuggest=approvedWaiting?hasTrack&&allowedSigned&&!refreshing:!approved&&(canSuggest||canViewPending)',render)
        self.assertIn('const canOpenUpload=approvedWaiting?hasTrack&&allowedSigned&&!refreshing:!approved&&(canUpload||canViewPending)',render)
        self.assertIn('const approvedPlaybackConfirmed=approved&&currentSongState.approvedAudioPlaybackConfirmed===true',render)
        self.assertIn('if(approvedPlaybackConfirmed){',render)
        self.assertIn("private static final VerifiedContributionDisplayCache VERIFIED_CONTRIBUTION_DISPLAY",PANEL)
        self.assertIn("VERIFIED_CONTRIBUTION_DISPLAY.resolve(",PANEL)
        self.assertIn("if(activePanel!=this)return live;",PANEL)
        self.assertIn("lastVerifiedContributionSong==song",PANEL)
        self.assertIn("lastVerifiedContributionRevision==revision",PANEL)
        self.assertIn("lastVerifiedContributionOwnerEpoch==ownerEpoch",PANEL)
        self.assertIn("java.util.Objects.equals(",PANEL)
        self.assertIn("lastVerifiedContributionAccountScope,live.accountScope",PANEL)
        self.assertIn("revision,ownerEpoch,live.accountScope,0L",PANEL)
        self.assertIn("if(suggestionSubmitting||showSubmitSlot||duplicate||suggestionSubmitted)",render)
        self.assertIn("submit.disabled=!canSuggest||!freshSuggestAllowed",render)
        self.assertNotIn("submit.hidden=!canSuggest",render)
        self.assertNotIn('submit.style.visibility=canSuggest?',render)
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
        self.assertIn('send("admin",json("allowed",false),', snapshot)
        self.assertIn("cachedAdminFor(accountScope)", snapshot)
        self.assertIn("rememberAdminFor(accountScope,allowed)", snapshot)
        self.assertIn("previousAdmin==null?revealOnce:null", snapshot)
        self.assertIn("revealed.compareAndSet(false,true)", snapshot)
        self.assertIn('ui.postDelayed(revealOnce,1800L)', snapshot)
        self.assertIn('previousAdmin==null', snapshot)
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

    def test_required_regressions_remain_in_protected_and_source_only_workflows(self):
        for marker in (
            "test_a1_392_fileinfo_publisher_id_status_buttons.py",
            "test_a1_393_presence_state_ui_stability.py",
            "test_a1_396_upper_level_song_identity_promo_passport.py",
            "test_a1_397_song_identity_correlation.py",
            "NativeCurrentSongTest.java",
            "webpanel-current-song.test.mjs",
        ):
            self.assertIn(marker, OWNER_WORKFLOW)
        self.assertIn("workflow_dispatch:", OWNER_WORKFLOW)
        self.assertNotIn("pull_request:", OWNER_WORKFLOW)
        for marker in (
            "test_a1_392_fileinfo_publisher_id_status_buttons.py",
            "test_a1_393_presence_state_ui_stability.py",
            "test_a1_397_song_identity_correlation.py",
            "test_a1_495_status.py",
            "test_a1_495_status_trace_contract.py",
            "test_a1_497_private_owner_update.py",
            "test_a1_498_ota_diagnostics.py",
            "NativeCurrentSongTest.java",
            "NativeWindowSongPresenceTest.java",
        ):
            self.assertIn(marker, WORKFLOW)
        self.assertIn("source-only checks (no APK)", WORKFLOW)
        self.assertNotIn("assemble", WORKFLOW)
        self.assertNotIn("upload-artifact", WORKFLOW)


if __name__ == "__main__":
    unittest.main()
