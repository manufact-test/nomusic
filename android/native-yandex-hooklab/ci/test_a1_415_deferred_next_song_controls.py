"""A1-415 deferred audio mode: source-only contracts, no owner-phone PASS.

Manual Stop/Start can only affect the next real publisher FileInfo. Existing
active Source must be untouched. Warning belongs only to the same song ID.
"""
from __future__ import annotations

import json
import re
import unittest
from pathlib import Path

HERE=Path(__file__).resolve().parents[1]
APP=HERE/"exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness"
EXIT=(APP/"ExitCallsiteWitness.java").read_text(encoding="utf-8")
PANEL=(APP/"NativeCelikomWebPanel.java").read_text(encoding="utf-8")


def extract_literal(name):
    found=re.search(r"private static final String "+name+r' = ("(?:\\.|[^"\\])*");',PANEL)
    if not found: raise ValueError("A1415_EMBEDDED_LITERAL_MISSING_"+name)
    return json.loads(found.group(1))


def body_of_button(label,next_label):
    return EXIT.split("@Override public void "+label+"() {",1)[1].split(
        "@Override public "+next_label,1)[0]


class DeferredNextSongControls(unittest.TestCase):
    def test_stop_does_not_replace_current_stream_or_audio(self):
        stop=body_of_button("stop","String modeStatus()")
        self.assertIn("setMobileManualStop(activity,true);",stop)
        self.assertIn("ownerStoppedCurrentSong=CURRENT_CUSTOMER_SONG.snapshot();",stop)
        self.assertIn("control.stop();",stop)
        self.assertIn('ownerAutoStartStatus="ВЫКЛ";',stop)
        self.assertIn("NEXT_FILEINFO_ONLY_CURRENT_STREAM_UNCHANGED",stop)
        for banned in ("launchOwnerFreshSourceReplay(","restoreOriginalForCurrentTrack(",
                       "reapplyAlternateForCurrentTrack(","NativePublisherTransport.stop(",
                       "dispatchExactOwnerPlayerStop(","reprepareCurrentOriginalSource(",
                       "seekTo(","setMediaItem(","clearMediaItems("):
            self.assertNotIn(banned,stop,banned)

    def test_start_rearms_normal_future_fileinfo_without_previous_dto(self):
        start=body_of_button("start","void stop()")
        self.assertIn("setMobileManualStop(activity,false);",start)
        self.assertIn("ownerDeferredStartSong=pinned;",start)
        self.assertIn("ownerManualStartSong=null;",start)
        self.assertIn("ownerManualStartMediaSession=null;",start)
        self.assertIn("autoStartOwnerIfSession(activity);",start)
        for banned in ("requestManualCurrentTrackStart(","launchOwnerFreshSourceReplay(",
                       "reapplyAlternateForCurrentTrack(","whenCurrentTrackAudioReady(",
                       "NativePublisherTransport.restore(","Player.stop(","seekTo("):
            self.assertNotIn(banned,start,banned)
        control=EXIT.split("private synchronized void autoStartOwnerIfSession(",1)[1].split(
            "private void clearManualStartIfCurrent(",1)[0]
        self.assertIn("control.start(code->{",control)
        self.assertIn('"enabled".equals(code)',control)
        self.assertIn('"ВКЛ"',control)

    def test_original_fileinfo_hook_still_gated_by_manual_stop(self):
        response=EXIT.split("private void processFckFileInfoResponse(",1)[1].split(
            "private synchronized boolean markFckRawResponseProcessed(",1)[0]
        self.assertIn("stoppedBeforePatch=ownerManualStopped;",response)
        self.assertIn("if(!stoppedBeforePatch)",response)
        self.assertIn("CelikoFileInfoResponsePatcher.patch(",response)
        self.assertIn("body,grant.audioUrl,trackId",response)
        self.assertNotIn("launchOwnerFreshSourceReplay(",response)

    def test_warning_is_same_identity_not_metadata_revision(self):
        mode=EXIT.split("@Override public String modeStatus()",1)[1].split(
            "@Override public boolean userStopped()",1)[0]
        self.assertIn("sameCustomerSongIdentity(ownerStoppedCurrentSong,current)",mode)
        self.assertIn('?"STOPPED_PENDING_NEXT":"STOPPED"',mode)
        self.assertIn("sameCustomerSongIdentity(ownerDeferredStartSong,current)",mode)
        self.assertIn('return "ARMED_NEXT_TRACK";',mode)
        self.assertNotIn("sameCustomerSongSnapshot(ownerStoppedCurrentSong,current)",mode)
        identity=EXIT.split("private static boolean sameCustomerSongIdentity(",1)[1][:250]
        self.assertIn("left.id.equals(right.id)",identity)

    def test_one_shot_notice_cannot_reappear_on_a_b_a(self):
        publisher=EXIT.split("private void publishCurrentCustomerMediaSession(",1)[1]
        self.assertIn("ownerStoppedCurrentSong=null;",publisher)
        self.assertIn("ownerDeferredStartSong=null;",publisher)
        self.assertIn("!sameCustomerSongIdentity(ownerStoppedCurrentSong,after)",publisher)
        self.assertIn("!sameCustomerSongIdentity(ownerDeferredStartSong,after)",publisher)
        self.assertNotIn("!sameCustomerSongSnapshot(ownerStoppedCurrentSong,after)",publisher)

    def test_web_panel_note_is_under_controls_and_is_native_mode_driven(self):
        html,script,css=map(extract_literal,
            ("ORIGINAL_HTML","NATIVE_JS","MOBILE_CSS"))
        self.assertIn('data-switch-note',html)
        self.assertGreater(html.index("data-switch-note"),html.index('data-action="stop"'))
        self.assertLess(html.index("data-switch-note"),html.index('data-action="add"'))
        self.assertIn('role="status" aria-live="polite" hidden',html)
        self.assertIn('Оригинальное звучание — со следующей композиции.',script)
        self.assertIn('Подмена CELIKOM — со следующей композиции.',script)
        self.assertIn('mode==="STOPPED_PENDING_NEXT"',script)
        self.assertIn('mode==="ARMED_NEXT_TRACK"',script)
        self.assertIn('notice.hidden=!(pendingStop||pendingStart)',script)
        self.assertIn(".celikom-switch-note[hidden]{display:none!important}",css)
        self.assertNotIn("setTimeout(",script)

    def test_new_composition_not_status_revision_clears_the_note(self):
        observer=PANEL.split("private final NativeCurrentSong.Observer songObserver=",1)[1].split(
            "private NativeCelikomWebPanel(",1)[0]
        self.assertIn("publishSongState(state);",observer)
        self.assertIn("current.song==null?null:current.song.id",observer)
        self.assertIn("!java.util.Objects.equals(lastModeSongId,songId)",observer)
        self.assertIn("publishModeState();",observer)
        self.assertNotIn("current.revision",observer)
        self.assertNotIn("state.revision",observer)
        self.assertIn("send(\"state\",modeSnapshot());",PANEL)
        # The note is scoped to the current native mode; no timer or fake success.
        self.assertNotIn("CURRENT_SIGNED_CELIKOM_DTO_REAPPLIED",
                         body_of_button("start","void stop()"))


if __name__=="__main__":
    unittest.main()
