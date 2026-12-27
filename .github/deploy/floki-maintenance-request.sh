#!/bin/bash
set -Eeuo pipefail
umask 077
[[ "$(id -u)" == 0 ]]
echo W229_RUNNER_READONLY_BEGIN
for unit in celikom-ci-runner.service celikom-ci-runner2.service celikom-windows-runner-dispatch-guard.service celikom-windows-runner-dispatch-guard.timer; do
  echo "W229_UNIT $unit"
  systemctl show "$unit" -p LoadState -p ActiveState -p SubState -p MainPID -p ExecMainStatus -p NRestarts --no-pager || true
done
ps -eo pid,ppid,etimes,comm | awk 'NR==1 || $4 ~ /^(Runner.Listener|Runner.Worker|runsvc.sh)$/'
if [[ -f /usr/local/sbin/celikom-windows-runner-dispatch-guard.py && ! -L /usr/local/sbin/celikom-windows-runner-dispatch-guard.py ]]; then
  python3 /usr/local/sbin/celikom-windows-runner-dispatch-guard.py
fi
echo W229_RUNNER_READONLY_END
