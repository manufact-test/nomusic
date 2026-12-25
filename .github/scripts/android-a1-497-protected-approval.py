#!/usr/bin/env python3
"""A1 protected production marker: exact verified bytes, one GitHub reviewer gate.

Never build, sign or upload an APK. Only record an owner-accepted SHA on main;
an independently installed root-owned Floki consumer rechecks the exact APK.
"""
import argparse
import base64
import json
import os
from pathlib import Path
import re
import urllib.error
import urllib.request

REPO="manufact-test/nomusic"
SOURCE_BRANCH="main"
APPROVAL_BRANCH="main"
ENVIRONMENT="android-stable-production"
APPROVAL=".github/release/android-a1-customer-stable.json"
HEX=re.compile(r"[a-f0-9]{64}\Z")
COMMIT=re.compile(r"[a-f0-9]{40}\Z")

def check(ok,why):
    if not ok:raise RuntimeError("A1_497_PRODUCTION_"+why)

def parse_request(path):
    data=json.loads(Path(path).read_text(encoding="utf-8"))
    check(type(data) is dict and set(data)=={
        "schema","channel","version_code","sha256","build_run","verify_run",
        "source_commit","publish"},"REQUEST_SCHEMA")
    check(data["schema"]==3 and data["channel"]=="stable" and
          data["publish"] is True and type(data["version_code"]) is int and
          24025626<=data["version_code"]<=2147483647 and
          type(data["build_run"]) is int and data["build_run"]>0 and
          type(data["verify_run"]) is int and data["verify_run"]>0 and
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
    limit=150_000
    with urllib.request.urlopen(req,timeout=45) as response:
        raw=response.read(limit+1)
        check(len(raw)<limit,"API_OVERSIZE")
        return json.loads(raw)

def verify_source(r,token):
    build=api(f"/repos/{REPO}/actions/runs/{r['build_run']}",token)
    check(build["status"]=="completed" and build["conclusion"]=="success"
          and build["head_sha"]==r["source_commit"]
          and build["head_branch"]==SOURCE_BRANCH
          and build["head_repository"]["full_name"]==REPO
          and build["path"].split("@")[0]==".github/workflows/android-a1-497-owner-private.yml",
          "SOURCE_RUN_MISMATCH")
    verify=api(f"/repos/{REPO}/actions/runs/{r['verify_run']}",token)
    check(verify["status"]=="completed" and verify["conclusion"]=="success"
          and verify["head_branch"]==SOURCE_BRANCH
          and verify["head_repository"]["full_name"]==REPO
          and verify["path"].split("@")[0]==".github/workflows/android-a1-497-owner-stage.yml",
          "VERIFY_RUN_MISMATCH")
    return build,verify

def verify_environment(token):
    env=api(f"/repos/{REPO}/environments/{ENVIRONMENT}",token)
    rules=env.get("protection_rules") or []
    approved=False
    safe_rules=[]
    for rule in rules:
        reviewers=[]
        for reviewer in rule.get("reviewers") or []:
            person=reviewer.get("reviewer") or {}
            reviewers.append({"type":reviewer.get("type"),"login":person.get("login"),
                              "slug":person.get("slug")})
            if reviewer.get("type")=="User" and person.get("login")=="manufact-test":
                approved=True
        safe_rules.append({"type":rule.get("type"),
                           "prevent_self_review":rule.get("prevent_self_review"),
                           "reviewers":reviewers})
    branch=api(f"/repos/{REPO}/branches/{SOURCE_BRANCH}",token)
    try:
        branch_policy_result=api(
            f"/repos/{REPO}/environments/{ENVIRONMENT}/deployment-branch-policies?per_page=100",
            token)
        branch_policies=[{"name":item.get("name"),"type":item.get("type")}
                         for item in branch_policy_result.get("branch_policies",[])]
        branch_policy_error=None
    except Exception as error:
        branch_policies=[]
        branch_policy_error=type(error).__name__
    policy=env.get("deployment_branch_policy") or {}
    if policy.get("custom_branch_policies"):
        check(branch_policy_error is None and any(
            item.get("name")==APPROVAL_BRANCH and item.get("type")=="branch"
            for item in branch_policies), "APPROVAL_BRANCH_NOT_ALLOWED")
    print("A1_497_ENVIRONMENT_CONFIG",json.dumps({
        "deployment_branch_policy":env.get("deployment_branch_policy"),
        "deployment_branch_policies":branch_policies,
        "deployment_branch_policy_read_error":branch_policy_error,
        "protection_rules":safe_rules,
        "main_branch_protected":branch.get("protected")
    },sort_keys=True))
    check(approved,"REQUIRED_OWNER_REVIEWER_MISSING")
    return env

def approval_record(request,approval_run=None):
    if approval_run is None: approval_run=os.environ.get("GITHUB_RUN_ID","")
    check(str(approval_run).isdigit() and int(approval_run)>0,"PROTECTED_RUN_ID")
    return {"schema":1,"channel":"stable","approved":{
        "version_code":request["version_code"],"sha256":request["sha256"],
        "source_run":request["build_run"],"approval_run":int(approval_run),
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
        check(old.get("sha256")==new["approved"]["sha256"] and
              old.get("source_run")==new["approved"]["source_run"] and
              old.get("owner_accepted") is True,"SAME_CODE_CHANGED")

def record(r,token):
    check(os.environ.get("GITHUB_REPOSITORY")==REPO and
          os.environ.get("GITHUB_REF_NAME")==APPROVAL_BRANCH and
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
    # The root publisher rechecks the signed bytes and verifies the public HTTPS
    # APK and OTA feed after publication.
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
    print("A1_497_GITHUB_PROTECTED_APPROVAL_RECORDED_ROOT_PUBLICATION_PENDING",r["version_code"],r["sha256"])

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
        verify_environment(token)
        old,_=get_approval(token)
        wanted=approval_record(r)
        check_monotonic(old,wanted)
        already=(type(old) is dict and type(old.get("approved")) is dict and
                 old["approved"].get("version_code")==r["version_code"] and
                 old["approved"].get("sha256")==r["sha256"] and
                 old["approved"].get("source_run")==r["build_run"] and
                 old["approved"].get("owner_accepted") is True)
        output=os.environ.get("GITHUB_OUTPUT")
        if output:
            with open(output,"a",encoding="utf-8") as stream:
                stream.write("already_approved="+("true" if already else "false")+"\\n")
        print("A1_497_OWNER_REQUEST_PREFLIGHT_PASS",r["version_code"],r["sha256"],
              "ALREADY_APPROVED" if already else "APPROVAL_REQUIRED")
    else:record(r,token)

if __name__=="__main__":main()
