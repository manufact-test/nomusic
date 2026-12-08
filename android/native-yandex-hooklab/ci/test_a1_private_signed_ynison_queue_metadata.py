import unittest
from a1_private_signed_ynison_queue_metadata import canonical_label, LABELS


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


if __name__ == "__main__":
    unittest.main()
