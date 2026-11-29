<?php

declare(strict_types=1);

require __DIR__ . '/smoke.php';

use Celikom\Admin\AdminAuth;
use Celikom\Admin\BulkModerationService;
use Celikom\Admin\ModerationService;
use Celikom\Application;
use Celikom\Application\TrackRequestService;
use Celikom\Database\Connection;
use Celikom\Database\MigrationRunner;
use Celikom\Repositories\PdoCatalogRepository;
use Celikom\Storage\LocalStorageAdapter;

$config = require dirname(__DIR__) . '/config/app.php';
if (!str_starts_with((string) $config['db_name'], 'celikom_test')) {
    if (getenv('CI')) throw new RuntimeException('Admin tests require disposable celikom_test* database');
    exit(0);
}
$pdo = Connection::open($config);
(new MigrationRunner($pdo, dirname(__DIR__) . '/migrations'))->run();
$storage = new LocalStorageAdapter($config['storage_path']);
run('Bulk moderation selection is bounded and carries version/active compare-and-swap state', function (): void {
    $selected = BulkModerationService::selected([101 => '3:0', 102 => '4:101']);
    expect($selected[101] === ['version' => 3, 'active' => 0], 'First selected state');
    expect($selected[102] === ['version' => 4, 'active' => 101], 'Second selected state');
    $tooMany = [];
    for ($id = 1; $id <= 51; ++$id) $tooMany[$id] = '1:0';
    foreach ([null, [], [0 => '1:0'], ['01' => '1:0'], [1 => '0:0'], [1 => '4294967296:0'], [1 => '1:-1'], [1 => '1:0:1'], $tooMany] as $invalid) {
        try { BulkModerationService::selected($invalid); throw new RuntimeException('Invalid bulk selection accepted'); }
        catch (InvalidArgumentException) { /* expected */ }
    }
});
$config['admin_enabled'] = true;
$config['api_enabled'] = true;
$config['test_api_token'] = str_repeat('stage8-test-read-', 3);
$config['analytics_privacy_key'] = str_repeat('stage8-private-hmac-', 3);
$config['audio_signing_key'] = str_repeat('stage8-test-audio-key-', 3);
$config['owner_reports_enabled'] = true;
$config['owner_report_token'] = str_repeat('stage8-only-report-token-', 3);
$pass = 'test-' . bin2hex(random_bytes(16));
$login = 'stage8-' . substr(bin2hex(random_bytes(8)), 0, 10);
$pdo->prepare("INSERT INTO admins (login,password_hash,role) VALUES (?,?,'owner')")
    ->execute([$login,password_hash($pass,PASSWORD_DEFAULT)]);
$adminId=(int)$pdo->lastInsertId();
$auth=new AdminAuth($pdo);
$app = new Application($config);
$formHeaders=['Content-Type'=>'application/x-www-form-urlencoded'];

run('Stage 8 admin: unauthorized routes never expose queues, cookies or private audio', function() use($app):void{
    expect($app->handle('GET','/admin')->status===303,'Anonymous redirected');
    expect($app->handle('GET','/admin/audio/1')->status===403,'No private playback without session');
});
run('Stage 8 admin: disabled gate conceals entire admin surface',function()use($config):void{
    $config['admin_enabled']=false;
    expect((new Application($config))->handle('GET','/admin')->status===404,'Default-off route');
});
$loginGet=$app->handle('GET','/admin/login');
expect($loginGet->status===200,'Login screen');
preg_match('/name="csrf" value="([a-f0-9]{64})"/',$loginGet->body,$match);
$loginNonce=$match[1]??'';
expect(strlen($loginNonce)===64,'Login challenge generated');
$loginCookie=explode(';',$loginGet->headers['Set-Cookie'])[0];
$loginHeaders=$formHeaders+['Cookie'=>$loginCookie];
$loginBody=http_build_query(['login'=>$login,'password'=>$pass,'csrf'=>$loginNonce]);
run('Stage 8 login: CSRF and wrong credentials rejected', function()use($app,$loginHeaders,$loginBody):void{
    expect($app->handle('POST','/admin/login',headers:$loginHeaders,body:'login=wrong&password=foo')->status===403,'Login CSRF');
    expect($app->handle('POST','/admin/login',headers:$loginHeaders,
        body:str_replace('password=', 'password=bad-', $loginBody))->status===401,'Wrong password');
});
$ok=$app->handle('POST','/admin/login',headers:$loginHeaders,body:$loginBody);
expect($ok->status===303,'Login success');
expect(str_contains($ok->headers['Set-Cookie'],'Secure; HttpOnly; SameSite=Strict'),'Secure cookie');
$sessionCookie=explode(';',$ok->headers['Set-Cookie'])[0];
$sessionHeaders=['Cookie'=>$sessionCookie];
run('Stage11 finances require owner; default-off and empty state contain no invented totals',function()use($pdo,$config,$sessionHeaders,$adminId):void{
    $default=(new Application($config))->handle('GET','/admin',query:['tab'=>'billing'],headers:$sessionHeaders);
    expect(!str_contains($default->body,'<h1>Платежи и подписки</h1>'),'Disabled financial UI absent');
    $config['billing_views_enabled']=true;$app=new Application($config);
    $response=$app->handle('GET','/admin',query:['tab'=>'billing'],headers:$sessionHeaders);
    expect($response->status===200 && str_contains($response->body,'Подтверждённых платежей за период пока нет.'),'Owner sees actual empty state');
    try {
        foreach(['moderator','viewer'] as $role) {
            $pdo->prepare('UPDATE admins SET role=? WHERE id=?')->execute([$role,$adminId]);
            expect($app->handle('GET','/admin',query:['tab'=>'billing'],headers:$sessionHeaders)->status===403,'Other operator cannot access money');
        }
    } finally { $pdo->prepare("UPDATE admins SET role='owner' WHERE id=?")->execute([$adminId]); }
});

$page=$app->handle('GET','/admin',headers:$sessionHeaders);
expect($page->status===200 && str_contains($page->body,'Предложить песню'),'Two queues visible');
$token=AdminAuth::readCookie(['cookie'=>$sessionCookie],AdminAuth::COOKIE);
$csrf=AdminAuth::csrfForToken($token);
$actionHeaders=$formHeaders+$sessionHeaders;
run('Stage 8 roles: viewer may inspect, never mutate or export',function()
    use($app,$pdo,$auth,$formHeaders,$pass,$csrf):void{
    $viewer='stage8viewer-'.bin2hex(random_bytes(4));
    $pdo->prepare("INSERT INTO admins(login,password_hash,role) VALUES (?,?,'viewer')")
        ->execute([$viewer,password_hash($pass,PASSWORD_DEFAULT)]);
    $identity=$auth->login($viewer,$pass,'test-viewer-'.bin2hex(random_bytes(4)));
    expect($identity!==null,'Viewer login');
    $cookie=AdminAuth::COOKIE.'='.$identity['token'];
    $headers=$formHeaders+['Cookie'=>$cookie];
    expect($app->handle('GET','/admin',headers:['Cookie'=>$cookie])->status===200,'Viewer read access');
    $writeBody=http_build_query(['csrf'=>AdminAuth::csrfForToken($identity['token']),
        'kind'=>'replacement','id'=>'1','action'=>'approve','expected_active'=>'0','reason'=>'reviewed']);
    expect($app->handle('POST','/admin/action',headers:$headers,body:$writeBody)->status===403,'Viewer write forbidden');
    expect($app->handle('POST','/admin/export',headers:$headers,body:http_build_query(['csrf'=>AdminAuth::csrfForToken($identity['token'])]))->status===403,'Viewer export forbidden');
    $pdo->prepare('UPDATE admin_sessions SET expires_at=DATE_SUB(UTC_TIMESTAMP(6),INTERVAL 1 SECOND)
        WHERE token_hash=?')->execute([hash('sha256',$identity['token'])]);
    expect($app->handle('GET','/admin',headers:['Cookie'=>$cookie])->status===303,'Expired viewer session');
});
run('Stage 8 login throttle is enforced even with the correct password',function()use($auth,$login,$pass):void{
    $ip='test-bruteforce-'.bin2hex(random_bytes(6));
    for($i=0;$i<9;$i++)$auth->login($login,'wrong-password-'.$i,$ip);
    expect($auth->login($login,$pass,$ip)===null,'Login locked for current window');
});
run('Stage 8 moderation queues: status and page filters never become SQL injection',function()use($app,$sessionHeaders):void{
    foreach(['uploads','requests','reports'] as $tab) {
        foreach(['pending','invalid','pending OR 1=1'] as $status) {
            $response=$app->handle('GET','/admin',['tab'=>$tab,'status'=>$status,'page'=>'2'],$sessionHeaders);
            expect($response->status===200 && str_contains($response->body,'Статус'),'Queue filter renders');
            expect(!str_contains($response->body,'service_unavailable'),'No query injection');
        }
    }
});
run('Stage 8 CSRF rejection and private preview require authenticated session',function()use($app,$actionHeaders):void{
    expect($app->handle('POST','/admin/action',headers:$actionHeaders,body:'kind=replacement&id=1&action=approve')->status===403,'CSRF');
    expect($app->handle('GET','/admin/audio/123456789')->status===403,'Anonymous preview');
});
$track='891' . (string) random_int(10000,99999);
$path=sys_get_temp_dir().'/celikom-stage8-test-'.bin2hex(random_bytes(8)).'.mp3';
$frame=hex2bin('fffb9064').str_repeat("\0",413);
file_put_contents($path,str_repeat($frame,101));
$hash=hash_file('sha256',$path);
$key='audio/stage8-'.substr($hash,0,30).'.mp3';
$stream=fopen($path,'rb');
$storage->put($key,$stream);fclose($stream);
$pdo->prepare('INSERT INTO tracks(service,service_track_id,artist,title,duration_ms)
    VALUES(?,?,?,?,?)')->execute(['yandex',$track,'Stage8','Synthetic',2612]);
$trackId=(int)$pdo->lastInsertId();
$pdo->prepare('INSERT INTO audio_assets(storage_driver,storage_key,sha256,mime_type,size_bytes,duration_ms)
    VALUES(?,?,?,?,?,?)')->execute(['local',$key,$hash,'audio/mpeg',filesize($path),2612]);
$assetId=(int)$pdo->lastInsertId();
$pdo->prepare("INSERT INTO track_replacements(track_id,audio_asset_id,status,is_active)
    VALUES(?,?,'pending',0)")->execute([$trackId,$assetId]);
$candidate=(int)$pdo->lastInsertId();
$catalog=new PdoCatalogRepository($pdo);
$mod=new ModerationService($pdo,$storage);
try{
    run('Audio gain saves per version with audit, CSRF/RBAC/range checks and stable media signatures',function() use($app,$pdo,$candidate,$actionHeaders,$csrf,$adminId):void{
        $url='/admin/audio-gain';$fields=['csrf'=>$csrf,'replacement'=>(string)$candidate,'gain_before'=>'0.0','gain_db'=>'6.0'];
        $old=$pdo->query('SELECT version,audio_asset_id FROM track_replacements WHERE id='.$candidate)->fetch(PDO::FETCH_ASSOC);
        expect($app->handle('POST',$url,headers:$actionHeaders,body:http_build_query($fields))->status===303,'Saved gain');
        $row=$pdo->query('SELECT version,audio_asset_id,gain_db FROM track_replacements WHERE id='.$candidate)->fetch(PDO::FETCH_ASSOC);
        expect((float)$row['gain_db']===6.0&&$row['version']===$old['version']&&$row['audio_asset_id']===$old['audio_asset_id'],'Only metadata changes');
        expect($app->handle('POST',$url,headers:$actionHeaders,body:http_build_query($fields))->status===409,'Stale save rejected');
        $fields['gain_before']='6.0';$fields['gain_db']='12.1';expect($app->handle('POST',$url,headers:$actionHeaders,body:http_build_query($fields))->status===400,'Gain range');
        $fields['gain_db']='0.0';$fields['csrf']='bad';expect($app->handle('POST',$url,headers:$actionHeaders,body:http_build_query($fields))->status===403,'CSRF');
        $fields['csrf']=$csrf;
        try{$pdo->prepare("UPDATE admins SET role='viewer' WHERE id=?")->execute([$adminId]);expect($app->handle('POST',$url,headers:$actionHeaders,body:http_build_query($fields))->status===403,'Viewer read-only');}
        finally{$pdo->prepare("UPDATE admins SET role='owner' WHERE id=?")->execute([$adminId]);}
        expect($app->handle('POST',$url,headers:$actionHeaders,body:http_build_query($fields))->status===303,'Reset to original');
        $fields['gain_before']='0.0';$fields['gain_db']='1.5';
        $saved=$app->handle('POST',$url,headers:['accept'=>'application/json']+$actionHeaders,body:http_build_query($fields));
        expect($saved->status===200&&!isset($saved->headers['Location'])&&json_decode($saved->body,true)['saved']===true,'AJAX save never redirects');
        $fields['gain_before']='1.5';$fields['gain_db']='0.0';
        expect($app->handle('POST',$url,headers:$actionHeaders,body:http_build_query($fields))->status===303,'Fallback reset');
        $page=$app->handle('GET','/admin',['tab'=>'uploads'],$actionHeaders);
        expect(str_contains($page->body,'data-audio-gain')&&str_contains($page->body,'Сохранить громкость'),'Mixer rendered');
        expect(str_contains($page->body,'data-gain-toggle><summary>Громкость версии')&&strpos($page->body,'<summary>Громкость версии')<strpos($page->body,'<summary>Технические сведения'),'Collapsed gain before technical details');
        expect(str_contains($page->headers['Content-Security-Policy'],'sha256-'),'DSP script allowed by exact CSP hash');
    });
    run('Duration warnings and queue filters match the player boundary in both directions',function()
        use($pdo,$app,$sessionHeaders,$trackId,$assetId,$candidate):void{
        $extra=[];
        try {
            foreach ([1111=>'длиннее',4113=>'короче'] as $original=>$relation) {
                $pdo->prepare('UPDATE tracks SET duration_ms=? WHERE id=?')->execute([$original,$trackId]);
                $page=$app->handle('GET','/admin',['tab'=>'uploads','status'=>'pending','duration'=>'mismatch','per_page'=>'50'],$sessionHeaders);
                expect($page->status===200 && str_contains($page->body,'#'.$candidate.' ·'),'Both signed mismatches selected');
                expect(str_contains($page->body,'файл '.$relation.' оригинала на 1,501 сек.'),'Precise difference and direction');
                expect(str_contains($page->body,'Одобрение не устраняет расхождение.'),'Moderation cannot silently fix playback');
                $compatible=$app->handle('GET','/admin',['tab'=>'uploads','status'=>'pending','duration'=>'compatible','per_page'=>'50'],$sessionHeaders);
                expect(!str_contains($compatible->body,'#'.$candidate.' ·'),'Incompatible row excluded by compatibility filter');
            }
            foreach ([1112,4112] as $original) {
                $pdo->prepare('UPDATE tracks SET duration_ms=? WHERE id=?')->execute([$original,$trackId]);
                $mismatch=$app->handle('GET','/admin',['tab'=>'uploads','status'=>'pending','duration'=>'mismatch','per_page'=>'50'],$sessionHeaders);
                expect(!str_contains($mismatch->body,'#'.$candidate.' ·'),'Exactly 1500ms accepted in both directions');
                $compatible=$app->handle('GET','/admin',['tab'=>'uploads','status'=>'pending','duration'=>'compatible','per_page'=>'50'],$sessionHeaders);
                expect(str_contains($compatible->body,'#'.$candidate.' ·'),'Boundary row remains available');
            }
            $pdo->prepare('UPDATE tracks SET duration_ms=1111 WHERE id=?')->execute([$trackId]);
            for($i=0;$i<11;$i++){
                $pdo->prepare("INSERT INTO track_replacements(track_id,audio_asset_id,status,is_active) VALUES(?,?,'pending',0)")->execute([$trackId,$assetId]);
                $extra[]=(int)$pdo->lastInsertId();
            }
            $paged=$app->handle('GET','/admin',['tab'=>'uploads','status'=>'pending','duration'=>'mismatch','per_page'=>'10'],$sessionHeaders);
            expect(str_contains($paged->body,'duration=mismatch&amp;page=2'),'Duration filter survives pagination');
            expect(str_contains($paged->body,'value="mismatch" selected'),'Filter remains selected');
            $bad=$app->handle('GET','/admin',['tab'=>'uploads','duration'=>['mismatch'],'per_page'=>'50'],$sessionHeaders);
            expect($bad->status===200 && str_contains($bad->body,'#'.$candidate.' ·'),'Malformed filter normalized safely');
        } finally {
            foreach($extra as $id)$pdo->prepare('DELETE FROM track_replacements WHERE id=?')->execute([$id]);
            foreach(['rejected','disabled'] as $closedStatus){
                $pdo->prepare('UPDATE track_replacements SET status=? WHERE id=?')->execute([$closedStatus,$candidate]);
                $hidden=$app->handle('GET','/admin',['tab'=>'uploads','duration'=>'mismatch','per_page'=>'50'],$sessionHeaders);
                expect(!str_contains($hidden->body,'#'.$candidate.' ·'),'Closed mismatch excluded from actionable list');
                $history=$app->handle('GET','/admin',['tab'=>'uploads','status'=>$closedStatus,'duration'=>'mismatch','per_page'=>'50'],$sessionHeaders);
                expect(str_contains($history->body,'#'.$candidate.' ·'),'Closed mismatch retained in explicit history');
            }
            $pdo->prepare("UPDATE track_replacements SET status='pending' WHERE id=?")->execute([$candidate]);
            $pdo->prepare('UPDATE tracks SET duration_ms=2612 WHERE id=?')->execute([$trackId]);
        }
    });
    run('Upload queue puts older pending before newer decisions and approved last',function()
        use($pdo,$app,$sessionHeaders,$trackId,$assetId,$candidate):void{
        $ids=[];
        try {
            foreach(['rejected','approved'] as $status) {
                $pdo->prepare("INSERT INTO track_replacements(track_id,audio_asset_id,status,is_active) VALUES(?,?,?,0)")
                    ->execute([$trackId,$assetId,$status]);
                $ids[]=(int)$pdo->lastInsertId();
            }
            $body=$app->handle('GET','/admin',['tab'=>'uploads','per_page'=>'50'],$sessionHeaders)->body;
            $positions=array_map(static fn($id)=>strpos($body,'#'.$id.' ·'),[$candidate,...$ids]);
            expect(!in_array(false,$positions,true),'Fixture cards visible');
            expect($positions[0]<$positions[1] && $positions[1]<$positions[2],'Pending first, approved last despite newer IDs');
            $filtered=$app->handle('GET','/admin',['tab'=>'uploads','status'=>'approved'],$sessionHeaders)->body;
            expect(str_contains($filtered,'#'.$ids[1].' ·') && !str_contains($filtered,'#'.$candidate.' ·'),'Status filter remains intact');
        } finally {
            foreach($ids as $id) $pdo->prepare('DELETE FROM track_replacements WHERE id=?')->execute([$id]);
        }
    });
    run('Stage 8 redesign: Russian statuses, safe paging and no raw role/metadata clutter',function()
        use($app,$sessionHeaders):void{
        foreach(['uploads','requests','reports','audit'] as $tab) {
            foreach(['10','25','50'] as $size) {
                $resp=$app->handle('GET','/admin',['tab'=>$tab,'per_page'=>$size,'page'=>'1'],$sessionHeaders);
                expect($resp->status===200,'Paged '.$tab.' '.$size.' available');
                expect(str_contains($resp->body,'name="per_page"'),'Per page selector shown');
                expect(str_contains($resp->body,'value="'.$size.'" selected'),'Page size remembered');
                expect(str_contains($resp->body,'Страница 1 из'),'Numeric pager displayed');
                expect(str_contains($resp->body,'CELIKOM'),'Brand present');
            }
        }
        $page=$app->handle('GET','/admin',['tab'=>'uploads','status'=>'pending','per_page'=>'9 OR 1=1'],$sessionHeaders);
        expect($page->status===200 && str_contains($page->body,'25 записей</option>'),
            'Invalid page size falls back safely');
        expect(str_contains($page->body,'На проверке'),'Russian status label');
        expect(!str_contains($page->body,'active: 0'),'Internal status text not exposed');
    });
    run('Stage10 proposals follow pending/approved version without rewriting history; status-prioritized queue preserves records',function()
        use($app,$pdo,$track,$candidate,$sessionHeaders):void{
        try{(new TrackRequestService($pdo))->submit(['service'=>'yandex','track_id'=>$track,'artist'=>'Stage10','title'=>'Linked proposal'],hash('sha256','stage10-progress'));throw new RuntimeException('pending_song_proposed');}catch(DomainException $e){expect($e->getMessage()==='track_pending','Pending audio cannot be newly proposed');}
        // Historical proposals predate the upload; preserve and derive their progress.
        $pdo->prepare("INSERT INTO track_requests(service,service_track_id,uploader_hash,artist,title) VALUES ('yandex',?,?,?,?)")->execute([$track,hash('sha256','stage10-progress'),'Stage10','Linked proposal']);
        $proposal=(int)$pdo->query("SELECT MAX(id) FROM track_requests")->fetchColumn();
        $marker='<h2 class="track-title">#'.$proposal.' ·';
        $queue=$app->handle('GET','/admin',['tab'=>'requests'],$sessionHeaders);
        expect(!str_contains($queue->body,$marker),'Uploaded proposal leaves default queue');
        $history=$app->handle('GET','/admin',['tab'=>'requests','status'=>'uploaded'],$sessionHeaders);
        expect(str_contains($history->body,$marker),'Pending audio remains in history');
        $before=$app->handle('GET','/admin',['tab'=>'uploads','per_page'=>'50'],$sessionHeaders);
        preg_match_all('/<h2 class="track-title">#(\d+) ·/u',$before->body,$idsBefore);
        $pdo->prepare("UPDATE track_replacements SET status='approved',is_active=1 WHERE id=?")->execute([$candidate]);
        try {
            $history=$app->handle('GET','/admin',['tab'=>'requests','status'=>'fulfilled'],$sessionHeaders);
            expect(str_contains($history->body,$marker),'Approved audio fulfills proposal');
            $after=$app->handle('GET','/admin',['tab'=>'uploads','per_page'=>'50'],$sessionHeaders);
            preg_match_all('/<h2 class="track-title">#(\d+) ·/u',$after->body,$idsAfter);
            $beforeIds=$idsBefore[1];$afterIds=$idsAfter[1];
            sort($beforeIds,SORT_NUMERIC);sort($afterIds,SORT_NUMERIC);
            expect($beforeIds===$afterIds,'Approval reorders cards without losing records');
            $approved=$app->handle('GET','/admin',['tab'=>'uploads','status'=>'approved','per_page'=>'50'],$sessionHeaders);
            preg_match_all('/<h2 class="track-title">#(\d+) ·/u',$approved->body,$approvedIds);
            $descending=$approvedIds[1];rsort($descending,SORT_NUMERIC);
            expect($descending===$approvedIds[1],'Newest numbered version first within one status');
            $q=$pdo->prepare('SELECT status FROM track_requests WHERE id=?');$q->execute([$proposal]);
            expect($q->fetchColumn()==='pending','Original proposal decision retained');
        } finally {
            $pdo->prepare("UPDATE track_replacements SET status='pending',is_active=0 WHERE id=?")->execute([$candidate]);
        }
        $pdo->prepare("UPDATE track_replacements SET status='rejected' WHERE id=?")->execute([$candidate]);
        try {
            $queue=$app->handle('GET','/admin',['tab'=>'requests'],$sessionHeaders);
            expect(str_contains($queue->body,$marker),'Rejected audio reopens still-unfulfilled proposal');
        } finally {
            $pdo->prepare("UPDATE track_replacements SET status='pending' WHERE id=?")->execute([$candidate]);
        }
    });
    run('Stage 8 legacy metadata: only owner, CSRF and exact Track ID can repair missing labels',function()
        use($app,$pdo,$track,$assetId,$sessionHeaders,$actionHeaders,$csrf):void{
        $oldTrack=$track.'55';
        $pdo->prepare('INSERT INTO tracks(service,service_track_id,artist,title,duration_ms)
            VALUES(?,?,?,?,?)')->execute(['yandex',$oldTrack,'','',2612]);
        $trackDbId=(int)$pdo->lastInsertId();
        $pdo->prepare("INSERT INTO track_replacements(track_id,audio_asset_id,status,is_active)
            VALUES(?,?,'pending',0)")->execute([$trackDbId,$assetId]);
        $view=$app->handle('GET','/admin',['tab'=>'uploads'],$sessionHeaders);
        expect(str_contains($view->body,'Название не указано'),'Unknown labels are explicit');
        expect(str_contains($view->body,'action="/admin/metadata"'),'Owner can correct missing labels');
        $payload=['track'=>(string)$trackDbId,'expected_track_id'=>$oldTrack,
            'artist'=>'Проверенный исполнитель','title'=>'Проверенная песня'];
        expect($app->handle('POST','/admin/metadata',headers:$actionHeaders,
            body:http_build_query($payload))->status===403,'Metadata requires CSRF');
        expect($app->handle('POST','/admin/metadata',headers:$actionHeaders,
            body:http_build_query(array_merge($payload,['csrf'=>$csrf,'expected_track_id'=>'12345'])))->status===409,
            'Cannot relabel wrong Track ID');
        $payload['csrf']=$csrf;
        expect($app->handle('POST','/admin/metadata',headers:$actionHeaders,
            body:http_build_query($payload))->status===303,'Owner may safely repair label');
        $q=$pdo->prepare('SELECT artist,title,service_track_id FROM tracks WHERE id=?');
        $q->execute([$trackDbId]);$row=$q->fetch(PDO::FETCH_ASSOC);
        expect($row['artist']==='Проверенный исполнитель' && $row['title']==='Проверенная песня'
            && $row['service_track_id']===$oldTrack,'Correct label without Track ID mutation');
        $q=$pdo->prepare("SELECT COUNT(*) FROM audit_log WHERE entity_id=? AND action='track_metadata_labeled'");
        $q->execute([$trackDbId]);
        expect((int)$q->fetchColumn()===1,'Metadata change audited once');
        expect($app->handle('POST','/admin/metadata',headers:$actionHeaders,
            body:http_build_query($payload))->status===409,'Complete metadata not overwritable by quick repair');
    });
    run('Stage 8 pending is not publicly resolvable',function()use($catalog,$track):void{
        expect($catalog->findActive('yandex',$track)===null,'Pending remains hidden');
    });

    run('Stage 8 two-step confirmation forms are separate',function()use($app,$sessionHeaders,$candidate):void{
        $view=$app->handle('GET','/admin',['tab'=>'uploads','per_page'=>'50'],$sessionHeaders);
        expect($view->status===200 && str_contains($view->body,'name="review-'.$candidate.'"'),
            'Grouped review choices');
        expect(str_contains($view->body,'name="decision" value="approval"')
            && str_contains($view->body,'name="decision" value="rejection"'),
            'Explicit independent forms');
        expect(str_contains($view->body,'Подтвердить одобрение')
            && str_contains($view->body,'Подтвердить отклонение'),
            'Separate final confirmation steps');
        expect(str_contains($view->body,'select class="reject-category"')
            && str_contains($view->body,'appearance:base-select')
            && str_contains($view->body,'select.reject-category::picker(select)'),
            'Custom browser-native picker CSS is present without JavaScript');
        expect(str_contains($view->body,'<option value="" selected disabled hidden>Выберите причину</option>')
            && str_contains($view->body,'option[hidden]{display:none!important}'),
            'Placeholder is displayed in the closed picker, not as a selectable menu row');
        expect(str_contains($view->body,'.decision-body .reject-category:focus-visible')
            && str_contains($view->body,'box-shadow:inset 0 0 0 1px #278d70'),
            'Rejection picker uses restrained border-only focus');
    });

    run('Stage 8 two-step approval audits optional comments and blocks missing rights',function()
        use($pdo,$track,$assetId,$app,$csrf,$actionHeaders,$sessionHeaders,$catalog):void{
        $trackName=$track.'74';
        $pdo->prepare('INSERT INTO tracks(service,service_track_id,artist,title,duration_ms) VALUES(?,?,?,?,?)')
            ->execute(['yandex',$trackName,'CI','Two step approval',2612]);
        $trackDb=(int)$pdo->lastInsertId();
        $pdo->prepare("INSERT INTO track_replacements(track_id,audio_asset_id,status,is_active) VALUES(?,?,'pending',0)")
            ->execute([$trackDb,$assetId]);
        $id=(int)$pdo->lastInsertId();
        $payload=['csrf'=>$csrf,'kind'=>'replacement','id'=>(string)$id,'expected_active'=>'0',
            'decision'=>'approval','action'=>'approve','review_note'=>'Комментарий после проверки'];
        expect($app->handle('POST','/admin/action',headers:$actionHeaders,body:http_build_query($payload))->status===409,
            'Checkbox mandatory server-side');
        expect($catalog->findActive('yandex',$trackName)===null,'Not approved until rights confirmed');
        $payload['rights_confirmed']='1';
        expect($app->handle('POST','/admin/action',headers:$actionHeaders,body:http_build_query($payload))->status===303,
            'Final approval accepted');
        expect((int)$catalog->findActive('yandex',$trackName)['replacement_id']===$id,'Activated');
        $card=$app->handle('GET','/admin',['tab'=>'uploads','status'=>'approved'],$sessionHeaders);
        $journal=$app->handle('GET','/admin',['tab'=>'audit'],$sessionHeaders);
        expect(str_contains($card->body,'Комментарий после проверки') && str_contains($journal->body,'Комментарий после проверки'),
            'Comment shown in card and journal');
    });

    run('Stage 8 rejection categories map to existing audited actions',function()
        use($pdo,$track,$assetId,$app,$csrf,$actionHeaders,$sessionHeaders):void{
        foreach ([['duplicate','','replacement_duplicate','Дубликат'],
                  ['bad_quality','Звук с помехами','replacement_bad_quality','Плохое качество'],
                  ['other','Моя отдельная причина','replacement_reject','Другая причина']] as $i=>$case) {
            [$category,$comment,$expectedAction,$label]=$case;
            $trackName=$track.'8'.($i+1);
            $pdo->prepare('INSERT INTO tracks(service,service_track_id,artist,title,duration_ms) VALUES(?,?,?,?,?)')
                ->execute(['yandex',$trackName,'CI','Two step rejection',2612]);
            $dbTrack=(int)$pdo->lastInsertId();
            $pdo->prepare("INSERT INTO track_replacements(track_id,audio_asset_id,status,is_active) VALUES(?,?,'pending',0)")
                ->execute([$dbTrack,$assetId]);
            $id=(int)$pdo->lastInsertId();
            $form=['csrf'=>$csrf,'kind'=>'replacement','id'=>(string)$id,'expected_active'=>'0',
                'decision'=>'rejection','action'=>'reject','reject_category'=>$category,'review_note'=>$comment];
            if ($category==='other') {
                expect($app->handle('POST','/admin/action',headers:$actionHeaders,
                    body:http_build_query(array_merge($form,['review_note'=>''])))->status===400,
                    'Custom reason cannot be blank');
            }
            expect($app->handle('POST','/admin/action',headers:$actionHeaders,
                body:http_build_query($form))->status===303,'Rejection confirmed');
            $q=$pdo->prepare('SELECT status,is_active FROM track_replacements WHERE id=?');$q->execute([$id]);
            $state=$q->fetch(PDO::FETCH_ASSOC);
            expect($state['status']==='rejected' && (int)$state['is_active']===0,'Not activated');
            $q=$pdo->prepare('SELECT reason FROM audit_log WHERE entity_type=? AND entity_id=? AND action=? ORDER BY id DESC LIMIT 1');
            $q->execute(['track_replacement',$id,$expectedAction]);$reason=$q->fetchColumn();
            expect(is_string($reason) && str_contains($reason,$label)
                && ($comment==='' || str_contains($reason,$comment)),'Saved rejection reason');
        }
        $view=$app->handle('GET','/admin',['tab'=>'uploads','status'=>'rejected'],$sessionHeaders);
        expect(str_contains($view->body,'Моя отдельная причина'),'Reason appears in card');
    });
    run('Stage 8 admin audio: only session may stream pending with Range',function()use($app,$candidate,$sessionHeaders):void{
        $resp=$app->handle('GET','/admin/audio/'.$candidate,headers:$sessionHeaders+['Range'=>'bytes=0-3']);
        expect($resp->status===206 && bytes($resp)===hex2bin('fffb9064'),'Private Range playback');
        expect(($resp->headers['Cache-Control']??'')==='private, no-store','No caching');
        expect(!in_array($app->handle('GET','/api/v1/audio/'.$candidate)->status,[200,206],true),
            'Pending never streams through public audio route');
    });
    run('Stage 8 approval requires explicit rights check and documented reason',function()use($mod,$adminId,$candidate):void{
        try{$mod->replacement($adminId,$candidate,'approve','reviewed',0,false);
            throw new RuntimeException('No rights gate');}
        catch(DomainException $e){expect($e->getMessage()==='approval_requires_rights_and_reason','Rights gate');}
    });
    run('Stage 8 approve and concurrent/stale form are serialized',function()use($mod,$adminId,$candidate,$catalog,$track):void{
        $mod->replacement($adminId,$candidate,'approve','rights and sound checked',0,true);
        expect((int)$catalog->findActive('yandex',$track)['replacement_id']===$candidate,'Explicit approve resolves');
        try{$mod->replacement($adminId,$candidate,'approve','second review',0,true);
            throw new RuntimeException('Stale approval succeeded');}
        catch(DomainException $e){expect($e->getMessage()==='stale_moderation_form','Stale form guarded');}
    });
    run('Stage 8: independent clients resolve only the explicitly approved version',function()
        use($config,$track,$candidate):void{
        $peer=new Application($config);
        $readToken=['Authorization'=>'Bearer '.$config['test_api_token']];
        $reply=$peer->handle('GET','/api/v1/resolve',
            ['service'=>'yandex','track_id'=>$track],$readToken);
        $result=json_decode($reply->body,true,flags:JSON_THROW_ON_ERROR);
        expect($reply->status===200 && $result['found']===true
            && (int)$result['replacement_id']===$candidate,'Independent read client sees approval');
    });
    run('Stage 8 report endpoint: authenticated, duplicate-safe, admin-readable and audited',function()
        use($app,$config,$candidate,$sessionHeaders,$actionHeaders,$csrf,$pdo):void{
        $report=['replacement_id'=>$candidate,'category'=>'bad_quality','details'=>'synthetic report',
            'installation_id'=>'00000000-0000-4000-8000-000000000011'];
        $body=json_encode($report,JSON_THROW_ON_ERROR);
        $endpointHeaders=['Content-Type'=>'application/json'];
        expect($app->handle('POST','/api/v1/report',headers:$endpointHeaders,body:$body)->status===401,'Protected intake');
        $readOnly=$endpointHeaders+['Authorization'=>'Bearer '.$config['test_api_token']];
        expect($app->handle('POST','/api/v1/report',headers:$readOnly,body:$body)->status===401,
            'Read-only API token must never authorize report mutations');
        $headers=$endpointHeaders+['Authorization'=>'Bearer '.$config['owner_report_token']];
        $response=$app->handle('POST','/api/v1/report',headers:$headers,body:$body);
        expect($response->status===202,'Report accepted');
        $record=json_decode($response->body,true,flags:JSON_THROW_ON_ERROR);
        expect($record['status']==='pending' && $record['duplicate']===false,'Pending report');
        $again=json_decode($app->handle('POST','/api/v1/report',headers:$headers,body:$body)->body,true);
        expect($again['duplicate']===true && $again['report_id']===$record['report_id'],'No duplicate report');
        $page=$app->handle('GET','/admin',['tab'=>'reports'],$sessionHeaders);
        expect(str_contains($page->body,'synthetic report'),'Admin sees report');
        $form=http_build_query(['csrf'=>$csrf,'kind'=>'report','id'=>$record['report_id'],
            'action'=>'reviewed','reason'=>'checked synthetic report']);
        expect($app->handle('POST','/admin/action',headers:$actionHeaders,body:$form)->status===303,'Admin report reviewed');
        $q=$pdo->prepare('SELECT status FROM reports WHERE id=?');$q->execute([$record['report_id']]);
        expect($q->fetchColumn()==='reviewed','Report reviewed in DB');
    });
    run('Stage 8 concurrent approvals allow exactly one winner under MySQL Track lock',function()
        use($pdo,$adminId,$track,$assetId,$catalog):void{
        $raceTrack=$track.'9';
        $pdo->prepare('INSERT INTO tracks(service,service_track_id,artist,title,duration_ms)
            VALUES(?,?,?,?,?)')->execute(['yandex',$raceTrack,'Stage8','Approval race',2612]);
        $id=(int)$pdo->lastInsertId();
        $pdo->prepare("INSERT INTO track_replacements(track_id,audio_asset_id,status,is_active)
            VALUES(?,?,'pending',0)")->execute([$id,$assetId]);
        $candidateId=(int)$pdo->lastInsertId();
        $children=[];
        for($i=0;$i<4;$i++){
            $proc=proc_open([PHP_BINARY,__DIR__.'/admin-race-worker.php',
                (string)$adminId,(string)$candidateId],[0=>['pipe','r'],1=>['pipe','w'],2=>['pipe','w']],$pipes);
            expect(is_resource($proc),'worker spawned');
            fclose($pipes[0]);$children[]=[$proc,$pipes];
        }
        $codes=[];
        foreach($children as [$proc,$pipes]){
            stream_get_contents($pipes[1]);stream_get_contents($pipes[2]);
            fclose($pipes[1]);fclose($pipes[2]);
            $codes[]=proc_close($proc);
        }
        expect(count(array_filter($codes,static fn(int $code):bool=>$code===0))===1,'Exactly one approve');
        expect(count(array_filter($codes,static fn(int $code):bool=>$code===3))===3,'Three stale/conflicting decisions');
        expect((int)$catalog->findActive('yandex',$raceTrack)['replacement_id']===$candidateId,'One public winner');
    });
    run('Stage 8 disable instantly removes resolved version',function()use($mod,$adminId,$candidate,$catalog,$track):void{
        $mod->replacement($adminId,$candidate,'disable','rights withdrawn',$candidate,false);
        expect($catalog->findActive('yandex',$track)===null,'Disable removes public mapping');
    });
    run('Stage 8: independent clients fail open after explicit disable',function()
        use($config,$track):void{
        $peer=new Application($config);
        $reply=$peer->handle('GET','/api/v1/resolve',['service'=>'yandex','track_id'=>$track],
            ['Authorization'=>'Bearer '.$config['test_api_token']]);
        $result=json_decode($reply->body,true,flags:JSON_THROW_ON_ERROR);
        expect($reply->status===200 && $result['found']===false,'No disabled mapping for independent client');
    });
    run('Stage 8 restore requires explicit fresh rights check, then can be disabled again',function()
        use($mod,$adminId,$candidate,$catalog,$track):void{
        try {
            $mod->replacement($adminId,$candidate,'reactivate','not yet revalidated',0,false);
            throw new RuntimeException('Reactivation accepted without renewed rights review');
        } catch (DomainException $e) {
            expect($e->getMessage()==='approval_requires_rights_and_reason','Rights check');
        }
        expect($catalog->findActive('yandex',$track)===null,'Still disabled without review');
        $mod->replacement($adminId,$candidate,'reactivate','license rechecked manually',0,true);
        expect((int)$catalog->findActive('yandex',$track)['replacement_id']===$candidate,'Explicit reactivation');
        $mod->replacement($adminId,$candidate,'disable','private safety rollback',$candidate,false);
        expect($catalog->findActive('yandex',$track)===null,'Safe subsequent disable');
    });
    $otherTrack=$track.'7';
    $pdo->prepare('INSERT INTO tracks(service,service_track_id,artist,title,duration_ms) VALUES(?,?,?,?,?)')
        ->execute(['yandex',$otherTrack,'Stage8','Same asset',2612]);
    $otherId=(int)$pdo->lastInsertId();
    $pdo->prepare("INSERT INTO track_replacements(track_id,audio_asset_id,status,is_active)
        VALUES(?,?,'pending',0)")->execute([$otherId,$assetId]);
    $otherCandidate=(int)$pdo->lastInsertId();
    run('Stage 8 rejected shared-asset mapping cannot destroy another Track asset',function()use($mod,$adminId,$otherCandidate,$storage,$key):void{
        $mod->replacement($adminId,$otherCandidate,'wrong_track','wrong Yandex ID',0,false);
        expect($storage->exists($key),'Shared asset survives');
    });
    $ownerHash=hash('sha256','stage8-request-'.bin2hex(random_bytes(5)));
    $requestTrack='899'.(string)random_int(100000,999999);
    $requestId=(new TrackRequestService($pdo))->submit([
        'service'=>'yandex','track_id'=>$requestTrack,'artist'=>'Synthetic','title'=>'Stage 8'
    ],$ownerHash)['request_id'];
    run('Stage 8 requested songs are a separate no-MP3 queue',function()use($app,$sessionHeaders,$requestId,$mod,$adminId,$pdo,$ownerHash,$requestTrack):void{
        $view=$app->handle('GET','/admin',['tab'=>'requests'],$sessionHeaders);
        expect($view->status===200 && str_contains($view->body,'https://music.yandex.ru/track/'),'Canonical Yandex link');
        expect(str_contains($view->body,'Уникальных предложений: 1')
            && !str_contains($view->body,$ownerHash),'Private request count without identity leakage');
        $mod->trackRequest($adminId,(int)$requestId,'reviewed','legal version search planned');
        $st=$pdo->prepare('SELECT status FROM track_requests WHERE id=?');$st->execute([$requestId]);
        expect($st->fetchColumn()==='reviewed','Request reviewed without audio upload');
        $retry=(new TrackRequestService($pdo))->submit([
            'service'=>'yandex','track_id'=>$requestTrack,'artist'=>'Synthetic','title'=>'Stage 8'
        ],$ownerHash);
        expect($retry['request_id']===$requestId && $retry['status']==='reviewed',
            'Reviewed suggestion stays reviewed on retry');
    });
    run('Rejected proposal resets public state and same-account resubmission retains moderation history',function()use($app,$sessionHeaders,$pdo,$mod,$adminId):void{
        $track='896'.random_int(100000,999999);$who=hash('sha256','reopen-'.$track);
        $fields=['service'=>'yandex','track_id'=>$track,'artist'=>'Synthetic','title'=>'Reopen rejection'];
        $requests=new TrackRequestService($pdo);$first=$requests->submit($fields,$who);$id=$first['request_id'];
        $mod->trackRequest($adminId,$id,'rejected','No suitable version yet');
        $state=(new Celikom\Application\TrackUploadStatusService($pdo))->state('yandex',$track);
        expect($state['state']==='none' && $state['request_status']==='none' && $state['can_suggest'] && $state['can_upload'],'Rejection returns initial state');
        $page=$app->handle('GET','/admin',['tab'=>'requests','status'=>'rejected','q'=>$track],$sessionHeaders)->body;
        expect(str_contains($page,'#'.$id.' ·'),'Admin retains rejected decision');
        $pdo->prepare("INSERT INTO track_requests(service,service_track_id,uploader_hash,artist,title,status,created_at) VALUES('yandex',?,?,?,?,'rejected',DATE_SUB(UTC_TIMESTAMP(6),INTERVAL 1 DAY))")
            ->execute([$track,hash('sha256','old-other-'.$track),'Synthetic','Older rejected history']);
        $again=$requests->submit($fields,$who);
        expect($again['status']==='pending' && !$again['duplicate'] && $again['request_id']===$id,'Same account can submit again despite unique identity');
        $q=$pdo->prepare('SELECT COUNT(*) FROM track_request_reviews WHERE track_request_id=?');$q->execute([$id]);
        expect((int)$q->fetchColumn()===1,'Decision history survives reopening');
        expect($requests->submit($fields,hash('sha256','reopen-other-'.$track))['duplicate']===true,'Open attempt still deduplicates other users');
        $page=$app->handle('GET','/admin',['tab'=>'requests','status'=>'','q'=>$track],$sessionHeaders)->body;
        expect(str_contains($page,'#'.$id.' ·') && substr_count($page,'class="track-card"')===1,'All-states admin view selects reopened attempt over higher legacy IDs');
        $mod->trackRequest($adminId,$id,'reviewed','Reviewed current attempt');
        $state=(new Celikom\Application\TrackUploadStatusService($pdo))->state('yandex',$track);
        expect($state['state']==='reviewed' && !$state['can_suggest'],'Latest reviewed attempt takes priority over higher rejected IDs');
        $q=$pdo->prepare("SELECT action,reason FROM audit_log WHERE entity_type='track_request' AND entity_id=? ORDER BY id");$q->execute([$id]);$history=$q->fetchAll(PDO::FETCH_ASSOC);
        expect(count($history)===2 && $history[0]['action']==='track_request_rejected' && $history[0]['reason']==='No suitable version yet'
            && $history[1]['action']==='track_request_reviewed','Every moderation decision stays in immutable audit history');
        $q=$pdo->prepare('SELECT reason FROM track_request_reviews WHERE track_request_id=?');$q->execute([$id]);
        expect($q->fetchColumn()==='Reviewed current attempt','Single-row review summary follows the latest decision');
    });
    run('Grouped proposals use unique accounts, popularity order and one atomic group decision',function()use($app,$sessionHeaders,$pdo,$mod,$adminId):void{
        $requests=new TrackRequestService($pdo);$popular='897'.random_int(100000,999999);$other='898'.random_int(100000,999999);
        $fields=['service'=>'yandex','track_id'=>$popular,'artist'=>'Priority','title'=>'Popular'];$last=0;
        for($i=0;$i<3;$i++){
            $who=hash('sha256','priority-'.$popular.'-'.$i);$r=$requests->submit($fields,$who);
            if($last)expect($r['request_id']===$last && $r['duplicate']===true,'New users cannot duplicate a proposal');
            $last=$r['request_id'];expect($requests->submit($fields,$who)['request_id']===$last,'Repeat does not add account');
        }
        // Preserve coverage of pre-existing multi-user history without creating new duplicates through the API.
        for($i=1;$i<3;$i++){
            $pdo->prepare("INSERT INTO track_requests(service,service_track_id,uploader_hash,artist,title) VALUES('yandex',?,?,?,?)")
                ->execute([$popular,hash('sha256','legacy-'.$popular.'-'.$i),'Priority','Popular']);$last=(int)$pdo->lastInsertId();
        }
        $newer=$requests->submit(['service'=>'yandex','track_id'=>$other,'artist'=>'Priority','title'=>'Newer'],hash('sha256','priority-'.$other))['request_id'];
        $page=$app->handle('GET','/admin',['tab'=>'requests','per_page'=>'50'],$sessionHeaders)->body;
        expect(substr_count($page,'<h2 class="track-title">#'.$last.' ·')===1,'One card per requested track');
        expect(str_contains($page,'Уникальных предложений: 3'),'Distinct account demand displayed');
        expect(strpos($page,'<h2 class="track-title">#'.$last.' ·')<strpos($page,'<h2 class="track-title">#'.$newer.' ·'),'Demand outranks recency');
        $mod->trackRequest($adminId,$last,'reviewed','Group reviewed');
        $q=$pdo->prepare("SELECT COUNT(*) FROM track_requests WHERE service_track_id=? AND status='reviewed'");$q->execute([$popular]);expect((int)$q->fetchColumn()===3,'All pending requests reviewed');
        $q=$pdo->prepare('SELECT COUNT(*) FROM track_request_reviews v JOIN track_requests r ON r.id=v.track_request_id WHERE r.service_track_id=?');$q->execute([$popular]);expect((int)$q->fetchColumn()===3,'History for each requester preserved');
    });
    run('Bulk moderation full synthetic HTTP acceptance: confirmation, partial conflict, history and shared media safety',
        function() use($app,$pdo,$storage,$catalog,$adminId,$actionHeaders,$csrf):void {
        // All fixtures are confined to the disposable test DB above.
        $keys = [];
        $makeAsset = static function() use($pdo,$storage,&$keys):array {
            $data = random_bytes(2048);
            $hash = hash('sha256',$data);
            $key = 'audio/bulk-ci-'.$hash.'.mp3';
            $stream = fopen('php://temp','w+b');
            try {
                fwrite($stream,$data); rewind($stream); $storage->put($key,$stream);
            } finally { fclose($stream); }
            $keys[] = $key;
            $pdo->prepare('INSERT INTO audio_assets(storage_driver,storage_key,sha256,mime_type,size_bytes,duration_ms)
                VALUES(?,?,?,?,?,?)')->execute(['local',$key,$hash,'audio/mpeg',strlen($data),2612]);
            return [(int)$pdo->lastInsertId(),$key,$hash];
        };
        $makeCandidate = static function(int $asset) use($pdo):array {
            $track = '896'.random_int(100000000,999999999);
            $pdo->prepare('INSERT INTO tracks(service,service_track_id,artist,title,duration_ms)
                VALUES(?,?,?,?,?)')->execute(['yandex',$track,'Bulk CI','Synthetic',2612]);
            $id = (int)$pdo->lastInsertId();
            $pdo->prepare("INSERT INTO track_replacements(track_id,audio_asset_id,status,is_active)
                VALUES(?,?,'pending',0)")->execute([$id,$asset]);
            return [(int)$pdo->lastInsertId(),$track];
        };
        $post = static fn(string $route,array $form) => $app->handle('POST','/admin/bulk/'.$route,
            headers:$actionHeaders,body:http_build_query(['csrf'=>$csrf]+$form));
        $state = static function(int $id) use($pdo):array {
            $q=$pdo->prepare('SELECT status,version,is_active FROM track_replacements WHERE id=?');
            $q->execute([$id]); return $q->fetch(PDO::FETCH_ASSOC) ?: [];
        };
        $tombstone = static function(int $id) use($pdo):string {
            $q=$pdo->prepare('SELECT cleanup_status FROM bulk_moderation_tombstones WHERE replacement_id=?');
            $q->execute([$id]); return (string)$q->fetchColumn();
        };
        try {
            [$sharedAsset,$sharedKey] = $makeAsset();
            [$uniqueAsset,$uniqueKey] = $makeAsset();
            [$historyAsset,$historyKey,$historyHash] = $makeAsset();
            [$active,$activeTrack] = $makeCandidate($sharedAsset);
            [$shared,$sharedTrack] = $makeCandidate($sharedAsset);
            [$unique,$uniqueTrack] = $makeCandidate($uniqueAsset);
            [$history,$historyTrack] = $makeCandidate($historyAsset);
            $pdo->prepare('INSERT INTO upload_submissions(uploader_hash,request_id,service,service_track_id,sha256,replacement_id)
                VALUES(?,?,?,?,?,?)')->execute([hash('sha256','bulk-ci-'.$history),
                    '10000000-0000-4000-8000-'.str_pad((string)$history,12,'0',STR_PAD_LEFT),
                    'yandex',$historyTrack,$historyHash,$history]);

            $approval=['bulk_action'=>'approve','selected'=>[$active=>'1:0',$shared=>'1:0']];
            expect($app->handle('POST','/admin/bulk/preview',headers:$actionHeaders,
                body:http_build_query($approval))->status===403,'Bulk preview requires CSRF');
            expect($app->handle('GET','/admin/bulk/preview',headers:$actionHeaders)->status===405,'Bulk preview is POST only');
            $preview=$post('preview',$approval);
            expect($preview->status===200 && str_contains($preview->body,'confirm_batch'),'Preview is a separate confirmation');
            expect($state($active)['status']==='pending' && $state($shared)['status']==='pending','Preview does not mutate');
            expect($post('execute',$approval+['rights_confirmed'=>'1'])->status===400,'Explicit batch confirmation required');
            expect($post('execute',$approval+['confirm_batch'=>'1'])->status===409,'Approval requires rights');
            $pdo->prepare('UPDATE track_replacements SET version=version+1 WHERE id=?')->execute([$shared]);
            $partial=$post('execute',$approval+['confirm_batch'=>'1','rights_confirmed'=>'1']);
            expect($partial->status===207,'Stale row produces partial conflict');
            expect((int)$catalog->findActive('yandex',$activeTrack)['replacement_id']===$active,'Approved mapping activated');
            expect($state($shared)['status']==='pending' && $catalog->findActive('yandex',$sharedTrack)===null,'Stale mapping untouched');
            $reject=['bulk_action'=>'reject','selected'=>[$shared=>'2:0',$history=>'1:0'],
                'reject_category'=>'bad_quality','confirm_batch'=>'1'];
            expect($post('preview',$reject)->status===200 && $post('execute',$reject)->status===200,'Reject two candidates');
            expect($state($shared)['status']==='rejected' && $state($history)['status']==='rejected','Rejection persisted');
            $delete=['bulk_action'=>'delete','selected'=>[$shared=>'3:0',$unique=>'1:0',$history=>'2:0']];
            expect($post('preview',$delete)->status===200,'Owner delete preview');
            $pdo->prepare("UPDATE admins SET role='moderator' WHERE id=?")->execute([$adminId]);
            try {
                expect($post('execute',$delete+['confirm_batch'=>'1','confirm_count'=>'3'])->status===403,'Moderator cannot delete');
            } finally { $pdo->prepare("UPDATE admins SET role='owner' WHERE id=?")->execute([$adminId]); }
            expect($post('execute',$delete+['confirm_batch'=>'1','confirm_count'=>'2'])->status===400,'Delete count must match');
            $removed=$post('execute',$delete+['confirm_batch'=>'1','confirm_count'=>'3']);
            expect($removed->status===200,'All three inactive candidates handled');
            expect($state($shared)===[] && $tombstone($shared)==='shared' && $storage->exists($sharedKey),'Shared audio retained');
            expect($state($unique)===[] && $tombstone($unique)==='done' && !$storage->exists($uniqueKey),'Unreferenced candidate cleaned');
            expect($state($history)['status']==='rejected' && $tombstone($history)==='retained_history'
                && $storage->exists($historyKey),'Referenced history archived without losing media');
            $q=$pdo->prepare('SELECT COUNT(*) FROM upload_submissions WHERE replacement_id=?');
            $q->execute([$history]); expect((int)$q->fetchColumn()===1,'Upload history preserved');
            expect($post('preview',['bulk_action'=>'delete','selected'=>[$history=>'3:0']])->status===409,'Archived row excluded');
            expect($post('execute',['bulk_action'=>'delete','selected'=>[$active=>'2:'.$active],
                'confirm_batch'=>'1','confirm_count'=>'1'])->status===409,'Active mapping cannot be bulk deleted');
            expect((int)$catalog->findActive('yandex',$activeTrack)['replacement_id']===$active,'Active shared mapping preserved');
            $q=$pdo->prepare("SELECT action,after_json FROM audit_log WHERE admin_id=? AND entity_type='track_replacement'
                AND entity_id IN (?,?,?,?) AND JSON_EXTRACT(after_json,'$.batch_id') IS NOT NULL");
            $q->execute([$adminId,$active,$shared,$unique,$history]);
            $rows=$q->fetchAll(PDO::FETCH_ASSOC);
            expect(count($rows)===6,'Each successful decision has a batch audit; stale/denied operations have none');
            $actions=array_count_values(array_column($rows,'action'));
            expect(($actions['replacement_approve']??0)===1 && ($actions['replacement_bad_quality']??0)===2
                && ($actions['replacement_bulk_delete']??0)===2 && ($actions['replacement_bulk_archive']??0)===1,
                'Audits preserve actual decision types');
        } finally {
            foreach($keys as $key) if($storage->exists($key)) $storage->delete($key);
        }
    });
    run('Stage 8 all committed admin decisions include audit',function()use($pdo,$adminId):void{
        $q=$pdo->prepare('SELECT COUNT(*) FROM audit_log WHERE admin_id=?');$q->execute([$adminId]);
        expect((int)$q->fetchColumn()>=4,'Audited approved, disabled, rejected and reviewed');
    });
    run('Stage 8 operational overview and audited CSV use real data only',function()use($app,$sessionHeaders,$actionHeaders,$csrf,$pdo,$adminId):void{
        $date=Celikom\Support\MoscowTime::today();
        $overview=$app->handle('GET','/admin',['tab'=>'overview','from'=>$date,'to'=>$date],$sessionHeaders);
        expect($overview->status===200 && str_contains($overview->body,'Операционный обзор'),'Overview ready');
        expect(str_contains($overview->body,'Агрегированные события')
            || str_contains($overview->body,'Нули не подставляются'),'No fabricated metrics');
        expect($app->handle('POST','/admin/export',headers:$actionHeaders,body:'csrf=bad')->status===403,'CSV CSRF required');
        $csv=$app->handle('POST','/admin/export',headers:$actionHeaders,body:http_build_query(['csrf'=>$csrf]));
        expect($csv->status===200 && str_contains($csv->body,'created_at_moscow,admin,action'),'Private CSV');
        $q=$pdo->prepare("SELECT COUNT(*) FROM audit_log WHERE admin_id=? AND action='audit_csv_export'");
        $q->execute([$adminId]);
        expect((int)$q->fetchColumn()===1,'Export logged');
    });
    run('Stage 8 auth logout revokes session immediately',function()use($app,$sessionHeaders,$actionHeaders,$csrf):void{
        $resp=$app->handle('POST','/admin/logout',headers:$actionHeaders,body:http_build_query(['csrf'=>$csrf]));
        expect($resp->status===303,'Logout');
        expect($app->handle('GET','/admin',headers:$sessionHeaders)->status===303,'Token revoked');
    });
    fwrite(STDOUT,"CELIKOM Stage 8 isolated moderation/security passed.\n");
}finally{
    unlink($path);
    $storage->delete($key);
}
