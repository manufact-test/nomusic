#!/usr/bin/env python3
"""A1-481 exact scope gate: preserve v24025606 audio and protected GOLDEN core."""
from pathlib import Path
import subprocess
import unittest

ROOT=Path(__file__).resolve().parents[3]
JAVA=ROOT/"android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness"
GOLDEN="8bd2a7cc278f32ded8a262bb14a4026bf42847b7"
BASE="43204f7e548223ce0686a9b7b5d05f72c9814e5e"
PREFIX="android/native-yandex-hooklab/exit-callsite-witness-module/"
PROTECTED=(
    "CelikoFileInfoResponsePatcher.java","CelikoCipherPassthrough.java",
    "FileInfoGrantCache.java","NativeFileInfoReplacementPolicy.java",
    "FckResponseConstructorContract.java","FckResponseBodyContract.java",
    "FileInfoPlaybackCorrelation.java","NativeRendererStreamEvidence.java",
    "NativePublisherTransport.java","NativeModeAudioCacheKeyScope.java",
    "NativeFileInfoUrlCapture.java","CelikomModeBootstrapLease.java",
    "CelikomOwnedRestartRequest.java","ModeTransitionSourceReadWitness.java",
    "NativeOwnerControlPlane.java","NativeCustomerUpload.java",
    "NativeCurrentSong.java",
)

class A1481Contract(unittest.TestCase):
    def test_audio_files_byte_identical_to_installed_source(self):
        for name in PROTECTED:
            with self.subTest(name=name):
                rel=(JAVA/name).relative_to(ROOT)
                expected=subprocess.check_output(["git","show",f"{BASE}:{rel}"],cwd=ROOT)
                self.assertEqual((JAVA/name).read_bytes(),expected)
    def test_golden_nine_byte_identical(self):
        for name in PROTECTED[:9]:
            with self.subTest(name=name):
                rel=(JAVA/name).relative_to(ROOT)
                expected=subprocess.check_output(["git","show",f"{GOLDEN}:{rel}"],cwd=ROOT)
                self.assertEqual((JAVA/name).read_bytes(),expected)
    def test_whitelisted_changes_since_actual_handoff(self):
        changed=set(subprocess.check_output(
            ["git","diff","--name-only",BASE,"HEAD"],cwd=ROOT,text=True).splitlines())
        allow={
            PREFIX+"app/src/main/java/pro/celikom/a1exitwitness/NativeCelikomWebPanel.java",
            PREFIX+"app/src/main/java/pro/celikom/a1exitwitness/NativeA1481ForensicJournal.java",
            PREFIX+"app/src/main/java/pro/celikom/a1exitwitness/ExitCallsiteWitness.java",
            PREFIX+"tests/webpanel-current-song.test.mjs",
            "android/native-yandex-hooklab/ci/owner_2025_lspatch2_namespaced_clone_arm13.py",
            "android/native-yandex-hooklab/ci/test_a1_481_combined_source_contract.py",
            "android/native-yandex-hooklab/ci/test_a1_393_presence_state_ui_stability.py",
            "android/native-yandex-hooklab/ci/test_a1_397_song_identity_correlation.py",
            ".github/workflows/android-a1-481-combined-ui-forensic-private.yml",
            "docs/android/CELIKOM-ANDROID-APK-VERSION-CHANGELOG-ROLLBACK-LEDGER.md",
            "docs/android/A1-481-IMPLEMENTATION-AND-DEVICE-TEST-20261220.md",
        }
        self.assertFalse(changed-allow,"UNREVIEWED_FILES:"+repr(changed-allow))
    def test_exact_owner_build_pin(self):
        p=(ROOT/"android/native-yandex-hooklab/ci/owner_2025_lspatch2_namespaced_clone_arm13.py").read_text()
        self.assertIn('A1_481_BRANCH="work/android-a1-481-ui-forensic-stop-start-20261220"',p)
        self.assertIn("(A1_481_BRANCH, 24025607)",p)
        self.assertIn('os.getenv("CELIKOM_A1_ALLOW_FRESH_INSTALL")!="0"',p)
        self.assertIn("UPDATE_EXISTING",p)
    def test_readonly_diagnostic_and_ui_guards(self):
        panel=(JAVA/"NativeCelikomWebPanel.java").read_text()
        hook=(JAVA/"ExitCallsiteWitness.java").read_text()
        journal=(JAVA/"NativeA1481ForensicJournal.java").read_text()
        self.assertIn('canOpenStatusPanel=hasTrack&&allowedSigned',panel)
        self.assertIn('Версия уже на проверке',panel)
        self.assertIn('adminRequestSerial',panel)
        self.assertIn('NativeA1481ForensicJournal.mainLaunch(app)',hook)
        self.assertIn('NativeA1481ForensicJournal.export(context,output)',hook)
        self.assertIn('UNPROVEN_NO_SELECTED_SOURCE_TO_DECODER_JOIN',journal)
        self.assertIn('MAX_LINES=18',journal)
        self.assertNotIn('delete(',journal)
        for stable in ('installA1480ExactAudioCacheKeyFactory(loader);',
                       'NativeModeAudioCacheKeyScope.scopedKey(',
                       'SOURCE_FIRST_BATCH_READ_ONLY = true'):
            self.assertIn(stable,hook)
if __name__=="__main__":unittest.main()
