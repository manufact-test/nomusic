#!/usr/bin/env python3
"""A1-478: bounded Stop-only revocation of exact own mutated FileInfo DTO.

Not a player/cache flush; the actual acoustic benefit requires HONOR 50 testing.
"""
import subprocess
import unittest
from pathlib import Path

ROOT=Path(__file__).resolve().parents[3]
JAVA=ROOT/"android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness"
GOLDEN="8bd2a7cc278f32ded8a262bb14a4026bf42847b7"
START_REF="76f05ec0e764198517a8205562d797482c2ea468"
BRANCH="experiment/android-a1-478-stop-dto-revoke-v24025603-20261219"

def source(name):
    return (JAVA/name).read_text(encoding="utf-8")

class StopDtoRevoke(unittest.TestCase):
    def test_exact_golden_audio_and_start_helper_untouched(self):
        for name in (
            "CelikoFileInfoResponsePatcher.java","NativeOwnerControlPlane.java",
            "CelikoCipherPassthrough.java","FileInfoGrantCache.java",
            "NativeFileInfoReplacementPolicy.java","NativeRendererStreamEvidence.java",
            "FckResponseConstructorContract.java","FckResponseBodyContract.java",
            "FileInfoPlaybackCorrelation.java","NativePublisherTransport.java"):
            with self.subTest(name=name):
                expected=subprocess.check_output(
                    ["git","show",f"{GOLDEN}:{(JAVA/name).relative_to(ROOT)}"],
                    cwd=ROOT)
                self.assertEqual((JAVA/name).read_bytes(),expected)
        for name in ("CelikomOwnedRestartRequest.java",
                     "CelikomRestartTrampolineActivity.java"):
            with self.subTest(name=name):
                expected=subprocess.check_output(
                    ["git","show",f"{START_REF}:{(JAVA/name).relative_to(ROOT)}"],
                    cwd=ROOT)
                self.assertEqual((JAVA/name).read_bytes(),expected)

    def test_stop_after_mode_revocation_and_race_neutralization(self):
        w=source("ExitCallsiteWitness.java")
        s=w.split('CelikoFileInfoResponsePatcher.Result patch =',1)[1]
        self.assertIn("MODE_TRANSITION_RESPONSE_RESTORE.noteSuccessfulPatch(body);",s)
        self.assertIn("if(!owner.enabled() || owner.ownerEpoch()!=patchOwnerEpoch)",s)
        self.assertIn("CelikoFileInfoResponsePatcher.restorePreviouslyPatched(body);",s)
        self.assertLess(s.index("MODE_TRANSITION_RESPONSE_RESTORE.noteSuccessfulPatch(body);"),
                        s.index("if(!owner.enabled() || owner.ownerEpoch()!=patchOwnerEpoch)"))
        section=w.split('@Override public void stop() {',1)[1].split(
            '@Override public void restore() {',1)[0]
        self.assertLess(section.index("control.stop();"),
                        section.index("MODE_TRANSITION_RESPONSE_RESTORE.restoreAtStop()"))
        self.assertIn('"AUDIO_FILEINFO_MODE_REVOKE","OWNER_STOP"',section)
        self.assertNotIn("stopExactCurrentPlayer",section)
        self.assertNotIn("seekTo(",section)
        self.assertNotIn("clearCache(",section)
        self.assertIn("NO_CURRENT_PLAYER_RESELECT",section)

    def test_bounded_identity_guard_and_only_own_snapshots(self):
        h=source("ModeTransitionResponseRestore.java")
        self.assertIn("MAX_RETAINED_BODIES=64",h)
        self.assertIn("WeakReference<Object>",h)
        self.assertIn("present==body",h)
        self.assertIn("CelikoFileInfoResponsePatcher.restorePreviouslyPatched(body)",h)
        for forbidden in ("stop(", "seek(", "MediaSource", "DataSource",
                          "FileOutputStream", "delete(", "clearCache", "audioUrl"):
            self.assertNotIn(forbidden,h)
        self.assertIn("MAX_ORIGINAL_SNAPSHOTS=64",source("CelikoFileInfoResponsePatcher.java"))
        self.assertIn("if(ourValues)",source("CelikoFileInfoResponsePatcher.java"))

    def test_one_private_branch_update_only_lock(self):
        pack=(ROOT/"android/native-yandex-hooklab/ci/owner_2025_lspatch2_namespaced_clone_arm13.py").read_text(encoding="utf-8")
        self.assertIn(f'A1_478_RESTART_BRANCH="{BRANCH}"',pack)
        self.assertIn("(A1_478_RESTART_BRANCH, 24025603)",pack)
        self.assertIn('os.getenv("CELIKOM_A1_ALLOW_FRESH_INSTALL")!="0"',pack)

if __name__=="__main__":
    unittest.main()
