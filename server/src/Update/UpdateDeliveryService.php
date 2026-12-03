<?php
declare(strict_types=1);
namespace Celikom\Update;

final class UpdateDeliveryService
{
    public function __construct(private readonly \PDO $pdo) {}
    public static function normalize(array $data): array
    {
        $text = static function(string $key, string $pattern) use ($data): string {
            $value = $data[$key] ?? null;
            if (!is_string($value) || !preg_match($pattern, $value)) throw new \InvalidArgumentException('invalid_update_report');
            return $value;
        };
        $result = [
            'kind'=>$text('kind','/^(celikom|yandex)$/D'),
            'identity'=>$text('identity','/^[a-f0-9]{64}$/D'),
            'target'=>$text('target','/^[0-9]{1,3}\.[0-9]{1,4}\.[0-9]{1,3}(?:\.[0-9]{1,4}|\.r[0-9]{1,12})?$/D'),
            'current'=>$text('current','/^(?:unknown|[0-9]{1,3}\.[0-9]{1,4}\.[0-9]{1,3}(?:\.[0-9]{1,4}|\.r[0-9]{1,12})?)$/D'),
            'attempt_id'=>$text('attempt_id','/^[a-f0-9]{8}(?:-[a-f0-9]{4}){3}-[a-f0-9]{12}$/D'),
            'stage'=>$text('stage','/^(pending|preparing|downloading|waiting|installing|verifying|success|failed|blocked)$/D'),
            'reason'=>$text('reason','/^[A-Z0-9_]{0,80}$/D'),
            'last_failure'=>$text('last_failure','/^[A-Z0-9_]{0,80}$/D'),
        ];
        foreach (['revision','attempts','failures'] as $key) {
            $value=$data[$key]??null;
            if(!is_int($value)||$value<($key==='failures'?0:1)||$value>1000000000)throw new \InvalidArgumentException();
            $result[$key]=$value;
        }
        foreach (['started_at','updated_at','retry_at'] as $key) {
            $value=$data[$key]??null;
            if($key==='retry_at'&&$value===null){$result[$key]=null;continue;}
            if(!is_string($value)||strlen($value)>40||!preg_match('/^20[0-9]{2}-[0-9T:.+Z-]+$/D',$value))throw new \InvalidArgumentException();
            try{$time=new \DateTimeImmutable($value);}catch(\Exception){throw new \InvalidArgumentException();}
            if($time>new \DateTimeImmutable('+2 days'))throw new \InvalidArgumentException();
            $result[$key]=$time->setTimezone(new \DateTimeZone('UTC'))->format('Y-m-d H:i:s.u');
        }
        return $result;
    }
    public function receive(array $session, array $data): array
    {
        $r=self::normalize($data);
        // Identity comes exclusively from the authenticated session, never the body.
        $this->pdo->beginTransaction();
        try {
            $lock=$this->pdo->prepare('SELECT id FROM user_devices WHERE user_id=? AND installation_id=? FOR UPDATE');
            $lock->execute([$session['user_id'],$session['installation_id']]);
            if(!$lock->fetchColumn())throw new \InvalidArgumentException();
            $key=[$session['user_id'],$session['installation_id'],$r['kind'],$r['identity']];
            $q=$this->pdo->prepare('SELECT revision,stage FROM update_deliveries WHERE user_id=? AND installation_id=? AND kind=? AND identity_hash=?');
            $q->execute($key);$old=$q->fetch(\PDO::FETCH_ASSOC);
            if(!$old){
                $q=$this->pdo->prepare('SELECT COUNT(*) FROM update_deliveries WHERE user_id=? AND installation_id=? AND started_at>UTC_TIMESTAMP()-INTERVAL 1 DAY');
                $q->execute(array_slice($key,0,2));if((int)$q->fetchColumn()>=64)throw new \DomainException('rate_limited');
                $this->pdo->prepare('INSERT INTO update_deliveries(user_id,installation_id,kind,identity_hash,target_version,current_version,attempt_id,attempts,failures,stage,reason,last_failure,revision,started_at,updated_at,retry_at,last_contact_at) VALUES (?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,?,UTC_TIMESTAMP(6))')->execute([...$key,$r['target'],$r['current'],$r['attempt_id'],$r['attempts'],$r['failures'],$r['stage'],$r['reason'],$r['last_failure'],$r['revision'],$r['started_at'],$r['updated_at'],$r['retry_at']]);
            }elseif((int)$old['revision']<$r['revision']&&$old['stage']!=='success'){
                $this->pdo->prepare('UPDATE update_deliveries SET current_version=?,attempt_id=?,attempts=?,failures=?,stage=?,reason=?,last_failure=?,revision=?,updated_at=?,retry_at=?,last_contact_at=UTC_TIMESTAMP(6) WHERE user_id=? AND installation_id=? AND kind=? AND identity_hash=?')->execute([$r['current'],$r['attempt_id'],$r['attempts'],$r['failures'],$r['stage'],$r['reason'],$r['last_failure'],$r['revision'],$r['updated_at'],$r['retry_at'],...$key]);
            }else{
                $this->pdo->prepare('UPDATE update_deliveries SET last_contact_at=UTC_TIMESTAMP(6) WHERE user_id=? AND installation_id=? AND kind=? AND identity_hash=?')->execute($key);
            }
            $this->pdo->commit();
        }catch(\Throwable $e){if($this->pdo->inTransaction())$this->pdo->rollBack();throw $e;}
        return ['ack'=>$r['identity'],'revision'=>$r['revision']];
    }
}
