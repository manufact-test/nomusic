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
BYTES_SOURCE="Lg73;"
DATA_SPEC="La58;"
SIG_COMMON=f"({DATA_SOURCE}{DATA_SPEC}Z)V"
SIG_BYTES=f"({BYTES_SOURCE}{DATA_SPEC}ZI)V"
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
        # Four original method names and ABI descriptors only. No DEX
        # bodies, constants, callsites, URLs or proprietary audio.
        # This is required to distinguish a genuine alternate ABI from
        # a parser error without guessing signature order.
        "declared_methods":sorted(
            [{"name":name,"descriptor":proto}
             for owner,name,proto in definitions
             if owner==LISTENER],key=lambda row:(row["name"],row["descriptor"])
        )[:8],
        "three_same_shape_callbacks":common if exact else [],
        "bytes_callback":bytes_methods[0] if exact else None,
        "initializing_callback":"NOT_PROVEN",
        "start_callback":"NOT_PROVEN",
        "end_callback":"NOT_PROVEN",
        "semantic_event_order_proven":False,
        "authorization_or_decoder_proven":False,
    }

def _defined_interface_methods(dex):
    """Include abstract virtual methods (code_off=0); code-body scanners
    deliberately omit them, but cuv is an *interface* declaration."""
    definitions=[]
    interface_count=0
    for class_index in range(dex.class_count):
        class_off=dex.class_offset+class_index*32
        if dex.descriptor(dex.u32(class_off))!=LISTENER:
            continue
        interface_count+=1
        flags=dex.u32(class_off+4)
        if not flags & 0x200:
            raise ValueError("PUBLISHER_CUV_NOT_INTERFACE")
        class_data_off=dex.u32(class_off+24)
        if not class_data_off:
            raise ValueError("PUBLISHER_CUV_CLASS_DATA_MISSING")
        n_static,pos=signed._uleb(dex,class_data_off)
        n_instance,pos=signed._uleb(dex,pos)
        n_direct,pos=signed._uleb(dex,pos)
        n_virtual,pos=signed._uleb(dex,pos)
        if max(n_static,n_instance,n_direct,n_virtual)>128:
            raise ValueError("PUBLISHER_CUV_CLASS_DATA_LIMIT")
        for _ in range(n_static+n_instance):
            _,pos=signed._uleb(dex,pos)
            _,pos=signed._uleb(dex,pos)
        for count in (n_direct,n_virtual):
            index=0
            for _ in range(count):
                delta,pos=signed._uleb(dex,pos)
                index+=delta
                _,pos=signed._uleb(dex,pos) # access flags
                _,pos=signed._uleb(dex,pos) # code offset, often ZERO
                if index>=dex.method_count:
                    raise ValueError("PUBLISHER_CUV_METHOD_INDEX_OOB")
                triple=dex.method(index)
                if triple[0]!=LISTENER:
                    raise ValueError("PUBLISHER_CUV_METHOD_OWNER_MISMATCH")
                definitions.append(triple)
    return definitions,interface_count


def _original_g73_class_abi(dex):
    """Only original class public/protected constructor + abstract method
    descriptors; no publisher instructions/bytecode or private fields."""
    rows=[]
    for class_index in range(dex.class_count):
        off=dex.class_offset+class_index*32
        if dex.descriptor(dex.u32(off))!=BYTES_SOURCE:continue
        class_flags=dex.u32(off+4)
        data_off=dex.u32(off+24)
        if not data_off:raise ValueError("ORIGINAL_G73_CLASS_DATA_MISSING")
        n_static,pos=signed._uleb(dex,data_off)
        n_instance,pos=signed._uleb(dex,pos)
        n_direct,pos=signed._uleb(dex,pos)
        n_virtual,pos=signed._uleb(dex,pos)
        if max(n_static,n_instance,n_direct,n_virtual)>128:
            raise ValueError("ORIGINAL_G73_METHOD_COUNT_LIMIT")
        for _ in range(n_static+n_instance):
            _,pos=signed._uleb(dex,pos)
            _,pos=signed._uleb(dex,pos)
        ctors=[]
        abstract=[]
        public_or_protected_methods=[]
        methods=0
        for count in (n_direct,n_virtual):
            index=0
            for _ in range(count):
                delta,pos=signed._uleb(dex,pos)
                index+=delta
                flags,pos=signed._uleb(dex,pos)
                code,pos=signed._uleb(dex,pos)
                if index>=dex.method_count:
                    raise ValueError("ORIGINAL_G73_METHOD_OOB")
                own,name,proto=dex.method(index)
                if own!=BYTES_SOURCE:
                    raise ValueError("ORIGINAL_G73_METHOD_OWNER_MISMATCH")
                methods+=1
                item={"name":name,"descriptor":proto,
                      "public":bool(flags & 0x1),
                      "protected":bool(flags & 0x4),
                      "private":bool(flags & 0x2),
                      "final":bool(flags & 0x10),
                      "has_code":bool(code)}
                if name=="<init>":ctors.append(item)
                if flags & 0x400:abstract.append(item)
                if flags & (0x1 | 0x4):
                    public_or_protected_methods.append(item)
        rows.append({"public_class":bool(class_flags & 0x1),
                     "final_class":bool(class_flags & 0x10),
                     "abstract_class":bool(class_flags & 0x400),
                     "constructor_contracts":ctors[:8],
                     "abstract_methods":abstract[:32],
                     "subclass_accessible_methods":public_or_protected_methods[:16],
                     "method_count":methods})
    return rows


def _is_assignable(relationships,child,parent):
    """Refuse to assume that the unusual original bytes callback accepts m48."""
    seen=set()
    frontier=[child]
    while frontier and len(seen)<96:
        current=frontier.pop()
        if current==parent:return True
        if current in seen:continue
        seen.add(current)
        row=relationships.get(current)
        if row is not None:
            frontier.extend(row[1])
    return False


def _signed_g73_event_callers(dex):
    """Bound original BaseDataSource's exact cuv invoke-interface callsites.

    This is callsite location only, not a proof of which callback means
    onInitializing/onStart/onEnd, and not a runtime playback observation.
    """
    rows=[]
    for index,flags,code in signed._method_definitions_with_flags(dex):
        owner,name,proto=dex.method(index)
        if owner!=BYTES_SOURCE:continue
        for ordinal,(_pc,op,words) in enumerate(signed.instructions(dex,code)):
            if not (0x6E<=op<=0x78) or len(words)<2:continue
            if words[1]>=dex.method_count:
                raise ValueError("PUBLISHER_CUV_INVOKE_METHOD_INDEX_OOB")
            callee=dex.method(words[1])
            if callee[0]!=LISTENER:continue
            rows.append({"caller":name,"caller_descriptor":proto,
                         "callback":callee[1],
                         "callback_descriptor":callee[2],
                         "instruction_ordinal":ordinal})
            if len(rows)>64:
                raise ValueError("PUBLISHER_CUV_EVENT_CALLER_LIMIT")
    return rows


def verified_g73_event_caller_shape(calls):
    """Signed static link of 4 original BaseDataSource methods to cuv.

    These are *method* links only. Mapping c/i/y to human event names
    remains NOT_PROVEN absent independent original lifecycle evidence.
    """
    exact={
        ("d","(I)V","a",SIG_BYTES),
        ("f","()V","i",SIG_COMMON),
        ("g","(La58;)V","c",SIG_COMMON),
        ("h","(La58;)V","y",SIG_COMMON),
    }
    observed=[
        (c.get("caller"),c.get("caller_descriptor"),
         c.get("callback"),c.get("callback_descriptor"))
        for c in calls
    ]
    return len(observed)==len(exact) and set(observed)==exact


def inspect_verified_splits(split_paths):
    definitions=[]
    relationships={}
    calls=[]
    g73_class_contracts=[]
    interface_count=0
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
                types=signed.relations(dex)
                if set(relationships).intersection(types):
                    raise ValueError("PUBLISHER_CLASS_DEFINITION_DUPLICATE")
                relationships.update(types)
                g73_class_contracts.extend(_original_g73_class_abi(dex))
                calls.extend(_signed_g73_event_callers(dex))
                declared,matched=_defined_interface_methods(dex)
                definitions.extend(declared)
                interface_count+=matched
    if dex_count!=MAX_DEX:
        raise ValueError("PINNED_DEX_COUNT_MISMATCH")
    if interface_count!=1:
        raise ValueError("PUBLISHER_CUV_INTERFACE_DEFINITION_NOT_UNIQUE")
    if len(g73_class_contracts)!=1:
        raise ValueError("PUBLISHER_G73_CLASS_DEFINITION_NOT_UNIQUE")
    result=classify(definitions)
    result["g73_original_class_abi"]=g73_class_contracts[0]
    assignable=_is_assignable(relationships,DATA_SOURCE,BYTES_SOURCE)
    result["data_source_assignable_to_bytes_parameter"]=assignable
    def safe_type(ty):
        row=relationships.get(ty)
        if row is None:return {"defined":False}
        flags,parents=row
        return {"defined":True,"is_interface":bool(flags & 0x200),
                "is_abstract":bool(flags & 0x400),
                "parents":list(parents)[:8]}
    result["source_type_relationships"]={
        ty:safe_type(ty) for ty in
        (DATA_SOURCE,BYTES_SOURCE,"Lkg8;","Lkc6;")
    }
    if not assignable:
        concrete=relationships.get(BYTES_SOURCE)
        if (result["verdict"]=="EXACT_SHAPE_ONLY" and concrete is not None
                and not concrete[0] & 0x200
                and concrete[0] & 0x400
                and DATA_SOURCE in concrete[1]):
            # The signed original bytes callback requires abstract concrete
            # BaseDataSource g73, whereas our source Proxy only implements
            # the *interface* m48. This is a confirmed contract blocker
            # for the current Proxy, not an instruction to spoof a class.
            result["verdict"]="SIGNED_CONCRETE_TRANSFER_SOURCE_REQUIRED"
        else:
            result["verdict"]="UNPROVEN"
    result["interface_definition_count"]=interface_count
    result["g73_original_event_calls"]=sorted(
        calls,key=lambda row:(row["caller"],row["instruction_ordinal"]))
    result["g73_event_callsite_count"]=len(calls)
    result["g73_event_caller_shape_verified"]=verified_g73_event_caller_shape(calls)
    result["event_semantics_from_static_shape"]="NOT_PROVEN"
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
    if result["verdict"] not in (
            "EXACT_SHAPE_ONLY",
            "SIGNED_CONCRETE_TRANSFER_SOURCE_REQUIRED"):
        raise SystemExit("ORIGINAL_CUV_TRANSFER_ABI_UNPROVEN")

if __name__=="__main__":
    main()
