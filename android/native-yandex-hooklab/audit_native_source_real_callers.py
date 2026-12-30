#!/usr/bin/env python3
"""Signed native audio candidate: exact callers and bounded result propagation.

Profile the Factory builder, every direct Lnro constructor caller and the
separate lifecycle path; classify candidates without inferring
the runtime-selected audio player. No bytecode/URL/strings/users exported.
"""
from __future__ import annotations

from collections import defaultdict
import json
import os
import re
import sys
import tempfile
import zipfile
from pathlib import Path

HERE=Path(__file__).resolve().parent
sys.path.insert(0,str(HERE.parents[1]/"tools"/"android-native-gate1"))
from inspect_android_host import Dex,DexError,DEX_MAX
from trace_native_callers import method_definitions,INVOKES
from audit_native_register_bridge import (instructions, move_object_registers,
    invoke_registers, instruction_successors)
from audit_native_ga4_field_receiver import field_key, field_identity_token
from audit_native_typed_wrapper_coroutines import (
    method_profile,profile_tracked_results,brief_type
)
from audit_native_ga4_field2_value_origins import safe_operand_metadata
from audit_native_media_implementors import relations
from trace_native_model_to_decoder import bounded_obfuscated
import clone_native_splits_ephemeral as exact
import audit_native_source_factory_register_handoff as factory_register_audit

FOCUS={
 ("Lcq7;","D"),("Lcq7;","T"),("Luiq;","<init>"),
 ("Lcq7;","i0"),("Lal8;","c"),("Lmro;","c"),
 ("Lo4y;","a"),("Lo4y;","b"),("Lo4y;","c"),("Locv;","i0"),
 ("Lga4;","b"),("Lga4;","c"),("Lga4;","d"),
 ("Lmir;","t"),("Lmir;","remove"),
 ("Lero;","<init>"),("Lnro;","<init>"),("Lmb4;","a"),
 ("Ldl8;","a"),("Lbr1;","invoke"),("Lx3f;","invokeSuspend"),
 ("Lw4y;","z"),("Lfwm;","M"),("Llky;","<init>"),
 ("Locv;","t"),("Locv;","remove"),
 ("Lero;","t"),("Lero;","remove"),
 ("Lemb;","t"),("Lemb;","remove"),
 ("Lchg;","<init>"),("Lchg;","t"),("Lchg;","remove"),
 ("Lciv;","<init>"),("Lciv;","e"),
 ("Lkvs;","A"),("Larv;","g"),("Luk3;","<init>"),
 ("Lxq7;","<init>"),("Lxq7;","t"),("Lxq7;","remove")
}
PRODUCERS={
 ("Lcq7;","A"),("Lcq7;","D"),("Lcq7;","i0"),
 ("Luiq;","<init>"),("Lnro;","<init>"),
 ("Lga4;","a"),("Lga4;","b"),("Lga4;","c"),("Lga4;","d"),
 ("Le48;","a"),("Luiq;","a"),
 ("Lz3f;","a"),("Lz3f;","b"),
 ("Lfwm;","M"),("Lw4y;","z"),("Leyc;","d"),
}
MAX_METHOD_BODIES=80
MAX_OUTLINE=60
MAX_CALLS=32
MAX_EVENTS=24
MAX_TARGET_WINDOW=38

FACTORY_ARGUMENT_CALLERS = {
    ("Lal8;", "c"),
    ("Lmro;", "c"),
    ("Lo4y;", "a"),
    ("Lo4y;", "b"),
    ("Lo4y;", "c"),
}


def relevant(m):
    return (m[0],m[1]) in FOCUS


def invocation_windows(d,ins,producer):
    """Only safe op family, register coordinates, and class/method hints."""
    windows=[]
    for i,(pc,op,w) in enumerate(ins):
        if op not in INVOKES or (d.method(w[1])[0],d.method(w[1])[1]) not in producer:
            continue
        reg_roles=[{
            "ordinal":i+k,
            **safe_operand_metadata(d,hop,words)
        } for k,(_,hop,words) in enumerate(
            ins[i:min(len(ins),i+MAX_TARGET_WINDOW)])]
        windows.append({
            "called":bounded_obfuscated(d.method(w[1])),
            "invoke_ordinal":i,
            "argument_register_coordinates":invoke_registers(op,w),
            "opcode_window":reg_roles,
            "may_cross_branch_or_async_execution":True,
        })
    return windows[:MAX_CALLS]



def source_wrapper_field_projections(d,code_off):
    """Track the FIELD VALUE, never the Lcq7.i0 wrapper object itself.

    Explicit iget-object is a heap projection. Only the projected register
    is propagated on a bounded CFG with branch uncertainty. A matching
    invocation is a POSSIBLE conditional path, not a live player instance.
    """
    ins=list(instructions(d,code_off))
    positions={pc:i for i,(pc,_,_) in enumerate(ins)}
    result=[]
    for i,(_,op,w) in enumerate(ins):
        if op not in INVOKES or i+2>=len(ins) or ins[i+1][1]!=0x0c:
            continue
        called=d.method(w[1])
        if (called[0],called[1])!=("Lcq7;","i0"):
            continue
        wrapper_reg=ins[i+1][2][0]>>8
        # Each direct field projection of the returned wrapper within a
        # short basic-block window is independently qualified.
        for j in range(i+2,min(i+12,len(ins))):
            _,hop,words=ins[j]
            if hop in (0x27,0x28,0x29,0x2a,0x2b,0x2c) or 0x32<=hop<=0x3d:
                break
            if hop!=0x54:
                continue
            input_reg=(words[0]>>12)&15
            if input_reg!=wrapper_reg:
                continue
            dst=(words[0]>>8)&15
            field=field_key(d,words[1])
            work=[(ins[j+1][0],frozenset({dst}),False,0)] if j+1<len(ins) else []
            visited=set()
            events=set()
            truncated=False
            while work:
                pc,aliases,crossed_branch,depth=work.pop()
                state=(pc,aliases,crossed_branch)
                if state in visited:continue
                visited.add(state)
                if len(visited)>12000 or depth>220:
                    truncated=True
                    continue
                k=positions.get(pc)
                if k is None:continue
                cur_pc,opcode,params=ins[k]
                regs=set(aliases)
                if opcode in INVOKES:
                    method=d.method(params[1])
                    for word_idx,reg in enumerate(invoke_registers(opcode,params)):
                        if reg in regs and (method[0] in {
                            "Lero;","Lnro;","Lmir;","Lga4;","Le48;"
                        } or method[0].startswith("Landroidx/media3/")):
                            events.add((
                                bounded_obfuscated(method),word_idx,reg,k,
                                crossed_branch))
                move=move_object_registers(opcode,params)
                if move:
                    dest,source=move
                    has=source in regs
                    regs.discard(dest)
                    if has:regs.add(dest)
                elif opcode in (0x01,0x12,0x54):
                    regs.discard((params[0]>>8)&15)
                elif opcode==0x03:
                    regs.discard(params[1])
                elif opcode in (0x02,0x0a,0x0b,0x0c,0x13,0x14,0x15,
                               0x16,0x17,0x18,0x19,0x1a,0x1b,0x1c,
                               0x22,0x62,0x63,0x64):
                    regs.discard(params[0]>>8)
                if not regs or k+1>=len(ins):continue
                nxt=ins[k+1][0]
                nexts=instruction_successors(cur_pc,opcode,params,nxt)
                for successor in nexts:
                    if successor in positions:
                        work.append((successor,frozenset(regs),
                                     crossed_branch or 0x32<=opcode<=0x3d
                                     or opcode in (0x2b,0x2c),depth+1))
            cast_types=[]
            for _,nextop,nextwords in ins[j+1:min(j+7,len(ins))]:
                if nextop==0x1f and nextwords[0]>>8==dst:
                    cast_types.append(brief_type(d.descriptor(nextwords[1])))
            result.append({
                "source_producer":"Lcq7;->i0",
                "wrapper_result_word_register":wrapper_reg,
                "projection_declared_owner":brief_type(field[0]),
                "projection_declared_type":brief_type(field[1]),
                "field_identity_token":field_identity_token(d,words[1]),
                "projection_cast_types":cast_types,
                "distinct_object_identity_from_wrapper":True,
                "projected_field_may_flow_events":[{
                    "callee":callee,"argument_word":arg,
                    "argument_register":reg,"invoke_ordinal":invoke_ordinal,
                    "conditional_branch_crossed":branched,
                    "actual_runtime_call_proven":False
                } for callee,arg,reg,invoke_ordinal,branched in sorted(events)[:MAX_EVENTS]],
                "bounded_cfg_truncated":truncated,
                "runtime_active_track_proven":False,
            })
    return result[:MAX_CALLS]



def model_input_to_i0_windows(d,ins,context=90):
    """Conservative input-side register coordinates for active-model candidates.

    This is method-local structural evidence only: no value/identity across
    coroutine callbacks, branches or fields. Constants/strings are redacted.
    """
    result=[]
    for i,(_,op,w) in enumerate(ins):
        if op not in INVOKES:continue
        callee=d.method(w[1])
        if (callee[0],callee[1])!=("Lcq7;","i0"):continue
        regs=invoke_registers(op,w)
        before=[{
            "ordinal":n,**safe_operand_metadata(d,ins[n][1],ins[n][2])
        } for n in range(max(0,i-context),i+1)]
        result.append({
            "i0_invoke_ordinal":i,
            "i0_argument_registers":regs,
            "pre_invoke_safe_register_roles":before,
            "proven_current_music_track":False,
        })
    return result[:MAX_CALLS]


def trace_lo4y_wzi_argument_to_lnro(dex, code_off, param_types):
    """Bounded intra-method alias MAY-flow from Lwzi parameter to Lnro arg 1.

    A result is NOT evidence of a current/selected MediaItem, active source,
    cross-method reference identity, or decoder/prepare execution.
    """
    if len(param_types) < 3 or param_types[2] != "Lwzi;":
        return {"status": "UNKNOWN_WZI_SIGNATURE", "selected_track_proven": False}
    registers = dex.u16(code_off)
    input_words = dex.u16(code_off + 2)
    if input_words == len(param_types):  # static, all reference arguments
        implicit_this = 0
    elif input_words == len(param_types) + 1:  # instance
        implicit_this = 1
    else:
        return {"status": "UNKNOWN_ENTRY_REGISTER_LAYOUT",
                "selected_track_proven": False}
    root = registers - input_words + implicit_this + 2
    if root < 0 or root >= registers:
        return {"status": "INVALID_ENTRY_REGISTER_LAYOUT",
                "selected_track_proven": False}
    body = list(instructions(dex, code_off))
    positions = {pc: n for n, (pc, _, _) in enumerate(body)}
    if not body:
        return {"status": "EMPTY_BODY", "selected_track_proven": False}
    stack = [(body[0][0], frozenset((root,)), False, 0)]
    visited = set()
    sink_sites = set()
    truncated = False
    while stack:
        pc, aliases, crossed, depth = stack.pop()
        state = (pc, aliases, crossed)
        if state in visited:
            continue
        visited.add(state)
        if len(visited) > 12000 or depth > 240:
            truncated = True
            continue
        idx = positions.get(pc)
        if idx is None:
            continue
        at, op, words = body[idx]
        tracked = set(aliases)
        if op in INVOKES:
            target = dex.method(words[1])
            if (target[0], target[1]) == ("Lnro;", "<init>"):
                coords = invoke_registers(op, words)
                if len(coords) >= 2 and coords[1] in tracked:
                    sink_sites.add((idx, crossed))
        moved = move_object_registers(op, words)
        if moved:
            dest, source = moved
            keep = source in tracked
            tracked.discard(dest)
            if keep:
                tracked.add(dest)
        elif op in (0x01, 0x12) or 0x52 <= op <= 0x5a or op == 0x20:
            tracked.discard((words[0] >> 8) & 15)
        elif op == 0x03:
            tracked.discard(words[1])
        elif op in (0x02, 0x0a, 0x0b, 0x0c, 0x13, 0x14, 0x15,
                    0x16, 0x17, 0x18, 0x19, 0x1a, 0x1b, 0x1c,
                    0x22, 0x62, 0x63, 0x64):
            tracked.discard(words[0] >> 8)
        if not tracked or idx + 1 >= len(body):
            continue
        following = body[idx + 1][0]
        for successor in instruction_successors(at, op, words, following):
            if successor in positions:
                stack.append((
                    successor, frozenset(tracked),
                    crossed or 0x32 <= op <= 0x3d or op in (0x2b, 0x2c),
                    depth + 1
                ))
    return {
        "status": (
            "METHOD_LOCAL_CFG_MAY_FLOW" if sink_sites
            else "NO_METHOD_LOCAL_FLOW_OBSERVED"
        ),
        "wzi_entry_register": root,
        "constructor_sink_sites": [
            {"invoke_ordinal": i, "conditional_branch_crossed": branch}
            for i, branch in sorted(sink_sites)
        ][:16],
        "bounded_search_truncated": truncated,
        "selected_track_proven": False,
        "same_active_runtime_mediaitem_proven": False,
        "decoder_prepare_proven": False,
    }


def exact_type_assignability(rel, child, expected):
    """Prove a DEX inheritance/interface edge or fail closed.

    The input is the class graph from all signed DEX files, not a local
    register may-flow and not a runtime-selected source. Missing parent
    definitions are UNKNOWN, never silently treated as a negative result.
    """
    if child == expected:
        return "EXACT_DESCRIPTOR"
    if child not in rel:
        return "UNKNOWN_CHILD_DEFINITION_MISSING"
    seen = set()
    todo = [child]
    unresolved = False
    while todo:
        current = todo.pop()
        if current == expected:
            return "ASSIGNABLE_BY_DEX_HIERARCHY"
        if current in seen:
            continue
        seen.add(current)
        if len(seen) > 1024:
            return "UNKNOWN_HIERARCHY_LIMIT"
        if current == "Ljava/lang/Object;":
            continue
        definition = rel.get(current)
        if definition is None:
            unresolved = True
            continue
        for parent in definition[1]:
            if parent not in seen:
                todo.append(parent)
    return (
        "UNKNOWN_PARENT_DEFINITION_MISSING"
        if unresolved else "NOT_ASSIGNABLE_BY_DEX_HIERARCHY"
    )


def class_ancestry(rel,owner):
    parents=rel.get(owner,(0,()))[1]
    return {
        "direct_parents":[brief_type(p) for p in parents],
        "runtime_player_instance_proven":False,
    }



def _profile_key(row):
    method = row.get("method", {})
    return method.get("owner"), method.get("method")


def _called_method_matches(called, owner, name):
    if isinstance(called, dict):
        return called.get("owner") == owner and called.get("method") == name
    return isinstance(called, str) and (
        called == f"{owner}->{name}" or called.startswith(f"{owner}->{name}(")
    )


def _callee_callsite_windows(row, owner, name):
    if not row:
        return []
    return [
        call for call in row.get("callee_windows", [])
        if _called_method_matches(call.get("called"), owner, name)
    ]


def _has_direct_call(row, owner, name):
    if not row:
        return False
    for call in row.get("direct_typed_source_calls", []):
        called = call.get("called", {})
        if called.get("owner") == owner and called.get("method") == name:
            return True
    return bool(_callee_callsite_windows(row, owner, name))


def _projection_events(row, callee, argument_word):
    events = []
    if not row:
        return events
    for projection in row.get("wrapper_field_projection", []):
        for event in projection.get("projected_field_may_flow_events", []):
            if (
                event.get("callee") == callee
                and event.get("argument_word") == argument_word
            ):
                events.append(event)
    return events


def _factory_method_witness(report, owner, name):
    if not report:
        return None
    local = report.get("source_local_flow", {})
    for witness in local.get("method_witnesses", []):
        method = witness.get("method", {})
        if method.get("owner") == owner and method.get("method") == name:
            return witness
    return None


def _constructor_caller_census(factory_report):
    if not factory_report:
        return {}
    census = factory_report.get("six_dex_callers", {})
    for row in census.get("candidate_direct_callers", []):
        method = row.get("method", {})
        if method.get("owner") == "Lnro;" and method.get("method") == "<init>":
            return row
    return {}


def _alternate_factory_path_observations(method_profiles, direct_callers):
    """Expose alternate Factory-shaped calls with exact local argument coordinates."""
    observations = []
    direct = set(direct_callers)
    for row in method_profiles:
        owner, name = _profile_key(row)
        caller = f"{owner}->{name}"
        if caller not in direct:
            continue
        for call in row.get("direct_typed_source_calls", []):
            called = call.get("called", {})
            callee_owner = called.get("owner")
            callee_name = called.get("method")
            if (callee_owner, callee_name) not in {
                ("Lcq7;", "D"), ("Luiq;", "<init>")
            }:
                continue
            windows = _callee_callsite_windows(row, callee_owner, callee_name)
            register_windows = []
            for window in windows:
                registers = window.get("argument_register_coordinates", [])
                register_windows.append({
                    "invoke_ordinal": window.get("invoke_ordinal"),
                    "argument_register_coordinates": registers,
                })
            params = called.get("param_types", [])
            factory_index = params.index("Le48;") if "Le48;" in params else None
            factory_word = factory_index + 1 if factory_index is not None else None
            observations.append({
                "caller": caller,
                "callee": f"{callee_owner}->{callee_name}",
                "kind": (
                    "ALTERNATE_FACTORY_BUILDER_CALL"
                    if (callee_owner, callee_name) == ("Lcq7;", "D")
                    else "CONSTRUCTOR_SIGNATURE_ACCEPTS_FACTORY"
                ),
                "callee_return_type": called.get("return_type"),
                "factory_parameter_index": factory_index,
                "callsite_register_windows": register_windows,
                "callsite_argument_registers_proven": bool(
                    register_windows and all(
                        isinstance(item["argument_register_coordinates"], list)
                        and len(item["argument_register_coordinates"]) > 0
                        for item in register_windows
                    )
                ),
                "factory_argument_word": factory_word,
                "factory_argument_registers": [
                    item["argument_register_coordinates"][factory_word]
                    for item in register_windows
                    if factory_word is not None
                    and len(item["argument_register_coordinates"]) > factory_word
                ],
                "flow_to_lnro_argument_proven": False,
                "selected_track_identity_proven": False,
            })
    return sorted(observations, key=lambda item: (item["caller"], item["callee"]))


def _producer_return_mayflow_observations(
    method_profiles, direct_callers, sink, factory_argument_word,
    direct_constructor_callsite_registers
):
    """Expose method-local CFG may-flow from producer returns into the Factory slot.

    This is register provenance within one caller only. It is not proof of
    cross-method object identity, selected Track, runtime call or decoder use.
    """
    observations = []
    direct = set(direct_callers)
    sink_by_caller = {}
    for item in direct_constructor_callsite_registers:
        sink_by_caller.setdefault(item["caller"], []).append(item)

    for row in method_profiles:
        owner, name = _profile_key(row)
        caller = f"{owner}->{name}"
        if caller not in direct:
            continue
        for flow in row.get("producer_result_mayflow", []):
            producer = flow.get("producer")
            if not isinstance(producer, str) or "->" not in producer:
                continue
            producer_owner, producer_name = producer.split("->", 1)
            producer_windows = _callee_callsite_windows(
                row, producer_owner, producer_name
            )
            producer_sites = []
            for window in producer_windows:
                result_registers = [
                    item.get("result_register")
                    for item in window.get("opcode_window", [])
                    if item.get("kind") == "move_result_object"
                    and item.get("result_register") is not None
                ]
                producer_sites.append({
                    "invoke_ordinal": window.get("invoke_ordinal"),
                    "argument_register_coordinates": window.get(
                        "argument_register_coordinates", []
                    ),
                    "result_registers": result_registers,
                })
            for event in flow.get("events", []):
                if (
                    event.get("action") not in ("invoke", "invoke_interface")
                    or event.get("target") != sink
                    or event.get("arg_word") != factory_argument_word
                ):
                    continue
                sink_sites = sink_by_caller.get(caller, [])
                observations.append({
                    "caller": caller,
                    "producer": producer,
                    "sink": sink,
                    "factory_argument_word": factory_argument_word,
                    "producer_callsite_windows": producer_sites,
                    "sink_callsite_windows": [
                        {
                            "invoke_ordinal": item.get("invoke_ordinal"),
                            "factory_argument_register": item.get(
                                "factory_argument_register"
                            ),
                            "argument_register_coordinates": item.get(
                                "argument_register_coordinates", []
                            ),
                        }
                        for item in sink_sites
                    ],
                    "bounded_search_truncated": flow.get(
                        "bounded_search_truncated", True
                    ),
                    "method_local_cfg_may_flow_observed": True,
                    "same_factory_object_across_methods_proven": False,
                    "selected_track_identity_proven": False,
                    "actual_runtime_call_proven": False,
                })
    return sorted(
        observations,
        key=lambda item: (item["caller"], item["producer"], item["sink"])
    )


def classify_semantic_hook_candidates(method_profiles, factory_report=None):
    """Classify all direct Factory-constructor callers; never select a may-flow hook."""
    by_key = {_profile_key(row): row for row in method_profiles}
    builder = by_key.get(("Lcq7;", "i0"))
    primary_sink = by_key.get(("Lnro;", "<init>"))
    lifecycle_callsite = by_key.get(("Locv;", "i0"))
    factory_wrapper = by_key.get(("Lga4;", "d"))

    builder_calls_primary = _has_direct_call(builder, "Lcq7;", "A")
    builder_calls_wrapper = _has_direct_call(builder, "Lga4;", "<init>")
    builder_witness = _factory_method_witness(factory_report, "Lcq7;", "i0")
    builder_stores_primary_factory = any(
        item.get("basic_block_register_link_observed") is True
        for item in (builder_witness or {}).get(
            "source_factory_result_to_primary_field", []
        )
    )
    builder_local_flow = (
        factory_report is not None
        and factory_report.get("exact_source_factory_basic_block_witness") is True
        and builder_stores_primary_factory
    )

    sink_params = (primary_sink or {}).get("method", {}).get("param_types", [])
    factory_parameter_index = next(
        (index for index, descriptor in enumerate(sink_params)
         if descriptor == "Le48;"),
        None,
    )

    census_row = _constructor_caller_census(factory_report)
    direct_callers = sorted(set(census_row.get("caller_hints", [])))
    expected_callers = census_row.get("callers", 0)
    profiled_callers = sorted({
        f"{owner}->{name}"
        for row in method_profiles
        for owner, name in [_profile_key(row)]
        if row.get("method_body_profiled") is True
        and f"{owner}->{name}" in direct_callers
    })
    profiled_set = set(profiled_callers)
    unprofiled_callers = [
        caller for caller in direct_callers if caller not in profiled_set
    ]
    all_direct_callers_profiled = bool(direct_callers) and (
        expected_callers == len(direct_callers)
        and not unprofiled_callers
        and len(profiled_callers) == len(direct_callers)
    )
    alternate_factory_paths = _alternate_factory_path_observations(
        method_profiles, direct_callers
    )

    # The explicit Le48 parameter index is zero-based among constructor
    # parameters; invoke register word zero is the receiver.
    factory_argument_word = (
        factory_parameter_index + 1 if factory_parameter_index is not None else None
    )
    direct_constructor_callsite_registers = []
    callers_with_constructor_registers = set()
    for caller in direct_callers:
        owner, name = caller.split("->", 1)
        row = by_key.get((owner, name))
        for window in _callee_callsite_windows(row, "Lnro;", "<init>"):
            registers = window.get("argument_register_coordinates", [])
            factory_register = (
                registers[factory_argument_word]
                if factory_argument_word is not None
                and len(registers) > factory_argument_word
                else None
            )
            if factory_register is not None:
                callers_with_constructor_registers.add(caller)
            direct_constructor_callsite_registers.append({
                "caller": caller,
                "invoke_ordinal": window.get("invoke_ordinal"),
                "argument_register_coordinates": registers,
                "factory_argument_word": factory_argument_word,
                "factory_argument_register": factory_register,
                "factory_argument_register_captured": factory_register is not None,
            })
    missing_constructor_register_callers = sorted(
        set(direct_callers) - callers_with_constructor_registers
    )
    all_direct_constructor_callsite_registers_captured = (
        all_direct_callers_profiled
        and not missing_constructor_register_callers
        and bool(direct_constructor_callsite_registers)
    )

    observed_wrapper_field_may_flow_callsites = []
    primary_events = []
    for row in method_profiles:
        owner, name = _profile_key(row)
        caller_name = f"{owner}->{name}"
        if caller_name not in direct_callers:
            continue
        events = _projection_events(
            row, "Lnro;-><init>", factory_argument_word
        )
        if events:
            observed_wrapper_field_may_flow_callsites.append(caller_name)
            primary_events.extend(events)
    observed_wrapper_field_may_flow_callsites = sorted(
        set(observed_wrapper_field_may_flow_callsites)
    )
    producer_return_may_flow_observations = _producer_return_mayflow_observations(
        method_profiles, direct_callers, "Lnro;-><init>",
        factory_argument_word, direct_constructor_callsite_registers
    )
    producer_return_may_flow_callsites = sorted({
        item["caller"] for item in producer_return_may_flow_observations
    })
    observed_may_flow_callsites = sorted(
        set(observed_wrapper_field_may_flow_callsites)
        | set(producer_return_may_flow_callsites)
    )
    primary_may_flow = bool(
        primary_sink
        and factory_parameter_index is not None
        and observed_may_flow_callsites
    )
    primary_branch_crossed = any(
        event.get("conditional_branch_crossed") is True
        for event in primary_events
    )
    primary_runtime_call = any(
        event.get("actual_runtime_call_proven") is True
        for event in primary_events
    )

    lifecycle_events = _projection_events(
        lifecycle_callsite, "Lero;-><init>", 2
    )
    lifecycle_may_flow = bool(lifecycle_events)

    wrapper_calls_factory = _has_direct_call(factory_wrapper, "Le48;", "a")
    wrapper_calls_datasource_constructor = _has_direct_call(
        factory_wrapper, "Lha4;", "<init>"
    )
    wrapper_witness = _factory_method_witness(
        factory_report, "Lga4;", "d"
    )
    wrapper_result_sites = []
    for item in (wrapper_witness or {}).get(
        "primary_factory_result_to_source_constructor", []
    ):
        wrapper_result_sites.extend(
            item.get("same_basic_block_construction_argument_sites", [])
        )
    factory_to_datasource_local_flow = (
        factory_report is not None
        and factory_report.get(
            "exact_source_interface_return_to_wrapper_constructor_witness"
        ) is True
        and bool(wrapper_result_sites)
    )

    if builder_local_flow:
        builder_status = "LOCAL_REGISTER_FLOW_CONFIRMED"
    elif builder and builder_calls_primary and builder_calls_wrapper:
        builder_status = "FACTORY_CONSTRUCTION_CANDIDATE_ONLY"
    else:
        builder_status = "NOT_FOUND"

    if factory_to_datasource_local_flow:
        factory_bridge_status = "LOCAL_REGISTER_FLOW_CONFIRMED"
    elif factory_wrapper and wrapper_calls_factory and wrapper_calls_datasource_constructor:
        factory_bridge_status = "API_CALLS_OBSERVED_ONLY"
    else:
        factory_bridge_status = "NOT_FOUND"

    if factory_parameter_index is None:
        primary_status = "NOT_FOUND"
    elif not direct_callers:
        primary_status = "CALLER_CENSUS_MISSING_NOT_SELECTED"
    elif expected_callers != len(direct_callers) or unprofiled_callers:
        primary_status = "INCOMPLETE_CALLER_CENSUS_NOT_SELECTED"
    elif primary_may_flow:
        primary_status = "MAY_FLOW_CANDIDATES_REQUIRE_IDENTITY_PROOF"
    else:
        primary_status = "NO_FACTORY_ARGUMENT_MAY_FLOW_OBSERVED"

    lifecycle_status = (
        "SECONDARY_MAY_FLOW_CANDIDATE" if lifecycle_may_flow else "NOT_FOUND"
    )

    return {
        "verdict": "SEMANTIC_HOOK_CANDIDATE_MATRIX_ONLY",
        "role_mapping": {
            "target_registration_preparation": {
                "chromasync_module_methods": [
                    "Lc/pr;-><init>",
                    "Lc/rr;->b",
                ],
                "yandex_host_equivalent": None,
                "host_factory_setup_candidate": (
                    "Lcq7;->i0" if builder else None
                ),
                "status": "NO_DIRECT_HOST_REGISTRATION_ANALOG",
            },
            "factory_construction": {
                "builder": "Lcq7;->i0" if builder else None,
                "primary_factory_producer": (
                    "Lcq7;->A" if builder_calls_primary else None
                ),
                "same_basic_block_primary_le48_field_store": builder_local_flow,
                "status": builder_status,
            },
            "chain_factory_argument_replacement": {
                "chromasync_module_handler": "Lc/mr;->b",
                "candidate_target": (
                    "Lnro;-><init>" if primary_may_flow else None
                ),
                "candidate_callsite_selected": None,
                "direct_constructor_callsite_registers": direct_constructor_callsite_registers,
                "all_direct_constructor_callsite_registers_captured": all_direct_constructor_callsite_registers_captured,
                "missing_constructor_register_callers": missing_constructor_register_callers,
                "observed_may_flow_callsites": observed_may_flow_callsites,
                "observed_wrapper_field_may_flow_callsites": observed_wrapper_field_may_flow_callsites,
                "producer_return_may_flow_callsites": producer_return_may_flow_callsites,
                "producer_return_may_flow_observations": producer_return_may_flow_observations,
                "alternate_factory_path_observations": alternate_factory_paths,
                "direct_constructor_callers": direct_callers,
                "profiled_direct_constructor_callers": profiled_callers,
                "unprofiled_direct_constructor_callers": unprofiled_callers,
                "expected_direct_constructor_callers": expected_callers,
                "factory_parameter_descriptor": (
                    "Le48;" if factory_parameter_index is not None else None
                ),
                "factory_parameter_index": factory_parameter_index,
                "callsite_argument_word": 2 if primary_may_flow else None,
                "conditional_branch_crossed": primary_branch_crossed,
                "actual_runtime_call_proven": primary_runtime_call,
                "all_direct_constructor_callers_profiled": all_direct_callers_profiled,
                "status": primary_status,
            },
            "child_player_preparation_callsite": {
                "candidate_callsite_selected": None,
                "observed_may_flow_callsites": observed_may_flow_callsites,
                "candidate_source_constructor": (
                    "Lnro;-><init>" if primary_may_flow else None
                ),
                "direct_constructor_callers": direct_callers,
                "unprofiled_direct_constructor_callers": unprofiled_callers,
                "secondary_lifecycle_callsite": (
                    "Locv;->i0" if lifecycle_may_flow else None
                ),
                "secondary_lifecycle_constructor": (
                    "Lero;-><init>" if lifecycle_may_flow else None
                ),
                "status": (
                    "SOURCE_CONSTRUCTION_CANDIDATES_NOT_SELECTED"
                    if primary_may_flow or lifecycle_may_flow
                    else "NOT_FOUND"
                ),
            },
            "factory_to_datasource": {
                "factory_wrapper_method": (
                    "Lga4;->d" if factory_wrapper else None
                ),
                "factory_create_method": (
                    "Le48;->a" if wrapper_calls_factory else None
                ),
                "datasource_constructor": (
                    "Lha4;-><init>" if wrapper_calls_datasource_constructor else None
                ),
                "same_basic_block_result_to_constructor": factory_to_datasource_local_flow,
                "status": factory_bridge_status,
            },
            "secondary_lifecycle_path": {
                "callsite": "Locv;->i0" if lifecycle_may_flow else None,
                "sink": "Lero;-><init>" if lifecycle_may_flow else None,
                "conditional_branch_crossed": any(
                    event.get("conditional_branch_crossed") is True
                    for event in lifecycle_events
                ),
                "status": lifecycle_status,
            },
        },
        "proof_limits": {
            "host_hook_registration_proven": False,
            "hook_argument_identity_proven": False,
            "selected_track_or_mediaitem_identity_proven": False,
            "all_direct_constructor_callers_profiled": all_direct_callers_profiled,
            "pre_decoder_prepare_binding_proven": bool(
                factory_report
                and factory_report.get("pre_decoder_prepare_binding_proven") is True
            ),
            "decoder_prepare_boundary_proven": False,
            "runtime_source_selection_proven": False,
            "continuous_hook_to_decoder_chain_proven": False,
            "alternate_factory_path_argument_identity_proven": False,
            "direct_constructor_callsite_registers_captured": all_direct_constructor_callsite_registers_captured,
            "factory_argument_origin_traced": False,
            "factory_producer_return_mayflow_to_constructor_observed": bool(producer_return_may_flow_observations),
        },
        "next_focus": (
            "Profile every direct Lnro.<init> caller before selecting a hook callsite: "
            + ", ".join(unprofiled_callers)
            if unprofiled_callers
            else (
                "Capture direct Lnro.<init> argument-register coordinates for: "
                + ", ".join(missing_constructor_register_callers)
                if missing_constructor_register_callers
                else (
                    "Prove the observed producer-return Factory may-flow reaches the same selected Track/MediaItem and pre-decoder source"
                    if producer_return_may_flow_observations
                    else "Trace the captured Le48 argument registers through the alternate Factory-shaped paths, then prove selected Track/MediaItem identity and pre-decoder binding"
                )
            )
        ),
    }



def classify_wrapper_field_identity_join(method_profiles, factory_report):
    """Join Lcq7.i0 returned-wrapper field store to Lo4y.c projected field."""
    local=factory_report.get("source_local_flow",{})
    witnesses=local.get("method_witnesses",[])
    builder=next((x for x in witnesses
                  if x.get("method",{}).get("owner")=="Lcq7;"
                  and x.get("method",{}).get("method")=="i0"),None)
    consumer=next((x for x in method_profiles
                   if x.get("method",{}).get("owner")=="Lo4y;"
                   and x.get("method",{}).get("method")=="c"),None)
    handoffs=(builder or {}).get("factory_wrapper_constructor_handoffs",[])
    returned_handoff_tokens={x.get("constructor_identity_token") for x in handoffs
                             if x.get("returned_wrapper_instance_proven") is True}
    constructor_rows=(builder or {}).get("wrapper_constructor_field_stores",[])
    stores=[(row,field) for row in constructor_rows
            for field in row.get("field_stores",[])]
    projections=(consumer or {}).get("wrapper_field_projection",[])
    producer_tokens={field.get("field_identity_token") for row,field in stores
                     if row.get("constructor_identity_token") in returned_handoff_tokens
                     and row.get("status")=="WRAPPER_THIS_FIELD_STORE_CONFIRMED"
                     and field.get("same_factory_parameter_to_this_field") is True}
    consumer_tokens={
        x.get("field_identity_token") for x in projections
        if any(e.get("callee")=="Lnro;-><init>" and e.get("argument_word")==2
               for e in x.get("projected_field_may_flow_events",[]))
    }
    joined=sorted((producer_tokens & consumer_tokens)-{None})
    return {
        "status": ("SAME_RETURNED_WRAPPER_FIELD_SLOT_JOINED"
                   if joined else "WRAPPER_FIELD_IDENTITY_JOIN_NOT_PROVEN"),
        "matched_field_token_count":len(joined),
        "matched_field_tokens":joined,
        "producer_returned_wrapper_store_count":len(stores),
        "returned_wrapper_constructor_handoff_count":len(returned_handoff_tokens),
        "consumer_factory_slot_projection_count":len(consumer_tokens),
        "same_field_slot_join_proven":bool(joined),
        "same_runtime_wrapper_instance_proven":False,
        "active_track_or_runtime_call_proven":False,
        "pre_decoder_prepare_proven":False,
    }


def inspect_targets(apks):
    definitions={}
    matching=set()
    dex_count=0
    rel={}
    for apk in apks:
        with zipfile.ZipFile(apk) as z:
            for e in z.infolist():
                if not re.fullmatch(r"classes[0-9]*\.dex",e.filename):continue
                if e.file_size>DEX_MAX:raise ValueError("DEX_SIZE_BOUND")
                d=Dex(z.read(e.filename))
                dex_count+=1
                relationships=relations(d)
                if set(rel)&set(relationships):raise ValueError("DUPLICATE_DEX_CLASSES")
                rel.update(relationships)
                for mid,off in method_definitions(d):
                    m=d.method(mid)
                    if not relevant(m):continue
                    if m in definitions:raise ValueError("DUPLICATE_TARGET_DEF")
                    if len(definitions)>MAX_METHOD_BODIES:raise ValueError("TOO_MANY_FOCUSED_METHODS")
                    ins=list(instructions(d,off))
                    interesting={d.method(w[1]) for _,op,w in ins
                        if op in INVOKES and (d.method(w[1])[0],d.method(w[1])[1]) in PRODUCERS}
                    result_flow=profile_tracked_results(d,off,interesting) if interesting else []
                    profiles=[{
                        "called":method_profile(d.method(w[1])),
                        "invoke_ordinal":i,
                    } for i,(_,op,w) in enumerate(ins) if op in INVOKES and
                        (d.method(w[1])[0] in {
                         "Lcq7;","Lga4;","Le48;","Luiq;","Lm48;","Lv38;",
                         "Lro7;","Lfxc;","Lwxc;","Lyzt;","Lemb;","Lchg;"
                        } or "Landroidx/media3/" in d.method(w[1])[0])]
                    record={
                        "method_body_profiled":True,
                        "method":method_profile(m),
                        "instruction_count":len(ins),
                        "branch_count":sum(op in (0x2b,0x2c) or 0x32<=op<=0x3d for _,op,_ in ins),
                        "model_ingress_structural_roles":[{
                            "ordinal":n,**safe_operand_metadata(d,hop,words)
                         } for n,(_,hop,words) in enumerate(ins[:95])]
                         if m[0] in ("Lw4y;","Lfwm;","Llky;","Lchg;","Lciv;","Larv;","Lkvs;","Lxq7;") or (m[0]=="Locv;" and m[1] in ("t","remove")) else [],
                        "direct_typed_source_calls":profiles[:MAX_OUTLINE],
                        "wzi_parameter_to_lnro": (
                            trace_lo4y_wzi_argument_to_lnro(
                                d, off, method_profile(m)["param_types"]
                            )
                            if m[0] == "Lo4y;" and m[1] in ("a", "c")
                            else None
                        ),
                        "producer_result_mayflow":result_flow[:MAX_OUTLINE],
                        "wrapper_field_projection":source_wrapper_field_projections(d,off)
                        if (m[0],m[1]) in FACTORY_ARGUMENT_CALLERS or (m[0]=="Locv;" and m[1]=="i0") else [],
                        "callee_windows":invocation_windows(d,ins,PRODUCERS),
                        "exact_i0_model_input_windows":model_input_to_i0_windows(d,ins)
                        if (m[0],m[1]) in FACTORY_ARGUMENT_CALLERS or (m[0]=="Locv;" and m[1]=="i0") else [],
                        "named_exoplayer_owner_direct_invoked":any(
                          d.method(w[1])[0] in {"Lro7;","Lfxc;","Lwxc;","Lyzt;"}
                          for _,op,w in ins if op in INVOKES),
                        "end_to_end_source_flow_proven":False,
                    }
                    definitions[m]=record
                    matching.add((m[0],m[1]))
    if dex_count!=6:raise ValueError("SIGNED_SIX_DEX_REQUIRED")
    if not FACTORY_ARGUMENT_CALLERS.issubset(matching) or ("Locv;","i0") not in matching:
        raise ValueError("EXPECTED_LNRO_DIRECT_CALLERS_AND_LIFECYCLE_CALLER_MISSING")
    profiles=[{
        **row,
        "class_hierarchy":class_ancestry(rel,m[0])
    } for m,row in sorted(definitions.items())]
    return {
        "original_signed_apks":5,"original_signed_dex":6,
        "factory_type_contracts": {
            "Lkq7_to_Le48": exact_type_assignability(rel, "Lkq7;", "Le48;"),
            "Lga4_to_Le48": exact_type_assignability(rel, "Lga4;", "Le48;"),
            "Ldl8_to_Le48": exact_type_assignability(rel, "Ldl8;", "Le48;"),
            "selected_track_identity_proven": False,
            "actual_runtime_factory_object_proven": False,
        },
        "focused_defined_methods":len(definitions),
        "source_factory_direct_caller_method_profiles":profiles,
        "semantic_hook_candidate_matrix":classify_semantic_hook_candidates(profiles),
        "no_source_selection_or_active_decoder_proven":True,
    }


def run():
    if os.environ.get("GITHUB_ACTIONS")!="true":raise RuntimeError("SIGNED_READ_ONLY")
    with tempfile.TemporaryDirectory(prefix="celikom-signed-actual-source-callers-") as td:
        base=Path(td)
        original=base/"publisher-unchanged-original.xapk"
        size,sha=exact.gpr.download(original)
        if size!=60433885 or sha!=exact.ARCHIVE_SHA:
            raise ValueError("SIGNED_ORIGINAL_SHA_FAILED")
        splits=exact.gpr.split_apks(original,base)
        if len(splits)!=5:raise ValueError("ORIGINAL_SPLITS_FAILED")
        exact.gpr.inspect_publisher(splits)
        data=inspect_targets(splits)
        factory_report=factory_register_audit.scan_signed(splits)
        local=factory_report.get("source_local_flow",{})
        data["factory_register_audit"]={
            "exact_source_factory_basic_block_witness":
                factory_report.get("exact_source_factory_basic_block_witness",False),
            "exact_source_interface_return_to_wrapper_constructor_witness":
                factory_report.get("exact_source_interface_return_to_wrapper_constructor_witness",False),
            "pre_decoder_prepare_binding_proven":
                factory_report.get("pre_decoder_prepare_binding_proven",False),
            "same_current_track_identity_not_proven":
                local.get("same_current_track_identity_not_proven",True),
            "focused_source_methods":local.get("focused_source_methods",0),
        }
        data["semantic_hook_candidate_matrix"]=classify_semantic_hook_candidates(
            data["source_factory_direct_caller_method_profiles"],factory_report
        )
    return {
        "verdict":"SIGNED_LCQ7_I0_CALLERS_AND_SOURCE_CONSUMER_REGISTERS_ONLY",
        **data,
        "no_vendor_patch_apk_or_data_export":True,
        "actual_source_decoder_prepare_proven":False,
    }


if __name__=="__main__":
    try:
        print(json.dumps(run(),sort_keys=True,ensure_ascii=False))
    except (ValueError,RuntimeError,OSError,DexError,zipfile.BadZipFile) as exc:
        print(json.dumps({"verdict":"SIGNED_I0_CALLER_AUDIT_INCOMPLETE",
                          "error_class_only":type(exc).__name__,
                          "actual_source_decoder_prepare_proven":False}))
        sys.exit(2)
