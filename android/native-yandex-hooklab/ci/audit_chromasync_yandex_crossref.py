#!/usr/bin/env python3
"""Read-only dual cross-reference: exact ChromaSync host and CELIKOM publisher target."""
from __future__ import annotations

import argparse
import hashlib
import io
import json
import re
import struct
import tempfile
import zipfile
from pathlib import Path

MODULE_DIR = Path(__file__).resolve().parent.parent
import sys
sys.path.insert(0, str(MODULE_DIR.parents[1] / "tools" / "android-native-gate1"))
sys.path.insert(0, str(MODULE_DIR))
sys.path.insert(0, str(MODULE_DIR / "ci"))

import audit_native_selected_item_handoff as yandex
from inspect_android_host import Dex, DEX_MAX

PINNED_OUTER_BYTES = 102572843
PINNED_OUTER_SHA256 = "4e6edb1c471f6b3715eae4c0a35f0bd898b0daaa87f3f8fb3ba0b20d1638b53d"
ORIGIN_APK_PATH = "assets/lspatch/origin.apk"
ORIGIN_APK_MAX_BYTES = 110 * 1024 * 1024
EXPECTED_ORIGIN_DEX_COUNT = 6
EMBEDDED_HOST_VERSION = "2025.10.4 #120.1rur"

PINNED_XAPK_BYTES = 45961661
PINNED_XAPK_SHA256 = "8e43be8900d28ee92c8e315ed07069568858bfd4a593757fba9d276bd0c54053"
PUBLISHER_TARGET_VERSION = "2025.10.4 #120.1gpr"
EXPECTED_PUBLISHER_SPLITS = 16
EXPECTED_PUBLISHER_DEX_COUNT = 6

FIXED_CANDIDATES = {
    "aC7", "yEa", "lLb", "dA9", "QAa", "QAa$a", "QAa$a$a", "QAa$b",
    "Of6", "gA9", "UC2", "lx9$d", "fCa", "VN7", "Cq1", "bz8", "tCa",
    "f6a", "EDa", "uS9", "xf6", "zA9", "Hd6", "CC2", "CC2$a",
    "tK2", "lC2", "PF3", "NP5", "Ir8", "Sr4", "Oxa", "AA4$d",
    "UAa", "TAa",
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
DATA_SOURCE_CONTRACT = {
    "LCC2$a;->for()LCC2;",
    "LCC2;->close()V",
    "LCC2;->else(LVJa;)V",
    "LCC2;->for()Ljava/util/Map;",
    "LCC2;->if(LUC2;)J",
}
INTERFACE_OWNERS = {"LCC2;", "LCC2$a;", "LUC2;"}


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
                r"(?=.*[a-z])(?=.*[A-Z0-9])[A-Za-z0-9]{2,3}(?:\$[A-Za-z0-9]{1,3})*", value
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


def inspect_dex_blobs(dex_blobs: list[tuple[str, bytes]], wanted: set[str]) -> dict:
    defined_classes = set()
    profiles = {}
    defined_methods = {}
    method_refs = set()
    method_body_hashes = {}
    field_references = set()
    class_dex_map = {}

    for _dex_name, dex_bytes in dex_blobs:
        dex = Dex(dex_bytes)
        defined_classes.update(dex.defined_classes())
        dex_label = _dex_name.rsplit(":", 1)[-1]
        for index in range(dex.class_count):
            profile = class_profile(dex, index)
            if profile["class"] in wanted:
                profiles[profile["class"]] = profile
                class_dex_map[profile["class"]] = dex_label
        field_count, field_offset = dex.u32(80), dex.u32(84)
        if field_count:
            dex.bounds(field_offset, field_count * 8)
        for field_index in range(field_count):
            class_idx, type_idx, name_idx = struct.unpack_from(
                "<HHI", dex.data, field_offset + field_index * 8
            )
            owner = dex.descriptor(class_idx)
            if owner in wanted:
                field_references.add(
                    f"{owner}->{dex.string(name_idx)}:{dex.descriptor(type_idx)}"
                )
        for index in range(dex.method_count):
            method = dex.method(index)
            if method[0] in wanted and method[1] in METHOD_NAMES:
                method_refs.add(method)
        for method, flags, code_off in yandex.method_definitions_with_flags(dex):
            if method[0] in wanted:
                body_hash = None
                if code_off:
                    dex.bounds(code_off, 16)
                    instruction_count = dex.u32(code_off + 12)
                    if instruction_count > 3_000_000:
                        raise ValueError("CANDIDATE_METHOD_INSTRUCTION_LIMIT")
                    dex.bounds(code_off + 16, instruction_count * 2)
                    instruction_bytes = dex.data[
                        code_off + 16:code_off + 16 + instruction_count * 2
                    ].tobytes()
                    body_hash = sha256(instruction_bytes)
                signature = f"{method[0]}->{method[1]}{method[2]}"
                previous = method_body_hashes.get(signature)
                current = {"sha256": body_hash, "dex": dex_label}
                if previous and previous["sha256"] != body_hash:
                    raise ValueError("DUPLICATE_CANDIDATE_METHOD_BODY_CONFLICT")
                method_body_hashes.setdefault(signature, current)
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
    method_signatures = {
        f'{row["owner"]}->{row["name"]}{row["signature"]}'
        for row in method_rows
    }
    dex_hash_rows = sorted(
        [
            {"entry": dex_name.rsplit(":", 1)[-1], "sha256": sha256(dex_bytes)}
            for dex_name, dex_bytes in dex_blobs
        ],
        key=lambda row: (row["entry"], row["sha256"]),
    )
    return {
        "dex_count": len(dex_blobs),
        "dex_hash_rows": dex_hash_rows,
        "candidate_class_count": len(class_found),
        "candidate_class_dex_map": class_dex_map,
        "candidate_field_references": sorted(field_references),
        "method_body_hashes": method_body_hashes,
        "candidate_classes_found": class_found,
        "candidate_class_profiles": [profiles[key] for key in sorted(profiles)],
        "fixed_candidate_classes_found": sorted(defined_classes & fixed_descriptors),
        "fixed_candidate_classes_missing": sorted(fixed_descriptors - defined_classes),
        "candidate_method_rows": method_rows[:1200],
        "method_signatures": method_signatures,
        "interface_method_rows": [row for row in method_rows if row["owner"] in INTERFACE_OWNERS],
        "exact_child_media_item_method_match": exact_child,
        "exact_factory_method_match": exact_factory,
        "data_source_factory_contract_matches": DATA_SOURCE_CONTRACT.issubset(method_signatures),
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


def read_publisher_target(yandex_xapk: Path) -> tuple[dict, list[tuple[str, bytes]]]:
    if not yandex_xapk.is_file() or yandex_xapk.stat().st_size != PINNED_XAPK_BYTES:
        raise ValueError("PINNED_YANDEX_XAPK_SIZE_MISMATCH")
    xapk_bytes = yandex_xapk.read_bytes()
    xapk_sha = sha256(xapk_bytes)
    if xapk_sha != PINNED_XAPK_SHA256:
        raise ValueError("PINNED_YANDEX_XAPK_SHA256_MISMATCH")

    with tempfile.TemporaryDirectory(prefix="celikom-chromasync-publisher-crossref-") as temp:
        splits = yandex.unbundle_candidate(yandex_xapk, Path(temp))
        if len(splits) != EXPECTED_PUBLISHER_SPLITS:
            raise ValueError("SIGNED_YANDEX_SPLIT_COUNT_MISMATCH")
        publisher_verification = yandex.verify_split_set(splits)
        dex_blobs = []
        for apk in splits:
            with zipfile.ZipFile(apk) as archive:
                for entry in archive.infolist():
                    if not re.fullmatch(r"classes[0-9]*\.dex", entry.filename):
                        continue
                    if entry.file_size > DEX_MAX:
                        raise ValueError("SIGNED_YANDEX_DEX_LIMIT")
                    dex_blobs.append((f"{apk.name}:{entry.filename}", archive.read(entry.filename)))

    if len(dex_blobs) != EXPECTED_PUBLISHER_DEX_COUNT:
        raise ValueError("SIGNED_YANDEX_DEX_COUNT_MISMATCH")
    if not publisher_verification.get("all_apks_cryptographically_signed"):
        raise ValueError("PUBLISHER_SIGNATURE_VERIFICATION_FAILED")
    if not publisher_verification.get("all_apks_have_exact_2025_gpr_identity"):
        raise ValueError("PUBLISHER_VERSION_VERIFICATION_FAILED")

    return {
        "xapk_bytes": len(xapk_bytes),
        "xapk_sha256": xapk_sha,
        "publisher_version": PUBLISHER_TARGET_VERSION,
        "signed_split_count": len(splits),
        "signed_dex_count": len(dex_blobs),
        "publisher_signature_verified": True,
        "publisher_verification": publisher_verification,
    }, dex_blobs


def compare_method_signatures(embedded: dict, publisher: dict) -> dict:
    embedded_methods = embedded["method_signatures"]
    publisher_methods = publisher["method_signatures"]
    common = embedded_methods & publisher_methods
    embedded_only = embedded_methods - publisher_methods
    publisher_only = publisher_methods - embedded_methods
    embedded_dex_rows = embedded.get("dex_hash_rows", [])
    publisher_dex_rows = publisher.get("dex_hash_rows", [])
    embedded_dex_entries = sorted(row["entry"] for row in embedded_dex_rows)
    publisher_dex_entries = sorted(row["entry"] for row in publisher_dex_rows)
    dex_hash_match_count = len(set(
        (row["entry"], row["sha256"]) for row in embedded_dex_rows
    ) & set(
        (row["entry"], row["sha256"]) for row in publisher_dex_rows
    ))
    embedded_bodies = embedded.get("method_body_hashes", {})
    publisher_bodies = publisher.get("method_body_hashes", {})
    common_bodies = set(embedded_bodies) & set(publisher_bodies)
    changed_bodies = [
        signature for signature in sorted(common_bodies)
        if embedded_bodies[signature]["sha256"] != publisher_bodies[signature]["sha256"]
    ]
    embedded_fields = set(embedded.get("candidate_field_references", []))
    publisher_fields = set(publisher.get("candidate_field_references", []))
    return {
        "common_method_signature_count": len(common),
        "embedded_only_method_signature_count": len(embedded_only),
        "publisher_only_method_signature_count": len(publisher_only),
        "common_method_signature_samples": sorted(common)[:160],
        "embedded_only_method_signature_samples": sorted(embedded_only)[:120],
        "publisher_only_method_signature_samples": sorted(publisher_only)[:120],
        "embedded_dex_sha256": embedded_dex_rows,
        "publisher_dex_sha256": publisher_dex_rows,
        "dex_entry_names_identical": embedded_dex_entries == publisher_dex_entries,
        "dex_hash_match_count": dex_hash_match_count,
        "all_dex_byte_identical": (
            bool(embedded_dex_rows)
            and embedded_dex_entries == publisher_dex_entries
            and embedded_dex_rows == publisher_dex_rows
        ),
        "common_candidate_method_body_count": len(common_bodies),
        "identical_candidate_method_body_count": len(common_bodies) - len(changed_bodies),
        "changed_candidate_method_body_count": len(changed_bodies),
        "changed_candidate_method_body_samples": [
            {
                "method": signature,
                "embedded_dex": embedded_bodies[signature]["dex"],
                "publisher_dex": publisher_bodies[signature]["dex"],
                "embedded_instruction_sha256": embedded_bodies[signature]["sha256"],
                "publisher_instruction_sha256": publisher_bodies[signature]["sha256"],
            }
            for signature in changed_bodies[:120]
        ],
        "all_candidate_method_instruction_bodies_identical": (
            bool(common_bodies)
            and not changed_bodies
            and set(embedded_bodies) == set(publisher_bodies)
        ),
        "candidate_field_reference_sets_identical": embedded_fields == publisher_fields,
        "embedded_only_candidate_field_count": len(embedded_fields - publisher_fields),
        "publisher_only_candidate_field_count": len(publisher_fields - embedded_fields),
        "embedded_only_candidate_field_samples": sorted(embedded_fields - publisher_fields)[:80],
        "publisher_only_candidate_field_samples": sorted(publisher_fields - embedded_fields)[:80],
        "fixed_candidate_class_presence_matches": (
            set(embedded["fixed_candidate_classes_found"])
            == set(publisher["fixed_candidate_classes_found"])
        ),
        "child_method_signature_present_in_both": (
            bool(embedded["exact_child_media_item_method_match"])
            and bool(publisher["exact_child_media_item_method_match"])
        ),
        "factory_method_signature_present_in_both": (
            bool(embedded["exact_factory_method_match"])
            and bool(publisher["exact_factory_method_match"])
        ),
        "data_source_factory_contract_present_in_both": (
            embedded["data_source_factory_contract_matches"]
            and publisher["data_source_factory_contract_matches"]
        ),
    }


def run(module_report_path: Path, chromasync_apk: Path, yandex_xapk: Path) -> dict:
    if not module_report_path.is_file():
        raise ValueError("MODULE_REPORT_MISSING")
    module_report = json.loads(module_report_path.read_text(encoding="utf-8"))
    validate_module_report(module_report)

    names = module_candidate_names(module_report)
    wanted = {f"L{name};" for name in names} | TARGET_OWNERS

    embedded_meta, embedded_blobs = read_embedded_origin(chromasync_apk)
    embedded = inspect_dex_blobs(embedded_blobs, wanted)
    publisher_meta, publisher_blobs = read_publisher_target(yandex_xapk)
    publisher = inspect_dex_blobs(publisher_blobs, wanted)
    cross_version = compare_method_signatures(embedded, publisher)

    fixed_count = len(FIXED_CANDIDATES)
    transferability = (
        "HOOK_TARGETS_AND_DATASOURCE_FACTORY_CONTRACT_PRESENT_IN_BOTH_2025_BUILDS"
        if cross_version["child_method_signature_present_in_both"]
        and cross_version["factory_method_signature_present_in_both"]
        and cross_version["data_source_factory_contract_present_in_both"]
        else "VERSION_SPECIFIC_MAPPING_REQUIRED"
    )
    return {
        "verdict": "CHROMASYNC_DUAL_HOST_CROSSREF_COMPLETE",
        "embedded_host": {
            "version": EMBEDDED_HOST_VERSION,
            **embedded_meta,
            **{k: v for k, v in embedded.items() if k not in {"method_signatures", "method_body_hashes"}},
            "publisher_signature_verified": False,
        },
        "publisher_target": {
            **publisher_meta,
            **{k: v for k, v in publisher.items() if k not in {"method_signatures", "method_body_hashes"}},
        },
        "cross_version": cross_version,
        "module_decoded_class_candidate_count": len(names),
        "fixed_candidate_class_count": fixed_count,
        "transferability_status": transferability,
        "interface_method_rows": {
            "embedded_host": embedded["interface_method_rows"],
            "publisher_target": publisher["interface_method_rows"],
        },
        "same_embedded_yandex_build_cross_referenced": True,
        "same_publisher_signed_yandex_build_cross_referenced": True,
        "third_party_binary_exported": False,
        "third_party_binary_modified": False,
        "account_or_audio_data_accessed": False,
        "runtime_playback_verified": False,
        "read_only": True,
    }


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("--module-report", required=True, type=Path)
    parser.add_argument("--chromasync-apk", required=True, type=Path)
    parser.add_argument("--yandex-xapk", required=True, type=Path)
    args = parser.parse_args()
    print(json.dumps(run(args.module_report, args.chromasync_apk, args.yandex_xapk), sort_keys=True))
