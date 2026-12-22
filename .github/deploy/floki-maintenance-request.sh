#!/bin/bash
set -Eeuo pipefail
umask 077
# A1_497_GH_API_READONLY_APPROVAL_BRIDGE
python3 - <<'PY'
import importlib.util, json, os, pathlib, re, subprocess, sys, urllib.request

CODE=24025636
SHA="ab14ee520c002341129b7c2aff70c3c22e670a813f77a5282adefbc605d0254e"
SOURCE_RUN=51150593967
VERIFY_RUN=51152348121
SOURCE_COMMIT="fad7b5c33518dcec25516cfe242762e55b84e8de"
ROOT_BLOB="9a7c6ff180e7f26cf4eea6915a2db27e308cc6a3"
DEST=pathlib.Path("/usr/local/lib/celikom-android-a1/consumer.py")
PRIVATE=pathlib.Path("/srv/celikom-releases/private/android-a1")
PUBLIC=pathlib.Path("/srv/celikom-releases/public/android-a1-stable")
MIRROR=pathlib.Path("/home/celikom-mirror/github-mirror.git")
TOKEN=os.environ.get("CELIKOM_A1_GH_READ_TOKEN","")
def require(ok,why):
    if not ok: raise RuntimeError("A1_506_PREAPPROVAL_"+why)
require(16<=len(TOKEN)<=2048 and all(33<=ord(c)<=126 for c in TOKEN),"GITHUB_TOKEN_MISSING")

def gh(path):
    url="https://api.github.com/repos/manufact-test/nomusic"+path
    req=urllib.request.Request(url,headers={
        "Authorization":"Bearer "+TOKEN,
        "Accept":"application/vnd.github+json",
        "X-GitHub-Api-Version":"2022-11-28",
        "User-Agent":"CELIKOM-A1-506-Root-Preapproval-Audit"})
    with urllib.request.urlopen(req,timeout=30) as response:
        require(response.status==200 and response.geturl()==url,"GITHUB_API_RESPONSE")
        raw=response.read(32769)
    require(len(raw)<=32768,"GITHUB_API_OVERSIZE")
    return json.loads(raw)

for run_id,workflow in [
    (SOURCE_RUN,".github/workflows/android-a1-497-owner-private.yml"),
    (VERIFY_RUN,".github/workflows/android-a1-497-owner-stage.yml")]:
    run=gh("/actions/runs/"+str(run_id))
    require(run.get("status")=="completed" and run.get("conclusion")=="success","RUN_NOT_SUCCESS")
    require(run.get("head_repository",{}).get("full_name")=="manufact-test/nomusic"
            and run.get("head_branch")=="main" and run.get("path","").split("@")[0]==workflow,
            "RUN_IDENTITY")
    if run_id==SOURCE_RUN:
        require(run.get("head_sha")==SOURCE_COMMIT,"RUN_SOURCE_COMMIT")
    print("A1_506_PREAPPROVAL_GITHUB_RUN_PASS",run_id,flush=True)

subprocess.run(["/usr/bin/systemctl","start","celikom-mirror-sync.service"],
               check=True,timeout=240)
source=subprocess.run(["/usr/bin/git","-c","safe.directory="+str(MIRROR),
    "--git-dir="+str(MIRROR),"merge-base","--is-ancestor",SOURCE_COMMIT,"refs/heads/main"],
    capture_output=True,timeout=45)
require(source.returncode==0,"SOURCE_NOT_IN_MAIN_MIRROR")

st=DEST.lstat()
require(st.st_uid==0 and pathlib.Path(DEST).is_file() and not DEST.is_symlink()
        and not st.st_mode & 0o022,"ROOT_CONSUMER_UNSAFE")
data=DEST.read_bytes()
blob=__import__("hashlib").sha1(b"blob "+str(len(data)).encode()+bytes([0])+data).hexdigest()
require(blob==ROOT_BLOB,"ROOT_CONSUMER_BLOB_MISMATCH")
spec=importlib.util.spec_from_file_location("celikom_a1_root_consumer",DEST)
consumer=importlib.util.module_from_spec(spec)
spec.loader.exec_module(consumer)

accepted_path=PUBLIC/"accepted.json"
feed_path=PUBLIC/"a1-stable.json"
require(accepted_path.is_file() and feed_path.is_file(),"CURRENT_STABLE_MISSING")
accepted=json.loads(accepted_path.read_text(encoding="utf-8"))
feed=json.loads(feed_path.read_text(encoding="utf-8"))
require(accepted.get("channel")=="stable" and accepted.get("https_verified") is True
        and accepted.get("versionCode")==24025635
        and accepted.get("sha256")=="f1030468d0cf2bc1a7f0b7868f2ef94f156e1ac7ba0f5ba9818d7868ba0648c6",
        "CURRENT_STABLE_BASELINE_CHANGED")
require(feed.get("versionCode")==24025635
        and feed.get("apkSha256")=="f1030468d0cf2bc1a7f0b7868f2ef94f156e1ac7ba0f5ba9818d7868ba0648c6",
        "PUBLIC_FEED_BASELINE_CHANGED")

# Root-only import is safe before approval: current main marker is still 100.7,
# whose already accepted SHA is an idempotent no-op. This creates/verifies the
# new candidate's root-origin receipt without exposing or replacing public bytes.
subprocess.run([sys.executable,str(DEST)],check=True,timeout=780)

manifest_path=PRIVATE/f"manifest-{CODE}-{SHA}.json"
origin_path=PRIVATE/f"source-{CODE}-{SHA}.json"
apk_path=PRIVATE/"versions"/f"{CODE}-{SHA}.apk"
manifest,_=consumer.exact_json(manifest_path,0)
origin,_=consumer.exact_json(origin_path,0,4096)
require(manifest.get("versionCode")==CODE and manifest.get("versionName")=="100.8"
        and manifest.get("apkSha256")==SHA and manifest.get("channel")=="stable"
        and manifest.get("packageName")=="pro.celikom.yandex.nativeclonelab"
        and manifest.get("signerSha256")=="048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf",
        "ROOT_PRIVATE_MANIFEST")
require(origin.get("source_run")==SOURCE_RUN and origin.get("source_commit")==SOURCE_COMMIT
        and origin.get("version_code")==CODE and origin.get("sha256")==SHA,
        "ROOT_SOURCE_PROVENANCE")
consumer.verify_apk(apk_path,CODE,SHA,manifest["sizeBytes"])
consumer.verify_root_owner_receipt(manifest,origin)
require(not (PUBLIC/"accepted.json").exists() or
        json.loads((PUBLIC/"accepted.json").read_text())["versionCode"]==24025635,
        "UNAPPROVED_PUBLICATION_DETECTED")
require(json.loads(feed_path.read_text())["versionCode"]==24025635,
        "PUBLIC_FEED_CHANGED_BEFORE_APPROVAL")
print("A1_506_ROOT_1008_PREAPPROVAL_RECEIPT_SIGNER_PRIVATE_HTTPS_PASS",CODE,SHA,manifest["sizeBytes"],flush=True)
print("A1_506_NO_PUBLIC_STABLE_CHANGE_BEFORE_OWNER_APPROVAL",flush=True)
PY
