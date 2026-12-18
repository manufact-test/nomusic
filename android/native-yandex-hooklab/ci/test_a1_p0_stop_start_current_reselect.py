#!/usr/bin/env python3
"""P0 real-source wiring and fail-closed regression contracts; no APK."""
from pathlib import Path
import unittest

ROOT=Path(__file__).resolve().parents[3]
SRC=ROOT/"android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness"
EXIT=(SRC/"ExitCallsiteWitness.java").read_text(encoding="utf-8")
OWNER=(SRC/"NativeOwnerControlPlane.java").read_text(encoding="utf-8")
TRANSPORT=(SRC/"NativePublisherTransport.java").read_text(encoding="utf-8")
ROUTE=(SRC/"NativeExoAlternateByteRoute.java").read_text(encoding="utf-8")
CHILD=(SRC/"Native120LiveChildFactory120.java").read_text(encoding="utf-8")
GATE=(SRC/"NativeP0StartReloadCausalGate.java").read_text(encoding="utf-8")

def section(text, begin, end):
    assert begin in text and end in text, (begin,end)
    return text.split(begin,1)[1].split(end,1)[0]

class P0CurrentSourceReloadContracts(unittest.TestCase):
    def test_v1_stop_revokes_owner_grants_and_audio_readiness(self):
        stop=section(OWNER, "void stop() {", "private synchronized String access(")
        self.assertIn("epoch.incrementAndGet()",stop)
        self.assertIn("clearWarmPrefetchState()",stop)
        self.assertIn("enabled=false",stop)
        self.assertIn("Native120LiveChildFactory120.invalidate()",stop)
        # Preserving signed grants through a disabled/other-account epoch
        # would be unsafe. V1 cannot be treated as an authorized warm cache.
        self.assertIn("fileInfoGrantCache.clear()",OWNER)

    def test_v2_candidate_still_restricted_to_exact_current_original(self):
        self.assertIn("ORIGINAL_SOURCE_GENERATION_NOT_CURRENT",CHILD)
        self.assertIn("certifiedCurrentQueueAtFirstOpen",CHILD)
        self.assertIn("exactCurrentOriginalMediaItemForPeriod",CHILD)
        self.assertIn("deferredBindings.clear()",CHILD)

    def test_v3_explicit_start_reconnects_signed_ready_to_current_reselect(self):
        manual=section(EXIT,"@Override public void start() {","@Override public void stop() {")
        self.assertIn("ownerManualStartSong=pressed",manual)
        self.assertIn("requestManualCurrentTrackStart(activity,control,pressed)",manual)
        self.assertIn("autoStartOwnerIfSession(activity)",manual)
        auto=section(EXIT,"private synchronized void autoStartOwnerIfSession(Activity activity) {",
                     "private void requestManualCurrentTrackStart(")
        self.assertIn("if(pinCurrent && manual!=null)",auto)
        self.assertIn("requestManualCurrentTrackStart(activity,control,manual)",auto)
        self.assertIn("control.whenCurrentTrackAudioReady(exactPublisherTrackId,ready->",EXIT)
        self.assertIn("NativePublisherTransport.prepareReselect",EXIT)

    def test_v3_original_source_decoder_is_not_rewritten_after_first_open(self):
        self.assertIn("if(originalAlreadyOpened(source))return null",ROUTE)
        self.assertIn("notePublisherOriginalOpen",ROUTE)
        self.assertIn("recordPublisherStartSignedFirstOpen(source,transportUrl,category)",EXIT)
        self.assertIn("recordPublisherStartDtoPatch(trackId,grant.audioUrl,exactRequest)",EXIT)

    def test_v3_start_attempt_armed_before_dispatch(self):
        code=section(EXIT,"private void requestManualCurrentTrackStart(", "/**\n     * The old unconditional TXT overlay")
        self.assertLess(code.index("ownerPublisherStartAttempt=attempt;"),
                        code.index("String requested=reloadTicket.dispatchOnce();"))
        self.assertIn("request.ownerEpoch!=owner.ownerEpoch()",EXIT)

    def test_v3_no_false_positive_from_cached_stop_original(self):
        verify=section(EXIT,"private void schedulePublisherStartVerification(",
                       "private void schedulePublisherRestoreVerification(")
        self.assertIn("request=attempt.fileInfoRequestSeen",verify)
        self.assertIn("patch=attempt.dtoPatched",verify)
        self.assertIn("firstOpen=attempt.signedUrlFirstOpened",verify)
        self.assertIn("verifyFreshPublisherSourceReload(",verify)
        self.assertIn("NativeP0StartReloadCausalGate.verdict(",verify)
        self.assertIn("CACHED_ORIGINAL_FILEINFO_NOT_REFRESHED",GATE)
        self.assertIn("SIGNED_URL_FIRST_OPEN_NOT_OBSERVED",GATE)

    def test_stop_cancels_pending_start_attempt(self):
        stop=section(EXIT,"@Override public void stop() {","@Override public void restore() {")
        self.assertIn("ownerPublisherStartAttempt=null",stop)
        self.assertIn("control.stop()",stop)
        self.assertNotIn("controls.pause()",stop)
        self.assertNotIn("dispatchExactOwnerPlayerStop",stop)

    def test_latest_intent_wins_over_stale_inflight_start(self):
        manual=section(EXIT,"@Override public void start() {",
                       "@Override public void stop() {")
        self.assertIn("ownerPublisherStartAttempt=null",manual)
        self.assertIn("ownerManualStartSong=pressed",manual)
        auto=section(EXIT,"private synchronized void autoStartOwnerIfSession(Activity activity) {",
                     "private void requestManualCurrentTrackStart(")
        self.assertIn("boolean superseded;",auto)
        self.assertIn("ownerAutoStartInFlight=false;",auto)
        self.assertIn("requestManualCurrentTrackStart(activity,control,latest)",auto)
        reselect=section(EXIT,"private void requestManualCurrentTrackStart(",
                         "/**\\n     * The old unconditional TXT overlay")
        self.assertIn("requestedIntent!=ownerNextTrackIntentGeneration",reselect)
        self.assertIn("RESELECT_CANCELLED_BY_NEWER_INTENT",reselect)

    def test_position_seek_is_optional_for_start_but_strict_for_restore(self):
        self.assertIn("return prepareInternal(session,pinned,true)",TRANSPORT)
        self.assertIn("return prepareInternal(session,pinned,false)",TRANSPORT)
        self.assertIn("positionOptional||(originalPositionMs>=0L&&seekSupported)",TRANSPORT)
        verify=section(EXIT,"private void schedulePublisherStartVerification(",
                       "private void schedulePublisherRestoreVerification(")
        self.assertNotIn("seekToOriginalPosition()",verify)

if __name__=="__main__":
    unittest.main()
