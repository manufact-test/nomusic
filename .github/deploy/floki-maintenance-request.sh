#!/bin/bash
# A1_497_GH_API_READONLY_APPROVAL_BRIDGE
# A1-512 CELIKOM 100.13 / 24025641: import exact verified owner artifact to root spool, then publish.
set -Eeuo pipefail
umask 077
[[ "$(id -u)" == 0 ]]
[[ -n "$CELIKOM_A1_GH_READ_TOKEN" ]]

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

/usr/bin/python3 - <<'PY'
import hashlib
import json
import os
from pathlib import Path
import shutil
import stat
import tempfile
import urllib.parse
import urllib.request
import zipfile

REPO="manufact-test/nomusic"
API="https://api.github.com/repos/"+REPO
TOKEN=os.environ["CELIKOM_A1_GH_READ_TOKEN"]
CODE=24025641
SHA="829b8e0bceeb6a0bad9571011eb0c9591bf8fc2f6784cfb07464bf406878aef2"
SIZE=72552486
BUILD_RUN=51413756255
BUILD_SHA="77abdefe0839a0ab53e1c996956705ce16a2e8eb"
VERIFY_RUN=51415086871
VERIFY_SHA="91c4799d9b76703f269022e054f0d2e2508e5659"
APPROVAL_RUN=51416253923
APPROVAL_SHA="d989389445e668d614524b8b5b72988377941ee1"
APPROVAL_BRANCH="feature/android-main-update-center-20261220"
BUILD_ARTIFACT=17698115138
BUILD_ARTIFACT_NAME="celikom-a1-497-24025641-update-center-owner-test-private"
BUILD_ARTIFACT_SIZE=52675273
BUILD_ARTIFACT_DIGEST="0e642f0b19a77cc53787974c4bbf77bd2aef48f0294b90d38bacf7552c8f8ce7"
VERIFY_ARTIFACT=17697526821
VERIFY_ARTIFACT_NAME="celikom-a1-497-24025641-exact-unpublished-ota-metadata"
VERIFY_ARTIFACT_SIZE=464
VERIFY_ARTIFACT_DIGEST="90911145eda7d69fd3f539e7e74dda056f2ebfe5c2affb054269714315caa1ef"
APK_NAME="CELIKOM-A1-497-24025641-UPDATE-CENTER-OWNER-CANDIDATE.apk"
CERT="048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf"
SPOOL=Path("/srv/celikom/ci-runner/runner/celikom-a1-497-spool")

def require(ok,reason):
    if not ok:
        raise RuntimeError("A1_497_ROOT_IMPORT_"+reason)

class StripAuthorizationRedirect(urllib.request.HTTPRedirectHandler):
    def redirect_request(self,req,fp,code,msg,headers,newurl):
        parsed=urllib.parse.urlsplit(newurl)
        require(parsed.scheme=="https" and not parsed.username and not parsed.password,
                "UNSAFE_ARTIFACT_REDIRECT")
        return urllib.request.Request(newurl,headers={
            "User-Agent":"CELIKOM-A1-497-Root-Artifact-Importer",
            "Accept-Encoding":"identity"})

opener=urllib.request.build_opener(StripAuthorizationRedirect())

def api_json(path):
    request=urllib.request.Request(API+path,headers={
        "Authorization":"Bearer "+TOKEN,
        "Accept":"application/vnd.github+json",
        "X-GitHub-Api-Version":"2022-11-28",
        "User-Agent":"CELIKOM-A1-497-Root-Artifact-Importer"})
    with opener.open(request,timeout=35) as response:
        require(response.status==200,"GITHUB_API_STATUS")
        raw=response.read(2*1024*1024+1)
    require(len(raw)<=2*1024*1024,"GITHUB_API_OVERSIZE")
    return json.loads(raw)

def verify_run(run_id,expected_sha,expected_path,expected_branch="main"):
    run=api_json("/actions/runs/"+str(run_id))
    require(run.get("id")==run_id and run.get("run_attempt")==1
            and run.get("status")=="completed" and run.get("conclusion")=="success"
            and run.get("head_repository",{}).get("full_name")==REPO
            and run.get("head_branch")==expected_branch and run.get("head_sha")==expected_sha
            and run.get("path","").split("@")[0]==expected_path,
            "SOURCE_RUN_IDENTITY")
    return run

def verify_artifact(artifact_id,name,size,digest,run_id,source_sha):
    artifact=api_json("/actions/artifacts/"+str(artifact_id))
    workflow=artifact.get("workflow_run") or {}
    require(artifact.get("id")==artifact_id and artifact.get("name")==name
            and artifact.get("size_in_bytes")==size and artifact.get("digest")=="sha256:"+digest
            and artifact.get("expired") is False
            and workflow.get("id")==run_id and workflow.get("head_branch")=="main"
            and workflow.get("head_sha")==source_sha,
            "ARTIFACT_IDENTITY")

def download_artifact(artifact_id,destination,expected_size,expected_digest):
    request=urllib.request.Request(API+"/actions/artifacts/"+str(artifact_id)+"/zip",headers={
        "Authorization":"Bearer "+TOKEN,
        "Accept":"application/vnd.github+json",
        "User-Agent":"CELIKOM-A1-497-Root-Artifact-Importer"})
    digest=hashlib.sha256()
    total=0
    with opener.open(request,timeout=180) as response:
        require(response.status==200,"ARTIFACT_DOWNLOAD_STATUS")
        with destination.open("xb") as output:
            while True:
                part=response.read(1024*1024)
                if not part:
                    break
                total+=len(part)
                require(total<=expected_size,"ARTIFACT_DOWNLOAD_OVERSIZE")
                digest.update(part)
                output.write(part)
            output.flush()
            os.fsync(output.fileno())
    require(total==expected_size and digest.hexdigest()==expected_digest,
            "ARTIFACT_ARCHIVE_DIGEST")

def extract_member(archive,name,destination,max_size):
    with zipfile.ZipFile(archive,"r") as zf:
        matches=[item for item in zf.infolist() if item.filename==name]
        require(len(matches)==1,"ARTIFACT_MEMBER_COUNT")
        info=matches[0]
        mode=(info.external_attr>>16)&0xffff
        require(not info.is_dir() and not stat.S_ISLNK(mode)
                and 0<info.file_size<=max_size,"ARTIFACT_MEMBER_TYPE_OR_SIZE")
        total=0
        with zf.open(info,"r") as source,destination.open("xb") as output:
            while True:
                part=source.read(1024*1024)
                if not part:
                    break
                total+=len(part)
                require(total<=max_size,"ARTIFACT_MEMBER_OVERSIZE")
                output.write(part)
            output.flush()
            os.fsync(output.fileno())
        require(total==info.file_size,"ARTIFACT_MEMBER_TRUNCATED")

def file_digest(path):
    h=hashlib.sha256()
    with path.open("rb") as stream:
        while part:=stream.read(1024*1024):
            h.update(part)
    return path.stat().st_size,h.hexdigest()

def validate_file(path,uid,size,digest):
    s=path.lstat()
    require(stat.S_ISREG(s.st_mode) and s.st_uid==uid
            and stat.S_IMODE(s.st_mode)==0o600
            and file_digest(path)==(size,digest),"ROOT_SPOOL_FILE_MISMATCH")

def stage_to_root_spool(apk,manifest,proof):
    spool_stat=SPOOL.lstat()
    require(stat.S_ISDIR(spool_stat.st_mode) and spool_stat.st_uid!=0
            and stat.S_IMODE(spool_stat.st_mode)==0o700,"ROOT_SPOOL_DIRECTORY")
    uid,gid=spool_stat.st_uid,spool_stat.st_gid
    folder=SPOOL/f"a1-{CODE}-{SHA}"
    sources=[
        (apk,APK_NAME,SIZE,SHA),
        (manifest,"manifest.json",None,None),
        (proof,"BUILD-PROVENANCE.json",None,None)]
    if folder.exists() or folder.is_symlink():
        s=folder.lstat()
        require(stat.S_ISDIR(s.st_mode) and s.st_uid==uid
                and stat.S_IMODE(s.st_mode)==0o700,"EXISTING_ROOT_SPOOL_FOLDER")
        for source,name,size,digest in sources:
            expected=file_digest(source)
            if size is not None:
                require(expected==(size,digest),"LOCAL_APK_MISMATCH")
            validate_file(folder/name,uid,expected[0],expected[1])
    else:
        require(sum(1 for _ in SPOOL.iterdir())<16,"ROOT_SPOOL_CAPACITY")
        temp=Path(tempfile.mkdtemp(prefix=".incoming-a1-497-",dir=str(SPOOL)))
        try:
            for source,name,size,digest in sources:
                expected=file_digest(source)
                if size is not None:
                    require(expected==(size,digest),"LOCAL_APK_MISMATCH")
                target=temp/name
                with source.open("rb") as inp,target.open("xb") as out:
                    shutil.copyfileobj(inp,out,1024*1024)
                    out.flush()
                    os.fsync(out.fileno())
                os.chown(target,uid,gid)
                os.chmod(target,0o600)
                validate_file(target,uid,expected[0],expected[1])
            os.chown(temp,uid,gid)
            os.chmod(temp,0o700)
            os.rename(temp,folder)
            fd=os.open(SPOOL,os.O_RDONLY|os.O_DIRECTORY)
            try:
                os.fsync(fd)
            finally:
                os.close(fd)
        finally:
            if temp.exists():
                shutil.rmtree(temp)

verify_run(BUILD_RUN,BUILD_SHA,
           ".github/workflows/android-a1-497-owner-private.yml")
verify_run(VERIFY_RUN,VERIFY_SHA,
           ".github/workflows/android-a1-497-owner-stage.yml")
verify_run(APPROVAL_RUN,APPROVAL_SHA,
           ".github/workflows/android-a1-497-protected-promotion.yml",APPROVAL_BRANCH)
verify_artifact(BUILD_ARTIFACT,BUILD_ARTIFACT_NAME,BUILD_ARTIFACT_SIZE,
                BUILD_ARTIFACT_DIGEST,BUILD_RUN,BUILD_SHA)
verify_artifact(VERIFY_ARTIFACT,VERIFY_ARTIFACT_NAME,VERIFY_ARTIFACT_SIZE,
                VERIFY_ARTIFACT_DIGEST,VERIFY_RUN,VERIFY_SHA)

with tempfile.TemporaryDirectory(prefix="celikom-a1-497-root-import-") as directory:
    temp=Path(directory)
    build_zip=temp/"build.zip"
    verify_zip=temp/"verify.zip"
    apk=temp/APK_NAME
    proof=temp/"BUILD-PROVENANCE.json"
    manifest=temp/"a1-stable-UNPUBLISHED.json"
    download_artifact(BUILD_ARTIFACT,build_zip,BUILD_ARTIFACT_SIZE,BUILD_ARTIFACT_DIGEST)
    download_artifact(VERIFY_ARTIFACT,verify_zip,VERIFY_ARTIFACT_SIZE,VERIFY_ARTIFACT_DIGEST)
    extract_member(build_zip,APK_NAME,apk,SIZE)
    extract_member(build_zip,"BUILD-PROVENANCE.json",proof,16384)
    extract_member(verify_zip,"a1-stable-UNPUBLISHED.json",manifest,16384)

    m=json.loads(manifest.read_text(encoding="utf-8"))
    p=json.loads(proof.read_text(encoding="utf-8"))
    require(type(m) is dict and m.get("versionCode")==CODE
            and m.get("versionName")=="100.13" and m.get("sizeBytes")==SIZE
            and m.get("apkSha256")==SHA and m.get("packageName")=="pro.celikom.yandex.nativeclonelab"
            and m.get("signerSha256")==CERT and m.get("channel")=="stable"
            and m.get("enabled") is True
            and m.get("apkUrl")==f"https://celikom.com/releases/android/a1/{CODE}-{SHA}.apk",
            "UNPUBLISHED_MANIFEST_IDENTITY")
    require(type(p) is dict and p.get("schema")==1 and p.get("distribution_only") is True
            and p.get("source_repository")==REPO and p.get("source_branch")=="main"
            and p.get("source_commit")==BUILD_SHA and p.get("workflow_run_id")==BUILD_RUN
            and p.get("source_version_code")==str(CODE) and p.get("apk")==APK_NAME
            and p.get("apk_sha256")==SHA and p.get("apk_size")==SIZE
            and p.get("owner_signer_verified") is True and p.get("owner_signer_sha256")==CERT
            and p.get("install_mode")=="UPDATE_EXISTING" and p.get("product_release") is False,
            "BUILD_PROVENANCE_IDENTITY")
    require(file_digest(apk)==(SIZE,SHA),"OWNER_APK_EXACT_SHA")
    stage_to_root_spool(apk,manifest,proof)

print("A1_497_ROOT_IMPORT_SPOOL_READY",CODE,SHA)
PY

/usr/bin/python3 "$CONSUMER"

/usr/bin/python3 - <<'PY'
import hashlib
import json
from pathlib import Path
import stat

CODE=24025641
SHA="829b8e0bceeb6a0bad9571011eb0c9591bf8fc2f6784cfb07464bf406878aef2"
SIZE=72552486
RUN=51413756255
SOURCE="77abdefe0839a0ab53e1c996956705ce16a2e8eb"
PRIVATE=Path("/srv/celikom-releases/private/android-a1")
PUBLIC=Path("/srv/celikom-releases/public/android-a1-stable")
SPOOL=Path("/srv/celikom/ci-runner/runner/celikom-a1-497-spool")

def require(ok,reason):
    if not ok: raise RuntimeError("A1_512_POST_PUBLICATION_"+reason)

def digest(path):
    s=path.lstat()
    require(stat.S_ISREG(s.st_mode) and s.st_uid==0
            and not s.st_mode&0o022,"UNSAFE_ROOT_FILE")
    h=hashlib.sha256()
    with path.open("rb") as stream:
        while part:=stream.read(1024*1024):
            h.update(part)
    return s.st_size,h.hexdigest()

accepted=json.loads((PUBLIC/"accepted.json").read_text())
require(accepted.get("schema")==1 and accepted.get("channel")=="stable"
        and accepted.get("https_verified") is True and accepted.get("versionCode")==CODE
        and accepted.get("versionName")=="100.13" and accepted.get("sha256")==SHA
        and accepted.get("sizeBytes")==SIZE and accepted.get("sourceRun")==RUN,
        "ACCEPTED_RECEIPT_IDENTITY")
receipt=json.loads((SPOOL/"receipts"/f"a1-{CODE}-{SHA}.json").read_text())
require(receipt.get("channel")=="owner-only" and receipt.get("https_verified") is True
        and receipt.get("version_code")==CODE and receipt.get("sha256")==SHA
        and receipt.get("size")==SIZE and receipt.get("source_run")==RUN
        and receipt.get("source_commit")==SOURCE,"ROOT_OWNER_RECEIPT_IDENTITY")
private_manifest=(PRIVATE/f"manifest-{CODE}-{SHA}.json").read_bytes()
private_data=json.loads(private_manifest)
require(private_data.get("versionCode")==CODE and private_data.get("apkSha256")==SHA,
        "PRIVATE_MANIFEST_IDENTITY")
feed=PUBLIC/"a1-stable.json"
require(feed.read_bytes()==private_manifest,"PUBLIC_FEED_BYTES")
for path in [
    PUBLIC/"versions"/f"{CODE}-{SHA}.apk",
    PUBLIC/"CELIKOM-Android-stable.apk"]:
    require(digest(path)==(SIZE,SHA),"PUBLIC_APK_SHA_OR_SIZE")
print("A1_512_10013_ROOT_PRIVATE_RECEIPT_PUBLIC_FEED_AND_APK_VERIFIED")
PY

/usr/bin/systemctl start "$TIMER"
[[ "$(/usr/bin/systemctl is-active "$TIMER")" == active ]]
trap - EXIT
echo A1_512_10013_ROOT_PUBLICATION_AND_TIMER_RESTORE_COMPLETE

# A1-512 root import bridge: exact owner artifacts are pinned above; no rebuild.
