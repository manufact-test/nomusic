#!/usr/bin/env python3
"""A1-441: static ancestor overlap is *not* enough to select audio."""
import unittest
from a1_441_future_source_choice_callgraph import summarize_layers, is_coroutine_shape


def m(owner, method="run", sig="()V"):
    return (owner, method, sig)


class FutureSourceChoiceTests(unittest.TestCase):
    def test_overlap_only_at_depth_two_is_candidate_not_go(self):
        f = [{m("Lf;")}, {m("Lf_parent;")}, {m("Lcommon;")}]
        s = [{m("Ls;")}, {m("Ls_parent;")}, {m("Lcommon;")}]
        report = summarize_layers(f, s)
        self.assertEqual(report["same_depth_ancestor_overlap_counts"], [0, 0, 1])
        self.assertEqual(report["cumulative_ancestor_overlap_counts"], [0, 0, 1])
        self.assertFalse(report["future_only_source_choice_gate_proven"])
        self.assertFalse(report["may_change_audio_runtime"])
        self.assertNotIn("Lcommon;", str(report))

    def test_offset_depth_cumulative_overlap_is_not_selected_source_proof(self):
        shared = m("Lshared;")
        f = [{m("Lf;")}, {shared}, set()]
        s = [{m("Ls;")}, {m("Ltwo;")}, {shared}]
        report = summarize_layers(f, s)
        self.assertEqual(report["same_depth_ancestor_overlap_counts"], [0, 0, 0])
        self.assertEqual(report["cumulative_ancestor_overlap_counts"], [0, 0, 1])
        self.assertFalse(report["same_selected_track_edition_period_proven"])

    def test_coroutine_signature_is_only_a_shape_hint(self):
        self.assertTrue(is_coroutine_shape(m("Lfoo;", "invokeSuspend",
            "(Ljava/lang/Object;)Ljava/lang/Object;")))
        self.assertTrue(is_coroutine_shape(m("Lfoo;", "fetch",
            "(Lkotlin/coroutines/Continuation;)Ljava/lang/Object;")))
        self.assertFalse(is_coroutine_shape(m("Lfoo;", "fetch", "()V")))

    def test_mismatched_layers_fail_closed(self):
        with self.assertRaisesRegex(ValueError, "A1_441_LAYER_MISMATCH"):
            summarize_layers([{m("Lf;")}], [{m("Ls;")}, {m("Ls2;")}])


if __name__ == "__main__":
    unittest.main()
