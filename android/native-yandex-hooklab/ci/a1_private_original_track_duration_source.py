#!/usr/bin/env python3
"""Bounded private signed #120 audit of duration on the exact original Track/Album models.

Only the already-established publisher Track and Album model classes and the
known source/request-provenance owners are inspected. No general DEX sweep and
no raw vendor names, values, URLs, media or signed package data are exported.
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
MODELS = {
    "album": "Lru/yandex/music/data/audio/Album;",
    "track": "Lru/yandex/music/data/audio/o;",
}
DURATION_FIELD_LABELS = {
    "duration": "duration",
    "durationms": "duration_ms",
    "durationmillis": "duration_ms",
    "durationus": "duration_us",
    "durationseconds": "duration_seconds",
    "durationinmilliseconds": "duration_ms",
    "durationinseconds": "duration_seconds",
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
DURATION_GETTER_LABELS = {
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
SOURCE_ROLES = dict(semantics.SOURCE_ROLES)


def normalize(value: str) -> str:
    return re.sub(r"[_-]", "", value.lower())


def duration_field_label(name: str):
    return DURATION_FIELD_LABELS.get(normalize(name))


def duration_getter_label(name: str):
    return DURATION_GETTER_LABELS.get(name)


def is_original_model(owner: str) -> bool:
    return owner in MODELS.values()


def return_type(proto: str) -> str:
    return proto[proto.rfind(")") + 1:]


def bump(dst, key):
    dst[key] = dst.get(key, 0) + 1


def inspect(splits):
    old_semantic = semantics.SEMANTIC_LABELS
    old_fields = semantics.FIELD_LABELS
    old_getters = semantics.GETTER_LABELS
    old_types = semantics.ID_TYPES
    semantics.SEMANTIC_LABELS = {**old_semantic, **DURATION_ANNOTATION_LABELS}
    semantics.FIELD_LABELS = {**old_fields, **DURATION_FIELD_LABELS}
    semantics.GETTER_LABELS = {**old_getters, **DURATION_GETTER_LABELS}
    semantics.ID_TYPES = old_types | DURATION_TYPES
    try:
        model_defs = {label: [] for label in MODELS}
        getter_methods = {label: {} for label in MODELS}
        annotations = {label: {} for label in MODELS}
        named_fields = {label: {} for label in MODELS}
        named_getters = {label: {} for label in MODELS}
        direct_getters = {label: {} for label in MODELS}
        duration_field_reads_by_role = {role: 0 for role in SOURCE_ROLES.values()}
        duration_getter_calls_by_role = {role: 0 for role in SOURCE_ROLES.values()}
        source_role_method_counts = {role: 0 for role in SOURCE_ROLES.values()}
        dex_count = 0

        for dex in splits:
            dex_count += 1
            for label, owner in MODELS.items():
                fields = audit.declared_fields_for_owner(dex, owner)
                if fields:
                    if len(fields) > 256:
                        raise ValueError("ORIGINAL_MODEL_DURATION_FIELD_BOUND")
                    model_defs[label].append(fields)
                    for _field_owner, name, _typ in fields:
                        semantic = duration_field_label(name)
                        if semantic:
                            bump(named_fields[label], semantic)
                    for row in semantics.signed_model_field_semantic_annotations(
                            dex, owner):
                        if row["label"] in DURATION_ANNOTATION_LABELS.values():
                            bump(annotations[label], row["label"])

            for method, _flags, code_off in audit.method_definitions_with_flags(dex):
                owner, name, proto = method
                label = next((key for key, value in MODELS.items()
                              if value == owner), None)
                if label is not None and proto.startswith("()"):
                    result = return_type(proto)
                    if result in DURATION_TYPES and name in DURATION_GETTER_LABELS:
                        getter_methods[label][method] = DURATION_GETTER_LABELS[name]
                        bump(named_getters[label], DURATION_GETTER_LABELS[name])
                        candidate = semantics.direct_getter_field(
                            dex, code_off, owner, result)
                        if candidate is not None:
                            field_label, _field_type = candidate
                            if field_label in DURATION_FIELD_LABELS.values():
                                bump(direct_getters[label], field_label)

        # Second pass is intentional: source-role callsites may appear in an
        # earlier DEX method table than the Track/Album getter definitions.
        all_duration_getters = {
            method for candidates in getter_methods.values() for method in candidates
        }
        for dex in splits:
            for method, _flags, code_off in audit.method_definitions_with_flags(dex):
                owner = method[0]
                role = SOURCE_ROLES.get(owner)
                if role is None or not code_off:
                    continue
                source_role_method_counts[role] += 1
                for _pc, opcode, words in audit.instructions(dex, code_off):
                    if 0x52 <= opcode <= 0x58:
                        field_owner, field_name, _field_type = audit.field_id(
                            dex, words[1])
                        if is_original_model(field_owner) and duration_field_label(field_name):
                            duration_field_reads_by_role[role] += 1
                    if opcode in audit.INVOKES:
                        callee = dex.method(words[1])
                        if callee in all_duration_getters:
                            duration_getter_calls_by_role[role] += 1

        if dex_count != 6 or any(len(model_defs[label]) != 1 for label in MODELS):
            raise ValueError("ORIGINAL_TRACK_ALBUM_EXACT_SIX_DEX_TWO_MODELS")

        semantic_candidate = any(
            annotations[label] or named_fields[label] or named_getters[label]
            or direct_getters[label] for label in MODELS
        )
        source_join_candidate = (
            sum(duration_field_reads_by_role.values()) > 0
            or sum(duration_getter_calls_by_role.values()) > 0
        )
        return {
            "signed_duration_annotations_by_model": {
                key: dict(sorted(value.items())) for key, value in annotations.items()
            },
            "named_duration_fields_by_model": {
                key: dict(sorted(value.items())) for key, value in named_fields.items()
            },
            "named_duration_getters_by_model": {
                key: dict(sorted(value.items())) for key, value in named_getters.items()
            },
            "direct_duration_getters_by_model": {
                key: dict(sorted(value.items())) for key, value in direct_getters.items()
            },
            "known_source_role_method_counts": dict(sorted(source_role_method_counts.items())),
            "known_source_role_duration_field_reads": dict(
                sorted(duration_field_reads_by_role.items())),
            "known_source_role_duration_getter_calls": dict(
                sorted(duration_getter_calls_by_role.items())),
            "semantic_duration_candidate_present": semantic_candidate,
            "known_source_role_duration_join_candidate_present": source_join_candidate,
            "raw_vendor_names_values_urls_or_media_exported": False,
            "verdict": (
                "ORIGINAL_TRACK_DURATION_CANDIDATE_REQUIRES_EXACT_SOURCE_JOIN"
                if semantic_candidate
                else "NO_EXPLICIT_DURATION_PRODUCER_IN_ORIGINAL_TRACK_ALBUM_MODELS"
            ),
        }
    finally:
        semantics.SEMANTIC_LABELS = old_semantic
        semantics.FIELD_LABELS = old_fields
        semantics.GETTER_LABELS = old_getters
        semantics.ID_TYPES = old_types


def run(xapk: Path):
    if os.environ.get("GITHUB_ACTIONS") != "true" or os.environ.get(
            "GITHUB_REPOSITORY") != "manufact-test/nomusic":
        raise RuntimeError("ORIGINAL_TRACK_DURATION_AUDIT_PRIVATE_CI_ONLY")
    if xapk.stat().st_size != trusted.PINNED_XAPK_BYTES or trusted.sha256_file(
            xapk) != trusted.PINNED_XAPK_SHA256:
        raise ValueError("ORIGINAL_TRACK_DURATION_EXACT_SIGNED_ARCHIVE_REQUIRED")
    with tempfile.TemporaryDirectory(prefix="celikom-a1-track-duration-") as tmp:
        apks = audit.unbundle_candidate(xapk, Path(tmp))
        if len(apks) != 16 or audit.verify_split_set(apks).get(
                "verified_issuer_signed_splits") != 16:
            raise ValueError("ORIGINAL_TRACK_DURATION_SIGNED_16_SPLITS_REQUIRED")
        bases = [a for a in apks if not trusted.package_metadata(a).get("split")]
        if len(bases) != 1 or trusted.sha256_file(
                bases[0]) != trusted.PINNED_BASE_APK_SHA256:
            raise ValueError("ORIGINAL_TRACK_DURATION_SIGNED_BASE_DRIFT")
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
    print("A1_SIGNED_ORIGINAL_TRACK_DURATION=" + json.dumps(
        run(args.xapk), sort_keys=True, separators=(",", ":")))


if __name__ == "__main__":
    main()
