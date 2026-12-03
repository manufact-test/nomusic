<?php
declare(strict_types=1);
namespace Celikom\Update;

final class UpdateDeliveryAdminView
{
    public function __construct(private readonly \PDO $pdo) {}
    public function render(array $query): string
    {
        $e=static fn(mixed $v):string=>htmlspecialchars((string)$v,ENT_QUOTES|ENT_SUBSTITUTE,'UTF-8');
        $where='1=1';$args=[];
        if(in_array($query['update_kind']??'', ['celikom','yandex'],true)){$where.=' AND d.kind=?';$args[]=$query['update_kind'];}
        if(is_string($query['target']??null)&&$query['target']!==''&&strlen($query['target'])<=64){$where.=' AND d.target_version=?';$args[]=$query['target'];}
        $q=$this->pdo->prepare("SELECT d.stage,COUNT(*) AS total FROM update_deliveries d WHERE $where GROUP BY d.stage");$q->execute($args);
        $counts=['success'=>0,'pending'=>0,'error'=>0];
        foreach($q->fetchAll(\PDO::FETCH_ASSOC) as $r){$key=$r['stage']==='success'?'success':(in_array($r['stage'],['failed','blocked'],true)?'error':'pending');$counts[$key]+=(int)$r['total'];}
        $html='<h2>Обновления по компьютерам</h2><p>Установилось: '.$counts['success'].' · Ожидают: '.$counts['pending'].' · Ошибки: '.$counts['error'].'</p>';
        $html.='<form method="get"><input type="hidden" name="tab" value="updates"><label>Обновление <select name="update_kind"><option value="">Все</option>';
        foreach(['celikom'=>'CELIKOM','yandex'=>'Яндекс Музыка'] as $k=>$label)$html.='<option value="'.$k.'"'.(($query['update_kind']??'')===$k?' selected':'').'>'.$label.'</option>';
        $html.='</select></label> <label>Целевая версия <input name="target" value="'.$e($query['target']??'').'"></label> <button>Показать</button></form>';
        if(($query['target']??'')===''){// An empty filter must not filter out every target.
            if(str_contains($where,' AND d.target_version=?')){$where=str_replace(' AND d.target_version=?','',$where);array_pop($args);}
        }
        $page=max(1,min(100000,(int)($query['page']??1)));$offset=($page-1)*50;
        $q=$this->pdo->prepare("SELECT d.*,u.email FROM update_deliveries d JOIN users u ON u.id=d.user_id WHERE $where ORDER BY (d.stage IN ('failed','blocked')) DESC,(d.stage<>'success') DESC,d.updated_at DESC LIMIT 51 OFFSET $offset");$q->execute($args);$rows=$q->fetchAll(\PDO::FETCH_ASSOC);$more=count($rows)>50;
        $html.='<div class="table-scroll"><table><thead><tr><th>Аккаунт / компьютер</th><th>Обновление</th><th>Результат</th><th>Попытки / ошибка</th><th>Время (Москва)</th></tr></thead><tbody>';
        foreach(array_slice($rows,0,50) as $r){
            $status=match($r['stage']){'success'=>(int)$r['failures']>0?'Установилось после повторной попытки':'Установилось','blocked'=>'Нужна помощь','failed'=>'Повторим автоматически','waiting'=>'Ожидает безопасной установки','installing'=>'Устанавливается','verifying'=>'Проверяем результат','downloading'=>'Загружается',default=>'Ожидает обновления'};
            $time=static fn(?string $v):string=>$v===null?'—':\Celikom\Support\MoscowTime::display($v);
            $silent=strtotime($r['last_contact_at'].' UTC')<time()-1800?' · Нет связи больше 30 минут':'';
            $html.='<tr><td><a href="/admin?tab=support&amp;account='.(int)$r['user_id'].'">'.$e($r['email']).'</a><br><small>'.$e($r['installation_id']).'</small></td><td>'.($r['kind']==='celikom'?'CELIKOM':'Яндекс Музыка').'<br>'.$e($r['current_version']).' → '.$e($r['target_version']).'<br><small>'.$e($r['identity_hash']).'</small></td><td>'.$e($status.$silent).'</td><td>'.(int)$r['attempts'].' (ошибок: '.(int)$r['failures'].')<br>'.$e($r['reason']?:$r['last_failure']).'<br><small>'.$e($r['attempt_id']).'</small></td><td>Начало: '.$e($time($r['started_at'])).'<br>Этап: '.$e($time($r['updated_at'])).'<br>Повтор: '.$e($time($r['retry_at'])).'<br>Связь: '.$e($time($r['last_contact_at'])).'</td></tr>';
        }
        $html.='</tbody></table></div>';
        if(!$rows)$html.='<p>Отчётов пока нет. Они появятся после запуска версии с контролем обновлений.</p>';
        if($more)$html.='<a href="/admin?'.$e(http_build_query(['tab'=>'updates','page'=>$page+1,'update_kind'=>$query['update_kind']??'','target'=>$query['target']??''])).'">Следующая страница</a>';
        return $html;
    }
}
