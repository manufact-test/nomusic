#!/bin/bash
set -Eeuo pipefail
umask 077
# Android A1-497 website preparation. Public stable remains owner-approval gated.
SOURCE=1e7d3a20ca6a74b46cd1865d89e5912e5d0e45ad
MIRROR=/home/celikom-mirror/github-mirror.git
OWNER=/srv/celikom-releases/owner-downloads
SITE_SCRIPT=.github/scripts/floki-a1-497-website-install.py
[[ "$(id -u)" == 0 ]]
[[ -d "$MIRROR" && ! -L "$MIRROR" ]]
git -c safe.directory="$MIRROR" --git-dir="$MIRROR" cat-file -e "$SOURCE^{commit}"
git -c safe.directory="$MIRROR" --git-dir="$MIRROR" merge-base --is-ancestor "$SOURCE" refs/heads/feature/android-main-update-center-20261220
systemctl is-active --quiet celikom-android-a1-497.timer
[[ -f "$OWNER/a1-owner.json" && -f "$OWNER/CELIKOM-A1-owner-latest.apk" ]]
[[ ! -e /srv/celikom-releases/public/android-a1-stable/a1-stable.json ]]
# Ubuntu image lacks the small standard ACL utility; install only this package.
if ! command -v getfacl >/dev/null || ! command -v setfacl >/dev/null; then
  DEBIAN_FRONTEND=noninteractive apt-get install -y -qq --no-install-recommends acl
fi
command -v getfacl >/dev/null
command -v setfacl >/dev/null
tmp=$(mktemp -d /root/celikom-a1-497-site.XXXXXXXX)
ready=0
getfacl --absolute-names "$OWNER" > "$tmp/owner-downloads.acl"
cleanup() {
  result=$?
  if [[ "$ready" != 1 ]]; then
    setfacl --restore="$tmp/owner-downloads.acl" || true
    echo A1_497_SITE_DIRECTORY_ACL_ROLLBACK >&2
  fi
  rm -rf -- "$tmp"
  return "$result"
}
trap cleanup EXIT
# Only traversal for the site PHP user. No directory listing or write access.
setfacl -m u:celikom-site:--x "$OWNER"
runuser -u celikom-site -- test -r "$OWNER/a1-owner.json"
git -c safe.directory="$MIRROR" --git-dir="$MIRROR" show "$SOURCE:$SITE_SCRIPT" > "$tmp/site-installer.py"
python3 -m py_compile "$tmp/site-installer.py"
python3 "$tmp/site-installer.py" --source "$SOURCE"
[[ ! -e /srv/celikom-releases/public/android-a1-stable/a1-stable.json ]]
[[ "$(curl -sS --max-time 25 -o /dev/null -w '%{http_code}' https://celikom.com/downloads/windows/CELIKOM-Windows-stable.exe)" == 200 ]]
ready=1
echo A1_497_LIVE_ANDROID_OWNER_SITE_READY_WINDOWS_INTACT_NO_PUBLIC_RELEASE
