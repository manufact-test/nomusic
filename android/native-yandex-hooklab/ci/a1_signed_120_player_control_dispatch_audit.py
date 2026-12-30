#!/usr/bin/env python3
"""Read-only, privacy-bounded control-dispatch census for signed Yandex #120.

The obfuscated Player interface is discovered from the stable ExoPlayer
interface ancestry at runtime. No vendor class/method names, descriptors,
DEX bytes, offsets, identifiers, media values or URLs leave ephemeral CI.
Direct DEX calls are static candidates, never proof of runtime dispatch or
the currently selected Player receiver.
"""
from __future__ import annotations

from collections import Counter, defaultdict
import hashlib
import json
import os
from pathlib import Path
import re
import struct
import tempfile
import zipfile

from a1_private_push_dex_method import Dex, EXPECTED_LEN, EXPECTED_SHA, uleb
from a1_private_dex_flow import decode_instructions, FlowDecodeError, INVOKE_METHOD
from uptodown_2025_gpr_ephemeral_verify import unbundle_candidate, verify_split_set

EXOPLAYER_OWNER = "Landroidx/media3/exoplayer/ExoPlayer;"
PLATFORM_SESSION = "Landroid/media/session/MediaSession;"
MEDIA3_SESSION = "Landroidx/media3/session/MediaSession;"
PLATFORM_CALLBACK = "Landroid/media/session/MediaSession$Callback;"
MEDIA3_CALLBACK = "Landroidx/media3/session/MediaSession$Callback;"
PLATFORM_TRANSPORT_OWNER = "Landroid/media/session/MediaController$TransportControls;"
MEDIA3_TRANSPORT_OWNER = "Landroidx/media3/session/MediaController;"
PLATFORM_TRANSPORT_ACTIONS = {
    "play": "PLAY_RESUME",
    "pause": "PAUSE",
    "seekTo": "SEEK",
    "skipToNext": "NEXT",
    "skipToPrevious": "PREVIOUS",
}
MEDIA3_TRANSPORT_ACTIONS = {
    "play": "PLAY_RESUME",
    "pause": "PAUSE",
    "seekTo": "SEEK",
    "seekToNextMediaItem": "NEXT",
    "seekToPreviousMediaItem": "PREVIOUS",
}
NAMED_CONTROL_ACTIONS = {
    "play": "PLAY_RESUME",
    "pause": "PAUSE",
    "resume": "RESUME",
    "setPlayWhenReady": "PLAY_STATE_SETTER",
    "seekTo": "SEEK",
    "seekToDefaultPosition": "SEEK_DEFAULT",
    "seekToNext": "NEXT",
    "seekToNextMediaItem": "NEXT",
    "seekToPrevious": "PREVIOUS",
    "seekToPreviousMediaItem": "PREVIOUS",
    "skipToNext": "NEXT",
    "skipToPrevious": "PREVIOUS",
    "fastForward": "FAST_FORWARD",
    "rewind": "REWIND",
}

CALLBACK_ACTIONS = {
    "onPlay": "PLAY_RESUME",
    "onPause": "PAUSE",
    "onSeekTo": "SEEK",
    "onSkipToNext": "NEXT",
    "onSkipToPrevious": "PREVIOUS",
}
UI_LISTENER_ROOTS = (
    "Landroid/view/View$OnClickListener;",
    "Landroid/view/View$OnLongClickListener;",
    "Landroid/view/View$OnTouchListener;",
    "Landroid/widget/AdapterView$OnItemClickListener;",
    "Landroid/view/MenuItem$OnMenuItemClickListener;",
)
KOTLIN_CALLBACK_ROOTS = tuple(
    "Lkotlin/jvm/functions/Function%d;" % n for n in range(6)
) + (
    "Lkotlin/coroutines/jvm/internal/SuspendLambda;",
    "Lkotlin/coroutines/jvm/internal/ContinuationImpl;",
)
MAX_DEX = 32
MAX_CODE_BODIES = 300000
MAX_CLASS_INTERFACES = 1024
MAX_PROTO_PARAMETERS = 255
MAX_DIRECT_CALLERS_PER_ACTION = 128
CONTROL_METHOD_NAMES = {"play", "pause", "resume", "setPlayWhenReady", "seekTo", "seekToDefaultPosition", "seekToNext", "seekToNextMediaItem", "seekToPrevious", "seekToPreviousMediaItem"}
MAX_GRAPH_NODES_PER_DEPTH = 64
MAX_GLOBAL_GRAPH_NODES_PER_DEPTH = 512
MAX_GLOBAL_GRAPH_REACHABILITY_DEPTH = 8
MAX_INTERFACE_IMPLEMENTORS_PER_CALLSITE = 64


def _proto_descriptor(dex, proto_index):
    proto_count, proto_off = struct.unpack_from("<II", dex.data, 72)
    if proto_index < 0 or proto_index >= proto_count:
        raise ValueError("PROTO_INDEX")
    if proto_off + proto_count * 12 > len(dex.data):
        raise ValueError("PROTO_TABLE_BOUND")
    _shorty, return_index, parameters_off = struct.unpack_from(
        "<III", dex.data, proto_off + proto_index * 12
    )
    parameters = []
    if parameters_off:
        if parameters_off + 4 > len(dex.data):
            raise ValueError("PROTO_PARAMETERS_BOUND")
        count = struct.unpack_from("<I", dex.data, parameters_off)[0]
        if count > MAX_PROTO_PARAMETERS or parameters_off + 4 + count * 2 > len(dex.data):
            raise ValueError("PROTO_PARAMETER_COUNT_BOUND")
        for index in range(count):
            type_index = struct.unpack_from(
                "<H", dex.data, parameters_off + 4 + index * 2
            )[0]
            parameters.append(dex.type(type_index))
    return "(" + "".join(parameters) + ")" + dex.type(return_index)


def _class_relations(dex):
    relations = {}
    for index in range(dex.class_count):
        at = dex.class_off + index * 32
        class_index, _access, superclass_index, interfaces_off = struct.unpack_from(
            "<IIII", dex.data, at
        )
        owner = dex.type(class_index)
        parents = set()
        if superclass_index != 0xFFFFFFFF:
            parents.add(dex.type(superclass_index))
        if interfaces_off:
            if interfaces_off + 4 > len(dex.data):
                raise ValueError("INTERFACE_HEADER_BOUND")
            count = struct.unpack_from("<I", dex.data, interfaces_off)[0]
            if count > MAX_CLASS_INTERFACES or interfaces_off + 4 + count * 2 > len(dex.data):
                raise ValueError("INTERFACE_LIST_BOUND")
            for item in range(count):
                type_index = struct.unpack_from(
                    "<H", dex.data, interfaces_off + 4 + item * 2
                )[0]
                parents.add(dex.type(type_index))
        relations.setdefault(owner, set()).update(parents)
    return relations


def _is_assignable(owner, target, relations):
    if owner == target:
        return True
    pending = [owner]
    seen = set()
    while pending:
        current = pending.pop()
        if current in seen:
            continue
        seen.add(current)
        for parent in relations.get(current, ()):
            if parent == target:
                return True
            if parent not in seen:
                pending.append(parent)
    return False


def _discover_player_roots(relations, method_names_by_owner):
    parents = relations.get(EXOPLAYER_OWNER, set())
    candidates = []
    for parent in parents:
        names = method_names_by_owner.get(parent, set())
        if {"play", "pause"}.issubset(names):
            candidates.append(parent)
    if len(candidates) == 1:
        return {EXOPLAYER_OWNER, candidates[0]}, "UNIQUE_EXOPLAYER_CONTROL_INTERFACE_CANDIDATE"
    exoplayer_names = method_names_by_owner.get(EXOPLAYER_OWNER, set())
    if not candidates and {"play", "pause"}.issubset(exoplayer_names):
        return {EXOPLAYER_OWNER}, "EXOPLAYER_DIRECT_CONTROL_CONTRACT"
    if not candidates:
        return {EXOPLAYER_OWNER}, "PLAYER_INTERFACE_NOT_FOUND"
    return {EXOPLAYER_OWNER}, "PLAYER_INTERFACE_AMBIGUOUS"




def _safe_proto_descriptor(dex, proto_index):
    try:
        return _proto_descriptor(dex, proto_index)
    except ValueError as error:
        if str(error) == "PROTO_PARAMETER_COUNT_BOUND":
            return None
        raise


def _class_access_flags(dex):
    result = {}
    for index in range(dex.class_count):
        at = dex.class_off + index * 32
        class_index, access_flags = struct.unpack_from("<II", dex.data, at)
        result[dex.type(class_index)] = access_flags
    return result


def _class_interface_parents(dex):
    result = {}
    for index in range(dex.class_count):
        at = dex.class_off + index * 32
        class_index, _access, _superclass, interfaces_off = struct.unpack_from(
            "<IIII", dex.data, at
        )
        if not interfaces_off:
            continue
        if interfaces_off + 4 > len(dex.data):
            raise ValueError("INTERFACE_HEADER_BOUND")
        count = struct.unpack_from("<I", dex.data, interfaces_off)[0]
        if count > 1024 or interfaces_off + 4 + count * 2 > len(dex.data):
            raise ValueError("INTERFACE_LIST_BOUND")
        owner = dex.type(class_index)
        result.setdefault(owner, set())
        for item in range(count):
            type_index = struct.unpack_from(
                "<H", dex.data, interfaces_off + 4 + item * 2
            )[0]
            result[owner].add(dex.type(type_index))
    return result


def _owner_family(owner):
    if owner.startswith("Landroid/support/v4/media/session/"):
        return "ANDROID_SUPPORT_MEDIA_COMPAT"
    if owner.startswith("Landroidx/media/session/"):
        return "ANDROIDX_MEDIA_COMPAT"
    if owner.startswith("Landroidx/media3/session/"):
        return "MEDIA3_SESSION"
    if owner.startswith("Landroidx/media3/"):
        return "MEDIA3"
    if owner.startswith("Landroidx/media/"):
        return "ANDROIDX_MEDIA"
    if owner.startswith("Landroid/media/session/"):
        return "PLATFORM_MEDIA_SESSION"
    if owner == "Landroid/media/MediaPlayer;":
        return "ANDROID_MEDIA_PLAYER"
    if owner.startswith("Landroid/media/"):
        return "ANDROID_MEDIA"
    if owner.startswith("Landroid/os/"):
        return "ANDROID_OS"
    if owner.startswith("Landroid/view/"):
        return "ANDROID_VIEW"
    if owner.startswith("Landroid/widget/"):
        return "ANDROID_WIDGET"
    if owner.startswith("Landroid/app/"):
        return "ANDROID_APP"
    if owner.startswith("Landroid/content/"):
        return "ANDROID_CONTENT"
    if owner.startswith("Landroid/"):
        return "ANDROID_FRAMEWORK_OTHER"
    if owner.startswith(("Lcom/yandex/music/", "Lru/yandex/music/")):
        return "YANDEX_APP"
    if owner.startswith(("Lkotlin/", "Lkotlinx/")):
        return "KOTLIN_RUNTIME"
    if owner.startswith(("Ljava/", "Ljavax/")):
        return "JAVA_RUNTIME"
    return "OTHER"


def _owner_kind(owner, class_flags, interface_owners):
    flags = class_flags.get(owner)
    if flags is None:
        return "EXTERNAL_INTERFACE" if owner in interface_owners else "EXTERNAL_OWNER"
    if flags & 0x200:
        return "INTERFACE"
    if flags & 0x400:
        return "ABSTRACT_CLASS"
    return "CLASS"


def _proto_parts(proto):
    if not proto or not proto.startswith("(") or ")" not in proto:
        return [], None
    end = proto.index(")")
    parameters = []
    at = 1
    while at < end:
        start = at
        while at < end and proto[at] == "[":
            at += 1
        if at >= end:
            return [], None
        if proto[at] == "L":
            close = proto.find(";", at)
            if close < 0 or close >= end:
                return [], None
            at = close + 1
        else:
            at += 1
        parameters.append(proto[start:at])
    return parameters, proto[end + 1:]


def _known_dispatch_contract(owner):
    return {
        "Ljava/lang/Runnable;": "JAVA_RUNNABLE",
        "Ljava/util/concurrent/Callable;": "JAVA_CALLABLE",
        "Ljava/util/function/Consumer;": "JAVA_CONSUMER",
        "Ljava/util/function/BiConsumer;": "JAVA_BICONSUMER",
        "Ljava/util/function/Function;": "JAVA_FUNCTION",
        "Ljava/util/function/BiFunction;": "JAVA_BIFUNCTION",
        "Ljava/util/function/Predicate;": "JAVA_PREDICATE",
        "Ljava/util/function/BiPredicate;": "JAVA_BIPREDICATE",
        "Ljava/util/function/Supplier;": "JAVA_SUPPLIER",
        "Ljava/util/function/IntConsumer;": "JAVA_INT_CONSUMER",
        "Ljava/util/function/LongConsumer;": "JAVA_LONG_CONSUMER",
        "Ljava/util/function/DoubleConsumer;": "JAVA_DOUBLE_CONSUMER",
        "Landroid/os/Handler;": "ANDROID_HANDLER",
        "Lkotlin/jvm/functions/Function1;": "KOTLIN_FUNCTION1",
        "Lkotlin/jvm/functions/Function2;": "KOTLIN_FUNCTION2",
    }.get(owner, "UNCLASSIFIED")


def _proto_shape(proto):
    if proto == "(J)V":
        return "POSITION_ONLY"
    if proto == "(I)V":
        return "SINGLE_INT_ARG_VOID"
    if proto.startswith("(J") and proto.endswith(")V"):
        return "POSITION_WITH_EXTRA_ARGS"
    if proto == "(IJ)V":
        return "ITEM_INDEX_AND_POSITION"
    if proto == "()V":
        return "NO_ARGS_VOID"
    if proto == "(Z)V":
        return "BOOLEAN_VOID"
    parameters, result = _proto_parts(proto)
    if result == "V":
        if len(parameters) == 1 and parameters[0].startswith("L"):
            return "ONE_OBJECT_ARG_VOID"
        if len(parameters) == 2 and all(value.startswith("L") for value in parameters):
            return "TWO_OBJECT_ARGS_VOID"
        if len(parameters) == 1 and parameters[0] in ("I", "Z", "B", "S", "C"):
            return "ONE_PRIMITIVE_ARG_VOID"
        if proto.endswith(")V"):
            return "ARGS_VOID"
    if result and result.startswith("L"):
        if len(parameters) == 1 and parameters[0].startswith("L"):
            return "ONE_OBJECT_ARG_OBJECT_RETURN"
        if len(parameters) == 0:
            return "NO_ARGS_OBJECT_RETURN"
    if result == "Z" and len(parameters) == 1 and parameters[0].startswith("L"):
        return "ONE_OBJECT_ARG_BOOLEAN_RETURN"
    return "OTHER_SHAPE"


def _invoke_kind(opcode):
    if opcode in (0x72, 0x78):
        return "INTERFACE"
    if opcode in (0x6E, 0x74):
        return "VIRTUAL"
    if opcode in (0x6F, 0x75):
        return "SUPER"
    if opcode in (0x70, 0x76):
        return "DIRECT"
    if opcode in (0x71, 0x77):
        return "STATIC"
    return "OTHER"


def _decoded_invoke_edges(code):
    for pc, opcode, _size in decode_instructions(code):
        if opcode not in INVOKE_METHOD or opcode in (0xFA, 0xFB):
            continue
        yield struct.unpack_from("<H", code, pc + 2)[0], opcode


def _build_interface_implementor_index(body_index, relations, dispatch_owners):
    result = defaultdict(list)
    for (owner, name, proto), nodes in body_index.items():
        pending = list(relations.get(owner, ()))
        seen = set()
        while pending:
            parent = pending.pop()
            if parent in seen:
                continue
            seen.add(parent)
            if parent in dispatch_owners:
                result[(parent, name, proto)].extend(nodes)
            pending.extend(relations.get(parent, ()))
    return result


def _safe_method_fingerprint(owner, name, proto):
    raw = (owner + "->" + name + proto).encode("utf-8")
    return hashlib.sha256(raw).hexdigest()[:12].upper()


def _target_resolution(
    owner, name, proto, dex_index, body_index,
    interface_implementor_index, class_flags, interface_owners
):
    exact_nodes = body_index.get((owner, name, proto), ())
    implementor_nodes = interface_implementor_index.get(
        (owner, name, proto), ()
    )
    owner_kind = _owner_kind(owner, class_flags, interface_owners)
    exact_same = sum(1 for node_dex, _method_id in exact_nodes if node_dex == dex_index)
    exact_cross = len(exact_nodes) - exact_same
    implementor_same = sum(
        1 for node_dex, _method_id in implementor_nodes if node_dex == dex_index
    )
    implementor_cross = len(implementor_nodes) - implementor_same

    if exact_nodes:
        resolution = "EXACT_METHOD_BODY_IN_PACKAGE"
    elif owner_kind in ("INTERFACE", "EXTERNAL_INTERFACE") and implementor_nodes:
        resolution = "INTERFACE_IMPLEMENTOR_BODIES_IN_PACKAGE"
    elif owner_kind == "ABSTRACT_CLASS" and implementor_nodes:
        resolution = "ABSTRACT_CLASS_IMPLEMENTOR_BODIES_IN_PACKAGE"
    elif owner_kind == "EXTERNAL_INTERFACE":
        resolution = "EXTERNAL_INTERFACE_NO_IN_PACKAGE_IMPLEMENTOR"
    elif owner_kind == "EXTERNAL_OWNER":
        resolution = "EXTERNAL_OWNER_NO_IN_PACKAGE_BODY"
    elif owner_kind == "INTERFACE":
        resolution = "INTERFACE_NO_IN_PACKAGE_IMPLEMENTOR"
    elif owner_kind == "ABSTRACT_CLASS":
        resolution = "ABSTRACT_CLASS_NO_IN_PACKAGE_IMPLEMENTOR"
    else:
        resolution = "NO_PACKAGE_METHOD_BODY"

    return {
        "fingerprint": _safe_method_fingerprint(owner, name, proto),
        "owner_family": _owner_family(owner),
        "owner_kind": owner_kind,
        "proto_shape": _proto_shape(proto),
        "resolution": resolution,
        "exact_same_dex_bodies": exact_same,
        "exact_cross_dex_bodies": exact_cross,
        "implementor_same_dex_bodies": implementor_same,
        "implementor_cross_dex_bodies": implementor_cross,
    }


def _media_command_category(name, owner_kind, owner_family=None, owner=None):
    action = _named_control_action(name)
    if action:
        return "CONTROL_" + action
    if owner_family in {
        "ANDROID_OS", "ANDROID_FRAMEWORK_OTHER", "ANDROID_APP",
    } and name in {
        "post", "postDelayed", "postAtTime", "postAtFrontOfQueue",
        "sendMessage", "sendMessageAtTime", "sendEmptyMessage",
    }:
        return "ANDROID_HANDLER_HANDOFF"
    if owner_family == "JAVA_RUNTIME" and name in {
        "execute", "submit", "schedule", "scheduleAtFixedRate",
        "scheduleWithFixedDelay", "invokeAll", "invokeAny",
    }:
        return "EXECUTOR_HANDOFF"
    if owner_family == "KOTLIN_RUNTIME" and name in {
        "launch", "async", "withContext", "dispatch", "resumeWith",
        "invokeSuspend",
    }:
        return "KOTLIN_COROUTINE_HANDOFF"
    if owner_family == "KOTLIN_RUNTIME" and name == "invoke":
        return "KOTLIN_CALLBACK_DISPATCH"
    contract = _known_dispatch_contract(owner) if owner else "UNCLASSIFIED"
    if contract in {"JAVA_RUNNABLE", "JAVA_CALLABLE"}:
        return "ASYNC_CALLBACK_ENTRY"
    if contract in {
        "JAVA_CONSUMER", "JAVA_BICONSUMER", "JAVA_FUNCTION",
        "JAVA_BIFUNCTION", "JAVA_PREDICATE", "JAVA_BIPREDICATE",
        "JAVA_SUPPLIER", "JAVA_INT_CONSUMER", "JAVA_LONG_CONSUMER",
        "JAVA_DOUBLE_CONSUMER",
    }:
        return "JAVA_FUNCTIONAL_CALLBACK_DISPATCH"
    if owner_family == "JAVA_RUNTIME" and name in {"run", "call"}:
        return "ASYNC_CALLBACK_ENTRY"
    if name in {
        "addQueueItem", "removeQueueItem", "skipToQueueItem",
        "onAddQueueItem", "onRemoveQueueItem", "onSkipToQueueItem",
    }:
        return "QUEUE_COMMAND"
    if name in {
        "setQueue", "setQueueTitle", "setMetadata", "setPlaybackState",
        "setRepeatMode", "setShuffleMode", "setCaptioningEnabled",
    }:
        return "MEDIA_SESSION_STATE_COMMAND"
    if name.lower() in {
        "dispatch", "dispatchcommand", "command", "send", "sendcommand",
        "sendcustomaction", "enqueue", "offer", "accept",
    }:
        return "GENERIC_COMMAND_DISPATCH"
    if name in {
        "onCustomAction", "onCommand", "sendCommand",
        "sendCustomAction", "customAction",
    }:
        return "CUSTOM_COMMAND"
    if name in {
        "onPlayFromMediaId", "onPlayFromSearch", "onPlayFromUri",
    }:
        return "PLAYBACK_COMMAND"
    if name in {
        "onPrepare", "onPrepareFromMediaId",
        "onPrepareFromSearch", "onPrepareFromUri",
    }:
        return "PREPARE_COMMAND"
    if name in {
        "onSetRating", "onSetRepeatMode", "onSetShuffleMode",
    }:
        return "PLAYBACK_STATE_COMMAND"
    if owner_kind in ("INTERFACE", "EXTERNAL_INTERFACE"):
        return "OPAQUE_INTERFACE_METHOD"
    if owner_kind == "ABSTRACT_CLASS":
        return "OPAQUE_ABSTRACT_METHOD"
    return "OTHER_METHOD"


def _is_player_owner(owner, player_roots, relations):
    return any(_is_assignable(owner, root, relations) for root in player_roots)


def _action_for_player_method(owner, name, proto, player_roots, relations):
    if not _is_player_owner(owner, player_roots, relations):
        return None
    if name == "play" and proto == "()V":
        return "PLAY_RESUME"
    if name == "resume" and proto == "()V":
        return "RESUME"
    if name == "pause" and proto == "()V":
        return "PAUSE"
    if name == "setPlayWhenReady" and proto == "(Z)V":
        return "PLAY_STATE_SETTER"
    if name == "seekTo":
        return "SEEK"
    if name in ("seekToNext", "seekToNextMediaItem") and proto == "()V":
        return "NEXT"
    if name in ("seekToPrevious", "seekToPreviousMediaItem") and proto == "()V":
        return "PREVIOUS"
    return None


def _callback_family(owner, relations):
    if _is_assignable(owner, PLATFORM_CALLBACK, relations):
        return "PLATFORM_MEDIA_SESSION_CALLBACK"
    if _is_assignable(owner, MEDIA3_CALLBACK, relations):
        return "MEDIA3_MEDIA_SESSION_CALLBACK"
    return None


def _ui_listener(owner, relations):
    return any(_is_assignable(owner, root, relations) for root in UI_LISTENER_ROOTS)


def _kotlin_callback(owner, relations):
    return any(_is_assignable(owner, root, relations) for root in KOTLIN_CALLBACK_ROOTS)


def _caller_family(owner, name, player_roots, relations):
    callback = _callback_family(owner, relations)
    if callback:
        return callback
    if _ui_listener(owner, relations):
        return "ANDROID_UI_LISTENER"
    if _kotlin_callback(owner, relations) or name in ("invoke", "invokeSuspend"):
        return "KOTLIN_LAMBDA_OR_COROUTINE"
    if _is_player_owner(owner, player_roots, relations):
        return "PLAYER_INTERNAL"
    if owner.startswith("Landroidx/media3/session/"):
        return "MEDIA3_SESSION"
    if owner.startswith(("Lcom/yandex/music/", "Lru/yandex/music/")):
        return "YANDEX_APP"
    return "OTHER"



def _platform_transport_action(owner, name):
    if owner != PLATFORM_TRANSPORT_OWNER:
        return None
    return PLATFORM_TRANSPORT_ACTIONS.get(name)


def _media3_transport_action(owner, name):
    if owner != MEDIA3_TRANSPORT_OWNER:
        return None
    return MEDIA3_TRANSPORT_ACTIONS.get(name)


def _named_control_action(name):
    return NAMED_CONTROL_ACTIONS.get(name)


def _named_control_target_family(owner, player_roots, relations):
    if owner == PLATFORM_TRANSPORT_OWNER:
        return "PLATFORM_TRANSPORT_CONTROLS"
    if owner == MEDIA3_TRANSPORT_OWNER:
        return "MEDIA3_TRANSPORT_CONTROLS"
    if _is_player_owner(owner, player_roots, relations):
        return "PLAYER_API"
    callback = _callback_family(owner, relations)
    if callback:
        return callback
    if owner.startswith("Landroid/media/session/"):
        return "PLATFORM_MEDIA_SESSION"
    if owner.startswith("Landroidx/media3/session/"):
        return "MEDIA3_SESSION"
    if owner.startswith(("Landroidx/media3/", "Landroidx/media/")):
        return "ANDROIDX_MEDIA"
    return "OTHER"


def _compact_control_path(families):
    important = {
        "PLATFORM_MEDIA_SESSION_CALLBACK",
        "MEDIA3_MEDIA_SESSION_CALLBACK",
        "ANDROID_UI_LISTENER",
        "KOTLIN_LAMBDA_OR_COROUTINE",
    }
    compact = []
    for family in families:
        if family not in important:
            continue
        if not compact or compact[-1] != family:
            compact.append(family)
    compact.append("PLAYER_API")
    return "->".join(compact)


def _decoded_invokes(code):
    for method_id, _opcode in _decoded_invoke_edges(code):
        yield method_id


def _ancestor_families(start, reverse, dex, player_roots, relations):
    found = set()
    frontier = {start}
    seen = {start}
    for _depth in range(4):
        next_frontier = set()
        for method_id in frontier:
            owner, name, _proto = dex.method_signature(method_id)
            family = _caller_family(owner, name, player_roots, relations)
            if family in (
                "PLATFORM_MEDIA_SESSION_CALLBACK",
                "MEDIA3_MEDIA_SESSION_CALLBACK",
                "ANDROID_UI_LISTENER",
                "KOTLIN_LAMBDA_OR_COROUTINE",
            ):
                found.add(family)
            next_frontier.update(reverse.get(method_id, set()))
        next_frontier.difference_update(seen)
        frontier = set(sorted(next_frontier)[:MAX_GRAPH_NODES_PER_DEPTH])
        seen.update(frontier)
        if not frontier:
            break
    return found



def _reachable_player_actions(start, forward, method_actions, max_depth=5):
    """Return Player actions reachable through bounded direct invoke edges.

    This is a static candidate graph only. Virtual dispatch, MethodHandle,
    cross-DEX body resolution and runtime receiver identity remain unresolved.
    """
    found = {}
    if start in method_actions:
        found[method_actions[start]] = 0
    frontier = {start}
    seen = {start}
    for depth in range(1, max_depth + 1):
        next_frontier = set()
        for method_id in frontier:
            for target_id in forward.get(method_id, set()):
                action = method_actions.get(target_id)
                if action:
                    found[action] = min(found.get(action, depth), depth)
                elif target_id not in seen:
                    next_frontier.add(target_id)
        next_frontier.difference_update(seen)
        frontier = set(sorted(next_frontier)[:MAX_GRAPH_NODES_PER_DEPTH])
        seen.update(frontier)
        if not frontier:
            break
    return found


def _global_method_action_index(dex_index, method_actions):
    return {
        (dex_index, method_id): action
        for method_id, action in method_actions.items()
    }


def _reachable_player_actions_bounded(
    start, forward, method_actions,
    max_depth=MAX_GLOBAL_GRAPH_REACHABILITY_DEPTH,
    max_nodes_per_depth=MAX_GLOBAL_GRAPH_NODES_PER_DEPTH,
    truncated_nodes=None,
):
    """Bounded graph walk over (dex_index, method_id) nodes."""
    found = {}
    if start in method_actions:
        found[method_actions[start]] = 0
    frontier = {start}
    seen = {start}
    truncated = False
    for depth in range(1, max_depth + 1):
        next_frontier = set()
        for node in frontier:
            if truncated_nodes is not None and node in truncated_nodes:
                truncated = True
            for target in forward.get(node, ()):
                action = method_actions.get(target)
                if action:
                    found[action] = min(found.get(action, depth), depth)
                elif target not in seen:
                    next_frontier.add(target)
        next_frontier.difference_update(seen)
        if len(next_frontier) > max_nodes_per_depth:
            truncated = True
            next_frontier = set(sorted(next_frontier)[:max_nodes_per_depth])
        frontier = next_frontier
        seen.update(frontier)
        if not frontier:
            break
    return found, truncated




MAX_CALLBACK_IMPLEMENTOR_BODIES = 32
MAX_CALLBACK_IMPLEMENTOR_CALL_CATEGORIES = 24
MAX_CALLBACK_NESTED_DISPATCH_IMPLEMENTORS = 32




def _bounded_player_path_witnesses(
    start, forward, method_actions,
    max_depth=MAX_GLOBAL_GRAPH_REACHABILITY_DEPTH,
    max_nodes_per_depth=MAX_GLOBAL_GRAPH_NODES_PER_DEPTH,
    truncated_nodes=None,
):
    """Shortest candidate method-node chains, not confirmed receiver dispatch."""
    frontier = [(start, (start,))]
    seen = {start}
    found = {}
    truncated = False
    for _depth in range(1, max_depth + 1):
        next_frontier = []
        for node, chain in frontier:
            if truncated_nodes is not None and node in truncated_nodes:
                truncated = True
            for target in sorted(forward.get(node, ())):
                action = method_actions.get(target)
                if action:
                    found.setdefault(action, chain + (target,))
                elif target not in seen:
                    next_frontier.append((target, chain + (target,)))
        if len(next_frontier) > max_nodes_per_depth:
            truncated = True
            next_frontier = next_frontier[:max_nodes_per_depth]
        seen.update(node for node, _chain in next_frontier)
        frontier = next_frontier
        if not frontier:
            break
    return found, truncated


def _safe_witness_node_chain(chains, dex_objects):
    result = {}
    for action, chain in sorted(chains.items()):
        entries = []
        for dex_index, method_id in chain:
            if dex_index >= len(dex_objects):
                continue
            dex = dex_objects[dex_index]
            if method_id >= dex.method_count:
                continue
            owner, name, proto_id = dex.method_signature(method_id)
            proto = _safe_proto_descriptor(dex, proto_id)
            entries.append({
                "method_fingerprint": _safe_method_fingerprint(
                    owner, name, proto or "PROTO_BOUND"
                ),
                "owner_family": _owner_family(owner),
            })
        result[action] = entries
    return result


TARGET_CALLBACK_RUNNABLE_TYPE_FP = "4C1E4D651485"


def _exact_fingerprinted_runnable_nodes(body_index, type_fingerprint):
    """Match only the concrete receiver class, never all Runnable implementations."""
    owners = {
        owner for owner, name, proto in body_index
        if name == "run" and proto == "()V"
        and _safe_type_fingerprint(owner) == type_fingerprint
    }
    if len(owners) != 1:
        return (), "MISSING" if not owners else "AMBIGUOUS"
    owner = next(iter(owners))
    nodes = tuple(body_index.get((owner, "run", "()V"), ()))
    if len(nodes) != 1:
        return (), "NO_UNIQUE_BODY"
    return nodes, "EXACT_CONCRETE_RUN_BODY"


def _targeted_body_summary(
    dex_objects, nodes, player_roots, relations, body_index,
    interface_implementor_index, class_flags, interface_owners,
):
    """Read only one exact selected method's code and metadata."""
    if len(nodes) != 1:
        return None
    dex_index, method_id = nodes[0]
    if dex_index >= len(dex_objects):
        return None
    dex = dex_objects[dex_index]
    code = None
    for candidate_id, candidate_code in dex.code_methods():
        if candidate_id == method_id:
            code = candidate_code
            break
    if code is None:
        return None
    metadata = _selected_code_method_metadata(dex, {method_id}).get(method_id)
    return _summarize_callback_implementor_body(
        dex, code, dex_index, dex_objects, method_id, player_roots,
        relations, body_index, interface_implementor_index,
        class_flags, interface_owners, metadata,
    )


def _selected_code_method_metadata(dex, wanted_method_ids):
    """Read only register/access metadata for a bounded set of code methods."""
    wanted = set(wanted_method_ids)
    result = {}
    if not wanted:
        return result
    data = dex.data
    for class_index in range(dex.class_count):
        item = dex.class_off + class_index * 32
        class_data_off = struct.unpack_from("<I", data, item + 24)[0]
        if not class_data_off:
            continue
        static_fields, at = uleb(data, class_data_off)
        instance_fields, at = uleb(data, at)
        direct_methods, at = uleb(data, at)
        virtual_methods, at = uleb(data, at)
        if static_fields + instance_fields + direct_methods + virtual_methods > 100000:
            raise ValueError("EXCESSIVE_METHODS")
        for _ in range(static_fields + instance_fields):
            _, at = uleb(data, at)
            _, at = uleb(data, at)
        for count in (direct_methods, virtual_methods):
            method_index = 0
            for _ in range(count):
                step, at = uleb(data, at)
                method_index += step
                access_flags, at = uleb(data, at)
                code_off, at = uleb(data, at)
                if method_index not in wanted or not code_off:
                    continue
                if code_off + 16 > len(data):
                    raise ValueError("CODE_HEADER_BOUND")
                registers_size, ins_size, _outs_size, _tries_size = struct.unpack_from(
                    "<HHHH", data, code_off
                )
                result[method_index] = {
                    "registers_size": registers_size,
                    "ins_size": ins_size,
                    "access_flags": access_flags,
                }
                wanted.discard(method_index)
            if not wanted:
                return result
    return result


def _field_type_descriptor(dex, field_id):
    field_count, field_off = struct.unpack_from("<II", dex.data, 80)
    if field_id < 0 or field_id >= field_count or field_off + field_count * 8 > len(dex.data):
        return None
    _class_index, type_index, _name_index = struct.unpack_from(
        "<HHI", dex.data, field_off + field_id * 8
    )
    return dex.type(type_index)


def _safe_field_identity_fingerprints(dex, field_id):
    field_count, field_off = struct.unpack_from("<II", dex.data, 80)
    if field_id < 0 or field_id >= field_count or field_off + field_count * 8 > len(dex.data):
        return None
    class_index, type_index, name_index = struct.unpack_from(
        "<HHI", dex.data, field_off + field_id * 8
    )
    owner = dex.type(class_index)
    field_type = dex.type(type_index)
    name = dex.string(name_index)
    identity = owner + "->" + name + ":" + field_type
    return {
        "fingerprint": hashlib.sha256(identity.encode("utf-8")).hexdigest()[:12].upper(),
        "owner_fingerprint": _safe_type_fingerprint(owner),
        "type_fingerprint": _safe_type_fingerprint(field_type),
    }


def _invoke_registers(code, pc, opcode):
    if 0x6E <= opcode <= 0x72:
        count = code[pc + 1] >> 4
        g = code[pc + 1] & 0x0F
        packed = struct.unpack_from("<H", code, pc + 4)[0]
        registers = [
            packed & 0x0F,
            (packed >> 4) & 0x0F,
            (packed >> 8) & 0x0F,
            (packed >> 12) & 0x0F,
            g,
        ]
        return registers[:count]
    if 0x74 <= opcode <= 0x78:
        count = code[pc + 1]
        first = struct.unpack_from("<H", code, pc + 4)[0]
        return list(range(first, first + count))
    return []


def _descriptor_family(descriptor):
    if not descriptor:
        return "UNKNOWN"
    contract = _known_dispatch_contract(descriptor)
    if contract != "UNCLASSIFIED":
        return contract
    if descriptor.startswith("["):
        return "ARRAY"
    if len(descriptor) == 1:
        return "PRIMITIVE"
    return _owner_family(descriptor)


def _descriptor_kind(descriptor, class_flags, interface_owners):
    if not descriptor:
        return "UNKNOWN"
    if descriptor.startswith("["):
        return "ARRAY"
    if len(descriptor) == 1:
        return "PRIMITIVE"
    contract = _known_dispatch_contract(descriptor)
    if contract != "UNCLASSIFIED" and contract.startswith(("JAVA_", "KOTLIN_")):
        return "INTERFACE"
    return _owner_kind(descriptor, class_flags, interface_owners)


def _safe_type_fingerprint(descriptor):
    if not descriptor:
        return None
    return hashlib.sha256(descriptor.encode("utf-8")).hexdigest()[:12].upper()


def _exact_receiver_target_nodes(
    receiver_type, target_name, target_proto, body_index, relations,
    class_flags, interface_owners,
):
    if not receiver_type or _descriptor_kind(
        receiver_type, class_flags, interface_owners
    ) != "CLASS":
        return ()
    pending = [receiver_type]
    seen = set()
    while pending:
        current = pending.pop(0)
        if current in seen:
            continue
        seen.add(current)
        nodes = body_index.get((current, target_name, target_proto), ())
        if nodes:
            return tuple(nodes)
        parents = sorted(
            relations.get(current, ()),
            key=lambda value: (
                _descriptor_kind(value, class_flags, interface_owners) == "INTERFACE",
                value,
            ),
        )
        pending.extend(parent for parent in parents if parent not in seen)
    return ()


def _receiver_flow_summary(
    dex, code, dex_index, method_id, method_metadata, player_roots, relations,
    body_index, interface_implementor_index, class_flags, interface_owners,
    dex_objects,
):
    """Conservative local register provenance for callback and handoff receivers."""
    if not method_metadata:
        return []
    owner, _name, proto_index = dex.method_signature(method_id)
    proto = _safe_proto_descriptor(dex, proto_index)
    if proto is None:
        return []
    parameters, _return_type = _proto_parts(proto)
    registers_size = method_metadata["registers_size"]
    ins_size = method_metadata["ins_size"]
    access_flags = method_metadata["access_flags"]
    register_state = {}
    register_field_id = {}
    register = registers_size - ins_size
    if not (access_flags & 0x8):
        register_state[register] = ("THIS", owner)
        register += 1
    for index, parameter in enumerate(parameters):
        value = (f"ARG_{index}", parameter)
        register_state[register] = value
        if parameter in ("J", "D"):
            register_state[register + 1] = value
            register += 2
        else:
            register += 1

    pending_return_type = None
    result = []
    for pc, opcode, _size in decode_instructions(code):
        if pending_return_type is not None and opcode not in (0x0A, 0x0B, 0x0C):
            pending_return_type = None

        if opcode in INVOKE_METHOD and opcode not in (0xFA, 0xFB):
            target_id = struct.unpack_from("<H", code, pc + 2)[0]
            if target_id >= dex.method_count:
                continue
            target_owner, target_name, target_proto_index = dex.method_signature(target_id)
            target_proto = _safe_proto_descriptor(dex, target_proto_index)
            if target_proto is None:
                continue
            target_kind = _owner_kind(target_owner, class_flags, interface_owners)
            target_family = _owner_family(target_owner)
            invoke_kind = _invoke_kind(opcode)
            player_action = _action_for_player_method(
                target_owner, target_name, target_proto, player_roots, relations
            )
            method_category = (
                "PLAYER_" + player_action if player_action
                else _media_command_category(
                    target_name, target_kind, target_family, target_owner
                )
            )
            target_resolution = _target_resolution(
                target_owner, target_name, target_proto, dex_index,
                body_index, interface_implementor_index,
                class_flags, interface_owners,
            )
            registers = _invoke_registers(code, pc, opcode)
            is_static = opcode in (0x71, 0x77)
            receiver_state = (
                register_state.get(registers[0], ("LOCAL", None))
                if registers and not is_static else ("STATIC", None)
            )
            receiver_field_id = (
                register_field_id.get(registers[0])
                if registers and not is_static else None
            )
            receiver_field = (
                _safe_field_identity_fingerprints(dex, receiver_field_id)
                if receiver_field_id is not None else None
            )
            explicit_registers = registers[1:] if registers and not is_static else registers
            argument_states = [
                register_state.get(item, ("LOCAL", None))
                for item in explicit_registers
            ]
            relevant = (
                target_kind in ("INTERFACE", "EXTERNAL_INTERFACE", "ABSTRACT_CLASS")
                or method_category in {
                    "ANDROID_HANDLER_HANDOFF", "EXECUTOR_HANDOFF",
                    "KOTLIN_COROUTINE_HANDOFF", "ASYNC_CALLBACK_ENTRY",
                    "KOTLIN_CALLBACK_DISPATCH", "JAVA_FUNCTIONAL_CALLBACK_DISPATCH",
                }
                or player_action is not None
                or target_resolution["resolution"] == "EXACT_METHOD_BODY_IN_PACKAGE"
            )
            if relevant:
                receiver_origin, receiver_type = receiver_state
                receiver_kind = _descriptor_kind(
                    receiver_type, class_flags, interface_owners
                )
                exact_nodes = ()
                if receiver_origin in ("THIS", "NEW_INSTANCE") and receiver_kind == "CLASS":
                    exact_nodes = _exact_receiver_target_nodes(
                        receiver_type, target_name, target_proto, body_index,
                        relations, class_flags, interface_owners,
                    )
                receiver_fingerprints = []
                for node_dex, node_method in sorted(exact_nodes)[:16]:
                    if node_dex < 0 or node_dex >= len(dex_objects):
                        continue
                    target_dex = dex_objects[node_dex]
                    if node_method < 0 or node_method >= target_dex.method_count:
                        continue
                    body_owner, body_name, body_proto_index = target_dex.method_signature(
                        node_method
                    )
                    body_proto = _safe_proto_descriptor(target_dex, body_proto_index)
                    if body_proto is None:
                        body_proto = "PROTO_PARAMETER_COUNT_BOUND"
                    receiver_fingerprints.append(_safe_method_fingerprint(
                        body_owner, body_name, body_proto
                    ))
                result.append({
                    "target_fingerprint": _safe_method_fingerprint(
                        target_owner, target_name, target_proto
                    ),
                    "receiver_field_id": receiver_field_id,
                    "receiver_field_fingerprint": (
                        receiver_field.get("fingerprint") if receiver_field else None
                    ),
                    "receiver_field_owner_fingerprint": (
                        receiver_field.get("owner_fingerprint") if receiver_field else None
                    ),
                    "receiver_field_type_fingerprint": (
                        receiver_field.get("type_fingerprint") if receiver_field else None
                    ),
                    "target_contract": _known_dispatch_contract(target_owner),
                    "target_owner_family": target_family,
                    "target_owner_kind": target_kind,
                    "target_method_category": method_category,
                    "target_resolution": target_resolution["resolution"],
                    "target_proto_shape": target_resolution["proto_shape"],
                    "target_parameter_families": [
                        _descriptor_family(value) for value in _proto_parts(target_proto)[0][:8]
                    ],
                    "invoke_kind": invoke_kind,
                    "receiver_origin": receiver_origin,
                    "receiver_type_family": _descriptor_family(receiver_type),
                    "receiver_type_kind": receiver_kind,
                    "receiver_type_fingerprint": _safe_type_fingerprint(receiver_type),
                    "receiver_exact_target_body_count": len(exact_nodes),
                    "receiver_exact_target_body_fingerprints": receiver_fingerprints,
                    "argument_origins": [value[0] for value in argument_states[:8]],
                    "argument_type_families": [
                        _descriptor_family(value[1]) for value in argument_states[:8]
                    ],
                    "argument_type_fingerprints": [
                        _safe_type_fingerprint(value[1]) for value in argument_states[:8]
                    ],
                })
            _parameters, pending_return_type = _proto_parts(target_proto)
            continue

        # Object and primitive moves preserve provenance; all other writes kill it.
        if opcode in (0x01, 0x04, 0x07):
            dest = code[pc + 1] & 0x0F
            source = code[pc + 1] >> 4
            if source in register_state:
                register_state[dest] = register_state[source]
            else:
                register_state.pop(dest, None)
            if source in register_field_id:
                register_field_id[dest] = register_field_id[source]
            else:
                register_field_id.pop(dest, None)
        elif opcode in (0x02, 0x05, 0x08):
            dest = code[pc + 1]
            source = struct.unpack_from("<H", code, pc + 2)[0]
            if source in register_state:
                register_state[dest] = register_state[source]
            else:
                register_state.pop(dest, None)
            if source in register_field_id:
                register_field_id[dest] = register_field_id[source]
            else:
                register_field_id.pop(dest, None)
        elif opcode in (0x03, 0x06, 0x09):
            dest = struct.unpack_from("<H", code, pc + 2)[0]
            source = struct.unpack_from("<H", code, pc + 4)[0]
            if source in register_state:
                register_state[dest] = register_state[source]
            else:
                register_state.pop(dest, None)
            if source in register_field_id:
                register_field_id[dest] = register_field_id[source]
            else:
                register_field_id.pop(dest, None)
        elif opcode in (0x0A, 0x0B, 0x0C):
            dest = code[pc + 1]
            if opcode == 0x0C and pending_return_type:
                register_state[dest] = ("CALL_RESULT", pending_return_type)
            else:
                register_state.pop(dest, None)
            register_field_id.pop(dest, None)
            pending_return_type = None
        elif opcode == 0x0D:
            register_state[code[pc + 1]] = ("EXCEPTION", "Ljava/lang/Throwable;")
            register_field_id.pop(code[pc + 1], None)
        elif opcode in (0x1A, 0x1B):
            register_state[code[pc + 1]] = ("CONST_STRING", "Ljava/lang/String;")
            register_field_id.pop(code[pc + 1], None)
        elif opcode == 0x1C:
            register_state[code[pc + 1]] = ("CONST_CLASS", "Ljava/lang/Class;")
            register_field_id.pop(code[pc + 1], None)
        elif opcode == 0x1F:
            register = code[pc + 1]
            type_index = struct.unpack_from("<H", code, pc + 2)[0]
            origin = register_state.get(register, ("LOCAL", None))[0]
            register_state[register] = (origin, dex.type(type_index))
        elif opcode == 0x22:
            type_index = struct.unpack_from("<H", code, pc + 2)[0]
            register_state[code[pc + 1]] = ("NEW_INSTANCE", dex.type(type_index))
            register_field_id.pop(code[pc + 1], None)
        elif opcode == 0x23:
            type_index = struct.unpack_from("<H", code, pc + 2)[0]
            register_state[code[pc + 1]] = ("NEW_ARRAY", dex.type(type_index))
            register_field_id.pop(code[pc + 1], None)
        elif opcode == 0x54:
            dest = code[pc + 1] & 0x0F
            field_id = struct.unpack_from("<H", code, pc + 2)[0]
            register_state[dest] = ("FIELD", _field_type_descriptor(dex, field_id))
            register_field_id[dest] = field_id
        elif opcode == 0x62:
            dest = code[pc + 1]
            field_id = struct.unpack_from("<H", code, pc + 2)[0]
            register_state[dest] = ("STATIC_FIELD", _field_type_descriptor(dex, field_id))
            register_field_id[dest] = field_id
        elif opcode == 0x46:
            dest = code[pc + 1]
            array_reg = code[pc + 2]
            array_type = register_state.get(array_reg, ("LOCAL", None))[1]
            element_type = array_type[1:] if array_type and array_type.startswith("[") else None
            register_state[dest] = ("ARRAY_ELEMENT", element_type)
            register_field_id.pop(dest, None)
        elif opcode == 0x12:
            register_state.pop(code[pc + 1] & 0x0F, None)
            register_field_id.pop(code[pc + 1] & 0x0F, None)
        elif opcode in tuple(range(0x13, 0x1A)) + (0x20, 0x21) + tuple(range(0x2D, 0x32)):
            register_state.pop(code[pc + 1], None)
            register_field_id.pop(code[pc + 1], None)
        elif opcode in tuple(range(0x44, 0x4B)):
            if opcode != 0x46:
                register_state.pop(code[pc + 1], None)
                register_field_id.pop(code[pc + 1], None)
        elif opcode in tuple(range(0x52, 0x59)):
            if opcode != 0x54:
                register_state.pop(code[pc + 1] & 0x0F, None)
                register_field_id.pop(code[pc + 1] & 0x0F, None)
        elif opcode in tuple(range(0x60, 0x67)):
            if opcode != 0x62:
                register_state.pop(code[pc + 1], None)
                register_field_id.pop(code[pc + 1], None)
        elif opcode in tuple(range(0x7B, 0x90)) + tuple(range(0xB0, 0xD0)) + tuple(range(0xD0, 0xE3)):
            register_state.pop(code[pc + 1] & 0x0F, None)
            register_field_id.pop(code[pc + 1] & 0x0F, None)
        elif opcode in tuple(range(0x90, 0xB0)):
            register_state.pop(code[pc + 1], None)
            register_field_id.pop(code[pc + 1], None)
    return result


def _summarize_callback_implementor_body(
    dex, code, dex_index, dex_objects, method_id, player_roots, relations, body_index,
    interface_implementor_index, class_flags, interface_owners,
    method_metadata=None,
):
    """Return only hashed identities and fixed call/field/branch categories."""
    owner, name, proto_index = dex.method_signature(method_id)
    proto = _safe_proto_descriptor(dex, proto_index)
    if proto is None:
        proto = "PROTO_PARAMETER_COUNT_BOUND"
    body_summary = {
        "body_fingerprint": _safe_method_fingerprint(owner, name, proto),
        "body_owner_family": _owner_family(owner),
        "body_owner_kind": _owner_kind(owner, class_flags, interface_owners),
        "body_proto_shape": _proto_shape(proto),
        "decoded": False,
        "instruction_count": 0,
        "direct_invoke_count": 0,
        "direct_invokes": {},
        "invoke_argument_flow": [],
        "nested_dispatch_targets": [],
        "field_reads": {},
        "field_writes": {},
        "branch_categories": {},
        "return_categories": {},
    }
    try:
        instructions = decode_instructions(code)
    except FlowDecodeError:
        return body_summary

    direct_invokes = Counter()
    nested_dispatch_targets = []
    field_reads = Counter()
    field_writes = Counter()
    branches = Counter()
    returns = Counter()
    for pc, opcode, _size in instructions:
        if 0x52 <= opcode <= 0x58:
            field_reads["INSTANCE"] += 1
        elif 0x59 <= opcode <= 0x5F:
            field_writes["INSTANCE"] += 1
        elif 0x60 <= opcode <= 0x66:
            field_reads["STATIC"] += 1
        elif 0x67 <= opcode <= 0x6D:
            field_writes["STATIC"] += 1

        if 0x32 <= opcode <= 0x3D:
            branches["CONDITIONAL"] += 1
        elif opcode in (0x28, 0x29, 0x2A):
            branches["GOTO"] += 1
        elif opcode in (0x2B, 0x2C):
            branches["SWITCH"] += 1

        if opcode == 0x0E:
            returns["VOID"] += 1
        elif opcode == 0x0F:
            returns["VALUE"] += 1
        elif opcode == 0x10:
            returns["WIDE"] += 1
        elif opcode == 0x11:
            returns["OBJECT"] += 1
        elif opcode == 0x27:
            returns["THROW"] += 1

        if opcode not in INVOKE_METHOD or opcode in (0xFA, 0xFB):
            continue
        target_id = struct.unpack_from("<H", code, pc + 2)[0]
        if target_id >= dex.method_count:
            continue
        target_owner, target_name, target_proto_index = dex.method_signature(target_id)
        target_proto = _safe_proto_descriptor(dex, target_proto_index)
        if target_proto is None:
            target_proto = "PROTO_PARAMETER_COUNT_BOUND"
        target_kind = _owner_kind(target_owner, class_flags, interface_owners)
        target_family = _owner_family(target_owner)
        invoke_kind = _invoke_kind(opcode)
        player_action = _action_for_player_method(
            target_owner, target_name, target_proto, player_roots, relations
        )
        method_category = (
            "PLAYER_" + player_action if player_action
            else _media_command_category(target_name, target_kind, target_family, target_owner)
        )
        target_resolution = _target_resolution(
            target_owner, target_name, target_proto, dex_index,
            body_index, interface_implementor_index,
            class_flags, interface_owners,
        )
        key = (
            "FP_" + target_resolution["fingerprint"]
            + "_FAMILY_" + target_family
            + "_OWNER_" + target_kind
            + "_DISPATCH_" + invoke_kind
            + "_METHOD_" + method_category
            + "_PROTO_" + target_resolution["proto_shape"]
            + "_RESOLUTION_" + target_resolution["resolution"]
        )
        direct_invokes[key] += 1
        if invoke_kind in ("INTERFACE", "VIRTUAL") and target_kind in (
            "INTERFACE", "EXTERNAL_INTERFACE", "ABSTRACT_CLASS"
        ):
            resolved_nodes = set(body_index.get(
                (target_owner, target_name, target_proto), ()
            ))
            resolved_nodes.update(interface_implementor_index.get(
                (target_owner, target_name, target_proto), ()
            ))
            target_body_fingerprints = []
            for target_dex_index, target_method_id in sorted(resolved_nodes)[
                :MAX_CALLBACK_NESTED_DISPATCH_IMPLEMENTORS
            ]:
                if target_dex_index < 0 or target_dex_index >= len(dex_objects):
                    continue
                target_dex = dex_objects[target_dex_index]
                if target_method_id < 0 or target_method_id >= target_dex.method_count:
                    continue
                target_body_owner, target_body_name, target_body_proto_index = (
                    target_dex.method_signature(target_method_id)
                )
                target_body_proto = _safe_proto_descriptor(
                    target_dex, target_body_proto_index
                )
                if target_body_proto is None:
                    target_body_proto = "PROTO_PARAMETER_COUNT_BOUND"
                target_body_fingerprints.append(_safe_method_fingerprint(
                    target_body_owner, target_body_name, target_body_proto
                ))
            nested_dispatch_targets.append({
                "target_fingerprint": target_resolution["fingerprint"],
                "target_contract": _known_dispatch_contract(target_owner),
                "target_owner_family": target_family,
                "target_owner_kind": target_kind,
                "target_proto_shape": target_resolution["proto_shape"],
                "target_resolution": target_resolution["resolution"],
                "resolved_target_body_count": len(resolved_nodes),
                "resolved_target_body_fingerprints": target_body_fingerprints,
                "target_body_list_truncated": (
                    len(resolved_nodes) > MAX_CALLBACK_NESTED_DISPATCH_IMPLEMENTORS
                ),
            })

    body_summary.update({
        "decoded": True,
        "instruction_count": len(instructions),
        "direct_invoke_count": sum(direct_invokes.values()),
        "direct_invokes": dict(sorted(
            direct_invokes.most_common(MAX_CALLBACK_IMPLEMENTOR_CALL_CATEGORIES)
        )),
        "nested_dispatch_targets": sorted(
            nested_dispatch_targets, key=lambda item: item["target_fingerprint"]
        ),
        "field_reads": dict(sorted(field_reads.items())),
        "field_writes": dict(sorted(field_writes.items())),
        "branch_categories": dict(sorted(branches.items())),
        "return_categories": dict(sorted(returns.items())),
    })
    body_summary["invoke_argument_flow"] = _receiver_flow_summary(
        dex, code, dex_index, method_id, method_metadata, player_roots, relations,
        body_index, interface_implementor_index, class_flags, interface_owners,
        dex_objects,
    )
    return body_summary


def _collect_callback_implementor_body_summaries(
    dex_objects, callback_implementor_nodes, player_roots, relations,
    body_index, interface_implementor_index, class_flags, interface_owners,
):
    """Resolve only callback-referenced bodies; never emit proprietary symbols."""
    wanted_by_dex = defaultdict(set)
    for nodes in callback_implementor_nodes.values():
        for dex_index, method_id in nodes:
            wanted_by_dex[dex_index].add(method_id)

    metadata_by_dex = {
        dex_index: _selected_code_method_metadata(dex, wanted_by_dex.get(dex_index, set()))
        for dex_index, dex in enumerate(dex_objects)
    }
    code_by_node = {}
    for dex_index, dex in enumerate(dex_objects):
        wanted = wanted_by_dex.get(dex_index, set())
        if not wanted:
            continue
        remaining = set(wanted)
        for method_id, code in dex.code_methods():
            if method_id in remaining:
                code_by_node[(dex_index, method_id)] = code
                remaining.remove(method_id)
                if not remaining:
                    break

    report = {}
    for (callback_key, target_fingerprint), nodes in sorted(
        callback_implementor_nodes.items()
    ):
        bodies = []
        selected = sorted(nodes)[:MAX_CALLBACK_IMPLEMENTOR_BODIES]
        for dex_index, method_id in selected:
            code = code_by_node.get((dex_index, method_id))
            if code is None:
                continue
            bodies.append(_summarize_callback_implementor_body(
                dex_objects[dex_index], code, dex_index, dex_objects, method_id,
                player_roots, relations, body_index,
                interface_implementor_index, class_flags, interface_owners,
                metadata_by_dex.get(dex_index, {}).get(method_id),
            ))
        report.setdefault(callback_key, {})[target_fingerprint] = {
            "resolved_target_body_nodes": len(nodes),
            "summarized_body_count": len(bodies),
            "missing_body_count": len(nodes) - len(bodies),
            "body_limit_truncated": len(nodes) > MAX_CALLBACK_IMPLEMENTOR_BODIES,
            "bodies": bodies,
        }
    return report




MAX_CALLBACK_REACHABLE_BODY_SUMMARIES = 96
MAX_CALLBACK_REACHABLE_SUMMARY_DEPTH = 4


def _bounded_reachable_nodes(
    starts, forward, max_depth=MAX_GLOBAL_GRAPH_REACHABILITY_DEPTH,
    max_nodes_per_depth=MAX_GLOBAL_GRAPH_NODES_PER_DEPTH,
    truncated_nodes=None,
):
    """Return shortest bounded depth per node plus explicit truncation flags."""
    frontier = set(starts)
    depth_by_node = {node: 0 for node in frontier}
    truncated = False
    interface_truncated = False
    for depth in range(1, max_depth + 1):
        next_frontier = set()
        for node in frontier:
            if truncated_nodes is not None and node in truncated_nodes:
                interface_truncated = True
            next_frontier.update(forward.get(node, ()))
        next_frontier.difference_update(depth_by_node)
        if len(next_frontier) > max_nodes_per_depth:
            truncated = True
            next_frontier = set(sorted(next_frontier)[:max_nodes_per_depth])
        for node in next_frontier:
            depth_by_node[node] = depth
        frontier = next_frontier
        if not frontier:
            break
    return depth_by_node, truncated, interface_truncated


def _collect_callback_reachable_body_summaries(
    dex_objects, callback_method_ids, forward, player_roots, relations,
    body_index, interface_implementor_index, class_flags, interface_owners,
    truncated_nodes,
):
    """Summarize bounded callback-reachable bodies with no raw vendor symbols."""
    report = {}
    for callback_key, roots in sorted(callback_method_ids.items()):
        depths, graph_truncated, interface_truncated = _bounded_reachable_nodes(
            roots, forward, truncated_nodes=truncated_nodes
        )
        depth_counts = Counter(str(depth) for depth in depths.values())
        owner_families = defaultdict(Counter)
        selected_nodes = [
            node for node, depth in depths.items()
            if depth <= MAX_CALLBACK_REACHABLE_SUMMARY_DEPTH
        ]
        for dex_index, method_id in depths:
            if dex_index < 0 or dex_index >= len(dex_objects):
                continue
            dex = dex_objects[dex_index]
            if method_id < 0 or method_id >= dex.method_count:
                continue
            owner, _name, _proto_index = dex.method_signature(method_id)
            owner_families[str(depths[(dex_index, method_id)])][
                _owner_family(owner)
            ] += 1

        selected_nodes.sort(key=lambda node: (depths[node], node))
        summary_nodes = selected_nodes[:MAX_CALLBACK_REACHABLE_BODY_SUMMARIES]
        wanted_by_dex = defaultdict(set)
        for dex_index, method_id in summary_nodes:
            wanted_by_dex[dex_index].add(method_id)

        metadata_by_dex = {
            dex_index: _selected_code_method_metadata(dex, wanted_by_dex.get(dex_index, set()))
            for dex_index, dex in enumerate(dex_objects)
        }
        code_by_node = {}
        for dex_index, dex in enumerate(dex_objects):
            wanted = wanted_by_dex.get(dex_index, set())
            if not wanted:
                continue
            remaining = set(wanted)
            for method_id, code in dex.code_methods():
                if method_id in remaining:
                    code_by_node[(dex_index, method_id)] = code
                    remaining.remove(method_id)
                    if not remaining:
                        break

        bodies = []
        missing = 0
        for node in summary_nodes:
            dex_index, method_id = node
            code = code_by_node.get(node)
            if code is None:
                missing += 1
                continue
            summary = _summarize_callback_implementor_body(
                dex_objects[dex_index], code, dex_index, dex_objects, method_id,
                player_roots, relations, body_index,
                interface_implementor_index, class_flags, interface_owners,
                metadata_by_dex.get(dex_index, {}).get(method_id),
            )
            summary["depth"] = depths[node]
            bodies.append(summary)

        report[callback_key] = {
            "reachable_node_count": len(depths),
            "reachable_node_counts_by_depth": dict(sorted(depth_counts.items())),
            "reachable_owner_families_by_depth": {
                depth: dict(sorted(counts.items()))
                for depth, counts in sorted(owner_families.items())
            },
            "summarized_body_count": len(bodies),
            "missing_body_count": missing,
            "body_summary_limit_truncated": len(selected_nodes) > MAX_CALLBACK_REACHABLE_BODY_SUMMARIES,
            "graph_truncated": graph_truncated,
            "interface_dispatch_truncated": interface_truncated,
            "bodies": bodies,
        }
    return report


def _scan_dex(
    dex, player_roots, relations, dex_index=0, body_index=None,
    local_body_index=None, class_flags=None, interface_owners=None,
    interface_implementor_index=None,
):
    body_index = body_index or {}
    local_body_index = local_body_index or {}
    class_flags = class_flags or {}
    interface_owners = interface_owners or set()
    interface_implementor_index = interface_implementor_index or {}
    method_actions = {}
    player_api_refs = Counter()
    seek_shapes = Counter()
    for method_id in range(dex.method_count):
        owner, name = dex.method(method_id)
        if name not in CONTROL_METHOD_NAMES or not _is_player_owner(owner, player_roots, relations):
            continue
        _owner, _name, proto_index = dex.method_signature(method_id)
        proto = _proto_descriptor(dex, proto_index)
        action = _action_for_player_method(owner, name, proto, player_roots, relations)
        if action:
            method_actions[method_id] = action
            player_api_refs[action] += 1
            if action == "SEEK":
                seek_shapes[
                    "POSITION_ONLY" if proto == "(J)V"
                    else "ITEM_INDEX_AND_POSITION" if proto == "(IJ)V"
                    else "OTHER_SHAPE"
                ] += 1

    global_method_actions = _global_method_action_index(
        dex_index, method_actions
    )
    call_sites = Counter()
    callers = defaultdict(set)
    caller_families = defaultdict(lambda: defaultdict(set))
    callback_method_bodies = Counter()
    callback_bodies_calling_player = Counter()
    ui_listener_bodies_calling_player = Counter()
    kotlin_bodies_calling_player = Counter()
    platform_set_callback_calls = 0
    media3_set_callback_calls = 0
    platform_transport_calls = 0
    media3_transport_calls = 0
    platform_transport_actions = Counter()
    media3_transport_actions = Counter()
    named_control_calls = defaultdict(Counter)
    named_control_callers = defaultdict(Counter)
    callback_method_ids = defaultdict(set)
    callback_to_player = defaultdict(Counter)
    named_control_targets = defaultdict(set)
    named_control_target_details = defaultdict(Counter)
    named_control_callsite_callers = defaultdict(set)
    named_control_callsite_ancestor_families = defaultdict(Counter)
    callback_direct_dispatch_edges = defaultdict(Counter)
    callback_implementor_nodes = defaultdict(set)
    dispatch_forward = defaultdict(set)
    dispatch_reverse = defaultdict(set)
    interface_dispatch_edges = 0
    interface_dispatch_truncated = 0
    global_dispatch_forward = defaultdict(set)
    global_callback_method_ids = defaultdict(set)
    global_named_control_targets = defaultdict(set)
    global_cross_dex_dispatch_edges = 0
    global_interface_dispatch_edges = 0
    global_interface_dispatch_truncated = 0
    global_interface_dispatch_truncated_nodes = set()
    global_callback_interface_dispatch_truncated = Counter()
    code_method_ids = set()
    code_bodies = 0
    undecoded = 0
    reverse = defaultdict(set)
    forward = defaultdict(set)

    for caller_id, code in dex.code_methods():
        code_bodies += 1
        code_method_ids.add(caller_id)
        owner, name, _proto_index = dex.method_signature(caller_id)
        callback = _callback_family(owner, relations)
        is_ui = _ui_listener(owner, relations)
        is_kotlin = _kotlin_callback(owner, relations) or name in ("invoke", "invokeSuspend")
        callback_key = None
        if callback and name in CALLBACK_ACTIONS:
            callback_key = callback + "_" + CALLBACK_ACTIONS[name]
            callback_method_bodies[callback_key] += 1
            callback_method_ids[callback_key].add(caller_id)
            global_callback_method_ids[callback_key].add((dex_index, caller_id))
        caller_family = _caller_family(owner, name, player_roots, relations)
        try:
            invokes = list(_decoded_invoke_edges(code))
        except FlowDecodeError:
            undecoded += 1
            continue
        body_actions = set()
        for target_id, opcode in invokes:
            if target_id >= dex.method_count:
                continue
            reverse[target_id].add(caller_id)
            forward[caller_id].add(target_id)
            dispatch_reverse[target_id].add(caller_id)
            dispatch_forward[caller_id].add(target_id)
            target_owner, target_name, target_proto_index = dex.method_signature(target_id)
            target_proto = _safe_proto_descriptor(dex, target_proto_index)
            if target_proto is None:
                target_proto = "PROTO_PARAMETER_COUNT_BOUND"
            target_signature = (target_owner, target_name, target_proto)
            target_kind = _owner_kind(target_owner, class_flags, interface_owners)
            caller_node = (dex_index, caller_id)
            for body_dex, body_method_id in body_index.get(target_signature, ()):
                body_node = (body_dex, body_method_id)
                if body_node not in global_dispatch_forward[caller_node]:
                    global_dispatch_forward[caller_node].add(body_node)
                    if body_dex != dex_index:
                        global_cross_dex_dispatch_edges += 1
            if target_id in method_actions:
                player_node = (dex_index, target_id)
                global_dispatch_forward[caller_node].add(player_node)
            target_family = _owner_family(target_owner)
            invoke_kind = _invoke_kind(opcode)
            for local_method_id in local_body_index.get(target_signature, ()):
                dispatch_forward[caller_id].add(local_method_id)
                dispatch_reverse[local_method_id].add(caller_id)
            if target_owner == PLATFORM_SESSION and target_name == "setCallback":
                platform_set_callback_calls += 1
            if target_owner == MEDIA3_SESSION and target_name == "setCallback":
                media3_set_callback_calls += 1
            platform_action = _platform_transport_action(target_owner, target_name)
            if platform_action:
                platform_transport_calls += 1
                platform_transport_actions[platform_action] += 1
            media3_action = _media3_transport_action(target_owner, target_name)
            if media3_action:
                media3_transport_calls += 1
                media3_transport_actions[media3_action] += 1
            named_action = _named_control_action(target_name)
            if named_action:
                named_target_family = _named_control_target_family(
                    target_owner, player_roots, relations
                )
                named_control_calls[named_action][named_target_family] += 1
                named_control_targets[named_action].add(target_id)
                global_named_control_targets[named_action].add((dex_index, target_id))
                named_control_callers[named_action][caller_family] += 1
                named_control_target_details[named_action][
                    (target_owner, target_name, target_proto, invoke_kind)
                ] += 1
                named_control_callsite_callers[named_action].add(caller_id)

            if (
                invoke_kind in ("INTERFACE", "VIRTUAL")
                and target_kind in ("INTERFACE", "EXTERNAL_INTERFACE", "ABSTRACT_CLASS")
            ):
                global_implementors = interface_implementor_index.get(target_signature, ())
                if len(global_implementors) > MAX_INTERFACE_IMPLEMENTORS_PER_CALLSITE:
                    global_interface_dispatch_truncated += 1
                    global_interface_dispatch_truncated_nodes.add(caller_node)
                    if callback_key is not None:
                        global_callback_interface_dispatch_truncated[callback_key] += 1
                else:
                    for implementor_dex, implementor_method_id in global_implementors:
                        implementor_node = (implementor_dex, implementor_method_id)
                        if implementor_node not in global_dispatch_forward[caller_node]:
                            global_dispatch_forward[caller_node].add(implementor_node)
                            global_interface_dispatch_edges += 1
                            if implementor_dex != dex_index:
                                global_cross_dex_dispatch_edges += 1

            relevant_dispatch_caller = (
                callback_key is not None
                or is_kotlin
                or named_action is not None
                or caller_family in (
                    "YANDEX_APP", "MUSIC_HOST", "ANDROID_UI_LISTENER",
                    "PLATFORM_MEDIA_SESSION_CALLBACK",
                    "MEDIA3_MEDIA_SESSION_CALLBACK",
                )
            )
            if (
                relevant_dispatch_caller
                and invoke_kind in ("INTERFACE", "VIRTUAL")
                and target_kind in ("INTERFACE", "EXTERNAL_INTERFACE", "ABSTRACT_CLASS")
            ):
                implementors = interface_implementor_index.get(target_signature, ())
                if len(implementors) > MAX_INTERFACE_IMPLEMENTORS_PER_CALLSITE:
                    interface_dispatch_truncated += 1
                else:
                    for implementor_dex, implementor_method_id in implementors:
                        if implementor_dex == dex_index:
                            dispatch_forward[caller_id].add(implementor_method_id)
                            dispatch_reverse[implementor_method_id].add(caller_id)
                            interface_dispatch_edges += 1

            if callback_key is not None:
                method_category = _media_command_category(
                    target_name, target_kind, target_family, target_owner
                )
                if (
                    target_kind in ("INTERFACE", "EXTERNAL_INTERFACE", "ABSTRACT_CLASS")
                    or target_family in (
                        "PLATFORM_MEDIA_SESSION", "ANDROID_SUPPORT_MEDIA_COMPAT",
                        "ANDROIDX_MEDIA_COMPAT", "MEDIA3_SESSION", "MEDIA3",
                        "ANDROIDX_MEDIA", "YANDEX_APP", "ANDROID_FRAMEWORK",
                        "JAVA_RUNTIME", "KOTLIN_RUNTIME",
                    )
                    and method_category != "OTHER_METHOD"
                ):
                    summary = _target_resolution(
                        target_owner, target_name, target_proto, dex_index,
                        body_index, interface_implementor_index,
                        class_flags, interface_owners,
                    )
                    edge_key = (
                        "FP_" + summary["fingerprint"]
                        + "_FAMILY_" + summary["owner_family"]
                        + "_OWNER_" + summary["owner_kind"]
                        + "_DISPATCH_" + invoke_kind
                        + "_METHOD_" + method_category
                        + "_PROTO_" + summary["proto_shape"]
                        + "_RESOLUTION_" + summary["resolution"]
                        + "_EXACT_SAME_" + str(summary["exact_same_dex_bodies"])
                        + "_EXACT_CROSS_" + str(summary["exact_cross_dex_bodies"])
                        + "_IMPL_SAME_" + str(summary["implementor_same_dex_bodies"])
                        + "_IMPL_CROSS_" + str(summary["implementor_cross_dex_bodies"])
                    )
                    callback_direct_dispatch_edges[callback_key][edge_key] += 1
                    if invoke_kind in ("INTERFACE", "VIRTUAL") and target_kind in (
                        "INTERFACE", "EXTERNAL_INTERFACE", "ABSTRACT_CLASS"
                    ):
                        resolved_nodes = set(body_index.get(target_signature, ()))
                        resolved_nodes.update(interface_implementor_index.get(target_signature, ()))
                        callback_implementor_nodes[(
                            callback_key, summary["fingerprint"]
                        )].update(resolved_nodes)
            action = method_actions.get(target_id)
            if action:
                call_sites[action] += 1
                callers[action].add(caller_id)
                caller_families[action][_caller_family(
                    owner, name, player_roots, relations
                )].add(caller_id)
                body_actions.add(action)
        if callback and body_actions:
            for action in body_actions:
                callback_bodies_calling_player[callback + "_" + action] += 1
        if is_ui and body_actions:
            for action in body_actions:
                ui_listener_bodies_calling_player[action] += 1
        if is_kotlin and body_actions:
            for action in body_actions:
                kotlin_bodies_calling_player[action] += 1

    # Inspect the concrete method bodies referenced by generic named controls.
    # This helps distinguish a Player wrapper from an unrelated same-name method.
    named_target_body_presence = defaultdict(Counter)
    named_target_player_reachability = defaultdict(Counter)
    for action, target_ids in named_control_targets.items():
        for target_id in target_ids:
            if target_id not in code_method_ids:
                named_target_body_presence[action]["NO_BODY_IN_THIS_DEX"] += 1
                continue
            named_target_body_presence[action]["BODY_PRESENT"] += 1
            reachable = _reachable_player_actions(
                target_id, forward, method_actions, max_depth=5
            )
            for player_action, depth in reachable.items():
                named_target_player_reachability[action][
                    player_action + "_DEPTH_" + str(depth)
                ] += 1

    # Follow callback bodies through bounded direct invoke edges. A reachable
    # Player call is still only a static path candidate, not runtime dispatch.
    for callback_key, method_ids in callback_method_ids.items():
        for callback_method_id in method_ids:
            reachable = _reachable_player_actions(
                callback_method_id, forward, method_actions, max_depth=5
            )
            for action, depth in reachable.items():
                callback_to_player[callback_key][action + "_DEPTH_" + str(depth)] += 1

    callback_to_player_with_interface_dispatch = defaultdict(Counter)
    for callback_key, method_ids in callback_method_ids.items():
        for callback_method_id in method_ids:
            reachable = _reachable_player_actions(
                callback_method_id, dispatch_forward, method_actions, max_depth=5
            )
            for action, depth in reachable.items():
                callback_to_player_with_interface_dispatch[callback_key][
                    action + "_DEPTH_" + str(depth)
                ] += 1

    named_target_player_with_interface_dispatch = defaultdict(Counter)
    for action, target_ids in named_control_targets.items():
        for target_id in target_ids:
            reachable = _reachable_player_actions(
                target_id, dispatch_forward, method_actions, max_depth=5
            )
            for player_action, depth in reachable.items():
                named_target_player_with_interface_dispatch[action][
                    player_action + "_DEPTH_" + str(depth)
                ] += 1

    named_control_target_package_resolution = defaultdict(Counter)
    for action, details in named_control_target_details.items():
        for (target_owner, target_name, target_proto, invoke_kind), count in details.items():
            summary = _target_resolution(
                target_owner, target_name, target_proto, dex_index,
                body_index, interface_implementor_index,
                class_flags, interface_owners,
            )
            resolution_key = (
                "FP_" + summary["fingerprint"]
                + "_FAMILY_" + summary["owner_family"]
                + "_OWNER_" + summary["owner_kind"]
                + "_DISPATCH_" + invoke_kind
                + "_PROTO_" + summary["proto_shape"]
                + "_RESOLUTION_" + summary["resolution"]
                + "_EXACT_SAME_" + str(summary["exact_same_dex_bodies"])
                + "_EXACT_CROSS_" + str(summary["exact_cross_dex_bodies"])
                + "_IMPL_SAME_" + str(summary["implementor_same_dex_bodies"])
                + "_IMPL_CROSS_" + str(summary["implementor_cross_dex_bodies"])
            )
            named_control_target_package_resolution[action][resolution_key] += count

    for action, caller_ids in named_control_callsite_callers.items():
        for caller_id in caller_ids:
            for family in _ancestor_families(
                caller_id, dispatch_reverse, dex, player_roots, relations
            ):
                named_control_callsite_ancestor_families[action][family] += 1

    ancestor_counts = defaultdict(Counter)
    control_path_shapes = defaultdict(Counter)
    caller_counts = {}
    family_counts = {}
    graph_truncated = {}
    for action, method_ids in callers.items():
        selected = sorted(method_ids)
        graph_truncated[action] = len(selected) > MAX_DIRECT_CALLERS_PER_ACTION
        selected = selected[:MAX_DIRECT_CALLERS_PER_ACTION]
        caller_counts[action] = len(method_ids)
        family_counts[action] = {
            family: len(ids) for family, ids in caller_families[action].items()
        }
        for method_id in selected:
            for family in _ancestor_families(
                method_id, reverse, dex, player_roots, relations
            ):
                ancestor_counts[action][family] += 1
            direct_owner, direct_name, _ = dex.method_signature(method_id)
            direct_family = _caller_family(
                direct_owner, direct_name, player_roots, relations
            )
            if direct_family in (
                "PLATFORM_MEDIA_SESSION_CALLBACK",
                "MEDIA3_MEDIA_SESSION_CALLBACK",
                "ANDROID_UI_LISTENER",
                "KOTLIN_LAMBDA_OR_COROUTINE",
            ):
                control_path_shapes[action][
                    _compact_control_path([direct_family])
                ] += 1
            frontier = [(method_id, [direct_family], {method_id})]
            for _depth in range(3):
                next_frontier = []
                for current_id, path_families, seen_path in frontier:
                    for parent_id in sorted(reverse.get(current_id, set()))[:MAX_GRAPH_NODES_PER_DEPTH]:
                        if parent_id in seen_path:
                            continue
                        parent_owner, parent_name, _ = dex.method_signature(parent_id)
                        parent_family = _caller_family(
                            parent_owner, parent_name, player_roots, relations
                        )
                        new_path = [parent_family] + path_families
                        if parent_family in (
                            "PLATFORM_MEDIA_SESSION_CALLBACK",
                            "MEDIA3_MEDIA_SESSION_CALLBACK",
                            "ANDROID_UI_LISTENER",
                            "KOTLIN_LAMBDA_OR_COROUTINE",
                        ):
                            control_path_shapes[action][
                                _compact_control_path(new_path)
                            ] += 1
                        next_frontier.append((
                            parent_id, new_path, seen_path | {parent_id}
                        ))
                frontier = next_frontier[:MAX_GRAPH_NODES_PER_DEPTH]
                if not frontier:
                    break

    return {
        "code_bodies": code_bodies,
        "undecoded_code_bodies": undecoded,
        "player_api_method_refs": player_api_refs,
        "player_control_callsites": call_sites,
        "unique_direct_callers": caller_counts,
        "direct_caller_families": family_counts,
        "direct_caller_graph_truncated": graph_truncated,
        "ancestor_families_within_three_direct_edges": ancestor_counts,
        "control_path_shapes_within_three_direct_edges": control_path_shapes,
        "named_control_callsites_by_action_and_target_family": named_control_calls,
        "named_control_callsites_by_action_and_caller_family": named_control_callers,
        "callback_to_player_reachability_within_five_edges": callback_to_player,
        "named_control_target_body_presence": named_target_body_presence,
        "named_control_target_player_reachability_within_five_edges": named_target_player_reachability,
        "named_control_target_package_resolution": named_control_target_package_resolution,
        "named_control_callsite_ancestor_families_with_same_dex_interface_dispatch": named_control_callsite_ancestor_families,
        "callback_direct_dispatch_edges": callback_direct_dispatch_edges,
        "callback_implementor_nodes": callback_implementor_nodes,
        "callback_to_player_reachability_with_same_dex_interface_dispatch_within_five_edges": callback_to_player_with_interface_dispatch,
        "named_control_target_player_reachability_with_same_dex_interface_dispatch_within_five_edges": named_target_player_with_interface_dispatch,
        "same_dex_interface_dispatch_edges": interface_dispatch_edges,
        "interface_dispatch_callsite_truncated": interface_dispatch_truncated,
        "global_dispatch_forward": global_dispatch_forward,
        "global_method_actions": global_method_actions,
        "global_callback_method_ids": global_callback_method_ids,
        "global_named_control_targets": global_named_control_targets,
        "global_cross_dex_dispatch_edges": global_cross_dex_dispatch_edges,
        "global_interface_dispatch_edges": global_interface_dispatch_edges,
        "global_interface_dispatch_truncated": global_interface_dispatch_truncated,
        "global_interface_dispatch_truncated_nodes": global_interface_dispatch_truncated_nodes,
        "global_callback_interface_dispatch_truncated": global_callback_interface_dispatch_truncated,
        "seek_call_shapes": seek_shapes,
        "callback_method_bodies": callback_method_bodies,
        "callback_bodies_calling_player": callback_bodies_calling_player,
        "ui_listener_bodies_calling_player": ui_listener_bodies_calling_player,
        "kotlin_callback_bodies_calling_player": kotlin_bodies_calling_player,
        "platform_set_callback_callsites": platform_set_callback_calls,
        "media3_set_callback_callsites": media3_set_callback_calls,
        "platform_transport_control_callsites": platform_transport_calls,
        "platform_transport_control_callsites_by_action": platform_transport_actions,
        "media3_transport_control_callsites": media3_transport_calls,
        "media3_transport_control_callsites_by_action": media3_transport_actions,
    }


class AuditFailure(Exception):
    def __init__(self, stage, reason):
        super().__init__(reason)
        self.stage = stage
        self.reason = reason


SAFE_REASON_CODES = {
    "TRUSTED_CI_BRANCH_REQUIRED",
    "XAPK_IDENTITY_MISMATCH",
    "XAPK_SIGNATURE_IDENTITY_MISMATCH",
    "SIGNED_SPLIT_COUNT_INVALID",
    "SIGNED_ISSUER_VERIFICATION_FAILED",
    "SIGNED_SPLIT_ZIP_CRC",
    "DEX_SIZE_BOUND",
    "DEX_COUNT_BOUND",
    "DEX_MISSING",
    "INTERFACE_HEADER_BOUND",
    "INTERFACE_LIST_BOUND",
    "PROTO_INDEX",
    "PROTO_TABLE_BOUND",
    "PROTO_PARAMETERS_BOUND",
    "PROTO_PARAMETER_COUNT_BOUND",
    "CODE_BODY_COUNT_BOUND",
}


def _signed_original_exoplayer_stop_contract(dexes, relations, body_index):
    """Bounded exact d hierarchy check, not an inferred or guessed method name.

    Only stable Media3 'stop' / 'play' / 'pause' ABI shapes are counted.
    The public visibility and correct Looper remain runtime requirements.
    """
    owner = "Landroidx/media3/exoplayer/d;"
    pending = [owner]
    hierarchy = set()
    while pending and len(hierarchy) < 40:
        current = pending.pop()
        if current in hierarchy or current == "Ljava/lang/Object;":
            continue
        hierarchy.add(current)
        pending.extend(relations.get(current, ()))
    if pending:
        raise ValueError("PLAYER_HIERARCHY_BOUND")
    refs = {name: set() for name in ("play", "pause", "stop")}
    application_looper_owners = set()
    named_application_looper_owners = set()
    application_looper_candidates = set()
    implementation_looper_method_ids = {}
    for dex_index, dex in enumerate(dexes):
        for i in range(dex.method_count):
            defined_owner, name, proto_id = dex.method_signature(i)
            if defined_owner not in hierarchy:
                continue
            descriptor = _safe_proto_descriptor(dex, proto_id)
            if name in refs and descriptor == "()V":
                refs[name].add(defined_owner)
            if descriptor == "()Landroid/os/Looper;":
                application_looper_owners.add(defined_owner)
                application_looper_candidates.add((defined_owner, name))
                if defined_owner == owner:
                    implementation_looper_method_ids.setdefault(
                        dex_index, set()).add(i)
                if name == "getApplicationLooper":
                    named_application_looper_owners.add(defined_owner)
    stop_body = any(
        body_owner in hierarchy and name == "stop" and proto == "()V"
        for body_owner, name, proto in body_index
    )
    public_player_looper_impl = False
    for dex_index, method_ids in implementation_looper_method_ids.items():
        metadata = _selected_code_method_metadata(dexes[dex_index], method_ids)
        if any((item.get("access_flags", 0) & 0x1)
                and not (item.get("access_flags", 0) & 0x8)
                for item in metadata.values()):
            public_player_looper_impl = True
    if not refs["stop"] or not stop_body:
        raise ValueError("SIGNED_EXOPLAYER_STOP_METHOD_OR_BODY_MISSING")
    if not application_looper_owners or not public_player_looper_impl:
        raise ValueError("SIGNED_EXOPLAYER_PUBLIC_APPLICATION_LOOPER_IMPL_MISSING")
    return {
        "signed_original_exoplayer_d_class_in_graph": owner in relations,
        "public_noarg_void_method_refs_on_class_or_parents": {
            name: bool(refs[name]) for name in ("play", "pause", "stop")
        },
        "player_application_looper_shape_present": bool(application_looper_owners),
        "player_application_looper_shape_owner_count": len(application_looper_owners),
        "player_application_looper_name_preserved": bool(named_application_looper_owners),
        "player_application_looper_public_on_exoplayer_d": public_player_looper_impl,
        "player_application_looper_candidates": [
            {"owner": owner, "method": name}
            for owner, name in sorted(application_looper_candidates)
        ],
        "stop_declared_directly_on_d": owner in refs["stop"],
        "stop_code_body_in_player_hierarchy": stop_body,
        "exoplayer_stop_runtime_receiver_and_thread_proven": False,
        "actual_method_public_visibility_proven": False,
    }


def _signed_publisher_media_id_reload_callbacks(relations, body_index):
    """Only exact platform/compat callback overrides, not a callgraph census.

    A media-ID transport dispatch cannot load a new FileInfo if its selected
    publisher session does not provide any such callback. Counts alone do
    NOT prove the session selects a fresh MediaSource.
    """
    callback_roots = (
        "Landroid/media/session/MediaSession$Callback;",
        "Landroid/support/v4/media/session/MediaSessionCompat$Callback;",
        "Landroidx/media/session/MediaSessionCompat$Callback;",
    )
    interesting = (
        "onPlayFromMediaId", "onPrepareFromMediaId",
        "onSkipToNext", "onSkipToPrevious",
    )
    found = {name: 0 for name in interesting}
    for owner, name, proto in body_index:
        if name not in found or proto != "(Ljava/lang/String;Landroid/os/Bundle;)V" and (
                name in ("onPlayFromMediaId", "onPrepareFromMediaId")):
            continue
        if name in ("onSkipToNext", "onSkipToPrevious") and proto != "()V":
            continue
        if any(owner != root and _is_assignable(owner, root, relations)
               for root in callback_roots):
            found[name] += 1
    return {
        "concrete_callback_bodies_by_name": found,
        "any_media_id_reload_callback_body": (
            found["onPlayFromMediaId"] + found["onPrepareFromMediaId"] > 0),
        "current_selected_session_is_this_callback_proven": False,
        "fresh_fileinfo_and_source_construction_proven": False,
    }


def scan_signed_xapk(path):
    stage = "CI_GUARD"
    try:
        if (
            os.getenv("GITHUB_ACTIONS") != "true"
            or os.getenv("GITHUB_REPOSITORY") != "manufact-test/nomusic"
            or os.getenv("GITHUB_REF_NAME")
            != "experiment/android-a1-metrica-init-state-observer-arm13-20261112"
        ):
            raise ValueError("TRUSTED_CI_BRANCH_REQUIRED")
        stage = "XAPK_IDENTITY"
        if not path.is_file() or path.is_symlink() or path.stat().st_size != EXPECTED_LEN:
            raise ValueError("XAPK_IDENTITY_MISMATCH")
        with path.open("rb") as file:
            if hashlib.file_digest(file, "sha256").hexdigest() != EXPECTED_SHA:
                raise ValueError("XAPK_SIGNATURE_IDENTITY_MISMATCH")

        stage = "SIGNED_SPLITS"
        with tempfile.TemporaryDirectory(prefix="celikom-a1-player-control-") as tmp:
            splits = unbundle_candidate(path, Path(tmp))
            if len(splits) != 16:
                raise ValueError("SIGNED_SPLIT_COUNT_INVALID")
            attest = verify_split_set(splits)
            if attest.get("verified_issuer_signed_splits") != 16 or (
                attest.get("all_apks_cryptographically_signed") is not True
            ):
                raise ValueError("SIGNED_ISSUER_VERIFICATION_FAILED")

            payloads = []
            for split in splits:
                with zipfile.ZipFile(split) as archive:
                    if archive.testzip() is not None:
                        raise ValueError("SIGNED_SPLIT_ZIP_CRC")
                    for member in archive.infolist():
                        if not re.fullmatch(r"classes[0-9]*\.dex", member.filename):
                            continue
                        if member.file_size > 120 * 1024 * 1024 or member.file_size < 100:
                            raise ValueError("DEX_SIZE_BOUND")
                        payloads.append(archive.read(member))
                        if len(payloads) > MAX_DEX:
                            raise ValueError("DEX_COUNT_BOUND")
            if not payloads:
                raise ValueError("DEX_MISSING")

        stage = "DEX_METADATA"
        all_relations = {}
        all_method_names = defaultdict(set)
        dex_objects = []
        for payload in payloads:
            dex = Dex(payload)
            dex_objects.append(dex)
            for owner, parents in _class_relations(dex).items():
                all_relations.setdefault(owner, set()).update(parents)
            for method_id in range(dex.method_count):
                owner, name = dex.method(method_id)
                all_method_names[owner].add(name)

        player_roots, player_discovery = _discover_player_roots(
            all_relations, all_method_names
        )
        all_class_flags = {}
        all_interface_owners = set()
        global_body_index = defaultdict(list)
        local_body_indexes = []
        body_inventory_proto_bound_skips = 0
        for dex_index, dex in enumerate(dex_objects):
            all_class_flags.update(_class_access_flags(dex))
            for interfaces in _class_interface_parents(dex).values():
                all_interface_owners.update(interfaces)
            local_index = defaultdict(list)
            for method_id, _code in dex.code_methods():
                owner, name, proto_index = dex.method_signature(method_id)
                proto = _safe_proto_descriptor(dex, proto_index)
                if proto is None:
                    body_inventory_proto_bound_skips += 1
                    continue
                signature = (owner, name, proto)
                global_body_index[signature].append((dex_index, method_id))
                local_index[signature].append(method_id)
            local_body_indexes.append(local_index)
        all_interface_owners.update(
            owner for owner, flags in all_class_flags.items() if flags & 0x200
        )
        dispatch_owners = set(all_interface_owners)
        dispatch_owners.update(
            owner for owner, flags in all_class_flags.items() if flags & 0x400
        )
        interface_implementor_index = _build_interface_implementor_index(
            global_body_index, all_relations, dispatch_owners
        )
        stage = "DEX_CALLSITE_SCAN"
        totals = {
            "code_bodies": 0,
            "undecoded_code_bodies": 0,
            "player_api_method_refs": Counter(),
            "player_control_callsites": Counter(),
            "unique_direct_callers": Counter(),
            "direct_caller_families": defaultdict(Counter),
            "direct_caller_graph_truncated": Counter(),
            "ancestor_families_within_three_direct_edges": defaultdict(Counter),
            "seek_call_shapes": Counter(),
            "callback_method_bodies": Counter(),
            "callback_bodies_calling_player": Counter(),
            "control_path_shapes_within_three_direct_edges": defaultdict(Counter),
            "named_control_callsites_by_action_and_target_family": defaultdict(Counter),
            "named_control_callsites_by_action_and_caller_family": defaultdict(Counter),
            "callback_to_player_reachability_within_five_edges": defaultdict(Counter),
            "named_control_target_body_presence": defaultdict(Counter),
            "named_control_target_player_reachability_within_five_edges": defaultdict(Counter),
            "named_control_target_package_resolution": defaultdict(Counter),
            "named_control_callsite_ancestor_families_with_same_dex_interface_dispatch": defaultdict(Counter),
            "callback_direct_dispatch_edges": defaultdict(Counter),
            "callback_to_player_reachability_with_same_dex_interface_dispatch_within_five_edges": defaultdict(Counter),
            "named_control_target_player_reachability_with_same_dex_interface_dispatch_within_five_edges": defaultdict(Counter),
            "same_dex_interface_dispatch_edges": 0,
            "interface_dispatch_callsite_truncated": 0,
            "body_inventory_proto_bound_skips": 0,
            "platform_transport_control_callsites_by_action": Counter(),
            "media3_transport_control_callsites_by_action": Counter(),
            "ui_listener_bodies_calling_player": Counter(),
            "kotlin_callback_bodies_calling_player": Counter(),
            "platform_set_callback_callsites": 0,
            "media3_set_callback_callsites": 0,
            "platform_transport_control_callsites": 0,
            "media3_transport_control_callsites": 0,
        }
        global_dispatch_forward = defaultdict(set)
        global_method_actions = {}
        global_callback_method_ids = defaultdict(set)
        global_callback_implementor_nodes = defaultdict(set)
        global_named_control_targets = defaultdict(set)
        global_cross_dex_dispatch_edges = 0
        global_interface_dispatch_edges = 0
        global_interface_dispatch_truncated = 0
        global_interface_dispatch_truncated_nodes = set()
        global_callback_interface_dispatch_truncated = Counter()
        for dex_index, dex in enumerate(dex_objects):
            result = _scan_dex(
                dex, player_roots, all_relations, dex_index,
                global_body_index, local_body_indexes[dex_index],
                all_class_flags, all_interface_owners, interface_implementor_index,
            )
            for caller_node, targets in result["global_dispatch_forward"].items():
                global_dispatch_forward[caller_node].update(targets)
            global_method_actions.update(result["global_method_actions"])
            for callback_key, nodes in result["global_callback_method_ids"].items():
                global_callback_method_ids[callback_key].update(nodes)
            for key, nodes in result["callback_implementor_nodes"].items():
                global_callback_implementor_nodes[key].update(nodes)
            for action, nodes in result["global_named_control_targets"].items():
                global_named_control_targets[action].update(nodes)
            global_cross_dex_dispatch_edges += result["global_cross_dex_dispatch_edges"]
            global_interface_dispatch_edges += result["global_interface_dispatch_edges"]
            global_interface_dispatch_truncated += result["global_interface_dispatch_truncated"]
            global_interface_dispatch_truncated_nodes.update(
                result["global_interface_dispatch_truncated_nodes"]
            )
            global_callback_interface_dispatch_truncated.update(
                result["global_callback_interface_dispatch_truncated"]
            )
            totals["code_bodies"] += result["code_bodies"]
            totals["undecoded_code_bodies"] += result["undecoded_code_bodies"]
            if totals["code_bodies"] > MAX_CODE_BODIES:
                raise ValueError("CODE_BODY_COUNT_BOUND")
            for key in (
                "player_api_method_refs",
                "player_control_callsites",
                "unique_direct_callers",
                "seek_call_shapes",
                "callback_method_bodies",
                "callback_bodies_calling_player",
                "platform_transport_control_callsites_by_action",
                "media3_transport_control_callsites_by_action",
                "ui_listener_bodies_calling_player",
                "kotlin_callback_bodies_calling_player",
            ):
                totals[key].update(result[key])
            for action, families in result["direct_caller_families"].items():
                totals["direct_caller_families"][action].update(families)
            for action, shapes in result["control_path_shapes_within_three_direct_edges"].items():
                totals["control_path_shapes_within_three_direct_edges"][action].update(shapes)
            for action, families in result["named_control_callsites_by_action_and_target_family"].items():
                totals["named_control_callsites_by_action_and_target_family"][action].update(families)
            for action, families in result["named_control_callsites_by_action_and_caller_family"].items():
                totals["named_control_callsites_by_action_and_caller_family"][action].update(families)
            for callback_key, actions in result["callback_to_player_reachability_within_five_edges"].items():
                totals["callback_to_player_reachability_within_five_edges"][callback_key].update(actions)
            for action, counts in result["named_control_target_body_presence"].items():
                totals["named_control_target_body_presence"][action].update(counts)
            for action, counts in result["named_control_target_player_reachability_within_five_edges"].items():
                totals["named_control_target_player_reachability_within_five_edges"][action].update(counts)
            for action, counts in result["named_control_target_package_resolution"].items():
                totals["named_control_target_package_resolution"][action].update(counts)
            for action, counts in result["named_control_callsite_ancestor_families_with_same_dex_interface_dispatch"].items():
                totals["named_control_callsite_ancestor_families_with_same_dex_interface_dispatch"][action].update(counts)
            for callback_key, counts in result["callback_direct_dispatch_edges"].items():
                totals["callback_direct_dispatch_edges"][callback_key].update(counts)
            for callback_key, counts in result["callback_to_player_reachability_with_same_dex_interface_dispatch_within_five_edges"].items():
                totals["callback_to_player_reachability_with_same_dex_interface_dispatch_within_five_edges"][callback_key].update(counts)
            for action, counts in result["named_control_target_player_reachability_with_same_dex_interface_dispatch_within_five_edges"].items():
                totals["named_control_target_player_reachability_with_same_dex_interface_dispatch_within_five_edges"][action].update(counts)
            totals["same_dex_interface_dispatch_edges"] += result["same_dex_interface_dispatch_edges"]
            totals["interface_dispatch_callsite_truncated"] += result["interface_dispatch_callsite_truncated"]
            for action, count in result["direct_caller_graph_truncated"].items():
                totals["direct_caller_graph_truncated"][action] += int(count)
            for action, families in result["ancestor_families_within_three_direct_edges"].items():
                totals["ancestor_families_within_three_direct_edges"][action].update(families)
            for key in (
                "platform_set_callback_callsites",
                "media3_set_callback_callsites",
                "platform_transport_control_callsites",
                "media3_transport_control_callsites",
            ):
                totals[key] += result[key]

        global_callback_to_player = defaultdict(Counter)
        global_callback_reachability_truncated = Counter()
        for callback_key, nodes in global_callback_method_ids.items():
            for node in nodes:
                reachable, truncated = _reachable_player_actions_bounded(
                    node, global_dispatch_forward, global_method_actions,
                    max_depth=MAX_GLOBAL_GRAPH_REACHABILITY_DEPTH,
                    truncated_nodes=global_interface_dispatch_truncated_nodes,
                )
                for action, depth in reachable.items():
                    global_callback_to_player[callback_key][
                        action + "_DEPTH_" + str(depth)
                    ] += 1
                if truncated:
                    global_callback_reachability_truncated[callback_key] += 1

        global_named_target_to_player = defaultdict(Counter)
        global_named_target_reachability_truncated = Counter()
        global_named_target_player_action_overlap = defaultdict(Counter)
        global_player_method_action_nodes = Counter(
            global_method_actions.values()
        )
        global_named_target_node_counts = Counter()
        for action, nodes in global_named_control_targets.items():
            global_named_target_node_counts[action] = len(nodes)
            for node in nodes:
                player_action = global_method_actions.get(node)
                if player_action:
                    global_named_target_player_action_overlap[action][player_action] += 1
        for action, nodes in global_named_control_targets.items():
            for node in nodes:
                reachable, truncated = _reachable_player_actions_bounded(
                    node, global_dispatch_forward, global_method_actions,
                    max_depth=MAX_GLOBAL_GRAPH_REACHABILITY_DEPTH,
                    truncated_nodes=global_interface_dispatch_truncated_nodes,
                )
                for player_action, depth in reachable.items():
                    global_named_target_to_player[action][
                        player_action + "_DEPTH_" + str(depth)
                    ] += 1
                if truncated:
                    global_named_target_reachability_truncated[action] += 1

        callback_implementor_body_summaries = _collect_callback_implementor_body_summaries(
            dex_objects, global_callback_implementor_nodes, player_roots,
            all_relations, global_body_index, interface_implementor_index,
            all_class_flags, all_interface_owners,
        )
        callback_reachable_body_summaries = _collect_callback_reachable_body_summaries(
            dex_objects, global_callback_method_ids, global_dispatch_forward,
            player_roots, all_relations, global_body_index,
            interface_implementor_index, all_class_flags, all_interface_owners,
            global_interface_dispatch_truncated_nodes,
        )

        exact_runnable_nodes, runnable_resolution = _exact_fingerprinted_runnable_nodes(
            global_body_index, TARGET_CALLBACK_RUNNABLE_TYPE_FP
        )
        exact_runnable_summary = _targeted_body_summary(
            dex_objects, exact_runnable_nodes, player_roots,
            all_relations, global_body_index, interface_implementor_index,
            all_class_flags, all_interface_owners,
        )
        runnable_player_actions = {}
        runnable_graph_truncated = False
        runnable_candidate_paths = {}
        runnable_path_truncated = False
        if exact_runnable_nodes:
            runnable_player_actions, runnable_graph_truncated = (
                _reachable_player_actions_bounded(
                    exact_runnable_nodes[0], global_dispatch_forward,
                    global_method_actions,
                    max_depth=MAX_GLOBAL_GRAPH_REACHABILITY_DEPTH,
                    truncated_nodes=global_interface_dispatch_truncated_nodes,
                )
            )
            runnable_candidate_paths, runnable_path_truncated = (
                _bounded_player_path_witnesses(
                    exact_runnable_nodes[0], global_dispatch_forward,
                    global_method_actions,
                    max_depth=MAX_GLOBAL_GRAPH_REACHABILITY_DEPTH,
                    truncated_nodes=global_interface_dispatch_truncated_nodes,
                )
            )

        stage = "REPORT"
        def counters(value):
            return dict(sorted(value.items()))

        return {
            "event": "A1_SIGNED_120_PLAYER_CONTROL_DISPATCH",
            "verdict": "STATIC_DIRECT_CALLSITE_CENSUS_ONLY",
            "signed_splits_verified": 16,
            "dex_count": len(payloads),
            "code_bodies": totals["code_bodies"],
            "undecoded_code_bodies": totals["undecoded_code_bodies"],
            "player_interface_discovery": player_discovery,
            "exact_signed_exoplayer_stop_abi": _signed_original_exoplayer_stop_contract(
                dex_objects, all_relations, global_body_index
            ),
            "exact_signed_publisher_reselect_callbacks":
                _signed_publisher_media_id_reload_callbacks(
                    all_relations, global_body_index),
            "player_api_method_refs": counters(totals["player_api_method_refs"]),
            "player_control_callsites": counters(totals["player_control_callsites"]),
            "unique_direct_callers": counters(totals["unique_direct_callers"]),
            "direct_caller_families": {
                action: counters(families)
                for action, families in sorted(totals["direct_caller_families"].items())
            },
            "direct_caller_graph_truncated": counters(totals["direct_caller_graph_truncated"]),
            "ancestor_families_within_three_direct_edges": {
                action: counters(families)
                for action, families in sorted(totals["ancestor_families_within_three_direct_edges"].items())
            },
            "control_path_shapes_within_three_direct_edges": {
                action: counters(shapes)
                for action, shapes in sorted(totals["control_path_shapes_within_three_direct_edges"].items())
            },
            "named_control_callsites_by_action_and_target_family": {
                action: counters(families)
                for action, families in sorted(totals["named_control_callsites_by_action_and_target_family"].items())
            },
            "named_control_callsites_by_action_and_caller_family": {
                action: counters(families)
                for action, families in sorted(totals["named_control_callsites_by_action_and_caller_family"].items())
            },
            "callback_to_player_reachability_within_five_edges": {
                callback_key: counters(actions)
                for callback_key, actions in sorted(totals["callback_to_player_reachability_within_five_edges"].items())
            },
            "callback_to_player_reachability_with_cross_dex_body_and_interface_dispatch_within_bounded_depth": {
                callback_key: counters(actions)
                for callback_key, actions in sorted(global_callback_to_player.items())
            },
            "named_control_target_body_presence": {
                action: counters(counts)
                for action, counts in sorted(totals["named_control_target_body_presence"].items())
            },
            "named_control_target_player_reachability_within_five_edges": {
                action: counters(counts)
                for action, counts in sorted(totals["named_control_target_player_reachability_within_five_edges"].items())
            },
            "named_control_target_player_reachability_with_cross_dex_body_and_interface_dispatch_within_bounded_depth": {
                action: counters(counts)
                for action, counts in sorted(global_named_target_to_player.items())
            },
            "named_control_target_package_resolution": {
                action: counters(counts)
                for action, counts in sorted(totals["named_control_target_package_resolution"].items())
            },
            "named_control_callsite_ancestor_families_with_same_dex_interface_dispatch": {
                action: counters(counts)
                for action, counts in sorted(totals["named_control_callsite_ancestor_families_with_same_dex_interface_dispatch"].items())
            },
            "callback_direct_dispatch_edges": {
                callback_key: counters(counts)
                for callback_key, counts in sorted(totals["callback_direct_dispatch_edges"].items())
            },
            "callback_implementor_body_summaries": callback_implementor_body_summaries,
            "callback_reachable_body_summaries": callback_reachable_body_summaries,
            "exact_handler_runnable_run": {
                "receiver_type_fingerprint": TARGET_CALLBACK_RUNNABLE_TYPE_FP,
                "resolution": runnable_resolution,
                "body": exact_runnable_summary,
                "player_actions_within_bounded_depth": dict(sorted(runnable_player_actions.items())),
                "graph_truncated": runnable_graph_truncated,
                "path_search_truncated": runnable_path_truncated,
                "candidate_path_fingerprints": _safe_witness_node_chain(
                    runnable_candidate_paths, dex_objects
                ),
            },
            "callback_to_player_reachability_with_same_dex_interface_dispatch_within_five_edges": {
                callback_key: counters(counts)
                for callback_key, counts in sorted(totals["callback_to_player_reachability_with_same_dex_interface_dispatch_within_five_edges"].items())
            },
            "named_control_target_player_reachability_with_same_dex_interface_dispatch_within_five_edges": {
                action: counters(counts)
                for action, counts in sorted(totals["named_control_target_player_reachability_with_same_dex_interface_dispatch_within_five_edges"].items())
            },
            "same_dex_interface_dispatch_edges": totals["same_dex_interface_dispatch_edges"],
            "interface_dispatch_callsite_truncated": totals["interface_dispatch_callsite_truncated"],
            "global_interface_dispatch_edges": global_interface_dispatch_edges,
            "global_interface_dispatch_callsite_truncated": global_interface_dispatch_truncated,
            "cross_dex_dispatch_body_edges": global_cross_dex_dispatch_edges,
            "global_callback_interface_dispatch_truncated": counters(global_callback_interface_dispatch_truncated),
            "global_callback_reachability_truncated": counters(global_callback_reachability_truncated),
            "global_named_target_reachability_truncated": counters(global_named_target_reachability_truncated),
            "global_named_target_player_action_overlap": {
                action: counters(counts)
                for action, counts in sorted(global_named_target_player_action_overlap.items())
            },
            "global_named_target_node_counts": counters(global_named_target_node_counts),
            "global_player_method_action_nodes": counters(global_player_method_action_nodes),
            "global_dispatch_reachability_depth": MAX_GLOBAL_GRAPH_REACHABILITY_DEPTH,
            "body_inventory_proto_bound_skips": body_inventory_proto_bound_skips,
            "seek_call_shapes": counters(totals["seek_call_shapes"]),
            "callback_method_bodies": counters(totals["callback_method_bodies"]),
            "callback_bodies_calling_player": counters(totals["callback_bodies_calling_player"]),
            "ui_listener_bodies_calling_player": counters(totals["ui_listener_bodies_calling_player"]),
            "kotlin_callback_bodies_calling_player": counters(totals["kotlin_callback_bodies_calling_player"]),
            "platform_set_callback_callsites": totals["platform_set_callback_callsites"],
            "media3_set_callback_callsites": totals["media3_set_callback_callsites"],
            "platform_transport_control_callsites": totals["platform_transport_control_callsites"],
            "platform_transport_control_callsites_by_action": counters(totals["platform_transport_control_callsites_by_action"]),
            "media3_transport_control_callsites": totals["media3_transport_control_callsites"],
            "media3_transport_control_callsites_by_action": counters(totals["media3_transport_control_callsites_by_action"]),
            "resume_has_distinct_player_api": any(
                "resume" in names and _is_player_owner(owner, player_roots, all_relations)
                for owner, names in all_method_names.items()
            ),
            "cross_dex_calls_resolved": False,
            "cross_dex_method_body_inventory_resolved": True,
            "bounded_cross_dex_candidate_graph_built": True,
            "bounded_cross_dex_candidate_graph_traversed": True,
            "interface_implementor_body_inventory_resolved": True,
            "same_dex_interface_dispatch_traversal_bounded": True,
            "cross_dex_call_paths_resolved": False,
            "virtual_dispatch_resolved": False,
            "runtime_dispatch_proven": False,
            "current_player_receiver_identity_proven": False,
            "source_or_vendor_bytecode_exported": False,
            "owner_audio_modified": False,
        }
    except AuditFailure:
        raise
    except Exception as error:
        safe = str(error) if str(error) in SAFE_REASON_CODES else type(error).__name__.upper()
        raise AuditFailure(stage, safe) from None


def main():
    import argparse
    parser = argparse.ArgumentParser()
    parser.add_argument("--xapk", type=Path, required=True)
    args = parser.parse_args()
    try:
        report = scan_signed_xapk(args.xapk)
    except AuditFailure as error:
        report = {
            "event": "A1_SIGNED_120_PLAYER_CONTROL_DISPATCH",
            "verdict": "STATIC_AUDIT_INCOMPLETE",
            "stage": error.stage,
            "reason_code": error.reason,
            "runtime_dispatch_proven": False,
            "owner_audio_modified": False,
        }
        print(json.dumps(report, sort_keys=True))
        return 2
    print(json.dumps(report, sort_keys=True))
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
