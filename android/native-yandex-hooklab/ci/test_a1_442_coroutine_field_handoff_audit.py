#!/usr/bin/env python3
"""A1-442 negative/source-boundary tests: field joins never imply audible GO."""
import unittest
from unittest.mock import patch

import a1_442_coroutine_field_handoff_audit as target


def m(name):
    return ("Lx;", name, "()V")


def minimal_event(stores=(), ret="TYPED_OBJECT"):
    return {"result_move_seen": True, "result_field_stores": set(stores),
            "result_invoke_uses": 0, "result_return_sites": 0,
            "abandoned_unknown_states": 0, "return_kind": ret}


def report(result_field=(), source_field=(), file_writer=(), context_writer=()):
    return target.summarize({m("file")}, {m("src")},
                            [minimal_event(result_field)], set(), set(file_writer),
                            set(source_field), set(), set(),
                            set(context_writer), 3, 2)


class SignedCoroutineFieldHandoffTests(unittest.TestCase):
    def test_exact_field_collision_is_not_object_or_source_selection(self):
        secret = ("Lprivate;", "hiddenField", "Ljava/lang/Object;")
        row = report((secret,), (secret,), (secret,), (secret,))
        self.assertEqual(row["same_exact_field_fileinfo_result_to_source_reader_count"], 1)
        self.assertFalse(row["exact_original_response_object_lineage_proven"])
        self.assertFalse(row["same_selected_future_track_album_edition_proven"])
        self.assertFalse(row["source_creation_precedes_first_open_proven"])
        self.assertFalse(row["may_change_audio_runtime"])
        self.assertNotIn("hiddenField", str(row))
        self.assertNotIn("Lprivate;", str(row))

    def test_same_field_name_but_different_owner_is_not_exact_handoff(self):
        lhs = ("La;", "same", "Ljava/lang/Object;")
        rhs = ("Lb;", "same", "Ljava/lang/Object;")
        row = report((lhs,), (rhs,))
        self.assertEqual(row["same_exact_field_fileinfo_result_to_source_reader_count"], 0)

    def test_non_returning_or_void_api_not_assumed_to_have_response(self):
        self.assertEqual(target.classify_api_return(("Lapi;", "a", "()V")), "VOID")
        self.assertEqual(target.classify_api_return(("Lapi;", "a", "()Ljava/lang/Object;")),
                         "GENERIC_OBJECT")

    def test_exact_result_move_and_store_still_not_audio_proof(self):
        secret = ("Lprivate;", "f", "Ljava/lang/Object;")
        cfg = {"by_pc": {
            0: (0x6e, (0x006e, 1, 0)),
            3: (0x0c, (0x010c,)),
            4: (0x5b, (0x015b, 7)),
            6: (0x11, (0x0111,)),
        }, "successors": {0: [3], 3: [4], 4: [6], 6: []}}
        with patch.object(target.audit, "build_dex_control_flow", return_value=cfg), \
             patch.object(target.audit, "field_id", return_value=secret):
            row = target.trace_return_object(object(), 100, 0)
        self.assertEqual(row["result_field_stores"], {secret})
        self.assertEqual(row["result_return_sites"], 1)

    def test_overwritten_result_register_does_not_transfer(self):
        cfg = {"by_pc": {
            0: (0x6e, (0x006e, 1, 0)),
            3: (0x0c, (0x010c,)),
            4: (0x12, (0x0112,)),
            5: (0x5b, (0x015b, 7)),
        }, "successors": {0: [3], 3: [4], 4: [5], 5: []}}
        with patch.object(target.audit, "build_dex_control_flow", return_value=cfg), \
             patch.object(target.audit, "field_id", return_value=("Lx;", "f", "Ljava/lang/Object;")):
            row = target.trace_return_object(object(), 100, 0)
        self.assertEqual(row["result_field_stores"], set())

    def test_primitive_field_store_preserves_http_result_object(self):
        # iput is a heap-field write; it has no destination register.
        # The FileInfoApi HTTP handle must survive until an actual overwrite.
        cfg = {"by_pc": {
            0: (0x6e, (0x006e, 1, 0)),
            3: (0x0c, (0x010c,)),
            4: (0x59, (0x0359, 7)),
            6: (0x72, (0x0072, 37, 0)),
            9: (0x11, (0x0111,)),
        }, "successors": {0: [3], 3: [4], 4: [6], 6: [9], 9: []}}
        with patch.object(target.audit, "build_dex_control_flow", return_value=cfg), \
             patch.object(target.audit, "invoke_registers", return_value=[1, 2]):
            class FakeDex:
                def method(self, index):
                    return ("Lretrofit2/Call;", "enqueue", "(Lretrofit2/Callback;)V")
            row = target.trace_return_object(FakeDex(), 100, 0)
        self.assertTrue(row["result_move_seen"])
        self.assertEqual(row["result_invoke_uses"], 1)
        self.assertEqual(row["result_return_sites"], 1)
        self.assertEqual(row["abandoned_unknown_states"], 0)

    def test_transport_consumer_classification_redacts_private_symbols(self):
        row = target.classify_http_consumer(
            ("Lretrofit2/Call;", "enqueue", "(Lretrofit2/Callback;)V"),
            True, 0x72)
        self.assertEqual(row, "RETROFIT:ASYNC_REGISTER:RECEIVER:INTERFACE")
        row = target.classify_http_consumer(
            ("LsecretObfuscated;", "hidden", "(Lkotlin/coroutines/Continuation;)V"),
            False, 0x71)
        self.assertEqual(row, "OTHER:CONTINUATION_ARGUMENT:ARGUMENT:OTHER_INVOKE")
        self.assertNotIn("secret", row)
        self.assertNotIn("hidden", row)

    def test_exact_http_argument_word_proof_is_not_selected_source(self):
        class FakeDex:
            def method(self, index):
                return ("Lwrapper;", "await", "(Lretrofit2/Call;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;")
        dex = FakeDex()
        with patch.object(target.audit, "invoke_registers", return_value=[2, 4]):
            valid = target.direct_transport_argument_handoff(dex, 0x71,
                                                              (0x71, 0), {2})
            rejected = target.direct_transport_argument_handoff(dex, 0x71,
                                                                 (0x71, 0), {4})
        self.assertTrue(valid["alias_is_http_typed_argument"])
        self.assertTrue(valid["callee_accepts_continuation"])
        self.assertTrue(valid["callee_return_is_generic_object"])
        self.assertFalse(rejected["alias_is_http_typed_argument"])
        self.assertTrue(rejected["callee_accepts_continuation"])

    def test_signed_consumer_typed_parameter_follows_intra_method_call(self):
        class FakeDex:
            def u16(self, offset):
                return {42: 6, 44: 2}[offset]
            def method(self, index):
                return ("Lretrofit2/Call;", "enqueue", "(Lretrofit2/Callback;)V")
        cfg = {"entry": 0, "by_pc": {
            0: (0x59, (0x0359, 7)),
            2: (0x72, (0x0072, 1, 0)),
            5: (0x11, (0x0411,)),
        }, "successors": {0: [2], 2: [5], 5: []}}
        method = ("Lwrapper;", "await",
                  "(Lretrofit2/Call;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;")
        with patch.object(target.audit, "build_dex_control_flow", return_value=cfg), \\
             patch.object(target.audit, "invoke_registers", return_value=[4, 5]):
            row = target.inspect_exact_transport_consumer_method(
                FakeDex(), method, 0x8, 42)
        self.assertTrue(row["has_typed_http_parameter"])
        self.assertIn("RETROFIT:ASYNC_REGISTER:RECEIVER:INTERFACE",
                      row["invoke_categories"])
        self.assertEqual(row["return_alias_sites"], 1)
        self.assertEqual(row["abandoned_unknown_states"], 0)

    def test_no_move_result_fails_closed(self):
        cfg = {"by_pc": {0: (0x6e, (0x006e, 1, 0)), 3: (0x0e, (0x0e,))},
               "successors": {0: [3], 3: []}}
        with patch.object(target.audit, "build_dex_control_flow", return_value=cfg):
            row = target.trace_return_object(object(), 100, 0)
        self.assertFalse(row["result_move_seen"])
        self.assertEqual(row["result_field_stores"], set())


if __name__ == "__main__":
    unittest.main()
