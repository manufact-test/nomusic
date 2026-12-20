#!/usr/bin/env python3
"""A1-472 fail-closed restart forensics: never confuse helper launch with process restart.

Static regression test. It cannot certify HONOR 50 audio or restart success.
"""
from pathlib import Path
import subprocess
import unittest

ROOT = Path(__file__).resolve().parents[3]
JAVA = ROOT / "android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness"
BUILDER = ROOT / "android/native-yandex-hooklab/ci/owner_2025_lspatch2_namespaced_clone_arm13.py"
GOLDEN = "8bd2a7cc278f32ded8a262bb14a4026bf42847b7"

class RestartForensicsContract(unittest.TestCase):
    def source(self, name):
        return (JAVA / name).read_text(encoding="utf-8")

    def test_exact_golden_audio_bytes_unchanged(self):
        names = (
            "CelikoFileInfoResponsePatcher.java", "NativeOwnerControlPlane.java",
            "CelikoCipherPassthrough.java", "FileInfoGrantCache.java",
            "NativeFileInfoReplacementPolicy.java", "FckResponseConstructorContract.java",
            "FckResponseBodyContract.java", "FileInfoPlaybackCorrelation.java",
            "NativeRendererStreamEvidence.java", "NativePublisherTransport.java",
        )
        for name in names:
            with self.subTest(name=name):
                approved = subprocess.check_output(
                    ["git", "show", f"{GOLDEN}:{JAVA.relative_to(ROOT) / name}"],
                    cwd=ROOT,
                )
                self.assertEqual((JAVA / name).read_bytes(), approved)

    def test_bounded_helper_ack_and_non_destructive_watchdog(self):
        req = self.source("CelikomOwnedRestartRequest.java")
        helper = self.source("CelikomRestartTrampolineActivity.java")
        assert "putLong(\"helper_ack_token\", nonce)" in helper
        assert 'note("HELPER_ONCREATE_ACK")' in helper
        assert '"HELPER_NO_ONCREATE_ACK"' in req
        assert '"HELPER_ACK_MAIN_STILL_ALIVE"' in req
        assert '}, 3000L);' in req
        assert "getLong(\"helper_ack_token\", -1L)" in req
        assert 'requestAfterExplicitAuthorizedStart' in req
        assert 'return "OWN_FOREGROUND_RESTART_REQUESTED";' in req
        self.assertIn('if (Process.myPid() != requestPid) return;', req)
        self.assertNotIn("audibleRequested", req + helper)
        self.assertNotIn("forceStopPackage", req + helper)

    def test_exact_exit_attribution_not_generic_other_clone(self):
        witness = self.source("ExitCallsiteWitness.java")
        self.assertIn('(PACKAGE + ":celikom_restart").equals(process)', witness)
        self.assertIn('"OWN_RESTART_HELPER"', witness)
        self.assertIn('"OWN_HELPER_EXIT_IDENTITY"', witness)
        self.assertIn('"OWN_HELPER_EXIT_REASON"', witness)
        self.assertIn('"OWN_HELPER_EXIT_REQUEST_JOIN"', witness)
        self.assertIn('"NOT_FOUND_TOP_12"', witness)
        self.assertNotIn("info.getTraceInputStream()", witness)

    def test_exact_471_472_build_lock_and_no_audio_mutation(self):
        src = BUILDER.read_text(encoding="utf-8")
        self.assertIn('RESTART_BRANCH="experiment/android-a1-471-switch-diagnostic-v24025596-20261219"', src)
        self.assertIn('A1_472_RESTART_BRANCH="experiment/android-a1-472-switch-restart-forensics-v24025598-20261219"', src)
        self.assertIn('(RESTART_BRANCH, 24025596)', src)
        self.assertIn('(A1_472_RESTART_BRANCH, 24025598)', src)
        changed = subprocess.check_output(
            ["git", "diff", "--name-only", GOLDEN, "HEAD", "--", str(JAVA.relative_to(ROOT))],
            cwd=ROOT, text=True,
        ).splitlines()
        allow = {
            str(JAVA.relative_to(ROOT) / name)
            for name in (
                "ExitCallsiteWitness.java", "NativeCelikomWebPanel.java",
                "CelikomOwnedRestartRequest.java", "CelikomRestartTrampolineActivity.java",
                "CelikomModeSwitchTrace.java", "DiagnosticSessionBuffer.java",
                "DiagnosticFileSnapshot.java"
            )
        }
        # Only A1-476 may add one passive read witness on top of the exact
        # A1-472 protected list; legacy/golden branches remain unchanged.
        import os
        if os.getenv("GITHUB_REF_NAME") in {
            "experiment/android-a1-476-convergence-source-proof-v24025602-20261219",
            "experiment/android-a1-477-source-read-export-v24025603-20261219",
            "experiment/android-a1-478-stop-dto-revoke-v24025603-20261219"
        }:
            allow.add(str(JAVA.relative_to(ROOT) / "ModeTransitionSourceReadWitness.java"))
        if os.getenv("GITHUB_REF_NAME") == "experiment/android-a1-478-stop-dto-revoke-v24025603-20261219":
            allow.add(str(JAVA.relative_to(ROOT) / "ModeTransitionResponseRestore.java"))
        self.assertEqual(set(changed), allow)

if __name__ == "__main__":
    unittest.main()
