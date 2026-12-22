#!/bin/bash
set -Eeuo pipefail
umask 077
# A1_497_GH_API_READONLY_APPROVAL_BRIDGE
python3 - <<'PY'
import os, json, stat, hashlib, subprocess, sys, tempfile
from pathlib import Path

assert os.geteuid()==0, "A1_503_ROOT_UID_REQUIRED"
token=os.environ.get("CELIKOM_A1_GH_READ_TOKEN","")
assert 16<=len(token)<=2048 and all(33<=ord(ch)<=126 for ch in token), "A1_503_GITHUB_TOKEN_BRIDGE_FAILED"

CODE=24025633
APK_SHA="228011d33a77e5da0b2c325b465b4fef47f6d1dfb09031df7ad137c5ca742f11"
SOURCE_RUN=51038818535
APPROVAL_RUN=51046670525
SOURCE_COMMIT="83faf969188bce0255f29ec43e708574e11cf088"
SOURCE_BLOB="9a7c6ff180e7f26cf4eea6915a2db27e308cc6a3"
OLD_ROOT_BLOB="ce57d9fec770cf58ce6482ca0a4ccd7336eb77a8"
MIRROR=Path("/home/celikom-mirror/github-mirror.git")
DEST=Path("/usr/local/lib/celikom-android-a1/consumer.py")
PUBLIC=Path("/srv/celikom-releases/public/android-a1-stable")
APPROVAL=".github/release/android-a1-customer-stable.json"

def git(*args, check=True):
    return subprocess.run(
        ["/usr/bin/git","-c","safe.directory="+str(MIRROR),"--git-dir="+str(MIRROR),*args],
        capture_output=True,check=check,timeout=45
    )

def git_blob(data):
    return hashlib.sha1(b"blob "+str(len(data)).encode()+b"\0"+data).hexdigest()

def marker():
    p=git("show","refs/heads/main:"+APPROVAL,check=False)
    if p.returncode:
        return None
    return json.loads(p.stdout)

expected_marker={"schema":1,"channel":"stable","approved":{
    "version_code":CODE,"sha256":APK_SHA,"source_run":SOURCE_RUN,
    "approval_run":APPROVAL_RUN,"owner_accepted":True
}}
subprocess.run(["/usr/bin/systemctl","start","celikom-mirror-sync.service"],check=True,timeout=240)
assert marker()==expected_marker, "A1_503_EXISTING_1005_APPROVAL_MARKER_CHANGED"
git("merge-base","--is-ancestor",SOURCE_COMMIT,"refs/heads/main")
source_data=git("show",SOURCE_COMMIT+":.github/scripts/floki-a1-497-release-root.py").stdout
assert git_blob(source_data)==SOURCE_BLOB, "A1_503_ROOT_CONSUMER_SOURCE_BLOB_MISMATCH"

accepted=json.loads((PUBLIC/"accepted.json").read_text())
feed=json.loads((PUBLIC/"a1-stable.json").read_text())
assert accepted.get("versionCode")==CODE and accepted.get("sha256")==APK_SHA and accepted.get("https_verified") is True, "A1_503_EXISTING_1005_ACCEPTED_RECEIPT_MISMATCH"
assert feed.get("versionCode")==CODE and feed.get("versionName")=="100.5" and feed.get("apkSha256")==APK_SHA and feed.get("channel")=="stable" and feed.get("enabled") is True, "A1_503_EXISTING_1005_PUBLIC_FEED_MISMATCH"

st=DEST.lstat()
assert stat.S_ISREG(st.st_mode) and st.st_uid==0 and not st.st_mode&0o022, "A1_503_ROOT_CONSUMER_FILE_UNSAFE"
current=git_blob(DEST.read_bytes())
assert current in (OLD_ROOT_BLOB,SOURCE_BLOB), "A1_503_ROOT_CONSUMER_UNEXPECTED_VERSION"
compile(source_data.decode("utf-8"),str(DEST),"exec")
if current!=SOURCE_BLOB:
    backup=DEST.with_name("consumer.py.before-main-1006-validator-20261222")
    if backup.exists() or backup.is_symlink():
        bs=backup.lstat()
        assert stat.S_ISREG(bs.st_mode) and bs.st_uid==0 and git_blob(backup.read_bytes())==current, "A1_503_ROOT_CONSUMER_BACKUP_CONFLICT"
    else:
        os.link(DEST,backup)
    fd,tmp=tempfile.mkstemp(prefix=".a1-503-root-consumer-",dir=DEST.parent)
    try:
        with os.fdopen(fd,"wb") as out:
            out.write(source_data);out.flush();os.fsync(out.fileno())
        os.chown(tmp,0,0);os.chmod(tmp,0o644)
        assert git_blob(Path(tmp).read_bytes())==SOURCE_BLOB, "A1_503_ROOT_CONSUMER_TEMP_HASH"
        os.replace(tmp,DEST)
        dfd=os.open(DEST.parent,os.O_RDONLY|os.O_DIRECTORY)
        try: os.fsync(dfd)
        finally: os.close(dfd)
    finally:
        if os.path.lexists(tmp): os.unlink(tmp)
assert git_blob(DEST.read_bytes())==SOURCE_BLOB, "A1_503_ROOT_CONSUMER_INSTALL_FAILED"
print("A1_503_ROOT_CONSUMER_INSTALLED_MAIN_VALIDATOR_NO_PUBLICATION",flush=True)
PY
