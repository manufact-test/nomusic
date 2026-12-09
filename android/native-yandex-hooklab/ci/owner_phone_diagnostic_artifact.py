"""Export exactly one private beta owner-phone APK after strict native acceptance."""
from __future__ import annotations

import hashlib
import shutil
from pathlib import Path

EXPECTED_VERDICT = "METRICA_READONLY_NATIVE_MAIN_75S_PASS_NOT_AUDIO"
OUTPUT_DIRECTORY = "celikom-a1-owner-phone-test"
OUTPUT_NAME = "CELIKOM-A1-BETA120-FCK-FILEINFO-RESPONSE-PREFETCH-WAIT-HONOR50-20261209.apk"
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
    if report.get("owner_apk_install_mode") not in (
            "UPDATE_EXISTING", "FRESH_INSTALL_AUTHORIZED"):
        raise ValueError("DIAGNOSTIC_EXPORT_INSTALL_MODE_NOT_AUTHORIZED")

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
    shutil.copyfile(source, target)
    size = target.stat().st_size
    if size < MIN_APK_BYTES or size > MAX_APK_BYTES:
        target.unlink(missing_ok=True)
        target_dir.rmdir()
        raise ValueError("DIAGNOSTIC_EXPORT_SIZE_OUT_OF_RANGE")
    source_hash = _sha256(source)
    target_hash = _sha256(target)
    if source_hash != target_hash:
        target.unlink(missing_ok=True)
        target_dir.rmdir()
        raise ValueError("DIAGNOSTIC_EXPORT_HASH_MISMATCH")
    return {"exported": True, "size_bytes": size, "sha256": target_hash}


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
