"""Read-only, fail-closed DEX constructor argument dataflow (no vendor patching).

Proves an exact int argument only when ALL ordinary reachable CFG paths into
the invoke agree on that constant. Unknown instructions/exception edges,
unknown writers, conflicting merges and truncated code yield NOT_PROVEN.
Nothing here infers runtime execution, trust, licensing or exit causation.
"""
from __future__ import annotations

from collections import deque
from typing import Optional

from trace_native_callers import OP_WIDTH, payload_width

MAX_UNITS = 100_000
MAX_REGISTERS = 256
MAX_STEPS = 300_000


def _s(value: int, bits: int) -> int:
    return value - (1 << bits) if value & (1 << (bits - 1)) else value


def _not(reason: str) -> dict:
    return {"mode": "NOT_PROVEN", "reason": reason,
            "exact_argument_dataflow": False, "runtime_execution_proven": False}


def _uleb(dex, pos: int) -> tuple[int, int]:
    value = 0
    for i in range(5):
        if pos < 0 or pos >= len(dex.data):
            raise ValueError("INVALID_CATCH_ENCODING")
        byte = dex.data[pos]
        pos += 1
        value |= (byte & 127) << (7 * i)
        if byte < 128:
            return value, pos
    raise ValueError("INVALID_CATCH_ENCODING")


def _sleb(dex, pos: int) -> tuple[int, int]:
    value = 0
    shift = 0
    for i in range(5):
        if pos < 0 or pos >= len(dex.data):
            raise ValueError("INVALID_CATCH_ENCODING")
        byte = dex.data[pos]
        pos += 1
        value |= (byte & 127) << shift
        shift += 7
        if byte < 128:
            if byte & 64:
                value -= 1 << shift
            return value, pos
    raise ValueError("INVALID_CATCH_ENCODING")


def _exception_edges(dex, code_off, length, tries, ins) -> dict:
    """Parse ordinary DEX try_item/encoded_catch_handler_list.

    An exceptional transfer forgets ALL prior register constants. It cannot
    strengthen an argument proof and cannot expose exception messages.
    """
    if tries == 0:
        return {}
    if tries > 2048:
        raise ValueError("INVALID_CATCH_ENCODING")
    start = code_off + 16 + length * 2 + (2 if length & 1 else 0)
    handlers_at = start + tries * 8
    num_handlers, pos = _uleb(dex, handlers_at)
    if num_handlers > 2048:
        raise ValueError("INVALID_CATCH_ENCODING")
    handler_map = {}
    for _ in range(num_handlers):
        relative = pos - handlers_at
        size, pos = _sleb(dex, pos)
        if abs(size) > 256:
            raise ValueError("INVALID_CATCH_ENCODING")
        destinations = []
        for _ in range(abs(size)):
            _, pos = _uleb(dex, pos)  # type index: deliberately discarded
            address, pos = _uleb(dex, pos)
            destinations.append(address)
        if size <= 0:
            catch_all, pos = _uleb(dex, pos)
            destinations.append(catch_all)
        if not destinations or any(addr not in ins or
                (ins[addr][0] == 0 and ins[addr][1][0] != 0)
                for addr in destinations):
            raise ValueError("INVALID_CATCH_TARGET")
        handler_map[relative] = tuple(destinations)
    exceptional = {}
    for i in range(tries):
        at = start + 8 * i
        begin = dex.u32(at)
        span = dex.u16(at + 4)
        offset = dex.u16(at + 6)
        if not span or begin + span > length or offset not in handler_map:
            raise ValueError("INVALID_TRY_REGION")
        for pc, (_, _, after) in ins.items():
            if begin <= pc < begin + span and (ins[pc][0] != 0 or
                                                 ins[pc][1][0] == 0):
                exceptional.setdefault(pc, set()).update(handler_map[offset])
    return {pc: sorted(targets) for pc, targets in exceptional.items()}


def _decode(dex, code_off: int):
    length = dex.u32(code_off + 12)
    regs = dex.u16(code_off)
    tries = dex.u16(code_off + 6)
    if not 1 <= length <= MAX_UNITS or not 1 <= regs <= MAX_REGISTERS:
        raise ValueError("CODE_BOUNDS")
    start = code_off + 16
    ins = {}
    pc = 0
    while pc < length:
        word = dex.u16(start + pc * 2)
        op = word & 255
        width = (payload_width(dex, start, length, pc, word >> 8)
                 if op == 0 else OP_WIDTH.get(op))
        if width is None or width <= 0 or pc + width > length:
            raise ValueError("UNKNOWN_OR_TRUNCATED_OPCODE")
        words = tuple(dex.u16(start + (pc + k) * 2) for k in range(width))
        ins[pc] = (op, words, pc + width)
        pc += width

    edges = {}
    for pc, (op, w, after) in ins.items():
        edges[pc] = [after] if after < length else []
        if op == 0x00 and w[0] != 0:
            # Switch/array payload: never executable as ordinary instruction.
            edges[pc] = []
        elif op in range(0x0e, 0x12) or op == 0x27:
            edges[pc] = []
        elif op == 0x28:
            edges[pc] = [pc + _s(w[0] >> 8, 8)]
        elif op == 0x29:
            edges[pc] = [pc + _s(w[1], 16)]
        elif op == 0x2a:
            edges[pc] = [pc + _s(w[1] | w[2] << 16, 32)]
        elif 0x32 <= op <= 0x3d:
            edges[pc].append(pc + _s(w[1], 16))
        elif op in (0x2b, 0x2c):
            offset = _s(w[1] | (w[2] << 16), 32)
            pos = pc + offset
            if pos not in ins or ins[pos][0] != 0:
                raise ValueError("INVALID_SWITCH_PAYLOAD")
            payload = ins[pos][1]
            expected = 0x0100 if op == 0x2b else 0x0200
            if len(payload) < 2 or payload[0] != expected or payload[1] > 256:
                raise ValueError("INVALID_SWITCH_HEADER")
            num = payload[1]
            base = 4 if op == 0x2b else 2 + num * 2
            if len(payload) < base + num * 2:
                raise ValueError("TRUNCATED_SWITCH")
            for n in range(num):
                j = base + 2 * n
                edges[pc].append(pc + _s(payload[j] | (payload[j + 1] << 16), 32))
        for target in edges[pc]:
            if target not in ins or (ins[target][0] == 0 and
                                     ins[target][1][0] != 0):
                raise ValueError("BAD_BRANCH_TARGET")
    exceptional = _exception_edges(dex, code_off, length, tries, ins)
    return regs, ins, edges, exceptional


def _transfer(state: tuple, op: int, w: tuple, regs: int) -> tuple:
    out = list(state)
    first = w[0]
    aa = (first >> 8) & 255
    a = aa & 15
    b = aa >> 4

    def assign(dest: int, value: Optional[int] = None, wide: bool = False):
        if dest >= regs or dest < 0 or (wide and dest + 1 >= regs):
            raise ValueError("REGISTER_OUT_OF_BOUNDS")
        out[dest] = value
        if wide:
            out[dest + 1] = None

    if op in (0x01, 0x02, 0x03):
        if op == 0x01:
            dst, src = a, b
        elif op == 0x02:
            dst, src = aa, w[1]
        else:
            dst, src = w[1], w[2]
        if src >= regs:
            raise ValueError("SOURCE_REGISTER_OUT_OF_BOUNDS")
        assign(dst, state[src])
    elif op in (0x04, 0x05, 0x06, 0x07, 0x08, 0x09):
        # Wide/object moves cannot establish the exact scalar int argument.
        dst = a if op in (0x04, 0x07) else (aa if op in (0x05, 0x08) else w[1])
        assign(dst, wide=op in (0x04, 0x05, 0x06))
    elif op == 0x12:
        assign(a, _s(b, 4))
    elif op == 0x13:
        assign(aa, _s(w[1], 16))
    elif op == 0x14:
        assign(aa, _s(w[1] | (w[2] << 16), 32))
    elif op == 0x15:
        assign(aa, _s(w[1], 16) << 16)
    elif 0x16 <= op <= 0x19:
        assign(aa, wide=True)
    elif op in (0x0a, 0x0b, 0x0c, 0x0d, 0x1a, 0x1b, 0x1c, 0x1f,
                 0x22, 0xfe, 0xff) or 0x2d <= op <= 0x31 or (
                 0x44 <= op <= 0x4a) or (0x60 <= op <= 0x66) or (
                 0x90 <= op <= 0xaf) or (0xd8 <= op <= 0xe2):
        assign(aa, wide=op in (0x0b, 0x45, 0x61) or
               0x9b <= op <= 0xa5 or 0xab <= op <= 0xaf)
    elif op in (0x20, 0x21, 0x23) or 0x52 <= op <= 0x58 or (
                 0x7b <= op <= 0x8f) or (0xb0 <= op <= 0xcf) or (
                 0xd0 <= op <= 0xd7):
        assign(a, wide=op in (0x53, 0x7d, 0x7e, 0x80, 0x81,
                              0x83, 0x86, 0x88, 0x89, 0x8b) or
               0xbb <= op <= 0xc5 or 0xcb <= op <= 0xcf)
    elif op in (0x00, 0x0e, 0x0f, 0x10, 0x11, 0x1d, 0x1e, 0x24,
                 0x25, 0x26, 0x27, 0x28, 0x29, 0x2a, 0x2b, 0x2c,
                 0x32, 0x33, 0x34, 0x35, 0x36, 0x37, 0x38, 0x39,
                 0x3a, 0x3b, 0x3c, 0x3d) or 0x4b <= op <= 0x51 or (
                 0x59 <= op <= 0x5f) or 0x67 <= op <= 0x6d or (
                 0x6e <= op <= 0x72) or 0x74 <= op <= 0x78 or (
                 0xfa <= op <= 0xfd):
        pass
    else:
        # Never silently retain stale constants through unknown semantics.
        raise ValueError("UNSUPPORTED_TRANSFER")
    return tuple(out)


def exact_constructor_mode(dex, code_off: int, call_pc: int, op: int) -> dict:
    """Prove the exact last argument of invoke-direct {this,Context,int}.

    The caller MUST independently check that the callee prototype is exactly
    Lxx0;.<init>(Landroid/content/Context;I)V. No register names or DEX
    bytes appear in the report.
    """
    if op not in (0x70, 0x76):
        return _not("NOT_DIRECT_CONSTRUCTOR")
    try:
        registers, ins, edges, exceptional = _decode(dex, code_off)
        if call_pc not in ins or ins[call_pc][0] != op:
            return _not("CALLSITE_MISMATCH")
        w = ins[call_pc][1]
        if op == 0x70:
            argc = (w[0] >> 12) & 15
            target_register = (w[2] >> 8) & 15
        else:
            argc = (w[0] >> 8) & 255
            target_register = w[2] + 2
        if argc != 3 or target_register >= registers:
            return _not("CONSTRUCTOR_ARGUMENT_MISMATCH")
        unknown = (None,) * registers
        incoming = {0: unknown}
        waiting = deque([0])
        iterations = 0
        while waiting:
            iterations += 1
            if iterations > MAX_STEPS:
                return _not("ANALYSIS_BUDGET")
            pc = waiting.popleft()
            state = _transfer(incoming[pc], ins[pc][0], ins[pc][1], registers)
            # Ordinary normal-flow result, plus an overapproximation of
            # every possible exceptional handler entry with UNKNOWN state.
            # Even a supposedly non-throwing opcode in a try range may
            # contribute an extra path; false negatives are acceptable.
            successors = [(dst, state) for dst in edges[pc]]
            successors += [(dst, unknown) for dst in exceptional.get(pc, ())]
            for dst, value in successors:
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
        if call_pc not in incoming:
            return _not("UNREACHABLE_CALLSITE")
        value = incoming[call_pc][target_register]
        if value is None:
            return _not("CONFLICTING_OR_UNKNOWN_ARGUMENT")
        return {"mode": value if value in range(8) else "OTHER",
                "reason": "EXACT_CFG_ARGUMENT", "exact_argument_dataflow": True,
                "runtime_execution_proven": False}
    except (ValueError, IndexError, TypeError, KeyError, OverflowError) as error:
        # Only labels defined in this parser, never DEX text/operands.
        allowed = {
            "CODE_BOUNDS", "EXCEPTION_EDGES_UNRESOLVED",
            "INVALID_CATCH_ENCODING", "INVALID_CATCH_TARGET",
            "INVALID_TRY_REGION", "BRANCH_TARGET_OUT_OF_RANGE",
            "BRANCH_TARGET_POINTS_TO_PAYLOAD",
            "UNKNOWN_OR_TRUNCATED_OPCODE", "INVALID_SWITCH_PAYLOAD",
            "INVALID_SWITCH_HEADER", "TRUNCATED_SWITCH", "BAD_BRANCH_TARGET",
            "REGISTER_OUT_OF_BOUNDS", "SOURCE_REGISTER_OUT_OF_BOUNDS",
            "UNSUPPORTED_TRANSFER",
        }
        reason = str(error)
        return _not(reason if reason in allowed else "UNSUPPORTED_OR_UNSAFE_CFG")
