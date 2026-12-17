#!/usr/bin/env python3
"""A1-409 owner switch: read-only signed original FileInfo refresh ABI audit.

May run only in ephemeral GitHub Actions against the pinned signed original.
Produces fixed shape/Boolean categories, not original code, URLs, track IDs,
media data, method names or private tokens. No original APK is redistributed.
"""
from __future__ import annotations

import argparse
import json
import os
from pathlib import Path
import re
import sys
import tempfile
import zipfile

sys.path.insert(0,str(Path(__file__).resolve().parents[1]))
import audit_native_selected_item_handoff as audit
import lft2_class_inspection as trusted

FILEINFO = "Lcom/yandex/music/shared/player/content/remote/fileinfo/FileInfoApi;"
SELECTOR = ("LcA9;","extends",
    "(LcA9;LA14;LtCa;Ljava/lang/Long;JJZLn26;Lnk0;Ljava/lang/String;)V")
NEW_HOLDER = ("LiLb;","<init>","(LdA9;LgA9;LJI7;LOf6;LFq1;LHy9$a;LPAa;)V")
MAX_API_METHODS = 32
MAX_DIRECT_INVOKES = 48

def arg_category(desc):
    if desc == "Ljava/lang/String;": return "STRING"
    if desc in ("I","J","Z","B","S","F","D"): return "PRIMITIVE"
    if "Continuation;" in desc: return "CONTINUATION"
    if "Call;" in desc: return "RETROFIT_CALL"
    if "Flow;" in desc: return "FLOW"
    return "OTHER"

def inspect(splits):
    count=0
    fileinfo_defs=[]
    target=None
    for apk in splits:
        with zipfile.ZipFile(apk) as archive:
            for entry in archive.infolist():
                if not re.fullmatch(r"classes[0-9]*\.dex",entry.filename):
                    continue
                if entry.file_size>audit.DEX_MAX:
                    raise ValueError("A1409_DEX_LIMIT")
                count+=1
                dex=audit.Dex(archive.read(entry.filename))
                for method,flags,offset in audit.method_definitions_with_flags(dex):
                    if method[0] == FILEINFO:
                        fileinfo_defs.append((method,flags,offset))
                        if len(fileinfo_defs)>MAX_API_METHODS:
                            raise ValueError("A1409_FILEINFO_INTERFACE_TOO_MANY_METHODS")
                    if method==SELECTOR and offset:
                        if target is not None:
                            raise ValueError("A1409_SELECTOR_NONUNIQUE")
                        target=(apk,entry.filename,offset)
    if count!=6 or target is None:
        raise ValueError("A1409_SIGNED_SOURCE_UNAVAILABLE")
    method_shapes=[]
    for method,flags,_ in fileinfo_defs:
        desc=method[2]
        params=audit.parse_types(desc)
        return_type=desc.split(")",1)[1]
        method_shapes.append({
            "parameter_count":len(params),
            "parameter_types":[arg_category(x) for x in params],
            "return_type":arg_category(return_type),
            "is_abstract":bool(flags&0x400),
            "takes_coroutine_continuation":any(
                "Continuation;" in x for x in params),
            "zero_additional_required_inputs":len(params)==1
                and params[0]=="Ljava/lang/String;",
            "same_id_refresh_without_continuation_proven":False
        })
    apk,entry,code=target
    with zipfile.ZipFile(apk) as archive:
        dex=audit.Dex(archive.read(entry))
    instructions=list(audit.instructions(dex,code))
    source_ctor_count=0
    fileinfo_direct_count=0
    retrofit_direct_count=0
    direct_calls=0
    source_new_call_on_same_selector=False
    for pc,op,words in instructions:
        if op not in audit.INVOKES:continue
        direct_calls+=1
        if direct_calls>MAX_DIRECT_INVOKES:
            raise ValueError("A1409_DIRECT_CALL_BOUND")
        callee=dex.method(words[1])
        if callee==NEW_HOLDER:
            source_ctor_count+=1
            source_new_call_on_same_selector=True
        if callee[0]==FILEINFO:fileinfo_direct_count+=1
        if callee[0].startswith("Lretrofit2/"):retrofit_direct_count+=1
    return {
        "verdict":"SIGNED_A1409_SOURCE_REENTRY_FILEINFO_ABI_READONLY",
        "signed_dex_count":count,
        "signed_fileinfo_interface_found":len(fileinfo_defs)>0,
        "fileinfo_method_count":len(fileinfo_defs),
        "fileinfo_method_safe_shape_categories":method_shapes,
        "selector_recreates_source_synchronously":source_new_call_on_same_selector,
        "selector_new_holder_ctor_count":source_ctor_count,
        "selector_direct_fileinfo_api_invocations":fileinfo_direct_count,
        "selector_direct_retrofit_api_invocations":retrofit_direct_count,
        "fresh_fileinfo_request_after_reselect_proven":False,
        "live_audio_source_origin_proven":False,
        "no_runtime_audio_or_media_data_read":True
    }

def main():
    parser=argparse.ArgumentParser()
    parser.add_argument("--xapk",required=True,type=Path)
    args=parser.parse_args()
    if os.environ.get("GITHUB_ACTIONS")!="true":
        raise RuntimeError("A1409_EPHEMERAL_GITHUB_ACTIONS_ONLY")
    if not args.xapk.is_file() or args.xapk.stat().st_size!=audit.PINNED_XAPK_BYTES:
        raise ValueError("A1409_ORIGINAL_XAPK_SIZE")
    if trusted.sha256_file(args.xapk)!=audit.PINNED_XAPK_SHA256:
        raise ValueError("A1409_ORIGINAL_XAPK_HASH")
    with tempfile.TemporaryDirectory(prefix="celikom-a1409-") as tmp:
        with zipfile.ZipFile(args.xapk) as source:
            names=[n for n in source.namelist() if n.endswith(".apk")]
            if len(names)!=16:
                raise ValueError("A1409_XAPK_SPLIT_COUNT")
            paths=[]
            for name in names:
                if "/" in name or "\\" in name:raise ValueError("A1409_BAD_SPLIT_PATH")
                path=Path(tmp)/name
                path.write_bytes(source.read(name))
                paths.append(path)
        print(json.dumps(inspect(paths),sort_keys=True))

if __name__=="__main__":
    main()
