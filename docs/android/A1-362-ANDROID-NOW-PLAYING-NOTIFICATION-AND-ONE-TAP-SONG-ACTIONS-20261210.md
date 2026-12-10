# A1-362 — Android: автоматическая текущая песня + фирменная шторка CELIKOM

**Дата:** 2026-12-10  
**Репозиторий:** `manufact-test/nomusic`  
**Рабочая ветка:** `experiment/android-a1-metrica-init-state-observer-arm13-20261112`  
**Кодовый checkpoint ДО оформления задачи:** `adb6af81128a953247d5f82840f437cf418b051a`  
**Owner-accepted audio baseline:** `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261` — FROZEN.  
**Статус на 11.12.2026:** A1-362 PRIVATE/DRAFT owner-test APK собрана и установлена владельцем на HONOR 50. На устройстве видны активное воспроизведение и CELIKOM notification, но panel C / notification current-song mismatch и UX parity gaps зафиксированы в A1-363. CI workflow success не отменяет внутренний runtime NO_GO.

## Актуальный CI follow-up — 10.12.2026

**Кодовый HEAD перед этим docs-only обновлением:** `c16b1b1ef7b76a3d87f334bec21ba696db3c517f`. После исправления ниже Java-исходники A1-362 не менялись; последующие коммиты `252e47f` и `c16b1b1` меняли только path-триггеры x64 и #170 workflows.

### Первоначальные запуски на запрошенном HEAD `db53db7`

| Проверка | Run | Результат |
|---|---:|---|
| UI | #48636616008 | PASS |
| JVM | #48636616187 | PASS |
| x64 | #48636616381 | FAIL |
| MAINLINE-1 | #48636615988 | FAIL |
| ARM13 clone-only | #48636615952 | FAIL |
| #170 | #48636615985 | FAIL |

Четыре первоначальных FAIL имели одну compile-причину: `NativeCelikomNotification.java` вызывал недоступный в SDK скрытый `Notification.Builder.setSilent(boolean)`. В коммите `9f91980e87be1b78f2152c7c16b10b6852eddfbe` вызов удалён; тишина уведомления обеспечивается публичными настройками нового `NotificationChannel`: `IMPORTANCE_LOW`, `setSound(null, null)`, `enableVibration(false)`. Новые зависимости и изменения музыкального пути не добавлялись.

### Повторные проверки после исправления

| Проверка | Run / HEAD | Результат и граница доказательства |
|---|---|---|
| UI | [#48637971869](https://github.com/manufact-test/nomusic/actions/runs/48637971869) / `9f91980` | PASS |
| JVM | [#48636616187](https://github.com/manufact-test/nomusic/actions/runs/48636616187) / `db53db7` | PASS; `NativeCurrentSong` и его JVM-тест после этого не менялись; отдельного повторного JVM-run после notification-only фикса нет |
| x64 full private module compile | [#48638371234](https://github.com/manufact-test/nomusic/actions/runs/48638371234) / `252e47f` | PASS; `BUILD SUCCESSFUL`, exact private observer compile завершён; это compile/static gate, не ARM13 и не проверка музыки на телефоне |
| #170 read-only module compile | [#48638380513](https://github.com/manufact-test/nomusic/actions/runs/48638380513) / `c16b1b1` | PASS; owner-update job skipped по условиям workflow |
| MAINLINE-1 publisher-first runtime | [#48637971768](https://github.com/manufact-test/nomusic/actions/runs/48637971768) / `9f91980` | FAIL на no-suppression ARM13 75s gate: клон установлен, fatal crash не наблюдался, но `resumed_observations=0`, `native_clone_main_75s=false`, `fck_response_boundary_gate=NO_GO`; audio/account не тестировались |
| ARM13 clone-only runtime | [#48637971795](https://github.com/manufact-test/nomusic/actions/runs/48637971795) / `9f91980` | FAIL `CLONE_ONLY_MASTER_KEY_INIT_OR_MAIN_NO_GO`: 0 resumed observations, `native_clone_main_75s=false`, fatal crash не наблюдался; совпадает с ранее известным clone-only NO_GO #48630849770 |

**Интерпретация:** A1-362-specific UI, state-model JVM, x64 compile и #170 compile gates зелёные. MAINLINE/ARM13 runtime workflows не зелёные, и их нельзя скрывать или отключать; однако эти два NO_GO не показывают дефект A1-362: тестовый клон не вышел на стабильный RESUMED, музыка и account-flow не тестировались. Это не owner acceptance и не результат на HONOR 50.

### Дополнительная проверка исходников

- `NativeCurrentSong` получает ID только из `MediaSession` metadata через строгий `NativeYandexTrackLink.trackId`; конфликт `mediaId`/`mediaUri` закрывается fail-closed. FileInfo, Next и prefetch не используются как источник идентичности.
- `ExitCallsiteWitness` только наблюдает `MediaSession.setMetadata`, `setActive` и `release`; vendor-вызовы выполняются один раз с исходными аргументами. Новый player/MediaSession не создаётся.
- Панель C и notification получают один `NativeCurrentSong`; кнопки gated по server `none`, login и валидной длительности для upload. `pending/approved/unknown` не открывают действия.
- Notification использует отдельный тихий status channel; action `PendingIntent` несёт Track ID + revision и повторно проверяется до Suggest/Upload.
- Всё это — статическая проверка исходников. Точность ID, реальная доставка Android 13 notification, permission, действия и влияние на воспроизведение ещё не подтверждены на HONOR 50.

## Требование владельца: одна логика для Chrome, Windows и Android

Пользователь не должен вручную вставлять ссылки на песни, искать Track ID, вписывать исполнителя, название и длительность. Это внутренняя техника CELIKOM. Как в расширении:
1. Пользователь слушает песню в обычной Яндекс Музыке, не меняет привычный интерфейс.
2. CELIKOM **автоматически** получает **именно текущую выбранную/играющую песню**, а не Next, MyWave prefetch, FileInfo соседнего трека и не просто последний запрос.
3. В фирменной панели по кнопке **C**, а также в собственной **шторке/уведомлении Android** видны исполнитель, название, состояние подключения и статус CELIKOM-версии.
4. Если версии нет (подтверждено серверным `none`), можно **«Предложить песню»** или **«Загрузить версию»**. Обе операции автоматически привязаны к текущей песне без ввода её ID/ссылки. «Предложить» создаёт запись существующим `POST /api/v1/track-requests` для админки. «Загрузить» открывает Android file picker MP3/M4A, спрашивает подтверждение прав и отправляет кандидат на существующую модерацию `pending`.
5. Если версия уже одобрена (`approved`), **обе кнопки исчезают**; показывается «Версия CELIKOM доступна» / «Подмена работает» только когда соответствующий факт реально подтверждён. Если `pending` — «На проверке», **не создавать дубликаты**, кнопки добавления скрыты. Если статус не проверен (нет сети/аккаунта/ошибка), не выдавать `none` за отсутствие версии и не предлагать ненужную отправку.
6. Если текущая песня не определена **точно** — «Определяем текущую песню» / «Песня недоступна», действия недоступны; **НИКОГДА не подменять отсутствие ID ручной формой для обычного пользователя и не угадывать**.

### Отдельная обязательная задача — Android notification shade («шторка»)

В старой неудачной мобильной реализации CELIKOM владельцу нравилась именно удобная компактная шторка. Перенести **UX-принцип**, а не старый сломанный код:

- Свернув Яндекс и открыв стандартную шторку Android, пользователь видит **уведомление CELIKOM** с логотипом C, текущей песней (название — исполнитель), статусом `CELIKOM работает / играет оригинал / подключаем / сеть недоступна / ошибка`. Не писать «подмена активна» без подтверждения, отдельно показывать доступ/интеграцию при необходимости.
- Раскрытое уведомление имеет **контекстные действия «Предложить песню» и «Загрузить версию» только для текущего трека со статусом `none`**. Для `pending` и `approved` не показывать эти кнопки. При нажатии «Предложить» — отправить точную заявку в админку через имеющийся API с защитой от повторов и понятным результатом; «Загрузить» — открыть подходящий компактный экран CELIKOM/системный выбор файла и закончить загрузку **без необходимости вручную открывать Яндекс**. После отправки немедленно отразить `pending` и обновить шторку.
- Тап по уведомлению открывает **нашу** фирменную панель CELIKOM (или целевой lightweight action UI, если ограничения Android требуют Activity), а не запускает лишние окна и не заменяет стандартный Яндекс player.
- Песня, статус подмены, список действий и актуальность показываются **одинаково** в панели по C и в уведомлении: один read-only `CurrentSong/VersionStatus/ConnectionStatus` state source с обновлением при переключении песен, Pause/Resume, Start/Stop, logout, network/service error, результатах модерации.
- Компактный вид аккуратный, не перекрывает медиакнопки Яндекса; адекватная маленькая иконка, длинные названия обрезаются, без гигантского постоянного баннера. Не захватывать чужую `MediaSession`, не дублировать свой музыкальный проигрыватель, не ломать media controls и фоновые треки.
- Учитывать актуальные ограничения Android: каналы уведомлений, permission `POST_NOTIFICATIONS` на Android 13+, допустимые `PendingIntent`, фоновые/FGS ограничения, действия из уведомления. Проверять, что выбранный способ действительно доставляет уведомления и действия на целевом HONOR 50. Если уведомления запрещены пользователем — CELIKOM и музыка продолжают работать, полноценная панель по C доступна.
- Только нужные изменения состояния; без частого polling или тяжёлого WebView в фоне, без логирования личных данных/токенов, без влияния на frozen FileInfo/Cipher/AudioTrack. Никогда не создавать / не перехватывать вторую музыку ради уведомления.

## Текущее состояние реализации на ветке

Базовая кодовая точка перед handoff-коммитом: `4ffe74f7db2d36128aa0894150096780efbeec3c`. Этот коммит исправил выбор активной MediaSession: пустые вторичные сессии больше не вытесняют сессию с метаданными. Следующий коммит фиксирует текущую реализацию и handoff; после него всегда сверять live HEAD.

**Что уже есть в коде:**
- `NativeCurrentSong` — общий immutable snapshot с revision, точным ID, названием, исполнителем, альбомом и длительностью. ID принимается только через существующий `NativeYandexTrackLink.trackId` из `MediaSession` metadata; конфликт mediaId/mediaUri и неподтверждённые ID закрываются fail-closed.
- `ExitCallsiteWitness` наблюдает read-only `MediaSession.setMetadata`, `setActive` и `release`. В выборе участвуют только активные сессии с валидными metadata. FileInfo / Next / prefetch для определения текущей песни не используются. Vendor-вызов проходит один раз и без изменения аргументов.
- Один `NativeCurrentSong` подключён к `NativeCelikomWebPanel` и `NativeCelikomNotification`. В мобильном HTML/JS нет ручных полей Track ID, ссылки, названия, исполнителя или длительности.
- При смене Track ID запрашивается существующий `tracks/version-status?service=yandex&track_id=...`; `unknown/checking` не трактуется как отсутствие версии. Состояние кэшируется коротким event-driven интервалом, не используется частый polling.
- Предложение привязано к pinned revision и идёт через существующий `/api/v1/track-requests`. Upload открывает штатный Android SAF picker, принимает MP3/M4A, использует автоматически полученные метаданные и повторно проверяет текущую песню до и во время загрузки. Успешная загрузка переходит в `pending`.
- Отдельное notification CELIKOM использует `CATEGORY_STATUS`, низкий importance, без собственного MediaSession/player, без звука и вибрации. Тап открывает нашу панель; Suggest выполняется по точному pinned track; Upload открывает панель CELIKOM с ожиданием свежего version-status. Если уведомления/permission недоступны, это не должно влиять на музыку и кнопку C.
- JVM `NativeCurrentSongTest`, isolated UI/source contract и точный MAINLINE inventory уже содержат новые классы. Inventory сейчас фиксирует 38 runtime classes, 69 source-root classes и 66 included source classes; аудио-gates не ослаблялись.

**Что НЕ доказано:**
- Точный publisher Track ID из реального Yandex MediaSession на HONOR 50 — только runtime тестом. Кодовая проверка exact numeric ID не заменяет тест на устройстве.
- Реальная доставка notification и permission POST_NOTIFICATIONS в целевом clone package на Android 13/HONOR 50.
- Полный сценарий A→B, none/pending/approved, предложение в админке, upload и отсутствие влияния на музыку.
- На момент первоначальной спецификации APK ещё не собиралась; позже owner-test APK была собрана как PRIVATE/DRAFT и установлена на HONOR 50. Production deploy и публичная публикация не выполнялись.

**CI на исходном HEAD `4ffe74f7` (последний известный срез):**
- renderer observer JVM #48630847823 — PASS;
- isolated account/UI contract #48630847382 — PASS;
- #170 read-only module compile #48630847349 — PASS;
- full x64 module workflow #48630847580 — IN_PROGRESS; scoped module build step уже PASS, final exact observer compile/private verification ещё не завершились;
- clone-only ARM13 #48630849770 — FAIL / `CLONE_ONLY_MASTER_KEY_INIT_OR_MAIN_NO_GO`;
- MAINLINE playback diagnostics #48630847986 — FAIL / `METRICA_READONLY_NATIVE_MAIN_NO_GO`.
Последние два результата не являются PASS и не должны замалчиваться. Они относятся к существующим ARM13/runtime gates; сначала открыть их конкретные логи и классифицировать причину. Не менять frozen audio из-за одного статуса без причинного доказательства.

## Следующие действия

1. Не менять MAINLINE-1 FileInfo/Cipher/AudioTrack и не запускать новую широкую диагностику Яндекса из-за этих двух runtime NO_GO.
2. Не собирать APK автоматически. После решения владельца о допустимости продолжения при известных generic runtime NO_GO — подготовить ровно одну PRIVATE/DRAFT тестовую APK.
3. На HONOR 50 проверить точный Track ID и metadata на переходе A→B, включая паузу/возобновление; убедиться, что не выбирается Next/prefetch.
4. Проверить Android 13 `POST_NOTIFICATIONS`, доставку и раскрытие CELIKOM notification, открытие панели C, отображение песни и статуса.
5. Проверить `none/pending/approved`, одноразовое Suggest, SAF MP3/M4A upload в `pending`, отказ устаревшему Track ID/revision и скрытие действий при неизвестном статусе.
6. Сделать короткую проверку отсутствия влияния на Play/Pause/Seek/Next и фоновой звук. Не повторять полный альбом, который уже принят владельцем.
7. Без отдельного разрешения не публиковать, не деплоить, не включать production и не выдавать APK.


**Приёмочный критерий владельца:** _«Слушаю любую песню, вижу её в CELIKOM и в Android-шторке; если версии нет — одно нажатие предлагает или открывает загрузку, без ввода ID. Если версия уже есть — никаких кнопок добавления. Весь Яндекс и воспроизведение продолжают работать, как раньше»._

## Дополнение — owner device review 11.12.2026 (A1-363)

A1-362 была экспортирована как PRIVATE/DRAFT owner-test APK из source commit `1081349a512e3c2b121e4a9d694655b9a422cf8a` (workflow #48654800659 attempt 2). APK установлена владельцем на HONOR 50 в режиме UPDATE_EXISTING.

**Положительное наблюдение:** Yandex media player и CELIKOM notification показывают текущую песню «Пушка — 10AGE»; на скриншоте виден активный playback. Владелец не сообщил о прерывании воспроизведения. Это короткий smoke observation, не полный тест всех действий. Owner-accepted audio baseline `3be79da...` остаётся FROZEN; полный альбом повторно не тестировать.

**Обнаруженные device UX gaps:**
- Yandex media card + CELIKOM notification показывают «Пушка — 10AGE», но панель C показывает «Как в 2010 — Татем, Ямы Восточный Округ». Проверить общий current-song snapshot/revision и обновление всех renderers.
- В панели видны «Работает» и отдельная «Стоп» вместо одного канонического Start/Stop toggle; Return original присутствует и должен остаться.
- Suggest/Upload не видны; вернуть с корректным version-status gating.
- Owner permanent promo отображается непонятной подписью «Доступ по промокоду»; сверить с extension и реальным entitlement.
- «Статус версии CELIKOM пока не проверен» не должен смешивать version state с connection/playback status.
- Panel dialog не помещается по высоте и не прокручивается; support «Вид обращения» обрезан.
- Account выглядит уже подключённым, хотя владелец не помнит вход. UPDATE_EXISTING сохраняет данные прежней установки — вероятное, но пока не доказанное объяснение. Проверить auth/session provenance; не logout/clear-data/reinstall и не логировать секреты.
- В CELIKOM notification дублируется название песни; заменить на одну белую строку «Название — Исполнитель», а реальное connection status вынести в header справа.

Текущая задача и точная очередь: [A1-363](A1-363-ANDROID-OWNER-TEST-UX-PARITY-AND-MAINLINE-PROMOTION-20261211.md). A1-362 source implementation не считать окончательно принятой по UX до закрытия A1-363.