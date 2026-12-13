<?php
declare(strict_types=1);
// No database, credentials, network or deployment.
require dirname(__DIR__).'/app/bootstrap.php';
$root=dirname(__DIR__);
$draft=json_decode(file_get_contents($root.'/app/Config/commercial-prelaunch-draft.json'),true,512,JSON_THROW_ON_ERROR);
$html=\Celikom\Website\CmsEditor::validate(
    file_get_contents($root.'/app/Templates/site-v10.html'),
    file_get_contents($root.'/app/Config/content-fields-v10.json'),
    file_get_contents($root.'/database/seeds/faq-v10.json'),
    $draft
);
foreach (['Подписка — $2,99 в месяц после запуска оплаты.','72 часа','50% на 12 месяцев','Оплата пока закрыта','faq-question-29','faq-question-30','faq-question-31','faq-question-32','faq-question-33','faq-question-34','faq-question-35','faq-question-36','faq-question-37'] as $required) {
    if (!str_contains($html,$required)) throw new RuntimeException('Missing commercial copy: '.$required);
}
if (substr_count($html,'class="faq-item"')!==37) throw new RuntimeException('FAQ count mismatch');
if (is_file($root.'/RELEASE_READY')) throw new RuntimeException('Unexpected release marker');
// Check the newer owner motion layer, including the accepted Windows link.
$actual=\Celikom\Website\CmsV10OwnerMotion::apply($html);
foreach (['/downloads/windows/CELIKOM-Windows-stable.exe','Подписка — $2,99 в месяц после запуска оплаты.','faq-question-29'] as $required) {
    if (!str_contains($actual,$required)) throw new RuntimeException('Runtime layer lost commercial content: '.$required);
}
if (($argv[1] ?? null) === '--html') { echo $actual; } else { echo "COMMERCIAL_DRAFT_RENDER_AND_WINDOWS_LINK_PASS\n"; }
