<?php

declare(strict_types=1);
namespace Celikom\ProductAnalytics;

/** Runs only in the hourly, separately locked CLI task; never on the API path. */
final class Collector
{
    public const DOWNLOAD_READ_LIMIT=4194304;
    public function __construct(private readonly \PDO $pdo) {}

    public function activity(string $dir,int $closedBefore): bool
    {
        $paths=glob($dir.'/activity-*.queue')?:[];sort($paths);
        $complete=true;
        foreach($paths as $path){
            if(!preg_match('/^activity-(\d{10})\.queue$/D',basename($path),$m)||is_link($path)) continue;
            $time=\DateTimeImmutable::createFromFormat('!YmdH',$m[1],new \DateTimeZone('UTC'));
            if(!$time||$time->format('YmdH')!==$m[1]) continue;
            $hour=$time->getTimestamp();
            if($hour >= $closedBefore)continue;
            $fp=@fopen($path,'rb');if(!$fp){$complete=false;continue;}
            try {
                if(!flock($fp,LOCK_EX|LOCK_NB)){$complete=false;continue;}
                $stat=fstat($fp);
                if(!$stat||$stat['size']>ActivitySpool::MAX_BYTES||($stat['mode']&0170000)!==0100000)throw new \RuntimeException('invalid_activity_queue');
                $unique=[];
                while(($line=fgets($fp,96))!==false){
                    if(!preg_match('/^([1-9][0-9]{0,18}) (windows|android|extension|unknown)\n$/D',$line,$parts))throw new \RuntimeException('invalid_activity_row');
                    $unique[$parts[1].':'.$parts[2]]=[$parts[1],$parts[2]];
                }
                $day=Metrics::date($hour);
                // Replaying the same file after a crash cannot increment any metric.
                foreach(array_chunk(array_values($unique),500) as $chunk){
                    $sql='INSERT INTO product_activity_days(activity_day,user_id,platform,last_hour) VALUES '.implode(',',array_fill(0,count($chunk),'(?,?,?,?)')).' ON DUPLICATE KEY UPDATE last_hour=GREATEST(last_hour,VALUES(last_hour))';
                    $params=[];foreach($chunk as [$id,$platform])array_push($params,$day,$id,$platform,$hour);
                    $this->pdo->prepare($sql)->execute($params);
                }
                if(!unlink($path))throw new \RuntimeException('activity_queue_cleanup');
            }finally{flock($fp,LOCK_UN);fclose($fp);}
        }
        return $complete;
    }

    /** Strict privacy-safe dedicated Nginx format; do not ingest default access logs. */
    public static function downloadLine(string $line): ?array
    {
        if(!preg_match('/^(\d{10})(?:\.\d{1,3})?\|(windows_site|android_site|windows_release|android_release)\|(\d{3})\|(\d{1,12})\|(\d{1,12}|-)\|(OK|-|)\n$/D',$line,$m))throw new \RuntimeException('invalid_download_log_format');
        // A lower bound: full successful HTTP 200 transfers, not installations or humans.
        // Never count resumed/partial 206 responses (no user fingerprint/dedup tracking).
        if($m[3]!=='200'||$m[6]!=='OK'||$m[5]==='-'||(int)$m[4]<=0||(int)$m[4]!== (int)$m[5])return null;
        return [Metrics::date((int)$m[1]),$m[2]];
    }

    public function downloads(string $log): bool
    {
        if($log===''||!str_starts_with($log,'/')||!is_file($log)||is_link($log))return false;
        $paths=[];for($i=14;$i>=1;--$i)if(is_file($log.'.'.$i)&&!is_link($log.'.'.$i))$paths[]=$log.'.'.$i;
        $paths[]=$log;$budget=self::DOWNLOAD_READ_LIMIT;$complete=true;
        foreach($paths as $path){
            $fp=@fopen($path,'rb');if(!$fp)return false;
            try{
                $st=fstat($fp);if(!$st||($st['mode']&0170000)!==0100000)throw new \RuntimeException('invalid_download_log');
                // The first complete line also distinguishes inode reuse after rotation.
                $first=fgets($fp,512);
                if($first===false)continue;
                if(!str_ends_with($first,"\n")){$complete=false;continue;}
                $key=(string)$st['dev'].':'.(string)$st['ino'].':'.substr(hash('sha256',$first),0,24);
                if(strlen($key)>80)throw new \RuntimeException('download_log_identity');
                $q=$this->pdo->prepare('SELECT byte_offset FROM product_download_offsets WHERE file_identity=?');$q->execute([$key]);
                $old=$q->fetchColumn();$offset=$old===false?0:(int)$old;
                if($offset>$st['size']||fseek($fp,$offset)!==0)throw new \RuntimeException('download_log_truncated');
                $counts=[];$end=$offset;
                while($budget>0 && ($line=fgets($fp,512))!==false){
                    if(!str_ends_with($line,"\n")){
                        if(strlen($line)>=511)throw new \RuntimeException('download_log_line_too_long');
                        $complete=false;break;
                    }
                    $budget-=strlen($line);$end+=strlen($line);
                    $entry=self::downloadLine($line);
                    if($entry!==null){[$day,$kind]=$entry;$counts[$day][$kind]=($counts[$day][$kind]??0)+1;}
                }
                if($end<$st['size'])$complete=false;
                if($end>$offset){
                    // Counts and cursor commit together: exactly once even after restart/rename.
                    $this->pdo->beginTransaction();
                    try{
                        $q=$this->pdo->prepare('INSERT INTO product_download_days(activity_day,kind,completed) VALUES (?,?,?) ON DUPLICATE KEY UPDATE completed=completed+VALUES(completed)');
                        foreach($counts as $day=>$kinds)foreach($kinds as $kind=>$n)$q->execute([$day,$kind,$n]);
                        $this->pdo->prepare('INSERT INTO product_download_offsets(file_identity,byte_offset) VALUES (?,?) ON DUPLICATE KEY UPDATE byte_offset=VALUES(byte_offset),updated_at=CURRENT_TIMESTAMP')->execute([$key,$end]);
                        $this->pdo->commit();
                    }catch(\Throwable $e){if($this->pdo->inTransaction())$this->pdo->rollBack();throw $e;}
                }
            }finally{fclose($fp);}
        }
        return $complete;
    }
}
