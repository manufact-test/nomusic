#!/usr/bin/env python3
"""A1-449: classify the seven signed ExoPlayer T0 internal source-list callers.

Only read-only bounded type/field/control-shape categories, no private method
names or source/queue bytes are exported. Source-list commit != future-only
rebind != fresh original FileInfo != acoustic change.
"""
from __future__ import annotations

import argparse
import json
from pathlib import Path
import tempfile
import zipfile
import re

import a1_448_future_only_playlist_api_probe as prev
import exoplayer_t0_playlist_exact as exact

audit=prev.audit
original=prev.original
OWNER=prev.EXO
COMMIT=prev.COMMIT
SETTERS=exact.SETTERS
SINGLETON=exact.SINGLETON
QUEUE="Landroidx/media3/exoplayer/h;"
SOURCE=prev.ORIGINAL_SOURCE
MAX_METHOD_CALLS=48
MAX_EXO=2000
FIELD_WRITES=frozenset(range(0x59,0x60))|frozenset(range(0x67,0x6e))


def inspect_exact_caller(dex, method, off):
    """No alias inference; only exact descriptor and literal invocation kinds."""
    args=audit.parse_types(method[2])
    list_formal="Ljava/util/List;" in args
    source_formal=SOURCE in args
    item_formal="Landroidx/media3/common/MediaItem;" in args
    setter=method in SETTERS
    commits=0
    singleton=0
    queue_calls=0
    player_field_writes=0
    queue_field_writes=0
    for _pc,op,words in audit.instructions(dex,off):
        if op in audit.INVOKES:
            callee=dex.method(words[1])
            commits+=int(callee==COMMIT)
            singleton+=int(callee==SINGLETON)
            queue_calls+=int(callee[0]==QUEUE)
        elif op in FIELD_WRITES:
            owner,_name,_typ=audit.field_id(dex,words[1])
            player_field_writes+=int(owner==OWNER)
            queue_field_writes+=int(owner==QUEUE)
    return {
        "is_known_whole_source_setter":setter,
        "has_list_parameter":list_formal,
        "has_single_source_parameter":source_formal,
        "has_public_mediaitem_parameter":item_formal,
        "direct_t0_call_count":commits,
        "singleton_builder_calls":singleton,
        "direct_queue_method_calls":queue_calls,
        "direct_player_field_writes":player_field_writes,
        "direct_queue_field_writes":queue_field_writes,
    }


def assess(rows):
    if len(rows)!=7 or any(row["direct_t0_call_count"]<1 for row in rows):
        raise ValueError("A1_449_SIGNED_SEVEN_T0_CALLERS_CHANGED")
    known=[r for r in rows if r["is_known_whole_source_setter"]]
    others=[r for r in rows if not r["is_known_whole_source_setter"]]
    # The following counts are *candidate shapes* and cannot prove that the
    # runtime player chose such an object or current period was preserved.
    return {
        "verdict":"A1_449_INTERNAL_T0_CALLS_NOT_YET_FUTURE_ONLY_SOURCE_PROOF",
        "original_exact_t0_direct_caller_method_count":len(rows),
        "exact_t0_invoke_site_count":sum(x["direct_t0_call_count"] for x in rows),
        "known_whole_source_setter_callers":len(known),
        "other_t0_caller_count":len(others),
        "other_callers_with_list_parameter":sum(x["has_list_parameter"] for x in others),
        "other_callers_with_single_source_parameter":sum(
            x["has_single_source_parameter"] for x in others),
        "other_callers_with_public_mediaitem_parameter":sum(
            x["has_public_mediaitem_parameter"] for x in others),
        "other_callers_with_singleton_builder":sum(
            bool(x["singleton_builder_calls"]) for x in others),
        "other_callers_with_queue_method_calls":sum(
            bool(x["direct_queue_method_calls"]) for x in others),
        "other_callers_writing_player_fields":sum(
            bool(x["direct_player_field_writes"]) for x in others),
        "other_callers_writing_queue_fields":sum(
            bool(x["direct_queue_field_writes"]) for x in others),
        "source_list_commit_is_future_only_proven":False,
        "selected_n_plus_one_holder_identity_proven":False,
        "active_current_playlist_untouched_proven":False,
        "future_original_fileinfo_refetched_proven":False,
        "future_celikom_grant_bound_to_rebuilt_source_proven":False,
        "can_install_variant3_fix":False,
        "may_request_phone_test":False,
        "raw_signed_names_or_fields_exported":False,
        "runtime_or_apk_modified":False,
    }


def inspect_splits(splits):
    rows={}
    count=0
    exo_methods=0
    for apk in splits:
        with zipfile.ZipFile(apk) as container:
            for entry in container.infolist():
                if not re.fullmatch(r"classes[0-9]*\.dex",entry.filename):
                    continue
                dex=audit.Dex(container.read(entry.filename))
                for method,flags,off in audit.method_definitions_with_flags(dex):
                    if method[0]!=OWNER or not off:
                        continue
                    exo_methods+=1
                    if exo_methods>MAX_EXO:
                        raise ValueError("A1_449_EXOPLAYER_METHOD_LIMIT")
                    row=inspect_exact_caller(dex,method,off)
                    if row["direct_t0_call_count"]:
                        if method in rows or len(rows)>=MAX_METHOD_CALLS:
                            raise ValueError("A1_449_SIGNED_CALLER_DUPLICATE_OR_LIMIT")
                        rows[method]=row
    return assess(list(rows.values()))


def run(xapk:Path):
    if (original.os.getenv("GITHUB_ACTIONS")!="true"
            or original.os.getenv("GITHUB_REPOSITORY")!="manufact-test/nomusic"):
        raise RuntimeError("A1_449_SIGNED_CI_ONLY")
    if (not xapk.is_file()
            or xapk.stat().st_size != original.trusted.PINNED_XAPK_BYTES
            or original.trusted.sha256_file(xapk) != original.trusted.PINNED_XAPK_SHA256):
        raise ValueError("A1_449_PINNED_SIGNED_XAPK_REQUIRED")
    with tempfile.TemporaryDirectory(prefix="celikom-a1-449-7-t0-") as temp:
        splits=audit.unbundle_candidate(xapk,Path(temp))
        if (len(splits)!=16
                or audit.verify_split_set(splits).get("verified_issuer_signed_splits")!=16):
            raise ValueError("A1_449_SIGNED_SPLITS_REQUIRED")
        return inspect_splits(splits)


if __name__=="__main__":
    cli=argparse.ArgumentParser()
    cli.add_argument("--xapk",required=True,type=Path)
    opt=cli.parse_args()
    print("A1_449_T0_FUTURE_ONLY_ROLE="+json.dumps(
        run(opt.xapk),sort_keys=True,separators=(",",":")))
