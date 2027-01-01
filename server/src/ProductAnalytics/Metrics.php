<?php

declare(strict_types=1);
namespace Celikom\ProductAnalytics;

use Celikom\Support\MoscowTime;

final class Metrics
{
    public const DOWNLOAD_KINDS=['windows_site','android_site','windows_release','android_release'];
    public function __construct(private readonly \PDO $pdo) {}
    public static function date(int $timestamp): string
    { return (new \DateTimeImmutable('@'.$timestamp))->setTimezone(MoscowTime::zone())->format('Y-m-d'); }
    public static function midnight(string $date): \DateTimeImmutable
    {
        $d=\DateTimeImmutable::createFromFormat('!Y-m-d',$date,MoscowTime::zone());
        if (!$d || $d->format('Y-m-d')!==$date) throw new \InvalidArgumentException('invalid_date');
        return $d;
    }
    public function range(string $from,string $to): array
    {
        $a=self::midnight($from);$b=self::midnight($to);
        if ($a>$b || $a->diff($b)->days>62) throw new \InvalidArgumentException('invalid_range');
        $s=$this->pdo->prepare("SELECT COUNT(*) AS accounts,
            COALESCE(SUM(w),0) AS windows,COALESCE(SUM(a),0) AS android,
            COALESCE(SUM(e),0) AS extension,COALESCE(SUM(x),0) AS unknown,
            COALESCE(SUM(w+a+e>1),0) AS multiple FROM (
            SELECT user_id,MAX(platform='windows') AS w,MAX(platform='android') AS a,
            MAX(platform='extension') AS e,MAX(platform='unknown') AS x
            FROM product_activity_days WHERE activity_day BETWEEN ? AND ? GROUP BY user_id) AS per_account");
        $s->execute([$from,$to]);$row=$s->fetch();
        $platforms=[];foreach(ActivitySpool::PLATFORMS as $platform)$platforms[$platform]=(int)$row[$platform];
        $total=(int)$row['accounts'];$multi=(int)$row['multiple'];
        $s=$this->pdo->prepare('SELECT kind,SUM(completed) AS n FROM product_download_days WHERE activity_day BETWEEN ? AND ? GROUP BY kind');
        $s->execute([$from,$to]);$downloads=array_fill_keys(self::DOWNLOAD_KINDS,0);
        foreach($s->fetchAll() as $row) $downloads[$row['kind']]=(int)$row['n'];
        return ['from'=>$from,'to'=>$to,'accounts'=>$total,'multiple'=>$multi,'platforms'=>$platforms,'downloads'=>$downloads];
    }
    public function daily(string $from,string $to): array
    {
        $start=self::midnight($from);$end=self::midnight($to);
        if($start>$end||$start->diff($end)->days>62)throw new \InvalidArgumentException('invalid_range');
        $rows=[];for($day=$start;$day<=$end;$day=$day->modify('+1 day')){
            $date=$day->format('Y-m-d');$rows[$date]=['from'=>$date,'to'=>$date,'accounts'=>0,'multiple'=>0,'platforms'=>array_fill_keys(ActivitySpool::PLATFORMS,0),'downloads'=>array_fill_keys(self::DOWNLOAD_KINDS,0)];
        }
        $s=$this->pdo->prepare("SELECT activity_day,COUNT(*) AS accounts,
            SUM(w) AS windows,SUM(a) AS android,SUM(e) AS extension,SUM(x) AS unknown,SUM(w+a+e>1) AS multiple FROM (
            SELECT activity_day,user_id,MAX(platform='windows') AS w,MAX(platform='android') AS a,
            MAX(platform='extension') AS e,MAX(platform='unknown') AS x
            FROM product_activity_days WHERE activity_day BETWEEN ? AND ? GROUP BY activity_day,user_id) AS per_account GROUP BY activity_day");
        $s->execute([$from,$to]);foreach($s->fetchAll() as $row){$date=$row['activity_day'];$rows[$date]['accounts']=(int)$row['accounts'];$rows[$date]['multiple']=(int)$row['multiple'];foreach(ActivitySpool::PLATFORMS as $p)$rows[$date]['platforms'][$p]=(int)$row[$p];}
        $s=$this->pdo->prepare('SELECT activity_day,kind,completed FROM product_download_days WHERE activity_day BETWEEN ? AND ?');
        $s->execute([$from,$to]);foreach($s->fetchAll() as $row)$rows[$row['activity_day']]['downloads'][$row['kind']]=(int)$row['completed'];
        return array_reverse($rows,true);
    }
    public function hour(int $hour): array
    {
        $s=$this->pdo->prepare('SELECT platform,COUNT(DISTINCT user_id) AS n FROM product_activity_days WHERE last_hour=? GROUP BY platform');
        $s->execute([$hour]);$platforms=array_fill_keys(ActivitySpool::PLATFORMS,0);
        foreach($s->fetchAll() as $row) $platforms[$row['platform']]=(int)$row['n'];
        $s=$this->pdo->prepare('SELECT COUNT(DISTINCT user_id) FROM product_activity_days WHERE last_hour=?');$s->execute([$hour]);
        return ['hour'=>$hour,'accounts'=>(int)$s->fetchColumn(),'platforms'=>$platforms];
    }
    public function account(int $id,string $from,string $to): array
    {
        $a=self::midnight($from);$b=self::midnight($to);
        if($id<1||$a>$b||$a->diff($b)->days>62) throw new \InvalidArgumentException('invalid_account');
        $s=$this->pdo->prepare('SELECT platform,COUNT(*) AS active_days,MAX(last_hour) AS last_hour FROM product_activity_days WHERE user_id=? AND activity_day BETWEEN ? AND ? GROUP BY platform');
        $s->execute([$id,$from,$to]);return $s->fetchAll();
    }
}
