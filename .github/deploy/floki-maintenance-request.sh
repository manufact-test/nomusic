#!/bin/bash
set -Eeuo pipefail
umask 077
python3 - <<'PY'
from pathlib import Path
import stat,runpy,json,hashlib,subprocess,shutil
candidate=json.loads(r'''{"version":"0.4.117","source_commit":"c18b53ac8c0c1a60f4aad0e1d23edff42211bcf7","run_id":"51660153868","attempt":"1","name":"celikom-extension-0.4.117.zip","size":2526342,"sha256":"4ef60711d1ad14394778ab6224ef3d5f3dcb8a2de59a4aa23c5b5d0f8d5b4a15"}''')
consumer=Path('/usr/local/lib/celikom-extension-release/consumer.py')
s=consumer.lstat();assert stat.S_ISREG(s.st_mode) and s.st_uid==0 and not s.st_mode&0o022
trusted=runpy.run_path(str(consumer));assert len(trusted['verify_spool'](candidate))==candidate['size']
print('SUPPORT117_INDEPENDENT_SPOOL_PASS',candidate['sha256'],candidate['size'])
mirror='/home/celikom-mirror/github-mirror.git'
r=subprocess.run(['systemctl','start','celikom-mirror-sync.service'],capture_output=True)
if r.returncode:print('SUPPORT117_MIRROR_NONZERO_HISTORY_MUST_STILL_VERIFY')
git=['git','-c','safe.directory='+mirror,'--git-dir='+mirror]
source=candidate['source_commit'];base='3d12c163be1ae6676fa005a91dc233184043c155'
subprocess.run(git+['merge-base','--is-ancestor',source,'refs/heads/main'],check=True,capture_output=True)
root=Path('/srv/celikom/app/staging-20261122')
expected={'src/Application.php':'d0b1dae0dfe8707d7b697181a4f9aafbfa576cd24ae2e944d4667500743c8ba8','src/Admin/AdminPanel.php':'2c38ccf380776a6d07446fb8dc578ac0b2e76bef8c1c2be38b85d8e4e94e6a2f','src/Support/SupportService.php':'2348dff3f47a562aff2205a807551b406ed32a0a33e55cb30b033952bee4ed84','src/Support/SupportAdminView.php':'69e503ab820bdab751ab401a224eca0ca32eae63b81c6363587359610c05415e','src/Support/SongReport.php':'18d80fd97f5485eb9f0a434a9814e644d4a10fd9671210f9f052ecfbe8d40c17','src/Support/SupportClient.php':None}
plan=Path('/root/celikom-support117-c18b53ac')
assert not plan.exists(),'plan_already_exists'
plan.mkdir(mode=0o700);(plan/'work').mkdir();(plan/'backup').mkdir()
manifest={'source':source,'base':base,'root':str(root),'files':{}}
for name,digest in expected.items():
 p=root/name
 if digest is None:assert not p.exists() and not p.is_symlink()
 else:
  st=p.lstat();assert stat.S_ISREG(st.st_mode) and not p.is_symlink()
  assert hashlib.sha256(p.read_bytes()).hexdigest()==digest,('live_changed',name)
  for part in ['work/server','backup']:
   dest=plan/part/name;dest.parent.mkdir(parents=True,exist_ok=True);shutil.copy2(p,dest)
  assert hashlib.sha256((plan/'backup'/name).read_bytes()).hexdigest()==digest
 manifest['files'][name]={'old':digest}
paths=['server/'+name for name in expected]
patch=subprocess.check_output(git+['diff','--no-ext-diff','--unified=5',base,source,'--',*paths])
(plan/'patch.diff').write_bytes(patch)
subprocess.run(['git','apply','--check',str(plan/'patch.diff')],cwd=plan/'work',check=True,capture_output=True)
subprocess.run(['git','apply',str(plan/'patch.diff')],cwd=plan/'work',check=True,capture_output=True)
for name in expected:
 p=plan/'work/server'/name;subprocess.run(['php','-l',str(p)],check=True,capture_output=True)
 manifest['files'][name]['new']=hashlib.sha256(p.read_bytes()).hexdigest()
units=[]
for unit in ['php8.3-fpm','php8.2-fpm','php8.4-fpm']:
 if subprocess.run(['systemctl','is-active','--quiet',unit]).returncode==0:units.append(unit)
assert len(units)==1,units
manifest['fpm']=units[0]
(plan/'manifest.json').write_text(json.dumps(manifest,sort_keys=True))
print('SUPPORT117_PLAN_READY',str(plan),json.dumps(manifest['files'],sort_keys=True),manifest['fpm'])
print('SUPPORT117_NO_RUNTIME_DATABASE_OR_ENV_CHANGE')
PY
