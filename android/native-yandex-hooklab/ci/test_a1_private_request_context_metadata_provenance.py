import unittest

from a1_private_request_context_metadata_provenance import (
    ALBUM, TRACK, REQUEST_CONTEXT, REQUEST_BUILDER,
    REQUEST_PARAMETER_TYPES, descriptor_category,
    is_exact_builder_signature, semantic_field_label,
    semantic_bundle_key,
)


class ExactRequestContextMetadataProvenance(unittest.TestCase):
    def test_exact_known_request_builder_only(self):
        proto = "(" + "".join(REQUEST_PARAMETER_TYPES) + ")Ljava/lang/Object;"
        self.assertTrue(is_exact_builder_signature(REQUEST_BUILDER, "for", proto))
        self.assertFalse(is_exact_builder_signature(REQUEST_BUILDER, "other", proto))
        self.assertFalse(is_exact_builder_signature("Lother/Builder;", "for", proto))
        self.assertFalse(is_exact_builder_signature(
            REQUEST_BUILDER, "for", "(" + REQUEST_BUILDER + TRACK
            + "LtCa;Lf6a;Ln26;LOe2;)Ljava/lang/Object;"))

    def test_types_are_structural_not_semantic(self):
        self.assertEqual("album_model", descriptor_category(ALBUM))
        self.assertEqual("track_model", descriptor_category(TRACK))
        self.assertEqual("numeric", descriptor_category("J"))
        self.assertEqual("string", descriptor_category("Ljava/lang/String;"))
        self.assertEqual(REQUEST_CONTEXT, "LqX8$d;")

    def test_only_explicit_semantic_names_are_candidates(self):
        self.assertEqual("album_id", semantic_field_label("album_id"))
        self.assertEqual("edition_id", semantic_field_label("editionId"))
        self.assertEqual("duration_ms", semantic_field_label("durationMs"))
        self.assertEqual("track_id", semantic_field_label("trackId"))
        self.assertIsNone(semantic_field_label("x"))
        self.assertIsNone(semantic_field_label("numericField"))

    def test_bundle_semantics_are_exact(self):
        self.assertEqual("album_id", semantic_bundle_key("album_id"))
        self.assertEqual("edition_id", semantic_bundle_key("editionId"))
        self.assertEqual("duration", semantic_bundle_key("duration_ms"))
        self.assertEqual("track_id", semantic_bundle_key("trackId"))
        self.assertIsNone(semantic_bundle_key("albumTitle"))


if __name__ == "__main__":
    unittest.main()
