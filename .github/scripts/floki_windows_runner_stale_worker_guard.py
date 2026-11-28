#!/usr/bin/env python3
"""Fail-closed recovery for the known GitHub Actions Runner stale-worker dispatch race.

Only acts when the runner has logged a cancellation caused by a new
publish_floki.stage assignment, the cancellation is at least 60 seconds old,
and exactly one pre-cancel Runner.Worker process remains in that runner's
container. It never restarts or signals Runner.Listener.
"""
from __future__ import annotations

import argparse
import datetime as dt
import os
import re
import signal
import subprocess
import sys
import time
from dataclasses import dataclass
from pathlib import Path
from typing import Iterable


@dataclass(frozen=True)
class RunnerSpec:
    name: str
    unit: str
    root: Path


RUNNERS = (
    RunnerSpec("celikom-floki-ci01", "celikom-ci-runner.service", Path("/srv/celikom/ci-runner/runner")),
    RunnerSpec("celikom-floki-ci02", "celikom-ci-runner2.service", Path("/srv/celikom/ci-runner/runner2")),
)

@dataclass(frozen=True)
class DispatchCancel:
    timestamp: float
    job_request_id: str
    orchestration_id: str

@dataclass(frozen=True)
class ProcessInfo:
    pid: int
    ppid: int
    elapsed_seconds: int
    comm: str

@dataclass(frozen=True)
class WorkerCandidate:
    pid: int
    start_epoch: float
    matches_runner: bool
    descendant_of_listener: bool


ORCHESTRATION_RE = re.compile(
    r"\[(?P<ts>\d{4}-\d\d-\d\d \d\d:\d\d:\d\d)Z INFO JobDispatcher\] "
    r"Pull OrchestrationId (?P<orchestration>.+?) from JWT claims"
)
CANCEL_RE = re.compile(
    r"\[(?P<ts>\d{4}-\d\d-\d\d \d\d:\d\d:\d\d)Z ERR\s+JobDispatcher\] "
    r"We are not yet checking the state of jobrequest "
    r"(?P<job_request>[0-9a-fA-F-]+) status\. Cancel running worker right away\."
)


def parse_log_time(value: str) -> float:
    return dt.datetime.strptime(value, "%Y-%m-%d %H:%M:%S").replace(
        tzinfo=dt.timezone.utc
    ).timestamp()


def parse_stage_cancel_events(lines: Iterable[str]) -> list[DispatchCancel]:
    last_orchestration: tuple[float, str] | None = None
    events: list[DispatchCancel] = []
    for line in lines:
        orchestration_match = ORCHESTRATION_RE.search(line)
        if orchestration_match:
            last_orchestration = (
                parse_log_time(orchestration_match.group("ts")),
                orchestration_match.group("orchestration"),
            )
            continue

        cancel_match = CANCEL_RE.search(line)
        if not cancel_match or last_orchestration is None:
            continue

        event_time = parse_log_time(cancel_match.group("ts"))
        orchestration_time, orchestration_id = last_orchestration
        if (
            "publish_floki.stage" in orchestration_id
            and 0 <= event_time - orchestration_time <= 30
        ):
            events.append(
                DispatchCancel(
                    timestamp=event_time,
                    job_request_id=cancel_match.group("job_request"),
                    orchestration_id=orchestration_id,
                )
            )
    return events


def latest_stage_cancel(runner_root: Path, now_epoch: float) -> DispatchCancel | None:
    diag = runner_root / "_diag"
    if not diag.is_dir() or diag.is_symlink():
        return None

    files = sorted(
        diag.glob("Runner_*.log"),
        key=lambda item: item.stat().st_mtime,
        reverse=True,
    )
    events: list[DispatchCancel] = []
    for path in files:
        try:
            if now_epoch - path.stat().st_mtime > 86400:
                break
            lines = path.read_text(encoding="utf-8", errors="replace").splitlines()[-20000:]
            events.extend(parse_stage_cancel_events(lines))
        except OSError:
            continue
    return max(events, key=lambda item: item.timestamp) if events else None


def read_process_table() -> list[ProcessInfo]:
    result = subprocess.run(
        ["ps", "-eo", "pid=,ppid=,etimes=,comm="],
        check=True,
        capture_output=True,
        text=True,
    )
    processes: list[ProcessInfo] = []
    for line in result.stdout.splitlines():
        parts = line.split(None, 3)
        if len(parts) != 4:
            continue
        try:
            processes.append(
                ProcessInfo(
                    pid=int(parts[0]),
                    ppid=int(parts[1]),
                    elapsed_seconds=int(parts[2]),
                    comm=parts[3],
                )
            )
        except ValueError:
            continue
    return processes


def process_matches_runner(pid: int, runner_root: Path) -> bool:
    try:
        process_home = os.stat(f"/proc/{pid}/root/home/runner")
        host_home = os.stat(runner_root)
        return (
            process_home.st_dev == host_home.st_dev
            and process_home.st_ino == host_home.st_ino
        )
    except OSError:
        return False


def is_descendant(pid: int, ancestor_pid: int, by_pid: dict[int, ProcessInfo]) -> bool:
    current = pid
    seen: set[int] = set()
    for _ in range(128):
        process = by_pid.get(current)
        if process is None or process.ppid <= 1 or process.ppid in seen:
            return False
        if process.ppid == ancestor_pid:
            return True
        seen.add(process.ppid)
        current = process.ppid
    return False


def select_worker_to_reap(
    event: DispatchCancel,
    candidates: Iterable[WorkerCandidate],
    now_epoch: float,
    min_cancel_age_seconds: int = 60,
    max_cancel_age_seconds: int = 86400,
) -> WorkerCandidate | None:
    age = now_epoch - event.timestamp
    if age < min_cancel_age_seconds or age > max_cancel_age_seconds:
        return None

    stale = [
        candidate
        for candidate in candidates
        if candidate.matches_runner
        and candidate.descendant_of_listener
        and candidate.start_epoch < event.timestamp - 5
    ]
    return stale[0] if len(stale) == 1 else None


def collect_process_tree(
    root_pid: int,
    processes: list[ProcessInfo],
    runner_root: Path,
) -> list[int]:
    children: dict[int, list[int]] = {}
    for process in processes:
        children.setdefault(process.ppid, []).append(process.pid)

    ordered: list[int] = []
    visited: set[int] = set()

    def visit(pid: int) -> None:
        if pid in visited:
            return
        visited.add(pid)
        for child_pid in children.get(pid, []):
            if process_matches_runner(child_pid, runner_root):
                visit(child_pid)
        ordered.append(pid)

    visit(root_pid)
    return ordered


def terminate_process_tree(pids: list[int], dry_run: bool) -> None:
    if dry_run:
        return

    for pid in pids:
        try:
            os.kill(pid, signal.SIGTERM)
        except ProcessLookupError:
            pass

    deadline = time.time() + 5
    while time.time() < deadline:
        if not any(Path(f"/proc/{pid}").exists() for pid in pids):
            return
        time.sleep(0.25)

    for pid in pids:
        if Path(f"/proc/{pid}").exists():
            try:
                os.kill(pid, signal.SIGKILL)
            except ProcessLookupError:
                pass


def service_is_active(unit: str) -> bool:
    result = subprocess.run(
        ["systemctl", "is-active", "--quiet", unit],
        check=False,
        stdout=subprocess.DEVNULL,
        stderr=subprocess.DEVNULL,
    )
    return result.returncode == 0


def inspect_runner(spec: RunnerSpec, now_epoch: float, dry_run: bool) -> None:
    if not spec.root.is_dir() or spec.root.is_symlink():
        print(f"CELIKOM_RUNNER_GUARD root_missing runner={spec.name}", flush=True)
        return
    if not service_is_active(spec.unit):
        print(f"CELIKOM_RUNNER_GUARD service_not_active runner={spec.name}", flush=True)
        return

    event = latest_stage_cancel(spec.root, now_epoch)
    if event is None:
        print(f"CELIKOM_RUNNER_GUARD no_windows_stage_cancel runner={spec.name}", flush=True)
        return

    age = int(now_epoch - event.timestamp)
    if age < 60:
        print(f"CELIKOM_RUNNER_GUARD cancel_too_recent runner={spec.name} age={age}s", flush=True)
        return
    if age > 86400:
        print(f"CELIKOM_RUNNER_GUARD cancel_expired runner={spec.name} age={age}s", flush=True)
        return

    processes = read_process_table()
    by_pid = {process.pid: process for process in processes}
    listeners = [
        process for process in processes
        if process.comm == "Runner.Listener"
        and process_matches_runner(process.pid, spec.root)
    ]
    if len(listeners) != 1:
        print(
            f"CELIKOM_RUNNER_GUARD listener_count_not_one runner={spec.name} count={len(listeners)}",
            flush=True,
        )
        return

    listener = listeners[0]
    candidates = [
        WorkerCandidate(
            pid=process.pid,
            start_epoch=now_epoch - process.elapsed_seconds,
            matches_runner=process_matches_runner(process.pid, spec.root),
            descendant_of_listener=is_descendant(process.pid, listener.pid, by_pid),
        )
        for process in processes
        if process.comm == "Runner.Worker"
    ]
    worker = select_worker_to_reap(event, candidates, now_epoch)
    if worker is None:
        print(
            f"CELIKOM_RUNNER_GUARD no_unique_stale_worker runner={spec.name} "
            f"age={age}s job_request={event.job_request_id}",
            flush=True,
        )
        return

    tree = collect_process_tree(worker.pid, processes, spec.root)
    if dry_run:
        print(
            f"CELIKOM_RUNNER_GUARD dry_run_would_reap runner={spec.name} "
            f"worker_pid={worker.pid} tree={','.join(map(str, tree))} "
            f"age={age}s job_request={event.job_request_id}",
            flush=True,
        )
        return

    terminate_process_tree(tree, dry_run=False)
    print(
        f"CELIKOM_RUNNER_GUARD reaped_cancelled_worker runner={spec.name} "
        f"worker_pid={worker.pid} tree={','.join(map(str, tree))} "
        f"age={age}s job_request={event.job_request_id}",
        flush=True,
    )


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--dry-run", action="store_true")
    args = parser.parse_args()

    if os.geteuid() != 0 and not args.dry_run:
        print("CELIKOM_RUNNER_GUARD requires root for process cleanup", file=sys.stderr)
        return 2

    now_epoch = time.time()
    for spec in RUNNERS:
        try:
            inspect_runner(spec, now_epoch, args.dry_run)
        except Exception as exc:
            print(
                f"CELIKOM_RUNNER_GUARD inspection_error runner={spec.name} "
                f"type={type(exc).__name__}",
                flush=True,
            )
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
