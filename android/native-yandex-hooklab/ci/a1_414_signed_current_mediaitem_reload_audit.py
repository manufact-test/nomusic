#!/usr/bin/env python3
"""A1-414: read-only signed-vendor MediaItem/reload contract audit.

Never calls a vendor method and never changes Android audio. Uses the exact
pinned issuer-signed XAPK only inside temporary GitHub Actions storage.
Emits bounded method-role counts; no vendor source, ID, URL, keys or media.
This is ABI/callsite evidence, NOT a proof of same-position gapless reload.
"""
from __future__ import annotations

import argparse
from collections import Counter, defaultdict
import hashlib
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

# NAV44 verified issuer media-item model is LOf6 (not the unobfuscated library type).
MEDIA_ITEM = "LOf6;"
PUBLIC_MEDIA_ITEM = "Landroidx/media3/common/MediaItem;"
FILEINFO = "Lcom/yandex/music/shared/player/content/remote/fileinfo/FileInfoApi;"
PLAYER_ROOTS = {
    "Landroidx/media3/common/Player;",
    "Landroidx/media3/exoplayer/ExoPlayer;",
    "Landroidx/media3/exoplayer/d;",
    "LfH7;", "LsO7;", "LBs4;", "LrD0;", "Lp24;", "LA14;",
    "LDq2;", "Lwq2;",
}
SOURCE_SETTER = ("Landroidx/media3/exoplayer/d;", "e", "(LSl6;J)V")
SIGNED_SELECTOR = ("LcA9;", "extends",
    "(LcA9;LA14;LtCa;Ljava/lang/Long;JJZLn26;Lnk0;Ljava/lang/String;)V")
MAX_CALLS_PER_METHOD = 2000
MAX_DIRECT_CALLERS = 10000
MAX_OUTPUT_ROWS = 40


def role(method):
    """Classify only public Java ABI names with a compatible type shape."""
    owner, name, signature = method
    if not owner.startswith(("Landroidx/media3/", "Lcom/google/android/exoplayer2/")):
        return None
    try:
        args = audit.parse_types(signature)
        returns = signature.split(")", 1)[1]
    except (ValueError, IndexError):
        return None
    if name == "setMediaItem" and any(x in (MEDIA_ITEM,PUBLIC_MEDIA_ITEM) for x in args):
        return "SET_ITEM"
    if name == "setMediaItems" and any("List;" in x for x in args):
        return "SET_ITEMS"
    if name == "replaceMediaItem" and any(x in (MEDIA_ITEM,PUBLIC_MEDIA_ITEM) for x in args):
        return "REPLACE_ITEM"
    if name == "setMediaSource":
        return "SET_SOURCE"
    if name == "setMediaSources":
        return "SET_SOURCES"
    if name == "prepare" and not args and returns == "V":
        return "PREPARE"
    if name == "stop" and returns == "V":
        return "STOP_NOARG" if not args else "STOP_WITH_ARGS"
    if name == "seekTo":
        return "SEEK_TO"
    if name in ("playFromMediaId", "prepareFromMediaId"):
        return "SESSION_RELOAD"
    return None


def typed_item_abi(method):
    """Report a typed candidate without claiming it is a safe setter."""
    owner, _name, signature=method
    if owner not in PLAYER_ROOTS:
        return False
    try:
        args=audit.parse_types(signature)
    except ValueError:
        return False
    return MEDIA_ITEM in args


def token(method):
    """Stable opaque target key; raw issuer member names never leave CI."""
    return hashlib.sha256("|".join(method).encode("utf-8")).hexdigest()[:16]


def owner_category(owner):
    if owner in PLAYER_ROOTS:
        return "EXACT_PLAYER"
    if owner.startswith("Landroidx/media3/"):
        return "MEDIA3_INTERNAL"
    if owner.startswith("Lcom/yandex/"):
        return "PUBLISHER_NAMED"
    if owner.startswith(("Landroid/", "Ljava/", "Lkotlin/", "Lretrofit2/")):
        return "LIBRARY"
    return "PUBLISHER_OBFUSCATED_OR_OTHER"


def characterize_caller(dex, method, code_off, cached):
    """Summarize direct call types without logging vendor names or values."""
    key=(method, code_off)
    if key in cached:
        return cached[key]
    invokes=[]
    for _pc, opcode, words in audit.instructions(dex, code_off):
        if opcode not in audit.INVOKES:
            continue
        invokes.append(dex.method(words[1]))
        if len(invokes)>MAX_CALLS_PER_METHOD:
            raise ValueError("A1414_CALLSITE_EDGE_BOUND")
    out={
        "fileinfo_direct":any(x[0]==FILEINFO for x in invokes),
        "signed_selector_direct":SIGNED_SELECTOR in invokes,
        "same_source_setter_direct":SOURCE_SETTER in invokes,
        "mediaitem_typed_direct":any(MEDIA_ITEM in x[2] for x in invokes),
        "other_player_item_calls":sum(role(x) in ("SET_ITEM","SET_ITEMS","REPLACE_ITEM")
                                      for x in invokes),
        "transport_reload_direct":any(x[1] in ("playFromMediaId", "prepareFromMediaId")
                                     for x in invokes),
        "stop_direct":any(role(x) in ("STOP_NOARG","STOP_WITH_ARGS") for x in invokes),
        "seek_direct":any(role(x)=="SEEK_TO" for x in invokes),
        "prepare_direct":any(role(x)=="PREPARE" for x in invokes),
    }
    cached[key]=out
    return out


def inspect(splits):
    definitions=defaultdict(list)
    calls=defaultdict(list)
    dex_count=0
    issuer_methods=0
    fileinfo_defs=[]
    media_item_methods=Counter()
    fileinfo_method_refs=set()
    exact_player_item_typed_declarations=Counter()
    exact_player_item_typed_references=set()
    exact_player_item_typed_caller_sites=Counter()
    signed_source_item_getters=0
    signed_source_item_ctors=0
    typed_profiles={}
    typed_invocations=defaultdict(Counter)
    for apk in splits:
        with zipfile.ZipFile(apk) as archive:
            for entry in archive.infolist():
                if not re.fullmatch(r"classes[0-9]*\.dex", entry.filename):
                    continue
                if entry.file_size>audit.DEX_MAX:
                    raise ValueError("A1414_DEX_TOO_LARGE")
                dex_count+=1
                dex=audit.Dex(archive.read(entry.filename))
                for index in range(dex.method_count):
                    referenced=dex.method(index)
                    if referenced[0]==FILEINFO:
                        fileinfo_method_refs.add(referenced)
                    if typed_item_abi(referenced):
                        exact_player_item_typed_references.add(referenced)
                # Declared player methods and all concrete direct invoke sites:
                # only already-named public API ABI edges are exported.
                for method, flags, code_off in audit.method_definitions_with_flags(dex):
                    issuer_methods+=1
                    category=role(method)
                    if method[0]=="LiLb;" and method[1]=="<init>" and MEDIA_ITEM in method[2]:
                        signed_source_item_ctors+=1
                    if method[0]=="LiLb;" and method[2]=="()"+MEDIA_ITEM:
                        signed_source_item_getters+=1
                    if typed_item_abi(method):
                        exact_player_item_typed_declarations[
                            "WITH_EXECUTABLE_BODY" if code_off else "ABSTRACT"]+=1
                        if token(method) in typed_profiles:
                            raise ValueError("A1414_TYPED_DEFINITION_NOT_UNIQUE")
                        params=audit.parse_types(method[2])
                        candidate_calls=[]
                        if code_off:
                            for _at,op,words in audit.instructions(dex,code_off):
                                if op in audit.INVOKES:
                                    candidate_calls.append(dex.method(words[1]))
                                if len(candidate_calls)>MAX_CALLS_PER_METHOD:
                                    raise ValueError("A1414_TYPED_METHOD_INVOKE_LIMIT")
                        typed_profiles[token(method)]={
                            "owner_role":owner_category(method[0]),
                            "item_argument_positions":[i for i,x in enumerate(params) if x==MEDIA_ITEM],
                            "method_is_constructor":method[1]=="<init>",
                            "is_static":bool(flags & audit.ACC_STATIC),
                            "returns_void":method[2].endswith(")V"),
                            "method_body_invokes":len(candidate_calls),
                            "direct_fileinfo_calls":sum(m[0]==FILEINFO for m in candidate_calls),
                            "direct_signed_source_selector_calls":sum(m==SIGNED_SELECTOR for m in candidate_calls),
                            "direct_native_source_setter_calls":sum(m==SOURCE_SETTER for m in candidate_calls),
                            "direct_source_holder_constructs":sum(m[0]=="LiLb;" and m[1]=="<init>" for m in candidate_calls),
                            "direct_session_transport_calls":sum(m[1] in ("playFromMediaId","prepareFromMediaId") for m in candidate_calls),
                            "direct_player_prepare_calls":sum(role(m)=="PREPARE" for m in candidate_calls),
                            "direct_player_stop_calls":sum(role(m) in ("STOP_NOARG","STOP_WITH_ARGS") for m in candidate_calls),
                            "direct_player_seek_calls":sum(role(m)=="SEEK_TO" for m in candidate_calls),
                            "direct_media_item_typed_calls":sum(typed_item_abi(m) for m in candidate_calls),
                            "direct_collection_mutation_calls":sum(m[0] in
                                ("Ljava/util/List;","Ljava/util/Collection;",
                                 "Ljava/util/ArrayList;") and m[1] in
                                 ("add","set","remove","clear","addAll","removeAll")
                                 for m in candidate_calls),
                        }
                    if method[0] in PLAYER_ROOTS and category:
                        definitions[category].append((method, flags, bool(code_off)))
                    if method[0]==FILEINFO:
                        fileinfo_defs.append((method, flags, bool(code_off)))
                    if not code_off:
                        continue
                    target_site=False
                    direct=[]
                    for _pc, opcode, words in audit.instructions(dex,code_off):
                        if opcode not in audit.INVOKES:
                            continue
                        callee=dex.method(words[1])
                        callee_role=role(callee)
                        if typed_item_abi(callee):
                            category=owner_category(method[0])
                            exact_player_item_typed_caller_sites[category]+=1
                            typed_invocations[token(callee)][category]+=1
                        if callee_role in ("SET_ITEM", "SET_ITEMS", "REPLACE_ITEM",
                                           "SET_SOURCE", "SET_SOURCES",
                                           "PREPARE", "STOP_NOARG",
                                           "STOP_WITH_ARGS", "SEEK_TO"):
                            target_site=True
                            if len(calls[callee_role])>=MAX_DIRECT_CALLERS:
                                raise ValueError("A1414_DIRECT_CALLER_LIMIT")
                            calls[callee_role].append({
                                "owner":owner_category(method[0]),
                                "callee_owner":owner_category(callee[0]),
                                "same_method_direct_fileinfo":False,
                                "same_method_direct_selector":False,
                                "same_method_direct_setter":False,
                                "same_method_direct_seek":False,
                                "same_method_direct_stop":False,
                                "same_method_direct_prepare":False,
                                "same_method_direct_session_reload":False,
                            })
                            direct.append((callee_role,len(calls[callee_role])-1))
                    if target_site:
                        # Inspect calls once more for a structural same-caller edge.
                        # Not a causal flow; the result never authorizes invocation.
                        found={"fileinfo":False,"selector":False,"setter":False,
                               "seek":False,"stop":False,"prepare":False,
                               "session":False}
                        for _pc,opcode,words in audit.instructions(dex,code_off):
                            if opcode not in audit.INVOKES:
                                continue
                            m=dex.method(words[1])
                            k=role(m)
                            found["fileinfo"]|=(m[0]==FILEINFO)
                            found["selector"]|=(m==SIGNED_SELECTOR)
                            found["setter"]|=(m==SOURCE_SETTER)
                            found["seek"]|=(k=="SEEK_TO")
                            found["stop"]|=(k in ("STOP_NOARG","STOP_WITH_ARGS"))
                            found["prepare"]|=(k=="PREPARE")
                            found["session"]|=(m[1] in ("playFromMediaId","prepareFromMediaId"))
                        for category,idx in direct:
                            row=calls[category][idx]
                            for k,v in found.items():
                                row["same_method_direct_"+("session_reload" if k=="session"
                                    else "selector" if k=="selector"
                                    else "fileinfo" if k=="fileinfo"
                                    else "setter" if k=="setter" else k)]=v
    if dex_count!=6:
        raise ValueError("A1414_PINNED_SIGNED_DEX_COUNT")
    summary={}
    for category,rows in sorted(calls.items()):
        counts=Counter(r["owner"] for r in rows)
        summary[category]={
            "direct_invoke_sites":len(rows),
            "publisher_or_obfuscated_caller_sites":sum(
                n for c,n in counts.items() if c.startswith("PUBLISHER")),
            "callee_exact_player_sites":sum(
                x["callee_owner"]=="EXACT_PLAYER" for x in rows),
            "same_method_direct_fileinfo_count":sum(x["same_method_direct_fileinfo"] for x in rows),
            "same_method_direct_signed_selector_count":sum(x["same_method_direct_selector"] for x in rows),
            "same_method_direct_same_source_setter_count":sum(x["same_method_direct_setter"] for x in rows),
            "same_method_direct_stop_count":sum(x["same_method_direct_stop"] for x in rows),
            "same_method_direct_seek_count":sum(x["same_method_direct_seek"] for x in rows),
            "same_method_direct_prepare_count":sum(x["same_method_direct_prepare"] for x in rows),
            "same_method_direct_session_reload_count":sum(x["same_method_direct_session_reload"] for x in rows),
        }
    decls={}
    for category,rows in sorted(definitions.items()):
        decls[category]={
            "declared":len(rows),
            "has_body":sum(bool(code) for _method,_flags,code in rows),
        }
    return {
        "verdict":"A1414_SIGNED_MEDIAITEM_UPPER_REFRESH_ABI_READONLY",
        "dex_count":dex_count,
        "issuer_defined_concrete_methods":issuer_methods,
        "fileinfo_interface_concrete_definitions":len(fileinfo_defs),
        "fileinfo_interface_method_references":len(fileinfo_method_refs),
        "exact_player_method_declarations":decls,
        "signed_mediaitem_type":"OBFUSCATED_OF6_NAV44",
        "source_holder_item_typed_constructor_count":signed_source_item_ctors,
        "source_holder_item_typed_getter_count":signed_source_item_getters,
        "exact_player_item_typed_method_references":
            len(exact_player_item_typed_references),
        "exact_player_item_typed_declarations":
            dict(sorted(exact_player_item_typed_declarations.items())),
        "exact_player_item_typed_callers":
            dict(sorted(exact_player_item_typed_caller_sites.items())),
        "typed_candidate_profiles":[
            {"token":name,**p,"direct_invocation_caller_roles":
                dict(sorted(typed_invocations.get(name,{}).items()))}
            for name,p in sorted(typed_profiles.items())
        ],
        "caller_proximity_not_causality":summary,
        "same_item_resubmission_refetch_proven":False,
        "current_song_session_source_identity_proven":False,
        "preserved_position_without_flush_proven":False,
        "original_audio_read_or_selected_alt_read_proven":False,
        "safe_to_invoke_mediaitem_mutation":False,
        "no_original_binary_or_user_data_exported":True,
    }


def main():
    parser=argparse.ArgumentParser()
    parser.add_argument("--xapk",required=True,type=Path)
    args=parser.parse_args()
    if os.environ.get("GITHUB_ACTIONS")!="true" or os.environ.get(
            "GITHUB_REPOSITORY")!="manufact-test/nomusic":
        raise RuntimeError("A1414_PRIVATE_CI_ONLY")
    if (not args.xapk.is_file()
            or args.xapk.stat().st_size!=audit.PINNED_XAPK_BYTES
            or trusted.sha256_file(args.xapk)!=audit.PINNED_XAPK_SHA256):
        raise ValueError("A1414_PINNED_XAPK_MISMATCH")
    with tempfile.TemporaryDirectory(prefix="celikom-a1414-mediaitem-") as tmp:
        splits=audit.unbundle_candidate(args.xapk,Path(tmp))
        if (len(splits)!=16 or
                audit.verify_split_set(splits).get("verified_issuer_signed_splits")!=16):
            raise ValueError("A1414_SIGNED_SPLITS_UNAVAILABLE")
        report=inspect(splits)
    print("A1414_SIGNED_UPPER_RELOAD="+json.dumps(report,sort_keys=True))


if __name__=="__main__":
    main()
