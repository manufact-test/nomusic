<?php
declare(strict_types=1);
require dirname(__DIR__).'/app/bootstrap.php';
require dirname(__DIR__).'/app/src/CommercialDraftMerge.php';
$base=dirname(__DIR__);
$t=file_get_contents($base.'/app/Templates/site-v10.html');
$m=file_get_contents($base.'/app/Config/content-fields-v10.json');
$s=file_get_contents($base.'/database/seeds/faq-v10.json');
$d=json_decode(file_get_contents($base.'/app/Config/commercial-prelaunch-draft.json'),true,512,JSON_THROW_ON_ERROR);
$merge=fn(array $current)=>\Celikom\Website\CommercialDraftMerge::merge($t,$m,$s,$current,$d);
$owner=['content'=>['hero.title.first'=>'Редакция владельца.'],'faq'=>['updates'=>['faq-question-28'=>['answer'=>'Собственный ответ владельца.']]]];
$out=$merge($owner);
if($out['content']['hero.title.first']!==$owner['content']['hero.title.first']||
   $out['faq']['updates']['faq-question-28']!==$owner['faq']['updates']['faq-question-28']||
   $merge($out)!==$out||count($out['faq']['new_items'])!==9)throw new RuntimeException('Merge lost owner changes or is not idempotent');
foreach([
 ['content'=>['seo.title'=>'Другой заголовок владельца'],'faq'=>[]],
 ['content'=>[],'faq'=>['updates'=>['faq-question-08'=>['answer'=>'Другая цена владельца.']]]],
 ['content'=>[],'faq'=>['new_items'=>[array_replace($d['faq']['new_items'][0],['answer'=>'Свой вопрос'])]]]
] as $conflict){
    try{$merge($conflict);}catch(RuntimeException $e){if(str_starts_with($e->getMessage(),'Owner '))continue;throw $e;}
    throw new RuntimeException('Conflict was silently overwritten');
}
echo "COMMERCIAL_OFFLINE_MERGE_PRESERVES_OWNER_AND_REFUSES_CONFLICTS_PASS\n";
