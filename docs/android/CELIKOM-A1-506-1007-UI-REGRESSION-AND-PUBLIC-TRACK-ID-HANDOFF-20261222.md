# CELIKOM A1-506 — восстановить UI/status по CELIKOM 100.2 и передавать правильный публичный Yandex Track ID

Дата: 22.12.2026  
Репозиторий: manufact-test/nomusic  
Рабочая ветка: только main  
Статус: CELIKOM 100.8 / 24025636 подписана, одобрена владельцем и опубликована в Public Stable; ожидается реальная OTA-приёмка на HONOR 50.

## 1. Задача владельца — точная формулировка

В CELIKOM 100.7/100.8 владелец наблюдает регрессию UI/status. По прямому уточнению владельца эталон поведения кнопок и поиска — **CELIKOM 100.2 / versionCode 24025630 / merge commit `8b5f42e511df79c76ae6a33ea94d54d17fd93b5b`**. В 100.2 видны Start/Stop, Upload («Загрузить версию») и Suggest («Предложить песню»); кнопки «Вернуть оригинал» в DOM нет. Восстановить именно это состояние и поиск/определение текущей песни, не делая полного отката.

Отдельно нужно гарантировать, что в запрос предложения/админку уходит настоящий публичный Yandex Track ID текущей песни. Короткий внутренний MediaSession ID, в частности 93, никогда не должен становиться public Track ID, ссылкой /track/93 или полем track_id.

Это одна узкая задача с двумя результатами:
1. Статус и доступность действий должны описывать одну и ту же текущую песню и одну и ту же подтверждённую идентичность.
2. Admin request получает только правильный публичный Yandex Track ID.

## 2. Зафиксированное состояние репозитория и релиза

- Public Stable: CELIKOM 100.8 / Android versionCode 24025636 (owner-approved and live since 22.12.2026).
- Подписанный APK SHA-256: `ab14ee520c002341129b7c2aff70c3c22e670a813f77a5282adefbc605d0254e`; размер 72,540,198 bytes; owner signer сохранён; `UPDATE_EXISTING`.
- Build 100.8: [51150593967](https://github.com/manufact-test/nomusic/actions/runs/51150593967) SUCCESS; exact artifact verification: [51152348121](https://github.com/manufact-test/nomusic/actions/runs/51152348121) SUCCESS; root owner-private receipt/HTTPS: [51154537255](https://github.com/manufact-test/nomusic/actions/runs/51154537255) SUCCESS; owner approval: [51155598770](https://github.com/manufact-test/nomusic/actions/runs/51155598770) SUCCESS; final Floki publication + independent HTTPS: [51157809475](https://github.com/manufact-test/nomusic/actions/runs/51157809475) SUCCESS.
- Source fix commit: `b50cfc268de6434764644d7cf6cbb447c47385d9`. Main signing workflow version-config commits: builder `f9b60b9e7b1e3dfdb2abbe869699ad49dcded89f`, prebuild gate `ac03397dbc21a680c1bca3ffc9eefedbb41b9f6e`, owner workflow `a337bc511ee0b2555d0ae756d32f072a70accd1f`.
- Кодовая основа опубликованной 100.7: c87fea3401260a3cfb1faf58277357d4d6d056bc. Важное изменение этого commit — «keep FileInfo UI ID for current song lifetime».
- 100.7 / 24025635 — предыдущая стабильная версия. 100.8 / 24025636 уже опубликована; дальнейший шаг — штатная OTA `24025635 → 24025636` на HONOR 50. Не устанавливать APK вручную и не удалять приложение.

### Важное различие версий и эталонов

Эталон, прямо указанный владельцем в текущем чате: **CELIKOM 100.2 / versionCode 24025630 / merge commit `8b5f42e511df79c76ae6a33ea94d54d17fd93b5b`**. Именно его `ORIGINAL_HTML` использовать как точный UI baseline. Commit `5ea0544` / source state 24025565 больше не использовать как эталон кнопок. Не делать полный rollback 100.8 или всего проекта.

## 3. Диагностика: что известно и чего она не доказывает

Владелец передал CELIKOM-A1-Diagnostics-1797956381682.txt. Внутренний build marker в этом файле — V24025634, то есть 100.6, а не 100.7. Поэтому этот TXT полезен для понимания FileInfo/MediaItem проблемы, но его нельзя выдавать за свежую runtime-диагностику 100.7.

Подтверждённые счётчики из этого TXT:
- AUDIO_FCK_REQUEST / TRACK_ID_RECORDED — 10.
- FILEINFO_MEDIAITEM_FRAME / NO_EXACT_PRODUCER_WITNESS — 10 из 10 FileInfo captures.
- MEDIAITEM_SESSION_PRODUCER / WITNESS_STORED_WEAK — 11.
- MEDIAITEM_SESSION_PRODUCER / OBSERVER_READY — присутствует.
- EXACT_CURRENT_SOURCE_HANDOFF — 0.
- FILEINFO_BIND завершается STRICT_JOIN_UNAVAILABLE или STRICT_JOIN_STALE; MATCH не доказан.
- AUDIO_FCK_RETROFIT_CALL_HOOK / NO_MATCHING_METHOD — 10.
- AUDIO_FCK_PARSE_RESPONSE_HOOK / NO_MATCHING_METHOD — 10.

Вывод: FileInfo request и его Track ID перехватываются, но эта диагностика не доказывает, что ID относится именно к выбранной песне. Слабое свидетельство MediaItem не равно доказательству текущего renderer source. Не ослаблять strict join и не пытаться угадать связь по времени, title, artist, duration или порядку запросов.

## 4. Наиболее вероятная причина регрессии 100.7 — проверяемая гипотеза по source diff

В source commit c87fea3401260a3cfb1faf58277357d4d6d056bc изменён механизм UI FileInfo candidate в NativeCurrentSong.java:

- Из UiActionCandidate удалено capturedAtMs.
- purgeUiActionCandidatesLocked() больше не проверяет возраст кандидата и удаляет его только после потери WeakReference MediaSession.
- recordUiActionCandidate() больше не проверяет age относительно REQUEST_TTL_MS.
- uiActionPublicTrackIdForRevision() больше не проверяет TTL.
- NativeCurrentSongTest специально изменён так, чтобы request с capturedAtMs на час старше текущего времени всё равно оставлял UI public ID.

То есть FileInfo ID, который был допущен как UI candidate, теперь может жить всё время жизни MediaSession. При этом request.prefetchProven == false означает только «prefetch не доказан», а не «доказано, что это ID текущего трека». Диагностика 100.6 дополнительно показывает, что точный producer MediaItem witness не был получен ни для одного из 10 запросов.

Дальше возникает рассогласование двух путей:

1. NativeCurrentSong.State.uiActionPublicTrackId() возвращает не только строго связанный publisherTrackId и canonical metadataPublisherTrackId, но и PublisherFileInfoRevisionCorrelation.uiActionPublicTrackIdForRevision().
2. NativeCelikomWebPanel.publisherTrackIdForState() использует именно state.uiActionPublicTrackId().
3. windowVersionStatus() использует полученный таким способом ID и может применить selectedVersionStatus(), в том числе положительный signed-grant status.
4. При этом State.canSuggest()/canUpload() опираются на State.publicTrackId()/hasPublisherIdentity(), а не на uiActionPublicTrackId. canSuggestWindow() дополнительно требует publisher match и остальные native eligibility gates.

Таким образом, UI может показать «доступна для подмены» по долгоживущему FileInfo candidate, но кнопки остаются выключенными, потому что строгая идентичность/допуск действия не подтверждены. Это хорошо согласуется с наблюдаемым владельцем поведением.

Это source-level причина, которую следующий чат обязан доказать регрессионным тестом и, если доступна, свежей диагностикой 100.7. Не объявлять гипотезу подтверждённой runtime-фактом до теста.

## 5. Точные файлы и методы

### A. Главная причина — долгоживущий UI FileInfo candidate

Файл: android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/NativeCurrentSong.java

Проверить и исправить:
- PublisherFileInfoRevisionCorrelation.UiActionCandidate.
- purgeUiActionCandidatesLocked().
- recordUiActionCandidate().
- uiActionPublicTrackIdForRevision().
- Request.attachMediaItemWitness().
- State.uiActionPublicTrackId().
- State.publicTrackId(), hasPublisherIdentity(), canSuggest(), canUpload().
- Metadata.from().

Требование: непроверенный FileInfo candidate не должен авторизовать видимый статус, Suggest, Upload или admin request. Кандидат нельзя хранить бесконечно только потому, что MediaSession ещё жив. Предпочтительное условие допуска — доказанная привязка к точному текущему source/revision; TTL сам по себе не доказывает идентичность. Если exact source proof отсутствует, candidate остаётся unbound и не становится действующим public ID.

### B. Native status и действия в окне

Файл: android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/NativeCelikomWebPanel.java

Проверить:
- publisherTrackIdForState().
- publisherForAction().
- windowVersionStatus().
- canSuggestWindow().
- canUploadWindow().
- ORIGINAL_HTML.

Сверить с деревом 100.2. Текущий `State.publicTrackId()` допускает два source-derived варианта: точный Publisher ID текущей ревизии или canonical public ID из Media URI той же песни. Оба проходят `NativeYandexTrackLink.publicTrackId()`. Не использовать unbound FileInfo UI candidates. Status и CTA должны использовать одну и ту же текущую публичную идентичность.

Сохранить текущую защиту public ID в publisherForAction(): результат обязан проходить NativeYandexTrackLink.publicTrackId()/isPublicTrackId(). Не возвращать старую небезопасную отправку короткого numeric ID.

### C. Metadata status и fallback

Файл: android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/NativeWindowSongPresence.java

Проверить:
- publisherForStatus().
- matchesPublisher().
- applyMetadata().
- applyExact().
- currentTrackFallbackId и его жизненный цикл, если поле будет возвращено.

В 100.2 существовал raw `currentTrackFallbackId` после `NOT_INDEXED`. Его нельзя переносить буквально: `songId` может быть внутренним MediaSession ID, в частности `93` (а также другие числовые MediaSession значения без доказательства происхождения). Не восстанавливать raw fallback и не считать формат/длину числа доказательством публичной идентичности. Поиск остаётся через metadata resolver; точный ID-запрос разрешён только с source-derived Publisher ID или canonical public ID из Media URI. `93` никогда не отправлять.

При отсутствии публичного ID metadata NOT_INDEXED может отображаться как «Версия песни CELIKOM ещё не загружена», но не должен создавать фиктивную ссылку, status match или action ID. Сохранить current public-ID guard в matchesPublisher().

### D. Реальная передача ID в admin/API

Файлы:
- android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/NativeYandexTrackLink.java
- android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/NativeOwnerControlPlane.java

NativeCurrentSong.Metadata.from() уже разделяет:
- Metadata.id — внутренний ID для pinning текущего MediaSession snapshot;
- metadataPublisherTrackId — canonical public ID, извлечённый из проверенного Yandex URI.

Сохранить это разделение. Если mediaId равен 93, а mediaUri содержит canonical длинный Yandex Track ID, внутренний snapshot остаётся 93, а public ID берётся отдельно из canonical URI. При конфликте двух canonical public URI IDs — fail closed.

NativeOwnerControlPlane.requestTrack() уже вызывает NativeYandexTrackLink.publicTrackId(input), затем отправляет это значение в multipart поле track_id на /api/v1/track-requests. Сохранить серверный контракт и эту валидацию. Исправлять источник input, а не менять серверный endpoint/форму. Не передавать raw MediaSession ID в requestTrack().

### E. Восстановление панели

В `ORIGINAL_HTML` CELIKOM 100.2 кнопки «Вернуть оригинал» **нет**. После `primary-actions` расположен `mode-note`, затем Upload, затем Suggest. Текущий `ORIGINAL_HTML` и `NATIVE_JS` должны совпадать с 100.2 побайтно после декодирования Java string: нет ни Restore-кнопки, ни её WebView click handler. Оставить только две существующие кнопки Upload и Suggest; не менять их формы/обработчики.

## 6. План исправления — выполнять по порядку

### Этап 1. Зафиксировать точный diff до правок

1. Проверить чистоту main и актуальный HEAD. Зафиксировать текущие SHAs.
2. Скачать/сравнить целевые файлы между деревом CELIKOM 100.2 (`8b5f42e511df79c76ae6a33ea94d54d17fd93b5b`) и текущим `main`.
3. Отдельно разобрать commit c87fea3: TTL removal, долгоживущий UiActionCandidate и тест с часовой давностью.
4. Составить список точечных изменений. До этого не менять код и не делать rollback.

### Этап 2. Исправить рассогласование status/actions

1. Видимый статус должен использовать только идентичность, подтверждённую для текущей песни: strict publisher ID или canonical metadataPublisherTrackId; status-only metadata resolver может сообщать NONE/NOT_INDEXED без выдумывания public ID.
2. Убрать использование unbound uiActionPublicTrackId как источника статуса/APPROVED. Если UI candidate сохраняется для другого узкого сценария, он обязан быть привязан к exact current source и иметь ограниченный жизненный цикл; отсутствие доказательства не должно давать положительный статус.
3. Сверить `windowVersionStatus()` с 100.2; не показывать положительный статус без source-derived public ID текущей песни.
4. Сохранить строгие условия canSuggestWindow()/canUploadWindow(): current revision, owner epoch, signed-in session, verified public ID, publisher match, правильный status, отсутствие stale/conflict.
5. Удалить Restore из DOM. Проверить, что Start/Stop, Upload и Suggest остались на местах 100.2.
6. Сохранить metadata search и exact-ID lookup по source-derived public ID. Raw `songId` fallback не возвращать; значение 93 не должно отправляться в status endpoint.

### Этап 3. Исправить ID для admin

1. Сначала использовать canonical public ID из Metadata.from() / mediaUri, если он присутствует и не конфликтует.
2. Иначе использовать только уже существующий exact source-bound Publisher Track ID, привязанный к той же текущей ревизии и owner epoch.
3. Не использовать unbound FileInfo UI candidate, соседний/prefetch ID, title/duration matching, таймер или порядок запросов.
4. Перед requestTrack() повторно проверить, что pinned snapshot всё ещё текущий, а ID проходит publicTrackId().
5. Если точного public ID нет, fail closed: не отправлять предложение и не создавать /track/93. Сохранить title/artist текущей песни в UI.
6. Не менять FileInfo network/proxy/Retrofit/OkHttp implementation, серверный API, admin schema или moderation flow в рамках этой задачи. Strict join не ослаблять.

### Этап 4. Тесты до сборки

Обязательные регрессии:

- FileInfo candidate старше REQUEST_TTL_MS не должен автоматически оставаться действующим public ID.
- request с prefetchProven=false, но без exact MediaItem/current-source witness, не должен менять статус текущей песни и не должен авторизовать admin action.
- A → B → A, быстрый Next и My Wave: ID/status старой песни не переносится на новую.
- Один и тот же MediaSession, новая metadata revision: предыдущий candidate инвалидируется.
- Внутренний ID 93 остаётся snapshot ID, но publicTrackId(93) == null; ни API, ни URL, ни notification action не получают 93.
- Canonical mediaUri с длинным публичным Yandex ID остаётся доступным для правильной текущей песни.
- Конфликтующие canonical IDs и stale owner epoch/revision дают fail closed.
- NOT_INDEXED без public ID показывает отсутствие версии, не APPROVED; никаких запросов к endpoint с 93.
- Реальный APPROVED/PENDING/NONE от точной текущей public identity отображается правильно.
- UI не может показывать «доступна для подмены», если Suggest/Upload выключены из-за отсутствия подтверждённой identity. Status и CTA должны иметь один согласованный источник.
- Suggest и Upload включаются только при выполнении всех прежних eligibility predicates; Upload дополнительно соблюдает duration/file constraints.
- В DOM нет кнопки «Вернуть оригинал». Есть Start/Stop, Upload и Suggest в порядке 100.2.
- NativeOwnerControlPlane отправляет точный canonical public ID в multipart track_id; внутренний 93 отклоняется.
- Проверить поздний callback старой песни, конфликт IDs, смену owner epoch и logout.

Основные test files:
- android/native-yandex-hooklab/tests/src/pro/celikom/a1exitwitness/NativeCurrentSongTest.java
- android/native-yandex-hooklab/tests/src/pro/celikom/a1exitwitness/NativeWindowSongPresenceTest.java
- android/native-yandex-hooklab/exit-callsite-witness-module/tests/webpanel-current-song.test.mjs
- android/native-yandex-hooklab/ci/test_a1_392_fileinfo_publisher_id_status_buttons.py
- связанные PublisherFileInfoRevisionJoin / A1-405 / A1-481 tests.

Запустить полный Android source-only gate, JVM tests, embedded WebView JS tests и Java compile. Не считать простой compile достаточным доказательством. Тест должен воспроизводить именно комбинацию «положительный статус + выключенные кнопки» на двух соседних песнях.

## 7. Что категорически не менять

- Audio core, MAINLINE-1, Exo/Media3 playback, decoder, PCM, source switching, audio grants и timing.
- Start/Stop implementation, My Wave, MediaSession selection и работу оригинального Yandex player.
- FileInfo network/proxy hooks, Retrofit/OkHttp response hooks и strict join — не переписывать в этой задаче.
- Сервер, admin panel, endpoint/schema/moderation, аккаунты, сайт.
- Android Update Center/OTA, Windows pipeline.
- MAIN/GOLD 24025620.
- Package, signer, namespace и install mode UPDATE_EXISTING.
- Не делать полный rollback 100.7 и не копировать целиком старый ORIGINAL_HTML/CSS.
- Не выдавать 100.6 diagnostic за свежую диагностику 100.7.

## 8. Правильный путь в main и выпуск

1. Работа только в актуальном main. Не продолжать старые feature branches и не оживлять закрытые PR #158/#165 ради обхода Main.
2. Сначала код + tests + source-only checks. Показать точный diff и результаты.
3. Следующий versionCode при отсутствии нового релиза — 24025636 / CELIKOM 100.8. Проверить ledger и workflow selectors перед сборкой.
4. Владелец запускает штатный Main signing flow здесь: https://github.com/manufact-test/nomusic/actions/workflows/android-a1-497-owner-private.yml . В GitHub Actions выбрать branch `main` → `Run workflow`. Workflow уже настроен на 24025636 / 100.8. Это private signed build; APK вручную не скачивать и не устанавливать.
5. Использовать существующие workflow:
   - .github/workflows/android-a1-497-owner-private.yml — owner candidate build from main;
   - .github/workflows/android-a1-497-owner-stage.yml — exact isolated staging;
   - .github/workflows/android-a1-497-floki-owner.yml — owner artifact delivery/staging;
   - .github/workflows/android-a1-497-protected-promotion.yml — protected approval in android-stable-production.
6. После owner approval — Floki root publication, independent HTTPS verification of stable manifest + immutable APK + generic APK, exact signer/source/SHA/size. После публикации вернуть одноразовый maintenance request в safe no-op и проверить no-op run.
7. Только затем владелец обновляет существующий HONOR 50 через CELIKOM → Обновления → Проверить обновления → Скачать и установить. Никакого ручного APK, uninstall или очистки данных.
8. После OTA проверить версию, вход/данные, две кнопки Upload/Suggest, определение подряд идущих треков, My Wave, треки с/без CELIKOM version и правильный ID в admin. Кнопки Restore быть не должно.
9. Закрывать задачу только после подтверждения владельца и анализа свежей диагностики. Зелёная CI/Floki публикация сама по себе не подтверждает runtime.

## 9. Итог реализации и следующий шаг — 22.12.2026

### Реализация в main

Source commit: `b50cfc268de6434764644d7cf6cbb447c47385d9`.

- `NativeCurrentSong`: удалено хранилище unbound UI FileInfo candidates и их promotion в public ID. `uiActionPublicTrackId()` оставлен только как compatibility alias к `publicTrackId()`. `publicTrackIdForUi()` принимает один source-derived ID, без списка fallback candidates.
- `NativeCelikomWebPanel`: public ID для Suggest/Upload/admin и WebView берётся только из `State.publicTrackId()` — strict source-bound Publisher ID или canonical Yandex Media URI ID. Metadata resolver ID не используется как action ID и не передаётся в JS как публичный Track ID.
- Metadata-only `APPROVED/PENDING` без source-bound public ID отображается как `UNKNOWN`; metadata `NOT_INDEXED` может показывать `NONE`. Signed approval сохраняется только при точном ID + текущих revision/owner epoch.
- `NativeCelikomNotification`: notification action/link использует только exact source-derived ID; metadata status lookup больше не подставляется как fallback.
- Удалены лишняя кнопка Restore и добавленный для неё WebView click handler: `ORIGINAL_HTML` и `NATIVE_JS` текущего `main` теперь точно совпадают с соответствующими константами CELIKOM 100.2. Оставлены Upload и Suggest. Java `case restore` остаётся как в 100.2, но видимого DOM/JS пути к нему нет.
- Strict FileInfo/MediaItem join, request TTL, FileInfo network hooks, audio core, Start/Stop, My Wave, сервер, OTA и Windows не менялись.

### Проверки после восстановления 100.2 UI

- Workflow [51165738660](https://github.com/manufact-test/nomusic/actions/runs/51165738660): A1-392 UI/source-bound contract **PASS**; pure-Java `NativeYandexTrackLinkTest`, `NativeCurrentSongTest`, `NativeWindowSongPresenceTest` **PASS**; embedded WebPanel JS / Suggest / Upload **PASS**.
- Отдельная полная Android Gradle compile попытка [51165420484](https://github.com/manufact-test/nomusic/actions/runs/51165420484) **FAILED** на двух ссылках в неизменённом `ExitCallsiteWitness.java:6168-6169`: отсутствует `PrivateMediaItemSessionProducerTarget`. Сам source-regression workflow [51165738660](https://github.com/manufact-test/nomusic/actions/runs/51165738660) **SUCCESS**: A1-392, три JVM suite и WebPanel JS прошли. До устранения compile blocker нельзя собирать APK.
- APK не собиралась и не публиковалась. Owner-private workflow после изменений оставил `build-and-deliver` **SKIPPED**.
- Декодированный `ORIGINAL_HTML` текущего main **побайтно совпадает с CELIKOM 100.2**: Start, Stop, Upload, Suggest; Restore отсутствует.
- Metadata search и canonical public ID из Media URI сохранены. Raw MediaSession fallback из 100.2 не возвращён, поскольку без source proof он может превратить внутренний числовой ID в публичный; `93` остаётся внутренним. Unbound FileInfo candidates не используются.
- Изменённый продуктовый участок — только HTML панели и gate/тесты его UI; аудиоядро, FileInfo network/strict join, сервер/admin, OTA implementation, Windows и MAIN/GOLD не менялись.

### Текущее состояние после публикации — 22.12.2026

- **Public Stable: CELIKOM 100.8 / versionCode 24025636** уже опубликована. В ней была лишняя кнопка Restore; не считать её правильным финальным UI и не устанавливать как целевую версию. Source correction находится в `main`; следующая монотонная версия ожидается 100.9 / 24025637 после проверки version ledger.
- APK SHA-256: `ab14ee520c002341129b7c2aff70c3c22e670a813f77a5282adefbc605d0254e`; размер **72,540,198 bytes**; package `pro.celikom.yandex.nativeclonelab`; signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`; `UPDATE_EXISTING`.
- Stable feed: https://celikom.com/updates/android/a1-stable.json
- Immutable APK: https://celikom.com/releases/android/a1/24025636-ab14ee520c002341129b7c2aff70c3c22e670a813f77a5282adefbc605d0254e.apk
- Generic APK: https://celikom.com/downloads/android/CELIKOM-Android-stable.apk
- Закрытая ручная owner APK route без Basic auth продолжает возвращать **401**. Periodic root importer timer после публикации повторно включён.
- Одноразовый Floki maintenance request восстановлен в безопасный no-op и проверен: [51158450927](https://github.com/manufact-test/nomusic/actions/runs/51158450927) SUCCESS. Последующая private validation [51158417834](https://github.com/manufact-test/nomusic/actions/runs/51158417834) SUCCESS; `build-and-deliver` SKIPPED (повторной APK-сборки не было).
- **Не завершено:** source CI correction, новый подписанный 100.9 / 24025637, публикация и OTA на HONOR 50. Не запускать повторный билд 100.8 / 24025636.

### Следующий шаг владельца

1. Пока не устанавливать 100.8 / 24025636, если она ещё не установлена.
2. Дождаться source CI и подготовки новой версии 100.9 / 24025637. Если 100.8 уже установлена, не удалять приложение и не очищать данные — дождаться штатного OTA 100.9.
3. После выпуска 100.9 проверить вход/данные, поиск песен, Suggest/Upload, последовательные треки, My Wave и публичный Track ID в admin. Прислать свежую диагностику.

**Статус задачи: SOURCE CORRECTION IN PROGRESS / 100.8 MUST NOT BE TREATED AS FINAL UI.** 100.9 не собирать и не публиковать до успешных source-only/JVM/JS/Android compile checks.
