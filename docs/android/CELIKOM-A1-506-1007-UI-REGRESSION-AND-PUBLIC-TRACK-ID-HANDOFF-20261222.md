# CELIKOM A1-506 — восстановить UI/status по CELIKOM 100.2 и передавать правильный публичный Yandex Track ID


> **ВАЖНО: ИСТОРИЧЕСКИЙ ДОКУМЕНТ.** Более широкая формулировка ниже, в которой публичный ID был объединён с общими статусами и доступностью действий, **заменена** точным разделением ID-A/ID-B в [A1-508](CELIKOM-A1-508-SECONDARY-PUBLIC-TRACK-ID-RESEARCH-AND-HANDOFF-20261223.md).
>
> Текущий объём: ID-A и вся существующая логика определения песни, общих статусов, «найдено/не найдено» и видимости/доступности кнопок остаются нетронутыми. ID-B — отдельный дополнительный публичный Yandex Track ID только для административной идентификации и зелёного внутреннего состояния двух кнопок («уже предложена» / «уже загружена»). Он не управляет общими статусами, поиском песни или доступностью кнопок. Сначала исследование, никакого кода до согласования; админка — последний этап.

Дата: 22.12.2026  
Репозиторий: manufact-test/nomusic  
Рабочая ветка: только main  
Статус на 23.12.2026: **CELIKOM 100.9 / 24025637 опубликована** через protected approval и Floki root; реальная OTA и диагностика HONOR 50 ожидаются. См. свежий handoff ниже.

## 0. АКТУАЛЬНО: 100.9 опубликована, работа с диагностикой впереди

**Текущая инструкция:** [`CELIKOM-A1-506-1009-PUBLISHED-OTA-AND-NEXT-RELEASE-HANDOFF-20261223.md`](CELIKOM-A1-506-1009-PUBLISHED-OTA-AND-NEXT-RELEASE-HANDOFF-20261223.md). Более старые блоки ниже — история, даже если в их заголовках есть LATEST/CURRENT.

- **Public Stable: CELIKOM 100.9 / Android versionCode `24025637`**. Подписанный APK из `main`: build [51172883143](https://github.com/manufact-test/nomusic/actions/runs/51172883143), source `64cc5fe4ddd76fa0c114756efdc78d6f1ab95464`, SHA-256 `2a6d3420c6550983b5692f8e44c09dbb229159c9990a905af3e58a9bdb629a4d`, размер **72 540 198 байт**; owner signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`, `UPDATE_EXISTING`.
- Independent verification [51174581790](https://github.com/manufact-test/nomusic/actions/runs/51174581790) PASS; isolated Floki stage [51174817864](https://github.com/manufact-test/nomusic/actions/runs/51174817864) PASS; root-owned private HTTPS receipt verified. Actual owner approval [51186580015](https://github.com/manufact-test/nomusic/actions/runs/51186580015) **SUCCESS**, reviewer `manufact-test`, protected environment `android-stable-production`. Approved marker `.github/release/android-a1-customer-stable.json` committed in `main`.
- **Floki root publication:** [51187947246](https://github.com/manufact-test/nomusic/actions/runs/51187947246) **SUCCESS**: root verified real GitHub approval, immutable APK SHA/size, private origin receipt, public immutable and generic APK, stable HTTPS manifest and restored active root timer. Log markers: `A1_497_STABLE_OWNER_APPROVED_HTTPS_VERIFIED`, `A1_497_ROOT_PUBLICATION_COMPLETE`, `A1_497_PUBLIC_HTTPS_FEED_VERIFIED`, `A1_497_ROOT_TIMER_RESTORED_ACTIVE`.
- Public manifest: `https://celikom.com/updates/android/a1-stable.json`. Immutable APK: `https://celikom.com/releases/android/a1/24025637-2a6d3420c6550983b5692f8e44c09dbb229159c9990a905af3e58a9bdb629a4d.apk`. Generic URL: `https://celikom.com/downloads/android/CELIKOM-Android-stable.apk`.
- **Post-publication cleanup:** `.github/deploy/floki-maintenance-request.sh` возвращён в безопасный **no-op** commit `ac81eb6e0863d2ac38f36b68dbc608206767dd63`; confirmation [51189484270](https://github.com/manufact-test/nomusic/actions/runs/51189484270) **SUCCESS**. Не оставлять активный root-promotion payload в репозитории.
- **Владелец ещё НЕ подтвердил установку и поведение 100.9 на HONOR 50.** Следующий чат ничего не правит, не публикует и не запускает сборки до его диагностики TXT, скриншотов и списка правок. При реальной OTA использовать только CELIKOM → Обновления → Проверить обновления → Скачать и установить. Никаких APK вручную, uninstall/очистки данных.
- **Эталон UI/поиска:** 100.2 / `24025630` / `8b5f42e511df79c76ae6a33ea94d54d17fd93b5b`. Восстановлены Start/Stop, «Загрузить версию», «Предложить песню», нет «Вернуть оригинал»; canonical public Yandex Track ID, не внутренний MediaSession ID `93`. Истинное поведение поиска, My Wave, NOT_INDEXED, кнопок и admin подтверждать по новой диагностике, не считать runtime QA доказанной зелёными тестами.
- **Выпуск следующих версий:** только product source в `main`; новое значение versionCode должно быть **строго больше `24025637`** (условно `24025638`/100.10 только после постановки задачи). Собирать и stage/publish должен помощник, используя штатный marker `[build-only-a1-497]`, exact owner-stage, Floki-stage, root receipt, protected promotion через разрешённую только для review ветку `feature/android-main-update-center-20261220`. **Единственное обязательное действие владельца в GitHub — `Review deployments → Approve and deploy`. Никаких `Run workflow`.** Полный проверенный порядок описан в новом handoff.
- MAIN/GOLD `24025620`, аудиоядро, FileInfo strict join/network, Windows, server/admin, существующий OTA механизм и оригинальные подписанные файлы/SHA не менять без прямого задания. Следующий шаг — дождаться от владельца диагностики и задач, сначала проанализировать их.

---

## 0A. ИСТОРИЯ: состояние кандидата 100.9 до публикации (не текущий статус)

- Selected owner-signed build: [51172883143](https://github.com/manufact-test/nomusic/actions/runs/51172883143), `main`, source commit `64cc5fe4ddd76fa0c114756efdc78d6f1ab95464`, versionCode `24025637`.
- Exact APK: `2a6d3420c6550983b5692f8e44c09dbb229159c9990a905af3e58a9bdb629a4d`, size **72,540,198 bytes**, package `pro.celikom.yandex.nativeclonelab`, persistent owner signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`, `UPDATE_EXISTING`.
- Independent APK verification: [51174581790](https://github.com/manufact-test/nomusic/actions/runs/51174581790) PASS. Isolated Floki stage: [51174817864](https://github.com/manufact-test/nomusic/actions/runs/51174817864) PASS. Root-only private import: [51179040076](https://github.com/manufact-test/nomusic/actions/runs/51179040076) PASS. Live root audit: [51179357121](https://github.com/manufact-test/nomusic/actions/runs/51179357121) PASS; receipt root-owned `0:0`, mode `0644`, `https_verified=true`, exact SHA/size/source run/commit.
- Root consumer on Floki updated to the current main source hash `af852a199d4006ac45bfa469204524c0c0da598e9f2b3a2b4d1bf82d7a7383c1`; periodic root timer active.
- Public Stable remains **100.8 / 24025636**. No 100.9 public manifest or APK has been published. The active approved marker was retired to `approved:null` while the previous 100.8 release remains live; the protected 100.9 request will create the next approval marker only after owner deployment approval.
- The only owner action remaining before publication is the protected GitHub deployment approval: **Review deployments → Approve and deploy**. Root publication, public HTTPS byte verification, maintenance no-op restoration and OTA preparation remain internal tasks.
- `.github/deploy/floki-maintenance-request.sh` is currently a one-shot root-only private staging request. Do not leave it active after publication; restore safe no-op and verify execution.
- A second duplicate signed build [51173009045](https://github.com/manufact-test/nomusic/actions/runs/51173009045) is not selected. Do not use it for staging or promotion.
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

## 8. Фактическое состояние после восстановления UI 100.2 — 22.12.2026

### Что уже сделано в main

- Эталон владельца: CELIKOM 100.2 / versionCode `24025630` / commit `8b5f42e511df79c76ae6a33ea94d54d17fd93b5b`.
- Декодированные Java-константы `ORIGINAL_HTML` и `NATIVE_JS` в текущем main совпадают с 100.2. В DOM есть Start/Stop, Upload («Загрузить версию») и Suggest («Предложить песню»); кнопки Restore и её WebView click handler нет.
- Публичный ID из canonical Yandex Media URI сохранён. Внутренний MediaSession ID `93` остаётся внутренним; не отправляется в API, admin, URL или notification action.
- Metadata resolver оставлен. Raw fallback по произвольному MediaSession ID из 100.2 не восстановлен: это могло бы снова отправить `93` как публичный Track ID. Поэтому runtime-поведение поиска/определения песен ещё требуется подтвердить на телефоне; нельзя объявлять его полностью принятым только по совпадению UI.
- Audio core, Start/Stop implementation, My Wave, FileInfo network/strict join, server/admin, OTA implementation, Windows и MAIN/GOLD `24025620` не менялись.

### Что проверено

- [A1-506 source regression workflow 51165738660](https://github.com/manufact-test/nomusic/actions/runs/51165738660) — SUCCESS: A1-392 UI/source contract, три pure-Java suite (`NativeYandexTrackLinkTest`, `NativeCurrentSongTest`, `NativeWindowSongPresenceTest`) и embedded WebPanel JS прошли.
- [Owner-private validation 51165905127](https://github.com/manufact-test/nomusic/actions/runs/51165905127) — SUCCESS: `validate-private-target-generators` прошёл; `build-and-deliver` был SKIPPED, потому что это был push, а не ручной запуск. APK 100.9 не собиралась.
- [Owner-update-check 51165422878](https://github.com/manufact-test/nomusic/actions/runs/51165422878) — FAILURE на шаге `Rehearse exact main 100.7 prebuild gate`: workflow передавал versionCode `24025635`, тогда как текущий `a1_497_prebuild_gate.py` уже ожидает `24025636`. Это устаревшая конфигурация source-only workflow, а не доказанная ошибка продуктового кода. Исправить вместе с переходом на 100.9.
- [Отдельная прямая Gradle-попытка 51165420484](https://github.com/manufact-test/nomusic/actions/runs/51165420484) завершилась ошибкой отсутствующего `PrivateMediaItemSessionProducerTarget`. Это **не подтверждённый compile blocker продукта**: прямой запуск пропустил штатный приватный generator. В официальном `android-a1-497-owner-private.yml` перед Gradle build скачивается pinned signed XAPK, генерируются временные private target Java-файлы, включая `PrivateMediaItemSessionProducerTarget.java`, затем выполняется `:app:assembleDebug`, а временные файлы удаляются. Не добавлять заглушку/копию этого класса в Git и не переписывать `ExitCallsiteWitness.java` ради прямого запуска без generator.
- APK 100.9 пока нет. Public Stable остаётся 100.8 / `24025636`, SHA-256 `ab14ee520c002341129b7c2aff70c3c22e670a813f77a5282adefbc605d0254e`; в ней опубликован неправильный UI с лишней Restore-кнопкой. Не считать 100.8 исправленной и не предлагать её как целевое обновление.
- Последняя документированная версия HONOR 50 — `24025635`; фактическую текущую версию перед OTA уточнить по свежей диагностике, не предполагать её.

## 9. Полное ДЗ следующему чату — довести CELIKOM 100.9 до готовой OTA-доставки

**Цель:** исправленный интерфейс и безопасное определение текущей песни должны попасть в подписанную CELIKOM **100.9 / Android versionCode `24025637`**, пройти штатную проверку, owner approval и Floki publication. После этого владелец получает обновление только через встроенный Update Center на HONOR 50.

### Этап 1. Ознакомиться и зафиксировать состояние

1. Прочитать `README.md`, `docs/android/NEXT-CHAT.md`, этот handoff, `CELIKOM-A1-497-ROOT-ACTIVATION-AND-HONOR50-RELEASE-GATES-20261220.md`, `CELIKOM-ANDROID-APK-VERSION-CHANGELOG-ROLLBACK-LEDGER.md` и `CELIKOM-A1-497-ANDROID-UPDATE-CENTER-AND-SITE-DISTRIBUTION-HANDOFF-20261220.md`.
2. Проверить актуальный HEAD `main`, source workflows и release selectors. Работать только в `main`; не продолжать старые feature branches, не открывать закрытые PR и не делать полный rollback.
3. Сверить текущие `NativeCurrentSong`, `NativeWindowSongPresence`, `NativeCelikomWebPanel` и тесты с 100.2. UI уже приведён к эталону; отдельно убедиться, что metadata search/current-song detection ведёт себя корректно. Не возвращать raw MediaSession fallback. Если `93` — внутренний snapshot ID, он не должен участвовать в status lookup, ссылке, Suggest/Upload или admin request.
4. Если для поиска песен требуется изменение, сначала воспроизвести регрессию тестом: две соседние песни, My Wave, быстрый Next, песня без CELIKOM version, `NOT_INDEXED`, canonical URI с публичным ID, отсутствие/конфликт публичного ID. Исправлять только источник/сопоставление текущей песни; не трогать FileInfo network hooks, strict join, audio core и сервер.
5. Показать точный diff и тестовые результаты. Не объявлять song search/runtime принятым до проверки на HONOR 50.

### Этап 2. Перевести все активные build gates на 100.9 / 24025637

Сейчас активные selectors ещё настроены на 100.8 / 24025636. Нельзя запускать owner signing workflow до согласованного обновления всех текущих version pins.

1. `android/native-yandex-hooklab/ci/a1_497_prebuild_gate.py`:
   - изменить ожидаемый `CELIKOM_A1_SOURCE_VERSION_CODE` с `24025636` на `24025637`;
   - обновить candidate version в proof JSON;
   - обновить assertion на main-branch version в builder;
   - оставить owner-accepted base `912db04859785b414d94b40e32ced8d468d28e3a` / MAIN-GOLD `24025620` без изменений.
2. `android/native-yandex-hooklab/ci/owner_2025_lspatch2_namespaced_clone_arm13.py`:
   - добавить `24025637` в main-branch разрешённый список для Update Center permission;
   - добавить mapping `(A1_502_MAIN_BRANCH, 24025637)`;
   - сохранить все исторические версии и проверки monotonicity.
3. `.github/workflows/android-a1-497-owner-private.yml`:
   - обновить workflow name с 100.8/24025636 на 100.9/24025637;
   - обновить оба `CELIKOM_A1_SOURCE_VERSION_CODE`;
   - обновить все активные APK filename, output assertions, README-текст и artifact name с `24025636` на `24025637`;
   - не менять signer, package, namespace, `UPDATE_EXISTING`, trial flags и сам build pipeline.
4. `.github/workflows/android-a1-497-owner-update-check.yml`:
   - сейчас он падает, потому что называется проверкой 100.7 и передаёт `24025635` в уже обновлённый prebuild gate;
   - привести его source version/name к 100.9 / 24025637, чтобы все активные source-only checks проверяли один и тот же кандидат.
5. Проверить поиском все **активные** workflow/scripts/tests/selectors на hardcoded `24025636`, `24025635` и `100.8`. Обновлять только текущие build pins. Не переписывать исторические release records, SHA, уже подписанные APK и журналы предыдущих релизов.
6. Убедиться, что release-contract helper, Floki root consumer, artifact-name regex и version ranges принимают `24025637` и рассчитывают friendly version `100.9`. Не ослаблять проверку подписи, package, SHA, размера или monotonic version.

### Этап 3. Source validation и правильная подписанная сборка

1. Запустить/проверить A1-506 UI/source regression workflow, Python contracts, JVM suites, embedded WebView JS и актуальный prebuild gate.
2. Убедиться, что `android-a1-497-owner-update-check.yml` больше не падает на устаревшем versionCode.
3. Проверить owner-private validation workflow. На push job `validate-private-target-generators` выполняется, но `build-and-deliver` штатно SKIPPED. Это ожидаемо.
4. Только после PASS всех source gates владелец вручную запускает [Main owner signing workflow](https://github.com/manufact-test/nomusic/actions/workflows/android-a1-497-owner-private.yml): branch `main` → **Run workflow**. Не запускать его до обновления всех pins.
5. Официальный build job сам:
   - скачивает pinned signed Yandex XAPK из приватного release;
   - генерирует ephemeral private target sources;
   - собирает Android module и единый owner-signed APK;
   - проверяет DEX/package/signer/version;
   - удаляет ephemeral private source files;
   - публикует только private Actions artifact с APK, `BUILD-PROVENANCE.json`, `SHA256SUMS.txt` и инструкцией.
6. Не выполнять прямой `gradle assembleDebug` без XAPK target generators и не добавлять generated private classes в Git. Build job должен завершиться SUCCESS. Зафиксировать точные build run ID/attempt, source commit, artifact ID, APK filename, SHA-256 и size. Не пересобирать после верификации без новой причины.

### Этап 4. Независимая проверка и private staging

1. После успешного build заполнить `.github/release/android-a1-497-owner-stage.json` точными значениями этого run: `version_code=24025637`, `run_id`, `attempt`, `source_commit`, `apk_sha256`. Push запускает `android-a1-497-owner-stage.yml`; он проверяет уже собранные байты, не пересобирая APK.
2. Получить SUCCESS verification run и artifact `celikom-a1-497-24025637-exact-unpublished-ota-metadata`.
3. Только после этого заполнить `.github/release/android-a1-497-floki-stage.json` точными `version_code`, `build_run`, `verify_run`, `source_commit`, `apk_sha256`.
4. Push запускает `android-a1-497-floki-owner.yml`. Это **изолированный CI staging**, не root и не public release. Проверить точные source/build/verify run identities, artifact names, APK SHA и provenance.
5. Дождаться root importer на Floki. Root должен сам подтвердить signer/package/version, SHA/size, private manifest, root-owned HTTPS receipt и закрытый owner download. До approval public Stable должен остаться на 100.8. Runner spool не считать root receipt.

### Этап 5. Защищённое owner approval и публикация

1. Approval request schema v2 теперь требует точную пару baseline: `baseline_version_code=24025630` и `baseline_source_commit=8b5f42e511df79c76ae6a33ea94d54d17fd93b5b`. Approval preflight и независимый Floki root importer проверяют, что source commit кандидата действительно наследует этот baseline. Старое поле `baseline_24025625_ui_checked` больше не принимается. Не создавать promotion request до появления точных build/verification/Floki run IDs, source commit, APK SHA и root receipt; обязательные owner approval и post-promotion OTA commitment сохраняются.
2. Создать **один** точный `.github/release/android-a1-497-promotion-request.json` с versionCode 24025637, точным APK SHA, source run/commit, подтверждённым baseline и обязательством проверить OTA после публикации. Не переиспользовать старые run ID/SHA от 100.8.
3. Push запускает `android-a1-497-protected-promotion.yml`. Preflight обязан пройти. Job `approved-publication` должен ждать protected environment `android-stable-production`.
4. Когда workflow покажет конкретный pending deployment, дать владельцу ссылку именно на этот run и попросить один раз нажать **Review deployments → Approve and deploy**. Без явного owner approval ничего публично не публиковать.
5. После approval проверить, что marker `.github/release/android-a1-customer-stable.json` содержит именно 24025637, точный SHA, source run и approval run.
6. Сейчас `.github/deploy/floki-maintenance-request.sh` намеренно является safe no-op после публикации 100.8. Для 100.9 подготовить одноразовый root publication request с точными CODE/SHA/source run/approval run/source commit и обязательным bridge marker `# A1_497_GH_API_READONLY_APPROVAL_BRIDGE`. Запускать через существующий `floki-temporary-maintenance.yml` и штатный SSH maintenance gateway. Краткоживущий GitHub read token передаётся только в root invocation, не записывается в Git/логи/Floki.
7. Root publisher обязан независимо проверить GitHub approval пользователя `manufact-test` в `android-stable-production`, root-origin private HTTPS receipt, signer/package/source/SHA/size и только затем атомарно опубликовать stable manifest, immutable APK и generic APK. Никакого rebuild/re-sign на стадии публикации.
8. После публикации проверить HTTPS 200 и точные байты для:
   - `https://celikom.com/updates/android/a1-stable.json` — `versionCode=24025637`, `versionName=100.9`, правильные SHA/size;
   - immutable APK `https://celikom.com/releases/android/a1/24025637-<SHA>.apk`;
   - generic APK `https://celikom.com/downloads/android/CELIKOM-Android-stable.apk`.
   Повторно проверить, что закрытый owner manual APK route без Basic auth возвращает 401.
9. Вернуть `.github/deploy/floki-maintenance-request.sh` в safe no-op отдельным commit и проверить no-op run. Убедиться, что periodic root importer timer включён. Не оставлять одноразовый production payload активным.

### Этап 6. Передача владельцу и реальная OTA-приёмка

1. Не присылать непроверенный APK, GitHub artifact или ссылку на старую 100.8 как способ обновления. Владелец получает новую версию через единственный штатный путь: HONOR 50 → CELIKOM → **Обновления → Проверить обновления → Скачать и установить**.
2. Не удалять CELIKOM, не очищать данные, не устанавливать APK вручную. Обновление должно идти поверх существующей установки с постоянным signer.
3. После установки владелец присылает свежий diagnostic TXT. Проверить реальный versionCode 24025637, вход/сохранение данных, отображение текущей песни, metadata search, корректный статус, две кнопки Upload/Suggest, отсутствие Restore, переходы между песнями и My Wave.
4. В admin/API проверить, что уходит canonical public Yandex Track ID текущей песни; `93` не появляется ни в `track_id`, ни в URL/notification.
5. Проверить несколько песен с CELIKOM version и без неё, включая последовательное переключение. Если поиск/определение не совпадает с ожидаемым 100.2, разбирать свежую диагностику; не менять аудио и другие части.
6. Только после подтверждения владельца и анализа диагностики отметить OTA/runtime acceptance. Build PASS, private staging, owner approval и public publication сами по себе не доказывают работу приложения на телефоне.

### Запреты и границы

- Не трогать аудиоядро, playback, decoder/PCM, FileInfo network hooks, strict join, server/admin API, Update Center implementation, Windows, сайт, платежи и MAIN/GOLD `24025620`.
- Не возвращать Restore button.
- Не превращать MediaSession ID `93` или другой неподтверждённый внутренний ID в public Yandex Track ID.
- Не ослаблять source identity/owner epoch/revision checks, подпись, package, SHA, size, version monotonicity или protected approval.
- Не собирать 100.8 повторно, не использовать его APK/manifest/SHA для 100.9.
- Не публиковать Stable до точного owner approval. Не объявлять runtime завершённым без OTA и свежей диагностики.

**Текущий статус:** UI 100.2 восстановлен в source; targeted checks PASS. 100.8 остаётся опубликованной с известной UI-регрессией. Следующая цель — 100.9 / 24025637. Активные version pins, source-only workflow и release selectors ещё требуют согласованного обновления. APK 100.9 не собрана; public release и HONOR 50 OTA 100.9 не выполнялись.
