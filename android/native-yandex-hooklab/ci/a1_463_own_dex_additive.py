"""A1-463 — add one OWN DEX to a temporary outer clone; never publisher XAPK.

No product build integration yet. Caller must zipalign and re-sign resulting
clone with its existing owner certificate; ZIP structural proof != runtime proof.
"""
from __future__ import annotations
from hashlib import sha256
from copy import copy
from pathlib import Path
from zipfile import ZipFile, ZipInfo, ZIP_STORED
import re

OWN_LIMIT = 256_000
DEX = re.compile(r"^classes(?:(\d+))?\.dex$")


class UnsafeOwnedDex(ValueError):
    pass


def append_owned_dex(outer_apk: Path, own_dex: bytes, dst_apk: Path,
                     *, expected_sha256: str) -> str:
    if outer_apk.resolve() == dst_apk.resolve() or not outer_apk.is_file():
        raise UnsafeOwnedDex("READONLY_SOURCE_REQUIRED")
    if not isinstance(own_dex, bytes) or len(own_dex) < 112 or len(own_dex) > OWN_LIMIT:
        raise UnsafeOwnedDex("OWN_DEX_SIZE_INVALID")
    if not re.fullmatch(r"[0-9a-f]{64}", expected_sha256) or sha256(own_dex).hexdigest() != expected_sha256:
        raise UnsafeOwnedDex("OWN_DEX_HASH_MISMATCH")
    if own_dex[:4] != b"dex\n" or own_dex[7:8] != b"\x00":
        raise UnsafeOwnedDex("OWN_DEX_MAGIC_INVALID")
    with ZipFile(outer_apk) as src:
        if src.testzip() is not None:
            raise UnsafeOwnedDex("SOURCE_ZIP_BAD_CRC")
        entries = src.infolist()
        names = [entry.filename for entry in entries]
        if len(set(names)) != len(names) or any(
                n.startswith("/") or ".." in n.split("/") for n in names):
            raise UnsafeOwnedDex("SOURCE_ZIP_UNSAFE_ENTRIES")
        indices = []
        for name in names:
            match = DEX.fullmatch(name)
            if match:
                indices.append(int(match.group(1) or 1))
        if not indices or 1 not in indices or len(set(indices)) != len(indices):
            raise UnsafeOwnedDex("HOST_DEX_INVENTORY_INVALID")
        next_index = max(indices) + 1
        if next_index > 48:
            raise UnsafeOwnedDex("HOST_DEX_SLOT_UNAVAILABLE")
        dex_name = f"classes{next_index}.dex"
        if dex_name in names:
            raise UnsafeOwnedDex("OWN_DEX_COLLISION")
        with ZipFile(dst_apk, "w") as out:
            for info in entries:
                # zipfile.writestr mutates ZipInfo.header_offset in place.
                # Passing the original src ZipInfo corrupts src's live index,
                # making postwrite source parity checks raise BadZipFile on
                # real 72MB signed GOLDEN-derived archives.
                out.writestr(copy(info), src.read(info.filename))
            new_info = ZipInfo(dex_name)
            new_info.compress_type = ZIP_STORED
            out.writestr(new_info, own_dex)
        with ZipFile(dst_apk) as out:
            if out.testzip() is not None or len(out.namelist()) != len(names) + 1:
                raise UnsafeOwnedDex("RESULT_ZIP_INVALID")
            if out.read(dex_name) != own_dex:
                raise UnsafeOwnedDex("OWN_DEX_CHANGED")
            for info in entries:
                if out.read(info.filename) != src.read(info.filename):
                    raise UnsafeOwnedDex("HOST_OR_VENDOR_PAYLOAD_CHANGED")
        return dex_name
