#!/bin/bash
set -Eeuo pipefail
umask 077
python3 - <<'PY'
import os,pathlib,stat,subprocess,tempfile,json,urllib.request,urllib.error
mirror='/home/celikom-mirror/github-mirror.git'
branch='feature/android-main-update-center-20261220'
filename='.github/scripts/floki-a1-497-release-root.py'
wanted='02a9415ab2c1d7456a13f6f50191ef40133adf03'
before='eadf2a7c0a2759e887f341819c0ee45580c6007c'
cmd=lambda args,**kw:subprocess.run(args,capture_output=True,check=True,timeout=kw.pop('timeout',50),**kw)
sync=subprocess.run(['systemctl','start','celikom-mirror-sync.service'],capture_output=True,text=True,timeout=300)
print('A1497_MIRROR_FINAL_SYNC_RC',sync.returncode)
assert sync.returncode==0,'MIRROR_SYNC_NOT_REPAIRED'
head=cmd(['git','-c','safe.directory='+mirror,'--git-dir='+mirror,'rev-parse','refs/heads/'+branch]).stdout.decode().strip()
assert head=='532f78bb999c9b8e299e291cef935cd6e7b8d8bf','FEATURE_MOVED'
src=cmd(['git','-c','safe.directory='+mirror,'--git-dir='+mirror,'show',head+':'+filename]).stdout
sha=cmd(['git','hash-object','--stdin'],input=src).stdout.decode().strip()
assert sha==wanted,'SOURCE_CHANGED'
compile(src.decode(),filename,'exec')
dst=pathlib.Path('/usr/local/lib/celikom-android-a1/consumer.py')
s=dst.lstat()
assert stat.S_ISREG(s.st_mode) and s.st_uid==0 and stat.S_IMODE(s.st_mode)==0o644
old=dst.read_bytes()
old_sha=cmd(['git','hash-object','--stdin'],input=old).stdout.decode().strip()
assert old_sha in (before,'c9e679957f4375c913e66dabbe88d03d5e580463',wanted),'LIVE_CONSUMER_UNKNOWN'
if old_sha!=wanted:
    fd,tmp=tempfile.mkstemp(prefix='.a1-497-root-',dir=str(dst.parent))
    try:
        with os.fdopen(fd,'wb') as stream:
            stream.write(src);stream.flush();os.fsync(stream.fileno())
        os.chown(tmp,0,0);os.chmod(tmp,0o644)
        os.replace(tmp,dst)
    finally:
        if os.path.exists(tmp):os.unlink(tmp)
print('A1497_ROOT_CONSUMER_FINAL_BLOB',sha)
job=subprocess.run(['systemctl','start','celikom-android-a1-497.service'],capture_output=True,text=True,timeout=240)
print('A1497_ANDROID_ROOT_SERVICE_RC',job.returncode)
if job.returncode:
    if old_sha!=wanted:
        fd,tmp=tempfile.mkstemp(prefix='.a1-497-rollback-',dir=str(dst.parent))
        with os.fdopen(fd,'wb') as stream:stream.write(old)
        os.chown(tmp,0,0);os.chmod(tmp,0o644);os.replace(tmp,dst)
    raise RuntimeError('ROOT_SERVICE_FAILED_ROLLED_BACK')
p=pathlib.Path('/srv/celikom/ci-runner/runner/celikom-a1-497-spool/receipts/a1-24025626-7c144b97cb960041ecd5d85c3526b23d5c366a0305d036f2d1469eb8ccaa9f78.json')
parent=p.parent.lstat();s=p.lstat()
assert parent.st_uid==0 and stat.S_ISDIR(parent.st_mode) and not parent.st_mode&0o022
assert s.st_uid==0 and stat.S_ISREG(s.st_mode) and not s.st_mode&0o022
d=json.loads(p.read_bytes())
assert d['schema']==1 and d['channel']=='owner-only'
assert d['https_verified'] is True and d['version_code']==24025626
assert d['size']==72097830 and d['sha256']=='7c144b97cb960041ecd5d85c3526b23d5c366a0305d036f2d1469eb8ccaa9f78'
assert d['source_run']==50672518214 and d['source_commit']=='06369db6f999e1c9eec37309dd74d5b6e779b06f'
print('A1497_INDEPENDENT_ROOT_HTTPS_RECEIPT_EXACT_PASS')
for name,url,expected in [
    ('stable','https://celikom.com/updates/android/a1-stable.json',404),
    ('owner','https://celikom.com/downloads/android/a1-owner/latest.apk',401),
    ('windows','https://celikom.com/downloads/windows/CELIKOM-Windows-stable.exe',200)]:
    try:
        r=urllib.request.urlopen(urllib.request.Request(url,method='HEAD'),timeout=20)
        code=r.status;r.close()
    except urllib.error.HTTPError as error:code=error.code
    print('A1497_PREAPPROVAL_HTTPS',name,code)
    assert code==expected
print('A1497_ROOT_FINAL_INSTALL_SAFE_NO_PRODUCTION_PUBLICATION')
PY
