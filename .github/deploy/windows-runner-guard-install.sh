#!/usr/bin/env bash
# W219: recover only a verified partial target and use the Guard CLI's default dry-run mode.
set -Eeuo pipefail
umask 077

[[ "$(id -u)" == 0 && $# == 0 ]] || { echo CELIKOM_WINDOWS_RUNNER_GUARD_ROOT_REQUIRED; exit 2; }
INTAKE=/root/celikom-windows-runner-guard-intake
SOURCE="$INTAKE/celikom_windows_runner_dispatch_guard.py"
TARGET=/usr/local/sbin/celikom-windows-runner-dispatch-guard.py
SERVICE=/etc/systemd/system/celikom-windows-runner-dispatch-guard.service
TIMER=/etc/systemd/system/celikom-windows-runner-dispatch-guard.timer

[[ -d "$INTAKE" && ! -L "$INTAKE" ]]
[[ "$(stat -c '%u:%g:%a' "$INTAKE")" == "0:0:700" ]]
[[ -f "$SOURCE" && ! -L "$SOURCE" ]]
[[ "$(stat -c '%u:%g:%a:%h' "$SOURCE")" == "0:0:600:1" ]]
[[ ! -L "$TARGET" && ! -L "$SERVICE" && ! -L "$TIMER" ]]
[[ -d /srv/celikom/ci-runner/runner/_diag && ! -L /srv/celikom/ci-runner/runner/_diag ]]
[[ -d /srv/celikom/ci-runner/runner2/_diag && ! -L /srv/celikom/ci-runner/runner2/_diag ]]
[[ -d /srv/celikom/ci-runner/runner/celikom-windows-signed-spool ]]

[[ -d /usr/local/sbin && ! -L /usr/local/sbin ]]
[[ ! -e "$SERVICE" && ! -L "$SERVICE" ]]
[[ ! -e "$TIMER" && ! -L "$TIMER" ]]
source_sha=$(sha256sum "$SOURCE" | cut -d' ' -f1)
if [[ -e "$TARGET" || -L "$TARGET" ]]; then
  [[ -f "$TARGET" && ! -L "$TARGET" ]] || { echo CELIKOM_WINDOWS_RUNNER_GUARD_EXISTING_TARGET_NOT_REGULAR; exit 78; }
  [[ "$(stat -c '%u:%g:%a:%h' "$TARGET")" == "0:0:600:1" ]] || { echo CELIKOM_WINDOWS_RUNNER_GUARD_EXISTING_TARGET_MODE_MISMATCH; exit 78; }
  target_sha=$(sha256sum "$TARGET" | cut -d' ' -f1)
  [[ "$target_sha" == "$source_sha" ]] || { echo CELIKOM_WINDOWS_RUNNER_GUARD_EXISTING_TARGET_HASH_MISMATCH; exit 78; }
  echo CELIKOM_WINDOWS_RUNNER_GUARD_EXISTING_TARGET_VERIFIED
else
  cat "$SOURCE" > "$TARGET"
  [[ "$(stat -c '%u:%g:%a:%h' "$TARGET")" == "0:0:600:1" ]] || { echo CELIKOM_WINDOWS_RUNNER_GUARD_TARGET_MODE_MISMATCH; exit 78; }
  target_sha=$(sha256sum "$TARGET" | cut -d' ' -f1)
  [[ "$target_sha" == "$source_sha" ]] || { echo CELIKOM_WINDOWS_RUNNER_GUARD_TARGET_HASH_MISMATCH; exit 78; }
  echo CELIKOM_WINDOWS_RUNNER_GUARD_TARGET_CREATED
fi
python3 "$TARGET" --max-event-age 86400 --runner celikom-floki-ci01 >/dev/null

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

systemctl daemon-reload

before_main_pid=$(systemctl show celikom-ci-runner.service -p MainPID --value)
dry_output=$(python3 "$TARGET" --max-event-age 86400 --runner celikom-floki-ci01)
printf '%s\n' "$dry_output"
if grep -Fq 'dry_run action=restart_listener runner=celikom-floki-ci01' <<<"$dry_output"; then
  python3 "$TARGET" --apply --max-event-age 86400 --runner celikom-floki-ci01
  after_main_pid=$(systemctl show celikom-ci-runner.service -p MainPID --value)
  [[ -n "$after_main_pid" && "$after_main_pid" != "$before_main_pid" ]] || { echo CELIKOM_WINDOWS_RUNNER_RESTART_NOT_CONFIRMED; exit 79; }
  echo CELIKOM_WINDOWS_RUNNER_CURRENT_EVENT_RECOVERED
elif grep -Eq 'action=skip reason=(no_dispatch_cancel_event|event_too_recent|event_expired|newer_job_request_seen|previous_job_not_windows|new_job_not_windows|previous_job_not_confirmed_started|previous_job_not_confirmed_complete|new_job_already_started|listener_already_restarted|worker_present|event_already_handled)' <<<"$dry_output"; then
  echo CELIKOM_WINDOWS_RUNNER_CURRENT_EVENT_ALREADY_SAFE_NO_RESTART
else
  echo CELIKOM_WINDOWS_RUNNER_GUARD_CURRENT_STATE_NOT_SAFELY_CLASSIFIED
  exit 78
fi
systemctl enable --now celikom-windows-runner-dispatch-guard.timer
systemctl is-active --quiet celikom-windows-runner-dispatch-guard.timer
systemctl show celikom-windows-runner-dispatch-guard.timer \
  -p ActiveState -p UnitFileState -p LastTriggerUSec -p NextElapseUSecRealtime
systemctl is-active --quiet celikom-ci-runner.service
systemctl show celikom-ci-runner.service -p ActiveState -p MainPID -p ExecMainStartTimestamp
rm -f -- "$INTAKE/celikom_windows_runner_dispatch_guard.py" "$INTAKE/windows-runner-guard-install.sh"
rmdir "$INTAKE"
echo CELIKOM_WINDOWS_RUNNER_DISPATCH_GUARD_INSTALLED
