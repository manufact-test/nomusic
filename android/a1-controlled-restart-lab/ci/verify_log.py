#!/usr/bin/env python3
"""A1-464: proof of N distinct explicit Start -> own helper -> new MAIN PID cycles.

Use event boundaries, NOT position of MAIN_READY: Android may create MainActivity
multiple times before the first user click (launcher + explicit am start).
"""
import re
import sys
from pathlib import Path

wanted = int(sys.argv[2]) if len(sys.argv) > 2 else 1
if wanted not in (1, 2, 3):
    raise SystemExit('A1_464_UNSUPPORTED_RESTART_COUNT')
log = Path(sys.argv[1]).read_text(encoding='utf-8', errors='replace')
lines = [line.split('CELIKOM_RESTART_LAB:', 1)[-1].strip()
         for line in log.splitlines() if 'CELIKOM_RESTART_LAB:' in line]
if any('HELPER_ABORT' in line for line in lines):
    raise SystemExit('A1_464_HELPER_ABORTED')
readys = []
for i, line in enumerate(lines):
    m = re.search(r'MAIN_READY pid=(\d+) count=(\d+) marker=(\w+)', line)
    if m:
        readys.append((i, int(m.group(1)), int(m.group(2)), m.group(3)))

def find_after(event, at):
    return next((i for i in range(at + 1, len(lines)) if event in lines[i]), -1)

cursor = -1
helpers = []
for n in range(wanted):
    start = find_after('START_CLICK', cursor)
    old = next((r for r in reversed(readys) if r[0] < start), None)
    if start < 0 or old is None:
        raise SystemExit('A1_464_NO_FOREGROUND_ORIGINAL_MAIN')
    helper = find_after('HELPER_CREATED', start)
    kill = find_after('MAIN_KILL_REQUESTED', helper)
    relaunch = find_after('MAIN_RELAUNCH_REQUESTED', kill)
    new = next((r for r in readys if r[0] > relaunch), None)
    if min(helper, kill, relaunch) < 0 or new is None or not (
            old[0] < start < helper < kill < relaunch < new[0]):
        raise SystemExit('A1_464_EXPLICIT_HELPER_EVENT_ORDER_NOT_PROVEN')
    helper_match = re.search(
        r'HELPER_CREATED pid=(\d+) process=pro\.celikom\.restartlab:restart',
        lines[helper])
    kill_match = re.search(r'MAIN_KILL_REQUESTED source=(\d+) helper=(\d+)',
                           lines[kill])
    if not helper_match or not kill_match:
        raise SystemExit('A1_464_HELPER_PROCESS_IDENTITY_NOT_PROVEN')
    helper_pid = int(helper_match.group(1))
    if int(kill_match.group(1)) != old[1] or int(kill_match.group(2)) != helper_pid:
        raise SystemExit('A1_464_MAIN_PID_KILL_TARGET_MISMATCH')
    if old[1] == new[1] or new[2] != old[2] + 1:
        raise SystemExit('A1_464_MAIN_PID_OR_LAUNCH_SEQUENCE_NOT_CHANGED')
    if old[3] != 'preserved' or new[3] != 'preserved':
        raise SystemExit('A1_464_PERSISTED_MARKER_LOST')
    if helper_pid in (old[1], new[1]) or helper_pid in helpers:
        raise SystemExit('A1_464_HELPER_PID_NOT_FRESH')
    helpers.append(helper_pid)
    cursor = new[0]
print('A1_464_ANDROID12_MULTIDEX_OWN_HELPER_REPEATED_RESTART_PASS')
