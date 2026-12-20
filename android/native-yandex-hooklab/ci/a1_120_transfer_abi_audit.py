#!/usr/bin/env python3
"""Read-only, bounded signed #120 DataSource/TransferListener DEX ABI inventory.

This verifies the pristine publisher XAPK first, and inspects ONLY exact
already-known #120 interface declarations and method prototypes. No method
code, strings, accounts, songs, audio data or original binaries are exported.
Static ABI compatibility is NOT a native host or playback proof.
"""
from __future__ import annotations

import argparse
import hashlib
import json
from pathlib import Path
import re
import struct
import tempfile
import zipfile

from a1_private_push_dex_method import Dex, DexError, EXPECTED_LEN, EXPECTED_SHA, uleb
from a1_private_dex_flow import decode_instructions, FlowDecodeError, INVOKE_METHOD
from uptodown_2025_gpr_ephemeral_verify import unbundle_candidate, verify_split_set

TARGETS = frozenset({
    "LCC2;", "LCC2$a;", "LvC2;", "LVJa;"
})
MAX_TARGET_METHODS = 72
MAX_METHOD_IDS = 65536
MAX_DEX_BYTES = 48_000_000

def exact_method_prototype(dex: Dex, index: int):
    """Parse only DEX proto_ids / type_list, with explicit structural bounds."""
    owner, name, proto = dex.method_signature(index)
    size, offset = struct.unpack_from("<II", dex.data, 72)
    if size > 65536 or proto >= size or offset + size * 12 > len(dex.data):
        raise DexError("120_PROTO_TABLE_INVALID")
    at = offset + 12 * proto
    return_idx, args_off = struct.unpack_from("<II", dex.data, at + 4)
    if args_off == 0:
        args = ()
    else:
        if args_off + 4 > len(dex.data):
            raise DexError("120_PROTO_ARGS_UNAVAILABLE")
        count = struct.unpack_from("<I", dex.data, args_off)[0]
        if count > 12 or args_off + 4 + 2 * count > len(dex.data):
            raise DexError("120_PROTO_ARGS_INVALID")
        args = tuple(dex.type(struct.unpack_from(
            "<H",dex.data,args_off+4+2*i)[0]) for i in range(count))
    return owner, name, args, dex.type(return_idx)


def target_method_signatures(dex: Dex):
    if dex.method_count > MAX_METHOD_IDS:
        raise DexError("120_METHOD_BOUND")
    out = {target:set() for target in TARGETS}
    for idx in range(dex.method_count):
        owner,name=dex.method(idx)
        if owner not in TARGETS:
            continue
        _,_,params,returns=exact_method_prototype(dex,idx)
        if len(out[owner]) >= MAX_TARGET_METHODS:
            raise DexError("120_TARGET_METHOD_OVERFLOW")
        if not re.fullmatch(r"[a-zA-Z_$][a-zA-Z0-9_$]{0,80}",name):
            raise DexError("120_UNEXPECTED_OBFUSCATED_METHOD")
        out[owner].add((name,params,returns))
    return out


def combine_signature_maps(items):
    merged={target:set() for target in TARGETS}
    for item in items:
        for target in TARGETS:
            merged[target].update(item[target])
            if len(merged[target])>MAX_TARGET_METHODS:
                raise DexError("120_TARGET_METHOD_OVERFLOW")
    return merged


# This is a narrow transfer callback assignability check, not a scan of
# arbitrary issuer methods. A Java Proxy implementing CC2 must be assignable
# to every listener callback's declared Source type before sending events.
PROFILE_TARGETS=frozenset({"LCC2;","LfB0;","LvC2;","LVJa;"})

def exact_interface_profiles(dex: Dex):
    found={}
    for i in range(dex.class_count):
        base=dex.class_off+32*i
        class_idx,flags,super_idx,interfaces_off=struct.unpack_from(
            "<IIII",dex.data,base)
        owner=dex.type(class_idx)
        if owner not in PROFILE_TARGETS:
            continue
        if owner in found:
            raise DexError("120_DUPLICATE_INTERFACE_PROFILE")
        interfaces=[]
        if interfaces_off:
            if interfaces_off+4>len(dex.data):
                raise DexError("120_INTERFACE_LIST_OOB")
            count=struct.unpack_from("<I",dex.data,interfaces_off)[0]
            if count>24 or interfaces_off+4+2*count>len(dex.data):
                raise DexError("120_INTERFACE_LIST_INVALID")
            interfaces=[dex.type(struct.unpack_from(
                "<H",dex.data,interfaces_off+4+2*j)[0]) for j in range(count)]
        found[owner]={
            "is_interface":bool(flags & 0x0200),
            "superclass":None if super_idx==0xffffffff else dex.type(super_idx),
            "interfaces":tuple(interfaces),
        }
    return found


def classify_source_assignability(profiles):
    cc=profiles.get("LCC2;")
    fb=profiles.get("LfB0;")
    if cc is None or fb is None:
        return {
            "declared_cc2_interface_found": cc is not None,
            "listener_fB0_declared_type_found": fb is not None,
            "fB0_is_interface": None if fb is None else fb["is_interface"],
            "cc2_proxy_is_fB0_assignable": None,
            "source_proxy_transfer_compatible": "UNKNOWN_MISSING_TYPE",
        }
    def reaches(src,dest):
        queue=[src]
        seen=set()
        while queue and len(seen)<32:
            item=queue.pop()
            if item==dest:return True
            if item in seen:continue
            seen.add(item)
            p=profiles.get(item)
            if p is None:continue
            queue.extend(p["interfaces"])
            if p["superclass"]:queue.append(p["superclass"])
        return False
    compatible=fb["is_interface"] and reaches("LCC2;","LfB0;")
    return {
        "declared_cc2_interface_found":cc["is_interface"],
        "listener_fB0_declared_type_found":True,
        "fB0_is_interface":fb["is_interface"],
        "cc2_proxy_is_fB0_assignable":bool(compatible),
        "source_proxy_transfer_compatible":(
            "STRUCTURALLY_COMPATIBLE" if compatible
            else "PROXY_CC2_CANNOT_DISPATCH_F_B0_EVENTS"),
    }


def exact_fB0_base_methods(dex: Dex):
    """Only methods DECLARED by the exact original fB0 base class.

    Read declaration flags and immediate listener invokes; no vendor source
    code, register values, audio or arbitrary string constants are output.
    """
    out=[]
    for i in range(dex.class_count):
        base=dex.class_off+32*i
        owner=dex.type(struct.unpack_from("<I",dex.data,base)[0])
        if owner!="LfB0;":continue
        pos=struct.unpack_from("<I",dex.data,base+24)[0]
        if not pos:raise DexError("120_F_B0_ABSTRACT_METHODS_UNAVAILABLE")
        static,pos=uleb(dex.data,pos)
        instance,pos=uleb(dex.data,pos)
        direct,pos=uleb(dex.data,pos)
        virtual,pos=uleb(dex.data,pos)
        if max(static,instance,direct,virtual)>128:
            raise DexError("120_F_B0_METHOD_BOUND")
        for _ in range(static+instance):
            _,pos=uleb(dex.data,pos)
            _,pos=uleb(dex.data,pos)
        for count in (direct,virtual):
            mid=0
            for _ in range(count):
                step,pos=uleb(dex.data,pos)
                mid+=step
                flags,pos=uleb(dex.data,pos)
                off,pos=uleb(dex.data,pos)
                if mid>=dex.method_count:
                    raise DexError("120_F_B0_METHOD_INDEX")
                m_owner,name,args,returns=exact_method_prototype(dex,mid)
                if m_owner!="LfB0;":
                    raise DexError("120_F_B0_METHOD_OWNER")
                listener_calls=[]
                dataspec_field_writes=0
                boolean_field_writes=0
                if off:
                    if off+16>len(dex.data):
                        raise DexError("120_F_B0_CODE_HEADER")
                    n=struct.unpack_from("<I",dex.data,off+12)[0]
                    if n>100000 or off+16+n*2>len(dex.data):
                        raise DexError("120_F_B0_CODE_BOUND")
                    instructions=dex.data[off+16:off+16+n*2]
                    try:
                        decoded=decode_instructions(instructions)
                    except FlowDecodeError:
                        raise DexError("120_F_B0_CODE_UNDECODABLE") from None
                    field_count,field_offset=struct.unpack_from(
                        "<II",dex.data,80)
                    if field_count>100000 or field_offset+8*field_count>len(dex.data):
                        raise DexError("120_F_B0_FIELD_TABLE_INVALID")
                    for pc,op,_ in decoded:
                        if 0x59<=op<=0x5f:
                            field_idx=struct.unpack_from("<H",instructions,pc+2)[0]
                            if field_idx>=field_count:
                                raise DexError("120_F_B0_FIELD_INDEX")
                            field_typ=struct.unpack_from("<H",dex.data,
                                field_offset+field_idx*8+2)[0]
                            typ=dex.type(field_typ)
                            dataspec_field_writes+=int(typ=="LUC2;")
                            boolean_field_writes+=int(typ=="Z")
                        if op not in INVOKE_METHOD:continue
                        ref=struct.unpack_from("<H",instructions,pc+2)[0]
                        if ref>=dex.method_count:
                            raise DexError("120_F_B0_INVOKE_REF")
                        target,tname,params,ret=exact_method_prototype(dex,ref)
                        if target=="LVJa;":
                            listener_calls.append(tname)
                out.append({
                    "name":name,
                    "args":list(args),
                    "returns":returns,
                    "public":bool(flags & 0x1),
                    "protected":bool(flags & 0x4),
                    "final":bool(flags & 0x10),
                    "abstract":bool(flags & 0x400),
                    "listener_methods_invoked":sorted(set(listener_calls)),
                    "dataspec_field_writes":dataspec_field_writes,
                    "boolean_field_writes":boolean_field_writes,
                })
                if len(out)>48:
                    raise DexError("120_F_B0_BASE_TOO_MANY_METHODS")
    return out


def classify_exact_contract(rows):
    factory=rows["LCC2$a;"]
    source=rows["LCC2;"]
    reader=rows["LvC2;"]
    listener=rows["LVJa;"]
    expected_factory=("for",(),"LCC2;")
    required_source={
        ("if",("LUC2;",),"J"),
        ("close",(),"V"),
        ("new",(),"Landroid/net/Uri;"),
        ("for",(),"Ljava/util/Map;"),
        ("else",("LVJa;",),"V"),
    }
    inherited_reader=("read",("[B","I","I"),"I")
    if expected_factory not in factory:
        raise DexError("120_FACTORY_CREATE_MISSING")
    if not required_source.issubset(source):
        raise DexError("120_DATASOURCE_CONTRACT_MISSING")
    if inherited_reader not in reader:
        raise DexError("120_READER_INHERITANCE_MISSING")
    if not listener:
        raise DexError("120_LISTENER_NOT_FOUND")
    # TransferListener's actual callback names/parameter types are captured
    # only for this ONE known interface. Do not assign callback semantics by
    # sorting three same-shape methods. That requires an independent callsite
    # proof before wiring Native120TransferListenerBridge.
    limited=sorted(listener,key=lambda row:(row[0],row[1],row[2]))
    if len(limited)>10:
        raise DexError("120_LISTENER_TOO_MANY_METHODS")
    return {
        "signed_2025_120_factory_contract": "EXACT_METHOD_PROTO_PRESENT",
        "signed_2025_120_datasource_contract": "EXACT_METHOD_PROTO_PRESENT",
        "signed_2025_120_inherited_read_contract": "EXACT_METHOD_PROTO_PRESENT",
        "transfer_listener_declared_methods": [
            {"name": name,"args":list(params),"returns":returns}
            for name,params,returns in limited
        ],
        "callback_role_order_proven": False,
        "runtime_selected_source_or_decoder_proven": False,
        "source_or_vendor_bytecode_published": False,
    }


def audit_xapk(path: Path):
    if (path.is_symlink() or not path.is_file()
            or path.stat().st_size != EXPECTED_LEN):
        raise DexError("120_XAPK_LENGTH_INVALID")
    with path.open("rb") as stream:
        if hashlib.file_digest(stream,"sha256").hexdigest()!=EXPECTED_SHA:
            raise DexError("120_XAPK_SHA_INVALID")
    with tempfile.TemporaryDirectory(prefix="celikom-a1-120-abi-") as directory:
        signed_splits=unbundle_candidate(path,Path(directory))
        signed=verify_split_set(signed_splits)
        if signed["verified_issuer_signed_splits"]!=16:
            raise DexError("120_ISSUER_SPLIT_COUNT_INVALID")
        maps=[]
        profiles={}
        base_methods=[]
        dex_count=0
        for split in signed_splits:
            with zipfile.ZipFile(split) as apk:
                for name in apk.namelist():
                    if not re.fullmatch(r"classes(?:[2-9][0-9]*)?\.dex",name):
                        continue
                    entry=apk.getinfo(name)
                    if entry.file_size<=0 or entry.file_size>MAX_DEX_BYTES:
                        raise DexError("120_DEX_SIZE_INVALID")
                    data=apk.read(entry)
                    dex_count+=1
                    if dex_count>16:
                        raise DexError("120_DEX_COUNT_INVALID")
                    dex=Dex(data)
                    maps.append(target_method_signatures(dex))
                    base_methods.extend(exact_fB0_base_methods(dex))
                    for owner,profile in exact_interface_profiles(dex).items():
                        if owner in profiles and profiles[owner]!=profile:
                            raise DexError("120_CONFLICTING_CLASS_PROFILES")
                        profiles[owner]=profile
        if dex_count!=6:
            raise DexError("120_ISSUER_DEX_COUNT_INVALID")
        return {
            "verified_publisher_2025_splits": signed["verified_issuer_signed_splits"],
            "issuer_dex_count":dex_count,
            "original_modified":False,
            **classify_exact_contract(combine_signature_maps(maps)),
            **classify_source_assignability(profiles),
            "publisher_fB0_base_methods":sorted(base_methods,key=lambda item:(
                item["name"],item["args"],item["returns"])),
            "fB0_class_backed_source_implemented":False
        }


def main():
    parser=argparse.ArgumentParser()
    parser.add_argument("--xapk",required=True,type=Path)
    result=audit_xapk(parser.parse_args().xapk)
    print(json.dumps(result,sort_keys=True,ensure_ascii=True))


if __name__=="__main__":
    main()
