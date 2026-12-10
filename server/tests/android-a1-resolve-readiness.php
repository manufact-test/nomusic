<?php

declare(strict_types=1);

require dirname(__DIR__) . '/bootstrap.php';

use Celikom\Admin\ResolveReadinessService;
use Celikom\Storage\StorageAdapter;

function readinessEnsure(bool $ok, string $reason): void
{
    if (!$ok) throw new RuntimeException($reason);
}

if (!in_array('sqlite', PDO::getAvailableDrivers(), true)) {
    fwrite(STDERR, "SQLite driver required for isolated readiness test\n");
    exit(2);
}

$pdo = new PDO('sqlite::memory:', null, null, [PDO::ATTR_ERRMODE => PDO::ERRMODE_EXCEPTION]);
$pdo->exec('CREATE TABLE tracks (id INTEGER PRIMARY KEY, service TEXT, service_track_id TEXT)');
$pdo->exec('CREATE TABLE audio_assets (
    id INTEGER PRIMARY KEY, storage_driver TEXT, storage_key TEXT, mime_type TEXT, size_bytes INTEGER)');
$pdo->exec('CREATE TABLE track_replacements (
    id INTEGER PRIMARY KEY, track_id INTEGER, audio_asset_id INTEGER,
    status TEXT, is_active INTEGER, disabled_at TEXT)');
$pdo->exec("INSERT INTO tracks VALUES (1,'yandex','123'),(2,'yandex','456')");
$pdo->exec("INSERT INTO audio_assets VALUES (9,'local','fixture-good','audio/mpeg',4096),
    (10,'local','fixture-other','audio/mpeg',4096)");
$pdo->exec("INSERT INTO track_replacements VALUES
    (42,1,9,'approved',1,NULL),(43,2,10,'pending',0,NULL)");
$storage = new class implements StorageAdapter {
    public array $available = ['fixture-good' => true, 'fixture-other' => true];
    public array $sizes = ['fixture-good' => 4096, 'fixture-other' => 4096];
    public function put(string $key, mixed $source): void { throw new LogicException('read_only'); }
    public function openStream(string $key): mixed { throw new LogicException('read_only'); }
    public function exists(string $key): bool { return $this->available[$key] ?? false; }
    public function delete(string $key): void { throw new LogicException('read_only'); }
    public function move(string $from, string $to): void { throw new LogicException('read_only'); }
    public function getSize(string $key): int { return $this->sizes[$key] ?? throw new RuntimeException('missing'); }
    public function getMimeType(string $key): string { throw new LogicException('not_needed'); }
};
$service = new ResolveReadinessService($pdo, $storage);
$check = static function(string $track, string $reason, bool $resolve, bool $range, bool $android) use ($service): void {
    $value = $service->inspect($track);
    readinessEnsure($value['reason'] === $reason, 'wrong reason: '.$reason);
    readinessEnsure($value['resolve_default'] === $resolve && $value['range_ready'] === $range
        && $value['android_a1_ready'] === $android, 'wrong readiness states: '.$reason);
    readinessEnsure(!isset($value['audio_url']) && !isset($value['storage_key'])
        && !isset($value['session_id']), 'private data exposed');
};
$check('999', 'TRACK_NOT_REGISTERED', false, false, false);
$check('456', 'NO_ACTIVE_APPROVED', false, false, false);
$check('123', 'READY_MP3', true, true, true);
readinessEnsure($service->inspect('123')['versions'] === 1, 'versions count');
$pdo->exec("UPDATE audio_assets SET mime_type='audio/mp4' WHERE id=9");
$check('123', 'M4A_REQUIRES_CLIENT_SUPPORT', false, false, false);
$pdo->exec("UPDATE audio_assets SET mime_type='audio/mpeg',storage_driver='s3' WHERE id=9");
$check('123', 'NONLOCAL_STORAGE', false, false, false);
$pdo->exec("UPDATE audio_assets SET storage_driver='local' WHERE id=9");
$storage->available['fixture-good'] = false;
$check('123', 'AUDIO_FILE_MISSING', false, false, false);
$storage->available['fixture-good'] = true;
$storage->sizes['fixture-good'] = 4100;
$check('123', 'AUDIO_SIZE_MISMATCH', true, false, false);
$storage->sizes['fixture-good'] = 4096;
$pdo->exec("UPDATE audio_assets SET mime_type='audio/wav' WHERE id=9");
$check('123', 'ANDROID_A1_REQUIRES_MP3', true, true, false);
$pdo->exec("UPDATE audio_assets SET mime_type='audio/mpeg' WHERE id=9");
$pdo->exec("UPDATE track_replacements SET is_active=0 WHERE id=42");
$check('123', 'NO_ACTIVE_APPROVED', false, false, false);
$pdo->exec("UPDATE track_replacements SET is_active=1 WHERE id=42");
$pdo->exec("DELETE FROM audio_assets WHERE id=9");
$check('123', 'AUDIO_ASSET_ROW_MISSING', false, false, false);
try {
    $service->inspect('abc');
    throw new RuntimeException('invalid track accepted');
} catch (InvalidArgumentException $e) {
    readinessEnsure($e->getMessage() === 'invalid_track', 'invalid track error');
}
$admin = file_get_contents(dirname(__DIR__) . '/src/Admin/AdminPanel.php');
readinessEnsure(is_string($admin)
    && str_contains($admin, "\$admin['role'] === 'owner' ? \$this->resolveReadinessBox(\$query)"),
    'owner-only integration missing');
echo "PASS: read-only owner admin tracks missing/pending/MP3/M4A/storage/Range/A1 independently, without secrets or writes\n";
