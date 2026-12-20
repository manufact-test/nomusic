#!/usr/bin/env python3
"""A1-437 safety contract: only next-track user intent may change, never live audio.

This gate pins the four unchanged owner-audible audio/control sources and
checks the precise mobile product controls. It does NOT prove acoustic output.
"""
from pathlib import Path
import json
import re
import subprocess
import unittest

ROOT = Path(__file__).resolve().parents[3]
JAVA = ROOT / "android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness"
EXIT = (JAVA / "ExitCallsiteWitness.java").read_text(encoding="utf-8")
WEB = (JAVA / "NativeCelikomWebPanel.java").read_text(encoding="utf-8")
OWNER = (JAVA / "NativeOwnerControlPlane.java").read_text(encoding="utf-8")
# Original Git blob hashes from accepted 5ea0544, same as the v85 module.
FROZEN_V65 = {
    "NativeOwnerControlPlane.java": "8b30cdfb02258f2c87cc09afdbb2cb2fbe0f6021",
    # A1-469 deliberately changes ONLY the FileInfo fallback patcher.
    # Its exact approved candidate blob is pinned separately below.
    "NativeRendererStreamEvidence.java": "3cf2e5a98f3c5aaf8a5837b97840f9e0e22cea8e",
    "NativePublisherTransport.java": "d68df0b82d22dd233e907d93273a85336beb012d",
    # The A1-438 status-only observer gains a strictly scoped UI verification cache.
    # It never creates or authorizes an audio grant.
}

# A1-469 only. Exact new patcher Git blob, pinned after JVM old-source
# restoration regression tests passed. No blanket weakening of the freeze.
A1_469_EXPLICIT_PATCHER_SHA="8f13eabb4271063eb0b325c7fed0a03f16ddc635"

def section(source, begin, end):
    assert source.count(begin) == 1, (begin, source.count(begin))
    first = source.index(begin)
    last = source.index(end, first + len(begin))
    return source[first:last]

def js_literal(name):
    match = re.search(
        r"private static final String " + re.escape(name) +
        r"\s*=\s*(\"(?:\\.|[^\"\\])*\");", WEB)
    if not match:
        raise AssertionError("Java string literal not found: " + name)
    return json.loads(match.group(1))

class NextTrackOnlyProductContract(unittest.TestCase):
    def test_owner_audible_audio_grant_decoder_and_cta_sources_untouched(self):
        for name, old_sha in FROZEN_V65.items():
            with self.subTest(name=name):
                actual = subprocess.check_output(
                    ["git", "hash-object", str(JAVA / name)], cwd=ROOT, text=True
                ).strip()
                self.assertEqual(old_sha, actual)
        patched=subprocess.check_output(
            ["git", "hash-object", str(JAVA / "CelikoFileInfoResponsePatcher.java")],
            cwd=ROOT, text=True
        ).strip()
        self.assertEqual(A1_469_EXPLICIT_PATCHER_SHA,patched,
            "The original-fallback change must be EXACTLY A1-469, not arbitrary audio edits")
        patcher=(JAVA / "CelikoFileInfoResponsePatcher.java").read_text(
            encoding="utf-8")
        self.assertIn("restorePreviouslyPatched(Object body)",patcher)
        self.assertIn("MAX_ORIGINAL_SNAPSHOTS=64",patcher)

    def test_notification_ui_actions_do_not_control_audio(self):
        notification=(JAVA / "NativeCelikomNotification.java").read_text(encoding="utf-8")
        self.assertIn('EXTRA_ACTION', notification)
        self.assertIn('state.signedIn', notification)
        self.assertIn('state.song!=null', notification)
        for forbidden in ("dispatchExactOwnerPlayerStop", "stopExactCurrentPlayer",
                          "seekTo(", "playFromMediaId(", "control.stop()",
                          "NativePublisherTransport.stop("):
            self.assertNotIn(forbidden, notification)

    def test_single_panel_and_notification_do_not_silently_submit_or_force_refresh(self):
        route = section(EXIT,
            "private void handleCustomerNotificationIntent(Activity activity,Intent intent) {",
            "private void attachDiagnosticExportButton(Activity activity)")
        self.assertIn('openBrandedCelikomPanel(activity,null,"suggest")', route)
        self.assertIn('openBrandedCelikomPanel(activity,null,"upload")', route)
        self.assertNotIn("control.requestTrack(", route)
        self.assertNotIn("setVersionStatus(", route)
        opening = section(EXIT,
            "private void openBrandedCelikomPanel(Activity activity,TextView button,",
            "@Override public void start() {")
        self.assertNotIn("refreshCustomerSongStatus(true)", opening)
        self.assertIn("PANEL_LOCK", WEB)
        self.assertIn("existing.receiveNotificationAction(initialAction)", WEB)
        self.assertIn("activePanel==NativeCelikomWebPanel.this", WEB)

    def test_mobile_stop_only_revokes_future_grants_never_stops_yandex_player(self):
        dispatch = section(EXIT, "@Override public void stop() {", "@Override public void restore() {")
        self.assertIn("setNextTrackManualStop(activity,true)", dispatch)
        self.assertIn("control.stop();", dispatch)
        self.assertIn("NEXT_TRACK_ONLY_PLAYER_UNTOUCHED", dispatch)
        for forbidden in (
            "dispatchExactOwnerPlayerStop", "stopExactCurrentPlayer",
            "NativePublisherTransport.stop(", "controls.stop(", "controls.pause(",
            "seekTo(", "playFromMediaId(", "prepareRestore(", "selectedPublisherMediaSession()"
        ):
            self.assertNotIn(forbidden, dispatch, forbidden)
        self.assertNotIn("CURRENT_CUSTOMER_SONG.snapshot()", dispatch)
        self.assertIn("ownerPublisherStartAttempt=null", dispatch)
        self.assertIn("ownerRestoreAttempt=null", dispatch)

    def test_mobile_start_only_arms_future_fileinfo_without_mid_song_reload(self):
        dispatch = section(EXIT, "@Override public void start() {", "@Override public void stop() {")
        self.assertIn("setNextTrackManualStop(activity,false)", dispatch)
        self.assertIn("autoStartOwnerIfSession(activity)", dispatch)
        self.assertIn("NEXT_TRACK_ONLY_NO_CURRENT_PLAYER_RESELECT", dispatch)
        for forbidden in ("requestManualCurrentTrackStart(", "CURRENT_CUSTOMER_SONG.snapshot()",
                          "dispatchOnce(", "seekTo(", "playFromMediaId(", "control.stop()"):
            self.assertNotIn(forbidden, dispatch)
        owner_auto = section(EXIT,
            "private synchronized void autoStartOwnerIfSession(Activity activity) {",
            "private void requestManualCurrentTrackStart(")
        self.assertNotIn("requestManualCurrentTrackStart(activity", owner_auto)
        # Keep the accepted current-creator warmup; it is not a forced reload.
        self.assertIn("STAGE_B_AUDIO.prefetchCurrentCreatorKey(", owner_auto)

    def test_last_explicit_stop_wins_over_pending_auto_start_and_survives_reopen(self):
        self.assertIn('getSharedPreferences("celikom_next_track_buttons_v1"', EXIT)
        self.assertIn('.getBoolean("manual_stop",false)', EXIT)
        self.assertIn('.putBoolean("manual_stop",stop).apply()', EXIT)
        self.assertIn("ownerNextTrackIntentGeneration++;", EXIT)
        owner_auto = section(EXIT,
            "private synchronized void autoStartOwnerIfSession(Activity activity) {",
            "private void requestManualCurrentTrackStart(")
        self.assertIn("loadNextTrackManualStop(activity);", owner_auto)
        self.assertIn("if(ownerManualStopped)", owner_auto)
        self.assertIn("ownerNextTrackIntentGeneration!=nextTrackIntent", owner_auto)
        self.assertIn("SUPERSEDED_BY_NEWER_OWNER_INTENT", owner_auto)
        self.assertIn("g==epoch.get() && !enabled", OWNER)
        self.assertIn("epoch.incrementAndGet();", OWNER)

    def test_no_legacy_restore_button_or_route_and_no_catalogue_regression(self):
        html = js_literal("ORIGINAL_HTML")
        js = js_literal("NATIVE_JS")
        self.assertIn('data-action="start"', html)
        self.assertIn('data-action="stop"', html)
        self.assertIn('data-mode-note', html)
        self.assertNotIn('data-action="restore"', html)
        self.assertNotIn('["start","stop","restore"]', js)
        self.assertIn('["start","stop"].includes(a)', js)
        self.assertNotIn('case "restore":', WEB)
        self.assertIn('data-action="add"', html)
        self.assertIn('data-action="suggest"', html)
        self.assertIn('data-upload-panel', html)
        self.assertIn('data-suggest-panel', html)
        self.assertIn('"modeEnabled",control.enabled()', WEB)

    def test_mode_label_never_claims_song_actually_substituted(self):
        js = js_literal("NATIVE_JS")
        self.assertIn('Оригинал заиграет со следующего трека.', js)
        self.assertIn('CELIKOM заработает со следующего трека.', js)
        self.assertIn('Не удалось включить CELIKOM.', js)
        self.assertIn('modeFeedback=""', js)
        self.assertIn('settleModeResult()', js)
        self.assertNotIn('Текущую песню не прерываем', js)
        self.assertNotIn('CELIKOM включён для новых треков.', js)
        self.assertIn('renderMode();', js)
        self.assertNotIn('text("[data-status]",currentSongState.connectionLabel', js)
        self.assertNotIn('enabled?"Работает"', js)
        self.assertIn('modeEnabled', js)
        self.assertIn('pendingModeIntent=a;', js)
        self.assertNotIn('controls.stop()', section(
            EXIT, "@Override public void stop() {", "@Override public void restore() {"))
        # Explicitly revoke future grants without changing an open native source.
        self.assertIn("bridge.stopForAuthenticatedOwner()", OWNER)
        self.assertIn("Current native decoder/source is not rewritten mid-song.", OWNER)

if __name__ == "__main__":
    unittest.main()
