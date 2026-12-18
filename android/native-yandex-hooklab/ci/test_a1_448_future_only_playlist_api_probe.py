#!/usr/bin/env python3
"""A1-448: public replace name is not selected future source or audible proof."""
import unittest
import a1_448_future_only_playlist_api_probe as probe


class FutureOnlyPlaylistApiTests(unittest.TestCase):
    def test_existing_named_replace_does_not_infer_future_safety(self):
        iface={(probe.PLAYER_IFACE,"replaceMediaItems","(IILjava/util/List;)V"),
               (probe.PLAYER_IFACE,"getCurrentMediaItemIndex","()I")}
        concrete={(probe.EXO,"T0","(Ljava/util/List;IJZ)V")}
        result=probe.assess(iface,concrete,{
            next(iter(concrete)):{"calls_commit":False,"source_typed":True}})
        self.assertTrue(result["named_public_replace_method_found"])
        self.assertTrue(result["public_current_index_named_method_found"])
        self.assertFalse(result["noncurrent_only_immutable_playlist_replacement_proven"])
        self.assertFalse(result["new_fileinfo_and_source_read_for_n_plus_one_proven"])
        self.assertFalse(result["can_install_variant3_fix"])

    def test_absence_of_public_method_is_not_proof_no_internal_rebind(self):
        result=probe.assess(set(),set(),{})
        self.assertFalse(result["original_media3_player_interface_present"])
        self.assertFalse(result["named_public_replace_method_found"])
        self.assertFalse(result["can_install_variant3_fix"])

    def test_t0_source_list_commit_is_not_future_only(self):
        source=probe.COMMIT
        result=probe.assess(set(),{source},{source:{
            "calls_commit":True,"source_typed":True}})
        self.assertEqual(result["concrete_exoplayer_calls_whole_source_list_commit_count"],1)
        self.assertFalse(result["same_future_mediaitem_source_identity_proven"])
        self.assertFalse(result["existing_audio_continuity_proven"])

    def test_public_interface_but_no_selected_yandex_player_join(self):
        result=probe.assess({(probe.PLAYER_IFACE,"replaceMediaItem","(ILjava/lang/Object;)V")},
                             {(probe.EXO,"unknown","()V")},{})
        self.assertTrue(result["named_public_replace_method_found"])
        self.assertFalse(result["public_replace_implemented_by_selected_yandex_player_proven"])
        self.assertFalse(result["can_request_phone_test"])


if __name__=="__main__":
    unittest.main()
