#!/bin/bash
set -Eeuo pipefail
umask 077
python3 - <<'PY'
import os,subprocess
repo='/home/celikom-mirror/github-mirror.git'
for prop in ['core.bare','remote.forgejo.fetch','remote.forgejo.mirror','remote.origin.fetch','remote.origin.url']:
    p=subprocess.run(['/usr/bin/git','--git-dir='+repo,'config','--get',prop],capture_output=True,text=True)
    value=p.stdout.strip()
    if prop.endswith('url'):value='configured' if value else 'absent'
    print('A1497_GIT_CONFIG',prop,'rc',p.returncode,'value',value[:120])
p=subprocess.run(['/usr/bin/git','--git-dir='+repo,'for-each-ref','--format=%(refname)','refs/heads'],capture_output=True,text=True,timeout=20)
print('A1497_LOCAL_HEADS',len(p.stdout.splitlines()),'rc',p.returncode)
args=['runuser','-u','celikom-mirror','--','/usr/bin/env','GIT_TERMINAL_PROMPT=0','GIT_SSH_COMMAND=ssh -i /home/celikom-mirror/.ssh/github-readonly -o IdentitiesOnly=yes -o StrictHostKeyChecking=yes -o UserKnownHostsFile=/home/celikom-mirror/.ssh/known_hosts -o BatchMode=yes','/usr/bin/git','ls-remote','git@github.com:manufact-test/nomusic.git','refs/heads/main']
p=subprocess.run(args,capture_output=True,text=True,timeout=45)
print('A1497_GH_DEPLOY_KEY', 'reachable' if p.returncode==0 and p.stdout.strip() else 'failed','rc',p.returncode,'main',p.stdout.strip()[:42] if p.returncode==0 else '')
if p.returncode!=0:
    print('A1497_GH_DEPLOY_KEY_ERROR',('publickey' if 'publickey' in p.stderr.lower() else 'other'))
PY
