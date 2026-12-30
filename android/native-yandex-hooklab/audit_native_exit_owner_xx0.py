#!/usr/bin/env python3
"""CI-only read-only signed Yandex #170gpr DEX audit of native MAIN exit owner.

After native ARM13 pass-through hook observed STATIC_RUN_B -> Lxx0.run,
inspect ONLY this method and its direct incoming/outgoing references. No
vendor runtime hooks, caller bypass, code rewriting, accounts or raw APKs.
"""
from __future__ import annotations

import json
import os
from collections import deque
import sys
import tempfile
import zipfile
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE.parents[1] / "tools" / "android-native-gate1"))
import clone_native_splits_ephemeral as exact
from audit_native_exit_calls_static import safe_method_meta
from inspect_android_host import Dex, DexError
from trace_native_callers import OP_WIDTH, invoked_method_indexes, method_definitions, payload_width
sys.path.insert(0, str(HERE / "ci"))
from a1_exit_branch_dataflow import exact_kill_guard_state

TARGET = ("Lxx0;", "run", "()V")
MAX_CODE_UNITS = 500_000
EXIT_TARGETS = frozenset((
    ("Ljava/lang/System;", "exit", "(I)V"),
    ("Ljava/lang/Runtime;", "exit", "(I)V"),
    ("Landroid/os/Process;", "killProcess", "(I)V"),
))
KOTLIN_PREFIX = (
    "Lkotlin/text/c;", "r",
    "(Ljava/lang/String;Ljava/lang/String;Z)Z",
)


def control_flow_shape(dex, code_off: int) -> dict:
    """Bounded instruction decoding, no extraction of literals or code bytes."""
    dex.bounds(code_off, 16)
    units = dex.u32(code_off + 12)
    if units > MAX_CODE_UNITS:
        raise DexError("Target method too large")
    start = code_off + 16
    dex.bounds(start, units * 2)
    pc = 0
    if_count = goto_count = switch_count = return_count = 0
    while pc < units:
        word = dex.u16(start + pc * 2)
        op = word & 0xFF
        width = (payload_width(dex, start, units, pc, word >> 8)
                 if op == 0 else OP_WIDTH.get(op))
        if width is None or pc + width > units:
            raise DexError("Invalid instruction width")
        if 0x32 <= op <= 0x3D:
            if_count += 1
        elif 0x28 <= op <= 0x2A:
            goto_count += 1
        elif op in (0x2B, 0x2C):
            switch_count += 1
        elif 0x0E <= op <= 0x11:
            return_count += 1
        pc += width
    return {
        "instruction_code_units_bounded": min(units, MAX_CODE_UNITS),
        "if_branch_count_bounded": min(if_count, 100),
        "goto_count_bounded": min(goto_count, 100),
        "switch_count_bounded": min(switch_count, 100),
        "return_count_bounded": min(return_count, 100),
        "try_region_count_bounded": min(dex.u16(code_off + 6), 100),
        "scan_complete": pc == units,
        "no_literal_values_exposed": True,
        "absence_of_branches_not_proof_of_unconditional_execution": True,
    }



def prefix_result_kill_flow(prefix_pc: int, kill_pc: int | None,
                            instructions: dict, graph: dict,
                            try_count: int = 0) -> dict:
    """Track startsWith' boolean result to its branch and kill reachability.

    Uses the same bounded CFG decoded by guard_path_evidence. The observed
    method has no try regions; nonzero try counts fail closed.
    """
    if try_count:
        return {"exact_prefix_result_flow_proven": False,
                "reason": "METHOD_HAS_TRY_REGIONS",
                "runtime_execution_proven": False}
    if prefix_pc not in instructions or kill_pc not in graph:
        return {"exact_prefix_result_flow_proven": False,
                "reason": "PREFIX_OR_KILL_SITE_NOT_FOUND",
                "runtime_execution_proven": False}
    move_result_pc = instructions[prefix_pc][2]
    if (move_result_pc not in instructions
            or instructions[move_result_pc][0] != 0x0A):
        return {"exact_prefix_result_flow_proven": False,
                "reason": "BOOLEAN_MOVE_RESULT_NOT_IMMEDIATE",
                "runtime_execution_proven": False}
    result_reg = (instructions[move_result_pc][1][0] >> 8) & 255
    start_pc = instructions[move_result_pc][2]
    if start_pc not in instructions:
        return {"exact_prefix_result_flow_proven": False,
                "reason": "PREFIX_RESULT_REGISTER_UNAVAILABLE",
                "runtime_execution_proven": False}

    def reaches_kill(start: int) -> bool:
        if start not in graph:
            return False
        seen, stack = set(), [start]
        while stack:
            node = stack.pop()
            if node == kill_pc:
                return True
            if node in seen:
                continue
            seen.add(node)
            stack.extend(graph.get(node, ()))
        return False

    incoming = {start_pc: frozenset((result_reg,))}
    waiting = deque([start_pc])
    branch_results = []
    iterations = 0
    while waiting:
        iterations += 1
        if iterations > 300000:
            return {"exact_prefix_result_flow_proven": False,
                    "reason": "PREFIX_FLOW_BUDGET",
                    "runtime_execution_proven": False}
        pc = waiting.popleft()
        if pc not in instructions:
            continue
        op, words, after = instructions[pc]
        current = incoming[pc]
        true_succ = false_succ = None
        if op in (0x38, 0x39):
            tested = (words[0] >> 8) & 255
            if tested in current:
                delta = words[1]
                delta = delta - 65536 if delta >= 32768 else delta
                target = pc + delta
                if target not in graph or after not in graph:
                    return {"exact_prefix_result_flow_proven": False,
                            "reason": "PREFIX_BRANCH_TARGET_UNRESOLVED",
                            "runtime_execution_proven": False}
                if op == 0x38:
                    true_succ, false_succ = after, target
                else:
                    true_succ, false_succ = target, after
        if true_succ is not None and false_succ is not None:
            branch_results.append({
                "branch_pc": pc,
                "true_successor_pc": true_succ,
                "false_successor_pc": false_succ,
                "true_can_reach_kill": reaches_kill(true_succ),
                "false_can_reach_kill": reaches_kill(false_succ),
            })
            continue

        output = set(current)
        if op == 0x01:
            dest, source = (words[0] >> 8) & 15, (words[0] >> 12) & 15
            output.discard(dest)
            if source in current:
                output.add(dest)
        elif op == 0x02:
            dest, source = (words[0] >> 8) & 255, words[1]
            output.discard(dest)
            if source in current:
                output.add(dest)
        elif op == 0x03:
            dest, source = words[1], words[2]
            output.discard(dest)
            if source in current:
                output.add(dest)
        else:
            dest = None
            wide = False
            if op in (0x0A, 0x0B, 0x0C, 0x0D, 0x1A, 0x1B, 0x1C,
                      0x1F, 0x22, 0x2D, 0x2E, 0x2F, 0x30, 0x31,
                      0x44, 0x45, 0x46, 0x47, 0x48, 0x49, 0x4A,
                      0x60, 0x61, 0x62, 0x63, 0x64, 0x65, 0x66,
                      *range(0x90, 0xB0), *range(0xD0, 0xE3), 0xFE, 0xFF):
                dest = (words[0] >> 8) & 255
            elif op in (0x12, 0x20, 0x21, 0x23, *range(0x52, 0x59),
                        *range(0x7B, 0x90), *range(0xB0, 0xD0)):
                dest = (words[0] >> 8) & 15
            elif op in (0x13, 0x14, 0x15, 0x16, 0x17, 0x18, 0x19):
                dest = (words[0] >> 8) & 255
                wide = op in (0x16, 0x17, 0x18, 0x19)
            elif op in (0x04, 0x05, 0x06, 0x07, 0x08, 0x09):
                dest = ((words[0] >> 8) & 15 if op in (0x04, 0x07)
                        else ((words[0] >> 8) & 255 if op in (0x05, 0x08)
                              else words[1]))
                wide = op in (0x04, 0x05, 0x06)
            elif (op in (0x00, *range(0x0E, 0x12), 0x1D, 0x1E,
                         0x24, 0x25, 0x26, 0x27, *range(0x28, 0x2D),
                         *range(0x32, 0x44), *range(0x4B, 0x52),
                         *range(0x59, 0x60), *range(0x67, 0x6E),
                         *range(0x6E, 0x73), *range(0x74, 0x79),
                         *range(0xFA, 0xFE))):
                pass
            else:
                output.clear()
            if dest is not None:
                output.discard(dest)
                if wide:
                    output.discard(dest + 1)

        for dst in graph.get(pc, ()):
            value = frozenset(output)
            if dst not in incoming:
                incoming[dst] = value
                waiting.append(dst)
            else:
                merged = incoming[dst].intersection(value)
                if merged != incoming[dst]:
                    incoming[dst] = merged
                    waiting.append(dst)

    gated = [x for x in branch_results
             if x["true_can_reach_kill"] != x["false_can_reach_kill"]]
    return {
        "exact_prefix_result_flow_proven": bool(branch_results),
        "prefix_result_branch_count_bounded": min(len(branch_results), 30),
        "prefix_result_branch_offsets_bounded": [
            min(x["branch_pc"], MAX_CODE_UNITS) for x in branch_results[:10]],
        "prefix_result_branch_successors_bounded": [
            {"true_successor": min(x["true_successor_pc"], MAX_CODE_UNITS),
             "false_successor": min(x["false_successor_pc"], MAX_CODE_UNITS)}
            for x in branch_results[:10]],
        "kill_gating_branch_count_bounded": min(len(gated), 30),
        "prefix_true_can_reach_kill": any(
            x["true_can_reach_kill"] for x in gated),
        "prefix_false_can_reach_kill": any(
            x["false_can_reach_kill"] for x in gated),
        "prefix_true_only_kill_path": any(
            x["true_can_reach_kill"] and not x["false_can_reach_kill"]
            for x in gated),
        "prefix_false_only_kill_path": any(
            x["false_can_reach_kill"] and not x["true_can_reach_kill"]
            for x in gated),
        "runtime_execution_proven": False,
    }


def trace_branch_condition_source(branch_pc: int, register: int,
                                  instructions: dict, invocations: list) -> dict:
    """Bounded backward slice of one conditional register to its last writer."""
    invoke_by_pc = {pc: method for pc, method in invocations}
    ordered = sorted((pc for pc in instructions if pc < branch_pc), reverse=True)
    current = register
    for pc in ordered:
        op, words, after = instructions[pc]
        dest = None
        if op == 0x01:
            dest = (words[0] >> 8) & 15
            source = (words[0] >> 12) & 15
        elif op == 0x02:
            dest, source = (words[0] >> 8) & 255, words[1]
        elif op == 0x03:
            dest, source = words[1], words[2]
        elif op in (0x07, 0x08, 0x09):
            dest = ((words[0] >> 8) & 15 if op == 0x07 else
                    ((words[0] >> 8) & 255 if op == 0x08 else words[1]))
            source = ((words[0] >> 12) & 15 if op == 0x07 else
                      (words[2] if op == 0x09 else words[1]))
        elif op in (0x04, 0x05, 0x06):
            dest = ((words[0] >> 8) & 15 if op == 0x04 else
                    ((words[0] >> 8) & 255 if op == 0x05 else words[1]))
            if dest == current:
                return {"source_category": "WIDE_REGISTER_WRITE",
                        "definition_code_unit_offset_bounded": min(pc, MAX_CODE_UNITS),
                        "linear_predecessor_trace_only": True}
        elif op in (0x0A, 0x0B, 0x0C, 0x0D):
            dest = (words[0] >> 8) & 255
            if dest == current:
                previous = next((p for p in ordered if p < pc and
                                 instructions[p][2] == pc), None)
                method = invoke_by_pc.get(previous)
                if method:
                    owner, name, _prototype = method
                    categories = {
                        ("Ljava/util/Iterator;", "hasNext"): "ITERATOR_HAS_NEXT",
                        ("Landroid/app/ActivityManager;", "getRunningAppProcesses"):
                            "RUNNING_PROCESS_LIST",
                        ("Landroid/content/Context;", "getPackageName"): "PACKAGE_NAME",
                        ("Lkotlin/text/c;", "r"): "STRING_PREFIX",
                        ("Landroid/content/pm/PackageManager;",
                         "getComponentEnabledSetting"): "COMPONENT_STATE",
                        ("Landroid/os/LocaleList;", "isEmpty"): "LOCALE_EMPTY",
                    }
                    category = categories.get((owner, name), "OTHER_METHOD_RESULT")
                else:
                    category = "MOVE_RESULT_SOURCE_UNKNOWN"
                return {"source_category": category,
                        "definition_code_unit_offset_bounded": min(pc, MAX_CODE_UNITS),
                        "linear_predecessor_trace_only": True}
        elif op == 0x12:
            dest = (words[0] >> 8) & 15
            if dest == current:
                literal = (words[0] >> 12) & 15
                literal = literal - 16 if literal & 8 else literal
                return {"source_category": "CONST_ZERO" if literal == 0 else
                        "CONST_NONZERO",
                        "definition_code_unit_offset_bounded": min(pc, MAX_CODE_UNITS),
                        "linear_predecessor_trace_only": True}
        elif op in (0x13, 0x14, 0x15):
            dest = (words[0] >> 8) & 255
            if dest == current:
                if op == 0x13:
                    literal = words[1] - 65536 if words[1] & 0x8000 else words[1]
                elif op == 0x14:
                    raw = words[1] | (words[2] << 16)
                    literal = raw - 0x100000000 if raw & 0x80000000 else raw
                else:
                    high = words[1]
                    high = high - 65536 if high & 0x8000 else high
                    literal = high << 16
                return {"source_category": "CONST_ZERO" if literal == 0 else
                        "CONST_NONZERO",
                        "definition_code_unit_offset_bounded": min(pc, MAX_CODE_UNITS),
                        "linear_predecessor_trace_only": True}
        else:
            if op in (0x1A, 0x1B, 0x1C, 0x1F, 0x22,
                      *range(0x2D, 0x32), *range(0x44, 0x4B),
                      *range(0x60, 0x67), *range(0x90, 0xB0),
                      *range(0xD0, 0xE3), 0xFE, 0xFF):
                dest = (words[0] >> 8) & 255
            elif op in (0x20, 0x21, 0x23, *range(0x52, 0x59),
                        *range(0x7B, 0x90), *range(0xB0, 0xD0)):
                dest = (words[0] >> 8) & 15
            if dest == current:
                if 0x44 <= op <= 0x4A:
                    category = "ARRAY_READ"
                elif 0x52 <= op <= 0x66:
                    category = "FIELD_READ"
                elif 0x90 <= op <= 0xE2:
                    category = "ARITHMETIC_OR_CONVERSION"
                elif op in (0x20, 0x21, 0x23):
                    category = "COMPUTED_VALUE"
                else:
                    category = "OTHER_REGISTER_WRITE"
                return {"source_category": category,
                        "definition_code_unit_offset_bounded": min(pc, MAX_CODE_UNITS),
                        "linear_predecessor_trace_only": True}
        if dest == current and op in (0x01, 0x02, 0x03, 0x07, 0x08, 0x09):
            current = source
    return {"source_category": "ENTRY_OR_UNRESOLVED",
            "definition_code_unit_offset_bounded": 0,
            "linear_predecessor_trace_only": True}


def guard_path_evidence(dex, code_off: int) -> dict:
    """Only CFG edges and public method families. No string operands or bypass.

    Positive branch reachability means the program has a possible path to
    self-termination, not proof that the observed runtime took that path or
    proof of WHY it did so.
    """
    dex.bounds(code_off, 16)
    count = dex.u32(code_off + 12)
    if count > MAX_CODE_UNITS:
        raise DexError("Target CFG too large")
    start = code_off + 16
    dex.bounds(start, count * 2)
    ops, succ, instructions = {}, {}, {}
    pc = 0
    while pc < count:
        word = dex.u16(start + pc * 2)
        op = word & 255
        width = (payload_width(dex, start, count, pc, word >> 8)
                 if op == 0 else OP_WIDTH.get(op))
        if width is None or pc + width > count:
            raise DexError("Invalid CFG instruction boundary")
        ops[pc] = op
        words = tuple(dex.u16(start + (pc + k) * 2) for k in range(width))
        after = pc + width
        instructions[pc] = (op, words, after)
        destinations = [after] if after < count else []
        if 0x32 <= op <= 0x3D:
            delta = dex.u16(start + (pc + 1) * 2)
            if delta >= 0x8000:
                delta -= 0x10000
            destinations.append(pc + delta)
        elif op == 0x28:
            delta = word >> 8
            if delta >= 128:
                delta -= 256
            destinations = [pc + delta]
        elif op == 0x29:
            delta = dex.u16(start + (pc + 1) * 2)
            if delta >= 32768:
                delta -= 65536
            destinations = [pc + delta]
        elif op == 0x2A:
            delta = dex.u32(start + (pc + 1) * 2)
            if delta >= 0x80000000:
                delta -= 0x100000000
            destinations = [pc + delta]
        elif op in (0x2B, 0x2C):
            offset = dex.u32(start + (pc + 1) * 2)
            if offset >= 0x80000000:
                offset -= 0x100000000
            payload = pc + offset
            if payload < 0 or payload >= count:
                raise DexError("Switch payload out of bounds")
            marker = dex.u16(start + payload * 2)
            size = dex.u16(start + (payload + 1) * 2)
            if (marker != (0x0100 if op == 0x2B else 0x0200)
                    or size > 4096):
                raise DexError("Unexpected switch payload")
            first_target = payload + (4 if op == 0x2B else 2 + 2 * size)
            for n in range(size):
                offset_word = dex.u32(start + (first_target + 2 * n) * 2)
                if offset_word >= 0x80000000:
                    offset_word -= 0x100000000
                destinations.append(pc + offset_word)
        elif (op in range(0x0E, 0x12) or op == 0x27
              or (op == 0 and (word >> 8) != 0)):
            destinations = []
        succ[pc] = destinations
        pc = after
    for destinations in succ.values():
        for target in destinations:
            if target not in ops:
                raise DexError("Malformed control-flow edge")
    invocations = [(pc, dex.method(idx))
                   for idx, pc, _ in invoked_method_indexes(dex, code_off)]
    kills = [pc for pc, method in invocations if method == (
        "Landroid/os/Process;", "killProcess", "(I)V")]
    exits = [pc for pc, method in invocations if method == (
        "Ljava/lang/System;", "exit", "(I)V")]
    process_api = [pc for pc, m in invocations if m[:2] == (
        "Landroid/app/ActivityManager;", "getRunningAppProcesses")]
    package_api = [pc for pc, m in invocations if m[:2] == (
        "Landroid/content/Context;", "getPackageName")]
    kotlin_prefix = [pc for pc, m in invocations if m == (
        "Lkotlin/text/c;", "r", "(Ljava/lang/String;Ljava/lang/String;Z)Z")]
    kill_pc = kills[0] if kills else None
    def reaches(frm: int, dest: int) -> bool:
        seen, stack = set(), [frm]
        while stack:
            x = stack.pop()
            if x == dest:
                return True
            if x in seen:
                continue
            seen.add(x)
            stack.extend(succ[x])
        return False
    gated = []
    gated_evidence = []
    branch_names = {
        0x32: "IF_EQ", 0x33: "IF_NE", 0x34: "IF_LT", 0x35: "IF_GE",
        0x36: "IF_GT", 0x37: "IF_LE", 0x38: "IF_EQZ", 0x39: "IF_NEZ",
        0x3A: "IF_LTZ", 0x3B: "IF_GEZ", 0x3C: "IF_GTZ", 0x3D: "IF_LEZ",
    }
    if kill_pc is not None:
        for branch, op in ops.items():
            if not 0x32 <= op <= 0x3D or branch >= kill_pc:
                continue
            options = [reaches(arm, kill_pc) for arm in succ[branch]]
            if len(options) == 2 and options[0] != options[1]:
                gated.append(branch)
                tested_register = ((words[0] >> 8) & 255 if op >= 0x38
                                   else (words[0] >> 8) & 15)
                source = trace_branch_condition_source(
                    branch, tested_register, instructions, invocations)
                gated_evidence.append({
                    "code_unit_offset_bounded": min(branch, MAX_CODE_UNITS),
                    "branch_kind": branch_names[op],
                    "tested_register_slot_bounded": min(tested_register, 255),
                    "condition_source_category": source["source_category"],
                    "condition_definition_offset_bounded":
                        source["definition_code_unit_offset_bounded"],
                    "condition_trace_linear_only": True,
                    "exact_guard_branch_dataflow": exact_kill_guard_state(
                        dex, code_off, branch, kill_pc,
                        validated_instructions=instructions,
                        validated_edges=succ),
                    "fallthrough_can_reach_kill": options[0],
                    "taken_can_reach_kill": options[1],
                })
    prefix_flow = prefix_result_kill_flow(
        kotlin_prefix[0] if kotlin_prefix else -1, kill_pc,
        instructions, succ, dex.u16(code_off + 6))
    prefix_offsets = set(prefix_flow.get("prefix_result_branch_offsets_bounded", ()))
    prefix_before_guard = bool(
        kill_pc is not None and kotlin_prefix and
        any(p < branch < kill_pc and branch - p <= 18
            for p in kotlin_prefix for branch in gated)
    )
    # The obfuscator merges multiple Runnable operations behind an integer
    # switch. Enumerate exact case keys and graph reachability, not literals,
    # runtime operands, package values, signature checks or vendor code.
    switch_routes = []
    for branch, kind in ops.items():
        if kind not in (0x2B, 0x2C) or len(switch_routes) >= 4:
            continue
        offset = dex.u32(start + (branch + 1) * 2)
        if offset >= 0x80000000:
            offset -= 0x100000000
        payload = branch + offset
        size = dex.u16(start + (payload + 1) * 2)
        if size > 128 or size + 1 != len(succ[branch]):
            raise DexError("Unexpected switch graph case count")
        if kind == 0x2B:
            first_key = dex.u32(start + (payload + 2) * 2)
            if first_key >= 0x80000000:
                first_key -= 0x100000000
            keys = [first_key + n for n in range(size)]
        else:
            keys = [dex.u32(start + (payload + 2 + n * 2) * 2)
                    for n in range(size)]
            keys = [x if x < 0x80000000 else x - 0x100000000
                    for x in keys]
        switch_routes.append({
            "switch_code_unit_bounded": min(branch, MAX_CODE_UNITS),
            "default_can_reach_kill": bool(
                kill_pc is not None and reaches(succ[branch][0], kill_pc)),
            "case_routes": [
                {"case": key if -16 <= key <= 16 else "OTHER",
                 "can_reach_kill": bool(
                     kill_pc is not None and reaches(succ[branch][n + 1], kill_pc))}
                for n, key in enumerate(keys)
            ],
            "cases_bounded": size,
            "static_graph_only": True,
        })
    return {
        "kill_process_invocations": min(len(kills), 4),
        "system_exit_invocations": min(len(exits), 4),
        "control_flow_guarding_kill_count_bounded": min(len(gated), 100),
        "prefix_comparison_precedes_one_guard_to_kill": prefix_before_guard,
        "prefix_boolean_kill_flow": prefix_flow,
        "prefix_result_branch_is_kill_gating_branch": any(
            x in gated for x in prefix_offsets),
        "control_flow_guarding_kill_sites_bounded": gated_evidence[:10],
        "running_process_enumeration_precedes_kill": bool(
            kill_pc is not None and any(pc < kill_pc for pc in process_api)),
        "package_name_lookup_precedes_kill": bool(
            kill_pc is not None and any(pc < kill_pc for pc in package_api)),
        "all_cfg_edges_well_formed": True,
        "switch_case_kill_reachability": switch_routes,
        "no_string_operands_or_process_names_exposed": True,
        "branch_feasibility_not_runtime_causality": True,
    }

def audit_dex(data: bytes) -> dict:
    dex = Dex(data)
    target_idx = {i for i in range(dex.method_count) if dex.method(i) == TARGET}
    constructor_idx = {i for i in range(dex.method_count)
                       if dex.method(i)[0] == TARGET[0]
                       and dex.method(i)[1] == "<init>"}
    report = {
        "target_definitions": 0,
        "target_invocations": [],
        "target_control_flow": [],
        "exit_guard_path_evidence": [],
        "incoming_constructor_sites": [],
        "incoming_direct_run_sites": [],
        "other_xx0_method_defs_bounded": 0,
        "methods_scanned_bounded": 0,
        "scan_complete": True,
    }
    for idx, code in method_definitions(dex):
        meta = dex.method(idx)
        report["methods_scanned_bounded"] += 1
        is_target = meta == TARGET
        if meta[0] == TARGET[0] and not is_target:
            report["other_xx0_method_defs_bounded"] += 1
        if is_target:
            report["target_definitions"] += 1
            report["target_control_flow"].append(control_flow_shape(dex, code))
            report["exit_guard_path_evidence"].append(guard_path_evidence(dex, code))
        for called, pc, op in invoked_method_indexes(dex, code):
            callee = dex.method(called)
            if is_target and len(report["target_invocations"]) < 55:
                safe = safe_method_meta(callee)
                if safe is not None:
                    report["target_invocations"].append({
                        **safe,
                        "direct_exit_target": callee in EXIT_TARGETS,
                        "code_unit_offset_bounded": min(pc, MAX_CODE_UNITS),
                    })
            if (called in constructor_idx
                    and len(report["incoming_constructor_sites"]) < 35):
                safe = safe_method_meta(meta)
                if safe:
                    report["incoming_constructor_sites"].append(safe)
            if (called in target_idx
                    and len(report["incoming_direct_run_sites"]) < 35):
                safe = safe_method_meta(meta)
                if safe:
                    report["incoming_direct_run_sites"].append(safe)
    report["methods_scanned_bounded"] = min(report["methods_scanned_bounded"], 500000)
    report["other_xx0_method_defs_bounded"] = min(report["other_xx0_method_defs_bounded"], 100)
    report["scan_complete"] = True
    return report


def run() -> dict:
    if os.getenv("GITHUB_ACTIONS") != "true":
        raise ValueError("SIGNED_XX0_AUDIT_EPHEMERAL_CI_ONLY")
    with tempfile.TemporaryDirectory(prefix="celikom-xx0-signed-audit-") as temp:
        directory = Path(temp)
        archive = directory / "original.xapk"
        size, digest = exact.gpr.download(archive)
        if size != 60433885 or digest != exact.ARCHIVE_SHA:
            raise ValueError("PINNED_SIGNED_HOST_DIGEST_CHANGED")
        parts = exact.gpr.split_apks(archive, directory)
        if len(parts) != 5:
            raise ValueError("PUBLISHER_SPLIT_COUNT_INVALID")
        exact.gpr.inspect_publisher(parts)
        segments = []
        dex_count = 0
        for apk in parts:
            with zipfile.ZipFile(apk) as z:
                for name in sorted(z.namelist()):
                    if (name.startswith("classes") and name.endswith(".dex")
                            and "/" not in name):
                        dex_count += 1
                        segments.append(audit_dex(z.read(name)))
        if dex_count != 6 or sum(s["target_definitions"] for s in segments) != 1:
            raise ValueError("SIGNED_XX0_EXACT_ONE_BODY_EXPECTED")
        target = next(s for s in segments if s["target_definitions"])
        return {
            "verdict": "SIGNED_XX0_RUN_CONTROL_FLOW_AUDITED_NOT_RUNTIME_CAUSE",
            "signed_host": "2026.10.3 #170gpr",
            "original_signed_dex_count": dex_count,
            "exact_xx0_run_definition_count": 1,
            "xx0_run_control_flow": target["target_control_flow"][0],
            "xx0_guard_path_evidence": target["exit_guard_path_evidence"][0],
            "xx0_run_direct_invokes": target["target_invocations"],
            "xx0_constructor_callers": [x for s in segments
                                       for x in s["incoming_constructor_sites"]][:35],
            "xx0_run_direct_callers": [x for s in segments
                                     for x in s["incoming_direct_run_sites"]][:35],
            "direct_xx0_constructors_bounded": min(
                sum(len(s["incoming_constructor_sites"]) for s in segments), 100),
            "direct_xx0_run_calls_bounded": min(
                sum(len(s["incoming_direct_run_sites"]) for s in segments), 100),
            "no_private_method_values_or_literals_exposed": True,
            "publisher_issuer_signature_touched": False,
            "clone_runtime_modified": False,
            "lspatch_sigbypass_or_passthrough_changed": False,
            "third_party_apk_or_dex_uploaded": False,
            "user_phone_touched": False,
            "runtime_exit_caller_independently_observed": "STATIC_RUN_B",
            "runtime_failure_condition_not_proven": True,
        }


if __name__ == "__main__":
    try:
        print(json.dumps(run(), sort_keys=True))
    except (ValueError, DexError, OSError, zipfile.BadZipFile) as err:
        label = str(err)
        if label not in (
                "SIGNED_XX0_AUDIT_EPHEMERAL_CI_ONLY",
                "PINNED_SIGNED_HOST_DIGEST_CHANGED",
                "PUBLISHER_SPLIT_COUNT_INVALID",
                "SIGNED_XX0_EXACT_ONE_BODY_EXPECTED"):
            label = "SIGNED_XX0_UNKNOWN_LAB_FAILURE"
        print(json.dumps({"verdict": "SIGNED_XX0_AUDIT_BLOCKED", "reason": label,
                          "vendor_artifact_uploaded": False}))
        sys.exit(2)
