#!/usr/bin/env python3
"""Read-only exact 2025.10.4 publisher DEX audio API inventory.

No user playback, decoder hook, original modification, account, URL or
unredacted third-party class/method names in the report. API references
are not proof of executing source-before-decoder for a current track.
"""
from __future__ import annotations
from collections import Counter
import argparse
import hashlib
import json
import os
from pathlib import Path
import re
import sys
import tempfile
import zipfile
import struct
from a1_private_dex_flow import decode_instructions, FlowDecodeError, INVOKE_METHOD

from a1_private_push_dex_method import Dex, DexError, EXPECTED_LEN, EXPECTED_SHA
from uptodown_2025_gpr_ephemeral_verify import unbundle_candidate, verify_split_set

# Exact, publicly documented Android/ExoPlayer APIs only.
PUBLIC_METHODS = {
    "MEDIA3_DATA_SOURCE_OPEN": {
        ("Landroidx/media3/datasource/DataSource;", "open"),
        ("Landroidx/media3/datasource/DefaultDataSource;", "open"),
        ("Landroidx/media3/datasource/DefaultHttpDataSource;", "open")},
    "MEDIA3_DATA_SOURCE_FACTORY": {
        ("Landroidx/media3/datasource/DataSource$Factory;", "createDataSource"),
        ("Landroidx/media3/datasource/DefaultDataSource$Factory;", "createDataSource"),
        ("Landroidx/media3/datasource/DefaultHttpDataSource$Factory;", "createDataSource")},
    "MEDIA3_MEDIA_SOURCE_FACTORY": {
        ("Landroidx/media3/exoplayer/source/MediaSource$Factory;", "createMediaSource"),
        ("Landroidx/media3/exoplayer/source/ProgressiveMediaSource$Factory;", "createMediaSource")},
    "MEDIA3_PLAYER_PREPARE": {
        ("Landroidx/media3/exoplayer/ExoPlayer;", "prepare"),
        ("Landroidx/media3/common/Player;", "prepare")},
    "LEGACY_EXOPLAYER_DATA_SOURCE": {
        ("Lcom/google/android/exoplayer2/upstream/DataSource;", "open"),
        ("Lcom/google/android/exoplayer2/upstream/DataSource$Factory;", "createDataSource"),
        ("Lcom/google/android/exoplayer2/upstream/DefaultDataSource$Factory;", "createDataSource")},
    "LEGACY_EXOPLAYER_PLAYER": {
        ("Lcom/google/android/exoplayer2/ExoPlayer;", "prepare"),
        ("Lcom/google/android/exoplayer2/Player;", "prepare")},
    "ANDROID_MEDIA_PLAYER_SOURCE": {
        ("Landroid/media/MediaPlayer;", "setDataSource")},
    "ANDROID_MEDIA_PLAYER_PREPARE": {
        ("Landroid/media/MediaPlayer;", "prepare"),
        ("Landroid/media/MediaPlayer;", "prepareAsync")},
    "ANDROID_MEDIA_PLAYER_OUTPUT": {
        ("Landroid/media/MediaPlayer;", "start"),
        ("Landroid/media/MediaPlayer;", "pause"),
        ("Landroid/media/MediaPlayer;", "stop"),
        ("Landroid/media/MediaPlayer;", "release")},
    "ANDROID_MEDIA_EXTRACTOR_SOURCE": {
        ("Landroid/media/MediaExtractor;", "setDataSource")},
    "ANDROID_AUDIO_TRACK_OUTPUT": {
        ("Landroid/media/AudioTrack;", "write"),
        ("Landroid/media/AudioTrack;", "play")},
    "ANDROID_MEDIA_CODEC_INPUT": {
        ("Landroid/media/MediaCodec;", "configure"),
        ("Landroid/media/MediaCodec;", "queueInputBuffer"),
        ("Landroid/media/MediaCodec;", "dequeueOutputBuffer")}
}
# Historical 2026.10.3 #170gpr obfuscated classes are only a comparison
# against current 2025.10.4. Never assume these are the native source.
HISTORICAL = {
    ("Lcq7;", "i0"), ("Lga4;", "d"), ("Lha4;", "read"),
}

def classify(owner: str, name: str) -> str | None:
    return next((role for role, methods in PUBLIC_METHODS.items()
                 if (owner, name) in methods), None)

def summarize_methods(methods, defined_indices=()):
    counts=Counter()
    present=set()
    for index, (owner, name) in enumerate(methods):
        role=classify(owner,name)
        if role:
            counts[role]+=1
            if index in defined_indices:
                counts["DEFINED_"+role]+=1
        if (owner,name) in HISTORICAL:
            present.add((owner,name))
    return {
        "public_api_references": {k:min(counts[k], 9999) for k in PUBLIC_METHODS},
        "public_api_defined_bodies": {
            k:min(counts["DEFINED_"+k],9999) for k in PUBLIC_METHODS},
        "historical_2026_candidate_symbols_present_bounded":len(present),
        "active_current_track_or_decoder_binding_proven":False,
        "actual_audio_or_account_observed":False,
    }

# Classify standard framework setDataSource overloads only. Never print
# private Java signatures, path strings, content URIs or network endpoints.
EXTRACTOR_SHAPES=(
    "STRING_UNKNOWN_URI_OR_FILE", "FILE_DESCRIPTOR",
    "FD_OFFSET_LENGTH", "MEDIA_DATA_SOURCE", "CONTEXT_URI",
    "CONTEXT_URI_HEADERS", "OTHER_PUBLIC_SHAPE", "UNREADABLE_SHAPE"
)

def public_extractor_shape(parameters):
    names=tuple(parameters)
    fixed={
        ("Ljava/lang/String;",):"STRING_UNKNOWN_URI_OR_FILE",
        ("Ljava/io/FileDescriptor;",):"FILE_DESCRIPTOR",
        ("Ljava/io/FileDescriptor;","J","J"):"FD_OFFSET_LENGTH",
        ("Landroid/media/MediaDataSource;",):"MEDIA_DATA_SOURCE",
        ("Landroid/content/Context;","Landroid/net/Uri;"):"CONTEXT_URI",
        ("Landroid/content/Context;","Landroid/net/Uri;","Ljava/util/Map;"):"CONTEXT_URI_HEADERS",
    }
    return fixed.get(names,"OTHER_PUBLIC_SHAPE")

def extractor_argument_shape(dex, method_index):
    """Read the DEX proto list; return a fixed public overload enum only."""
    try:
        _owner,_name,proto=dex.method_signature(method_index)
        count,offset=struct.unpack_from("<II",dex.data,72)
        if proto>=count or offset+count*12>len(dex.data):
            return "UNREADABLE_SHAPE"
        params_off=struct.unpack_from("<I",dex.data,offset+proto*12+8)[0]
        if params_off==0:
            return public_extractor_shape(())
        if params_off+4>len(dex.data):
            return "UNREADABLE_SHAPE"
        n=struct.unpack_from("<I",dex.data,params_off)[0]
        if n>8 or params_off+4+n*2>len(dex.data):
            return "UNREADABLE_SHAPE"
        arg_types=[dex.type(struct.unpack_from("<H",dex.data,params_off+4+i*2)[0])
                   for i in range(n)]
        return public_extractor_shape(arg_types)
    except (AttributeError,IndexError,struct.error,DexError,ValueError):
        return "UNREADABLE_SHAPE"


def _exact_extractor_source_register(code: bytes, pc: int, opcode: int):
    """Dalvik 35c/3rc instance receiver + ONE MediaDataSource argument."""
    if opcode==0x6e:  # invoke-virtual {C,D,...}
        return code[pc+4]>>4 if code[pc+1]>>4>=2 else None
    if opcode==0x74:  # invoke-virtual/range {vCCCC .. vNNNN}
        return struct.unpack_from("<H",code,pc+4)[0]+1 if code[pc+1]>=2 else None
    return None


def _exact_extractor_receiver_register(code: bytes, pc: int, opcode: int):
    """Exactly the receiver in invoke-virtual {receiver, MediaDataSource}."""
    if opcode==0x6e:
        return code[pc+4]&15 if code[pc+1]>>4>=1 else None
    if opcode==0x74:
        return struct.unpack_from("<H",code,pc+4)[0] if code[pc+1]>=1 else None
    return None


def _exact_extractor_register_origin_details(dex, code: bytes, instructions,
                                             index: int, *, receiver: bool=False,
                                             register_override: int | None=None):
    """Return a finite origin and exact allocation register when present."""
    pc,opcode,_=instructions[index]
    register=(register_override if register_override is not None else
              (_exact_extractor_receiver_register(code,pc,opcode) if receiver
               else _exact_extractor_source_register(code,pc,opcode)))
    if register is None:
        return ("ARGUMENT_SHAPE_UNRESOLVED",None),None
    for j in range(index-1,max(-1,index-81),-1):
        p,op,_=instructions[j]
        if op in (0x0e,0x0f,0x10,0x11,0x27,0x28,0x29,0x2a,
                  0x2b,0x2c) or 0x32<=op<=0x3d:
            return ("FLOW_BOUNDARY_UNRESOLVED",None),None
        if op==0x07:
            if code[p+1]&15==register:
                register=code[p+1]>>4
            continue
        if op==0x08:
            if code[p+1]==register:
                register=struct.unpack_from("<H",code,p+2)[0]
            continue
        if op==0x09:
            if struct.unpack_from("<H",code,p+2)[0]==register:
                register=struct.unpack_from("<H",code,p+4)[0]
            continue
        if op==0x22 and code[p+1]==register:
            return ("NEW_INSTANCE",dex.type(struct.unpack_from("<H",code,p+2)[0])),register
        if op==0x0c and code[p+1]==register:
            if j>0 and instructions[j-1][1] in INVOKE_METHOD:
                return ("INVOKE_RETURN_OBJECT",None),None
            return ("UNLINKED_RESULT",None),None
        if op==0x54 and code[p+1]&15==register:
            return ("INSTANCE_OBJECT_FIELD",None),None
        if op==0x62 and code[p+1]==register:
            return ("STATIC_OBJECT_FIELD",None),None
        if op==0x46 and code[p+1]==register:
            return ("ARRAY_OBJECT_ELEMENT",None),None
        if op==0x12 and code[p+1]&15==register:
            return ("LITERAL_OR_NULL",None),None
        if op in (0x13,0x14,0x15,0x16,0x17,0x18,0x19,0x1a,0x1b,0x23) and code[p+1]==register:
            return ("OTHER_REGISTER_WRITE",None),None
    return ("PARAMETER_OR_CAPTURE_UNRESOLVED",None),None


def _exact_extractor_register_origin(dex, code: bytes, instructions,
                                     index: int, *, receiver: bool=False,
                                     register_override: int | None=None):
    """Conservative straight-line backslice; raw private class remains in memory."""
    return _exact_extractor_register_origin_details(
        dex,code,instructions,index,receiver=receiver,
        register_override=register_override)[0]


def _exact_register_origin_for_register(dex, code: bytes, instructions,
                                        index: int, register: int):
    """Trace one already-decoded invoke argument register without changing its identity."""
    return _exact_extractor_register_origin_details(
        dex,code,instructions,index,register_override=register)[0]


def classify_private_extractor_sink_rows(rows, superclasses, readat, getsize):
    """Publish finite categories ONLY; third-party class/caller never leaves memory."""
    candidates=sorted(owner for owner,parent in superclasses.items()
                      if parent=="Landroid/media/MediaDataSource;"
                      and owner in readat and owner in getsize)
    result=[]
    for caller,(kind,private_type) in rows[:4]:
        if kind=="NEW_INSTANCE":
            if private_type in candidates:
                kind="DIRECT_NEW_TARGET_"+str(candidates.index(private_type))
            else:
                kind="DIRECT_NEW_NON_TARGET"
        result.append(kind)
    return {
        "exact_2025_extractor_mediadatasource_callsites_bounded":len(rows),
        "exact_2025_extractor_mediadatasource_argument_categories":sorted(result),
        "private_source_class_or_caller_disclosed":False,
        "same_decoder_active_track_proven":False,
        "real_player_execution_proven":False,
    }



def exact_extractor_receiver_category(origin) -> str:
    """Finite enum only, never export caller or object type descriptors."""
    kind,actual=origin
    if kind=="NEW_INSTANCE":
        return ("DIRECT_NEW_EXTRACTOR" if actual=="Landroid/media/MediaExtractor;"
                else "DIRECT_NEW_NON_EXTRACTOR")
    allowed={
        "INVOKE_RETURN_OBJECT","UNLINKED_RESULT","INSTANCE_OBJECT_FIELD",
        "STATIC_OBJECT_FIELD","ARRAY_OBJECT_ELEMENT","LITERAL_OR_NULL",
        "OTHER_REGISTER_WRITE","PARAMETER_OR_CAPTURE_UNRESOLVED",
        "FLOW_BOUNDARY_UNRESOLVED","ARGUMENT_SHAPE_UNRESOLVED",
    }
    return kind if kind in allowed else "UNRESOLVED"



def exact_extractor_caller_parameter_shape(dex, method_index: int) -> str:
    """Inspect only the exact source configurator's DEX proto. Never output names."""
    try:
        _owner,_name,proto=dex.method_signature(method_index)
        count,offset=struct.unpack_from("<II",dex.data,72)
        if not 0<=proto<count<=100000 or offset+count*12>len(dex.data):
            return "UNKNOWN_PROTO"
        params_off=struct.unpack_from("<I",dex.data,offset+proto*12+8)[0]
        if params_off==0:
            return "NO_PARAMETERS"
        if params_off+4>len(dex.data):
            return "UNKNOWN_PROTO"
        length=struct.unpack_from("<I",dex.data,params_off)[0]
        if length>24 or params_off+4+2*length>len(dex.data):
            return "UNKNOWN_PROTO"
        params=tuple(dex.type(struct.unpack_from("<H",dex.data,params_off+4+2*i)[0])
                     for i in range(length))
        # Do not serialize or print vendor prototypes.
        if "Landroid/media/MediaExtractor;" in params:
            return "EXACT_EXTRACTOR_PARAMETER"
        if "Landroid/media/MediaDataSource;" in params:
            return "MEDIA_DATA_SOURCE_PARAMETER"
        return "OTHER_PARAMETERS" if params else "NO_PARAMETERS"
    except (AttributeError, IndexError, ValueError, DexError, struct.error):
        return "UNKNOWN_PROTO"


def exact_extractor_caller_return_shape(dex, method_index: int) -> str:
    """Only a public TYPE CATEGORY, never the private return descriptor.

    The exact signed DEX's caller may be a factory. A public return type
    still does not prove the extractor is used by the music player.
    """
    try:
        _owner,_name,proto=dex.method_signature(method_index)
        count,offset=struct.unpack_from("<II",dex.data,72)
        if not 0<=proto<count<=100000 or offset+count*12>len(dex.data):
            return "UNREADABLE_PROTO"
        type_idx=struct.unpack_from("<I",dex.data,offset+proto*12+4)[0]
        actual=dex.type(type_idx)
        if actual=="Landroid/media/MediaExtractor;":
            return "RETURNS_EXTRACTOR"
        if actual=="Landroid/media/MediaDataSource;":
            return "RETURNS_MEDIA_SOURCE"
        if actual=="Landroid/media/MediaFormat;":
            return "RETURNS_MEDIA_FORMAT"
        if actual=="V":
            return "RETURNS_VOID"
        if actual=="[B":
            return "RETURNS_BYTES"
        if actual in ("Z","B","S","C","I","J","F","D"):
            return "RETURNS_PRIMITIVE"
        return "RETURNS_OTHER_OBJECT" if actual.startswith(("L","[")) else "UNREADABLE_PROTO"
    except (AttributeError, IndexError, ValueError, struct.error, DexError):
        return "UNREADABLE_PROTO"


TRACK_MODEL = "Lru/yandex/music/data/audio/o;"
ALBUM_MODEL = "Lru/yandex/music/data/audio/Album;"
SOURCE_ROLE_OWNERS = {
    "LGp0;": "TRACK_CREATOR",
    "LFp0;": "TRACK_CONTINUATION",
    "LDp0;": "TRACK_FLOW",
    "LcA9;": "PLAYER_SOURCE_SETTER",
    "LRAa;": "DESCRIPTOR_CONTINUATION",
    "Lcom/yandex/music/shared/player/download2/o;": "DESCRIPTOR_BUILDER",
    TRACK_MODEL: "TRACK_MODEL",
    ALBUM_MODEL: "ALBUM_MODEL",
    "LiLb;": "MEDIA_SOURCE",
    "LlLb;": "CHILD_FACTORY",
    "LOf6;": "CHILD_ITEM",
}
SEMANTIC_NAME_LABELS = {
    "id", "trackid", "realid", "albumid", "editionid", "duration",
    "durationms", "durationmillis", "length", "lengthms",
    "durationseconds", "versionid",
}


def publisher_audio_type_category(desc: str) -> str:
    if desc==TRACK_MODEL:return "TRACK_OBJECT"
    if desc==ALBUM_MODEL:return "ALBUM_OBJECT"
    if desc=="Landroid/media/MediaExtractor;":return "MEDIA_EXTRACTOR"
    if desc=="Landroid/media/MediaDataSource;":return "MEDIA_DATA_SOURCE"
    if desc=="Landroid/media/MediaFormat;":return "MEDIA_FORMAT"
    if desc=="Ljava/lang/String;":return "STRING"
    if desc=="Ljava/io/FileDescriptor;":return "FILE_DESCRIPTOR"
    if desc=="Landroid/net/Uri;":return "URI"
    if desc=="Landroid/content/Context;":return "CONTEXT"
    if desc in ("I","J","S","B","C","D","F"):return "NUMERIC"
    if desc=="V":return "VOID"
    if desc.startswith(("Lru/yandex/","Lcom/yandex/")):return "YANDEX_OBJECT"
    if desc.startswith(("L","[")):return "OTHER_OBJECT"
    return "OTHER_PRIMITIVE"


def semantic_name_label(name: str) -> str:
    label=re.sub(r"[^a-z0-9]","",name.lower())
    for prefix in ("get","is","has"):
        if label.startswith(prefix):
            label=label[len(prefix):]
            break
    return label if label in SEMANTIC_NAME_LABELS else ""


def _source_role_category(owner: str) -> str:
    if owner in SOURCE_ROLE_OWNERS:return SOURCE_ROLE_OWNERS[owner]
    if owner.startswith(("Lru/yandex/","Lcom/yandex/")):return "OTHER_YANDEX"
    return "OTHER_PACKAGE"


def semantic_identifier_category(name: str) -> str:
    """Map only explicit allowlisted identity/duration labels to safe enums."""
    label = semantic_name_label(name)
    return {
        "trackid": "TRACK_ID",
        "realid": "REAL_ID",
        "albumid": "ALBUM_ID",
        "editionid": "EDITION_ID",
        "versionid": "VERSION_ID",
        "duration": "DURATION",
        "durationms": "DURATION",
        "durationmillis": "DURATION",
        "length": "DURATION",
        "lengthms": "DURATION",
        "durationseconds": "DURATION",
        "id": "GENERIC_ID",
    }.get(label, "")


def semantic_identifier_categories_in_text(value: str):
    """Inspect text only for allowlisted key tokens; never return source text."""
    result = []
    for token in re.split(r"[^A-Za-z0-9_]+", value):
        category = semantic_identifier_category(token)
        if category:
            result.append(category)
    return result


def media_player_source_argument_shape(dex, method_index: int) -> str:
    _owner,_name,proto=dex.method_signature(method_index)
    count,offset=struct.unpack_from("<II",dex.data,72)
    if proto>=count or offset+count*12>len(dex.data):return "UNREADABLE_SHAPE"
    params_off=struct.unpack_from("<I",dex.data,offset+proto*12+8)[0]
    if params_off==0:return "NO_ARGUMENTS"
    if params_off+4>len(dex.data):return "UNREADABLE_SHAPE"
    n=struct.unpack_from("<I",dex.data,params_off)[0]
    if n>24 or params_off+4+n*2>len(dex.data):return "UNREADABLE_SHAPE"
    params=[dex.type(struct.unpack_from("<H",dex.data,params_off+4+i*2)[0])
            for i in range(n)]
    if params==["Ljava/lang/String;"]:return "STRING"
    if params==["Ljava/io/FileDescriptor;"]:return "FILE_DESCRIPTOR"
    if params==["Ljava/io/FileDescriptor;","J","J"]:return "FD_OFFSET_LENGTH"
    if params==["Landroid/net/Uri;"]:return "URI"
    if params==["Landroid/content/Context;","Landroid/net/Uri;"]:return "CONTEXT_URI"
    if params==["Landroid/content/Context;","Landroid/net/Uri;","Ljava/util/Map;"]:
        return "CONTEXT_URI_HEADERS"
    if params==["Landroid/content/res/AssetFileDescriptor;"]:
        return "ASSET_FILE_DESCRIPTOR"
    return "OTHER_PUBLIC_SHAPE"


def media_player_source_register(code: bytes, pc: int, opcode: int,
                                 shape: str):
    registers=_invoke_registers(code,pc,opcode)
    if len(registers)<2:return None
    # Context+Uri overload: MediaPlayer receiver, Context, Uri.
    if shape in ("CONTEXT_URI","CONTEXT_URI_HEADERS"):
        return registers[2] if len(registers)>=3 else None
    return registers[1]


def exact_media_player_uri_producer_call(code: bytes, instructions, index: int,
                                         register: int | None):
    """Resolve only the invoke immediately producing the exact Uri argument.

    Returns (method_ref_index, invoke_pc, invoke_opcode), or None. It follows
    move-object aliases and check-cast only; branches and other writes fail closed.
    """
    if register is None:
        return None
    import lft2_class_inspection as trusted
    audit = trusted.audit
    for j in range(index - 1, max(-1, index - 81), -1):
        pc, op, units = instructions[j]
        if op in (0x0e, 0x0f, 0x10, 0x11, 0x27, 0x28, 0x29, 0x2a,
                  0x2b, 0x2c) or 0x32 <= op <= 0x3d:
            return None
        if op == 0x07:
            if code[pc + 1] & 15 == register:
                register = code[pc + 1] >> 4
            continue
        if op == 0x08:
            if code[pc + 1] == register:
                register = struct.unpack_from("<H", code, pc + 2)[0]
            continue
        if op == 0x09:
            if struct.unpack_from("<H", code, pc + 2)[0] == register:
                register = struct.unpack_from("<H", code, pc + 4)[0]
            continue
        if op == 0x1f:  # check-cast preserves the object register
            continue
        if op == 0x0c and code[pc + 1] == register:
            if j <= 0:
                return None
            invoke_pc, invoke_op, _ = instructions[j - 1]
            if invoke_op not in INVOKE_METHOD or not 0x6e <= invoke_op <= 0x78:
                return None
            return struct.unpack_from("<H", code, invoke_pc + 2)[0], invoke_pc, invoke_op
        words = struct.unpack_from("<" + "H" * units, code, pc)
        if audit.written_register(op, words) == register:
            return None
    return None


def summarize_media_player_callsite_rows(rows) -> dict:
    callsites=[]
    for row in rows[:16]:
        method_steps=sorted(set(row["same_method_steps"]))[:24]
        class_steps=sorted(set(row.get("same_class_steps",())))[:24]
        method_roles=sorted(set(row["same_method_roles"]))[:24]
        class_roles=sorted(set(row.get("same_class_roles",())))[:24]
        callsites.append({
            "api_role":row["api_role"],
            "source_overload_category":row["source_shape"],
            "source_argument_origin_category":row["source_origin"],
            "receiver_origin_category":row["receiver_origin"],
            "caller_parameter_type_categories":row["caller_parameter_categories"],
            "caller_return_type_category":row["return_shape"],
            "same_method_public_steps":method_steps,
            "same_class_public_steps":class_steps,
            "same_method_public_roles":method_roles,
            "same_class_public_roles":class_roles,
            "same_method_has_source_and_prepare":(
                "SET_SOURCE" in method_steps and "PREPARE" in method_steps),
            "same_method_has_start": "START" in method_steps,
            "same_method_has_codec_or_audio_output":(
                "ANDROID_MEDIA_CODEC_INPUT" in method_roles
                or "ANDROID_AUDIO_TRACK_OUTPUT" in method_roles),
            "same_class_has_codec_or_audio_output":(
                "ANDROID_MEDIA_CODEC_INPUT" in class_roles
                or "ANDROID_AUDIO_TRACK_OUTPUT" in class_roles),
        })
    return {
        "exact_media_player_callsite_count_bounded":min(len(rows),16),
        "api_role_categories":sorted({row["api_role"] for row in rows[:16]}),
        "callsites":callsites,
        "real_player_execution_proven":False,
        "same_original_track_album_source_setter_generation_proven":False,
        "publisher_semantic_receipt_proven":False,
    }


def exact_extractor_caller_parameter_type_categories(dex, method_index: int):
    try:
        _owner,_name,proto=dex.method_signature(method_index)
        count,offset=struct.unpack_from("<II",dex.data,72)
        if proto>=count or offset+count*12>len(dex.data):return {"UNREADABLE_PROTO":1}
        params_off=struct.unpack_from("<I",dex.data,offset+proto*12+8)[0]
        if params_off==0:return {}
        if params_off+4>len(dex.data):return {"UNREADABLE_PROTO":1}
        n=struct.unpack_from("<I",dex.data,params_off)[0]
        if n>24 or params_off+4+n*2>len(dex.data):return {"UNREADABLE_PROTO":1}
        cats=Counter()
        for i in range(n):
            type_index=struct.unpack_from("<H",dex.data,params_off+4+i*2)[0]
            cats[publisher_audio_type_category(dex.type(type_index))]+=1
        return dict(sorted(cats.items()))
    except (AttributeError,IndexError,ValueError,struct.error,DexError):
        return {"UNREADABLE_PROTO":1}


def summarize_extractor_source_callsite_rows(rows) -> dict:
    callsites=[]
    for row in rows[:8]:
        method_steps=sorted(set(row["same_method_steps"]))[:20]
        class_steps=sorted(set(row.get("same_class_steps",())))[:20]
        method_roles=sorted(set(row["same_method_roles"]))[:20]
        class_roles=sorted(set(row.get("same_class_roles",())))[:20]
        callsites.append({
            "overload_category":row["overload"],
            "source_argument_origin_category":row["argument_origin"],
            "extractor_receiver_origin_category":row["receiver_origin"],
            "caller_parameter_type_categories":row["caller_parameter_categories"],
            "caller_return_type_category":row["return_shape"],
            "same_method_public_steps":method_steps,
            "same_class_public_steps":class_steps,
            "same_method_public_roles":method_roles,
            "same_class_public_roles":class_roles,
            "same_method_reads_samples":"READ_SAMPLE_DATA" in method_steps,
            "same_class_reads_samples":"READ_SAMPLE_DATA" in class_steps,
            "same_method_has_codec_or_audio_output":(
                "ANDROID_MEDIA_CODEC_INPUT" in method_roles
                or "ANDROID_AUDIO_TRACK_OUTPUT" in method_roles),
            "same_class_has_codec_or_audio_output":(
                "ANDROID_MEDIA_CODEC_INPUT" in class_roles
                or "ANDROID_AUDIO_TRACK_OUTPUT" in class_roles),
        })
    return {
        "exact_setdatasource_callsite_count_bounded":min(len(rows),8),
        "overload_categories":sorted({row["overload"] for row in rows[:8]}),
        "callsites":callsites,
        "real_player_execution_proven":False,
        "same_original_track_album_source_setter_generation_proven":False,
        "publisher_semantic_receipt_proven":False,
    }


def _invoke_registers(code: bytes, pc: int, opcode: int):
    # 35c: {C,D,E,F,G}; 3rc: {vCCCC .. vNNNN}.
    if 0x6e<=opcode<=0x72:
        count=code[pc+1]>>4
        packed=struct.unpack_from("<H",code,pc+4)[0]
        regs=[packed&15,(packed>>4)&15,(packed>>8)&15,(packed>>12)&15,
              code[pc+1]&15]
        return regs[:count]
    if 0x74<=opcode<=0x78:
        count=code[pc+1]
        first=struct.unpack_from("<H",code,pc+4)[0]
        return list(range(first,first+count))
    return []


def _dex_code_bytes(dex, code_off: int) -> bytes:
    if code_off<0 or code_off+16>len(dex.data):
        raise DexError("AUDIO_CODE_HEADER_BOUND")
    units=struct.unpack_from("<I",dex.data,code_off+12)[0]
    if units>200000 or code_off+16+units*2>len(dex.data):
        raise DexError("AUDIO_CODE_BODY_BOUND")
    return dex.data[code_off+16:code_off+16+units*2]


def _register_origin_category(dex, audit, method, flags: int,
                              code_off: int, code: bytes, instructions,
                              call_index: int, register: int) -> str:
    """Straight-line backslice; no control-flow or object-identity inference."""
    for j in range(call_index-1,-1,-1):
        p,op,units=instructions[j]
        words=struct.unpack_from("<"+"H"*units,code,p)
        if op in (0x0e,0x0f,0x10,0x11,0x27,0x28,0x29,0x2a,0x2b,0x2c) or 0x32<=op<=0x3d:
            return "FLOW_BOUNDARY_UNRESOLVED"
        if op in (0x07,0x08,0x09):
            move=audit.move_object_registers(op,words)
            if move is not None:
                dest,source=move
                if dest==register:register=source
            continue
        if op==0x22 and code[p+1]==register:
            type_index=struct.unpack_from("<H",code,p+2)[0]
            return "NEW_"+publisher_audio_type_category(dex.descriptor(type_index))
        if op==0x0c and code[p+1]==register:
            if j>0 and instructions[j-1][1] in INVOKE_METHOD:
                previous_pc=instructions[j-1][0]
                called=struct.unpack_from("<H",code,previous_pc+2)[0]
                target=dex.method(called)
                return "METHOD_RETURN_"+publisher_audio_type_category(
                    target[2][target[2].find(")")+1:])
            return "UNLINKED_RESULT"
        if op==0x54 and (code[p+1]&15)==register:
            field=audit.field_id(dex,struct.unpack_from("<H",code,p+2)[0])
            return "INSTANCE_FIELD_"+publisher_audio_type_category(field[2])
        if op==0x62 and code[p+1]==register:
            field=audit.field_id(dex,struct.unpack_from("<H",code,p+2)[0])
            return "STATIC_FIELD_"+publisher_audio_type_category(field[2])
        if op==0x46 and code[p+1]==register:
            return "ARRAY_OBJECT_ELEMENT"
        if op==0x12 and (code[p+1]&15)==register:
            return "LITERAL_OR_NULL"
        written=audit.written_register(op,words)
        if written==register:
            return "OTHER_REGISTER_WRITE"

    registers_size=dex.u16(code_off)
    incoming_words=dex.u16(code_off+2)
    if incoming_words>registers_size:return "PARAMETER_WINDOW_INVALID"
    cursor=registers_size-incoming_words
    if not flags&0x8:
        if register==cursor:return "METHOD_PARAMETER_THIS"
        cursor+=1
    for typ in audit.parse_types(method[2]):
        if register==cursor:
            return "METHOD_PARAMETER_"+publisher_audio_type_category(typ)
        cursor+=2 if typ in ("J","D") else 1
    return "PARAMETER_OR_CAPTURE_UNRESOLVED"


class _DexTypeAdapter:
    """Bridge the small .type interface used by the exact register backslice."""
    def __init__(self,dex):
        self._dex=dex
    def type(self,index):
        return self._dex.descriptor(index)


class _DexTypeAdapter:
    """Expose the exact .type accessor expected by the local register backslice."""
    def __init__(self,dex):
        self._dex=dex
    def type(self,index):
        return self._dex.descriptor(index)


def inspect_exact_media_extractor_source_lineage(parts) -> dict:
    """Inspect only the exact signed MediaExtractor(MediaDataSource) sink and its source class."""
    import lft2_class_inspection as trusted
    audit=trusted.audit
    dexes=[]
    for apk in parts:
        with zipfile.ZipFile(apk) as archive:
            for info in archive.infolist():
                if not re.fullmatch(r"classes[0-9]*\.dex",info.filename):
                    continue
                if not 100<=info.file_size<=120*1024*1024:
                    raise DexError("AUDIO_LINEAGE_DEX_SIZE_BOUND")
                dexes.append(audit.Dex(archive.read(info)))
                if len(dexes)>32:
                    raise DexError("AUDIO_LINEAGE_DEX_COUNT_BOUND")

    sinks=[]
    for dex in dexes:
        for method,flags,code_off in audit.method_definitions_with_flags(dex):
            code=_dex_code_bytes(dex,code_off)
            try:instructions=decode_instructions(code)
            except FlowDecodeError:continue
            for index,(pc,op,_) in enumerate(instructions):
                if op not in INVOKE_METHOD:continue
                called=struct.unpack_from("<H",code,pc+2)[0]
                if called>=dex.method_count:raise DexError("AUDIO_SINK_METHOD_BOUND")
                target=dex.method(called)
                if target[0]!="Landroid/media/MediaExtractor;" or target[1]!="setDataSource":
                    continue
                if audit.parse_types(target[2])!=["Landroid/media/MediaDataSource;"]:
                    continue
                origin,allocation_register=_exact_extractor_register_origin_details(
                    _DexTypeAdapter(dex),code,instructions,index)
                sinks.append((dex,method,flags,code_off,code,instructions,index,
                              origin,allocation_register))
    if len(sinks)!=1:
        return {
            "exact_sink_count":min(len(sinks),4),
            "sink_caller_parameter_categories":{},
            "source_argument_origin_category":"AMBIGUOUS_OR_MISSING",
            "source_constructor_callsite_count":0,
            "source_constructor_parameter_categories":{},
            "source_constructor_argument_origin_categories":{},
            "source_class_definition_count":0,
            "source_class_declared_field_type_categories":{},
            "source_class_declared_field_semantic_name_candidates":{},
            "source_class_readat_method_bodies":0,
            "source_class_getsize_method_bodies":0,
            "source_reader_direct_track_model_calls":0,
            "source_reader_direct_album_model_calls":0,
            "source_reader_track_album_method_label_candidates":{},
            "same_original_track_album_source_setter_generation_proven":False,
            "publisher_semantic_receipt_proven":False,
            "verdict":"EXACT_MEDIA_EXTRACTOR_SOURCE_LINEAGE_AMBIGUOUS",
        }

    dex,method,flags,code_off,code,instructions,sink_index,origin,allocation_register=sinks[0]
    caller_categories=Counter(
        publisher_audio_type_category(x) for x in audit.parse_types(method[2]))
    source_type=origin[1] if origin[0]=="NEW_INSTANCE" else None
    constructor_calls=[]
    if source_type is not None and allocation_register is not None:
        for index,(pc,op,_) in enumerate(instructions):
            if op not in (0x70,0x76):continue
            called=struct.unpack_from("<H",code,pc+2)[0]
            if called>=dex.method_count:continue
            target=dex.method(called)
            if target[0]!=source_type or target[1]!="<init>":continue
            regs=_invoke_registers(code,pc,op)
            if regs and regs[0]==allocation_register:
                constructor_calls.append((target,index,regs))

    ctor_categories=Counter()
    ctor_origins=Counter()
    ctor_parameter_origin_pairs=Counter()
    if len(constructor_calls)==1:
        constructor,constructor_at,constructor_regs=constructor_calls[0]
        ctor_categories.update(
            publisher_audio_type_category(x) for x in audit.parse_types(constructor[2]))
        expanded=audit.expand_invoke_register_types(
            source_type,audit.parse_types(constructor[2]),False)
        for register,expected_type in zip(constructor_regs,expanded):
            if expected_type is None or register==constructor_regs[0]:
                continue
            origin_category=_register_origin_category(
                dex,audit,method,flags,code_off,code,instructions,
                constructor_at,register)
            ctor_origins[origin_category] += 1
            expected_category=publisher_audio_type_category(expected_type)
            ctor_parameter_origin_pairs[
                expected_category+"__"+origin_category] += 1

    source_definitions=0
    source_field_categories=Counter()
    source_field_labels=Counter()
    reader_readat=reader_getsize=reader_track=reader_album=0
    reader_labels=Counter()
    if source_type is not None:
        for scan_dex in dexes:
            for class_index in range(scan_dex.class_count):
                base=scan_dex.class_offset+class_index*32
                if scan_dex.descriptor(scan_dex.u32(base))==source_type:
                    source_definitions+=1
            fields=audit.declared_fields_for_owner(scan_dex,source_type)
            for _owner,name,typ in fields:
                source_field_categories[publisher_audio_type_category(typ)]+=1
                label=semantic_name_label(name)
                if label:source_field_labels[label]+=1
            for source_method,source_flags,source_off in audit.method_definitions_with_flags(scan_dex):
                if source_method[0]!=source_type or source_method[1] not in ("readAt","getSize"):
                    continue
                if source_method[1]=="readAt":reader_readat+=1
                else:reader_getsize+=1
                body=_dex_code_bytes(scan_dex,source_off)
                try:body_instructions=decode_instructions(body)
                except FlowDecodeError:continue
                for pc,op,_ in body_instructions:
                    if op in INVOKE_METHOD:
                        called=struct.unpack_from("<H",body,pc+2)[0]
                        if called>=scan_dex.method_count:continue
                        target=scan_dex.method(called)
                        if target[0]==TRACK_MODEL:
                            reader_track+=1
                            label=semantic_name_label(target[1])
                            if label:reader_labels["TRACK_"+label]+=1
                        elif target[0]==ALBUM_MODEL:
                            reader_album+=1
                            label=semantic_name_label(target[1])
                            if label:reader_labels["ALBUM_"+label]+=1
                    elif op in tuple(range(0x52,0x59))+tuple(range(0x60,0x67)):
                        field_index=struct.unpack_from("<H",body,pc+2)[0]
                        field=audit.field_id(scan_dex,field_index)
                        if field[0]==TRACK_MODEL:
                            label=semantic_name_label(field[1])
                            if label:reader_labels["TRACK_FIELD_"+label]+=1
                        elif field[0]==ALBUM_MODEL:
                            label=semantic_name_label(field[1])
                            if label:reader_labels["ALBUM_FIELD_"+label]+=1

    # Exactly one direct incoming hop to the sink caller. This is a
    # targeted callsite lookup, not recursive caller/callee expansion.
    incoming_count=0
    incoming_roles=Counter()
    incoming_formals=Counter()
    incoming_expected=Counter()
    incoming_origins=Counter()
    incoming_expected_origin_pairs=Counter()
    incoming_over_bound=False
    expected_register_types=audit.expand_invoke_register_types(
        method[0],audit.parse_types(method[2]),bool(flags&0x8))
    for scan_dex in dexes:
        for caller,caller_flags,caller_off in audit.method_definitions_with_flags(scan_dex):
            body=_dex_code_bytes(scan_dex,caller_off)
            try:body_instructions=decode_instructions(body)
            except FlowDecodeError:continue
            for call_index,(pc,op,_) in enumerate(body_instructions):
                if op not in INVOKE_METHOD:continue
                called=struct.unpack_from("<H",body,pc+2)[0]
                if called>=scan_dex.method_count:continue
                if scan_dex.method(called)!=method:continue
                incoming_count+=1
                if incoming_count>8:
                    incoming_over_bound=True
                    break
                incoming_roles[_source_role_category(caller[0])]+=1
                for typ in audit.parse_types(caller[2]):
                    incoming_formals[publisher_audio_type_category(typ)]+=1
                registers=_invoke_registers(body,pc,op)
                for register,expected_type in zip(registers,expected_register_types):
                    if expected_type is None:continue
                    incoming_expected[publisher_audio_type_category(expected_type)]+=1
                    origin_category=_register_origin_category(
                        scan_dex,audit,caller,caller_flags,caller_off,
                        body,body_instructions,call_index,register)
                    incoming_origins[origin_category] += 1
                    incoming_expected_origin_pairs[
                        publisher_audio_type_category(expected_type)
                        +"__"+origin_category] += 1
            if incoming_over_bound:break
        if incoming_over_bound:break

    has_track_album=(
        caller_categories.get("TRACK_OBJECT",0)>0
        or caller_categories.get("ALBUM_OBJECT",0)>0
        or ctor_categories.get("TRACK_OBJECT",0)>0
        or ctor_categories.get("ALBUM_OBJECT",0)>0
        or source_field_categories.get("TRACK_OBJECT",0)>0
        or source_field_categories.get("ALBUM_OBJECT",0)>0
        or reader_track>0 or reader_album>0
        or any("TRACK_" in k or "ALBUM_" in k for k in reader_labels)
    )
    return {
        "exact_sink_count":1,
        "sink_caller_role_category":SOURCE_ROLE_OWNERS.get(method[0],
            "OTHER_YANDEX" if method[0].startswith(("Lru/yandex/","Lcom/yandex/"))
            else "OTHER_PACKAGE"),
        "sink_caller_parameter_categories":dict(sorted(caller_categories.items())),
        "source_argument_origin_category":(
            "DIRECT_NEW_MEDIA_DATA_SOURCE" if origin[0]=="NEW_INSTANCE" else origin[0]),
        "source_constructor_callsite_count":len(constructor_calls),
        "source_constructor_parameter_categories":dict(sorted(ctor_categories.items())),
        "source_constructor_argument_origin_categories":dict(sorted(ctor_origins.items())),
        "source_constructor_parameter_origin_pairs":dict(sorted(ctor_parameter_origin_pairs.items())),
        "source_class_definition_count":source_definitions,
        "source_class_declared_field_type_categories":dict(sorted(source_field_categories.items())),
        "source_class_declared_field_semantic_name_candidates":dict(sorted(source_field_labels.items())),
        "source_class_readat_method_bodies":reader_readat,
        "source_class_getsize_method_bodies":reader_getsize,
        "source_reader_direct_track_model_calls":reader_track,
        "source_reader_direct_album_model_calls":reader_album,
        "source_reader_track_album_method_label_candidates":dict(sorted(reader_labels.items())),
        "direct_incoming_sink_caller_callsite_count":min(incoming_count,8),
        "direct_incoming_caller_role_categories":dict(sorted(incoming_roles.items())),
        "direct_incoming_caller_formal_parameter_categories":dict(sorted(incoming_formals.items())),
        "direct_incoming_expected_argument_categories":dict(sorted(incoming_expected.items())),
        "direct_incoming_actual_argument_origin_categories":dict(sorted(incoming_origins.items())),
        "direct_incoming_expected_argument_origin_pairs":dict(sorted(incoming_expected_origin_pairs.items())),
        "direct_incoming_scan_over_bound":incoming_over_bound,
        "track_or_album_candidate_present":has_track_album,
        "same_original_track_album_source_setter_generation_proven":False,
        "publisher_semantic_receipt_proven":False,
        "verdict":(
            "EXACT_MEDIA_EXTRACTOR_PATH_HAS_TRACK_OR_ALBUM_CANDIDATE_NO_RECEIPT"
            if has_track_album else
            "EXACT_MEDIA_EXTRACTOR_PATH_NOT_DIRECTLY_LINKED_TO_TRACK_ALBUM"),
    }


# Exact public Android framework method names only. These are STATIC DEX
# invocations, not proof of music playback, same extractor instance or even
# an executed branch. No private symbols or argument values are exported.
EXTRACTOR_LIFECYCLE_STEPS = {
    "setDataSource": "SET_SOURCE",
    "getTrackCount": "GET_TRACK_COUNT",
    "getTrackFormat": "GET_TRACK_FORMAT",
    "selectTrack": "SELECT_TRACK",
    "unselectTrack": "UNSELECT_TRACK",
    "readSampleData": "READ_SAMPLE_DATA",
    "advance": "ADVANCE",
    "getSampleTime": "GET_SAMPLE_TIME",
    "getSampleFlags": "GET_SAMPLE_FLAGS",
    "getSampleTrackIndex": "GET_SAMPLE_TRACK_INDEX",
    "seekTo": "SEEK_TO",
    "release": "RELEASE",
}
METADATA_RETRIEVER_STEPS = {
    "extractMetadata": "EXTRACT_METADATA",
    "getEmbeddedPicture": "GET_EMBEDDED_PICTURE",
}
MEDIA_PLAYER_LIFECYCLE_STEPS = {
    "setDataSource":"SET_SOURCE",
    "prepare":"PREPARE",
    "prepareAsync":"PREPARE_ASYNC",
    "start":"START",
    "pause":"PAUSE",
    "stop":"STOP",
    "release":"RELEASE",
    "reset":"RESET",
    "seekTo":"SEEK_TO",
}


def public_extractor_lifecycle_role(owner: str, name: str) -> str | None:
    if owner=="Landroid/media/MediaExtractor;":
        return EXTRACTOR_LIFECYCLE_STEPS.get(name)
    if owner=="Landroid/media/MediaMetadataRetriever;":
        return METADATA_RETRIEVER_STEPS.get(name)
    if owner=="Landroid/media/MediaPlayer;":
        return MEDIA_PLAYER_LIFECYCLE_STEPS.get(name)
    return None


def classify_private_extractor_sink_lifecycle(rows: list[dict]) -> dict:
    """Return only bounded public API enums for the *one* signed-2025 sink.

    Same-class marker does not imply same MediaExtractor object; same-method
    callsite presence does not imply execution. Synthetic tests guard this.
    """
    if len(rows)!=1:
        return {
            "exact_sink_count":min(len(rows),4),
            "same_method_public_framework_steps":[],
            "same_class_public_framework_steps":[],
            "caller_return_shapes":[],
            "caller_parameter_shapes":[],
            "caller_return_object_opcode_present":False,
            "extractor_receiver_origin_categories":[],
            "same_method_reads_samples":False,
            "same_class_reads_samples":False,
            "unambiguous_single_static_sink":False,
            "live_playback_or_same_object_proven":False,
            "private_symbols_disclosed":False,
        }
    row=rows[0]
    method=sorted(set(row["same_method_steps"]))[:20]
    clazz=sorted(set(row["same_class_steps"]))[:20]
    return {
        "exact_sink_count":1,
        "same_method_public_framework_steps":method,
        "same_class_public_framework_steps":clazz,
        "caller_return_shapes":[row["return_shape"]],
        "caller_parameter_shapes":[row["parameter_shape"]],
        "caller_return_object_opcode_present":row["return_object_opcode"],
        "extractor_receiver_origin_categories":[row["receiver_category"]],
        "same_method_reads_samples":"READ_SAMPLE_DATA" in method,
        "same_class_reads_samples":"READ_SAMPLE_DATA" in clazz,
        "unambiguous_single_static_sink":True,
        "live_playback_or_same_object_proven":False,
        "private_symbols_disclosed":False,
    }

def count_direct_public_invocations(dex, private_sink_rows=None, sink_lifecycle_rows=None, extractor_source_rows=None, media_player_rows=None):
    """Actual DEX invoke instructions; never logs direct caller identities.

    A code path present in DEX is NOT proof that Android executed it.
    Unsupported instruction decoding remains explicit, not a false zero.
    """
    counts=Counter()
    overloads=Counter()
    complete=0
    undecoded=0
    same_body=0
    # These maps exist only in the ephemeral analysis process.
    lifecycle_by_owner={}
    roles_by_owner={}
    exact_sink_methods=[]
    row_start=len(extractor_source_rows) if extractor_source_rows is not None else 0
    media_row_start=len(media_player_rows) if media_player_rows is not None else 0
    media_audit_dex=None
    if media_player_rows is not None:
        import lft2_class_inspection as trusted
        media_audit_dex=trusted.audit.Dex(dex.data)
    for _index, code in dex.code_methods():
        body_roles=set()
        framework_steps=[]
        extractor_sink_indexes=[]
        media_player_indexes=[]
        found_exact_media_sink=False
        try:
            instructions=decode_instructions(code)
        except FlowDecodeError:
            undecoded+=1
            continue
        complete+=1
        for index,(pc,op,_) in enumerate(instructions):
            if op not in INVOKE_METHOD:
                continue
            method_index=struct.unpack_from("<H",code,pc+2)[0]
            if method_index>=dex.method_count:
                raise DexError("AUDIO_CALLSITE_REF_BOUND")
            public_owner,public_name=dex.method(method_index)
            step=public_extractor_lifecycle_role(public_owner,public_name)
            if step is not None:
                framework_steps.append(step)
            role=classify(public_owner,public_name)
            if role:
                counts[role]+=1
                body_roles.add(role)
                if role=="ANDROID_MEDIA_EXTRACTOR_SOURCE":
                    shape=extractor_argument_shape(dex,method_index)
                    overloads[shape]+=1
                    if shape in ("MEDIA_DATA_SOURCE","FILE_DESCRIPTOR","FD_OFFSET_LENGTH"):
                        extractor_sink_indexes.append((index,shape))
                    if shape=="MEDIA_DATA_SOURCE":
                        found_exact_media_sink=True
                        if private_sink_rows is not None:
                            # Keep all supplier types private in-run, never report names.
                            if len(private_sink_rows)>=4:
                                raise DexError("EXACT_EXTRACTOR_SINK_BOUND")
                            private_sink_rows.append((
                                dex.method(_index)[0],
                                _exact_extractor_register_origin(
                                    dex,code,instructions,index)))
                if role in ("ANDROID_MEDIA_PLAYER_SOURCE",
                             "ANDROID_MEDIA_PLAYER_PREPARE",
                             "ANDROID_MEDIA_PLAYER_OUTPUT"):
                    shape=(media_player_source_argument_shape(dex,method_index)
                           if role=="ANDROID_MEDIA_PLAYER_SOURCE" else "NO_ARGUMENTS")
                    media_player_indexes.append((index,role,shape))
        caller_owner=None
        if extractor_source_rows is not None or media_player_rows is not None:
            caller_owner=dex.method(_index)[0] # private key, never serialized
            if framework_steps:
                lifecycle_by_owner.setdefault(caller_owner,set()).update(framework_steps)
            if body_roles:
                roles_by_owner.setdefault(caller_owner,set()).update(body_roles)
            if extractor_source_rows is not None:
                for sink_index,shape in extractor_sink_indexes:
                    argument_origin=_exact_extractor_register_origin(
                        dex,code,instructions,sink_index)
                    receiver_origin=_exact_extractor_register_origin(
                        dex,code,instructions,sink_index,receiver=True)
                    extractor_source_rows.append({
                        "_owner":caller_owner,
                        "overload":shape,
                        "argument_origin":(
                            "DIRECT_NEW_OBJECT" if argument_origin[0]=="NEW_INSTANCE"
                            else argument_origin[0]),
                        "receiver_origin":exact_extractor_receiver_category(receiver_origin),
                        "caller_parameter_categories":exact_extractor_caller_parameter_type_categories(
                            dex,_index),
                        "return_shape":exact_extractor_caller_return_shape(dex,_index),
                        "same_method_steps":tuple(framework_steps),
                        "same_method_roles":tuple(sorted(body_roles)),
                    })
        if media_player_rows is not None:
            for media_index,role,shape in media_player_indexes:
                pc,opcode,_=instructions[media_index]
                receiver_origin=_exact_extractor_register_origin(
                    dex,code,instructions,media_index,receiver=True)
                source_origin=("NO_SOURCE_ARGUMENT",None)
                producer_call=None
                producer_key=None
                if role=="ANDROID_MEDIA_PLAYER_SOURCE":
                    source_register=media_player_source_register(
                        code,pc,opcode,shape)
                    if source_register is not None:
                        source_origin=_exact_register_origin_for_register(
                            dex,code,instructions,media_index,source_register)
                        if source_origin[0]=="INVOKE_RETURN_OBJECT":
                            producer_call=exact_media_player_uri_producer_call(
                                code,instructions,media_index,source_register)
                            if producer_call is not None:
                                producer_index=producer_call[0]
                                if media_audit_dex is not None and producer_index < media_audit_dex.method_count:
                                    producer_key=media_audit_dex.method(producer_index)
                media_player_rows.append({
                    "_owner":caller_owner,
                    "_caller_key":(media_audit_dex.method(_index)
                                   if media_audit_dex is not None else None),
                    "_uri_producer_key":producer_key,
                    "_producer_invoke_pc":(producer_call[1] if producer_call else None),
                    "_producer_invoke_opcode":(producer_call[2] if producer_call else None),
                    "api_role":role,
                    "source_shape":shape,
                    "source_origin":(
                        "DIRECT_NEW_OBJECT" if source_origin[0]=="NEW_INSTANCE"
                        else source_origin[0]),
                    "receiver_origin":(
                        "DIRECT_NEW_OBJECT" if receiver_origin[0]=="NEW_INSTANCE"
                        else receiver_origin[0]),
                    "caller_parameter_categories":exact_extractor_caller_parameter_type_categories(
                        dex,_index),
                    "return_shape":exact_extractor_caller_return_shape(dex,_index),
                    "same_method_steps":tuple(framework_steps),
                    "same_method_roles":tuple(sorted(body_roles)),
                })
        elif framework_steps and sink_lifecycle_rows is not None:
            caller_owner=dex.method(_index)[0] # private key, never serialized
            lifecycle_by_owner.setdefault(caller_owner,set()).update(framework_steps)
        if found_exact_media_sink and sink_lifecycle_rows is not None:
            if len(exact_sink_methods)>=4:
                raise DexError("EXACT_EXTRACTOR_LIFECYCLE_BOUND")
            # The public MediaExtractor receiver is independent from the
            # private MediaDataSource argument previously traced as candidate0.
            sink_index=next((i for i,(pc,op,_) in enumerate(instructions)
                if op in INVOKE_METHOD
                and dex.method(struct.unpack_from("<H",code,pc+2)[0])==
                    ("Landroid/media/MediaExtractor;","setDataSource")
                and extractor_argument_shape(
                    dex,struct.unpack_from("<H",code,pc+2)[0])=="MEDIA_DATA_SOURCE"),None)
            if sink_index is None:
                raise DexError("EXACT_EXTRACTOR_RECEIVER_SINK_MISSING")
            recv=_exact_extractor_register_origin(
                dex,code,instructions,sink_index,receiver=True)
            exact_sink_methods.append((
                dex.method(_index)[0], tuple(framework_steps),
                exact_extractor_caller_return_shape(dex,_index),
                exact_extractor_caller_parameter_shape(dex,_index),
                any(op==0x11 for _,op,_ in instructions),
                exact_extractor_receiver_category(recv)))
        if "ANDROID_MEDIA_EXTRACTOR_SOURCE" in body_roles and (
            "ANDROID_AUDIO_TRACK_OUTPUT" in body_roles or
            "ANDROID_MEDIA_CODEC_INPUT" in body_roles):
            same_body+=1
    if extractor_source_rows is not None:
        for row in extractor_source_rows[row_start:]:
            owner=row.pop("_owner")
            row["same_class_steps"]=tuple(lifecycle_by_owner.get(owner,()))
            row["same_class_roles"]=tuple(sorted(roles_by_owner.get(owner,())))
    if media_player_rows is not None:
        for row in media_player_rows[media_row_start:]:
            owner=row.pop("_owner")
            row["same_class_steps"]=tuple(lifecycle_by_owner.get(owner,()))
            row["same_class_roles"]=tuple(sorted(roles_by_owner.get(owner,())))
    if sink_lifecycle_rows is not None:
        for owner,steps,shape,parameter_shape,returns_object,receiver_category in exact_sink_methods:
            if len(sink_lifecycle_rows)>=4:
                raise DexError("EXACT_EXTRACTOR_LIFECYCLE_BOUND")
            sink_lifecycle_rows.append({
                "same_method_steps":steps,
                "same_class_steps":tuple(lifecycle_by_owner.get(owner,())),
                "return_shape":shape,
                "parameter_shape":parameter_shape,
                "return_object_opcode":returns_object,
                "receiver_category":receiver_category,
            })
    return {
        "direct_public_invocation_counts":{k:min(counts[k],9999) for k in PUBLIC_METHODS},
        "android_extractor_callsite_overload_categories":{
            k:min(overloads[k],9999) for k in EXTRACTOR_SHAPES},
        "extractor_and_renderer_invoked_same_method_bodies_bounded":min(same_body,9999),
        "decoded_code_bodies_bounded":min(complete,999999),
        "undecoded_code_bodies_bounded":min(undecoded,999999),
        "executed_on_real_player_proven":False,
    }


def private_class_superclasses(dex):
    """Use DEX class-def metadata in memory; never emit vendor descriptors."""
    result={}
    for idx in range(dex.class_count):
        off=dex.class_off+32*idx
        if off+12>len(dex.data):
            raise DexError("AUDIO_CLASS_DEF_BOUNDS")
        class_idx=struct.unpack_from("<I",dex.data,off)[0]
        super_idx=struct.unpack_from("<I",dex.data,off+8)[0]
        name=dex.type(class_idx)
        if name in result:
            raise DexError("AUDIO_DUPLICATE_CLASS")
        result[name]=None if super_idx==0xffffffff else dex.type(super_idx)
    return result

def summarize_mediadatasource_inheritance(superclasses,readat_owners,getsize_owners):
    """Subclass structure, NOT a live player or proof any source is selected."""
    base="Landroid/media/MediaDataSource;"
    def is_child(owner):
        seen=set()
        name=owner
        for _ in range(16):
            if name in seen:
                return False
            seen.add(name)
            parent=superclasses.get(name)
            if parent==base:
                return True
            if parent is None:
                return False
            name=parent
        return False
    descendants={name for name in superclasses if is_child(name)}
    direct={name for name in superclasses if superclasses[name]==base}
    return {
        "direct_2025_mediadatasource_subclasses_bounded":min(len(direct),9999),
        "transitive_2025_mediadatasource_subclasses_bounded":min(len(descendants),9999),
        "descendant_readat_method_bodies_bounded":min(len(descendants & set(readat_owners)),9999),
        "descendant_getsize_method_bodies_bounded":min(len(descendants & set(getsize_owners)),9999),
        "current_playback_or_current_track_proven":False,
        "third_party_class_names_disclosed":False,
    }


def make_ephemeral_mediadatasource_targets(path: Path, superclasses, readat, getsize):
    """Generate only an OWN, temporary CI Java target table; never publish."""
    if (path.name!="PrivateMediaDataSourceTargets.java" or path.is_symlink()
        or "exit-callsite-witness-module" not in path.as_posix()
        or path.exists()):
        raise RuntimeError("PRIVATE_SOURCE_TARGET_PATH_INVALID")
    candidates=sorted(name for name,parent in superclasses.items()
                      if parent=="Landroid/media/MediaDataSource;"
                      and name in readat and name in getsize)
    if len(candidates)!=2 or any(
        re.fullmatch(r"L[A-Za-z0-9_/$]{1,180};",name) is None
        for name in candidates):
        raise RuntimeError("EXACT_TWO_PRIVATE_MEDIA_READERS_REQUIRED")
    dotted=[name[1:-1].replace("/",".") for name in candidates]
    lines=(
        "package pro.celikom.a1exitwitness;\n"
        "final class PrivateMediaDataSourceTargets {\n"
        "  static String[] classes() { return new String[]{"
        + ",".join('"'+name+'"' for name in dotted)
        + "}; }\n"
        "}\n"
    )
    file_descriptor=os.open(str(path),os.O_CREAT|os.O_EXCL|os.O_WRONLY,0o600)
    with os.fdopen(file_descriptor,"w",encoding="utf-8") as out:
        out.write(lines)
    return len(candidates)


def _inspect_exact_publisher_method_body(dex, method, flags: int, code_off: int) -> dict:
    """Inspect one exact resolved method body; export only finite categories."""
    import lft2_class_inspection as trusted
    audit = trusted.audit
    params = audit.parse_types(method[2])
    return_type = method[2].split(")", 1)[1]
    formal_categories = Counter(publisher_audio_type_category(x) for x in params)
    has_model_parameter = any(
        publisher_audio_type_category(x) in ("TRACK_OBJECT", "ALBUM_OBJECT")
        for x in params
    )
    owner_track = method[0] == TRACK_MODEL
    owner_album = method[0] == ALBUM_MODEL
    semantic = Counter()
    if owner_track:
        semantic["DECLARED_ON_TRACK_MODEL"] += 1
    if owner_album:
        semantic["DECLARED_ON_ALBUM_MODEL"] += 1
    declared_name = semantic_identifier_category(method[1])
    if declared_name:
        semantic["DECLARED_METHOD_" + declared_name] += 1
    track_calls = 0
    album_calls = 0
    track_fields = 0
    album_fields = 0
    try:
        code = _dex_code_bytes(dex, code_off)
        instructions = decode_instructions(code)
    except FlowDecodeError:
        return {
            "body_decoded": False,
            "formal_parameter_type_categories": dict(sorted(formal_categories.items())),
            "return_type_category": publisher_audio_type_category(return_type),
            "direct_track_model_calls": 0,
            "direct_album_model_calls": 0,
            "direct_track_album_field_references": 0,
            "semantic_identifier_candidate_categories": dict(sorted(semantic.items())),
            "has_track_album_candidate": has_model_parameter or owner_track or owner_album,
            "has_semantic_identifier_candidate": bool(semantic),
            "has_direct_track_album_or_semantic_candidate": (
                has_model_parameter or owner_track or owner_album or bool(semantic)),
        }
    for pc, op, _ in instructions:
        if op in INVOKE_METHOD:
            called = struct.unpack_from("<H", code, pc + 2)[0]
            if called >= dex.method_count:
                raise DexError("URI_PRODUCER_METHOD_REF_BOUND")
            target = dex.method(called)
            if target[0] == TRACK_MODEL:
                track_calls += 1
            elif target[0] == ALBUM_MODEL:
                album_calls += 1
            category = semantic_identifier_category(target[1])
            if category:
                semantic["CALLED_METHOD_" + category] += 1
        elif op in tuple(range(0x52, 0x59)) + tuple(range(0x60, 0x67)):
            field_index = struct.unpack_from("<H", code, pc + 2)[0]
            owner, name, _field_type = audit.field_id(dex, field_index)
            if owner == TRACK_MODEL:
                track_fields += 1
            elif owner == ALBUM_MODEL:
                album_fields += 1
            category = semantic_identifier_category(name)
            if category:
                semantic["FIELD_" + category] += 1
        elif op in (0x1a, 0x1b):
            if op == 0x1a:
                string_index = struct.unpack_from("<H", code, pc + 2)[0]
            else:
                string_index = struct.unpack_from("<I", code, pc + 2)[0]
            if string_index < dex.string_count:
                for category in semantic_identifier_categories_in_text(dex.string(string_index)):
                    semantic["STRING_" + category] += 1
    has_track = has_model_parameter or owner_track or track_calls > 0 or track_fields > 0
    has_album = owner_album or album_calls > 0 or album_fields > 0
    has_semantic = bool(semantic)
    return {
        "body_decoded": True,
        "formal_parameter_type_categories": dict(sorted(formal_categories.items())),
        "return_type_category": publisher_audio_type_category(return_type),
        "direct_track_model_calls": min(track_calls, 999),
        "direct_album_model_calls": min(album_calls, 999),
        "direct_track_album_field_references": min(track_fields + album_fields, 999),
        "semantic_identifier_candidate_categories": dict(sorted(semantic.items())),
        "has_track_album_candidate": has_track or has_album,
        "has_semantic_identifier_candidate": has_semantic,
        "has_direct_track_album_or_semantic_candidate": has_track or has_album or has_semantic,
    }


def inspect_exact_media_player_uri_producer(dexes, media_player_rows) -> dict:
    """Resolve and inspect only the exact Uri producer and its known direct caller.

    No recursive traversal or search for unrelated incoming callers is performed.
    """
    import lft2_class_inspection as trusted
    audit = trusted.audit
    source_rows = [r for r in media_player_rows
                   if r.get("api_role") == "ANDROID_MEDIA_PLAYER_SOURCE"]
    base = {
        "exact_source_setter_callsite_count": min(len(source_rows), 8),
        "uri_producer_return_type_category": "UNRESOLVED",
        "uri_producer_formal_parameter_type_categories": {},
        "uri_producer_definition_count": 0,
        "uri_producer_body_inspected": False,
        "uri_producer_body_direct_track_model_calls": 0,
        "uri_producer_body_direct_album_model_calls": 0,
        "uri_producer_body_direct_track_album_field_references": 0,
        "uri_producer_body_semantic_identifier_candidate_categories": {},
        "known_direct_incoming_caller_body_inspected": False,
        "known_direct_incoming_caller_formal_parameter_type_categories": {},
        "known_direct_incoming_caller_direct_track_model_calls": 0,
        "known_direct_incoming_caller_direct_album_model_calls": 0,
        "known_direct_incoming_caller_direct_track_album_field_references": 0,
        "known_direct_incoming_caller_semantic_identifier_candidate_categories": {},
        "producer_actual_argument_expected_type_categories": {},
        "producer_actual_argument_origin_categories": {},
        "producer_actual_argument_expected_origin_pairs": {},
        "additional_incoming_callers_scanned": False,
        "same_original_track_album_source_setter_generation_proven": False,
        "publisher_semantic_receipt_proven": False,
    }
    if len(source_rows) != 1:
        base["verdict"] = "EXACT_MEDIA_PLAYER_SOURCE_SETTER_NOT_UNIQUE"
        return base
    row = source_rows[0]
    producer_key = row.get("_uri_producer_key")
    caller_key = row.get("_caller_key")
    if producer_key is None:
        base["verdict"] = "EXACT_URI_PRODUCER_INVOKE_RETURN_TARGET_UNRESOLVED"
        return base
    try:
        params = audit.parse_types(producer_key[2])
        return_type = producer_key[2].split(")", 1)[1]
    except Exception:
        base["verdict"] = "EXACT_URI_PRODUCER_SIGNATURE_UNREADABLE"
        return base
    base["uri_producer_return_type_category"] = publisher_audio_type_category(return_type)
    base["uri_producer_formal_parameter_type_categories"] = dict(sorted(
        Counter(publisher_audio_type_category(x) for x in params).items()))
    targets = {producer_key}
    if caller_key is not None:
        targets.add(caller_key)
    definitions = {key: [] for key in targets}
    for dex in dexes:
        for method, flags, code_off in audit.method_definitions_with_flags(dex):
            if method in definitions:
                definitions[method].append((dex, method, flags, code_off))
    producer_defs = definitions.get(producer_key, [])
    base["uri_producer_definition_count"] = min(len(producer_defs), 8)
    if len(producer_defs) != 1:
        base["verdict"] = (
            "EXACT_URI_PRODUCER_DEFINITION_MISSING"
            if not producer_defs else "EXACT_URI_PRODUCER_DEFINITION_AMBIGUOUS")
        return base
    producer_dex, producer_method, producer_flags, producer_off = producer_defs[0]
    producer_body = _inspect_exact_publisher_method_body(
        producer_dex, producer_method, producer_flags, producer_off)
    base["uri_producer_body_inspected"] = producer_body["body_decoded"]
    base["uri_producer_body_direct_track_model_calls"] = producer_body["direct_track_model_calls"]
    base["uri_producer_body_direct_album_model_calls"] = producer_body["direct_album_model_calls"]
    base["uri_producer_body_direct_track_album_field_references"] = producer_body["direct_track_album_field_references"]
    base["uri_producer_body_semantic_identifier_candidate_categories"] = producer_body["semantic_identifier_candidate_categories"]

    caller_body = None
    needs_one_hop = not (
        producer_body["has_track_album_candidate"]
        and producer_body["has_semantic_identifier_candidate"]
    )
    if needs_one_hop and caller_key is not None:
        caller_defs = definitions.get(caller_key, [])
        if len(caller_defs) == 1:
            caller_dex, caller_method, caller_flags, caller_off = caller_defs[0]
            caller_body = _inspect_exact_publisher_method_body(
                caller_dex, caller_method, caller_flags, caller_off)
            base["known_direct_incoming_caller_body_inspected"] = caller_body["body_decoded"]
            base["known_direct_incoming_caller_formal_parameter_type_categories"] = caller_body["formal_parameter_type_categories"]
            base["known_direct_incoming_caller_direct_track_model_calls"] = caller_body["direct_track_model_calls"]
            base["known_direct_incoming_caller_direct_album_model_calls"] = caller_body["direct_album_model_calls"]
            base["known_direct_incoming_caller_direct_track_album_field_references"] = caller_body["direct_track_album_field_references"]
            base["known_direct_incoming_caller_semantic_identifier_candidate_categories"] = caller_body["semantic_identifier_candidate_categories"]

            caller_code = _dex_code_bytes(caller_dex, caller_off)
            caller_instructions = decode_instructions(caller_code)
            producer_pc = row.get("_producer_invoke_pc")
            producer_opcode = row.get("_producer_invoke_opcode")
            call_index = next((i for i, (pc, op, _size) in enumerate(caller_instructions)
                               if pc == producer_pc and op == producer_opcode), None)
            if call_index is not None:
                pc, op, _size = caller_instructions[call_index]
                called = struct.unpack_from("<H", caller_code, pc + 2)[0]
                if called < caller_dex.method_count and caller_dex.method(called) == producer_key:
                    registers = _invoke_registers(caller_code, pc, op)
                    expected_register_types = audit.expand_invoke_register_types(
                        producer_key[0], params, bool(producer_flags & 0x8))
                    expected_categories = Counter()
                    origin_categories = Counter()
                    expected_origin_pairs = Counter()
                    if len(registers) == len(expected_register_types):
                        for register, expected_type in zip(registers, expected_register_types):
                            if expected_type is None:
                                continue
                            expected_category = publisher_audio_type_category(expected_type)
                            origin = _register_origin_category(
                                caller_dex, audit, caller_method, caller_flags,
                                caller_off, caller_code, caller_instructions,
                                call_index, register)
                            expected_categories[expected_category] += 1
                            origin_categories[origin] += 1
                            expected_origin_pairs[expected_category + "__" + origin] += 1
                    base["producer_actual_argument_expected_type_categories"] = dict(sorted(expected_categories.items()))
                    base["producer_actual_argument_origin_categories"] = dict(sorted(origin_categories.items()))
                    base["producer_actual_argument_expected_origin_pairs"] = dict(sorted(expected_origin_pairs.items()))

    caller_has_candidate = bool(
        caller_body and caller_body["has_direct_track_album_or_semantic_candidate"])
    actual_origins = base["producer_actual_argument_origin_categories"]
    actual_has_model_origin = any(
        "TRACK_OBJECT" in key or "ALBUM_OBJECT" in key for key in actual_origins)
    candidate = (
        producer_body["has_direct_track_album_or_semantic_candidate"]
        or caller_has_candidate or actual_has_model_origin
    )
    base["track_or_album_or_semantic_candidate_present"] = bool(candidate)
    base["verdict"] = (
        "EXACT_URI_PRODUCER_HAS_TRACK_ALBUM_OR_SEMANTIC_CANDIDATE_NO_RECEIPT"
        if candidate else
        "EXACT_URI_PRODUCER_AND_KNOWN_CALLER_NO_TRACK_ALBUM_SEMANTIC_LINK"
    )
    return base

def scan_publisher(xapk: Path,private_java: Path|None=None) -> dict:
    if (os.getenv("GITHUB_ACTIONS")!="true"
        or os.getenv("GITHUB_REPOSITORY")!="manufact-test/nomusic"
        or os.getenv("GITHUB_REF_NAME")!="experiment/android-a1-metrica-init-state-observer-arm13-20261112"
        or not xapk.is_file() or xapk.is_symlink()
        or xapk.stat().st_size!=EXPECTED_LEN):
        raise RuntimeError("EXACT_EPHEMERAL_2025_XAPK_ONLY")
    h=hashlib.sha256()
    with xapk.open("rb") as fp:
        for block in iter(lambda:fp.read(1024*1024), b""):
            h.update(block)
    if h.hexdigest()!=EXPECTED_SHA:
        raise RuntimeError("EXACT_2025_XAPK_SHA_MISMATCH")
    with tempfile.TemporaryDirectory(prefix="a1-2025-verified-audio-inventory-") as dirname:
        parts=unbundle_candidate(xapk,Path(dirname))
        if len(parts)!=16:
            raise RuntimeError("EXACT_2025_SPLIT_COUNT_INVALID")
        attestation=verify_split_set(parts)
        if not (
            attestation.get("verified_issuer_signed_splits")==16 and
            attestation.get("all_apks_cryptographically_signed") is True and
            attestation.get("exactly_one_2025_gpr_base_manifest") is True
        ):
            raise RuntimeError("EXACT_PUBLISHER_ATTESTATION_FAILED")
        combined=Counter()
        historical=set()
        dex_count=0
        total_decoded=0
        total_undecoded=0
        shared_bodies=0
        supers={}
        readat=set()
        getsize=set()
        exact_sink_rows=[]
        exact_sink_lifecycle=[]
        all_extractor_source_rows=[]
        all_media_player_rows=[]
        import lft2_class_inspection as trusted
        signed_audit_dexes=[]
        try:
            exact_media_source_lineage=inspect_exact_media_extractor_source_lineage(parts)
        except Exception as lineage_error:
            import traceback
            frames=traceback.extract_tb(lineage_error.__traceback__)[-6:]
            exact_media_source_lineage={
                "verdict":"EXACT_MEDIA_EXTRACTOR_SOURCE_LINEAGE_INCOMPLETE",
                "reason_class":type(lineage_error).__name__,
                "trace_frames":[{"file":Path(frame.filename).name,
                                 "line":frame.lineno,"function":frame.name}
                                for frame in frames],
                "same_original_track_album_source_setter_generation_proven":False,
                "publisher_semantic_receipt_proven":False,
            }
        for apk in parts:
            with zipfile.ZipFile(apk) as archive:
                if archive.testzip() is not None:
                    raise RuntimeError("PUBLISHER_ZIP_BAD_CRC")
                for info in archive.infolist():
                    if not re.fullmatch(r"classes[0-9]*\.dex",info.filename):
                        continue
                    if not 100<=info.file_size<=120*1024*1024:
                        raise RuntimeError("PUBLISHER_DEX_BOUND")
                    raw_dex=archive.read(info)
                    d=Dex(raw_dex)
                    signed_audit_dexes.append(trusted.audit.Dex(raw_dex))
                    dex_count+=1
                    if dex_count>32:
                        raise RuntimeError("PUBLISHER_DEX_COUNT_EXCEEDED")
                    methods=[d.method(i) for i in range(d.method_count)]
                    defined={index for index,_code in d.code_methods()}
                    scan_classes=private_class_superclasses(d)
                    if supers.keys() & scan_classes.keys():
                        raise RuntimeError("AUDIO_DUPLICATE_CLASS_ACROSS_SPLITS")
                    supers.update(scan_classes)
                    readat.update(methods[i][0] for i in defined if methods[i][1]=="readAt")
                    getsize.update(methods[i][0] for i in defined if methods[i][1]=="getSize")
                    row=summarize_methods(methods,defined)
                    for key,value in row["public_api_references"].items(): combined[key]+=value
                    for key,value in row["public_api_defined_bodies"].items(): combined["DEFINED_"+key]+=value
                    historical.update((o,n) for o,n in methods if (o,n) in HISTORICAL)
                    direct=count_direct_public_invocations(
                        d,exact_sink_rows,exact_sink_lifecycle,
                        all_extractor_source_rows,all_media_player_rows)
                    total_decoded+=direct["decoded_code_bodies_bounded"]
                    total_undecoded+=direct["undecoded_code_bodies_bounded"]
                    shared_bodies+=direct["extractor_and_renderer_invoked_same_method_bodies_bounded"]
                    for shape,n in direct["android_extractor_callsite_overload_categories"].items():
                        combined["SHAPE_"+shape]+=n
                    for role,n in direct["direct_public_invocation_counts"].items():
                        combined["CALL_"+role]+=n
        if dex_count==0:
            raise RuntimeError("PUBLISHER_DEX_MISSING")
        exact_media_player_uri_producer=inspect_exact_media_player_uri_producer(
            signed_audit_dexes,all_media_player_rows)
        ephemeral_count=(make_ephemeral_mediadatasource_targets(
            private_java,supers,readat,getsize) if private_java is not None else 0)
    return {
        "private_media_target_count_bounded":ephemeral_count,
        "verdict":"VERIFIED_2025_PUBLISHER_AUDIO_API_INVENTORY_ONLY",
        "publisher_issuer_verified_splits":16,
        "publisher_dex_count_bounded":dex_count,
        "public_api_references":{k:min(combined[k],9999) for k in PUBLIC_METHODS},
        "public_api_defined_bodies":{k:min(combined["DEFINED_"+k],9999) for k in PUBLIC_METHODS},
        "historical_2026_candidate_symbols_present_bounded":len(historical),
        "direct_public_invocation_counts": {
            k:min(combined["CALL_"+k],9999) for k in PUBLIC_METHODS},
        "decoded_code_bodies_bounded":min(total_decoded,999999),
        "undecoded_code_bodies_bounded":min(total_undecoded,999999),
        "android_extractor_callsite_overload_categories":{
            k:min(combined["SHAPE_"+k],9999) for k in EXTRACTOR_SHAPES},
        "extractor_and_renderer_invoked_same_method_bodies_bounded":min(shared_bodies,9999),
        "mediadata_source_class_contract":summarize_mediadatasource_inheritance(
            supers,readat,getsize),
        "exact_media_extractor_source_argument_audit":classify_private_extractor_sink_rows(
            exact_sink_rows,supers,readat,getsize),
        "exact_media_extractor_source_lifecycle_audit":classify_private_extractor_sink_lifecycle(
            exact_sink_lifecycle),
        "exact_media_extractor_source_lineage":exact_media_source_lineage,
        "exact_extractor_source_callsite_audit":summarize_extractor_source_callsite_rows(
            all_extractor_source_rows),
        "exact_media_player_callsite_audit":summarize_media_player_callsite_rows(
            all_media_player_rows),
        "exact_media_player_uri_producer_audit":exact_media_player_uri_producer,
        "actual_current_track_binding_proven":False,
        "source_before_decoder_execution_proven":False,
        "native_audio_playback_proven":False,
        "vendor_binary_modified_or_published":False,
    }

def main():
    parser=argparse.ArgumentParser()
    parser.add_argument("--xapk",type=Path,required=True)
    parser.add_argument("--private-java",type=Path,default=None)
    args=parser.parse_args()
    try:
        print(json.dumps(scan_publisher(args.xapk,args.private_java),sort_keys=True))
    except Exception as err:
        # Deliberately do not disclose private exception text, symbols or paths.
        import traceback
        frames=traceback.extract_tb(err.__traceback__)[-8:]
        trace=[{"file":Path(frame.filename).name,"line":frame.lineno,
                "function":frame.name} for frame in frames]
        print(json.dumps({"verdict":"PUBLISHER_AUDIO_API_INVENTORY_INCOMPLETE",
                          "reason_class":type(err).__name__,
                          "trace_frames":trace,
                          "native_audio_playback_proven":False},sort_keys=True))
        return 2
    return 0

if __name__=="__main__":
    sys.exit(main())
