#!/usr/bin/env python3
"""A1-480 independent safe-source contract. Never weakens the frozen A1-479 gate."""
from pathlib import Path
import subprocess
import unittest

ROOT=Path(__file__).resolve().parents[3]
JAVA=ROOT/"android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness"
GOLDEN="8bd2a7cc278f32ded8a262bb14a4026bf42847b7"
BASE="6827056e0b4d5e92d2874aa9c08c267739d6ccf8"
protected=(
    "CelikoFileInfoResponsePatcher.java","CelikoCipherPassthrough.java",
    "FileInfoGrantCache.java","NativeFileInfoReplacementPolicy.java",
    "FckResponseConstructorContract.java","FckResponseBodyContract.java",
    "FileInfoPlaybackCorrelation.java","NativeRendererStreamEvidence.java",
    "NativePublisherTransport.java"
)
class CombinedSource(unittest.TestCase):
    def test_protected_golden_files_byte_exact(self):
        for name in protected:
            with self.subTest(name=name):
                path=(JAVA/name).relative_to(ROOT)
                expected=subprocess.check_output(["git","show",f"{GOLDEN}:{path}"],cwd=ROOT)
                self.assertEqual((JAVA/name).read_bytes(),expected)
    def test_baseline_audio_source_not_mutated(self):
        for name in ("CelikomModeBootstrapLease.java",
                     "CelikomOwnedRestartRequest.java"):
            with self.subTest(name=name):
                path=(JAVA/name).relative_to(ROOT)
                expected=subprocess.check_output(["git","show",f"{BASE}:{path}"],cwd=ROOT)
                self.assertEqual((JAVA/name).read_bytes(),expected)
    def test_changed_files_only_in_documented_scopes(self):
        changed=set(subprocess.check_output(
            ["git","diff","--name-only",BASE,"HEAD"],cwd=ROOT,text=True).splitlines())
        allow={
            "android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/NativeUploadDurationPolicy.java",
            "android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/NativeCustomerUpload.java",
            "android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/NativeOwnerControlPlane.java",
            "android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/NativeCelikomWebPanel.java",
            "android/native-yandex-hooklab/tests/src/pro/celikom/a1exitwitness/NativeUploadDurationPolicyTest.java",
            "android/native-yandex-hooklab/exit-callsite-witness-module/tests/webpanel-current-song.test.mjs",
            "android/native-yandex-hooklab/ci/test_a1_480_combined_source_contract.py",
            "android/native-yandex-hooklab/ci/a1_480_uc2_exact_cache_key_boundary.py",
            "android/native-yandex-hooklab/ci/a1_480_private_exact_cache_factory_target.py",
            "android/native-yandex-hooklab/ci/owner_2025_lspatch2_namespaced_clone_arm13.py",
            "android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/ExitCallsiteWitness.java",
            "android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/NativeModeAudioCacheKeyScope.java",
            "android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/NativeFileInfoUrlCapture.java",
            "android/native-yandex-hooklab/tests/src/pro/celikom/a1exitwitness/NativeModeAudioCacheKeyScopeTest.java",
            "android/native-yandex-hooklab/tests/src/pro/celikom/a1exitwitness/NativeFileInfoUrlCaptureTest.java",
            ".github/workflows/android-a1-480-upload-preflight-check.yml",
            ".github/workflows/android-a1-480-upload-native-compile-only.yml",
            ".github/workflows/android-a1-480-signed-cache-audit-only.yml",
            ".github/workflows/android-a1-480-combined-stop-start-private.yml",
            "docs/android/CELIKOM-ANDROID-APK-VERSION-CHANGELOG-ROLLBACK-LEDGER.md",
            "docs/android/A1-480-SOURCE-BOUNDARY-TECHNICAL-NO-GO-20261219.md",
            "docs/android/A1-480-SINGLE-YANDEX-PLAYER-STOP-START-HANDOFF-20261219.md",
            "docs/android/A1-479-HONOR50-24025604-ACOUSTIC-NO-GO-20261219.md",
        }
        self.assertFalse(changed-allow,"Unreviewed source changed: "+repr(changed-allow))
    def test_owner_packer_allows_only_this_version_and_update_existing(self):
        packer=(ROOT/"android/native-yandex-hooklab/ci/owner_2025_lspatch2_namespaced_clone_arm13.py").read_text(encoding="utf-8")
        self.assertIn('A1_480_RESTART_BRANCH="work/android-a1-480-upload-ui-and-single-player-20261219"',packer)
        self.assertIn("(A1_480_RESTART_BRANCH, 24025606)",packer)
        self.assertNotIn("(A1_480_RESTART_BRANCH, 24025605)",packer)
        self.assertIn('os.getenv("CELIKOM_A1_ALLOW_FRESH_INSTALL")!="0"',packer)
        self.assertIn('os.getenv("GITHUB_REPOSITORY")!="manufact-test/nomusic"',packer)
        self.assertIn("not build_only",packer)
    def test_two_buttons_remain_one_modeswitch(self):
        src=(JAVA/"ExitCallsiteWitness.java").read_text(encoding="utf-8")
        self.assertIn("installA1480ExactAudioCacheKeyFactory(loader);",src)
        self.assertIn("NativeModeAudioCacheKeyScope.scopedKey(",src)
        self.assertIn("NativeFileInfoUrlCapture.exactOriginalUrls(body)",src)
        self.assertIn("ownerManualStopped && eligible && playbackRecent",src)
        self.assertNotIn("ownerManualStopped && recent && playbackRecent",src)
        self.assertIn("requestAfterExplicitAuthorizedStart(",src)
        self.assertIn('requestModeTransition(',src)
        self.assertIn('SOURCE_FIRST_BATCH_READ_ONLY = true',src)
if __name__=="__main__":unittest.main()
