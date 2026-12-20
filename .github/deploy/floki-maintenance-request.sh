#!/bin/bash
set -Eeuo pipefail
umask 077
runuser -u celikom-mirror -- python3 - <<'PY'
import os,subprocess
repo='/home/celikom-mirror/github-mirror.git'
env=dict(os.environ)
env['GIT_SSH_COMMAND']='ssh -i /home/celikom-mirror/.ssh/forgejo-write -o IdentitiesOnly=yes -o StrictHostKeyChecking=yes -o UserKnownHostsFile=/home/celikom-mirror/.ssh/forgejo_known_hosts -o BatchMode=yes'
def cmd(args,timeout=140,env=None):
    p=subprocess.run(args,capture_output=True,text=True,timeout=timeout,env=env)
    if p.returncode:raise RuntimeError('A1497_CHECK_FAILURE_'+str(p.returncode)+'_'+args[1][:32])
    return p.stdout
local={}
for l in cmd(['git','--git-dir='+repo,'for-each-ref','--format=%(objectname) %(refname)','refs/heads','refs/tags']).splitlines():
    sha,ref=l.split(' ',1); local[ref]=sha
remote={}
for l in cmd(['git','--git-dir='+repo,'ls-remote','--heads','--tags','forgejo'],env=env).splitlines():
    sha,ref=l.split()
    if ref.endswith('^{}'):continue
    remote[ref]=sha
print('A1497_CENSUS_TOTAL',len(local),len(remote))
bad=[];only=[];changed=[];missing=[]
for ref in sorted(local.keys()|remote.keys()):
    a,b=local.get(ref),remote.get(ref)
    if a==b:continue
    if a is None:
        only.append((ref,b));continue
    if b is None:
        missing.append((ref,a));continue
    if ref.startswith('refs/tags/'):
        bad.append(('TAG',ref,a,b));continue
    p=subprocess.run(['git','--git-dir='+repo,'merge-base','--is-ancestor',b,a],stdout=subprocess.DEVNULL,stderr=subprocess.DEVNULL,timeout=8)
    if p.returncode:bad.append(('DIVERGED',ref,a,b))
    else:changed.append((ref,a,b))
print('A1497_CENSUS_CLASSES','diverged',len(bad),'remote_only',len(only),'fast_forward',len(changed),'github_only',len(missing))
for name,rows in [('NON_FF',bad),('REMOTE_ONLY',only)]:
    for row in rows[:75]:print('A1497_'+name,*row)
print('A1497_MIRROR_CENSUS_READONLY_COMPLETE')
PY
