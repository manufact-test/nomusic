#!/bin/bash
set -Eeuo pipefail
umask 077
# A1_497_GH_API_READONLY_APPROVAL_BRIDGE
python3 - <<'PY'
import base64, hashlib, json, os, re, stat, subprocess, sys, urllib.request
from pathlib import Path

CODE=24025635
VERSION="100.7"
APK_SHA="f1030468d0cf2bc1a7f0b7868f2ef94f156e1ac7ba0f5ba9818d7868ba0648c6"
SOURCE_RUN=51124676484
SOURCE_COMMIT="c87fea3401260a3cfb1faf58277357d4d6d056bc"
APPROVAL_RUN=51129145682
SOURCE_BLOB="9a7c6ff180e7f26cf4eea6915a2db27e308cc6a3"
ROOT_BLOB="9a7c6ff180e7f26cf4eea6915a2db27e308cc6a3"
MIRROR=Path("/home/celikom-mirror/github-mirror.git")
DEST=Path("/usr/local/lib/celikom-android-a1/consumer.py")
SPOOL=Path("/srv/celikom/ci-runner/runner/celikom-a1-497-spool")
PRIVATE=Path("/srv/celikom-releases/private/android-a1")
PUBLIC=Path("/srv/celikom-releases/public/android-a1-stable")
APPROVAL=".github/release/android-a1-customer-stable.json"
ORIGIN="https://celikom.com"

def check(ok,code):
    if not ok: raise RuntimeError("A1_505_ROOT_"+code)

def git(*args,check_exit=True):
    return subprocess.run(
        ["/usr/bin/git","-c","safe.directory="+str(MIRROR),"--git-dir="+str(MIRROR),*args],
        capture_output=True,check=check_exit,timeout=45)

token=os.environ.get("CELIKOM_A1_GH_READ_TOKEN","")
check(16<=len(token)<=2048 and all(33<=ord(ch)<=126 for ch in token),"GITHUB_TOKEN_BRIDGE")

expected_marker={"schema":1,"channel":"stable","approved":{
    "version_code":CODE,"sha256":APK_SHA,"source_run":SOURCE_RUN,
    "approval_run":APPROVAL_RUN,"owner_accepted":True}}

def marker():
    p=git("show","refs/heads/main:"+APPROVAL,check_exit=False)
    if p.returncode:return None
    return json.loads(p.stdout)

if marker()!=expected_marker:
    subprocess.run(["/usr/bin/systemctl","start","celikom-mirror-sync.service"],
                   check=True,timeout=240)
check(marker()==expected_marker,"EXACT_MAIN_APPROVAL_NOT_MIRRORED")
git("merge-base","--is-ancestor",SOURCE_COMMIT,"refs/heads/main")
source_data=git("show",SOURCE_COMMIT+":.github/scripts/floki-a1-497-release-root.py").stdout
blob=hashlib.sha1(b"blob "+str(len(source_data)).encode()+bytes([0])+source_data).hexdigest()
check(blob==SOURCE_BLOB,"SOURCE_ROOT_CONSUMER_BLOB")

spool_st=SPOOL.lstat()
check(stat.S_ISDIR(spool_st.st_mode) and spool_st.st_uid!=0
      and stat.S_IMODE(spool_st.st_mode)==0o700,"ROOT_SPOOL_UNSAFE")
candidate=SPOOL/f"a1-{CODE}-{APK_SHA}"
if candidate.exists() or candidate.is_symlink():
    st=candidate.lstat()
    check(stat.S_ISDIR(st.st_mode) and not stat.S_ISLNK(st.st_mode),"CANDIDATE_SPOOL_UNSAFE")
    print("A1_505_EXACT_CANDIDATE_PRESENT_IN_ROOT_SPOOL",flush=True)
else:
    for p in (PRIVATE/f"manifest-{CODE}-{APK_SHA}.json",
              PRIVATE/f"source-{CODE}-{APK_SHA}.json",
              PRIVATE/"versions"/f"{CODE}-{APK_SHA}.apk",
              SPOOL/"receipts"/f"a1-{CODE}-{APK_SHA}.json"):
        st=p.lstat()
        check(stat.S_ISREG(st.st_mode) and st.st_uid==0 and not st.st_mode&0o022,
              "ROOT_PRIVATE_STAGE_INCOMPLETE")
    print("A1_505_EXACT_CANDIDATE_ALREADY_ROOT_STAGED",flush=True)

st=DEST.lstat()
check(stat.S_ISREG(st.st_mode) and st.st_uid==0 and not st.st_mode&0o022,
      "ROOT_CONSUMER_UNSAFE")
data=DEST.read_bytes()
installed_blob=hashlib.sha1(b"blob "+str(len(data)).encode()+bytes([0])+data).hexdigest()
check(installed_blob==ROOT_BLOB,"ROOT_CONSUMER_VERSION")
compile(data.decode("utf-8"),str(DEST),"exec")
print("A1_505_EXACT_APPROVAL_MIRROR_AND_REVIEWED_ROOT_CONSUMER_PASS",flush=True)

subprocess.run([sys.executable,str(DEST)],check=True,timeout=780)

accepted_path=PUBLIC/"accepted.json"
feed_path=PUBLIC/"a1-stable.json"
accepted=json.loads(accepted_path.read_text())
feed_bytes=feed_path.read_bytes()
feed=json.loads(feed_bytes)
check(accepted.get("channel")=="stable" and accepted.get("https_verified") is True
      and accepted.get("versionCode")==CODE and accepted.get("versionName")==VERSION
      and accepted.get("sha256")==APK_SHA and accepted.get("sourceRun")==SOURCE_RUN,
      "ROOT_ACCEPTED_RECORD")
check(feed.get("schemaVersion")==1 and feed.get("enabled") is True
      and feed.get("channel")=="stable" and feed.get("packageName")=="pro.celikom.yandex.nativeclonelab"
      and feed.get("signerSha256")=="048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf"
      and feed.get("versionCode")==CODE and feed.get("versionName")==VERSION
      and feed.get("apkSha256")==APK_SHA
      and feed.get("apkUrl")==f"{ORIGIN}/releases/android/a1/{CODE}-{APK_SHA}.apk"
      and feed.get("channel")=="stable","ROOT_STABLE_MANIFEST")
size=feed.get("sizeBytes")
check(type(size) is int and size>=1048576,"ROOT_APK_SIZE")

def sha_file(path):
    h=hashlib.sha256();n=0
    with path.open("rb") as f:
        while part:=f.read(1024*1024):
            n+=len(part);h.update(part)
    return n,h.hexdigest()

local=PUBLIC/"versions"/f"{CODE}-{APK_SHA}.apk"
check(sha_file(local)==(size,APK_SHA),"LOCAL_IMMUTABLE_APK")
check(sha_file(PUBLIC/"CELIKOM-Android-stable.apk")==(size,APK_SHA),"LOCAL_GENERIC_APK")
print("A1_505_ROOT_ACCEPTED_EXACT_1007",CODE,APK_SHA,size,flush=True)

class NoRedirect(urllib.request.HTTPRedirectHandler):
    def redirect_request(self,*unused):return None
opener=urllib.request.build_opener(NoRedirect())
def read_small(path,limit):
    url=ORIGIN+path
    req=urllib.request.Request(url,headers={
        "Accept-Encoding":"identity","User-Agent":"CELIKOM-A1-505-Release-Verify"})
    with opener.open(req,timeout=60) as response:
        check(response.status==200 and response.geturl()==url,"HTTPS_MANIFEST_NOT_200")
        raw=response.read(limit+1)
    check(len(raw)<=limit,"HTTPS_MANIFEST_OVERSIZE")
    return raw

public_feed=read_small("/updates/android/a1-stable.json",16384)
check(public_feed==feed_bytes,"PUBLIC_FEED_BYTES_MISMATCH")

def verify_apk(path,label):
    url=ORIGIN+path
    req=urllib.request.Request(url,headers={
        "Accept-Encoding":"identity","User-Agent":"CELIKOM-A1-505-APK-VERIFY"})
    h=hashlib.sha256();n=0
    with opener.open(req,timeout=180) as response:
        check(response.status==200 and response.geturl()==url,label+"_HTTPS_NOT_200")
        while part:=response.read(1024*1024):
            n+=len(part)
            check(n<=size,label+"_OVERSIZE")
            h.update(part)
    check(n==size and h.hexdigest()==APK_SHA,label+"_HTTPS_SHA_MISMATCH")
    print("A1_505_EXTERNAL_APK_HTTPS_200_FULL_SHA256_PASS",label,n,APK_SHA,flush=True)

verify_apk(f"/releases/android/a1/{CODE}-{APK_SHA}.apk","IMMUTABLE")
verify_apk("/downloads/android/CELIKOM-Android-stable.apk","GENERIC_STABLE")
print("A1_505_1007_STABLE_PUBLICATION_AND_EXTERNAL_HTTPS_SHA_VERIFIED",
      CODE,APK_SHA,size,flush=True)
PY
