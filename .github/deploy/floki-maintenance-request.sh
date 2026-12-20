#!/bin/bash
# A1_497_GH_API_READONLY_APPROVAL_BRIDGE
set -Eeuo pipefail
umask 077
python3 - <<'PY'
import os,urllib.request,urllib.error
token=os.environ.get('CELIKOM_A1_GH_READ_TOKEN','')
assert len(token)>16
base='https://api.github.com/repos/manufact-test/nomusic'
routes={
'actions':'/actions/runs/50672518214',
'approvals':'/actions/runs/50672518214/approvals',
'environments':'/environments',
'one_environment':'/environments/android-stable-production',
'marker':'/contents/.github/release/android-a1-customer-stable.json?ref=main',
}
for key,path in routes.items():
    req=urllib.request.Request(base+path,headers={
        'Authorization':'Bearer '+token,'Accept':'application/vnd.github+json',
        'User-Agent':'CELIKOM-A1-Auth-Scope-Probe',
        'X-GitHub-Api-Version':'2022-11-28'})
    try:
        with urllib.request.urlopen(req,timeout=30) as resp:
            print('A1497_GITHUB_API_SCOPE',key,resp.status,'ACCESSIBLE')
    except urllib.error.HTTPError as error:
        print('A1497_GITHUB_API_SCOPE',key,error.code,'NOT_ACCESSIBLE')
print('A1497_READONLY_PRIVATE_GITHUB_TOKEN_SCOPE_AUDITED')
PY
