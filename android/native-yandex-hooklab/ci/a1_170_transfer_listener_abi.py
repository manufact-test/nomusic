#!/usr/bin/env python3
"""Read-only, bounded exact #170gpr Lcuv TransferListener ABI inventory.

This runs only in ephemeral CI against publisher-signed original five-split
XAPK. It NEVER modifies the publisher APK, creates a clone, or inspects owner
sessions, tracks, tokens, audio or decoder data. A signature-only inventory
cannot determine which three identically shaped callbacks are init/start/end.
Do not wire source mutation or guess a callback name from method order.
"""
from __future__ import annotations

import argparse
import contextlib
import hashlib
import json
import os
import re
import sys
import tempfile
import zipfile
from pathlib import Path

HERE=Path(__file__).resolve().parent
sys.path.insert(0,str(HERE.parent))
import audit_native_lo4y_caller_provenance_arm64 as signed

LISTENER="Lcuv;"
DATA_SOURCE="Lm48;"
DATA_SPEC="La58;"
SIG_COMMON=f"({DATA_SOURCE}{DATA_SPEC}Z)V"
SIG_BYTES=f"({DATA_SOURCE}{DATA_SPEC}ZI)V"
MAX_DEX=6

def classify(method_definitions):
    """No semantic guesses: only exact class/method shape is certified."""
    definitions=list(method_definitions)
    names=[item[1] for item in definitions]
    common=sorted(name for owner,name,proto in definitions
                  if owner==LISTENER and proto==SIG_COMMON)
    bytes_methods=sorted(name for owner,name,proto in definitions
                         if owner==LISTENER and proto==SIG_BYTES)
    distinct=len(definitions)==4 and len(set(names))==4
    exact=(
        distinct and len(common)==3 and len(bytes_methods)==1
        and all(owner==LISTENER and
                proto in (SIG_COMMON,SIG_BYTES)
                for owner,name,proto in definitions)
    )
    return {
        "verdict":"EXACT_SHAPE_ONLY" if exact else "UNPROVEN",
        "owner":LISTENER,
        "type":"publisher_transfer_listener_interface",
        "definition_count":len(definitions),
        "three_same_shape_callbacks":common if exact else [],
        "bytes_callback":bytes_methods[0] if exact else None,
        "initializing_callback":"NOT_PROVEN",
        "start_callback":"NOT_PROVEN",
        "end_callback":"NOT_PROVEN",
        "semantic_event_order_proven":False,
        "authorization_or_decoder_proven":False,
    }

def inspect_verified_splits(split_paths):
    definitions=[]
    dex_count=0
    for apk in split_paths:
        with zipfile.ZipFile(apk) as archive:
            for entry in archive.infolist():
                if not re.fullmatch(r"classes[0-9]*\.dex",entry.filename):
                    continue
                if entry.file_size>signed.DEX_MAX:
                    raise ValueError("PUBLISHER_DEX_TOO_LARGE")
                dex=signed.Dex(archive.read(entry.filename))
                dex_count+=1
                for index,flags,code in signed._method_definitions_with_flags(dex):
                    owner,name,proto=dex.method(index)
                    if owner==LISTENER:
                        definitions.append((owner,name,proto))
    if dex_count!=MAX_DEX:
        raise ValueError("PINNED_DEX_COUNT_MISMATCH")
    result=classify(definitions)
    result["verified_signed_dex_count"]=dex_count
    return result

class _Quiet:
    def write(self,s):return len(s)
    def flush(self):pass

def run(report_path:Path):
    if os.environ.get("GITHUB_ACTIONS")!="true":
        raise RuntimeError("SIGNED_PUBLISHER_CI_ONLY")
    signed.gpr.sdk_tool=signed._sdk_tool
    with tempfile.TemporaryDirectory(prefix="celikom-a1-cuv-readonly-") as tmp:
        base=Path(tmp)
        xapk=base/"publisher-original-170gpr.xapk"
        with contextlib.redirect_stdout(_Quiet()):
            url=signed.gpr.metadata()
        size,digest,sha1=signed.gpr.download(url,xapk)
        if(size!=signed.gpr.EXPECTED_XAPK_BYTES
                or digest!=signed.EXPECTED_XAPK_SHA256
                or sha1!=signed.gpr.EXPECTED_XAPK_SHA1):
            raise ValueError("PUBLISHER_ORIGINAL_DIGEST_UNEXPECTED")
        paths,publisher=signed._extract_and_verify_all_splits(
                xapk,base/"verified-splits")
        report=inspect_verified_splits(paths)
    report["publisher_source"]="PINNED_SIGNED_2026_10_3_170GPR"
    report["publisher_signed_splits_verified"]=True
    report["original_binary_exported"]=False
    report["source_mutation_enabled"]=False
    report_path.parent.mkdir(parents=True,exist_ok=True)
    report_path.write_text(json.dumps(report,indent=2,sort_keys=True)+"\n",
                           encoding="utf-8")
    return report

def main():
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--report",required=True,type=Path)
    args=parser.parse_args()
    result=run(args.report)
    print(json.dumps(result,sort_keys=True))
    if result["verdict"]!="EXACT_SHAPE_ONLY":
        raise SystemExit("ORIGINAL_CUV_TRANSFER_ABI_UNPROVEN")

if __name__=="__main__":
    main()
