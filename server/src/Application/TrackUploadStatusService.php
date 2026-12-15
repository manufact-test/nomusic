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
        return ['status' => $stmt->fetchColumn() ?: 'none'];
    }
}
