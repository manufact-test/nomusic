import unittest

from a1_private_track_album_constructor_source import (
    ALBUM,
    TRACK,
    destination_register,
    method_label,
    move_source_register,
    normalize_label,
    type_category,
)


class TrackAlbumConstructorSourceTests(unittest.TestCase):
    def test_normalize_field_and_method_labels(self):
        self.assertEqual(normalize_label("albumIdOptional"), "albumidoptional")
        self.assertEqual(normalize_label("duration_ms"), "durationms")
        self.assertEqual(method_label("getDurationMs"), "durationms")
        self.assertEqual(method_label("getAlbumId"), "albumid")
        self.assertEqual(method_label("getTitle"), "")

    def test_exact_model_type_categories(self):
        self.assertEqual(type_category(TRACK), "TRACK_OBJECT")
        self.assertEqual(type_category(ALBUM), "ALBUM_OBJECT")
        self.assertEqual(type_category("Ljava/lang/String;"), "STRING")
        self.assertEqual(type_category("J"), "NUMERIC")
        self.assertEqual(type_category("Lru/yandex/music/data/Playable;"), "YANDEX_OBJECT")

    def test_move_register_decoding(self):
        # move-object v3, v5 (12x)
        word = 0x07 | (3 << 8) | (5 << 12)
        self.assertEqual(destination_register(0x07, [word]), 3)
        self.assertEqual(move_source_register(0x07, [word]), 5)

        # move-object/from16 v7, v0x1234 (22x)
        self.assertEqual(destination_register(0x08, [0x0708, 0x1234]), 7)
        self.assertEqual(move_source_register(0x08, [0x0708, 0x1234]), 0x1234)

        # move-object/16 v0x1234, v0x5678 (32x)
        self.assertEqual(destination_register(0x09, [0x0009, 0x1234, 0x5678]), 0x1234)
        self.assertEqual(move_source_register(0x09, [0x0009, 0x1234, 0x5678]), 0x5678)

    def test_field_and_constant_destination_register_decoding(self):
        # iget-object v4, v2, field@7 (22c)
        self.assertEqual(destination_register(0x54, [0x2454, 7]), 4)
        # const-string v9, string@0x1234 (21c)
        self.assertEqual(destination_register(0x1a, [0x091a, 0x1234]), 9)
        # move-result-object v11 (11x)
        self.assertEqual(destination_register(0x0c, [0x0b0c]), 11)
        # add-int v12, v1, v2 (23x)
        self.assertEqual(destination_register(0x90, [0x0c90, 1, 2]), 12)


if __name__ == "__main__":
    unittest.main()
