#!/usr/bin/env python3
"""A1-414 offline role/shape regressions. Never runs original playback."""
import unittest
import a1_414_signed_current_mediaitem_reload_audit as target


class MediaItemReloadRoleContractTest(unittest.TestCase):
    def test_exact_mediaitem_parameter_is_required(self):
        self.assertEqual(target.role((
            "Landroidx/media3/exoplayer/d;", "setMediaItem",
            "(Landroidx/media3/common/MediaItem;)V")), "SET_ITEM")
        self.assertIsNone(target.role((
            "Landroidx/media3/exoplayer/d;", "setMediaItem",
            "(Ljava/lang/String;)V")))
        self.assertEqual(target.role((
            "Landroidx/media3/common/Player;", "replaceMediaItem",
            "(ILandroidx/media3/common/MediaItem;)V")), "REPLACE_ITEM")

    def test_stop_with_boolean_is_not_noarg_stop(self):
        self.assertEqual(target.role((
            "Landroidx/media3/exoplayer/d;", "stop", "()V")), "STOP_NOARG")
        self.assertEqual(target.role((
            "Landroidx/media3/exoplayer/d;", "stop", "(Z)V")), "STOP_WITH_ARGS")
        self.assertEqual(target.role((
            "Landroidx/media3/exoplayer/d;", "prepare", "()V")), "PREPARE")
        self.assertIsNone(target.role((
            "Landroidx/media3/exoplayer/d;", "prepare", "(Z)V")))

    def test_opaque_names_not_accepted_as_mediaitem_mutation(self):
        self.assertIsNone(target.role((
            "LcA9;", "extends",
            "(Landroidx/media3/common/MediaItem;)V")))
        self.assertIsNone(target.role((
            "Landroidx/media3/exoplayer/d;", "a",
            "(Landroidx/media3/common/MediaItem;)V")))

    def test_obfuscated_signed_item_abi_is_not_automatically_safe(self):
        self.assertTrue(target.typed_item_abi((
            "LA14;", "a", "(LOf6;)V")))
        self.assertTrue(target.typed_item_abi((
            "LsO7;", "obfuscated", "(ILOf6;)V")))
        self.assertFalse(target.typed_item_abi((
            "Landroidx/media3/exoplayer/d;", "e", "(LSl6;J)V")))
        self.assertFalse(target.typed_item_abi((
            "LiLb;", "<init>", "(LOf6;)V")))
        self.assertFalse(target.typed_item_abi((
            "LA14;", "a", "(Landroidx/media3/common/MediaItem;)V")))

    def test_source_restart_is_not_new_mediaitem(self):
        self.assertEqual(target.role((
            "Landroidx/media3/common/Player;", "setMediaSource",
            "(Landroidx/media3/exoplayer/source/MediaSource;)V")), "SET_SOURCE")
        self.assertEqual(target.role((
            "Landroidx/media3/common/Player;", "setMediaItems",
            "(Ljava/util/List;Z)V")), "SET_ITEMS")
        self.assertNotEqual(target.role((
            "Landroidx/media3/exoplayer/d;", "setMediaSource",
            "(Landroidx/media3/exoplayer/source/MediaSource;)V")), "SET_ITEM")


if __name__=="__main__":
    unittest.main()
