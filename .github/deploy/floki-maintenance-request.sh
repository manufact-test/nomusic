#!/bin/bash
set -Eeuo pipefail
umask 077
# A1_497_GH_API_READONLY_APPROVAL_BRIDGE
python3 - <<'PY'
import os, json, stat, hashlib, subprocess, sys, tempfile, urllib.request, urllib.error
from pathlib import Path

assert os.geteuid()==0, "A1_502_ROOT_UID_REQUIRED"
token=os.environ.get("CELIKOM_A1_GH_READ_TOKEN","")
assert 16<=len(token)<=2048 and all(33<=ord(ch)<=126 for ch in token), "A1_502_GITHUB_TOKEN_BRIDGE_FAILED"

CODE=24025633
APK_SHA="228011d33a77e5da0b2c325b465b4fef47f6d1dfb09031df7ad137c5ca742f11"
SOURCE_RUN=51038818535
APPROVAL_RUN=51046670525
SOURCE_COMMIT="fe57d96b28a9ef3a7db6f1fc08991316e9e0bf63"
SOURCE_BLOB="ce57d9fec770cf58ce6482ca0a4ccd7336eb77a8"
OLD_ROOT_BLOB="dcd5420d5470c254f584adefdb50863847f83422"
MIRROR=Path("/home/celikom-mirror/github-mirror.git")
DEST=Path("/usr/local/lib/celikom-android-a1/consumer.py")
SPOOL=Path("/srv/celikom/ci-runner/runner/celikom-a1-497-spool")
PRIVATE=Path("/srv/celikom-releases/private/android-a1")
PUBLIC=Path("/srv/celikom-releases/public/android-a1-stable")
APPROVAL=".github/release/android-a1-customer-stable.json"

def git(*args, check=True):
    return subprocess.run(
        ["/usr/bin/git","-c","safe.directory="+str(MIRROR),"--git-dir="+str(MIRROR),*args],
        capture_output=True,check=check,timeout=45
    )

def marker():
    p=git("show","refs/heads/main:"+APPROVAL,check=False)
    if p.returncode:
        return None
    return json.loads(p.stdout)

expected_marker={"schema":1,"channel":"stable","approved":{
    "version_code":CODE,"sha256":APK_SHA,"source_run":SOURCE_RUN,
    "approval_run":APPROVAL_RUN,"owner_accepted":True
}}
if marker()!=expected_marker:
    subprocess.run(["/usr/bin/systemctl","start","celikom-mirror-sync.service"],check=True,timeout=240)
assert marker()==expected_marker, "A1_502_MAIN_APPROVAL_MARKER_NOT_MIRRORED"
git("merge-base","--is-ancestor",SOURCE_COMMIT,"refs/heads/main")
source_data=git("show",SOURCE_COMMIT+":.github/scripts/floki-a1-497-release-root.py").stdout
blob=hashlib.sha1(b"blob "+str(len(source_data)).encode()+b"\0"+source_data).hexdigest()
assert blob==SOURCE_BLOB, "A1_502_ROOT_CONSUMER_SOURCE_BLOB_MISMATCH"

spool_stat=SPOOL.lstat()
assert stat.S_ISDIR(spool_stat.st_mode) and spool_stat.st_uid!=0 and stat.S_IMODE(spool_stat.st_mode)==0o700, "A1_502_ROOT_SPOOL_UNSAFE"
candidate=SPOOL/f"a1-{CODE}-{APK_SHA}"
candidate_present=False
if candidate.exists() or candidate.is_symlink():
    st=candidate.lstat()
    assert stat.S_ISDIR(st.st_mode) and not stat.S_ISLNK(st.st_mode), "A1_502_CANDIDATE_SPOOL_UNSAFE"
    candidate_present=True
else:
    for p in (PRIVATE/f"manifest-{CODE}-{APK_SHA}.json",
              PRIVATE/f"source-{CODE}-{APK_SHA}.json",
              PRIVATE/"versions"/f"{CODE}-{APK_SHA}.apk",
              SPOOL/"receipts"/f"a1-{CODE}-{APK_SHA}.json"):
        st=p.lstat()
        assert stat.S_ISREG(st.st_mode) and st.st_uid==0 and not st.st_mode&0o022, "A1_502_ROOT_PRIVATE_STAGE_INCOMPLETE"
print("A1_502_ROOT_APPROVAL_AND_EXACT_CANDIDATE_PRECHECK_PASS",flush=True)

st=DEST.lstat()
assert stat.S_ISREG(st.st_mode) and st.st_uid==0 and not st.st_mode&0o022, "A1_502_ROOT_CONSUMER_FILE_UNSAFE"
def git_blob(data):
    return hashlib.sha1(b"blob "+str(len(data)).encode()+b"\0"+data).hexdigest()
current=git_blob(DEST.read_bytes())
assert current in (OLD_ROOT_BLOB,SOURCE_BLOB), "A1_502_ROOT_CONSUMER_UNEXPECTED_VERSION"
compile(source_data.decode("utf-8"),str(DEST),"exec")
if current!=SOURCE_BLOB:
    backup=DEST.with_name("consumer.py.before-1005-friendly-version-20261222")
    if backup.exists() or backup.is_symlink():
        bs=backup.lstat()
        assert stat.S_ISREG(bs.st_mode) and bs.st_uid==0 and git_blob(backup.read_bytes())==current, "A1_502_ROOT_CONSUMER_BACKUP_CONFLICT"
    else:
        os.link(DEST,backup)
    fd,tmp=tempfile.mkstemp(prefix=".a1-502-root-consumer-",dir=DEST.parent)
    try:
        with os.fdopen(fd,"wb") as out:
            out.write(source_data);out.flush();os.fsync(out.fileno())
        os.chown(tmp,0,0);os.chmod(tmp,0o644)
        assert git_blob(Path(tmp).read_bytes())==SOURCE_BLOB, "A1_502_ROOT_CONSUMER_TEMP_HASH"
        os.replace(tmp,DEST)
        dfd=os.open(DEST.parent,os.O_RDONLY|os.O_DIRECTORY)
        try: os.fsync(dfd)
        finally: os.close(dfd)
    finally:
        if os.path.lexists(tmp): os.unlink(tmp)
assert git_blob(DEST.read_bytes())==SOURCE_BLOB, "A1_502_ROOT_CONSUMER_INSTALL_FAILED"
print("A1_502_ROOT_CONSUMER_UPDATED_TO_REVIEWED_VERSIONNAME_COMPATIBLE_BLOB",flush=True)

subprocess.run([sys.executable,str(DEST)],check=True,timeout=780)

accepted=json.loads((PUBLIC/"accepted.json").read_text())
feed_path=PUBLIC/"a1-stable.json"
feed_local=json.loads(feed_path.read_text())
assert accepted.get("versionCode")==CODE and accepted.get("sha256")==APK_SHA and accepted.get("https_verified") is True, "A1_502_ROOT_ACCEPTED_RECEIPT_MISMATCH"
assert feed_local.get("versionCode")==CODE and feed_local.get("versionName")=="100.5" and feed_local.get("apkSha256")==APK_SHA and feed_local.get("channel")=="stable" and feed_local.get("enabled") is True, "A1_502_ROOT_STABLE_MANIFEST_MISMATCH"
size=feed_local.get("sizeBytes")
assert type(size) is int and size>=1048576, "A1_502_ROOT_MANIFEST_SIZE_INVALID"

class NoRedirect(urllib.request.HTTPRedirectHandler):
    def redirect_request(self,*args): return None
opener=urllib.request.build_opener(NoRedirect())
base="https://celikom.com"
def read_small(path,limit):
    url=base+path
    req=urllib.request.Request(url,headers={"Accept-Encoding":"identity","User-Agent":"CELIKOM-A1-502-Release-Verify"})
    with opener.open(req,timeout=60) as response:
        assert response.status==200 and response.geturl()==url, "A1_502_HTTPS_NOT_200"
        data=response.read(limit+1)
    assert len(data)<=limit, "A1_502_HTTPS_OVERSIZE"
    return data
public_feed=json.loads(read_small("/updates/android/a1-stable.json",16384))
assert public_feed==feed_local, "A1_502_PUBLIC_FEED_BYTES_MISMATCH"
def verify_apk(path):
    url=base+path
    req=urllib.request.Request(url,headers={"Accept-Encoding":"identity","User-Agent":"CELIKOM-A1-502-APK-VERIFY"})
    h=hashlib.sha256();total=0
    with opener.open(req,timeout=180) as response:
        assert response.status==200 and response.geturl()==url, "A1_502_APK_HTTPS_NOT_200"
        while True:
            part=response.read(1024*1024)
            if not part: break
            total+=len(part)
            assert total<=size, "A1_502_APK_OVERSIZE"
            h.update(part)
    assert total==size and h.hexdigest()==APK_SHA, "A1_502_APK_HTTPS_SHA_MISMATCH"
immutable=f"/releases/android/a1/{CODE}-{APK_SHA}.apk"
verify_apk(immutable)
verify_apk("/downloads/android/CELIKOM-Android-stable.apk")
print("A1_502_1005_STABLE_PUBLICATION_AND_EXTERNAL_HTTPS_SHA_VERIFIED",CODE,APK_SHA, size,flush=True)
PY
