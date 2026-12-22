#!/bin/bash
set -Eeuo pipefail
umask 077
/usr/bin/systemctl start celikom-mirror-sync.service
MIRROR=/home/celikom-mirror/github-mirror.git
/usr/bin/git -c safe.directory="$MIRROR" --git-dir="$MIRROR" rev-parse refs/heads/main | sed 's/^/A1_497_MIRROR_SYNC_MAIN=/'
/usr/bin/git -c safe.directory="$MIRROR" --git-dir="$MIRROR" show 'refs/heads/main:.github/scripts/floki-a1-497-release-root.py' | sha256sum | awk '{print "A1_497_MIRROR_SYNC_ROOT_CONSUMER_SHA256="$1}'
/usr/bin/git -c safe.directory="$MIRROR" --git-dir="$MIRROR" show 'refs/heads/main:.github/release/android-a1-customer-stable.json' | python3 -c 'import json,sys; d=json.load(sys.stdin); print("A1_497_MIRROR_SYNC_APPROVAL", "null" if d.get("approved") is None else d["approved"].get("version_code"))'
/usr/bin/systemctl is-active celikom-android-a1-497.timer
