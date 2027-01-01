<?php

declare(strict_types=1);

namespace Celikom\Admin;

use Celikom\Http\ByteRange;
use Celikom\Http\Response;
use Celikom\Auth\UserMetrics;
use Celikom\Storage\StorageAdapter;

/** Minimal server-rendered, default-off Stage 8 operator console. */
final class AdminPanel
{
    public function __construct(private readonly \PDO $pdo, private readonly StorageAdapter $storage,
        private readonly bool $billingViewsEnabled = false,
        private readonly bool $rewardEligibilityEnabled = false, private readonly array $config = []) {}

    public function handle(string $method, string $path, array $query, array $headers, string $body): Response
    {
        if($method==='GET' && in_array($path,['/admin/promos','/admin/promos/new','/admin/promos/activations'],true)) {
            $query=['tab'=>'promos','page'=>$query['page']??'1','create'=>$path==='/admin/promos/new'?'1':'0','activations'=>$path==='/admin/promos/activations'?'1':'0'];
            $path='/admin';
        }
        $auth = new AdminAuth($this->pdo);
        if ($path === '/admin/login') {
            if ($method === 'GET') {
                $nonce = bin2hex(random_bytes(32));
                return $this->page($this->loginPage($nonce),
                    ['Set-Cookie' => AdminAuth::cookie(AdminAuth::LOGIN_COOKIE, $nonce, 600)]);
            }
            if ($method === 'POST') {
                $form = $this->form($headers, $body);
                $nonce = AdminAuth::readCookie($headers, AdminAuth::LOGIN_COOKIE);
                if (!preg_match('/^[a-f0-9]{64}$/D', $nonce)
                    || !is_string($form['csrf'] ?? null)
                    || !hash_equals($nonce, $form['csrf'])) {
                    return $this->page('<h1>Сессия входа истекла</h1><p><a href="/admin/login">Повторить вход</a></p>', status: 403);
                }
                $result = $auth->login(is_string($form['login'] ?? null) ? $form['login'] : '',
                    is_string($form['password'] ?? null) ? $form['password'] : '',
                    (string)($_SERVER['REMOTE_ADDR'] ?? 'unknown'));
                if ($result === null) return $this->page('<h1>Вход не выполнен</h1><p><a href="/admin/login">Попробовать снова</a></p>', status: 401);
                return new Response(303, ['Location'=>'/admin',
                    'Set-Cookie'=>AdminAuth::cookie(AdminAuth::COOKIE, $result['token'], 21600),
                    'Cache-Control'=>'no-store']);
            }
            return Response::json(405, ['error'=>'method_not_allowed']);
        }
        $admin = $auth->authenticate($headers);
        if ($admin === null) {
            if (str_starts_with($path, '/admin/audio/')) return Response::json(403, ['error'=>'forbidden']);
            return new Response(303, ['Location'=>'/admin/login', 'Cache-Control'=>'no-store']);
        }
        if (in_array($path,['/admin/analytics/archive','/admin/analytics/account'],true)) {
            if(!in_array($admin['role'],['owner','moderator'],true))return Response::json(403,['error'=>'forbidden']);
            $analytics=new \Celikom\ProductAnalytics\AdminView($this->pdo,$this->config);
            if($path==='/admin/analytics/archive'){
                if($method!=='GET')return Response::json(405,['error'=>'method_not_allowed']);
                return $analytics->download($query);
            }
            if(!($this->config['product_analytics_enabled']??false))return Response::json(404,['error'=>'not_found']);
            if($method!=='POST')return Response::json(405,['error'=>'method_not_allowed']);
            $form=$this->form($headers,$body);
            if(!AdminAuth::validCsrf($admin,$form['csrf']??null))return Response::json(403,['error'=>'csrf_failed']);
            $id=$analytics->lookup(is_string($form['account']??null)?$form['account']:'');
            return new Response(303,['Location'=>'/admin?tab=overview&'.($id===null?'activity_missing=1':'activity_account='.$id),'Cache-Control'=>'no-store']);
        }
        // Owner/moderator-only export of a bounded song diagnostic JSON; no public file URL.
        if($path==='/admin/support/diagnostics'){
            if(!in_array($admin['role'],['owner','moderator'],true))return Response::json(403,['error'=>'forbidden']);
            if($method!=='GET')return Response::json(405,['error'=>'method_not_allowed']);
            $ticket=$this->positiveInt($query['ticket']??null);
            if(!$ticket)return Response::json(400,['error'=>'invalid_request']);
            try{$thread=(new \Celikom\Support\SupportService($this->pdo,$this->config))->thread($ticket);}
            catch(\DomainException){return Response::json(404,['error'=>'not_found']);}
            if(!is_array($thread['report'])||($thread['kind']!=='song'&&
              !($thread['kind']==='general'&&(($thread['report']['platform']??null)==='windows'||isset($thread['report']['client'])||isset($thread['report']['diagnostics'])))))
                 return Response::json(404,['error'=>'not_found']);
            $payload=json_encode(['schema'=>'celikom-support-diagnostic-v1','ticket'=>$ticket,'kind'=>$thread['kind'],
              'report'=>$thread['report']],JSON_PRETTY_PRINT|JSON_UNESCAPED_UNICODE|JSON_THROW_ON_ERROR);
            return new Response(200,['Content-Type'=>'application/json; charset=utf-8',
             'Content-Disposition'=>'attachment; filename="CELIKOM-support-'.$ticket.'-diagnostics.json"',
             'Content-Security-Policy'=>"default-src 'none'; sandbox",'Cross-Origin-Resource-Policy'=>'same-origin',
             'X-Content-Type-Options'=>'nosniff','Cache-Control'=>'no-store'], $payload);
        }
        if(in_array($path,['/admin/support/reply','/admin/support/resolve-song'],true)){
            if(!in_array($admin['role'],['owner','moderator'],true))return Response::json(403,['error'=>'forbidden']);
            if($method!=='POST')return Response::json(405,['error'=>'method_not_allowed']);
            $form=$this->form($headers,$body,32768);
            if(!AdminAuth::validCsrf($admin,$form['csrf']??null))return Response::json(403,['error'=>'csrf_failed']);
            try{
                $id=$this->positiveInt($form['ticket']??null);if(!$id)throw new \InvalidArgumentException();
                $service=new \Celikom\Support\SupportService($this->pdo,$this->config);
                if($path==='/admin/support/resolve-song')$service->resolveSong((int)$admin['id'],$id);
                else $service->reply((int)$admin['id'],$id,is_string($form['message']??null)?$form['message']:'',is_string($form['request_key']??null)?$form['request_key']:'');
                return new Response(303,['Location'=>'/admin?tab=support&ticket='.$id,'Cache-Control'=>'no-store']);
            }catch(\InvalidArgumentException|\DomainException){return Response::json(400,['error'=>'invalid_request']);}
        }
        if ($path === '/admin/logout' && $method === 'POST') {
            $form = $this->form($headers, $body);
            if (!AdminAuth::validCsrf($admin, $form['csrf'] ?? null)) return Response::json(403, ['error'=>'csrf_failed']);
            $auth->logout($headers);
            return new Response(303, ['Location'=>'/admin/login',
                'Set-Cookie'=>AdminAuth::cookie(AdminAuth::COOKIE, '', 0),
                'Cache-Control'=>'no-store']);
        }
        if (in_array($path,['/admin/promos/create','/admin/promos/revoke','/admin/promos/revoke-activation'],true)) {
            if($admin['role']!=='owner')return Response::json(403,['error'=>'forbidden']);
            if($method!=='POST')return Response::json(405,['error'=>'method_not_allowed']);
            $form=$this->form($headers,$body,32768);
            if(!AdminAuth::validCsrf($admin,$form['csrf']??null))return Response::json(403,['error'=>'csrf_failed']);
            try {
                $service=new \Celikom\Promo\PromoService($this->pdo);
                if($path==='/admin/promos/create'){
                    if(($form['forever']??'')==='1' && ($form['confirm_forever']??'')!=='1')
                        return $this->page(\Celikom\Promo\PromoAdminView::confirmation($form));
                    $service->create((int)$admin['id'],$form);
                }else{
                    $id=$this->positiveInt($form['id']??null);if(!$id)throw new \InvalidArgumentException();
                    if($path==='/admin/promos/revoke-activation')$service->revokeRedemption((int)$admin['id'],$id);
                    else $service->revoke((int)$admin['id'],$id,false);
                }
                return new Response(303,['Location'=>$path==='/admin/promos/revoke-activation'?'/admin/promos/activations':'/admin/promos','Cache-Control'=>'no-store']);
            }catch(\InvalidArgumentException){return $this->page('<h1>Проверьте параметры промокода</h1><p>Укажите код, процент, срок (или «Навсегда» при 100%), лимит и период активации.</p><a href="/admin/promos/new">Вернуться</a>',status:400);}
            catch(\DomainException){return Response::json(409,['error'=>'promo_conflict']);}
        }
        if (in_array($path, ['/admin/incidents/start','/admin/incidents/resolve'], true)) {
            if ($admin['role'] !== 'owner') return Response::json(403,['error'=>'forbidden']);
            if ($method !== 'POST') return Response::json(405,['error'=>'method_not_allowed']);
            $form = $this->form($headers,$body);
            if (!AdminAuth::validCsrf($admin,$form['csrf']??null)) return Response::json(403,['error'=>'csrf_failed']);
            try {
                $service = new \Celikom\Incident\IncidentService($this->pdo);
                if ($path === '/admin/incidents/start') {
                    if (!is_string($form['reason']??null) || !is_string($form['request_key']??null)) throw new \InvalidArgumentException();
                    $service->start($admin['id'],$form['reason'],$form['request_key']);
                } else {
                    $id = $this->positiveInt($form['id']??null); if (!$id) throw new \InvalidArgumentException();
                    $service->resolve($admin['id'],$id);
                }
                return new Response(303,['Location'=>'/admin?tab=incidents','Cache-Control'=>'no-store']);
            } catch (\InvalidArgumentException) { return Response::json(400,['error'=>'invalid_incident']); }
            catch (\DomainException) { return Response::json(409,['error'=>'incident_conflict']); }
        }
        if ($path === '/admin/audio-gain') {
            if(!in_array($admin['role'],['owner','moderator'],true))return Response::json(403,['error'=>'forbidden']);
            if($method!=='POST')return Response::json(405,['error'=>'method_not_allowed']);
            $form=$this->form($headers,$body);
            if(!AdminAuth::validCsrf($admin,$form['csrf']??null))return Response::json(403,['error'=>'csrf_failed']);
            try{
                $id=$this->positiveInt($form['replacement']??null)?:0;
                (new AudioGainService($this->pdo))->save($admin,$id,$form['gain_db']??null,$form['gain_before']??null);
                if(($headers['accept']??'')==='application/json')return Response::json(200,['saved'=>true,'gain_db'=>AudioGainService::value($form['gain_db'])]);
                return new Response(303,['Location'=>'/admin?tab=uploads&gain_saved='.$id.'#audio-version-'.$id,'Cache-Control'=>'no-store']);
            }catch(\InvalidArgumentException){return $this->page('<h1>Проверьте громкость</h1><p>Допустимый диапазон — от −12 до +12 дБ.</p><a href="/admin?tab=uploads">Вернуться</a>',status:400);}
            catch(\DomainException){return $this->page('<h1>Настройка не сохранена</h1><p>Обновите страницу и повторите настройку: версия могла измениться в другом окне.</p><a href="/admin?tab=uploads">Вернуться</a>',status:409);}
        }
        if ($path === '/admin/metadata' && $method === 'POST') {
            if ($admin['role'] !== 'owner') return Response::json(403,['error'=>'forbidden']);
            $form = $this->form($headers,$body);
            if (!AdminAuth::validCsrf($admin,$form['csrf'] ?? null)) {
                return Response::json(403,['error'=>'csrf_failed']);
            }
            $track = $this->positiveInt($form['track'] ?? null);
            if (!$track || !is_string($form['expected_track_id'] ?? null)
                || !is_string($form['artist'] ?? null) || !is_string($form['title'] ?? null)) {
                return Response::json(400,['error'=>'invalid_metadata']);
            }
            try {
                (new MetadataService($this->pdo))->update($admin['id'],$track,
                    $form['expected_track_id'],$form['artist'],$form['title']);
                return new Response(303,['Location'=>'/admin?tab=uploads','Cache-Control'=>'no-store']);
            } catch (\InvalidArgumentException) {
                return Response::json(400,['error'=>'invalid_metadata']);
            } catch (\DomainException) {
                return Response::json(409,['error'=>'metadata_conflict']);
            }
        }
        if ($path==='/admin/rewards/action') return Response::json(404,['error'=>'not_found']);
        if ($path==='/admin/rewards/referral-policy') {
            if (!$this->rewardEligibilityEnabled) return Response::json(404,['error'=>'not_found']);
            if ($admin['role']!=='owner') return Response::json(403,['error'=>'forbidden']);
            if ($method!=='POST') return Response::json(405,['error'=>'method_not_allowed']);
            $form=$this->form($headers,$body);
            if (!AdminAuth::validCsrf($admin,$form['csrf']??null)) return Response::json(403,['error'=>'csrf_failed']);
            $version=$this->positiveInt($form['version']??null);
            $percent=$this->positiveInt($form['percent_per_friend']??null);$cap=$this->positiveInt($form['monthly_cap_percent']??null);
            if (!$version||!$percent||!$cap) return Response::json(400,['error'=>'invalid_referral_bonus_policy']);
            try {
                (new \Celikom\Referral\ReferralBonusPolicyService($this->pdo))->configure($admin['id'],$version,$percent,$cap);
                return new Response(303,['Location'=>'/admin?tab=rewards','Cache-Control'=>'no-store']);
            } catch (\InvalidArgumentException) { return Response::json(400,['error'=>'invalid_referral_bonus_policy']); }
              catch (\DomainException) { return Response::json(409,['error'=>'stale_referral_bonus_policy']); }
        }
        if ($path==='/admin/rewards/policy') {
            if (!$this->rewardEligibilityEnabled) return Response::json(404,['error'=>'not_found']);
            if ($admin['role']!=='owner') return Response::json(403,['error'=>'forbidden']);
            if ($method!=='POST') return Response::json(405,['error'=>'method_not_allowed']);
            $form=$this->form($headers,$body);
            if (!AdminAuth::validCsrf($admin,$form['csrf']??null)) return Response::json(403,['error'=>'csrf_failed']);
            $version=$this->positiveInt($form['version']??null);
            if (!$version) return Response::json(400,['error'=>'invalid_reward_policy']);
            try {
                $values=['enabled'=>1,'max_reward_per_month'=>10000];
                foreach(['upload_discount_percent','max_discount_percent','validity_days'] as $key) {
                    $value=$this->nonnegativeInt($form[$key]??null);
                    if ($value===null) throw new \InvalidArgumentException('invalid_reward_policy');
                    $values[$key]=$value;
                }
                if($values['upload_discount_percent']>20||$values['max_discount_percent']>20) throw new \InvalidArgumentException('invalid_reward_policy');
                (new \Celikom\Reward\RewardPolicyService($this->pdo))->configure($admin['id'],$version,$values);
                return new Response(303,['Location'=>'/admin?tab=rewards','Cache-Control'=>'no-store']);
            } catch (\InvalidArgumentException) {
                return $this->page('<section class="panel"><h1>Проверьте настройки</h1><p>Укажите процент за песню, месячный предел не ниже этого процента и срок от 1 дня.</p><a href="/admin?tab=rewards">Вернуться</a></section>',status:400);
            } catch (\DomainException) {
                return $this->page('<section class="panel"><h1>Настройки уже изменились</h1><p>Обновите страницу и сохраните ещё раз.</p><a href="/admin?tab=rewards">Вернуться</a></section>',status:409);
            }
        }
        if (in_array($path, ['/admin/bulk/preview','/admin/bulk/execute'], true)) {
            if (!in_array($admin['role'],['owner','moderator'],true)) return Response::json(403,['error'=>'forbidden']);
            if ($method !== 'POST') return Response::json(405,['error'=>'method_not_allowed']);
            $form = $this->form($headers,$body,16384);
            if (!AdminAuth::validCsrf($admin,$form['csrf']??null)) return Response::json(403,['error'=>'csrf_failed']);
            try {
                $selected = BulkModerationService::selected($form['selected']??null);
                $action = $form['bulk_action']??null;
                if (!is_string($action)) throw new \InvalidArgumentException('bulk_action_invalid');
                if ($action === 'delete' && $admin['role'] !== 'owner') return Response::json(403,['error'=>'forbidden']);
                $bulk = new BulkModerationService($this->pdo,$this->storage,
                    $this->rewardEligibilityEnabled ? new \Celikom\Reward\RewardService($this->pdo) : null);
                if ($path === '/admin/bulk/preview') {
                    $rows = $bulk->preview($selected,$action,(string)$admin['role']);
                    return $this->page(BulkModerationView::confirmation($admin['csrf'],$selected,$rows,$action));
                }
                if (($form['confirm_batch']??null) !== '1')
                    throw new \InvalidArgumentException('bulk_confirmation_required');
                if ($action === 'delete' && ($form['confirm_count']??null) !== (string)count($selected))
                    throw new \InvalidArgumentException('bulk_delete_confirmation_required');
                if ($action === 'delete') {
                    $note=$form['review_note']??'';
                    if (!is_string($note) || !mb_check_encoding($note,'UTF-8')
                        || mb_strlen($note,'UTF-8')>180 || preg_match('/[\x00-\x1F\x7F]/u',$note))
                        throw new \InvalidArgumentException('bulk_delete_note_invalid');
                    $decision=['delete','Удаление после проверки'.(trim($note)!==''?' · '.trim($note):'')];
                } else {
                    $decision=self::replacementDecision([
                        'decision'=>$action==='approve'?'approval':'rejection',
                        'reject_category'=>$form['reject_category']??null,
                        'review_note'=>$form['review_note']??''
                    ],$action);
                    if ($decision===null) throw new \InvalidArgumentException('bulk_decision_invalid');
                }
                [$realAction,$reason]=$decision;
                $result=$bulk->execute((int)$admin['id'],(string)$admin['role'],$selected,
                    $realAction,$reason,($form['rights_confirmed']??null)==='1',true);
                return $this->page(BulkModerationView::result($result),
                    status:$result['conflicts']?(count($result['success'])?207:409):200);
            } catch (\InvalidArgumentException) {
                return Response::json(400,['error'=>'invalid_bulk_request']);
            } catch (\DomainException) {
                return $this->page('<section class="panel"><h1>Массовая операция не выполнена</h1>'
                    . '<p>Записи изменились или обязательное подтверждение отсутствует. Обновите очередь.</p>'
                    . '<a class="btn" href="/admin?tab=uploads&amp;status=pending&amp;per_page=50">Вернуться</a>'
                    . '</section>',status:409);
            }
        }
        if ($path === '/admin/action' && $method === 'POST') {
            if (!in_array($admin['role'], ['owner','moderator'], true)) return Response::json(403, ['error'=>'forbidden']);
            $form = $this->form($headers, $body);
            if (!AdminAuth::validCsrf($admin, $form['csrf'] ?? null)) return Response::json(403, ['error'=>'csrf_failed']);
            $id = $this->positiveInt($form['id'] ?? null);
            $action = $form['action'] ?? null;
            $kind = $form['kind'] ?? null;
            $reason = $form['reason'] ?? null;
            if (!$id || !is_string($action) || !is_string($kind)) {
                return Response::json(400, ['error'=>'invalid_action']);
            }
            // The new two-step disclosure forms are only selectors. The final POST
            // carries an explicit decision type and is validated server-side.
            if ($kind === 'replacement' && array_key_exists('decision', $form)) {
                $choice = self::replacementDecision($form, $action);
                if ($choice === null) {
                    return $this->page('<section class="panel">'
                        . '<h1>Проверьте решение</h1>'
                        . '<p>Укажите причину отказа. Для варианта «Другая причина»'
                        . ' обязательно напишите свой текст. Комментарий не должен превышать 180 символов.</p>'
                        . '<a class="btn" href="/admin?tab=uploads">Вернуться к модерации</a>'
                        . '</section>', status: 400);
                }
                [$action, $reason] = $choice;
            }
            if (!is_string($reason)) return Response::json(400, ['error'=>'invalid_action']);
            try {
                $moderation = new ModerationService($this->pdo, $this->storage,
                    $this->rewardEligibilityEnabled ? new \Celikom\Reward\RewardService($this->pdo) : null);
                if ($kind === 'replacement') {
                    if ($action === 'reactivate' && $admin['role'] !== 'owner') {
                        return Response::json(403, ['error'=>'forbidden']);
                    }
                    $expected = $this->nonnegativeInt($form['expected_active'] ?? null);
                    if ($expected === null) return Response::json(400, ['error'=>'invalid_action']);
                    $moderation->replacement($admin['id'], $id, $action, $reason, $expected,
                        ($form['rights_confirmed'] ?? null) === '1');
                } elseif ($kind === 'track_request') {
                    $moderation->trackRequest($admin['id'], $id, $action, $reason);
                } elseif ($kind === 'report') {
                    $moderation->report($admin['id'], $id, $action, $reason);
                } else {
                    return Response::json(400, ['error'=>'invalid_action']);
                }
                return new Response(303, ['Location'=>'/admin?tab=' . ($kind === 'report' ? 'reports' : ($kind === 'track_request' ? 'requests' : 'uploads')),
                    'Cache-Control'=>'no-store']);
            } catch (\InvalidArgumentException) {
                return Response::json(400, ['error'=>'invalid_action']);
            } catch (\DomainException) {
                return Response::json(409, ['error'=>'moderation_conflict_or_unverified']);
            }
        }
        if ($path === '/admin/export' && $method === 'POST') {
            if (!in_array($admin['role'], ['owner','moderator'], true)) return Response::json(403,['error'=>'forbidden']);
            $form=$this->form($headers,$body);
            if (!AdminAuth::validCsrf($admin,$form['csrf'] ?? null)) return Response::json(403,['error'=>'csrf_failed']);
            return $this->exportAudit($admin);
        }
        if (preg_match('~^/admin/audio/([1-9]\d{0,17})$~D', $path, $m)
            && in_array($method, ['GET','HEAD'], true)) {
            return $this->preview($method, (int)$m[1], $headers);
        }
        if (($path === '/admin' || $path === '/admin/') && $method === 'GET') {
            if (in_array($query['tab']??null,['incidents','promos'],true) && $admin['role']!=='owner') return Response::json(403,['error'=>'forbidden']);
            if (($query['tab']??null)==='rewards') {
                if (!$this->rewardEligibilityEnabled) return Response::json(404,['error'=>'not_found']);
                if ($admin['role']!=='owner') return Response::json(403,['error'=>'forbidden']);
            }
            if ($this->billingViewsEnabled && ($query['tab'] ?? null)==='billing' && $admin['role']!=='owner')
                return Response::json(403,['error'=>'forbidden']);
            return $this->page($this->dashboard($admin, $query));
        }
        return Response::json(404, ['error'=>'not_found']);
    }

    private function form(array $headers, string $body, int $limit=8192): array
    {
        if (!str_starts_with(strtolower((string)($headers['content-type'] ?? '')), 'application/x-www-form-urlencoded')
            || strlen($body) > $limit) return [];
        parse_str($body, $params);
        return is_array($params) ? $params : [];
    }

    /**
     * Converts the two explicit confirmation forms into the existing atomic
     * moderation actions. The optional owner comment is stored in audit_log.
     * Older guarded workflows using reason/action continue to function.
     *
     * @return array{string,string}|null
     */
    private static function replacementDecision(array $form, string $action): ?array
    {
        $decision = $form['decision'] ?? null;
        $note = $form['review_note'] ?? '';
        if (!is_string($decision) || !is_string($note)) return null;
        $note = trim(str_replace(["\r\n", "\r"], "\n", $note));
        if (!mb_check_encoding($note, 'UTF-8') || mb_strlen($note, 'UTF-8') > 180
            || preg_match('/[\x00-\x09\x0B-\x1F\x7F]/u', $note)) return null;
        if ($decision === 'approval') {
            if ($action !== 'approve') return null;
            $reason = 'Аудио и права проверены'
                . ($note !== '' ? ' · Комментарий: ' . $note : '');
        } elseif ($decision === 'rejection') {
            if ($action !== 'reject') return null;
            $category = $form['reject_category'] ?? null;
            if (!is_string($category)) return null;
            $choices = [
                'duplicate' => ['duplicate','Дубликат'],
                'wrong_track' => ['wrong_track','Не тот трек'],
                'bad_quality' => ['bad_quality','Плохое качество'],
                'rights' => ['reject','Проблемы с правами'],
                'other' => ['reject','Другая причина'],
            ];
            if (!isset($choices[$category]) || ($category === 'other' && $note === '')) return null;
            [$action,$label] = $choices[$category];
            $reason = $label . ($note !== '' ? ' · Комментарий: ' . $note : '');
        } else {
            return null;
        }
        return strlen($reason) <= 500 ? [$action,$reason] : null;
    }

    private function positiveInt(mixed $v): ?int
    {
        return is_string($v) && preg_match('/^[1-9]\d{0,17}$/D', $v) ? (int)$v : null;
    }

    private function nonnegativeInt(mixed $v): ?int
    {
        return $v === '0' ? 0 : $this->positiveInt($v);
    }

    private static function e(mixed $value): string
    {
        return htmlspecialchars((string)($value ?? ''), ENT_QUOTES | ENT_SUBSTITUTE, 'UTF-8');
    }

    private static function statusLabel(string $status): string
    {
        return match ($status) {
            'pending' => 'На проверке', 'approved' => 'Одобрено',
            'rejected' => 'Отклонено', 'disabled' => 'Отключено',
            'reviewed' => 'Рассмотрено', 'dismissed' => 'Отклонена',
            'uploaded' => 'Версия на проверке', 'fulfilled' => 'Версия доступна',
            default => 'Неизвестный статус',
        };
    }

    private static function actionLabel(string $action): string
    {
        return match ($action) {
            'promo_created' => 'Промокод создан',
            'promo_redeemed' => 'Промокод активирован пользователем',
            'promo_revoked' => 'Новые активации промокода закрыты',
            'promo_revoked_with_grants' => 'Промокод и его доступ отозваны',
            'promo_redemption_revoked' => 'Активация промокода отозвана',
            'replacement_approve' => 'Подмена одобрена',
            'replacement_reactivate' => 'Подмена восстановлена',
            'replacement_reject' => 'Версия отклонена',
            'replacement_duplicate' => 'Отмечен дубликат',
            'replacement_wrong_track' => 'Неверный трек',
            'replacement_bad_quality' => 'Плохое качество',
            'replacement_disable' => 'Подмена отключена',
            'track_request_reviewed' => 'Предложение рассмотрено',
            'track_request_rejected' => 'Предложение отклонено',
            'report_reviewed' => 'Жалоба рассмотрена',
            'report_dismissed' => 'Жалоба отклонена',
            'audit_csv_export' => 'Журнал скачан',
            'track_metadata_labeled' => 'Подпись трека уточнена',
            'reward_eligibility_recorded' => 'Одобренный вклад учтён',
            'reward_auto_granted' => 'Бонус за песню начислен автоматически',
            'reward_policy_changed' => 'Правила наград изменены',
            'reward_approve' => 'Скидочный бонус начислен',
            'reward_reject' => 'Награда отклонена',
            'reward_revoke' => 'Начисление отменено',
            'reward_expire' => 'Истечение бонуса подтверждено',
            default => 'Другое действие',
        };
    }

    private static function formatDuration(int $millis): string
    {
        $millis = max(0, $millis);
        $seconds = intdiv($millis, 1000);
        return intdiv($seconds, 60) . ':' . str_pad((string) ($seconds % 60), 2, '0', STR_PAD_LEFT)
            . ',' . str_pad((string) ($millis % 1000), 3, '0', STR_PAD_LEFT);
    }

    private static function durationFilter(array $query): string
    {
        $value = $query['duration'] ?? '';
        return is_string($value) && in_array($value, ['mismatch','compatible'], true) ? $value : '';
    }

    private static function durationWarning(int $originalMs, int $audioMs): string
    {
        $delta = $audioMs - $originalMs;
        if (abs($delta) <= 1500) return '';
        $difference = number_format(abs($delta) / 1000, 3, ',', '');
        $relation = $delta > 0 ? 'длиннее' : 'короче';
        return '<div class="duration-warning" role="note"><strong>Подмена не запустится: файл ' . $relation
            . ' оригинала на ' . $difference . ' сек.</strong><span>Допустимая разница — не больше 1,5 секунды. '
            . 'Проверьте начало и конец файла и подготовьте исправленную версию до одобрения. '
            . 'Одобрение не устраняет расхождение. Автоматическая обрезка не выполняется.</span></div>';
    }

    private static function formatSize(int $bytes): string
    {
        return number_format(max(0, $bytes) / 1048576, 2, ',', ' ') . ' МБ';
    }

    private static function displayTitle(mixed $artist, mixed $title): string
    {
        $artist = trim((string) $artist);
        $title = trim((string) $title);
        if ($artist === 'celikom-ci' && str_starts_with($title, 'synthetic-')) {
            return 'Тестовая запись — синтетическое аудио';
        }
        if ($title === '' && $artist === '') return 'Название не указано';
        if ($title === '') return $artist . ' — название не указано';
        if ($artist === '') return $title . ' — исполнитель не указан';
        return $artist . ' — ' . $title;
    }

    private static function statusPill(string $status): string
    {
        $statusClass = match ($status) { 'uploaded' => 'pending', 'fulfilled' => 'approved', default => $status };
        $class = in_array($statusClass, ['pending','approved','rejected','disabled','reviewed','dismissed'], true)
            ? $statusClass : 'disabled';
        return '<span class="pill pill-' . $class . '">' . self::e(self::statusLabel($status)) . '</span>';
    }

    private static function yandexLink(string $trackId): string
    {
        if (!preg_match('/^[1-9]\d{0,23}$/D', $trackId)) return '';
        return '<a href="https://music.yandex.ru/track/' . self::e($trackId)
            . '" target="_blank" rel="noopener noreferrer">Открыть в Яндекс Музыке ↗</a>';
    }

    private function page(string $inner, array $otherHeaders = [], int $status = 200): Response
    {
        $css = file_get_contents(__DIR__ . '/admin-style.css');
        if ($css === false) throw new \RuntimeException('admin_style_not_found');
        $script='';$scriptPolicy='';$sources=[];
        if(str_contains($inner,'data-reward-account="')) {
            $source=file_get_contents(dirname(__DIR__).'/Reward/reward-disclosure.js');
            if($source===false) throw new \RuntimeException('reward_script_not_found');
            $sources[]=$source;
        }
        if(str_contains($inner,'data-promo-create')) {
            $source=file_get_contents(dirname(__DIR__).'/Promo/promo-form.js');
            if($source===false) throw new \RuntimeException('promo_script_not_found');
            $sources[]=$source;
        }
        if(str_contains($inner,'data-bulk-select')) {
            $source=file_get_contents(__DIR__.'/bulk-moderation.js');
            if($source===false)throw new \RuntimeException('bulk_script_not_found');
            $sources[]=$source;
        }
        if(str_contains($inner,'data-gain-audio')) {
            $source=file_get_contents(__DIR__.'/audio-gain.js');
            if($source===false)throw new \RuntimeException('audio_gain_script_not_found');
            $sources[]=$source;
        }
        if($sources) {
            $hashes=[];
            foreach($sources as $source) {
                $script.='<script>'.$source.'</script>';
                $hashes[]="'sha256-".base64_encode(hash('sha256',$source,true))."'";
            }
            $scriptPolicy=' script-src '.implode(' ',$hashes)."; connect-src 'self';";
        }
        $html = '<!doctype html><html lang="ru"><head><meta charset="utf-8">'
            . '<meta name="viewport" content="width=device-width,initial-scale=1">'
            . '<meta name="theme-color" content="#f4f8f6"><title>CELIKOM · Панель управления</title><style>'
            . $css . '</style></head><body><main>' . $inner . '</main>'.$script.'</body></html>';
        return new Response($status, array_merge([
            'Content-Type'=>'text/html; charset=utf-8','Cache-Control'=>'no-store',
            'Content-Security-Policy'=>"default-src 'none'; style-src 'unsafe-inline'; media-src 'self';"
                . " form-action 'self'; base-uri 'none'; frame-ancestors 'none';".$scriptPolicy,
            'X-Frame-Options'=>'DENY','X-Robots-Tag'=>'noindex, nofollow'
        ], $otherHeaders), $html);
    }

    private function loginPage(string $csrf): string
    {
        return '<div class="login-shell"><section class="panel login-card">'
            . '<div class="brand"><span class="brand-mark">♫</span><span><strong>CELIKOM</strong>'
            . '<small>Панель управления</small></span></div>'
            . '<h1 style="margin-top:28px">Добро пожаловать</h1>'
            . '<p class="muted">Войдите в закрытую панель модерации</p>'
            . '<form method="post" action="/admin/login">'
            . '<input type="hidden" name="csrf" value="' . self::e($csrf) . '">'
            . '<label>Логин<input name="login" autocomplete="username" required></label>'
            . '<label>Пароль<input type="password" name="password" autocomplete="current-password" required></label>'
            . '<button class="primary" type="submit">Войти</button></form></section></div>';
    }

    private function dashboard(array $admin, array $query): string
    {
        $tab = is_string($query['tab'] ?? null) ? $query['tab'] : 'uploads';
        $allowed = ['uploads','requests','reports','audit','overview'];
        if(in_array($admin['role'],['owner','moderator'],true)){ $allowed[]='support'; $allowed[]='updates'; }
        if ($admin['role']==='owner') { $allowed[]='incidents'; $allowed[]='promos'; }
        if ($this->billingViewsEnabled && $admin['role']==='owner') $allowed[]='billing';
        if ($this->rewardEligibilityEnabled && $admin['role']==='owner') $allowed[]='rewards';
        if (!in_array($tab, $allowed, true)) $tab = 'uploads';
        $csrf = self::e($admin['csrf']);
        $size = $this->pageSize($query);
        $role = match ($admin['role']) {
            'owner' => 'Владелец', 'moderator' => 'Модератор',
            'viewer' => 'Наблюдатель', default => 'Сотрудник'
        };
        $html = '<header class="header"><a class="brand" href="/admin">'
            . '<span class="brand-mark" aria-hidden="true">♫</span><span><strong>CELIKOM</strong>'
            . '<small>Панель управления</small></span></a><div class="header-actions">'
            . '<span class="account" aria-label="Роль в системе">● ' . self::e($role) . '</span>';
        if (in_array($admin['role'], ['owner','moderator'], true)) {
            $html .= '<form class="head-form" method="post" action="/admin/export">'
                . '<input type="hidden" name="csrf" value="' . $csrf . '">'
                . '<button type="submit" title="Скачать журнал действий в CSV">↓ Скачать журнал</button></form>';
        }
        // Pending moderation/support counts are live. Promo activation notices are
        // scoped to the administrator and cleared only after viewing Activations.
        if($tab==='promos' && ($query['activations']??null)==='1' && $admin['role']==='owner') {
            $lastSeen=(int)$this->pdo->query('SELECT COALESCE(MAX(id),0) FROM promo_redemptions')->fetchColumn();
            $seen=$this->pdo->prepare("INSERT INTO admin_navigation_seen(admin_id,section,last_seen_id) VALUES (?,'promos',?)
                ON DUPLICATE KEY UPDATE last_seen_id=GREATEST(last_seen_id,VALUES(last_seen_id)),updated_at=UTC_TIMESTAMP(6)");
            $seen->execute([(int)$admin['id'],$lastSeen]);
        }
        $countQuery=$this->pdo->prepare("SELECT
            (SELECT COUNT(*) FROM track_replacements WHERE status='pending') AS pending_uploads,
            (SELECT COUNT(DISTINCT r.service,r.service_track_id) FROM track_requests r WHERE " . \Celikom\Application\TrackRequestProgress::sql() . " = 'pending') AS pending_requests,
            (SELECT COUNT(*) FROM reports WHERE status='pending') AS pending_reports,
            (SELECT COUNT(*) FROM support_tickets WHERE status='open') AS pending_support,
            (SELECT COUNT(*) FROM service_incidents WHERE service='yandex' AND ended_at IS NULL) AS active_incidents,
            (SELECT COUNT(*) FROM promo_redemptions WHERE id >
             COALESCE((SELECT last_seen_id FROM admin_navigation_seen WHERE admin_id=? AND section='promos'),0)) AS new_promos");
        $countQuery->execute([(int)$admin['id']]);
        $counts=$countQuery->fetch(\PDO::FETCH_ASSOC);
        $noticeCounts=['uploads'=>(int)$counts['pending_uploads'],'requests'=>(int)$counts['pending_requests'],
            'promos'=>(int)$counts['new_promos'],'incidents'=>(int)$counts['active_incidents'],
            'support'=>(int)$counts['pending_support']];
        $html .= '<form class="head-form" method="post" action="/admin/logout">'
            . '<input type="hidden" name="csrf" value="' . $csrf . '">'
            . '<button type="submit">Выйти ↗</button></form></div></header><nav class="nav" aria-label="Разделы">';
        $sections = [
            'uploads'=>'Загруженные версии', 'requests'=>'Предложить песню',
            'rewards'=>'Награды за вклад',
            'promos'=>'Промокоды', 'billing'=>'Платежи и подписки', 'incidents'=>'Сбои интеграции',
            'updates'=>'Обновления', 'support'=>'Техподдержка', 'audit'=>'Журнал действий', 'overview'=>'Обзор'
        ];
        foreach ($sections as $key => $name) {
            if (!in_array($key, $allowed, true)) continue;
            $html .= '<a href="/admin?tab=' . $key . '&per_page=' . $size . '"'
                . ($tab === $key ? ' class="current" aria-current="page"' : '') . '>'
                . self::e($name) . (($noticeCounts[$key]??0)>0 ? '<span class="nav-count" aria-label="Новых: '.(int)$noticeCounts[$key].'">'.(int)$noticeCounts[$key].'</span>' : '') . '</a>';
        }
        $html .= '</nav>';
        $html .= '<div class="stats">'
            . '<a class="stat" href="/admin?tab=uploads&status=pending&per_page=' . $size
            . '"><span>Версии на проверке<span class="sub">Загруженные аудиофайлы</span></span><strong>'
            . (int) $counts['pending_uploads'] . '</strong></a>'
            . '<a class="stat" href="/admin?tab=requests&status=pending&per_page=' . $size
            . '"><span>Предложения песен<span class="sub">Без загрузки аудио</span></span><strong>'
            . (int) $counts['pending_requests'] . '</strong></a>'
            . '</div>';
        return $html . match ($tab) {
            'updates' => (new \Celikom\Update\UpdateDeliveryAdminView($this->pdo))->render($query),
            'support' => (new \Celikom\Support\SupportAdminView($this->pdo))->render($admin['csrf'],$this->positiveInt($query['ticket']??null) ?: 0,$this->positiveInt($query['page']??null) ?: 1,$this->positiveInt($query['message_page']??null) ?: 1,$this->positiveInt($query['account']??null) ?: 0,is_string($query['support_kind']??null)?$query['support_kind']:'all'),
            'promos' => (new \Celikom\Promo\PromoAdminView($this->pdo))->render($admin['csrf'],$this->positiveInt($query['page']??null) ?: 1,($query['create']??null)==='1',($query['activations']??null)==='1'),
            'incidents' => \Celikom\Update\YandexUpdateAdminStatus::render().(new \Celikom\Incident\IncidentAdminView($this->pdo))->render($admin['csrf']),
            'requests' => $this->requests($admin, $csrf, $query),
            'reports' => $this->reports($admin, $csrf, $query),
            'audit' => $this->auditLog($query),
            'overview' => $this->overview($query,$admin),
            'billing' => $this->billingOverview($query),
            'rewards' => (new \Celikom\Reward\RewardAdminView($this->pdo))->render($admin['csrf'], $this->positiveInt($query['page']??null) ?: 1, ($query['edit']??null)==='1', $this->positiveInt($query['account']??null) ?: 0, $this->positiveInt($query['song_page']??null) ?: 1, ['songs_open'=>array_key_exists('song_page',$query),'friend_edit'=>($query['referral_edit']??null)==='1','friends_open'=>array_key_exists('friend_page',$query),'friend_page'=>$this->positiveInt($query['friend_page']??null) ?: 1]),
            default => $this->uploads($admin, $csrf, $query),
        };
    }

    /** Validated, fixed page sizes prevent unbounded MySQL lists. */
    private function pageSize(array $query): int
    {
        $value = $query['per_page'] ?? '25';
        return is_string($value) && in_array($value, ['10','25','50'], true)
            ? (int) $value : 25;
    }

    /** Bounded UTF-8 search text; arrays and malformed input are ignored. */
    private static function songSearch(array $query): string
    {
        $value = $query['q'] ?? '';
        if (!is_string($value) || strlen($value) > 2048 || !preg_match('//u', $value)) return '';
        $value = trim(preg_replace('/[\s\x00-\x1F\x7F]+/u', ' ', $value) ?? '');
        preg_match('/^.{0,160}/us', $value, $match);
        return trim($match[0] ?? '');
    }

    /** Every word must match; SQL wildcards are treated as literal characters. */
    private static function songSearchWhere(string $search, string $alias, array &$params): string
    {
        if ($search === '') return '';
        $parts = [];
        foreach (preg_split('/\s+/u', $search, 12, PREG_SPLIT_NO_EMPTY) as $word) {
            $parts[] = "CONCAT_WS(' ', $alias.artist, $alias.title, $alias.service_track_id) COLLATE utf8mb4_unicode_ci LIKE ? ESCAPE '!'";
            $params[] = '%' . strtr($word, ['!'=>'!!', '%'=>'!%', '_'=>'!_']) . '%';
        }
        return '(' . implode(' AND ', $parts) . ')';
    }

    /** User-supplied values never become free-form SQL predicates or LIMITs. */
    private function queueOptions(string $tab, array $query, array $statuses): array
    {
        $status = is_string($query['status'] ?? null) && in_array($query['status'], $statuses, true)
            ? $query['status'] : '';
        $p = $query['page'] ?? '1';
        $page = is_string($p) && preg_match('/^[1-9]\d{0,2}$/D', $p) ? (int) $p : 1;
        $perPage = $this->pageSize($query);
        $offset = ($page - 1) * $perPage;
        $form = '<div class="toolbar"><form method="get" action="/admin">'
            . '<input type="hidden" name="tab" value="' . self::e($tab) . '">'
            . '<label class="form-field">Статус<select name="status"><option value="">Все статусы</option>';
        foreach ($statuses as $value) {
            $form .= '<option value="' . self::e($value) . '"'
                . ($status === $value ? ' selected' : '') . '>'
                . self::e($tab === 'requests' && $value === 'pending' ? 'Ожидают загрузки' : self::statusLabel($value)) . '</option>';
        }
        $form .= '</select></label>';
        if (in_array($tab, ['uploads','requests'], true)) {
            $search = self::songSearch($query);
            $form .= '<label class="form-field">Поиск песни'
                . '<input type="search" name="q" maxlength="160" value="' . self::e($search)
                . '" placeholder="Название, исполнитель или Track ID"></label>';
            if ($search !== '') {
                $clear = ['tab'=>$tab, 'status'=>$status, 'per_page'=>(string)$perPage];
                if ($tab === 'uploads') $clear['duration'] = self::durationFilter($query);
                $form .= '<a class="btn" href="' . self::e('/admin?' . http_build_query($clear)) . '">Сбросить поиск</a>';
            }
        }
        if ($tab === 'uploads') {
            $duration = self::durationFilter($query);
            $form .= '<label class="form-field">Длительность<select name="duration">';
            foreach ([''=>'Все версии', 'mismatch'=>'С расхождением длительности', 'compatible'=>'В пределах допуска'] as $value=>$label) {
                $form .= '<option value="' . $value . '"' . ($duration === $value ? ' selected' : '') . '>' . $label . '</option>';
            }
            $form .= '</select></label>';
        }
        $form .= '<label class="form-field">На странице<select name="per_page">';
        foreach ([10,25,50] as $size) {
            $form .= '<option value="' . $size . '"' . ($size === $perPage ? ' selected' : '')
                . '>' . $size . ' записей</option>';
        }
        $form .= '</select></label><button type="submit">Применить</button></form></div>';
        return [$status, $page, $offset, $form, $perPage];
    }

    private function queuePages(string $tab, string $status, int $page, int $perPage, int $total, string $duration = '', string $search = ''): string
    {
        $totalPages = max(1, (int) ceil($total / $perPage));
        $base = '/admin?tab=' . rawurlencode($tab) . '&status=' . rawurlencode($status)
            . '&per_page=' . $perPage . ($duration !== '' ? '&duration=' . rawurlencode($duration) : '')
            . ($search !== '' ? '&q=' . rawurlencode($search) : '') . '&page=';
        $view = '<nav class="pagination" aria-label="Страницы списка"><span>Всего: '
            . $total . ' · Страница ' . $page . ' из ' . $totalPages . '</span><div class="pages">';
        $link = static fn(int $i): string => $base . $i;
        if ($page > 1) {
            $view .= '<a href="' . self::e($link($page - 1)) . '" aria-label="Предыдущая страница">‹</a>';
        } else {
            $view .= '<span class="disabled" aria-hidden="true">‹</span>';
        }
        $start = max(1, min($page - 2, max(1, $totalPages - 4)));
        $last = min($totalPages, $start + 4);
        for ($i = $start; $i <= $last; $i++) {
            $view .= $i === $page ? '<span class="current" aria-current="page">' . $i . '</span>'
                : '<a href="' . self::e($link($i)) . '">' . $i . '</a>';
        }
        if ($page < $totalPages) {
            $view .= '<a href="' . self::e($link($page + 1)) . '" aria-label="Следующая страница">›</a>';
        } else {
            $view .= '<span class="disabled" aria-hidden="true">›</span>';
        }
        return $view . '</div></nav>';
    }

    private function uploads(array $admin, string $csrf, array $query): string
    {
        [$status,$page,$offset,$filter,$perPage] = $this->queueOptions('uploads', $query,
            ['pending','approved','rejected','disabled']);
        $duration = self::durationFilter($query);
        // Cast before subtraction: MySQL unsigned durations can be shorter as well as longer.
        $difference = 'ABS(CAST(a.duration_ms AS SIGNED) - CAST(t.duration_ms AS SIGNED))';
        /* Historical rows removed by the owner stay out of every queue/filter/search. */
        $visible = 'NOT EXISTS (SELECT 1 FROM bulk_moderation_tombstones b WHERE b.replacement_id=r.id)';
        $conditions = [$visible];
        if ($status !== '') $conditions[] = 'r.status = ?';
        $params = $status !== '' ? [$status] : [];
        if ($duration === 'mismatch' && $status === '') $conditions[] = "(r.status='pending' OR (r.status='approved' AND r.is_active=1 AND r.disabled_at IS NULL))";
        if ($duration !== '') $conditions[] = $difference . ($duration === 'mismatch' ? ' > 1500' : ' <= 1500');
        $search = self::songSearch($query);
        $searchWhere = self::songSearchWhere($search, 't', $params);
        if ($searchWhere !== '') $conditions[] = $searchWhere;
        $where = $conditions ? ' WHERE ' . implode(' AND ', $conditions) . ' ' : ' ';
        $joins = ' FROM track_replacements r JOIN tracks t ON t.id=r.track_id JOIN audio_assets a ON a.id=r.audio_asset_id ';
        $mismatchCount = (int) $this->pdo->query('SELECT COUNT(*)' . $joins . ' WHERE ' . $visible . ' AND ' . $difference . " > 1500 AND (r.status='pending' OR (r.status='approved' AND r.is_active=1 AND r.disabled_at IS NULL))")->fetchColumn();
        $count = $this->pdo->prepare('SELECT COUNT(*)' . $joins . $where);
        $count->execute($params);
        $total = (int) $count->fetchColumn();
        $stmt = $this->pdo->prepare("SELECT r.id,r.status,r.is_active,r.version,r.track_id,r.gain_db,
            t.service,t.service_track_id,t.artist,t.title,t.duration_ms AS original_duration_ms,
            a.duration_ms AS audio_duration_ms,a.mime_type,a.size_bytes,a.sha256,
            d.action AS decision_action,d.reason AS decision_reason,d.created_at AS decision_at,
            (SELECT q.id FROM track_replacements q WHERE q.track_id=r.track_id
                AND q.status='approved' AND q.is_active=1 AND q.disabled_at IS NULL LIMIT 1) AS active_id
            FROM track_replacements r JOIN tracks t ON t.id=r.track_id
            JOIN audio_assets a ON a.id=r.audio_asset_id
            LEFT JOIN audit_log d ON d.id = (
                SELECT l.id FROM audit_log l WHERE l.entity_type='track_replacement'
                AND l.entity_id=r.id AND l.action IN
                ('replacement_approve','replacement_reactivate','replacement_reject',
                 'replacement_duplicate','replacement_wrong_track','replacement_bad_quality',
                 'replacement_disable')
                ORDER BY l.id DESC LIMIT 1
            ) " . $where .
            " ORDER BY CASE WHEN r.status='pending' THEN 0 WHEN r.status='approved' THEN 2 ELSE 1 END, r.id DESC LIMIT "
            . $perPage . " OFFSET " . $offset);
        $stmt->execute($params);
        $rows = $stmt->fetchAll(\PDO::FETCH_ASSOC);
        $html = '<div class="page-head"><div><div class="eyebrow">Библиотека / модерация</div>'
            . '<h1>Загруженные версии</h1><p class="muted">Новые песни появляются здесь только после загрузки. '
            . 'Подмена включается вручную после проверки файла и прав.</p></div></div>'
            . ($mismatchCount > 0 ? '<div class="duration-summary"><strong>Версий с расхождением длительности: ' . $mismatchCount
                . '</strong><span>Разница больше 1,5 секунды — расширение не запустит подмену.</span>'
                . '<a class="btn" href="/admin?tab=uploads&amp;duration=mismatch&amp;per_page=' . $perPage . '">Показать проблемные версии</a></div>' : '')
            . $filter;
        $selectable = 0;
        if (in_array($admin['role'],['owner','moderator'],true)) {
            foreach ($rows as $r) {
                if ($r['status']==='pending' || (in_array($r['status'],['rejected','disabled'],true) && $admin['role']==='owner')) ++$selectable;
            }
        }
        if ($selectable > 0) {
            $html .= '<form id="bulk-selection" data-bulk-select method="post" action="/admin/bulk/preview" class="bulk-bar">'
                . '<input type="hidden" name="csrf" value="' . $csrf . '">'
                . '<strong>Массовая модерация</strong><span data-bulk-count aria-live="polite">Выбрано 0 из ' . $selectable . '</span>'
                . '<div class="bulk-tools"><button type="button" class="btn" data-bulk-all>Выделить все на странице (' . $selectable . ')</button>'
                . '<button type="button" class="btn" data-bulk-none>Снять выделение</button></div>'
                . '<div class="bulk-actions"><button type="submit" name="bulk_action" value="approve" data-bulk-action class="primary" disabled>Одобрить выбранные</button>'
                . '<button type="submit" name="bulk_action" value="reject" data-bulk-action class="danger" disabled>Отклонить</button>'
                . ($admin['role']==='owner'
                    ? '<button type="submit" name="bulk_action" value="delete" data-bulk-action class="danger" disabled>Удалить</button>' : '')
                . '</div><p class="muted">Выделение действует только на текущей странице. Перед обработкой потребуется отдельное подтверждение. Одобрение и отклонение доступны только для записей «На проверке».</p></form>';
        }
        $html .= '<div class="cards">';
        foreach ($rows as $r) {
            $id = (int) $r['id'];
            $trackId = (string) $r['service_track_id'];
            $html .= '<article class="track-card"><div class="track-top">'
                . ($selectable > 0 && ($r['status']==='pending'
                    || (in_array($r['status'],['rejected','disabled'],true) && $admin['role']==='owner'))
                    ? '<label class="bulk-card-check"><input data-bulk-candidate type="checkbox"'
                        . ' data-bulk-status="' . self::e($r['status']) . '" form="bulk-selection" name="selected[' . $id . ']" value="'
                        . (int)$r['version'] . ':' . (int)($r['active_id']??0) . '">Выбрать</label>'
                    : '')
                . '<div class="track-heading">'
                . '<span class="track-icon" aria-hidden="true">♫</span><div>'
                . '<h2 class="track-title">#' . $id . ' · '
                . self::e(self::displayTitle($r['artist'], $r['title'])) . '</h2>'
                . '<div class="track-subtitle">Яндекс Музыка · Track ID ' . self::e($trackId) . '</div>'
                . self::yandexLink($trackId) . '</div></div>'
                . self::statusPill((string) $r['status']) . '</div>'
                . '<div class="track-meta">'
                . '<span>Длительность в Яндексе: <strong>'
                . self::formatDuration((int) $r['original_duration_ms']) . '</strong></span>'
                . '<span>Загруженное аудио: <strong>'
                . self::formatDuration((int) $r['audio_duration_ms']) . '</strong></span>'
                . '<span>Подмена: <strong>' . ((int) $r['is_active'] === 1 ? 'включена' : 'выключена')
                . '</strong></span></div>'
                . self::durationWarning((int) $r['original_duration_ms'], (int) $r['audio_duration_ms'])
                . '<div class="player-wrap" id="audio-version-' . $id . '"><audio controls preload="none" data-gain-audio data-gain-db="' . self::e($r['gain_db']) . '"'
                . ' aria-label="Прослушать загруженную версию #' . $id . '"'
                . ' src="/admin/audio/' . $id . '"></audio>'
                . '<small>Прослушивание доступно только администратору</small></div>';
            if(in_array($admin['role'],['owner','moderator'],true)){
                $gain=self::e($r['gain_db']);
                $html.='<details class="detail-toggle audio-gain-toggle" data-gain-toggle><summary>Громкость версии</summary><form class="audio-gain-form" data-audio-gain method="post" action="/admin/audio-gain" data-audio-id="audio-version-'.$id.'">'
                    .'<input type="hidden" name="csrf" value="'.$csrf.'"><input type="hidden" name="replacement" value="'.$id.'">'
                    .'<input type="hidden" name="gain_before" value="'.$gain.'">'
                    .'<label for="gain-'.$id.'">Громкость версии <output data-gain-value>'.$gain.' дБ</output></label>'
                    .'<div class="audio-gain-controls"><span>Тише</span><input id="gain-'.$id.'" aria-label="Громкость версии" type="range" name="gain_db" min="-12" max="12" step="0.5" value="'.$gain.'"><span>Громче</span></div>'
                    .'<div class="audio-gain-actions"><button type="button" class="btn" data-gain-reset>Исходная громкость</button><button type="submit">Сохранить громкость</button></div>'
                    .'<p class="muted" data-gain-note role="status">Ползунок меняет звук в плеере выше. Сохраните настройку, чтобы применить её для слушателей. После сохранения перезапустите подмену в расширении.</p><p data-gain-save-status class="muted" role="status" hidden></p></form></details>';
                if(($query['gain_saved']??'')===(string)$id)$html.='<p class="notice">Громкость сохранена.</p>';
            }
            $html.='<details class="detail-toggle"><summary>Технические сведения</summary>'
                . '<div class="technical">Размер: ' . self::formatSize((int) $r['size_bytes'])
                . ' · Формат: ' . (in_array($r['mime_type'], ['audio/mpeg'], true) ? 'MP3' : ($r['mime_type'] === 'audio/mp4' ? 'M4A' : 'Аудио'))
                . '<p style="margin:8px 0 0">Контрольная сумма SHA-256: '
                . self::e($r['sha256']) . '</p></div></details>';

            if ($admin['role'] === 'owner'
                && (trim((string) $r['artist']) === '' || trim((string) $r['title']) === '')) {
                $html .= '<details class="detail-toggle"><summary>Уточнить название и исполнителя</summary>'
                    . '<p class="muted">Проверьте оригинал по ссылке на Яндекс Музыку. '
                    . 'Сохраняется только подпись — сам аудиофайл не меняется.</p>'
                    . '<form class="metadata-form" method="post" action="/admin/metadata">'
                    . '<input type="hidden" name="csrf" value="' . $csrf . '">'
                    . '<input type="hidden" name="track" value="' . (int) $r['track_id'] . '">'
                    . '<input type="hidden" name="expected_track_id" value="' . self::e($trackId) . '">'
                    . '<label class="form-field">Исполнитель'
                    . '<input name="artist" maxlength="240" value="' . self::e($r['artist']) . '"></label>'
                    . '<label class="form-field">Название песни'
                    . '<input name="title" maxlength="240" required value="' . self::e($r['title']) . '"></label>'
                    . '<button class="primary" type="submit">Сохранить подпись</button></form></details>';
            }
            if (is_string($r['decision_reason']) && trim($r['decision_reason']) !== '') {
                $html .= '<div class="decision-history"><strong>'
                    . self::e(self::actionLabel((string)$r['decision_action']))
                    . '</strong><span>' . self::e($r['decision_reason']) . '</span>'
                    . '<small>' . self::e(\Celikom\Support\MoscowTime::display($r['decision_at'])) . ' (Москва) · Подробнее в журнале</small>'
                    . '</div>';
            }
            if (in_array($admin['role'], ['owner','moderator'], true)
                && ($r['status'] === 'pending'
                    || ($r['status'] === 'approved' && (int) $r['is_active'] === 1)
                    || ($r['status'] === 'disabled' && $admin['role'] === 'owner' && !$r['active_id']))) {
                $common = '<input type="hidden" name="csrf" value="' . $csrf . '">'
                    . '<input type="hidden" name="kind" value="replacement">'
                    . '<input type="hidden" name="id" value="' . $id . '">'
                    . '<input type="hidden" name="expected_active" value="'
                    . (int) ($r['active_id'] ?? 0) . '">';
                if ($r['status'] === 'pending') {
                    // Native details groups form a two-step confirmation without JS.
                    $html .= '<section class="decision" aria-label="Решение по версии">'
                        . '<div class="decision-heading">Решение по версии</div>'
                        . '<div class="decision-options">'
                        . '<details class="decision-choice choice-approval" name="review-' . $id . '">'
                        . '<summary>✓ Одобрить</summary><div class="decision-body">'
                        . '<p class="muted">Проверьте аудио и права. Открытие формы ничего не меняет.</p>'
                        . self::durationWarning((int) $r['original_duration_ms'], (int) $r['audio_duration_ms'])
                        . '<form method="post" action="/admin/action">' . $common
                        . '<input type="hidden" name="action" value="approve">'
                        . '<input type="hidden" name="decision" value="approval">'
                        . '<label class="rights-check"><input type="checkbox" name="rights_confirmed"'
                        . ' value="1" required>Подтверждаю, что проверил аудио и права на его использование</label>'
                        . '<label class="form-field" for="approve-note-' . $id . '">'
                        . 'Комментарий (необязательно)'
                        . '<textarea id="approve-note-' . $id . '" name="review_note" maxlength="180"'
                        . ' rows="2" placeholder="При необходимости добавьте пояснение"></textarea></label>'
                        . '<button class="primary" type="submit">Подтвердить одобрение</button>'
                        . '</form></div></details>'
                        . '<details class="decision-choice choice-rejection" name="review-' . $id . '">'
                        . '<summary>✕ Отклонить</summary><div class="decision-body">'
                        . '<p class="muted">Выберите причину отклонения и подтвердите решение.</p>'
                        . '<form method="post" action="/admin/action">' . $common
                        . '<input type="hidden" name="action" value="reject">'
                        . '<input type="hidden" name="decision" value="rejection">'
                        . '<label class="form-field" for="reject-category-' . $id . '">'
                        . 'Причина отклонения<select class="reject-category" name="reject_category" id="reject-category-' . $id . '" required>'
                        . '<option value="" selected disabled hidden>Выберите причину</option>'
                        . '<option value="duplicate">Дубликат</option>'
                        . '<option value="wrong_track">Не тот трек</option>'
                        . '<option value="bad_quality">Плохое качество</option>'
                        . '<option value="rights">Проблемы с правами</option>'
                        . '<option value="other">Другая причина</option>'
                        . '</select></label>'
                        . '<label class="form-field" for="reject-note-' . $id . '">'
                        . 'Комментарий (обязателен для «Другой причины»)'
                        . '<textarea id="reject-note-' . $id . '" name="review_note" maxlength="180"'
                        . ' rows="2" placeholder="Свой вариант причины или подробности"></textarea></label>'
                        . '<button class="danger" type="submit">Подтвердить отклонение</button>'
                        . '</form></div></details></div></section>';
                } else {
                    $html .= '<div class="decision"><form method="post" action="/admin/action">'
                        . $common
                        . '<label class="form-field">Причина решения'
                        . '<input name="reason" required maxlength="500"'
                        . ' placeholder="Кратко опишите проверку"></label>';
                    if ($r['status'] === 'disabled') {
                        $html .= '<label><input type="checkbox" name="rights_confirmed" value="1">'
                            . ' Права перепроверены</label>'
                            . '<button class="primary" name="action" value="reactivate">'
                            . 'Восстановить подмену</button>';
                    } else {
                        $html .= '<button class="danger" name="action" value="disable">'
                            . 'Отключить подмену</button>';
                    }
                    $html .= '</form></div>';
                }
            }
            $html .= '</article>';
        }
        if (!$rows) $html .= '<section class="empty"><strong>'
            . ($search !== '' ? 'Песни не найдены' : 'Записей пока нет') . '</strong>'
            . 'Попробуйте изменить поиск или фильтры статуса и длительности.</section>';
        return $html . '</div>' . $this->queuePages('uploads', $status, $page, $perPage, $total, $duration, $search);
    }

    private function requests(array $admin, string $csrf, array $query): string
    {
        // Default queue contains only proposals still needing an audio upload.
        if (!array_key_exists('status', $query)) $query['status'] = 'pending';
        [$status,$page,$offset,$filter,$perPage] = $this->queueOptions('requests', $query,
            ['pending','uploaded','fulfilled','reviewed','rejected']);
        $progress = \Celikom\Application\TrackRequestProgress::sql();
        $conditions = $status !== '' ? [$progress . ' = ?'] : [];
        $params = $status !== '' ? [$status] : [];
        $search = self::songSearch($query);
        $searchWhere = self::songSearchWhere($search, 'r', $params);
        if ($searchWhere !== '') $conditions[] = $searchWhere;
        $where = $conditions ? ' WHERE ' . implode(' AND ', $conditions) . ' ' : ' ';
        $grouped="SELECT id FROM (SELECT r.id,ROW_NUMBER() OVER (
            PARTITION BY r.service,r.service_track_id
            ORDER BY CASE WHEN r.status='pending' THEN 0 ELSE 1 END,r.created_at DESC,r.id DESC
            ) AS row_rank FROM track_requests r $where) ranked_requests WHERE row_rank=1";
        $count=$this->pdo->prepare("SELECT COUNT(*) FROM ($grouped) grouped_requests");
        $count->execute($params);
        $total=(int)$count->fetchColumn();
        $stmt=$this->pdo->prepare("SELECT r.id,r.service,r.service_track_id,r.artist,r.title,r.status,r.created_at,".$progress." AS progress,
            (SELECT COUNT(DISTINCT x.uploader_hash) FROM track_requests x WHERE x.service=r.service AND x.service_track_id=r.service_track_id) AS proposal_count
            FROM track_requests r JOIN ($grouped) grouped_requests ON grouped_requests.id=r.id
            ORDER BY proposal_count DESC,r.created_at DESC,r.id DESC LIMIT ".$perPage." OFFSET ".$offset);
        $stmt->execute($params);
        $rows = $stmt->fetchAll(\PDO::FETCH_ASSOC);
        $html = '<div class="page-head"><div><div class="eyebrow">Обратная связь</div>'
            . '<h1>Предложения песен</h1><p class="muted">'
            . 'Одна карточка на песню. Повторные предложения не создают новых заявок. После загрузки статус меняется на «Версия на проверке», после одобрения — «Версия доступна». История сохраняется.'
            . '</p></div></div>' . $filter . '<div class="cards">';
        foreach ($rows as $r) {
            $r['status'] = $r['progress'];
            $id = (int) $r['id'];
            $trackId = (string) $r['service_track_id'];
            $html .= '<article class="track-card"><div class="track-top">'
                . '<div class="track-heading"><span class="track-icon">♫</span><div>'
                . '<h2 class="track-title">#' . $id . ' · '
                . self::e(self::displayTitle($r['artist'], $r['title'])) . '</h2>'
                . '<div class="track-subtitle">Яндекс Музыка · Track ID '
                . self::e($trackId) . '</div>' . self::yandexLink($trackId)
                . '</div></div>' . ($r['status']==='pending' ? '<span class="pill pill-pending">Песня предложена · ожидает версии</span>' : self::statusPill((string) $r['status']))
                . '</div><div class="track-meta"><span>Уникальных предложений: '
                . (int) $r['proposal_count'] . '</span><span>Получено: '
                . self::e(\Celikom\Support\MoscowTime::display($r['created_at'])) . ' (Москва)</span></div>';
            if ($r['status'] === 'pending' && in_array($admin['role'], ['owner','moderator'], true)) {
                $html .= '<div class="decision"><form method="post" action="/admin/action">'
                    . '<input type="hidden" name="csrf" value="' . $csrf . '">'
                    . '<input type="hidden" name="kind" value="track_request">'
                    . '<input type="hidden" name="id" value="' . $id . '">'
                    . '<label class="form-field">Результат проверки'
                    . '<input name="reason" required maxlength="500" placeholder="Напишите результат"></label>'
                    . '<button class="primary" name="action" value="reviewed">Отметить рассмотренным</button>'
                    . '<button class="danger" name="action" value="rejected">Отклонить предложения</button>'
                    . '</form></div>';
            }
            $html .= '</article>';
        }
        if (!$rows) $html .= '<section class="empty"><strong>Нет предложений с выбранным статусом</strong>'
            . 'Загруженные и выполненные предложения доступны через фильтр статуса.</section>';
        return $html . '</div>' . $this->queuePages('requests', $status, $page, $perPage, $total, '', $search);
    }

    private function reports(array $admin, string $csrf, array $query): string
    {
        [$status,$page,$offset,$filter,$perPage] = $this->queueOptions('reports', $query,
            ['pending','reviewed','dismissed']);
        $where = $status !== '' ? ' WHERE status = ? ' : ' ';
        $params = $status !== '' ? [$status] : [];
        $count = $this->pdo->prepare('SELECT COUNT(*) FROM reports ' . $where);
        $count->execute($params);
        $total = (int) $count->fetchColumn();
        $stmt = $this->pdo->prepare('SELECT id,replacement_id,category,details,status,created_at FROM reports '
            . $where . ' ORDER BY id DESC LIMIT ' . $perPage . ' OFFSET ' . $offset);
        $stmt->execute($params);
        $rows = $stmt->fetchAll(\PDO::FETCH_ASSOC);
        $html = '<div class="page-head"><div><div class="eyebrow">Обратная связь</div>'
            . '<h1>Жалобы на версии</h1><p class="muted">'
            . 'Проверяйте обращения и фиксируйте решения. Жалоба сама не отключает подмену.'
            . '</p></div></div>' . $filter
            . '<div class="table-shell"><table><thead><tr><th>Жалоба</th>'
            . '<th>Версия</th><th>Причина</th><th>Описание</th><th>Статус и решение</th>'
            . '</tr></thead><tbody>';
        foreach ($rows as $r) {
            $category = match ($r['category']) {
                'wrong_track' => 'Не тот трек', 'bad_quality' => 'Плохое качество',
                'broken_audio' => 'Проблема с аудио', 'rights' => 'Нарушение прав',
                'other' => 'Другое', default => 'Неизвестная причина'
            };
            $html .= '<tr><td>#' . (int) $r['id'] . '<div class="muted">'
                . self::e(\Celikom\Support\MoscowTime::display($r['created_at'])) . ' (Москва)</div></td>'
                . '<td>№ ' . (int) $r['replacement_id'] . '</td>'
                . '<td>' . self::e($category) . '</td>'
                . '<td>' . self::e($r['details']) . '</td><td>'
                . self::statusPill((string) $r['status']);
            if ($r['status'] === 'pending' && in_array($admin['role'], ['owner','moderator'], true)) {
                $html .= '<form method="post" action="/admin/action">'
                    . '<input type="hidden" name="csrf" value="' . $csrf . '">'
                    . '<input type="hidden" name="kind" value="report">'
                    . '<input type="hidden" name="id" value="' . (int) $r['id'] . '">'
                    . '<input name="reason" required maxlength="500" aria-label="Результат проверки"'
                    . ' placeholder="Результат проверки">'
                    . '<button class="primary" name="action" value="reviewed">Рассмотрено</button>'
                    . '<button name="action" value="dismissed">Отклонить жалобу</button></form>';
            }
            $html .= '</td></tr>';
        }
        if (!$rows) $html .= '<tr><td colspan="5" class="muted">Жалоб с таким статусом нет.</td></tr>';
        return $html . '</tbody></table></div>'
            . $this->queuePages('reports', $status, $page, $perPage, $total);
    }

    private function auditLog(array $query): string
    {
        $p = $query['page'] ?? '1';
        $page = is_string($p) && preg_match('/^[1-9]\d{0,2}$/D', $p) ? (int) $p : 1;
        $perPage = $this->pageSize($query);
        $offset = ($page - 1) * $perPage;
        $total = (int) $this->pdo->query('SELECT COUNT(*) FROM audit_log')->fetchColumn();
        $stmt = $this->pdo->query('SELECT l.created_at,a.login,a.role,l.action,l.entity_type,l.entity_id,l.reason
            FROM audit_log l JOIN admins a ON a.id=l.admin_id ORDER BY l.id DESC LIMIT '
            . $perPage . ' OFFSET ' . $offset);
        $rows = $stmt->fetchAll(\PDO::FETCH_ASSOC);
        $html = '<div class="page-head"><div><div class="eyebrow">Контроль</div>'
            . '<h1>Журнал действий</h1><p class="muted">'
            . 'История решений модераторов. Записи нельзя изменять из панели.</p></div></div>'
            . '<div class="toolbar"><form method="get" action="/admin">'
            . '<input type="hidden" name="tab" value="audit">'
            . '<label class="form-field">На странице<select name="per_page">';
        foreach ([10,25,50] as $size) {
            $html .= '<option value="' . $size . '"' . ($size === $perPage ? ' selected' : '')
                . '>' . $size . ' записей</option>';
        }
        $html .= '</select></label><button type="submit">Применить</button></form></div>'
            . '<div class="table-shell"><table><thead><tr><th>Время (Москва)</th>'
            . '<th>Сотрудник</th><th>Действие</th><th>Объект</th><th>Комментарий</th>'
            . '</tr></thead><tbody>';
        foreach ($rows as $r) {
            $role = match ($r['role']) {
                'owner' => 'Владелец','moderator' => 'Модератор',
                'viewer' => 'Наблюдатель',default => 'Сотрудник'
            };
            $object = match ($r['entity_type']) {
                'track_replacement' => 'Версия', 'track_request' => 'Предложение', 'track' => 'Трек',
                'report' => 'Жалоба', 'admin' => 'Администратор',
                'promo_code' => 'Промокод', 'reward_ledger' => 'Награда', 'reward_policy' => 'Правила наград',
                default => 'Объект'
            };
            $html .= '<tr><td>' . self::e(\Celikom\Support\MoscowTime::display($r['created_at'])) . '</td><td>'
                . self::e($role) . '</td><td>' . self::e(self::actionLabel((string)$r['action']))
                . '</td><td>' . self::e($object) . ' № ' . (int) $r['entity_id']
                . '</td><td>' . self::e($r['reason']==='owner_promo'?'Промокод владельца':$r['reason']) . '</td></tr>';
        }
        if (!$rows) $html .= '<tr><td colspan="5" class="muted">Записей пока нет.</td></tr>';
        return $html . '</tbody></table></div>'
            . $this->queuePages('audit', '', $page, $perPage, $total);
    }

    /** Real period comparisons only; payment counters remain unavailable. */
    private function billingOverview(array $query): string
    {
        $from=is_string($query['from'] ?? null) ? $query['from'] : \Celikom\Support\MoscowTime::today('Y-m-01');
        $to=is_string($query['to'] ?? null) ? $query['to'] : \Celikom\Support\MoscowTime::today();
        try { $metrics=(new \Celikom\Billing\BillingMetrics($this->pdo))->forPeriod($from,$to); }
        catch (\InvalidArgumentException) { return '<section class="panel"><p>Неверный диапазон дат.</p></section>'; }
        $html='<section class="panel"><h1>Платежи и подписки</h1>'
            . '<p>Подключение оплаты готовится. Показатели формируются только из подтверждённых событий.</p>'
            . '<form method="get" action="/admin"><input type="hidden" name="tab" value="billing">'
            . '<label>От <input type="date" name="from" value="'.self::e($from).'"></label>'
            . '<label>До <input type="date" name="to" value="'.self::e($to).'"></label><button>Показать</button></form>';
        if (!$metrics['currencies']) return $html.'<p>Подтверждённых платежей за период пока нет.</p></section>';
        $html.='<table><tr><th>Валюта</th><th>Платежи / первые / повторные</th><th>Поступления</th>'
            . '<th>Возвраты</th><th>Оспаривания</th><th>После возвратов и оспариваний</th></tr>';
        foreach($metrics['currencies'] as $row) {
            $html.='<tr><td>'.self::e($row['currency']).'</td><td>'.$row['payment_count'].' / '.$row['first_count'].' / '.$row['renewal_count'].'</td>';
            foreach(['gross_minor','refund_minor','chargeback_minor','after_adjustments_minor'] as $key)
                $html.='<td>'.self::e(self::billingAmount($row[$key],$row['currency'])).'</td>';
            $html.='</tr>';
        }
        return $html.'</table><p><small>Даты событий — по московскому времени. '
            . 'Валюты не суммируются. Комиссии и чистая выручка пока недоступны.</small></p></section>';
    }

    private static function billingAmount(int $amount, string $currency): string
    {
        // Initial display currencies only; unknown scales are never guessed.
        if (!in_array($currency,['USD','EUR','RUB','BYN'],true)) return $amount.' минимальных единиц';
        $absolute=abs($amount);
        return ($amount<0 ? '−' : '').number_format(intdiv($absolute,100),0,',',' ')
            . ','.str_pad((string)($absolute%100),2,'0',STR_PAD_LEFT);
    }

    private function overview(array $query,array $admin): string
    {
        $to = is_string($query['to'] ?? null) && preg_match('/^\d{4}-\d{2}-\d{2}$/D',$query['to'])
            ? $query['to'] : \Celikom\Support\MoscowTime::today();
        $from = is_string($query['from'] ?? null) && preg_match('/^\d{4}-\d{2}-\d{2}$/D',$query['from'])
            ? $query['from'] : \Celikom\Support\MoscowTime::today('Y-m-d',-6);
        try {
            $start=new \DateTimeImmutable($from,new \DateTimeZone('Europe/Moscow'));
            $finish=new \DateTimeImmutable($to,new \DateTimeZone('Europe/Moscow'));
            if ($start->format('Y-m-d')!==$from || $finish->format('Y-m-d')!==$to
                || $start>$finish || $finish->getTimestamp()-$start->getTimestamp()>366*86400) {
                throw new \InvalidArgumentException('invalid_dates');
            }
        } catch(\Exception) {
            return '<section class="panel"><p>Неверный диапазон дат.</p></section>';
        }
        $endExclusive=$finish->modify('+1 day');
        $days=(int)$start->diff($endExclusive)->days;
        $beforeStart=$start->modify('-'.$days.' days');
        $counts=function(string $table,string $left,string $right):array {
            $sql="SELECT status,COUNT(*) AS amount FROM ".$table."
                WHERE created_at >= ? AND created_at < ? GROUP BY status";
            $stmt=$this->pdo->prepare($sql);$stmt->execute([$left,$right]);
            $rows=$stmt->fetchAll(\PDO::FETCH_ASSOC);
            $ret=[];foreach($rows as $r)$ret[$r['status']]=(int)$r['amount'];
            return $ret;
        };
        $date=function(\DateTimeImmutable $d):string{return \Celikom\Support\MoscowTime::utc($d);};
        $html='<div class="page-head"><div><div class="eyebrow">Статистика</div><h1>Операционный обзор</h1>'
            .'<p class="muted">Показатели на основе фактических данных · московское время</p></div></div><section class="panel"><form method="get" action="/admin">'
            .'<input type="hidden" name="tab" value="overview"><label>От <input type="date" name="from" value="'.self::e($from).'"></label>'
            .'<label>До <input type="date" name="to" value="'.self::e($to).'"></label>'
            .'<button type="submit">Показать</button></form>'
            .'<p><small>Сравнение с предыдущим равным периодом. Текущие статусы заявок, созданных в диапазоне.</small></p>'
            .'<table><tr><th>Тип / статус</th><th>Выбранный период</th><th>Предыдущий</th></tr>';
        foreach([['Аудиоверсии','track_replacements'],['Предложения','track_requests']] as [$label,$table]){
            $now=$counts($table,$date($start),$date($endExclusive));
            $prior=$counts($table,$date($beforeStart),$date($start));
            foreach(['pending','approved','rejected','disabled','reviewed'] as $status){
                if(!isset($now[$status])&&!isset($prior[$status]))continue;
                $html.='<tr><td>'.self::e($label.' / '.self::statusLabel($status)).'</td><td>'.($now[$status]??0)
                    .'</td><td>'.($prior[$status]??0).'</td></tr>';
            }
        }
        $html.='</table></section>';
        $aggregate=$this->pdo->prepare('SELECT event_name AS metric,COUNT(*) AS events
            FROM analytics_events WHERE occurred_at>=? AND occurred_at<?
            GROUP BY event_name ORDER BY event_name');
        $aggregate->execute([$date($start),$date($endExclusive)]);
        $rows=$aggregate->fetchAll(\PDO::FETCH_ASSOC);
        if($rows) {
            $html.='<section class="panel"><h3>Агрегированные события (фактические)</h3><table>';
            foreach($rows as $r)$html.='<tr><td>'.self::e($r['metric']).'</td><td>'.(int)$r['events'].'</td></tr>';
            $html.='</table></section>';
        }else{
            $html.='<p>Агрегированная аналитика: данных за период нет. Нули не подставляются.</p>';
        }
        $accounts = new UserMetrics($this->pdo);
        if ($accounts->hasAccounts()) {
            $current = $accounts->forPeriod($date($start), $date($endExclusive));
            $previous = $accounts->forPeriod($date($beforeStart), $date($start));
            $html .= '<section class="panel"><h3>Аккаунты и активность CELIKOM</h3><table>'
                . '<tr><th>Метрика</th><th>Выбранный период</th><th>Предыдущий</th></tr>';
            foreach (['new'=>'Новые аккаунты','first'=>'Первые активации',
                'active'=>'Активные пользователи','returning'=>'Возвращающиеся пользователи'] as $key=>$label) {
                $html .= '<tr><td>'.self::e($label).'</td><td>'.$current[$key]
                    .'</td><td>'.$previous[$key].'</td></tr>';
            }
            $html .= '</table><p><small>Активность = подтверждённый запуск CELIKOM после входа. '
                . 'Возвращающиеся = запускали CELIKOM раньше выбранного периода. '
                . 'Анонимные установки не объединяются с аккаунтами.</small></p></section>';
        } else {
            $html .= '<p><small>Аккаунты ещё не создавались — пользовательские показатели пока недоступны.</small></p>';
        }
        if(in_array($admin['role'],['owner','moderator'],true))$html.=(new \Celikom\ProductAnalytics\AdminView($this->pdo,$this->config))->render($query,$admin);
        $html .= '<p><small>Платежи и подписки подключаются на следующих этапах.</small></p>';
        return $html;
    }

    /** CSV has no raw uploader hashes or storage keys. Export access is audited. */
    private function exportAudit(array $admin): Response
    {
        $rows=$this->pdo->query('SELECT l.created_at,a.login,l.action,l.entity_type,l.entity_id,l.reason
            FROM audit_log l JOIN admins a ON a.id=l.admin_id ORDER BY l.id DESC LIMIT 1000')
            ->fetchAll(\PDO::FETCH_ASSOC);
        $moderation = new ModerationService($this->pdo,$this->storage);
        $moderation->audit($admin['id'],'audit_csv_export','admin',$admin['id'],
            'export up to 1000 recent audit rows',[],['row_count'=>count($rows)]);
        $escape=static function(mixed $v):string {
            $s=(string)($v??'');
            if(preg_match('/^[\s]*[=+\-@\t\r]/u',$s))$s="'".$s;
            return '"'.str_replace('"','""',$s).'"';
        };
        $csv="created_at_moscow,admin,action,entity_type,entity_id,reason\r\n";
        foreach($rows as $r){$r['created_at']=\Celikom\Support\MoscowTime::display($r['created_at']);$csv.=implode(',',array_map($escape,array_values($r)))."\r\n";}
        return new Response(200,['Content-Type'=>'text/csv; charset=utf-8',
            'Content-Disposition'=>'attachment; filename="celikom-audit.csv"',
            'Cache-Control'=>'private, no-store'], "\xEF\xBB\xBF".$csv);
    }

    private function preview(string $method, int $id, array $headers): Response
    {
        $q=$this->pdo->prepare('SELECT a.storage_driver,a.storage_key,a.size_bytes,a.mime_type,a.sha256
            FROM track_replacements r JOIN audio_assets a ON a.id=r.audio_asset_id WHERE r.id=? LIMIT 1');
        $q->execute([$id]);
        $a=$q->fetch(\PDO::FETCH_ASSOC);
        if (!$a || $a['storage_driver']!=='local'
            || !in_array($a['mime_type'],['audio/mpeg','audio/mp4','audio/wav','audio/x-wav'],true)
            || !$this->storage->exists($a['storage_key'])) return Response::json(404,['error'=>'audio_not_found']);
        $size=$this->storage->getSize($a['storage_key']);
        if ($size<1 || $size !== (int)$a['size_bytes']) return Response::json(404,['error'=>'audio_not_found']);
        $start=0;$end=$size-1;$status=200;
        $out=['Content-Type'=>$a['mime_type'],'Content-Length'=>(string)$size,
            'Accept-Ranges'=>'bytes','Cache-Control'=>'private, no-store',
            'Content-Disposition'=>'inline','X-Robots-Tag'=>'noindex'];
        if ($method==='GET' && isset($headers['range'])) {
            try { [$start,$end]=ByteRange::parse((string)$headers['range'],$size); }
            catch(\InvalidArgumentException) {
                return new Response(416,['Content-Range'=>'bytes */'.$size,'Cache-Control'=>'no-store','Content-Length'=>'0']);
            }
            $status=206;$out['Content-Range']="bytes $start-$end/$size";
            $out['Content-Length']=(string)($end-$start+1);
        }
        if ($method==='HEAD') return new Response($status,$out);
        $stream=$this->storage->openStream($a['storage_key']);
        if(fseek($stream,$start)!==0){fclose($stream);throw new \RuntimeException('private_stream_seek_failed');}
        $remaining=$end-$start+1;
        return new Response($status,$out,stream:static function()use($stream,$remaining):void{
            try{
                while($remaining>0&&!connection_aborted()){
                    $chunk=fread($stream,min(65536,$remaining));
                    if($chunk===false||$chunk==='')break;
                    echo $chunk;$remaining-=strlen($chunk);
                }
            }finally{fclose($stream);}
        });
    }
}
