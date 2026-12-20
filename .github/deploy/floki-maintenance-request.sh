#!/bin/bash
set -Eeuo pipefail
umask 077
python3 - <<'PY'
import os,subprocess,re
r=subprocess.run(['runuser','-u','celikom-mirror','--','/usr/local/sbin/celikom-mirror-sync','--dry-run'],capture_output=True,text=True,timeout=300)
print('A1497_REPEAT_DRY_RUN_RC',r.returncode)
lines=(r.stdout+'\n'+r.stderr).splitlines()
for line in lines:
    if any(v in line for v in ('MIRROR_','CELIKOM_MIRROR_','fatal:','error:','rejected')):
        line=re.sub(r'(?i)https?://[^\s]+','[url-redacted]',line)
        line=re.sub(r'[A-Za-z0-9_=-]{64,}','[opaque-redacted]',line)
        print('A1497_REPEAT_DRY_RUN_OUT',line[:250])
r=subprocess.run(['journalctl','-u','celikom-mirror-sync.service','-n','25','-o','cat','--no-pager'],capture_output=True,text=True,timeout=25)
print('A1497_LAST_JOURNAL',r.stdout[-3000:].replace('\n',' | ')[:3000])
PY
