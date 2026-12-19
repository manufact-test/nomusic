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
for round in 1 2; do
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
    # Synthetic log only; report fixed enum without dumping raw logcat.
    python3 android/a1-controlled-restart-lab/ci/verify_log.py \
      "$RUNNER_TEMP/celikom-restart-lab-log.txt" "$round"
    exit 1
  fi
  sleep 3 # completed helper has exited own PID before the next tap
done
echo "A1_464_ANDROID12_MULTIDEX_OWN_HELPER_REPEATED_RESTART_PASS"
