<?php
declare(strict_types=1);
namespace Celikom\Support;

/** Private technical evidence. Every key/value is independently allowlisted server-side. */
final class ExtensionSupportDiagnostics
{
 private const PHASES=['IDLE','STOPPED','READY','OBSERVING','CONNECTING','ERROR','PREPARING','REPLACEMENT_ACTIVE','RESTORING'];
 private const EVENTS=['tab-lifecycle','sample','prepare','activated','buffer-starved','buffer-resume-wait','buffer-resume-ready','master-seek-wait','master-seek-ready','controller-start','controller-destroy','startup-error','worker-start','worker-pulse','worker-unreachable','bridge-timeout','controller-missing','settings-start','settings-stop','connection:document','connection:online','connection:offline','connection:change','connection:visible','connection:track','connection:retry','restore'];
 private const STREAMS=['idle','source-open','headers','body','retry-wait','buffering','streaming','complete','cached','timeout'];
 private const ACCESS=['refresh_started','refresh_ok','refresh_failed','read_retry','denied','unavailable','recovered','disabled'];
 private const ACCESS_REASONS=['access_rejected','session_rotated','invalid_session','account_disabled','email_unverified','access_denied','auth_network_error','auth_timeout','auth_route_blocked','auth_unavailable','server_denied','grant_expired','service_incident','verified_access'];
 private const UPLOADS=['connecting','waiting','transferring','server_wait','completed','duplicate','failed','cancelled'];
 private const REASONS=["state-changed", "manual-original", "controller-destroyed", "explicit-retry", "master-ended", "master-error", "replacement-ended", "bridge-timeout", "bridge-unhealthy", "bridge-request-timeout", "snapshot-stale", "master-clock-stalled", "master-seek-wait", "audio-token-expired", "remote-stream-network", "remote-stream-http", "remote-stream-timeout", "remote-stream-range", "remote-stream-format", "remote-stream-route-blocked", "remote-buffer-error", "remote-buffer-timeout", "replacement-buffer-timeout", "replacement-buffer-starved", "replacement-load-timeout", "replacement-media-error", "replacement-play-blocked", "mid-song-join-timeout", "complete-join-timeout", "api_network_error", "api_server_error", "api_unavailable", "api_access_denied", "api_forbidden", "api_access_missing", "access_reconnecting", "service_incident", "page_reconnecting", "guard-state-changed", "master-binding-changed", "worker-unreachable", "worker-check-timeout", "pagehide", "invalidated", "tab-loading", "tab-navigated", "tab-discarded", "tab-removed", "no-music-tab", "unsupported-page", "stale-page-controller", "controller-start-failed", "controller-start-timeout", "bridge-connect-timeout", "script-injection-failed", "invalid-bootstrap-manifest", "other"];
 private static function fields(array $input,array $schema):array {
  $out=[];
  foreach($schema as $k=>$type){
   $v=$input[$k]??null;
   if($type==='bool'&&is_bool($v))$out[$k]=$v;
   elseif($type==='id'&&is_string($v)&&preg_match('/^[1-9]\d{0,23}$/D',$v))$out[$k]=$v;
   elseif(is_array($type)&&$type[0]==='int'&&is_int($v)&&$v>=$type[1]&&$v<=$type[2])$out[$k]=$v;
   elseif(is_array($type)&&$type[0]!=='int'&&in_array($v,$type,true))$out[$k]=$v;
  }return $out;
 }
 private static function media(array $v):array {
  return self::fields($v,['timeMs'=>['int',0,86400000],'durationMs'=>['int',0,86400000],
   'paused'=>'bool','seeking'=>'bool','ended'=>'bool','muted'=>'bool',
   'readyState'=>['int',0,4],'networkState'=>['int',0,3],'errorCode'=>['int',0,4]]);
 }
 private static function stream(array $v):array {
  return self::fields($v,['phase'=>self::STREAMS,'receivedBytes'=>['int',0,67108864],
   'partialBytes'=>['int',0,67108864],'offset'=>['int',0,67108864],
   'attempts'=>['int',0,100],'httpStatus'=>['int',0,599],'bufferAheadMs'=>['int',0,86400000],
   'progressAgeMs'=>['int',0,604800000],'requestAgeMs'=>['int',0,604800000]]);
 }
 private static function rows(array $v,string $key,int $limit):array {
  return array_slice(is_array($v[$key]??null)?$v[$key]:[],-$limit);
 }
 public static function normalize(mixed $v):array {
  if(!is_array($v)||($v['schemaVersion']??null)!==1||!is_int($v['capturedAtMs']??null)||$v['capturedAtMs']<1||$v['capturedAtMs']>10000000000000||($v['scope']??null)!=='document-and-local')throw new \InvalidArgumentException('invalid_request');
  $out=['schemaVersion'=>1,'capturedAtMs'=>$v['capturedAtMs'],'scope'=>'document-and-local'];
  $out+=self::fields($v,['trackId'=>'id','truncated'=>'bool']);
  $out['collection']=self::fields(is_array($v['collection']??null)?$v['collection']:[],array_fill_keys(['controllerPresent','originalAvailable','replacementAvailable','mediaHistoryAvailable','localHistoryAvailable'],'bool'));
  $current=is_array($v['current']??null)?$v['current']:[];
  $out['current']=self::fields($current,['driftMs'=>['int',-86400000,86400000]]);
  foreach(['original','replacement'] as $key)if(is_array($current[$key]??null))$out['current'][$key]=self::media($current[$key]);
  if(is_array($current['stream']??null))$out['current']['stream']=self::stream($current['stream']);
  $mediaEvents=[];
  foreach(['play','pause','load'] as $event)foreach(['call:','return:','throw:'] as $prefix)$mediaEvents[]=$prefix.$event;
  foreach(['play','playing','pause','waiting','stalled','suspend','emptied','loadstart','loadedmetadata','loadeddata','canplay','canplaythrough','seeking','seeked','ended','error','abort'] as $event)$mediaEvents[]='event:'.$event;
  $age=['int',0,604800000];$out['media']=[];
  foreach(self::rows($v,'media',12) as $row){
   if(!is_array($row))continue;
   $entry=self::fields($row,['ageMs'=>$age,'event'=>$mediaEvents,'trackId'=>'id','hidden'=>'bool','sourceChanged'=>'bool',
    'resourceRevision'=>['int',0,1000000000],'sourceKind'=>['empty','blob','data','network','other'],
    'sincePlayMs'=>$age,'sincePauseMs'=>$age,'sinceLoadMs'=>$age,
    'failure'=>['AbortError','NotAllowedError','NotSupportedError','InvalidStateError','other']]);
   if(!isset($entry['ageMs'],$entry['event']))continue;
   $entry+=self::media($row);$entry['callers']=[];
   foreach(self::rows($row,'callers',3) as $hint)if(in_array($hint,['celikom-script','other-extension','yandex-script','other-web-script','unknown'],true))$entry['callers'][]=$hint;
   $entry['bufferedMs']=[];
   foreach(array_slice(is_array($row['bufferedMs']??null)?$row['bufferedMs']:[],0,3) as $range)
    if(is_array($range)&&array_is_list($range)&&count($range)===2&&is_int($range[0])&&is_int($range[1])&&$range[0]>=0&&$range[1]>=$range[0]&&$range[1]<=86400000)$entry['bufferedMs'][]=$range;
   $out['media'][]=$entry;
  }
  $out['timeline']=[];
  foreach(self::rows($v,'timeline',12) as $row){
   if(!is_array($row))continue;
   $entry=self::fields($row,['ageMs'=>$age,'scope'=>['document','local','incident'],'event'=>self::EVENTS,'reason'=>self::REASONS,
    'phase'=>self::PHASES,'trackId'=>'id','detectedTrackId'=>'id','enabled'=>'bool','healthy'=>'bool','suspended'=>'bool','guard'=>'bool','driftMs'=>['int',-86400000,86400000]]);
   if(!isset($entry['ageMs'],$entry['scope'],$entry['event']))continue;
   foreach(['master','replacement'] as $key)if(is_array($row[$key]??null))$entry[$key]=self::media($row[$key]);
   if(is_array($row['stream']??null))$entry['stream']=self::stream($row['stream']);
   $out['timeline'][]=$entry;
  }
  $out['access']=[];
  foreach(self::rows($v,'access',6) as $row){
   if(!is_array($row))continue;
   $entry=self::fields($row,['ageMs'=>$age,'state'=>self::ACCESS,'reason'=>self::ACCESS_REASONS]);
   if(count($entry)===3)$out['access'][]=$entry;
  }
  $out['uploads']=[];
  foreach(self::rows($v,'uploads',6) as $row){
   if(!is_array($row))continue;
   $entry=self::fields($row,['ageMs'=>$age,'trackId'=>'id','phase'=>self::UPLOADS,'percent'=>['int',0,100],'sent'=>['int',0,33554432],'httpStatus'=>['int',0,599]]);
   if(isset($entry['ageMs'],$entry['phase']))$out['uploads'][]=$entry;
  }
  return $out;
 }
}
