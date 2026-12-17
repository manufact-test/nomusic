#!/usr/bin/env python3
"""A1-414 deterministic local tests for bounded signed callgraph classifier."""
import unittest
from unittest.mock import patch
import a1_414_signed_item_fileinfo_reachability_audit as target


class FakeDex:
    def __init__(self, targets):
        self.targets=targets
    def method(self, index):
        return self.targets[index]


class SignedItemReachabilityTest(unittest.TestCase):
    def test_exact_boundaries_do_not_imply_audio_success(self):
        item=("LA14;","obfuscated","(LOf6;)V")
        get=("LOther;","next","()V")
        dex=FakeDex({1:get,2:("Lcom/yandex/music/shared/player/content/remote/fileinfo/FileInfoApi;","x","(Ljava/lang/String;)V"),
                     3:("Landroidx/media3/exoplayer/d;","e","(LSl6;J)V")})
        def instructions(_dex, offset):
            return iter({
                1:[(0,0x6e,[0,1])],
                2:[(0,0x6e,[0,2]),(1,0x6e,[0,3])],
            }.get(offset,[]))
        with patch.object(target.audit, "instructions", side_effect=instructions):
            r=target.bounded_forward(item,{item:(dex,1),get:(dex,2)})
        self.assertTrue(r["bounded"])
        self.assertTrue(r["fileinfo_and_source_setter_reached_together"])
        self.assertFalse(r["same_track_position_and_audio_continuity_proven"])
        self.assertEqual(r["minimum_call_depths"]["FILEINFO_API"],2)

    def test_source_only_is_not_fileinfo(self):
        item=("LA14;","candidate","(LOf6;)V")
        dex=FakeDex({1:("Landroidx/media3/exoplayer/d;","e","(LSl6;J)V")})
        with patch.object(target.audit,"instructions",return_value=iter([(0,0x6e,[0,1])])):
            r=target.bounded_forward(item,{item:(dex,1)})
        self.assertFalse(r["fileinfo_and_source_setter_reached_together"])

    def test_media3_prepare_is_not_fileinfo(self):
        m=("Landroidx/media3/exoplayer/d;","prepare","()V")
        self.assertEqual(target.boundary_role(m),"PLAYER_PREPARE")
        self.assertEqual(target.boundary_role(
            ("Landroidx/media3/exoplayer/d;","stop","()V")),"PLAYER_STOP")
        self.assertNotEqual(target.boundary_role(m),"FILEINFO_API")


if __name__=="__main__":
    unittest.main()
