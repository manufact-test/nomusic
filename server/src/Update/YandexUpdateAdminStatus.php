<?php
declare(strict_types=1);
namespace Celikom\Update;

// Monitor data is informational only; it cannot change the approved catalog.
final class YandexUpdateAdminStatus
{
    public static function render(?string $path = null, ?int $now = null): string
    {
        $now ??= time(); $path ??= '/var/lib/celikom-yandex-monitor/status.json';
        $data = null;
        if (is_file($path) && !is_link($path) && filesize($path) <= 16384) {
            $raw = file_get_contents($path);
            if (is_string($raw)) $data = json_decode($raw, true);
        }
        $e=static fn(mixed $v):string=>htmlspecialchars((string)$v,ENT_QUOTES|ENT_SUBSTITUTE,'UTF-8');
        $html='<section class="panel"><h2>Обновление Яндекс Музыки — общий статус</h2>';
        if (!is_array($data) || ($data['schema']??null)!==1) {
            return $html.'<p><strong>Нет данных о проверке обновлений.</strong> Нельзя считать, что новых обновлений нет. Требуется проверить мониторинг.</p></section>';
        }
        $version=is_string($data['officialVersion']??null)&&preg_match('/^5\.[0-9]{1,4}\.[0-9]{1,3}$/D',$data['officialVersion'])?$data['officialVersion']:'не определена';
        $last=is_string($data['lastReadyVersion']??null)?$data['lastReadyVersion']:'нет данных';
        $stage=match($data['pipelineState']??'') {'ready'=>'Обновление готово','failed'=>'Сбой подготовки обновления','downloading'=>'Загружаем новую версию для проверки','checking'=>'Проверяем совместимость','publishing'=>'Публикуем проверенное обновление',default=>'Новая версия обнаружена. Подготовка ещё не началась'};
        $lastPoll=strtotime((string)($data['lastSuccessfulPollAt']??''));
        $stale=$lastPoll===false || $lastPoll<$now-600 || $lastPoll>$now+120;
        if ($stale || ($data['fetchError']??true)) $html.='<p><strong>Не удалось получить свежие данные мониторинга.</strong> Показан последний известный результат.</p>';
        $html.='<p>Последняя версия Яндекса: <strong>'.$e($version).'</strong><br>Последняя подготовленная версия: '.$e($last).'</p><p><strong>'.$e($stage).'</strong></p>';
        if (($data['pipelineState']??'')==='failed') $html.='<p>Проблема на этапе общей подготовки, до установки на компьютеры. Нужно обратиться к разработчику CELIKOM. Ноль ошибок в таблице компьютеров не означает, что подготовка прошла успешно.</p>';
        if (($data['schedulerLate']??false)===true) $html.='<p><strong>Автоматическая проверка задерживается.</strong> Свежего результата больше 15 минут. Время следующего запуска не подтверждено.</p>';
        $reason=$data['reasonCode']??'';
        if (is_string($reason)&&preg_match('/^[A-Z0-9_]{1,80}$/D',$reason)) $html.='<p>Код для диагностики: <code>'.$e($reason).'</code></p>';
        $minimum=$data['minimumCompanionVersion']??'';
        if (is_string($minimum)&&preg_match('/^0\.[0-9]{1,4}\.[0-9]{1,4}$/D',$minimum)) $html.='<p>Для нового канала обновлений нужен CELIKOM '.$e($minimum).' или новее. Он доставляется штатным обновлением CELIKOM.</p>';
        foreach (['pipelineUpdatedAt'=>'Результат автоматической проверки','lastSuccessfulPollAt'=>'Связь с мониторингом'] as $key=>$label) {
            $value=$data[$key]??null;
            if (is_string($value)&&strlen($value)<=40) {
                try {$date=(new \DateTimeImmutable($value))->setTimezone(new \DateTimeZone('Europe/Moscow'))->format('d.m.Y H:i:s');$html.='<p>'.$e($label).' (Москва): '.$e($date).'</p>';}catch(\Exception){}
            }
        }
        return $html.'<p>Ниже — отдельные результаты установки на компьютерах. <a href="/admin?tab=updates">Обновления по компьютерам</a></p></section>';
    }
}
