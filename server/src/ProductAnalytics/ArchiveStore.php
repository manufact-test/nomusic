<?php

declare(strict_types=1);
namespace Celikom\ProductAnalytics;

use Celikom\Auth\UserMetrics;
use Celikom\Support\MoscowTime;

final class ArchiveStore
{
    public const FILES=['summary'=>'summary.csv','accounts'=>'accounts.csv'];
    public function __construct(private readonly \PDO $pdo,private readonly string $dir) {}
    public static function validMonth(string $month): bool
    {return preg_match('/^20[0-9]{2}-(?:0[1-9]|1[0-2])$/D',$month)===1;}
    public static function atomicJson(string $path,array $value): void
    {
        $tmp=tempnam(dirname($path),'.product-');if(!$tmp)throw new \RuntimeException('analytics_temp');
        try{
            chmod($tmp,0600);
            $text=json_encode($value,JSON_THROW_ON_ERROR|JSON_UNESCAPED_SLASHES)."\n";
            if(file_put_contents($tmp,$text)!==strlen($text)||!rename($tmp,$path))throw new \RuntimeException('analytics_publish');
        }finally{if(is_file($tmp))unlink($tmp);}
    }
    public function manifest(string $month): ?array
    {
        if(!self::validMonth($month))return null;
        $path=$this->dir.'/archive-'.$month;
        if(!is_dir($path)||is_link($path))return null;
        $file=$path.'/manifest.json';if(!is_file($file)||is_link($file)||filesize($file)>8192)return null;
        $v=json_decode((string)file_get_contents($file),true);
        if(!is_array($v)||($v['schema']??null)!==1||($v['month']??null)!==$month)return null;
        foreach(self::FILES as $kind=>$name){
            $f=$path.'/'.$name;$entry=$v['files'][$kind]??null;
            if(!is_array($entry)||!is_file($f)||is_link($f)||!is_int($entry['bytes']??null)||$entry['bytes']!==filesize($f)
                ||!is_string($entry['sha256']??null)||!hash_equals($entry['sha256'],(string)hash_file('sha256',$f)))return null;
        }
        return $v;
    }
    public function file(string $month,string $kind): ?string
    {
        if(!isset(self::FILES[$kind])||$this->manifest($month)===null)return null;
        return $this->dir.'/archive-'.$month.'/'.self::FILES[$kind];
    }
    public function months(): array
    {
        $ret=[];foreach(glob($this->dir.'/archive-????-??',GLOB_ONLYDIR)?:[] as $path){
            $month=substr(basename($path),8);
            // Listing is cheap; full hash check is at download and retention time.
            if(self::validMonth($month)&&!is_link($path)&&is_file($path.'/manifest.json')&&!is_link($path.'/manifest.json'))$ret[]=$month;
        }
        rsort($ret);return $ret;
    }
    private static function csvRow($fp,array $row): void
    {if(fputcsv($fp,$row,',','"','')===false)throw new \RuntimeException('analytics_csv_write');}
    private static function csvOpen(string $path)
    {
        $fp=fopen($path,'xb');if(!$fp)throw new \RuntimeException('analytics_csv_open');chmod($path,0600);
        if(fwrite($fp,"\xEF\xBB\xBF")!==3){fclose($fp);throw new \RuntimeException('analytics_csv_write');}return $fp;
    }
    private function summaryRow($fp,string $type,array $stats,int $coverageStart): void
    {
        $from=Metrics::midnight($stats['from']);$to=Metrics::midnight($stats['to'])->modify('+1 day');
        $growth=(new UserMetrics($this->pdo))->forPeriod(MoscowTime::utc($from),MoscowTime::utc($to));
        self::csvRow($fp,[$type,$stats['from'],$stats['to'],$stats['accounts'],$stats['multiple'],...array_values($stats['platforms']),...array_values($stats['downloads']),$growth['new'],$growth['first'],$growth['active'],$growth['returning'],gmdate('c',$coverageStart),$to->getTimestamp()<=$coverageStart?'before_collection':($from->getTimestamp()<$coverageStart?'partial':'observed')]);
    }
    public function create(string $month,int $coverageStart,int $now): void
    {
        if(!self::validMonth($month))throw new \InvalidArgumentException('invalid_month');
        $start=Metrics::midnight($month.'-01');$end=$start->modify('first day of next month');
        // Seal only after the month and a full grace day have elapsed.
        if($end->getTimestamp()+86400>$now)throw new \InvalidArgumentException('archive_not_closed');
        $destination=$this->dir.'/archive-'.$month;
        if(file_exists($destination)||is_link($destination)){
            if($this->manifest($month)===null)throw new \RuntimeException('existing_archive_invalid');return;
        }
        $temp=$this->dir.'/.archive-'.$month.'-'.bin2hex(random_bytes(6));
        if(!mkdir($temp,0700))throw new \RuntimeException('analytics_archive_temp');
        try{
            $metrics=new Metrics($this->pdo);
            $fp=self::csvOpen($temp.'/summary.csv');
            try{
                self::csvRow($fp,['row_type','from_moscow','to_moscow','contact_accounts','multiple_known_platforms','windows','android','extension','unknown',...Metrics::DOWNLOAD_KINDS,'new_verified_accounts','first_activations','confirmed_starts_distinct','returning_starts','collection_started_utc','coverage']);
                // Calendar days and exact month unique totals (never sum daily distinct counts).
                for($day=$start;$day<$end;$day=$day->modify('+1 day')){
                    $date=$day->format('Y-m-d');self::summaryRow($fp,'day',$metrics->range($date,$date),$coverageStart);
                }
                self::summaryRow($fp,'month',$metrics->range($start->format('Y-m-d'),$end->modify('-1 day')->format('Y-m-d')),$coverageStart);
                if(!fflush($fp)||!fsync($fp))throw new \RuntimeException('analytics_csv_flush');
            }finally{fclose($fp);}
            $fp=self::csvOpen($temp.'/accounts.csv');
            try{
                self::csvRow($fp,['account_id','active_days','windows_days','android_days','extension_days','unknown_days','last_contact_hour_utc']);
                $this->pdo->setAttribute(\PDO::MYSQL_ATTR_USE_BUFFERED_QUERY,false);
                try{
                    $s=$this->pdo->prepare("SELECT user_id,COUNT(DISTINCT activity_day) AS active_days,
                        SUM(platform='windows') AS windows_days,SUM(platform='android') AS android_days,
                        SUM(platform='extension') AS extension_days,SUM(platform='unknown') AS unknown_days,
                        MAX(last_hour) AS last_hour FROM product_activity_days WHERE activity_day>=? AND activity_day<? GROUP BY user_id ORDER BY user_id");
                    $s->execute([$start->format('Y-m-d'),$end->format('Y-m-d')]);
                    while($row=$s->fetch())self::csvRow($fp,[$row['user_id'],$row['active_days'],$row['windows_days'],$row['android_days'],$row['extension_days'],$row['unknown_days'],gmdate('Y-m-d H:00:00',(int)$row['last_hour'])]);
                    $s->closeCursor();
                }finally{$this->pdo->setAttribute(\PDO::MYSQL_ATTR_USE_BUFFERED_QUERY,true);}
                if(!fflush($fp)||!fsync($fp))throw new \RuntimeException('analytics_csv_flush');
            }finally{fclose($fp);}
            $manifest=['schema'=>1,'month'=>$month,'generated_at'=>gmdate('c',$now),'collection_started_at'=>gmdate('c',$coverageStart),'files'=>[]];
            foreach(self::FILES as $kind=>$name)$manifest['files'][$kind]=['bytes'=>filesize($temp.'/'.$name),'sha256'=>hash_file('sha256',$temp.'/'.$name)];
            self::atomicJson($temp.'/manifest.json',$manifest);
            if(!rename($temp,$destination)||$this->manifest($month)===null)throw new \RuntimeException('analytics_archive_verify');
        }finally{
            if(is_dir($temp)){foreach(array_merge(array_values(self::FILES),['manifest.json']) as $name)if(is_file($temp.'/'.$name))unlink($temp.'/'.$name);rmdir($temp);}
        }
    }
    public function prune(string $cutoff): void
    {
        Metrics::midnight($cutoff);
        // Never delete a work row until both corresponding CSV files have been verified.
        foreach(['product_activity_days','product_download_days'] as $table){
            // Fast indexed empty check: never re-hash years of archives on each hourly tick.
            $s=$this->pdo->prepare('SELECT MIN(activity_day) FROM '.$table.' WHERE activity_day<?');$s->execute([$cutoff]);
            $oldest=$s->fetchColumn();if(!is_string($oldest)||$oldest==='')continue;
            $month=substr($oldest,0,7);if($this->manifest($month)===null)continue;
            $start=$month.'-01';$end=min(Metrics::midnight($start)->modify('first day of next month')->format('Y-m-d'),$cutoff);
            $q=$this->pdo->prepare('DELETE FROM '.$table.' WHERE activity_day>=? AND activity_day<? LIMIT 5000');
            for($i=0;$i<10;++$i){$q->execute([$start,$end]);if($q->rowCount()<5000)break;}
        }
    }
}
