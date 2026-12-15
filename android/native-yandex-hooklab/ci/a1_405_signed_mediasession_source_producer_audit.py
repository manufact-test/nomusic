#!/usr/bin/env python3
"""A1-405 bounded original-signed MediaSession producer audit; counts only.

Proximity to Track/Source never implies Publisher ID or current-song proof.
No raw track IDs, class/method names, media or signed bytes are exported.
"""
import argparse
import hashlib
import json
import os
import re
import tempfile
import zipfile
from collections import Counter, defaultdict
from pathlib import Path

from a1_private_track_id_api_provenance import (
    APIS as FILEINFO_APIS, api_parameter_labels, local_track_id_origin,
    logical_argument_register, trace_original_track_receiver,
    move_object_registers,
)
from a1_trackid_cfg_track_alias import exact_written_register
import lft2_class_inspection as trusted

audit = trusted.audit
TRACK = "Lru/yandex/music/data/audio/o;"
ITEM = "LOf6;"
SOURCES = {
    "LGp0;": "TRACK_REQUEST", "LFp0;": "TRACK_CONTINUATION",
    "LDp0;": "TRACK_FLOW", "LcA9;": "MAIN_SOURCE",
    "LRAa;": "SOURCE_CONTINUATION", "LiLb;": "MEDIAITEM_SOURCE",
    TRACK: "TRACK_MODEL",
}
READ_FIELD_OPS = {0x52, 0x53, 0x54, 0x55, 0x60, 0x61, 0x62}
MAX_METHODS = 800000
MAX_PRODUCERS = 128
MAX_UPSTREAM = 4096
# One bounded extra hop continues only the existing depth-3 MediaItem edge.
MAX_UPSTREAM_DEPTH = 4
MAX_UPSTREAM_METHODS = 512
MAX_CALL_EDGES = 3000000
MAX_IDENTITY_EDGES = 128
MEDIA_ID_KEYS = {"android.media.metadata.MEDIA_ID", "MEDIA_ID"}
MEDIA_METADATA_TYPES = {
    "Landroid/media/MediaMetadata;",
    "Landroid/support/v4/media/MediaMetadataCompat;",
    "Landroidx/media3/common/MediaMetadata;",
}
TRACK_ID_LABELS = {"trackId", "track_id", "track-id"}

TRACE_EXTRA_IDENTITY_TYPES = {
    ITEM: "MEDIA_ITEM",
    "Landroid/media/MediaMetadata;": "MEDIA_METADATA",
    "Landroid/media/MediaMetadata$Builder;": "MEDIA_METADATA_BUILDER",
    "Landroid/media/session/MediaSession;": "MEDIA_SESSION",
    "Landroid/support/v4/media/MediaMetadataCompat;": "MEDIA_METADATA_COMPAT",
    "Landroid/support/v4/media/MediaMetadataCompat$Builder;": "MEDIA_METADATA_COMPAT_BUILDER",
    "Landroid/support/v4/media/session/MediaSessionCompat;": "MEDIA_SESSION_COMPAT",
    "Landroidx/media3/common/MediaItem;": "MEDIA3_ITEM",
    "Landroidx/media3/common/MediaMetadata;": "MEDIA3_METADATA",
    "Landroidx/media3/common/MediaMetadata$Builder;": "MEDIA3_METADATA_BUILDER",
    "Ljava/lang/String;": "STRING",
}
for _descriptor, _label in SOURCES.items():
    if _descriptor != TRACK:
        TRACE_EXTRA_IDENTITY_TYPES[_descriptor] = _label


def is_metadata_setter(target):
    owner, name, proto = target
    return (name == "setMetadata"
            and ("MediaMetadata;" in proto or "MediaMetadataCompat;" in proto)
            and ("MediaSession" in owner or "/session/" in owner.lower()))


def kind(target):
    if target[0] == "Landroid/media/session/MediaSession;":
        return "ANDROID_MEDIASESSION"
    if "MediaSessionCompat" in target[0]:
        return "SUPPORT_MEDIASESSION_COMPAT"
    return "OTHER_SESSION"



def token_parts(*parts):
    value = "\\0".join(str(part) for part in parts)
    return hashlib.sha256(value.encode("utf-8")).hexdigest()[:16]


def method_token(method):
    return token_parts(method[0], method[1], method[2])


def string_literal_origin(dex, instructions, call_index, register):
    current = register
    for index in range(call_index - 1, max(-1, call_index - 81), -1):
        _pc, op, words = instructions[index]
        move = move_object_registers(op, words)
        if move is not None and move[0] == current:
            current = move[1]
            continue
        if op in (0x1a, 0x1b) and ((words[0] >> 8) & 0xff) == current:
            string_index = words[1] if op == 0x1a else words[1] | (words[2] << 16)
            return dex.string(string_index)
        if op in (0x27, 0x28, 0x29, 0x2a, 0x2b, 0x2c) or 0x32 <= op <= 0x3e:
            return None
        if exact_written_register(op, words, audit) == current:
            return None
    return None


def track_getter_receiver_origin(dex, method, flags, code_off, instructions,
                                 call_index, result_register):
    current = result_register
    for index in range(call_index - 1, max(-1, call_index - 81), -1):
        _pc, op, words = instructions[index]
        move = move_object_registers(op, words)
        if move is not None and move[0] == current:
            current = move[1]
            continue
        if op == 0x0c and (words[0] >> 8) == current:
            if index == 0 or instructions[index - 1][1] not in audit.INVOKES:
                return "STRING_RESULT_WITHOUT_CALL", None
            call_op, call_words = instructions[index - 1][1], instructions[index - 1][2]
            getter = dex.method(call_words[1])
            if getter[0] != TRACK or not getter[2].endswith(")Ljava/lang/String;"):
                return "STRING_RESULT_FROM_OTHER_METHOD", method_token(getter)
            registers = audit.invoke_registers(call_op, call_words)
            if not registers:
                return "TRACK_GETTER_RECEIVER_MISSING", method_token(getter)
            receiver_origin = trace_original_track_receiver(
                dex, method, flags, code_off, instructions, index - 1,
                registers[0]
            )
            return receiver_origin, method_token(getter)
        if exact_written_register(op, words, audit) == current:
            return "STRING_RESULT_UNKNOWN_WRITE", None
    return "TRACK_GETTER_RECEIVER_UNRESOLVED", None


def track_string_origin(dex, method, flags, code_off, instructions, call_index, register):
    category, detail = local_track_id_origin(
        dex, method, flags, code_off, instructions, call_index, register
    )
    receiver_origin = "NOT_TRACK_PROVEN"
    source_token = None
    if category == "DIRECT_TRACK_STRING_GETTER":
        receiver_origin, getter_token = track_getter_receiver_origin(
            dex, method, flags, code_off, instructions, call_index, register
        )
        if getter_token:
            source_token = token_parts("TRACK_GETTER", method_token(method),
                                       receiver_origin, getter_token)
    elif category == "DIRECT_TRACK_STRING_FIELD":
        if isinstance(detail, tuple) and len(detail) >= 4 and detail[0] == "TRACK_STRING_RECEIVER":
            receiver_origin = detail[1]
            read_index = detail[2]
            field_ref = audit.field_id(dex, instructions[read_index][2][1])
            source_token = token_parts("TRACK_FIELD", method_token(method),
                                       receiver_origin, *field_ref)
    elif category == "EXACT_FORMAL_TRACK_STRING_FIELD":
        receiver_origin = "TRACK_RECEIVER_EXACT_FORMAL_TRACK"
        if isinstance(detail, tuple) and len(detail) >= 4:
            source_token = token_parts("EXACT_TRACK_FIELD", method_token(method), *detail[1:])
    exact = bool(source_token and (
        receiver_origin.startswith("TRACK_RECEIVER_EXACT")
        or receiver_origin == "TRACK_RECEIVER_EXACT_FORMAL_TRACK"
    ))
    return {
        "category": category,
        "receiver_origin": receiver_origin,
        "source_token": source_token,
        "exact_track_receiver": exact,
    }


def api_trackid_parameter_indices(dex):
    result = {}
    for class_index in range(dex.class_count):
        base = dex.class_offset + class_index * 32
        owner = dex.descriptor(dex.u32(base))
        if owner not in FILEINFO_APIS:
            continue
        for method, labels in api_parameter_labels(dex, class_index).items():
            for parameter_index, label in labels:
                if label in TRACK_ID_LABELS:
                    result.setdefault(method, set()).add(parameter_index)
    return result


def inspect_method_features(dex, method, flags, code_off, api_params):
    instructions = list(audit.instructions(dex, code_off))
    params = audit.parse_types(method[2])
    track_formals = sum(1 for value in params if value == TRACK)
    item_formals = sum(1 for value in params if value == ITEM)
    metadata_formals = sum(1 for value in params if value in (
        "Landroid/media/MediaMetadata;",
        "Landroid/support/v4/media/MediaMetadataCompat;",
        "Landroidx/media3/common/MediaMetadata;",
    ))
    track_fields = item_fields = track_calls = item_calls = 0
    source_roles = set()
    builder_puts = media_id_puts = fileinfo_calls = tca_creator_calls = 0
    media_id_origins = []
    fileinfo_origins = []
    tca_origins = []
    tca_ambiguous = 0

    for index, (_pc, op, words) in enumerate(instructions):
        if op in READ_FIELD_OPS:
            owner, _name, field_type = audit.field_id(dex, words[1])
            if owner == TRACK or field_type == TRACK:
                track_fields += 1
            if owner == ITEM or field_type == ITEM:
                item_fields += 1
        if op not in audit.INVOKES:
            continue
        callee = dex.method(words[1])
        if callee[0] == TRACK:
            track_calls += 1
        if callee[0] == ITEM:
            item_calls += 1
        if callee[0] in SOURCES:
            source_roles.add(SOURCES[callee[0]])

        if callee[0] == "Landroid/media/MediaMetadata$Builder;" and callee[1] == "putString":
            builder_puts += 1
            key_register = logical_argument_register(op, words, callee, 1)
            key_value = string_literal_origin(dex, instructions, index, key_register) if key_register is not None else None
            if key_value in MEDIA_ID_KEYS:
                media_id_puts += 1
                value_register = logical_argument_register(op, words, callee, 2)
                if value_register is not None:
                    media_id_origins.append(track_string_origin(
                        dex, method, flags, code_off, instructions, index, value_register
                    ))

        if callee[0] == audit.WRAPPER and callee[1] == "<init>":
            string_params = [
                pindex for pindex, value in enumerate(audit.parse_types(callee[2]))
                if value == "Ljava/lang/String;"
            ]
            if len(string_params) == 1:
                tca_creator_calls += 1
                value_register = logical_argument_register(
                    op, words, callee, string_params[0] + 1
                )
                if value_register is not None:
                    tca_origins.append(track_string_origin(
                        dex, method, flags, code_off, instructions, index, value_register
                    ))
            elif string_params:
                tca_ambiguous += 1

        if callee in api_params:
            for parameter_index in sorted(api_params[callee]):
                fileinfo_calls += 1
                logical_position = parameter_index + (0 if op in (0x71, 0x77) else 1)
                value_register = logical_argument_register(
                    op, words, callee, logical_position
                )
                if value_register is not None:
                    fileinfo_origins.append(track_string_origin(
                        dex, method, flags, code_off, instructions, index, value_register
                    ))

    def exact_tokens(records):
        return {row["source_token"] for row in records if row.get("exact_track_receiver")}

    tca_tokens = exact_tokens(tca_origins)
    fileinfo_tokens = exact_tokens(fileinfo_origins)
    media_tokens = exact_tokens(media_id_origins)
    joins = {
        "creator_to_fileinfo_same_method": len(tca_tokens.intersection(fileinfo_tokens)),
        "creator_to_media_id_same_method": len(tca_tokens.intersection(media_tokens)),
        "fileinfo_to_media_id_same_method": len(fileinfo_tokens.intersection(media_tokens)),
    }
    categories = Counter()
    for label, rows in (
        ("TCA_CREATOR", tca_origins),
        ("FILEINFO_TRACKID", fileinfo_origins),
        ("MEDIASESSION_MEDIA_ID", media_id_origins),
    ):
        for row in rows:
            categories[label + ":" + row["category"]] += 1

    return {
        "method_token": method_token(method),
        "track_formal_count": track_formals,
        "mediaitem_formal_count": item_formals,
        "media_metadata_formal_count": metadata_formals,
        "track_field_read_count": track_fields,
        "mediaitem_field_read_count": item_fields,
        "track_model_call_count": track_calls,
        "mediaitem_model_call_count": item_calls,
        "source_role_call_count": len(source_roles),
        "source_role_categories": sorted(source_roles),
        "metadata_builder_put_count": builder_puts,
        "media_id_builder_put_count": media_id_puts,
        "fileinfo_trackid_call_count": fileinfo_calls,
        "tca_creator_string_call_count": tca_creator_calls,
        "tca_creator_ambiguous_string_call_count": tca_ambiguous,
        "track_string_origin_categories": dict(sorted(categories.items())),
        "same_method_track_origin_joins": joins,
        "track_origin_candidate": bool(tca_tokens or fileinfo_tokens or media_tokens),
    }


def trace_method_identity(
    dex, method, flags, code_off, extra_identity_types=None,
    initial_register_identities=None
):
    try:
        return audit.trace_track_identity_method_cfg(
            dex, method, flags, code_off,
            extra_identity_types=extra_identity_types or TRACE_EXTRA_IDENTITY_TYPES,
            initial_register_identities=initial_register_identities
        )
    except (ValueError, audit.DexError, KeyError, IndexError, TypeError):
        return None



def parameter_register_for_logical_argument(dex, method, flags, code_off, logical_position):
    if not code_off or logical_position is None:
        return None
    params = audit.parse_types(method[2])
    registers_size = dex.u16(code_off)
    ins_size = dex.u16(code_off + 2)
    if ins_size > registers_size:
        return None
    register = registers_size - ins_size
    is_static = bool(flags & 0x8)
    if not is_static:
        if logical_position == -1:
            return register
        if logical_position < 0:
            return None
        register += 1
    elif logical_position < 0:
        return None
    if logical_position >= len(params):
        return None
    for descriptor in params[:logical_position]:
        register += 2 if descriptor in ("J", "D") else 1
    return register


def control_flow_dominators(dex, code_off):
    cfg = audit.build_dex_control_flow(dex, code_off)
    nodes = set(cfg["reachable"])
    entry = cfg["entry"]
    predecessors = {node: set() for node in nodes}
    for source, targets in cfg["successors"].items():
        for target in targets:
            if target in nodes:
                predecessors[target].add(source)
    dominators = {node: set(nodes) for node in nodes}
    dominators[entry] = {entry}
    changed = True
    while changed:
        changed = False
        for node in nodes:
            if node == entry:
                continue
            preds = predecessors[node]
            if preds:
                common = set(nodes)
                for pred in preds:
                    common.intersection_update(dominators[pred])
            else:
                common = set()
            updated = common | {node}
            if updated != dominators[node]:
                dominators[node] = updated
                changed = True
    ancestors = {}
    for target in nodes:
        seen = {target}
        stack = [target]
        while stack:
            current = stack.pop()
            for pred in predecessors[current]:
                if pred not in seen:
                    seen.add(pred)
                    stack.append(pred)
        ancestors[target] = seen
    return cfg, dominators, ancestors


def resolve_metadata_field_read(dex, instructions, call_index, register):
    current = register
    for index in range(call_index - 1, max(-1, call_index - 81), -1):
        _pc, op, words = instructions[index]
        move = move_object_registers(op, words)
        if move is not None and move[0] == current:
            current = move[1]
            continue
        if op == 0x1f and ((words[0] >> 8) & 0xff) == current:
            continue
        if op == 0x54 and ((words[0] >> 8) & 0x0f) == current:
            field_ref = audit.field_id(dex, words[1])
            if field_ref[2] in MEDIA_METADATA_TYPES:
                return {
                    "field_ref": field_ref,
                    "read_pc": instructions[index][0],
                    "read_index": index,
                    "receiver_register": (words[0] >> 12) & 0x0f,
                    "field_kind": "INSTANCE_OBJECT_FIELD",
                }
        if op == 0x62 and ((words[0] >> 8) & 0xff) == current:
            field_ref = audit.field_id(dex, words[1])
            if field_ref[2] in MEDIA_METADATA_TYPES:
                return {
                    "field_ref": field_ref,
                    "read_pc": instructions[index][0],
                    "read_index": index,
                    "receiver_register": None,
                    "field_kind": "STATIC_OBJECT_FIELD",
                }
        if op in (0x0a, 0x0c, 0x0d) and ((words[0] >> 8) & 0xff) == current:
            return None
        if exact_written_register(op, words, audit) == current:
            return None
    return None


def metadata_field_writer_sites(method_rows, metadata_field_refs):
    result = []
    for row_id, (dex, method, _flags, code_off) in enumerate(method_rows):
        for pc, op, words in audit.instructions(dex, code_off):
            if op not in (0x5b, 0x69):
                continue
            field_ref = audit.field_id(dex, words[1])
            if field_ref not in metadata_field_refs:
                continue
            if op == 0x5b:
                value_register = (words[0] >> 8) & 0x0f
                receiver_register = (words[0] >> 12) & 0x0f
            else:
                value_register = (words[0] >> 8) & 0xff
                receiver_register = None
            result.append({
                "row_id": row_id,
                "field_ref": field_ref,
                "field_token": token_parts("MEDIA_METADATA_FIELD", *field_ref),
                "write_pc": pc,
                "value_register": value_register,
                "receiver_register": receiver_register,
                "write_kind": "INSTANCE_OBJECT_FIELD" if op == 0x5b else "STATIC_OBJECT_FIELD",
            })
    return result


def owner_category(owner):
    if owner.startswith("Landroid/"):
        return "ANDROID_FRAMEWORK"
    if owner.startswith(("Landroidx/", "Landroid/support/")):
        return "ANDROID_SUPPORT"
    if owner.startswith("Lru/yandex/"):
        return "YANDEX_APP"
    return "OTHER_LIBRARY"


def type_category(descriptor):
    if descriptor == "Landroid/media/MediaMetadata;":
        return "MEDIA_METADATA"
    if descriptor == "Ljava/lang/String;":
        return "STRING"
    if descriptor.startswith(("L", "[")):
        return "OBJECT"
    return "PRIMITIVE"


def resolve_writer_value_source(dex, method, flags, code_off, site):
    instructions = list(audit.instructions(dex, code_off))
    index_by_pc = {pc: index for index, (pc, _op, _words) in enumerate(instructions)}
    write_index = index_by_pc.get(site["write_pc"])
    if write_index is None:
        return {"kind": "WRITE_PC_UNRESOLVED"}
    current = site["value_register"]
    for index in range(write_index - 1, max(-1, write_index - 81), -1):
        pc, op, words = instructions[index]
        move = move_object_registers(op, words)
        if move is not None and move[0] == current:
            current = move[1]
            continue
        if op == 0x1f and ((words[0] >> 8) & 0xff) == current:
            continue
        if op == 0x0c and ((words[0] >> 8) & 0xff) == current:
            if index > 0 and instructions[index - 1][1] in audit.INVOKES:
                call_pc, call_op, call_words = instructions[index - 1]
                callee = dex.method(call_words[1])
                return {
                    "kind": "METHOD_RETURN",
                    "callee_token": method_token(callee),
                    "callee_owner": callee[0],
                    "callee_method": callee[1],
                    "callee_signature": callee[2],
                    "callee_owner_category": owner_category(callee[0]),
                    "return_type_category": type_category(callee[2].split(")")[-1]),
                    "call_pc": call_pc,
                    "result_register": current,
                }
            return {"kind": "MOVE_RESULT_WITHOUT_INVOKE"}
        if op == 0x54 and ((words[0] >> 8) & 0x0f) == current:
            field_ref = audit.field_id(dex, words[1])
            return {
                "kind": "INSTANCE_FIELD_READ",
                "field_token": token_parts("MEDIA_METADATA_VALUE_SOURCE", *field_ref),
                "read_pc": pc,
                "receiver_register": (words[0] >> 12) & 0x0f,
            }
        if op == 0x62 and ((words[0] >> 8) & 0xff) == current:
            field_ref = audit.field_id(dex, words[1])
            return {
                "kind": "STATIC_FIELD_READ",
                "field_token": token_parts("MEDIA_METADATA_VALUE_SOURCE", *field_ref),
                "read_pc": pc,
            }
        if op == 0x22 and ((words[0] >> 8) & 0xff) == current:
            return {"kind": "NEW_INSTANCE", "new_instance_pc": pc}
        if op in (0x12, 0x13, 0x14, 0x15) and (words[0] & 0xff) == current:
            return {"kind": "CONSTANT_OR_NULL"}
        if exact_written_register(op, words, audit) == current:
            return {"kind": "OTHER_REGISTER_WRITE"}
    media_metadata_type = "Landroid/media/MediaMetadata;"
    if current in audit.typed_parameter_registers(
        dex, method, flags, code_off, media_metadata_type
    ):
        return {"kind": "MEDIA_METADATA_PARAMETER"}
    return {"kind": "UNRESOLVED"}


def summarize_metadata_field_writer_upstream(method_rows, reverse_calls, writer_rows,
                                              writer_methods, dynamic_extra, api_params):
    frontier = set(writer_methods)
    seen_rows = set(writer_rows)
    reports = []
    for depth in range(1, MAX_UPSTREAM_DEPTH + 1):
        next_rows = set()
        for target in frontier:
            next_rows.update(reverse_calls.get(target, ()))
        next_rows.difference_update(seen_rows)
        if not next_rows:
            break
        if len(next_rows) > MAX_UPSTREAM_METHODS:
            raise ValueError("A1_405_METADATA_FIELD_UPSTREAM_BOUND")
        edge_count = 0
        edges = []
        metrics = Counter()
        for row_id in sorted(next_rows):
            dex, method, flags, code_off = method_rows[row_id]
            features = inspect_method_features(dex, method, flags, code_off, api_params)
            metrics["unique_method_count"] += 1
            metrics["track_formal_method_count"] += int(features["track_formal_count"] > 0)
            metrics["mediaitem_formal_method_count"] += int(features["mediaitem_formal_count"] > 0)
            metrics["track_field_read_count"] += features["track_field_read_count"]
            metrics["mediaitem_field_read_count"] += features["mediaitem_field_read_count"]
            metrics["track_model_call_count"] += features["track_model_call_count"]
            metrics["mediaitem_model_call_count"] += features["mediaitem_model_call_count"]
            metrics["source_role_call_count"] += features["source_role_call_count"]
            metrics["media_id_builder_put_count"] += features["media_id_builder_put_count"]
            metrics["fileinfo_trackid_call_count"] += features["fileinfo_trackid_call_count"]
            metrics["tca_creator_string_call_count"] += features["tca_creator_string_call_count"]
            trace = trace_method_identity(dex, method, flags, code_off, dynamic_extra)
            if trace is None:
                metrics["trace_failed_method_count"] += 1
                continue
            metrics["trace_complete_method_count"] += 1
            for event in trace.get("events", ()):
                if event.get("kind") not in ("CALL_WITH_TYPED_IDENTITY", "CALL_WITH_POSSIBLE_IDENTITY"):
                    continue
                callee = event.get("callee", {})
                target = (callee.get("owner"), callee.get("method"), callee.get("signature"))
                if target not in frontier:
                    continue
                args = event.get("identity_arguments", event.get("possible_identity_arguments", ()))
                types = sorted({arg.get("identity_type") for arg in args if arg.get("identity_type")})
                common = event.get("kind") == "CALL_WITH_TYPED_IDENTITY"
                if common:
                    edge_count += 1
                    if len(edges) < MAX_IDENTITY_EDGES:
                        edges.append({
                            "caller_token": features["method_token"],
                            "callee_token": method_token(target),
                            "identity_types": types,
                            "identity_is_common": True,
                            "arguments": [
                                {"position": arg.get("argument_position"),
                                 "identity_type": arg.get("identity_type"),
                                 "origins": arg.get("origins", [])}
                                for arg in args
                            ],
                        })
        metrics["common_identity_edge_count"] = edge_count
        metrics["common_identity_edges"] = edges
        metrics["method_tokens"] = [
            method_token(method_rows[row_id][1]) for row_id in sorted(next_rows)[:MAX_IDENTITY_EDGES]
        ]
        reports.append({"depth": depth, **metrics})
        seen_rows.update(next_rows)
        frontier = {method_rows[row_id][1] for row_id in next_rows}
    return reports


def inspect_upstream_identity(splits, producer_methods):
    method_rows = []
    reverse_calls = defaultdict(set)
    api_params = {}
    call_edges = 0
    visited = 0

    for apk in splits:
        with zipfile.ZipFile(apk) as archive:
            for entry in archive.infolist():
                if not re.fullmatch(r"classes[0-9]*\.dex", entry.filename):
                    continue
                dex = audit.Dex(archive.read(entry.filename))
                api_params.update(api_trackid_parameter_indices(dex))
                for method, flags, code_off in audit.method_definitions_with_flags(dex):
                    if not code_off:
                        continue
                    visited += 1
                    if visited > MAX_METHODS:
                        raise ValueError("A1_405_UPSTREAM_METHOD_BOUND")
                    row_id = len(method_rows)
                    method_rows.append((dex, method, flags, code_off))
                    for _pc, op, words in audit.instructions(dex, code_off):
                        if op not in audit.INVOKES:
                            continue
                        target = dex.method(words[1])
                        reverse_calls[target].add(row_id)
                        call_edges += 1
                        if call_edges > MAX_CALL_EDGES:
                            raise ValueError("A1_405_UPSTREAM_CALL_EDGE_BOUND")

    producer_rows = [
        row_id for row_id, row in enumerate(method_rows)
        if row[1] in producer_methods
    ]
    if len(producer_rows) != len(producer_methods):
        raise ValueError("A1_405_UPSTREAM_PRODUCER_DEFINITION_MISSING")

    metadata_field_refs = set()
    producer_metadata_field_reads = []
    for row_id in producer_rows:
        dex, method, _flags, code_off = method_rows[row_id]
        instructions = list(audit.instructions(dex, code_off))
        for call_index, (_pc, op, words) in enumerate(instructions):
            if op not in audit.INVOKES:
                continue
            target = dex.method(words[1])
            if not is_metadata_setter(target):
                continue
            metadata_positions = [
                pindex for pindex, value in enumerate(audit.parse_types(target[2]))
                if value in MEDIA_METADATA_TYPES
            ]
            for pindex in metadata_positions:
                logical_position = pindex + (0 if op in (0x71, 0x77) else 1)
                metadata_register = logical_argument_register(op, words, target, logical_position)
                if metadata_register is None:
                    continue
                field_read = resolve_metadata_field_read(
                    dex, instructions, call_index, metadata_register
                )
                if field_read is None:
                    continue
                metadata_field_refs.add(field_read["field_ref"])
                producer_metadata_field_reads.append({
                    "producer_token": method_token(method),
                    "setter_token": method_token(target),
                    "field_token": token_parts("MEDIA_METADATA_FIELD", *field_read["field_ref"]),
                    "field_owner_token": token_parts("FIELD_OWNER", field_read["field_ref"][0]),
                    "field_type_category": "PLATFORM_MEDIA_METADATA",
                    "field_kind": field_read["field_kind"],
                    "setter_pc": instructions[call_index][0],
                    "field_read_pc": field_read["read_pc"],
                    "receiver_register": field_read["receiver_register"],
                })

    dynamic_extra = dict(TRACE_EXTRA_IDENTITY_TYPES)
    default_identity_types = {
        TRACK, getattr(audit, "ALBUM_MODEL", None), getattr(audit, "WRAPPER", None)
    }
    for field_ref in metadata_field_refs:
        owner = field_ref[0]
        if owner not in default_identity_types and owner not in dynamic_extra:
            dynamic_extra[owner] = "MEDIA_METADATA_OWNER"

    writer_sites = metadata_field_writer_sites(method_rows, metadata_field_refs)
    writer_rows = {site["row_id"] for site in writer_sites}
    writer_methods = {method_rows[row_id][1] for row_id in writer_rows}

    producer_trace_rows = []
    producer_source_features = []
    for row_id in producer_rows:
        dex, method, flags, code_off = method_rows[row_id]
        trace = trace_method_identity(dex, method, flags, code_off, dynamic_extra)
        setter_edges = []
        writer_call_edges = []
        if trace is not None:
            for event in trace.get("events", ()):
                if event.get("kind") not in ("CALL_WITH_TYPED_IDENTITY", "CALL_WITH_POSSIBLE_IDENTITY"):
                    continue
                callee = event.get("callee", {})
                target = (callee.get("owner"), callee.get("method"), callee.get("signature"))
                args = event.get("identity_arguments", event.get("possible_identity_arguments", ()))
                edge = {
                    "target_token": method_token(target),
                    "identity_is_common": event.get("kind") == "CALL_WITH_TYPED_IDENTITY",
                    "arguments": [
                        {
                            "position": arg.get("argument_position"),
                            "identity_type": arg.get("identity_type"),
                            "origins": arg.get("origins", arg.get("possible_origins", [])),
                        }
                        for arg in args
                    ],
                }
                if is_metadata_setter(target):
                    setter_edges.append(edge)
                if target in writer_methods:
                    writer_call_edges.append(edge)
        metadata_read_edges = []
        if trace is not None:
            producer_token = method_token(method)
            read_sites = [
                site for site in producer_metadata_field_reads
                if site["producer_token"] == producer_token
            ]
            for site in read_sites:
                for event in trace.get("events", ()):
                    if (
                        event.get("kind") == "FIELD_READ_TYPED_IDENTITY"
                        and event.get("pc") == site["field_read_pc"]
                        and event.get("identity_type") == "MEDIA_METADATA"
                    ):
                        metadata_read_edges.append({
                            "field_token": site["field_token"],
                            "read_pc": site["field_read_pc"],
                            "receiver_is_this_on_all_paths": event.get("receiver_is_this_on_all_paths", False),
                            "receiver_identity_origins": event.get("receiver_identity_origins", []),
                        })
        producer_trace_rows.append({
            "producer_token": method_token(method),
            "trace_complete": trace is not None,
            "media_session_setter_identity_edges": setter_edges[:MAX_IDENTITY_EDGES],
            "metadata_field_read_identity_edges": metadata_read_edges[:MAX_IDENTITY_EDGES],
            "metadata_field_writer_call_edges": writer_call_edges[:MAX_IDENTITY_EDGES],
        })
        producer_source_features.append(inspect_method_features(
            dex, method, flags, code_off, api_params
        ))

    frontier = set(producer_methods)
    seen_rows = set(producer_rows)
    depth_reports = []
    depth_method_rows = {}
    candidate_tokens = set()
    any_track_identity_edge = False
    any_mediaitem_identity_edge = False
    any_metadata_identity_edge = False
    for depth in range(1, MAX_UPSTREAM_DEPTH + 1):
        next_rows = set()
        for target in frontier:
            next_rows.update(reverse_calls.get(target, ()))
        next_rows.difference_update(seen_rows)
        if not next_rows:
            break
        if len(next_rows) > MAX_UPSTREAM_METHODS:
            raise ValueError("A1_405_UPSTREAM_DEPTH_METHOD_BOUND")
        depth_method_rows[depth] = sorted(next_rows)

        edge_count = 0
        identity_edges = []
        possible_edges = []
        metrics = Counter()
        origin_categories = Counter()
        joins = Counter()
        for row_id in sorted(next_rows):
            dex, method, flags, code_off = method_rows[row_id]
            features = inspect_method_features(dex, method, flags, code_off, api_params)
            metrics["unique_method_count"] += 1
            metrics["track_formal_method_count"] += int(features["track_formal_count"] > 0)
            metrics["mediaitem_formal_method_count"] += int(features["mediaitem_formal_count"] > 0)
            metrics["media_metadata_formal_method_count"] += int(features["media_metadata_formal_count"] > 0)
            metrics["track_field_read_count"] += features["track_field_read_count"]
            metrics["mediaitem_field_read_count"] += features["mediaitem_field_read_count"]
            metrics["track_model_call_count"] += features["track_model_call_count"]
            metrics["mediaitem_model_call_count"] += features["mediaitem_model_call_count"]
            metrics["source_role_call_count"] += features["source_role_call_count"]
            metrics["metadata_builder_put_count"] += features["metadata_builder_put_count"]
            metrics["media_id_builder_put_count"] += features["media_id_builder_put_count"]
            metrics["fileinfo_trackid_call_count"] += features["fileinfo_trackid_call_count"]
            metrics["tca_creator_string_call_count"] += features["tca_creator_string_call_count"]
            metrics["tca_creator_ambiguous_string_call_count"] += features["tca_creator_ambiguous_string_call_count"]
            for key, value in features["track_string_origin_categories"].items():
                origin_categories[key] += value
            for key, value in features["same_method_track_origin_joins"].items():
                joins[key] += value
            if features["track_origin_candidate"]:
                candidate_tokens.add(features["method_token"])

            trace = trace_method_identity(dex, method, flags, code_off)
            if trace is None:
                metrics["trace_failed_method_count"] += 1
                continue
            metrics["trace_complete_method_count"] += 1
            for event in trace.get("events", ()):
                if event.get("kind") not in ("CALL_WITH_TYPED_IDENTITY", "CALL_WITH_POSSIBLE_IDENTITY"):
                    continue
                callee = event.get("callee", {})
                target = (callee.get("owner"), callee.get("method"), callee.get("signature"))
                if target not in frontier:
                    continue
                args = event.get("identity_arguments", event.get("possible_identity_arguments", ()))
                types = sorted({arg.get("identity_type") for arg in args if arg.get("identity_type")})
                common = event.get("kind") == "CALL_WITH_TYPED_IDENTITY"
                if common:
                    edge_count += 1
                    any_track_identity_edge = any_track_identity_edge or "TRACK" in types
                    any_mediaitem_identity_edge = any_mediaitem_identity_edge or "MEDIA_ITEM" in types or "MEDIA3_ITEM" in types
                    any_metadata_identity_edge = any_metadata_identity_edge or any(
                        value.startswith("MEDIA_METADATA") for value in types
                    )
                edge = {
                    "caller_token": features["method_token"],
                    "callee_token": method_token(target),
                    "identity_is_common": common,
                    "identity_types": types,
                    "arguments": [
                        {
                            "position": arg.get("argument_position"),
                            "identity_type": arg.get("identity_type"),
                            "origins": arg.get("origins", arg.get("possible_origins", [])),
                        }
                        for arg in args
                    ],
                }
                if common and len(identity_edges) < MAX_IDENTITY_EDGES:
                    identity_edges.append(edge)
                elif not common and len(possible_edges) < MAX_IDENTITY_EDGES:
                    possible_edges.append(edge)

        metrics["common_identity_edge_count"] = edge_count
        metrics["common_identity_edges"] = identity_edges
        metrics["possible_identity_edges"] = possible_edges
        metrics["method_tokens"] = [
            method_token(method_rows[row_id][1]) for row_id in sorted(next_rows)[:MAX_IDENTITY_EDGES]
        ]
        metrics["track_string_origin_categories"] = dict(sorted(origin_categories.items()))
        metrics["same_method_track_origin_joins"] = dict(sorted(joins.items()))
        depth_reports.append({"depth": depth, **metrics})
        seen_rows.update(next_rows)
        frontier = {method_rows[row_id][1] for row_id in next_rows}


    mediaitem_depth2_field_flows = []
    depth1_methods = {
        method_rows[row_id][1] for row_id in depth_method_rows.get(1, ())
    }
    method_by_token = {}
    for row in method_rows:
        token = method_token(row[1])
        if token in method_by_token and method_by_token[token][1] != row[1]:
            raise ValueError("A1_405_METHOD_TOKEN_COLLISION")
        method_by_token[token] = row
    default_type_labels = {
        TRACK: "TRACK",
        getattr(audit, "ALBUM_MODEL", None): "ALBUM",
        getattr(audit, "WRAPPER", None): "TRACK_WRAPPER",
    }
    default_type_labels = {
        descriptor: label for descriptor, label in default_type_labels.items()
        if descriptor
    }
    for row_id in depth_method_rows.get(2, ()):
        dex, method, flags, code_off = method_rows[row_id]
        features = inspect_method_features(dex, method, flags, code_off, api_params)
        if features["mediaitem_formal_count"] <= 0:
            continue
        base_trace = trace_method_identity(dex, method, flags, code_off, dynamic_extra)
        instructions = list(audit.instructions(dex, code_off))
        by_pc = {pc: (op, words) for pc, op, words in instructions}
        read_events = []
        if base_trace is not None:
            read_events = [
                event for event in base_trace.get("events", ())
                if event.get("kind") == "FIELD_READ_FROM_TYPED_RECEIVER"
                and (
                    "MEDIA_ITEM_PARAMETER" in event.get("receiver_identity_origins", ())
                    or any(
                        value.startswith("MEDIA_ITEM_")
                        for value in event.get("receiver_possible_identity_origins", ())
                    )
                    or (event.get("receiver_is_this_on_all_paths") and method[0] == ITEM)
                )
            ]
        expanded_extra = dict(dynamic_extra)
        type_labels = dict(default_type_labels)
        type_labels.update(expanded_extra)
        field_reads = []
        tracked_field_labels = set()
        seen_read_keys = set()
        next_custom_label = 0

        def record_mediaitem_field_read(event, depth):
            nonlocal next_custom_label
            instruction = by_pc.get(event.get("pc"))
            if instruction is None or instruction[0] != 0x54:
                return False
            field_ref = audit.field_id(dex, instruction[1][1])
            field_type = field_ref[2]
            label = type_labels.get(field_type)
            added_type = False
            if label is None and field_type.startswith(("L", "[")):
                label = "MEDIA_ITEM_FIELD_VALUE_" + str(next_custom_label)
                next_custom_label += 1
                expanded_extra[field_type] = label
                type_labels[field_type] = label
                added_type = True
            field_token = token_parts("MEDIA_ITEM_FIELD", *field_ref)
            key = (event.get("pc"), field_token)
            if key in seen_read_keys:
                return added_type
            seen_read_keys.add(key)
            if label and label not in ("OTHER_OBJECT", "PRIMITIVE", "UNTRACKED"):
                tracked_field_labels.add(label)
            field_reads.append({
                "depth": depth,
                "field_token": field_token,
                "field_value_type_category": (
                    label or ("OTHER_OBJECT" if field_type.startswith(("L", "[")) else "PRIMITIVE")
                ),
                "receiver_is_this_on_all_paths": event.get("receiver_is_this_on_all_paths", False),
                "receiver_identity_origins": event.get("receiver_identity_origins", []),
                "receiver_possible_identity_origins": event.get("receiver_possible_identity_origins", []),
                "read_pc": event.get("pc"),
            })
            return added_type

        direct_type_added = False
        for event in read_events:
            direct_type_added = record_mediaitem_field_read(event, 0) or direct_type_added

        traced = (
            trace_method_identity(dex, method, flags, code_off, expanded_extra)
            if direct_type_added else base_trace
        )
        depth_limit_reached = False
        for depth in range(1, 5):
            if traced is None:
                break
            new_type_added = False
            for event in traced.get("events", ()):
                if event.get("kind") != "FIELD_READ_FROM_TYPED_RECEIVER":
                    continue
                receiver_origins = (
                    event.get("receiver_identity_origins", [])
                    + event.get("receiver_possible_identity_origins", [])
                )
                if not any(
                    any(
                        origin.startswith(label + "_FROM_TRACKED_RECEIVER_FIELD")
                        or origin.startswith(label + "_FROM_THIS_FIELD")
                        or origin.startswith(label + "_FROM_STATIC_FIELD")
                        for origin in receiver_origins
                    )
                    for label in tracked_field_labels
                ):
                    continue
                new_type_added = record_mediaitem_field_read(event, depth) or new_type_added
            if not new_type_added:
                break
            if depth == 4:
                depth_limit_reached = True
            traced = trace_method_identity(dex, method, flags, code_off, expanded_extra)

        value_flow_edges = []
        returned_field_values = []
        field_value_store_edges = []
        field_value_receiver_reads = [
            {
                "depth": row["depth"],
                "field_token": row["field_token"],
                "field_value_type_category": row["field_value_type_category"],
                "receiver_identity_origins": row["receiver_identity_origins"],
                "receiver_possible_identity_origins": row["receiver_possible_identity_origins"],
            }
            for row in field_reads if row["depth"] > 0
        ]
        if traced is not None:
            for event in traced.get("events", ()):
                origins = (
                    event.get("value_identity_origins", [])
                    + event.get("value_possible_identity_origins", [])
                )
                if event.get("kind") == "FIELD_WRITE_FROM_TYPED_VALUE" and any(
                    any(
                        origin.startswith(label + "_FROM_TRACKED_RECEIVER_FIELD")
                        or origin.startswith(label + "_FROM_THIS_FIELD")
                        or origin.startswith(label + "_FROM_STATIC_FIELD")
                        for origin in origins
                    )
                    for label in tracked_field_labels
                ):
                    instruction = by_pc.get(event.get("pc"))
                    if instruction is not None and instruction[0] in (0x5b, 0x67):
                        field_ref = audit.field_id(dex, instruction[1][1])
                        field_value_store_edges.append({
                            "field_token": token_parts("MEDIA_ITEM_FIELD_DEST", *field_ref),
                            "destination_field_type_category": event.get("field_value_type_category", "UNTRACKED"),
                            "receiver_is_this_on_all_paths": event.get("receiver_is_this_on_all_paths", False),
                            "receiver_identity_origins": event.get("receiver_identity_origins", []),
                            "receiver_possible_identity_origins": event.get("receiver_possible_identity_origins", []),
                            "value_identity_origins": event.get("value_identity_origins", []),
                            "value_possible_identity_origins": event.get("value_possible_identity_origins", []),
                        })
            for event in traced.get("events", ()):
                if event.get("kind") in ("CALL_WITH_TYPED_IDENTITY", "CALL_WITH_POSSIBLE_IDENTITY"):
                    callee = event.get("callee", {})
                    target = (callee.get("owner"), callee.get("method"), callee.get("signature"))
                    common = event.get("kind") == "CALL_WITH_TYPED_IDENTITY"
                    args = event.get("identity_arguments", ()) if common else event.get("possible_identity_arguments", ())
                    for arg in args:
                        label = arg.get("identity_type")
                        origins = arg.get("origins", arg.get("possible_origins", ()))
                        if label not in tracked_field_labels or not any(
                            "FROM_TRACKED_RECEIVER_FIELD" in origin
                            or "FROM_THIS_FIELD" in origin
                            or "FROM_STATIC_FIELD" in origin
                            for origin in origins
                        ):
                            continue
                        value_flow_edges.append({
                            "callee_token": method_token(target),
                            "callee_is_depth1_frontier": target in depth1_methods,
                            "role": event.get("role", "OTHER_METHOD"),
                            "identity_type": label,
                            "identity_origins": list(origins),
                            "identity_is_common": common,
                            "argument_position": arg.get("argument_position"),
                        })
                elif event.get("kind") == "RETURN_TYPED_IDENTITY":
                    label = event.get("identity_type")
                    origins = event.get("origins", ())
                    if label in tracked_field_labels and any(
                        "FROM_TRACKED_RECEIVER_FIELD" in origin
                        or "FROM_THIS_FIELD" in origin
                        or "FROM_STATIC_FIELD" in origin
                        for origin in origins
                    ):
                        returned_field_values.append({
                            "identity_type": label,
                            "identity_origins": list(origins),
                        })
        interprocedural_method_flows = []
        flow_queue = [
            (
                edge["callee_token"], edge["identity_type"], 1,
                edge.get("argument_position")
            )
            for edge in value_flow_edges
            if edge["identity_type"] in tracked_field_labels
        ]
        seen_flow_methods = set()
        flow_scan_truncated = False
        while flow_queue:
            target_token, identity_label, flow_depth, argument_position = flow_queue.pop(0)
            key = (target_token, identity_label, argument_position)
            if key in seen_flow_methods:
                continue
            seen_flow_methods.add(key)
            if len(seen_flow_methods) > MAX_UPSTREAM_METHODS or flow_depth > 4:
                flow_scan_truncated = True
                continue
            target_row = method_by_token.get(target_token)
            if target_row is None:
                interprocedural_method_flows.append({
                    "method_token": target_token,
                    "identity_type": identity_label,
                    "depth": flow_depth,
                    "seed_argument_position": argument_position,
                    "seed_register_resolved": False,
                    "defined_in_signed_dex": False,
                    "trace_complete": False,
                })
                continue
            callee_dex, callee_method, callee_flags, callee_code_off = target_row
            if callee_code_off is None:
                interprocedural_method_flows.append({
                    "method_token": target_token,
                    "identity_type": identity_label,
                    "depth": flow_depth,
                    "seed_argument_position": argument_position,
                    "seed_register_resolved": False,
                    "defined_in_signed_dex": True,
                    "has_code": False,
                    "trace_complete": False,
                })
                continue
            seed_register = parameter_register_for_logical_argument(
                callee_dex, callee_method, callee_flags, callee_code_off, argument_position
            )
            if seed_register is None:
                interprocedural_method_flows.append({
                    "method_token": target_token,
                    "identity_type": identity_label,
                    "depth": flow_depth,
                    "seed_argument_position": argument_position,
                    "seed_register_resolved": False,
                    "defined_in_signed_dex": True,
                    "has_code": True,
                    "trace_complete": False,
                })
                continue
            callee_features = inspect_method_features(
                callee_dex, callee_method, callee_flags, callee_code_off, api_params
            )
            callee_trace = trace_method_identity(
                callee_dex, callee_method, callee_flags, callee_code_off,
                expanded_extra,
                {seed_register: identity_label + "_PARAMETER_FROM_CALLER"}
            )
            callee_instructions = list(audit.instructions(callee_dex, callee_code_off))
            callee_by_pc = {pc: (op, words) for pc, op, words in callee_instructions}
            object_field_reads = []
            object_call_edges = []
            source_string_call_edges = []
            object_return_edges = []
            object_store_edges = []
            if callee_trace is not None:
                for callee_event in callee_trace.get("events", ()):
                    if callee_event.get("kind") == "FIELD_READ_FROM_TYPED_RECEIVER":
                        receiver_origins = (
                            callee_event.get("receiver_identity_origins", [])
                            + callee_event.get("receiver_possible_identity_origins", [])
                        )
                        if any(
                            origin.startswith(identity_label + "_PARAMETER")
                            or origin.startswith(identity_label + "_FROM_TRACKED_RECEIVER_FIELD")
                            or origin.startswith(identity_label + "_FROM_THIS_FIELD")
                            or origin.startswith(identity_label + "_FROM_STATIC_FIELD")
                            for origin in receiver_origins
                        ):
                            instruction = callee_by_pc.get(callee_event.get("pc"))
                            if instruction is not None and instruction[0] == 0x54:
                                field_ref = audit.field_id(callee_dex, instruction[1][1])
                                object_field_reads.append({
                                    "field_token": token_parts("MEDIA_ITEM_INTERPROC_FIELD", *field_ref),
                                    "field_value_type_category": callee_event.get("field_value_type_category", "UNTRACKED"),
                                    "receiver_identity_origins": callee_event.get("receiver_identity_origins", []),
                                    "receiver_possible_identity_origins": callee_event.get("receiver_possible_identity_origins", []),
                                })
                    if callee_event.get("kind") in ("CALL_WITH_TYPED_IDENTITY", "CALL_WITH_POSSIBLE_IDENTITY"):
                        callee_info = callee_event.get("callee", {})
                        next_target = (
                            callee_info.get("owner"),
                            callee_info.get("method"),
                            callee_info.get("signature"),
                        )
                        common = callee_event.get("kind") == "CALL_WITH_TYPED_IDENTITY"
                        args = (
                            callee_event.get("identity_arguments", ())
                            if common else callee_event.get("possible_identity_arguments", ())
                        )
                        matching_args = [
                            arg for arg in args
                            if arg.get("identity_type") == identity_label
                            and any(
                                origin.startswith(identity_label + "_PARAMETER")
                                or origin.startswith(identity_label + "_FROM_TRACKED_RECEIVER_FIELD")
                                or origin.startswith(identity_label + "_FROM_THIS_FIELD")
                                or origin.startswith(identity_label + "_FROM_STATIC_FIELD")
                                for origin in arg.get("origins", arg.get("possible_origins", ()))
                            )
                        ]
                        if matching_args:
                            edge = {
                                "callee_token": method_token(next_target),
                                "role": callee_event.get("role", "OTHER_METHOD"),
                                "identity_is_common": common,
                                "arguments": [
                                    {
                                        "position": arg.get("argument_position"),
                                        "identity_type": arg.get("identity_type"),
                                        "origins": arg.get("origins", arg.get("possible_origins", [])),
                                    }
                                    for arg in matching_args
                                ],
                            }
                            object_call_edges.append(edge)
                            for matching_arg in matching_args:
                                flow_queue.append((
                                    edge["callee_token"], identity_label, flow_depth + 1,
                                    matching_arg.get("argument_position")
                                ))
                        string_args = [
                            arg for arg in args
                            if arg.get("identity_type") == "STRING"
                            and any(
                                "FROM_TRACKED_RECEIVER_FIELD" in origin
                                or "FROM_THIS_FIELD" in origin
                                or "FROM_STATIC_FIELD" in origin
                                for origin in arg.get("origins", arg.get("possible_origins", ()))
                            )
                        ]
                        if string_args:
                            source_string_call_edges.append({
                                "callee_token": method_token(next_target),
                                "role": callee_event.get("role", "OTHER_METHOD"),
                                "identity_is_common": common,
                                "arguments": [
                                    {
                                        "position": arg.get("argument_position"),
                                        "identity_type": arg.get("identity_type"),
                                        "origins": arg.get("origins", arg.get("possible_origins", [])),
                                    }
                                    for arg in string_args
                                ],
                            })
                    if callee_event.get("kind") == "RETURN_TYPED_IDENTITY":
                        origins = callee_event.get("origins", ())
                        if any(
                            origin.startswith(identity_label + "_PARAMETER")
                            or origin.startswith(identity_label + "_FROM_TRACKED_RECEIVER_FIELD")
                            or origin.startswith(identity_label + "_FROM_THIS_FIELD")
                            or origin.startswith(identity_label + "_FROM_STATIC_FIELD")
                            or "FROM_TRACKED_RECEIVER_FIELD" in origin
                            for origin in origins
                        ):
                            object_return_edges.append({
                                "identity_type": callee_event.get("identity_type"),
                                "identity_origins": list(origins),
                            })
                    if callee_event.get("kind") == "FIELD_WRITE_FROM_TYPED_VALUE":
                        origins = (
                            callee_event.get("value_identity_origins", [])
                            + callee_event.get("value_possible_identity_origins", [])
                        )
                        if any(
                            origin.startswith(identity_label + "_PARAMETER")
                            or origin.startswith(identity_label + "_FROM_TRACKED_RECEIVER_FIELD")
                            or origin.startswith(identity_label + "_FROM_THIS_FIELD")
                            or origin.startswith(identity_label + "_FROM_STATIC_FIELD")
                            for origin in origins
                        ):
                            instruction = callee_by_pc.get(callee_event.get("pc"))
                            if instruction is not None and instruction[0] in (0x5b, 0x67):
                                field_ref = audit.field_id(callee_dex, instruction[1][1])
                                object_store_edges.append({
                                    "field_token": token_parts("MEDIA_ITEM_INTERPROC_DEST", *field_ref),
                                    "destination_field_type_category": callee_event.get("field_value_type_category", "UNTRACKED"),
                                    "receiver_identity_origins": callee_event.get("receiver_identity_origins", []),
                                    "value_identity_origins": callee_event.get("value_identity_origins", []),
                                    "value_possible_identity_origins": callee_event.get("value_possible_identity_origins", []),
                                })
            interprocedural_method_flows.append({
                "method_token": target_token,
                "identity_type": identity_label,
                "depth": flow_depth,
                "seed_argument_position": argument_position,
                "seed_register_resolved": True,
                "seed_register": seed_register,
                "defined_in_signed_dex": True,
                "has_code": True,
                "trace_complete": callee_trace is not None,
                "fileinfo_trackid_call_count": callee_features["fileinfo_trackid_call_count"],
                "tca_creator_string_call_count": callee_features["tca_creator_string_call_count"],
                "track_field_read_count": callee_features["track_field_read_count"],
                "mediaitem_field_read_count": callee_features["mediaitem_field_read_count"],
                "source_role_call_count": callee_features["source_role_call_count"],
                "media_id_builder_put_count": callee_features["media_id_builder_put_count"],
                "object_field_reads": object_field_reads[:MAX_IDENTITY_EDGES],
                "object_call_edges": object_call_edges[:MAX_IDENTITY_EDGES],
                "source_string_call_edges": source_string_call_edges[:MAX_IDENTITY_EDGES],
                "object_return_edges": object_return_edges[:MAX_IDENTITY_EDGES],
                "object_store_edges": object_store_edges[:MAX_IDENTITY_EDGES],
            })
        mediaitem_depth2_field_flows.append({
            "method_token": method_token(method),
            "trace_complete": traced is not None,
            "field_read_depth_limit_reached": depth_limit_reached,
            "mediaitem_field_reads": field_reads[:MAX_IDENTITY_EDGES],
            "field_value_call_edges": value_flow_edges[:MAX_IDENTITY_EDGES],
            "field_value_return_edges": returned_field_values[:MAX_IDENTITY_EDGES],
            "field_value_store_edges": field_value_store_edges[:MAX_IDENTITY_EDGES],
            "field_value_receiver_reads": field_value_receiver_reads[:MAX_IDENTITY_EDGES],
            "interprocedural_method_flows": interprocedural_method_flows[:MAX_IDENTITY_EDGES],
            "interprocedural_scan_truncated": flow_scan_truncated,
        })

    writer_features = []
    writer_trace_rows = []
    for row_id in sorted(writer_rows):
        dex, method, flags, code_off = method_rows[row_id]
        features = inspect_method_features(dex, method, flags, code_off, api_params)
        writer_features.append(features)
        trace = trace_method_identity(dex, method, flags, code_off, dynamic_extra)
        for site in [item for item in writer_sites if item["row_id"] == row_id]:
            write_origins = []
            writer_call_edges = []
            if trace is not None:
                for event in trace.get("events", ()):
                    if event.get("kind") in ("CALL_WITH_TYPED_IDENTITY", "CALL_WITH_POSSIBLE_IDENTITY"):
                        callee = event.get("callee", {})
                        target = (callee.get("owner"), callee.get("method"), callee.get("signature"))
                        args = event.get("identity_arguments", event.get("possible_identity_arguments", ()))
                        typed_args = [
                            {
                                "position": arg.get("argument_position"),
                                "identity_type": arg.get("identity_type"),
                                "origins": arg.get("origins", arg.get("possible_origins", [])),
                            }
                            for arg in args
                            if arg.get("identity_type") in (
                                "TRACK", "TRACK_WRAPPER", "MEDIA_ITEM", "MEDIA_METADATA",
                                "MEDIA_METADATA_COMPAT", "MEDIA_METADATA_BUILDER",
                                "MEDIA_METADATA_COMPAT_BUILDER", "STRING"
                            )
                        ]
                        if typed_args:
                            writer_call_edges.append({
                                "callee_token": method_token(target),
                                "callee_owner": target[0],
                                "callee_method": target[1],
                                "callee_signature": target[2],
                                "callee_owner_category": owner_category(target[0]),
                                "role": event.get("role", "OTHER_METHOD"),
                                "identity_is_common": event.get("kind") == "CALL_WITH_TYPED_IDENTITY",
                                "arguments": typed_args,
                            })
                    if event.get("kind") == "FIELD_WRITE_TYPED_FIELD" and event.get("pc") == site["write_pc"]:
                        write_origins.append({
                            "identity_type": event.get("identity_type"),
                            "receiver_is_this_on_all_paths": event.get("receiver_is_this_on_all_paths", False),
                            "receiver_identity_origins": event.get("receiver_identity_origins", []),
                            "receiver_possible_identity_origins": event.get("receiver_possible_identity_origins", []),
                            "value_identity_origins": event.get("value_identity_origins", []),
                            "value_possible_identity_origins": event.get("value_possible_identity_origins", []),
                        })
            writer_trace_rows.append({
                "writer_token": method_token(method),
                "field_token": site["field_token"],
                "write_pc": site["write_pc"],
                "value_register": site["value_register"],
                "receiver_register": site["receiver_register"],
                "write_kind": site["write_kind"],
                "value_identity_origins": write_origins,
                "writer_method_call_edges": writer_call_edges[:MAX_IDENTITY_EDGES],
                "trace_complete": trace is not None,
            })

    producer_method_rows = {
        method_token(method_rows[row_id][1]): method_rows[row_id]
        for row_id in producer_rows
    }
    metadata_field_same_instance_joins = []
    for producer_trace in producer_trace_rows:
        producer_token = producer_trace["producer_token"]
        producer_row = producer_method_rows.get(producer_token)
        if producer_row is None:
            continue
        producer_dex, producer_method, _producer_flags, producer_code_off = producer_row
        try:
            cfg, dominators, ancestors = control_flow_dominators(producer_dex, producer_code_off)
        except (ValueError, audit.DexError, KeyError, IndexError, TypeError):
            continue
        reads = producer_trace.get("metadata_field_read_identity_edges", ())
        for read in reads:
            read_pc = read.get("read_pc")
            read_origins = {
                origin for origin in read.get("receiver_identity_origins", ())
                if "_NEW_INSTANCE_AT_" in origin
            }
            if read_pc not in cfg["reachable"] or not read_origins:
                continue
            for origin in read_origins:
                matching_writes = []
                for writer in writer_trace_rows:
                    if (
                        writer["writer_token"] != producer_token
                        or writer["field_token"] != read["field_token"]
                    ):
                        continue
                    for event in writer.get("value_identity_origins", ()):
                        if origin in event.get("receiver_identity_origins", ()):
                            matching_writes.append((writer, event))
                prior_writes = [
                    pair for pair in matching_writes
                    if pair[0]["write_pc"] in ancestors[read_pc]
                    and pair[0]["write_pc"] < read_pc
                ]
                dominating_writes = [
                    pair for pair in prior_writes
                    if pair[0]["write_pc"] in dominators[read_pc]
                ]
                final_candidates = []
                for candidate in dominating_writes:
                    candidate_pc = candidate[0]["write_pc"]
                    if all(
                        other[0]["write_pc"] == candidate_pc
                        or other[0]["write_pc"] in dominators[candidate_pc]
                        for other in prior_writes
                    ):
                        final_candidates.append(candidate)
                unique_final = final_candidates[0] if len(final_candidates) == 1 else None
                for writer, event in matching_writes:
                    if writer["write_pc"] >= read_pc:
                        continue
                    metadata_field_same_instance_joins.append({
                        "producer_token": producer_token,
                        "field_token": read["field_token"],
                        "instance_origin": origin,
                        "write_pc": writer["write_pc"],
                        "read_pc": read_pc,
                        "same_receiver_instance_proven": True,
                        "write_precedes_read": True,
                        "write_dominates_read": writer["write_pc"] in dominators[read_pc],
                        "unique_final_writer_for_read": (
                            unique_final is not None
                            and unique_final[0]["write_pc"] == writer["write_pc"]
                        ),
                        "value_identity_origins": event.get("value_identity_origins", []),
                        "value_possible_identity_origins": event.get("value_possible_identity_origins", []),
                    })

    writer_value_source_traces = []
    seen_writer_value_callees = set()
    for site in writer_sites:
        dex, method, flags, code_off = method_rows[site["row_id"]]
        source = resolve_writer_value_source(dex, method, flags, code_off, site)
        row = {
            "writer_token": method_token(method),
            "field_token": site["field_token"],
            "write_pc": site["write_pc"],
            "value_source": source,
        }
        if source.get("kind") == "METHOD_RETURN":
            callee_row = method_by_token.get(source.get("callee_token"))
            if callee_row is None:
                row["callee_defined_in_signed_dex"] = False
            else:
                callee_dex, callee_method, callee_flags, callee_code_off = callee_row
                row["callee_defined_in_signed_dex"] = True
                row["callee_has_code"] = callee_code_off is not None
                if callee_code_off:
                    callee_features = inspect_method_features(
                        callee_dex, callee_method, callee_flags, callee_code_off, api_params
                    )
                    callee_trace = trace_method_identity(
                        callee_dex, callee_method, callee_flags, callee_code_off, dynamic_extra
                    )
                    row["callee_features"] = {
                        "track_formal_count": callee_features["track_formal_count"],
                        "mediaitem_formal_count": callee_features["mediaitem_formal_count"],
                        "track_field_read_count": callee_features["track_field_read_count"],
                        "mediaitem_field_read_count": callee_features["mediaitem_field_read_count"],
                        "tca_creator_string_call_count": callee_features["tca_creator_string_call_count"],
                        "fileinfo_trackid_call_count": callee_features["fileinfo_trackid_call_count"],
                        "media_id_builder_put_count": callee_features["media_id_builder_put_count"],
                        "same_method_track_origin_joins": callee_features["same_method_track_origin_joins"],
                    }
                    row["callee_identity_events"] = [
                        {
                            "kind": event.get("kind"),
                            "identity_type": event.get("identity_type"),
                            "origins": event.get("origins", []),
                            "role": event.get("role"),
                            "callee_token": (
                                method_token((
                                    event.get("callee", {}).get("owner"),
                                    event.get("callee", {}).get("method"),
                                    event.get("callee", {}).get("signature"),
                                ))
                                if event.get("callee") else None
                            ),
                        }
                        for event in (callee_trace or {}).get("events", ())
                        if event.get("kind") in (
                            "FIELD_READ_TYPED_IDENTITY",
                            "FIELD_STORE_TYPED_IDENTITY",
                            "RETURN_TYPED_IDENTITY",
                            "CALL_WITH_TYPED_IDENTITY",
                            "CALL_WITH_POSSIBLE_IDENTITY",
                        )
                    ][:MAX_IDENTITY_EDGES]
                    seen_writer_value_callees.add(source.get("callee_token"))
        writer_value_source_traces.append(row)

    writer_upstream_depths = summarize_metadata_field_writer_upstream(
        method_rows, reverse_calls, writer_rows, writer_methods, dynamic_extra, api_params
    ) if writer_methods else []

    return {
        "upstream_hops_scanned": len(depth_reports),
        "upstream_depths": depth_reports,
        "depth2_mediaitem_field_flow": mediaitem_depth2_field_flows,
        "producer_setmetadata_identity_trace": producer_trace_rows,
        "producer_source_string_origin_features": producer_source_features,
        "same_method_creator_fileinfo_join_count": sum(
            row["same_method_track_origin_joins"]["creator_to_fileinfo_same_method"]
            for row in producer_source_features
        ),
        "same_method_creator_media_id_join_count": sum(
            row["same_method_track_origin_joins"]["creator_to_media_id_same_method"]
            for row in producer_source_features
        ),
        "same_method_fileinfo_media_id_join_count": sum(
            row["same_method_track_origin_joins"]["fileinfo_to_media_id_same_method"]
            for row in producer_source_features
        ),
        "upstream_track_identity_edge_found": any_track_identity_edge,
        "upstream_mediaitem_identity_edge_found": any_mediaitem_identity_edge,
        "upstream_media_metadata_identity_edge_found": any_metadata_identity_edge,
        "upstream_track_string_origin_candidate_method_tokens": sorted(candidate_tokens)[:64],
        "producer_metadata_field_reads": producer_metadata_field_reads[:MAX_IDENTITY_EDGES],
        "metadata_field_token_count": len(metadata_field_refs),
        "metadata_field_tokens": sorted(
            token_parts("MEDIA_METADATA_FIELD", *field_ref) for field_ref in metadata_field_refs
        )[:MAX_IDENTITY_EDGES],
        "metadata_field_writer_site_count": len(writer_sites),
        "metadata_field_writer_method_count": len(writer_methods),
        "metadata_field_writer_trace": writer_trace_rows[:MAX_IDENTITY_EDGES],
        "metadata_field_same_instance_joins": metadata_field_same_instance_joins[:MAX_IDENTITY_EDGES],
        "metadata_field_same_instance_join_count": len(metadata_field_same_instance_joins),
        "metadata_field_writer_value_source_traces": writer_value_source_traces[:MAX_IDENTITY_EDGES],
        "metadata_field_writer_value_callee_count": len(seen_writer_value_callees),
        "metadata_field_writer_source_features": writer_features[:MAX_IDENTITY_EDGES],
        "metadata_field_writer_upstream_depths": writer_upstream_depths,
        "metadata_field_owner_identity_type_added": bool(metadata_field_refs),
        "call_graph_edge_count": call_edges,
        "upstream_method_scan_count": visited,
        "method_tokens_are_sha256_prefixes": True,
        "raw_original_method_or_field_names_exported": False,
        "exact_source_to_mediasession_revision_proven": False,
    }


def inspect(splits):
    producers = {}
    visited = 0
    for apk in splits:
        with zipfile.ZipFile(apk) as archive:
            for entry in archive.infolist():
                if not re.fullmatch(r"classes[0-9]*\.dex", entry.filename):
                    continue
                dex = audit.Dex(archive.read(entry.filename))
                for method, _flags, code in audit.method_definitions_with_flags(dex):
                    if not code:
                        continue
                    visited += 1
                    if visited > MAX_METHODS:
                        raise ValueError("A1_405_MEDIA_PRODUCER_METHOD_BOUND")
                    targets = []
                    source_calls = set()
                    track_fields = track_calls = item_calls = builder_puts = media_keys = 0
                    for _pc, op, words in audit.instructions(dex, code):
                        if op in (0x1a, 0x1b):
                            index = words[1] if op == 0x1a else words[1] | (words[2] << 16)
                            if dex.string(index) in ("android.media.metadata.MEDIA_ID", "MEDIA_ID"):
                                media_keys += 1
                        if op in READ_FIELD_OPS:
                            owner, _name, field_type = audit.field_id(dex, words[1])
                            if owner == TRACK or field_type == TRACK:
                                track_fields += 1
                        if op not in audit.INVOKES:
                            continue
                        callee = dex.method(words[1])
                        if is_metadata_setter(callee):
                            targets.append(kind(callee))
                        if callee[0] == "Landroid/media/MediaMetadata$Builder;" and callee[1] == "putString":
                            builder_puts += 1
                        if callee[0] == TRACK:
                            track_calls += 1
                        if callee[0] == ITEM:
                            item_calls += 1
                        if callee[0] in SOURCES:
                            source_calls.add(SOURCES[callee[0]])
                    if targets:
                        if method in producers or len(producers) >= MAX_PRODUCERS:
                            raise ValueError("A1_405_MEDIA_PRODUCER_DUPLICATE_OR_BOUND")
                        producers[method] = {
                            "targets": targets,
                            "track_formal": TRACK in audit.parse_types(method[2]),
                            "item_formal": ITEM in audit.parse_types(method[2]),
                            "track_fields": track_fields,
                            "track_calls": track_calls,
                            "item_calls": item_calls,
                            "builder_puts": builder_puts,
                            "media_keys": media_keys,
                            "source_calls": len(source_calls),
                            "role": SOURCES.get(method[0], "OTHER"),
                        }

    onehop = 0
    onehop_track = 0
    onehop_item = 0
    onehop_roles = {}
    if producers:
        for apk in splits:
            with zipfile.ZipFile(apk) as archive:
                for entry in archive.infolist():
                    if not re.fullmatch(r"classes[0-9]*\.dex", entry.filename):
                        continue
                    dex = audit.Dex(archive.read(entry.filename))
                    for caller, _flags, code in audit.method_definitions_with_flags(dex):
                        if not code:
                            continue
                        for _pc, op, words in audit.instructions(dex, code):
                            if op not in audit.INVOKES or dex.method(words[1]) not in producers:
                                continue
                            onehop += 1
                            if onehop > MAX_UPSTREAM:
                                raise ValueError("A1_405_MEDIA_PRODUCER_UPSTREAM_BOUND")
                            onehop_track += int(TRACK in audit.parse_types(caller[2]))
                            onehop_item += int(ITEM in audit.parse_types(caller[2]))
                            role = SOURCES.get(caller[0], "OTHER")
                            onehop_roles[role] = onehop_roles.get(role, 0) + 1

    types = {}
    roles = {}
    for value in producers.values():
        for label in value["targets"]:
            types[label] = types.get(label, 0) + 1
        roles[value["role"]] = roles.get(value["role"], 0) + 1
    facts = {
        "signed_methods_scanned": visited,
        "mediasession_metadata_setter_call_count": sum(map(len, (v["targets"] for v in producers.values()))),
        "direct_producer_method_count": len(producers),
        "direct_target_categories": dict(sorted(types.items())),
        "direct_producer_owner_categories": dict(sorted(roles.items())),
        "direct_producer_track_formal_count": sum(v["track_formal"] for v in producers.values()),
        "direct_producer_mediaitem_formal_count": sum(v["item_formal"] for v in producers.values()),
        "direct_producer_track_field_read_count": sum(v["track_fields"] for v in producers.values()),
        "direct_producer_track_model_call_count": sum(v["track_calls"] for v in producers.values()),
        "direct_producer_mediaitem_model_call_count": sum(v["item_calls"] for v in producers.values()),
        "direct_producer_metadata_builder_put_count": sum(v["builder_puts"] for v in producers.values()),
        "direct_producer_media_id_literal_count": sum(v["media_keys"] for v in producers.values()),
        "direct_producer_source_role_count": sum(v["source_calls"] for v in producers.values()),
        "onehop_caller_count": onehop,
        "onehop_track_formal_count": onehop_track,
        "onehop_mediaitem_formal_count": onehop_item,
        "onehop_owner_role_categories": dict(sorted(onehop_roles.items())),
        "exact_source_to_mediasession_revision_proven": False,
        "raw_original_identity_or_binary_exported": False,
        "verdict": ("PRODUCER_CANDIDATE_REQUIRES_SAME_OBJECT_RUNTIME_JOIN"
                    if producers else "NO_DIRECT_SIGNED_MEDIASESSION_METADATA_CALLSITE"),
    }
    facts.update(inspect_upstream_identity(splits, set(producers)))
    return facts


def run(xapk):
    if (os.environ.get("GITHUB_ACTIONS") != "true"
            or os.environ.get("GITHUB_REPOSITORY") != "manufact-test/nomusic"):
        raise RuntimeError("A1_405_MEDIA_PRODUCER_PRIVATE_CI_ONLY")
    if (not xapk.is_file() or xapk.stat().st_size != trusted.PINNED_XAPK_BYTES
            or trusted.sha256_file(xapk) != trusted.PINNED_XAPK_SHA256):
        raise ValueError("A1_405_PINNED_XAPK_REQUIRED")
    with tempfile.TemporaryDirectory(prefix="celikom-a1-405-producer-") as tmp:
        splits = audit.unbundle_candidate(xapk, Path(tmp))
        if (len(splits) != 16
                or audit.verify_split_set(splits).get("verified_issuer_signed_splits") != 16):
            raise ValueError("A1_405_SIGNED_SPLITS_REQUIRED")
        bases = [apk for apk in splits if not trusted.package_metadata(apk).get("split")]
        if (len(bases) != 1
                or trusted.sha256_file(bases[0]) != trusted.PINNED_BASE_APK_SHA256):
            raise ValueError("A1_405_SIGNED_BASE_REQUIRED")
        return inspect(splits)


def selftest():
    assert is_metadata_setter(("Landroid/media/session/MediaSession;",
                              "setMetadata", "(Landroid/media/MediaMetadata;)V"))
    assert not is_metadata_setter(("Landroid/media/session/MediaSession;",
                                  "setPlaybackState", "(Ljava/lang/Object;)V"))
    assert kind(("Landroid/media/session/MediaSession;", "setMetadata", "")) == "ANDROID_MEDIASESSION"
    assert SOURCES["LGp0;"] == "TRACK_REQUEST"
    assert len(method_token(("Lx;", "m", "()V"))) == 16
    assert TRACE_EXTRA_IDENTITY_TYPES["Ljava/lang/String;"] == "STRING"
    print("A1_405_MEDIA_PRODUCER_SELFTEST_PASS")


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("--xapk", type=Path)
    parser.add_argument("--selftest", action="store_true")
    args = parser.parse_args()
    if args.selftest:
        selftest()
    else:
        if args.xapk is None:
            parser.error("--xapk required")
        print("A1_405_SIGNED_MEDIA_PRODUCER=" + json.dumps(
            run(args.xapk), sort_keys=True, separators=(",", ":")))
