#!/usr/bin/env python3
"""A1 owner-only import + owner-approved stable promotion on Floki.

Only a separately installed root-owned service may run this. Runner artifacts
are DATA, never trusted code. No effects on legacy Android or Windows.
"""
import base64
import urllib.error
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
OWNER=Path("/srv/celikom-releases/owner-downloads")
PUBLIC=Path("/srv/celikom-releases/public/android-a1-stable")
MIRROR=Path("/home/celikom-mirror/github-mirror.git")
APPROVAL=".github/release/android-a1-customer-stable.json"
APPROVAL_BRANCH="feature/android-main-update-center-20261220"
BASIC=Path("/root/celikom-secrets/celikom-a1-owner-basic-verification.txt")
PKG="pro.celikom.yandex.nativeclonelab"
CERT="048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf"
BASELINE_VERSION_CODE=24025630
BASELINE_SOURCE_COMMIT="8b5f42e511df79c76ae6a33ea94d54d17fd93b5b"
MIN_PROMOTION_VERSION_CODE=24025637
ORIGIN="https://celikom.com"
SHA=re.compile(r"[a-f0-9]{64}\Z")
LABEL=re.compile(r"a1-(24025[0-9]{3})-([a-f0-9]{64})\Z")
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
            proof.get("source_branch") in ("main","feature/android-main-update-center-20261220") and
            proof.get("source_version_code")==str(code) and
            proof.get("apk_sha256")==h and proof.get("apk_size")==m["sizeBytes"] and
            proof.get("owner_signer_verified") is True and
            proof.get("owner_signer_sha256")==CERT and
            proof.get("install_mode")=="UPDATE_EXISTING" and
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

def make_owner_manifest(m):
    owner=dict(m)
    owner["channel"]="owner"
    owner["apkUrl"]=f'{ORIGIN}/downloads/android/a1-owner/{m["versionCode"]}-{m["apkSha256"]}.apk'
    return owner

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
    # Basic protected file downloads for manual owner installation only; no private OTA feed.
    user_apk=OWNER/f"CELIKOM-A1-owner-{code}-{h}.apk"
    fsynced_copy(private,user_apk,0)
    current=OWNER/"a1-owner.json"
    if current.exists():
        old,_=exact_json(current,0)
        require(old["versionCode"]<=code,"OWNER_DOWNGRADE")
        if old["versionCode"]==code:
            require(old["apkSha256"]==h,"OWNER_SAME_CODE_CONFLICT")
    latest=OWNER/"CELIKOM-A1-owner-latest.apk"
    prior_link=OWNER/(".a1-owner-prior-"+os.urandom(8).hex())
    prior_feed=current.read_bytes() if current.exists() else None
    if latest.exists():os.link(latest,prior_link)
    try:
        atomic_link(user_apk,latest)
        private_manifest=make_owner_manifest(m)
        atomic_bytes(current,json_bytes(private_manifest))
        # Never claim private delivery without the real HTTPS 401 + credentialed SHA test.
        owner_https_check(m)
        atomic_bytes(PRIVATE/f"manifest-{code}-{h}.json",json_bytes(m))
        atomic_bytes(PRIVATE/f"source-{code}-{h}.json",json_bytes({
            "source_run":proof["workflow_run_id"],"source_commit":proof["source_commit"],
            "sha256":h,"version_code":code}))
        atomic_bytes(SPOOL/"receipts"/f"a1-{code}-{h}.json",json_bytes({
            "schema":1,"channel":"owner-only","https_verified":True,
            "version_code":code,"sha256":h,"size":m["sizeBytes"],
            "source_run":proof["workflow_run_id"],"source_commit":proof["source_commit"]}))
    except BaseException:
        if prior_link.exists():atomic_link(prior_link,latest)
        else:latest.unlink(missing_ok=True)
        if prior_feed is None:current.unlink(missing_ok=True)
        else:atomic_bytes(current,prior_feed)
        raise
    finally:
        prior_link.unlink(missing_ok=True)
    print("A1_497_ROOT_PRIVATE_OWNER_STAGED_HTTPS_VERIFIED",code,h)

class NoRedirect(urllib.request.HTTPRedirectHandler):
    def redirect_request(self,*unused):return None

def owner_authorization():
    s=file_info(BASIC,0,min_size=20,max_size=4096)
    require(stat.S_IMODE(s.st_mode)==0o600,"OWNER_CREDENTIALS_MODE")
    lines=BASIC.read_text().splitlines()
    values={}
    for line in lines:
        match=re.fullmatch(r"\s*(HTTP Basic username|HTTP Basic password)\s*[:=]\s*(.*?)\s*",line,re.I)
        if match:values[match[1].lower()]=match[2]
    require(set(values)=={"http basic username","http basic password"}
            and all(values.values()),"OWNER_CREDENTIALS")
    return "Basic "+base64.b64encode(
        (values["http basic username"]+":"+values["http basic password"]).encode()).decode()

def owner_https_check(m):
    code,h=m["versionCode"],m["apkSha256"]
    urls=[
        f"{ORIGIN}/downloads/android/a1-owner/{code}-{h}.apk",
        f"{ORIGIN}/downloads/android/a1-owner/latest.apk"]
    for url in urls:
        try:
            https_read(url,4096)
            require(False,"OWNER_ROUTE_PUBLICLY_VISIBLE")
        except urllib.error.HTTPError as error:
            require(error.code==401,"OWNER_ROUTE_NOT_401")
    for url in urls: https_read(url,m["sizeBytes"],m["apkSha256"],private=True)

def https_read(url,limit,expected=None,private=False):
    require(url.startswith(ORIGIN+"/") and "\r" not in url and "\n" not in url,"HTTPS_URL")
    opener=urllib.request.build_opener(NoRedirect())
    headers={"Accept-Encoding":"identity","User-Agent":"CELIKOM-A1-Root-Publisher"}
    if private:headers["Authorization"]=owner_authorization()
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

def check_real_github_approval(a, expected_source_commit):
    # Only the existing owner-authorized Floki maintenance transport can pass
    # a fresh GitHub Actions token into this one root invocation (never on disk).
    # systemd timer has no token and must fail closed on a pending approval.
    run_id=a["approval_run"]
    token=os.environ.get("CELIKOM_A1_GH_READ_TOKEN","")
    require(16<=len(token)<=2048 and all(33<=ord(char)<=126 for char in token),
            "AUTHENTICATED_GITHUB_API_TOKEN_REQUIRED")
    base="https://api.github.com/repos/manufact-test/nomusic"
    opener=urllib.request.build_opener(NoRedirect())
    def github_json(path):
        url=base+path
        request=urllib.request.Request(url,headers={
            "Authorization":"Bearer "+token,
            "User-Agent":"CELIKOM-A1-Root-Protected-Approval-Audit",
            "Accept":"application/vnd.github+json",
            "X-GitHub-Api-Version":"2022-11-28"})
        with opener.open(request,timeout=30) as response:
            require(response.status==200 and response.geturl()==url,
                    "GITHUB_APPROVAL_API_RESPONSE")
            # GitHub Compare responses include a bounded files summary and
            # can exceed 32 KB. Keep the 32 KB cap everywhere else.
            limit=2_000_000 if path.startswith("/compare/") else 32768
            raw=response.read(limit+1)
            require(len(raw)<=limit,"GITHUB_APPROVAL_API_OVERSIZE")
            return json.loads(raw)
    run=github_json("/actions/runs/"+str(run_id))
    require(type(run) is dict
            and run.get("head_repository",{}).get("full_name")=="manufact-test/nomusic"
            and run.get("head_branch")==APPROVAL_BRANCH
            and str(run.get("path","")).split("@")[0]==
                ".github/workflows/android-a1-497-protected-promotion.yml"
            and run.get("event")=="push"
            and run.get("status") in ("in_progress","completed")
            and run.get("conclusion") not in ("failure","cancelled")
            and re.fullmatch(r"[a-f0-9]{40}",str(run.get("head_sha",""))) is not None,
            "GITHUB_APPROVAL_SOURCE")
    # Prove ancestry using GitHub Compare instead of traversing a potentially
    # very large merge graph on the production server.
    comparison=github_json(
        "/compare/"+BASELINE_SOURCE_COMMIT+"..."+expected_source_commit+"?per_page=1")
    require(type(comparison) is dict,"GITHUB_APPROVAL_COMMIT_COMPARE_INVALID")
    base_commit=comparison.get("base_commit")
    merge_base=comparison.get("merge_base_commit")
    require(type(base_commit) is dict and base_commit.get("sha")==BASELINE_SOURCE_COMMIT
            and type(merge_base) is dict and merge_base.get("sha")==BASELINE_SOURCE_COMMIT,
            "GITHUB_APPROVAL_BASELINE_NOT_ANCESTOR")
    ahead=comparison.get("ahead_by")
    behind=comparison.get("behind_by")
    total=comparison.get("total_commits")
    require(comparison.get("status")=="ahead"
            and type(ahead) is int and ahead>0
            and type(behind) is int and behind==0
            and type(total) is int and total==ahead,
            "GITHUB_APPROVAL_BASELINE_NOT_ANCESTOR")
    events=github_json("/actions/runs/"+str(run_id)+"/approvals")
    require(type(events) is list and any(
        item.get("state")=="approved"
        and (item.get("user") or {}).get("login")=="manufact-test"
        and any(env.get("name")=="android-stable-production"
                for env in item.get("environments",[]))
        for item in events),"GITHUB_OWNER_APPROVAL_NOT_FOUND")
    env=github_json("/environments/android-stable-production")
    require(any(rule.get("type")=="required_reviewers"
                and any(reviewer.get("type")=="User"
                        and (reviewer.get("reviewer") or {}).get("login")=="manufact-test"
                        for reviewer in rule.get("reviewers",[]))
                for rule in env.get("protection_rules",[])),
            "GITHUB_OWNER_REVIEW_RULE_MISSING")
    request=github_json("/contents/.github/release/android-a1-497-promotion-request.json?ref="+run["head_sha"])
    require(request.get("encoding")=="base64" and
            type(request.get("content")) is str,"GITHUB_APPROVAL_REQUEST_MISSING")
    raw=base64.b64decode(request["content"])
    require(len(raw)<4096,"GITHUB_APPROVAL_REQUEST_OVERSIZE")
    pinned=json.loads(raw)
    require(type(pinned) is dict and set(pinned)=={
                "schema","channel","version_code","sha256","source_run","source_commit",
                "baseline_version_code","baseline_source_commit","ota_test_after_promotion","publish"}
            and pinned.get("schema")==2 and pinned.get("channel")=="stable"
            and pinned.get("publish") is True and pinned.get("ota_test_after_promotion") is True
            and pinned.get("baseline_version_code")==BASELINE_VERSION_CODE
            and pinned.get("baseline_source_commit")==BASELINE_SOURCE_COMMIT
            and type(pinned.get("version_code")) is int
            and pinned["version_code"]>=MIN_PROMOTION_VERSION_CODE
            and pinned.get("version_code")==a["version_code"]
            and pinned.get("sha256")==a["sha256"]
            and pinned.get("source_run")==a["source_run"]
            and pinned.get("source_commit")==expected_source_commit,
            "GITHUB_APPROVED_APK_NOT_PINNED_TO_RUN")
    print("A1_497_GITHUB_OWNER_DEPLOYMENT_APPROVAL_INDEPENDENTLY_VERIFIED",run_id)

def verify_root_owner_receipt(m,origin):
    code,h=m["versionCode"],m["apkSha256"]
    path=SPOOL/"receipts"/f"a1-{code}-{h}.json"
    receipt,_=exact_json(path,0,4096)
    require(type(receipt) is dict and set(receipt)=={
        "schema","channel","https_verified","version_code","sha256",
        "size","source_run","source_commit"} and
        receipt["schema"]==1 and receipt["channel"]=="owner-only"
        and receipt["https_verified"] is True
        and receipt["version_code"]==code and receipt["sha256"]==h
        and receipt["size"]==m["sizeBytes"]
        and receipt["source_run"]==origin["source_run"]
        and receipt["source_commit"]==origin["source_commit"],
        "ROOT_OWNER_HTTPS_RECEIPT_REQUIRED")
    # Repeat the actual Basic-protected 401/200 + byte-for-byte HTTPS check
    # at the moment of promotion; a runner cannot supply this proof.
    owner_https_check(m)
    print("A1_497_ROOT_ORIGIN_PRIVATE_HTTPS_RECEIPT_REVERIFIED",code,h)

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
    # Never trust a runner-origin receipt or an approval marker alone.
    verify_root_owner_receipt(m,origin)
    # Before any public file, ask GitHub itself for the approved deployment.
    check_real_github_approval(a, origin["source_commit"])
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

def main():
    require(os.geteuid()==0,"ROOT_REQUIRED")
    directory(PRIVATE,0)
    directory(PRIVATE/"versions",0)
    directory(OWNER,0)
    directory(PUBLIC,0)
    directory(PUBLIC/"versions",0)
    spool=SPOOL.lstat()
    require(stat.S_ISDIR(spool.st_mode) and spool.st_uid!=0
            and stat.S_IMODE(spool.st_mode)==0o700,"SPOOL_DIRECTORY")
    directory(SPOOL/"receipts",0,0o755)
    lockfd=os.open(PRIVATE/".release.lock",os.O_CREAT|os.O_RDWR|os.O_NOFOLLOW,0o600)
    try:
        fcntl.flock(lockfd,fcntl.LOCK_EX|fcntl.LOCK_NB)
        folders=[entry for entry in SPOOL.iterdir() if entry.name!="receipts"]
        require(len(folders)<=16,"SPOOL_TOO_MANY")
        for folder in folders:
            label=LABEL.fullmatch(folder.name)
            require(label is not None,"UNEXPECTED_SPOOL_MEMBER")
            if int(label.group(1))<24025626:
                print("A1_497_RETIRED_PRIVATE_SPOOL_IGNORED",label.group(1))
                continue
            stage_one(folder,spool.st_uid)
            # Root has verified and retained its own immutable exact copy.
            shutil.rmtree(folder)
        a=approved()
        if a is not None:
            # Timer is intentionally NOT authorized to expose a public release.
            # Only the existing owner-controlled maintenance invocation with
            # temporary authenticated GitHub API access may promote.
            if (PUBLIC/"accepted.json").exists() or os.environ.get("CELIKOM_A1_GH_READ_TOKEN"):
                promote(a)
            else:
                print("A1_497_APPROVAL_SEEN_WAITING_FOR_AUTHORIZED_ROOT_PROMOTION",a["version_code"])
    finally:os.close(lockfd)

if __name__=="__main__":main()
