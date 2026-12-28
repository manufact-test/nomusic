#!/bin/bash
# CELIKOM 2026-12-29: production Yandex track/exception catalogue; read only.
set -Eeuo pipefail
umask 077
export PATH=/usr/sbin:/usr/bin:/sbin:/bin
APP=/srv/celikom/app/staging-20261122
LEDGER=/srv/celikom/data/celikom-music-import-ledger
test "$(id -u)" -eq 0 || { echo LIVE_CATALOG_OWNER_REQUIRED >&2; exit 64; }
test -f "$APP/bootstrap.php" && test -f "$APP/config/app.php" || { echo LIVE_CATALOG_APP_MISSING >&2; exit 65; }
test -f "$LEDGER/exceptions.json" || { echo LIVE_CATALOG_LEDGER_MISSING >&2; exit 66; }
tmp="$(mktemp -d /tmp/celikom-music-competitor-readonly.XXXXXXXX)"
trap 'rm -rf -- "$tmp"' EXIT
for f in exceptions.json batches.json remaining.json; do
  if test -f "$LEDGER/$f"; then cp -- "$LEDGER/$f" "$tmp/$f"; fi
done
cat > "$tmp/probe.php" <<'PHP'
<?php
declare(strict_types=1);
ini_set('display_errors','0');
error_reporting(E_ALL);
try {
  $app='/srv/celikom/app/staging-20261122';
  $ledger=$argv[1];
  require_once $app.'/bootstrap.php';
  $cfg=require $app.'/config/app.php';
  if (($cfg['environment']??'')!=='production') throw new RuntimeException('unexpected_environment');
  $pdo=\Celikom\Database\Connection::open($cfg);
  if ((string)$pdo->query('SELECT DATABASE()')->fetchColumn()!=='celikom_cutover_20261124') throw new RuntimeException('unexpected_database');
  $pdo->exec('START TRANSACTION READ ONLY');
  $tracks=$pdo->query("SELECT service_track_id,artist,title,duration_ms FROM tracks WHERE service='yandex'")->fetchAll(PDO::FETCH_ASSOC);
  $requests=$pdo->query("SELECT service_track_id,artist,title FROM track_requests WHERE service='yandex'")->fetchAll(PDO::FETCH_ASSOC);
  $tombstones=$pdo->query("SELECT b.service_track_id,t.artist,t.title FROM bulk_moderation_tombstones b LEFT JOIN track_replacements r ON r.id=b.replacement_id LEFT JOIN tracks t ON t.id=r.track_id WHERE b.service='yandex'")->fetchAll(PDO::FETCH_ASSOC);
  $pdo->rollBack();
  $entries=[];
  $raw=json_decode((string)file_get_contents($ledger.'/exceptions.json'),true,512,JSON_THROW_ON_ERROR);
  foreach (($raw['entries']??[]) as $e) {
    if (!is_array($e)) continue;
    $entries[]=['service_track_id'=>(string)($e['track_id']??$e['service_track_id']??''),'artist'=>(string)($e['artist']??''),'title'=>(string)($e['title']??'')];
  }
  $batchIds=[];
  if (is_file($ledger.'/batches.json')) {
    $b=json_decode((string)file_get_contents($ledger.'/batches.json'),true,512,JSON_THROW_ON_ERROR);
    $batches=$b['batches']??$b;
    foreach ($batches as $batch) {
      if (!is_array($batch)) continue;
      foreach (['track_ids','yandex_track_ids','imported_track_ids'] as $field)
        foreach (($batch[$field]??[]) as $v) if (is_scalar($v)&&preg_match('/^[1-9][0-9]{0,19}$/D',(string)$v)) $batchIds[(string)$v]=true;
      foreach (['records','selected','imported','items'] as $field)
        foreach (($batch[$field]??[]) as $v) if (is_array($v))
          foreach (['track_id','service_track_id','id'] as $key)
            if (isset($v[$key])&&is_scalar($v[$key])&&preg_match('/^[1-9][0-9]{0,19}$/D',(string)$v[$key])) $batchIds[(string)$v[$key]]=true;
    }
  }
  $remaining=[];
  if (is_file($ledger.'/remaining.json')) {
    $r=json_decode((string)file_get_contents($ledger.'/remaining.json'),true,512,JSON_THROW_ON_ERROR);
    foreach (($r['candidates']??[]) as $v) if (is_array($v)) {
      $id=(string)($v['track_id']??$v['service_track_id']??$v['id']??'');
      if(preg_match('/^[1-9][0-9]{0,19}$/D',$id)) $remaining[]=$id;
    }
  }
  $out=['snapshot_utc'=>gmdate('c'),'database'=>'celikom_cutover_20261124','no_database_writes'=>true,
    'tracks'=>$tracks,'requests'=>$requests,'tombstones'=>$tombstones,'exceptions'=>$entries,
    'batch_ids'=>array_keys($batchIds),'remaining_ids'=>$remaining];
  echo json_encode($out,JSON_UNESCAPED_UNICODE|JSON_UNESCAPED_SLASHES|JSON_THROW_ON_ERROR),"\n";
} catch(Throwable $e) {
  if(isset($pdo)&&$pdo instanceof PDO&&$pdo->inTransaction()) $pdo->rollBack();
  fwrite(STDERR,"LIVE_CATALOG_ERROR ".get_class($e)." ".$e->getMessage()."\n");
  exit(1);
}
PHP
chown -R www-data:www-data "$tmp"
chmod 700 "$tmp"
chmod 600 "$tmp/probe.php" "$tmp/"*.json
runuser -u www-data -- php "$tmp/probe.php" "$tmp"
