#!/bin/bash
set -Eeuo pipefail
umask 077
python3 - <<'PY'
from pathlib import Path
import stat,json,hashlib,subprocess,os,urllib.request,urllib.error,time,runpy
plan=Path('/root/celikom-support118-dcd261cc')
s=plan.lstat();assert stat.S_ISDIR(s.st_mode) and s.st_uid==0 and not s.st_mode&0o077
mf=plan/'manifest.json';s=mf.lstat();assert stat.S_ISREG(s.st_mode) and s.st_uid==0 and not s.st_mode&0o022
m=json.loads(mf.read_text());assert m['source']=='dcd261cc79066b064b5275b8943f967ced598677'
root=Path(m['root']);assert str(root)=='/srv/celikom/app/staging-20261122'
order=['src/Support/ExtensionSupportDiagnostics.php','src/Support/SupportService.php','src/Support/SongReport.php','src/Admin/AdminPanel.php','src/Support/SupportAdminView.php']
assert set(order)==set(m['files']) and m['fpm']=='php8.3-fpm'
consumer=Path('/usr/local/lib/celikom-extension-release/consumer.py')
s=consumer.lstat();assert stat.S_ISREG(s.st_mode) and s.st_uid==0 and not s.st_mode&0o022
trusted=runpy.run_path(str(consumer));spool=Path('/srv/celikom/ci-runner/runner/celikom-build-spool')
entry=json.loads(trusted['read_file'](spool/(m['source']+'-51937568759-1')/'receipt.json',16384,spool.stat().st_uid))
assert entry['schema']==1 and entry['state']=='private-unreleased-ci' and entry['sha']==m['source'] and entry['runId']=='51937568759' and entry['attempt']=='1'
assert len(entry['files'])==1 and entry['files'][0]['kind']=='extension'
f=entry['files'][0]
candidate={'version':'0.4.118','source_commit':m['source'],'run_id':'51937568759','attempt':'1','name':f['name'],'size':f['bytes'],'sha256':f['sha256']}
assert candidate['name']=='celikom-extension-0.4.118.zip' and isinstance(candidate['size'],int) and 1024<candidate['size']<67108864
assert len(trusted['verify_spool'](candidate))==candidate['size']
(plan/'candidate.json').write_text(json.dumps(candidate,sort_keys=True))
print('SUPPORT118_INDEPENDENT_SPOOL_PASS',json.dumps(candidate,sort_keys=True))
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
untouched={str(p.relative_to(root)):sha(p) for p in [root/'bootstrap.php',root/'config/app.php',root/'.env',root/'src/Application.php',root/'src/Support/WindowsSupportDiagnostics.php']}
class NoRedirect(urllib.request.HTTPRedirectHandler):
 def redirect_request(self,req,fp,code,msg,headers,newurl):return None
client=urllib.request.build_opener(NoRedirect())
def get(path):
 try:
  with client.open('https://api.celikom.com'+path,timeout=25) as r:return r.status,r.read()
 except urllib.error.HTTPError as e:return e.code,e.read()
status,raw=get('/api/v1/config');assert status==200
before=json.loads(raw);assert get('/api/v1/auth/me')[0]==401 and get('/api/v1/support')[0]==401
assert get('/admin/support/diagnostics?ticket=1')[0] in [303,401]
def install(name,source,attributes):
 p=root/name;tmp=p.with_name(p.name+'.support118-tmp')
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
$e=\Celikom\Support\ExtensionSupportDiagnostics::normalize(['schemaVersion'=>1,'capturedAtMs'=>1798286400000,'scope'=>'document-and-local','media'=>[['ageMs'=>1,'event'=>'call:pause','token'=>'SECRET']]]);
if(($e['media'][0]['event']??null)!=='call:pause'||str_contains(json_encode($e),'SECRET'))exit(21);
echo "SUPPORT118_RUNTIME_ALLOWLIST_PASS\n";
"""
 result=subprocess.run(['runuser','-u','www-data','--','php','-r',check],check=True,capture_output=True,text=True)
 assert 'SUPPORT118_RUNTIME_ALLOWLIST_PASS' in result.stdout
 subprocess.run(['systemctl','reload',m['fpm']],check=True,capture_output=True)
 assert subprocess.run(['systemctl','is-active','--quiet',m['fpm']]).returncode==0
 status,raw=get('/api/v1/config');assert status==200
 after=json.loads(raw)
 for key in ['api_version','minimum_extension_version','upload_enabled','max_upload_size','maintenance','features','resolve_cache_ttl_seconds','negative_cache_ttl_seconds']:
  assert before[key]==after[key],('config_changed',key)
 assert get('/api/v1/auth/me')[0]==401 and get('/api/v1/support')[0]==401
 assert get('/admin/support/diagnostics?ticket=1')[0] in [303,401]
 (plan/'deployed.json').write_text(json.dumps({'source':m['source'],'files':m['files'],'untouched':untouched,'fpm':m['fpm'],'verified_at':int(time.time()),'database_changes':False},sort_keys=True))
 print('SUPPORT118_RUNTIME_ALLOWLIST_PASS')
 print('SUPPORT118_HTTPS_CONFIG_AUTH_AND_PRIVATE_ADMIN_GUARD_PASS')
 print('SUPPORT118_BACKEND_DEPLOY_PASS',m['source'])
except BaseException:
 for name in reversed(applied):
  if m['files'][name]['old'] is None:(root/name).unlink()
  else:install(name,plan/'backup'/name,attrs[name])
 subprocess.run(['systemctl','reload',m['fpm']],capture_output=True)
 print('SUPPORT118_BACKEND_ROLLED_BACK')
 raise
PY
