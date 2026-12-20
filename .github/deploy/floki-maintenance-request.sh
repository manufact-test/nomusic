#!/bin/bash
set -Eeuo pipefail
umask 077
python3 - <<'PY'
import os,pathlib,subprocess,hashlib,stat
service='celikom-mirror-sync.service'
sync=subprocess.run(['systemctl','start',service],capture_output=True,text=True,timeout=300)
print('A1497_FINAL_REPEAT_MIRROR_SYNC_RC',sync.returncode)
if sync.returncode:
    r=subprocess.run(['journalctl','-u',service,'-n','16','-o','cat','--no-pager'],capture_output=True,text=True,timeout=15)
    for line in r.stdout.splitlines():
        if line.startswith(('MIRROR_','CELIKOM_MIRROR_')): print('A1497_FINAL_MIRROR_LOG',line[:250])
assert sync.returncode==0
for unit in ['celikom-mirror-sync.timer','celikom-android-a1-497.timer']:
    for op in ['is-active','is-enabled']:
        p=subprocess.run(['systemctl',op,unit],capture_output=True,text=True,timeout=12)
        print('A1497_FINAL_TIMER',unit,op,p.stdout.strip(),p.returncode)
for unit in ['celikom-mirror-sync.service','celikom-android-a1-497.service']:
    p=subprocess.run(['systemctl','show',unit,'--property=Result','--property=ExecMainStatus'],capture_output=True,text=True,timeout=12)
    print('A1497_FINAL_UNIT',unit,p.stdout.strip().replace('\n',' '))
root=pathlib.Path('/usr/local/lib/celikom-android-a1/consumer.py')
s=root.lstat()
assert s.st_uid==0 and stat.S_ISREG(s.st_mode) and not s.st_mode&0o022
p=subprocess.run(['git','hash-object',str(root)],capture_output=True,text=True,timeout=12,check=True)
assert p.stdout.strip()=='02a9415ab2c1d7456a13f6f50191ef40133adf03'
print('A1497_FINAL_ROOT_SOURCE_EXACT')
owner=pathlib.Path('/srv/celikom-releases/owner-downloads/CELIKOM-A1-owner-latest.apk')
assert owner.is_file() and not owner.is_symlink()
h=hashlib.sha256()
with owner.open('rb') as f:
    while data:=f.read(1048576):h.update(data)
assert owner.stat().st_size==72097830 and h.hexdigest()=='7c144b97cb960041ecd5d85c3526b23d5c366a0305d036f2d1469eb8ccaa9f78'
print('A1497_FINAL_PRIVATE_OWNER_FILE_EXACT_SIGNED_BYTES')
for path in ['/srv/celikom-releases/public/android-a1-stable/a1-stable.json','/srv/celikom-releases/public/android-a1-stable/accepted.json']:
    assert not pathlib.Path(path).exists()
print('A1497_FINAL_PUBLIC_NOT_PUBLISHED')
print('A1497_READY_FOR_GITHUB_ENVIRONMENT_REVIEWER_GATE_ONLY')
PY
