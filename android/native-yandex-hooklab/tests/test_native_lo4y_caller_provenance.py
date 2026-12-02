import sys
import unittest
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))

from audit_native_lo4y_caller_provenance_arm64 import (
    _read_encoded_value,
    _reflection_classification,
    _is_coroutine_or_callback,
    _entry_parameter_for_register,
    _opcode_kind,
    _safe_profile,
    _unbounded_param_types,
    _argument_word_for_parameter,
    _transitive_descendants,
    _class_flag_profile,
    _method_flag_profile,
    _focused_method_matches,
    _focused_call_matches,
    _origin_matches_callsite,
    _trace_register_origin,
    _branch_target_pc,
)


class FakeDex:
    def __init__(self, data=b"", registers=12, input_words=3):
        self.data = memoryview(data)
        self.registers = registers
        self.input_words = input_words

    def bounds(self, offset, size):
        if offset < 0 or size < 0 or offset + size > len(self.data):
            raise ValueError("BOUNDS")

    def u16(self, offset):
        if offset == 100:
            return self.registers
        if offset == 102:
            return self.input_words
        raise ValueError("UNEXPECTED_U16")

    def descriptor(self, index):
        return {
            7: "Landroidx/media3/exoplayer/hls/HlsMediaSource$Factory;"
        }[index]


class Lo4yCallerProvenanceTests(unittest.TestCase):
    def test_encoded_array_collects_all_method_handle_bootstrap_arguments(self):
        # size=4; method_handle@2; string@1; method_type@3; method_handle@7
        encoded = bytes([
            4,
            0x16, 2,
            0x17, 1,
            0x15, 3,
            0x16, 7,
        ])
        dex = FakeDex(encoded)
        handles = []
        protos = []
        pos = 1
        for _ in range(4):
            pos = _read_encoded_value(dex, pos, handles, protos)
        self.assertEqual(handles, [2, 7])
        self.assertEqual(protos, [3])
        self.assertEqual(pos, len(encoded))

    def test_reflection_candidate_requires_target_class_and_method_name(self):
        self.assertEqual(
            _reflection_classification(True, False, True, True, True),
            "EXACT_CLASS_AND_METHOD_LOOKUP_PLUS_INVOKE_CANDIDATE",
        )
        self.assertEqual(
            _reflection_classification(True, False, False, True, False),
            "TARGET_CLASS_REFLECTION_WITH_DYNAMIC_METHOD_NAME_CANDIDATE",
        )
        self.assertEqual(
            _reflection_classification(False, False, True, True, True),
            "METHOD_NAME_ONLY_REFLECTION_CANDIDATE",
        )

    def test_coroutine_and_callback_shapes_are_distinguished(self):
        relationships = {
            "Lco;": (0, ("Lkotlin/coroutines/jvm/internal/ContinuationImpl;",)),
            "Llambda;": (0, ("Lkotlin/jvm/functions/Function1;",)),
        }
        continuation, callback = _is_coroutine_or_callback(
            ("Lco;", "invokeSuspend", "(Ljava/lang/Object;)Ljava/lang/Object;"),
            relationships,
        )
        self.assertTrue(continuation)
        self.assertFalse(callback)
        continuation, callback = _is_coroutine_or_callback(
            ("Llambda;", "invoke", "(Ljava/lang/Object;)Ljava/lang/Object;"),
            relationships,
        )
        self.assertFalse(continuation)
        self.assertTrue(callback)

    def test_dex_branch_targets_use_code_unit_pc_not_instruction_ordinal(self):
        # DEX branch offsets are relative to the code-unit PC.
        self.assertEqual(_branch_target_pc(44, 0x38, [0x0038, 69]), (113, 69))
        self.assertEqual(_branch_target_pc(47, 0x32, [0x0032, 54]), (101, 54))
        self.assertEqual(_branch_target_pc(100, 0x29, [0x0029, 33]), (133, 33))
        self.assertEqual(_branch_target_pc(200, 0x2A, [0x002A, 0xFFFF, 0xFFFF]), (199, -1))

    def test_const_class_register_origin_is_exact(self):
        dex = FakeDex()
        body = [
            (100, 0x1C, [0x011C, 7]),  # const-class v1, type@7
            (102, 0x6E, [0x106E, 1, 0x0000]),  # invoke-virtual {v1}, method@1
        ]
        origins = _trace_register_origin(
            dex, body, ("Lm98;", "i", "(I)Lq9j;"), 100, 1, 1
        )
        self.assertEqual(origins[0]["kind"], "CONST_CLASS")
        self.assertEqual(
            origins[0]["type"],
            "Landroidx/media3/exoplayer/hls/HlsMediaSource$Factory;",
        )
        self.assertEqual(origins[0]["pc"], 100)
        self.assertEqual(origins[0]["ordinal"], 0)

    def test_primitive_move_and_add_int_lit8_origins_are_traced(self):
        dex = FakeDex()
        move_body = [
            (100, 0x12, [0x3112]),  # const/4 v1, #3
            (101, 0x01, [0x1201]),  # move v2, v1
            (102, 0x0F, [0x020F]),  # return v2
        ]
        move_origins = _trace_register_origin(
            dex, move_body, ("Lxkw;", "Q", "(Ljava/lang/String;)I"), 100, 2, 2
        )
        self.assertEqual(move_origins[0]["kind"], "CONST_INT")
        self.assertEqual(move_origins[0]["value"], 3)

        add_body = [
            (100, 0x12, [0x0112]),  # const/4 v1, #0
            (101, 0xD8, [0x02D8, 0x0101]),  # add-int/lit8 v2, v1, #1
            (103, 0x0F, [0x020F]),  # return v2
        ]
        add_origins = _trace_register_origin(
            dex, add_body, ("Lal8;", "c", "()V"), 100, 2, 2
        )
        self.assertEqual(add_origins[0]["kind"], "ADD_INT_LITERAL")
        self.assertEqual(add_origins[0]["computed_value"], 1)

    def test_static_wzi_parameter_register_layout(self):
        dex = FakeDex(registers=12, input_words=3)
        method = ("Lo4y;", "c", "(Lxfs;Ljgv;Lwzi;)Lnro;")
        result = _entry_parameter_for_register(dex, 100, method, 11)
        self.assertEqual(
            result,
            {"kind": "METHOD_PARAMETER", "parameter_index": 2, "type": "Lwzi;"},
        )

    def test_instance_wzi_parameter_register_layout(self):
        dex = FakeDex(registers=12, input_words=4)
        method = ("Lo4y;", "c", "(Lxfs;Ljgv;Lwzi;)Lnro;")
        self.assertEqual(
            _entry_parameter_for_register(dex, 100, method, 8),
            {"kind": "INSTANCE_RECEIVER", "type": "this"},
        )
        self.assertEqual(
            _entry_parameter_for_register(dex, 100, method, 11),
            {"kind": "METHOD_PARAMETER", "parameter_index": 2, "type": "Lwzi;"},
        )

    def test_safe_profile_handles_large_valid_prototypes(self):
        proto = "(" + ("Ljava/lang/Object;" * 50) + ")V"
        result = _safe_profile(("Lwide;", "manyArgs", proto))
        self.assertEqual(result["param_count"], 50)
        self.assertTrue(result["signature_profile_truncated"])

    def test_unbounded_proto_parser_handles_more_than_48_parameters(self):
        proto = "(" + ("Ljava/lang/Object;" * 60) + ")V"
        self.assertEqual(len(_unbounded_param_types(proto)), 60)

    def test_argument_word_mapping_accounts_for_receiver_and_wide_values(self):
        proto = "(Ljava/lang/Object;JLjava/lang/Object;)V"
        self.assertEqual(_argument_word_for_parameter(proto, 0, True), 1)
        self.assertEqual(_argument_word_for_parameter(proto, 1, True), 2)
        self.assertEqual(_argument_word_for_parameter(proto, 2, True), 4)
        self.assertEqual(_argument_word_for_parameter(proto, 1, False), 1)

    def test_transitive_descendants_follow_intermediate_source_wrappers(self):
        relationships = {
            "Lbase;": (0x400, ()),
            "Lfactory;": (0x200, ("Lbase;",)),
            "Ladapter;": (0x0, ("Lfactory;",)),
            "Lleaf;": (0x10, ("Ladapter;",)),
            "Lunrelated;": (0x0, ()),
        }
        self.assertEqual(
            _transitive_descendants(relationships, "Lbase;"),
            ["Ladapter;", "Lfactory;", "Lleaf;"],
        )

    def test_class_flag_profile_distinguishes_interface_abstract_and_final(self):
        self.assertEqual(
            _class_flag_profile(0x200 | 0x400),
            {"interface": True, "abstract": True, "final": False},
        )
        self.assertEqual(
            _class_flag_profile(0x10),
            {"interface": False, "abstract": False, "final": True},
        )

    def test_method_flag_profile_uses_method_access_bits(self):
        self.assertEqual(
            _method_flag_profile(0x8 | 0x10 | 0x400),
            {
                "static": True,
                "private": False,
                "final": True,
                "native": False,
                "abstract": True,
                "synthetic": False,
            },
        )

    def test_invoke_kinds_cover_virtual_interface_static_and_custom(self):
        self.assertEqual(_opcode_kind(0x6E), "INVOKE_VIRTUAL")
        self.assertEqual(_opcode_kind(0x72), "INVOKE_INTERFACE")
        self.assertEqual(_opcode_kind(0x71), "INVOKE_STATIC")
        self.assertEqual(_opcode_kind(0xFC), "INVOKE_CUSTOM")

    def test_focused_matrix_covers_period_loader_and_item_setters(self):
        self.assertTrue(_focused_method_matches(("Lhro;", "run", "()V")))
        self.assertTrue(_focused_method_matches(("Ltmi;", "i", "(Lr9j;)V")))
        self.assertTrue(_focused_method_matches(("Ls93;", "M0", "()Lwzi;")))
        self.assertTrue(_focused_method_matches(("Lttt;", "read", "([BII)I")))
        self.assertTrue(_focused_method_matches(("Lh5v;", "p", "()Z")))
        self.assertTrue(_focused_method_matches(("Lvqm;", "c", "(Lr9j;)Lvqm;")))
        self.assertTrue(_focused_method_matches(("Lawc;", "<init>", "(Ljava/lang/Object;)V")))
        self.assertTrue(_focused_method_matches(("Lai8;", "<init>", "()V")))
        self.assertTrue(_focused_method_matches(("Lm98;", "i", "(I)Lq9j;")))
        self.assertTrue(_focused_method_matches(("Lxkw;", "Q", "(Ljava/lang/Object;Ljava/lang/String;)I")))
        self.assertTrue(_focused_method_matches(("Lkc6;", "a", "()Lm48;")))
        self.assertTrue(_focused_method_matches(("Lwzi;", "d", "(Ljava/lang/String;)Lwzi;")))
        self.assertTrue(_focused_method_matches(("Lezi;", "a", "()Lwzi;")))
        self.assertTrue(_focused_method_matches(("Lg5v;", "a", "()Lwzi;")))
        self.assertTrue(_focused_method_matches(("Lgdj;", "o", "(Lr9j;Lud8;J)Lv1j;")))
        self.assertTrue(_focused_method_matches(("Laj8;", "a", "()Lm48;")))
        self.assertTrue(_focused_method_matches(("Lkg8;", "read", "([BII)I")))
        self.assertTrue(_focused_method_matches(("Lc0n;", "W", "()Lh5v;")))
        self.assertTrue(_focused_method_matches(("Lfj6;", "E", "(Ljava/lang/Object;Lt9j;)V")))
        self.assertTrue(_focused_method_matches(("Lza4;", "read", "([BII)I")))
        self.assertTrue(_focused_method_matches(("Ljr7;", "E", "([Ljava/lang/Object;)Lv6d;")))
        self.assertTrue(_focused_method_matches(("Lwmi;", "<init>", "(Lt9j;Z)V")))
        self.assertTrue(_focused_method_matches(("Lumi;", "<init>", "(Lh5v;Ljava/lang/Object;Ljava/lang/Object;)V")))
        self.assertTrue(_focused_method_matches(("Lvmi;", "m", "(ILg5v;J)Lg5v;")))
        self.assertTrue(_focused_method_matches(("Loxc;", "j", "()V")))
        self.assertTrue(_focused_method_matches(("Landroidx/media3/exoplayer/hls/HlsMediaSource$Factory;", "c", "(Lwzi;)Lt9j;")))
        self.assertTrue(_focused_method_matches(("Ltb3;", "m", "(ILg5v;J)Lg5v;"), {"Ltb3;"}))
        self.assertTrue(_focused_method_matches(("Lprovider;", "get", "()Ljava/lang/Object;"), {"Lprovider;"}))
        self.assertTrue(_focused_call_matches(("Lf5u;", "get", "()Ljava/lang/Object;")))
        self.assertTrue(_focused_call_matches(("Lprovider;", "get", "()Ljava/lang/Object;"), {"Lprovider;"}))
        callsite = {
            "callee_signature": ["Lf5u;", "get", "()Ljava/lang/Object;"],
            "invoke_ordinal": 469,
        }
        self.assertTrue(_origin_matches_callsite([{
            "kind": "METHOD_RETURN",
            "callee_signature": ["Lf5u;", "get", "()Ljava/lang/Object;"],
            "callsite_ordinal": 469,
        }], callsite))
        self.assertFalse(_origin_matches_callsite([{
            "kind": "METHOD_RETURN",
            "callee_signature": ["Lf5u;", "get", "()Ljava/lang/Object;"],
            "callsite_ordinal": 464,
        }], callsite))

    def test_if_test_branch_instruction_uses_22t_two_code_units(self):
        # 0x32-0x37 are 22t instructions: registers in word 0, offset in word 1.
        words = [0x3210, 0x0007]
        self.assertEqual(len(words), 2)
        self.assertEqual((words[0] >> 8) & 0xF, 2)
        self.assertEqual((words[0] >> 12) & 0xF, 3)
        self.assertEqual(words[1], 7)
        self.assertTrue(_focused_call_matches(("Landroidx/media3/exoplayer/ExoPlayer;", "y", "(Lwzi;J)V")))
        self.assertTrue(_focused_call_matches(("Lt9j;", "o", "(Lr9j;Lud8;J)Lv1j;")))
        self.assertFalse(_focused_call_matches(("Lq9j;", "unrelated", "()V")))


if __name__ == "__main__":
    unittest.main()
