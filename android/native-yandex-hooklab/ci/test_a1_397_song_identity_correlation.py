from __future__ import annotations

import unittest
from pathlib import Path

BASE = Path(__file__).resolve().parents[1]
APP = BASE / "exit-callsite-witness-module" / "app" / "src" / "main" / "java" / "pro" / "celikom" / "a1exitwitness"
EXIT = (APP / "ExitCallsiteWitness.java").read_text(encoding="utf-8")
OWNER = (APP / "NativeOwnerControlPlane.java").read_text(encoding="utf-8")
SONG = (APP / "NativeCurrentSong.java").read_text(encoding="utf-8")
JAVA_TEST = (BASE / "tests" / "src" / "pro" / "celikom" / "a1exitwitness" / "NativeCurrentSongTest.java").read_text(encoding="utf-8")


class A1397SongIdentityCorrelationTests(unittest.TestCase):
    @staticmethod
    def between(source: str, start: str, end: str) -> str:
        return source.split(start, 1)[1].split(end, 1)[0]

    def test_previous_generation_requests_never_claim_the_next_song(self):
        correlation = self.between(
            SONG,
            "static final class PublisherFileInfoRevisionCorrelation",
            "static final class Snapshot",
        )
        binding = self.between(
            EXIT,
            "private boolean bindPendingFileInfoRequestTrackId(",
            "private void discardPendingFileInfoRequestsForMediaSession(",
        )
        self.assertNotIn("claimForNextMetadata", SONG)
        self.assertNotIn("claimForNextMetadata", binding)
        self.assertIn("request.callbackSequence!=request.metadataCallbackSequence", correlation)
        self.assertIn("request.metadataCallbackSequence!=currentMetadataCallbackSequence", correlation)
        self.assertIn("if(request.metadataSequence<metadataSequence) {", correlation)
        self.assertIn("request.pending=false;request.boundRevision=-1L;continue;", correlation)
        self.assertIn("claimForCurrentMetadata(session,metadataSequence", binding)
        self.assertNotIn("currentCallbackSequence", binding)
        self.assertNotIn("publisherTrackId.equals(current.id)", binding)
        self.assertIn("current.id.equals(selectedMetadata.id)", binding)

    def test_file_info_prefetch_and_response_recognition_remain_independent(self):
        self.assertIn("recentFileInfoRequests.record(", EXIT)
        self.assertIn("requestMetadataSequence", EXIT)
        self.assertIn("requestCallbackSequence", EXIT)
        self.assertIn("requestMetadataCallbackSequence", EXIT)
        self.assertIn("prefetchOwner.warmFileInfoGrantFromPublisherTrackId(", EXIT)
        self.assertIn("recentFileInfoRequests.hasRecent(digest,", EXIT)
        self.assertIn("hasRecentFileInfoRequestTrackId(trackId)", EXIT)

        prefetch = self.between(
            OWNER,
            "void warmFileInfoGrantFromPublisherTrackId(",
            "NativeGrantContract.Grant grantForFileInfoResponse(",
        )
        self.assertIn("fileInfoGrantCache.acquire(", prefetch)
        self.assertIn("fileInfoNetwork.execute(", prefetch)
        self.assertIn("acceptedRequestRevision", prefetch)
        self.assertIn("if(acceptedRevision>=0L)", prefetch)
        self.assertIn("fileInfoGrantRevisions.put(originalTrackId,acceptedRevision)", prefetch)

    def test_regression_covers_current_a_after_callback_and_ambiguous_prefetch_b(self):
        self.assertIn("postPlaybackCurrent", JAVA_TEST)
        self.assertIn("digest-current-a-after-playback", JAVA_TEST)
        self.assertIn("digest-prefetch-b", JAVA_TEST)
        self.assertIn("hasRecent(", JAVA_TEST)
        self.assertIn("A-B-A transitions", JAVA_TEST)
        self.assertNotIn("claimForNextMetadata", JAVA_TEST)


if __name__ == "__main__":
    unittest.main()
