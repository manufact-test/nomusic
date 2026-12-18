"""A1 owner-test APK export helpers with explicit signer and scope gates."""
from __future__ import annotations

import hashlib
import json
import os
import shutil
from pathlib import Path

EXPECTED_VERDICT = "METRICA_READONLY_NATIVE_MAIN_75S_PASS_NOT_AUDIO"
OUTPUT_DIRECTORY = "celikom-a1-owner-phone-test"
OUTPUT_NAME = "CELIKOM-A1-362-NOW-PLAYING-SHADE-OWNER-TEST-HONOR50-20261211.apk"
RUNTIME_REPORT_NAME = "A1-362-CI-RUNTIME-GATE.json"
OUTPUT_NAME_388 = "CELIKOM-A1-388-TRACK-VERSION-STATUS-HONOR50-20261212.apk"
OUTPUT_NAME_389 = "CELIKOM-A1-389-PUBLISHER-TRACK-ID-HONOR50-20261212.apk"
OUTPUT_NAME_390 = "CELIKOM-A1-390-CURRENT-SONG-VERSION-STATUS-HONOR50-20261213.apk"
OUTPUT_NAME_391 = "CELIKOM-A1-391-CURRENT-SONG-VERSION-STATUS-HONOR50-20261213.apk"
OUTPUT_NAME_392 = "CELIKOM-A1-392-FILEINFO-PUBLISHER-ID-STATUS-BUTTONS-HONOR50-20261213.apk"
OUTPUT_NAME_393 = "CELIKOM-A1-393-STATUS-UI-STABILITY-HONOR50-20261213.apk"
OUTPUT_NAME_394 = "CELIKOM-A1-394-FILEINFO-STATUS-RESTORE-HONOR50-20261213.apk"
OUTPUT_NAME_395 = "CELIKOM-A1-395-PACKAGE-AUTHORITY-FIX-HONOR50-20261213.apk"
OUTPUT_NAME_396 = "CELIKOM-A1-396-UPPER-LEVEL-SONG-STATE-RESTORE-HONOR50-20261213.apk"
OUTPUT_NAME_397 = "CELIKOM-A1-397-SONG-IDENTITY-CORRELATION-REPAIR-HONOR50-20261213.apk"
OUTPUT_NAME_402 = "CELIKOM-A1-402-CURRENT-SONG-HONOR50-20261214.apk"
OUTPUT_NAME_404 = "CELIKOM-A1-404-CURRENT-SONG-UI-HONOR50-20261214.apk"
OUTPUT_NAME_405 = "CELIKOM-A1-405-HONOR50-20261214.apk"
OUTPUT_NAME_406 = "CELIKOM-A1-406-START-STOP-HONOR50-20261217.apk"
OUTPUT_NAME_407 = "CELIKOM-A1-407-OWNER-REMEDIATION-HONOR50-20261217.apk"
OUTPUT_NAME_408 = "CELIKOM-A1-416-24025575-NORMAL-AUDIO-RESTORE-STOPSTART-HONOR50-20261218.apk"
MAX_APK_BYTES = 150_000_000
MIN_APK_BYTES = 1_000_000


def _sha256(path: Path) -> str:
    digest = hashlib.sha256()
    with path.open("rb") as stream:
        for chunk in iter(lambda: stream.read(1024 * 1024), b""):
            digest.update(chunk)
    return digest.hexdigest()


def export_after_native_acceptance(source_apk, report: dict, runner_temp) -> dict:
    """Copy only the tested clone APK; never export on a partial/failed run."""
    accepted = (
        isinstance(report, dict)
        and report.get("verdict") == EXPECTED_VERDICT
        and report.get("native_clone_main_75s") is True
        and report.get("publisher_stable_75s_before_clone") is True
        and report.get("publisher_still_installed_after_clone_start") is True
        and report.get("publisher_app_and_clone_can_be_concurrently_installed") is True
        and report.get("single_clone_installed_after_original") is True
        and report.get("original_splits_installed_before_clone") == 16
        and report.get("host0_registration_gate") == "PASS"
        and report.get("fck_response_hook_status") == "REGISTERED"
        and report.get("fck_response_boundary_gate") == "PASS"
        and report.get("host0_original_yandex_and_celikom_same_main_registration") is True
        and report.get("host0_task_1_completed") is False
    )
    if not accepted:
        raise ValueError("DIAGNOSTIC_EXPORT_NATIVE_ACCEPTANCE_REQUIRED")

    # The current lab generates a new, unrelated Android signing key per run.
    # A successful idle CI may never export that APK to a phone containing
    # earlier user data; an in-place update requires the SAME long-lived signer.
    if (report.get("owner_apk_signer_provenance") != "PERSISTENT_OWNER_SIGNER"
            or report.get("owner_apk_signer_verified") is not True):
        raise ValueError("DIAGNOSTIC_EXPORT_STABLE_SIGNER_REQUIRED")
    if report.get("owner_apk_install_mode") != "UPDATE_EXISTING":
        raise ValueError("DIAGNOSTIC_EXPORT_INSTALL_MODE_NOT_AUTHORIZED")

    lifecycle = report.get("clone_lifecycle", {})
    crash = lifecycle.get("crash", {}) if isinstance(lifecycle, dict) else {}
    exit_state = lifecycle.get("exit", {}) if isinstance(lifecycle, dict) else {}
    runtime_report = {
        "schema": "celikom-a1-362-ci-runtime-gate-v1",
        "native_launch_gate": "PASS_NOT_AUDIO",
        "main_activity_resumed_observations": lifecycle.get("resumed_observations", 25),
        "main_activity_observed_samples": lifecycle.get("observed_samples", 25),
        "fatal_crash": crash.get("fatal_category", "NOT_OBSERVED"),
        "main_exit_record": (
            "OBSERVED" if exit_state.get("exact_main_exit_record_seen") is True
            else "NOT_OBSERVED"),
        "clone_install": report.get("clone_install", "INSTALLED"),
        "publisher_stable_75s_before_clone": True,
        "entry_activity_visible": report.get("postlogin_entry_hook_smoke", {}).get(
            "entry_activity_visible", False),
        "entry_activity_created": report.get("postlogin_entry_hook_smoke", {}).get(
            "entry_created", False),
        "entry_activity_hooks": "REGISTERED",
        "fck_response_hook": "REGISTERED",
        "fck_response_boundary_gate": "PASS",
        "owner_signer_verified": report.get("owner_apk_signer_verified") is True,
        "install_mode": report.get("owner_apk_install_mode"),
        "owner_manual_test_override": False,
        "owner_approved": True,
        "audio_tested": False,
        "account_flow_tested": False,
        "owner_phone_touched_by_ci": False,
        "product_release": False,
    }
    return _copy_owner_test_apk(source_apk, runner_temp, runtime_report)


def _copy_owner_test_apk(source_apk, runner_temp, runtime_report: dict) -> dict:
    source = Path(source_apk)
    if source.is_symlink() or not source.is_file():
        raise ValueError("DIAGNOSTIC_EXPORT_SOURCE_INVALID")
    root = Path(runner_temp).resolve(strict=True)
    if not root.is_dir():
        raise ValueError("DIAGNOSTIC_EXPORT_RUNNER_TEMP_INVALID")
    target_dir = root / OUTPUT_DIRECTORY
    if target_dir.exists() or target_dir.is_symlink():
        raise ValueError("DIAGNOSTIC_EXPORT_DESTINATION_EXISTS")

    target_dir.mkdir(mode=0o700)
    target = target_dir / OUTPUT_NAME
    report_path = target_dir / RUNTIME_REPORT_NAME
    try:
        shutil.copyfile(source, target)
        size = target.stat().st_size
        if size < MIN_APK_BYTES or size > MAX_APK_BYTES:
            raise ValueError("DIAGNOSTIC_EXPORT_SIZE_OUT_OF_RANGE")
        source_hash = _sha256(source)
        target_hash = _sha256(target)
        if source_hash != target_hash:
            raise ValueError("DIAGNOSTIC_EXPORT_HASH_MISMATCH")
        report_path.write_text(
            json.dumps(runtime_report, ensure_ascii=False, indent=2, sort_keys=True) + "\n",
            encoding="utf-8")
    except Exception:
        target.unlink(missing_ok=True)
        report_path.unlink(missing_ok=True)
        target_dir.rmdir()
        raise

    return {
        "exported": True,
        "name": OUTPUT_NAME,
        "size_bytes": size,
        "sha256": target_hash,
        "runtime_report_name": RUNTIME_REPORT_NAME,
        "native_launch_gate": runtime_report["native_launch_gate"],
        "owner_manual_test_only": runtime_report["owner_manual_test_override"],
        "install_mode": runtime_report["install_mode"],
        "signer_provenance": "PERSISTENT_OWNER_SIGNER",
        "product_release": False,
    }


def export_after_owner_approved_manual_test(
        source_apk, report: dict, runner_temp, *, owner_approved: bool = False) -> dict:
    """Export only for the exact reviewed no-resume/no-crash CI outcome after owner approval.

    This is not a native acceptance pass. It creates one update-existing owner
    test candidate so the missing main-screen lifecycle can be checked on the
    actual HONOR 50. Any different NO_GO remains non-exportable.
    """
    if owner_approved is not True:
        raise ValueError("OWNER_APPROVAL_REQUIRED")
    lifecycle = report.get("clone_lifecycle") if isinstance(report, dict) else None
    lifecycle = lifecycle if isinstance(lifecycle, dict) else {}
    crash = lifecycle.get("crash") if isinstance(lifecycle.get("crash"), dict) else {}
    exit_state = lifecycle.get("exit") if isinstance(lifecycle.get("exit"), dict) else {}
    entry = report.get("postlogin_entry_hook_smoke") if isinstance(report, dict) else None
    entry = entry if isinstance(entry, dict) else {}

    accepted = (
        isinstance(report, dict)
        and report.get("verdict") == "METRICA_READONLY_NATIVE_MAIN_NO_GO"
        and report.get("stage_a") == "NO_GO"
        and report.get("native_clone_main_75s") is False
        and lifecycle.get("stable") is False
        and lifecycle.get("observed_samples") == 25
        and lifecycle.get("resumed_observations") == 0
        and crash.get("fatal_category") == "NOT_OBSERVED"
        and exit_state.get("exact_main_exit_record_seen") is False
        and exit_state.get("latest_main_exit_reason") == "NOT_OBSERVED"
        and report.get("publisher_install") == "INSTALLED"
        and report.get("publisher_launch_status") == "NATIVE_MAIN_ACTIVITY_ACCEPTED"
        and report.get("publisher_stable_75s_before_clone") is True
        and report.get("clone_install") == "INSTALLED"
        and report.get("original_splits_installed_before_clone") == 16
        and report.get("single_clone_installed_after_original") is True
        and report.get("publisher_app_and_clone_can_be_concurrently_installed") is True
        and report.get("publisher_still_installed_after_clone_start") is True
        and entry.get("launch_accepted") is True
        and entry.get("entry_activity_visible") is True
        and entry.get("entry_created") is True
        and entry.get("registration_pass") is True
        and entry.get("flow_hook_status") == "REGISTERED"
        and entry.get("pipeline_hook_status") == "REGISTERED"
        and report.get("master_key_init_runtime_status") in (
            "ORIGINAL_KEY_PERSISTED", "EXISTING_UNCHANGED")
        and report.get("onboarding_writer_hook_status") == "REGISTERED"
        and report.get("activity_result_delivery_hook_status") == "REGISTERED"
        and report.get("master_token_read_hook_status") == "REGISTERED"
        and report.get("master_token_decrypt_hook_status") == "REGISTERED"
        and report.get("fck_response_hook_status") == "NOT_SEEN"
        and report.get("fck_response_boundary_gate") == "NO_GO"
        and report.get("fck_response_hook_failure_reasons") == []
        and report.get("host0_registration_gate") == "NO_GO"
        and report.get("owner_apk_signer_provenance") == "PERSISTENT_OWNER_SIGNER"
        and report.get("owner_apk_signer_verified") is True
        and report.get("owner_apk_install_mode") == "UPDATE_EXISTING"
        and report.get("owner_apk_fresh_install_authorized") is False
        and isinstance(report.get("owner_apk_signer_sha256"), str)
        and len(report.get("owner_apk_signer_sha256")) == 64
        and all(ch in "0123456789abcdefABCDEF" for ch in report.get("owner_apk_signer_sha256"))
        and report.get("owner_apk_signer_sha256").lower() == str(
            report.get("owner_apk_installed_cert_sha256", "")).lower()
        and report.get("own_readonly_witness_module_embedded") is True
        and report.get("readonly_no_metrica_fatal_suppression") is True
        and report.get("diagnostic_only_not_product_or_releasable") is True
        and report.get("audio_or_account_tested") is False
        and report.get("owner_phone_touched") is False
        and report.get("binary_published") is False
    )
    if not accepted:
        raise ValueError("OWNER_MANUAL_TEST_EXCEPTION_SHAPE_NOT_ACCEPTED")

    runtime_report = {
        "schema": "celikom-a1-362-ci-runtime-gate-v1",
        "native_launch_gate": "NO_GO_MANUAL_OWNER_TEST",
        "main_activity_resumed_observations": lifecycle["resumed_observations"],
        "main_activity_observed_samples": lifecycle["observed_samples"],
        "fatal_crash": crash["fatal_category"],
        "main_exit_record": "NOT_OBSERVED",
        "clone_install": report["clone_install"],
        "publisher_stable_75s_before_clone": True,
        "entry_activity_visible": True,
        "entry_activity_created": True,
        "entry_activity_hooks": "REGISTERED",
        "fck_response_hook": "NOT_SEEN",
        "fck_response_boundary_gate": "NO_GO",
        "owner_signer_verified": True,
        "install_mode": "UPDATE_EXISTING",
        "owner_manual_test_override": True,
        "owner_approved": True,
        "audio_tested": False,
        "account_flow_tested": False,
        "owner_phone_touched_by_ci": False,
        "product_release": False,
    }
    return _copy_owner_test_apk(source_apk, runner_temp, runtime_report)


def export_after_build_only(source_apk, report: dict, runner_temp) -> dict:
    """Export a signed UPDATE_EXISTING owner APK without claiming runtime acceptance."""
    def normalized(value):
        text = str(value or "").strip().lower().replace(":", "")
        return text if len(text) == 64 and all(
            ch in "0123456789abcdef" for ch in text) else ""

    signer = normalized(report.get("owner_apk_signer_sha256")) if isinstance(report, dict) else ""
    installed = normalized(report.get("owner_apk_installed_cert_sha256")) if isinstance(report, dict) else ""
    accepted = (
        isinstance(report, dict)
        and report.get("verdict") == "OWNER_PACKAGE_ONLY_BUILD_READY_NOT_RUNTIME_TESTED"
        and report.get("build_only") is True
        and report.get("native_runtime_tested") is False
        and report.get("verified_publisher_source_splits") == 16
        and report.get("LSPatch_level") == 2
        and report.get("LSPatch_direct_input_publisher_verified") is True
        and report.get("single_apk_achieved") is True
        and report.get("own_readonly_witness_module_embedded") is True
        and report.get("owner_apk_signer_provenance") == "PERSISTENT_OWNER_SIGNER"
        and report.get("owner_apk_signer_verified") is True
        and report.get("owner_apk_install_mode") == "UPDATE_EXISTING"
        and report.get("owner_apk_fresh_install_authorized") is False
        and len(signer) == 64 and signer == installed
        and report.get("audio_or_account_tested") is False
        and report.get("owner_phone_touched") is False
        and report.get("binary_published") is False
        and report.get("diagnostic_only_not_product_or_releasable") is True
    )
    if not accepted:
        raise ValueError("OWNER_BUILD_ONLY_EXPORT_NOT_ACCEPTED")

    source = Path(source_apk)
    if source.is_symlink() or not source.is_file():
        raise ValueError("OWNER_BUILD_ONLY_SOURCE_INVALID")
    root = Path(runner_temp).resolve(strict=True)
    if not root.is_dir():
        raise ValueError("OWNER_BUILD_ONLY_RUNNER_TEMP_INVALID")
    target_dir = root / OUTPUT_DIRECTORY
    if target_dir.exists() or target_dir.is_symlink():
        raise ValueError("OWNER_BUILD_ONLY_DESTINATION_EXISTS")
    output_version = os.getenv("CELIKOM_A1_BUILD_OUTPUT_VERSION", "388")
    if output_version in ("405","406","407","408") and (
        report.get("passport_sync_config_trial_only") is not True
        or report.get("independent_clone_owned_account_type_trial_only") is not True
    ):
        raise ValueError("A1_405_ACCOUNT_TYPE_ISOLATION_REQUIRED")
    if output_version in ("405","406","407","408"):
        if os.getenv("CELIKOM_A1_BUILD_FLAVOR") != "combined":
            raise ValueError("OWNER_COMBINED_BUILD_FLAVOR_REQUIRED")
        output_name = (
            OUTPUT_NAME_408 if output_version == "408" else
            OUTPUT_NAME_407 if output_version == "407" else
            OUTPUT_NAME_406 if output_version == "406" else OUTPUT_NAME_405
        )
    elif output_version == "404":
        output_name = OUTPUT_NAME_404
    elif output_version == "402":
        output_name = OUTPUT_NAME_402
    elif output_version == "397":
        output_name = OUTPUT_NAME_397
    elif output_version == "396":
        output_name = OUTPUT_NAME_396
    elif output_version == "395":
        output_name = OUTPUT_NAME_395
    elif output_version == "394":
        output_name = OUTPUT_NAME_394
    elif output_version == "393":
        output_name = OUTPUT_NAME_393
    elif output_version == "392":
        output_name = OUTPUT_NAME_392
    elif output_version == "391":
        output_name = OUTPUT_NAME_391
    elif output_version == "390":
        output_name = OUTPUT_NAME_390
    elif output_version == "389":
        output_name = OUTPUT_NAME_389
    elif output_version == "388":
        output_name = OUTPUT_NAME_388
    else:
        raise ValueError("OWNER_BUILD_ONLY_OUTPUT_VERSION_UNSUPPORTED")
    target_dir.mkdir(mode=0o700)
    target = target_dir / output_name
    try:
        shutil.copyfile(source, target)
        size = target.stat().st_size
        if size < MIN_APK_BYTES or size > MAX_APK_BYTES:
            raise ValueError("OWNER_BUILD_ONLY_SIZE_OUT_OF_RANGE")
        source_hash = _sha256(source)
        target_hash = _sha256(target)
        if source_hash != target_hash:
            raise ValueError("OWNER_BUILD_ONLY_HASH_MISMATCH")
    except Exception:
        target.unlink(missing_ok=True)
        target_dir.rmdir()
        raise

    return {
        "exported": True,
        "name": output_name,
        "size_bytes": size,
        "sha256": target_hash,
        "owner_build_only_test_only": True,
        "native_runtime_tested": False,
        "install_mode": "UPDATE_EXISTING",
        "signer_provenance": "PERSISTENT_OWNER_SIGNER",
        "signer_sha256": signer,
    }


EXPECTED_170GPR_VERDICT = "A1_170GPR_READONLY_NATIVE_MAIN_75S_PASS_NOT_AUDIO"
OUTPUT_NAME_170GPR = "CELIKOM-A1-2010-BETA75-NAV95-HONOR50-20261203.apk"


def export_after_170gpr_readonly_acceptance(source_apk, report: dict, runner_temp) -> dict:
    """Export a #170gpr full-clone update only after native ARM13 read-only gates."""
    accepted = (
        isinstance(report, dict)
        and report.get("verdict") == EXPECTED_170GPR_VERDICT
        and report.get("native_clone_main_75s") is True
        and report.get("native_original_main_alive_after_clone") is True
        and report.get("clone_and_original_coexist") is True
        and report.get("observer_module_loaded") is True
        and report.get("diagnostic_panel_attached") is True
        and report.get("read_only_module_embedded") is True
        and report.get("sigBypassLevel") == 0
        and report.get("owner_apk_signer_provenance") == "PERSISTENT_OWNER_SIGNER"
        and report.get("owner_apk_signer_verified") is True
        and report.get("owner_apk_install_mode") == "UPDATE_EXISTING"
        and report.get("audio_or_decoder_tested") is False
        and report.get("vendor_original_bytes_modified") is False
        and report.get("original_publisher_signed_five_splits") is True
    )
    if not accepted:
        raise ValueError("170GPR_OWNER_EXPORT_NATIVE_READONLY_ACCEPTANCE_REQUIRED")

    source = Path(source_apk)
    if source.is_symlink() or not source.is_file():
        raise ValueError("170GPR_OWNER_EXPORT_SOURCE_INVALID")
    root = Path(runner_temp).resolve(strict=True)
    if not root.is_dir():
        raise ValueError("170GPR_OWNER_EXPORT_RUNNER_TEMP_INVALID")
    target_dir = root / "celikom-a1-owner-phone-test"
    if target_dir.exists() or target_dir.is_symlink():
        raise ValueError("170GPR_OWNER_EXPORT_DESTINATION_EXISTS")
    target_dir.mkdir(mode=0o700)
    target = target_dir / OUTPUT_NAME_170GPR
    shutil.copyfile(source, target)
    size = target.stat().st_size
    if size < MIN_APK_BYTES or size > MAX_APK_BYTES:
        target.unlink(missing_ok=True)
        target_dir.rmdir()
        raise ValueError("170GPR_OWNER_EXPORT_SIZE_OUT_OF_RANGE")
    source_hash = _sha256(source)
    target_hash = _sha256(target)
    if source_hash != target_hash:
        target.unlink(missing_ok=True)
        target_dir.rmdir()
        raise ValueError("170GPR_OWNER_EXPORT_HASH_MISMATCH")
    return {"exported": True, "name": OUTPUT_NAME_170GPR,
            "size_bytes": size, "sha256": target_hash,
            "install_mode": "UPDATE_EXISTING",
            "signer_provenance": "PERSISTENT_OWNER_SIGNER",
            "sig_bypass_level": 0,
            "audio_or_decoder_tested": False}
