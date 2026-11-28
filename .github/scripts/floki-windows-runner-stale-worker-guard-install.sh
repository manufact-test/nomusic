#!/usr/bin/env bash
set -Eeuo pipefail
umask 077

[[ "$(id -u)" == 0 ]] || { echo CELIKOM_RUNNER_GUARD_ROOT_REQUIRED; exit 2; }
INTAKE=/root/celikom-windows-runner-guard-intake
SOURCE="$INTAKE/floki_windows_runner_stale_worker_guard.py"
TARGET=/usr/local/sbin/celikom-windows-runner-stale-worker-guard.py
SERVICE=/etc/systemd/system/celikom-windows-runner-stale-worker-guard.service
TIMER=/etc/systemd/system/celikom-windows-runner-stale-worker-guard.timer

[[ -d "$INTAKE" && ! -L "$INTAKE" ]]
[[ -f "$SOURCE" && ! -L "$SOURCE" ]]
[[ ! -L "$SERVICE" && ! -L "$TIMER" ]]
[[ -d /srv/celikom/ci-runner/runner && -d /srv/celikom/ci-runner/runner2 ]]
[[ -d /srv/celikom/ci-runner/runner/celikom-windows-signed-spool ]]

install -d -o root -g root -m 755 /usr/local/sbin
install -o root -g root -m 755 "$SOURCE" "$TARGET"
python3 -m py_compile "$TARGET"

cat > "$SERVICE" <<'UNIT'
[Unit]
Description=CELIKOM Floki Windows stable stage stale-worker recovery guard
After=docker.service
Wants=docker.service

[Service]
Type=oneshot
User=root
Group=root
UMask=0077
ExecStart=/usr/bin/python3 /usr/local/sbin/celikom-windows-runner-stale-worker-guard.py
UNIT

cat > "$TIMER" <<'UNIT'
[Unit]
Description=Check Floki runners for cancelled Windows stable stage workers

[Timer]
OnBootSec=2min
OnUnitActiveSec=2min
AccuracySec=15s
Persistent=true
Unit=celikom-windows-runner-stale-worker-guard.service

[Install]
WantedBy=timers.target
UNIT

chown root:root "$SERVICE" "$TIMER"
chmod 644 "$SERVICE" "$TIMER"
systemctl daemon-reload
"$TARGET" --dry-run
systemctl enable --now celikom-windows-runner-stale-worker-guard.timer
systemctl is-active --quiet celikom-windows-runner-stale-worker-guard.timer
systemctl show celikom-windows-runner-stale-worker-guard.timer \
  -p ActiveState -p UnitFileState -p LastTriggerUSec -p NextElapseUSecRealtime
rm -rf -- "$INTAKE"
echo CELIKOM_WINDOWS_RUNNER_STALE_WORKER_GUARD_INSTALLED
