import unittest

# Regression scope: exact signed Timeline Window only; never infer semantics from numeric types.

from a1_private_timeline_window_metadata_source import (
    WINDOW, WINDOW_POPULATOR, DURATION_FIELD_LABELS,
    SEMANTIC_GETTER_LABELS, semantic_field_label, semantic_bundle_key,
    semantic_getter_return_type_allowed, field_category, is_assignable_to,
    is_exact_window_populator_implementation,
)


class TimelineWindowMetadataSourceTest(unittest.TestCase):
    def test_scope_is_one_exact_signed_window_and_populator(self):
        self.assertEqual(WINDOW, "LTva$d;")
        self.assertEqual(
            WINDOW_POPULATOR,
            ("LTva;", "final", "(ILTva$d;J)LTva$d;"),
        )

    def test_only_explicit_semantic_names_are_classified(self):
        self.assertEqual("album_id", semantic_field_label("albumId"))
        self.assertEqual("edition_id", semantic_field_label("edition_id"))
        self.assertEqual("track_id", semantic_field_label("trackId"))
        self.assertEqual("duration_us", semantic_field_label("durationUs"))
        self.assertEqual("duration_ms", semantic_field_label("duration_ms"))
        self.assertIsNone(semantic_field_label("longField"))
        self.assertIsNone(semantic_field_label("numericValue"))

    def test_bundle_keys_require_explicit_semantic_key(self):
        self.assertEqual("album_id", semantic_bundle_key("album_id"))
        self.assertEqual("edition_id", semantic_bundle_key("editionId"))
        self.assertEqual("duration_ms", semantic_bundle_key("durationMs"))
        self.assertEqual("track_id", semantic_bundle_key("trackId"))
        self.assertIsNone(semantic_bundle_key("value"))

    def test_types_are_categories_not_guessed_semantics(self):
        self.assertEqual("numeric", field_category("J"))
        self.assertEqual("numeric", field_category("Ljava/lang/Long;"))
        self.assertEqual("media_item", field_category("LOf6;"))
        self.assertEqual("album_model", field_category(
            "Lru/yandex/music/data/audio/Album;"
        ))
        self.assertEqual("track_model", field_category(
            "Lru/yandex/music/data/audio/o;"
        ))
        self.assertEqual("object", field_category("Lx/y/Unknown;"))

    def test_getter_allowlist_is_explicit(self):
        self.assertIn("getDurationUs", SEMANTIC_GETTER_LABELS)
        self.assertIn("getAlbumId", SEMANTIC_GETTER_LABELS)
        self.assertIn("getEditionId", SEMANTIC_GETTER_LABELS)
        self.assertIn("getTrackId", SEMANTIC_GETTER_LABELS)
        self.assertIn("durationus", DURATION_FIELD_LABELS)
        self.assertNotIn("getValue", SEMANTIC_GETTER_LABELS)

    def test_string_identity_getter_return_types_are_not_dropped(self):
        self.assertTrue(semantic_getter_return_type_allowed("Ljava/lang/String;"))
        self.assertTrue(semantic_getter_return_type_allowed("J"))
        self.assertFalse(semantic_getter_return_type_allowed("Z"))

    def test_exact_timeline_window_override_hierarchy_is_bounded(self):
        relations = {
            "LConcreteTimeline;": {"LIntermediateTimeline;"},
            "LIntermediateTimeline;": {"LTva;"},
        }
        self.assertTrue(is_assignable_to("LConcreteTimeline;", "LTva;", relations))
        self.assertFalse(is_assignable_to("LUnrelated;", "LTva;", relations))

    def test_concrete_override_requires_exact_method_descriptor(self):
        relations = {"LConcreteTimeline;": {"LTva;"}}
        self.assertTrue(is_exact_window_populator_implementation(
            ("LConcreteTimeline;", "final", "(ILTva$d;J)LTva$d;"), relations
        ))
        self.assertFalse(is_exact_window_populator_implementation(
            ("LConcreteTimeline;", "final", "(ILTva$d;J)Ljava/lang/Object;"), relations
        ))
        self.assertFalse(is_exact_window_populator_implementation(
            ("LConcreteTimeline;", "other", "(ILTva$d;J)LTva$d;"), relations
        ))
        self.assertFalse(is_exact_window_populator_implementation(
            ("LUnrelated;", "final", "(ILTva$d;J)LTva$d;"), relations
        ))


if __name__ == "__main__":
    unittest.main()
