#!/usr/bin/env python3
"""A1-470 source parity: preserve signed GOLDEN 24025593 audio, restart-only trial."""
import unittest
import subprocess
from pathlib import Path
BASE="8bd2a7cc278f32ded8a262bb14a4026bf42847b7"
ROOT=Path(__file__).resolve().parents[3]
MOD=Path("android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness")
CI=Path("android/native-yandex-hooklab/ci")
def java(name):
    return (ROOT/MOD/name).read_text(encoding="utf-8")
class GoldenRestartOnly(unittest.TestCase):
    def test_exact_v24025593_audio_untouched(self):
        for name in ("CelikoFileInfoResponsePatcher.java","NativeOwnerControlPlane.java",
                     "CelikoCipherPassthrough.java","FileInfoGrantCache.java",
                     "NativeFileInfoReplacementPolicy.java","FckResponseConstructorContract.java",
                     "FckResponseBodyContract.java","FileInfoPlaybackCorrelation.java",
                     "NativeRendererStreamEvidence.java","NativePublisherTransport.java"):
            with self.subTest(name=name):
                original=subprocess.check_output(
                    ["git","show",f"{BASE}:{MOD/name}"],cwd=ROOT)
                self.assertEqual((ROOT/MOD/name).read_bytes(),original)
        self.assertIn("MAX_ORIGINAL_SNAPSHOTS=64",java("CelikoFileInfoResponsePatcher.java"))
        self.assertIn("restorePreviouslyPatched(Object body)",java("CelikoFileInfoResponsePatcher.java"))
        self.assertNotIn("audibleRequested",java("NativeOwnerControlPlane.java"))
    def test_only_approved_ui_and_diagnostic_java_files_changed(self):
        diff=set(subprocess.check_output(
            ["git","diff","--name-only",BASE,"HEAD","--",str(MOD)],
            cwd=ROOT,text=True).splitlines())
        allowed={str(MOD/n) for n in
            ("ExitCallsiteWitness.java","NativeCelikomWebPanel.java",
             "CelikomOwnedRestartRequest.java","CelikomRestartTrampolineActivity.java",
             "CelikomModeSwitchTrace.java","DiagnosticSessionBuffer.java",
             "DiagnosticFileSnapshot.java")}
        # A1-476: allow exactly one new passive diagnostic class, in this
        # experiment branch only. GOLDEN protected audio classes are immutable.
        import os
        if os.getenv("GITHUB_REF_NAME") in {
            "experiment/android-a1-476-convergence-source-proof-v24025602-20261219",
            "experiment/android-a1-477-source-read-export-v24025603-20261219",
            "experiment/android-a1-478-stop-dto-revoke-v24025603-20261219"
        }:
            allowed.add(str(MOD/"ModeTransitionSourceReadWitness.java"))
        if os.getenv("GITHUB_REF_NAME") == "experiment/android-a1-478-stop-dto-revoke-v24025603-20261219":
            allowed.add(str(MOD/"ModeTransitionResponseRestore.java"))
        self.assertEqual(diff,allowed)
    def test_a1_471_diagnostic_contract(self):
        w=java("ExitCallsiteWitness.java")
        d=java("DiagnosticSessionBuffer.java")
        h=java("CelikomRestartTrampolineActivity.java")
        m=java("CelikomModeSwitchTrace.java")
        for stage in ("START_TAP","START_MODE_APPLIED","STOP_TAP",
                      "STOP_CONTROL_COMMITTED","RESTART_GATE","RESTART_REQUEST",
                      "PROCESS_MODE_LOADED","PANEL_OPEN"):
            self.assertIn('"' + stage + '"',w)
        self.assertIn("MAINLINE_SWITCH_PRIORITY_SECTION",d)
        self.assertIn("PRIORITY_CAP_BYTES = 96 * 1024",d)
        self.assertIn("MODE_SWITCH_DURABLE_SECTION",w)
        self.assertIn("DiagnosticFileSnapshot.Section.MODE",w)
        self.assertIn("MAIN_TERMINATION_REQUESTED",h)
        self.assertIn("LAUNCHER_START_ACTIVITY_RETURNED",h)
        self.assertIn("main_mode_stop=",h)
        self.assertIn("celikom_mode_switch_trace_v1.log",m)
        self.assertNotIn("Cipher.doFinal",m+h+d)
        self.assertNotIn("audibleRequested",w)

    def test_only_direct_tap_triggers_restart(self):
        w,p=java("ExitCallsiteWitness.java"),java("NativeCelikomWebPanel.java")
        self.assertIn("ownerManualRestartRequested=ownerManualStopped;",w)
        self.assertIn("CelikomOwnedRestartRequest.cancel(activity);",w)
        self.assertIn("NEXT_TRACK_ONLY_PLAYER_UNTOUCHED",w)
        self.assertIn("control.stop();",w)
        self.assertIn("if(!ownerManualRestartRequested || ownerManualStopped || control==null",w)
        self.assertIn("|| !control.enabled())return;",w)
        self.assertIn('.edit().putBoolean("manual_stop",false).commit();',w)
        self.assertIn("MODE_PERSIST_FAILED_NO_RESTART",w)
        self.assertIn("maybeRestartAfterExplicitManualStart(activity,control);",w)
        self.assertIn('if("enabled".equals(code))\n                maybeRestartAfterExplicitManualStart(activity,control);',w)
        self.assertNotIn("audibleRequested",w)
        self.assertNotIn("requestAudible(",w)
        # A1-478 adds one explicitly verified late-Stop race restore, NOT
        # a new vendor DTO rewrite or player control.
        import os
        expected=3 if os.getenv("GITHUB_REF_NAME")==(
            "experiment/android-a1-478-stop-dto-revoke-v24025603-20261219"
        ) else 2
        self.assertEqual(
            w.count("CelikoFileInfoResponsePatcher.restorePreviouslyPatched(body)"),
            expected)
        self.assertIn("default void startFromOwnerTap() {start();}",p)
        self.assertEqual(p.count("commands.startFromOwnerTap();"),1)
        self.assertEqual(p.count("commands.start();"),2)
    def test_own_activity_identity_one_shot(self):
        a,r=java("CelikomRestartTrampolineActivity.java"),java("CelikomOwnedRestartRequest.java")
        for term in ('info.uid == Process.myUid()','pkg.equals(info.processName)',
                     'consumed_token','Process.killProcess(mainPid);','Process.killProcess(helperPid);'):
            self.assertIn(term,a)
        self.assertIn("authorized_token",r)
        self.assertIn("activity.getWindow().getDecorView().isShown()",r)
        self.assertNotIn("forceStopPackage",a+r)
    def test_additive_packer_branch_locked(self):
        s=(ROOT/CI/"owner_2025_lspatch2_namespaced_clone_arm13.py").read_text()
        self.assertIn('RESTART_BRANCH="experiment/android-a1-471-switch-diagnostic-v24025596-20261219"',s)
        self.assertIn("int(VERSION)<=24025593",s)
        self.assertIn("append_restart_activity(changed,base_split=True)",s)
        self.assertIn("append_owned_dex(single,owned_dex.read_bytes(),unsigned",s)
        self.assertIn("A1_463_SIGNED_OUTER_OR_VENDOR_MEMBER_DRIFT",s)
if __name__=="__main__":
    unittest.main()
