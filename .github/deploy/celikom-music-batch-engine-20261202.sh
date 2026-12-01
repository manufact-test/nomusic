#!/bin/bash
set -Eeuo pipefail
umask 077
export PATH=/usr/sbin:/usr/bin:/sbin:/bin
MODE="$1"
EXPECTED_AVAILABLE="${2:-}"
case "$MODE" in AUDIT_ONLY|PREPARE_ONLY|PREPARE_AVAILABLE|IMPORT_1|IMPORT_2|IMPORT_AVAILABLE) ;; *) echo CELIKOM_MUSIC_MODE_INVALID; exit 64 ;; esac
if [[ "$MODE" == "PREPARE_AVAILABLE" || "$MODE" == "IMPORT_AVAILABLE" ]]; then
  [[ "$EXPECTED_AVAILABLE" =~ ^[1-9][0-9]{0,2}$ && "$EXPECTED_AVAILABLE" -le 100 ]] || { echo CELIKOM_MUSIC_AVAILABLE_EXPECTED_COUNT_INVALID; exit 64; }
else
  [[ -z "$EXPECTED_AVAILABLE" ]] || { echo CELIKOM_MUSIC_UNEXPECTED_AVAILABLE_COUNT; exit 64; }
fi
[[ "$(id -u)" == 0 ]] || { echo CELIKOM_MUSIC_PREFLIGHT_ROOT_REQUIRED; exit 64; }

APP=/srv/celikom/app/staging-20261122
[[ -d "$APP" && ! -L "$APP" && "$(realpath "$APP")" == "$APP" ]]
[[ -f "$APP/bootstrap.php" && ! -L "$APP/bootstrap.php" ]]
[[ -f "$APP/config/app.php" && ! -L "$APP/config/app.php" ]]

runuser -u www-data -- php -r '
ini_set("display_errors", "0");
error_reporting(E_ALL);
require $argv[1] . "/bootstrap.php";
$cfg = require $argv[1] . "/config/app.php";
if (($cfg["environment"] ?? "") !== "production") { fwrite(STDERR, "unexpected_environment\n"); exit(20); }
if (($cfg["storage_driver"] ?? "") !== "local") { fwrite(STDERR, "unexpected_storage_driver\n"); exit(21); }
$pdo = Celikom\Database\Connection::open($cfg);
$db = (string) $pdo->query("SELECT DATABASE()")->fetchColumn();
if ($db !== "celikom_cutover_20261124") { fwrite(STDERR, "unexpected_live_database\n"); exit(22); }
$path = (string) ($cfg["storage_path"] ?? "");
$resolved = realpath($path);
if ($resolved === false || is_link($path) || !is_dir($resolved) ||
    !str_starts_with($resolved, "/srv/celikom/data/")) {
    fwrite(STDERR, "unexpected_private_storage_path\n"); exit(23);
}
$required = ["tracks","audio_assets","track_replacements","track_requests","bulk_moderation_tombstones"];
foreach ($required as $table) {
    $q = $pdo->prepare("SELECT COUNT(*) FROM information_schema.tables WHERE table_schema=DATABASE() AND table_name=?");
    $q->execute([$table]);
    if ((int) $q->fetchColumn() !== 1) { fwrite(STDERR, "required_table_missing\n"); exit(24); }
}
$counts = [];
$queries = [
    "tracks_yandex" => "SELECT COUNT(*) FROM tracks WHERE service=\"yandex\"",
    "audio_assets" => "SELECT COUNT(*) FROM audio_assets",
    "replacements_total" => "SELECT COUNT(*) FROM track_replacements",
    "replacements_pending" => "SELECT COUNT(*) FROM track_replacements WHERE status=\"pending\"",
    "replacements_approved" => "SELECT COUNT(*) FROM track_replacements WHERE status=\"approved\"",
    "requests_yandex" => "SELECT COUNT(*) FROM track_requests WHERE service=\"yandex\"",
    "tombstones_yandex" => "SELECT COUNT(*) FROM bulk_moderation_tombstones WHERE service=\"yandex\""
];
foreach ($queries as $name => $sql) $counts[$name] = (int) $pdo->query($sql)->fetchColumn();
$free = disk_free_space($resolved);
if ($free === false || $free < 1000000000) { fwrite(STDERR, "private_storage_space_low\n"); exit(25); }
$statusCounts = [];
$q = $pdo->query("SELECT status,COUNT(*) AS n FROM track_replacements GROUP BY status");
while ($row = $q->fetch(PDO::FETCH_ASSOC)) $statusCounts[(string)$row["status"]] = (int)$row["n"];
$batch = $pdo->query("SELECT COUNT(*) AS total,MIN(id) AS min_id,MAX(id) AS max_id,SUM(status=\"pending\") AS pending,SUM(status=\"approved\") AS approved,SUM(is_active=1) AS active,SUM(approved_at IS NOT NULL) AS approved_at_count,SUM(approved_by_admin_id IS NOT NULL) AS approved_by_admin_count,MIN(approved_at) AS min_approved_at,MAX(approved_at) AS max_approved_at FROM track_replacements WHERE id BETWEEN 1976 AND 2148")->fetch(PDO::FETCH_ASSOC);
$batchStatusCounts = [];
$q = $pdo->query("SELECT status,COUNT(*) AS n FROM track_replacements WHERE id BETWEEN 1976 AND 2148 GROUP BY status");
while ($row = $q->fetch(PDO::FETCH_ASSOC)) $batchStatusCounts[(string)$row["status"]] = (int)$row["n"];
$latest = $pdo->query("SELECT r.id,t.service_track_id,r.status,r.is_active,(r.approved_at IS NOT NULL) AS has_approved_at,(r.approved_by_admin_id IS NOT NULL) AS has_approver,r.approved_at FROM track_replacements r JOIN tracks t ON t.id=r.track_id WHERE r.id BETWEEN 2139 AND 2148 ORDER BY r.id")->fetchAll(PDO::FETCH_ASSOC);
echo "CELIKOM_MUSIC_PREFLIGHT ", json_encode([
    "database" => $db,
    "storage_path" => $resolved,
    "storage_free_bytes" => $free,
    "counts" => $counts,
    "status_counts" => $statusCounts,
    "replacement_1976_2148" => $batch,
    "replacement_1976_2148_status_counts" => $batchStatusCounts,
    "replacement_2139_2148_latest" => $latest
], JSON_UNESCAPED_SLASHES | JSON_THROW_ON_ERROR), PHP_EOL;
' "$APP"
echo CELIKOM_MUSIC_READ_ONLY_PREFLIGHT_OK

LEDGER_DIR=/srv/celikom/data/celikom-music-import-ledger
[[ -d "$LEDGER_DIR" && ! -L "$LEDGER_DIR" ]] || { echo CELIKOM_MUSIC_LEDGER_DIRECTORY_MISSING; exit 65; }
[[ "$(realpath "$LEDGER_DIR")" == "$LEDGER_DIR" ]] || { echo CELIKOM_MUSIC_LEDGER_PATH_REFUSED; exit 65; }
for ledger_file in exceptions.json batches.json remaining.json initialized.flag; do
  [[ -f "$LEDGER_DIR/$ledger_file" && ! -L "$LEDGER_DIR/$ledger_file" ]] || {
    echo "CELIKOM_MUSIC_LEDGER_FILE_MISSING_REFUSED=$ledger_file"
    exit 65
  }
done

if [[ "$MODE" == "AUDIT_ONLY" ]]; then
  python3 - "$LEDGER_DIR" <<'PY'
import json,sys,os
ledger=sys.argv[1]
ex=json.load(open(os.path.join(ledger,"exceptions.json"),encoding="utf-8"))
b=json.load(open(os.path.join(ledger,"batches.json"),encoding="utf-8"))
r=json.load(open(os.path.join(ledger,"remaining.json"),encoding="utf-8"))
print("CELIKOM_MUSIC_LEDGER_AUDIT",json.dumps({"exceptions_total":len(ex.get("entries",[])),"batches":len(b),"last_batch":b[-1] if b else None,"remaining_count":len(r.get("candidates",[]))},ensure_ascii=False,separators=(",",":")))
PY
  echo CELIKOM_MUSIC_AUDIT_ONLY_COMPLETE_NO_WRITES
  exit 0
fi

stage=$(mktemp -d /srv/celikom/data/.celikom-music-200.XXXXXXXX)
trap 'rm -rf -- "$stage"' EXIT
chown www-data:www-data "$stage"
chmod 700 "$stage"
cp "$LEDGER_DIR/exceptions.json" "$stage/exceptions-snapshot.json"
cp "$LEDGER_DIR/batches.json" "$stage/batches-snapshot.json"
chmod 600 "$stage/exceptions-snapshot.json" "$stage/batches-snapshot.json"

cat > "$stage/prepare.php" <<'CELIKOM_PREPARE'
<?php
declare(strict_types=1);
if(PHP_SAPI!=='cli'||$argc!==4)exit(2);
ini_set('display_errors','0');
$app=$argv[1];$stage=$argv[2];$prepareMode=$argv[3];
if(!in_array($prepareMode,['PREPARE_ONLY','PREPARE_AVAILABLE'],true))throw new RuntimeException('invalid_prepare_mode');
if(realpath($stage)!==$stage||is_link($stage)||!preg_match('~^/srv/celikom/data/\\.celikom-music-200\\.[A-Za-z0-9]+$~D',$stage))
 throw new RuntimeException('unsafe_private_staging');
require_once $app.'/bootstrap.php';
$cfg=require $app.'/config/app.php';
if(($cfg['environment']??'')!=='production'||($cfg['storage_driver']??'')!=='local'
 ||realpath((string)$cfg['storage_path'])!== '/srv/celikom/data/candidate-20261124/audio')
 throw new RuntimeException('unexpected_live_configuration');
$manifest=json_decode(file_get_contents($stage.'/candidates.json'),true,512,JSON_THROW_ON_ERROR);
if(($manifest['source_commit']??'')!=='1c5608202d490da1db90520e174d8d89d6117bde'
 ||($manifest['target_pending']??null)!==200||!is_array($manifest['candidates']??null)
 ||count($manifest['candidates'])<1||count($manifest['candidates'])>3000)
 throw new RuntimeException('invalid_pinned_candidate_manifest');
$preExcluded=$manifest['pre_excluded']??[];
if(!is_array($preExcluded))throw new RuntimeException('invalid_pre_excluded_manifest');
$exceptionLedger=json_decode(file_get_contents($stage.'/exceptions-snapshot.json'),true,512,JSON_THROW_ON_ERROR);
$batchLedger=json_decode(file_get_contents($stage.'/batches-snapshot.json'),true,512,JSON_THROW_ON_ERROR);
if(!is_array($exceptionLedger['entries']??null)||!is_array($batchLedger))
 throw new RuntimeException('invalid_existing_music_ledger_snapshot');
$exceptionIds=[];$exceptionNames=[];$batchIds=[];
foreach($exceptionLedger['entries'] as $entry){
 $eid=(string)($entry['track_id']??'');
 if($eid!=='')$exceptionIds[$eid]=true;
 $ea=trim((string)($entry['artist']??''));$et=trim((string)($entry['title']??''));
 if($ea!==''&&$et!==''){$en=mb_strtolower($ea.'|'.$et,'UTF-8');if(!isset($exceptionNames[$en]))$exceptionNames[$en]=$eid;}
}
foreach($batchLedger as $batch){
 foreach(($batch['track_ids']??[]) as $tid)$batchIds[(string)$tid]=true;
}
$pdo=\Celikom\Database\Connection::open($cfg);
$pdo->exec('START TRANSACTION READ ONLY');
$candidateIds=[];$seenIds=[];
foreach($manifest['candidates'] as $c){
 $id=(string)($c['id']??'');
 if(!preg_match('/^[1-9][0-9]{0,19}$/D',$id)||isset($seenIds[$id]))throw new RuntimeException('invalid_or_duplicate_candidate_id');
 $seenIds[$id]=true;$candidateIds[]=$id;
}
$placeholders=implode(',',array_fill(0,count($candidateIds),'?'));
$existingIds=[];$catalogueNames=[];
$q=$pdo->query("SELECT service_track_id,artist,title FROM tracks WHERE service='yandex'");
while($row=$q->fetch(PDO::FETCH_ASSOC)){
 $sid=(string)$row['service_track_id'];$existingIds[$sid]=true;
 $name=mb_strtolower(trim((string)$row['artist']).'|'.trim((string)$row['title']),'UTF-8');
 if(!isset($catalogueNames[$name]))$catalogueNames[$name]=$sid;
}
$requestIds=[];
$q=$pdo->prepare("SELECT service_track_id FROM track_requests WHERE service='yandex' AND service_track_id IN ($placeholders)");
$q->execute($candidateIds);
while($row=$q->fetch(PDO::FETCH_ASSOC))$requestIds[(string)$row['service_track_id']]=true;
$tombstoneIds=[];
$q=$pdo->prepare("SELECT service_track_id FROM bulk_moderation_tombstones WHERE service='yandex' AND service_track_id IN ($placeholders)");
$q->execute($candidateIds);
while($row=$q->fetch(PDO::FETCH_ASSOC))$tombstoneIds[(string)$row['service_track_id']]=true;
$requestNames=[];
$q=$pdo->query("SELECT service_track_id,artist,title FROM track_requests WHERE service='yandex'");
while($row=$q->fetch(PDO::FETCH_ASSOC)){
 $a=trim((string)$row['artist']);$t=trim((string)$row['title']);
 if($a!==''&&$t!==''){$n=mb_strtolower($a.'|'.$t,'UTF-8');if(!isset($requestNames[$n]))$requestNames[$n]=(string)$row['service_track_id'];}
}
$tombstoneNames=[];
$q=$pdo->query("SELECT b.service_track_id,t.artist,t.title FROM bulk_moderation_tombstones b JOIN track_replacements r ON r.id=b.replacement_id JOIN tracks t ON t.id=r.track_id WHERE b.service='yandex'");
while($row=$q->fetch(PDO::FETCH_ASSOC)){
 $a=trim((string)$row['artist']);$t=trim((string)$row['title']);
 if($a!==''&&$t!==''){$n=mb_strtolower($a.'|'.$t,'UTF-8');if(!isset($tombstoneNames[$n]))$tombstoneNames[$n]=(string)$row['service_track_id'];}
}
$eligible=[];$rejected=$preExcluded;
foreach($manifest['candidates'] as $c){
 $id=(string)$c['id'];$artist=(string)($c['artist']??'');$title=(string)($c['title']??'');
 $name=mb_strtolower(trim($artist).'|'.trim($title),'UTF-8');
 $why='';$other=null;
 if(isset($existingIds[$id]))$why='track_exists';
 elseif(isset($batchIds[$id]))$why='previously_imported_in_batch_history';
 elseif(isset($requestIds[$id]))$why='request_exists';
 elseif(isset($tombstoneIds[$id]))$why='previously_removed';
 elseif(isset($exceptionIds[$id]))$why='previously_in_exception_ledger';
 elseif(isset($catalogueNames[$name])){$why='matching_artist_title_in_catalogue';$other=(string)$catalogueNames[$name];}
 elseif(isset($requestNames[$name])){$why='matching_artist_title_in_request_queue';$other=(string)$requestNames[$name];}
 elseif(isset($tombstoneNames[$name])){$why='matching_artist_title_in_previous_removal';$other=(string)$tombstoneNames[$name];}
 elseif(isset($exceptionNames[$name])){$why='matching_artist_title_in_exception_ledger';$other=(string)$exceptionNames[$name];}
 if($why!=='')$rejected[]=['id'=>$id,'artist'=>$artist,'title'=>$title,'reason'=>$why,'other_id'=>$other,'repo'=>(string)($c['repo']??'')];
 else{$eligible[]=$c;}
}
$pdo->rollBack();
$inspector=new \Celikom\Application\Mp3Inspector();
$selected=[];$technical=[];$selectedNames=[];$ips=['185.199.108.133','185.199.109.133','185.199.110.133','185.199.111.133'];
foreach($eligible as $entry){
 if(count($selected)>=200)break;
 $id=(string)$entry['id'];$artist=trim((string)$entry['artist']);$title=trim((string)$entry['title']);
 $repo=(string)($entry['repo']??'');$repoCommit=$entry['repo_commit']??'';$sourceDuration=$entry['duration_ms']??null;
 if($artist===''||$title===''||mb_strlen($artist)>240||mb_strlen($title)>240){$technical[]=['id'=>$id,'artist'=>$artist,'title'=>$title,'repo'=>$repo,'reason'=>'invalid_source_label'];continue;}
 $name=mb_strtolower(trim($artist).'|'.trim($title),'UTF-8');
 if(isset($selectedNames[$name])){$technical[]=['id'=>$id,'artist'=>$artist,'title'=>$title,'repo'=>$repo,'reason'=>'duplicate_artist_title_in_source_batch','other_id'=>$selectedNames[$name]];continue;}
 $size=$entry['size']??0;$blob=$entry['blob']??'';
 if(!is_int($size)||$size<1024||$size>25000000){$technical[]=['id'=>$id,'artist'=>$artist,'title'=>$title,'repo'=>$repo,'reason'=>'file_too_large_or_invalid_size'];continue;}
 if(!preg_match('/^FkCensorData_[0-9]{2}$/D',(string)$repo)||!preg_match('/^[a-f0-9]{40}$/D',(string)$repoCommit)||!preg_match('/^[a-f0-9]{40}$/D',(string)$blob)){
  $technical[]=['id'=>$id,'artist'=>$artist,'title'=>$title,'repo'=>$repo,'reason'=>'invalid_pinned_source_reference'];continue;
 }
 if($sourceDuration!==null&&(!is_int($sourceDuration)||$sourceDuration<1000||$sourceDuration>1800000)){$technical[]=['id'=>$id,'artist'=>$artist,'title'=>$title,'repo'=>$repo,'reason'=>'source_duration_invalid'];continue;}
 $file=$stage.'/'.$id.'.mp3';$url='https://raw.githubusercontent.com/fcensor-data/'.$repo.'/'.$repoCommit.'/tracks/'.$id;
 $fetched=false;
 foreach($ips as $ip){
  if(is_file($file)||is_link($file))@unlink($file);
  $cmd='/usr/bin/curl --silent --show-error --fail --location --retry 1 --retry-all-errors --connect-timeout 10 --max-time 120 --resolve '
   .escapeshellarg('raw.githubusercontent.com:443:'.$ip).' --output '.escapeshellarg($file).' '.escapeshellarg($url).' 2>&1';
  $output=[];$rc=1;
  if(function_exists('exec'))exec($cmd,$output,$rc);
  if($rc===0){$fetched=true;break;}
 }
 if(!$fetched){$technical[]=['id'=>$id,'artist'=>$artist,'title'=>$title,'repo'=>$repo,'reason'=>'source_fetch_failed'];if(is_file($file))@unlink($file);continue;}
 if(is_link($file)||!is_file($file)||realpath($file)!==$file||filesize($file)!==$size){
  $technical[]=['id'=>$id,'artist'=>$artist,'title'=>$title,'repo'=>$repo,'reason'=>'source_size_mismatch'];@unlink($file);continue;
 }
 $git=hash_init('sha1');hash_update($git,'blob '.$size."\0");
 $fp=fopen($file,'rb');if(!$fp){$technical[]=['id'=>$id,'artist'=>$artist,'title'=>$title,'repo'=>$repo,'reason'=>'source_unreadable'];@unlink($file);continue;}
 try{while(!feof($fp)){$buf=fread($fp,262144);if($buf===false)throw new RuntimeException('source_read_failed');if($buf!=='')hash_update($git,$buf);}}
 finally{fclose($fp);}
 if(!hash_equals((string)$blob,hash_final($git))){$technical[]=['id'=>$id,'artist'=>$artist,'title'=>$title,'repo'=>$repo,'reason'=>'source_git_blob_mismatch'];@unlink($file);continue;}
 $mime=(new finfo(FILEINFO_MIME_TYPE))->file($file);$duration=$inspector->durationMs($file);
 if($mime!=='audio/mpeg'||$duration===null){$technical[]=['id'=>$id,'artist'=>$artist,'title'=>$title,'repo'=>$repo,'reason'=>'mp3_inspector_rejected'];@unlink($file);continue;}
 if($sourceDuration!==null&&abs($duration-$sourceDuration)>1500){
  $technical[]=['id'=>$id,'artist'=>$artist,'title'=>$title,'repo'=>$repo,'reason'=>'source_duration_mismatch'];@unlink($file);continue;
 }
 $sha=hash_file('sha256',$file);
 if(!is_string($sha)||!preg_match('/^[a-f0-9]{64}$/D',$sha)){ $technical[]=['id'=>$id,'artist'=>$artist,'title'=>$title,'repo'=>$repo,'reason'=>'source_sha256_failed'];@unlink($file);continue; }
 $selected[]=['id'=>$id,'artist'=>$artist,'title'=>$title,'size'=>$size,'blob'=>$blob,'duration_ms'=>$duration,
  'source_duration_ms'=>$sourceDuration,'sha256'=>$sha,'repo'=>$repo,'repo_commit'=>$repoCommit];
 $selectedNames[$name]=$id;
}
$rejected=array_merge($rejected,$technical);
$targetPending=$prepareMode==='PREPARE_AVAILABLE'?count($selected):200;
$report=['schema'=>1,'source_commit'=>$manifest['source_commit'],'target_pending'=>$targetPending,'selected'=>$selected,'rejected'=>$rejected];
file_put_contents($stage.'/selected.json',json_encode($report,JSON_PRETTY_PRINT|JSON_UNESCAPED_UNICODE|JSON_UNESCAPED_SLASHES|JSON_THROW_ON_ERROR)."\n");
$fh=fopen($stage.'/rejected.csv','wb');
fputcsv($fh,['track_id','artist','title','reason','other_id','yandex_url']);
foreach($rejected as $r)fputcsv($fh,[$r['id']??'',$r['artist']??'',$r['title']??'',$r['reason']??'',$r['other_id']??'',isset($r['id'])?'https://music.yandex.ru/track/'.$r['id']:'']);
fclose($fh);
$targetPending=$prepareMode==='PREPARE_AVAILABLE'?count($selected):200;
$out=['status'=>count($selected)>0?'PREPARED':'NO_VALID_FILES','target_pending'=>$targetPending,'scanned'=>count($seenIds),
 'eligible_count'=>count($eligible),'selected_count'=>count($selected),'rejected_count'=>count($rejected),
 'selected'=>$selected,
 'rejected'=>$rejected,'writes'=>0];
echo json_encode($out,JSON_UNESCAPED_UNICODE|JSON_UNESCAPED_SLASHES|JSON_THROW_ON_ERROR),PHP_EOL;


CELIKOM_PREPARE
cat > "$stage/import.php" <<'CELIKOM_IMPORT'
<?php
declare(strict_types=1);
if(PHP_SAPI!=='cli'||$argc!==3)exit(2);
ini_set('display_errors','0');error_reporting(E_ALL);
$app=$argv[1];$stage=$argv[2];$pdo=null;$locked=false;$committed=false;$copied=[];
$dry=getenv('CELIKOM_BLUR_DRY_RUN')==='1';
try{
 if(realpath($stage)!==$stage||is_link($stage)||!preg_match('~^/srv/celikom/data/\\.celikom-music-200\\.[A-Za-z0-9]+$~D',$stage))
  throw new RuntimeException('unsafe_private_staging');
 if(realpath($app)!==$app||$app!=='/srv/celikom/app/staging-20261122'||!is_file($app.'/bootstrap.php')||!is_file($app.'/config/app.php'))
  throw new RuntimeException('unsafe_current_app');
 require_once $app.'/bootstrap.php';$cfg=require $app.'/config/app.php';
 if(($cfg['environment']??'')!=='production'||($cfg['storage_driver']??'')!=='local'
  ||realpath((string)$cfg['storage_path'])!=='/srv/celikom/data/candidate-20261124/audio')
  throw new RuntimeException('unexpected_live_storage');
 $manifest=json_decode(file_get_contents($stage.'/selected.json'),true,512,JSON_THROW_ON_ERROR);
 $entries=$manifest['selected']??null;
 $targetPending=$manifest['target_pending']??null;
 if(!is_array($entries)||count($entries)<1||count($entries)>100||!is_int($targetPending)||$targetPending!==count($entries)
  ||($manifest['source_commit']??'')!=='1c5608202d490da1db90520e174d8d89d6117bde')
  throw new RuntimeException('invalid_pending_batch_manifest');
 $pdo=\Celikom\Database\Connection::open($cfg);
 $lockId='celikom_music_pending_batch_v1';$lockQ=$pdo->prepare('SELECT GET_LOCK(?,15)');$lockQ->execute([$lockId]);
 if((int)$lockQ->fetchColumn()!==1)throw new RuntimeException('another_music_import_in_progress');$locked=true;
 $inspector=new \Celikom\Application\Mp3Inspector();$storage=new \Celikom\Storage\LocalStorageAdapter($cfg['storage_path']);
 $tested=[];$seen=[];$names=[];$totalSize=0;
 foreach($entries as $e){
  $id=(string)($e['id']??'');
  if(!preg_match('/^[1-9][0-9]{0,19}$/D',$id)||isset($seen[$id]))throw new RuntimeException('invalid_or_repeated_track_id');
  $seen[$id]=true;$artist=$e['artist']??null;$title=$e['title']??null;
  if(!is_string($artist)||!is_string($title)||trim($artist)===''||trim($title)===''||mb_strlen($artist)>240||mb_strlen($title)>240)
   throw new RuntimeException('invalid_source_label_'.$id);
  $name=mb_strtolower(trim($artist).'|'.trim($title),'UTF-8');
  if(isset($names[$name]))throw new RuntimeException('duplicate_title_in_selected_batch_'.$id);$names[$name]=true;
  $size=$e['size']??0;$blob=$e['blob']??'';$sha=$e['sha256']??'';
  if(!is_int($size)||$size<1024||$size>25000000||!preg_match('/^[a-f0-9]{40}$/D',(string)$blob)||!preg_match('/^[a-f0-9]{64}$/D',(string)$sha))
   throw new RuntimeException('invalid_source_hash_or_size_'.$id);
  $file=$stage.'/'.$id.'.mp3';
  if(is_link($file)||!is_file($file)||realpath($file)!==$file||filesize($file)!==$size)throw new RuntimeException('source_missing_or_size_'.$id);
  $git=hash_init('sha1');hash_update($git,'blob '.$size."\0");$fp=fopen($file,'rb');
  if(!$fp)throw new RuntimeException('source_unreadable_'.$id);
  try{while(!feof($fp)){$buf=fread($fp,262144);if($buf===false)throw new RuntimeException('source_read_failed_'.$id);if($buf!=='')hash_update($git,$buf);}}
  finally{fclose($fp);}
  if(!hash_equals((string)$blob,hash_final($git)))throw new RuntimeException('source_git_blob_mismatch_'.$id);
  $mime=(new finfo(FILEINFO_MIME_TYPE))->file($file);$duration=$inspector->durationMs($file);
  if($mime!=='audio/mpeg'||$duration===null)
   throw new RuntimeException('source_mp3_validation_'.$id);
  $srcDur=$e['source_duration_ms']??null;
  if($srcDur!==null&&abs($duration-(int)$srcDur)>1500)throw new RuntimeException('source_duration_mismatch_'.$id);
  $actualSha=hash_file('sha256',$file);
  if(!is_string($actualSha)||!hash_equals((string)$sha,$actualSha))throw new RuntimeException('source_sha256_mismatch_'.$id);
  $key='audio/'.substr($sha,0,2).'/'.$sha.'.mp3';
  $tested[]=['id'=>$id,'artist'=>$artist,'title'=>$title,'size'=>$size,'file'=>$file,'sha'=>$sha,'key'=>$key,'duration'=>$duration];
  $totalSize+=$size;
 }
 $free=disk_free_space($cfg['storage_path']);
 if($free===false||$free<$totalSize+100000000)throw new RuntimeException('private_storage_capacity_insufficient');
 $findTrack=$pdo->prepare("SELECT id FROM tracks WHERE service='yandex' AND service_track_id=? LIMIT 1 FOR UPDATE");
 $findReq=$pdo->prepare("SELECT id FROM track_requests WHERE service='yandex' AND service_track_id=? LIMIT 1 FOR UPDATE");
 $findRemoved=$pdo->prepare("SELECT replacement_id FROM bulk_moderation_tombstones WHERE service='yandex' AND service_track_id=? LIMIT 1");
 $findSame=$pdo->prepare("SELECT service_track_id FROM tracks WHERE service='yandex' AND LOWER(TRIM(artist))=LOWER(TRIM(?)) AND LOWER(TRIM(title))=LOWER(TRIM(?)) LIMIT 1 FOR UPDATE");
 $findSameRequest=$pdo->prepare("SELECT service_track_id FROM track_requests WHERE service='yandex' AND LOWER(TRIM(artist))=LOWER(TRIM(?)) AND LOWER(TRIM(title))=LOWER(TRIM(?)) LIMIT 1 FOR UPDATE");
 $findSameRemoved=$pdo->prepare("SELECT t.service_track_id FROM bulk_moderation_tombstones b JOIN track_replacements r ON r.id=b.replacement_id JOIN tracks t ON t.id=r.track_id WHERE b.service='yandex' AND LOWER(TRIM(t.artist))=LOWER(TRIM(?)) AND LOWER(TRIM(t.title))=LOWER(TRIM(?)) LIMIT 1");
 $findAsset=$pdo->prepare('SELECT id,storage_key,mime_type,size_bytes,duration_ms FROM audio_assets WHERE sha256=? LIMIT 1 FOR UPDATE');
 $insertTrack=$pdo->prepare("INSERT INTO tracks(service,service_track_id,artist,title,album,duration_ms) VALUES ('yandex',?,?,?,?,?)");
 $insertAsset=$pdo->prepare("INSERT INTO audio_assets(storage_driver,storage_key,sha256,mime_type,size_bytes,duration_ms) VALUES('local',?,?,'audio/mpeg',?,?)");
 $insertReplacement=$pdo->prepare("INSERT INTO track_replacements(track_id,audio_asset_id,status,is_active,uploaded_by_user_id) VALUES(?,?,'pending',0,NULL)");
 $pdo->beginTransaction();$records=[];$new=[];
 foreach($tested as $item){
  $id=$item['id'];
  $findTrack->execute([$id]);if($findTrack->fetchColumn()!==false)throw new DomainException('track_exists_'.$id);
  $findReq->execute([$id]);if($findReq->fetchColumn()!==false)throw new DomainException('request_exists_'.$id);
  $findRemoved->execute([$id]);if($findRemoved->fetchColumn()!==false)throw new DomainException('previously_removed_'.$id);
  $findSame->execute([$item['artist'],$item['title']]);if($findSame->fetchColumn()!==false)throw new DomainException('title_exists_other_track_'.$id);
  $findSameRequest->execute([$item['artist'],$item['title']]);if($findSameRequest->fetchColumn()!==false)throw new DomainException('title_exists_request_'.$id);
  $findSameRemoved->execute([$item['artist'],$item['title']]);if($findSameRemoved->fetchColumn()!==false)throw new DomainException('title_exists_previously_removed_'.$id);
  $findAsset->execute([$item['sha']]);$asset=$findAsset->fetch(PDO::FETCH_ASSOC);
  if($asset&&($asset['storage_key']!==$item['key']||$asset['mime_type']!=='audio/mpeg'
    ||(int)$asset['size_bytes']!==$item['size']||abs((int)$asset['duration_ms']-$item['duration'])>1500))
   throw new DomainException('audio_asset_hash_conflict_'.$id);
  if($dry){$new[]=['id'=>$id,'replacement_id'=>0];continue;}
  if(!$storage->exists($item['key'])){
   $f=fopen($item['file'],'rb');if(!$f)throw new RuntimeException('mp3_open_error_'.$id);
   try{$storage->put($item['key'],$f);$copied[$item['key']]=$item['sha'];}
   finally{fclose($f);}
  }
  if($storage->getSize($item['key'])!==$item['size']||$storage->getMimeType($item['key'])!=='audio/mpeg')
   throw new RuntimeException('private_audio_not_matching_'.$id);
  $stream=$storage->openStream($item['key']);
  try{$h=hash_init('sha256');hash_update_stream($h,$stream);}
  finally{fclose($stream);}
  if(!hash_equals($item['sha'],hash_final($h)))throw new RuntimeException('private_audio_digest_mismatch_'.$id);
  if($asset)$assetId=(int)$asset['id'];
  else{$insertAsset->execute([$item['key'],$item['sha'],$item['size'],$item['duration']]);$assetId=(int)$pdo->lastInsertId();}
  $insertTrack->execute([$id,$item['artist'],$item['title'],'',$item['duration']]);$trackId=(int)$pdo->lastInsertId();
  $insertReplacement->execute([$trackId,$assetId]);$records[]=['id'=>$id,'replacement_id'=>(int)$pdo->lastInsertId()];
 }
 if($dry){
  $pdo->rollBack();
  echo json_encode(['status'=>'DRY_RUN_PASS','verified_files'=>count($tested),'possible_new'=>count($new),'writes'=>0,
   'approved'=>0,'active'=>0,'rights_confirmed'=>false],JSON_UNESCAPED_UNICODE|JSON_THROW_ON_ERROR),PHP_EOL;
 }else{
  $pdo->commit();$committed=true;
  $post=$pdo->prepare("SELECT r.id,r.status,r.is_active FROM track_replacements r JOIN tracks t ON t.id=r.track_id WHERE t.service='yandex' AND t.service_track_id=? ORDER BY r.id DESC LIMIT 1");
  foreach($records as $row){
   $post->execute([$row['id']]);$actual=$post->fetch(PDO::FETCH_ASSOC);
   if(!$actual||$actual['status']!=='pending'||(int)$actual['is_active']!==0||(int)$actual['id']!==$row['replacement_id'])
    throw new RuntimeException('postcommit_pending_mismatch_'.$row['id']);
  }
  echo json_encode(['status'=>'PASS','requested'=>count($records),'new_pending'=>count($records),'approved'=>0,'active'=>0,
   'rights_confirmed'=>false,'bytes'=>$totalSize,'records'=>$records],JSON_UNESCAPED_UNICODE|JSON_THROW_ON_ERROR),PHP_EOL;
 }
}catch(Throwable $e){
 if($pdo instanceof PDO&&$pdo->inTransaction())$pdo->rollBack();
 if(!$committed&&isset($storage)&&$storage instanceof \Celikom\Storage\LocalStorageAdapter){
  foreach($copied as $key=>$sha){
   try{$q=$pdo->prepare('SELECT id FROM audio_assets WHERE sha256=? LIMIT 1');$q->execute([$sha]);
    if($q->fetchColumn()===false)$storage->delete($key);
   }catch(Throwable){}
  }
 }
 fwrite(STDERR,'BATCH100_IMPORT_REFUSED: '.$e->getMessage().PHP_EOL);exit(1);
}finally{
 if($locked&&$pdo instanceof PDO){try{$s=$pdo->prepare('SELECT RELEASE_LOCK(?)');$s->execute([$lockId]);}catch(Throwable){}}
}

CELIKOM_IMPORT
cat > "$stage/verify.php" <<'CELIKOM_VERIFY'
<?php
declare(strict_types=1);
if(PHP_SAPI!=='cli'||$argc!==3)exit(2);
ini_set('display_errors','0');
$app=$argv[1];$expectedPath=$argv[2];$pdo=null;
try{
 if(realpath($app)!==$app||$app!=='/srv/celikom/app/staging-20261122')throw new RuntimeException('unexpected_live_app');
 require_once $app.'/bootstrap.php';$cfg=require $app.'/config/app.php';
 if(($cfg['environment']??'')!=='production'||($cfg['storage_driver']??'')!=='local'||realpath((string)$cfg['storage_path'])!=='/srv/celikom/data/candidate-20261124/audio')throw new RuntimeException('unexpected_live_storage');
 $expected=json_decode(file_get_contents($expectedPath),true,512,JSON_THROW_ON_ERROR);
 if(!is_array($expected)||count($expected)<1||count($expected)>100)throw new RuntimeException('expected_between_1_and_100');
 $pdo=\Celikom\Database\Connection::open($cfg);
 $store=new \Celikom\Storage\LocalStorageAdapter($cfg['storage_path']);
 $catalogue=new \Celikom\Repositories\PdoCatalogRepository($pdo);
 $inspector=new \Celikom\Application\Mp3Inspector();
 $pdo->exec('START TRANSACTION READ ONLY');
 $q=$pdo->prepare("SELECT t.id AS track_pk,t.artist,t.title,r.id AS replacement_id,r.status,r.is_active,r.approved_at,r.approved_by_admin_id,r.disabled_at,
  (SELECT COUNT(*) FROM track_replacements x WHERE x.track_id=t.id) AS total_versions,
  a.storage_driver,a.storage_key,a.sha256,a.size_bytes,a.mime_type,a.duration_ms
  FROM tracks t JOIN track_replacements r ON r.track_id=t.id JOIN audio_assets a ON a.id=r.audio_asset_id
  WHERE t.service='yandex' AND t.service_track_id=? AND r.id=? LIMIT 2");
 $issues=[];$records=[];$bytes=0;$seen=[];
 foreach($expected as $e){
  $id=(string)($e['track_id']??'');
  if(!preg_match('/^[1-9][0-9]{0,19}$/D',$id)||isset($seen[$id]))throw new RuntimeException('invalid_or_duplicate_expected_track_id');
  $seen[$id]=true;$q->execute([$id,(int)$e['replacement_id']]);$found=$q->fetchAll(PDO::FETCH_ASSOC);
  if(count($found)!==1){$issues[]=['track_id'=>$id,'reason'=>'expected_replacement_missing_or_multiple'];continue;}
  $r=$found[0];
  if($r['artist']!==$e['artist']||$r['title']!==$e['title']||$r['status']!=='pending'||(int)$r['is_active']!==0||$r['approved_at']!==null||$r['approved_by_admin_id']!==null||$r['disabled_at']!==null||(int)$r['total_versions']!==1){$issues[]=['track_id'=>$id,'reason'=>'metadata_or_pending_state_mismatch'];continue;}
  if($r['storage_driver']!=='local'||$r['mime_type']!=='audio/mpeg'||(int)$r['size_bytes']<1024||(int)$r['size_bytes']>25000000||(int)$r['duration_ms']<1000||!preg_match('~^audio/[a-f0-9]{2}/[a-f0-9]{64}\\.mp3$~D',(string)$r['storage_key'])||!$store->exists((string)$r['storage_key'])||$store->getSize((string)$r['storage_key'])!==(int)$r['size_bytes']||$store->getMimeType((string)$r['storage_key'])!=='audio/mpeg'){$issues[]=['track_id'=>$id,'reason'=>'private_storage_metadata_mismatch'];continue;}
  $stream=$store->openStream((string)$r['storage_key']);try{$h=hash_init('sha256');hash_update_stream($h,$stream);}finally{fclose($stream);}
  if(!hash_equals((string)$r['sha256'],hash_final($h))){$issues[]=['track_id'=>$id,'reason'=>'private_storage_sha256_mismatch'];continue;}
  $root=realpath($cfg['storage_path']);$file=realpath($cfg['storage_path'].'/'.(string)$r['storage_key']);$actualDuration=$file===false?null:$inspector->durationMs($file);
  if($file===false||$root===false||!str_starts_with($file,rtrim($root,'/').'/')||$actualDuration===null||abs($actualDuration-(int)$r['duration_ms'])>1500){$issues[]=['track_id'=>$id,'reason'=>'mp3_inspector_or_duration_mismatch'];continue;}
  if($catalogue->findActive('yandex',$id)!==null){$issues[]=['track_id'=>$id,'reason'=>'present_in_active_catalogue'];continue;}
  $bytes+=(int)$r['size_bytes'];$records[]=['track_id'=>$id,'replacement_id'=>(int)$r['replacement_id']];
 }
 $pdo->rollBack();$pass=count($records)===count($expected)&&!$issues;
 echo json_encode(['status'=>'LIVE_PENDING_VERIFIED','checked'=>count($expected),'pending_count'=>count($records),'files_verified'=>count($records),'bytes_verified'=>$bytes,'automatic_approvals'=>0,'active_count'=>0,'rights_confirmed_by_import'=>false,'writes'=>0,'issues'=>$issues,'records'=>$records,'pass'=>$pass],JSON_UNESCAPED_UNICODE|JSON_UNESCAPED_SLASHES|JSON_THROW_ON_ERROR),PHP_EOL;
 if(!$pass)exit(1);
}catch(Throwable $e){if($pdo instanceof PDO&&$pdo->inTransaction())$pdo->rollBack();fwrite(STDERR,'LIVE100_AUDIT_REFUSED: '.$e->getMessage().PHP_EOL);exit(2);}
CELIKOM_VERIFY
chown -R www-data:www-data "$stage"
chmod 600 "$stage/prepare.php" "$stage/import.php" "$stage/verify.php"
php -l "$stage/prepare.php"
php -l "$stage/import.php"
php -l "$stage/verify.php"

IPS="185.199.108.133 185.199.109.133 185.199.110.133 185.199.111.133"
fetch_raw() {
  local url="$1" dest="$2" ip
  for ip in $IPS; do
    rm -f -- "$dest"
    if curl --fail --silent --show-error --location --retry 1 --retry-all-errors --connect-timeout 10 --max-time 180 \
      --resolve "raw.githubusercontent.com:443:$ip" "$url" -o "$dest"; then
      return 0
    fi
  done
  echo "CELIKOM_MUSIC_RAW_FETCH_FAILED=$url"
  return 1
}

MANIFEST_COMMIT=fa110d905a580f12a59da553ad801a799b51341c
MANIFEST_BLOB=eda8f521a2dd1ed63edc38e04ca67e98f03a4cf0
MANIFEST_PATH=.github/deploy/celikom-music-candidates-20261202-fkcensor-01-17.json
SOURCE_COMMIT=1c5608202d490da1db90520e174d8d89d6117bde
PREPARED_PATH="$LEDGER_DIR/prepared-20261202.json"

if [[ "$MODE" == "PREPARE_ONLY" || "$MODE" == "PREPARE_AVAILABLE" ]]; then
  fetch_raw "https://raw.githubusercontent.com/manufact-test/nomusic/$MANIFEST_COMMIT/$MANIFEST_PATH" "$stage/candidates.json"
  python3 - "$stage/candidates.json" "$MANIFEST_BLOB" "$SOURCE_COMMIT" <<'PY'
import json,sys,hashlib,re
path,expected,source=sys.argv[1:]
data=open(path,"rb").read()
actual=hashlib.sha1(b"blob "+str(len(data)).encode("ascii")+b"\0"+data).hexdigest()
if actual!=expected: raise SystemExit("CELIKOM_MUSIC_CANDIDATE_MANIFEST_BLOB_MISMATCH")
m=json.loads(data.decode("utf-8"))
cs=m.get("candidates")
pe=m.get("pre_excluded")
if m.get("schema")!=1 or m.get("source_commit")!=source or m.get("target_pending")!=200 or not isinstance(cs,list) or not (1<=len(cs)<=3000) or m.get("candidate_count")!=len(cs) or not isinstance(pe,list) or m.get("pre_excluded_count")!=len(pe):
 raise SystemExit("CELIKOM_MUSIC_CANDIDATE_MANIFEST_INVALID")
ids=set();names=set();blobs=set()
repo_commits=m.get("source_repo_commits",{})
for c in cs:
 tid=str(c.get("id",""));repo=str(c.get("repo",""))
 if not re.fullmatch(r"[1-9][0-9]{0,19}",tid) or tid in ids: raise SystemExit("CELIKOM_MUSIC_CANDIDATE_ID_INVALID")
 if not re.fullmatch(r"FkCensorData_(0[1-9]|1[0-7])",repo): raise SystemExit("CELIKOM_MUSIC_CANDIDATE_REPO_INVALID")
 if not re.fullmatch(r"[a-f0-9]{40}",str(c.get("repo_commit",""))) or c.get("repo_commit")!=repo_commits.get(repo) or not re.fullmatch(r"[a-f0-9]{40}",str(c.get("blob",""))): raise SystemExit("CELIKOM_MUSIC_CANDIDATE_GIT_REF_INVALID")
 if not isinstance(c.get("size"),int) or c["size"]<1024 or c["size"]>25000000: raise SystemExit("CELIKOM_MUSIC_CANDIDATE_SIZE_INVALID")
 d=c.get("duration_ms")
 if d is not None and (not isinstance(d,int) or d<1000 or d>1800000): raise SystemExit("CELIKOM_MUSIC_CANDIDATE_DURATION_INVALID")
 if not isinstance(c.get("artist"),str) or not c["artist"].strip() or not isinstance(c.get("title"),str) or not c["title"].strip(): raise SystemExit("CELIKOM_MUSIC_CANDIDATE_LABEL_INVALID")
 name=c["artist"].strip().casefold()+"|"+c["title"].strip().casefold()
 if name in names: raise SystemExit("CELIKOM_MUSIC_CANDIDATE_NAME_DUPLICATE")
 if c["blob"] in blobs: raise SystemExit("CELIKOM_MUSIC_CANDIDATE_AUDIO_DUPLICATE")
 ids.add(tid);names.add(name);blobs.add(c["blob"])
pre_ids=set()
for e in pe:
 tid=str(e.get("id",""))
 if not re.fullmatch(r"[1-9][0-9]{0,19}",tid) or tid in ids or tid in pre_ids or not str(e.get("reason","")).strip():
  raise SystemExit("CELIKOM_MUSIC_PREEXCLUDED_ENTRY_INVALID")
 pre_ids.add(tid)
print("CELIKOM_MUSIC_CANDIDATE_MANIFEST_OK",len(cs),"unique tracks; pre-excluded",len(pe))
PY
  [[ ! -e "$PREPARED_PATH" && ! -L "$PREPARED_PATH" ]] || { echo CELIKOM_MUSIC_PREPARED_BATCH_ALREADY_EXISTS; exit 66; }
  chown www-data:www-data "$stage/candidates.json"
  chmod 600 "$stage/candidates.json"
  runuser -u www-data -- php "$stage/prepare.php" "$APP" "$stage" "$MODE" | tee "$stage/prepare-output.json"
  if [[ "$MODE" == "PREPARE_AVAILABLE" ]]; then
    python3 - "$stage/prepare-output.json" "$EXPECTED_AVAILABLE" <<'PY'
import json,sys
p=json.load(open(sys.argv[1],encoding="utf-8"));n=p.get("target_pending");expected=int(sys.argv[2])
if p.get("status")!="PREPARED" or not isinstance(n,int) or n!=expected or n<1 or n>100 or p.get("selected_count")!=n or len(p.get("selected",[]))!=n or p.get("writes")!=0:
 raise SystemExit("CELIKOM_MUSIC_AVAILABLE_CANDIDATE_PREFLIGHT_FAILED")
print("CELIKOM_MUSIC_AVAILABLE_CANDIDATES_VERIFIED",n,"rejected",p["rejected_count"])
PY
  else
    python3 - "$stage/prepare-output.json" <<'PY'
import json,sys
p=json.load(open(sys.argv[1],encoding="utf-8"))
if p.get("status")!="PREPARED" or p.get("target_pending")!=200 or p.get("selected_count")!=200 or len(p.get("selected",[]))!=200 or p.get("writes")!=0:
 raise SystemExit("CELIKOM_MUSIC_200_CANDIDATE_PREFLIGHT_FAILED")
print("CELIKOM_MUSIC_200_CANDIDATES_VERIFIED",p["selected_count"],"rejected",p["rejected_count"])
PY
  fi
  python3 - "$LEDGER_DIR" "$stage/candidates.json" "$stage/prepare-output.json" "$PREPARED_PATH" "$MANIFEST_COMMIT" <<'PY'
import json,sys,os,tempfile
ledger,manifest_path,prep_path,prepared_path,manifest_commit=sys.argv[1:]
m=json.load(open(manifest_path,encoding="utf-8"));p=json.load(open(prep_path,encoding="utf-8"))
ep=os.path.join(ledger,"exceptions.json");bp=os.path.join(ledger,"batches.json")
ex=json.load(open(ep,encoding="utf-8"));history=json.load(open(bp,encoding="utf-8"))
if not isinstance(ex.get("entries"),list) or not isinstance(history,list): raise SystemExit("CELIKOM_MUSIC_LEDGER_SCHEMA_INVALID")
if os.path.exists(prepared_path) or os.path.islink(prepared_path): raise SystemExit("CELIKOM_MUSIC_PREPARED_BATCH_ALREADY_EXISTS")
known={str(x.get("track_id")) for x in ex["entries"]}
by_id={str(x.get("id")):x for x in m["candidates"]}
added=0
for r in p.get("rejected",[]):
 tid=str(r.get("id",""))
 if not tid or tid in known: continue
 c=by_id.get(tid,{})
 ex["entries"].append({"track_id":tid,"artist":r.get("artist") or c.get("artist",""),"title":r.get("title") or c.get("title",""),"reason":r.get("reason","unknown"),"other_id":r.get("other_id"),"source_repo":r.get("repo") or c.get("repo",""),"yandex_url":"https://music.yandex.ru/track/"+tid})
 known.add(tid);added+=1
logical_no=max([int(x.get("logical_batch_no",x.get("batch_no",0))) for x in history],default=0)+1
prepared={"schema":1,"status":"READY","logical_batch_no":logical_no,"manifest_commit":manifest_commit,"source_commit":m["source_commit"],"target_pending":p["target_pending"],"candidates":m["candidates"],"selected":p["selected"],"rejected":p.get("rejected",[]),"completed_subbatches":[]}
def save(path,obj):
 fd,tmp=tempfile.mkstemp(prefix=".ledger-",dir=ledger)
 with os.fdopen(fd,"w",encoding="utf-8") as f: json.dump(obj,f,ensure_ascii=False,separators=(",",":"))
 os.chmod(tmp,0o600);os.replace(tmp,path)
save(ep,ex);save(prepared_path,prepared)
print("CELIKOM_MUSIC_PREPARED_LEDGER",json.dumps({"logical_batch_no":logical_no,"selected":len(prepared["selected"]),"rejected":len(prepared["rejected"]),"new_exceptions":added,"exceptions_total":len(ex["entries"])},separators=(",",":")))
PY
  echo CELIKOM_MUSIC_PREPARE_ONLY_COMPLETE_NO_IMPORT
  exit 0
fi

[[ -f "$PREPARED_PATH" && ! -L "$PREPARED_PATH" ]] || { echo CELIKOM_MUSIC_PREPARED_BATCH_MISSING; exit 67; }
cp "$PREPARED_PATH" "$stage/prepared.json"
python3 - "$stage/prepared.json" "$stage/selected.json" "$stage/candidates.json" "$stage/prepare-output.json" "$stage/fetch-list.tsv" "$MODE" "$LEDGER_DIR/batches.json" "$EXPECTED_AVAILABLE" <<'PY'
import json,sys,re
prepared_path,selected_path,candidates_path,prep_path,fetch_path,mode,batches_path,expected_raw=sys.argv[1:]
p=json.load(open(prepared_path,encoding="utf-8"));history=json.load(open(batches_path,encoding="utf-8"))
target=p.get("target_pending");all_selected=p.get("selected",[])
expected_available=int(expected_raw) if expected_raw else None
if p.get("schema")!=1 or p.get("status") not in ("READY","SUBBATCH1_VERIFIED") or not isinstance(target,int) or target<1 or target>200 or not isinstance(all_selected,list) or len(all_selected)!=target:
 raise SystemExit("CELIKOM_MUSIC_PREPARED_BATCH_INVALID")
logical=int(p.get("logical_batch_no",0));completed=p.get("completed_subbatches",[])
if mode=="IMPORT_1":
 if target!=200 or p.get("status")!="READY" or completed!=[]: raise SystemExit("CELIKOM_MUSIC_SUBBATCH1_ALREADY_COMPLETED")
 if any(int(x.get("logical_batch_no",-1))==logical for x in history): raise SystemExit("CELIKOM_MUSIC_SUBBATCH1_HISTORY_ALREADY_EXISTS")
 batch=all_selected[:100];subbatch=1
elif mode=="IMPORT_2":
 if target!=200 or p.get("status")!="SUBBATCH1_VERIFIED" or completed!=[1]: raise SystemExit("CELIKOM_MUSIC_SUBBATCH1_NOT_VERIFIED")
 if not history or int(history[-1].get("logical_batch_no",-1))!=logical or int(history[-1].get("subbatch_no",0))!=1 or int(history[-1].get("imported_count",0))!=100 or history[-1].get("logical_batch_complete") is not False:
  raise SystemExit("CELIKOM_MUSIC_SUBBATCH2_SEQUENCE_REFUSED")
 batch=all_selected[100:200];subbatch=2
elif mode=="IMPORT_AVAILABLE":
 if target>100 or target!=expected_available or p.get("status")!="READY" or completed!=[]: raise SystemExit("CELIKOM_MUSIC_AVAILABLE_BATCH_STATE_REFUSED")
 if any(int(x.get("logical_batch_no",-1))==logical for x in history): raise SystemExit("CELIKOM_MUSIC_AVAILABLE_BATCH_HISTORY_EXISTS")
 batch=all_selected;subbatch=1
else: raise SystemExit("CELIKOM_MUSIC_IMPORT_MODE_INVALID")
expected_count=target if mode=="IMPORT_AVAILABLE" else 100
if len(batch)!=expected_count: raise SystemExit("CELIKOM_MUSIC_IMPORT_SUBBATCH_SIZE_REFUSED")
source_by_id={str(c.get("id")):c for c in p.get("candidates",[])}
enriched=[];ids=set();names=set()
for c in batch:
 tid=str(c.get("id",""))
 if not re.fullmatch(r"[1-9][0-9]{0,19}",tid) or tid in ids: raise SystemExit("CELIKOM_MUSIC_IMPORT_TRACK_ID_INVALID")
 source=source_by_id.get(tid)
 if not source or source.get("artist")!=c.get("artist") or source.get("title")!=c.get("title") or source.get("repo")!=c.get("repo"):
  raise SystemExit("CELIKOM_MUSIC_PREPARED_SOURCE_METADATA_MISMATCH")
 repo=str(source.get("repo",""));commit=str(source.get("repo_commit",""));blob=str(source.get("blob",""));size=source.get("size");duration=source.get("duration_ms")
 if not re.fullmatch(r"FkCensorData_(0[1-9]|1[0-7])",repo) or not re.fullmatch(r"[a-f0-9]{40}",commit) or not re.fullmatch(r"[a-f0-9]{40}",blob):
  raise SystemExit("CELIKOM_MUSIC_PREPARED_SOURCE_REF_INVALID")
 if not isinstance(size,int) or size<1024 or size>25000000:
  raise SystemExit("CELIKOM_MUSIC_PREPARED_SOURCE_SIZE_INVALID")
 if duration is not None and (not isinstance(duration,int) or duration<1000 or duration>1800000):
  raise SystemExit("CELIKOM_MUSIC_PREPARED_SOURCE_DURATION_INVALID")
 key=c["artist"].strip().casefold()+"|"+c["title"].strip().casefold()
 if key in names: raise SystemExit("CELIKOM_MUSIC_IMPORT_NAME_DUPLICATE")
 item=dict(c);item.update({"repo_commit":commit,"blob":blob,"size":size,"source_duration_ms":duration})
 enriched.append(item);ids.add(tid);names.add(key)
batch=enriched
selected={"schema":1,"source_commit":p["source_commit"],"target_pending":len(batch),"selected":batch}
json.dump(selected,open(selected_path,"w",encoding="utf-8"),ensure_ascii=False,separators=(",",":"))
json.dump({"schema":1,"source_commit":p["source_commit"],"target_pending":target,"candidates":p["candidates"]},open(candidates_path,"w",encoding="utf-8"),ensure_ascii=False,separators=(",",":"))
json.dump({"status":"PREPARED","scanned":len(p["candidates"]),"eligible_count":len(p["selected"]),"target_pending":target,"selected_count":len(p["selected"]),"rejected_count":len(p.get("rejected",[])),"selected":p["selected"],"rejected":p.get("rejected",[]),"writes":0},open(prep_path,"w",encoding="utf-8"),ensure_ascii=False,separators=(",",":"))
with open(fetch_path,"w",encoding="utf-8") as f:
 for c in batch: f.write("\t".join([str(c["id"]),str(c["repo"]),str(c["repo_commit"])])+"\n")
print("CELIKOM_MUSIC_IMPORT_SUBBATCH_READY",subbatch,len(batch),"logical_batch",logical)
PY

while IFS=$'\t' read -r id repo repo_commit; do
  [[ "$id" =~ ^[1-9][0-9]{0,19}$ && "$repo" =~ ^FkCensorData_(0[1-9]|1[0-7])$ && "$repo_commit" =~ ^[a-f0-9]{40}$ ]]
  fetch_raw "https://raw.githubusercontent.com/fcensor-data/$repo/$repo_commit/tracks/$id" "$stage/$id.mp3"
  [[ -f "$stage/$id.mp3" && ! -L "$stage/$id.mp3" ]]
done < "$stage/fetch-list.tsv"


python3 - "$stage/selected.json" "$stage" <<'PY'
import json,sys,hashlib,os,re
selected_path,stage=sys.argv[1:]
data=json.load(open(selected_path,encoding="utf-8"))
for entry in data.get("selected",[]):
 tid=str(entry.get("id",""));path=os.path.join(stage,tid+".mp3")
 if not re.fullmatch(r"[1-9][0-9]{0,19}",tid) or os.path.islink(path) or not os.path.isfile(path):
  raise SystemExit("CELIKOM_MUSIC_FETCHED_AUDIO_FILE_INVALID")
 if os.path.getsize(path)!=entry.get("size"):
  raise SystemExit("CELIKOM_MUSIC_FETCHED_AUDIO_SIZE_MISMATCH")
 h=hashlib.sha256()
 with open(path,"rb") as f:
  for chunk in iter(lambda:f.read(1024*1024),b""): h.update(chunk)
 entry["sha256"]=h.hexdigest()
 if not re.fullmatch(r"[a-f0-9]{64}",entry["sha256"]): raise SystemExit("CELIKOM_MUSIC_FETCHED_AUDIO_SHA_INVALID")
with open(selected_path,"w",encoding="utf-8") as f:
 json.dump(data,f,ensure_ascii=False,separators=(",",":"))
print("CELIKOM_MUSIC_FETCHED_AUDIO_SHA256_READY",len(data.get("selected",[])))
PY

chown -R www-data:www-data "$stage"
chmod 600 "$stage/selected.json" "$stage/candidates.json" "$stage/prepare-output.json" "$stage/import.php" "$stage/verify.php"
chmod 600 "$stage"/*.mp3
runuser -u www-data -- env CELIKOM_BLUR_DRY_RUN=1 php "$stage/import.php" "$APP" "$stage" | tee "$stage/dry-run.json"
python3 - "$stage/dry-run.json" "$stage/selected.json" <<'PY'
import json,sys
j=json.load(open(sys.argv[1],encoding="utf-8"));n=len(json.load(open(sys.argv[2],encoding="utf-8")).get("selected",[]))
if j.get("status")!="DRY_RUN_PASS" or j.get("possible_new")!=n or j.get("verified_files")!=n or j.get("writes")!=0 or j.get("approved")!=0 or j.get("active")!=0:
 raise SystemExit("CELIKOM_MUSIC_DRY_RUN_REFUSED")
print("CELIKOM_MUSIC_DRY_RUN_OK",n)
PY
runuser -u www-data -- php "$stage/import.php" "$APP" "$stage" | tee "$stage/import-result.json"
python3 - "$stage/import-result.json" "$stage/selected.json" <<'PY'
import json,sys
j=json.load(open(sys.argv[1],encoding="utf-8"));n=len(json.load(open(sys.argv[2],encoding="utf-8")).get("selected",[]))
if j.get("status")!="PASS" or j.get("requested")!=n or j.get("new_pending")!=n or j.get("approved")!=0 or j.get("active")!=0 or j.get("rights_confirmed") is not False:
 raise SystemExit("CELIKOM_MUSIC_IMPORT_RESULT_REFUSED")
print("CELIKOM_MUSIC_IMPORT_COMMITTED",n,"pending")
PY
python3 - "$stage/selected.json" "$stage/import-result.json" "$stage/expected.json" <<'PY'
import json,sys
s=json.load(open(sys.argv[1],encoding="utf-8"));i=json.load(open(sys.argv[2],encoding="utf-8"))
by_id={str(x["id"]):int(x["replacement_id"]) for x in i.get("records",[])}
expected=[]
for x in s.get("selected",[]):
 tid=str(x["id"])
 if tid not in by_id: raise SystemExit("CELIKOM_MUSIC_IMPORT_RECORD_MISSING")
 expected.append({"track_id":tid,"replacement_id":by_id[tid],"artist":x["artist"],"title":x["title"]})
if len(expected)!=len(s.get("selected",[])): raise SystemExit("CELIKOM_MUSIC_EXPECTED_COUNT_MISMATCH")
json.dump(expected,open(sys.argv[3],"w",encoding="utf-8"),ensure_ascii=False,separators=(",",":"))
PY
chown www-data:www-data "$stage/expected.json"
chmod 600 "$stage/expected.json"
runuser -u www-data -- php "$stage/verify.php" "$APP" "$stage/expected.json" | tee "$stage/verify-result.json"
python3 - "$stage/verify-result.json" "$stage/selected.json" <<'PY'
import json,sys
v=json.load(open(sys.argv[1],encoding="utf-8"));n=len(json.load(open(sys.argv[2],encoding="utf-8")).get("selected",[]))
if v.get("status")!="LIVE_PENDING_VERIFIED" or v.get("pending_count")!=n or v.get("files_verified")!=n or not v.get("pass") or v.get("active_count")!=0 or v.get("writes")!=0:
 raise SystemExit("CELIKOM_MUSIC_LIVE_VERIFY_FAILED")
print("CELIKOM_MUSIC_VERIFICATION_OK",n)
PY
python3 - "$LEDGER_DIR" "$PREPARED_PATH" "$stage/selected.json" "$stage/import-result.json" "$MODE" <<'PY'
import json,sys,os,tempfile
ledger,prepared_path,selected_path,import_path,mode=sys.argv[1:]
prepared=json.load(open(prepared_path,encoding="utf-8"));selected=json.load(open(selected_path,encoding="utf-8"));imp=json.load(open(import_path,encoding="utf-8"))
ep=os.path.join(ledger,"exceptions.json");bp=os.path.join(ledger,"batches.json");rp=os.path.join(ledger,"remaining.json")
ex=json.load(open(ep,encoding="utf-8"));history=json.load(open(bp,encoding="utf-8"))
if not isinstance(ex.get("entries"),list) or not isinstance(history,list): raise SystemExit("CELIKOM_MUSIC_LEDGER_SCHEMA_INVALID")
logical_no=int(prepared["logical_batch_no"]);target=int(prepared.get("target_pending",0))
if mode=="IMPORT_1":
 subbatch_no=1
 if target!=200 or prepared.get("completed_subbatches")!=[] or any(int(x.get("logical_batch_no",-1))==logical_no for x in history):
  raise SystemExit("CELIKOM_MUSIC_SUBBATCH1_LEDGER_STATE_REFUSED")
 prior_total=0;logical_target=200
elif mode=="IMPORT_2":
 subbatch_no=2
 if target!=200 or prepared.get("completed_subbatches")!=[1] or not history or int(history[-1].get("logical_batch_no",-1))!=logical_no or int(history[-1].get("subbatch_no",0))!=1:
  raise SystemExit("CELIKOM_MUSIC_SUBBATCH2_LEDGER_STATE_REFUSED")
 prior_total=sum(int(x.get("imported_count",0)) for x in history if int(x.get("logical_batch_no",-1))==logical_no);logical_target=200
elif mode=="IMPORT_AVAILABLE":
 subbatch_no=1
 if target<1 or target>100 or prepared.get("completed_subbatches")!=[] or any(int(x.get("logical_batch_no",-1))==logical_no for x in history):
  raise SystemExit("CELIKOM_MUSIC_AVAILABLE_LEDGER_STATE_REFUSED")
 prior_total=0;logical_target=target
else: raise SystemExit("CELIKOM_MUSIC_LEDGER_MODE_INVALID")
selected_ids={str(x.get("id")) for x in selected.get("selected",[])}
expected_count=target if mode=="IMPORT_AVAILABLE" else 100
if len(selected_ids)!=expected_count: raise SystemExit("CELIKOM_MUSIC_LEDGER_IMPORT_COUNT_INVALID")
known={str(x.get("track_id")) for x in ex["entries"]}
by_id={str(x.get("id")):x for x in prepared.get("candidates",[])}
added=0
for r in prepared.get("rejected",[]):
 tid=str(r.get("id",""))
 if not tid or tid in known: continue
 c=by_id.get(tid,{})
 ex["entries"].append({"track_id":tid,"artist":r.get("artist") or c.get("artist",""),"title":r.get("title") or c.get("title",""),"reason":r.get("reason","unknown"),"other_id":r.get("other_id"),"source_repo":r.get("repo") or c.get("repo",""),"yandex_url":"https://music.yandex.ru/track/"+tid})
 known.add(tid);added+=1
logical_total=prior_total+len(selected_ids);logical_complete=logical_total>=logical_target
records=imp.get("records",[])
already={str(tid) for b in history for tid in b.get("track_ids",[])}
already.update(selected_ids)
rejected_ids={str(x.get("id")) for x in prepared.get("rejected",[]) if x.get("id") is not None}
remaining=[x for x in prepared.get("candidates",[]) if str(x.get("id")) not in already and str(x.get("id")) not in rejected_ids]
remaining_obj={"schema":1,"source_commit":prepared["source_commit"],"target_pending":200,"candidates":remaining}
history.append({"batch_no":len(history)+1,"logical_batch_no":logical_no,"subbatch_no":subbatch_no,"logical_batch_target":logical_target,"logical_batch_imported_total":logical_total,"logical_batch_complete":logical_complete,"imported_count":len(selected_ids),"track_ids":sorted(selected_ids),"replacement_ids":[int(x["replacement_id"]) for x in records],"new_exceptions":added,"exceptions_total":len(ex["entries"]),"remaining_count":len(remaining)})
completed=prepared.get("completed_subbatches",[])
if subbatch_no not in completed: completed.append(subbatch_no)
prepared["completed_subbatches"]=completed
prepared["status"]="COMPLETE" if logical_complete else "SUBBATCH1_VERIFIED"
def save(path,obj):
 fd,tmp=tempfile.mkstemp(prefix=".ledger-",dir=ledger)
 with os.fdopen(fd,"w",encoding="utf-8") as f: json.dump(obj,f,ensure_ascii=False,separators=(",",":"))
 os.chmod(tmp,0o600);os.replace(tmp,path)
save(ep,ex);save(rp,remaining_obj);save(bp,history);save(prepared_path,prepared)
print("CELIKOM_MUSIC_LEDGER_UPDATE",json.dumps({"batch_no":history[-1]["batch_no"],"logical_batch_no":logical_no,"subbatch_no":subbatch_no,"imported":len(selected_ids),"new_exceptions":added,"exceptions_total":len(ex["entries"]),"remaining":len(remaining),"logical_total":logical_total,"logical_complete":logical_complete},separators=(",",":")))
PY
echo CELIKOM_MUSIC_SUBBATCH_IMPORTED_VERIFIED_LEDGER_UPDATED
\t' read -r id repo repo_commit; do
  [[ "$id" =~ ^[1-9][0-9]{0,19}$ && "$repo" =~ ^FkCensorData_(0[1-9]|1[0-7])$ && "$repo_commit" =~ ^[a-f0-9]{40}$ ]]
  fetch_raw "https://raw.githubusercontent.com/fcensor-data/$repo/$repo_commit/tracks/$id" "$stage/$id.mp3"
  [[ -f "$stage/$id.mp3" && ! -L "$stage/$id.mp3" ]]
done < "$stage/fetch-list.tsv"

chown -R www-data:www-data "$stage"
chmod 600 "$stage/selected.json" "$stage/candidates.json" "$stage/prepare-output.json" "$stage/import.php" "$stage/verify.php"
chmod 600 "$stage"/*.mp3
runuser -u www-data -- env CELIKOM_BLUR_DRY_RUN=1 php "$stage/import.php" "$APP" "$stage" | tee "$stage/dry-run.json"
python3 - "$stage/dry-run.json" "$stage/selected.json" <<'PY'
import json,sys
j=json.load(open(sys.argv[1],encoding="utf-8"));n=len(json.load(open(sys.argv[2],encoding="utf-8")).get("selected",[]))
if j.get("status")!="DRY_RUN_PASS" or j.get("possible_new")!=n or j.get("verified_files")!=n or j.get("writes")!=0 or j.get("approved")!=0 or j.get("active")!=0:
 raise SystemExit("CELIKOM_MUSIC_DRY_RUN_REFUSED")
print("CELIKOM_MUSIC_DRY_RUN_OK",n)
PY
runuser -u www-data -- php "$stage/import.php" "$APP" "$stage" | tee "$stage/import-result.json"
python3 - "$stage/import-result.json" "$stage/selected.json" <<'PY'
import json,sys
j=json.load(open(sys.argv[1],encoding="utf-8"));n=len(json.load(open(sys.argv[2],encoding="utf-8")).get("selected",[]))
if j.get("status")!="PASS" or j.get("requested")!=n or j.get("new_pending")!=n or j.get("approved")!=0 or j.get("active")!=0 or j.get("rights_confirmed") is not False:
 raise SystemExit("CELIKOM_MUSIC_IMPORT_RESULT_REFUSED")
print("CELIKOM_MUSIC_IMPORT_COMMITTED",n,"pending")
PY
python3 - "$stage/selected.json" "$stage/import-result.json" "$stage/expected.json" <<'PY'
import json,sys
s=json.load(open(sys.argv[1],encoding="utf-8"));i=json.load(open(sys.argv[2],encoding="utf-8"))
by_id={str(x["id"]):int(x["replacement_id"]) for x in i.get("records",[])}
expected=[]
for x in s.get("selected",[]):
 tid=str(x["id"])
 if tid not in by_id: raise SystemExit("CELIKOM_MUSIC_IMPORT_RECORD_MISSING")
 expected.append({"track_id":tid,"replacement_id":by_id[tid],"artist":x["artist"],"title":x["title"]})
if len(expected)!=len(s.get("selected",[])): raise SystemExit("CELIKOM_MUSIC_EXPECTED_COUNT_MISMATCH")
json.dump(expected,open(sys.argv[3],"w",encoding="utf-8"),ensure_ascii=False,separators=(",",":"))
PY
chown www-data:www-data "$stage/expected.json"
chmod 600 "$stage/expected.json"
runuser -u www-data -- php "$stage/verify.php" "$APP" "$stage/expected.json" | tee "$stage/verify-result.json"
python3 - "$stage/verify-result.json" "$stage/selected.json" <<'PY'
import json,sys
v=json.load(open(sys.argv[1],encoding="utf-8"));n=len(json.load(open(sys.argv[2],encoding="utf-8")).get("selected",[]))
if v.get("status")!="LIVE_PENDING_VERIFIED" or v.get("pending_count")!=n or v.get("files_verified")!=n or not v.get("pass") or v.get("active_count")!=0 or v.get("writes")!=0:
 raise SystemExit("CELIKOM_MUSIC_LIVE_VERIFY_FAILED")
print("CELIKOM_MUSIC_VERIFICATION_OK",n)
PY
python3 - "$LEDGER_DIR" "$PREPARED_PATH" "$stage/selected.json" "$stage/import-result.json" "$MODE" <<'PY'
import json,sys,os,tempfile
ledger,prepared_path,selected_path,import_path,mode=sys.argv[1:]
prepared=json.load(open(prepared_path,encoding="utf-8"));selected=json.load(open(selected_path,encoding="utf-8"));imp=json.load(open(import_path,encoding="utf-8"))
ep=os.path.join(ledger,"exceptions.json");bp=os.path.join(ledger,"batches.json");rp=os.path.join(ledger,"remaining.json")
ex=json.load(open(ep,encoding="utf-8"));history=json.load(open(bp,encoding="utf-8"))
if not isinstance(ex.get("entries"),list) or not isinstance(history,list): raise SystemExit("CELIKOM_MUSIC_LEDGER_SCHEMA_INVALID")
logical_no=int(prepared["logical_batch_no"]);target=int(prepared.get("target_pending",0))
if mode=="IMPORT_1":
 subbatch_no=1
 if target!=200 or prepared.get("completed_subbatches")!=[] or any(int(x.get("logical_batch_no",-1))==logical_no for x in history):
  raise SystemExit("CELIKOM_MUSIC_SUBBATCH1_LEDGER_STATE_REFUSED")
 prior_total=0;logical_target=200
elif mode=="IMPORT_2":
 subbatch_no=2
 if target!=200 or prepared.get("completed_subbatches")!=[1] or not history or int(history[-1].get("logical_batch_no",-1))!=logical_no or int(history[-1].get("subbatch_no",0))!=1:
  raise SystemExit("CELIKOM_MUSIC_SUBBATCH2_LEDGER_STATE_REFUSED")
 prior_total=sum(int(x.get("imported_count",0)) for x in history if int(x.get("logical_batch_no",-1))==logical_no);logical_target=200
elif mode=="IMPORT_AVAILABLE":
 subbatch_no=1
 if target<1 or target>100 or prepared.get("completed_subbatches")!=[] or any(int(x.get("logical_batch_no",-1))==logical_no for x in history):
  raise SystemExit("CELIKOM_MUSIC_AVAILABLE_LEDGER_STATE_REFUSED")
 prior_total=0;logical_target=target
else: raise SystemExit("CELIKOM_MUSIC_LEDGER_MODE_INVALID")
selected_ids={str(x.get("id")) for x in selected.get("selected",[])}
expected_count=target if mode=="IMPORT_AVAILABLE" else 100
if len(selected_ids)!=expected_count: raise SystemExit("CELIKOM_MUSIC_LEDGER_IMPORT_COUNT_INVALID")
known={str(x.get("track_id")) for x in ex["entries"]}
by_id={str(x.get("id")):x for x in prepared.get("candidates",[])}
added=0
for r in prepared.get("rejected",[]):
 tid=str(r.get("id",""))
 if not tid or tid in known: continue
 c=by_id.get(tid,{})
 ex["entries"].append({"track_id":tid,"artist":r.get("artist") or c.get("artist",""),"title":r.get("title") or c.get("title",""),"reason":r.get("reason","unknown"),"other_id":r.get("other_id"),"source_repo":r.get("repo") or c.get("repo",""),"yandex_url":"https://music.yandex.ru/track/"+tid})
 known.add(tid);added+=1
logical_total=prior_total+len(selected_ids);logical_complete=logical_total>=logical_target
records=imp.get("records",[])
already={str(tid) for b in history for tid in b.get("track_ids",[])}
already.update(selected_ids)
rejected_ids={str(x.get("id")) for x in prepared.get("rejected",[]) if x.get("id") is not None}
remaining=[x for x in prepared.get("candidates",[]) if str(x.get("id")) not in already and str(x.get("id")) not in rejected_ids]
remaining_obj={"schema":1,"source_commit":prepared["source_commit"],"target_pending":200,"candidates":remaining}
history.append({"batch_no":len(history)+1,"logical_batch_no":logical_no,"subbatch_no":subbatch_no,"logical_batch_target":logical_target,"logical_batch_imported_total":logical_total,"logical_batch_complete":logical_complete,"imported_count":len(selected_ids),"track_ids":sorted(selected_ids),"replacement_ids":[int(x["replacement_id"]) for x in records],"new_exceptions":added,"exceptions_total":len(ex["entries"]),"remaining_count":len(remaining)})
completed=prepared.get("completed_subbatches",[])
if subbatch_no not in completed: completed.append(subbatch_no)
prepared["completed_subbatches"]=completed
prepared["status"]="COMPLETE" if logical_complete else "SUBBATCH1_VERIFIED"
def save(path,obj):
 fd,tmp=tempfile.mkstemp(prefix=".ledger-",dir=ledger)
 with os.fdopen(fd,"w",encoding="utf-8") as f: json.dump(obj,f,ensure_ascii=False,separators=(",",":"))
 os.chmod(tmp,0o600);os.replace(tmp,path)
save(ep,ex);save(rp,remaining_obj);save(bp,history);save(prepared_path,prepared)
print("CELIKOM_MUSIC_LEDGER_UPDATE",json.dumps({"batch_no":history[-1]["batch_no"],"logical_batch_no":logical_no,"subbatch_no":subbatch_no,"imported":len(selected_ids),"new_exceptions":added,"exceptions_total":len(ex["entries"]),"remaining":len(remaining),"logical_total":logical_total,"logical_complete":logical_complete},separators=(",",":")))
PY
echo CELIKOM_MUSIC_SUBBATCH_IMPORTED_VERIFIED_LEDGER_UPDATED
