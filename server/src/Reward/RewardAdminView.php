<?php

declare(strict_types=1);

namespace Celikom\Reward;

use PDO;

final class RewardAdminView
{
    public function __construct(private readonly PDO $pdo) {}
    private static function e(mixed $value):string {return htmlspecialchars((string)$value,ENT_QUOTES|ENT_SUBSTITUTE,'UTF-8');}

    public function render(string $csrf,int $page,bool $edit=false,int $account=0,int $songPage=1,array $display=[]):string
    {
        $openSongs=!empty($display['songs_open']);$friendEdit=!empty($display['friend_edit']);
        $openFriends=!empty($display['friends_open']);$friendPage=(int)($display['friend_page']??1);
        $policy=(new RewardPolicyService($this->pdo))->read();$csrf=self::e($csrf);
        $editing=$edit || !$policy['enabled'];
        $html='<section class="panel"><h1>Награды за вклад</h1><p>Одобрите песню — автор автоматически получит бонус. '
            .'Проценты сверх месячного предела сохраняются для следующих месяцев.</p><h2>Настройки</h2>'
            .'<details class="reward-settings"'.($editing?' open':'').'><summary>За песни</summary>';
        if($editing) $html.='<form class="reward-policy-form" method="post" action="/admin/rewards/policy"><input type="hidden" name="csrf" value="'.$csrf.'">'
            .'<input type="hidden" name="version" value="'.$policy['version'].'">';
        foreach(['upload_discount_percent'=>['Бонус за одну одобренную песню, %',20],
            'max_discount_percent'=>['Максимальная скидка за месяц, %',20],
            'validity_days'=>['Срок действия скидки после оплаты, дней',3660]] as $key=>[$label,$max]) {
            if($editing) $html.='<label class="form-field">'.self::e($label).'<input type="number" name="'.$key.'" min="1" max="'.$max.'" step="1" required value="'.$policy[$key].'"></label>';
            else $html.='<p>'.self::e($label).': <strong>'.$policy[$key].'</strong></p>';
        }
        if($editing) $html.='<button class="btn" type="submit">Сохранить</button></form>';
        else $html.='<a class="btn" href="/admin?tab=rewards&amp;edit=1">Изменить</a>';
        $friendPolicy=(new \Celikom\Referral\ReferralBonusPolicyService($this->pdo))->read();
        $html.='</details><details class="reward-settings"'.($friendEdit?' open':'').'><summary>За друзей</summary>';
        if($friendEdit)$html.='<form class="reward-policy-form" method="post" action="/admin/rewards/referral-policy"><input type="hidden" name="csrf" value="'.$csrf.'"><input type="hidden" name="version" value="'.$friendPolicy['version'].'">';
        foreach(['percent_per_friend'=>'Бонус за первую реальную оплату одного друга, %','monthly_cap_percent'=>'Месячный предел новых начислений за друзей, %'] as $key=>$label){
            $html.=$friendEdit?'<label class="form-field">'.self::e($label).'<input type="number" name="'.$key.'" min="1" max="20" step="1" required value="'.$friendPolicy[$key].'"></label>':'<p>'.self::e($label).': <strong>'.$friendPolicy[$key].'%</strong></p>';
        }
        $html.=$friendEdit?'<button class="btn" type="submit">Сохранить</button></form>':'<a class="btn" href="/admin?tab=rewards&amp;referral_edit=1">Изменить</a>';
        $html.='<p><small>Настройки действуют только для новых подтверждённых первых оплат. Уже заработанные проценты сохраняются. Регистрация и пробный период не дают бонус.</small></p></details><p>Общий предел за месяц: <strong>40%</strong> — до 20% за песни и до 20% за друзей.</p>';
        $html.='<p><small>Предел считается за календарный месяц по московскому времени. Перенесённые бонусы ждут своей очереди и не сгорают до оплаты. '
            .'Сохранённые настройки за песни действуют для новых одобрений.</small></p></section>';
        $sources='(SELECT user_id FROM reward_ledger UNION SELECT referrer_user_id AS user_id FROM referrals)';
        $count=(int)$this->pdo->query('SELECT COUNT(*) FROM '.$sources.' accounts')->fetchColumn();
        $pages=max(1,(int)ceil($count/25));$page=min(max(1,$page),$pages);$offset=($page-1)*25;
        $accounts=$this->pdo->query("SELECT a.user_id,u.email,COALESCE(s.songs,0) AS songs,COALESCE(s.earned,0) AS earned,
            COALESCE(f.friends,0) AS friends,GREATEST(COALESCE(s.latest,'1970-01-01'),COALESCE(f.latest,'1970-01-01')) AS latest
            FROM $sources a JOIN users u ON u.id=a.user_id
            LEFT JOIN (SELECT user_id,COUNT(*) AS songs,SUM(CASE WHEN status IN ('approved','used') THEN discount_percent ELSE 0 END) AS earned,
                MAX(created_at) AS latest FROM reward_ledger GROUP BY user_id) s ON s.user_id=a.user_id
            LEFT JOIN (SELECT referrer_user_id,COUNT(*) AS friends,MAX(created_at) AS latest FROM referrals GROUP BY referrer_user_id) f ON f.referrer_user_id=a.user_id
            ORDER BY latest DESC,a.user_id DESC LIMIT 25 OFFSET $offset")->fetchAll(PDO::FETCH_ASSOC);
        $html.='<section class="panel"><h2>Начисления</h2><p>Аккаунтов: '.$count.' · Страница '.$page.' из '.$pages.'</p>';
        if(!$accounts) $html.='<p>После одобрения новой пользовательской версии здесь появится её бонус.</p>';
        foreach($accounts as $user) {
            $id=(int)$user['user_id'];$base='/admin?tab=rewards&amp;page='.$page.'&amp;account='.$id;
            $html.='<article class="panel reward-account"><h2>Аккаунт #'.$id.' · '.self::e($user['email']).'</h2>'
                .'<p>Учтено песен: '.(int)$user['songs'].' · За песни начислено: <strong>'.(int)$user['earned'].'%</strong></p><p>Приглашено друзей: '.(int)$user['friends'].'</p>';
            $html.='<details class="reward-disclosure" data-reward-account="'.$id.'" data-reward-url="'.$base.'"'
                .($account===$id?' open data-reward-loaded="1"':'').'><summary class="btn">'.($account===$id?'Свернуть':'Песни и бонусы').'</summary><div data-reward-content>';
            if($account!==$id) $html.='<p>Загружаем песни и бонусы…</p><noscript><a href="'.$base.'">Открыть историю</a></noscript>';
            else {
                $songPages=max(1,(int)ceil((int)$user['songs']/25));$selectedPage=min(max(1,$songPage),$songPages);$songOffset=($selectedPage-1)*25;
                $q=$this->pdo->prepare("SELECT l.*,t.service_track_id,t.title,t.artist,(l.expires_at<=UTC_TIMESTAMP(6)) AS is_expired FROM reward_ledger l
                    JOIN track_replacements r ON r.id=l.replacement_id JOIN tracks t ON t.id=r.track_id
                    WHERE l.user_id=? ORDER BY l.id DESC LIMIT 25 OFFSET $songOffset");$q->execute([$id]);$rows=$q->fetchAll(PDO::FETCH_ASSOC);
                $html.='<details data-reward-songs'.($openSongs||$songPage>1?' open':'').'><summary>За песни</summary>';
                if(!$rows)$html.='<p>Пока нет начислений за песни.</p>';
                foreach($rows as $row) $html.=$this->song($row);
                $html.='<nav class="pagination" aria-label="Песни аккаунта"><span>Песни · Страница '.$selectedPage.' из '.$songPages.'</span> ';
                if($selectedPage>1) $html.='<a data-reward-page href="'.$base.'&amp;song_page='.($selectedPage-1).'">Назад</a> ';
                if($selectedPage<$songPages) $html.='<a data-reward-page href="'.$base.'&amp;song_page='.($selectedPage+1).'">Далее</a>';
                $html.='</nav></details>';
                $friends=(new \Celikom\Referral\ReferralBonusService($this->pdo))->summary($id);
                $html.='<details data-reward-friends'.($openFriends||$friendPage>1?' open':'').'><summary>За друзей</summary><p>Приглашено: '.(int)$user['friends'].'. Подтверждена первая оплата: '.$friends['qualified_count'].'.</p>'
                    .'<p>Начислено: <strong>'.$friends['earned_discount_percent'].'%</strong></p><p>На этот месяц: '.$friends['available_discount_percent'].'%</p>'
                    .'<p>На следующие месяцы: '.$friends['carried_discount_percent'].'%</p>';
                $friendPages=max(1,(int)ceil(count($friends['schedule'])/25));$friendPage=min(max(1,$friendPage),$friendPages);
                foreach(array_slice($friends['schedule'],($friendPage-1)*25,25) as $part)$html.='<p>'.self::e($part['month']).': '.(int)$part['percent'].'%</p>';
                $html.='<nav class="pagination" aria-label="Бонусы за друзей"><span>Страница '.$friendPage.' из '.$friendPages.'</span> ';
                if($friendPage>1)$html.='<a data-reward-page href="'.$base.'&amp;friend_page='.($friendPage-1).'">Назад</a> ';
                if($friendPage<$friendPages)$html.='<a data-reward-page href="'.$base.'&amp;friend_page='.($friendPage+1).'">Далее</a>';
                $html.='</nav></details>';
            }
            $html.='</div></details></article>';
        }
        $html.='<nav class="pagination" aria-label="Страницы аккаунтов">';
        if($page>1) $html.='<a href="/admin?tab=rewards&amp;page='.($page-1).'">Назад</a> ';
        if($page<$pages) $html.='<a href="/admin?tab=rewards&amp;page='.($page+1).'">Далее</a>';
        return $html.'</nav></section>';
    }

    private function song(array $row):string
    {
        $label=match($row['status']) {'approved'=>(bool)$row['is_expired']?'Срок бонуса истёк':'Бонус начислен','pending'=>'Ранее учтённый вклад без начисления',
            'rejected'=>$row['granted_at']!==null?'Начисление отменено':'Без награды','used'=>'Использован','expired'=>'Срок бонуса истёк',default=>'Неизвестное состояние'};
        $html='<article class="reward-card"><h3>#'.(int)$row['id'].' · '.self::e($label).'</h3><p>'.self::e($row['artist'].' — '.$row['title'])
            .' · Track ID '.self::e($row['service_track_id']).'</p>';
        if($row['grant_mode']==='automatic') {
            $q=$this->pdo->prepare('SELECT available_from,discount_percent,validity_days FROM reward_allocations WHERE reward_id=? ORDER BY part_index');$q->execute([$row['id']]);
            $html.='<p>Начислено автоматически: <strong>'.(int)$row['discount_percent'].'%</strong></p>';
            foreach($q->fetchAll(PDO::FETCH_ASSOC) as $part) $html.='<p>'.self::e(substr($part['available_from'],0,7)).': '.(int)$part['discount_percent'].'% · '
                .(int)$part['validity_days'].' дней после оплаты</p>';
        } elseif($row['granted_at']!==null) $html.='<p>Ранее начисленный бонус: '.(int)$row['discount_percent'].'% · до '.self::e(\Celikom\Support\MoscowTime::display($row['expires_at'])).' (Москва)</p>';
        return $html.'</article>';
    }
}
