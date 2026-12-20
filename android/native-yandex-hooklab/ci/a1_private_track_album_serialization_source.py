#!/usr/bin/env python3
"""Exact Track/Album JSON-serializer source audit for signed Yandex #120.

This is a one-hop audit of the two already-established original model classes.
It looks only for serializer/deserializer code that constructs those exact
models and references a JSON serialization API, then classifies whitelisted
semantic JSON labels in that same adapter class.

It does not scan adjacent product objects, infer publisher semantics from
unrelated strings, inspect account/session data, export vendor names/values,
or change playback code.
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

audit = trusted.audit
MODELS = {
    "track": "Lru/yandex/music/data/audio/o;",
    "album": "Lru/yandex/music/data/audio/Album;",
}
SOURCE_ROLE_OWNERS = {
    "LGp0;": "TRACK_CREATOR",
    "LFp0;": "TRACK_CONTINUATION",
    "LDp0;": "TRACK_FLOW",
    "LcA9;": "PLAYER_SOURCE_SETTER",
    "LRAa;": "DESCRIPTOR_CONTINUATION",
    "Lcom/yandex/music/shared/player/download2/o;": "DESCRIPTOR_BUILDER",
    MODELS["track"]: "TRACK_MODEL",
    "LiLb;": "MEDIA_SOURCE",
    "LlLb;": "CHILD_FACTORY",
    "LOf6;": "CHILD_ITEM",
}
JSON_PREFIXES = (
    "Lcom/squareup/moshi/",
    "Lcom/google/gson/",
    "Lcom/fasterxml/jackson/",
    "Lkotlinx/serialization/",
    "Lorg/json/",
    "Landroid/util/JsonReader;",
)
JSON_SIGNATURE_MARKERS = (
    "JsonReader", "JsonWriter", "JsonAdapter", "TypeAdapter",
    "KSerializer", "Decoder;", "Encoder;", "JsonParser", "JsonGenerator",
)
LABELS = {
    "id", "trackid", "realid", "albumid", "editionid", "edition",
    "versionid", "version", "albums", "duration", "durationms",
    "durationmillis", "durationus", "durationseconds", "length",
    "lengthms", "lengthus",
}
MAX_MODEL_ADAPTER_CLASSES = 64
MAX_METHODS = 40000
MAX_CLASS_STRINGS = 512
DEX_CONST_STRING = 0x1a
DEX_CONST_STRING_JUMBO = 0x1b


def normalize_label(value: str) -> str:
    return re.sub(r"[^a-z0-9]", "", value.lower()) if isinstance(value, str) else ""


def const_string_index(opcode: int, words):
    if opcode == DEX_CONST_STRING and len(words) >= 2:
        return words[1]
    if opcode == DEX_CONST_STRING_JUMBO and len(words) >= 3:
        return words[1] | (words[2] << 16)
    return None


def is_json_descriptor(value: str) -> bool:
    return isinstance(value, str) and any(value.startswith(prefix) for prefix in JSON_PREFIXES)


def has_json_signature(signature: str) -> bool:
    return isinstance(signature, str) and any(marker in signature for marker in JSON_SIGNATURE_MARKERS)


def model_for_constructor(target):
    if target[1] != "<init>":
        return None
    for model, descriptor in MODELS.items():
        if target[0] == descriptor:
            return model
    return None


def classify_labels(model: str, labels):
    labels = {normalize_label(value) for value in labels}
    if model == "track":
        return {
            "track_id_label_present": bool(labels.intersection({"id", "trackid", "realid"})),
            "track_album_list_label_present": "albums" in labels,
            "track_edition_id_label_present": bool(labels.intersection({"editionid", "versionid"})),
            "track_version_text_label_present": bool(labels.intersection({"edition", "version"})),
            "track_duration_label_present": bool(labels.intersection({
                "duration", "durationms", "durationmillis", "durationus",
                "durationseconds", "length", "lengthms", "lengthus"})),
        }
    return {
        "album_id_label_present": bool(labels.intersection({"id", "albumid"})),
        "album_edition_id_label_present": bool(labels.intersection({"editionid", "versionid"})),
        "album_version_text_label_present": bool(labels.intersection({"edition", "version"})),
    }


def inspect_dexes(dexes):
    classes = {}
    method_rows = []
    method_count = 0
    for dex_index, dex in enumerate(dexes):
        for method, _flags, code_offset in audit.method_definitions_with_flags(dex):
            owner = method[0]
            # Exact publisher model/adapter namespace only. Generated adapters
            # for these two models live with Yandex's original data classes.
            if not owner.startswith(("Lru/yandex/", "Lcom/yandex/")):
                continue
            method_count += 1
            if method_count > MAX_METHODS:
                raise ValueError("TRACK_ALBUM_SERIALIZER_METHOD_BOUND")
            if not code_offset:
                continue
            row = classes.setdefault(owner, {
                "json_api_ref_count": 0,
                "model_constructor_calls": {"track": 0, "album": 0},
                "semantic_labels": set(),
                "json_methods": set(),
                "serializer_methods": {"track": set(), "album": set()},
                "serializer_same_method": {"track": 0, "album": 0},
            })
            has_json = has_json_signature(method[2])
            constructed = set()
            local_labels = set()
            for _pc, opcode, words in audit.instructions(dex, code_offset):
                if opcode in audit.INVOKES:
                    target = dex.method(words[1])
                    if is_json_descriptor(target[0]):
                        has_json = True
                    model = model_for_constructor(target)
                    if model:
                        constructed.add(model)
                index = const_string_index(opcode, words)
                if index is not None:
                    label = normalize_label(dex.string(index))
                    if label in LABELS:
                        local_labels.add(label)
            if has_json:
                row["json_api_ref_count"] += 1
                row["json_methods"].add(method)
            for model in constructed:
                row["model_constructor_calls"][model] += 1
                row["serializer_methods"][model].add(method)
                if has_json:
                    row["serializer_same_method"][model] += 1
            if has_json or constructed:
                row["semantic_labels"].update(local_labels)
                method_rows.append((dex_index, method, has_json, constructed))

    candidates = {"track": {}, "album": {}}
    for owner, row in classes.items():
        for model in ("track", "album"):
            if row["model_constructor_calls"][model] <= 0 or row["json_api_ref_count"] <= 0:
                continue
            if len(candidates[model]) >= MAX_MODEL_ADAPTER_CLASSES:
                raise ValueError("TRACK_ALBUM_SERIALIZER_CLASS_BOUND")
            candidates[model][owner] = row

    serializer_targets = set()
    for model in ("track", "album"):
        for owner, row in candidates[model].items():
            for method in row["json_methods"]:
                serializer_targets.add(method)

    direct_callers = {target: set() for target in serializer_targets}
    for dex in dexes:
        for caller, _flags, code_offset in audit.method_definitions_with_flags(dex):
            if caller[0] not in SOURCE_ROLE_OWNERS or not code_offset:
                continue
            for _pc, opcode, words in audit.instructions(dex, code_offset):
                if opcode not in audit.INVOKES:
                    continue
                target = dex.method(words[1])
                if target in direct_callers:
                    direct_callers[target].add(caller)

    def model_summary(model):
        model_classes = candidates[model]
        labels = set()
        json_ref_count = 0
        constructor_calls = 0
        same_method = 0
        adapter_methods = set()
        caller_roles = set()
        caller_other = 0
        for owner, row in model_classes.items():
            labels.update(row["semantic_labels"])
            json_ref_count += row["json_api_ref_count"]
            constructor_calls += row["model_constructor_calls"][model]
            same_method += row["serializer_same_method"][model]
            adapter_methods.update(row["json_methods"])
        for method in adapter_methods:
            for caller in direct_callers.get(method, ()):
                role = SOURCE_ROLE_OWNERS.get(caller[0])
                if role:
                    caller_roles.add((method, caller, role))
                else:
                    caller_other += 1
        return {
            "serializer_candidate_class_count": len(model_classes),
            "json_api_method_count_in_candidate_classes": json_ref_count,
            "exact_model_constructor_call_count": constructor_calls,
            "constructor_and_json_api_same_method_count": same_method,
            "direct_known_source_role_caller_count": len(caller_roles),
            "direct_other_caller_count": caller_other,
            "whitelisted_json_label_categories": sorted(labels),
            **classify_labels(model, labels),
        }

    track = model_summary("track")
    album = model_summary("album")
    summary = {
        "signed_dex_count": len(dexes),
        "exact_track_model_descriptor_definition_count": sum(
            1 for dex in dexes for index in range(dex.class_count)
            if dex.descriptor(dex.u32(dex.class_offset + index * 32)) == MODELS["track"]),
        "exact_album_model_descriptor_definition_count": sum(
            1 for dex in dexes for index in range(dex.class_count)
            if dex.descriptor(dex.u32(dex.class_offset + index * 32)) == MODELS["album"]),
        "track_model_serializer": track,
        "album_model_serializer": album,
        "publisher_album_id_semantics_proven": False,
        "publisher_edition_id_semantics_proven": False,
        "publisher_original_duration_semantics_proven": False,
        "same_original_source_setter_generation_proven_by_static_serializer_audit": False,
        "private_vendor_class_method_field_names_and_values_disclosed": False,
        "verdict": (
            "EXACT_MODEL_SERIALIZER_HAS_ID_EDITION_OR_DURATION_LABEL_CANDIDATES"
            if (track["track_edition_id_label_present"]
                or track["track_duration_label_present"]
                or album["album_id_label_present"])
            else "NO_EXACT_TRACK_ALBUM_SERIALIZER_SEMANTIC_LABEL_CANDIDATE"
        ),
    }
    return summary


def parse_signed_archive(xapk: Path):
    if os.environ.get("GITHUB_ACTIONS") != "true" or os.environ.get(
            "GITHUB_REPOSITORY") != "manufact-test/nomusic":
        raise RuntimeError("TRACK_ALBUM_SERIALIZER_PRIVATE_CI_ONLY")
    if not xapk.is_file() or xapk.stat().st_size != trusted.PINNED_XAPK_BYTES:
        raise ValueError("TRACK_ALBUM_SERIALIZER_PINNED_XAPK_SIZE")
    if trusted.sha256_file(xapk) != trusted.PINNED_XAPK_SHA256:
        raise ValueError("TRACK_ALBUM_SERIALIZER_PINNED_XAPK_HASH")
    with tempfile.TemporaryDirectory(prefix="celikom-track-album-serializer-") as tmp:
        splits = audit.unbundle_candidate(xapk, Path(tmp))
        if len(splits) != 16:
            raise ValueError("TRACK_ALBUM_SERIALIZER_SIGNED_16_SPLITS_REQUIRED")
        verified = audit.verify_split_set(splits)
        if verified.get("verified_issuer_signed_splits") != 16:
            raise ValueError("TRACK_ALBUM_SERIALIZER_PUBLISHER_SIGNATURE_REQUIRED")
        bases = []
        dexes = []
        for apk in splits:
            metadata = trusted.package_metadata(apk)
            if (metadata.get("name") != trusted.EXPECTED_PACKAGE
                    or metadata.get("versionCode") != trusted.EXPECTED_VERSION_CODE):
                raise ValueError("TRACK_ALBUM_SERIALIZER_SIGNED_PACKAGE_VERSION")
            if not metadata.get("split"):
                bases.append(apk)
            with zipfile.ZipFile(apk) as archive:
                for member in archive.infolist():
                    if not re.fullmatch(r"classes[0-9]*\.dex", member.filename):
                        continue
                    if member.file_size > audit.DEX_MAX:
                        raise ValueError("TRACK_ALBUM_SERIALIZER_DEX_SIZE_LIMIT")
                    dexes.append(audit.Dex(archive.read(member.filename)))
        if len(bases) != 1 or trusted.sha256_file(bases[0]) != trusted.PINNED_BASE_APK_SHA256:
            raise ValueError("TRACK_ALBUM_SERIALIZER_SIGNED_BASE_REQUIRED")
        if len(dexes) != 6:
            raise ValueError("TRACK_ALBUM_SERIALIZER_EXACT_SIX_DEX_REQUIRED")
        return inspect_dexes(dexes)


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--xapk", required=True, type=Path)
    args = parser.parse_args()
    summary = parse_signed_archive(args.xapk)
    print("A1_SIGNED_TRACK_ALBUM_SERIALIZER=" + json.dumps(summary, sort_keys=True))
    if os.environ.get("GITHUB_STEP_SUMMARY"):
        with open(os.environ["GITHUB_STEP_SUMMARY"], "a", encoding="utf-8") as output:
            output.write("\n### Exact signed #120 Track/Album serializer source\n\n")
            for model_name in ("track_model_serializer", "album_model_serializer"):
                output.write(f"**{model_name}**\n\n")
                output.write("| Check | Result |\n|---|---:|\n")
                for key, value in summary[model_name].items():
                    if isinstance(value, (str, int, bool)):
                        output.write(f"| {key} | {value} |\n")
                output.write("\n")
            output.write("This audit identifies serializer label candidates only; it does not mint a publisher receipt.\n")


if __name__ == "__main__":
    main()
