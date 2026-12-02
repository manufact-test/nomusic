#!/usr/bin/env python3
"""Bounded read-only signed #170gpr trace for ChromaSync identity/source edges.

Downloads only the pinned publisher-signed ARM64 #170gpr XAPK in ephemeral CI,
verifies all five official splits, then traces only the exact player/router,
composite-timeline, Wzi-conversion and DataSource-provider methods needed to
close the ChromaSync-to-host identity edge. No broad method-body census.

No strings, URLs, media, account data, APK/XAPK/DEX bytes or private field names
are emitted. This is static evidence only; it cannot prove a runtime-selected
period/child or audible source.
"""
from __future__ import annotations

import argparse
import contextlib
import io
import json
import os
import re
import shutil
import sys
import tempfile
import zipfile
from pathlib import Path

HERE = Path(__file__).resolve().parent
REPO = HERE.parents[1]
sys.path.insert(0, str(REPO / "tools" / "android-native-gate1"))

from inspect_android_host import Dex, DexError
from trace_native_callers import INVOKES, method_definitions
from audit_native_register_bridge import (
    instructions, invoke_registers, instruction_successors,
)
from audit_native_typed_wrapper_coroutines import field_at
from audit_native_media_implementors import relations, transitive_implementors
from audit_native_source_real_callers_arm64_once import (
    _sdk_tool, _extract_and_verify_all_splits,
)
import audit_gpr_apkpure_arm64_once as gpr

# Owners/methods are deliberately bounded to the exact source-first edge.
# This pass emits instruction evidence only for selected source/identity classes.
# None means all defined methods of that short obfuscated owner, still capped.
TARGET_METHODS = {
    "Lal8;": {"<init>", "c"},
    "Lezi;": {"<init>", "a"},
    "Lwzi;": {"<init>", "a", "b", "c", "d", "equals"},
    "Lyzt;": {"M0", "U", "S0", "f1"},
    "Lro7;": {"M0", "U", "h1"},
    "Ls93;": {"M0", "U"},
    "Lgdj;": {"<init>", "D", "a", "e", "g", "o", "q", "t", "w", "y", "z"},
    "Lfj6;": {"E", "q", "u", "v", "y", "z"},
    "Lwmi;": {"<init>", "F", "G", "I", "a", "g", "o", "t", "y"},
    "Lumi;": None,
    "Lmyd;": None,
    "Lm98;": {"<init>", "i"},
    "Lwk8;": None,
    "Lxk8;": None,
    "Lq9j;": {"c"},
    "Lxkw;": {"Q", "d"},
    "Lh5v;": {"b", "h", "l", "p"},
    "Lt9j;": {"e", "o"},
    "Lr9j;": {"a"},
    "Lfdj;": {"<init>"},
    "Ledj;": {"<init>", "a", "e"},
    # Concrete current-item M0 receiver and active timeline composition.
    "Lfxc;": {"H", "K1", "W", "k1", "w0", "t1", "S0", "E1", "x1", "w1", "y1"},
    "Lwxo;": {"<init>", "e", "s", "o"},
    "Liaj;": {"<init>"},
    "Lexc;": {"<init>", "a"},
    "Lavn;": {"<init>", "m", "g", "i"},
    "Lvqm;": {"<init>", "i", "j"},
    "Lg5v;": {"b"},
    "Lvmi;": {"<init>", "m"},
    "Lwgz;": {"D", "H"},
    # Existing Lal8 child/DataSource chain and lazy Factory identity.
    "Lnro;": {"<init>", "o"},
    "Lvus;": {"<init>", "o"},
    "Lkg8;": None,
    "Lkro;": {"<init>", "D"},
    "Lhro;": {"<init>"},
    "Lttt;": None,
    "Lga4;": {"<init>", "a", "d"},
    "Lndu;": {"getValue"},
    "Lha4;": None,
    "Lkc6;": {"a"},
}
TIMELINE_METHOD_NAMES = frozenset({"b", "h", "l", "p"})
FIELD_OPS = {
    0x52, 0x53, 0x54, 0x55, 0x56, 0x57, 0x58,
    0x59, 0x5A, 0x5B, 0x5C, 0x5D, 0x5E, 0x5F,
    0x60, 0x61, 0x62, 0x63, 0x64, 0x65, 0x66,
    0x67, 0x68, 0x69, 0x6A, 0x6B, 0x6C, 0x6D,
}
TYPE_OPS = {0x1F, 0x20, 0x22, 0x23}
BRANCH_OPS = {0x28, 0x29, 0x2A, 0x2B, 0x2C} | set(range(0x32, 0x3E))
MAX_METHODS = 180
MAX_INSTRUCTIONS_PER_METHOD = 700
MAX_TOTAL_INSTRUCTIONS = 20000


def safe_type(value: str) -> str:
    if value.startswith("Landroidx/media3/"):
        return "MEDIA3"
    if value.startswith("Landroid/"):
        return "ANDROID"
    if value.startswith("Ljava/"):
        return "JAVA"
    if value.startswith("Lkotlin/"):
        return "KOTLIN"
    if re.fullmatch(r"L[A-Za-z0-9_$]{1,16};", value):
        return value
    if value.startswith("["):
        return "[" + safe_type(value[1:])
    if value in ("V", "Z", "B", "S", "C", "I", "J", "F", "D"):
        return value
    return "OTHER"


def safe_descriptor(value: str) -> str:
    return re.sub(r"L[^;]+;", lambda m: safe_type(m.group(0)), value)


def method_selected(owner: str, name: str, descriptor: str,
                    timeline_implementors: set[str],
                    timeline_signatures: set[tuple[str, str]]) -> bool:
    names = TARGET_METHODS.get(owner, "__missing__")
    if names != "__missing__" and (names is None or name in names):
        return True
    return owner in timeline_implementors and (name, descriptor) in timeline_signatures


def _signed(value: int, bits: int) -> int:
    mask = (1 << bits) - 1
    value &= mask
    sign = 1 << (bits - 1)
    return value - (1 << bits) if value & sign else value


def _field_role(op: int) -> str:
    if op in range(0x52, 0x59):
        return "INSTANCE_READ"
    if op in range(0x59, 0x60):
        return "INSTANCE_WRITE"
    if op in range(0x60, 0x67):
        return "STATIC_READ"
    return "STATIC_WRITE"


def trace_method(dex: Dex, method: tuple[str, str, str], code_off: int) -> dict:
    body = list(instructions(dex, code_off))
    if len(body) > MAX_INSTRUCTIONS_PER_METHOD:
        raise ValueError("FOCUSED_METHOD_INSTRUCTION_LIMIT")
    rows = []
    for index, (pc, op, words) in enumerate(body):
        row = {"pc": pc, "opcode": f"{op:02x}", "words": list(words)}
        if op in INVOKES:
            target = dex.method(words[1])
            row["invoke"] = {
                "owner": safe_type(target[0]),
                "method": target[1],
                "descriptor": safe_descriptor(target[2]),
                "registers": invoke_registers(op, words),
            }
        if op in FIELD_OPS:
            owner, field_type = field_at(dex, words[1])
            row["field"] = {
                "owner": safe_type(owner),
                "type": safe_type(field_type),
                "role": _field_role(op),
                "field_index": words[1],
            }
        if op in TYPE_OPS:
            row["type_ref"] = safe_type(dex.descriptor(words[1]))
        if op in (0x46, 0x4D):  # aget-object / aput-object
            row["array_access"] = {
                "role": "READ" if op == 0x46 else "WRITE",
                "value_register": (words[0] >> 8) & 0xFF,
                "array_register": words[1] & 0xFF,
                "index_register": (words[1] >> 8) & 0xFF,
            }
        if op in (0x0C,):  # move-result-object
            row["result_register"] = (words[0] >> 8) & 0xFF
        if op in BRANCH_OPS:
            next_pc = body[index + 1][0] if index + 1 < len(body) else pc + len(words)
            row["successors"] = list(instruction_successors(pc, op, words, next_pc))
        if op == 0x12:  # const/4
            row["literal"] = _signed((words[0] >> 12) & 0xF, 4)
        elif op == 0x13:  # const/16
            row["literal"] = _signed(words[1], 16)
        elif op == 0x14:  # const
            row["literal"] = _signed(words[1] | (words[2] << 16), 32)
        rows.append(row)
    return {
        "method": {
            "owner": safe_type(method[0]),
            "name": method[1],
            "descriptor": safe_descriptor(method[2]),
        },
        "instruction_count": len(body),
        "instructions": rows,
    }


def scan_signed_splits(split_paths: list[Path]) -> dict:
    dex_records = []
    relationships = {}
    for split_index, apk_path in enumerate(split_paths):
        with zipfile.ZipFile(apk_path) as apk:
            names = sorted(
                name for name in apk.namelist()
                if re.fullmatch(r"classes[0-9]*\.dex", name)
            )
            for entry in names:
                info = apk.getinfo(entry)
                if info.file_size > 128 * 1024 * 1024:
                    raise ValueError("FOCUSED_DEX_SIZE_LIMIT")
                dex = Dex(apk.read(entry))
                dex_records.append({
                    "split_index": split_index,
                    "entry": entry,
                    "dex": dex,
                    "definitions": list(method_definitions(dex)),
                })
                for owner, relation in relations(dex).items():
                    if owner in relationships:
                        raise ValueError("DUPLICATE_SIGNED_CLASS_DEFINITION")
                    relationships[owner] = relation

    if len(dex_records) != 6:
        raise ValueError("PINNED_SIX_DEX_REQUIRED")

    timeline_implementors = set(transitive_implementors(relationships, "Lh5v;"))
    lc0n_implementors = set(transitive_implementors(relationships, "Lc0n;"))
    laaj_implementors = set(transitive_implementors(relationships, "Laaj;"))
    timeline_signatures = set()
    for record in dex_records:
        dex = record["dex"]
        for index in range(dex.method_count):
            owner, name, descriptor = dex.method(index)
            if owner == "Lh5v;" and name in TIMELINE_METHOD_NAMES:
                timeline_signatures.add((name, descriptor))

    selected = []
    implementor_methods = []
    for record in dex_records:
        dex = record["dex"]
        for method_index, code_off in record["definitions"]:
            method = dex.method(method_index)
            if method_selected(
                method[0], method[1], method[2],
                timeline_implementors, timeline_signatures
            ):
                selected.append((record, method, code_off))
                if method[0] in timeline_implementors:
                    implementor_methods.append((method[0], method[1], method[2]))

    if not selected or len(selected) > MAX_METHODS:
        raise ValueError("FOCUSED_METHOD_COUNT_OUT_OF_RANGE")

    traces = []
    total_instructions = 0
    for record, method, code_off in selected:
        trace = trace_method(record["dex"], method, code_off)
        total_instructions += trace["instruction_count"]
        if total_instructions > MAX_TOTAL_INSTRUCTIONS:
            raise ValueError("FOCUSED_TOTAL_INSTRUCTION_LIMIT")
        trace["split_index"] = record["split_index"]
        trace["dex_entry"] = record["entry"]
        traces.append(trace)

    traces.sort(key=lambda row: (
        row["method"]["owner"], row["method"]["name"],
        row["method"]["descriptor"]
    ))
    return {
        "signed_dex_count": len(dex_records),
        "focused_method_count": len(traces),
        "focused_instruction_count": total_instructions,
        "timeline_implementor_count": len(timeline_implementors),
        "timeline_implementors": sorted(safe_type(x) for x in timeline_implementors),
        "lc0n_implementor_count": len(lc0n_implementors),
        "lc0n_implementors": sorted(safe_type(x) for x in lc0n_implementors),
        "laaj_implementor_count": len(laaj_implementors),
        "laaj_implementors": sorted(safe_type(x) for x in laaj_implementors),
        "timeline_method_signature_count": len(timeline_signatures),
        "timeline_implementor_method_count": len(implementor_methods),
        "method_traces": traces,
    }


def run(report_path: Path) -> dict:
    if os.environ.get("GITHUB_ACTIONS") != "true":
        raise RuntimeError("SIGNED_PUBLISHER_CI_ONLY")
    gpr.sdk_tool = _sdk_tool
    with tempfile.TemporaryDirectory(prefix="celikom-170gpr-chromasync-edges-") as raw_temp:
        temp = Path(raw_temp)
        xapk = temp / "yandex-music-2026-10-3-170gpr-arm64.xapk"
        split_dir = temp / "verified-splits"
        with contextlib.redirect_stdout(io.StringIO()):
            url = gpr.metadata()
            xapk_bytes, xapk_sha256, xapk_sha1 = gpr.download(url, xapk)
        if xapk_bytes != gpr.EXPECTED_XAPK_BYTES or xapk_sha1 != gpr.EXPECTED_XAPK_SHA1:
            raise ValueError("PINNED_ARM64_XAPK_IDENTITY_MISMATCH")
        split_paths, publisher = _extract_and_verify_all_splits(xapk, split_dir)
        scan = scan_signed_splits(split_paths)

    report = {
        "verdict": "SIGNED_170GPR_BOUNDED_CHROMASYNC_IDENTITY_EDGE_TRACE",
        "publisher_target": {
            "version": gpr.VERSION,
            "version_code": gpr.CODE,
            "abi": "arm64-v8a",
            "publisher_signature_verified": True,
            "signed_split_count": publisher["signed_split_count"],
            "official_signer_sha256": publisher["official_signer_sha256"],
            "base_apk_sha256": publisher["base_apk_sha256"],
            "xapk_bytes": xapk_bytes,
            "xapk_sha256": xapk_sha256,
        },
        "coverage": scan,
        "proof_limits": {
            "setter_wzi_to_inner_factory_same_object_proven": False,
            "current_m0_to_setter_same_object_proven": False,
            "runtime_selected_lgdj_child_proven": False,
            "active_factory_to_first_datasource_instance_proven": False,
            "selected_track_queue_file_identity_proven": False,
            "active_pre_decoder_boundary_proven": False,
            "runtime_playback_invocation_proven": False,
            "celikom_runtime_changed": False,
            "owner_phone_touched": False,
            "publisher_apk_or_xapk_uploaded": False,
            "publisher_dex_bytes_uploaded": False,
            "private_strings_or_media_exported": False,
        },
    }
    report_path.parent.mkdir(parents=True, exist_ok=True)
    report_path.write_text(
        json.dumps(report, sort_keys=True, ensure_ascii=False),
        encoding="utf-8"
    )
    return report


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("--report", required=True, type=Path)
    args = parser.parse_args()
    try:
        report = run(args.report)
        print(json.dumps({
            "verdict": report["verdict"],
            "signed_split_count": report["publisher_target"]["signed_split_count"],
            "signed_dex_count": report["coverage"]["signed_dex_count"],
            "focused_method_count": report["coverage"]["focused_method_count"],
            "focused_instruction_count": report["coverage"]["focused_instruction_count"],
            "timeline_implementor_count": report["coverage"]["timeline_implementor_count"],
            "owner_phone_touched": False,
            "publisher_binary_uploaded": False,
        }, sort_keys=True))
    except (RuntimeError, ValueError, DexError, OSError, zipfile.BadZipFile) as exc:
        print(json.dumps({
            "verdict": "SIGNED_170GPR_CHROMASYNC_EDGE_TRACE_INCOMPLETE",
            "error_class_only": type(exc).__name__,
            "celikom_runtime_changed": False,
            "owner_phone_touched": False,
        }, sort_keys=True))
        raise SystemExit(2)
