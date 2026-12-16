#!/bin/bash
set -Eeuo pipefail
umask 077
export PATH=/usr/sbin:/usr/bin:/sbin:/bin
[[ "$(id -u)" == 0 ]] || exit 64

# One-time owner-authorized read-only A1-405 catalogue inspection.
# This script performs SELECTs only inside a READ ONLY transaction.
runuser -u www-data -- php <<'PHP'
<?php
declare(strict_types=1);
$dir="/srv/celikom/app/staging-20261122";
require $dir."/bootstrap.php";
$config=require $dir."/config/app.php";
$pdo=Celikom\\Database\\Connection::open($config);
$pdo->exec("SET TRANSACTION READ ONLY");
$pdo->beginTransaction();
try {
    $stats=$pdo->query("SELECT COUNT(*) AS all_tracks,
        SUM(CASE WHEN title <> '' AND artist <> '' AND duration_ms >= 1000
            THEN 1 ELSE 0 END) AS resolvable,
        SUM(CASE WHEN album = '' THEN 1 ELSE 0 END) AS empty_album
        FROM tracks WHERE service='yandex'")->fetch(PDO::FETCH_ASSOC);
    echo "A1_RO_CATALOGUE_STATS=",json_encode($stats,JSON_UNESCAPED_UNICODE),PHP_EOL;

    $targetQuery=$pdo->prepare("SELECT service_track_id,title,artist,album,duration_ms
        FROM tracks WHERE service='yandex' AND service_track_id=?");
    $targetQuery->execute(["42498648"]);
    $targetRows=$targetQuery->fetchAll(PDO::FETCH_ASSOC);
    echo "A1_RO_TARGET_42498648=",json_encode($targetRows,JSON_UNESCAPED_UNICODE|JSON_UNESCAPED_SLASHES),PHP_EOL;

    $similarQuery=$pdo->query("SELECT service_track_id,title,artist,album,duration_ms
        FROM tracks WHERE service='yandex'
        AND (title LIKE '%Хлоп%' OR (artist LIKE '%GUF%' AND artist LIKE '%Птаха%'))
        ORDER BY id LIMIT 30");
    $similarRows=$similarQuery->fetchAll(PDO::FETCH_ASSOC);
    echo "A1_RO_RELATED_ROWS=",json_encode($similarRows,JSON_UNESCAPED_UNICODE|JSON_UNESCAPED_SLASHES),PHP_EOL;

    $service=new Celikom\\Application\\TrackUploadStatusService($pdo);
    if(count($targetRows)===1){
        $row=$targetRows[0];
        $self=$service->resolveMetadata("yandex",(string)$row["title"],
            (string)$row["artist"],(string)$row["album"],(int)$row["duration_ms"]);
        echo "A1_RO_TARGET_SELF_RESOLVE=",json_encode($self,JSON_UNESCAPED_UNICODE),PHP_EOL;
    } elseif(count($targetRows)>1) {
        throw new RuntimeException("Target publisher ID is not unique");
    } else {
        echo "A1_RO_TARGET_NOT_IN_CATALOGUE",PHP_EOL;
    }

    $sample=$pdo->query("SELECT service_track_id,title,artist,album,duration_ms
        FROM tracks WHERE service='yandex' AND title <> '' AND artist <> ''
        AND duration_ms >= 1000 ORDER BY id LIMIT 250");
    $matched=0;$attempted=0;$unknown=0;$ambiguous=0;
    while($row=$sample->fetch(PDO::FETCH_ASSOC)){
        $attempted++;
        $result=$service->resolveMetadata("yandex",(string)$row["title"],
            (string)$row["artist"],(string)$row["album"],(int)$row["duration_ms"]);
        if(($result["track_id"]??null)===(string)$row["service_track_id"])$matched++;
        elseif(($result["reason"]??null)==="ambiguous")$ambiguous++;
        elseif(($result["status"]??null)==="unknown")$unknown++;
    }
    echo "A1_RO_SAMPLE_SELF_MATCH=",json_encode([
        "matched"=>$matched,"attempted"=>$attempted,
        "unknown"=>$unknown,"ambiguous"=>$ambiguous
    ]),PHP_EOL;

    $missing=$service->resolveMetadata("yandex",
        "__CELIKOM_A1405_MISSING_STATUS_CHECK__","__UNKNOWN__","",181000);
    if(($missing["status"]??null)!=="unknown" || isset($missing["track_id"]))
        throw new RuntimeException("Unknown track unexpectedly received publisher identity");
    echo "A1_RO_UNKNOWN_FAIL_CLOSED_PASS",PHP_EOL;
    echo "STATUS_REAL_DB_READ_ONLY_PASS",PHP_EOL;
} finally {
    if($pdo->inTransaction())$pdo->rollBack();
}
PHP
