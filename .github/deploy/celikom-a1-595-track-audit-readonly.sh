#!/bin/bash
# A1-596: same live production catalog comparison of bad Android upload vs known-good Johnnyboy track. READ ONLY.
set -Eeuo pipefail
umask 077
export PATH=/usr/sbin:/usr/bin:/sbin:/bin
APP=/srv/celikom/app/staging-20261122
test -f "$APP/bootstrap.php" && test -f "$APP/config/app.php" || { echo A1596_APP_NOT_FOUND; exit 72; }
test "$(id -u)" -eq 0 || { echo A1596_REMOTE_OWNER_REQUIRED; exit 73; }
tmp="$(mktemp /tmp/celikom-a1596-compare.XXXXXXXX.php)"
trap 'rm -f -- "$tmp"' EXIT
cat > "$tmp" <<'PHP'
<?php
declare(strict_types=1);
ini_set('display_errors','0');
error_reporting(E_ALL);
try {
  $app='/srv/celikom/app/staging-20261122';
  require_once $app.'/bootstrap.php';
  $cfg=require $app.'/config/app.php';
  if (($cfg['environment']??'')!=='production' || ($cfg['storage_driver']??'')!=='local') throw new RuntimeException('unexpected_live_environment');
  $root=(string)($cfg['storage_path']??'');
  if($root==='' || !is_dir($root) || is_link($root)) throw new RuntimeException('unexpected_live_storage');
  $pdo=\Celikom\Database\Connection::open($cfg);
  if((string)$pdo->query('SELECT DATABASE()')->fetchColumn()!=='celikom_cutover_20261124') throw new RuntimeException('unexpected_live_database');
  $pdo->exec('START TRANSACTION READ ONLY');
  $catalog=new \Celikom\Repositories\PdoCatalogRepository($pdo);
  $storage=new \Celikom\Storage\LocalStorageAdapter($root);
  $tokens=new \Celikom\Application\AudioTokenService((string)($cfg['audio_signing_key']??''),(int)($cfg['audio_token_ttl']??600));
  $resolver=new \Celikom\Application\ResolveService($catalog,$storage,$tokens,(int)($cfg['resolve_cache_ttl_seconds']??120),(int)($cfg['negative_cache_ttl_seconds']??15));
  $audio=new \Celikom\Http\AudioController($catalog,$storage,$tokens,null);
  $query=$pdo->prepare("SELECT t.id AS local_track_pk,t.service_track_id,t.artist,t.title,t.album,t.duration_ms AS original_duration_ms,
             r.id AS replacement_id,r.status,r.is_active,r.disabled_at,r.version,r.gain_db,r.approved_at,
             a.id AS audio_asset_id,a.storage_driver,a.storage_key,a.mime_type,a.duration_ms AS asset_duration_ms,
             a.size_bytes,a.sha256 AS asset_sha256
      FROM tracks t LEFT JOIN track_replacements r ON r.track_id=t.id
      LEFT JOIN audio_assets a ON a.id=r.audio_asset_id
      WHERE t.service='yandex'
        AND t.service_track_id IN ('53151325','53151327','42601865')
      ORDER BY t.service_track_id,r.id LIMIT 40");
  $query->execute();
  $rows=$query->fetchAll(PDO::FETCH_ASSOC);
  $result=[];
  foreach($rows as $row){
    $id=(string)$row['service_track_id'];
    $label=$id==='42601865'?'known_good_metamir':($id==='53151327'?'fresh_android_boogie':'previous_android_bony');
    $active=($row['status']??null)==='approved' && (int)($row['is_active']??0)===1 && $row['disabled_at']===null;
    $key=(string)($row['storage_key']??'');
    $assetExists=false;$sizeOk=false;$shaOk=false;
    if($key!=='' && preg_match('~^[A-Za-z0-9][A-Za-z0-9._/-]{0,240}$~D',$key)
      && !in_array('..',explode('/',$key),true) && !in_array('.',explode('/',$key),true)){
      $full=rtrim($root,'/').'/'.$key;
      $assetExists=is_file($full)&&!is_link($full);
      if($assetExists){
        $size=filesize($full);
        $sizeOk=$size!==false && $size===(int)$row['size_bytes'];
        if($sizeOk && $size<=31457280) $shaOk=hash_equals((string)$row['asset_sha256'],(string)hash_file('sha256',$full));
      }
    }
    $catalogRow=$catalog->findActive('yandex',$id);
    $res=$resolver->resolve('yandex',$id,null,true,false);
    $found=($res['found']??false)===true;
    $headStatus=null;$tokenValidated=false;
    if($found){
      $rawQuery=parse_url((string)$res['audio_url'],PHP_URL_QUERY);
      $grantQuery=[];
      if(is_string($rawQuery))parse_str($rawQuery,$grantQuery);
      $tokenValidated=$tokens->valid((int)$res['replacement_id'],(int)$res['version'],
         (string)($grantQuery['expires']??''),(string)($grantQuery['token']??''));
      $head=$audio->handle('HEAD',(int)$res['replacement_id'],$grantQuery,[]);
      $headStatus=$head->status;
    }
    $result[]=[
      'case'=>$label,'service_track_id'=>$id,'artist'=>$row['artist'],'title'=>$row['title'],
      'original_duration_ms'=>(int)$row['original_duration_ms'],
      'album'=>$row['album'],
      'replacement_id'=>$row['replacement_id']===null?null:(int)$row['replacement_id'],
      'replacement_status'=>$row['status'],'active'=>(bool)$active,
      'version'=>$row['version']===null?null:(int)$row['version'],
      'audio_asset_id'=>$row['audio_asset_id']===null?null:(int)$row['audio_asset_id'],
      'mime_type'=>$row['mime_type'],'asset_duration_ms'=>$row['asset_duration_ms']===null?null:(int)$row['asset_duration_ms'],
      'duration_difference_ms'=>$row['asset_duration_ms']===null?null:(int)$row['asset_duration_ms']-(int)$row['original_duration_ms'],
      'gain_db'=>$row['gain_db']===null?null:(float)$row['gain_db'],
      'storage_driver'=>$row['storage_driver'],
      'asset_exists'=>$assetExists,'size_matches'=>$sizeOk,'sha256_matches'=>$shaOk,
      'find_active'=>$catalogRow!==null,
      'resolve_found_mp3_m4a'=>$found,
      'resolve_replacement_id'=>$found?(int)$res['replacement_id']:null,
      'resolve_duration_ms'=>$found?(int)$res['duration_ms']:null,
      'resolve_mime'=>$found?$res['mime_type']:null,
      'signed_token_self_validated'=>$tokenValidated,
      'internal_audio_head_without_entitlement'=>$headStatus
    ];
  }
  $pdo->rollBack();
  echo 'A1596_LIVE_RESOLVE_COMPARE '.json_encode([
    'production_database_matched'=>true,'comparison'=>'Metamir vs Bony vs Boogie',
    'search_count'=>count($result),'rows'=>$result,
    'scope'=>'database_catalog_storage_resolve_and_internal_head; no account entitlement or external client transport',
    'no_database_mutation'=>true
  ],JSON_UNESCAPED_UNICODE|JSON_UNESCAPED_SLASHES|JSON_THROW_ON_ERROR).PHP_EOL;
} catch(Throwable $e){
  if(isset($pdo)&&$pdo instanceof PDO&&$pdo->inTransaction())$pdo->rollBack();
  fwrite(STDERR,"A1596_LIVE_RESOLVE_COMPARE_FAILURE ".get_class($e).' '.$e->getMessage().PHP_EOL);
  exit(1);
}
PHP
chown www-data:www-data "$tmp"
chmod 600 "$tmp"
runuser -u www-data -- php "$tmp"
