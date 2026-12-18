#!/usr/bin/env python3
"""A1-447 bounded signed-original FileInfo coroutine -> future producer evidence.

Only direct original FileInfo caller, exact HTTP transport consumer, and same
classes' methods are inspected for relevant typed edges to Track/MediaItem/source.
Same-class or type overlap is not same object, or future/open-order proof.
Pinned input stays ephemeral in signed CI; emit aggregate counts only.
"""
from __future__ import annotations

import argparse
import json
from pathlib import Path
import tempfile
import zipfile
import re

import a1_444_source_boundary_decision_audit as prev
import a1_405_signed_mediasession_source_producer_audit as media

audit = prev.audit
original = prev.original
prior = prev.prior
MAX_CONTEXT_METHODS = 512
MODEL_TYPES = {
    "TRACK": media.TRACK,
    "MEDIA_ITEM": media.ITEM,
    "SOURCE_OWNERS": tuple(sorted(original.SOURCE_OWNERS)),
    "FILEINFO_DTO": tuple(sorted(original.FILEINFO_DTOS)),
}
FIELD_OPS = frozenset(range(0x52, 0x6e))
TYPE_OPS = frozenset((0x1f, 0x20, 0x22, 0x23))


def matching_kinds(typ):
    if typ == MODEL_TYPES["TRACK"]:
        return {"TRACK"}
    if typ == MODEL_TYPES["MEDIA_ITEM"]:
        return {"MEDIA_ITEM"}
    if typ in MODEL_TYPES["SOURCE_OWNERS"]:
        return {"SOURCE"}
    if typ in MODEL_TYPES["FILEINFO_DTO"]:
        return {"FILEINFO_DTO"}
    return set()


def inspect_method(dex, method, off, source_roots):
    """Typed adjacency only. No untyped object-identity inference."""
    refs = set(matching_kinds(method[0]))
    calls = set()
    for typ in audit.parse_types(method[2]):
        refs.update(matching_kinds(typ))
    for _pc, op, words in audit.instructions(dex, off):
        if op in audit.INVOKES:
            target = dex.method(words[1])
            calls.add(target)
            refs.update(matching_kinds(target[0]))
            for typ in audit.parse_types(target[2]):
                refs.update(matching_kinds(typ))
        elif op in FIELD_OPS:
            owner, name, typ = audit.field_id(dex, words[1])
            refs.update(matching_kinds(owner))
            refs.update(matching_kinds(typ))
        elif op in TYPE_OPS:
            refs.update(matching_kinds(dex.descriptor(words[1])))
    return {
        "refs": refs,
        "calls_source_root": bool(calls & source_roots),
        "calls_fileinfo_api": any(x[0] == original.FILEINFO_API for x in calls),
        "typed_fileinfo_to_item": "FILEINFO_DTO" in refs and "MEDIA_ITEM" in refs,
        "typed_fileinfo_to_source": "FILEINFO_DTO" in refs and "SOURCE" in refs,
        "typed_fileinfo_to_track": "FILEINFO_DTO" in refs and "TRACK" in refs,
    }


def assess(caller_rows, transport_rows, owner_rows):
    """No promotion of structural affinity to future-selected proof."""
    return {
        "verdict": "A1_447_NO_SIGNED_FUTURE_ITEM_SOURCE_IDENTITY_ATTESTATION",
        "fileinfo_direct_original_caller_count": len(caller_rows),
        "fileinfo_exact_transport_consumer_count": len(transport_rows),
        "original_fileinfo_transport_owner_context_method_count": len(owner_rows),
        "fileinfo_caller_with_typed_media_item_count": sum(
            "MEDIA_ITEM" in x["refs"] for x in caller_rows.values()),
        "fileinfo_caller_with_typed_source_count": sum(
            "SOURCE" in x["refs"] for x in caller_rows.values()),
        "coroutine_consumer_with_typed_media_item_count": sum(
            "MEDIA_ITEM" in x["refs"] for x in transport_rows.values()),
        "coroutine_consumer_with_typed_source_count": sum(
            "SOURCE" in x["refs"] for x in transport_rows.values()),
        "coroutine_consumer_with_typed_track_count": sum(
            "TRACK" in x["refs"] for x in transport_rows.values()),
        "consumer_directly_calls_exact_source_root_count": sum(
            x["calls_source_root"] for x in transport_rows.values()),
        "context_methods_typed_fileinfo_and_mediaitem_count": sum(
            x["typed_fileinfo_to_item"] for x in owner_rows.values()),
        "context_methods_typed_fileinfo_and_source_count": sum(
            x["typed_fileinfo_to_source"] for x in owner_rows.values()),
        "context_methods_typed_fileinfo_and_track_count": sum(
            x["typed_fileinfo_to_track"] for x in owner_rows.values()),
        "original_future_mediaitem_identity_attested": False,
        "future_track_album_edition_proven": False,
        "same_unopened_future_source_before_first_open_proven": False,
        "original_fileinfo_prefetch_request_to_specific_future_holder_proven": False,
        "can_install_variant2_staging_or_runtime": False,
        "can_request_phone_test": False,
        "global_variant2_impossibility_proven": False,
        "original_media_runtime_or_apk_modified": False,
        "raw_signed_identifiers_exported": False,
    }


def roots_and_consumer_refs(splits):
    roots_file, roots_source = prior.prior.original_roots(splits)
    if len(roots_file) != 1 or len(roots_source) != 7:
        raise ValueError("A1_447_SIGNED_ROOT_SET_CHANGED")
    consumer_refs = set()
    for apk in splits:
        with zipfile.ZipFile(apk) as container:
            for entry in container.infolist():
                if not re.fullmatch(r"classes[0-9]*\.dex", entry.filename):
                    continue
                dex = audit.Dex(container.read(entry.filename))
                for method, flags, off in audit.method_definitions_with_flags(dex):
                    if method not in roots_file:
                        continue
                    for pc, op, words in audit.instructions(dex, off):
                        if op not in audit.INVOKES:
                            continue
                        if dex.method(words[1])[0] != original.FILEINFO_API:
                            continue
                        trace = prior.prior.trace_return_object(dex, off, pc)
                        for event in trace["result_consumer_handoffs"]:
                            if event["alias_is_http_typed_argument"]:
                                consumer_refs.add(event["callee_ref"])
    if len(consumer_refs) != 1:
        raise ValueError("A1_447_SIGNED_HTTP_CONSUMER_EXPECTED_ONE")
    return roots_file, roots_source, consumer_refs


def inspect_splits(splits):
    file_roots, source_roots, consumers = roots_and_consumer_refs(splits)
    owners = {m[0] for m in file_roots | consumers}
    caller_rows, transport_rows, owner_rows = {}, {}, {}
    for apk in splits:
        with zipfile.ZipFile(apk) as container:
            for entry in container.infolist():
                if not re.fullmatch(r"classes[0-9]*\.dex", entry.filename):
                    continue
                dex = audit.Dex(container.read(entry.filename))
                for method, flags, off in audit.method_definitions_with_flags(dex):
                    if method[0] not in owners:
                        continue
                    row = inspect_method(dex, method, off, source_roots)
                    if method in owner_rows:
                        raise ValueError("A1_447_DUPLICATE_ORIGINAL_METHOD")
                    owner_rows[method] = row
                    if len(owner_rows) > MAX_CONTEXT_METHODS:
                        raise ValueError("A1_447_SIGNED_CONTEXT_TOO_LARGE")
                    if method in file_roots:
                        caller_rows[method] = row
                    if method in consumers:
                        transport_rows[method] = row
    if set(caller_rows) != file_roots or set(transport_rows) != consumers:
        raise ValueError("A1_447_ROOT_OR_TRANSPORT_DEFINITION_NOT_FOUND")
    return assess(caller_rows, transport_rows, owner_rows)


def run(xapk: Path):
    if (original.os.getenv("GITHUB_ACTIONS") != "true" or
            original.os.getenv("GITHUB_REPOSITORY") != "manufact-test/nomusic"):
        raise RuntimeError("A1_447_SIGNED_PRIVATE_CI_ONLY")
    if (not xapk.is_file()
            or xapk.stat().st_size != original.trusted.PINNED_XAPK_BYTES
            or original.trusted.sha256_file(xapk) != original.trusted.PINNED_XAPK_SHA256):
        raise ValueError("A1_447_SIGNED_ORIGINAL_INPUT_REQUIRED")
    with tempfile.TemporaryDirectory(prefix="celikom-a1-447-future-proof-") as tmp:
        splits = audit.unbundle_candidate(xapk, Path(tmp))
        if (len(splits) != 16 or
                audit.verify_split_set(splits).get("verified_issuer_signed_splits") != 16):
            raise ValueError("A1_447_SIGNED_ORIGINAL_SPLITS_REQUIRED")
        return inspect_splits(splits)


if __name__ == "__main__":
    cli = argparse.ArgumentParser()
    cli.add_argument("--xapk", required=True, type=Path)
    opts = cli.parse_args()
    print("A1_447_ORIGINAL_FUTURE_PRODUCER=" +
          json.dumps(run(opts.xapk), sort_keys=True, separators=(",", ":")))
