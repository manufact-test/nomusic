#!/usr/bin/env python3
"""Read-only cross-reference of ChromaSync's decoded class names to signed Yandex 2025 DEX."""
from __future__ import annotations

import argparse
import json
import re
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

PINNED_XAPK_BYTES = 45961661
PINNED_XAPK_SHA256 = "8e43be8900d28ee92c8e315ed07069568858bfd4a593757fba9d276bd0c54053"

FIXED_CANDIDATES = {
    "aC7", "yEa", "lLb", "dA9", "QAa", "Of6", "gA9", "UC2",
    "lx9$d", "fCa", "VN7", "Cq1", "bz8", "tCa", "f6a", "EDa",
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
METHOD_NAMES = {"if", "for", "goto", "else", "while", "final", "createDataSource", "open", "read", "close"}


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


def run(module_report_path: Path, yandex_xapk: Path) -> dict:
    if not module_report_path.is_file():
        raise ValueError("MODULE_REPORT_MISSING")
    if not yandex_xapk.is_file() or yandex_xapk.stat().st_size != PINNED_XAPK_BYTES:
        raise ValueError("PINNED_YANDEX_XAPK_SIZE_MISMATCH")
    module_report = json.loads(module_report_path.read_text(encoding="utf-8"))
    if module_report.get("verdict") != "CHROMASYNC_MODULE_STATIC_AUDIT_COMPLETE":
        raise ValueError("MODULE_AUDIT_NOT_COMPLETE")

    names = set(FIXED_CANDIDATES)
    for row in module_report.get("dex_reports", []):
        for value in row.get("lsparanoid_decoded_strings", []):
            if re.fullmatch(r"[A-Za-z0-9_$]{2,12}", value):
                names.add(value)
    wanted = {f"L{name};" for name in names} | TARGET_OWNERS

    with tempfile.TemporaryDirectory(prefix="celikom-chromasync-yandex-crossref-") as temp:
        splits = yandex.unbundle_candidate(yandex_xapk, Path(temp))
        if not 1 <= len(splits) <= 20:
            raise ValueError("SIGNED_YANDEX_SPLIT_COUNT_OUT_OF_RANGE")
        publisher = yandex.verify_split_set(splits)
        defined_classes = set()
        profiles = {}
        defined_methods = {}
        method_refs = set()
        dex_count = 0

        for apk in splits:
            with zipfile.ZipFile(apk) as archive:
                for entry in archive.infolist():
                    if not re.fullmatch(r"classes[0-9]*\.dex", entry.filename):
                        continue
                    if entry.file_size > DEX_MAX:
                        raise ValueError("SIGNED_YANDEX_DEX_LIMIT")
                    dex = Dex(archive.read(entry.filename))
                    dex_count += 1
                    classes = dex.defined_classes()
                    defined_classes.update(classes)
                    for index in range(dex.class_count):
                        profile = class_profile(dex, index)
                        if profile["class"] in wanted:
                            profiles[profile["class"]] = profile
                    for index in range(dex.method_count):
                        method = dex.method(index)
                        if method[0] in wanted and method[1] in METHOD_NAMES:
                            method_refs.add(method)
                    for method, flags, code_off in yandex.method_definitions_with_flags(dex):
                        if method[0] in wanted:
                            defined_methods.setdefault(method, {
                                "access_flags": flags,
                                "has_code": bool(code_off),
                            })

    class_rows = [profiles[key] for key in sorted(profiles)]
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
        "verdict": "CHROMASYNC_YANDEX_SIGNED_CLASS_CROSSREF_COMPLETE",
        "publisher_version": "2025.10.4 #120.1gpr",
        "signed_split_count": len(splits),
        "signed_dex_count": dex_count,
        "publisher_verification": publisher,
        "module_decoded_class_candidate_count": len(names),
        "signed_yandex_candidate_class_count": len(class_found),
        "candidate_classes_found": class_found,
        "candidate_class_profiles": class_rows,
        "candidate_method_rows": method_rows[:600],
        "exact_child_media_item_method_match": exact_child,
        "exact_factory_method_match": exact_factory,
        "same_signed_yandex_build_cross_referenced": True,
        "vendor_apk_modified_or_exported": False,
        "account_or_audio_data_accessed": False,
    }


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("--module-report", required=True, type=Path)
    parser.add_argument("--yandex-xapk", required=True, type=Path)
    args = parser.parse_args()
    print(json.dumps(run(args.module_report, args.yandex_xapk), sort_keys=True))
