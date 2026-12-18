#!/usr/bin/env python3
"""A1-414: inspect ORIGINAL signed public Android intent entrypoints read-only.

Not a command dispatcher. Parses public exports and checks bounded, exact
static FileInfo + source-setting reachability of exported callbacks only.
Never exports raw intents, original DEX, private identities or URLs.
"""
from __future__ import annotations
import argparse
from collections import Counter, defaultdict
import json
import os
from pathlib import Path
import re
import subprocess
import sys
import tempfile
import zipfile

HERE=Path(__file__).resolve().parent
sys.path.insert(0,str(HERE.parent))
import audit_native_selected_item_handoff as audit
import lft2_class_inspection as trusted
import a1_414_signed_natural_lifecycle_audit as natural
import a1_414_signed_current_mediaitem_reload_audit as original

COMPONENTS={"activity","activity-alias","receiver","service","provider"}
CALLBACKS={"onNewIntent","onReceive","onStartCommand","onBind",
           "onHandleIntent","onCreate"}
MAX_XML_SIZE=5_000_000
MAX_COMPONENTS=2500
MAX_METHODS=300000
MAX_EDGES=2000000
MAX_INVOKES=2000
PINNED_PACKAGE="ru.yandex.music"

ACTION_ROLES={
    "PLAYBACK_CONTROL":("play","pause","resume","nexttrack","prevtrack","stop"),
    "REFRESH_CURRENT":("refresh","reload","revalidate","renew","retry"),
    "DOWNLOAD_OFFLINE":("download","offline","cache"),
    "STREAM_ROUTE":("audio","stream","route","cast","handoff","session"),
}

def action_roles(value):
    s=value.lower()
    return [k for k,needles in ACTION_ROLES.items()
            if any(w in s for w in needles)]


def class_descriptor(raw):
    if not raw or len(raw)>250 or not re.fullmatch(r"[a-zA-Z0-9_.$]+",raw):
        return None
    if raw.startswith("."): raw=PINNED_PACKAGE+raw
    elif "." not in raw: raw=PINNED_PACKAGE+"."+raw
    return "L"+raw.replace(".","/")+";"


def parse_manifest_aapt(xml):
    components=[]
    stack=[]
    for line in xml.splitlines():
        stripped=line.lstrip(" ")
        indent=len(line)-len(stripped)
        node=re.match(r"E:\s*([a-zA-Z0-9_-]+)\b",stripped)
        if node:
            while stack and stack[-1][0]>=indent: stack.pop()
            name=node.group(1)
            obj=None
            if name in COMPONENTS:
                obj={"kind":name,"class":None,"exported_explicit":None,
                     "action_roles":set(),"filter_seen":False}
                components.append(obj)
                if len(components)>MAX_COMPONENTS: raise ValueError("A1414_MANIFEST_COMPONENT_LIMIT")
            stack.append((indent,name,obj))
            if name=="intent-filter":
                parent=next((x[2] for x in reversed(stack) if x[2] is not None),None)
                if parent is not None: parent["filter_seen"]=True
            continue
        if not stripped.startswith("A:"): continue
        if not stack: continue
        current=stack[-1][1]
        owner=next((x[2] for x in reversed(stack) if x[2] is not None),None)
        if owner is None: continue
        nm=re.match(r"A:\s*android:name[^=]*=\s*\"([^\"]+)\"",stripped)
        if nm:
            if current in COMPONENTS:
                owner["class"]=class_descriptor(nm.group(1))
            elif current=="action":
                owner["action_roles"].update(action_roles(nm.group(1)))
        if current in COMPONENTS and stripped.startswith("A: android:exported"):
            if re.search(r"0xffffffff|\btrue\b",stripped,re.I):
                owner["exported_explicit"]=True
            elif re.search(r"0x00000000|\bfalse\b",stripped,re.I):
                owner["exported_explicit"]=False
    return components


def inspect(splits):
    components=[]
    for apk in sorted(splits,key=lambda x:(0 if "base" in x.name.lower() else 1,x.name)):
        with zipfile.ZipFile(apk) as archive:
            if "AndroidManifest.xml" not in archive.namelist():continue
        result=subprocess.run(["aapt","dump","xmltree",str(apk),"AndroidManifest.xml"],
                              capture_output=True,timeout=25,check=False)
        if result.returncode or len(result.stdout)>MAX_XML_SIZE: continue
        parsed=parse_manifest_aapt(result.stdout.decode("utf-8","replace"))
        if len(parsed)>len(components): components=parsed
        if len(parsed)>15:break
    if not components:raise ValueError("A1414_MANIFEST_AAPT_NO_COMPONENTS")
    exported=[x for x in components if x["exported_explicit"] is True and x["class"]]
    implicit=[x for x in components if x["exported_explicit"] is None and x["filter_seen"]]
    owners={x["class"] for x in exported}
    callback_methods=[]
    reverse=defaultdict(set)
    target_fileinfo=set()
    target_selector={original.SIGNED_SELECTOR}
    target_setter={original.SOURCE_SETTER}
    method_count=0;edge_count=0;dex_count=0
    for apk in splits:
        with zipfile.ZipFile(apk) as archive:
            for ent in archive.infolist():
                if not re.fullmatch(r"classes[0-9]*\.dex",ent.filename):continue
                dex_count+=1
                dex=audit.Dex(archive.read(ent.filename))
                for method,flags,code in audit.method_definitions_with_flags(dex):
                    method_count+=1
                    if method_count>MAX_METHODS:raise ValueError("A1414_MANIFEST_METHOD_LIMIT")
                    if method[0]==original.FILEINFO:target_fileinfo.add(method)
                    if method[0] in owners and method[1] in CALLBACKS and code:
                        callback_methods.append(method)
                    if not code:continue
                    local=0
                    for _,op,words in audit.instructions(dex,code):
                        if op not in audit.INVOKES:continue
                        local+=1
                        if local>MAX_INVOKES:raise ValueError("A1414_MANIFEST_INVOKE_LIMIT")
                        callee=dex.method(words[1])
                        reverse[callee].add(method)
                        edge_count+=1
                        if edge_count>MAX_EDGES:raise ValueError("A1414_MANIFEST_EDGE_LIMIT")
                        if callee[0]==original.FILEINFO:target_fileinfo.add(callee)
    if dex_count!=6:raise ValueError("A1414_MANIFEST_SIGNED_DEX_REQUIRED")
    depths={}
    truncated={}
    for role,goals in (("FILEINFO",target_fileinfo),
                       ("SELECTOR",target_selector),("SETTER",target_setter)):
        depths[role],truncated[role]=natural.reverse_depths(reverse,goals,8,80000)
    matches=[]
    for method in callback_methods:
        d={k:depths[k].get(method) for k in depths}
        if any(v is not None for v in d.values()):
            matches.append({"token":original.token(method),"depths":d})
    return {
        "verdict":"A1414_EXPORTED_PUBLISHER_INTENTS_DIRECT_GRAPH_ONLY",
        "manifest_component_count":len(components),
        "exported_explicit_count":len(exported),
        "implicit_filter_unknown_export_count":len(implicit),
        "exported_by_type":dict(sorted(Counter(x["kind"] for x in exported).items())),
        "exported_action_role_counts":dict(sorted(Counter(
            r for x in exported for r in x["action_roles"]).items())),
        "exported_callbacks_with_bodies":len(callback_methods),
        "matching_any_audio_boundary_count":len(matches),
        "bounded_callback_paths":matches[:25],
        "reverse_graph_truncated":truncated,
        "signed_dex_count":dex_count,"defined_methods":method_count,"invoke_edges":edge_count,
        "no_deeplink_dispatched":True,
        "same_current_selected_audio_refresh_proven":False,
        "runtime_code_modified":False,"owner_device_touched":False,
    }


def main():
    parser=argparse.ArgumentParser()
    parser.add_argument("--xapk",required=True,type=Path)
    p=parser.parse_args()
    if os.environ.get("GITHUB_ACTIONS")!="true" or os.environ.get("GITHUB_REPOSITORY")!="manufact-test/nomusic":
        raise RuntimeError("A1414_MANIFEST_PRIVATE_SIGNED_CI_ONLY")
    if (not p.xapk.is_file() or p.xapk.stat().st_size!=audit.PINNED_XAPK_BYTES or
            trusted.sha256_file(p.xapk)!=audit.PINNED_XAPK_SHA256):
        raise ValueError("A1414_MANIFEST_PINNED_XAPK_MISMATCH")
    with tempfile.TemporaryDirectory(prefix="celikom-a1414-intent-") as tmp:
        splits=audit.unbundle_candidate(p.xapk,Path(tmp))
        if (len(splits)!=16 or
                audit.verify_split_set(splits).get("verified_issuer_signed_splits")!=16):
            raise ValueError("A1414_MANIFEST_SIGNER_MISMATCH")
        result=inspect(splits)
    print("A1414_SIGNED_PUBLIC_INTENTS="+json.dumps(result,sort_keys=True))


if __name__=="__main__":
    main()
