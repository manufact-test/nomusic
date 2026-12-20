#!/usr/bin/env python3
"""Rewrite only verified Java-keyword method aliases in CELIKOM's OWN class.

The signed #120 host has CC2.if / CC2.new / CC2.for. Java source cannot
declare keyword-named methods, so this explicitly restores those three
own class method names post-javac and BEFORE D8. Never processes third-party
classes, signed APKs, DEX, or the compileOnly publisher-shaped test stubs.
"""
from pathlib import Path
import struct
import sys

ALIASES = {b"iF": b"if", b"nEw": b"new", b"fOr": b"for"}
TARGET = "CelikomLocalFB0DataSource120.class"


def patch_own_classfile(root: Path) -> None:
    target = root / TARGET
    if not target.is_file() or target.is_symlink():
        raise ValueError("NATIVE120_OWN_CLASSFILE_MISSING")
    data = bytearray(target.read_bytes())
    if data[:4] != bytes.fromhex("cafebabe"):
        raise ValueError("NATIVE120_OWN_CLASSFILE_INVALID")
    count = struct.unpack_from(">H", data, 8)[0]
    offset = 10
    index = 1
    found = {key: 0 for key in ALIASES}
    verified = {value: 0 for value in ALIASES.values()}
    while index < count:
        tag = data[offset]
        offset += 1
        if tag == 1:
            length = struct.unpack_from(">H", data, offset)[0]
            offset += 2
            value = bytes(data[offset:offset + length])
            if value in ALIASES:
                alias = ALIASES[value]
                if len(alias) != length:
                    raise ValueError("NATIVE120_OWN_ABI_ALIAS_LENGTH")
                data[offset:offset + length] = alias
                found[value] += 1
            if value in verified:
                verified[value] += 1
            offset += length
        elif tag in (3, 4, 9, 10, 11, 12, 17, 18):
            offset += 4
        elif tag in (5, 6):
            offset += 8
            index += 1
        elif tag in (7, 8, 16, 19, 20):
            offset += 2
        elif tag == 15:
            offset += 3
        else:
            raise ValueError("NATIVE120_OWN_CLASSFILE_UNSUPPORTED_CP_TAG")
        if offset > len(data):
            raise ValueError("NATIVE120_OWN_CLASSFILE_CP_TRUNCATED")
        index += 1
    # The native #120 CI builds the same module several times after generating
    # private witness targets. Incremental javac may leave a previously patched
    # own class untouched while recompiling a different source. In that case,
    # accept ONLY a fully rewritten own class and never patch it twice.
    if all(n == 0 for n in found.values()):
        if not all(n >= 1 for n in verified.values()):
            raise ValueError("NATIVE120_OWN_ABI_METHODS_UNAVAILABLE")
        print("NATIVE120_OWN_F_B0_ABI_ALREADY_RESTORED_NO_PUBLISHER_PATCH")
        return
    if any(n != 1 for n in found.values()):
        raise ValueError("NATIVE120_OWN_ABI_ALIAS_DECLARATION_MISSING_OR_DUPLICATED")
    target.write_bytes(data)
    print("NATIVE120_OWN_F_B0_ABI_ALIASES_RESTORED_ONLY_NO_PUBLISHER_PATCH")


if __name__ == "__main__":
    if len(sys.argv) != 2:
        raise SystemExit("USAGE: a1_own_mode0_classfile_abi.py OWN_JAVAC_DIRECTORY")
    patch_own_classfile(Path(sys.argv[1]))
