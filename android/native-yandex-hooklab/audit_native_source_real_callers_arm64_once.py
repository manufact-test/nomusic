#!/usr/bin/env python3
"""One-shot exact ARM64 Yandex #170gpr signed-source caller profile.

Downloads only the pinned 2026.10.3 #170gpr ARM64 XAPK, verifies all five
publisher-signed splits and the exact base APK SHA-256, profiles all five
direct Lnro.<init> callers, and writes a sanitized JSON report. APK/XAPK/DEX
bytes remain ephemeral and are never uploaded or committed.
"""
from __future__ import annotations

import argparse
import contextlib
import hashlib
import json
import os
import shutil
import sys
import tempfile
import zipfile
from pathlib import Path, PurePosixPath

HERE = Path(__file__).resolve().parent
REPO = HERE.parents[1]
sys.path.insert(0, str(REPO / "tools" / "android-native-gate1"))

import audit_gpr_apkpure_arm64_once as gpr
import audit_native_source_real_callers as callers
import audit_native_source_factory_register_handoff as factory_audit

EXPECTED_BASE_APK_SHA256 = "5ce6156efb40ae2c20db34eac6d7383568fdac5e4367137d8104320871b2716e"
EXPECTED_DIRECT_CALLERS = [
    "Lal8;->c",
    "Lmro;->c",
    "Lo4y;->a",
    "Lo4y;->b",
    "Lo4y;->c",
]


def _sdk_tool(name: str) -> str:
    path = shutil.which(name)
    if not path:
        raise RuntimeError("ANDROID_SIGNATURE_TOOL_MISSING_" + name.upper())
    return path


def _extract_and_verify_all_splits(xapk: Path, destination: Path) -> tuple[list[Path], dict]:
    if not xapk.is_file() or not zipfile.is_zipfile(xapk):
        raise ValueError("PINNED_XAPK_INVALID")

    destination.mkdir(parents=True, exist_ok=True)
    split_paths: list[Path] = []
    split_rows = []
    base_digest = None
    base_bytes = None

    with zipfile.ZipFile(xapk) as archive:
        if archive.testzip() is not None:
            raise ValueError("PINNED_XAPK_CRC_FAILURE")
        gpr.apk_entry_basenames(archive)
        infos = {
            PurePosixPath(info.filename).name: info
            for info in archive.infolist()
            if info.filename.lower().endswith(".apk")
        }
        if set(infos) != gpr.EXPECTED_APK_ENTRY_BASENAMES:
            raise ValueError("PINNED_XAPK_SPLIT_LAYOUT_MISMATCH")

        for index, basename in enumerate(sorted(infos)):
            info = infos[basename]
            if info.file_size > gpr.MAX_APK_BYTES:
                raise ValueError("PINNED_SPLIT_SIZE_LIMIT")
            split_path = destination / ("split-" + str(index) + ".apk")
            with archive.open(info) as source, split_path.open("wb") as target:
                shutil.copyfileobj(source, target)

            signer = gpr.verify_signature(split_path)
            identity = gpr.manifest_identity(split_path)
            if identity["package"] != gpr.PKG or identity["version_code"] != gpr.CODE:
                raise ValueError("PINNED_SPLIT_IDENTITY_MISMATCH")
            if signer["certificate_sha256"] != gpr.OFFICIAL_CERT_SHA256:
                raise ValueError("PINNED_SPLIT_SIGNER_MISMATCH")

            digest = hashlib.sha256(split_path.read_bytes()).hexdigest()
            if basename == gpr.BASE_APK_NAME:
                if identity["version"] != gpr.VERSION:
                    raise ValueError("PINNED_BASE_VERSION_MISMATCH")
                if digest != EXPECTED_BASE_APK_SHA256:
                    raise ValueError("PINNED_BASE_APK_SHA256_MISMATCH")
                base_digest = digest
                base_bytes = split_path.stat().st_size

            split_paths.append(split_path)
            split_rows.append({
                "name": basename,
                "bytes": split_path.stat().st_size,
                "sha256": digest,
                "package": identity["package"],
                "version_code": identity["version_code"],
                "version": identity["version"] if basename == gpr.BASE_APK_NAME else None,
                "publisher_signature_verified": True,
                "signer_sha256": signer["certificate_sha256"],
            })

    if len(split_paths) != 5 or base_digest != EXPECTED_BASE_APK_SHA256:
        raise ValueError("PINNED_FIVE_SPLIT_OR_BASE_APK_CHECK_FAILED")

    return split_paths, {
        "signed_split_count": len(split_paths),
        "official_signer_sha256": gpr.OFFICIAL_CERT_SHA256,
        "official_signer_sha1": gpr.OFFICIAL_CERT_SHA1,
        "base_apk_bytes": base_bytes,
        "base_apk_sha256": base_digest,
        "splits": split_rows,
    }


def run(report_path: Path) -> dict:
    if os.environ.get("GITHUB_ACTIONS") != "true":
        raise RuntimeError("SIGNED_PUBLISHER_CI_ONLY")

    # The pinned verifier normally resolves tools through ANDROID_HOME.
    # This workflow installs the official Ubuntu aapt/apksigner packages.
    gpr.sdk_tool = _sdk_tool

    with tempfile.TemporaryDirectory(prefix="celikom-exact-170gpr-arm64-") as raw_temp:
        temp = Path(raw_temp)
        xapk = temp / "yandex-music-2026-10-3-170gpr-arm64.xapk"
        split_dir = temp / "verified-splits"

        with contextlib.redirect_stdout(_Capture()):
            url = gpr.metadata()

        xapk_bytes, xapk_sha256, xapk_sha1 = gpr.download(url, xapk)
        if xapk_bytes != gpr.EXPECTED_XAPK_BYTES or xapk_sha1 != gpr.EXPECTED_XAPK_SHA1:
            raise ValueError("PINNED_ARM64_XAPK_IDENTITY_MISMATCH")

        split_paths, publisher = _extract_and_verify_all_splits(xapk, split_dir)

        # The existing signed-source analyzers consume the verified five splits.
        profile = callers.inspect_targets(split_paths)
        factory_report = factory_audit.scan_signed(split_paths)

        census_rows = factory_report.get("six_dex_callers", {}).get(
            "candidate_direct_callers", []
        )
        target = next((
            row for row in census_rows
            if row.get("method", {}).get("owner") == "Lnro;"
            and row.get("method", {}).get("method") == "<init>"
        ), None)
        if not target:
            raise ValueError("LNRO_DIRECT_CALLER_CENSUS_MISSING")

        actual_callers = sorted(set(target.get("caller_hints", [])))
        if target.get("callers") != 5 or actual_callers != EXPECTED_DIRECT_CALLERS:
            raise ValueError("LNRO_DIRECT_CALLER_CENSUS_CHANGED")

        method_profiles = profile.get("source_factory_direct_caller_method_profiles", [])
        profiled_callers = sorted({
            row.get("method", {}).get("owner", "") + "->" + row.get("method", {}).get("method", "")
            for row in method_profiles
            if row.get("method_body_profiled") is True
        } & set(EXPECTED_DIRECT_CALLERS))
        missing = sorted(set(EXPECTED_DIRECT_CALLERS) - set(profiled_callers))
        if missing:
            raise ValueError("DIRECT_CALLER_METHOD_BODIES_NOT_PROFILED")

        local = factory_report.get("source_local_flow", {})
        factory_summary = {
            "exact_source_factory_basic_block_witness": factory_report.get(
                "exact_source_factory_basic_block_witness", False
            ),
            "exact_source_interface_return_to_wrapper_constructor_witness": factory_report.get(
                "exact_source_interface_return_to_wrapper_constructor_witness", False
            ),
            "pre_decoder_prepare_binding_proven": factory_report.get(
                "pre_decoder_prepare_binding_proven", False
            ),
            "same_current_track_identity_not_proven": local.get(
                "same_current_track_identity_not_proven", True
            ),
            "focused_source_methods": local.get("focused_source_methods", 0),
            "six_dex_callers": factory_report["six_dex_callers"],
            "source_local_flow": local,
        }
        profile["factory_register_audit"] = factory_summary
        profile["wrapper_field_identity_join"] = callers.classify_wrapper_field_identity_join(
            method_profiles, factory_report
        )
        profile["semantic_hook_candidate_matrix"] = callers.classify_semantic_hook_candidates(
            method_profiles, factory_report
        )

        report = {
            "verdict": "SIGNED_ARM64_170GPR_FIVE_CALLER_BODIES_PROFILED",
            "publisher_target": {
                "package": gpr.PKG,
                "version": gpr.VERSION,
                "version_code": gpr.CODE,
                "abi": gpr.ARCH,
                "xapk_bytes": xapk_bytes,
                "xapk_sha256": xapk_sha256,
                "xapk_sha1": xapk_sha1,
                "base_apk_bytes": publisher["base_apk_bytes"],
                "base_apk_sha256": publisher["base_apk_sha256"],
                "signed_split_count": publisher["signed_split_count"],
                "official_signer_sha256": publisher["official_signer_sha256"],
                "official_signer_sha1": publisher["official_signer_sha1"],
                "publisher_signature_verified": True,
                "splits": publisher["splits"],
            },
            "audit": profile,
            "direct_constructor_caller_coverage": {
                "expected": EXPECTED_DIRECT_CALLERS,
                "profiled": profiled_callers,
                "missing": missing,
                "all_five_bodies_profiled": not missing,
            },
            "proof_limits": {
                "selected_track_or_mediaitem_identity_proven": False,
                "pre_decoder_prepare_binding_proven": False,
                "decoder_prepare_boundary_proven": False,
                "runtime_source_selection_proven": False,
                "continuous_hook_to_decoder_chain_proven": False,
                "hook_callsite_selected": False,
            },
            "handling": {
                "publisher_apk_or_xapk_uploaded": False,
                "publisher_dex_bytes_uploaded": False,
                "only_sanitized_json_report_retained": True,
                "binary_inputs_deleted_after_audit": True,
                "owner_phone_touched": False,
                "celikom_runtime_changed": False,
            },
        }

    report_path.parent.mkdir(parents=True, exist_ok=True)
    report_path.write_text(
        json.dumps(report, sort_keys=True, ensure_ascii=False, indent=2) + "\n",
        encoding="utf-8",
    )
    return report


class _Capture:
    def write(self, value):
        return len(value)

    def flush(self):
        return None


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--report", required=True, type=Path)
    args = parser.parse_args()
    report = run(args.report)
    print(json.dumps({
        "verdict": report["verdict"],
        "publisher_target": report["publisher_target"],
        "direct_constructor_caller_coverage": report["direct_constructor_caller_coverage"],
        "semantic_hook_candidate_matrix": report["audit"]["semantic_hook_candidate_matrix"],
        "proof_limits": report["proof_limits"],
        "handling": report["handling"],
        "report_path": str(args.report),
    }, sort_keys=True, ensure_ascii=False))
    return 0


if __name__ == "__main__":
    try:
        raise SystemExit(main())
    except (RuntimeError, ValueError, OSError, zipfile.BadZipFile) as exc:
        print(json.dumps({
            "verdict": "SIGNED_ARM64_170GPR_CALLER_AUDIT_INCOMPLETE",
            "error_class": type(exc).__name__,
            "error": str(exc)[:160],
            "hook_callsite_selected": False,
            "runtime_source_selection_proven": False,
        }, sort_keys=True))
        raise SystemExit(2)
