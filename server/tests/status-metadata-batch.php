<?php
declare(strict_types=1);
require dirname(__DIR__).'/bootstrap.php';
use Celikom\Application\TrackUploadStatusService;

function need(bool $ok,string $why): void {if(!$ok)throw new RuntimeException($why);}
if (!in_array('sqlite',PDO::getAvailableDrivers(),true))
    throw new RuntimeException('sqlite PDO required for bounded status batch test');
$pdo=new PDO('sqlite::memory:');
$pdo->setAttribute(PDO::ATTR_ERRMODE,PDO::ERRMODE_EXCEPTION);
$pdo->exec('CREATE TABLE tracks (
    id INTEGER PRIMARY KEY, service TEXT NOT NULL, service_track_id TEXT NOT NULL,
    artist TEXT NOT NULL,title TEXT NOT NULL,album TEXT NOT NULL,
    duration_ms INTEGER NOT NULL)');
$pdo->exec('CREATE TABLE track_replacements (
    id INTEGER PRIMARY KEY,track_id INTEGER NOT NULL,status TEXT NOT NULL,
    is_active INTEGER NOT NULL DEFAULT 0,disabled_at TEXT NULL)');
$put=$pdo->prepare('INSERT INTO tracks VALUES (?,?,?,?,?,?,?)');
$put->execute([1,'yandex','50163063','SLIMUS, Ай-Q, IGNAT BEATZ','Крылья','Холодно',284400]);
$put->execute([2,'yandex','50163052','SLIMUS','Крылья','Мимими',272000]);
$put->execute([3,'yandex','50160000','Другой','Повтор','Другое',145000]);
$pdo->exec("INSERT INTO track_replacements VALUES
    (1,1,'approved',1,NULL),(2,2,'approved',1,NULL),(3,3,'pending',0,NULL)");
$api=new TrackUploadStatusService($pdo);
function candidate(string $title,string $artist,string $album,int $duration): string {
    return 'tracks/version-status-by-metadata?service=yandex&title='.rawurlencode($title)
        .'&artist='.rawurlencode($artist).'&album='.rawurlencode($album)
        .'&duration_ms='.$duration;
}
function batch(array $candidates): string {
    return rtrim(strtr(base64_encode(gzencode(implode("\n",$candidates),6)),'+/','-_'),'=');
}
$raw=candidate('Крылья (Другая версия)','SLIMUS, Ай-Q, IGNAT BEATZ','Холодно',284400);
$matched=candidate('Крылья','SLIMUS, Ай-Q, IGNAT BEATZ','Холодно',284400);
$other=candidate('Крылья','SLIMUS','Мимими',272000);
$replies=$api->resolveMetadataBatch('yandex',batch([$raw,$matched]));
need($replies['track_id']==='50163063'&&$replies['status']==='approved',
    'strict alternative album and credits match');
$first=$api->resolveMetadataBatch('yandex',batch([$matched,$other]));
need($first['track_id']==='50163063','raw exact is authoritative');
$ambiguous=$api->resolveMetadataBatch('yandex',batch([$raw,$matched,$other]));
need($ambiguous['status']==='unknown'&&$ambiguous['reason']==='ambiguous'
    &&!isset($ambiguous['track_id']),'ambiguous alternative is NOT approved');
$missing=$api->resolveMetadataBatch('yandex',batch([$raw,
    candidate('Неизвестная','SLIMUS','Холодно',284400)]));
need($missing['status']==='unknown'&&$missing['reason']==='not_indexed',
    'missing stays unknown');
foreach (['!!!',batch([$raw,$raw]),batch([$raw]),
    batch(array_fill(0,37,$raw))] as $input) {
    try {$api->resolveMetadataBatch('yandex',$input);throw new RuntimeException('INVALID_ACCEPTED');}
    catch (InvalidArgumentException $expected) {}
}
echo "PASS: bounded single-call edition-safe metadata batch and malformed request guards\n";
