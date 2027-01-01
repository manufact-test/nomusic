<?php

declare(strict_types=1);
require dirname(__DIR__).'/bootstrap.php';
use Celikom\Application;
use Celikom\Admin\AdminAuth;
use Celikom\Database\Connection;
use Celikom\Database\MigrationRunner;
use Celikom\ProductAnalytics\{ActivitySpool,Collector,Metrics,ArchiveStore,HourlyJob,AdminView};
function check(bool $ok,string $why): void{if(!$ok)throw new RuntimeException($why);}
function cleanup(string $p): void{foreach(scandir($p)?:[] as $n){if($n==='.'||$n==='..')continue;$f=$p.'/'.$n;if(is_dir($f)&&!is_link($f))cleanup($f);else unlink($f);}rmdir($p);}
$dir=sys_get_temp_dir().'/celikom-product-test-'.bin2hex(random_bytes(6));mkdir($dir,0700);
register_shutdown_function(static function()use($dir){cleanup($dir);});
$now=time();$hour=intdiv($now,3600)*3600;
$tasks=[];$config=require dirname(__DIR__).'/config/app.php';
$config['product_analytics_enabled']=true;$config['product_analytics_dir']=$dir;$config['product_analytics_download_log']=$dir.'/downloads.log';
$config['support_after_response']=static function(Closure $task)use(&$tasks){$tasks[]=$task;};
$win=['user-agent'=>'CELIKOM-WindowsCompanion/0.15'];$android=['user-agent'=>'Dalvik/2.1.0 (Linux; U; Android 13; test Build/ABC)'];$ext=['origin'=>'chrome-extension://'.str_repeat('a',32)];
check(ActivitySpool::platform($win)==='windows'&&ActivitySpool::platform($android)==='android'&&ActivitySpool::platform($ext)==='extension','three existing signals');
check(ActivitySpool::platform($win+$ext)==='unknown'&&ActivitySpool::platform(['user-agent'=>'Mozilla Android 13'])==='unknown','contradiction/browser unknown');
$off=$config;$off['product_analytics_enabled']=false;
check(ActivitySpool::observer($off,$win)===null&&!ActivitySpool::append($off,1,'windows',$now),'switch off');
$noScheduler=$config;unset($noScheduler['support_after_response']);check(ActivitySpool::observer($noScheduler,$win)===null,'no synchronous fallback');
check(!ActivitySpool::append($config,1,'windows',$now),'missing heartbeat circuit open');
file_put_contents($dir.'/heartbeat','{}');touch($dir.'/heartbeat',$now-10801);check(!ActivitySpool::append($config,1,'windows',$now),'stale heartbeat');touch($dir.'/heartbeat',$now);
$observer=ActivitySpool::observer($config,$win+['authorization'=>'Bearer secret','cookie'=>'email=private@example.invalid']);$observer(321);
check(count($tasks)===1&&!glob($dir.'/activity-*.queue'),'no pre-response disk work');$tasks[0]();$tasks=[];
$q=$dir.'/activity-'.gmdate('YmdH',$now).'.queue';check(file_get_contents($q)==="321 windows\n",'only ID and enum');
$lock=fopen($q,'ab');flock($lock,LOCK_EX);check(!ActivitySpool::append($config,321,'windows',$now),'contended lock does not wait');flock($lock,LOCK_UN);fclose($lock);unlink($q);
$record="$now.000|android_site|200|1234|1234|OK\n";
check(Collector::downloadLine($record)===[Metrics::date($now),'android_site'],'full delivery');
foreach(["$now|android_site|206|1234|1234|OK\n","$now|android_site|200|100|1234|OK\n","$now|android_site|200|1234|1234|\n","$now|android_site|200|1234|1234|-\n","$now|android_site|404|100|100|OK\n"] as $line)check(Collector::downloadLine($line)===null,'not completed full transfer');
try{Collector::downloadLine("raw email and url\n");throw new LogicException('invalid format accepted');}catch(RuntimeException){}
echo "PASS bounded privacy-safe after-response spool and download contract\n";
if(!$config['db_name']){if(getenv('CI'))throw new RuntimeException('require disposable DB');exit(0);}
check(str_starts_with($config['db_name'],'celikom_test'),'disposable DB only');
$pdo=Connection::open($config);$runner=new MigrationRunner($pdo,dirname(__DIR__).'/migrations');$runner->run();check($runner->run()===[],'migration idempotent');
$config['auth_enabled']=true;$config['admin_enabled']=true;$config['environment']='test';$config['entitlement_enabled']=false;
$email='pa-'.bin2hex(random_bytes(5)).'@example.invalid';$pass='synthetic password fixture';
$pdo->prepare('INSERT INTO users(email,password_hash) VALUES(?,?)')->execute([$email,password_hash($pass,PASSWORD_DEFAULT)]);$user=(int)$pdo->lastInsertId();
$pdo->prepare('INSERT INTO user_email_security(user_id,verified_at) VALUES(?,UTC_TIMESTAMP())')->execute([$user]);
$app=new Application($config);
$loginBody=json_encode(['email'=>$email,'password'=>$pass,'installation_id'=>'8de936d6-2af5-4ca7-973f-24cb5d355111'],JSON_THROW_ON_ERROR);
$headers=$win+['content-type'=>'application/json'];
$r=$app->handle('POST','/api/v1/auth/login',[],$headers,$loginBody);
check($r->status===200&&count($tasks)===1,'existing successful login schedules one job');
check(!glob($dir.'/activity-*.queue'),'no synchronous write');$tasks[0]();$tasks=[];check(str_contains(file_get_contents($q),$user.' windows'),'actual authenticated ID');
$session=json_decode($r->body,true);$r=$app->handle('POST','/api/v1/auth/activate',[],$ext+['content-type'=>'application/json','authorization'=>'Bearer '.$session['access_token']],'{}');
check($r->status===200&&count($tasks)===1,'existing activation schedules one');$tasks[0]();$tasks=[];
$bad=$app->handle('POST','/api/v1/auth/login',[],$headers,str_replace($pass,'wrong password',$loginBody));check($bad->status===401&&count($tasks)===0,'rejected credentials not observed');
$disabled=$config;$disabled['product_analytics_enabled']=false;check((new Application($disabled))->handle('POST','/api/v1/auth/login',[],$headers,$loginBody)->status===200&&count($tasks)===0,'OFF same login');
$throw=$config;$throw['support_after_response']=static function(){throw new RuntimeException('optional scheduler');};check((new Application($throw))->handle('POST','/api/v1/auth/login',[],$headers,$loginBody)->status===200,'optional scheduler failure does not alter login');
// 10,000 accounts, duplicate refresh contacts and mixed platforms, no real records touched.
$oldHour=$hour-3600;$day=Metrics::date($oldHour);$oldQ=$dir.'/activity-'.gmdate('YmdH',$oldHour).'.queue';
$fp=fopen($oldQ,'wb');for($i=100000;$i<110000;++$i){fwrite($fp,"$i windows\n$i windows\n");if($i%2===0)fwrite($fp,"$i android\n");}fclose($fp);
$fixture=file_get_contents($oldQ);$start=microtime(true);$collector=new Collector($pdo);check($collector->activity($dir,$hour),'batch ingest');$metrics=new Metrics($pdo);$m=$metrics->range($day,$day);
check($m['accounts']===10000&&$m['platforms']['windows']===10000&&$m['platforms']['android']===5000&&$m['multiple']===5000,'distinct and multi-platform');
check($metrics->daily($day,$day)[$day]===$m,'cached daily aggregation matches exact range');
file_put_contents($oldQ,$fixture);check($collector->activity($dir,$hour)&&$metrics->range($day,$day)===$m,'replayed spool idempotent');
echo 'PASS 10,000 account batch + replay + period counts in '.round(microtime(true)-$start,3)." seconds\n";
file_put_contents($config['product_analytics_download_log'],$record."$now|android_site|206|1234|1234|OK\n");check($collector->downloads($config['product_analytics_download_log']),'download ingest');check($collector->downloads($config['product_analytics_download_log']),'replay');
rename($config['product_analytics_download_log'],$config['product_analytics_download_log'].'.1');file_put_contents($config['product_analytics_download_log'],"$now|windows_site|200|1234|1234|OK\n");check($collector->downloads($config['product_analytics_download_log']),'rotation');
$d=$metrics->range(Metrics::date($now),Metrics::date($now))['downloads'];check($d['android_site']===1&&$d['windows_site']===1,'exact cursor counts');
// A complete historical month, intentionally separate from live fixtures.
$oldMonth='2024-01';$pdo->prepare("INSERT INTO product_activity_days VALUES('2024-01-03',?,'windows',?),('2024-01-04',?,'android',?)")->execute([$user,1704240000,$user,1704326400]);
$archive=new ArchiveStore($pdo,$dir);$archive->create($oldMonth,1704067200,$now);check($archive->manifest($oldMonth)!==null,'verified export');
$accounts=$archive->file($oldMonth,'accounts');check($accounts!==null&&str_contains(file_get_contents($accounts),"$user,2,1,1,0,0,")&&!str_contains(file_get_contents($accounts),$email),'compact account archive no email');
$csv=file_get_contents($accounts);file_put_contents($accounts,$csv.'corrupt');$archive->prune('2024-03-01');check(count($metrics->account($user,'2024-01-01','2024-01-31'))===2,'corrupt archive never pruned');file_put_contents($accounts,$csv);$archive->prune('2024-03-01');check(!$metrics->account($user,'2024-01-01','2024-01-31'),'verified archive pruned');
check((new HourlyJob($pdo,$config))->run($now),'hourly snapshot');
$view=new AdminView($pdo,$config);check($view->lookup($email)===$user&&str_contains($view->render(['activity_account'=>(string)$user],['csrf'=>str_repeat('a',64)]),'Использование CELIKOM'),'account lookup and view');
check($app->handle('GET','/admin/analytics/archive',['month'=>$oldMonth,'kind'=>'accounts'])->status===303,'unauthenticated cannot export');
foreach(['owner','moderator','viewer'] as $role){
    $name='pa-'.$role.'-'.bin2hex(random_bytes(3));$pdo->prepare('INSERT INTO admins(login,password_hash,role) VALUES(?,?,?)')->execute([$name,password_hash($pass,PASSWORD_DEFAULT),$role]);
    $login=(new AdminAuth($pdo))->login($name,$pass,'127.0.0.'.$user);check($login!==null,'admin login fixture');
    $cookie=['cookie'=>AdminAuth::COOKIE.'='.$login['token']];$r=$app->handle('GET','/admin/analytics/archive',['month'=>$oldMonth,'kind'=>'accounts'],$cookie);
    check($r->status===($role==='viewer'?403:200),'role boundary '.$role);
    if($role!=='viewer'){ob_start();$r->emitBody();$body=ob_get_clean();check($body===$csv,'exact archive bytes');check($app->handle('GET','/admin',['tab'=>'overview'],$cookie)->status===200,'actual admin entry');}
    check($app->handle('POST','/admin/analytics/account',[],$cookie+['content-type'=>'application/x-www-form-urlencoded'],'account='.$email)->status===403,'CSRF/role fence');
}
echo "PASS auth regression, hourly aggregation, archives, verified retention and admin security\n";
