"""A1-406 scoped, fail-closed regression contracts for mobile Start/Stop.

These inspect the actual Android sources. Runtime behavior still requires HONOR 50.
"""
from __future__ import annotations

import json
import re
import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[1]
APP = ROOT / "exit-callsite-witness-module" / "app" / "src" / "main" / "java" / "pro" / "celikom" / "a1exitwitness"
EXIT = (APP / "ExitCallsiteWitness.java").read_text(encoding="utf-8")
PANEL = (APP / "NativeCelikomWebPanel.java").read_text(encoding="utf-8")
OWNER = (APP / "NativeOwnerControlPlane.java").read_text(encoding="utf-8")
def embedded(name):
    match = re.search(r'private static final String '+name+r' = ("(?:\\.|[^"\\])*");', PANEL)
    assert match, name
    return json.loads(match.group(1))


class MobileControls406(unittest.TestCase):
    def test_mobile_restore_not_exposed_but_internal_fallback_preserved(self):
        html, script = embedded("ORIGINAL_HTML"), embedded("NATIVE_JS")
        self.assertIn('data-action="start"', html)
        self.assertIn('data-action="stop"', html)
        self.assertNotIn('data-action="restore"', html)
        self.assertNotIn("Вернуть оригинал", html)
        self.assertNotIn('["start","stop","restore"]', script)
        allowlist = PANEL.split('private static final Set<String> ACTIONS', 1)[1].split(');', 1)[0]
        self.assertNotIn('"restore"', allowlist)
        dispatch = PANEL.split('private void dispatch(String action,JSONObject d)', 1)[1]
        self.assertNotIn('case "restore":', dispatch)
        self.assertIn('void restore();', PANEL)  # Internal fallback is not deleted.
        self.assertIn('dispatchExactOwnerPlayerStop(', EXIT)  # Restore path retained.

    def test_stop_does_not_stop_yandex_and_invalidates_pending_start(self):
        stop = EXIT.split('@Override public void stop() {', 1)[1].split(
            '@Override public String modeStatus()', 1)[0]
        self.assertIn('setMobileManualStop(activity,true);', stop)
        self.assertIn('ownerPublisherStartAttempt=null;', stop)
        self.assertIn('ownerAutoStartInFlight=false;', stop)
        self.assertIn('ownerManualRestartTicket=null;', stop)
        self.assertIn('control.stop();', stop)
        self.assertNotIn('dispatchExactOwnerPlayerStop(', stop)
        self.assertNotIn('NativePublisherTransport.stop(', stop)
        self.assertNotIn('Player.stop(', stop)
        self.assertNotIn('prepareRestore(', stop)
        self.assertNotIn('dispatchOnce(', stop)
        control_stop = OWNER.split('void stop() {', 1)[1].split('private synchronized String access(', 1)[0]
        self.assertIn('epoch.incrementAndGet();', control_stop)
        self.assertIn('bridge.stopForAuthenticatedOwner();', control_stop)
        self.assertIn('revokeOwnerDecodedAudio();', control_stop)
        self.assertIn('Current native decoder/source is not rewritten mid-song.', control_stop)

    def test_start_uses_exact_audio_source_track_not_ui_id(self):
        start = EXIT.split('private void requestManualCurrentTrackStart(', 1)[1].split(
            'private void showCelikomMenu(', 1)[0]
        verify = EXIT.split('private void schedulePublisherStartVerification(', 1)[1].split(
            'private void schedulePublisherRestoreVerification(', 1)[0]
        attempt = EXIT.split('private static final class PublisherStartAttempt', 1)[1].split(
            'private static final class PublisherRestoreAttempt', 1)[0]
        self.assertIn('currentExactPublisherTrackIdForSource()', start)
        self.assertIn('whenCurrentTrackAudioReady(exactPublisherTrackId,', start)
        self.assertIn('exactPublisherTrackId.equals(callbackPublisherTrackId)', start)
        self.assertIn('this.exactPublisherTrackId=sourceTicket.trackId;', attempt)
        self.assertIn('this.ownerEpoch=control.ownerEpoch();', attempt)
        self.assertIn('attempt.ownerEpoch!=attempt.control.ownerEpoch()', verify)
        self.assertIn('attempt.exactPublisherTrackId,attempt.pinned.revision', verify)
        self.assertIn('attempt.exactPublisherTrackId);', verify)
        self.assertNotIn('hasFreshFileInfoGrant(\n                attempt.pinned.id', verify)
        self.assertNotIn('hasVerifiedCurrentTrackReplacement(attempt.pinned.id)', verify)

    def test_start_works_without_selected_song_and_manual_stop_wins(self):
        start = EXIT.split('@Override public void start() {', 1)[1].split(
            '@Override public void stop() {', 1)[0]
        self.assertNotIn('if(pinned==null)return;', start)
        self.assertIn('autoStartOwnerIfSession(activity);', start)
        self.assertIn('if(ownerManualStopped)', EXIT.split(
            'private synchronized void autoStartOwnerIfSession(', 1)[1][:450])
        self.assertIn('if(!commands.userStopped())commands.start();', PANEL)
        self.assertIn('if(epoch.get()==generation)callback.done(code);', OWNER)
        self.assertIn('setMobileManualStop(activity,false);', start)
        self.assertIn('ownerManualStartSong=null;', start)
        self.assertIn('ALREADY_ENABLED_NO_RESELECT_AUDIO_UNVERIFIED', start)
        self.assertNotIn('ownerManualStartSong=pinned;', start)
        self.assertNotIn('requestManualCurrentTrackStart(', start)
        self.assertNotIn('dispatchOnce(', start)
        self.assertNotIn('seekToOriginalPosition(', start)
        self.assertIn('OWNER_MOBILE_STOP_KEY', EXIT)
        self.assertIn('.getBoolean(OWNER_MOBILE_STOP_KEY,false);', EXIT)
        self.assertIn('// Login/verify must not override a persisted explicit mobile Stop.', EXIT)
        self.assertIn('ownerPublisherStartAttempt!=attempt', EXIT)

    def test_track_revision_cancellation_exits_starting_and_notifies_panel(self):
        publish = EXIT.split(
            'boolean startAttemptCancelledOnTrackChange=false;', 1)[1].split(
            'if(session!=null&&previousSession==session', 1)[0]
        self.assertIn('ownerPublisherStartAttempt=null;', publish)
        self.assertIn('startAttemptCancelledOnTrackChange=true;', publish)
        self.assertIn('if(startAttemptCancelledOnTrackChange) {', publish)
        self.assertIn('CURRENT_TRACK_CHANGED_START_CANCELLED_AUDIO_UNVERIFIED', publish)
        self.assertIn('NativeCelikomWebPanel.notifyModeChanged();', publish)
        verify = EXIT.split('private void schedulePublisherStartVerification(', 1)[1].split(
            'private void schedulePublisherRestoreVerification(', 1)[0]
        self.assertIn('if(ownerPublisherStartAttempt!=attempt)return;', verify)
        self.assertIn('schedulePublisherStartVerification(activity,attempt,remaining-1);', verify)

    def test_ui_state_is_native_generation_scoped_and_never_audio_claim(self):
        script = embedded("NATIVE_JS")
        self.assertIn('modeSerial', script)
        self.assertIn('if(incoming&&incoming<modeSerial)return;', script)
        self.assertIn('mode==="STARTING"', script)
        self.assertIn('mode==="ENABLED"?"Режим включён"', script)
        self.assertIn('mode==="ARMED"?"Доступ активен"', script)
        self.assertIn('const active=signed&&mode==="ENABLED";', script)
        self.assertIn('const disabled=mode==="ENABLED"||mode==="ARMED"||mode==="STARTING";', script)
        self.assertNotIn('data-stream-warning', script)
        self.assertIn('"STOPPED_STREAM_UNVERIFIED"', EXIT)
        self.assertNotIn('text("[data-status]",enabled?"Работает"', script)
        self.assertNotIn('start.disabled=enabled||currentSongState.connectionStatus', script)
        self.assertIn('"modeSerial",++modeSerial', PANEL)
        self.assertIn('NativeCelikomWebPanel.notifyModeChanged();', EXIT)
        self.assertNotIn('ui.postDelayed(this::snapshot,1300L)', PANEL)
        self.assertIn('send("state",modeSnapshot());', PANEL)


if __name__ == "__main__":
    unittest.main()
