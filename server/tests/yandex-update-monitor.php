<?php
declare(strict_types=1);
require_once __DIR__.'/../src/Update/YandexUpdateAdminStatus.php';
use Celikom\Update\YandexUpdateAdminStatus;
$path=tempnam(sys_get_temp_dir(),'yandex-monitor-');$now=1797537600;
try {
 $data=['schema'=>1,'observedAt'=>gmdate('c',$now),'lastSuccessfulPollAt'=>gmdate('c',$now),'officialVersion'=>'5.132.0','lastReadyVersion'=>'5.131.0.r22544793','pipelineState'=>'failed','pipelineUpdatedAt'=>gmdate('c',$now-2400),'reasonCode'=>'PLAYER_LAYOUT_CHANGED','schedulerLate'=>true,'minimumCompanionVersion'=>'0.24.91','fetchError'=>false];
 file_put_contents($path,json_encode($data));$html=YandexUpdateAdminStatus::render($path,$now);
 foreach(['<h3>Подготовка нового обновления','Подготовка остановлена: проверяем совместимость','color:#c62828','Последняя выпущенная версия Яндекса','Последняя подготовленная версия: 5.131.0'] as $s) if(!str_contains($html,$s))throw new RuntimeException('missing '.$s);
 foreach(['r22544793','PLAYER_LAYOUT_CHANGED','разработчик','0.24.91','Москва','Ноль ошибок'] as $s)if(str_contains($html,$s))throw new RuntimeException('unexpected detail '.$s);
 $data['reasonCode']='AUTOMATIC_CHECK_FAILED';file_put_contents($path,json_encode($data));
 if(!str_contains(YandexUpdateAdminStatus::render($path,$now),'Сбой подготовки обновления'))throw new RuntimeException('transient failure mislabeled');
 $data['lastSuccessfulPollAt']=gmdate('c',$now-1800);$data['pipelineState']='ready';file_put_contents($path,json_encode($data));$html=YandexUpdateAdminStatus::render($path,$now);
 if(!str_contains($html,'Нет свежих данных'))throw new RuntimeException('stale status hidden');
 $data['lastReadyVersion']='<script>alert(1)</script>';file_put_contents($path,json_encode($data));$html=YandexUpdateAdminStatus::render($path,$now);
 if(str_contains($html,'<script>')||!str_contains($html,'нет данных'))throw new RuntimeException('unsafe output');
 unlink($path);if(!str_contains(YandexUpdateAdminStatus::render($path,$now),'Нет свежих данных'))throw new RuntimeException('missing status');
 echo "W218_YANDEX_ADMIN_COMPACT_FAILURE_FRESHNESS_AND_SAFE_VERSION_PASS\n";
} finally {if(is_file($path))unlink($path);}
