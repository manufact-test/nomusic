#!/usr/bin/env python3
"""Read-only issuer-signed UC2 DataSpec cache-key field/consumer audit.

DOES NOT mutate vendor code or introduce a cache policy. Does not export
obfuscated member identifiers, URLs, track names, tokens, audio or raw bytes.
The signed 2025 16-split package is the ONLY allowed runtime input.
"""
from __future__ import annotations
import argparse
import json
import os
from pathlib import Path
import re
import tempfile
import zipfile

import a1_private_uc2_dataspec_position_contract as previous
import lft2_class_inspection as trusted

audit=trusted.audit
UC2="LUC2;"
EXPECTED_CONSTRUCTOR="(Landroid/net/Uri;JI[BLjava/util/Map;JJLjava/lang/String;I)V"

def analyze(dexes):
    string_fields=[]
    constructor_count=0
    reads=0
    writes_in_constructor=0
    writes_outside_constructor=0
    cache_readers=0
    upstream_readers=0
    downloader_readers=0
    other_readers=0
    methods_return_string_from_spec=0
    field_owner_counts={}
    method_count=0
    candidates={}
    factory_invokers={}
    factory_callers={}
    interface_links={}
    for dex in dexes:
        for cls in range(dex.class_count):
            at=dex.class_offset+cls*32
            if dex.descriptor(dex.u32(at))!=UC2:continue
            string_fields += [name for kind,name,typ in previous.fields_for(dex,cls)
                              if kind=="instance" and typ=="Ljava/lang/String;"]
        # Decode only declared interface type IDs for bounded UC2 factory candidates.
        for cls in range(dex.class_count):
            at=dex.class_offset+cls*32
            owner=dex.descriptor(dex.u32(at))
            off_interfaces=dex.u32(at+12)
            if not off_interfaces:continue
            if len(owner)>140:continue
            size=dex.u32(off_interfaces)
            if size>12:continue
            interfaces=tuple(dex.descriptor(dex.u16(off_interfaces+4+i*2))
                             for i in range(size))
            if interfaces:interface_links[owner]=interfaces
        for method,_flags,off in audit.method_definitions_with_flags(dex):
            owner,name,signature=method
            if owner==UC2 and name=="<init>" and signature==EXPECTED_CONSTRUCTOR:
                constructor_count+=1
            if not off:continue
            method_count+=1
            candidate="LUC2;" in signature and signature.endswith(")Ljava/lang/String;")
            shape={"key_reads":0,"uri_reads":0,"uri_to_string":0,
                   "null_checks":0,"returns":0,"instructions":0}
            for _pc,op,words in audit.instructions(dex,off):
                if candidate:
                    shape["instructions"]+=1
                    if 0x38<=op<=0x3d:shape["null_checks"]+=1
                    if op==0x11:shape["returns"]+=1
                if op in audit.INVOKES and len(words)>=2:
                    try:
                        callee=dex.method(words[1])
                        if "LUC2;" in callee[2] and callee[2].endswith(")Ljava/lang/String;"):
                            key=callee
                            factory_invokers[key]=factory_invokers.get(key,0)+1
                            callers=factory_callers.setdefault(key,[])
                            if len(callers)<256:callers.append(method)
                        if candidate and callee[0]=="Landroid/net/Uri;" and callee[1]=="toString":
                            shape["uri_to_string"]+=1
                    except (KeyError,IndexError,ValueError):pass
                if op not in (0x54,0x5b) or len(words)<2:continue
                try: field_owner,field_name,field_type=audit.field_id(dex,words[1])
                except (KeyError,IndexError,ValueError):continue
                if candidate and op==0x54 and field_owner==UC2:
                    if field_type=="Landroid/net/Uri;":shape["uri_reads"]+=1
                    if field_type=="Ljava/lang/String;" and field_name in string_fields:
                        shape["key_reads"]+=1
                if field_owner!=UC2 or field_type!="Ljava/lang/String;":continue
                if field_name not in string_fields:continue
                if op==0x5b:
                    if owner==UC2 and name=="<init>":writes_in_constructor+=1
                    else:writes_outside_constructor+=1
                else:
                    reads+=1
                    low=owner.lower()
                    if "cache" in low:
                        cache_readers+=1
                    elif "upstream" in low or "datasource" in low:
                        upstream_readers+=1
                    elif "download" in low:
                        downloader_readers+=1
                    else:
                        other_readers+=1
                    role="cache" if "cache" in low else (
                        "upstream" if "upstream" in low or "datasource" in low
                        else "download" if "download" in low else "other")
                    field_owner_counts[role]=field_owner_counts.get(role,0)+1
            if candidate:
                methods_return_string_from_spec+=1
                candidates[method]=shape
    if constructor_count!=1 or len(string_fields)!=1:
        return {
            "verdict":"UC2_CUSTOM_CACHE_KEY_NOT_UNIQUE_OR_CONSTRUCTOR_DRIFT",
            "unique_constructor":constructor_count==1,
            "unique_instance_string_field":len(string_fields)==1,
            "mutable_runtime_writes_permitted":False,
            "safe_mode_cache_write_proven":False,
            "selected_track_period_cache_join_proven":False
        }
    method_shapes=[]
    for method,shape in sorted(candidates.items()):
        # Opaque candidate ordinal only: no vendor class/method names.
        entry=dict(shape)
        entry["invoke_count"]=factory_invokers.get(method,0)
        interfaces=interface_links.get(method[0],())
        entry["implemented_interface_count"]=len(interfaces)
        entry["interface_method_calls"]=sum(
            factory_invokers.get((interface,method[1],method[2]),0)
            for interface in interfaces)
        callsites=[caller for interface in interfaces
                   for caller in factory_callers.get(
                       (interface,method[1],method[2]),())]
        entry["interface_callers_with_dataspec_open_signature"]=sum(
            caller[2]=="(LUC2;)J" for caller in callsites)
        entry["interface_callers_with_dataspec_argument"]=sum(
            "LUC2;" in caller[2] for caller in callsites)
        entry["interface_callers_from_cache_named_owner"]=sum(
            "cache" in caller[0].lower() for caller in callsites)
        entry["has_cache_named_interface"]=any(
            "cache" in interface.lower() for interface in interfaces)
        method_shapes.append(entry)
    verified_candidates=[
        x for x in method_shapes
        if x["key_reads"]>=1 and x["uri_reads"]>=1
           and x["uri_to_string"]>=1 and x["null_checks"]>=1
    ]
    return {
        "verdict":("UC2_EXACT_STRING_FIELD_CONSUMERS_FOUND_READ_ONLY"
                  if reads else "UC2_KEY_NO_CONSUMERS_READ_ONLY"),
        "unique_constructor":True,
        "unique_instance_string_field":True,
        "constructor_field_writes":writes_in_constructor,
        "other_field_writes":writes_outside_constructor,
        "string_field_iget_consumers_total":reads,
        "consumer_categories":dict(sorted(field_owner_counts.items())),
        "methods_with_UC2_argument_return_string":methods_return_string_from_spec,
        "candidate_method_shapes":method_shapes,
        "default_cache_key_function_shape_count":len(verified_candidates),
        "default_cache_key_function_direct_invoke_count":
            sum(x["invoke_count"] for x in verified_candidates),
        "signed_dex_count":len(dexes),
        "body_methods_scanned":method_count,
        "mutable_runtime_writes_permitted":False,
        "safe_mode_cache_write_proven":False,
        "selected_track_period_cache_join_proven":False,
        "raw_signed_names_or_media_exported":False
    }

def main():
    parser=argparse.ArgumentParser()
    parser.add_argument("--xapk",type=Path,required=True)
    args=parser.parse_args()
    if os.getenv("GITHUB_ACTIONS")!="true" or os.getenv("GITHUB_REPOSITORY")!="manufact-test/nomusic":
        raise RuntimeError("PRIVATE_SIGNED_GITHUB_CI_ONLY")
    if args.xapk.stat().st_size!=trusted.PINNED_XAPK_BYTES or trusted.sha256_file(args.xapk)!=trusted.PINNED_XAPK_SHA256:
        raise ValueError("PINNED_XAPK_SHA_OR_SIZE_DRIFT")
    with tempfile.TemporaryDirectory(prefix="celikom-a1-480-uc2-cache-") as temp:
        splits=audit.unbundle_candidate(args.xapk,Path(temp))
        if len(splits)!=16 or audit.verify_split_set(splits).get("verified_issuer_signed_splits")!=16:
            raise ValueError("SIGNED_XAPK_16_SPLITS_REQUIRED")
        dexes=[]
        for apk in splits:
            with zipfile.ZipFile(apk) as archive:
                for member in archive.infolist():
                    if re.fullmatch(r"classes[0-9]*\.dex",member.filename):
                        if member.file_size>audit.DEX_MAX:raise ValueError("DEX_SIZE_BOUND")
                        dexes.append(audit.Dex(archive.read(member.filename)))
        if len(dexes)!=6:raise ValueError("SIGNED_DEX_COUNT_CHANGED")
        report=analyze(dexes)
    print("A1_480_UC2_EXACT_CACHE_KEY_BOUNDARY="+json.dumps(report,sort_keys=True,separators=(",",":")))

if __name__=="__main__":main()
