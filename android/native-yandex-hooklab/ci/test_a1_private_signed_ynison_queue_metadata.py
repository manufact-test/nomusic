import unittest
from a1_private_signed_ynison_queue_metadata import (
    canonical_label, canonical_queue_label, descriptor_category, object_descriptor, class_category,
    LABELS, QUEUE_STRUCTURE_LABELS, SOURCE_ROLES,
)


class SignedQueueIdentityLabelTests(unittest.TestCase):
    def test_exact_publisher_queue_identity_labels(self):
        expected = {
            "playableId": "playableid",
            "playable_id": "playableid",
            "albumIdOptional": "albumidoptional",
            "album_id_optional": "albumidoptional",
            "trackSourceKey": "tracksourcekey",
            "track_source_key": "tracksourcekey",
            "editionId": "editionid",
            "edition_id": "editionid",
            "durationMs": "durationms",
            "duration_ms": "durationms",
        }
        for source, target in expected.items():
            self.assertEqual(canonical_label(source), target)

    def test_display_metadata_and_unrelated_ids_are_not_promoted(self):
        for source in ("albumTitle", "trackTitle", "durationSeconds",
                       "version", "playlistId", "deviceId", "sessionId",
                       "privateToken", "audioUrl"):
            self.assertIsNone(canonical_label(source))

    def test_allowlist_is_closed(self):
        self.assertEqual(LABELS, {
            "id", "trackid", "realid", "albumid", "editionid",
            "playableid", "albumidoptional", "tracksourcekey",
            "durationms", "versionid",
        })


    def test_descriptor_categories_are_exact(self):
        expected = {
            "Ljava/lang/String;": "string",
            "J": "primitive",
            "Ljava/lang/Long;": "boxed_numeric",
            "[Ljava/lang/String;": "array",
            "Lru/yandex/music/data/audio/Album;": "object",
        }
        for source, target in expected.items():
            self.assertEqual(descriptor_category(source), target)

    def test_array_object_descriptor_is_unwrapped_once(self):
        self.assertEqual(
            object_descriptor("[[Lru/yandex/music/data/audio/Album;"),
            "Lru/yandex/music/data/audio/Album;",
        )
        self.assertIsNone(object_descriptor("J"))

    def test_ynison_queue_structure_labels_are_exact(self):
        expected = {
            "current_playable_index": "currentplayableindex",
            "playableList": "playablelist",
            "track_source_key": "tracksourcekey",
            "batch_id_optional": "batchidoptional",
            "phonoteka_source": "phonotekasource",
            "livePlayableIndex": "liveplayableindex",
        }
        for source, target in expected.items():
            self.assertEqual(canonical_queue_label(source), target)
        for source in ("trackTitle", "albumTitle", "versionName", "deviceId"):
            self.assertIsNone(canonical_queue_label(source))
        self.assertIn("playablelist", QUEUE_STRUCTURE_LABELS)

    def test_reference_categories_do_not_export_obfuscated_names(self):
        self.assertEqual(
            class_category("Lru/yandex/music/data/audio/Album;"),
            "ALBUM_MODEL",
        )
        self.assertEqual(
            class_category("Landroidx/media3/exoplayer/h;"),
            "MEDIA3",
        )
        self.assertEqual(
            class_category("Lretrofit2/Call;"),
            "NETWORK_LIBRARY",
        )
        self.assertEqual(
            class_category(next(iter(SOURCE_ROLES))),
            SOURCE_ROLES[next(iter(SOURCE_ROLES))],
        )


if __name__ == "__main__":
    unittest.main()
