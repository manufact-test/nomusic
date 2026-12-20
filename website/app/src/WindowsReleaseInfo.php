<?php
declare(strict_types=1);
namespace Celikom\Website;

/** Read-only presentation of the same accepted public feed used by Windows OTA. */
final class WindowsReleaseInfo
{
    public const DIRECTORY = '/srv/celikom-releases/public/windows-customer-stable';
    public const PUBLIC_KEY = 'MFkwEwYHKoZIzj0CAQYIKoZIzj0DAQcDQgAEKkv9HmP1A82irw71mA8JIRnhiSuiHc/eW4xF+SQvM4EulG9b9E1TsSU4GtJjY6Bj9E3AvuW36JUOcxuksjNLsw==';

    public function __construct(
        private readonly string $directory = self::DIRECTORY,
        private readonly string $publicKeyDerBase64 = self::PUBLIC_KEY
    ) {}

    /** Missing or mid-promotion files remove only the version label, never the page. */
    public function version(): ?string
    {
        try {
            $bytes = $this->read('latest.json', 16384);
            $signature = $this->read('latest.json.sig', 80);
            if (strlen($signature) < 64) return null;
            $pem = "-----BEGIN PUBLIC KEY-----\n" . chunk_split($this->publicKeyDerBase64, 64, "\n")
                . "-----END PUBLIC KEY-----\n";
            if (openssl_verify($bytes, $signature, $pem, OPENSSL_ALGO_SHA256) !== 1) return null;
            $data = json_decode($bytes, true, 16, JSON_THROW_ON_ERROR);
            $receipt = json_decode($this->read('accepted.json', 4096), true, 8, JSON_THROW_ON_ERROR);
            $version = $data['version'] ?? null;
            if (!is_string($version) || !preg_match('/\A(?:0|[1-9]\d{0,3})\.(?:0|[1-9]\d{0,3})\.(?:0|[1-9]\d{0,4})\z/D', $version)
                || ($data['schema'] ?? null) !== 2 || ($data['channel'] ?? null) !== 'stable'
                || ($data['publisher'] ?? null) !== 'CELIKOM'
                || !is_int($data['sequence'] ?? null) || $data['sequence'] < 1
                || !is_int($data['packageSize'] ?? null) || $data['packageSize'] < 10000 || $data['packageSize'] > 125000000
                || !is_string($data['sha256'] ?? null) || !preg_match('/\A[a-f0-9]{64}\z/D', $data['sha256'])) return null;
            $exe = 'CELIKOM-Windows-' . $version . '.exe';
            if (($data['packageUrl'] ?? null) !== 'https://celikom.com/CELIKOM/Windows/Updates/stable/' . $version . '/' . $exe
                || ($receipt['https_verified'] ?? null) !== true
                || ($receipt['version'] ?? null) !== $version || ($receipt['sequence'] ?? null) !== $data['sequence']
                || ($receipt['sha256'] ?? null) !== $data['sha256']) return null;
            if ($this->read('versions/' . $version . '/manifest.json', 16384) !== $bytes
                || $this->read('versions/' . $version . '/manifest.json.sig', 80) !== $signature) return null;
            // Publisher atomically hard-links the accepted immutable installer. Never hash85MB per page.
            $stable = $this->regular('CELIKOM-Windows-stable.exe');
            $immutable = $this->regular('versions/' . $version . '/' . $exe);
            if ($stable['size'] !== $data['packageSize'] || $stable['size'] !== $immutable['size']
                || $stable['dev'] !== $immutable['dev'] || $stable['ino'] !== $immutable['ino']) return null;
            return $version;
        } catch (\Throwable) {
            return null;
        }
    }

    private function regular(string $relative): array
    {
        $path = $this->directory . '/' . $relative;
        clearstatcache(true, $path);
        $s = @lstat($path);
        if (!is_array($s) || ($s['mode'] & 0170000) !== 0100000 || ($s['mode'] & 0022) !== 0)
            throw new \RuntimeException('Public release file unavailable');
        return $s;
    }

    private function read(string $relative, int $max): string
    {
        $before = $this->regular($relative);
        if ($before['size'] < 1 || $before['size'] > $max) throw new \RuntimeException('Public release bounds');
        $bytes = @file_get_contents($this->directory . '/' . $relative, false, null, 0, $max + 1);
        $after = $this->regular($relative);
        if (!is_string($bytes) || strlen($bytes) !== $before['size'] || $before['ino'] !== $after['ino']
            || $before['dev'] !== $after['dev'] || $before['size'] !== $after['size'] || $before['mtime'] !== $after['mtime'])
            throw new \RuntimeException('Public release changed while reading');
        return $bytes;
    }
}
