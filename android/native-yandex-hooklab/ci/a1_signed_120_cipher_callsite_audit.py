#!/usr/bin/env python3
"""Read-only, fail-closed signed #120 FileInfo -> SecretKey -> Cipher callsite census.

Counts only method/field reference categories and bounded intra-DEX call-graph
reachability. Does not export vendor symbols, field/method names, URLs,
credentials, keys, raw bytecode, fingerprints or publisher file contents.
An edge in static DEX is NEVER proof of same-track runtime identity.
"""
from __future__ import annotations

import argparse
from collections import Counter
import hashlib
import json
import os
from pathlib import Path
import re
import struct
import tempfile
import zipfile

from a1_private_push_dex_method import Dex, EXPECTED_LEN, EXPECTED_SHA
from a1_private_dex_flow import decode_instructions, FlowDecodeError, INVOKE_METHOD, FIELD_OPS
from uptodown_2025_gpr_ephemeral_verify import unbundle_candidate, verify_split_set

FILEINFO_PREFIX = "Lcom/yandex/music/shared/player/content/remote/fileinfo/"
MAX_DEX = 32
MAX_CODE_BODIES = 300000
MAX_REFS_PER_BODY = 8192
MAX_SOURCE_BODY = 200000


def classify_code(code, lookup_method, lookup_field_owner):
    """Return finite categories and method-id edges; never source identifiers."""
    instructions = decode_instructions(code)
    roles = set()
    edges = set()
    checked = 0
    for pc, op, _size in instructions:
        checked += 1
        if checked > MAX_SOURCE_BODY:
            raise FlowDecodeError("SOURCE_BODY_TOO_LARGE")
        if op in INVOKE_METHOD:
            # Standard method-id instructions, including invoke-polymorphic.
            if op in (0xFA, 0xFB):
                roles.add("POLYMORPHIC_CALL_UNRESOLVED")
                continue
            idx = struct.unpack_from("<H", code, pc + 2)[0]
            owner, name = lookup_method(idx)
            if len(edges) < MAX_REFS_PER_BODY:
                edges.add(idx)
            if owner == "Ljavax/crypto/Cipher;" and name == "init":
                roles.add("CIPHER_INIT")
            if owner == "Ljavax/crypto/Cipher;" and name in ("update", "doFinal"):
                roles.add("CIPHER_TRANSFORM")
            if owner == "Ljavax/crypto/spec/SecretKeySpec;" and name == "<init>":
                roles.add("SECRET_KEY_CTOR")
            if owner == "Ljava/lang/String;" and name == "getBytes":
                roles.add("STRING_TO_BYTES")
            if owner == "Landroid/media/MediaCodec;" and name == "queueInputBuffer":
                roles.add("CODEC_INPUT")
            if owner == "Landroid/media/AudioTrack;" and name in ("play", "write"):
                roles.add("AUDIO_OUTPUT")
            if owner.startswith(FILEINFO_PREFIX):
                roles.add("FILEINFO_METHOD")
        elif op in FIELD_OPS:
            field_idx = struct.unpack_from("<H", code, pc + 2)[0]
            if lookup_field_owner(field_idx).startswith(FILEINFO_PREFIX):
                roles.add("FILEINFO_FIELD")
    return roles, edges


def finite_graph_counts(body_records):
    """Bounded same-DEX potential calls, no virtual dispatch/cross-DEX proof."""
    source = {
        index for index, data in body_records.items()
        if "FILEINFO_FIELD" in data[0] or "FILEINFO_METHOD" in data[0]
    }
    cipher = {
        index for index, data in body_records.items()
        if "CIPHER_INIT" in data[0]
    }
    key = {
        index for index, data in body_records.items()
        if "SECRET_KEY_CTOR" in data[0]
    }
    co_occurrence = {
        "FILEINFO_AND_KEY_SAME_BODY": len(source & key),
        "FILEINFO_AND_CIPHER_SAME_BODY": len(source & cipher),
        "KEY_AND_CIPHER_SAME_BODY": len(key & cipher),
    }
    for role, targets in (("KEY", key), ("CIPHER", cipher)):
        reachable = set(targets)
        for hops in range(1, 4):
            prev = set(reachable)
            for caller, (_roles, invoked) in body_records.items():
                if invoked & prev:
                    reachable.add(caller)
            co_occurrence[f"FILEINFO_TO_{role}_WITHIN_{hops}_INTRADEX_HOPS"] = len(source & reachable)
    return co_occurrence


def _field_owner_resolver(dex):
    field_count, field_off = struct.unpack_from("<II", dex.data, 80)
    if field_count > 500000 or field_off + field_count * 8 > len(dex.data):
        raise ValueError("FIELD_IDS_BOUND")
    cache = {}
    def resolve(index):
        if index < 0 or index >= field_count:
            raise ValueError("FIELD_REF_BOUND")
        if index not in cache:
            owner_type = struct.unpack_from("<H", dex.data, field_off + index * 8)[0]
            cache[index] = dex.type(owner_type)
        return cache[index]
    return resolve


def _scan_dex(raw):
    dex = Dex(raw)
    lookup_field = _field_owner_resolver(dex)
    records = {}
    total = 0
    undecoded = 0
    role_counts = Counter()
    for mid, code in dex.code_methods():
        total += 1
        if total > MAX_CODE_BODIES:
            raise ValueError("DEX_CODE_BODY_LIMIT")
        try:
            roles, edges = classify_code(code, dex.method, lookup_field)
        except (FlowDecodeError, ValueError, IndexError, struct.error):
            undecoded += 1
            continue
        if roles:
            for role in roles:
                role_counts[role] += 1
        # Keep only candidate graph records. Cipher/Key/DTO references are
        # sparse, but every caller is needed for bounded reverse reachability.
        records[mid] = (roles, edges)
    return {
        "code_bodies": total,
        "undecoded_code_bodies": undecoded,
        "role_counts": role_counts,
        "graph_counts": finite_graph_counts(records),
    }


def scan_signed_xapk(path):
    if (os.getenv("GITHUB_ACTIONS") != "true" or
        os.getenv("GITHUB_REPOSITORY") != "manufact-test/nomusic" or
        os.getenv("GITHUB_REF_NAME") !=
        "experiment/android-a1-metrica-init-state-observer-arm13-20261112"):
        raise ValueError("TRUSTED_CI_BRANCH_REQUIRED")
    if not path.is_file() or path.is_symlink() or path.stat().st_size != EXPECTED_LEN:
        raise ValueError("XAPK_IDENTITY_MISMATCH")
    h = hashlib.sha256()
    with path.open("rb") as fp:
        for buf in iter(lambda: fp.read(1024*1024), b""):
            h.update(buf)
    if h.hexdigest() != EXPECTED_SHA:
        raise ValueError("XAPK_SIGNATURE_IDENTITY_MISMATCH")
    with tempfile.TemporaryDirectory(prefix="celikom-a1-cipher-static-") as tmp:
        splits = unbundle_candidate(path, Path(tmp))
        if len(splits) != 16:
            raise ValueError("SIGNED_SPLIT_COUNT_INVALID")
        attest = verify_split_set(splits)
        if attest.get("verified_issuer_signed_splits") != 16 or (
            attest.get("all_apks_cryptographically_signed") is not True):
            raise ValueError("SIGNED_ISSUER_VERIFICATION_FAILED")
        total_dex = 0
        total_bodies = 0
        total_undecoded = 0
        roles = Counter()
        graphs = Counter()
        for split in splits:
            with zipfile.ZipFile(split) as archive:
                if archive.testzip() is not None:
                    raise ValueError("SIGNED_SPLIT_ZIP_CRC")
                for member in archive.infolist():
                    if not re.fullmatch(r"classes[0-9]*\.dex", member.filename):
                        continue
                    if member.file_size > 120 * 1024 * 1024 or member.file_size < 100:
                        raise ValueError("DEX_SIZE_BOUND")
                    total_dex += 1
                    if total_dex > MAX_DEX:
                        raise ValueError("DEX_COUNT_BOUND")
                    result = _scan_dex(archive.read(member))
                    total_bodies += result["code_bodies"]
                    total_undecoded += result["undecoded_code_bodies"]
                    roles.update(result["role_counts"])
                    graphs.update(result["graph_counts"])
    if total_dex == 0:
        raise ValueError("DEX_MISSING")
    return {
        "event": "A1_SIGNED_120_FILEINFO_CIPHER_TOPOLOGY",
        "verdict": "STATIC_CANDIDATES_ONLY_NOT_OBJECT_LINEAGE_PROOF",
        "signed_splits_verified": 16,
        "dex_count": total_dex,
        "code_bodies": total_bodies,
        "undecoded_code_bodies": total_undecoded,
        "code_bodies_with_roles": dict(sorted(roles.items())),
        "fileinfo_to_key_cipher_bounded_same_dex_graph": dict(sorted(graphs.items())),
        "cross_dex_calls_resolved": False,
        "runtime_same_track_dto_cipher_join_proven": False,
        "source_or_vendor_bytecode_exported": False,
        "owner_audio_modified": False,
    }


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--xapk", type=Path, required=True)
    args = parser.parse_args()
    try:
        report = scan_signed_xapk(args.xapk)
    except Exception as exc:
        # Keep traceback, raw file path and proprietary descriptors private.
        report = {
            "event": "A1_SIGNED_120_FILEINFO_CIPHER_TOPOLOGY",
            "verdict": "STATIC_AUDIT_INCOMPLETE",
            "reason_class": type(exc).__name__,
            "runtime_same_track_dto_cipher_join_proven": False,
        }
        print(json.dumps(report, sort_keys=True))
        return 2
    print(json.dumps(report, sort_keys=True))
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
