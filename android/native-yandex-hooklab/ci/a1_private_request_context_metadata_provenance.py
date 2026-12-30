#!/usr/bin/env python3
"""Bounded private signed #120 audit of the exact source-request context.

Scope is only qX8$d as passed to download2.o.for(owner, queueContext, tCa,
format, policy, context). This is not a general DEX census. No raw vendor
member names, values, URLs, media or signed package data are exported.
"""
from __future__ import annotations

import json
import os
import re
import tempfile
import zipfile
from pathlib import Path

import lft2_class_inspection as trusted
import a1_private_album_semantic_accessor_candidates as semantics

audit = trusted.audit
REQUEST_CONTEXT = "LqX8$d;"
REQUEST_BUILDER = "Lcom/yandex/music/shared/player/download2/o;"
REQUEST_PARAMETER_TYPES = (
    REQUEST_BUILDER, REQUEST_CONTEXT, "LtCa;", "Lf6a;", "Ln26;", "LOe2;"
)
TRACK = "Lru/yandex/music/data/audio/o;"
ALBUM = "Lru/yandex/music/data/audio/Album;"
BUNDLE_TYPES = {"Landroid/os/Bundle;", "Landroid/os/PersistableBundle;"}

DURATION_LABELS = {
    "duration": "duration", "durationMs": "duration_ms",
    "durationMillis": "duration_ms", "length": "duration",
    "lengthMs": "duration_ms", "durationSeconds": "duration_seconds",
}
DURATION_FIELD_LABELS = {
    "duration": "duration", "durationms": "duration_ms",
    "durationmillis": "duration_ms", "length": "duration",
    "lengthms": "duration_ms", "durationseconds": "duration_seconds",
}
DURATION_FIELD_NAMES = set(DURATION_FIELD_LABELS)
SEMANTIC_FIELD_LABELS = {
    "id": "id", "albumid": "album_id", "editionid": "edition_id",
    "trackid": "track_id", "generation": "generation",
    **DURATION_FIELD_LABELS,
}
SEMANTIC_GETTER_NAMES = {
    "getid", "getalbumid", "geteditionid", "gettrackid", "getgeneration",
    "getduration", "getdurationms", "getdurationmillis", "getlength",
    "getlengthms", "getdurationseconds",
}


def normalize(value: str) -> str:
    return re.sub(r"[_-]", "", value.lower())


def semantic_field_label(name: str):
    return SEMANTIC_FIELD_LABELS.get(normalize(name))


def descriptor_category(desc: str) -> str:
    if desc == "Ljava/lang/String;":
        return "string"
    if desc in ("J", "I", "D", "F", "Ljava/lang/Long;",
                "Ljava/lang/Integer;", "Ljava/lang/Double;",
                "Ljava/lang/Float;"):
        return "numeric"
    if desc == ALBUM:
        return "album_model"
    if desc == TRACK:
        return "track_model"
    if desc in BUNDLE_TYPES:
        return "bundle"
    if "MediaMetadata;" in desc:
        return "media_metadata"
    if "MediaItem" in desc:
        return "media_item"
    if desc.startswith("L") and desc.endswith(";"):
        return "object"
    return "other"


def is_exact_builder_signature(owner: str, name: str, proto: str) -> bool:
    try:
        params = tuple(audit.parse_types(proto))
    except Exception:
        return False
    return (owner == REQUEST_BUILDER and name == "for"
            and params == REQUEST_PARAMETER_TYPES)


def return_type(proto: str) -> str:
    return proto[proto.rfind(")") + 1:]


def bump(dst, key):
    dst[key] = dst.get(key, 0) + 1


def immediate_const_string(dex, instructions, call_index, key_register):
    if call_index <= 0:
        return None
    _pc, op, words = instructions[call_index - 1]
    if op == 0x1a:
        dest, string_index = (words[0] >> 8) & 0xff, words[1]
    elif op == 0x1b:
        dest = (words[0] >> 8) & 0xff
        string_index = words[1] | (words[2] << 16)
    else:
        return None
    return dex.string(string_index) if dest == key_register else None


def semantic_bundle_key(key):
    normalized = normalize(key)
    if normalized == "albumid":
        return "album_id"
    if normalized == "editionid":
        return "edition_id"
    if normalized in DURATION_FIELD_NAMES:
        return "duration"
    if normalized == "trackid":
        return "track_id"
    return None


def inspect_bundle_calls(dex, code_off):
    counts = {
        "album_id_read": 0, "album_id_write": 0,
        "edition_id_read": 0, "edition_id_write": 0,
        "duration_read": 0, "duration_write": 0,
        "track_id_read": 0, "track_id_write": 0,
    }
    instructions = list(audit.instructions(dex, code_off))
    for index, (_pc, op, words) in enumerate(instructions):
        if not (0x6e <= op <= 0x72 or 0x74 <= op <= 0x78):
            continue
        callee = dex.method(words[1])
        if callee[0] not in BUNDLE_TYPES:
            continue
        args = audit.invoke_registers(op, words)
        if len(args) < 2:
            continue
        key = immediate_const_string(dex, instructions, index, args[1])
        label = semantic_bundle_key(key) if key is not None else None
        if label is None:
            continue
        operation = ("write" if callee[1].startswith("put")
                     else "read" if callee[1].startswith("get") else None)
        if operation:
            bump(counts, label + "_" + operation)
    return counts


def inspect(splits):
    old_semantic = semantics.SEMANTIC_LABELS
    old_fields = semantics.FIELD_LABELS
    old_types = semantics.ID_TYPES
    semantics.SEMANTIC_LABELS = {**old_semantic, **DURATION_LABELS}
    semantics.FIELD_LABELS = {**old_fields, **DURATION_FIELD_LABELS}
    semantics.ID_TYPES = old_types | {"D", "F", "Ljava/lang/Double;",
                                       "Ljava/lang/Float;"}
    try:
        context_defs, builder_methods = [], []
        for dex in splits:
            for class_index in range(dex.class_count):
                base = dex.class_offset + class_index * 32
                if dex.descriptor(dex.u32(base)) == REQUEST_CONTEXT:
                    fields = audit.declared_fields_for_owner(dex, REQUEST_CONTEXT)
                    if len(fields) > 256:
                        raise ValueError("REQUEST_CONTEXT_FIELD_BOUND")
                    shape = tuple(sorted((name, typ)
                        for _owner, name, typ in fields))
                    context_defs.append((dex, shape))
            for method, flags, code_off in audit.method_definitions_with_flags(dex):
                if is_exact_builder_signature(method[0], method[1], method[2]):
                    builder_methods.append((dex, method, flags, code_off))

        if not context_defs:
            raise ValueError("SIGNED_REQUEST_CONTEXT_CLASS_MISSING")
        if len({shape for _dex, shape in context_defs}) != 1:
            raise ValueError("SIGNED_REQUEST_CONTEXT_DUPLICATE_SHAPE_DRIFT")
        if len(context_defs) != 1:
            raise ValueError("SIGNED_REQUEST_CONTEXT_DEFINITION_COUNT")
        if len(builder_methods) != 1:
            raise ValueError("SIGNED_REQUEST_BUILDER_EXACT_METHOD_COUNT")

        context_dex, shape = context_defs[0]
        builder_dex, _builder_method, _flags, builder_code = builder_methods[0]
        if not builder_code:
            raise ValueError("SIGNED_REQUEST_BUILDER_BODY_MISSING")

        field_types, named_fields = {}, 0
        for name, typ in shape:
            bump(field_types, descriptor_category(typ))
            named_fields += int(semantic_field_label(name) is not None)

        annotations = semantics.signed_model_field_semantic_annotations(
            context_dex, REQUEST_CONTEXT)
        annotation_counts = {}
        for row in annotations:
            bump(annotation_counts, row["label"])

        direct_getters = {}
        named_getters = 0
        context_method_count = 0
        string_numeric_returns = 0
        track_album_signatures = 0
        for dex in splits:
            for method, _flags, code_off in audit.method_definitions_with_flags(dex):
                owner, name, proto = method
                if owner != REQUEST_CONTEXT:
                    continue
                context_method_count += 1
                params, result = tuple(audit.parse_types(proto)), return_type(proto)
                if result in ("Ljava/lang/String;", "J", "I", "D", "F",
                              "Ljava/lang/Long;", "Ljava/lang/Integer;",
                              "Ljava/lang/Double;", "Ljava/lang/Float;"):
                    string_numeric_returns += 1
                if TRACK in params or ALBUM in params or result in (TRACK, ALBUM):
                    track_album_signatures += 1
                if not params and code_off:
                    named_getters += int(normalize(name) in SEMANTIC_GETTER_NAMES)
                    candidate = semantics.direct_getter_field(
                        dex, code_off, owner, result)
                    if candidate is not None:
                        label, _field_type = candidate
                        if label in SEMANTIC_FIELD_LABELS.values():
                            bump(direct_getters, str(label))

        builder_field_access, builder_method_returns = {}, {}
        builder_named_field_access = 0
        builder_context_calls = builder_context_track_album_calls = 0
        builder_track_album_callees = 0
        for _pc, op, words in audit.instructions(builder_dex, builder_code):
            if 0x52 <= op <= 0x5f:
                field_owner, field_name, field_type = audit.field_id(
                    builder_dex, words[1])
                if field_owner == REQUEST_CONTEXT:
                    action = "read" if op <= 0x58 else "write"
                    bump(builder_field_access,
                         action + "_" + descriptor_category(field_type))
                    builder_named_field_access += int(
                        semantic_field_label(field_name) is not None)
            if 0x6e <= op <= 0x72 or 0x74 <= op <= 0x78:
                callee = builder_dex.method(words[1])
                params = tuple(audit.parse_types(callee[2]))
                result = return_type(callee[2])
                if callee[0] == REQUEST_CONTEXT:
                    builder_context_calls += 1
                    bump(builder_method_returns, descriptor_category(result))
                    if TRACK in params or ALBUM in params or result in (TRACK, ALBUM):
                        builder_context_track_album_calls += 1
                if callee[0] in (TRACK, ALBUM):
                    builder_track_album_callees += 1

        bundle_calls = {
            "album_id_read": 0, "album_id_write": 0,
            "edition_id_read": 0, "edition_id_write": 0,
            "duration_read": 0, "duration_write": 0,
            "track_id_read": 0, "track_id_write": 0,
        }
        for dex in splits:
            for method, _flags, code_off in audit.method_definitions_with_flags(dex):
                if method[0] == REQUEST_CONTEXT and code_off:
                    for key, value in inspect_bundle_calls(dex, code_off).items():
                        bundle_calls[key] += value
        for key, value in inspect_bundle_calls(builder_dex, builder_code).items():
            bundle_calls[key] += value

        semantic_candidate = bool(
            annotation_counts or named_fields or named_getters or direct_getters
            or builder_named_field_access or any(bundle_calls.values())
        )
        return {
            "request_context_definition_count": len(context_defs),
            "exact_request_builder_method_count": len(builder_methods),
            "request_context_field_count": len(shape),
            "request_context_field_type_categories": dict(sorted(field_types.items())),
            "request_context_signed_semantic_annotations": dict(sorted(annotation_counts.items())),
            "request_context_named_semantic_field_candidate_count": named_fields,
            "request_context_named_semantic_getter_candidate_count": named_getters,
            "request_context_direct_getter_candidates": dict(sorted(direct_getters.items())),
            "request_context_method_count": context_method_count,
            "request_context_string_or_numeric_return_method_count": string_numeric_returns,
            "request_context_track_album_typed_signature_method_count": track_album_signatures,
            "builder_direct_request_context_field_access_categories": dict(sorted(builder_field_access.items())),
            "builder_direct_request_context_named_semantic_field_access_count": builder_named_field_access,
            "builder_direct_request_context_method_call_count": builder_context_calls,
            "builder_direct_request_context_method_return_categories": dict(sorted(builder_method_returns.items())),
            "builder_direct_request_context_track_album_method_call_count": builder_context_track_album_calls,
            "builder_direct_track_album_model_callee_count": builder_track_album_callees,
            "request_context_bundle_semantic_key_calls": bundle_calls,
            "raw_vendor_names_values_urls_or_media_exported": False,
            "verdict": (
                "REQUEST_CONTEXT_SEMANTIC_CANDIDATE_REQUIRES_EXACT_SOURCE_JOIN"
                if semantic_candidate
                else "NO_EXPLICIT_SEMANTIC_PRODUCER_IN_EXACT_REQUEST_CONTEXT"
            ),
        }
    finally:
        semantics.SEMANTIC_LABELS = old_semantic
        semantics.FIELD_LABELS = old_fields
        semantics.ID_TYPES = old_types


def run(xapk: Path):
    if os.environ.get("GITHUB_ACTIONS") != "true" or os.environ.get(
            "GITHUB_REPOSITORY") != "manufact-test/nomusic":
        raise RuntimeError("REQUEST_CONTEXT_AUDIT_PRIVATE_CI_ONLY")
    if xapk.stat().st_size != trusted.PINNED_XAPK_BYTES or trusted.sha256_file(
            xapk) != trusted.PINNED_XAPK_SHA256:
        raise ValueError("REQUEST_CONTEXT_EXACT_SIGNED_ARCHIVE_REQUIRED")
    with tempfile.TemporaryDirectory(prefix="celikom-a1-request-context-") as tmp:
        apks = audit.unbundle_candidate(xapk, Path(tmp))
        if len(apks) != 16 or audit.verify_split_set(apks).get(
                "verified_issuer_signed_splits") != 16:
            raise ValueError("REQUEST_CONTEXT_SIGNED_16_SPLITS_REQUIRED")
        bases = [a for a in apks if not trusted.package_metadata(a).get("split")]
        if len(bases) != 1 or trusted.sha256_file(
                bases[0]) != trusted.PINNED_BASE_APK_SHA256:
            raise ValueError("REQUEST_CONTEXT_SIGNED_BASE_DRIFT")
        dexes = []
        for apk in apks:
            with zipfile.ZipFile(apk) as archive:
                for member in archive.infolist():
                    if re.fullmatch(r"classes[0-9]*\.dex", member.filename):
                        dexes.append(audit.Dex(archive.read(member.filename)))
        return inspect(dexes)


def main():
    import argparse
    parser = argparse.ArgumentParser()
    parser.add_argument("--xapk", type=Path, required=True)
    args = parser.parse_args()
    print("A1_SIGNED_REQUEST_CONTEXT_METADATA=" + json.dumps(
        run(args.xapk), sort_keys=True, separators=(",", ":")))


if __name__ == "__main__":
    main()
