#!/usr/bin/env bash
set -Eeuo pipefail
umask 077
: "$CELIKOM_A1_GH_READ_TOKEN"
: "$A1_497_EXPECTED_MAIN_SHA"
: "$A1_497_ROOT_SCRIPT_SHA256"
: "$A1_497_VERSION_CODE"
: "$A1_497_APK_SHA256"
: "$A1_497_SOURCE_RUN"
: "$A1_497_SOURCE_COMMIT"
: "$A1_497_APPROVAL_RUN"
[[ "$(id -u)" == "0" ]] || { echo A1_497_REMOTE_NOT_ROOT >&2; exit 2; }
[[ "$A1_497_EXPECTED_MAIN_SHA" =~ ^[a-f0-9]{40}$ ]]
[[ "$A1_497_ROOT_SCRIPT_SHA256" =~ ^[a-f0-9]{64}$ ]]
[[ "$A1_497_APK_SHA256" =~ ^[a-f0-9]{64}$ ]]
[[ "$A1_497_VERSION_CODE" == "24025651" ]]
[[ "$A1_497_SOURCE_RUN" == "51649270336" ]]
[[ "$A1_497_SOURCE_COMMIT" == "c73cbcb754b179c48fafa30491b55c718289a72a" ]]
[[ "$A1_497_APPROVAL_RUN" == "51651828530" ]]

tmp=$(mktemp -d /root/celikom-a1-497-publish.XXXXXXXX)
timer_stopped=0
cleanup() {
  result=$?
  if [[ "$timer_stopped" == "1" ]]; then
    systemctl start celikom-android-a1-497.timer >/dev/null 2>&1 || true
  fi
  rm -rf -- "$tmp"
  exit "$result"
}
trap cleanup EXIT

base64 -d > "$tmp/payload.tar.gz" <<'A1_497_PAYLOAD'
__A1_497_PAYLOAD_BASE64__
A1_497_PAYLOAD
mkdir "$tmp/payload"
tar -xzf "$tmp/payload.tar.gz" -C "$tmp/payload"

apk_name="CELIKOM-A1-497-$A1_497_VERSION_CODE-UPDATE-CENTER-OWNER-CANDIDATE.apk"
apk="$tmp/payload/$apk_name"
manifest="$tmp/payload/manifest.json"
provenance="$tmp/payload/BUILD-PROVENANCE.json"
consumer="$tmp/payload/consumer.py"
for p in "$apk" "$manifest" "$provenance" "$consumer"; do
  [[ -f "$p" && ! -L "$p" ]] || { echo A1_497_PAYLOAD_FILE_MISSING "$p" >&2; exit 3; }
done
[[ "$(sha256sum "$apk" | cut -d' ' -f1)" == "$A1_497_APK_SHA256" ]]
[[ "$(sha256sum "$consumer" | cut -d' ' -f1)" == "$A1_497_ROOT_SCRIPT_SHA256" ]]
python3 - "$manifest" "$provenance" "$apk" <<'PY'
import json,os,sys
m=json.load(open(sys.argv[1],encoding="utf-8"))
p=json.load(open(sys.argv[2],encoding="utf-8"))
apk=sys.argv[3]
code=24025651
sha="6fbd493ab7ed8f8593f4ea8142667108933112f07497b1a4e16c54e14a4bc373"
cert="048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf"
assert m["schemaVersion"]==1 and m["enabled"] is True and m["channel"]=="stable"
assert m["packageName"]=="pro.celikom.yandex.nativeclonelab"
assert m["signerSha256"]==cert and m["versionCode"]==code
assert m["versionName"]=="100.23" and m["apkSha256"]==sha
assert m["sizeBytes"]==os.path.getsize(apk)
assert m["apkUrl"]==f"https://celikom.com/releases/android/a1/{code}-{sha}.apk"
assert p["source_repository"]=="manufact-test/nomusic"
assert p["source_branch"]=="main" and p["workflow_run_id"]==51649270336
assert p["source_commit"]=="c73cbcb754b179c48fafa30491b55c718289a72a"
assert p["source_version_code"]==str(code) and p["apk_sha256"]==sha
assert p["apk_size"]==m["sizeBytes"] and p["apk"]==os.path.basename(apk)
assert p["owner_signer_verified"] is True and p["owner_signer_sha256"]==cert
assert p["install_mode"]=="UPDATE_EXISTING"
assert p["distribution_only"] is True and p["product_release"] is False
print("A1_497_REMOTE_PAYLOAD_IDENTITY_PASS",code,sha)
PY
python3 - "$consumer" <<'PY'
import pathlib,sys
compile(pathlib.Path(sys.argv[1]).read_text(encoding="utf-8"),sys.argv[1],"exec")
print("A1_497_REMOTE_ROOT_SCRIPT_SYNTAX_PASS")
PY

MIRROR=/home/celikom-mirror/github-mirror.git
git -c safe.directory="$MIRROR" --git-dir="$MIRROR" rev-parse --verify refs/heads/main >/dev/null
systemctl start celikom-mirror-sync.service
mirror_main=$(git -c safe.directory="$MIRROR" --git-dir="$MIRROR" rev-parse --verify refs/heads/main)
[[ "$mirror_main" == "$A1_497_EXPECTED_MAIN_SHA" ]] || {
  echo A1_497_MIRROR_MAIN_NOT_CURRENT "$mirror_main" >&2
  exit 4
}
git -c safe.directory="$MIRROR" --git-dir="$MIRROR" show refs/heads/main:.github/release/android-a1-customer-stable.json > "$tmp/approval.json"
python3 - "$tmp/approval.json" <<'PY'
import json,sys
d=json.load(open(sys.argv[1],encoding="utf-8"))
a=d.get("approved")
assert d.get("schema")==1 and d.get("channel")=="stable"
assert a=={
 "approval_run":51651828530,
 "owner_accepted":True,
 "sha256":"6fbd493ab7ed8f8593f4ea8142667108933112f07497b1a4e16c54e14a4bc373",
 "source_run":51649270336,
 "version_code":24025651
}
print("A1_497_MIRROR_OWNER_APPROVAL_MARKER_PASS")
PY
git -c safe.directory="$MIRROR" --git-dir="$MIRROR" show refs/heads/main:.github/scripts/floki-a1-497-release-root.py > "$tmp/mirror-consumer.py"
[[ "$(sha256sum "$tmp/mirror-consumer.py" | cut -d' ' -f1)" == "$A1_497_ROOT_SCRIPT_SHA256" ]]
cmp -s "$tmp/mirror-consumer.py" "$consumer"
echo A1_497_MIRROR_MAIN_AND_ROOT_SCRIPT_EXACT

SERVICE=/usr/local/lib/celikom-android-a1/consumer.py
SPOOL=/srv/celikom/ci-runner/runner/celikom-a1-497-spool
PUBLIC=/srv/celikom-releases/public/android-a1-stable
if systemctl is-active --quiet celikom-android-a1-497.service; then
  echo A1_497_ROOT_CONSUMER_BUSY >&2
  exit 5
fi
systemctl is-active --quiet celikom-android-a1-497.timer || {
  echo A1_497_ROOT_TIMER_NOT_ACTIVE >&2
  exit 5
}
systemctl stop celikom-android-a1-497.timer
timer_stopped=1

[[ -f "$SERVICE" && ! -L "$SERVICE" ]]
install -o root -g root -m 0644 "$consumer" "$SERVICE"
[[ "$(sha256sum "$SERVICE" | cut -d' ' -f1)" == "$A1_497_ROOT_SCRIPT_SHA256" ]]
echo A1_497_ROOT_CONSUMER_UPDATED

spool_uid=$(stat -c '%u' "$SPOOL")
spool_gid=$(stat -c '%g' "$SPOOL")
[[ "$spool_uid" != "0" && "$(stat -c '%a' "$SPOOL")" == "700" ]]
folder="$SPOOL/a1-$A1_497_VERSION_CODE-$A1_497_APK_SHA256"
[[ ! -e "$folder" && ! -L "$folder" ]] || {
  echo A1_497_ROOT_SPOOL_CANDIDATE_ALREADY_EXISTS >&2
  exit 6
}
install -d -o "$spool_uid" -g "$spool_gid" -m 0700 "$folder"
install -o "$spool_uid" -g "$spool_gid" -m 0600 "$apk" "$folder/$apk_name"
install -o "$spool_uid" -g "$spool_gid" -m 0600 "$manifest" "$folder/manifest.json"
install -o "$spool_uid" -g "$spool_gid" -m 0600 "$provenance" "$folder/BUILD-PROVENANCE.json"
echo A1_497_EXACT_CANDIDATE_STAGED_FOR_ROOT_IMPORT

CELIKOM_A1_GH_READ_TOKEN="$CELIKOM_A1_GH_READ_TOKEN" /usr/bin/python3 "$SERVICE"
[[ ! -e "$folder" ]]
unset CELIKOM_A1_GH_READ_TOKEN

python3 - "$PUBLIC/a1-stable.json" "$PUBLIC/accepted.json" <<'PY'
import json,sys
feed=json.load(open(sys.argv[1],encoding="utf-8"))
accepted=json.load(open(sys.argv[2],encoding="utf-8"))
expected=24025651
sha="6fbd493ab7ed8f8593f4ea8142667108933112f07497b1a4e16c54e14a4bc373"
assert feed["versionCode"]==expected and feed["versionName"]=="100.23"
assert feed["apkSha256"]==sha and feed["channel"]=="stable" and feed["enabled"] is True
assert accepted["versionCode"]==expected and accepted["sha256"]==sha
assert accepted["https_verified"] is True and accepted["sourceRun"]==51649270336
print("A1_497_PUBLIC_FEED_AND_ROOT_ACCEPTANCE_RECEIPT_PASS")
PY
[[ "$(sha256sum "$PUBLIC/CELIKOM-Android-stable.apk" | cut -d' ' -f1)" == "$A1_497_APK_SHA256" ]]
curl --fail --silent --show-error --max-time 180 \
  https://celikom.com/downloads/android/CELIKOM-Android-stable.apk \
  --output "$tmp/public-stable.apk"
[[ "$(sha256sum "$tmp/public-stable.apk" | cut -d' ' -f1)" == "$A1_497_APK_SHA256" ]]
curl --fail --silent --show-error --max-time 30 \
  https://celikom.com/updates/android/a1-stable.json \
  --output "$tmp/public-feed.json"
python3 - "$tmp/public-feed.json" <<'PY'
import json,sys
d=json.load(open(sys.argv[1],encoding="utf-8"))
assert d["versionCode"]==24025651
assert d["apkSha256"]=="6fbd493ab7ed8f8593f4ea8142667108933112f07497b1a4e16c54e14a4bc373"
print("A1_497_PUBLIC_HTTPS_FEED_BYTES_PASS")
PY
systemctl start celikom-android-a1-497.timer
timer_stopped=0
systemctl is-active --quiet celikom-android-a1-497.timer
echo A1_497_STABLE_OWNER_APPROVED_HTTPS_VERIFIED 24025651 6fbd493ab7ed8f8593f4ea8142667108933112f07497b1a4e16c54e14a4bc373
