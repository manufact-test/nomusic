#!/usr/bin/env python3
"""A1-474: exact HONOR50 ClassNotFoundException regression from 2026-12-19.

The AndroidRuntime class loader is lspatch/origin/*.apk, not the outer classes2.dex.
These tests prove only source/package contracts, not actual on-device restart.
"""
from pathlib import Path
import subprocess
import unittest

ROOT=Path(__file__).resolve().parents[3]
CI=ROOT/"android/native-yandex-hooklab/ci"
MOD=ROOT/"android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness"
GOLDEN="8bd2a7cc278f32ded8a262bb14a4026bf42847b7"

class OwnFrameworkHelperContract(unittest.TestCase):
    def test_exact_framework_component_in_manifest_and_launcher(self):
        manifest=(CI/"a1_463_host_trampoline_manifest.py").read_text()
        request=(MOD/"CelikomOwnedRestartRequest.java").read_text()
        packer=(CI/"owner_2025_lspatch2_namespaced_clone_arm13.py").read_text()
        self.assertIn('ACTIVITY = "android.app.Activity"',manifest)
        self.assertIn('            "android.app.Activity";',request)
        self.assertIn('component="android.app.Activity"',packer)
        self.assertIn('ANDROID + "exported": "false"',manifest)
        self.assertIn('ANDROID + "process": PROCESS',manifest)
        self.assertNotIn('            "pro.celikom.a1exitwitness.CelikomRestartTrampolineActivity";',request)
        self.assertIn('(A1_474_RESTART_BRANCH, 24025600)',packer)

    def test_helper_process_before_vendor_hook_registration(self):
        witness=(MOD/"ExitCallsiteWitness.java").read_text()
        self.assertIn('if (isOwnRestartHelperProcess()) {\n            installOwnFrameworkRestartHelperHook();\n            return;',witness)
        self.assertIn('if (isOwnRestartHelperProcess()) return; // A1-474: isolated helper',witness)
        self.assertIn('Activity.class.getDeclaredMethod("onCreate", Bundle.class)',witness)
        self.assertIn('Object original = chain.proceed()',witness)
        self.assertIn('current.getClass() == Activity.class',witness)
        self.assertIn('isOwnRestartHelperProcess()',witness)
        self.assertIn('onOwnFrameworkHelperCreated((Activity) current)',witness)

    def test_fail_closed_pid_authorization_and_ack(self):
        witness=(MOD/"ExitCallsiteWitness.java").read_text()
        for term in [
            'info.uid == android.os.Process.myUid()',
            'PACKAGE.equals(info.processName)',
            'exactMainCount != 1',
            '"requested_token"',
            '"authorized_token"',
            '"consumed_token"',
            'prefs.edit().putLong("helper_ack_token", token).commit()',
            'android.os.Process.killProcess(mainPid)',
            '"MAIN_PID_VERIFIED"',
            '"LAUNCHER_START_ACTIVITY_RETURNED"',
        ]:
            with self.subTest(term=term):
                self.assertIn(term,witness)
        self.assertNotIn("forceStopPackage",witness)
        self.assertNotIn("audibleRequested",witness)

    def test_golden_audio_bytes_unchanged(self):
        names=("CelikoFileInfoResponsePatcher.java","NativeOwnerControlPlane.java",
               "CelikoCipherPassthrough.java","FileInfoGrantCache.java",
               "NativeFileInfoReplacementPolicy.java","FckResponseConstructorContract.java",
               "FckResponseBodyContract.java","FileInfoPlaybackCorrelation.java",
               "NativeRendererStreamEvidence.java","NativePublisherTransport.java")
        for name in names:
            with self.subTest(name=name):
                original=subprocess.check_output(
                    ["git","show",f"{GOLDEN}:{(MOD/ name).relative_to(ROOT)}"],cwd=ROOT)
                self.assertEqual((MOD/name).read_bytes(),original)

if __name__=="__main__":
    unittest.main()
