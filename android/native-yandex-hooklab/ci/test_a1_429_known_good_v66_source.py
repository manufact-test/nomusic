"""A1-429 recovery: pin actual owner-audible v24025566 runtime, not speculative Start patches.

This test checks byte-for-byte Git blob identity of the three restored runtime
files and the historical button state. Passing is NOT acoustic acceptance.
"""
from __future__ import annotations

import hashlib
import unittest
from pathlib import Path

REPO = Path(__file__).resolve().parents[3]
JAVA = (REPO / "android/native-yandex-hooklab/exit-callsite-witness-module/"
        "app/src/main/java/pro/celikom/a1exitwitness")

# Exact Git blob SHA-1 from owner-audible source commit
# be10fb04cb34b9a1d2ddef3569c7960f886e1a81.
KNOWN_GOOD = {
    "ExitCallsiteWitness.java": "fe95cae8f2c8c5dbc30917aa5b1c7491938a5f36",
    "NativeCelikomWebPanel.java": "6ab924300f0bd45512af94a0e2d64481f30f5c5b",
    "NativeCelikomNotification.java": "03dca7398d1ab42c543d3e61f85dd90e365972ee",
}


class A1429KnownAudibleSource(unittest.TestCase):
    def test_exact_owner_audible_three_file_blob_parity(self):
        for name, expected in KNOWN_GOOD.items():
            with self.subTest(name=name):
                data = (JAVA / name).read_bytes()
                payload = b"blob " + str(len(data)).encode("ascii") + bytes((0,)) + data
                actual = hashlib.sha1(payload).hexdigest()
                self.assertEqual(actual, expected)

    def test_start_stop_buttons_are_original_working_control_logic(self):
        entry = (JAVA / "ExitCallsiteWitness.java").read_text(encoding="utf-8")
        panel = (JAVA / "NativeCelikomWebPanel.java").read_text(encoding="utf-8")
        self.assertIn("ownerManualStartSong=pinned;", entry)
        self.assertIn("requestManualCurrentTrackStart(activity,control,manual);", entry)
        self.assertIn("setMobileManualStop(activity,true);", entry)
        self.assertIn("setMobileManualStop(activity,false);", entry)
        self.assertIn("control.stop(); // Invalidate epoch", entry)
        self.assertIn('if(control.enabled())return "ENABLED";', entry)
        mode_code = entry.split('@Override public String modeStatus()', 1)[1].split(
            '@Override public boolean userStopped()', 1)[0]
        self.assertNotIn('return "ARMED"', mode_code)
        self.assertIn('Режим включён', panel)
        self.assertNotIn('Доступ активен', panel)
        self.assertIn('data-action=\\\"start\\\"', panel)
        self.assertIn('data-action=\\\"stop\\\"', panel)

    def test_fileinfo_patch_and_enforced_scope_remain_present(self):
        entry = (JAVA / "ExitCallsiteWitness.java").read_text(encoding="utf-8")
        self.assertIn("processFckFileInfoResponse(", entry)
        self.assertIn("CelikoFileInfoResponsePatcher.patch(", entry)
        self.assertIn("hasRecentPlaybackFileInfoRequestTrackId(", entry)
        self.assertIn("grantForFileInfoResponse(", entry)
        self.assertNotIn('Mode0_ALWAYS_ACCEPT', entry)


if __name__ == "__main__":
    unittest.main()
