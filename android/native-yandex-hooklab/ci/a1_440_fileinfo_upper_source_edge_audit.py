#!/usr/bin/env python3
"""A1-440: CI-only publisher-signed FileInfoApi -> source constructor proximity.

This scans only invocation/type edges in the pinned 2025 six DEX. It neither
edits the publisher/queue nor treats a callgraph match as fresh FileInfo,
source selection, codec, or acoustic proof. No private member names exported.
"""
from __future__ import annotations

import argparse
import hashlib
import json
import os
from pathlib import Path
import re
import tempfile
import zipfile

import lft2_class_inspection as trusted

audit=trusted.audit
FILEINFO_API="Lcom/yandex/music/shared/player/content/remote/fileinfo/FileInfoApi;"
FILEINFO_DTOS={
    "Lcom/yandex/music/shared/player/content/remote/fileinfo/GetFileInfoDto;",
    "Lcom/yandex/music/shared/player/content/remote/fileinfo/FileInfoDto;",
    "Lcom/yandex/music/shared/player/content/remote/fileinfo/OldGetFileInfoDto;",
}
# These are independently verified 2025 host original constructors, not guesses.
SOURCE_OWNERS={"LiLb;","LlLb;","LcA9;","Landroidx/media3/exoplayer/d;"}
MAX_DALVIK_METHODS=350000
MAX_EDGE_GROUP=1000


def token(method) -> str:
    return hashlib.sha256(json.dumps(method, ensure_ascii=True,
          separators=(",",":")).encode("utf-8")).hexdigest()[:16]


def assess(direct_file, direct_source, reverse_file, reverse_source):
    overlap=set(direct_file)&set(direct_source)
    one_hop=set(reverse_file)&set(reverse_source)
    any_file_roots=bool(direct_file)
    return {
        "verdict": "A1_440_NO_VERIFIED_FUTURE_FILEINFO_REBIND",
        "original_fileinfo_api_direct_caller_count":len(direct_file),
        "original_source_constructor_or_setter_direct_caller_count":len(direct_source),
        "same_method_direct_fileinfo_and_source_count":len(overlap),
        "single_hop_common_parent_count":len(one_hop),
        "candidate_direct_tokens":sorted(token(x) for x in overlap)[:12],
        "candidate_common_parent_tokens":sorted(token(x) for x in one_hop)[:12],
        "fileinfo_api_referenced":any_file_roots,
        "queue_targeted_future_only":False,
        "a_refetch_callsite_proven":False,
        "new_selected_publisher_source_proven":False,
        "original_playback_continuity_proven":False,
        "owner_audio_substitution_proven":False,
        "may_install_audio_fix":False,
    }


def scan_signed_splits(splits):
    roots_file,roots_source=set(),set()
    # Restrict the graph to source/FileInfo call parents rather than dumping
    # every private class/method or serializing an unbounded whole-app graph.
    total=0
    for apk in splits:
        with zipfile.ZipFile(apk) as container:
            for entry in container.infolist():
                if not re.fullmatch(r"classes[0-9]*\.dex",entry.filename):
                    continue
                dex=audit.Dex(container.read(entry.filename))
                for method,flags,off in audit.method_definitions_with_flags(dex):
                    total+=1
                    if total>MAX_DALVIK_METHODS:
                        raise ValueError("A1_440_METHOD_CENSUS_TOO_LARGE")
                    if not off:continue
                    file_call=False;source_call=False
                    for _,op,words in audit.instructions(dex,off):
                        if op not in audit.INVOKES:continue
                        callee=dex.method(words[1])
                        if callee[0]==FILEINFO_API:file_call=True
                        # Require original actual source constructor or
                        # publisher original player setter, not any helper.
                        if (callee[0] in SOURCE_OWNERS and (
                            callee[1]=="<init>" or
                            callee[0]=="LcA9;" and callee[1]=="extends")):
                            source_call=True
                    if file_call:roots_file.add(method)
                    if source_call:roots_source.add(method)
                    if len(roots_file)>MAX_EDGE_GROUP or len(roots_source)>MAX_EDGE_GROUP:
                        raise ValueError("A1_440_TOO_MANY_SOURCE_CALLERS")
    parents_file,parents_source=set(),set()
    if roots_file or roots_source:
        for apk in splits:
            with zipfile.ZipFile(apk) as container:
                for entry in container.infolist():
                    if not re.fullmatch(r"classes[0-9]*\.dex",entry.filename):
                        continue
                    dex=audit.Dex(container.read(entry.filename))
                    for method,flags,off in audit.method_definitions_with_flags(dex):
                        if not off:continue
                        for _,op,words in audit.instructions(dex,off):
                            if op not in audit.INVOKES:continue
                            callee=dex.method(words[1])
                            if callee in roots_file:parents_file.add(method)
                            if callee in roots_source:parents_source.add(method)
                        if len(parents_file)>MAX_EDGE_GROUP or len(parents_source)>MAX_EDGE_GROUP:
                            raise ValueError("A1_440_UPSTREAM_CALLER_BOUND")
    return assess(roots_file,roots_source,parents_file,parents_source)


def run(xapk:Path):
    if (os.getenv("GITHUB_ACTIONS")!="true"
        or os.getenv("GITHUB_REPOSITORY")!="manufact-test/nomusic"):
        raise RuntimeError("A1_440_PRIVATE_SIGNED_CI_ONLY")
    if (not xapk.is_file() or xapk.stat().st_size!=trusted.PINNED_XAPK_BYTES
        or trusted.sha256_file(xapk)!=trusted.PINNED_XAPK_SHA256):
        raise ValueError("A1_440_PINNED_SIGNED_XAPK_REQUIRED")
    with tempfile.TemporaryDirectory(prefix="celikom-a1-440-original-") as tmp:
        splits=audit.unbundle_candidate(xapk,Path(tmp))
        if (len(splits)!=16 or
            audit.verify_split_set(splits).get("verified_issuer_signed_splits")!=16):
            raise ValueError("A1_440_ORIGINAL_SIGNED_16_SPLITS_REQUIRED")
        return scan_signed_splits(splits)


if __name__=="__main__":
    parser=argparse.ArgumentParser()
    parser.add_argument("--xapk",required=True,type=Path)
    opts=parser.parse_args()
    print("A1_440_FILEINFO_SOURCE_EDGE_AUDIT="+json.dumps(
        run(opts.xapk),sort_keys=True,separators=(",",":")))
