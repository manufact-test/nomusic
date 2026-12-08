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
        self.assertIn("exactCurrentOriginalMediaItemForPeriod(", self.bridge)
        renderer = (ROOT / "exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/NativeRendererStreamEvidence.java").read_text()
        self.assertIn("exactCurrentOriginalMediaItemForPeriod(", renderer)
        self.assertIn("timelineItem!=expectedItem", renderer)
        self.assertIn("sourceItem!=expectedItem", renderer)
        self.assertIn("signedProof.generation!=epoch", self.bridge)
        self.assertIn("signedProof.item!=derivedOf6", self.bridge)
        self.assertIn("signedProof.descriptor==null", self.bridge)
        self.assertIn("NativeTrackIdBetaPolicy.allows(q.publisher.trackId)", self.bridge)
        self.assertIn("q.holder==null", self.bridge)
        self.assertIn("q.publisher==null", self.bridge)
        self.assertIn("returned==originalChild", self.bridge)
        self.assertIn("originalFactoryOfExactChild(", self.bridge)
        self.assertIn("verifiedSignedAsset", self.bridge)
        self.assertIn("return null;", self.bridge)

    def test_sealed_mp3_ready_is_hard_precondition_before_offer(self):
        owner = (ROOT / "exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/NativeOwnerControlPlane.java").read_text()
        witness = (ROOT / "exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/ExitCallsiteWitness.java").read_text()
        materialize = owner.index("boolean sealedFileReady=")
        reject = owner.index("if(!sealedFileReady)return;", materialize)
        offer = owner.index("bridge.offerAuthenticatedApprovedAudio(", reject)
        self.assertLess(materialize, reject)
        self.assertLess(reject, offer)
        self.assertIn('return "SEALED_MP3_READY".equals(status);', witness)
        self.assertNotIn("offerAuthenticatedApprovedAudio(", owner[materialize:reject])

    def test_finite_first_open_and_local_seek_are_bound_to_delivered_local_bytes(self):
        adapter = (ROOT / "app/src/main/java/pro/celikom/yandex/nativehooklab/Native120SourceFirstAdapter.java").read_text()
        range_map = (ROOT / "app/src/main/java/pro/celikom/yandex/nativehooklab/Native120WholeFileRangeMap.java").read_text()
        proxy = (ROOT / "app/src/main/java/pro/celikom/yandex/nativehooklab/NativeProxyDataSourceFactory.java").read_text()
        factory = (ROOT / "authorized-integration/src/CelikomOriginalFB0Factory120.java").read_text()
        local = (ROOT / "authorized-integration/src/CelikomLocalFB0DataSource120.java").read_text()

        self.assertIn("map(Object originalDataSpec,", adapter)
        self.assertIn("boolean localCoordinatesConfirmed", adapter)
        self.assertIn("return new NativeProxyDataSourceFactory.Range(0,-1L);", range_map)
        self.assertIn("original.position>signed.bytes", range_map)
        self.assertIn("original.length>signed.bytes-original.position", range_map)
        self.assertIn("ranges.map(originalSpec,expected,signed,false)", factory)
        self.assertIn("ranges.map(spec,expected,signed,localCoordinatesConfirmed)", factory)
        self.assertIn("localCoordinatesConfirmed=true;", factory)
        self.assertIn("onPositiveReadDeliveredToHost()", proxy)
        self.assertIn("if(count>0)ranges.onPositiveReadDeliveredToHost();", local)
        self.assertLess(local.index("if(count>0)fire(BYTES,count);"),
                        local.index("if(count>0)ranges.onPositiveReadDeliveredToHost();"))
        self.assertIn("openedFile.seek(range.position)", proxy)
        self.assertIn("AUTHORIZED_LOCAL_SOURCE_TOO_SHORT_FOR_DATASPEC", proxy)

    def test_no_download_on_audio_thread_or_unrelated_audio_path(self):
        self.assertIn("initializeFileStore(", self.hook)
        self.assertIn("At hook installation only", self.bridge)
        self.assertNotIn(".download(", self.bridge)
        self.assertNotIn("AudioTrack", self.bridge)
        self.assertNotIn("Pcm", self.bridge)
        self.assertNotIn("PCM", self.bridge)

    def test_signed_file_materializes_only_on_owner_worker_and_current_sid(self):
        owner = (ROOT / "exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/NativeOwnerControlPlane.java").read_text()
        witness = (ROOT / "exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/ExitCallsiteWitness.java").read_text()
        store = (ROOT / "app/src/main/java/pro/celikom/yandex/nativehooklab/Native120OwnerApprovedFileStore.java").read_text()
        self.assertIn("network.execute(()->", owner)
        self.assertIn('request("auth/sessions",null,access(owner))', owner)
        self.assertIn("currentOwnerSessionId(owner)", owner)
        self.assertIn("ownerSessionId=currentOwnerSessionId(g)", owner)
        self.assertIn("ownerSessionId=null", owner)
        self.assertIn("materializeNative120OwnerApprovedFile(", owner)
        self.assertIn("downloadApprovedFile(", self.bridge)
        self.assertIn('getMethod("download"', self.bridge)
        self.assertIn("downloadLiveSelection", self.bridge)
        self.assertIn("firstOpenAttempted", self.bridge)
        self.assertIn("Thread.sleep(50L)", self.bridge)
        self.assertIn("DownloadReadyListener", store)
        self.assertIn("onDownloadReady()", store)
        self.assertIn("Native120LiveChildFactory120.invalidate()", owner)
        self.assertIn("NATIVE_EARLY_ADMISSION,NATIVE_RENDERER_EVIDENCE", witness)
        self.assertIn('emit("AUDIO_MODE0_OWNER_FILE_STORE","WORKER",status)', witness)
        self.assertIn("SEALED_MP3_READY", self.bridge)
        self.assertIn("CURRENT_OWNER_SESSION_ID_MISSING", self.bridge)
        self.assertNotIn(".download(", self.hook)



if __name__ == "__main__":
    unittest.main()
