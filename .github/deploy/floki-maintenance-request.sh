#!/bin/bash
set -Eeuo pipefail
umask 077
[[ "$(id -u)" == 0 ]]
# Protected preview, CI-verified c101a1dd05df2f151d9b0f41d8c9af49408a630b. No publication or public release.
app=''
for path in /srv/celikom-site/celikom-private/app /srv/celikom-site/private/app; do
 if [[ -f "$path/bootstrap.php" && ! -L "$path" ]]; then
   [[ -z "$app" ]] || { echo WEBSITE_MULTIPLE_APP_ROOTS_REFUSED; exit 1; }; app="$path"
 fi
done
[[ -n "$app" ]] || { echo WEBSITE_APP_ROOT_UNAVAILABLE; exit 1; }
public=''
for path in /srv/celikom-site/public_html /srv/celikom-site/public; do
 if [[ -f "$path/index.php" && -f "$path/admin/index.php" && ! -L "$path" ]]; then
   [[ -z "$public" ]] || { echo WEBSITE_MULTIPLE_PUBLIC_ROOTS_REFUSED; exit 1; }; public="$path"
 fi
done
[[ -n "$public" ]] || { echo WEBSITE_PUBLIC_ROOT_UNAVAILABLE; exit 1; }
cfg="$(dirname "$app")/staging-config.php"
[[ -f "$cfg" && ! -L "$cfg" ]] || { echo WEBSITE_PRIVATE_CONFIG_UNAVAILABLE; exit 1; }
uid="$(stat -c %u "$cfg")"; gid="$(stat -c %g "$cfg")"
[[ "$uid" -gt 0 ]] || { echo WEBSITE_NONROOT_CMS_ACTOR_REQUIRED; exit 1; }
actor="$(getent passwd "$uid" | cut -d: -f1)"
[[ -n "$actor" ]]
check_blob(){
 local path="$1" expected="$2" label="$3"
 [[ -f "$path" && ! -L "$path" ]] || { echo "WEBSITE_LIVE_FILE_MISSING $label"; exit 1; }
 [[ "$(git hash-object --no-filters "$path")" == "$expected" ]] || { echo "WEBSITE_SOURCE_DIFFERS $label"; exit 1; }
}
check_blob "$app/Templates/site-v10.html" ece0795ff0a007fd41f361af1838837b7efd2d71 template
check_blob "$app/Config/content-fields-v10.json" 101142c3072df609347b6403c00d1b502391f972 manifest
check_blob "$(dirname "$app")/database/seeds/faq-v10.json" 452120017b5e0eb133b4b8dfa54896b6ef4bfa0d seed
check_blob "$app/src/CmsBackup.php" 128b3ee681baa8210d3a02946fac77d623ca7ef9 CmsBackup.php
check_blob "$app/src/CmsConfig.php" 10ab12ca1d36801ecb4c43c4c62ea1eb68fc05e3 CmsConfig.php
check_blob "$app/src/CmsConsistentBackup.php" 7841bf0b40bd503f4bdf59479f0fac3c17376246 CmsConsistentBackup.php
check_blob "$app/src/CmsDraftStore.php" 313cad9586a023f6ea1cafef9f5691361e483402 CmsDraftStore.php
check_blob "$app/src/CmsEditor.php" f9f6dda251c40d66b63f1c48705f778d621a0859 CmsEditor.php
check_blob "$app/src/CmsFullDbBackup.php" 84ce0fe65ebae1dd9ca4d0706f37354f149806b2 CmsFullDbBackup.php
check_blob "$app/src/CmsRecoveryPair.php" 3d6fcf118d38e9875caa6fa914acacd006b0f446 CmsRecoveryPair.php
check_blob "$app/src/CmsRevisions.php" 246f4fadd8ff4961100b5664d9d9b24e558c39a5 CmsRevisions.php
check_blob "$app/src/CmsStagingGate.php" f9386d7663deb0b3514e5e68f2e59ab34347ab7c CmsStagingGate.php
check_blob "$app/src/CmsV10OwnerMotion.php" aca43af728356e1ae6a21e5a5f62b04376821639 CmsV10OwnerMotion.php
check_blob "$app/src/CmsWriteQuiescence.php" 2823df49faae5fcb0d352f3df19836caa8afcd26 CmsWriteQuiescence.php
check_blob "$app/src/Database.php" afe1c7f7c38252ce8938f5392024e62b935326de Database.php
tmp="$(mktemp -d /tmp/celikom-website-preview.XXXXXXXX)"
trap 'rm -rf -- "$tmp"' EXIT
mkdir -p "$tmp/website/tools" "$tmp/website/app/src" "$tmp/website/app/Config" "$tmp/website/app/Templates" "$tmp/website/database/seeds"
cp "$app/Templates/site-v10.html" "$tmp/website/app/Templates/"
cp "$app/Config/content-fields-v10.json" "$tmp/website/app/Config/"
cp "$(dirname "$app")/database/seeds/faq-v10.json" "$tmp/website/database/seeds/"
cat > "$tmp/website/tools/stage-commercial-draft.php" <<'WEBSITE_REVIEWED_0'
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
WEBSITE_REVIEWED_0
check_blob "$tmp/website/tools/stage-commercial-draft.php" 93c6c6c18c97fb981cddd45e7900097d3f281252 candidate-0
cat > "$tmp/website/app/src/CommercialDraftMerge.php" <<'WEBSITE_REVIEWED_1'
<?php
declare(strict_types=1);
namespace Celikom\Website;

/** Offline candidate merge only; never imports, writes or publishes CMS data. */
final class CommercialDraftMerge
{
    public static function merge(string $template,string $manifest,string $seed,array $current,array $candidate):array
    {
        CmsEditor::validate($template,$manifest,$seed,$current);
        CmsEditor::validate($template,$manifest,$seed,$candidate);
        $fields=CmsEditor::fields($manifest);
        $rows=[];
        foreach(json_decode($seed,true,512,JSON_THROW_ON_ERROR)['items'] as $row){
            $rows[$row['id']]=[
                'question'=>$row['question'],'answer'=>substr($row['answer_html'],3,-4),
                'category'=>$row['category'],'sort_order'=>$row['sort_order'],'is_visible'=>$row['is_visible']
            ];
        }
        $out=$current;
        foreach($candidate['content'] as $key=>$value){
            if(array_key_exists($key,$out['content']) && $out['content'][$key]!==$value &&
                trim($out['content'][$key])!==trim($fields[$key]['default'])){
                throw new \RuntimeException('Owner content conflict: '.$key);
            }
            $out['content'][$key]=$value;
        }
        foreach($candidate['faq']['updates']??[] as $id=>$changes){
            foreach($changes as $field=>$value){
                $existing=$out['faq']['updates'][$id][$field]??$rows[$id][$field];
                if($existing!==$value && $existing!==$rows[$id][$field]){
                    throw new \RuntimeException('Owner FAQ conflict: '.$id.'/'.$field);
                }
                $out['faq']['updates'][$id][$field]=$value;
            }
        }
        $new=[];
        foreach($out['faq']['new_items']??[] as $row)$new[$row['id']]=$row;
        foreach($candidate['faq']['new_items']??[] as $row){
            $id=$row['id'];
            if(isset($new[$id])){
                $a=$new[$id];$b=$row;ksort($a);ksort($b);
                if($a!==$b)throw new \RuntimeException('Owner FAQ ID conflict: '.$id);
            }else{
                $new[$id]=$row;
            }
        }
        if($new!==[])$out['faq']['new_items']=array_values($new);
        CmsEditor::validate($template,$manifest,$seed,$out);
        return $out;
    }
}
WEBSITE_REVIEWED_1
check_blob "$tmp/website/app/src/CommercialDraftMerge.php" 269da7faceeae2325457a73fde5cb2f26a48f380 candidate-1
cat > "$tmp/website/app/src/CommercialDraftStage.php" <<'WEBSITE_REVIEWED_2'
<?php
declare(strict_types=1);
namespace Celikom\Website;

use PDO;
use RuntimeException;

/** Stage only: never updates the published revision, media or release markers. */
final class CommercialDraftStage
{
    private static function assertStaging(string $app):void
    {
        if(!CmsStagingGate::approved($app) ||
           file_exists($app.'/release-approved.php') || is_link($app.'/release-approved.php')){
            throw new RuntimeException('Only a protected staging CMS is allowed');
        }
    }

    private static function canonical(array $value):array
    {
        if(!array_is_list($value))ksort($value,SORT_STRING);
        foreach($value as &$item)if(is_array($item))$item=self::canonical($item);
        unset($item);
        return $value;
    }

    private static function digest(array $value):string
    {
        return hash('sha256',json_encode(self::canonical($value),JSON_THROW_ON_ERROR|JSON_UNESCAPED_UNICODE|JSON_UNESCAPED_SLASHES));
    }

    /** Caller holds the same exclusive CMS gate as backup. No SQL writes. */
    public static function plan(PDO $pdo,CmsWriteQuiescence $gate,string $app,
        string $template,string $manifest,string $seed,array $candidate,bool $preserveUnpublished=false):array
    {
        $gate->assertExclusive();
        self::assertStaging($app);
        if($pdo->inTransaction())throw new RuntimeException('Unexpected open DB transaction');
        $draft=CmsDraftStore::get($pdo);
        $row=$pdo->query('SELECT s.published_revision_id,r.snapshot_json FROM site_state s LEFT JOIN content_revisions r ON r.id=s.published_revision_id WHERE s.id=1')->fetch(PDO::FETCH_ASSOC);
        if(!$row || (int)$row['published_revision_id']<1 || !is_string($row['snapshot_json']) || $draft['version']<1)
            throw new RuntimeException('Existing reviewed publication and draft required');
        $snapshot=json_decode($row['snapshot_json'],true,512,JSON_THROW_ON_ERROR);
        // Existing revision compatibility is enforced by the canonical reader.
        $publishedPage=CmsRevisions::publishedPage($pdo,$template,$manifest,$seed);
        if(CmsRevisions::publishedId($pdo)!==(int)$row['published_revision_id'])
            throw new RuntimeException('Published revision changed during preflight');
        $published=['content'=>$snapshot['content'],'faq'=>$snapshot['faq']];
        if(CmsEditor::validate($template,$manifest,$seed,$published)!==$publishedPage)
            throw new RuntimeException('Published snapshot changed during preflight');
        $current=['content'=>$draft['content'],'faq'=>$draft['faq']];
        $hasUnpublished=self::digest($published)!==self::digest($current);
        if($hasUnpublished&&!$preserveUnpublished)
            throw new RuntimeException('Owner has unpublished draft edits; reconcile separately');
        $merged=CommercialDraftMerge::merge($template,$manifest,$seed,$current,$candidate);
        $nextHtml=CmsV10OwnerMotion::apply(CmsEditor::validate($template,$manifest,$seed,$merged));
        if(!str_contains($nextHtml,'/downloads/windows/CELIKOM-Windows-stable.exe'))
            throw new RuntimeException('Existing stable installation link missing');
        $report=[
            'draft_version'=>$draft['version'],
            'published_id'=>(int)$row['published_revision_id'],
            'changed'=>self::digest($merged)!==self::digest($current),
            'unpublished_owner_edits'=>$hasUnpublished,
            'draft_only'=>true,
            'plan_sha256'=>self::digest([
                'version'=>$draft['version'],'published_id'=>(int)$row['published_revision_id'],
                'published'=>$published,'current'=>$current,'merged'=>$merged,'candidate'=>$candidate,
                'preserve_unpublished'=>$preserveUnpublished,
                'template_sha'=>hash('sha256',$template),'manifest_sha'=>hash('sha256',$manifest),
                'seed_sha'=>hash('sha256',$seed)
            ])
        ];
        return ['report'=>$report,'merged'=>$merged];
    }

    /** Explicit preflight digest + active CMS actor + optimistic save. NEVER publishes. */
    public static function save(PDO $pdo,CmsWriteQuiescence $gate,string $app,
        string $template,string $manifest,string $seed,array $candidate,string $expected,int $actor,
        string $backupDirectory,string $mediaDirectory,string $publicDirectory,string $backupKey,bool $preserveUnpublished=false):array
    {
        $plan=self::plan($pdo,$gate,$app,$template,$manifest,$seed,$candidate,$preserveUnpublished);
        if(!preg_match('/^[a-f0-9]{64}$/D',$expected)||!hash_equals($plan['report']['plan_sha256'],$expected))
            throw new RuntimeException('Stale or invalid preflight digest');
        $q=$pdo->prepare('SELECT id FROM admin_users WHERE id=? AND is_active=1');
        $q->execute([$actor]);
        if($actor<1 || (int)$q->fetchColumn()!==$actor)throw new RuntimeException('Active CMS actor required');
        if(!$plan['report']['changed'])return ['saved'=>false,'draft_version'=>$plan['report']['draft_version'],'published_id'=>$plan['report']['published_id']];
        // Capture and reverify complete site DB + private CMS media under the
        // same exclusive gate, before any draft write. A failed backup is a stop.
        $backup=CmsConsistentBackup::capture($pdo,$backupDirectory,$mediaDirectory,$publicDirectory,$backupKey,$gate);
        if(($backup['report']['consistent']??false)!==true ||
            ($backup['report']['published_id']??null)!==$plan['report']['published_id'])
            throw new RuntimeException('Backup does not match planned publication');
        $fresh=self::plan($pdo,$gate,$app,$template,$manifest,$seed,$candidate,$preserveUnpublished);
        if(!hash_equals($expected,$fresh['report']['plan_sha256']))
            throw new RuntimeException('CMS changed after backup; no write');
        if(CmsRevisions::publishedId($pdo)!==$plan['report']['published_id'])
            throw new RuntimeException('Publication changed before draft save');
        $version=CmsDraftStore::save($pdo,$actor,$plan['report']['draft_version'],$plan['merged']);
        if($version===null)throw new RuntimeException('Concurrent draft save refused');
        return ['saved'=>true,'draft_version'=>$version,'published_id'=>$plan['report']['published_id'],'backup_manifest'=>basename($backup['manifest'])];
    }
}
WEBSITE_REVIEWED_2
check_blob "$tmp/website/app/src/CommercialDraftStage.php" ad222fe6b5a280cf2701794a5fc2da6013c64e06 candidate-2
cat > "$tmp/website/app/Config/commercial-prelaunch-draft.json" <<'WEBSITE_REVIEWED_3'
{
  "content": {
    "rewards.text.01": "Стоимость и бонусы",
    "rewards.text.02": "Подписка — $2,99 в месяц после запуска оплаты.",
    "seo.title": "CELIKOM — то самое звучание любимых песен",
    "seo.description": "CELIKOM помогает вернуть знакомое звучание песен в Яндекс Музыке. Узнай, как устроен пробный доступ, плановая подписка и бонусы за одобренные записи."
  },
  "faq": {
    "updates": {
      "faq-question-01": {
        "answer": "CELIKOM помогает услышать знакомую версию песни прямо в привычном плеере Яндекс Музыки. Если подходящая запись есть в проверенном каталоге, CELIKOM может заменить звук выбранной композиции."
      },
      "faq-question-02": {
        "answer": "На закрытом этапе доступ к установке получают участники тестирования. Проверенные ссылки для Windows, Android и Chrome будут опубликованы в разделе «Установка» по мере готовности соответствующих релизов."
      },
      "faq-question-03": {
        "answer": "Установи CELIKOM для своей платформы, войди в аккаунт и запусти работу через «Старт». Открой Яндекс Музыку: если нужная версия есть в каталоге, CELIKOM сможет включить знакомое звучание."
      },
      "faq-question-04": {
        "answer": "Да, 3 дня (72 часа). Отсчёт начинается с первой активации через «Старт», а не после установки. Повторная установка не запускает новый пробный период."
      },
      "faq-question-05": {
        "answer": "CELIKOM создаётся для Яндекс Музыки на Windows, Android и в браузере Chrome. Публичная доступность каждой версии будет указана в разделе «Установка»."
      },
      "faq-question-08": {
        "answer": "Плановая стоимость — $2,99 в месяц. Первые 3 дня — пробный доступ. Реальная оплата пока не подключена; до запуска платного доступа оплатить подписку здесь нельзя."
      },
      "faq-question-09": {
        "answer": "Загрузи новую уникальную версию песни, на использование которой у тебя есть необходимые права. После одобрения администратором предусмотрено начисление 2% скидки. Применение накопленных процентов станет доступно после подключения оплаты."
      },
      "faq-question-10": {
        "answer": "По согласованным правилам — не более 20% за календарный месяц. Например, 5 одобренных песен дают 10%, а 10 песен — 20%. При базовой цене $2,99 это ориентировочно $2,69 и $2,39 соответственно. Фактическая сумма зависит от правил округления платёжного сервиса."
      },
      "faq-question-13": {
        "answer": "По согласованным правилам накопленные проценты сохраняются до запуска оплаты. Применение бонусов при реальном платеже ещё предстоит подключить и проверить."
      },
      "faq-question-17": {
        "answer": "Да. По согласованным правилам за 12 уникальных одобренных песен начисляется 24%: до 20% применяется в одном месяце, оставшиеся 4% переносятся. Право на загрузку и одобрение каждой записи проверяется отдельно."
      },
      "faq-question-26": {
        "answer": "Да. С аккаунтом CELIKOM связаны пробный доступ, срок действия подписки и бонусы. Подарочный промокод можно активировать в аккаунте, если он получен и действителен."
      },
      "faq-question-27": {
        "answer": "Проверь, что CELIKOM запущен, доступ к сервису активен, а для песни существует подходящая версия. Если проблема повторяется, воспользуйся разделом поддержки в CELIKOM."
      }
    },
    "new_items": [
      {
        "id": "faq-question-29",
        "category": "rewards",
        "sort_order": 181,
        "is_visible": true,
        "question": "Можно ли получить скидку за приглашение друга?",
        "answer": "Планируемая программа: пригласи трёх новых друзей, которые оплатят подписку CELIKOM, и получи скидку 50% на 12 месяцев. Регистрации по коду уже предусмотрены, но квалификация оплаченных приглашений и начисление скидки ещё не запущены. Совместимость с другими скидками будет уточнена перед запуском."
      },
      {
        "id": "faq-question-30",
        "category": "rewards",
        "sort_order": 182,
        "is_visible": true,
        "question": "Как оплатить подписку CELIKOM?",
        "answer": "Основной планируемый способ — Telegram Stars через CELIKOM Payments. После открытия оплаты нужно будет перейти в официальный бот, связать его со своим аккаунтом CELIKOM, проверить сумму и подтвердить платёж. Доступ появится после подтверждения оплаты сервером. Оплата пока закрыта; официальный адрес бота и сумма в Stars появятся здесь после проверки интеграции."
      },
      {
        "id": "faq-question-31",
        "category": "start",
        "sort_order": 75,
        "is_visible": true,
        "question": "Нужно ли создавать отдельный аккаунт для каждого устройства?",
        "answer": "Используй один аккаунт CELIKOM на поддерживаемых устройствах. Доступность платной подписки на каждой платформе будет подтверждена перед коммерческим запуском."
      },
      {
        "id": "faq-question-32",
        "category": "start",
        "sort_order": 21,
        "is_visible": true,
        "question": "Как установить CELIKOM на Windows?",
        "answer": "На закрытом этапе скачай текущий установщик из раздела «Установка». Запусти его, следуй указаниям мастера, открой CELIKOM и войди в аккаунт. Подключи Яндекс Музыку и нажми «Старт». Обновления доступны внутри CELIKOM. Не скачивай установщик из сторонних источников."
      },
      {
        "id": "faq-question-33",
        "category": "start",
        "sort_order": 22,
        "is_visible": true,
        "question": "Как установить CELIKOM на Android?",
        "answer": "Версия для Android проходит тестирование. После принятия релиза в разделе «Установка» появятся официальный APK и инструкция. Не устанавливай случайные APK из сторонних источников."
      },
      {
        "id": "faq-question-34",
        "category": "start",
        "sort_order": 23,
        "is_visible": true,
        "question": "Как установить CELIKOM в Chrome?",
        "answer": "После публикации расширения открой его официальную страницу в Chrome Web Store, нажми «Установить» и подтверди установку. Затем открой расширение, войди в аккаунт CELIKOM, перейди в Яндекс Музыку и нажми «Старт». Пока публикация не выполнена, публичной ссылки нет."
      },
      {
        "id": "faq-question-35",
        "category": "rewards",
        "sort_order": 183,
        "is_visible": true,
        "question": "Как продлить или отменить подписку?",
        "answer": "Оплата ещё не открыта. До её запуска мы опубликуем точную инструкцию по продлению и отмене. По предусмотренной логике отмена будущего продления не прекращает уже оплаченный срок, а новое продление засчитывается только после подтверждения платежа."
      },
      {
        "id": "faq-question-36",
        "category": "rewards",
        "sort_order": 184,
        "is_visible": true,
        "question": "Что делать, если оплата прошла, а доступ не появился?",
        "answer": "Не оплачивай повторно. Проверь, что используешь тот же аккаунт CELIKOM, который был связан с оплатой. Если доступ не появился, обратись в поддержку и укажи идентификатор платежа. Не отправляй пароль, коды входа или платёжные данные. Этот порядок будет действовать после проверки реальной интеграции."
      },
      {
        "id": "faq-question-37",
        "category": "rewards",
        "sort_order": 185,
        "is_visible": true,
        "question": "Можно ли оплатить подписку криптовалютой?",
        "answer": "Оплата TON и USDT через сайт рассматривается как дополнительный способ. Пока она не подключена. Не отправляй средства на адреса, полученные из сторонних сообщений; доступные валюты, сети и итоговую сумму мы укажем только после запуска проверенного способа."
      }
    ]
  }
}
WEBSITE_REVIEWED_3
check_blob "$tmp/website/app/Config/commercial-prelaunch-draft.json" eda4f1ab96a5111388984d4b1098d67bdea8e97b candidate-3
cat > "$tmp/actor.php" <<'WEBSITE_ACTOR'
<?php
declare(strict_types=1);
try {
 require $argv[1].'/bootstrap.php';
 $pdo=\Celikom\Website\Database::connect(\Celikom\Website\CmsConfig::databaseSettings());
 $pdo->exec('SET SESSION TRANSACTION READ ONLY');
 $ids=$pdo->query('SELECT id FROM admin_users WHERE is_active=1 ORDER BY id')->fetchAll(PDO::FETCH_COLUMN);
 if(count($ids)!==1 || (int)$ids[0]<1)throw new RuntimeException();
 echo (int)$ids[0];
} catch(Throwable $e){fwrite(STDERR,"WEBSITE_SINGLE_ACTIVE_CMS_ACTOR_REQUIRED\n");exit(1);}
WEBSITE_ACTOR
cat > "$tmp/save.sh" <<'WEBSITE_SAVE'
#!/bin/bash
set -Eeuo pipefail
IFS= read -r CELIKOM_SITE_FULL_BACKUP_KEY
export CELIKOM_SITE_FULL_BACKUP_KEY
exec php -d display_errors=0 -d log_errors=0 "$@"
WEBSITE_SAVE
find "$tmp" -type d -exec chmod 0700 {} +
find "$tmp" -type f -exec chmod 0600 {} +
chown -R -- "$uid:$gid" "$tmp"
cli="$tmp/website/tools/stage-commercial-draft.php"
run_php(){ runuser -u "$actor" -- env -i PATH=/usr/bin:/bin php -d display_errors=0 -d log_errors=0 "$@"; }
php -l "$cli" >/dev/null
for route in / /admin/; do
 [[ "$(curl -sS --max-time 20 -o /dev/null -w '%{http_code}' "https://celikom.com$route")" == 401 ]] || { echo WEBSITE_AUTH_GUARD_REFUSED; exit 1; }
done
plan="$(run_php "$cli" --plan-preserve "$app" "$public")"
printf 'WEBSITE_LIVE_PLAN %s\n' "$plan"
digest="$(printf '%s' "$plan" | python3 -c 'import json,sys; p=json.load(sys.stdin); assert p["draft_only"] is True; print(p["plan_sha256"])')"
changed="$(printf '%s' "$plan" | python3 -c 'import json,sys; print("yes" if json.load(sys.stdin)["changed"] else "no")')"
if [[ "$changed" == no ]]; then echo WEBSITE_PREVIEW_ALREADY_STAGED; exit 0; fi
admin="$(run_php "$tmp/actor.php" "$app")"
[[ "$admin" =~ ^[1-9][0-9]*$ && "$digest" =~ ^[a-f0-9]{64}$ ]]
keydir="$(mktemp -d /root/celikom-commercial-cms-key.XXXXXXXX)"
openssl rand -base64 32 > "$keydir/recovery.key"
chmod 0600 "$keydir/recovery.key"
backup="$(mktemp -d "$(dirname "$app")/commercial-backup.XXXXXXXX")"
chown "$uid:$gid" "$backup"
chmod 0700 "$backup"
printf '%s\n' "$backup" > "$keydir/bundle-path"
chmod 0600 "$keydir/bundle-path"
result="$(runuser -u "$actor" -- env -i PATH=/usr/bin:/bin /bin/bash "$tmp/save.sh" "$cli" --save-draft-preserve "$app" "$public" "$digest" "$admin" "$backup" < "$keydir/recovery.key")"
printf 'WEBSITE_DRAFT_SAVE %s\n' "$result"
after="$(run_php "$cli" --plan-preserve "$app" "$public")"
printf 'WEBSITE_POST_SAVE_PLAN %s\n' "$after"
python3 - "$plan" "$result" "$after" <<'WEBSITE_VERIFY'
import json,sys
before,result,after=map(json.loads,sys.argv[1:])
assert result["saved"] is True
assert result["published_id"] == before["published_id"] == after["published_id"]
assert result["draft_version"] == before["draft_version"]+1 == after["draft_version"]
assert after["changed"] is False
assert result["backup_manifest"]
print("WEBSITE_DRAFT_ONLY_BACKUP_AND_UNCHANGED_PUBLICATION_PASS")
WEBSITE_VERIFY
for route in / /admin/ /admin/?view=preview; do
 [[ "$(curl -sS --max-time 20 -o /dev/null -w '%{http_code}' "https://celikom.com$route")" == 401 ]] || { echo WEBSITE_AUTH_POSTCHECK_FAILED; exit 1; }
done
echo WEBSITE_PROTECTED_CMS_PREVIEW_READY
