#!/usr/bin/env python3
"""Synthetic regression for whole-test-tree legacy marker detection."""
import sys
import tempfile
import unittest
from pathlib import Path

sys.path.insert(0,str(Path(__file__).resolve().parent))
from a1_mainline_current_marker_gate import is_current_test, stale_tests, OLD_MARKER, NEW_MARKER


class CurrentMarkerGateTest(unittest.TestCase):
    def test_scoped_to_tracked_current_tests(self):
        self.assertTrue(is_current_test("android/native-yandex-hooklab/ci/test_a1_x.py"))
        self.assertTrue(is_current_test("android/native-yandex-hooklab/tests/src/XTest.java"))
        self.assertFalse(is_current_test("docs/android/A1-328-HISTORY.md"))
        self.assertFalse(is_current_test("android/native-yandex-hooklab/ci/a1_mainline_current_marker_gate.py"))

    def test_full_repo_contains_no_legacy_expectations(self):
        root=Path(__file__).resolve().parents[3]
        self.assertEqual(stale_tests(root),[])

    def test_markers_are_distinct(self):
        self.assertNotEqual(OLD_MARKER,NEW_MARKER)


if __name__ == "__main__":
    unittest.main()
