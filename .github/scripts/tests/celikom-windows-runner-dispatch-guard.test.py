#!/usr/bin/env python3
from __future__ import annotations

import sys
import unittest
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import celikom_windows_runner_dispatch_guard as guard


OLD_JOB = "5b4ee677-b6ad-54a3-a1db-609c8644633e"
NEW_JOB = "7fbf9c1e-1234-5678-9abc-0123456789ab"
OLD_PLAN = "72c4937d-a587-8059-b29b-3705f6f221b4"
NEW_PLAN = "32ca17e3-aaaa-bbbb-cccc-1234567890ab"
EVENT_TIME = guard.parse_log_time("2026-11-28 19:38:41")


def fixture(old_workflow="celikom-win-crossbuild-floki", new_workflow="publish_floki.stage",
            old_job="cross-compile", new_job="stage", include_old_completion=True,
            include_new_start=False, include_old_start=True, later_android_request=False):
    lines = [
        f"[2026-11-28 18:37:07Z INFO JobDispatcher] Job request 0 for plan {OLD_PLAN} job {OLD_JOB} received.",
        f"[2026-11-28 18:37:07Z INFO JobDispatcher] Pull OrchestrationId {OLD_PLAN}.{old_workflow}.{old_job}.__default from JWT claims",
    ]
    if include_old_start:
        lines.append(
            f"[2026-11-28 18:37:18Z INFO Terminal] WRITE LINE: 2026-11-28 18:37:18Z: Running job: {old_job}"
        )
    if include_old_completion:
        lines.append(
            f"[2026-11-28 18:40:06Z INFO Terminal] WRITE LINE: 2026-11-28 18:40:06Z: Job {old_job} completed with result: Succeeded"
        )
    lines.extend([
        f"[2026-11-28 19:38:41Z INFO JobDispatcher] Job request 0 for plan {NEW_PLAN} job {NEW_JOB} received.",
        f"[2026-11-28 19:38:41Z INFO JobDispatcher] Pull OrchestrationId {NEW_PLAN}.{new_workflow}.{new_job}.__default from JWT claims",
    ])
    lines.append(
        f"[2026-11-28 19:38:41Z ERR  JobDispatcher] We are not yet checking the state of jobrequest {OLD_JOB} status. Cancel running worker right away."
    )
    if include_new_start:
        lines.append(
            f"[2026-11-28 19:38:42Z INFO Terminal] WRITE LINE: 2026-11-28 19:38:42Z: Running job: {new_job}"
        )
    return lines


class WindowsRunnerDispatchGuardTests(unittest.TestCase):
    def test_run30_stale_windows_crossbuild_to_windows_stage_is_detected(self):
        events = guard.parse_dispatch_events(fixture())
        self.assertEqual(len(events), 1)
        event = events[0]
        self.assertEqual(event.old_job_id, OLD_JOB)
        self.assertEqual(event.new_job_id, NEW_JOB)
        self.assertIn("celikom-win-crossbuild-floki", event.old_orchestration)
        self.assertIn("publish_floki.stage", event.new_orchestration)
        self.assertTrue(event.old_started)
        self.assertTrue(event.old_completed)
        self.assertFalse(event.new_started)
        self.assertFalse(event.newer_job_request_after_event)

    def test_android_a1_previous_job_is_never_recovered(self):
        event = guard.parse_dispatch_events(
            fixture(old_workflow="android-a1-owner-floki-spool", old_job="stage-verified-signed-apk")
        )[0]
        self.assertEqual(
            guard.recovery_decision(event, EVENT_TIME + 120, 900, True, EVENT_TIME - 86400, 0, False),
            "previous_job_not_windows",
        )

    def test_android_a1_new_job_is_never_recovered(self):
        event = guard.parse_dispatch_events(
            fixture(new_workflow="android-a1-owner-floki-spool", new_job="stage-verified-signed-apk")
        )[0]
        self.assertEqual(
            guard.recovery_decision(event, EVENT_TIME + 120, 900, True, EVENT_TIME - 86400, 0, False),
            "new_job_not_windows",
        )

    def test_previous_job_must_be_confirmed_started(self):
        event = guard.parse_dispatch_events(fixture(include_old_start=False))[0]
        self.assertFalse(event.old_started)
        self.assertEqual(
            guard.recovery_decision(event, EVENT_TIME + 120, 900, True, EVENT_TIME - 86400, 0, False),
            "previous_job_not_confirmed_started",
        )

    def test_repeated_exact_rejected_windows_dispatch_can_recover(self):
        older_job = "aaaaaaaa-bbbb-cccc-dddd-eeeeeeeeeeee"
        lines = fixture(old_workflow="publish_floki.stage", old_job="stage",
                        include_old_completion=False, include_old_start=False)
        lines.insert(2, f"[2026-11-28 18:37:07Z ERR  JobDispatcher] We are not yet checking the state of jobrequest {older_job} status. Cancel running worker right away.")
        event = guard.parse_dispatch_events(lines)[-1]
        self.assertTrue(event.old_dispatch_rejected)
        self.assertEqual(guard.recovery_decision(event, EVENT_TIME+120, 900, True, EVENT_TIME-86400, 0, False),
                         "restart_listener")
        self.assertEqual(guard.recovery_decision(event, EVENT_TIME+120, 900, True, EVENT_TIME-86400, 1, False),
                         "worker_present")
        self.assertEqual(guard.recovery_decision(guard.replace(event, new_orchestration="android-a1-owner-floki-spool.stage"),
                         EVENT_TIME+120, 900, True, EVENT_TIME-86400, 0, False), "new_job_not_windows")
        self.assertEqual(guard.recovery_decision(guard.replace(event, newer_job_request_after_event=True),
                         EVENT_TIME+120, 900, True, EVENT_TIME-86400, 0, False), "newer_job_request_seen")
        self.assertFalse(guard.parse_dispatch_events(fixture(include_old_start=False, include_old_completion=False))[-1].old_dispatch_rejected)

    def test_previous_job_must_be_confirmed_completed(self):
        event = guard.parse_dispatch_events(fixture(include_old_completion=False))[0]
        self.assertFalse(event.old_completed)
        self.assertEqual(
            guard.recovery_decision(event, EVENT_TIME + 120, 900, True, EVENT_TIME - 86400, 0, False),
            "previous_job_not_confirmed_complete",
        )

    def test_later_android_request_supersedes_windows_event(self):
        lines = fixture()
        lines.extend([
            "[2026-11-28 19:39:05Z INFO JobDispatcher] Job request 0 for plan aaaaaaaa-bbbb-cccc-dddd-eeeeeeeeeeee job 99999999-8888-7777-6666-555555555555 received.",
            "[2026-11-28 19:39:05Z INFO JobDispatcher] Pull OrchestrationId aaaaaaaa-bbbb-cccc-dddd-eeeeeeeeeeee.android-a1-owner-floki-spool.stage-verified-signed-apk.__default from JWT claims",
        ])
        event = guard.parse_dispatch_events(lines)[0]
        self.assertTrue(event.newer_job_request_after_event)
        self.assertEqual(
            guard.recovery_decision(event, EVENT_TIME + 120, 900, True, EVENT_TIME - 86400, 0, False),
            "newer_job_request_seen",
        )

    def test_same_second_later_android_request_supersedes_windows_event(self):
        lines = fixture()
        lines.extend([
            "[2026-11-28 19:38:41Z INFO JobDispatcher] Job request 0 for plan aaaaaaaa-bbbb-cccc-dddd-eeeeeeeeeeee job 99999999-8888-7777-6666-555555555555 received.",
            "[2026-11-28 19:38:41Z INFO JobDispatcher] Pull OrchestrationId aaaaaaaa-bbbb-cccc-dddd-eeeeeeeeeeee.android-a1-owner-floki-spool.stage-verified-signed-apk.__default from JWT claims",
        ])
        event = guard.parse_dispatch_events(lines)[0]
        self.assertTrue(event.newer_job_request_after_event)
        self.assertEqual(
            guard.recovery_decision(event, EVENT_TIME + 120, 900, True, EVENT_TIME - 86400, 0, False),
            "newer_job_request_seen",
        )

    def test_same_second_android_request_in_other_log_supersedes_windows_event(self):
        lines = fixture()
        cancellation = next(i for i, line in enumerate(lines) if "Cancel running worker right away" in line)
        lines[cancellation:cancellation] = [
            "[2026-11-28 19:38:41Z INFO JobDispatcher] Job request 0 for plan aaaaaaaa-bbbb-cccc-dddd-eeeeeeeeeeee job 99999999-8888-7777-6666-555555555555 received.",
            "[2026-11-28 19:38:41Z INFO JobDispatcher] Pull OrchestrationId aaaaaaaa-bbbb-cccc-dddd-eeeeeeeeeeee.android-a1-owner-floki-spool.stage-verified-signed-apk.__default from JWT claims",
        ]
        event = guard.parse_dispatch_events(lines)[0]
        self.assertTrue(event.newer_job_request_after_event)
        self.assertEqual(
            guard.recovery_decision(event, EVENT_TIME + 120, 900, True, EVENT_TIME - 86400, 0, False),
            "newer_job_request_seen",
        )

    def test_new_job_must_not_have_started(self):
        event = guard.parse_dispatch_events(fixture(include_new_start=True))[0]
        self.assertTrue(event.new_started)
        self.assertEqual(
            guard.recovery_decision(event, EVENT_TIME + 120, 900, True, EVENT_TIME - 86400, 0, False),
            "new_job_already_started",
        )

    def test_waits_at_least_sixty_seconds(self):
        event = guard.parse_dispatch_events(fixture())[0]
        self.assertEqual(
            guard.recovery_decision(event, EVENT_TIME + 59, 900, True, EVENT_TIME - 86400, 0, False),
            "event_too_recent",
        )

    def test_expires_old_dispatch_events(self):
        event = guard.parse_dispatch_events(fixture())[0]
        self.assertEqual(
            guard.recovery_decision(event, EVENT_TIME + 901, 900, True, EVENT_TIME - 86400, 0, False),
            "event_expired",
        )

    def test_does_not_restart_when_any_worker_is_present(self):
        event = guard.parse_dispatch_events(fixture())[0]
        self.assertEqual(
            guard.recovery_decision(event, EVENT_TIME + 120, 900, True, EVENT_TIME - 86400, 1, False),
            "worker_present",
        )

    def test_does_not_restart_if_listener_already_restarted_after_event(self):
        event = guard.parse_dispatch_events(fixture())[0]
        self.assertEqual(
            guard.recovery_decision(event, EVENT_TIME + 120, 900, True, EVENT_TIME + 10, 0, False),
            "listener_already_restarted",
        )

    def test_requires_active_service_and_unhandled_event(self):
        event = guard.parse_dispatch_events(fixture())[0]
        self.assertEqual(
            guard.recovery_decision(event, EVENT_TIME + 120, 900, False, EVENT_TIME - 86400, 0, False),
            "runner_service_not_active",
        )
        self.assertEqual(
            guard.recovery_decision(event, EVENT_TIME + 120, 900, True, EVENT_TIME - 86400, 0, True),
            "event_already_handled",
        )

    def test_handled_state_uses_creation_modes_without_chmod(self):
        import stat
        import tempfile
        from unittest.mock import patch

        with tempfile.TemporaryDirectory() as temporary:
            state = Path(temporary) / "guard-state" / "celikom-floki-ci01.last"
            with patch.object(guard.os, "chmod", side_effect=AssertionError("chmod must not be used")):
                guard.write_handled_state(state, "runner|event|old|new")
            self.assertEqual(state.read_text(encoding="utf-8"), "runner|event|old|new\n")
            self.assertEqual(stat.S_IMODE(state.parent.stat().st_mode), 0o700)
            self.assertEqual(stat.S_IMODE(state.stat().st_mode), 0o600)

    def test_cli_defaults_to_dry_run_and_apply_is_explicit(self):
        from unittest.mock import patch

        with patch.object(guard.sys, "argv", [
            "celikom_windows_runner_dispatch_guard.py",
            "--max-event-age", "86400",
            "--runner", "celikom-floki-ci01",
        ]), patch.object(guard.time, "time", return_value=12345.0), patch.object(guard, "inspect_runner") as inspect:
            self.assertEqual(guard.main(), 0)
            inspect.assert_called_once_with(guard.RUNNERS[0], 12345.0, 86400, dry_run=True)

        with patch.object(guard.sys, "argv", [
            "celikom_windows_runner_dispatch_guard.py",
            "--apply",
            "--max-event-age", "86400",
            "--runner", "celikom-floki-ci01",
        ]), patch.object(guard.time, "time", return_value=12345.0), patch.object(guard, "inspect_runner") as inspect, patch.object(guard.os, "open", return_value=99), patch.object(guard.os, "close"), patch.object(guard.fcntl, "flock"):
            self.assertEqual(guard.main(), 0)
            inspect.assert_called_once_with(guard.RUNNERS[0], 12345.0, 86400, dry_run=False)

    def test_installer_uses_default_dry_run_and_verifies_partial_target(self):
        installer = Path(".github/deploy/windows-runner-guard-install.sh").read_text()
        self.assertNotIn("--dry-run", installer)
        self.assertIn(
            'python3 "$TARGET" --max-event-age 86400 --runner celikom-floki-ci01 >/dev/null',
            installer,
        )
        self.assertIn(
            'dry_output=$(python3 "$TARGET" --max-event-age 86400 --runner celikom-floki-ci01)',
            installer,
        )
        self.assertIn("""[[ "$(stat -c '%u:%g:%a:%h' "$TARGET")" == "0:0:600:1" ]]""", installer)
        self.assertIn('[[ "$target_sha" == "$source_sha" ]]', installer)
        self.assertIn("CELIKOM_WINDOWS_RUNNER_GUARD_EXISTING_TARGET_VERIFIED", installer)

    def test_runner_guard_install_uses_private_creation_umask_only(self):
        installer = Path(".github/deploy/windows-runner-guard-install.sh").read_text()
        workflow = Path(".github/workflows/floki-temporary-maintenance.yml").read_text()
        self.assertIn("umask 077", installer)
        self.assertIn("umask 077", workflow)
        self.assertIn('cat "$SOURCE" > "$TARGET"', installer)
        self.assertNotIn("chmod", installer)
        self.assertNotIn("chown", installer)
        self.assertNotIn("install -m", installer)
        windows_operation = workflow.split(
            'if [[ "$request" == .github/deploy/windows-runner-guard-install.sh ]]; then', 1
        )[1].split("\n          else\n", 1)[0]
        self.assertNotIn("chmod", windows_operation)
        self.assertNotIn("chown", windows_operation)
        self.assertNotIn("install -m", windows_operation)
        self.assertIn("CELIKOM_WINDOWS_RUNNER_CURRENT_EVENT_ALREADY_SAFE_NO_RESTART", installer)

    def test_windows_jobs_share_one_non_cancelling_runner_lock(self):
        stage = Path(".github/workflows/windows-stable-floki-private-stage.yml").read_text()
        crossbuild = Path(".github/workflows/celikom-win-crossbuild-floki.yml").read_text()
        group = "group: celikom-floki-windows-runner-exclusive"
        self.assertIn(group, stage)
        self.assertIn(group, crossbuild)
        self.assertIn("cancel-in-progress: false", stage)
        self.assertIn("cancel-in-progress: false", crossbuild)

    def test_shared_runner_inventory_is_serialized(self):
        inventory = Path(".github/workflows/celikom-runner-spool-inventory.yml").read_text()
        self.assertIn("max-parallel: 1", inventory)


if __name__ == "__main__":
    unittest.main(verbosity=2)
