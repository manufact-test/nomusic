<?php

declare(strict_types=1);

namespace Celikom\Referral;

use PDO;
use Celikom\Support\MoscowTime;

/** Read-only projection of trusted payment evidence; never a client-issued grant. */
final class ReferralBonusService
{
    public function __construct(private readonly PDO $pdo) {}

    public function summary(int $userId): array
    {
        $q=$this->pdo->prepare("SELECT r.id,MIN(e.received_at) AS first_paid_at
            FROM referrals r
            JOIN users owner ON owner.id=r.referrer_user_id AND owner.status='active'
            JOIN user_email_security oe ON oe.user_id=owner.id AND oe.verified_at IS NOT NULL
            JOIN users invited ON invited.id=r.invited_user_id AND invited.status='active'
            JOIN user_email_security ie ON ie.user_id=invited.id AND ie.verified_at IS NOT NULL
            JOIN subscriptions s ON s.user_id=invited.id
            JOIN billing_payments p ON p.subscription_id=s.id AND p.revoked_at IS NULL AND p.amount_minor>0
            JOIN billing_events e ON e.id=p.event_id AND e.subscription_id=s.id AND e.event_type='paid'
            JOIN entitlement_ledger l ON l.id=p.ledger_id AND l.user_id=invited.id AND l.source='subscription'
                AND l.valid_from=p.valid_from AND l.valid_until=p.valid_until
            WHERE r.referrer_user_id=? AND r.invited_user_id<>r.referrer_user_id AND e.received_at>=r.created_at
            GROUP BY r.id ORDER BY first_paid_at,r.id");
        $q->execute([$userId]);
        $months=[];$policyService=new ReferralBonusPolicyService($this->pdo);$policies=$policyService->versions();if(!$policies)throw new \DomainException('referral_bonus_policy_missing');$index=0;
        foreach($q->fetchAll(PDO::FETCH_ASSOC) as $row) {
            $month=(new \DateTimeImmutable($row['first_paid_at'],new \DateTimeZone('UTC')))
                ->setTimezone(MoscowTime::zone())->format('Y-m-01');
            while(isset($policies[$index+1])&&$policies[$index+1]['effective_at']<=$row['first_paid_at'])$index++;
            $policy=$policies[$index];
            $months[]=['month'=>$month,'percent'=>(int)$policy['percent_per_friend'],'cap'=>(int)$policy['monthly_cap_percent']];
        }
        return self::allocate($months,MoscowTime::today('Y-m-01'),$policyService->read());
    }

    /** Credits keep their historical rate and cap; there is no expiry before use. */
    public static function allocate(array $credits,string $currentMonth,?array $currentPolicy=null): array
    {
        $currentPolicy??=['percent_per_friend'=>10,'monthly_cap_percent'=>20,'version'=>1];
        $credits=array_map(static fn($v)=>is_string($v)?['month'=>$v,'percent'=>10,'cap'=>20]:$v,$credits);
        usort($credits,static fn($a,$b)=>strcmp($a['month'],$b['month']));
        $reserved=[];$earned=0;$cursors=[];
        foreach($credits as $credit) {
            if(is_string($credit))$credit=['month'=>$credit,'percent'=>10,'cap'=>20];
            $remaining=$credit['percent'];$earned+=$remaining;$month=max($currentMonth,$credit['month'],$cursors[$credit['cap']]??$currentMonth);
            while($remaining>0){
                $space=max(0,$credit['cap']-($reserved[$month]??0));
                if($space>0){$part=min($remaining,$space);$reserved[$month]=($reserved[$month]??0)+$part;$remaining-=$part;}
                $cursors[$credit['cap']]=$month;
                $month=(new \DateTimeImmutable($month))->modify('+1 month')->format('Y-m-01');
            }
        }
        ksort($reserved,SORT_STRING);$available=$reserved[$currentMonth]??0;
        return ['qualified_count'=>count($credits),'earned_discount_percent'=>$earned,
            'available_discount_percent'=>$available,'carried_discount_percent'=>$earned-$available,
            'percent_per_friend'=>(int)$currentPolicy['percent_per_friend'],'monthly_cap_percent'=>20,
            'new_award_monthly_cap_percent'=>(int)$currentPolicy['monthly_cap_percent'],'policy_version'=>(int)$currentPolicy['version'],
            'qualification'=>'first_confirmed_payment','application_available'=>false,'expiry_starts'=>'payment',
            'schedule'=>array_map(static fn($month,$percent)=>['month'=>substr($month,0,7),'percent'=>$percent],array_keys($reserved),array_values($reserved))];
    }
}
