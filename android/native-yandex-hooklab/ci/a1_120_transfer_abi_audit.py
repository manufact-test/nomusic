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

from a1_private_push_dex_method import Dex, DexError, EXPECTED_LEN, EXPECTED_SHA
from uptodown_2025_gpr_ephemeral_verify import unbundle_candidate, verify_split_set

TARGETS = frozenset({
    "LCC2;", "LCC2$a;", "LvC2;", "LVJa;", "LUC2;"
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
                    maps.append(target_method_signatures(Dex(data)))
        if dex_count!=6:
            raise DexError("120_ISSUER_DEX_COUNT_INVALID")
        return {
            "verified_publisher_2025_splits": signed["verified_issuer_signed_splits"],
            "issuer_dex_count":dex_count,
            "original_modified":False,
            **classify_exact_contract(combine_signature_maps(maps))
        }


def main():
    parser=argparse.ArgumentParser()
    parser.add_argument("--xapk",required=True,type=Path)
    result=audit_xapk(parser.parse_args().xapk)
    print(json.dumps(result,sort_keys=True,ensure_ascii=True))


if __name__=="__main__":
    main()
