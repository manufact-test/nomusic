#!/usr/bin/env python3
"""A1-482: frozen A1-481 audio path, narrow UI/forensic/branded-helper changes."""
from pathlib import Path
import subprocess
import unittest

ROOT=Path(__file__).resolve().parents[3]
JAVA=ROOT/"android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness"
GOLDEN="8bd2a7cc278f32ded8a262bb14a4026bf42847b7"
BASE="4fbd01d4694b2c59b1806519e6859f49e80d5322"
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

class A1482Contract(unittest.TestCase):
    def test_exact_frozen_audio(self):
        for name in PROTECTED:
            with self.subTest(name=name):
                rel=(JAVA/name).relative_to(ROOT)
                self.assertEqual((JAVA/name).read_bytes(),
                    subprocess.check_output(["git","show",f"{BASE}:{rel}"],cwd=ROOT))
    def test_golden_nine_frozen(self):
        for name in PROTECTED[:9]:
            with self.subTest(name=name):
                rel=(JAVA/name).relative_to(ROOT)
                self.assertEqual((JAVA/name).read_bytes(),
                    subprocess.check_output(["git","show",f"{GOLDEN}:{rel}"],cwd=ROOT))
    def test_whitelist_relative_to_exact_a1_481_head(self):
        changed=set(subprocess.check_output(
            ["git","diff","--name-only",BASE,"HEAD"],cwd=ROOT,text=True).splitlines())
        allow={
            PREFIX+"app/src/main/java/pro/celikom/a1exitwitness/NativeCelikomWebPanel.java",
            PREFIX+"app/src/main/java/pro/celikom/a1exitwitness/NativeA1481ForensicJournal.java",
            PREFIX+"app/src/main/java/pro/celikom/a1exitwitness/CelikomRestartTrampolineActivity.java",
            PREFIX+"tests/webpanel-current-song.test.mjs",
            "android/native-yandex-hooklab/ci/owner_2025_lspatch2_namespaced_clone_arm13.py",
            "android/native-yandex-hooklab/ci/test_a1_393_presence_state_ui_stability.py",
            "android/native-yandex-hooklab/ci/test_a1_397_song_identity_correlation.py",
            "android/native-yandex-hooklab/ci/test_a1_482_status_restart_source_contract.py",
            ".github/workflows/android-a1-482-ui-status-restart-private.yml",
            "docs/android/CELIKOM-ANDROID-APK-VERSION-CHANGELOG-ROLLBACK-LEDGER.md",
            "docs/android/A1-482-UI-FORENSIC-RESTART-OWNER-TEST-20261220.md",
        }
        self.assertFalse(changed-allow,"UNREVIEWED_FILES:"+repr(changed-allow))
    def test_owner_version_update_guards(self):
        src=(ROOT/"android/native-yandex-hooklab/ci/owner_2025_lspatch2_namespaced_clone_arm13.py").read_text()
        self.assertIn('A1_482_BRANCH="work/android-a1-482-ui-status-forensics-restart-cover-20261220"',src)
        self.assertIn("(A1_482_BRANCH, 24025608)",src)
        self.assertIn('os.getenv("CELIKOM_A1_ALLOW_FRESH_INSTALL")!="0"',src)
        self.assertIn("UPDATE_EXISTING",src)
    def test_restored_labels_and_strict_ui_gate(self):
        src=(JAVA/"NativeCelikomWebPanel.java").read_text()
        self.assertIn("Версия песни CELIKOM доступна",src)
        self.assertIn("Версия песни CELIKOM недоступна",src)
        self.assertNotIn("Источник звука уточняется",src)
        self.assertIn("statusIdentityVerified",src)
        self.assertIn("windowPresence.matchesPublisher(song.id,publisherTrackId",src)
        self.assertIn("canOpenSuggest=canSuggest||canViewExisting",src)
        self.assertIn("canOpenUpload=canUpload||canViewExisting",src)
        self.assertIn("suggestButton.disabled=!canOpenSuggest",src)
        self.assertIn("uploadButton.disabled=!canOpenUpload",src)
        self.assertIn('submit.hidden=!canSuggest||suggestDuplicate',src)
        self.assertIn('show("[data-upload-form]",!duplicate&&(canUpload||uploading))',src)
        self.assertIn("adminRequestSerial",src)
        self.assertIn("Подтверждаю права на этот аудиофайл.",src)
    def test_journal_only_ui_and_proof_limit(self):
        src=(JAVA/"NativeA1481ForensicJournal.java").read_text()
        self.assertIn("selected_vs_prefetch=UI_SELECTED_ONLY",src)
        self.assertIn("catalogue_status=",src)
        self.assertIn("fileinfo_to_decoder_join=UNPROVEN",src)
        self.assertIn("verdict=UNPROVEN_NO_SELECTED_SOURCE_TO_DECODER_JOIN",src)
        self.assertIn("MAX_LINES=18",src)
        self.assertNotIn("DataSource.open(",src)
        self.assertNotIn("MediaCodec",src)
    def test_branded_helper_is_separate_process_and_visual_only(self):
        src=(JAVA/"CelikomRestartTrampolineActivity.java").read_text()
        self.assertIn("showRestartCover()",src)
        self.assertIn("Обновляем воспроизведение…",src)
        self.assertIn("Возвращаем оригинальный звук",src)
        self.assertIn("Включаем CELIKOM",src)
        for stable in ("handler.postDelayed(this::restartOnce, 300L)",
                "handler.postDelayed(() -> {","}, 600L);","}, 1400L);",
                'Process.killProcess(mainPid)',"MAIN_PID_VERIFIED"):
            self.assertIn(stable,src)
        old=subprocess.check_output(["git","show",f"{BASE}:"
            +str((JAVA/"CelikomRestartTrampolineActivity.java").relative_to(ROOT))],cwd=ROOT).decode()
        block=lambda text:text[text.index("    private void restartOnce()"):text.index("    private void terminateOnlyVerifiedHelper(")]
        self.assertEqual(block(old),block(src),"restartOnce() semantics may NOT change")
if __name__=="__main__":
    unittest.main()
