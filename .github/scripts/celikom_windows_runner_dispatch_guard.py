#!/usr/bin/env python3
"""Fail-closed recovery for stale Windows-only GitHub Actions Runner dispatch state.

The shared Floki runner pool also serves Android jobs. Never kill a Worker
or restart for Android/unknown jobs. A Windows listener can recover only
when the previous Windows job is proven complete or its exact dispatch was
previously rejected before starting, the new job never started, and the
exact runner has no Worker.
"""
from __future__ import annotations

import argparse
import datetime as dt
import os
import re
import subprocess
import sys
import tempfile
import time
from dataclasses import dataclass, replace
import fcntl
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

@dataclass
class JobRequest:
    timestamp: float
    plan_id: str
    job_id: str
    orchestration: str | None = None

@dataclass(frozen=True)
class JobEvent:
    timestamp: float
    name: str
    result: str | None = None

@dataclass(frozen=True)
class DispatchEvent:
    timestamp: float
    old_job_id: str
    new_job_id: str | None
    old_orchestration: str | None
    new_orchestration: str | None
    old_job_name: str | None
    new_job_name: str | None
    old_started: bool
    old_completed: bool
    new_started: bool
    newer_job_request_after_event: bool
    old_dispatch_rejected: bool = False

@dataclass(frozen=True)
class ProcessInfo:
    pid: int
    ppid: int
    elapsed_seconds: int
    comm: str

    def started_at(self, now_epoch: float) -> float:
        return now_epoch - self.elapsed_seconds


JOB_REQUEST_RE = re.compile(
    r"\[(?P<ts>\d{4}-\d\d-\d\d \d\d:\d\d:\d\d)Z INFO JobDispatcher\] "
    r"Job request \d+ for plan (?P<plan>[0-9a-fA-F-]+) "
    r"job (?P<job>[0-9a-fA-F-]+) received\."
)
ORCHESTRATION_RE = re.compile(
    r"\[(?P<ts>\d{4}-\d\d-\d\d \d\d:\d\d:\d\d)Z INFO JobDispatcher\] "
    r"Pull OrchestrationId (?P<orchestration>\S+) from JWT claims"
)
CANCEL_RE = re.compile(
    r"\[(?P<ts>\d{4}-\d\d-\d\d \d\d:\d\d:\d\d)Z ERR\s+JobDispatcher\] "
    r"We are not yet checking the state of jobrequest "
    r"(?P<old_job>[0-9a-fA-F-]+) status\. Cancel running worker right away\."
)
RUNNING_RE = re.compile(
    r"\[(?P<ts>\d{4}-\d\d-\d\d \d\d:\d\d:\d\d)Z INFO Terminal\] "
    r"WRITE LINE: .*: Running job: (?P<name>.+)$"
)
COMPLETED_RE = re.compile(
    r"\[(?P<ts>\d{4}-\d\d-\d\d \d\d:\d\d:\d\d)Z INFO Terminal\] "
    r"WRITE LINE: .*: Job (?P<name>.+) completed with result: "
    r"(?P<result>Succeeded|Failed|Canceled)$"
)

WINDOWS_ORCHESTRATION_MARKERS = (
    "celikom-win-crossbuild-floki",
    "publish_floki.stage",
    "windows-stable-floki-private-stage",
    "windows-stable-signed-release",
    "windows-w98-integration-ci",
    "portable-build-ci",
)


def parse_log_time(value: str) -> float:
    return dt.datetime.strptime(value, "%Y-%m-%d %H:%M:%S").replace(
        tzinfo=dt.timezone.utc
    ).timestamp()


def orchestration_job_name(value: str | None) -> str | None:
    if not value:
        return None
    parts = value.split(".")
    parts = parts[1:] if len(parts) > 1 else parts
    while parts and parts[-1] in {"__default", "__run"}:
        parts.pop()
    return parts[-1] if parts else None


def is_windows_orchestration(value: str | None) -> bool:
    if not value:
        return False
    lowered = value.lower()
    # Never infer Windows from an Android workflow containing a shared helper name.
    if "android" in lowered or "celikom-a1-" in lowered:
        return False
    return any(marker in lowered for marker in WINDOWS_ORCHESTRATION_MARKERS)


def parse_dispatch_events(lines: Iterable[str]) -> list[DispatchEvent]:
    requests_by_id: dict[str, JobRequest] = {}
    pending_by_plan: dict[str, JobRequest] = {}
    latest_request: JobRequest | None = None
    running: list[JobEvent] = []
    completed: list[JobEvent] = []
    events: list[DispatchEvent] = []
    event_line_indices: list[int] = []
    request_positions: list[tuple[int, float, str]] = []

    for line_index, line in enumerate(lines):
        match = JOB_REQUEST_RE.search(line)
        if match:
            request = JobRequest(
                timestamp=parse_log_time(match.group("ts")),
                plan_id=match.group("plan"),
                job_id=match.group("job"),
            )
            requests_by_id[request.job_id] = request
            pending_by_plan[request.plan_id] = request
            latest_request = request
            request_positions.append((line_index, request.timestamp, request.job_id))
            continue

        match = ORCHESTRATION_RE.search(line)
        if match:
            orchestration = match.group("orchestration")
            plan_id = orchestration.split(".", 1)[0]
            request = pending_by_plan.get(plan_id)
            if request and abs(parse_log_time(match.group("ts")) - request.timestamp) <= 30:
                request.orchestration = orchestration
                requests_by_id[request.job_id] = request
                if latest_request and latest_request.job_id == request.job_id:
                    latest_request = request
            continue

        match = RUNNING_RE.search(line)
        if match:
            running.append(JobEvent(parse_log_time(match.group("ts")), match.group("name")))
            continue

        match = COMPLETED_RE.search(line)
        if match:
            completed.append(
                JobEvent(
                    parse_log_time(match.group("ts")),
                    match.group("name"),
                    match.group("result"),
                )
            )
            continue

        match = CANCEL_RE.search(line)
        if not match:
            continue

        cancel_time = parse_log_time(match.group("ts"))
        old_job_id = match.group("old_job")
        old_request = requests_by_id.get(old_job_id)
        new_request = latest_request
        if new_request and not (0 <= cancel_time - new_request.timestamp <= 30):
            new_request = None

        old_orchestration = old_request.orchestration if old_request else None
        new_orchestration = new_request.orchestration if new_request else None
        old_name = orchestration_job_name(old_orchestration)
        new_name = orchestration_job_name(new_orchestration)

        event_line_indices.append(line_index)
        events.append(
            DispatchEvent(
                timestamp=cancel_time,
                old_job_id=old_job_id,
                new_job_id=new_request.job_id if new_request else None,
                old_orchestration=old_orchestration,
                new_orchestration=new_orchestration,
                old_job_name=old_name,
                new_job_name=new_name,
                old_started=False,
                old_completed=False,
                new_started=False,
                newer_job_request_after_event=False,
            )
        )

    resolved: list[DispatchEvent] = []
    for event, event_line_index in zip(events, event_line_indices):
        old_request = requests_by_id.get(event.old_job_id)
        new_request = requests_by_id.get(event.new_job_id or "")
        old_started = bool(
            old_request
            and event.old_job_name
            and any(
                item.name == event.old_job_name
                and old_request.timestamp <= item.timestamp < event.timestamp
                for item in running
            )
        )
        old_completed = bool(
            old_request
            and event.old_job_name
            and any(
                item.name == event.old_job_name
                and old_request.timestamp <= item.timestamp < event.timestamp
                for item in completed
            )
        )
        new_started = bool(
            new_request
            and event.new_job_name
            and any(
                item.name == event.new_job_name
                and new_request.timestamp <= item.timestamp
                for item in running
            )
        )
        resolved.append(
            replace(
                event,
                old_started=old_started,
                old_completed=old_completed,
                new_started=new_started,
                # The exact prior job was itself rejected by the dispatcher
                # before its worker started. A second rejection is not proof
                # that a worker exists; require the full prior request/event.
                old_dispatch_rejected=bool(old_request and not old_started and not old_completed and any(
                    earlier.new_job_id == event.old_job_id
                    and earlier.timestamp < event.timestamp
                    and earlier.timestamp >= old_request.timestamp
                    and earlier.new_orchestration == event.old_orchestration
                    and earlier.old_job_id != earlier.new_job_id
                    for earlier in events
                )),
                newer_job_request_after_event=any(
                    (request_line_index > event_line_index or request_timestamp >= event.timestamp)
                    and request_job_id != event.new_job_id
                    for request_line_index, request_timestamp, request_job_id in request_positions
                ),
            )
        )
    return resolved


def latest_runner_event(runner_root: Path) -> DispatchEvent | None:
    diag = runner_root / "_diag"
    if not diag.is_dir() or diag.is_symlink():
        return None

    files = sorted(
        (path for path in diag.glob("Runner_*.log") if path.is_file() and not path.is_symlink()),
        key=lambda path: path.stat().st_mtime,
    )
    lines: list[str] = []
    for path in files:
        try:
            lines.extend(path.read_text(encoding="utf-8", errors="replace").splitlines()[-200000:])
        except OSError:
            continue

    events = parse_dispatch_events(lines)
    return max(enumerate(events), key=lambda item: (item[1].timestamp, item[0]))[1] if events else None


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


def recovery_decision(
    event: DispatchEvent,
    now_epoch: float,
    max_event_age: int,
    service_active: bool,
    listener_started_at: float,
    worker_count: int,
    already_handled: bool,
) -> str:
    age = now_epoch - event.timestamp
    if age < 60:
        return "event_too_recent"
    if age > max_event_age:
        return "event_expired"
    if event.newer_job_request_after_event:
        return "newer_job_request_seen"
    if not is_windows_orchestration(event.old_orchestration):
        return "previous_job_not_windows"
    if not is_windows_orchestration(event.new_orchestration):
        return "new_job_not_windows"
    # Only two proven Windows situations are recoverable: a completed
    # previous worker, or a previous exact request that was rejected before
    # ever starting. Missing log history alone is not enough.
    if not event.old_dispatch_rejected:
        if not event.old_started:
            return "previous_job_not_confirmed_started"
        if not event.old_completed:
            return "previous_job_not_confirmed_complete"
    if event.new_started:
        return "new_job_already_started"
    if listener_started_at >= event.timestamp:
        return "listener_already_restarted"
    if worker_count:
        return "worker_present"
    if not service_active:
        return "runner_service_not_active"
    if already_handled:
        return "event_already_handled"
    return "restart_listener"


def service_is_active(unit: str) -> bool:
    result = subprocess.run(
        ["systemctl", "is-active", "--quiet", unit],
        check=False,
        stdout=subprocess.DEVNULL,
        stderr=subprocess.DEVNULL,
    )
    return result.returncode == 0


def handled_state_path(runner_name: str) -> Path:
    return Path("/var/lib/celikom-windows-runner-dispatch-guard") / f"{runner_name}.last"


def event_fingerprint(runner_name: str, event: DispatchEvent) -> str:
    return "|".join(
        (
            runner_name,
            str(int(event.timestamp)),
            event.old_job_id,
            event.new_job_id or "unknown",
        )
    )


def write_handled_state(path: Path, fingerprint: str) -> None:
    if path.parent.exists() and path.parent.is_symlink():
        raise RuntimeError("state_directory_symlink")
    if path.exists() and path.is_symlink():
        raise RuntimeError("state_file_symlink")
    previous_umask = os.umask(0o077)
    temporary: Path | None = None
    try:
        path.parent.mkdir(mode=0o700, parents=True, exist_ok=True)
        parent_stat = path.parent.stat(follow_symlinks=False)
        if parent_stat.st_uid != os.geteuid() or (parent_stat.st_mode & 0o777) != 0o700:
            raise RuntimeError("state_directory_owner_or_mode")
        with tempfile.NamedTemporaryFile(
            mode="w",
            encoding="utf-8",
            dir=path.parent,
            prefix=f".{path.name}.",
            suffix=".tmp",
            delete=False,
        ) as handle:
            temporary = Path(handle.name)
            handle.write(fingerprint + "\n")
            handle.flush()
            os.fsync(handle.fileno())
        os.replace(temporary, path)
        temporary = None
    finally:
        if temporary is not None:
            try:
                temporary.unlink()
            except FileNotFoundError:
                pass
        os.umask(previous_umask)


def inspect_runner(spec: RunnerSpec, now_epoch: float, max_event_age: int, dry_run: bool) -> None:
    if not spec.root.is_dir() or spec.root.is_symlink():
        print(f"CELIKOM_WINDOWS_RUNNER_GUARD runner={spec.name} action=skip reason=runner_root_missing", flush=True)
        return

    event = latest_runner_event(spec.root)
    if event is None:
        print(f"CELIKOM_WINDOWS_RUNNER_GUARD runner={spec.name} action=skip reason=no_dispatch_cancel_event", flush=True)
        return

    state_path = handled_state_path(spec.name)
    fingerprint = event_fingerprint(spec.name, event)
    if (state_path.parent.exists() and state_path.parent.is_symlink()) or state_path.is_symlink():
        print(
            f"CELIKOM_WINDOWS_RUNNER_GUARD runner={spec.name} action=skip reason=state_path_symlink",
            flush=True,
        )
        return
    already_handled = False
    try:
        if not already_handled:
            already_handled = state_path.read_text(encoding="utf-8").strip() == fingerprint
    except FileNotFoundError:
        pass
    except OSError:
        already_handled = True

    processes = read_process_table()
    listeners = [
        process for process in processes
        if process.comm == "Runner.Listener" and process_matches_runner(process.pid, spec.root)
    ]
    if len(listeners) != 1:
        print(
            f"CELIKOM_WINDOWS_RUNNER_GUARD runner={spec.name} action=skip "
            f"reason=listener_count_not_one count={len(listeners)}",
            flush=True,
        )
        return

    listener = listeners[0]
    workers = [
        process for process in processes
        if process.comm == "Runner.Worker" and process_matches_runner(process.pid, spec.root)
    ]

    decision = recovery_decision(
        event=event,
        now_epoch=now_epoch,
        max_event_age=max_event_age,
        service_active=service_is_active(spec.unit),
        listener_started_at=listener.started_at(now_epoch),
        worker_count=len(workers),
        already_handled=already_handled,
    )

    old_label = next((marker for marker in WINDOWS_ORCHESTRATION_MARKERS if marker in (event.old_orchestration or "")), "unknown")
    new_label = next((marker for marker in WINDOWS_ORCHESTRATION_MARKERS if marker in (event.new_orchestration or "")), "unknown")
    if decision != "restart_listener":
        print(
            f"CELIKOM_WINDOWS_RUNNER_GUARD runner={spec.name} action=skip reason={decision} "
            f"old={old_label} new={new_label} age={int(now_epoch-event.timestamp)}s workers={len(workers)}",
            flush=True,
        )
        return

    if dry_run:
        print(
            f"CELIKOM_WINDOWS_RUNNER_GUARD dry_run action=restart_listener runner={spec.name} "
            f"old={old_label} new={new_label} age={int(now_epoch-event.timestamp)}s",
            flush=True,
        )
        return

    # Recheck after a short quiet window so a newly assigned Android job is not interrupted.
    time.sleep(5)
    confirmed_event = latest_runner_event(spec.root)
    if confirmed_event is None or event_fingerprint(spec.name, confirmed_event) != fingerprint:
        print(
            f"CELIKOM_WINDOWS_RUNNER_GUARD runner={spec.name} action=skip reason=dispatch_changed_during_quiet_window",
            flush=True,
        )
        return
    confirmed_processes = read_process_table()
    confirmed_listeners = [
        process for process in confirmed_processes
        if process.comm == "Runner.Listener" and process_matches_runner(process.pid, spec.root)
    ]
    if len(confirmed_listeners) != 1:
        print(
            f"CELIKOM_WINDOWS_RUNNER_GUARD runner={spec.name} action=skip reason=listener_changed_during_quiet_window",
            flush=True,
        )
        return
    confirmed_workers = [
        process for process in confirmed_processes
        if process.comm == "Runner.Worker" and process_matches_runner(process.pid, spec.root)
    ]
    confirmed_decision = recovery_decision(
        event=confirmed_event,
        now_epoch=time.time(),
        max_event_age=max_event_age,
        service_active=service_is_active(spec.unit),
        listener_started_at=confirmed_listeners[0].started_at(time.time()),
        worker_count=len(confirmed_workers),
        already_handled=already_handled,
    )
    if confirmed_decision != "restart_listener":
        print(
            f"CELIKOM_WINDOWS_RUNNER_GUARD runner={spec.name} action=skip "
            f"reason={confirmed_decision} workers={len(confirmed_workers)}",
            flush=True,
        )
        return

    if os.geteuid() != 0:
        print("CELIKOM_WINDOWS_RUNNER_GUARD apply_requires_root", file=sys.stderr, flush=True)
        return

    result = subprocess.run(
        ["systemctl", "restart", spec.unit],
        check=False,
        capture_output=True,
        text=True,
        timeout=60,
    )
    if result.returncode != 0:
        print(
            f"CELIKOM_WINDOWS_RUNNER_GUARD runner={spec.name} action=restart_failed "
            f"exit={result.returncode}",
            flush=True,
        )
        return

    write_handled_state(state_path, fingerprint)
    time.sleep(3)
    print(
        f"CELIKOM_WINDOWS_RUNNER_GUARD runner={spec.name} action=restarted_listener "
        f"service_active={str(service_is_active(spec.unit)).lower()} old={old_label} new={new_label}",
        flush=True,
    )


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--apply", action="store_true", help="perform the narrowly gated runner restart")
    parser.add_argument("--max-event-age", type=int, default=900)
    parser.add_argument("--runner", action="append", choices=[spec.name for spec in RUNNERS])
    args = parser.parse_args()
    if args.max_event_age < 60:
        parser.error("--max-event-age must be at least 60 seconds")

    # Manual recovery and the timer must never restart the same listener twice.
    lock = None
    if args.apply:
        lock = os.open("/run/lock/celikom-windows-runner-dispatch-guard.lock",
                       os.O_RDWR | os.O_CREAT | os.O_NOFOLLOW, 0o600)
        try:
            fcntl.flock(lock, fcntl.LOCK_EX | fcntl.LOCK_NB)
        except BlockingIOError:
            os.close(lock)
            print("CELIKOM_WINDOWS_RUNNER_GUARD apply_already_running", flush=True)
            return 0
    now_epoch = time.time()
    selected_runners = [spec for spec in RUNNERS if not args.runner or spec.name in args.runner]
    for spec in selected_runners:
        try:
            inspect_runner(spec, now_epoch, args.max_event_age, dry_run=not args.apply)
        except Exception as exc:
            print(
                f"CELIKOM_WINDOWS_RUNNER_GUARD runner={spec.name} "
                f"action=skip reason=inspection_error type={type(exc).__name__}",
                flush=True,
            )
    if lock is not None:
        os.close(lock)
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
