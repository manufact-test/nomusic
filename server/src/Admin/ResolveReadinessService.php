<?php

declare(strict_types=1);

namespace Celikom\Admin;

use Celikom\Storage\StorageAdapter;

/**
 * Read-only owner diagnosis of the existing catalog -> Resolve -> Range contract.
 * No signing, entitlement evaluation, audio streaming or database writes.
 * Results must never contain storage keys, tokens or user identifiers.
 */
final class ResolveReadinessService
{
    public function __construct(private readonly \PDO $pdo, private readonly StorageAdapter $storage) {}

    /** @return array{reason:string,versions:int,resolve_default:bool,range_ready:bool,android_a1_ready:bool} */
    public function inspect(string $trackId): array
    {
        if (!preg_match('/^[1-9]\d{0,23}$/D', $trackId)) {
            throw new \InvalidArgumentException('invalid_track');
        }
        $result = static fn(string $reason, int $versions, bool $resolve = false, bool $range = false, bool $android = false): array =>
            ['reason' => $reason, 'versions' => $versions, 'resolve_default' => $resolve,
             'range_ready' => $range, 'android_a1_ready' => $android];

        $query = $this->pdo->prepare("SELECT id FROM tracks WHERE service='yandex' AND service_track_id=? LIMIT 2");
        $query->execute([$trackId]);
        $ids = $query->fetchAll(\PDO::FETCH_COLUMN);
        if (!$ids) return $result('TRACK_NOT_REGISTERED', 0);
        if (count($ids) !== 1) return $result('DUPLICATE_TRACK_ID', 0);

        $query = $this->pdo->prepare("SELECT r.status,r.is_active,r.disabled_at,
            a.id AS asset_id,a.storage_driver,a.storage_key,a.mime_type,a.size_bytes
            FROM track_replacements r LEFT JOIN audio_assets a ON a.id=r.audio_asset_id
            WHERE r.track_id=? ORDER BY r.id DESC");
        $query->execute([(int)$ids[0]]);
        $rows = $query->fetchAll(\PDO::FETCH_ASSOC);
        $versions = count($rows);
        $active = array_values(array_filter($rows, static fn(array $r): bool =>
            $r['status'] === 'approved' && (int)$r['is_active'] === 1 && $r['disabled_at'] === null));
        if (!$active) return $result('NO_ACTIVE_APPROVED', $versions);
        if (count($active) !== 1) return $result('MULTIPLE_ACTIVE_APPROVED', $versions);
        $r = $active[0];
        if ($r['asset_id'] === null) return $result('AUDIO_ASSET_ROW_MISSING', $versions);
        // ResolveService defaults to MP3-only unless the caller advertises mp3,m4a.
        if ($r['mime_type'] === 'audio/mp4') return $result('M4A_REQUIRES_CLIENT_SUPPORT', $versions);
        if ($r['storage_driver'] !== 'local') return $result('NONLOCAL_STORAGE', $versions);
        try {
            if (!$this->storage->exists((string)$r['storage_key'])) {
                return $result('AUDIO_FILE_MISSING', $versions);
            }
        } catch (\InvalidArgumentException|\RuntimeException) {
            return $result('AUDIO_FILE_UNAVAILABLE', $versions);
        }
        // The default signed Resolve would find this row (assuming valid access).
        // AudioController independently validates actual size and audio MIME on Range.
        try {
            $actualSize = $this->storage->getSize((string)$r['storage_key']);
        } catch (\InvalidArgumentException|\RuntimeException) {
            return $result('AUDIO_SIZE_UNAVAILABLE', $versions, true);
        }
        if ($actualSize <= 0 || $actualSize !== (int)$r['size_bytes']) {
            return $result('AUDIO_SIZE_MISMATCH', $versions, true);
        }
        if (!in_array($r['mime_type'], ['audio/mpeg','audio/mp4','audio/wav','audio/x-wav'], true)) {
            return $result('RANGE_UNSUPPORTED_MIME', $versions, true);
        }
        if ($r['mime_type'] !== 'audio/mpeg') {
            return $result('ANDROID_A1_REQUIRES_MP3', $versions, true, true);
        }
        return $result('READY_MP3', $versions, true, true, true);
    }
}
