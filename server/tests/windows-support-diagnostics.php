<?php
declare(strict_types=1);
require_once __DIR__.'/../src/Support/WindowsSupportDiagnostics.php';
use Celikom\Support\WindowsSupportDiagnostics as D;
$version='5.133.2.858726efdc041e764f22fd8895e6e5b1e40b0e1b';
$input=['platform'=>'windows','schemaVersion'=>2,'appVersion'=>'0.24.99','yandexVersion'=>$version,
 'nativeDecoderPropertiesObserved'=>true,'nativeDecoderUrlPropertyObserved'=>false,
 'events'=>[['code'=>'PLAYER_NET_HTTP_FORBIDDEN','ageSeconds'=>8,'resourceId'=>'123','token'=>'SECRET']],
 'history'=>[['code'=>'LOGIN_TIMEOUT','ageSeconds'=>172800,'trackId'=>'123'],['code'=>'LOGIN_TIMEOUT','ageSeconds'=>604801]],
 'updates'=>['celikom'=>['state'=>'Failed','targetVersion'=>'0.24.99','downloadedBytes'=>1024,'totalBytes'=>10000,'lastError'=>'DOWNLOAD_FAILED','command'=>'SECRET'],
 'yandex'=>['state'=>'failed','targetVersion'=>$version,'reasonCode'=>'RUNTIME_CONTRACT_CHANGED','statusAgeSeconds'=>120,'fetchFailed'=>false]],
 'password'=>'SECRET','rawLogs'=>'SECRET'];
$input['capturedAtUtc']='2026-12-26T10:00:00.123Z';
$out=D::normalize($input);
$check=static function(bool $v):void{if(!$v)throw new RuntimeException('W228_WINDOWS_SUPPORT_NORMALIZATION_FAILED');};
$check($out['capturedAtUtc']==='2026-12-26T10:00:00.123Z');
$check($out['yandexVersion']===$version&&$out['nativeDecoderPropertiesObserved']===true&&$out['nativeDecoderUrlPropertyObserved']===false);
$check(count($out['history'])===1&&$out['history'][0]['ageSeconds']===172800);
$check($out['updates']['celikom']['lastError']==='DOWNLOAD_FAILED'&&$out['updates']['yandex']['reasonCode']==='RUNTIME_CONTRACT_CHANGED');
$check(!str_contains(json_encode($out),'SECRET'));
$bad=$input;$bad['yandexVersion']='https://example.invalid/?token=SECRET';$bad['updates']['celikom']['state']='<script>SECRET</script>';
$bad['updates']['celikom']['lastError']='https://example.invalid/SECRET';$bad['updates']['celikom']['downloadedBytes']=PHP_INT_MAX;
$bad['history'][]=['code'=>'<script>SECRET</script>','ageSeconds'=>1];
$bad['capturedAtUtc']="bad\0date";
$clean=D::normalize($bad);$check(!isset($clean['capturedAtUtc']));$check($clean['yandexVersion']==='unknown'&&$clean['updates']['celikom']['state']==='unknown'&&$clean['updates']['celikom']['downloadedBytes']===null&&!str_contains(json_encode($clean),'SECRET'));
$large=$input;$large['events']=array_fill(0,200,$input['events'][0]);$large['history']=array_fill(0,100,$input['history'][0]);
$bounded=D::normalize($large);$check(count($bounded['events'])===64&&count($bounded['history'])===12);
$old=$input;unset($old['schemaVersion']);$legacy=D::normalize($old);
$check(!isset($legacy['history'],$legacy['updates'],$legacy['nativeDecoderPropertiesObserved'])&&$legacy['yandexVersion']==='unknown');
$old['yandexVersion']='5.132.0.r22696840';$check(D::normalize($old)['yandexVersion']==='5.132.0.r22696840');
echo "W228_WINDOWS_SUPPORT_SCHEMA_BOUNDS_PRIVACY_AND_LEGACY_PASS\n";
