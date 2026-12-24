#!/bin/bash
set -Eeuo pipefail
umask 077
python3 - <<'PY'
from pathlib import Path
import stat,json,hashlib,subprocess,os,urllib.request,urllib.error,time
plan=Path('/root/celikom-support117-c18b53ac')
s=plan.lstat();assert stat.S_ISDIR(s.st_mode) and s.st_uid==0 and not s.st_mode&0o077
mf=plan/'manifest.json';s=mf.lstat();assert stat.S_ISREG(s.st_mode) and s.st_uid==0 and not s.st_mode&0o022
m=json.loads(mf.read_text());assert m['source']=='c18b53ac8c0c1a60f4aad0e1d23edff42211bcf7'
root=Path(m['root']);assert str(root)=='/srv/celikom/app/staging-20261122'
order=['src/Support/SupportClient.php','src/Support/SongReport.php','src/Support/SupportService.php','src/Support/SupportAdminView.php','src/Admin/AdminPanel.php','src/Application.php']
assert set(order)==set(m['files']) and m['fpm']=='php8.3-fpm'
def sha(p):return hashlib.sha256(p.read_bytes()).hexdigest()
for name in order:
 f=m['files'][name];p=root/name
 if f['old'] is None:assert not p.exists() and not p.is_symlink()
 else:
  assert p.is_file() and not p.is_symlink() and sha(p)==f['old'],('live_changed',name)
  assert sha(plan/'backup'/name)==f['old']
 stage=plan/'work/server'/name;s=stage.lstat()
 assert stat.S_ISREG(s.st_mode) and s.st_uid==0 and not s.st_mode&0o022 and sha(stage)==f['new']
 subprocess.run(['php','-l',str(stage)],check=True,capture_output=True)
untouched={str(p.relative_to(root)):sha(p) for p in [root/'bootstrap.php',root/'config/app.php',root/'.env']}
def get(path):
 try:
  with urllib.request.urlopen('https://api.celikom.com'+path,timeout=25) as r:return r.status,r.read()
 except urllib.error.HTTPError as e:return e.code,e.read()
status,raw=get('/api/v1/config');assert status==200
before=json.loads(raw);assert get('/api/v1/auth/me')[0]==401
def install(name,source,attributes):
 p=root/name;tmp=p.with_name(p.name+'.support117-tmp')
 assert not tmp.exists() and not tmp.is_symlink()
 fd=os.open(str(tmp),os.O_WRONLY|os.O_CREAT|os.O_EXCL,0o600)
 try:
  with os.fdopen(fd,'wb') as out:out.write(source.read_bytes());out.flush();os.fsync(out.fileno())
  os.chown(tmp,attributes.st_uid,attributes.st_gid);os.chmod(tmp,stat.S_IMODE(attributes.st_mode))
  os.replace(tmp,p)
 finally:
  if tmp.exists():tmp.unlink()
attrs={name:(root/name if (root/name).exists() else root/'src/Support/SupportService.php').stat() for name in order}
applied=[]
try:
 for name in order:
  install(name,plan/'work/server'/name,attrs[name]);applied.append(name)
 for name in order:
  assert sha(root/name)==m['files'][name]['new']
  subprocess.run(['php','-l',str(root/name)],check=True,capture_output=True)
 for name,digest in untouched.items():assert sha(root/name)==digest
 check=r"""require '/srv/celikom/app/staging-20261122/bootstrap.php';
foreach(['extension','windows','android'] as $p){$v=\Celikom\Support\SupportClient::normalize(['platform'=>$p,'version'=>$p==='android'?'100.24':'0.4.117']);if($v['platform']!==$p)exit(21);}
echo "SUPPORT117_RUNTIME_METADATA_PASS\n";
"""
 result=subprocess.run(['runuser','-u','www-data','--','php','-r',check],check=True,capture_output=True,text=True)
 assert 'SUPPORT117_RUNTIME_METADATA_PASS' in result.stdout
 subprocess.run(['systemctl','reload',m['fpm']],check=True,capture_output=True)
 assert subprocess.run(['systemctl','is-active','--quiet',m['fpm']]).returncode==0
 status,raw=get('/api/v1/config');assert status==200
 after=json.loads(raw)
 for key in ['api_version','minimum_extension_version','upload_enabled','max_upload_size','maintenance','features','resolve_cache_ttl_seconds','negative_cache_ttl_seconds']:
  assert before[key]==after[key],('config_changed',key)
 assert get('/api/v1/auth/me')[0]==401
 receipt={'source':m['source'],'files':m['files'],'untouched':untouched,'fpm':m['fpm'],'verified_at':int(time.time()),'database_changes':False}
 (plan/'deployed.json').write_text(json.dumps(receipt,sort_keys=True))
 print('SUPPORT117_RUNTIME_METADATA_PASS')
 print('SUPPORT117_HTTPS_CONFIG_AND_AUTH_PASS')
 print('SUPPORT117_BACKEND_DEPLOY_PASS',m['source'])
except BaseException:
 for name in reversed(applied):
  if m['files'][name]['old'] is None:(root/name).unlink()
  else:install(name,plan/'backup'/name,attrs[name])
 subprocess.run(['systemctl','reload',m['fpm']],capture_output=True)
 print('SUPPORT117_BACKEND_ROLLED_BACK')
 raise
PY
