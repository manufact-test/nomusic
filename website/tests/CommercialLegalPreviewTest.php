<?php
declare(strict_types=1);
require dirname(__DIR__).'/app/bootstrap.php';
use Celikom\Website\CommercialLegalPreview;
$root=dirname(__DIR__);
$draft=json_decode(file_get_contents($root.'/app/Config/commercial-prelaunch-draft.json'),true,512,JSON_THROW_ON_ERROR);
$before=\Celikom\Website\CmsV10OwnerMotion::apply(\Celikom\Website\CmsEditor::validate(
    file_get_contents($root.'/app/Templates/site-v10.html'),file_get_contents($root.'/app/Config/content-fields-v10.json'),
    file_get_contents($root.'/database/seeds/faq-v10.json'),$draft));
$html=CommercialLegalPreview::footer($before);
$footer=substr($html,strpos($html,'<footer'),strpos($html,'</footer>')-strpos($html,'<footer'));
$keys=['privacy','terms','payment','contacts'];
foreach($keys as $key){
    if(substr_count($footer,'href="/admin/?view=legal&amp;doc='.$key.'"')!==1)throw new RuntimeException('Footer link missing');
    $page=CommercialLegalPreview::page($key);
    if(!str_contains($page,'noindex,nofollow,noarchive')||!str_contains($page,'Закрытый черновик')||
       !str_contains($page,'Перед публикацией необходимо подтвердить')||substr_count($page,'aria-current="page"')!==1)
        throw new RuntimeException('Unsafe or incomplete draft');
}
foreach(['mailto:celikom.music@proton.me','https://www.instagram.com/celikom.music/','https://t.me/celikom_music'] as $url){
    if(substr_count($html,'href="'.$url.'"')!==1||substr_count(CommercialLegalPreview::page('contacts'),'href="'.$url.'"')!==1)
        throw new RuntimeException('Confirmed contact link missing');
}
if(!str_contains($html,'Если в карточке Android доступна кнопка скачивания')||str_contains($html,'Версия для Android проходит тестирование. После принятия релиза'))throw new RuntimeException('Outdated Android FAQ');
$ownerText='Независимая редакция владельца инструкции Android.';
$ownerBefore=str_replace('Версия для Android проходит тестирование. После принятия релиза в разделе «Установка» появятся официальный APK и инструкция. Не устанавливай случайные APK из сторонних источников.',$ownerText,$before);
$ownerAfter=CommercialLegalPreview::footer($ownerBefore);
if(!str_contains($ownerAfter,$ownerText)||str_contains($ownerAfter,'Если в карточке Android доступна кнопка скачивания'))throw new RuntimeException('Owner FAQ edit overwritten');
$pay=CommercialLegalPreview::page('payment');
foreach(['Автоматизированные возвраты','Оплата пока закрыта','предотвращать повторные выплаты','/paysupport'] as $phrase)
    if(!str_contains($pay,$phrase))throw new RuntimeException('Refund draft lost required guard');
foreach([null,[], '../privacy','unknown'] as $id)if(CommercialLegalPreview::allowed($id))throw new RuntimeException('Unknown page accepted');
foreach(['id="subscription"','id="subscription-title"','$2,99','72 часа','до 20%','50%','Ссылка после публикации','Оплата пока закрыта','celikom-install-three'] as $required)
    if(!str_contains($html,$required))throw new RuntimeException('Commercial presentation missing: '.$required);
if(substr_count($html,'/downloads/windows/CELIKOM-Windows-stable.exe')!==substr_count($before,'/downloads/windows/CELIKOM-Windows-stable.exe')||
   substr_count($html,'/downloads/android/CELIKOM-Android-stable.apk')!==substr_count($before,'/downloads/android/CELIKOM-Android-stable.apk')||
   str_contains($html,'/downloads/android/a1-owner/latest.apk')||str_contains($html,'href="https://chromewebstore.google.com/')||
   str_contains($html,'href="https://t.me/CELIKOM'))throw new RuntimeException('Unapproved download or payment link');
if(substr_count($html,'class="faq-item"')!==37||!str_contains($html,'/downloads/windows/CELIKOM-Windows-stable.exe')||
   !str_contains($html,'owner-sound-player.js?v=511')||str_contains($before,'celikom-legal-footer'))
    throw new RuntimeException('Existing page changed');
$admin=file_get_contents($root.'/public/admin/index.php');
if(!str_contains($admin,'$admin === null || (!$dev && (!$stagingApproved || $productionApproved))')||
   !str_contains($admin,'CommercialLegalPreview::footer')||
   str_contains(file_get_contents($root.'/public/index.php'),'CommercialLegalPreview'))throw new RuntimeException('Draft exposure guard missing');
$arg=$argv[1]??null;
if($arg==='home')echo $html;
elseif(is_string($arg)&&CommercialLegalPreview::allowed($arg))echo CommercialLegalPreview::page($arg);
else echo "LEGAL_PREVIEW_FOOTER_AND_ISOLATION_PASS\n";
