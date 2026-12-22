from __future__ import annotations

import unittest
from pathlib import Path

BASE = Path(__file__).resolve().parents[1]
APP = BASE / "exit-callsite-witness-module" / "app" / "src" / "main" / "java" / "pro" / "celikom" / "a1exitwitness"
EXIT = (APP / "ExitCallsiteWitness.java").read_text(encoding="utf-8")
OWNER = (APP / "NativeOwnerControlPlane.java").read_text(encoding="utf-8")
PANEL = (APP / "NativeCelikomWebPanel.java").read_text(encoding="utf-8")
SONG = (APP / "NativeCurrentSong.java").read_text(encoding="utf-8")
PROXY = (APP / "PublisherTrackIdProxyContract.java").read_text(encoding="utf-8")
CURRENT_TEST = (BASE / "tests" / "src" / "pro" / "celikom" / "a1exitwitness" / "NativeCurrentSongTest.java").read_text(encoding="utf-8")


class A1392FileInfoPublisherIdStatusButtonsTests(unittest.TestCase):
    def proxy_install(self):
        return EXIT.split(
            "private synchronized void installPublisherTrackIdProxyWitness", 1
        )[1].split(
            "private synchronized void installNativeTrackSourceContinuityWitness", 1
        )[0]

    def remember_file_info(self):
        return EXIT.split(
            "rememberFileInfoRequestTrackId(Object value)", 1
        )[1].split(
            "private PublisherFileInfoRevisionJoin.Context", 1
        )[0]

    def status_method(self):
        return EXIT.split(
            "private void refreshCustomerSongStatus(boolean force,", 1
        )[1].split(
            "private synchronized void installCustomerNotificationIntentHook", 1
        )[0]

    def panel_method(self):
        return PANEL.split("private void publishSongState(", 1)[1].split(
            "private void snapshot()", 1
        )[0]

    def test_proxy_hook_resolves_actual_file_info_interface_class(self):
        install = self.proxy_install()
        self.assertIn("PublisherTrackIdProxyContract.findApiRoot(", install)
        self.assertIn("com.yandex.music.shared.player.content.remote.fileinfo.FileInfoApi", install)
        self.assertIn("hookConcretePublisherTrackIdProxy(", install)
        self.assertNotIn("Class.forName(", install)
        self.assertIn("collectApiRoots", PROXY)
        self.assertIn("ambiguous", PROXY)
        self.assertIn("values[known.trackArgumentIndex]", EXIT)
        self.assertIn("rememberFileInfoRequestTrackId(", EXIT)

    def test_file_info_argument_uses_exact_request_and_strict_join_gate(self):
        capture = self.remember_file_info()
        self.assertRegex(capture, r"recentFileInfoRequests\.recordAndGet\(")
        self.assertIn("requestMetadataSequence", capture)
        self.assertIn("requestCallbackSequence", capture)
        self.assertIn("requestMetadataCallbackSequence", capture)
        self.assertIn("STAGE_B_AUDIO.onPublisherAnnotatedTrackId(recorded)", capture)
        self.assertRegex(capture, r"recentFileInfoRequests\.recordAndGet\(")
        self.assertIn("requestSong==null?-1L:requestSong.revision", capture)
        self.assertNotIn("recordUiActionCandidate", SONG)
        self.assertNotIn("UI_ACTION_CANDIDATES", SONG)
        self.assertNotIn("uiActionPublicTrackIdForRevision", SONG)
        self.assertNotIn("setUiActionPublisherTrackId", capture)
        self.assertRegex(capture, r"bindPendingFileInfoRequestTrackId\(\s*requestSong,requestSession,null,recorded.sequence\)")
        self.assertNotIn("publisherTrackId.equals(current.id)", EXIT)
        binding = EXIT.split(
            "private boolean bindPendingFileInfoRequestTrackId(", 1
        )[1].split("private void discardPendingFileInfoRequestsForMediaSession(", 1)[0]
        self.assertIn("claimForCurrentMetadata(session,metadataSequence", binding)
        self.assertNotIn("claimForNextMetadata(", binding)
        self.assertIn("previousPublisherTrackId", binding)
        self.assertIn("publisherTrackIdForRevision(", binding)
        self.assertIn("current.id.equals(selectedMetadata.id)", binding)
        self.assertLess(binding.index("joinPublisherFileInfoRequest"), binding.index("setPublisherTrackId"))
        self.assertGreater(binding.rindex("joinPublisherFileInfoRequest"), binding.index("setPublisherTrackId"))
        self.assertIn("restorePending", binding)
        self.assertIn("clearPublisherTrackIdIfExact", binding)
        self.assertIn("markBound(", binding)
        correlation = SONG.split(
            "static final class PublisherFileInfoRevisionCorrelation", 1
        )[1].split("static final class Snapshot", 1)[0]
        current_claim = correlation.split("synchronized Request claimForCurrentMetadata", 1)[1].split("synchronized Request claimForNextMetadata", 1)[0]
        next_claim = correlation.split("synchronized Request claimForNextMetadata", 1)[1].split("synchronized boolean markBound", 1)[0]
        self.assertIn("request.metadataCallbackSequence==currentMetadataCallbackSequence", current_claim)
        self.assertNotIn("request.callbackSequence==request.metadataCallbackSequence", current_claim)
        self.assertIn("currentPublisherTrackId.equals(request.publisherTrackId)", current_claim)
        self.assertIn("request.publisherTrackId.equals(previousPublisherTrackId)", next_claim)
        self.assertIn("currentPublisherTrackId!=null", next_claim)
        self.assertIn("request.metadataSequence+1L!=metadataSequence", next_claim)
        self.assertIn("request.callbackSequence<=request.metadataCallbackSequence", next_claim)
        self.assertIn("request.callbackSequence>=currentCallbackSequence", next_claim)
        self.assertIn("request.metadataCallbackSequence>=currentMetadataCallbackSequence", next_claim)
        self.assertIn("if(request.metadataSequence<metadataSequence)", current_claim)
        self.assertIn("request.pending=false;request.boundRevision=-1L;continue;", current_claim)
        self.assertIn("previousPublisherTrackId=previousSession==session", EXIT)
        self.assertIn("candidates.size()!=1", correlation)
        self.assertIn("request.ownerEpoch!=ownerEpoch", correlation)
        self.assertIn("prefetchOwner.warmFileInfoGrantFromPublisherTrackId(", EXIT)
        self.assertNotIn("recentFileInfoRequests.hasRecent(digest,", EXIT)
        self.assertIn("fileInfoRequestForResponse(response)", EXIT)
        self.assertIn("trackId.equals(exactRequest.publisherTrackId)", EXIT)

    def test_owner_uses_revision_bound_publisher_id_and_keeps_digest_revision_correlation(self):
        helper = OWNER.split(
            "String currentPublisherTrackIdForRevision(long metadataRevision)", 1
        )[1].split("boolean hasFreshFileInfoGrant(", 1)[0]
        self.assertIn("ExitCallsiteWitness.customerPublisherTrackIdForRevision(", helper)
        self.assertIn("ownerEpoch!=epoch.get()", helper)
        self.assertNotIn("fileInfoRequestRevision.forPublisherTrackId(exactTrackId)", helper)
        self.assertNotIn("NativeCurrentSong.grantRevisionForCurrentSong(", helper)
        self.assertIn("fileInfoRequestRevision.forPublisherTrackId(trackId)", OWNER)
        self.assertNotIn("bridge.currentPublisherTrackIdForUi()", helper)

    def test_legacy_audio_uses_publisher_but_window_uses_displayed_song_id(self):
        status = self.status_method()
        self.assertIn("control.currentPublisherTrackIdForRevision(pinned.revision)", status)
        self.assertIn('track_id="+publisherTrackId', status)
        self.assertNotIn('track_id="+pinned.id', status)
        panel = self.panel_method()
        self.assertIn("publisherTrackIdForState(state)", panel)
        self.assertNotIn("control.currentPublisherTrackIdForRevision(song.revision)", panel)
        self.assertIn("state.publicTrackId()", PANEL)
        self.assertIn("String publicTrackId()", SONG)
        self.assertIn("String uiActionPublicTrackId() { return publicTrackId(); }", SONG)
        self.assertIn("publisherTrackIdOwnerEpoch==ownerEpoch", SONG)
        self.assertIn("windowPresence.observe(song==null?null:song.id,publisherTrackId", panel)
        self.assertNotIn("control.hasFreshFileInfoGrant(publisherTrackId,song.revision)", panel)
        self.assertNotIn("control.hasVerifiedCurrentTrackReplacement(publisherTrackId)", panel)
        self.assertNotIn("hasFreshFileInfoGrant(song.id", panel)
        self.assertNotIn("hasVerifiedCurrentTrackReplacement(song.id", panel)

    def test_publisher_id_is_internal_data_track_id_and_never_visible_text(self):
        panel = self.panel_method()
        self.assertIn('"trackId",publisherTrackId==null?"":publisherTrackId', panel)
        self.assertIn("track.dataset.trackId=displayedTrackId", PANEL)
        self.assertIn("publisherTrackIdOwnerEpoch", PANEL)
        self.assertIn("currentSongState.id", PANEL)
        self.assertNotIn('text("[data-track-id]"', PANEL)
        self.assertIn("final String publisherTrackId;", SONG)
        self.assertIn("publisherTrackIdRevision", SONG)
        self.assertNotIn("UI_ACTION_CANDIDATES", SONG)
        self.assertIn("String publicTrackId()", SONG)

    def test_stale_revision_owner_epoch_and_logout_clear_the_publisher_id(self):
        self.assertIn("clearPublisherTrackIdLocked();", SONG)
        self.assertNotIn("UI_ACTION_CANDIDATES", SONG)
        self.assertIn("invalidatePublisherTrackIdForOwnerEpoch", EXIT)
        self.assertIn("publisherTrackIdOwnerEpoch!=ownerEpoch", SONG)
        self.assertIn("logout clears the current publisher ID", CURRENT_TEST)
        self.assertIn("metadata revision change clears the previous publisher ID", CURRENT_TEST)

    def test_unbound_fileinfo_candidates_never_become_public_ui_or_admin_identity(self):
        self.assertNotIn("UI_ACTION_CANDIDATES", SONG)
        self.assertNotIn("recordUiActionCandidate", SONG)
        self.assertIn("String uiActionPublicTrackId() { return publicTrackId(); }", SONG)
        self.assertIn('NativeYandexTrackLink.publicTrackId("93")==null', CURRENT_TEST)
        self.assertIn("unbound FileInfo candidate", CURRENT_TEST)

    def test_status_and_cta_require_the_same_source_bound_public_id(self):
        publisher = PANEL.split(
            "private static String publisherTrackIdForState", 1
        )[1].split("private String publisherForAction", 1)[0]
        self.assertIn("state.hasPublisherIdentity()", publisher)
        self.assertIn("NativeYandexTrackLink.publicTrackId(state.publisherTrackId)", publisher)
        self.assertIn("state.publicTrackId()", publisher)
        action = PANEL.split(
            "private String publisherForAction", 1
        )[1].split("private boolean matchesPublisherForAction", 1)[0]
        self.assertNotIn("windowPresence.publisherForStatus", action)
        panel = self.panel_method()
        self.assertNotIn("windowPresence.publisherForStatus", panel)
        status = PANEL.split(
            "private String windowVersionStatus", 1
        )[1].split("private boolean canSuggestWindow", 1)[0]
        self.assertIn("statusForCurrentIdentity", status)
        self.assertIn("selectedVersionStatus", status)
        presence = (APP / "NativeWindowSongPresence.java").read_text(encoding="utf-8")
        self.assertIn('!hasCurrentPublicId&&("approved".equals(status)||"pending".equals(status))', presence)

    def test_metadata_resolver_id_is_status_only_and_request_requires_public_track_id(self):
        presence = (APP / "NativeWindowSongPresence.java").read_text(encoding="utf-8")
        self.assertIn("Status-only lookup identity", presence)
        action = PANEL.split(
            "private String publisherForAction", 1
        )[1].split("private boolean matchesPublisherForAction", 1)[0]
        self.assertNotIn("windowPresence.publisherForStatus", action)
        self.assertIn("NativeYandexTrackLink.publicTrackId(input)", OWNER)
        self.assertIn("if(trackId==null", OWNER)

    def test_1002_controls_keep_only_upload_and_suggest_visible(self):
        html = PANEL.split('private static final String ORIGINAL_HTML = "', 1)[1].split(
            '";\\n\\n    private static final String NATIVE_JS', 1
        )[0]
        self.assertNotIn('data-action=\\\\"restore\\\\"', html)
        self.assertNotIn("Вернуть оригинал", html)
        upload = html.index('data-action=\\\\"add\\\\"')
        suggest = html.index('data-action=\\\\"suggest\\\\"')
        self.assertLess(upload, suggest)
        self.assertIn('data-action=\\\\"start\\\\"', html)
        self.assertIn('data-action=\\\\"stop\\\\"', html)

    def test_existing_status_rules_still_control_both_actions(self):
        for status in ('"approved"', '"pending"', '"none"'):
            self.assertIn(status, CURRENT_TEST)
        self.assertIn("!state.state().canSuggest()", CURRENT_TEST)
        self.assertIn("!state.state().canUpload()", CURRENT_TEST)
        self.assertIn("state.state().canSuggest()&&state.state().canUpload()", CURRENT_TEST)


if __name__ == "__main__":
    unittest.main()
