#!/usr/bin/env bash
set -Eeuo pipefail
umask 077

[[ "$(id -u)" == 0 && $# == 0 ]] || { echo CELIKOM_WINDOWS_RUNNER_GUARD_ROOT_REQUIRED; exit 2; }
INTAKE=/root/celikom-windows-runner-guard-intake
SOURCE="$INTAKE/celikom_windows_runner_dispatch_guard.py"
TARGET=/usr/local/sbin/celikom-windows-runner-dispatch-guard.py
SERVICE=/etc/systemd/system/celikom-windows-runner-dispatch-guard.service
TIMER=/etc/systemd/system/celikom-windows-runner-dispatch-guard.timer

[[ -d "$INTAKE" && ! -L "$INTAKE" ]]
[[ -f "$SOURCE" && ! -L "$SOURCE" ]]
[[ ! -L "$TARGET" && ! -L "$SERVICE" && ! -L "$TIMER" ]]
[[ -d /srv/celikom/ci-runner/runner/_diag && ! -L /srv/celikom/ci-runner/runner/_diag ]]
[[ -d /srv/celikom/ci-runner/runner2/_diag && ! -L /srv/celikom/ci-runner/runner2/_diag ]]
[[ -d /srv/celikom/ci-runner/runner/celikom-windows-signed-spool ]]

install -d -o root -g root -m 755 /usr/local/sbin
install -o root -g root -m 755 "$SOURCE" "$TARGET"
python3 -m py_compile "$TARGET"

cat > "$SERVICE" <<'UNIT'
[Unit]
Description=CELIKOM Windows-only stale Floki runner dispatch recovery
After=docker.service
Wants=docker.service

[Service]
Type=oneshot
User=root
Group=root
UMask=0077
ExecStart=/usr/bin/python3 /usr/local/sbin/celikom-windows-runner-dispatch-guard.py --apply
UNIT

cat > "$TIMER" <<'UNIT'
[Unit]
Description=Check Floki runners for completed Windows jobs with stale dispatch state

[Timer]
OnBootSec=2min
OnUnitActiveSec=2min
AccuracySec=15s
Persistent=true
Unit=celikom-windows-runner-dispatch-guard.service

[Install]
WantedBy=timers.target
UNIT

chown root:root "$SERVICE" "$TIMER"
chmod 644 "$SERVICE" "$TIMER"
systemctl daemon-reload

before_main_pid=$(systemctl show celikom-ci-runner.service -p MainPID --value)
dry_output=$("$TARGET" --dry-run --max-event-age 86400 --runner celikom-floki-ci01)
printf '%s\n' "$dry_output"
grep -Fq 'dry_run action=restart_listener runner=celikom-floki-ci01' <<<"$dry_output" || {
  echo CELIKOM_WINDOWS_RUNNER_GUARD_CURRENT_INCIDENT_NOT_SAFELY_MATCHED
  exit 78
}

"$TARGET" --apply --max-event-age 86400 --runner celikom-floki-ci01
after_main_pid=$(systemctl show celikom-ci-runner.service -p MainPID --value)
[[ -n "$after_main_pid" && "$after_main_pid" != "$before_main_pid" ]] || { echo CELIKOM_WINDOWS_RUNNER_RESTART_NOT_CONFIRMED; exit 79; }
systemctl enable --now celikom-windows-runner-dispatch-guard.timer
systemctl is-active --quiet celikom-windows-runner-dispatch-guard.timer
systemctl show celikom-windows-runner-dispatch-guard.timer \
  -p ActiveState -p UnitFileState -p LastTriggerUSec -p NextElapseUSecRealtime
systemctl is-active --quiet celikom-ci-runner.service
systemctl show celikom-ci-runner.service -p ActiveState -p MainPID -p ExecMainStartTimestamp
rm -f -- "$INTAKE/celikom_windows_runner_dispatch_guard.py" "$INTAKE/windows-runner-guard-install.sh"
rmdir "$INTAKE"
echo CELIKOM_WINDOWS_RUNNER_DISPATCH_GUARD_INSTALLED
