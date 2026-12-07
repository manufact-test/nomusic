"""Static anti-regression for the actual #120 mode-0 Child return (no APK)."""
from pathlib import Path
import unittest

ROOT = Path(__file__).resolve().parents[1]
HOOK = ROOT / "exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/ExitCallsiteWitness.java"
BRIDGE = ROOT / "exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/Native120LiveChildFactory120.java"


class LiveMode0DeferredHook(unittest.TestCase):
    def setUp(self):
        self.hook = HOOK.read_text()
        self.bridge = BRIDGE.read_text()

    def test_exact_live_return_not_old_noop(self):
        self.assertIn("Object liveMode0ReturnedChild=originalChild;", self.hook)
        self.assertIn("Native120LiveChildFactory120.prepare(", self.hook)
        self.assertIn("return liveMode0ReturnedChild;", self.hook)
        self.assertNotIn("choose.invoke(null,loader,", self.hook)
        self.assertIn("SOURCE_FIRST_BATCH_READ_ONLY = true", self.hook)
        self.assertIn("signedChildCallProof!=null", self.hook)
        self.assertIn("sameEpoch", self.hook)

    def test_no_claim_without_independent_publisher_and_queue(self):
        self.assertIn("prepareDeferredVerifiedIssuerAtOriginalChild", self.bridge)
        self.assertIn("certifiedCurrentQueueAtFirstOpen(", self.bridge)
        self.assertIn("originalPeriodCandidateForFactoryFirstOpen(", self.bridge)
        self.assertIn("exactOriginalSetterGenerationAtMode0(", self.bridge)
        self.assertIn("signedProof.generation!=epoch", self.bridge)
        self.assertIn("NativeTrackIdBetaPolicy.allows(q.publisher.trackId)", self.bridge)
        self.assertIn("q.holder==null", self.bridge)
        self.assertIn("q.publisher==null", self.bridge)
        self.assertIn("returned==originalChild", self.bridge)
        self.assertIn("originalFactoryOfExactChild(", self.bridge)
        self.assertIn("verifiedSignedAsset", self.bridge)
        self.assertIn("return null;", self.bridge)

    def test_no_download_on_audio_thread_or_unrelated_audio_path(self):
        self.assertIn("initializeFileStore(", self.hook)
        self.assertIn("At hook installation only", self.bridge)
        self.assertNotIn(".download(", self.bridge)
        self.assertNotIn("AudioTrack", self.bridge)
        self.assertNotIn("Pcm", self.bridge)
        self.assertNotIn("PCM", self.bridge)


if __name__ == "__main__":
    unittest.main()
