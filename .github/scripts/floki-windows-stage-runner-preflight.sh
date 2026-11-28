#!/usr/bin/env bash
# Read-only preflight for the dedicated CELIKOM Windows stable publisher runner.
set -Eeuo pipefail

RUNNER_ROOT=/srv/celikom/ci-runner/runner
RUNNER_UNIT=celikom-ci-runner.service
RUNNER_CONTAINER=celikom-floki-ci01
SPOOL_DIR="$RUNNER_ROOT/celikom-windows-signed-spool"
ROOT_TIMER=celikom-windows-signed-owner.timer

busy() {
  echo "RUNNER_PREFLIGHT_STATE=BUSY reason=$1"
  exit 1
}

[[ -d "$RUNNER_ROOT" && ! -L "$RUNNER_ROOT" ]] || busy runner_root_missing
[[ -d "$SPOOL_DIR" && ! -L "$SPOOL_DIR" ]] || busy signed_spool_missing
systemctl is-active --quiet "$RUNNER_UNIT" || busy runner_service_inactive
systemctl is-active --quiet "$ROOT_TIMER" || busy root_consumer_timer_inactive
docker inspect --format '{{.State.Running}}' "$RUNNER_CONTAINER" 2>/dev/null | grep -Fxq true || busy runner_container_not_running

root_identity=$(stat -Lc '%d:%i' "$RUNNER_ROOT")
listener_count=0
worker_count=0

while read -r pid comm; do
  [[ "$comm" == "Runner.Listener" ]] || continue
  identity=$(stat -Lc '%d:%i' "/proc/$pid/root/home/runner" 2>/dev/null || true)
  if [[ "$identity" == "$root_identity" ]]; then
    listener_count=$((listener_count + 1))
  fi
done < <(ps -eo pid=,comm=)

while read -r pid comm; do
  [[ "$comm" == "Runner.Worker" ]] || continue
  identity=$(stat -Lc '%d:%i' "/proc/$pid/root/home/runner" 2>/dev/null || true)
  if [[ "$identity" == "$root_identity" ]]; then
    worker_count=$((worker_count + 1))
  fi
done < <(ps -eo pid=,comm=)

[[ "$listener_count" -eq 1 ]] || busy "listener_count=$listener_count"
[[ "$worker_count" -eq 0 ]] || busy "worker_count=$worker_count"
spool_entry=$(find "$SPOOL_DIR" -mindepth 1 -maxdepth 1 -print -quit)
[[ -z "$spool_entry" ]] || busy signed_spool_not_empty

echo "RUNNER_PREFLIGHT_STATE=IDLE runner=$RUNNER_CONTAINER listeners=$listener_count workers=$worker_count spool=empty root_timer=active"
