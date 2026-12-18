#!/usr/bin/env python3
"""A1-414: read-only signed-original natural lifecycle/audio-focus/route event audit.

New entrypoint families (NOT quality, manual retry, generic refresh or MediaSession).
Direct/bounded DEX invoke reachability is NOT observed same-track FileInfo,
selected original bytes, or continuity. No live control commands or patches.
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

EVENTS = {
    "ACTIVITY_RESUME": {"onResume", "onRestart", "onActivityResumed"},
    "APP_START": {"onStart", "onActivityStarted", "onForeground"},
    "AUDIO_FOCUS": {"onAudioFocusChange"},
    "AUDIO_ROUTE": {"onAudioBecomingNoisy", "onAudioDevicesAdded",
                    "onAudioDevicesRemoved", "onRouteChanged"},
}
MAX_METHODS = 300000
MAX_EDGES = 2000000
MAX_INVOKES_PER_METHOD = 2000
MAX_EVENT_CALLBACKS = 8000
MAX_BACKWARD_NODES = 80000
MAX_BACKWARD_DEPTH = 8


def event_role(method):
    for role, names in EVENTS.items():
        if method[1] in names:
            return role
    return None


def reverse_depths(reverse, start_nodes, max_depth=MAX_BACKWARD_DEPTH,
                   max_nodes=MAX_BACKWARD_NODES):
    queue = deque((node, 0) for node in start_nodes)
    seen = {}
    while queue and len(seen) < max_nodes:
        node, depth = queue.popleft()
        if node in seen:
            continue
        seen[node] = depth
        if depth >= max_depth:
            continue
        for caller in reverse.get(node, ()):
            if caller not in seen:
                queue.append((caller, depth+1))
    return seen, bool(queue)


def inspect(splits):
    reverse = defaultdict(set)
    events = []
    fileinfo_targets = set()
    selector_targets = set()
    source_setter_targets = set()
    dex_count = 0
    method_count = 0
    edge_count = 0
    for apk in splits:
        with zipfile.ZipFile(apk) as archive:
            for ent in archive.infolist():
                if not re.fullmatch(r"classes[0-9]*\.dex", ent.filename):
                    continue
                dex_count += 1
                dex = audit.Dex(archive.read(ent.filename))
                for method, flags, code in audit.method_definitions_with_flags(dex):
                    method_count += 1
                    if method_count > MAX_METHODS:
                        raise ValueError("A1414_NATURAL_METHOD_LIMIT")
                    role = event_role(method)
                    if role and code:
                        events.append((method, role))
                        if len(events) > MAX_EVENT_CALLBACKS:
                            raise ValueError("A1414_NATURAL_EVENTS_LIMIT")
                    if method[0] == original.FILEINFO:
                        fileinfo_targets.add(method)
                    if method == original.SIGNED_SELECTOR:
                        selector_targets.add(method)
                    if method == original.SOURCE_SETTER:
                        source_setter_targets.add(method)
                    if not code:
                        continue
                    local_calls = 0
                    for _, op, words in audit.instructions(dex, code):
                        if op not in audit.INVOKES:
                            continue
                        local_calls += 1
                        if local_calls > MAX_INVOKES_PER_METHOD:
                            raise ValueError("A1414_NATURAL_METHOD_INVOKES_LIMIT")
                        callee = dex.method(words[1])
                        reverse[callee].add(method)
                        edge_count += 1
                        if edge_count > MAX_EDGES:
                            raise ValueError("A1414_NATURAL_EDGE_LIMIT")
                        if callee[0] == original.FILEINFO:
                            fileinfo_targets.add(callee)
                        if callee == original.SIGNED_SELECTOR:
                            selector_targets.add(callee)
                        if callee == original.SOURCE_SETTER:
                            source_setter_targets.add(callee)
    if dex_count != 6:
        raise ValueError("A1414_NATURAL_SIGNED_SIX_DEX_REQUIRED")
    fi_depth, fi_truncated = reverse_depths(reverse, fileinfo_targets)
    selector_depth, selector_truncated = reverse_depths(reverse, selector_targets)
    setter_depth, setter_truncated = reverse_depths(reverse, source_setter_targets)
    totals = Counter(role for _, role in events)
    matches = []
    for method, role in events:
        # Distances indicate graph-only ancestry, not active session identity.
        depths = {
            "fileinfo_invoke_depth": fi_depth.get(method),
            "signed_selector_invoke_depth": selector_depth.get(method),
            "source_setter_invoke_depth": setter_depth.get(method),
        }
        if any(depth is not None for depth in depths.values()):
            matches.append({"token": original.token(method), "role": role, **depths})
    matches.sort(key=lambda r: (
        r["fileinfo_invoke_depth"] is None,
        r["fileinfo_invoke_depth"] if r["fileinfo_invoke_depth"] is not None else 99,
        r["token"]))
    return {
        "verdict": "A1414_SIGNED_NATURAL_EVENT_STATIC_REACHABILITY_ONLY",
        "dex_count": dex_count, "method_count": method_count, "edge_count": edge_count,
        "event_count_by_role": dict(sorted(totals.items())),
        "fileinfo_ancestor_truncated": fi_truncated,
        "selector_ancestor_truncated": selector_truncated,
        "source_setter_ancestor_truncated": setter_truncated,
        "interesting_event_count": len(matches),
        "interesting_events": matches[:35],
        "actual_runtime_event_observed": False,
        "same_current_fileinfo_and_selected_source_proven": False,
        "gapless_switch_proven": False,
        "owner_device_touched": False,
        "runtime_code_changed": False,
    }


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--xapk", required=True, type=Path)
    p = parser.parse_args()
    if os.environ.get("GITHUB_ACTIONS") != "true" or os.environ.get(
            "GITHUB_REPOSITORY") != "manufact-test/nomusic":
        raise RuntimeError("A1414_NATURAL_PRIVATE_SIGNED_CI_ONLY")
    if (not p.xapk.is_file() or
            p.xapk.stat().st_size != audit.PINNED_XAPK_BYTES or
            trusted.sha256_file(p.xapk) != audit.PINNED_XAPK_SHA256):
        raise ValueError("A1414_NATURAL_PINNED_XAPK_MISMATCH")
    with tempfile.TemporaryDirectory(prefix="celikom-a1414-natural-") as tmp:
        splits = audit.unbundle_candidate(p.xapk, Path(tmp))
        if (len(splits) != 16 or
                audit.verify_split_set(splits).get("verified_issuer_signed_splits") != 16):
            raise ValueError("A1414_NATURAL_SIGNER_MISMATCH")
        result = inspect(splits)
    print("A1414_NATURAL_EVENTS=" + json.dumps(result, sort_keys=True))


if __name__ == "__main__":
    main()
