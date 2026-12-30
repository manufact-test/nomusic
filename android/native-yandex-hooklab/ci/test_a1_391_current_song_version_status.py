from __future__ import annotations

import unittest
from pathlib import Path

BASE = Path(__file__).resolve().parents[1]
APP = BASE / "exit-callsite-witness-module" / "app" / "src" / "main" / "java" / "pro" / "celikom" / "a1exitwitness"
EXIT = (APP / "ExitCallsiteWitness.java").read_text(encoding="utf-8")
OWNER = (APP / "NativeOwnerControlPlane.java").read_text(encoding="utf-8")
PANEL = (APP / "NativeCelikomWebPanel.java").read_text(encoding="utf-8")
CURRENT_TEST = (BASE / "tests" / "src" / "pro" / "celikom" / "a1exitwitness" / "NativeCurrentSongTest.java").read_text(encoding="utf-8")


class A1391CurrentSongVersionStatusTests(unittest.TestCase):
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

    def test_publisher_id_is_source_bound_and_revision_bound_not_media_session_id(self):
        helper = OWNER.split(
            "String currentPublisherTrackIdForRevision(long metadataRevision)", 1
        )[1].split("boolean hasFreshFileInfoGrant(", 1)[0]
        self.assertIn("bridge.currentPublisherTrackIdForUi()", helper)
        self.assertIn("fileInfoRequestRevision.forPublisherTrackId(exactTrackId)", helper)
        self.assertIn("NativeCurrentSong.grantRevisionForCurrentSong(", helper)
        status = self.status_method()
        self.assertIn("control.currentPublisherTrackIdForRevision(pinned.revision)", status)
        self.assertIn('track_id="+publisherTrackId', status)
        self.assertNotIn('track_id="+pinned.id', status)

    def test_existing_source_change_event_invalidates_then_refreshes_on_main_thread(self):
        package_loaded = EXIT.split(
            "onPackageLoaded(PackageLoadedParam param)", 1
        )[1].split("@Override public void onPackageReady", 1)[0]
        self.assertIn(
            "NATIVE_EARLY_ADMISSION.setCurrentSongUiRefresh(",
            package_loaded,
        )
        self.assertIn("this::scheduleCustomerSongVersionStatusRefresh", package_loaded)
        scheduler = EXIT.split(
            "private void scheduleCustomerSongVersionStatusRefresh()", 1
        )[1].split("private void completeCustomerVersionStatusWaiters", 1)[0]
        self.assertIn("customerVersionStatusRequestSequence.incrementAndGet()", scheduler)
        self.assertIn("new android.os.Handler(Looper.getMainLooper()).post", scheduler)
        self.assertIn("refreshCustomerSongStatus(invalidate)", scheduler)
        file_info = EXIT.split(
            "private boolean rememberFileInfoRequestTrackId(Object value)", 1
        )[1].split("private long recentFileInfoRequestSongRevision", 1)[0]
        self.assertIn("id.equals(NATIVE_EARLY_ADMISSION.currentPublisherTrackIdForUi())", file_info)
        self.assertIn("scheduleCustomerSongVersionStatusRefresh(false)", file_info)

    def test_stale_response_is_guarded_by_sequence_song_revision_publisher_id_and_owner_epoch(self):
        status = self.status_method()
        self.assertIn("requestSequence!=customerVersionStatusRequestSequence.get()", status)
        self.assertIn("pinned.revision!=now.revision", status)
        self.assertIn("control.currentPublisherTrackIdForRevision(now.revision)", status)
        self.assertIn("publisherTrackId.equals(currentPublisherTrackId)", status)
        self.assertIn("customerVersionStatusRequestMediaSessionId", status)
        self.assertIn("requestOwnerEpoch!=customerVersionStatusRequestOwnerEpoch", status)
        self.assertIn("control.ownerEpoch()!=requestOwnerEpoch", status)

    def test_panel_uses_exact_publisher_id_and_does_not_send_it_to_the_ui(self):
        panel = self.panel_method()
        self.assertIn("control.currentPublisherTrackIdForRevision(song.revision)", panel)
        self.assertIn("control.hasFreshFileInfoGrant(publisherTrackId,song.revision)", panel)
        self.assertIn("control.hasVerifiedCurrentTrackReplacement(publisherTrackId)", panel)
        self.assertIn("markCurrentCustomerSongVersionApprovedForRevision", panel)
        self.assertNotIn("hasFreshFileInfoGrant(song.id", panel)
        self.assertNotIn("hasVerifiedCurrentTrackReplacement(song.id", panel)
        self.assertNotIn('"publisherTrackId"', panel)
        self.assertIn('songState.setVersionStatus(song,"unknown")', panel)

    def test_missing_publisher_id_fails_closed_and_old_signed_proof_is_cleared(self):
        status = self.status_method()
        self.assertIn('if(publisherTrackId==null)', status)
        self.assertIn('CURRENT_CUSTOMER_SONG.setVersionStatus(pinned,"unknown")', status)
        self.assertIn("source-generation invalidation clears stale revision-bound approval", CURRENT_TEST)

    def test_existing_state_tests_cover_approved_pending_none_and_both_actions(self):
        for status in ('"approved"', '"pending"', '"none"'):
            self.assertIn(status, CURRENT_TEST)
        self.assertIn("!state.state().canSuggest()", CURRENT_TEST)
        self.assertIn("!state.state().canUpload()", CURRENT_TEST)
        self.assertIn("state.state().canSuggest()&&state.state().canUpload()", CURRENT_TEST)
        self.assertIn("publisherTrackId.equals(mediaSessionId)", CURRENT_TEST)


if __name__ == "__main__":
    unittest.main()
