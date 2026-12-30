#!/usr/bin/env python3
"""A1-435: no speculative audio patch; preserve exact owner-audible v24025565 source.

This is source-parity evidence, NOT proof of sound on an Android device.
"""
from pathlib import Path
import subprocess
import unittest

ROOT = Path(__file__).resolve().parents[3]
JAVA = ROOT / "android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness"

# Exact Git blob IDs obtained read-only from accepted 5ea054478b7e5c360002f9853a290a8d5a584afd.
ACCEPTED_V65 = {
    "ExitCallsiteWitness.java": "5a87dd82f5e4451ca9d1b3d0c014305f44d1ce84",
    "NativeCelikomWebPanel.java": "b02c499b1d9626576b0e790a0510a5379dd99b16",
    "NativeCelikomNotification.java": "03dca7398d1ab42c543d3e61f85dd90e365972ee",
    "NativeOwnerControlPlane.java": "8b30cdfb02258f2c87cc09afdbb2cb2fbe0f6021",
    "CelikoFileInfoResponsePatcher.java": "53bdd1c403a5046f4f1ee9463a6165537072b7f6",
    "NativeRendererStreamEvidence.java": "3cf2e5a98f3c5aaf8a5837b97840f9e0e22cea8e",
    "NativePublisherTransport.java": "d68df0b82d22dd233e907d93273a85336beb012d",
    "NativeWindowSongPresence.java": "a8a2eccf40b2423bc66cdd6048daa7b6c846ad03",
}

class PreButtonRecoveryParity(unittest.TestCase):
    def test_selected_runtime_sources_are_exact_owner_accepted_v65(self):
        for name, expected_blob in ACCEPTED_V65.items():
            with self.subTest(name=name):
                actual = subprocess.check_output(
                    ["git", "hash-object", str(JAVA / name)], cwd=ROOT, text=True
                ).strip()
                self.assertEqual(expected_blob, actual, "STOP: drift from v65 audio/status source")

    def test_button_era_persistent_stop_cannot_override_automatic_start(self):
        witness = (JAVA / "ExitCallsiteWitness.java").read_text(encoding="utf-8")
        self.assertNotIn("manual_stop", witness)
        self.assertNotIn("ownerControlIntentGeneration", witness)
        self.assertIn("autoStartOwnerIfSession(", witness)
        self.assertIn("ownerManualStartSong=pinned;", witness)

    def test_signed_gate_and_approved_status_features_are_present(self):
        witness = (JAVA / "ExitCallsiteWitness.java").read_text(encoding="utf-8")
        panel = (JAVA / "NativeCelikomWebPanel.java").read_text(encoding="utf-8")
        status = (JAVA / "NativeWindowSongPresence.java").read_text(encoding="utf-8")
        self.assertIn("NativeCelikomWebPanel.show(", witness)
        self.assertIn("upload", panel)
        self.assertIn("suggest", panel)
        self.assertIn("APPROVED", status)
        self.assertIn("PENDING", status)
        self.assertIn("NOT_INDEXED", status)

if __name__ == "__main__":
    unittest.main()
