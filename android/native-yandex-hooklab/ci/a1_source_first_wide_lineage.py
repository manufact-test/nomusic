#!/usr/bin/env python3
"""BETA57 follow-up: bounded READ-ONLY field lineage audit of signed Yandex 2025.

No original field *values*, media, URLs, credentials or bytecode are output.
This does not alter the publisher, create an APK or assert an alternate works.
It reuses the established signed source-descriptor and UC2 position proofs.
"""
from __future__ import annotations

import argparse
from collections import defaultdict
import json
import os
import re
import tempfile
import zipfile
from pathlib import Path

import a1_source_first_descriptor_proof as proof
import a1_private_uc2_dataspec_position_contract as uc2
from trace_native_callers import uleb

audit = proof.audit
QA = proof.DESCRIPTOR
OF6 = "LOf6;"
SCOPE = {QA, OF6, proof.BUILDER[0], proof.FACTORY[0], proof.CHILD_FACTORY[0]}
EXACT = {"builder": proof.BUILDER, "factory": proof.FACTORY,
         "child": proof.CHILD_FACTORY}
MAX_SCOPE_METHODS = 600
MAX_METHOD_INSTRUCTIONS = 3500
MAX_FIELD_REFS = 512


def access(opcode):
    if 0x52 <= opcode <= 0x58 or 0x60 <= opcode <= 0x66:
        return "read"
    if 0x59 <= opcode <= 0x5f or 0x67 <= opcode <= 0x6d:
        return "write"
    return None


def role(method):
    for name, target in EXACT.items():
        if method == target:
            return name
    if method[0] == QA and method[1] == "<init>":
        return "descriptor_ctor"
    if method[0] == OF6 and method[1] == "<init>":
        return "of6_ctor"
    return "scoped_other"


def class_fields(dex, class_index):
    """Decode declared field IDs only; never inspect encoded field values."""
    off = dex.u32(dex.class_offset + 32 * class_index + 24)
    if not off:
        return []
    stat, off = uleb(dex, off)
    inst, off = uleb(dex, off)
    direct, off = uleb(dex, off)
    virtual, off = uleb(dex, off)
    if max(stat, inst, direct, virtual) > 600:
        raise ValueError("A1_DECLARATION_LIMIT")
    found = []
    for count in (stat, inst):
        index = 0
        for _ in range(count):
            delta, off = uleb(dex, off)
            _flags, off = uleb(dex, off)
            index += delta
            owner, name, typ = audit.field_id(dex, index)
            found.append((owner, typ, name))
    return found


def hypotheses(qa_count, builder_writes, factory_count, child_count,
               exact_overlap, of6_parameter, original_position):
    """Static-only verdicts. UNKNOWN is deliberately not auto-promoted."""
    rows = [
        ("H05", "Six declared QAa fields", qa_count == 6),
        ("H06", "Exact builder writes QAa", builder_writes > 0),
        ("H07", "Exact Exo factory reads two QAa fields", factory_count == 2),
        ("H08", "Exact child factory reads three QAa fields", child_count == 3),
        ("H09", "One same field-ref between factory and child", exact_overlap == 1),
        ("H10", "Of6 enters exact progressive child signature", of6_parameter),
        ("H11", "All QAa constructor/producer field roles imply correct alternate", None),
        ("H12", "Alternate codec matches selected extractor and renderer", None),
        ("H13", "Alternate duration and timestamp index are installed", None),
        ("H14", "Alternate first-open Range belongs to selected source", None),
        ("H15", "UC2 original DataSpec byte-position pinned", original_position),
        ("H16", "UC2 byte offset remapped for alternate media", None),
        ("H17", "Issuer Track, Album, Edition and epoch identical", None),
        ("H18", "Selected MediaPeriod is not prefetch/sibling", None),
        ("H19", "Active renderer uses same selected alternate", None),
        ("H20", "Stock player seek/Next/repeat works end-to-end", None),
    ]
    return [{"id": name, "condition": condition,
             "status": "UNKNOWN" if outcome is None else
                       "PASS_STATIC" if outcome else "FAIL_STATIC"}
            for name, condition, outcome in rows]


def scan_scope(splits):
    declared = {QA: [], OF6: []}
    class_hits = {QA: 0, OF6: 0}
    seen_exact = set()
    seen_dex = 0
    scoped_methods = 0
    field_reads = defaultdict(lambda: defaultdict(int))
    referenced = {QA: set(), OF6: set()}
    for apk in splits:
        with zipfile.ZipFile(apk) as archive:
            for entry in archive.infolist():
                if not re.fullmatch(r"classes[0-9]*\.dex", entry.filename):
                    continue
                seen_dex += 1
                if entry.file_size > audit.DEX_MAX:
                    raise ValueError("A1_DEX_BUDGET")
                dex = audit.Dex(archive.read(entry.filename))
                for ci in range(dex.class_count):
                    owner = dex.descriptor(dex.u32(dex.class_offset + ci * 32))
                    if owner in class_hits:
                        class_hits[owner] += 1
                        if class_hits[owner] > 1:
                            raise ValueError("A1_DUPLICATE_NATIVE_CLASS")
                        declared[owner] = class_fields(dex, ci)
                for method, _flags, code in audit.method_definitions_with_flags(dex):
                    if method[0] not in SCOPE or not code:
                        continue
                    scoped_methods += 1
                    if scoped_methods > MAX_SCOPE_METHODS:
                        raise ValueError("A1_SCOPE_METHOD_BUDGET")
                    if method in EXACT.values():
                        if method in seen_exact:
                            raise ValueError("A1_EXACT_METHOD_DUPLICATE")
                        seen_exact.add(method)
                    which = role(method)
                    steps = 0
                    for _pc, op, words in audit.instructions(dex, code):
                        steps += 1
                        if steps > MAX_METHOD_INSTRUCTIONS:
                            raise ValueError("A1_SCOPE_INSTRUCTION_BUDGET")
                        direction = access(op)
                        if direction is None:
                            continue
                        owner, typ, name = proof.field_info(dex, words[1])
                        if owner not in referenced:
                            continue
                        key = (owner, typ, name)
                        referenced[owner].add(key)
                        field_reads[(key, which)][direction] += 1
                        if len(referenced[owner]) > MAX_FIELD_REFS:
                            raise ValueError("A1_FIELD_REFERENCE_BUDGET")
    if seen_dex != 6 or class_hits[QA] != 1 or len(seen_exact) != 3:
        raise ValueError("A1_EXACT_SOURCE_SCOPE_CHANGED")
    if len(declared[QA]) != 6:
        raise ValueError("A1_QAA_SIX_FIELD_CONTRACT_CHANGED")
    slots = []
    for idx, key in enumerate(sorted(declared[QA], key=lambda x: (x[1], x[2])), 1):
        field_roles = {}
        for r in ("builder", "factory", "child", "descriptor_ctor",
                  "of6_ctor", "scoped_other"):
            stats = field_reads.get((key, r), {})
            field_roles[r] = [stats.get("read", 0), stats.get("write", 0)]
        slots.append({"slot": f"QAa_{idx:02d}", "type_group": proof.type_group(key[1]),
                      "roles_read_write": field_roles})
    factory = {k for k in referenced[QA] if field_reads.get((k, "factory"), {}).get("read", 0)}
    child = {k for k in referenced[QA] if field_reads.get((k, "child"), {}).get("read", 0)}
    builder_writes = sum(field_reads.get((k, "builder"), {}).get("write", 0)
                         for k in declared[QA])
    return {"signed_dex_count": seen_dex, "scoped_method_count": scoped_methods,
            "declared_qaa_fields": len(declared[QA]),
            "declared_of6_fields": len(declared[OF6]) if class_hits[OF6] else None,
            "qaa_slots": slots,
            "exact_factory_qaa_read_fields": len(factory),
            "exact_child_qaa_read_fields": len(child),
            "same_exact_factory_child_read_field_refs": len(factory & child),
            "builder_qaa_field_writes": builder_writes,
            "of6_field_refs_in_scoped_methods": len(referenced[OF6]),
            "of6_exact_child_parameter": OF6 in proof.CHILD_FACTORY[2]}



def constructor_param_registers(dex, method, flags, code):
    """Registers of declared constructor arguments, no runtime values."""
    register_count = dex.u16(code)
    incoming_words = dex.u16(code + 2)
    if incoming_words > register_count:
        raise ValueError("A1_CTOR_REGISTER_SHAPE")
    first = register_count - incoming_words
    next_register = first
    receiver = None
    if not flags & 0x8:
        receiver = next_register
        next_register += 1
    arguments = {}
    for arg_index, param in enumerate(audit.parse_types(method[2]), 1):
        arguments[next_register] = (arg_index, proof.type_group(param))
        next_register += 2 if param in ("J", "D") else 1
    if next_register != register_count:
        raise ValueError("A1_CTOR_ARGUMENT_REGISTER_SHAPE")
    return receiver, arguments


def constructor_field_contract(splits):
    """Follow exact QAa/Of6 constructor stores and original three callsites.

    This proves only direct, unmodified parameter-register field stores.
    Any transform, move, branch ambiguity or foreign receiver remains UNKNOWN.
    No field names, literal strings, source URLs, media bytes or values exported.
    """
    defined = {QA: [], OF6: []}
    calls = {name: defaultdict(int) for name in EXACT}
    qa_constructor = []
    of6_constructor = []
    dex_seen = 0
    scoped_methods = 0
    for apk in splits:
        with zipfile.ZipFile(apk) as archive:
            for entry in archive.infolist():
                if not re.fullmatch(r"classes[0-9]*\\.dex", entry.filename):
                    continue
                dex_seen += 1
                if entry.file_size > audit.DEX_MAX:
                    raise ValueError("A1_CTOR_DEX_BUDGET")
                dex = audit.Dex(archive.read(entry.filename))
                for ci in range(dex.class_count):
                    owner = dex.descriptor(dex.u32(dex.class_offset + 32 * ci))
                    if owner in defined:
                        if defined[owner]:
                            raise ValueError("A1_CTOR_DUPLICATE_OWNER")
                        defined[owner] = class_fields(dex, ci)
                for method, flags, code in audit.method_definitions_with_flags(dex):
                    if method[0] not in SCOPE or not code:
                        continue
                    scoped_methods += 1
                    if scoped_methods > MAX_SCOPE_METHODS:
                        raise ValueError("A1_CTOR_SCOPE_LIMIT")
                    which = role(method)
                    is_constructor = method[1] == "<init>" and method[0] in (QA, OF6)
                    receiver, arguments = (constructor_param_registers(dex, method, flags, code)
                                           if is_constructor else (None, {}))
                    steps = list(audit.instructions(dex, code))
                    if len(steps) > MAX_METHOD_INSTRUCTIONS:
                        raise ValueError("A1_CTOR_INSTRUCTION_BUDGET")
                    overwritten = {audit.written_register(op, words)
                                   for _, op, words in steps}
                    if is_constructor:
                        record = {"parameter_groups": [entry[1] for entry in arguments.values()],
                                  "parameter_count": len(arguments),
                                  "direct_param_field_stores": [],
                                  "other_target_field_stores": 0,
                                  "branch_or_move_not_proven": False}
                        ctor_set = qa_constructor if method[0] == QA else of6_constructor
                        ctor_set.append(record)
                        if len(ctor_set) > 24:
                            raise ValueError("A1_CTOR_COUNT_LIMIT")
                    for pc, op, words in steps:
                        if which in calls and op in audit.INVOKES and 0x6E <= op <= 0x78:
                            callee = dex.method(words[1])
                            if callee[0] == QA:
                                key = "QAa_CONSTRUCTOR" if callee[1] == "<init>" else "QAa_METHOD"
                            elif callee[0] == OF6:
                                key = "Of6_CONSTRUCTOR" if callee[1] == "<init>" else "Of6_METHOD"
                            elif callee == proof.CHILD_FACTORY:
                                key = "EXACT_CHILD_FACTORY"
                            elif callee == proof.FACTORY:
                                key = "EXACT_EXO_FACTORY"
                            else:
                                key = "OTHER_CALL"
                            calls[which][key] += 1
                        if not is_constructor or op not in range(0x59, 0x60):
                            continue
                        field_owner, field_type, field_name = proof.field_info(dex, words[1])
                        if field_owner != method[0]:
                            continue
                        value_register = (words[0] >> 8) & 15
                        object_register = (words[0] >> 12) & 15
                        is_direct = (object_register == receiver
                                     and receiver not in overwritten
                                     and value_register in arguments
                                     and value_register not in overwritten)
                        if is_direct:
                            record["direct_param_field_stores"].append({
                                "_field": (field_owner, field_type, field_name),
                                "argument_index": arguments[value_register][0],
                                "argument_type_group": arguments[value_register][1],
                            })
                        else:
                            record["other_target_field_stores"] += 1
                            record["branch_or_move_not_proven"] = True
    if dex_seen != 6 or not defined[QA] or not defined[OF6]:
        raise ValueError("A1_CTOR_SIGNED_SCOPE_INCOMPLETE")
    indexes = {}
    for owner in (QA, OF6):
        indexes[owner] = {field: "QAa_%02d" % i if owner == QA else "Of6_%02d" % i
                          for i, field in enumerate(
                              sorted(defined[owner], key=lambda x: (x[1], x[2])), 1)}
    for rows in (qa_constructor, of6_constructor):
        for record in rows:
            for stored in record["direct_param_field_stores"]:
                field = stored.pop("_field")
                stored["field_slot"] = indexes[field[0]][field]
    if len(qa_constructor) == 0:
        raise ValueError("A1_QAA_CONSTRUCTOR_NOT_DEFINED")
    return {
        "qaa_declared_fields_by_type_group": [
            {"slot": indexes[QA][field], "type_group": proof.type_group(field[1])}
            for field in sorted(defined[QA], key=lambda x: (x[1], x[2]))],
        "of6_declared_fields_by_type_group": [
            {"slot": indexes[OF6][field], "type_group": proof.type_group(field[1])}
            for field in sorted(defined[OF6], key=lambda x: (x[1], x[2]))],
        "qaa_constructors_direct_parameter_witnesses": qa_constructor,
        "of6_constructors_direct_parameter_witnesses": of6_constructor,
        "exact_builder_factory_child_callsite_categories":
            {name: dict(sorted(row.items())) for name, row in calls.items()},
        "direct_store_contract_only": True,
        "metadata_values_codec_duration_alternate_seek_unknown": True,
    }


def run(xapk):
    if os.environ.get("GITHUB_ACTIONS") != "true" or os.environ.get("GITHUB_REPOSITORY") != "manufact-test/nomusic":
        raise RuntimeError("PINNED_READ_ONLY_CI_ONLY")
    prior = proof.run(xapk)  # signed issuer source and existing exact LcA9 -> Player proof
    if not prior.get("issuer_signed_original_input_verified") or prior.get("source_first_ready_to_ship"):
        raise ValueError("A1_SIGNED_PRECONDITION_FAILED")
    with tempfile.TemporaryDirectory(prefix="celikom-a1-wide-source-") as directory:
        splits = audit.unbundle_candidate(xapk, Path(directory))
        if len(splits) != 16:
            raise ValueError("A1_EXPECTED_SIXTEEN_SPLITS")
        scope = scan_scope(splits)
        constructor_contract = constructor_field_contract(splits)
        dataspec = uc2.scan(splits)  # original UC2 only, never alternate seek
    report = hypotheses(scope["declared_qaa_fields"], scope["builder_qaa_field_writes"],
                        scope["exact_factory_qaa_read_fields"],
                        scope["exact_child_qaa_read_fields"],
                        scope["same_exact_factory_child_read_field_refs"],
                        scope["of6_exact_child_parameter"],
                        dataspec["byte_offset_field_semantically_attested"])
    return {"mode": "SIGNED_SOURCE_FIRST_WIDE_BATCH_READ_ONLY",
            "source": "PINNED_YANDEX_2025_10_4",
            **scope, "constructor_and_mediaitem_field_contract": constructor_contract,
            "hypotheses": report,
            "original_dataspec_position_pinned": dataspec["byte_offset_field_semantically_attested"],
            "alternate_codec_duration_range_seek_proven": False,
            "phone_session_lineage_proven": False,
            "source_first_ready_to_ship": False,
            "vendor_fields_values_urls_audio_or_accounts_read": False}


if __name__ == "__main__":
    p = argparse.ArgumentParser(description=__doc__)
    p.add_argument("--xapk", required=True, type=Path)
    args = p.parse_args()
    try:
        print(json.dumps(run(args.xapk), sort_keys=True))
    except (ValueError, RuntimeError, OSError, zipfile.BadZipFile, audit.DexError) as error:
        safe = str(error)
        print(json.dumps({"mode": "SIGNED_SOURCE_FIRST_WIDE_BATCH_READ_ONLY",
                          "verdict": "INCOMPLETE_NO_GO",
                          "safe_error": safe if re.fullmatch(r"[A-Z0-9_]{1,80}", safe) else None,
                          "source_first_ready_to_ship": False}, sort_keys=True))
        raise SystemExit(2)
