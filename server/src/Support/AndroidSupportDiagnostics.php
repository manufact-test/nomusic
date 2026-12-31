<?php
declare(strict_types=1);
namespace Celikom\Support;

/** Optional private A1-616 support evidence. Revalidate every field on the
 * server; never accept raw logs, arbitrary strings, identifiers or fingerprints. */
final class AndroidSupportDiagnostics
{
 private const STAGES=['AUTH','AUTH_REFRESH','HTTP','FILEINFO_BIND','FILEINFO_CAPTURE','FILEINFO_IDENTITY_WAIT','PRESENCE_CALLBACK','PRESENCE_DECISION','PRESENCE_REQUEST','WINDOW_EXACT_QUERY','WINDOW_EXACT_RESULT','WINDOW_MATCHED_ID','WINDOW_IDENTITY_AUDIT','METADATA_QUERY_STARTED','METADATA_QUERY_RESULT','A1_603_UI_PLAYBACK_GATE','A1_607_UI_PLAYBACK_RECHECK','A1_611_UI_PROVEN_PLAYBACK_OVERRIDE','IDB_PRESENCE_RESPONSE','IDB_PRESENCE_STORE','IDB_PRESENCE_GET','IDB_PRESENCE_ID_RESOLVE','IDB_PRESENCE_IDENTITY_CHECK','IDB_PRESENCE_PROVIDER','IDB_PRESENCE_REFRESH','SUGGEST_GATE','SUGGEST_IDB_REUSE','SUGGEST_POST','SUGGEST_RESULT','SUGGEST_RECEIPT','UPLOAD_IDB_REUSE'];
 private const OUTCOMES=['READY','STARTED','COMPLETED','FAILED','REJECTED','BOUND','NO_MATCH','PENDING','CAPTURED','MEASURED','APPLIED','CANCELLED','STALE_DROP','CACHE_HIT','DEDUPED','SKIPPED','VERIFIED','OBSERVED','CONFIRMED','WAITING','APPROVED','NONE','UNKNOWN','ERROR','SUCCESS','DELIVERED','QUEUED','STORED','REUSED','CURRENT_MATCH','GET_VERIFIED','IGNORED','ACCEPTED','AMBIGUOUS','FOUND','NOT_FOUND','RESOLVED','EXACT','UNAVAILABLE','OTHER'];
 private const REASONS=['TOKEN_READY','ACCESS_TOKEN_EXPIRING','TOKEN_REFRESHED','REFRESH_FAILED','PRESENCE_QUERY','JSON_RESPONSE','LOGIN_REQUIRED','HTTP_404','HTTP_429','HTTP_5XX','HTTP_REJECTED','NETWORK_OR_RESPONSE_ERROR','INVALID_STATUS','INVALID_REQUEST','TRACK_CHANGED','NO_EXACT_IDB_PROOF','NO_EXACT_PUBLISHER_TRACK_ID','NO_UNIQUE_CANDIDATE','NO_UNIQUE_CURRENT_REVISION_CANDIDATE','SELECTED_EXACT_CELIKOM_READ_AND_PLAYING','SIGNED_READ_NOT_JOINED','UI_READ_NO_SOURCE_RECORD','UI_READ_NO_CURRENT_OPEN','UI_READ_CONFLICT','UI_READ_OTHER_PUBLISHER','UI_READ_CHILD_NOT_CURRENT_POSITIVE','UI_READ_EXACT_OPEN_NOT_POSITIVE','UI_READ_NO_EXACT_OPEN_RESOURCE','CATALOGUE_UNKNOWN','CATALOGUE_NONE','IDB_SOURCE_GAP','TRACK_OR_ACCOUNT_CHANGED','UI_IDENTITY_MISMATCH','INVALID_REQUEST_CORRELATION','REQUEST_ALREADY_ACTIVE','SAME_SONG_ACCOUNT_REVISION','NONE_NONE','AUDIO_NONE','TRACK_REQUEST_SUBMITTED','TRACK_ALREADY_APPROVED','VERIFIED_GET_FINAL_IDB_CHECK','METADATA_MISSING_ARTIST','NO_EXACT_CURRENT_OWNER','OWNER_TUPLE_MISMATCH','EXACT_SOURCE_TRACK_NO_FILEINFO','APPROVED','PENDING','NONE','UNKNOWN','AMBIGUOUS','NOT_FOUND','FOUND','REJECTED','OWNER_DISABLED','SESSION_NOT_READY','CURRENT_OWNER_CHANGED','TRACK_CHANGED_DURING_REQUEST','OTHER'];
 private const MODE_STAGES=['START_TAP','START_MODE_APPLIED','STOP_TAP','STOP_CONTROL_COMMITTED','STOP_RESTART_REQUEST','PROCESS_MODE_LOADED','RESTART_GATE','RESTART_REQUEST'];
 private const MODE_DETAILS=['EXPLICIT','RESTART_PENDING','NO_RESTART','PRIVATE_PREF','MODE_PERSIST_FAILED','PERSISTED_AND_AUTHORIZED','PERSISTED','RESTART_REQUESTED','OTHER'];
 private const KEY_DECISIONS=['START_SCOPED','START_UNCHANGED','STOP_SCOPED','STOP_UNCHANGED'];
 private static function fields(array $input,array $schema):array {
  $out=[];
  foreach($schema as $k=>$type) {
   $v=$input[$k]??null;
   if($type==='bool'&&is_bool($v))$out[$k]=$v;
   elseif(is_array($type)&&$type[0]==='int'&&is_int($v)&&$v>=$type[1]&&$v<=$type[2])$out[$k]=$v;
   elseif(is_array($type)&&$type[0]!=='int'&&in_array($v,$type,true))$out[$k]=$v;
  }
  return $out;
 }
 private static function rows(array $v,string $key,int $limit):array {
  return array_slice(is_array($v[$key]??null)?$v[$key]:[],-$limit);
 }
 public static function normalize(mixed $v,string $scope):?array {
  if(!is_array($v)||($v['schemaVersion']??null)!==1||($v['scope']??null)!==$scope||
   !in_array($scope,['song','general'],true))return null;
  $out=['schemaVersion'=>1,'scope'=>$scope]+self::fields($v,[
   'sdk'=>['int',1,200],'enabled'=>'bool','signedIn'=>'bool','bootstrapPending'=>'bool',
   'requestedMode'=>['start','stop','unknown'],'connection'=>['working','connecting','error','original','unknown'],
   'sessionSuspended'=>'bool','truncated'=>'bool']);
  $out['modes']=[];
  foreach(self::rows($v,'modes',6) as $row){
   if(!is_array($row))continue;
   $entry=self::fields($row,['stage'=>self::MODE_STAGES,'mode'=>['START','STOP'],
    'enabled'=>'bool','ageMs'=>['int',0,600000],'reason'=>self::MODE_DETAILS]);
   if(isset($entry['stage'],$entry['mode'],$entry['enabled'],$entry['ageMs']))$out['modes'][]=$entry;
  }
  if($scope==='general')return $out;
  $out+=self::fields($v,['playback'=>['playing','paused','buffering','unknown'],
   'catalogue'=>['approved','pending','rejected','none','unknown'],
   'catalogueFailure'=>['login_required','http_404','http_429','http_5xx','http_rejected','invalid_status','network_or_response_error','unknown'],
   'refreshing'=>'bool','publisherIdentity'=>'bool']);
  $out['status']=[];
  foreach(self::rows($v,'status',16) as $row){
   if(!is_array($row))continue;
   $entry=self::fields($row,['stage'=>self::STAGES,'result'=>self::OUTCOMES,'reason'=>self::REASONS,
    'ageMs'=>['int',0,300000],'durationMs'=>['int',0,300000]]);
   if(isset($entry['stage'],$entry['result'],$entry['ageMs']))$out['status'][]=$entry;
  }
  if(is_array($v['source']??null)){
   $source=self::fields($v['source'],['scope'=>['joined_positive_read'],
    'openMode'=>['START','STOP'],'readMode'=>['START','STOP'],'kind'=>['CELIKOM','UNKNOWN'],
    'route'=>['OWN_NET','OTHER_NET','FILE','CONTENT','OTHER','UNKNOWN'],'keyKind'=>['S','P','X'],
    'keyDecision'=>self::KEY_DECISIONS]);
   if(isset($source['scope'],$source['openMode'],$source['readMode'],$source['kind'],$source['route'],$source['keyKind']))
    $out['source']=$source;
  }
  return $out;
 }
}
