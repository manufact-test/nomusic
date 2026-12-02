#!/bin/bash
set -Eeuo pipefail
# One-time completion of the verified Windows runner recovery. Do not restart
# services directly: the installed guard rechecks exact jobs and live workers.
export PATH=/usr/sbin:/usr/bin:/sbin:/bin
guard=/usr/local/sbin/celikom-windows-runner-dispatch-guard.py
[[ $(id -u) == 0 && -f "$guard" && ! -L "$guard" && $(stat -c '%u:%a:%h' "$guard") == 0:600:1 ]]
python3 - "$guard" <<'PY'
import hashlib,sys
from pathlib import Path
data=Path(sys.argv[1]).read_bytes()
assert hashlib.sha1(b"blob "+str(len(data)).encode()+b"\x00"+data).hexdigest()=="2b16c947c654f497fa616594ff04fb48412de974"
PY
before=$(systemctl show celikom-ci-runner.service -p MainPID --value)
echo WINDOWS_FLOKI_RECOVERY_BEFORE_PID="$before"
python3 "$guard" --max-event-age 7200 --runner celikom-floki-ci01
# Guard timer may own the lock for a short observation. Retry only the
# non-blocking lock collision, never repeat a recovery decision.
result=
for attempt in $(seq 1 30); do
  result=$(python3 "$guard" --apply --max-event-age 7200 --runner celikom-floki-ci01)
  printf '%s\n' "$result"
  if ! grep -Fxq 'CELIKOM_WINDOWS_RUNNER_GUARD apply_already_running' <<<"$result"; then break; fi
  sleep 2
done
if grep -Fxq 'CELIKOM_WINDOWS_RUNNER_GUARD apply_already_running' <<<"$result"; then
  echo WINDOWS_FLOKI_RECOVERY_LOCK_BUSY
  exit 75
fi
after=$(systemctl show celikom-ci-runner.service -p MainPID --value)
echo WINDOWS_FLOKI_RECOVERY_AFTER_PID="$after"
systemctl is-active --quiet celikom-ci-runner.service
systemctl is-active --quiet celikom-ci-runner2.service
systemctl is-active --quiet celikom-windows-runner-dispatch-guard.timer
systemctl show celikom-windows-runner-dispatch-guard.timer -p ActiveState -p LastTriggerUSec -p NextElapseUSecMonotonic
journalctl -u celikom-windows-runner-dispatch-guard.service --since '15 minutes ago' --no-pager -o cat | grep -E '^CELIKOM_WINDOWS_RUNNER_GUARD (runner=celikom-floki-ci0[12] |dry_run )' | tail -n 40 || true
if [[ "$before" != "$after" && "$after" != 0 ]]; then
  echo WINDOWS_FLOKI_LISTENER_RESTART_CONFIRMED
else
  echo WINDOWS_FLOKI_NO_NEW_RESTART_VERIFY_GUARD_DECISION
fi
