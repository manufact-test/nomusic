#!/bin/bash
set -Eeuo pipefail
umask 077
# A1_497_GH_API_READONLY_APPROVAL_BRIDGE
python3 - <<'PY'
import hashlib, json, os, pathlib, re, stat, subprocess, time, urllib.request, urllib.error

TOKEN=os.environ.get("CELIKOM_A1_GH_READ_TOKEN","")
CODE=24025636
SHA="ab14ee520c002341129b7c2aff70c3c22e670a813f77a5282adefbc605d0254e"
SOURCE_RUN=51150593967
APPROVAL_RUN=51155598770
SOURCE_COMMIT="fad7b5c33518dcec25516cfe242762e55b84e8de"
MIRROR=pathlib.Path("/home/celikom-mirror/github-mirror.git")
APPROVAL=".github/release/android-a1-customer-stable.json"
CONSUMER=pathlib.Path("/usr/local/lib/celikom-android-a1/consumer.py")
PUBLIC=pathlib.Path("/srv/celikom-releases/public/android-a1-stable")
TIMER="celikom-android-a1-497.timer"
SERVICE="celikom-android-a1-497.service"
def require(ok,why):
    if not ok: raise RuntimeError("A1_506_APPROVED_ROOT_PROMOTION_"+why)

require(16<=len(TOKEN)<=2048 and all(33<=ord(c)<=126 for c in TOKEN),"GITHUB_TOKEN_MISSING")
subprocess.run(["/usr/bin/systemctl","start","celikom-mirror-sync.service"],check=True,timeout=240)
raw=subprocess.run(["/usr/bin/git","-c","safe.directory="+str(MIRROR),
    "--git-dir="+str(MIRROR),"show","refs/heads/main:"+APPROVAL],
    capture_output=True,check=True,timeout=30).stdout
require(len(raw)<=4096,"APPROVAL_MARKER_OVERSIZE")
marker=json.loads(raw)
a=marker.get("approved") if isinstance(marker,dict) else None
require(marker.get("schema")==1 and marker.get("channel")=="stable"
    and a=={"version_code":CODE,"sha256":SHA,"source_run":SOURCE_RUN,
            "approval_run":APPROVAL_RUN,"owner_accepted":True},
    "EXACT_MAIN_APPROVAL_MARKER")
st=CONSUMER.lstat()
require(stat.S_ISREG(st.st_mode) and not CONSUMER.is_symlink()
    and st.st_uid==0 and not stat.S_IMODE(st.st_mode)&0o022,
    "ROOT_CONSUMER_IDENTITY")
print("A1_506_EXACT_OWNER_APPROVAL_MARKER_ON_MAIN_CONFIRMED",CODE,SHA,APPROVAL_RUN,flush=True)

# Pause only the periodic importer while its current invocation releases the
# exclusive lock. The timer is always re-enabled, including on failure.
subprocess.run(["/usr/bin/systemctl","stop",TIMER],check=True,timeout=45)
try:
    for _ in range(300):
        active=subprocess.run(["/usr/bin/systemctl","is-active","--quiet",SERVICE])
        if active.returncode!=0: break
        time.sleep(2)
    else:
        raise RuntimeError("A1_506_ROOT_IMPORTER_DID_NOT_RELEASE_LOCK")
    print("A1_506_ROOT_IMPORTER_LOCK_FREE",flush=True)

    # Root consumer independently verifies the private owner HTTPS receipt,
    # exact source, package, signer, APK bytes, GitHub deployment approval and
    # environment reviewer. Only then does it atomically publish stable URLs.
    env=os.environ.copy()
    env["CELIKOM_A1_GH_READ_TOKEN"]=TOKEN
    subprocess.run(["/usr/bin/python3",str(CONSUMER)],check=True,timeout=780,env=env)

    accepted=json.loads((PUBLIC/"accepted.json").read_text(encoding="utf-8"))
    feed=json.loads((PUBLIC/"a1-stable.json").read_text(encoding="utf-8"))
    require(accepted.get("channel")=="stable" and accepted.get("https_verified") is True
        and accepted.get("versionCode")==CODE and accepted.get("sha256")==SHA
        and accepted.get("sourceRun")==SOURCE_RUN,"ROOT_ACCEPTED_RECEIPT")
    require(feed.get("channel")=="stable" and feed.get("enabled") is True
        and feed.get("versionCode")==CODE and feed.get("versionName")=="100.8"
        and feed.get("apkSha256")==SHA and feed.get("sizeBytes")==accepted.get("sizeBytes"),
        "ROOT_STABLE_FEED")
    apk=PUBLIC/"versions"/f"{CODE}-{SHA}.apk"
    require(apk.is_file() and not apk.is_symlink()
        and hashlib.sha256(apk.read_bytes()).hexdigest()==SHA
        and apk.stat().st_size==accepted["sizeBytes"],"ROOT_PUBLIC_APK_BYTES")

    def https(url,limit,expected=None):
        req=urllib.request.Request(url,headers={"Accept-Encoding":"identity",
            "User-Agent":"CELIKOM-A1-506-PostPromotion-Verification"})
        with urllib.request.urlopen(req,timeout=90) as response:
            require(response.status==200 and response.geturl()==url,"HTTPS_RESPONSE")
            data=response.read(limit+1)
        require(0<len(data)<=limit,"HTTPS_SIZE")
        if expected is not None: require(hashlib.sha256(data).hexdigest()==expected,"HTTPS_SHA256")
        return data

    immutable=f"https://celikom.com/releases/android/a1/{CODE}-{SHA}.apk"
    generic="https://celikom.com/downloads/android/CELIKOM-Android-stable.apk"
    feed_url="https://celikom.com/updates/android/a1-stable.json"
    https(immutable,accepted["sizeBytes"],SHA)
    https(generic,accepted["sizeBytes"],SHA)
    remote_feed=https(feed_url,16384)
    require(remote_feed==(PUBLIC/"a1-stable.json").read_bytes(),"PUBLIC_FEED_HTTPS_BYTES")
    try:
        req=urllib.request.Request("https://celikom.com/downloads/android/a1-owner/latest.apk",
            headers={"User-Agent":"CELIKOM-A1-506-PostPromotion-Verification"})
        urllib.request.urlopen(req,timeout=30).read(1)
        raise RuntimeError("A1_506_OWNER_DOWNLOAD_ROUTE_PUBLIC")
    except urllib.error.HTTPError as error:
        require(error.code==401,"OWNER_DOWNLOAD_NOT_BASIC_PROTECTED")
    print("A1_506_STABLE_1008_PUBLICATION_CONFIRMED",CODE,SHA,accepted["sizeBytes"],flush=True)
    print("A1_506_IMMUTABLE_GENERIC_AND_FEED_HTTPS_VERIFIED",flush=True)
    print("A1_506_OWNER_MANUAL_APK_ROUTE_REMAINS_PRIVATE_401",flush=True)
finally:
    subprocess.run(["/usr/bin/systemctl","start",TIMER],check=True,timeout=45)
    print("A1_506_PERIODIC_ROOT_IMPORTER_TIMER_REENABLED",flush=True)
PY
