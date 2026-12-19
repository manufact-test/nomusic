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
    for dex in dexes:
        for cls in range(dex.class_count):
            at=dex.class_offset+cls*32
            if dex.descriptor(dex.u32(at))!=UC2:continue
            string_fields += [name for kind,name,typ in previous.fields_for(dex,cls)
                              if kind=="instance" and typ=="Ljava/lang/String;"]
        for method,_flags,off in audit.method_definitions_with_flags(dex):
            owner,name,signature=method
            if owner==UC2 and name=="<init>" and signature==EXPECTED_CONSTRUCTOR:
                constructor_count+=1
            if not off:continue
            method_count+=1
            for _pc,op,words in audit.instructions(dex,off):
                if op not in (0x54,0x5b) or len(words)<2:continue
                try: field_owner,field_name,field_type=audit.field_id(dex,words[1])
                except (KeyError,IndexError,ValueError):continue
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
            if "LUC2;" in signature and signature.endswith(")Ljava/lang/String;"):
                methods_return_string_from_spec+=1
    if constructor_count!=1 or len(string_fields)!=1:
        return {
            "verdict":"UC2_CUSTOM_CACHE_KEY_NOT_UNIQUE_OR_CONSTRUCTOR_DRIFT",
            "unique_constructor":constructor_count==1,
            "unique_instance_string_field":len(string_fields)==1,
            "mutable_runtime_writes_permitted":False,
            "safe_mode_cache_write_proven":False,
            "selected_track_period_cache_join_proven":False
        }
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
                    if re.fullmatch(r"classes[0-9]*\\.dex",member.filename):
                        if member.file_size>audit.DEX_MAX:raise ValueError("DEX_SIZE_BOUND")
                        dexes.append(audit.Dex(archive.read(member.filename)))
        if len(dexes)!=6:raise ValueError("SIGNED_DEX_COUNT_CHANGED")
        report=analyze(dexes)
    print("A1_480_UC2_EXACT_CACHE_KEY_BOUNDARY="+json.dumps(report,sort_keys=True,separators=(",",":")))

if __name__=="__main__":main()
