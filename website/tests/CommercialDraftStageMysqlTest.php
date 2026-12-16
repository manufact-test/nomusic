<?php
declare(strict_types=1);
require dirname(__DIR__).'/app/bootstrap.php';
use Celikom\Website\{CmsConfig,Database,CmsDraftStore,CmsRevisions,CmsWriteQuiescence,CommercialDraftStage};
function check(bool $ok,string $why):void{if(!$ok)throw new RuntimeException($why);}
function reject(callable $fn,string $why):void{
    try{$fn();}catch(RuntimeException $e){if(str_contains($e->getMessage(),$why))return;throw $e;}
    throw new RuntimeException('Expected rejection: '.$why);
}
if(getenv('CI')!=='true'||getenv('CELIKOM_SITE_DB_NAME')!=='celikom_commercial_test'||
   getenv('CELIKOM_SITE_DB_HOST')!=='127.0.0.1')throw new RuntimeException('Disposable CI database only');
$b=dirname(__DIR__);
$pdo=Database::connect(CmsConfig::databaseSettings());
$schema=preg_replace('/^--.*$/m','',file_get_contents($b.'/database/migrations/001_website_cms.sql'));
foreach(explode(';',$schema)as $ddl)if(trim($ddl)!=='')$pdo->exec(trim($ddl));
$pdo->prepare('INSERT INTO admin_users(username,password_hash,is_active) VALUES(?,?,1)')->execute(['fixture',password_hash('fixture-only-password',PASSWORD_DEFAULT)]);
$actor=(int)$pdo->lastInsertId();
$t=file_get_contents($b.'/app/Templates/site-v10.html');$m=file_get_contents($b.'/app/Config/content-fields-v10.json');$s=file_get_contents($b.'/database/seeds/faq-v10.json');
$c=json_decode(file_get_contents($b.'/app/Config/commercial-prelaunch-draft.json'),true,512,JSON_THROW_ON_ERROR);
$owner=['content'=>['hero.title.first'=>'Редакция владельца.'],'faq'=>['updates'=>['faq-question-28'=>['answer'=>'Ответ владельца.']]]];
$v=CmsDraftStore::save($pdo,$actor,0,$owner);
$p=CmsRevisions::publish($pdo,$actor,$v,'Fixture baseline',$t,$m,$s);
$before=CmsRevisions::publishedPage($pdo,$t,$m,$s);
$base=sys_get_temp_dir().'/celikom-stage-test-'.bin2hex(random_bytes(6));
mkdir($base,0700);mkdir($base.'/private',0700);mkdir($base.'/public',0700);mkdir($base.'/private/app',0700);mkdir($base.'/private/backup',0700);mkdir($base.'/private/media',0700);
$key=random_bytes(32);
$app=$base.'/private/app';$marker=$app.'/staging-approved.php';
file_put_contents($marker,"<?php\nreturn 'CELIKOM_PRIVATE_OWNER_REVIEW_ONLY';\n");chmod($marker,0600);
putenv('CELIKOM_SITE_WRITE_GATE_FILE='.$base.'/private/.celikom-cms-writes.lock');
$gate=CmsWriteQuiescence::snapshot($base.'/public');
try{
    $plan=fn()=>CommercialDraftStage::plan($pdo,$gate,$app,$t,$m,$s,$c);
    $save=fn($hash,$id=null,$bundle=null)=>CommercialDraftStage::save($pdo,$gate,$app,$t,$m,$s,$c,$hash,$id??$actor,
        $bundle??$base.'/private/backup',$base.'/private/media',$base.'/public',$key);
    $pdo->exec('SET SESSION TRANSACTION READ ONLY');
    $a=$plan();$hash=$a['report']['plan_sha256'];
    // Prove the same read-only connection can plan but cannot change CMS rows.
    $blocked=false;
    try{$pdo->exec('UPDATE content_drafts SET optimistic_version=optimistic_version+1 WHERE id=1');}
    catch(PDOException $e){$blocked=true;}
    check($blocked,'Read-only preflight SQL accepted a write');
    $pdo->exec('SET SESSION TRANSACTION READ WRITE');
    check($a['report']['changed']&&$a['report']['published_id']===$p&&$a['report']['draft_version']===$v,'Bad plan');
    check(CmsDraftStore::get($pdo)['version']===$v&&CmsRevisions::publishedId($pdo)===$p,'Plan wrote DB');
    reject(fn()=>$save(str_repeat('0',64)),'Stale or invalid');
    reject(fn()=>$save($hash,999999),'Active CMS actor');
    $unsaved=$owner;$unsaved['content']['hero.title.first']='Неопубликованная правка';
    $v2=CmsDraftStore::save($pdo,$actor,$v,$unsaved);
    reject($plan,'Owner has unpublished draft edits');
    // Explicit preserve mode may combine a nonconflicting unpublished edit, never publish it.
    $preservePlan=CommercialDraftStage::plan($pdo,$gate,$app,$t,$m,$s,$c,true);
    check($preservePlan['report']['unpublished_owner_edits']&&$preservePlan['merged']['content']['hero.title.first']==='Неопубликованная правка','Unpublished owner edit lost');
    $preserved=CommercialDraftStage::save($pdo,$gate,$app,$t,$m,$s,$c,$preservePlan['report']['plan_sha256'],$actor,
        $base.'/private/backup',$base.'/private/media',$base.'/public',$key,true);
    check($preserved['saved']&&CmsDraftStore::get($pdo)['content']['hero.title.first']==='Неопубликованная правка'&&
        CmsRevisions::publishedId($pdo)===$p&&CmsRevisions::publishedPage($pdo,$t,$m,$s)===$before,'Preserve mode changed publication');
    $conflict=$owner;$conflict['content']['seo.title']='Другой SEO владельца';
    $conflictVersion=CmsDraftStore::save($pdo,$actor,$preserved['draft_version'],$conflict);
    reject(fn()=>CommercialDraftStage::plan($pdo,$gate,$app,$t,$m,$s,$c,true),'Owner content conflict');
    $v3=CmsDraftStore::save($pdo,$actor,$conflictVersion,$owner);
    reject(fn()=>$save($hash),'Stale or invalid');
    file_put_contents($app.'/release-approved.php','blocked');
    reject($plan,'Only a protected staging CMS');
    unlink($app.'/release-approved.php');
    reject(fn()=>$save($plan()['report']['plan_sha256'],null,$base.'/public'),'owner-only private folder');
    check(CmsDraftStore::get($pdo)['version']===$v3,'Failed backup mutated draft');
    $result=$save($plan()['report']['plan_sha256']);
    $backup=$base.'/private/backup/'.$result['backup_manifest'];
    check(is_file($backup)&&\Celikom\Website\CmsConsistentBackup::inspect($backup,$key,$base.'/public')['published_id']===$p,'Verified backup missing');
    check($result['saved']&&$result['draft_version']===$v3+1,'Draft not staged');
    $after=CmsDraftStore::get($pdo);
    check($after['content']['hero.title.first']===$owner['content']['hero.title.first']&&
        $after['faq']['updates']['faq-question-28']===$owner['faq']['updates']['faq-question-28'],'Owner content lost');
    check(count($after['faq']['new_items'])===9,'FAQ candidate missing');
    check(CmsRevisions::publishedId($pdo)===$p&&CmsRevisions::publishedPage($pdo,$t,$m,$s)===$before,'Staging published changes');
    check((int)$pdo->query('SELECT COUNT(*) FROM content_revisions')->fetchColumn()===1,'Revision history modified');
    // Simulate explicit owner publication in disposable DB only, followed by restore.
    $published=CmsRevisions::publish($pdo,$actor,$result['draft_version'],'Fixture commercial publication',$t,$m,$s);
    check(is_int($published)&&str_contains(CmsRevisions::publishedPage($pdo,$t,$m,$s),'50% на 12 месяцев'),'Owner publication failed');
    $again=$plan();
    check(!$again['report']['changed']&&!$save($again['report']['plan_sha256'])['saved'],'No-op changed draft');
    $restored=CmsRevisions::restore($pdo,$actor,$p,$published,'Fixture rollback',$t,$m,$s);
    check(is_int($restored)&&CmsRevisions::publishedPage($pdo,$t,$m,$s)===$before,'Rollback lost original');
    check((int)$pdo->query('SELECT COUNT(*) FROM content_revisions')->fetchColumn()===3,'Immutable revision history lost');
    echo "COMMERCIAL_MYSQL_STAGE_STALE_GUARDS_OWNER_PUBLISH_ROLLBACK_PASS\n";
}finally{
    $gate->release();unlink($marker);unlink($base.'/private/.celikom-cms-writes.lock');
    foreach(glob($base.'/private/backup/*') as $file)unlink($file);
    rmdir($base.'/private/backup');rmdir($base.'/private/media');rmdir($app);rmdir($base.'/private');rmdir($base.'/public');rmdir($base);
}
