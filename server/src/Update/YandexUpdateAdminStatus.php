<?php
declare(strict_types=1);
namespace Celikom\Update;

// Read-only informational observation. Never authorizes a vendor build.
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
        $short=static function(mixed $v):string {
            return is_string($v)&&preg_match('/^(5\.[0-9]{1,4}\.[0-9]{1,3})(?:\.|$)/D',$v,$m)?$m[1]:'нет данных';
        };
        $known=is_array($data)&&($data['schema']??null)===1;
        $data=$known?$data:[];
        $poll=strtotime((string)($data['lastSuccessfulPollAt']??''));
        $stale=!$known||$poll===false||$poll<$now-600||$poll>$now+120||($data['fetchError']??true);
        $phase=$data['pipelineState']??'';
        $failed=$phase==='failed';
        $compatibility=$failed&&in_array($data['reasonCode']??'', ['PLAYER_LAYOUT_CHANGED','RUNTIME_CONTRACT_CHANGED','VENDOR_SMOKE_FAILED'],true);
        $status=$stale?'Нет свежих данных о проверке':($failed?($compatibility?'Подготовка остановлена: проверяем совместимость':'Сбой подготовки обновления'):
            (($data['schedulerLate']??false)?'Проверка обновления задерживается':match($phase){
                'ready'=>'Обновление готово',
                'waiting_celikom'=>'Подготавливается обновление CELIKOM',
                'downloading','checking','publishing'=>'Подготавливаем обновление',
                default=>'Новое обновление ещё не подготовлено'}));
        $error=$failed||$stale||($data['schedulerLate']??false);
        return '<section class="panel"><h3>Подготовка нового обновления Яндекс Музыки</h3>'
            .'<p>Последняя выпущенная версия Яндекса: <strong>'.$short($data['officialVersion']??null).'</strong><br>'
            .'Последняя подготовленная версия: '.$short($data['lastReadyVersion']??null).'</p>'
            .'<p'.($error?' style="color:#c62828"':'').'><strong>'.$status.'</strong></p></section>';
    }
}
