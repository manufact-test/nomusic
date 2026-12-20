#!/bin/bash
set -Eeuo pipefail
umask 077
python3 - <<'PY'
import hashlib,json,os,pathlib,pwd,stat,subprocess,tempfile
mirror='/home/celikom-mirror/github-mirror.git'
commit='b1c334fb97fcc9bc5f549c3b4e42d4a113ef3fb0'
codepath='.github/scripts/floki-a1-497-release-root.py'
old_blob='58d08cd61dff9336f90f81976b10f1a01ee1234c'
new_blob='eadf2a7c0a2759e887f341819c0ee45580c6007c'
service=subprocess.run(['systemctl','start','celikom-mirror-sync.service'],capture_output=True,text=True,timeout=300)
print('A1497_MIRROR_REFRESH_RC',service.returncode)
assert service.returncode==0,'MIRROR_NOT_READY'
p=subprocess.run(['git','-c','safe.directory='+mirror,'--git-dir='+mirror,'rev-parse','refs/heads/feature/android-main-update-center-20261220'],capture_output=True,text=True,timeout=15,check=True)
print('A1497_MIRROR_FEATURE_HEAD',p.stdout.strip())
assert p.stdout.strip()==commit,'FEATURE_HEAD_MOVED_OR_MIRROR_STALE'
r=subprocess.run(['git','-c','safe.directory='+mirror,'--git-dir='+mirror,'show',commit+':'+codepath],capture_output=True,timeout=20,check=True)
source=r.stdout
blob=subprocess.run(['git','hash-object','--stdin'],input=source,capture_output=True,timeout=20,check=True).stdout.decode().strip()
print('A1497_NEW_ROOT_BLOB',blob)
assert blob==new_blob
compile(source.decode('utf-8'),codepath,'exec')
dst=pathlib.Path('/usr/local/lib/celikom-android-a1/consumer.py')
s=dst.lstat()
assert stat.S_ISREG(s.st_mode) and s.st_uid==0 and stat.S_IMODE(s.st_mode)==0o644
current=dst.read_bytes()
cur=subprocess.run(['git','hash-object','--stdin'],input=current,capture_output=True,timeout=20,check=True).stdout.decode().strip()
print('A1497_OLD_LIVE_ROOT_BLOB',cur)
assert cur in (old_blob,new_blob),'LIVE_ROOT_HAS_UNREVIEWED_CHANGES'
backup=pathlib.Path('/root/celikom-a1-497-maintenance/android-consumer-before-approval-fix.py')
if not backup.exists():
    fd=os.open(backup,os.O_WRONLY|os.O_CREAT|os.O_EXCL,0o600)
    with os.fdopen(fd,'wb') as f:f.write(current)
else:
    assert backup.read_bytes()==current or cur==new_blob
if cur!=new_blob:
    fd,tmp=tempfile.mkstemp(prefix='.a1-497-consumer-',dir=str(dst.parent))
    try:
        with os.fdopen(fd,'wb') as f:
            f.write(source);f.flush();os.fsync(f.fileno())
        os.chown(tmp,0,0);os.chmod(tmp,0o644)
        os.replace(tmp,dst)
    finally:
        if os.path.exists(tmp):os.unlink(tmp)
    print('A1497_ROOT_CONSUMER_INSTALLED_EXACT_REVIEWED_BLOB')
else:print('A1497_ROOT_CONSUMER_ALREADY_INSTALLED')
try:
    a=subprocess.run(['systemctl','start','celikom-android-a1-497.service'],capture_output=True,text=True,timeout=220)
    print('A1497_ROOT_SERVICE_START_RC',a.returncode)
    if a.returncode!=0:raise RuntimeError('ROOT_SERVICE_START_FAILED')
except:
    if cur!=new_blob:
        fd,tmp=tempfile.mkstemp(prefix='.a1-497-rollback-',dir=str(dst.parent))
        with os.fdopen(fd,'wb') as f:f.write(current)
        os.chown(tmp,0,0);os.chmod(tmp,0o644);os.replace(tmp,dst)
        print('A1497_ROOT_CONSUMER_ROLLED_BACK')
    raise
p=pathlib.Path('/srv/celikom/ci-runner/runner/celikom-a1-497-spool/receipts/a1-24025626-7c144b97cb960041ecd5d85c3526b23d5c366a0305d036f2d1469eb8ccaa9f78.json')
parent=p.parent.lstat()
receipt=p.lstat()
assert parent.st_uid==0 and stat.S_ISDIR(parent.st_mode) and not parent.st_mode&0o022
assert receipt.st_uid==0 and stat.S_ISREG(receipt.st_mode) and not receipt.st_mode&0o022
data=json.loads(p.read_bytes())
assert data['version_code']==24025626 and data['sha256']=='7c144b97cb960041ecd5d85c3526b23d5c366a0305d036f2d1469eb8ccaa9f78' and data['https_verified'] is True and data['source_commit']=='06369db6f999e1c9eec37309dd74d5b6e779b06f'
uid=pathlib.Path('/srv/celikom/ci-runner/runner').lstat().st_uid
username=pwd.getpwuid(uid).pw_name
validation="""import json,pathlib,stat
p=pathlib.Path('/srv/celikom/ci-runner/runner/celikom-a1-497-spool/receipts/a1-24025626-7c144b97cb960041ecd5d85c3526b23d5c366a0305d036f2d1469eb8ccaa9f78.json')
s=p.lstat(); par=p.parent.lstat()
assert s.st_uid==0 and stat.S_ISREG(s.st_mode) and not s.st_mode&0o022
assert par.st_uid==0 and stat.S_ISDIR(par.st_mode) and not par.st_mode&0o022
d=json.loads(p.read_bytes())
assert d['https_verified'] is True and d['version_code']==24025626 and d['sha256']=='7c144b97cb960041ecd5d85c3526b23d5c366a0305d036f2d1469eb8ccaa9f78'
print('A1497_CI_USER_READS_AUTHENTIC_ROOT_HTTPS_RECEIPT')
"""
checked=subprocess.run(['runuser','-u',username,'--','python3','-c',validation],capture_output=True,text=True,timeout=20)
print('A1497_CI_RECEIPT_PROBE_RC',checked.returncode,checked.stdout.strip())
assert checked.returncode==0,'RUNNER_CANNOT_READ_ROOT_RECEIPT'
print('A1497_ANDROID_TIMER_ACTIVE',subprocess.run(['systemctl','is-active','celikom-android-a1-497.timer'],capture_output=True,text=True).stdout.strip())
for label,url in [('stable','https://celikom.com/updates/android/a1-stable.json'),('owner','https://celikom.com/downloads/android/a1-owner/latest.apk'),('windows','https://celikom.com/downloads/windows/CELIKOM-Windows-stable.exe')]:
    p=subprocess.run(['curl','-sS','--max-redirs','0','--max-time','20','-o','/dev/null','-w','%{http_code}',url],capture_output=True,text=True,timeout=25)
    print('A1497_HTTPS',label,p.stdout.strip())
    assert p.stdout.strip()=={'stable':'404','owner':'401','windows':'200'}[label]
print('A1497_ROOT_REPAIRED_OWNER_ONLY_PUBLIC_STILL_DISABLED')
PY
