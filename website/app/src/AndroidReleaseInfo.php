<?php
declare(strict_types=1);
namespace Celikom\Website;

/**
 * Read-only presentation of an *owner-accepted* Android A1 stable release.
 * This never enables publishing; the protected publisher owns accepted.json.
 */
final class AndroidReleaseInfo
{
    public const DIRECTORY = '/srv/celikom-releases/public/android-a1-stable';
    private const PACKAGE = 'pro.celikom.yandex.nativeclonelab';
    private const SIGNER = '048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf';

    public function __construct(private readonly string $directory = self::DIRECTORY) {}

    private static function friendlyVersion(int $code): string
    {
        return "100.".max(0,$code-24025628);
    }

    private static function validVersionName(int $code,string $name): bool
    {
        return $name === (string)$code || $name === self::friendlyVersion($code);
    }

    /** Fail closed while there is no approved release or a promotion is in progress. */
    public function version(): ?string
    {
        try {
            $manifest = json_decode($this->read('a1-stable.json', 16384), true, 16, JSON_THROW_ON_ERROR);
            $accepted = json_decode($this->read('accepted.json', 4096), true, 8, JSON_THROW_ON_ERROR);
            if (!is_array($manifest) || !is_array($accepted)) return null;
            $code = $manifest['versionCode'] ?? null;
            $name = $manifest['versionName'] ?? null;
            $hash = $manifest['apkSha256'] ?? null;
            $size = $manifest['sizeBytes'] ?? null;
            if (($manifest['schemaVersion'] ?? null) !== 1
                || ($manifest['enabled'] ?? null) !== true
                || ($manifest['channel'] ?? null) !== 'stable'
                || ($manifest['packageName'] ?? null) !== self::PACKAGE
                || ($manifest['signerSha256'] ?? null) !== self::SIGNER
                || !is_int($code) || $code < 24025620 || $code > 2147483647
                || !is_string($name) || !self::validVersionName($code,$name)
                || !is_int($size) || $size < 1000000 || $size > 209715200
                || !is_string($hash) || !preg_match('/\A[a-f0-9]{64}\z/D', $hash)
                || !is_int($manifest['minSdk'] ?? null) || $manifest['minSdk'] < 21 || $manifest['minSdk'] > 35
                || !is_string($manifest['notesRu'] ?? null) || strlen($manifest['notesRu']) > 1600
                || ($manifest['apkUrl'] ?? null) !== 'https://celikom.com/releases/android/a1/'.$code.'-'.$hash.'.apk') return null;
            if (($accepted['schema'] ?? null) !== 1
                || ($accepted['channel'] ?? null) !== 'stable'
                || ($accepted['https_verified'] ?? null) !== true
                || ($accepted['versionCode'] ?? null) !== $code
                || ($accepted['versionName'] ?? null) !== $name
                || ($accepted['sha256'] ?? null) !== $hash
                || ($accepted['sizeBytes'] ?? null) !== $size) return null;
            $immutable = $this->regular('versions/'.$code.'-'.$hash.'.apk');
            $stable = $this->regular('CELIKOM-Android-stable.apk');
            if ($stable['size'] !== $size || $immutable['size'] !== $size
                || $stable['dev'] !== $immutable['dev'] || $stable['ino'] !== $immutable['ino']) return null;
            return self::friendlyVersion($code);
        } catch (\Throwable) {
            return null;
        }
    }

    private function regular(string $relative): array
    {
        $path = $this->directory.'/'.$relative;
        clearstatcache(true, $path);
        $stat = @lstat($path);
        if (!is_array($stat) || ($stat['mode'] & 0170000) !== 0100000
            || ($stat['mode'] & 0022) !== 0) throw new \RuntimeException('Untrusted Android release');
        return $stat;
    }

    private function read(string $relative, int $maxBytes): string
    {
        $before = $this->regular($relative);
        if ($before['size'] < 1 || $before['size'] > $maxBytes)
            throw new \RuntimeException('Invalid Android release metadata size');
        $bytes = @file_get_contents($this->directory.'/'.$relative, false, null, 0, $maxBytes + 1);
        $after = $this->regular($relative);
        if (!is_string($bytes) || strlen($bytes) !== $before['size']
            || $before['size'] !== $after['size'] || $before['ino'] !== $after['ino']
            || $before['dev'] !== $after['dev'] || $before['mtime'] !== $after['mtime'])
            throw new \RuntimeException('Android release metadata changed');
        return $bytes;
    }
}
