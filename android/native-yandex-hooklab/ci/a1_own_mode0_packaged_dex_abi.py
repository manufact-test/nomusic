#!/usr/bin/env python3
"""Verify *our own* #120 source ABI in assembled module DEX, before host install.

This operates on the CELIKOM-owned observer app-debug.apk only: never on a
publisher APK, original signatures, DRM, host patch, user data or media.
The javac classfile aliases must survive D8 as verified DEX method IDs.
"""
from __future__ import annotations

import re
import struct
import sys
import zipfile
from pathlib import Path

OWN = {
    "LCelikomLocalFB0DataSource120;",
    "LCelikomOriginalFB0Factory120;",
    "LCelikomMode0SourceFirstChild120;",
}
FORBIDDEN_PUBLISHER_DEFINITIONS = {
    "LfB0;", "LCC2;", "LCC2$a;", "LUC2;", "LVJa;",
}
EXPECTED_METHODS = {
    ("if", "(LUC2;)J"),
    ("read", "([BII)I"),
    ("close", "()V"),
    ("new", "()Landroid/net/Uri;"),
    ("for", "()Ljava/util/Map;"),
}
FORBIDDEN_ALIASES = {"iF", "nEw", "fOr"}


def _u16(data: bytes, off: int) -> int:
    if off < 0 or off + 2 > len(data):
        raise ValueError("NATIVE120_DEX_TRUNCATED")
    return struct.unpack_from("<H", data, off)[0]


def _u32(data: bytes, off: int) -> int:
    if off < 0 or off + 4 > len(data):
        raise ValueError("NATIVE120_DEX_TRUNCATED")
    return struct.unpack_from("<I", data, off)[0]


def _uleb(data: bytes, off: int) -> int:
    for count in range(5):
        if off >= len(data):
            raise ValueError("NATIVE120_DEX_STRING_TRUNCATED")
        val = data[off]
        off += 1
        if not (val & 0x80):
            return off
    raise ValueError("NATIVE120_DEX_ULEB_TOO_LONG")


def inspect_dex(data: bytes):
    if (len(data) < 112 or data[:4] != b"dex\\n"
            or data[7] != 0 or _u32(data, 0x24) != 112
            or _u32(data, 0x20) != len(data)):
        raise ValueError("NATIVE120_DEX_HEADER_INVALID")
    strings_n, strings_off = _u32(data, 0x38), _u32(data, 0x3C)
    types_n, types_off = _u32(data, 0x40), _u32(data, 0x44)
    protos_n, protos_off = _u32(data, 0x48), _u32(data, 0x4C)
    methods_n, methods_off = _u32(data, 0x58), _u32(data, 0x5C)
    defs_n, defs_off = _u32(data, 0x60), _u32(data, 0x64)
    tables = [(strings_n,strings_off,4),(types_n,types_off,4),
              (protos_n,protos_off,12),(methods_n,methods_off,8),
              (defs_n,defs_off,32)]
    if any(n > 300000 or (n and (o < 112 or o+n*w > len(data)))
           for n,o,w in tables):
        raise ValueError("NATIVE120_DEX_TABLE_INVALID")

    string_ids = [_u32(data, strings_off+i*4) for i in range(strings_n)]
    strings = []
    for off in string_ids:
        pos = _uleb(data,off)
        end = data.find(b"\\0",pos,pos+4096)
        if end < 0:
            raise ValueError("NATIVE120_DEX_STRING_INVALID")
        # Expected method and type symbols use ASCII; accept other MUTF8
        # strings as uninterpreted bytes, never export them.
        strings.append(data[pos:end].decode("utf-8",errors="replace"))
    types = []
    for i in range(types_n):
        index=_u32(data,types_off+i*4)
        if index>=strings_n:
            raise ValueError("NATIVE120_DEX_TYPE_INDEX")
        types.append(strings[index])
    def proto(index):
        if index>=protos_n:
            raise ValueError("NATIVE120_DEX_PROTO_INDEX")
        off=protos_off+index*12
        return_idx,param_off=_u32(data,off+4),_u32(data,off+8)
        if return_idx>=types_n:
            raise ValueError("NATIVE120_DEX_RETURN_INDEX")
        params=[]
        if param_off:
            size=_u32(data,param_off)
            if size>255 or param_off+4+size*2>len(data):
                raise ValueError("NATIVE120_DEX_PARAM_LIST")
            for j in range(size):
                type_idx=_u16(data,param_off+4+j*2)
                if type_idx>=types_n:
                    raise ValueError("NATIVE120_DEX_PARAM_INDEX")
                params.append(types[type_idx])
        return "("+"".join(params)+")"+types[return_idx]
    definitions=set()
    for i in range(defs_n):
        class_idx=_u32(data,defs_off+i*32)
        if class_idx>=types_n:
            raise ValueError("NATIVE120_DEX_CLASS_INDEX")
        name=types[class_idx]
        if name in definitions:
            raise ValueError("NATIVE120_DEX_DUPLICATE_OWN_CLASS")
        definitions.add(name)
    found=set()
    aliases=set()
    for i in range(methods_n):
        off=methods_off+i*8
        class_idx,proto_idx,name_idx=struct.unpack_from("<HHI",data,off)
        if class_idx>=types_n or name_idx>=strings_n:
            raise ValueError("NATIVE120_DEX_METHOD_INDEX")
        if types[class_idx]!="LCelikomLocalFB0DataSource120;":
            continue
        name=strings[name_idx]
        if name in FORBIDDEN_ALIASES:
            aliases.add(name)
        if name in {method for method,_ in EXPECTED_METHODS}:
            found.add((name,proto(proto_idx)))
    return definitions,found,aliases


def verify_packaged_apk(path: Path) -> None:
    if not path.is_file() or path.is_symlink():
        raise ValueError("NATIVE120_OWN_MODULE_APK_MISSING")
    found_defs=set()
    actual=set()
    aliases=set()
    with zipfile.ZipFile(path) as apk:
        dexes=[i for i in apk.infolist()
               if re.fullmatch(r"classes(?:[1-9][0-9]*)?\\.dex",i.filename)]
        if not dexes or len(dexes)>32:
            raise ValueError("NATIVE120_OWN_MODULE_DEX_COUNT")
        for member in dexes:
            if member.file_size>64*1024*1024:
                raise ValueError("NATIVE120_OWN_MODULE_DEX_TOO_LARGE")
            definitions,methods,bad=inspect_dex(apk.read(member))
            if found_defs & definitions & OWN:
                raise ValueError("NATIVE120_DUPLICATE_OWN_CLASS_ACROSS_DEX")
            found_defs.update(definitions)
            actual.update(methods)
            aliases.update(bad)
    if not OWN.issubset(found_defs):
        raise ValueError("NATIVE120_OWN_MODE0_CLASSES_NOT_PACKAGED")
    if found_defs & FORBIDDEN_PUBLISHER_DEFINITIONS:
        raise ValueError("NATIVE120_COMPILEONLY_PUBLISHER_LEAKED")
    if aliases:
        raise ValueError("NATIVE120_OWN_JAVAC_ALIAS_LEAKED_TO_DEX")
    if actual != EXPECTED_METHODS:
        raise ValueError("NATIVE120_OWN_MODE0_DEX_METHOD_ABI_MISMATCH")
    print("NATIVE120_OWN_F_B0_PACKAGED_DEX_METHOD_ABI_PASS_NO_PUBLISHER_PATCH")


if __name__ == "__main__":
    if len(sys.argv)!=2:
        raise SystemExit("USAGE: a1_own_mode0_packaged_dex_abi.py OWN_MODULE_APK")
    verify_packaged_apk(Path(sys.argv[1]))
