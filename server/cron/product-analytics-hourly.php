<?php

declare(strict_types=1);
require dirname(__DIR__).'/bootstrap.php';
$config=require dirname(__DIR__).'/config/app.php';
if(!($config['product_analytics_enabled']??false)){fwrite(STDOUT,"Product analytics disabled.\n");exit(0);}
try{
    $job=new Celikom\ProductAnalytics\HourlyJob(Celikom\Database\Connection::open($config),$config);
    if(!$job->run(time())){fwrite(STDERR,"Product analytics not ready; retry next hour.\n");exit(1);}
    fwrite(STDOUT,"Product analytics snapshot and retention checked.\n");
}catch(Throwable){fwrite(STDERR,"Product analytics job failed; customer service unchanged, work data retained.\n");exit(1);}
