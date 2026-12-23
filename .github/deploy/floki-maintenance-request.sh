#!/bin/bash
# A1_497_GH_API_READONLY_APPROVAL_BRIDGE
# A1-512 CELIKOM 100.13 / 24025641: owner-approved exact stable publication.
set -Eeuo pipefail
umask 077
[[ "$(id -u)" == 0 ]]
[[ -n "${CELIKOM_A1_GH_READ_TOKEN:-}" ]]

MIRROR=/home/celikom-mirror/github-mirror.git
EXPECTED_MAIN=$(/usr/bin/python3 - <<'PY'
import json,os,urllib.request
url="https://api.github.com/repos/manufact-test/nomusic/git/ref/heads/main"
request=urllib.request.Request(url,headers={
    "Authorization":"Bearer "+os.environ["CELIKOM_A1_GH_READ_TOKEN"],
    "Accept":"application/vnd.github+json",
    "User-Agent":"CELIKOM-A1-497-Root-Publisher"})
with urllib.request.urlopen(request,timeout=30) as response:
    data=json.load(response)
sha=data.get("object",{}).get("sha","")
assert len(sha)==40 and all(c in "0123456789abcdef" for c in sha),"GITHUB_MAIN_REF_INVALID"
print(sha)
PY
)
CONSUMER=/usr/local/lib/celikom-android-a1/consumer.py
TIMER=celikom-android-a1-497.timer
SERVICE=celikom-android-a1-497.service

[[ "$EXPECTED_MAIN" =~ ^[a-f0-9]{40}$ ]]
echo "A1_497_GITHUB_MAIN_EXACT $EXPECTED_MAIN"

/usr/bin/systemctl start celikom-mirror-sync.service
mirror_main=$(/usr/bin/git -c safe.directory="$MIRROR" --git-dir="$MIRROR" rev-parse refs/heads/main)
[[ "$mirror_main" == "$EXPECTED_MAIN" ]]
source_sha=$(/usr/bin/git -c safe.directory="$MIRROR" --git-dir="$MIRROR" show refs/heads/main:.github/scripts/floki-a1-497-release-root.py | sha256sum | awk '{print $1}')
[[ -f "$CONSUMER" && ! -L "$CONSUMER" ]]
[[ "$(stat -c '%u:%a' "$CONSUMER")" == "0:644" ]]
installed_sha=$(sha256sum "$CONSUMER" | awk '{print $1}')
[[ "$installed_sha" == "$source_sha" ]]
echo "A1_497_MIRROR_AND_INSTALLED_ROOT_CONSUMER_EXACT $mirror_main $installed_sha"

[[ "$(/usr/bin/systemctl is-active "$TIMER")" == active ]]
/usr/bin/systemctl stop "$TIMER"
restart_timer() {
  /usr/bin/systemctl start "$TIMER"
  [[ "$(/usr/bin/systemctl is-active "$TIMER")" == active ]]
}
trap restart_timer EXIT

state=unknown
for attempt in $(seq 1 180); do
  state=$(/usr/bin/systemctl is-active "$SERVICE" 2>/dev/null || true)
  case "$state" in
    active|activating|deactivating|reloading) sleep 1 ;;
    *) break ;;
  esac
done
case "$state" in
  active|activating|deactivating|reloading)
    echo A1_497_ROOT_SERVICE_DID_NOT_QUIESCE >&2
    exit 75
    ;;
esac

/usr/bin/python3 "$CONSUMER"
/usr/bin/systemctl start "$TIMER"
[[ "$(/usr/bin/systemctl is-active "$TIMER")" == active ]]
trap - EXIT
echo A1_512_10013_ROOT_PUBLICATION_AND_TIMER_RESTORE_COMPLETE
