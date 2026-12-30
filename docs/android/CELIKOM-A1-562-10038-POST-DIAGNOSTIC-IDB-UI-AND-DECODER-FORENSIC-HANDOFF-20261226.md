# CELIKOM — после диагностики 100.38: decoder forensic + ID-B contribution UI

**Актуально: 26.12.2026. Это единственный действующий handoff для следующего чата.**  
**Задача следующего чата: закончить только две задачи ниже, затем остановиться и ждать отдельного задания по админке.**

Репозиторий: **manufact-test/nomusic**  
Рабочая ветка: исключительно **main**  
Последний проверенный source HEAD до документационных handoff-коммитов: **99820f0f270e3e7f907a13a453ccff68c38d61bd**. После него в main были только commits обновления документации по этому handoff; новых product/source commits не было. Следующий чат обязан заново получить актуальный HEAD перед любыми source changes.  
Публичная Stable: CELIKOM **100.31 / 24025659**, без изменений.  
HONOR 50: приватная тестовая CELIKOM **100.38 / 24025666**, UPDATE_EXISTING.

## 1. Важное изменение приоритета: диагностика 100.38 уже разобрана

Старые инструкции в CELIKOM-A1-562-10038-NEXT-CHAT-DIAGNOSTIC-WAIT-AND-APK-RULES-20261226.md запрещали менять UI до получения TXT. Это ограничение было написано ДО получения диагностики и **явно superseded последующим решением владельца**. TXT получен, 100.38 проверена, владелец после этого прямо поручил две следующие задачи: необязательная decoder-диагностика и ID-B статусы/зелёные отметки.

Не возвращаться к ожиданию TXT и не начинать диагностику первой песни заново.

### Результат HONOR 50 / 100.38

Диагностический файл: **CELIKOM-A1-Diagnostics-1798290127456.txt**.

- Подтверждена версия **WINDOW_BUILD_VERSION=V24025666**.
- Первая случайная песня: «Девочка» — Kerry Force.
- Первое чтение произошло до появления Creator Flow.
- Pending был сохранён; позднее подтверждение пришло примерно через 3 секунды для того же Track.
- Точный публичный ID-B: **56016655**; Source и DataSource совпали.
- Первый A1-512 same-read ID-B join подтверждён.
- A1-513 exact chains: **19/19**.
- A1-512 joins/binds: **25/25**.
- Отказы join, ID mismatches и issuer conflicts: **0**.
- 118 дополнительных callback без MediaItem не считать отдельными неудачными песнями или уникальными Period.
- Вывод: **A1-562 first-song ID-B runtime — PASS** на этом диагностическом sample. Не повторять уже закрытый анализ.

### Отдельно о Decoder → Audio Output

Эта часть остаётся **UNPROVEN**, но это не означает, что звук или ID-B обязательно сломаны.

В **NativeA1481ForensicJournal.java** заранее записываются verdict-строки **UNPROVEN_NO_CURRENT_DECODER_LINK**, **UNPROVEN_NO_EXACT_SELECTED_PERIOD_DECODER** и итоговый **UNPROVEN_NO_EXACT_CURRENT_DECODER_SOURCE_JOIN**. Сам журнал пишет только на старте приложения, границе Start/Stop и UI snapshot; его комментарии прямо исключают vendor player/DataSource/decoder/AudioTrack callbacks. Поэтому он не устанавливает нужную связь и не может доказать отрицательный runtime-результат.

**NativeRendererStreamEvidence** содержит отдельные read-only renderer/stream observations, но имеющиеся проверки не доказывают точную цепочку текущего A1-512 Source → конкретный decoder → audio output. Статический аудит **exact_mediasource_player_sink.py** также отмечает этот gap.

**Задача №1 — ограниченное исследование и, только если найден безопасный существующий read-only путь, дополнительная диагностика.**
- Найти, можно ли связать уже существующие read-only события без внедрения в audio callbacks.
- Если есть конкретный безопасный источник фактов — добавить bounded diagnostic correlation, не меняя playback.
- Если такого пути нет, зафиксировать NO-GO с точной причиной и остановиться. Не изобретать фиктивный decoder join и не превращать это в бесконечный исследовательский цикл.
- Этот forensic не является условием PASS для A1-562, не блокирует задачу №2 и не требует отдельной APK.

## 2. Задача №2 — единые ID-B contribution statuses в Android UI и шторке

Цель: Android должен отображать те же серверные статусы предложения и загрузки, что уже отображаются в расширении и Windows. В мобильном окне и Android notification shade должны быть согласованные состояния:

- кнопка «Предложить песню» — внутренняя отметка «Уже предложена» / «Рассмотрена»;
- кнопка «Загрузить версию» — внутренняя отметка «На проверке» / «Доступна»;
- если proposal и audio upload существуют одновременно, обе отметки могут отображаться одновременно;
- статус должен обновляться после отправки, загрузки, повторного открытия и серверного изменения, а не храниться только локально.

### Обязательный серверный контракт уже существует

Сначала прочитать **docs/api/TRACK-CONTRIBUTION-STATE.md**. API v2 уже развёрнут; сервер, БД, endpoint и админку не переделывать.

GET:
**/api/v1/tracks/version-status?service=yandex&track_id=ID**

Поля:
- **status**: audio **none | pending | approved**;
- **request_status**: proposal **none | pending | reviewed** (rejected history наружу нормализуется в **none**);
- **state**: combined **none | requested | pending | approved | reviewed**;
- **can_suggest**, **can_upload**: song-state eligibility из API v2.

POST **/api/v1/track-requests** возвращает **track_state** с полным состоянием. После успешного POST клиент применяет его сразу и инвалидирует более старые GET. После upload клиент перечитывает GET; пока эта песня отображается, pending/approved status должен обновляться. Все late responses fence-ятся по текущей песне, identity generation и account/owner generation. Ошибка/unknown — не отсутствие заявки и не разрешение на действие.

Смысл состояний:
- **request_status=pending** → отметка предложения «Уже предложена»;
- **request_status=reviewed** → отметка «Рассмотрена»;
- **status=pending** → отметка загрузки «На проверке»;
- **status=approved** → отметка загрузки «Доступна»;
- **none/none** → отметок нет;
- **requested** — предложение есть, audio upload ещё нет; загрузка своей версии остаётся возможной;
- **reviewed** — предложение рассмотрено, audio upload всё ещё возможен;
- **pending/approved** по audio имеют приоритет для combined **state**, но proposal field сохраняется отдельно, поэтому обе отметки при необходимости показываются вместе.

### Windows и расширение — baseline, не переписывать

- Extension **extension/src/upload/track-state.ts** уже валидирует v2 contract и раздельно нормализует audio/proposal state. **extension/src/popup/version-status.ts** использует общую status read, применяет результат POST и защищается от stale response.
- Windows **windows-companion/w15/Celikom.Companion/CompactContributionMemory.cs** уже валидирует v2 поля, разделяет proposal и upload и поддерживает **requested**, **pending**, **approved**, **reviewed**.
- Текущий extension package version в **extension/package.json**: **0.4.118**.
- Эти клиенты служат эталоном поведения. Не менять их, если сравнительная проверка не выявит конкретный дефект. Не делать повторный backend deploy.

### Текущее Android состояние на main

Проверенные файлы:
- **NativeCelikomWebPanel.java**
- **NativeCelikomBackgroundPresence.java**
- **NativeWindowSongPresence.java**
- **NativeCelikomNotification.java**
- **NativeCurrentSong.java**
- **A1513IdBReadOnlyWitness.java**
- **ExitCallsiteWitness.java**

Факты:
1. **NativeWindowSongPresence.exactCatalogueStatus(status, requestStatus, state)** сейчас возвращает только **status**; комментарий прямо говорит, что **request_status** показывается отдельно внутри Suggest.
2. **NativeCelikomWebPanel** при открытии формы отправляет отдельный **suggest-presence** GET. Ответ сводится к **none/pending/approved** и показывается только в открытой Suggest-форме. Постоянных двух отметок на кнопках нет.
3. **NativeCelikomBackgroundPresence** — уже существующий shared status-only lifetime для WebPanel, но он обслуживает **NativeWindowSongPresence** (audio version status), не полноценный contribution v2 state.
4. **NativeCelikomNotification** создаёт собственный отдельный **NativeWindowSongPresence**; это отдельный status observer/запрос, не тот же shared observer, который использует WebPanel. В notification нет отдельного proposal/upload state.
5. Поэтому Android сейчас делает отдельные/неполные чтения одного endpoint и не имеет единого server-backed объекта, который кормит панель и шторку.

### Критическое разделение ID-A / ID-B

Прочитать исходные определения в:
- **docs/android/CELIKOM-A1-508-SECONDARY-PUBLIC-TRACK-ID-RESEARCH-AND-HANDOFF-20261223.md**;
- **docs/android/CELIKOM-A1-512-10012-RUNTIME-ID-B-COVERAGE-AND-NEXT-DIAGNOSTIC-HANDOFF-20261223.md**;
- **docs/android/CELIKOM-A1-513-10013-MEDIAITEM-WITNESS-GAP-AND-NEXT-IDB-DIAGNOSTIC-HANDOFF-20261223.md**;
- A1-562 docs listed in **docs/android/NEXT-CHAT.md**.

**ID-A остаётся главным и неприкосновенным. ID-B используется только как дополнительный public Track ID для contribution status display.**

- В status observer передавать только public ID-B, доказанный exact A1-512 same-read join для текущего Source/Track/DataSource/Period и актуального owner/setter epoch.
- Не использовать короткий ID-A / **NativeCurrentSong.Snapshot.id** как fallback.
- Не подменять ID-B через title/artist/album, время, соседний Track, MediaSession snapshot, **publisherTrackId**, **publisherForAction()** или старый FileInfo ID, пока отдельная проверка не докажет, что конкретное значение — именно тот же exact ID-B. Не предполагать их эквивалентность.
- Если точный ID-B ещё не связан с текущим snapshot, ID-B state = UNKNOWN и обе отметки скрыты. Не запрашивать сервер по guessed ID.
- При смене Track/Source/DataSource/Period/owner epoch, logout/account change или invalidation очищать старую ID-B identity и не применять поздний ответ к новой песне.

### Неприкосновенность доступности кнопок

Владелец отдельно уточнил: **ID-B не должен менять доступность, enabled/disabled, видимость и существующие действия кнопок.** Сохранить старые правила ID-A, account/access, rights checkbox, file validation, duration и server-side submit guards.

- Не использовать **can_suggest** / **can_upload** из ID-B status response для изменения **disabled**, **hidden** или разрешения на действие.
- Эти поля можно валидировать на согласованность с v2 response и использовать в диагностике, но не превращать ID-B в новый action gate.
- Зелёные отметки — только display. Proposal не является upload; **requested** не блокирует возможность загрузить собственный файл.
- Не менять **canSuggestWindow**, **canUploadWindow**, **publisherForAction**, **publisherTrackIdForState**, **windowVersionStatus**, существующие submit/upload handlers и любые ID-A predicates без отдельного разрешения владельца.

### Требуемая реализация Android

1. Разобрать точную точку публикации A1-512 join в **ExitCallsiteWitness** и **A1513IdBReadOnlyWitness**. Найти, как получить public ID-B и привязать его к уже выбранному **NativeCurrentSong.Snapshot** без изменения ID-A. Не создавать второй song detector.
2. Добавить отдельное bounded read-only ID-B identity/status path. Можно использовать отдельные классы, но они должны быть действительно подключены к доказанному A1-512 join и текущему lifecycle. Один shared background owner должен уведомлять и WebPanel, и notification shade.
3. Один GET v2 на текущий exact ID-B должен возвращать оба статуса (**status** и **request_status**). Не держать отдельные независимые server truths для Suggest и Upload.
4. WebPanel: две постоянные внутренние badges в соответствующих кнопках; формы показывают точный серверный результат; proposal pending/reviewed не скрывает и не блокирует upload собственной версии.
5. Notification shade: показывать отдельное краткое contribution summary для той же песни, не смешивая его с playback/connection label. Не менять существующие actions/availability.
6. После proposal POST сразу применить возвращённый **track_state**; после upload обновить GET; на текущей песне продолжать ограниченное обновление, пока она выбрана. Защитить от stale GET после POST и при смене песни/account/owner.
7. Ошибка, недоступность сервера или UNKNOWN ID-B — без зелёной отметки. Не показывать **none** без подтверждённого успешного ответа.

## 3. Где предыдущая работа остановилась — что можно использовать, что нельзя

Во время предыдущей сессии были созданы несколько Git blob objects (черновики) через **create_blob**, но они **не были включены в Git tree/commit**. Они не находятся в **main**, не влияют на проект, не прошли сборку и не должны считаться готовой реализацией.

Попытки касались:
- **NativeCelikomWebPanel.java** — badges и отображение proposal/upload;
- **NativeCelikomBackgroundPresence.java** — план добавить общий contribution observer;
- **NativeCelikomNotification.java** — план перевести notification на shared background observer;
- **NativeIdBCurrentSongIdentity.java** и **NativeIdBCurrentSongIdentityTest.java** — черновой отдельный identity binder;
- **test_a1_392_fileinfo_publisher_id_status_buttons.py**;
- **test_a1_393_presence_state_ui_stability.py**;
- **webpanel-current-song.test.mjs**.

**Эти черновики не завершены и не проверены.** В частности:
- **NativeTrackContributionPresence.java** (на который ссылался черновой background-код) не был создан/подключён в **main**;
- черновой WebPanel менял disabled/submit gates через **contributionCanSuggest** / **contributionCanUpload**, что противоречит требованию владельца о неизменности ID-A action gates;
- черновая identity class не была подключена к реальному A1-512 same-read join;
- tests были изменены черновиками, но не запускались на этих изменениях.

Поэтому не пытаться cherry-pick/повторно использовать неизвестные blob SHA. Начинать от заново прочитанного актуального **main**; использовать предыдущие наброски только как историю того, что уже пробовали. Реализовать корректно с чистого source.

## 4. Обязательные тесты и критерии завершения

Сохранить существующие regression contracts:
- **android/native-yandex-hooklab/ci/test_a1_392_fileinfo_publisher_id_status_buttons.py**;
- **android/native-yandex-hooklab/ci/test_a1_393_presence_state_ui_stability.py**;
- **android/native-yandex-hooklab/ci/test_a1_485_golden_status_and_contribution_gates.py**;
- **android/native-yandex-hooklab/exit-callsite-witness-module/tests/webpanel-current-song.test.mjs**;
- **android/native-yandex-hooklab/tests/src/pro/celikom/a1exitwitness/NativeCurrentSongTest.java**;
- **android/native-yandex-hooklab/tests/src/pro/celikom/a1exitwitness/NativeWindowSongPresenceTest.java**.

Добавить отдельные tests для:
- всех v2 state combinations и двух независимых badges;
- **requested** + audio none: Suggest badge visible, Upload remains available under unchanged ID-A rules;
- audio pending/approved badge and proposal badge одновременно;
- **reviewed** and rejected-reset behavior;
- immediate application of POST **track_state**;
- upload refresh and status changes while same song remains selected;
- stale GET after POST, track switch, account/logout, ownerEpoch change;
- unverified/missing ID-B → no server lookup and no badge;
- never use ID-A/MediaSession ID as ID-B fallback;
- notification and WebPanel consume the same shared view;
- action enabled/disabled/visibility semantics remain unchanged;
- no audio/player/decoder behavior changes.

Decoder forensic tests, если появится безопасный путь, должны проверять только добавленную read-only запись и отсутствие новых audio/player calls. Не писать тест, который falsely calls a stream read a decoded output proof.

## 5. Жёсткие запреты

### Audio and playback
- ExoPlayer, Media3, decoder, PCM, Cipher, audio routing/output, player/renderer/DataSource lifecycle, playback/queue, Start/Stop, «Моя волна».
- GOLDEN baseline **24025620**.
- Не добавлять hooks/callbacks внутрь decoder, PCM, AudioTrack, renderer/audio callback ради доказательства.

### ID-A and production flow
- Song detection, primary ID-A, matching, substitution, production actions, button availability, existing statuses/gates.
- Production FileInfo strict flow, FileInfo grants, upload metadata binding, existing **publisherTrackId** flow.
- Update Center/OTA internals, auth/account rules.

### Server and third task
- Backend/API implementation, DB/schema, admin panel/queues/counters, server/auth, website/CMS.
- **Третья задача владельца отложена:** исправить короткий ID-A в admin request card и неправильную ссылку на Yandex Music. Не начинать её, не менять admin/server/API. После выполнения задач №1 и №2 остановиться, кратко отчитаться и ждать отдельного задания владельца.
- Не менять Windows/extension без доказанной необходимости; их v2 implementation — baseline.

### Releases and builds
- Никакой APK, versionCode bump, owner-private build, Stable, OTA, approval, Floki/root publication или website release в рамках этого handoff.
- После завершения двух задач запустить только необходимые source-only tests/compile/static checks, которые не создают APK. Если workflow может собирать APK, не запускать его.
- Не трогать signing keys/secrets, A1-514 first-install.
- Не просить владельца работать с GitHub, ADB, SSH или терминалом.

## 6. Порядок работы следующего чата

1. Прочитать этот документ, **README.md**, **docs/api/TRACK-CONTRIBUTION-STATE.md**, **docs/android/NEXT-CHAT.md**, определения A1-508/A1-512/A1-513 и актуальные Android status tests.
2. Получить актуальный HEAD **main**, последние commits и активные Actions. Не считать **99820f0...** актуальным без перепроверки.
3. Отдельно закрыть bounded research по decoder forensic: safe read-only path found → minimal passive diagnostic; no safe path → document NO-GO and move on. Не застревать.
4. Реализовать Android ID-B contribution status observer, доказанно связанный с exact A1-512 ID-B и текущим owner/song; единый observer для panel + notification; сохранить ID-A gates.
5. Проверить Windows/extension v2 behavior как baseline, не переписывать их без конкретного дефекта.
6. Запустить обязательные source-only tests/compile; просмотреть полный diff и доказать, что audio/ID-A/admin/API/server/release files не затронуты.
7. Зафиксировать изменения в **main** только после прохождения проверок. Никакого APK/релиза.
8. Выдать владельцу конкретный итог по обеим задачам. Если задача №1 получила NO-GO — так и сказать; это не блокирует задачу №2.
9. **После двух задач остановиться. Не начинать задачу №3 с админкой до отдельного указания владельца.**

## 7. Источники и ориентиры

- API v2: **docs/api/TRACK-CONTRIBUTION-STATE.md**.
- Extension implementation: **extension/src/upload/track-state.ts**, **extension/src/popup/version-status.ts**.
- Windows implementation: **windows-companion/w15/Celikom.Companion/CompactContributionMemory.cs**.
- Android current UI: **android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/NativeCelikomWebPanel.java**.
- Android background status: **NativeCelikomBackgroundPresence.java**, **NativeWindowSongPresence.java**.
- Android notification: **NativeCelikomNotification.java**.
- A1-512/A1-513 identity: **A1513IdBReadOnlyWitness.java**, **StageBAudioEvidence.java**, **ExitCallsiteWitness.java**.
- Decoder journal: **NativeA1481ForensicJournal.java**; renderer evidence: **NativeRendererStreamEvidence.java**.
- HONOR 50 diagnostic: **CELIKOM-A1-Diagnostics-1798290127456.txt**.
