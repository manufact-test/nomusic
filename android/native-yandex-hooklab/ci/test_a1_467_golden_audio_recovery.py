#!/usr/bin/env python3
"""A1-467: keep the previously audible GOLDEN playback path immutable.

This is a source contract test, NOT HONOR50 acoustic evidence. It verifies
that recovery changes only the persisted next-track button preference.
"""
from pathlib import Path
import subprocess
import unittest

BASE = "09d8a1e3c445b060bcab94e392a094c506823627"
MODULE = Path("android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness")
MAIN = MODULE / "ExitCallsiteWitness.java"
AUDIO = [
    "NativeOwnerControlPlane.java",
    "CelikoFileInfoResponsePatcher.java",
    "CelikoCipherPassthrough.java",
    "FileInfoGrantCache.java",
    "NativeFileInfoReplacementPolicy.java",
    "FckResponseConstructorContract.java",
    "FckResponseBodyContract.java",
    "FileInfoPlaybackCorrelation.java",
]
MARKER = 'owner_auto_on_reset_24025592'

def git(*args):
    return subprocess.check_output(["git", *args], text=True)


class A1467GoldenRecoveryContract(unittest.TestCase):
    def test_audio_files_identical_to_golden(self):
        for name in AUDIO:
            with self.subTest(name=name):
                current = (MODULE / name).read_bytes()
                old = subprocess.check_output(["git", "show", f"{BASE}:{MODULE / name}"])
                self.assertEqual(current, old)

    def test_no_audio_or_yandex_player_code_changed(self):
        patch = git("diff", "--unified=3", BASE, "--", str(MAIN))
        hunks = [s for s in patch.splitlines() if s.startswith("@@")]
        self.assertEqual(len(hunks), 1, "Only the manual Stop preference migration may change")
        self.assertIn("owner_auto_on_reset_24025592", patch)
        self.assertNotIn("processFckFileInfoResponse", patch)
        self.assertNotIn("CelikoFileInfoResponsePatcher.patch", patch)
        self.assertNotIn("grantForFileInfoResponse", patch)

    def test_once_only_stop_preference_recovery(self):
        src = MAIN.read_text()
        start = src.index("private synchronized void loadNextTrackManualStop")
        end = src.index("private synchronized void setNextTrackManualStop", start)
        method = src[start:end]
        self.assertIn(f'!prefs.getBoolean("{MARKER}",false)', method)
        self.assertIn('.putBoolean("manual_stop",false)', method)
        self.assertIn(f'.putBoolean("{MARKER}",true).commit()', method)
        self.assertIn('ownerManualStopped=prefs.getBoolean("manual_stop",false);', method)
        self.assertIn('if(ownerNextTrackStopLoaded||context==null)return;', method)
        self.assertNotIn("clear()", method)
        self.assertNotIn("remove(", method)

    def test_recovery_branch_does_not_restore_restart_experiment(self):
        src = MAIN.read_text()
        self.assertNotIn("CelikomOwnedRestartRequest", src)
        self.assertNotIn("audibleRequested", src)
        self.assertIn("if (grant == null) {", src)
        self.assertIn('emitFileInfoCorrelation(trackId,"FILEINFO_GRANT","UNAVAILABLE")', src)

if __name__ == "__main__":
    unittest.main()
