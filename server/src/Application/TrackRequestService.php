<?php

declare(strict_types=1);

namespace Celikom\Application;

final class TrackRequestService
{
    public function __construct(private readonly \PDO $pdo) {}

    /** @param array<string, mixed> $fields */
    public function submit(array $fields, string $uploaderHash): array
    {
        $service = $fields['service'] ?? null;
        $trackId = $fields['track_id'] ?? null;
        if ($service !== 'yandex' || !is_string($trackId)
            || !preg_match('/^[1-9]\d{0,23}$/D', $trackId)
            || !preg_match('/^[a-f0-9]{64}$/D', $uploaderHash)) {
            throw new \InvalidArgumentException('invalid_track_request');
        }
        $metadata = [];
        foreach (['artist', 'title'] as $field) {
            $value = $fields[$field] ?? '';
            if (!is_string($value) || strlen($value) > 240 || !preg_match('//u', $value)
                || preg_match('/[\x00-\x1F]/', $value)) throw new \InvalidArgumentException('invalid_track_request');
            $metadata[] = trim($value);
        }
        // Serialize proposals for the same song across users without changing history/schema.
        $name = 'celikom.proposal.' . substr(hash('sha256', $service . ':' . $trackId), 0, 40);
        $lock = $this->pdo->prepare('SELECT GET_LOCK(?, 2)'); $lock->execute([$name]);
        if ((int) $lock->fetchColumn() !== 1) throw new \RuntimeException('track_request_state_unavailable');
        try {
            $presence = (new TrackUploadStatusService($this->pdo))->state($service, $trackId);
            if ($presence['status'] === 'approved') throw new \DomainException('track_already_approved');
            if ($presence['status'] === 'pending') throw new \DomainException('track_pending');
            $read = $this->pdo->prepare("SELECT id,status FROM track_requests WHERE service=? AND service_track_id=?
                ORDER BY CASE WHEN status='pending' THEN 0 ELSE 1 END,created_at DESC,id DESC LIMIT 1");
            $read->execute([$service,$trackId]); $existing = $read->fetch(\PDO::FETCH_ASSOC);
            if ($existing && $existing['status'] !== 'rejected') return ['status' => $existing['status'], 'request_id' => (int) $existing['id'],
                'duplicate' => true, 'track_state' => (new TrackUploadStatusService($this->pdo))->state($service,$trackId)];
            $stmt = $this->pdo->prepare("INSERT INTO track_requests
                (service, service_track_id, uploader_hash, artist, title, status)
                VALUES (?, ?, ?, ?, ?, 'pending')
                ON DUPLICATE KEY UPDATE id=LAST_INSERT_ID(id),status='pending',artist=VALUES(artist),
                    title=VALUES(title),created_at=UTC_TIMESTAMP(6)");
            $stmt->execute([$service, $trackId, $uploaderHash, ...$metadata]);
            return ['status' => 'pending', 'request_id' => (int) $this->pdo->lastInsertId(), 'duplicate' => false,
                'track_state' => (new TrackUploadStatusService($this->pdo))->state($service,$trackId)];
        } finally {
            $release = $this->pdo->prepare('SELECT RELEASE_LOCK(?)'); $release->execute([$name]);
        }
    }
}
