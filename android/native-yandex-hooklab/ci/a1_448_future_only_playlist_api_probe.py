#!/usr/bin/env python3
"""A1-448: signed pinned Media3 future-only playlist API existence probe.

A public playlist method name or a List->T0 invocation is not proof that this
Yandex instance uses that API or that it can safely replace N+1. No queue,
player, original resources, or APK contents are changed.
"""
from __future__ import annotations

import argparse
import json
from pathlib import Path
import tempfile
import zipfile
import re

import a1_447_exact_future_producer_gate as prev

original=prev.original
audit=prev.audit
PLAYER_IFACE="Landroidx/media3/common/Player;"
EXO="Landroidx/media3/exoplayer/d;"
ORIGINAL_SOURCE="LSl6;"
COMMIT=(EXO,"T0","(Ljava/util/List;IJZ)V")
KNOWN_METHODS=frozenset((
    "replaceMediaItem","replaceMediaItems","addMediaItem","addMediaItems",
    "removeMediaItem","removeMediaItems","moveMediaItem","moveMediaItems",
    "setMediaItem","setMediaItems","getMediaItemAt","getMediaItemCount",
    "getCurrentMediaItemIndex","getCurrentMediaItem",
))
MAX_EXO_METHODS=2000
MAX_RELEVANT=512


def assess(iface_methods, concrete_methods, relevant):
    iface_names = {m[1] for m in iface_methods}
    concrete_names = {m[1] for m in concrete_methods}
    shared = iface_names & KNOWN_METHODS
    name_counts = {n: int(n in shared) for n in sorted(KNOWN_METHODS)}
    replace_count = sum(name_counts[n] for n in
                        ("replaceMediaItem","replaceMediaItems"))
    current_index_available = bool(name_counts["getCurrentMediaItemIndex"])
    return {
        "verdict": "A1_448_PUBLIC_PLAYLIST_API_EXISTS_NOT_FUTURE_REBIND_PROOF",
        "original_media3_player_interface_present": bool(iface_methods),
        "original_media3_player_known_named_method_presence": name_counts,
        "original_exoplayer_concrete_method_count": len(concrete_methods),
        "original_exoplayer_relevant_method_count": len(relevant),
        "concrete_exoplayer_calls_whole_source_list_commit_count": sum(
            bool(row["calls_commit"]) for row in relevant.values()),
        "concrete_exoplayer_uses_native_source_type_count": sum(
            row["source_typed"] for row in relevant.values()),
        "named_public_replace_method_found": replace_count > 0,
        "public_current_index_named_method_found": current_index_available,
        "public_replace_implemented_by_selected_yandex_player_proven": False,
        "same_future_mediaitem_source_identity_proven": False,
        "noncurrent_only_immutable_playlist_replacement_proven": False,
        "new_fileinfo_and_source_read_for_n_plus_one_proven": False,
        "existing_audio_continuity_proven": False,
        "can_install_variant3_fix": False,
        "can_request_phone_test": False,
        "raw_signed_identifiers_exported": False,
        "runtime_or_apk_modified": False,
    }


def scan_signed(splits):
    iface, exo, relevant = set(), set(), {}
    found_commit = False
    for apk in splits:
        with zipfile.ZipFile(apk) as container:
            for entry in container.infolist():
                if not re.fullmatch(r"classes[0-9]*\.dex", entry.filename):
                    continue
                dex=audit.Dex(container.read(entry.filename))
                for method, flags, code_off in audit.method_definitions_with_flags(dex):
                    if method[0] == PLAYER_IFACE:
                        iface.add(method)
                    if method[0] != EXO:
                        continue
                    if method in exo:
                        raise ValueError("A1_448_DUPLICATE_EXO_METHOD")
                    exo.add(method)
                    if len(exo)>MAX_EXO_METHODS:
                        raise ValueError("A1_448_EXO_METHOD_LIMIT")
                    if method == COMMIT:
                        found_commit = True
                    source_typed = (ORIGINAL_SOURCE in method[2]
                                    or "Ljava/util/List;" in method[2])
                    calls_commit = False
                    if code_off:
                        for pc, op, words in audit.instructions(dex, code_off):
                            if op not in audit.INVOKES:
                                continue
                            if dex.method(words[1]) == COMMIT:
                                calls_commit=True
                    if source_typed or calls_commit:
                        if len(relevant)>=MAX_RELEVANT:
                            raise ValueError("A1_448_RELEVANT_METHOD_LIMIT")
                        relevant[method] = {"source_typed":source_typed,
                                            "calls_commit":calls_commit}
    if not found_commit:
        raise ValueError("A1_448_ORIGINAL_SOURCE_COMMIT_ABSENT")
    return assess(iface,exo,relevant)


def run(xapk:Path):
    if (original.os.getenv("GITHUB_ACTIONS")!="true"
            or original.os.getenv("GITHUB_REPOSITORY")!="manufact-test/nomusic"):
        raise RuntimeError("A1_448_SIGNED_CI_ONLY")
    if (not xapk.is_file()
            or xapk.stat().st_size != original.trusted.PINNED_XAPK_BYTES
            or original.trusted.sha256_file(xapk) != original.trusted.PINNED_XAPK_SHA256):
        raise ValueError("A1_448_SIGNED_XAPK_REQUIRED")
    with tempfile.TemporaryDirectory(prefix="celikom-a1-448-future-list-") as temp:
        splits=audit.unbundle_candidate(xapk,Path(temp))
        if (len(splits)!=16
                or audit.verify_split_set(splits).get("verified_issuer_signed_splits")!=16):
            raise ValueError("A1_448_SIGNED_SPLITS_REQUIRED")
        return scan_signed(splits)


if __name__=="__main__":
    opts=argparse.ArgumentParser()
    opts.add_argument("--xapk",required=True,type=Path)
    args=opts.parse_args()
    print("A1_448_PUBLIC_FUTURE_PLAYLIST_PROBE="+json.dumps(
        run(args.xapk),sort_keys=True,separators=(",",":")))
