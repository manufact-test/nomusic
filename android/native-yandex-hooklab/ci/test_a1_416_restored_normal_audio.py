"""A1-416: regress normal, owner-confirmed signed publisher path.

This is source evidence, not HONOR 50 listening confirmation.
"""
from pathlib import Path
import unittest

HERE=Path(__file__).resolve().parents[1]
APP=(HERE/"exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/ExitCallsiteWitness.java").read_text(encoding="utf-8")


class NormalAudioAndManualStop(unittest.TestCase):
    def test_normal_publisher_selector_is_exact_original_passthrough(self):
        scope=APP.split("if (!nav29TrackPlayerScopeHooked) {",1)[1].split(
            "if (!nav29NativeSourceSetterHooked) {",1)[0]
        self.assertIn("STAGE_B_AUDIO.enterNativePlayerSourceSelection(chain.getArg(2));",scope)
        self.assertIn("try { return chain.proceed(); }",scope)
        self.assertIn("NATIVE_RENDERER_EVIDENCE.exitTrackPlayerSource(frame);",scope)
        self.assertIn("STAGE_B_AUDIO.exitNativePlayerSourceSelection();",scope)
        self.assertNotIn("recordOriginalSelection(",scope)
        self.assertNotIn("hook(setNewSource)",scope)
        # A14 is the real parameter type of the original cA9 selector.
        self.assertNotIn('getDeclaredMethod(\n                    "e",source,long.class)',scope)
        self.assertIn("private final boolean nav29FreshSourcePositionHooked=false;",APP)
        self.assertNotIn("nav29FreshSourcePositionHooked=true;",APP)

    def test_24025567_fileinfo_patch_is_stop_gated_before_dedupe(self):
        response=APP.split("private void processFckFileInfoResponse(",1)[1].split(
            "private synchronized boolean markFckRawResponseProcessed(",1)[0]
        self.assertIn("if (ownerManualStopped) {",response)
        self.assertIn("EXPLICIT_STOP_ORIGINAL_UNMODIFIED",response)
        self.assertLess(response.index("if (ownerManualStopped) {"),
                        response.index("markFckRawResponseProcessed(rawResponse)"))
        self.assertLess(response.index("markFckRawResponseProcessed(rawResponse)"),
                        response.index("CelikoFileInfoResponsePatcher.patch(body, grant.audioUrl)"))
        self.assertEqual(response.count("markFckRawResponseProcessed(rawResponse)"),1)
        self.assertIn("owner.grantForFileInfoResponse(trackId);",response)
        self.assertIn("STAGE_B_AUDIO.onAcceptedOriginalFileInfoResponseForAudio(trackId)",response)

    def test_manual_buttons_do_not_touch_audio_source(self):
        start=APP.split("@Override public void start() {",1)[1].split(
            "@Override public void stop() {",1)[0]
        stop=APP.split("@Override public void stop() {",1)[1].split(
            "@Override public String modeStatus()",1)[0]
        self.assertIn("setMobileManualStop(activity,false);",start)
        self.assertIn("autoStartOwnerIfSession(activity);",start)
        self.assertIn("setMobileManualStop(activity,true);",stop)
        self.assertIn("control.stop();",stop)
        for block in (start,stop):
            for forbidden in ("launchOwnerFreshSourceReplay(",
                              "reprepareCurrentOriginalSource(",
                              "dispatchOwnerFreshSignedPublisherSelection(",
                              "seekTo(", "setMediaItem(", "setNewSource",
                              "restoreOriginalForCurrentTrack("):
                self.assertNotIn(forbidden,block)

    def test_new_process_defaults_auto_enabled_except_explicit_user_stop(self):
        section=APP.split("private synchronized NativeOwnerControlPlane ownerControl(",1)[1].split(
            "private synchronized void autoStartOwnerIfSession(",1)[0]
        self.assertIn(".getBoolean(OWNER_MOBILE_STOP_KEY,false);",section)
        self.assertIn("nativeOwnerControl=new NativeOwnerControlPlane(",section)

if __name__=="__main__":
    unittest.main()
