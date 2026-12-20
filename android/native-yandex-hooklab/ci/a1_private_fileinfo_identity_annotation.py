#!/usr/bin/env python3
"""Read-only signed #120 FileInfo DTO identity-annotation candidate audit.

Inspects only whitelisted serialization labels and field-type counts for the
known FileInfo DTO/conversion model set. It never exports obfuscated member
names, values, URLs, media, account data, signatures or APK bytes. A static
candidate is not proof of the current selected source or decoder identity.
"""
from __future__ import annotations

import argparse
import json
import os
import re
import tempfile
import zipfile
from pathlib import Path

import lft2_class_inspection as trusted
import a1_private_track_model_identity_annotation as identity

audit = trusted.audit
MODELS = {
    "fileinfo_result_wrapper": "Lcom/yandex/music/shared/player/content/remote/fileinfo/GetFileInfoDto;",
    "fileinfo_dto": "Lcom/yandex/music/shared/player/content/remote/fileinfo/FileInfoDto;",
    "old_get_fileinfo_dto": "Lcom/yandex/music/shared/player/content/remote/fileinfo/OldGetFileInfoDto;",
    "downloadinfo_dto": "Lcom/yandex/music/shared/player/content/remote/downloadinfo/DownloadInfoDto;",
    "fileinfo_aux_1": "Leed;",
    "fileinfo_aux_2": "Lhee;",
    "fileinfo_aux_3": "Ldjv;",
    "fileinfo_aux_4": "Lsw7;",
}
STRING = "Ljava/lang/String;"
NUMERIC_TYPES = {"J", "I", "Ljava/lang/Long;", "Ljava/lang/Integer;"}
MAX_FIELDS = 128
MAX_ANNOTATIONS = 500


def scan(splits):
    rows = {
        label: {
            "class_count": 0,
            "instance_field_count": 0,
            "string_field_count": 0,
            "numeric_field_count": 0,
            "other_field_count": 0,
            "semantic_field_labels": [],
            "annotated_constructor_parameter_labels": [],
            "zero_arg_string_method_count": 0,
            "zero_arg_numeric_method_count": 0,
        }
        for label in MODELS
    }
    dex_count = 0
    for apk in splits:
        with zipfile.ZipFile(apk) as archive:
            for item in archive.infolist():
                if not re.fullmatch(r"classes[0-9]*\.dex", item.filename):
                    continue
                if item.file_size > audit.DEX_MAX:
                    raise ValueError("FILEINFO_IDENTITY_DEX_TOO_LARGE")
                dex_count += 1
                dex = audit.Dex(archive.read(item.filename))
                for i in range(dex.class_count):
                    base = dex.class_offset + i * 32
                    desc = dex.descriptor(dex.u32(base))
                    label = next((name for name, owner in MODELS.items()
                                  if owner == desc), None)
                    if label is None:
                        continue
                    row = rows[label]
                    row["class_count"] += 1
                    class_data = dex.u32(base + 24)
                    if not class_data:
                        continue
                    nstatic, pos = identity.uleb(dex, class_data)
                    ninstance, pos = identity.uleb(dex, pos)
                    _, pos = identity.uleb(dex, pos)
                    _, pos = identity.uleb(dex, pos)
                    if nstatic > MAX_FIELDS or ninstance > MAX_FIELDS:
                        raise ValueError("FILEINFO_IDENTITY_FIELD_BOUND")
                    for _ in range(nstatic):
                        _, pos = identity.uleb(dex, pos)
                        _, pos = identity.uleb(dex, pos)
                    last = 0
                    local_fields = set()
                    for _ in range(ninstance):
                        delta, pos = identity.uleb(dex, pos)
                        last += delta
                        _, pos = identity.uleb(dex, pos)
                        owner, _, field_type = audit.field_id(dex, last)
                        if owner != desc:
                            raise ValueError("FILEINFO_IDENTITY_FIELD_OWNER")
                        local_fields.add(last)
                        if field_type == STRING:
                            row["string_field_count"] += 1
                        elif field_type in NUMERIC_TYPES:
                            row["numeric_field_count"] += 1
                        else:
                            row["other_field_count"] += 1
                    row["instance_field_count"] = ninstance
                    annotation_off = dex.u32(base + 20)
                    if annotation_off:
                        nfields = dex.u32(annotation_off + 4)
                        nmethods = dex.u32(annotation_off + 8)
                        nparams = dex.u32(annotation_off + 12)
                        if max(nfields, nmethods, nparams) > MAX_ANNOTATIONS:
                            raise ValueError("FILEINFO_IDENTITY_ANNOTATION_BOUND")
                        for j in range(nfields):
                            field_idx = dex.u32(annotation_off + 16 + j * 8)
                            set_offset = dex.u32(annotation_off + 20 + j * 8)
                            if field_idx not in local_fields:
                                continue
                            owner, _, field_type = audit.field_id(dex, field_idx)
                            if owner != desc:
                                raise ValueError("FILEINFO_IDENTITY_ANNOTATED_FIELD_OWNER")
                            labels = identity.annotations_for_field(dex, set_offset)
                            for semantic in sorted(labels):
                                entry = {"label": semantic,
                                         "primitive_or_string": field_type in identity.FIELD_TYPES}
                                if entry not in row["semantic_field_labels"]:
                                    row["semantic_field_labels"].append(entry)
                        param_directory = annotation_off + 16 + (nfields + nmethods) * 8
                        for j in range(nparams):
                            method_idx = dex.u32(param_directory + j * 8)
                            ref_list_off = dex.u32(param_directory + j * 8 + 4)
                            owner, method_name, signature = dex.method(method_idx)
                            if owner != desc or method_name != "<init>" or not ref_list_off:
                                continue
                            types = audit.parse_types(signature)
                            param_count = dex.u32(ref_list_off)
                            if param_count > MAX_FIELDS or len(types) != param_count:
                                continue
                            for pidx, field_type in enumerate(types):
                                set_offset = dex.u32(ref_list_off + 4 + pidx * 4)
                                for semantic in sorted(identity.annotations_for_field(dex, set_offset)):
                                    entry = {"label": semantic,
                                             "primitive_or_string": field_type in identity.FIELD_TYPES,
                                             "parameter_only_not_mapped_to_instance_field": True}
                                    if entry not in row["annotated_constructor_parameter_labels"]:
                                        row["annotated_constructor_parameter_labels"].append(entry)
                    for method, _flags, _code_off in audit.method_definitions_with_flags(dex):
                        owner, _name, signature = method
                        if owner != desc or not signature.startswith("()"):
                            continue
                        return_type = signature.split(")", 1)[1]
                        if return_type == STRING:
                            row["zero_arg_string_method_count"] += 1
                        elif return_type in NUMERIC_TYPES:
                            row["zero_arg_numeric_method_count"] += 1
    if dex_count != 6 or any(row["class_count"] > 1 for row in rows.values()):
        raise ValueError("FILEINFO_IDENTITY_PINNED_SIX_DEX_UNIQUE_MODEL_BOUND")
    for row in rows.values():
        row["semantic_field_labels"].sort(key=lambda x: (x["label"], x["primitive_or_string"]))
        row["annotated_constructor_parameter_labels"].sort(
            key=lambda x: (x["label"], x["primitive_or_string"]))
    all_fields = [x for row in rows.values() for x in row["semantic_field_labels"]]
    all_params = [x for row in rows.values() for x in row["annotated_constructor_parameter_labels"]]
    edition = any(x["label"] in ("editionid", "edition", "versionid")
                  and x["primitive_or_string"] for x in all_fields + all_params)
    album = any(x["label"] in ("albumid", "id")
                and x["primitive_or_string"] for x in all_fields + all_params)
    track = any(x["label"] in ("trackid", "realid", "id")
                and x["primitive_or_string"] for x in all_fields + all_params)
    return {
        "verdict": ("FILEINFO_EDITION_IDENTITY_ANNOTATION_CANDIDATE_NOT_SOURCE_PROOF"
                    if edition else
                    "FILEINFO_TRACK_ALBUM_IDENTITY_ANNOTATION_CANDIDATE_NOT_SOURCE_PROOF"
                    if track or album else
                    "NO_FILEINFO_IDENTITY_ANNOTATION_CANDIDATE"),
        "track_identity_annotation_candidate": track,
        "album_identity_annotation_candidate": album,
        "distinct_edition_annotation_candidate": edition,
        "models": rows,
        "current_selected_source_bound": False,
        "current_playback_generation_proven": False,
        "replacement_connected": False,
        "private_vendor_member_names_or_values_exported": False,
    }


def run(xapk):
    if (os.getenv("GITHUB_ACTIONS") != "true" or
            os.getenv("GITHUB_REPOSITORY") != "manufact-test/nomusic"):
        raise RuntimeError("FILEINFO_IDENTITY_EPHEMERAL_GITHUB_ONLY")
    if (xapk.stat().st_size != trusted.PINNED_XAPK_BYTES or
            trusted.sha256_file(xapk) != trusted.PINNED_XAPK_SHA256):
        raise ValueError("FILEINFO_IDENTITY_SIGNED_XAPK_HASH_DRIFT")
    with tempfile.TemporaryDirectory(prefix="celikom-fileinfo-identity-") as tmp:
        splits = audit.unbundle_candidate(xapk, Path(tmp))
        if (len(splits) != 16 or
                audit.verify_split_set(splits).get("verified_issuer_signed_splits") != 16):
            raise ValueError("FILEINFO_IDENTITY_ISSUER_SPLITS_NOT_VERIFIED")
        return scan(splits)


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("--xapk", required=True, type=Path)
    args = parser.parse_args()
    try:
        print(json.dumps(run(args.xapk), sort_keys=True))
    except Exception as exc:
        message = str(exc)
        error_code = message if re.fullmatch(r"[A-Z0-9_]{1,96}", message) else "UNCLASSIFIED"
        print(json.dumps({"verdict": "FILEINFO_IDENTITY_AUDIT_FAILED",
                          "error_type": type(exc).__name__,
                          "error_code": error_code,
                          "replacement_connected": False}, sort_keys=True))
        raise SystemExit(2)
