#!/bin/bash
# A1_497_GH_API_READONLY_APPROVAL_BRIDGE
set -Eeuo pipefail
umask 077
python3 - <<'PY'
import os,json,urllib.request,urllib.error
token=os.environ.get('CELIKOM_A1_GH_READ_TOKEN','')
assert len(token)>16
base='https://api.github.com/repos/manufact-test/nomusic'
def request(path):
    req=urllib.request.Request(base+path,headers={
        'Authorization':'Bearer '+token,'Accept':'application/vnd.github+json',
        'User-Agent':'CELIKOM-A1-497-Environment-Readonly-Gate',
        'X-GitHub-Api-Version':'2022-11-28'})
    try:
        with urllib.request.urlopen(req,timeout=35) as r:
            return r.status,json.load(r)
    except urllib.error.HTTPError as e:
        return e.code,None
code,data=request('/environments/android-stable-production')
print('A1497_ENV_HTTP_STATUS',code)
if code==200:
    rules=data.get('protection_rules') or []
    reviewers=[]
    for rule in rules:
        if rule.get('type')=='required_reviewers':
            for entry in rule.get('reviewers') or []:
                reviewer=entry.get('reviewer') or {}
                reviewers.append((entry.get('type'),reviewer.get('login')))
    print('A1497_ENV_REQUIRED_REVIEWERS',json.dumps(reviewers))
    print('A1497_ENV_PREVENT_SELF_REVIEW',data.get('prevent_self_review'))
    print('A1497_ENV_BRANCH_POLICY',json.dumps(data.get('deployment_branch_policy')))
    branch,_=request('/environments/android-stable-production/deployment-branch-policies?per_page=100')
    print('A1497_ENV_BRANCH_LIST_STATUS',branch)
    print('A1497_ENV_OWNER_REVIEW_CONFIGURED',any(t=='User' and u=='manufact-test' for t,u in reviewers))
else:
    print('A1497_ENV_NOT_AVAILABLE_NO_RELEASE')
print('A1497_GH_ONLY_READONLY_ENV_AUDIT_COMPLETE')
PY
