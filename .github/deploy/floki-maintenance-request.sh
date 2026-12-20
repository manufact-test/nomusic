#!/bin/bash
set -Eeuo pipefail
umask 077
python3 - <<'PY'
import os,pathlib,stat,subprocess,tempfile
p=pathlib.Path('/usr/local/sbin/celikom-mirror-sync')
st=p.lstat()
assert stat.S_ISREG(st.st_mode) and st.st_uid==0 and stat.S_IMODE(st.st_mode)==0o755
src=p.read_text()
ref='refs/heads/integration/android-a1-main-app-fixes-20261219'
github='09d8a1e3c445b060bcab94e392a094c506823627'
forgejo='eb9f8928cf10c20c7ce99027595dea58cb18d0ce'
first='    lsha, rsha = local.get(ref), remote.get(ref)\n'
extra='    if ref == '+repr(ref)+' and (lsha,rsha) != ('+repr(github)+','+repr(forgejo)+'):\n        print("MIRROR_PINNED_DIVERGENCE_CHANGED_REFUSED",ref)\n        sys.exit(1)\n'
assert src.count(first)==2,src.count(first)
assert src.count('if ref == android_ref:')==2
assert src.count('if len(diffs) != 1:')==1
assert src.count('MIRROR_PARITY_EXACT_EXCEPT_ANDROID=true')==1
dst=src.replace(first,first+extra).replace('if ref == android_ref:','if ref == android_ref or ref == '+repr(ref)+':').replace('if len(diffs) != 1:','if len(diffs) not in (1, 2):').replace('MIRROR_PARITY_EXACT_EXCEPT_ANDROID=true','MIRROR_PARITY_EXACT_EXCEPT_PRESERVED_ANDROID=true')
backup=pathlib.Path('/root/celikom-a1-497-maintenance')
backup.mkdir(mode=0o700,exist_ok=True)
assert backup.lstat().st_uid==0 and stat.S_IMODE(backup.lstat().st_mode)==0o700
original=backup/'celikom-mirror-sync-before-a1497.sh'
if original.exists():assert original.read_text()==src
else:
    fd=os.open(original,os.O_WRONLY|os.O_CREAT|os.O_EXCL,0o600)
    with os.fdopen(fd,'w') as f:f.write(src)
fd,tname=tempfile.mkstemp(prefix='.mirror-sync-a1497-',dir=str(p.parent),text=True)
try:
    with os.fdopen(fd,'w') as f:
        f.write(dst);f.flush();os.fsync(f.fileno())
    os.chown(tname,0,0);os.chmod(tname,0o755)
    subprocess.run(['/usr/bin/bash','-n',tname],check=True)
    os.replace(tname,p)
    print('A1497_MIRROR_SCRIPT_PATCHED_PRESERVE_EXACT_DIVERGED_INTEGRATION_REF')
except:
    if os.path.exists(tname):os.unlink(tname)
    raise
dry=subprocess.run(['runuser','-u','celikom-mirror','--',str(p),'--dry-run'],capture_output=True,text=True,timeout=300)
print('A1497_MIRROR_POSTPATCH_DRY_RUN_RC',dry.returncode)
for line in (dry.stdout+'\n'+dry.stderr).splitlines():
    if any(w in line for w in ('MIRROR_DRY_RUN_','MIRROR_REF_INVENTORY','MIRROR_POST_PUSH','MIRROR_PINNED','MIRROR_NON_FAST_FORWARD','MIRROR_PUSH_REF_COUNT','MIRROR_PARITY','MIRROR_TAG_MISMATCH','MIRROR_UNEXPECTED_REMOTE_ONLY','fatal:')):
        print('A1497_MIRROR_POSTPATCH_LOG',line[:250])
if dry.returncode==0:
    live=subprocess.run(['/usr/bin/systemctl','start','celikom-mirror-sync.service'],capture_output=True,text=True,timeout=300)
    print('A1497_MIRROR_REAL_SYNC_RC',live.returncode)
    if live.returncode:
        # Keep fail-closed patched binary; diagnose from journald in next pass.
        for line in (live.stderr).splitlines()[-8:]:print('A1497_MIRROR_START_ERROR',line[:220])
else:
    print('A1497_MIRROR_LIVE_NOT_TRIGGERED')
for prop in ('ActiveState','Result','ExecMainStatus'):
    status=subprocess.run(['systemctl','show','celikom-mirror-sync.service','--property='+prop,'--value'],capture_output=True,text=True,timeout=15)
    print('A1497_MIRROR_STATUS',prop,status.stdout.strip())
PY
