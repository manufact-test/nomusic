#!/usr/bin/env python3
"""A1-483: A1-482 accepted audio frozen; actual framework helper visual and UI only."""
from pathlib import Path
import re
import subprocess
import unittest

ROOT=Path(__file__).resolve().parents[3]
BASE="4b1a06825256d4b7e2e295021b95e5e1d175d768"
GOLDEN="8bd2a7cc278f32ded8a262bb14a4026bf42847b7"
REL="android/native-yandex-hooklab/exit-callsite-witness-module/"
JAVA=ROOT/REL/"app/src/main/java/pro/celikom/a1exitwitness"
PROTECTED=(
    "CelikoFileInfoResponsePatcher.java","CelikoCipherPassthrough.java",
    "FileInfoGrantCache.java","NativeFileInfoReplacementPolicy.java",
    "FckResponseConstructorContract.java","FckResponseBodyContract.java",
    "FileInfoPlaybackCorrelation.java","NativeRendererStreamEvidence.java",
    "NativePublisherTransport.java","NativeModeAudioCacheKeyScope.java",
    "NativeFileInfoUrlCapture.java","CelikomModeBootstrapLease.java",
    "CelikomOwnedRestartRequest.java","ModeTransitionSourceReadWitness.java",
    "NativeOwnerControlPlane.java","NativeCustomerUpload.java",
    "NativeCurrentSong.java","CelikomRestartTrampolineActivity.java",
)

def original(file,ref=BASE):
    return subprocess.check_output(
        ["git","show",f"{ref}:{file.relative_to(ROOT)}"],cwd=ROOT
    ).decode("utf-8")

def block(text,start,end):
    return text[text.index(start):text.index(end,text.index(start))]

class A1483Contract(unittest.TestCase):
    def test_exact_frozen_audio_and_unused_host_trampoline(self):
        for name in PROTECTED:
            with self.subTest(name=name):
                f=JAVA/name
                self.assertEqual(f.read_bytes(),
                    subprocess.check_output(["git","show",
                        f"{BASE}:{f.relative_to(ROOT)}"],cwd=ROOT))
        for name in PROTECTED[:9]:
            with self.subTest(golden=name):
                f=JAVA/name
                self.assertEqual(f.read_bytes(),
                    subprocess.check_output(["git","show",
                        f"{GOLDEN}:{f.relative_to(ROOT)}"],cwd=ROOT))

    def test_only_ui_helper_theme_tests_docs_and_owner_build(self):
        changed=set(subprocess.check_output(
            ["git","diff","--name-only",BASE,"HEAD"],cwd=ROOT,text=True).splitlines())
        allow={
            REL+"app/src/main/java/pro/celikom/a1exitwitness/ExitCallsiteWitness.java",
            REL+"app/src/main/java/pro/celikom/a1exitwitness/NativeCelikomWebPanel.java",
            "android/native-yandex-hooklab/ci/a1_463_host_trampoline_manifest.py",
            "android/native-yandex-hooklab/ci/test_a1_463_host_trampoline_manifest.py",
            "android/native-yandex-hooklab/ci/owner_2025_lspatch2_namespaced_clone_arm13.py",
            "android/native-yandex-hooklab/ci/test_a1_483_status_restart_source_contract.py",
            ".github/workflows/android-a1-483-status-runtime-cover-private.yml",
            "docs/android/A1-482-OWNER-RUNTIME-AUDIT-20261220.md",
            "docs/android/A1-483-HANDOFF-STOPSTART-FROZEN-UI-RESTART-20261220.md",
            "docs/android/A1-483-IMPLEMENTATION-OWNER-TEST-20261220.md",
            "docs/android/CELIKOM-ANDROID-APK-VERSION-CHANGELOG-ROLLBACK-LEDGER.md",
        }
        self.assertFalse(changed-allow,"UNREVIEWED_FILES:"+repr(changed-allow))

    def test_actual_framework_helper_branded_without_restart_logic_change(self):
        f=JAVA/"ExitCallsiteWitness.java"
        before=original(f)
        now=f.read_text()
        # Real manifest runs android.app.Activity, NOT the unused host DEX Activity.
        manifest=(ROOT/"android/native-yandex-hooklab/ci/a1_463_host_trampoline_manifest.py").read_text()
        self.assertIn('ACTIVITY = "android.app.Activity"',manifest)
        self.assertIn('"@android:style/Theme.Material.NoActionBar"',manifest)
        self.assertIn("installOwnFrameworkRestartHelperHook()",now)
        self.assertIn("showOwnFrameworkRestartCover(activity,prefs.getString",now)
        self.assertIn('noteOwnFrameworkHelper(activity,"BRANDED_RESTART_COVER_SHOWN")',now)
        self.assertIn('noteOwnFrameworkHelper(activity,"A1483_COVER_RENDER_ENTER")',now)
        self.assertIn('noteOwnFrameworkHelper(activity,"A1483_COVER_RENDER_FAILED")',now)
        self.assertNotIn("Перезапуск CELIKOM…",
            block(now,"private static void onOwnFrameworkHelperCreated(",
                "private static void performOwnFrameworkHelperRestart("))
        for a,b in (
            ("private static void performOwnFrameworkHelperRestart(",
             "/**\n     * Clone-owned account compatibility."),
            ("private static boolean verifiedOwnFrameworkTransition(",
             "private static void showOwnFrameworkRestartCover("),
        ):
            # On helper method, original next anchor is onOwnFrameworkHelperCreated.
            if "verifiedOwnFramework" in a:
                self.assertEqual(block(before,a,"private static void onOwnFrameworkHelperCreated("),
                    block(now,a,"private static void showOwnFrameworkRestartCover("))
            else:
                self.assertEqual(block(before,a,b),block(now,a,b))
        self.assertIn('}, 600L);',now)
        self.assertIn('}, 1400L);',now)
        self.assertIn('), 300L);',now)

    def test_song_gate_and_embedded_js_identical_to_a1_482(self):
        f=JAVA/"NativeCelikomWebPanel.java"
        before=original(f)
        now=f.read_text()
        self.assertEqual(
            block(before,"private boolean canSuggestWindow(NativeCurrentSong.State",
                  "private String catalogueStatusSessionScope("),
            block(now,"private boolean canSuggestWindow(NativeCurrentSong.State",
                  "private String catalogueStatusSessionScope("))
        pat=r'private static final String NATIVE_JS\s*=\s*("(?:\\.|[^"\\])*")\s*;'
        self.assertEqual(re.search(pat,before,re.S).group(1),
                         re.search(pat,now,re.S).group(1))
        self.assertIn('"versionLabel",availabilityLabel(control.hasSession(),displayedStatus,refreshing)',now)
        self.assertIn('if("approved".equals(status))return "Версия песни CELIKOM доступна";',now)
        self.assertIn('if("pending".equals(status)||"none".equals(status))',now)
        self.assertNotIn("Источник звука уточняется",now)
        self.assertIn("statusIdentityVerified",now)
        self.assertIn("windowPresence.matchesPublisher(song.id,publisherTrackId",now)

    def test_exact_owner_build_update_only(self):
        src=(ROOT/"android/native-yandex-hooklab/ci/owner_2025_lspatch2_namespaced_clone_arm13.py").read_text()
        self.assertIn('A1_483_BRANCH="work/android-a1-483-status-runtime-cover-20261220"',src)
        self.assertIn("(A1_483_BRANCH, 24025609)",src)
        self.assertIn('os.getenv("CELIKOM_A1_ALLOW_FRESH_INSTALL")!="0"',src)
        self.assertIn("UPDATE_EXISTING",src)

if __name__=="__main__":
    unittest.main()
