<?php
declare(strict_types=1);
namespace Celikom\Website;

/** Owner-only legal/contact presentation. Never used by the public homepage. */
final class CommercialLegalPreview
{
    private const NAV=['privacy'=>'Политика конфиденциальности','terms'=>'Пользовательское соглашение',
        'payment'=>'Оплата и возвраты','contacts'=>'Контакты и поддержка'];
    private const CONTACTS=[
        'mailto:celikom.music@proton.me'=>'celikom.music@proton.me',
        'https://www.instagram.com/celikom.music/'=>'Instagram — @celikom.music',
        'https://t.me/celikom_music'=>'Telegram — @celikom_music'
    ];
    private static function contactLinks():string
    {
        $html='';
        foreach(self::CONTACTS as $url=>$name){
            $html.='<a href="'.self::esc($url).'">'.self::esc($name).'</a>';
        }
        return $html;
    }
    private const CSS='

.celikom-subscription{margin-top:clamp(44px,7vw,100px);margin-bottom:clamp(44px,7vw,100px);padding-top:0;scroll-margin-top:100px}
.celikom-subscription-head{max-width:740px;margin-bottom:24px}
.celikom-subscription .section-heading{margin:8px 0 12px}
.celikom-subscription-grid{display:grid;grid-template-columns:1.15fr 1fr 1fr;gap:14px}
.celikom-sub-card{min-width:0;padding:24px;border:1px solid #dfe5df;border-radius:20px;background:#fff;color:#18312a}
.celikom-sub-card--primary{background:#183c30;color:#fff;border-color:#183c30}
.celikom-sub-card h3{margin:0 0 14px;font-size:16px;line-height:1.3}
.celikom-sub-value{display:block;font-size:clamp(30px,4vw,48px);font-weight:750;line-height:1.06;letter-spacing:-.05em;margin-bottom:12px}
.celikom-sub-card p{font-size:14px;line-height:1.55;margin:0;color:inherit}
.celikom-sub-details{display:flex;flex-wrap:wrap;gap:10px 24px;align-items:center;margin-top:18px;font-size:14px;line-height:1.5;color:#3e584e}
.celikom-sub-details p{flex:1 1 270px;margin:0}
.celikom-sub-details a{color:#235e48;text-underline-offset:3px}
#install.celikom-install-three{display:grid;grid-template-columns:repeat(3,minmax(0,1fr));gap:16px;align-items:stretch}
#install.celikom-install-three .install-text{grid-column:1/-1;width:100%;max-width:none}
#install.celikom-install-three .install-card{width:auto;min-width:0;max-width:none;display:flex;flex-direction:column;align-items:flex-start;overflow-wrap:anywhere}
#install.celikom-install-three .install-card .install-future{margin-top:auto;max-width:100%;white-space:normal}
#install.celikom-install-three .install-card p{margin-bottom:12px}
#install .celikom-install-note{grid-column:1/-1;color:#52675f;font-size:14px;line-height:1.55;margin:0}
@media(max-width:900px){.celikom-subscription-grid{grid-template-columns:repeat(2,minmax(0,1fr))}.celikom-sub-card--primary{grid-column:1/-1}#install.celikom-install-three{grid-template-columns:repeat(2,minmax(0,1fr))}}
@media(max-width:600px){.celikom-subscription-grid,#install.celikom-install-three{grid-template-columns:1fr}.celikom-sub-card--primary{grid-column:auto}.celikom-sub-card{padding:20px}.celikom-sub-details{display:block}.celikom-sub-details p{margin-bottom:10px}}
.celikom-legal-footer{margin:22px 0 0;padding:24px 0 0;border-top:1px solid #dfe5df;font-size:14px;line-height:1.55}
.celikom-legal-footer-grid{display:grid;grid-template-columns:repeat(2,minmax(0,1fr));gap:22px}
.celikom-legal-footer h3{margin:0 0 9px;font-size:15px;color:#18312a}
.celikom-legal-footer a{display:block;color:#264c40;text-decoration:none;width:fit-content;max-width:100%;overflow-wrap:anywhere;margin:6px 0}
.celikom-legal-footer a:hover,.celikom-legal-footer a:focus-visible{text-decoration:underline}
.celikom-legal-footer p{margin:5px 0;color:#52675f;max-width:38ch}
.celikom-legal-note{font-size:12px;margin-top:18px!important;color:#52675f}
@media(max-width:540px){.celikom-legal-footer-grid{grid-template-columns:1fr;gap:14px}.celikom-legal-footer{padding-top:18px}}
';
    private static function esc(string $s):string{return htmlspecialchars($s,ENT_QUOTES|ENT_SUBSTITUTE,'UTF-8');}
    public static function allowed(mixed $id):bool{return is_string($id)&&isset(self::NAV[$id]);}
    /** Presentation only. Preserve the CMS snapshot, live stable release links and all other sections. */
    private static function commercial(string $html):string
    {
        $section='<section class="wrap next-section celikom-subscription" id="subscription" aria-labelledby="subscription-title">'
            .'<div class="celikom-subscription-head"><div class="section-topline">Подписка CELIKOM</div>'
            .'<h2 class="section-heading" id="subscription-title">Один аккаунт. Знакомое звучание.</h2>'
            .'<p class="section-body">Начни с 3 дней пробного доступа. После запуска оплаты — подписка для поддерживаемых платформ с возможностью снизить её стоимость.</p></div>'
            .'<div class="celikom-subscription-grid">'
            .'<div class="celikom-sub-card celikom-sub-card--primary"><h3>Подписка на месяц</h3><span class="celikom-sub-value">$2,99</span><p>Плановая базовая цена. Пробный доступ — 72 часа с первой активации.</p></div>'
            .'<div class="celikom-sub-card"><h3>Помогай с каталогом</h3><span class="celikom-sub-value">до 20%</span><p>2% за новую уникальную одобренную запись, на которую у тебя есть права. Остаток переносится на следующие месяцы.</p></div>'
            .'<div class="celikom-sub-card"><h3>Приглашай друзей</h3><span class="celikom-sub-value">50%</span><p>Плановая скидка на 12 месяцев за трёх новых оплативших друзей. Правила применения будут подтверждены перед запуском.</p></div></div>'
            .'<div class="celikom-sub-details"><p>Оплата пока закрыта. Планируем Telegram Stars, а также TON / USDT через сайт. Совместимость скидок и итоговая сумма уточняются.</p>'
            .'<a href="/admin/?view=legal&amp;doc=payment">Условия оплаты и возврата</a><a href="#install">Как установить CELIKOM</a></div></section>';
        $count=0;
        $html=preg_replace_callback('~<section\b[^>]*\bid="faq"[^>]*>~u',static fn(array $m):string=>$section.$m[0],$html,1,$count);
        if(!is_string($html)||$count!==1)throw new \RuntimeException('FAQ anchor missing');
        // Keep current accepted Windows/Android cards byte-for-byte; add Chrome only as a pending choice.
        // Local canonical CMS previews do not yet run the release presentation layer.
        $count=0;
        $html=preg_replace_callback('~(<section\b[^>]*\bid="install"[^>]*>)(.*?)(</section>)~su',static function(array $m):string{
            $open=$m[1];$inside=$m[2];
            if(!str_contains($inside,'/downloads/windows/CELIKOM-Windows-stable.exe'))return $m[0];
            $open=str_replace('class="wrap next-section install"','class="wrap next-section install celikom-install-three"',$open);
            $inside=str_replace('<div class="section-topline">CELIKOM для Windows</div>','<div class="section-topline">Выбери свою платформу</div>',$inside);
            $inside=preg_replace('~(<h2[^>]*id="install-title"[^>]*>).*?(</h2>)~su','$1CELIKOM для Windows, Android и Chrome.$2',$inside,1);
            // Existing status/version labels and accepted release paths are retained.
            $chrome='<div class="install-card"><div class="install-card-icon"><svg aria-hidden="true" viewBox="0 0 24 24"><circle cx="12" cy="12" r="9"></circle><circle cx="12" cy="12" r="3"></circle><path d="M12 9h8M9 12l-4-7m8 10-4 6"></path></svg></div>'
                .'<h3>CELIKOM для Chrome</h3><p>После публикации установи расширение из Chrome Web Store, войди в аккаунт и открой Яндекс Музыку.</p>'
                .'<span class="install-future" aria-disabled="true">Ссылка после публикации</span></div>';
            return $open.$inside.$chrome.'<p class="celikom-install-note">Скачивай CELIKOM только из официальных источников. Для Android при обновлении не удаляй приложение и не очищай данные. Используй один аккаунт на поддерживаемых устройствах.</p>'.$m[3];
        },$html,1,$count);
        if(!is_string($html)||$count!==1)throw new \RuntimeException('Install anchor missing');
        // Refresh only the exact old FAQ answer from the staged commercial draft.
        // Do not change any independently edited owner FAQ answer or CMS data.
        $old=Content::escape('Версия для Android проходит тестирование. После принятия релиза в разделе «Установка» появятся официальный APK и инструкция. Не устанавливай случайные APK из сторонних источников.');
        $new=Content::escape('Открой раздел «Установка». Если в карточке Android доступна кнопка скачивания, скачай официальный APK на телефон и открой файл. При необходимости разреши установку из браузера. Для обновления устанавливай поверх CELIKOM — не удаляй приложение и не очищай данные. Войди в свой аккаунт. Если ссылка ещё недоступна, дождись принятого релиза.');
        $html=preg_replace_callback('~(<details\b[^>]*\bid="faq-question-33"[^>]*>)(.*?)(</details>)~su',
            static fn(array $m):string=>$m[1].str_replace('<div class="answer"><p>'.$old.'</p></div>','<div class="answer"><p>'.$new.'</p></div>',$m[2]).$m[3],$html,1);
        if(!is_string($html))throw new \RuntimeException('FAQ presentation failed');
        return $html;
    }
    public static function footer(string $html):string
    {
        if(substr_count($html,'</footer>')!==1||substr_count($html,'</head>')!==1||str_contains($html,'celikom-legal-footer'))
            throw new \RuntimeException('Unexpected approved footer structure');
        $html=self::commercial($html);
        $nav='';
        foreach(['privacy','terms','payment'] as $key){
            $nav.='<a href="/admin/?view=legal&amp;doc='.$key.'">'.self::esc(self::NAV[$key]).'</a>';
        }
        $footer='<div class="celikom-legal-footer"><div class="celikom-legal-footer-grid">'
            .'<div><h3>Документы</h3>'.$nav.'</div>'
            .'<div><h3>Связь с нами</h3><a href="/admin/?view=legal&amp;doc=contacts">Контакты и поддержка</a>'
            .self::contactLinks().'<p>Нужна помощь? Открой раздел поддержки в CELIKOM.</p></div></div>'
            .'<p class="celikom-legal-note">CELIKOM — независимый проект. Документы представлены для закрытого согласования.</p></div>';
        return str_replace('</footer>',$footer.'</footer>',str_replace('</head>','<style>'.self::CSS.'</style></head>',$html));
    }
    public static function page(string $id):string
    {
        if(!self::allowed($id))throw new \InvalidArgumentException('Unknown legal preview');
        $raw=file_get_contents(dirname(__DIR__).'/Config/commercial-legal-preview.json');
        if(!is_string($raw))throw new \RuntimeException('Legal preview missing');
        $data=json_decode($raw,true,512,JSON_THROW_ON_ERROR);
        $p=$data[$id];
        $links='';
        foreach(self::NAV as $key=>$name){
            $links.='<a href="/admin/?view=legal&amp;doc='.$key.'"'.($key===$id?' aria-current="page"':'').'>'.self::esc($name).'</a>';
        }
        $body='';
        foreach($p['sections'] as [$heading,$paragraph]){
            $body.='<section><h2>'.self::esc($heading).'</h2><p>'.self::esc($paragraph).'</p></section>';
        }
        if($id==='contacts')$body.='<section class="contact-links" aria-label="Официальные ссылки">'.self::contactLinks().'</section>';
        $pending='';
        foreach($p['pending'] as $item)$pending.='<li>'.self::esc($item).'</li>';
        $title=self::esc($p['title']);$intro=self::esc($p['intro']);
        return '<!doctype html><html lang="ru"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1">'
            .'<meta name="robots" content="noindex,nofollow,noarchive"><title>'.$title.' — CELIKOM</title>'
            .'<link rel="stylesheet" href="/assets/css/v10/manrope-local.css"><style>'
            .'*,*::before,*::after{box-sizing:border-box}body{margin:0;background:#f7f8f4;color:#14251e;font-family:Manrope,system-ui,sans-serif;line-height:1.65}a{color:#235e48;text-underline-offset:3px}a:focus-visible{outline:2px solid #247a58;outline-offset:3px}.shell{max-width:920px;margin:auto;padding:32px clamp(18px,5vw,54px) 48px}.top{display:flex;justify-content:space-between;align-items:center;gap:15px;flex-wrap:wrap;border-bottom:1px solid #dce5dc;padding-bottom:20px}.brand{font-size:23px;font-weight:800;letter-spacing:-.06em;text-decoration:none}.back{font-size:14px}.eyebrow{font-size:12px;font-weight:700;letter-spacing:.07em;color:#3b6253;text-transform:uppercase;margin-top:28px}.notice{border:1px solid #c7d9ca;background:#edf3eb;border-radius:12px;padding:13px 16px;font-size:14px;margin:20px 0}.nav{display:flex;flex-wrap:wrap;gap:8px;margin:20px 0}.nav a{font-size:13px;padding:6px 10px;border:1px solid #d3ded5;border-radius:8px;text-decoration:none}.nav a[aria-current=page]{background:#183c30;color:#fff;border-color:#183c30}h1{font-size:clamp(28px,5vw,44px);line-height:1.13;letter-spacing:-.045em;margin:12px 0}h2{font-size:19px;line-height:1.3;margin:0 0 9px}p{margin:0 0 12px;overflow-wrap:anywhere}section{border-top:1px solid #dfe6de;padding:23px 0 8px}article{max-width:730px}.contact-links a{display:block;width:fit-content;max-width:100%;overflow-wrap:anywhere;margin:8px 0}.intro{font-size:18px;color:#51655c}.pending{margin-top:24px;background:#edf3eb;border:1px solid #cddacd;border-radius:12px;padding:20px}.pending ul{margin:8px 0 0;padding-left:22px}.pending li{margin:6px 0}footer{margin-top:30px;font-size:13px;color:#52675f}@media(max-width:480px){.shell{padding-top:20px}.nav a{font-size:12px}section{padding-top:18px}}'
            .'</style></head><body><main class="shell"><header class="top"><a class="brand" href="/admin/?view=preview">CELIKOM</a><a class="back" href="/admin/?view=preview#closing">← К предпросмотру сайта</a></header>'
            .'<p class="eyebrow">Информация о CELIKOM</p><h1>'.$title.'</h1><p class="intro">'.$intro.'</p>'
            .'<div class="notice" role="note">Закрытый черновик для согласования. Не вступил в силу и не предназначен для публичного использования.</div>'
            .'<nav class="nav" aria-label="Документы">'.$links.'</nav><article>'.$body.'</article>'
            .'<aside class="pending" aria-label="Редакционные задачи"><h2>Перед публикацией необходимо подтвердить</h2><ul>'.$pending.'</ul></aside>'
            .'<footer>CELIKOM · Предпросмотр · 25.12.2026</footer></main></body></html>';
    }
}
