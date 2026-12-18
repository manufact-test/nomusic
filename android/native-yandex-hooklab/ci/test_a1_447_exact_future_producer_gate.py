#!/usr/bin/env python3
"""A1-447 signed original structural adjacency must never become future GO."""
import unittest
from unittest.mock import patch

import a1_447_exact_future_producer_gate as target


def fake(refs=(), source_call=False, dto_to_item=False, dto_to_src=False, dto_to_track=False):
    return {
        "refs": set(refs),
        "calls_source_root": source_call,
        "calls_fileinfo_api": False,
        "typed_fileinfo_to_item": dto_to_item,
        "typed_fileinfo_to_source": dto_to_src,
        "typed_fileinfo_to_track": dto_to_track,
    }


class SignedFutureProducerTests(unittest.TestCase):
    def test_strongest_type_adjacency_still_requires_exact_future_witness(self):
        same = fake(("FILEINFO_DTO","MEDIA_ITEM","SOURCE","TRACK"),
                    True, True, True, True)
        outcome = target.assess({("Lx;","call","()V"):same},
                                {("Ly;","suspend","()V"):same},
                                {("Lx;","call","()V"):same})
        self.assertEqual(outcome["fileinfo_caller_with_typed_source_count"], 1)
        self.assertEqual(outcome["coroutine_consumer_with_typed_media_item_count"], 1)
        self.assertEqual(outcome["consumer_directly_calls_exact_source_root_count"], 1)
        self.assertFalse(outcome["original_future_mediaitem_identity_attested"])
        self.assertFalse(outcome["same_unopened_future_source_before_first_open_proven"])
        self.assertFalse(outcome["can_install_variant2_staging_or_runtime"])
        self.assertFalse(outcome["can_request_phone_test"])

    def test_no_typed_edges_does_not_prove_global_impossibility(self):
        report = target.assess({}, {}, {})
        self.assertEqual(report["coroutine_consumer_with_typed_source_count"], 0)
        self.assertFalse(report["global_variant2_impossibility_proven"])

    def test_matching_type_cannot_infer_any_other_type(self):
        self.assertEqual(target.matching_kinds(target.MODEL_TYPES["MEDIA_ITEM"]),
                         {"MEDIA_ITEM"})
        self.assertEqual(target.matching_kinds(target.MODEL_TYPES["TRACK"]),
                         {"TRACK"})
        self.assertEqual(target.matching_kinds("Lunknown;"), set())

    def test_same_class_method_without_dataflow_is_not_join(self):
        method = ("Lholder;","source","(LOf6;)V")
        with patch.object(target.audit, "instructions", return_value=[]):
            row = target.inspect_method(object(), method, 100, set())
        self.assertIn("MEDIA_ITEM", row["refs"])
        self.assertNotIn("FILEINFO_DTO", row["refs"])
        self.assertFalse(row["typed_fileinfo_to_item"])

    def test_structural_field_reads_do_not_assert_selected_identity(self):
        field_index=2
        class Dex:
            def field_id(self, i):
                assert i==field_index
                return ("Lholder;","opaque",target.MODEL_TYPES["MEDIA_ITEM"])
            def method(self, i):
                raise AssertionError("Unexpected invoke")
        with patch.object(target.audit, "instructions",
                          return_value=[(0,0x54,(0x54,field_index))]):
            with patch.object(target.audit, "field_id",
                              side_effect=lambda dex, index: Dex().field_id(index)):
                row=target.inspect_method(Dex(),("Lholder;","f","()V"),33,set())
        self.assertIn("MEDIA_ITEM",row["refs"])
        self.assertFalse(row["calls_source_root"])
        self.assertFalse(row["typed_fileinfo_to_item"])


if __name__ == "__main__":
    unittest.main()
