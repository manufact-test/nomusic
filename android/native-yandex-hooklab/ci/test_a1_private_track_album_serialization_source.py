import unittest

from a1_private_track_album_serialization_source import (
    MODELS,
    classify_labels,
    const_string_index,
    has_json_signature,
    is_json_descriptor,
    model_for_constructor,
    normalize_label,
)


class TrackAlbumSerializationSourceTests(unittest.TestCase):
    def test_normalize_whitelisted_json_labels(self):
        self.assertEqual(normalize_label("duration_ms"), "durationms")
        self.assertEqual(normalize_label("editionId"), "editionid")
        self.assertEqual(normalize_label("Version-ID"), "versionid")

    def test_track_serializer_distinguishes_edition_id_from_version_text(self):
        labels = classify_labels(
            "track", {"id", "albums", "version", "duration_ms"}
        )
        self.assertTrue(labels["track_id_label_present"])
        self.assertTrue(labels["track_album_list_label_present"])
        self.assertFalse(labels["track_edition_id_label_present"])
        self.assertTrue(labels["track_version_text_label_present"])
        self.assertTrue(labels["track_duration_label_present"])

    def test_track_serializer_recognizes_explicit_edition_id(self):
        labels = classify_labels("track", {"trackId", "versionId"})
        self.assertTrue(labels["track_id_label_present"])
        self.assertTrue(labels["track_edition_id_label_present"])

    def test_album_serializer_recognizes_album_id_label(self):
        labels = classify_labels("album", {"id"})
        self.assertTrue(labels["album_id_label_present"])

    def test_album_serializer_requires_explicit_edition_id(self):
        labels = classify_labels("album", {"id", "version"})
        self.assertTrue(labels["album_id_label_present"])
        self.assertFalse(labels["album_edition_id_label_present"])
        self.assertTrue(labels["album_version_text_label_present"])

    def test_const_string_index_supports_normal_and_jumbo_forms(self):
        self.assertEqual(const_string_index(0x1a, [0, 42]), 42)
        self.assertEqual(const_string_index(0x1b, [0, 0x1234, 0x5678]), 0x56781234)
        self.assertIsNone(const_string_index(0x00, [0, 42]))

    def test_json_api_descriptor_and_signature_detection(self):
        self.assertTrue(is_json_descriptor("Lcom/squareup/moshi/JsonReader;"))
        self.assertTrue(is_json_descriptor("Lkotlinx/serialization/encoding/Decoder;"))
        self.assertFalse(is_json_descriptor("Ljava/lang/String;"))
        self.assertTrue(has_json_signature("(Lcom/google/gson/stream/JsonReader;)V"))
        self.assertFalse(has_json_signature("(Ljava/lang/String;)V"))

    def test_only_exact_original_model_constructors_are_classified(self):
        self.assertEqual(
            model_for_constructor((MODELS["track"], "<init>", "()V")),
            "track",
        )
        self.assertEqual(
            model_for_constructor((MODELS["album"], "<init>", "()V")),
            "album",
        )
        self.assertIsNone(
            model_for_constructor(("Lother/Track;", "<init>", "()V"))
        )
        self.assertIsNone(
            model_for_constructor((MODELS["track"], "copy", "()V"))
        )


if __name__ == "__main__":
    unittest.main()
