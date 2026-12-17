"""A1-408 source-contract checks. They do NOT substitute for HONOR 50 audio acceptance."""
from pathlib import Path
import unittest

ROOT = Path(__file__).resolve().parents[1]
APP = ROOT / "exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness"
EXIT = (APP / "ExitCallsiteWitness.java").read_text(encoding="utf-8")
RENDER = (APP / "NativeRendererStreamEvidence.java").read_text(encoding="utf-8")
PANEL = (APP / "NativeCelikomWebPanel.java").read_text(encoding="utf-8")


class InPlaceOwnerSwitch(unittest.TestCase):
    def test_revision_churn_does_not_orphan_pending_start(self):
        publish = EXIT.split("private void publishCurrentCustomerMediaSession(", 1)[1].split(
            "private static String customer", 1)[0] if "private static String customer" in EXIT.split(
            "private void publishCurrentCustomerMediaSession(", 1)[1] else EXIT.split(
            "private void publishCurrentCustomerMediaSession(", 1)[1][:9500]
        self.assertIn("sameCustomerSongIdentity(", publish)
        self.assertIn("session!=ownerPublisherStartAttempt.selectedSession", publish)
        self.assertIn("finishPublisherStartAttempt(null,cancelledPublisherStart,false,", publish)
        self.assertNotIn("ownerPublisherStartAttempt=null;", publish)
        self.assertIn("left.id.equals(right.id)", EXIT.split(
            "private static boolean sameCustomerSongIdentity(", 1)[1][:260])

    def test_same_song_revision_does_not_cancel_pending_grant_and_start(self):
        publish = EXIT.split("private void publishCurrentCustomerMediaSession(", 1)[1].split(
            "private static", 1)[0]
        request = EXIT.split("private void requestManualCurrentTrackStart(", 1)[1].split(
            "private void showCelikomMenu(", 1)[0]
        self.assertIn("!sameCustomerSongIdentity(after,ownerManualStartSong)", publish)
        self.assertIn("ownerManualStartMediaSession!=session", publish)
        self.assertNotIn("!sameCustomerSongSnapshot(after,ownerManualStartSong)", publish)
        self.assertIn("ownerManualStartMediaSession=selectedPublisherMediaSession();", EXIT)
        self.assertIn("!sameCustomerSongIdentity(manual,livePin)", request)
        self.assertIn("!sameCustomerSongIdentity(manual,live)", request)
        self.assertNotIn("!sameCustomerSongSnapshot(manual,livePin)", request)
        self.assertNotIn("!sameCustomerSongSnapshot(manual,live)", request)
        self.assertIn("clearManualStartIfCurrent(manual,intentGeneration);", request)
        cancel = EXIT.split("private void clearManualStartIfCurrent(", 1)[1].split(
            "private void requestManualCurrentTrackStart(", 1)[0]
        self.assertIn("ownerControlIntentGeneration!=intentGeneration", cancel)
        self.assertIn("ownerManualStartMediaSession=null;", cancel)

    def test_second_start_in_flight_must_release_old_slot_and_restart_latest(self):
        activate = EXIT.split("private synchronized void autoStartOwnerIfSession(", 1)[1].split(
            "private void clearManualStartIfCurrent(", 1)[0]
        self.assertIn("ownerAutoStartInFlightIntent=intentGeneration;", activate)
        self.assertIn("ownerAutoStartInFlightIntent==intentGeneration", activate)
        self.assertIn("ownerAutoStartInFlight=false;", activate)
        self.assertIn("if(!ownerManualStopped)\n                    autoStartOwnerIfSession(activity);", activate)
        self.assertIn("clearManualStartIfCurrent(ownerManualStartSong", activate)
        stop = EXIT.split("@Override public void stop() {", 1)[1].split(
            "@Override public String modeStatus()", 1)[0]
        self.assertIn("ownerAutoStartInFlightIntent=-1L;", stop)

    def test_exact_publisher_source_reprepare_on_both_buttons(self):
        start = EXIT.split("private void requestManualCurrentTrackStart(", 1)[1].split(
            "private void showCelikomMenu(", 1)[0]
        stop = EXIT.split("@Override public void stop() {", 1)[1].split(
            "@Override public String modeStatus()", 1)[0]
        switch = EXIT.split("private void launchOwnerSameSourceReprepare(", 1)[1].split(
            "private void schedulePublisherStartVerification(", 1)[0]
        self.assertIn("whenCurrentTrackAudioReady(exactPublisherTrackId,", start)
        self.assertIn("launchOwnerSameSourceReprepare(activity,control,manual,", start)
        self.assertNotIn("reloadTicket.dispatchOnce();", start)
        self.assertIn("control.stop();", stop)
        self.assertIn("launchOwnerSameSourceReprepare(activity,control,current,", stop)
        self.assertNotIn("NativePublisherTransport.stop(", stop)
        self.assertNotIn("dispatchExactOwnerPlayerStop(", stop)
        self.assertIn(".reprepareCurrentOriginalSource(", switch)
        self.assertIn("currentOwnerPlayerApplicationLooper()", switch)
        fence = EXIT.split("private boolean ownerSwitchStillCurrent(", 1)[1].split(
            "private void launchOwnerSameSourceReprepare(", 1)[0]
        self.assertIn("ownerControlIntentGeneration!=attempt.intentGeneration", fence)
        self.assertIn("attempt.ownerEpoch!=attempt.control.ownerEpoch()", fence)
        self.assertIn("selectedPublisherMediaSession()!=attempt.session", fence)
        self.assertIn("sameCustomerSongIdentity(", fence)

    def test_selected_new_period_and_actual_bytes_required(self):
        self.assertIn("armOwnerSameSourceReprepare(", RENDER)
        self.assertIn("verifyOwnerSameSourceReprepare(", RENDER)
        self.assertIn("selected==prior", RENDER)
        self.assertIn("ownerSelectedPeriodStatus(engine,selected,source)", RENDER)
        self.assertIn("NEW_ORIGINAL_PERIOD_SELECTED_WITH_ORIGINAL_READ", RENDER)
        self.assertIn("NEW_CELIKOM_PERIOD_SELECTED_WITH_ALTERNATE_READ", RENDER)
        self.assertIn("armOwnerFreshAudioTicket(exactPublisherTrackId)", EXIT)
        self.assertIn("verifyOwnerFreshAudioRead(", EXIT)
        self.assertIn("if(selected&&position&&provenance)", EXIT)
        self.assertIn("ticket.before.previousSource", RENDER)
        self.assertIn("earlySourceGeneration<=ticket.before.previousGeneration", RENDER)
        self.assertIn("verifyFreshPublisherSourceReload(", RENDER)
        self.assertIn("FRESH_ORIGINAL_SOURCE_AND_POSITIVE_ORIGINAL_READ", RENDER)
        self.assertIn("FRESH_CELIKOM_SOURCE_AND_POSITIVE_ALT_READ", RENDER)
        self.assertIn("ticket.selectedOriginalRead=true;", RENDER)
        self.assertIn("fresh.selectedAlternateRead=true;", RENDER)
        self.assertIn("attempt.originalFileInfoSourceGeneration", EXIT)
        self.assertIn("abandonOwnerFreshAudioTicket(", EXIT)
        self.assertIn("onOwnerPositiveOriginalRead(chain.getThisObject())", EXIT)
        self.assertIn("onB99PositiveAlternateRead(chain.getThisObject())", EXIT)
        self.assertIn("alternate==null && result instanceof Integer", EXIT)
        self.assertIn("ticket.originalReadOnNewSelectedPeriod=true;", RENDER)
        self.assertIn("ticket.alternateReadOnNewSelectedPeriod=true;", RENDER)
        self.assertIn("NativePublisherTransport.currentPositionMs(", EXIT)
        self.assertIn("NativeCurrentSong.positionMatches(actual,expected,2500L)", EXIT)
        self.assertNotIn("seekToOriginalPosition()", EXIT.split(
            "private void launchOwnerSameSourceReprepare(", 1)[1].split(
            "private void schedulePublisherStartVerification(", 1)[0])

    def test_owner_stop_replays_24025545_audio_admission_failure_only_at_future_fileinfo(self):
        # The old 24025545 UI-status/MediaItem join was mistakenly made a
        # prerequisite for audio; do NOT restore that dependency globally.
        # Deny only future original FileInfo patch while explicit Stop is set.
        response = EXIT.split("private void processFckFileInfoResponse(", 1)[1].split(
            "private synchronized boolean markFckRawResponseProcessed(", 1)[0]
        self.assertIn("STAGE_B_AUDIO.onAcceptedOriginalFileInfoResponseForAudio(trackId)", response)
        self.assertIn("if (!eligible || body == null)", response)
        self.assertIn("owner.grantForFileInfoResponse(trackId)", response)
        self.assertIn("stoppedBeforePatch=ownerManualStopped;", response)
        self.assertIn("if(!stoppedBeforePatch)", response)
        self.assertIn("CelikoFileInfoResponsePatcher.patch(body, grant.audioUrl)", response)
        self.assertLess(response.index("if(!stoppedBeforePatch)"),
                        response.index("CelikoFileInfoResponsePatcher.patch"))
        self.assertIn("EXPLICIT_STOP_ORIGINAL_UNMODIFIED", response)
        self.assertNotIn("if (!eligible || body == null || !joined)", response)
        stop_state = EXIT.split("private void setMobileManualStop(", 1)[1].split(
            "private NativeCurrentSong.Snapshot ownerManualStartSong;", 1)[0]
        self.assertIn("synchronized(ownerRestoreLock)", stop_state)
        self.assertIn("ownerManualStopped=stopped;", stop_state)
        start = EXIT.split("@Override public void start() {", 1)[1].split(
            "@Override public void stop()", 1)[0]
        stop = EXIT.split("@Override public void stop() {", 1)[1].split(
            "@Override public String modeStatus()", 1)[0]
        self.assertIn("setMobileManualStop(activity,false)", start)
        self.assertIn("setMobileManualStop(activity,true)", stop)
        self.assertNotIn("NativePublisherTransport.stop(", stop)
        self.assertNotIn("dispatchExactOwnerPlayerStop(", stop)

    def test_committed_alt_cannot_turn_into_original_by_cancelling_read(self):
        # Code-level invariant: a committed ALT loader must never drop into
        # chain.proceed() without original open and codec/extractor rebinding.
        route = (APP / "NativeExoAlternateByteRoute.java").read_text(
            encoding="utf-8")
        self.assertIn("They can never fall back to publisher bytes", route)
        self.assertIn('throw new IOException("stale_alternate_source")', route)
        self.assertIn('throw new IOException("stale_alternate_read")', route)
        self.assertIn("if(everCommitted)retire(source)", route)

    def test_old_warning_not_resurrected(self):
        self.assertNotIn("data-stream-warning", PANEL)
        self.assertNotIn(".stream-warning", PANEL)
        self.assertIn("ownerSourceSwitchAttempt=null;", EXIT)
        self.assertIn("abandonOwnerSameSourceTicket(", EXIT)


if __name__ == "__main__":
    unittest.main()
