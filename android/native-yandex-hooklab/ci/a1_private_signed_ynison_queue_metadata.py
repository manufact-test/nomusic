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
from trace_native_callers import uleb, method_definitions, invoked_method_indexes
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
MEDIA_ITEM_TYPES = {
    "Landroidx/media3/common/MediaItem;": "MEDIA_ITEM",
    "Landroidx/media3/common/MediaItem$Builder;": "MEDIA_ITEM_BUILDER",
    "Landroidx/media3/common/MediaMetadata;": "MEDIA_METADATA",
    "Landroidx/media3/common/MediaMetadata$Builder;": "MEDIA_METADATA_BUILDER",
    "Landroidx/media3/common/MediaItem$LocalConfiguration;": "MEDIA_ITEM_LOCAL_CONFIGURATION",
}
MAX_FIELDS = 4096
MAX_ANNOTATIONS = 24
MAX_CLASSES = 100000
MAX_METHODS_PER_CLASS = 100000
QUEUE_PAIR_LABELS = {"playableid", "albumidoptional"}
QUEUE_STRUCTURE_LABELS = {
    "playabletype", "trackinfo", "tracksourcekey", "batchidoptional",
    "currentplayableindex", "playablelist", "playerqueue", "playerstate",
    "status", "progressms", "tracksources", "phonotekasource",
    "entityoptions", "wavequeue", "liveplayableindex", "entityid",
    "entitytype", "navigationidoptional", "playbackactionidoptional",
    "shuffleoptional", "fromoptional", "initialentityoptional",
    "recommendedplayablelist", "artistid", "playlistid",
}
SCHEMA_ROLE_LABELS = {
    "PLAYABLE": {"playableid", "albumidoptional"},
    "TRACK_INFO": {"tracksourcekey"},
    "PLAYER_QUEUE": {"currentplayableindex", "playablelist"},
    "PLAYER_STATE": {"playerqueue", "status"},
    "PLAYING_STATUS": {"durationms", "progressms"},
    "QUEUE_WRAPPER": {"wavequeue"},
    "WAVE_QUEUE": {"liveplayableindex", "entityoptions"},
    "ENTITY_OPTIONS": {"tracksources"},
    "TRACK_SOURCE_ENTRY": {"phonotekasource"},
    "PHONOTEKA_SOURCE": {"albumid", "artistid", "playlistid"},
}
PRIMITIVE_TYPES = {"Z", "B", "C", "S", "I", "J", "F", "D"}
BOXED_NUMERIC_TYPES = {
    "Ljava/lang/Long;", "Ljava/lang/Integer;", "Ljava/lang/Short;",
    "Ljava/lang/Byte;", "Ljava/lang/Double;", "Ljava/lang/Float;",
}


def object_descriptor(value):
    while isinstance(value, str) and value.startswith("["):
        value = value[1:]
    return value if isinstance(value, str) and value.startswith("L") and value.endswith(";") else None


def descriptor_category(value):
    if value == "Ljava/lang/String;":
        return "string"
    if value in BOXED_NUMERIC_TYPES:
        return "boxed_numeric"
    if value in PRIMITIVE_TYPES:
        return "primitive"
    if isinstance(value, str) and value.startswith("["):
        return "array"
    if object_descriptor(value):
        return "object"
    return "unknown"


def class_category(desc):
    for owner, role in SOURCE_ROLES.items():
        if desc == owner:
            return role
    if desc.startswith("Lru/yandex/music/data/"):
        return "YANDEX_MUSIC_DATA"
    if desc.startswith(("Lru/yandex/music/shared/player/", "Lcom/yandex/music/shared/player/")):
        return "YANDEX_MUSIC_PLAYER"
    if desc.startswith(("Lretrofit2/", "Lokhttp3/", "Lokio/", "Lcom/squareup/")):
        return "NETWORK_LIBRARY"
    if desc.startswith(("Landroidx/media3/", "Lcom/google/android/exoplayer2/")):
        return "MEDIA3"
    if desc.startswith(("Landroid/", "Ljava/", "Ljavax/", "Lkotlin/")):
        return "PLATFORM"
    if desc.startswith(("Lru/yandex/music/", "Lcom/yandex/music/")):
        return "YANDEX_MUSIC_OTHER"
    return "OTHER"


def add_count(mapping, key):
    mapping[key] = mapping.get(key, 0) + 1


def canonical_label(value, allowed=LABELS):
    if not isinstance(value, str):
        return None
    normal = re.sub(r"[_-]", "", value.lower())
    return normal if normal in allowed else None


def canonical_queue_label(value):
    return canonical_label(value, QUEUE_STRUCTURE_LABELS)


def field_annotation_labels(dex, set_offset, allowed=LABELS):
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
                label = canonical_label(value, allowed)
                if label:
                    labels.add(label)
    return labels


def encoded_value_strings(dex, offset, depth=0):
    if depth > 10:
        raise ValueError("QUEUE_SIGNATURE_VALUE_DEPTH")
    dex.bounds(offset, 1)
    code = dex.data[offset]
    offset += 1
    value_type, arg = code & 31, code >> 5
    width = arg + 1
    if value_type in (0x00, 0x02, 0x03, 0x04, 0x06, 0x10, 0x11,
                      0x15, 0x16, 0x17, 0x18, 0x19, 0x1a, 0x1b):
        dex.bounds(offset, width)
        value = int.from_bytes(dex.data[offset:offset + width], "little")
        offset += width
        return ([dex.string(value)] if value_type == 0x17 else []), offset
    if value_type in (0x1e, 0x1f):
        return [], offset
    if value_type == 0x1c:
        size, offset = uleb(dex, offset)
        if size > 512:
            raise ValueError("QUEUE_SIGNATURE_ARRAY_LIMIT")
        values = []
        for _ in range(size):
            nested, offset = encoded_value_strings(dex, offset, depth + 1)
            values.extend(nested)
        return values, offset
    if value_type == 0x1d:
        _type_idx, offset = uleb(dex, offset)
        size, offset = uleb(dex, offset)
        if size > 128:
            raise ValueError("QUEUE_SIGNATURE_ANNOTATION_LIMIT")
        values = []
        for _ in range(size):
            _key_idx, offset = uleb(dex, offset)
            nested, offset = encoded_value_strings(dex, offset, depth + 1)
            values.extend(nested)
        return values, offset
    raise ValueError("QUEUE_SIGNATURE_VALUE_TYPE")


def field_signature_descriptors(dex, set_offset):
    if not set_offset:
        return set()
    count = dex.u32(set_offset)
    if count > MAX_ANNOTATIONS:
        raise ValueError("QUEUE_SIGNATURE_ANNOTATION_SET_LIMIT")
    descriptors = set()
    for i in range(count):
        off = dex.u32(set_offset + 4 + i * 4)
        if not off:
            continue
        dex.bounds(off, 2)
        annotation_type_idx, pos = uleb(dex, off + 1)
        is_signature = dex.descriptor(annotation_type_idx) == "Ldalvik/annotation/Signature;"
        pairs, pos = uleb(dex, pos)
        if pairs > MAX_ANNOTATIONS:
            raise ValueError("QUEUE_SIGNATURE_PAIR_LIMIT")
        for _ in range(pairs):
            key_idx, pos = uleb(dex, pos)
            if is_signature and dex.string(key_idx) == "value":
                values, pos = encoded_value_strings(dex, pos)
                joined = "".join(values)
                descriptors.update(re.findall(r"L[^;<>]+;", joined))
            else:
                _value, pos = _encoded_value(dex, pos)
    return descriptors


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
    class_fields = {}
    class_field_labels = {}
    class_queue_labels = {}
    class_field_signature_descs = {}
    candidate_fields = {}
    methods_by_role = {role: [] for role in set(SOURCE_ROLES.values())}
    label_strings = set()
    queue_label_strings = set()
    skipped_large_classes = 0
    malformed_source_methods = 0

    for i in range(dex.string_count):
        try:
            label = canonical_label(dex.string(i))
        except Exception:
            label = None
        if label:
            label_strings.add(label)
        try:
            queue_label = canonical_queue_label(dex.string(i))
        except Exception:
            queue_label = None
        if queue_label:
            queue_label_strings.add(queue_label)

    for i in range(dex.class_count):
        base = dex.class_offset + i * 32
        desc = dex.descriptor(dex.u32(base))
        role = SOURCE_ROLES.get(desc)
        fields, methods = read_class_data(
            dex, desc, dex.u32(base + 24), role is not None)
        if fields is None:
            skipped_large_classes += 1
            continue
        class_fields[desc] = fields
        labels = set()
        per_field_labels = {}
        local_fields = {idx for idx, _, _ in fields}
        annotation_off = dex.u32(base + 20)
        annotation_labels = {}
        annotation_queue_labels = {}
        annotation_signature_descs = {}
        if annotation_off:
            nf = dex.u32(annotation_off + 4)
            nm = dex.u32(annotation_off + 8)
            np = dex.u32(annotation_off + 12)
            if max(nf, nm, np) > 2000:
                raise ValueError("QUEUE_IDENTITY_ANNOTATION_DIRECTORY_LIMIT")
            for j in range(nf):
                field_idx = dex.u32(annotation_off + 16 + j * 8)
                set_off = dex.u32(annotation_off + 20 + j * 8)
                if field_idx in local_fields:
                    annotation_labels[field_idx] = field_annotation_labels(dex, set_off)
                    annotation_queue_labels[field_idx] = field_annotation_labels(
                        dex, set_off, QUEUE_STRUCTURE_LABELS)
                    annotation_signature_descs[field_idx] = field_signature_descriptors(
                        dex, set_off)
        queue_labels = set()
        per_field_queue_labels = {}
        per_field_signature_descs = {}
        for field_idx, name, _typ in fields:
            field_labels = set(annotation_labels.get(field_idx, set()))
            label = canonical_label(name)
            if label:
                field_labels.add(label)
            if field_labels:
                per_field_labels[field_idx] = field_labels
                labels.update(field_labels)
                candidate_fields.setdefault(field_idx, set()).update(field_labels)
            queue_field_labels = set(annotation_queue_labels.get(field_idx, set()))
            queue_name_label = canonical_queue_label(name)
            if queue_name_label:
                queue_field_labels.add(queue_name_label)
            if queue_field_labels:
                per_field_queue_labels[field_idx] = queue_field_labels
                queue_labels.update(queue_field_labels)
            signature_descs = annotation_signature_descs.get(field_idx, set())
            if signature_descs:
                per_field_signature_descs[field_idx] = signature_descs
        if labels:
            class_labels[desc] = labels
            class_field_labels[desc] = per_field_labels
        if queue_labels:
            class_queue_labels[desc] = queue_labels
        if per_field_signature_descs:
            class_field_signature_descs[desc] = per_field_signature_descs

        if role:
            methods_by_role[role].extend(methods)

    # Resolve the single concrete queue-pair class only. This follows its
    # immediate declared field types and direct references; it is not a DEX census.
    pair_descs = [
        desc for desc, labels in class_labels.items()
        if QUEUE_PAIR_LABELS <= labels
    ]
    queue_pair_details = []
    for pair_desc in pair_descs:
        fields = class_fields.get(pair_desc, [])
        field_type_categories = {}
        one_hop_types = set()
        pair_field_ids = set()
        for field_idx, _name, field_type in fields:
            pair_field_ids.add(field_idx)
            add_count(field_type_categories, descriptor_category(field_type))
            nested = object_descriptor(field_type)
            if nested and nested != pair_desc:
                one_hop_types.add(nested)
        one_hop_labels = set()
        one_hop_candidate_types = 0
        for nested in one_hop_types:
            nested_labels = class_labels.get(nested, set())
            if nested_labels:
                one_hop_candidate_types += 1
                one_hop_labels.update(nested_labels)
        pair_method_ids = set()
        pair_method_ref_count = 0
        pair_constructor_ref_count = 0
        signature_link_categories = {}
        for method_idx in range(dex.method_count):
            owner, method_name, signature = dex.method(method_idx)
            if owner == pair_desc:
                pair_method_ids.add(method_idx)
                pair_method_ref_count += 1
                if method_name == "<init>":
                    pair_constructor_ref_count += 1
            if pair_desc in signature:
                add_count(signature_link_categories, class_category(owner))
        incoming_field_type_categories = {}
        incoming_field_owners = set()
        for owner, owner_fields in class_fields.items():
            for _field_idx, _field_name, field_type in owner_fields:
                if object_descriptor(field_type) == pair_desc:
                    incoming_field_owners.add(owner)
                    add_count(incoming_field_type_categories, class_category(owner))
        parent_details = []
        for parent in incoming_field_owners:
            parent_fields = class_fields.get(parent, [])
            parent_type_categories = {}
            parent_source_field_types = {}
            for _field_idx, _field_name, field_type in parent_fields:
                add_count(parent_type_categories, descriptor_category(field_type))
                nested = object_descriptor(field_type)
                role = SOURCE_ROLES.get(nested)
                if role:
                    add_count(parent_source_field_types, role)
            parent_signature_source_types = {}
            for method_idx in range(dex.method_count):
                owner, _method_name, signature = dex.method(method_idx)
                if owner != parent:
                    continue
                for source_type, role in SOURCE_ROLES.items():
                    if source_type in signature:
                        add_count(parent_signature_source_types, role)
            parent_labels = class_labels.get(parent, set())
            parent_details.append({
                "class_category": class_category(parent),
                "field_type_categories": parent_type_categories,
                "field_label_presence": {
                    label: label in parent_labels for label in sorted(LABELS)
                },
                "source_role_field_type_links": parent_source_field_types,
                "source_role_signature_links": parent_signature_source_types,
                "direct_pair_field_owner": True,
            })
        callsite_categories = {}
        field_read_categories = {}
        field_write_categories = {}
        parent_source_callsite_categories = {}
        parent_direct_callsite_count = 0
        parent_direct_field_read_count = 0
        parent_direct_field_write_count = 0
        caller_method_count = 0
        direct_callsite_count = 0
        direct_field_read_count = 0
        direct_field_write_count = 0
        scan_anomalies = 0
        related_caller_owners = set()
        for caller_idx, code_off in method_definitions(dex):
            caller_owner = dex.method(caller_idx)[0]
            category = class_category(caller_owner)
            is_parent = caller_owner in incoming_field_owners
            saw_reference = False
            try:
                for target_idx, _pc, _opcode in invoked_method_indexes(dex, code_off):
                    target_owner = dex.method(target_idx)[0]
                    if target_idx in pair_method_ids:
                        direct_callsite_count += 1
                        add_count(callsite_categories, category)
                        saw_reference = True
                        if is_parent:
                            parent_direct_callsite_count += 1
                    target_role = SOURCE_ROLES.get(target_owner)
                    if is_parent and target_role:
                        add_count(parent_source_callsite_categories, target_role)
                for _pc, op, words in audit.instructions(dex, code_off):
                    if not (0x52 <= op <= 0x5f):
                        continue
                    if words[1] not in pair_field_ids:
                        continue
                    if 0x52 <= op <= 0x58:
                        direct_field_read_count += 1
                        add_count(field_read_categories, category)
                        if is_parent:
                            parent_direct_field_read_count += 1
                    else:
                        direct_field_write_count += 1
                        add_count(field_write_categories, category)
                        if is_parent:
                            parent_direct_field_write_count += 1
                    saw_reference = True
            except Exception:
                scan_anomalies += 1
            if saw_reference:
                caller_method_count += 1
                related_caller_owners.add(caller_owner)

        related_label_class_counts = {}
        related_source_field_type_links = {}
        related_mediaitem_field_type_links = {}
        related_source_signature_links = {}
        related_mediaitem_signature_links = {}
        related_source_callsite_categories = {}
        related_mediaitem_callsite_categories = {}
        for related_owner in related_caller_owners:
            related_labels = class_labels.get(related_owner, set())
            for label in related_labels:
                add_count(related_label_class_counts, label)
            for _field_idx, _field_name, field_type in class_fields.get(related_owner, []):
                nested = object_descriptor(field_type)
                source_role = SOURCE_ROLES.get(nested)
                media_role = MEDIA_ITEM_TYPES.get(nested)
                if source_role:
                    add_count(related_source_field_type_links, source_role)
                if media_role:
                    add_count(related_mediaitem_field_type_links, media_role)
        for method_idx in range(dex.method_count):
            owner, _method_name, signature = dex.method(method_idx)
            if owner not in related_caller_owners:
                continue
            for source_type, role in SOURCE_ROLES.items():
                if source_type in signature:
                    add_count(related_source_signature_links, role)
            for media_type, role in MEDIA_ITEM_TYPES.items():
                if media_type in signature:
                    add_count(related_mediaitem_signature_links, role)
        if related_caller_owners:
            for caller_idx, code_off in method_definitions(dex):
                caller_owner = dex.method(caller_idx)[0]
                if caller_owner not in related_caller_owners:
                    continue
                try:
                    for target_idx, _pc, _opcode in invoked_method_indexes(dex, code_off):
                        target_owner = dex.method(target_idx)[0]
                        source_role = SOURCE_ROLES.get(target_owner)
                        media_role = MEDIA_ITEM_TYPES.get(target_owner)
                        if source_role:
                            add_count(related_source_callsite_categories, source_role)
                        if media_role:
                            add_count(related_mediaitem_callsite_categories, media_role)
                except Exception:
                    scan_anomalies += 1

        pair_labels = class_labels.get(pair_desc, set())
        queue_pair_details.append({
            "field_type_categories": field_type_categories,
            "one_hop_defined_type_count": sum(1 for x in one_hop_types if x in class_fields),
            "one_hop_identity_candidate_type_count": one_hop_candidate_types,
            "pair_label_presence": {label: label in pair_labels for label in sorted(LABELS)},
            "one_hop_label_presence": {label: label in one_hop_labels for label in sorted(LABELS)},
            "method_ref_count": pair_method_ref_count,
            "constructor_ref_count": pair_constructor_ref_count,
            "incoming_field_type_categories": incoming_field_type_categories,
            "incoming_field_owner_count": len(incoming_field_owners),
            "incoming_field_owner_details": parent_details,
            "incoming_signature_link_categories": signature_link_categories,
            "direct_callsite_count": direct_callsite_count,
            "direct_callsite_categories": callsite_categories,
            "direct_field_read_count": direct_field_read_count,
            "direct_field_read_categories": field_read_categories,
            "direct_field_write_count": direct_field_write_count,
            "direct_field_write_categories": field_write_categories,
            "distinct_caller_method_count": caller_method_count,
            "parent_direct_callsite_count": parent_direct_callsite_count,
            "parent_direct_field_read_count": parent_direct_field_read_count,
            "parent_direct_field_write_count": parent_direct_field_write_count,
            "parent_source_callsite_categories": parent_source_callsite_categories,
            "related_caller_class_count": len(related_caller_owners),
            "related_caller_label_class_counts": related_label_class_counts,
            "related_caller_source_field_type_links": related_source_field_type_links,
            "related_caller_mediaitem_field_type_links": related_mediaitem_field_type_links,
            "related_caller_source_signature_links": related_source_signature_links,
            "related_caller_mediaitem_signature_links": related_mediaitem_signature_links,
            "related_caller_source_callsite_categories": related_source_callsite_categories,
            "related_caller_mediaitem_callsite_categories": related_mediaitem_callsite_categories,
            "reference_scan_anomalies": scan_anomalies,
        })

    # Count direct field reads and method-signature links from exact existing
    # source roles to any class with whitelisted publisher identity fields.
    source_field_reads = {role: 0 for role in methods_by_role}
    source_type_links = {role: 0 for role in methods_by_role}
    source_version_field_reads = {role: 0 for role in methods_by_role}
    source_version_type_links = {role: 0 for role in methods_by_role}
    candidate_owners = set(class_labels)
    version_owners = {desc for desc, labels in class_labels.items() if "versionid" in labels}
    version_field_ids = {
        field_idx for field_idx, labels in candidate_fields.items()
        if "versionid" in labels
    }
    for role, methods in methods_by_role.items():
        for owner, name, signature, _flags, code_off in methods:
            try:
                params = audit.parse_types(signature)
                ret = signature.rsplit(")", 1)[-1]
                if any(t in candidate_owners for t in params) or ret in candidate_owners:
                    source_type_links[role] += 1
                if any(t in version_owners for t in params) or ret in version_owners:
                    source_version_type_links[role] += 1
            except Exception:
                malformed_source_methods += 1
            if not code_off:
                continue
            try:
                ins = audit.instructions(dex, code_off)
                for _pc, op, words in ins:
                    if 0x52 <= op <= 0x58 and words[1] in candidate_fields:
                        source_field_reads[role] += 1
                    if 0x52 <= op <= 0x58 and words[1] in version_field_ids:
                        source_version_field_reads[role] += 1
            except Exception:
                malformed_source_methods += 1

    all_labels = set().union(*class_labels.values()) if class_labels else set()
    def combined_labels(desc):
        return class_labels.get(desc, set()) | class_queue_labels.get(desc, set())
    schema_role_descs = {
        role: {
            desc for desc in set(class_labels) | set(class_queue_labels)
            if required <= combined_labels(desc)
        }
        for role, required in SCHEMA_ROLE_LABELS.items()
    }
    schema_role_type_links = {}
    link_specs = (
        ("PLAYER_STATE_TO_PLAYER_QUEUE", "PLAYER_STATE", "PLAYER_QUEUE"),
        ("PLAYER_STATE_TO_PLAYING_STATUS", "PLAYER_STATE", "PLAYING_STATUS"),
        ("PLAYER_QUEUE_TO_PLAYABLE", "PLAYER_QUEUE", "PLAYABLE"),
        ("PLAYER_QUEUE_TO_QUEUE_WRAPPER", "PLAYER_QUEUE", "QUEUE_WRAPPER"),
        ("PLAYABLE_TO_TRACK_INFO", "PLAYABLE", "TRACK_INFO"),
        ("QUEUE_WRAPPER_TO_WAVE_QUEUE", "QUEUE_WRAPPER", "WAVE_QUEUE"),
        ("WAVE_QUEUE_TO_ENTITY_OPTIONS", "WAVE_QUEUE", "ENTITY_OPTIONS"),
        ("ENTITY_OPTIONS_TO_TRACK_SOURCE_ENTRY", "ENTITY_OPTIONS", "TRACK_SOURCE_ENTRY"),
        ("TRACK_SOURCE_ENTRY_TO_PHONOTEKA_SOURCE", "TRACK_SOURCE_ENTRY", "PHONOTEKA_SOURCE"),
    )
    for link_name, source_role, target_role in link_specs:
        targets = schema_role_descs[target_role]
        count = 0
        for source_desc in schema_role_descs[source_role]:
            for field_idx, _field_name, field_type in class_fields.get(source_desc, []):
                direct_type = object_descriptor(field_type)
                generic_types = class_field_signature_descs.get(source_desc, {}).get(field_idx, set())
                if direct_type in targets or targets.intersection(generic_types):
                    count += 1
        schema_role_type_links[link_name] = count

    schema_all_descs = set().union(*schema_role_descs.values()) if schema_role_descs else set()
    schema_method_ids = {
        i for i in range(dex.method_count)
        if dex.method(i)[0] in schema_all_descs
    }
    schema_consumer_owners = set()
    schema_consumer_scan_anomalies = 0
    for caller_idx, code_off in method_definitions(dex):
        try:
            if any(target_idx in schema_method_ids
                   for target_idx, _pc, _opcode in invoked_method_indexes(dex, code_off)):
                schema_consumer_owners.add(dex.method(caller_idx)[0])
        except Exception:
            schema_consumer_scan_anomalies += 1
    schema_consumer_owners.discard(None)
    schema_consumer_incomplete = len(schema_consumer_owners) > 256
    if schema_consumer_incomplete:
        schema_consumer_owners = set(sorted(schema_consumer_owners)[:256])
    schema_related_owners = schema_all_descs | schema_consumer_owners
    schema_consumer_source_field_links = {}
    schema_consumer_mediaitem_field_links = {}
    schema_consumer_source_signature_links = {}
    schema_consumer_mediaitem_signature_links = {}
    schema_consumer_source_calls = {}
    schema_consumer_mediaitem_calls = {}
    schema_consumer_dual_link_owners = set()
    schema_consumer_method_count = 0
    for owner in schema_consumer_owners - schema_all_descs:
        for _field_idx, _field_name, field_type in class_fields.get(owner, []):
            nested = object_descriptor(field_type)
            source_role = SOURCE_ROLES.get(nested)
            media_role = MEDIA_ITEM_TYPES.get(nested)
            if source_role:
                add_count(schema_consumer_source_field_links, source_role)
            if media_role:
                add_count(schema_consumer_mediaitem_field_links, media_role)
    for method_idx in range(dex.method_count):
        owner, _method_name, signature = dex.method(method_idx)
        if owner not in schema_consumer_owners or owner in schema_all_descs:
            continue
        for source_type, role in SOURCE_ROLES.items():
            if source_type in signature:
                add_count(schema_consumer_source_signature_links, role)
        for media_type, role in MEDIA_ITEM_TYPES.items():
            if media_type in signature:
                add_count(schema_consumer_mediaitem_signature_links, role)
    for caller_idx, code_off in method_definitions(dex):
        caller_owner = dex.method(caller_idx)[0]
        if caller_owner not in schema_related_owners:
            continue
        source_roles_seen = set()
        media_roles_seen = set()
        try:
            for target_idx, _pc, _opcode in invoked_method_indexes(dex, code_off):
                target_owner = dex.method(target_idx)[0]
                source_role = SOURCE_ROLES.get(target_owner)
                media_role = MEDIA_ITEM_TYPES.get(target_owner)
                if source_role:
                    source_roles_seen.add(source_role)
                if media_role:
                    media_roles_seen.add(media_role)
        except Exception:
            schema_consumer_scan_anomalies += 1
        if caller_owner in schema_consumer_owners and caller_owner not in schema_all_descs:
            for role in source_roles_seen:
                add_count(schema_consumer_source_calls, role)
            for role in media_roles_seen:
                add_count(schema_consumer_mediaitem_calls, role)
            if source_roles_seen or media_roles_seen:
                schema_consumer_method_count += 1
            if source_roles_seen and media_roles_seen:
                schema_consumer_dual_link_owners.add(caller_owner)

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
    version_duration_classes = sum(
        1 for labels in class_labels.values()
        if {"versionid", "durationms"} <= labels
    )
    track_album_version_duration_classes = sum(
        1 for labels in class_labels.values()
        if {"trackid", "albumid", "versionid", "durationms"} <= labels
    )
    playable_album_version_duration_classes = sum(
        1 for labels in class_labels.values()
        if {"playableid", "albumidoptional", "versionid", "durationms"} <= labels
    )
    return {
        "candidate_class_count": len(class_labels),
        "queue_track_album_pair_class_count": queue_pair_classes,
        "queue_pair_details": queue_pair_details,
        "queue_label_string_presence": {
            label: label in queue_label_strings for label in sorted(QUEUE_STRUCTURE_LABELS)
        },
        "queue_schema_role_class_counts": {
            role: len(descs) for role, descs in schema_role_descs.items()
        },
        "queue_schema_role_type_link_counts": schema_role_type_links,
        "queue_schema_consumer_class_count": len(schema_consumer_owners - schema_all_descs),
        "queue_schema_consumer_source_field_type_links": schema_consumer_source_field_links,
        "queue_schema_consumer_mediaitem_field_type_links": schema_consumer_mediaitem_field_links,
        "queue_schema_consumer_source_signature_links": schema_consumer_source_signature_links,
        "queue_schema_consumer_mediaitem_signature_links": schema_consumer_mediaitem_signature_links,
        "queue_schema_consumer_source_callsite_categories": schema_consumer_source_calls,
        "queue_schema_consumer_mediaitem_callsite_categories": schema_consumer_mediaitem_calls,
        "queue_schema_consumer_methods_with_relevant_calls": schema_consumer_method_count,
        "queue_schema_consumer_classes_calling_both_source_and_mediaitem": len(schema_consumer_dual_link_owners),
        "queue_schema_consumer_scan_incomplete": schema_consumer_incomplete,
        "queue_schema_consumer_scan_anomalies": schema_consumer_scan_anomalies,
        "track_album_edition_duration_class_count": complete_receipt_classes,
        "playable_album_edition_duration_class_count": playable_receipt_classes,
        "version_id_candidate_class_count": len(version_owners),
        "version_id_duration_class_count": version_duration_classes,
        "track_album_version_duration_class_count": track_album_version_duration_classes,
        "playable_album_version_duration_class_count": playable_album_version_duration_classes,
        "version_id_source_role_field_read_counts": source_version_field_reads,
        "version_id_source_role_type_link_counts": source_version_type_links,
        "version_id_source_role_reads_any_candidate_field": any(source_version_field_reads.values()),
        "version_id_source_role_links_any_candidate_type": any(source_version_type_links.values()),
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
        "queue_pair_details": [],
        "queue_label_string_presence": {label: False for label in sorted(QUEUE_STRUCTURE_LABELS)},
        "queue_schema_role_class_counts": {role: 0 for role in SCHEMA_ROLE_LABELS},
        "queue_schema_role_type_link_counts": {},
        "queue_schema_consumer_class_count": 0,
        "queue_schema_consumer_source_field_type_links": {},
        "queue_schema_consumer_mediaitem_field_type_links": {},
        "queue_schema_consumer_source_signature_links": {},
        "queue_schema_consumer_mediaitem_signature_links": {},
        "queue_schema_consumer_source_callsite_categories": {},
        "queue_schema_consumer_mediaitem_callsite_categories": {},
        "queue_schema_consumer_methods_with_relevant_calls": 0,
        "queue_schema_consumer_classes_calling_both_source_and_mediaitem": 0,
        "queue_schema_consumer_scan_incomplete": False,
        "queue_schema_consumer_scan_anomalies": 0,

        "track_album_edition_duration_class_count": 0,
        "playable_album_edition_duration_class_count": 0,
        "version_id_candidate_class_count": 0,
        "version_id_duration_class_count": 0,
        "track_album_version_duration_class_count": 0,
        "playable_album_version_duration_class_count": 0,
        "version_id_source_role_field_read_counts": {role: 0 for role in set(SOURCE_ROLES.values())},
        "version_id_source_role_type_link_counts": {role: 0 for role in set(SOURCE_ROLES.values())},
        "version_id_source_role_reads_any_candidate_field": False,
        "version_id_source_role_links_any_candidate_type": False,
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
                            "playable_album_edition_duration_class_count",
                            "version_id_candidate_class_count", "version_id_duration_class_count",
                            "track_album_version_duration_class_count",
                            "playable_album_version_duration_class_count"):
                    total[key] += result[key]
                total["queue_pair_details"].extend(result["queue_pair_details"])
                total["queue_schema_role_type_link_counts"] = {
                    key: total["queue_schema_role_type_link_counts"].get(key, 0) + value
                    for key, value in result["queue_schema_role_type_link_counts"].items()
                }
                for label, present in result["queue_label_string_presence"].items():
                    total["queue_label_string_presence"][label] |= present
                for role, count in result["queue_schema_role_class_counts"].items():
                    total["queue_schema_role_class_counts"][role] += count
                total["queue_schema_consumer_class_count"] += result["queue_schema_consumer_class_count"]
                total["queue_schema_consumer_methods_with_relevant_calls"] += result["queue_schema_consumer_methods_with_relevant_calls"]
                total["queue_schema_consumer_classes_calling_both_source_and_mediaitem"] += result["queue_schema_consumer_classes_calling_both_source_and_mediaitem"]
                total["queue_schema_consumer_scan_incomplete"] |= result["queue_schema_consumer_scan_incomplete"]
                total["queue_schema_consumer_scan_anomalies"] += result["queue_schema_consumer_scan_anomalies"]
                for key in ("queue_schema_consumer_source_field_type_links",
                            "queue_schema_consumer_mediaitem_field_type_links",
                            "queue_schema_consumer_source_signature_links",
                            "queue_schema_consumer_mediaitem_signature_links",
                            "queue_schema_consumer_source_callsite_categories",
                            "queue_schema_consumer_mediaitem_callsite_categories"):
                    for role, count in result[key].items():
                        total[key][role] = total[key].get(role, 0) + count
                for label, present in result["label_string_presence"].items():
                    total["label_string_presence"][label] |= present
                for role, count in result["source_role_field_read_counts"].items():
                    total["source_role_field_read_counts"][role] += count
                for role, count in result["source_role_type_link_counts"].items():
                    total["source_role_type_link_counts"][role] += count
                for role, count in result["version_id_source_role_field_read_counts"].items():
                    total["version_id_source_role_field_read_counts"][role] += count
                for role, count in result["version_id_source_role_type_link_counts"].items():
                    total["version_id_source_role_type_link_counts"][role] += count
                for key in ("any_edition_field_candidate", "any_duration_field_candidate",
                            "source_role_reads_any_candidate_field",
                            "source_role_links_any_candidate_type",
                            "version_id_source_role_reads_any_candidate_field",
                            "version_id_source_role_links_any_candidate_type"):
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
        "scan_incomplete": bool(
            total["skipped_large_classes"] or total["malformed_source_methods"]
            or total["queue_schema_consumer_scan_incomplete"]
            or total["queue_schema_consumer_scan_anomalies"]
        ),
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
