import unittest

from a1_private_original_track_duration_source import (
    DURATION_FIELD_LABELS, DURATION_GETTER_LABELS, MODELS,
    duration_field_label, duration_getter_label, is_original_model,
)


class OriginalTrackDurationSourceTest(unittest.TestCase):
    def test_scope_is_exact_original_track_and_album_models(self):
        self.assertEqual(set(MODELS), {"track", "album"})
        self.assertTrue(is_original_model(MODELS["track"]))
        self.assertTrue(is_original_model(MODELS["album"]))
        self.assertFalse(is_original_model("Lother/Track;"))

    def test_only_explicit_duration_field_names_are_candidates(self):
        self.assertEqual("duration_ms", duration_field_label("durationMs"))
        self.assertEqual("duration_ms", duration_field_label("duration_ms"))
        self.assertEqual("duration_us", duration_field_label("durationUs"))
        self.assertEqual("duration", duration_field_label("length"))
        self.assertIsNone(duration_field_label("numericField"))
        self.assertIsNone(duration_field_label("title"))

    def test_only_explicit_duration_getter_names_are_candidates(self):
        self.assertEqual("duration_ms", duration_getter_label("getDurationMs"))
        self.assertEqual("duration", duration_getter_label("getDuration"))
        self.assertEqual("duration_us", duration_getter_label("getDurationUs"))
        self.assertIsNone(duration_getter_label("getValue"))
        self.assertIsNone(duration_getter_label("toString"))

    def test_labels_are_whitelisted_not_inferred_from_numeric_type(self):
        self.assertIn("durationms", DURATION_FIELD_LABELS)
        self.assertIn("getDurationMs", DURATION_GETTER_LABELS)
        self.assertIsNone(duration_field_label("longField"))


if __name__ == "__main__":
    unittest.main()
