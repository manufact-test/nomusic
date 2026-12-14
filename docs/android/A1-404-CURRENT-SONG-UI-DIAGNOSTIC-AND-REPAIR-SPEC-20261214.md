# A1-404 — аудит, диагностика и исправление current-song UI CELIKOM Android

Дата: 14.12.2026  
Статус: **A1-404 SIGNED APK READY / TECHNICAL CI PASS / OWNER TEST PARTIAL / MY WAVE STABLE / NATIVE-SONG STATUS LATENCY UNRESOLVED / A1-405 FOLLOW-UP OPEN**.

Это прямое продолжение CELIKOM Android A1. Документ содержит текущие факты, диагноз и обязательное ТЗ. Не начинать проект заново, не менять MAINLINE-1 и не менять frozen audio baseline.

## 0. Итог аудита

- Current song, title и artist поступают из выбранной активной Yandex MediaSession через ExitCallsiteWitness и хранятся в NativeCurrentSong.Snapshot.
- Publisher FileInfo Track ID — отдельный идентификатор. Он связывается с конкретной metadata revision и ownerEpoch; это не MediaSession ID.
- Единый immutable NativeCurrentSong.State уже существует. В нём есть song, Publisher Track ID, revision, ownerEpoch, stateSequence, versionStatus, versionStatusRefreshing и CTA flags.
- **Подтверждённая причина противоречия текста и кнопок:** при фоновом refresh старый none / pending / approved намеренно остаётся в versionStatus, но versionStatusRefreshing=true блокирует canSuggest/canUpload. State.versionLabel() не учитывает refreshing, а WebPanel не передаёт этот флаг в JavaScript. Поэтому текст может продолжать утверждать старый статус, хотя кнопки уже disabled. Это непосредственно подтверждено кодом и текущими Java tests.
- Дополнительно найдены два state-integrity gap: ownerEpoch transition не очищает все обычные presence statuses; presence setters не проверяют expected ownerEpoch атомарно внутри synchronized mutation.
- Диагностика владельца показывает 21 захваченный FileInfo request, 16 привязок к current revision и 5 непривязанных запросов. Она не связывает каждый status event с song/revision/ownerEpoch/stateSequence/UI payload. Поэтому конкретный ответ сервера, применённый к чужой песне, пока не доказан.
- Направление исправления известно. Новая архитектура, второй song observer, polling, новый источник ID и эвристики по времени не нужны.

Runtime fix, технические регрессии и финальная подписанная owner-test APK готовы. Owner acceptance остаётся OPEN до реального PASS на HONOR 50.

## 1. Репозиторий и контрольные точки

- Repository: manufact-test/nomusic.
- Branch: experiment/android-a1-metrica-init-state-observer-arm13-20261112.
- Последний подтверждённый Android runtime code: 43b6bd2f0ddfb1b837e4924aa3833e3dfffea8ae.
- Source commit уже выданной A1-402 APK: 6d7b68a121d858a32e0c8ddf81127d3d643f8c1e.
- Compare 43b6bd2 → 6d7b68a: 9 commits; в этом диапазоне менялись тесты, документация, owner APK export helper и workflow, production Android Java-классы не менялись.
- Не считать 6d7b68a текущим live HEAD без проверки. Следующий чат обязан получить актуальный HEAD ветки и сделать compare до редактирования.
- Frozen audio baseline: 3be79daffb46944b3a8fa7dd3f6cc72e7b61e261 — FROZEN / NEVER CHANGE.
- A1-402 APK: CELIKOM-A1-402-CURRENT-SONG-HONOR50-20261214.apk; SHA-256 0f2e5ac112fef9d529c9d825d3f871853983ae8e4704d262f215284150106a30.
- A1-402 build run #49231089667 — SUCCESS; private unpublished Draft Release: https://github.com/manufact-test/nomusic/releases/tag/untagged-e329ff28b31745c6a314.
- Package: pro.celikom.yandex.nativeclonelab.
- Persistent owner certificate SHA-256: 048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf.
- Любая следующая owner APK должна ставиться как UPDATE_EXISTING поверх установленной CELIKOM. Не fresh install, не uninstall, не clear data.

## 2. Последняя обратная связь владельца

- Android account/system prompt **ПОВТОРИЛСЯ 14.12.2026**. Предыдущая отметка «закрыто по наблюдению» отозвана. Владелец подтвердил, что новый prompt по содержанию и виду такой же, как ранее присланные скриншоты. Повторно просить скриншот не нужно: он больше не сохранился, а телефон пришлось разгрузить, закрыв окно одним из предложенных действий; принял он или отклонил запрос в последнем эпизоде — не уточнено. Исторические детали и отдельное ТЗ добавлены в раздел 2.1.
- Название и исполнитель песни обычно правильные.
- Нижний статус наличия версии CELIKOM после навигации и переключений всё чаще становится неверным или устаревшим.
- Встречаются неверные сообщения «версия уже есть» / «ещё не загружена» и другие статусы.
- Кнопки «Загрузить» и «Предложить» обычно ведут себя правильнее текста, но бывают редкие исключения; текст и CTA могут противоречить друг другу.
- A1-402 не принята по current-song UI. Не просить владельца снова тестировать A1-402. Нужен исправленный результат и одна финальная A1-404 APK, если не понадобится отдельный диагностический промежуточный билд.



### 2.1 Отдельная открытая P0-проблема: повторный Android account-access prompt

**Не считать проблему закрытой.** Владелец сообщил 14.12.2026, что системный Android prompt снова появился. Он совпадает с ранее присланными скриншотами; новых скриншотов у владельца нет, и повторно просить их не нужно.

Из доступной истории предыдущих чатов восстановлены такие сведения:
- Android показывал системное окно запроса доступа одному или нескольким приложениям.
- В предыдущем эпизоде владелец сообщал, что запросы последовательно касались номера телефона, затем email, затем ещё одного доступа.
- В одном из окон отображался российский номер, который владелец прямо назвал не своим и не нашим.
- В contemporaneous описании прежнего скриншота были указаны «Яндекс Музыка» и «Яндекс», а также идентификатор аккаунта с российским номером.
- Точная дословная OCR-строка всех экранов, точный Android API/caller и точное действие владельца в последнем эпизоде в доступном текстовом архиве не зафиксированы. Не дополнять это догадками.

Историческая A1-398 диагностика после A1-397 зафиксировала:
- ACCOUNT_BRIDGE / QUERY / STOCK_TO_OWN: 48;
- ACCOUNT_BRIDGE / CONSTRUCTOR / STOCK_TO_OWN: 48;
- ACCOUNT_ADD / CLONE_OWN / DENIED: 96;
- ACCOUNT_QUERY / PUBLISHER_TYPE / ZERO: 192;
- ACCOUNT_QUERY / CLONE_OWN / ZERO: 6;
- ACCOUNT_REGISTRY / ANDROID / RETURN: 102;
- ACCOUNT_OWNER: 6 событий OWN_ABSENT / PUBLISHER_PRESENT;
- MASTER_TOKEN_HOOK / REGISTERED: 6; MASTER_TOKEN_DECRYPT_HOOK / REGISTERED: 6;
- фактических MASTER_TOKEN_READ и MASTER_TOKEN_DECRYPT в этом конкретном TXT: 0.

Не смешивать эти счётчики с диагностикой A1-395: это разные тестовые сессии. Эти события подтверждают активность account bridge, но **не доказывают**, что конкретно addAccountExplicitly DENIED открыл системное окно. Точный requesting package/UID, Android system component и API caller по-прежнему не установлены.

**Задача следующего чата по account prompt (отдельно от current-song UI):**
1. Использовать восстановленные выше исторические сведения; не просить владельца повторно отправить старые скриншоты.
2. Проверить account/authenticator call paths в точном runtime source и встроенном Yandex APK. Найти все места, которые могут инициировать account-access / credential / phone / email grant flow.
3. Установить фактический requesting package/UID и точный Android API/system component. Не делать вывод только по отображаемому имени приложения.
4. Если статического анализа недостаточно, добавить один узкий privacy-safe diagnostic event непосредственно у доказанного call site: тип вызванного API, caller process/package classification, result/reason и безопасную фазу вызова. Не писать account name, номер, email, raw UID, tokens, passwords, Bundle contents или полный stack trace.
5. Не подавлять системное окно, не автоподтверждать grant, не перенаправлять запрос на publisher account и не обходить Android account ownership. Исправлять только доказанную ошибочную инициацию запроса.
6. Не удалять/пересоздавать аккаунты, не очищать app data, не делать logout/uninstall и не менять package/signature/account type/permissions наугад.
7. Проверка на HONOR 50 обязательна. Если нужен промежуточный diagnostic APK, сначала обосновать необходимость и дать владельцу короткий конкретный сценарий; не просить его снова искать или сохранять старые скриншоты.

**Приёмка:** повторный prompt остаётся FAIL до установления причины, минимального исправления и owner retest. Не объединять эту проблему с песенным статусом: две задачи имеют разные call paths и отдельные regression tests.

## 3. Приватная диагностика владельца

Файл: CELIKOM-A1-Diagnostics-1797234297133.txt  
Размер: 3 290 строк.  
SHA-256: d856a42820d207e0b505268f507d5b8dc4ac7c5a93db1233b2ac726311bbdc5c.

Подтверждённые счётчики:
- CUSTOMER_CURRENT_SONG: 233 события — 222 EXACT_TRACK_ID, 10 UNKNOWN, 1 OBSERVER_READY.
- CUSTOMER_VERSION_STATUS: 24 события — 15 APPROVED, 9 NONE.
- MAINLINE_PLAYBACK_TRACE / FILEINFO_REQUEST: 21 TRACK_ID_CAPTURED, 16 TRACK_ID_BOUND_TO_CURRENT_REVISION, 5 захваченных запросов без подтверждённой привязки к current revision в этом trace.

Ограничение диагностики:
- CUSTOMER_VERSION_STATUS не содержит надёжной связи конкретного события с MediaSession song ID, Publisher Track ID digest, revision, ownerEpoch, stateSequence, request sequence и фактическим UI payload.
- Поэтому нельзя утверждать, что конкретный APPROVED/NONE точно относился к другой песне.
- Пять unbound requests остаются unbound. Production rememberFileInfoRequestTrackId() не доказывает prefetch provenance. Нельзя угадывать next-song prefetch по времени, порядку, title или artist.
- AUDIO_FCK, FILEINFO_RESPONSE, grants/cache и audio renderer events не подменяют доказательство presence UI. Не менять аудиотракт ради этой задачи.

## 4. Реальная цепочка данных

### 4.1 Current song

ExitCallsiteWitness.java:
- currentSongMetadata() читает MediaSession MEDIA_ID / MEDIA_URI, title, artist, album и duration.
- installReadOnlyCurrentSongMetadata() устанавливает read-only hooks на metadata/active/playback callbacks.
- publishCurrentCustomerMediaSession() выбирает активную сессию, обновляет CURRENT_CUSTOMER_SONG.observe(metadata), playback state и при точном доказательстве привязывает pending FileInfo request.
- CURRENT_CUSTOMER_SONG — owner-side NativeCurrentSong.

Snapshot.id — MediaSession ID. Он не является Publisher Track ID.

### 4.2 Publisher FileInfo Track ID

ExitCallsiteWitness.java:
- rememberFileInfoRequestTrackId() извлекает точный numeric trackId из существующего publisher FileInfo proxy аргумента, сохраняет MediaSession/revision/ownerEpoch и пытается привязать request к текущей metadata revision.
- bindPendingFileInfoRequestTrackId() требует ту же активную MediaSession object и тот же выбранный metadata; при неоднозначности не привязывает.
- NativeCurrentSong.PublisherFileInfoRevisionCorrelation использует TTL для pending correlation; уже bound identity живёт в State.
- NativeOwnerControlPlane.currentPublisherTrackIdForRevision() читает Publisher ID из текущего state с owner epoch guard.
- NativeCurrentSong.setPublisherTrackId() сохраняет ID только для exact current snapshot/revision/ownerEpoch.

MediaSession ID и Publisher FileInfo Track ID — разные namespaces. Их связь доказывается revision + ownerEpoch.

### 4.3 Presence request

ExitCallsiteWitness.refreshCustomerSongStatus():
1. Берёт текущий NativeCurrentSong.Snapshot.
2. Требует существующий CELIKOM session.
3. Получает точный Publisher Track ID для этой revision.
4. Фиксирует request sequence, MediaSession ID, revision, Publisher ID и ownerEpoch.
5. Вызывает существующий tracks/version-status endpoint.
6. Перед применением проверяет request sequence, song ID/revision, Publisher ID, request identity и ownerEpoch/session.
7. Передаёт результат в NativeCurrentSong.

Сохранить эту защиту. Не добавлять новый endpoint, polling или observer.

### 4.4 State, publication и WebPanel

NativeCurrentSong.State содержит song, publisherTrackId, versionStatus, versionFailure, connectionStatus, playbackStatus, signedIn, versionStatusRefreshing, revision, ownerEpoch, stateSequence и publisherTrackIdOwnerEpoch.

- hasPublisherIdentity() требует точный Publisher ID, matching revision и matching ownerEpoch.
- canSuggest() требует exact identity, song, signed-in, !versionStatusRefreshing и status none.
- canUpload() требует то же плюс допустимую duration.
- NativeCelikomWebPanel.publishSongState() перечитывает latest immutable state, проверяет ownerEpoch/stateSequence и отправляет title/artist, versionStatus/versionLabel, revision, ownerEpoch, stateSequence, publisherTrackIdOwnerEpoch и CTA flags.
- Сейчас versionStatusRefreshing в JSON не передаётся.
- Embedded renderCurrentSong() берёт label из versionLabel, а CTA из canSuggest/canUpload. Duplicate panel вычисляется по pending/approved без учёта refreshing.

Итак, два разных источника песни не обнаружены. Проблема в несогласованной интерпретации одного state.

## 5. Подтверждённый UI bug

NativeCurrentSong.beginVersionStatus():
- сохраняет прежний none / pending / approved;
- выставляет versionStatusRefreshing=true.

State.versionLabel():
- выбирает label по versionStatus/versionFailure/signedIn;
- не учитывает versionStatusRefreshing.

State.canSuggest()/canUpload():
- учитывают !versionStatusRefreshing и блокируют CTA.

NativeCelikomWebPanel.publishSongState():
- не передаёт versionStatusRefreshing в JS.

Результат: UI может показать прежний «ещё не загружена» / «на проверке» / «доступна», хотя CTA disabled. Duplicate panel также может выдавать старый pending/approved за текущий результат.

NativeCurrentSongTest.java уже закрепляет это поведение:
- refreshing при NONE оставляет label «ещё не загружена» и блокирует CTA;
- refreshing при PENDING/APPROVED сохраняет старую метку.
Это тесты нужно изменить: требование владельца — checking presentation при любом refreshing.

## 6. Дополнительные state-integrity gaps

1. NativeCurrentSong.setOwnerEpoch(): очищает старый Publisher ID и signed-grant proof, но обычные NONE/PENDING/APPROVED и refreshing могут пережить ownerEpoch transition. Новая эпоха должна начинать с UNKNOWN.
2. setVersionStatusFromPresence() и setVersionFailureFromPresence() проверяют pinned snapshot/revision, но не проверяют expected ownerEpoch атомарно внутри того же synchronized mutation. Старый callback теоретически может попасть в промежуток между внешней проверкой и state mutation.
3. beginVersionStatus(pinned, ownerEpoch) тоже должен атомарно проверить expected epoch, чтобы старый refresh не перевёл новую эпоху в checking.

Это реальные source-level gaps; конкретное применение старого ответа к чужой песне в приложенном TXT не доказано. Исправить и покрыть тестами, не выдавая гипотезу за факт.

## 7. Что уже защищено — сохранить

- Immutable NativeCurrentSong.State и monotonically increasing stateSequence.
- WebPanel stale ownerEpoch/stateSequence guards.
- Publisher identity привязана к revision и ownerEpoch.
- Presence request проверяет request sequence, MediaSession ID, revision, Publisher ID и ownerEpoch/session.
- Observer callback только будит publication; WebPanel повторно читает latest state.
- Metadata change создаёт новую revision и очищает предыдущую presence/Publisher ID.
- WebView уничтожается при dismiss; reopen создаёт новый renderer.
- Нет exact Publisher ID — fail closed.

Не переписывать эти механизмы ради упрощения.

## 8. Решение о дополнительной диагностике — важный условный этап

Текущая диагностика уже достаточна, чтобы исправить подтверждённое противоречие refreshing → stale label/disabled CTA. Не ставить работу на паузу только ради ещё одного лога.

Но в ней не хватает event-level correlation, чтобы доказать точную причину каждого неправильного статуса при последовательных переключениях. Следующий чат обязан сначала посмотреть существующий diagnostic exporter и решить, даст ли обновлённая диагностика полезные данные для этой оставшейся неопределённости.

### Если дополнительная диагностика действительно нужна и её можно добавить безопасно

1. Не менять поведение приложения. Не добавлять polling, network requests, observers или permission prompts.
2. Проверить, можно ли расширить уже существующий diagnostic export read-only событиями, которые связывают:
   - pseudonymous/hash MediaSession song identity;
   - pseudonymous/hash Publisher Track ID;
   - revision, ownerEpoch, stateSequence;
   - presence request sequence и фазу request/response;
   - versionStatus, versionStatusRefreshing;
   - опубликованный UI effective status, canSuggest, canUpload;
   - последовательность/время события, чтобы восстановить порядок callback.
3. По возможности использовать hash/digest вместо raw IDs. Не записывать access tokens, account identifiers, raw credentials, email, персональные данные, полный title/artist или содержимое аудио.
4. Добавлять только минимальные поля, которые реально отвечают на вопрос: какой request/status принадлежит какой song revision/ownerEpoch и какой state ушёл в WebPanel.
5. Добавить тесты на отсутствие секретов и на корректность correlation. Не включать диагностический trace в публичный GitHub.
6. Если для экспорта нужен отдельный APK, собрать один промежуточный PRIVATE DIAGNOSTIC APK с тем же package, постоянной owner signature и UPDATE_EXISTING. Передать владельцу ссылку, короткую инструкцию воспроизведения и экспорта. Владелец установит её поверх CELIKOM, повторит нужные переходы и пришлёт новый TXT.
7. После получения TXT продолжить реализацию и выдать одну финальную исправленную A1-404 APK. Диагностический APK не считать финальным продуктом и не просить владельца повторять весь тест без конкретной причины.

### Если расширить диагностику нельзя или это не добавит полезных доказательств

- Кратко зафиксировать, почему это невозможно/не нужно.
- Не блокировать исправление.
- Реализовать подтверждённый refreshing fix и ownerEpoch guards на основании исходников.
- Добавить поведенческие Java/Node tests и продолжить CI/финальную сборку.

**Владелец не должен выполнять диагностический тест заранее. Сначала следующий чат обязан доказать, что дополнительный diagnostic build нужен. Не просить пользователя присылать уже имеющийся файл повторно.**

## 9. Целевой контракт исправления

- song == null или нет exact Publisher identity для текущих revision + ownerEpoch: neutral/UNKNOWN, обе CTA disabled.
- versionStatusRefreshing == true: label всегда «Проверяем наличие версии CELIKOM…», обе CTA disabled; старый NONE/PENDING/APPROVED не показывается как свежий; duplicate result скрыт.
- После завершённого fresh NONE: Suggest разрешён только при exact identity + signed-in; Upload дополнительно требует валидную duration.
- Fresh PENDING/APPROVED: обе CTA disabled, соответствующий статус показывается только после завершения проверки.
- UNKNOWN/error: neutral/error label, обе CTA disabled.
- Любой реальный ownerEpoch change очищает старый Publisher ID, presence status/failure и refreshing. Новая эпоха начинает с UNKNOWN.
- beginVersionStatus, setVersionStatusFromPresence и setVersionFailureFromPresence атомарно отвергают expected ownerEpoch, если он уже устарел.
- Сохранить native canSuggest/canUpload как authority для CTA.
- Не менять endpoint/API, source song, FileInfo correlation, backend или audio pipeline.

## 10. Порядок выполнения

### A. Контрольная точка
- Получить live branch HEAD.
- Сверить его с 6d7b68a и runtime 43b6bd2.
- Убедиться, что frozen audio baseline не изменился.
- Проверить current diagnostics implementation и принять обоснованное решение по разделу 8.

### B. Tests first
- Обновить Java assertions: refreshing должен давать checking label.
- Добавить ownerEpoch reset tests после NONE/PENDING/APPROVED.
- Добавить stale old-owner callback tests для begin/status/failure.
- Расширить Node test фактического embedded renderCurrentSong: refreshing, label, duplicate panels, обе CTA.
- Усилить инварианты для A→B→A, Wave, 12+ rapid transitions, late callbacks, reopen и restart.
- Если создан diagnostic build — отдельно проверить его redaction/correlation и дождаться owner TXT только если это действительно нужно для unresolved diagnosis.

### C. Минимальный runtime fix
- В первую очередь NativeCurrentSong.java и NativeCelikomWebPanel.java.
- ExitCallsiteWitness.java менять только при доказанной необходимости для atomic epoch guard или diagnostic correlation.
- Не менять PublisherTrackIdProxyContract и correlation algorithm без конкретного failing proof.
- Сохранить revision/ownerEpoch/stateSequence guards.

### D. Regression suite
- Java NativeCurrentSong tests.
- Node actual embedded WebPanel JS tests.
- Python A1-392, A1-393, A1-397 tests.
- Остальные обязательные A1 regression tests.
- Повторить все после последнего runtime/test change и записать source SHA.

### E. Technical CI
- JVM/static regression PASS.
- Actual embedded WebPanel JS PASS.
- x64 full private module compile PASS.
- Paired original-first ARM13 25/25 PASS.
- Clone-alone differential 25/25 PASS отдельно.
- Package/signer/UPDATE_EXISTING contract PASS.
- CI startup PASS не считать owner UI PASS.

### F. Финальная A1-404 APK
Только после необходимых тестов/CI:
- Использовать существующий .github/workflows/android-a1-388-owner-build-only.yml.
- Сохранить package pro.celikom.yandex.nativeclonelab.
- Сохранить persistent owner certificate SHA-256 048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf.
- UPDATE_EXISTING; ровно одна финальная owner APK.
- Проверить source provenance, ABI, package, signer и SHA-256.
- Скачать APK обратно и повторно проверить SHA-256.
- Создать только private unpublished Draft Release. Не публиковать product release.

### G. Owner acceptance
- Передать владельцу APK и A1-404 checklist.
- Установить поверх CELIKOM без uninstall/clear data/logout.
- Не закрывать задачу до фактического PASS на HONOR 50.

## 11. Regression matrix

| Сценарий | Ожидаемое поведение |
|---|---|
| NONE → background refresh | Checking label, обе CTA disabled |
| PENDING → background refresh | Checking label, duplicate hidden, обе CTA disabled |
| APPROVED → background refresh | Checking label, duplicate hidden, обе CTA disabled |
| Fresh NONE | Suggest enabled только с exact identity + signed-in; Upload ещё требует duration |
| Fresh PENDING / APPROVED | Обе CTA disabled, корректный label |
| UNKNOWN / error / missing Publisher ID | Neutral/error, обе CTA disabled |
| Wrong Publisher Track ID | Не связывается с current song |
| A → B → A | Новая revision, нет переноса статуса |
| My Wave ↔ our songs | Wave не наследует чужой status |
| 12+ быстрых переходов | После каждого update title/status/CTA из одного snapshot |
| Старый callback A после current B | Полностью игнорируется |
| Duplicate/out-of-order callbacks | Старый request/state не перезаписывает новый |
| Owner epoch change после NONE/PENDING/APPROVED | Сразу UNKNOWN; старый ID/status очищен |
| Stale old-epoch presence response | Не меняет новый State |
| WebPanel reopen #1/#2/#3 | Latest snapshot, без старого DOM/state |
| Activity resume | Не возвращает cached stale status/ID |
| Full process restart | Старый Publisher ID/status не переносится |
| Unknown duration | Suggest может быть доступен при fresh NONE; Upload disabled |

## 12. Инварианты приёмки

1. title, artist, status и обе CTA публикуются из одного State с одним revision/ownerEpoch/stateSequence.
2. При refreshing UI всегда checking; обе CTA disabled.
3. При UNKNOWN/error/stale/missing identity обе CTA disabled.
4. NONE не включает CTA без exact Publisher ID + current revision + current ownerEpoch + signed-in.
5. PENDING/APPROVED не разрешают повторную загрузку/предложение.
6. Owner epoch transition очищает прежний presence state.
7. Late callback не меняет State при изменении request sequence/song revision/Publisher ID/ownerEpoch.
8. JS не показывает duplicate на основании stale status во время refresh.
9. Нет нового polling/observer/API request/title matching/time heuristic.
10. MAINLINE-1 и frozen audio не изменены.

## 13. Строгие запреты и rollback

Не трогать MAINLINE-1/frozen audio, Cipher/decoder/AudioTrack, Start/Stop/Restore, Passport/AccountManager/security prompts, Firebase/NAV17, package/signing identity, backend/payment, unrelated UI. Не публиковать release.

Если fix ломает корректное отображение или CTA gating — откатить только A1-404 runtime patch к runtime 43b6bd2, сохранить тесты/receipts/docs и не собирать APK до зелёной регрессии.

## 14. Что известно, а что ещё нужно доказать

**Известно:** старый presence label остаётся видимым во время refreshing, в то время как CTA уже блокируются. Это реальный баг и достаточная причина исправить противоречие текста/кнопок.

**Нужно доказать тестами:** правильное очищение статуса при ownerEpoch change и невозможность применения stale callback старой эпохи.

**Не доказано приложенной диагностикой:** какой именно status response вызвал каждый неправильный статус при пользовательских переключениях. Если дополнительная диагностика из раздела 8 поможет это доказать, её можно сделать отдельным безопасным промежуточным билдом. Если нет — продолжать без неё.

## 15. Документы для следующего чата

- Основное ТЗ и аудит: A1-404-CURRENT-SONG-UI-DIAGNOSTIC-AND-REPAIR-SPEC-20261214.md.
- Первое сообщение: A1-404-FIRST-MESSAGE-FOR-NEXT-CHAT-20261214.md.
- Owner checklist: A1-404-HONOR50-UI-ACCEPTANCE-PLAN-RU-20261214.txt.
- A1-403 signed APK/provenance: A1-403-SIGNED-APK-AND-PENDING-HONOR50-ACCEPTANCE-20261214.md.
- Предыдущая полная передача и CI: A1-402-PARTIAL-TESTS-CI-AND-FINAL-EXECUTION-HANDOFF-20261214.md.
- Исторический owner rejection: A1-398-HONOR50-OWNER-REJECTED-A1-397-SONG-STATUS-AND-ACCOUNT-PROMPTS-20261213.md.

Сырой owner diagnostic не загружать в публичный GitHub. Его нужно перенести/приложить к следующему чату отдельно, если вложение не переносится автоматически.


## 16. Реализация A1-404 и результаты технических проверок (14.12.2026)

### Контрольные точки после реализации

- Branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`.
- Runtime code commit A1-404: `3b6590ac5693984e2ad8bf1c4ded2ee7cfded0be`.
- Commit с обновлением A1-392/393/397 и account UI static contract: `30e63d6a9d7df88eb62c533855c49593715f3c5f`.
- Commit с исправлением static contract для escaped Java WebPanel literal: `2b427dc2e2e6dfe8691570ed53df95c22975c1f7`.
- APK source commit: `18b398f991f1c45063c3a344f60556b51e70ed81` (документационный handoff update после этой сборки не меняет APK provenance).
- A1-402 APK source commit: `6d7b68a121d858a32e0c8ddf81127d3d643f8c1e`.
- Runtime base до A1-404: `43b6bd2f0ddfb1b837e4924aa3833e3dfffea8ae`.
- Frozen audio baseline остаётся `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261`; audio-код не менялся.

### Решение по дополнительной диагностике

Повторно изучены существующие `NativeDiagnosticAccess`, `DiagnosticFileSnapshot`, `DiagnosticSessionBuffer` и owner APK exporter.

Существующий exporter ограничивает объём/размер диагностических событий и позволяет безопасно экспортировать текущую диагностику, но не содержит полной event-level связи между presence request/result, song revision, ownerEpoch, stateSequence и итоговым WebPanel payload. Добавить такую связь технически возможно, но для этого пришлось бы отдельно инструментировать несколько runtime call sites и выпускать дополнительный диагностический билд.

**Промежуточная Diagnostic APK не собиралась.** Причина: подтверждённая причина UI mismatch уже однозначно установлена в source; ownerEpoch gaps также исправляются атомарными state guards и покрыты Java tests. Новая диагностика не нужна для реализации этих конкретных исправлений и создала бы лишний цикл установки/сбора TXT. Если на A1-404 останется воспроизводимый mismatch, event-level correlation можно добавить адресно, без эвристик и без изменения поведения приложения.

Вложение `CELIKOM-A1-Diagnostics-1797234297133.txt` использовано; SHA-256 совпадает с указанным владельцем: `d856a42820d207e0b505268f507d5b8dc4ac7c5a93db1233b2ac726311bbdc5c`.

### Runtime изменения

1. `NativeCurrentSong.State.versionLabel()` теперь отдаёт checking label при `versionStatusRefreshing=true`, не показывая сохранённый NONE/PENDING/APPROVED как свежий результат.
2. `publishSongState()` передаёт `versionStatusRefreshing` в единый JS payload.
3. WebPanel вычисляет effective status: checking во время refresh; обе CTA fail-closed; duplicate panels скрыты до свежего результата. JS дополнительно проверяет effective status == NONE, поэтому stale CTA flags не разблокируют кнопки при PENDING/APPROVED.
4. `setOwnerEpoch()` очищает старый Publisher Track ID, signed-grant proof, обычный presence status, failure и refreshing.
5. `beginVersionStatus`, `setVersionStatusFromPresence`, `setVersionFailureFromPresence` и signed-grant approval проверяют snapshot + expected ownerEpoch атомарно внутри synchronized mutation.
6. Сохранены существующие MediaSession → revision → Publisher Track ID correlation, owner state sequence и единый NativeCurrentSong source. Второй current-song source не создавался.
7. Не добавлялись polling, observers, network requests, permissions или account APIs.

Production runtime изменения ограничены двумя Java-файлами: `NativeCurrentSong.java` и `NativeCelikomWebPanel.java`. Остальные изменения — tests, owner APK packaging contract и документация.

### Подтверждённые CI результаты

| Проверка | Результат |
|---|---:|
| `NativeCurrentSongTest` | 206 PASS |
| A1-392 | 7/7 PASS |
| A1-393 | 8/8 PASS |
| A1-397 | 7/7 PASS |
| A1-394 paired original-first ARM13 | 25/25 resumed samples, 25/25 observations, stable=true, stage_a=PASS |
| Clone-alone differential ARM13 | 25/25 observations, 25/25 resumed observations, stable=true |
| Full x64 private module compile | PASS; private target classes included in APK |
| A1 #170 read-only module compile | PASS |
| Account/diagnostic UI isolated static contract | PASS |

CI run links:

- Paired ARM13 + JVM/Python regression: https://github.com/manufact-test/nomusic/actions/runs/49247031621
- Clone-alone ARM13 (successful retry, attempt 2): https://github.com/manufact-test/nomusic/actions/runs/49246442721
- Full x64 private module compile: https://github.com/manufact-test/nomusic/actions/runs/49246442735
- A1 #170 read-only module compile: https://github.com/manufact-test/nomusic/actions/runs/49246442867
- Account/diagnostic UI isolated contract: https://github.com/manufact-test/nomusic/actions/runs/49246840826

Уточнения:
- Первый clone-alone запуск завершился инфраструктурной ошибкой Android guest boot до установки/теста; повторный запуск успешно загрузил чистый guest и прошёл 25/25.
- Clone-alone verdict `CLONE_ONLY_STABLE_DIFFERENTIAL_NOT_PRODUCT_PASS` ожидаем: это контроль без publisher app, а не product/audio acceptance.
- Paired ARM13 verdict `METRICA_READONLY_NATIVE_MAIN_75S_PASS_NOT_AUDIO`: подтверждает lifecycle/stability gate, не воспроизведение музыки.
- Первый A1-394 прогон до исправления старого static contract завершился failure; контракт обновлён, повторный прогон выше — SUCCESS.
- Node embedded WebPanel suite прошёл в owner build attempts `49251828852` и `49252609069`: `PASS: embedded WebPanel current-song A-B-A/Wave(12), reopen, restart and CTA regression scenarios`.
- Первый owner build attempt `49251828852` остановился до packaging на устаревшем A1-396 static contract, который требовал output version 402. A1-396 static contract исправлен только на уровне ожидаемых owner output version/marker/APK/checklist; Passport/AccountManager runtime assertions не менялись.
- Повторный owner build attempt `49252609069` завершился SUCCESS: Java, Node, Python, packaging, persistent owner signer, ABI, provenance, draft upload и downloaded-back SHA-256 verification прошли.
- Финальная A1-404 APK создана; детали и ссылки приведены в разделе 17.

### Следующий шаг

1. Владелец скачивает единственную A1-404 APK по ссылке из раздела 17.
2. Устанавливает её как UPDATE_EXISTING поверх текущей CELIKOM, без uninstall/clear data/logout.
3. Проходит `A1-404-HONOR50-UI-ACCEPTANCE-PLAN-RU-20261214.txt`.
4. Возвращает PASS/FAIL по каждому пункту. При FAIL исправлять только воспроизводимый current-song UI дефект; не затрагивать отдельную P0 account prompt.
5. Owner acceptance остаётся OPEN до реального PASS на HONOR 50.

### Scope reminder

В истории проекта остаётся отдельная открытая P0 по Android account-access prompt. Она не входит в текущий запрос A1-404 current-song UI. В рамках этой работы не расследовать и не менять Passport/AccountManager, account ownership, Firebase/NAV17, permissions или system grants; отдельная P0 остаётся отдельной задачей и не входит в текущую owner acceptance.


## 17. Финальная A1-404 owner-test APK

### Артефакт

- APK: `CELIKOM-A1-404-CURRENT-SONG-UI-HONOR50-20261214.apk`.
- SHA-256: `b6766b76f079fa68dbc2b817477d99d6a509b4d2750c85ed78cdcb317aae7f11`.
- Size: `71,978,988` bytes.
- Package: `pro.celikom.yandex.nativeclonelab`.
- Version code: `24025542`.
- Install mode: `UPDATE_EXISTING`.
- Owner signer provenance: `PERSISTENT_OWNER_SIGNER`.
- Owner certificate SHA-256: `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- APK source commit: `18b398f991f1c45063c3a344f60556b51e70ed81`.
- Owner build workflow: https://github.com/manufact-test/nomusic/actions/runs/49252609069
- Draft release: https://github.com/manufact-test/nomusic/releases/tag/untagged-11c07f457e0985ef0d92
- Direct APK: https://github.com/manufact-test/nomusic/releases/download/untagged-11c07f457e0985ef0d92/CELIKOM-A1-404-CURRENT-SONG-UI-HONOR50-20261214.apk
- Build provenance: https://github.com/manufact-test/nomusic/releases/download/untagged-11c07f457e0985ef0d92/BUILD-PROVENANCE.json
- SHA256SUMS: https://github.com/manufact-test/nomusic/releases/download/untagged-11c07f457e0985ef0d92/SHA256SUMS.txt
- Owner instructions in release: https://github.com/manufact-test/nomusic/releases/download/untagged-11c07f457e0985ef0d92/README-A1-404-RU.txt

### Проверки артефакта

- Exactly one APK: `single_apk_achieved=true`, `output_count=1`, `single_apk_structural=true`.
- ABI: `NATIVE120_OWN_F_B0_PACKAGED_DEX_METHOD_ABI_PASS_NO_PUBLISHER_PATCH`.
- 16 native libraries, 16 verified publisher source splits, all signed loader ABIs page-aligned.
- Owner signer verified and matches pinned certificate.
- Package and source version code verified.
- Provenance source_commit and android_code_head match owner build commit.
- APK downloaded back from Draft and SHA-256 rechecked: PASS.
- Release `draft=true`, `product_release=false`; exactly one APK asset.
- Build verdict: `OWNER_PACKAGE_ONLY_BUILD_READY_NOT_RUNTIME_TESTED`.

### Важное ограничение

Это подписанная owner-test APK, подготовленная для проверки на HONOR 50. CI не устанавливал её на телефон: `native_runtime_tested=false`, `audio_tested=false`, `owner_phone_touched=false`. Это ожидаемо и не является PASS на устройстве. Не объявлять задачу принятой до реального owner PASS.


## 18. Фактический owner retest A1-404 и новая диагностика (14.12.2026)

### 18.1 Результат владельца

Владелец установил и проверил A1-404 на HONOR 50 и сообщил:

- «Моя волна»: во время наблюдения статус работал стабильно, неправильных состояний не замечено.
- Название и исполнитель обычно определяются правильно; текущая жалоба относится главным образом к нижнему статусу наличия версии CELIKOM.
- Собственные песни: примерно в половине наблюдений показывается, что версия CELIKOM уже есть; в других случаях показывается неопределённое/неуспешное состояние определения песни.
- Кнопки «Загрузить» и «Предложить» по наблюдению владельца ведут себя безопаснее текста: при неопределённом состоянии остаются заблокированными. Владелец не сообщил о ложном разрешении действий.
- После последовательного прослушивания нескольких собственных песен состояние иногда стабилизируется и начинает отображаться правильно.
- Переход «Моя волна» → собственная песня может снова сопровождаться задержкой.
- В отдельных случаях музыка уже играет около двух секунд, а статус ещё меняется; иногда итоговое состояние появляется только примерно через десять секунд.

Это означает: A1-404 устранила технически подтверждённое противоречие refreshing label/CTA на уровне source/tests, но фактическое owner acceptance остаётся PARTIAL / NOT ACCEPTED из-за задержки и нестабильного появления статуса собственных песен. Не отмечать всю ручную матрицу PASS: владелец сообщил только наблюдения выше.

### 18.2 Новое диагностическое вложение

- File: CELIKOM-A1-Diagnostics-1797242061490.txt
- Size: 297,224 bytes.
- Lines: 3,185.
- SHA-256: 1919a5541774d7da3e269e88d56b477fc50b2181d2fa9824970b8bbe44af4392
- Вложение прочитано полностью; повторно просить владельца отправлять этот же файл не нужно.
- В самом TXT указан diagnostic build marker MAINLINE_1_COMPREHENSIVE_READONLY_AUDIT_20261210 и APP_INSTALL_WINDOW=INSTALLED_WITHIN_5_MIN. Сам TXT не содержит однозначного A1-404 source commit/version-code receipt, поэтому его происхождение от конкретной APK не доказывается только внутренними полями TXT; владелец сообщил, что тестировал A1-404.

### 18.3 Подтверждённые счётчики нового TXT

- CUSTOMER_CURRENT_SONG: 221 события — 210 IDENTITY/EXACT_TRACK_ID, 10 IDENTITY/UNKNOWN, 1 ACTIVE_MEDIASESSION/OBSERVER_READY.
- CUSTOMER_VERSION_STATUS: 20 успешных PRESENCE_OK — 14 NONE и 6 APPROVED. В этом файле не зафиксированы PENDING и PRESENCE_FAILURE.
- AUDIO_FCK_REQUEST: 15 FILE_INFO_API/TRACK_ID_RECORDED.
- MAINLINE_PLAYBACK_TRACE: 15 correlation groups; 15 TRACK_ID_CAPTURED и 12 TRACK_ID_BOUND_TO_CURRENT_REVISION. Три захвата не показаны как bound.
- MAINLINE_DIAGNOSTIC_SESSION_QUALITY: prefix 32,674 bytes, tail 118,143 bytes, total input 150,817 bytes, cap 262,144 bytes, dropped bytes/events = 0, truncated events = 0.
- DIAGNOSTIC_EXPORT_QUALITY для MAIN: write failures = 0, context missing = 0, context pending = 0.

Важно: 12/15 FileInfo bindings не доказывают, что три остальных запроса относятся к текущим песням: это могут быть prefetch/другие контексты. Без связи с MediaSession revision и ownerEpoch считать их ошибками нельзя.

### 18.4 Что эта диагностика не доказывает

В TXT по-прежнему отсутствует event-level связь между:
- текущим MediaSession song identity;
- Publisher Track ID, который был captured/bound;
- revision, ownerEpoch и stateSequence;
- решением refreshCustomerSongStatus;
- моментом постановки presence request в очередь;
- началом/окончанием сетевого запроса и его результатом;
- результатом применения или stale-drop callback;
- payload, отправленным NativeCelikomWebPanel, и фактически отрисованным JS state.

CUSTOMER_VERSION_STATUS содержит только успешные итоговые статусы; нет presence request start, request sequence и latency. MAINLINE_PLAYBACK_TRACE seq — это sequence аудио/FileInfo correlation, а не NativeCurrentSong.stateSequence.

AUDIO_FCK_RESPONSE_JOIN, CUSTOMER_NATIVE_ORIGINAL_SOURCE/LATE_SOURCE_TRACK_ID, ORIGINAL_SOURCE_JOIN и A1_SOURCE_PROBE относятся к отдельному MAINLINE audio/source audit. В частности, NO_CURRENT_SOURCE, NO_CREATOR_KEY_MATCH и CURRENT_READ_NO_EXACT_SETTER нельзя автоматически трактовать как ошибку current-song UI или Publisher Track ID binding. Не использовать эти события как основание менять audio pipeline.

### 18.5 Source-level finding — вероятный источник задержки, пока не доказанный

В APK source commit 18b398f991f1c45063c3a344f60556b51e70ed81 проверены:

- ExitCallsiteWitness.rememberFileInfoRequestTrackId()
- ExitCallsiteWitness.bindPendingFileInfoRequestTrackId()
- ExitCallsiteWitness.publishCurrentCustomerMediaSession()
- NativeCurrentSong.PublisherFileInfoRevisionCorrelation
- ExitCallsiteWitness.refreshCustomerSongStatus()
- NativeOwnerControlPlane.customerGet(), customerReply(), access() и request()
- NativeCelikomWebPanel.songObserver, publishSongState() и send()

Важная асимметрия существующей точной корреляции:

1. rememberFileInfoRequestTrackId() записывает request через overload по умолчанию, то есть prefetchProven=false. Комментарий прямо говорит, что на этом proxy boundary нет точного доказательства next-song prefetch.
2. bindPendingFileInfoRequestTrackId() сначала пробует claimForNextMetadata(), затем claimForCurrentMetadata().
3. claimForNextMetadata() принимает только prefetchProven=true и дополнительно требует точные sequence/previous Publisher ID проверки.
4. claimForCurrentMetadata() требует точное совпадение metadataSequence/current revision либо уже известного того же Publisher Track ID.

Поэтому FileInfo request, захваченный до callback новой metadata, не должен автоматически становиться Publisher Track ID следующей песни. Это fail-closed решение защищает от смешивания песен, но потенциально может заставить UI ждать следующего точного current-metadata FileInfo request. Это гипотеза о задержке, а не доказанная причина конкретных десятисекундных эпизодов. Нельзя просто выставить prefetchProven=true или ослабить sequence guards.

Дополнительные измеряемые гипотезы:

- customerNetwork — общий fixed thread pool на два потока; status query может ждать очередь или token refresh.
- access() при необходимости выполняет auth/refresh до presence query.
- request() задаёт connect timeout 3000 ms и read timeout 3500 ms.
- customerReply() возвращает результат через main Handler.
- WebPanel использует несколько переходов через ui.post и evaluateJavascript; при изменении stateSequence publication может повторно ставиться в очередь.

Ни одна из этих гипотез не должна становиться runtime fix без измерения.

### 18.6 Решение по A1-405

Для следующего этапа нужна отдельная узкая privacy-safe diagnostic instrumentation и PRIVATE DIAGNOSTIC APK. Это обосновано: пользователь сообщает задержку до ~10 секунд, а текущий TXT не связывает song revision → Publisher ID → presence request → UI payload.

Новый diagnostic build должен использовать только уже существующие call sites/callbacks. Не добавлять polling, новый MediaSession observer, network request, endpoint, permission или новый current-song source.

Минимально измерить:
- metadata snapshot/revision event;
- FileInfo request capture и bind attempt/result с finite reason code;
- pseudonymous MediaSession ID digest и Publisher Track ID digest;
- revision, ownerEpoch, stateSequence, metadata callback sequence;
- presence refresh decision: no session / no exact Publisher ID / in-flight dedupe / verified cache hit / request started;
- customerNetwork queue-enter, worker-start, access/token-refresh duration, HTTP request duration, main callback;
- presence response applied или stale-dropped с точной причиной;
- WebPanel payload enqueue/evaluateJavascript completion и, если возможно без нового observer, JS render acknowledgement для того же stateSequence.

Raw MediaSession IDs, Publisher Track IDs, titles, artists, email, account identifiers, access/refresh tokens, credentials, request URL query, response body и audio bytes в TXT не писать. Для идентификаторов использовать ephemeral per-process salted digest, чтобы значения можно было сопоставить только внутри одного export. Числовые revision/epoch/sequence допустимы.

Существующий DiagnosticSessionBuffer имеет cap 256 KiB (32 KiB prefix + 224 KiB tail); в новом TXT tail не был отброшен. Новые события должны быть компактными, bounded и добавляться только при реальных переходах/ответах, не на каждый аудиофрейм. Проверить redaction и отсутствие dropped/truncated events.

### 18.7 Обязательные запреты для A1-405

- Не менять MAINLINE-1 и frozen audio baseline 3be79daffb46944b3a8fa7dd3f6cc72e7b61e261.
- Не менять Cipher/decoder/AudioTrack, Start/Stop/Restore, FileInfo response patcher, audio source/renderer/creator join.
- Не ослаблять MediaSession → revision → Publisher Track ID exact correlation.
- Не связывать ID по title/artist, времени, порядку callback или предположению о следующей песне.
- Не включать prefetchProven без доказанного точного callsite provenance и отдельного теста.
- Не создавать второй current-song source.
- Не добавлять polling, observer, endpoint, network request или permission.
- Не менять Passport/AccountManager, Firebase/NAV17, account prompts, package/signing identity, backend/payment и unrelated UI.
- Не публиковать product release.

### 18.8 Переход к следующему чату

Полное ТЗ, план owner diagnostic test и первое сообщение для следующего чата находятся в:
- A1-405-CURRENT-SONG-STATUS-LATENCY-SPEC-20261214.md
- A1-405-HONOR50-DIAGNOSTIC-TEST-PLAN-RU-20261214.txt
- A1-405-CURRENT-STATE-AND-EXECUTION-HANDOFF-20261214.md
- A1-405-FIRST-MESSAGE-FOR-NEXT-CHAT-20261214.md

A1-404 owner acceptance остаётся OPEN / NOT ACCEPTED до исправления задержки и повторного фактического PASS на HONOR 50.
