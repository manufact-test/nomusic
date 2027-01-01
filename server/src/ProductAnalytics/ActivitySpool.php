<?php

declare(strict_types=1);
namespace Celikom\ProductAnalytics;

/** Optional, bounded, post-response observation of existing authenticated contacts. */
final class ActivitySpool
{
    public const MAX_BYTES = 4194304;
    public const PLATFORMS = ['windows','android','extension','unknown'];

    public static function platform(array $headers): string
    {
        $ua = $headers['user-agent'] ?? '';
        $origin = $headers['origin'] ?? '';
        if (!is_string($ua) || !is_string($origin) || strlen($ua)>1024 || strlen($origin)>256) return 'unknown';
        $signals = [];
        if (preg_match('~(?:^|\s)CELIKOM-WindowsCompanion/[0-9.]+(?:\s|$)~D', $ua)) $signals[]='windows';
        // Only a native Android runtime UA; browser Android and tablets cannot be reliably distinguished.
        if (preg_match('~^Dalvik/[0-9.]+ \(Linux; U; Android [0-9]~', $ua)) $signals[]='android';
        if (preg_match('~^chrome-extension://[a-p]{32}$~D', $origin)) $signals[]='extension';
        return count($signals)===1 ? $signals[0] : 'unknown';
    }

    public static function directory(array $config): ?string
    {
        $dir=$config['product_analytics_dir']??'';
        // No automatic directory creation, symlink or use of the public app tree.
        if (!is_string($dir) || !str_starts_with($dir,'/') || !is_dir($dir) || is_link($dir) || realpath($dir)!==$dir) return null;
        if ((fileperms($dir)&0007)!==0) return null;
        return $dir;
    }

    public static function observer(array $config, array $headers): ?\Closure
    {
        $schedule=$config['support_after_response']??null;
        if (!($config['product_analytics_enabled']??false) || !$schedule instanceof \Closure) return null;
        $platform=self::platform($headers);
        return static function(int $userId) use($config,$schedule,$platform): void {
            if ($userId<1) return;
            // Only the ID and inferred enum cross the boundary. Never headers, tokens or email.
            try {
                $schedule(static function() use($config,$userId,$platform): void {
                    try { self::append($config,$userId,$platform,time()); } catch(\Throwable) { /* analytics is expendable */ }
                });
            } catch(\Throwable) { /* no effect on customer response */ }
        };
    }

    public static function append(array $config,int $userId,string $platform,int $now): bool
    {
        if (!($config['product_analytics_enabled']??false) || $userId<1 || !in_array($platform,self::PLATFORMS,true)) return false;
        $dir=self::directory($config);
        if ($dir===null) return false;
        // Circuit breaker bounds backlog when the independent worker is absent or unhealthy.
        $heartbeat=$dir.'/heartbeat';
        clearstatcache(true,$heartbeat);
        $mtime=@filemtime($heartbeat);
        if ($mtime===false || is_link($heartbeat) || $mtime<$now-10800 || $mtime>$now+60) return false;
        $path=$dir.'/activity-'.gmdate('YmdH',$now).'.queue';
        if (is_link($path)) return false;
        $fp=@fopen($path,'ab');
        if (!$fp) return false;
        @chmod($path,0600);
        try {
            if (!@flock($fp,LOCK_EX|LOCK_NB)) return false;
            $stat=fstat($fp);
            $line=$userId.' '.$platform."\n";
            if (!$stat || ($stat['mode']&0170000)!==0100000 || $stat['size']+strlen($line)>self::MAX_BYTES) return false;
            if (@fwrite($fp,$line)===strlen($line)) return true;
            // Avoid leaving a partial record if the filesystem reports a short write.
            @ftruncate($fp,(int)$stat['size']);
            return false;
        } finally { @flock($fp,LOCK_UN); fclose($fp); }
    }
}
