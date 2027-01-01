<?php

declare(strict_types=1);
require dirname(__DIR__).'/bootstrap.php';
use Celikom\ProductAnalytics\{AdminView,Metrics,ArchiveStore};
$dir=sys_get_temp_dir().'/celikom-product-layout-'.bin2hex(random_bytes(6));mkdir($dir,0700);
try{
    $now=time();$today=Metrics::date($now);$date=Metrics::midnight($today);$prior=$date->modify('-1 day')->format('Y-m-d');
    $row=['from'=>$today,'to'=>$today,'accounts'=>12345,'multiple'=>1234,'platforms'=>['windows'=>1234,'android'=>5678,'extension'=>12345,'unknown'=>12],'downloads'=>['windows_site'=>1024,'android_site'=>2048,'windows_release'=>4096,'android_release'=>8192]];
    $yesterday=$row;$yesterday['from']=$prior;$yesterday['to']=$prior;
    $week=$row;$week['from']=$date->modify('-6 days')->format('Y-m-d');
    ArchiveStore::atomicJson($dir.'/snapshot.json',['schema'=>1,'generated_at'=>$now,'started_at'=>$now-86400,'through'=>$now,'periods'=>['today'=>$row,'week'=>$week,'days30'=>$week,'month'=>$week],'daily'=>[$today=>$row,$prior=>$yesterday],'last_hour'=>['hour'=>intdiv($now,3600)*3600-3600,'accounts'=>25,'platforms'=>[]]]);
    // Rendering cached overview and daily rows needs no database queries.
    $pdo=new class extends PDO {public function __construct(){}};
    $view=new AdminView($pdo,['product_analytics_enabled'=>true,'product_analytics_dir'=>$dir]);
    $html=$view->render([],['csrf'=>str_repeat('a',64)]);
    foreach(['Недавние контакты не означают','Платформы определяются по признакам','HTTP 200','Аккаунты учитываются по успешным'] as $removed)if(str_contains($html,$removed))throw new RuntimeException('Technical copy not removed');
    if(str_contains($html,$today.' — '.$today)||substr_count($html,'product-analytics-scroll')!==2||!str_contains($html,'12345')||!str_contains($html,'8192'))throw new RuntimeException('Dates or counters changed');
    $style=file_get_contents(dirname(__DIR__).'/src/Admin/admin-style.css');
    echo '<!doctype html><html lang="ru"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1"><style>'.$style.'</style></head><body><main>'.$html.'</main></body></html>';
}finally{unlink($dir.'/snapshot.json');rmdir($dir);}
