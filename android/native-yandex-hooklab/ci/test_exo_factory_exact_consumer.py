#!/usr/bin/env python3
"""Exact typed Exo factory scope, fail-closed fixtures."""
import unittest
from exo_factory_exact_consumer import (
    EXO_FACTORY, RDS_FACTORY, SOURCE_FACTORY_INTERFACE, related_method,
    LG_LB_BUILD, LL_LB_ADAPT, AS2_CONSTRUCTOR, LIr8_CONSTRUCTOR, EXACT_DIRECT_TARGETS,
    MEDIA_SOURCE_CANDIDATE,
)


class ExoFactoryExactConsumerTests(unittest.TestCase):
    def test_exact_factories_matched(self):
        self.assertTrue(related_method(EXO_FACTORY))
        self.assertTrue(related_method(RDS_FACTORY))

    def test_type_only_exact_factory_interface(self):
        self.assertTrue(related_method(("Lholder;", "x", "(" + SOURCE_FACTORY_INTERFACE + ")V")))
        self.assertTrue(related_method(("Lholder;", "y", "()" + SOURCE_FACTORY_INTERFACE)))
        self.assertTrue(related_method((SOURCE_FACTORY_INTERFACE, "for", "()LCC2;")))
        self.assertFalse(related_method(("Lholder;", "x", "(Ljava/lang/Object;)V")))

    def test_focused_adapter_targets_only(self):
        self.assertEqual(len(EXACT_DIRECT_TARGETS), 4)
        self.assertIn(LG_LB_BUILD, EXACT_DIRECT_TARGETS)
        self.assertIn(LL_LB_ADAPT, EXACT_DIRECT_TARGETS)
        self.assertIn(AS2_CONSTRUCTOR, EXACT_DIRECT_TARGETS)
        self.assertIn(LIr8_CONSTRUCTOR, EXACT_DIRECT_TARGETS)
        self.assertNotIn(("LfT2;", "equals", "(Ljava/lang/Object;)Z"), EXACT_DIRECT_TARGETS)

    def test_source_candidate_is_grounded_from_exact_adapter(self):
        self.assertEqual(MEDIA_SOURCE_CANDIDATE, "LZB3;")
        self.assertNotEqual(MEDIA_SOURCE_CANDIDATE, "LOr2$a;")

    def _valid_adapter_events(self):
        factory_ordinal = 10
        child_new_ordinal = 18
        child_ctor_ordinal = 20
        return_ordinal = 25
        factory_producer = {
            "owner": EXO_FACTORY[0], "method": EXO_FACTORY[1],
            "signature": EXO_FACTORY[2], "ordinal": factory_ordinal,
        }
        child_producer = {
            "kind": "NEW_INSTANCE", "type": "LIr8;",
            "ordinal": child_new_ordinal,
        }
        return [
            {
                "ordinal": factory_ordinal,
                "kind": "CALL_ARGUMENT_PROVENANCE",
                "callee": {"owner": EXO_FACTORY[0], "method": EXO_FACTORY[1],
                           "signature": EXO_FACTORY[2]},
                "reference_arguments": [{
                    "argument_position": 1, "declared_argument_type": "LQAa;",
                    "identity_origins": [{
                        "identity_type": "EXTRA_OBJECT:LQAa;",
                        "origins": ["CALLER_TYPED_PARAMETER"],
                    }],
                }],
            },
            {
                "ordinal": child_ctor_ordinal,
                "kind": "CALL_ARGUMENT_PROVENANCE",
                "callee": {"owner": LIr8_CONSTRUCTOR[0], "method": LIr8_CONSTRUCTOR[1],
                           "signature": LIr8_CONSTRUCTOR[2]},
                "reference_arguments": [
                    {"argument_position": 0, "declared_argument_type": "LIr8;",
                     "producer": child_producer},
                    {"argument_position": 1, "declared_argument_type": "LOf6;",
                     "identity_origins": [{
                         "identity_type": "EXTRA_OBJECT:LOf6;",
                         "origins": ["CALLER_TYPED_PARAMETER"],
                     }]},
                    {"argument_position": 2, "declared_argument_type": "LCC2$a;",
                     "producer": factory_producer},
                ],
            },
            {
                "ordinal": return_ordinal,
                "kind": "RETURN_TYPED_IDENTITY",
                "identity_type": "EXTRA_OBJECT:LIr8;",
                "producer": child_producer,
            },
        ]

    def test_outer_source_adapter_proves_entry_child_return(self):
        from exo_factory_exact_consumer import source_adapter_entry_child_return_order
        result = source_adapter_entry_child_return_order(self._valid_adapter_events())
        self.assertEqual(result["status"], "ENTRY_CHILD_RETURN")
        self.assertTrue(result["same_descriptor_parameter_reaches_inner_factory"])
        self.assertTrue(result["same_child_item_parameter_reaches_constructor"])
        self.assertTrue(result["same_inner_factory_result_reaches_child_constructor"])
        self.assertTrue(result["same_constructed_child_instance_returned"])

    def test_child_constructor_before_inner_factory_is_rejected(self):
        from exo_factory_exact_consumer import source_adapter_entry_child_return_order
        events = self._valid_adapter_events()
        events[0]["ordinal"] = 22
        events[0]["reference_arguments"][0]["producer"] = {
            "owner": EXO_FACTORY[0], "method": EXO_FACTORY[1],
            "signature": EXO_FACTORY[2], "ordinal": 22,
        }
        events[1]["reference_arguments"][2]["producer"] = {
            "owner": EXO_FACTORY[0], "method": EXO_FACTORY[1],
            "signature": EXO_FACTORY[2], "ordinal": 22,
        }
        result = source_adapter_entry_child_return_order(events)
        self.assertEqual(result["status"], "INNER_FACTORY_NOT_BEFORE_CHILD")

    def test_wrong_factory_result_is_rejected(self):
        from exo_factory_exact_consumer import source_adapter_entry_child_return_order
        events = self._valid_adapter_events()
        events[1]["reference_arguments"][2]["producer"]["owner"] = "Lother;"
        result = source_adapter_entry_child_return_order(events)
        self.assertEqual(result["status"], "EXACT_FACTORY_RESULT_NOT_PASSED_TO_CHILD")

    def test_wrong_child_item_identity_is_rejected(self):
        from exo_factory_exact_consumer import source_adapter_entry_child_return_order
        events = self._valid_adapter_events()
        events[1]["reference_arguments"][1]["identity_origins"][0]["origins"] = [
            "FIELD_READ_FROM_OTHER_RECEIVER"
        ]
        result = source_adapter_entry_child_return_order(events)
        self.assertEqual(result["status"], "CHILD_ITEM_PARAMETER_IDENTITY_MISSING")

    def test_different_child_return_object_is_rejected(self):
        from exo_factory_exact_consumer import source_adapter_entry_child_return_order
        events = self._valid_adapter_events()
        events[2]["producer"] = {
            "kind": "NEW_INSTANCE", "type": "LIr8;", "ordinal": 19,
        }
        result = source_adapter_entry_child_return_order(events)
        self.assertEqual(result["status"], "EXACT_CHILD_NOT_RETURNED_BY_ADAPTER")

    def test_missing_child_return_is_rejected(self):
        from exo_factory_exact_consumer import source_adapter_entry_child_return_order
        events = self._valid_adapter_events()[:2]
        result = source_adapter_entry_child_return_order(events)
        self.assertEqual(result["status"], "EXACT_CHILD_NOT_RETURNED_BY_ADAPTER")

    def test_no_track_wrapper_or_mediaitem_false_bridge(self):
        self.assertFalse(related_method(("Lother;", "x", "(LtCa;)LOf6;")))
        self.assertFalse(related_method(("LsO7;", "Z", "(ILOf6;)V")))


if __name__ == "__main__":
    unittest.main()
