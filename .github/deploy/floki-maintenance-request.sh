#!/bin/bash
set -Eeuo pipefail
umask 077
python3 - <<'PY'
import os, pathlib, re, stat, subprocess
def cmd(args):
    p=subprocess.run(args,capture_output=True,text=True,timeout=25)
    return p.returncode,p.stdout,p.stderr
name='celikom-mirror-sync.service'
for prop in ('ActiveState','Result','ExecMainStatus','FragmentPath'):
    rc,out,err=cmd(['/usr/bin/systemctl','show',name,'--property='+prop,'--value'])
    print('A1497_SYNC_'+prop, out.strip()[:180], 'rc='+str(rc))
rc,out,err=cmd(['/usr/bin/systemctl','cat',name])
for line in out.splitlines():
    if line.strip().startswith(('ExecStart=','User=','WorkingDirectory=')):
        if line.strip().startswith('ExecStart='):
            raw=line.split('=',1)[1]
            print('A1497_SYNC_EXEC_START_COMMAND',re.sub(r'[^ /a-zA-Z0-9._-]+','_',raw)[:250])
        else:print('A1497_SYNC_UNIT_FIELD',line.strip()[:200])
rc,out,err=cmd(['/usr/bin/journalctl','-u',name,'-n','50','--no-pager','-o','cat'])
patterns=('fatal:','error:','failed','denied','not found','access','credential','http','sync')
for line in out.splitlines():
    if any(x in line.lower() for x in patterns):
        v=re.sub(r'https?://[^\s]+','[url-redacted]',line)
        v=re.sub(r'(?i)(token|password|authorization|secret)([^\s]*)','[credential-redacted]',v)
        v=re.sub(r'[A-Za-z0-9_=-]{45,}','[opaque-redacted]',v)
        print('A1497_SYNC_JOURNAL',v[-280:])
for name,path in [('mirror','/home/celikom-mirror/github-mirror.git'),('spool','/srv/celikom/ci-runner/runner/celikom-a1-497-spool'),('receipt','/srv/celikom/ci-runner/runner/celikom-a1-497-spool/receipts'),('ci-home','/home/runner/celikom-a1-497-spool/receipts'),('root-consumer','/usr/local/lib/celikom-android-a1/consumer.py')]:
    p=pathlib.Path(path)
    try:
        s=p.lstat()
        print('A1497_PATH',name,'uid='+str(s.st_uid),'gid='+str(s.st_gid),'mode='+oct(stat.S_IMODE(s.st_mode)),'dir='+str(stat.S_ISDIR(s.st_mode)))
    except FileNotFoundError: print('A1497_PATH_MISSING',name)
m='/home/celikom-mirror/github-mirror.git'
rc,out,err=cmd(['/usr/bin/git','-c','safe.directory='+m,'--git-dir='+m,'rev-parse','--verify','refs/heads/main'])
print('A1497_MIRROR_MAIN',out.strip()[:50] if rc==0 else 'UNAVAILABLE')
print('A1497_PREFLIGHT_READONLY_DONE')
PY
