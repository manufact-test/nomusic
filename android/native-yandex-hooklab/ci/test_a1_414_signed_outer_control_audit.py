#!/usr/bin/env python3
"""A1-414 upper-level original action scoping, synthetic only."""
import unittest
import a1_414_signed_outer_control_audit as target


class UpperControlAuditTests(unittest.TestCase):
    def test_quality_and_refresh_only_from_publisher(self):
        self.assertIn("QUALITY", target.semantic_categories((
            "Lcom/yandex/music/player/PlaybackQuality;", "update", "()V")))
        self.assertIn("REFRESH", target.semantic_categories((
            "Lcom/yandex/music/player/NowPlaying;", "refresh", "()V")))
        self.assertEqual(target.semantic_categories((
            "Lcom/example/SomeQuality;", "refresh", "()V")), [])

    def test_only_exact_session_action_is_candidate(self):
        self.assertIn("MEDIASESSION", target.semantic_categories((
            "Lsome/Obfuscated;", "onCustomAction",
            "(Ljava/lang/String;Landroid/os/Bundle;)V")))
        self.assertIn("MEDIASESSION", target.semantic_categories((
            "Lsome/Obfuscated;", "onPlayFromMediaId",
            "(Ljava/lang/String;Landroid/os/Bundle;)V")))
        self.assertEqual(target.semantic_categories((
            "Lunknown/Thing;", "dispatch", "()V")), [])

    def test_no_player_api_is_treated_as_original_fileinfo_without_boundary(self):
        self.assertIsNone(target.reach.boundary_role((
            "Landroidx/media3/exoplayer/d;", "prepare", "(Z)V")))
        self.assertEqual(target.reach.boundary_role((
            "Landroidx/media3/exoplayer/d;", "stop", "()V")), "PLAYER_STOP")


if __name__=="__main__":
    unittest.main()
