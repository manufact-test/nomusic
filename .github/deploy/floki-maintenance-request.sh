#!/bin/bash
set -Eeuo pipefail
umask 077
# A1_497_GH_API_READONLY_APPROVAL_BRIDGE
python3 - <<'PY'
import json,os,urllib.request
token=os.environ["CELIKOM_A1_GH_READ_TOKEN"]
url="https://api.github.com/repos/manufact-test/nomusic/environments/android-stable-production"
req=urllib.request.Request(url,headers={
 "Authorization":"Bearer "+token,
 "Accept":"application/vnd.github+json",
 "X-GitHub-Api-Version":"2022-11-28",
 "User-Agent":"CELIKOM-A1-506-Environment-ReadOnly-Audit"})
with urllib.request.urlopen(req,timeout=30) as r:
 data=json.load(r)
print("A1_506_ENVIRONMENT_NAME",data.get("name"))
print("A1_506_ENVIRONMENT_PROTECTION_RULES",json.dumps(data.get("protection_rules") or [],sort_keys=True,separators=(",",":")))
print("A1_506_ENVIRONMENT_BRANCH_POLICY",json.dumps(data.get("deployment_branch_policy"),sort_keys=True,separators=(",",":")))
PY
