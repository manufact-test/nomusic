#!/bin/bash
set -Eeuo pipefail
umask 077
python3 - <<'PY'
import subprocess,re,json
git=['/usr/bin/git','-c','safe.directory=/home/celikom-mirror/github-mirror.git','--git-dir=/home/celikom-mirror/github-mirror.git']
r=subprocess.run(git+['rev-parse','refs/heads/main'],capture_output=True,text=True)
print('BONUS110_MIRROR_HEAD',r.stdout.strip() if r.returncode==0 else 'UNAVAILABLE')
r=subprocess.run(['systemctl','show','celikom-mirror-sync.service','--property=Result,ExecMainStatus'],capture_output=True,text=True)
print(r.stdout.strip())
r=subprocess.run(['journalctl','--unit=celikom-mirror-sync.service','--no-pager','--lines=35','--output=cat'],capture_output=True,text=True)
text=r.stdout
for pattern in ['Permission denied','Could not resolve hostname','Connection refused','Connection timed out','Host key verification failed','Authentication failed','Repository not found','fatal:','error:','Failure:','HTTP']:
 for line in text.splitlines():
  if pattern.lower() in line.lower():
   line=re.sub(r'https?://[^\\s]+','[URL]',line)
   line=re.sub(r'[A-Za-z0-9_=-]{45,}','[REDACTED]',line)
   print('BONUS110_MIRROR_DIAGNOSTIC',line[:250])
PY
echo BONUS110_MIRROR_DIAGNOSTIC_COMPLETE_NO_RUNTIME_MUTATION
