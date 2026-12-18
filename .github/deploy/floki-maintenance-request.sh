#!/bin/bash
set -Eeuo pipefail
umask 077
[[ "$(id -u)" == 0 ]]
# Release-readiness audit ONLY. No account, payment, config, trial or package writes.
php <<'PHP_AUDIT'
<?php
declare(strict_types=1);
ini_set('display_errors','0');ini_set('log_errors','0');
function report(string $check,array $values):void{echo json_encode(['check'=>$check]+$values,JSON_THROW_ON_ERROR),PHP_EOL;}
$pdo=null;
try {
 $app='/srv/celikom/app/staging-20261122';
 require $app.'/bootstrap.php';
 $config=require $app.'/config/app.php';
 foreach(['auth_enabled','entitlement_enabled','paid_entitlement_enabled','billing_views_enabled']as$name)
  report('live_feature',['name'=>$name,'enabled'=>(bool)($config[$name]??false)]);
 report('mail_ready',['ready'=>(new Celikom\Auth\EmailFlow(Celikom\Database\Connection::open($config),$config))->ready()]);
 $expected=json_decode('{"src/Application.php":"2fa6519f651f009798d1676a8ef2f5229a992645ea115c80a38c7a30a8940c56","src/Auth/AuthService.php":"e45a9c6f495b0b2812bc4b95bcc5e78b0e35933a6e62e7149fe377b7f1ea01f7","src/Auth/BearerAuthenticator.php":"4d03bff0c96068a68d6e85e64b2226d7f70db6b0bbd13af6bbff910181419b35","src/Auth/EmailFlow.php":"1985c584c7d76d0dba1dce21d771bf9b77f328f3c73c43f1069c2a619a1a3107","src/Entitlement/TrialService.php":"c01a79cde709a76adac9d17ff4604b0b8c897a80a28da7378f59b44c9ff75648","src/Entitlement/EntitlementService.php":"0c9a4a9048220cbf67c1f66842dde16c30cd06b4474458145d028f042fa993c3","src/Entitlement/AudioAccessService.php":"ee4bf374b50f641be556778c1693a127ab82d727954baa43204f7806d2e13f2f","src/Billing/PaidAccessService.php":"84ab4ff03cd5ddbd479baa63cb6ab1f46d0c5d9c2b372912e078e1d8d22a98ff","src/Billing/WebhookService.php":"b45476e90c281be7fb5879cae7de22d10ea871d1dc11a6d5b4d91b6aae463f9a","src/Http/AudioController.php":"813d52a38b1b1e231c6213f817f3b1f48779a1b867757d0c70695d13962bb4e6","src/Application/AudioTokenService.php":"ea51664794d3f887d176ae57e545c2fef51959b9ee476d38d8c9b89afe844a3e"}',true,512,JSON_THROW_ON_ERROR);
 foreach($expected as$name=>$hash)report('deployed_source',['file'=>$name,'matches_main'=>is_file($app.'/'.$name)&&hash_equals($hash,hash_file('sha256',$app.'/'.$name))]);
 $pdo=Celikom\Database\Connection::open($config);
 $pdo->exec('SET TRANSACTION READ ONLY');$pdo->beginTransaction();
 foreach(['billing_payments','account_trials']as$table){
  $q=$pdo->prepare('SELECT COUNT(*) FROM information_schema.tables WHERE table_schema=DATABASE() AND table_name=?');$q->execute([$table]);
  $exists=(int)$q->fetchColumn()===1;
  report('live_aggregate',['table'=>$table,'present'=>$exists,'rows'=>$exists?(int)$pdo->query('SELECT COUNT(*) FROM `'.$table.'`')->fetchColumn():null]);
 }
 $pdo->rollBack();
 report('W221_READONLY_LIVE_ACCESS_AUDIT',['complete'=>true,'db_read_only'=>true]);
} catch(Throwable $e){
 if($pdo instanceof PDO&&$pdo->inTransaction())$pdo->rollBack();
 report('W221_READONLY_LIVE_ACCESS_AUDIT',['complete'=>false,'exception'=>get_class($e)]);exit(1);
}
PHP_AUDIT
