#!/usr/bin/env python3
"""A1-464: synthetic Android12 repeated own-process relaunch proof."""
import re
import sys
from pathlib import Path

wanted=int(sys.argv[2]) if len(sys.argv)>2 else 1
if wanted not in (1,2,3):
    raise SystemExit("A1_464_UNSUPPORTED_RESTART_COUNT")
log=Path(sys.argv[1]).read_text(encoding="utf-8",errors="replace")
lines=[line.split("CELIKOM_RESTART_LAB:",1)[-1].strip()
       for line in log.splitlines() if "CELIKOM_RESTART_LAB:" in line]
readys=[]
for i,line in enumerate(lines):
    m=re.search(r"MAIN_READY pid=(\d+) count=(\d+) marker=(\w+)",line)
    if m:
        readys.append((i,int(m.group(1)),int(m.group(2)),m.group(3)))
if len(readys)<wanted+1:
    raise SystemExit("A1_464_MAIN_RELAUNCH_COUNT_NOT_OBSERVED")
readys=readys[:wanted+1]
if any(a[1]==b[1] or b[2]!=a[2]+1 for a,b in zip(readys,readys[1:])):
    raise SystemExit("A1_464_MAIN_PID_OR_LAUNCH_SEQUENCE_NOT_CHANGED")
if any(r[3]!="preserved" for r in readys):
    raise SystemExit("A1_464_PERSISTED_MARKER_LOST")
if any("HELPER_ABORT" in line for line in lines):
    raise SystemExit("A1_464_HELPER_ABORTED")
events=("START_CLICK","HELPER_CREATED","MAIN_KILL_REQUESTED",
        "MAIN_RELAUNCH_REQUESTED")
helpers=[]
for round_no in range(wanted):
    begin=readys[round_no][0]
    end=readys[round_no+1][0]
    indexes=[next((i for i in range(begin+1,end) if event in lines[i]),-1)
             for event in events]
    if any(n<0 for n in indexes) or indexes!=sorted(indexes):
        raise SystemExit("A1_464_HELPER_ORDER_NOT_PROVEN")
    line=lines[indexes[1]]
    m=re.search(r"HELPER_CREATED pid=(\d+) process=pro\.celikom\.restartlab:restart",line)
    if not m:
        raise SystemExit("A1_464_HELPER_SEPARATE_PROCESS_NOT_PROVEN")
    pid=int(m.group(1))
    if pid in [r[1] for r in readys]:
        raise SystemExit("A1_464_MAIN_PID_REUSED_AS_HELPER")
    helpers.append(pid)
if len(set(helpers))!=len(helpers):
    raise SystemExit("A1_464_HELPER_PROCESS_NOT_FRESH_ON_REPEAT")
print("A1_464_ANDROID12_MULTIDEX_OWN_HELPER_REPEATED_RESTART_PASS")
