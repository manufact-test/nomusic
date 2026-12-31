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
BRANCH="main"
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
          and ((proof.get("install_mode")=="UPDATE_EXISTING" and proof.get("first_install_authorized") is False)
               or (proof.get("install_mode")=="FRESH_INSTALL_AUTHORIZED" and proof.get("first_install_authorized") is True))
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

def verify_transport(bundle, run, attempt, sha256, source_commit, code, release_id):
    check(re.fullmatch(r"[a-f0-9]{64}",sha256) is not None,"INVALID_EXPECTED_SHA")
    check(re.fullmatch(r"[a-f0-9]{40}",source_commit) is not None,"INVALID_SOURCE_COMMIT")
    check(code==24025702 and release_id=="A1-615","VERSION_ONLY_RELEASE_IDENTITY")
    check(bundle.is_dir() and not bundle.is_symlink(),"TRANSPORT_DIR_UNSAFE")
    proof_path=bundle/"BUILD-PROVENANCE.json"
    manifest_path=bundle/"PRIVATE-DELIVERY-MANIFEST.txt"
    sums_path=bundle/"SHA256SUMS.txt"
    cert_path=bundle/"PRIVATE-DELIVERY-CERT.pem"
    proof=json.loads(proof_path.read_text(encoding="utf-8"))
    fields={}
    for line in manifest_path.read_text(encoding="utf-8").splitlines():
        check("=" in line,"DELIVERY_MANIFEST_LINE")
        key,value=line.split("=",1)
        check(key not in fields,"DELIVERY_MANIFEST_DUPLICATE")
        fields[key]=value
    required={
        "CELIKOM_PRIVATE_APK_TRANSPORT","CELIKOM_RELEASE","PACKAGE","INSTALL_MODE",
        "BASE_VERSION","PLAINTEXT_APK","PLAINTEXT_APK_SIZE_BYTES","PLAINTEXT_APK_SHA256",
        "ENCRYPTED_FILE","ENCRYPTED_FILE_SHA256","ENCRYPTION","RECIPIENT_CERT_SHA256",
        "SOURCE_COMMIT","WORKFLOW_RUN_ID","OWNER_SIGNER_SHA256",
        "PUBLIC_ARTIFACT_CONTAINS_PLAINTEXT_APK"
    }
    check(set(fields)==required,"DELIVERY_MANIFEST_FIELDS")
    apk_name=f"CELIKOM-A1-497-{code}-UPDATE-CENTER-OWNER-CANDIDATE.apk"
    cms_name=apk_name+".cms"
    check(fields["CELIKOM_PRIVATE_APK_TRANSPORT"]=="ENCRYPTED","TRANSPORT_NOT_ENCRYPTED")
    check(fields["CELIKOM_RELEASE"]==f"{release_id} / {friendly_version(code)} / {code}","RELEASE_IDENTITY")
    check(fields["PACKAGE"]==PKG,"DELIVERY_PACKAGE")
    check(fields["INSTALL_MODE"]=="FRESH_INSTALL_AUTHORIZED","DELIVERY_INSTALL_MODE")
    check(fields["BASE_VERSION"]=="NONE (FRESH_INSTALL_AUTHORIZED)","DELIVERY_BASE_VERSION")
    check(fields["PLAINTEXT_APK"]==apk_name and proof.get("apk")==apk_name,"DELIVERY_APK_NAME")
    check(fields["PLAINTEXT_APK_SHA256"]==sha256 and proof.get("apk_sha256")==sha256,"DELIVERY_APK_SHA")
    check(fields["ENCRYPTED_FILE"]==cms_name,"DELIVERY_CMS_NAME")
    check(fields["ENCRYPTION"]=="CMS_EnvelopedData_AES-256-CBC_RSA-3072","DELIVERY_ENCRYPTION")
    check(fields["SOURCE_COMMIT"]==source_commit and proof.get("source_commit")==source_commit,"DELIVERY_SOURCE_COMMIT")
    check(fields["WORKFLOW_RUN_ID"]==str(run) and proof.get("workflow_run_id")==run,"DELIVERY_RUN_ID")
    check(fields["OWNER_SIGNER_SHA256"]==CERT and proof.get("owner_signer_sha256")==CERT,"DELIVERY_SIGNER")
    check(fields["PUBLIC_ARTIFACT_CONTAINS_PLAINTEXT_APK"]=="NO","PLAINTEXT_IN_PUBLIC_ARTIFACT")
    check(proof.get("schema")==1 and proof.get("distribution_only") is True
          and proof.get("source_repository")=="manufact-test/nomusic"
          and proof.get("source_branch")==BRANCH
          and proof.get("workflow_run_attempt")==attempt
          and proof.get("owner_signer_verified") is True
          and proof.get("install_mode")=="FRESH_INSTALL_AUTHORIZED"
          and proof.get("native_runtime_tested") is False
          and proof.get("product_release") is False
          and proof.get("single_apk") is True
          and proof.get("first_install_authorized") is True
          and proof.get("package_name")==PKG
          and str(proof.get("version_code"))==str(code)
          and str(proof.get("source_version_code"))==str(code),"PROVENANCE_INVALID")
    size=int(fields["PLAINTEXT_APK_SIZE_BYTES"])
    check(size==proof.get("apk_size") and 1024*1024<=size<=200*1024*1024,"DELIVERY_APK_SIZE")
    check(type(proof.get("min_sdk")) is int and 21<=proof["min_sdk"]<=35,"DELIVERY_MIN_SDK")
    cms=bundle/cms_name
    check(cms.is_file() and not cms.is_symlink() and cms.stat().st_size>1024*1024,"CMS_FILE_INVALID")
    with cms.open("rb") as f:
        cms_sha=hashlib.file_digest(f,"sha256").hexdigest()
    check(cms_sha==fields["ENCRYPTED_FILE_SHA256"],"CMS_SHA256")
    recipient_cert_sha=fields["RECIPIENT_CERT_SHA256"].replace(":","")
    check(re.fullmatch(r"[0-9A-Fa-f]{64}",recipient_cert_sha) is not None,"RECIPIENT_CERT_SHA")
    check(cert_path.is_file() and not cert_path.is_symlink(),"RECIPIENT_CERT_MISSING")
    fingerprint=subprocess.run(["openssl","x509","-in",str(cert_path),"-noout","-fingerprint","-sha256"],
                               check=True,capture_output=True,text=True,timeout=30).stdout
    cert_sha=fingerprint.strip().split("=",1)[-1].replace(":","").lower()
    check(cert_sha==recipient_cert_sha.lower(),"RECIPIENT_CERT_FINGERPRINT")
    check(not list(bundle.glob("*.apk")),"PLAINTEXT_APK_PRESENT")
    sums={}
    for line in sums_path.read_text(encoding="utf-8").splitlines():
        match=re.fullmatch(r"([0-9a-f]{64})  \./([A-Za-z0-9._-]+)",line)
        check(match is not None,"SHA256SUMS_FORMAT")
        digest,name=match.groups()
        check(name not in sums,"SHA256SUMS_DUPLICATE")
        path=bundle/name
        check(path.is_file() and not path.is_symlink(),"SHA256SUMS_FILE_MISSING")
        sums[name]=digest
        with path.open("rb") as f:
            actual=hashlib.file_digest(f,"sha256").hexdigest()
        check(actual==digest,"SHA256SUMS_MISMATCH")
    expected_names={p.name for p in bundle.iterdir() if p.is_file() and p.name!="SHA256SUMS.txt"}
    check(set(sums)==expected_names,"SHA256SUMS_COVERAGE")
    return {"schemaVersion":1,"enabled":True,"channel":"stable",
            "packageName":PKG,"signerSha256":CERT,"versionCode":code,
            "versionName":friendly_version(code),"sizeBytes":size,
            "apkSha256":sha256,"minSdk":proof["min_sdk"],"notesRu":"",
            "apkUrl":f"{ORIGIN}/releases/android/a1/{code}-{sha256}.apk"}


def main():
    p=argparse.ArgumentParser()
    p.add_argument("--apk",type=Path)
    p.add_argument("--provenance",type=Path)
    p.add_argument("--run-id",type=int,required=True)
    p.add_argument("--attempt",type=int)
    p.add_argument("--sha256",required=True)
    p.add_argument("--apksigner")
    p.add_argument("--aapt")
    p.add_argument("--transport-dir",type=Path)
    p.add_argument("--source-commit")
    p.add_argument("--version-code",type=int)
    p.add_argument("--release-id")
    p.add_argument("--output",type=Path,required=True)
    a=p.parse_args()
    if a.transport_dir is not None:
        check(a.attempt is not None and a.source_commit and a.version_code and a.release_id,
              "TRANSPORT_ARGUMENTS")
        metadata=verify_transport(a.transport_dir,a.run_id,a.attempt,a.sha256,
                                  a.source_commit,a.version_code,a.release_id)
    else:
        check(a.apk and a.provenance and a.apksigner and a.aapt,"APK_ARGUMENTS")
        metadata=verify(a.apk,a.provenance,a.run_id,a.sha256,a.apksigner,a.aapt)
    check(not a.output.exists() and not a.output.is_symlink(),"OUTPUT_EXISTS")
    a.output.write_text(json.dumps(metadata,ensure_ascii=False,sort_keys=True,
                      separators=(",",":"))+"\n",encoding="utf-8")
    print("A1_497_SIGNED_CANDIDATE_VERIFIED",metadata["versionCode"],metadata["apkSha256"])

if __name__=="__main__":main()
