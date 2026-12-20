#!/usr/bin/env python3
"""Read-only issuer-signed #120 Album/Track semantic accessor candidate audit.

Whitelisted original getter/field NAMES and exact DEX register/type shapes
only. A getter candidate is NOT an albumId/edition/current-source proof.
Never emit vendor method descriptors, field names outside allowlist, values,
private media, signatures, or any bundled APK data.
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
from a1_private_track_id_api_provenance import (
    api_parameter_labels, logical_argument_register, BRANCHES,
)
from audit_native_register_bridge import move_object_registers
from a1_albumid_cfg_formal_provenance import (
    must_original_album_field, exact_written_register,
    diagnose_original_album_argument, class_relations_for_dex,
)
from trace_native_callers import uleb
from trace_playaudio_boundary import _encoded_value

audit = trusted.audit
MODELS = {
    "album": "Lru/yandex/music/data/audio/Album;",
    "track": "Lru/yandex/music/data/audio/o;",
}
FIELD_LABELS = {
    "id": "id", "albumid": "albumid", "editionid": "editionid",
    "versionid": "versionid", "realid": "realid",
    "trackid": "trackid", "generation": "generation",
}
GETTER_LABELS = {
    "getId": "id", "getAlbumId": "albumid",
    "getEditionId": "editionid", "getVersionId": "versionid",
    "getRealId": "realid", "getTrackId": "trackid",
    "getGeneration": "generation",
}
ID_TYPES = {"J", "I", "Ljava/lang/String;", "Ljava/lang/Long;",
            "Ljava/lang/Integer;"}
MAX_MEMBER_CANDIDATES = 256
# Exact already-known #120 source chain owners only. This is a bounded
# callsite proximity audit, NOT ID semantics or active source proof.
SOURCE_ROLES = {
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
ALBUM_STRING_GETTER = (MODELS["album"], "if", "()Ljava/lang/String;")


def direct_getter_field(dex, code_off, owner, return_type):
    """Only direct this.iget -> same register return; no branch/invoke."""
    if not code_off:
        return None
    size = dex.u16(code_off)
    params = dex.u16(code_off + 2)
    if params != 1 or size < params:
        return None
    this_reg = size - params
    ins = list(audit.instructions(dex, code_off))
    # Exact two-instruction getter avoids conflating a computed value with ID.
    if len(ins) != 2:
        return None
    _, op, words = ins[0]
    _, ret_op, ret_words = ins[1]
    if op not in (0x52, 0x53, 0x54):
        return None
    if ((words[0] >> 12) & 0x0F) != this_reg:
        return None
    dest = (words[0] >> 8) & 0x0F
    if (ret_words[0] >> 8) != dest:
        return None
    if return_type == "J":
        if op != 0x53 or ret_op != 0x10:
            return None
    elif return_type == "I":
        if op != 0x52 or ret_op != 0x0f:
            return None
    elif return_type.startswith("L"):
        if op != 0x54 or ret_op != 0x11:
            return None
    else:
        return None
    field_owner, field_name, field_type = audit.field_id(dex, words[1])
    if field_owner != owner or field_type != return_type:
        return None
    return FIELD_LABELS.get(re.sub(r"[_-]", "", field_name.lower())), field_type


def exact_album_if_to_album_id_api_arg(dex, method, flags, off, instructions, call_index, arg_reg):
    """No branch or intermediate producer: exact Album.if result feeds @albumId."""
    if arg_reg is None:
        return False
    current = arg_reg
    for j in range(call_index - 1, -1, -1):
        _pc, op, words = instructions[j]
        if op in BRANCHES:
            return False
        moved = move_object_registers(op, words)
        if moved is not None and moved[0] == current:
            current = moved[1]
            continue
        if exact_written_register(op, words, audit) != current:
            continue
        if op != 0x0c or j == 0:
            return False
        prev_pc, prev_op, prev_words = instructions[j-1]
        return prev_op in audit.INVOKES and dex.method(prev_words[1]) == ALBUM_STRING_GETTER
    return False


def original_album_id_argument_kind(dex, caller, flags, code_off, ins, call_index, arg_reg):
    """Bounded 10-callsite producer census, no field/method names or values."""
    if arg_reg is None:
        return "ARGUMENT_REGISTER_UNAVAILABLE"
    current = arg_reg
    for j in range(call_index - 1, -1, -1):
        _pc, op, words = ins[j]
        if op in BRANCHES:
            return "BRANCH_PATH_UNPROVEN"
        moved = move_object_registers(op, words)
        if moved is not None and moved[0] == current:
            current = moved[1]
            continue
        if exact_written_register(op, words, audit) != current:
            continue
        if op in (0x1a, 0x1b):
            return "CONSTANT_STRING_NOT_ALBUM_OBJECT"
        if op == 0x54:
            owner, _name, _type = audit.field_id(dex, words[1])
            return ("DIRECT_ALBUM_MODEL_FIELD" if owner == MODELS["album"]
                    else "DIRECT_TRACK_MODEL_FIELD" if owner == MODELS["track"]
                    else "OTHER_OBJECT_FIELD")
        if op == 0x0c and j:
            prev_op, prev_words = ins[j-1][1:]
            if prev_op in audit.INVOKES:
                target = dex.method(prev_words[1])
                return ("ALBUM_IF_DIRECT_GETTER" if target == ALBUM_STRING_GETTER
                    else "OTHER_ALBUM_METHOD" if target[0] == MODELS["album"]
                    else "TRACK_MODEL_METHOD" if target[0] == MODELS["track"]
                    else "OTHER_METHOD_RETURN")
        return "UNPROVEN_LOCAL_REGISTER_WRITE"
    # If not written locally, only a formal String parameter is classifiable.
    width = dex.u16(code_off)
    params = dex.u16(code_off+2)
    if params > width:
        return "CALLER_REGISTER_WINDOW_INVALID"
    reg = width - params + (0 if flags & 0x8 else 1)
    for typ in audit.parse_types(caller[2]):
        if reg == current:
            return "FORMAL_STRING_PARAMETER" if typ == "Ljava/lang/String;" else "OTHER_FORMAL_PARAMETER"
        reg += 2 if typ in ("J", "D") else 1
    return "UNKNOWN_ORIGINAL_PRODUCER"


def other_annotated_album_id_field_role(dex, instructions, call_index, arg_reg):
    """Classify ONLY a direct field reaching signed API @albumId.

    No raw vendor owner/field names, values, objects or inferred selected
    identity. A conditional branch makes this proof unavailable.
    """
    if arg_reg is None:
        return "UNPROVEN_REGISTER"
    current=arg_reg
    for j in range(call_index-1,-1,-1):
        _pc,op,words=instructions[j]
        if op in BRANCHES:
            return "BRANCH_PATH_UNPROVEN"
        moved=move_object_registers(op,words)
        if moved is not None and moved[0]==current:
            current=moved[1]
            continue
        if exact_written_register(op,words,audit)!=current:
            continue
        if op!=0x54:
            return "NOT_DIRECT_OBJECT_FIELD"
        owner,_field_name,_typ=audit.field_id(dex,words[1])
        if owner==MODELS["album"]:
            return "PUBLISHER_ALBUM_MODEL"
        if owner==MODELS["track"]:
            return "PUBLISHER_TRACK_MODEL"
        if owner in SOURCE_ROLES:
            return "EXACT_SOURCE_ROLE_" + SOURCE_ROLES[owner]
        if owner.startswith("Lru/yandex/music/data/audio/"):
            return "OTHER_PUBLISHER_AUDIO_MODEL"
        if owner.startswith("Lcom/yandex/music/shared/player/"):
            return "OTHER_PUBLISHER_PLAYER_MODEL"
        if owner.startswith("Lcom/yandex/"):
            return "OTHER_PUBLISHER_YANDEX_MODEL"
        return "OTHER_OWNER_NOT_SOURCE_BOUND"
    return "NO_DIRECT_FIELD_ORIGIN"




def inspect_albumid_upstream_hops(splits,initial_formals,max_depth=5):
    """Trace only exact String formals used by signed @albumId callsites.

    Reports finite role/origin enums and parameter ordinals only. Method
    descriptors, names, field names, values and vendor bytes stay private.
    """
    frontier=[]
    for method,formal_index,api_callsite in initial_formals:
        item=(method,formal_index,api_callsite,1)
        if item not in frontier:
            frontier.append(item)
    seen=set(frontier)
    rows=[]
    ordinal=0
    depth_limit_reached=False
    for depth in range(1,max_depth+1):
        active=[x for x in frontier if x[3]==depth]
        if not active:
            break
        targets={}
        for target_method,formal_index,api_callsite,_ in active:
            targets.setdefault(target_method,set()).add((formal_index,api_callsite))
        next_frontier=[]
        for apk in splits:
            with zipfile.ZipFile(apk) as archive:
                for entry in archive.infolist():
                    if not re.fullmatch(r"classes[0-9]*\.dex",entry.filename):
                        continue
                    dex=audit.Dex(archive.read(entry.filename))
                    class_relations=class_relations_for_dex(dex)
                    for method,flags,off in audit.method_definitions_with_flags(dex):
                        if not off:
                            continue
                        ins=list(audit.instructions(dex,off))
                        if not ins:
                            continue
                        caller_role=("ALBUM_MODEL" if method[0]==MODELS["album"]
                            else "TRACK_MODEL" if method[0]==MODELS["track"]
                            else SOURCE_ROLES.get(method[0],"OTHER_CALLER"))
                        for index,(_pc,op,words) in enumerate(ins):
                            if op not in audit.INVOKES:
                                continue
                            callee=dex.method(words[1])
                            matches=targets.get(callee)
                            if not matches:
                                continue
                            for formal_index,api_callsite in sorted(matches):
                                logical_index=formal_index+(0 if op in (0x71,0x77) else 1)
                                reg=logical_argument_register(op,words,callee,logical_index)
                                if reg is None:
                                    diagnostic={
                                        "origin_categories":[],
                                        "boundary_reason":"INVOKE_ARGUMENT_REGISTER_UNAVAILABLE",
                                        "branch_instruction_count":0,
                                        "switch_instruction_count":0,
                                        "formal_counts":{"album":0,"track":0,"string":0,"other":0},
                                        "unknown_opcode_effects":[],
                                    }
                                    cfg="CFG_UNSUPPORTED_INVOKE_KIND"
                                else:
                                    diagnostic=diagnose_original_album_argument(
                                        dex,method,flags,off,ins,index,reg,
                                        audit,move_object_registers,caller_role,SOURCE_ROLES,class_relations)
                                    cfg=must_original_album_field(
                                        dex,method,flags,off,ins,index,reg,
                                        audit,move_object_registers)
                                ordinal+=1
                                row={
                                    "api_callsite":api_callsite,
                                    "upstream_callsite":"A1_ALBUMID_UP_%03d"%ordinal,
                                    "depth":depth,
                                    "formal_parameter_index":formal_index,
                                    "caller_role":caller_role,
                                    "caller_layer":diagnostic.get("caller_layer","OTHER"),
                                    "formal_type_roles":diagnostic.get("formal_type_roles",[]),
                                    "implicit_this_role":diagnostic.get("implicit_this_role","NONE"),
                                    "origin_categories":diagnostic["origin_categories"],
                                    "boundary_reason":diagnostic["boundary_reason"],
                                    "must_cfg_verdict":cfg,
                                    "branch_instruction_count":diagnostic["branch_instruction_count"],
                                    "switch_instruction_count":diagnostic["switch_instruction_count"],
                                    "formal_counts":diagnostic["formal_counts"],
                                    "unknown_opcode_effects":diagnostic["unknown_opcode_effects"],
                                }
                                rows.append(row)
                                if len(rows)>256:
                                    raise ValueError("SIGNED_ALBUMID_UPSTREAM_CALLSITE_LIMIT")
                                if reg is None:
                                    continue
                                for origin in diagnostic["origin_categories"]:
                                    match=re.fullmatch(
                                        r"(?:STRING_FORMAL_|OTHER_FORMAL_|FIELD_RECEIVER_FORMAL_)(\d+)",
                                        origin)
                                    if match:
                                        item=(method,int(match.group(1)),api_callsite,depth+1)
                                        if item not in seen:
                                            seen.add(item)
                                            next_frontier.append(item)
        frontier=next_frontier
        if depth==max_depth and frontier:
            depth_limit_reached=True
    pending_ids=sorted({item[2] for item in initial_formals})
    inbound_counts={key:0 for key in pending_ids}
    for row in rows:
        inbound_counts[row["api_callsite"]]=inbound_counts.get(row["api_callsite"],0)+1
    return {
        "upstream_callsite_count":len(rows),
        "api_callsite_inbound_counts":inbound_counts,
        "depth_limit_reached":depth_limit_reached,
        "rows":rows,
    }


def inspect_exact_annotated_album_id_api_provenance(splits):
    """Target only signed Yandex *Api classes annotated albumId, not all ID-like fields."""
    targets = {}
    edition_targets = {}
    real_id_targets = {}
    api_class_count = 0
    for apk in splits:
        with zipfile.ZipFile(apk) as archive:
            for entry in archive.infolist():
                if not re.fullmatch(r"classes[0-9]*\.dex", entry.filename):
                    continue
                dex = audit.Dex(archive.read(entry.filename))
                for class_index in range(dex.class_count):
                    base = dex.class_offset + class_index * 32
                    owner = dex.descriptor(dex.u32(base))
                    if not (owner.startswith("Lcom/yandex/")
                            and owner.endswith("Api;")):
                        continue
                    api_class_count += 1
                    if api_class_count > 256:
                        raise ValueError("SIGNED_ALBUMID_API_CLASS_LIMIT")
                    annotated = api_parameter_labels(dex, class_index)
                    for method, labels in annotated.items():
                        for label,target_map,error_prefix in (
                                ("albumId",targets,"SIGNED_ALBUMID_API"),
                                ("editionId",edition_targets,"SIGNED_EDITIONID_API"),
                                ("realId",real_id_targets,"SIGNED_REALID_API")):
                            positions=[pos for pos,value in labels if value==label]
                            if not positions:
                                continue
                            if method in target_map:
                                raise ValueError(error_prefix+"_METHOD_DUPLICATE")
                            target_map[method]=tuple(sorted(set(positions)))
                            if len(target_map)>128:
                                raise ValueError(error_prefix+"_METHOD_LIMIT")
    candidates = 0
    edition_candidates = 0
    real_id_candidates = 0
    edition_producer_counts = {}
    edition_cfg_counts = {}
    real_id_producer_counts = {}
    direct_album_getter_feeds = 0
    producer_counts = {}
    cfg_must_origin_counts = {}
    cfg_path_diagnostics = []
    pending_string_formals = []
    callsite_ordinal = 0
    other_field_roles = {}
    if targets or edition_targets or real_id_targets:
        for apk in splits:
            with zipfile.ZipFile(apk) as archive:
                for entry in archive.infolist():
                    if not re.fullmatch(r"classes[0-9]*\.dex", entry.filename):
                        continue
                    dex = audit.Dex(archive.read(entry.filename))
                    class_relations=class_relations_for_dex(dex)
                    for method, flags, off in audit.method_definitions_with_flags(dex):
                        ins = list(audit.instructions(dex, off))
                        for index, (_pc, op, words) in enumerate(ins):
                            if op not in audit.INVOKES:
                                continue
                            callee = dex.method(words[1])
                            positions = targets.get(callee,())
                            if positions:
                                candidates += 1
                                if candidates > 512:
                                    raise ValueError("SIGNED_ALBUMID_API_CALLSITE_LIMIT")
                                for position in positions:
                                    reg = logical_argument_register(
                                        op, words, callee,
                                        position + (0 if op in (0x71, 0x77) else 1))
                                    if exact_album_if_to_album_id_api_arg(
                                            dex, method, flags, off, ins, index, reg):
                                        direct_album_getter_feeds += 1
                                    category = original_album_id_argument_kind(
                                        dex, method, flags, off, ins, index, reg)
                                    producer_counts[category] = producer_counts.get(category, 0) + 1
                                    cfg=must_original_album_field(
                                        dex,method,flags,off,ins,index,reg,
                                        audit,move_object_registers)
                                    cfg_must_origin_counts[cfg]=cfg_must_origin_counts.get(cfg,0)+1
                                    callsite_ordinal += 1
                                    caller_role = ("ALBUM_MODEL" if method[0] == MODELS["album"]
                                        else "TRACK_MODEL" if method[0] == MODELS["track"]
                                        else SOURCE_ROLES.get(method[0], "OTHER_CALLER"))
                                    diagnostic = diagnose_original_album_argument(
                                        dex,method,flags,off,ins,index,reg,
                                        audit,move_object_registers,caller_role,SOURCE_ROLES,class_relations)
                                    diagnostic["callsite"] = "A1_ALBUMID_%02d" % callsite_ordinal
                                    diagnostic["linear_origin_category"] = category
                                    diagnostic["must_cfg_verdict"] = cfg
                                    cfg_path_diagnostics.append(diagnostic)
                                    for origin in diagnostic["origin_categories"]:
                                        match=re.fullmatch(r"STRING_FORMAL_(\d+)",origin)
                                        if match:
                                            pending_string_formals.append(
                                                (method,int(match.group(1)),diagnostic["callsite"]))
                                    if category == "OTHER_OBJECT_FIELD":
                                        role=other_annotated_album_id_field_role(
                                            dex,ins,index,reg)
                                        other_field_roles[role]=other_field_roles.get(role,0)+1
                            edition_positions=edition_targets.get(callee,())
                            if edition_positions:
                                edition_candidates+=1
                                for position in edition_positions:
                                    reg=logical_argument_register(
                                        op,words,callee,
                                        position+(0 if op in (0x71,0x77) else 1))
                                    category=original_album_id_argument_kind(
                                        dex,method,flags,off,ins,index,reg)
                                    edition_producer_counts[category]=edition_producer_counts.get(category,0)+1
                                    cfg=must_original_album_field(
                                        dex,method,flags,off,ins,index,reg,
                                        audit,move_object_registers)
                                    edition_cfg_counts[cfg]=edition_cfg_counts.get(cfg,0)+1
                            real_positions=real_id_targets.get(callee,())
                            if real_positions:
                                real_id_candidates+=1
                                for position in real_positions:
                                    reg=logical_argument_register(
                                        op,words,callee,
                                        position+(0 if op in (0x71,0x77) else 1))
                                    category=original_album_id_argument_kind(
                                        dex,method,flags,off,ins,index,reg)
                                    real_id_producer_counts[category]=real_id_producer_counts.get(category,0)+1
    upstream=inspect_albumid_upstream_hops(splits,pending_string_formals)
    return {
        "signed_yandex_api_class_count": api_class_count,
        "signed_api_album_id_parameter_method_count": len(targets),
        "album_id_annotated_api_callsite_count": candidates,
        "edition_id_annotated_api_parameter_method_count": len(edition_targets),
        "edition_id_annotated_api_callsite_count": edition_candidates,
        "edition_id_annotated_argument_exact_producer_categories":
            dict(sorted(edition_producer_counts.items())),
        "edition_id_annotated_cfg_must_origin":
            dict(sorted(edition_cfg_counts.items())),
        "real_id_annotated_api_parameter_method_count": len(real_id_targets),
        "real_id_annotated_api_callsite_count": real_id_candidates,
        "real_id_annotated_argument_exact_producer_categories":
            dict(sorted(real_id_producer_counts.items())),
        "album_id_annotated_upstream_string_formal_trace": upstream,
        "album_id_annotated_argument_exact_producer_categories":
            dict(sorted(producer_counts.items())),
        "direct_other_field_origin_roles_not_selected":
            dict(sorted(other_field_roles.items())),
        "annotated_album_id_cfg_must_origin_not_current_selected":
            dict(sorted(cfg_must_origin_counts.items())),
        "annotated_album_id_cfg_path_diagnostics": cfg_path_diagnostics,
        "annotated_album_id_cfg_path_diagnostic_count": len(cfg_path_diagnostics),
        "direct_other_field_semantic_identity_is_not_source_proof": True,
        "exact_album_if_result_supplies_annotated_album_id_count":
            direct_album_getter_feeds,
        "same_original_selected_track_album_edition_proven": False,
        "active_preopen_decoder_proven": False,
    }


MODEL_FIELD_ANNOTATIONS = {
    "Lcom/google/gson/annotations/SerializedName;": ("gson", "value"),
    "Lcom/squareup/moshi/Json;": ("moshi", "name"),
    "Lkotlinx/serialization/SerialName;": ("kotlinx", "value"),
    "Lcom/fasterxml/jackson/annotation/JsonProperty;": ("jackson", "value"),
}
SEMANTIC_LABELS = {
    "id": "id", "albumId": "albumid", "editionId": "editionid",
    "versionId": "versionid", "realId": "realid", "trackId": "trackid",
}


def signed_model_field_semantic_annotations(dex, target_owner):
    """Check only explicit signed JSON/serialization field annotations of EXACT models."""
    found = []
    for class_index in range(dex.class_count):
        base = dex.class_offset + class_index * 32
        if dex.descriptor(dex.u32(base)) != target_owner:
            continue
        directory = dex.u32(base + 20)
        if not directory:
            return []
        nfields = dex.u32(directory + 4)
        if nfields > 256:
            raise ValueError("SIGNED_MODEL_FIELD_ANNOTATION_LIMIT")
        for i in range(nfields):
            entry = directory + 16 + 8*i
            field_index = dex.u32(entry)
            set_off = dex.u32(entry + 4)
            owner, _obfuscated, field_type = audit.field_id(dex, field_index)
            if owner != target_owner or not set_off:
                continue
            annotations = dex.u32(set_off)
            if annotations > 32:
                raise ValueError("SIGNED_MODEL_FIELD_ANNOTATION_SET_LIMIT")
            for j in range(annotations):
                annotation_off = dex.u32(set_off + 4 + 4*j)
                dex.bounds(annotation_off, 2)
                type_index, cursor = uleb(dex, annotation_off + 1)
                annotation_type = dex.descriptor(type_index)
                fields, cursor = uleb(dex, cursor)
                if fields > 64:
                    raise ValueError("SIGNED_MODEL_FIELD_ANNOTATION_PAIRS_LIMIT")
                expected = MODEL_FIELD_ANNOTATIONS.get(annotation_type)
                for _ in range(fields):
                    key_index, cursor = uleb(dex, cursor)
                    key = dex.string(key_index)
                    value, cursor = _encoded_value(dex, cursor)
                    if expected is None or key != expected[1]:
                        continue
                    label = SEMANTIC_LABELS.get(value) if isinstance(value, str) else None
                    if label and field_type in ID_TYPES:
                        item = {"label": label, "type": field_type,
                                "annotation_kind": expected[0],
                                "original_model_semantic_field_only": True}
                        if item not in found:
                            found.append(item)
        return sorted(found, key=lambda x: (x["label"], x["annotation_kind"]))
    return []


def scan(splits):
    rows = {
        label: {"model_definition_count": 0, "whitelisted_field_labels": [],
                "signed_semantic_field_annotations": [],
                "whitelisted_getter_shapes": [],
                "candidate_numeric_field_type_count": 0,
                "candidate_numeric_zero_arg_method_count": 0}
        for label in MODELS
    }
    album_string_getter_exact_direct_field = False
    album_getter_role_calls = {role: 0 for role in SOURCE_ROLES.values()}
    dex_count = 0
    for apk in splits:
        with zipfile.ZipFile(apk) as archive:
            for entry in archive.infolist():
                if not re.fullmatch(r"classes[0-9]*\.dex", entry.filename):
                    continue
                if entry.file_size > audit.DEX_MAX:
                    raise ValueError("SIGNED_MODEL_ACCESSOR_DEX_BOUND")
                dex_count += 1
                dex = audit.Dex(archive.read(entry.filename))
                class_relations=class_relations_for_dex(dex)
                for label, owner in MODELS.items():
                    found = audit.declared_fields_for_owner(dex, owner)
                    if found:
                        rows[label]["model_definition_count"] += 1
                        rows[label]["signed_semantic_field_annotations"].extend(
                            signed_model_field_semantic_annotations(dex, owner))
                        if len(found) > MAX_MEMBER_CANDIDATES:
                            raise ValueError("SIGNED_MODEL_ACCESSOR_FIELD_BOUND")
                        for _owner, name, typ in found:
                            if typ in ID_TYPES:
                                rows[label]["candidate_numeric_field_type_count"] += 1
                            semantic = FIELD_LABELS.get(
                                re.sub(r"[_-]", "", name.lower()))
                            if semantic and typ in ID_TYPES:
                                item = {"label": semantic, "type": typ}
                                if item not in rows[label]["whitelisted_field_labels"]:
                                    rows[label]["whitelisted_field_labels"].append(item)
                for method, flags, code_off in audit.method_definitions_with_flags(dex):
                    owner, name, signature = method
                    if method == ALBUM_STRING_GETTER:
                        album_string_getter_exact_direct_field = bool(
                            direct_getter_field(dex, code_off, owner, "Ljava/lang/String;"))
                    if owner in SOURCE_ROLES:
                        for _pc, opcode, words in audit.instructions(dex, code_off):
                            if opcode in audit.INVOKES and dex.method(words[1]) == ALBUM_STRING_GETTER:
                                role = SOURCE_ROLES[owner]
                                album_getter_role_calls[role] += 1
                                if album_getter_role_calls[role] > 64:
                                    raise ValueError("SIGNED_ALBUM_GETTER_CALLER_LIMIT")
                    label = next((name_key for name_key, owner_ref in MODELS.items()
                                  if owner == owner_ref), None)
                    if label is None or not signature.startswith("()"):
                        continue
                    return_type = signature[2:]
                    if return_type not in ID_TYPES:
                        continue
                    rows[label]["candidate_numeric_zero_arg_method_count"] += 1
                    getter = GETTER_LABELS.get(name)
                    if getter is None:
                        continue
                    field = direct_getter_field(dex, code_off, owner, return_type)
                    item = {
                        "label": getter, "type": return_type,
                        "same_this_field_return_unmodified": bool(field),
                        "underlying_whitelisted_field_label":
                            field[0] if field else None,
                        "candidate_only_not_selected_original_source": True,
                    }
                    if item not in rows[label]["whitelisted_getter_shapes"]:
                        rows[label]["whitelisted_getter_shapes"].append(item)
    if dex_count != 6 or any(v["model_definition_count"] != 1 for v in rows.values()):
        raise ValueError("SIGNED_MODEL_ACCESSOR_EXACT_SIX_DEX_TWO_MODELS")
    for result in rows.values():
        result["whitelisted_field_labels"].sort(key=lambda row: row["label"])
        result["whitelisted_getter_shapes"].sort(key=lambda row: row["label"])
    album = rows["album"]
    track = rows["track"]
    annotated_album_id = inspect_exact_annotated_album_id_api_provenance(splits)
    return {
        "exact_signed_annotated_album_id_argument_provenance": annotated_album_id,
        "signed_album_semantic_annotation_candidate": any(
            x["label"] in ("id", "albumid")
            for x in album["signed_semantic_field_annotations"]),
        "signed_edition_semantic_annotation_candidate": any(
            x["label"] in ("editionid", "versionid")
            for data in (album, track)
            for x in data["signed_semantic_field_annotations"]),
        "verdict": "WHITELISTED_SIGNED_ACCESSOR_CANDIDATES_ONLY",
        "album_if_string_direct_original_field_getter": album_string_getter_exact_direct_field,
        "album_if_string_source_role_callsite_census": album_getter_role_calls,
        "album_if_string_semantics_proven": False,
        "album_semantic_id_candidate": any(x["label"] in ("id", "albumid")
                                           for x in album["whitelisted_field_labels"] +
                                           album["whitelisted_getter_shapes"]),
        "independent_edition_candidate": any(x["label"] in ("editionid", "versionid")
                                             for data in (album, track)
                                             for x in data["whitelisted_field_labels"] +
                                                      data["whitelisted_getter_shapes"]),
        "current_selected_source_bound": False,
        "signed_publisher_id_value_observed": False,
        "audio_replacement_connected": False,
        "private_vendor_member_names_or_values_exported": False,
        "models": rows,
    }


def run(xapk):
    if (os.getenv("GITHUB_ACTIONS") != "true" or
            os.getenv("GITHUB_REPOSITORY") != "manufact-test/nomusic"):
        raise RuntimeError("SIGNED_ACCESSOR_EPHEMERAL_GITHUB_ONLY")
    if (xapk.stat().st_size != trusted.PINNED_XAPK_BYTES or
            trusted.sha256_file(xapk) != trusted.PINNED_XAPK_SHA256):
        raise ValueError("SIGNED_ACCESSOR_XAPK_HASH_DRIFT")
    with tempfile.TemporaryDirectory(prefix="celikom-signed-accessor-") as tmp:
        splits = audit.unbundle_candidate(xapk, Path(tmp))
        if (len(splits) != 16 or
                audit.verify_split_set(splits).get("verified_issuer_signed_splits") != 16):
            raise ValueError("SIGNED_ACCESSOR_ISSUER_SPLITS_NOT_VERIFIED")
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
        print(json.dumps({"verdict": "SIGNED_ACCESSOR_AUDIT_FAILED",
                          "error_type": type(exc).__name__,
                          "error_code": error_code,
                          "audio_replacement_connected": False}, sort_keys=True))
        raise SystemExit(2)
