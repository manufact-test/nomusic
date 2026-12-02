#!/bin/bash
set -Eeuo pipefail
umask 077
export PATH=/usr/sbin:/usr/bin:/sbin:/bin
MODE="${1:-}"
EXPECTED="${2:-}"
[[ "$MODE" == "IMPORT_READY_77" && "$EXPECTED" == "77" ]] || { echo CELIKOM_READY77_MODE_REFUSED; exit 64; }
[[ "$(id -u)" == 0 ]] || { echo CELIKOM_READY77_ROOT_REQUIRED; exit 64; }
[[ -n "${GITHUB_TOKEN:-}" && "$GITHUB_TOKEN" != "__CELIKOM_GH_TOKEN__" ]] || { echo CELIKOM_READY77_GITHUB_TOKEN_MISSING; exit 64; }

APP=/srv/celikom/app/staging-20261122
[[ -d "$APP" && ! -L "$APP" && "$(realpath "$APP")" == "$APP" ]]
[[ -f "$APP/bootstrap.php" && ! -L "$APP/bootstrap.php" ]]
[[ -f "$APP/config/app.php" && ! -L "$APP/config/app.php" ]]

runuser -u www-data -- php -r '
ini_set("display_errors","0");
error_reporting(E_ALL);
require $argv[1]."/bootstrap.php";
$cfg=require $argv[1]."/config/app.php";
if(($cfg["environment"]??"")!=="production") { fwrite(STDERR,"unexpected_environment\n"); exit(20); }
if(($cfg["storage_driver"]??"")!=="local") { fwrite(STDERR,"unexpected_storage_driver\n"); exit(21); }
$pdo=Celikom\Database\Connection::open($cfg);
$db=(string)$pdo->query("SELECT DATABASE()")->fetchColumn();
if($db!=="celikom_cutover_20261124") { fwrite(STDERR,"unexpected_live_database\n"); exit(22); }
$path=(string)($cfg["storage_path"]??"");$resolved=realpath($path);
if($resolved!=="/srv/celikom/data/candidate-20261124/audio"||is_link($path)||!is_dir($resolved)) { fwrite(STDERR,"unexpected_private_storage_path\n"); exit(23); }
foreach(["tracks","audio_assets","track_replacements","track_requests","bulk_moderation_tombstones"] as $table){
 $q=$pdo->prepare("SELECT COUNT(*) FROM information_schema.tables WHERE table_schema=DATABASE() AND table_name=?");
 $q->execute([$table]);if((int)$q->fetchColumn()!==1){fwrite(STDERR,"required_table_missing\n");exit(24);}
}
$free=disk_free_space($resolved);
if($free===false||$free<1401767072){fwrite(STDERR,"private_storage_space_low_for_artifact_and_audio_staging\n");exit(25);}
echo "CELIKOM_READY77_SERVER_PREFLIGHT_OK ",json_encode(["database"=>$db,"storage_path"=>$resolved,"free_bytes"=>$free],JSON_UNESCAPED_SLASHES|JSON_THROW_ON_ERROR),PHP_EOL;
' "$APP"

LEDGER_DIR=/srv/celikom/data/celikom-music-import-ledger
[[ -d "$LEDGER_DIR" && ! -L "$LEDGER_DIR" ]] || { echo CELIKOM_READY77_LEDGER_DIRECTORY_MISSING; exit 65; }
[[ "$(realpath "$LEDGER_DIR")" == "$LEDGER_DIR" ]] || { echo CELIKOM_READY77_LEDGER_PATH_REFUSED; exit 65; }
for ledger_file in exceptions.json batches.json remaining.json initialized.flag; do
 [[ -f "$LEDGER_DIR/$ledger_file" && ! -L "$LEDGER_DIR/$ledger_file" ]] || { echo "CELIKOM_READY77_LEDGER_FILE_MISSING=$ledger_file"; exit 65; }
done

stage=$(mktemp -d /srv/celikom/data/.celikom-music-ready77.XXXXXXXX)
trap 'rm -rf -- "$stage"' EXIT
chown www-data:www-data "$stage"
chmod 700 "$stage"

MANIFEST_COMMIT=2df0da6c4b596088fb871a4745382c44129f55ea
MANIFEST_BLOB=f9ea194f898bb53a74fa57646a69d8058fdba464
MANIFEST_PATH=docs/music/CELIKOM-MUSIC-READY-77-IMPORT-MANIFEST-20261202.json
SOURCE_COMMIT=8aa638734474d2e2fe1f468913b925f0862ad6f8
IPS="185.199.108.133 185.199.109.133 185.199.110.133 185.199.111.133"
fetch_manifest() {
 local ip
 for ip in $IPS; do
  rm -f -- "$stage/manifest.json"
  if curl --fail --silent --show-error --location --retry 1 --connect-timeout 10 --max-time 90 --resolve "raw.githubusercontent.com:443:$ip" \
   "https://raw.githubusercontent.com/manufact-test/nomusic/$MANIFEST_COMMIT/$MANIFEST_PATH" -o "$stage/manifest.json"; then return 0; fi
 done
 echo CELIKOM_READY77_MANIFEST_FETCH_FAILED
 return 1
}
fetch_manifest
python3 - "$stage/manifest.json" "$MANIFEST_BLOB" "$SOURCE_COMMIT" "$EXPECTED" <<'PY'
import hashlib,json,re,sys
path,expected_blob,expected_source,expected_count=sys.argv[1:]
data=open(path,"rb").read()
actual=hashlib.sha1(b"blob "+str(len(data)).encode("ascii")+b"\0"+data).hexdigest()
if actual!=expected_blob: raise SystemExit("CELIKOM_READY77_MANIFEST_BLOB_MISMATCH")
m=json.loads(data.decode("utf-8"));cs=m.get("candidates");n=int(expected_count)
if m.get("schema")!=1 or m.get("source_commit")!=expected_source or m.get("target_pending")!=n or m.get("candidate_count")!=n or not isinstance(cs,list) or len(cs)!=n:
 raise SystemExit("CELIKOM_READY77_MANIFEST_SCHEMA_REFUSED")
artifacts={str(x["id"]):x for x in m.get("artifacts",[])}
expected={"15516987080":237647682,"15517306800":237606882,"15516101349":238018743,"15601281056":7261032}
if set(artifacts)!=set(expected): raise SystemExit("CELIKOM_READY77_ARTIFACT_SET_REFUSED")
for aid,size in expected.items():
 if int(artifacts[aid].get("zip_size",0))!=size: raise SystemExit("CELIKOM_READY77_ARTIFACT_SIZE_PIN_MISMATCH")
ids=set();names=set();hashes=set()
for c in cs:
 tid=str(c.get("id",""));aid=str(c.get("artifact_id",""));member=str(c.get("artifact_member_path",""));sha=str(c.get("sha256",""));size=c.get("size");duration=c.get("duration_ms")
 if not re.fullmatch(r"[1-9][0-9]{0,19}",tid) or tid in ids: raise SystemExit("CELIKOM_READY77_ID_INVALID_OR_DUPLICATE")
 if aid not in expected or aid not in artifacts: raise SystemExit("CELIKOM_READY77_ARTIFACT_ID_REFUSED")
 if not member or member.startswith("/") or ".." in member.split("/") or "\\" in member: raise SystemExit("CELIKOM_READY77_MEMBER_PATH_REFUSED")
 if not re.fullmatch(r"[a-f0-9]{64}",sha) or sha in hashes: raise SystemExit("CELIKOM_READY77_SHA_INVALID_OR_DUPLICATE")
 if not isinstance(size,int) or size<1024 or size>25000000: raise SystemExit("CELIKOM_READY77_SIZE_INVALID")
 if not isinstance(duration,int) or duration<1000 or duration>1800000: raise SystemExit("CELIKOM_READY77_DURATION_INVALID")
 if c.get("db_gate_status")!="DB_CLEAR": raise SystemExit("CELIKOM_READY77_DB_GATE_NOT_CLEAR")
 if not str(c.get("artist","")).strip() or not str(c.get("title","")).strip(): raise SystemExit("CELIKOM_READY77_METADATA_INVALID")
 if str(c.get("artifact_name"))!=str(artifacts[aid].get("name")): raise SystemExit("CELIKOM_READY77_ARTIFACT_NAME_MISMATCH")
 name=str(c["artist"]).casefold()+"|"+str(c["title"]).casefold()
 if name in names: raise SystemExit("CELIKOM_READY77_DUPLICATE_ARTIST_TITLE")
 ids.add(tid);names.add(name);hashes.add(sha)
print("CELIKOM_READY77_MANIFEST_OK",len(cs),"candidates",len(artifacts),"pinned artifacts")
PY

python3 - "$LEDGER_DIR/batches.json" "$stage/manifest.json" <<'PY'
import json,sys
history=json.load(open(sys.argv[1],encoding="utf-8"));manifest=json.load(open(sys.argv[2],encoding="utf-8"))
if not isinstance(history,list): raise SystemExit("CELIKOM_READY77_BATCH_LEDGER_INVALID")
already={str(tid) for batch in history for tid in batch.get("track_ids",[])}
overlap=sorted(already & {str(c["id"]) for c in manifest["candidates"]})
if overlap: raise SystemExit("CELIKOM_READY77_ALREADY_IN_BATCH_HISTORY "+",".join(overlap[:20]))
print("CELIKOM_READY77_BATCH_HISTORY_CLEAR",len(history))
PY

printf 'header = "Authorization: Bearer %s"\nheader = "Accept: application/vnd.github+json"\nheader = "X-GitHub-Api-Version: 2022-11-28"\n' "$GITHUB_TOKEN" > "$stage/github-auth.curl"
chmod 600 "$stage/github-auth.curl"
unset GITHUB_TOKEN

python3 - "$stage/manifest.json" "$stage/artifact-list.tsv" <<'PY'
import json,sys
m=json.load(open(sys.argv[1],encoding="utf-8"))
with open(sys.argv[2],"w",encoding="utf-8") as f:
 for a in m["artifacts"]:
  f.write("\t".join([str(a["id"]),str(a["name"]),str(a["zip_size"])])+"\n")
PY

download_artifact() {
 local line="$1" id name size url file
 IFS=$'\t' read -r id name size <<< "$line"
 [[ "$id" =~ ^[0-9]+$ && "$size" =~ ^[0-9]+$ && "$name" =~ ^[A-Za-z0-9._-]+$ ]]
 file="$stage/$id.zip"
 url="https://api.github.com/repos/manufact-test/nomusic/actions/artifacts/$id/zip"
 curl --proto '=https' --proto-redir '=https' --fail --silent --show-error --location --retry 2 --retry-all-errors --connect-timeout 20 --max-time 900 \
  --config "$stage/github-auth.curl" --output "$file" "$url"
 [[ -f "$file" && ! -L "$file" && "$(stat -c%s "$file")" == "$size" ]] || { echo "CELIKOM_READY77_ARTIFACT_SIZE_MISMATCH=$id"; return 1; }
}
export -f download_artifact
export stage
xargs -r -d '\n' -P 4 -I '{}' bash -c 'download_artifact "$1"' _ '{}' < "$stage/artifact-list.tsv"
echo CELIKOM_READY77_PINNED_ARTIFACTS_DOWNLOADED
rm -f -- "$stage/github-auth.curl"

python3 - "$stage/manifest.json" "$stage" <<'PY'
import hashlib,json,os,stat,sys,zipfile
manifest_path,stage=sys.argv[1:]
m=json.load(open(manifest_path,encoding="utf-8"))
archives={}
def parse_mpeg_header(data):
 if len(data)!=4: return None
 h=int.from_bytes(data,"big")
 if (h&0xffe00000)!=0xffe00000: return None
 version=(h>>19)&3;layer=(h>>17)&3;bitrate_index=(h>>12)&15;rate_index=(h>>10)&3
 if version==1 or layer!=1 or bitrate_index<1 or bitrate_index>14 or rate_index==3: return None
 bitrates=([0,32,40,48,56,64,80,96,112,128,160,192,224,256,320] if version==3 else [0,8,16,24,32,40,48,56,64,80,96,112,128,144])
 rate=[44100,48000,32000][rate_index]
 if version==2: rate//=2
 if version==0: rate//=4
 frame_bytes=int((144 if version==3 else 72)*bitrates[bitrate_index]*1000//rate)+((h>>9)&1)
 if frame_bytes<24 or frame_bytes>1441: return None
 return {"bytes":frame_bytes,"rate":rate,"version":version}
for a in m["artifacts"]:
 path=os.path.join(stage,str(a["id"])+".zip")
 if not os.path.isfile(path) or os.path.islink(path): raise SystemExit("CELIKOM_READY77_ARTIFACT_MISSING "+str(a["id"]))
 z=zipfile.ZipFile(path,"r")
 bad=z.testzip()
 if bad: raise SystemExit("CELIKOM_READY77_ARTIFACT_CRC_FAILED "+str(a["id"])+" "+bad)
 archives[str(a["id"])]=z
for c in m["candidates"]:
 tid=str(c["id"]);aid=str(c["artifact_id"]);member=c["artifact_member_path"]
 z=archives[aid]
 try: info=z.getinfo(member)
 except KeyError: raise SystemExit("CELIKOM_READY77_ARTIFACT_MEMBER_MISSING "+tid+" "+member)
 mode=(info.external_attr>>16)&0o170000
 if mode==stat.S_IFLNK or info.is_dir(): raise SystemExit("CELIKOM_READY77_ARTIFACT_MEMBER_TYPE_REFUSED "+tid)
 if info.file_size!=c["size"]: raise SystemExit("CELIKOM_READY77_ARTIFACT_MEMBER_SIZE_MISMATCH "+tid)
 raw=z.read(info)
 if len(raw)!=c["size"] or hashlib.sha256(raw).hexdigest()!=c["sha256"]:
  raise SystemExit("CELIKOM_READY77_AUDIO_SHA256_MISMATCH "+tid)
 if tid=="24769676":
  if len(raw)<10 or raw[:3]!=b"ID3" or raw[3] not in (2,3,4) or any(x&0x80 for x in raw[6:10]):
   raise SystemExit("CELIKOM_READY77_ID3_PADDING_HEADER_REFUSED "+tid)
  version=raw[3];flags=raw[5]
  if flags & (0x3f if version==2 else 0x1f if version==3 else 0x0f):
   raise SystemExit("CELIKOM_READY77_ID3_PADDING_FLAGS_REFUSED "+tid)
  tag_size=(raw[6]<<21)|(raw[7]<<14)|(raw[8]<<7)|raw[9]
  tag_end=10+tag_size+(10 if version==4 and (flags&0x10) else 0)
  if tag_end<10 or tag_end>8*1024*1024 or tag_end>=len(raw)-1024:
   raise SystemExit("CELIKOM_READY77_ID3_PADDING_BOUNDS_REFUSED "+tid)
  frame_pos=None
  for p in range(tag_end,min(tag_end+65536,len(raw)-8)):
   first=parse_mpeg_header(raw[p:p+4])
   if first is None: continue
   next_pos=p+first["bytes"]
   second=parse_mpeg_header(raw[next_pos:next_pos+4])
   if second and second["rate"]==first["rate"] and second["version"]==first["version"]:
    frame_pos=p
    break
  if frame_pos is None or raw[tag_end:frame_pos]!=bytes(frame_pos-tag_end):
   raise SystemExit("CELIKOM_READY77_ID3_PADDING_NOT_ZERO_OR_FRAME_MISSING "+tid)
  raw=raw[:tag_end]+raw[frame_pos:]
  print("CELIKOM_READY77_LOSSLESS_ZERO_PADDING_REMOVED",tid,frame_pos-tag_end)
 out=os.path.join(stage,tid+".mp3")
 with open(out,"xb") as dst: dst.write(raw)
for z in archives.values(): z.close()
for a in m["artifacts"]: os.remove(os.path.join(stage,str(a["id"])+".zip"))
print("CELIKOM_READY77_AUDIO_EXTRACTED_AND_HASHED",len(m["candidates"]))
PY

python3 - "$stage/manifest.json" "$stage" "$SOURCE_COMMIT" <<'PY'
import hashlib,json,os,sys
manifest_path,stage,source_commit=sys.argv[1:]
m=json.load(open(manifest_path,encoding="utf-8"));selected=[]
for c in m["candidates"]:
 tid=str(c["id"]);path=os.path.join(stage,tid+".mp3")
 if os.path.islink(path) or not os.path.isfile(path): raise SystemExit("CELIKOM_READY77_FILE_MISSING "+tid)
 size=os.path.getsize(path)
 expected_size=int(c["size"])-626 if tid=="24769676" else int(c["size"])
 expected_sha="81e2d2aed21e6722b5edaea4a2e89ddfe74b7e4867331b86c7f0edcb518b09d0" if tid=="24769676" else c["sha256"]
 if size!=expected_size: raise SystemExit("CELIKOM_READY77_FILE_SIZE_MISMATCH "+tid)
 sha=hashlib.sha256();git=hashlib.sha1();git.update(f"blob {size}\0".encode("ascii"))
 with open(path,"rb") as f:
  for chunk in iter(lambda:f.read(1024*1024),b""):
   sha.update(chunk);git.update(chunk)
 if sha.hexdigest()!=expected_sha: raise SystemExit("CELIKOM_READY77_FILE_SHA_MISMATCH "+tid)
 selected.append({"id":tid,"artist":c["artist"],"title":c["title"],"size":size,"blob":git.hexdigest(),"sha256":sha.hexdigest(),"source_duration_ms":c["duration_ms"]})
out={"schema":1,"source_commit":source_commit,"target_pending":len(selected),"selected":selected}
with open(os.path.join(stage,"selected.json"),"w",encoding="utf-8") as f: json.dump(out,f,ensure_ascii=False,separators=(",",":"))
print("CELIKOM_READY77_SELECTED_MANIFEST_READY",len(selected))
PY

cat > "$stage/import.php" <<'CELIKOM_IMPORT'
<?php
declare(strict_types=1);
if(PHP_SAPI!=='cli'||$argc!==3)exit(2);
ini_set('display_errors','0');error_reporting(E_ALL);
$app=$argv[1];$stage=$argv[2];$pdo=null;$locked=false;$committed=false;$copied=[];
$dry=getenv('CELIKOM_BLUR_DRY_RUN')==='1';
try{
 if(realpath($stage)!==$stage||is_link($stage)||!preg_match('~^/srv/celikom/data/\\.celikom-music-ready77\\.[A-Za-z0-9]+$~D',$stage))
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
  ||($manifest['source_commit']??'')!=='8aa638734474d2e2fe1f468913b925f0862ad6f8')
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
chmod 700 "$stage"
chmod 600 "$stage/import.php" "$stage/verify.php" "$stage/selected.json"
chmod 600 "$stage"/*.mp3
php -l "$stage/import.php"
php -l "$stage/verify.php"

runuser -u www-data -- env CELIKOM_BLUR_DRY_RUN=1 php "$stage/import.php" "$APP" "$stage" | tee "$stage/dry-run.json"
python3 - "$stage/dry-run.json" "$stage/selected.json" <<'PY'
import json,sys
j=json.load(open(sys.argv[1],encoding="utf-8"));n=len(json.load(open(sys.argv[2],encoding="utf-8"))["selected"])
if j.get("status")!="DRY_RUN_PASS" or j.get("possible_new")!=n or j.get("verified_files")!=n or j.get("writes")!=0 or j.get("approved")!=0 or j.get("active")!=0:
 raise SystemExit("CELIKOM_READY77_DRY_RUN_REFUSED")
print("CELIKOM_READY77_DRY_RUN_OK",n)
PY

runuser -u www-data -- php "$stage/import.php" "$APP" "$stage" | tee "$stage/import-result.json"
python3 - "$stage/import-result.json" "$stage/selected.json" <<'PY'
import json,sys
j=json.load(open(sys.argv[1],encoding="utf-8"));n=len(json.load(open(sys.argv[2],encoding="utf-8"))["selected"])
if j.get("status")!="PASS" or j.get("requested")!=n or j.get("new_pending")!=n or j.get("approved")!=0 or j.get("active")!=0 or j.get("rights_confirmed") is not False:
 raise SystemExit("CELIKOM_READY77_IMPORT_RESULT_REFUSED")
print("CELIKOM_READY77_IMPORT_COMMITTED",n,"pending; 0 approved; 0 active")
PY

python3 - "$stage/selected.json" "$stage/import-result.json" "$stage/expected.json" <<'PY'
import json,sys
s=json.load(open(sys.argv[1],encoding="utf-8"));i=json.load(open(sys.argv[2],encoding="utf-8"))
by_id={str(x["id"]):int(x["replacement_id"]) for x in i.get("records",[])}
expected=[]
for x in s.get("selected",[]):
 tid=str(x["id"])
 if tid not in by_id: raise SystemExit("CELIKOM_READY77_IMPORT_RECORD_MISSING "+tid)
 expected.append({"track_id":tid,"replacement_id":by_id[tid],"artist":x["artist"],"title":x["title"]})
if len(expected)!=len(s["selected"]): raise SystemExit("CELIKOM_READY77_EXPECTED_COUNT_MISMATCH")
json.dump(expected,open(sys.argv[3],"w",encoding="utf-8"),ensure_ascii=False,separators=(",",":"))
print("CELIKOM_READY77_EXPECTED_PENDING_RECORDS",len(expected))
PY
chown www-data:www-data "$stage/expected.json"
chmod 600 "$stage/expected.json"
runuser -u www-data -- php "$stage/verify.php" "$APP" "$stage/expected.json" | tee "$stage/verify-result.json"
python3 - "$stage/verify-result.json" "$stage/selected.json" <<'PY'
import json,sys
v=json.load(open(sys.argv[1],encoding="utf-8"));n=len(json.load(open(sys.argv[2],encoding="utf-8"))["selected"])
if v.get("status")!="LIVE_PENDING_VERIFIED" or v.get("pending_count")!=n or v.get("files_verified")!=n or not v.get("pass") or v.get("active_count")!=0 or v.get("writes")!=0:
 raise SystemExit("CELIKOM_READY77_LIVE_VERIFY_FAILED")
print("CELIKOM_READY77_LIVE_PENDING_VERIFIED",n)
PY

python3 - "$LEDGER_DIR" "$stage/selected.json" "$stage/import-result.json" "$MANIFEST_COMMIT" <<'PY'
import json,os,sys,tempfile
ledger,selected_path,import_path,manifest_commit=sys.argv[1:]
selected=json.load(open(selected_path,encoding="utf-8"));imp=json.load(open(import_path,encoding="utf-8"))
bp=os.path.join(ledger,"batches.json");ep=os.path.join(ledger,"exceptions.json");rp=os.path.join(ledger,"remaining.json")
history=json.load(open(bp,encoding="utf-8"));exceptions=json.load(open(ep,encoding="utf-8"));remaining=json.load(open(rp,encoding="utf-8"))
ids={str(x["id"]) for x in selected["selected"]}
already={str(tid) for b in history for tid in b.get("track_ids",[])}
if ids & already: raise SystemExit("CELIKOM_READY77_LEDGER_DUPLICATE_AFTER_IMPORT")
records=imp.get("records",[])
if len(records)!=len(ids): raise SystemExit("CELIKOM_READY77_LEDGER_RECORD_COUNT_MISMATCH")
logical=max([int(x.get("logical_batch_no",x.get("batch_no",0))) for x in history],default=0)+1
record={
 "batch_no":len(history)+1,"logical_batch_no":logical,"subbatch_no":1,
 "logical_batch_target":len(ids),"logical_batch_imported_total":len(ids),"logical_batch_complete":True,
 "imported_count":len(ids),"track_ids":sorted(ids),
 "replacement_ids":[int(x["replacement_id"]) for x in records],
 "new_exceptions":0,"exceptions_total":len(exceptions.get("entries",[])),
 "remaining_count":len(remaining.get("candidates",[])),
 "source_set":"CELIKOM_READY_AUDIO_105_ARTIFACT_77",
 "source_manifest_commit":manifest_commit,"approved":0,"active":0
}
history.append(record)
def save(path,obj):
 fd,tmp=tempfile.mkstemp(prefix=".ready77-",dir=ledger)
 with os.fdopen(fd,"w",encoding="utf-8") as f: json.dump(obj,f,ensure_ascii=False,separators=(",",":"))
 os.chmod(tmp,0o600);os.replace(tmp,path)
save(bp,history)
result={"status":"PENDING_ADMIN_REVIEW","imported_pending":len(ids),"approved":0,"active":0,"logical_batch_no":logical,"batch_no":record["batch_no"],"records":records}
save(os.path.join(ledger,"owner-ready-77-result-20261202.json"),result)
print("CELIKOM_READY77_LEDGER_UPDATED",json.dumps({"batch_no":record["batch_no"],"logical_batch_no":logical,"pending":len(ids),"approved":0,"active":0},separators=(",",":")))
PY

cat "$stage/import-result.json"
echo CELIKOM_READY77_COMPLETE_PENDING_ADMIN_REVIEW
