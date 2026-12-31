<?php
declare(strict_types=1);
require __DIR__.'/../src/Support/AndroidSupportDiagnostics.php';
require __DIR__.'/../src/Support/SongReport.php';
use Celikom\Support\AndroidSupportDiagnostics as Android;
use Celikom\Support\SongReport;
function check(bool $condition,string $why):void {if(!$condition)throw new RuntimeException($why);}
$original=['schemaVersion'=>1,'scope'=>'song','sdk'=>34,'enabled'=>false,'signedIn'=>true,
 'requestedMode'=>'stop','playback'=>'playing','catalogue'=>'approved','publisherIdentity'=>true,
 'token'=>'SECRET','rawLogs'=>'SECRET','status'=>[['stage'=>'HTTP','result'=>'FAILED','reason'=>'HTTP_404','ageMs'=>50,'durationMs'=>40,'url'=>'SECRET']],
 'modes'=>[['stage'=>'STOP_TAP','mode'=>'STOP','enabled'=>false,'reason'=>'EXPLICIT','ageMs'=>15,'pid'=>42]],
 'source'=>['scope'=>'joined_positive_read','openMode'=>'STOP','readMode'=>'STOP','kind'=>'UNKNOWN',
  'route'=>'FILE','keyKind'=>'P','keyDecision'=>'STOP_UNCHANGED','fingerprint'=>'SECRET']];
$safe=Android::normalize($original,'song');
check($safe['source']['route']==='FILE'&&$safe['status'][0]['reason']==='HTTP_404','route and reason preserved');
check(!str_contains(json_encode($safe),'SECRET')&&!isset($safe['modes'][0]['pid']),'raw data stripped');
check(Android::normalize($safe,'song')===$safe,'normalization idempotent');
check(Android::normalize($original,'general')===null,'wrong scope ignored');
$general=$original;$general['scope']='general';$general=Android::normalize($general,'general');
foreach(['playback','source','status','catalogue'] as $field)check(!isset($general[$field]),'no song evidence in general');
$bad=$original;$bad['status']=array_fill(0,40,['stage'=>'HTTP','result'=>'FAILED','ageMs'=>1,'reason'=>'SECRET']);
$bad['modes']=array_fill(0,20,$original['modes'][0]);
$bad['source']['route']='https://example.invalid/SECRET';
$safe=Android::normalize($bad,'song');
check(count($safe['status'])===16&&count($safe['modes'])===6&&!isset($safe['source']),'bounds and route validation');
check(!str_contains(json_encode($safe),'SECRET'),'strict code whitelist');
$report=SongReport::normalize(['category'=>'wrong_version','track'=>['id'=>'1'],'version'=>'100.75','diagnostics'=>['android'=>$original]]);
check($report['diagnostics']['android']['source']['keyKind']==='P','nested report preserved');
$report=SongReport::general(['version'=>'100.75','diagnostics'=>['android'=>$general]]);
check($report['diagnostics']['android']['scope']==='general','general envelope preserved');
if(isset($argv[1])){
 $payload=json_decode(file_get_contents($argv[1]),true,16,JSON_THROW_ON_ERROR);
 $saved=SongReport::normalize($payload['report']);
 check($saved['diagnostics']['android']['source']['route']==='FILE','real JVM payload passes server');
 check($saved['diagnostics']['android']['status'][0]['reason']==='HTTP_404','real JVM diagnostic codes retained');
 check($saved['version']===$payload['client']['version'],'real version matches');
 $payload=json_decode(file_get_contents($argv[1].'.general'),true,16,JSON_THROW_ON_ERROR);
 $saved=SongReport::general($payload['support_diagnostics']);
 check($saved['diagnostics']['android']['scope']==='general'&&!isset($saved['diagnostics']['android']['status']),'real general message private context');
}
echo "A1_616_ANDROID_SUPPORT_SERVER_SCHEMA_PASS\n";
