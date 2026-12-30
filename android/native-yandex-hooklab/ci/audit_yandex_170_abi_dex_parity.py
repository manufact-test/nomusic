#!/usr/bin/env python3
"""Compare the exact #170gpr ARM64 target with the prior signed ARMv7 audit input.

This is a read-only ABI-variant DEX parity check. Both archives must independently
match the exact publisher-signed package/version and pinned source hash. It
exports only hashes and counts; APK/DEX bytes remain in ephemeral CI storage.
"""
from __future__ import annotations

import hashlib
import json
import os
import re
import sys
import tempfile
import zipfile
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE.parent))
sys.path.insert(0, str(HERE.parents[2] / "tools" / "android-native-gate1"))

import audit_gpr_apkpure_once as armv7_gpr
import audit_gpr_apkpure_arm64_once as arm64_gpr
import clone_native_splits_ephemeral as prior_source_pin


def dex_hashes(apk: Path) -> dict[str, str]:
    with zipfile.ZipFile(apk) as archive:
        names = sorted(
            name for name in archive.namelist()
            if re.fullmatch(r"classes[0-9]*\.dex", name)
        )
        if not names or names[0] != "classes.dex":
            raise ValueError("ABI_BASE_APK_DEX_MISSING")
        return {
            name: hashlib.sha256(archive.read(name)).hexdigest()
            for name in names
        }


def compare_dex_maps(arm64: dict[str, str], armv7: dict[str, str]) -> dict:
    common = sorted(set(arm64) & set(armv7))
    matches = sum(arm64[name] == armv7[name] for name in common)
    names_identical = set(arm64) == set(armv7)
    return {
        "dex_entry_names_identical": names_identical,
        "dex_entry_count_arm64": len(arm64),
        "dex_entry_count_armv7": len(armv7),
        "common_dex_entry_count": len(common),
        "identical_dex_hash_count": matches,
        "all_dex_bytes_identical": names_identical and matches == len(arm64),
    }


def base_apk(apks: list[Path]) -> Path:
    candidates = []
    for apk in apks:
        with zipfile.ZipFile(apk) as archive:
            if "classes.dex" in archive.namelist():
                candidates.append(apk)
    if len(candidates) != 1:
        raise ValueError("ABI_EXACTLY_ONE_BASE_APK_REQUIRED")
    return candidates[0]


def run(arm64_apk: Path) -> dict:
    if os.environ.get("GITHUB_ACTIONS") != "true":
        raise RuntimeError("SIGNED_ABI_PARITY_CI_ONLY")
    if not arm64_apk.is_file():
        raise ValueError("ARM64_BASE_APK_MISSING")
    arm64_identity = arm64_gpr.verify(arm64_apk)
    arm64_hashes = dex_hashes(arm64_apk)

    with tempfile.TemporaryDirectory(prefix="celikom-yandex-170-abi-parity-") as temp:
        root = Path(temp)
        archive = root / "yandex-music-2026-10-3-170gpr-armv7.xapk"
        archive_bytes, archive_sha256 = armv7_gpr.download(archive)
        if (
            archive_bytes != 60433885
            or archive_sha256 != prior_source_pin.ARCHIVE_SHA
        ):
            raise ValueError("ARMV7_PRIOR_SOURCE_ARCHIVE_PIN_MISMATCH")
        apks = armv7_gpr.split_apks(archive, root)
        if len(apks) != 5:
            raise ValueError("ARMV7_EXPECTED_FIVE_SIGNED_SPLITS")
        armv7_gpr.inspect_publisher(apks)
        armv7_base = base_apk(apks)
        armv7_hashes = dex_hashes(armv7_base)
        comparison = compare_dex_maps(arm64_hashes, armv7_hashes)
        return {
            "verdict": "Yandex_170_ABI_DEX_PARITY_COMPLETE",
            "package": arm64_identity["package"],
            "version": arm64_identity["version"],
            "version_code": arm64_identity["version_code"],
            "official_signer_sha256": arm64_identity["certificate_sha256"],
            "arm64": {
                "base_apk_sha256": hashlib.sha256(arm64_apk.read_bytes()).hexdigest(),
                "dex_sha256": arm64_hashes,
            },
            "armv7": {
                "xapk_bytes": archive_bytes,
                "xapk_sha256": archive_sha256,
                "base_apk_sha256": hashlib.sha256(armv7_base.read_bytes()).hexdigest(),
                "dex_sha256": armv7_hashes,
            },
            "comparison": comparison,
            "prior_armv7_static_audit_transferable_to_arm64": comparison[
                "all_dex_bytes_identical"
            ],
            "apk_or_dex_exported": False,
            "binary_modified_or_installed": False,
        }


if __name__ == "__main__":
    try:
        if len(sys.argv) != 2:
            raise ValueError("ARM64_BASE_APK_ARGUMENT_REQUIRED")
        print(json.dumps(run(Path(sys.argv[1])), sort_keys=True))
    except (RuntimeError, ValueError, OSError, zipfile.BadZipFile) as exc:
        print(json.dumps({
            "verdict": "Yandex_170_ABI_DEX_PARITY_BLOCKED",
            "error_class_only": type(exc).__name__,
            "prior_armv7_static_audit_transferable_to_arm64": False,
        }))
        sys.exit(2)
