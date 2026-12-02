#!/usr/bin/env python3
"""Read-only signed #170gpr trace for source, Factory, ExoPlayer and item identity.

Scans every defined method body in all six publisher-signed DEX files.
Reports source/Factory hierarchy, ExoPlayer and current-item contracts, direct
invoke origins, method-handle/call-site references, coroutine callers, and
the boundary before decoder preparation. It never infers runtime selection
from a static type or URI alone.
No vendor strings, field names, URLs, media, APK, XAPK or DEX bytes are emitted.
"""
from __future__ import annotations

import argparse
import contextlib
import hashlib
import json
import os
import re
import shutil
import sys
import tempfile
import zipfile
from collections import Counter, defaultdict
from pathlib import Path

HERE = Path(__file__).resolve().parent
REPO = HERE.parents[1]
sys.path.insert(0, str(REPO / "tools" / "android-native-gate1"))

from inspect_android_host import Dex, DexError, DEX_MAX
from trace_native_callers import INVOKES, method_definitions
from audit_native_register_bridge import (
    instructions, invoke_registers, move_object_registers,
    instruction_successors,
)
from audit_native_source_factory_register_handoff import _written_registers
from audit_native_typed_wrapper_coroutines import method_profile, parse_types, field_at, brief_type
from audit_native_media_implementors import relations
from audit_native_source_real_callers_arm64_once import (
    _sdk_tool, _extract_and_verify_all_splits, gpr,
)

TARGET = ("Lo4y;", "c", "(Lxfs;Ljgv;Lwzi;)Lnro;")
LO4Y_D = ("Lo4y;", "d", "(Ljgv;)Lwzi;")
TARGET_OWNER = "Lo4y;"
LJGV = "Ljgv;"
LLKY = "Llky;"
LK77 = "Lk77;"
LW010 = "Lw010;"
LW4Y_Z = ("Lw4y;", "z", "(Landroid/net/Uri;)Lglz;")
LGLZ = "Lglz;"
LNRO = "Lnro;"
LE48 = "Le48;"
LGA4 = "Lga4;"
LHA4 = "Lha4;"
LM48 = "Lm48;"
LE93 = "Le93;"
LT9J = "Lt9j;"
LV38 = "Lv38;"
LC0N = "Lc0n;"
WZI = "Lwzi;"
LJGV = "Ljgv;"
LGYI = "Lgyi;"
MEDIA3_MEDIA_SOURCE = "Landroidx/media3/exoplayer/source/MediaSource;"
MEDIA3_DATA_SOURCE = "Landroidx/media3/datasource/DataSource;"
EXO2_MEDIA_SOURCE = "Lcom/google/android/exoplayer2/source/MediaSource;"
EXO2_DATA_SOURCE = "Lcom/google/android/exoplayer2/upstream/DataSource;"
MEDIA3_MEDIA_SOURCE_FACTORY = "Landroidx/media3/exoplayer/source/MediaSource$Factory;"
MEDIA3_DATA_SOURCE_FACTORY = "Landroidx/media3/datasource/DataSource$Factory;"
MEDIA3_PLAYER = "Landroidx/media3/common/Player;"
MEDIA3_EXOPLAYER = "Landroidx/media3/exoplayer/ExoPlayer;"
MEDIA3_MEDIA_ITEM = "Landroidx/media3/common/MediaItem;"
EXO2_MEDIA_SOURCE_FACTORY = "Lcom/google/android/exoplayer2/source/MediaSource$Factory;"
EXO2_DATA_SOURCE_FACTORY = "Lcom/google/android/exoplayer2/upstream/DataSource$Factory;"
EXO2_PLAYER = "Lcom/google/android/exoplayer2/Player;"
EXO2_EXOPLAYER = "Lcom/google/android/exoplayer2/ExoPlayer;"
EXO2_MEDIA_ITEM = "Lcom/google/android/exoplayer2/MediaItem;"
SOURCE_SIGNATURE_TYPES = frozenset({
    LNRO, LE48, LGA4, LHA4, LM48, LE93, LT9J, LV38, LC0N, WZI, LJGV, LW010,
    MEDIA3_MEDIA_SOURCE, MEDIA3_DATA_SOURCE, MEDIA3_MEDIA_SOURCE_FACTORY,
    MEDIA3_DATA_SOURCE_FACTORY, MEDIA3_PLAYER, MEDIA3_EXOPLAYER, MEDIA3_MEDIA_ITEM,
    EXO2_MEDIA_SOURCE, EXO2_DATA_SOURCE, EXO2_MEDIA_SOURCE_FACTORY,
    EXO2_DATA_SOURCE_FACTORY, EXO2_PLAYER, EXO2_EXOPLAYER, EXO2_MEDIA_ITEM,
})
MEDIA_API_METHODS = frozenset({
    "prepare", "prepareSource", "createPeriod", "releasePeriod", "releaseSource",
    "maybeThrowSourceInfoRefreshError", "createMediaSource", "createDataSource",
    "setMediaSource", "setMediaSources", "setMediaItem", "setMediaItems",
    "open", "read", "getUri", "close", "getResponseHeaders",
    "getCurrentMediaItem", "getMediaItemAt", "getCurrentMediaItemIndex",
})
MEDIA_API_OWNERS = frozenset({
    MEDIA3_MEDIA_SOURCE, MEDIA3_DATA_SOURCE, MEDIA3_MEDIA_SOURCE_FACTORY,
    MEDIA3_DATA_SOURCE_FACTORY, MEDIA3_PLAYER, MEDIA3_EXOPLAYER,
    EXO2_MEDIA_SOURCE, EXO2_DATA_SOURCE, EXO2_MEDIA_SOURCE_FACTORY,
    EXO2_DATA_SOURCE_FACTORY, EXO2_PLAYER, EXO2_EXOPLAYER,
})
MAX_SOURCE_API_CALLS = 600
MAX_SOURCE_HIERARCHY_CLASSES = 160
MAX_SOURCE_HIERARCHY_METHODS = 240
MAX_PLAYER_HIERARCHY_METHODS = 220
MAX_FACTORY_HIERARCHY_METHODS = 160
MAX_PLAYER_CONTRACT_CALLS = 1200
MAX_FACTORY_CONTRACT_CALLS = 500
MAX_METHOD_BODIES = 1_000_000
MAX_ORIGINS = 12
MAX_CALLERS = 200
MAX_TYPED_METHODS = 80
MAX_REFLECTION_CANDIDATES = 80

# Exact, bounded follow-up targets for the 02.12.2026 #170gpr source/player trace.
FOCUSED_METHOD_NAMES_BY_OWNER = {
    "Lq9j;": None,
    "Lyzt;": ("<init>", "M0", "U", "y", "f1", "R0", "S0", "V0"),
    "Lfxc;": None,
    "Ls93;": None,
    "Lro7;": ("<init>", "M0", "U", "y", "R0", "S0", "V0", "h1", "i1"),
    "Lwxc;": ("M0", "U", "y", "R0", "S0", "V0"),
    "Lal8;": None,
    "Lmro;": None,
    "Lo4y;": ("a", "b", "c", "d"),
    "Lnro;": None,
    "Lga4;": None,
    "Lha4;": None,
    "Lhro;": None,
    "Lkro;": None,
    "Lwxo;": None,
    "Le48;": None,
    "Lm48;": None,
    "Lv38;": None,
    "Lv1j;": None,
    "Lt9j;": ("o",),
    "Ltmi;": None,
    "Lvqm;": None,
    "Lavn;": None,
    "Lixc;": None,
    "Lbns;": None,
    "Lttt;": None,
    "Lh5v;": None,
    "Liaj;": None,
    "Lexc;": None,
    "Lyto;": None,
    "Lf5u;": None,
    "Lawc;": None,
    "Lai8;": None,
    "Lm98;": None,
    "Lxkw;": None,
    "Lkc6;": None,
    "Ly6d;": None,
    "Lzw6;": None,
    "Lwzi;": None,
    "Lezi;": None,
    "Lg5v;": None,
    "Lh5v;": None,
    "Lgdj;": None,
    "Lqc5;": None,
    "Lnc5;": None,
    "Lvus;": None,
    "Lnzi;": None,
    "Lt9j;": None,
    "Leef;": None,
    "Laj8;": None,
    "Lkg8;": None,
    "Lyx6;": None,
    "Llc6;": None,
    "Lya4;": None,
    "Lfy6;": None,
    "Lirs;": None,
    "Lc0n;": None,
    "Lfj6;": None,
    "Lr47;": None,
    "Lza4;": None,
    "Lk27;": None,
    "Ljr7;": None,
    "Lv6d;": None,
    "Lwk8;": None,
    "Lxk8;": None,
    "Ldj8;": None,
    "Lwmi;": None,
    "Lwgz;": None,
    "Lumi;": None,
    "Lvmi;": None,
    "Lmyd;": None,
    "Lmc5;": None,
    "Loxc;": None,
    "Lujz;": None,
    "Lw1j;": None,
    "Lb4v;": None,
    "Ledj;": None,
    "Laaj;": None,
    "Landroidx/media3/exoplayer/dash/DashMediaSource$Factory;": None,
    "Landroidx/media3/exoplayer/hls/HlsMediaSource$Factory;": None,
    "Landroidx/media3/exoplayer/rtsp/RtspMediaSource$Factory;": None,
    "Landroidx/media3/exoplayer/smoothstreaming/SsMediaSource$Factory;": None,
    "Lp28;": None,
    "Lf7f;": None,
    "Lgpq;": None,
    "Lllt;": None,
    "Lv4q;": None,
    "Ls4q;": None,
    "Lfor;": None,
    "Ly1j;": None,
    "Lx1j;": None,
    "Lm02;": None,
    "Llk8;": None,
    "Liyc;": None,
    "Lx8n;": None,
    "Lmxc;": None,
    "Ld5v;": None,
    "Lhxc;": None,
    "Lphj;": None,
    "Lblf;": None,
    "Lwkf;": None,
    "Lzun;": None,
    "Landroidx/media3/exoplayer/Renderer;": None,
    "Landroidx/media3/exoplayer/mediacodec/MediaCodecRenderer;": None,
    "Landroidx/media3/exoplayer/mediacodec/MediaCodecAdapter;": None,
    "Landroidx/media3/exoplayer/mediacodec/MediaCodecAudioRenderer;": None,
    "Landroidx/media3/exoplayer/mediacodec/MediaCodecVideoRenderer;": None,
    "Landroidx/media3/exoplayer/audio/MediaCodecAudioRenderer;": None,
    "Landroidx/media3/exoplayer/video/MediaCodecVideoRenderer;": None,
    "Landroid/media/MediaCodec;": None,
}
FOCUSED_ALL_METHOD_OWNERS = frozenset(
    owner for owner, names in FOCUSED_METHOD_NAMES_BY_OWNER.items()
    if names is None
)
FOCUSED_CALL_NAMES_BY_OWNER = {
    "Lq9j;": ("c",),
    "Lyzt;": ("<init>", "M0", "U", "y", "f1", "R0", "S0", "V0"),
    "Lfxc;": None,
    "Ls93;": None,
    "Lro7;": ("<init>", "M0", "U", "y", "R0", "S0", "V0"),
    "Lwxo;": ("<init>",),
    "Lnro;": ("<init>", "o"),
    "Lga4;": ("a", "b", "c", "d"),
    "Lha4;": ("<init>", "b", "f", "read", "close", "d", "getUri", "p"),
    "Lal8;": ("<init>", "c"),
    "Lmro;": ("<init>", "c"),
    "Le48;": ("a",),
    "Lm48;": ("b", "read", "close", "getUri", "p", "c"),
    "Lv38;": ("b", "read", "close", "getUri"),
    "Lt9j;": ("o",),
    "Lhro;": None,
    "Lkro;": None,
    "Lv1j;": None,
    "Ltmi;": None,
    "Lvqm;": None,
    "Lavn;": ("<init>",),
    "Lixc;": ("<init>",),
    "Lttt;": None,
    "Lh5v;": None,
    "Liaj;": None,
    "Lexc;": None,
    "Lyto;": None,
    "Lf5u;": None,
    "Lawc;": None,
    "Lai8;": None,
    "Lm98;": None,
    "Lxkw;": None,
    "Lkc6;": None,
    "Ly6d;": None,
    "Lzw6;": None,
    "Lwzi;": None,
    "Lezi;": None,
    "Lg5v;": None,
    "Lh5v;": None,
    "Lgdj;": None,
    "Lqc5;": None,
    "Lnc5;": None,
    "Lvus;": None,
    "Lnzi;": None,
    "Lt9j;": None,
    "Leef;": None,
    "Laj8;": None,
    "Lkg8;": None,
    "Lyx6;": None,
    "Llc6;": None,
    "Lya4;": None,
    "Lfy6;": None,
    "Lirs;": None,
    "Lc0n;": None,
    "Lfj6;": None,
    "Lr47;": None,
    "Lza4;": None,
    "Lk27;": None,
    "Ljr7;": None,
    "Lv6d;": None,
    "Lwk8;": None,
    "Lxk8;": None,
    "Ldj8;": None,
    "Lwmi;": None,
    "Lwgz;": None,
    "Lumi;": None,
    "Lvmi;": None,
    "Lmyd;": None,
    "Lmc5;": None,
    "Loxc;": None,
    "Lujz;": None,
    "Lw1j;": None,
    "Lb4v;": None,
    "Ledj;": None,
    "Laaj;": None,
    "Landroidx/media3/exoplayer/Renderer;": None,
    "Landroidx/media3/exoplayer/mediacodec/MediaCodecRenderer;": None,
    "Landroidx/media3/exoplayer/mediacodec/MediaCodecAdapter;": None,
    "Landroid/media/MediaCodec;": None,
    "Lp28;": None,
    "Lf7f;": None,
    "Lgpq;": None,
    "Lllt;": None,
    "Lv4q;": None,
    "Ls4q;": None,
    "Lfor;": None,
    "Ly1j;": None,
    "Lx1j;": None,
    "Lm02;": None,
    "Llk8;": None,
    "Liyc;": None,
    "Lx8n;": None,
    "Lmxc;": None,
    "Ld5v;": None,
    "Lhxc;": None,
    "Lphj;": None,
    "Lblf;": None,
    "Lwkf;": None,
    "Lzun;": None,
    "Landroidx/media3/exoplayer/Renderer;": None,
    "Landroidx/media3/exoplayer/mediacodec/MediaCodecRenderer;": None,
    "Landroidx/media3/exoplayer/mediacodec/MediaCodecAdapter;": None,
    "Landroidx/media3/exoplayer/mediacodec/MediaCodecAudioRenderer;": None,
    "Landroidx/media3/exoplayer/mediacodec/MediaCodecVideoRenderer;": None,
    "Landroidx/media3/exoplayer/audio/MediaCodecAudioRenderer;": None,
    "Landroidx/media3/exoplayer/video/MediaCodecVideoRenderer;": None,
    "Landroid/media/MediaCodec;": None,
}
FOCUSED_ALL_CALL_OWNERS = frozenset(
    owner for owner, names in FOCUSED_CALL_NAMES_BY_OWNER.items()
    if names is None
)
FOCUSED_TYPES = {
    "Lq9j;", "Lyzt;", "Lfxc;", "Ls93;", "Lro7;", "Lwxc;", "Lwxo;",
    "Lt9j;", "Lnro;", "Le93;", "Le48;", "Lm48;", "Lha4;", "Lhro;",
    "Lv38;", "Lga4;", "Lkro;", "Lv1j;", "Lwzi;", "Ltmi;", "Lvqm;",
    "Lavn;", "Lixc;", "Lbns;", "Lttt;", "Lh5v;", "Liaj;", "Lexc;",
    "Lyto;", "Lf5u;", "Lawc;", "Lai8;", "Lm98;", "Lxkw;",
    "Lkc6;", "Ly6d;", "Lzw6;", "Lwzi;", "Lezi;", "Lg5v;", "Lh5v;",
    "Lgdj;", "Lqc5;", "Lnc5;", "Lvus;", "Lnzi;", "Lt9j;",
    "Leef;", "Laj8;", "Lkg8;", "Lyx6;", "Llc6;", "Lya4;", "Lfy6;", "Lirs;", "Lc0n;",
    "Lfj6;", "Lr47;", "Lza4;", "Lk27;", "Ljr7;", "Lv6d;", "Lwk8;", "Lxk8;", "Ldj8;",
    "Lwmi;", "Lwgz;", "Lumi;", "Lvmi;", "Lmyd;", "Lmc5;", "Loxc;", "Lujz;",
    "Lw1j;", "Lb4v;", "Ledj;", "Laaj;",
    "Landroidx/media3/exoplayer/dash/DashMediaSource$Factory;",
    "Landroidx/media3/exoplayer/hls/HlsMediaSource$Factory;",
    "Landroidx/media3/exoplayer/rtsp/RtspMediaSource$Factory;",
    "Landroidx/media3/exoplayer/smoothstreaming/SsMediaSource$Factory;",
    "Landroidx/media3/exoplayer/dash/DashMediaSource;",
    "Landroidx/media3/exoplayer/hls/HlsMediaSource;",
    "Landroidx/media3/exoplayer/rtsp/RtspMediaSource;",
    "Landroidx/media3/exoplayer/smoothstreaming/SsMediaSource;",
    "Landroidx/media3/exoplayer/Renderer;",
    "Landroidx/media3/exoplayer/mediacodec/MediaCodecRenderer;",
    "Landroidx/media3/exoplayer/mediacodec/MediaCodecAdapter;",
    "Landroid/media/MediaCodec;",
    "Lp28;",
    "Lf7f;",
    "Lgpq;",
    "Lllt;",
    "Lv4q;",
    "Ls4q;",
    "Lfor;",
    "Ly1j;",
    "Lx1j;",
    "Lm02;",
    "Llk8;",
    "Liyc;",
    "Lx8n;",
    "Lmxc;",
    "Ld5v;",
    "Lhxc;",
    "Lphj;",
    "Lblf;",
    "Lwkf;",
    "Lzun;",
    "Landroidx/media3/exoplayer/Renderer;",
    "Landroidx/media3/exoplayer/mediacodec/MediaCodecRenderer;",
    "Landroidx/media3/exoplayer/mediacodec/MediaCodecAdapter;",
    "Landroidx/media3/exoplayer/mediacodec/MediaCodecAudioRenderer;",
    "Landroidx/media3/exoplayer/mediacodec/MediaCodecVideoRenderer;",
    "Landroidx/media3/exoplayer/audio/MediaCodecAudioRenderer;",
    "Landroidx/media3/exoplayer/video/MediaCodecVideoRenderer;",
    "Landroid/media/MediaCodec;",
}
MAX_FOCUSED_METHODS = 3800
MAX_FOCUSED_CALLS = 18000
EXPECTED_XAPK_SHA256 = "90e276682b13771018ffca73ae5e27c02e5283b369178f9f87d8aa292b9ce8e3"


def _focused_method_matches(method, extra_owners=()):
    owner, name, _proto = method
    if owner in FOCUSED_ALL_METHOD_OWNERS or owner in extra_owners:
        return True
    return name in FOCUSED_METHOD_NAMES_BY_OWNER.get(owner, ())


def _focused_call_matches(callee, extra_owners=()):
    owner, name, proto = callee
    if name == "M0" and proto == "()Lwzi;":
        return True
    if name in ("U", "y") and "Lwzi;" in proto:
        return True
    if owner in FOCUSED_ALL_CALL_OWNERS or owner in extra_owners:
        return True
    return name in FOCUSED_CALL_NAMES_BY_OWNER.get(owner, ())


def _branch_target_pc(pc, op, words):
    """Return (target_pc, signed_offset) using DEX code-unit PC semantics."""
    if op == 0x28:  # goto/8, 10t
        raw = (words[0] >> 8) & 0xFF
        offset = (raw ^ 0x80) - 0x80
    elif op == 0x29:  # goto/16, 20t
        raw = words[1] & 0xFFFF
        offset = (raw ^ 0x8000) - 0x8000
    elif op == 0x2A:  # goto/32, 30t
        raw = (words[1] | (words[2] << 16)) & 0xFFFFFFFF
        offset = (raw ^ 0x80000000) - 0x80000000
    elif 0x32 <= op <= 0x3D:  # if-* / if-*z, 22t / 21t
        raw = words[1] & 0xFFFF
        offset = (raw ^ 0x8000) - 0x8000
    else:
        return None, None
    return pc + offset, offset


def _focused_callsite_row(dex, body, caller, code_off, ordinal, op, words, callee):
    registers = invoke_registers(op, words)
    params = _unbounded_param_types(callee[2])
    word = 0 if op in (0x71, 0x77) else 1
    arguments = []
    for parameter_index, descriptor in enumerate(params):
        register = registers[word] if len(registers) > word else None
        arguments.append({
            "parameter_index": parameter_index,
            "type": descriptor,
            "register": register,
            "origin": (
                _trace_register_origin(dex, body, caller, code_off, ordinal, register)
                if register is not None else [{"kind": "CALLSITE_REGISTER_MISSING"}]
            ),
        })
        word += 2 if descriptor in ("J", "D") else 1
    receiver_register = registers[0] if op not in (0x71, 0x77) and registers else None
    result_register = None
    if ordinal + 1 < len(body):
        _next_pc, next_op, next_words = body[ordinal + 1]
        if next_op in (0x0A, 0x0B, 0x0C):
            result_register = next_words[0] & 0xFF
    return {
        "caller": _safe_profile(caller),
        "callee": _safe_profile(callee),
        "callee_signature": list(callee),
        "invoke_kind": _opcode_kind(op),
        "invoke_ordinal": ordinal,
        "callsite_pc": body[ordinal][0],
        "receiver_register": receiver_register,
        "result_register": result_register,
        "receiver_origin": (
            _trace_register_origin(dex, body, caller, code_off, ordinal, receiver_register)
            if receiver_register is not None else [{"kind": "STATIC_OR_MISSING_RECEIVER"}]
        ),
        "arguments": arguments,
    }


def _origin_has_method_return(origins, owner, name, proto):
    return any(
        origin.get("kind") == "METHOD_RETURN"
        and origin.get("callee_signature") == [owner, name, proto]
        for origin in origins
    )


def _origin_has_any_m0_method_return(origins):
    return any(
        origin.get("kind") == "METHOD_RETURN"
        and isinstance(origin.get("callee_signature"), list)
        and len(origin["callee_signature"]) == 3
        and origin["callee_signature"][1] == "M0"
        and origin.get("return_type") == "Lwzi;"
        for origin in origins
    )


def _origin_matches_callsite(origins, callsite):
    return any(
        origin.get("kind") == "METHOD_RETURN"
        and origin.get("callee_signature") == callsite.get("callee_signature")
        and origin.get("callsite_ordinal") == callsite.get("invoke_ordinal")
        for origin in origins
    )


def _origin_field_tokens(origins, owner, field_type):
    return {
        origin.get("field_identity_token")
        for origin in origins
        if origin.get("kind") == "INSTANCE_FIELD_READ"
        and origin.get("field_owner") == owner
        and origin.get("field_type") == field_type
        and origin.get("field_identity_token")
    }


def _rough_parameter_count(proto):
    try:
        end = proto.index(")")
        i = 1
        count = 0
        while i < end:
            while i < end and proto[i] == "[":
                i += 1
            if i >= end:
                return None
            if proto[i] == "L":
                stop = proto.find(";", i, end)
                if stop < 0:
                    return None
                i = stop + 1
            else:
                i += 1
            count += 1
        return count
    except (ValueError, IndexError):
        return None




def _unbounded_param_types(proto):
    if not proto.startswith("(") or ")" not in proto:
        raise DexError("PROTO_INVALID")
    body = proto[1:proto.index(")")]
    result = []
    i = 0
    while i < len(body):
        start = i
        while i < len(body) and body[i] == "[":
            i += 1
        if i >= len(body):
            raise DexError("PROTO_INVALID_ARRAY")
        if body[i] == "L":
            end = body.find(";", i)
            if end < 0:
                raise DexError("PROTO_UNTERMINATED_TYPE")
            i = end + 1
        elif body[i] in "ZBSCIJFD":
            i += 1
        else:
            raise DexError("PROTO_INVALID_TYPE")
        result.append(body[start:i])
    return result


def _argument_word_for_parameter(proto, parameter_index, has_receiver):
    params = _unbounded_param_types(proto)
    if parameter_index < 0 or parameter_index >= len(params):
        return None
    word = 1 if has_receiver else 0
    for index, descriptor in enumerate(params):
        if index == parameter_index:
            return word
        word += 2 if descriptor in ("J", "D") else 1
    return None

def _safe_profile(method):
    try:
        return method_profile(method)
    except DexError:
        owner, name, proto = method
        returned = proto.split(")", 1)[-1] if ")" in proto else "other-object"
        return {
            "owner": brief_type(owner),
            "method": name[:35],
            "param_types": [],
            "param_count": _rough_parameter_count(proto),
            "return_type": brief_type(returned),
            "mentions_eed": False,
            "continuation": "Lkotlin/coroutines/Continuation;" in proto,
            "signature_profile_truncated": True,
        }


def _uleb(dex, pos):
    value = 0
    for i in range(5):
        dex.bounds(pos, 1)
        b = dex.data[pos]
        pos += 1
        if i == 4 and b & 0xF0:
            raise DexError("ULEB_OVERFLOW")
        value |= (b & 0x7F) << (7 * i)
        if b < 0x80:
            return value, pos
    raise DexError("ULEB_UNTERMINATED")


def _method_definitions_with_flags(dex):
    """Yield (method_idx, access_flags, code_off) for every defined method."""
    seen = 0
    for class_index in range(dex.class_count):
        class_off = dex.class_offset + class_index * 32
        owner = dex.descriptor(dex.u32(class_off))
        data_off = dex.u32(class_off + 24)
        if not data_off:
            continue
        n_static, pos = _uleb(dex, data_off)
        n_instance, pos = _uleb(dex, pos)
        n_direct, pos = _uleb(dex, pos)
        n_virtual, pos = _uleb(dex, pos)
        if max(n_static, n_instance, n_direct, n_virtual) > MAX_METHOD_BODIES:
            raise DexError("CLASS_DATA_LIMIT")
        for _ in range(n_static + n_instance):
            _, pos = _uleb(dex, pos)
            _, pos = _uleb(dex, pos)
        for count in (n_direct, n_virtual):
            previous = 0
            for _ in range(count):
                delta, pos = _uleb(dex, pos)
                method_idx = previous + delta
                previous = method_idx
                access_flags, pos = _uleb(dex, pos)
                code_off, pos = _uleb(dex, pos)
                if method_idx >= dex.method_count:
                    raise DexError("METHOD_INDEX_OOB")
                if dex.method(method_idx)[0] != owner:
                    raise DexError("METHOD_OWNER_MISMATCH")
                seen += 1
                if seen > MAX_METHOD_BODIES:
                    raise DexError("METHOD_DEFINITION_LIMIT")
                if code_off:
                    yield method_idx, access_flags, code_off


def _map_items(dex):
    map_off = dex.u32(52)
    if not map_off:
        return {}
    dex.bounds(map_off, 4)
    count = dex.u32(map_off)
    if count > 100_000:
        raise DexError("MAP_ITEM_LIMIT")
    dex.bounds(map_off + 4, count * 12)
    result = {}
    for i in range(count):
        pos = map_off + 4 + i * 12
        item_type = dex.u16(pos)
        item_count = dex.u32(pos + 4)
        item_off = dex.u32(pos + 8)
        result[item_type] = (item_count, item_off)
    return result


def _read_encoded_value(dex, pos, handles, protos, depth=0):
    """Read one encoded_value, retaining only method-handle/proto indexes."""
    if depth > 12:
        raise DexError("ENCODED_VALUE_DEPTH")
    dex.bounds(pos, 1)
    header = dex.data[pos]
    pos += 1
    value_type = header & 0x1F
    value_arg = header >> 5
    if value_type == 0x1C:  # VALUE_ARRAY
        count, pos = _uleb(dex, pos)
        if count > 4096:
            raise DexError("ENCODED_ARRAY_LIMIT")
        for _ in range(count):
            pos = _read_encoded_value(dex, pos, handles, protos, depth + 1)
        return pos
    if value_type == 0x1D:  # VALUE_ANNOTATION
        _, pos = _uleb(dex, pos)  # type_idx
        count, pos = _uleb(dex, pos)
        if count > 4096:
            raise DexError("ENCODED_ANNOTATION_LIMIT")
        for _ in range(count):
            _, pos = _uleb(dex, pos)  # name_idx
            pos = _read_encoded_value(dex, pos, handles, protos, depth + 1)
        return pos
    if value_type == 0x1E:  # VALUE_NULL
        return pos
    if value_type == 0x1F:  # VALUE_BOOLEAN
        if value_arg > 1:
            raise DexError("ENCODED_BOOLEAN_INVALID")
        return pos
    byte_count = value_arg + 1
    dex.bounds(pos, byte_count)
    value = int.from_bytes(dex.data[pos:pos + byte_count], "little", signed=False)
    if value_type == 0x16:  # VALUE_METHOD_HANDLE
        handles.append(value)
    elif value_type == 0x15:  # VALUE_METHOD_TYPE
        protos.append(value)
    pos += byte_count
    return pos


def _method_handle_table(dex):
    count, offset = _map_items(dex).get(0x0008, (0, 0))
    if count > 100_000:
        raise DexError("METHOD_HANDLE_LIMIT")
    rows = []
    for i in range(count):
        pos = offset + i * 8
        dex.bounds(pos, 8)
        handle_type = dex.u16(pos)
        member_idx = dex.u16(pos + 4)
        target = dex.method(member_idx) if 4 <= handle_type <= 8 else None
        rows.append({"kind": handle_type, "member_idx": member_idx, "target": target})
    return rows


def _call_site_handles(dex):
    count, offset = _map_items(dex).get(0x0007, (0, 0))
    if count > 100_000:
        raise DexError("CALL_SITE_LIMIT")
    rows = {}
    for i in range(count):
        array_off = dex.u32(offset + i * 4)
        dex.bounds(array_off, 1)
        value_count, pos = _uleb(dex, array_off)
        if value_count > 4096:
            raise DexError("CALL_SITE_VALUE_LIMIT")
        handles, protos = [], []
        for _ in range(value_count):
            pos = _read_encoded_value(dex, pos, handles, protos)
        rows[i] = {"handles": handles, "protos": protos}
    return rows


def _opcode_kind(op):
    if op in (0x6E, 0x74): return "INVOKE_VIRTUAL"
    if op in (0x6F, 0x75): return "INVOKE_SUPER"
    if op in (0x70, 0x76): return "INVOKE_DIRECT"
    if op in (0x71, 0x77): return "INVOKE_STATIC"
    if op in (0x72, 0x78): return "INVOKE_INTERFACE"
    if op in (0xFA, 0xFB): return "INVOKE_POLYMORPHIC"
    if op in (0xFC, 0xFD): return "INVOKE_CUSTOM"
    return "INVOKE_OTHER"


def _is_assignable(relationships, child, expected):
    if child == expected:
        return True
    seen = set()
    stack = [child]
    while stack and len(seen) < 100_000:
        current = stack.pop()
        if current in seen:
            continue
        seen.add(current)
        row = relationships.get(current)
        if not row:
            continue
        for parent in row[1]:
            if parent == expected:
                return True
            if parent not in seen:
                stack.append(parent)
    return False


def _transitive_descendants(relationships, target):
    return sorted(
        owner for owner in relationships
        if owner != target and _is_assignable(relationships, owner, target)
    )


def _class_flag_profile(flags):
    return {
        "interface": bool(flags & 0x200),
        "abstract": bool(flags & 0x400),
        "final": bool(flags & 0x10),
    }


def _method_flag_profile(flags):
    return {
        "static": bool(flags & 0x8),
        "private": bool(flags & 0x2),
        "final": bool(flags & 0x10),
        "native": bool(flags & 0x100),
        "abstract": bool(flags & 0x400),
        "synthetic": bool(flags & 0x1000),
    }


def _entry_parameter_for_register(dex, code_off, method, reg):
    registers_size = dex.u16(code_off)
    input_words = dex.u16(code_off + 2)
    try:
        args, _ = parse_types(method[2])
    except DexError:
        return None
    expected_words = sum(2 if x in ("J", "D") else 1 for x in args)
    if input_words not in (expected_words, expected_words + 1):
        return None
    is_static = input_words == expected_words
    base = registers_size - input_words
    if base < 0:
        return None
    if not is_static:
        if reg == base:
            return {"kind": "INSTANCE_RECEIVER", "type": "this"}
        base += 1
    cursor = base
    for index, descriptor in enumerate(args):
        width = 2 if descriptor in ("J", "D") else 1
        if cursor <= reg < cursor + width:
            return {
                "kind": "METHOD_PARAMETER",
                "parameter_index": index,
                "type": descriptor,
            }
        cursor += width
    return None


def _predecessors(body):
    positions = {pc: i for i, (pc, _, _) in enumerate(body)}
    result = defaultdict(list)
    for i, (pc, op, words) in enumerate(body):
        next_pc = body[i + 1][0] if i + 1 < len(body) else pc + 1
        for successor in instruction_successors(pc, op, words, next_pc):
            if successor in positions:
                result[positions[successor]].append(i)
    return positions, result


def _trace_register_origin(dex, body, method, code_off, stop_index, register, depth=0):
    """Bounded backward reaching-definition trace for one object register."""
    if depth > 2:
        return [{"kind": "RECEIVER_ORIGIN_DEPTH_LIMIT"}]
    positions, predecessors = _predecessors(body)
    work = [(pred, register, False, 0) for pred in predecessors.get(stop_index, [])]
    visited = set()
    origins = []
    while work and len(visited) < 5000 and len(origins) < MAX_ORIGINS:
        index, current_reg, crossed_branch, level = work.pop()
        state = (index, current_reg, crossed_branch)
        if state in visited or level > 180:
            continue
        visited.add(state)
        pc, op, words = body[index]
        prior = predecessors.get(index, [])
        moved = move_object_registers(op, words)
        if moved and moved[0] == current_reg:
            for pred in prior:
                work.append((pred, moved[1], crossed_branch, level + 1))
            continue
        primitive_move = None
        if op == 0x01:  # move vA, vB
            primitive_move = ((words[0] >> 8) & 0xF, (words[0] >> 12) & 0xF)
        elif op == 0x02:  # move/from16 vAA, vBBBB
            primitive_move = ((words[0] >> 8) & 0xFF, words[1])
        elif op == 0x03:  # move/16 vAAAA, vBBBB
            primitive_move = (words[1], words[2])
        if primitive_move and primitive_move[0] == current_reg:
            for pred in prior:
                work.append((pred, primitive_move[1], crossed_branch, level + 1))
            continue
        if op == 0x1F and ((words[0] >> 8) & 0xFF) == current_reg:  # check-cast
            for pred in prior:
                work.append((pred, current_reg, crossed_branch, level + 1))
            continue
        if op == 0x1F and ((words[0] >> 8) & 0xFF) == current_reg:  # check-cast preserves the object register
            continue
        if op in (0x0A, 0x0B, 0x0C) and ((words[0] >> 8) & 0xFF) == current_reg:
            callee = None
            if prior:
                ppc, pop, pwords = body[prior[0]]
                if pop in INVOKES:
                    callee = dex.method(pwords[1])
            origins.append({
                "kind": "METHOD_RETURN",
                "callee": _safe_profile(callee) if callee else None,
                "callee_signature": list(callee) if callee else None,
                "callsite_ordinal": prior[0] if callee else None,
                "return_type": callee[2].split(")", 1)[-1] if callee else "UNKNOWN",
                "branch_crossed": crossed_branch,
            })
            continue
        if op == 0x54 and ((words[0] >> 8) & 0xF) == current_reg:  # iget-object
            owner, field_type = field_at(dex, words[1])
            receiver_reg = (words[0] >> 12) & 0xF
            receiver_origins = _trace_register_origin(
                dex, body, method, code_off, index, receiver_reg, depth + 1
            )
            origins.append({
                "kind": "INSTANCE_FIELD_READ",
                "field_owner": owner,
                "field_type": field_type,
                "field_slot_index": words[1],
                "field_identity_token": _field_identity_token(dex, words[1]),
                "receiver_origins": receiver_origins[:4],
                "branch_crossed": crossed_branch,
            })
            continue
        if op == 0x62 and ((words[0] >> 8) & 0xFF) == current_reg:  # sget-object
            owner, field_type = field_at(dex, words[1])
            origins.append({
                "kind": "STATIC_FIELD_READ",
                "field_owner": owner,
                "field_type": field_type,
                "branch_crossed": crossed_branch,
            })
            continue
        if op == 0x22 and ((words[0] >> 8) & 0xFF) == current_reg:  # new-instance
            origins.append({
                "kind": "NEW_INSTANCE",
                "type": dex.descriptor(words[1]),
                "allocation_ordinal": index,
                "branch_crossed": crossed_branch,
            })
            continue
        if op == 0x23 and ((words[0] >> 8) & 0xFF) == current_reg:  # new-array
            origins.append({
                "kind": "NEW_ARRAY",
                "type": dex.descriptor(words[1]),
                "allocation_ordinal": index,
                "branch_crossed": crossed_branch,
            })
            continue
        if op == 0x12 and ((words[0] >> 8) & 0xF) == current_reg:  # const/4
            literal = (words[0] >> 12) & 0xF
            value = (literal ^ 0x8) - 0x8
            origins.append({"kind": "CONST_INT", "value": value, "branch_crossed": crossed_branch})
            continue
        if op == 0x13 and ((words[0] >> 8) & 0xFF) == current_reg:  # const/16
            literal = words[1] & 0xFFFF
            value = (literal ^ 0x8000) - 0x8000
            origins.append({"kind": "CONST_INT", "value": value, "branch_crossed": crossed_branch})
            continue
        if op == 0x14 and ((words[0] >> 8) & 0xFF) == current_reg:  # const
            literal = (words[1] | (words[2] << 16)) & 0xFFFFFFFF
            value = (literal ^ 0x80000000) - 0x80000000
            origins.append({"kind": "CONST_INT", "value": value, "branch_crossed": crossed_branch})
            continue
        if op == 0x15 and ((words[0] >> 8) & 0xFF) == current_reg:  # const/high16
            literal = words[1] & 0xFFFF
            value = ((literal ^ 0x8000) - 0x8000) << 16
            origins.append({"kind": "CONST_INT", "value": value, "branch_crossed": crossed_branch})
            continue
        if op == 0x1A and ((words[0] >> 8) & 0xFF) == current_reg:  # const-string
            origins.append({
                "kind": "CONST_STRING",
                "value": dex.string(words[1]),
                "branch_crossed": crossed_branch,
            })
            continue
        if op == 0x1B and ((words[0] >> 8) & 0xFF) == current_reg:  # const-string/jumbo
            string_index = words[1] | (words[2] << 16)
            origins.append({
                "kind": "CONST_STRING",
                "value": dex.string(string_index),
                "branch_crossed": crossed_branch,
            })
            continue
        if op == 0x1C and ((words[0] >> 8) & 0xFF) == current_reg:  # const-class
            origins.append({
                "kind": "CONST_CLASS",
                "type": dex.descriptor(words[1]),
                "pc": pc,
                "ordinal": index,
                "branch_crossed": crossed_branch,
            })
            continue
        if op == 0xD8 and ((words[0] >> 8) & 0xFF) == current_reg:  # add-int/lit8
            source_register = words[1] & 0xFF
            raw_literal = (words[1] >> 8) & 0xFF
            literal = (raw_literal ^ 0x80) - 0x80
            source_origins = _trace_register_origin(
                dex, body, method, code_off, index, source_register, depth + 1
            )
            row = {
                "kind": "ADD_INT_LITERAL",
                "operator": "add-int/lit8",
                "source_register": source_register,
                "source_origins": source_origins[:4],
                "literal": literal,
                "pc": pc,
                "ordinal": index,
                "branch_crossed": crossed_branch,
            }
            if len(source_origins) == 1 and source_origins[0].get("kind") == "CONST_INT":
                row["computed_value"] = source_origins[0]["value"] + literal
            origins.append(row)
            continue
        if op == 0x46 and ((words[0] >> 8) & 0xFF) == current_reg:  # aget-object
            array_register = words[1] & 0xFF
            index_register = (words[1] >> 8) & 0xFF
            origins.append({
                "kind": "ARRAY_ELEMENT_READ",
                "array_register": array_register,
                "index_register": index_register,
                "array_origin": _trace_register_origin(
                    dex, body, method, code_off, index, array_register, depth + 1
                ),
                "index_origin": _trace_register_origin(
                    dex, body, method, code_off, index, index_register, depth + 1
                ),
                "branch_crossed": crossed_branch,
            })
            continue
        written = _written_registers(op, words)
        if written is not None and current_reg in written:
            origins.append({
                "kind": "UNKNOWN_REGISTER_WRITE",
                "opcode": op,
                "branch_crossed": crossed_branch,
            })
            continue
        if prior:
            branch_here = op in (0x28, 0x29, 0x2A) or 0x32 <= op <= 0x3D or op in (0x2B, 0x2C)
            for pred in prior:
                work.append((pred, current_reg, crossed_branch or branch_here, level + 1))
        else:
            param = _entry_parameter_for_register(dex, code_off, method, current_reg)
            origins.append(param or {"kind": "NO_REACHING_DEFINITION"})
    if work:
        origins.append({"kind": "ORIGIN_SEARCH_BOUND_REACHED"})
    unique = []
    seen = set()
    for row in origins:
        key = json.dumps(row, sort_keys=True)
        if key not in seen:
            seen.add(key)
            unique.append(row)
    return unique[:MAX_ORIGINS] or [{"kind": "NO_ORIGIN_FOUND"}]


def _reflection_classification(class_literal_target, class_name_target,
                               method_name_target, lookup_api_seen,
                               invoke_api_seen):
    class_target = class_literal_target or class_name_target
    if class_target and method_name_target and lookup_api_seen and invoke_api_seen:
        return "EXACT_CLASS_AND_METHOD_LOOKUP_PLUS_INVOKE_CANDIDATE"
    if class_target and method_name_target and lookup_api_seen:
        return "EXACT_CLASS_AND_METHOD_LOOKUP_CANDIDATE"
    if class_target and lookup_api_seen:
        return "TARGET_CLASS_REFLECTION_WITH_DYNAMIC_METHOD_NAME_CANDIDATE"
    if method_name_target and lookup_api_seen:
        return "METHOD_NAME_ONLY_REFLECTION_CANDIDATE"
    return None


def _is_coroutine_or_callback(method, relationships):
    owner, name, proto = method
    ancestry = []
    seen = set()
    stack = [owner]
    while stack and len(seen) < 128:
        current = stack.pop()
        if current in seen:
            continue
        seen.add(current)
        row = relationships.get(current)
        if not row:
            continue
        ancestry.extend(row[1])
        stack.extend(row[1])
    continuation = (
        "Lkotlin/coroutines/Continuation;" in proto
        or name in ("invokeSuspend", "create")
        or any("Continuation" in x or "SuspendLambda" in x for x in ancestry)
    )
    callback = name == "invoke" and any("Function" in x or "Lambda" in x for x in ancestry)
    return continuation, callback


def _scan_method_handles(dex, body, method, method_handles, call_sites,
                         matching_handles):
    rows = []
    handle_registers = {}
    for ordinal, (pc, op, words) in enumerate(body):
        if op in (0x2B, 0x2C) or 0x28 <= op <= 0x2A or 0x32 <= op <= 0x3D:
            handle_registers.clear()
        if op == 0xFE:  # const-method-handle
            dest = (words[0] >> 8) & 0xFF
            handle_index = words[1]
            handle_registers.pop(dest, None)
            if handle_index < len(method_handles) and handle_index in matching_handles:
                handle_registers[dest] = handle_index
                rows.append({
                    "kind": "CONST_METHOD_HANDLE_REFERENCE",
                    "ordinal": ordinal,
                    "handle_kind": method_handles[handle_index]["kind"],
                })
            continue
        if op in (0xFC, 0xFD):  # invoke-custom; bootstrap arguments may contain target handle
            call_site = call_sites.get(words[1], {})
            matched = [
                h for h in call_site.get("handles", [])
                if h in matching_handles
            ]
            if matched:
                rows.append({
                    "kind": "INVOKE_CUSTOM_METHOD_HANDLE_CALLSITE",
                    "ordinal": ordinal,
                    "matching_target_handle_count": len(matched),
                    "callsite_mentions_wzi": any(
                        WZI in dex.prototype(p) for p in call_site.get("protos", [])
                        if p < dex.proto_count
                    ),
                })
        if op in (0xFA, 0xFB):  # invoke-polymorphic on a MethodHandle register
            regs = invoke_registers(op, words)
            if regs and regs[0] in handle_registers:
                rows.append({
                    "kind": "METHOD_HANDLE_INVOKE_POLYMORPHIC",
                    "ordinal": ordinal,
                    "handle_kind": method_handles[handle_registers[regs[0]]]["kind"],
                })
        moved = move_object_registers(op, words)
        if moved:
            dest, source = moved
            if source in handle_registers:
                handle_registers[dest] = handle_registers[source]
            else:
                handle_registers.pop(dest, None)
            continue
        written = _written_registers(op, words)
        if written:
            for register in written:
                handle_registers.pop(register, None)
    return rows


def _scan_reflection(dex, body, method):
    class_literal_target = False
    class_name_target = False
    method_name_target = False
    lookup_api_seen = False
    invoke_api_seen = False
    for _, op, words in body:
        if op == 0x1C and dex.descriptor(words[1]) == TARGET_OWNER:
            class_literal_target = True
        elif op in (0x1A, 0x1B):
            string_index = words[1] if op == 0x1A else words[1] | (words[2] << 16)
            value = dex.string(string_index)
            if value == "c":
                method_name_target = True
            normalized = value.replace(".", "/")
            target_name = TARGET_OWNER[1:-1]
            if normalized in (target_name, "L" + target_name + ";", "L" + target_name):
                class_name_target = True
        elif op in INVOKES:
            owner, name, _ = dex.method(words[1])
            if owner in ("Ljava/lang/Class;", "Ljava/lang/ClassLoader;"):
                if name in ("getDeclaredMethod", "getMethod", "getDeclaredMethods",
                            "getMethods", "forName", "loadClass"):
                    lookup_api_seen = True
            if owner == "Ljava/lang/invoke/MethodHandles$Lookup;":
                if name in ("findStatic", "findVirtual", "findSpecial",
                            "findConstructor", "unreflect", "unreflectSpecial"):
                    lookup_api_seen = True
            if owner == "Ljava/lang/reflect/Method;" and name == "invoke":
                invoke_api_seen = True
    classification = _reflection_classification(
        class_literal_target, class_name_target, method_name_target,
        lookup_api_seen, invoke_api_seen
    )
    if not classification:
        return None
    return {
        "caller": _safe_profile(method),
        "classification": classification,
        "exact_target_class_literal_seen": class_literal_target,
        "exact_target_class_name_literal_seen": class_name_target,
        "target_method_name_literal_seen": method_name_target,
        "reflection_lookup_api_seen": lookup_api_seen,
        "reflective_invoke_api_seen": invoke_api_seen,
        "actual_target_invocation_proven": False,
    }




def _field_identity_token(dex, field_index):
    count, table = dex.table(80, 8)
    if field_index < 0 or field_index >= count:
        raise DexError("BAD_FIELD_INDEX")
    pos = table + field_index * 8
    owner = dex.descriptor(dex.u16(pos))
    field_type = dex.descriptor(dex.u16(pos + 2))
    private_name = dex.string(dex.u32(pos + 4))
    raw = "\\0".join((owner, field_type, private_name)).encode("utf-8")
    return hashlib.sha256(raw).hexdigest()[:20]


def _field_access_summary(dex, body):
    reads = Counter()
    writes = Counter()
    for _, op, words in body:
        if 0x52 <= op <= 0x58 or 0x60 <= op <= 0x66 or 0x59 <= op <= 0x5F or 0x67 <= op <= 0x6D:
            owner, field_type = field_at(dex, words[1])
            if owner == WZI:
                key = (owner, field_type)
                if op <= 0x58 or 0x60 <= op <= 0x66:
                    reads[key] += 1
                else:
                    writes[key] += 1
    return reads, writes




def _summarize_lo4y_d(dex, body, code_off, method):
    returns = []
    constructor_calls = []
    call_targets = []
    relevant_fields = []
    for ordinal, (pc, op, words) in enumerate(body):
        if op == 0x11:  # return-object
            register = (words[0] >> 8) & 0xFF
            returns.append({
                "ordinal": ordinal,
                "register": register,
                "origin": _trace_register_origin(
                    dex, body, method, code_off, ordinal, register
                ),
            })
        if op in INVOKES:
            callee = dex.method(words[1])
            if callee[0] == WZI and callee[1] == "<init>":
                registers = invoke_registers(op, words)
                params = _unbounded_param_types(callee[2])
                word = 1  # constructor receiver
                arguments = []
                for index, descriptor in enumerate(params):
                    register = registers[word] if len(registers) > word else None
                    arguments.append({
                        "parameter_index": index,
                        "type": descriptor,
                        "register": register,
                        "origin": (
                            _trace_register_origin(
                                dex, body, method, code_off, ordinal, register
                            ) if register is not None else [{"kind": "CALLSITE_REGISTER_MISSING"}]
                        ),
                    })
                    word += 2 if descriptor in ("J", "D") else 1
                constructor_calls.append({
                    "ordinal": ordinal,
                    "callee": _safe_profile(callee),
                    "arguments": arguments,
                })
            elif len(call_targets) < 60:
                call_targets.append({
                    "ordinal": ordinal,
                    "callee": _safe_profile(callee),
                    "invoke_kind": _opcode_kind(op),
                })
        if 0x52 <= op <= 0x6D:
            owner, field_type = field_at(dex, words[1])
            if owner == LJGV or owner == WZI or field_type in (LJGV, WZI):
                relevant_fields.append({
                    "ordinal": ordinal,
                    "field_slot_index": words[1],
                    "field_identity_token": _field_identity_token(dex, words[1]),
                    "field_owner": owner,
                    "field_type": field_type,
                    "operation": (
                        "READ" if op <= 0x58 or 0x60 <= op <= 0x66 else "WRITE"
                    ),
                })
    return {
        "method": _safe_profile(method),
        "instruction_count": len(body),
        "return_object_sites": returns,
        "wzi_constructor_calls": constructor_calls,
        "other_call_targets": call_targets,
        "relevant_field_accesses": relevant_fields,
    }




def _summarize_generic_method(dex, body, code_off, method, focus_types):
    returns = []
    calls = []
    all_calls = []
    fields = []
    all_fields = []
    type_operations = []
    for ordinal, (pc, op, words) in enumerate(body):
        if op == 0x11:
            register = (words[0] >> 8) & 0xFF
            returns.append({
                "ordinal": ordinal,
                "register": register,
                "origin": _trace_register_origin(
                    dex, body, method, code_off, ordinal, register
                ),
            })
        elif op in INVOKES:
            callee = dex.method(words[1])
            row = {
                "ordinal": ordinal,
                "callee": _safe_profile(callee),
                "invoke_kind": _opcode_kind(op),
            }
            if len(all_calls) < 180:
                all_calls.append(row)
            if callee[0] in focus_types or any(t in callee[2] for t in focus_types):
                calls.append(row)
        elif op in (0x1C, 0x1F, 0x20, 0x22, 0x23):
            type_operations.append({
                "ordinal": ordinal,
                "operation": {
                    0x1C: "CONST_CLASS",
                    0x1F: "CHECK_CAST",
                    0x20: "INSTANCE_OF",
                    0x22: "NEW_INSTANCE",
                    0x23: "NEW_ARRAY",
                }[op],
                "type": dex.descriptor(words[1]),
            })
        elif 0x52 <= op <= 0x6D:
            owner, field_type = field_at(dex, words[1])
            field_row = {
                "ordinal": ordinal,
                "field_slot_index": words[1],
                "field_identity_token": _field_identity_token(dex, words[1]),
                "field_owner": owner,
                "field_type": field_type,
                "operation": (
                    "READ" if op <= 0x58 or 0x60 <= op <= 0x66 else "WRITE"
                ),
            }
            if len(all_fields) < 240:
                all_fields.append(field_row)
            if owner in focus_types or field_type in focus_types:
                fields.append(field_row)
    return {
        "method": _safe_profile(method),
        "instruction_count": len(body),
        "return_object_sites": returns,
        "all_call_targets": all_calls,
        "focus_call_targets": calls[:120],
        "all_field_accesses": all_fields,
        "focus_field_accesses": fields[:160],
        "type_operations": type_operations[:240],
    }


def _scan_signed_splits(split_paths):
    relationships = {}
    dex_count = 0
    method_body_count = 0
    target_definitions = []
    lo4y_d_definitions = []
    lk77_w_definitions = []
    lw4y_z_definitions = []
    direct_callers = []
    lo4y_d_callers = []
    llky_constructor_callers = []
    llky_constructor_writes = []
    llky_invoke_suspend_reads = []
    llky_defined_methods = []
    ljgv_defined_methods = []
    lk77_defined_methods = []
    lw010_defined_methods = []
    lglz_defined_methods = []
    llky_field_refs = set()
    ljgv_field_refs = set()
    lw010_field_refs = set()
    lk77_field_refs = set()
    lglz_field_refs = set()
    lk77_w_callers = []
    lk77_w_llky_callers = []
    ljgv_constructor_callers = []
    ljgv_constructor_writes = []
    lk77_w_summaries = []
    lw4y_z_callers = []
    lw4y_z_summary = None
    llky_all_constructor_writes = []
    llky_all_invoke_suspend_reads = []
    llky_all_constructor_callers = []
    llky_invoke_suspend_body = None
    lnro_method_summaries = []
    lnro_constructor_field_writes = []
    lnro_factory_field_reads = []
    lnro_factory_invokes = []
    lnro_constructor_callers = []
    candidate_method_traces = []
    player_source_calls = []
    lga4_factory_calls = []
    lgyi_method_summaries = []
    lgyi_player_invokes = []
    lgyi_t0_callers = []
    source_type_refs = set()
    source_api_field_refs = set()
    source_signature_method_defs = []
    source_api_calls = []
    source_api_call_counts = Counter()
    source_api_call_overflow = 0
    player_contract_calls = []
    player_contract_call_counts = Counter()
    player_contract_call_overflow = 0
    factory_contract_calls = []
    factory_contract_call_counts = Counter()
    factory_contract_call_overflow = 0
    lo4y_d_summary = None
    method_handle_callers = []
    reflection_candidates = []
    focused_method_traces = []
    focused_method_keys = set()
    focused_method_count = 0
    focused_method_overflow = 0
    focused_call_sites = []
    focused_call_site_count = 0
    focused_call_site_overflow = 0
    focused_constructor_field_writes = []
    focused_constructor_field_write_overflow = 0
    focused_array_writes = []
    focused_array_write_overflow = 0
    focused_primitive_field_writes = []
    focused_primitive_field_write_overflow = 0
    focused_branch_sites = []
    focused_raw_instruction_traces = []
    focused_switch_payloads = []
    focused_return_value_sites = []
    focused_constant_sites = []
    focused_item_field_writes = []
    focused_item_provenance_method_keys = set()
    wzi_defined_methods = []
    wzi_new_instance_sites = []
    wzi_field_reads = Counter()
    wzi_field_writes = Counter()
    wzi_typed_call_sites = Counter()
    wzi_method_refs = set()
    ljgv_method_refs = set()
    lw010_method_refs = set()
    ljgv_typed_call_sites = Counter()
    lw010_typed_call_sites = Counter()
    wzi_field_refs = set()
    class_wzi_fields = set()
    class_counts = Counter()
    method_handle_target_count = 0
    call_site_count = 0
    matching_handle_count = 0
    target_flags = None
    target_code = None
    target_dex = None
    all_method_definitions = 0

    # Resolve the target's dispatch kind before scanning callers in any DEX.
    for apk in split_paths:
        with zipfile.ZipFile(apk) as archive:
            for entry in archive.infolist():
                if not re.fullmatch(r"classes[0-9]*\.dex", entry.filename):
                    continue
                if entry.file_size > DEX_MAX:
                    raise DexError("DEX_SIZE_LIMIT")
                dex = Dex(archive.read(entry.filename))
                rel = relations(dex)
                overlap = set(relationships).intersection(rel)
                if overlap:
                    raise DexError("DUPLICATE_SIGNED_CLASS_DEFINITION")
                relationships.update(rel)
                for method_index, access_flags, code_off in _method_definitions_with_flags(dex):
                    triple = dex.method(method_index)
                    if triple == TARGET:
                        target_definitions.append((dex, access_flags, code_off))
                    if triple == LO4Y_D:
                        lo4y_d_definitions.append((dex, access_flags, code_off))
                    if triple == LW4Y_Z:
                        lw4y_z_definitions.append((dex, access_flags, code_off))
                    if triple[0] == LK77 and triple[1] == "w" and "Lkotlin/coroutines/Continuation;" in triple[2] and triple[2].endswith(")Ljava/lang/Object;"):
                        lk77_w_definitions.append((dex, triple, access_flags, code_off))
    if len(target_definitions) != 1:
        raise ValueError("LO4Y_C_TARGET_DEFINITION_NOT_UNIQUE")
    if len(lo4y_d_definitions) != 1:
        raise ValueError("LO4Y_D_WZI_PRODUCER_NOT_UNIQUE")
    target_dex, target_flags, target_code = target_definitions[0]
    lo4y_d_dex, lo4y_d_flags, lo4y_d_code = lo4y_d_definitions[0]

    q9j_implementors = sorted(_transitive_descendants(relationships, "Lq9j;"))
    lf5u_implementors = sorted(_transitive_descendants(relationships, "Lf5u;"))
    lezi_implementors = sorted(_transitive_descendants(relationships, "Lezi;"))
    ly6d_implementors = sorted(_transitive_descendants(relationships, "Ly6d;"))
    lh5v_implementors = sorted(_transitive_descendants(relationships, "Lh5v;"))
    lc0n_implementors = sorted(_transitive_descendants(relationships, "Lc0n;"))
    ls93_implementors = sorted(_transitive_descendants(relationships, "Ls93;"))
    lt9j_implementors = sorted(_transitive_descendants(relationships, LT9J))
    lv4q_implementors = sorted(_transitive_descendants(relationships, "Lv4q;"))
    ls4q_implementors = sorted(_transitive_descendants(relationships, "Ls4q;"))
    lfor_implementors = sorted(_transitive_descendants(relationships, "Lfor;"))
    focused_dynamic_owners = (
        set(q9j_implementors) | set(lf5u_implementors)
        | set(lezi_implementors) | set(ly6d_implementors)
        | set(lh5v_implementors) | set(lc0n_implementors) | set(ls93_implementors)
        | set(lt9j_implementors) | set(lv4q_implementors)
        | set(ls4q_implementors) | set(lfor_implementors)
    )
    focused_player_timeline_owners = (
        set(lh5v_implementors) | set(lc0n_implementors) | set(ls93_implementors)
    )
    if len(focused_dynamic_owners) > 1800:
        raise DexError("FOCUSED_FACTORY_PROVIDER_OWNER_LIMIT")

    for apk in split_paths:
        with zipfile.ZipFile(apk) as archive:
            for entry in archive.infolist():
                if not re.fullmatch(r"classes[0-9]*\.dex", entry.filename):
                    continue
                if entry.file_size > DEX_MAX:
                    raise DexError("DEX_SIZE_LIMIT")
                dex = Dex(archive.read(entry.filename))
                dex_count += 1

                method_handles = _method_handle_table(dex)
                call_sites = _call_site_handles(dex)
                call_site_count += len(call_sites)
                matching_handles = {
                    i for i, row in enumerate(method_handles)
                    if row["target"] == TARGET
                }
                matching_handle_count += len(matching_handles)
                method_handle_target_count += len(method_handles)

                # All method/field references with the exact Wzi type contract.
                for method_index in range(dex.method_count):
                    triple = dex.method(method_index)
                    if WZI in triple[2]:
                        wzi_method_refs.add(triple)
                    if LJGV in triple[2]:
                        ljgv_method_refs.add(triple)
                    if LW010 in triple[2]:
                        lw010_method_refs.add(triple)
                field_count, _ = dex.table(80, 8)
                for field_index in range(field_count):
                    owner, field_type = field_at(dex, field_index)
                    if owner == WZI:
                        wzi_field_refs.add((owner, field_type))
                    if field_type == WZI:
                        class_wzi_fields.add(owner)
                    if owner == LLKY:
                        llky_field_refs.add((field_index, field_type))
                    if owner == LJGV:
                        ljgv_field_refs.add((field_index, field_type))
                    if owner == LW010:
                        lw010_field_refs.add((field_index, field_type))
                    if owner == LK77:
                        lk77_field_refs.add((field_index, field_type))
                    if owner == LGLZ:
                        lglz_field_refs.add((field_index, field_type))
                    if owner in (LNRO, LE48, LGA4, LHA4, LE93, LM48, LT9J, LGYI, LV38):
                        source_type_refs.add((owner, field_type))
                    if owner in SOURCE_SIGNATURE_TYPES or field_type in SOURCE_SIGNATURE_TYPES:
                        source_api_field_refs.add((owner, field_type))

                for method_index, access_flags, code_off in _method_definitions_with_flags(dex):
                    all_method_definitions += 1
                    if all_method_definitions > MAX_METHOD_BODIES:
                        raise DexError("METHOD_BODY_LIMIT")
                    method = dex.method(method_index)
                    body = list(instructions(dex, code_off))
                    method_body_count += 1
                    if _focused_method_matches(method, focused_dynamic_owners):
                        focused_method_count += 1
                        focused_method_keys.add(method)
                        if len(focused_method_traces) < MAX_FOCUSED_METHODS:
                            focused_method_traces.append({
                                "method": _safe_profile(method),
                                "access_flags": _method_flag_profile(access_flags),
                                "instruction_count": len(body),
                                "body": _summarize_generic_method(
                                    dex, body, code_off, method, FOCUSED_TYPES
                                ),
                            })
                        else:
                            focused_method_overflow += 1
                        if (
                            method[0] in (
                                "Lkro;", "Lha4;", "Lhro;", "Lyzt;", "Lro7;", "Lal8;", "Lmro;",
                                "Ltmi;", "Lttt;", "Liaj;", "Lvqm;", "Lfxc;", "Lyto;", "Lawc;",
                                "Lai8;", "Lm98;", "Lkc6;", "Ly6d;", "Lzw6;", "Lwzi;", "Lezi;",
                                "Lg5v;", "Lh5v;", "Lgdj;", "Lqc5;", "Lnc5;", "Lvus;", "Lnzi;",
                                "Lnro;", "Lwxo;", "Laj8;", "Lkg8;", "Lyx6;", "Llc6;", "Lya4;",
                                "Lfy6;", "Lirs;", "Leef;", "Lwmi;"
                            )
                            or method[0] in focused_dynamic_owners
                            or method[0] in focused_player_timeline_owners
                        ) and method[1] == "<init>":
                            for field_ordinal, (field_pc, field_op, field_words) in enumerate(body):
                                if field_op != 0x5B:
                                    continue
                                field_owner, field_type = field_at(dex, field_words[1])
                                if field_owner != method[0]:
                                    continue
                                wanted_field = (
                                    field_type == LM48 and method[0] in ("Lkro;", "Lha4;", "Lhro;")
                                    or method[0] == "Lyzt;" and field_type in ("Lq9j;", "Lfxc;")
                                    or method[0] == "Lro7;" and field_type in ("Lyzt;", "Lfxc;")
                                    or method[0] in ("Lal8;", "Lmro;") and field_type in ("Le48;", "Lwzi;")
                                    or method[0] == "Ltmi;" and field_type in (LT9J, "Lv1j;", "Lud8;")
                                    or method[0] == "Lhro;" and field_type == "Lttt;"
                                    or method[0] == "Lttt;" and field_type == LM48
                                    or method[0] == "Liaj;" and field_type in (LT9J, "Lwmi;")
                                    or method[0] == "Lwmi;" and field_type == "Lumi;"
                                    or method[0] in lt9j_implementors and field_type == WZI
                                    or method[0] == "Lvqm;" and field_type in ("Lh5v;", "Lr9j;", "Liaj;", "Lexc;", LT9J, WZI)
                                    or method[0] == "Lfxc;" and field_type in ("Lh5v;", "Lvqm;", "Liaj;", "Lq9j;")
                                    or method[0] == "Lyto;" and field_type == "Lf5u;"
                                    or method[0] == "Lawc;" and field_type == "Lf5u;"
                                    or method[0] in focused_dynamic_owners and field_type in ("Lf5u;", "Lq9j;", "Ljava/lang/Object;")
                                    or method[0] == "Lal8;" and field_type in ("Lm98;", "Le48;", "Lzw6;")
                                    or method[0] in (
                                        "Lai8;", "Lm98;", "Lkc6;", "Ly6d;", "Lzw6;", "Lwzi;",
                                        "Lezi;", "Lg5v;", "Lh5v;", "Lgdj;", "Lqc5;", "Lnc5;",
                                        "Lvus;", "Lnzi;", "Lnro;", "Lwxo;", "Laj8;", "Lkg8;",
                                        "Lyx6;", "Llc6;", "Lya4;", "Lfy6;", "Lirs;", "Leef;"
                                    )
                                    or method[0] in focused_player_timeline_owners
                                )
                                if not wanted_field:
                                    continue
                                value_register = (field_words[0] >> 8) & 0xF
                                receiver_register = (field_words[0] >> 12) & 0xF
                                receiver_origin = _entry_parameter_for_register(
                                    dex, code_off, method, receiver_register
                                )
                                is_this = bool(
                                    receiver_origin
                                    and receiver_origin.get("kind") == "INSTANCE_RECEIVER"
                                )
                                row = {
                                    "method": _safe_profile(method),
                                    "field_slot_index": field_words[1],
                                    "field_identity_token": _field_identity_token(dex, field_words[1]),
                                    "field_owner": field_owner,
                                    "field_type": field_type,
                                    "ordinal": field_ordinal,
                                    "receiver_is_this": is_this,
                                    "value_origin": (
                                        _trace_register_origin(
                                            dex, body, method, code_off, field_ordinal, value_register
                                        )
                                        if is_this else [{"kind": "NON_THIS_RECEIVER"}]
                                    ),
                                }
                                if len(focused_constructor_field_writes) < MAX_FOCUSED_METHODS:
                                    focused_constructor_field_writes.append(row)
                                else:
                                    focused_constructor_field_write_overflow += 1
                    if method[0] == "Lkc6;" and method[1] == "<init>":
                        for field_ordinal, (field_pc, field_op, field_words) in enumerate(body):
                            if field_op not in (0x59, 0x5A, 0x5C, 0x5D, 0x5E, 0x5F):
                                continue
                            field_owner, field_type = field_at(dex, field_words[1])
                            if field_owner != "Lkc6;" or field_type != "I":
                                continue
                            value_register = (field_words[0] >> 8) & 0xF
                            receiver_register = (field_words[0] >> 12) & 0xF
                            receiver_origin = _entry_parameter_for_register(
                                dex, code_off, method, receiver_register
                            )
                            focused_primitive_field_writes.append({
                                "method": _safe_profile(method),
                                "field_identity_token": _field_identity_token(dex, field_words[1]),
                                "field_owner": field_owner,
                                "field_type": field_type,
                                "ordinal": field_ordinal,
                                "receiver_is_this": bool(
                                    receiver_origin and receiver_origin.get("kind") == "INSTANCE_RECEIVER"
                                ),
                                "value_origin": _trace_register_origin(
                                    dex, body, method, code_off, field_ordinal, value_register
                                ),
                            })
                    if any(token in method[2] for token in SOURCE_SIGNATURE_TYPES):
                        if len(source_signature_method_defs) < 1200:
                            source_signature_method_defs.append({
                                "method": _safe_profile(method),
                                "access_flags": _method_flag_profile(access_flags),
                            })
                    if method[0] == LLKY:
                        llky_defined_methods.append({
                            "method": _safe_profile(method),
                            "instruction_count": len(body),
                        })
                    if method[0] == LJGV:
                        ljgv_defined_methods.append({
                            "method": _safe_profile(method),
                            "instruction_count": len(body),
                        })
                    if method[0] == LK77:
                        lk77_defined_methods.append({
                            "method": _safe_profile(method),
                            "instruction_count": len(body),
                        })
                    if method[0] == LW010:
                        lw010_defined_methods.append({
                            "method": _safe_profile(method),
                            "instruction_count": len(body),
                        })
                    if method[0] == LGLZ:
                        lglz_defined_methods.append({
                            "method": _safe_profile(method),
                            "instruction_count": len(body),
                        })
                    if method == LW4Y_Z:
                        lw4y_z_summary = _summarize_generic_method(
                            dex, body, code_off, method, {LGLZ, LJGV, LW010, WZI}
                        )
                    if method[0] == LNRO:
                        lnro_method_summaries.append(_summarize_generic_method(
                            dex, body, code_off, method,
                            {LNRO, LE48, LGA4, LHA4, MEDIA3_MEDIA_SOURCE, MEDIA3_DATA_SOURCE, EXO2_MEDIA_SOURCE, EXO2_DATA_SOURCE}
                        ))
                        for ordinal, (pc, op, words) in enumerate(body):
                            if op == 0x5B:
                                owner, field_type = field_at(dex, words[1])
                                if owner == LNRO and field_type == LE48 and method[1] == "<init>":
                                    value_register = (words[0] >> 8) & 0xF
                                    receiver_register = (words[0] >> 12) & 0xF
                                    receiver_origin = _entry_parameter_for_register(dex, code_off, method, receiver_register)
                                    is_this = bool(receiver_origin and receiver_origin.get("kind") == "INSTANCE_RECEIVER")
                                    lnro_constructor_field_writes.append({
                                        "method": _safe_profile(method),
                                        "field_slot_index": words[1],
                                        "field_identity_token": _field_identity_token(dex, words[1]),
                                        "field_type": field_type,
                                        "ordinal": ordinal,
                                        "receiver_is_this": is_this,
                                        "value_origin": _trace_register_origin(dex, body, method, code_off, ordinal, value_register) if is_this else [{"kind":"NON_THIS_RECEIVER"}],
                                    })
                            elif op == 0x54:
                                owner, field_type = field_at(dex, words[1])
                                if owner == LNRO and field_type == LE48:
                                    receiver_register = (words[0] >> 12) & 0xF
                                    lnro_factory_field_reads.append({
                                        "method": _safe_profile(method),
                                        "field_slot_index": words[1],
                                        "field_identity_token": _field_identity_token(dex, words[1]),
                                        "field_type": field_type,
                                        "ordinal": ordinal,
                                        "receiver_origin": _trace_register_origin(dex, body, method, code_off, ordinal, receiver_register),
                                    })
                    if (method[0], method[1]) in {
                        ("Lal8;", "c"), ("Lmro;", "c"),
                        ("Lo4y;", "a"), ("Lo4y;", "b"), ("Lo4y;", "c"),
                    }:
                        candidate_method_traces.append(_summarize_generic_method(
                            dex, body, code_off, method,
                            {LNRO, LE48, LGA4, LHA4, MEDIA3_MEDIA_SOURCE, MEDIA3_DATA_SOURCE, EXO2_MEDIA_SOURCE, EXO2_DATA_SOURCE, WZI, LJGV, LW010}
                        ))
                    if method[0] == LGA4:
                        if method[1] in ("a", "b", "c", "d"):
                            candidate_method_traces.append(_summarize_generic_method(
                                dex, body, code_off, method,
                                {LNRO, LE48, LGA4, LHA4, MEDIA3_MEDIA_SOURCE, MEDIA3_DATA_SOURCE, EXO2_MEDIA_SOURCE, EXO2_DATA_SOURCE}
                            ))
                    if method[0] == LGYI:
                        lgyi_method_summaries.append(_summarize_generic_method(
                            dex, body, code_off, method,
                            {LNRO, LE48, LGA4, LHA4, LE93, LM48, LT9J, MEDIA3_MEDIA_SOURCE, MEDIA3_DATA_SOURCE, EXO2_MEDIA_SOURCE, EXO2_DATA_SOURCE}
                        ))
                    if method[0] == LHA4:
                        if method[1] in ("<init>", "read", "open", "close", "d", "f"):
                            candidate_method_traces.append(_summarize_generic_method(
                                dex, body, code_off, method,
                                {LNRO, LE48, LGA4, LHA4, MEDIA3_MEDIA_SOURCE, MEDIA3_DATA_SOURCE, EXO2_MEDIA_SOURCE, EXO2_DATA_SOURCE}
                            ))

                    if method[0] == LLKY and method[1] == "invokeSuspend":
                        llky_invoke_suspend_body = _summarize_generic_method(
                            dex, body, code_off, method, {LGLZ, LJGV, LW010, WZI}
                        )
                    if method == LO4Y_D:
                        lo4y_d_summary = _summarize_lo4y_d(dex, body, code_off, method)
                    if method[0] == LK77 and method[1] == "w" and "Lkotlin/coroutines/Continuation;" in method[2]:
                        lk77_w_summaries.append(_summarize_generic_method(
                            dex, body, code_off, method, {LJGV, LW010, WZI}
                        ))
                    if method[0] == WZI:
                        reads, writes = _field_access_summary(dex, body)
                        wzi_field_reads.update(reads)
                        wzi_field_writes.update(writes)
                        wzi_defined_methods.append({
                            "method": _safe_profile(method),
                            "instruction_count": len(body),
                            "field_read_count": sum(reads.values()),
                            "field_write_count": sum(writes.values()),
                            "continuation_signature": "Lkotlin/coroutines/Continuation;" in method[2],
                        })

                    if (method[0], method[1]) in {
                        ("Lxkw;", "Q"), ("Lm98;", "i"), ("Lal8;", "c"),
                        ("Lwmi;", "<init>"), ("Loxc;", "j"), ("Loxc;", "v"),
                        ("Loxc;", "y0"), ("Loxc;", "N")
                    }:
                        focused_raw_instruction_traces.append({
                            "method": _safe_profile(method),
                            "instruction_count": len(body),
                            "instructions": [
                                {"ordinal": instruction_ordinal, "pc": instruction_pc,
                                 "opcode": instruction_op, "words": instruction_words}
                                for instruction_ordinal, (instruction_pc, instruction_op, instruction_words)
                                in enumerate(body)
                            ],
                        })

                    for ordinal, (pc, op, words) in enumerate(body):
                        if (
                            (
                                method[0] in ("Lal8;", "Lgdj;", "Lfj6;")
                                and method[1] in ("c", "<init>", "D", "y", "w", "E")
                            )
                            or (method[0] == "Lavn;" and method[1] in ("<init>", "m"))
                        ) and op == 0x4D:
                            value_register = (words[0] >> 8) & 0xFF
                            array_register = words[1] & 0xFF
                            index_register = (words[1] >> 8) & 0xFF
                            array_row = {
                                "method": _safe_profile(method),
                                "ordinal": ordinal,
                                "value_register": value_register,
                                "array_register": array_register,
                                "index_register": index_register,
                                "value_origin": _trace_register_origin(
                                    dex, body, method, code_off, ordinal, value_register
                                ),
                                "array_origin": _trace_register_origin(
                                    dex, body, method, code_off, ordinal, array_register
                                ),
                                "index_origin": _trace_register_origin(
                                    dex, body, method, code_off, ordinal, index_register
                                ),
                            }
                            if len(focused_array_writes) < 1200:
                                focused_array_writes.append(array_row)
                            else:
                                focused_array_write_overflow += 1
                        if method[0] in ("Lxkw;", "Lm98;", "Lal8;", "Lai8;", "Lgdj;", "Lwmi;") and op in (0x1A, 0x1B):
                            string_index = words[1] if op == 0x1A else (words[1] | (words[2] << 16))
                            focused_constant_sites.append({
                                "method": _safe_profile(method),
                                "ordinal": ordinal,
                                "pc": pc,
                                "kind": "CONST_STRING",
                                "register": (words[0] >> 8) & 0xFF,
                                "value": dex.string(string_index),
                            })
                        if method[0] in ("Lxkw;", "Lm98;", "Lal8;", "Lgdj;", "Lwmi;") and op == 0x1C:
                            focused_constant_sites.append({
                                "method": _safe_profile(method),
                                "ordinal": ordinal,
                                "pc": pc,
                                "kind": "CONST_CLASS",
                                "register": (words[0] >> 8) & 0xFF,
                                "type": dex.descriptor(words[1]),
                            })
                        if method[0] in ("Lxkw;", "Lm98;", "Lkc6;", "Lgdj;", "Lai8;", "Lal8;", "Lwmi;") and op in (0x12, 0x13, 0x14, 0x15):
                            if op == 0x12:
                                literal = (words[0] >> 12) & 0xF
                                value = (literal ^ 0x8) - 0x8
                                register = (words[0] >> 8) & 0xF
                            elif op == 0x13:
                                literal = words[1] & 0xFFFF
                                value = (literal ^ 0x8000) - 0x8000
                                register = (words[0] >> 8) & 0xFF
                            elif op == 0x14:
                                literal = (words[1] | (words[2] << 16)) & 0xFFFFFFFF
                                value = (literal ^ 0x80000000) - 0x80000000
                                register = (words[0] >> 8) & 0xFF
                            else:
                                literal = words[1] & 0xFFFF
                                value = ((literal ^ 0x8000) - 0x8000) << 16
                                register = (words[0] >> 8) & 0xFF
                            focused_constant_sites.append({
                                "method": _safe_profile(method),
                                "ordinal": ordinal,
                                "kind": "CONST_INT",
                                "register": register,
                                "value": value,
                            })
                        if method[0] in ("Lxkw;", "Lkc6;", "Lgdj;", "Lfj6;") and op == 0x0F:
                            register = words[0] & 0xFF
                            focused_return_value_sites.append({
                                "method": _safe_profile(method),
                                "ordinal": ordinal,
                                "register": register,
                                "origin": _trace_register_origin(
                                    dex, body, method, code_off, ordinal, register
                                ),
                            })
                        if method[0] in ("Lkc6;", "Lxkw;", "Lm98;", "Lal8;", "Lgdj;") and op in (0x2B, 0x2C):
                            raw_offset = (words[1] | (words[2] << 16)) & 0xFFFFFFFF
                            payload_offset = (raw_offset ^ 0x80000000) - 0x80000000
                            payload_pc = pc + payload_offset
                            insns_offset = code_off + 16
                            payload_byte_offset = insns_offset + payload_pc * 2
                            payload_ident = dex.u16(payload_byte_offset)
                            payload_size = dex.u16(payload_byte_offset + 2)
                            if payload_ident == 0x0100:
                                first_key_raw = dex.u32(payload_byte_offset + 4)
                                first_key = (first_key_raw ^ 0x80000000) - 0x80000000
                                targets = []
                                for payload_index in range(payload_size):
                                    target_raw = dex.u32(payload_byte_offset + 8 + payload_index * 4)
                                    target_offset = (target_raw ^ 0x80000000) - 0x80000000
                                    targets.append({
                                        "key": first_key + payload_index,
                                        "target_pc": pc + target_offset,
                                    })
                                focused_switch_payloads.append({
                                    "method": _safe_profile(method),
                                    "branch_ordinal": ordinal,
                                    "branch_pc": pc,
                                    "payload_pc": payload_pc,
                                    "payload_kind": "PACKED_SWITCH",
                                    "first_key": first_key,
                                    "size": payload_size,
                                    "targets": targets,
                                })
                            elif payload_ident == 0x0200:
                                keys = []
                                targets = []
                                for payload_index in range(payload_size):
                                    key_raw = dex.u32(payload_byte_offset + 4 + payload_index * 4)
                                    keys.append((key_raw ^ 0x80000000) - 0x80000000)
                                target_start = payload_byte_offset + 4 + payload_size * 4
                                for payload_index in range(payload_size):
                                    target_raw = dex.u32(target_start + payload_index * 4)
                                    target_offset = (target_raw ^ 0x80000000) - 0x80000000
                                    targets.append(pc + target_offset)
                                focused_switch_payloads.append({
                                    "method": _safe_profile(method),
                                    "branch_ordinal": ordinal,
                                    "branch_pc": pc,
                                    "payload_pc": payload_pc,
                                    "payload_kind": "SPARSE_SWITCH",
                                    "keys": keys,
                                    "targets": targets,
                                })
                        if method[0] in ("Lkc6;", "Lgdj;", "Lm98;", "Lxkw;", "Lfj6;", "Lal8;", "Lqc5;", "Lnc5;", "Lwmi;", "Lavn;", "Loxc;") and op in range(0x28, 0x3E):
                            branch_registers = []
                            branch_target, branch_offset = _branch_target_pc(pc, op, words)
                            if op in range(0x32, 0x38):
                                branch_registers = [
                                    (words[0] >> 8) & 0xF,
                                    (words[0] >> 12) & 0xF,
                                ]
                            elif op in (0x2B, 0x2C):
                                branch_registers = [(words[0] >> 8) & 0xFF]
                            elif op in range(0x38, 0x3E):
                                branch_registers = [(words[0] >> 8) & 0xFF]
                            focused_branch_sites.append({
                                "method": _safe_profile(method),
                                "ordinal": ordinal,
                                "pc": pc,
                                "opcode": op,
                                "branch_registers": branch_registers,
                                "branch_register_origins": [
                                    _trace_register_origin(
                                        dex, body, method, code_off, ordinal, register
                                    )
                                    for register in branch_registers
                                ],
                                "branch_target_pc": branch_target,
                                "branch_offset": branch_offset,
                                "switch_payload_pc": (
                                    pc + (
                                        ((words[1] | (words[2] << 16)) & 0xFFFFFFFF)
                                        if op in (0x2B, 0x2C) and len(words) >= 3 else 0
                                    )
                                ) if op in (0x2B, 0x2C) else None,
                            })
                        if op in INVOKES:
                            callee = dex.method(words[1])
                            if (
                                _focused_call_matches(callee, focused_dynamic_owners)
                                or method[0] in focused_dynamic_owners
                                or method[0] in (
                                    "Lawc;", "Lai8;", "Lm98;", "Lal8;", "Lxkw;", "Lkc6;",
                                    "Ly6d;", "Lzw6;", "Lwzi;", "Lezi;", "Lg5v;", "Lh5v;",
                                    "Lgdj;", "Lqc5;", "Lnc5;", "Lvus;", "Lnzi;", "Lt9j;",
                                    "Lnro;", "Lwxo;", "Laj8;", "Lkg8;", "Lyx6;", "Llc6;",
                                    "Lya4;", "Lfy6;", "Lirs;", "Lc0n;", "Ls93;",
                                    "Lwmi;", "Lwgz;", "Lumi;", "Lvmi;", "Lmyd;", "Lmc5;",
                                    "Liaj;", "Lexc;", "Lavn;", "Loxc;", "Lujz;", "Lw1j;",
                                    "Lb4v;", "Ledj;"
                                )
                            ):
                                focused_call_site_count += 1
                                if len(focused_call_sites) < MAX_FOCUSED_CALLS:
                                    focused_call_sites.append(_focused_callsite_row(
                                        dex, body, method, code_off, ordinal, op, words, callee
                                    ))
                                else:
                                    focused_call_site_overflow += 1
                                is_item_flow_call = (
                                    callee[1] == "M0" and callee[2] == "()Lwzi;"
                                    or callee[1] in ("U", "y") and "Lwzi;" in callee[2]
                                )
                                if is_item_flow_call:
                                    if method not in focused_method_keys:
                                        focused_method_count += 1
                                        focused_method_keys.add(method)
                                        if len(focused_method_traces) < MAX_FOCUSED_METHODS:
                                            focused_method_traces.append({
                                                "method": _safe_profile(method),
                                                "access_flags": _method_flag_profile(access_flags),
                                                "instruction_count": len(body),
                                                "body": _summarize_generic_method(
                                                    dex, body, code_off, method, FOCUSED_TYPES
                                                ),
                                            })
                                        else:
                                            focused_method_overflow += 1
                                    if method not in focused_item_provenance_method_keys:
                                        focused_item_provenance_method_keys.add(method)
                                        for field_ordinal, (field_pc, field_op, field_words) in enumerate(body):
                                            if field_op != 0x5B:
                                                continue
                                            field_owner, field_type = field_at(dex, field_words[1])
                                            if field_type not in (WZI, "Ljava/lang/Object;"):
                                                continue
                                            value_register = (field_words[0] >> 8) & 0xF
                                            receiver_register = (field_words[0] >> 12) & 0xF
                                            focused_item_field_writes.append({
                                                "method": _safe_profile(method),
                                                "field_identity_token": _field_identity_token(dex, field_words[1]),
                                                "field_owner": field_owner,
                                                "field_type": field_type,
                                                "ordinal": field_ordinal,
                                                "receiver_origin": _trace_register_origin(
                                                    dex, body, method, code_off, field_ordinal, receiver_register
                                                ),
                                                "value_origin": _trace_register_origin(
                                                    dex, body, method, code_off, field_ordinal, value_register
                                                ),
                                            })
                            proto_has_player_source_type = any(
                                token in callee[2] for token in (LT9J, WZI, LM48, LE48)
                            )
                            if callee[0] in (LC0N, MEDIA3_EXOPLAYER, LT9J, LE48) or proto_has_player_source_type:
                                player_contract_call_counts[(callee[0], callee[1], callee[2])] += 1
                                if len(player_contract_calls) < MAX_PLAYER_CONTRACT_CALLS:
                                    registers = invoke_registers(op, words)
                                    params = _unbounded_param_types(callee[2])
                                    word = 0 if op in (0x71, 0x77) else 1
                                    args = []
                                    for parameter_index, descriptor in enumerate(params):
                                        register = registers[word] if len(registers) > word else None
                                        args.append({
                                            "parameter_index": parameter_index,
                                            "type": descriptor,
                                            "register": register,
                                            "origin": (
                                                _trace_register_origin(dex, body, method, code_off, ordinal, register)
                                                if register is not None else [{"kind": "CALLSITE_REGISTER_MISSING"}]
                                            ),
                                        })
                                        word += 2 if descriptor in ("J", "D") else 1
                                    receiver_register = (
                                        registers[0] if op not in (0x71, 0x77) and registers else None
                                    )
                                    player_contract_calls.append({
                                        "caller": _safe_profile(method),
                                        "callee": _safe_profile(callee),
                                        "callee_signature": list(callee),
                                        "invoke_kind": _opcode_kind(op),
                                        "invoke_ordinal": ordinal,
                                        "receiver_origin": (
                                            _trace_register_origin(dex, body, method, code_off, ordinal, receiver_register)
                                            if receiver_register is not None else [{"kind": "STATIC_OR_MISSING_RECEIVER"}]
                                        ),
                                        "arguments": args,
                                    })
                                else:
                                    player_contract_call_overflow += 1
                            if callee[0] == LE48 or (
                                callee[1] == "a" and callee[2] == "()Lm48;"
                            ):
                                factory_contract_call_counts[(callee[0], callee[1], callee[2])] += 1
                                if len(factory_contract_calls) < MAX_FACTORY_CONTRACT_CALLS:
                                    registers = invoke_registers(op, words)
                                    params = _unbounded_param_types(callee[2])
                                    word = 0 if op in (0x71, 0x77) else 1
                                    args = []
                                    for parameter_index, descriptor in enumerate(params):
                                        register = registers[word] if len(registers) > word else None
                                        args.append({
                                            "parameter_index": parameter_index,
                                            "type": descriptor,
                                            "register": register,
                                            "origin": (
                                                _trace_register_origin(dex, body, method, code_off, ordinal, register)
                                                if register is not None else [{"kind": "CALLSITE_REGISTER_MISSING"}]
                                            ),
                                        })
                                        word += 2 if descriptor in ("J", "D") else 1
                                    receiver_register = (
                                        registers[0] if op not in (0x71, 0x77) and registers else None
                                    )
                                    factory_contract_calls.append({
                                        "caller": _safe_profile(method),
                                        "callee": _safe_profile(callee),
                                        "callee_signature": list(callee),
                                        "invoke_kind": _opcode_kind(op),
                                        "invoke_ordinal": ordinal,
                                        "receiver_origin": (
                                            _trace_register_origin(dex, body, method, code_off, ordinal, receiver_register)
                                            if receiver_register is not None else [{"kind": "STATIC_OR_MISSING_RECEIVER"}]
                                        ),
                                        "arguments": args,
                                    })
                                else:
                                    factory_contract_call_overflow += 1
                            if callee[1] in MEDIA_API_METHODS and (
                                callee[0] in MEDIA_API_OWNERS
                                or callee[0].startswith(("Landroidx/media3/", "Lcom/google/android/exoplayer2/"))
                            ):
                                source_api_call_counts[(callee[0], callee[1], callee[2])] += 1
                                if len(source_api_calls) < MAX_SOURCE_API_CALLS:
                                    registers = invoke_registers(op, words)
                                    params = _unbounded_param_types(callee[2])
                                    word = 0 if op in (0x71, 0x77) else 1
                                    args = []
                                    for parameter_index, descriptor in enumerate(params):
                                        register = registers[word] if len(registers) > word else None
                                        args.append({
                                            "parameter_index": parameter_index,
                                            "type": descriptor,
                                            "register": register,
                                            "origin": (
                                                _trace_register_origin(dex, body, method, code_off, ordinal, register)
                                                if register is not None else [{"kind": "CALLSITE_REGISTER_MISSING"}]
                                            ),
                                        })
                                        word += 2 if descriptor in ("J", "D") else 1
                                    receiver_register = (
                                        registers[0] if op not in (0x71, 0x77) and registers else None
                                    )
                                    source_api_calls.append({
                                        "caller": _safe_profile(method),
                                        "callee": _safe_profile(callee),
                                        "invoke_kind": _opcode_kind(op),
                                        "invoke_ordinal": ordinal,
                                        "receiver_origin": (
                                            _trace_register_origin(dex, body, method, code_off, ordinal, receiver_register)
                                            if receiver_register is not None else [{"kind": "STATIC_OR_MISSING_RECEIVER"}]
                                        ),
                                        "arguments": args,
                                    })
                                else:
                                    source_api_call_overflow += 1
                            if method[0] == LGYI:
                                if callee[1] in ("setMediaSource", "setMediaItem", "setMediaItems", "setMediaSources", "setPlaylist", "prepare"):
                                    registers = invoke_registers(op, words)
                                    params = _unbounded_param_types(callee[2])
                                    word = 0 if op in (0x71,0x77) else 1
                                    args = []
                                    for parameter_index, descriptor in enumerate(params):
                                        register = registers[word] if len(registers) > word else None
                                        args.append({
                                            "parameter_index": parameter_index,
                                            "type": descriptor,
                                            "register": register,
                                            "origin": _trace_register_origin(dex, body, method, code_off, ordinal, register) if register is not None else [{"kind":"CALLSITE_REGISTER_MISSING"}],
                                        })
                                        word += 2 if descriptor in ("J","D") else 1
                                    lgyi_player_invokes.append({
                                        "caller": _safe_profile(method),
                                        "callee": _safe_profile(callee),
                                        "callee_signature": list(callee),
                                        "invoke_ordinal": ordinal,
                                        "arguments": args,
                                    })
                            if callee[0] == LGYI and callee[1] == "T0":
                                registers = invoke_registers(op, words)
                                params = _unbounded_param_types(callee[2])
                                word = 0 if op in (0x71,0x77) else 1
                                args = []
                                for parameter_index, descriptor in enumerate(params):
                                    register = registers[word] if len(registers) > word else None
                                    args.append({
                                        "parameter_index": parameter_index,
                                        "type": descriptor,
                                        "register": register,
                                        "origin": _trace_register_origin(dex, body, method, code_off, ordinal, register) if register is not None else [{"kind":"CALLSITE_REGISTER_MISSING"}],
                                    })
                                    word += 2 if descriptor in ("J","D") else 1
                                lgyi_t0_callers.append({
                                    "caller": _safe_profile(method),
                                    "invoke_ordinal": ordinal,
                                    "invoke_kind": _opcode_kind(op),
                                    "arguments": args,
                                })

                            if method[0] == LGA4 and (callee[0] in (LE48, LHA4) or callee[1] == "<init>"):
                                registers = invoke_registers(op, words)
                                receiver_register = registers[0] if registers else None
                                params = _unbounded_param_types(callee[2])
                                word = 1
                                args = []
                                for parameter_index, descriptor in enumerate(params):
                                    register = registers[word] if len(registers) > word else None
                                    args.append({
                                        "parameter_index": parameter_index,
                                        "type": descriptor,
                                        "register": register,
                                        "origin": _trace_register_origin(dex, body, method, code_off, ordinal, register) if register is not None else [{"kind":"CALLSITE_REGISTER_MISSING"}],
                                    })
                                    word += 2 if descriptor in ("J","D") else 1
                                lga4_factory_calls.append({
                                    "caller": _safe_profile(method),
                                    "callee": _safe_profile(callee),
                                    "invoke_ordinal": ordinal,
                                    "invoke_kind": _opcode_kind(op),
                                    "receiver_register": receiver_register,
                                    "receiver_origin": _trace_register_origin(dex, body, method, code_off, ordinal, receiver_register) if receiver_register is not None else [{"kind":"RECEIVER_MISSING"}],
                                    "arguments": args,
                                })
                            if method[0] == LNRO and callee[0] in (LE48, LGA4):
                                registers = invoke_registers(op, words)
                                receiver_register = registers[0] if registers else None
                                params = _unbounded_param_types(callee[2])
                                word = 1
                                args = []
                                for parameter_index, descriptor in enumerate(params):
                                    register = registers[word] if len(registers) > word else None
                                    args.append({
                                        "parameter_index": parameter_index,
                                        "type": descriptor,
                                        "register": register,
                                        "origin": _trace_register_origin(dex, body, method, code_off, ordinal, register) if register is not None else [{"kind":"CALLSITE_REGISTER_MISSING"}],
                                    })
                                    word += 2 if descriptor in ("J","D") else 1
                                lnro_factory_invokes.append({
                                    "caller": _safe_profile(method),
                                    "callee": _safe_profile(callee),
                                    "invoke_ordinal": ordinal,
                                    "invoke_kind": _opcode_kind(op),
                                    "receiver_register": receiver_register,
                                    "receiver_origin": _trace_register_origin(dex, body, method, code_off, ordinal, receiver_register) if receiver_register is not None else [{"kind":"RECEIVER_MISSING"}],
                                    "arguments": args,
                                })
                            if callee[0] == LNRO and callee[1] == "<init>":
                                registers = invoke_registers(op, words)
                                params = _unbounded_param_types(callee[2])
                                word = 1
                                args = []
                                for parameter_index, descriptor in enumerate(params):
                                    register = registers[word] if len(registers) > word else None
                                    args.append({
                                        "parameter_index": parameter_index,
                                        "type": descriptor,
                                        "register": register,
                                        "origin": _trace_register_origin(dex, body, method, code_off, ordinal, register) if register is not None else [{"kind":"CALLSITE_REGISTER_MISSING"}],
                                    })
                                    word += 2 if descriptor in ("J","D") else 1
                                lnro_constructor_callers.append({
                                    "caller": _safe_profile(method),
                                    "invoke_ordinal": ordinal,
                                    "invoke_kind": _opcode_kind(op),
                                    "arguments": args,
                                })
                            if callee[1] in ("setMediaSource", "setMediaItem", "setMediaItems", "setMediaSources", "setPlaylist", "prepare") or (callee[0] in (MEDIA3_MEDIA_SOURCE, EXO2_MEDIA_SOURCE) and callee[1] in ("prepareSource", "createPeriod")):
                                registers = invoke_registers(op, words)
                                params = _unbounded_param_types(callee[2])
                                word = 0 if op in (0x71,0x77) else 1
                                args = []
                                for parameter_index, descriptor in enumerate(params):
                                    register = registers[word] if len(registers) > word else None
                                    args.append({
                                        "parameter_index": parameter_index,
                                        "type": descriptor,
                                        "register": register,
                                        "origin": _trace_register_origin(dex, body, method, code_off, ordinal, register) if register is not None else [{"kind":"CALLSITE_REGISTER_MISSING"}],
                                    })
                                    word += 2 if descriptor in ("J","D") else 1
                                player_source_calls.append({
                                    "caller": _safe_profile(method),
                                    "callee": _safe_profile(callee),
                                    "callee_signature": list(callee),
                                    "invoke_kind": _opcode_kind(op),
                                    "invoke_ordinal": ordinal,
                                    "arguments": args,
                                })

                            if callee == LW4Y_Z:
                                registers = invoke_registers(op, words)
                                lw4y_z_static = bool(next((flags for d, flags, co in lw4y_z_definitions), 0) & 0x8)
                                uri_word = 0 if lw4y_z_static else 1
                                uri_register = registers[uri_word] if len(registers) > uri_word else None
                                lw4y_z_callers.append({
                                    "caller": _safe_profile(method),
                                    "invoke_kind": _opcode_kind(op),
                                    "invoke_ordinal": ordinal,
                                    "uri_argument_register": uri_register,
                                    "uri_argument_origin": (
                                        _trace_register_origin(dex, body, method, code_off, ordinal, uri_register)
                                        if uri_register is not None else [{"kind": "CALLSITE_REGISTER_MISSING"}]
                                    ),
                                })
                            if callee[0] == LK77 and callee[1] == "w" and "Lkotlin/coroutines/Continuation;" in callee[2]:
                                registers = invoke_registers(op, words)
                                params = _unbounded_param_types(callee[2])
                                is_static = bool(next((flags for d, triple, flags, co in lk77_w_definitions if triple == callee), 0) & 0x8)
                                word = 0 if is_static else 1
                                arguments = []
                                for parameter_index, descriptor in enumerate(params):
                                    register = registers[word] if len(registers) > word else None
                                    arguments.append({
                                        "parameter_index": parameter_index,
                                        "type": descriptor,
                                        "register": register,
                                        "origin": (
                                            _trace_register_origin(dex, body, method, code_off, ordinal, register)
                                            if register is not None else [{"kind": "CALLSITE_REGISTER_MISSING"}]
                                        ),
                                    })
                                    word += 2 if descriptor in ("J", "D") else 1
                                caller_row = {
                                    "caller": _safe_profile(method),
                                    "callee": _safe_profile(callee),
                                    "invoke_kind": _opcode_kind(op),
                                    "invoke_ordinal": ordinal,
                                    "arguments": arguments,
                                    "coroutine_or_continuation_path": _is_coroutine_or_callback(method, relationships)[0],
                                }
                                lk77_w_callers.append(caller_row)
                                if method[0] == LLKY and method[1] == "invokeSuspend":
                                    lk77_w_llky_callers.append(caller_row)
                            if callee[0] == LLKY and callee[1] == "<init>":
                                registers = invoke_registers(op, words)
                                params = _unbounded_param_types(callee[2])
                                word = 1
                                arguments = []
                                for parameter_index, descriptor in enumerate(params):
                                    register = registers[word] if len(registers) > word else None
                                    arguments.append({
                                        "parameter_index": parameter_index,
                                        "type": descriptor,
                                        "register": register,
                                        "origin": (
                                            _trace_register_origin(dex, body, method, code_off, ordinal, register)
                                            if register is not None else [{"kind": "CALLSITE_REGISTER_MISSING"}]
                                        ),
                                    })
                                    word += 2 if descriptor in ("J", "D") else 1
                                llky_all_constructor_callers.append({
                                    "caller": _safe_profile(method),
                                    "constructor": _safe_profile(callee),
                                    "invoke_kind": _opcode_kind(op),
                                    "invoke_ordinal": ordinal,
                                    "arguments": arguments,
                                })

                            if callee[0] == LJGV and callee[1] == "<init>":
                                registers = invoke_registers(op, words)
                                params = _unbounded_param_types(callee[2])
                                word = 1  # Ljgv constructor receiver
                                for parameter_index, descriptor in enumerate(params):
                                    if descriptor == LW010:
                                        register = registers[word] if len(registers) > word else None
                                        ljgv_constructor_callers.append({
                                            "caller": _safe_profile(method),
                                            "constructor": _safe_profile(callee),
                                            "invoke_kind": _opcode_kind(op),
                                            "invoke_ordinal": ordinal,
                                            "lw010_parameter_index": parameter_index,
                                            "lw010_argument_register": register,
                                            "lw010_argument_origin": (
                                                _trace_register_origin(dex, body, method, code_off, ordinal, register)
                                                if register is not None else [{"kind": "CALLSITE_REGISTER_MISSING"}]
                                            ),
                                        })
                                    word += 2 if descriptor in ("J", "D") else 1

                            if callee == LO4Y_D:
                                registers = invoke_registers(op, words)
                                ljgv_word = 0 if bool(lo4y_d_flags & 0x8) else 1
                                ljgv_register = registers[ljgv_word] if len(registers) > ljgv_word else None
                                continuation, callback = _is_coroutine_or_callback(method, relationships)
                                lo4y_d_callers.append({
                                    "caller": _safe_profile(method),
                                    "invoke_kind": _opcode_kind(op),
                                    "invoke_ordinal": ordinal,
                                    "ljgv_argument_word": ljgv_word,
                                    "ljgv_argument_register": ljgv_register,
                                    "ljgv_argument_origins": (
                                        _trace_register_origin(dex, body, method, code_off, ordinal, ljgv_register)
                                        if ljgv_register is not None else [{"kind": "CALLSITE_REGISTER_MISSING"}]
                                    ),
                                    "coroutine_or_continuation_path": continuation,
                                    "actual_runtime_invocation_proven": False,
                                })
                            if callee[0] == LLKY and callee[1] == "<init>":
                                registers = invoke_registers(op, words)
                                params = _unbounded_param_types(callee[2])
                                word = 1  # Llky constructor receiver
                                captured = []
                                for parameter_index, descriptor in enumerate(params):
                                    if descriptor == LJGV:
                                        register = registers[word] if len(registers) > word else None
                                        captured.append({
                                            "parameter_index": parameter_index,
                                            "register": register,
                                            "origin": (
                                                _trace_register_origin(dex, body, method, code_off, ordinal, register)
                                                if register is not None else [{"kind": "CALLSITE_REGISTER_MISSING"}]
                                            ),
                                        })
                                    word += 2 if descriptor in ("J", "D") else 1
                                if captured:
                                    llky_constructor_callers.append({
                                        "caller": _safe_profile(method),
                                        "constructor": _safe_profile(callee),
                                        "invoke_kind": _opcode_kind(op),
                                        "invoke_ordinal": ordinal,
                                        "ljgv_constructor_arguments": captured,
                                    })
                            if callee == TARGET:
                                args, _ = parse_types(TARGET[2])
                                is_static_target = bool(target_flags & 0x8) if target_flags is not None else True
                                wzi_word = 2 + (0 if is_static_target else 1)
                                registers = invoke_registers(op, words)
                                wzi_register = registers[wzi_word] if len(registers) > wzi_word else None
                                continuation, callback = _is_coroutine_or_callback(method, relationships)
                                origin = (
                                    _trace_register_origin(dex, body, method, code_off, ordinal, wzi_register)
                                    if wzi_register is not None else [{"kind": "CALLSITE_REGISTER_MISSING"}]
                                )
                                direct_callers.append({
                                    "caller": _safe_profile(method),
                                    "invoke_kind": _opcode_kind(op),
                                    "invoke_ordinal": ordinal,
                                    "target_is_static": is_static_target,
                                    "wzi_argument_word": wzi_word,
                                    "wzi_argument_register": wzi_register,
                                    "wzi_argument_origins": origin,
                                    "coroutine_or_continuation_path": continuation,
                                    "callback_lambda_shape": callback,
                                    "actual_runtime_invocation_proven": False,
                                })
                            if WZI in callee[2]:
                                wzi_typed_call_sites[(callee[0], callee[1], callee[2])] += 1
                            if LJGV in callee[2]:
                                ljgv_typed_call_sites[(callee[0], callee[1], callee[2])] += 1
                            if LW010 in callee[2]:
                                lw010_typed_call_sites[(callee[0], callee[1], callee[2])] += 1
                        elif op == 0x22 and dex.descriptor(words[1]) == WZI:
                            wzi_new_instance_sites.append({
                                "caller": _safe_profile(method),
                                "ordinal": ordinal,
                                "constructor_call_expected": True,
                            })
                        elif op in (0xFC, 0xFD):
                            pass

                    if method[0] == LLKY and method[1] == "<init>":
                        for ordinal, (pc, op, words) in enumerate(body):
                            if op == 0x5B:
                                owner, field_type = field_at(dex, words[1])
                                if owner == LLKY:
                                    value_register = (words[0] >> 8) & 0xF
                                    receiver_register = (words[0] >> 12) & 0xF
                                    receiver_origin = _entry_parameter_for_register(
                                        dex, code_off, method, receiver_register
                                    )
                                    is_this = bool(receiver_origin and receiver_origin.get("kind") == "INSTANCE_RECEIVER")
                                    llky_all_constructor_writes.append({
                                        "method": _safe_profile(method),
                                        "field_slot_index": words[1],
                                        "field_identity_token": _field_identity_token(dex, words[1]),
                                        "field_type": field_type,
                                        "ordinal": ordinal,
                                        "receiver_is_this": is_this,
                                        "value_origin": (
                                            _trace_register_origin(dex, body, method, code_off, ordinal, value_register)
                                            if is_this else [{"kind": "NON_THIS_RECEIVER"}]
                                        ),
                                    })
                    if method[0] == LLKY and method[1] == "invokeSuspend":
                        for ordinal, (pc, op, words) in enumerate(body):
                            if op == 0x54:
                                owner, field_type = field_at(dex, words[1])
                                if owner == LLKY:
                                    receiver_register = (words[0] >> 12) & 0xF
                                    llky_all_invoke_suspend_reads.append({
                                        "method": _safe_profile(method),
                                        "field_slot_index": words[1],
                                        "field_identity_token": _field_identity_token(dex, words[1]),
                                        "field_type": field_type,
                                        "ordinal": ordinal,
                                        "receiver_origin": _trace_register_origin(
                                            dex, body, method, code_off, ordinal, receiver_register
                                        ),
                                    })

                    if method[0] == LJGV:
                        for ordinal, (pc, op, words) in enumerate(body):
                            if op == 0x5B:  # iput-object
                                owner, field_type = field_at(dex, words[1])
                                if owner == LJGV and field_type == LW010:
                                    value_register = (words[0] >> 8) & 0xF
                                    receiver_register = (words[0] >> 12) & 0xF
                                    receiver_origin = _entry_parameter_for_register(
                                        dex, code_off, method, receiver_register
                                    )
                                    is_this = bool(receiver_origin and receiver_origin.get("kind") == "INSTANCE_RECEIVER")
                                    ljgv_constructor_writes.append({
                                        "method": _safe_profile(method),
                                        "field_slot_index": words[1],
                                        "field_identity_token": _field_identity_token(dex, words[1]),
                                        "field_type": field_type,
                                        "ordinal": ordinal,
                                        "receiver_is_this": is_this,
                                        "value_origin": (
                                            _trace_register_origin(dex, body, method, code_off, ordinal, value_register)
                                            if is_this else [{"kind": "NON_THIS_RECEIVER"}]
                                        ),
                                    })

                    if method[0] == LLKY:
                        for ordinal, (pc, op, words) in enumerate(body):
                            if op == 0x5B:  # iput-object
                                owner, field_type = field_at(dex, words[1])
                                if owner == LLKY and field_type == LJGV:
                                    value_register = (words[0] >> 8) & 0xF
                                    receiver_register = (words[0] >> 12) & 0xF
                                    receiver_origin = _entry_parameter_for_register(
                                        dex, code_off, method, receiver_register
                                    )
                                    is_this = bool(receiver_origin and receiver_origin.get("kind") == "INSTANCE_RECEIVER")
                                    llky_constructor_writes.append({
                                        "method": _safe_profile(method),
                                        "field_slot_index": words[1],
                                        "field_identity_token": _field_identity_token(dex, words[1]),
                                        "field_type": field_type,
                                        "ordinal": ordinal,
                                        "receiver_is_this": is_this,
                                        "value_origin": (
                                            _trace_register_origin(dex, body, method, code_off, ordinal, value_register)
                                            if is_this else [{"kind": "NON_THIS_RECEIVER"}]
                                        ),
                                    })
                            elif op == 0x54 and method[1] == "invokeSuspend":  # iget-object
                                owner, field_type = field_at(dex, words[1])
                                if owner == LLKY and field_type == LJGV:
                                    receiver_register = (words[0] >> 12) & 0xF
                                    llky_invoke_suspend_reads.append({
                                        "method": _safe_profile(method),
                                        "field_slot_index": words[1],
                                        "field_identity_token": _field_identity_token(dex, words[1]),
                                        "field_type": field_type,
                                        "ordinal": ordinal,
                                        "receiver_origin": _trace_register_origin(
                                            dex, body, method, code_off, ordinal, receiver_register
                                        ),
                                    })

                    handle_rows = _scan_method_handles(
                        dex, body, method, method_handles, call_sites, matching_handles
                    )
                    for row in handle_rows:
                        continuation, callback = _is_coroutine_or_callback(method, relationships)
                        method_handle_callers.append({
                            "caller": _safe_profile(method),
                            "coroutine_or_continuation_path": continuation,
                            "callback_lambda_shape": callback,
                            **row,
                            "actual_runtime_invocation_proven": False,
                        })
                    reflection = _scan_reflection(dex, body, method)
                    if reflection:
                        reflection_candidates.append(reflection)

    # Build the class hierarchy only after every signed DEX has contributed
    # its definitions, then inspect concrete descendants and their bodies.
    hierarchy_targets = {
        "yandex_media_source_base": LT9J,
        "yandex_data_source_base": LV38,
        "yandex_datasource_factory_base": LE48,
        "yandex_player_base": LC0N,
        "media3_media_source": MEDIA3_MEDIA_SOURCE,
        "media3_media_source_factory": MEDIA3_MEDIA_SOURCE_FACTORY,
        "media3_data_source": MEDIA3_DATA_SOURCE,
        "media3_data_source_factory": MEDIA3_DATA_SOURCE_FACTORY,
        "media3_player": MEDIA3_PLAYER,
        "media3_exoplayer": MEDIA3_EXOPLAYER,
        "legacy_media_source": EXO2_MEDIA_SOURCE,
        "legacy_media_source_factory": EXO2_MEDIA_SOURCE_FACTORY,
        "legacy_data_source": EXO2_DATA_SOURCE,
        "legacy_data_source_factory": EXO2_DATA_SOURCE_FACTORY,
        "legacy_player": EXO2_PLAYER,
        "legacy_exoplayer": EXO2_EXOPLAYER,
    }
    hierarchy_census = {}
    relevant_hierarchy_owners = {LNRO, LE93, LT9J, LHA4, LM48, LV38, LGA4, LE48}
    for label, target_type in hierarchy_targets.items():
        row = relationships.get(target_type)
        descendants = _transitive_descendants(relationships, target_type)
        hierarchy_census[label] = {
            "target_type": target_type,
            "class_defined": row is not None,
            "direct_parents": list(row[1]) if row else [],
            "target_flags": _class_flag_profile(row[0]) if row else None,
            "assignable_descendant_count": len(descendants),
            "assignable_descendants": [
                {
                    "class": owner,
                    "direct_parents": list(relationships[owner][1]),
                    "flags": _class_flag_profile(relationships[owner][0]),
                }
                for owner in descendants[:MAX_SOURCE_HIERARCHY_CLASSES]
            ],
            "output_bounded": len(descendants) > MAX_SOURCE_HIERARCHY_CLASSES,
        }
        if label in ("yandex_media_source_base", "yandex_data_source_base"):
            relevant_hierarchy_owners.update(descendants)
            relevant_hierarchy_owners.add(target_type)

    factory_descendants = _transitive_descendants(relationships, LE48)
    factory_hierarchy_owners = set(factory_descendants) | {LE48}
    player_exoplayer_descendants = _transitive_descendants(relationships, MEDIA3_EXOPLAYER)
    player_base_descendants = _transitive_descendants(relationships, LC0N)
    player_hierarchy_owners = (
        set(player_exoplayer_descendants) | set(player_base_descendants)
        | {LC0N, MEDIA3_EXOPLAYER}
    )
    player_interface_method_refs = set()
    factory_interface_method_refs = set()
    for apk in split_paths:
        with zipfile.ZipFile(apk) as archive:
            for entry in archive.infolist():
                if not re.fullmatch(r"classes[0-9]*\.dex", entry.filename):
                    continue
                dex = Dex(archive.read(entry.filename))
                for method_index in range(dex.method_count):
                    method_ref = dex.method(method_index)
                    if method_ref[0] in (LC0N, MEDIA3_EXOPLAYER):
                        player_interface_method_refs.add(tuple(method_ref))
                    if method_ref[0] == LE48:
                        factory_interface_method_refs.add(tuple(method_ref))

    player_hierarchy_methods = []
    player_hierarchy_method_count = 0
    player_noarg_void_method_defs = []
    player_focus_types = set(SOURCE_SIGNATURE_TYPES) | {
        LC0N, MEDIA3_EXOPLAYER, LT9J, LV38, LE48, LM48, WZI,
    }
    for apk in split_paths:
        with zipfile.ZipFile(apk) as archive:
            for entry in archive.infolist():
                if not re.fullmatch(r"classes[0-9]*\.dex", entry.filename):
                    continue
                dex = Dex(archive.read(entry.filename))
                for method_index, access_flags, code_off in _method_definitions_with_flags(dex):
                    method = dex.method(method_index)
                    if method[0] not in player_hierarchy_owners:
                        continue
                    player_hierarchy_method_count += 1
                    if not _unbounded_param_types(method[2]) and method[2].endswith(")V"):
                        if len(player_noarg_void_method_defs) < 400:
                            player_noarg_void_method_defs.append(_safe_profile(method))
                    include_body = (
                        any(token in method[2] for token in (LT9J, WZI, LM48, LE48))
                        or method[1] in ("R0", "S0", "V0")
                    )
                    if include_body and len(player_hierarchy_methods) < MAX_PLAYER_HIERARCHY_METHODS:
                        body = list(instructions(dex, code_off))
                        player_hierarchy_methods.append({
                            "method": _safe_profile(method),
                            "access_flags": _method_flag_profile(access_flags),
                            "instruction_count": len(body),
                            "body": _summarize_generic_method(
                                dex, body, code_off, method, player_focus_types
                            ),
                        })

    factory_producer_methods = []
    factory_producer_method_count = 0
    factory_producer_targets = {
        ("Lcq7;", "D"), ("Lcq7;", "T"), ("Lcq7;", "i0"), ("Leyc;", "a"),
    }
    for apk in split_paths:
        with zipfile.ZipFile(apk) as archive:
            for entry in archive.infolist():
                if not re.fullmatch(r"classes[0-9]*\.dex", entry.filename):
                    continue
                dex = Dex(archive.read(entry.filename))
                for method_index, access_flags, code_off in _method_definitions_with_flags(dex):
                    method = dex.method(method_index)
                    if (method[0], method[1]) not in factory_producer_targets:
                        continue
                    factory_producer_method_count += 1
                    body = list(instructions(dex, code_off))
                    factory_producer_methods.append({
                        "method": _safe_profile(method),
                        "access_flags": _method_flag_profile(access_flags),
                        "instruction_count": len(body),
                        "body": _summarize_generic_method(
                            dex, body, code_off, method, player_focus_types
                        ),
                    })

    factory_implementor_call_sites = [
        row for row in factory_contract_calls
        if row["callee_signature"][0] in factory_hierarchy_owners
    ]
    factory_constructor_calls = [
        row for row in player_contract_calls
        if row["callee_signature"][0] in factory_hierarchy_owners
        and row["callee_signature"][1] == "<init>"
    ]
    factory_producer_methods.sort(key=lambda row: (
        row["method"]["owner"], row["method"]["method"], row["method"]["param_count"]
    ))
    factory_hierarchy_methods = []
    factory_hierarchy_method_count = 0
    for apk in split_paths:
        with zipfile.ZipFile(apk) as archive:
            for entry in archive.infolist():
                if not re.fullmatch(r"classes[0-9]*\.dex", entry.filename):
                    continue
                dex = Dex(archive.read(entry.filename))
                for method_index, access_flags, code_off in _method_definitions_with_flags(dex):
                    method = dex.method(method_index)
                    if method[0] not in factory_hierarchy_owners:
                        continue
                    factory_hierarchy_method_count += 1
                    if len(factory_hierarchy_methods) < MAX_FACTORY_HIERARCHY_METHODS:
                        body = list(instructions(dex, code_off))
                        factory_hierarchy_methods.append({
                            "method": _safe_profile(method),
                            "access_flags": _method_flag_profile(access_flags),
                            "instruction_count": len(body),
                            "body": _summarize_generic_method(
                                dex, body, code_off, method, player_focus_types
                            ),
                        })

    player_hierarchy_methods.sort(key=lambda row: (
        row["method"]["owner"], row["method"]["method"], row["method"]["param_count"]
    ))
    factory_hierarchy_methods.sort(key=lambda row: (
        row["method"]["owner"], row["method"]["method"], row["method"]["param_count"]
    ))
    player_noarg_void_method_defs = sorted(player_noarg_void_method_defs, key=lambda row: (
        row["owner"], row["method"], row["param_count"]
    ))
    player_interface_method_refs = sorted(player_interface_method_refs)
    factory_interface_method_refs = sorted(factory_interface_method_refs)

    player_contract_call_counts_sorted = [
        {"owner": owner, "method": name, "signature": signature, "callsite_count": count}
        for (owner, name, signature), count in sorted(
            player_contract_call_counts.items(), key=lambda item: (-item[1], item[0])
        )[:300]
    ]
    factory_contract_call_counts_sorted = [
        {"owner": owner, "method": name, "signature": signature, "callsite_count": count}
        for (owner, name, signature), count in sorted(
            factory_contract_call_counts.items(), key=lambda item: (-item[1], item[0])
        )[:200]
    ]
    player_source_setter_calls = [
        row for row in player_contract_calls
        if row["callee_signature"][0] in player_hierarchy_owners
        and LT9J in row["callee_signature"][2]
    ]
    player_current_item_calls = [
        row for row in player_contract_calls
        if row["callee_signature"][0] in player_hierarchy_owners
        and WZI in row["callee_signature"][2]
    ]
    source_item_match_calls = [
        row for row in player_contract_calls
        if row["callee_signature"][0] in relevant_hierarchy_owners
        and row["callee_signature"][1] in ("a", "g")
        and WZI in row["callee_signature"][2]
    ]
    player_noarg_void_calls = [
        row for row in player_contract_calls
        if row["callee_signature"][0] in player_hierarchy_owners
        and row["callee_signature"][2] == "()V"
    ]
    factory_contract_calls.sort(key=lambda row: (
        row["caller"]["owner"], row["caller"]["method"], row["invoke_ordinal"]
    ))
    player_contract_calls.sort(key=lambda row: (
        row["caller"]["owner"], row["caller"]["method"], row["invoke_ordinal"]
    ))

    source_hierarchy_methods = []
    source_hierarchy_method_count = 0
    source_focus_types = set(SOURCE_SIGNATURE_TYPES) | {
        LNRO, LE48, LGA4, LHA4, LM48, LE93, LT9J, LV38, LGYI,
    }
    for apk in split_paths:
        with zipfile.ZipFile(apk) as archive:
            for entry in archive.infolist():
                if not re.fullmatch(r"classes[0-9]*\.dex", entry.filename):
                    continue
                if entry.file_size > DEX_MAX:
                    raise DexError("DEX_SIZE_LIMIT")
                dex = Dex(archive.read(entry.filename))
                for method_index, access_flags, code_off in _method_definitions_with_flags(dex):
                    method = dex.method(method_index)
                    if method[0] not in relevant_hierarchy_owners:
                        continue
                    source_hierarchy_method_count += 1
                    if len(source_hierarchy_methods) < MAX_SOURCE_HIERARCHY_METHODS:
                        body = list(instructions(dex, code_off))
                        source_hierarchy_methods.append({
                            "method": _safe_profile(method),
                            "access_flags": _method_flag_profile(access_flags),
                            "instruction_count": len(body),
                            "body": _summarize_generic_method(
                                dex, body, code_off, method, source_focus_types
                            ),
                        })

    source_hierarchy_methods.sort(key=lambda row: (
        row["method"]["owner"], row["method"]["method"], row["method"]["param_count"]
    ))
    source_signature_method_defs.sort(key=lambda row: (
        row["method"]["owner"], row["method"]["method"], row["method"]["param_count"]
    ))
    source_api_counts = [
        {
            "owner": owner,
            "method": name,
            "signature": signature,
            "callsite_count": count,
        }
        for (owner, name, signature), count in sorted(
            source_api_call_counts.items(), key=lambda item: (-item[1], item[0])
        )[:240]
    ]

    if dex_count != 6:
        raise ValueError("SIGNED_SIX_DEX_REQUIRED")
    if method_body_count != all_method_definitions:
        raise ValueError("METHOD_BODY_CENSUS_INCOMPLETE")
    if len(direct_callers) > MAX_CALLERS:
        raise ValueError("DIRECT_CALLER_OUTPUT_BOUND")
    if lo4y_d_summary is None:
        raise ValueError("LO4Y_D_BODY_NOT_SCANNED")
    lo4y_d_args = _unbounded_param_types(LO4Y_D[2])
    lo4y_d_input_words = lo4y_d_dex.u16(lo4y_d_code + 2)
    lo4y_d_expected_words = sum(2 if x in ("J", "D") else 1 for x in lo4y_d_args)
    lo4y_d_static_layout = lo4y_d_input_words == lo4y_d_expected_words
    if lo4y_d_static_layout != bool(lo4y_d_flags & 0x8):
        raise ValueError("LO4Y_D_STATIC_LAYOUT_MISMATCH")
    target_class_flags = relationships.get(TARGET_OWNER, (0, ()))[0]
    target_is_static = bool(target_flags & 0x8)
    target_is_final = bool(target_flags & 0x10)
    target_is_private = bool(target_flags & 0x2)
    target_is_abstract = bool(target_flags & 0x400)
    target_parents = list(relationships.get(TARGET_OWNER, (0, ()))[1])

    # The target method itself establishes the exact input register contract.
    target_body = list(instructions(target_dex, target_code))
    target_registers_size = target_dex.u16(target_code)
    target_input_words = target_dex.u16(target_code + 2)
    target_args, _ = parse_types(TARGET[2])
    expected_target_words = sum(2 if x in ("J", "D") else 1 for x in target_args)
    target_static_layout = target_input_words == expected_target_words
    if target_static_layout != bool(target_flags & 0x8):
        raise ValueError("TARGET_STATIC_LAYOUT_MISMATCH")
    target_wzi_register_index = (
        target_registers_size - target_input_words
        + (0 if target_static_layout else 1) + 2
    )
    target_wzi_parameter = _entry_parameter_for_register(
        target_dex, target_code, TARGET, target_wzi_register_index
    )
    direct_callers.sort(key=lambda x: (
        x["caller"]["owner"], x["caller"]["method"], x["invoke_ordinal"]
    ))
    lo4y_d_callers.sort(key=lambda x: (
        x["caller"]["owner"], x["caller"]["method"], x["invoke_ordinal"]
    ))
    llky_constructor_callers.sort(key=lambda x: (
        x["caller"]["owner"], x["caller"]["method"], x["invoke_ordinal"]
    ))
    lk77_w_callers.sort(key=lambda x: (
        x["caller"]["owner"], x["caller"]["method"], x["invoke_ordinal"]
    ))
    lk77_w_llky_callers.sort(key=lambda x: x["invoke_ordinal"])
    lw4y_z_callers.sort(key=lambda x: (
        x["caller"]["owner"], x["caller"]["method"], x["invoke_ordinal"]
    ))
    llky_all_constructor_writes.sort(key=lambda x: (
        x["method"]["method"], x["field_identity_token"], x["ordinal"]
    ))
    llky_all_invoke_suspend_reads.sort(key=lambda x: (
        x["field_identity_token"], x["ordinal"]
    ))
    llky_all_constructor_callers.sort(key=lambda x: (
        x["caller"]["owner"], x["caller"]["method"], x["invoke_ordinal"]
    ))
    lnro_factory_field_tokens = sorted({
        row["field_identity_token"] for row in lnro_constructor_field_writes
        if row["receiver_is_this"]
    })
    lnro_factory_read_tokens = sorted({
        row["field_identity_token"] for row in lnro_factory_field_reads
    })
    lnro_factory_field_join_tokens = sorted(set(lnro_factory_field_tokens).intersection(lnro_factory_read_tokens))
    lnro_factory_invokes_using_stored_field = [
        row for row in lnro_factory_invokes
        if any(origin.get("kind") == "INSTANCE_FIELD_READ" and origin.get("field_identity_token") in lnro_factory_field_join_tokens
               for origin in row["receiver_origin"])
    ]
    ljgv_constructor_callers.sort(key=lambda x: (
        x["caller"]["owner"], x["caller"]["method"], x["invoke_ordinal"]
    ))
    ljgv_constructor_writes.sort(key=lambda x: (
        x["method"]["method"], x["field_slot_index"], x["ordinal"]
    ))
    llky_constructor_writes.sort(key=lambda x: (
        x["method"]["method"], x["field_slot_index"], x["ordinal"]
    ))
    llky_invoke_suspend_reads.sort(key=lambda x: (
        x["field_slot_index"], x["ordinal"]
    ))
    method_handle_callers.sort(key=lambda x: (
        x["caller"]["owner"], x["caller"]["method"], x["ordinal"], x["kind"]
    ))
    reflection_candidates.sort(key=lambda x: (
        x["caller"]["owner"], x["caller"]["method"], x["classification"]
    ))

    wzi_parent = relationships.get(WZI)
    wzi_methods_sorted = sorted(wzi_defined_methods, key=lambda x: (
        x["method"]["method"], x["method"]["param_count"]
    ))
    typed_methods = [
        _safe_profile(x) for x in sorted(wzi_method_refs)
    ][:MAX_TYPED_METHODS]
    llky_constructor_slots = sorted({
        row["field_slot_index"] for row in llky_constructor_writes
        if row["method"]["method"] == "<init>" and row["receiver_is_this"]
    })
    llky_invoke_suspend_slots = sorted({
        row["field_slot_index"] for row in llky_invoke_suspend_reads
    })
    llky_constructor_tokens = sorted({
        row["field_identity_token"] for row in llky_constructor_writes
        if row["method"]["method"] == "<init>" and row["receiver_is_this"]
    })
    llky_invoke_suspend_tokens = sorted({
        row["field_identity_token"] for row in llky_invoke_suspend_reads
    })
    llky_capture_join_slots = sorted(set(llky_constructor_slots).intersection(llky_invoke_suspend_slots))
    llky_capture_join_tokens = sorted(set(llky_constructor_tokens).intersection(llky_invoke_suspend_tokens))
    llky_parent = relationships.get(LLKY)
    ljgv_parent = relationships.get(LJGV)
    lk77_parent = relationships.get(LK77)
    lw010_parent = relationships.get(LW010)
    lglz_parent = relationships.get(LGLZ)
    llky_field_types = sorted({field_type for _, field_type in llky_field_refs})
    ljgv_field_types = sorted({field_type for _, field_type in ljgv_field_refs})
    lk77_field_types = sorted({field_type for _, field_type in lk77_field_refs})
    lw010_field_types = sorted({field_type for _, field_type in lw010_field_refs})
    lglz_field_types = sorted({field_type for _, field_type in lglz_field_refs})
    llky_all_constructor_tokens = sorted({
        row["field_identity_token"] for row in llky_all_constructor_writes
        if row["method"]["method"] == "<init>" and row["receiver_is_this"]
    })
    llky_all_invoke_suspend_tokens = sorted({
        row["field_identity_token"] for row in llky_all_invoke_suspend_reads
    })
    llky_all_capture_join_tokens = sorted(set(llky_all_constructor_tokens).intersection(llky_all_invoke_suspend_tokens))
    ljgv_constructor_slots = sorted({
        row["field_slot_index"] for row in ljgv_constructor_writes
        if row["method"]["method"] == "<init>" and row["receiver_is_this"]
    })
    lo4y_d_lw010_read_slots = sorted({
        row["field_slot_index"] for row in (lo4y_d_summary or {}).get("relevant_field_accesses", [])
        if row["field_owner"] == LJGV and row["field_type"] == LW010 and row["operation"] == "READ"
    })
    ljgv_constructor_tokens = sorted({
        row["field_identity_token"] for row in ljgv_constructor_writes
        if row["method"]["method"] == "<init>" and row["receiver_is_this"]
    })
    lo4y_d_lw010_read_tokens = sorted({
        row["field_identity_token"] for row in (lo4y_d_summary or {}).get("relevant_field_accesses", [])
        if row["field_owner"] == LJGV and row["field_type"] == LW010 and row["operation"] == "READ"
    })
    ljgv_lw010_field_join_slots = sorted(set(ljgv_constructor_slots).intersection(lo4y_d_lw010_read_slots))
    ljgv_lw010_field_join_tokens = sorted(set(ljgv_constructor_tokens).intersection(lo4y_d_lw010_read_tokens))

    lk77_w_parameter_descriptors = (
        _unbounded_param_types(lk77_w_definitions[0][1][2])
        if lk77_w_definitions else []
    )
    lk77_w_callable_parameter_indices = [
        i for i, descriptor in enumerate(lk77_w_parameter_descriptors)
        if "Function" in descriptor or "Lambda" in descriptor
    ]
    if not lk77_w_callable_parameter_indices:
        lk77_w_callable_parameter_indices = [
            i for i, descriptor in enumerate(lk77_w_parameter_descriptors)
            if "Continuation;" not in descriptor and "CoroutineContext;" not in descriptor
        ]
    lambda_candidate_classes = set()
    lambda_producer_methods = set()
    lambda_capture_field_origins = []
    for caller_row in lk77_w_llky_callers:
        for argument in caller_row["arguments"]:
            if argument["parameter_index"] not in lk77_w_callable_parameter_indices:
                continue
            for origin in argument["origin"]:
                if origin.get("kind") == "NEW_INSTANCE" and origin.get("type"):
                    if origin["type"] in relationships:
                        lambda_candidate_classes.add(origin["type"])
                elif origin.get("kind") == "INSTANCE_FIELD_READ" and origin.get("field_type"):
                    lambda_capture_field_origins.append({
                        "caller": caller_row["caller"],
                        "parameter_index": argument["parameter_index"],
                        "field_owner": origin.get("field_owner"),
                        "field_type": origin.get("field_type"),
                        "field_slot_index": origin.get("field_slot_index"),
                        "field_identity_token": origin.get("field_identity_token"),
                        "receiver_origins": origin.get("receiver_origins", []),
                    })
                    if origin["field_type"] in relationships:
                        lambda_candidate_classes.add(origin["field_type"])
                elif origin.get("kind") == "METHOD_RETURN" and origin.get("callee_signature"):
                    lambda_producer_methods.add(tuple(origin["callee_signature"]))
    lambda_candidate_classes = set(sorted(lambda_candidate_classes)[:20])
    lambda_producer_methods = set(sorted(lambda_producer_methods)[:20])

    lambda_class_summaries = []
    lambda_producer_summaries = []
    lambda_constructor_callers = []
    lambda_constructor_callers_for_llky = []
    lambda_constructor_writes = []
    lambda_capture_field_writes = []
    capture_field_tokens = {
        row["field_identity_token"] for row in lambda_capture_field_origins
        if row.get("field_identity_token")
    }
    capture_field_shapes = {
        (row.get("field_owner"), row.get("field_type"))
        for row in lambda_capture_field_origins
        if row.get("field_owner") and row.get("field_type")
    }
    if lambda_candidate_classes or lambda_producer_methods or capture_field_tokens:
        for apk in split_paths:
            with zipfile.ZipFile(apk) as archive:
                for entry in archive.infolist():
                    if not re.fullmatch(r"classes[0-9]*\.dex", entry.filename):
                        continue
                    dex = Dex(archive.read(entry.filename))
                    for method_index, access_flags, code_off in _method_definitions_with_flags(dex):
                        method = dex.method(method_index)
                        body = list(instructions(dex, code_off))
                        if method[0] in lambda_candidate_classes:
                            if method[1] in ("invokeSuspend", "invoke", "create"):
                                lambda_class_summaries.append({
                                    "class": method[0],
                                    "method": _safe_profile(method),
                                    "instruction_count": len(body),
                                    "body": _summarize_generic_method(
                                        dex, body, code_off, method, {LJGV, LW010, WZI}
                                    ) if method[1] in ("invokeSuspend", "invoke") else None,
                                })
                            if method[1] == "<init>":
                                for ordinal, (pc, op, words) in enumerate(body):
                                    if op == 0x5B:
                                        owner, field_type = field_at(dex, words[1])
                                        if owner == method[0]:
                                            value_register = (words[0] >> 8) & 0xF
                                            receiver_register = (words[0] >> 12) & 0xF
                                            receiver_origin = _entry_parameter_for_register(
                                                dex, code_off, method, receiver_register
                                            )
                                            is_this = bool(receiver_origin and receiver_origin.get("kind") == "INSTANCE_RECEIVER")
                                            lambda_constructor_writes.append({
                                                "class": method[0],
                                                "method": _safe_profile(method),
                                                "field_slot_index": words[1],
                                                "field_identity_token": _field_identity_token(dex, words[1]),
                                                "field_type": field_type,
                                                "ordinal": ordinal,
                                                "receiver_is_this": is_this,
                                                "value_origin": (
                                                    _trace_register_origin(dex, body, method, code_off, ordinal, value_register)
                                                    if is_this else [{"kind": "NON_THIS_RECEIVER"}]
                                                ),
                                            })
                        if method in lambda_producer_methods:
                            lambda_producer_summaries.append(_summarize_generic_method(
                                dex, body, code_off, method, {LJGV, LW010, WZI}
                            ))
                        for ordinal, (pc, op, words) in enumerate(body):
                            if op in (0x5B, 0x67):  # iput-object / sput-object
                                field_owner, field_type = field_at(dex, words[1])
                                if (field_owner, field_type) in capture_field_shapes:
                                    field_token = _field_identity_token(dex, words[1])
                                else:
                                    field_token = None
                                if field_token and field_token in capture_field_tokens:
                                    value_register = (words[0] >> 8) & (0xF if op == 0x5B else 0xFF)
                                    lambda_capture_field_writes.append({
                                        "method": _safe_profile(method),
                                        "field_slot_index": words[1],
                                        "field_identity_token": field_token,
                                        "field_owner": field_owner,
                                        "field_type": field_type,
                                        "ordinal": ordinal,
                                        "value_origin": _trace_register_origin(
                                            dex, body, method, code_off, ordinal, value_register
                                        ),
                                    })
                            if op not in INVOKES:
                                continue
                            callee = dex.method(words[1])
                            if callee[0] in lambda_candidate_classes and callee[1] == "<init>":
                                params = _unbounded_param_types(callee[2])
                                registers = invoke_registers(op, words)
                                word = 1
                                arguments = []
                                for parameter_index, descriptor in enumerate(params):
                                    register = registers[word] if len(registers) > word else None
                                    arguments.append({
                                        "parameter_index": parameter_index,
                                        "type": descriptor,
                                        "register": register,
                                        "origin": (
                                            _trace_register_origin(dex, body, method, code_off, ordinal, register)
                                            if register is not None else [{"kind": "CALLSITE_REGISTER_MISSING"}]
                                        ),
                                    })
                                    word += 2 if descriptor in ("J", "D") else 1
                                constructor_row = {
                                    "caller": _safe_profile(method),
                                    "constructor": _safe_profile(callee),
                                    "invoke_kind": _opcode_kind(op),
                                    "invoke_ordinal": ordinal,
                                    "arguments": arguments,
                                }
                                lambda_constructor_callers.append(constructor_row)
                                if method[0] == LLKY:
                                    lambda_constructor_callers_for_llky.append(constructor_row)

    lambda_class_summaries.sort(key=lambda x: (
        x["class"],
        {"invokeSuspend": 0, "invoke": 1, "create": 2}.get(x["method"]["method"], 9),
        x["method"]["method"],
    ))
    lambda_constructor_callers_for_llky.sort(key=lambda x: x["invoke_ordinal"])
    llky_fields_used_by_lambda_constructor = sorted({
        origin["field_identity_token"]
        for caller_row in lambda_constructor_callers_for_llky
        for argument in caller_row["arguments"]
        for origin in argument["origin"]
        if origin.get("kind") == "INSTANCE_FIELD_READ"
        and origin.get("field_owner") == LLKY
        and origin.get("field_identity_token")
    })
    lambda_candidate_class_info = []
    for candidate_class in sorted(lambda_candidate_classes):
        parent = relationships.get(candidate_class)
        candidate_writes = [
            row for row in lambda_constructor_writes if row["class"] == candidate_class
        ]
        lambda_candidate_class_info.append({
            "class": candidate_class,
            "direct_parents": list(parent[1]) if parent else [],
            "implements_function2": bool(parent and "Lkotlin/jvm/functions/Function2;" in parent[1]),
            "implements_suspend_lambda": bool(parent and any("SuspendLambda" in p or "Continuation" in p for p in parent[1])),
            "constructor_field_types": sorted({row["field_type"] for row in candidate_writes}),
        })
    typed_calls = [{
        "callee": _safe_profile((owner, name, proto)),
        "callsite_count": count,
    } for (owner, name, proto), count in sorted(
        wzi_typed_call_sites.items(), key=lambda item: (-item[1], item[0])
    )[:MAX_TYPED_METHODS]]
    ljgv_typed_calls = [{
        "callee": _safe_profile((owner, name, proto)),
        "callsite_count": count,
    } for (owner, name, proto), count in sorted(
        ljgv_typed_call_sites.items(), key=lambda item: (-item[1], item[0])
    )[:MAX_TYPED_METHODS]]
    lw010_typed_calls = [{
        "callee": _safe_profile((owner, name, proto)),
        "callsite_count": count,
    } for (owner, name, proto), count in sorted(
        lw010_typed_call_sites.items(), key=lambda item: (-item[1], item[0])
    )[:MAX_TYPED_METHODS]]
    ljgv_typed_methods = [
        _safe_profile(x) for x in sorted(ljgv_method_refs)
    ][:MAX_TYPED_METHODS]
    lw010_typed_methods = [
        _safe_profile(x) for x in sorted(lw010_method_refs)
    ][:MAX_TYPED_METHODS]

    focused_method_traces.sort(key=lambda row: (
        row["method"]["owner"], row["method"]["method"],
        row["method"]["param_count"], row["method"]["return_type"]
    ))
    focused_call_sites.sort(key=lambda row: (
        row["callee"]["owner"], row["callee"]["method"],
        row["caller"]["owner"], row["caller"]["method"], row["invoke_ordinal"]
    ))
    focused_constructor_field_writes.sort(key=lambda row: (
        row["method"]["owner"], row["method"]["method"],
        row["field_identity_token"], row["ordinal"]
    ))
    focused_primitive_field_writes.sort(key=lambda row: (
        row["method"]["owner"], row["method"]["method"],
        row["field_identity_token"], row["ordinal"]
    ))
    focused_branch_sites.sort(key=lambda row: (
        row["method"]["owner"], row["method"]["method"], row["ordinal"]
    ))
    focused_raw_instruction_traces.sort(key=lambda row: (
        row["method"]["owner"], row["method"]["method"]
    ))

    focused_array_writes.sort(key=lambda row: (
        row["method"]["owner"], row["method"]["method"], row["ordinal"]
    ))
    focused_constant_sites.sort(key=lambda row: (
        row["method"]["owner"], row["method"]["method"], row["ordinal"]
    ))
    focused_return_value_sites.sort(key=lambda row: (
        row["method"]["owner"], row["method"]["method"], row["ordinal"]
    ))
    focused_item_field_writes.sort(key=lambda row: (
        row["method"]["owner"], row["method"]["method"],
        row["field_identity_token"], row["ordinal"]
    ))
    focused_class_relations = {}
    for owner in sorted(FOCUSED_METHOD_NAMES_BY_OWNER):
        relation = relationships.get(owner)
        focused_class_relations[owner] = {
            "class_defined": relation is not None,
            "direct_parents": list(relation[1]) if relation else [],
            "flags": _class_flag_profile(relation[0]) if relation else None,
        }

    lnro_o_factory_calls = [
        row for row in focused_call_sites
        if row["caller"]["owner"] == "Lnro;"
        and row["caller"]["method"] == "o"
        and row["callee_signature"] == ["Le48;", "a", "()Lm48;"]
    ]
    lnro_o_period_constructor_calls = [
        row for row in focused_call_sites
        if row["caller"]["owner"] == "Lnro;"
        and row["caller"]["method"] == "o"
        and row["callee"]["owner"] == "Lkro;"
        and row["callee"]["method"] == "<init>"
    ]
    factory_result_to_period_constructor = any(
        argument["type"] == LM48
        and _origin_has_method_return(argument["origin"], "Le48;", "a", "()Lm48;")
        for row in lnro_o_period_constructor_calls
        for argument in row["arguments"]
    )
    lnro_factory_field_tokens = set(lnro_factory_field_join_tokens)
    lnro_o_factory_receiver_field_tokens = {
        token for row in lnro_o_factory_calls
        for token in _origin_field_tokens(row["receiver_origin"], "Lnro;", LE48)
    }
    lnro_o_uses_stored_factory_field = bool(
        lnro_factory_field_tokens.intersection(lnro_o_factory_receiver_field_tokens)
    )

    period_source_field_tokens = {
        row["field_identity_token"]
        for row in focused_constructor_field_writes
        if row["method"]["owner"] == "Lkro;"
        and row["receiver_is_this"]
        and row["field_type"] == LM48
    }
    period_datasource_calls = [
        row for row in focused_call_sites
        if row["caller"]["owner"] == "Lkro;"
        and row["callee"]["owner"] in ("Lm48;", "Lv38;")
        and row["callee"]["method"] in ("b", "read", "close", "getUri", "p")
    ]
    period_datasource_receiver_tokens = {
        token for row in period_datasource_calls
        for token in _origin_field_tokens(row["receiver_origin"], "Lkro;", LM48)
    }
    period_datasource_field_join_tokens = sorted(
        period_source_field_tokens.intersection(period_datasource_receiver_tokens)
    )
    period_open_calls = [row for row in period_datasource_calls if row["callee"]["method"] == "b"]
    period_read_calls = [row for row in period_datasource_calls if row["callee"]["method"] == "read"]
    period_close_calls = [row for row in period_datasource_calls if row["callee"]["method"] == "close"]
    period_open_field_tokens = {
        token for row in period_open_calls
        for token in _origin_field_tokens(row["receiver_origin"], "Lkro;", LM48)
    }
    period_read_field_tokens = {
        token for row in period_read_calls
        for token in _origin_field_tokens(row["receiver_origin"], "Lkro;", LM48)
    }
    period_close_field_tokens = {
        token for row in period_close_calls
        for token in _origin_field_tokens(row["receiver_origin"], "Lkro;", LM48)
    }
    period_source_open_read_close_same_field_proven = bool(
        period_source_field_tokens
        and period_open_field_tokens.intersection(period_source_field_tokens)
        and period_read_field_tokens.intersection(period_source_field_tokens)
        and period_close_field_tokens.intersection(period_source_field_tokens)
        and period_open_field_tokens.intersection(period_read_field_tokens)
        and period_open_field_tokens.intersection(period_close_field_tokens)
    )

    ha4_source_field_tokens = {
        row["field_identity_token"]
        for row in focused_constructor_field_writes
        if row["method"]["owner"] == "Lha4;"
        and row["receiver_is_this"]
        and row["field_type"] == LM48
    }
    ha4_datasource_calls = [
        row for row in focused_call_sites
        if row["caller"]["owner"] == "Lha4;"
        and row["callee"]["owner"] in ("Lm48;", "Lv38;")
        and row["callee"]["method"] in ("b", "read", "close", "getUri", "p")
    ]
    ha4_delegate_receiver_tokens = {
        token for row in ha4_datasource_calls
        for token in _origin_field_tokens(row["receiver_origin"], "Lha4;", LM48)
    }
    ha4_delegate_field_join_tokens = sorted(
        ha4_source_field_tokens.intersection(ha4_delegate_receiver_tokens)
    )
    lga4_ha4_constructor_calls = [
        row for row in focused_call_sites
        if row["caller"]["owner"] == "Lga4;"
        and row["caller"]["method"] == "d"
        and row["callee"]["owner"] == "Lha4;"
        and row["callee"]["method"] == "<init>"
    ]
    ha4_factory_parameter_to_delegate_proven = False
    for call in lga4_ha4_constructor_calls:
        for argument in call["arguments"]:
            if argument["type"] != LM48:
                continue
            if not _origin_has_method_return(argument["origin"], "Le48;", "a", "()Lm48;"):
                continue
            parameter_index = argument["parameter_index"]
            for write in focused_constructor_field_writes:
                if write["method"]["owner"] != "Lha4;" or not write["receiver_is_this"]:
                    continue
                if write["field_identity_token"] not in ha4_delegate_field_join_tokens:
                    continue
                if any(
                    origin.get("kind") == "METHOD_PARAMETER"
                    and origin.get("parameter_index") == parameter_index
                    for origin in write["value_origin"]
                ):
                    ha4_factory_parameter_to_delegate_proven = True

    selected_item_setter_calls = [
        row for row in focused_call_sites
        if row["callee"]["method"] in ("y", "U")
        and "Lwzi;" in row["callee"]["param_types"]
    ]
    selected_item_m0_origin_calls = [
        row for row in selected_item_setter_calls
        if any(
            argument["type"] == WZI
            and _origin_has_any_m0_method_return(argument["origin"])
            for argument in row["arguments"]
        )
    ]
    selected_item_identity_proven = bool(selected_item_m0_origin_calls)

    hro_lttt_constructor_calls = [
        row for row in focused_call_sites
        if row["caller"]["owner"] == "Lhro;"
        and row["caller"]["method"] == "<init>"
        and row["callee"]["owner"] == "Lttt;"
        and row["callee"]["method"] == "<init>"
    ]
    hro_lttt_field_tokens = {
        row["field_identity_token"]
        for row in focused_constructor_field_writes
        if row["method"]["owner"] == "Lhro;"
        and row["receiver_is_this"]
        and row["field_type"] == "Lttt;"
    }
    hro_lttt_receiver_tokens = {
        token for row in focused_call_sites
        if row["caller"]["owner"] == "Lhro;"
        and row["callee"]["owner"] == "Lttt;"
        for token in _origin_field_tokens(row["receiver_origin"], "Lhro;", "Lttt;")
    }
    hro_lttt_field_join_tokens = sorted(hro_lttt_field_tokens.intersection(hro_lttt_receiver_tokens))
    hro_to_lttt_open_calls = [
        row for row in focused_call_sites
        if row["caller"]["owner"] == "Lhro;"
        and row["callee"]["owner"] == "Lttt;"
        and row["callee"]["method"] in ("b", "open")
    ]
    ttt_source_field_tokens = {
        row["field_identity_token"]
        for row in focused_constructor_field_writes
        if row["method"]["owner"] == "Lttt;"
        and row["receiver_is_this"]
        and row["field_type"] == LM48
    }
    ttt_datasource_calls = [
        row for row in focused_call_sites
        if row["caller"]["owner"] == "Lttt;"
        and row["callee"]["owner"] in ("Lm48;", "Lv38;")
        and row["callee"]["method"] in ("b", "open", "read", "close", "getUri", "c", "p")
    ]
    ttt_datasource_receiver_tokens = {
        token for row in ttt_datasource_calls
        for token in _origin_field_tokens(row["receiver_origin"], "Lttt;", LM48)
    }
    ttt_open_calls = [row for row in ttt_datasource_calls if row["callee"]["method"] in ("b", "open")]
    ttt_read_calls = [row for row in ttt_datasource_calls if row["callee"]["method"] == "read"]
    ttt_close_calls = [row for row in ttt_datasource_calls if row["callee"]["method"] == "close"]
    ttt_open_field_tokens = {
        token for row in ttt_open_calls
        for token in _origin_field_tokens(row["receiver_origin"], "Lttt;", LM48)
    }
    ttt_read_field_tokens = {
        token for row in ttt_read_calls
        for token in _origin_field_tokens(row["receiver_origin"], "Lttt;", LM48)
    }
    ttt_close_field_tokens = {
        token for row in ttt_close_calls
        for token in _origin_field_tokens(row["receiver_origin"], "Lttt;", LM48)
    }
    ttt_source_open_read_close_same_field_proven = bool(
        ttt_source_field_tokens
        and ttt_open_field_tokens.intersection(ttt_source_field_tokens)
        and ttt_read_field_tokens.intersection(ttt_source_field_tokens)
        and ttt_close_field_tokens.intersection(ttt_source_field_tokens)
        and ttt_open_field_tokens.intersection(ttt_read_field_tokens)
        and ttt_open_field_tokens.intersection(ttt_close_field_tokens)
    )
    hro_lttt_source_argument_proven = any(
        argument["parameter_index"] == 0
        and argument["type"] == LM48
        and any(
            origin.get("kind") == "METHOD_PARAMETER"
            and origin.get("parameter_index") == 2
            for origin in argument["origin"]
        )
        for row in hro_lttt_constructor_calls
        for argument in row["arguments"]
    )
    loader_source_field_tokens = set(ttt_source_field_tokens)
    loader_datasource_calls = ttt_datasource_calls
    loader_receiver_field_tokens = ttt_datasource_receiver_tokens
    loader_open_calls = ttt_open_calls
    loader_read_calls = ttt_read_calls
    loader_close_calls = ttt_close_calls
    loader_source_open_read_close_same_field_proven = ttt_source_open_read_close_same_field_proven
    loader_datasource_calls = [
        row for row in focused_call_sites
        if row["caller"]["owner"] == "Lhro;"
        and row["callee"]["owner"] in ("Lm48;", "Lv38;")
        and row["callee"]["method"] in ("b", "read", "close", "getUri", "p")
    ]
    loader_receiver_field_tokens = {
        token for row in loader_datasource_calls
        for token in _origin_field_tokens(row["receiver_origin"], "Lhro;", LM48)
    }
    loader_open_calls = [row for row in loader_datasource_calls if row["callee"]["method"] == "b"]
    loader_read_calls = [row for row in loader_datasource_calls if row["callee"]["method"] == "read"]
    loader_close_calls = [row for row in loader_datasource_calls if row["callee"]["method"] == "close"]
    loader_open_field_tokens = {
        token for row in loader_open_calls
        for token in _origin_field_tokens(row["receiver_origin"], "Lhro;", LM48)
    }
    loader_read_field_tokens = {
        token for row in loader_read_calls
        for token in _origin_field_tokens(row["receiver_origin"], "Lhro;", LM48)
    }
    loader_close_field_tokens = {
        token for row in loader_close_calls
        for token in _origin_field_tokens(row["receiver_origin"], "Lhro;", LM48)
    }
    loader_source_open_read_close_same_field_proven = bool(
        loader_source_field_tokens
        and loader_open_field_tokens.intersection(loader_source_field_tokens)
        and loader_read_field_tokens.intersection(loader_source_field_tokens)
        and loader_close_field_tokens.intersection(loader_source_field_tokens)
        and loader_open_field_tokens.intersection(loader_read_field_tokens)
        and loader_open_field_tokens.intersection(loader_close_field_tokens)
    )
    kro_loader_constructor_calls = [
        row for row in focused_call_sites
        if row["caller"]["owner"] == "Lkro;"
        and row["caller"]["method"] == "D"
        and row["callee"]["owner"] == "Lhro;"
        and row["callee"]["method"] == "<init>"
    ]
    loader_source_from_period_field_proven = False
    for call in kro_loader_constructor_calls:
        for argument in call["arguments"]:
            if argument["parameter_index"] != 2 or argument["type"] != LM48:
                continue
            if not _origin_field_tokens(argument["origin"], "Lkro;", LM48).intersection(period_source_field_tokens):
                continue
            if hro_lttt_source_argument_proven and hro_lttt_field_join_tokens:
                if ttt_source_field_tokens and ttt_source_open_read_close_same_field_proven:
                    loader_source_from_period_field_proven = True

    lyzt_q9j_field_tokens = {
        row["field_identity_token"]
        for row in focused_constructor_field_writes
        if row["method"]["owner"] == "Lyzt;"
        and row["receiver_is_this"]
        and row["field_type"] == "Lq9j;"
    }
    lyzt_q9j_callsites = [
        row for row in focused_call_sites
        if row["caller"]["owner"] == "Lyzt;"
        and row["callee"]["owner"] == "Lq9j;"
        and row["callee"]["method"] == "c"
    ]
    lyzt_q9j_receiver_tokens = {
        token for row in lyzt_q9j_callsites
        for token in _origin_field_tokens(row["receiver_origin"], "Lyzt;", "Lq9j;")
    }
    lyzt_q9j_field_join_tokens = sorted(
        lyzt_q9j_field_tokens.intersection(lyzt_q9j_receiver_tokens)
    )
    lyzt_constructor_callsites = [
        row for row in focused_call_sites
        if row["callee"]["owner"] == "Lyzt;"
        and row["callee"]["method"] == "<init>"
    ]
    lyzt_q9j_parameter_indices = {
        origin.get("parameter_index")
        for row in focused_constructor_field_writes
        if row["method"]["owner"] == "Lyzt;"
        and row["field_type"] == "Lq9j;"
        for origin in row["value_origin"]
        if origin.get("kind") == "METHOD_PARAMETER"
    }
    lyzt_q9j_constructor_argument_origins = [
        {
            "caller": row["caller"],
            "parameter_index": argument["parameter_index"],
            "origin": argument["origin"],
        }
        for row in lyzt_constructor_callsites
        for argument in row["arguments"]
        if argument["type"] == "Lq9j;"
        and argument["parameter_index"] in lyzt_q9j_parameter_indices
    ]
    lyzt_q9j_implementation_candidates = [
        origin
        for row in lyzt_q9j_constructor_argument_origins
        for origin in row["origin"]
        if origin.get("kind") == "NEW_INSTANCE"
        or (
            origin.get("kind") == "METHOD_RETURN"
            and origin.get("callee_signature", [None])[0] in ("Lal8;", "Lmro;")
        )
    ]

    ltmi_source_field_tokens = {
        row["field_identity_token"]
        for row in focused_constructor_field_writes
        if row["method"]["owner"] == "Ltmi;"
        and row["receiver_is_this"]
        and row["field_type"] == LT9J
    }
    ltmi_period_field_tokens = {
        row["field_identity_token"]
        for row in focused_constructor_field_writes
        if row["method"]["owner"] == "Ltmi;"
        and row["receiver_is_this"]
        and row["field_type"] == "Lv1j;"
    }
    ltmi_source_create_period_calls = [
        row for row in focused_call_sites
        if row["caller"]["owner"] == "Ltmi;"
        and row["caller"]["method"] == "i"
        and row["callee"]["owner"] == "Lt9j;"
        and row["callee"]["method"] == "o"
    ]
    ltmi_source_receiver_tokens = {
        token for row in ltmi_source_create_period_calls
        for token in _origin_field_tokens(row["receiver_origin"], "Ltmi;", LT9J)
    }
    ltmi_source_field_join_tokens = sorted(
        ltmi_source_field_tokens.intersection(ltmi_source_receiver_tokens)
    )
    ltmi_prepare_calls = [
        row for row in focused_call_sites
        if row["caller"]["owner"] == "Ltmi;"
        and row["caller"]["method"] == "i"
        and row["callee"]["owner"] == "Lv1j;"
        and row["callee"]["method"] == "k"
    ]
    ltmi_prepare_after_create_period_proven = any(
        _origin_has_method_return(
            row["receiver_origin"], "Lt9j;", "o", "(Lr9j;Lud8;J)Lv1j;"
        )
        for row in ltmi_prepare_calls
    )
    ltmi_constructor_callsites = [
        row for row in focused_call_sites
        if row["callee"]["owner"] == "Ltmi;"
        and row["callee"]["method"] == "<init>"
    ]

    lyzt_engine_field_tokens = {
        row["field_identity_token"]
        for row in focused_constructor_field_writes
        if row["method"]["owner"] == "Lyzt;"
        and row["receiver_is_this"]
        and row["field_type"] == "Lfxc;"
    }
    lyzt_m0_delegate_calls = [
        row for row in focused_call_sites
        if row["caller"]["owner"] == "Lyzt;"
        and row["caller"]["method"] == "M0"
        and row["callee"]["owner"] == "Ls93;"
        and row["callee"]["method"] == "M0"
    ]
    lyzt_source_engine_calls = [
        row for row in focused_call_sites
        if row["caller"]["owner"] == "Lyzt;"
        and row["caller"]["method"] in ("R0", "S0", "V0")
        and row["callee"]["owner"] == "Lfxc;"
        and row["callee"]["method"] in ("R0", "S0", "V0")
    ]
    lyzt_m0_engine_field_tokens = {
        token for row in lyzt_m0_delegate_calls
        for token in _origin_field_tokens(row["receiver_origin"], "Lyzt;", "Lfxc;")
    }
    lyzt_source_engine_field_tokens = {
        token for row in lyzt_source_engine_calls
        for token in _origin_field_tokens(row["receiver_origin"], "Lyzt;", "Lfxc;")
    }
    lyzt_same_engine_delegate_proven = bool(
        lyzt_engine_field_tokens
        and lyzt_engine_field_tokens.intersection(lyzt_m0_engine_field_tokens)
        and lyzt_engine_field_tokens.intersection(lyzt_source_engine_field_tokens)
        and lyzt_m0_engine_field_tokens.intersection(lyzt_source_engine_field_tokens)
    )
    lyzt_source_factory_calls = [
        row for row in focused_call_sites
        if row["caller"]["owner"] == "Lyzt;"
        and row["caller"]["method"] in ("y", "U")
        and row["callee"]["owner"] == "Lq9j;"
        and row["callee"]["method"] == "c"
    ]
    lyzt_source_factory_argument_is_setter_parameter = any(
        argument["type"] == WZI
        and any(
            origin.get("kind") == "METHOD_PARAMETER"
            and origin.get("parameter_index") == 0
            for origin in argument["origin"]
        )
        for row in lyzt_source_factory_calls
        for argument in row["arguments"]
    )

    lyto_lyzt_constructor_calls = [
        row for row in focused_call_sites
        if row["caller"]["owner"] == "Lyto;"
        and row["caller"]["method"] == "invoke"
        and row["callee"]["owner"] == "Lyzt;"
        and row["callee"]["method"] == "<init>"
    ]
    lyto_q9j_constructor_arguments = [
        argument
        for row in lyto_lyzt_constructor_calls
        for argument in row["arguments"]
        if argument["parameter_index"] == 3 and argument["type"] == "Lq9j;"
    ]
    lyto_lf5u_get_calls = [
        row for row in focused_call_sites
        if row["caller"]["owner"] == "Lyto;"
        and row["caller"]["method"] == "invoke"
        and row["callee"]["owner"] == "Lf5u;"
        and row["callee"]["method"] == "get"
    ]
    lyto_q9j_provider_get_matches = [
        {
            "provider_get_callsite": row,
            "lyzt_constructor_argument_register": argument["register"],
            "matching_method_return_origins": [
                origin for origin in argument["origin"]
                if origin.get("kind") == "METHOD_RETURN"
                and origin.get("callee_signature") == row.get("callee_signature")
                and origin.get("callsite_ordinal") == row.get("invoke_ordinal")
            ],
        }
        for row in lyto_lf5u_get_calls
        for argument in lyto_q9j_constructor_arguments
        if _origin_matches_callsite(argument["origin"], row)
    ]
    lyto_q9j_provider_field_tokens = {
        token
        for row in lyto_q9j_provider_get_matches
        for token in _origin_field_tokens(row["provider_get_callsite"]["receiver_origin"], "Lawc;", "Lf5u;")
    }
    lawc_provider_field_writes = [
        row for row in focused_constructor_field_writes
        if row["method"]["owner"] == "Lawc;"
        and row["field_type"] == "Lf5u;"
        and row["field_identity_token"] in lyto_q9j_provider_field_tokens
    ]
    lawc_constructor_delegation_calls = [
        row for row in focused_call_sites
        if row["caller"]["owner"] == "Lawc;"
        and row["caller"]["method"] == "<init>"
        and row["callee"]["owner"] == "Lawc;"
        and row["callee"]["method"] == "<init>"
    ]
    lawc_provider_field_parameter_joins = [
        {
            "field_identity_token": write["field_identity_token"],
            "field_parameter_index": origin.get("parameter_index"),
            "constructor_delegation_callsite": call,
            "constructor_argument_origin": argument["origin"],
        }
        for write in lawc_provider_field_writes
        for origin in write["value_origin"]
        if origin.get("kind") == "METHOD_PARAMETER"
        for call in lawc_constructor_delegation_calls
        for argument in call["arguments"]
        if argument["parameter_index"] == origin.get("parameter_index")
        and argument["type"] == "Lf5u;"
    ]
    lawc_provider_field_value_origins = [
        {
            "field_identity_token": row["field_identity_token"],
            "value_origin": row["value_origin"],
        }
        for row in lawc_provider_field_writes
    ]
    provider_value_origins = [
        origin
        for row in lawc_provider_field_parameter_joins
        for origin in row["constructor_argument_origin"]
    ]
    provider_class_candidates = sorted({
        origin.get("type")
        for origin in provider_value_origins
        if origin.get("kind") == "NEW_INSTANCE"
        and origin.get("type") in lf5u_implementors
    } | {
        origin.get("callee_signature", [None])[0]
        for origin in provider_value_origins
        if origin.get("kind") == "METHOD_RETURN"
        and origin.get("callee_signature", [None])[0] in lf5u_implementors
    })
    provider_get_method_traces = [
        row for row in focused_method_traces
        if row["method"]["owner"] in provider_class_candidates
        and row["method"]["method"] == "get"
    ]
    provider_q9j_return_candidates = sorted({
        origin.get("type")
        for method in provider_get_method_traces
        for site in method["body"].get("return_object_sites", [])
        for origin in site["origin"]
        if origin.get("kind") == "NEW_INSTANCE"
        and origin.get("type") in q9j_implementors
    } | {
        origin.get("callee_signature", [None])[0]
        for method in provider_get_method_traces
        for site in method["body"].get("return_object_sites", [])
        for origin in site["origin"]
        if origin.get("kind") == "METHOD_RETURN"
        and origin.get("callee_signature", [None])[0] in q9j_implementors
    })
    active_q9j_implementation_proven = bool(
        len(lyto_q9j_provider_get_matches) == 1
        and len(provider_class_candidates) == 1
        and len(provider_q9j_return_candidates) == 1
    )

    lal8_inner_factory_calls = [
        row for row in focused_call_sites
        if row["caller"]["owner"] == "Lal8;"
        and row["caller"]["method"] == "c"
        and row["callee"]["owner"] == "Lm98;"
        and row["callee"]["method"] == "i"
    ]
    lal8_inner_q9j_source_calls = [
        row for row in focused_call_sites
        if row["caller"]["owner"] == "Lal8;"
        and row["caller"]["method"] == "c"
        and row["callee"]["owner"] == "Lq9j;"
        and row["callee"]["method"] == "c"
    ]
    lal8_inner_factory_to_source_call_witnesses = [
        {
            "factory_lookup_callsite": factory_call,
            "source_factory_callsite": source_call,
            "same_inner_factory_return_object_proven": _origin_matches_callsite(
                source_call["receiver_origin"], factory_call
            ),
        }
        for factory_call in lal8_inner_factory_calls
        for source_call in lal8_inner_q9j_source_calls
        if _origin_matches_callsite(source_call["receiver_origin"], factory_call)
    ]
    lal8_lm98_field_tokens = {
        token for row in lal8_inner_factory_calls
        for token in _origin_field_tokens(row["receiver_origin"], "Lal8;", "Lm98;")
    }
    lal8_lm98_constructor_field_writes = [
        row for row in focused_constructor_field_writes
        if row["method"]["owner"] == "Lal8;"
        and row["field_type"] == "Lm98;"
        and row["field_identity_token"] in lal8_lm98_field_tokens
    ]
    lal8_lm98_field_value_origins = [
        {
            "field_identity_token": row["field_identity_token"],
            "value_origin": row["value_origin"],
        }
        for row in lal8_lm98_constructor_field_writes
    ]
    lai8_field_tokens_read_by_lal8 = {
        origin.get("field_identity_token")
        for row in lal8_lm98_constructor_field_writes
        for origin in row["value_origin"]
        if origin.get("kind") == "INSTANCE_FIELD_READ"
        and origin.get("field_owner") == "Lai8;"
        and origin.get("field_identity_token")
    }
    lai8_constructor_field_writes = [
        row for row in focused_constructor_field_writes
        if row["method"]["owner"] == "Lai8;"
        and row["field_identity_token"] in lai8_field_tokens_read_by_lal8
    ]
    lm98_method_traces = [
        row for row in focused_method_traces
        if row["method"]["owner"] == "Lm98;"
    ]
    lm98_lookup_method_traces = [
        row for row in lm98_method_traces
        if row["method"]["method"] == "i"
    ]
    lm98_constructor_field_writes = [
        row for row in focused_constructor_field_writes
        if row["method"]["owner"] == "Lm98;"
    ]
    lm98_lookup_return_origins = [
        {
            "method": row["method"],
            "return_object_sites": row["body"].get("return_object_sites", []),
            "field_accesses": row["body"].get("all_field_accesses", []),
            "calls": row["body"].get("all_call_targets", []),
        }
        for row in lm98_lookup_method_traces
    ]
    lal8_lnro_constructor_calls = [
        row for row in focused_call_sites
        if row["caller"]["owner"] == "Lal8;"
        and row["caller"]["method"] == "c"
        and row["callee"]["owner"] == "Lnro;"
        and row["callee"]["method"] == "<init>"
    ]
    lal8_lnro_factory_argument_origins = [
        argument["origin"]
        for row in lal8_lnro_constructor_calls
        for argument in row["arguments"]
        if argument["type"] == "Le48;"
    ]
    ls93_m0_return_wzi_fields = [
        origin
        for method in focused_method_traces
        if method["method"]["owner"] == "Ls93;" and method["method"]["method"] == "M0"
        for site in method["body"].get("return_object_sites", [])
        for origin in site["origin"]
        if origin.get("kind") == "INSTANCE_FIELD_READ" and origin.get("field_type") == WZI
    ]
    period_interface_methods = [
        row["method"] for row in focused_method_traces
        if row["method"]["owner"] == "Lv1j;"
    ]
    kc6_selector_field_tokens = {
        row["field_identity_token"]
        for method in focused_method_traces
        if method["method"]["owner"] == "Lkc6;" and method["method"]["method"] == "a"
        for row in method["body"].get("all_field_accesses", [])
        if row["field_owner"] == "Lkc6;" and row["field_type"] == "I" and row["operation"] == "READ"
    }
    kc6_selector_field_writes = [
        row for row in focused_primitive_field_writes
        if row["field_identity_token"] in kc6_selector_field_tokens
    ]
    kc6_factory_return_sites = [
        row for method in focused_method_traces
        if method["method"]["owner"] == "Lkc6;" and method["method"]["method"] == "a"
        for row in method["body"].get("return_object_sites", [])
    ]
    kc6_delegate_factory_calls = [
        row for row in focused_call_sites
        if row["caller"]["owner"] == "Lkc6;" and row["caller"]["method"] == "a"
        and row["callee"]["owner"] == "Le48;" and row["callee"]["method"] == "a"
    ]
    gdj_child_source_calls = [
        row for row in focused_call_sites
        if row["caller"]["owner"] == "Lgdj;" and row["caller"]["method"] == "o"
        and row["callee"]["owner"] == "Lt9j;" and row["callee"]["method"] == "o"
    ]
    gdj_child_lookup_calls = [
        row for row in focused_call_sites
        if row["caller"]["owner"] == "Lgdj;" and row["caller"]["method"] == "o"
        and row["callee"]["owner"] == "Lh5v;" and row["callee"]["method"] in ("b", "l")
    ]
    lh5v_implementation_methods = [
        row for row in focused_method_traces
        if row["method"]["owner"] in lh5v_implementors
    ]
    lc0n_implementation_methods = [
        row for row in focused_method_traces
        if row["method"]["owner"] in lc0n_implementors
    ]
    ls93_implementation_methods = [
        row for row in focused_method_traces
        if row["method"]["owner"] in ls93_implementors
    ]
    current_item_lh5v_calls = [
        row for row in focused_call_sites
        if row["caller"]["owner"] == "Ls93;" and row["caller"]["method"] == "M0"
        and row["callee"]["owner"] == "Lh5v;" and row["callee"]["method"] == "m"
    ]
    current_item_lg5v_writes = [
        row for row in focused_call_sites
        if row["callee"]["owner"] == "Lg5v;" and row["callee"]["method"] == "b"
        and row["caller"]["owner"] in lh5v_implementors
    ]
    current_item_source_e_calls = [
        row for row in focused_call_sites
        if row["callee"]["owner"] in ("Lnro;", "Lwxo;", "Lgdj;", "Lqc5;", "Lnc5;", "Lvus;")
        and row["callee"]["method"] == "e"
    ]
    lnro_wzi_constructor_field_tokens = sorted({
        row["field_identity_token"]
        for row in focused_constructor_field_writes
        if row["method"]["owner"] == "Lnro;" and row["field_type"] == WZI
    })
    lnro_e_method_traces = [
        row for row in focused_method_traces
        if row["method"]["owner"] == "Lnro;" and row["method"]["method"] == "e"
    ]
    period_engine_calls = [
        row for row in focused_call_sites if row["callee"]["owner"] == "Lv1j;"
    ]
    period_methods_calling_datasource = sorted({
        (row["caller"]["owner"], row["caller"]["method"])
        for row in period_datasource_calls
    })
    lnro_media_source_to_datasource_open_read_close_proven = bool(
        lnro_o_uses_stored_factory_field
        and factory_result_to_period_constructor
        and loader_source_from_period_field_proven
        and hro_lttt_source_argument_proven
        and hro_lttt_field_join_tokens
        and ttt_source_open_read_close_same_field_proven
    )
    period_to_datasource_prepare_boundary_proven = bool(
        lnro_media_source_to_datasource_open_read_close_proven
        and ltmi_prepare_after_create_period_proven
    )
    focused_trace = {
        "method_count": focused_method_count,
        "array_write_count": len(focused_array_writes),
        "array_write_overflow": focused_array_write_overflow,
        "array_writes": focused_array_writes,
        "primitive_field_writes": focused_primitive_field_writes,
        "primitive_field_write_overflow": focused_primitive_field_write_overflow,
        "branch_sites": focused_branch_sites,
        "raw_instruction_traces": focused_raw_instruction_traces,
        "switch_payloads": focused_switch_payloads,
        "constant_sites": focused_constant_sites,
        "primitive_return_value_sites": focused_return_value_sites,
        "method_overflow": focused_method_overflow,
        "methods": focused_method_traces,
        "callsite_count": focused_call_site_count,
        "callsite_overflow": focused_call_site_overflow,
        "callsites": focused_call_sites,
        "constructor_field_writes": focused_constructor_field_writes,
        "constructor_field_write_overflow": focused_constructor_field_write_overflow,
        "class_relations": focused_class_relations,
        "selected_item_identity": {
            "current_item_m0_callsites": [
                row for row in focused_call_sites
                if row["callee"]["method"] == "M0" and row["callee"]["return_type"] == WZI
            ],
            "setter_callsites": selected_item_setter_calls,
            "m0_to_setter_identity_witnesses": selected_item_m0_origin_calls,
            "same_player_receiver_witnesses": [
                {"m0_call": getter, "setter_call": setter}
                for getter in focused_call_sites
                if getter["callee"]["method"] == "M0" and getter["callee"]["return_type"] == WZI
                for setter in selected_item_setter_calls
                if getter["caller"]["owner"] == setter["caller"]["owner"]
                and getter["caller"]["method"] == setter["caller"]["method"]
                and json.dumps(getter["receiver_origin"], sort_keys=True) == json.dumps(setter["receiver_origin"], sort_keys=True)
            ],
            "selected_item_identity_proven": selected_item_identity_proven,
        },
        "factory_to_period": {
            "lnro_o_factory_callsites": lnro_o_factory_calls,
            "lnro_o_period_constructor_callsites": lnro_o_period_constructor_calls,
            "lnro_constructor_factory_field_join_tokens": sorted(lnro_factory_field_tokens),
            "lnro_o_factory_receiver_field_tokens": sorted(lnro_o_factory_receiver_field_tokens),
            "lnro_o_uses_constructor_stored_factory_field": lnro_o_uses_stored_factory_field,
            "factory_result_to_period_constructor_argument_proven": factory_result_to_period_constructor,
            "period_source_constructor_field_tokens": sorted(period_source_field_tokens),
            "period_source_datasource_callsites": period_datasource_calls,
            "period_source_receiver_field_tokens": sorted(period_datasource_receiver_tokens),
            "period_source_field_join_tokens": period_datasource_field_join_tokens,
            "period_open_callsites": period_open_calls,
            "period_read_callsites": period_read_calls,
            "period_close_callsites": period_close_calls,
            "period_source_open_read_close_same_field_proven": period_source_open_read_close_same_field_proven,
        },
        "loader_chain": {
            "kro_loader_constructor_callsites": kro_loader_constructor_calls,
            "hro_lttt_constructor_callsites": hro_lttt_constructor_calls,
            "hro_lttt_field_tokens": sorted(hro_lttt_field_tokens),
            "hro_lttt_receiver_field_tokens": sorted(hro_lttt_receiver_tokens),
            "hro_lttt_field_join_tokens": hro_lttt_field_join_tokens,
            "hro_to_lttt_open_callsites": hro_to_lttt_open_calls,
            "hro_lttt_source_argument_proven": hro_lttt_source_argument_proven,
            "ttt_source_constructor_field_tokens": sorted(ttt_source_field_tokens),
            "ttt_datasource_callsites": ttt_datasource_calls,
            "ttt_open_callsites": ttt_open_calls,
            "ttt_read_callsites": ttt_read_calls,
            "ttt_close_callsites": ttt_close_calls,
            "ttt_source_open_read_close_same_field_proven": ttt_source_open_read_close_same_field_proven,
            "loader_source_constructor_field_tokens": sorted(loader_source_field_tokens),
            "loader_datasource_callsites": loader_datasource_calls,
            "loader_receiver_field_tokens": sorted(loader_receiver_field_tokens),
            "loader_open_callsites": loader_open_calls,
            "loader_read_callsites": loader_read_calls,
            "loader_close_callsites": loader_close_calls,
            "loader_source_open_read_close_same_field_proven": loader_source_open_read_close_same_field_proven,
            "loader_source_from_period_field_proven": loader_source_from_period_field_proven,
            "lnro_media_source_to_datasource_open_read_close_proven": lnro_media_source_to_datasource_open_read_close_proven,
        },
        "player_engine": {
            "lyzt_engine_field_tokens": sorted(lyzt_engine_field_tokens),
            "lyzt_m0_delegate_callsites": lyzt_m0_delegate_calls,
            "lyzt_source_engine_callsites": lyzt_source_engine_calls,
            "lyzt_same_engine_delegate_proven": lyzt_same_engine_delegate_proven,
            "lyzt_source_factory_callsites": lyzt_source_factory_calls,
            "lyzt_source_factory_argument_is_setter_parameter": lyzt_source_factory_argument_is_setter_parameter,
            "ls93_m0_return_wzi_field_origins": ls93_m0_return_wzi_fields,
            "engine_related_method_count": len([
                row for row in focused_method_traces
                if row["method"]["owner"] in ("Lh5v;", "Lvqm;", "Liaj;", "Lexc;", "Lttt;")
            ]),
        },
        "active_factory": {
            "lyzt_q9j_field_tokens": sorted(lyzt_q9j_field_tokens),
            "lyzt_q9j_callsites": lyzt_q9j_callsites,
            "lyzt_q9j_receiver_field_tokens": sorted(lyzt_q9j_receiver_tokens),
            "lyzt_q9j_field_join_tokens": lyzt_q9j_field_join_tokens,
            "lyzt_constructor_callsites": lyzt_constructor_callsites,
            "lyzt_q9j_constructor_argument_origins": lyzt_q9j_constructor_argument_origins,
            "lyzt_q9j_implementation_candidates": lyzt_q9j_implementation_candidates,
        },
        "factory_injection": {
            "q9j_implementors": q9j_implementors,
            "lf5u_provider_implementors": lf5u_implementors,
            "lyto_lyzt_constructor_callsites": lyto_lyzt_constructor_calls,
            "lyto_q9j_constructor_argument_registers": [
                argument["register"] for argument in lyto_q9j_constructor_arguments
            ],
            "lyto_lf5u_get_callsites": lyto_lf5u_get_calls,
            "lyto_q9j_provider_get_matches": lyto_q9j_provider_get_matches,
            "lyto_q9j_provider_field_tokens": sorted(lyto_q9j_provider_field_tokens),
            "lawc_provider_field_writes": lawc_provider_field_writes,
            "lawc_constructor_delegation_calls": lawc_constructor_delegation_calls,
            "lawc_provider_field_parameter_joins": lawc_provider_field_parameter_joins,
            "lawc_provider_field_value_origins": lawc_provider_field_value_origins,
            "provider_value_origins": provider_value_origins,
            "provider_class_candidates": provider_class_candidates,
            "provider_get_method_traces": provider_get_method_traces,
            "provider_q9j_return_candidates": provider_q9j_return_candidates,
            "active_q9j_implementation_proven": active_q9j_implementation_proven,
            "active_q9j_factory_types": provider_q9j_return_candidates,
            "lal8_inner_factory_callsites": lal8_inner_factory_calls,
            "lal8_inner_q9j_source_callsites": lal8_inner_q9j_source_calls,
            "lal8_inner_factory_to_source_call_witnesses": lal8_inner_factory_to_source_call_witnesses,
            "lal8_lm98_field_tokens": sorted(lal8_lm98_field_tokens),
            "lal8_lm98_constructor_field_writes": lal8_lm98_constructor_field_writes,
            "lal8_lm98_field_value_origins": lal8_lm98_field_value_origins,
            "lai8_field_tokens_read_by_lal8": sorted(lai8_field_tokens_read_by_lal8),
            "lai8_constructor_field_writes": lai8_constructor_field_writes,
            "lm98_method_traces": lm98_method_traces,
            "lm98_lookup_return_origins": lm98_lookup_return_origins,
            "lm98_constructor_field_writes": lm98_constructor_field_writes,
            "lal8_lnro_constructor_callsites": lal8_lnro_constructor_calls,
            "lal8_lnro_factory_argument_origins": lal8_lnro_factory_argument_origins,
            "lal8_data_source_factory_constructors": [
                row for row in focused_call_sites
                if row["caller"]["owner"] == "Lal8;"
                and row["caller"]["method"] == "<init>"
                and row["callee"]["owner"] == "Lkc6;"
                and row["callee"]["method"] == "<init>"
            ],
            "lal8_data_source_factory_field_tokens": sorted({
                row["field_identity_token"]
                for row in focused_constructor_field_writes
                if row["method"]["owner"] == "Lal8;"
                and row["field_type"] == "Le48;"
            }),
            "lal8_data_source_factory_method_traces": [
                row for row in focused_method_traces if row["method"]["owner"] == "Lkc6;"
            ],
            "lal8_source_array_writes": [
                row for row in focused_array_writes
                if row["method"]["owner"] == "Lal8;" and row["method"]["method"] == "c"
            ],
            "lal8_inner_factory_lookup_input_origins": [
                argument["origin"]
                for row in lal8_inner_factory_calls
                for argument in row["arguments"]
                if argument["parameter_index"] == 0
            ],
            "lal8_scheme_selector_method_traces": [
                row for row in focused_method_traces
                if row["method"]["owner"] == "Lxkw;"
            ],
            "lal8_scheme_selector_constants": [
                row for row in focused_constant_sites
                if row["method"]["owner"] == "Lxkw;"
            ],
            "lal8_scheme_selector_return_values": [
                row for row in focused_return_value_sites
                if row["method"]["owner"] == "Lxkw;"
            ],
            "media_item_conversion_methods": [
                row for row in focused_method_traces
                if row["method"]["owner"] in ("Lwzi;", "Lezi;")
            ],
            "source_wrapper_methods": [
                row for row in focused_method_traces
                if row["method"]["owner"] in ("Lnro;", "Lwxo;", "Lgdj;", "Lqc5;", "Lnc5;", "Lvus;", "Lt9j;")
            ],
            "current_item_timeline_methods": [
                row for row in focused_method_traces
                if row["method"]["owner"] in ("Lg5v;", "Lh5v;")
            ],
            "lh5v_implementors": lh5v_implementors,
            "lc0n_implementors": lc0n_implementors,
            "ls93_implementors": ls93_implementors,
            "lt9j_implementors": lt9j_implementors,
            "lv4q_implementors": lv4q_implementors,
            "ls4q_implementors": ls4q_implementors,
            "lfor_implementors": lfor_implementors,
            "lh5v_implementation_methods": lh5v_implementation_methods,
            "lc0n_implementation_methods": lc0n_implementation_methods,
            "ls93_implementation_methods": ls93_implementation_methods,
            "current_item_lh5v_callsites": current_item_lh5v_calls,
            "current_item_lg5v_writes": current_item_lg5v_writes,
            "current_item_source_e_callsites": current_item_source_e_calls,
            "lnro_wzi_constructor_field_tokens": lnro_wzi_constructor_field_tokens,
            "lnro_e_method_traces": lnro_e_method_traces,
            "kc6_selector_field_tokens": sorted(kc6_selector_field_tokens),
            "kc6_selector_field_writes": kc6_selector_field_writes,
            "kc6_factory_return_sites": kc6_factory_return_sites,
            "kc6_delegate_factory_callsites": kc6_delegate_factory_calls,
            "gdj_child_source_callsites": gdj_child_source_calls,
            "gdj_child_lookup_callsites": gdj_child_lookup_calls,
            "gdj_registration_method_traces": [
                row for row in focused_method_traces
                if row["method"]["owner"] in ("Lfj6;", "Lgdj;")
            ],
            "gdj_registration_callsites": [
                row for row in focused_call_sites
                if row["caller"]["owner"] in ("Lfj6;", "Lgdj;")
                or row["callee"]["owner"] in ("Lfj6;", "Lgdj;")
            ],
            "gdj_child_mapping_array_writes": [
                row for row in focused_array_writes
                if row["method"]["owner"] in ("Lgdj;", "Lfj6;")
            ],
            "mime_registry_method_traces": [
                row for row in focused_method_traces
                if row["method"]["owner"] in ("Lai8;", "Ljr7;", "Lv6d;", "Lwk8;", "Lxk8;")
            ],
            "mime_registry_constants": [
                row for row in focused_constant_sites
                if row["method"]["owner"] in ("Lai8;", "Ljr7;", "Lv6d;", "Lwk8;", "Lxk8;")
            ],
            "active_data_source_factory_methods": [
                row for row in focused_method_traces
                if row["method"]["owner"] in ("Lya4;", "Lza4;", "Lk27;", "Llc6;", "Lkc6;")
            ],
            "active_data_source_factory_callsites": [
                row for row in focused_call_sites
                if row["caller"]["owner"] in ("Lya4;", "Lza4;", "Lk27;", "Llc6;", "Lkc6;")
                or row["callee"]["owner"] in ("Lya4;", "Lza4;", "Lk27;", "Llc6;", "Lkc6;")
            ],
            "kc6_packed_switch_payloads": [
                row for row in focused_switch_payloads
                if row["method"]["owner"] == "Lkc6;" and row["method"]["method"] == "a"
            ],
        },
        "period_adapter": {
            "ltmi_source_constructor_field_tokens": sorted(ltmi_source_field_tokens),
            "ltmi_period_constructor_field_tokens": sorted(ltmi_period_field_tokens),
            "ltmi_source_create_period_callsites": ltmi_source_create_period_calls,
            "ltmi_source_receiver_field_tokens": sorted(ltmi_source_receiver_tokens),
            "ltmi_source_field_join_tokens": ltmi_source_field_join_tokens,
            "ltmi_prepare_callsites": ltmi_prepare_calls,
            "ltmi_prepare_after_create_period_proven": ltmi_prepare_after_create_period_proven,
            "ltmi_constructor_callsites": ltmi_constructor_callsites,
        },
        "item_field_flow": {
            "field_writes": focused_item_field_writes,
            "m0_produced_field_tokens": sorted({
                row["field_identity_token"] for row in focused_item_field_writes
                if _origin_has_any_m0_method_return(row["value_origin"])
            }),
            "setter_consumed_field_tokens": sorted({
                origin.get("field_identity_token")
                for call in selected_item_setter_calls
                for argument in call["arguments"]
                for origin in argument["origin"]
                if origin.get("kind") == "INSTANCE_FIELD_READ"
                and origin.get("field_type") in (WZI, "Ljava/lang/Object;")
                and origin.get("field_identity_token")
            }),
            "m0_to_setter_same_field_candidates": sorted(
                {
                    row["field_identity_token"] for row in focused_item_field_writes
                    if _origin_has_any_m0_method_return(row["value_origin"])
                }.intersection({
                    origin.get("field_identity_token")
                    for call in selected_item_setter_calls
                    for argument in call["arguments"]
                    for origin in argument["origin"]
                    if origin.get("kind") == "INSTANCE_FIELD_READ"
                    and origin.get("field_type") in (WZI, "Ljava/lang/Object;")
                    and origin.get("field_identity_token")
                })
            ),
        },
        "datasource_wrapper": {
            "lga4_implements_le48": _is_assignable(relationships, "Lga4;", LE48),
            "lha4_implements_lm48": _is_assignable(relationships, "Lha4;", LM48),
            "lha4_implements_lv38": _is_assignable(relationships, "Lha4;", LV38),
            "lga4_to_ha4_constructor_callsites": lga4_ha4_constructor_calls,
            "ha4_constructor_field_tokens": sorted(ha4_source_field_tokens),
            "ha4_delegate_callsites": ha4_datasource_calls,
            "ha4_delegate_receiver_field_tokens": sorted(ha4_delegate_receiver_tokens),
            "ha4_delegate_field_join_tokens": ha4_delegate_field_join_tokens,
            "factory_result_to_ha4_delegate_field_proven": ha4_factory_parameter_to_delegate_proven,
        },
        "period_boundary": {
            "lnro_is_media_source_candidate": _is_assignable(relationships, LNRO, LT9J),
            "lnro_create_period_signature": ["Lnro;", "o", "(Lr9j;Lud8;J)Lv1j;"],
            "l_kro_implements_lv1j": _is_assignable(relationships, "Lkro;", "Lv1j;"),
            "lv1j_interface_methods": period_interface_methods,
            "lv1j_engine_callsites": period_engine_calls,
            "period_methods_calling_datasource": [
                {"owner": owner, "method": name}
                for owner, name in period_methods_calling_datasource
            ],
            "ltmi_prepare_after_create_period_proven": ltmi_prepare_after_create_period_proven,
            "loader_source_open_read_close_same_field_proven": loader_source_open_read_close_same_field_proven,
            "loader_source_from_period_field_proven": loader_source_from_period_field_proven,
            "lnro_media_source_to_datasource_open_read_close_proven": lnro_media_source_to_datasource_open_read_close_proven,
            "period_to_datasource_prepare_boundary_proven": period_to_datasource_prepare_boundary_proven,
            "decoder_facing_prepare_boundary_status": (
                "LNRO_YANDEX_SOURCE_CREATE_PERIOD_TO_MEDIA_PERIOD_PREPARE_AND_SAME_DATASOURCE_OPEN_READ_CLOSE_JOINED"
                if period_to_datasource_prepare_boundary_proven else
                "PERIOD_PREPARE_IDENTIFIED_LOADER_CHAIN_PARTIALLY_TRACED"
            ),
            "same_player_engine_delegate_for_m0_and_source_setter": lyzt_same_engine_delegate_proven,
        },
    }

    return {
        "verdict": "SIGNED_170GPR_LO4Y_C_CALLER_AND_WZI_PROVENANCE_CENSUS",
        "publisher_target": {
            "package": gpr.PKG,
            "version": gpr.VERSION,
            "version_code": gpr.CODE,
            "abi": gpr.ARCH,
            "publisher_signature_verified": True,
            "signed_split_count": 5,
            "official_signer_sha256": gpr.OFFICIAL_CERT_SHA256,
            "base_apk_sha256": "5ce6156efb40ae2c20db34eac6d7383568fdac5e4367137d8104320871b2716e",
        },
        "scan_coverage": {
            "signed_dex_count": dex_count,
            "defined_method_bodies_scanned": method_body_count,
            "target_definition_count": len(target_definitions),
            "all_defined_method_bodies_scanned": True,
            "direct_invoke_caller_census_complete": True,
            "method_handle_table_items_scanned": method_handle_target_count,
            "call_site_items_scanned": call_site_count,
        },
        "target_method": {
            "method": _safe_profile(TARGET),
            "access_flags": {
                "static": target_is_static,
                "final": target_is_final,
                "private": target_is_private,
                "abstract": target_is_abstract,
                "synthetic": bool(target_flags & 0x1000),
                "bridge": bool(target_flags & 0x40),
            },
            "class_flags": {
                "interface": bool(target_class_flags & 0x200),
                "final": bool(target_class_flags & 0x10),
            },
            "direct_parents": target_parents,
            "dispatch_assessment": (
                "STATIC_METHOD_NO_VIRTUAL_OR_INTERFACE_DISPATCH"
                if target_is_static else
                "PRIVATE_OR_FINAL_METHOD_NO_OVERRIDE_DISPATCH"
                if target_is_private or target_is_final else
                "VIRTUAL_DISPATCH_POSSIBLE; DIRECT_CALLS_AND_OVERRIDES_REQUIRE_SEPARATE_REVIEW"
            ),
            "wzi_parameter_register": target_wzi_register_index,
            "wzi_parameter_entry_contract": target_wzi_parameter,
            "body_instruction_count": len(target_body),
        },
        "direct_invoke_callers": direct_callers[:MAX_CALLERS],
        "direct_invoke_caller_count": len(direct_callers),
        "method_handle_paths": {
            "matching_method_handle_table_entries": matching_handle_count,
            "candidate_count": len(method_handle_callers),
            "candidate_callers": method_handle_callers[:MAX_CALLERS],
            "candidate_callers_truncated": len(method_handle_callers) > MAX_CALLERS,
            "actual_method_handle_invocation_proven": False,
        },
        "reflection_paths": {
            "candidate_count": len(reflection_candidates),
            "candidates": reflection_candidates[:MAX_REFLECTION_CANDIDATES],
            "candidates_truncated": len(reflection_candidates) > MAX_REFLECTION_CANDIDATES,
            "reflection_resolution_complete": False,
        },
        "wzi_model": {
            "class_defined": wzi_parent is not None,
            "direct_parents": list(wzi_parent[1]) if wzi_parent else [],
            "assignable_to_media3_mediaitem": _is_assignable(
                relationships, WZI, "Landroidx/media3/common/MediaItem;"
            ),
            "assignable_to_exoplayer2_mediaitem": _is_assignable(
                relationships, WZI, "Lcom/google/android/exoplayer2/MediaItem;"
            ),
            "own_field_type_kinds": sorted({field_type for _, field_type in wzi_field_refs}),
            "own_field_reference_count": len(wzi_field_refs),
            "field_read_counts": {
                field_type: sum(count for (owner, typ), count in wzi_field_reads.items()
                                if typ == field_type)
                for _, field_type in wzi_field_refs
            },
            "field_write_counts": {
                field_type: sum(count for (owner, typ), count in wzi_field_writes.items()
                                if typ == field_type)
                for _, field_type in wzi_field_refs
            },
            "classes_with_wzi_typed_fields": sorted(class_wzi_fields)[:MAX_TYPED_METHODS],
            "classes_with_wzi_typed_field_count": len(class_wzi_fields),
            "defined_methods": wzi_methods_sorted[:MAX_TYPED_METHODS],
            "defined_method_count": len(wzi_methods_sorted),
            "methods_with_wzi_parameter_or_return": typed_methods,
            "methods_with_wzi_parameter_or_return_count": len(wzi_method_refs),
            "wzi_typed_call_sites": typed_calls,
            "new_instance_site_count": len(wzi_new_instance_sites),
            "new_instance_sites": wzi_new_instance_sites[:MAX_TYPED_METHODS],
            "selected_current_track_identity_proven": False,
        },
        "source_object_origin": {
            "lo4y_d_definition": {
                "method": _safe_profile(LO4Y_D),
                "static": bool(lo4y_d_flags & 0x8),
                "final": bool(lo4y_d_flags & 0x10),
                "abstract": bool(lo4y_d_flags & 0x400),
            },
            "lo4y_d_producer": lo4y_d_summary,
            "lo4y_d_direct_caller_count": len(lo4y_d_callers),
            "lo4y_d_direct_callers": lo4y_d_callers[:MAX_CALLERS],
            "llky_coroutine_class": {
                "class_defined": llky_parent is not None,
                "direct_parents": list(llky_parent[1]) if llky_parent else [],
                "field_type_kinds": llky_field_types,
                "field_reference_count": len(llky_field_refs),
                "defined_methods": llky_defined_methods[:MAX_TYPED_METHODS],
                "defined_method_count": len(llky_defined_methods),
                "constructor_field_writes_from_this": llky_constructor_writes,
                "invoke_suspend_field_reads": llky_invoke_suspend_reads,
                "constructor_to_invoke_suspend_same_field_slots": llky_capture_join_slots,
                "constructor_to_invoke_suspend_same_field_tokens": llky_capture_join_tokens,
                "constructor_field_slot_count": len(llky_constructor_slots),
                "invoke_suspend_field_slot_count": len(llky_invoke_suspend_slots),
                "constructor_callers_with_ljgv_argument": llky_constructor_callers[:MAX_CALLERS],
                "constructor_caller_count": len(llky_constructor_callers),
            },
            "ljgv_model": {
                "class_defined": ljgv_parent is not None,
                "direct_parents": list(ljgv_parent[1]) if ljgv_parent else [],
                "assignable_to_media3_mediaitem": _is_assignable(
                    relationships, LJGV, "Landroidx/media3/common/MediaItem;"
                ),
                "assignable_to_exoplayer2_mediaitem": _is_assignable(
                    relationships, LJGV, "Lcom/google/android/exoplayer2/MediaItem;"
                ),
                "field_type_kinds": ljgv_field_types,
                "field_reference_count": len(ljgv_field_refs),
                "defined_methods": ljgv_defined_methods[:MAX_TYPED_METHODS],
                "defined_method_count": len(ljgv_defined_methods),
                "constructor_writes_to_lw010_field": ljgv_constructor_writes,
                "constructor_callers_with_lw010_argument": ljgv_constructor_callers[:MAX_CALLERS],
                "constructor_caller_count": len(ljgv_constructor_callers),
                "lw010_field_slots_read_by_lo4y_d": lo4y_d_lw010_read_slots,
                "constructor_to_lo4y_d_same_lw010_field_slots": ljgv_lw010_field_join_slots,
                "constructor_to_lo4y_d_same_lw010_field_tokens": ljgv_lw010_field_join_tokens,
                "methods_with_ljgv_parameter_or_return": ljgv_typed_methods,
                "methods_with_ljgv_parameter_or_return_count": len(ljgv_method_refs),
                "ljgv_typed_call_sites": ljgv_typed_calls,
            },
            "selected_current_track_identity_proven": False,
        },
        "lk77_suspending_source": {
            "class_defined": lk77_parent is not None,
            "direct_parents": list(lk77_parent[1]) if lk77_parent else [],
            "field_type_kinds": lk77_field_types,
            "field_reference_count": len(lk77_field_refs),
            "defined_methods": lk77_defined_methods[:MAX_TYPED_METHODS],
            "defined_method_count": len(lk77_defined_methods),
            "suspend_method_definition_count": len(lk77_w_definitions),
            "suspend_method_definitions": [
                {
                    "method": _safe_profile(triple),
                    "static": bool(flags & 0x8),
                    "final": bool(flags & 0x10),
                }
                for _, triple, flags, _ in lk77_w_definitions
            ],
            "suspend_method_bodies": lk77_w_summaries,
            "direct_callers": lk77_w_callers[:MAX_CALLERS],
            "direct_caller_count": len(lk77_w_callers),
            "callable_parameter_descriptors": lk77_w_parameter_descriptors,
            "callable_parameter_indices": lk77_w_callable_parameter_indices,
            "llky_relevant_direct_callers": lk77_w_llky_callers,
            "llky_relevant_caller_count": len(lk77_w_llky_callers),
            "lambda_candidate_classes": sorted(lambda_candidate_classes),
            "lambda_candidate_class_info": lambda_candidate_class_info,
            "lambda_capture_field_origins": lambda_capture_field_origins,
            "lambda_capture_field_writes": lambda_capture_field_writes[:MAX_CALLERS],
            "lambda_producer_methods": [list(x) for x in sorted(lambda_producer_methods)],
            "lambda_producer_summaries": lambda_producer_summaries[:80],
            "lambda_class_summaries": lambda_class_summaries[:120],
            "lambda_constructor_field_writes": lambda_constructor_writes[:200],
            "lambda_constructor_callers": lambda_constructor_callers[:MAX_CALLERS],
            "lambda_constructor_callers_for_llky": lambda_constructor_callers_for_llky[:120],
        },
        "source_adapter_boundary": {
            "hierarchy_census": hierarchy_census,
            "lnro_is_yandex_media_source_descendant": _is_assignable(relationships, LNRO, LT9J),
            "lha4_is_yandex_data_source_descendant": _is_assignable(relationships, LHA4, LV38),
            "yandex_source_hierarchy_method_count": source_hierarchy_method_count,
            "yandex_source_hierarchy_methods": source_hierarchy_methods,
            "public_source_api_call_count": sum(source_api_call_counts.values()),
            "public_source_api_call_overflow": source_api_call_overflow,
            "public_source_api_call_counts": source_api_counts,
            "public_source_api_calls": source_api_calls,
            "player_hierarchy_method_count": player_hierarchy_method_count,
            "player_hierarchy_methods": player_hierarchy_methods,
            "player_interface_method_refs": [
                _safe_profile(method) for method in player_interface_method_refs
            ],
            "player_noarg_void_method_definitions": player_noarg_void_method_defs,
            "player_contract_call_count": sum(player_contract_call_counts.values()),
            "player_contract_call_overflow": player_contract_call_overflow,
            "player_contract_call_counts": player_contract_call_counts_sorted,
            "player_contract_calls": player_contract_calls,
            "player_source_setter_calls": player_source_setter_calls,
            "player_current_item_calls": player_current_item_calls,
            "source_item_match_calls": source_item_match_calls,
            "player_noarg_void_calls": player_noarg_void_calls,
            "source_signature_method_definition_count": len(source_signature_method_defs),
            "source_signature_method_definitions": source_signature_method_defs,
            "source_api_field_reference_count": len(source_api_field_refs),
            "source_api_field_references": [
                {"field_owner": owner, "field_type": field_type}
                for owner, field_type in sorted(source_api_field_refs)[:800]
            ],
        },
        "focused_trace": focused_trace,
        "factory_to_datasource": {
            "lnro_class_defined": relationships.get(LNRO) is not None,
            "lnro_direct_parents": list(relationships.get(LNRO)[1]) if relationships.get(LNRO) else [],
            "lnro_assignable_to_media3_media_source": _is_assignable(relationships, LNRO, MEDIA3_MEDIA_SOURCE),
            "lnro_assignable_to_exoplayer2_media_source": _is_assignable(relationships, LNRO, EXO2_MEDIA_SOURCE),
            "lha4_class_defined": relationships.get(LHA4) is not None,
            "lha4_direct_parents": list(relationships.get(LHA4)[1]) if relationships.get(LHA4) else [],
            "lha4_assignable_to_media3_data_source": _is_assignable(relationships, LHA4, MEDIA3_DATA_SOURCE),
            "lha4_assignable_to_exoplayer2_data_source": _is_assignable(relationships, LHA4, EXO2_DATA_SOURCE),
            "lga4_assignable_to_le48": _is_assignable(relationships, LGA4, LE48),
            "lm48_assignable_to_le48": _is_assignable(relationships, LM48, LE48),
            "le93_direct_parents": list(relationships.get(LE93)[1]) if relationships.get(LE93) else [],
            "le93_assignable_to_media3_media_source": _is_assignable(relationships, LE93, MEDIA3_MEDIA_SOURCE),
            "lm48_direct_parents": list(relationships.get(LM48)[1]) if relationships.get(LM48) else [],
            "lm48_assignable_to_media3_data_source": _is_assignable(relationships, LM48, MEDIA3_DATA_SOURCE),
            "lt9j_direct_parents": list(relationships.get(LT9J)[1]) if relationships.get(LT9J) else [],
            "lt9j_assignable_to_media3_media_source": _is_assignable(relationships, LT9J, MEDIA3_MEDIA_SOURCE),
            "lgyi_direct_parents": list(relationships.get(LGYI)[1]) if relationships.get(LGYI) else [],
            "lgyi_methods": lgyi_method_summaries[:100],
            "lgyi_player_invokes": lgyi_player_invokes[:MAX_CALLERS],
            "lgyi_t0_callers": lgyi_t0_callers[:MAX_CALLERS],
            "lnro_methods": lnro_method_summaries[:120],
            "lnro_constructor_field_writes": lnro_constructor_field_writes,
            "lnro_factory_field_reads": lnro_factory_field_reads,
            "lnro_factory_field_join_tokens": lnro_factory_field_join_tokens,
            "lnro_factory_invokes": lnro_factory_invokes[:MAX_CALLERS],
            "lnro_factory_invokes_using_stored_field": lnro_factory_invokes_using_stored_field,
            "lnro_constructor_callers": lnro_constructor_callers[:MAX_CALLERS],
            "lnro_constructor_caller_count": len(lnro_constructor_callers),
            "factory_implementor_count": hierarchy_census["yandex_datasource_factory_base"]["assignable_descendant_count"],
            "factory_implementors": hierarchy_census["yandex_datasource_factory_base"]["assignable_descendants"],
            "lga4_lha4_method_traces": candidate_method_traces[:160],
            "lga4_factory_calls": lga4_factory_calls[:MAX_CALLERS],
            "factory_hierarchy_method_count": factory_hierarchy_method_count,
            "factory_hierarchy_methods": factory_hierarchy_methods,
            "factory_interface_method_refs": [
                _safe_profile(method) for method in factory_interface_method_refs
            ],
            "factory_contract_call_count": sum(factory_contract_call_counts.values()),
            "factory_contract_call_overflow": factory_contract_call_overflow,
            "factory_contract_call_counts": factory_contract_call_counts_sorted,
            "factory_contract_calls": factory_contract_calls,
            "factory_implementor_call_sites": factory_implementor_call_sites,
            "factory_constructor_calls": factory_constructor_calls,
            "factory_producer_method_count": factory_producer_method_count,
            "factory_producer_methods": factory_producer_methods,
            "player_source_calls": player_source_calls[:MAX_CALLERS],
            "player_source_call_count": len(player_source_calls),
        },
        "uri_resolution": {
            "lw4y_z_definition_count": len(lw4y_z_definitions),
            "lw4y_z_definition": {
                "method": _safe_profile(LW4Y_Z),
                "static": bool(lw4y_z_definitions and (lw4y_z_definitions[0][1] & 0x8)),
            },
            "lw4y_z_direct_callers": lw4y_z_callers[:MAX_CALLERS],
            "lw4y_z_direct_caller_count": len(lw4y_z_callers),
            "lw4y_z_body": lw4y_z_summary,
            "lglz_model": {
                "class_defined": lglz_parent is not None,
                "direct_parents": list(lglz_parent[1]) if lglz_parent else [],
                "field_type_kinds": lglz_field_types,
                "field_reference_count": len(lglz_field_refs),
                "defined_methods": lglz_defined_methods[:MAX_TYPED_METHODS],
                "defined_method_count": len(lglz_defined_methods),
            },
            "llky_coroutine_capture": {
                "constructor_field_writes": llky_all_constructor_writes,
                "invoke_suspend_field_reads": llky_all_invoke_suspend_reads,
                "constructor_to_invoke_suspend_same_field_tokens": llky_all_capture_join_tokens,
                "fields_used_by_lambda_constructor": llky_fields_used_by_lambda_constructor,
                "constructor_callers": llky_all_constructor_callers[:MAX_CALLERS],
                "constructor_caller_count": len(llky_all_constructor_callers),
                "invoke_suspend_type_operations": (
                    llky_invoke_suspend_body["type_operations"] if llky_invoke_suspend_body else []
                ),
                "invoke_suspend_return_sites": (
                    llky_invoke_suspend_body["return_object_sites"] if llky_invoke_suspend_body else []
                ),
                "invoke_suspend_focus_calls": (
                    llky_invoke_suspend_body["focus_call_targets"] if llky_invoke_suspend_body else []
                ),
            },
        },
        "lw010_track_candidate": {
            "class_defined": lw010_parent is not None,
            "direct_parents": list(lw010_parent[1]) if lw010_parent else [],
            "assignable_to_media3_mediaitem": _is_assignable(
                relationships, LW010, "Landroidx/media3/common/MediaItem;"
            ),
            "assignable_to_exoplayer2_mediaitem": _is_assignable(
                relationships, LW010, "Lcom/google/android/exoplayer2/MediaItem;"
            ),
            "field_type_kinds": lw010_field_types,
            "field_reference_count": len(lw010_field_refs),
            "defined_methods": lw010_defined_methods[:MAX_TYPED_METHODS],
            "defined_method_count": len(lw010_defined_methods),
            "methods_with_lw010_parameter_or_return": lw010_typed_methods,
            "methods_with_lw010_parameter_or_return_count": len(lw010_method_refs),
            "lw010_typed_call_sites": lw010_typed_calls,
        },
        "proof_limits": {
            "direct_invoke_callers_complete_for_all_six_signed_dex": True,
            "method_handle_and_invoke_custom_scan_complete": True,
            "reflection_candidates_are_heuristic_not_exhaustive": True,
            "all_coroutine_runtime_dispatch_proven": False,
            "selected_track_or_mediaitem_identity_proven": False,
            "active_playback_invocation_proven": False,
            "factory_to_datasource_identity_proven": False,
            "pre_decoder_prepare_boundary_proven": False,
            "media3_source_adapter_found": False,
            "active_yandex_q9j_router_factory_proven": active_q9j_implementation_proven,
            "lnro_branch_factory_to_datasource_open_read_close_proven": lnro_media_source_to_datasource_open_read_close_proven,
            "lnro_branch_period_prepare_boundary_proven": period_to_datasource_prepare_boundary_proven,
            "lal8_inner_factory_to_source_call_proven": bool(lal8_inner_factory_to_source_call_witnesses),
            "yandex_source_period_contract_proven": bool(
                lnro_media_source_to_datasource_open_read_close_proven
                and ltmi_prepare_after_create_period_proven
            ),
            "hook_callsite_selected": False,
        },
        "handling": {
            "publisher_apk_or_xapk_uploaded": False,
            "publisher_dex_bytes_uploaded": False,
            "only_sanitized_json_retained": True,
            "binary_inputs_deleted_after_audit": True,
            "owner_phone_touched": False,
            "celikom_runtime_changed": False,
        },
    }


def run(report_path: Path):
    if os.environ.get("GITHUB_ACTIONS") != "true":
        raise RuntimeError("SIGNED_PUBLISHER_CI_ONLY")
    gpr.sdk_tool = _sdk_tool
    with tempfile.TemporaryDirectory(prefix="celikom-170gpr-lo4y-census-") as raw_temp:
        temp = Path(raw_temp)
        xapk = temp / "yandex-music-2026-10-3-170gpr-arm64.xapk"
        split_dir = temp / "verified-splits"
        with contextlib.redirect_stdout(_Capture()):
            url = gpr.metadata()
        xapk_bytes, xapk_sha256, xapk_sha1 = gpr.download(url, xapk)
        if (
            xapk_bytes != gpr.EXPECTED_XAPK_BYTES
            or xapk_sha1 != gpr.EXPECTED_XAPK_SHA1
            or xapk_sha256 != EXPECTED_XAPK_SHA256
        ):
            raise ValueError("PINNED_ARM64_XAPK_IDENTITY_MISMATCH")
        split_paths, _publisher = _extract_and_verify_all_splits(xapk, split_dir)
        report = _scan_signed_splits(split_paths)
        report["publisher_target"]["xapk_sha256"] = xapk_sha256
        report["publisher_target"]["xapk_sha1"] = xapk_sha1
        report["publisher_target"]["xapk_bytes"] = xapk_bytes

    report_path.parent.mkdir(parents=True, exist_ok=True)
    report_path.write_text(
        json.dumps(report, sort_keys=True, ensure_ascii=False, indent=2) + "\n",
        encoding="utf-8",
    )
    return report


class _Capture:
    def write(self, value):
        return len(value)

    def flush(self):
        return None


def main():
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--report", required=True, type=Path)
    args = parser.parse_args()
    report = run(args.report)
    print(json.dumps({
        "verdict": report["verdict"],
        "scan_coverage": report["scan_coverage"],
        "direct_invoke_caller_count": len(report["direct_invoke_callers"]),
        "method_handle_path_count": len(report["method_handle_paths"]["candidate_callers"]),
        "reflection_candidate_count": report["reflection_paths"]["candidate_count"],
        "wzi_defined_method_count": report["wzi_model"]["defined_method_count"],
        "lo4y_d_callers": report["source_object_origin"]["lo4y_d_direct_caller_count"],
        "lk77_w_callers": report["lk77_suspending_source"]["direct_caller_count"],
        "llky_relevant_lk77_w_callers": report["lk77_suspending_source"]["llky_relevant_caller_count"],
        "lambda_candidate_classes": len(report["lk77_suspending_source"]["lambda_candidate_classes"]),
        "lambda_llky_constructor_callers": len(report["lk77_suspending_source"]["lambda_constructor_callers_for_llky"]),
        "uri_resolution_callers": report["uri_resolution"]["lw4y_z_direct_caller_count"],
        "lnro_factory_field_joins": len(report["factory_to_datasource"]["lnro_factory_field_join_tokens"]),
        "lnro_factory_invokes_using_stored_field": len(report["factory_to_datasource"]["lnro_factory_invokes_using_stored_field"]),
        "player_source_calls": report["factory_to_datasource"]["player_source_call_count"],
        "lgyi_player_invokes": len(report["factory_to_datasource"]["lgyi_player_invokes"]),
        "lgyi_t0_callers": len(report["factory_to_datasource"]["lgyi_t0_callers"]),
        "yandex_media_source_descendants": report["source_adapter_boundary"]["hierarchy_census"]["yandex_media_source_base"]["assignable_descendant_count"],
        "yandex_data_source_descendants": report["source_adapter_boundary"]["hierarchy_census"]["yandex_data_source_base"]["assignable_descendant_count"],
        "media3_media_source_implementors": report["source_adapter_boundary"]["hierarchy_census"]["media3_media_source"]["assignable_descendant_count"],
        "media3_data_source_implementors": report["source_adapter_boundary"]["hierarchy_census"]["media3_data_source"]["assignable_descendant_count"],
        "media3_player_implementors": report["source_adapter_boundary"]["hierarchy_census"]["media3_player"]["assignable_descendant_count"],
        "media3_exoplayer_implementors": report["source_adapter_boundary"]["hierarchy_census"]["media3_exoplayer"]["assignable_descendant_count"],
        "yandex_player_base_descendants": report["source_adapter_boundary"]["hierarchy_census"]["yandex_player_base"]["assignable_descendant_count"],
        "yandex_factory_implementors": report["factory_to_datasource"]["factory_implementor_count"],
        "player_hierarchy_methods": report["source_adapter_boundary"]["player_hierarchy_method_count"],
        "player_interface_method_refs": report["source_adapter_boundary"]["player_interface_method_refs"],
        "player_contract_call_count": report["source_adapter_boundary"]["player_contract_call_count"],
        "player_source_setter_calls": report["source_adapter_boundary"]["player_source_setter_calls"][:120],
        "player_current_item_calls": report["source_adapter_boundary"]["player_current_item_calls"][:120],
        "source_item_match_calls": report["source_adapter_boundary"]["source_item_match_calls"][:120],
        "player_noarg_void_method_definitions": report["source_adapter_boundary"]["player_noarg_void_method_definitions"][:160],
        "player_noarg_void_calls": report["source_adapter_boundary"]["player_noarg_void_calls"][:160],
        "factory_hierarchy_method_count": report["factory_to_datasource"]["factory_hierarchy_method_count"],
        "factory_implementor_call_count": len(report["factory_to_datasource"]["factory_implementor_call_sites"]),
        "factory_constructor_call_count": len(report["factory_to_datasource"]["factory_constructor_calls"]),
        "factory_producer_method_count": report["factory_to_datasource"]["factory_producer_method_count"],
        "factory_hierarchy_methods": report["factory_to_datasource"]["factory_hierarchy_methods"][:120],
        "factory_contract_call_count": report["factory_to_datasource"]["factory_contract_call_count"],
        "factory_contract_calls": report["factory_to_datasource"]["factory_contract_calls"][:120],
        "factory_implementor_call_sites": report["factory_to_datasource"]["factory_implementor_call_sites"][:120],
        "factory_constructor_calls": report["factory_to_datasource"]["factory_constructor_calls"][:120],
        "factory_producer_methods": report["factory_to_datasource"]["factory_producer_methods"],
        "source_api_call_count": report["source_adapter_boundary"]["public_source_api_call_count"],
        "source_signature_methods": report["source_adapter_boundary"]["source_signature_method_definition_count"],
        "yandex_source_hierarchy_methods": report["source_adapter_boundary"]["yandex_source_hierarchy_method_count"],
        "lnro_constructor_callers": report["factory_to_datasource"]["lnro_constructor_caller_count"],
        "lga4_factory_calls": len(report["factory_to_datasource"]["lga4_factory_calls"]),
        "llky_uri_field_joins": len(report["uri_resolution"]["llky_coroutine_capture"]["constructor_to_invoke_suspend_same_field_tokens"]),
        "llky_capture_field_joins": len(report["source_object_origin"]["llky_coroutine_class"]["constructor_to_invoke_suspend_same_field_slots"]),
        "ljgv_lw010_field_joins": len(report["source_object_origin"]["ljgv_model"]["constructor_to_lo4y_d_same_lw010_field_slots"]),
        "ljgv_is_media3_mediaitem": report["source_object_origin"]["ljgv_model"]["assignable_to_media3_mediaitem"],
        "lw010_is_media3_mediaitem": report["lw010_track_candidate"]["assignable_to_media3_mediaitem"],
        "selected_current_track_identity_proven": report["focused_trace"]["selected_item_identity"]["selected_item_identity_proven"],
        "focused_method_count": report["focused_trace"]["method_count"],
        "focused_method_overflow": report["focused_trace"]["method_overflow"],
        "focused_callsite_count": report["focused_trace"]["callsite_count"],
        "focused_callsite_overflow": report["focused_trace"]["callsite_overflow"],
        "factory_result_to_period_constructor_argument_proven": report["focused_trace"]["factory_to_period"]["factory_result_to_period_constructor_argument_proven"],
        "period_source_open_read_close_same_field_proven": report["focused_trace"]["factory_to_period"]["period_source_open_read_close_same_field_proven"],
        "hook_callsite_selected": False,
        "report_path": str(args.report),
    }, sort_keys=True, ensure_ascii=False))
    return 0


if __name__ == "__main__":
    try:
        raise SystemExit(main())
    except (RuntimeError, ValueError, OSError, DexError, zipfile.BadZipFile) as exc:
        print(json.dumps({
            "verdict": "SIGNED_170GPR_LO4Y_C_CALLER_CENSUS_INCOMPLETE",
            "error_class": type(exc).__name__,
            "error": str(exc)[:160],
            "hook_callsite_selected": False,
            "selected_current_track_identity_proven": False,
        }, sort_keys=True))
        raise SystemExit(2)
