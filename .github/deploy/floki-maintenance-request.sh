#!/bin/bash
set -Eeuo pipefail
umask 077
[[ "$(id -u)" == 0 ]]
# Read-only W220 audit. No credentials, account data or raw environment output.
python3 <<'PY'
import subprocess,json,re
from pathlib import Path
units=['celikom-mirror-sync','celikom-windows-signed-owner','celikom-windows-customer-stable']
for u in units:
 r=subprocess.run(['systemctl','show',u+'.service','--property=ActiveState,Result,ExecMainStatus'],capture_output=True,text=True,timeout=10)
 print(u,r.stdout.strip().replace('\n',' '))
 r=subprocess.run(['journalctl','-u',u+'.service','--since','45 minutes ago','--no-pager','-o','cat','-n','100'],capture_output=True,text=True,timeout=10)
 for line in r.stdout.splitlines():
  # Only known error codes: do not disclose raw logs, URLs, credentials or identities.
  codes=re.findall(r'(?:CELIKOM_[A-Z0-9_]+|STABLE_[A-Z0-9_]+|FileNotFoundError|PermissionError|TimeoutError)',line)
  if codes:print('event',u,*codes)
for name in ['latest.json','accepted.json']:
 p=Path('/srv/celikom-releases/public/windows-customer-stable')/name
 if p.exists():
  d=json.loads(p.read_bytes());print('public',name,json.dumps({k:d[k] for k in ['version','sequence','sha256','https_verified'] if k in d}))
for v in ['0.24.91','0.24.92']:
 p=Path('/srv/celikom-releases/windows/stable/versions')/v
 print('signed-version',v,'exists',p.is_dir())
mirror='/home/celikom-mirror/github-mirror.git'
r=subprocess.run(['git','-c','safe.directory='+mirror,'--git-dir='+mirror,'show','refs/heads/main:.github/release/windows-customer-stable.json'],capture_output=True,text=True,timeout=20)
if r.returncode==0:print('mirror-approval',json.dumps(json.loads(r.stdout).get('approved')))
print('W220_READONLY_PUBLISH_PATH_AUDIT_COMPLETE')
PY
