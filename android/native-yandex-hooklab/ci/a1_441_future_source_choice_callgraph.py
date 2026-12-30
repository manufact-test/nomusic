#!/usr/bin/env python3
"""A1-441: read-only signed Yandex callgraph depth check for a FUTURE source gate.

Counts direct Dalvik invoke ancestors of the real FileInfoApi caller and of
original source constructors/setter. Neither graph convergence nor coroutine
method shape proves selected source, first-open ordering, or audible sound.
Private signed input stays ephemeral in CI; only counts leave the tool.
"""
from __future__ import annotations

import argparse
import json
from pathlib import Path
import re
import tempfile
import zipfile

import a1_440_fileinfo_upper_source_edge_audit as prev

audit = prev.audit
MAX_LAYERS = 4
MAX_METHODS_PER_SCAN = prev.MAX_DALVIK_METHODS
MAX_TARGETS_PER_LAYER = 8192
SUSPEND_ENTRIES = frozenset({"invokeSuspend", "resumeWith", "create"})


def invocation_methods(splits):
    count = 0
    for apk in splits:
        with zipfile.ZipFile(apk) as container:
            for entry in container.infolist():
                if not re.fullmatch(r"classes[0-9]*\.dex", entry.filename):
                    continue
                dex = audit.Dex(container.read(entry.filename))
                for method, _flags, off in audit.method_definitions_with_flags(dex):
                    count += 1
                    if count > MAX_METHODS_PER_SCAN:
                        raise ValueError("A1_441_METHOD_CENSUS_TOO_LARGE")
                    if not off:
                        continue
                    callees = []
                    for _pc, op, words in audit.instructions(dex, off):
                        if op in audit.INVOKES:
                            callees.append(dex.method(words[1]))
                    yield method, callees


def original_roots(splits):
    fileinfo, source = set(), set()
    for method, callees in invocation_methods(splits):
        if any(c[0] == prev.FILEINFO_API for c in callees):
            fileinfo.add(method)
        if any(c[0] in prev.SOURCE_OWNERS and
               (c[1] == "<init>" or
                c[0] == "LcA9;" and c[1] == "extends") for c in callees):
            source.add(method)
        if len(fileinfo) > prev.MAX_EDGE_GROUP or len(source) > prev.MAX_EDGE_GROUP:
            raise ValueError("A1_441_TOO_MANY_ORIGINAL_ROOTS")
    return fileinfo, source


def next_callers(splits, file_targets, source_targets):
    if len(file_targets) > MAX_TARGETS_PER_LAYER or len(source_targets) > MAX_TARGETS_PER_LAYER:
        raise ValueError("A1_441_UPSTREAM_FRONTIER_TOO_LARGE")
    f, s = set(), set()
    for method, callees in invocation_methods(splits):
        if any(c in file_targets for c in callees):
            f.add(method)
        if any(c in source_targets for c in callees):
            s.add(method)
        if len(f) > MAX_TARGETS_PER_LAYER or len(s) > MAX_TARGETS_PER_LAYER:
            raise ValueError("A1_441_UPSTREAM_FRONTIER_TOO_LARGE")
    return f, s


def is_coroutine_shape(method):
    """Lexical clue only; cannot establish a coroutine or future source."""
    owner, name, proto = method
    return (name in SUSPEND_ENTRIES
            or "Lkotlin/coroutines/Continuation;" in proto
            or "ContinuationImpl" in owner
            or "SuspendLambda" in owner)


def summarize_layers(file_layers, source_layers):
    if len(file_layers) != len(source_layers) or not file_layers:
        raise ValueError("A1_441_LAYER_MISMATCH")
    file_seen, source_seen = set(), set()
    same_depth_counts, cumulative_counts = [], []
    for f, s in zip(file_layers, source_layers):
        file_seen |= f
        source_seen |= s
        same_depth_counts.append(len(f & s))
        cumulative_counts.append(len(file_seen & source_seen))
    return {
        "verdict": "A1_441_STATIC_OVERLAP_NOT_SELECTED_SOURCE_PROOF",
        "max_direct_caller_ancestry_depth": len(file_layers)-1,
        "original_fileinfo_direct_caller_count": len(file_layers[0]),
        "original_source_direct_caller_count": len(source_layers[0]),
        "fileinfo_caller_count_per_depth": [len(x) for x in file_layers],
        "source_caller_count_per_depth": [len(x) for x in source_layers],
        "same_depth_ancestor_overlap_counts": same_depth_counts,
        "cumulative_ancestor_overlap_counts": cumulative_counts,
        "fileinfo_direct_caller_coroutine_shaped_count":
            sum(map(is_coroutine_shape, file_layers[0])),
        "source_direct_caller_coroutine_shaped_count":
            sum(map(is_coroutine_shape, source_layers[0])),
        "upstream_coroutine_shape_seen": any(
            is_coroutine_shape(m)
            for layer in file_layers[1:]+source_layers[1:] for m in layer),
        "async_invocation_or_heap_lineage_proven": False,
        "future_only_source_choice_gate_proven": False,
        "same_selected_track_edition_period_proven": False,
        "current_player_unchanged_proven": False,
        "may_change_audio_runtime": False,
        "private_symbols_or_input_exported": False,
    }


def inspect_splits(splits):
    f, s = original_roots(splits)
    if len(f) != 1 or len(s) != 7:
        raise ValueError("A1_441_SIGNED_ORIGINAL_ROOT_SET_CHANGED")
    file_layers, source_layers = [f], [s]
    budget_exceeded = False
    for depth in range(1, MAX_LAYERS+1):
        try:
            ff, ss = next_callers(splits, file_layers[-1], source_layers[-1])
        except ValueError as error:
            if str(error) != "A1_441_UPSTREAM_FRONTIER_TOO_LARGE":
                raise
            budget_exceeded = True
            break
        file_layers.append(ff)
        source_layers.append(ss)
        if depth == 1 and (ff & ss or f & s):
            raise ValueError("A1_441_A1_440_DIRECT_ONEHOP_BASELINE_MISMATCH")
    report = summarize_layers(file_layers, source_layers)
    report["budget_exceeded_before_full_depth"] = budget_exceeded
    if budget_exceeded:
        report["verdict"] = "A1_441_BOUNDED_ANCESTRY_INCOMPLETE"
    return report


def run(xapk: Path):
    if (prev.os.getenv("GITHUB_ACTIONS") != "true" or
            prev.os.getenv("GITHUB_REPOSITORY") != "manufact-test/nomusic"):
        raise RuntimeError("A1_441_PRIVATE_SIGNED_CI_ONLY")
    if (not xapk.is_file()
            or xapk.stat().st_size != prev.trusted.PINNED_XAPK_BYTES
            or prev.trusted.sha256_file(xapk) != prev.trusted.PINNED_XAPK_SHA256):
        raise ValueError("A1_441_PINNED_SIGNED_XAPK_REQUIRED")
    with tempfile.TemporaryDirectory(prefix="celikom-a1-441-private-original-") as temp:
        splits = audit.unbundle_candidate(xapk, Path(temp))
        if (len(splits) != 16 or
                audit.verify_split_set(splits).get("verified_issuer_signed_splits") != 16):
            raise ValueError("A1_441_ORIGINAL_SIGNED_SPLITS_REQUIRED")
        return inspect_splits(splits)


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("--xapk", type=Path, required=True)
    args = parser.parse_args()
    print("A1_441_FUTURE_SOURCE_CHOICE_CALLGRAPH=" + json.dumps(
        run(args.xapk), sort_keys=True, separators=(",", ":")))
