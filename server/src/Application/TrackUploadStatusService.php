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
