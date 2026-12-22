#!/bin/bash
# A1_497_GH_API_READONLY_APPROVAL_BRIDGE
set -Eeuo pipefail
umask 077
[[ "$(id -u)" == 0 ]]
[[ -n "\${CELIKOM_A1_GH_READ_TOKEN:-}" ]]
if python3 - <<'PYAPPROVAL'
import hashlib,json,os,stat,subprocess,sys,time,urllib.request
from pathlib import Path

TOKEN=os.environ.get("CELIKOM_A1_GH_READ_TOKEN","")
REPO="manufact-test/nomusic"
API="https://api.github.com/repos/"+REPO
MIRROR=Path("/home/celikom-mirror/github-mirror.git")
CONSUMER=Path("/usr/local/lib/celikom-android-a1/consumer.py")
PUBLIC=Path("/srv/celikom-releases/public/android-a1-stable")
SPOOL=Path("/srv/celikom/ci-runner/runner/celikom-a1-497-spool")
CODE=24025637
SHA="2a6d3420c6550983b5692f8e44c09dbb229159c9990a905af3e58a9bdb629a4d"
SIZE=72540198
SOURCE_RUN=51172883143
SOURCE_COMMIT="64cc5fe4ddd76fa0c114756efdc78d6f1ab95464"
APPROVAL_RUN=51186580015
APPROVAL_BRANCH="feature/android-main-update-center-20261220"
ROOT_CONSUMER_SHA="ca6210d3700b5c35a7ecf4387a15f07bcc207b10c32a0941aa16e151902f0626"
APPROVAL_PATH=".github/release/android-a1-customer-stable.json"
TIMER="celikom-android-a1-497.timer"
SERVICE="celikom-android-a1-497.service"

def need(ok,reason):
    if not ok:
        raise RuntimeError("A1_497_ROOT_PROMOTION_"+reason)

def command(args,env=None,timeout=30):
    return subprocess.run(args,capture_output=True,text=True,timeout=timeout,env=env)

def api_json(path):
    url=API+path
    req=urllib.request.Request(url,headers={
        "Authorization":"Bearer "+TOKEN,
        "Accept":"application/vnd.github+json",
        "X-GitHub-Api-Version":"2022-11-28",
        "User-Agent":"CELIKOM-A1-497-Owner-Approved-Root-Promotion"})
    with urllib.request.urlopen(req,timeout=45) as response:
        need(response.status==200 and response.geturl()==url,"GITHUB_API_RESPONSE")
        raw=response.read(2_000_001)
    need(len(raw)<=2_000_000,"GITHUB_API_OVERSIZE")
    return json.loads(raw)

need(16<=len(TOKEN)<=2048 and all(33<=ord(c)<=126 for c in TOKEN),"TOKEN_FORMAT")

# Refresh the private mirror from the exact current GitHub main before reading
# the approved marker. Never write the approval into the mirror or repository.
main_ref=api_json("/git/ref/heads/main")
expected_main=(main_ref.get("object") or {}).get("sha")
need(isinstance(expected_main,str) and len(expected_main)==40,"GITHUB_MAIN_REF")
clean_env=os.environ.copy()
clean_env.pop("CELIKOM_A1_GH_READ_TOKEN",None)
sync=command(["/usr/bin/systemctl","start","celikom-mirror-sync.service"],clean_env,240)
need(sync.returncode==0,"MIRROR_SYNC_FAILED")
mirror=command([
    "/usr/bin/git","-c","safe.directory="+str(MIRROR),
    "--git-dir="+str(MIRROR),"rev-parse","refs/heads/main"],clean_env,30)
need(mirror.returncode==0 and mirror.stdout.strip()==expected_main,"MIRROR_MAIN_NOT_CURRENT")

marker=subprocess.run([
    "/usr/bin/git","-c","safe.directory="+str(MIRROR),
    "--git-dir="+str(MIRROR),"show","refs/heads/main:"+APPROVAL_PATH],
    capture_output=True,check=True,timeout=30,env=clean_env).stdout
need(len(marker)<=4096,"APPROVAL_MARKER_OVERSIZE")
approval=json.loads(marker)
need(type(approval) is dict and set(approval)=={"schema","channel","approved"}
     and approval.get("schema")==1 and approval.get("channel")=="stable",
     "APPROVAL_MARKER_SCHEMA")
a=approval.get("approved")
if a is None:
    print("A1_497_NO_OWNER_APPROVAL_YET_ROOT_PROMOTION_NOT_STARTED")
    raise SystemExit(42)
need(type(a) is dict and set(a)=={
    "version_code","sha256","source_run","approval_run","owner_accepted"}
    and a=={
        "version_code":CODE,"sha256":SHA,"source_run":SOURCE_RUN,
        "approval_run":APPROVAL_RUN,"owner_accepted":True},
    "APPROVAL_MARKER_CANDIDATE_MISMATCH")

# Pin the already-installed root consumer. Do not install or modify it here.
consumer_info=CONSUMER.lstat()
need(stat.S_ISREG(consumer_info.st_mode) and consumer_info.st_uid==0
     and stat.S_IMODE(consumer_info.st_mode)==0o644,"ROOT_CONSUMER_IDENTITY")
consumer_hash=hashlib.sha256(CONSUMER.read_bytes()).hexdigest()
need(consumer_hash==ROOT_CONSUMER_SHA,"ROOT_CONSUMER_HASH")

# Require the independent root-owned HTTPS receipt from the earlier staging run.
receipt_path=SPOOL/"receipts"/f"a1-{CODE}-{SHA}.json"
receipt_info=receipt_path.lstat()
need(stat.S_ISREG(receipt_info.st_mode) and receipt_info.st_uid==0
     and stat.S_IMODE(receipt_info.st_mode)==0o644,"ROOT_RECEIPT_IDENTITY")
receipt=json.loads(receipt_path.read_text())
need(receipt=={
    "schema":1,"channel":"owner-only","https_verified":True,
    "version_code":CODE,"sha256":SHA,"size":SIZE,
    "source_run":SOURCE_RUN,"source_commit":SOURCE_COMMIT},
    "ROOT_RECEIPT_CONTENT")

# Verify the exact approval event before invoking the root publisher.
run=api_json("/actions/runs/"+str(APPROVAL_RUN))
need(run.get("status")=="completed" and run.get("conclusion")=="success"
     and run.get("head_repository",{}).get("full_name")==REPO
     and run.get("head_branch")==APPROVAL_BRANCH
     and run.get("path","").split("@")[0]==
        ".github/workflows/android-a1-497-protected-promotion.yml"
     and run.get("event")=="push","APPROVAL_RUN_IDENTITY")
events=api_json("/actions/runs/"+str(APPROVAL_RUN)+"/approvals")
need(type(events) is list and any(
    item.get("state")=="approved"
    and (item.get("user") or {}).get("login")=="manufact-test"
    and any(env.get("name")=="android-stable-production"
            for env in item.get("environments",[]))
    for item in events),"OWNER_APPROVAL_EVENT_MISSING")

# The timer must be restored after the one authenticated invocation. Stop only
# future timer ticks, wait for an in-flight no-token run to release its lock,
# then invoke the already-installed root consumer directly with the transient
# token in process memory. No token is written to disk or logged.
timer_state=command(["/usr/bin/systemctl","is-active",TIMER],clean_env,30)
need(timer_state.stdout.strip()=="active","ROOT_TIMER_NOT_ACTIVE")
stop=command(["/usr/bin/systemctl","stop",TIMER],clean_env,30)
need(stop.returncode==0,"ROOT_TIMER_STOP_FAILED")
try:
    service_state="unknown"
    for _ in range(180):
        status=command(["/usr/bin/systemctl","is-active",SERVICE],clean_env,30)
        service_state=status.stdout.strip()
        if service_state not in ("active","activating","deactivating","reloading"):
            break
        time.sleep(1)
    need(service_state not in ("active","activating","deactivating","reloading"),
         "ROOT_SERVICE_DID_NOT_QUIESCE")

    env=os.environ.copy()
    result=subprocess.run(
        ["/usr/bin/python3",str(CONSUMER)],
        capture_output=True,text=True,timeout=720,env=env)
    if result.stdout:
        print(result.stdout.rstrip())
    if result.stderr:
        print("A1_497_ROOT_CONSUMER_STDERR")
        print(result.stderr.rstrip(),file=sys.stderr)
    need(result.returncode==0,"ROOT_CONSUMER_EXIT")

    accepted=json.loads((PUBLIC/"accepted.json").read_text())
    stable=json.loads((PUBLIC/"a1-stable.json").read_text())
    need(accepted.get("versionCode")==CODE and accepted.get("sha256")==SHA
         and accepted.get("https_verified") is True,"PUBLIC_ACCEPTED_RECEIPT")
    need(stable.get("versionCode")==CODE and stable.get("apkSha256")==SHA
         and stable.get("versionName")=="100.9"
         and stable.get("channel")=="stable","PUBLIC_STABLE_MANIFEST")
    public_apk=PUBLIC/"versions"/f"{CODE}-{SHA}.apk"
    apk_info=public_apk.lstat()
    need(stat.S_ISREG(apk_info.st_mode) and apk_info.st_uid==0
         and stat.S_IMODE(apk_info.st_mode)==0o644
         and apk_info.st_size==SIZE,"PUBLIC_APK_IDENTITY")
    h=hashlib.sha256()
    with public_apk.open("rb") as stream:
        while part:=stream.read(1024*1024):
            h.update(part)
    need(h.hexdigest()==SHA,"PUBLIC_APK_SHA256")

    feed_url="https://celikom.com/updates/android/a1-stable.json"
    request=urllib.request.Request(feed_url,headers={
        "Accept-Encoding":"identity","User-Agent":"CELIKOM-A1-497-PostPublish-Check"})
    with urllib.request.urlopen(request,timeout=45) as response:
        need(response.status==200 and response.geturl()==feed_url,"PUBLIC_FEED_HTTPS")
        feed_raw=response.read(16385)
    need(len(feed_raw)<=16384,"PUBLIC_FEED_OVERSIZE")
    feed=json.loads(feed_raw)
    need(feed.get("versionCode")==CODE and feed.get("apkSha256")==SHA
         and feed.get("channel")=="stable","PUBLIC_FEED_CONTENT")
    print("A1_497_ROOT_PUBLICATION_COMPLETE",CODE,SHA)
    print("A1_497_PUBLIC_HTTPS_FEED_VERIFIED",feed_url)
finally:
    restart=command(["/usr/bin/systemctl","start",TIMER],clean_env,30)
    need(restart.returncode==0,"ROOT_TIMER_RESTART_FAILED")
    restored=command(["/usr/bin/systemctl","is-active",TIMER],clean_env,30)
    need(restored.stdout.strip()=="active","ROOT_TIMER_RESTORE_FAILED")
    print("A1_497_ROOT_TIMER_RESTORED_ACTIVE")
PYAPPROVAL
then
  exit 0
else
  promotion_rc=$?
  [[ "$promotion_rc" -eq 42 ]] || exit "$promotion_rc"
fi

python3 - <<'PYROOT'
import hashlib
import json
import os
from pathlib import Path
import re
import shutil
import stat
import subprocess
import tempfile
import urllib.error
import urllib.request
import zipfile

REPO="manufact-test/nomusic"
API="https://api.github.com/repos/"+REPO
TOKEN=os.environ["CELIKOM_A1_GH_READ_TOKEN"]
BUILD_RUN=51172883143
VERIFY_RUN=51174581790
SOURCE="64cc5fe4ddd76fa0c114756efdc78d6f1ab95464"
VERIFY_COMMIT="05403ac5b54a643f03c18f696f76144adc40f987"
CODE=24025637
APK_NAME="CELIKOM-A1-497-24025637-UPDATE-CENTER-OWNER-CANDIDATE.apk"
APK_SHA="2a6d3420c6550983b5692f8e44c09dbb229159c9990a905af3e58a9bdb629a4d"
APK_SIZE=72540198
CERT="048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf"
PKG="pro.celikom.yandex.nativeclonelab"
BUILD_ARTIFACT=17594918142
BUILD_ARTIFACT_NAME="celikom-a1-497-24025637-update-center-owner-test-private"
BUILD_ARTIFACT_SIZE=52661012
BUILD_ARTIFACT_SHA="8c7e475620055334d917057a81fa99304d3801568421e0b08917245d4f5ea8e4"
VERIFY_ARTIFACT=17596247528
VERIFY_ARTIFACT_NAME="celikom-a1-497-24025637-exact-unpublished-ota-metadata"
VERIFY_ARTIFACT_SIZE=465
VERIFY_ARTIFACT_SHA="02c28448ced9290643bb136c4fbc4d648e9fc62f0c6c440171a794a2db581999"
ROOT_CONSUMER_SHA="ca6210d3700b5c35a7ecf4387a15f07bcc207b10c32a0941aa16e151902f0626"
SPOOL=Path("/srv/celikom/ci-runner/runner/celikom-a1-497-spool")
RECEIPTS=SPOOL/"receipts"
MIRROR=Path("/home/celikom-mirror/github-mirror.git")
CONSUMER=Path("/usr/local/lib/celikom-android-a1/consumer.py")
OWNER=Path("/srv/celikom-releases/owner-downloads")
PRIVATE=Path("/srv/celikom-releases/private/android-a1")
PUBLIC=Path("/srv/celikom-releases/public/android-a1-stable")
ROOT_APPROVAL=".github/release/android-a1-customer-stable.json"

def need(ok,why):
    if not ok:
        raise RuntimeError("A1_497_ROOT_TRANSFER_"+why)

def api_json(path):
    url=API+path
    req=urllib.request.Request(url,headers={
        "Authorization":"Bearer "+TOKEN,
        "Accept":"application/vnd.github+json",
        "X-GitHub-Api-Version":"2022-11-28",
        "User-Agent":"CELIKOM-A1-497-Root-Artifact-Importer"
    })
    with urllib.request.urlopen(req,timeout=45) as response:
        need(response.status==200 and response.geturl()==url,"GITHUB_API_RESPONSE")
        raw=response.read(2_000_001)
    need(len(raw)<=2_000_000,"GITHUB_API_OVERSIZE")
    return json.loads(raw)

class NoRedirect(urllib.request.HTTPRedirectHandler):
    def redirect_request(self,*unused):
        return None

def download_artifact(artifact_id,run_id,name,size,digest,directory):
    meta=api_json("/actions/artifacts/"+str(artifact_id))
    need(meta.get("id")==artifact_id and meta.get("name")==name
         and meta.get("size_in_bytes")==size and meta.get("digest")=="sha256:"+digest
         and meta.get("expired") is False,"ARTIFACT_METADATA")
    workflow=meta.get("workflow_run") or {}
    need(workflow.get("id")==run_id,"ARTIFACT_RUN_BINDING")
    url=API+"/actions/artifacts/"+str(artifact_id)+"/zip"
    req=urllib.request.Request(url,headers={
        "Authorization":"Bearer "+TOKEN,
        "Accept":"application/vnd.github+json",
        "X-GitHub-Api-Version":"2022-11-28",
        "User-Agent":"CELIKOM-A1-497-Root-Artifact-Importer"
    })
    opener=urllib.request.build_opener(NoRedirect())
    location=None
    try:
        with opener.open(req,timeout=45) as response:
            need(response.status==200 and response.geturl()==url,"ARTIFACT_DOWNLOAD_RESPONSE")
            source=response
            target=directory/(str(artifact_id)+".zip")
            h=hashlib.sha256()
            count=0
            with target.open("xb") as output:
                while chunk:=source.read(1024*1024):
                    count+=len(chunk)
                    need(count<=size,"ARTIFACT_ZIP_OVERSIZE")
                    h.update(chunk)
                    output.write(chunk)
                output.flush()
                os.fsync(output.fileno())
            need(count==size and h.hexdigest()==digest,"ARTIFACT_ZIP_DIGEST")
            return target
    except urllib.error.HTTPError as error:
        need(error.code in (302,303),"ARTIFACT_REDIRECT_STATUS")
        location=error.headers.get("Location")
    need(type(location) is str and location.startswith("https://"),"ARTIFACT_REDIRECT_URL")
    # The short-lived GitHub token is deliberately NOT forwarded to the signed
    # cross-host artifact URL.
    target=directory/(str(artifact_id)+".zip")
    request=urllib.request.Request(location,headers={
        "User-Agent":"CELIKOM-A1-497-Root-Artifact-Importer",
        "Accept-Encoding":"identity"
    })
    h=hashlib.sha256()
    count=0
    with urllib.request.urlopen(request,timeout=240) as response,target.open("xb") as output:
        need(response.status==200,"SIGNED_ARTIFACT_URL_STATUS")
        while chunk:=response.read(1024*1024):
            count+=len(chunk)
            need(count<=size,"ARTIFACT_ZIP_OVERSIZE")
            h.update(chunk)
            output.write(chunk)
        output.flush()
        os.fsync(output.fileno())
    need(count==size and h.hexdigest()==digest,"ARTIFACT_ZIP_DIGEST")
    return target

def run_identity(run_id,branch,sha,path):
    run=api_json("/actions/runs/"+str(run_id))
    need(run.get("id")==run_id and run.get("status")=="completed"
         and run.get("conclusion")=="success"
         and run.get("head_repository",{}).get("full_name")==REPO
         and run.get("head_branch")==branch and run.get("head_sha")==sha
         and run.get("path","").split("@")[0]==path
         and run.get("run_attempt")==1,"WORKFLOW_RUN_IDENTITY")
    return run

def zip_entries(path,expected_names):
    with zipfile.ZipFile(path,"r") as archive:
        infos=archive.infolist()
        names=[i.filename for i in infos]
        need(len(names)==len(set(names)) and set(names)==set(expected_names),"ARTIFACT_ZIP_MEMBERS")
        result={}
        for info in infos:
            need(not info.is_dir() and "/" not in info.filename and "\\" not in info.filename
                 and ".." not in info.filename,"ARTIFACT_ZIP_PATH")
            mode=(info.external_attr>>16)&0o170000
            need(mode in (0,stat.S_IFREG),"ARTIFACT_ZIP_FILE_TYPE")
            if info.filename.endswith(".apk"):
                need(info.file_size==APK_SIZE,"ARTIFACT_APK_ZIP_SIZE")
                fd,name=tempfile.mkstemp(prefix="a1-1009-",suffix=".apk",dir="/root")
                os.close(fd)
                target=Path(name)
                h=hashlib.sha256()
                count=0
                with archive.open(info,"r") as source,target.open("wb") as output:
                    while chunk:=source.read(1024*1024):
                        count+=len(chunk)
                        need(count<=APK_SIZE,"ARTIFACT_APK_OVERSIZE")
                        h.update(chunk)
                        output.write(chunk)
                    output.flush()
                    os.fsync(output.fileno())
                need(count==APK_SIZE and h.hexdigest()==APK_SHA,"ARTIFACT_APK_SHA")
                os.chmod(target,0o600)
                result[info.filename]=target
            else:
                limit=100_000
                need(info.file_size<=limit,"ARTIFACT_METADATA_SIZE")
                result[info.filename]=archive.read(info)
        return result

def git_show(path):
    result=subprocess.run([
        "/usr/bin/git","-c","safe.directory="+str(MIRROR),
        "--git-dir="+str(MIRROR),"show","refs/heads/main:"+path
    ],capture_output=True,check=True,timeout=35)
    return result.stdout

need(16<=len(TOKEN)<=2048 and all(33<=ord(c)<=126 for c in TOKEN),"TOKEN_FORMAT")
build=run_identity(BUILD_RUN,"main",SOURCE,
    ".github/workflows/android-a1-497-owner-private.yml")
verify=run_identity(VERIFY_RUN,"main",VERIFY_COMMIT,
    ".github/workflows/android-a1-497-owner-stage.yml")
need(build.get("event")=="push" and verify.get("event")=="push","RUN_EVENT")

with tempfile.TemporaryDirectory(prefix="celikom-a1-497-1009-root-",dir="/root") as temp_name:
    temp=Path(temp_name)
    build_zip=download_artifact(BUILD_ARTIFACT,BUILD_RUN,BUILD_ARTIFACT_NAME,
        BUILD_ARTIFACT_SIZE,BUILD_ARTIFACT_SHA,temp)
    verify_zip=download_artifact(VERIFY_ARTIFACT,VERIFY_RUN,VERIFY_ARTIFACT_NAME,
        VERIFY_ARTIFACT_SIZE,VERIFY_ARTIFACT_SHA,temp)
    build_files=zip_entries(build_zip,{
        "A1-497-EXACT-SCOPE-PROOF.json",APK_NAME,"BUILD-PROVENANCE.json",
        "README-A1-405-RU.txt","SHA256SUMS.txt"
    })
    verify_files=zip_entries(verify_zip,{"a1-stable-UNPUBLISHED.json"})
    proof=json.loads(build_files["A1-497-EXACT-SCOPE-PROOF.json"])
    provenance=json.loads(build_files["BUILD-PROVENANCE.json"])
    manifest=json.loads(verify_files["a1-stable-UNPUBLISHED.json"])
    need(proof.get("schema")==1 and proof.get("status")=="PASS"
         and proof.get("source")==SOURCE and proof.get("candidate_versionCode")==CODE
         and proof.get("accepted_source_versionCode")==24025620,
         "EXACT_SCOPE_PROOF")
    need(provenance.get("schema")==1 and provenance.get("distribution_only") is True
         and provenance.get("product_release") is False
         and provenance.get("source_repository")==REPO
         and provenance.get("source_branch")=="main"
         and provenance.get("source_commit")==SOURCE
         and provenance.get("workflow_run_id")==BUILD_RUN
         and provenance.get("workflow_run_attempt")==1
         and provenance.get("apk")==APK_NAME
         and provenance.get("apk_sha256")==APK_SHA
         and provenance.get("apk_size")==APK_SIZE
         and provenance.get("owner_signer_verified") is True
         and provenance.get("owner_signer_sha256")==CERT
         and provenance.get("package_name")==PKG
         and provenance.get("install_mode")=="UPDATE_EXISTING"
         and provenance.get("version_code")==str(CODE)
         and provenance.get("source_version_code")==str(CODE),
         "BUILD_PROVENANCE")
    need(manifest.get("schemaVersion")==1 and manifest.get("enabled") is True
         and manifest.get("channel")=="stable"
         and manifest.get("packageName")==PKG
         and manifest.get("signerSha256")==CERT
         and manifest.get("versionCode")==CODE and manifest.get("versionName")=="100.9"
         and manifest.get("sizeBytes")==APK_SIZE and manifest.get("apkSha256")==APK_SHA
         and manifest.get("minSdk")==28
         and manifest.get("apkUrl")==f"https://celikom.com/releases/android/a1/{CODE}-{APK_SHA}.apk",
         "VERIFIED_MANIFEST")
    sums=build_files["SHA256SUMS.txt"].decode("utf-8").splitlines()
    need(any(line.startswith(APK_SHA+"  ") for line in sums),"BUILD_SHA256SUMS")
    apk=build_files[APK_NAME]
    need(apk.is_file() and apk.stat().st_size==APK_SIZE,"APK_TEMP_FILE")
    main_ref=api_json("/git/ref/heads/main")
    expected_main=(main_ref.get("object") or {}).get("sha")
    need(re.fullmatch(r"[a-f0-9]{40}",str(expected_main)) is not None,
         "GITHUB_MAIN_REF_INVALID")
    sync_env=os.environ.copy()
    sync_env.pop("CELIKOM_A1_GH_READ_TOKEN",None)
    sync=subprocess.run(["/usr/bin/systemctl","start","celikom-mirror-sync.service"],
        capture_output=True,text=True,timeout=240,env=sync_env)
    need(sync.returncode==0,"MIRROR_SYNC_FAILED")
    mirror_head=subprocess.run([
        "/usr/bin/git","-c","safe.directory="+str(MIRROR),
        "--git-dir="+str(MIRROR),"rev-parse","refs/heads/main"
    ],capture_output=True,text=True,timeout=30,env=sync_env)
    need(mirror_head.returncode==0 and mirror_head.stdout.strip()==expected_main,
         "MIRROR_MAIN_NOT_CURRENT")
    print("A1_497_ROOT_GITHUB_MIRROR_SYNCED",expected_main)

    approval=json.loads(git_show(ROOT_APPROVAL))
    need(approval.get("schema")==1 and approval.get("channel")=="stable"
         and approval.get("approved") is None,"OLD_APPROVAL_MARKER_NOT_RETIRED")
    consumer_source=git_show(".github/scripts/floki-a1-497-release-root.py")
    consumer_sha=hashlib.sha256(consumer_source).hexdigest()
    need(consumer_sha==ROOT_CONSUMER_SHA
         and b'BASELINE_VERSION_CODE=24025630' in consumer_source
         and b'MIN_PROMOTION_VERSION_CODE=24025637' in consumer_source
         and b'APPROVAL_BRANCH="feature/android-main-update-center-20261220"' in consumer_source,
         "ROOT_CONSUMER_SOURCE_IDENTITY")
    compile(consumer_source.decode("utf-8"),str(CONSUMER),"exec")
    old_info=CONSUMER.lstat()
    need(stat.S_ISREG(old_info.st_mode) and old_info.st_uid==0
         and stat.S_IMODE(old_info.st_mode)==0o644,"INSTALLED_CONSUMER_IDENTITY")
    backup=Path("/root/celikom-a1-497-consumer.py.pre-1009")
    if not backup.exists():
        backup.write_bytes(CONSUMER.read_bytes())
        os.chown(backup,0,0)
        os.chmod(backup,0o600)
    else:
        bs=backup.lstat()
        need(stat.S_ISREG(bs.st_mode) and bs.st_uid==0
             and stat.S_IMODE(bs.st_mode)==0o600,"CONSUMER_BACKUP_IDENTITY")
    fd,temporary=tempfile.mkstemp(prefix=".consumer-1009-",dir=CONSUMER.parent)
    try:
        with os.fdopen(fd,"wb") as output:
            output.write(consumer_source)
            output.flush()
            os.fsync(output.fileno())
        os.chown(temporary,0,0)
        os.chmod(temporary,0o644)
        os.replace(temporary,CONSUMER)
    finally:
        if os.path.lexists(temporary):
            os.unlink(temporary)
    need(hashlib.sha256(CONSUMER.read_bytes()).hexdigest()==ROOT_CONSUMER_SHA,
         "ROOT_CONSUMER_INSTALL_SHA")

    spool_info=SPOOL.lstat()
    need(stat.S_ISDIR(spool_info.st_mode) and spool_info.st_uid!=0
         and stat.S_IMODE(spool_info.st_mode)==0o700,"ROOT_SPOOL_IDENTITY")
    runner_uid,runner_gid=spool_info.st_uid,spool_info.st_gid
    directory_info=RECEIPTS.lstat()
    need(stat.S_ISDIR(directory_info.st_mode) and directory_info.st_uid==0
         and stat.S_IMODE(directory_info.st_mode)==0o755,"ROOT_RECEIPT_DIRECTORY")
    label=f"a1-{CODE}-{APK_SHA}"
    destination=SPOOL/label
    if destination.exists() or destination.is_symlink():
        need(destination.is_dir() and not destination.is_symlink(),"EXISTING_ROOT_SPOOL")
        for filename,expected in [
            (APK_NAME,apk.read_bytes()),
            ("manifest.json",json.dumps(manifest,ensure_ascii=False,sort_keys=True,separators=(",",":")).encode()+b"\n"),
            ("BUILD-PROVENANCE.json",json.dumps(provenance,ensure_ascii=False,sort_keys=True,separators=(",",":")).encode()+b"\n")
        ]:
            target=destination/filename
            info=target.lstat()
            need(stat.S_ISREG(info.st_mode) and info.st_uid==runner_uid
                 and stat.S_IMODE(info.st_mode)==0o600
                 and hashlib.sha256(target.read_bytes()).digest()==hashlib.sha256(expected).digest(),
                 "EXISTING_ROOT_SPOOL_CONTENT")
    else:
        other=[p for p in SPOOL.iterdir() if p.name!="receipts"]
        for stale in other:
            match=re.fullmatch(r"a1-([0-9]{8})-([a-f0-9]{64})",stale.name)
            info=stale.lstat()
            need(match is not None and int(match.group(1))<24025626
                 and stat.S_ISDIR(info.st_mode) and info.st_uid==runner_uid
                 and stat.S_IMODE(info.st_mode)==0o700,
                 "ROOT_SPOOL_UNEXPECTED_MEMBER")
        incoming=Path(tempfile.mkdtemp(prefix=".incoming-1009-",dir=SPOOL))
        os.chown(incoming,runner_uid,runner_gid)
        os.chmod(incoming,0o700)
        try:
            files=[
                (APK_NAME,apk.read_bytes()),
                ("manifest.json",json.dumps(manifest,ensure_ascii=False,sort_keys=True,separators=(",",":")).encode()+b"\n"),
                ("BUILD-PROVENANCE.json",json.dumps(provenance,ensure_ascii=False,sort_keys=True,separators=(",",":")).encode()+b"\n")
            ]
            for filename,data in files:
                target=incoming/filename
                with target.open("xb") as output:
                    output.write(data)
                    output.flush()
                    os.fsync(output.fileno())
                os.chown(target,runner_uid,runner_gid)
                os.chmod(target,0o600)
            os.rename(incoming,destination)
            fd=os.open(SPOOL,os.O_RDONLY|os.O_DIRECTORY)
            try:
                os.fsync(fd)
            finally:
                os.close(fd)
        finally:
            if incoming.exists():
                shutil.rmtree(incoming)

env=os.environ.copy()
env.pop("CELIKOM_A1_GH_READ_TOKEN",None)
subprocess.run(["/usr/bin/systemctl","reset-failed","celikom-android-a1-497.service"],
    capture_output=True,text=True,timeout=30,env=env)
subprocess.run(["/usr/bin/systemctl","start","celikom-android-a1-497.service"],
    capture_output=True,text=True,timeout=700,check=True,env=env)
result=subprocess.run(["/usr/bin/systemctl","show","celikom-android-a1-497.service",
    "-p","Result","-p","ExecMainStatus","--no-pager"],
    capture_output=True,text=True,timeout=30,check=True,env=env)
need("Result=success" in result.stdout and "ExecMainStatus=0" in result.stdout,
     "ROOT_CONSUMER_SERVICE_RESULT")
receipt_path=RECEIPTS/f"a1-{CODE}-{APK_SHA}.json"
receipt_stat=receipt_path.lstat()
need(stat.S_ISREG(receipt_stat.st_mode) and receipt_stat.st_uid==0
     and stat.S_IMODE(receipt_stat.st_mode)==0o644,"ROOT_RECEIPT_FILE")
receipt=json.loads(receipt_path.read_text())
expected_receipt={
    "schema":1,"channel":"owner-only","https_verified":True,
    "version_code":CODE,"sha256":APK_SHA,"size":APK_SIZE,
    "source_run":BUILD_RUN,"source_commit":SOURCE
}
need(receipt==expected_receipt,"ROOT_RECEIPT_CONTENT")
owner_file=OWNER/f"CELIKOM-A1-owner-{CODE}-{APK_SHA}.apk"
owner_stat=owner_file.lstat()
need(stat.S_ISREG(owner_stat.st_mode) and owner_stat.st_uid==0
     and owner_stat.st_size==APK_SIZE
     and hashlib.sha256(owner_file.read_bytes()).hexdigest()==APK_SHA,
     "ROOT_OWNER_FILE")
stable=json.loads((PUBLIC/"a1-stable.json").read_text())
accepted=json.loads((PUBLIC/"accepted.json").read_text())
need(stable.get("versionCode")==24025636
     and stable.get("apkSha256")=="ab14ee520c002341129b7c2aff70c3c22e670a813f77a5282adefbc605d0254e"
     and accepted.get("versionCode")==24025636
     and accepted.get("sha256")=="ab14ee520c002341129b7c2aff70c3c22e670a813f77a5282adefbc605d0254e",
     "PUBLIC_STABLE_CHANGED_BEFORE_APPROVAL")
timer=subprocess.run(["/usr/bin/systemctl","is-active","celikom-android-a1-497.timer"],
    capture_output=True,text=True,timeout=30,check=True,env=env)
need(timer.stdout.strip()=="active","ROOT_TIMER_NOT_ACTIVE")
print("A1_497_ROOT_CONSUMER_UPDATED",ROOT_CONSUMER_SHA)
print("A1_497_ROOT_PRIVATE_OWNER_STAGED_HTTPS_VERIFIED",CODE,APK_SHA,APK_SIZE)
print("A1_497_ROOT_OWNER_HTTPS_RECEIPT_VERIFIED",receipt_path)
print("A1_497_PUBLIC_STABLE_UNCHANGED_BEFORE_OWNER_APPROVAL",stable["versionCode"])
print("A1_497_ROOT_TIMER_ACTIVE")
PYROOT
