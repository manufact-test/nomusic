#!/usr/bin/env bash
set -euo pipefail
apk="android/a1-controlled-restart-lab/app/build/outputs/apk/debug/app-debug.apk"
test -s "$apk"
adb install -r "$apk" >/dev/null
adb logcat -c
adb shell am start -n pro.celikom.restartlab/.MainActivity >/dev/null
sleep 3
# The app's sole full-screen button covers the entire Activity content.
adb shell input tap 350 700
for i in $(seq 1 50); do
  adb logcat -d -s CELIKOM_RESTART_LAB:I '*:S' > "$RUNNER_TEMP/celikom-restart-lab-log.txt"
  if python3 android/a1-controlled-restart-lab/ci/verify_log.py "$RUNNER_TEMP/celikom-restart-lab-log.txt" >/dev/null; then
    echo "A1_463_ANDROID12_FOREGROUND_TRAMPOLINE_PROCESS_RESTART_PASS"
    exit 0
  fi
  sleep 1
done
# No private data: synthetic events only; deliberately no log dump to public CI.
python3 android/a1-controlled-restart-lab/ci/verify_log.py "$RUNNER_TEMP/celikom-restart-lab-log.txt"
echo "A1_463_ANDROID12_FOREGROUND_TRAMPOLINE_PROCESS_RESTART_FAIL" >&2
exit 1
