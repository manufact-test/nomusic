# ПЕРВОЕ СООБЩЕНИЕ СЛЕДУЮЩЕМУ ЧАТУ — CELIKOM P0 Stop/Start (19.12.2026)

Ты — **разработчик Stop/Start**. Тебе передана самостоятельная задача: **в течение одного непрерывного рабочего захода пройти вариант №1, затем при необходимости №2, затем №3, внедрить лучший обоснованный вариант в экспериментальной ветке, протестировать исходники и передать главному чату пригодное к интеграции исправление для private APK.** Не ограничивайся исследовательским планом, чтением старых NO-GO или обновлением документов. Не останавливайся после первого или второго отрицательного теста. Не задавай пользователю вопросов, ответы на которые есть здесь.

**ПОЛНОЕ АКТУАЛЬНОЕ ДЗ / условия GO / проверки / история / конкретные исходники:**
[**A1-P0-STOP-START-THREE-STRATEGY-EXECUTION-DZ-20261219.md**](A1-P0-STOP-START-THREE-STRATEGY-EXECUTION-DZ-20261219.md).
**ПРАВИЛО ПРИОРИТЕТА:** этот документ и ДЗ выше важнее всех старых требований future-only/«current без restart». Старые NO-GO относились к слишком узким подвариантам.

## Цель пользователя — без лишних условий

**Stop выключает подмену CELIKOM, Start снова включает её.** Нужна **слышимая** CELIKOM версия для разрешённых песен после Start и оригинал после Stop. **В любой момент:** прямо во время текущей песни, при её перезапуске/переоткрытии или со следующей песни — всё допустимо. **Бесшовное переключение не требуется.** Пользователь НЕ запрещал seek/reselect/recreate/restart current source/decoder — это придумал предыдущий помощник и из-за этого ошибочно забраковал варианты. Не повторяй ошибку. Не смешивай AAC/MP3 байты на одном открытом decoder; если надо, безопасно создай новый source/decoder целиком.

## Где работать

- Репозиторий `manufact-test/nomusic`.
- **Твоя ЕДИНСТВЕННАЯ write-ветка:** `experiment/android-a1-stop-start-p0-20261219`. Последний известный HEAD до этой передачи — смотри актуальный branch (не полагайся на записанный SHA).
- **Основная интеграционная ветка, только читать:** `integration/android-a1-main-app-fixes-20261219`. Главный чат делает UI, общую мобилку и **единственный** имеет право интегрировать, собирать и подписывать приватные owner-test APK. Не писать туда, не делать force-push/rebase/reset/merge, не трогать default GitHub `main`, сайт, extension, сервер, другие задачи.
- Сохранить безопасные signed grants, owner/session, issuer Track/Album/Edition по требованиям выбранной точки, correctness, отсутствие межаккаунтных подмен и смешивания кодеков. Не логировать приватные URL/token/аудио/оригинальные signed binaries в публичный GitHub.

## Суть бага

На HONOR 50 владельца был установлен signed `24025586`, package `pro.celikom.yandex.nativeclonelab`. **Stop уже умеет возвращать original со следующего трека. Start НЕ возвращает CELIKOM**: во время Stop оригинальный FileInfo/DTO для нескольких следующих песен заранее загрузился/закэшировался. После Start owner снова активен, но нового FileInfo/DTO_PATCH/декодирования MP3 может не произойти; проигрывается AAC original. `enabled` и grant не тождественны реальному звуку. Старая успешная цепочка `original FileInfo -> signed grant -> DTO_PATCH -> Cipher -> MPEG -> AudioTrack` — baseline, не ломать.

## Сделай по порядку, без остановок

**№1 — разделить подготовку CELIKOM и выбор звучащей версии.** Исследуй `NativeOwnerControlPlane.stop()/start()`, warm/FileInfo grants, эпоху, owner source/admission, `Native120OwnerApprovedFileStore`, `Native120LiveChildFactory120`. Дай возможность *законно* держать проверенную CELIKOM версию готовой при Stop, а режим Stop/Start пусть выбирает original/CELIKOM. Разрешено переоткрытие/переотбор текущего источника. Нужен **source-level прототип, проверки/тесты**, а не заключение «future-only issuer отсутствует».

**№2 — два подготовленных кандидата (original и signed CELIKOM), один реально открывается.** Рассмотри новую DataSource/MediaPeriod после Start, хранение и atomic выбор по owner epoch/track/album/edition/grant, class-backed host ABI. Stop выбирает original; Start — CELIKOM. Прежний current-only single-store не доказывает невозможности этого подхода. При препятствии зафиксируй **конкретный** blocker и сразу переходи к №3.

**№3 — реальный reload/reselect/reprepare source.** Можно менять/пересоздавать **текущий или следующий** source/decoder; seek/restart допустимы. Найди рабочую штатную точку Yandex/Media3, которая после Start заново берёт FileInfo или открывает правильный signed CELIKOM source; после Stop возвращает original. Не подменяй сырые байты уже декодируемого AAC, не вызывай наугад obfuscated Exo queue methods. Верифицируй реальный source/codec. Старые T0 NO-GO доказывали только отсутствие *future-only untouched-current* пути.

**Важно: ВСЕ ТРИ ВАРИАНТА ПОДЛЕЖАТ ПОВТОРНОЙ ПРОВЕРКЕ С ПРАВИЛЬНОЙ ЗАДАЧЕЙ.** Не сдавайся после №1/№2. Не требуй «точного future Child», если можно безопасно пересоздать и заново выбрать конкретную **текущую** песню. Отдавай предпочтение рабочему простому варианту, а не идеальному source-first графу. Если один работает — не надо тратить время на оставшиеся.

## Что уже сделано и где искать

- `ExitCallsiteWitness.java`: оригинальный `FileInfoApi` hook и `processFckFileInfoResponse`, оригинальный `RetryingBalancingDataSource.open(UC2)`, существующая ALT route.
- `NativeOwnerControlPlane.java`: `stop()` очищает epoch/grants/store; Start активация/авторизация.
- `NativeExoAlternateByteRoute.java`: уже открытый original source намеренно не допускает позднюю ALT подмену на том же декодере. **Работай с новым source**, а не отключением этого предохранителя.
- `StageBAudioEvidence.java`, `NativeEarlySourceLifecycleBridge.java`, `Native120LiveChildFactory120.java`, `Native120OwnerApprovedFileStore.java`, `NativeDeferredDataSourceFactory.java`, `authorized-integration/src/CelikomOriginalFB0Factory120.java`.
- Отчёты A1-439–450 исследовали узкие original future-only/typed-boundary контракты; они **не исключили** current restart/reselection, не обязаны быть повторены как самоцель.
- Последний эксперимент **A1-451**: `NativeOriginalFileInfoUrlOpenWitness.java`, `CelikoFileInfoResponsePatcher.originalUrlCandidates()`, read-only логика URL-to-first-open в `ExitCallsiteWitness.java`. [CI #50401647834](https://github.com/manufact-test/nomusic/actions/runs/50401647834) **9 JVM PASS / no APK**; это пока **не доказанная на HONOR 50 связь и не P0 fix**. Удостоверься, что весь Android модуль компилируется перед любыми рекомендациями интеграции. Не переносить A1-451 в main автоматически, если для рабочего исправления он не нужен.

## Обязательный тестовый сценарий и результат

1. Яндекс заранее загрузил original FileInfo во время Stop (несколько следующих песен). После Start CELIKOM **реально звучит** — на current после безопасного recreate либо на одной из следующих.
2. После Stop возвращается original — current после корректного recreate либо next.
3. Несколько последовательных approved песен, Stop→Start→Stop→Start, быстрые нажатия, skip во время загрузки, offline/VPN, отсутствие версии, просроченный grant, смена аккаунта. Без зацикливаний, crash, межаккаунтных утечек и codec mix.
4. JVM/Android compile/test и подтверждение, что source/decoder действительно выбирает нужные байты. Зелёный CI/статус кнопки **не равен** акустическому PASS.

## Когда закончишь

Если сделал кодовый фикс: сохрани изменения и тесты **только в экспериментальной ветке**; напиши **готовое сообщение главному чату**, куда вставить branch + точные SHA/range, названия файлов (и что не брать), проверки CI, минимальный cherry-pick/integration порядок, возможные конфликты с UI, указания по private UPDATE_EXISTING APK и конкретный HONOR 50 звук-тест. **APK в твоей ветке не выпускать**. Главный чат самостоятельно соберёт/подпишет, пользователь даст акустический verdict.

Если ни один из трёх **после реальной source-level попытки** пока не даёт исправления, не выдавай «все невозможно» на основании прежних NO-GO. Подготовь **узкую готовую диагностическую read-only правку и чёткое задание главному чату** для недостающего device witness; объясни кратко, какое наблюдение разблокирует текущий/следующий source. Не оставляй пользователя с одним планом.

**Работай над рабочим Stop/Start сейчас, проходя №1→№2→№3 в одном заходе. Не останавливайся на промежуточных докладах и не спрашивай разрешение на очевидные тесты.**
