#!/usr/bin/env python3
"""Fail-closed owner-only A1-498 recovery build gate; never publishes an APK."""
from pathlib import Path
import datetime as dt
import json
import os
import subprocess
import sys

ROOT = Path(__file__).resolve().parents[3]
BASE = "82757369121a7e31a4005580636275e23dce5ffa"
BRANCH = "fix/android-a1-498-ota-check-diagnostics-20261221"
VERSION = "24025628"
OUTPUT = "CELIKOM-A1-498-24025628-OTA-DIAGNOSTIC-RECOVERY-R4.apk"
J = "android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/"
ALLOWED = {
    J + "NativeOwnerUpdateCenter.java",
    J + "NativeCelikomWebPanel.java",
    "android/native-yandex-hooklab/exit-callsite-witness-module/app/build.gradle.kts",
    "android/native-yandex-hooklab/ci/test_a1_497_private_owner_update.py",
    "android/native-yandex-hooklab/ci/test_a1_498_ota_diagnostics.py",
    "android/native-yandex-hooklab/ci/test_a1_498_prebuild_gate.py",
    "android/native-yandex-hooklab/ci/owner_2025_lspatch2_namespaced_clone_arm13.py",
    "android/native-yandex-hooklab/ci/owner_phone_diagnostic_artifact.py",
    "android/native-yandex-hooklab/ci/test_owner_build_only_artifact.py",
    "android/native-yandex-hooklab/ci/a1_498_prebuild_gate.py",
    "android/native-yandex-hooklab/ci/test_a1_498_prebuild_gate.py",
    ".github/workflows/android-a1-498-ota-diagnostic-check.yml",
    ".github/workflows/android-a1-498-owner-recovery.yml",
    "docs/android/CELIKOM-A1-498-OTA-DIAGNOSTICS-OLD-UPDATE-CENTER-COMPARISON-AND-HANDOFF-20261221.md",
    "docs/android/START-NEXT-CHAT-A1-498-OTA-DIAGNOSTICS-20261221.md",
    "docs/android/CELIKOM-A1-497-ANDROID-UPDATE-CENTER-AND-SITE-DISTRIBUTION-HANDOFF-20261220.md",
    "docs/android/CELIKOM-A1-497-ROOT-ACTIVATION-AND-HONOR50-RELEASE-GATES-20261220.md",
    "docs/android/CELIKOM-ANDROID-APK-VERSION-CHANGELOG-ROLLBACK-LEDGER.md",
}
FROZEN = (
    "NativeOwnerControlPlane.java",
    "NativeModeAudioCacheKeyScope.java",
    "CelikoFileInfoResponsePatcher.java",
    "ExitCallsiteWitness.java",
    "NativeWindowSongPresence.java",
    "NativeCelikomBackgroundPresence.java",
)


def git(*args):
    return subprocess.check_output(["git", *args], cwd=ROOT, text=True).strip()


def require_env(name, expected):
    actual = os.getenv(name, "")
    if actual != expected:
        raise SystemExit("A1_498_BUILD_ENV_" + name + "_INVALID")


def main():
    if os.getenv("GITHUB_REPOSITORY", "") != "manufact-test/nomusic":
        raise SystemExit("A1_498_UNEXPECTED_REPOSITORY")
    if os.getenv("GITHUB_REF_NAME", "") != BRANCH:
        raise SystemExit("A1_498_UNEXPECTED_BUILD_BRANCH")
    require_env("CELIKOM_A1_SOURCE_VERSION_CODE", VERSION)
    require_env("CELIKOM_A1_BUILD_OUTPUT_VERSION", "428")
    require_env("CELIKOM_A1_BUILD_ONLY", "1")
    require_env("CELIKOM_A1_EXPORT_DIAGNOSTIC_APK", "1")
    require_env("CELIKOM_A1_UPDATE_CENTER_ENABLED", "1")
    require_env("CELIKOM_A1_RESTART_TRIAL", "1")
    require_env("CELIKOM_A1_ALLOW_FRESH_INSTALL", "0")
    require_env("CELIKOM_A1_RESOURCE_NAMESPACE_TRIAL", "1")
    require_env("CELIKOM_A1_PASSPORT_SYNC_TRIAL", "1")
    require_env("CELIKOM_A1_OWN_ACCOUNT_TYPE_TRIAL", "1")
    if git("merge-base", BASE, "HEAD") != BASE:
        raise SystemExit("A1_498_FROZEN_A1_497_BASE_NOT_IN_HISTORY")
    touched = set(git("diff", "--name-only", BASE, "HEAD").splitlines())
    if touched != ALLOWED:
        raise SystemExit("A1_498_SCOPE_MISMATCH")
    git("diff", "--check", BASE, "HEAD")
    for name in FROZEN:
        path = J + name
        if git("rev-parse", "HEAD:" + path) != git("rev-parse", BASE + ":" + path):
            raise SystemExit("A1_498_AUDIO_CORE_DRIFT")
    builder = (ROOT / "android/native-yandex-hooklab/ci/owner_2025_lspatch2_namespaced_clone_arm13.py").read_text(encoding="utf-8")
    if 'A1_498_BRANCH="fix/android-a1-498-ota-check-diagnostics-20261221"' not in builder:
        raise SystemExit("A1_498_BUILDER_BRANCH_PIN_MISSING")
    if "(A1_498_BRANCH, 24025628)," not in builder:
        raise SystemExit("A1_498_BUILDER_VERSION_PIN_MISSING")
    if "branch==A1_498_BRANCH and code==24025628" not in builder:
        raise SystemExit("A1_498_UPDATE_PERMISSION_PIN_MISSING")
    updater = (ROOT / (J + "NativeOwnerUpdateCenter.java")).read_text(encoding="utf-8")
    if "pro.celikom.yandex.nativeclonelab" not in updater:
        raise SystemExit("A1_498_PACKAGE_PIN_MISSING")
    if "048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf" not in updater:
        raise SystemExit("A1_498_SIGNER_PIN_MISSING")
    if "new ApkVerifier.Builder(apk).build().verify()" not in updater:
        raise SystemExit("A1_498_DIRECT_APK_SIGNATURE_VERIFIER_MISSING")
    if "hasSigningCertificate(PACKAGE,signerDigestBytes(),PackageManager.CERT_INPUT_SHA256)" not in updater:
        raise SystemExit("A1_498_SYSTEM_SIGNER_QUERY_MISSING")
    if "systemApplicationInfo(PACKAGE)" in updater or "hiddenApiInvoke" in updater or "installedApkFile(ctx)" in updater:
        raise SystemExit("A1_498_LSPATCH_REDIRECTED_APK_READ_FORBIDDEN")
    if "verifyArchive(app,staging,target);" not in updater:
        raise SystemExit("A1_498_ARCHIVE_VERIFICATION_CALL_MISSING")
    for needle in (
        'BUILD_ID="A1498_R4_20261221"',
        'diagnostic("BUILD_MARKER","ACTIVE",BUILD_ID)',
        'Class.forName("pro.celikom.a1exitwitness.ExitCallsiteWitness")',
        '"emitCustomerSongStatusTrace"',
        'diagnostic("SYSTEM_SIGNER_CHECK","START","CERT_INPUT_SHA256")',
        'diagnostic("SYSTEM_SIGNER_CHECK","PASS","PIN_MATCH")',
        'hasSigningCertificate(PACKAGE,signerDigestBytes(),PackageManager.CERT_INPUT_SHA256)',
        'new ApkVerifier.Builder(apk).build().verify()',
        'diagnostic("FEED_HTTP","STATUS","HTTP_"+httpStatus)',
    ):
        if needle not in updater:
            raise SystemExit("A1_498_EXPORTED_OTA_DIAGNOSTICS_MISSING")
    web_panel = (ROOT / (J + "NativeCelikomWebPanel.java")).read_text(encoding="utf-8")
    if ('NativeOwnerUpdateCenter.diagnostic("BRIDGE","RECEIVED","UPDATE_CHECK")' not in web_panel
            or 'NativeOwnerUpdateCenter.diagnostic("WEB_CALLBACK","EVALUATE_COMPLETED",state)' not in web_panel):
        raise SystemExit("A1_498_EXPORTED_BRIDGE_TRACE_MISSING")
    app_gradle = (ROOT / "android/native-yandex-hooklab/exit-callsite-witness-module/app/build.gradle.kts").read_text(encoding="utf-8")
    if 'implementation("org.lsposed.hiddenapibypass:hiddenapibypass:6.1")' not in app_gradle:
        raise SystemExit("A1_498_HIDDEN_API_BYPASS_DEPENDENCY_MISSING")
    if "getPackageInfo(PACKAGE,signingFlag())" in updater:
        raise SystemExit("A1_498_PACKAGE_MANAGER_SIGNER_SPOOF_TRUST_FORBIDDEN")
    if "/updates/android/a1-stable.json" not in updater:
        raise SystemExit("A1_498_STABLE_FEED_PIN_MISSING")
    workflow = (ROOT / ".github/workflows/android-a1-498-owner-recovery.yml").read_text(encoding="utf-8")
    for needle in ("CELIKOM_A1_SOURCE_VERSION_CODE: '24025628'",
                   "CELIKOM_A1_BUILD_OUTPUT_VERSION: '428'",
                   "CELIKOM_A1_ALLOW_FRESH_INSTALL: '0'",
                   "CELIKOM_A1_OWNER_CERT_SHA256: ${{ vars.CELIKOM_A1_OWNER_CERT_SHA256 }}",
                   "CELIKOM_A1_INSTALLED_CERT_SHA256: ${{ vars.CELIKOM_A1_OWNER_CERT_SHA256 }}",
                   "actions/upload-artifact@v4",
                   OUTPUT,
                   "A1498_R4_20261221",
                   '"diagnostic_build_id":"A1498_R4_20261221"'):
        if needle not in workflow:
            raise SystemExit("A1_498_RECOVERY_WORKFLOW_CONTRACT_MISSING")
    source_job = workflow.split("  fetch-source-xapk:", 1)[1].split("  build-private-recovery:", 1)[0]
    build_job = workflow.split("  build-private-recovery:", 1)[1]
    if "contents: write" not in source_job or "contents: write" in build_job:
        raise SystemExit("A1_498_SOURCE_READ_PERMISSION_SCOPE_INVALID")
    if "contents: read" not in build_job:
        raise SystemExit("A1_498_BUILD_JOB_MUST_BE_READ_ONLY")
    for forbidden in ("gh release create", "gh release upload", "actions/create-release"):
        if forbidden in workflow:
            raise SystemExit("A1_498_PUBLICATION_PATH_FORBIDDEN")
    if len(sys.argv) > 1:
        folder = Path(sys.argv[1])
        folder.mkdir(parents=True, exist_ok=True)
        proof = {
            "schema": 1,
            "status": "PASS",
            "source_repository": "manufact-test/nomusic",
            "source_branch": BRANCH,
            "source_commit": git("rev-parse", "HEAD"),
            "frozen_base": BASE,
            "version_code": int(VERSION),
            "diagnostic_build_id": "A1498_R4_20261221",
            "artifact_name": OUTPUT,
            "changed_paths": sorted(touched),
            "audio_core_unchanged": True,
            "fresh_install_allowed": False,
            "public_release": False,
            "owner_phone_touched_by_ci": False,
            "audit_utc": dt.datetime.now(dt.timezone.utc).isoformat(),
        }
        (folder / "A1-498-PRIVATE-RECOVERY-SCOPE-PROOF.json").write_text(
            json.dumps(proof, indent=2, ensure_ascii=False) + "\n", encoding="utf-8")
    print("A1_498_OWNER_PRIVATE_RECOVERY_SCOPE_PASS")
    print("A1_498_AUDIO_CORE_UNCHANGED")
    print("A1_498_PUBLIC_RELEASE_DISABLED")


if __name__ == "__main__":
    main()
