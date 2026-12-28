#!/bin/bash
# A1-595: two-track production SELECT-only diagnostic. No file or database writes.
set -Eeuo pipefail
umask 077
export PATH=/usr/sbin:/usr/bin:/sbin:/bin
APP=/srv/celikom/app/staging-20261122
test -f "$APP/bootstrap.php" && test -f "$APP/config/app.php" || { echo A1595_APP_NOT_FOUND; exit 72; }
test "$(id -u)" -eq 0 || { echo A1595_REMOTE_OWNER_REQUIRED; exit 73; }
tmp="$(mktemp /tmp/celikom-a1595-readonly.XXXXXXXX.php)"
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
  if (($cfg['environment']??'')!=='production' || ($cfg['storage_driver']??'')!=='local') throw new RuntimeException('unexpected_environment');
  $pdo=\Celikom\Database\Connection::open($cfg);
  if ((string)$pdo->query('SELECT DATABASE()')->fetchColumn()!=='celikom_cutover_20261124') throw new RuntimeException('unexpected_database');
  $pdo->exec('START TRANSACTION READ ONLY');
  $ids=['53151325','53151327'];
  $titles=['%БОНИ И КЛАЙД%','%БУГИ-ВУГИ%'];
  $sql="SELECT t.id AS track_db_id,t.service_track_id,t.artist,t.title,t.duration_ms,
         r.id AS replacement_id,r.status AS replacement_status,r.is_active,r.version,
         r.disabled_at,a.id AS asset_db_id,a.storage_key,a.mime_type,a.size_bytes,a.sha256 AS asset_sha256
         FROM tracks t LEFT JOIN track_replacements r ON r.track_id=t.id
         LEFT JOIN audio_assets a ON a.id=r.audio_asset_id
         WHERE t.service='yandex' AND (t.service_track_id IN (?,?)
           OR (t.artist LIKE '%Цинк Уродов%' AND (t.title LIKE ? OR t.title LIKE ?)))
         ORDER BY t.id,r.id LIMIT 50";
  $q=$pdo->prepare($sql);
  $q->execute([$ids[0],$ids[1],$titles[0],$titles[1]]);
  $rows=$q->fetchAll(PDO::FETCH_ASSOC);
  $tracks=[];
  $root=rtrim((string)$cfg['storage_path'],'/');
  foreach($rows as $row){
    $key=(string)($row['storage_key']??'');
    $assetPresent=false;$sizeOk=false;$shaOk=null;
    if ($key!=='' && preg_match('~^audio/[a-f0-9]{2}/[a-f0-9]{64}\.(?:mp3|m4a|wav)$~D',$key)){
      $file=$root.'/'.$key;
      $assetPresent=is_file($file)&&!is_link($file);
      if($assetPresent){
        $size=filesize($file);
        $sizeOk=$size!==false && $size===(int)$row['size_bytes'];
        if($sizeOk && $size<=31457280){
          $sha=hash_file('sha256',$file);
          $shaOk=is_string($sha)&&hash_equals((string)$row['asset_sha256'],$sha);
        }
      }
    }
    $active=($row['replacement_status']??null)==='approved'
       && (int)($row['is_active']??0)===1 && $row['disabled_at']===null;
    $mime=$row['mime_type']??null;
    $tracks[]=[
      'track_id'=>(string)$row['service_track_id'],
      'track_db_id'=>(int)$row['track_db_id'],
      'title'=>(string)$row['title'],
      'artist'=>(string)$row['artist'],
      'duration_ms'=>(int)$row['duration_ms'],
      'replacement_id'=>$row['replacement_id']===null?null:(int)$row['replacement_id'],
      'status'=>$row['replacement_status'],
      'active'=>(bool)$active,
      'version'=>$row['version']===null?null:(int)$row['version'],
      'asset_id'=>$row['asset_db_id']===null?null:(int)$row['asset_db_id'],
      'asset_mime'=>$mime,
      'asset_exists'=>$assetPresent,
      'size_matches'=>$sizeOk,
      'sha256_matches'=>$shaOk,
      'resolve_mp3_eligible'=>$active&&$assetPresent&&$sizeOk&&$mime==='audio/mpeg',
      'resolve_mp3_m4a_eligible'=>$active&&$assetPresent&&$sizeOk&&in_array($mime,['audio/mpeg','audio/mp4'],true)
    ];
  }
  $rq=$pdo->prepare("SELECT id,service_track_id,title,artist,status FROM track_requests
       WHERE service='yandex' AND
         (service_track_id IN (?,?) OR (artist LIKE '%Цинк Уродов%' AND
            (title LIKE ? OR title LIKE ?))) ORDER BY id DESC LIMIT 50");
  $rq->execute([$ids[0],$ids[1],$titles[0],$titles[1]]);
  $requests=array_map(static fn(array $r):array=>[
    'request_db_id'=>(int)$r['id'],
    'track_id'=>(string)$r['service_track_id'],
    'title'=>(string)$r['title'],
    'artist'=>(string)$r['artist'],
    'status'=>(string)$r['status']
  ],$rq->fetchAll(PDO::FETCH_ASSOC));
  $uq=$pdo->prepare("SELECT t.service_track_id,COUNT(*) AS submissions
       FROM upload_submissions u JOIN track_replacements r ON r.id=u.replacement_id
       JOIN tracks t ON t.id=r.track_id WHERE t.service='yandex'
       AND t.service_track_id IN (?,?) GROUP BY t.service_track_id");
  $uq->execute($ids);
  $uploads=array_map(static fn(array $r):array=>[
    'track_id'=>(string)$r['service_track_id'],
    'submission_count'=>(int)$r['submissions']
  ],$uq->fetchAll(PDO::FETCH_ASSOC));
  $states=[];
  foreach($ids as $id) $states[$id]=(new \Celikom\Application\TrackUploadStatusService($pdo))->state('yandex',$id);
  $pdo->rollBack();
  echo 'A1595_READONLY_RESULT '.json_encode([
    'mode'=>'READ_ONLY','production_database_matched'=>true,'targets'=>$ids,
    'track_rows'=>$tracks,'request_rows'=>$requests,
    'upload_submissions'=>$uploads,'server_status'=>$states,'no_writes'=>true
  ],JSON_UNESCAPED_UNICODE|JSON_UNESCAPED_SLASHES|JSON_THROW_ON_ERROR).PHP_EOL;
} catch(Throwable $e){
  if(isset($pdo)&&$pdo instanceof PDO&&$pdo->inTransaction())$pdo->rollBack();
  fwrite(STDERR,"A1595_READONLY_FAILURE ".get_class($e).PHP_EOL);
  exit(1);
}
PHP
chown www-data:www-data "$tmp"
chmod 600 "$tmp"
runuser -u www-data -- php "$tmp"
