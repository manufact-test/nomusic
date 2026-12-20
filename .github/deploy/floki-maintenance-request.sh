#!/bin/bash
set -Eeuo pipefail
umask 077
python3 - <<'PY'
import os,pathlib,re,stat,subprocess
p=pathlib.Path('/usr/local/sbin/celikom-mirror-sync')
s=p.lstat()
print('A1497_SYNC_SCRIPT_UID_MODE',s.st_uid,oct(stat.S_IMODE(s.st_mode)),'size',s.st_size)
for i,line in enumerate(p.read_text().splitlines(),1):
    if re.search(r'(TOKEN|PASSWORD|SECRET|PRIVATE|AUTH|API.KEY|CREDENTIAL)',line,re.I):
        print('A1497_SCRIPT_LINE',i,'[auth-sensitive expression redacted]')
    else:
        line=re.sub(r'(?i)https?://[^\s]+','[url-redacted]',line)
        line=re.sub(r'[a-zA-Z0-9_=-]{64,}','[opaque-redacted]',line)
        print('A1497_SCRIPT_LINE',i,line[:250])
mirror='/home/celikom-mirror/github-mirror.git'
for kind,args in [
('git_remotes',['/usr/bin/git','--git-dir='+mirror,'remote']),
('mirror_refs',['/usr/bin/git','--git-dir='+mirror,'for-each-ref','--count=5','--format=%(refname:short) %(objectname:short)','refs/heads/']),
('service_users',['/usr/bin/systemctl','show','celikom-mirror-sync.service','-p','User','-p','Group','-p','WorkingDirectory']),
]:
    r=subprocess.run(args,capture_output=True,text=True,timeout=15)
    print('A1497_CONFIG',kind,'rc',r.returncode,'out',r.stdout.strip()[:500])
for path in ['/home/celikom-mirror/.ssh','/home/celikom-mirror/.git-credentials','/home/celikom-mirror/.config/gh/hosts.yml','/root/celikom-secrets/android-release-github-readonly-token','/root/.config/gh/hosts.yml']:
    p=pathlib.Path(path)
    try:
        s=p.lstat()
        print('A1497_AUTH_PATH',path,'exists','uid',s.st_uid,'mode',oct(stat.S_IMODE(s.st_mode)))
    except FileNotFoundError: print('A1497_AUTH_PATH',path,'absent')
root=pathlib.Path('/srv/celikom/ci-runner/runner/celikom-a1-497-spool/receipts/a1-24025626-7c144b97cb960041ecd5d85c3526b23d5c366a0305d036f2d1469eb8ccaa9f78.json')
try:
    st=root.lstat()
    print('A1497_RECEIPT_FILE',st.st_uid,st.st_gid,oct(stat.S_IMODE(st.st_mode)),'size',st.st_size)
except FileNotFoundError: print('A1497_RECEIPT_FILE_ABSENT')
for entry in ['/srv/celikom/ci-runner/runner','/srv/celikom/ci-runner/runner/celikom-a1-497-spool','/srv/celikom/ci-runner/runner/celikom-a1-497-spool/receipts']:
    st=pathlib.Path(entry).lstat()
    print('A1497_RECEIPT_ANCESTOR',entry,'uid',st.st_uid,'mode',oct(stat.S_IMODE(st.st_mode)))
PY
