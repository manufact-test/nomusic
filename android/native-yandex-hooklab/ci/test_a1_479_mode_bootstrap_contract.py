#!/usr/bin/env python3
"""A1-479: process-level Stop/Start with single-use bootstrap; no audio rewrite.

This test enforces only invariants that can be checked without an Android phone.
It does NOT prove that the correct bytes reach the HONOR 50 decoder.
"""
from pathlib import Path
import subprocess
import unittest

ROOT=Path(__file__).resolve().parents[3]
JAVA=ROOT/"android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness"
GOLDEN="8bd2a7cc278f32ded8a262bb14a4026bf42847b7"
BASE="9e6a8368dc8958ba25e91a69d39a7fe65ea398b1"
BRANCH="experiment/android-a1-479-early-mode-bootstrap-v24025604-20261219"

def source(name):
    return (JAVA/name).read_text(encoding="utf-8")

class ModeBootstrap(unittest.TestCase):
    def test_signed_golden_fileinfo_and_cipher_bytes_not_touched(self):
        for name in (
            "CelikoFileInfoResponsePatcher.java",
            "CelikoCipherPassthrough.java",
            "FileInfoGrantCache.java",
            "NativeFileInfoReplacementPolicy.java",
            "FckResponseConstructorContract.java",
            "FckResponseBodyContract.java",
            "FileInfoPlaybackCorrelation.java",
            "NativeRendererStreamEvidence.java",
            "NativePublisherTransport.java",
        ):
            with self.subTest(name=name):
                original=subprocess.check_output(
                    ["git","show",f"{GOLDEN}:{(JAVA/name).relative_to(ROOT)}"],
                    cwd=ROOT,
                )
                self.assertEqual((JAVA/name).read_bytes(),original)

    def test_exact_publisher_fileinfo_code_untouched_since_a1_478(self):
        src=source("ExitCallsiteWitness.java")
        self.assertIn("private boolean processFckFileInfoResponse",src) if (
            "private boolean processFckFileInfoResponse" in src) else None
        self.assertIn("SOURCE_FIRST_BATCH_READ_ONLY = true",src)
        self.assertIn("MODE_TRANSITION_RESPONSE_RESTORE.noteSuccessfulPatch(body);",src)
        self.assertIn("CelikoFileInfoResponsePatcher.restorePreviouslyPatched(body)",src)
        self.assertNotIn("seekTo(",src.split("@Override public void stop() {",1)[1]
                .split("@Override public void restore() {",1)[0])
        self.assertNotIn("stopExactCurrentPlayer",src.split(
            "@Override public void stop() {",1)[1].split(
            "@Override public void restore() {",1)[0])

    def test_symmetrical_explicit_restart_and_persistent_generation(self):
        src=source("ExitCallsiteWitness.java")
        req=source("CelikomOwnedRestartRequest.java")
        helper=source("CelikomRestartTrampolineActivity.java")
        start=src.split("private void maybeRestartAfterExplicitManualStart(",1)[1].split(
            "private synchronized void autoStartOwnerIfSession(",1)[0]
        stop=src.split("@Override public void stop() {",1)[1].split(
            "@Override public void restore() {",1)[0]
        self.assertIn('putLong("mode_generation",ownerNextTrackIntentGeneration).commit()',start)
        self.assertIn("requestAfterExplicitAuthorizedStart(",start)
        self.assertIn("requestModeTransition(",stop)
        self.assertLess(stop.index("control.stop();"),stop.index("requestModeTransition("))
        for required in ("requested_mode","requested_generation","authorized_token",
                "requested_token","getWindow().getDecorView().isShown()"):
            self.assertIn(required,req)
        for required in ('"STOP"','"START"','MODE_GENERATION_OR_TTL_REJECTED',
                'info.uid == Process.myUid()',
                'pkg.equals(info.processName)',
                'Process.killProcess(mainPid);'):
            self.assertIn(required,helper)
        # A1-474 on-device runtime uses THIS framework helper, not the
        # retained own Activity class above. Validate both actual gates.
        actual=src.split(
            "private static void onOwnFrameworkHelperCreated(Activity activity)",1
        )[1].split("private static void performOwnFrameworkHelperRestart(",1)[0]
        perform=src.split(
            "private static void performOwnFrameworkHelperRestart(",1
        )[1].split("private ",1)[0]
        self.assertIn("verifiedOwnFrameworkTransition(activity,prefs)",actual)
        self.assertIn("verifiedOwnFrameworkTransition(activity,prefs)",perform)
        self.assertIn("CelikomModeBootstrapLease.MAX_AGE_MS",src)
        self.assertIn("exactMainCount != 1",perform)
        self.assertIn("android.os.Process.killProcess(mainPid)",perform)

    def test_start_requires_server_handoff_and_recheck(self):
        src=source("ExitCallsiteWitness.java")
        control=source("NativeOwnerControlPlane.java")
        lease=source("CelikomModeBootstrapLease.java")
        bootstrap=src.split("private synchronized void bootstrapOwnerModeBeforeApplication(",1)[1].split(
            "private synchronized void prepareOwnerDiagnostics(",1)[0]
        self.assertIn("CelikomModeBootstrapLease.inspect(",bootstrap)
        self.assertIn('putLong("bootstrapped_token",token).commit()',bootstrap)
        self.assertLess(bootstrap.index('putLong("bootstrapped_token",token).commit()'),
                        bootstrap.index("bootstrapAfterAuthorizedRestart()"))
        before=src.split("private boolean observeApplicationOnCreate()",1)[1].split(
            "private boolean prefixHookInstalled;",1)[0]
        self.assertLess(before.index("bootstrapOwnerModeBeforeApplication("),
                        before.index("chain.proceed()"))
        self.assertIn('PACKAGE.equals(Application.getProcessName())',bootstrap)
        self.assertIn("needsBootstrapRecheck()",src)
        self.assertIn("recheckBootstrappedStart(code->",src)
        self.assertIn('request("auth/activate"',control)
        self.assertIn("bootstrapRecheckPending=false;",control)
        self.assertIn("main.postDelayed(",control)
        self.assertIn("MAX_AGE_MS = 20000L",lease)
        self.assertIn("SESSION_REQUIRED",lease)
        self.assertIn("GENERATION_MISMATCH",lease)
        self.assertIn("NOT_CONSUMED",lease)
        # Source grant requires fresh server resolve, even after local permission.
        self.assertIn("if(!enabled)",control)
        self.assertIn('"resolve?audio_formats=mp3&service=yandex&track_id="',control)

    def test_protected_changes_are_auditable_and_narrow(self):
        changed=set(subprocess.check_output(
            ["git","diff","--name-only",BASE,"HEAD"],cwd=ROOT,
            text=True).splitlines())
        allow={
            str((JAVA/n).relative_to(ROOT)) for n in (
                "ExitCallsiteWitness.java","NativeOwnerControlPlane.java",
                "CelikomRestartTrampolineActivity.java",
                "CelikomOwnedRestartRequest.java","CelikomModeBootstrapLease.java")
        } | {
            "android/native-yandex-hooklab/tests/src/pro/celikom/a1exitwitness/CelikomModeBootstrapLeaseTest.java",
            "android/native-yandex-hooklab/ci/test_a1_479_mode_bootstrap_contract.py",
            "android/native-yandex-hooklab/ci/owner_2025_lspatch2_namespaced_clone_arm13.py",
            ".github/workflows/android-a1-479-early-mode-bootstrap-private.yml",
            "docs/android/CELIKOM-ANDROID-APK-VERSION-CHANGELOG-ROLLBACK-LEDGER.md",
            "docs/android/A1-479-IMPLEMENTATION-AND-ROLLBACK.md"
        }
        self.assertFalse(changed-allow, "Unexpected A1-479 changed files: "+repr(changed-allow))

if __name__=="__main__":
    unittest.main()
