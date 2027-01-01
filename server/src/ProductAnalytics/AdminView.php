<?php

declare(strict_types=1);
namespace Celikom\ProductAnalytics;

use Celikom\Http\Response;
use Celikom\Support\MoscowTime;

final class AdminView
{
    public function __construct(private readonly \PDO $pdo,private readonly array $config) {}
    private static function e(mixed $v): string {return htmlspecialchars(is_scalar($v)?(string)$v:'',ENT_QUOTES|ENT_SUBSTITUTE,'UTF-8');}
    private static function time(int $v): string {return MoscowTime::display(gmdate('Y-m-d H:i:s',$v));}
    private static function table(array $periods,bool $daily=false): string
    {
        $html='<div class="table-shell product-analytics-scroll" role="region" aria-label="'.($daily?'Статистика по дням':'Статистика за период').'" tabindex="0"><table><thead><tr><th>'.($daily?'Дата (МСК)':'Период (МСК)').'</th><th>Уникальные аккаунты</th><th>Windows</th><th>Android</th><th>Расширение</th><th>Не определено</th><th>Несколько платформ</th><th>Windows с сайта</th><th>Android с сайта</th><th>Windows файл релиза</th><th>Android файл релиза</th></tr></thead><tbody>';
        foreach($periods as $label=>$r){
            $html.='<tr><th scope="row">'.self::e($daily?Metrics::midnight((string)$label)->format('d.m.Y'):$label).'</th><td>'.(int)$r['accounts'].'</td>';
            foreach(ActivitySpool::PLATFORMS as $p)$html.='<td>'.(int)$r['platforms'][$p].'</td>';
            $html.='<td>'.(int)$r['multiple'].'</td>';
            foreach(Metrics::DOWNLOAD_KINDS as $k)$html.='<td>'.(int)$r['downloads'][$k].'</td>';
            $html.='</tr>';
        }
        return $html.'</tbody></table></div>';
    }
    public function render(array $query,array $admin): string
    {
        $html='<section class="panel product-analytics"><h3>Использование CELIKOM</h3>';
        if(!($this->config['product_analytics_enabled']??false))return $html.'<p class="muted">Сбор статистики выключен.</p></section>';
        $dir=ActivitySpool::directory($this->config);
        if($dir===null)return $html.'<p>Статистика пока недоступна.</p></section>';
        try{
            $path=$dir.'/snapshot.json';
            if(!is_file($path)||is_link($path)||filesize($path)>65536)return $html.'<p>Ожидается первая часовая сводка.</p></section>';
            $snapshot=json_decode((string)file_get_contents($path),true,16,JSON_THROW_ON_ERROR);
            if(($snapshot['schema']??null)!==1||!is_int($snapshot['generated_at']??null))throw new \RuntimeException('snapshot_invalid');
            $html.='<p class="muted">Обновлено: '.self::e(self::time($snapshot['generated_at'])).' МСК</p>';
            if(time()-$snapshot['generated_at']>7200)$html.='<p class="muted">Статистика не обновлялась более двух часов.</p>';
            $periods=[];foreach(['today'=>'Сегодня','week'=>'7 дней','days30'=>'30 дней','month'=>'Этот месяц'] as $key=>$label)$periods[$label]=$snapshot['periods'][$key];
            $html.=self::table($periods);
            $daily=$snapshot['daily']??[];
            if(is_array($daily)&&$daily){
                $earliest=Metrics::date((int)$snapshot['started_at']);
                $daily=array_filter($daily,static fn($row,$day)=>$day>=$earliest,ARRAY_FILTER_USE_BOTH);
                if($daily)$html.='<details><summary>По дням · последние 30 дней</summary>'.self::table($daily,true).'</details>';
            }
            $hour=$snapshot['last_hour'];$hourStart=self::time((int)$hour['hour']);$hourEnd=self::time((int)$hour['hour']+3600);
            $hourLabel=substr($hourStart,0,10)===substr(self::time($snapshot['generated_at']),0,10)?substr($hourStart,-5):$hourStart;
            $html.='<p class="product-analytics-hour"><strong>Аккаунты за час ('.self::e($hourLabel).'–'.self::e(substr($hourEnd,-5)).' МСК):</strong> '.(int)$hour['accounts'].'</p>';
            $html.='<details class="product-analytics-help"><summary>Как читать показатели</summary><p>Данные с '.self::e(substr(self::time((int)$snapshot['started_at']),0,10)).'. Общий итог без дублей. Файлы релиза включают обновления; частичные скачивания не учитываются.</p></details>';
            $today=Metrics::midnight(Metrics::date(time()));$min=$today->modify('-59 days')->format('Y-m-d');$max=$today->format('Y-m-d');
            $html.='<form method="get" action="/admin"><input type="hidden" name="tab" value="overview"><label>С <input type="date" name="activity_from" min="'.$min.'" max="'.$max.'" value="'.self::e($query['activity_from']??$min).'"></label> <label>По <input type="date" name="activity_to" min="'.$min.'" max="'.$max.'" value="'.self::e($query['activity_to']??$max).'"></label> <button type="submit">Рассчитать период</button></form>';
            $metrics=new Metrics($this->pdo);
            if(isset($query['activity_from'],$query['activity_to'])){
                $from=$query['activity_from'];$to=$query['activity_to'];
                if(is_string($from)&&is_string($to)&&$from>=$min&&$to<=$max&&$from<= $to){
                    try{$html.=self::table(['Выбранный период'=>$metrics->range($from,$to)]);}catch(\InvalidArgumentException){$html.='<p>Неверный диапазон.</p>';}
                }else $html.='<p>Выберите период в пределах 60 дней. Старые месяцы доступны в архивах.</p>';
            }
            $html.='<h4>Активность аккаунта</h4><form method="post" action="/admin/analytics/account"><input type="hidden" name="csrf" value="'.self::e($admin['csrf']).'"><label>Email или ID <input name="account" required maxlength="254"></label> <button>Найти</button></form>';
            $id=$query['activity_account']??'';
            if(is_string($id)&&preg_match('/^[1-9][0-9]{0,17}$/D',$id)){
                $q=$this->pdo->prepare('SELECT email FROM users WHERE id=?');$q->execute([$id]);$email=$q->fetchColumn();
                if($email===false)$html.='<p>Аккаунт не найден.</p>';
                else{
                    $html.='<p><strong>'.self::e($email).'</strong> · ID '.self::e($id).'</p><div class="table-shell product-analytics-scroll" role="region" aria-label="Активность аккаунта" tabindex="0"><table><tr><th>Платформа</th><th>Дней активности за 60 дней</th><th>Последний час контакта (МСК)</th></tr>';
                    $labels=['windows'=>'Windows','android'=>'Android','extension'=>'Расширение','unknown'=>'Не определено'];
                    $rows=$metrics->account((int)$id,$min,$max);
                    foreach($rows as $row)$html.='<tr><td>'.self::e($labels[$row['platform']]).'</td><td>'.(int)$row['active_days'].'</td><td>'.self::e(self::time((int)$row['last_hour'])).'</td></tr>';
                    if(!$rows)$html.='<tr><td colspan="3">Нет активности за период.</td></tr>';
                    $html.='</table></div><p><small>В архивах ищите по ID.</small></p>';
                }
            }
            if(($query['activity_missing']??null)==='1')$html.='<p>Аккаунт не найден.</p>';
            $months=(new ArchiveStore($this->pdo,$dir))->months();
            $html.='<h4>Ежемесячные архивы</h4>';
            if(!$months)$html.='<p>Первый архив появится после завершения месяца.</p>';
            foreach($months as $month)$html.='<p>'.self::e($month).' · <a href="/admin/analytics/archive?month='.$month.'&amp;kind=summary">Сводка CSV</a> · <a href="/admin/analytics/archive?month='.$month.'&amp;kind=accounts">Аккаунты CSV</a></p>';
        }catch(\Throwable){$html.='<p>Часть статистики временно недоступна. Основной обзор продолжает работать.</p>';}
        return $html.'</section>';
    }
    public function lookup(string $value): ?int
    {
        $value=trim($value);if(strlen($value)>254||$value==='')return null;
        if(preg_match('/^[1-9][0-9]{0,17}$/D',$value)){$q=$this->pdo->prepare('SELECT id FROM users WHERE id=?');}
        elseif(filter_var($value,FILTER_VALIDATE_EMAIL)){$q=$this->pdo->prepare('SELECT id FROM users WHERE email=?');$value=strtolower($value);}
        else return null;
        $q->execute([$value]);$id=$q->fetchColumn();return $id===false?null:(int)$id;
    }
    public function download(array $query): Response
    {
        $month=$query['month']??null;$kind=$query['kind']??null;
        if(!is_string($month)||!is_string($kind)||!ArchiveStore::validMonth($month)||!isset(ArchiveStore::FILES[$kind]))return Response::json(400,['error'=>'invalid_request']);
        $dir=ActivitySpool::directory($this->config);if($dir===null)return Response::json(404,['error'=>'not_found']);
        try{$file=(new ArchiveStore($this->pdo,$dir))->file($month,$kind);}catch(\Throwable){$file=null;}
        if($file===null)return Response::json(404,['error'=>'not_found']);
        return new Response(200,['Content-Type'=>'text/csv; charset=utf-8','Content-Disposition'=>'attachment; filename="CELIKOM-'.$month.'-'.$kind.'.csv"','Content-Length'=>(string)filesize($file),'Cache-Control'=>'private, no-store','X-Content-Type-Options'=>'nosniff','Content-Security-Policy'=>"default-src 'none'; sandbox",'Cross-Origin-Resource-Policy'=>'same-origin'],'',static function()use($file):void{readfile($file);});
    }
}
