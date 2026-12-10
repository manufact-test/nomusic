#!/bin/bash
set -Eeuo pipefail
python3 <<'PYBUILD'
import subprocess,json,posixpath,urllib.request,hashlib,lzma,shutil
from pathlib import Path
source="e36b87fefb94d84b33ef83beda47abf7568c3f47"
subprocess.run(['systemctl','start','celikom-mirror-sync.service'],capture_output=True,timeout=120)
git=["git","-c","safe.directory=/home/celikom-mirror/github-mirror.git","--git-dir=/home/celikom-mirror/github-mirror.git"]
subprocess.run(git+["merge-base","--is-ancestor",source,"refs/heads/main"],check=True,capture_output=True,timeout=15)
runner_uid=str(Path("/srv/celikom/ci-runner/runner/celikom-build-spool").stat().st_uid)
assert runner_uid!="0"
print("EXTENSION_101_ACTUAL_SPOOL_OWNER_UID",runner_uid)
base=["docker","exec","--user",runner_uid,"celikom-floki-ci01"]
node='/home/runner/_work/_tool/node/24.22.3/x64/bin/node'
r=subprocess.run(base+[node,'--version'],capture_output=True,text=True,check=True,timeout=10)
assert r.stdout.startswith('v24.')

r=subprocess.run(base+["mktemp","-d","/home/runner/celikom-build-spool/.work-extension101-owner.XXXXXXXX"],capture_output=True,text=True,check=True,timeout=15)
directory=r.stdout.strip()
assert directory.startswith("/home/runner/celikom-build-spool/.work-extension101-owner.") and directory.count("/")==4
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
if(!/pass 541/.test(report))throw Error('EXPECTED_541_TESTS');
run(['--disable-warning=ExperimentalWarning','extension/scripts/build.mjs']);
run(['extension/scripts/validate-manifest.mjs']);
run(['scripts/security-audit.mjs']);
const zip=readFileSync('extension/dist/celikom-extension-0.4.101.zip');
const sha=createHash('sha256').update(zip).digest('hex');
if(zip.length!==2510151||sha!=='c27a78bddcf959a93334401aad5f607b4810aa45f03cb17fd596fffe8e818911')throw Error('PACKAGE_MISMATCH');
writeFileSync('private-owner-build-verified.json',JSON.stringify({source:'e36b87fefb94d84b33ef83beda47abf7568c3f47',tests:541,size:zip.length,sha256:sha}));
console.log('EXTENSION_101_ISOLATED_BUILD_CHECKS_PASS',sha,zip.length);
"""
r=subprocess.run(["docker","exec","-i","--user",runner_uid,"--workdir",directory,"celikom-floki-ci01",node,"--input-type=module","-"],input=js,capture_output=True,text=True,timeout=600)
print(r.stdout[-12000:],end="")
assert r.returncode==0,"UNPRIVILEGED_EXTENSION_BUILD_FAILED"
print("EXTENSION_101_ISOLATED_BUILD_LOCATION",json.dumps({"directory":directory,"node":node,"source":source}))
PYBUILD

