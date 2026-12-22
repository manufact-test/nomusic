#!/bin/bash
set -Eeuo pipefail
umask 077
# A1_497_GH_API_READONLY_APPROVAL_BRIDGE
python3 - <<'PY'
import hashlib, json, os, re, stat, subprocess, sys, urllib.request
from pathlib import Path

assert os.geteuid()==0, "A1_504_ROOT_UID_REQUIRED"
token=os.environ.get("CELIKOM_A1_GH_READ_TOKEN","")
assert 16<=len(token)<=2048 and all(33<=ord(ch)<=126 for ch in token), "A1_504_GITHUB_TOKEN_BRIDGE_FAILED"

CODE=24025634
VERSION="100.6"
APK_SHA="f2a99a5073160c14ab39ecf09e06cdfc56f43f5a025c17a6b5e8ee473bba1a80"
SOURCE_RUN=51085701809
APPROVAL_RUN=51104454428
CONSUMER=Path("/usr/local/lib/celikom-android-a1/consumer.py")
PUBLIC=Path("/srv/celikom-releases/public/android-a1-stable")

st=CONSUMER.lstat()
assert stat.S_ISREG(st.st_mode) and st.st_uid==0 and not st.st_mode&0o022, "A1_504_ROOT_CONSUMER_UNSAFE"
data=CONSUMER.read_bytes()
blob=hashlib.sha1(b"blob "+str(len(data)).encode()+bytes([0])+data).hexdigest()
assert blob=="9a7c6ff180e7f26cf4eea6915a2db27e308cc6a3", "A1_504_ROOT_CONSUMER_VERSION_MISMATCH"
compile(data.decode("utf-8"),str(CONSUMER),"exec")
print("A1_504_REVIEWED_MAIN_ROOT_CONSUMER_CONFIRMED",flush=True)

subprocess.run([sys.executable,str(CONSUMER)],check=True,timeout=780)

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
    def redirect_request(self,*unused): return None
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
            if not part: break
            total+=len(part)
            assert total<=size, "A1_504_APK_OVERSIZE"
            h.update(part)
    assert total==size and h.hexdigest()==APK_SHA, "A1_504_APK_HTTPS_SHA_MISMATCH"
immutable=f"/releases/android/a1/{CODE}-{APK_SHA}.apk"
verify_apk(immutable)
verify_apk("/downloads/android/CELIKOM-Android-stable.apk")
print("A1_504_1006_STABLE_PUBLICATION_AND_EXTERNAL_HTTPS_SHA_VERIFIED",CODE,APK_SHA,size,flush=True)
PY
