#!/usr/bin/env python3
"""Contract tests: read-only ADB and no private media data in output."""
import sys
import unittest
from pathlib import Path
from unittest.mock import patch

sys.path.insert(0, str(Path(__file__).parent))
import a1_414_runtime_media_session_capabilities_readonly as observer

SAMPLE = """Sessions Stack:
 MediaSessionRecord{one}
    package=other.music
    state=PlaybackState {state=3, actions=32768, custom actions=[]}
 MediaSessionRecord{two}
    ownerPid=999
    package=pro.celikom.yandex.nativeclonelab
    state=PlaybackState {state=3, position=7000, speed=1.0, actions=33800, custom actions=[Action:mName='private action', mIcon=123, mExtras=Bundle[EMPTY_PARCEL]], active item id=5, error=null}
    title=privateTitleShouldNeverAppear
 MediaSessionRecord{three}
    package=ru.yandex.music
    state=PlaybackState {state=2, actions=4, custom actions=[]}
"""


class RuntimeSessionObservationTest(unittest.TestCase):
    def test_exact_package_preserves_no_user_media(self):
        result = observer.parse_session_dump(SAMPLE)
        self.assertEqual(result["matching_session_count"], 1)
        row = result["sessions"][0]
        self.assertEqual(row["action_bitmask"], 33800)
        self.assertIn("PREPARE_FROM_MEDIA_ID", row["standard_actions"])
        self.assertEqual(row["custom_action_count"], 1)
        self.assertNotIn("privateTitleShouldNeverAppear", repr(result))
        self.assertNotIn("private action", repr(result))
        self.assertNotIn("7000", repr(result))
        self.assertFalse(result["current_fileinfo_refetch_proven"])
        self.assertFalse(result["gapless_audio_change_proven"])

    def test_original_separate_from_clone(self):
        result = observer.parse_session_dump(SAMPLE, "ru.yandex.music")
        self.assertEqual(result["matching_session_count"], 1)
        self.assertEqual(result["sessions"][0]["standard_actions"], ["PLAY"])
        self.assertEqual(result["sessions"][0]["custom_action_count"], 0)

    def test_absence_does_not_infer_controls(self):
        result = observer.parse_session_dump("no MediaSessionRecord")
        self.assertEqual(result["verdict"], "TARGET_ACTIVE_SESSION_NOT_OBSERVED")

    def test_disallows_arbitrary_packages_or_device_commands(self):
        with self.assertRaises(ValueError):
            observer.parse_session_dump(SAMPLE, "unrelated.package")
        with self.assertRaises(ValueError):
            observer.run_on_device("x;rm -rf /", observer.DEFAULT_PACKAGE)

    def test_only_readonly_adb_command(self):
        response = type("R", (), {"returncode": 0, "stdout": SAMPLE.encode(), "stderr": b""})()
        with patch.object(observer.subprocess, "run", return_value=response) as subprocess_run:
            result = observer.run_on_device("HONOR-50", observer.DEFAULT_PACKAGE)
        self.assertEqual(result["matching_session_count"], 1)
        self.assertEqual(subprocess_run.call_args.args[0],
                         ["adb", "-s", "HONOR-50", "shell", "dumpsys", "media_session"])


if __name__ == "__main__":
    unittest.main()
