#!/usr/bin/env python3
"""Verify exactly one signed A1-497 APK; output metadata only, never publish."""
import argparse
import hashlib
import json
from pathlib import Path
import re
import subprocess

PKG="pro.celikom.yandex.nativeclonelab"
CERT="048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf"
BRANCH="feature/android-main-update-center-20261220"
ORIGIN="https://celikom.com"

def check(ok, message):
    if not ok: raise ValueError("A1_497_"+message)

def hash_file(path):
    check(path.is_file() and not path.is_symlink(),"APK_FILE_UNSAFE")
    before=path.stat()
    check(1024*1024<=before.st_size<=200*1024*1024,"APK_SIZE_INVALID")
    with path.open("rb") as f: digest=hashlib.file_digest(f,"sha256").hexdigest()
    after=path.stat()
    check((before.st_dev,before.st_ino,before.st_size,before.st_mtime_ns)==
          (after.st_dev,after.st_ino,after.st_size,after.st_mtime_ns),"APK_MUTATED")
    return after.st_size,digest

def friendly_version(code:int)->str:
    return f"100.{max(0,code-24025628)}"


def verify(apk, provenance, run, sha256, apksigner, aapt):
    check(re.fullmatch(r"[a-f0-9]{64}",sha256) is not None,"INVALID_EXPECTED_SHA")
    check(provenance.is_file() and not provenance.is_symlink() and
          provenance.stat().st_size<=16384,"PROVENANCE_UNSAFE")
    proof=json.loads(provenance.read_text(encoding="utf-8"))
    check(proof.get("schema")==1 and proof.get("distribution_only") is True
          and proof.get("source_repository")=="manufact-test/nomusic"
          and proof.get("source_branch")==BRANCH
          and type(proof.get("workflow_run_id")) is int
          and proof["workflow_run_id"]==run
          and type(proof.get("workflow_run_attempt")) is int
          and 1<=proof["workflow_run_attempt"]<=100
          and re.fullmatch(r"[0-9a-f]{40}",str(proof.get("source_commit",""))) is not None
          and proof.get("owner_signer_verified") is True
          and proof.get("owner_signer_sha256")==CERT
          and proof.get("install_mode")=="UPDATE_EXISTING"
          and proof.get("native_runtime_tested") is False
          and proof.get("product_release") is False,"PROVENANCE_INVALID")
    match=re.fullmatch(r"CELIKOM-A1-497-(24025[0-9]{3})-UPDATE-CENTER-OWNER-CANDIDATE\.apk",apk.name)
    check(match is not None and proof.get("apk")==apk.name,"APK_NAME")
    code=int(match.group(1))
    check(24025622<=code<=24025799,"VERSION_RANGE")
    size,digest=hash_file(apk)
    check(size==proof.get("apk_size") and
          digest==proof.get("apk_sha256") and digest==sha256,"APK_HASH")
    signed=subprocess.run([str(apksigner),"verify","--verbose","--print-certs",str(apk)],
                          check=True,capture_output=True,text=True,timeout=100).stdout
    certs=re.findall(r"(?m)^Signer #(\d+) certificate SHA-256 digest: ([0-9a-f]{64})\s*$",signed)
    check(certs==[("1",CERT)],"CERTIFICATE")
    check(re.search(r"(?m)^Verified using v[23] scheme .*: true\s*$",signed) is not None,
          "SIGNATURE_SCHEME")
    badge=subprocess.run([str(aapt),"dump","badging",str(apk)],
                         check=True,capture_output=True,text=True,timeout=100).stdout
    pkg=re.search(r"(?m)^package: name='([^']+)' versionCode='([^']+)' versionName='([^']*)'",badge)
    sdk=re.search(r"(?m)^sdkVersion:'(\d+)'\s*$",badge)
    check(pkg is not None,"AAPT_BADGING_MISSING")
    check(pkg.group(1)==PKG,"WRONG_PACKAGE")
    check(pkg.group(2)==str(code),"WRONG_VERSION_CODE")
    # Outer clone updates *only* versionCode; the publisher's versionName remains untouched.
    check(0<len(pkg.group(3))<=128,"UPSTREAM_VERSION_NAME_INVALID")
    check(str(proof.get("version_code"))==str(code),"WRONG_PROVENANCE_VERSION")
    check(str(proof.get("source_version_code"))==str(code),"WRONG_SOURCE_VERSION")
    check(sdk is not None and 21<=int(sdk[1])<=35,"MIN_SDK")
    check(hash_file(apk)==(size,digest),"APK_CHANGED_AFTER_VERIFICATION")
    return {"schemaVersion":1,"enabled":True,"channel":"stable",
            "packageName":PKG,"signerSha256":CERT,"versionCode":code,
            "versionName":friendly_version(code),"sizeBytes":size,"apkSha256":digest,
            "minSdk":int(sdk[1]),"notesRu":"",
            "apkUrl":f"{ORIGIN}/releases/android/a1/{code}-{digest}.apk"}

def main():
    p=argparse.ArgumentParser()
    p.add_argument("--apk",type=Path,required=True)
    p.add_argument("--provenance",type=Path,required=True)
    p.add_argument("--run-id",type=int,required=True)
    p.add_argument("--sha256",required=True)
    p.add_argument("--apksigner",required=True)
    p.add_argument("--aapt",required=True)
    p.add_argument("--output",type=Path,required=True)
    a=p.parse_args()
    metadata=verify(a.apk,a.provenance,a.run_id,a.sha256,a.apksigner,a.aapt)
    check(not a.output.exists() and not a.output.is_symlink(),"OUTPUT_EXISTS")
    a.output.write_text(json.dumps(metadata,ensure_ascii=False,sort_keys=True,
                      separators=(",",":"))+"\n",encoding="utf-8")
    print("A1_497_SIGNED_CANDIDATE_VERIFIED",metadata["versionCode"],metadata["apkSha256"])

if __name__=="__main__":main()
