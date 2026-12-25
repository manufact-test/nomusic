<?php
declare(strict_types=1);
namespace Celikom\Update;

final class UpdateDeliveryAdminView
{
    public function __construct(private readonly \PDO $pdo) {}
    public function render(array $query): string
    {
        $e=static fn(mixed $v):string=>htmlspecialchars((string)$v,ENT_QUOTES|ENT_SUBSTITUTE,'UTF-8');
        // A release goal applies to every previously reporting Windows device.
        // Missing target acknowledgement stays pending instead of disappearing
        // from the denominator when everyone else has already succeeded.
        $kind=is_string($query['update_kind']??null)?$query['update_kind']:'';
        $target=is_string($query['target']??null)&&strlen($query['target'])<=64?$query['target']:'';
        $q=$this->pdo->query('SELECT kind,target_version,identity_hash,MAX(started_at) AS first_attempt FROM update_deliveries GROUP BY kind,target_version,identity_hash');
        $goals=[];
        foreach($q->fetchAll(\PDO::FETCH_ASSOC) as $r){
            if(($kind!==''&&$r['kind']!==$kind)||($target!==''&&$r['target_version']!==$target))continue;
            $old=$goals[$r['kind']]??null;
            $compare=$old===null?1:version_compare($r['target_version'],$old['target_version']);
            if($old===null||$compare>0||$compare===0&&$r['first_attempt']>$old['first_attempt'])$goals[$r['kind']]=$r;
        }
        $parts=[];$args=[];
        foreach($goals as $goal){
            $parts[]="SELECT dev.user_id,dev.installation_id,? AS kind,? AS target_version,
                COALESCE(r.current_version,dev.current_version) AS current_version,? AS identity_hash,
                COALESCE(r.attempt_id,'') AS attempt_id,COALESCE(r.attempts,0) AS attempts,
                COALESCE(r.failures,0) AS failures,COALESCE(r.stage,'pending') AS stage,
                COALESCE(r.reason,'TARGET_NOT_RECEIVED') AS reason,COALESCE(r.last_failure,'') AS last_failure,
                COALESCE(r.started_at,dev.first_contact) AS started_at,COALESCE(r.updated_at,dev.last_contact) AS updated_at,
                r.retry_at,dev.last_contact AS last_contact_at
                FROM (SELECT user_id,installation_id,MIN(started_at) AS first_contact,MAX(last_contact_at) AS last_contact,
                    SUBSTRING_INDEX(GROUP_CONCAT(current_version ORDER BY updated_at DESC SEPARATOR ','),',',1) AS current_version
                    FROM update_deliveries WHERE kind=? GROUP BY user_id,installation_id) dev
                LEFT JOIN update_deliveries r ON r.user_id=dev.user_id AND r.installation_id=dev.installation_id
                    AND r.kind=? AND r.identity_hash=?";
            array_push($args,$goal['kind'],$goal['target_version'],$goal['identity_hash'],$goal['kind'],$goal['kind'],$goal['identity_hash']);
        }
        if(!$parts)return YandexUpdateAdminStatus::render().'<h2>История обновлений по компьютерам</h2><p>Отчётов пока нет. Они появятся после запуска версии с контролем обновлений.</p>';
        $source='('.implode(' UNION ALL ',$parts).')';
        $where='1=1';
        $q=$this->pdo->prepare("SELECT d.stage,COUNT(*) AS total FROM $source d WHERE $where GROUP BY d.stage");$q->execute($args);
        $counts=['success'=>0,'pending'=>0,'error'=>0];
        foreach($q->fetchAll(\PDO::FETCH_ASSOC) as $r){$key=$r['stage']==='success'?'success':(in_array($r['stage'],['failed','blocked'],true)?'error':'pending');$counts[$key]+=(int)$r['total'];}
        $html=YandexUpdateAdminStatus::render().'<h2>История обновлений по компьютерам</h2><p>Установилось: '.$counts['success'].' · Ожидают: '.$counts['pending'].' · Ошибки: '.$counts['error'].'</p>';
        $html.='<form method="get"><input type="hidden" name="tab" value="updates"><label>Обновление <select name="update_kind"><option value="">Все</option>';
        foreach(['celikom'=>'CELIKOM','yandex'=>'Яндекс Музыка'] as $k=>$label)$html.='<option value="'.$k.'"'.(($query['update_kind']??'')===$k?' selected':'').'>'.$label.'</option>';
        $html.='</select></label> <label>Целевая версия <input name="target" value="'.$e($query['target']??'').'"></label> <button>Показать</button></form>';
        $page=max(1,min(100000,(int)($query['page']??1)));$offset=($page-1)*50;
        $q=$this->pdo->prepare("SELECT d.*,u.email FROM $source d JOIN users u ON u.id=d.user_id WHERE $where ORDER BY (d.stage IN ('failed','blocked')) DESC,(d.stage<>'success') DESC,d.updated_at DESC LIMIT 51 OFFSET $offset");$q->execute($args);$rows=$q->fetchAll(\PDO::FETCH_ASSOC);$more=count($rows)>50;
        $html.='<div class="table-scroll"><table><thead><tr><th>Аккаунт / компьютер</th><th>Обновление</th><th>Результат</th><th>Попытки / ошибка</th><th>Время (Москва)</th></tr></thead><tbody>';
        foreach(array_slice($rows,0,50) as $r){
            $status=match($r['stage']){'success'=>(int)$r['failures']>0?'Установилось после повторной попытки':'Установилось','blocked'=>'Нужна помощь','failed'=>'Повторим автоматически','waiting'=>'Ожидает безопасной установки','installing'=>'Устанавливается','verifying'=>'Проверяем результат','downloading'=>'Загружается',default=>'Ожидает обновления'};
            if($r['stage']==='success'&&$r['reason']==='NEWER_VERSION_VERIFIED')$status='Установлена более новая версия';
            $time=static fn(?string $v):string=>$v===null?'—':\Celikom\Support\MoscowTime::display($v);
            $silent=strtotime($r['last_contact_at'].' UTC')<time()-1800?'Последний отчёт более 30 минут назад':'';
            $html.='<tr><td><a href="/admin?tab=support&amp;account='.(int)$r['user_id'].'">'.$e($r['email']).'</a><br><small>'.$e($r['installation_id']).'</small></td><td>'.($r['kind']==='celikom'?'CELIKOM':'Яндекс Музыка').'<br>'.$e($r['current_version']).' → '.$e($r['target_version']).'<br><small>'.$e($r['identity_hash']).'</small></td><td>'.$e($status).($silent!==''?'<br><small>'.$e($silent).'</small>':'').'</td><td>'.(int)$r['attempts'].' (ошибок: '.(int)$r['failures'].')<br>'.$e($r['reason']?:$r['last_failure']).'<br><small>'.$e($r['attempt_id']).'</small></td><td>Начало: '.$e($time($r['started_at'])).'<br>Этап: '.$e($time($r['updated_at'])).'<br>Повтор: '.$e($time($r['retry_at'])).'<br>Связь: '.$e($time($r['last_contact_at'])).'</td></tr>';
        }
        $html.='</tbody></table></div>';
        if(!$rows)$html.='<p>Отчётов пока нет. Они появятся после запуска версии с контролем обновлений.</p>';
        if($more)$html.='<a href="/admin?'.$e(http_build_query(['tab'=>'updates','page'=>$page+1,'update_kind'=>$query['update_kind']??'','target'=>$query['target']??''])).'">Следующая страница</a>';
        return $html;
    }
}
