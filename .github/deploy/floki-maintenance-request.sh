#!/bin/bash
set -Eeuo pipefail
umask 077
# A1_497_GH_API_READONLY_APPROVAL_BRIDGE
python3 - <<'PY'
import json,os,urllib.request
token=os.environ["CELIKOM_A1_GH_READ_TOKEN"]
base="https://api.github.com/repos/manufact-test/nomusic"
headers={"Authorization":"Bearer "+token,"Accept":"application/vnd.github+json","X-GitHub-Api-Version":"2022-11-28","User-Agent":"CELIKOM-A1-506-Environment-ReadOnly-Audit"}
for suffix,label in [
 ("/environments/android-stable-production/deployment-branch-policies","A1_506_ENVIRONMENT_ALLOWED_BRANCHES"),
 ("/actions/runs/51154909274/pending_deployments","A1_506_FAILED_RUN_PENDING_DEPLOYMENTS"),
 ("/actions/runs/51154909274/approvals","A1_506_FAILED_RUN_APPROVALS")]:
 req=urllib.request.Request(base+suffix,headers=headers)
 with urllib.request.urlopen(req,timeout=30) as r:
  data=json.load(r)
 print(label,json.dumps(data,sort_keys=True,separators=(",",":")))
PY
