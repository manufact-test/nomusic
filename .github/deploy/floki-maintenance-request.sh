#!/bin/bash
set -Eeuo pipefail
umask 077
python3 - <<'PY'
from pathlib import Path
import subprocess,hashlib,stat,os,json,tempfile,secrets,time,gzip,shutil,urllib.request,urllib.error,datetime,runpy
SOURCE="2c684f97a5e0353e31d16ddae735ee7afcf69553"
CANDIDATE=json.loads(r'''{"version":"0.4.110","source_commit":"2c684f97a5e0353e31d16ddae735ee7afcf69553","run_id":"50610264169","attempt":"2","name":"celikom-extension-0.4.110.zip","size":2519059,"sha256":"aa2de3e42273cc0171c3dd4f36d16d8f0d2b19dbee4cab7c171b4e61709494a9"}''')
EXPECTED=json.loads(r'''{"src/Referral/ReferralBonusService.php":{"old":null,"new":"5765db9cd942e77f74d5ee643e7f0a78e7468c78f4264e1139a8456f68c36df3"},"src/Referral/ReferralBonusPolicyService.php":{"old":null,"new":"8574602509ff0d19f47d4fa2e291f02cbc4e2847f6bd4f936a6b791f2c6391c7"},"src/Reward/RewardService.php":{"old":"4bf074551d298ad86d0cb2006886e91c8a9f905cf083f38716d0b93274c33dc4","new":"a19b5b00644e469e456b4fbf5e402939c2611fa17f1b5f72031688347c73b6f5"},"src/Reward/AutomaticRewardService.php":{"old":"5064c0c0c417e8d57945fbadd3e595ab0b48a1a8cbd7c009391960eb460c7953","new":"fe276785029480b09b02659f7b056af01aa96bba93cb5f51a0198a588b97a18e"},"src/Reward/RewardAdminView.php":{"old":"048aeaf0ee099970dcdd3db77e0052f56fed24de9e351c787bc4c24c33051c73","new":"9bf0fbc5233c046996479dea4c051a2aef88b9def2465cc23366c679b3cd2a9a"},"src/Admin/AdminPanel.php":{"old":"93a386c40862dea4cc8e558e553d497b53a45f7cb02ff0cfc6eb7c975053ad19","new":"2c38ccf380776a6d07446fb8dc578ac0b2e76bef8c1c2be38b85d8e4e94e6a2f"},"migrations/023_referral_bonus_policy.sql":{"old":null,"new":"c655fe44ab6608b5e4afcfcd64f3cfd465afe60cf6c8158fca626f97fe0dfac6"}}''')
APP=Path('/srv/celikom/app/staging-20261122')
MIRROR='/home/celikom-mirror/github-mirror.git'
KEY=Path('/srv/celikom/migration/secrets/celikom-offsite-20261122.key')
CTR='celikom-mdb-check-20261122'
DB='celikom_cutover_20261124'
def run(args,**kw):return subprocess.run(args,check=True,**kw)
def digest(p):return hashlib.sha256(p.read_bytes()).hexdigest()
def regular(p):return p.is_file() and not p.is_symlink()
def api(path):
 req=urllib.request.Request('https://api.celikom.com'+path,headers={'Cache-Control':'no-cache','User-Agent':'CELIKOM-bonus110-deploy'})
 with urllib.request.urlopen(req,timeout=30) as r:return json.load(r)
def status(path):
 try:
  with urllib.request.urlopen('https://api.celikom.com'+path,timeout=30) as r:return r.status
 except urllib.error.HTTPError as e:return e.code
assert shutil.disk_usage('/srv/celikom/migration').free>2000000000
assert os.geteuid()==0 and regular(KEY)
st=KEY.lstat();assert st.st_uid==0 and stat.S_IMODE(st.st_mode) in (0o400,0o600)
sync=subprocess.run(['systemctl','start','celikom-mirror-sync.service'],capture_output=True)
if sync.returncode:print('BONUS110_MIRROR_NONZERO_REQUIRED_MAIN_HISTORY_MUST_STILL_VERIFY',flush=True)
GIT=['/usr/bin/git','-c','safe.directory='+MIRROR,'--git-dir='+MIRROR]
run(GIT+['merge-base','--is-ancestor',"d5cbaa65cf35e594ca88e235275845913804014b",'refs/heads/main'],stdout=subprocess.DEVNULL)
run(GIT+['merge-base','--is-ancestor',SOURCE,'refs/heads/main'],stdout=subprocess.DEVNULL)
consumer=Path('/usr/local/lib/celikom-extension-release/consumer.py')
st=consumer.lstat();assert stat.S_ISREG(st.st_mode) and st.st_uid==0 and not st.st_mode&0o022
trusted=runpy.run_path(str(consumer));data=trusted['verify_spool'](CANDIDATE);assert len(data)==CANDIDATE['size']
print('BONUS110_INDEPENDENT_SPOOL_VERIFIED',CANDIDATE['sha256'],flush=True)
for rel,meta in EXPECTED.items():
 p=APP/rel
 assert (not p.exists() and not p.is_symlink()) if meta['old'] is None else regular(p) and digest(p)==meta['old'], 'live_baseline_changed:'+rel
before=api('/api/v1/config?bonus110='+secrets.token_hex(8))
assert before['features']['rewards'] is True
root=Path(tempfile.mkdtemp(prefix='bonus110-20261220-',dir='/srv/celikom/migration/backups'));os.chmod(root,0o700)
work=root/'private-work';work.mkdir(mode=0o700)
log=(root/'operation.log').open('wb');os.chmod(root/'operation.log',0o600)
scratch='celikom-bonus110-restore-'+secrets.token_hex(6)
made=False;installed=[];env_changed=False;complete=False
oldenv=APP/'.env';assert regular(oldenv)
shutil.copy2(oldenv,root/'api.env.before');os.chmod(root/'api.env.before',0o600)
def atomic(p,data,mode,uid,gid):
 fd,tmp=tempfile.mkstemp(prefix='.bonus110-',dir=p.parent)
 try:
  with os.fdopen(fd,'wb') as f:f.write(data);f.flush();os.fsync(f.fileno())
  os.chmod(tmp,mode);os.chown(tmp,uid,gid);os.replace(tmp,p)
 finally:
  if os.path.exists(tmp):os.unlink(tmp)
try:
 stage=work/'stage';stage.mkdir(mode=0o700)
 for rel,meta in EXPECTED.items():
  target=stage/rel;target.parent.mkdir(parents=True,exist_ok=True)
  b=run(GIT+['show',SOURCE+':server/'+rel],stdout=subprocess.PIPE,stderr=log).stdout
  assert hashlib.sha256(b).hexdigest()==meta['new'],'source_hash:'+rel
  target.write_bytes(b)
  if target.suffix=='.php':run(['php','-l',str(target)],stdout=log,stderr=log)
 # Encrypted API snapshot only; no media/client/auth changes.
 dumpcode='''if [ -n "$MARIADB_ROOT_PASSWORD_FILE" ]; then MYSQL_PWD=$(cat "$MARIADB_ROOT_PASSWORD_FILE"); elif [ -n "$MYSQL_ROOT_PASSWORD_FILE" ]; then MYSQL_PWD=$(cat "$MYSQL_ROOT_PASSWORD_FILE"); elif [ -n "$MARIADB_ROOT_PASSWORD" ]; then MYSQL_PWD=$MARIADB_ROOT_PASSWORD; else exit 2; fi; export MYSQL_PWD; exec mariadb-dump -uroot --single-transaction --quick --triggers --routines --events --max-allowed-packet=64M "$@"'''
 gz=work/'api.sql.gz'
 with gz.open('wb') as out:
  dump=subprocess.Popen(['docker','exec','-i',CTR,'sh','-c',dumpcode,'sh',DB],stdout=subprocess.PIPE,stderr=log)
  compress=subprocess.Popen(['gzip','-n','-6'],stdin=dump.stdout,stdout=out,stderr=log);dump.stdout.close()
  assert compress.wait()==0 and dump.wait()==0,'snapshot_failed'
 os.chmod(gz,0o600);run(['gzip','-t',str(gz)],stderr=log)
 encrypted=root/'api.sql.gz.gpg'
 run(['gpg','--batch','--yes','--no-tty','--pinentry-mode','loopback','--passphrase-file',str(KEY),'--symmetric','--cipher-algo','AES256','--compress-algo','none','--output',str(encrypted),str(gz)],stdout=log,stderr=log)
 os.chmod(encrypted,0o600)
 decrypt=['gpg','--batch','--no-tty','--pinentry-mode','loopback','--passphrase-file',str(KEY),'--decrypt',str(encrypted)]
 proc=subprocess.Popen(decrypt,stdout=subprocess.PIPE,stderr=log);h=hashlib.sha256()
 while True:
  chunk=proc.stdout.read(1024*1024)
  if not chunk:break
  h.update(chunk)
 assert proc.wait()==0 and h.hexdigest()==digest(gz),'encrypted_roundtrip_failed'
 with gzip.open(gz,'rt',errors='strict') as f:table_count=sum(1 for line in f if line.startswith('CREATE TABLE '))
 assert table_count>=20,'unexpected_schema_count'
 image=run(['docker','inspect','--format','{{.Image}}',CTR],stdout=subprocess.PIPE,stderr=log).stdout.decode().strip()
 pw=work/'scratch-root-password';pw.write_text(secrets.token_urlsafe(40));os.chmod(pw,0o444)
 datadir=work/'scratch-data';datadir.mkdir(mode=0o700)
 run(['docker','run','--detach','--name',scratch,'--network','none','--cpus','1','--memory','512m','--pids-limit','160','--mount','type=bind,src='+str(pw)+',dst=/run/secrets/root-password,readonly','--mount','type=bind,src='+str(datadir)+',dst=/var/lib/mysql','-e','MARIADB_ROOT_PASSWORD_FILE=/run/secrets/root-password','-e','MARIADB_DATABASE=celikom_bonus110_restore',image],stdout=log,stderr=log);made=True
 sqlcode='MYSQL_PWD=$(cat /run/secrets/root-password); export MYSQL_PWD; exec mariadb -uroot "$@"'
 for i in range(120):
  probe=subprocess.run(['docker','exec',scratch,'sh','-c',sqlcode,'sh','-Nse','SELECT 1'],stdout=log,stderr=log)
  if probe.returncode==0:break
  time.sleep(1)
 else:raise RuntimeError('isolated_restore_startup_timeout')
 restore=subprocess.Popen(['docker','exec','-i',scratch,'sh','-c',sqlcode,'sh','celikom_bonus110_restore'],stdin=subprocess.PIPE,stdout=log,stderr=log)
 with gzip.open(gz,'rb') as f:shutil.copyfileobj(f,restore.stdin)
 restore.stdin.close();assert restore.wait()==0,'isolated_restore_import_failed'
 restored=run(['docker','exec',scratch,'sh','-c',sqlcode,'sh','-Nse',"SELECT COUNT(*) FROM information_schema.tables WHERE table_schema='celikom_bonus110_restore'"],stdout=subprocess.PIPE,stderr=log).stdout
 assert int(restored)==table_count,'isolated_restore_schema_mismatch'
 run(['docker','rm','-f',scratch],stdout=log,stderr=log);made=False
 print('BONUS110_ENCRYPTED_SNAPSHOT_AND_ISOLATED_RESTORE_PASS',table_count,flush=True)
 # Runtime remains CRUD-only. Execute the exact additive migration with the
 # existing private administrative DB socket, without granting runtime DDL.
 php='require "/srv/celikom/app/staging-20261122/bootstrap.php";$c=require "/srv/celikom/app/staging-20261122/config/app.php";$p=Celikom\\Database\\Connection::open($c);if($p->query("SELECT DATABASE()")->fetchColumn()!=="celikom_cutover_20261124")throw new RuntimeException("unexpected_database");$s=(new Celikom\\Reward\\RewardPolicyService($p))->read();if((int)$s["upload_discount_percent"]!==2||(int)$s["max_discount_percent"]!==20)throw new RuntimeException("song_policy_differs_from_owner_rule");'
 run(['runuser','-u','www-data','--','php','-r',php],stdout=log,stderr=log)
 migration='023_referral_bonus_policy.sql';mh=EXPECTED['migrations/'+migration]['new']
 sql=("SET @celikom_lock=GET_LOCK('celikom_schema_migration',10);\n"
      "SET @celikom_guard=IF(@celikom_lock=1,'DO 0','CELIKOM_MIGRATION_LOCK_REFUSED');\n"
      "PREPARE celikom_guard_stmt FROM @celikom_guard;EXECUTE celikom_guard_stmt;DEALLOCATE PREPARE celikom_guard_stmt;\n"
      "SET @celikom_old=(SELECT sha256 FROM schema_migrations WHERE version='"+migration+"');\n"
      "SET @celikom_guard=IF(@celikom_old IS NULL OR @celikom_old='"+mh+"','DO 0','CELIKOM_APPLIED_MIGRATION_CHANGED');\n"
      "PREPARE celikom_guard_stmt FROM @celikom_guard;EXECUTE celikom_guard_stmt;DEALLOCATE PREPARE celikom_guard_stmt;\n"
      +(stage/'migrations'/migration).read_text()+"\n"
      +"INSERT IGNORE INTO schema_migrations(version,sha256) VALUES('"+migration+"','"+mh+"');\n"
      +"DO RELEASE_LOCK('celikom_schema_migration');\n")
 admincode='''if [ -n "$MARIADB_ROOT_PASSWORD_FILE" ]; then MYSQL_PWD=$(cat "$MARIADB_ROOT_PASSWORD_FILE"); elif [ -n "$MYSQL_ROOT_PASSWORD_FILE" ]; then MYSQL_PWD=$(cat "$MYSQL_ROOT_PASSWORD_FILE"); elif [ -n "$MARIADB_ROOT_PASSWORD" ]; then MYSQL_PWD=$MARIADB_ROOT_PASSWORD; else exit 2; fi; export MYSQL_PWD; exec mariadb -uroot --batch "$@"'''
 run(['docker','exec','-i',CTR,'sh','-c',admincode,'sh',DB],input=sql.encode(),stdout=log,stderr=log)
 print('BONUS110_ADDITIVE_MIGRATION023_PASS',flush=True)
 for rel,meta in EXPECTED.items():
  p=APP/rel
  assert (not p.exists() and not p.is_symlink()) if meta['old'] is None else regular(p) and digest(p)==meta['old'], 'live_baseline_changed_before_install:'+rel
  if meta['old'] is not None:
   save=root/'before'/rel;save.parent.mkdir(parents=True,exist_ok=True);shutil.copy2(p,save);os.chmod(save,0o600)
   st=p.stat();attrs=(stat.S_IMODE(st.st_mode),st.st_uid,st.st_gid)
  else:
   st=p.parent.stat();attrs=(0o644,st.st_uid,st.st_gid)
  atomic(p,(stage/rel).read_bytes(),*attrs);installed.append((rel,attrs))
 # Enable attribution only. Preserve every unrelated flag and secret.
 env=oldenv.read_bytes();lines=env.decode().splitlines();hits=[i for i,line in enumerate(lines) if line.strip().startswith('FEATURE_REFERRAL_ATTRIBUTION=')]
 assert len(hits)<=1,'duplicate_referral_flag'
 if hits:lines[hits[0]]='FEATURE_REFERRAL_ATTRIBUTION=1'
 else:lines.append('FEATURE_REFERRAL_ATTRIBUTION=1')
 st=oldenv.stat();atomic(oldenv,('\n'.join(lines)+'\n').encode(),stat.S_IMODE(st.st_mode),st.st_uid,st.st_gid);env_changed=True
 run(['systemctl','reload','php8.3-fpm'],stdout=log,stderr=log)
 after=api('/api/v1/config?bonus110='+secrets.token_hex(8))
 b=dict(before['features']);a=dict(after['features']);assert a.pop('referrals') is True;b.pop('referrals');assert a==b,'unrelated_feature_change'
 assert status('/api/v1/rewards')==401 and status('/api/v1/referrals')==401,'anonymous_account_data_exposure'
 receipt={'source_commit':SOURCE,'utc':datetime.datetime.now(datetime.timezone.utc).isoformat(),'backup_sha256':digest(encrypted),'restore_table_count':table_count,'files':{rel:meta['new'] for rel,meta in EXPECTED.items()},'referrals_enabled':True,'unrelated_flags_unchanged':True,'account_api_anonymous_status':401,'zip':CANDIDATE,'checkout_or_redemption_activated':False}
 (root/'receipt.json').write_text(json.dumps(receipt,indent=2)+'\n');os.chmod(root/'receipt.json',0o600)
 complete=True
 print('BONUS110_BACKEND_DEPLOY_PASS',SOURCE,flush=True)
except BaseException:
 if env_changed:
  st=oldenv.stat();atomic(oldenv,(root/'api.env.before').read_bytes(),stat.S_IMODE(st.st_mode),st.st_uid,st.st_gid)
 for rel,attrs in reversed(installed):
  p=APP/rel
  if EXPECTED[rel]['old'] is None:p.unlink(missing_ok=True)
  else:atomic(p,(root/'before'/rel).read_bytes(),*attrs)
 if installed or env_changed:subprocess.run(['systemctl','reload','php8.3-fpm'],stdout=log,stderr=log)
 print('BONUS110_DEPLOY_FAILED_FILES_AND_FLAGS_ROLLED_BACK_ADDITIVE_SCHEMA_RETAINED',flush=True)
 raise RuntimeError('bonus110_deploy_failed_private_log_retained') from None
finally:
 if made:subprocess.run(['docker','rm','-f',scratch],stdout=log,stderr=log)
 log.close();shutil.rmtree(work)

PY
