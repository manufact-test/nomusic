#!/usr/bin/env python3
"""Read-only cross-reference of ChromaSync hook targets to its exact embedded Yandex host."""
from __future__ import annotations

import argparse
import hashlib
import io
import json
import re
import zipfile
from pathlib import Path

MODULE_DIR = Path(__file__).resolve().parent.parent
import sys
sys.path.insert(0, str(MODULE_DIR.parents[1] / "tools" / "android-native-gate1"))
sys.path.insert(0, str(MODULE_DIR))
sys.path.insert(0, str(MODULE_DIR / "ci"))

from audit_native_selected_item_handoff import method_definitions_with_flags
from inspect_android_host import Dex, DEX_MAX

PINNED_OUTER_BYTES = 102572843
PINNED_OUTER_SHA256 = "4e6edb1c471f6b3715eae4c0a35f0bd898b0daaa87f3f8fb3ba0b20d1638b53d"
ORIGIN_APK_PATH = "assets/lspatch/origin.apk"
ORIGIN_APK_MAX_BYTES = 110 * 1024 * 1024
EXPECTED_ORIGIN_DEX_COUNT = 6
# The pinned outer APK's exact binary manifest was already inspected offline.
EMBEDDED_HOST_VERSION = "2025.10.4 #120.1rur"

FIXED_CANDIDATES = {
    "aC7", "yEa", "lLb", "dA9", "QAa", "QAa$a", "QAa$a$a", "QAa$b",
    "Of6", "gA9", "UC2", "lx9$d", "fCa", "VN7", "Cq1", "bz8", "tCa",
    "f6a", "EDa", "uS9", "xf6", "zA9", "Hd6",
    "CC2", "CC2$a", "tK2", "lC2", "PF3", "NP5", "Ir8", "Sr4",
    "Oxa", "AA4$d", "UAa", "TAa",
}
TARGET_OWNERS = {
    "LaC7;", "LyEa;", "LlLb;", "LdA9;", "LQAa;", "LOf6;", "LgA9;",
    "LUC2;", "Llx9$d;", "LfCa;", "LVN7;", "LCq1;", "Lbz8;", "LtCa;",
    "Lf6a;", "LEDa;", "LCC2;", "LtK2;", "LlC2;", "LPF3;", "LNP5;",
    "LIr8;", "LSr4;", "LOxa;", "LAA4$d;", "LUAa;", "LTAa;",
    "Lcom/yandex/music/shared/player/download2/exo/c;",
}
METHOD_NAMES = {
    "if", "for", "goto", "else", "while", "final",
    "createDataSource", "open", "read", "close",
}


def sha256(data: bytes) -> str:
    return hashlib.sha256(data).hexdigest()


def validate_module_report(module_report: dict) -> None:
    if module_report.get("verdict") != "CHROMASYNC_MODULE_STATIC_AUDIT_COMPLETE":
        raise ValueError("MODULE_AUDIT_NOT_COMPLETE")
    outer = module_report.get("outer_artifact", {})
    if outer.get("sha256") != PINNED_OUTER_SHA256:
        raise ValueError("MODULE_REPORT_OUTER_APK_MISMATCH")
    metadata = module_report.get("module_metadata", {})
    if "app.chromasync.yamclone" not in metadata.get("scope", []):
        raise ValueError("MODULE_SCOPE_MISMATCH")
    if "app.mywave.injector.MainHook" not in metadata.get("entrypoints", []):
        raise ValueError("MODULE_ENTRYPOINT_MISMATCH")


def module_candidate_names(module_report: dict) -> set[str]:
    names = set(FIXED_CANDIDATES)
    for row in module_report.get("dex_reports", []):
        for value in row.get("lsparanoid_decoded_strings", []):
            if isinstance(value, str) and re.fullmatch(
                r"(?=.*[a-z])(?=.*[A-Z0-9])[A-Za-z0-9]{2,3}(?:\\$[A-Za-z0-9]{1,3})*", value
            ):
                names.add(value)
    return names


def class_profile(dex: Dex, class_index: int) -> dict:
    base = dex.class_offset + class_index * 32
    owner = dex.descriptor(dex.u32(base))
    flags = dex.u32(base + 4)
    super_idx = dex.u32(base + 8)
    superclass = None if super_idx == 0xffffffff else dex.descriptor(super_idx)
    interfaces_off = dex.u32(base + 12)
    interfaces = []
    if interfaces_off:
        count = dex.u32(interfaces_off)
        if count > 256:
            raise ValueError("INTERFACE_COUNT_LIMIT")
        interfaces = [
            dex.descriptor(dex.u16(interfaces_off + 4 + i * 2))
            for i in range(count)
        ]
    return {
        "class": owner,
        "access_flags": flags,
        "superclass": superclass,
        "interfaces": interfaces,
    }


def read_embedded_origin(chromasync_apk: Path) -> tuple[dict, list[tuple[str, bytes]]]:
    if not chromasync_apk.is_file():
        raise ValueError("CHROMASYNC_APK_MISSING")
    if chromasync_apk.stat().st_size != PINNED_OUTER_BYTES:
        raise ValueError("PINNED_CHROMASYNC_APK_SIZE_MISMATCH")
    outer_bytes = chromasync_apk.read_bytes()
    outer_sha = sha256(outer_bytes)
    if outer_sha != PINNED_OUTER_SHA256:
        raise ValueError("PINNED_CHROMASYNC_APK_SHA256_MISMATCH")

    with zipfile.ZipFile(io.BytesIO(outer_bytes)) as outer:
        if ORIGIN_APK_PATH not in outer.namelist():
            raise ValueError("EMBEDDED_ORIGIN_APK_MISSING")
        origin_info = outer.getinfo(ORIGIN_APK_PATH)
        if not 1 <= origin_info.file_size <= ORIGIN_APK_MAX_BYTES:
            raise ValueError("EMBEDDED_ORIGIN_APK_SIZE_OUT_OF_RANGE")
        origin_bytes = outer.read(ORIGIN_APK_PATH)

    origin_sha = sha256(origin_bytes)
    with zipfile.ZipFile(io.BytesIO(origin_bytes)) as origin:
        dex_names = sorted(
            name for name in origin.namelist()
            if re.fullmatch(r"classes[0-9]*\.dex", name)
        )
        if len(dex_names) != EXPECTED_ORIGIN_DEX_COUNT:
            raise ValueError("EMBEDDED_ORIGIN_DEX_COUNT_MISMATCH")
        dex_blobs = []
        for name in dex_names:
            info = origin.getinfo(name)
            if info.file_size > DEX_MAX:
                raise ValueError("EMBEDDED_ORIGIN_DEX_SIZE_LIMIT")
            dex_blobs.append((name, origin.read(name)))

    return {
        "outer_apk_bytes": len(outer_bytes),
        "outer_apk_sha256": outer_sha,
        "origin_apk_bytes": len(origin_bytes),
        "origin_apk_sha256": origin_sha,
        "origin_apk_path": ORIGIN_APK_PATH,
        "origin_dex_names": dex_names,
        "origin_dex_count": len(dex_names),
    }, dex_blobs


def run(module_report_path: Path, chromasync_apk: Path) -> dict:
    if not module_report_path.is_file():
        raise ValueError("MODULE_REPORT_MISSING")
    module_report = json.loads(module_report_path.read_text(encoding="utf-8"))
    validate_module_report(module_report)
    origin_meta, dex_blobs = read_embedded_origin(chromasync_apk)

    names = module_candidate_names(module_report)
    wanted = {f"L{name};" for name in names} | TARGET_OWNERS
    defined_classes = set()
    profiles = {}
    defined_methods = {}
    method_refs = set()

    for dex_name, dex_bytes in dex_blobs:
        dex = Dex(dex_bytes)
        defined_classes.update(dex.defined_classes())
        for index in range(dex.class_count):
            profile = class_profile(dex, index)
            if profile["class"] in wanted:
                profiles[profile["class"]] = profile
        for index in range(dex.method_count):
            method = dex.method(index)
            if method[0] in wanted and method[1] in METHOD_NAMES:
                method_refs.add(method)
        for method, flags, code_off in method_definitions_with_flags(dex):
            if method[0] in wanted:
                defined_methods.setdefault(method, {
                    "access_flags": flags,
                    "has_code": bool(code_off),
                })

    method_rows = [
        {
            "owner": method[0],
            "name": method[1],
            "signature": method[2],
            **defined_methods.get(method, {"access_flags": None, "has_code": False}),
        }
        for method in sorted(method_refs | set(defined_methods))
    ]
    class_found = sorted(defined_classes & wanted)
    fixed_descriptors = {f"L{name};" for name in FIXED_CANDIDATES}
    fixed_found = sorted(defined_classes & fixed_descriptors)

    exact_child = [
        row for row in method_rows
        if row["owner"] == "LlLb;" and row["name"] == "if"
        and row["signature"].startswith("(LdA9;LQAa;LOf6;LgA9;)")
    ]
    exact_factory = [
        row for row in method_rows
        if row["owner"] == "Lcom/yandex/music/shared/player/download2/exo/c;"
        and row["name"] == "for"
        and row["signature"].startswith("(LdA9;LQAa;Lmu3;LgA9;)")
    ]

    return {
        "verdict": "CHROMASYNC_EMBEDDED_YANDEX_CROSSREF_COMPLETE",
        "embedded_host_version": EMBEDDED_HOST_VERSION,
        "embedded_host_version_basis": "prior binary-manifest audit of the same pinned outer APK SHA-256",
        **origin_meta,
        "publisher_signature_verified": False,
        "module_decoded_class_candidate_count": len(names),
        "fixed_candidate_class_count": len(FIXED_CANDIDATES),
        "fixed_candidate_classes_found": fixed_found,
        "fixed_candidate_classes_missing": sorted(fixed_descriptors - defined_classes),
        "embedded_yandex_candidate_class_count": len(class_found),
        "candidate_classes_found": class_found,
        "candidate_class_profiles": [profiles[key] for key in sorted(profiles)],
        "candidate_method_rows": method_rows[:600],
        "exact_child_media_item_method_match": exact_child,
        "exact_factory_method_match": exact_factory,
        "same_embedded_yandex_build_cross_referenced": True,
        "third_party_binary_exported": False,
        "third_party_binary_modified": False,
        "account_or_audio_data_accessed": False,
        "read_only": True,
    }


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("--module-report", required=True, type=Path)
    parser.add_argument("--chromasync-apk", required=True, type=Path)
    args = parser.parse_args()
    print(json.dumps(run(args.module_report, args.chromasync_apk), sort_keys=True))
