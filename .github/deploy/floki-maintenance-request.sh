#!/bin/bash
set -Eeuo pipefail
umask 077
# A1_497_GH_API_READONLY_APPROVAL_BRIDGE
python3 - <<'PY'
import hashlib, json, os, stat, subprocess, sys, urllib.request, urllib.error
from pathlib import Path

assert os.geteuid()==0, "A1_504_ROOT_UID_REQUIRED"
token=os.environ.get("CELIKOM_A1_GH_READ_TOKEN","")
assert 16<=len(token)<=2048 and all(33<=ord(ch)<=126 for ch in token), "A1_504_GITHUB_TOKEN_BRIDGE_FAILED"

CODE=24025634
VERSION="100.6"
APK_SHA="f2a99a5073160c14ab39ecf09e06cdfc56f43f5a025c17a6b5e8ee473bba1a80"
SOURCE_RUN=51085701809
SOURCE_COMMIT="83faf969188bce0255f29ec43e708574e11cf088"
APPROVAL_RUN=51104454428
SOURCE_BLOB="9a7c6ff180e7f26cf4eea6915a2db27e308cc6a3"
ROOT_BLOB="9a7c6ff180e7f26cf4eea6915a2db27e308cc6a3"
MIRROR=Path("/home/celikom-mirror/github-mirror.git")
DEST=Path("/usr/local/lib/celikom-android-a1/consumer.py")
SPOOL=Path("/srv/celikom/ci-runner/runner/celikom-a1-497-spool")
PRIVATE=Path("/srv/celikom-releases/private/android-a1")
PUBLIC=Path("/srv/celikom-releases/public/android-a1-stable")
APPROVAL=".github/release/android-a1-customer-stable.json"

def git(*args,check=True):
    return subprocess.run(
        ["/usr/bin/git","-c","safe.directory="+str(MIRROR),"--git-dir="+str(MIRROR),*args],
        capture_output=True,check=check,timeout=45)

def marker():
    p=git("show","refs/heads/main:"+APPROVAL,check=False)
    if p.returncode:return None
    return json.loads(p.stdout)

expected_marker={"schema":1,"channel":"stable","approved":{
    "version_code":CODE,"sha256":APK_SHA,"source_run":SOURCE_RUN,
    "approval_run":APPROVAL_RUN,"owner_accepted":True}}
if marker()!=expected_marker:
    subprocess.run(["/usr/bin/systemctl","start","celikom-mirror-sync.service"],check=True,timeout=240)
assert marker()==expected_marker, "A1_504_EXACT_MAIN_APPROVAL_NOT_MIRRORED"
git("merge-base","--is-ancestor",SOURCE_COMMIT,"refs/heads/main")
source_data=git("show",SOURCE_COMMIT+":.github/scripts/floki-a1-497-release-root.py").stdout
blob=hashlib.sha1(b"blob "+str(len(source_data)).encode()+bytes([0])+source_data).hexdigest()
assert blob==SOURCE_BLOB, "A1_504_SOURCE_ROOT_CONSUMER_BLOB_MISMATCH"

spool_stat=SPOOL.lstat()
assert stat.S_ISDIR(spool_stat.st_mode) and spool_stat.st_uid!=0 and stat.S_IMODE(spool_stat.st_mode)==0o700, "A1_504_ROOT_SPOOL_UNSAFE"
candidate=SPOOL/f"a1-{CODE}-{APK_SHA}"
if candidate.exists() or candidate.is_symlink():
    st=candidate.lstat()
    assert stat.S_ISDIR(st.st_mode) and not stat.S_ISLNK(st.st_mode), "A1_504_CANDIDATE_SPOOL_UNSAFE"
    print("A1_504_EXACT_CANDIDATE_PRESENT_IN_ROOT_SPOOL",flush=True)
else:
    for p in (PRIVATE/f"manifest-{CODE}-{APK_SHA}.json",
              PRIVATE/f"source-{CODE}-{APK_SHA}.json",
              PRIVATE/"versions"/f"{CODE}-{APK_SHA}.apk",
              SPOOL/"receipts"/f"a1-{CODE}-{APK_SHA}.json"):
        st=p.lstat()
        assert stat.S_ISREG(st.st_mode) and st.st_uid==0 and not st.st_mode&0o022, "A1_504_ROOT_PRIVATE_STAGE_INCOMPLETE"
    print("A1_504_EXACT_CANDIDATE_ALREADY_ROOT_STAGED",flush=True)

st=DEST.lstat()
assert stat.S_ISREG(st.st_mode) and st.st_uid==0 and not st.st_mode&0o022, "A1_504_ROOT_CONSUMER_UNSAFE"
data=DEST.read_bytes()
installed_blob=hashlib.sha1(b"blob "+str(len(data)).encode()+bytes([0])+data).hexdigest()
assert installed_blob==ROOT_BLOB, "A1_504_ROOT_CONSUMER_VERSION_MISMATCH"
compile(data.decode("utf-8"),str(DEST),"exec")
print("A1_504_EXACT_APPROVAL_MIRROR_AND_REVIEWED_ROOT_CONSUMER_PASS",flush=True)

subprocess.run([sys.executable,str(DEST)],check=True,timeout=780)

accepted=json.loads((PUBLIC/"accepted.json").read_text())
feed_path=PUBLIC/"a1-stable.json"
feed_local=json.loads(feed_path.read_text())
assert accepted.get("channel")=="stable" and accepted.get("https_verified") is True
assert accepted.get("versionCode")==CODE and accepted.get("versionName")==VERSION
assert accepted.get("sha256")==APK_SHA and accepted.get("sourceRun")==SOURCE_RUN
assert feed_local.get("versionCode")==CODE and feed_local.get("versionName")==VERSION
assert feed_local.get("apkSha256")==APK_SHA and feed_local.get("channel")=="stable"
assert feed_local.get("enabled") is True
size=feed_local.get("sizeBytes")
assert type(size) is int and size>=1048576
print("A1_504_ROOT_ACCEPTED_EXACT_1006",CODE,APK_SHA,size,flush=True)

class NoRedirect(urllib.request.HTTPRedirectHandler):
    def redirect_request(self,*unused):return None
opener=urllib.request.build_opener(NoRedirect())
base="https://celikom.com"
def read_small(path,limit):
    url=base+path
    req=urllib.request.Request(url,headers={"Accept-Encoding":"identity","User-Agent":"CELIKOM-A1-504-Release-Verify"})
    with opener.open(req,timeout=60) as response:
        assert response.status==200 and response.geturl()==url, "A1_504_HTTPS_NOT_200"
        data=response.read(limit+1)
    assert len(data)<=limit, "A1_504_HTTPS_OVERSIZE"
    return data
public_feed=json.loads(read_small("/updates/android/a1-stable.json",16384))
assert public_feed==feed_local, "A1_504_PUBLIC_FEED_BYTES_MISMATCH"
def verify_apk(path):
    url=base+path
    req=urllib.request.Request(url,headers={"Accept-Encoding":"identity","User-Agent":"CELIKOM-A1-504-APK-VERIFY"})
    h=hashlib.sha256();total=0
    with opener.open(req,timeout=180) as response:
        assert response.status==200 and response.geturl()==url, "A1_504_APK_HTTPS_NOT_200"
        while True:
            part=response.read(1024*1024)
            if not part:break
            total+=len(part)
            assert total<=size, "A1_504_APK_OVERSIZE"
            h.update(part)
    assert total==size and h.hexdigest()==APK_SHA, "A1_504_APK_HTTPS_SHA_MISMATCH"
verify_apk(f"/releases/android/a1/{CODE}-{APK_SHA}.apk")
verify_apk("/downloads/android/CELIKOM-Android-stable.apk")
print("A1_504_1006_STABLE_PUBLICATION_AND_EXTERNAL_HTTPS_SHA_VERIFIED",CODE,APK_SHA,size,flush=True)
PY
