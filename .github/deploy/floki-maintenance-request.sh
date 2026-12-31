#!/bin/bash
set -Eeuo pipefail
umask 077
export PATH=/usr/local/bin:/usr/sbin:/usr/bin:/sbin:/bin
[[ "$(id -u)" == 0 ]]
echo FLOKI_A1_616_API_PROCESS_MAP_START
systemctl list-units --type=service --all --no-legend | grep -Ei 'celikom|api|php' | awk '{print $1, $3, $4}' | head -n 60
echo API_8081_LISTENER
ss -ltnp 'sport = :8081' || true
pid="$(ss -ltnp 'sport = :8081' | sed -n 's/.*pid=\([0-9][0-9]*\).*/\1/p' | head -n 1)"
if [[ -n "$pid" ]]; then
  ps -p "$pid" -o pid=,comm=,args=
  printf 'PROCESS_CWD='
  readlink -f "/proc/$pid/cwd" || true
  printf 'PROCESS_EXE='
  readlink -f "/proc/$pid/exe" || true
  systemctl status --no-pager --full "$(systemctl list-units --type=service --all --no-legend | awk -v p="$pid" '$0 ~ p {print $1; exit}')" 2>/dev/null | sed -n '1,18p' || true
fi
echo API_8081_SERVICE_PROPERTIES
for unit in celikom-api.service celikom-api-server.service; do
  if systemctl cat "$unit" >/dev/null 2>&1; then
    systemctl show "$unit" -p FragmentPath -p ExecStart -p WorkingDirectory -p User -p Group -p MainPID -p ActiveState -p SubState
  fi
done
echo FLOKI_A1_616_API_PROCESS_MAP_COMPLETE
