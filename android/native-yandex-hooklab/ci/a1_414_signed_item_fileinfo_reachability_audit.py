#!/usr/bin/env python3
"""A1-414: bounded direct-call reachability from real signed LOf6 item consumers.

A direct callgraph can EXCLUDE a simple synchronous FileInfo entry, but cannot
prove or exclude coroutine/virtual/dynamic dispatch, selected playback, or
gapless codec switching. No original APK values, method names or media exported.
"""
from __future__ import annotations

import argparse
from collections import Counter
import json
import os
from pathlib import Path
import re
import sys
import tempfile
import zipfile

HERE=Path(__file__).resolve().parent
sys.path.insert(0,str(HERE.parent))
import audit_native_selected_item_handoff as audit
import lft2_class_inspection as trusted
import a1_414_signed_current_mediaitem_reload_audit as item_audit

MAX_DEPTH=4
MAX_PER_SEED=400
MAX_METHOD_INVOKES=2000
MAX_DEFINITIONS=300000

FILEINFO=item_audit.FILEINFO
SELECTOR=item_audit.SIGNED_SELECTOR
SOURCE_SETTER=item_audit.SOURCE_SETTER
MEDIA_ITEM=item_audit.MEDIA_ITEM
PLAYER=item_audit.PLAYER_ROOTS
SOURCE_HOLDER="LiLb;"
QUEUE_UPDATE=("LXk6;","if","(LsO7;LXi6$e;Ljava/util/List;)V")


def boundary_role(method):
    if method[0]==FILEINFO:
        return "FILEINFO_API"
    if method==SELECTOR:
        return "SIGNED_SOURCE_SELECTOR"
    if method==SOURCE_SETTER:
        return "EXACT_EXOPLAYER_SOURCE_SETTER"
    if method[0]==SOURCE_HOLDER and method[1]=="<init>":
        return "SIGNED_SOURCE_HOLDER_CONSTRUCTOR"
    if method==QUEUE_UPDATE:
        return "PLAYLIST_MUTATION"
    if method[0].startswith(("Landroidx/media3/exoplayer/","Landroidx/media3/common/")):
        if method[1]=="prepare" and method[2]=="()V":
            return "PLAYER_PREPARE"
        if method[1]=="stop" and method[2]=="()V":
            return "PLAYER_STOP"
        if method[1]=="seekTo":
            return "PLAYER_SEEK"
    if method[1] in ("playFromMediaId","prepareFromMediaId"):
        return "MEDIASESSION_RELOAD"
    return None


def bounded_forward(seed,definitions,depth=MAX_DEPTH,limit=MAX_PER_SEED):
    seen=set()
    todo=[(seed,0)]
    counts=Counter()
    unresolved=0
    visited_count=0
    min_depth={}
    while todo:
        current,d=todo.pop(0)
        if current in seen:
            continue
        seen.add(current)
        visited_count+=1
        if visited_count>limit:
            return {"bounded":False,"reason":"ITEM_FORWARD_GRAPH_TOO_LARGE",
                    "visited":visited_count}
        item=definitions.get(current)
        if item is None:
            unresolved+=1
            continue
        dex,code_off=item
        if d>=depth:
            continue
        calls=0
        for _pc,opcode,words in audit.instructions(dex,code_off):
            if opcode not in audit.INVOKES:
                continue
            calls+=1
            if calls>MAX_METHOD_INVOKES:
                return {"bounded":False,"reason":"ITEM_METHOD_TOO_MANY_CALLS",
                        "visited":visited_count}
            callee=dex.method(words[1])
            role=boundary_role(callee)
            if role:
                counts[role]+=1
                min_depth[role]=min(d+1,min_depth.get(role,99))
            if callee not in seen and d+1<=depth:
                todo.append((callee,d+1))
    return {
        "bounded":True,"visited":visited_count,
        "unresolved_callee_references":unresolved,
        "directly_reachable_boundaries":dict(sorted(counts.items())),
        "minimum_call_depths":dict(sorted(min_depth.items())),
        "fileinfo_and_source_setter_reached_together":
            bool(counts["FILEINFO_API"] and counts["EXACT_EXOPLAYER_SOURCE_SETTER"]),
        "same_track_position_and_audio_continuity_proven":False,
    }


def inspect(splits):
    definitions={}
    seeds=[]
    dex_count=0
    for apk in splits:
        with zipfile.ZipFile(apk) as archive:
            for entry in archive.infolist():
                if not re.fullmatch(r"classes[0-9]*\.dex",entry.filename):
                    continue
                if entry.file_size>audit.DEX_MAX:
                    raise ValueError("A1414_REACHABILITY_DEX_BOUND")
                dex_count+=1
                dex=audit.Dex(archive.read(entry.filename))
                for method,flags,code_off in audit.method_definitions_with_flags(dex):
                    if method in definitions:
                        raise ValueError("A1414_DUPLICATE_SIGNED_METHOD_DEFINITION")
                    definitions[method]=(dex,code_off)
                    if len(definitions)>MAX_DEFINITIONS:
                        raise ValueError("A1414_DEFINED_METHOD_BOUND")
                    if item_audit.typed_item_abi(method):
                        params=audit.parse_types(method[2])
                        seeds.append({
                            "method":method,
                            "long_or_wide_parameter_count":sum(p in ("J","D") for p in params),
                            "boolean_parameter_count":sum(p=="Z" for p in params),
                            "list_parameter_count":sum("List;" in p for p in params),
                            "source_parameter_count":sum("LSl6;" in p or "LiLb;" in p for p in params),
                            "item_parameter_count":sum(p==MEDIA_ITEM for p in params),
                        })
    if dex_count!=6 or len(seeds)>64 or len(seeds)<1:
        raise ValueError("A1414_REACHABILITY_SIGNED_OWNER_SCOPE")
    rows=[]
    for seed in sorted(seeds,key=lambda s:item_audit.token(s["method"])):
        method=seed.pop("method")
        proof=bounded_forward(method,definitions)
        rows.append({"token":item_audit.token(method),**seed,**proof})
    return {
        "verdict":"A1414_SIGNED_ITEM_TO_FILEINFO_CALLGRAPH_BOUNDED_READONLY",
        "six_signed_dex_verified":dex_count==6,
        "defined_method_count":len(definitions),
        "typed_item_seed_count":len(seeds),
        "maximum_hops":MAX_DEPTH,
        "results":rows,
        "all_seeds_bounded":all(r["bounded"] for r in rows),
        "any_direct_static_seed_reaches_both":any(
            r.get("fileinfo_and_source_setter_reached_together",False)
            for r in rows),
        "dynamic_dispatch_and_coroutine_identity_not_proven":True,
        "same_current_mediaitem_assignment_not_proven":True,
        "audio_or_continuity_on_owner_phone_not_tested":True,
        "no_original_member_names_media_or_private_binary_exported":True,
    }


def run(xapk):
    if os.environ.get("GITHUB_ACTIONS")!="true" or os.environ.get(
        "GITHUB_REPOSITORY")!="manufact-test/nomusic":
        raise RuntimeError("A1414_ITEM_REACHABILITY_PRIVATE_CI_ONLY")
    if (not xapk.is_file()
            or xapk.stat().st_size!=audit.PINNED_XAPK_BYTES
            or trusted.sha256_file(xapk)!=audit.PINNED_XAPK_SHA256):
        raise ValueError("A1414_REACHABILITY_PINNED_XAPK_MISMATCH")
    with tempfile.TemporaryDirectory(prefix="celikom-a1414-forward-") as tmp:
        splits=audit.unbundle_candidate(xapk,Path(tmp))
        if (len(splits)!=16 or
                audit.verify_split_set(splits).get("verified_issuer_signed_splits")!=16):
            raise ValueError("A1414_REACHABILITY_SIGNED_SPLITS_UNAVAILABLE")
        return inspect(splits)


def main():
    parser=argparse.ArgumentParser()
    parser.add_argument("--xapk",required=True,type=Path)
    args=parser.parse_args()
    print("A1414_ITEM_FILEINFO_PROXIMITY="+json.dumps(run(args.xapk),sort_keys=True))


if __name__=="__main__":
    main()
