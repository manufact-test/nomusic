#!/usr/bin/env python3
"""A1-477: passive Exo evidence survives Start PID reset; no sound claim.

Static source-contract gate: the newest process's RAM first reads must enter
the existing private mode file at the authorized UI diagnostic export, BEFORE
the export snapshots that file. Audio/Start/Stop hot paths are not mutated.
"""
from pathlib import Path
import subprocess
import unittest

ROOT=Path(__file__).resolve().parents[3]
MOD=ROOT/"android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness"
GOLDEN="8bd2a7cc278f32ded8a262bb14a4026bf42847b7"
BRANCH="experiment/android-a1-477-source-read-export-v24025603-20261219"

def source(name):
    return (MOD/name).read_text(encoding="utf-8")

class ModeSourceExportContract(unittest.TestCase):
    def test_only_ui_flushes_new_process_source_reads(self):
        witness=source("ExitCallsiteWitness.java")
        trace=source("CelikomModeSwitchTrace.java")
        method=witness.split(
            "private void exportDiagnosticReport(Activity activity,boolean serverVerifiedAdmin)",1
        )[1].split("private ",1)[0]
        self.assertIn("recordSourceEvidenceAtExport(", method)
        self.assertIn("MODE_TRANSITION_READ_WITNESS.drainForModeBoundary()",method)
        self.assertLess(method.index("recordSourceEvidenceAtExport("),
                        method.index("saveDiagnosticReportToDownloads(activity)"))
        self.assertIn("static void recordSourceEvidenceAtExport(",trace)
        self.assertIn('recordSourceEvidence(context,events,"OWN_UI_EXPORT")',trace)
        self.assertIn("A1_476_DURABLE_SOURCE_READ",trace)
        self.assertIn('origin="+origin+";error="+event',trace)

    def test_open_read_witness_is_bounded_and_never_mutates_audio(self):
        read=source("ModeTransitionSourceReadWitness.java")
        self.assertIn("source.recordedOpens<3",read)
        self.assertIn("source.lastRecordedEpoch!=ownerEpoch",read)
        self.assertIn("source.lastRecordedGeneration!=source.selectionGeneration",read)
        self.assertIn("source.patchOrdinal",read)
        self.assertIn('source.patchEpoch',read)
        self.assertIn('exactlyPatched(actualUc2Uri)',read)
        self.assertIn("WeakReference<Object>",read)
        self.assertNotIn(".stop(",read)
        self.assertNotIn(".seek",read)
        self.assertNotIn("MediaItem",read)
        self.assertNotIn("FileOutputStream",read)
        self.assertNotIn("AudioTrack",read)

    def test_original_golden_audio_and_start_helper_are_not_changed(self):
        for name in (
            "CelikoFileInfoResponsePatcher.java","NativeOwnerControlPlane.java",
            "CelikoCipherPassthrough.java","FileInfoGrantCache.java",
            "NativeFileInfoReplacementPolicy.java","NativeRendererStreamEvidence.java",
            "CelikomOwnedRestartRequest.java","CelikomRestartTrampolineActivity.java"
        ):
            with self.subTest(name=name):
                current=(MOD/name).read_bytes()
                if name.startswith("CelikomOwnedRestart") or name.startswith("CelikomRestart"):
                    old=subprocess.check_output(
                        ["git","show",
                         "experiment/android-a1-476-convergence-source-proof-v24025602-20261219:"
                         + str((MOD/name).relative_to(ROOT))],
                        cwd=ROOT)
                else:
                    old=subprocess.check_output(["git","show",
                        f"{GOLDEN}:{(MOD/name).relative_to(ROOT)}"],cwd=ROOT)
                self.assertEqual(current,old)

    def test_packer_has_exact_experimental_update_only_lock(self):
        packer=(ROOT/"android/native-yandex-hooklab/ci/owner_2025_lspatch2_namespaced_clone_arm13.py").read_text()
        self.assertIn(f'A1_477_RESTART_BRANCH="{BRANCH}"',packer)
        self.assertIn("(A1_477_RESTART_BRANCH, 24025603)",packer)
        self.assertIn('os.getenv("CELIKOM_A1_ALLOW_FRESH_INSTALL")!="0"',packer)

if __name__=="__main__":
    unittest.main()
