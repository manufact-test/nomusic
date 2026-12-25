#!/bin/bash
set -Eeuo pipefail
umask 077
[[ "$(id -u)" == 0 ]]
# Exact tested owner preview 1f487363b8737cca1268c0f286e7f5607406b82b. No CMS writes or public release.
app=''
for p in /srv/celikom-site/celikom-private/app /srv/celikom-site/private/app; do
 if [[ -f "$p/bootstrap.php" && ! -L "$p" ]]; then [[ -z "$app" ]]; app="$p"; fi
done
[[ -n "$app" ]]
public=''
for p in /srv/celikom-site/public_html /srv/celikom-site/public; do
 if [[ -f "$p/index.php" && -f "$p/admin/index.php" && ! -L "$p" ]]; then [[ -z "$public" ]]; public="$p"; fi
done
[[ -n "$public" ]]
old="$public/admin/index.php"
class="$app/src/CommercialLegalPreview.php"
config="$app/Config/commercial-legal-preview.json"
cfg="$(dirname "$app")/staging-config.php"
[[ -f "$cfg" && ! -L "$cfg" ]]
uid="$(stat -c %u "$cfg")"; gid="$(stat -c %g "$cfg")"
[[ "$uid" -gt 0 ]]
actor="$(getent passwd "$uid" | cut -d: -f1)"
[[ -n "$actor" ]]
check_blob(){ [[ -f "$1" && ! -L "$1" && "$(git hash-object --no-filters "$1")" == "$2" ]] || { echo "WEBSITE_SOURCE_DIFFERS $3"; exit 1; }; }
check_blob "$old" 2aaa14a4284e1b32bd718129eaad692190bbfd1a admin
for p in "$class" "$config"; do [[ ! -e "$p" && ! -L "$p" ]] || { echo WEBSITE_LEGAL_FILES_ALREADY_EXIST; exit 1; }; done
tmp="$(mktemp -d /tmp/celikom-legal-preview.XXXXXXXX)"
trap 'rm -rf -- "$tmp"' EXIT
cat > "$tmp/class" <<'LEGAL_CLASS'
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
LEGAL_CLASS
cat > "$tmp/config" <<'LEGAL_CONFIG'
{
  "privacy": {
    "title": "Политика конфиденциальности",
    "intro": "Как CELIKOM работает с данными пользователей сайта и приложений.",
    "sections": [
      [
        "1. Область действия и связь с CELIKOM",
        "Настоящая политика описывает обработку данных при использовании сайта celikom.com, аккаунта CELIKOM, приложений и расширения, а также при обращении в поддержку. CELIKOM — название проекта. Сведения о лице, определяющем цели и способы обработки данных, будут включены в утверждённую редакцию. По вопросам персональных данных можно написать на celikom.music@proton.me."
      ],
      [
        "2. Данные аккаунта и использования сервиса",
        "Для регистрации и входа используются электронная почта, сведения о подтверждении адреса и аккаунте. Для предоставления доступа — сведения о пробном периоде, подписке, бонусах, приглашениях и промокодах. Запросы к каталогу, предложения и загруженные записи могут содержать сведения о композициях и связанные с ними данные. Обращения в поддержку включают содержание сообщения и диагностику, которую пользователь передаёт для решения проблемы."
      ],
      [
        "3. Цели обработки и основания",
        "Данные используются для регистрации, предоставления функций сервиса, управления доступом, модерации записей, поддержки, учёта бонусов и защиты от злоупотреблений. После запуска оплаты — для исполнения заказа, сверки платежей и возвратов. В зависимости от применимого законодательства и конкретной операции основанием могут служить исполнение договора, соблюдение правовой обязанности, законный интерес в безопасности сервиса или согласие, когда оно необходимо. Точная привязка оснований к операциям подлежит проверке до утверждения политики."
      ],
      [
        "4. Платежи и получатели данных",
        "При подключении оплаты предполагается обработка идентификаторов, сумм, валюты, статусов платежей и возвратов, необходимых для связи операции с аккаунтом. При использовании Telegram Stars часть данных обрабатывает Telegram по собственным условиям. Для криптовалютных операций сведения о транзакции могут быть общедоступны в соответствующем блокчейне. Перечень получателей, поставщиков инфраструктуры, страны обработки и гарантии международных передач подлежат уточнению. Не передавай секреты кошелька, пароль или коды входа."
      ],
      [
        "5. Сессии и аналитика",
        "Служебные механизмы сессий обеспечивают вход и безопасность сайта. На данном этапе сторонняя аналитика не подключается. До её внедрения политика будет дополнена фактическими сведениями об инструментах, целях и порядке управления согласием, если оно требуется."
      ],
      [
        "6. Хранение и безопасность",
        "Данные хранятся в пределах сроков, необходимых для заявленных целей и исполнения применимых обязанностей. Сроки по категориям, исключения для обязательного хранения и порядок удаления должны быть подтверждены. Предусмотрены меры ограничения доступа и защиты данных; ни одна система не может гарантировать абсолютную безопасность."
      ],
      [
        "7. Права пользователя",
        "По применимому законодательству можно запросить доступ, исправление, удаление, ограничение обработки или переносимость данных, возразить против обработки либо отозвать согласие. Отзыв согласия не затрагивает законность предшествующей обработки. Для обращения напиши на celikom.music@proton.me. При необходимости может потребоваться подтверждение владения аккаунтом безопасным способом. Сохраняется право обращения в компетентный надзорный орган, когда оно предусмотрено законом."
      ],
      [
        "8. Изменения политики",
        "Дата вступления в силу и порядок уведомления о существенных изменениях будут указаны в утверждённой редакции. До её вступления в силу настоящий документ является проектом."
      ]
    ],
    "pending": [
      "Подтвердить реального оператора данных и необходимые идентификационные сведения до начала обработки, для которой требуется опубликованная политика.",
      "Сверить фактические данные всех клиентов, основания обработки, получателей, страны передачи, меры защиты, сроки хранения и cookies.",
      "Проверить процедуру исполнения запросов пользователей и удаления аккаунта; дополнить сведения об аналитике при её внедрении."
    ]
  },
  "terms": {
    "title": "Пользовательское соглашение",
    "intro": "Условия использования CELIKOM и участия в сообществе.",
    "sections": [
      [
        "1. Сервис CELIKOM",
        "CELIKOM — независимый проект, позволяющий воспроизводить знакомые версии песен в поддерживаемом музыкальном плеере при наличии подходящей записи. CELIKOM не является Яндекс Музыкой, не заменяет её аккаунт или подписку и не гарантирует наличие любой композиции. Сведения о стороне договора будут указаны в утверждённых условиях."
      ],
      [
        "2. Аккаунт и пробный доступ",
        "Для функций CELIKOM используется аккаунт. Береги данные входа и не передавай их третьим лицам. По согласованной модели пробный период длится 72 часа с первой активации аккаунта; переустановка не начинает новый период."
      ],
      [
        "3. Подписка и совместимость",
        "Плановая подписка предоставляет доступ на подтверждённый оплаченный период в поддерживаемых клиентах одного аккаунта. Совместимость зависит от версии приложения, стороннего плеера, соединения и наличия подходящих материалов. Цена, период, условия продления и доступные способы оплаты указываются до заказа. Пока платная услуга не запущена."
      ],
      [
        "4. Материалы и права",
        "Предлагать или загружать записи можно только при наличии всех необходимых прав и разрешений на их передачу и предполагаемое использование. Модерация не подтверждает наличие прав и не гарантирует публикацию. CELIKOM может отклонить или удалить материал при обоснованных претензиях. Обращения правообладателей направляются на celikom.music@proton.me с указанием материала, основания претензии и контактных данных. Объём лицензии на загружаемые материалы и процедура рассмотрения претензий подлежат утверждению."
      ],
      [
        "5. Бонусы и приглашения",
        "Бонусы за одобренные уникальные записи и приглашения учитываются по правилам программы. Не допускаются фиктивные регистрации, самоприглашения и иные злоупотребления. Применение скидок к платежам возможно после запуска соответствующего механизма. Бонусы не являются денежным балансом и не подлежат выплате наличными по проекту правил; обязательные права пользователя сохраняются."
      ],
      [
        "6. Поддержка и претензии",
        "Связаться с CELIKOM можно через встроенный раздел поддержки или по адресу celikom.music@proton.me. При обращении укажи описание проблемы и при необходимости идентификатор операции или диагностику. Не передавай пароль, коды доступа или секреты кошелька. Применимые обязательные права потребителя сохраняются."
      ],
      [
        "7. Изменения и прекращение доступа",
        "Существенные изменения условий подлежат предварительному уведомлению в порядке, предусмотренном применимым правом. Правила ограничения доступа, обжалования и прекращения договора необходимо утвердить до коммерческого запуска. Ничто в документе не исключает ответственность или средства защиты, которые нельзя ограничить по закону."
      ]
    ],
    "pending": [
      "Определить реальную сторону договора, обязательные сведения о продавце и применимые рынки; не подставлять вымышленные реквизиты или страну.",
      "Проверить права на каталог и демонстрации, лицензию на пользовательские материалы, процедуру претензий и удаления.",
      "Утвердить условия возраста, ограничений, прекращения договора, уведомлений и разрешения споров."
    ]
  },
  "payment": {
    "title": "Условия оплаты и возврата",
    "intro": "Стоимость подписки, порядок оплаты, продления и обращения при ошибках.",
    "sections": [
      [
        "1. Цена и период доступа",
        "Плановая базовая стоимость — $2,99 за месяц. Пробный период — 72 часа с первой активации аккаунта. Перед подтверждением заказа будут указаны полная сумма, валюта или количество Stars, длительность доступа, применённая скидка и наличие или отсутствие автопродления. Оплата пока закрыта."
      ],
      [
        "2. Способы оплаты",
        "Для цифровой услуги внутри Telegram предусмотрены Telegram Stars. TON и USDT планируются как отдельный способ оплаты через сайт. Используй только официальные ссылки и реквизиты конкретного заказа. Проверяй валюту и сеть криптовалютной операции. Не отправляй средства на адреса из личных сообщений."
      ],
      [
        "3. Подтверждение платежа",
        "Доступ активируется после подтверждения платежа системой CELIKOM. Если платёж прошёл, а доступ не появился, не оплачивай повторно: проверь аккаунт и сообщи идентификатор операции в поддержку."
      ],
      [
        "4. Продление и отмена",
        "Если для выбранного способа предусмотрено автопродление, условия показываются до оплаты. Отмена будущих списаний сама по себе не означает возврат за текущий период; оплаченный доступ сохраняется в пределах условий договора и применимых прав пользователя. Для криптовалюты автоматическое списание не обещается."
      ],
      [
        "5. Скидки",
        "За одобренную уникальную версию предусмотрено 2% скидки, до 20% использования в месяц, с переносом остатка. Реферальная программа предусматривает 50% на 12 месяцев за трёх новых оплативших друзей. Начисление реферальных скидок и списание бонусов при платеже ещё не запущены. Совместимость скидок и их корректировка при возврате подлежат утверждению."
      ],
      [
        "6. Автоматизированные возвраты",
        "При запуске платёжного шлюза предусматривается автоматизированный возврат по подтверждённым основаниям: ошибочное или двойное списание, оплата без предоставления доступа, а также иные случаи, предусмотренные утверждёнными условиями и применимым правом. Система должна регистрировать обращение, проверять исходный платёж и право на возврат, предотвращать повторные выплаты и сообщать итоговый статус. Спорные или технически неоднозначные случаи передаются поддержке. Автоматизация не отменяет обязательных прав пользователя."
      ],
      [
        "7. Способ и сумма возврата",
        "Предусматривается возврат через исходный платёжный канал, если это возможно и соответствует применимому праву. Для Stars — возврат Stars по исходной операции; для криптовалюты — возврат по проверенным реквизитам в соответствующей сети после подтверждения основания и суммы. Полный или частичный возврат определяется основанием и обязательными правами. Если иной способ необходим, его согласуют с пользователем с соблюдением применимого права. Не обещается мгновенное зачисление или универсальная возможность частичного возврата у каждого провайдера."
      ],
      [
        "8. Запрос и статус возврата",
        "Обратись через встроенную поддержку или celikom.music@proton.me; для Stars после запуска предусмотрена команда /paysupport в официальном платёжном боте. Укажи идентификатор платежа и причину. CELIKOM должен уведомлять о принятии запроса, необходимости уточнений, результате и подтверждении возврата. Не передавай пароль, приватные ключи или seed-фразу. Конкретные сроки и доступные способы будут опубликованы после тестирования шлюза."
      ],
      [
        "9. Потребительские права",
        "Настоящие условия не ограничивают обязательные права на отказ от договора, устранение недостатков, снижение цены или возврат, предусмотренные применимым законодательством. Реальные платежи и автоматизированные возвраты ещё не активированы."
      ]
    ],
    "pending": [
      "Утвердить продавца, рынки, точные суммы Stars, валюты и полную стоимость заказа.",
      "Реализовать и проверить возврат Stars, TON/USDT, отмену продления, /paysupport, права на возврат, сроки, корректировки бонусов и обработку исключений.",
      "Не открывать оплату, пока шлюз не прошёл сквозные тесты и не утверждены правила возвратов."
    ]
  },
  "contacts": {
    "title": "Контакты и поддержка",
    "intro": "Куда обратиться, если нужна помощь с CELIKOM.",
    "sections": [
      [
        "Поддержка в CELIKOM",
        "Открой раздел «Связь с поддержкой» в приложении или расширении. Опиши проблему и при необходимости приложи диагностику, которую предлагает CELIKOM."
      ],
      [
        "Электронная почта",
        "Общие вопросы, поддержка, вопросы о данных и обращения правообладателей: celikom.music@proton.me."
      ],
      [
        "Официальные каналы",
        "Официальные Instagram и Telegram CELIKOM доступны по ссылкам ниже. Не используй аккаунты, которые только похожи на CELIKOM."
      ],
      [
        "Вопросы об оплате",
        "После подключения оплаты официальный платёжный бот будет указан на сайте. Если доступ не появился после подтверждённого платежа, сохрани идентификатор операции и не оплачивай повторно."
      ],
      [
        "Безопасность",
        "Мы не просим передавать пароль, коды входа, секреты восстановления кошелька или данные банковской карты в обращениях."
      ]
    ],
    "pending": [
      "Проверить доступность подтверждённой почты для приёма обращений и назначить ответственного за запросы данных и правообладателей.",
      "Подключить официальный платёжный бот и команду /paysupport при запуске оплаты."
    ]
  }
}
LEGAL_CONFIG
cat > "$tmp/admin" <<'LEGAL_ADMIN'
<?php
declare(strict_types=1);
/**
 * CELIKOM Stage 9 protected CMS editor, FIRST vertical slice.
 * Intentionally unavailable on production until Stage 10 creates the private
 * release approval marker. No publishing, uploads or arbitrary HTML editing.
 * Local test route requires PHP cli-server AND CELIKOM_LOCAL_ADMIN=1.
 */
header('Content-Type: text/html; charset=utf-8');
header('X-Content-Type-Options: nosniff');
header('X-Frame-Options: DENY');
header('Referrer-Policy: no-referrer');
header('X-Robots-Tag: noindex, nofollow, noarchive');
header('Cache-Control: no-store, private');
header("Content-Security-Policy: default-src 'none'; base-uri 'none'; frame-ancestors 'none'; form-action 'self'; img-src 'self'; style-src 'self' 'unsafe-inline'; font-src 'self'; script-src 'self'");
$root = dirname(__DIR__, 2);
$dev = PHP_SAPI === 'cli-server' && getenv('CELIKOM_LOCAL_ADMIN') === '1';
$app = $dev ? $root.'/app' : $root.'/celikom-private/app';
$releaseApproved = $dev;
if (!$dev && is_file($app.'/bootstrap.php')) {
    require_once $app.'/bootstrap.php';
    $productionApproved = \Celikom\Website\CmsReleaseGate::approved($app);
    $stagingApproved = \Celikom\Website\CmsStagingGate::approved($app);
    $releaseApproved = $productionApproved || $stagingApproved;
    if ($stagingApproved && !$productionApproved) {
        \Celikom\Website\CmsStagingHttpAuth::enforce($app);
    }
}
if (!$releaseApproved) {
    http_response_code(503);
    header('Retry-After: 86400');
    echo 'Панель CELIKOM пока недоступна.';
    exit;
}
$https = (!empty($_SERVER['HTTPS']) && $_SERVER['HTTPS'] !== 'off')
    || (int)($_SERVER['SERVER_PORT'] ?? 0) === 443;
if (!$https && !$dev) {
    http_response_code(403);
    echo 'Для управления сайтом требуется HTTPS.';
    exit;
}
if (!is_file($app.'/bootstrap.php') || !is_file($app.'/Templates/site-v10.html')) {
    http_response_code(503);
    echo 'Панель временно недоступна.';
    exit;
}
require_once $app.'/bootstrap.php';
use Celikom\Website\AdminAuth;
use Celikom\Website\CmsConfig;
use Celikom\Website\CmsDraftStore;
use Celikom\Website\CmsEditor;
use Celikom\Website\CmsFaqManager;
use Celikom\Website\CmsRevisions;
use Celikom\Website\CmsMediaStore;
use Celikom\Website\CmsMediaAssignment;
use Celikom\Website\Content;
use Celikom\Website\Database;
use Celikom\Website\Security;
use Celikom\Website\CmsWriteQuiescence;

try {
    $pdo = Database::connect(CmsConfig::databaseSettings());
    Security::startAdminSession($https || $dev);
    // Hold across the entire POST, including login throttles, revisions, media
    // file placement and final MySQL commit. Releases on redirect/exit too.
    if (($_SERVER['REQUEST_METHOD'] ?? '') === 'POST') {
        $cmsWriteLease = CmsWriteQuiescence::writer($dev ? $root.'/public' : $root.'/public_html');
    }
} catch (\Throwable $e) {
    error_log('CELIKOM CMS: unavailable (configuration/session)');
    http_response_code(503);
    header('Retry-After: 5');
    echo 'Панель временно недоступна.';
    exit;
}
$now = time();
try {
    $admin = AdminAuth::checkSession($pdo, $now);
} catch (\Throwable $e) {
    error_log('CELIKOM CMS: session verification unavailable');
    http_response_code(503);
    echo 'Панель временно недоступна.';
    exit;
}
// Legal/contact documents are editorial drafts, available ONLY within authenticated staging.
if (($_GET['view'] ?? '') === 'legal') {
    if ($_SERVER['REQUEST_METHOD'] !== 'GET' || $admin === null || (!$dev && (!$stagingApproved || $productionApproved))) {
        http_response_code(404);
        echo 'Страница не найдена.';
        exit;
    }
    $id=$_GET['doc']??null;
    if (!\Celikom\Website\CommercialLegalPreview::allowed($id)) {
        http_response_code(404);
        echo 'Страница не найдена.';
        exit;
    }
    try {
        echo \Celikom\Website\CommercialLegalPreview::page($id);
    } catch (\Throwable $e) {
        error_log('CELIKOM CMS: legal preview unavailable');
        http_response_code(503);
        echo 'Документ временно недоступен.';
    }
    exit;
}
$error = null;
$notice = null;
$action = $_POST['action'] ?? null;
if ($_SERVER['REQUEST_METHOD'] === 'POST') {
    if (!Security::verifyCsrf($_POST['csrf'] ?? null)) {
        http_response_code(403);
        $error = 'Недействительная форма. Обновите страницу.';
    } elseif (!is_string($action)) {
        http_response_code(400);
        $error = 'Неизвестная операция.';
    } elseif ($action === 'login' && $admin === null) {
        try {
            $found = AdminAuth::authenticate(
                $pdo,
                is_string($_POST['username'] ?? null) ? $_POST['username'] : '',
                is_string($_POST['password'] ?? null) ? $_POST['password'] : '',
                (string)($_SERVER['REMOTE_ADDR'] ?? ''),
                CmsConfig::rateSecret(),
                $now
            );
            if ($found !== null) {
                AdminAuth::finishLogin($found);
                header('Location: /admin/', true, 303);
                exit;
            }
        } catch (\Throwable $e) {
            error_log('CELIKOM CMS: login processing unavailable');
            http_response_code(503);
        }
        $error = 'Неверные данные или временно ограничен вход.';
    } elseif ($action === 'logout' && $admin !== null) {
        Security::clearSession();
        header('Location: /admin/', true, 303);
        exit;
    } elseif ($action === 'save' && $admin !== null) {
        try {
            $manifest = file_get_contents($app.'/Config/content-fields-v10.json');
            $template = file_get_contents($app.'/Templates/site-v10.html');
            $seedFile = $dev
                ? $root.'/database/seeds/faq-v10.json'
                : $root.'/celikom-private/database/seeds/faq-v10.json';
            $seed = file_get_contents($seedFile);
            if (!is_string($manifest) || !is_string($template) || !is_string($seed)) {
                throw new RuntimeException('Approved layout missing');
            }
            $fields = CmsEditor::fields($manifest);
            $submitted = $_POST['text'] ?? [];
            if (!is_array($submitted) || count($submitted) !== count($fields) ||
                array_diff(array_keys($submitted),array_keys($fields)) ||
                array_diff(array_keys($fields),array_keys($submitted))) {
                throw new InvalidArgumentException('Unexpected CMS form');
            }
            $edited = [];
            foreach ($fields as $key=>$field) {
                $value = $submitted[$key];
                if (!is_string($value)) throw new InvalidArgumentException('Not text');
                if (trim($value) !== trim((string)$field['default'])) {
                    $edited[$key] = $value;
                }
            }
            $previous=CmsDraftStore::get($pdo);
            $snapshot = ['content'=>$edited,'faq'=>$previous['faq']];
            CmsEditor::validate($template,$manifest,$seed,$snapshot);
            $expected = filter_var($_POST['version'] ?? null,FILTER_VALIDATE_INT);
            if (!is_int($expected) || $expected < 0) {
                throw new InvalidArgumentException('Missing draft version');
            }
            $newVersion = $previous['version'] === $expected
                ? CmsDraftStore::save($pdo,$admin,$expected,$snapshot) : null;
            if ($newVersion === null) {
                http_response_code(409);
                $error = 'Черновик изменён в другой вкладке. Обновите страницу.';
            } else {
                header('Location: /admin/?saved=1',true,303);
                exit;
            }
        } catch (\InvalidArgumentException $e) {
            http_response_code(422);
            $error = 'Проверьте длину и содержимое полей.';
        } catch (\Throwable $e) {
            error_log('CELIKOM CMS: draft save failed');
            http_response_code(503);
            $error = 'Черновик не сохранён. Повторите позже.';
        }
    } elseif (($action === 'faq_update' || $action === 'faq_create') && $admin !== null) {
        try {
            $manifest=file_get_contents($app.'/Config/content-fields-v10.json');
            $template=file_get_contents($app.'/Templates/site-v10.html');
            $seed=file_get_contents($dev
                ? $root.'/database/seeds/faq-v10.json'
                : $root.'/celikom-private/database/seeds/faq-v10.json');
            if(!is_string($manifest)||!is_string($template)||!is_string($seed)) {
                throw new RuntimeException('Missing approved FAQ source');
            }
            $expected=filter_var($_POST['version']??null,FILTER_VALIDATE_INT);
            if(!is_int($expected)||$expected<0) {
                throw new InvalidArgumentException('Invalid draft version');
            }
            $previous=CmsDraftStore::get($pdo);
            if($expected!==$previous['version']) {
                http_response_code(409);
                $error='Черновик изменён в другой вкладке. Обновите страницу.';
            } else {
                $fields=[
                    'category'=>$_POST['category']??null,
                    'question'=>$_POST['question']??null,
                    'answer'=>$_POST['answer']??null,
                    'sort_order'=>$action==='faq_update'
                        ? filter_var($_POST['sort_order']??null,FILTER_VALIDATE_INT)
                        : 0,
                    'is_visible'=>isset($_POST['visible']) && $_POST['visible']==='1',
                ];
                if($action==='faq_create') {
                    $nextFaq=CmsFaqManager::create($seed,$previous['faq'],$fields);
                } else {
                    $id=$_POST['faq_id']??null;
                    if(!is_string($id))throw new InvalidArgumentException('Invalid FAQ ID');
                    $nextFaq=CmsFaqManager::change($seed,$previous['faq'],$id,$fields);
                }
                $next=['content'=>$previous['content'],'faq'=>$nextFaq];
                CmsEditor::validate($template,$manifest,$seed,$next);
                $saved=CmsDraftStore::save($pdo,$admin,$expected,$next);
                if($saved===null) {
                    http_response_code(409);
                    $error='Черновик изменён в другой вкладке. Обновите страницу.';
                } else {
                    header('Location: /admin/?saved=faq'.($action==='faq_update'
                        ? '&focus='.rawurlencode($id) : '').'#faq-editor',true,303);
                    exit;
                }
            }
        } catch (\InvalidArgumentException $e) {
            http_response_code(422);
            $error='Проверьте текст вопроса, ответ и категорию.';
        } catch (\Throwable $e) {
            error_log('CELIKOM CMS: FAQ draft save failed');
            http_response_code(503);
            $error='FAQ не сохранён. Повторите позже.';
        }
    } elseif (($action === 'publish' || $action === 'restore') && $admin !== null) {
        try {
            $expected=filter_var($_POST['version']??null,FILTER_VALIDATE_INT);
            if(!is_int($expected) || $expected<1 ||
                ($_POST['confirm']??null)!=='yes') {
                throw new InvalidArgumentException('Confirm the revision and current version');
            }
            $manifest=file_get_contents($app.'/Config/content-fields-v10.json');
            $template=file_get_contents($app.'/Templates/site-v10.html');
            $seed=file_get_contents($dev
                ? $root.'/database/seeds/faq-v10.json'
                : $root.'/celikom-private/database/seeds/faq-v10.json');
            if(!is_string($manifest)||!is_string($template)||!is_string($seed)) {
                throw new RuntimeException('Approved source unavailable');
            }
            $note=$_POST['note']??null;
            if(!is_string($note))throw new InvalidArgumentException('Invalid revision note');
            // Same release gate as entire /admin/: offline tests do not open
            // the public endpoint, even after publishing a DB snapshot.
            if($action==='publish') {
                $updated=CmsRevisions::publish($pdo,$admin,$expected,$note,
                    $template,$manifest,$seed);
            } else {
                $target=filter_var($_POST['target_revision']??null,FILTER_VALIDATE_INT);
                if(!is_int($target)||$target<1)throw new InvalidArgumentException('Unknown revision');
                $updated=CmsRevisions::restore($pdo,$admin,$target,$expected,$note,
                    $template,$manifest,$seed);
            }
            if($updated===null) {
                http_response_code(409);
                $error='Состояние изменилось в другой вкладке. Обновите страницу.';
            } else {
                header('Location: /admin/?saved='.($action==='publish'?'published':'restored').'#revision-editor',
                    true,303);
                exit;
            }
        } catch (\InvalidArgumentException $e) {
            http_response_code(422);
            $error='Проверьте выбранную редакцию, комментарий и подтверждение.';
        } catch (\Throwable $e) {
            error_log('CELIKOM CMS: revision operation failed');
            http_response_code(503);
            $error='Операция с редакцией не выполнена.';
        }
    } elseif ($action === 'media_upload' && $admin !== null) {
        try {
            $directory=getenv('CELIKOM_SITE_MEDIA_DIR');
            if(!is_string($directory) || $directory==='') {
                throw new RuntimeException('Private media path is not configured');
            }
            $uploaded=$_FILES['image']??null;
            $alt=$_POST['alt']??null;
            if(!is_array($uploaded) || !is_string($alt)) {
                throw new InvalidArgumentException('Invalid media upload form');
            }
            CmsMediaStore::accept($pdo,$admin,$uploaded,$alt,
                $directory,$dev ? $root.'/public' : $root.'/public_html');
            header('Location: /admin/?saved=media#media-editor',true,303);
            exit;
        } catch (\InvalidArgumentException $e) {
            http_response_code(422);
            $error='Изображение отклонено: проверьте формат PNG/JPEG/WebP, размер до 2 МБ, размеры и alt.';
        } catch (\Throwable $e) {
            error_log('CELIKOM CMS: private media upload unavailable');
            http_response_code(503);
            $error='Медиафайл не сохранён в защищённое хранилище.';
        }
    } elseif ($action === 'media_select' && $admin !== null) {
        try {
            $folder=getenv('CELIKOM_SITE_MEDIA_DIR');
            if(!is_string($folder) || $folder==='') {
                throw new RuntimeException('Private media storage not configured');
            }
            $expected=filter_var($_POST['selection_version']??null,FILTER_VALIDATE_INT);
            $inputId=$_POST['asset_id']??null;
            if(!is_int($expected) || $expected<0 || !is_string($inputId)) {
                throw new InvalidArgumentException('Invalid image selection');
            }
            $chosen=$inputId==='original' ? null : filter_var($inputId,FILTER_VALIDATE_INT);
            if($chosen===false || ($chosen!==null && $chosen<1)) {
                throw new InvalidArgumentException('Unknown image selection');
            }
            $new=CmsMediaAssignment::choose($pdo,$admin,$expected,$chosen,
                $folder,$dev ? $root.'/public' : $root.'/public_html');
            if($new===null) {
                http_response_code(409);
                $error='Изображение уже выбрано в другой вкладке. Обновите страницу.';
            } else {
                header('Location: /admin/?saved=media-choice#media-editor',true,303);
                exit;
            }
        } catch (\InvalidArgumentException $e) {
            http_response_code(422);
            $error='Выберите доступное изображение из библиотеки.';
        } catch (\Throwable $e) {
            error_log('CELIKOM CMS: private media selection unavailable');
            http_response_code(503);
            $error='Предварительный выбор изображения не сохранён.';
        }
    } else {
        http_response_code(403);
        $error = 'Операция недоступна.';
    }
}
function cmsEscape(string $text): string
{
    return Content::escape($text);
}
$csrf = Security::csrfToken();
if ($admin !== null && $_SERVER['REQUEST_METHOD'] === 'GET' &&
    ($_GET['view'] ?? '') === 'media') {
    try {
        $id=filter_var($_GET['id']??null,FILTER_VALIDATE_INT);
        $folder=getenv('CELIKOM_SITE_MEDIA_DIR');
        if(!is_int($id) || $id<1 || !is_string($folder) || $folder==='') {
            throw new InvalidArgumentException('Unknown private image');
        }
        $image=CmsMediaStore::privatePreview($pdo,$id,$folder,$dev ? $root.'/public' : $root.'/public_html');
        header('Content-Type: '.$image['mime']);
        header('Content-Length: '.strlen($image['body']));
        header('Content-Disposition: inline; filename="celikom-private-preview"');
        header('Cross-Origin-Resource-Policy: same-origin');
        echo $image['body'];
    } catch (\InvalidArgumentException $e) {
        http_response_code(404);
        echo 'Изображение не найдено.';
    } catch (\Throwable $e) {
        error_log('CELIKOM CMS: private media preview unavailable');
        http_response_code(503);
        echo 'Изображение временно недоступно.';
    }
    exit;
}
if ($admin !== null && $_SERVER['REQUEST_METHOD'] === 'GET' && ($_GET['view'] ?? '') === 'preview') {
    try {
        $saved = CmsDraftStore::get($pdo);
        $manifest = file_get_contents($app.'/Config/content-fields-v10.json');
        $html = file_get_contents($app.'/Templates/site-v10.html');
        $seed = file_get_contents($dev
            ? $root.'/database/seeds/faq-v10.json'
            : $root.'/celikom-private/database/seeds/faq-v10.json');
        if (!is_string($manifest) || !is_string($html) || !is_string($seed)) {
            throw new RuntimeException('Missing approved preview files');
        }
        $preview=CmsEditor::validate($html,$manifest,$seed,[
            'content'=>$saved['content'],'faq'=>$saved['faq']
        ]);
        $selection=CmsMediaAssignment::get($pdo);
        if($selection['asset_id']!==null) {
            $folder=getenv('CELIKOM_SITE_MEDIA_DIR');
            if(!is_string($folder) || $folder==='') {
                throw new RuntimeException('Selected image requires private storage');
            }
            $media=CmsMediaStore::privatePreview($pdo,$selection['asset_id'],
                $folder,$dev ? $root.'/public' : $root.'/public_html');
            $preview=CmsMediaAssignment::privatePage(
                $preview,$selection['asset_id'],$media['alt']
            );
        }
        $preview=$dev ? $preview : \Celikom\Website\CmsV10OwnerMotion::apply($preview);
        if($dev || ($stagingApproved && !$productionApproved)){
            $preview=\Celikom\Website\CommercialLegalPreview::footer($preview);
        }
        echo $preview;
    } catch (\Throwable $e) {
        error_log('CELIKOM CMS: preview failed');
        http_response_code(503);
        echo 'Предпросмотр временно недоступен.';
    }
    exit;
}
$fields = [];
$current = ['version'=>0,'content'=>[],'faq'=>[]];
$faqItems=[];
$history=[];
$published=null;
$mediaFiles=[];
$mediaSelection=['version'=>0,'asset_id'=>null];
$mediaEnabled=is_string(getenv('CELIKOM_SITE_MEDIA_DIR')) &&
    is_dir((string)getenv('CELIKOM_SITE_MEDIA_DIR'));
$cmsGroupLabels=[
    'head'=>'SEO и метаданные','header'=>'Шапка сайта',
    'top'=>'Первый экран','features'=>'Преимущества',
    'how'=>'Как работает','sound'=>'Сравнение звука',
    'player'=>'Плеер','contribute'=>'Участие',
    'transparency'=>'Прозрачность','faq'=>'FAQ на странице',
    'rewards'=>'Бонусы и награды','install'=>'Установка',
    'closing'=>'Финальный блок','footer'=>'Подвал сайта'
];
$cmsGroups=[];
if ($admin !== null) {
    try {
        $manifest = file_get_contents($app.'/Config/content-fields-v10.json');
        if (!is_string($manifest)) throw new RuntimeException('Missing manifest');
        $fields = CmsEditor::fields($manifest);
        foreach($fields as $field) {
            $section=(string)$field['section'];
            $cmsGroups[$section]=($cmsGroups[$section]??0)+1;
        }
        $current = CmsDraftStore::get($pdo);
        $faqSeed=file_get_contents($dev
            ? $root.'/database/seeds/faq-v10.json'
            : $root.'/celikom-private/database/seeds/faq-v10.json');
        if(!is_string($faqSeed))throw new RuntimeException('FAQ seed missing');
        $faqItems=CmsFaqManager::rows($faqSeed,$current['faq']);
        $history=CmsRevisions::history($pdo);
        $published=CmsRevisions::publishedId($pdo);
        $mediaFiles=CmsMediaStore::recent($pdo);
        $mediaSelection=CmsMediaAssignment::get($pdo);
    } catch (\Throwable $e) {
        error_log('CELIKOM CMS: draft could not be loaded');
        http_response_code(503);
        echo 'Редактор временно недоступен.';
        exit;
    }
}
?><!doctype html>
<html lang="ru"><head><meta charset="utf-8"/><meta name="viewport" content="width=device-width,initial-scale=1"/>
<title>CELIKOM — панель сайта</title>
<style>
:root{font-family:system-ui,sans-serif;color:#F7F8F4;background:#0B1013}
*{box-sizing:border-box}body{margin:0;padding:24px}main{max-width:1040px;margin:0 auto}
h1{font-size:clamp(24px,4vw,38px)}h2{font-size:20px;margin-top:32px}
header{display:flex;align-items:center;justify-content:space-between;gap:16px;flex-wrap:wrap}
form{margin:0}.panel{padding:24px;border:1px solid #375048;border-radius:18px;background:#14201D}
label{display:block;margin:18px 0 6px;font-size:14px}
input,textarea{display:block;width:100%;padding:12px;color:#111;background:#F7F8F4;border:1px solid #95B1A7;border-radius:9px;font:inherit}
textarea{min-height:92px;resize:vertical}
button,.action{display:inline-block;cursor:pointer;margin-top:14px;padding:12px 20px;border:0;border-radius:999px;background:#66E0BF;color:#071814;font-weight:700;text-decoration:none;font:inherit}
.action{margin-left:10px}.muted{color:#B8CAC4;font-size:14px}.error{color:#FFC7BF}.ok{color:#9BE8CE}
.section-editor{margin:12px 0;border:1px solid #375048;border-radius:12px;padding:0 14px}
.section-editor summary{cursor:pointer;padding:16px 0;font-weight:700;font-size:18px;list-style:revert}
.section-editor[open] summary{border-bottom:1px solid #375048}
.section-editor label:last-child{margin-bottom:18px}
.section-editor summary:focus-visible,.faq-entry summary:focus-visible{outline:2px solid #66E0BF;outline-offset:4px}
.panel{min-width:0}input,textarea,select{max-width:100%;min-width:0}
/* Owner-only CMS: comfortable touch targets, including native mobile selects. */
button,.action,select,input:not([type="checkbox"]):not([type="hidden"]){min-height:44px}

select{display:block;width:100%;padding:10px;border-radius:9px;font:inherit}
.faq-entry{padding:12px 0;border-bottom:1px solid #375048}
.faq-entry summary{cursor:pointer;font-weight:600;display:flex;align-items:center;min-height:44px}
.faq-entry form{padding:14px 0}
.faq-fields{display:grid;grid-template-columns:1fr 1fr;gap:12px}
.faq-fields label{margin-top:0}
.faq-fields .wide{grid-column:1/-1}
.inline-check{display:flex;align-items:center;gap:8px}
.inline-check input{width:auto}
.secnav{display:flex;flex-wrap:wrap;gap:16px;margin:14px 0 24px}
.secnav a{color:#9BE8CE}
.revision-row{display:flex;gap:14px;align-items:center;flex-wrap:wrap;
padding:12px 0;border-bottom:1px solid #375048}
.revision-row form{display:flex;gap:12px;align-items:center;flex-wrap:wrap}
.revision-row label{margin:0}
.revision-row input[type="checkbox"]{width:auto}
.revision-current{font-weight:700;color:#9BE8CE}
.small-note{font-size:13px;color:#B8CAC4}

@media(max-width:600px){.faq-fields{grid-template-columns:1fr}}

@media(max-width:600px){
body{padding:12px;padding-bottom:calc(16px + env(safe-area-inset-bottom))}
main{width:100%;min-width:0}
.panel{padding:16px}
.section-editor{margin:10px 0;padding:0 10px}
button,.action{width:100%;margin-left:0;text-align:center}
.revision-row,.revision-row form{width:100%;align-items:stretch;flex-direction:column}
header{align-items:center}
header form{flex:0 0 auto}
header button{width:auto}
.secnav{display:grid;grid-template-columns:1fr 1fr;gap:10px}
.secnav a{display:block;min-height:44px;padding:10px;border:1px solid #375048;border-radius:10px}
label.inline-check{min-height:44px}
.faq-fields{grid-template-columns:1fr}
}

</style>
<link rel="stylesheet" href="/assets/css/v10/manrope-local.css"/>
<link rel="stylesheet" href="/assets/css/admin-workspace.css?v=518"/>
<script defer src="/assets/js/admin-workspace.js?v=517"></script>
</head><body class="<?= $admin!==null?'cms-authenticated':'cms-login' ?>"><main>
<header class="cms-topbar"><div><h1>CELIKOM <span style="color:#55bf96">/</span> Панель сайта</h1><span class="cms-top-meta">Редактирование и публикация</span></div>
<?php if ($admin !== null): ?>
<form method="post" action="/admin/"><input type="hidden" name="csrf" value="<?=cmsEscape($csrf)?>"/><input type="hidden" name="action" value="logout"/><button type="submit">Выйти</button></form>
<?php endif; ?></header>
<?php if ($error !== null): ?><p role="alert" class="error"><?=cmsEscape($error)?></p><?php endif; ?>
<?php if ($admin === null): ?>
<section class="panel cms-login-wrap"><h2>Вход администратора</h2>
<p class="muted">Войди, чтобы редактировать сайт.</p>
<form method="post" action="/admin/">
<input type="hidden" name="csrf" value="<?=cmsEscape($csrf)?>"/><input type="hidden" name="action" value="login"/>
<label for="username">Логин</label><input id="username" name="username" autocomplete="username" required maxlength="80"/>
<label for="password">Пароль</label><input id="password" type="password" name="password" autocomplete="current-password" required/>
<button type="submit">Войти</button></form></section>
<?php else: ?>
<div class="cms-shell">
<aside class="cms-sidebar" aria-label="Навигация административной панели">
<div><div class="cms-side-tag">Разделы</div><div class="cms-side-heading">Управление сайтом</div></div>
<nav class="cms-side-menu" aria-label="Разделы CMS">
<a href="#overview" data-cms-link="overview"><span class="cms-menu-icon"><svg viewBox="0 0 24 24" aria-hidden="true"><path d="m3 10 9-7 9 7v10a1 1 0 0 1-1 1H4a1 1 0 0 1-1-1z"/><path d="M9 21v-7h6v7"/></svg></span>Обзор</a>
<a href="#text-editor" data-cms-link="text-editor"><span class="cms-menu-icon"><svg viewBox="0 0 24 24" aria-hidden="true"><path d="m4 20 4.2-.8L20 7.4 16.6 4 4.8 15.8z"/><path d="m14.9 5.8 3.4 3.4"/></svg></span>Тексты сайта</a>
<a href="#faq-editor" data-cms-link="faq-editor"><span class="cms-menu-icon"><svg viewBox="0 0 24 24" aria-hidden="true"><path d="M9.1 9a3.1 3.1 0 1 1 5.7 1.7c-.8 1.1-2.8 1.6-2.8 3.3"/><path d="M12 18.3h.01"/><circle cx="12" cy="12" r="9"/></svg></span>FAQ</a>
<a href="#media-editor" data-cms-link="media-editor"><span class="cms-menu-icon"><svg viewBox="0 0 24 24" aria-hidden="true"><rect x="3" y="4" width="18" height="16" rx="2"/><circle cx="8.2" cy="9.2" r="1.4"/><path d="m4 17 5-5 4 4 3-3 4 4"/></svg></span>Медиатека</a>
<a href="#revision-editor" data-cms-link="revision-editor"><span class="cms-menu-icon"><svg viewBox="0 0 24 24" aria-hidden="true"><path d="M4 11a8 8 0 1 1 2.5 6"/><path d="M4 4v7h7"/><path d="M12 8v4l3 2"/></svg></span>Публикации</a>
</nav>

<div class="cms-side-footer"><a href="/" target="_blank" rel="noopener">↗ Открыть сайт CELIKOM</a><small>Сайт пока закрыт для посетителей.</small></div>
</aside>
<div class="cms-main">
<?php if (in_array($_GET['saved'] ?? '', ['1','faq'], true)): ?><p class="ok" role="status">Изменения сохранены.</p><?php endif; ?>
<?php if (($_GET['saved']??'')==='published'): ?><p class="ok" role="status">Версия опубликована. Сайт по-прежнему закрыт для посетителей.</p><?php endif; ?>
<?php if (($_GET['saved']??'')==='media-choice'): ?><p class="ok" role="status">Изображение выбрано для предпросмотра.</p><?php endif; ?>
<?php if (($_GET['saved']??'')==='media'): ?><p class="ok" role="status">Изображение добавлено в медиатеку.</p><?php endif; ?>
<?php if (($_GET['saved']??'')==='restored'): ?><p class="ok" role="status">Предыдущая версия восстановлена.</p><?php endif; ?>
<section class="cms-overview" data-cms-view="overview" id="overview">
<div class="cms-page-heading"><div><div class="cms-kicker">Рабочий стол</div><h2>Обзор сайта</h2><p>Все разделы сайта в одном месте. Выбери нужный, чтобы начать.</p></div><span class="cms-pill">Закрытый доступ</span></div>
<div class="cms-status-summary">
<div class="cms-stat"><strong>№<?=(int)$current['version']?></strong><span>Черновик</span></div>
<div class="cms-stat"><strong><?=$published===null?'—':'№'.(int)$published?></strong><span>Версия сайта</span></div>
<div class="cms-stat"><strong><?=count($faqItems)?></strong><span>Вопросов FAQ</span></div>
</div>
<?php $androidOwnerCode=(new \Celikom\Website\AndroidOwnerReleaseInfo())->version(); ?>
<div class="cms-block-label">Android · закрытая тестовая сборка</div>
<p class="muted">Отдельно от основной версии. <?= $androidOwnerCode===null?'Новая тестовая APK ещё не подготовлена на сервере.':'Доступна проверенная APK версии '.cmsEscape($androidOwnerCode).'.' ?></p>
<?php if ($androidOwnerCode!==null): ?>
<p><a href="/downloads/android/a1-owner/latest.apk" target="_blank" rel="noopener noreferrer nofollow">Скачать тестовую APK для Android</a></p>
<p class="muted">Для скачивания потребуются отдельные данные доступа к тестовым версиям. Не удаляй установленный CELIKOM — обновляй поверх.</p>
<?php endif; ?>
<div class="cms-block-label">Выбери раздел</div>
<div class="cms-card-grid">
<a class="cms-home-card" href="#text-editor" data-cms-link="text-editor"><span class="cms-card-arrow">↗</span><span class="cms-card-icon"><svg viewBox="0 0 24 24" aria-hidden="true"><path d="m4 20 4.2-.8L20 7.4 16.6 4 4.8 15.8z"/><path d="m14.9 5.8 3.4 3.4"/></svg></span><strong>Тексты сайта</strong><span>Заголовки, кнопки, описания и ссылки. Каждый блок отдельно.</span></a>
<a class="cms-home-card" href="#faq-editor" data-cms-link="faq-editor"><span class="cms-card-arrow">↗</span><span class="cms-card-icon"><svg viewBox="0 0 24 24" aria-hidden="true"><path d="M9.1 9a3.1 3.1 0 1 1 5.7 1.7c-.8 1.1-2.8 1.6-2.8 3.3"/><path d="M12 18.3h.01"/><circle cx="12" cy="12" r="9"/></svg></span><strong>Вопросы и ответы</strong><span>Найди вопрос и измени его ответ.</span></a>
<a class="cms-home-card" href="#media-editor" data-cms-link="media-editor"><span class="cms-card-arrow">↗</span><span class="cms-card-icon"><svg viewBox="0 0 24 24" aria-hidden="true"><rect x="3" y="4" width="18" height="16" rx="2"/><circle cx="8.2" cy="9.2" r="1.4"/><path d="m4 17 5-5 4 4 3-3 4 4"/></svg></span><strong>Медиатека</strong><span>Изображения и предварительный просмотр.</span></a>
<a class="cms-home-card" href="#revision-editor" data-cms-link="revision-editor"><span class="cms-card-arrow">↗</span><span class="cms-card-icon"><svg viewBox="0 0 24 24" aria-hidden="true"><path d="M4 11a8 8 0 1 1 2.5 6"/><path d="M4 4v7h7"/><path d="M12 8v4l3 2"/></svg></span><strong>Публикации</strong><span>Сохранение версий и история изменений.</span></a>
</div>
<p class="cms-info-strip">Изменения можно сохранить как черновик, а опубликовать позже.</p>
</section>
<section class="panel admin-view" data-cms-view="text-editor" id="text-editor">
<div class="cms-workspace-header"><div class="cms-kicker">Контент</div><h2>Тексты сайта</h2></div>
<p class="muted">Выбери блок, измени текст и сохрани. Номер черновика: <?= (int)$current['version']?>.</p>
<nav class="secnav" aria-label="Разделы редактора">
<a href="#text-editor">Секции сайта</a><a href="#faq-editor">Вопросы FAQ</a>
<a href="#revision-editor">Публикации и откат</a>
<a href="#media-editor">Медиа</a>
<a href="/admin/?view=preview" target="_blank" rel="noopener">Предпросмотр</a>
</nav>

<div class="cms-editor-summary">Выбери блок сайта, который хочешь изменить.</div>
<div class="cms-group-layout"><nav class="cms-groups-nav" aria-label="Секции сайта"><div class="cms-groups-caption">Разделы страницы</div>
<?php foreach($cmsGroups as $cmsGroup=>$cmsCount): ?>
<button class="cms-group-button" type="button" data-cms-group-select="<?=cmsEscape($cmsGroup)?>" aria-pressed="false"><span><?=cmsEscape($cmsGroupLabels[$cmsGroup]??$cmsGroup)?></span><span><?=$cmsCount?></span></button>
<?php endforeach; ?>
</nav><div class="cms-groups-fields">
<form method="post" action="/admin/">
<input type="hidden" name="csrf" value="<?=cmsEscape($csrf)?>"/><input type="hidden" name="action" value="save"/>
<input type="hidden" name="version" value="<?= (int)$current['version']?>"/>
<?php $previousSection=''; foreach($fields as $key=>$field):
$section=(string)$field['section'];
if ($section!==$previousSection):
    if ($previousSection!=='') echo '</div></details>';
    echo '<details class="section-editor" data-cms-group="'.cmsEscape($section).'"'.($previousSection===''?' open':'').'><summary>'.cmsEscape($cmsGroupLabels[$section]??(string)($field['section_label']??$section)).'</summary><div>';
    $previousSection=$section;
endif;
$value=$current['content'][$key]??$field['default'];
?>
<label for="<?=cmsEscape($key)?>"><?=cmsEscape((string)$field['label'])?></label>
<textarea id="<?=cmsEscape($key)?>" name="text[<?=cmsEscape($key)?>]" maxlength="<?= (int)($field['max_chars']??100)?>"><?=cmsEscape((string)$value)?></textarea>
<?php endforeach; if($previousSection!=='')echo '</div></details>'; ?>
<div class="cms-save-line"><button type="submit">Сохранить черновик</button>
<a class="action" href="/admin/?view=preview" target="_blank" rel="noopener">Посмотреть результат</a></div>
</form></div></div></section>
<section class="panel admin-view" data-cms-view="faq-editor" id="faq-editor">
<div class="cms-faq-page-head">
<div><h2>Вопросы и ответы</h2>
<p class="muted">Выбери вопрос, чтобы изменить название, ответ или категорию. Изменения сначала сохраняются в черновике.</p></div>
<a class="action cms-faq-preview" href="/admin/?view=preview#faq" target="_blank" rel="noopener" aria-label="Посмотреть результат FAQ на сайте">Посмотреть результат</a>
</div>
<div class="cms-faq-tools">
<div class="cms-faq-tabs" role="group" aria-label="Категории FAQ">
<button class="cms-faq-tab" type="button" data-faq-filter="all" aria-pressed="true">Все</button>
<button class="cms-faq-tab" type="button" data-faq-filter="start" aria-pressed="false">Установка и работа</button>
<button class="cms-faq-tab" type="button" data-faq-filter="rewards" aria-pressed="false">Бонусы</button>
<button class="cms-faq-tab" type="button" data-faq-filter="music" aria-pressed="false">Песни</button>
<button class="cms-faq-tab" type="button" data-faq-filter="help" aria-pressed="false">Помощь</button>
</div><div class="cms-faq-search-row">
<input id="cms-faq-search" type="search" aria-label="Найти вопрос FAQ" placeholder="Найти вопрос по названию…" autocomplete="off"/>
<span id="cms-faq-count" role="status" aria-live="polite">Показано вопросов: <?=count($faqItems)?></span></div></div>
<?php foreach ($faqItems as $faqItem): ?>
<details class="faq-entry" data-faq-category="<?=cmsEscape((string)$faqItem['category'])?>"><summary>
<?=cmsEscape((string)$faqItem['question'])?>
<?php if(!$faqItem['is_visible']): ?><span class="cms-faq-hidden-label">Скрыт</span><?php endif; ?>
</summary>

<form method="post" action="/admin/#faq-editor">
<input type="hidden" name="csrf" value="<?=cmsEscape($csrf)?>"/>
<input type="hidden" name="action" value="faq_update"/>
<input type="hidden" name="version" value="<?= (int)$current['version']?>"/>
<input type="hidden" name="faq_id" value="<?=cmsEscape((string)$faqItem['id'])?>"/>
<div class="faq-fields">
<label class="wide">Вопрос
<input name="question" required maxlength="400" value="<?=cmsEscape((string)$faqItem['question'])?>"/></label>
<label class="wide">Ответ
<textarea name="answer" required maxlength="3000"><?=cmsEscape((string)$faqItem['answer'])?></textarea></label>
<label>Категория<select name="category">
<?php foreach (['start'=>'Установка и работа','rewards'=>'Бонусы и стоимость','music'=>'Песни и модерация','help'=>'Аккаунт и помощь'] as $cat=>$catName): ?>
<option value="<?=cmsEscape($cat)?>" <?= $faqItem['category']===$cat?'selected':''?>><?=cmsEscape($catName)?></option>
<?php endforeach; ?>
</select></label>
<label>Порядок<input type="number" name="sort_order" min="0" max="100000" required value="<?= (int)$faqItem['sort_order']?>"/></label>
<label class="inline-check wide"><input type="checkbox" name="visible" value="1" <?= $faqItem['is_visible']?'checked':''?>/>Показывать вопрос</label>
</div>
<div class="cms-save-line cms-faq-actions">
<button type="submit">Сохранить вопрос в черновик</button>
<a class="action" href="/admin/?view=preview#<?=cmsEscape((string)$faqItem['id'])?>" target="_blank" rel="noopener" aria-label="Посмотреть сохранённый вопрос в предпросмотре">Посмотреть результат</a>
</div>
</form>
</details>
<?php endforeach; ?>
<div class="cms-create-faq"><h2>Добавить вопрос</h2>
<form method="post" action="/admin/#faq-editor">
<input type="hidden" name="csrf" value="<?=cmsEscape($csrf)?>"/>
<input type="hidden" name="action" value="faq_create"/>
<input type="hidden" name="version" value="<?= (int)$current['version']?>"/>
<label>Вопрос<input name="question" required maxlength="400"/></label>
<label>Ответ<textarea name="answer" required maxlength="3000"></textarea></label>
<label>Категория<select name="category">
<option value="help">Аккаунт и помощь</option>
<option value="start">Установка и работа</option>
<option value="music">Песни и модерация</option>
<option value="rewards">Бонусы и стоимость</option>
</select></label>
<div class="cms-save-line cms-faq-actions">
<button type="submit">Добавить скрытый вопрос в черновик</button>
<a class="action" href="/admin/?view=preview#faq" target="_blank" rel="noopener" aria-label="Посмотреть FAQ на сайте">Посмотреть результат</a>
</div>
</form></div>
</section>
<section class="panel admin-view" data-cms-view="revision-editor" id="revision-editor">
<h2>Публикации</h2>
<p class="muted">Текущая версия: <strong><?= $published===null?'ещё не опубликована':'№'.(int)$published ?></strong>. Здесь можно сохранить новую версию или вернуться к прежней. Сайт остаётся закрытым для посетителей.</p>
<form method="post" action="/admin/#revision-editor">
<input type="hidden" name="csrf" value="<?=cmsEscape($csrf)?>"/>
<input type="hidden" name="action" value="publish"/>
<input type="hidden" name="version" value="<?=(int)$current['version']?>"/>
<label for="publication-note">Что изменилось?</label>
<input id="publication-note" name="note" maxlength="255" value="" placeholder="Например: обновлён первый экран"/>
<label class="inline-check"><input type="checkbox" name="confirm" value="yes" required/>
Опубликовать изменения из черновика №<?= (int)$current['version']?></label>
<button type="submit" <?= $current['version']<1?'disabled':''?>>Опубликовать версию</button>
</form>
<h2>История версий</h2>
<?php if ($history===[]): ?><p class="muted">Пока нет сохранённых версий.</p><?php endif; ?>
<?php foreach ($history as $revision): ?>
<div class="revision-row">
<div><strong>№<?=(int)$revision['id']?></strong>
<?php if($published===$revision['id']): ?><span class="revision-current"> · текущая</span><?php endif; ?>
<div class="small-note"><?=cmsEscape($revision['at'])?> · <?=cmsEscape($revision['note'])?></div></div>
<?php if ($published!==null && $published!==$revision['id']): ?>
<form method="post" action="/admin/#revision-editor">
<input type="hidden" name="csrf" value="<?=cmsEscape($csrf)?>"/>
<input type="hidden" name="action" value="restore"/>
<input type="hidden" name="version" value="<?=(int)$published?>"/>
<input type="hidden" name="target_revision" value="<?=(int)$revision['id']?>"/>
<input type="hidden" name="note" value="Восстановление редакции №<?=(int)$revision['id']?>"/>
<label class="inline-check"><input type="checkbox" name="confirm" value="yes" required/>
Подтверждаю восстановление</label>
<button type="submit">Восстановить №<?=(int)$revision['id']?></button>
</form>
<?php endif; ?>
</div>
<?php endforeach; ?>
</section>
<section class="panel admin-view" data-cms-view="media-editor" id="media-editor">
<h2>Медиатека</h2>
<p class="muted">Загружай изображения и проверяй, как они будут выглядеть. Пока выбор влияет только на предпросмотр.</p>
<?php if($mediaEnabled): ?>
<form method="post" action="/admin/#media-editor">
<input type="hidden" name="csrf" value="<?=cmsEscape($csrf)?>"/>
<input type="hidden" name="action" value="media_select"/>
<input type="hidden" name="selection_version" value="<?=(int)$mediaSelection['version']?>"/>
<label for="media-pending-id">Изображение в предпросмотре</label>
<select id="media-pending-id" name="asset_id">
<option value="original" <?=$mediaSelection['asset_id']===null?'selected':''?>>Исходное изображение</option>
<?php foreach($mediaFiles as $item): ?>
<option value="<?=(int)$item['id']?>" <?=$mediaSelection['asset_id']===(int)$item['id']?'selected':''?>>#<?=(int)$item['id']?> · <?=cmsEscape((string)$item['original_filename'])?></option>
<?php endforeach; ?>
</select>
<button type="submit">Сохранить выбор</button>
<a class="action" href="/admin/?view=preview" target="_blank" rel="noopener">Посмотреть результат</a>
</form>
<?php endif; ?>
<p class="muted">Загруженные изображения доступны только здесь. На сайте они не появятся до отдельного подтверждения.</p>
<?php if($mediaEnabled): ?>
<form method="post" action="/admin/#media-editor" enctype="multipart/form-data">
<input type="hidden" name="csrf" value="<?=cmsEscape($csrf)?>"/>
<input type="hidden" name="action" value="media_upload"/>
<label>Изображение (PNG/JPEG/WebP, до 2 МБ)
<input type="file" name="image" accept="image/png,image/jpeg,image/webp" required/></label>
<label>Описание изображения
<input name="alt" type="text" required maxlength="300"/></label>
<button type="submit">Загрузить изображение</button>
</form>
<?php else: ?>
<p class="muted">Загрузка изображений временно недоступна.</p>
<?php endif; ?>
<?php if($mediaFiles===[]): ?><p class="muted">Файлы ещё не загружены.</p><?php endif; ?>
<?php foreach($mediaFiles as $asset): ?>
<div class="revision-row">
<img src="/admin/?view=media&amp;id=<?=(int)$asset['id']?>" alt="<?=cmsEscape((string)$asset['alt_text'])?>" loading="lazy" width="140" height="90" style="width:140px;height:auto;max-height:110px;object-fit:contain;border:1px solid #375048;border-radius:8px"/>
<strong>#<?=(int)$asset['id']?></strong>
<span><?=cmsEscape((string)$asset['original_filename'])?></span>
<span class="small-note"><?=cmsEscape((string)$asset['mime_type'])?> ·
<?=(int)$asset['pixel_width']?>×<?=(int)$asset['pixel_height']?></span>
<span><?=cmsEscape((string)$asset['alt_text'])?></span>
</div>
<?php endforeach; ?>
</section>
</div></div><!-- cms-main / cms-shell -->
<?php endif; ?>
</main></body></html>
LEGAL_ADMIN
check_blob "$tmp/admin" b3e2c9faecd6646ff88f893cd1b593900a3ce9ea candidate-admin
check_blob "$tmp/class" 30ab390390929da319ff4820f0c00a8dc9a6817d candidate-class
check_blob "$tmp/config" 6b29de935ff310877b4a423a3c382565915474e4 candidate-config
php -l "$tmp/admin" >/dev/null
php -l "$tmp/class" >/dev/null
python3 -m json.tool "$tmp/config" >/dev/null
cat > "$tmp/verify.php" <<'LEGAL_VERIFY'
<?php
declare(strict_types=1);
try{
 $app=$argv[1];require $app.'/bootstrap.php';
 if(!\Celikom\Website\CmsStagingGate::approved($app)||\Celikom\Website\CmsReleaseGate::approved($app)||file_exists($app.'/release-approved.php')||is_link($app.'/release-approved.php'))throw new RuntimeException();
 $pdo=\Celikom\Website\Database::connect(\Celikom\Website\CmsConfig::databaseSettings());
 $pdo->exec('SET SESSION TRANSACTION READ ONLY');
 $draft=\Celikom\Website\CmsDraftStore::get($pdo);
 $p=\Celikom\Website\CmsRevisions::publishedId($pdo);
 $home=\Celikom\Website\CmsV10OwnerMotion::apply(\Celikom\Website\CmsEditor::validate(file_get_contents($app.'/Templates/site-v10.html'),file_get_contents($app.'/Config/content-fields-v10.json'),file_get_contents(dirname($app).'/database/seeds/faq-v10.json'),['content'=>$draft['content'],'faq'=>$draft['faq']]));
 if($argv[2]==='after'){
  $home=\Celikom\Website\CommercialLegalPreview::footer($home);
  foreach(['id="subscription"','celikom.music@proton.me','https://t.me/celikom_music','https://www.instagram.com/celikom.music/'] as $part) if(!str_contains($home,$part))throw new RuntimeException();
  foreach(['privacy','terms','payment','contacts'] as $id){
   $page=\Celikom\Website\CommercialLegalPreview::page($id);
   if(!str_contains($page,'Закрытый черновик')||!str_contains($home,'href="/admin/?view=legal&amp;doc='.$id.'"'))throw new RuntimeException();
  }
 }
 if(!str_contains($home,'/downloads/windows/CELIKOM-Windows-stable.exe')||!str_contains($home,'faq-question-37')||!str_contains($home,'owner-sound-player.js?v=511'))throw new RuntimeException();
 echo json_encode(['draft_version'=>$draft['version'],'published_id'=>$p,'draft_digest'=>hash('sha256',json_encode($draft,JSON_THROW_ON_ERROR))],JSON_THROW_ON_ERROR)."\n";
}catch(Throwable $e){fwrite(STDERR,"WEBSITE_LIVE_RENDER_OR_GATE_REFUSED\n");exit(1);}
LEGAL_VERIFY
cat > "$tmp/verify_legal_preview.py" <<'LEGAL_HTTP'
import base64,re,sys,urllib.request,urllib.error,hashlib
from pathlib import Path
secret={}
for line in Path('/root/celikom-secrets/celikom-owner-basic-verification.txt').read_text().splitlines():
 m=re.fullmatch(r'\s*(HTTP Basic username|HTTP Basic password)\s*[:=]\s*(.*?)\s*',line,re.I)
 if m:secret[m[1].lower()]=m[2]
auth=base64.b64encode((secret['http basic username']+':'+secret['http basic password']).encode()).decode()
def read(path,authenticated=False):
 headers={'Authorization':'Basic '+auth} if authenticated else {}
 try:
  with urllib.request.urlopen(urllib.request.Request('https://celikom.com'+path,headers=headers),timeout=20) as r:return r.status,r.read(1800000)
 except urllib.error.HTTPError as e:return e.code,e.read(10000)
routes=['/','/admin/','/admin/?view=preview']+['/admin/?view=legal&doc='+k for k in ['privacy','terms','payment','contacts']]
for route in routes:assert read(route)[0]==401,'WEBSITE_ANONYMOUS_GUARD_FAILED'
status,body=read('/',True)
assert status==200 and b'/downloads/windows/CELIKOM-Windows-stable.exe' in body and b'id="faq"' in body and b'owner-sound-player.js?v=511' in body
assert b'celikom-legal-footer' not in body
if sys.argv[1]=='after':
 assert read('/admin/',True)[0]==200
 for route in routes[3:]:assert read(route,True)[0]==404,'WEBSITE_CMS_SESSION_GUARD_FAILED'
print(hashlib.sha256(body).hexdigest())
LEGAL_HTTP
chown "$uid:$gid" "$tmp" "$tmp/verify.php"
chmod 0700 "$tmp"; chmod 0600 "$tmp/verify.php"
run_php(){ runuser -u "$actor" -- env -i PATH=/usr/bin:/bin php -d display_errors=0 -d log_errors=0 "$tmp/verify.php" "$app" "$1"; }
python3 -c 'import http.client, urllib.request; print("PYTHON_IMPORT_OK")'
before="$(run_php before)"
homebefore="$(python3 "$tmp/verify_legal_preview.py" before)"
check_blob "$old" 2aaa14a4284e1b32bd718129eaad692190bbfd1a live-admin-before-install
for p in "$class" "$config"; do [[ ! -e "$p" && ! -L "$p" ]] || { echo WEBSITE_LEGAL_FILES_ALREADY_EXIST; exit 1; }; done
backup="$(mktemp -d /root/celikom-legal-preview-backup.XXXXXXXX)"
cp -p "$old" "$backup/admin-index.php"
done_class=0; done_config=0; done_admin=0; finished=0
rollback(){
 if [[ "$finished" != 1 ]]; then
  if [[ "$done_admin" == 1 ]]; then cp -p "$backup/admin-index.php" "$old.legal-rollback"; mv -f "$old.legal-rollback" "$old"; fi
  if [[ "$done_config" == 1 ]]; then rm -f -- "$config"; fi
  if [[ "$done_class" == 1 ]]; then rm -f -- "$class"; fi
  echo WEBSITE_LEGAL_PREVIEW_ROLLED_BACK
 fi
 rm -f -- "$class.legal-new" "$config.legal-new" "$old.legal-new"
 rm -rf -- "$tmp"
}
trap rollback EXIT
install -o "$(stat -c %u "$app/src/CmsEditor.php")" -g "$(stat -c %g "$app/src/CmsEditor.php")" -m "$(stat -c %a "$app/src/CmsEditor.php")" "$tmp/class" "$class.legal-new"
mv -T "$class.legal-new" "$class"; done_class=1
install -o "$(stat -c %u "$app/Config/content-fields-v10.json")" -g "$(stat -c %g "$app/Config/content-fields-v10.json")" -m "$(stat -c %a "$app/Config/content-fields-v10.json")" "$tmp/config" "$config.legal-new"
mv -T "$config.legal-new" "$config"; done_config=1
install -o "$(stat -c %u "$old")" -g "$(stat -c %g "$old")" -m "$(stat -c %a "$old")" "$tmp/admin" "$old.legal-new"
mv -T "$old.legal-new" "$old"; done_admin=1
check_blob "$old" b3e2c9faecd6646ff88f893cd1b593900a3ce9ea installed-admin
check_blob "$class" 30ab390390929da319ff4820f0c00a8dc9a6817d installed-class
check_blob "$config" 6b29de935ff310877b4a423a3c382565915474e4 installed-config
after="$(run_php after)"
homeafter="$(python3 "$tmp/verify_legal_preview.py" after)"
[[ "$before" == "$after" ]] || { echo WEBSITE_CMS_STATE_CHANGED_REFUSED; exit 1; }
[[ "$homebefore" == "$homeafter" ]] || { echo WEBSITE_PUBLISHED_HOME_CHANGED_REFUSED; exit 1; }
finished=1
printf 'WEBSITE_CMS_STATE_UNCHANGED %s\n' "$after"
echo WEBSITE_LEGAL_PREVIEW_LIVE_RENDER_AUTH_AND_ROLLBACK_BACKUP_PASS
