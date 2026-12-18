#!/usr/bin/env python3
"""A1-414 static natural events: bounded, disjoint, no runtime controls."""
import sys
import unittest
from pathlib import Path

sys.path.insert(0, str(Path(__file__).parent))
import a1_414_signed_natural_lifecycle_audit as natural


class NaturalEventTest(unittest.TestCase):
    def test_activity_resume_is_new_scope(self):
        self.assertEqual(natural.event_role(("Lapp;", "onResume", "()V")),
                         "ACTIVITY_RESUME")
        self.assertEqual(natural.event_role(("Lapp;", "onAudioFocusChange", "(I)V")),
                         "AUDIO_FOCUS")
        self.assertEqual(natural.event_role(("Lapp;", "onAudioDevicesAdded", "()V")),
                         "AUDIO_ROUTE")

    def test_not_repeating_old_refresh_retry_or_media_commands(self):
        for name in ("refresh", "reload", "onCustomAction", "onCommand",
                     "onPlayFromMediaId", "setMediaItem", "retry", "onAvailable"):
            self.assertIsNone(natural.event_role(("Lapp;", name, "()V")))

    def test_reverse_graph_has_exact_depth(self):
        graph = {
            ("Lfile;", "get", "()V"): {("Lbridge;", "a", "()V")},
            ("Lbridge;", "a", "()V"): {("Lapp;", "onResume", "()V")},
        }
        depths, truncated = natural.reverse_depths(
            graph, {("Lfile;", "get", "()V")}, max_depth=3)
        self.assertEqual(depths[("Lapp;", "onResume", "()V")], 2)
        self.assertFalse(truncated)

    def test_cycle_is_bounded(self):
        a = ("La;", "a", "()V")
        b = ("Lb;", "b", "()V")
        depths, truncated = natural.reverse_depths(
            {a:{b}, b:{a}}, {a}, max_depth=8, max_nodes=10)
        self.assertFalse(truncated)
        self.assertEqual(len(depths), 2)

    def test_never_infer_unreached_target(self):
        depth, _ = natural.reverse_depths(
            {("Lz;", "z", "()V"):{("Lb;", "b", "()V")}},
            {("Lz;", "z", "()V")}, max_depth=2)
        self.assertIsNone(depth.get(("Lapp;", "onResume", "()V")))


if __name__ == "__main__":
    unittest.main()
