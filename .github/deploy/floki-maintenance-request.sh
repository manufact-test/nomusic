#!/bin/bash
set -Eeuo pipefail
umask 077
python3 - <<'PY'
import os,re,subprocess
def run(args,timeout):
    p=subprocess.run(args,capture_output=True,text=True,timeout=timeout)
    print('A1497_CHECK_RC',args[0],p.returncode)
    lines=(p.stdout+'\n'+p.stderr).splitlines()
    keep=('MIRROR_', 'CELIKOM_MIRROR_', 'fatal:', 'error:', 'FAILED')
    picked=[l for l in lines if any(k in l for k in keep)]
    for line in picked[-42:]:
        line=re.sub(r'https?://[^\s]+','[url-redacted]',line)
        line=re.sub(r'[A-Za-z0-9_=-]{64,}','[opaque-redacted]',line)
        print('A1497_SYNC_OUT',line[:280])
    return p.returncode
dry=run(['runuser','-u','celikom-mirror','--','/usr/local/sbin/celikom-mirror-sync','--dry-run'],300)
if dry==0:
    print('A1497_MIRROR_DRY_RUN_PASS')
    live=run(['/usr/bin/systemctl','start','celikom-mirror-sync.service'],300)
    print('A1497_MIRROR_START_RC',live)
else:
    print('A1497_MIRROR_DRY_RUN_FAIL_NO_LIVE_PUSH')
for prop in ('ActiveState','Result','ExecMainStatus'):
    p=subprocess.run(['systemctl','show','celikom-mirror-sync.service','--property='+prop,'--value'],capture_output=True,text=True,timeout=10)
    print('A1497_MIRROR_STATE',prop,p.stdout.strip())
m='/home/celikom-mirror/github-mirror.git'
p=subprocess.run(['git','-c','safe.directory='+m,'--git-dir='+m,'rev-parse','--verify','refs/heads/main'],capture_output=True,text=True,timeout=10)
print('A1497_FINAL_MAIN_SHA',p.stdout.strip() if p.returncode==0 else 'UNAVAILABLE')
PY
