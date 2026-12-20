#!/usr/bin/env python3
"""A1 protected production marker: exact verified bytes, one GitHub reviewer gate.

Never build, sign or upload an APK. Only record an owner-accepted SHA on main;
an independently installed root-owned Floki consumer rechecks the exact APK.
"""
import argparse
import base64
import hashlib
import json
import os
from pathlib import Path
import re
import stat
import urllib.error
import urllib.request

REPO="manufact-test/nomusic"
BRANCH="feature/android-main-update-center-20261220"
ENVIRONMENT="android-stable-production"
APPROVAL=".github/release/android-a1-customer-stable.json"
ROOT_RECEIPTS=Path("/srv/celikom/ci-runner/runner/celikom-a1-497-spool/receipts")
HEX=re.compile(r"[a-f0-9]{64}\Z")
COMMIT=re.compile(r"[a-f0-9]{40}\Z")

def check(ok,why):
    if not ok:raise RuntimeError("A1_497_PRODUCTION_"+why)

def parse_request(path):
    data=json.loads(Path(path).read_text(encoding="utf-8"))
    check(type(data) is dict and set(data)=={
        "schema","channel","version_code","sha256","source_run",
        "source_commit","baseline_24025625_ui_checked","ota_test_after_promotion","publish"},"REQUEST_SCHEMA")
    check(data["schema"]==1 and data["channel"]=="stable" and
          data["publish"] is True and data["baseline_24025625_ui_checked"] is True and
           data["ota_test_after_promotion"] is True and
          type(data["version_code"]) is int and
          24025626<=data["version_code"]<=2147483647 and
          type(data["source_run"]) is int and data["source_run"]>0 and
          type(data["sha256"]) is str and HEX.fullmatch(data["sha256"]) is not None and
          type(data["source_commit"]) is str and
          COMMIT.fullmatch(data["source_commit"]) is not None,"REQUEST_IDENTITY")
    return data

def api(path,token,method="GET",value=None):
    check(path.startswith("/repos/"+REPO+"/"),"API_PATH")
    payload=None if value is None else json.dumps(value,separators=(",",":")).encode()
    req=urllib.request.Request("https://api.github.com"+path,
        data=payload,method=method,headers={
            "Authorization":"Bearer "+token,
            "Accept":"application/vnd.github+json",
            "X-GitHub-Api-Version":"2022-11-28",
            "User-Agent":"CELIKOM-A1-Owner-Approved-Release",
            **({"Content-Type":"application/json"} if payload is not None else {})})
    with urllib.request.urlopen(req,timeout=45) as response:
        raw=response.read(150_001)
        check(len(raw)<150_000,"API_OVERSIZE")
        return json.loads(raw)

def verify_source(r,token):
    j=api(f"/repos/{REPO}/actions/runs/{r['source_run']}",token)
    check(j["status"]=="completed" and j["conclusion"]=="success"
          and j["head_sha"]==r["source_commit"]
          and j["head_branch"]==BRANCH
          and j["head_repository"]["full_name"]==REPO
          and re.fullmatch(r".github/workflows/android-a1-[0-9]{3}-owner-private.yml",
                           j["path"].split("@")[0]) is not None,"SOURCE_RUN_MISMATCH")
    return j

def verify_environment(token):
    env=api(f"/repos/{REPO}/environments/{ENVIRONMENT}",token)
    rules=env.get("protection_rules") or []
    approved=False
    for rule in rules:
        if rule.get("type")!="required_reviewers":continue
        for reviewer in rule.get("reviewers") or []:
            person=reviewer.get("reviewer") or {}
            if reviewer.get("type")=="User" and person.get("login")=="manufact-test":
                approved=True
    check(approved,"REQUIRED_OWNER_REVIEWER_MISSING")
    return env

def verify_receipt(path,r):
    # The receipt is written on Floki by the independently installed root consumer
    # after checking real private HTTPS bytes. An ordinary runner-made JSON is not proof.
    p=Path(path)
    check(p.parent==ROOT_RECEIPTS,"RECEIPT_WRONG_HOST_PATH")
    parent=p.parent.lstat()
    check(stat.S_ISDIR(parent.st_mode) and parent.st_uid==0
          and not parent.st_mode&0o022,"RECEIPT_PARENT_NOT_ROOT_OWNED")
    fd=os.open(p,os.O_RDONLY|os.O_NOFOLLOW|os.O_CLOEXEC)
    try:
        st=os.fstat(fd)
        check(stat.S_ISREG(st.st_mode) and st.st_uid==0
              and 40<st.st_size<4096 and not st.st_mode&0o022,
              "UNTRUSTED_ROOT_RECEIPT")
        with os.fdopen(fd,"rb") as stream:
            fd=-1
            raw=stream.read(4097)
        check(len(raw)==st.st_size,"RECEIPT_CHANGED")
    finally:
        if fd>=0:os.close(fd)
    receipt=json.loads(raw)
    check(type(receipt) is dict and set(receipt)=={
        "schema","channel","https_verified","version_code","sha256",
        "size","source_run","source_commit"} and
        receipt["schema"]==1 and receipt["channel"]=="owner-only" and
        receipt["https_verified"] is True and
        receipt["version_code"]==r["version_code"] and
        receipt["sha256"]==r["sha256"] and
        receipt["source_run"]==r["source_run"] and
        receipt["source_commit"]==r["source_commit"] and
        type(receipt["size"]) is int and 1024*1024<receipt["size"]<=200*1024*1024,
        "OWNER_PRIVATE_HTTPS_NOT_VERIFIED")
    return receipt

def approval_record(request,approval_run=None):
    if approval_run is None: approval_run=os.environ.get("GITHUB_RUN_ID","")
    check(str(approval_run).isdigit() and int(approval_run)>0,"PROTECTED_RUN_ID")
    return {"schema":1,"channel":"stable","approved":{
        "version_code":request["version_code"],"sha256":request["sha256"],
        "source_run":request["source_run"],"approval_run":int(approval_run),
        "owner_accepted":True}}

def get_approval(token):
    try:
        existing=api(f"/repos/{REPO}/contents/{APPROVAL}?ref=main",token)
    except urllib.error.HTTPError as error:
        if error.code==404:return None,None
        raise
    check(existing.get("encoding")=="base64" and
          type(existing.get("sha")) is str and COMMIT.fullmatch(existing["sha"]),
          "MAIN_MARKER_UNTRUSTED")
    decoded=base64.b64decode(existing["content"],validate=False)
    check(len(decoded)<4096,"MAIN_MARKER_OVERSIZE")
    marker=json.loads(decoded)
    check(type(marker) is dict and set(marker)=={"schema","channel","approved"}
          and marker["schema"]==1 and marker["channel"]=="stable","MAIN_MARKER_SCHEMA")
    return marker,existing["sha"]

def check_monotonic(marker,new):
    old=marker.get("approved") if marker else None
    if old is None:return
    check(type(old) is dict and
          type(old.get("version_code")) is int and
          old["version_code"]<=new["approved"]["version_code"],
          "PUBLIC_VERSION_DOWNGRADE")
    if old["version_code"]==new["approved"]["version_code"]:
        check(old==new["approved"],"SAME_CODE_CHANGED")

def record(r,token):
    check(os.environ.get("GITHUB_REPOSITORY")==REPO and
          os.environ.get("GITHUB_REF_NAME")==BRANCH and
          os.environ.get("GITHUB_EVENT_NAME")=="push","UNTRUSTED_EVENT")
    verify_source(r,token)
    verify_environment(token)
    run_id=os.environ.get("GITHUB_RUN_ID","")
    check(run_id.isdigit() and int(run_id)>0,"PROTECTED_RUN_ID")
    approvals=api(f"/repos/{REPO}/actions/runs/{run_id}/approvals",token)
    check(type(approvals) is list and any(
        item.get("state")=="approved" and
        (item.get("user") or {}).get("login")=="manufact-test" and
        any(e.get("name")==ENVIRONMENT for e in item.get("environments",[]))
        for item in approvals),"OWNER_PROTECTED_DEPLOYMENT_APPROVAL_NOT_RECORDED")
    path=ROOT_RECEIPTS/(
        f'a1-{r["version_code"]}-{r["sha256"]}.json')
    receipt=verify_receipt(path,r)
    wanted=approval_record(r)
    old,sha=get_approval(token)
    check_monotonic(old,wanted)
    if old==wanted:
        print("A1_497_APPROVED_MARKER_ALREADY_PINNED",r["version_code"],r["sha256"])
        return
    change={"message":f"Android A1: owner-approved stable {r['version_code']} exact SHA (Actions {r['source_run']})",
            "branch":"main",
            "content":base64.b64encode((json.dumps(wanted,sort_keys=True,indent=2)+"\n").encode()).decode()}
    if sha:change["sha"]=sha
    api(f"/repos/{REPO}/contents/{APPROVAL}",token,"PUT",change)
    newer,_=get_approval(token)
    check(newer==wanted,"APPROVED_MARKER_READBACK_FAILED")
    print("A1_497_GITHUB_PROTECTED_APPROVAL_RECORDED",r["version_code"],r["sha256"],receipt["size"])

def main():
    parser=argparse.ArgumentParser()
    parser.add_argument("--request",required=True)
    parser.add_argument("--phase",required=True,choices=["preflight","record"])
    args=parser.parse_args()
    r=parse_request(args.request)
    token=os.environ.get("GH_TOKEN","")
    check(token!="","GITHUB_TOKEN_MISSING")
    verify_source(r,token)
    if args.phase=="preflight":
        old,_=get_approval(token)
        check_monotonic(old,approval_record(r))
        print("A1_497_OWNER_REQUEST_PREFLIGHT_PASS",r["version_code"],r["sha256"])
    else:record(r,token)

if __name__=="__main__":main()
