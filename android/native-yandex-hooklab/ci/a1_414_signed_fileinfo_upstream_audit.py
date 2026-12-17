#!/usr/bin/env python3
"""A1-414: bounded signed-original upstream provenance of real FileInfoApi calls.

Searches only exact DEX method invocation edges from the original Retrofit
FileInfo interface back toward known MediaItem, current source selection and
MediaSession reload callsites. No original names/URLs/IDs are printed. This
cannot infer dynamic coroutine dispatch or establish uninterrupted playback.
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

HERE=Path(__file__).resolve().parent
sys.path.insert(0,str(HERE.parent))
import audit_native_selected_item_handoff as audit
import lft2_class_inspection as trusted
import a1_414_signed_current_mediaitem_reload_audit as item
import a1_414_signed_item_fileinfo_reachability_audit as reach

MAX_EDGES=2000000
MAX_REVERSE_HOPS=6
MAX_UPSTREAM_NODES=20000
MAX_FILEINFO_DIRECT_CALLERS=64
MAX_METHOD_INVOKES=2000
SESSION_SIGNATURE="(Ljava/lang/String;Landroid/os/Bundle;)V"


def source_category(method):
    if method==item.SIGNED_SELECTOR:
        return "SIGNED_SOURCE_SELECTOR"
    if method==reach.QUEUE_UPDATE:
        return "PLAYLIST_UPDATE"
    if method==item.SOURCE_SETTER:
        return "EXOPLAYER_SOURCE_SETTER"
    if item.typed_item_abi(method):
        return "OBFUSCATED_ITEM_METHOD"
    if method[1] in ("onPlayFromMediaId","onPrepareFromMediaId") and method[2]==SESSION_SIGNATURE:
        return "MEDIASESSION_CURRENT_ID_CALLBACK"
    if method[0]=="LiLb;" and method[1]=="<init>":
        return "SOURCE_HOLDER_CONSTRUCTOR"
    if method[0] in item.PLAYER_ROOTS and method[1] in ("prepare","stop","seekTo"):
        return "PLAYER_CONTROL"
    return None


def inspect(splits):
    reverse=defaultdict(set)
    direct_origins=defaultdict(set)
    definitions_count=0
    edge_count=0
    count=0
    source_seeds=Counter()
    for apk in splits:
        with zipfile.ZipFile(apk) as archive:
            for entry in archive.infolist():
                if not re.fullmatch(r"classes[0-9]*\.dex",entry.filename):
                    continue
                count+=1
                dex=audit.Dex(archive.read(entry.filename))
                for method,flags,code in audit.method_definitions_with_flags(dex):
                    definitions_count+=1
                    category=source_category(method)
                    if category:
                        source_seeds[category]+=1
                    if not code:
                        continue
                    invokes=0
                    for _pc,op,words in audit.instructions(dex,code):
                        if op not in audit.INVOKES:
                            continue
                        invokes+=1
                        if invokes>MAX_METHOD_INVOKES:
                            raise ValueError("A1414_FILEINFO_UPSTREAM_METHOD_BOUND")
                        callee=dex.method(words[1])
                        reverse[callee].add(method)
                        edge_count+=1
                        if edge_count>MAX_EDGES:
                            raise ValueError("A1414_FILEINFO_UPSTREAM_EDGE_LIMIT")
                        if callee[0]==item.FILEINFO:
                            direct_origins[callee].add(method)
                            if sum(len(x) for x in direct_origins.values())>MAX_FILEINFO_DIRECT_CALLERS:
                                raise ValueError("A1414_FILEINFO_DIRECT_CALLER_LIMIT")
    if count!=6:
        raise ValueError("A1414_UPSTREAM_DEX_COUNT")
    frontier=deque((caller,0) for group in direct_origins.values() for caller in group)
    seen=set()
    by_depth=Counter()
    role_depth={}
    role_counts=Counter()
    while frontier:
        method,depth=frontier.popleft()
        if method in seen:
            continue
        seen.add(method)
        if len(seen)>MAX_UPSTREAM_NODES:
            raise ValueError("A1414_UPSTREAM_NODE_LIMIT")
        by_depth[depth]+=1
        role=source_category(method)
        if role:
            role_counts[role]+=1
            role_depth[role]=min(depth,role_depth.get(role,99))
        if depth>=MAX_REVERSE_HOPS:
            continue
        for parent in reverse.get(method,()):
            if parent not in seen:
                frontier.append((parent,depth+1))
    return {
        "verdict":"A1414_FILEINFO_SIGNED_UPSTREAM_STATIC_CALLSITE_AUDIT",
        "six_signed_dex_count":count,
        "defined_method_count":definitions_count,
        "invoke_edge_count":edge_count,
        "actual_fileinfo_interface_method_count":len(direct_origins),
        "direct_original_fileinfo_invoking_methods":len(
            set().union(*direct_origins.values())) if direct_origins else 0,
        "maximum_ancestor_depth":MAX_REVERSE_HOPS,
        "inspected_ancestor_count":len(seen),
        "ancestors_by_depth":dict(sorted(by_depth.items())),
        "verified_named_source_method_definition_counts":dict(sorted(source_seeds.items())),
        "ancestors_matching_possible_trigger_roles":dict(sorted(role_counts.items())),
        "minimum_upstream_depth_by_trigger_role":dict(sorted(role_depth.items())),
        "current_song_grant_refetch_continuity_proven":False,
        "dynamic_dispatch_coroutines_and_media_sessions_unresolved":True,
        "never_auto_promote_static_proximity_to_safe_audio_switch":True,
        "no_original_code_member_names_user_data_or_media_exported":True,
    }


def run(xapk):
    if os.environ.get("GITHUB_ACTIONS")!="true" or os.environ.get(
        "GITHUB_REPOSITORY")!="manufact-test/nomusic":
        raise RuntimeError("A1414_UPSTREAM_PRIVATE_ACTIONS_ONLY")
    if (not xapk.is_file()
            or xapk.stat().st_size!=audit.PINNED_XAPK_BYTES
            or trusted.sha256_file(xapk)!=audit.PINNED_XAPK_SHA256):
        raise ValueError("A1414_UPSTREAM_PINNED_ARCHIVE_MISMATCH")
    with tempfile.TemporaryDirectory(prefix="celikom-a1414-fileinfo-upstream-") as tmp:
        splits=audit.unbundle_candidate(xapk,Path(tmp))
        if (len(splits)!=16 or
                audit.verify_split_set(splits).get("verified_issuer_signed_splits")!=16):
            raise ValueError("A1414_UPSTREAM_ISSUER_SIGNATURE_MISMATCH")
        return inspect(splits)


def main():
    parser=argparse.ArgumentParser()
    parser.add_argument("--xapk",required=True,type=Path)
    args=parser.parse_args()
    print("A1414_FILEINFO_UPSTREAM="+json.dumps(run(args.xapk),sort_keys=True))


if __name__=="__main__":
    main()
