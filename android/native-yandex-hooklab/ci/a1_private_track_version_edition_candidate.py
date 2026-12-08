#!/usr/bin/env python3
"""Bounded exact Track/Album version-string candidate audit on signed #120.

This inspects only the exact original Track and Album models plus their direct
object field types. It exports counts/categories only; no obfuscated names,
values, media, account data, URLs or APK bytes.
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
from trace_native_callers import uleb
from trace_playaudio_boundary import _encoded_value

audit = trusted.audit
MODELS = {
    "track": "Lru/yandex/music/data/audio/o;",
    "album": "Lru/yandex/music/data/audio/Album;",
}
VERSION_LABELS = {"version", "edition", "editionid", "versionid"}
SERIALIZATION_ANNOTATIONS = {
    "Lcom/google/gson/annotations/SerializedName;",
    "Lcom/squareup/moshi/Json;",
    "Lcom/fasterxml/jackson/annotation/JsonProperty;",
    "Lkotlinx/serialization/SerialName;",
}
STRING = "Ljava/lang/String;"
MAX_FIELDS = 256
MAX_ANNOTATIONS = 24
MAX_CLASSES = 100000


def canonical_version_label(value):
    if not isinstance(value, str):
        return None
    normal = re.sub(r"[_-]", "", value.lower())
    return normal if normal in VERSION_LABELS else None


def object_descriptor(value):
    while isinstance(value, str) and value.startswith("["):
        value = value[1:]
    return value if isinstance(value, str) and value.startswith("L") and value.endswith(";") else None


def annotations_for_field(dex, set_offset):
    if not set_offset:
        return set()
    count = dex.u32(set_offset)
    if count > MAX_ANNOTATIONS:
        raise ValueError("VERSION_ANNOTATION_SET_LIMIT")
    labels = set()
    for i in range(count):
        off = dex.u32(set_offset + 4 + i * 4)
        if not off:
            continue
        dex.bounds(off, 2)
        annotation_type_idx, pos = uleb(dex, off + 1)
        is_serialized = dex.descriptor(annotation_type_idx) in SERIALIZATION_ANNOTATIONS
        pairs, pos = uleb(dex, pos)
        if pairs > MAX_ANNOTATIONS:
            raise ValueError("VERSION_ANNOTATION_PAIR_LIMIT")
        for _ in range(pairs):
            key_idx, pos = uleb(dex, pos)
            value, pos = _encoded_value(dex, pos)
            if is_serialized and dex.string(key_idx) in ("value", "name"):
                label = canonical_version_label(value)
                if label:
                    labels.add(label)
    return labels


def read_instance_fields(dex, desc, class_data_off):
    if not class_data_off:
        return []
    nstatic, pos = uleb(dex, class_data_off)
    ninstance, pos = uleb(dex, pos)
    ndirect, pos = uleb(dex, pos)
    nvirtual, pos = uleb(dex, pos)
    if max(nstatic, ninstance) > MAX_FIELDS:
        raise ValueError("VERSION_MODEL_FIELD_LIMIT")
    for _ in range(nstatic):
        _delta, pos = uleb(dex, pos)
        _flags, pos = uleb(dex, pos)
    fields = []
    previous = 0
    for _ in range(ninstance):
        delta, pos = uleb(dex, pos)
        previous += delta
        _flags, pos = uleb(dex, pos)
        owner, name, typ = audit.field_id(dex, previous)
        if owner != desc:
            raise ValueError("VERSION_MODEL_FIELD_OWNER_DRIFT")
        fields.append((previous, name, typ))
    return fields


def field_labels_for_class(dex, base, fields):
    labels_by_field = {}
    local_fields = {idx for idx, _name, _typ in fields}
    directory = dex.u32(base + 20)
    if directory:
        nfields = dex.u32(directory + 4)
        nmethods = dex.u32(directory + 8)
        nparams = dex.u32(directory + 12)
        if max(nfields, nmethods, nparams) > 2000:
            raise ValueError("VERSION_ANNOTATION_DIRECTORY_LIMIT")
        for i in range(nfields):
            idx = dex.u32(directory + 16 + i * 8)
            set_off = dex.u32(directory + 20 + i * 8)
            if idx in local_fields:
                labels_by_field[idx] = annotations_for_field(dex, set_off)
    return labels_by_field


def inspect_fields(dex, base, desc):
    fields = read_instance_fields(dex, desc, dex.u32(base + 24))
    annotations = field_labels_for_class(dex, base, fields)
    result = {
        "field_count": len(fields),
        "version_field_name_string_count": 0,
        "version_field_name_non_string_count": 0,
        "version_annotation_string_count": 0,
        "version_annotation_non_string_count": 0,
        "edition_label_candidate_count": 0,
        "version_id_label_candidate_count": 0,
        "direct_object_type_count": 0,
        "metadata_named_object_field_present": False,
    }
    object_types = set()
    for idx, name, typ in fields:
        name_label = canonical_version_label(name)
        annotation_labels = annotations.get(idx, set())
        if name_label == "version":
            key = "version_field_name_string_count" if typ == STRING else "version_field_name_non_string_count"
            result[key] += 1
        if "version" in annotation_labels:
            key = "version_annotation_string_count" if typ == STRING else "version_annotation_non_string_count"
            result[key] += 1
        if name_label in ("edition", "editionid") or annotation_labels.intersection({"edition", "editionid"}):
            result["edition_label_candidate_count"] += 1
        if name_label == "versionid" or "versionid" in annotation_labels:
            result["version_id_label_candidate_count"] += 1
        nested = object_descriptor(typ)
        if nested:
            object_types.add(nested)
            if re.sub(r"[_-]", "", name.lower()) in ("metadata", "trackmetadata"):
                result["metadata_named_object_field_present"] = True
    result["direct_object_type_count"] = len(object_types)
    return result, object_types


def scan(splits):
    dex_sources = []
    class_defs = {}
    model_defs = {name: [] for name in MODELS}
    dex_count = 0
    for apk in splits:
        with zipfile.ZipFile(apk) as z:
            for item in z.infolist():
                if not re.fullmatch(r"classes\\d*\\.dex", item.filename):
                    continue
                dex_count += 1
                dex = audit.Dex(z.read(item.filename))
                if dex.class_count > MAX_CLASSES:
                    raise ValueError("VERSION_DEX_CLASS_LIMIT")
                dex_sources.append(dex)
                for i in range(dex.class_count):
                    base = dex.class_offset + i * 32
                    desc = dex.descriptor(dex.u32(base))
                    if desc in class_defs:
                        raise ValueError("VERSION_DUPLICATE_CLASS_DEFINITION")
                    class_defs[desc] = (dex, base)
                    for model, expected in MODELS.items():
                        if desc == expected:
                            model_defs[model].append((dex, base, desc))
    if dex_count != 6 or any(len(model_defs[name]) != 1 for name in MODELS):
        raise ValueError("VERSION_PINNED_SIX_DEX_MODELS_REQUIRED")

    model_results = {}
    all_one_hop = set()
    for model, definitions in model_defs.items():
        dex, base, desc = definitions[0]
        direct, one_hop = inspect_fields(dex, base, desc)
        all_one_hop.update(one_hop)
        model_results[model] = {
            "direct": direct,
            "one_hop_type_count": len(one_hop),
            "one_hop_defined_type_count": sum(1 for x in one_hop if x in class_defs),
            "one_hop_version_field_name_string_count": 0,
            "one_hop_version_field_name_non_string_count": 0,
            "one_hop_version_annotation_string_count": 0,
            "one_hop_version_annotation_non_string_count": 0,
            "one_hop_edition_label_candidate_count": 0,
            "one_hop_version_id_label_candidate_count": 0,
            "one_hop_metadata_named_object_field_present": False,
        }
        for nested in one_hop:
            found = class_defs.get(nested)
            if not found:
                continue
            nested_dex, nested_base = found
            nested_result, _ = inspect_fields(nested_dex, nested_base, nested)
            for key in (
                "version_field_name_string_count",
                "version_field_name_non_string_count",
                "version_annotation_string_count",
                "version_annotation_non_string_count",
                "edition_label_candidate_count",
                "version_id_label_candidate_count",
            ):
                target = "one_hop_" + key
                model_results[model][target] += nested_result[key]
            model_results[model]["one_hop_metadata_named_object_field_present"] |= nested_result["metadata_named_object_field_present"]

    track = model_results["track"]
    album = model_results["album"]
    track_version_candidate = (
        track["direct"]["version_field_name_string_count"]
        + track["direct"]["version_annotation_string_count"]
        + track["one_hop_version_field_name_string_count"]
        + track["one_hop_version_annotation_string_count"]
    ) > 0
    album_version_candidate = (
        album["direct"]["version_field_name_string_count"]
        + album["direct"]["version_annotation_string_count"]
        + album["one_hop_version_field_name_string_count"]
        + album["one_hop_version_annotation_string_count"]
    ) > 0
    return {
        "dex_count": dex_count,
        "models": model_results,
        "track_version_string_candidate_present": track_version_candidate,
        "album_version_string_candidate_present": album_version_candidate,
        "track_version_field_directly_on_track": (
            track["direct"]["version_field_name_string_count"]
            + track["direct"]["version_annotation_string_count"]
        ) > 0,
        "track_version_only_in_one_hop": (
            not track["track_version_field_directly_on_track"]
            if "track_version_field_directly_on_track" in track
            else (
                track["one_hop_version_field_name_string_count"]
                + track["one_hop_version_annotation_string_count"] > 0
                and track["direct"]["version_field_name_string_count"]
                + track["direct"]["version_annotation_string_count"] == 0
            )
        ),
        "publisher_edition_id_equivalence_proven": False,
        "current_track_source_binding_proven_by_this_scan": False,
        "raw_field_names_or_values_exported": False,
    }


def run(xapk):
    if os.getenv("GITHUB_ACTIONS") != "true" or os.getenv("GITHUB_REPOSITORY") != "manufact-test/nomusic":
        raise RuntimeError("VERSION_AUDIT_EPHEMERAL_GITHUB_ONLY")
    if xapk.stat().st_size != trusted.PINNED_XAPK_BYTES or trusted.sha256_file(xapk) != trusted.PINNED_XAPK_SHA256:
        raise ValueError("VERSION_PUBLISHER_SIGNED_XAPK_HASH_DRIFT")
    with tempfile.TemporaryDirectory(prefix="celikom-track-version-") as tmp:
        splits = audit.unbundle_candidate(xapk, Path(tmp))
        if len(splits) != 16 or audit.verify_split_set(splits).get("verified_issuer_signed_splits") != 16:
            raise ValueError("VERSION_ISSUER_SIGNED_16_SPLITS_REQUIRED")
        base = [x for x in splits if not trusted.package_metadata(x).get("split")]
        if len(base) != 1 or trusted.sha256_file(base[0]) != trusted.PINNED_BASE_APK_SHA256:
            raise ValueError("VERSION_SIGNED_BASE_HASH_DRIFT")
        return scan(splits)


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("--xapk", required=True, type=Path)
    args = parser.parse_args()
    try:
        print(json.dumps(run(args.xapk), sort_keys=True))
    except Exception as error:
        print(json.dumps({
            "verdict": "VERSION_STATIC_SCAN_FAILED",
            "error_type": type(error).__name__,
            "publisher_edition_id_equivalence_proven": False,
        }, sort_keys=True))
        raise SystemExit(2)
