"""Synthetic tests for the prebuilt owner APK Redroid gate."""
import subprocess
import unittest
from types import SimpleNamespace
from unittest.mock import patch

from a1_405_redroid_install_existing_apk import (
    PACKAGE,
    grant_activity_seen,
    process_seen,
    resumed_activity_seen,
    GateError,
    _run,
    parse_launchable_activity,
)


class A1405RedroidOwnerApkTests(unittest.TestCase):
    def test_launchable_activity_is_read_from_aapt_badging(self):
        self.assertEqual(
            parse_launchable_activity("package: name='x'\\nlaunchable-activity: name='ru.yandex.music.MainActivity'"),
            "ru.yandex.music.MainActivity",
        )

    def test_missing_launchable_activity_is_not_invented(self):
        self.assertIsNone(parse_launchable_activity("package: name='x'"))

    @patch("a1_405_redroid_install_existing_apk.subprocess.run")
    def test_host_command_failure_reports_safe_stage_and_exit_code(self, run):
        run.return_value = SimpleNamespace(returncode=23, stdout="", stderr="private command output")
        with self.assertRaises(GateError) as raised:
            _run(["sensitive", "arguments"], stage="APK_SIGNATURE_VERIFY")
        self.assertEqual(str(raised.exception), "APK_SIGNATURE_VERIFY_COMMAND_FAILED_RC_23")
        self.assertNotIn("private command output", str(raised.exception))

    @patch("a1_405_redroid_install_existing_apk.subprocess.run")
    def test_host_command_timeout_reports_safe_stage(self, run):
        run.side_effect = subprocess.TimeoutExpired(cmd=["sensitive"], timeout=1)
        with self.assertRaises(GateError) as raised:
            _run(["sensitive", "arguments"], stage="APK_INSTALL")
        self.assertEqual(str(raised.exception), "APK_INSTALL_COMMAND_TIMEOUT")

    def test_only_clone_resumed_activity_counts(self):
        dump = (
            "mResumedActivity: ActivityRecord{123 u0 "
            + PACKAGE
            + "/ru.yandex.music.MainActivity t12}"
        )
        self.assertTrue(resumed_activity_seen(dump))
        self.assertFalse(resumed_activity_seen("mResumedActivity: ActivityRecord{u0 com.android.settings/.Settings}"))

    def test_top_resumed_activity_is_supported(self):
        dump = "topResumedActivity=ActivityRecord{u0 " + PACKAGE + "/.MainActivity}"
        self.assertTrue(resumed_activity_seen(dump))

    def test_grant_credentials_activity_is_detected(self):
        self.assertTrue(grant_activity_seen(
            "mResumedActivity: ActivityRecord{u0 com.android.server.accounts.GrantCredentialsPermissionActivity}"
        ))
        self.assertFalse(grant_activity_seen("mResumedActivity: ActivityRecord{u0 " + PACKAGE + "/.MainActivity}"))

    def test_process_check_requires_clone_package(self):
        self.assertTrue(process_seen("u0_a123  1234  1  pro.celikom.yandex.nativeclonelab"))
        self.assertFalse(process_seen("u0_a123  1234  1  com.yandex.music"))


if __name__ == "__main__":
    unittest.main()
