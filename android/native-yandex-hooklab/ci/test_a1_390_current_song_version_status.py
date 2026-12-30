from __future__ import annotations

import unittest
from pathlib import Path

BASE = Path(__file__).resolve().parents[1]
APP = BASE / "exit-callsite-witness-module" / "app" / "src" / "main" / "java" / "pro" / "celikom" / "a1exitwitness"
EXIT = (APP / "ExitCallsiteWitness.java").read_text(encoding="utf-8")
OWNER = (APP / "NativeOwnerControlPlane.java").read_text(encoding="utf-8")
SONG = (APP / "NativeCurrentSong.java").read_text(encoding="utf-8")
PANEL = (APP / "NativeCelikomWebPanel.java").read_text(encoding="utf-8")
CURRENT_TEST = (BASE / "tests" / "src" / "pro" / "celikom" / "a1exitwitness" / "NativeCurrentSongTest.java").read_text(encoding="utf-8")


class A1390CurrentSongVersionStatusTests(unittest.TestCase):
    def test_existing_fileinfo_hook_and_captured_revision_are_preserved(self):
        self.assertIn("values[known.trackArgumentIndex]", EXIT)
        self.assertIn("rememberFileInfoRequestTrackId(", EXIT)
        self.assertIn("recentFileInfoRequestSongRevisions.put(digest,requestRevision)", EXIT)
        self.assertIn("this::recentFileInfoRequestSongRevision", EXIT)
        self.assertNotIn("currentCustomerSongRevisionForTrack", EXIT + OWNER)

    def test_signed_grant_uses_exact_captured_revision_without_id_equality(self):
        self.assertIn("fileInfoRequestRevision.forPublisherTrackId(originalTrackId)", OWNER)
        self.assertIn("fileInfoRequestRevision.forPublisherTrackId(publisherTrackId)", OWNER)
        self.assertIn("NativeCurrentSong.grantRevisionForCurrentSong(", OWNER)
        self.assertRegex(
            OWNER,
            r"long acceptedRequestRevision=\s*fileInfoRequestRevision\.forPublisherTrackId\(originalTrackId\)",
        )
        self.assertRegex(
            OWNER,
            r"acceptedRequestRevision,\s*ExitCallsiteWitness\.customerCurrentSong\(\)",
        )
        self.assertNotIn("customerRevision,ExitCallsiteWitness.customerCurrentSong()", OWNER)
        self.assertIn("fileInfoRequestRevision.forPublisherTrackId(trackId)", OWNER)
        self.assertIn("markCurrentCustomerSongVersionApprovedForRevision", OWNER)
        accepted = OWNER.split("void markCurrentCustomerSongVersionApprovedFromAcceptedGrant", 1)[1]
        accepted = accepted.split("    /**", 1)[0]
        self.assertNotIn("trackId.equals", accepted)
        self.assertIn("requestRevision<0L", SONG)
        self.assertIn("requestRevision!=current.revision", SONG)
        self.assertIn("publisherTrackId.equals(mediaSessionId)", CURRENT_TEST)

    def test_id_row_and_display_field_are_removed_from_panel(self):
        self.assertNotIn("data-track-id", PANEL)
        self.assertNotIn("publisherTrackId", PANEL)
        self.assertNotIn("currentPublisherTrackId", PANEL)
        self.assertNotIn(".track-id{", PANEL)

    def test_existing_state_tests_cover_approved_pending_none_and_both_actions(self):
        for status in ('"approved"', '"pending"', '"none"'):
            self.assertIn(status, CURRENT_TEST)
        self.assertIn("!state.state().canSuggest()", CURRENT_TEST)
        self.assertIn("!state.state().canUpload()", CURRENT_TEST)
        self.assertIn("state.state().canSuggest()&&state.state().canUpload()", CURRENT_TEST)


if __name__ == "__main__":
    unittest.main()
