#!/bin/bash
# A1_497_GH_API_READONLY_APPROVAL_BRIDGE
# A1-507 EXACT OWNER-APPROVED CELIKOM 100.10 ROOT PROMOTION ONLY; NO REBUILD OR IMPORT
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
CODE=24025638
SHA="808d7b84b53ce374664bad356ac7ea98adf359033b22fdfbf3a860bbbbf8ce08"
SIZE=72540198
SOURCE_RUN=51194056925
SOURCE_COMMIT="9b315242449eef9e60612139444c86eaab026708"
APPROVAL_RUN=51196189598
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
         and stable.get("versionName")=="100.10"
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

