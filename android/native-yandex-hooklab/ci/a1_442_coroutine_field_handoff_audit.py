#!/usr/bin/env python3
"""A1-442: bounded signed-original FileInfo result / coroutine-field handoff census.

Inspect exact DEX field references and object-use sites, not just direct method
ancestry. Matching static field IDs is a *candidate* edge, NEVER a proof that
the same runtime object, chosen future MediaSource, edition or Period survived.
Publisher XAPK stays ephemeral in a pinned, signed CI; output is counts only.
"""
from __future__ import annotations

import argparse
import json
from pathlib import Path
import re
import tempfile
import zipfile

import a1_441_future_source_choice_callgraph as prior

prev = prior.prev
audit = prev.audit
FIELD_GET = frozenset((0x54, 0x62))  # iget-object, sget-object
FIELD_PUT = frozenset((0x5b, 0x69))  # iput-object, sput-object
NO_DEST_FIELD_STORES = frozenset(range(0x59, 0x60)) | frozenset(range(0x67, 0x6e))
COROUTINE_NAMES = frozenset(("invokeSuspend", "resumeWith", "create"))
MAX_TRACKED_STATE = 8192
MAX_SOURCE_METHODS = 7
MAX_CONTEXT_METHODS = 256


def fields_in_method(dex, code_off):
    """Object fields only, using full (owner, name, descriptor) identity."""
    reads, writes = set(), set()
    for _pc, op, words in audit.instructions(dex, code_off):
        if op in FIELD_GET | FIELD_PUT:
            field = audit.field_id(dex, words[1])
            (reads if op in FIELD_GET else writes).add(field)
    return reads, writes


def classify_api_return(method):
    desc = method[2]
    result = desc.split(")", 1)[-1]
    if result == "V":
        return "VOID"
    if result == "Ljava/lang/Object;":
        return "GENERIC_OBJECT"
    if "Continuation;" in result:
        return "CONTINUATION"
    if "retrofit2" in result or "okhttp3" in result:
        return "HTTP_HANDLE"
    if result.startswith("L") or result.startswith("["):
        return "TYPED_OBJECT"
    return "PRIMITIVE"


def classify_http_consumer(callee, alias_is_receiver, invoke_opcode):
    """Emit only public transport categories and role, never publisher symbols."""
    owner, method, descriptor = callee
    if owner.startswith("Lretrofit2/"):
        family = "RETROFIT"
    elif owner.startswith("Lokhttp3/"):
        family = "OKHTTP"
    elif owner.startswith("Lkotlinx/coroutines/"):
        family = "KOTLINX_COROUTINE"
    else:
        family = "OTHER"
    if method in ("enqueue", "subscribe", "collect"):
        kind = "ASYNC_REGISTER"
    elif method in ("execute", "blockingGet"):
        kind = "SYNC_EXECUTE"
    elif method in ("await", "awaitResponse"):
        kind = "SUSPEND_AWAIT"
    elif "Lretrofit2/Callback;" in descriptor or "Lokhttp3/Callback;" in descriptor:
        kind = "TYPED_CALLBACK_ARGUMENT"
    elif "Lkotlin/coroutines/Continuation;" in descriptor:
        kind = "CONTINUATION_ARGUMENT"
    else:
        kind = "UNCLASSIFIED"
    role = "RECEIVER" if alias_is_receiver else "ARGUMENT"
    opcode = "INTERFACE" if invoke_opcode in (0x72, 0x78) else "OTHER_INVOKE"
    return family + ":" + kind + ":" + role + ":" + opcode


def direct_transport_argument_handoff(dex, op, words, aliases):
    """Match the exact FileInfoApi result vreg to callee argument words."""
    callee = dex.method(words[1])
    is_static = op in (0x71, 0x77)
    registers = audit.invoke_registers(op, words)
    declared = audit.expand_invoke_register_types(
        callee[0], audit.parse_types(callee[2]), is_static)
    if len(registers) != len(declared):
        raise ValueError("A1_442_DIRECT_TRANSPORT_ARGUMENT_ARITY_MISMATCH")
    exact_positions = [index for index, (reg, typ) in enumerate(
        zip(registers, declared)) if typ is not None and reg in aliases]
    public_http_types = {"Lretrofit2/Call;", "Lokhttp3/Call;"}
    return {
        "callee_ref": callee,
        "exact_argument_positions": exact_positions,
        "alias_is_http_typed_argument": any(
            declared[i] in public_http_types for i in exact_positions),
        "callee_accepts_continuation": (
            "Lkotlin/coroutines/Continuation;" in declared),
        "callee_return_is_generic_object":
            callee[2].endswith(")Ljava/lang/Object;"),
    }


def trace_return_object(dex, code_off, invoke_pc):
    """Bounded CFG, exact move-result-object from this FileInfoApi invocation.

    Only direct object aliases (move-object/check-cast) are followed. Field
    stores are *candidates*, not necessarily state subsequently selected.
    Unknown writes end that state instead of claiming object continuity.
    """
    cfg = audit.build_dex_control_flow(dex, code_off)
    by_pc, successors = cfg["by_pc"], cfg["successors"]
    op, words = by_pc[invoke_pc]
    next_pc = invoke_pc + len(words)
    next_ins = by_pc.get(next_pc)
    if next_ins is None or next_ins[0] != 0x0c:
        return {"result_move_seen": False, "result_field_stores": set(),
                "result_invoke_uses": 0, "result_consumer_categories": set(),
                "result_consumer_handoffs": [],
                "result_return_sites": 0,
                "abandoned_unknown_states": 0, "unknown_opcodes": set(), "state_count": 0}
    dst = next_ins[1][0] >> 8
    work = [(pc, frozenset((dst,))) for pc in successors.get(next_pc, ())]
    seen, stores = set(), set()
    invokes = returns = unknown = 0
    unknown_opcodes = set()
    consumer_categories = set()
    consumer_handoffs = []
    while work:
        pc, aliases = work.pop()
        key = (pc, aliases)
        if key in seen:
            continue
        seen.add(key)
        if len(seen) > MAX_TRACKED_STATE:
            raise ValueError("A1_442_RESULT_TRACE_STATE_LIMIT")
        op, words = by_pc[pc]
        remaining = set(aliases)
        if op == 0x5b:  # iput-object valueReg,objReg,field
            reg = (words[0] >> 8) & 0x0f
            if reg in aliases:
                stores.add(audit.field_id(dex, words[1]))
        elif op == 0x69:  # sput-object valueReg,field
            reg = words[0] >> 8
            if reg in aliases:
                stores.add(audit.field_id(dex, words[1]))
        elif op == 0x11 and (words[0] >> 8) in aliases:
            returns += 1
        if op in audit.INVOKES:
            try:
                regs = audit.invoke_registers(op, words)
            except (ValueError, IndexError, KeyError):
                if aliases:
                    unknown += 1
                    unknown_opcodes.add(op)
                continue
            if any(reg in aliases for reg in regs):
                invokes += 1
                callee = dex.method(words[1])
                alias_receiver = (op not in (0x71, 0x77)
                                  and bool(regs) and regs[0] in aliases)
                consumer_categories.add(classify_http_consumer(
                    callee, alias_receiver, op))
                handoff = direct_transport_argument_handoff(dex, op, words, aliases)
                if handoff not in consumer_handoffs:
                    consumer_handoffs.append(handoff)
        if op in (0x07, 0x08, 0x09):
            to_reg, from_reg = audit.move_object_registers(op, words)
            remaining.discard(to_reg)
            if from_reg in aliases:
                remaining.add(to_reg)
        elif op == 0x1f:  # cast preserves identity
            pass
        elif op in NO_DEST_FIELD_STORES or op in audit.INVOKES or op in (
            0x00, 0x0e, 0x0f, 0x10, 0x11, 0x1d, 0x1e, 0x26, 0x27,
        ) or 0x28 <= op <= 0x3d or 0x4b <= op <= 0x51:
            pass
        else:
            written = audit.written_register(op, words)
            if written is None:
                if remaining:
                    unknown += 1
                    unknown_opcodes.add(op)
                continue
            remaining.discard(written)
        if not remaining:
            continue
        for following in successors.get(pc, ()):
            work.append((following, frozenset(remaining)))
    return {"result_move_seen": True, "result_field_stores": stores,
            "result_invoke_uses": invokes,
            "result_consumer_categories": consumer_categories,
            "result_consumer_handoffs": consumer_handoffs,
            "result_return_sites": returns,
            "abandoned_unknown_states": unknown, "unknown_opcodes": unknown_opcodes,
            "state_count": len(seen)}


def inspect_exact_transport_consumer_method(dex, method, flags, code_off):
    """Bounded intra-method alias walk for the *typed* HTTP handle argument.

    This proves only register-level potential forward use inside an original
    method. It cannot prove which future item is selected or MediaPeriod timing.
    """
    typed = set(audit.typed_parameter_registers(
        dex, method, flags, code_off, "Lretrofit2/Call;"))
    typed |= set(audit.typed_parameter_registers(
        dex, method, flags, code_off, "Lokhttp3/Call;"))
    if not typed:
        return {"has_typed_http_parameter": False, "invoke_categories": set(),
                "field_store_count": 0, "return_alias_sites": 0,
                "abandoned_unknown_states": 0}
    cfg = audit.build_dex_control_flow(dex, code_off)
    work = [(cfg["entry"], frozenset(typed))]
    visited, stores, categories = set(), set(), set()
    returned = unknown = 0
    while work:
        pc, aliases = work.pop()
        if (pc, aliases) in visited:
            continue
        visited.add((pc, aliases))
        if len(visited) > MAX_TRACKED_STATE:
            raise ValueError("A1_442_TRANSPORT_CONSUMER_TRACE_LIMIT")
        op, words = cfg["by_pc"][pc]
        remaining = set(aliases)
        if op == 0x5b and ((words[0] >> 8) & 15) in aliases:
            stores.add(audit.field_id(dex, words[1]))
        elif op == 0x69 and (words[0] >> 8) in aliases:
            stores.add(audit.field_id(dex, words[1]))
        elif op == 0x11 and (words[0] >> 8) in aliases:
            returned += 1
        if op in audit.INVOKES:
            registers = audit.invoke_registers(op, words)
            if aliases.intersection(registers):
                callee = dex.method(words[1])
                receiver = (op not in (0x71, 0x77)
                            and bool(registers) and registers[0] in aliases)
                categories.add(classify_http_consumer(callee, receiver, op))
        if op in (0x07, 0x08, 0x09):
            destination, source = audit.move_object_registers(op, words)
            remaining.discard(destination)
            if source in aliases:
                remaining.add(destination)
        elif op == 0x1f or op in NO_DEST_FIELD_STORES or op in audit.INVOKES or op in (
            0x00, 0x0e, 0x0f, 0x10, 0x11, 0x1d, 0x1e, 0x26, 0x27,
        ) or 0x28 <= op <= 0x3d or 0x4b <= op <= 0x51:
            pass
        else:
            written = audit.written_register(op, words)
            if written is None:
                if remaining:
                    unknown += 1
                continue
            remaining.discard(written)
        if remaining:
            work.extend((nxt, frozenset(remaining))
                        for nxt in cfg["successors"].get(pc, ()))
    return {"has_typed_http_parameter": True, "invoke_categories": categories,
            "field_store_count": len(stores), "return_alias_sites": returned,
            "abandoned_unknown_states": unknown}


def inspect_exact_consumer_definitions(splits, file_info_invocations):
    target_refs = {
        event["callee_ref"] for row in file_info_invocations
        for event in row.get("result_consumer_handoffs", ())
    }
    if len(target_refs) > 16:
        raise ValueError("A1_442_TRANSPORT_CONSUMER_TARGET_LIMIT")
    found = set()
    details = []
    for apk in splits:
        with zipfile.ZipFile(apk) as container:
            for entry in container.infolist():
                if not re.fullmatch(r"classes[0-9]*\\.dex", entry.filename):
                    continue
                dex = audit.Dex(container.read(entry.filename))
                for method, flags, off in audit.method_definitions_with_flags(dex):
                    if method not in target_refs:
                        continue
                    if method in found:
                        raise ValueError("A1_442_TRANSPORT_CONSUMER_DUPLICATE_DEFINITION")
                    found.add(method)
                    details.append(inspect_exact_transport_consumer_method(
                        dex, method, flags, off))
    return {
        "fileinfo_http_consumer_distinct_target_count": len(target_refs),
        "fileinfo_http_consumer_defined_in_signed_dex_count": len(found),
        "fileinfo_http_consumer_with_typed_http_parameter_count": sum(
            bool(row["has_typed_http_parameter"]) for row in details),
        "fileinfo_http_consumer_nested_invoke_categories": sorted(set().union(
            *(row["invoke_categories"] for row in details))) if details else [],
        "fileinfo_http_consumer_parameter_field_store_count": sum(
            row["field_store_count"] for row in details),
        "fileinfo_http_consumer_parameter_return_sites": sum(
            row["return_alias_sites"] for row in details),
        "fileinfo_http_consumer_unknown_state_count": sum(
            row["abandoned_unknown_states"] for row in details),
        "exact_future_source_selection_proven": False,
        "callback_coroutine_instance_to_selected_source_proven": False,
    }


def summarize(fileinfo_roots, source_roots, fileinfo_invocations,
              fileinfo_reads, fileinfo_writes, source_reads,
              source_writes, context_reads, context_writes,
              source_coroutine_count, context_coroutine_count):
    """Conservative aggregate. Field identity overlap is not object lineage."""
    result_stores = set().union(*(row["result_field_stores"]
                                  for row in fileinfo_invocations)) if fileinfo_invocations else set()
    report = {
        "verdict": "A1_442_ASYNC_OBJECT_HANDOFF_NOT_YET_SELECTED_SOURCE_PROOF",
        "original_fileinfo_direct_caller_count": len(fileinfo_roots),
        "original_source_direct_caller_count": len(source_roots),
        "fileinfo_api_invocation_site_count": len(fileinfo_invocations),
        "fileinfo_api_return_kinds": sorted({row["return_kind"]
                                              for row in fileinfo_invocations}),
        "immediate_fileinfo_result_moves": sum(bool(row["result_move_seen"])
                                               for row in fileinfo_invocations),
        "fileinfo_result_direct_field_store_count": len(result_stores),
        "fileinfo_result_direct_invoke_use_sites": sum(row["result_invoke_uses"]
                                                      for row in fileinfo_invocations),
        "fileinfo_result_direct_consumer_categories": sorted(set().union(
            *(row.get("result_consumer_categories", set())
              for row in fileinfo_invocations))) if fileinfo_invocations else [],
        "fileinfo_result_exact_typed_http_argument_handoff_count": sum(
            bool(h["alias_is_http_typed_argument"])
            for row in fileinfo_invocations
            for h in row.get("result_consumer_handoffs", [])),
        "fileinfo_result_continuation_companion_handoff_count": sum(
            bool(h["callee_accepts_continuation"])
            for row in fileinfo_invocations
            for h in row.get("result_consumer_handoffs", [])),
        "fileinfo_result_consumer_returns_generic_object_count": sum(
            bool(h["callee_return_is_generic_object"])
            for row in fileinfo_invocations
            for h in row.get("result_consumer_handoffs", [])),
        "fileinfo_result_direct_return_sites": sum(row["result_return_sites"]
                                                   for row in fileinfo_invocations),
        "fileinfo_result_trace_unknown_state_count": sum(
            row["abandoned_unknown_states"] for row in fileinfo_invocations),
        "fileinfo_result_unknown_opcode_kinds": sorted({
            f"0x{opcode:02x}" for row in fileinfo_invocations
            for opcode in row.get("unknown_opcodes", set())}),
        "fileinfo_caller_object_read_field_count": len(fileinfo_reads),
        "fileinfo_caller_object_write_field_count": len(fileinfo_writes),
        "source_caller_object_read_field_count": len(source_reads),
        "source_caller_object_write_field_count": len(source_writes),
        "source_direct_caller_coroutine_shaped_count": source_coroutine_count,
        "scoped_context_coroutine_method_count": context_coroutine_count,
        "scoped_context_field_read_count": len(context_reads),
        "scoped_context_field_write_count": len(context_writes),
        "same_exact_field_fileinfo_result_to_source_reader_count":
            len(result_stores & source_reads),
        "same_exact_field_fileinfo_writer_to_source_reader_count":
            len(fileinfo_writes & source_reads),
        "same_exact_field_context_writer_to_source_reader_count":
            len(context_writes & source_reads),
        "same_exact_field_context_reader_to_source_writer_count":
            len(context_reads & source_writes),
        "exact_original_response_object_lineage_proven": False,
        "same_coroutine_instance_proven": False,
        "same_selected_future_track_album_edition_proven": False,
        "source_creation_precedes_first_open_proven": False,
        "future_only_source_choice_gate_proven": False,
        "may_change_audio_runtime": False,
        "private_member_names_or_field_refs_exported": False,
        "original_source_or_audio_modified": False,
    }
    return report


def inspect_splits(splits):
    roots_file, roots_source = prior.original_roots(splits)
    if len(roots_file) != 1 or len(roots_source) != MAX_SOURCE_METHODS:
        raise ValueError("A1_442_SIGNED_ROOT_SET_CHANGED")
    roots = roots_file | roots_source
    owners = {method[0] for method in roots}
    file_info_invocations = []
    all_file_reads, all_file_writes = set(), set()
    all_source_reads, all_source_writes = set(), set()
    context_reads, context_writes = set(), set()
    context_coroutines = 0
    source_coroutines = 0
    matched_roots = set()
    context_methods = 0
    for apk in splits:
        with zipfile.ZipFile(apk) as container:
            for entry in container.infolist():
                if not re.fullmatch(r"classes[0-9]*\.dex", entry.filename):
                    continue
                dex = audit.Dex(container.read(entry.filename))
                for method, flags, off in audit.method_definitions_with_flags(dex):
                    if method not in roots and method[0] not in owners:
                        continue
                    if method[0] in owners:
                        context_methods += 1
                        if context_methods > MAX_CONTEXT_METHODS:
                            raise ValueError("A1_442_CONTEXT_METHOD_LIMIT")
                    reads, writes = fields_in_method(dex, off)
                    if method[0] in owners:
                        context_reads.update(reads)
                        context_writes.update(writes)
                        if method[1] in COROUTINE_NAMES:
                            context_coroutines += 1
                    if method in roots:
                        matched_roots.add(method)
                    if method in roots_file:
                        all_file_reads.update(reads)
                        all_file_writes.update(writes)
                        for pc, op, words in audit.instructions(dex, off):
                            if op not in audit.INVOKES:
                                continue
                            callee = dex.method(words[1])
                            if callee[0] != prev.FILEINFO_API:
                                continue
                            event = trace_return_object(dex, off, pc)
                            event["return_kind"] = classify_api_return(callee)
                            file_info_invocations.append(event)
                    if method in roots_source:
                        all_source_reads.update(reads)
                        all_source_writes.update(writes)
                        if prior.is_coroutine_shape(method):
                            source_coroutines += 1
    if matched_roots != roots_file | roots_source:
        raise ValueError("A1_442_ORIGINAL_METHOD_DEFINITIONS_MISSING")
    if len(file_info_invocations) == 0 or len(file_info_invocations) > 16:
        raise ValueError("A1_442_FILEINFO_CALLSITE_COUNT_UNEXPECTED")
    result = summarize(roots_file, roots_source, file_info_invocations,
                       all_file_reads, all_file_writes,
                       all_source_reads, all_source_writes,
                       context_reads, context_writes,
                       source_coroutines, context_coroutines)
    result.update(inspect_exact_consumer_definitions(splits, file_info_invocations))
    return result


def run(xapk: Path):
    if (prev.os.getenv("GITHUB_ACTIONS") != "true" or
            prev.os.getenv("GITHUB_REPOSITORY") != "manufact-test/nomusic"):
        raise RuntimeError("A1_442_PRIVATE_SIGNED_CI_ONLY")
    if (not xapk.is_file()
            or xapk.stat().st_size != prev.trusted.PINNED_XAPK_BYTES
            or prev.trusted.sha256_file(xapk) != prev.trusted.PINNED_XAPK_SHA256):
        raise ValueError("A1_442_PINNED_SIGNED_XAPK_REQUIRED")
    with tempfile.TemporaryDirectory(prefix="celikom-a1-442-signed-original-") as temp:
        splits = audit.unbundle_candidate(xapk, Path(temp))
        if (len(splits) != 16 or
                audit.verify_split_set(splits).get("verified_issuer_signed_splits") != 16):
            raise ValueError("A1_442_PUBLISHER_SIGNATURE_REQUIRED")
        return inspect_splits(splits)


if __name__ == "__main__":
    parser = argparse.ArgumentParser()
    parser.add_argument("--xapk", required=True, type=Path)
    options = parser.parse_args()
    print("A1_442_SIGNED_COROUTINE_FIELD_HANDOFF=" + json.dumps(
        run(options.xapk), sort_keys=True, separators=(",", ":")))
