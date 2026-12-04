#!/usr/bin/env python3
"""Read-only signed #170gpr Kotlin coroutine j() CFG audit for observed xx0 case2.

The original, unmodified issuer-signed host DEX is downloaded and verified
inside an ephemeral CI runner. No vendor bytes, strings, exception texts,
credentials, signature controls or rewritten APKs leave the runner.
"""
from __future__ import annotations

from collections import deque

import json
import os
import sys
import tempfile
import zipfile
from pathlib import Path

HERE = Path(__file__).resolve().parent
sys.path.insert(0, str(HERE.parents[1] / "tools" / "android-native-gate1"))
import clone_native_splits_ephemeral as exact
from inspect_android_host import Dex, DexError
from trace_native_callers import (
    OP_WIDTH, payload_width, method_definitions, invoked_method_indexes,
)
from ci.a1_exit_arg_dataflow import (
    exact_constructor_mode, _exception_edges, _decode, _transfer,
)

TARGET = ("Lhi2;", "j", "(Ljava/lang/Object;)Ljava/lang/Object;")
XX0_CTOR = ("Lxx0;", "<init>", "(Landroid/content/Context;I)V")
HANDLER_POST = ("Landroid/os/Handler;", "post", "(Ljava/lang/Runnable;)Z")
ILLEGAL_STATE = ("Ljava/lang/IllegalStateException;", "<init>",
                 "(Ljava/lang/String;)V")


def signed32(n: int) -> int:
    return n - (1 << 32) if n & (1 << 31) else n


def valid_cfg(dex, off: int):
    dex.bounds(off, 16)
    count = dex.u32(off + 12)
    if count > 100000:
        raise DexError("Oversize coroutine")
    start = off + 16
    dex.bounds(start, count * 2)
    opcodes, nexts, switches, instructions = {}, {}, [], {}
    pc = 0
    while pc < count:
        word = dex.u16(start + pc * 2)
        op = word & 0xff
        width = (payload_width(dex, start, count, pc, word >> 8)
                 if op == 0 else OP_WIDTH.get(op))
        if width is None or width < 1 or pc + width > count:
            raise DexError("Invalid coroutine instruction")
        opcodes[pc] = op
        words = tuple(dex.u16(start + (pc + k) * 2) for k in range(width))
        after = pc + width
        instructions[pc] = (op, words, after)
        next_pc = [after] if after < count else []
        if 0x32 <= op <= 0x3D:
            n = dex.u16(start + (pc + 1) * 2)
            delta = n - 65536 if n & 0x8000 else n
            next_pc.append(pc + delta)
        elif op in (0x28, 0x29, 0x2A):
            if op == 0x28:
                n = (word >> 8) & 255
                delta = n - 256 if n & 128 else n
            elif op == 0x29:
                n = dex.u16(start + (pc + 1) * 2)
                delta = n - 65536 if n & 32768 else n
            else:
                delta = signed32(dex.u32(start + (pc + 1) * 2))
            next_pc = [pc + delta]
        elif op in (0x2B, 0x2C):
            payload = pc + signed32(dex.u32(start + (pc + 1) * 2))
            if payload < 0 or payload + 2 > count:
                raise DexError("Bad coroutine switch payload")
            marker = dex.u16(start + payload * 2)
            n = dex.u16(start + (payload + 1) * 2)
            if (marker != (0x0100 if op == 0x2B else 0x0200)
                    or n > 100):
                raise DexError("Invalid coroutine switch size")
            if op == 0x2B:
                startkey = signed32(dex.u32(start + (payload + 2) * 2))
                keys = [startkey + k for k in range(n)]
                target_base = payload + 4
            else:
                keys = [signed32(dex.u32(start + (payload + 2 + 2*k)*2))
                        for k in range(n)]
                target_base = payload + 2 + n*2
            arms = []
            for k, key in enumerate(keys):
                delta = signed32(dex.u32(start + (target_base + 2*k)*2))
                target = pc + delta
                next_pc.append(target)
                arms.append((key, target))
            switches.append({"at": pc, "default": next_pc[0], "arms": arms})
        elif 0x0E <= op <= 0x11 or op == 0x27 or (
                op == 0 and (word >> 8) != 0):
            next_pc = []
        nexts[pc] = next_pc
        pc = after
    exceptional = _exception_edges(
        dex, off, count, dex.u16(off + 6), instructions)
    for source_pc, handlers in exceptional.items():
        for handler in handlers:
            if handler not in nexts[source_pc]:
                nexts[source_pc].append(handler)
    for links in nexts.values():
        for target in links:
            if target not in opcodes:
                raise DexError("Coroutine graph target not aligned")
    return opcodes, nexts, switches


def reachable(edges: dict[int, list[int]], start: int, goal: int,
              excluded: int | None = None) -> bool:
    if start not in edges or goal not in edges:
        return False
    seen = set()
    stack = [start]
    while stack:
        pc = stack.pop()
        if pc == excluded or pc in seen:
            continue
        if pc == goal:
            return True
        seen.add(pc)
        stack.extend(edges[pc])
    return False



def exception_object_throw_flow(dex, code_off: int, mode2_pc: int) -> dict:
    """Track only the IllegalStateException receiver object to a DEX throw.

    This proves object identity through moves and fail-closed register writes;
    it does not infer that the branch executes on a real device.
    """
    try:
        registers, instructions, normal_edges, exceptional = _decode(dex, code_off)
        successors = {pc: list(edges) for pc, edges in normal_edges.items()}
        for pc, handlers in exceptional.items():
            successors[pc].extend(x for x in handlers if x not in successors[pc])
        ctor_sites = [
            (pc, opcode) for index, pc, opcode in
            invoked_method_indexes(dex, code_off)
            if dex.method(index) == ILLEGAL_STATE
        ]
        if len(ctor_sites) != 1:
            return {"same_exception_object_flow_proven": False,
                    "reason": "ILLEGAL_STATE_CTOR_NOT_UNIQUE",
                    "runtime_throw_proven": False}
        ctor_pc, ctor_opcode = ctor_sites[0]
        if ctor_opcode not in (0x70, 0x76):
            return {"same_exception_object_flow_proven": False,
                    "reason": "UNSUPPORTED_CONSTRUCTOR_INVOKE",
                    "runtime_throw_proven": False}
        first = instructions[ctor_pc][1][0]
        if ctor_opcode == 0x70:
            argc = (first >> 12) & 15
            packed = instructions[ctor_pc][1][2]
            registers_used = [
                (packed >> (4 * n)) & 15 for n in range(4)
            ] + [(first >> 8) & 15]
            call_regs = registers_used[:argc]
        else:
            argc = (first >> 8) & 255
            first_reg = instructions[ctor_pc][1][2]
            call_regs = list(range(first_reg, first_reg + argc))
        if len(call_regs) != 2 or call_regs[0] >= registers:
            return {"same_exception_object_flow_proven": False,
                    "reason": "ILLEGAL_STATE_RECEIVER_UNRESOLVED",
                    "runtime_throw_proven": False}
        receiver = call_regs[0]
        unknown = (None,) * registers
        incoming = {0: unknown}
        waiting = deque([0])
        iterations = 0
        while waiting:
            iterations += 1
            if iterations > 300000:
                return {"same_exception_object_flow_proven": False,
                        "reason": "OBJECT_FLOW_BUDGET",
                        "runtime_throw_proven": False}
            pc = waiting.popleft()
            op, words, _after = instructions[pc]
            state = incoming[pc]
            out = list(_transfer(state, op, words, registers))
            if op == 0x22:
                type_index = words[1]
                if dex.descriptor(type_index) == ILLEGAL_STATE[0]:
                    dest = (words[0] >> 8) & 255
                    if dest >= registers:
                        raise ValueError("REGISTER_OUT_OF_BOUNDS")
                    out[dest] = pc
            normal = successors.get(pc, ())
            for dst in normal:
                value = tuple(out)
                if dst not in incoming:
                    incoming[dst] = value
                    waiting.append(dst)
                else:
                    old = incoming[dst]
                    merged = tuple(v if v == old[i] else None
                                   for i, v in enumerate(value))
                    if merged != old:
                        incoming[dst] = merged
                        waiting.append(dst)
            # Every exception edge loses prior object identity.
            for dst in exceptional.get(pc, ()):
                if dst not in incoming:
                    incoming[dst] = unknown
                    waiting.append(dst)
                else:
                    old = incoming[dst]
                    merged = tuple(None for _ in old)
                    if merged != old:
                        incoming[dst] = merged
                        waiting.append(dst)
        if ctor_pc not in incoming:
            return {"same_exception_object_flow_proven": False,
                    "reason": "ILLEGAL_STATE_CTOR_UNREACHABLE",
                    "runtime_throw_proven": False}
        token = incoming[ctor_pc][receiver]
        if token is None:
            return {"same_exception_object_flow_proven": False,
                    "reason": "ILLEGAL_STATE_RECEIVER_IDENTITY_UNKNOWN",
                    "runtime_throw_proven": False}
        throw_sites = []
        returned = False
        for pc, (op, words, _after) in instructions.items():
            if pc not in incoming:
                continue
            if op == 0x27:
                throw_reg = (words[0] >> 8) & 255
                if throw_reg < registers and incoming[pc][throw_reg] == token:
                    throw_sites.append(pc)
            elif op == 0x11:
                return_reg = (words[0] >> 8) & 255
                returned |= return_reg < registers and incoming[pc][return_reg] == token

        def invoke_registers(opcode: int, words: tuple[int, ...]) -> list[int]:
            first_word = words[0]
            if opcode in (0x70, 0x71, 0x72):
                argc = (first_word >> 12) & 15
                packed = words[2]
                all_regs = [(packed >> (4 * n)) & 15 for n in range(4)]
                all_regs.append((first_word >> 8) & 15)
                return all_regs[:argc]
            if opcode in (0x74, 0x75, 0x76, 0x77, 0x78):
                argc = (first_word >> 8) & 255
                first_reg = words[2]
                return list(range(first_reg, first_reg + argc))
            return []

        use_categories = []
        owner_families = []
        for method_index, pc, opcode in invoked_method_indexes(dex, code_off):
            if pc == ctor_pc or pc not in incoming or pc not in instructions:
                continue
            regs_used = invoke_registers(opcode, instructions[pc][1])
            if not any(reg < registers and incoming[pc][reg] == token
                       for reg in regs_used):
                continue
            owner, name, prototype = dex.method(method_index)
            if owner.startswith(("Lru/yandex/passport/", "Lcom/yandex/passport/")):
                owner_family = "PASSPORT_API"
            elif owner.startswith(("Lru/yandex/music/", "Lcom/yandex/music/")):
                owner_family = "YANDEX_MUSIC_INTERNAL"
            elif owner.startswith("Lcom/yandex/"):
                owner_family = "YANDEX_PLATFORM"
            elif owner.startswith("Lkotlin/"):
                owner_family = "KOTLIN_RUNTIME"
            elif owner.startswith("Landroid/"):
                owner_family = "ANDROID_PLATFORM"
            elif owner.startswith("Ljava/"):
                owner_family = "JAVA_PLATFORM"
            else:
                owner_family = "OBFUSCATED_OR_OTHER"
            owner_families.append(owner_family)
            if owner == "Lkotlin/ResultKt;" and name == "createFailure":
                category = "KOTLIN_RESULT_FAILURE"
            elif owner == "Lkotlin/ResultKt;" and name == "throwOnFailure":
                category = "KOTLIN_THROW_CHECK"
            elif owner == "Lkotlin/coroutines/Continuation;" and name == "resumeWith":
                category = "COROUTINE_RESUME"
            elif owner == "Landroid/os/Handler;" and name in ("post", "postDelayed"):
                category = "HANDLER_SCHEDULE"
            elif name in ("invoke", "invokeSuspend"):
                category = "COROUTINE_INVOKE"
            elif "Ljava/lang/Throwable;" in prototype or "Ljava/lang/Exception;" in prototype:
                category = "THROWABLE_CONSUMER"
            else:
                category = owner_family
            use_categories.append(category)

        prior_throw_sites = [
            pc for pc in throw_sites
            if pc < mode2_pc and reachable(successors, ctor_pc, pc)
        ]
        return {
            "same_exception_object_flow_proven": True,
            "exception_object_thrown_anywhere": bool(throw_sites),
            "same_exception_object_throw_sites_bounded": min(len(throw_sites), 20),
            "same_exception_object_throw_before_mode2_bounded":
                min(len(prior_throw_sites), 20),
            "exception_object_returned": returned,
            "exception_object_invoke_use_categories": sorted(set(use_categories)),
            "exception_object_invoke_owner_families": sorted(set(owner_families)),
            "exception_object_invoke_uses_bounded": min(len(use_categories), 20),
            "mode2_path_reachable_after_exception_ctor":
                reachable(successors, ctor_pc, mode2_pc),
            "exception_throw_and_mode2_both_reachable":
                bool(prior_throw_sites) and reachable(successors, ctor_pc, mode2_pc),
            "runtime_throw_proven": False,
        }
    except (ValueError, IndexError, TypeError, KeyError, OverflowError):
        return {"same_exception_object_flow_proven": False,
                "reason": "OBJECT_FLOW_UNSUPPORTED_OR_UNSAFE",
                "runtime_throw_proven": False}


def nearby_error_literal_categories(dex, off: int, exception_pc: int) -> dict:
    """Inspect only local const-string instructions, report predefined enums.

    No user/account/source literal can escape the signed-only temporary runner.
    This is lexical context only: DEX register flow / exception throwing
    cannot be inferred from nearby literal tokens.
    """
    code_units = dex.u32(off + 12)
    start = off + 16
    pc = 0
    hints = set()
    direct_literal_count = 0
    while pc < exception_pc and pc < code_units:
        word = dex.u16(start + pc*2)
        op = word & 255
        width = (payload_width(dex, start, code_units, pc, word >> 8)
                 if op == 0 else OP_WIDTH.get(op))
        if width is None or pc + width > code_units:
            raise DexError("Invalid literal instruction width")
        if exception_pc - pc <= 40 and op in (0x1A, 0x1B):
            idx = (dex.u16(start + (pc+1)*2) if op == 0x1A
                   else dex.u32(start + (pc+1)*2))
            value = dex.string(idx).casefold()[:500]
            direct_literal_count += 1
            groups = (
                ("SIGNATURE_OR_CERT", ("signature", "signing", "certificate", "sha256")),
                ("ACCOUNT_AUTH", ("passport", "auth", "account", "credential", "login", "token")),
                ("PACKAGE_OR_PROCESS", ("package", "process", "component", "restart")),
                ("LOCALE", ("locale", "language", "translation")),
                ("PERMISSION", ("permission", "denied", "grant")),
                ("INIT_FAILURE", ("initializ", "invalid state", "failed", "failure")),
            )
            for label, keys in groups:
                if any(key in value for key in keys):
                    hints.add(label)
        pc += width
    return {
        "direct_const_string_sites_near_exception_bounded":
            min(direct_literal_count, 20),
        "allowlisted_lexical_hints_only": sorted(hints),
        "string_contents_never_exported": True,
        "this_does_not_prove_exception_message": True,
    }


def inspect_one(dex, code_off: int) -> dict:
    opcodes, edges, switches = valid_cfg(dex, code_off)
    direct = [(pc, dex.method(index), opcode)
              for index, pc, opcode in invoked_method_indexes(dex, code_off)]
    ctor_sites = [(pc, opcode) for pc, method, opcode in direct
                  if method == XX0_CTOR]
    post_sites = [pc for pc, method, _ in direct if method == HANDLER_POST]
    illegal_sites = [pc for pc, method, _ in direct if method == ILLEGAL_STATE]
    if len(ctor_sites) != 1 or len(post_sites) < 1:
        raise DexError("Unexpected signed coroutine signature")
    target, constructor_opcode = ctor_sites[0]
    exact_mode = exact_constructor_mode(
        dex, code_off, target, constructor_opcode)
    required = lambda pos: not reachable(edges, 0, target, excluded=pos)
    branches = [
        {"at": pc, "one_arm_reaches_ctor": True}
        for pc, op in opcodes.items()
        if pc < target and 0x32 <= op <= 0x3D
        and len(edges[pc]) == 2
        and reachable(edges, edges[pc][0], target)
            != reachable(edges, edges[pc][1], target)
    ]
    switch_report = []
    for sw in switches[:4]:
        switch_report.append({
            "code_unit_bounded": min(sw["at"], 100000),
            "default_can_reach_mode2_ctor":
                reachable(edges, sw["default"], target),
            "case_routes": [{
                "case": key if -16 <= key <= 16 else "OUT_OF_RANGE",
                "can_reach_mode2_ctor": reachable(edges, dest, target),
            } for key, dest in sw["arms"][:32]],
            "switch_args_not_exported": True,
        })
    categories = (
        ("handler_post", lambda v: v == HANDLER_POST),
        ("illegal_state_ctor", lambda v: v == ILLEGAL_STATE),
        ("package_name_read", lambda v: v[:2] == (
            "Landroid/content/Context;", "getPackageName")),
        ("androidx_locales", lambda v: v[0].startswith("Landroidx/core/app/")),
        ("yandex_plus_locale", lambda v: v[0].startswith(
            "Lcom/yandex/plus/core/locale/")),
        ("passport", lambda v: v[0].startswith("Lcom/yandex/passport/")),
    )
    call_kinds = {}
    for name, match in categories:
        sites = [pc for pc, method, _ in direct if match(method)]
        call_kinds[name] = {
            "total_calls_bounded": min(len(sites), 200),
            "on_some_entry_to_mode2_path": any(
                pc <= target and reachable(edges, 0, pc)
                and reachable(edges, pc, target)
                for pc in sites),
            "must_pass_some_callsite_to_reach_ctor": any(
                pc < target and required(pc) for pc in sites),
            "immediately_before_ctor_bounded": any(
                0 <= target - pc <= 20 for pc in sites),
        }
    return {
        "method_code_units_bounded": min(dex.u32(code_off + 12), 100000),
        "has_exact_mode2_ctor": True,
        "exact_constructor_mode_argument": exact_mode,
        "illegal_state_object_throw_flow":
            exception_object_throw_flow(dex, code_off, target),
        "catch_handler_edges_included": True,
        "handler_post_sites_bounded": min(len(post_sites), 10),
        "illegal_state_ctor_sites_bounded": min(len(illegal_sites), 10),
        "nearby_exception_literal_hints":
            nearby_error_literal_categories(dex, code_off, illegal_sites[0])
            if illegal_sites else {"none": True},
        "illegal_state_ctor_dominates_mode2_creation": any(
            pc < target and required(pc) for pc in illegal_sites),
        "guards_separating_mode2_creation_count_bounded": min(len(branches), 100),
        "switch_case_reachability": switch_report,
        "bounded_call_families": call_kinds,
        "CFG_includes_conservative_catch_edges": True,
        "runtime_execution_not_proven": True,
        "runtime_cause_not_inferred": True,
    }


def run() -> dict:
    if os.getenv("GITHUB_ACTIONS") != "true":
        raise ValueError("CI_SIGNED_ONLY")
    with tempfile.TemporaryDirectory(prefix="celikom-hi2-cfg-") as tmp:
        path = Path(tmp)
        archive = path / "original.xapk"
        size, sha = exact.gpr.download(archive)
        if size != 60433885 or sha != exact.ARCHIVE_SHA:
            raise ValueError("PUBLISHER_SIGNED_HOST_DRIFT")
        splits = exact.gpr.split_apks(archive, path)
        if len(splits) != 5:
            raise ValueError("SPLIT_COUNT_CHANGED")
        exact.gpr.inspect_publisher(splits)
        records, found, dex_count = [], 0, 0
        for apk in splits:
            with zipfile.ZipFile(apk) as z:
                for name in sorted(z.namelist()):
                    if name.startswith("classes") and name.endswith(".dex") and "/" not in name:
                        dex_count += 1
                        dex = Dex(z.read(name))
                        for idx, off in method_definitions(dex):
                            if dex.method(idx) == TARGET:
                                found += 1
                                records.append(inspect_one(dex, off))
        if dex_count != 6 or found != 1:
            raise ValueError("EXACT_SIGNED_METHOD_NOT_FOUND")
        return {
            "verdict": "SIGNED_HI2_MODE2_CFG_STATIC_ONLY",
            "signed_original_dex_count": dex_count,
            "exact_method_count": found,
            "mode2_creator_cfg": records[0],
            "runtime_mode2_execution_proven_by_this_static_audit": False,
            "runtime_execution_not_proven_by_this_static_audit": True,
            "no_binary_or_private_strings_uploaded": True,
            "publisher_signed_app_untouched": True,
            "security_policies_unchanged": True,
            "consumer_application_released": False,
        }


if __name__ == "__main__":
    try:
        print(json.dumps(run(), sort_keys=True))
    except (DexError, ValueError, zipfile.BadZipFile, OSError):
        print(json.dumps({"verdict": "SIGNED_HI2_CFG_AUDIT_BLOCKED",
                          "no_original_uploaded": True}))
        sys.exit(2)
