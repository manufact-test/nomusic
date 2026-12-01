#!/bin/bash
# CELIKOM 200-song logical batch import in verified 100-song subbatches.
set -Eeuo pipefail
umask 077
export PATH=/usr/sbin:/usr/bin:/sbin:/bin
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
echo "CELIKOM_MUSIC_PREFLIGHT ", json_encode([
    "database" => $db,
    "storage_path" => $resolved,
    "storage_free_bytes" => $free,
    "counts" => $counts
], JSON_UNESCAPED_SLASHES | JSON_THROW_ON_ERROR), PHP_EOL;
' "$APP"

echo CELIKOM_MUSIC_READ_ONLY_PREFLIGHT_OK

# Read-only test of raw GitHub access without DNS (GitHub raw IPv4 anycast addresses).
command -v curl >/dev/null
ok=0
for ip in 185.199.108.133 185.199.109.133 185.199.110.133 185.199.111.133; do
  if curl --silent --show-error --fail --head --connect-timeout 5 --max-time 12 \
    --resolve "raw.githubusercontent.com:443:$ip" \
    "https://raw.githubusercontent.com/fcensor-data/FkCensorData_17/27b99b93dc26bdd2907ebd9e1f927f53a6db2535/tracks/90199336" >/dev/null; then
    echo "CELIKOM_MUSIC_RAW_GITHUB_DIRECT_IP_OK=$ip"
    runuser -u www-data -- curl --silent --show-error --fail --head --connect-timeout 5 --max-time 12 \
      --resolve "raw.githubusercontent.com:443:$ip" \
      "https://raw.githubusercontent.com/fcensor-data/FkCensorData_17/27b99b93dc26bdd2907ebd9e1f927f53a6db2535/tracks/90199336" | grep -Ei "^(HTTP/|Content-Length:|Content-Type:)" || true
    echo CELIKOM_MUSIC_AUDIO_SOURCE_HEAD_OK
    ok=1
    break
  fi
done
if [[ "$ok" != 1 ]]; then
  echo CELIKOM_MUSIC_RAW_GITHUB_DIRECT_IP_FAILED
  exit 26
fi
echo CELIKOM_MUSIC_SOURCE_NETWORK_READONLY_OK

LEDGER_DIR=/srv/celikom/data/celikom-music-import-ledger
[[ ! -L "$LEDGER_DIR" ]] || { echo CELIKOM_MUSIC_LEDGER_SYMLINK_REFUSED; exit 64; }
install -d -m 700 "$LEDGER_DIR"
chmod 700 "$LEDGER_DIR"
[[ "$(realpath "$LEDGER_DIR")" == "$LEDGER_DIR" ]] || { echo CELIKOM_MUSIC_LEDGER_PATH_REFUSED; exit 64; }
for ledger_file in exceptions.json batches.json remaining.json initialized.flag; do
  [[ -f "$LEDGER_DIR/$ledger_file" && ! -L "$LEDGER_DIR/$ledger_file" ]] || {
    echo "CELIKOM_MUSIC_LEDGER_FILE_MISSING_REFUSED=$ledger_file"
    exit 65
  }
done
stage=$(mktemp -d /srv/celikom/data/.celikom-music-200.XXXXXXXX)
trap 'rm -rf -- "$stage"' EXIT
chown www-data:www-data "$stage"
chmod 700 "$stage"
candidate_manifest_commit="12716dfbf86d3581fe45f1822af0e89eb5612fd7"
candidate_manifest_base="https://raw.githubusercontent.com/manufact-test/nomusic/${candidate_manifest_commit}/.github/deploy"
fetch_candidate_manifest() {
  local name="$1" dest="$2" ip
  for ip in 185.199.108.133 185.199.109.133 185.199.110.133 185.199.111.133; do
    if curl --fail --silent --show-error --location --retry 1 --connect-timeout 10 --max-time 60 \
      --resolve "raw.githubusercontent.com:443:${ip}" "${candidate_manifest_base}/${name}" -o "$dest"; then
      return 0
    fi
  done
  echo "CELIKOM_MUSIC_EXTENSION_MANIFEST_DOWNLOAD_FAILED=${name}"
  return 1
}
fetch_candidate_manifest "celikom-music-candidates-20261201-part1.json" "$stage/extension-part1.json"
fetch_candidate_manifest "celikom-music-candidates-20261201-part2.json" "$stage/extension-part2.json"
fetch_candidate_manifest "celikom-music-candidates-20261201-part3.json" "$stage/extension-part3.json"
cp "$LEDGER_DIR/remaining.json" "$stage/candidates.json"
python3 - "$stage/candidates.json" "$stage/extension-part1.json" "$stage/extension-part2.json" "$stage/extension-part3.json" "$LEDGER_DIR/exceptions.json" "$LEDGER_DIR/batches.json" <<'PY'
import json,sys,re,hashlib
candidate_path,*rest=sys.argv[1:]
manifest_paths=rest[:3]
exceptions_path,batches_path=rest[3:]
expected_blobs=["ba7a740d71020ebbcf87e847c55cbf73de386f97","bae3a8bf3cb22bf21d3ef6ae6d45efcc800df074","0c7d75ac221d30820c2064a20de9a47e9caed89f"]
source_commit="4d6de8b9906773210bbbc84eb12701a3750698ca"
m=json.load(open(candidate_path,encoding="utf-8"))
ex=json.load(open(exceptions_path,encoding="utf-8"))
history=json.load(open(batches_path,encoding="utf-8"))
if m.get("source_commit")!=source_commit or not isinstance(m.get("candidates"),list):
    raise SystemExit("CELIKOM_MUSIC_LEDGER_MANIFEST_INVALID")
if not isinstance(ex.get("entries"),list) or not isinstance(history,list):
    raise SystemExit("CELIKOM_MUSIC_LEDGER_HISTORY_INVALID")
extension=[]
extension_ids=set()
for path,expected in zip(manifest_paths,expected_blobs):
    data=open(path,"rb").read()
    actual=hashlib.sha1(b"blob "+str(len(data)).encode("ascii")+b"\0"+data).hexdigest()
    if actual!=expected:
        raise SystemExit("CELIKOM_MUSIC_EXTENSION_MANIFEST_HASH_MISMATCH")
    part=json.loads(data.decode("utf-8"))
    if part.get("schema")!=1 or part.get("source_metadata_commit")!=source_commit or not isinstance(part.get("candidates"),list) or len(part["candidates"])!=100:
        raise SystemExit("CELIKOM_MUSIC_EXTENSION_MANIFEST_SCHEMA_INVALID")
    for c in part["candidates"]:
        tid=str(c.get("id",""))
        if not re.fullmatch(r"[1-9][0-9]{0,19}",tid) or tid in extension_ids:
            raise SystemExit("CELIKOM_MUSIC_EXTENSION_TRACK_ID_INVALID_OR_DUPLICATE")
        if not re.fullmatch(r"FkCensorData_1[1-7]",str(c.get("repo",""))) or not re.fullmatch(r"[a-f0-9]{40}",str(c.get("repo_commit",""))) or not re.fullmatch(r"[a-f0-9]{40}",str(c.get("blob",""))):
            raise SystemExit("CELIKOM_MUSIC_EXTENSION_SOURCE_REF_INVALID")
        if not isinstance(c.get("artist"),str) or not c["artist"] or len(c["artist"])>240 or not isinstance(c.get("title"),str) or not c["title"] or len(c["title"])>240:
            raise SystemExit("CELIKOM_MUSIC_EXTENSION_LABEL_INVALID")
        if not isinstance(c.get("size"),int) or c["size"]<1024 or c["size"]>25000000 or not isinstance(c.get("duration_ms"),int) or c["duration_ms"]<1000 or c["duration_ms"]>1800000:
            raise SystemExit("CELIKOM_MUSIC_EXTENSION_AUDIO_METADATA_INVALID")
        extension_ids.add(tid)
        extension.append(c)
if len(extension)!=300:
    raise SystemExit("CELIKOM_MUSIC_EXTENSION_COUNT_INVALID")
known={str(x.get("id")) for x in m["candidates"]}
known.update(str(x.get("track_id")) for x in ex["entries"] if x.get("track_id") is not None)
for batch in history:
    known.update(str(x) for x in batch.get("track_ids",[]))
added=0
for c in extension:
    tid=str(c["id"])
    if tid in known:
        continue
    m["candidates"].append(c)
    known.add(tid)
    added+=1
if len(m["candidates"])>1000:
    raise SystemExit("CELIKOM_MUSIC_CANDIDATE_POOL_LIMIT")
m["target_pending"]=100
with open(candidate_path,"w",encoding="utf-8") as f:
    json.dump(m,f,ensure_ascii=False,separators=(",",":"))
print("CELIKOM_MUSIC_EXTENSION_MERGE",json.dumps({"source_candidates":len(extension),"added":added,"candidate_pool":len(m["candidates"]),"known_exceptions":len(ex["entries"])},separators=(",",":")))
PY
cat > "$stage/prepare.php" <<'CELIKOM_PREPARE'
<?php
declare(strict_types=1);
if(PHP_SAPI!=='cli'||$argc!==3)exit(2);
ini_set('display_errors','0');
$app=$argv[1];$stage=$argv[2];
if(realpath($stage)!==$stage||is_link($stage)||!preg_match('~^/srv/celikom/data/\\.celikom-music-200\\.[A-Za-z0-9]+$~D',$stage))
 throw new RuntimeException('unsafe_private_staging');
require_once $app.'/bootstrap.php';
$cfg=require $app.'/config/app.php';
if(($cfg['environment']??'')!=='production'||($cfg['storage_driver']??'')!=='local'
 ||realpath((string)$cfg['storage_path'])!== '/srv/celikom/data/candidate-20261124/audio')
 throw new RuntimeException('unexpected_live_configuration');
$manifest=json_decode(file_get_contents($stage.'/candidates.json'),true,512,JSON_THROW_ON_ERROR);
if(($manifest['source_commit']??'')!=='4d6de8b9906773210bbbc84eb12701a3750698ca'
 ||($manifest['target_pending']??null)!==100||!is_array($manifest['candidates']??null)
 ||count($manifest['candidates'])<1||count($manifest['candidates'])>1000)
 throw new RuntimeException('invalid_pinned_candidate_manifest');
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
$eligible=[];$rejected=[];
foreach($manifest['candidates'] as $c){
 $id=(string)$c['id'];$artist=(string)($c['artist']??'');$title=(string)($c['title']??'');
 $name=mb_strtolower(trim($artist).'|'.trim($title),'UTF-8');
 $why='';$other=null;
 if(isset($existingIds[$id]))$why='track_exists';
 elseif(isset($requestIds[$id]))$why='request_exists';
 elseif(isset($tombstoneIds[$id]))$why='previously_removed';
 elseif(isset($catalogueNames[$name])){$why='matching_artist_title_in_catalogue';$other=(string)$catalogueNames[$name];}
 elseif(isset($requestNames[$name])){$why='matching_artist_title_in_request_queue';$other=(string)$requestNames[$name];}
 elseif(isset($tombstoneNames[$name])){$why='matching_artist_title_in_previous_removal';$other=(string)$tombstoneNames[$name];}
 if($why!=='')$rejected[]=['id'=>$id,'artist'=>$artist,'title'=>$title,'reason'=>$why,'other_id'=>$other,'repo'=>(string)($c['repo']??'')];
 else{$eligible[]=$c;}
}
$pdo->rollBack();
$inspector=new \Celikom\Application\Mp3Inspector();
$selected=[];$technical=[];$selectedNames=[];$ips=['185.199.108.133','185.199.109.133','185.199.110.133','185.199.111.133'];
foreach($eligible as $entry){
 if(count($selected)>=100)break;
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
 if(!is_int($sourceDuration)||$sourceDuration<1000||$sourceDuration>1800000){$technical[]=['id'=>$id,'artist'=>$artist,'title'=>$title,'repo'=>$repo,'reason'=>'source_duration_missing_or_invalid'];continue;}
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
 if(abs($duration-$sourceDuration)>1500){
  $technical[]=['id'=>$id,'artist'=>$artist,'title'=>$title,'repo'=>$repo,'reason'=>'source_duration_mismatch'];@unlink($file);continue;
 }
 $sha=hash_file('sha256',$file);
 if(!is_string($sha)||!preg_match('/^[a-f0-9]{64}$/D',$sha)){ $technical[]=['id'=>$id,'artist'=>$artist,'title'=>$title,'repo'=>$repo,'reason'=>'source_sha256_failed'];@unlink($file);continue; }
 $selected[]=['id'=>$id,'artist'=>$artist,'title'=>$title,'size'=>$size,'blob'=>$blob,'duration_ms'=>$duration,
  'source_duration_ms'=>$sourceDuration,'sha256'=>$sha,'repo'=>$repo,'repo_commit'=>$repoCommit];
 $selectedNames[$name]=$id;
}
$rejected=array_merge($rejected,$technical);
$report=['schema'=>1,'source_commit'=>$manifest['source_commit'],'target_pending'=>100,'selected'=>$selected,'rejected'=>$rejected];
file_put_contents($stage.'/selected.json',json_encode($report,JSON_PRETTY_PRINT|JSON_UNESCAPED_UNICODE|JSON_UNESCAPED_SLASHES|JSON_THROW_ON_ERROR)."\n");
$fh=fopen($stage.'/rejected.csv','wb');
fputcsv($fh,['track_id','artist','title','reason','other_id','yandex_url']);
foreach($rejected as $r)fputcsv($fh,[$r['id']??'',$r['artist']??'',$r['title']??'',$r['reason']??'',$r['other_id']??'',isset($r['id'])?'https://music.yandex.ru/track/'.$r['id']:'']);
fclose($fh);
$out=['status'=>count($selected)>0?'PREPARED':'NO_VALID_FILES','scanned'=>count($seenIds),
 'eligible_count'=>count($eligible),'selected_count'=>count($selected),'rejected_count'=>count($rejected),
 'selected'=>array_map(static fn($e)=>['id'=>$e['id'],'artist'=>$e['artist'],'title'=>$e['title'],'repo'=>$e['repo']],$selected),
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
 if(!is_array($entries)||count($entries)<1||count($entries)>100||($manifest['target_pending']??null)!==100
  ||($manifest['source_commit']??'')!=='4d6de8b9906773210bbbc84eb12701a3750698ca')
  throw new RuntimeException('invalid_exact_100_manifest');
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
  if($mime!=='audio/mpeg'||$duration===null||abs($duration-(int)$e['duration_ms'])>1500)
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
 echo json_encode(['status'=>'LIVE100_PENDING_VERIFIED','checked'=>count($expected),'pending_count'=>count($records),'files_verified'=>count($records),'bytes_verified'=>$bytes,'automatic_approvals'=>0,'active_count'=>0,'rights_confirmed_by_import'=>false,'writes'=>0,'issues'=>$issues,'records'=>$records,'pass'=>$pass],JSON_UNESCAPED_UNICODE|JSON_UNESCAPED_SLASHES|JSON_THROW_ON_ERROR),PHP_EOL;
 if(!$pass)exit(1);
}catch(Throwable $e){if($pdo instanceof PDO&&$pdo->inTransaction())$pdo->rollBack();fwrite(STDERR,'LIVE100_AUDIT_REFUSED: '.$e->getMessage().PHP_EOL);exit(2);}
CELIKOM_VERIFY
chown -R www-data:www-data "$stage"
chmod 600 "$stage/candidates.json" "$stage/extension-part1.json" "$stage/extension-part2.json" "$stage/extension-part3.json" "$stage/prepare.php" "$stage/import.php" "$stage/verify.php"
python3 - "$stage/candidates.json" <<'PY'
import json,sys
m=json.load(open(sys.argv[1],encoding="utf-8"))
if m.get("source_commit")!="4d6de8b9906773210bbbc84eb12701a3750698ca" or m.get("target_pending")!=100 or not isinstance(m.get("candidates"),list):
    raise SystemExit("CELIKOM_MUSIC_CANDIDATE_STATE_INVALID")
print("CELIKOM_MUSIC_CANDIDATE_POOL",len(m["candidates"]))
PY
php -l "$stage/prepare.php"
php -l "$stage/import.php"
php -l "$stage/verify.php"
runuser -u www-data -- php "$stage/prepare.php" "$APP" "$stage" | tee "$stage/prepare-output.json"
python3 - "$stage/prepare-output.json" <<'PY'
import json,sys
j=json.load(open(sys.argv[1],encoding="utf-8"))
if j.get("status") not in ("PREPARED","NO_VALID_FILES") or not (0<=j.get("selected_count",-1)<=100) or j.get("writes")!=0:
    raise SystemExit("CELIKOM_MUSIC_PREPARE_REFUSED")
print("CELIKOM_MUSIC_PREPARE_OK",j["selected_count"],"selected",j["rejected_count"],"rejected")
PY
selected_count=$(python3 - "$stage/prepare-output.json" <<'PY'
import json,sys
print(json.load(open(sys.argv[1],encoding="utf-8")).get("selected_count",0))
PY
)
if [[ "$selected_count" == 0 ]]; then
  python3 - "$LEDGER_DIR" "$stage/candidates.json" "$stage/prepare-output.json" <<'PY'
import json,sys,os,tempfile
ledger,manifest_path,prep_path=sys.argv[1:]
m=json.load(open(manifest_path,encoding="utf-8"));p=json.load(open(prep_path,encoding="utf-8"))
ep=os.path.join(ledger,"exceptions.json");ledger_obj=json.load(open(ep,encoding="utf-8"))
known={str(x.get("track_id")) for x in ledger_obj.get("entries",[])}
by_id={str(x.get("id")):x for x in m.get("candidates",[])}
added=0
for r in p.get("rejected",[]):
 tid=str(r.get("id",""))
 if not tid or tid in known: continue
 c=by_id.get(tid,{})
 ledger_obj["entries"].append({"track_id":tid,"artist":r.get("artist") or c.get("artist",""),"title":r.get("title") or c.get("title",""),"reason":r.get("reason","unknown"),"other_id":r.get("other_id"),"source_repo":r.get("repo") or c.get("repo",""),"yandex_url":"https://music.yandex.ru/track/"+tid})
 known.add(tid);added+=1
remaining={"schema":1,"source_commit":m["source_commit"],"target_pending":200,"candidates":[]}
def save(path,obj):
 fd,tmp=tempfile.mkstemp(prefix=".ledger-",dir=ledger)
 with os.fdopen(fd,"w",encoding="utf-8") as f: json.dump(obj,f,ensure_ascii=False,separators=(",",":"))
 os.chmod(tmp,0o600);os.replace(tmp,path)
save(ep,ledger_obj);save(os.path.join(ledger,"remaining.json"),remaining)
print("CELIKOM_MUSIC_LEDGER_UPDATE",json.dumps({"exceptions_total":len(ledger_obj["entries"]),"new_exceptions":added,"remaining":0},separators=(",",":")))
PY
  echo CELIKOM_MUSIC_CURRENT_POOL_EXHAUSTED
  exit 0
fi
python3 - "$stage/selected.json" "$stage/prepare-output.json" <<'PY'
import json,sys
s=json.load(open(sys.argv[1],encoding="utf-8"));p=json.load(open(sys.argv[2],encoding="utf-8"))
if len(s.get("selected",[]))!=p.get("selected_count") or not 1<=len(s["selected"])<=100:
    raise SystemExit("CELIKOM_MUSIC_SELECTED_MANIFEST_MISMATCH")
print("CELIKOM_MUSIC_SELECTED_MANIFEST_OK",len(s["selected"]))
PY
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
python3 - "$stage/prepare-output.json" "$stage/import-result.json" "$stage/verify-result.json" "$stage/selected.json" <<'PY'
import json,sys
p=json.load(open(sys.argv[1],encoding="utf-8"));i=json.load(open(sys.argv[2],encoding="utf-8"))
v=json.load(open(sys.argv[3],encoding="utf-8"));s=json.load(open(sys.argv[4],encoding="utf-8"))
n=len(s.get("selected",[]))
if v.get("status")!="LIVE100_PENDING_VERIFIED" or v.get("pending_count")!=n or v.get("files_verified")!=n or not v.get("pass") or v.get("active_count")!=0:
    raise SystemExit("CELIKOM_MUSIC_LIVE_VERIFY_FAILED")
print("CELIKOM_MUSIC_VERIFICATION_OK",n)
PY
python3 - "$LEDGER_DIR" "$stage/candidates.json" "$stage/prepare-output.json" "$stage/selected.json" "$stage/import-result.json" <<'PY'
import json,sys,os,tempfile
ledger,manifest_path,prep_path,selected_path,import_path=sys.argv[1:]
m=json.load(open(manifest_path,encoding="utf-8"));p=json.load(open(prep_path,encoding="utf-8"))
s=json.load(open(selected_path,encoding="utf-8"));i=json.load(open(import_path,encoding="utf-8"))
candidates=m.get("candidates",[]);by_id={str(x.get("id")):x for x in candidates}
selected_ids={str(x.get("id")) for x in s.get("selected",[])}
rejected=p.get("rejected",[]);rejected_ids={str(x.get("id")) for x in rejected if x.get("id") is not None}
ep=os.path.join(ledger,"exceptions.json");bp=os.path.join(ledger,"batches.json")
ex=json.load(open(ep,encoding="utf-8"));known={str(x.get("track_id")) for x in ex.get("entries",[])}
added=0
for r in rejected:
 tid=str(r.get("id",""))
 if not tid or tid in known: continue
 c=by_id.get(tid,{})
 ex["entries"].append({"track_id":tid,"artist":r.get("artist") or c.get("artist",""),"title":r.get("title") or c.get("title",""),"reason":r.get("reason","unknown"),"other_id":r.get("other_id"),"source_repo":r.get("repo") or c.get("repo",""),"yandex_url":"https://music.yandex.ru/track/"+tid})
 known.add(tid);added+=1
remaining=[x for x in candidates if str(x.get("id")) not in selected_ids and str(x.get("id")) not in rejected_ids]
remaining_obj={"schema":1,"source_commit":m["source_commit"],"target_pending":200,"candidates":remaining}
history=json.load(open(bp,encoding="utf-8"));records=i.get("records",[])
if history and history[-1].get("logical_batch_complete") is False:
 logical_no=int(history[-1]["logical_batch_no"])
 subbatch_no=int(history[-1].get("subbatch_no",1))+1
 prior_total=sum(int(x.get("imported_count",0)) for x in history if int(x.get("logical_batch_no",-1))==logical_no)
else:
 logical_no=max([int(x.get("logical_batch_no",x.get("batch_no",0))) for x in history],default=0)+1
 subbatch_no=1
 prior_total=0
logical_total=prior_total+len(selected_ids)
logical_complete=logical_total>=200
history.append({"batch_no":len(history)+1,"logical_batch_no":logical_no,"subbatch_no":subbatch_no,"logical_batch_target":200,"logical_batch_imported_total":logical_total,"logical_batch_complete":logical_complete,"imported_count":len(selected_ids),"track_ids":sorted(selected_ids),"replacement_ids":[int(x["replacement_id"]) for x in records],"new_exceptions":added,"exceptions_total":len(ex["entries"]),"remaining_count":len(remaining)})
def save(path,obj):
 fd,tmp=tempfile.mkstemp(prefix=".ledger-",dir=ledger)
 with os.fdopen(fd,"w",encoding="utf-8") as f: json.dump(obj,f,ensure_ascii=False,separators=(",",":"))
 os.chmod(tmp,0o600);os.replace(tmp,path)
save(ep,ex);save(os.path.join(ledger,"remaining.json"),remaining_obj);save(bp,history)
print("CELIKOM_MUSIC_LEDGER_UPDATE",json.dumps({"batch_no":history[-1]["batch_no"],"imported":len(selected_ids),"new_exceptions":added,"exceptions_total":len(ex["entries"]),"remaining":len(remaining)},separators=(",",":")))
PY
echo CELIKOM_MUSIC_SUBBATCH_100_IMPORTED_VERIFIED_LEDGER_UPDATED
# CELIKOM logical batch 1/2: request verified subbatch 2 of 2 (100 songs).
# CELIKOM logical batch 2: request verified subbatch 1 of 2 (100 songs).
# CELIKOM logical batch 2: request verified subbatch 2 of 2 (100 songs).
