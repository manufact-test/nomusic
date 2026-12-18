#!/usr/bin/env python3
"""A1-444: one bounded decision audit across signed FileInfo DTO and source roots.

The audit seeks evidence of FileInfo response *value* and original future source
selection, not a cosmetic callgraph match. It only emits aggregate categories;
the vendor-signed split input is transient. No Android runtime is modified.
"""
from __future__ import annotations

import argparse
import json
from pathlib import Path
import re
import tempfile
import zipfile

import a1_442_coroutine_field_handoff_audit as prior

previous = prior.prior
original = prior.prev
audit = prior.audit
DTO = frozenset(original.FILEINFO_DTOS)
FIELD_OPS = frozenset(range(0x52, 0x6e))
OBJECT_FIELD_READS = frozenset((0x54, 0x62))
OBJECT_FIELD_WRITES = frozenset((0x5b, 0x69))
TYPE_OPS = frozenset((0x1f, 0x20, 0x22, 0x23))
MAX_TYPED_METHODS = 8192
MAX_SOURCE_ROOTS = 7
MAX_HTTP_CONSUMERS = 8


def member_mentions_dto(method):
    return method[0] in DTO or any(t in method[2] for t in DTO)


def method_evidence(dex, method, off, source_roots=()):
    """Limit inspection to types in signatures and actual instruction operands."""
    calls = set()
    dto_fields = set()
    object_reads, object_writes = set(), set()
    dto_type_ops = 0
    retrofit_callback_calls = 0
    retrofit_call_receivers = 0
    suspend_calls = 0
    for _pc, op, words in audit.instructions(dex, off):
        if op in audit.INVOKES:
            target = dex.method(words[1])
            calls.add(target)
            if target[0] == "Lretrofit2/Call;":
                retrofit_call_receivers += 1
            if "Lretrofit2/Callback;" in target[2]:
                retrofit_callback_calls += 1
            if "Lkotlin/coroutines/Continuation;" in target[2]:
                suspend_calls += 1
        elif op in TYPE_OPS:
            if dex.descriptor(words[1]) in DTO:
                dto_type_ops += 1
        elif op in FIELD_OPS:
            field = audit.field_id(dex, words[1])
            if field[2] in DTO:
                dto_fields.add(field)
            if op in OBJECT_FIELD_READS:
                object_reads.add(field)
            if op in OBJECT_FIELD_WRITES:
                object_writes.add(field)
    typed = (member_mentions_dto(method)
             or bool(dto_fields) or dto_type_ops > 0
             or any(member_mentions_dto(x) for x in calls))
    return {
        "typed_dto": typed,
        "has_dto_signature": member_mentions_dto(method),
        "has_dto_field": bool(dto_fields),
        "has_dto_type_opcode": dto_type_ops > 0,
        "object_reads": object_reads, "object_writes": object_writes,
        "callee_set": calls,
        "calls_source_root": bool(calls.intersection(source_roots)),
        "calls_source_owner": any(x[0] in {r[0] for r in source_roots}
                                  for x in calls),
        "retrofit_callback_calls": retrofit_callback_calls,
        "retrofit_call_receiver_count": retrofit_call_receivers,
        "suspend_calls": suspend_calls,
    }


def assess(dto_methods, source_methods, consumer_methods, source_roots):
    overlap = set(dto_methods).intersection(source_roots)
    dto_to_source = {
        m for m, info in dto_methods.items() if info["calls_source_root"]}
    source_to_dto = {
        m for m, info in source_methods.items()
        if info["callee_set"].intersection(dto_methods)}
    source_with_dto = {
        m for m, info in source_methods.items() if info["typed_dto"]}
    consumer_to_source = {
        m for m, info in consumer_methods.items() if info["calls_source_root"]}
    dto_writes = set().union(*(row.get("object_writes", set())
                              for row in dto_methods.values())) if dto_methods else set()
    source_reads = set().union(*(row.get("object_reads", set())
                                for row in source_methods.values())) if source_methods else set()
    return {
        "verdict": "A1_444_ORIGINAL_ASYNC_TO_SELECTED_FUTURE_SOURCE_NOT_ATTESTED",
        "dto_writer_to_source_reader_same_field_count": len(dto_writes & source_reads),
        "same_field_is_same_live_object_proven": False,
        "dto_typed_method_count": len(dto_methods),
        "dto_type_signature_method_count": sum(
            bool(x["has_dto_signature"]) for x in dto_methods.values()),
        "dto_type_field_method_count": sum(
            bool(x["has_dto_field"]) for x in dto_methods.values()),
        "dto_type_instruction_method_count": sum(
            bool(x["has_dto_type_opcode"]) for x in dto_methods.values()),
        "signed_original_source_root_count": len(source_roots),
        "dto_and_source_direct_same_method_count": len(overlap),
        "dto_method_directly_calls_exact_source_root_count": len(dto_to_source),
        "source_root_directly_calls_typed_dto_method_count": len(source_to_dto),
        "source_roots_with_explicit_dto_type_count": len(source_with_dto),
        "http_consumer_directly_calls_exact_source_root_count": len(consumer_to_source),
        "exact_signed_fileinfo_response_value_to_source_proven": False,
        "same_future_track_album_edition_proven": False,
        "same_unopened_period_before_first_open_proven": False,
        "current_player_untouched_proven": False,
        "future_only_source_choice_gate_proven": False,
        "may_modify_audio_runtime": False,
        "private_member_identifiers_exported": False,
        "original_audio_or_publisher_modified": False,
    }


def static_issuer_gate_scope():
    """Report exact module source-level readiness; not a dynamic host proof."""
    root = Path(__file__).resolve().parents[1]
    module = root / "exit-callsite-witness-module" / "app" / "src" / "main" / "java" / "pro" / "celikom" / "a1exitwitness"
    source = (module / "NativeEarlySourceLifecycleBridge.java").read_text(
        encoding="utf-8")
    child = (module / "Native120LiveChildFactory120.java").read_text(
        encoding="utf-8")
    java_sources = sorted(module.glob("*.java"))
    if not java_sources or len(java_sources) > 160:
        raise ValueError("A1_444_JAVA_MODULE_SCOPE_UNEXPECTED")
    body = "\n".join(p.read_text(encoding="utf-8") for p in java_sources)
    issuer_calls = body.count("onCertifiedOriginalSourceWithDuration(")
    cert_mint = source.count("certifiedPublisherSource=new CertifiedPublisherSource(")
    if issuer_calls < 1 or cert_mint != 1:
        raise ValueError("A1_444_ISSUER_GATE_SOURCE_CONTRACT_CHANGED")
    return {
        "module_issuer_certification_method_occurrences": issuer_calls,
        "module_issuer_certification_direct_caller_found": issuer_calls > 1,
        "module_publisher_certification_single_mint_point": True,
        "live_child_uses_strict_certified_current_queue":
            "certifiedCurrentQueueAtFirstOpen(" in child,
        "no_production_issuer_certification_caller_observed":
            issuer_calls == 1,
        "no_future_only_issuer_gate_proven": True,
    }


def inspect_splits(splits):
    roots_file, roots_source = previous.original_roots(splits)
    if len(roots_file) != 1 or len(roots_source) != MAX_SOURCE_ROOTS:
        raise ValueError("A1_444_SIGNED_ROOT_SET_CHANGED")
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
                        callee = dex.method(words[1])
                        if callee[0] != original.FILEINFO_API:
                            continue
                        trace = prior.trace_return_object(dex, off, pc)
                        for site in trace["result_consumer_handoffs"]:
                            if site["alias_is_http_typed_argument"]:
                                consumer_refs.add(site["callee_ref"])
    if not consumer_refs or len(consumer_refs) > MAX_HTTP_CONSUMERS:
        raise ValueError("A1_444_ORIGINAL_CONSUMER_SET_INCOMPLETE")
    typed, source, consumers = {}, {}, {}
    total = 0
    for apk in splits:
        with zipfile.ZipFile(apk) as container:
            for entry in container.infolist():
                if not re.fullmatch(r"classes[0-9]*\.dex", entry.filename):
                    continue
                dex = audit.Dex(container.read(entry.filename))
                for method, flags, off in audit.method_definitions_with_flags(dex):
                    total += 1
                    if total > original.MAX_DALVIK_METHODS:
                        raise ValueError("A1_444_SIGNED_METHOD_CENSUS_LIMIT")
                    info = method_evidence(dex, method, off, roots_source)
                    if info["typed_dto"]:
                        typed[method] = info
                        if len(typed) > MAX_TYPED_METHODS:
                            raise ValueError("A1_444_DTO_METHOD_FRONTIER_LIMIT")
                    if method in roots_source:
                        source[method] = info
                    if method in consumer_refs:
                        consumers[method] = info
    if set(source) != roots_source or set(consumers) != consumer_refs:
        raise ValueError("A1_444_SIGNED_SOURCE_OR_CONSUMER_DEFINITION_MISSING")
    report = assess(typed, source, consumers, roots_source)
    report.update(static_issuer_gate_scope())
    report.update({
        "signed_original_http_consumer_count": len(consumers),
        "signed_original_http_consumer_callback_calls": sum(
            x["retrofit_callback_calls"] for x in consumers.values()),
        "signed_original_http_consumer_retrofit_receiver_calls": sum(
            x["retrofit_call_receiver_count"] for x in consumers.values()),
        "signed_original_http_consumer_suspend_calls": sum(
            x["suspend_calls"] for x in consumers.values()),
        "signed_original_source_roots_suspend_calls": sum(
            x["suspend_calls"] for x in source.values()),
        "dto_typed_method_directly_calls_source_owner_count": sum(
            x["calls_source_owner"] for x in typed.values()),
        "typed_dto_to_future_source_runtime_object_link_proven": False,
    })
    return report


def run(xapk: Path):
    if (original.os.getenv("GITHUB_ACTIONS") != "true" or
            original.os.getenv("GITHUB_REPOSITORY") != "manufact-test/nomusic"):
        raise RuntimeError("A1_444_SIGNED_PRIVATE_CI_ONLY")
    if (not xapk.is_file()
            or xapk.stat().st_size != original.trusted.PINNED_XAPK_BYTES
            or original.trusted.sha256_file(xapk) != original.trusted.PINNED_XAPK_SHA256):
        raise ValueError("A1_444_PINNED_SIGNED_XAPK_REQUIRED")
    with tempfile.TemporaryDirectory(prefix="celikom-a1-444-pinned-original-") as temp:
        splits = audit.unbundle_candidate(xapk, Path(temp))
        if (len(splits) != 16 or
                audit.verify_split_set(splits).get("verified_issuer_signed_splits") != 16):
            raise ValueError("A1_444_SIGNED_ORIGINAL_SPLITS_REQUIRED")
        return inspect_splits(splits)


if __name__ == "__main__":
    opts = argparse.ArgumentParser()
    opts.add_argument("--xapk", required=True, type=Path)
    args = opts.parse_args()
    print("A1_444_SOURCE_BOUNDARY_DECISION=" + json.dumps(
        run(args.xapk), sort_keys=True, separators=(",", ":")))
