#!/bin/bash
set -Eeuo pipefail
umask 077
# CELIKOM A1-497 Android-only owner-private server activation. No stable approval.
SOURCE=c3a35caa34033bc9d5f887051056f7178895ca99
MIRROR=/home/celikom-mirror/github-mirror.git
[[ "$(id -u)" == 0 ]]
[[ -d "$MIRROR" && ! -L "$MIRROR" ]]
# Existing Floki mirror-sync unit fetches the reviewed GitHub source.
# If a preceding serialized run finished installing, do not install twice.
if systemctl is-active --quiet celikom-android-a1-497.timer && \
   [[ -f /usr/local/lib/celikom-android-a1/consumer.py && -f /srv/celikom-releases/owner-downloads/CELIKOM-A1-owner-latest.apk ]]; then
  echo A1_497_PRIVATE_FLOKI_ALREADY_ACTIVE
  exit 0
fi
systemctl start celikom-mirror-sync.service
# The established Floki mirror syncs on its own cadence; do not fetch or bypass it.
ready=0
for attempt in $(seq 1 42); do
  if git -c safe.directory="$MIRROR" --git-dir="$MIRROR" cat-file -e "$SOURCE^{commit}" 2>/dev/null && \
     git -c safe.directory="$MIRROR" --git-dir="$MIRROR" merge-base --is-ancestor "$SOURCE" refs/heads/feature/android-main-update-center-20261220 2>/dev/null; then
    ready=1
    break
  fi
  sleep 10
done
[[ "$ready" == 1 ]] || { echo A1_497_PINNED_SOURCE_NOT_IN_TRUSTED_MIRROR; exit 1; }
echo A1_497_PINNED_SOURCE_ANCESTRY_OK
tmp=$(mktemp -d /root/celikom-a1-497-maintenance.XXXXXXXX)
trap 'rm -rf -- "$tmp"' EXIT
git -c safe.directory="$MIRROR" --git-dir="$MIRROR" show "$SOURCE:.github/scripts/floki-a1-497-release-root.py" > "$tmp/consumer.py"
git -c safe.directory="$MIRROR" --git-dir="$MIRROR" show "$SOURCE:.github/scripts/floki-a1-497-install.sh" > "$tmp/install.sh"
python3 -m py_compile "$tmp/consumer.py"
bash -n "$tmp/install.sh"
expected=$(sha256sum "$tmp/consumer.py" | cut -d' ' -f1)
bash "$tmp/install.sh" "$tmp/consumer.py" "$expected"
systemctl is-active --quiet celikom-android-a1-497.timer
[[ -f /srv/celikom-releases/owner-downloads/CELIKOM-A1-owner-latest.apk ]]
[[ ! -e /srv/celikom-releases/public/android-a1-stable/a1-stable.json ]]
[[ "$(curl -sS --max-time 25 -o /dev/null -w '%{http_code}' https://celikom.com/downloads/windows/CELIKOM-Windows-stable.exe)" == 200 ]]
echo A1_497_PRIVATE_FLOKI_ACTIVATION_AND_WINDOWS_PRESERVATION_PASS
