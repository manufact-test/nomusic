#!/bin/bash
set -Eeuo pipefail
umask 077
export PATH=/usr/sbin:/usr/bin:/sbin:/bin
[[ "$(id -u)" == 0 ]] || exit 64
app=/srv/celikom/app/staging-20261122
test -f "$app/src/Application.php" && test -f "$app/src/Application/TrackUploadStatusService.php"
php -l "$app/src/Application.php" >/dev/null
php -l "$app/src/Application/TrackUploadStatusService.php" >/dev/null
runuser -u www-data -- php -r '
declare(strict_types=1);
$dir="/srv/celikom/app/staging-20261122";
require $dir."/bootstrap.php";
$c=require $dir."/config/app.php";
$p=Celikom\Database\Connection::open($c);
$p->exec("SET TRANSACTION READ ONLY");
$p->beginTransaction();
try {
    $q=$p->query("SELECT COUNT(*) AS all_tracks,
        SUM(CASE WHEN title <> '\'''\''
            AND artist <> '\'''\''
            AND duration_ms >= 1000 THEN 1 ELSE 0 END) AS resolvable
        FROM tracks WHERE service='\''yandex'\''");
    $stats=$q->fetch(PDO::FETCH_ASSOC);
    echo "STATUS_REAL_CATALOGUE_ELIGIBLE=",(int)$stats["resolvable"],
         "/",(int)$stats["all_tracks"],PHP_EOL;
    $q=$p->query("SELECT service_track_id,title,artist,album,duration_ms
        FROM tracks WHERE service='\''yandex'\'' AND title <> '\'''\''
        AND artist <> '\'''\''
        AND duration_ms >= 1000 ORDER BY id LIMIT 250");
    $svc=new Celikom\Application\TrackUploadStatusService($p);
    $matched=0;$attempted=0;
    while($row=$q->fetch(PDO::FETCH_ASSOC)){
        $attempted++;
        $result=$svc->resolveMetadata("yandex",(string)$row["title"],
          (string)$row["artist"],(string)$row["album"],(int)$row["duration_ms"]);
        if(($result["track_id"]??null)===(string)$row["service_track_id"]){
            if(!in_array($result["status"],["approved","pending","none"],true))
                throw new RuntimeException("metadata status invalid");
            $matched++;
        } elseif(($result["status"]??null)!=="unknown" || isset($result["track_id"])){
            throw new RuntimeException("metadata mismatch did not fail closed");
        }
    }
    $unknown=$svc->resolveMetadata("yandex",
      "__CELIKOM_A1405_MISSING_STATUS_CHECK__","__UNKNOWN__","",181000);
    if(($unknown["status"]??null)!=="unknown" || isset($unknown["track_id"]))
        throw new RuntimeException("unknown track unexpectedly has publisher identity");
    if($matched<1)throw new RuntimeException("no verified catalogue rows can resolve");
    echo "STATUS_REAL_CATALOGUE_MATCHES=",$matched,"/",$attempted,PHP_EOL;
    echo "STATUS_REAL_DB_READ_ONLY_PASS",PHP_EOL;
}finally{if($p->inTransaction())$p->rollBack();}
'
for endpoint in '/api/v1/health' '/api/v1/tracks/version-status?service=yandex&track_id=1' '/api/v1/tracks/version-status-by-metadata?service=yandex&title=Test&artist=Test&album=Test&duration_ms=180000'; do
  code=$(curl -sS -m 15 -o /dev/null -w '%{http_code}' "https://api.celikom.com$endpoint")
  echo "STATUS_LIVE_HTTP=$code"
done
echo STATUS_FLOKI_OWNER_READONLY_ACCEPTANCE_PASS
