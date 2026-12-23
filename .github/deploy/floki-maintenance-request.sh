#!/bin/bash
# A1-509 read-only mirror sync verification after the scheduled timer.
set -Eeuo pipefail
umask 077
[[ "$(id -u)" == 0 ]]
MIRROR="/home/celikom-mirror/github-mirror.git"
[[ -d "$MIRROR" && ! -L "$MIRROR" ]]
echo "A1_509_MIRROR_TIMER_BEGIN"
/usr/bin/systemctl list-timers --all --no-legend --no-pager | /usr/bin/grep 'celikom-mirror-sync' || true
/usr/bin/systemctl show celikom-mirror-sync.service -p ActiveState -p SubState -p Result -p ExecMainStatus -p ExecMainStartTimestamp
echo "A1_509_MIRROR_TIMER_END"
echo "A1_509_MIRROR_HEAD=$(/usr/bin/git --git-dir="$MIRROR" rev-parse refs/heads/main)"
echo "A1_509_MIRROR_APPROVAL_MARKER_BEGIN"
/usr/bin/git --git-dir="$MIRROR" show refs/heads/main:.github/release/android-a1-customer-stable.json
echo "A1_509_MIRROR_APPROVAL_MARKER_END"
