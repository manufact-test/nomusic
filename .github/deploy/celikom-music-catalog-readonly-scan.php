<?php
declare(strict_types=1);

if (PHP_SAPI !== 'cli' || $argc !== 7) {
    fwrite(STDERR, "CELIKOM_CATALOG_SCAN_ARGUMENTS_INVALID\n");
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
    fwrite(STDERR, "CELIKOM_CATALOG_SCAN_FATAL=" . $reason . PHP_EOL);
    exit($code);
}
function readJsonFile(string $path, int $maxBytes = 25000000): array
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
    return is_string($id) || is_int($id)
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
        if (!is_array($batch)) {
            continue;
        }
        foreach (['track_ids', 'yandex_track_ids', 'imported_track_ids'] as $key) {
            foreach (($batch[$key] ?? []) as $value) {
                if (isTrackId($value)) {
                    $ids[(string) $value] = true;
                }
            }
        }
        foreach (['records', 'selected', 'imported', 'items'] as $key) {
            foreach (($batch[$key] ?? []) as $item) {
                if (!is_array($item)) {
                    continue;
                }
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
function curlFetch(string $url, string $destination, int $timeout = 90, bool $failOnHttpError = true, ?string $referer = null): array
{
    $headersPath = $destination . '.headers';
    $stderrPath = $destination . '.stderr';
    $host = (string) parse_url($url, PHP_URL_HOST);
    $ips = $host === 'raw.githubusercontent.com'
        ? ['185.199.108.133', '185.199.109.133', '185.199.110.133', '185.199.111.133']
        : [null];
    $last = ['ok' => false, 'http' => 0, 'effective_url' => $url, 'rc' => 99, 'headers' => ''];
    foreach ($ips as $ip) {
        @unlink($destination);
        @unlink($headersPath);
        @unlink($stderrPath);
        $cmd = '/usr/bin/curl --silent --show-error --location --max-redirs 8'
            . ' --connect-timeout 12 --max-time ' . max(5, min(180, $timeout)) . ' --max-filesize 30000000'
            . ' --proto =https --proto-redir =https'
            . ' --user-agent ' . escapeshellarg('Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/131.0.0.0 Safari/537.36')
            . ' --header ' . escapeshellarg('Accept: text/html,application/xhtml+xml;q=0.9,*/*;q=0.8')
            . ' --header ' . escapeshellarg('Accept-Language: ru-RU,ru;q=0.9,en;q=0.8')
            . ' --dump-header ' . escapeshellarg($headersPath)
            . ' --output ' . escapeshellarg($destination)
            . ' --write-out ' . escapeshellarg("%{http_code}\t%{url_effective}");
        if ($failOnHttpError) {
            $cmd .= ' --fail';
        }
        if ($referer !== null && str_starts_with($referer, 'https://')) {
            $cmd .= ' --referer ' . escapeshellarg($referer);
        }
        if ($ip !== null) {
            $cmd .= ' --resolve ' . escapeshellarg('raw.githubusercontent.com:443:' . $ip);
        }
        $cmd .= ' ' . escapeshellarg($url) . ' 2>' . escapeshellarg($stderrPath);
        $output = [];
        $rc = 0;
        exec($cmd, $output, $rc);
        $lastLine = $output ? (string) end($output) : '';
        $parts = explode("\t", $lastLine, 2);
        $http = isset($parts[0]) ? (int) $parts[0] : 0;
        $effective = $parts[1] ?? $url;
        $headers = is_file($headersPath) ? (string) file_get_contents($headersPath) : '';
        $last = [
            'ok' => $rc === 0 && $http >= 200 && $http < 300 && is_file($destination),
            'http' => $http,
            'effective_url' => $effective,
            'rc' => $rc,
            'headers' => $headers,
        ];
        if ($last['ok']) {
            return $last;
        }
    }
    return $last;
}
function resolveHfCommit(string $repo, string $stage, array &$cache): ?string
{
    if (array_key_exists($repo, $cache)) {
        return $cache[$repo];
    }
    $safeRepo = preg_match('~^[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+$~D', $repo) === 1;
    if (!$safeRepo) {
        $cache[$repo] = null;
        return null;
    }
    $path = $stage . '/hf-refs-' . substr(hash('sha256', $repo), 0, 12) . '.json';
    $r = curlFetch('https://huggingface.co/api/datasets/' . $repo . '/refs', $path, 25, true);
    if (!$r['ok']) {
        $cache[$repo] = null;
        return null;
    }
    try {
        $json = readJsonFile($path, 2000000);
        foreach (($json['branches'] ?? []) as $branch) {
            if (($branch['name'] ?? '') === 'main') {
                $sha = (string) ($branch['targetCommit'] ?? $branch['target_commit'] ?? '');
                if (preg_match('/^[a-f0-9]{40}$/D', $sha)) {
                    $cache[$repo] = $sha;
                    return $sha;
                }
            }
        }
    } catch (Throwable) {
    }
    $cache[$repo] = null;
    return null;
}
function resolveGithubCommit(string $repo, string $ref, string $stage, array &$cache): ?string
{
    $key = $repo . '@' . $ref;
    if (isset($cache[$key])) {
        return $cache[$key];
    }
    if (preg_match('/^[a-f0-9]{40}$/D', $ref)) {
        $cache[$key] = $ref;
        return $ref;
    }
    if (preg_match('~^[A-Za-z0-9_.-]+/[A-Za-z0-9_.-]+$~D', $repo) !== 1) {
        $cache[$key] = null;
        return null;
    }
    $path = $stage . '/gh-ref-' . substr(hash('sha256', $key), 0, 12) . '.json';
    $r = curlFetch('https://api.github.com/repos/' . $repo . '/commits/' . rawurlencode($ref), $path, 25, true);
    if ($r['ok']) {
        try {
            $json = readJsonFile($path, 2000000);
            $sha = (string) ($json['sha'] ?? '');
            if (preg_match('/^[a-f0-9]{40}$/D', $sha)) {
                $cache[$key] = $sha;
                return $sha;
            }
        } catch (Throwable) {
        }
    }
    $cache[$key] = null;
    return null;
}
function findTrackObject(mixed $node, string $id): ?array
{
    if (!is_array($node)) {
        return null;
    }
    if (isset($node['id'], $node['title']) && (string) $node['id'] === $id) {
        return $node;
    }
    foreach ($node as $child) {
        if (is_array($child)) {
            $found = findTrackObject($child, $id);
            if ($found !== null) {
                return $found;
            }
        }
    }
    return null;
}
function yandexTrackFromJson(string $path, string $id, bool $allowMissingId = false): ?array
{
    if (!is_file($path) || filesize($path) === 0 || filesize($path) > 8000000) {
        return null;
    }
    try {
        $data = json_decode((string) file_get_contents($path), true, 256, JSON_THROW_ON_ERROR);
    } catch (Throwable) {
        return null;
    }
    $track = findTrackObject($data, $id);
    if ($track === null && $allowMissingId && is_array($data['track'] ?? null)) {
        $candidate = $data['track'];
        $candidateId = (string) ($candidate['id'] ?? '');
        if (isset($candidate['title']) &&
            ($candidateId === '' || $candidateId === $id || str_starts_with($candidateId, $id . ':'))) {
            $track = $candidate;
        }
    }
    if ($track === null) {
        return null;
    }
    $returnedId = (string) ($track['id'] ?? '');
    if ($returnedId !== '' && $returnedId !== $id && !str_starts_with($returnedId, $id . ':')) {
        return null;
    }
    $artists = [];
    foreach (($track['artists'] ?? []) as $artist) {
        if (is_array($artist) && isset($artist['name']) && is_string($artist['name'])) {
            $artists[] = trim($artist['name']);
        } elseif (is_string($artist)) {
            $artists[] = trim($artist);
        }
    }
    $artistText = implode(', ', array_values(array_unique(array_filter($artists))));
    $title = trim((string) ($track['title'] ?? ''));
    $duration = $track['durationMs'] ?? $track['duration_ms'] ?? null;
    return [
        'id_verified' => true,
        'id_verification_method' => $returnedId !== '' ? 'yandex_response_track_id' : 'exact_yandex_track_handler_request',
        'metadata_verified' => $title !== '' && $artistText !== '',
        'artist' => $artistText,
        'title' => $title,
        'duration_ms' => is_numeric($duration) ? (int) $duration : null,
        'method' => $allowMissingId ? 'yandex_track_handler_json' : 'yandex_api_json',
    ];
}

function htmlMeta(string $html, string $property): string
{
    $p = preg_quote($property, '/');
    if (preg_match('/<meta\b[^>]*(?:property|name)=["\']' . $p . '["\'][^>]*content=["\']([^"\']*)["\'][^>]*>/i', $html, $m)) {
        return html_entity_decode(strip_tags($m[1]), ENT_QUOTES | ENT_HTML5, 'UTF-8');
    }
    if (preg_match('/<meta\b[^>]*content=["\']([^"\']*)["\'][^>]*(?:property|name)=["\']' . $p . '["\'][^>]*>/i', $html, $m)) {
        return html_entity_decode(strip_tags($m[1]), ENT_QUOTES | ENT_HTML5, 'UTF-8');
    }
    return '';
}
function yandexRequestId(): string
{
    $bytes = random_bytes(16);
    $bytes[6] = chr((ord($bytes[6]) & 0x0f) | 0x40);
    $bytes[8] = chr((ord($bytes[8]) & 0x3f) | 0x80);
    $hex = bin2hex($bytes);
    return substr($hex, 0, 8) . '-' . substr($hex, 8, 4) . '-' .
        substr($hex, 12, 4) . '-' . substr($hex, 16, 4) . '-' . substr($hex, 20, 12);
}

function curlYandexPostTrack(string $id, string $destination): array
{
    $headersPath = $destination . '.headers';
    $stderrPath = $destination . '.stderr';
    @unlink($destination);
    @unlink($headersPath);
    @unlink($stderrPath);
    $cmd = '/usr/bin/curl --silent --show-error --location --max-redirs 5'
        . ' --connect-timeout 12 --max-time 25 --max-filesize 8000000'
        . ' --proto =https --proto-redir =https'
        . ' --user-agent ' . escapeshellarg('Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36')
        . ' --header ' . escapeshellarg('Accept: application/json')
        . ' --header ' . escapeshellarg('Origin: https://music.yandex.ru')
        . ' --header ' . escapeshellarg('Referer: https://music.yandex.ru/')
        . ' --header ' . escapeshellarg('X-Requested-With: XMLHttpRequest')
        . ' --header ' . escapeshellarg('X-Retpath-Y: https://music.yandex.ru/')
        . ' --header ' . escapeshellarg('x-request-id: ' . yandexRequestId())
        . ' --header ' . escapeshellarg('x-yandex-music-client: YandexMusicWebNext/1.0.0')
        . ' --header ' . escapeshellarg('x-yandex-music-without-invocation-info: 1')
        . ' --header ' . escapeshellarg('accept-language: en')
        . ' --form-string ' . escapeshellarg('trackIds=' . $id)
        . ' --dump-header ' . escapeshellarg($headersPath)
        . ' --output ' . escapeshellarg($destination)
        . ' --write-out ' . escapeshellarg("%{http_code}\t%{url_effective}")
        . ' ' . escapeshellarg('https://api.music.yandex.ru/tracks')
        . ' 2>' . escapeshellarg($stderrPath);
    $output = [];
    $rc = 0;
    exec($cmd, $output, $rc);
    $lastLine = $output ? (string) end($output) : '';
    $parts = explode("\t", $lastLine, 2);
    $http = isset($parts[0]) ? (int) $parts[0] : 0;
    $effective = $parts[1] ?? 'https://api.music.yandex.ru/tracks';
    return [
        'ok' => $rc === 0 && $http >= 200 && $http < 300 && is_file($destination),
        'http' => $http,
        'rc' => $rc,
        'effective_url' => $effective,
        'headers' => is_file($headersPath) ? (string) file_get_contents($headersPath) : '',
    ];
}

function curlYandexSearch(string $query, string $destination): array
{
    $headersPath = $destination . '.headers';
    $stderrPath = $destination . '.stderr';
    @unlink($destination);
    @unlink($headersPath);
    @unlink($stderrPath);
    $url = 'https://api.music.yandex.ru/search?text=' . rawurlencode($query) . '&type=track&page=0';
    $cmd = '/usr/bin/curl --silent --show-error --location --max-redirs 5'
        . ' --connect-timeout 12 --max-time 25 --max-filesize 8000000'
        . ' --proto =https --proto-redir =https'
        . ' --user-agent ' . escapeshellarg('Mozilla/5.0 (Windows NT 10.0; Win64; x64) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/158.0.0.0 Safari/537.36')
        . ' --header ' . escapeshellarg('Accept: application/json')
        . ' --header ' . escapeshellarg('Origin: https://music.yandex.ru')
        . ' --header ' . escapeshellarg('Referer: https://music.yandex.ru/')
        . ' --header ' . escapeshellarg('X-Requested-With: XMLHttpRequest')
        . ' --header ' . escapeshellarg('X-Retpath-Y: https://music.yandex.ru/')
        . ' --header ' . escapeshellarg('x-request-id: ' . yandexRequestId())
        . ' --header ' . escapeshellarg('x-yandex-music-client: YandexMusicWebNext/1.0.0')
        . ' --header ' . escapeshellarg('x-yandex-music-without-invocation-info: 1')
        . ' --header ' . escapeshellarg('accept-language: en')
        . ' --dump-header ' . escapeshellarg($headersPath)
        . ' --output ' . escapeshellarg($destination)
        . ' --write-out ' . escapeshellarg("%{http_code}\t%{url_effective}")
        . ' ' . escapeshellarg($url)
        . ' 2>' . escapeshellarg($stderrPath);
    $output = [];
    $rc = 0;
    exec($cmd, $output, $rc);
    $lastLine = $output ? (string) end($output) : '';
    $parts = explode("\t", $lastLine, 2);
    $http = isset($parts[0]) ? (int) $parts[0] : 0;
    return [
        'ok' => $rc === 0 && $http >= 200 && $http < 300 && is_file($destination),
        'http' => $http,
        'rc' => $rc,
        'effective_url' => $parts[1] ?? $url,
        'headers' => is_file($headersPath) ? (string) file_get_contents($headersPath) : '',
    ];
}

function verifyYandexTrack(string $id, string $artist, string $title, string $stage): array
{
    $attempts = [];
    $metaPath = $stage . '/yandex-' . $id . '-modern-post.json';
    $meta = curlYandexPostTrack($id, $metaPath);
    $attempts[] = ['kind' => 'modern_post_tracks', 'http' => $meta['http'], 'rc' => $meta['rc']];
    if ($meta['http'] === 200) {
        $found = yandexTrackFromJson($metaPath, $id, false);
        if ($found !== null) {
            $found['method'] = 'yandex_modern_post_tracks';
            $found['attempts'] = $attempts;
            return $found;
        }
    }

    if ($artist !== '' && $title !== '') {
        $query = trim($artist . ' ' . $title);
        $searchPath = $stage . '/yandex-' . $id . '-modern-search.json';
        $search = curlYandexSearch($query, $searchPath);
        $attempts[] = ['kind' => 'modern_search', 'http' => $search['http'], 'rc' => $search['rc']];
        if ($search['http'] === 200) {
            $found = yandexTrackFromJson($searchPath, $id, false);
            if ($found !== null) {
                $found['method'] = 'yandex_modern_search';
                $found['attempts'] = $attempts;
                return $found;
            }
        }
    }

    $pagePath = $stage . '/yandex-' . $id . '.html';
    $pageUrl = 'https://music.yandex.ru/track/' . rawurlencode($id);
    $page = curlFetch($pageUrl, $pagePath, 20, false);
    $attempts[] = ['kind' => 'track_page', 'http' => $page['http'], 'rc' => $page['rc']];
    $html = is_file($pagePath) && filesize($pagePath) <= 12000000
        ? (string) file_get_contents($pagePath)
        : '';
    $ogUrl = htmlMeta($html, 'og:url');
    $ogTitle = htmlMeta($html, 'og:title');
    $pageTitle = '';
    if (preg_match('/<title[^>]*>(.*?)<\/title>/is', $html, $m)) {
        $pageTitle = html_entity_decode(trim(strip_tags($m[1])), ENT_QUOTES | ENT_HTML5, 'UTF-8');
    }
    $idNeedle = '/track/' . $id;
    $idVerified = $page['http'] === 200 &&
        ((str_contains($ogUrl, $idNeedle)) || preg_match('~(?:music\.yandex\.(?:ru|com|kz)|yandex\.(?:ru|com|kz))/track/' . preg_quote($id, '~') . '(?:[/?#"\s]|$)~i', $html) === 1);
    $rawTitle = $ogTitle !== '' ? $ogTitle : $pageTitle;
    return [
        'id_verified' => $idVerified,
        'metadata_verified' => false,
        'artist' => '',
        'title' => '',
        'raw_page_title' => $rawTitle,
        'method' => $idVerified ? 'yandex_track_page_id' : 'yandex_page_unverified',
        'http' => $page['http'],
        'attempts' => $attempts,
    ];
}

function gitBlobSha1(string $path, int $size): ?string
{
    $handle = @fopen($path, 'rb');
    if ($handle === false) {
        return null;
    }
    $ctx = hash_init('sha1');
    hash_update($ctx, 'blob ' . $size . "\0");
    try {
        while (!feof($handle)) {
            $chunk = fread($handle, 262144);
            if ($chunk === false) {
                return null;
            }
            if ($chunk !== '') {
                hash_update($ctx, $chunk);
            }
        }
    } finally {
        fclose($handle);
    }
    return hash_final($ctx);
}
function allowedSourceUrl(string $url): bool
{
    if (!str_starts_with($url, 'https://')) {
        return false;
    }
    $host = strtolower((string) parse_url($url, PHP_URL_HOST));
    return in_array($host, [
        'raw.githubusercontent.com',
        'huggingface.co',
        'bakha.me',
        'eu.hitmoz.com',
        'ru.hitmox.com',
        'hitmoz.com',
        'hitmo.me',
        'rus.hitmotop.com',
        'rus.hitmoz.org',
        'rus.hitmos.fm',
        'dwc1.hitmos.fm',
        'plc1.hitmos.fm',
    ], true);
}

function hitmozArtistMatch(string $expected, string $actual): bool
{
    $a = normArtist($expected);
    $b = normArtist($actual);
    if ($a === '' || $b === '') {
        return false;
    }
    if ($a === $b) {
        return true;
    }
    $ta = array_values(array_filter(explode(' ', $a), static fn($v) => mb_strlen($v, 'UTF-8') > 1));
    $tb = array_values(array_filter(explode(' ', $b), static fn($v) => mb_strlen($v, 'UTF-8') > 1));
    if (!$ta || !$tb) {
        return false;
    }
    $matched = count(array_intersect($ta, $tb));
    return ($matched / max(count($ta), count($tb))) >= 0.8;
}

function hitmozDurationMs(array $song): ?int
{
    if (isset($song['seconds']) && is_numeric($song['seconds'])) {
        return max(0, (int) $song['seconds']) * 1000;
    }
    $duration = trim((string) ($song['duration'] ?? ''));
    if (preg_match('/^([0-9]{1,3}):([0-5][0-9])$/D', $duration, $m)) {
        return (((int) $m[1] * 60) + (int) $m[2]) * 1000;
    }
    return null;
}

function searchHitmoz(string $candidateId, string $artist, string $title, string $stage): array
{
    if (trim($artist) === '' || trim($title) === '') {
        return ['attempt' => ['provider' => 'HitMoz', 'attempted' => false, 'reason' => 'artist_or_title_missing'], 'matches' => []];
    }
    $query = trim($artist . ' ' . $title);
    $url = 'https://bakha.me/hitmoz/search?q=' . rawurlencode($query) . '&limit=48';
    $path = $stage . '/hitmoz-search-' . $candidateId . '.json';
    $fetch = curlFetch($url, $path, 30, false);
    $attempt = [
        'provider' => 'HitMoz',
        'attempted' => true,
        'query' => $query,
        'search_url' => $url,
        'http' => $fetch['http'],
        'rc' => $fetch['rc'],
        'matches' => [],
    ];
    if ($fetch['http'] !== 200 || !is_file($path) || filesize($path) > 8000000) {
        $attempt['reason'] = 'hitmoz_search_http_failed';
        return ['attempt' => $attempt, 'matches' => []];
    }
    try {
        $data = json_decode((string) file_get_contents($path), true, 256, JSON_THROW_ON_ERROR);
    } catch (Throwable) {
        $attempt['reason'] = 'hitmoz_search_invalid_json';
        return ['attempt' => $attempt, 'matches' => []];
    }
    $songs = is_array($data) && is_array($data['songs'] ?? null) ? $data['songs'] : [];
    $attempt['result_count'] = count($songs);
    $matches = [];
    foreach ($songs as $song) {
        if (!is_array($song)) {
            continue;
        }
        $hitArtist = trim((string) ($song['artist'] ?? ''));
        $hitTitle = trim((string) ($song['title'] ?? ''));
        $download = trim((string) ($song['download'] ?? ''));
        $titleMatch = $hitTitle !== '' && normText($hitTitle) === normText($title);
        $artistMatch = hitmozArtistMatch($artist, $hitArtist);
        if (!$titleMatch || !$artistMatch || !allowedSourceUrl($download)) {
            continue;
        }
        $matches[] = [
            'id' => (string) ($song['id'] ?? ''),
            'artist' => $hitArtist,
            'title' => $hitTitle,
            'duration_ms' => hitmozDurationMs($song),
            'download' => $download,
            'link' => trim((string) ($song['link'] ?? '')),
            'stream' => trim((string) ($song['stream'] ?? '')),
        ];
    }
    $attempt['match_count'] = count($matches);
    $attempt['matches'] = $matches;
    if (!$matches) {
        $attempt['reason'] = 'hitmoz_no_exact_artist_title_match';
    }
    return ['attempt' => $attempt, 'matches' => $matches];
}

function curlExternalAudioFetch(string $url, string $destination, ?string $referer = null, int $timeout = 150, array $mirrorHosts = []): array
{
    $path = (string) parse_url($url, PHP_URL_PATH);
    $urls = [$url];
    foreach ($mirrorHosts as $host) {
        if (is_string($host) && preg_match('/^[a-z0-9.-]+$/iD', $host) && $path !== '') {
            $candidate = 'https://' . strtolower($host) . $path;
            if (!in_array($candidate, $urls, true)) {
                $urls[] = $candidate;
            }
        }
    }
    $last = ['ok' => false, 'http' => 0, 'effective_url' => $url, 'rc' => 99, 'headers' => '', 'requested_url' => $url];
    foreach ($urls as $candidateUrl) {
        $r = curlFetch($candidateUrl, $destination, $timeout, true, $referer);
        $r['requested_url'] = $candidateUrl;
        $last = $r;
        if ($r['ok']) {
            return $r;
        }
    }
    return $last;
}

function hitmosFmPayload(string $html): string
{
    $payload = '';
    if (!preg_match_all('/self\\.__next_f\\.push\\((\\[.*?\\])\\);/s', $html, $matches)) {
        return $payload;
    }
    foreach ($matches[1] as $encoded) {
        $chunk = json_decode($encoded, true);
        if (is_array($chunk) && isset($chunk[1]) && is_string($chunk[1])) {
            $payload .= $chunk[1];
        }
    }
    return $payload;
}

function hitmosFmTrackObjects(string $payload): array
{
    $out = [];
    $offset = 0;
    $length = strlen($payload);
    while (($start = strpos($payload, '{"id":', $offset)) !== false) {
        $depth = 0;
        $inString = false;
        $escaped = false;
        $end = null;
        for ($i = $start; $i < $length; $i++) {
            $ch = $payload[$i];
            if ($inString) {
                if ($escaped) {
                    $escaped = false;
                } elseif ($ch === '\\') {
                    $escaped = true;
                } elseif ($ch === '"') {
                    $inString = false;
                }
                continue;
            }
            if ($ch === '"') {
                $inString = true;
            } elseif ($ch === '{') {
                $depth++;
            } elseif ($ch === '}') {
                $depth--;
                if ($depth === 0) {
                    $end = $i;
                    break;
                }
            }
        }
        if ($end === null) {
            $offset = $start + 6;
            continue;
        }
        $decoded = json_decode(substr($payload, $start, $end - $start + 1), true);
        if (is_array($decoded) && isset($decoded['id']) &&
            is_string($decoded['download'] ?? null) && $decoded['download'] !== '') {
            $out[(string) $decoded['id']] = $decoded;
        }
        $offset = $end + 1;
    }
    return array_values($out);
}

function hitmosFmArtistMatch(string $expected, string $actual): bool
{
    return hitmozArtistMatch($expected, $actual);
}

function searchHitmosFm(string $candidateId, string $artist, string $title, string $stage): array
{
    if (trim($artist) === '' || trim($title) === '') {
        return ['attempt' => ['provider' => 'Hitmos.fm', 'attempted' => false, 'reason' => 'artist_or_title_missing'], 'matches' => []];
    }
    $query = trim($artist . ' ' . $title);
    $url = 'https://rus.hitmos.fm/search?q=' . rawurlencode($query);
    $path = $stage . '/hitmos-fm-search-' . $candidateId . '.html';
    $fetch = curlFetch($url, $path, 30, false, 'https://rus.hitmos.fm/');
    $attempt = [
        'provider' => 'Hitmos.fm',
        'attempted' => true,
        'query' => $query,
        'search_url' => $url,
        'http' => $fetch['http'],
        'rc' => $fetch['rc'],
        'matches' => [],
    ];
    if ($fetch['http'] !== 200 || !is_file($path) || filesize($path) > 12000000) {
        $attempt['reason'] = 'hitmos_fm_search_http_failed';
        return ['attempt' => $attempt, 'matches' => []];
    }
    $html = (string) file_get_contents($path);
    $objects = hitmosFmTrackObjects(hitmosFmPayload($html));
    $matches = [];
    foreach ($objects as $song) {
        $hitArtist = trim((string) ($song['artist'] ?? ''));
        if ($hitArtist === '' && is_array($song['artists'] ?? null)) {
            $hitArtist = implode(', ', array_filter(array_map(
                static fn($artist) => is_string($artist) ? trim($artist) : trim((string) ($artist['name'] ?? '')),
                $song['artists']
            )));
        }
        $hitTitle = trim((string) ($song['title'] ?? ''));
        $download = trim((string) ($song['download'] ?? ''));
        if ($hitTitle === '' || normText($hitTitle) !== normText($title) ||
            !hitmosFmArtistMatch($artist, $hitArtist) || !allowedSourceUrl($download)) {
            continue;
        }
        $durationMs = isset($song['duration']) && is_numeric($song['duration'])
            ? max(0, (int) $song['duration']) * 1000
            : null;
        $id = (string) ($song['id'] ?? '');
        $matches[] = [
            'id' => $id,
            'artist' => $hitArtist,
            'title' => $hitTitle,
            'duration_ms' => $durationMs,
            'download' => $download,
            'link' => $id !== '' ? 'https://rus.hitmos.fm/song/' . rawurlencode($id) : '',
            'play' => trim((string) ($song['play'] ?? '')),
        ];
    }
    $attempt['result_count'] = count($objects);
    $attempt['match_count'] = count($matches);
    $attempt['matches'] = $matches;
    if (!$matches) {
        $attempt['reason'] = 'hitmos_fm_no_exact_artist_title_match';
    }
    return ['attempt' => $attempt, 'matches' => $matches];
}

function selectDynamicMatch(array $matches, ?int $referenceDurationMs): ?array
{
    if ($referenceDurationMs === null) {
        return null;
    }
    $eligible = [];
    foreach ($matches as $match) {
        $duration = $match['duration_ms'] ?? null;
        if (!is_numeric($duration)) {
            continue;
        }
        $delta = $referenceDurationMs === null ? 0 : abs((int) $duration - $referenceDurationMs);
        if ($referenceDurationMs !== null && $delta > 5000) {
            continue;
        }
        $match['_duration_delta_ms'] = $delta;
        $eligible[] = $match;
    }
    if (!$eligible) {
        return null;
    }
    usort($eligible, static fn($a, $b) => ($a['_duration_delta_ms'] ?? 0) <=> ($b['_duration_delta_ms'] ?? 0));
    unset($eligible[0]['_duration_delta_ms']);
    return $eligible[0];
}

function verifyAudioSources(array $candidate, string $stage, $inspector, array &$hfCache, array &$ghCache, ?int $yandexDuration = null): array
{
    $attempts = [];
    $best = null;
    $sources = $candidate['sources'] ?? [];
    $candidateArtist = trim((string) ($candidate['artist'] ?? ''));
    $candidateTitle = trim((string) ($candidate['title'] ?? ''));
    $referenceDuration = is_numeric($candidate['reference_duration_ms'] ?? null)
        ? (int) $candidate['reference_duration_ms']
        : $yandexDuration;

    $hitmoz = searchHitmoz((string) $candidate['id'], $candidateArtist, $candidateTitle, $stage);
    $hitmozSelected = selectDynamicMatch($hitmoz['matches'], $referenceDuration);
    $hitmoz['attempt']['duration_reference_ms'] = $referenceDuration;
    $hitmoz['attempt']['download_selected_id'] = $hitmozSelected['id'] ?? null;
    foreach ($hitmoz['attempt']['matches'] as &$match) {
        $match['duration_matches_reference'] = $referenceDuration !== null &&
            is_numeric($match['duration_ms'] ?? null) &&
            abs((int) $match['duration_ms'] - $referenceDuration) <= 5000;
        $match['selected_for_download'] = $hitmozSelected !== null &&
            (string) ($match['id'] ?? '') === (string) ($hitmozSelected['id'] ?? '');
    }
    unset($match);
    if ($hitmozSelected !== null) {
        $sources[] = [
            'type' => 'hitmoz_download',
            'repo' => 'HitMoz',
            'commit' => null,
            'file_path' => '',
            'url' => $hitmozSelected['download'],
            'hitmoz_id' => $hitmozSelected['id'],
            'hitmoz_artist' => $hitmozSelected['artist'],
            'hitmoz_title' => $hitmozSelected['title'],
            'hitmoz_duration_ms' => $hitmozSelected['duration_ms'],
            'hitmoz_link' => $hitmozSelected['link'],
        ];
    } elseif (!empty($hitmoz['matches'])) {
        $hitmoz['attempt']['download_skipped_reason'] = 'no_reference_duration_or_no_duration_match';
    }
    $attempts[] = $hitmoz['attempt'];

    $hitmosFm = searchHitmosFm((string) $candidate['id'], $candidateArtist, $candidateTitle, $stage);
    $hitmosSelected = selectDynamicMatch($hitmosFm['matches'], $referenceDuration);
    $hitmosFm['attempt']['duration_reference_ms'] = $referenceDuration;
    $hitmosFm['attempt']['download_selected_id'] = $hitmosSelected['id'] ?? null;
    foreach ($hitmosFm['attempt']['matches'] as &$match) {
        $match['duration_matches_reference'] = $referenceDuration !== null &&
            is_numeric($match['duration_ms'] ?? null) &&
            abs((int) $match['duration_ms'] - $referenceDuration) <= 5000;
        $match['selected_for_download'] = $hitmosSelected !== null &&
            (string) ($match['id'] ?? '') === (string) ($hitmosSelected['id'] ?? '');
    }
    unset($match);
    if ($hitmosSelected !== null) {
        $sources[] = [
            'type' => 'hitmos_fm_download',
            'repo' => 'Hitmos.fm',
            'commit' => null,
            'file_path' => '',
            'url' => $hitmosSelected['download'],
            'hitmos_fm_id' => $hitmosSelected['id'],
            'hitmos_fm_artist' => $hitmosSelected['artist'],
            'hitmos_fm_title' => $hitmosSelected['title'],
            'hitmos_fm_duration_ms' => $hitmosSelected['duration_ms'],
            'hitmos_fm_link' => $hitmosSelected['link'],
        ];
    } elseif (!empty($hitmosFm['matches'])) {
        $hitmosFm['attempt']['download_skipped_reason'] = 'no_reference_duration_or_no_duration_match';
    }
    $attempts[] = $hitmosFm['attempt'];

    foreach ($sources as $index => $source) {
        if (!is_array($source)) {
            continue;
        }
        $url = (string) ($source['url'] ?? '');
        if (!allowedSourceUrl($url)) {
            $attempts[] = ['source_index' => $index, 'url' => $url, 'ok' => false, 'reason' => 'source_host_not_allowed'];
            continue;
        }
        $type = (string) ($source['type'] ?? '');
        $repo = (string) ($source['repo'] ?? '');
        $commit = (string) ($source['commit'] ?? '');
        $filePath = (string) ($source['file_path'] ?? '');
        $pinned = false;
        if ($type === 'hitmoz_download' || $type === 'hitmos_fm_download') {
            $pinned = false;
        } elseif ($type === 'huggingface') {
            if (!preg_match('/^[a-f0-9]{40}$/D', $commit)) {
                $commit = resolveHfCommit($repo, $stage, $hfCache) ?? '';
            }
            if (preg_match('/^[a-f0-9]{40}$/D', $commit)) {
                $pinned = true;
                $url = 'https://huggingface.co/datasets/' . $repo . '/resolve/' . $commit . '/' . ltrim($filePath, '/');
            }
        } elseif ($type === 'github') {
            if (!preg_match('/^[a-f0-9]{40}$/D', $commit) && $repo !== '' && $commit !== '') {
                $commit = resolveGithubCommit($repo, $commit, $stage, $ghCache) ?? '';
            }
            if (preg_match('/^[a-f0-9]{40}$/D', $commit)) {
                $pinned = true;
                $url = 'https://raw.githubusercontent.com/' . $repo . '/' . $commit . '/' . ltrim($filePath, '/');
            }
        } else {
            $attempts[] = ['source_index' => $index, 'url' => $url, 'ok' => false, 'reason' => 'source_type_unsupported'];
            continue;
        }

        $destination = $stage . '/audio-' . (string) $candidate['id'] . '-' . $index . '.bin';
        if ($type === 'hitmoz_download') {
            $fetch = curlExternalAudioFetch(
                $url,
                $destination,
                (string) ($source['hitmoz_link'] ?? ''),
                150,
                ['eu.hitmoz.com', 'ru.hitmox.com', 'hitmoz.com', 'hitmo.me']
            );
        } elseif ($type === 'hitmos_fm_download') {
            $fetch = curlFetch($url, $destination, 150, true, (string) ($source['hitmos_fm_link'] ?? ''));
        } else {
            $fetch = curlFetch($url, $destination, 150, true);
        }
        $attempt = [
            'source_index' => $index,
            'repo' => $repo,
            'commit' => $pinned ? $commit : null,
            'url' => $url,
            'http' => $fetch['http'],
            'rc' => $fetch['rc'],
            'effective_url' => $fetch['effective_url'],
            'requested_url' => $fetch['requested_url'] ?? $fetch['effective_url'],
            'pinned' => $pinned,
            'ok' => false,
        ];
        foreach ([
            'hitmoz_id', 'hitmoz_artist', 'hitmoz_title', 'hitmoz_duration_ms', 'hitmoz_link',
            'hitmos_fm_id', 'hitmos_fm_artist', 'hitmos_fm_title', 'hitmos_fm_duration_ms', 'hitmos_fm_link',
        ] as $key) {
            if (array_key_exists($key, $source)) {
                $attempt[$key] = $source[$key];
            }
        }
        if (!$fetch['ok'] || !is_file($destination) || is_link($destination)) {
            $attempt['reason'] = 'source_download_failed';
            $attempts[] = $attempt;
            @unlink($destination);
            continue;
        }
        $size = filesize($destination);
        if ($size === false || $size < 1024 || $size > 25000000) {
            $attempt['reason'] = 'source_size_out_of_bounds';
            $attempt['actual_size_bytes'] = $size;
            $attempts[] = $attempt;
            @unlink($destination);
            continue;
        }
        $expectedSize = $source['size_bytes'] ?? null;
        if ($expectedSize !== null && (int) $expectedSize !== (int) $size) {
            $attempt['reason'] = 'source_size_mismatch';
            $attempt['expected_size_bytes'] = (int) $expectedSize;
            $attempt['actual_size_bytes'] = (int) $size;
            $attempts[] = $attempt;
            @unlink($destination);
            continue;
        }
        $mime = (new finfo(FILEINFO_MIME_TYPE))->file($destination);
        if ($mime !== 'audio/mpeg') {
            $attempt['reason'] = 'source_not_audio_mpeg';
            $attempt['mime'] = $mime;
            $attempts[] = $attempt;
            @unlink($destination);
            continue;
        }
        $duration = $inspector->durationMs($destination);
        if ($duration === null) {
            $attempt['reason'] = 'mp3_inspector_rejected_file';
            $attempt['mime'] = $mime;
            $attempts[] = $attempt;
            @unlink($destination);
            continue;
        }
        $dynamicDuration = $source['hitmoz_duration_ms'] ?? $source['hitmos_fm_duration_ms'] ?? null;
        if (($type === 'hitmoz_download' || $type === 'hitmos_fm_download') &&
            is_numeric($dynamicDuration) && abs((int) $duration - (int) $dynamicDuration) > 5000) {
            $attempt['reason'] = 'dynamic_audio_duration_mismatch';
            $attempt['expected_duration_ms'] = (int) $dynamicDuration;
            $attempt['actual_duration_ms'] = (int) $duration;
            $attempts[] = $attempt;
            @unlink($destination);
            continue;
        }
        $actualBlob = gitBlobSha1($destination, (int) $size);
        $expectedBlob = (string) ($source['blob'] ?? '');
        if ($expectedBlob !== '' && (!preg_match('/^[a-f0-9]{40}$/D', $expectedBlob) || !hash_equals($expectedBlob, (string) $actualBlob))) {
            $attempt['reason'] = 'git_blob_sha1_mismatch';
            $attempt['expected_blob_sha1'] = $expectedBlob;
            $attempt['actual_blob_sha1'] = $actualBlob;
            $attempts[] = $attempt;
            @unlink($destination);
            continue;
        }
        $sha256 = hash_file('sha256', $destination);
        if (!is_string($sha256) || !preg_match('/^[a-f0-9]{64}$/D', $sha256)) {
            $attempt['reason'] = 'sha256_calculation_failed';
            $attempts[] = $attempt;
            @unlink($destination);
            continue;
        }
        $attempt['ok'] = true;
        $attempt['mime'] = $mime;
        $attempt['actual_size_bytes'] = (int) $size;
        $attempt['duration_ms'] = $duration;
        $attempt['git_blob_sha1'] = $actualBlob;
        $attempt['sha256'] = $sha256;
        $attempts[] = $attempt;
        $valid = [
            'valid' => true,
            'source_url' => $fetch['effective_url'] ?: $url,
            'source_repo' => $repo,
            'source_commit' => $pinned ? $commit : null,
            'source_pinned' => $pinned,
            'file_path' => $filePath,
            'size_bytes' => (int) $size,
            'mime' => $mime,
            'duration_ms' => $duration,
            'git_blob_sha1' => $actualBlob,
            'sha256' => $sha256,
        ];
        if ($best === null || ($pinned && !($best['source_pinned'] ?? false))) {
            $best = $valid;
        }
        @unlink($destination);
    }
    return ['audio' => $best ?? ['valid' => false], 'attempts' => $attempts, 'sources' => $sources];
}

try {
    if (realpath($stage) !== $stage || is_link($stage) ||
        preg_match('~^/srv/celikom/data/\.celikom-music-catalog-readonly\.[A-Za-z0-9]+$~D', $stage) !== 1) {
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
    $manifest = readJsonFile($manifestPath, 12000000);
    $exceptions = readJsonFile($exceptionsPath, 20000000);
    $batches = readJsonFile($batchesPath, 8000000);
    $remaining = readJsonFile($remainingPath, 8000000);
    $candidates = $manifest['candidates'] ?? null;
    if (($manifest['purpose'] ?? '') !== 'read_only_unbounded_music_catalog_scan' ||
        ($manifest['no_import'] ?? false) !== true ||
        ($manifest['no_database_writes'] ?? false) !== true ||
        !is_array($candidates) || count($candidates) < 1 || count($candidates) > 5000 ||
        (int) ($manifest['candidate_count'] ?? 0) !== count($candidates)) {
        throw new RuntimeException('catalog_manifest_invalid');
    }
    $seenIds = [];
    foreach ($candidates as $candidate) {
        if (!is_array($candidate) || !isTrackId($candidate['id'] ?? null)) {
            throw new RuntimeException('catalog_candidate_id_invalid');
        }
        $id = (string) $candidate['id'];
        if (isset($seenIds[$id])) {
            throw new RuntimeException('catalog_candidate_id_duplicate');
        }
        $seenIds[$id] = true;
        if (!is_array($candidate['sources'] ?? null) || count($candidate['sources']) < 1) {
            throw new RuntimeException('catalog_candidate_sources_missing');
        }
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
    if (!is_array($exceptionEntries)) {
        throw new RuntimeException('exceptions_ledger_schema_invalid');
    }
    $exceptionIds = $exceptionNames = [];
    foreach ($exceptionEntries as $entry) {
        if (!is_array($entry)) {
            continue;
        }
        $id = (string) ($entry['track_id'] ?? $entry['service_track_id'] ?? '');
        addIndex($exceptionIds, $exceptionNames, $id, (string) ($entry['artist'] ?? ''), (string) ($entry['title'] ?? ''), 'exceptions.json');
    }
    $batchIds = collectBatchIds($batches);
    $hfCache = [];
    $ghCache = [];
    $inspector = new \Celikom\Application\Mp3Inspector();
    $audioShaToCandidate = [];
    $results = [];
    $importable = 0;
    $manual = 0;

    foreach ($candidates as $candidate) {
        $id = (string) $candidate['id'];
        $artist = trim((string) ($candidate['artist'] ?? ''));
        $title = trim((string) ($candidate['title'] ?? ''));
        $yandex = verifyYandexTrack($id, $artist, $title, $stage);
        if ($artist === '' && ($yandex['artist'] ?? '') !== '') {
            $artist = trim((string) $yandex['artist']);
        }
        if ($title === '' && ($yandex['title'] ?? '') !== '') {
            $title = trim((string) $yandex['title']);
        }
        $reasons = [];
        if (($yandex['id_verified'] ?? false) !== true) {
            $reasons[] = 'yandex_track_id_not_live_verified';
        }
        if ($artist === '' || $title === '') {
            $reasons[] = 'artist_or_title_missing';
        } elseif (($yandex['metadata_verified'] ?? false) !== true) {
            $reasons[] = 'yandex_artist_title_not_independently_verified';
        } elseif (normText($title) !== normText((string) ($yandex['title'] ?? '')) ||
            normArtist($artist) !== normArtist((string) ($yandex['artist'] ?? ''))) {
            $reasons[] = 'yandex_artist_title_mismatch';
        }

        $idConflicts = [
            'tracks' => isset($tracksById[$id]),
            'track_requests' => isset($requestsById[$id]),
            'tombstones' => isset($tombstonesById[$id]),
            'exceptions' => isset($exceptionIds[$id]),
            'batch_history' => isset($batchIds[$id]),
        ];
        foreach ($idConflicts as $key => $conflict) {
            if ($conflict) {
                $reasons[] = 'track_id_already_present_' . $key;
            }
        }
        $key = ($artist !== '' && $title !== '') ? nameKey($artist, $title) : '';
        $nameConflicts = [
            'tracks' => $key !== '' && isset($tracksByName[$key]),
            'track_requests' => $key !== '' && isset($requestsByName[$key]),
            'tombstones' => $key !== '' && isset($tombstonesByName[$key]),
            'exceptions' => $key !== '' && isset($exceptionNames[$key]),
        ];
        foreach ($nameConflicts as $where => $conflict) {
            if ($conflict) {
                $reasons[] = 'artist_title_already_present_' . $where;
            }
        }

        $audioCheck = verifyAudioSources($candidate, $stage, $inspector, $hfCache, $ghCache, is_numeric($yandex['duration_ms'] ?? null) ? (int) $yandex['duration_ms'] : null);
        $audio = $audioCheck['audio'];
        if (($audio['valid'] ?? false) !== true) {
            $reasons[] = 'no_source_audio_passed_validation';
        } else {
            $yandexDuration = $yandex['duration_ms'] ?? null;
            if (is_numeric($yandexDuration)) {
                $audio['yandex_duration_ms'] = (int) $yandexDuration;
                $audio['duration_matches_yandex'] = abs((int) $audio['duration_ms'] - (int) $yandexDuration) <= 5000;
                if (!$audio['duration_matches_yandex']) {
                    $reasons[] = 'audio_duration_mismatch_yandex';
                }
            } else {
                $audio['yandex_duration_ms'] = null;
                $audio['duration_matches_yandex'] = null;
            }
            if (($audio['source_pinned'] ?? false) !== true) {
                $reasons[] = 'validated_audio_source_not_commit_pinned';
            }
            $sha = strtolower((string) ($audio['sha256'] ?? ''));
            if ($sha !== '' && isset($assetHashSet[$sha])) {
                $reasons[] = 'audio_sha256_already_exists_in_celikom';
            }
            if ($sha !== '' && isset($audioShaToCandidate[$sha])) {
                $reasons[] = 'audio_sha256_duplicates_candidate_' . $audioShaToCandidate[$sha];
            } elseif ($sha !== '') {
                $audioShaToCandidate[$sha] = $id;
            }
        }

        $reasons = array_values(array_unique($reasons));
        $classification = $reasons === [] ? 'IMPORTABLE' : 'MANUAL_RECOVERY';
        if ($classification === 'IMPORTABLE') {
            $importable++;
        } else {
            $manual++;
        }
        $results[] = [
            'track_id' => $id,
            'artist' => $artist,
            'title' => $title,
            'yandex_url' => (string) ($candidate['yandex_url'] ?? ('https://music.yandex.ru/track/' . $id)),
            'classification' => $classification,
            'reasons' => $reasons,
            'live_checks' => [
                'track_id_conflicts' => $idConflicts,
                'artist_title_conflicts' => $nameConflicts,
            ],
            'yandex_verification' => $yandex,
            'audio' => $audio,
            'source_attempts' => $audioCheck['attempts'],
            'all_sources' => $audioCheck['sources'] ?? ($candidate['sources'] ?? []),
            'metadata_sources' => $candidate['metadata_sources'] ?? [],
        ];
    }

    if ($pdo instanceof PDO && $pdo->inTransaction()) {
        $pdo->rollBack();
    }
    $report = [
        'schema' => 1,
        'scan_completed' => true,
        'mode' => 'READ_ONLY',
        'database' => $database,
        'no_database_writes' => true,
        'no_ledger_writes' => true,
        'no_imports' => true,
        'no_approvals' => true,
        'exceptions_total' => count($exceptionEntries),
        'batches_total' => isset($batches['batches']) && is_array($batches['batches']) ? count($batches['batches']) : count($batches),
        'batch_track_ids_indexed' => count($batchIds),
        'remaining_candidates_in_legacy_ledger' => count($remaining['candidates'] ?? []),
        'live_yandex_tracks' => count($tracksRows),
        'live_yandex_requests' => count($requestRows),
        'live_yandex_tombstones' => count($tombstoneRows),
        'audio_assets_indexed' => count($assetHashSet),
        'candidate_count' => count($candidates),
        'importable_count' => $importable,
        'manual_recovery_count' => $manual,
        'results' => $results,
    ];
    echo 'CELIKOM_MUSIC_CATALOG_SCAN_REPORT '
        . json_encode($report, JSON_UNESCAPED_UNICODE | JSON_UNESCAPED_SLASHES | JSON_THROW_ON_ERROR)
        . PHP_EOL;
    echo "CELIKOM_MUSIC_CATALOG_READ_ONLY_SCAN_COMPLETE" . PHP_EOL;
} catch (Throwable $e) {
    if (isset($pdo) && $pdo instanceof PDO && $pdo->inTransaction()) {
        $pdo->rollBack();
    }
    stopScan('scan_aborted_' . preg_replace('/[^a-zA-Z0-9_.-]/', '_', $e->getMessage()), 1);
}
