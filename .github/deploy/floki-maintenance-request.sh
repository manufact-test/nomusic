#!/bin/bash
# A1-509 read-only check of the private Floki GitHub mirror after approval-marker retirement.
set -Eeuo pipefail
umask 077
[[ "$(id -u)" == 0 ]]
MIRROR="/home/celikom-mirror/github-mirror.git"
[[ -d "$MIRROR" && ! -L "$MIRROR" ]]
printf 'A1_509_FLOKI_MIRROR_HEAD='
/usr/bin/git --git-dir="$MIRROR" rev-parse refs/heads/main
printf 'A1_509_FLOKI_MIRROR_APPROVAL_MARKER_BEGIN\n'
/usr/bin/git --git-dir="$MIRROR" show refs/heads/main:.github/release/android-a1-customer-stable.json
printf 'A1_509_FLOKI_MIRROR_APPROVAL_MARKER_END\n'
