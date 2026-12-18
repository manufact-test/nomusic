#!/usr/bin/env python3
"""A1-449: classify original T0 callers without claiming current isolation."""
import unittest
from unittest.mock import patch
import a1_449_t0_future_only_internal_paths as target


def row(setter=False, list_formal=False, single_formal=False, media=False,
        singleton=0, queue=0, fields=0):
    return {
        "is_known_whole_source_setter":setter,
        "has_list_parameter":list_formal,
        "has_single_source_parameter":single_formal,
        "has_public_mediaitem_parameter":media,
        "direct_t0_call_count":1,
        "singleton_builder_calls":singleton,
        "direct_queue_method_calls":queue,
        "direct_player_field_writes":fields,
        "direct_queue_field_writes":0,
    }


class SignedT0FutureOnlyTests(unittest.TestCase):
    def fixture(self):
        return [
            row(setter=True, single_formal=True, singleton=1),
            row(setter=True, single_formal=True, singleton=1),
            row(list_formal=True),
            row(list_formal=True, queue=1),
            row(single_formal=True, fields=1),
            row(list_formal=True),
            row(media=True),
        ]

    def test_exact_seven_callers_are_still_not_safe_future_rebind(self):
        out=target.assess(self.fixture())
        self.assertEqual(out["original_exact_t0_direct_caller_method_count"],7)
        self.assertEqual(out["known_whole_source_setter_callers"],2)
        self.assertEqual(out["other_t0_caller_count"],5)
        self.assertEqual(out["other_callers_with_list_parameter"],3)
        self.assertEqual(out["other_callers_writing_player_fields"],1)
        self.assertFalse(out["source_list_commit_is_future_only_proven"])
        self.assertFalse(out["future_original_fileinfo_refetched_proven"])
        self.assertFalse(out["can_install_variant3_fix"])

    def test_t0_multiple_invokes_count_as_one_caller_not_false_failure(self):
        rows=self.fixture()
        rows[2]["direct_t0_call_count"]=2
        out=target.assess(rows)
        self.assertEqual(out["original_exact_t0_direct_caller_method_count"],7)
        self.assertEqual(out["exact_t0_invoke_site_count"],8)
        self.assertFalse(out["active_current_playlist_untouched_proven"])

    def test_six_callers_reject_wrong_original(self):
        with self.assertRaisesRegex(ValueError,"SEVEN_T0_CALLERS"):
            target.assess(self.fixture()[:-1])

    def test_caller_shape_does_not_prove_exact_future_holder(self):
        method=(target.OWNER,"unknown","(Ljava/util/List;)V")
        with patch.object(target.audit,"instructions",
                          return_value=[(0,0x71,(0x71,5))]):
            class Dex:
                def method(self,index):
                    self.called=index
                    return target.COMMIT
            res=target.inspect_exact_caller(Dex(),method,100)
        self.assertTrue(res["has_list_parameter"])
        self.assertEqual(res["direct_t0_call_count"],1)
        self.assertFalse(res["is_known_whole_source_setter"])


if __name__=="__main__":
    unittest.main()
