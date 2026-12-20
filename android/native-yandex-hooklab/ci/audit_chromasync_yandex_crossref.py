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
import audit_native_obfuscated_datasource_shape as target_source_audit
import audit_native_source_factory_register_handoff as target_factory_audit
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
CELIKOM_BETA74_TARGET_VERSION = "2026.10.3 #170gpr"
CELIKOM_BETA74_TARGET_VERSION_CODE = 24026531
MAX_PUBLISHER_APK_BYTES = 150 * 1024 * 1024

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
    "LvC2;", "LOr2$a;", "Lmu3;",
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
    "LCC2;->new()Landroid/net/Uri;",
    "LvC2;->read([BII)I",
    "LOr2$a;->for()LCC2;",
}
INTERFACE_OWNERS = {"LCC2;", "LCC2$a;", "LUC2;", "LvC2;", "LOr2$a;"}
# ChromaSync installs the same mr hook on these reflected methods:
# LVN7.if, Oxa.goto, and the Child method in pr.u.
HOOK_TARGET_METHODS = {"LVN7;": {"if"}, "LOxa;": {"goto"}, "LlLb;": {"if"}}
EXPECTED_HOOK_TARGET_SIGNATURES = {
    "LVN7;->if(LaC7;)LAA4$d;",
    "LOxa;->goto(LyEa;)Ljava/lang/Object;",
    "LlLb;->if(LdA9;LQAa;LOf6;LgA9;)LIr8;",
}

MAX_TRACE_METHODS = 24
MAX_TRACE_EVENTS_PER_METHOD = 512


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


def method_definitions_all_with_flags(dex: Dex):
    """Yield every declared method, including abstract interface methods."""
    seen = 0
    for class_index in range(dex.class_count):
        base = dex.class_offset + class_index * 32
        owner = dex.descriptor(dex.u32(base))
        data_off = dex.u32(base + 24)
        if not data_off:
            continue
        static_fields, pos = yandex.uleb(dex, data_off)
        instance_fields, pos = yandex.uleb(dex, pos)
        direct_methods, pos = yandex.uleb(dex, pos)
        virtual_methods, pos = yandex.uleb(dex, pos)
        if max(static_fields, instance_fields, direct_methods, virtual_methods) > 100000:
            raise ValueError("CLASS_DATA_LIMIT")
        for count in (static_fields, instance_fields):
            previous = 0
            for _ in range(count):
                delta, pos = yandex.uleb(dex, pos)
                previous += delta
                _, pos = yandex.uleb(dex, pos)
        for count in (direct_methods, virtual_methods):
            previous = 0
            for _ in range(count):
                delta, pos = yandex.uleb(dex, pos)
                previous += delta
                flags, pos = yandex.uleb(dex, pos)
                code_off, pos = yandex.uleb(dex, pos)
                if previous >= dex.method_count:
                    raise yandex.DexError("METHOD_INDEX_OOB")
                method = dex.method(previous)
                if method[0] != owner:
                    raise yandex.DexError("METHOD_OWNER_MISMATCH")
                seen += 1
                if seen > 1000000:
                    raise ValueError("METHOD_DEFINITION_LIMIT")
                yield method, flags, code_off


def signed_value(value: int, bits: int) -> int:
    value &= (1 << bits) - 1
    sign = 1 << (bits - 1)
    return value - (1 << bits) if value & sign else value


def branch_offset(op: int, words: tuple[int, ...]) -> int | None:
    if op == 0x28:
        return signed_value(words[0] >> 8, 8)
    if op == 0x29:
        return signed_value(words[1], 16)
    if op in (0x2a, 0x2b, 0x2c):
        return signed_value(words[1] | (words[2] << 16), 32)
    if 0x32 <= op <= 0x3d:
        # Both 22t (if-*) and 21t (if-*-z) carry the signed offset
        # in the second 16-bit code unit.
        return signed_value(words[1], 16)
    return None


def numeric_constant(op: int, words: tuple[int, ...]) -> int | None:
    if op == 0x12:
        return signed_value((words[0] >> 12) & 0x0f, 4)
    if op in (0x13, 0x16):
        return signed_value(words[1], 16)
    if op in (0x14, 0x17):
        return signed_value(words[1] | (words[2] << 16), 32)
    if op == 0x15:
        return signed_value(words[1], 16) << 16
    if op == 0x18:
        value = sum(words[i] << (16 * (i - 1)) for i in range(1, 5))
        return signed_value(value, 64)
    if op == 0x19:
        return signed_value(words[1], 16) << 48
    return None


def semantic_method_trace(dex: Dex, code_off: int) -> dict:
    dex.bounds(code_off, 16)
    instruction_count = dex.u32(code_off + 12)
    if instruction_count > 3_000_000:
        raise ValueError("TRACE_METHOD_INSTRUCTION_LIMIT")
    code_shape = {
        "registers_size": dex.u16(code_off),
        "ins_size": dex.u16(code_off + 2),
        "outs_size": dex.u16(code_off + 4),
        "tries_size": dex.u16(code_off + 6),
        "instruction_count": instruction_count,
    }
    events = []
    truncated = False
    for pc, op, words in yandex.instructions(dex, code_off):
        event = None
        if 0x6e <= op <= 0x72 or 0x74 <= op <= 0x78 or op in (0xfa, 0xfb):
            owner, name, proto = dex.method(words[1])
            registers = yandex.invoke_registers(op, words)
            event = {
                "kind": "invoke",
                "target": f"{owner}->{name}{proto}",
                "argument_word_count": len(registers),
            }
        elif op in (0xfc, 0xfd):
            registers = yandex.invoke_registers(op, words)
            event = {"kind": "invoke_custom", "argument_word_count": len(registers)}
        elif 0x52 <= op <= 0x6d:
            owner, name, typ = yandex.field_id(dex, words[1])
            if op <= 0x58:
                kind = "instance_get"
            elif op <= 0x5f:
                kind = "instance_put"
            elif op <= 0x66:
                kind = "static_get"
            else:
                kind = "static_put"
            event = {"kind": kind, "field": f"{owner}->{name}:{typ}"}
        elif op in (0x1c, 0x1f, 0x20, 0x22, 0x23, 0x24, 0x25):
            kind = {
                0x1c: "const_class",
                0x1f: "check_cast",
                0x20: "instance_of",
                0x22: "new_instance",
                0x23: "new_array",
                0x24: "filled_new_array",
                0x25: "filled_new_array_range",
            }[op]
            event = {"kind": kind, "type": dex.descriptor(words[1])}
        elif op in (0x28, 0x29, 0x2a, 0x2b, 0x2c) or 0x32 <= op <= 0x3d:
            event = {"kind": "branch", "opcode": f"0x{op:02x}", "offset": branch_offset(op, words)}
        elif op in (0x0e, 0x0f, 0x10, 0x11, 0x27):
            event = {"kind": "return_or_throw", "opcode": f"0x{op:02x}"}
        elif 0x12 <= op <= 0x19:
            value = numeric_constant(op, words)
            event = {"kind": "numeric_constant", "opcode": f"0x{op:02x}", "value": value}
        elif op in (0x1a, 0x1b):
            # Deliberately do not emit string contents, URLs, tokens or secrets.
            event = {"kind": "string_constant"}
        if event is not None:
            event["pc"] = pc
            if len(events) < MAX_TRACE_EVENTS_PER_METHOD:
                events.append(event)
            else:
                truncated = True
                break
    return {"code_shape": code_shape, "events": events, "trace_truncated": truncated}


def compare_semantic_traces(left: dict, right: dict) -> dict:
    def normalized(trace, kinds=None):
        rows = []
        for event in trace.get("events", []):
            if kinds is not None and event.get("kind") not in kinds:
                continue
            rows.append({key: value for key, value in event.items() if key != "pc"})
        return rows

    if left.get("trace_truncated") or right.get("trace_truncated"):
        full_equal = calls_equal = control_equal = type_equal = None
    else:
        full_equal = normalized(left) == normalized(right)
        calls_equal = normalized(left, {
            "invoke", "invoke_custom", "instance_get", "instance_put", "static_get", "static_put"
        }) == normalized(right, {
            "invoke", "invoke_custom", "instance_get", "instance_put", "static_get", "static_put"
        })
        control_equal = normalized(left, {
            "branch", "return_or_throw", "numeric_constant", "string_constant"
        }) == normalized(right, {
            "branch", "return_or_throw", "numeric_constant", "string_constant"
        })
        type_equal = normalized(left, {
            "const_class", "check_cast", "instance_of", "new_instance",
            "new_array", "filled_new_array", "filled_new_array_range"
        }) == normalized(right, {
            "const_class", "check_cast", "instance_of", "new_instance",
            "new_array", "filled_new_array", "filled_new_array_range"
        })
    return {
        "semantic_event_sequence_identical": full_equal,
        "call_and_field_sequence_identical": calls_equal,
        "control_flow_and_constant_sequence_identical": control_equal,
        "type_reference_sequence_identical": type_equal,
    }


def collect_method_traces(dex_blobs: list[tuple[str, bytes]], wanted: set[str]) -> dict:
    found = {}
    for dex_name, dex_bytes in dex_blobs:
        dex = Dex(dex_bytes)
        for method, flags, code_off in method_definitions_all_with_flags(dex):
            if not code_off:
                continue
            signature = f"{method[0]}->{method[1]}{method[2]}"
            if signature not in wanted:
                continue
            if signature in found:
                raise ValueError("DUPLICATE_TARGET_METHOD_TRACE")
            found[signature] = {
                "dex": dex_name.rsplit(":", 1)[-1],
                "access_flags": flags,
                "trace": semantic_method_trace(dex, code_off),
            }
    return found


def trace_changed_candidate_methods(
    embedded_blobs: list[tuple[str, bytes]],
    publisher_blobs: list[tuple[str, bytes]],
    changed_samples: list[dict],
) -> dict:
    if len(changed_samples) > MAX_TRACE_METHODS:
        raise ValueError("CHANGED_METHOD_TRACE_LIMIT")
    signatures = {row["method"] for row in changed_samples}
    embedded = collect_method_traces(embedded_blobs, signatures)
    publisher = collect_method_traces(publisher_blobs, signatures)
    rows = []
    missing = []
    for sample in changed_samples:
        signature = sample["method"]
        left = embedded.get(signature)
        right = publisher.get(signature)
        if left is None or right is None:
            missing.append(signature)
            rows.append({"method": signature, "status": "UNKNOWN_METHOD_TRACE_MISSING"})
            continue
        left_trace, right_trace = left["trace"], right["trace"]
        rows.append({
            "method": signature,
            "status": "TRACED",
            "embedded_dex": left["dex"],
            "publisher_dex": right["dex"],
            "embedded_access_flags": left["access_flags"],
            "publisher_access_flags": right["access_flags"],
            "embedded_code_shape": left_trace["code_shape"],
            "publisher_code_shape": right_trace["code_shape"],
            "code_shape_identical": left_trace["code_shape"] == right_trace["code_shape"],
            **compare_semantic_traces(left_trace, right_trace),
            "embedded_trace_truncated": left_trace["trace_truncated"],
            "publisher_trace_truncated": right_trace["trace_truncated"],
            "embedded_events": left_trace["events"],
            "publisher_events": right_trace["events"],
        })
    return {"method_count": len(rows), "missing_methods": missing, "methods": rows}


def has_datasource_factory_contract(
    method_signatures: set[str],
    class_profiles: list[dict],
    method_rows: list[dict],
) -> bool:
    profiles = {row["class"]: row for row in class_profiles}

    def is_interface(name: str) -> bool:
        row = profiles.get(name)
        return bool(row and row["access_flags"] & 0x200)

    cc2 = profiles.get("LCC2;")
    or2_factory = profiles.get("LOr2$a;")
    concrete_factory_method = any(
        row["owner"] == "LOr2$a;"
        and row["name"] == "for"
        and row["signature"] == "()LCC2;"
        and row["has_code"]
        for row in method_rows
    )
    return (
        DATA_SOURCE_CONTRACT.issubset(method_signatures)
        and is_interface("LCC2;")
        and is_interface("LCC2$a;")
        and is_interface("LvC2;")
        and bool(cc2 and "LvC2;" in cc2["interfaces"])
        and bool(or2_factory and "LCC2$a;" in or2_factory["interfaces"])
        and concrete_factory_method
    )



def _source_method_rows(report: dict) -> list[dict]:
    return [
        row.get("interface_method", {})
        for row in report.get("six_dex_direct_source_interface_callers", {}).get(
            "interface_callsite_hints", []
        )
    ]


def _source_method_present(
    rows: list[dict],
    owner: str,
    name: str,
    param_types: list[str],
    return_type: str,
) -> bool:
    return any(
        row.get("owner") == owner
        and row.get("method") == name
        and row.get("param_types", []) == param_types
        and row.get("return_type") == return_type
        for row in rows
    )


def evaluate_role_equivalent_datasource_contract(
    chromasync_contract_present: bool,
    target_source_report: dict,
) -> dict:
    """Compare Factory/DataSource roles across differently obfuscated hosts.

    This is a structural API contract check only. It does not prove that the
    selected current track reaches this source or that playback uses it.
    """
    api = target_source_report.get("obfuscated_native_source_api", {})
    types = api.get("types", {})
    rows = _source_method_rows(target_source_report)

    factory = types.get("Le48;", {})
    source = types.get("Lm48;", {})
    reader = types.get("Lv38;", {})
    factory_impl = types.get("Lga4;", {})
    source_impl = types.get("Lha4;", {})

    def is_interface(profile: dict) -> bool:
        return bool(profile.get("flags", 0) & 0x200)

    def has_parent(profile: dict, parent: str) -> bool:
        return parent in profile.get("parents", [])

    checks = {
        "chromasync_factory_datasource_contract_present": chromasync_contract_present,
        "target_factory_is_interface": is_interface(factory),
        "target_datasource_is_interface": is_interface(source),
        "target_reader_is_interface": is_interface(reader),
        "target_datasource_extends_reader": has_parent(source, "Lv38;"),
        "target_factory_impl_implements_factory": has_parent(factory_impl, "Le48;"),
        "target_datasource_impl_extends_datasource": has_parent(source_impl, "Lm48;"),
        "target_inherited_datasource_shape_complete": bool(
            api.get("inherited_source_plus_reader_contract", {}).get(
                "data_source_like_signature_complete"
            )
        ),
        "target_factory_create_returns_datasource": _source_method_present(
            rows, "Le48;", "a", [], "Lm48;"
        ),
        "target_open_accepts_dataspec_and_returns_length": _source_method_present(
            rows, "Lm48;", "b", ["La58;"], "J"
        ),
        "target_read_contract_matches": _source_method_present(
            rows, "Lv38;", "read", ["array", "I", "I"], "I"
        ),
        "target_close_contract_present": _source_method_present(
            rows, "Lm48;", "close", [], "V"
        ),
        "target_uri_accessor_present": any(
            row.get("owner") == "Lm48;"
            and row.get("method") == "getUri"
            and row.get("param_count") == 0
            for row in rows
        ),
        "target_transfer_listener_contract_present": _source_method_present(
            rows, "Lm48;", "p", ["Lcuv;"], "V"
        ),
        "target_concrete_datasource_implementor_confirmed": bool(
            api.get("ha4_is_implementor")
        ),
    }
    roles = [
        {
            "role": "Factory.createDataSource",
            "chromasync": "LCC2$a;->for()LCC2;",
            "yandex_170": "Le48;->a()Lm48;",
        },
        {
            "role": "DataSource.open(DataSpec)",
            "chromasync": "LCC2;->if(LUC2;)J",
            "yandex_170": "Lm48;->b(La58;)J",
        },
        {
            "role": "DataSource.read",
            "chromasync": "LvC2;->read([BII)I",
            "yandex_170": "Lv38;->read([BII)I",
        },
        {
            "role": "DataSource.close",
            "chromasync": "LCC2;->close()V",
            "yandex_170": "Lm48;->close()V",
        },
        {
            "role": "DataSource.getUri",
            "chromasync": "LCC2;->new()Landroid/net/Uri;",
            "yandex_170": "Lm48;->getUri()",
        },
        {
            "role": "DataSource.addTransferListener",
            "chromasync": "LCC2;->else(LVJa;)V",
            "yandex_170": "Lm48;->p(Lcuv;)V",
        },
    ]
    return {
        "status": (
            "ROLE_EQUIVALENT_DATASOURCE_CONTRACT"
            if all(checks.values())
            else "DATASOURCE_ROLE_EQUIVALENCE_NOT_ESTABLISHED"
        ),
        "role_equivalent": all(checks.values()),
        "direct_descriptor_equality": False,
        "checks": checks,
        "role_mapping": roles,
        "yandex_170_factory_interface": "Le48;",
        "yandex_170_datasource_interface": "Lm48;",
        "yandex_170_read_ancestor": "Lv38;",
        "yandex_170_factory_implementation": "Lga4;",
        "yandex_170_datasource_implementation": "Lha4;",
        "current_track_to_datasource_identity_proven": False,
        "runtime_playback_verified": False,
    }


def summarize_target_factory_handoff(factory_report: dict) -> dict:
    local = factory_report.get("source_local_flow", {})
    witnesses = local.get("method_witnesses", [])
    by_method = {
        (
            row.get("method", {}).get("owner"),
            row.get("method", {}).get("method"),
        ): row
        for row in witnesses
    }
    builder = by_method.get(("Lcq7;", "i0"), {})
    wrapper = by_method.get(("Lga4;", "d"), {})
    factory_links = builder.get("source_factory_result_to_primary_field", [])
    source_links = wrapper.get("primary_factory_result_to_source_constructor", [])
    return {
        "verdict": factory_report.get("verdict"),
        "exact_source_factory_basic_block_witness": bool(
            factory_report.get("exact_source_factory_basic_block_witness")
        ),
        "exact_source_interface_return_to_wrapper_constructor_witness": bool(
            factory_report.get(
                "exact_source_interface_return_to_wrapper_constructor_witness"
            )
        ),
        "source_factory_builder": "Lcq7;->i0",
        "primary_factory_producer": "Lcq7;->A",
        "factory_wrapper": "Lga4;->d",
        "concrete_datasource": "Lha4;",
        "primary_factory_register_link_count": sum(
            bool(row.get("basic_block_register_link_observed"))
            for row in factory_links
        ),
        "factory_wrapper_constructor_handoffs": builder.get(
            "factory_wrapper_constructor_handoffs", []
        ),
        "source_constructor_argument_link_count": sum(
            len(row.get("same_basic_block_construction_argument_sites", []))
            for row in source_links
        ),
        "same_current_track_identity_proven": False,
        "preprepare_decoder_binding_proven": False,
    }


def evaluate_hook_target_method_semantics(
    embedded_rows: list[dict],
    publisher_rows: list[dict],
    trace_report: dict,
) -> dict:
    embedded = {row["method"]: row for row in embedded_rows}
    publisher = {row["method"]: row for row in publisher_rows}
    traces = {row["method"]: row for row in trace_report.get("methods", [])}
    statuses = []
    for signature in sorted(EXPECTED_HOOK_TARGET_SIGNATURES):
        left = embedded.get(signature)
        right = publisher.get(signature)
        if left is None or right is None:
            status = "UNKNOWN_SIGNATURE_MISSING"
        else:
            left_hash = left.get("instruction_body_sha256")
            right_hash = right.get("instruction_body_sha256")
            if left_hash and left_hash == right_hash:
                status = "PASS_BYTE_IDENTICAL"
            else:
                trace = traces.get(signature)
                if (
                    trace
                    and trace.get("status") == "TRACED"
                    and not trace.get("embedded_trace_truncated")
                    and not trace.get("publisher_trace_truncated")
                    and trace.get("code_shape_identical")
                    and trace.get("semantic_event_sequence_identical") is True
                ):
                    status = "PASS_SEMANTICALLY_IDENTICAL"
                elif (
                    trace
                    and trace.get("status") == "TRACED"
                    and not trace.get("embedded_trace_truncated")
                    and not trace.get("publisher_trace_truncated")
                    and trace.get("semantic_event_sequence_identical") is False
                ):
                    status = "FAIL_SEMANTIC_DIFFERENCE"
                else:
                    status = "UNKNOWN_TRACE_INCOMPLETE"
        statuses.append({"method": signature, "status": status})
    return {
        "expected_hook_target_method_signatures_present_in_both": all(
            signature in embedded and signature in publisher
            for signature in EXPECTED_HOOK_TARGET_SIGNATURES
        ),
        "hook_target_method_semantic_statuses": statuses,
        "hook_target_method_semantics_identical": (
            len(statuses) == len(EXPECTED_HOOK_TARGET_SIGNATURES)
            and all(row["status"].startswith("PASS_") for row in statuses)
        ),
    }


def inspect_dex_blobs(dex_blobs: list[tuple[str, bytes]], wanted: set[str]) -> dict:
    defined_classes = set()
    profiles = {}
    defined_methods = {}
    method_refs = set()
    method_body_hashes = {}
    field_references = set()
    class_dex_map = {}
    declared_fields = {}
    method_access_flags = {}

    for _dex_name, dex_bytes in dex_blobs:
        dex = Dex(dex_bytes)
        dex_defined_classes = set(dex.defined_classes())
        defined_classes.update(dex_defined_classes)
        dex_label = _dex_name.rsplit(":", 1)[-1]
        for index in range(dex.class_count):
            profile = class_profile(dex, index)
            if profile["class"] in wanted:
                previous_dex = class_dex_map.get(profile["class"])
                if previous_dex is not None and previous_dex != dex_label:
                    raise ValueError("DUPLICATE_CANDIDATE_CLASS_DEFINITION")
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
        for owner in sorted(dex_defined_classes & wanted):
            rows = [
                f"{field_owner}->{field_name}:{field_type}"
                for field_owner, field_name, field_type
                in yandex.declared_fields_for_owner(dex, owner)
            ]
            if owner in declared_fields and declared_fields[owner] != rows:
                raise ValueError("DUPLICATE_CANDIDATE_DECLARED_FIELD_CONFLICT")
            declared_fields[owner] = rows
        for method, flags, code_off in method_definitions_all_with_flags(dex):
            if method[0] in wanted:
                signature = f"{method[0]}->{method[1]}{method[2]}"
                access_row = {"access_flags": flags, "has_code": bool(code_off), "dex": dex_label}
                previous_access = method_access_flags.get(signature)
                if previous_access and previous_access != access_row:
                    raise ValueError("DUPLICATE_CANDIDATE_METHOD_ACCESS_CONFLICT")
                method_access_flags[signature] = access_row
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
                    previous = method_body_hashes.get(signature)
                    current = {"sha256": body_hash, "dex": dex_label}
                    if previous and previous["sha256"] != body_hash:
                        raise ValueError("DUPLICATE_CANDIDATE_METHOD_BODY_CONFLICT")
                    method_body_hashes[signature] = current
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
    hook_target_method_rows = []
    for row in method_rows:
        if row["name"] not in HOOK_TARGET_METHODS.get(row["owner"], set()):
            continue
        signature = f'{row["owner"]}->{row["name"]}{row["signature"]}'
        body = method_body_hashes.get(signature, {})
        hook_target_method_rows.append({
            **row,
            "method": signature,
            "instruction_body_sha256": body.get("sha256"),
            "instruction_body_dex": body.get("dex"),
        })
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
        "candidate_declared_fields": declared_fields,
        "candidate_method_access_flags": method_access_flags,
        "method_body_hashes": method_body_hashes,
        "candidate_classes_found": class_found,
        "candidate_class_profiles": [profiles[key] for key in sorted(profiles)],
        "fixed_candidate_classes_found": sorted(defined_classes & fixed_descriptors),
        "fixed_candidate_classes_missing": sorted(fixed_descriptors - defined_classes),
        "candidate_method_rows": method_rows[:1200],
        "method_signatures": method_signatures,
        "interface_method_rows": [row for row in method_rows if row["owner"] in INTERFACE_OWNERS],
        "hook_target_method_rows": hook_target_method_rows,
        "exact_child_media_item_method_match": exact_child,
        "exact_factory_method_match": exact_factory,
        "data_source_factory_contract_matches": has_datasource_factory_contract(
            method_signatures,
            [profiles[key] for key in sorted(profiles)],
            method_rows,
        ),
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


def read_apk_dex_blobs(apk_path: Path) -> list[tuple[str, bytes]]:
    with zipfile.ZipFile(apk_path) as archive:
        dex_names = sorted(
            entry.filename for entry in archive.infolist()
            if re.fullmatch(r"classes[0-9]*\.dex", entry.filename)
        )
        if not dex_names:
            raise ValueError("PUBLISHER_APK_NO_DEX")
        blobs = []
        for name in dex_names:
            info = archive.getinfo(name)
            if info.file_size > DEX_MAX:
                raise ValueError("PUBLISHER_APK_DEX_LIMIT")
            blobs.append((f"{apk_path.name}:{name}", archive.read(name)))
        return blobs


def read_publisher_apk(yandex_apk: Path) -> tuple[dict, list[tuple[str, bytes]]]:
    if not yandex_apk.is_file() or yandex_apk.stat().st_size > MAX_PUBLISHER_APK_BYTES:
        raise ValueError("PUBLISHER_APK_SIZE_OR_PATH_INVALID")
    from audit_gpr_apkpure_arm64_once import CODE, PKG, VERSION, verify
    if (
        VERSION != CELIKOM_BETA74_TARGET_VERSION
        or CODE != CELIKOM_BETA74_TARGET_VERSION_CODE
        or PKG != "ru.yandex.music"
    ):
        raise ValueError("BETA74_HOOKSPEC_TARGET_IDENTITY_MISMATCH")
    verify(yandex_apk)
    dex_blobs = read_apk_dex_blobs(yandex_apk)
    digest = hashlib.sha256()
    with yandex_apk.open("rb") as stream:
        for chunk in iter(lambda: stream.read(1024 * 1024), b""):
            digest.update(chunk)
    return {
        "publisher_artifact_kind": "APK",
        "publisher_package": PKG,
        "publisher_version": VERSION,
        "publisher_version_code": CODE,
        "publisher_apk_bytes": yandex_apk.stat().st_size,
        "publisher_apk_sha256": digest.hexdigest(),
        "signed_apk_count": 1,
        "signed_dex_count": len(dex_blobs),
        "publisher_signature_verified": True,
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
    embedded_profiles = {row["class"]: row for row in embedded.get("candidate_class_profiles", [])}
    publisher_profiles = {row["class"]: row for row in publisher.get("candidate_class_profiles", [])}
    common_profile_classes = set(embedded_profiles) & set(publisher_profiles)
    changed_profiles = [
        name for name in sorted(common_profile_classes)
        if embedded_profiles[name] != publisher_profiles[name]
    ]
    embedded_declared = {
        (owner, field) for owner, fields in embedded.get("candidate_declared_fields", {}).items()
        for field in fields
    }
    publisher_declared = {
        (owner, field) for owner, fields in publisher.get("candidate_declared_fields", {}).items()
        for field in fields
    }
    embedded_access = embedded.get("candidate_method_access_flags", {})
    publisher_access = publisher.get("candidate_method_access_flags", {})
    common_access_methods = set(embedded_access) & set(publisher_access)
    changed_access = [
        name for name in sorted(common_access_methods)
        if embedded_access[name]["access_flags"] != publisher_access[name]["access_flags"]
        or embedded_access[name]["has_code"] != publisher_access[name]["has_code"]
    ]
    embedded_hook_rows = {
        row["method"]: row for row in embedded.get("hook_target_method_rows", [])
    }
    publisher_hook_rows = {
        row["method"]: row for row in publisher.get("hook_target_method_rows", [])
    }
    common_hook_signatures = set(embedded_hook_rows) & set(publisher_hook_rows)
    changed_hook_bodies = [
        signature for signature in sorted(common_hook_signatures)
        if embedded_hook_rows[signature].get("instruction_body_sha256")
        != publisher_hook_rows[signature].get("instruction_body_sha256")
    ]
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
        "candidate_class_profiles_identical": (
            set(embedded_profiles) == set(publisher_profiles) and not changed_profiles
        ),
        "changed_candidate_class_profile_count": len(changed_profiles),
        "changed_candidate_class_profile_samples": [
            {"class": name, "embedded": embedded_profiles[name], "publisher": publisher_profiles[name]}
            for name in changed_profiles[:80]
        ],
        "embedded_only_candidate_class_profile_count": len(set(embedded_profiles) - set(publisher_profiles)),
        "publisher_only_candidate_class_profile_count": len(set(publisher_profiles) - set(embedded_profiles)),
        "candidate_declared_field_sets_identical": embedded_declared == publisher_declared,
        "embedded_only_candidate_declared_field_count": len(embedded_declared - publisher_declared),
        "publisher_only_candidate_declared_field_count": len(publisher_declared - embedded_declared),
        "embedded_only_candidate_declared_field_samples": sorted(embedded_declared - publisher_declared)[:80],
        "publisher_only_candidate_declared_field_samples": sorted(publisher_declared - embedded_declared)[:80],
        "candidate_method_access_flags_identical": (
            set(embedded_access) == set(publisher_access) and not changed_access
        ),
        "changed_candidate_method_access_flag_count": len(changed_access),
        "changed_candidate_method_access_flag_samples": [
            {"method": name, "embedded": embedded_access[name], "publisher": publisher_access[name]}
            for name in changed_access[:80]
        ],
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
        "hook_target_method_signatures_present_in_both": (
            bool(embedded_hook_rows)
            and set(embedded_hook_rows) == set(publisher_hook_rows)
        ),
        "hook_target_method_signature_count": len(common_hook_signatures),
        "hook_target_method_bodies_identical": (
            bool(common_hook_signatures)
            and set(embedded_hook_rows) == set(publisher_hook_rows)
            and not changed_hook_bodies
            and all(
                embedded_hook_rows[name].get("instruction_body_sha256")
                and publisher_hook_rows[name].get("instruction_body_sha256")
                for name in common_hook_signatures
            )
        ),
        "changed_hook_target_method_body_samples": [
            {
                "method": signature,
                "embedded_instruction_sha256": embedded_hook_rows[signature].get("instruction_body_sha256"),
                "publisher_instruction_sha256": publisher_hook_rows[signature].get("instruction_body_sha256"),
            }
            for signature in changed_hook_bodies[:40]
        ],
    }


def run(
    module_report_path: Path,
    chromasync_apk: Path,
    yandex_xapk: Path | None = None,
    yandex_apk: Path | None = None,
) -> dict:
    if (yandex_xapk is None) == (yandex_apk is None):
        raise ValueError("SELECT_EXACTLY_ONE_PUBLISHER_CONTAINER")
    if not module_report_path.is_file():
        raise ValueError("MODULE_REPORT_MISSING")
    module_report = json.loads(module_report_path.read_text(encoding="utf-8"))
    validate_module_report(module_report)

    names = module_candidate_names(module_report)
    wanted = {f"L{name};" for name in names} | TARGET_OWNERS

    embedded_meta, embedded_blobs = read_embedded_origin(chromasync_apk)
    embedded = inspect_dex_blobs(embedded_blobs, wanted)
    if yandex_xapk is not None:
        publisher_meta, publisher_blobs = read_publisher_target(yandex_xapk)
    else:
        publisher_meta, publisher_blobs = read_publisher_apk(yandex_apk)
    publisher = inspect_dex_blobs(publisher_blobs, wanted)
    publisher_source_role_audit = None
    if yandex_apk is not None:
        # The exact #170gpr ARM64 APK is already signer/version verified by
        # read_publisher_apk. These two audits reuse that unchanged APK.
        source_report = target_source_audit.scan_signed([yandex_apk])
        factory_report = target_factory_audit.scan_signed([yandex_apk])
        datasource_roles = evaluate_role_equivalent_datasource_contract(
            embedded["data_source_factory_contract_matches"],
            source_report,
        )
        publisher_source_role_audit = {
            "datasource_contract": datasource_roles,
            "factory_handoff": summarize_target_factory_handoff(factory_report),
            "signed_source_api_verdict": source_report.get("verdict"),
            "source_selection_or_current_track_identity_proven": False,
        }
    cross_version = compare_method_signatures(embedded, publisher)
    cross_version["changed_candidate_method_semantic_traces"] = trace_changed_candidate_methods(
        embedded_blobs,
        publisher_blobs,
        cross_version["changed_candidate_method_body_samples"],
    )
    trace_report = cross_version["changed_candidate_method_semantic_traces"]
    cross_version.update(evaluate_hook_target_method_semantics(
        embedded.get("hook_target_method_rows", []),
        publisher.get("hook_target_method_rows", []),
        trace_report,
    ))
    trace_by_method = {row["method"]: row for row in trace_report.get("methods", [])}
    critical_child_factory_methods = {
        "LlLb;->if(LdA9;LQAa;LOf6;LgA9;)LIr8;",
        "Lcom/yandex/music/shared/player/download2/exo/c;->for(LdA9;LQAa;Lmu3;LgA9;)LOr2$a;",
    }
    critical_rows = [trace_by_method.get(name) for name in critical_child_factory_methods]
    if any(row is None for row in critical_rows):
        critical_status = "UNKNOWN_TRACE_MISSING"
    elif any(
        row.get("embedded_trace_truncated")
        or row.get("publisher_trace_truncated")
        or row.get("status") != "TRACED"
        for row in critical_rows
    ):
        critical_status = "UNKNOWN_TRACE_INCOMPLETE"
    elif all(
        row.get("code_shape_identical")
        and row.get("semantic_event_sequence_identical") is True
        and row.get("call_and_field_sequence_identical") is True
        and row.get("control_flow_and_constant_sequence_identical") is True
        and row.get("type_reference_sequence_identical") is True
        for row in critical_rows
    ):
        critical_status = "PASS"
    else:
        critical_status = "FAIL"
    cross_version["critical_child_factory_semantic_trace_status"] = critical_status
    cross_version["critical_child_factory_semantic_traces_identical"] = critical_status == "PASS"

    fixed_count = len(FIXED_CANDIDATES)
    transferability = (
        "STATIC_HOOK_AND_SOURCE_FACTORY_PATH_COMPATIBLE_ACROSS_RUR_GPR"
        if cross_version["fixed_candidate_class_presence_matches"]
        and cross_version["child_method_signature_present_in_both"]
        and cross_version["factory_method_signature_present_in_both"]
        and cross_version["data_source_factory_contract_present_in_both"]
        and cross_version["candidate_class_profiles_identical"]
        and cross_version["candidate_declared_field_sets_identical"]
        and cross_version["candidate_method_access_flags_identical"]
        and cross_version["expected_hook_target_method_signatures_present_in_both"]
        and cross_version["hook_target_method_semantics_identical"]
        and cross_version["critical_child_factory_semantic_trace_status"] == "PASS"
        else "STATIC_COMPATIBILITY_NOT_ESTABLISHED"
    )
    return {
        "verdict": "CHROMASYNC_DUAL_HOST_CROSSREF_COMPLETE",
        "embedded_host": {
            "version": EMBEDDED_HOST_VERSION,
            **embedded_meta,
            **{k: v for k, v in embedded.items() if k not in {"method_signatures", "method_body_hashes"}},
            "publisher_signature_verified": False,
        },
        "publisher_source_role_audit": publisher_source_role_audit,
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
    publisher_group = parser.add_mutually_exclusive_group(required=True)
    publisher_group.add_argument("--yandex-xapk", type=Path)
    publisher_group.add_argument("--yandex-apk", type=Path)
    args = parser.parse_args()
    print(json.dumps(run(
        args.module_report,
        args.chromasync_apk,
        yandex_xapk=args.yandex_xapk,
        yandex_apk=args.yandex_apk,
    ), sort_keys=True))
