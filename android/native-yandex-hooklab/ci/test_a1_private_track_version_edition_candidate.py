import unittest
from a1_private_track_version_edition_candidate import (
    canonical_version_label, object_descriptor, VERSION_LABELS,
)


class TrackVersionEditionCandidateTests(unittest.TestCase):
    def test_only_exact_version_and_edition_labels_are_accepted(self):
        expected = {
            "version": "version",
            "version_id": "versionid",
            "edition": "edition",
            "editionId": "editionid",
        }
        for source, target in expected.items():
            self.assertEqual(canonical_version_label(source), target)

    def test_ambiguous_nearby_labels_are_not_promoted(self):
        for source in ("revision", "fileVersion", "appVersion",
                       "playbackVersion", "versionName", "trackVersionText"):
            self.assertIsNone(canonical_version_label(source))

    def test_object_arrays_are_unwrapped_without_guessing_primitives(self):
        self.assertEqual(
            object_descriptor("[Lru/yandex/music/data/audio/MetaData;"),
            "Lru/yandex/music/data/audio/MetaData;",
        )
        self.assertIsNone(object_descriptor("J"))

    def test_allowlist_is_closed(self):
        self.assertEqual(VERSION_LABELS, {"version", "edition", "editionid", "versionid"})


if __name__ == "__main__":
    unittest.main()
