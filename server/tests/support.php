<?php
declare(strict_types=1);
require __DIR__.'/smoke.php';
use Celikom\Database\Connection;
use Celikom\Database\MigrationRunner;
use Celikom\Support\SupportService;
use Celikom\Support\SupportAdminView;
use Celikom\Admin\AdminPanel;
use Celikom\Admin\AdminAuth;
use Celikom\Storage\LocalStorageAdapter;
$config=require dirname(__DIR__).'/config/app.php';
if(!str_starts_with($config['db_name'],'celikom_test'))throw new RuntimeException('disposable_support_only');
$pdo=Connection::open($config);(new MigrationRunner($pdo,dirname(__DIR__).'/migrations'))->run();
$users=[];$admins=[];$sent=[];
$uuid=static function():string{$h=bin2hex(random_bytes(16));return substr($h,0,8).'-'.substr($h,8,4).'-4'.substr($h,13,3).'-8'.substr($h,17,3).'-'.substr($h,20);};
$user=static function()use($pdo,&$users):int{$pdo->prepare('INSERT INTO users(email,password_hash) VALUES (?,?)')->execute(['support-'.bin2hex(random_bytes(8)).'@example.invalid','fixture']);$id=(int)$pdo->lastInsertId();$users[]=$id;return $id;};
$admin=static function(string $role)use($pdo,&$admins):int{$pdo->prepare('INSERT INTO admins(login,password_hash,role) VALUES (?,?,?)')->execute(['support-'.bin2hex(random_bytes(8)),'fixture',$role]);$id=(int)$pdo->lastInsertId();$admins[]=$id;return $id;};
$config['environment']='test';$config['mail_from']='support@example.invalid';$config['mail_test_sink']=static function($to,$message,$purpose)use(&$sent):void{$sent[]=[$to,$message,$purpose];};
$service=new SupportService($pdo,$config);
$config['auth_enabled']=true;
run('Support API requires customer session',function()use($config):void{expect((new \Celikom\Application($config))->handle('GET','/api/v1/support')->status===401,'anonymous inbox forbidden');});
try{
 run('Support inbox persists, retries once, isolates account and limits volume atomically',function()use($service,$user,$uuid,&$sent,$pdo):void{
  $u=$user();$other=$user();$key=$uuid();$id=$service->create($u,'Не воспроизводится песня',$key);
  expect($service->create($u,'Не воспроизводится песня',$key)===$id,'replay returns original');expect(count($sent)===1,'one notification');expect($sent[0][0]==='support@example.invalid','configured OTP sender receives copy');
  try{$service->create($u,'Другое сообщение',$key);throw new RuntimeException('changed_replay_accepted');}catch(InvalidArgumentException){}
  expect(count($service->listForUser($other))===0,'other inbox empty');
  try{$service->thread($id,$other);throw new RuntimeException('cross_account_read');}catch(DomainException $e){expect($e->getMessage()==='not_found','conceal ticket');}
  for($i=0;$i<4;$i++)$service->create($u,'Ещё одно обращение '.$i,$uuid());
  try{$service->create($u,'Шестое обращение',$uuid());throw new RuntimeException('rate_limit_missing');}catch(DomainException $e){expect($e->getMessage()==='rate_limited','hourly cap');}
  expect((int)$pdo->query('SELECT COUNT(*) FROM support_tickets WHERE user_id='.$u)->fetchColumn()===5,'no partial sixth ticket');
 });
 run('Support admin reply is idempotent, escaped, audited and cannot be sent by viewer',function()use($service,$user,$admin,$uuid,$pdo,&$sent):void{
  $u=$user();$owner=$admin('owner');$viewer=$admin('viewer');$id=$service->create($u,'Тестовое обращение',$uuid());$key=$uuid();$before=count($sent);
  try{$service->reply($viewer,$id,'Ответ наблюдателя',$key);throw new RuntimeException('viewer_reply');}catch(DomainException $e){expect($e->getMessage()==='forbidden','viewer forbidden');}
  $service->reply($owner,$id,'Ответ <script>alert(1)</script>',$key);$service->reply($owner,$id,'Ответ <script>alert(1)</script>',$key);
  expect(count($sent)===$before+1,'one reply email');expect($service->thread($id,$u)['status']==='closed','reply visible');
  expect((int)$pdo->query("SELECT COUNT(*) FROM audit_log WHERE entity_type='support_ticket' AND entity_id=$id AND action='support_reply'")->fetchColumn()===1,'one audit');
  $html=(new SupportAdminView($pdo))->render(str_repeat('a',64),$id);expect(str_contains($html,'&lt;script&gt;')&&!str_contains($html,'<script>alert'),'stored HTML escaped');
  $token=bin2hex(random_bytes(32));$csrf=AdminAuth::csrfForToken($token);$pdo->prepare('INSERT INTO admin_sessions(token_hash,admin_id,csrf_hash,expires_at) VALUES (?,?,?,UTC_TIMESTAMP()+INTERVAL 1 HOUR)')->execute([hash('sha256',$token),$owner,hash('sha256',$csrf)]);
  $panel=new AdminPanel($pdo,new LocalStorageAdapter('/tmp/celikom-support-tests'),false,false,[]);
  $headers=['cookie'=>AdminAuth::COOKIE.'='.$token,'content-type'=>'application/x-www-form-urlencoded'];
  expect($panel->handle('POST','/admin/support/reply',[],$headers,http_build_query(['ticket'=>$id,'message'=>'Ответ без CSRF','request_key'=>$uuid()]))->status===403,'CSRF enforced');
  for($i=0;$i<5;$i++)$service->reply($owner,$id,'Дополнительный ответ '.$i,$uuid());
  expect($service->thread($id,$u)['has_more'],'message history paginated');expect($service->thread($id,$u,2)['messages'][0]['author']==='user','original request remains available');
  $service->close($owner,$id);expect($service->thread($id,$u)['status']==='closed','closed status');
 });
 run('Support groups accounts and bounds ticket history, closing only the answered request',function()use($service,$user,$admin,$uuid,$pdo):void{
  $u=$user();$owner=$admin('owner');$first=$service->create($u,'Первое сообщение',$uuid());$second=$service->create($u,'Новое сообщение',$uuid());
  $service->reply($owner,$first,'Ответ на первое',$uuid());
  expect($service->thread($first,$u)['status']==='closed','reply closes first');expect($service->thread($second,$u)['status']==='open','new request stays open');
  $view=new SupportAdminView($pdo);$list=$view->render(str_repeat('a',64),0);expect(substr_count($list,'account='.$u.'"')===1,'one row per account');
  $detail=$view->render(str_repeat('a',64),0,1,1,$u);expect(str_contains($detail,'Новое')&&str_contains($detail,'Закрыто'),'both statuses');
  $closed=$view->render(str_repeat('a',64),$first);expect(!str_contains($closed,'/admin/support/close')&&!str_contains($closed,'/admin/support/reply'),'closed has no action forms');
  // Older history is seeded only in the disposable DB to test page boundaries.
  for($i=0;$i<12;$i++)$pdo->prepare('INSERT INTO support_tickets(user_id,request_key) VALUES (?,?)')->execute([$u,$uuid()]);
  $page=$view->render(str_repeat('a',64),0,1,1,$u);expect(substr_count($page,'>Посмотреть</a>')===10&&str_contains($page,'page=2'),'bounded first page');
  $page=$view->render(str_repeat('a',64),0,2,1,$u);expect(substr_count($page,'>Посмотреть</a>')===4&&!str_contains($page,'page=3'),'bounded last page');
 });
 run('Support saves and responds before deferred SMTP, with no duplicate scheduling',function()use($config,$pdo,$user,$uuid):void{
  $tasks=[];$calls=0;$deferred=$config;
  $deferred['support_after_response']=static function(Closure $task)use(&$tasks):void{$tasks[]=$task;};
  $deferred['mail_test_sink']=static function($to,$body)use(&$calls):void{$calls++;expect(str_contains($body,'С уважением, команда CELIKOM'),'mail signature');expect(!str_contains($body,'Открыть переписку'),'no technical footer');};
  $s=new SupportService($pdo,$deferred);$u=$user();$key=$uuid();$id=$s->create($u,'Проверка быстрой отправки',$key);
  expect($id>0&&$calls===0&&count($tasks)===1,'committed before mail');
  $s->create($u,'Проверка быстрой отправки',$key);expect(count($tasks)===1,'retry does not schedule duplicate');
  $tasks[0]();$tasks[0]();expect($calls===1,'one mail claim');
 });
 run('Support mail failure does not lose ticket or resend ambiguous SMTP delivery',function()use($config,$pdo,$user,$uuid):void{
  $calls=0;$bad=$config;$bad['mail_test_sink']=static function()use(&$calls):void{$calls++;throw new RuntimeException('isolated_failure');};$s=new SupportService($pdo,$bad);$u=$user();$key=$uuid();$id=$s->create($u,'Почта недоступна',$key);expect($id>0,'ticket committed');$s->create($u,'Почта недоступна',$key);expect($calls===1,'no auto resend');
  expect($pdo->query('SELECT delivery FROM support_messages WHERE ticket_id='.$id)->fetchColumn()==='unknown','delivery uncertainty explicit');
 });
 run('Windows diagnostic snapshots accompany general and song cases privately, sanitized and RBAC guarded',function()use($service,$user,$admin,$uuid,$pdo):void{
  $u=$user();$owner=$admin('owner');$viewer=$admin('viewer');$key=$uuid();
  $diagnostics=['platform'=>'windows','appVersion'=>'0.24.18','nativeModuleVersion'=>'0.24.18',
    'yandexVersion'=>'5.126.1.0','integration'=>'ACTIVE','bridgeStarted'=>true,
    'enabled'=>true,'nativeMatchesApplication'=>true,'lastTrackId'=>'12345',
    'accessToken'=>'SECRET','password'=>'SECRET','email'=>'leak@example.invalid',
    'events'=>[
      ['code'=>'PLAYER_NET_HTTP_FORBIDDEN','ageSeconds'=>27,'resourceId'=>'739209',
       'url'=>'https://example.invalid?token=SECRET','authorization'=>'SECRET'],
      ['code'=>'PLAYER_URL_QUERY_CHANGED','ageSeconds'=>8,'resourceId'=>'739209'],
      ['code'=>'GARBAGE','ageSeconds'=>2,'error'=>'SECRET'],
      ['code'=>'PLAYER_NET_REQUEST','ageSeconds'=>1000,'token'=>'SECRET'],
    ]];
  $diagnostics['schemaVersion']=2;
  $diagnostics['yandexVersion']='5.133.2.858726efdc041e764f22fd8895e6e5b1e40b0e1b';
  $diagnostics['nativeDecoderPropertiesObserved']=true;
  $diagnostics['nativeDecoderUrlPropertyObserved']=false;
  $diagnostics['history']=[['code'=>'LOGIN_TIMEOUT','ageSeconds'=>172800]];
  $diagnostics['updates']=['celikom'=>['state'=>'Failed','targetVersion'=>'0.24.99','lastError'=>'DOWNLOAD_FAILED'],
   'yandex'=>['state'=>'failed','reasonCode'=>'RUNTIME_CONTRACT_CHANGED']];
  $id=$service->create($u,'Периодически прерывается звук',$key,null,$diagnostics);
  expect($service->create($u,'Периодически прерывается звук',$key,null,$diagnostics)===$id,
    'same request key, same private diagnostic replays without duplicates');
  expect($service->thread($id,$u)['report']===null,
    'private general diagnostic absent from customer support thread');
  $internal=$service->thread($id);
  expect($internal['kind']==='general'&&count($internal['report']['diagnostics']['events'])===2,
    'two recent allowlisted events, ordinary reply path maintained');
  $saved=$internal['report']['diagnostics'];
  expect($saved['yandexVersion']===$diagnostics['yandexVersion']&&$saved['nativeDecoderPropertiesObserved']===true&&
    $saved['nativeDecoderUrlPropertyObserved']===false&&$saved['history'][0]['ageSeconds']===172800&&
    $saved['updates']['celikom']['lastError']==='DOWNLOAD_FAILED','new Windows fields survive persistence');
  expect(!str_contains(json_encode($internal),'SECRET')&&
    !str_contains(json_encode($internal),'leak@example.invalid'),
    'server strips token, URL, arbitrary email and unsupported properties');
  $html=(new SupportAdminView($pdo))->render(str_repeat('a',64),$id);
  expect(str_contains($html,'Техническая диагностика Windows')&&
    str_contains($html,'Скачать диагностику JSON')&&str_contains($html,'PLAYER_NET_HTTP_FORBIDDEN'),
    'administrator can view general report without contaminating message text');
  $email=$pdo->prepare('SELECT body FROM support_messages WHERE ticket_id=? ORDER BY id LIMIT 1');
  $email->execute([$id]);
  expect($email->fetchColumn()==='Периодически прерывается звук',
    'only clean customer text persists as mail body');
  try{$service->create($u,'Периодически прерывается звук',$key,null,
      array_replace($diagnostics,['enabled'=>false]));throw new RuntimeException('changed_payload_retry');}
  catch(InvalidArgumentException){}
  $song=['category'=>'audio_issue','track'=>['id'=>'12345','title'=>'Название песни','artist'=>'Исполнитель','album'=>''],
    'version'=>'0.24.18','diagnostics'=>['enabled'=>true,'bridgeReady'=>true,'windows'=>$diagnostics]];
  $songId=$service->create($u,'Проблема с песней',$uuid(),$song);
  $songReport=$service->thread($songId)['report'];
  expect(($songReport['diagnostics']['windows']['events'][0]['code']??null)==='PLAYER_NET_HTTP_FORBIDDEN',
    'song report preserves Windows event trace in existing typed song diagnostics');
  expect($songReport['track']['title']==='Название песни'&&$songReport['diagnostics']['windows']['yandexVersion']===$diagnostics['yandexVersion'],'song metadata and new diagnostics survive storage');
  expect(!str_contains(json_encode($songReport),'SECRET'),
    'song diagnostics independently sanitized server-side');
  $panel=new AdminPanel($pdo,new LocalStorageAdapter('/tmp/celikom-support-tests'),false,false,[]);
  $auth=static function(int $adminId)use($pdo):array{
    $token=bin2hex(random_bytes(32));$csrf=AdminAuth::csrfForToken($token);
    $pdo->prepare('INSERT INTO admin_sessions(token_hash,admin_id,csrf_hash,expires_at) VALUES (?,?,?,UTC_TIMESTAMP()+INTERVAL 1 HOUR)')
      ->execute([hash('sha256',$token),$adminId,hash('sha256',$csrf)]);
    return ['cookie'=>AdminAuth::COOKIE.'='.$token];
  };
  $ownerAuth=$auth($owner);$viewerAuth=$auth($viewer);
  $url='/admin/support/diagnostics';$query=['ticket'=>(string)$id];
  $download=$panel->handle('GET',$url,$query,$ownerAuth,'');
  expect($download->status===200&&str_contains($download->body,'PLAYER_NET_HTTP_FORBIDDEN'),
    'private general diagnostic downloadable by owner');
  expect(!str_contains($download->body,'SECRET')&&
    str_contains($download->headers['Content-Disposition']??'','attachment'),
    'JSON remains secret-free and uses attachment policy');
  expect($panel->handle('GET',$url,$query,$viewerAuth,'')->status===403,
    'viewer prohibited from downloading user diagnostics');
  expect($panel->handle('GET',$url,$query,[],'')->status===303,
    'anonymous user requires login for diagnostic export');
  $songFile=$panel->handle('GET',$url,['ticket'=>(string)$songId],$ownerAuth,'');
  expect($songFile->status===200&&str_contains($songFile->body,'PLAYER_NET_HTTP_FORBIDDEN'),
    'song diagnostic remains downloadable');
 });
 run('Song support is separate, sanitized, deduplicated, resolvable without email and cannot close general correspondence',function()use($service,$user,$admin,$uuid,$pdo,&$sent):void{
  $u=$user();$owner=$admin('owner');$viewer=$admin('viewer');$before=count($sent);
  $report=['category'=>'audio_issue','track'=>['id'=>'50163040','artist'=>'SLIMUS','title'=>'<script>song</script>','album'=>'Album','access_token'=>'SECRET'],'version'=>'0.4.41','diagnostics'=>['phase'=>'READY','enabled'=>true,'bridgeHealthy'=>true,'replacementError'=>'api_unavailable','network'=>[['endpoint'=>'config','httpStatus'=>504,'result'=>'api_response_error','elapsedMs'=>10000,'authorization'=>'SECRET']],'token'=>'SECRET','recentLog'=>['SECRET'],'source'=>'https://private.example/SECRET']];
  $id=$service->create($u,'',$uuid(),$report);expect(count($sent)===$before,'Song report sends no email');
  expect($service->create($u,'',$uuid(),$report)===$id,'Same open song/category/comment deduplicates across request keys');
  $thread=$service->thread($id,$u);expect($thread['kind']==='song','Typed report');expect(!str_contains(json_encode($thread),'SECRET'),'Unknown diagnostic keys never stored or returned');
  $service->deliver((int)$pdo->query('SELECT id FROM support_messages WHERE ticket_id='.$id)->fetchColumn());expect(count($sent)===$before,'Song message cannot be delivered later');
  $general=$service->create($u,'Обычное сообщение',$uuid());expect(count($sent)===$before+1,'General email notification preserved');
  $view=new SupportAdminView($pdo);$account=$view->render(str_repeat('a',64),0,1,1,$u,'song');expect(str_contains($account,'Обычные обращения')&&str_contains($account,'Проблемы с песнями'),'Two account sections');expect(str_contains($account,'ticket='.$id.'"')&&!str_contains($account,'ticket='.$general.'"'),'Song list excludes general conversations');
  $all=$view->render(str_repeat('a',64),0,1,1,$u);
  expect(str_contains($all,'support_kind=all" aria-current="page"'),'All tab is active by default');
  expect(str_contains($all,'ticket='.$id.'"')&&str_contains($all,'ticket='.$general.'"'),'All includes both song and general tickets');
  expect(str_contains($all,'Проблема с песней')&&str_contains($all,'Обычное обращение'),'All labels each ticket kind');
  expect(str_contains($all,'Новых: 2 · Всего: 2'),'All counts both pending kinds');
  expect(strpos($all,'ticket='.$general.'"')<strpos($all,'ticket='.$id.'"'),'Pending All list sorts by latest ID');
  $ordinary=$view->render(str_repeat('a',64),0,1,1,$u,'general');
  expect(str_contains($ordinary,'ticket='.$general.'"')&&!str_contains($ordinary,'ticket='.$id.'"'),'General tab excludes song ticket');
  $html=$view->render(str_repeat('a',64),$id);expect(str_contains($html,'&lt;script&gt;song')&&!str_contains($html,'<script>song'),'Metadata escaped');expect(str_contains($html,'resolve-song')&&!str_contains($html,'support/reply'),'Song has resolution, no mandatory reply');expect(str_contains($html,'Скачать диагностику JSON'),'Download link available in song ticket');
  $list=$view->render(str_repeat('a',64),0);
  expect(str_contains($list,'<th>Обращения</th>')&&!str_contains($list,'<th>Песни'),'Single total column');
  expect(str_contains($list,'class="support-unhandled"'),'Open account highlighted');
  $inside=$view->render(str_repeat('a',64),0,1,1,$u,'song');
  expect(str_contains($inside,'>Обычные обращения</a>')&&str_contains($inside,'>Проблемы с песнями</a>'),'Labels without counters');
  expect(str_contains($inside,'has-unhandled')&&str_contains($inside,'Новых: 1 · Всего: 1'),'Pending indicator and separate counts');
  try{$service->resolveSong($viewer,$id);throw new RuntimeException('viewer_resolved');}catch(DomainException $e){expect($e->getMessage()==='forbidden','Viewer denied');}
  try{$service->resolveSong($owner,$general);throw new RuntimeException('general_closed_without_reply');}catch(DomainException){}
  $service->resolveSong($owner,$id);$service->resolveSong($owner,$id);expect($service->thread($id,$u)['status']==='closed','Report resolved');expect($service->thread($general,$u)['status']==='open','Ordinary reply still required');expect(count($sent)===$before+1,'Resolution sends no email');
  expect((int)$pdo->query("SELECT COUNT(*) FROM audit_log WHERE entity_type='support_ticket' AND entity_id=$id AND action='support_close'")->fetchColumn()===1,'Resolution audit idempotent');
  try{\Celikom\Support\SongReport::normalize(['category'=>[]]);throw new RuntimeException('bad_report_accepted');}catch(InvalidArgumentException){}
  // New report with its own trace must not be lost in the old same-song dedupe.
  $withTrace=$report;
  $withTrace['diagnostics']['trace']=[
    ['event'=>'replacement_recovery','ageMs'=>50,'reason'=>'alignment_unstable','driftMs'=>210,'token'=>'SECRET'],
    ['event'=>'backend_http','endpoint'=>'resolve','httpCode'=>200,'elapsedMs'=>83,'authorization'=>'SECRET'],
    ['event'=>'not_whitelisted','reason'=>'ignored'],
  ];
  $second=$service->create($u,'',$uuid(),$withTrace);
  expect($second!==$id,'Repeated song problem with diagnostic trace gets separate ticket');
  $trace=$service->thread($second,$u)['report']['diagnostics']['trace'];
  expect(count($trace)===2,'Only recognized bounded events persist');
  expect(!str_contains(json_encode($trace),'SECRET'),'Trace strips private values');
  $panel=new AdminPanel($pdo,new LocalStorageAdapter('/tmp/celikom-support-tests'),false,false,[]);
  $adminCookie=static function(int $id)use($pdo):array{
   $token=bin2hex(random_bytes(32));$csrf=AdminAuth::csrfForToken($token);
   $pdo->prepare('INSERT INTO admin_sessions(token_hash,admin_id,csrf_hash,expires_at) VALUES (?,?,?,UTC_TIMESTAMP()+INTERVAL 1 HOUR)')->execute([hash('sha256',$token),$id,hash('sha256',$csrf)]);
   return ['cookie'=>AdminAuth::COOKIE.'='.$token];
  };
  $ownerHeaders=$adminCookie($owner);$viewerHeaders=$adminCookie($viewer);

  $open=(int)$pdo->query("SELECT COUNT(*) FROM support_tickets WHERE status='open'")->fetchColumn();
  $page=$panel->handle('GET','/admin',['tab'=>'support','account'=>(string)$u],$ownerHeaders,'');
  expect($page->status===200&&str_contains($page->body,'support_kind=all" aria-current="page"'),'Admin defaults to All');
  expect(str_contains($page->body,'>Техподдержка<span class="nav-count" aria-label="Новых: '.$open.'">'.$open.'</span>'),'Support top nav shows open ticket total');

  $url='/admin/support/diagnostics';$query=['ticket'=>(string)$second];
  $file=$panel->handle('GET',$url,$query,$ownerHeaders,'');
  expect($file->status===200&&str_contains($file->headers['Content-Disposition']??'','attachment'),'Admin downloads JSON attachment');
  $download=json_decode($file->body,true);
  expect(($download['report']['diagnostics']['trace'][0]['reason']??'')==='alignment_unstable','Downloaded file contains useful event codes');
  expect(!str_contains($file->body,'SECRET'),'Admin download contains no secret fields');
  expect($panel->handle('GET',$url,$query,[],'')->status===303,'Anonymous download requires login');
  expect($panel->handle('GET',$url,$query,$viewerHeaders,'')->status===403,'Viewer cannot download diagnostic');
  expect($panel->handle('GET',$url,['ticket'=>(string)$general],$ownerHeaders,'')->status===404,'General tickets cannot be downloaded as song diagnostics');
 });
 run('Support client provenance for all platforms, general diagnostics and cross-platform deduplication',function()use($service,$user,$uuid,$pdo):void{
  foreach(['extension'=>'0.4.117','android'=>'100.24','windows'=>'0.24.96'] as $platform=>$version){
   $u=$user();$client=['platform'=>$platform,'version'=>$version,'password'=>'SECRET'];
   $id=$service->create($u,'Общее сообщение',$uuid(),null,null,$client);
   expect($service->thread($id)['report']['client']===['platform'=>$platform,'version'=>$version],'general source persisted');
   expect($service->thread($id,$u)['report']===null,'general technical envelope remains private');
   $report=['category'=>'audio_issue','version'=>$version,'track'=>['id'=>'12345'],'diagnostics'=>['paused'=>true]];
   $song=$service->create($u,'Сбой песни',$uuid(),$report,null,$client);
   $view=new SupportAdminView($pdo);$card=$view->render(str_repeat('a',64),$song);
   expect(str_contains($card,\Celikom\Support\SupportClient::LABELS[$platform])&&str_contains($card,$version)&&!str_contains($card,'Версия расширения:'),'correct admin application/version');
   $list=$view->render(str_repeat('a',64),0,1,1,$u);
   expect(str_contains($list,'Приложение и версия')&&str_contains($list,$version),'source in ticket list');
  }
  $u=$user();$body=['category'=>'audio_issue','version'=>'1.2.3','track'=>['id'=>'12345'],'diagnostics'=>[]];
  $a=$service->create($u,'Одинаковый симптом',$uuid(),$body,null,['platform'=>'android','version'=>'1.2.3']);
  $b=$service->create($u,'Одинаковый симптом',$uuid(),$body,null,['platform'=>'extension','version'=>'1.2.3']);
  expect($a!==$b,'different clients are never merged');
  $u=$user();$key=$uuid();$diag=['schema_version'=>1,'platform'=>'chromium','version'=>'0.4.117','diagnostics'=>['paused'=>true,'password'=>'SECRET']];
  $id=$service->create($u,'Из расширения',$key,null,null,['platform'=>'extension','version'=>'0.4.117'],$diag);
  expect(($service->thread($id)['report']['diagnostics']['paused']??null)===true,'extension general diagnostics accepted');
  expect(!str_contains(json_encode($service->thread($id)),'SECRET'),'no arbitrary sensitive metadata persisted');
  expect($service->create($u,'Из расширения',$key,null,null,['platform'=>'extension','version'=>'0.4.117'],$diag)===$id,'metadata replay idempotent');
  try{$service->create($u,'Из расширения',$key,null,null,['platform'=>'android','version'=>'100.24']);throw new RuntimeException('source replay changed');}catch(InvalidArgumentException){}
  foreach([['platform'=>[],'version'=>'1.2.3'],['platform'=>'ios','version'=>'1.2.3'],['platform'=>'android','version'=>'<script>']] as $invalid){
   try{\Celikom\Support\SupportClient::normalize($invalid);throw new RuntimeException('invalid source accepted');}catch(InvalidArgumentException){}
  }
  $u=$user();$unknown=$service->create($u,'Старая заявка',$uuid());
  expect(str_contains((new SupportAdminView($pdo))->render(str_repeat('a',64),$unknown),'Источник не указан'),'historical unknown is explicit');
  $key=$uuid();$windows=['platform'=>'windows','appVersion'=>'0.24.18'];$old=$service->create($u,'Старый Windows',$key,null,$windows);
  $stored=$service->thread($old)['report'];unset($stored['client']);$pdo->prepare('UPDATE support_tickets SET report_json=? WHERE id=?')->execute([json_encode($stored),$old]);
  expect($service->create($u,'Старый Windows',$key,null,$windows)===$old,'legacy stored Windows retry remains compatible');
 });
 run('Support HTTP API accepts client identity and old/new general diagnostic envelopes',function()use($config,$pdo,$user,$uuid,$service):void{
  $u=$user();$pdo->prepare('INSERT INTO user_email_security(user_id,verified_at) VALUES (?,UTC_TIMESTAMP(6))')->execute([$u]);
  $pdo->prepare('INSERT INTO user_devices(user_id,installation_id) VALUES (?,?)')->execute([$u,$uuid()]);$device=(int)$pdo->lastInsertId();$token=bin2hex(random_bytes(32));
  $pdo->prepare('INSERT INTO user_sessions(user_id,device_id,access_hash,refresh_hash,access_expires_at,refresh_expires_at) VALUES (?,?,?,?,UTC_TIMESTAMP()+INTERVAL 1 HOUR,UTC_TIMESTAMP()+INTERVAL 1 DAY)')->execute([$u,$device,hash('sha256',$token),hash('sha256',random_bytes(32))]);
  $app=new \Celikom\Application($config);$headers=['authorization'=>'Bearer '.$token,'content-type'=>'application/json'];
  foreach(['extension'=>'0.4.117','android'=>'100.24','windows'=>'0.24.96'] as $platform=>$version){
   $body=['kind'=>'general','message'=>'API fixture','request_key'=>$uuid(),'client'=>['platform'=>$platform,'version'=>$version]];
   if($platform==='extension')$body['support_diagnostics']=['platform'=>'chromium','version'=>$version,'diagnostics'=>['paused'=>true]];
   $response=$app->handle('POST','/api/v1/support',[],$headers,json_encode($body));expect($response->status===200,'client source accepted by API');
   $id=json_decode($response->body,true)['ticket_id'];expect($service->thread($id)['report']['client']===$body['client'],'API passes source to persistence');
  }
  $other=$user();$foreign=$service->create($other,'Чужое обращение',$uuid());
  expect($app->handle('GET','/api/v1/support/'.$foreign,[],$headers)->status===404,'authenticated customer cannot read another customer report');
  $panel=new AdminPanel($pdo,new LocalStorageAdapter('/tmp/celikom-support-tests'),false,false,[]);
  expect($panel->handle('GET','/admin/support/diagnostics',['ticket'=>(string)$id],$headers,'')->status===303,
   'customer bearer session cannot download administrator diagnostic');
  $body=['kind'=>'song','message'=>'Проверка','request_key'=>$uuid(),'user_id'=>$other,
   'client'=>['platform'=>'windows','version'=>'0.24.99','role'=>'owner'],
   'report'=>['category'=>'audio_issue','version'=>'0.24.99','track'=>['id'=>'12345','title'=>'Песня','artist'=>'Артист'],
    'diagnostics'=>['windows'=>['platform'=>'windows','schemaVersion'=>2,'yandexVersion'=>'5.133.2.858726efdc041e764f22fd8895e6e5b1e40b0e1b',
     'nativeDecoderPropertiesObserved'=>true,'history'=>[['code'=>'LOGIN_TIMEOUT','ageSeconds'=>1000]],'password'=>'SECRET']]]];
  $response=$app->handle('POST','/api/v1/support',[],$headers,json_encode($body));expect($response->status===200,'new Windows song snapshot accepted by HTTP API');
  $ticket=json_decode($response->body,true)['ticket_id'];$saved=$service->thread($ticket)['report'];
  expect($saved['track']['title']==='Песня'&&$saved['diagnostics']['windows']['nativeDecoderPropertiesObserved']===true&&!str_contains(json_encode($saved),'SECRET'),'new API context preserved and unknown keys removed');
  $owner=$pdo->query('SELECT user_id FROM support_tickets WHERE id='.(int)$ticket)->fetchColumn();
  expect((int)$owner===$u,'forged user_id and client role cannot change the authenticated ticket owner');
  $again=$app->handle('POST','/api/v1/support',[],$headers,json_encode($body));
  expect(json_decode($again->body,true)['ticket_id']===$ticket,'same immutable request is not duplicated by HTTP retry');
  $bad=$app->handle('POST','/api/v1/support',[],$headers,json_encode(['kind'=>'general','message'=>'API fixture','request_key'=>$uuid(),'client'=>['platform'=>[],'version'=>'1.2.3']]));
  expect($bad->status===400,'malformed client returns400, not500');
 });
 run('Extension evidence is typed, bounded, private and downloadable only by support administrators',function()use($service,$user,$admin,$uuid,$pdo,&$sent,$config):void{
  $u=$user();$other=$user();$owner=$admin('owner');$moderator=$admin('moderator');$viewer=$admin('viewer');
  $e=['schemaVersion'=>1,'capturedAtMs'=>1798286400000,'scope'=>'document-and-local','truncated'=>true,
   'collection'=>['controllerPresent'=>false,'token'=>'SECRET'],'current'=>['stream'=>['phase'=>'retry-wait','httpStatus'=>503,'url'=>'https://example.invalid/SECRET']],
   'media'=>[['ageMs'=>100,'event'=>'call:pause','callers'=>['yandex-script','SECRET'],'bufferedMs'=>[[0,187520]],'stack'=>'SECRET']],
   'timeline'=>[['ageMs'=>200,'scope'=>'incident','event'=>'bridge-timeout','reason'=>'bridge-timeout','documentId'=>'SECRET']],
   'access'=>[['ageMs'=>300,'state'=>'unavailable','reason'=>'auth_timeout','password'=>'SECRET']],
   'uploads'=>[['ageMs'=>400,'phase'=>'failed','percent'=>3,'httpStatus'=>503,'filename'=>'SECRET.mp3']],'rawLog'=>'SECRET'];
  $d=['currentTime'=>77,'extension'=>$e];$client=['platform'=>'extension','version'=>'0.4.118'];$key=$uuid();$before=count($sent);
  $general=['schema_version'=>1,'platform'=>'chromium','version'=>'0.4.118','diagnostics'=>$d];
  $id=$service->create($u,'Extension evidence fixture',$key,null,null,$client,$general);
  expect($service->create($u,'Extension evidence fixture',$key,null,null,$client,$general)===$id,'same extended snapshot retries once');
  $song=['category'=>'audio_issue','version'=>'0.4.118','track'=>['id'=>'50163040'],'diagnostics'=>$d];
  $songId=$service->create($u,'Song evidence fixture',$uuid(),$song,null,$client);
  foreach([$id,$songId] as $ticket){
   $internal=$service->thread($ticket);$stored=$internal['report']['diagnostics']['extension'];
   expect($stored['media'][0]['event']==='call:pause'&&$stored['current']['stream']['httpStatus']===503,'media and stream survive persistence');
   expect($stored['access'][0]['reason']==='auth_timeout'&&$stored['timeline'][0]['event']==='bridge-timeout','durable and access histories survive');
   expect(!str_contains(json_encode($internal),'SECRET')&&!str_contains(json_encode($internal),'https:'),'no private nested material persists');
   $customer=$service->thread($ticket,$u);
   expect($customer['report']===null||!isset($customer['report']['diagnostics']['extension']),'customer endpoint does not expose private evidence');
   try{$service->thread($ticket,$other);throw new RuntimeException('cross_account_evidence');}catch(DomainException $ex){expect($ex->getMessage()==='not_found','cross-account denied');}
  }
  expect(count($sent)===$before+1&&!str_contains($sent[$before][1],'call:pause'),'evidence is never emailed');
  $normalized=\Celikom\Support\ExtensionSupportDiagnostics::normalize(array_replace($e,['media'=>array_fill(0,100,$e['media'][0])]));
  expect(count($normalized['media'])===12,'server enforces independent evidence limit');
  try{\Celikom\Support\ExtensionSupportDiagnostics::normalize(['schemaVersion'=>999]);throw new RuntimeException('invalid_schema_accepted');}catch(InvalidArgumentException){}
  $auth=static function(int $adminId)use($pdo):array{
   $token=bin2hex(random_bytes(32));$csrf=AdminAuth::csrfForToken($token);
   $pdo->prepare('INSERT INTO admin_sessions(token_hash,admin_id,csrf_hash,expires_at) VALUES (?,?,?,UTC_TIMESTAMP()+INTERVAL 1 HOUR)')->execute([hash('sha256',$token),$adminId,hash('sha256',$csrf)]);
   return ['cookie'=>AdminAuth::COOKIE.'='.$token];
  };
  $panel=new AdminPanel($pdo,new LocalStorageAdapter('/tmp/celikom-support-tests'),false,false,[]);
  foreach([$owner,$moderator] as $adminId)foreach([$id,$songId] as $ticket){
   $response=$panel->handle('GET','/admin/support/diagnostics',['ticket'=>(string)$ticket],$auth($adminId),'');
   expect($response->status===200&&str_contains($response->body,'call:pause'),'owner/moderator can download private evidence');
   expect(($response->headers['Cache-Control']??null)==='no-store'&&($response->headers['X-Content-Type-Options']??null)==='nosniff','private attachment headers');
   expect(($response->headers['Cross-Origin-Resource-Policy']??null)==='same-origin'&&str_contains($response->headers['Content-Security-Policy']??'','sandbox'),'download is same-origin inert JSON');
  }
  expect($panel->handle('GET','/admin/support/diagnostics',['ticket'=>(string)$id],$auth($viewer),'')->status===403,'viewer forbidden');
  expect($panel->handle('GET','/admin/support/diagnostics',['ticket'=>(string)$id],[],'')->status===303,'anonymous forbidden');
  $html=(new SupportAdminView($pdo))->render(str_repeat('a',64),$id);
  expect(str_contains($html,'Снимок диагностики:')&&str_contains($html,'Контроллер недоступен')&&str_contains($html,'История сокращена'),'admin sees capture time and missing/truncated evidence');
 });
 run('Android A1-616 support is bounded, private and independently retryable',function()use($service,$user,$admin,$uuid,$pdo,&$sent,$config):void{
  $u=$user();$other=$user();$before=count($sent);
  $client=['platform'=>'android','version'=>'100.75'];
  $android=['schemaVersion'=>1,'scope'=>'song','sdk'=>34,'enabled'=>false,'requestedMode'=>'stop',
   'status'=>[['stage'=>'HTTP','result'=>'FAILED','reason'=>'HTTP_404','ageMs'=>50,'url'=>'SECRET']],
   'source'=>['scope'=>'joined_positive_read','route'=>'FILE','keyKind'=>'P','kind'=>'UNKNOWN',
    'openMode'=>'STOP','readMode'=>'STOP','keyDecision'=>'STOP_UNCHANGED','fingerprint'=>'SECRET']];
  $report=['category'=>'wrong_version','version'=>'100.75','track'=>['id'=>'12345'],'diagnostics'=>['android'=>$android]];
  $key=$uuid();
  $song=$service->create($u,'Android symptom',$key,$report,null,$client);
  expect($service->create($u,'Android symptom',$key,$report,null,$client)===$song,'same immutable request replay');
  $second=$service->create($u,'Android symptom',$uuid(),$report,null,$client);
  expect($second!==$song,'new evidence is not discarded as duplicate symptom');
  $general=$android;$general['scope']='general';
  $gid=$service->create($u,'General Android',$uuid(),null,null,$client,
   ['schema_version'=>1,'version'=>'100.75','diagnostics'=>['android'=>$general]]);
  $saved=$service->thread($song)['report'];
  expect($saved['client']===$client&&$saved['diagnostics']['android']['source']['route']==='FILE'
   &&!str_contains(json_encode($saved),'SECRET'),'admin receives typed Android evidence');
  expect(!isset($service->thread($song,$u)['report']['diagnostics']['android']),'song evidence is private');
  expect($service->thread($gid,$u)['report']===null,'general evidence is private');
  expect(!isset($service->thread($gid)['report']['diagnostics']['android']['source']),'general has no song source');
  $wrong=$service->create($u,'Extension forged Android',$uuid(),$report,null,['platform'=>'extension','version'=>'100.75']);
  expect(!isset($service->thread($wrong)['report']['diagnostics']['android']),'non-Android evidence discarded');
  expect(count($sent)===$before+1&&!str_contains($sent[$before][1],'STOP_UNCHANGED'),'no diagnostic sent by email');
  try{$service->thread($song,$other);throw new RuntimeException('cross-account report accepted');}catch(DomainException $ex){expect($ex->getMessage()==='not_found','cross-account denied');}
  $panel=new AdminPanel($pdo,new LocalStorageAdapter('/tmp/celikom-support-tests'),false,false,[]);
  foreach(['owner','moderator','viewer'] as $role){
   $adminId=$admin($role);$token=bin2hex(random_bytes(32));
   $pdo->prepare('INSERT INTO admin_sessions(token_hash,admin_id,csrf_hash,expires_at) VALUES (?,?,?,UTC_TIMESTAMP()+INTERVAL 1 HOUR)')
    ->execute([hash('sha256',$token),$adminId,hash('sha256',AdminAuth::csrfForToken($token))]);
   foreach([$song,$gid] as $ticket){
    $response=$panel->handle('GET','/admin/support/diagnostics',['ticket'=>(string)$ticket],['cookie'=>AdminAuth::COOKIE.'='.$token],'');
    expect($response->status===($role==='viewer'?403:200),'only support administrators can download');
    if($role!=='viewer')expect(str_contains($response->body,'100.75')&&str_contains($response->body,'"android"'),'Android evidence in private download');
   }
  }
  expect(str_contains((new SupportAdminView($pdo))->render(str_repeat('a',64),$song),'Android · 100.75'),'correct Android admin label');
 });
}finally{
 foreach($users as $u){$pdo->exec('DELETE m FROM support_messages m JOIN support_tickets t ON t.id=m.ticket_id WHERE t.user_id='.$u);$pdo->exec('DELETE FROM audit_log WHERE entity_type=\'support_ticket\' AND entity_id IN (SELECT id FROM support_tickets WHERE user_id='.$u.')');$pdo->exec('DELETE FROM support_tickets WHERE user_id='.$u);$pdo->exec('DELETE FROM user_sessions WHERE user_id='.$u);$pdo->exec('DELETE FROM user_devices WHERE user_id='.$u);$pdo->exec('DELETE FROM user_email_security WHERE user_id='.$u);$pdo->exec('DELETE FROM users WHERE id='.$u);}
 foreach($admins as $a){$pdo->exec('DELETE FROM admin_sessions WHERE admin_id='.$a);$pdo->exec('DELETE FROM audit_log WHERE admin_id='.$a);$pdo->exec('DELETE FROM admins WHERE id='.$a);}
}
echo "Support inbox / retry / privacy / RBAC / CSRF / mail failure PASS\n";
