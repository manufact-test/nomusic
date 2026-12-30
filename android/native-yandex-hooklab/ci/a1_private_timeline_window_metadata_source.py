#!/usr/bin/env python3
"""Bounded private signed #120 audit of the exact current Timeline Window.

Scope: the exact Tva$d Window class, its direct superclass, the exact
Tva.final(int, Tva$d, long) window-population method, methods on Tva$d that
the population method directly invokes, and one-hop object types not already
audited as Of6/Track/Album/MediaMetadata. No general DEX sweep and no raw
publisher field names, values, IDs, URLs, media or APK bytes are exported.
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
WINDOW = "LTva$d;"
TIMELINE = "LTva;"
WINDOW_POPULATOR = (TIMELINE, "final", "(ILTva$d;J)LTva$d;")
TRACK = "Lru/yandex/music/data/audio/o;"
ALBUM = "Lru/yandex/music/data/audio/Album;"
PREVIOUSLY_AUDITED = {
    "LOf6;", TRACK, ALBUM,
}
MAX_WINDOW_FIELDS = 128
MAX_ONE_HOP_TYPES = 24
MAX_POPULATOR_HELPERS = 32
DURATION_FIELD_LABELS = {
    "duration": "duration",
    "durationms": "duration_ms",
    "durationmillis": "duration_ms",
    "durationus": "duration_us",
    "durationseconds": "duration_seconds",
    "length": "duration",
    "lengthms": "duration_ms",
    "lengthus": "duration_us",
}
DURATION_ANNOTATION_LABELS = {
    "duration": "duration",
    "durationMs": "duration_ms",
    "duration_ms": "duration_ms",
    "durationMillis": "duration_ms",
    "durationUs": "duration_us",
    "duration_us": "duration_us",
    "durationSeconds": "duration_seconds",
    "duration_seconds": "duration_seconds",
    "length": "duration",
    "lengthMs": "duration_ms",
    "length_ms": "duration_ms",
}
SEMANTIC_GETTER_LABELS = {
    "getAlbumId": "album_id",
    "getEditionId": "edition_id",
    "getTrackId": "track_id",
    "getDuration": "duration",
    "getDurationMs": "duration_ms",
    "getDurationMillis": "duration_ms",
    "getDurationUs": "duration_us",
    "getDurationSeconds": "duration_seconds",
    "getLength": "duration",
    "getLengthMs": "duration_ms",
    "getLengthUs": "duration_us",
}
DURATION_TYPES = {
    "J", "I", "D", "F", "Ljava/lang/Long;",
    "Ljava/lang/Integer;", "Ljava/lang/Double;", "Ljava/lang/Float;",
}


def normalized(value: str) -> str:
    return re.sub(r"[_-]", "", value.lower())


def semantic_field_label(name: str):
    key = normalized(name)
    if key in ("albumid",):
        return "album_id"
    if key in ("editionid", "versionid"):
        return "edition_id"
    if key in ("trackid",):
        return "track_id"
    return DURATION_FIELD_LABELS.get(key)


def semantic_bundle_key(key: str):
    return semantic_field_label(key)


def semantic_getter_return_type_allowed(desc: str) -> bool:
    # IDs may be publisher String values; duration fields may be numeric.
    # Do not silently drop String AlbumId/EditionId/TrackId getters.
    return desc in (semantics.ID_TYPES | DURATION_TYPES)


def field_category(desc: str) -> str:
    if desc == "Ljava/lang/String;":
        return "string"
    if desc in DURATION_TYPES:
        return "numeric"
    if desc == "Landroid/os/Bundle;":
        return "bundle"
    if "MediaMetadata;" in desc:
        return "media_metadata"
    if desc == "LOf6;":
        return "media_item"
    if desc == TRACK:
        return "track_model"
    if desc == ALBUM:
        return "album_model"
    if desc.startswith("["):
        return "array"
    if desc.startswith("L"):
        return "object"
    return "primitive"


def bump(dst, key):
    dst[key] = dst.get(key, 0) + 1


def class_superclass(dex, owner):
    found = []
    for class_index in range(dex.class_count):
        base = dex.class_offset + class_index * 32
        if dex.descriptor(dex.u32(base)) != owner:
            continue
        index = dex.u32(base + 8)
        found.append(None if index == 0xFFFFFFFF else dex.descriptor(index))
    if len(found) > 1:
        raise ValueError("TIMELINE_WINDOW_DUPLICATE_CLASS")
    return found[0] if found else None


def all_method_definitions_with_flags(dex):
    """Include abstract declarations for the one exact Timeline contract."""
    for class_index in range(dex.class_count):
        base = dex.class_offset + class_index * 32
        owner = dex.descriptor(dex.u32(base))
        data_off = dex.u32(base + 24)
        if not data_off:
            continue
        static_fields, pos = audit.uleb(dex, data_off)
        instance_fields, pos = audit.uleb(dex, pos)
        direct_methods, pos = audit.uleb(dex, pos)
        virtual_methods, pos = audit.uleb(dex, pos)
        if max(static_fields, instance_fields, direct_methods, virtual_methods) > 100000:
            raise ValueError("TIMELINE_WINDOW_CLASS_DATA_BOUND")
        for count in (static_fields, instance_fields):
            previous = 0
            for _ in range(count):
                delta, pos = audit.uleb(dex, pos)
                previous += delta
                _, pos = audit.uleb(dex, pos)
        for count in (direct_methods, virtual_methods):
            previous = 0
            for _ in range(count):
                delta, pos = audit.uleb(dex, pos)
                previous += delta
                flags, pos = audit.uleb(dex, pos)
                code_off, pos = audit.uleb(dex, pos)
                method = dex.method(previous)
                if method[0] != owner:
                    raise ValueError("TIMELINE_WINDOW_METHOD_OWNER_DRIFT")
                yield method, flags, code_off


def is_assignable_to(owner, target, relations, seen=None):
    if owner == target:
        return True
    if seen is None:
        seen = set()
    if owner in seen or len(seen) >= 16:
        return False
    seen.add(owner)
    return any(
        is_assignable_to(parent, target, relations, seen)
        for parent in relations.get(owner, ())
    )


def is_exact_window_populator_implementation(method, relations):
    owner, name, signature = method
    return (
        name == WINDOW_POPULATOR[1]
        and signature == WINDOW_POPULATOR[2]
        and is_assignable_to(owner, TIMELINE, relations)
    )


def immediate_const_string(dex, instructions, call_index, key_register):
    if call_index <= 0:
        return None
    _pc, op, words = instructions[call_index - 1]
    if op == 0x1A:
        dest, string_index = (words[0] >> 8) & 0xFF, words[1]
    elif op == 0x1B:
        dest = (words[0] >> 8) & 0xFF
        string_index = words[1] | (words[2] << 16)
    else:
        return None
    return dex.string(string_index) if dest == key_register else None


def inspect_bundle_key_calls(dexes, owners):
    counts = {
        "album_id_write": 0, "album_id_read": 0,
        "edition_id_write": 0, "edition_id_read": 0,
        "duration_write": 0, "duration_read": 0,
        "track_id_write": 0, "track_id_read": 0,
    }
    for dex in dexes:
        for method, _flags, code_off in audit.method_definitions_with_flags(dex):
            if method[0] not in owners or not code_off:
                continue
            ins = list(audit.instructions(dex, code_off))
            for index, (_pc, op, words) in enumerate(ins):
                if not (0x6E <= op <= 0x72 or 0x74 <= op <= 0x78):
                    continue
                callee = dex.method(words[1])
                if callee[0] not in (
                    "Landroid/os/Bundle;", "Landroid/os/PersistableBundle;"
                ):
                    continue
                args = audit.invoke_registers(op, words)
                if len(args) < 2:
                    continue
                key = immediate_const_string(dex, ins, index, args[1])
                if key is None:
                    continue
                label = semantic_bundle_key(key)
                if label is None:
                    continue
                operation = "write" if callee[1].startswith("put") else (
                    "read" if callee[1].startswith("get") else None
                )
                if operation:
                    bump(counts, label + "_" + operation)
    return counts


def inspect(splits):
    old_semantic = semantics.SEMANTIC_LABELS
    old_fields = semantics.FIELD_LABELS
    old_getters = semantics.GETTER_LABELS
    old_types = semantics.ID_TYPES
    semantics.SEMANTIC_LABELS = {**old_semantic, **DURATION_ANNOTATION_LABELS}
    semantics.FIELD_LABELS = {**old_fields, **DURATION_FIELD_LABELS}
    semantics.GETTER_LABELS = {**old_getters, **SEMANTIC_GETTER_LABELS}
    semantics.ID_TYPES = old_types | DURATION_TYPES
    try:
        dexes = []
        window_defs = []
        relations = {}
        for apk in splits:
            with zipfile.ZipFile(apk) as archive:
                for member in archive.infolist():
                    if not re.fullmatch(r"classes[0-9]*\.dex", member.filename):
                        continue
                    if member.file_size > audit.DEX_MAX:
                        raise ValueError("TIMELINE_WINDOW_DEX_LIMIT")
                    dex = audit.Dex(archive.read(member.filename))
                    dexes.append(dex)
                    relations.update(semantics.class_relations_for_dex(dex))
                    if class_superclass(dex, WINDOW) is not None or any(
                        dex.descriptor(dex.u32(dex.class_offset + i * 32)) == WINDOW
                        for i in range(dex.class_count)
                    ):
                        window_defs.append((dex, class_superclass(dex, WINDOW)))

        if len(dexes) != 6:
            raise ValueError("TIMELINE_WINDOW_SIGNED_DEX_COUNT_DRIFT")
        if len(window_defs) != 1:
            raise ValueError("TIMELINE_WINDOW_CLASS_DEFINITION_COUNT_" + str(len(window_defs)))

        populator_declarations = []
        populator_implementations = []
        for dex in dexes:
            for method, flags, code_off in all_method_definitions_with_flags(dex):
                if method == WINDOW_POPULATOR:
                    populator_declarations.append((dex, method, flags, code_off))
                if (method[1] == WINDOW_POPULATOR[1]
                        and method[2] == WINDOW_POPULATOR[2]
                        and code_off and is_exact_window_populator_implementation(
                            method, relations)):
                    populator_implementations.append((dex, method, flags, code_off))
        if len(populator_declarations) != 1:
            raise ValueError(
                "TIMELINE_WINDOW_POPULATOR_DECLARATION_COUNT_"
                + str(len(populator_declarations))
            )
        if not populator_implementations:
            raise ValueError("TIMELINE_WINDOW_NO_CONCRETE_POPULATOR_IMPLEMENTATION")
        if len(populator_implementations) > 16:
            raise ValueError("TIMELINE_WINDOW_POPULATOR_IMPLEMENTATION_BOUND")

        window_dex, superclass = window_defs[0]
        if superclass == "Ljava/lang/Object;":
            superclass = None
        window_fields = audit.declared_fields_for_owner(window_dex, WINDOW)
        if len(window_fields) > MAX_WINDOW_FIELDS:
            raise ValueError("TIMELINE_WINDOW_FIELD_BOUND")
        if any(owner != WINDOW for owner, _name, _typ in window_fields):
            raise ValueError("TIMELINE_WINDOW_FIELD_OWNER_DRIFT")

        one_hop_types = set()
        for _owner, _name, typ in window_fields:
            if typ.startswith("L") and typ not in (
                "Ljava/lang/String;", "Ljava/lang/Object;"
            ) and typ not in PREVIOUSLY_AUDITED:
                if "MediaMetadata;" not in typ:
                    one_hop_types.add(typ)
        if superclass and superclass not in PREVIOUSLY_AUDITED:
            one_hop_types.add(superclass)
        if len(one_hop_types) > MAX_ONE_HOP_TYPES:
            raise ValueError("TIMELINE_WINDOW_ONE_HOP_TYPE_BOUND")

        one_hop_shapes = {}
        for dex in dexes:
            for owner in one_hop_types:
                declared = audit.declared_fields_for_owner(dex, owner)
                if not declared:
                    continue
                if len(declared) > MAX_WINDOW_FIELDS:
                    raise ValueError("TIMELINE_WINDOW_ONE_HOP_FIELD_BOUND")
                shape = tuple(sorted((name, typ) for _field_owner, name, typ in declared))
                if owner in one_hop_shapes and one_hop_shapes[owner] != shape:
                    raise ValueError("TIMELINE_WINDOW_ONE_HOP_DUPLICATE_SHAPE")
                one_hop_shapes[owner] = shape

        inspected_owners = {WINDOW} | set(one_hop_shapes)
        if superclass and superclass in one_hop_shapes:
            inspected_owners.add(superclass)

        window_types = {}
        named_identity_fields = 0
        for _owner, name, typ in window_fields:
            bump(window_types, field_category(typ))
            if semantic_field_label(name):
                named_identity_fields += 1
        one_hop_types_count = {}
        for shape in one_hop_shapes.values():
            for name, typ in shape:
                bump(one_hop_types_count, field_category(typ))
                if semantic_field_label(name):
                    named_identity_fields += 1

        annotations = []
        for owner in inspected_owners:
            for dex in dexes:
                if audit.declared_fields_for_owner(dex, owner):
                    annotations.extend(
                        semantics.signed_model_field_semantic_annotations(dex, owner)
                    )
                    break

        getter_candidates = {}
        for dex in dexes:
            for method, _flags, code_off in audit.method_definitions_with_flags(dex):
                owner, name, proto = method
                if owner not in inspected_owners or not proto.startswith("()") or not code_off:
                    continue
                label = SEMANTIC_GETTER_LABELS.get(name)
                if label is None:
                    continue
                result_type = proto[2:]
                if not semantic_getter_return_type_allowed(result_type):
                    continue
                direct = semantics.direct_getter_field(dex, code_off, owner, result_type)
                if direct is not None:
                    bump(getter_candidates, label)

        bundle_calls = inspect_bundle_key_calls(dexes, inspected_owners)

        write_categories = {}
        write_semantics = {}
        direct_model_calls = {"track_model": 0, "album_model": 0}
        window_helper_methods = set()
        write_owners = {WINDOW, superclass} | set(one_hop_shapes)
        for populator_dex, _method, _flags, populator_off in populator_implementations:
            for _pc, opcode, words in audit.instructions(populator_dex, populator_off):
                if 0x59 <= opcode <= 0x5F:
                    field_owner, field_name, field_type = audit.field_id(
                        populator_dex, words[1]
                    )
                    if field_owner in write_owners:
                        bump(write_categories, field_category(field_type))
                        label = semantic_field_label(field_name)
                        if label:
                            bump(write_semantics, label)
                if opcode in audit.INVOKES:
                    callee = populator_dex.method(words[1])
                    if callee[0] in (WINDOW, superclass):
                        window_helper_methods.add(callee)
                    if callee[0] == TRACK:
                        direct_model_calls["track_model"] += 1
                    elif callee[0] == ALBUM:
                        direct_model_calls["album_model"] += 1
                    if len(window_helper_methods) > MAX_POPULATOR_HELPERS:
                        raise ValueError("TIMELINE_WINDOW_POPULATOR_HELPER_BOUND")

        helper_write_categories = {}
        helper_model_calls = {"track_model": 0, "album_model": 0}
        for helper in window_helper_methods:
            helper_definitions = []
            for dex in dexes:
                for method, flags, code_off in audit.method_definitions_with_flags(dex):
                    if method == helper and code_off:
                        helper_definitions.append((dex, flags, code_off))
            if len(helper_definitions) != 1:
                continue
            dex, _flags, code_off = helper_definitions[0]
            for _pc, opcode, words in audit.instructions(dex, code_off):
                if 0x59 <= opcode <= 0x5F:
                    field_owner, _field_name, field_type = audit.field_id(dex, words[1])
                    if field_owner in write_owners:
                        bump(helper_write_categories, field_category(field_type))
                elif opcode in audit.INVOKES:
                    callee = dex.method(words[1])
                    if callee[0] == TRACK:
                        helper_model_calls["track_model"] += 1
                    elif callee[0] == ALBUM:
                        helper_model_calls["album_model"] += 1

        annotation_labels = sorted({row["label"] for row in annotations})
        explicit_identity = any(
            label in ("albumid", "editionid", "trackid", "duration",
                      "duration_ms", "duration_us", "duration_seconds")
            for label in annotation_labels
        )
        explicit_bundle = any(bundle_calls.values())
        explicit_getter = bool(getter_candidates)
        explicit_named = named_identity_fields > 0
        typed_model_edge = (
            window_types.get("track_model", 0)
            + window_types.get("album_model", 0)
            + one_hop_types_count.get("track_model", 0)
            + one_hop_types_count.get("album_model", 0)
            + direct_model_calls["track_model"]
            + direct_model_calls["album_model"]
            + helper_model_calls["track_model"]
            + helper_model_calls["album_model"]
        ) > 0

        return {
            "timeline_window_definition_count": len(window_defs),
            "timeline_window_field_count": len(window_fields),
            "timeline_window_field_type_categories": dict(sorted(window_types.items())),
            "timeline_window_superclass_present": superclass is not None,
            "timeline_window_one_hop_type_count": len(one_hop_types),
            "timeline_window_one_hop_defined_type_count": len(one_hop_shapes),
            "timeline_window_one_hop_field_type_categories": dict(
                sorted(one_hop_types_count.items())
            ),
            "timeline_window_signed_semantic_annotations": {
                label: sum(1 for row in annotations if row["label"] == label)
                for label in annotation_labels
            },
            "timeline_window_named_identity_field_candidate_count": named_identity_fields,
            "timeline_window_explicit_getter_candidates": dict(sorted(getter_candidates.items())),
            "timeline_window_bundle_semantic_key_calls": bundle_calls,
            "exact_window_populator_declaration_count": len(populator_declarations),
            "exact_window_populator_concrete_implementation_count": len(populator_implementations),
            "exact_window_populator_direct_field_write_categories": dict(
                sorted(write_categories.items())
            ),
            "exact_window_populator_direct_field_write_semantics": dict(
                sorted(write_semantics.items())
            ),
            "exact_window_populator_helper_write_categories": dict(
                sorted(helper_write_categories.items())
            ),
            "exact_window_populator_track_album_method_calls": direct_model_calls,
            "exact_window_populator_helper_track_album_method_calls": helper_model_calls,
            "timeline_window_typed_track_album_edge_candidate": typed_model_edge,
            "raw_vendor_names_values_ids_urls_or_media_exported": False,
            "verdict": (
                "TIMELINE_WINDOW_METADATA_CANDIDATE_REQUIRES_EXACT_SOURCE_JOIN"
                if explicit_identity or explicit_bundle or explicit_getter or typed_model_edge
                else "NO_EXPLICIT_SEMANTIC_ID_OR_DURATION_IN_EXACT_TIMELINE_WINDOW_PATH"
            ),
        }
    finally:
        semantics.SEMANTIC_LABELS = old_semantic
        semantics.FIELD_LABELS = old_fields
        semantics.GETTER_LABELS = old_getters
        semantics.ID_TYPES = old_types


def run(xapk: Path):
    if os.environ.get("GITHUB_ACTIONS") != "true" or os.environ.get(
        "GITHUB_REPOSITORY"
    ) != "manufact-test/nomusic":
        raise RuntimeError("TIMELINE_WINDOW_AUDIT_PRIVATE_CI_ONLY")
    if xapk.stat().st_size != trusted.PINNED_XAPK_BYTES or trusted.sha256_file(
        xapk
    ) != trusted.PINNED_XAPK_SHA256:
        raise ValueError("TIMELINE_WINDOW_EXACT_SIGNED_ARCHIVE_REQUIRED")
    with tempfile.TemporaryDirectory(prefix="celikom-a1-timeline-window-") as tmp:
        apks = audit.unbundle_candidate(xapk, Path(tmp))
        if len(apks) != 16 or audit.verify_split_set(apks).get(
            "verified_issuer_signed_splits"
        ) != 16:
            raise ValueError("TIMELINE_WINDOW_SIGNED_16_SPLITS_REQUIRED")
        bases = [a for a in apks if not trusted.package_metadata(a).get("split")]
        if len(bases) != 1 or trusted.sha256_file(
            bases[0]
        ) != trusted.PINNED_BASE_APK_SHA256:
            raise ValueError("TIMELINE_WINDOW_SIGNED_BASE_DRIFT")
        return inspect(apks)


def main():
    import argparse
    parser = argparse.ArgumentParser()
    parser.add_argument("--xapk", type=Path, required=True)
    args = parser.parse_args()
    print("A1_PRIVATE_TIMELINE_WINDOW_METADATA=" + json.dumps(
        run(args.xapk), sort_keys=True, separators=(",", ":")
    ))


if __name__ == "__main__":
    main()
