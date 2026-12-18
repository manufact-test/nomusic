#!/usr/bin/env python3
"""A1-444: no static DTO-type or direct call adjacency implies source GO."""
import unittest
from unittest.mock import patch

import a1_444_source_boundary_decision_audit as target


def m(name, proto="()V"):
    return ("Lsynthetic;", name, proto)


def evidence(*, typed=False, signature=False, fields=False, type_op=False,
             callees=(), source_root=False, source_owner=False,
             callbacks=0, receivers=0, suspend=0):
    return {
        "typed_dto": typed, "has_dto_signature": signature,
        "has_dto_field": fields, "has_dto_type_opcode": type_op,
        "callee_set": set(callees), "calls_source_root": source_root,
        "calls_source_owner": source_owner,
        "retrofit_callback_calls": callbacks,
        "retrofit_call_receiver_count": receivers, "suspend_calls": suspend,
    }


class OriginalAsyncSourceBoundaryTests(unittest.TestCase):
    def test_strong_direct_dto_source_proximity_still_not_audio_proof(self):
        src = m("source")
        dto = m("dto")
        typed = {dto: evidence(typed=True, source_root=True, source_owner=True,
                               callees=(src,), type_op=True)}
        source = {src: evidence(typed=True, signature=True,
                                callees=(dto,))}
        result = target.assess(typed, source, {}, {src})
        self.assertEqual(result["dto_method_directly_calls_exact_source_root_count"], 1)
        self.assertEqual(result["source_root_directly_calls_typed_dto_method_count"], 1)
        self.assertEqual(result["source_roots_with_explicit_dto_type_count"], 1)
        self.assertFalse(result["future_only_source_choice_gate_proven"])
        self.assertFalse(result["same_unopened_period_before_first_open_proven"])
        self.assertFalse(result["may_modify_audio_runtime"])

    def test_absence_of_direct_dto_source_join_is_not_no_go(self):
        src = m("source")
        dto = m("dto")
        report = target.assess({dto: evidence(typed=True)},
                               {src: evidence()}, {}, {src})
        self.assertEqual(report["dto_and_source_direct_same_method_count"], 0)
        self.assertEqual(report["dto_method_directly_calls_exact_source_root_count"], 0)
        self.assertEqual(report["verdict"],
                         "A1_444_ORIGINAL_ASYNC_TO_SELECTED_FUTURE_SOURCE_NOT_ATTESTED")
        self.assertFalse(report["exact_signed_fileinfo_response_value_to_source_proven"])

    def test_exact_typed_method_without_actual_value_flow_not_go(self):
        dto = next(iter(target.DTO))
        method = ("Lx;", "some", "(" + dto + ")V")
        with patch.object(target.audit, "instructions", return_value=[]):
            row = target.method_evidence(object(), method, 100)
        self.assertTrue(row["typed_dto"])
        self.assertTrue(row["has_dto_signature"])
        self.assertFalse(row["calls_source_root"])

    def test_declared_callback_transport_is_only_structural(self):
        with patch.object(target.audit, "instructions", return_value=[
            (0, 0x72, (0x72, 10)),
            (3, 0x71, (0x71, 11)),
        ]):
            class Dex:
                def method(self, index):
                    if index == 10:
                        return ("Lretrofit2/Call;", "hidden",
                                "(Lretrofit2/Callback;)V")
                    return ("Lsynthetic;", "fetch",
                            "(Lkotlin/coroutines/Continuation;)Ljava/lang/Object;")
            row = target.method_evidence(Dex(), m("holder"), 100)
        self.assertEqual(row["retrofit_callback_calls"], 1)
        self.assertEqual(row["retrofit_call_receiver_count"], 1)
        self.assertEqual(row["suspend_calls"], 1)
        self.assertFalse(row["typed_dto"])


if __name__ == "__main__":
    unittest.main()
