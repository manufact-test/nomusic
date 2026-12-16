<?php
declare(strict_types=1);
/** Owner-operated CLI from verified source checkout. Never use as an HTTP route. */
if(PHP_SAPI!=='cli')exit(2);
if(!in_array($argc,[4,7],true) || !in_array($argv[1],['--plan','--save-draft','--plan-preserve','--save-draft-preserve'],true) ||
   (str_starts_with($argv[1],'--plan')&&$argc!==4)||(str_starts_with($argv[1],'--save-draft')&&$argc!==7)){
    fwrite(STDERR,"Usage: stage-commercial-draft.php --plan PRIVATE_APP PUBLIC_DIR OR --save-draft PRIVATE_APP PUBLIC_DIR PLAN_SHA256 ACTOR_ID PRIVATE_BACKUP_DIR\n");exit(2);
}
try{
    $preserve=str_ends_with($argv[1],'-preserve');
    $planning=str_starts_with($argv[1],'--plan');
    $base=dirname(__DIR__);
    $app=realpath($argv[2]);$public=realpath($argv[3]);
    if(!is_string($app)||!is_string($public)||!is_dir($app)||!is_dir($public)||
       $app===$public||str_starts_with($app,$public.'/')||str_starts_with($public,$app.'/'))
        throw new RuntimeException('Separate private app and public roots required');
    require $app.'/bootstrap.php';
    require_once $base.'/app/src/CommercialDraftMerge.php';
    require_once $base.'/app/src/CommercialDraftStage.php';
    $paths=['Templates/site-v10.html','Config/content-fields-v10.json'];
    foreach($paths as $p)if(!hash_equals(hash_file('sha256',$base.'/app/'.$p),hash_file('sha256',$app.'/'.$p)))
        throw new RuntimeException('Live approved template/manifest differs from candidate');
    $seedPath=dirname($app).'/database/seeds/faq-v10.json';
    if(!hash_equals(hash_file('sha256',$base.'/database/seeds/faq-v10.json'),hash_file('sha256',$seedPath)))
        throw new RuntimeException('Live approved FAQ seed differs from candidate');
    $t=file_get_contents($app.'/'.$paths[0]);$m=file_get_contents($app.'/'.$paths[1]);$s=file_get_contents($seedPath);
    $candidate=json_decode(file_get_contents($base.'/app/Config/commercial-prelaunch-draft.json'),true,512,JSON_THROW_ON_ERROR);
    if($planning){
        // A live read-only check must not create or alter the lock file.
        $lock=getenv('CELIKOM_SITE_WRITE_GATE_FILE');
        if(!is_string($lock)||!is_file($lock)||is_link($lock)||(fileperms($lock)&0777)!==0600)
            throw new RuntimeException('Existing private CMS lock required');
    }
    $gate=\Celikom\Website\CmsWriteQuiescence::snapshot($public);
    try{
        $pdo=\Celikom\Website\Database::connect(\Celikom\Website\CmsConfig::databaseSettings());
        if($planning){
            $pdo->exec('SET SESSION TRANSACTION READ ONLY');
            $result=\Celikom\Website\CommercialDraftStage::plan($pdo,$gate,$app,$t,$m,$s,$candidate,$preserve)['report'];
        }else{
            if(!ctype_digit($argv[5]))throw new RuntimeException('Numeric CMS actor required');
            $media=getenv('CELIKOM_SITE_MEDIA_DIR');
            if(!is_string($media)||!is_dir($media))throw new RuntimeException('Private CMS media directory required');
            $result=\Celikom\Website\CommercialDraftStage::save($pdo,$gate,$app,$t,$m,$s,$candidate,$argv[4],(int)$argv[5],
                $argv[6],$media,$public,\Celikom\Website\CmsFullDbBackup::keyFromEnv(),$preserve);
        }
        echo json_encode($result,JSON_THROW_ON_ERROR)."\n";
    }finally{$gate->release();}
}catch(\Throwable $e){
    // Exception messages from SQL/config may contain private environment info.
    // Only fixed, reviewed reasons or validated field identifiers are reported.
    $message=$e->getMessage();
    $safe=['Separate private app and public roots required','Live approved template/manifest differs from candidate',
    'Live approved FAQ seed differs from candidate','Only a protected staging CMS is allowed',
    'Existing reviewed publication and draft required','Owner has unpublished draft edits; reconcile separately',
    'Stale or invalid preflight digest','Active CMS actor required','Publication changed before draft save',
    'Concurrent draft save refused','Existing stable installation link missing','Numeric CMS actor required','Existing private CMS lock required','Private CMS media directory required','Backup does not match planned publication','CMS changed after backup; no write'];
    $reason=in_array($message,$safe,true)||preg_match('/^Owner (?:content conflict: [a-z0-9.]+|FAQ conflict: faq-question-[0-9]+\/[a-z_]+|FAQ ID conflict: faq-question-[0-9]+)$/D',$message)?$message:'Protected CMS preflight or save refused; inspect privately';
    fwrite(STDERR,$reason."\n");exit(1);
}
