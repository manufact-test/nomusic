#!/usr/bin/env python3
"""Bounded private signed #120 duration audit of known FileInfo response DTOs.

Inspects only the existing GetFileInfoDto/FileInfoDto/DownloadInfoDto and
known FileInfo auxiliary response model. No general DEX census, no raw member
names, values, URLs, media or signed package data are exported.
"""
from __future__ import annotations

import json
import os
import re
import tempfile
import zipfile
from pathlib import Path

import lft2_class_inspection as trusted
import a1_private_track_model_identity_annotation as identity
import a1_private_album_semantic_accessor_candidates as semantics

audit = trusted.audit
MODELS = {
    "fileinfo_result_wrapper": "Lcom/yandex/music/shared/player/content/remote/fileinfo/GetFileInfoDto;",
    "fileinfo_dto": "Lcom/yandex/music/shared/player/content/remote/fileinfo/FileInfoDto;",
    "downloadinfo_dto": "Lcom/yandex/music/shared/player/content/remote/downloadinfo/DownloadInfoDto;",
    "fileinfo_aux_4": "Lsw7;",
}
FILEINFO_DTO = MODELS["fileinfo_dto"]
FILEINFO_AUX_4 = MODELS["fileinfo_aux_4"]
# This is the verified auxiliary response DTO from the prior signed audit.
DURATION_FIELD_LABELS = {
    "duration": "duration", "durationms": "duration_ms",
    "durationmillis": "duration_ms", "durationus": "duration_us",
    "durationseconds": "duration_seconds",
    "durationinmilliseconds": "duration_ms",
    "durationinseconds": "duration_seconds",
    "length": "duration", "lengthms": "duration_ms",
    "lengthus": "duration_us",
}
DURATION_ANNOTATION_LABELS = {
    "duration": "duration", "durationMs": "duration_ms",
    "duration_ms": "duration_ms", "durationMillis": "duration_ms",
    "durationUs": "duration_us", "duration_us": "duration_us",
    "durationSeconds": "duration_seconds",
    "duration_seconds": "duration_seconds",
    "durationInMilliseconds": "duration_ms",
    "durationInSeconds": "duration_seconds",
    "length": "duration", "lengthMs": "duration_ms",
    "length_ms": "duration_ms",
}
DURATION_GETTER_LABELS = {
    "getDuration": "duration", "getDurationMs": "duration_ms",
    "getDurationMillis": "duration_ms", "getDurationUs": "duration_us",
    "getDurationSeconds": "duration_seconds",
    "getLength": "duration", "getLengthMs": "duration_ms",
    "getLengthUs": "duration_us",
}
DURATION_TYPES = {
    "J", "I", "D", "F", "Ljava/lang/Long;",
    "Ljava/lang/Integer;", "Ljava/lang/Double;", "Ljava/lang/Float;",
}
MAX_FIELDS = 128
MAX_ANNOTATIONS = 500


def normalize(value: str) -> str:
    return re.sub(r"[_-]", "", value.lower())


def duration_field_label(name: str):
    return DURATION_FIELD_LABELS.get(normalize(name))


def duration_getter_label(name: str):
    return DURATION_GETTER_LABELS.get(name)


def return_type(proto: str) -> str:
    return proto[proto.rfind(")") + 1:]


def bump(dst, key):
    dst[key] = dst.get(key, 0) + 1


def inspect(splits):
    old_labels = identity.LABELS
    old_field_types = identity.FIELD_TYPES
    old_semantic = semantics.SEMANTIC_LABELS
    old_fields = semantics.FIELD_LABELS
    old_getters = semantics.GETTER_LABELS
    old_types = semantics.ID_TYPES
    identity.LABELS = old_labels | {
        "duration", "durationms", "durationmillis", "durationus",
        "durationseconds", "durationinmilliseconds",
        "durationinseconds", "length", "lengthms", "lengthus",
    }
    identity.FIELD_TYPES = old_field_types | DURATION_TYPES
    semantics.SEMANTIC_LABELS = {**old_semantic, **DURATION_ANNOTATION_LABELS}
    semantics.FIELD_LABELS = {**old_fields, **DURATION_FIELD_LABELS}
    semantics.GETTER_LABELS = {**old_getters, **DURATION_GETTER_LABELS}
    semantics.ID_TYPES = old_types | DURATION_TYPES
    try:
        rows = {
            label: {
                "class_count": 0, "field_count": 0,
                "string_field_count": 0, "numeric_field_count": 0,
                "other_field_count": 0, "named_duration_fields": {},
                "signed_duration_annotations": {},
                "duration_constructor_parameter_annotations": {},
                "named_duration_getters": {},
                "direct_duration_getters": {},
                "numeric_zero_arg_method_count": 0,
            }
            for label in MODELS
        }
        wrapper_fileinfo_field_count = 0
        wrapper_fileinfo_aux_4_field_count = 0
        dex_count = 0

        for dex in splits:
            for class_index in range(dex.class_count):
                base = dex.class_offset + class_index * 32
                desc = dex.descriptor(dex.u32(base))
                label = next((key for key, value in MODELS.items()
                              if value == desc), None)
                if label is None:
                    continue
                row = rows[label]
                row["class_count"] += 1
                fields = audit.declared_fields_for_owner(dex, desc)
                if len(fields) > MAX_FIELDS:
                    raise ValueError("FILEINFO_DURATION_FIELD_BOUND")
                row["field_count"] = len(fields)
                for _owner, name, field_type in fields:
                    if field_type == "Ljava/lang/String;":
                        row["string_field_count"] += 1
                    elif field_type in DURATION_TYPES:
                        row["numeric_field_count"] += 1
                    else:
                        row["other_field_count"] += 1
                    semantic = duration_field_label(name)
                    if semantic:
                        bump(row["named_duration_fields"], semantic)
                    if label == "fileinfo_result_wrapper" and field_type == FILEINFO_DTO:
                        wrapper_fileinfo_field_count += 1
                    if label == "fileinfo_result_wrapper" and field_type == FILEINFO_AUX_4:
                        wrapper_fileinfo_aux_4_field_count += 1

                annotation_off = dex.u32(base + 20)
                if annotation_off:
                    nfields = dex.u32(annotation_off + 4)
                    nmethods = dex.u32(annotation_off + 8)
                    nparams = dex.u32(annotation_off + 12)
                    if max(nfields, nmethods, nparams) > MAX_ANNOTATIONS:
                        raise ValueError("FILEINFO_DURATION_ANNOTATION_BOUND")
                    # The exact field annotation directory is read by field ID,
                    # and the helper only returns whitelisted semantic labels.
                    for index in range(nfields):
                        field_idx = dex.u32(annotation_off + 16 + index * 8)
                        set_offset = dex.u32(annotation_off + 20 + index * 8)
                        field_owner, _field_name, _field_type = audit.field_id(
                            dex, field_idx)
                        if field_owner != desc:
                            continue
                        for semantic in identity.annotations_for_field(dex, set_offset):
                            if semantic in identity.LABELS:
                                label_map = DURATION_FIELD_LABELS.get(semantic)
                                if label_map:
                                    bump(row["signed_duration_annotations"], label_map)

                    parameter_directory = annotation_off + 16 + (nfields + nmethods) * 8
                    for index in range(nparams):
                        method_idx = dex.u32(parameter_directory + index * 8)
                        ref_list_off = dex.u32(parameter_directory + index * 8 + 4)
                        owner, method_name, signature = dex.method(method_idx)
                        if owner != desc or method_name != "<init>" or not ref_list_off:
                            continue
                        parameter_count = dex.u32(ref_list_off)
                        types = audit.parse_types(signature)
                        if parameter_count > MAX_FIELDS or len(types) != parameter_count:
                            continue
                        for parameter_index, field_type in enumerate(types):
                            set_offset = dex.u32(ref_list_off + 4 + parameter_index * 4)
                            for semantic in identity.annotations_for_field(dex, set_offset):
                                label_map = DURATION_FIELD_LABELS.get(semantic)
                                if label_map:
                                    bump(row["duration_constructor_parameter_annotations"], label_map)

                for method, _flags, code_off in audit.method_definitions_with_flags(dex):
                    owner, name, signature = method
                    if owner != desc or not signature.startswith("()"):
                        continue
                    result = return_type(signature)
                    if result in DURATION_TYPES:
                        row["numeric_zero_arg_method_count"] += 1
                    getter_label = duration_getter_label(name)
                    if getter_label and result in DURATION_TYPES:
                        bump(row["named_duration_getters"], getter_label)
                        candidate = semantics.direct_getter_field(
                            dex, code_off, owner, result)
                        if candidate is not None:
                            field_label, _field_type = candidate
                            if field_label in DURATION_FIELD_LABELS.values():
                                bump(row["direct_duration_getters"], field_label)

            dex_count += 1

        if dex_count != 6 or any(row["class_count"] != 1 for row in rows.values()):
            raise ValueError("FILEINFO_DURATION_PINNED_SIX_DEX_UNIQUE_MODEL_BOUND")
        semantic_candidate = any(
            row["named_duration_fields"] or row["signed_duration_annotations"]
            or row["duration_constructor_parameter_annotations"]
            or row["named_duration_getters"] or row["direct_duration_getters"]
            for row in rows.values()
        )
        return {
            "models": rows,
            "fileinfo_result_wrapper_fileinfo_dto_field_count":
                wrapper_fileinfo_field_count,
            "fileinfo_result_wrapper_fileinfo_aux_4_field_count":
                wrapper_fileinfo_aux_4_field_count,
            "semantic_duration_candidate_present": semantic_candidate,
            "raw_vendor_names_values_urls_or_media_exported": False,
            "verdict": (
                "FILEINFO_PUBLISHER_DURATION_CANDIDATE_REQUIRES_EXACT_SOURCE_JOIN"
                if semantic_candidate
                else "NO_EXPLICIT_DURATION_PRODUCER_IN_FILEINFO_DOWNLOADINFO_DTOS"
            ),
        }
    finally:
        identity.LABELS = old_labels
        identity.FIELD_TYPES = old_field_types
        semantics.SEMANTIC_LABELS = old_semantic
        semantics.FIELD_LABELS = old_fields
        semantics.GETTER_LABELS = old_getters
        semantics.ID_TYPES = old_types


def run(xapk: Path):
    if os.environ.get("GITHUB_ACTIONS") != "true" or os.environ.get(
            "GITHUB_REPOSITORY") != "manufact-test/nomusic":
        raise RuntimeError("FILEINFO_DURATION_AUDIT_PRIVATE_CI_ONLY")
    if xapk.stat().st_size != trusted.PINNED_XAPK_BYTES or trusted.sha256_file(
            xapk) != trusted.PINNED_XAPK_SHA256:
        raise ValueError("FILEINFO_DURATION_EXACT_SIGNED_ARCHIVE_REQUIRED")
    with tempfile.TemporaryDirectory(prefix="celikom-a1-fileinfo-duration-") as tmp:
        splits = audit.unbundle_candidate(xapk, Path(tmp))
        if len(splits) != 16 or audit.verify_split_set(splits).get(
                "verified_issuer_signed_splits") != 16:
            raise ValueError("FILEINFO_DURATION_SIGNED_16_SPLITS_REQUIRED")
        dexes = []
        for apk in splits:
            with zipfile.ZipFile(apk) as archive:
                for member in archive.infolist():
                    if re.fullmatch(r"classes[0-9]*\.dex", member.filename):
                        if member.file_size > audit.DEX_MAX:
                            raise ValueError("FILEINFO_DURATION_DEX_BOUND")
                        dexes.append(audit.Dex(archive.read(member.filename)))
        return inspect(dexes)


def main():
    import argparse
    parser = argparse.ArgumentParser()
    parser.add_argument("--xapk", type=Path, required=True)
    args = parser.parse_args()
    print("A1_SIGNED_FILEINFO_DURATION=" + json.dumps(
        run(args.xapk), sort_keys=True, separators=(",", ":")))


if __name__ == "__main__":
    main()
