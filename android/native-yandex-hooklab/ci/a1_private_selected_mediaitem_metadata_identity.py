#!/usr/bin/env python3
"""Bounded signed #120 audit: exact selected Of6 MediaItem plus one-hop metadata only.

No general DEX sweep, no raw vendor field/method names, IDs, values or media
are printed. A candidate is not source proof until the live runtime identity
gate joins it to the exact current Child/Timeline item.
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
ITEM = "LOf6;"
MAX_ITEM_FIELDS = 128
MAX_ONE_HOP_TYPES = 32
DURATION_LABELS = {
    "duration": "duration",
    "durationMs": "duration_ms",
    "durationMillis": "duration_ms",
    "length": "duration",
    "lengthMs": "duration_ms",
    "durationSeconds": "duration_seconds",
}
DURATION_FIELD_NAMES = {
    "duration", "durationms", "durationmillis", "length", "lengthms",
    "durationseconds",
}
DURATION_FIELD_LABELS = {
    "duration": "duration", "durationms": "duration_ms",
    "durationmillis": "duration_ms", "length": "duration",
    "lengthms": "duration_ms", "durationseconds": "duration_seconds",
}


def category(desc: str) -> str:
    if desc == "Ljava/lang/String;":
        return "string"
    if desc in ("J", "I", "D", "F", "Ljava/lang/Long;", "Ljava/lang/Integer;"):
        return "numeric"
    if desc == "Landroid/os/Bundle;":
        return "bundle"
    if "MediaMetadata;" in desc:
        return "media_metadata"
    if desc.endswith("/audio/Album;"):
        return "album_model"
    if desc.endswith("/audio/o;"):
        return "track_model"
    if "MediaItem" in desc:
        return "media_item"
    if desc.startswith("L") and desc.endswith(";"):
        return "object"
    return "other"


def bump(dst, key):
    dst[key] = dst.get(key, 0) + 1


def semantic_counts(rows):
    out = {}
    for row in rows:
        bump(out, row["label"])
    return out


def semantic_bundle_key(key):
    normalized = re.sub(r"[_-]", "", key.lower())
    if normalized == "albumid":
        return "album_id"
    if normalized == "editionid":
        return "edition_id"
    if normalized in ("duration", "durationms", "durationmillis",
                      "length", "lengthms", "durationseconds"):
        return "duration"
    if normalized == "trackid":
        return "track_id"
    return None


def immediate_const_string(dex, instructions, call_index, key_register):
    if call_index <= 0:
        return None
    _pc, op, words = instructions[call_index - 1]
    if op == 0x1a:
        dest = (words[0] >> 8) & 0xff
        string_index = words[1]
    elif op == 0x1b:
        dest = (words[0] >> 8) & 0xff
        string_index = words[1] | (words[2] << 16)
    else:
        return None
    if dest != key_register:
        return None
    return dex.string(string_index)


def inspect_bundle_key_calls(dexes, owners):
    counts = {
        "album_id_write": 0, "album_id_read": 0,
        "edition_id_write": 0, "edition_id_read": 0,
        "duration_write": 0, "duration_read": 0,
        "track_id_write": 0, "track_id_read": 0,
    }
    for dex in dexes:
        for method, _flags, code_off in audit.method_definitions_with_flags(dex):
            owner, _name, _proto = method
            if owner not in owners or not code_off:
                continue
            ins = list(audit.instructions(dex, code_off))
            for index, (_pc, op, words) in enumerate(ins):
                if not (0x6e <= op <= 0x72 or 0x74 <= op <= 0x78):
                    continue
                callee = dex.method(words[1])
                if callee[0] not in ("Landroid/os/Bundle;",
                                     "Landroid/os/PersistableBundle;"):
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
                    "read" if callee[1].startswith("get") else None)
                if operation is None:
                    continue
                bump(counts, label + "_" + operation)
    return counts


def inspect(splits):
    old_labels = semantics.SEMANTIC_LABELS
    old_fields = semantics.FIELD_LABELS
    old_types = semantics.ID_TYPES
    semantics.SEMANTIC_LABELS = {**old_labels, **DURATION_LABELS}
    semantics.FIELD_LABELS = {**old_fields, **DURATION_FIELD_LABELS}
    semantics.ID_TYPES = old_types | {"D", "F"}
    try:
        dexes = []
        of6_definitions = []
        one_hop_types = set()
        for apk in splits:
            with zipfile.ZipFile(apk) as archive:
                for member in archive.infolist():
                    if not re.fullmatch(r"classes[0-9]*\.dex", member.filename):
                        continue
                    dex = audit.Dex(archive.read(member.filename))
                    dexes.append(dex)
                    for class_index in range(dex.class_count):
                        base = dex.class_offset + class_index * 32
                        owner = dex.descriptor(dex.u32(base))
                        if owner != ITEM:
                            continue
                        fields = audit.declared_fields_for_owner(dex, ITEM)
                        if len(fields) > MAX_ITEM_FIELDS:
                            raise ValueError("NAV45_OF6_FIELD_BOUND")
                        if any(field_owner != ITEM
                               for field_owner, _name, _type in fields):
                            raise ValueError("NAV45_OF6_FIELD_OWNER_DRIFT")
                        shape = tuple(sorted((name, field_type)
                            for _owner, name, field_type in fields))
                        of6_definitions.append((dex, shape))
        if not of6_definitions:
            raise ValueError("NAV45_EXACT_OF6_CLASS_MISSING")
        unique_of6_shapes = {shape for _dex, shape in of6_definitions}
        if len(unique_of6_shapes) != 1:
            raise ValueError("NAV45_OF6_DUPLICATE_SHAPE_DRIFT")
        of6_fields = [(ITEM, name, field_type)
            for name, field_type in next(iter(unique_of6_shapes))]
        of6_dexes = [dex for dex, _shape in of6_definitions]
        for _owner, _name, field_type in of6_fields:
            if field_type.startswith("L") and field_type not in (
                    "Ljava/lang/String;", "Ljava/lang/Object;"):
                one_hop_types.add(field_type)
        if len(one_hop_types) > MAX_ONE_HOP_TYPES:
            raise ValueError("NAV45_OF6_ONE_HOP_TYPE_BOUND")

        of6_annotation_shapes = []
        for dex in of6_dexes:
            rows = semantics.signed_model_field_semantic_annotations(dex, ITEM)
            of6_annotation_shapes.append(tuple(sorted(
                (row["label"], row["type"], row["annotation_kind"])
                for row in rows)))
        if len(set(of6_annotation_shapes)) != 1:
            raise ValueError("NAV45_OF6_DUPLICATE_ANNOTATION_DRIFT")
        of6_annotations = semantics.signed_model_field_semantic_annotations(
            of6_dexes[0], ITEM)
        one_hop_annotations = []
        one_hop_definitions = set()
        of6_type_counts = {}
        one_hop_type_counts = {}
        named_identity_fields = 0
        for field_owner, field_name, field_type in of6_fields:
            bump(of6_type_counts, category(field_type))
            normalized = re.sub(r"[_-]", "", field_name.lower())
            if normalized in DURATION_FIELD_NAMES | {"albumid", "editionid"}:
                named_identity_fields += 1

        direct_getter_counts = {}
        one_hop_shapes = {}
        one_hop_annotation_shapes = {}
        for dex in dexes:
            for owner in one_hop_types:
                declared = audit.declared_fields_for_owner(dex, owner)
                if declared:
                    if len(declared) > 256:
                        raise ValueError("NAV45_ONE_HOP_FIELD_BOUND")
                    if any(field_owner != owner
                           for field_owner, _name, _type in declared):
                        raise ValueError("NAV45_ONE_HOP_FIELD_OWNER_DRIFT")
                    shape = tuple(sorted((name, field_type)
                        for _owner, name, field_type in declared))
                    if owner in one_hop_shapes and one_hop_shapes[owner] != shape:
                        raise ValueError("NAV45_ONE_HOP_DUPLICATE_SHAPE_DRIFT")
                    one_hop_shapes[owner] = shape
                    rows = semantics.signed_model_field_semantic_annotations(dex, owner)
                    row_shape = tuple(sorted(
                        (row["label"], row["type"], row["annotation_kind"])
                        for row in rows))
                    if owner in one_hop_annotation_shapes and one_hop_annotation_shapes[owner] != row_shape:
                        raise ValueError("NAV45_ONE_HOP_DUPLICATE_ANNOTATION_DRIFT")
                    one_hop_annotation_shapes[owner] = row_shape
        one_hop_definitions.update(one_hop_shapes)
        bundle_key_calls = inspect_bundle_key_calls(
            dexes, {ITEM} | set(one_hop_shapes))
        for shape in one_hop_shapes.values():
            for field_name, field_type in shape:
                bump(one_hop_type_counts, category(field_type))
                normalized = re.sub(r"[_-]", "", field_name.lower())
                if normalized in DURATION_FIELD_NAMES | {"albumid", "editionid"}:
                    named_identity_fields += 1
        for owner in one_hop_shapes:
            for dex in dexes:
                if audit.declared_fields_for_owner(dex, owner):
                    one_hop_annotations.extend(
                        semantics.signed_model_field_semantic_annotations(dex, owner))
                    break
            for method, _flags, code_off in audit.method_definitions_with_flags(dex):
                owner, _name, proto = method
                if owner != ITEM and owner not in one_hop_types:
                    continue
                if not proto.startswith("()") or not code_off:
                    continue
                return_type = proto[2:]
                candidate = semantics.direct_getter_field(
                    dex, code_off, owner, return_type)
                if candidate is not None:
                    label, _field_type = candidate
                    if label in ("albumid", "editionid") or str(label).startswith("duration"):
                        bump(direct_getter_counts, str(label))

        return {
            "of6_definition_count": len(of6_definitions),
            "of6_unique_shape_count": len(unique_of6_shapes),
            "of6_instance_field_count": len(of6_fields),
            "of6_field_type_categories": dict(sorted(of6_type_counts.items())),
            "of6_signed_semantic_annotations": semantic_counts(of6_annotations),
            "one_hop_type_count": len(one_hop_types),
            "one_hop_defined_type_count": len(one_hop_definitions),
            "one_hop_field_type_categories": dict(sorted(one_hop_type_counts.items())),
            "one_hop_signed_semantic_annotations": semantic_counts(one_hop_annotations),
            "one_hop_bundle_semantic_key_calls": bundle_key_calls,
            "direct_getter_candidates": dict(sorted(direct_getter_counts.items())),
            "named_identity_field_candidate_count": named_identity_fields,
            "raw_names_values_or_media_exported": False,
            "verdict": (
                "CANDIDATE_REQUIRES_RUNTIME_SOURCE_JOIN"
                if ({row["label"] for row in of6_annotations + one_hop_annotations}
                    & {"albumid", "editionid", "duration", "duration_ms",
                       "duration_seconds"})
                   or direct_getter_counts or named_identity_fields
                   or any(bundle_key_calls.values())
                else "NO_SEMANTIC_ALBUM_EDITION_DURATION_IN_OF6_OR_ONE_HOP"
            ),
        }
    finally:
        semantics.SEMANTIC_LABELS = old_labels
        semantics.FIELD_LABELS = old_fields
        semantics.ID_TYPES = old_types


def run(xapk: Path):
    if os.environ.get("GITHUB_ACTIONS") != "true" or os.environ.get(
            "GITHUB_REPOSITORY") != "manufact-test/nomusic":
        raise RuntimeError("NAV45_SELECTED_MEDIAITEM_AUDIT_PRIVATE_CI_ONLY")
    if xapk.stat().st_size != trusted.PINNED_XAPK_BYTES or trusted.sha256_file(
            xapk) != trusted.PINNED_XAPK_SHA256:
        raise ValueError("NAV45_EXACT_SIGNED_ARCHIVE_REQUIRED")
    with tempfile.TemporaryDirectory(prefix="celikom-nav45-item-meta-") as tmp:
        apks = audit.unbundle_candidate(xapk, Path(tmp))
        if len(apks) != 16 or audit.verify_split_set(apks).get(
                "verified_issuer_signed_splits") != 16:
            raise ValueError("NAV45_SIGNED_16_SPLITS_REQUIRED")
        bases = [a for a in apks if not trusted.package_metadata(a).get("split")]
        if len(bases) != 1 or trusted.sha256_file(
                bases[0]) != trusted.PINNED_BASE_APK_SHA256:
            raise ValueError("NAV45_SIGNED_BASE_DRIFT")
        return inspect(apks)


def main():
    import argparse
    parser = argparse.ArgumentParser()
    parser.add_argument("--xapk", type=Path, required=True)
    args = parser.parse_args()
    print("NAV45_SELECTED_MEDIAITEM_METADATA=" + json.dumps(
        run(args.xapk), sort_keys=True, separators=(",", ":")))


if __name__ == "__main__":
    main()
