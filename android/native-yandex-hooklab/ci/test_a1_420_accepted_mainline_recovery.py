"""A1-420: guard original owner-accepted FileInfo playback while mobile Stop is deferred.

No audio bytes or signed XAPK are processed. Source-level invariants only.
Runtime acoustics still require an owner HONOR 50 listening check.
"""
from pathlib import Path
import unittest

ROOT=Path("android/native-yandex-hooklab")
APP=ROOT/"exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness"
EXIT=(APP/"ExitCallsiteWitness.java").read_text(encoding="utf-8")
PATCHER=(APP/"CelikoFileInfoResponsePatcher.java").read_text(encoding="utf-8")
CONTRACT=(APP/"FckOkHttpCallContract.java").read_text(encoding="utf-8")

class AcceptedMainlineRecovery(unittest.TestCase):
    @staticmethod
    def response():
        return EXIT.split("private void processFckFileInfoResponse(",1)[1].split(
            "private synchronized boolean markFckRawResponseProcessed(",1)[0]

    def test_exact_24025567_automatic_patch_without_reversible_dto_retention(self):
        response=self.response()
        self.assertIn("FckResponseConstructorContract.eligibleForAudioReplacement(",response)
        self.assertIn("hasRecentPlaybackFileInfoRequestTrackId(trackId)",response)
        self.assertIn("owner.grantForFileInfoResponse(trackId)",response)
        self.assertIn("patch=CelikoFileInfoResponsePatcher.patch(\n                    body,grant.audioUrl);",response)
        self.assertNotIn("patch(body,grant.audioUrl,trackId)",response)
        self.assertNotIn("reapplyAlternateForCurrentTrack(",response)
        self.assertNotIn("restoreOriginalForCurrentTrack(",response)
        self.assertNotIn("if (!eligible || body == null || !joined)",response)
        self.assertIn('emitFileInfoCorrelation(trackId,"DTO_PATCH","APPLIED")',response)

    def test_stop_blocks_future_patch_atomically_without_consume_or_replay(self):
        response=self.response()
        lock=response.split("synchronized(ownerRestoreLock) {",1)[1].split(
            "\n        }",1)[0]
        self.assertIn("stoppedBeforePatch=ownerManualStopped;",lock)
        self.assertIn("if(!stoppedBeforePatch) {",lock)
        self.assertLess(lock.index("if(!stoppedBeforePatch) {"),
                        lock.index("markFckRawResponseProcessed(rawResponse)"))
        self.assertLess(lock.index("markFckRawResponseProcessed(rawResponse)"),
                        lock.index("CelikoFileInfoResponsePatcher.patch("))
        self.assertNotIn("CelikoFileInfoResponsePatcher.patch(",response.split(
            "synchronized(ownerRestoreLock) {",1)[0])
        self.assertIn("EXPLICIT_STOP_ORIGINAL_UNMODIFIED",response)
        stop=EXIT.split("@Override public void stop() {",1)[1].split(
            "@Override public String modeStatus()",1)[0]
        self.assertIn("setMobileManualStop(activity,true);",stop)
        self.assertIn("control.stop();",stop)
        for forbidden in ("dispatchExactOwnerPlayerStop(","launchOwnerFreshSourceReplay(",
                          "restoreOriginalForCurrentTrack(","seekTo(","AudioTrack.pause("):
            self.assertNotIn(forbidden,stop)

    def test_start_rearms_real_authorization_without_pretending_current_audio_switched(self):
        start=EXIT.split("@Override public void start() {",1)[1].split(
            "@Override public void stop() {",1)[0]
        self.assertIn("setMobileManualStop(activity,false);",start)
        self.assertIn("ownerManualStartSong=null;",start)
        self.assertIn("ownerManualStartMediaSession=null;",start)
        self.assertIn("autoStartOwnerIfSession(activity);",start)
        for forbidden in ("launchOwnerFreshSourceReplay(","reapplyAlternateForCurrentTrack(",
                          "restoreOriginalForCurrentTrack(","seekTo(","dispatchExactOwnerPlayerStop("):
            self.assertNotIn(forbidden,start)

    def test_original_patcher_changes_same_url_codec_key_and_bitrate(self):
        self.assertIn("field.set(info,new ArrayList<String>(Collections.singletonList(replacementUrl)))",PATCHER)
        self.assertIn('field.set(info,"mp3")',PATCHER)
        self.assertIn("field.set(info,CelikoCipherPassthrough.markerKey())",PATCHER)
        self.assertIn("field.set(info,Integer.valueOf(320))",PATCHER)
        self.assertIn("static Result patch(Object body,String replacementUrl)",PATCHER)

    def test_no_new_obfuscated_callback_hook_on_original_audio_path(self):
        self.assertNotIn("installFckRetrofitCallbackResponseWitness(",EXIT)
        self.assertNotIn("rememberRetrofitCallback(",EXIT)
        block=CONTRACT.split("static List<Method> matchingRetrofitEnqueueMethodsForInstance(",1)[1].split(
            "static List<Method> matchingRetrofitExecuteMethodsForInstance(",1)[0]
        self.assertIn('matchingInstanceMethod(call, "enqueue",',block)
        self.assertNotIn("uniqueOneObjectVoidApiMethod",block)

if __name__=="__main__":
    unittest.main()
