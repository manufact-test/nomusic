#!/bin/bash
set -Eeuo pipefail
umask 077
# Owner-authorized narrow delivery audit. No sends, account/auth edits, or OTP reads.
runuser -u www-data -- php <<'PHP'
<?php
declare(strict_types=1);
$stage='bootstrap';$db=null;
try{
 require '/srv/celikom/app/staging-20261122/bootstrap.php';
 $config=require '/srv/celikom/app/staging-20261122/config/app.php';
 $stage='readonly_account_metadata';
 $db=Celikom\Database\Connection::open($config);
 $db->exec('SET TRANSACTION READ ONLY');$db->beginTransaction();
 $q=$db->prepare("SELECT u.email,u.created_at,u.status,e.verified_at,e.verification_sent_at,e.verification_expires_at,
   (e.verification_hash IS NOT NULL) AS verification_pending,
   EXISTS(SELECT 1 FROM referrals r WHERE r.invited_user_id=u.id) AS invitation_bound
   FROM users u LEFT JOIN user_email_security e ON e.user_id=u.id
   WHERE SHA2(LOWER(u.email),256)=? LIMIT 1");
 $q->execute(['ff012aa8626f10969e0ea3b00bcd57b750ac99974b3f3301b50b5e9423360d5e']);$row=$q->fetch(PDO::FETCH_ASSOC);$db->rollBack();
 if(!$row){echo "MAIL_CASE_ACCOUNT_NOT_FOUND\n";exit;}
 $recipient=$row['email'];unset($row['email']);
 $row['verification_pending']=(bool)$row['verification_pending'];$row['invitation_bound']=(bool)$row['invitation_bound'];
 echo 'MAIL_CASE_ACCOUNT_METADATA ',json_encode($row,JSON_THROW_ON_ERROR),"\n";
 $transport=$config['mail_transport']??'';
 echo 'MAIL_CASE_TRANSPORT ',in_array($transport,['brevo','smtp'],true)?$transport:'unknown',
   ' READY=',(new Celikom\Auth\EmailFlow($db,$config))->ready()?'1':'0',"\n";
 if($transport!=='brevo'){echo "MAIL_CASE_PROVIDER_AUDIT_REQUIRES_CONFIGURED_TRANSPORT\n";exit;}
 $stage='provider_readonly_events';
 $url='https://api.brevo.com/v3/smtp/statistics/events?'.http_build_query([
   'email'=>$recipient,'startDate'=>'2026-12-20','endDate'=>'2026-12-20','limit'=>100,'offset'=>0,'sort'=>'desc']);
 $curl=curl_init($url);if($curl===false)throw new RuntimeException('provider_init');
 $body='';
 try{
  curl_setopt_array($curl,[CURLOPT_HTTPHEADER=>['api-key: '.$config['mail_brevo_api_key'],'accept: application/json'],
   CURLOPT_CONNECTTIMEOUT=>5,CURLOPT_TIMEOUT=>20,CURLOPT_FOLLOWLOCATION=>false,
   CURLOPT_SSL_VERIFYPEER=>true,CURLOPT_SSL_VERIFYHOST=>2,CURLOPT_PROTOCOLS=>CURLPROTO_HTTPS,
   CURLOPT_PROXY=>'',CURLOPT_VERBOSE=>false,CURLOPT_WRITEFUNCTION=>static function($h,string $chunk)use(&$body):int{
    if(strlen($body)+strlen($chunk)>262144)return 0;$body.=$chunk;return strlen($chunk);}]);
  $ok=curl_exec($curl);$status=(int)curl_getinfo($curl,CURLINFO_RESPONSE_CODE);
 }finally{curl_close($curl);}
 echo 'MAIL_CASE_PROVIDER_HTTP ',$status,"\n";
 if($ok===false||$status!==200){echo "MAIL_CASE_PROVIDER_READ_NOT_CONFIRMED\n";exit;}
 $data=json_decode($body,true,16,JSON_THROW_ON_ERROR);$events=$data['events']??[];
 if(!is_array($events))throw new RuntimeException('provider_shape');
 echo 'MAIL_CASE_PROVIDER_EVENT_COUNT ',count($events),"\n";
 foreach(array_slice($events,0,40) as $event){
  if(!is_array($event)||strcasecmp((string)($event['email']??''),$recipient)!==0)continue;
  $reason=str_ireplace($recipient,'[recipient]',(string)($event['reason']??''));
  $reason=preg_replace('/[A-Z0-9._%+\-]+@[A-Z0-9.\-]+\.[A-Z]{2,}/i','[address]',$reason);
  $reason=preg_replace('/\b[0-9]{6}\b/','[redacted]',$reason);
  $reason=preg_replace('/[A-Za-z0-9_=\-]{45,}/','[redacted]',$reason);
  $name=(string)($event['event']??'unknown');
  if(!preg_match('/^[a-zA-Z _\-]{1,40}$/D',$name))$name='unknown';
  $date=(string)($event['date']??'');
  if(!preg_match('/^[0-9TZ:+. \-]{1,64}$/D',$date))$date='unavailable';
  echo 'MAIL_CASE_PROVIDER_EVENT ',json_encode(['event'=>$name,'date'=>$date,'reason'=>substr($reason,0,240),
   'message_group'=>substr(hash('sha256',(string)($event['messageId']??'')),0,12)],JSON_THROW_ON_ERROR),"\n";
 }

 $readProvider=static function(string $path)use($config):?array{
  $h=curl_init('https://api.brevo.com/v3/'.$path);if($h===false)return null;$response='';
  try{
   curl_setopt_array($h,[CURLOPT_HTTPHEADER=>['api-key: '.$config['mail_brevo_api_key'],'accept: application/json'],
    CURLOPT_CONNECTTIMEOUT=>5,CURLOPT_TIMEOUT=>15,CURLOPT_FOLLOWLOCATION=>false,
    CURLOPT_SSL_VERIFYPEER=>true,CURLOPT_SSL_VERIFYHOST=>2,CURLOPT_PROTOCOLS=>CURLPROTO_HTTPS,
    CURLOPT_PROXY=>'',CURLOPT_VERBOSE=>false,CURLOPT_WRITEFUNCTION=>static function($h,string $chunk)use(&$response):int{
     if(strlen($response)+strlen($chunk)>262144)return 0;$response.=$chunk;return strlen($chunk);}]);
   $ok=curl_exec($h);$status=(int)curl_getinfo($h,CURLINFO_RESPONSE_CODE);
   if($ok===false||$status!==200)return ['http'=>$status];
   return ['http'=>$status,'data'=>json_decode($response,true,16,JSON_THROW_ON_ERROR)];
  }finally{curl_close($h);}
 };
 $stage='readonly_sender_domain_status';
 $domain=strtolower(substr((string)$config['mail_from'],strrpos((string)$config['mail_from'],'@')+1));
 if($domain!=='celikom.com')throw new RuntimeException('unexpected_sender_domain');
 $d=$readProvider('senders/domains/'.rawurlencode($domain));
 $safe=['http'=>$d['http']??0];
 if(isset($d['data'])&&($d['data']['domain']??'')===$domain){
  $safe['verified']=$d['data']['verified']??null;$safe['authenticated']=$d['data']['authenticated']??null;
  foreach(($d['data']['dns_records']??[]) as $name=>$record)
   if(is_array($record)&&preg_match('/^[a-z_]{1,32}$/D',(string)$name))$safe['dns_status'][$name]=$record['status']??null;
 }
 echo 'MAIL_CASE_SENDER_DOMAIN_STATUS ',json_encode($safe,JSON_THROW_ON_ERROR),"\n";
 $s=$readProvider('senders?'.http_build_query(['domain'=>$domain]));
 $sender=['http'=>$s['http']??0,'configured_sender_found'=>false];
 foreach(($s['data']['senders']??[]) as $item)if(strcasecmp((string)($item['email']??''),(string)$config['mail_from'])===0){
  $sender['configured_sender_found']=true;$sender['active']=$item['active']??null;
 }
 echo 'MAIL_CASE_CONFIGURED_SENDER_STATUS ',json_encode($sender,JSON_THROW_ON_ERROR),"\n";
 $stage='readonly_daily_aggregate';
 $a=$readProvider('smtp/statistics/aggregatedReport?'.http_build_query(['startDate'=>'2026-12-20','endDate'=>'2026-12-20']));
 $stats=['http'=>$a['http']??0];
 foreach(['requests','delivered','hardBounces','softBounces','blocked','invalid','spamReports'] as $name)
  if(isset($a['data'][$name])&&is_numeric($a['data'][$name]))$stats[$name]=(int)$a['data'][$name];
 echo 'MAIL_CASE_DAILY_AGGREGATE ',json_encode($stats,JSON_THROW_ON_ERROR),"\n";

 echo "MAIL_CASE_READ_ONLY_AUDIT_COMPLETE_NO_SEND_OR_ACCOUNT_MUTATION\n";
}catch(Throwable $e){
 if($db instanceof PDO&&$db->inTransaction())$db->rollBack();
 fwrite(STDERR,'MAIL_CASE_READ_ONLY_FAILED stage='.$stage.' class='.get_class($e)."\n");exit(1);
}
PHP
