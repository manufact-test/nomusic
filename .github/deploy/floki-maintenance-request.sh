#!/bin/bash
set -Eeuo pipefail
umask 077
[[ "$(id -u)" == 0 ]]
# Exact tested owner preview fc670e4c22684494248003698c2a467858b50505. No CMS writes or public release.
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
check_blob "$old" 9faa172f5e9328a3668d9fb0dcae69a96e88fa76 admin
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
    private const CSS='
.celikom-legal-footer{margin:22px 0 0;padding:24px 0 0;border-top:1px solid #dfe5df;font-size:14px;line-height:1.55}
.celikom-legal-footer-grid{display:grid;grid-template-columns:repeat(2,minmax(0,1fr));gap:22px}
.celikom-legal-footer h3{margin:0 0 9px;font-size:15px;color:#18312a}
.celikom-legal-footer a{display:block;color:#264c40;text-decoration:none;width:fit-content;margin:6px 0}
.celikom-legal-footer a:hover,.celikom-legal-footer a:focus-visible{text-decoration:underline}
.celikom-legal-footer p{margin:5px 0;color:#52675f;max-width:38ch}
.celikom-legal-note{font-size:12px;margin-top:18px!important;color:#52675f}
@media(max-width:540px){.celikom-legal-footer-grid{grid-template-columns:1fr;gap:14px}.celikom-legal-footer{padding-top:18px}}
';
    private static function esc(string $s):string{return htmlspecialchars($s,ENT_QUOTES|ENT_SUBSTITUTE,'UTF-8');}
    public static function allowed(mixed $id):bool{return is_string($id)&&isset(self::NAV[$id]);}
    public static function footer(string $html):string
    {
        if(substr_count($html,'</footer>')!==1||substr_count($html,'</head>')!==1||str_contains($html,'celikom-legal-footer'))
            throw new \RuntimeException('Unexpected approved footer structure');
        $nav='';
        foreach(['privacy','terms','payment'] as $key){
            $nav.='<a href="/admin/?view=legal&amp;doc='.$key.'">'.self::esc(self::NAV[$key]).'</a>';
        }
        $footer='<div class="celikom-legal-footer"><div class="celikom-legal-footer-grid">'
            .'<div><h3>Документы</h3>'.$nav.'</div>'
            .'<div><h3>Связь с нами</h3><a href="/admin/?view=legal&amp;doc=contacts">Контакты и поддержка</a>'
            .'<p>Нужна помощь? Открой раздел поддержки в CELIKOM.</p></div></div>'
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
        $pending='';
        foreach($p['pending'] as $item)$pending.='<li>'.self::esc($item).'</li>';
        $title=self::esc($p['title']);$intro=self::esc($p['intro']);
        return '<!doctype html><html lang="ru"><head><meta charset="utf-8"><meta name="viewport" content="width=device-width,initial-scale=1">'
            .'<meta name="robots" content="noindex,nofollow,noarchive"><title>'.$title.' — CELIKOM</title>'
            .'<link rel="stylesheet" href="/assets/css/v10/manrope-local.css"><style>'
            .'*,*::before,*::after{box-sizing:border-box}body{margin:0;background:#f7f8f4;color:#14251e;font-family:Manrope,system-ui,sans-serif;line-height:1.65}a{color:#235e48;text-underline-offset:3px}a:focus-visible{outline:2px solid #247a58;outline-offset:3px}.shell{max-width:920px;margin:auto;padding:32px clamp(18px,5vw,54px) 48px}.top{display:flex;justify-content:space-between;align-items:center;gap:15px;flex-wrap:wrap;border-bottom:1px solid #dce5dc;padding-bottom:20px}.brand{font-size:23px;font-weight:800;letter-spacing:-.06em;text-decoration:none}.back{font-size:14px}.eyebrow{font-size:12px;font-weight:700;letter-spacing:.07em;color:#3b6253;text-transform:uppercase;margin-top:28px}.notice{border:1px solid #c7d9ca;background:#edf3eb;border-radius:12px;padding:13px 16px;font-size:14px;margin:20px 0}.nav{display:flex;flex-wrap:wrap;gap:8px;margin:20px 0}.nav a{font-size:13px;padding:6px 10px;border:1px solid #d3ded5;border-radius:8px;text-decoration:none}.nav a[aria-current=page]{background:#183c30;color:#fff;border-color:#183c30}h1{font-size:clamp(28px,5vw,44px);line-height:1.13;letter-spacing:-.045em;margin:12px 0}h2{font-size:19px;line-height:1.3;margin:0 0 9px}p{margin:0 0 12px;overflow-wrap:anywhere}section{border-top:1px solid #dfe6de;padding:23px 0 8px}article{max-width:730px}.intro{font-size:18px;color:#51655c}.pending{margin-top:24px;background:#edf3eb;border:1px solid #cddacd;border-radius:12px;padding:20px}.pending ul{margin:8px 0 0;padding-left:22px}.pending li{margin:6px 0}footer{margin-top:30px;font-size:13px;color:#52675f}@media(max-width:480px){.shell{padding-top:20px}.nav a{font-size:12px}section{padding-top:18px}}'
            .'</style></head><body><main class="shell"><header class="top"><a class="brand" href="/admin/?view=preview">CELIKOM</a><a class="back" href="/admin/?view=preview#closing">← К предпросмотру сайта</a></header>'
            .'<p class="eyebrow">Информация о CELIKOM</p><h1>'.$title.'</h1><p class="intro">'.$intro.'</p>'
            .'<div class="notice" role="note">Закрытый черновик для согласования. Не вступил в силу и не предназначен для публичного использования.</div>'
            .'<nav class="nav" aria-label="Документы">'.$links.'</nav><article>'.$body.'</article>'
            .'<aside class="pending" aria-label="Редакционные задачи"><h2>Перед публикацией необходимо подтвердить</h2><ul>'.$pending.'</ul></aside>'
            .'<footer>CELIKOM · Предпросмотр · 17.12.2026</footer></main></body></html>';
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
        "1. Оператор и область действия",
        "Политика относится к сайту CELIKOM, аккаунту, поддерживаемым приложениям и обращениям в поддержку. Данные оператора и официальный контакт должны быть указаны до запуска сервиса."
      ],
      [
        "2. Какие данные обрабатываются",
        "При регистрации используются адрес электронной почты, подтверждение адреса и сведения об аккаунте. Для работы доступа — статус пробного периода, подписки, бонусов, приглашений и промокодов. При использовании каталога могут обрабатываться запросы о композициях и сведения о предложенных или загруженных записях. При обращении в поддержку — содержание обращения и добровольно переданная диагностика. Технические сведения о запросах и сессиях могут использоваться для работы и защиты сервиса."
      ],
      [
        "3. Цели обработки",
        "Создание и защита аккаунта, предоставление функций CELIKOM, проверка доступа, модерация материалов, ответы на обращения, учёт бонусов и подтверждённых платежей после запуска оплаты. Правовые основания и обязательность предоставления данных необходимо уточнить по фактическим процессам и применимому законодательству."
      ],
      [
        "4. Платежи и третьи стороны",
        "При подключении оплаты сведения о статусе и идентификаторе платежа будут использоваться для предоставления доступа и сверки. Конкретные поставщики услуг, инфраструктура, страны обработки и меры защиты международных передач подлежат проверке перед публикацией. Не передавай пароль или коды входа службе поддержки."
      ],
      [
        "5. Cookies и аналитика",
        "Служебные механизмы сессий необходимы для входа в аккаунт и защиты сайта. Сторонняя аналитика в рамках этого этапа не подключается. До её подключения необходимо отдельно определить цели, используемые данные и требования к согласию."
      ],
      [
        "6. Хранение и безопасность",
        "Данные должны храниться не дольше, чем это необходимо для заявленных целей и исполнения правовых обязанностей. Конкретные сроки по категориям и порядок удаления будут указаны после проверки. CELIKOM применяет меры ограничения доступа; абсолютная безопасность не гарантируется."
      ],
      [
        "7. Права пользователя",
        "В зависимости от применимого законодательства пользователь может запрашивать доступ к данным, исправление, удаление, ограничение обработки, переносимость, возражать против обработки или отзывать согласие, когда обработка основана на нём. Также может быть доступно обращение в компетентный надзорный орган. Официальный канал запросов и правила их рассмотрения должны быть подтверждены."
      ],
      [
        "8. Изменения политики",
        "Дата вступления в силу и порядок уведомления о существенных изменениях будут указаны в утверждённой редакции."
      ]
    ],
    "pending": [
      "Оператор, юридический адрес и контакт по вопросам данных.",
      "Инвентаризация фактических полей, правовых оснований, получателей, стран обработки, cookies и сроков хранения.",
      "Подтверждённая процедура удаления/выгрузки аккаунта и применимые права."
    ]
  },
  "terms": {
    "title": "Пользовательское соглашение",
    "intro": "Условия использования CELIKOM и участия в сообществе.",
    "sections": [
      [
        "1. О сервисе",
        "CELIKOM — независимый сервис для воспроизведения знакомых версий песен при наличии подходящей проверенной записи. CELIKOM не является Яндекс Музыкой, не заменяет её аккаунт или подписку и не гарантирует наличие любой композиции. Сторонние сервисы регулируются собственными условиями."
      ],
      [
        "2. Аккаунт",
        "Для использования функций CELIKOM нужен аккаунт. Пользователь отвечает за сохранность данных входа и не должен передавать их третьим лицам. Пробный доступ по согласованной модели длится 72 часа с первой активации аккаунта; переустановка не начинает новый пробный период."
      ],
      [
        "3. Доступ и совместимость",
        "Работа сервиса зависит от совместимости поддерживаемого приложения, версии музыкального плеера, соединения и наличия подходящих материалов. Поддерживаемые платформы и доступные версии указываются на странице установки. Платный доступ предусмотрен на подтверждённый период после запуска оплаты."
      ],
      [
        "4. Пользовательские материалы",
        "Предлагать записи можно только при наличии необходимых прав. Загруженные материалы проверяются до появления в каталоге; предложение или загрузка не гарантируют одобрение. Перед запуском необходимо утвердить объём предоставляемых прав на использование материалов, процедуру рассмотрения претензий правообладателей и удаления записей."
      ],
      [
        "5. Бонусы и приглашения",
        "Бонусы за одобренные уникальные записи и приглашения предоставляются по правилам программы. До запуска оплаты не обещается фактическое применение скидок к платежам. Самоприглашения, обман при начислении бонусов и нарушение прав третьих лиц недопустимы."
      ],
      [
        "6. Поддержка и доступность",
        "При проблеме с работой сервиса можно обратиться через раздел поддержки CELIKOM. При необходимости приложи описание проблемы и подготовленную приложением диагностику. Не передавай пароли, коды входа или другие секреты. Обязательные права потребителя не ограничиваются этим соглашением."
      ],
      [
        "7. Срок и изменения условий",
        "Порядок уведомления об изменениях, прекращения доступа, обжалования и урегулирования споров будет уточнён в окончательной редакции с учётом применимого права."
      ]
    ],
    "pending": [
      "Сведения о продавце и юрисдикция, возрастные и территориальные условия.",
      "Лицензионные права на каталог и демонстрации, условия предоставления прав на загружаемые материалы.",
      "Правила модерации, претензий, прекращения договора и споров."
    ]
  },
  "payment": {
    "title": "Условия оплаты и возврата",
    "intro": "Стоимость подписки, порядок оплаты, продления и обращения при ошибках.",
    "sections": [
      [
        "1. Стоимость подписки",
        "Плановая базовая стоимость — $2,99 за месяц. Пробный период — 72 часа с первой активации. До подтверждения заказа будут показаны итоговая сумма, валюта или количество Stars, период доступа и условия продления. Оплата пока не открыта."
      ],
      [
        "2. Способы оплаты",
        "Предусмотрена оплата через официальный Telegram-бот в Stars. TON и USDT рассматриваются как дополнительный способ через сайт. Не отправляй средства по неофициальным ссылкам или реквизитам. Точные способы, суммы и условия будут опубликованы после проверки интеграции."
      ],
      [
        "3. Активация доступа",
        "Доступ должен предоставляться после подтверждения платежа сервером CELIKOM. Если платёж прошёл, а доступ не появился, не оплачивай повторно: проверь привязанный аккаунт и обратись в поддержку с идентификатором операции."
      ],
      [
        "4. Продление и отмена",
        "Если для конкретного способа оплаты предусмотрено автопродление, пользователь должен видеть это до подтверждения заказа. Отмена будущих списаний по предусмотренной модели сохраняет уже оплаченный срок, если иное не следует из возврата или обязательного права. Реальный механизм отмены будет опубликован после проверки."
      ],
      [
        "5. Скидки",
        "За одобренную уникальную версию предусмотрено 2% скидки, до 20% использования в месяц, с переносом остатка. Реферальная программа предусматривает 50% на 12 месяцев за трёх новых оплативших друзей. Фактическое начисление реферальных скидок и списание бонусов при платеже ещё не запущены. Совместимость скидок подлежит уточнению."
      ],
      [
        "6. Возвраты и ошибки",
        "При двойном списании, ошибке платежа или проблеме с доступом обращайся в поддержку и укажи идентификатор операции. При применимости законодательства о защите потребителей сохраняются предусмотренные им права на отказ от договора, устранение недостатков, снижение цены и возврат средств. Условия и сроки рассмотрения возвратов должны быть утверждены до приёма платежей."
      ],
      [
        "7. Поддержка платежей",
        "Для Telegram Stars до запуска необходимо обеспечить поддержку платёжных обращений через /paysupport и проверенный процесс возврата Stars. Не отправляй пароль, коды входа или данные банковской карты."
      ]
    ],
    "pending": [
      "Фактические суммы Stars, налоги, валюты и условия провайдеров.",
      "Подтверждённые механизмы продления, отмены, /paysupport и возврата.",
      "Применимые потребительские права, сроки, способ обращения, окончательная редакция правил скидок."
    ]
  },
  "contacts": {
    "title": "Контакты и поддержка",
    "intro": "Куда обратиться, если нужна помощь с CELIKOM.",
    "sections": [
      [
        "Поддержка в CELIKOM",
        "Открой раздел «Связь с поддержкой» в приложении или расширении. Опиши, что произошло, и при необходимости приложи диагностику, которую предлагает CELIKOM."
      ],
      [
        "Вопросы об оплате",
        "После подключения оплаты официальный канал обращения будет указан здесь. Если доступ не появился после подтверждённого платежа, сохрани идентификатор операции и не оплачивай повторно."
      ],
      [
        "Официальные каналы",
        "Контактная почта проекта и ссылки на официальные Instagram и Telegram появятся здесь после подтверждения. Не используй аккаунты, которые только похожи на CELIKOM."
      ],
      [
        "Безопасность",
        "Мы не просим передавать пароль, коды входа, секреты восстановления кошелька или данные банковской карты в обращениях."
      ]
    ],
    "pending": [
      "Точный адрес проектной Proton-почты.",
      "Подтверждённые ссылки Instagram и Telegram; отдельно официальный платёжный бот при необходимости.",
      "Контакт для правообладателей и запросов о персональных данных."
    ]
  }
}
LEGAL_CONFIG
python3 - "$old" "$tmp/admin" <<'LEGAL_PATCH'
from pathlib import Path
import sys
a=Path(sys.argv[1]).read_text()
needle="$error = null;\n$notice = null;"
block="// Legal/contact documents are editorial drafts, available ONLY within authenticated staging.\nif (($_GET['view'] ?? '') === 'legal') {\n    if ($_SERVER['REQUEST_METHOD'] !== 'GET' || $admin === null || (!$dev && (!$stagingApproved || $productionApproved))) {\n        http_response_code(404);\n        echo 'Страница не найдена.';\n        exit;\n    }\n    $id=$_GET['doc']??null;\n    if (!\\Celikom\\Website\\CommercialLegalPreview::allowed($id)) {\n        http_response_code(404);\n        echo 'Страница не найдена.';\n        exit;\n    }\n    try {\n        echo \\Celikom\\Website\\CommercialLegalPreview::page($id);\n    } catch (\\Throwable $e) {\n        error_log('CELIKOM CMS: legal preview unavailable');\n        http_response_code(503);\n        echo 'Документ временно недоступен.';\n    }\n    exit;\n}\n"
prev="        echo $dev ? $preview : \\Celikom\\Website\\CmsV10OwnerMotion::apply($preview);"
next="        $preview=$dev ? $preview : \\Celikom\\Website\\CmsV10OwnerMotion::apply($preview);\n        if($dev || ($stagingApproved && !$productionApproved)){\n            $preview=\\Celikom\\Website\\CommercialLegalPreview::footer($preview);\n        }\n        echo $preview;"
assert a.count(needle)==1 and a.count(prev)==1
Path(sys.argv[2]).write_text(a.replace(needle,block+needle).replace(prev,next))
LEGAL_PATCH
check_blob "$tmp/admin" b21b12303c36984bfe45b49ceaa87894282e1a6d candidate-admin
check_blob "$tmp/class" 5062d490261ec7fba0126fed754862cc95a56273 candidate-class
check_blob "$tmp/config" cc8a7c9e929e42f548ef4583db601245e9b0f7b1 candidate-config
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
  foreach(['privacy','terms','payment','contacts'] as $id){
   $page=\Celikom\Website\CommercialLegalPreview::page($id);
   if(!str_contains($page,'Закрытый черновик')||!str_contains($home,'href="/admin/?view=legal&amp;doc='.$id.'"'))throw new RuntimeException();
  }
 }
 if(!str_contains($home,'/downloads/windows/CELIKOM-Windows-stable.exe')||!str_contains($home,'faq-question-37')||!str_contains($home,'owner-sound-player.js?v=511'))throw new RuntimeException();
 echo json_encode(['draft_version'=>$draft['version'],'published_id'=>$p,'draft_digest'=>hash('sha256',json_encode($draft,JSON_THROW_ON_ERROR))],JSON_THROW_ON_ERROR)."\n";
}catch(Throwable $e){fwrite(STDERR,"WEBSITE_LIVE_RENDER_OR_GATE_REFUSED\n");exit(1);}
LEGAL_VERIFY
cat > "$tmp/http.py" <<'LEGAL_HTTP'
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
before="$(run_php before)"
homebefore="$(python3 "$tmp/http.py" before)"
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
check_blob "$old" b21b12303c36984bfe45b49ceaa87894282e1a6d installed-admin
check_blob "$class" 5062d490261ec7fba0126fed754862cc95a56273 installed-class
check_blob "$config" cc8a7c9e929e42f548ef4583db601245e9b0f7b1 installed-config
after="$(run_php after)"
homeafter="$(python3 "$tmp/http.py" after)"
[[ "$before" == "$after" ]] || { echo WEBSITE_CMS_STATE_CHANGED_REFUSED; exit 1; }
[[ "$homebefore" == "$homeafter" ]] || { echo WEBSITE_PUBLISHED_HOME_CHANGED_REFUSED; exit 1; }
finished=1
printf 'WEBSITE_CMS_STATE_UNCHANGED %s\n' "$after"
echo WEBSITE_LEGAL_PREVIEW_LIVE_RENDER_AUTH_AND_ROLLBACK_BACKUP_PASS
