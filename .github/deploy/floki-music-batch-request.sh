#!/bin/bash
# Read-only preflight request revision 2; result is posted as CELIKOM/music-batch status.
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

# Read-only independent verification of the committed 50 pending records; no import or database writes.
audit_dir=$(mktemp -d /srv/celikom/data/.celikom-music-verify.XXXXXXXX)
trap 'rm -rf -- "$audit_dir"' EXIT
chown www-data:www-data "$audit_dir"
chmod 700 "$audit_dir"
cat > "$audit_dir/expected.json" <<'CELIKOM_EXPECTED'
[{"track_id":"90199336","replacement_id":1626,"artist":"Santiz","title":"TGG"},{"track_id":"134309000","replacement_id":1627,"artist":"2hug","title":"Радио Нева"},{"track_id":"49344615","replacement_id":1628,"artist":"Гарри Топор, Тони Раут","title":"Вечера на хуторе близ Дыбенко (feat. Тони Раут)"},{"track_id":"118504991","replacement_id":1629,"artist":"i61, Basic Boy, Unit Boy","title":"DestroyLife (Remix)"},{"track_id":"140797932","replacement_id":1630,"artist":"CODE80","title":"ScaleVVizard"},{"track_id":"141073130","replacement_id":1631,"artist":"LUFNAEL, RVMZES","title":"В ТАНЦПОЛЕ"},{"track_id":"118504992","replacement_id":1632,"artist":"i61, SYBYR","title":"TRANQ (Any Act Remix)"},{"track_id":"146409456","replacement_id":1633,"artist":"HUNGRY PUNK","title":"Planta Rosa"},{"track_id":"118504989","replacement_id":1634,"artist":"i61","title":"TRIP (Prod.by i61, Evian Voag)"},{"track_id":"105530632","replacement_id":1635,"artist":"D46L.O","title":"МИСТЕР ДЖОУЛЬ"},{"track_id":"156128394","replacement_id":1636,"artist":"WormGanger, CODE10, MANEMXNEYLXRD, ICYBANDO","title":"Bolide"},{"track_id":"71254429","replacement_id":1637,"artist":"LOVV66","title":"Young Shabba 97"},{"track_id":"148114680","replacement_id":1638,"artist":"Sero4ka","title":"Рома"},{"track_id":"66385375","replacement_id":1639,"artist":"GONE.Fludd, bbno$","title":"I CAN KICK IT"},{"track_id":"40498605","replacement_id":1640,"artist":"GONE.Fludd","title":"В ЧЕМ ДЕЛО, ДОК"},{"track_id":"48591477","replacement_id":1641,"artist":"Баста, GUF","title":"Другая волна"},{"track_id":"125535656","replacement_id":1642,"artist":"MAYOT, OG Buda","title":"Повезло"},{"track_id":"131898072","replacement_id":1643,"artist":"OG Buda, 163ONMYNECK","title":"Пинту в Ванну"},{"track_id":"134997173","replacement_id":1644,"artist":"OG Buda","title":"Прямой Эфир"},{"track_id":"134997175","replacement_id":1645,"artist":"OG Buda, Слава КПСС","title":"6"},{"track_id":"148716996","replacement_id":1646,"artist":"Платина","title":"Сердце для ш"},{"track_id":"136032950","replacement_id":1647,"artist":"GONE.Fludd, Гриб Крабоид","title":"Крабовое Оружие"},{"track_id":"45439390","replacement_id":1648,"artist":"Big Baby Tape, FEDUK","title":"Hustle Tales (feat. FEDUK)"},{"track_id":"45439394","replacement_id":1649,"artist":"Big Baby Tape, ALIZADE, Tape LaFlare","title":"Trap Medals (feat. Tape LaFlare & Alizade)"},{"track_id":"45439395","replacement_id":1650,"artist":"Big Baby Tape","title":"Go Go Tape"},{"track_id":"118504983","replacement_id":1651,"artist":"i61, SYBYR","title":"TRANQ (Prod. by Evian Voag)"},{"track_id":"52765484","replacement_id":1652,"artist":"Big Baby Tape","title":"Weight (Prod. DJ Tape)"},{"track_id":"52765486","replacement_id":1653,"artist":"Big Baby Tape","title":"Balaclava (Prod. DJ Tape & Serge Laconic)"},{"track_id":"52765479","replacement_id":1654,"artist":"Big Baby Tape","title":"FAX (Prod. FlexyBoy)"},{"track_id":"70679266","replacement_id":1655,"artist":"Big Baby Tape","title":"ERRDAY"},{"track_id":"108955479","replacement_id":1656,"artist":"Big Baby Tape, Young Moscow","title":"Мой Белый"},{"track_id":"45439392","replacement_id":1657,"artist":"Big Baby Tape, Polyana","title":"Gas Face (feat. Polyana)"},{"track_id":"150853436","replacement_id":1658,"artist":"Anonymous Ember","title":"WASSUP"},{"track_id":"150853437","replacement_id":1659,"artist":"Anonymous Ember","title":"R.I.P"},{"track_id":"150853439","replacement_id":1660,"artist":"Anonymous Ember","title":"iNeedfood (no jive cuz im still 40kg)"},{"track_id":"108996251","replacement_id":1661,"artist":"Смоки Мо, Murovei, GUF, Ноггано","title":"OZZY"},{"track_id":"25738214","replacement_id":1662,"artist":"GUF","title":"Н.Г.2"},{"track_id":"59475888","replacement_id":1663,"artist":"плм","title":"Рэп: Суецыд из-за тёлки"},{"track_id":"27323565","replacement_id":1664,"artist":"GUF, МиГ29","title":"Провода (feat. МиГ29)"},{"track_id":"27317256","replacement_id":1665,"artist":"GUF, Триагрутрика","title":"ПНП (feat. ТГК)"},{"track_id":"29851861","replacement_id":1666,"artist":"PHARAOH, Boulevard Depo, Preachernicky","title":"Max Payne"},{"track_id":"40345279","replacement_id":1667,"artist":"Boulevard Depo, ЛАУД","title":"White Trash (feat. ЛАУД)"},{"track_id":"34468521","replacement_id":1668,"artist":"Big Russian Boss, Young P&H","title":"Звёзды (feat. Young P&H)"},{"track_id":"65005402","replacement_id":1669,"artist":"GUF, Murovei","title":"Непогода"},{"track_id":"106776073","replacement_id":1670,"artist":"ALBLAK 52","title":"YEEI"},{"track_id":"118504981","replacement_id":1671,"artist":"i61, Basic Boy","title":"DestroyLife (Prod. by kayyo)"},{"track_id":"29851855","replacement_id":1672,"artist":"PHARAOH, Boulevard Depo","title":"Сюр"},{"track_id":"136021526","replacement_id":1673,"artist":"Max Beatstone","title":"Ау (Remix)"},{"track_id":"36035125","replacement_id":1674,"artist":"Boulevard Depo","title":"Burnout"},{"track_id":"97178417","replacement_id":1675,"artist":"ЛЯЛЬКА","title":"Трахаца"}]
CELIKOM_EXPECTED
cat > "$audit_dir/verify.php" <<'CELIKOM_VERIFY'
<?php
declare(strict_types=1);
if(PHP_SAPI!=='cli'||$argc!==3)exit(2);
ini_set('display_errors','0');
$app=$argv[1];$expectedPath=$argv[2];$pdo=null;
try{
 if(realpath($app)!==$app||$app!=='/srv/celikom/app/staging-20261122')throw new RuntimeException('unexpected_live_app');
 require_once $app.'/bootstrap.php';$cfg=require $app.'/config/app.php';
 if(($cfg['environment']??'')!=='production'||($cfg['storage_driver']??'')!=='local'
  ||realpath((string)$cfg['storage_path'])!=='/srv/celikom/data/candidate-20261124/audio')
  throw new RuntimeException('unexpected_live_storage');
 $expected=json_decode(file_get_contents($expectedPath),true,512,JSON_THROW_ON_ERROR);
 if(!is_array($expected)||count($expected)!==50)throw new RuntimeException('expected_exactly_50');
 $pdo=\Celikom\Database\Connection::open($cfg);
 $store=new \Celikom\Storage\LocalStorageAdapter($cfg['storage_path']);
 $catalogue=new \Celikom\Repositories\PdoCatalogRepository($pdo);
 $inspector=new \Celikom\Application\Mp3Inspector();
 $pdo->exec('START TRANSACTION READ ONLY');
 $q=$pdo->prepare("SELECT t.id AS track_pk,t.artist,t.title,r.id AS replacement_id,r.status,r.is_active,
  r.approved_at,r.approved_by_admin_id,r.disabled_at,
  (SELECT COUNT(*) FROM track_replacements x WHERE x.track_id=t.id) AS total_versions,
  a.storage_driver,a.storage_key,a.sha256,a.size_bytes,a.mime_type,a.duration_ms
  FROM tracks t JOIN track_replacements r ON r.track_id=t.id JOIN audio_assets a ON a.id=r.audio_asset_id
  WHERE t.service='yandex' AND t.service_track_id=? AND r.id=? LIMIT 2");
 $issues=[];$records=[];$bytes=0;$seen=[];
 foreach($expected as $e){
  $id=(string)$e['track_id'];if(isset($seen[$id]))throw new RuntimeException('duplicate_expected_track_id');$seen[$id]=true;
  $q->execute([$id,(int)$e['replacement_id']]);$found=$q->fetchAll(PDO::FETCH_ASSOC);
  if(count($found)!==1){$issues[]=['track_id'=>$id,'reason'=>'expected_replacement_missing_or_multiple'];continue;}
  $r=$found[0];
  if($r['artist']!==$e['artist']||$r['title']!==$e['title']||$r['status']!=='pending'||(int)$r['is_active']!==0
   ||$r['approved_at']!==null||$r['approved_by_admin_id']!==null||$r['disabled_at']!==null||(int)$r['total_versions']!==1){
   $issues[]=['track_id'=>$id,'reason'=>'metadata_or_pending_state_mismatch'];continue;
  }
  if($r['storage_driver']!=='local'||$r['mime_type']!=='audio/mpeg'||(int)$r['size_bytes']<1024
   ||(int)$r['size_bytes']>25000000||(int)$r['duration_ms']<1000
   ||!preg_match('~^audio/[a-f0-9]{2}/[a-f0-9]{64}\\.mp3$~D',(string)$r['storage_key'])
   ||!$store->exists((string)$r['storage_key'])||$store->getSize((string)$r['storage_key'])!==(int)$r['size_bytes']
   ||$store->getMimeType((string)$r['storage_key'])!=='audio/mpeg'){
   $issues[]=['track_id'=>$id,'reason'=>'private_storage_metadata_mismatch'];continue;
  }
  $stream=$store->openStream((string)$r['storage_key']);
  try{$h=hash_init('sha256');hash_update_stream($h,$stream);}
  finally{fclose($stream);}
  if(!hash_equals((string)$r['sha256'],hash_final($h))){$issues[]=['track_id'=>$id,'reason'=>'private_storage_sha256_mismatch'];continue;}
  $file=realpath($cfg['storage_path'].'/'.(string)$r['storage_key']);
  if($file===false||!str_starts_with($file,rtrim(realpath($cfg['storage_path']),'/').'/')
    ||$inspector->durationMs($file)===null
    ||abs($inspector->durationMs($file)-(int)$r['duration_ms'])>1500){
   $issues[]=['track_id'=>$id,'reason'=>'mp3_inspector_or_duration_mismatch'];continue;
  }
  if($catalogue->findActive('yandex',$id)!==null){$issues[]=['track_id'=>$id,'reason'=>'present_in_active_catalogue'];continue;}
  $bytes+=(int)$r['size_bytes'];
  $records[]=['track_id'=>$id,'replacement_id'=>(int)$r['replacement_id'],'artist'=>$r['artist'],'title'=>$r['title'],
   'status'=>$r['status'],'size_bytes'=>(int)$r['size_bytes'],'duration_ms'=>(int)$r['duration_ms'],'sha256'=>$r['sha256']];
 }
 $counts=[];
 foreach(['tracks_yandex'=>"SELECT COUNT(*) FROM tracks WHERE service='yandex'",
  'replacements_total'=>"SELECT COUNT(*) FROM track_replacements",
  'replacements_pending'=>"SELECT COUNT(*) FROM track_replacements WHERE status='pending'",
  'replacements_approved'=>"SELECT COUNT(*) FROM track_replacements WHERE status='approved'",
  'active'=>"SELECT COUNT(*) FROM track_replacements WHERE status='approved' AND is_active=1 AND disabled_at IS NULL"] as $k=>$sql)
  $counts[$k]=(int)$pdo->query($sql)->fetchColumn();
 $pdo->rollBack();
 if($counts['tracks_yandex']!==1658||$counts['replacements_total']!==1665||$counts['replacements_pending']!==50
  ||$counts['replacements_approved']!==1607||count($records)!==50||$issues)
  throw new RuntimeException('live_counts_or_exact_50_verification_failed:'.json_encode(['counts'=>$counts,'issues'=>$issues]));
 echo json_encode(['status'=>'LIVE50_PENDING_VERIFIED','checked'=>50,'pending_count'=>50,'files_verified'=>50,
  'bytes_verified'=>$bytes,'automatic_approvals'=>0,'active_count'=>$counts['active'],'rights_confirmed_by_import'=>false,
  'writes'=>0,'counts'=>$counts,'records'=>array_map(static fn($r)=>['track_id'=>$r['track_id'],'replacement_id'=>$r['replacement_id']],$records),
  'pass'=>true],JSON_UNESCAPED_UNICODE|JSON_UNESCAPED_SLASHES|JSON_THROW_ON_ERROR),PHP_EOL;
}catch(Throwable $e){
 if($pdo instanceof PDO&&$pdo->inTransaction())$pdo->rollBack();
 fwrite(STDERR,'LIVE50_AUDIT_REFUSED: '.$e->getMessage().PHP_EOL);exit(2);
}

CELIKOM_VERIFY
chown -R www-data:www-data "$audit_dir"
chmod 600 "$audit_dir/expected.json" "$audit_dir/verify.php"
php -l "$audit_dir/verify.php"
runuser -u www-data -- php "$audit_dir/verify.php" "$APP" "$audit_dir/expected.json"
# Read-only public Yandex metadata API probe. No credentials, cookies, or user data.
yandex_json="$audit_dir/yandex-tracks.json"
runuser -u www-data -- curl --silent --show-error --fail --connect-timeout 10 --max-time 30 \
  -H 'User-Agent: Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 Chrome/130.0.0.0 Safari/537.36' \
  -H 'Accept: application/json' \
  -H 'Origin: https://music.yandex.ru' \
  -H 'Referer: https://music.yandex.ru/' \
  -H 'X-Requested-With: XMLHttpRequest' \
  -H 'x-yandex-music-client: YandexMusicWebNext/1.0.0' \
  -F 'trackIds=93453293' -F 'trackIds=114603712' -F 'trackIds=42498648' \
  'https://api.music.yandex.net/tracks' -o "$yandex_json"
python3 - "$yandex_json" <<'PY'
import json,sys
data=json.load(open(sys.argv[1],encoding="utf-8"))
rows=data.get("result")
if isinstance(rows,dict):
    rows=rows.get("tracks") or rows.get("items") or []
if not isinstance(rows,list):
    raise SystemExit("CELIKOM_YANDEX_METADATA_UNEXPECTED_RESPONSE")
by_id={str(x.get("id")):x for x in rows if isinstance(x,dict) and x.get("id") is not None}
expected=["93453293","114603712","42498648"]
if any(x not in by_id for x in expected):
    raise SystemExit("CELIKOM_YANDEX_METADATA_TRACK_MISSING")
out=[]
for track_id in expected:
    t=by_id[track_id]
    duration=t.get("durationMs")
    title=t.get("title")
    artists=t.get("artists") or []
    if not isinstance(duration,int) or duration<1000 or not isinstance(title,str) or not artists:
        raise SystemExit("CELIKOM_YANDEX_METADATA_FIELDS_MISSING")
    out.append({"id":track_id,"title":title,"duration_ms":duration,
                "artists":[a.get("name") for a in artists if isinstance(a,dict) and a.get("name")]})
print("CELIKOM_YANDEX_METADATA_API_OK",json.dumps(out,ensure_ascii=False,separators=(",",":")))
PY
echo CELIKOM_MUSIC_50_VERIFIED_READONLY
