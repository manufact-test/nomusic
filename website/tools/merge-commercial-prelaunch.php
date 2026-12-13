<?php
declare(strict_types=1);
/** Offline only: stdout is a proposed snapshot, not an import or a publication. */
if(PHP_SAPI!=='cli'||$argc!==2||!is_file($argv[1])||is_link($argv[1])||filesize($argv[1])>131072){
    fwrite(STDERR,"Usage: php merge-commercial-prelaunch.php CURRENT_CONTENT_FAQ_SNAPSHOT.json\n");exit(2);
}
require dirname(__DIR__).'/app/bootstrap.php';
require dirname(__DIR__).'/app/src/CommercialDraftMerge.php';
$base=dirname(__DIR__);
try{
    $current=json_decode(file_get_contents($argv[1]),true,512,JSON_THROW_ON_ERROR);
    $candidate=json_decode(file_get_contents($base.'/app/Config/commercial-prelaunch-draft.json'),true,512,JSON_THROW_ON_ERROR);
    $out=\Celikom\Website\CommercialDraftMerge::merge(
        file_get_contents($base.'/app/Templates/site-v10.html'),
        file_get_contents($base.'/app/Config/content-fields-v10.json'),
        file_get_contents($base.'/database/seeds/faq-v10.json'),
        $current,$candidate
    );
    echo json_encode($out,JSON_THROW_ON_ERROR|JSON_UNESCAPED_UNICODE|JSON_PRETTY_PRINT|JSON_UNESCAPED_SLASHES)."\n";
}catch(\Throwable $e){fwrite(STDERR,"Merge refused: ".$e->getMessage()."\n");exit(1);}
