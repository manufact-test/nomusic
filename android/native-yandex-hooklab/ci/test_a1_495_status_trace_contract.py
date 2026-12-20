#!/usr/bin/env python3
"""A1-495 lifecycle-specific non-network, no-duplicate-window regression contract."""
import unittest
from pathlib import Path
ROOT=Path(__file__).resolve().parents[3]
J=ROOT/"android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness"
class TestA1495StatusTrace(unittest.TestCase):
    def test_background_initialization_before_logo(self):
        exit=(J/"ExitCallsiteWitness.java").read_text()
        panel=(J/"NativeCelikomWebPanel.java").read_text()
        bg=(J/"NativeCelikomBackgroundPresence.java").read_text()
        lifecycle=exit[exit.index('private synchronized void prepareOwnerDiagnostics('):
                       exit.index('private static String activityFamily')]
        self.assertLess(lifecycle.index('NativeCelikomBackgroundPresence.ensure('),
                        lifecycle.index('syncCustomerSongState();'))
        self.assertIn('song.addObserver(next.observer);',bg)
        self.assertIn('NativeCelikomBackgroundPresence.ensure(',panel)
        self.assertIn('windowPresence=background.presence()',panel)
        self.assertIn('if(!pageReady||state==null)return;',panel)
        self.assertNotIn('new NativeWindowSongPresence(',panel)
    def test_separate_paused_lock_and_switch_paths(self):
        java=(ROOT/"android/native-yandex-hooklab/tests/src/pro/celikom/a1exitwitness/NativeWindowSongPresenceTest.java").read_text()
        for text in ("Pause/resume of the same song must not reset version status",
                     "Screen-lock revision change must preserve verified PENDING without HTTP",
                     "Lock/unlock with transient absent session reuses the same verified track",
                     "A changed album/edition must require fresh proof"):
            self.assertIn(text,java)
    def test_legacy_api_and_audio_not_touched(self):
        bg=(J/"NativeCelikomBackgroundPresence.java").read_text()
        assert 'tracks/version-status?service=yandex&track_id=' in bg
        assert 'NativeWindowSongPresence.resolveMetadata(' in bg
        assert 'version-status-by-metadata-batch?' not in bg
        assert "appContext" in bg
        assert "getApplicationContext()" in bg
        assert 'onActivityPaused' not in bg and 'onActivityStopped' not in bg
if __name__=="__main__":unittest.main()
