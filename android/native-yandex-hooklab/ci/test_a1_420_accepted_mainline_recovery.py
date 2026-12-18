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
        self.assertIn("CelikoFileInfoResponsePatcher.patch(body, grant.audioUrl);",response)
        self.assertNotIn("patch(body,grant.audioUrl,trackId)",response)
        self.assertNotIn("reapplyAlternateForCurrentTrack(",response)
        self.assertNotIn("restoreOriginalForCurrentTrack(",response)
        self.assertNotIn("if (!eligible || body == null || !joined)",response)
        self.assertIn('emitFileInfoCorrelation(trackId,"DTO_PATCH","APPLIED")',response)

    def test_stop_is_only_a_fail_closed_prepatch_gate(self):
        response=self.response()
        self.assertIn("if (ownerManualStopped) {",response)
        self.assertIn("EXPLICIT_STOP_ORIGINAL_UNMODIFIED",response)
        self.assertLess(response.index("if (ownerManualStopped) {"),
                        response.index("markFckRawResponseProcessed(rawResponse)"))
        self.assertLess(response.index("markFckRawResponseProcessed(rawResponse)"),
                        response.index("CelikoFileInfoResponsePatcher.patch(body, grant.audioUrl)"))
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

    def test_original_fileinfo_constructor_preserved_with_exact_callback_rescue(self):
        # A1-424 corrects the proven signed 2025 obfuscated Retrofit Call ABI.
        # It never replaces a Callback, Call, Response, Source or audio bytes.
        self.assertIn("installFckRetrofitCallbackResponseWitness(",EXIT)
        self.assertIn("rememberRetrofitCallback(exactCallback,request)",EXIT)
        self.assertIn("processFckFileInfoResponse(raw,body,rawText,",EXIT)
        self.assertIn('"EXACT_RETROFIT_CALLBACK",request);',EXIT)
        self.assertIn("responseId.equals(request.publisherTrackId)",EXIT)
        self.assertIn("return chain.proceed(); // original exactly once",EXIT)
        self.assertIn("uniqueOneObjectVoidApiMethod",CONTRACT)
        self.assertIn("matchingRetrofitCallbackResponseMethodsForInstance(",CONTRACT)
        self.assertNotIn("hook(setNewSource)",EXIT)


if __name__=="__main__":
    unittest.main()
