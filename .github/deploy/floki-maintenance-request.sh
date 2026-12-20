#!/bin/bash
set -Eeuo pipefail
umask 077
# A1-497 Android-only owner-private Floki activation. No public promotion.
SOURCE=3c03df177f21e10fe82326a7b0bf535bfed0a79d
MIRROR=/home/celikom-mirror/github-mirror.git
[[ "$(id -u)" == 0 ]]
[[ -d "$MIRROR" && ! -L "$MIRROR" ]]
git -c safe.directory="$MIRROR" --git-dir="$MIRROR" cat-file -e "$SOURCE^{commit}"
tmp=$(mktemp -d /root/celikom-a1-497-maintenance.XXXXXXXX)
trap 'rm -rf -- "$tmp"' EXIT
git -c safe.directory="$MIRROR" --git-dir="$MIRROR" show "$SOURCE:.github/scripts/floki-a1-497-release-root.py" > "$tmp/consumer.py"
git -c safe.directory="$MIRROR" --git-dir="$MIRROR" show "$SOURCE:.github/scripts/floki-a1-497-install.sh" > "$tmp/install.sh"
# One exact, tested fail-closed change: celikom.com returns 401 on absent feed.
python3 - "$tmp/install.sh" <<'PYPATCH'
import pathlib,sys
p=pathlib.Path(sys.argv[1])
s=p.read_text()
old='[[ "$status" == 404 ]] || { echo "A1_497_UNAPPROVED_STABLE_FEED_VISIBLE $status" >&2; exit 1; }'
new='[[ "$status" == 404 || "$status" == 401 ]] || { echo "A1_497_UNAPPROVED_STABLE_FEED_VISIBLE $status" >&2; exit 1; }'
assert s.count(old)==1,"UNEXPECTED_PINNED_INSTALLER"
p.write_text(s.replace(old,new))
print("A1_497_TESTED_401_FAIL_CLOSED_PATCH_APPLIED")
PYPATCH
python3 -m py_compile "$tmp/consumer.py"
bash -n "$tmp/install.sh"
if systemctl is-active --quiet celikom-android-a1-497.timer; then
  [[ -f /usr/local/lib/celikom-android-a1/consumer.py ]]
  echo A1_497_PRIVATE_FLOKI_ALREADY_ACTIVE
else
  expected=$(sha256sum "$tmp/consumer.py" | cut -d' ' -f1)
  bash "$tmp/install.sh" "$tmp/consumer.py" "$expected"
fi
systemctl is-active --quiet celikom-android-a1-497.timer
APK=/srv/celikom-releases/owner-downloads/CELIKOM-A1-owner-latest.apk
[[ -f "$APK" ]]
[[ "$(sha256sum "$APK" | cut -d' ' -f1)" == 7c144b97cb960041ecd5d85c3526b23d5c366a0305d036f2d1469eb8ccaa9f78 ]]
[[ ! -e /srv/celikom-releases/public/android-a1-stable/a1-stable.json ]]
[[ "$(curl -sS --max-time 25 -o /dev/null -w '%{http_code}' https://celikom.com/downloads/windows/CELIKOM-Windows-stable.exe)" == 200 ]]
echo A1_497_PRIVATE_FLOKI_ACTIVE_EXACT_SIGNED_APK_WINDOWS_UNCHANGED
