#!/usr/bin/env python3
from __future__ import annotations

import sys
import unittest
from pathlib import Path

sys.path.insert(0, str(Path(__file__).resolve().parents[1]))
import floki_windows_runner_stale_worker_guard as guard


class RunnerStaleWorkerGuardTests(unittest.TestCase):
    def setUp(self):
        self.event_time = guard.parse_log_time("2026-11-28 19:38:41")

    def test_detects_windows_stage_dispatch_cancellation(self):
        lines = [
            "[2026-11-28 19:38:41Z INFO JobDispatcher] Pull OrchestrationId "
            "12345678.publish_floki.stage.__default from JWT claims",
            "[2026-11-28 19:38:41Z ERR  JobDispatcher] We are not yet checking "
            "the state of jobrequest 5b4ee677-b6ad-54a3-a1db-609c8644633e status. "
            "Cancel running worker right away.",
        ]
        events = guard.parse_stage_cancel_events(lines)
        self.assertEqual(len(events), 1)
        self.assertEqual(events[0].job_request_id, "5b4ee677-b6ad-54a3-a1db-609c8644633e")
        self.assertIn("publish_floki.stage", events[0].orchestration_id)

    def test_ignores_non_windows_dispatch(self):
        lines = [
            "[2026-11-28 19:38:41Z INFO JobDispatcher] Pull OrchestrationId "
            "12345678.android_a1.stage.__default from JWT claims",
            "[2026-11-28 19:38:41Z ERR  JobDispatcher] We are not yet checking "
            "the state of jobrequest 5b4ee677 status. Cancel running worker right away.",
        ]
        self.assertEqual(guard.parse_stage_cancel_events(lines), [])

    def test_requires_cancel_close_to_windows_stage_orchestration(self):
        lines = [
            "[2026-11-28 19:37:00Z INFO JobDispatcher] Pull OrchestrationId "
            "12345678.publish_floki.stage.__default from JWT claims",
            "[2026-11-28 19:38:41Z ERR  JobDispatcher] We are not yet checking "
            "the state of jobrequest 5b4ee677 status. Cancel running worker right away.",
        ]
        self.assertEqual(guard.parse_stage_cancel_events(lines), [])

    def test_selects_only_one_pre_cancel_worker(self):
        candidates = [
            guard.WorkerCandidate(101, self.event_time - 120, True, True),
            guard.WorkerCandidate(102, self.event_time + 5, True, True),
        ]
        selected = guard.select_worker_to_reap(
            guard.DispatchCancel(self.event_time, "old-job", "publish_floki.stage"),
            candidates,
            self.event_time + 120,
        )
        self.assertIsNotNone(selected)
        self.assertEqual(selected.pid, 101)

    def test_does_not_select_worker_started_after_cancel(self):
        candidates = [guard.WorkerCandidate(102, self.event_time + 5, True, True)]
        selected = guard.select_worker_to_reap(
            guard.DispatchCancel(self.event_time, "old-job", "publish_floki.stage"),
            candidates,
            self.event_time + 120,
        )
        self.assertIsNone(selected)

    def test_does_not_select_worker_started_at_cancel_boundary(self):
        candidates = [guard.WorkerCandidate(102, self.event_time - 1, True, True)]
        selected = guard.select_worker_to_reap(
            guard.DispatchCancel(self.event_time, "old-job", "publish_floki.stage"),
            candidates,
            self.event_time + 120,
        )
        self.assertIsNone(selected)

    def test_fails_closed_when_multiple_old_workers_exist(self):
        candidates = [
            guard.WorkerCandidate(101, self.event_time - 120, True, True),
            guard.WorkerCandidate(102, self.event_time - 90, True, True),
        ]
        selected = guard.select_worker_to_reap(
            guard.DispatchCancel(self.event_time, "old-job", "publish_floki.stage"),
            candidates,
            self.event_time + 120,
        )
        self.assertIsNone(selected)

    def test_fails_closed_for_wrong_runner_or_process_tree(self):
        candidates = [
            guard.WorkerCandidate(101, self.event_time - 120, False, True),
            guard.WorkerCandidate(102, self.event_time - 90, True, False),
        ]
        selected = guard.select_worker_to_reap(
            guard.DispatchCancel(self.event_time, "old-job", "publish_floki.stage"),
            candidates,
            self.event_time + 120,
        )
        self.assertIsNone(selected)

    def test_waits_until_cancellation_is_at_least_60_seconds_old(self):
        candidates = [guard.WorkerCandidate(101, self.event_time - 120, True, True)]
        selected = guard.select_worker_to_reap(
            guard.DispatchCancel(self.event_time, "old-job", "publish_floki.stage"),
            candidates,
            self.event_time + 59,
        )
        self.assertIsNone(selected)

    def test_ignores_expired_cancellation_events(self):
        candidates = [guard.WorkerCandidate(101, self.event_time - 120, True, True)]
        selected = guard.select_worker_to_reap(
            guard.DispatchCancel(self.event_time, "old-job", "publish_floki.stage"),
            candidates,
            self.event_time + 86401,
        )
        self.assertIsNone(selected)

    def test_release_stage_concurrency_is_global(self):
        workflow = Path(".github/workflows/windows-stable-floki-private-stage.yml").read_text()
        self.assertIn("group: celikom-windows-stable-floki-promotion\n", workflow)
        self.assertNotIn("inputs.version || '0.24.65'", workflow)


if __name__ == "__main__":
    unittest.main(verbosity=2)
