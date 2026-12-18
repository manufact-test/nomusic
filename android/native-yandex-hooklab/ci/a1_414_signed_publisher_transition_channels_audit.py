#!/usr/bin/env python3
"""A1-414: read-only signed publisher alternate transition channel audit.

Scopes not covered by earlier refresh/retry/quality/session/lifecycle analyses:
offline/download availability, publisher casting/handoff and crossfade.
A matching method name or DEX invoke path never establishes audible switching.
"""
from __future__ import annotations
import argparse
from collections import Counter, defaultdict, deque
import json
import os
from pathlib import Path
import re
import sys
import tempfile
import zipfile

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE.parent))
import audit_native_selected_item_handoff as audit
import lft2_class_inspection as trusted
import a1_414_signed_current_mediaitem_reload_audit as original
import a1_414_signed_natural_lifecycle_audit as natural

CHANNELS = {
    "OFFLINE_DOWNLOAD_AVAILABILITY": ("offline", "download", "cachestate", "downloadstate",
                                      "cachedtrack", "downloadedtrack", "fileavailable"),
    "PUBLISHER_CAST_HANDOFF": ("cast", "handoff", "switchdevice", "transferdevice",
                               "remoteplayback", "devicehandoff"),
    "PUBLISHER_CROSSFADE": ("crossfade", "cross_fade", "gapless", "transitionfade"),
    "PUBLISHER_STREAM_RENDITION": ("rendition", "streamvariant", "streamselection",
                                   "adaptiveaudio", "audiovariant"),
}
MAX_METHODS = 300000
MAX_EDGES = 2000000
MAX_EVENTS = 30000
MAX_INVOKES_PER_METHOD = 2000
MAX_NODE_VISITS = 100000
MAX_DEPTH = 10


def owner_family(method):
    owner = method[0].lower()
    if "/shared/player/download2/" in owner:
        return "PUBLISHER_STREAM_DOWNLOAD2"
    if "/shared/player/content/remote/fileinfo/" in owner:
        return "PUBLISHER_FILEINFO_REMOTE"
    if "offline" in owner or "/download/storage/" in owner:
        return "OFFLINE_STORAGE_OR_DOWNLOAD"
    if "cast" in owner or "handoff" in owner:
        return "PUBLISHER_CAST_HANDOFF"
    if owner.startswith(("lcom/yandex/music/","lru/yandex/music/")):
        return "PUBLISHER_OTHER"
    return "OTHER_OR_OBFUSCATED"


def channels_for(method):
    owner, name, proto = method
    if not owner.startswith(("Lcom/yandex/music/", "Lru/yandex/music/")):
        return []
    value = (owner + " " + name).lower()
    if "/shared/player/download2/" in owner.lower() and not any(
            x in name.lower() for x in ("offline","downloaded","cache")):
        return []  # Existing FileInfo stream-fetch package is NOT offline state.
    return [role for role, patterns in CHANNELS.items() if any(word in value for word in patterns)]


def bounded_forward_call_graph(seeds, forward, goals, max_depth=MAX_DEPTH,
                               max_nodes=MAX_NODE_VISITS):
    q = deque((item, 0) for item in seeds)
    seen = set()
    hits = {}
    while q and len(seen) < max_nodes:
        node, depth = q.popleft()
        if node in seen: continue
        seen.add(node)
        for key, candidates in goals.items():
            if node in candidates and key not in hits: hits[key] = depth
        if depth >= max_depth: continue
        for dst in forward.get(node, ()):
            if dst not in seen: q.append((dst, depth + 1))
    return hits, not bool(q)



def shortest_exact_path(start, forward, goal_set, depth_limit=MAX_DEPTH,
                        node_limit=MAX_NODE_VISITS):
    """Single exact signed-Dex invoke chain; never infer virtual dispatch."""
    queue = deque([(start, (start,))])
    seen = set()
    while queue and len(seen) < node_limit:
        method, path = queue.popleft()
        if method in seen: continue
        seen.add(method)
        if method in goal_set: return path
        if len(path)-1 >= depth_limit: continue
        for child in sorted(forward.get(method, ())):
            if child not in seen:
                queue.append((child, path + (child,)))
    return ()


def describe_hop(method):
    params = audit.parse_types(method[2])
    return {
        "token": original.token(method),
        "owner_family": owner_family(method),
        "fileinfo_api": method[0] == original.FILEINFO,
        "signed_selector": method == original.SIGNED_SELECTOR,
        "player_source_setter": method == original.SOURCE_SETTER,
        "publisher_named_owner": method[0].startswith(
            ("Lcom/yandex/music/", "Lru/yandex/music/")),
        "has_original_track_wrapper_parameter": "LtCa;" in params,
        "has_signed_media_item_parameter": "LOf6;" in params,
        "has_exo_source_parameter": any(x in ("LSl6;","LiLb;") for x in params),
        "has_continuation_parameter": any("Continuation;" in x for x in params),
        "has_position_parameter": "J" in params,
        "returns_retrofit_or_suspend": (
            "Lretrofit2/" in method[2].split(")")[-1] or
            "Ljava/lang/Object;" in method[2].split(")")[-1]
        ),
    }


def inspect(splits):
    targets = {"FILEINFO": set(), "SIGNED_SOURCE_SELECTOR": {original.SIGNED_SELECTOR},
               "EXO_SOURCE_SETTER": {original.SOURCE_SETTER}}
    candidates = []
    forward = defaultdict(set)
    counts = Counter()
    method_count = edge_count = dex_count = 0
    for apk in splits:
        with zipfile.ZipFile(apk) as archive:
            for ent in archive.infolist():
                if not re.fullmatch(r"classes[0-9]*\.dex",ent.filename): continue
                dex_count += 1
                dex = audit.Dex(archive.read(ent.filename))
                for method, flags, code in audit.method_definitions_with_flags(dex):
                    method_count += 1
                    if method_count > MAX_METHODS: raise ValueError("A1414_TRANSITION_METHOD_CAP")
                    for role in channels_for(method):
                        counts[role] += 1
                        if code:
                            candidates.append((method,role))
                            if len(candidates) > MAX_EVENTS: raise ValueError("A1414_TRANSITION_CANDIDATE_CAP")
                    if method[0] == original.FILEINFO:
                        targets["FILEINFO"].add(method)
                    if not code: continue
                    local_calls = 0
                    for _, op, words in audit.instructions(dex, code):
                        if op not in audit.INVOKES: continue
                        local_calls += 1
                        if local_calls > MAX_INVOKES_PER_METHOD: raise ValueError("A1414_TRANSITION_INVOKE_CAP")
                        callee = dex.method(words[1])
                        forward[method].add(callee)
                        edge_count += 1
                        if edge_count > MAX_EDGES: raise ValueError("A1414_TRANSITION_EDGE_CAP")
                        if callee[0] == original.FILEINFO:
                            targets["FILEINFO"].add(callee)
    if dex_count != 6: raise ValueError("A1414_TRANSITION_SIGNED_DEX_COUNT")
    # Reverse once from verified audio callsite boundaries rather than
    # executing an expensive independent BFS for every semantic candidate.
    reverse = defaultdict(set)
    for caller, callees in forward.items():
        for callee in callees: reverse[callee].add(caller)
    distances = {}
    truncated = {}
    for key, targets_for_key in targets.items():
        distances[key], truncated[key] = natural.reverse_depths(
            reverse, targets_for_key, max_depth=MAX_DEPTH, max_nodes=MAX_NODE_VISITS)
    matches = []
    for method, role in candidates:
        depths = {key: distances[key].get(method) for key in targets}
        if any(value is not None for value in depths.values()):
            matches.append({
                "token": original.token(method),
                "role": role,
                "depths": depths,
                "exact_fileinfo_path": [
                    describe_hop(hop) for hop in shortest_exact_path(
                        method, forward, targets["FILEINFO"])
                ] if depths["FILEINFO"] is not None else [],
                "immediate_audio_dispatch_edges": {
                    "signed_selector": int(original.SIGNED_SELECTOR in forward.get(method,set())),
                    "player_source_setter": int(original.SOURCE_SETTER in forward.get(method,set())),
                    "fileinfo": sum(1 for callee in forward.get(method,set())
                                    if callee[0] == original.FILEINFO),
                    "track_typed_callees": sum(1 for callee in forward.get(method,set())
                                                if "LtCa;" in callee[2]),
                    "media_item_typed_callees": sum(1 for callee in forward.get(method,set())
                                                     if "LOf6;" in callee[2]),
                },
            })
    matches.sort(key=lambda x:(x["depths"]["FILEINFO"] is None,
                               x["depths"]["FILEINFO"] if x["depths"]["FILEINFO"] is not None else 99,
                               x["token"]))
    return {
        "verdict": "A1414_SIGNED_PUBLISHER_TRANSITIONS_DIRECT_GRAPH_ONLY",
        "dex_count": dex_count, "method_count": method_count, "edge_count": edge_count,
        "candidate_category_counts": dict(sorted(counts.items())),
        "candidate_method_bodies": len(candidates),
        "matching_any_audio_boundary_count": len(matches),
        "matched_channel_candidates": matches[:35],
        "target_reverse_graph_truncated": dict(sorted(truncated.items())),
        "no_inference_from_name_or_direct_graph_proximity": True,
        "same_selected_current_original_and_alt_bytes_proven": False,
        "gapless_current_source_switch_proven": False,
        "runtime_code_modified": False,
        "owner_device_touched": False,
    }


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--xapk", required=True, type=Path)
    p = parser.parse_args()
    if os.environ.get("GITHUB_ACTIONS") != "true" or os.environ.get("GITHUB_REPOSITORY") != "manufact-test/nomusic":
        raise RuntimeError("A1414_TRANSITION_PRIVATE_SIGNED_CI_ONLY")
    if (not p.xapk.is_file() or p.xapk.stat().st_size != audit.PINNED_XAPK_BYTES or
            trusted.sha256_file(p.xapk) != audit.PINNED_XAPK_SHA256):
        raise ValueError("A1414_TRANSITION_PINNED_XAPK_MISMATCH")
    with tempfile.TemporaryDirectory(prefix="celikom-a1414-transitions-") as tmp:
        splits = audit.unbundle_candidate(p.xapk, Path(tmp))
        if (len(splits) != 16 or audit.verify_split_set(splits).get("verified_issuer_signed_splits") != 16):
            raise ValueError("A1414_TRANSITION_ISSUER_SIGNATURE_MISMATCH")
        result = inspect(splits)
    print("A1414_PUBLISHER_TRANSITIONS=" + json.dumps(result, sort_keys=True))


if __name__ == "__main__":
    main()
