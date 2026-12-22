#!/bin/bash
set -Eeuo pipefail
umask 077
# A1_497_GH_API_READONLY_APPROVAL_BRIDGE
python3 - <<'PY'
import hashlib, importlib.util, json, os, pathlib, re, shutil, stat
import subprocess, sys, tempfile, urllib.error, urllib.parse, urllib.request, zipfile

CODE=24025636
SHA="ab14ee520c002341129b7c2aff70c3c22e670a813f77a5282adefbc605d0254e"
APK_NAME="CELIKOM-A1-497-24025636-UPDATE-CENTER-OWNER-CANDIDATE.apk"
APK_SIZE=72540198
SOURCE_RUN=51150593967
VERIFY_RUN=51152348121
SOURCE_COMMIT="fad7b5c33518dcec25516cfe242762e55b84e8de"
BUILD_ARTIFACT=17584964073
VERIFY_ARTIFACT=17587367331
ROOT_BLOB="9a7c6ff180e7f26cf4eea6915a2db27e308cc6a3"
CERT="048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf"
REPO="manufact-test/nomusic"
DEST=pathlib.Path("/usr/local/lib/celikom-android-a1/consumer.py")
PRIVATE=pathlib.Path("/srv/celikom-releases/private/android-a1")
PUBLIC=pathlib.Path("/srv/celikom-releases/public/android-a1-stable")
SPOOL=pathlib.Path("/srv/celikom/ci-runner/runner/celikom-a1-497-spool")
MIRROR=pathlib.Path("/home/celikom-mirror/github-mirror.git")
TOKEN=os.environ.get("CELIKOM_A1_GH_READ_TOKEN","")

def require(ok,why):
    if not ok: raise RuntimeError("A1_506_ROOT_INTAKE_"+why)

require(16<=len(TOKEN)<=2048 and all(33<=ord(c)<=126 for c in TOKEN),"GITHUB_TOKEN_MISSING")

class NoRedirect(urllib.request.HTTPRedirectHandler):
    def redirect_request(self,*unused): return None
no_redirect=urllib.request.build_opener(NoRedirect())

def gh_json(path):
    require(path.startswith("/repos/"+REPO+"/"),"API_PATH")
    url="https://api.github.com"+path
    req=urllib.request.Request(url,headers={
        "Authorization":"Bearer "+TOKEN,
        "Accept":"application/vnd.github+json",
        "X-GitHub-Api-Version":"2022-11-28",
        "User-Agent":"CELIKOM-A1-506-Root-Artifact-Intake"})
    with urllib.request.urlopen(req,timeout=45) as response:
        require(response.status==200 and response.geturl()==url,"API_STATUS")
        raw=response.read(150001)
    require(len(raw)<150000,"API_OVERSIZE")
    return json.loads(raw)

def gh_run(run_id,workflow,source=False):
    run=gh_json("/repos/"+REPO+"/actions/runs/"+str(run_id))
    require(run.get("status")=="completed" and run.get("conclusion")=="success","RUN_NOT_SUCCESS")
    require(run.get("head_repository",{}).get("full_name")==REPO
            and run.get("head_branch")=="main"
            and run.get("path","").split("@")[0]==workflow,"RUN_IDENTITY")
    if source: require(run.get("head_sha")==SOURCE_COMMIT,"SOURCE_COMMIT_MISMATCH")
    print("A1_506_ROOT_INTAKE_GITHUB_RUN_PASS",run_id,flush=True)
    return run

gh_run(SOURCE_RUN,".github/workflows/android-a1-497-owner-private.yml",True)
gh_run(VERIFY_RUN,".github/workflows/android-a1-497-owner-stage.yml",False)

def stream_to(response,dest,limit,expected=None):
    total=0
    with open(dest,"xb") as out:
        while True:
            part=response.read(1024*1024)
            if not part: break
            total+=len(part)
            require(total<=limit,"ARTIFACT_OVERSIZE")
            out.write(part)
        out.flush()
        os.fsync(out.fileno())
    require(total>0 and (expected is None or total==expected),"ARTIFACT_SIZE")
    return total

def download_artifact(artifact_id,expected_name,expected_run,expected_size,dest):
    meta=gh_json("/repos/"+REPO+"/actions/artifacts/"+str(artifact_id))
    require(meta.get("id")==artifact_id and meta.get("name")==expected_name
            and meta.get("expired") is False
            and meta.get("size_in_bytes")==expected_size
            and (meta.get("workflow_run") or {}).get("id")==expected_run,
            "ARTIFACT_METADATA")
    url="https://api.github.com/repos/"+REPO+"/actions/artifacts/"+str(artifact_id)+"/zip"
    req=urllib.request.Request(url,headers={
        "Authorization":"Bearer "+TOKEN,
        "Accept":"application/vnd.github+json",
        "X-GitHub-Api-Version":"2022-11-28",
        "User-Agent":"CELIKOM-A1-506-Root-Artifact-Intake"})
    location=None
    try:
        with no_redirect.open(req,timeout=60) as response:
            require(response.status==200,"ARTIFACT_API_STATUS")
            actual=stream_to(response,dest,expected_size,expected_size)
    except urllib.error.HTTPError as error:
        require(error.code==302,"ARTIFACT_REDIRECT_STATUS")
        location=error.headers.get("Location","")
        parsed=urllib.parse.urlparse(location)
        require(parsed.scheme=="https" and parsed.hostname is not None
                and parsed.hostname.startswith("productionresultssa")
                and parsed.hostname.endswith(".blob.core.windows.net")
                and not parsed.username and not parsed.password,
                "ARTIFACT_REDIRECT_HOST")
        blob_req=urllib.request.Request(location,headers={
            "Accept-Encoding":"identity","User-Agent":"CELIKOM-A1-506-Root-Artifact-Intake"})
        with no_redirect.open(blob_req,timeout=240) as response:
            require(response.status==200,"ARTIFACT_BLOB_STATUS")
            actual=stream_to(response,dest,expected_size,expected_size)
    print("A1_506_ROOT_INTAKE_ARTIFACT_DOWNLOADED",artifact_id,actual,flush=True)
    return dest

def extract_exact(zip_path,expected_names,dest,expected_sizes):
    with zipfile.ZipFile(zip_path,"r") as archive:
        infos=archive.infolist()
        names=[x.filename for x in infos]
        require(len(names)==len(expected_names) and set(names)==set(expected_names),
                "ARTIFACT_FILE_SET")
        for info in infos:
            name=info.filename
            mode=(info.external_attr>>16)&0xffff
            require(name in expected_names and "/" not in name and "\\" not in name
                    and name not in (".","..") and not info.is_dir()
                    and not stat.S_ISLNK(mode) and not (info.flag_bits&1),
                    "ARTIFACT_ENTRY_UNSAFE")
            require(info.file_size==expected_sizes[name],"ARTIFACT_ENTRY_SIZE")
            target=dest/name
            h=hashlib.sha256()
            total=0
            with archive.open(info,"r") as source, open(target,"xb") as output:
                while True:
                    part=source.read(1024*1024)
                    if not part: break
                    total+=len(part)
                    require(total<=info.file_size,"ARTIFACT_ENTRY_OVERSIZE")
                    h.update(part);output.write(part)
                output.flush();os.fsync(output.fileno())
            require(total==info.file_size,"ARTIFACT_ENTRY_TRUNCATED")
            os.chmod(target,0o600)
            print("A1_506_ROOT_INTAKE_ENTRY_VERIFIED",name,total,h.hexdigest(),flush=True)

with tempfile.TemporaryDirectory(prefix="celikom-a1-506-root-intake-",dir="/root") as temp_name:
    temp=pathlib.Path(temp_name)
    os.chmod(temp,0o700)
    build_zip=download_artifact(BUILD_ARTIFACT,
        "celikom-a1-497-24025636-update-center-owner-test-private",
        SOURCE_RUN,52661575,temp/"build.zip")
    verify_zip=download_artifact(VERIFY_ARTIFACT,
        "celikom-a1-497-24025636-exact-unpublished-ota-metadata",
        VERIFY_RUN,463,temp/"verify.zip")
    build_dir=temp/"build";verify_dir=temp/"verify"
    build_dir.mkdir(mode=0o700);verify_dir.mkdir(mode=0o700)
    extract_exact(build_zip,[
        "A1-497-EXACT-SCOPE-PROOF.json","BUILD-PROVENANCE.json",APK_NAME,
        "README-A1-405-RU.txt","SHA256SUMS.txt"],build_dir,{
        "A1-497-EXACT-SCOPE-PROOF.json":2848,"BUILD-PROVENANCE.json":2337,
        APK_NAME:APK_SIZE,"README-A1-405-RU.txt":1226,"SHA256SUMS.txt":603})
    extract_exact(verify_zip,["a1-stable-UNPUBLISHED.json"],verify_dir,
        {"a1-stable-UNPUBLISHED.json":485})
    manifest=json.loads((verify_dir/"a1-stable-UNPUBLISHED.json").read_text())
    proof=json.loads((build_dir/"BUILD-PROVENANCE.json").read_text())
    scope=json.loads((build_dir/"A1-497-EXACT-SCOPE-PROOF.json").read_text())
    require(manifest=={
        "apkSha256":SHA,
        "apkUrl":f"https://celikom.com/releases/android/a1/{CODE}-{SHA}.apk",
        "channel":"stable","enabled":True,"minSdk":28,"notesRu":"",
        "packageName":"pro.celikom.yandex.nativeclonelab","schemaVersion":1,
        "signerSha256":CERT,"sizeBytes":APK_SIZE,"versionCode":CODE,
        "versionName":"100.8"},"VERIFIED_MANIFEST")
    require(proof.get("schema")==1 and proof.get("source_repository")==REPO
            and proof.get("source_branch")=="main" and proof.get("source_commit")==SOURCE_COMMIT
            and proof.get("source_version_code")==str(CODE)
            and proof.get("version_code")==str(CODE)
            and proof.get("workflow_run_id")==SOURCE_RUN
            and proof.get("workflow_run_attempt")==1
            and proof.get("apk")==APK_NAME and proof.get("apk_sha256")==SHA
            and proof.get("apk_size")==APK_SIZE and proof.get("owner_signer_verified") is True
            and proof.get("owner_signer_sha256")==CERT and proof.get("install_mode")=="UPDATE_EXISTING"
            and proof.get("distribution_only") is True and proof.get("product_release") is False,
            "BUILD_PROVENANCE")
    require(scope.get("schema")==1 and scope.get("status")=="PASS"
            and scope.get("source")==SOURCE_COMMIT
            and scope.get("candidate_versionCode")==CODE,"EXACT_SCOPE_PROOF")
    sums=(build_dir/"SHA256SUMS.txt").read_text()
    for name in [APK_NAME,"BUILD-PROVENANCE.json","A1-497-EXACT-SCOPE-PROOF.json","README-A1-405-RU.txt"]:
        digest=hashlib.sha256((build_dir/name).read_bytes()).hexdigest()
        require(any(line.startswith(digest+"  ") and line.endswith(name) for line in sums.splitlines()),
                "SHA256SUMS_"+name)
    apk=build_dir/APK_NAME
    require(hashlib.sha256(apk.read_bytes()).hexdigest()==SHA and apk.stat().st_size==APK_SIZE,
            "APK_BYTES")

    # Refresh the read-only mirror, then pin the installed root consumer to the
    # exact audited source blob before accepting any runner artifact bytes.
    subprocess.run(["/usr/bin/systemctl","start","celikom-mirror-sync.service"],
                   check=True,timeout=240)
    source=subprocess.run(["/usr/bin/git","-c","safe.directory="+str(MIRROR),
        "--git-dir="+str(MIRROR),"merge-base","--is-ancestor",SOURCE_COMMIT,"refs/heads/main"],
        capture_output=True,timeout=45)
    require(source.returncode==0,"SOURCE_NOT_IN_MAIN_MIRROR")
    blob=subprocess.run(["/usr/bin/git","-c","safe.directory="+str(MIRROR),
        "--git-dir="+str(MIRROR),"show",SOURCE_COMMIT+":.github/scripts/floki-a1-497-release-root.py"],
        capture_output=True,timeout=45,check=True).stdout
    git_blob=hashlib.sha1(b"blob "+str(len(blob)).encode()+bytes([0])+blob).hexdigest()
    require(git_blob==ROOT_BLOB,"SOURCE_ROOT_CONSUMER_BLOB")
    st=DEST.lstat()
    require(stat.S_ISREG(st.st_mode) and not DEST.is_symlink() and st.st_uid==0
            and not st.st_mode&0o022,"ROOT_CONSUMER_UNSAFE")
    installed=DEST.read_bytes()
    installed_blob=hashlib.sha1(b"blob "+str(len(installed)).encode()+bytes([0])+installed).hexdigest()
    require(installed_blob==ROOT_BLOB,"INSTALLED_ROOT_CONSUMER_BLOB")
    spec=importlib.util.spec_from_file_location("celikom_a1_root_consumer",DEST)
    consumer=importlib.util.module_from_spec(spec);spec.loader.exec_module(consumer)

    # The existing public release must remain 100.7 during this preapproval stage.
    accepted_path=PUBLIC/"accepted.json";feed_path=PUBLIC/"a1-stable.json"
    require(accepted_path.is_file() and feed_path.is_file(),"CURRENT_STABLE_MISSING")
    accepted=json.loads(accepted_path.read_text(encoding="utf-8"))
    feed=json.loads(feed_path.read_text(encoding="utf-8"))
    old_sha="f1030468d0cf2bc1a7f0b7868f2ef94f156e1ac7ba0f5ba9818d7868ba0648c6"
    require(accepted.get("channel")=="stable" and accepted.get("https_verified") is True
            and accepted.get("versionCode")==24025635 and accepted.get("sha256")==old_sha,
            "CURRENT_STABLE_BASELINE_CHANGED")
    require(feed.get("versionCode")==24025635 and feed.get("apkSha256")==old_sha,
            "PUBLIC_FEED_BASELINE_CHANGED")
    old_approval=consumer.approved()
    require(old_approval.get("version_code")==24025635 and old_approval.get("sha256")==old_sha,
            "PREAPPROVAL_MARKER_NOT_1007")

    spool_st=SPOOL.lstat()
    require(stat.S_ISDIR(spool_st.st_mode) and not SPOOL.is_symlink()
            and spool_st.st_uid!=0 and stat.S_IMODE(spool_st.st_mode)==0o700,
            "ROOT_SPOOL_IDENTITY")
    runner_uid=spool_st.st_uid
    target=SPOOL/f"a1-{CODE}-{SHA}"
    require(not target.exists() and not target.is_symlink(),"ROOT_SPOOL_TARGET_ALREADY_EXISTS")
    incoming=pathlib.Path(tempfile.mkdtemp(prefix=".incoming-a1-506-",dir=SPOOL))
    try:
        files=[
            (apk,incoming/APK_NAME),
            (verify_dir/"a1-stable-UNPUBLISHED.json",incoming/"manifest.json"),
            (build_dir/"BUILD-PROVENANCE.json",incoming/"BUILD-PROVENANCE.json")]
        for source_file,destination in files:
            with source_file.open("rb") as src, destination.open("xb") as dst:
                shutil.copyfileobj(src,dst,1024*1024);dst.flush();os.fsync(dst.fileno())
            os.chown(destination,runner_uid,-1);os.chmod(destination,0o600)
        os.chown(incoming,runner_uid,-1);os.chmod(incoming,0o700)
        os.rename(incoming,target)
        dfd=os.open(SPOOL,os.O_RDONLY|os.O_DIRECTORY)
        try:os.fsync(dfd)
        finally:os.close(dfd)
    except BaseException:
        if incoming.exists():shutil.rmtree(incoming)
        raise
    print("A1_506_ROOT_SPOOL_EXACT_GITHUB_ARTIFACT_STAGED_AS_UNTRUSTED_DATA",CODE,SHA,flush=True)

    # Root consumer independently imports, verifies signer/package/SHA, creates
    # root-owned receipt and Basic-protected private HTTPS; existing 100.7 marker
    # is idempotently accepted, so this call cannot expose 100.8 publicly.
    subprocess.run([sys.executable,str(DEST)],check=True,timeout=780)
    manifest_path=PRIVATE/f"manifest-{CODE}-{SHA}.json"
    origin_path=PRIVATE/f"source-{CODE}-{SHA}.json"
    private_apk=PRIVATE/"versions"/f"{CODE}-{SHA}.apk"
    m,_=consumer.exact_json(manifest_path,0)
    origin,_=consumer.exact_json(origin_path,0,4096)
    require(m.get("versionCode")==CODE and m.get("versionName")=="100.8"
            and m.get("apkSha256")==SHA and m.get("sizeBytes")==APK_SIZE,
            "ROOT_PRIVATE_MANIFEST")
    require(origin.get("source_run")==SOURCE_RUN and origin.get("source_commit")==SOURCE_COMMIT
            and origin.get("version_code")==CODE and origin.get("sha256")==SHA,
            "ROOT_SOURCE_PROVENANCE")
    consumer.verify_apk(private_apk,CODE,SHA,APK_SIZE)
    consumer.verify_root_owner_receipt(m,origin)
    after=json.loads(accepted_path.read_text(encoding="utf-8"))
    after_feed=json.loads(feed_path.read_text(encoding="utf-8"))
    require(after.get("versionCode")==24025635 and after.get("sha256")==old_sha
            and after.get("https_verified") is True
            and after_feed.get("versionCode")==24025635 and after_feed.get("apkSha256")==old_sha,
            "PUBLIC_STABLE_CHANGED_BEFORE_APPROVAL")
    print("A1_506_ROOT_1008_RECEIPT_SIGNER_PRIVATE_HTTPS_PASS",CODE,SHA,APK_SIZE,flush=True)
    print("A1_506_PUBLIC_STABLE_UNCHANGED_AT_1007_OWNER_APPROVAL_REQUIRED",flush=True)
PY
