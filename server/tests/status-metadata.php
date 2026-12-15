<?php

declare(strict_types=1);

require dirname(__DIR__) . '/bootstrap.php';

use Celikom\Application\TrackUploadStatusService;

function checkStatus(bool $condition, string $message): void
{
    if (!$condition) throw new RuntimeException($message);
}
if (!in_array('sqlite', PDO::getAvailableDrivers(), true)) {
    throw new RuntimeException('sqlite PDO required for isolated status metadata regression');
}
$pdo = new PDO('sqlite::memory:');
$pdo->setAttribute(PDO::ATTR_ERRMODE, PDO::ERRMODE_EXCEPTION);
$pdo->exec('CREATE TABLE tracks (
    id INTEGER PRIMARY KEY, service TEXT NOT NULL, service_track_id TEXT NOT NULL,
    artist TEXT NOT NULL, title TEXT NOT NULL, album TEXT NOT NULL,
    duration_ms INTEGER NOT NULL)');
$pdo->exec('CREATE TABLE track_replacements (
    id INTEGER PRIMARY KEY, track_id INTEGER NOT NULL, status TEXT NOT NULL,
    is_active INTEGER NOT NULL DEFAULT 0, disabled_at TEXT NULL)');
$add = $pdo->prepare('INSERT INTO tracks VALUES (?, ?, ?, ?, ?, ?, ?)');
$add->execute([1,'yandex','900','Артист','Моя песня','Альбом',180000]);
$add->execute([2,'yandex','901','Дуэт','Ожидает','Релиз',201000]);
$add->execute([3,'yandex','902','Исполнитель','Обычная','Запись',185000]);
$add->execute([4,'yandex','903','Артист','Моя песня','Другая редакция',180000]);
$pdo->exec("INSERT INTO track_replacements VALUES
    (1,1,'approved',1,NULL),(2,2,'pending',0,NULL)");
$status = new TrackUploadStatusService($pdo);
$approved = $status->resolveMetadata('yandex','Моя песня','Артист','Альбом',180600);
checkStatus($approved['status']==='approved' && $approved['track_id']==='900',
    'unique approved row and 600ms duration tolerance');
$lowerCase = $status->resolveMetadata('yandex','моя песня','Артист','Альбом',180000);
checkStatus($lowerCase['status']==='unknown' && !isset($lowerCase['track_id']),
    'different case must never alias another catalogue identity');
$pending = $status->resolveMetadata('yandex','Ожидает','Дуэт','Релиз',201000);
checkStatus($pending['status']==='pending' && $pending['track_id']==='901',
    'unique pending row');
$none = $status->resolveMetadata('yandex','Обычная','Исполнитель','Запись',185000);
checkStatus($none['status']==='none' && $none['track_id']==='902',
    'verified catalogue row without replacement may be NONE');
$missing = $status->resolveMetadata('yandex','Незнакомая','Исполнитель','Запись',185000);
checkStatus($missing['status']==='unknown' && !isset($missing['track_id']),
    'not indexed must NEVER claim NONE');
$edition = $status->resolveMetadata('yandex','Моя песня','Артист','Другая редакция',180000);
checkStatus($edition['track_id']==='903' && $edition['status']==='none',
    'album edition separates two distinct catalogue rows');
$duration = $status->resolveMetadata('yandex','Моя песня','Артист','Альбом',183000);
checkStatus($duration['status']==='unknown' && !isset($duration['track_id']),
    'mismatched duration must remain unknown');
$add->execute([5,'yandex','904','Артист','Моя песня','Альбом',180500]);
$ambiguous = $status->resolveMetadata('yandex','Моя песня','Артист','Альбом',180600);
checkStatus($ambiguous['status']==='unknown' &&
    $ambiguous['reason']==='ambiguous' && !isset($ambiguous['track_id']),
    'two metadata matches must never pick arbitrary publisher ID');
foreach ([
    ['spotify','Моя песня','Артист','Альбом',180000],
    ['yandex','','Артист','Альбом',180000],
    ['yandex','Моя песня','Артист','Альбом',0],
] as $input) {
    try {
        $status->resolveMetadata(...$input);
        throw new RuntimeException('invalid metadata accepted');
    } catch (InvalidArgumentException $expected) {
        checkStatus($expected->getMessage()==='invalid_metadata','invalid metadata rejected');
    }
}
echo "PASS: metadata status lookup approved/pending/none, missing, edition, duration, ambiguity and validation\n";
