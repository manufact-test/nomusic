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
                if not re.fullmatch(r"classes[0-9]*\.dex", entry.filename):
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


# BETA58 follow-up: trace actual descriptor fields into original consumer
# arguments; preserve unknowns instead of guessing semantics from names/types.
CONSUMER_SCOPE = SCOPE | {"LiLb;", "LPAa;"}
CONSUMER_TRACE_LIMIT = 128
def field_origins(label):
    return {label+"_FROM_THIS_FIELD",label+"_FROM_TRACKED_RECEIVER_FIELD",
            label+"_FROM_STATIC_FIELD"}

def semantic_type_group(typ, aliases):
    if typ in aliases:
        return aliases[typ]
    if typ in ("I", "J", "Z", "B", "S", "C", "F", "D", "V"):
        return {"J": "LONG", "I": "INT", "Z": "BOOL", "V": "VOID"}.get(typ, "PRIMITIVE")
    if typ == "Landroid/net/Uri;":
        return "URI"
    if typ == "Landroid/media/MediaFormat;":
        return "PLATFORM_MEDIA_FORMAT"
    if typ == "Landroid/media/MediaCodec;":
        return "PLATFORM_MEDIA_CODEC"
    if typ == "Ljava/lang/String;":
        return "STRING"
    if typ == "LUC2;":
        return "ORIGINAL_DATASPEC"
    if typ.startswith("["):
        return "ARRAY"
    if typ.startswith("Ljava/util/"):
        return "JAVA_COLLECTION_OR_UTIL"
    if typ.startswith("Lcom/yandex/music/shared/player/"):
        return "PUBLISHER_PLAYER_OBJECT"
    return "OTHER_OBJECT"

def field_consumer_edges(trace, aliases, field_label="FIELD_VALUE"):
    """Only direct exact field-derived reference arguments, not type similarity."""
    edges = []
    origins=field_origins(field_label)
    returns = stores = possible = 0
    for event in trace.get("events", ()):
        kind = event.get("kind")
        if kind == "RETURN_TYPED_IDENTITY" and event.get("identity_type") == field_label:
            if origins.intersection(event.get("origins", ())):
                returns += 1
        if kind == "FIELD_STORE_TYPED_IDENTITY" and event.get("identity_type") == field_label:
            if origins.intersection(event.get("origins", ())):
                stores += 1
        for arg in event.get("possible_identity_arguments", ()):
            if (arg.get("identity_type") == field_label
                    and origins.intersection(arg.get("possible_origins", ()))):
                possible += 1
        if kind != "CALL_WITH_TYPED_IDENTITY" or not event.get("identity_is_common_to_all_incoming_paths"):
            continue
        callee = event.get("callee", {})
        target = (callee.get("owner"), callee.get("method"), callee.get("signature"))
        if not all(isinstance(x, str) for x in target):
            continue
        ret = target[2].split(")", 1)[-1]
        for arg in event.get("identity_arguments", ()):
            if arg.get("identity_type") != field_label or not origins.intersection(arg.get("origins", ())):
                continue
            edge = {"owner_type": semantic_type_group(target[0], aliases),
                    "argument_type": semantic_type_group(arg.get("declared_argument_type", ""), aliases),
                    "return_type": semantic_type_group(ret, aliases),
                    "argument_position": arg.get("argument_position"),
                    "constructor": target[1] == "<init>",
                    "known_boundary": event.get("role") or "OTHER_METHOD",
                    "exact_factory_call": target == proof.FACTORY,
                    "exact_child_call": target == proof.CHILD_FACTORY}
            if edge not in edges:
                edges.append(edge)
    return {"all_path_field_call_edges": edges[:24], "edge_list_truncated": len(edges)>24,
            "all_path_field_returns": returns, "all_path_field_stores": stores,
            "possible_path_field_arguments": possible}

def source_field_consumer_contract(splits):
    declared = {QA: [], OF6: []}
    methods = []
    seen = 0
    for apk in splits:
        with zipfile.ZipFile(apk) as archive:
            for entry in archive.infolist():
                if not re.fullmatch(r"classes[0-9]*\.dex", entry.filename):
                    continue
                seen += 1
                if entry.file_size > audit.DEX_MAX:
                    raise ValueError("A1_CONSUMER_DEX_BUDGET")
                dex = audit.Dex(archive.read(entry.filename))
                for ci in range(dex.class_count):
                    owner = dex.descriptor(dex.u32(dex.class_offset + ci * 32))
                    if owner in declared:
                        if declared[owner]:
                            raise ValueError("A1_CONSUMER_DUPLICATE_OWNER")
                        declared[owner] = class_fields(dex, ci)
                for method, flags, code in audit.method_definitions_with_flags(dex):
                    if method[0] not in CONSUMER_SCOPE or not code:
                        continue
                    steps = list(audit.instructions(dex, code))
                    if len(steps)>MAX_METHOD_INSTRUCTIONS:
                        continue
                    refs = set()
                    for pc, op, words in steps:
                        if op not in (0x54, 0x62):
                            continue
                        owner, typ, name = proof.field_info(dex, words[1])
                        if owner in declared:
                            refs.add((owner,typ,name))
                    if refs or method in EXACT.values():
                        methods.append((dex,method,flags,code,refs))
                    if len(methods)>MAX_SCOPE_METHODS:
                        raise ValueError("A1_CONSUMER_METHOD_BUDGET")
    if seen!=6 or len(declared[QA])!=6 or len(declared[OF6])!=14:
        raise ValueError("A1_CONSUMER_SIGNED_LAYOUT_DRIFT")
    # Opaque type aliases maintain exact type equality across the 20 fields,
    # including duplicate types. No publisher field or method names exported.
    object_types = sorted({f[1] for fields in declared.values() for f in fields
                           if f[1].startswith("L") and f[1] not in
                           (QA, OF6, "Ljava/lang/String;", "Landroid/net/Uri;", "LUC2;")})
    aliases = {t:"FIELD_TYPE_%02d" % (i+1) for i,t in enumerate(object_types)}
    aliases.update({QA:"NATIVE_DESCRIPTOR", OF6:"NATIVE_MEDIA_ITEM",
                    "LiLb;":"ORIGINAL_PARENT_SOURCE", "LPAa;":"SOURCE_PROVIDER"})
    default_labels = {audit.MODEL:"TRACK",audit.ALBUM_MODEL:"ALBUM",
                      audit.WRAPPER:"TRACK_WRAPPER"}
    default_types=set(default_labels)
    aliases.update(default_labels)
    slots = {}
    for owner in (QA, OF6):
        for i, key in enumerate(sorted(declared[owner], key=lambda x:(x[1],x[2])), 1):
            slots[key] = {"slot": ("QAa_" if owner==QA else "Of6_")+f"{i:02d}",
                          "type_group": proof.type_group(key[1]),
                          "type_alias": semantic_type_group(key[1],aliases),
                          "scoped_reader_methods":0, "cfg_completed":0, "cfg_unknown":0,
                          "consumers":[]}
    attempted = 0
    for dex, method, flags, code, refs in methods:
        for key in sorted(refs):
            if key not in slots:
                continue
            row = slots[key]
            row["scoped_reader_methods"] += 1
            if (attempted>=CONSUMER_TRACE_LIMIT or not key[1].startswith("L")
                    or key[1] in (QA,OF6)):
                row["cfg_unknown"] += 1
                continue
            attempted += 1
            types = {QA:"DESCRIPTOR_RECEIVER", OF6:"MEDIA_ITEM_RECEIVER"}
            label=default_labels.get(key[1],"FIELD_VALUE")
            if key[1] not in default_types:
                types[key[1]]=label
            if method[0] not in types and method[0] not in default_types:
                types[method[0]]="METHOD_RECEIVER"
            try:
                trace = audit.trace_track_identity_method_cfg(
                    dex, method, flags, code,
                    exact_track_field_refs={(key[0],key[2],key[1])},
                    extra_identity_types=types)
                summary = field_consumer_edges(trace,aliases,label)
                row["cfg_completed"] += 1
            except (ValueError,audit.DexError,KeyError,IndexError,TypeError):
                row["cfg_unknown"] += 1
                continue
            if (summary["all_path_field_call_edges"] or summary["all_path_field_returns"]
                    or summary["all_path_field_stores"] or summary["possible_path_field_arguments"]):
                row["consumers"].append({"method_role":role(method), **summary})
    # Trace the three actual producer/consumer boundaries with the original
    # declared arguments (only type identities, not actual values).
    exact_handoffs = []
    for dex,method,flags,code,refs in methods:
        if method not in EXACT.values():
            continue
        params = audit.parse_types(method[2])
        tracked = {t:"ARG_TYPE_%02d" % (i+1) for i,t in enumerate(params)
                   if t.startswith("L") and t not in default_types}
        tracked[QA]="DESCRIPTOR"
        tracked[OF6]="MEDIA_ITEM"
        try:
            trace = audit.trace_track_identity_method_cfg(
                dex,method,flags,code,extra_identity_types=tracked)
        except (ValueError,audit.DexError,KeyError,IndexError,TypeError):
            exact_handoffs.append({"method_role":role(method),"status":"UNKNOWN"})
            continue
        for e in trace.get("events",()):
            if e.get("kind")!="CALL_WITH_TYPED_IDENTITY" or not e.get("identity_is_common_to_all_incoming_paths"):
                continue
            callee=e.get("callee",{})
            target=(callee.get("owner"),callee.get("method"),callee.get("signature"))
            if not (target==proof.FACTORY or target==proof.CHILD_FACTORY
                    or target[:2]==(QA,"<init>") or target[:2]==(OF6,"<init>")):
                continue
            exact_handoffs.append({"method_role":role(method),
                "target_role":"EXO_FACTORY" if target==proof.FACTORY else
                    "CHILD_FACTORY" if target==proof.CHILD_FACTORY else
                    "QAA_CONSTRUCTOR" if target[0]==QA else "OF6_CONSTRUCTOR",
                "status":"DIRECT_ARGUMENT_ORIGIN_SHAPE",
                "arguments":[{"position":a.get("argument_position"),
                    "type":semantic_type_group(a.get("declared_argument_type",""),aliases),
                    "origin_categories":a.get("origins",[])}
                    for a in e.get("identity_arguments",())]})
    return {"mode":"DIRECT_FIELD_AND_ARGUMENT_LINEAGE_ONLY",
            "all_twenty_slots":list(slots.values()),
            "exact_handoffs":exact_handoffs,
            "cfg_traces_attempted":attempted,
            "semantic_codec_duration_seek_proven":False,
            "field_values_or_media_read":False}



# BETA59 CHILD_REF_ONLY: inventory exact typed constructor and producer
# references across signed splits, rather than assuming the one builder is
# the only possible creator. All output is aggregate structural evidence.
MAX_INVENTORY_METHODS = 1000000
MAX_INVENTORY_INSTRUCTIONS = 30000000
MAX_INVENTORY_REFS = 512

def descriptor_method_kind(method):
    if method == proof.BUILDER:
        return "EXACT_BUILDER"
    if method == proof.FACTORY:
        return "EXACT_FACTORY"
    if method == proof.CHILD_FACTORY:
        return "EXACT_CHILD"
    if method[:2] == (QA, "<init>"):
        return "DESCRIPTOR_CTOR"
    if method[2].split(")", 1)[-1] == QA:
        return "OTHER_DESCRIPTOR_RETURN"
    if QA in audit.parse_types(method[2]):
        return "OTHER_DESCRIPTOR_PARAMETER"
    return None

def producer_method_shape(steps, method_refs, descriptor_type_ids,
                          descriptor_field_ids):
    """Count only declared operand references; no dynamic identity inference."""
    refs = defaultdict(int)
    previous_call = None
    pending_result = None
    for _pc, op, words in steps:
        if pending_result is not None and op == 0x11:
            kind, register = pending_result
            if register == words[0] >> 8:
                refs[kind + "_ADJACENT_RETURN"] += 1
        pending_result = None
        if previous_call is not None and op == 0x0c:
            pending_result = (previous_call, words[0] >> 8)
        previous_call = None
        if op in audit.INVOKES and 0x6e <= op <= 0x78:
            kind = method_refs.get(words[1])
            if kind:
                refs[kind] += 1
                if kind in ("EXACT_BUILDER", "OTHER_DESCRIPTOR_RETURN"):
                    previous_call = kind
        elif op == 0x22 and words[1] in descriptor_type_ids:
            refs["DESCRIPTOR_NEW_INSTANCE"] += 1
        elif op in (0x54, 0x62) and words[1] in descriptor_field_ids:
            refs["DESCRIPTOR_FIELD_READ"] += 1
        elif op in (0x5b, 0x69) and words[1] in descriptor_field_ids:
            refs["DESCRIPTOR_FIELD_WRITE"] += 1
    return dict(refs)


def descriptor_transfer(state,pc,op,words,method_lookup,type_ids,field_refs):
    """One normal-flow instruction; exact static origin token, not heap identity."""
    registers=dict(state[0])
    result=state[1]
    pending=None
    events=[]
    def record(boundary, token=None, field=None):
        events.append({"boundary": boundary,
                       "origin": token[0] if token is not None else "UNKNOWN",
                       "origin_field": token[1] if token is not None and token[0]=="FIELD" else None,
                       "field":field})
    if op in (0x07,0x08,0x09):
        move=audit.move_object_registers(op,words)
        if move is None:
            registers.clear()
        else:
            dst,src=move
            token=registers.get(src)
            registers.pop(dst,None)
            if token is not None: registers[dst]=token
    elif op==0x22:
        dst=words[0]>>8
        registers.pop(dst,None)
        if words[1] in type_ids:
            registers[dst]=("NEW",None,pc)
    elif op in (0x54,0x62):
        dst=(words[0]>>8)&15 if op==0x54 else words[0]>>8
        registers.pop(dst,None)
        if words[1] in field_refs:
            field=field_refs[words[1]]
            registers[dst]=("FIELD",field,pc)
            record("FIELD_READ",registers[dst],field)
    elif op in (0x5b,0x69):
        if words[1] in field_refs:
            src=(words[0]>>8)&15 if op==0x5b else words[0]>>8
            record("FIELD_STORE",registers.get(src),field_refs[words[1]])
    elif op in audit.INVOKES and 0x6e<=op<=0x78:
        target=method_lookup(words[1])
        kind=descriptor_method_kind(target)
        if kind:
            actual=audit.invoke_registers(op,words)
            formal=audit.expand_invoke_register_types(
                target[0],audit.parse_types(target[2]),op in (0x71,0x77))
            if kind=="DESCRIPTOR_CTOR":
                token=registers.get(actual[0]) if actual and len(actual)==len(formal) else None
                record("CONSTRUCTOR_RECEIVER",token)
                if token is not None and token[0]=="NEW":
                    for reg in tuple(registers):
                        if registers[reg]==token:
                            registers[reg]=("CONSTRUCTED",None,token[2])
            elif kind in ("EXACT_CHILD","EXACT_FACTORY","OTHER_DESCRIPTOR_PARAMETER"):
                boundary={"EXACT_CHILD":"CHILD_ARGUMENT","EXACT_FACTORY":"FACTORY_ARGUMENT",
                          "OTHER_DESCRIPTOR_PARAMETER":"OTHER_ARGUMENT"}[kind]
                for pos,typ in enumerate(formal):
                    if typ==QA:
                        token=registers.get(actual[pos]) if len(actual)==len(formal) else None
                        record(boundary,token)
            if target[2].split(")",1)[-1]==QA:
                pending=("BUILDER_RESULT" if kind=="EXACT_BUILDER" else "OTHER_RETURN",None,pc)
    elif op==0x0c:
        dst=words[0]>>8
        registers.pop(dst,None)
        if result is not None:
            registers[dst]=result
    elif op==0x11:
        record("RETURN",registers.get(words[0]>>8))
    elif (op in (0x00,0x0e,0x0f,0x10,0x1d,0x1e,0x1f,0x26,0x27)
          or 0x28<=op<=0x2c or 0x32<=op<=0x3d or 0x4b<=op<=0x51
          or 0x59<=op<=0x5f or 0x67<=op<=0x6d
          or op in (0x24,0x25,0xfa,0xfb,0xfc,0xfd)):
        pass
    else:
        # Correct destination width; clear both words only for wide
        # results. Never retain a clobbered reference.
        if (op in (0x01,0x04,0x12,0x20,0x21,0x23)
                or 0x52<=op<=0x58 or 0x7b<=op<=0x8f
                or 0xb0<=op<=0xcf or 0xd0<=op<=0xd7):
            dst=(words[0]>>8)&15
        elif (op in (0x02,0x05,0x0a,0x0b,0x0d,0xfe,0xff)
                or 0x13<=op<=0x1c or 0x2d<=op<=0x31
                or 0x44<=op<=0x4a or 0x60<=op<=0x66
                or 0x90<=op<=0xaf or 0xd8<=op<=0xe2):
            dst=words[0]>>8
        elif op in (0x03,0x06):
            dst=words[1]
        else:
            registers.clear()
            return (registers,pending),events
        registers.pop(dst,None)
        if (op in (0x04,0x05,0x06,0x0b,0x16,0x17,0x18,0x19,
                   0x45,0x53,0x61,0x7d,0x7e,0x80,0x81,0x83,0x86,0x88,0x89,0x8b)
                or 0x9b<=op<=0xa5 or 0xab<=op<=0xaf
                or 0xbb<=op<=0xc5 or 0xcb<=op<=0xcf):
            registers.pop(dst+1,None)

    return (registers,pending),events


def local_descriptor_flow(steps, predecessors, initial, method_lookup,
                          type_ids, field_refs):
    """Conservative descriptor reference flow within a normal basic block."""
    state=(dict(initial),None)
    events=[]
    previous=None
    for pc,op,words in steps:
        if previous is None and predecessors.get(pc):
            state=({},None)
        if previous is not None and (
                predecessors.get(pc,set())!={previous[0]} or
                previous[0]+len(previous[2])!=pc):
            state=({},None)
        previous=(pc,op,words)
        state,emitted=descriptor_transfer(state,pc,op,words,method_lookup,type_ids,field_refs)
        events.extend(emitted)
    return events


def merge_descriptor_states(left,right):
    """Must-origin join. Never equate differing allocation/read/call sites."""
    registers={k:v for k,v in left[0].items() if right[0].get(k)==v}
    pending=left[1] if left[1]==right[1] else None
    return registers,pending


def normal_cfg_descriptor_flow(cfg,initial,method_lookup,type_ids,field_refs):
    """Fixed point on normal CFG. Exception edges and heap aliases are NOT modeled.

    All incoming normal paths must agree on an exact static origin site. An
    allocation site repeated in a loop is not a unique runtime object.
    """
    entry=cfg["entry"]
    incoming={entry:(dict(initial),None)}
    work=[entry]
    queued={entry}
    processed=0
    while work:
        pc=work.pop()
        queued.discard(pc)
        processed+=1
        if processed>100000:
            raise ValueError("A1_DESCRIPTOR_CFG_BUDGET")
        op,words=cfg["by_pc"][pc]
        out,_=descriptor_transfer(incoming[pc],pc,op,words,method_lookup,type_ids,field_refs)
        for target in cfg["successors"].get(pc,()):
            prior=incoming.get(target)
            new=out if prior is None else merge_descriptor_states(prior,out)
            if prior!=new:
                incoming[target]=new
                if target not in queued:
                    queued.add(target)
                    work.append(target)
    events=[]
    for pc in sorted(incoming):
        op,words=cfg["by_pc"][pc]
        _,emitted=descriptor_transfer(incoming[pc],pc,op,words,method_lookup,type_ids,field_refs)
        events.extend(emitted)
    return events

def method_descriptor_flow(dex,method,flags,code,type_ids,field_refs):
    cfg=audit.build_dex_control_flow(dex,code)
    predecessors=defaultdict(set)
    for src,targets in cfg["successors"].items():
        for target in targets:
            predecessors[target].add(src)
    steps=[row for row in cfg["instructions"] if row[0] in cfg["reachable"]]
    initial={reg:("PARAMETER",None,reg) for reg in
             audit.typed_parameter_registers(dex,method,flags,code,QA)}
    events=local_descriptor_flow(steps,predecessors,initial,dex.method,type_ids,field_refs)
    if method[2].split(")",1)[-1]!=QA:
        events=[e for e in events if e["boundary"]!="RETURN"]
    cfg_events=normal_cfg_descriptor_flow(cfg,initial,dex.method,type_ids,field_refs)
    if method[2].split(")",1)[-1]!=QA:
        cfg_events=[e for e in cfg_events if e["boundary"]!="RETURN"]
    return events,cfg_events


def summarize_descriptor_flows(rows):
    # Field tuples stay internal. Stable opaque slots only.
    fields=sorted({f for _kind,events in rows for e in events
                   for f in (e["field"],e["origin_field"]) if f is not None})
    slots={field:"DESCRIPTOR_STORAGE_%02d"%(i+1) for i,field in enumerate(fields)}
    counts=defaultdict(lambda:defaultdict(int))
    per_field=defaultdict(lambda:defaultdict(int))
    constructed_to=defaultdict(int)
    for kind,events in rows:
        for e in events:
            boundary,origin=e["boundary"],e["origin"]
            counts[boundary][origin]+=1
            if origin=="CONSTRUCTED" and boundary!="CONSTRUCTOR_RECEIVER":
                constructed_to[kind+"_"+boundary]+=1
            for field,role in ((e["field"],"TARGET"),(e["origin_field"],"ORIGIN")):
                if field is not None:
                    per_field[slots[field]][role+"_"+boundary+"_"+origin]+=1
    return {"normal_basic_block_only":True,
            "methods_with_flow":len(rows),
            "boundary_origin_counts":{k:dict(sorted(v.items())) for k,v in sorted(counts.items())},
            "constructed_reference_destinations":dict(sorted(constructed_to.items())),
            "exact_storage_field_edges":{k:dict(sorted(v.items())) for k,v in sorted(per_field.items())},
            "heap_identity_or_selected_session_proven":False}


def descriptor_producer_inventory(splits):
    definitions = defaultdict(int)
    references = defaultdict(int)
    caller_counts = defaultdict(int)
    caller_roles = defaultdict(lambda: defaultdict(int))
    shape_counts = defaultdict(int)
    method_total = instruction_total = dex_total = 0
    relevant_dex = 0
    flow_rows=[]
    cfg_rows=[]
    flow_unknown=0
    for apk in splits:
        with zipfile.ZipFile(apk) as archive:
            for entry in archive.infolist():
                if not re.fullmatch(r"classes[0-9]*\.dex", entry.filename):
                    continue
                dex_total += 1
                if entry.file_size > audit.DEX_MAX:
                    raise ValueError("A1_PRODUCER_DEX_BUDGET")
                dex = audit.Dex(archive.read(entry.filename))
                method_refs = {}
                for index in range(dex.method_count):
                    method = dex.method(index)
                    # Cheap exact signature test before parsing unrelated methods.
                    if method[0] != QA and QA not in method[2]:
                        continue
                    kind = descriptor_method_kind(method)
                    if kind:
                        method_refs[index] = kind
                count, off = dex.table(64, 4)
                type_ids = {i for i in range(count) if dex.descriptor(i) == QA}
                count, off = dex.table(80, 8)
                field_refs = {i: audit.field_id(dex, i) for i in range(count)
                              if audit.field_id(dex, i)[2] == QA}
                field_ids = set(field_refs)
                if not method_refs and not type_ids and not field_ids:
                    continue
                relevant_dex += 1
                if len(method_refs) > MAX_INVENTORY_REFS or len(field_ids) > MAX_INVENTORY_REFS:
                    raise ValueError("A1_PRODUCER_REFERENCE_LIMIT")
                for method, flags, code in audit.method_definitions_with_flags(dex):
                    method_total += 1
                    if method_total > MAX_INVENTORY_METHODS:
                        raise ValueError("A1_PRODUCER_METHOD_LIMIT")
                    kind = descriptor_method_kind(method) if (
                        method[0] == QA or QA in method[2]) else None
                    if kind:
                        definitions[kind] += 1
                    def counted():
                        nonlocal instruction_total
                        for row in audit.instructions(dex, code):
                            instruction_total += 1
                            if instruction_total > MAX_INVENTORY_INSTRUCTIONS:
                                raise ValueError("A1_PRODUCER_INSTRUCTION_LIMIT")
                            yield row
                    refs = producer_method_shape(counted(),method_refs,type_ids,field_ids)
                    if not refs:
                        continue
                    caller = kind or "OTHER"
                    if len(flow_rows)+flow_unknown>=MAX_INVENTORY_REFS:
                        raise ValueError("A1_PRODUCER_FLOW_LIMIT")
                    try:
                        local,normal=method_descriptor_flow(dex,method,flags,code,type_ids,field_refs)
                        flow_rows.append((caller,local))
                        cfg_rows.append((caller,normal))
                    except (ValueError,audit.DexError,KeyError,IndexError,TypeError):
                        flow_unknown+=1
                    for key, n in refs.items():
                        references[key] += n
                        caller_counts[key] += 1
                        caller_roles[key][caller] += 1
                    # Co-occurrence in the same method is NOT same-object flow.
                    for name, keys in (
                        ("CTOR_AND_NEW", ("DESCRIPTOR_CTOR","DESCRIPTOR_NEW_INSTANCE")),
                        ("BUILDER_AND_CHILD", ("EXACT_BUILDER","EXACT_CHILD")),
                        ("BUILDER_AND_FACTORY", ("EXACT_BUILDER","EXACT_FACTORY")),
                        ("RETURNER_AND_CHILD", ("OTHER_DESCRIPTOR_RETURN","EXACT_CHILD")),
                        ("FIELD_READ_AND_CHILD", ("DESCRIPTOR_FIELD_READ","EXACT_CHILD")),
                        ("FIELD_WRITE_AND_BUILDER", ("DESCRIPTOR_FIELD_WRITE","EXACT_BUILDER"))):
                        if all(refs.get(key,0)>0 for key in keys):
                            shape_counts[name] += 1
    if dex_total != 6 or not definitions.get("DESCRIPTOR_CTOR"):
        raise ValueError("A1_PRODUCER_SCOPE_INCOMPLETE")
    return {"dex_count":dex_total,"reference_bearing_dex_count":relevant_dex,
            "methods_scanned":method_total,"instructions_scanned":instruction_total,
            "typed_method_definitions":dict(sorted(definitions.items())),
            "instruction_reference_counts":dict(sorted(references.items())),
            "distinct_caller_counts":dict(sorted(caller_counts.items())),
            "caller_role_counts":{k:dict(sorted(v.items())) for k,v in sorted(caller_roles.items())},
            "same_method_cooccurrence_counts":dict(sorted(shape_counts.items())),
            "local_reference_flow":{**summarize_descriptor_flows(flow_rows),"methods_unknown":flow_unknown},
            "normal_cfg_reference_flow":{**summarize_descriptor_flows(cfg_rows),
                 "normal_basic_block_only":False,"normal_cfg_must_origin":True,
                 "exception_paths_modeled":False,"methods_unknown":flow_unknown},
            "all_counts_static_shape_only":True,
            "selected_builder_identity_proven":False,
            "alternate_source_contract_proven":False}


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
        consumer_contract = source_field_consumer_contract(splits)
        producer_inventory = descriptor_producer_inventory(splits)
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
            "field_consumer_and_argument_contract": consumer_contract,
            "descriptor_producer_inventory": producer_inventory,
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
