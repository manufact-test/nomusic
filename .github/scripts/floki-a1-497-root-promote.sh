#!/bin/bash
set -Eeuo pipefail
umask 077
: "$A1_497_EXPECTED_MAIN_SHA"
: "$A1_497_ROOT_SCRIPT_SHA256"
: "$A1_497_VERSION_CODE"
: "$A1_497_APK_SHA256"
: "$A1_497_SOURCE_RUN"
: "$A1_497_SOURCE_COMMIT"
: "$A1_497_APPROVAL_RUN"
: "$A1_497_BUILD_ATTEMPT"
[[ "$(id -u)" == "0" ]] || { echo A1_497_REMOTE_NOT_ROOT >&2; exit 2; }
[[ "$A1_497_EXPECTED_MAIN_SHA" =~ ^[a-f0-9]{40}$ ]]
[[ "$A1_497_ROOT_SCRIPT_SHA256" =~ ^[a-f0-9]{64}$ ]]
[[ "$A1_497_APK_SHA256" =~ ^[a-f0-9]{64}$ ]]
[[ "$A1_497_VERSION_CODE" =~ ^[0-9]{8,10}$ ]]
(( A1_497_VERSION_CODE >= 24025626 && A1_497_VERSION_CODE <= 2147483647 ))
[[ "$A1_497_SOURCE_RUN" =~ ^[1-9][0-9]*$ ]]
[[ "$A1_497_SOURCE_COMMIT" =~ ^[a-f0-9]{40}$ ]]
[[ "$A1_497_APPROVAL_RUN" =~ ^[1-9][0-9]*$ ]]
[[ "$A1_497_BUILD_ATTEMPT" =~ ^[1-9][0-9]*$ ]]
export A1_497_VERSION_CODE A1_497_APK_SHA256 A1_497_SOURCE_RUN A1_497_SOURCE_COMMIT A1_497_APPROVAL_RUN

tmp=$(mktemp -d /root/celikom-a1-497-publish.XXXXXXXX)
timer_stopped=0
promotion_succeeded=0
apk_name="CELIKOM-A1-497-$A1_497_VERSION_CODE-UPDATE-CENTER-OWNER-CANDIDATE.apk"
INTAKE_BASE=/srv/celikom-a1-downloads
INTAKE_DIR=""
INTAKE_APK=""
INTAKE_RECEIPT="$INTAKE_BASE/receipts/$A1_497_SOURCE_RUN-$A1_497_BUILD_ATTEMPT.json"
cleanup() {
  result=$?
  if [[ "$promotion_succeeded" == "1" ]]; then
    if [[ -n "$INTAKE_APK" ]]; then rm -f -- "$INTAKE_APK" || true; fi
    if [[ -n "$INTAKE_RECEIPT" ]]; then rm -f -- "$INTAKE_RECEIPT" || true; fi
    if [[ -n "$INTAKE_DIR" ]]; then rmdir "$INTAKE_DIR" >/dev/null 2>&1 || true; fi
  fi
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
python3 - "$tmp/payload.tar.gz" "$tmp/payload" <<'PY'
import pathlib,sys,tarfile,shutil
archive=pathlib.Path(sys.argv[1]);target=pathlib.Path(sys.argv[2])
wanted={"manifest.json","BUILD-PROVENANCE.json","consumer.py"}
with tarfile.open(archive,"r:gz") as tar:
    members=tar.getmembers()
    assert {m.name for m in members}==wanted
    assert all(m.isfile() and not m.issym() and not m.islnk() for m in members)
    for member in members:
        source=tar.extractfile(member)
        assert source is not None
        with source, (target/member.name).open("xb") as dest:
            shutil.copyfileobj(source,dest)
print("A1_497_METADATA_BUNDLE_EXTRACTED")
PY
manifest="$tmp/payload/manifest.json"
provenance="$tmp/payload/BUILD-PROVENANCE.json"
consumer="$tmp/payload/consumer.py"
for p in "$manifest" "$provenance" "$consumer"; do
  [[ -f "$p" && ! -L "$p" ]] || { echo A1_497_PAYLOAD_FILE_MISSING "$p" >&2; exit 3; }
done
[[ "$(sha256sum "$consumer" | cut -d' ' -f1)" == "$A1_497_ROOT_SCRIPT_SHA256" ]]
python3 - "$manifest" "$provenance" "$consumer" <<'PY'
import hashlib,importlib.util,json,os,pathlib,sys
manifest,proof,consumer=map(pathlib.Path,sys.argv[1:])
m=json.load(open(manifest,encoding="utf-8"))
p=json.load(open(proof,encoding="utf-8"))
spec=importlib.util.spec_from_file_location("celikom_root",consumer)
root=importlib.util.module_from_spec(spec);spec.loader.exec_module(root)
code=int(os.environ["A1_497_VERSION_CODE"])
sha=os.environ["A1_497_APK_SHA256"]
source_run=int(os.environ["A1_497_SOURCE_RUN"])
source_commit=os.environ["A1_497_SOURCE_COMMIT"]
apk_name=f"CELIKOM-A1-497-{code}-UPDATE-CENTER-OWNER-CANDIDATE.apk"
version_name=f"100.{max(0,code-24025628)}"
cert="048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf"
assert root.validate(m,p)==(code,sha,apk_name)
assert m["versionName"]==version_name and m["apkSha256"]==sha and m["signerSha256"]==cert
assert p["workflow_run_id"]==source_run and p["source_commit"]==source_commit
assert p["source_branch"]=="main" and p["owner_signer_verified"] is True
assert ((p["install_mode"]=="UPDATE_EXISTING" and p.get("first_install_authorized") is False) or (p["install_mode"]=="FRESH_INSTALL_AUTHORIZED" and p.get("first_install_authorized") is True)) and p["distribution_only"] is True
print("A1_497_EXACT_SIGNED_METADATA_PASS",m["sizeBytes"])
PY
apk_size=$(python3 - "$manifest" <<'PY'
import json,sys
print(json.load(open(sys.argv[1],encoding="utf-8"))["sizeBytes"])
PY
)
A1_497_UPLOAD_TOKEN=$(python3 - "$INTAKE_RECEIPT" "$A1_497_SOURCE_RUN" "$A1_497_BUILD_ATTEMPT" "$apk_name" "$apk_size" "$A1_497_APK_SHA256" <<'PY'
import json,re,sys
path,run,attempt,name,size,digest=sys.argv[1:]
receipt=json.load(open(path,encoding="utf-8"))
token=receipt.get("token")
assert isinstance(token,str) and re.fullmatch(r"[a-f0-9]{48}",token)
assert receipt["metadata"]=={
    "run":int(run),"attempt":int(attempt),"name":name,
    "size":int(size),"sha256":digest}
print(token)
PY
)
[[ "$A1_497_UPLOAD_TOKEN" =~ ^[a-f0-9]{48}$ ]]
INTAKE_DIR="$INTAKE_BASE/files/$A1_497_UPLOAD_TOKEN"
INTAKE_APK="$INTAKE_DIR/$apk_name"
[[ -f "$INTAKE_APK" && ! -L "$INTAKE_APK" ]]
[[ "$(stat -c '%u' "$INTAKE_APK")" == "$(id -u celikom-deploy)" ]]
[[ "$(stat -c '%s' "$INTAKE_APK")" == "$apk_size" ]]
[[ "$(sha256sum "$INTAKE_APK" | cut -d' ' -f1)" == "$A1_497_APK_SHA256" ]]
echo A1_497_AUTHENTICATED_APK_INTAKE_RECEIPT_PASS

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
import json,os,sys
d=json.load(open(sys.argv[1],encoding="utf-8"))
assert d.get("schema")==1 and d.get("channel")=="stable"
assert d.get("approved")=={
 "approval_run":int(os.environ["A1_497_APPROVAL_RUN"]),
 "owner_accepted":True,
 "sha256":os.environ["A1_497_APK_SHA256"],
 "source_run":int(os.environ["A1_497_SOURCE_RUN"]),
 "version_code":int(os.environ["A1_497_VERSION_CODE"])}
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
[[ "$spool_uid" != "0" && "$(stat -c '%a' "$SPOOL")" == 700 ]]
folder="$SPOOL/a1-$A1_497_VERSION_CODE-$A1_497_APK_SHA256"
[[ ! -e "$folder" && ! -L "$folder" ]] || {
  echo A1_497_ROOT_SPOOL_CANDIDATE_ALREADY_EXISTS >&2
  exit 6
}
install -d -o "$spool_uid" -g "$spool_gid" -m 0700 "$folder"
install -o "$spool_uid" -g "$spool_gid" -m 0600 "$INTAKE_APK" "$folder/$apk_name"
install -o "$spool_uid" -g "$spool_gid" -m 0600 "$manifest" "$folder/manifest.json"
install -o "$spool_uid" -g "$spool_gid" -m 0600 "$provenance" "$folder/BUILD-PROVENANCE.json"
echo A1_497_EXACT_CANDIDATE_STAGED_FOR_ROOT_IMPORT

A1_497_ROOT_PROMOTION_AUTHORIZED=1 /usr/bin/python3 "$SERVICE"
[[ ! -e "$folder" ]]

python3 - "$PUBLIC/a1-stable.json" "$PUBLIC/accepted.json" <<'PY'
import json,os,sys
feed=json.load(open(sys.argv[1],encoding="utf-8"))
accepted=json.load(open(sys.argv[2],encoding="utf-8"))
expected=int(os.environ["A1_497_VERSION_CODE"])
sha=os.environ["A1_497_APK_SHA256"]
version_name=f"100.{max(0,expected-24025628)}"
assert feed["versionCode"]==expected and feed["versionName"]==version_name
assert feed["apkSha256"]==sha and feed["channel"]=="stable" and feed["enabled"] is True
assert accepted["versionCode"]==expected and accepted["sha256"]==sha
assert accepted["https_verified"] is True and accepted["sourceRun"]==int(os.environ["A1_497_SOURCE_RUN"])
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
import json,os,sys
d=json.load(open(sys.argv[1],encoding="utf-8"))
assert d["versionCode"]==int(os.environ["A1_497_VERSION_CODE"])
assert d["apkSha256"]==os.environ["A1_497_APK_SHA256"]
print("A1_497_PUBLIC_HTTPS_FEED_BYTES_PASS")
PY
promotion_succeeded=1
echo A1_497_STABLE_OWNER_APPROVED_HTTPS_VERIFIED "$A1_497_VERSION_CODE" "$A1_497_APK_SHA256"
