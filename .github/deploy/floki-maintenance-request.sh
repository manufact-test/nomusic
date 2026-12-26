#!/bin/bash
set -Eeuo pipefail
umask 077
python3 - <<'PY'
from pathlib import Path
import stat,json,hashlib,subprocess,shutil
source='dcd261cc79066b064b5275b8943f967ced598677';base='62d263a853409ee9ebce8ed541571c8e85f6fa87'
mirror='/home/celikom-mirror/github-mirror.git'
r=subprocess.run(['systemctl','start','celikom-mirror-sync.service'],capture_output=True)
if r.returncode:print('SUPPORT118_MIRROR_NONZERO_HISTORY_MUST_STILL_VERIFY')
git=['git','-c','safe.directory='+mirror,'--git-dir='+mirror]
subprocess.run(git+['merge-base','--is-ancestor',source,'refs/heads/main'],check=True,capture_output=True)
root=Path('/srv/celikom/app/staging-20261122')
expected=json.loads(r'''{"src/Support/ExtensionSupportDiagnostics.php":null,"src/Support/SongReport.php":"0fe21dcd57254e114866a46135e2fc99fb4983f68be271428bfaf860eed4e189","src/Support/SupportService.php":"3af7341f9f973921c3041958f7ebc0022676678a3eeb68832c52bcbff652193c","src/Support/SupportAdminView.php":"7b3960ae8af50c0e04192a9123477db9edfd39bbfe0dec4e0b11a3192f994817","src/Admin/AdminPanel.php":"60f29082179be265555751df7fb6488f1698c9630383b1c4a335b19b38ca396e"}''')
plan=Path('/root/celikom-support118-dcd261cc')
assert not plan.exists(),'plan_already_exists'
for name,digest in expected.items():
 p=root/name
 if digest is None:assert not p.exists() and not p.is_symlink()
 else:
  s=p.lstat();assert stat.S_ISREG(s.st_mode) and not p.is_symlink()
  assert hashlib.sha256(p.read_bytes()).hexdigest()==digest,('live_changed',name)
plan.mkdir(mode=0o700);(plan/'work').mkdir();(plan/'backup').mkdir()
manifest={'source':source,'base':base,'root':str(root),'files':{}}
for name,digest in expected.items():
 p=root/name
 if digest is not None:
  for part in ['work/server','backup']:
   dest=plan/part/name;dest.parent.mkdir(parents=True,exist_ok=True);shutil.copy2(p,dest)
  assert hashlib.sha256((plan/'backup'/name).read_bytes()).hexdigest()==digest
 manifest['files'][name]={'old':digest}
patch=subprocess.check_output(git+['diff','--no-ext-diff','--unified=5',base,source,'--',*['server/'+n for n in expected]])
(plan/'patch.diff').write_bytes(patch)
subprocess.run(['git','apply','--check',str(plan/'patch.diff')],cwd=plan/'work',check=True,capture_output=True)
subprocess.run(['git','apply',str(plan/'patch.diff')],cwd=plan/'work',check=True,capture_output=True)
for name in expected:
 p=plan/'work/server'/name;subprocess.run(['php','-l',str(p)],check=True,capture_output=True)
 manifest['files'][name]['new']=hashlib.sha256(p.read_bytes()).hexdigest()
units=[u for u in ['php8.3-fpm','php8.2-fpm','php8.4-fpm'] if subprocess.run(['systemctl','is-active','--quiet',u]).returncode==0]
assert len(units)==1,units
manifest['fpm']=units[0]
(plan/'manifest.json').write_text(json.dumps(manifest,sort_keys=True))
print('SUPPORT118_PLAN_READY',str(plan),json.dumps(manifest['files'],sort_keys=True),manifest['fpm'])
print('SUPPORT118_NO_RUNTIME_DATABASE_OR_ENV_CHANGE')
PY
