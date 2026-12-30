import unittest

from a1_private_track_metadata_api_candidate import (
    ALBUM,
    TRACK,
    has_album_response,
    has_track_response,
    is_track_metadata_path,
    method_return_descriptor,
    read_encoded_value,
)


class FakeDex:
    def __init__(self, data, strings=None):
        self.data = bytes(data)
        self.strings = strings or {}

    def bounds(self, offset, size):
        if offset < 0 or size < 0 or offset + size > len(self.data):
            raise ValueError("bounds")

    def string(self, index):
        return self.strings[index]


class TrackMetadataApiCandidateTests(unittest.TestCase):
    def test_primary_track_metadata_routes_are_narrow(self):
        for path in (
            "track",
            "/track",
            "tracks",
            "/tracks",
            "tracks/{trackId}",
            "tracks/12345",
            "tracks/12345/full-info",
        ):
            with self.subTest(path=path):
                self.assertTrue(is_track_metadata_path(path))
        for path in (
            "tracks/12345/download-info",
            "tracks/12345/lyrics",
            "tracks/12345/similar",
            "tracks/12345/trailer",
            "get-file-info",
            "album/12345",
            "play-audio",
            "player-informers",
            "",
        ):
            with self.subTest(path=path):
                self.assertFalse(is_track_metadata_path(path))

    def test_method_return_descriptor_uses_exact_proto_return(self):
        self.assertEqual(
            method_return_descriptor("(Ljava/lang/String;I)" + TRACK),
            TRACK,
        )
        self.assertEqual(
            method_return_descriptor("()Ljava/util/List;"),
            "Ljava/util/List;",
        )
        self.assertEqual(method_return_descriptor("bad"), "")

    def test_track_and_album_response_need_exact_model_descriptors(self):
        method = ("Lapi/TrackApi;", "getTracks", "()Ljava/util/List;")
        self.assertTrue(has_track_response(method, "Ljava/util/List<" + TRACK + ">;"))
        self.assertTrue(has_album_response(method, "Ljava/util/List<" + ALBUM + ">;"))
        self.assertFalse(has_track_response(method, "Ljava/util/List<Ljava/lang/String;>;"))
        self.assertFalse(has_album_response(method, "Ljava/util/List<Ljava/lang/String;>;"))

    def test_encoded_string_value_is_decoded_without_exporting_it(self):
        dex = FakeDex([0x17, 0x01], {1: "track"})
        value, offset = read_encoded_value(dex, 0)
        self.assertEqual(value, "track")
        self.assertEqual(offset, 2)

    def test_signature_array_preserves_only_string_fragments(self):
        # VALUE_ARRAY(2) -> VALUE_STRING(0), VALUE_STRING(1)
        dex = FakeDex(
            [0x1c, 0x02, 0x17, 0x00, 0x17, 0x01],
            {0: "Ljava/util/List<", 1: TRACK + ">;"},
        )
        value, offset = read_encoded_value(dex, 0)
        self.assertEqual(value, ["Ljava/util/List<", TRACK + ">;"])
        self.assertEqual(offset, 6)


if __name__ == "__main__":
    unittest.main()
