"""Synthetic tests for the prebuilt owner APK Redroid gate."""
import subprocess
import unittest
from types import SimpleNamespace
from unittest.mock import patch

from a1_405_redroid_install_existing_apk import (
    PACKAGE,
    GateError,
    _run,
    grant_activity_seen,
    package_manager_activity_args,
    parse_gate_report_line,
    parse_package_manager_components,
    process_seen,
    resolve_launcher_component,
    resumed_activity_seen,
    start_resolved_activity,
)


class A1405RedroidOwnerApkTests(unittest.TestCase):
    def test_gate_report_parser_extracts_json_after_safe_prefix(self):
        report = {"verdict": "REDROID_ANDROID13_STARTUP_PASS_ACCOUNT_PROMPT_NOT_TESTED"}
        self.assertEqual(
            parse_gate_report_line(
                'A1_405_REDROID_OWNER_APK_GATE {"verdict": "REDROID_ANDROID13_STARTUP_PASS_ACCOUNT_PROMPT_NOT_TESTED"}'
            ),
            report,
        )

    def test_gate_report_parser_rejects_missing_prefix(self):
        with self.assertRaises(GateError) as raised:
            parse_gate_report_line('{"verdict": "PASS"}')
        self.assertEqual(str(raised.exception), "REDROID_GATE_REPORT_INVALID")

    def test_gate_report_parser_rejects_invalid_json(self):
        with self.assertRaises(GateError) as raised:
            parse_gate_report_line("A1_405_REDROID_OWNER_APK_GATE not-json")
        self.assertEqual(str(raised.exception), "REDROID_GATE_REPORT_INVALID")

    def test_package_manager_resolves_real_clone_launcher_component(self):
        component = f"{PACKAGE}/.MainActivity"
        self.assertEqual(
            resolve_launcher_component(component + "\n", component + "\n"),
            component,
        )

    def test_components_from_foreign_packages_are_ignored(self):
        clone_component = f"{PACKAGE}/.MainActivity"
        output = "com.android.settings/.Settings\n" + clone_component + "\n"
        self.assertEqual(
            parse_package_manager_components(output, "No activities found"),
            [clone_component],
        )

    def test_no_package_manager_launcher_result_fails_closed_as_absent(self):
        self.assertIsNone(
            resolve_launcher_component("No activities found\n", "No activity found\n")
        )

    def test_malformed_package_manager_response_fails_closed(self):
        with self.assertRaises(GateError) as raised:
            resolve_launcher_component(
                "Activity #0: not-a-component\n",
                f"{PACKAGE}/.MainActivity\n",
            )
        self.assertEqual(
            str(raised.exception),
            "PACKAGE_MANAGER_ACTIVITY_RESPONSE_INVALID",
        )

    def test_resolved_component_must_be_present_in_query_results(self):
        with self.assertRaises(GateError) as raised:
            resolve_launcher_component(
                f"{PACKAGE}/.MainActivity\n",
                f"{PACKAGE}/.OtherActivity\n",
            )
        self.assertEqual(
            str(raised.exception),
            "PACKAGE_MANAGER_ACTIVITY_RESPONSE_INVALID",
        )

    def test_package_manager_commands_are_scoped_to_exact_clone_package(self):
        for command in ("query-activities", "resolve-activity"):
            args = package_manager_activity_args(command)
            self.assertEqual(args[:3], ["/system/bin/cmd", "package", command])
            self.assertIn("--user", args)
            self.assertIn("0", args)
            self.assertIn("-a", args)
            self.assertIn("android.intent.action.MAIN", args)
            self.assertIn("-c", args)
            self.assertIn("android.intent.category.LAUNCHER", args)
            self.assertIn("-p", args)
            self.assertIn(PACKAGE, args)

    @patch("a1_405_redroid_install_existing_apk._guest")
    def test_launch_uses_resolved_component_with_am_start_wait(self, guest):
        component = f"{PACKAGE}/.MainActivity"
        guest.return_value = "Starting: Intent { cmp=" + component + " }\nStatus: ok\n"
        start_resolved_activity(component)
        guest.assert_called_once_with(
            "APP_LAUNCH",
            "/system/bin/am",
            "start",
            "-W",
            "-n",
            component,
            timeout=60,
        )

    @patch("a1_405_redroid_install_existing_apk._guest")
    def test_launch_requires_status_ok(self, guest):
        guest.return_value = "Status: timeout\n"
        with self.assertRaises(GateError) as raised:
            start_resolved_activity(f"{PACKAGE}/.MainActivity")
        self.assertEqual(str(raised.exception), "APP_LAUNCH_NOT_CONFIRMED")

    @patch("a1_405_redroid_install_existing_apk._guest")
    def test_foreign_component_is_never_launched(self, guest):
        with self.assertRaises(GateError) as raised:
            start_resolved_activity("com.android.settings/.Settings")
        self.assertEqual(str(raised.exception), "PACKAGE_MANAGER_COMPONENT_PACKAGE_MISMATCH")
        guest.assert_not_called()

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
