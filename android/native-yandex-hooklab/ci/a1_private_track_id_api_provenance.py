#!/usr/bin/env python3
"""Bounded signed-2025 track-ID API provenance probe. Read only.

Locate publisher-annotated trackId request parameters and, only when one exact
Track String field is traced through the signed source creator path, generate a
temporary read-only accessor. Runtime admission still requires that this field
be read from the exact selected source Track object and equal the observed API
argument. No values, private field names, user data, URLs or signed binaries
are exported.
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
from audit_native_register_bridge import invoke_registers, move_object_registers
from a1_trackid_cfg_track_alias import (
    prove_original_track_receiver, exact_written_register,
)
from trace_native_callers import uleb
from trace_playaudio_boundary import _encoded_value

audit = trusted.audit
TRACK = "Lru/yandex/music/data/audio/o;"
ALBUM = "Lru/yandex/music/data/audio/Album;"
EXACT_SOURCE_PATH_OWNERS = {
    "LGp0;": "SOURCE_TRACK_CREATOR",
    "LFp0;": "SOURCE_TRACK_CONTINUATION",
    "LDp0;": "FLOW_TRACK",
    "LcA9;": "ORIGINAL_SOURCE_SETTER",
    "LRAa;": "SOURCE_BUILDER_CONTINUATION",
    "Lcom/yandex/music/shared/player/download2/o;": "SOURCE_DESCRIPTOR_BUILDER",
    "Lru/yandex/music/data/audio/o;": "TRACK_MODEL",
    "Lru/yandex/music/data/audio/Album;": "ALBUM_MODEL",
    "LiLb;": "ORIGINAL_MEDIA_ITEM_SOURCE",
}
APIS = {
    "Lcom/yandex/music/shared/player/content/remote/fileinfo/FileInfoApi;": "FILE_INFO",
    "Lcom/yandex/music/shared/player/content/remote/fileinfo/OldFileInfoApi;": "OLD_FILE_INFO",
    "Lcom/yandex/music/shared/player/content/remote/downloadinfo/DownloadInfoApi;": "DOWNLOAD_INFO",
}
LABELS = {"trackId", "track_id", "track-id", "realId", "albumId", "editionId"}
MAX_ANNOTATIONS = 32
MAX_PAIRS = 32
MAX_PARAMS = 64

def api_parameter_labels(dex, class_index):
    """Only already-whitelisted identity parameter annotation values."""
    base = dex.class_offset + class_index * 32
    directory = dex.u32(base + 20)
    result = {}
    if not directory:
        return result
    nfields = dex.u32(directory + 4)
    nmethods = dex.u32(directory + 8)
    nparams = dex.u32(directory + 12)
    if max(nfields, nmethods, nparams) > 800:
        raise ValueError("SOURCE_API_ANNOTATION_DIRECTORY_LIMIT")
    at = directory + 16 + (nfields + nmethods) * 8
    for i in range(nparams):
        mid = dex.u32(at + 8 * i)
        off = dex.u32(at + 8 * i + 4)
        if not off:
            continue
        method = dex.method(mid)
        count = dex.u32(off)
        if count > MAX_PARAMS:
            raise ValueError("SOURCE_API_PARAMETER_LIMIT")
        for idx in range(count):
            set_off = dex.u32(off + 4 + 4 * idx)
            if not set_off:
                continue
            n = dex.u32(set_off)
            if n > MAX_ANNOTATIONS:
                raise ValueError("SOURCE_API_ANNOTATIONS_LIMIT")
            for j in range(n):
                aoff = dex.u32(set_off + 4 + 4 * j)
                if not aoff:
                    continue
                dex.bounds(aoff, 2)
                _, cursor = uleb(dex, aoff + 1)
                pairs, cursor = uleb(dex, cursor)
                if pairs > MAX_PAIRS:
                    raise ValueError("SOURCE_API_PAIRS_LIMIT")
                for _ in range(pairs):
                    key_idx, cursor = uleb(dex, cursor)
                    key = dex.string(key_idx)
                    value, cursor = _encoded_value(dex, cursor)
                    if key == "value" and isinstance(value, str) and value in LABELS:
                        result.setdefault(method, set()).add((idx, value))
    return result

def method_sources(dex, method, off):
    """Only same-method typed proximity: intentionally NOT argument alias proof."""
    source = set()
    for typ in audit.parse_types(method[2]):
        if typ == TRACK:
            source.add("PARAM_TRACK")
        if typ == ALBUM:
            source.add("PARAM_ALBUM")
    for pc, opcode, words in audit.instructions(dex, off):
        if opcode in (0x52, 0x53, 0x54, 0x55, 0x60, 0x61, 0x62):
            owner, _fname, ftype = audit.field_id(dex, words[1])
            if owner == TRACK and ftype in ("Ljava/lang/String;", "J", "Ljava/lang/Long;"):
                source.add("FIELD_FROM_TRACK_CLASS_NOT_SAME_OBJECT")
            if owner == ALBUM and ftype in ("Ljava/lang/String;", "J", "Ljava/lang/Long;"):
                source.add("FIELD_FROM_ALBUM_CLASS_NOT_SAME_OBJECT")
            if ftype == TRACK:
                source.add("TRACK_OBJECT_FIELD_READ")
            if ftype == ALBUM:
                source.add("ALBUM_OBJECT_FIELD_READ")
        elif opcode in audit.INVOKES:
            callee = dex.method(words[1])
            if callee[0] == TRACK:
                source.add("TRACK_MODEL_METHOD_CALL")
            if callee[0] == ALBUM:
                source.add("ALBUM_MODEL_METHOD_CALL")
    return sorted(source)

# A narrow, branch-conservative one-hop caller-parameter witness. An
# exact source register to API trackId can only be called an ID ARGUMENT,
# never current-original-source or edition proof.
BRANCHES = set(range(0x27, 0x2d)) | set(range(0x32, 0x3e))

def logical_argument_register(op, words, callee, logical_index):
    if not (0x6e <= op <= 0x78):
        return None
    is_static = op in (0x71, 0x77)
    regs = invoke_registers(op, words)
    types = ([callee[0]] if not is_static else []) + audit.parse_types(callee[2])
    if logical_index < 0 or logical_index >= len(types):
        return None
    offset = sum(2 if t in ("J", "D") else 1 for t in types[:logical_index])
    return regs[offset] if offset < len(regs) else None

def formal_source(dex, method, flags, off, reg):
    size, insize = dex.u16(off), dex.u16(off + 2)
    if insize > size:
        raise ValueError("IDENTITY_BAD_REGISTER_WINDOW")
    pos = size - insize
    if not (flags & 0x8):
        if pos == reg:
            return ("RECEIVER_NOT_ID", None)
        pos += 1
    for idx, typ in enumerate(audit.parse_types(method[2])):
        if pos == reg:
            return ("FORMAL_STRING_PARAM", idx) if typ == "Ljava/lang/String;" else ("FORMAL_OTHER_PARAM", None)
        pos += 2 if typ in ("J","D") else 1
    return ("OTHER_REGISTER", None)

def same_exact_formal_track_receiver(dex, method, flags, off, ins, read_at, receiver):
    """Prove read receiver is unchanged formal Track parameter, not merely a
    field whose declaring class is Track. Count no Kotlin coroutine fields or
    virtual call result as a substitute for exact reference identity."""
    size, ins_size = dex.u16(off), dex.u16(off + 2)
    if ins_size > size:
        return False
    cursor = size - ins_size + (0 if flags & 0x8 else 1)
    track_params = set()
    for typ in audit.parse_types(method[2]):
        if typ == TRACK:
            track_params.add(cursor)
        cursor += 2 if typ in ("J","D") else 1
    if not track_params:
        return False
    current=receiver
    for j in range(read_at - 1,-1,-1):
        _pc,op,words = ins[j]
        move=move_object_registers(op,words)
        if move and move[0] == current:
            current=move[1]
            continue
        if exact_written_register(op,words,audit) == current:
            return False
    return current in track_params

def trace_original_track_receiver(dex,method,flags,off,ins,read_at,receiver):
    """A conservative bounded one-field origin for the exact signed
    LGp0 Track String read. Branches and unrecognised register writes FAIL.
    This classifies only the owner of a Track *reference*, never trackId."""
    current=receiver
    for n,j in enumerate(range(read_at-1,-1,-1)):
        if n>=80:
            return "TRACK_RECEIVER_TRACE_LIMIT"
        _pc,op,words=ins[j]
        if op in BRANCHES:
            return "TRACK_RECEIVER_BRANCH_UNPROVEN"
        move=move_object_registers(op,words)
        if move and move[0]==current:
            current=move[1]
            continue
        if op==0x54 and ((words[0]>>8)&15)==current:
            owner,_name,ftype=audit.field_id(dex,words[1])
            if ftype != TRACK:
                return "TRACK_RECEIVER_OTHER_FIELD_TYPE"
            if owner=="LFp0;":
                return "TRACK_RECEIVER_EXACT_FP0_CONTINUATION"
            if owner=="LGp0;":
                return "TRACK_RECEIVER_EXACT_GP0_OWNER"
            return "TRACK_RECEIVER_TYPED_FIELD_OTHER_OWNER"
        if op==0x0c and (words[0]>>8)==current:
            if j==0 or ins[j-1][1] not in audit.INVOKES:
                return "TRACK_RECEIVER_RESULT_UNPROVEN"
            callee=dex.method(ins[j-1][2][1])
            return ("TRACK_RECEIVER_TYPED_METHOD_RESULT" if
                    callee[2].endswith(")"+TRACK) else
                    "TRACK_RECEIVER_OTHER_METHOD_RESULT")
        if exact_written_register(op,words,audit)==current:
            return "TRACK_RECEIVER_UNKNOWN_WRITE"
    size,insize=dex.u16(off),dex.u16(off+2)
    if insize>size:
        return "TRACK_RECEIVER_BAD_REGISTER_WINDOW"
    pos=size-insize+(0 if flags&0x8 else 1)
    for typ in audit.parse_types(method[2]):
        if pos==current:
            return ("TRACK_RECEIVER_EXACT_FORMAL_TRACK" if typ==TRACK
                    else "TRACK_RECEIVER_OTHER_FORMAL_PARAM")
        pos+=2 if typ in ("J","D") else 1
    return "TRACK_RECEIVER_UNRESOLVED"

def local_track_id_origin(dex, method, flags, off, ins, call_at, reg):
    if reg is None:
        return "INVALID_API_ARGUMENT", None
    current = reg
    steps = 0
    for j in range(call_at - 1, -1, -1):
        pc, op, words = ins[j]
        steps += 1
        if steps > 80 or op in BRANCHES:
            return "BRANCH_OR_LIMIT_UNPROVEN", None
        move = move_object_registers(op, words)
        if move and move[0] == current:
            current = move[1]
            continue
        if op == 0x54 and ((words[0] >> 8) & 0xf) == current:
            owner, _name, typ = audit.field_id(dex, words[1])
            if owner == TRACK and typ == "Ljava/lang/String;":
                receiver=(words[0] >> 12) & 15
                if same_exact_formal_track_receiver(
                        dex,method,flags,off,ins,j,receiver):
                    return "EXACT_FORMAL_TRACK_STRING_FIELD", ("SIGNED_TRACK_FIELD_REF",owner,_name,typ)
                return "DIRECT_TRACK_STRING_FIELD", (
                    "TRACK_STRING_RECEIVER",
                    trace_original_track_receiver(dex,method,flags,off,ins,j,receiver),
                    j,receiver)
            if owner == ALBUM and typ == "Ljava/lang/String;":
                return "DIRECT_ALBUM_STRING_FIELD", None
            return "OTHER_OBJECT_FIELD", ("SOURCE_FIELD_REF",owner,_name,typ)
        if op == 0x0c and (words[0] >> 8) == current:
            if j == 0 or ins[j-1][1] not in audit.INVOKES:
                return "RESULT_WITHOUT_PROVEN_CALL", None
            called = dex.method(ins[j-1][2][1])
            if called == (TRACK, "super", "()Ljava/lang/String;"):
                return "TRACK_SUPER_STRING_GETTER_CANDIDATE", None
            if called == (ALBUM, "if", "()Ljava/lang/String;"):
                return "ALBUM_IF_STRING_GETTER_CANDIDATE", None
            if called[0] == TRACK and called[2].endswith(")Ljava/lang/String;"):
                return "DIRECT_TRACK_STRING_GETTER", None
            if called[0] == ALBUM and called[2].endswith(")Ljava/lang/String;"):
                return "DIRECT_ALBUM_STRING_GETTER", None
            return "OTHER_METHOD_STRING_RESULT", None
        if op in (0x1a, 0x1b) and words[0] >> 8 == current:
            return "CONST_STRING_NOT_TRACK", None
        if exact_written_register(op, words, audit) == current:
            return "UNTRACKED_REGISTER_WRITE", None
    return formal_source(dex,method,flags,off,current)

def resolve_trackid_direct_inputs(api_calls, targets):
    next_hops = set()
    field_targets = set()
    rows = []
    for dex, caller, flags, off, hits in api_calls:
        ins = list(audit.instructions(dex, off))
        for pc, called in hits:
            if called not in targets:
                continue
            index = next((idx for idx,(position,value) in enumerate(targets[called])
                          if position == 0 and value in ("trackId","track_id","track-id")),None)
            if index is None:
                continue
            item_idx = next((i for i,(p,o,w) in enumerate(ins) if p == pc and
                             o in audit.INVOKES and dex.method(w[1]) == called),None)
            if item_idx is None:
                raise ValueError("API_CALLSITE_INSTRUCTION_NOT_FOUND")
            p,o,w = ins[item_idx]
            arg = logical_argument_register(o,w,called,1)
            category,paramidx = local_track_id_origin(dex, caller,flags,off,ins,item_idx,arg)
            rows.append((APIS[called[0]],category,caller,paramidx))
            if category == "OTHER_OBJECT_FIELD" and isinstance(paramidx,tuple) and paramidx[0] == "SOURCE_FIELD_REF":
                field_targets.add(tuple(paramidx[1:]))
            if category == "FORMAL_STRING_PARAM" and paramidx is not None:
                next_hops.add((caller,paramidx))
    return rows, next_hops, field_targets

def inspect_one_upstream_hop(splits, next_hops, include_track_field_targets=False):
    if not next_hops:
        return ([],set()) if include_track_field_targets else []
    targets = {method for method,_ in next_hops}
    results = []
    track_field_targets = set()
    for apk in splits:
        with zipfile.ZipFile(apk) as z:
            for member in z.infolist():
                if not re.fullmatch(r"classes\d*\.dex", member.filename):
                    continue
                dex = audit.Dex(z.read(member.filename))
                for method,flags,off in audit.method_definitions_with_flags(dex):
                    ins = list(audit.instructions(dex,off))
                    matched = []
                    for i,(pc,op,words) in enumerate(ins):
                        if op in audit.INVOKES and dex.method(words[1]) in targets:
                            matched.append((i,op,words,dex.method(words[1])))
                    for i,op,words,target in matched:
                        for candidate,logical_idx in next_hops:
                            if target != candidate:
                                continue
                            arg_index = logical_idx + (0 if op in (0x71,0x77) else 1)
                            reg = logical_argument_register(op,words,target,arg_index)
                            category,detail = local_track_id_origin(dex,method,flags,off,ins,i,reg)
                            receiver_category = (detail[1] if isinstance(detail,tuple)
                                and len(detail)>1 and detail[0]=="TRACK_STRING_RECEIVER"
                                else "NO_TRACK_STRING_RECEIVER")
                            owner_role=EXACT_SOURCE_PATH_OWNERS.get(method[0],"OTHER_OWNER")
                            cfg_result="NOT_APPLICABLE"
                            if (owner_role=="SOURCE_TRACK_CREATOR"
                                    and category=="DIRECT_TRACK_STRING_FIELD"
                                    and isinstance(detail,tuple) and len(detail)==4):
                                cfg_result=prove_original_track_receiver(
                                    dex,method,flags,off,ins,detail[2],detail[3],
                                    audit,move_object_registers)
                            results.append((category, bool(TRACK in audit.parse_types(method[2])),
                                            bool(ALBUM in audit.parse_types(method[2])),
                                            owner_role,receiver_category,cfg_result))
                            if (include_track_field_targets
                                    and owner_role=="SOURCE_TRACK_CREATOR"
                                    and TRACK in audit.parse_types(method[2])
                                    and category in ("DIRECT_TRACK_STRING_FIELD","EXACT_FORMAL_TRACK_STRING_FIELD")
                                    and isinstance(detail,tuple)):
                                if (category=="EXACT_FORMAL_TRACK_STRING_FIELD" and len(detail)==4
                                        and detail[0]=="SIGNED_TRACK_FIELD_REF"):
                                    field_ref=(detail[1],detail[2],detail[3])
                                    if field_ref[0]==TRACK and field_ref[2]=="Ljava/lang/String;":
                                        track_field_targets.add(field_ref)
                                elif len(detail)==4 and isinstance(detail[2],int) and 0<=detail[2]<len(ins):
                                    field_instruction=ins[detail[2]]
                                    field_words=field_instruction[2]
                                    if field_instruction[1] in (0x52,0x53,0x54):
                                        field_ref=audit.field_id(dex,field_words[1])
                                        if field_ref[0]==TRACK and field_ref[2]=="Ljava/lang/String;":
                                            track_field_targets.add(field_ref)
                            if len(results) > 48:
                                raise ValueError("UPSTREAM_TRACK_ID_CALLSITE_LIMIT")
    return (results,track_field_targets) if include_track_field_targets else results

def select_track_field_target(field_targets):
    if len(field_targets)!=1:
        return None
    field=next(iter(field_targets))
    if not isinstance(field,tuple) or len(field)!=3:
        return None
    owner,name,field_type=field
    if owner!=TRACK or field_type!="Ljava/lang/String;" or not name:
        return None
    return field

def write_private_track_field_target(path,field_target):
    path=Path(path)
    path.parent.mkdir(parents=True,exist_ok=True)
    available=field_target is not None
    owner_name=field_target[0][1:-1].replace("/",".") if available else ""
    field_name=field_target[1] if available else ""
    source=f'''package pro.celikom.a1exitwitness;\n\nimport java.lang.reflect.Field;\n\n/** Generated only from the pinned publisher-signed source APK. */\npublic final class PrivateFileInfoTrackIdSourceTarget {{\n    private static final boolean AVAILABLE = {str(available).lower()};\n    private static final String FIELD_OWNER = {json.dumps(owner_name)};\n    private static final String FIELD_NAME = {json.dumps(field_name)};\n\n    public static boolean targetAvailable() {{ return AVAILABLE; }}\n\n    public static String readTrackId(Object track) {{\n        if (!AVAILABLE || track == null) return null;\n        try {{\n            ClassLoader loader = track.getClass().getClassLoader();\n            Class<?> owner = Class.forName(FIELD_OWNER, false, loader);\n            if (!owner.isInstance(track)) return null;\n            Field field = owner.getDeclaredField(FIELD_NAME);\n            field.setAccessible(true);\n            Object value = field.get(track);\n            return value instanceof String ? (String) value : null;\n        }} catch (Throwable ignored) {{\n            return null;\n        }}\n    }}\n\n    private PrivateFileInfoTrackIdSourceTarget() {{}}\n}}\n'''
    path.write_text(source,encoding="utf-8")

def inspect_exact_source_field_writers(splits, field_targets):
    """One exact field-writer census. Never treat a typed parameter as an
    established live Track identity; only direct Track getter/field use is
    relevant to semantic trackId provenance."""
    if not field_targets:
        return ({"matched_exact_field_writes":0, "origins":[],
                "direct_track_string_origin_count":0,
                "track_typed_caller_count":0}, set())
    if len(field_targets) > 4:
        raise ValueError("API_TRACKID_SOURCE_FIELDS_OVER_LIMIT")
    classes = 0
    writer_rows = []
    writer_param_hops = set()
    for apk in splits:
        with zipfile.ZipFile(apk) as z:
            for member in z.infolist():
                if not re.fullmatch(r"classes\d*\.dex", member.filename):
                    continue
                dex = audit.Dex(z.read(member.filename))
                for method, flags, off in audit.method_definitions_with_flags(dex):
                    ins = list(audit.instructions(dex, off))
                    for idx, (_pc, op, words) in enumerate(ins):
                        if op != 0x5b:
                            continue
                        if audit.field_id(dex, words[1]) not in field_targets:
                            continue
                        source_reg = (words[0] >> 8) & 15
                        category, _pidx = local_track_id_origin(
                            dex,method,flags,off,ins,idx,source_reg)
                        if category == "FORMAL_STRING_PARAM" and isinstance(_pidx,int):
                            writer_param_hops.add((method,_pidx))
                        writer_rows.append({
                            "origin": category,
                            "method_track_parameter": TRACK in audit.parse_types(method[2]),
                            "method_album_parameter": ALBUM in audit.parse_types(method[2]),
                        })
                        if len(writer_rows) > 24:
                            raise ValueError("API_TRACKID_EXACT_FIELD_WRITERS_OVER_LIMIT")
    direct = ("DIRECT_TRACK_STRING_GETTER","DIRECT_TRACK_STRING_FIELD","EXACT_FORMAL_TRACK_STRING_FIELD")
    return ({
        "matched_exact_field_writes": len(writer_rows),
        "origins": sorted({x["origin"] for x in writer_rows}),
        "direct_track_string_origin_count": sum(x["origin"] in direct for x in writer_rows),
        "track_typed_caller_count": sum(x["method_track_parameter"] for x in writer_rows),
        "album_typed_caller_count": sum(x["method_album_parameter"] for x in writer_rows),
    }, writer_param_hops)

def scan(splits, include_private_target=False):
    apis_seen = set()
    api_specs = {}
    method_defs = {}
    api_interfaces = {}
    api_calls = []
    accessor = {}
    dex_count = 0
    for apk in splits:
        with zipfile.ZipFile(apk) as z:
            for member in z.infolist():
                if not re.fullmatch(r"classes\d*\.dex", member.filename):
                    continue
                dex_count += 1
                dex = audit.Dex(z.read(member.filename))
                for ci in range(dex.class_count):
                    owner = dex.descriptor(dex.u32(dex.class_offset + ci * 32))
                    if owner not in APIS:
                        continue
                    apis_seen.add(APIS[owner])
                    flags=dex.u32(dex.class_offset + ci * 32 + 4)
                    if owner in api_interfaces:
                        raise ValueError("SOURCE_API_DEFINED_TWICE")
                    api_interfaces[owner]=bool(flags & 0x0200)
                    for method, labels in api_parameter_labels(dex, ci).items():
                        if method[0] != owner:
                            raise ValueError("SOURCE_API_ANNOTATION_OWNER_DRIFT")
                        if labels:
                            if method in api_specs:
                                raise ValueError("SOURCE_API_ANNOTATED_METHOD_DUPLICATE")
                            api_specs[method] = sorted(labels)
                for method, flags, off in audit.method_definitions_with_flags(dex):
                    if method[0] in APIS:
                        method_defs[method]=flags
                    if method[0] in (TRACK, ALBUM) and method[1] in ("super", "if"):
                        key = ("TRACK" if method[0] == TRACK else "ALBUM") + "_" + method[1]
                        # String-producing getter method shape is informative
                        # but cannot be called a track ID without semantic provenance.
                        if method[2] == "()Ljava/lang/String;":
                            if key in accessor:
                                raise ValueError("SOURCE_MODEL_GETTER_DUPLICATE")
                            calls = set()
                            fields = []
                            n = 0
                            for pc, opcode, words in audit.instructions(dex, off):
                                n += 1
                                if opcode in (0x54, 0x53, 0x52):
                                    own, _field, ftype = audit.field_id(dex, words[1])
                                    if own == method[0]:
                                        fields.append(ftype)
                                elif opcode in audit.INVOKES:
                                    m = dex.method(words[1])
                                    if m[0].startswith(("Ljava/lang/", "Lkotlin/")):
                                        calls.add(m[0].split("/")[-1].rstrip(";"))
                            accessor[key] = {"instruction_count": n, "local_field_types_read": fields,
                                             "java_kotlin_invoker_classes": sorted(calls),
                                             "semantics_proven": False}
                    hits = []
                    for pc, opcode, words in audit.instructions(dex, off):
                        if opcode in audit.INVOKES:
                            invoked = dex.method(words[1])
                            if invoked[0] in APIS:
                                hits.append((pc, invoked))
                    if hits:
                        if len(api_calls) >= 150:
                            raise ValueError("SOURCE_API_CALLSITE_LIMIT")
                        api_calls.append((dex, method, flags, off, hits))
    targets = {m:labels for m,labels in api_specs.items()
               if any(value in ("trackId", "track_id", "track-id")
                      for _,value in labels)}
    summaries = {kind: {"track_id_annotated_methods": 0, "all_annotated_methods": 0,
                        "all_callers": 0, "track_id_callers": 0,
                        "track_id_callers_with_same_method_track_proximity": 0}
                 for kind in APIS.values()}
    for method, labels in api_specs.items():
        summaries[APIS[method[0]]]["all_annotated_methods"] += 1
        if method in targets:
            summaries[APIS[method[0]]]["track_id_annotated_methods"] += 1
    for dex, caller, flags, off, hits in api_calls:
        prox = method_sources(dex, caller, off)
        for _,m in hits:
            label = APIS[m[0]]
            summaries[label]["all_callers"] += 1
            if m in targets:
                summaries[label]["track_id_callers"] += 1
                if prox:
                    summaries[label]["track_id_callers_with_same_method_track_proximity"] += 1
    if dex_count != 6:
        raise ValueError("SOURCE_SIGNED_SIX_DEX_REQUIRED")
    direct_rows, next_hops, field_targets = resolve_trackid_direct_inputs(api_calls, targets)
    upstream_rows = inspect_one_upstream_hop(splits, next_hops)
    field_writer_provenance, writer_param_hops = inspect_exact_source_field_writers(splits, field_targets)
    writer_upstream_rows, track_field_targets = inspect_one_upstream_hop(
        splits, writer_param_hops, include_track_field_targets=True)
    track_field_target = select_track_field_target(track_field_targets)
    # This is exactly the annotated Retrofit method set already established
    # above, NOT another codebase-wide search. An interface-only method has
    # no concrete DEX code body to intercept with a direct Xposed hook.
    # If so, the existing abstract API route is a semantic annotation
    # witness, not a viable direct in-process interception point.
    api_entry_shapes={}
    for method in targets:
        owner=method[0]
        label=APIS[owner]
        entry=api_entry_shapes.setdefault(label, {
            "annotated_track_id_methods":0,
            "declared_on_interface":api_interfaces.get(owner),
            "concrete_method_bodies_in_declaring_owner":0,
            "abstract_or_missing_concrete_original_body":0,
        })
        entry["annotated_track_id_methods"]+=1
        flags=method_defs.get(method)
        if flags is not None and not (flags & 0x0400):
            entry["concrete_method_bodies_in_declaring_owner"]+=1
        else:
            entry["abstract_or_missing_concrete_original_body"]+=1
    report = {
        # Only whitelisted ORIGINAL Retrofit parameter annotation labels;
        # no private method/field names, IDs or account data.
        "issuer_api_identity_parameter_labels": {
            category:sorted({value for method,labels in api_specs.items()
                if APIS[method[0]]==category
                for _index,value in labels})
            for category in sorted(APIS.values())
        },
        "annotated_trackid_original_entrypoint_shapes": api_entry_shapes,
        "direct_original_api_method_interception_proven": False,
        "trackid_api_exact_intermediate_field_writer_provenance": field_writer_provenance,
        "trackid_api_exact_field_writer_upstream": {
            "inbound_call_count": len(writer_upstream_rows),
            "same_formal_track_id_field_path_count": sum(
                category == "EXACT_FORMAL_TRACK_STRING_FIELD" for category,_,_,_,_,_ in writer_upstream_rows),
            "known_original_source_path_owner_roles": sorted({
                role for _category,_track,_album,role,_receiver,_cfg in writer_upstream_rows
                if role != "OTHER_OWNER"}),
            "exact_creator_trackid_argument_origin_categories": sorted({
                category for category,_track,_album,role,_receiver,_cfg in writer_upstream_rows
                if role=="SOURCE_TRACK_CREATOR"}),
            "exact_creator_trackid_field_receiver_categories": sorted({
                receiver for category,_track,_album,role,receiver,_cfg in writer_upstream_rows
                if role=="SOURCE_TRACK_CREATOR"
                and category=="DIRECT_TRACK_STRING_FIELD"}),
            "exact_creator_branch_aware_receiver_cfg_verdicts": sorted({
                cfg for _category,_track,_album,role,_receiver,cfg in writer_upstream_rows
                if role=="SOURCE_TRACK_CREATOR" and cfg!="NOT_APPLICABLE"}),
            "same_formal_track_source_to_trackid_api_candidate_count": sum(
                role=="SOURCE_TRACK_CREATOR"
                and cfg=="CFG_EXACT_FORMAL_TRACK_RECEIVER"
                for _category,_track,_album,role,_receiver,cfg in writer_upstream_rows),
            "exact_creator_track_parameter_present": any(
                track for _category,track,_album,role,_receiver,_cfg in writer_upstream_rows
                if role=="SOURCE_TRACK_CREATOR"),
            "track_super_getter_candidate_count": sum(
                category == "TRACK_SUPER_STRING_GETTER_CANDIDATE"
                for category,_,_,_,_,_ in writer_upstream_rows),
            "album_if_getter_candidate_count": sum(
                category == "ALBUM_IF_STRING_GETTER_CANDIDATE"
                for category,_,_,_,_,_ in writer_upstream_rows),
            "value_origins": sorted({category for category,_,_,_,_,_ in writer_upstream_rows}),
            "typed_track_parameter_count": sum(track for _,track,_,_,_,_ in writer_upstream_rows),
            "typed_album_parameter_count": sum(album for _,_,album,_,_,_ in writer_upstream_rows),
            "active_source_proven": False,
        },
        "trackid_api_arg_direct_origin_categories": sorted({
            category for _api, category, _caller, _param_idx in direct_rows}),
        "trackid_api_arg_indirect_one_hop_categories": sorted({
            category for category, _track_param, _album_param, _role, _receiver, _cfg in upstream_rows}),
        "api_arg_one_hop_inbound_call_count": len(upstream_rows),
        "api_arg_one_hop_caller_has_track_param_count": sum(
            track for _category, track, _album, _role, _receiver, _cfg in upstream_rows),
        "api_arg_one_hop_caller_has_album_param_count": sum(
            album for _category, _track, album, _role, _receiver, _cfg in upstream_rows),
        "direct_proven_current_source_track_album_edition": False,
        "verdict": ("PUBLISHER_TRACKID_API_ANNOTATIONS_PRESENT_NOT_SOURCE_PROOF"
                    if targets else "NO_PROVEN_ANNOTATED_TRACKID_API_IN_SIGNED_2025"),
        "api_classes_present": sorted(apis_seen),
        "bounded_api_calls": summaries,
        "track_string_getter_structures_not_semantics": accessor,
        "distinct_track_album_edition_proven": False,
        "same_original_live_source_proven": False,
        "runtime_active_generation_proven": False,
        "replacement_connected": False,
        "private_method_or_field_names_disclosed": False,
        "track_id_field_candidate_count": len(track_field_targets),
        "track_id_field_target_available": track_field_target is not None
    }
    return (report,track_field_target) if include_private_target else report

def run(xapk, private_java=None):
    if os.environ.get("GITHUB_ACTIONS") != "true" or os.environ.get("GITHUB_REPOSITORY") != "manufact-test/nomusic":
        raise RuntimeError("API_PROVENANCE_CI_ONLY")
    if xapk.stat().st_size != trusted.PINNED_XAPK_BYTES or trusted.sha256_file(xapk) != trusted.PINNED_XAPK_SHA256:
        raise ValueError("API_PROVENANCE_SIGNED_HASH_DRIFT")
    with tempfile.TemporaryDirectory(prefix="celikom-api-route-") as tmp:
        splits = audit.unbundle_candidate(xapk, Path(tmp))
        if len(splits) != 16 or audit.verify_split_set(splits).get("verified_issuer_signed_splits") != 16:
            raise ValueError("API_PROVENANCE_ISSUER_SIGNED_16_SPLITS")
        base = [s for s in splits if not trusted.package_metadata(s).get("split")]
        if len(base) != 1 or trusted.sha256_file(base[0]) != trusted.PINNED_BASE_APK_SHA256:
            raise ValueError("API_PROVENANCE_SIGNED_BASE_MISMATCH")
        report,track_field_target=scan(splits,include_private_target=True)
        if private_java is not None:
            write_private_track_field_target(private_java,track_field_target)
        return report

if __name__ == "__main__":
    p=argparse.ArgumentParser()
    p.add_argument("--xapk",required=True,type=Path)
    p.add_argument("--private-java",type=Path)
    opts=p.parse_args()
    try:
        print(json.dumps(run(opts.xapk,opts.private_java), sort_keys=True))
    except Exception as ex:
        print(json.dumps({"verdict":"API_PROVENANCE_SCAN_FAILED",
                          "error_type":type(ex).__name__,
                          "replacement_connected":False},sort_keys=True))
        raise SystemExit(2)
