<?php
declare(strict_types=1);
namespace Celikom\Support;

/** Private, bounded diagnostic context. No field grants permissions or executes code. */
final class WindowsSupportDiagnostics
{
 private static function version(mixed $v,bool $vendor=false):string {
  if(!is_string($v))return 'unknown';
  if(preg_match('/^(?:unknown|\d{1,4}(?:\.\d{1,4}){1,3}(?:\.r[0-9]{1,12})?)$/D',$v))return $v;
  return $vendor&&preg_match('/^5\.\d{1,4}\.\d{1,3}\.[a-f0-9]{20,64}$/D',$v)?$v:'unknown';
 }
 private static function code(mixed $v):string {
  return is_string($v)&&preg_match('/^[A-Z][A-Z0-9_]{2,79}$/D',$v)?$v:'';
 }
 private static function events(mixed $rows,int $limit,int $age):array {
  $out=[];
  foreach(array_slice(is_array($rows)?$rows:[],-$limit) as $row){
   if(!is_array($row))continue;
   $code=$row['code']??null;$seconds=$row['ageSeconds']??null;
   if(!is_string($code)||!preg_match('/^[A-Z][A-Z0-9_]{2,47}$/D',$code)||!str_contains($code,'_')||
      !is_int($seconds)||$seconds<0||$seconds>$age)continue;
   $event=['code'=>$code,'ageSeconds'=>$seconds];
   foreach(['trackId','resourceId'] as $field){
    $v=$row[$field]??null;
    if(is_string($v)&&preg_match('/^[1-9][0-9]{0,17}$/D',$v))$event[$field]=$v;
   }
   $out[]=$event;
  }
  return $out;
 }
 public static function normalize(mixed $input):array {
  if(!is_array($input)||($input['platform']??null)!=='windows')throw new \InvalidArgumentException('invalid_request');
  $out=['platform'=>'windows'];
  $extended=($input['schemaVersion']??null)===2;if($extended)$out['schemaVersion']=2;
  foreach(['appVersion','nativeModuleVersion','yandexVersion'] as $k)$out[$k]=self::version($input[$k]??null,$extended&&$k==='yandexVersion');
  $integration=$input['integration']??'UNKNOWN';
  $out['integration']=is_string($integration)&&preg_match('/^[A-Z][A-Z0-9_]{2,47}$/D',$integration)?$integration:'UNKNOWN';
  foreach(['bridgeStarted','enabled'] as $k)$out[$k]=is_bool($input[$k]??null)?$input[$k]:false;
  if($extended&&is_string($input['capturedAtUtc']??null)&&preg_match('/^\d{4}-\d{2}-\d{2}T\d{2}:\d{2}:\d{2}\.\d{3}Z$/D',$input['capturedAtUtc'])){
   $stamp=$input['capturedAtUtc'];
   $date=\DateTimeImmutable::createFromFormat('!Y-m-d\\TH:i:s.v\\Z',$stamp,new \DateTimeZone('UTC'));
   if($date!==false&&$date->format('Y-m-d\\TH:i:s.v\\Z')===$stamp)$out['capturedAtUtc']=$stamp;
  }
  if($extended)foreach(['nativeDecoderPropertiesObserved','nativeDecoderUrlPropertyObserved'] as $k)
   if(is_bool($input[$k]??null))$out[$k]=$input[$k];
  $out['nativeMatchesApplication']=is_bool($input['nativeMatchesApplication']??null)?$input['nativeMatchesApplication']:null;
  $id=$input['lastTrackId']??null;
  $out['lastTrackId']=is_string($id)&&preg_match('/^[1-9][0-9]{0,17}$/D',$id)?$id:null;
  $out['scopeSeconds']=900;
  $out['events']=self::events($input['events']??null,64,900);
  if($extended&&isset($input['history']))$out['history']=self::events($input['history'],12,604800);
  if($extended&&is_array($input['updates']??null)){
   $safe=[];
   foreach(['celikom','yandex'] as $kind){
    $d=$input['updates'][$kind]??null;if(!is_array($d))continue;
    $states=$kind==='celikom'?['Idle','Checking','Downloading','PreparingRecovery','Latest','Ready','Failed','InstallBlocked','InstallWaitingForBridgeIdle','InstallUnavailable','Installing']:['discovered','downloading','checking','publishing','ready','failed'];
    $v=['state'=>in_array($d['state']??null,$states,true)?$d['state']:'unknown',
        'targetVersion'=>self::version($d['targetVersion']??null,$kind==='yandex'),
        'deliveryStage'=>in_array($d['deliveryStage']??null,['pending','preparing','downloading','waiting','installing','verifying','success','failed','blocked'],true)?$d['deliveryStage']:'unknown',
        'lastError'=>self::code($d['lastError']??null)];
    if($kind==='celikom')foreach(['downloadedBytes','totalBytes'] as $k){
     $n=$d[$k]??null;$v[$k]=is_int($n)&&$n>=0&&$n<=125000000?$n:null;
    }
    else {
     $v['reasonCode']=self::code($d['reasonCode']??null);
     $v['fetchFailed']=is_bool($d['fetchFailed']??null)?$d['fetchFailed']:null;
     $n=$d['statusAgeSeconds']??null;$v['statusAgeSeconds']=is_int($n)&&$n>=0&&$n<=604800?$n:null;
    }
    $safe[$kind]=$v;
   }
   $out['updates']=$safe;
  }
  return $out;
 }
}
