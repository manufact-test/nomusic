#!/usr/bin/env python3
"""Parse synthetic-only tagged logcat, no vendor APK or identifiers."""
import re
import sys
from pathlib import Path

log = Path(sys.argv[1]).read_text(encoding="utf-8", errors="replace")
lines = [line.split("CELIKOM_RESTART_LAB:", 1)[-1].strip()
         for line in log.splitlines() if "CELIKOM_RESTART_LAB:" in line]
ready = []
for line in lines:
    match = re.search(r"MAIN_READY pid=(\d+) count=(\d+) marker=(\w+)", line)
    if match:
        ready.append(tuple(map(int, match.group(1, 2))) + (match.group(3),))
def event(prefix):
    return next((i for i, line in enumerate(lines) if prefix in line), -1)
if len(ready) < 2:
    raise SystemExit("A1_463_MAIN_RELAUNCH_NOT_OBSERVED")
old, new = ready[0], ready[-1]
if old[0] == new[0] or new[1] != old[1] + 1:
    raise SystemExit("A1_463_MAIN_PID_OR_LAUNCH_COUNT_NOT_CHANGED")
if old[2] != "preserved" or new[2] != "preserved":
    raise SystemExit("A1_463_PERSISTENT_MARKER_LOST")
order = [event(key) for key in ("START_CLICK", "HELPER_CREATED",
                                 "MAIN_KILL_REQUESTED", "MAIN_RELAUNCH_REQUESTED")]
if any(i < 0 for i in order) or order != sorted(order):
    raise SystemExit("A1_463_HELPER_LIFECYCLE_NOT_PROVEN")
if any("HELPER_ABORT" in line for line in lines):
    raise SystemExit("A1_463_HELPER_ABORTED")
m = re.search(r"HELPER_CREATED pid=(\d+) process=pro\.celikom\.restartlab:restart", log)
if not m or int(m.group(1)) in (old[0], new[0]):
    raise SystemExit("A1_463_DISTINCT_HELPER_PID_NOT_PROVEN")
print("A1_463_ANDROID12_FOREGROUND_TRAMPOLINE_PROCESS_RESTART_PASS")
