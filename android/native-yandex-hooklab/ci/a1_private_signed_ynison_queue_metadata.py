#!/usr/bin/env python3
"""Bounded read-only scan of exact publisher queue identity labels in signed #120.

This is a static candidate census only. It does not use Ynison network access,
OAuth, a live device, playback commands, or any account data. It never exports
obfuscated class/field/method names or values from the publisher APK.
"""
from __future__ import annotations

import argparse
import hashlib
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

SERIALIZATION_ANNOTATIONS = {
    "Lcom/google/gson/annotations/SerializedName;",
    "Lcom/squareup/moshi/Json;",
    "Lcom/fasterxml/jackson/annotation/JsonProperty;",
    "Lkotlinx/serialization/SerialName;",
}
LABELS = {
    "id", "trackid", "realid", "albumid", "editionid",
    "playableid", "albumidoptional", "tracksourcekey",
    "durationms", "versionid",
}
SOURCE_ROLES = {
    "LGp0;": "TRACK_CREATOR",
    "LFp0;": "TRACK_CONTINUATION",
    "LDp0;": "TRACK_FLOW",
    "LcA9;": "PLAYER_SOURCE_SETTER",
    "LRAa;": "DESCRIPTOR_CONTINUATION",
    "Lcom/yandex/music/shared/player/download2/o;": "DESCRIPTOR_BUILDER",
    "Lru/yandex/music/data/audio/o;": "TRACK_MODEL",
    "Lru/yandex/music/data/audio/Album;": "ALBUM_MODEL",
    "LiLb;": "MEDIA_SOURCE",
    "LlLb;": "CHILD_FACTORY",
    "LOf6;": "CHILD_ITEM",
}
MAX_FIELDS = 4096
MAX_ANNOTATIONS = 24
MAX_CLASSES = 100000
MAX_METHODS_PER_CLASS = 100000


def canonical_label(value):
    if not isinstance(value, str):
        return None
    normal = re.sub(r"[_-]", "", value.lower())
    return normal if normal in LABELS else None


def field_annotation_labels(dex, set_offset):
    if not set_offset:
        return set()
    count = dex.u32(set_offset)
    if count > MAX_ANNOTATIONS:
        raise ValueError("QUEUE_IDENTITY_ANNOTATION_LIMIT")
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
            raise ValueError("QUEUE_IDENTITY_ANNOTATION_PAIR_LIMIT")
        for _ in range(pairs):
            key_idx, pos = uleb(dex, pos)
            value, pos = _encoded_value(dex, pos)
            if is_serialized and dex.string(key_idx) in ("value", "name"):
                label = canonical_label(value)
                if label:
                    labels.add(label)
    return labels


def read_class_data(dex, desc, class_data_off, include_methods):
    if not class_data_off:
        return [], []
    nstatic, pos = uleb(dex, class_data_off)
    ninstance, pos = uleb(dex, pos)
    ndirect, pos = uleb(dex, pos)
    nvirtual, pos = uleb(dex, pos)
    if max(nstatic, ninstance) > MAX_FIELDS:
        return None, []
    if not include_methods:
        methods = []
    else:
        if max(ndirect, nvirtual) > MAX_METHODS_PER_CLASS:
            return None, []
        methods = []
    fields = []
    for count in (nstatic, ninstance):
        previous = 0
        for _ in range(count):
            delta, pos = uleb(dex, pos)
            previous += delta
            _, pos = uleb(dex, pos)
            owner, name, typ = audit.field_id(dex, previous)
            if owner != desc:
                raise ValueError("QUEUE_IDENTITY_FIELD_OWNER_DRIFT")
            fields.append((previous, name, typ))
    if include_methods:
        for count in (ndirect, nvirtual):
            previous = 0
            for _ in range(count):
                delta, pos = uleb(dex, pos)
                previous += delta
                flags, pos = uleb(dex, pos)
                code_off, pos = uleb(dex, pos)
                owner, name, signature = dex.method(previous)
                if owner != desc:
                    raise ValueError("QUEUE_IDENTITY_METHOD_OWNER_DRIFT")
                methods.append((owner, name, signature, flags, code_off))
    return fields, methods


def scan_dex(dex):
    if dex.class_count > MAX_CLASSES:
        raise ValueError("QUEUE_IDENTITY_DEX_CLASS_LIMIT")
    class_labels = {}
    candidate_fields = {}
    methods_by_role = {role: [] for role in set(SOURCE_ROLES.values())}
    label_strings = set()
    skipped_large_classes = 0
    malformed_source_methods = 0

    for i in range(dex.string_count):
        try:
            label = canonical_label(dex.string(i))
        except Exception:
            label = None
        if label:
            label_strings.add(label)

    for i in range(dex.class_count):
        base = dex.class_offset + i * 32
        desc = dex.descriptor(dex.u32(base))
        role = SOURCE_ROLES.get(desc)
        fields, methods = read_class_data(
            dex, desc, dex.u32(base + 24), role is not None)
        if fields is None:
            skipped_large_classes += 1
            continue
        labels = set()
        local_fields = {idx for idx, _, _ in fields}
        annotation_off = dex.u32(base + 20)
        if annotation_off:
            nf = dex.u32(annotation_off + 4)
            nm = dex.u32(annotation_off + 8)
            np = dex.u32(annotation_off + 12)
            if max(nf, nm, np) > 2000:
                raise ValueError("QUEUE_IDENTITY_ANNOTATION_DIRECTORY_LIMIT")
            for j in range(nf):
                field_idx = dex.u32(annotation_off + 16 + j * 8)
                set_off = dex.u32(annotation_off + 20 + j * 8)
                if field_idx not in local_fields:
                    continue
                labels.update(field_annotation_labels(dex, set_off))
        for field_idx, name, _typ in fields:
            label = canonical_label(name)
            if label:
                labels.add(label)
                candidate_fields.setdefault(field_idx, set()).add(label)
        if labels:
            class_labels[desc] = labels
            # Map only field indices that have a whitelisted semantic label.
            for field_idx, name, _typ in fields:
                field_labels = set()
                label = canonical_label(name)
                if label:
                    field_labels.add(label)
                if annotation_off:
                    nf = dex.u32(annotation_off + 4)
                    for j in range(nf):
                        if dex.u32(annotation_off + 16 + j * 8) == field_idx:
                            field_labels.update(field_annotation_labels(
                                dex, dex.u32(annotation_off + 20 + j * 8)))
                            break
                if field_labels:
                    candidate_fields.setdefault(field_idx, set()).update(field_labels)

        if role:
            methods_by_role[role].extend(methods)

    # Count direct field reads and method-signature links from exact existing
    # source roles to any class with whitelisted publisher identity fields.
    source_field_reads = {role: 0 for role in methods_by_role}
    source_type_links = {role: 0 for role in methods_by_role}
    candidate_owners = set(class_labels)
    for role, methods in methods_by_role.items():
        for owner, name, signature, _flags, code_off in methods:
            try:
                params = audit.parse_types(signature)
                ret = signature.rsplit(")", 1)[-1]
                if any(t in candidate_owners for t in params) or ret in candidate_owners:
                    source_type_links[role] += 1
            except Exception:
                malformed_source_methods += 1
            if not code_off:
                continue
            try:
                ins = audit.instructions(dex, code_off)
                for _pc, op, words in ins:
                    if 0x52 <= op <= 0x58 and words[1] in candidate_fields:
                        source_field_reads[role] += 1
            except Exception:
                malformed_source_methods += 1

    all_labels = set().union(*class_labels.values()) if class_labels else set()
    queue_pair_classes = sum(
        1 for labels in class_labels.values()
        if {"playableid", "albumidoptional"} <= labels
    )
    complete_receipt_classes = sum(
        1 for labels in class_labels.values()
        if {"trackid", "albumid", "editionid", "durationms"} <= labels
    )
    playable_receipt_classes = sum(
        1 for labels in class_labels.values()
        if {"playableid", "albumidoptional", "editionid", "durationms"} <= labels
    )
    return {
        "candidate_class_count": len(class_labels),
        "queue_track_album_pair_class_count": queue_pair_classes,
        "track_album_edition_duration_class_count": complete_receipt_classes,
        "playable_album_edition_duration_class_count": playable_receipt_classes,
        "label_string_presence": {label: label in label_strings for label in sorted(LABELS)},
        "source_role_field_read_counts": source_field_reads,
        "source_role_type_link_counts": source_type_links,
        "any_edition_field_candidate": "editionid" in all_labels,
        "any_duration_field_candidate": "durationms" in all_labels,
        "source_role_reads_any_candidate_field": any(source_field_reads.values()),
        "source_role_links_any_candidate_type": any(source_type_links.values()),
        "skipped_large_classes": skipped_large_classes,
        "malformed_source_methods": malformed_source_methods,
    }


def scan(splits):
    total = {
        "candidate_class_count": 0,
        "queue_track_album_pair_class_count": 0,
        "track_album_edition_duration_class_count": 0,
        "playable_album_edition_duration_class_count": 0,
        "label_string_presence": {label: False for label in sorted(LABELS)},
        "source_role_field_read_counts": {role: 0 for role in set(SOURCE_ROLES.values())},
        "source_role_type_link_counts": {role: 0 for role in set(SOURCE_ROLES.values())},
        "any_edition_field_candidate": False,
        "any_duration_field_candidate": False,
        "source_role_reads_any_candidate_field": False,
        "source_role_links_any_candidate_type": False,
        "skipped_large_classes": 0,
        "malformed_source_methods": 0,
    }
    dex_count = 0
    for apk in splits:
        with zipfile.ZipFile(apk) as z:
            for item in z.infolist():
                if not re.fullmatch(r"classes\d*\.dex", item.filename):
                    continue
                dex_count += 1
                result = scan_dex(audit.Dex(z.read(item.filename)))
                for key in ("candidate_class_count", "queue_track_album_pair_class_count",
                            "track_album_edition_duration_class_count",
                            "playable_album_edition_duration_class_count"):
                    total[key] += result[key]
                for label, present in result["label_string_presence"].items():
                    total["label_string_presence"][label] |= present
                for role, count in result["source_role_field_read_counts"].items():
                    total["source_role_field_read_counts"][role] += count
                for role, count in result["source_role_type_link_counts"].items():
                    total["source_role_type_link_counts"][role] += count
                for key in ("any_edition_field_candidate", "any_duration_field_candidate",
                            "source_role_reads_any_candidate_field",
                            "source_role_links_any_candidate_type"):
                    total[key] |= result[key]
                total["skipped_large_classes"] += result["skipped_large_classes"]
                total["malformed_source_methods"] += result["malformed_source_methods"]
    total["dex_count"] = dex_count
    total["verdict"] = (
        "SIGNED_QUEUE_COMPLETE_IDENTITY_CANDIDATE_STATIC_ONLY"
        if (total["track_album_edition_duration_class_count"]
            or total["playable_album_edition_duration_class_count"])
        else "SIGNED_QUEUE_IDENTITY_INCOMPLETE_OR_NOT_LINKED_TO_SOURCE"
    )
    total.update({
        "scan_incomplete": bool(total["skipped_large_classes"] or total["malformed_source_methods"]),
        "exact_original_source_generation_binding_proven": False,
        "current_selected_period_binding_proven": False,
        "runtime_publisher_receipt_proven": False,
        "replacement_connected": False,
        "raw_vendor_names_or_values_exported": False,
    })
    return total


def run(xapk):
    if os.getenv("GITHUB_ACTIONS") != "true" or os.getenv("GITHUB_REPOSITORY") != "manufact-test/nomusic":
        raise RuntimeError("QUEUE_IDENTITY_EPHEMERAL_GITHUB_ONLY")
    if (xapk.stat().st_size != trusted.PINNED_XAPK_BYTES
            or trusted.sha256_file(xapk) != trusted.PINNED_XAPK_SHA256):
        raise ValueError("QUEUE_IDENTITY_PUBLISHER_SIGNED_XAPK_HASH_DRIFT")
    with tempfile.TemporaryDirectory(prefix="celikom-queue-identity-") as tmp:
        splits = audit.unbundle_candidate(xapk, Path(tmp))
        if len(splits) != 16 or audit.verify_split_set(splits).get("verified_issuer_signed_splits") != 16:
            raise ValueError("QUEUE_IDENTITY_ISSUER_SIGNED_16_SPLITS_REQUIRED")
        base = [x for x in splits if not trusted.package_metadata(x).get("split")]
        if len(base) != 1 or trusted.sha256_file(base[0]) != trusted.PINNED_BASE_APK_SHA256:
            raise ValueError("QUEUE_IDENTITY_SIGNED_BASE_HASH_DRIFT")
        return scan(splits)


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("--xapk", required=True, type=Path)
    args = parser.parse_args()
    try:
        print(json.dumps(run(args.xapk), sort_keys=True))
    except Exception as error:
        print(json.dumps({
            "verdict": "SIGNED_QUEUE_IDENTITY_STATIC_SCAN_FAILED",
            "error_type": type(error).__name__,
            "replacement_connected": False,
            "raw_vendor_names_or_values_exported": False,
        }, sort_keys=True))
        raise SystemExit(2)
