#!/bin/bash
set -Eeuo pipefail
umask 077
python3 - <<'PY'
from pathlib import Path
import hashlib,os,shutil,stat,subprocess,tempfile
source='15457db4e7dff3ac41fe6b584cad4f46ac1caf88'
mirror='/home/celikom-mirror/github-mirror.git'
r=subprocess.run(['systemctl','start','celikom-mirror-sync.service'],capture_output=True)
if r.returncode:print('W225_MIRROR_NONZERO_REQUIRED_HISTORY_MUST_STILL_VERIFY')
git=['git','-c','safe.directory='+mirror,'--git-dir='+mirror]
subprocess.run(git+['merge-base','--is-ancestor',source,'refs/heads/main'],check=True,capture_output=True)
p=Path('/srv/celikom/app/staging-20261122/src/Update/UpdateDeliveryAdminView.php')
st=p.lstat();assert stat.S_ISREG(st.st_mode)
old=p.read_bytes();assert hashlib.sha256(old).hexdigest()=='ac20f7c108572de7023f62abd94c8c3c2f49b4a336183d5db8bb9199e99f5f1d'
new=subprocess.check_output(git+['show',source+':server/src/Update/UpdateDeliveryAdminView.php'])
assert hashlib.sha256(new).hexdigest()=='ea9c24abdcf69e9f38279398668c76df5dcfcf680fef0049ade1fa0509cc0154'
backup=Path(tempfile.mkdtemp(prefix='celikom-w225-admin-report-age-',dir='/root'));shutil.copy2(p,backup/p.name)
fd,tmp=tempfile.mkstemp(prefix='.w225-',suffix='.php',dir=p.parent)
try:
    with os.fdopen(fd,'wb') as f:f.write(new)
    os.chmod(tmp,stat.S_IMODE(st.st_mode));os.chown(tmp,st.st_uid,st.st_gid)
    subprocess.run(['php','-l',tmp],check=True,capture_output=True)
    assert p.read_bytes()==old
    os.replace(tmp,p)
    try:
        code=r'''
require '/srv/celikom/app/staging-20261122/bootstrap.php';
$c=require '/srv/celikom/app/staging-20261122/config/app.php';
$p=\Celikom\Database\Connection::open($c);
$h=(new \Celikom\Update\UpdateDeliveryAdminView($p))->render([]);
if(!str_contains($h,'<th>Результат</th>')||str_contains($h,'Нет связи больше 30 минут'))exit(1);
echo 'W225_LIVE_ADMIN_REPORT_AGE_RENDER_PASS'.PHP_EOL;
'''
        result=subprocess.run(['runuser','-u','www-data','--','php','-r',code],check=True,capture_output=True,text=True)
        print(result.stdout.strip())
    except BaseException:
        shutil.copy2(backup/p.name,p);os.chown(p,st.st_uid,st.st_gid)
        raise
finally:
    if Path(tmp).exists():Path(tmp).unlink()
print('W225_ADMIN_REPORT_AGE_DEPLOYED_PRESENTATION_ONLY')
PY
