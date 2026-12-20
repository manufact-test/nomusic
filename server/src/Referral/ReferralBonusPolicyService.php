<?php

declare(strict_types=1);
namespace Celikom\Referral;

use PDO;
use Celikom\Reward\RewardPolicyService;

/** Owner-only append-only policy, selected by trusted payment receipt time. */
final class ReferralBonusPolicyService
{
    public function __construct(private readonly PDO $pdo) {}
    public function versions(): array
    {
        return $this->pdo->query('SELECT version,percent_per_friend,monthly_cap_percent,effective_at FROM referral_bonus_policy ORDER BY effective_at,version')->fetchAll(PDO::FETCH_ASSOC);
    }
    public function read(): array
    {
        $row=$this->pdo->query('SELECT * FROM referral_bonus_policy ORDER BY version DESC LIMIT 1')->fetch(PDO::FETCH_ASSOC);
        if (!$row) throw new \DomainException('referral_bonus_policy_missing');
        foreach(['version','percent_per_friend','monthly_cap_percent'] as $key)$row[$key]=(int)$row[$key];
        return $row;
    }
    public function configure(int $adminId,int $expectedVersion,int $percent,int $cap): void
    {
        if($percent<1||$percent>$cap||$cap>20||$expectedVersion<1)throw new \InvalidArgumentException('invalid_referral_bonus_policy');
        $this->pdo->beginTransaction();
        try {
            RewardPolicyService::owner($this->pdo,$adminId);
            $before=$this->pdo->query('SELECT * FROM referral_bonus_policy ORDER BY version DESC LIMIT 1 FOR UPDATE')->fetch(PDO::FETCH_ASSOC);
            if(!$before||(int)$before['version']!==$expectedVersion)throw new \DomainException('stale_referral_bonus_policy');
            /* Never backdate a new rule over any already received payment,
               including a provider callback with an earlier event timestamp. */
            $latest=$this->pdo->query("SELECT MAX(e.received_at) FROM billing_events e JOIN billing_payments p ON p.event_id=e.id")->fetchColumn();
            $at=$this->pdo->query('SELECT UTC_TIMESTAMP(6)')->fetchColumn();
            foreach([$before['effective_at'],$latest] as $limit)if(is_string($limit)&&$at<=$limit)
                $at=(new \DateTimeImmutable($limit,new \DateTimeZone('UTC')))->modify('+1 microsecond')->format('Y-m-d H:i:s.u');
            $after=['version'=>$expectedVersion+1,'percent_per_friend'=>$percent,'monthly_cap_percent'=>$cap,'effective_at'=>$at];
            $this->pdo->prepare('INSERT INTO referral_bonus_policy(version,percent_per_friend,monthly_cap_percent,effective_at,configured_by_admin_id) VALUES(?,?,?,?,?)')
                ->execute([$after['version'],$percent,$cap,$at,$adminId]);
            RewardPolicyService::audit($this->pdo,$adminId,'referral_bonus_policy_changed','referral_bonus_policy',$after['version'],
                'Правила за друзей: только для новых первых оплат',$before,$after);
            $this->pdo->commit();
        }catch(\Throwable $error){if($this->pdo->inTransaction())$this->pdo->rollBack();throw $error;}
    }
}
