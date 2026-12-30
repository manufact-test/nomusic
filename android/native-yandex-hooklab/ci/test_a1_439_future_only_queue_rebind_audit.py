#!/usr/bin/env python3
"""A1-439 negative gates: a queue slot write cannot be mistaken for an audio fix."""
import unittest
from a1_439_future_only_queue_rebind_audit import evaluate


def fixture():
    return {
        "verdict": "NATIVE_QUEUE_SLOT_ROLE_MAP_STATIC_ONLY",
        "verified_six_signed_dex": 6,
        "slot_aliases_have_no_exported_private_field_names": True,
        "replacement_audio_connected": False,
        "exact_queue_front_successor": {
            "old_front_to_exact_holder_successor_to_new_front": True,
        },
        "queue_holder_role_rows": [
            {"method": ["Lqueue;", "front", "()V"], "events": [
                {"pc": 5, "slot": "SLOT_A", "action": "WRITE"}]},
            {"method": ["Lqueue;", "active", "()V"], "events": [
                {"pc": 6, "slot": "SLOT_B", "action": "WRITE"}]},
            {"method": ["Lqueue;", "maybe_next", "()V"], "events": [
                {"pc": 3, "slot": "SLOT_C", "action": "WRITE"}]},
            {"method": ["Lqueue;", "peek", "()V"], "events": [
                {"pc": 7, "slot": "SLOT_B", "action": "READ"}]},
        ]
    }


class FutureQueueAuditTests(unittest.TestCase):
    def test_selected_or_front_writes_are_forbidden(self):
        result = evaluate(fixture())
        self.assertEqual(result["unsafe_front_or_selected_slot_writers"], 2)
        self.assertEqual(result["opaque_other_slot_writer_candidates"], 1)
        self.assertEqual(result["pure_read_or_no_direct_holder_write"], 1)
        self.assertFalse(result["future_only_scope_proven"])
        self.assertFalse(result["can_install_owner_audio_fix"])
        self.assertFalse(result["fresh_original_fileinfo_request_proven"])
        self.assertEqual(len(result["opaque_candidate_shapes"]), 1)
        self.assertFalse(result["opaque_candidate_shapes"][0]["takes_holder_argument"])
        self.assertFalse(result["opaque_candidate_shapes"][0]["writes_bounded_holder_successor"])
        self.assertNotIn("maybe_next", str(result))
        self.assertEqual(result["verdict"], "A1_439_NO_PROVEN_FUTURE_ONLY_REBIND")

    def test_holder_next_mutation_is_not_automatically_safe(self):
        report = fixture()
        report["bounded_queue_register_microtraces"] = {
            "Lqueue;peek()V": [
                {"pc": 4, "action": "HOLDER_NEXT_TYPED_FIELD", "operation": "WRITE"}
            ]
        }
        result = evaluate(report)
        self.assertEqual(result["bounded_holder_next_mutator_candidates"], 1)
        self.assertEqual(result["pure_read_or_no_direct_holder_write"], 0)
        self.assertEqual(len(result["opaque_candidate_shapes"]), 2)
        self.assertTrue(any(x["writes_bounded_holder_successor"]
            for x in result["opaque_candidate_shapes"]))
        self.assertFalse(result["future_only_scope_proven"])
        self.assertFalse(result["can_install_owner_audio_fix"])

    def test_never_treat_an_opaque_slot_as_a_confirmed_future_cache(self):
        report = fixture()
        report["queue_holder_role_rows"][2]["events"][0]["slot"] = "SLOT_D"
        self.assertEqual(evaluate(report)["opaque_other_slot_writer_candidates"], 1)
        self.assertFalse(evaluate(report)["future_only_scope_proven"])

    def test_rejects_unsigned_and_unsafely_redacted_input(self):
        report = fixture()
        report["verified_six_signed_dex"] = 5
        with self.assertRaisesRegex(ValueError, "SIX_SIGNED_DEX"):
            evaluate(report)
        report = fixture()
        report["slot_aliases_have_no_exported_private_field_names"] = False
        with self.assertRaisesRegex(ValueError, "PRIVATE_FIELD_NAMES"):
            evaluate(report)

    def test_no_sound_evidence_from_selected_queue_census(self):
        report = fixture()
        report["replacement_audio_connected"] = True
        with self.assertRaisesRegex(ValueError, "CANNOT_ATTEST_SOUND"):
            evaluate(report)
        report = fixture()
        report["queue_holder_role_rows"][2]["events"][0]["slot"] = "publisher_field_name"
        with self.assertRaisesRegex(ValueError, "SLOT_ALIAS"):
            evaluate(report)


if __name__ == "__main__":
    unittest.main()
