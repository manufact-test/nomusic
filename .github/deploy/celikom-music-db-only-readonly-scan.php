<?php
declare(strict_types=1);

if (PHP_SAPI !== 'cli' || $argc !== 7) {
    fwrite(STDERR, "CELIKOM_DB_ONLY_ARGUMENTS_INVALID\n");
    exit(64);
}
ini_set('display_errors', '0');
error_reporting(E_ALL);

$app = $argv[1];
$stage = $argv[2];
$manifestPath = $argv[3];
$exceptionsPath = $argv[4];
$batchesPath = $argv[5];
$remainingPath = $argv[6];

function stopScan(string $reason, int $code = 1): never
{
    fwrite(STDERR, "CELIKOM_DB_ONLY_FATAL=" . $reason . PHP_EOL);
    exit($code);
}
function readJsonFile(string $path, int $maxBytes): array
{
    if (is_link($path) || !is_file($path) || realpath($path) !== $path) {
        throw new RuntimeException('unsafe_json_file');
    }
    $size = filesize($path);
    if ($size === false || $size < 2 || $size > $maxBytes) {
        throw new RuntimeException('json_file_size_invalid');
    }
    $value = json_decode((string) file_get_contents($path), true, 512, JSON_THROW_ON_ERROR);
    if (!is_array($value)) {
        throw new RuntimeException('json_root_not_array');
    }
    return $value;
}
function isTrackId(mixed $id): bool
{
    return (is_string($id) || is_int($id))
        ? preg_match('/^[1-9][0-9]{0,19}$/D', (string) $id) === 1
        : false;
}
function normText(string $value): string
{
    $value = mb_strtolower(trim($value), 'UTF-8');
    $value = preg_replace('/[\p{P}\p{S}\s]+/u', ' ', $value) ?? $value;
    return trim(preg_replace('/\s+/u', ' ', $value) ?? $value);
}
function normArtist(string $value): string
{
    $value = normText($value);
    $value = preg_replace('/\b(х|x|feat|ft|featuring)\b/u', ' ', $value) ?? $value;
    return trim(preg_replace('/\s+/u', ' ', $value) ?? $value);
}
function nameKey(string $artist, string $title): string
{
    return normArtist($artist) . '|' . normText($title);
}
function addIndex(array &$idIndex, array &$nameIndex, string $id, string $artist, string $title, string $source): void
{
    if (isTrackId($id)) {
        $idIndex[$id][] = $source;
    }
    if (trim($artist) !== '' && trim($title) !== '') {
        $key = nameKey($artist, $title);
        if ($key !== '|') {
            $nameIndex[$key][] = ['track_id' => $id, 'source' => $source];
        }
    }
}
function collectBatchIds(array $batches): array
{
    if (isset($batches['batches']) && is_array($batches['batches'])) {
        $batches = $batches['batches'];
    }
    $ids = [];
    foreach ($batches as $batch) {
        if (!is_array($batch)) continue;
        foreach (['track_ids', 'yandex_track_ids', 'imported_track_ids'] as $key) {
            foreach (($batch[$key] ?? []) as $value) {
                if (isTrackId($value)) $ids[(string) $value] = true;
            }
        }
        foreach (['records', 'selected', 'imported', 'items'] as $key) {
            foreach (($batch[$key] ?? []) as $item) {
                if (!is_array($item)) continue;
                foreach (['track_id', 'service_track_id', 'id'] as $idKey) {
                    if (isset($item[$idKey]) && isTrackId($item[$idKey])) {
                        $ids[(string) $item[$idKey]] = true;
                    }
                }
            }
        }
    }
    return $ids;
}
function collectRemainingIds(array $remaining): array
{
    $ids = [];
    $items = $remaining['candidates'] ?? [];
    if (!is_array($items)) return $ids;
    foreach ($items as $item) {
        if (!is_array($item)) continue;
        foreach (['track_id', 'service_track_id', 'id', 'yandex_track_id'] as $key) {
            if (isset($item[$key]) && isTrackId($item[$key])) {
                $ids[(string) $item[$key]] = true;
            }
        }
    }
    return $ids;
}

$pdo = null;
try {
    if (realpath($stage) !== $stage || is_link($stage) ||
        preg_match('~^/srv/celikom/data/\.celikom-music-db-only-readonly\.[A-Za-z0-9]+$~D', $stage) !== 1) {
        throw new RuntimeException('unsafe_private_staging');
    }
    if (realpath($app) !== $app || $app !== '/srv/celikom/app/staging-20261122' ||
        !is_file($app . '/bootstrap.php') || is_link($app . '/bootstrap.php') ||
        !is_file($app . '/config/app.php') || is_link($app . '/config/app.php')) {
        throw new RuntimeException('unsafe_current_app');
    }
    foreach ([$manifestPath, $exceptionsPath, $batchesPath, $remainingPath] as $path) {
        if (!str_starts_with($path, $stage . '/') || is_link($path) || !is_file($path) || realpath($path) !== $path) {
            throw new RuntimeException('unsafe_stage_input');
        }
    }

    $manifest = readJsonFile($manifestPath, 8000000);
    $exceptions = readJsonFile($exceptionsPath, 20000000);
    $batches = readJsonFile($batchesPath, 8000000);
    $remaining = readJsonFile($remainingPath, 8000000);
    $candidates = $manifest['candidates'] ?? null;
    if (($manifest['purpose'] ?? '') !== 'read_only_celikom_db_only_check' ||
        ($manifest['no_database_writes'] ?? false) !== true ||
        ($manifest['no_ledger_writes'] ?? false) !== true ||
        ($manifest['no_imports'] ?? false) !== true ||
        ($manifest['no_approvals'] ?? false) !== true ||
        ($manifest['no_external_provider_requests'] ?? false) !== true ||
        !is_array($candidates) || count($candidates) < 1 || count($candidates) > 5000 ||
        (int) ($manifest['candidate_count'] ?? 0) !== count($candidates)) {
        throw new RuntimeException('db_only_manifest_invalid');
    }

    $seenIds = [];
    $candidateNameIndex = [];
    $candidateShaIndex = [];
    foreach ($candidates as $candidate) {
        if (!is_array($candidate) || !isTrackId($candidate['id'] ?? null)) {
            throw new RuntimeException('candidate_id_invalid');
        }
        $id = (string) $candidate['id'];
        if (isset($seenIds[$id])) throw new RuntimeException('candidate_id_duplicate');
        $seenIds[$id] = true;
        $artist = trim((string) ($candidate['artist'] ?? ''));
        $title = trim((string) ($candidate['title'] ?? ''));
        $sha = strtolower(trim((string) ($candidate['audio_sha256'] ?? '')));
        if ($artist === '' || $title === '' || !preg_match('/^[a-f0-9]{64}$/D', $sha)) {
            throw new RuntimeException('candidate_metadata_or_sha_invalid');
        }
        $candidateNameIndex[nameKey($artist, $title)][] = $id;
        $candidateShaIndex[$sha][] = $id;
    }

    require_once $app . '/bootstrap.php';
    $cfg = require $app . '/config/app.php';
    if (($cfg['environment'] ?? '') !== 'production' || ($cfg['storage_driver'] ?? '') !== 'local') {
        throw new RuntimeException('unexpected_live_environment');
    }
    $pdo = \Celikom\Database\Connection::open($cfg);
    $database = (string) $pdo->query('SELECT DATABASE()')->fetchColumn();
    if ($database !== 'celikom_cutover_20261124') {
        throw new RuntimeException('unexpected_live_database');
    }

    $pdo->exec('START TRANSACTION READ ONLY');
    $tracksRows = $pdo->query("SELECT service_track_id,artist,title FROM tracks WHERE service='yandex'")->fetchAll(PDO::FETCH_ASSOC);
    $requestRows = $pdo->query("SELECT service_track_id,artist,title FROM track_requests WHERE service='yandex'")->fetchAll(PDO::FETCH_ASSOC);
    $tombstoneRows = $pdo->query("SELECT b.service_track_id,t.artist,t.title FROM bulk_moderation_tombstones b LEFT JOIN track_replacements r ON r.id=b.replacement_id LEFT JOIN tracks t ON t.id=r.track_id WHERE b.service='yandex'")->fetchAll(PDO::FETCH_ASSOC);
    $assetHashes = $pdo->query('SELECT sha256 FROM audio_assets')->fetchAll(PDO::FETCH_COLUMN);
    $pdo->rollBack();

    $tracksById = $requestsById = $tombstonesById = [];
    $tracksByName = $requestsByName = $tombstonesByName = [];
    foreach ($tracksRows as $row) {
        addIndex($tracksById, $tracksByName, (string) $row['service_track_id'], (string) $row['artist'], (string) $row['title'], 'tracks');
    }
    foreach ($requestRows as $row) {
        addIndex($requestsById, $requestsByName, (string) $row['service_track_id'], (string) $row['artist'], (string) $row['title'], 'track_requests');
    }
    foreach ($tombstoneRows as $row) {
        addIndex($tombstonesById, $tombstonesByName, (string) $row['service_track_id'], (string) ($row['artist'] ?? ''), (string) ($row['title'] ?? ''), 'bulk_moderation_tombstones');
    }

    $assetHashSet = [];
    foreach ($assetHashes as $hash) {
        if (is_string($hash) && preg_match('/^[a-f0-9]{64}$/D', strtolower($hash))) {
            $assetHashSet[strtolower($hash)] = true;
        }
    }
    $exceptionEntries = $exceptions['entries'] ?? [];
    if (!is_array($exceptionEntries)) throw new RuntimeException('exceptions_ledger_schema_invalid');
    $exceptionIds = $exceptionNames = [];
    foreach ($exceptionEntries as $entry) {
        if (!is_array($entry)) continue;
        $id = (string) ($entry['track_id'] ?? $entry['service_track_id'] ?? '');
        addIndex($exceptionIds, $exceptionNames, $id, (string) ($entry['artist'] ?? ''), (string) ($entry['title'] ?? ''), 'exceptions.json');
    }
    $batchIds = collectBatchIds($batches);
    $remainingIds = collectRemainingIds($remaining);

    $results = [];
    $dbClear = 0;
    $blocked = 0;
    $assetShaMatches = 0;
    $candidateShaDuplicates = 0;
    foreach ($candidates as $candidate) {
        $id = (string) $candidate['id'];
        $artist = trim((string) $candidate['artist']);
        $title = trim((string) $candidate['title']);
        $sha = strtolower((string) $candidate['audio_sha256']);
        $key = nameKey($artist, $title);

        $idConflicts = [
            'tracks' => isset($tracksById[$id]),
            'track_requests' => isset($requestsById[$id]),
            'tombstones' => isset($tombstonesById[$id]),
            'exceptions' => isset($exceptionIds[$id]),
            'batch_history' => isset($batchIds[$id]),
            'legacy_remaining' => isset($remainingIds[$id]),
        ];
        $nameConflicts = [
            'tracks' => $key !== '|' && isset($tracksByName[$key]),
            'track_requests' => $key !== '|' && isset($requestsByName[$key]),
            'tombstones' => $key !== '|' && isset($tombstonesByName[$key]),
            'exceptions' => $key !== '|' && isset($exceptionNames[$key]),
        ];
        $assetShaExists = isset($assetHashSet[$sha]);
        $sameCandidateIds = array_values(array_filter($candidateShaIndex[$sha] ?? [], static fn(string $x): bool => $x !== $id));
        $sameNameCandidateIds = array_values(array_filter($candidateNameIndex[$key] ?? [], static fn(string $x): bool => $x !== $id));

        $reasons = [];
        foreach ($idConflicts as $where => $flag) if ($flag) $reasons[] = 'track_id_already_present_' . $where;
        foreach ($nameConflicts as $where => $flag) if ($flag) $reasons[] = 'artist_title_already_present_' . $where;
        if ($assetShaExists) $reasons[] = 'audio_sha256_already_exists_in_celikom';
        if ($sameCandidateIds) $reasons[] = 'audio_sha256_duplicates_ready_candidate';
        if ($sameNameCandidateIds) $reasons[] = 'artist_title_duplicates_ready_candidate';

        $hasConflict = $reasons !== [];
        if ($hasConflict) $blocked++; else $dbClear++;
        if ($assetShaExists) $assetShaMatches++;
        if ($sameCandidateIds) $candidateShaDuplicates++;

        $results[] = [
            'track_id' => $id,
            'artist' => $artist,
            'title' => $title,
            'audio_sha256' => $sha,
            'source_file' => (string) ($candidate['source_file'] ?? ''),
            'source_provider' => (string) ($candidate['source_provider'] ?? ''),
            'id_conflicts' => $idConflicts,
            'name_conflicts' => $nameConflicts,
            'audio_sha256_exists_in_celikom' => $assetShaExists,
            'same_sha_ready_candidate_ids' => $sameCandidateIds,
            'same_name_ready_candidate_ids' => $sameNameCandidateIds,
            'db_gate_status' => $hasConflict ? 'BLOCKED' : 'DB_CLEAR',
            'reason_codes' => $reasons,
        ];
    }

    $report = [
        'schema' => 1,
        'scan_completed' => true,
        'mode' => 'READ_ONLY_DB_ONLY',
        'database' => $database,
        'candidate_count' => count($candidates),
        'db_clear_count' => $dbClear,
        'blocked_count' => $blocked,
        'audio_sha_matches_existing_assets' => $assetShaMatches,
        'candidate_sha_duplicate_groups' => $candidateShaDuplicates,
        'live_yandex_id_verification_performed' => false,
        'external_provider_requests' => 0,
        'no_external_provider_requests' => true,
        'no_database_writes' => true,
        'no_ledger_writes' => true,
        'no_imports' => true,
        'no_approvals' => true,
        'exceptions_total' => count($exceptionEntries),
        'batches_total' => isset($batches['batches']) && is_array($batches['batches']) ? count($batches['batches']) : count($batches),
        'batch_track_ids_indexed' => count($batchIds),
        'remaining_candidate_ids_indexed' => count($remainingIds),
        'live_yandex_tracks' => count($tracksRows),
        'live_yandex_requests' => count($requestRows),
        'live_yandex_tombstones' => count($tombstoneRows),
        'audio_assets_indexed' => count($assetHashSet),
        'results' => $results,
    ];
    echo 'CELIKOM_MUSIC_DB_ONLY_REPORT ' . json_encode($report, JSON_UNESCAPED_UNICODE | JSON_UNESCAPED_SLASHES | JSON_THROW_ON_ERROR) . PHP_EOL;
    echo "CELIKOM_MUSIC_DB_ONLY_SCAN_COMPLETE" . PHP_EOL;
} catch (Throwable $e) {
    if ($pdo instanceof PDO && $pdo->inTransaction()) $pdo->rollBack();
    stopScan('scan_aborted_' . preg_replace('/[^a-zA-Z0-9_.-]/', '_', $e->getMessage()), 1);
}
