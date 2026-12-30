#!/usr/bin/env python3
"""A1-469: allow ONLY bounded FileInfo reuse-fallback repair vs immutable GOLDEN.

This is a source contract, not acoustic evidence on HONOR 50.
"""
from pathlib import Path
import subprocess
import unittest

GOLDEN="09d8a1e3c445b060bcab94e392a094c506823627"
MODULE=Path("android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness")
WITNESS=MODULE/"ExitCallsiteWitness.java"
PATCHER=MODULE/"CelikoFileInfoResponsePatcher.java"
ALLOWED={str(WITNESS),str(PATCHER)}
IMMUTABLE=[
    "NativeOwnerControlPlane.java",
    "CelikoCipherPassthrough.java",
    "FileInfoGrantCache.java",
    "NativeFileInfoReplacementPolicy.java",
    "FckResponseConstructorContract.java",
    "FckResponseBodyContract.java",
    "FileInfoPlaybackCorrelation.java",
    "NativeCelikomWebPanel.java",
]


class GoldenOriginalFallbackGate(unittest.TestCase):
    def test_exactly_two_runtime_files_changed(self):
        names=set(subprocess.check_output([
            "git","diff","--name-only",GOLDEN,"HEAD","--",
            "android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java"
        ],text=True).splitlines())
        self.assertEqual(names,ALLOWED)

    def test_other_playback_and_buttons_are_byte_identical(self):
        for name in IMMUTABLE:
            with self.subTest(name=name):
                current=(MODULE/name).read_bytes()
                golden=subprocess.check_output(
                    ["git","show",f"{GOLDEN}:{MODULE/name}"])
                self.assertEqual(current,golden)

    def test_only_one_fileinfo_method_modified_outside_earlier_stop_reset(self):
        witness=WITNESS.read_text()
        golden=subprocess.check_output(
            ["git","show",f"{GOLDEN}:{WITNESS}"],text=True)
        self.assertIn('owner_auto_on_reset_24025592',witness)
        self.assertNotIn('CelikomOwnedRestartRequest',witness)
        self.assertNotIn('audibleRequested',witness)
        self.assertIn('NEXT_TRACK_ONLY_PLAYER_UNTOUCHED',witness)
        self.assertIn('NEXT_TRACK_ONLY_NO_CURRENT_PLAYER_RESELECT',witness)
        self.assertIn('CelikoFileInfoResponsePatcher.restorePreviouslyPatched(body)',witness)
        self.assertEqual(witness.count('CelikoFileInfoResponsePatcher.restorePreviouslyPatched(body)'),2)
        for anchor in ['private void processFckFileInfoResponse(',
                       'private synchronized void loadNextTrackManualStop(']:
            self.assertIn(anchor,witness)
        patch=subprocess.check_output(
            ["git","diff","--unified=0",GOLDEN,"HEAD","--",str(WITNESS)],
            text=True)
        self.assertIn('owner_auto_on_reset_24025592',patch)
        self.assertIn('REUSED_DTO_RESTORED',patch)
        self.assertNotIn('grantForFileInfoResponse(trackId);\n+',patch)
        self.assertIn('CelikoFileInfoResponsePatcher.patch(body, grant.audioUrl);',witness)
        self.assertIn('CelikoFileInfoResponsePatcher.patch(body, grant.audioUrl);',golden)

    def test_restore_guard_is_identity_only_and_bounded(self):
        p=PATCHER.read_text()
        self.assertIn('IdentityHashMap<Object,List<SavedField>>',p)
        self.assertIn('MAX_ORIGINAL_SNAPSHOTS=64',p)
        self.assertIn('static synchronized int restorePreviouslyPatched(Object body)',p)
        self.assertIn('static synchronized Result patch(Object body,String replacementUrl)',p)
        self.assertIn('field.stillPatched(info)',p)
        self.assertIn('new ArrayList<Object>((List<?>)patched)',p)
        self.assertIn('rememberSuccessfulPatch(info,changed);',p)
        self.assertIn('restorePreviouslyPatched(body);',p)
        self.assertNotIn('System.out.println(',p)

if __name__=="__main__":
    unittest.main()
