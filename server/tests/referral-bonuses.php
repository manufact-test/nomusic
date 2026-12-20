<?php

declare(strict_types=1);
require __DIR__.'/smoke.php';
require __DIR__.'/billing-fixture-adapter.php';

use Celikom\Billing\BillingPlan;
use Celikom\Billing\SubscriptionService;
use Celikom\Billing\WebhookService;
use Celikom\Database\Connection;
use Celikom\Database\MigrationRunner;
use Celikom\Referral\ReferralService;
use Celikom\Referral\ReferralBonusService;
use Celikom\Reward\RewardService;

$config=require dirname(__DIR__).'/config/app.php';
if (!str_starts_with((string)$config['db_name'],'celikom_test')) throw new RuntimeException('disposable_referral_bonus_test_only');
$pdo=Connection::open($config);
(new MigrationRunner($pdo,dirname(__DIR__).'/migrations'))->run();
$ids=[];$events=[];$admin=null;$secret=bin2hex(random_bytes(32));
$hook=new WebhookService($pdo,new BillingFixtureAdapter($secret));
$refs=new ReferralService($pdo);$bonus=new ReferralBonusService($pdo);
$send=static function(array $event)use($secret,$hook):array{
 $body=json_encode($event,JSON_THROW_ON_ERROR);return $hook->handle($body,['signature'=>hash_hmac('sha256',$body,$secret)]);
};
try {
 for($i=0;$i<8;$i++){
  $pdo->prepare('INSERT INTO users(email,password_hash) VALUES(?,?)')->execute(['friend-bonus-'.bin2hex(random_bytes(12)).'@example.invalid','fixture-not-a-login']);
  $ids[]=(int)$pdo->lastInsertId();$pdo->prepare('INSERT INTO user_email_security(user_id,verified_at) VALUES(?,UTC_TIMESTAMP(6))')->execute([$ids[$i]]);
 }
 $code=$refs->code($ids[0]);
 for($i=2;$i<8;$i++){
  $pdo->beginTransaction();$refs->bindRegistration($ids[$i],$code);$pdo->commit();
  $sub='friend-bonus-'.bin2hex(random_bytes(8));
  (new SubscriptionService($pdo))->registerPending($ids[$i],'fixture',$sub,new BillingPlan('fixture-month','USD',300));
  $events[$i]=['id'=>'event-'.$sub,'subscriptionId'=>$sub,'type'=>'paid',
   'occurredAt'=>(string)$pdo->query('SELECT UTC_TIMESTAMP(6)')->fetchColumn(),
   'paymentId'=>'payment-'.$sub,'periodStart'=>(string)$pdo->query('SELECT UTC_TIMESTAMP(6)')->fetchColumn(),
   'periodEnd'=>(string)$pdo->query('SELECT DATE_ADD(UTC_TIMESTAMP(6),INTERVAL 30 DAY)')->fetchColumn(),'amountMinor'=>300,'currency'=>'USD'];
 }
 run('friend registrations and verified emails do not qualify without real paid evidence',function()use($refs,$bonus,$ids):void{
  expect($refs->summary($ids[0])['registered_count']===6,'Six registrations are recorded');
  expect($bonus->summary($ids[0])['earned_discount_percent']===0,'No payment, no friend reward');
 });
 run('each first confirmed paid friend adds10, deduplicated across notifications and subscriptions',function()use($send,$events,$bonus,$ids):void{
  $send($events[2]);$send($events[3]);$send($events[2]);
  $send(array_replace($events[2],['id'=>'second-notification-'.bin2hex(random_bytes(8))]));
  $s=$bonus->summary($ids[0]);expect($s['qualified_count']===2&&$s['earned_discount_percent']===20,'Two distinct friends, not notifications');
 });
 run('five paid friends retain all50 percent with20/20/10 independent monthly carry',function()use($send,$events,$bonus,$ids,$pdo):void{
  foreach([4,5,6] as $i)$send($events[$i]);
  $s=$bonus->summary($ids[0]);expect($s['earned_discount_percent']===50,'All five earn credit');
  expect($s['available_discount_percent']===20&&$s['carried_discount_percent']===30,'Independent friend cap20');
  expect(array_column($s['schedule'],'percent')===[20,20,10],'Overflow goes through successive months');
  expect($bonus->summary($ids[1])['earned_discount_percent']===0,'Another account cannot see the bonus');
  $shared=(new RewardService($pdo))->summary($ids[0]);
  expect($shared['friend_rewards']===$s&&$shared['combined_monthly_cap_percent']===40,'One shared account API');
  expect($shared['earned_discount_percent']===0,'Friend credit cannot inflate the song balance');
 });
 run('editing friend rules preserves old credits and applies only to later first-payment confirmations',function()use($pdo,$send,$events,$bonus,$ids,&$admin):void{
  $pdo->prepare("INSERT INTO admins(login,password_hash,role) VALUES(?,?,'owner')")->execute(['friend-policy-'.bin2hex(random_bytes(8)),'not-a-login']);$admin=(int)$pdo->lastInsertId();
  $policy=new \Celikom\Referral\ReferralBonusPolicyService($pdo);$before=$policy->read();
  $policy->configure($admin,$before['version'],5,10);
  expect($bonus->summary($ids[0])['earned_discount_percent']===50,'Past first payments keep their10 percent');
  $send($events[7]);$s=$bonus->summary($ids[0]);
  expect($s['qualified_count']===6&&$s['earned_discount_percent']===55,'Only the new confirmation earns5');
  expect($s['available_discount_percent']===20&&$s['carried_discount_percent']===35,'Old cap and amounts remain intact');
  expect($s['percent_per_friend']===5&&$s['new_award_monthly_cap_percent']===10,'New rule exposed separately');
  try{$policy->configure($admin,$before['version'],4,10);throw new RuntimeException('Expected stale policy');}
  catch(DomainException $e){expect($e->getMessage()==='stale_referral_bonus_policy','Concurrent setting change rejected');}
 });
 run('full refund and chargeback remove only qualifying payments, not other friend credits',function()use($send,$events,$bonus,$ids):void{
  $send(array_replace($events[6],['id'=>'refund-'.bin2hex(random_bytes(8)),'type'=>'refund','adjustmentId'=>'refund-6']));
  $send(array_replace($events[5],['id'=>'chargeback-'.bin2hex(random_bytes(8)),'type'=>'chargeback','adjustmentId'=>'chargeback-5','amountMinor'=>1]));
  expect($bonus->summary($ids[0])['earned_discount_percent']===35,'Three original credits and the new five-percent credit remain');
 });
 run('foreign entitlement evidence and blocked/unverified invited accounts cannot qualify',function()use($pdo,$events,$bonus,$ids):void{
  $pdo->prepare('UPDATE users SET status=? WHERE id=?')->execute(['disabled',$ids[2]]);
  expect($bonus->summary($ids[0])['earned_discount_percent']===25,'Blocked friend excluded');
  $pdo->prepare('UPDATE users SET status=? WHERE id=?')->execute(['active',$ids[2]]);
  $pdo->prepare('UPDATE user_email_security SET verified_at=NULL WHERE user_id=?')->execute([$ids[2]]);
  expect($bonus->summary($ids[0])['earned_discount_percent']===25,'Unverified friend excluded');
  $pdo->prepare('UPDATE user_email_security SET verified_at=UTC_TIMESTAMP(6) WHERE user_id=?')->execute([$ids[2]]);
  $pdo->prepare('UPDATE entitlement_ledger SET user_id=? WHERE id=(SELECT ledger_id FROM billing_payments WHERE provider=? AND provider_payment_id=?)')
   ->execute([$ids[1],'fixture',$events[2]['paymentId']]);
  expect($bonus->summary($ids[0])['earned_discount_percent']===25,'Payment needs matching account entitlement evidence');
 });
 run('friend carry has no twelve-month expiry and unused song capacity cannot raise its cap',static function():void{
  $s=ReferralBonusService::allocate(array_fill(0,30,'2020-01-01'),'2026-12-01');
  expect($s['earned_discount_percent']===300&&$s['available_discount_percent']===20&&$s['carried_discount_percent']===280,'No arbitrary expiry/cross-category borrowing');
  expect(count($s['schedule'])===15&&array_sum(array_column($s['schedule'],'percent'))===300,'Every percent retained');
 });
} finally {
 if($pdo->inTransaction())$pdo->rollBack();
 if($admin!==null){$pdo->prepare('DELETE FROM referral_bonus_policy WHERE configured_by_admin_id=?')->execute([$admin]);$pdo->prepare('DELETE FROM audit_log WHERE admin_id=?')->execute([$admin]);$pdo->prepare('DELETE FROM admins WHERE id=?')->execute([$admin]);}
 foreach($ids as $id){
  $pdo->prepare('DELETE FROM referrals WHERE referrer_user_id=? OR invited_user_id=?')->execute([$id,$id]);
  $pdo->prepare('DELETE FROM referral_codes WHERE user_id=?')->execute([$id]);
 }
 foreach($ids as $id){
  $pdo->prepare('DELETE a FROM billing_adjustments a JOIN billing_payments p ON p.id=a.payment_id JOIN subscriptions s ON s.id=p.subscription_id WHERE s.user_id=?')->execute([$id]);
  $pdo->prepare('DELETE p FROM billing_payments p JOIN subscriptions s ON s.id=p.subscription_id WHERE s.user_id=?')->execute([$id]);
  $pdo->prepare('DELETE e FROM billing_events e JOIN subscriptions s ON s.id=e.subscription_id WHERE s.user_id=?')->execute([$id]);
  $pdo->prepare('DELETE FROM subscriptions WHERE user_id=?')->execute([$id]);
 }
 foreach($ids as $id)$pdo->prepare('DELETE FROM entitlement_ledger WHERE user_id=?')->execute([$id]);
 foreach($ids as $id){$pdo->prepare('DELETE FROM user_email_security WHERE user_id=?')->execute([$id]);$pdo->prepare('DELETE FROM users WHERE id=?')->execute([$id]);}
}
fwrite(STDOUT,"Shared first-paid friend bonuses PASS; payment redemption and provider activation remain separate.\n");
