#!/usr/bin/env python3
"""A1-414: resolve EXACT signed FileInfo upstream state machine and coroutine constructor entry.

Read-only, bounded trace. Emits anonymous hashes and fixed role/shape categories;
never exports original code, names, URL, track/album IDs, media or credentials.
Direct invokes/allocations/ctor linkage are source-level evidence only, not a
selected-song refresh or a guarantee of seamless sound.
"""
from __future__ import annotations
import argparse
from collections import defaultdict, Counter, deque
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
import a1_414_signed_current_mediaitem_reload_audit as base
import a1_414_signed_fileinfo_upstream_audit as upstream

MAX_EDGES=2000000
MAX_CTOR_SITES=50
MAX_NODE_REPORT=50
MAX_METHOD_INVOKES=2000
CONTINUATIONS=("Lkotlin/coroutines/Continuation;",
 "Lkotlin/coroutines/jvm/internal/ContinuationImpl;",
 "Lkotlin/coroutines/jvm/internal/SuspendLambda;",
 "Lkotlin/coroutines/jvm/internal/BaseContinuationImpl;")

def category_descriptor(desc):
    if desc in CONTINUATIONS or "Continuation;" in desc:
        return "CONTINUATION"
    if desc.endswith("CoroutineScope;") or desc.endswith("CoroutineContext;"):
        return "COROUTINE_SCOPE_OR_CONTEXT"
    if desc=="Ljava/lang/String;":
        return "STRING"
    if desc in ("I","J","Z","F","D","B","S"):
        return "PRIMITIVE"
    if desc=="LOf6;":
        return "SIGNED_MEDIA_ITEM"
    if desc=="LtCa;":
        return "SIGNED_TRACK_WRAPPER"
    if desc=="Lru/yandex/music/data/audio/o;":
        return "SIGNED_TRACK_MODEL"
    if desc=="Lcom/yandex/music/shared/player/content/remote/fileinfo/FileInfoApi;":
        return "REAL_FILEINFO_API"
    if desc in ("LSl6;","LiLb;"):
        return "EXOPLAYER_SOURCE"
    if desc in base.PLAYER_ROOTS:
        return "EXOPLAYER"
    if desc=="Landroid/media/session/MediaSession;":
        return "MEDIASESSION"
    if "FileInfoDto;" in desc:
        return "FILEINFO_DTO"
    if desc.startswith("Lkotlin/") or desc.startswith("Lkotlinx/"):
        return "KOTLIN_RUNTIME"
    if desc.startswith("Ljava/") or desc.startswith("Landroid/"):
        return "FRAMEWORK_OR_JAVA"
    return "UNKNOWN_SIGNED_TYPE"

def owner_method_role(method):
    if method[1]=="invokeSuspend":
        return "INVOKE_SUSPEND"
    if method[1]=="invoke":
        return "INVOKE"
    if method[1]=="resumeWith":
        return "RESUME_WITH"
    if method[1]=="run":
        return "RUN"
    if method[1]=="<init>":
        return "CONSTRUCTOR"
    if method[1]=="create":
        return "CREATE"
    if method[1]=="call":
        return "CALL"
    if method[1] in ("getFileInfo","get","post","send","execute","launch","async","withContext"):
        return "NAMED_ASYNC_OR_API_CALL"
    if method[0]==base.FILEINFO:
        return "FILEINFO_API_CALL"
    return "OBFUSCATED_OR_OTHER"

def field_reads_writes(dex,code):
    reads=Counter();writes=Counter()
    for _pc,op,words in audit.instructions(dex,code):
        if 0x52<=op<=0x58 or 0x60<=op<=0x66:
            reads[category_descriptor(audit.field_id(dex,words[1])[2])]+=1
        elif 0x59<=op<=0x5f or 0x67<=op<=0x6d:
            writes[category_descriptor(audit.field_id(dex,words[1])[2])]+=1
    return dict(sorted(reads.items())),dict(sorted(writes.items()))

def class_parents(dex):
    out={}
    for i in range(dex.class_count):
        pos=dex.class_offset+i*32
        owner=dex.descriptor(dex.u32(pos))
        sup=dex.u32(pos+8)
        out[owner]=dex.descriptor(sup) if sup!=0xffffffff else None
    return out

def inspect(splits):
    definitions={}
    reverse=defaultdict(set)
    ctor_invokers=defaultdict(set)
    fileinfo_callers=set()
    owner_super={}
    count=0;edges=0
    for apk in splits:
        with zipfile.ZipFile(apk) as archive:
            for ent in archive.infolist():
                if not re.fullmatch(r"classes[0-9]*\.dex",ent.filename):continue
                count+=1
                dex=audit.Dex(archive.read(ent.filename))
                owner_super.update(class_parents(dex))
                for method,flags,code in audit.method_definitions_with_flags(dex):
                    definitions[method]=(dex,flags,code)
                    invokes=0
                    for _pc,op,words in audit.instructions(dex,code):
                        if op not in audit.INVOKES:continue
                        invokes+=1
                        if invokes>MAX_METHOD_INVOKES:raise ValueError("A1414_ASYNC_METHOD_EDGE_LIMIT")
                        callee=dex.method(words[1])
                        reverse[callee].add(method)
                        edges+=1
                        if edges>MAX_EDGES:raise ValueError("A1414_ASYNC_GLOBAL_EDGE_LIMIT")
                        if callee[0]==base.FILEINFO:fileinfo_callers.add(method)
                        if callee[1]=="<init>" and callee[0].startswith("L"):
                            ctor_invokers[callee[0]].add(method)
    if count!=6 or len(fileinfo_callers)!=1:
        raise ValueError("A1414_ASYNC_SIGNED_FILEINFO_CALLER_UNEXPECTED")

    seen=set();depths={}
    frontier=deque((m,0) for m in fileinfo_callers)
    while frontier:
        m,depth=frontier.popleft()
        if m in seen:continue
        seen.add(m);depths[m]=depth
        if depth>=6:continue
        for parent in reverse.get(m,()):
            frontier.append((parent,depth+1))
        if len(seen)>50:raise ValueError("A1414_ASYNC_UPSTREAM_TOO_MANY")
    rows=[]
    for method in sorted(seen,key=lambda k:(depths[k],base.token(k))):
        dex,flags,code=definitions[method]
        invokes=[];direct_roles=Counter()
        for _pc,op,words in audit.instructions(dex,code):
            if op not in audit.INVOKES:continue
            call=dex.method(words[1])
            direct_roles[owner_method_role(call)]+=1
            if call[0]==base.FILEINFO: direct_roles["TRUE_FILEINFO_DIRECT"]+=1
        read,write=field_reads_writes(dex,code)
        owner=method[0]
        ctor_calls=ctor_invokers.get(owner,set())
        ctor_roles=Counter(owner_method_role(x) for x in ctor_calls)
        params=audit.parse_types(method[2])
        rows.append({
            "token":base.token(method),
            "upstream_depth":depths[method],
            "role":owner_method_role(method),
            "is_abstract":bool(flags&0x400),
            "is_static":bool(flags&0x8),
            "method_arg_types":[category_descriptor(x) for x in params],
            "returns":category_descriptor(method[2].split(")")[-1]),
            "owner_superclass":category_descriptor(owner_super.get(owner) or ""),
            "owner_superclass_is_kotlin_continuation":(
                owner_super.get(owner) in CONTINUATIONS),
            "direct_invoke_roles":dict(sorted(direct_roles.items())),
            "field_read_types":read,
            "field_write_types":write,
            "same_owner_constructor_caller_count":len(ctor_calls),
            "same_owner_constructor_caller_kinds":dict(sorted(ctor_roles.items())),
            "same_owner_constructor_callers_with_signed_mediaitem":
                sum("LOf6;" in x[2] for x in ctor_calls),
            "same_owner_constructor_callers_with_signed_track":
                sum("LtCa;" in x[2] or "Lru/yandex/music/data/audio/o;" in x[2] for x in ctor_calls),
            "same_owner_constructor_callers_with_current_session":
                sum("MediaSession;" in x[2] for x in ctor_calls),
            "direct_upstream_caller_tokens":[base.token(x) for x in sorted(reverse.get(method,()))[:MAX_CTOR_SITES]],
        })
    return {
        "verdict":"A1414_REAL_FILEINFO_ASYNC_ENTRY_PROVENANCE_CATEGORIES_ONLY",
        "dex_count":count,
        "true_fileinfo_direct_caller_count":len(fileinfo_callers),
        "async_upstream_node_count":len(rows),
        "state_machine_roles":rows,
        "code_or_media_exported":False,
        "same_current_mediaitem_and_gapless_source_refetch_proven":False,
    }

def main():
    parser=argparse.ArgumentParser()
    parser.add_argument("--xapk",required=True,type=Path)
    args=parser.parse_args()
    xapk=args.xapk
    if os.environ.get("GITHUB_ACTIONS")!="true" or os.environ.get("GITHUB_REPOSITORY")!="manufact-test/nomusic":
        raise RuntimeError("A1414_ASYNC_PRIVATE_CI_ONLY")
    if (not xapk.is_file() or xapk.stat().st_size!=audit.PINNED_XAPK_BYTES or
        trusted.sha256_file(xapk)!=audit.PINNED_XAPK_SHA256):
        raise ValueError("A1414_ASYNC_PINNED_XAPK_MISMATCH")
    with tempfile.TemporaryDirectory(prefix="celikom-a1414-async-") as tmp:
        splits=audit.unbundle_candidate(xapk,Path(tmp))
        if len(splits)!=16 or audit.verify_split_set(splits).get("verified_issuer_signed_splits")!=16:
            raise ValueError("A1414_ASYNC_SIGNED_SPLITS_UNAVAILABLE")
        result=inspect(splits)
    print("A1414_SIGNED_ASYNC_BRIDGE="+json.dumps(result,sort_keys=True))

if __name__=="__main__":
    main()
