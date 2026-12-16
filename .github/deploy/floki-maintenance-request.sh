#!/bin/bash
set -Eeuo pipefail
umask 077
export PATH=/usr/sbin:/usr/bin:/sbin:/bin
[[ "$(id -u)" == 0 && $# == 0 ]] || { echo A1_405_READONLY_ROOT_NO_ARGS_REQUIRED; exit 64; }
php <<'PHP'
<?php
declare(strict_types=1);
ini_set('display_errors', '0');
ini_set('log_errors', '0');
$root = '/srv/celikom/app/staging-20261122';
require $root . '/bootstrap.php';
$config = require $root . '/config/app.php';
$pdo = Celikom\Database\Connection::open($config);
try {
    $pdo->exec('SET TRANSACTION READ ONLY');
    $pdo->beginTransaction();
    $database = (string) $pdo->query('SELECT DATABASE()')->fetchColumn();
    if ($database !== 'celikom_cutover_20261124') {
        throw new RuntimeException('database_mismatch');
    }
    $stmt = $pdo->prepare("SELECT id, service, service_track_id, title, artist, album,
            duration_ms, HEX(title) AS title_hex, HEX(artist) AS artist_hex,
            HEX(album) AS album_hex, CHAR_LENGTH(title) AS title_chars,
            CHAR_LENGTH(artist) AS artist_chars, CHAR_LENGTH(album) AS album_chars
        FROM tracks
        WHERE service = ? AND service_track_id = ?
        LIMIT 2");
    $stmt->execute(['yandex', '42498648']);
    $rows = $stmt->fetchAll(PDO::FETCH_ASSOC);
    $status = null;
    if (count($rows) === 1) {
        $status = (new Celikom\Application\TrackUploadStatusService($pdo))
            ->state('yandex', '42498648');
    }
    echo json_encode([
        'check' => 'a1_405_catalogue_track_readonly',
        'database' => $database,
        'transaction_read_only' => true,
        'service_track_id' => '42498648',
        'row_count' => count($rows),
        'rows' => $rows,
        'status_state' => $status,
    ], JSON_THROW_ON_ERROR | JSON_UNESCAPED_UNICODE | JSON_UNESCAPED_SLASHES), PHP_EOL;
} catch (Throwable $error) {
    echo json_encode([
        'check' => 'a1_405_catalogue_track_readonly_failed',
        'reason' => in_array($error->getMessage(), ['database_mismatch'], true)
            ? $error->getMessage() : 'readonly_query_failed',
    ], JSON_THROW_ON_ERROR), PHP_EOL;
    exit(1);
} finally {
    if ($pdo instanceof PDO && $pdo->inTransaction()) {
        $pdo->rollBack();
    }
}
PHP
echo A1_405_READONLY_CATALOGUE_LOOKUP_COMPLETE
