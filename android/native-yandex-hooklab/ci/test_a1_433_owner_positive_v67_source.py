"""A1-433: protect complete last-owner-confirmed ordinary audible v24025567 module.

This checks exact three runtime Git blobs at source commit
0c853dac6f24f18ee9aded19f1fdd73a87f9db08. A successful static check
is not acoustic proof for the new APK or same-song Start/Stop.
"""
import hashlib
import unittest
from pathlib import Path

ROOT = Path(__file__).resolve().parents[3]
JAVA = ROOT / "android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness"
SOURCE_BLOBS = {
    "ExitCallsiteWitness.java": "f09e5c06b560894035b886d532ae61b3981d6f29",
    "NativeCelikomWebPanel.java": "eeeb97014cb5c8b7337a6d05d094da09ffe93aee",
    "NativeCelikomNotification.java": "23ac4ace353c24a9726d8a4098851fcdc414063d",
}

class OwnerPositiveSource(unittest.TestCase):
    def test_exact_v67_three_runtime_blobs(self):
        for name, expected in SOURCE_BLOBS.items():
            with self.subTest(name=name):
                contents = (JAVA / name).read_bytes()
                blob = b"blob " + str(len(contents)).encode() + b"\0" + contents
                self.assertEqual(hashlib.sha1(blob).hexdigest(), expected)

    def test_fileinfo_audio_path_and_owner_commands_not_new_stubs(self):
        source = (JAVA / "ExitCallsiteWitness.java").read_text(encoding="utf-8")
        web = (JAVA / "NativeCelikomWebPanel.java").read_text(encoding="utf-8")
        note = (JAVA / "NativeCelikomNotification.java").read_text(encoding="utf-8")
        for text in ("processFckFileInfoResponse(", "CelikoFileInfoResponsePatcher.patch(",
                     "grantForFileInfoResponse(", "setMobileManualStop(activity,true);",
                     "setMobileManualStop(activity,false);"):
            self.assertIn(text, source)
        self.assertNotIn("tryEarlyOwnerActivation", source)
        self.assertIn("new NativeWindowSongPresence(", note)
        self.assertIn("renderCurrentSong.lastKey===key", web)
        self.assertIn("existing.activity==activity", web)


if __name__ == "__main__":
    unittest.main()
