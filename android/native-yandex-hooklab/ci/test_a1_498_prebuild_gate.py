#!/usr/bin/env python3
"""A1-498 private recovery build contract tests."""
import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[3]
CI = ROOT / "android/native-yandex-hooklab/ci"
BUILDER = (CI / "owner_2025_lspatch2_namespaced_clone_arm13.py").read_text(encoding="utf-8")
ARTIFACT = (CI / "owner_phone_diagnostic_artifact.py").read_text(encoding="utf-8")
GATE = (CI / "a1_498_prebuild_gate.py").read_text(encoding="utf-8")
WORKFLOW = (ROOT / ".github/workflows/android-a1-498-owner-recovery.yml").read_text(encoding="utf-8")
APP_GRADLE = (ROOT / "android/native-yandex-hooklab/exit-callsite-witness-module/app/build.gradle.kts").read_text(encoding="utf-8")
UPDATER = (ROOT / "android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/NativeOwnerUpdateCenter.java").read_text(encoding="utf-8")
WEB = (ROOT / "android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/NativeCelikomWebPanel.java").read_text(encoding="utf-8")
OUTPUT = "CELIKOM-A1-498-24025628-OTA-DIAGNOSTIC-RECOVERY-R4.apk"


class A1498PrivateRecoveryBuildTests(unittest.TestCase):
    def test_recovery_branch_and_version_are_exact_and_isolated(self):
        self.assertIn('A1_498_BRANCH="fix/android-a1-498-ota-check-diagnostics-20261221"', BUILDER)
        self.assertIn("(A1_498_BRANCH, 24025628),", BUILDER)
        self.assertIn("branch==A1_498_BRANCH and code==24025628", BUILDER)
        self.assertNotIn("(A1_498_BRANCH, 24025627)", BUILDER)
        self.assertIn('require_env("CELIKOM_A1_SOURCE_VERSION_CODE", VERSION)', GATE)
        self.assertIn('VERSION = "24025628"', GATE)

    def test_private_artifact_has_one_unambiguous_name(self):
        self.assertIn('OUTPUT_NAME_428 = "' + OUTPUT + '"', ARTIFACT)
        self.assertIn('if output_version == "428":', ARTIFACT)
        self.assertIn('output_name = OUTPUT_NAME_428', ARTIFACT)
        self.assertIn(OUTPUT, GATE)

    def test_workflow_builds_only_update_existing_private_artifact(self):
        for needle in (
            "CELIKOM_A1_SOURCE_VERSION_CODE: '24025628'",
            "CELIKOM_A1_BUILD_OUTPUT_VERSION: '428'",
            "CELIKOM_A1_BUILD_ONLY: '1'",
            "CELIKOM_A1_EXPORT_DIAGNOSTIC_APK: '1'",
            "CELIKOM_A1_UPDATE_CENTER_ENABLED: '1'",
            "CELIKOM_A1_RESTART_TRIAL: '1'",
            "CELIKOM_A1_ALLOW_FRESH_INSTALL: '0'",
            "CELIKOM_A1_OWNER_CERT_SHA256: ${{ vars.CELIKOM_A1_OWNER_CERT_SHA256 }}",
            "CELIKOM_A1_INSTALLED_CERT_SHA256: ${{ vars.CELIKOM_A1_OWNER_CERT_SHA256 }}",
            "actions/upload-artifact@v4",
            OUTPUT,
        ):
            self.assertIn(needle, WORKFLOW, needle)
        self.assertNotIn("vars.CELIKOM_A1_INSTALLED_CERT_SHA256", WORKFLOW)
        self.assertNotIn("gh release create", WORKFLOW)
        self.assertNotIn("gh release upload", WORKFLOW)
        self.assertNotIn("actions/create-release", WORKFLOW)
        source_job = WORKFLOW.split("  fetch-source-xapk:", 1)[1].split("  build-private-recovery:", 1)[0]
        build_job = WORKFLOW.split("  build-private-recovery:", 1)[1]
        self.assertIn("contents: write", source_job)
        self.assertIn("contents: read", build_job)
        self.assertNotIn("contents: write", build_job)
        self.assertIn("actions/download-artifact@v4", build_job)

    def test_lspatch_signature_substitution_is_not_used_as_owner_signer_evidence(self):
        self.assertIn('build-tools/35.0.0/lib/apksigner.jar', APP_GRADLE)
        self.assertIn('implementation(files(apksignerJar))', APP_GRADLE)
        self.assertIn('hasSigningCertificate(PACKAGE,signerDigestBytes(),PackageManager.CERT_INPUT_SHA256)', UPDATER)
        self.assertIn('new ApkVerifier.Builder(apk).build().verify()', UPDATER)
        self.assertIn('verifyArchive(app,staging,target);', UPDATER)
        self.assertNotIn('systemApplicationInfo(PACKAGE)', UPDATER)
        self.assertNotIn('hiddenApiInvoke', UPDATER)
        self.assertNotIn('installedApkFile(ctx)', UPDATER)
        self.assertIn('implementation("org.lsposed.hiddenapibypass:hiddenapibypass:6.1")', APP_GRADLE)
        self.assertNotIn('getPackageManager().getApplicationInfo(PACKAGE,0)', UPDATER)
        self.assertNotIn('getPackageInfo(PACKAGE,signingFlag())', UPDATER)
        self.assertNotIn('PackageManager.GET_SIGNING_CERTIFICATES', UPDATER)
        self.assertNotIn('PackageManager.GET_SIGNATURES', UPDATER)

    def test_same_version_diagnostic_rebuild_is_identifiable_and_audio_core_stays_frozen(self):
        combined = UPDATER + WEB + WORKFLOW + ARTIFACT + GATE
        for needle in (
            'BUILD_ID="A1498_R4_20261221"',
            'diagnostic("BUILD_MARKER","ACTIVE",BUILD_ID)',
            'Class.forName("pro.celikom.a1exitwitness.ExitCallsiteWitness")',
            '"emitCustomerSongStatusTrace"',
            'hasSigningCertificate(PACKAGE,signerDigestBytes(),PackageManager.CERT_INPUT_SHA256)',
            'diagnostic("SYSTEM_SIGNER_CHECK","PASS","PIN_MATCH")',
            'NativeOwnerUpdateCenter.diagnostic("BRIDGE","RECEIVED","UPDATE_CHECK")',
            'NativeOwnerUpdateCenter.diagnostic("WEB_CALLBACK","EVALUATE_COMPLETED",state)',
        ):
            self.assertIn(needle,combined)
        self.assertIn("ExitCallsiteWitness.java",GATE)
        self.assertIn("FROZEN = (",GATE)
        self.assertIn('VERSION = "24025628"',GATE)
        self.assertIn('new ApkVerifier.Builder(apk).build().verify()',UPDATER)
        self.assertNotIn('new File(candidate).getCanonicalFile()',UPDATER)
        self.assertNotIn("24025629",GATE)

    def test_scope_gate_fails_closed_and_freezes_audio_core(self):
        self.assertIn('BASE = "82757369121a7e31a4005580636275e23dce5ffa"', GATE)
        self.assertIn("if touched != ALLOWED:", GATE)
        self.assertIn("FROZEN = (", GATE)
        self.assertIn('require_env("CELIKOM_A1_ALLOW_FRESH_INSTALL", "0")', GATE)
        self.assertIn('"public_release": False', GATE)
        self.assertIn('"audio_core_unchanged": True', GATE)


if __name__ == "__main__":
    unittest.main()
