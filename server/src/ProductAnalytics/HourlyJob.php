<?php

declare(strict_types=1);
namespace Celikom\ProductAnalytics;

final class HourlyJob
{
    public function __construct(private readonly \PDO $pdo,private readonly array $config) {}
    public function run(int $now): bool
    {
        if(!($this->config['product_analytics_enabled']??false))return false;
        $dir=ActivitySpool::directory($this->config);if($dir===null)throw new \RuntimeException('analytics_private_directory');
        $lockPath=$dir.'/worker.lock';if(is_link($lockPath))throw new \RuntimeException('analytics_lock');
        $lock=fopen($lockPath,'c');if(!$lock)throw new \RuntimeException('analytics_lock');chmod($lockPath,0600);
        try{
            if(!flock($lock,LOCK_EX|LOCK_NB))return false;
            $this->pdo->exec('SET SESSION innodb_lock_wait_timeout=2');
            $collector=new Collector($this->pdo);$metrics=new Metrics($this->pdo);$archives=new ArchiveStore($this->pdo,$dir);
            // At :10 each hour, the previous UTC hour has been closed for ten minutes.
            $closed=intdiv($now,3600)*3600;
            if($now-$closed<300)$closed-=3600;
            $activityReady=$collector->activity($dir,$closed);
            $downloadsReady=$collector->downloads((string)($this->config['product_analytics_download_log']??''));
            if(!$activityReady||!$downloadsReady)return false;
            $coveragePath=$dir.'/coverage.json';
            if(is_link($coveragePath))throw new \RuntimeException('coverage_invalid');
            if(!is_file($coveragePath))ArchiveStore::atomicJson($coveragePath,['started_at'=>$now]);
            $coverage=json_decode((string)file_get_contents($coveragePath),true);$started=$coverage['started_at']??null;
            if(!is_int($started)||$started>$now)throw new \RuntimeException('coverage_invalid');
            $today=Metrics::midnight(Metrics::date($now));$date=$today->format('Y-m-d');
            $periods=[];
            foreach(['today'=>$date,'week'=>$today->modify('-6 days')->format('Y-m-d'),'days30'=>$today->modify('-29 days')->format('Y-m-d'),'month'=>$today->format('Y-m-01')] as $name=>$from){
                $periods[$name]=$metrics->range($from,$date);
            }
            // Publish a small, atomic read model. No automatic admin polling.
            ArchiveStore::atomicJson($dir.'/snapshot.json',['schema'=>1,'generated_at'=>$now,'started_at'=>$started,'through'=>$closed,
                'periods'=>$periods,'daily'=>$metrics->daily($today->modify('-29 days')->format('Y-m-d'),$date),'last_hour'=>$metrics->hour($closed-3600)]);
            // Catch up at most three closed months per run. Failure keeps work data intact.
            $month=Metrics::midnight(substr(Metrics::date($started),0,7).'-01');$made=0;
            $existing=array_fill_keys($archives->months(),true);
            while($month->modify('first day of next month')->getTimestamp()+86400<=$now){
                $key=$month->format('Y-m');
                if(!isset($existing[$key])){$archives->create($key,$started,$now);if(++$made>=3)break;}
                $month=$month->modify('first day of next month');
            }
            $archives->prune($today->modify('-59 days')->format('Y-m-d'));
            // Offsets are tiny metadata, not browsing data; keep long enough for rotation.
            // Remove only after successful processing, well beyond configured fifteen daily files.
            $this->pdo->exec('DELETE FROM product_download_offsets WHERE updated_at<UTC_TIMESTAMP()-INTERVAL 60 DAY');
            // Heartbeat opens the optional spool circuit only after all steps succeed.
            ArchiveStore::atomicJson($dir.'/heartbeat',['updated_at'=>$now]);
            return true;
        }finally{flock($lock,LOCK_UN);fclose($lock);}
    }
}
