#!/usr/bin/env python3
"""Bounded direct-constructor callsite audit for the exact original Track/Album models.

This follows only direct constructor calls to the two model classes already
observed in the exact source-setter/Child chain. It records sanitized register
origins for constructor arguments, including whitelisted publisher identity
field labels. It does not inspect unrelated objects or export vendor names,
IDs, titles, URLs, credentials or media.
"""
from __future__ import annotations

import argparse
import json
import os
import tempfile
import zipfile
from collections import Counter
from pathlib import Path

import lft2_class_inspection as trusted
from a1_private_signed_ynison_queue_metadata import (
    LABELS as PUBLISHER_LABELS,
    field_annotation_labels,
    read_class_data,
    QUEUE_PAIR_LABELS,
)

audit = trusted.audit
TRACK = "Lru/yandex/music/data/audio/o;"
ALBUM = "Lru/yandex/music/data/audio/Album;"
SOURCE_ROLE_OWNERS = {
    "LGp0;": "TRACK_CREATOR",
    "LFp0;": "TRACK_CONTINUATION",
    "LDp0;": "TRACK_FLOW",
    "LcA9;": "PLAYER_SOURCE_SETTER",
    "LRAa;": "DESCRIPTOR_CONTINUATION",
    "Lcom/yandex/music/shared/player/download2/o;": "DESCRIPTOR_BUILDER",
    TRACK: "TRACK_MODEL",
    ALBUM: "ALBUM_MODEL",
    "LiLb;": "MEDIA_SOURCE",
    "LlLb;": "CHILD_FACTORY",
    "LOf6;": "CHILD_ITEM",
}
Y_MARKERS = ("Lru/yandex/", "Lcom/yandex/")
BRANCHES = set(range(0x28, 0x3e)) | {0x2b, 0x2c, 0xfa, 0xfb, 0xfc, 0xfd}
EXITS = {0x0e, 0x0f, 0x10, 0x11, 0x27}
MAX_METHODS = 60000
MAX_CONSTRUCTOR_CALLS = 2048
MAX_LABELS_PER_CALLSITE = 64


def normalize_label(value):
    if not isinstance(value, str):
        return ""
    return "".join(ch for ch in value.lower() if ch.isalnum())


def method_label(value):
    label = normalize_label(value)
    for prefix in ("get", "is", "has"):
        if label.startswith(prefix):
            label = label[len(prefix):]
            break
    return label if label in PUBLISHER_LABELS else ""


def return_descriptor(proto):
    close = proto.find(")")
    return proto[close + 1:] if close >= 0 else ""


def type_category(value):
    if value == TRACK:
        return "TRACK_OBJECT"
    if value == ALBUM:
        return "ALBUM_OBJECT"
    if value in ("J", "I", "S", "B", "C", "D", "F"):
        return "NUMERIC"
    if value in ("Ljava/lang/String;", "Ljava/lang/CharSequence;"):
        return "STRING"
    if value.startswith(Y_MARKERS):
        return "YANDEX_OBJECT"
    if value.startswith("L"):
        return "OTHER_OBJECT"
    return "OTHER_PRIMITIVE"


def destination_register(op, words):
    if op in (0x01, 0x04, 0x07, 0x12, 0x20, 0x21, 0x23):
        return (words[0] >> 8) & 0x0f
    if op in (0x02, 0x05, 0x08, 0x0a, 0x0b, 0x0c, 0x0d,
              0x13, 0x14, 0x15, 0x16, 0x17, 0x18, 0x19,
              0x1a, 0x1b, 0x1c, 0x22, 0xfe, 0xff):
        return (words[0] >> 8) & 0xff
    if op in (0x03, 0x06, 0x09):
        return words[1]
    if 0x2d <= op <= 0x31 or 0x44 <= op <= 0x4a or 0x90 <= op <= 0xaf:
        return (words[0] >> 8) & 0xff
    if 0x52 <= op <= 0x58:
        return (words[0] >> 8) & 0x0f
    if 0x60 <= op <= 0x66:
        return (words[0] >> 8) & 0xff
    if 0x7b <= op <= 0x8f or 0xb0 <= op <= 0xcf or 0xd0 <= op <= 0xe2:
        return (words[0] >> 8) & 0x0f
    return None


def move_source_register(op, words):
    if op in (0x01, 0x04, 0x07):
        return (words[0] >> 12) & 0x0f
    if op in (0x02, 0x05, 0x08):
        return words[1]
    if op in (0x03, 0x06, 0x09):
        return words[2]
    return None


def field_labels_for_dex(dex):
    labels_by_field = {}
    for class_index in range(dex.class_count):
        base = dex.class_offset + class_index * 32
        annotation_directory = dex.u32(base + 20)
        if not annotation_directory:
            continue
        field_count = dex.u32(annotation_directory + 4)
        if field_count > 4096:
            raise ValueError("TRACK_ALBUM_CONSTRUCTOR_FIELD_ANNOTATION_LIMIT")
        field_base = annotation_directory + 16
        dex.bounds(field_base, field_count * 8)
        for index in range(field_count):
            field_index = dex.u32(field_base + index * 8)
            set_offset = dex.u32(field_base + index * 8 + 4)
            labels = field_annotation_labels(
                dex, set_offset, allowed=PUBLISHER_LABELS)
            if labels:
                labels_by_field[field_index] = set(labels)
    return labels_by_field


def initial_parameter_origins(dex, code_offset, method, access_flags):
    dex.bounds(code_offset, 16)
    registers_size = int.from_bytes(dex.data[code_offset:code_offset + 2], "little")
    incoming_words = int.from_bytes(dex.data[code_offset + 2:code_offset + 4], "little")
    if registers_size > 65535 or incoming_words > registers_size:
        return {}
    first_parameter_register = registers_size - incoming_words
    params = audit.parse_types(method[2])
    is_static = bool(access_flags & 0x0008)
    origins = {}
    cursor = first_parameter_register
    if not is_static:
        origins[cursor] = ("METHOD_PARAMETER", "THIS")
        cursor += 1
    for index, typ in enumerate(params):
        origins[cursor] = ("METHOD_PARAMETER", type_category(typ), index)
        if typ in ("J", "D"):
            origins[cursor + 1] = ("WIDE_PARAMETER_CONTINUATION", type_category(typ), index)
            cursor += 2
        else:
            cursor += 1
    return origins


def build_origin_map(dex, method, access_flags, code_offset, instructions, end_index,
                     field_labels):
    origins = initial_parameter_origins(dex, code_offset, method, access_flags)
    for index, (_pc, op, words) in enumerate(instructions[:end_index]):
        if op in BRANCHES or op in EXITS:
            origins.clear()
            continue
        if op in audit.INVOKES:
            continue
        if op in (0x01, 0x02, 0x03, 0x04, 0x05, 0x06, 0x07, 0x08, 0x09):
            dest = destination_register(op, words)
            source = move_source_register(op, words)
            if dest is not None:
                origins[dest] = origins.get(source, ("MOVE_FROM_UNKNOWN",))
            continue
        if op in (0x0a, 0x0b, 0x0c):
            dest = destination_register(op, words)
            if dest is not None:
                previous = instructions[index - 1] if index > 0 else None
                if previous and previous[1] in audit.INVOKES:
                    target = dex.method(previous[2][1])
                    label = method_label(target[1])
                    origins[dest] = (
                        "METHOD_RETURN",
                        type_category(return_descriptor(target[2])),
                        label,
                    )
                else:
                    origins[dest] = ("METHOD_RESULT_UNKNOWN",)
            continue
        if 0x52 <= op <= 0x58 or 0x60 <= op <= 0x66:
            dest = destination_register(op, words)
            field = audit.field_id(dex, words[1])
            labels = set(field_labels.get(words[1], set()))
            direct_name = normalize_label(field[1])
            if direct_name in PUBLISHER_LABELS:
                labels.add(direct_name)
            origins[dest] = (
                "FIELD_READ",
                type_category(field[2]),
                tuple(sorted(labels)),
                type_category(field[0]),
                field[0],
            )
            continue
        if op in (0x1a, 0x1b):
            dest = destination_register(op, words)
            string_index = words[1] if op == 0x1a else words[1] | (words[2] << 16)
            label = normalize_label(dex.string(string_index))
            origins[dest] = ("STRING_CONSTANT", label if label in PUBLISHER_LABELS else "")
            continue
        if 0x12 <= op <= 0x19:
            dest = destination_register(op, words)
            origins[dest] = ("NUMERIC_CONSTANT",)
            continue
        dest = destination_register(op, words)
        if dest is not None:
            origins[dest] = ("OTHER_WRITE", op)
    return origins


def inspect_dexes(dexes):
    totals = {
        "track": Counter(),
        "album": Counter(),
    }
    role_counts = {"track": Counter(), "album": Counter()}
    caller_methods = {"track": set(), "album": set()}
    label_counts = {"track": Counter(), "album": Counter()}
    formal_type_counts = {"track": Counter(), "album": Counter()}
    origin_category_counts = {"track": Counter(), "album": Counter()}
    source_field_owner_categories = {"track": Counter(), "album": Counter()}
    field_label_seen = {"track": set(), "album": set()}
    external_callsite_summaries = {"track": [], "album": []}
    method_count = 0
    constructor_calls = 0

    for dex in dexes:
        field_labels = field_labels_for_dex(dex)
        class_bases = {
            dex.descriptor(dex.u32(dex.class_offset + class_index * 32)):
                dex.class_offset + class_index * 32
            for class_index in range(dex.class_count)
        }
        for caller, access_flags, code_offset in audit.method_definitions_with_flags(dex):
            owner = caller[0]
            # Exact model producers plus known serializer implementations.
            # Do not expand into unrelated application packages.
            if (not owner.startswith(Y_MARKERS + (
                    "Lcom/squareup/moshi/", "Lcom/google/gson/",
                    "Lcom/fasterxml/jackson/", "Lkotlinx/serialization/",
                    "Lorg/json/", "Landroid/util/"))
                    and owner not in SOURCE_ROLE_OWNERS):
                continue
            method_count += 1
            if method_count > MAX_METHODS:
                raise ValueError("TRACK_ALBUM_CONSTRUCTOR_METHOD_BOUND")
            if not code_offset:
                continue
            instructions = list(audit.instructions(dex, code_offset))
            origins = initial_parameter_origins(dex, code_offset, caller, access_flags)
            for index, (_pc, op, words) in enumerate(instructions):
                if op in audit.INVOKES:
                    target = dex.method(words[1])
                    model = "track" if target[0] == TRACK else "album" if target[0] == ALBUM else None
                    if model and target[1] == "<init>":
                        constructor_calls += 1
                        if constructor_calls > MAX_CONSTRUCTOR_CALLS:
                            raise ValueError("TRACK_ALBUM_CONSTRUCTOR_CALL_BOUND")
                        totals[model]["callsite_count"] += 1
                        caller_methods[model].add(caller)
                        role = SOURCE_ROLE_OWNERS.get(
                            owner, "OTHER_YANDEX" if owner.startswith(Y_MARKERS)
                            else "OTHER_PACKAGE")
                        role_counts[model][role] += 1
                        caller_param_types = audit.parse_types(caller[2])
                        caller_param_categories = Counter(
                            type_category(value) for value in caller_param_types)
                        caller_model_label_categories = Counter()
                        for parameter_type in caller_param_types:
                            if not parameter_type.startswith("L"):
                                continue
                            class_base = class_bases.get(parameter_type)
                            if class_base is None:
                                continue
                            class_fields, _class_methods = read_class_data(
                                dex, parameter_type, dex.u32(class_base + 24), False)
                            if class_fields is None:
                                continue
                            parameter_labels = set()
                            for field_index, field_name, _field_type in class_fields:
                                direct_label = normalize_label(field_name)
                                if direct_label in PUBLISHER_LABELS:
                                    parameter_labels.add(direct_label)
                                parameter_labels.update(field_labels.get(field_index, set()))
                            if QUEUE_PAIR_LABELS <= parameter_labels:
                                caller_model_label_categories["QUEUE_PAIR_MODEL"] += 1
                            for label in parameter_labels:
                                caller_model_label_categories[label] += 1
                        formal_types = audit.parse_types(target[2])
                        register_types = audit.expand_invoke_register_types(
                            target[0], formal_types, False)
                        registers = audit.invoke_registers(op, words)
                        if len(registers) != len(register_types):
                            totals[model]["argument_register_shape_mismatch"] += 1
                        site_origin_counts = Counter()
                        site_field_owner_categories = Counter()
                        site_field_labels = Counter()
                        site_field_owner_model_labels = Counter()
                        site_method_labels = Counter()
                        site_formal_types = Counter()
                        for register, formal_type in zip(registers, register_types):
                            if formal_type is None or formal_type == target[0]:
                                continue
                            formal_category = type_category(formal_type)
                            formal_type_counts[model][formal_category] += 1
                            site_formal_types[formal_category] += 1
                            origin = origins.get(register, ("UNKNOWN_ORIGIN",))
                            origin_category_counts[model][origin[0]] += 1
                            site_origin_counts[origin[0]] += 1
                            if origin[0] == "METHOD_PARAMETER":
                                site_origin_counts["METHOD_PARAMETER_" + origin[1]] += 1
                            elif origin[0] == "METHOD_RETURN":
                                if origin[2]:
                                    label_counts[model][origin[2]] += 1
                                    site_method_labels[origin[2]] += 1
                                site_origin_counts["METHOD_RETURN_" + origin[1]] += 1
                            elif origin[0] == "FIELD_READ":
                                labels = set(origin[2])
                                field_label_seen[model].update(labels)
                                for label in labels:
                                    label_counts[model][label] += 1
                                    site_field_labels[label] += 1
                                source_field_owner_categories[model][origin[3]] += 1
                                site_field_owner_categories[origin[3]] += 1
                                owner_base = class_bases.get(origin[4])
                                if owner_base is not None:
                                    owner_fields, _owner_methods = read_class_data(
                                        dex, origin[4], dex.u32(owner_base + 24), False)
                                    owner_labels = set()
                                    if owner_fields is not None:
                                        for owner_field_index, owner_field_name, _owner_field_type in owner_fields:
                                            direct_owner_label = normalize_label(owner_field_name)
                                            if direct_owner_label in PUBLISHER_LABELS:
                                                owner_labels.add(direct_owner_label)
                                            owner_labels.update(field_labels.get(owner_field_index, set()))
                                    if QUEUE_PAIR_LABELS <= owner_labels:
                                        site_field_owner_model_labels["QUEUE_PAIR_MODEL"] += 1
                                    for owner_label in owner_labels:
                                        site_field_owner_model_labels[owner_label] += 1
                        if owner != target[0]:
                            external_callsite_summaries[model].append({
                                "caller_role": role,
                                "caller_formal_parameter_type_categories": dict(sorted(caller_param_categories.items())),
                                "caller_formal_parameter_model_label_categories": dict(sorted(caller_model_label_categories.items())),
                                "constructor_argument_formal_type_categories": dict(sorted(site_formal_types.items())),
                                "constructor_argument_origin_categories": dict(sorted(site_origin_counts.items())),
                                "constructor_argument_field_owner_categories": dict(sorted(site_field_owner_categories.items())),
                                "constructor_argument_field_owner_model_label_categories": dict(sorted(site_field_owner_model_labels.items())),
                                "constructor_argument_publisher_field_label_categories": dict(sorted(site_field_labels.items())),
                                "constructor_argument_method_return_label_categories": dict(sorted(site_method_labels.items())),
                            })
                    continue
                if op in BRANCHES or op in EXITS:
                    origins.clear()
                    continue
                if op in (0x01, 0x02, 0x03, 0x04, 0x05, 0x06, 0x07, 0x08, 0x09):
                    dest = destination_register(op, words)
                    source = move_source_register(op, words)
                    if dest is not None:
                        origins[dest] = origins.get(source, ("MOVE_FROM_UNKNOWN",))
                    continue
                if op in (0x0a, 0x0b, 0x0c):
                    dest = destination_register(op, words)
                    previous = instructions[index - 1] if index > 0 else None
                    if dest is not None and previous and previous[1] in audit.INVOKES:
                        result_method = dex.method(previous[2][1])
                        label = method_label(result_method[1])
                        origins[dest] = (
                            "METHOD_RETURN",
                            type_category(return_descriptor(result_method[2])),
                            label,
                        )
                    elif dest is not None:
                        origins[dest] = ("METHOD_RESULT_UNKNOWN",)
                    continue
                if 0x52 <= op <= 0x58 or 0x60 <= op <= 0x66:
                    dest = destination_register(op, words)
                    field = audit.field_id(dex, words[1])
                    labels = set(field_labels.get(words[1], set()))
                    direct_name = normalize_label(field[1])
                    if direct_name in PUBLISHER_LABELS:
                        labels.add(direct_name)
                    origins[dest] = (
                        "FIELD_READ",
                        type_category(field[2]),
                        tuple(sorted(labels)),
                        type_category(field[0]),
                        field[0],
                    )
                    continue
                if op in (0x1a, 0x1b):
                    dest = destination_register(op, words)
                    string_index = words[1] if op == 0x1a else words[1] | (words[2] << 16)
                    label = normalize_label(dex.string(string_index))
                    origins[dest] = ("STRING_CONSTANT", label if label in PUBLISHER_LABELS else "")
                    continue
                if 0x12 <= op <= 0x19:
                    dest = destination_register(op, words)
                    origins[dest] = ("NUMERIC_CONSTANT",)
                    continue
                dest = destination_register(op, words)
                if dest is not None:
                    origins[dest] = ("OTHER_WRITE", op)

    summary = {
        "signed_dex_count": len(dexes),
        "scanned_yandex_or_known_source_role_method_count": method_count,
        "exact_track_constructor_callsite_count": totals["track"]["callsite_count"],
        "exact_album_constructor_callsite_count": totals["album"]["callsite_count"],
        "track_constructor_caller_method_count": len(caller_methods["track"]),
        "album_constructor_caller_method_count": len(caller_methods["album"]),
        "track_constructor_source_role_callsite_categories": dict(sorted(role_counts["track"].items())),
        "album_constructor_source_role_callsite_categories": dict(sorted(role_counts["album"].items())),
        "track_constructor_argument_formal_type_categories": dict(sorted(formal_type_counts["track"].items())),
        "album_constructor_argument_formal_type_categories": dict(sorted(formal_type_counts["album"].items())),
        "track_constructor_argument_origin_categories": dict(sorted(origin_category_counts["track"].items())),
        "album_constructor_argument_origin_categories": dict(sorted(origin_category_counts["album"].items())),
        "track_constructor_argument_publisher_field_label_counts": dict(sorted(label_counts["track"].items())),
        "album_constructor_argument_publisher_field_label_counts": dict(sorted(label_counts["album"].items())),
        "track_constructor_argument_field_owner_categories": dict(sorted(source_field_owner_categories["track"].items())),
        "album_constructor_argument_field_owner_categories": dict(sorted(source_field_owner_categories["album"].items())),
        "track_constructor_argument_field_labels_seen": sorted(field_label_seen["track"]),
        "album_constructor_argument_field_labels_seen": sorted(field_label_seen["album"]),
        "external_track_constructor_callsite_summaries": external_callsite_summaries["track"],
        "external_album_constructor_callsite_summaries": external_callsite_summaries["album"],
        "publisher_album_id_semantics_proven": False,
        "publisher_edition_id_semantics_proven": False,
        "publisher_original_duration_semantics_proven": False,
        "same_original_source_setter_generation_proven_by_constructor_audit": False,
        "private_vendor_class_method_field_names_and_values_disclosed": False,
        "verdict": (
            "EXACT_TRACK_ALBUM_CONSTRUCTOR_CALLSITES_FOUND"
            if totals["track"]["callsite_count"] or totals["album"]["callsite_count"]
            else "NO_EXACT_TRACK_ALBUM_CONSTRUCTOR_CALLSITES_IN_SCOPED_METHODS"
        ),
    }
    return summary


def parse_signed_archive(xapk: Path):
    if os.environ.get("GITHUB_ACTIONS") != "true" or os.environ.get(
            "GITHUB_REPOSITORY") != "manufact-test/nomusic":
        raise RuntimeError("TRACK_ALBUM_CONSTRUCTOR_PRIVATE_CI_ONLY")
    if not xapk.is_file() or xapk.stat().st_size != trusted.PINNED_XAPK_BYTES:
        raise ValueError("TRACK_ALBUM_CONSTRUCTOR_PINNED_XAPK_SIZE")
    if trusted.sha256_file(xapk) != trusted.PINNED_XAPK_SHA256:
        raise ValueError("TRACK_ALBUM_CONSTRUCTOR_PINNED_XAPK_HASH")
    with tempfile.TemporaryDirectory(prefix="celikom-track-album-constructors-") as tmp:
        splits = audit.unbundle_candidate(xapk, Path(tmp))
        if len(splits) != 16:
            raise ValueError("TRACK_ALBUM_CONSTRUCTOR_SIGNED_16_SPLITS_REQUIRED")
        verified = audit.verify_split_set(splits)
        if verified.get("verified_issuer_signed_splits") != 16:
            raise ValueError("TRACK_ALBUM_CONSTRUCTOR_PUBLISHER_SIGNATURE_REQUIRED")
        bases = []
        dexes = []
        for apk in splits:
            metadata = trusted.package_metadata(apk)
            if (metadata.get("name") != trusted.EXPECTED_PACKAGE
                    or metadata.get("versionCode") != trusted.EXPECTED_VERSION_CODE):
                raise ValueError("TRACK_ALBUM_CONSTRUCTOR_SIGNED_PACKAGE_VERSION")
            if not metadata.get("split"):
                bases.append(apk)
            with zipfile.ZipFile(apk) as archive:
                for member in archive.infolist():
                    if not member.filename.endswith(".dex") or not member.filename.startswith("classes"):
                        continue
                    if member.file_size > audit.DEX_MAX:
                        raise ValueError("TRACK_ALBUM_CONSTRUCTOR_DEX_SIZE_LIMIT")
                    dexes.append(audit.Dex(archive.read(member.filename)))
        if len(bases) != 1 or trusted.sha256_file(bases[0]) != trusted.PINNED_BASE_APK_SHA256:
            raise ValueError("TRACK_ALBUM_CONSTRUCTOR_SIGNED_BASE_REQUIRED")
        if len(dexes) != 6:
            raise ValueError("TRACK_ALBUM_CONSTRUCTOR_EXACT_SIX_DEX_REQUIRED")
        return inspect_dexes(dexes)


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--xapk", required=True, type=Path)
    args = parser.parse_args()
    summary = parse_signed_archive(args.xapk)
    print("A1_SIGNED_TRACK_ALBUM_CONSTRUCTOR_SOURCE=" + json.dumps(summary, sort_keys=True))
    if os.environ.get("GITHUB_STEP_SUMMARY"):
        with open(os.environ["GITHUB_STEP_SUMMARY"], "a", encoding="utf-8") as output:
            output.write("\n### Exact signed #120 Track/Album constructor source\n\n")
            for key, value in summary.items():
                if isinstance(value, (str, int, bool)):
                    output.write(f"| {key} | {value} |\n")
            output.write("\nThis is a bounded direct-callsite audit only; it does not mint a publisher receipt.\n")


if __name__ == "__main__":
    main()
