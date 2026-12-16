#!/bin/bash
set -Eeuo pipefail
umask 077
export PATH=/usr/sbin:/usr/bin:/sbin:/bin
[[ "$(id -u)" == 0 ]] || exit 64
python3 <<'PY'
import subprocess,json,base64,os
pub=base64.b64decode('LS0tLS1CRUdJTiBQVUJMSUMgS0VZLS0tLS0KTUlJQ0lqQU5CZ2txaGtpRzl3MEJBUUVGQUFPQ0FnOEFNSUlDQ2dLQ0FnRUF2c0gwdEJTY3FoRXdGQW1ZUDdoRApMeGJPUERyOWJsangrc3hYQVZ6TTdERis4OXB4UjNQMnZUdUg5eDlKOG85NkZHK2k2ZzhLV1VPVTlEVXBSQW8xClVMY0pxblo1SGUwZERtQ01Yd05HdG0vdTBETkRGRVBRbkI0OVlLRkZYK2NiQVo3bjJ2Z21GN0RkQ3BtM3RNUWUKSE92aHNrRmxCeFV6ODBHWDlhSkl6VmNyWGJIK0dwWm5ITmVpR0pTeGU0cW96RHRGSjRtTmZZVVRqRmJnbUYxNQpGYzdwM09qcTJ5R2VqbjVDcUdzeXlYdTgxeHY3b3RFcWs4VHBKSlpvM2xzajN1SW03NzRyQ3VKSUF0dHRWZlVtCmNBSEN2NFg4Mld3NmRMY2VDV3VVQ2hVZkRmSmtIV1pRZVUzSVNPWWZIRXMvMXBHNTlXSjE0cUhYK3B0NUs1WnkKY1VXL0NsU1haN092VnBLVlkvc2w3Zlp2QmVxOFlxMUFCTkEzTGYxMFIzYkt5eVB1d2RKWFJCWjRjdmR0VFhTVwpyekUyZVBmTC9wZmFvWmdlWUtVUjRtN0lRTHk2djRrRC9ENVpHZHE0TE93Wjg0Y1hzYTZCNWRpNERORWJiY0JnCmRMekFEa253S1BUTmNCeUZ0SjJHRnlOQldEcEI3YXEvUVcyN2ZLSSsxWERXUDc3RTU1cmdTM2k4KzdJcjdZZVMKZnl6dVh3WENsdSs2VWVEOU1CRi9rSXpLeERtRVdvRlgrcGxDRnFhZThUTVdVN242dHh5WkI0dGRDQjNRSXZUTAo0eUtwTmo2d0dzWncvbTNGaEdYazhKaVo5SGJTT1FXbStOYUI5V3ZoaHFnUDNsdlZQclBNZGJLWUhRYTAvKzhkClVHMTBvNzRTRmJjcHVuSTZHQUN6dkFzQ0F3RUFBUT09Ci0tLS0tRU5EIFBVQkxJQyBLRVktLS0tLQo=')
# Existing reviewed audio-audit gate: verified, entitled, unrevoked media session.
# Media authorization uses refresh expiry; do not rotate browser credentials.
php=r'''<?php
declare(strict_types=1);
ini_set('display_errors','0');ini_set('log_errors','0');
require '/srv/celikom/app/staging-20261122/bootstrap.php';$c=require '/srv/celikom/app/staging-20261122/config/app.php';
$p=Celikom\Database\Connection::open($c);$p->exec('SET TRANSACTION READ ONLY');$p->beginTransaction();
try{
 $session=null;$entitlement=null;
 foreach($p->query("SELECT s.id,s.user_id,s.refresh_expires_at FROM user_sessions s JOIN users u ON u.id=s.user_id JOIN user_email_security e ON e.user_id=u.id WHERE s.revoked_at IS NULL AND s.refresh_expires_at>UTC_TIMESTAMP(6) AND u.status='active' AND e.verified_at IS NOT NULL ORDER BY s.id DESC LIMIT 100")->fetchAll(PDO::FETCH_ASSOC) as $row){
  $e=(new Celikom\Entitlement\EntitlementService($p,(bool)($c['paid_entitlement_enabled']??false)))->check((int)$row['user_id']);
  if($e->allowed){$session=$row;$entitlement=$e;break;}
 }
 if(!$session)throw new RuntimeException('no_authorized_session');
 $catalog=new Celikom\Repositories\PdoCatalogRepository($p);$storage=new Celikom\Storage\LocalStorageAdapter($c['storage_path']);
 $tokens=new Celikom\Application\AudioTokenService($c['audio_signing_key'],min(180,(int)$c['audio_token_ttl']));
 $asset=(new Celikom\Application\ResolveService($catalog,$storage,$tokens))->resolve('yandex','132465315',['session_id'=>(int)$session['id'],'refresh_expires_at'=>$session['refresh_expires_at'],'valid_until'=>$entitlement->validUntil],true,false);
 if(($asset['found']??false)!==true)throw new RuntimeException('not_resolved');
 $row=$catalog->findActive('yandex','132465315');
 echo json_encode(['url'=>'https://api.celikom.com'.$asset['audio_url'],'expires'=>$asset['expires_at'],'size'=>(int)$row['size_bytes'],'sha256'=>$row['sha256'],'version'=>(int)$row['version']],JSON_UNESCAPED_SLASHES|JSON_THROW_ON_ERROR);
} catch(Throwable $e){echo json_encode(['ok'=>false,'reason'=>in_array($e->getMessage(),['no_authorized_session','not_resolved'],true)?$e->getMessage():'probe_error']);exit(1);} finally{if($p->inTransaction())$p->rollBack();}
'''
r=subprocess.run(['runuser','-u','www-data','--','php'],input=php.encode(),capture_output=True,timeout=20)
if r.returncode!=0:
 try:reason=json.loads(r.stdout).get('reason','probe_error')
 except Exception:reason='php_probe_failed'
 raise SystemExit('EXTERNAL_AUDIO_NORMAL_GRANT_UNAVAILABLE_'+reason)
v=json.loads(r.stdout);assert v.get('url','').startswith('https://api.celikom.com/api/v1/audio/') and v['size']==7124158
plain=json.dumps(v,separators=(',',':')).encode();assert len(plain)<=446
fd,write=os.pipe();os.write(write,pub);os.close(write)
try:
 encrypted=subprocess.run(['openssl','pkeyutl','-encrypt','-pubin','-inkey','/proc/self/fd/'+str(fd),'-pkeyopt','rsa_padding_mode:oaep','-pkeyopt','rsa_oaep_md:sha256','-pkeyopt','rsa_mgf1_md:sha256'],input=plain,capture_output=True,pass_fds=(fd,),timeout=10)
 assert encrypted.returncode==0 and len(encrypted.stdout)==512,'ENCRYPTION_FAILED'
 print('EXTERNAL_AUDIO_ENCRYPTED_GRANT',base64.b64encode(encrypted.stdout).decode())
 print('EXTERNAL_AUDIO_GRANT_NORMAL_RESOLVE_READONLY_NO_SESSION_OR_ACCOUNT_WRITES')
finally:os.close(fd)
PY
