"""Synthetic DEX CFG argument checks; no device, private bytes or vendor APK."""
import pathlib
import struct
import sys
import unittest

ROOT = pathlib.Path(__file__).resolve().parents[1]
sys.path.insert(0, str(ROOT / "ci"))
sys.path.insert(0, str(ROOT.parents[1] / "tools" / "android-native-gate1"))
from a1_exit_arg_dataflow import exact_constructor_mode


class FakeCode:
    def __init__(self, words, registers=6, tries=0, protected=None):
        self.data = bytearray(16 + len(words) * 2)
        struct.pack_into("<H", self.data, 0, registers)
        struct.pack_into("<H", self.data, 6, tries)
        struct.pack_into("<I", self.data, 12, len(words))
        for i, word in enumerate(words):
            struct.pack_into("<H", self.data, 16 + i * 2, word)
        if protected is not None:
            start, span, handler = protected
            if len(words) & 1:
                self.data.extend(b"\x00\x00")
            self.data.extend(struct.pack("<IHH", start, span, 1))
            self.data.extend(bytes([1, 1, 0, handler]))
    def u16(self, offset):
        return struct.unpack_from("<H", self.data, offset)[0]
    def u32(self, offset):
        return struct.unpack_from("<I", self.data, offset)[0]


INV = [0x3070, 0, 0x0210]  # invoke-direct {v0, v1, v2}


class ExactConstructorModeTests(unittest.TestCase):
    def assertMode(self, words, pc, expected, opcode=0x70, **kwargs):
        result = exact_constructor_mode(FakeCode(words, **kwargs), 0, pc, opcode)
        self.assertEqual(result["mode"], expected, result)
        self.assertEqual(result["exact_argument_dataflow"],
                         isinstance(expected, int) or expected == "OTHER")
        self.assertFalse(result["runtime_execution_proven"])
        self.assertNotIn("register", repr(result))
        return result

    def test_exact_const_four_to_argument(self):
        self.assertMode([0x2212, *INV, 0x000e], 1, 2)

    def test_move_chain_from_constant(self):
        # const/4 v3,2; move v2,v3
        self.assertMode([0x2312, 0x3201, *INV, 0x000e], 2, 2)

    def test_const16(self):
        self.assertMode([0x0213, 0x0004, *INV, 0x000e], 2, 4)

    def test_invoke_range_uses_last_argument(self):
        self.assertMode([0x2212, 0x0376, 0, 0, 0xe], 1, 2, opcode=0x76)

    def test_same_const_both_branches(self):
        # if-eqz v0,pc4; pc2 const v2,2; pc3 goto pc5;
        # pc4 const v2,2; pc5 invoke-direct
        self.assertMode([0x0038, 4, 0x2212, 0x0228,
                         0x2212, *INV, 0xe], 5, 2)

    def test_merge_conflicting_constants_is_not_proven(self):
        self.assertMode([0x0038, 4, 0x2212, 0x0228,
                         0x3212, *INV, 0xe], 5, "NOT_PROVEN")

    def test_direct_unreachable_write_does_not_override(self):
        self.assertMode([0x2212, 0x0228, 0x3212, *INV, 0xe], 3, 2)

    def test_register_clobbered_by_string_load(self):
        self.assertMode([0x2212, 0x021a, 3, *INV, 0xe], 3,
                        "NOT_PROVEN")

    def test_move_result_wide_clobbers_second_register(self):
        # v1,v2 overwritten; stale constant in v2 cannot survive.
        self.assertMode([0x2212, 0x010b, *INV, 0xe], 2,
                        "NOT_PROVEN")

    def test_nop_keeps_value(self):
        self.assertMode([0x2212, 0x0000, *INV, 0xe], 2, 2)

    def test_non_three_arg_call_rejected(self):
        self.assertMode([0x2212, 0x2070, 0, 0x0010, 0xe],
                        1, "NOT_PROVEN")

    def test_mismatched_opcode(self):
        self.assertMode([0x2212, *INV, 0xe], 1,
                        "NOT_PROVEN", opcode=0x76)

    def test_exception_edges_are_not_assumed(self):
        self.assertMode([0x2212, *INV, 0xe], 1,
                        "NOT_PROVEN", tries=1)

    def test_unknown_opcode_aborts_instead_of_keeping_old_const(self):
        self.assertMode([0x2212, 0x00e3, *INV, 0xe], 2,
                        "NOT_PROVEN")

    def test_out_of_bounds_argument_register(self):
        self.assertMode([0x2212, *INV, 0xe], 1, "NOT_PROVEN",
                        registers=2)


    def test_exception_handler_merge_conflict_not_proven(self):
        # try invoke-static at pc1, normal goto pc9, exceptional pc5
        # sets a distinct mode 3 before reaching same constructor call.
        words = [0x2212, 0x1071, 0, 0, 0x0528,
                 0x000d, 0x3212, 0x0228, 0x0000,
                 *INV, 0xe]
        self.assertMode(words, 9, "NOT_PROVEN",
                        tries=1, protected=(1, 3, 5))

    def test_exception_handler_same_value_on_all_paths(self):
        words = [0x2212, 0x1071, 0, 0, 0x0528,
                 0x000d, 0x2212, 0x0228, 0x0000,
                 *INV, 0xe]
        self.assertMode(words, 9, 2,
                        tries=1, protected=(1, 3, 5))

    def test_catch_out_of_range_is_never_proven(self):
        words = [0x2212, 0x1071, 0, 0, 0x0528,
                 0x000d, 0x2212, 0x0228, 0x0000,
                 *INV, 0xe]
        self.assertMode(words, 9, "NOT_PROVEN",
                        tries=1, protected=(1, 3, 99))

    def test_infinite_goto_loop_budget_and_unreachable(self):
        self.assertMode([0x0028, *INV, 0xe], 1, "NOT_PROVEN")


if __name__ == "__main__":
    unittest.main()
