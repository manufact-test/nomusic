"""Fail-closed ordinary/exceptional CFG constant analysis for a DEX exit guard.

The result exposes only a signedness category and the branch direction. No
vendor bytecode, register values, account strings or private data are emitted.
This is static feasibility, not evidence that a branch executes at runtime.
"""
from __future__ import annotations
from collections import deque
from a1_exit_arg_dataflow import _decode, _transfer

MAX_VISITS = 300_000


def _branch_taken(op: int, words: tuple, state: tuple) -> bool | None:
    try:
        if 0x32 <= op <= 0x37:
            a = (words[0] >> 8) & 15
            b = (words[0] >> 12) & 15
            x, y = state[a], state[b]
            if x is None or y is None:
                return None
            if op == 0x32:
                return x == y
            if op == 0x33:
                return x != y
            if op == 0x34:
                return x < y
            if op == 0x35:
                return x >= y
            if op == 0x36:
                return x > y
            return x <= y
        if 0x38 <= op <= 0x3d:
            a = (words[0] >> 8) & 255
            x = state[a]
            if x is None:
                return None
            if op == 0x38:
                return x == 0
            if op == 0x39:
                return x != 0
            if op == 0x3a:
                return x < 0
            if op == 0x3b:
                return x >= 0
            if op == 0x3c:
                return x > 0
            return x <= 0
    except IndexError:
        pass
    return None


def exact_kill_guard_state(dex, code_off: int, guard_pc: int,
                           kill_pc: int, *, validated_instructions=None,
                           validated_edges=None) -> dict:
    def unproven(reason: str):
        return {
            "exact_guard_signedness": "NOT_PROVEN",
            "guard_branch_direction": "NOT_PROVEN",
            "guard_branch_can_reach_kill": "NOT_PROVEN",
            "reason": reason,
            "runtime_execution_proven": False,
        }
    stage = "DECODE"
    try:
        if validated_instructions is None or validated_edges is None:
            regs, instructions, edges, exception_edges = _decode(dex, code_off)
        else:
            # The method-local signed audit has already walked and aligned
            # every instruction and CFG edge. Reuse its exact validated graph
            # when the generic parser cannot model an original switch layout.
            # Exception handlers are NOT silently ignored.
            if dex.u16(code_off + 6) != 0:
                return unproven("SIGNED_CFG_EXCEPTION_EDGES_UNRESOLVED")
            regs = dex.u16(code_off)
            if regs <= 0 or regs > 256:
                return unproven("SIGNED_CFG_REGISTER_BOUNDS")
            instructions = validated_instructions
            edges = validated_edges
            if (not instructions or
                    any(pc not in instructions for pc in edges) or
                    any(dst not in instructions
                        for targets in edges.values() for dst in targets)):
                return unproven("SIGNED_CFG_EDGE_VALIDATION_FAILED")
            exception_edges = {}
        stage = "PROPAGATE"
        if guard_pc not in instructions or kill_pc not in instructions:
            return unproven("MISSING_GUARD_OR_KILL")
        op, words, _ = instructions[guard_pc]
        if op not in range(0x32, 0x3e) or len(edges[guard_pc]) != 2:
            return unproven("GUARD_NOT_TWO_WAY_CONDITIONAL")
        incoming = {0: (None,) * regs}
        work = deque([0])
        iterations = 0
        while work:
            iterations += 1
            if iterations > MAX_VISITS:
                return unproven("CFG_BUDGET")
            pc = work.popleft()
            op_i, words_i, _ = instructions[pc]
            state = incoming[pc]
            outcome = _branch_taken(op_i, words_i, state)
            destinations = edges[pc]
            if outcome is not None and 0x32 <= op_i <= 0x3d:
                destinations = destinations[1:] if outcome else destinations[:1]
            new_state = _transfer(state, op_i, words_i, regs)
            for dst in destinations:
                if dst not in incoming:
                    incoming[dst] = new_state
                    work.append(dst)
                else:
                    old = incoming[dst]
                    merged = tuple(v if v == old[i] else None
                                   for i, v in enumerate(new_state))
                    if merged != old:
                        incoming[dst] = merged
                        work.append(dst)
            for dst in exception_edges.get(pc, ()):
                unknown = (None,) * regs
                if dst not in incoming:
                    incoming[dst] = unknown
                    work.append(dst)
                elif incoming[dst] != unknown:
                    incoming[dst] = unknown
                    work.append(dst)
        if guard_pc not in incoming:
            return unproven("GUARD_NOT_REACHABLE")
        guard_state = incoming[guard_pc]
        test_reg = (words[0] >> 8) & (255 if op >= 0x38 else 15)
        value = guard_state[test_reg]
        signedness = ("NOT_PROVEN" if value is None else
                      "ZERO" if value == 0 else
                      "POSITIVE" if value > 0 else "NEGATIVE")
        taken = _branch_taken(op, words, guard_state)
        if taken is None:
            return unproven("CONFLICTING_OR_UNKNOWN_GUARD")
        branch_dest = edges[guard_pc][1 if taken else 0]
        # Reachability does not imply execution or application self-kill.
        seen, stack = set(), [branch_dest]
        while stack:
            pc = stack.pop()
            if pc == kill_pc:
                reachable_kill = True
                break
            if pc in seen:
                continue
            seen.add(pc)
            stack.extend(edges.get(pc, ()))
        else:
            reachable_kill = False
        return {
            "exact_guard_signedness": signedness,
            "guard_branch_direction": "TAKEN" if taken else "FALLTHROUGH",
            "guard_branch_can_reach_kill": reachable_kill,
            "reason": "EXACT_CFG_CONSTANT",
            "runtime_execution_proven": False,
        }
    except (ValueError, KeyError, TypeError, IndexError, OverflowError) as error:
        # Only reason codes defined in our parser. Never expose a DEX string.
        categories = {
            "CODE_BOUNDS", "EXCEPTION_EDGES_UNRESOLVED",
            "UNKNOWN_OR_TRUNCATED_OPCODE", "BAD_BRANCH_TARGET",
            "BRANCH_TARGET_OUT_OF_RANGE", "BRANCH_TARGET_POINTS_TO_PAYLOAD",
            "INVALID_SWITCH_PAYLOAD", "INVALID_SWITCH_HEADER",
            "TRUNCATED_SWITCH", "INVALID_CATCH_ENCODING",
            "INVALID_CATCH_TARGET", "INVALID_TRY_REGION",
            "SOURCE_REGISTER_OUT_OF_BOUNDS", "REGISTER_OUT_OF_BOUNDS",
            "UNSUPPORTED_TRANSFER",
        }
        code = str(error) if str(error) in categories else "UNSUPPORTED_DEX_CFG"
        return unproven(stage + "_" + code)
