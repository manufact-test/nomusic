<?php
declare(strict_types=1);
require __DIR__.'/smoke.php';
use Celikom\Database\Connection;
use Celikom\Database\MigrationRunner;
use Celikom\Update\UpdateDeliveryService;
use Celikom\Update\UpdateDeliveryAdminView;
$config=require dirname(__DIR__).'/config/app.php';
if(!str_starts_with($config['db_name'],'celikom_test'))throw new RuntimeException('disposable_update_delivery_only');
$pdo=Connection::open($config);(new MigrationRunner($pdo,dirname(__DIR__).'/migrations'))->run();
$users=[];
try {
    run('Update outcome is per authenticated device, replay safe, ordered and retains failure on recovery',function()use($pdo,&$users):void{
        $pdo->prepare('INSERT INTO users(email,password_hash) VALUES (?,?)')->execute(['updates-'.bin2hex(random_bytes(8)).'@example.invalid','fixture']);
        $user=(int)$pdo->lastInsertId();$users[]=$user;
        $device='11111111-1111-4111-8111-111111111111';$other='22222222-2222-4222-8222-222222222222';
        foreach([$device,$other] as $id)$pdo->prepare('INSERT INTO user_devices(user_id,installation_id) VALUES (?,?)')->execute([$user,$id]);
        $service=new UpdateDeliveryService($pdo);
        $session=['user_id'=>$user,'installation_id'=>$device];
        $data=['kind'=>'celikom','identity'=>str_repeat('a',64),'target'=>'0.24.88','current'=>'0.24.87.0',
            'attempt_id'=>'33333333-3333-4333-8333-333333333333','attempts'=>1,'failures'=>1,'stage'=>'failed',
            'reason'=>'NETWORK_UNAVAILABLE','last_failure'=>'NETWORK_UNAVAILABLE','revision'=>2,
            'started_at'=>gmdate('c',time()-60),'updated_at'=>gmdate('c'),'retry_at'=>gmdate('c',time()+30)];
        $service->receive($session,$data);$service->receive($session,$data);
        expect((int)$pdo->query('SELECT COUNT(*) FROM update_deliveries WHERE user_id='.$user)->fetchColumn()===1,'retry deduplicates');
        $service->receive(['user_id'=>$user,'installation_id'=>$other],$data);
        expect((int)$pdo->query('SELECT COUNT(*) FROM update_deliveries WHERE user_id='.$user)->fetchColumn()===2,'second device remains separate');
        $success=[...$data,'revision'=>4,'attempts'=>2,'stage'=>'success','reason'=>'','current'=>'0.24.88.0','retry_at'=>null];
        $service->receive($session,$success);$service->receive($session,$data);
        $q=$pdo->prepare('SELECT stage,failures,revision,last_failure FROM update_deliveries WHERE user_id=? AND installation_id=?');$q->execute([$user,$device]);$r=$q->fetch(PDO::FETCH_ASSOC);
        expect($r['stage']==='success'&&(int)$r['revision']===4&&(int)$r['failures']===1&&$r['last_failure']==='NETWORK_UNAVAILABLE','late failure cannot replace acknowledged success');
        $html=(new UpdateDeliveryAdminView($pdo))->render(['target'=>'0.24.88','update_kind'=>'celikom']);
        expect(str_contains($html,'Установилось после повторной попытки')&&str_contains($html,$device)&&str_contains($html,$other)&&str_contains($html,'NETWORK_UNAVAILABLE'),'admin identifies recovered and failed devices separately');
        $pdo->prepare('UPDATE update_deliveries SET last_contact_at=UTC_TIMESTAMP()-INTERVAL 31 MINUTE WHERE user_id=? AND installation_id=?')->execute([$user,$device]);
        $silentHtml=(new UpdateDeliveryAdminView($pdo))->render(['target'=>'0.24.88','update_kind'=>'celikom']);
        expect(str_contains($silentHtml,'Установилось после повторной попытки<br><small>Последний отчёт более 30 минут назад</small>'),
            'Old report is separate information and cannot undo verified installation');
        expect(!str_contains($silentHtml,'Нет связи'),'No claim of a network outage from an old account report');
        $service->receive($session,$success);
        $freshHtml=(new UpdateDeliveryAdminView($pdo))->render(['target'=>'0.24.88','update_kind'=>'celikom']);
        expect(!str_contains($freshHtml,'Последний отчёт более 30 минут назад'),'New report clears stale note');
        $newTarget=[...$success,'identity'=>str_repeat('b',64),'target'=>'0.24.89','current'=>'0.24.89.0','revision'=>1];
        $service->receive($session,$newTarget);
        $newHtml=(new UpdateDeliveryAdminView($pdo))->render(['update_kind'=>'celikom']);
        expect(str_contains($newHtml,$other)&&str_contains($newHtml,'TARGET_NOT_RECEIVED'),
            'device which never acknowledged a new target remains visible');
        foreach([['target'=>'https://signed.invalid/token'],['reason'=>'<script>'],['attempts'=>-1],['stage'=>'audio_authorized']] as $invalid){
            try{UpdateDeliveryService::normalize([...$data,...$invalid]);throw new RuntimeException('unsafe_report_accepted');}catch(InvalidArgumentException){}
        }
        $manual=[...$data,'identity'=>str_repeat('c',64),'target'=>'0.24.93','current'=>'0.24.94.0',
            'stage'=>'success','reason'=>'NEWER_VERSION_VERIFIED','revision'=>3];
        $service->receive($session,$manual);
        $manualView=(new UpdateDeliveryAdminView($pdo))->render(['update_kind'=>'celikom','target'=>'0.24.93']);
        expect(str_contains($manualView,'Установлена более новая версия'),'Newer verified install is distinct from exact target installation');
        $service->receive($session,[...$manual,'stage'=>'waiting','reason'=>'','revision'=>2]);
        $q=$pdo->prepare('SELECT stage FROM update_deliveries WHERE user_id=? AND installation_id=? AND identity_hash=?');
        $q->execute([$user,$device,$manual['identity']]);expect($q->fetchColumn()==='success','Late waiting cannot undo verified newer install');
        $foreign=['user_id'=>$user,'installation_id'=>'44444444-4444-4444-8444-444444444444'];
        try{$service->receive($foreign,$data);throw new RuntimeException('foreign_device_accepted');}catch(InvalidArgumentException){}
        $config=require dirname(__DIR__).'/config/app.php';$config['auth_enabled']=true;
        expect((new \Celikom\Application($config))->handle('POST','/api/v1/update-delivery',[],[],json_encode($data))->status===401,'anonymous update reports forbidden');
    });
} finally {
    foreach($users as $user){$pdo->prepare('DELETE FROM update_deliveries WHERE user_id=?')->execute([$user]);$pdo->prepare('DELETE FROM user_devices WHERE user_id=?')->execute([$user]);$pdo->prepare('DELETE FROM users WHERE id=?')->execute([$user]);}
}
