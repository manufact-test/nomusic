<?php
declare(strict_types=1);
require_once __DIR__.'/../src/Update/YandexUpdateAdminStatus.php';
use Celikom\Update\YandexUpdateAdminStatus;
$path=tempnam(sys_get_temp_dir(),'yandex-monitor-');$now=1797537600;
try {
 $data=['schema'=>1,'observedAt'=>gmdate('c',$now),'lastSuccessfulPollAt'=>gmdate('c',$now),'officialVersion'=>'5.132.0','lastReadyVersion'=>'5.131.0.r22544793','pipelineState'=>'failed','pipelineUpdatedAt'=>gmdate('c',$now-2400),'reasonCode'=>'PLAYER_LAYOUT_CHANGED','schedulerLate'=>true,'minimumCompanionVersion'=>'0.24.91','fetchError'=>false];
 file_put_contents($path,json_encode($data));$html=YandexUpdateAdminStatus::render($path,$now);
 foreach(['Сбой подготовки обновления','PLAYER_LAYOUT_CHANGED','5.131.0','задерживается','Ноль ошибок','0.24.91'] as $s) if(!str_contains($html,$s))throw new RuntimeException('missing '.$s);
 $data['lastSuccessfulPollAt']=gmdate('c',$now-1800);$data['pipelineState']='ready';file_put_contents($path,json_encode($data));$html=YandexUpdateAdminStatus::render($path,$now);
 if(!str_contains($html,'Не удалось получить свежие данные'))throw new RuntimeException('stale status hidden');
 $data['lastReadyVersion']='<script>alert(1)</script>';file_put_contents($path,json_encode($data));$html=YandexUpdateAdminStatus::render($path,$now);
 if(str_contains($html,'<script>')||!str_contains($html,'&lt;script&gt;'))throw new RuntimeException('unsafe output');
 unlink($path);if(!str_contains(YandexUpdateAdminStatus::render($path,$now),'Нет данных'))throw new RuntimeException('missing status');
 echo "W218_YANDEX_ADMIN_GLOBAL_FAILURE_STALE_AND_ESCAPE_PASS\n";
} finally {if(is_file($path))unlink($path);}
