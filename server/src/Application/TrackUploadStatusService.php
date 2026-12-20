<?php

declare(strict_types=1);

namespace Celikom\Application;

/**
 * Limited per-track moderation presence only. Never returns filenames,
 * submission owner, file hashes, or private media addresses over HTTP.
 */
final class TrackUploadStatusService
{
    public function __construct(private readonly \PDO $pdo) {}

    public function get(string $service, string $trackId): ?array
    {
        if ($service !== 'yandex' || !preg_match('/^[1-9]\d{0,23}$/D', $trackId)) {
            throw new \InvalidArgumentException('invalid_track');
        }
        $stmt = $this->pdo->prepare("SELECT r.id, r.status, a.sha256
            FROM tracks t
            JOIN track_replacements r ON r.track_id = t.id
            JOIN audio_assets a ON a.id = r.audio_asset_id
            WHERE t.service = ? AND t.service_track_id = ? AND r.disabled_at IS NULL
              AND r.status IN ('pending', 'approved')
            ORDER BY CASE WHEN r.status = 'pending' THEN 0 ELSE 1 END, r.id
            LIMIT 1");
        $stmt->execute([$service, $trackId]);
        return $stmt->fetch(\PDO::FETCH_ASSOC) ?: null;
    }

    /**
     * Read-only status-side lookup for the song ALREADY displayed by Android.
     * It never scans playback, creates catalogue rows, or infers NONE from absence.
     * A unique metadata row is a catalogue candidate, not an audio identity grant.
     */
    public function resolveMetadata(string $service, string $title, string $artist,
        string $album, int $durationMs): array
    {
        if ($service !== 'yandex' || $durationMs < 1000 || $durationMs > 86400000) {
            throw new \InvalidArgumentException('invalid_metadata');
        }
        foreach ([$title, $artist, $album] as $value) {
            if (strlen($value) > 240 || !preg_match('//u', $value)
                || preg_match('/[\x00-\x1F\x7F]/', $value)) {
                throw new \InvalidArgumentException('invalid_metadata');
            }
        }
        $title = trim($title);
        $artist = trim($artist);
        $album = trim($album);
        if ($title === '' || $artist === '') {
            throw new \InvalidArgumentException('invalid_metadata');
        }
        // Never relax the edition check to a bare title/artist guess.
        // LIMIT 2 is sufficient to detect ambiguity without exposing the catalogue.
        $stmt = $this->pdo->prepare("SELECT t.service_track_id
            FROM tracks t
            WHERE t.service = ? AND HEX(t.title) = HEX(?)
              AND HEX(t.artist) = HEX(?) AND HEX(t.album) = HEX(?)
              AND ABS(CAST(t.duration_ms AS SIGNED) - ?) <= 1500
            LIMIT 2");
        $stmt->execute([$service, $title, $artist, $album, $durationMs]);
        $ids = $stmt->fetchAll(\PDO::FETCH_COLUMN);
        if (count($ids) !== 1) {
            // Missing row is UNKNOWN, never NONE; multiple editions are ambiguous.
            return ['status' => 'unknown', 'reason' => count($ids) ? 'ambiguous' : 'not_indexed'];
        }
        $id = (string) $ids[0];
        if (!preg_match('/^[1-9]\d{0,23}$/D', $id)) {
            return ['status' => 'unknown', 'reason' => 'invalid_catalogue_id'];
        }
        return ['status' => $this->state($service, $id)['status'],
            'track_id' => $id, 'match' => 'unique_catalogue_metadata'];
    }

    /**
     * A1-493 read-only one-round-trip status resolver. Each candidate is an
     * EXACT existing metadata tuple; the caller may not submit wildcard search.
     * Raw displayed tuple is authoritative, just as on Android A1-492. After
     * its miss, all admissible aliases must agree on ID AND state or we fail
     * closed with UNKNOWN. Authentication is enforced by Application.php.
     */
    public function resolveMetadataBatch(string $service, string $encoded): array
    {
        if ($service !== 'yandex' || strlen($encoded) > 7800
            || !preg_match('/^[A-Za-z0-9_-]{1,7800}$/D', $encoded)) {
            throw new \InvalidArgumentException('invalid_metadata');
        }
        $decoded = base64_decode(strtr($encoded, '-_', '+/'), true);
        if (!is_string($decoded) || strlen($decoded) > 5800 || $decoded === '') {
            throw new \InvalidArgumentException('invalid_metadata');
        }
        // GZIP encodes duplicate album/credit strings efficiently. Bound the
        // decompressed length before parsing to block resource-amplification.
        $plain = gzdecode($decoded, 30000);
        if (!is_string($plain) || $plain === '' || strlen($plain) > 30000) {
            throw new \InvalidArgumentException('invalid_metadata');
        }
        $lines = explode("\n", $plain);
        if (count($lines) < 2 || count($lines) > 36) {
            throw new \InvalidArgumentException('invalid_metadata');
        }
        $seen = [];
        $matched = null;
        $first = true;
        foreach ($lines as $line) {
            $prefix = 'tracks/version-status-by-metadata?';
            if (!str_starts_with($line, $prefix) || isset($seen[$line])) {
                throw new \InvalidArgumentException('invalid_metadata');
            }
            $seen[$line] = true;
            parse_str(substr($line, strlen($prefix)), $candidate);
            if (!is_array($candidate) || count($candidate) !== 5
                || array_diff(array_keys($candidate),
                    ['service', 'title', 'artist', 'album', 'duration_ms'])
                || ($candidate['service'] ?? null) !== 'yandex'
                || !is_string($candidate['title'] ?? null)
                || !is_string($candidate['artist'] ?? null)
                || !is_string($candidate['album'] ?? null)
                || !is_string($candidate['duration_ms'] ?? null)
                || !preg_match('/^[1-9][0-9]{3,7}$/D', $candidate['duration_ms'])) {
                throw new \InvalidArgumentException('invalid_metadata');
            }
            $answer = $this->resolveMetadata('yandex', $candidate['title'],
                $candidate['artist'], $candidate['album'],
                (int) $candidate['duration_ms']);
            $status = $answer['status'] ?? 'unknown';
            if ($first && $status !== 'unknown') return $answer;
            $first = false;
            if ($status === 'unknown') {
                if (($answer['reason'] ?? '') !== 'not_indexed') {
                    return ['status' => 'unknown', 'reason' => 'ambiguous'];
                }
                continue;
            }
            $id = $answer['track_id'] ?? null;
            if (!is_string($id) || !preg_match('/^[1-9][0-9]{0,23}$/D', $id)) {
                return ['status' => 'unknown', 'reason' => 'invalid_catalogue_id'];
            }
            if ($matched !== null && ($matched['track_id'] !== $id
                    || $matched['status'] !== $status)) {
                return ['status' => 'unknown', 'reason' => 'ambiguous'];
            }
            $matched = $answer;
        }
        return $matched ?? ['status' => 'unknown', 'reason' => 'not_indexed'];
    }

    public function state(string $service, string $trackId): array
    {
        if ($service !== 'yandex' || !preg_match('/^[1-9]\d{0,23}$/D', $trackId)) {
            throw new \InvalidArgumentException('invalid_track');
        }
        $stmt = $this->pdo->prepare("SELECT r.status FROM tracks t
            JOIN track_replacements r ON r.track_id=t.id
            WHERE t.service=? AND t.service_track_id=? AND r.disabled_at IS NULL
            AND (r.status='pending' OR (r.status='approved' AND r.is_active=1))
            ORDER BY CASE WHEN r.status='approved' THEN 0 ELSE 1 END,r.id DESC LIMIT 1");
        $stmt->execute([$service, $trackId]);
        $audio = $stmt->fetchColumn() ?: 'none';
        $requests = $this->pdo->prepare("SELECT status FROM track_requests
            WHERE service=? AND service_track_id=?
            ORDER BY CASE WHEN status='pending' THEN 0 ELSE 1 END,created_at DESC,id DESC LIMIT 1");
        $requests->execute([$service, $trackId]);
        $request = $requests->fetchColumn() ?: 'none';
        // Rejection closes this attempt, not future suggestions or uploads.
        if ($request === 'rejected') $request = 'none';
        return ['status' => $audio, 'request_status' => $request,
            'state' => $audio !== 'none' ? $audio : ($request === 'pending' ? 'requested' : $request),
            'can_suggest' => $audio === 'none' && $request === 'none',
            'can_upload' => $audio === 'none'];
    }
}
