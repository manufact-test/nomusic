#!/usr/bin/env python3
"""A1-450: typed list/index register adjacency is still not future-only proof."""
import unittest
from unittest.mock import patch
import a1_450_t0_argument_witness as target


def fake(whole=False, lst=False, integer=False, same_list=False, same_index=False):
    return {
        "known_whole_source_setter":whole,
        "typed_list_parameter_present":lst,
        "typed_int_parameter_present":integer,
        "unmodified_list_register_to_t0":same_list,
        "unmodified_int_register_to_t0":same_index,
    }


class SignedT0ArgumentWitnessTests(unittest.TestCase):
    def fixture(self):
        return [
            fake(whole=True), fake(whole=True),
            fake(lst=True,integer=True,same_list=True,same_index=True),
            fake(lst=True,integer=True,same_list=True),
            fake(lst=True,integer=True),
            fake(lst=True), fake(),
        ]

    def test_strong_typed_list_index_handoff_remains_not_future(self):
        report=target.assess(self.fixture())
        self.assertEqual(report["original_t0_invoke_sites"],7)
        self.assertEqual(report["other_than_whole_source_setter_t0_invokes"],5)
        self.assertEqual(report["other_unmodified_list_param_to_t0_count"],2)
        self.assertEqual(report["other_both_unmodified_list_and_index_count"],1)
        self.assertFalse(report["t0_source_list_commit_is_future_only_proven"])
        self.assertFalse(report["current_player_position_and_period_untouched_proven"])
        self.assertFalse(report["fresh_original_fileinfo_on_future_rebind_proven"])
        self.assertFalse(report["may_install_variant3_fix"])

    def test_unknown_register_write_must_fail_closed(self):
        with patch.object(target.audit,"written_register",return_value=None):
            self.assertFalse(target.without_local_overwrite(
                [(0,0x12,(0x12,)),(1,0x71,(0x71,5))],1,1))
        with patch.object(target.audit,"written_register",return_value=1):
            self.assertFalse(target.without_local_overwrite(
                [(0,0x12,(0x12,)),(1,0x71,(0x71,5))],1,1))

    def test_no_write_to_direct_formal_is_only_register_candidate(self):
        self.assertTrue(target.without_local_overwrite(
            [(0,0x00,(0,)),(1,0x71,(0x71,5))],1,1))

    def test_missing_original_seventh_caller_rejects(self):
        with self.assertRaisesRegex(ValueError,"SEVEN_ORIGINAL_T0_INVOCATIONS"):
            target.assess(self.fixture()[:6])

    def test_direct_signature_registers_not_same_future_audio(self):
        class Dex:
            def method(self,index):
                if index!=5: raise AssertionError("unexpected method")
                return target.COMMIT
        with patch.object(target.audit,"instructions",
                          return_value=[(0,0x71,(0x71,5))]):
            with patch.object(target.audit,"typed_parameter_registers",
                              side_effect=[[1],[2]]):
                with patch.object(target.audit,"invoke_registers",
                                  return_value=[0,1,2,3,4,5]):
                    rows=target.inspect_caller(Dex(),
                                              (target.OWNER,"unknown",
                                               "(Ljava/util/List;I)V"),0,12)
        self.assertEqual(len(rows),1)
        self.assertTrue(rows[0]["unmodified_list_register_to_t0"])
        self.assertTrue(rows[0]["unmodified_int_register_to_t0"])
        self.assertFalse(rows[0]["known_whole_source_setter"])


if __name__=="__main__":
    unittest.main()
