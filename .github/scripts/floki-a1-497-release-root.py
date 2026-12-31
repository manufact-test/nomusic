#!/usr/bin/env python3
"""A1 owner-only import + owner-approved stable promotion on Floki.

Only a separately installed root-owned service may run this. Runner artifacts
are DATA, never trusted code. No effects on legacy Android or Windows.
"""
import fcntl
import hashlib
import json
import os
from pathlib import Path
import re
import shutil
import stat
import subprocess
import tempfile
import urllib.request

SPOOL=Path("/srv/celikom/ci-runner/runner/celikom-a1-497-spool")
PRIVATE=Path("/srv/celikom-releases/private/android-a1")
PUBLIC=Path("/srv/celikom-releases/public/android-a1-stable")
OWNER=Path("/srv/celikom-releases/owner-downloads")
MIRROR=Path("/home/celikom-mirror/github-mirror.git")
APPROVAL=".github/release/android-a1-customer-stable.json"
PKG="pro.celikom.yandex.nativeclonelab"
CERT="048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf"
ORIGIN="https://celikom.com"
SHA=re.compile(r"[a-f0-9]{64}\Z")
LABEL=re.compile(r"a1-([0-9]{8})-([a-f0-9]{64})\Z")
NAME=re.compile(r"CELIKOM-A1-497-([0-9]{8})-UPDATE-CENTER-OWNER-CANDIDATE\.apk\Z")
MAX=200*1024*1024

def require(test,reason):
    if not test: raise RuntimeError("A1_497_ROOT_"+reason)

def file_info(path, uid=None, min_size=1, max_size=MAX):
    s=path.lstat()
    require(stat.S_ISREG(s.st_mode) and not s.st_mode&0o022 and
            min_size<=s.st_size<=max_size and
            (uid is None or s.st_uid==uid),"UNSAFE_FILE")
    return s

def directory(path,uid,mode=None):
    s=path.lstat()
    require(stat.S_ISDIR(s.st_mode) and s.st_uid==uid and not s.st_mode&0o022
            and (mode is None or stat.S_IMODE(s.st_mode)==mode),"UNSAFE_DIRECTORY")

def exact_json(path,uid=None,limit=16384):
    before=file_info(path,uid,max_size=limit)
    data=path.read_bytes()
    after=file_info(path,uid,max_size=limit)
    require(len(data)==before.st_size and (before.st_dev,before.st_ino,before.st_mtime_ns)==
            (after.st_dev,after.st_ino,after.st_mtime_ns),"METADATA_CHANGED")
    def unique(pairs):
        out={}
        for k,v in pairs:
            require(k not in out,"DUPLICATE_JSON_FIELD")
            out[k]=v
        return out
    return json.loads(data,object_pairs_hook=unique),data

def sha_file(path, uid=None):
    first=file_info(path,uid,min_size=1024*1024)
    h=hashlib.sha256()
    fd=os.open(path,os.O_RDONLY|os.O_NOFOLLOW)
    with os.fdopen(fd,"rb") as stream:
        while part:=stream.read(1024*1024): h.update(part)
    second=file_info(path,uid,min_size=1024*1024)
    require((first.st_dev,first.st_ino,first.st_size,first.st_mtime_ns)==
            (second.st_dev,second.st_ino,second.st_size,second.st_mtime_ns),"APK_CHANGED")
    return first.st_size,h.hexdigest()

def friendly_version(code):
    return f"100.{max(0,code-24025628)}"

def validate(m,proof):
    require(type(m) is dict and set(m)=={
        "schemaVersion","enabled","channel","packageName","signerSha256",
        "versionCode","versionName","sizeBytes","apkSha256","minSdk","apkUrl","notesRu"
    },"MANIFEST_FIELDS")
    code=m["versionCode"]
    h=m["apkSha256"]
    require(type(code) is int and 24025626<=code<=2147483647 and
            type(h) is str and SHA.fullmatch(h) is not None and
            type(m["sizeBytes"]) is int and 1024*1024<=m["sizeBytes"]<=MAX and
            type(m["minSdk"]) is int and 21<=m["minSdk"]<=35 and
            m["schemaVersion"]==1 and m["enabled"] is True and
            m["channel"]=="stable" and m["packageName"]==PKG and
            m["signerSha256"]==CERT and m["versionName"] in (str(code),friendly_version(code)) and
            m["apkUrl"]==f"{ORIGIN}/releases/android/a1/{code}-{h}.apk" and
            type(m["notesRu"]) is str and len(m["notesRu"])<=300,
            "MANIFEST_IDENTITY")
    require(type(proof) is dict and proof.get("schema")==1 and
            proof.get("distribution_only") is True and
            proof.get("source_repository")=="manufact-test/nomusic" and
            proof.get("source_branch")=="main" and
            proof.get("source_version_code")==str(code) and
            proof.get("apk_sha256")==h and proof.get("apk_size")==m["sizeBytes"] and
            proof.get("owner_signer_verified") is True and
            proof.get("owner_signer_sha256")==CERT and
            ((proof.get("install_mode")=="UPDATE_EXISTING" and proof.get("first_install_authorized") is False) or
             (proof.get("install_mode")=="FRESH_INSTALL_AUTHORIZED" and proof.get("first_install_authorized") is True)) and
            proof.get("product_release") is False and
            type(proof.get("workflow_run_id")) is int and proof["workflow_run_id"]>0,
            "BUILD_PROVENANCE")
    name=proof.get("apk")
    match=NAME.fullmatch(name) if type(name) is str else None
    require(match is not None and int(match.group(1))==code,"APK_NAME")
    return code,h,name

def verify_apk(apk,code,h,size):
    require(sha_file(apk)==(size,h),"APK_SHA256")
    cmd=["/usr/bin/apksigner","verify","--verbose","--print-certs",str(apk)]
    a=subprocess.run(cmd,capture_output=True,text=True,timeout=100,check=True).stdout
    certs=re.findall(r"(?m)^Signer #([0-9]+) certificate SHA-256 digest: ([0-9a-f]{64})\s*$",a)
    require(certs==[("1",CERT)],"CERT_MISMATCH")
    require(re.search(r"(?m)^Verified using v[23] scheme .*: true\s*$",a) is not None,"SIGNATURE_SCHEME")
    badge=subprocess.run(["/usr/bin/aapt","dump","badging",str(apk)],
        capture_output=True,text=True,timeout=100,check=True).stdout
    pkg=re.search(r"(?m)^package: name='([^']+)' versionCode='([^']+)' versionName='([^']*)'",badge)
    require(pkg is not None and pkg.group(1)==PKG and pkg.group(2)==str(code),"APP_ID_VERSION")
    require(sha_file(apk)==(size,h),"APK_CHANGED_AFTER_SIGNATURE")

def fsynced_copy(source,destination,uid=None):
    # Exclusive publication. Never replace an immutable path with different bytes.
    size,h=sha_file(source,uid)
    if destination.exists() or destination.is_symlink():
        require(sha_file(destination,0)==(size,h),"IMMUTABLE_CONFLICT")
        return
    fd,tmp=tempfile.mkstemp(prefix=".a1-immutable-",dir=destination.parent)
    try:
        with os.fdopen(fd,"wb") as target,source.open("rb") as inp:
            shutil.copyfileobj(inp,target,1024*1024)
            target.flush();os.fsync(target.fileno())
        os.chown(tmp,0,0);os.chmod(tmp,0o644)
        require(sha_file(Path(tmp),0)==(size,h),"COPY_CORRUPTION")
        os.link(tmp,destination)
    finally:
        if os.path.lexists(tmp):os.unlink(tmp)

def atomic_bytes(dest,payload):
    fd,tmp=tempfile.mkstemp(prefix=".a1-release-",dir=dest.parent)
    try:
        with os.fdopen(fd,"wb") as f:
            f.write(payload);f.flush();os.fsync(f.fileno())
        os.chown(tmp,0,0);os.chmod(tmp,0o644)
        os.replace(tmp,dest)
    finally:
        if os.path.lexists(tmp):os.unlink(tmp)

def atomic_link(src,dst):
    temp=dst.parent/(".a1-link-"+os.urandom(8).hex())
    try:
        os.link(src,temp)
        os.replace(temp,dst)
    finally:
        if os.path.lexists(temp):os.unlink(temp)

def json_bytes(m):
    return (json.dumps(m,ensure_ascii=False,sort_keys=True,separators=(",",":"))+"\n").encode()

def stage_one(folder,runner_uid):
    directory(folder,runner_uid,0o700)
    m,_=exact_json(folder/"manifest.json",runner_uid)
    proof,_=exact_json(folder/"BUILD-PROVENANCE.json",runner_uid)
    code,h,name=validate(m,proof)
    require(folder.name==f"a1-{code}-{h}","SPOOL_IDENTITY")
    apk=folder/name
    require(sha_file(apk,runner_uid)==(m["sizeBytes"],h),"SPOOL_APK_CORRUPTION")
    private=PRIVATE/"versions"/f"{code}-{h}.apk"
    if not private.exists():
        with tempfile.TemporaryDirectory(prefix=".a1-verify-",dir=PRIVATE) as temp:
            snapshot=Path(temp)/"candidate.apk"
            # Open untrusted runner data with O_NOFOLLOW; never follow swapped links.
            fd=os.open(apk,os.O_RDONLY|os.O_NOFOLLOW|os.O_NONBLOCK)
            try:
                entry=os.fstat(fd)
                require(stat.S_ISREG(entry.st_mode) and entry.st_uid==runner_uid
                        and entry.st_size==m["sizeBytes"] and not entry.st_mode&0o077,
                        "UNSAFE_SPOOL_APK")
                with os.fdopen(fd,"rb") as source,snapshot.open("xb") as target:
                    fd=-1
                    hbytes=hashlib.sha256()
                    total=0
                    while part:=source.read(1024*1024):
                        total+=len(part)
                        require(total<=m["sizeBytes"],"SPOOL_APK_OVERSIZE")
                        hbytes.update(part)
                        target.write(part)
                    target.flush();os.fsync(target.fileno())
                require(total==m["sizeBytes"] and hbytes.hexdigest()==h,"SNAPSHOT_SHA256")
            finally:
                if fd>=0:os.close(fd)
            snapshot.chmod(0o600)
            require(sha_file(snapshot)==(m["sizeBytes"],h),"SNAPSHOT_SHA256")
            verify_apk(snapshot,code,h,m["sizeBytes"])
            fsynced_copy(snapshot,private)
    else:
        require(sha_file(private,0)==(m["sizeBytes"],h),"PRIVATE_CONFLICT")
        verify_apk(private,code,h,m["sizeBytes"])
    # Keep one root-owned internal candidate until the exact GitHub-approved
    # stable SHA is published. No separate owner APK or Basic-auth download route.
    atomic_bytes(PRIVATE/f"manifest-{code}-{h}.json",json_bytes(m))
    atomic_bytes(PRIVATE/f"source-{code}-{h}.json",json_bytes({
        "source_run":proof["workflow_run_id"],"source_commit":proof["source_commit"],
        "sha256":h,"version_code":code}))
    atomic_bytes(SPOOL/"receipts"/f"a1-{code}-{h}.json",json_bytes({
        "schema":1,"channel":"root-verified","signature_verified":True,
        "version_code":code,"sha256":h,"size":m["sizeBytes"],
        "source_run":proof["workflow_run_id"],"source_commit":proof["source_commit"]}))
    print("A1_497_ROOT_CANDIDATE_SIGNATURE_VERIFIED",code,h)

class NoRedirect(urllib.request.HTTPRedirectHandler):
    def redirect_request(self,*unused):return None

def https_read(url,limit,expected=None):
    require(url.startswith(ORIGIN+"/") and "\r" not in url and "\n" not in url,"HTTPS_URL")
    opener=urllib.request.build_opener(NoRedirect())
    headers={"Accept-Encoding":"identity","User-Agent":"CELIKOM-A1-Root-Publisher"}
    request=urllib.request.Request(url,headers=headers)
    with opener.open(request,timeout=180) as response:
        require(response.status==200 and response.geturl()==url,"HTTPS_NOT_200")
        data=response.read(limit+1)
        require(len(data)<=limit,"HTTPS_OVERSIZE")
    if expected is not None: require(hashlib.sha256(data).hexdigest()==expected,"HTTPS_DIGEST")
    return data

def approved():
    p=subprocess.run(["/usr/bin/git","-c","safe.directory="+str(MIRROR),
         "--git-dir="+str(MIRROR),"show","refs/heads/main:"+APPROVAL],
         capture_output=True,timeout=30)
    if p.returncode!=0:return None
    require(len(p.stdout)<=4096,"APPROVAL_TOO_LARGE")
    data=json.loads(p.stdout)
    require(type(data) is dict and set(data)=={"schema","channel","approved"}
            and data["schema"]==1 and data["channel"]=="stable","APPROVAL_SCHEMA")
    a=data["approved"]
    if a is None:return None
    require(type(a) is dict and set(a)=={"version_code","sha256","source_run","approval_run","owner_accepted"}
            and a["owner_accepted"] is True and
            type(a["approval_run"]) is int and a["approval_run"]>0 and
            type(a["version_code"]) is int and a["version_code"]>=24025626 and
            type(a["sha256"]) is str and SHA.fullmatch(a["sha256"]) is not None and
            type(a["source_run"]) is int and a["source_run"]>0,"APPROVAL_FIELDS")
    return a

def verify_approved_source_in_mirror(a, expected_source_commit):
    # The GitHub runner verifies the exact successful owner-approved run and
    # its approval event before it invokes this root-only promotion. Floki
    # trusts only the matching marker replicated from protected main, then
    # independently proves the candidate source is in that trusted history.
    require(type(a) is dict and a.get("owner_accepted") is True
            and type(a.get("approval_run")) is int and a["approval_run"]>0,
            "OWNER_APPROVAL_MARKER_INVALID")
    require(type(expected_source_commit) is str
            and re.fullmatch(r"[a-f0-9]{40}",expected_source_commit) is not None,
            "SOURCE_COMMIT_INVALID")
    def git(*args):
        return subprocess.run(
            ["/usr/bin/git","-c","safe.directory="+str(MIRROR),
             "--git-dir="+str(MIRROR),*args],
            capture_output=True,timeout=30)
    main=git("rev-parse","--verify","refs/heads/main")
    require(main.returncode==0 and
            re.fullmatch(r"[a-f0-9]{40}",main.stdout.decode("ascii","strict").strip()) is not None,
            "MIRROR_MAIN_UNAVAILABLE")
    main_sha=main.stdout.decode("ascii").strip()
    current=git("merge-base","--is-ancestor",expected_source_commit,main_sha)
    require(current.returncode==0,"SOURCE_COMMIT_NOT_IN_MAIN")
    print("A1_497_APPROVED_SOURCE_AND_BASELINE_VERIFIED_FROM_TRUSTED_MAIN_MIRROR",
          a["approval_run"],expected_source_commit,main_sha)

def promote(a):
    code,h=a["version_code"],a["sha256"]
    manifest_path=PRIVATE/f"manifest-{code}-{h}.json"
    m,_=exact_json(manifest_path,0)
    origin,_=exact_json(PRIVATE/f"source-{code}-{h}.json",0,4096)
    require(origin.get("source_run")==a["source_run"] and origin.get("sha256")==h
            and origin.get("version_code")==code,"APPROVED_SOURCE_RUN_MISMATCH")
    require(m["versionCode"]==code and m["apkSha256"]==h,"PRIVATE_MANIFEST_MISMATCH")
    apk=PRIVATE/"versions"/f"{code}-{h}.apk"
    require(sha_file(apk,0)==(m["sizeBytes"],h),"PRIVATE_APK_MISMATCH")
    verify_apk(apk,code,h,m["sizeBytes"])
    if (PUBLIC/"accepted.json").exists():
        old,_=exact_json(PUBLIC/"accepted.json",0,4096)
        require(old["versionCode"]<=code,"PUBLIC_DOWNGRADE")
        if old["versionCode"]==code:
            require(old["sha256"]==h,"SAME_CODE_DIFFERENT_APK")
            if old["https_verified"] is True:
                print("A1_497_STABLE_ALREADY_ACCEPTED",code,h)
                return
    # Root-owned signature receipt plus the exact protected-main approval marker
    # are the only promotion prerequisites; no owner-only HTTPS channel exists.
    receipt,_=exact_json(SPOOL/"receipts"/f"a1-{code}-{h}.json",0,4096)
    require(type(receipt) is dict and set(receipt)=={
        "schema","channel","signature_verified","version_code","sha256",
        "size","source_run","source_commit"} and
        receipt["schema"]==1 and receipt["channel"]=="root-verified" and
        receipt["signature_verified"] is True and receipt["version_code"]==code and
        receipt["sha256"]==h and receipt["size"]==m["sizeBytes"] and
        receipt["source_run"]==origin["source_run"] and
        receipt["source_commit"]==origin["source_commit"],
        "ROOT_SIGNATURE_RECEIPT_REQUIRED")
    # Re-check the approved source and baseline against Floki's trusted main mirror.
    verify_approved_source_in_mirror(a, origin["source_commit"])
    public_apk=PUBLIC/"versions"/f"{code}-{h}.apk"
    fsynced_copy(apk,public_apk,0)
    # Verify immutable HTTPS bytes BEFORE exposing new stable feed.
    https_read(m["apkUrl"],m["sizeBytes"],h)
    generic=PUBLIC/"CELIKOM-Android-stable.apk"
    feed=PUBLIC/"a1-stable.json"
    receipt=PUBLIC/"accepted.json"
    old_generic=generic if generic.exists() else None
    old_feed=feed.read_bytes() if feed.exists() else None
    # Backup the prior inode via an exclusive root-owned hardlink.
    backup=PUBLIC/(".a1-prior-"+os.urandom(8).hex())
    if old_generic is not None:os.link(generic,backup)
    try:
        atomic_link(public_apk,generic)
        https_read(ORIGIN+"/downloads/android/CELIKOM-Android-stable.apk",m["sizeBytes"],h)
        payload=json_bytes(m)
        atomic_bytes(feed,payload)
        require(https_read(ORIGIN+"/updates/android/a1-stable.json",16384)==payload,
                "PUBLIC_FEED_HTTPS_MISMATCH")
        receipt_data={"schema":1,"channel":"stable","https_verified":True,
            "versionCode":code,"versionName":m["versionName"],
            "sha256":h,"sizeBytes":m["sizeBytes"],"sourceRun":a["source_run"]}
        atomic_bytes(receipt,json_bytes(receipt_data))
    except BaseException:
        if backup.exists():atomic_link(backup,generic)
        elif generic.exists():generic.unlink()
        if old_feed is None:
            feed.unlink(missing_ok=True)
        else:atomic_bytes(feed,old_feed)
        raise
    finally:
        backup.unlink(missing_ok=True)
    print("A1_497_STABLE_OWNER_APPROVED_HTTPS_VERIFIED",code,h)

def cleanup_legacy_owner_channel():
    # Retire only the obsolete A1 manual-download endpoint and its A1-only files.
    site=Path("/etc/nginx/sites-available/celikom-site-https")
    removed_routes=0
    if site.exists() or site.is_symlink():
        st=file_info(site,0,max_size=2*1024*1024)
        before=site.read_text()
        lines=before.splitlines(keepends=True)
        output=[]
        index=0
        while index<len(lines):
            line=lines[index]
            if line.lstrip().startswith("location") and "/downloads/android/a1-owner/" in line:
                block=[]
                while index<len(lines):
                    current=lines[index]
                    block.append(current)
                    index+=1
                    if current.strip()=="}":
                        break
                require(bool(block) and block[-1].strip()=="}","OWNER_ROUTE_UNTERMINATED")
                joined="".join(block)
                require('auth_basic "CELIKOM Android manual owner APK";' in joined and
                        "celikom-a1-owner.htpasswd" in joined and
                        "/srv/celikom-releases/owner-downloads/" in joined,
                        "OWNER_ROUTE_NOT_OWNED")
                removed_routes+=1
                continue
            output.append(line)
            index+=1
        require(removed_routes in (0,2),"OWNER_ROUTE_COUNT")
        after="".join(output)
        require("/downloads/android/a1-owner/" not in after and
                "celikom-a1-owner.htpasswd" not in after,"OWNER_ROUTE_STILL_REFERENCED")
        if after!=before:
            fd,tmp=tempfile.mkstemp(prefix=".a1-owner-route-",dir=site.parent)
            try:
                with os.fdopen(fd,"wb") as target:
                    target.write(after.encode())
                    target.flush();os.fsync(target.fileno())
                os.chown(tmp,st.st_uid,st.st_gid)
                os.chmod(tmp,stat.S_IMODE(st.st_mode))
                os.replace(tmp,site)
                try:
                    subprocess.run(["/usr/sbin/nginx","-t"],capture_output=True,check=True,timeout=30)
                    subprocess.run(["/usr/bin/systemctl","reload","nginx"],capture_output=True,check=True,timeout=30)
                except BaseException:
                    atomic_bytes(site,before.encode())
                    subprocess.run(["/usr/sbin/nginx","-t"],capture_output=True,check=True,timeout=30)
                    raise
            finally:
                if os.path.lexists(tmp):os.unlink(tmp)
    removed_files=0
    if OWNER.exists() or OWNER.is_symlink():
        directory(OWNER,0)
        for entry in list(OWNER.iterdir()):
            if (entry.name in ("CELIKOM-A1-owner-latest.apk","a1-owner.json") or
                re.fullmatch(r"CELIKOM-A1-owner-[0-9]{8}-[a-f0-9]{64}\.apk",entry.name)):
                file_info(entry,0)
                entry.unlink()
                removed_files+=1
    removed_credentials=0
    for credential in (Path("/root/celikom-secrets/celikom-a1-owner-basic-verification.txt"),
                       Path("/etc/nginx/celikom-a1-owner.htpasswd")):
        if credential.exists() or credential.is_symlink():
            file_info(credential,0,max_size=4096)
            credential.unlink()
            removed_credentials+=1
    print("A1_497_LEGACY_PRIVATE_OWNER_CHANNEL_REMOVED",
          removed_routes,removed_files,removed_credentials)


def remove_stale_spool(folder,runner_uid,code,digest):
    # These are obsolete, unapproved runner artifacts. Their historical
    # manifests may use older schemas, so do not run today's release validator
    # against them. Identify only the exact old spool layout and remove it.
    directory(folder,runner_uid,0o700)
    apk_name=f"CELIKOM-A1-497-{code}-UPDATE-CENTER-OWNER-CANDIDATE.apk"
    expected={apk_name,"manifest.json","BUILD-PROVENANCE.json"}
    entries=list(folder.iterdir())
    require({item.name for item in entries}==expected,"STALE_SPOOL_CONTENTS")
    for item in entries:
        s=item.lstat()
        require(stat.S_ISREG(s.st_mode) and s.st_uid==runner_uid
                and stat.S_IMODE(s.st_mode)==0o600,"STALE_SPOOL_UNSAFE_FILE")
    shutil.rmtree(folder)
    print("A1_497_STALE_UNAPPROVED_SPOOL_REMOVED",code,digest)


def main():
    require(os.geteuid()==0,"ROOT_REQUIRED")
    directory(PRIVATE,0)
    directory(PRIVATE/"versions",0)
    directory(PUBLIC,0)
    directory(PUBLIC/"versions",0)
    spool=SPOOL.lstat()
    require(stat.S_ISDIR(spool.st_mode) and spool.st_uid!=0
            and stat.S_IMODE(spool.st_mode)==0o700,"SPOOL_DIRECTORY")
    directory(SPOOL/"receipts",0,0o755)
    lockfd=os.open(PRIVATE/".release.lock",os.O_CREAT|os.O_RDWR|os.O_NOFOLLOW,0o600)
    try:
        fcntl.flock(lockfd,fcntl.LOCK_EX|fcntl.LOCK_NB)
        cleanup_legacy_owner_channel()
        a=approved()
        if a is None:
            print("A1_497_NO_APPROVED_STABLE_CANDIDATE")
            return
        folders=[entry for entry in SPOOL.iterdir() if entry.name!="receipts"]
        for folder in folders:
            label=LABEL.fullmatch(folder.name)
            require(label is not None,"UNEXPECTED_SPOOL_MEMBER")
            code,digest=int(label.group(1)),label.group(2)
            if code<a["version_code"]:
                remove_stale_spool(folder,spool.st_uid,code,digest)
            elif code==a["version_code"]:
                require(digest==a["sha256"],"APPROVED_CODE_HASH_MISMATCH")
                stage_one(folder,spool.st_uid)
                shutil.rmtree(folder)
            else:
                print("A1_497_FUTURE_UNAPPROVED_SPOOL_IGNORED",code)
        if os.environ.get("A1_497_ROOT_PROMOTION_AUTHORIZED")=="1":
            promote(a)
        else:
            print("A1_497_APPROVED_CANDIDATE_WAITING_FOR_PUBLICATION_WORKFLOW",
                  a["version_code"])
    finally:os.close(lockfd)

if __name__=="__main__":main()
