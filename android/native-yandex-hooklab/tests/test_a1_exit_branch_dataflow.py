"""Synthetic read-only DEX CFG kill-guard regression checks."""
import pathlib
import struct
import sys
import unittest

ROOT = pathlib.Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "ci"))
sys.path.insert(0, str(ROOT.parents[1] / "tools" / "android-native-gate1"))
from a1_exit_branch_dataflow import exact_kill_guard_state


class FakeDex:
    def __init__(self, words, regs=6):
        self.data = bytearray(16 + len(words) * 2)
        struct.pack_into("<H", self.data, 0, regs)
        struct.pack_into("<I", self.data, 12, len(words))
        for i, word in enumerate(words):
            struct.pack_into("<H", self.data, 16 + 2 * i, word)

    def u16(self, offset):
        return struct.unpack_from("<H", self.data, offset)[0]

    def u32(self, offset):
        return struct.unpack_from("<I", self.data, offset)[0]


class ExitGuardTests(unittest.TestCase):
    def test_positive_branch_falls_through_to_kill(self):
        # const/4 v1,1 ; if-lez v1,+3 ; kill-site ; return
        d = FakeDex([0x1112, 0x013d, 3, 0xe, 0xe])
        got = exact_kill_guard_state(d, 0, 1, 3)
        self.assertEqual(got["exact_guard_signedness"], "POSITIVE")
        self.assertEqual(got["guard_branch_direction"], "FALLTHROUGH")
        self.assertTrue(got["guard_branch_can_reach_kill"])
        self.assertFalse(got["runtime_execution_proven"])

    def test_zero_branch_exits_without_kill(self):
        d = FakeDex([0x0112, 0x013d, 3, 0xe, 0xe])
        got = exact_kill_guard_state(d, 0, 1, 3)
        self.assertEqual(got["exact_guard_signedness"], "ZERO")
        self.assertEqual(got["guard_branch_direction"], "TAKEN")
        self.assertFalse(got["guard_branch_can_reach_kill"])

    def test_negative_branch_exits_without_kill(self):
        d = FakeDex([0xf112, 0x013d, 3, 0xe, 0xe])
        got = exact_kill_guard_state(d, 0, 1, 3)
        self.assertEqual(got["exact_guard_signedness"], "NEGATIVE")
        self.assertEqual(got["guard_branch_direction"], "TAKEN")
        self.assertFalse(got["guard_branch_can_reach_kill"])

    def test_validated_signed_cfg_reuses_exact_instruction_edges(self):
        d = FakeDex([0x1112, 0x013d, 3, 0xe, 0xe])
        instructions = {
            0: (0x12, (0x1112,), 1),
            1: (0x3d, (0x013d, 3), 3),
            3: (0x0e, (0xe,), 4),
            4: (0x0e, (0xe,), 5),
        }
        edges = {0: [1], 1: [3, 4], 3: [], 4: []}
        got = exact_kill_guard_state(
            d, 0, 1, 3,
            validated_instructions=instructions, validated_edges=edges)
        self.assertEqual(got["exact_guard_signedness"], "POSITIVE")
        self.assertTrue(got["guard_branch_can_reach_kill"])

    def test_incomplete_validated_cfg_fails_closed(self):
        d = FakeDex([0x1112, 0x013d, 3, 0xe, 0xe])
        got = exact_kill_guard_state(
            d, 0, 1, 3,
            validated_instructions={0: (0x12, (0x1112,), 1)},
            validated_edges={0: [1000]})
        self.assertEqual(got["reason"], "SIGNED_CFG_EDGE_VALIDATION_FAILED")

    def test_conflicting_predecessors_fail_closed(self):
        # if-eqz v0, pc4; const v1,1; goto pc5; const v1,-1;
        # if-lez v1,+3; kill; return.
        d = FakeDex([0x0038, 4, 0x1112, 0x0228, 0xf112,
                     0x013d, 3, 0xe, 0xe])
        got = exact_kill_guard_state(d, 0, 5, 7)
        self.assertEqual(got["exact_guard_signedness"], "NOT_PROVEN")
        self.assertFalse(got["runtime_execution_proven"])

    def test_invalid_branch_fails_closed(self):
        d = FakeDex([0x1112, 0x013d, 999, 0xe])
        got = exact_kill_guard_state(d, 0, 1, 3)
        self.assertEqual(got["exact_guard_signedness"], "NOT_PROVEN")
        self.assertEqual(got["guard_branch_can_reach_kill"], "NOT_PROVEN")

    def test_missing_kill_site_fails_closed(self):
        d = FakeDex([0x1112, 0x013d, 3, 0xe, 0xe])
        got = exact_kill_guard_state(d, 0, 1, 99)
        self.assertEqual(got["reason"], "MISSING_GUARD_OR_KILL")


if __name__ == "__main__":
    unittest.main()
