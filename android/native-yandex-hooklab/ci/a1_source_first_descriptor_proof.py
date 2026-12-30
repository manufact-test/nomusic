#!/usr/bin/env python3
"""A1 signed 2025 exact source-descriptor construction audit, READ ONLY.

One bounded question: which field types and direct calls appear when the
publisher makes its download2 LQAa descriptor, then passes that descriptor
into its Exo factory? The existing signed LcA9 -> ExoPlayer source identity
check is reused, not repeated or widened.

Does NOT assert that the codec, metadata or seek of an alternative file are
bound to the selected player. Never reads field VALUES, URLs or media.
"""
from __future__ import annotations

import argparse
import json
import os
import re
import struct
import tempfile
import zipfile
from pathlib import Path

import lca9_exact_source_player_identity as lca9
import lft2_class_inspection as trusted

audit = trusted.audit
BUILDER = (
    "Lcom/yandex/music/shared/player/download2/o;", "while",
    "(LQBa;Lf6a;Ln26;)LQAa;",
)
FACTORY = (
    "Lcom/yandex/music/shared/player/download2/exo/c;", "for",
    "(LdA9;LQAa;Lmu3;LgA9;)LOr2$a;",
)
CHILD_FACTORY = (
    "LlLb;", "if",
    "(LdA9;LQAa;LOf6;LgA9;)LIr8;",
)
DESCRIPTOR = "LQAa;"
FIELD_OPCODES = range(0x52, 0x6E)
MAX_DEX = 6
MAX_METHOD_INSTRUCTIONS = 2400
MAX_DESCRIPTOR_FIELDS = 128
MAX_REF_COUNTS = 512


def field_info(dex, index):
    count, off = dex.table(80, 8)
    if index < 0 or index >= count:
        raise ValueError("A1_FIELD_INDEX_INVALID")
    owner_idx, type_idx, name_idx = struct.unpack_from(
        "<HHI", dex.data, off + index * 8
    )
    return dex.descriptor(owner_idx), dex.descriptor(type_idx), dex.string(name_idx)


def type_group(typ):
    if typ == DESCRIPTOR:
        return "NATIVE_DESCRIPTOR"
    if typ in ("LQBa;", "Lf6a;", "Ln26;"):
        return "NATIVE_BUILDER_INPUT"
    if typ == "Landroid/net/Uri;":
        return "URI"
    if typ == "Ljava/lang/String;":
        return "STRING"
    if typ in ("J", "I", "Z", "B", "S", "F", "D"):
        return "PRIMITIVE"
    if typ.startswith("Lcom/yandex/music/shared/player/"):
        return "PUBLISHER_PLAYER_OBJECT"
    return "OTHER"


def inspect_exact_method(dex, code_off):
    if not code_off:
        raise ValueError("A1_METHOD_WITHOUT_BODY")
    fields, calls = {}, {}
    instructions = 0
    for _pc, opcode, words in audit.instructions(dex, code_off):
        instructions += 1
        if instructions > MAX_METHOD_INSTRUCTIONS:
            raise ValueError("A1_SOURCE_METHOD_TOO_LARGE")
        if opcode in FIELD_OPCODES:
            owner, typ, _name = field_info(dex, words[1])
            group = ("DESCRIPTOR_FIELD_" if owner == DESCRIPTOR else "OTHER_FIELD_")
            key = group + type_group(typ)
            fields[key] = fields.get(key, 0) + 1
        if opcode in audit.INVOKES and 0x6E <= opcode <= 0x78:
            owner, name, signature = dex.method(words[1])
            group = ("DESCRIPTOR_METHOD" if owner == DESCRIPTOR
                     else "FACTORY_INTERNAL" if owner == FACTORY[0]
                     else "BUILDER_INTERNAL" if owner == BUILDER[0]
                     else "OTHER_METHOD")
            calls[group] = calls.get(group, 0) + 1
    if sum(fields.values()) > MAX_REF_COUNTS or sum(calls.values()) > MAX_REF_COUNTS:
        raise ValueError("A1_SOURCE_REFERENCE_BUDGET")
    return {
        "instructions": instructions,
        "field_reads_writes_by_type": dict(sorted(fields.items())),
        "calls_by_owner": dict(sorted(calls.items())),
    }


def scan_signed(splits):
    targets = {}
    descriptor_field_types = {}
    descriptor_defined = 0
    exact_factory_descriptor_field_types = set()
    exact_child_descriptor_field_types = set()
    exact_factory_descriptor_fields = set()
    exact_child_descriptor_fields = set()
    dex_count = 0
    for apk in splits:
        with zipfile.ZipFile(apk) as archive:
            for entry in archive.infolist():
                if not re.fullmatch(r"classes[0-9]*\.dex", entry.filename):
                    continue
                if entry.file_size > audit.DEX_MAX:
                    raise ValueError("A1_DEX_BUDGET")
                dex_count += 1
                dex = audit.Dex(archive.read(entry.filename))
                for i in range(dex.class_count):
                    if dex.descriptor(dex.u32(dex.class_offset + i * 32)) == DESCRIPTOR:
                        descriptor_defined += 1
                count, off = dex.table(80, 8)
                for i in range(count):
                    owner, typ, _name = field_info(dex, i)
                    if owner == DESCRIPTOR:
                        group = type_group(typ)
                        descriptor_field_types[group] = descriptor_field_types.get(group, 0) + 1
                        if sum(descriptor_field_types.values()) > MAX_DESCRIPTOR_FIELDS:
                            raise ValueError("A1_DESCRIPTOR_FIELD_BUDGET")
                for method, _flags, code_off in audit.method_definitions_with_flags(dex):
                    if method not in (BUILDER, FACTORY, CHILD_FACTORY):
                        continue
                    if method in targets:
                        raise ValueError("A1_DUPLICATE_EXACT_METHOD")
                    targets[method] = inspect_exact_method(dex, code_off)
                    if method in (FACTORY, CHILD_FACTORY):
                        target = (exact_factory_descriptor_field_types
                                  if method == FACTORY
                                  else exact_child_descriptor_field_types)
                        exact = (exact_factory_descriptor_fields
                                 if method == FACTORY
                                 else exact_child_descriptor_fields)
                        for _pc, opcode, words in audit.instructions(dex, code_off):
                            if opcode in FIELD_OPCODES:
                                owner, typ, name = field_info(dex, words[1])
                                if owner == DESCRIPTOR:
                                    target.add(typ)
                                    exact.add((owner, typ, name))
    if dex_count != MAX_DEX:
        raise ValueError("A1_EXPECTED_SIX_DEX")
    if descriptor_defined != 1 or len(targets) != 3:
        raise ValueError("A1_ORIGINAL_SOURCE_DESCRIPTOR_SHAPE_CHANGED")
    # Inspect only the concrete descriptor field types used by the original
    # native Exo factory and its directly attested progressive child producer.
    # This is not a global type/field scan or a claim about selected audio.
    active_child_types = {
        x for x in exact_factory_descriptor_field_types
        | exact_child_descriptor_field_types
        if x.startswith("L") and x != DESCRIPTOR
    }
    if len(active_child_types) > 12:
        raise ValueError("A1_NESTED_DESCRIPTOR_TYPE_BUDGET")
    nested_field_types = {}
    for apk in splits:
        with zipfile.ZipFile(apk) as archive:
            for entry in archive.infolist():
                if not re.fullmatch(r"classes[0-9]*\.dex", entry.filename):
                    continue
                dex = audit.Dex(archive.read(entry.filename))
                count, off = dex.table(80, 8)
                for index in range(count):
                    owner, typ, _name = field_info(dex, index)
                    if owner not in active_child_types:
                        continue
                    label = type_group(typ)
                    nested_field_types[label] = nested_field_types.get(label, 0) + 1
                    if sum(nested_field_types.values()) > 256:
                        raise ValueError("A1_NESTED_DESCRIPTOR_FIELD_BUDGET")
    return {
        "signed_dex_count": dex_count,
        "exact_descriptor_defined": True,
        "descriptor_field_types": dict(sorted(descriptor_field_types.items())),
        "original_builder": targets[BUILDER],
        "original_exo_factory": targets[FACTORY],
        "original_progressive_child_factory": targets[CHILD_FACTORY],
        "original_factory_descriptor_field_count": len(exact_factory_descriptor_field_types),
        "original_child_descriptor_field_count": len(exact_child_descriptor_field_types),
        "overlap_descriptor_field_types": len(exact_factory_descriptor_field_types
                                              & exact_child_descriptor_field_types),
        # Field-ref equality, not merely two obfuscated fields with one type.
        "overlap_exact_descriptor_fields": len(exact_factory_descriptor_fields
                                               & exact_child_descriptor_fields),
        "original_factory_exact_descriptor_fields": len(exact_factory_descriptor_fields),
        "original_child_exact_descriptor_fields": len(exact_child_descriptor_fields),
        "directly_referenced_nested_descriptor_field_types":
            dict(sorted(nested_field_types.items())),
        "exact_child_source_builder_found": True,
        "original_builder_to_factory_shape_present": True,
        "alternate_media_format_bound_to_original_descriptor": False,
        "alternate_seek_offset_origin_proven": False,
        "live_selected_alternate_to_decoder_proven": False,
        "source_first_ready_to_ship": False,
        "verdict": "SOURCE_FIRST_DESCRIPTOR_METADATA_AND_SEEK_PROOF_REQUIRED",
        "vendor_values_account_audio_or_urls_read": False,
    }


def run(xapk):
    if os.environ.get("GITHUB_ACTIONS") != "true":
        raise RuntimeError("EPHEMERAL_CI_ONLY")
    # Reuse the already proven, pinned signed LcA9 -> Player graph and its
    # publisher signer verification. Do not duplicate its CFG analysis.
    prior = lca9.run(xapk)
    if not prior.get("same_LiLb_instance_constructor_to_player_setter_proven"):
        raise ValueError("A1_EXISTING_PLAYER_SOURCE_IDENTITY_REGRESSED")
    with tempfile.TemporaryDirectory(prefix="celikom-a1-descriptor-proof-") as tmp:
        splits = audit.unbundle_candidate(xapk, Path(tmp))
        if len(splits) != 16:
            raise ValueError("A1_EXPECTED_SIXTEEN_SIGNED_SPLITS")
        report = scan_signed(splits)
    return {
        **report,
        "existing_player_source_identity_reused": True,
        "issuer_signed_original_input_verified": True,
        "read_only": True,
    }


if __name__ == "__main__":
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument("--xapk", required=True, type=Path)
    args = p.parse_args()
    try:
        print(json.dumps(run(args.xapk), sort_keys=True))
    except (ValueError, RuntimeError, OSError, zipfile.BadZipFile, audit.DexError) as error:
        safe = str(error)
        print(json.dumps({
            "verdict": "SOURCE_FIRST_DESCRIPTOR_AUDIT_INCOMPLETE",
            "safe_error": safe if re.fullmatch(r"[A-Z0-9_]{1,80}", safe) else None,
            "source_first_ready_to_ship": False,
        }, sort_keys=True))
        raise SystemExit(2)
