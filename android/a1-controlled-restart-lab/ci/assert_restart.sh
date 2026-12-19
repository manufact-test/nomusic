#!/usr/bin/env bash
set -euo pipefail
apk="android/a1-controlled-restart-lab/app/build/outputs/apk/debug/app-debug.apk"
test -s "$apk"
adb install -r "$apk" >/dev/null
adb logcat -c
adb shell am start -n pro.celikom.restartlab/.MainActivity >/dev/null
sleep 3
# Sole full-screen Start control. Repeat twice to prove helper-process
# re-creation, never trust an APK which only survives the FIRST Start.
for round in 1 2 3; do
  adb shell input tap 350 700
  passed=0
  for i in $(seq 1 45); do
    adb logcat -d -s CELIKOM_RESTART_LAB:I '*:S' > "$RUNNER_TEMP/celikom-restart-lab-log.txt"
    if python3 android/a1-controlled-restart-lab/ci/verify_log.py \
         "$RUNNER_TEMP/celikom-restart-lab-log.txt" "$round" >/dev/null; then
      passed=1
      break
    fi
    sleep 1
  done
  if [ "$passed" -ne 1 ]; then
    # Synthetic-only bounded event summary; no vendor or owner data.
    python3 - "$RUNNER_TEMP/celikom-restart-lab-log.txt" <<'PY'
from pathlib import Path
import sys
lines=Path(sys.argv[1]).read_text(errors="replace").splitlines()
allowed=("MAIN_READY","START_CLICK","HELPER_CREATED","MAIN_KILL_REQUESTED",
         "MAIN_RELAUNCH_REQUESTED","HELPER_ABORT")
filtered=[line.split("CELIKOM_RESTART_LAB:",1)[1].strip()
    for line in lines if "CELIKOM_RESTART_LAB:" in line
    and any(event in line for event in allowed)]
for i,row in enumerate(filtered[:20]):
    print(f"A1_464_SYNTHETIC_LIFECYCLE_EVENT_{i} {row[:170]}")
print("A1_464_SYNTHETIC_LIFECYCLE_EVENT_COUNT",len(filtered))
PY
    # Synthetic log only; report fixed enum without dumping raw logcat.
    python3 android/a1-controlled-restart-lab/ci/verify_log.py \
      "$RUNNER_TEMP/celikom-restart-lab-log.txt" "$round"
    exit 1
  fi
  sleep 3 # completed helper has exited own PID before the next tap
done
echo "A1_464_ANDROID12_MULTIDEX_OWN_HELPER_REPEATED_RESTART_PASS"
