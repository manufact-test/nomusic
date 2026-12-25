#!/usr/bin/env python3
"""Stage verified signed A1 APK as non-executable data for independent root import."""
import argparse
import hashlib
import json
import os
from pathlib import Path
import re
import shutil
import stat
import tempfile

SPOOL=Path("/home/runner/celikom-a1-497-spool")
CERT="048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf"
PKG="pro.celikom.yandex.nativeclonelab"
SHA=re.compile(r"[a-f0-9]{64}\Z")
NAME=re.compile(r"CELIKOM-A1-497-([0-9]{8})-UPDATE-CENTER-OWNER-CANDIDATE\.apk\Z")

def check(ok,reason):
    if not ok: raise ValueError("A1_497_RUNNER_"+reason)

def file_sha(file):
    s=file.lstat()
    check(stat.S_ISREG(s.st_mode) and not s.st_mode&0o022 and
          1024*1024<=s.st_size<=200*1024*1024,"UNSAFE_APK")
    sha=hashlib.sha256()
    with file.open("rb") as f:
        while part:=f.read(1024*1024):sha.update(part)
    again=file.lstat()
    check((again.st_dev,again.st_ino,again.st_size,again.st_mtime_ns)==
          (s.st_dev,s.st_ino,s.st_size,s.st_mtime_ns),"APK_CHANGED")
    return s.st_size,sha.hexdigest()

def friendly_version(code):
    return f"100.{max(0,code-24025628)}"

def validate(m,proof,filename):
    check(type(m) is dict and type(proof) is dict,"INVALID_JSON")
    code=m.get("versionCode")
    h=m.get("apkSha256")
    check(type(code) is int and code>=24025626 and code<=2147483647 and
          type(h) is str and SHA.fullmatch(h) is not None and
          type(m.get("sizeBytes")) is int and
          m.get("versionName") in (str(code),friendly_version(code)) and m.get("schemaVersion")==1 and
          m.get("enabled") is True and m.get("channel")=="stable" and
          m.get("packageName")==PKG and m.get("signerSha256")==CERT and
          m.get("apkUrl")==f"https://celikom.com/releases/android/a1/{code}-{h}.apk",
          "MANIFEST_IDENTITY")
    match=NAME.fullmatch(filename)
    check(match is not None and int(match.group(1))==code,"APK_NAME")
    check(proof.get("schema")==1 and proof.get("source_repository")=="manufact-test/nomusic"
          and proof.get("source_branch") in ("main","feature/android-main-update-center-20261220")
          and proof.get("distribution_only") is True and proof.get("product_release") is False
          and proof.get("owner_signer_verified") is True and proof.get("owner_signer_sha256")==CERT
          and proof.get("install_mode")=="UPDATE_EXISTING"
          and proof.get("apk")==filename and proof.get("apk_sha256")==h
          and proof.get("apk_size")==m["sizeBytes"]
          and proof.get("source_version_code")==str(code)
          and type(proof.get("workflow_run_id")) is int and proof["workflow_run_id"]>0,
          "PROVENANCE")
    return code,h

def stage(apk,metadata,provenance,spool=SPOOL):
    for p in (apk,metadata,provenance):
        s=p.lstat()
        check(stat.S_ISREG(s.st_mode) and s.st_uid==os.getuid() and
              not s.st_mode&0o022,"UNSAFE_INPUT")
    m=json.loads(metadata.read_text(encoding="utf-8"))
    proof=json.loads(provenance.read_text(encoding="utf-8"))
    code,h=validate(m,proof,apk.name)
    check(file_sha(apk)==(m["sizeBytes"],h),"SIGNED_APK_HASH")
    spool.mkdir(mode=0o700,parents=False,exist_ok=True)
    s=spool.lstat()
    check(stat.S_ISDIR(s.st_mode) and s.st_uid==os.getuid()
          and stat.S_IMODE(s.st_mode)==0o700,"SPOOL_PERMISSIONS")
    output=spool/f"a1-{code}-{h}"
    sources=[(apk,apk.name),(metadata,"manifest.json"),(provenance,"BUILD-PROVENANCE.json")]
    if output.exists() or output.is_symlink():
        check(output.is_dir() and not output.is_symlink(),"EXISTING_NOT_DIRECTORY")
        for source,name in sources:
            target=output/name
            check(target.is_file() and not target.is_symlink(),"IMMUTABLE_MISSING")
            check(hashlib.sha256(source.read_bytes()).digest()==
                  hashlib.sha256(target.read_bytes()).digest(),"IMMUTABLE_CONFLICT")
        print("A1_497_OWNER_PRIVATE_ALREADY_STAGED",code,h)
        return output
    # Keep the runner spool within the root importer hard ceiling: at most 16 total entries after this atomic stage.
    check(sum(1 for _ in spool.iterdir())<=15,"SPOOL_FULL")
    temp=Path(tempfile.mkdtemp(prefix=".incoming-",dir=spool))
    try:
        for source,name in sources:
            target=temp/name
            with source.open("rb") as inp,target.open("xb") as out:
                shutil.copyfileobj(inp,out,1024*1024)
                out.flush();os.fsync(out.fileno())
            target.chmod(0o600)
        check(file_sha(temp/apk.name)==(m["sizeBytes"],h),"STAGED_APK_CORRUPT")
        os.rename(temp,output)
        fd=os.open(spool,os.O_RDONLY|os.O_DIRECTORY)
        try:os.fsync(fd)
        finally:os.close(fd)
    finally:
        if temp.exists():shutil.rmtree(temp)
    print("A1_497_PRIVATE_SPOOL_READY",code,h)
    return output

if __name__=="__main__":
    p=argparse.ArgumentParser()
    p.add_argument("--apk",required=True,type=Path)
    p.add_argument("--manifest",required=True,type=Path)
    p.add_argument("--provenance",required=True,type=Path)
    args=p.parse_args()
    stage(args.apk,args.manifest,args.provenance)
