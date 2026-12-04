#!/usr/bin/env python3
"""Read-only issuer-signed #120 MODE-0 child/Factory ABI gate.

Narrowly checks the original ChromaSync role map against genuine
Yandex 2025 #120: lLb.if -> Ir8 and Ir8.<init> factory injection shape.
Does not read or print method bodies, tokens, media, identifiers or APK bytes.
A constructor signature alone is not permission or runtime approval to replace it.
"""
from __future__ import annotations

import argparse
import hashlib
import json
from pathlib import Path
import struct
import tempfile
import zipfile

from a1_private_push_dex_method import Dex, DexError, EXPECTED_LEN, EXPECTED_SHA, uleb
from a1_120_transfer_abi_audit import exact_method_prototype
from a1_private_dex_flow import decode_instructions, FlowDecodeError, INVOKE_METHOD
from uptodown_2025_gpr_ephemeral_verify import unbundle_candidate, verify_split_set

TARGET_CLASSES = frozenset({"LIr8;", "LlLb;", "LOxa;", "LVN7;", "LCC2$a;"})
EXPECTED_CHILD = ("LlLb;", "if", ("LdA9;", "LQAa;", "LOf6;", "LgA9;"), "LIr8;")
EXPECTED_SOURCE_ARG = ("LOxa;", "goto", ("LyEa;",), "Ljava/lang/Object;")
EXPECTED_PLAYER = ("LVN7;", "if", ("LaC7;",), "LAA4$d;")
EXPECTED_FACTORY = ("LCC2$a;", "for", (), "LCC2;")
MAX_DEX_BYTES = 48_000_000


def declared_ir8_constructors(dex: Dex) -> list[tuple[tuple[str, ...], bool]]:
    """Parse only Ir8's own direct method declarations, no bytecode."""
    results = []
    for i in range(dex.class_count):
        base = dex.class_off + 32 * i
        class_idx, = struct.unpack_from("<I", dex.data, base)
        if dex.type(class_idx) != "LIr8;":
            continue
        off, = struct.unpack_from("<I", dex.data, base + 24)
        if off == 0:
            raise DexError("MODE0_CHILD_CLASS_DATA_MISSING")
        static_count, off = uleb(dex.data, off)
        instance_count, off = uleb(dex.data, off)
        direct_count, off = uleb(dex.data, off)
        virtual_count, off = uleb(dex.data, off)
        if max(static_count, instance_count, direct_count, virtual_count) > 1024:
            raise DexError("MODE0_CHILD_MEMBERS_BOUND")
        for _ in range(static_count + instance_count):
            _, off = uleb(dex.data, off)
            _, off = uleb(dex.data, off)
        for group, count in (("direct", direct_count), ("virtual", virtual_count)):
            index = 0
            for _ in range(count):
                step, off = uleb(dex.data, off)
                index += step
                flags, off = uleb(dex.data, off)
                _, off = uleb(dex.data, off)  # code offset not inspected
                if index >= dex.method_count:
                    raise DexError("MODE0_CHILD_METHOD_INDEX_INVALID")
                owner, name, args, result = exact_method_prototype(dex, index)
                if owner != "LIr8;":
                    raise DexError("MODE0_CHILD_METHOD_OWNER_DRIFT")
                if name == "<init>":
                    if group != "direct" or result != "V" or len(args) > 16:
                        raise DexError("MODE0_CHILD_CTOR_INVALID")
                    results.append((args, bool(flags & 0x1)))
        if len(results) > 24:
            raise DexError("MODE0_CHILD_CTOR_OVERFLOW")
    return results



def declared_ir8_field_types(dex: Dex) -> dict[str, int]:
    """Count only declared Ir8 instance field *types*, never names or values."""
    result = {}
    fields_count, fields_off = struct.unpack_from("<II", dex.data, 80)
    if fields_count > 100000 or fields_off + fields_count * 8 > len(dex.data):
        raise DexError("MODE0_FIELDS_TABLE_INVALID")
    for i in range(dex.class_count):
        base = dex.class_off + 32 * i
        class_idx, = struct.unpack_from("<I", dex.data, base)
        if dex.type(class_idx) != "LIr8;":
            continue
        off, = struct.unpack_from("<I", dex.data, base + 24)
        if off == 0:
            raise DexError("MODE0_CHILD_FIELDS_DATA_MISSING")
        static_count, off = uleb(dex.data, off)
        instance_count, off = uleb(dex.data, off)
        _, off = uleb(dex.data, off)
        _, off = uleb(dex.data, off)
        if static_count + instance_count > 1024:
            raise DexError("MODE0_CHILD_FIELDS_BOUND")
        for is_static, count in ((True, static_count), (False, instance_count)):
            index = 0
            for _ in range(count):
                step, off = uleb(dex.data, off)
                index += step
                _, off = uleb(dex.data, off)
                if index >= fields_count:
                    raise DexError("MODE0_CHILD_FIELD_INDEX_INVALID")
                owner_idx, type_idx, _ = struct.unpack_from(
                    "<HHI", dex.data, fields_off + index * 8)
                if dex.type(owner_idx) != "LIr8;":
                    raise DexError("MODE0_CHILD_FIELD_OWNER_INVALID")
                if not is_static:
                    typ = dex.type(type_idx)
                    result[typ] = result.get(typ, 0) + 1
    return result


def exact_llb_ir8_constructor_callsite(dex: Dex) -> list[dict]:
    """Only direct lLb.if -> Ir8.<init> calls, bounded to this one publisher method."""
    findings = []
    for i in range(dex.class_count):
        base = dex.class_off + 32 * i
        class_idx, = struct.unpack_from("<I", dex.data, base)
        if dex.type(class_idx) != "LlLb;":
            continue
        off, = struct.unpack_from("<I", dex.data, base + 24)
        if not off:
            raise DexError("MODE0_CHILD_CALLER_DATA_UNAVAILABLE")
        static_count, off = uleb(dex.data, off)
        instance_count, off = uleb(dex.data, off)
        direct_count, off = uleb(dex.data, off)
        virtual_count, off = uleb(dex.data, off)
        if max(static_count, instance_count, direct_count, virtual_count) > 1024:
            raise DexError("MODE0_CHILD_CALLER_MEMBERS_INVALID")
        for _ in range(static_count + instance_count):
            _, off = uleb(dex.data, off)
            _, off = uleb(dex.data, off)
        for count in (direct_count, virtual_count):
            index = 0
            for _ in range(count):
                step, off = uleb(dex.data, off)
                index += step
                flags, off = uleb(dex.data, off)
                code_off, off = uleb(dex.data, off)
                if index >= dex.method_count:
                    raise DexError("MODE0_CHILD_CALLER_INDEX")
                if exact_method_prototype(dex, index) != EXPECTED_CHILD:
                    continue
                if not code_off or code_off + 16 > len(dex.data):
                    raise DexError("MODE0_CHILD_CALLER_CODE_UNAVAILABLE")
                registers, inputs = struct.unpack_from("<HH", dex.data, code_off)
                size, = struct.unpack_from("<I", dex.data, code_off + 12)
                if size > 200000 or code_off + 16 + size * 2 > len(dex.data):
                    raise DexError("MODE0_CHILD_CALLER_CODE_BOUND")
                instructions = dex.data[code_off+16:code_off+16+size*2]
                try:
                    decoded = decode_instructions(instructions)
                except FlowDecodeError:
                    raise DexError("MODE0_CHILD_CALLER_CODE_UNDECODABLE") from None
                if len(decoded) > 6000:
                    raise DexError("MODE0_CHILD_CALLER_INS_BOUND")
                for pc, op, _ in decoded:
                    if op not in INVOKE_METHOD:
                        continue
                    target = struct.unpack_from("<H", instructions, pc+2)[0]
                    if target >= dex.method_count:
                        raise DexError("MODE0_CHILD_CALLER_INVOKE_INDEX")
                    owner, name, args, returns = exact_method_prototype(dex, target)
                    if owner != "LIr8;" or name != "<init>":
                        continue
                    if op in (0x70, 0x71, 0x72, 0x6e, 0x6f):
                        n = instructions[pc+1] >> 4
                        raw = instructions[pc+4:pc+6]
                        regs = [raw[0]&15, raw[0]>>4, raw[1]&15,
                                raw[1]>>4, instructions[pc+1]&15][:n]
                    elif 0x74 <= op <= 0x78:
                        n = instructions[pc+1]
                        start, = struct.unpack_from("<H", instructions, pc+4)
                        regs = list(range(start, start + n))
                    else:
                        raise DexError("MODE0_CHILD_UNSUPPORTED_CTOR_INVOKE")
                    if n != len(args) + 1 or len(args) > 12:
                        raise DexError("MODE0_CHILD_CTOR_INVOKE_ARITY")
                    param_start = registers - inputs
                    labels = ["ARG_" + str(r-param_start) if
                              param_start <= r < registers else "LOCAL" for r in regs[1:]]
                    findings.append({
                        "caller_static": bool(flags & 0x8),
                        "constructor_parameter_count": len(args),
                        "constructor_argument_register_origins": labels,
                        "ctor_call_uses_range": op == 0x76,
                    })
    if len(findings) > 6:
        raise DexError("MODE0_CHILD_CTOR_CALL_OVERFLOW")
    return findings

def classify_mode0(methods: set, ctors: list) -> dict:
    """Fail closed on ambiguous or incompatible host child-source shapes."""
    if EXPECTED_CHILD not in methods:
        raise DexError("MODE0_EXACT_CHILD_METHOD_MISSING")
    if EXPECTED_SOURCE_ARG not in methods:
        raise DexError("MODE1_EXACT_SOURCE_ARG_METHOD_MISSING")
    if EXPECTED_PLAYER not in methods:
        raise DexError("MODE2_EXACT_PLAYER_GATE_MISSING")
    if EXPECTED_FACTORY not in methods:
        raise DexError("MODE0_EXACT_FACTORY_ABI_MISSING")
    candidates = [(args, public) for args, public in ctors
                  if args.count("LOf6;") == 1 and args.count("LCC2$a;") == 1]
    if not candidates:
        raise DexError("MODE0_CHILD_FACTORY_CTOR_NOT_FOUND")
    if len(candidates) != 1:
        raise DexError("MODE0_CHILD_FACTORY_CTOR_AMBIGUOUS")
    args, public = candidates[0]
    return {
        "signed_120_chromasync_mode2_player_gate": "EXACT_METHOD_FOUND",
        "signed_120_chromasync_mode1_source_arg": "EXACT_METHOD_FOUND",
        "signed_120_chromasync_mode0_child": "EXACT_METHOD_FOUND",
        "signed_120_mode0_child_factory_ctor": "EXACTLY_ONE",
        "ir8_constructor_access": "PUBLIC" if public else "NONPUBLIC_REFLECTION_REQUIRED",
        "ir8_constructor_arg_types": list(args),
        "ir8_of6_arg_index": args.index("LOf6;"),
        "ir8_factory_arg_index": args.index("LCC2$a;"),
        "runtime_child_replacement_executed": False,
        "real_selected_song_or_decoder_tested": False,
        "publisher_apk_modified": False,
    }


def audit_xapk(path: Path) -> dict:
    if path.is_symlink() or not path.is_file() or path.stat().st_size != EXPECTED_LEN:
        raise DexError("MODE0_XAPK_LENGTH_INVALID")
    with path.open("rb") as stream:
        if hashlib.file_digest(stream, "sha256").hexdigest() != EXPECTED_SHA:
            raise DexError("MODE0_XAPK_SHA256_INVALID")
    with tempfile.TemporaryDirectory(prefix="celikom-a1-mode0-") as directory:
        splits = unbundle_candidate(path, Path(directory))
        signed = verify_split_set(splits)
        if signed["verified_issuer_signed_splits"] != 16:
            raise DexError("MODE0_SIGNED_SPLITS_INVALID")
        methods = set()
        constructors = []
        field_counts = {}
        ctor_calls = []
        dex_count = 0
        for split in splits:
            with zipfile.ZipFile(split) as apk:
                for name in apk.namelist():
                    if not (name == "classes.dex" or
                            name.startswith("classes") and name.endswith(".dex") and
                            name[7:-4].isdigit()):
                        continue
                    entry = apk.getinfo(name)
                    if entry.file_size <= 0 or entry.file_size > MAX_DEX_BYTES:
                        raise DexError("MODE0_DEX_SIZE_INVALID")
                    dex = Dex(apk.read(entry))
                    dex_count += 1
                    if dex_count > 16:
                        raise DexError("MODE0_DEX_COUNT_INVALID")
                    for i in range(dex.method_count):
                        owner, name = dex.method(i)
                        if owner in TARGET_CLASSES:
                            methods.add(exact_method_prototype(dex, i))
                    ctor_calls.extend(exact_llb_ir8_constructor_callsite(dex))
                    constructors.extend(declared_ir8_constructors(dex))
                    for typ, n in declared_ir8_field_types(dex).items():
                        field_counts[typ] = field_counts.get(typ, 0) + n
        if dex_count != 6:
            raise DexError("MODE0_ISSUER_DEX_COUNT_INVALID")
        return {
            "verified_original_splits": signed["verified_issuer_signed_splits"],
            "issuer_dex_count": dex_count,
            **classify_mode0(methods, constructors),
            "signed_llb_if_to_ir8_ctor_calls": ctor_calls,
            "ir8_instance_factory_field_count": field_counts.get("LCC2$a;", 0),
            "ir8_instance_ctor_type_field_counts": {
                typ: field_counts.get(typ, 0) for typ in
                classify_mode0(methods, constructors)["ir8_constructor_arg_types"]
                if typ != "LCC2$a;"
            },
        }


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("--xapk", required=True, type=Path)
    print(json.dumps(audit_xapk(parser.parse_args().xapk),
                     sort_keys=True, ensure_ascii=True))
