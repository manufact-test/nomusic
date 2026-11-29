#!/bin/bash
set -Eeuo pipefail
umask 077
python3 <<'PYPATCH'
from pathlib import Path
import hashlib,os,tempfile,subprocess,stat
source='d4c6f4d4143d3dda8498cde6987daeabb2d99071'
subprocess.run(['systemctl','start','celikom-mirror-sync.service'],capture_output=True,timeout=120)
git=['git','-c','safe.directory=/home/celikom-mirror/github-mirror.git','--git-dir=/home/celikom-mirror/github-mirror.git']
subprocess.run(git+['merge-base','--is-ancestor',source,'refs/heads/main'],check=True,capture_output=True,timeout=15)
p=Path('/srv/celikom/app/staging-20261122/src/Admin/ModerationService.php');st=p.lstat()
assert stat.S_ISREG(st.st_mode) and not p.is_symlink()
old=p.read_bytes();assert hashlib.sha256(old).hexdigest()=='bdf6243b862f3e1cfb03de5f91be90580be9e51a3bb3895a3f3ac3d9223e076a','MODERATION_CHANGED_REFUSED'
data=subprocess.run(git+['show',source+':server/src/Admin/ModerationService.php'],capture_output=True,check=True,timeout=20).stdout
backup=Path(tempfile.mkdtemp(prefix='backend-backup-100-history-',dir='/srv/celikom-releases/private/extension'))
b=backup/'ModerationService.php';b.write_bytes(old);b.chmod(0o600)
fd,tmp=tempfile.mkstemp(prefix='.review100-',dir=p.parent)
try:
 with os.fdopen(fd,'wb') as f:f.write(data);f.flush();os.fsync(f.fileno())
 os.chown(tmp,st.st_uid,st.st_gid);os.chmod(tmp,stat.S_IMODE(st.st_mode))
 r=subprocess.run(['runuser','-u','www-data','--','php','-l',tmp],capture_output=True,text=True,timeout=10)
 assert r.returncode==0,'REVIEW_PHP_LINT_FAILED'
 os.replace(tmp,p)
 print('REJECTION_100_REPEAT_REVIEW_HASH_VERIFIED',hashlib.sha256(p.read_bytes()).hexdigest())
finally:
 if os.path.exists(tmp):os.unlink(tmp)
PYPATCH

python3 <<'PYBUILD'
import subprocess,json,posixpath,urllib.request,hashlib,lzma,shutil
from pathlib import Path
source="d4c6f4d4143d3dda8498cde6987daeabb2d99071"
subprocess.run(['systemctl','start','celikom-mirror-sync.service'],capture_output=True,timeout=120)
git=["git","-c","safe.directory=/home/celikom-mirror/github-mirror.git","--git-dir=/home/celikom-mirror/github-mirror.git"]
subprocess.run(git+["merge-base","--is-ancestor",source,"refs/heads/main"],check=True,capture_output=True,timeout=15)
runner_uid=str(Path("/srv/celikom/ci-runner/runner/celikom-build-spool").stat().st_uid)
assert runner_uid!="0"
print("EXTENSION_100_ACTUAL_SPOOL_OWNER_UID",runner_uid)
base=["docker","exec","--user",runner_uid,"celikom-floki-ci01"]
node='/home/runner/_work/_tool/node/24.22.3/x64/bin/node'
r=subprocess.run(base+[node,'--version'],capture_output=True,text=True,check=True,timeout=10)
assert r.stdout.startswith('v24.')

r=subprocess.run(base+["mktemp","-d","/home/runner/celikom-build-spool/.work-extension100-owner.XXXXXXXX"],capture_output=True,text=True,check=True,timeout=15)
directory=r.stdout.strip()
assert directory.startswith("/home/runner/celikom-build-spool/.work-extension100-owner.") and directory.count("/")==4
archive=subprocess.run(git+["archive",source,"extension","scripts","package.json","package-lock.json","server/composer.json",".github/scripts/floki-private-build-spool.mjs"],capture_output=True,check=True,timeout=60).stdout
assert len(archive)<64*1024*1024
subprocess.run(["docker","exec","-i","--user",runner_uid,"celikom-floki-ci01","tar","-xf","-","-C",directory],input=archive,check=True,capture_output=True,timeout=30)
js=r"""
import {spawnSync} from 'node:child_process';
import {readdirSync,readFileSync,writeFileSync,mkdirSync} from 'node:fs';
import {createHash} from 'node:crypto';
import path from 'node:path';
mkdirSync('.temporary',{recursive:true});
const env={...process.env,TMPDIR:path.resolve('.temporary'),CELIKOM_API_BASE_URL:'https://api.celikom.com',PATH:path.dirname(process.execPath)+':'+process.env.PATH};
function run(args){
 const r=spawnSync(process.execPath,args,{env,encoding:'utf8',timeout:240000,maxBuffer:8*1024*1024});
 if(r.status!==0){console.log((r.stdout||'').slice(-3500),(r.stderr||'').slice(-2000));throw Error('ISOLATED_BUILD_CHECK_FAILED');}
 console.log((r.stdout||'').slice(-1200));
 return r.stdout||'';
}
run(['--disable-warning=ExperimentalWarning','extension/scripts/build.mjs','--unpacked-only']);
const tests=readdirSync('extension/tests').filter(x=>x.endsWith('.test.mjs')).map(x=>'extension/tests/'+x);
const report=run(['--test','--test-concurrency=2',...tests]);
if(!/pass 528/.test(report))throw Error('EXPECTED_528_TESTS');
run(['--disable-warning=ExperimentalWarning','extension/scripts/build.mjs']);
run(['extension/scripts/validate-manifest.mjs']);
run(['scripts/security-audit.mjs']);
const zip=readFileSync('extension/dist/celikom-extension-0.4.100.zip');
const sha=createHash('sha256').update(zip).digest('hex');
if(zip.length!==2508874||sha!=='0d80df04ee874ca8c593a44c6b6185d4497f9d93a5095075b2d973f6dfbe3e30')throw Error('PACKAGE_MISMATCH');
writeFileSync('private-owner-build-verified.json',JSON.stringify({source:'d4c6f4d4143d3dda8498cde6987daeabb2d99071',tests:528,size:zip.length,sha256:sha}));
console.log('EXTENSION_100_ISOLATED_BUILD_CHECKS_PASS',sha,zip.length);
"""
r=subprocess.run(["docker","exec","-i","--user",runner_uid,"--workdir",directory,"celikom-floki-ci01",node,"--input-type=module","-"],input=js,capture_output=True,text=True,timeout=600)
print(r.stdout[-12000:],end="")
assert r.returncode==0,"UNPRIVILEGED_EXTENSION_BUILD_FAILED"
print("EXTENSION_100_ISOLATED_BUILD_LOCATION",json.dumps({"directory":directory,"node":node,"source":source}))
old='/home/runner/celikom-build-spool/.work-extension100-owner.4fktsF0l'
assert old.startswith('/home/runner/celikom-build-spool/.work-extension100-owner.') and old.count('/')==4
subprocess.run(base+['rm','-rf','--',old],check=True,capture_output=True,timeout=30)
print('EXTENSION_100_SUPERSEDED_TEST_EXPECTATION_BUILD_CLEANED')

PYBUILD
