#!/bin/bash
# A1_497_GH_API_READONLY_APPROVAL_BRIDGE
set -Eeuo pipefail
umask 077
python3 - <<'PY'
import os,json,urllib.request
token=os.environ.get('CELIKOM_A1_GH_READ_TOKEN','')
assert 16<=len(token)<=512, 'A1497_NO_TRANSIENT_GH_TOKEN'
url='https://api.github.com/repos/manufact-test/nomusic/actions/runs/50672518214'
request=urllib.request.Request(url,headers={
    'Authorization':'Bearer '+token,
    'Accept':'application/vnd.github+json',
    'X-GitHub-Api-Version':'2022-11-28',
    'User-Agent':'CELIKOM-A1-497-Root-Auth-Test'})
with urllib.request.urlopen(request,timeout=35) as response:
    data=json.load(response)
    assert response.status==200 and data['id']==50672518214
    assert data['head_sha']=='06369db6f999e1c9eec37309dd74d5b6e779b06f'
    print('A1497_FLOKI_AUTHENTICATED_GITHUB_ACTIONS_READ_PASS')
print('A1497_TRANSIENT_TOKEN_NOT_LOGGED_NO_PUBLICATION')
PY
