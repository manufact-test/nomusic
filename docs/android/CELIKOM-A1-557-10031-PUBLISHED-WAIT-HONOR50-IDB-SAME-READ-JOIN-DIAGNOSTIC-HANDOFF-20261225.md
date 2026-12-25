> **SUPERSEDED BY A1-559 (25.12.2026).** The 100.31 same-read diagnostic has been completed and compared with 100.32. 100.31 proved 15/15 A1-513 core chains but zero A1-512 same-read joins; 100.32 installed on HONOR 50 proves 10 unique same-read joins across 11 Periods, with one safe fail-closed missing issuer. Do not wait for another `V24025659` TXT and do not use this document's old release steps. Follow `docs/android/CELIKOM-A1-559-10032-HONOR50-IDB-SAME-READ-RESULT-AND-NEXT-TASK-20261225.md`.

---

# CELIKOM Android — A1-557 / 100.31 PUBLIC STABLE; WAIT FOR HONOR 50 ID-B DIAGNOSTIC

**Дата:** 25.12.2026  
**Статус:** A1-557 / CELIKOM 100.31 публично принят Stable и проверен по HTTPS. Владелец сообщил, что установил 100.31 на HONOR 50 и приложение в целом работает. **ID-B runtime acceptance именно новой same-read логики ещё не подтверждён диагностикой.** Следующий чат должен прочитать документы, понять ограничения, затем остановиться и ждать один свежий TXT. До анализа TXT никакого кода, коммитов, сборок или новых релизов.

## 1. Текущая версия — подтверждённые данные

- **PUBLIC STABLE:** CELIKOM **100.31 / versionCode 24025659**.
- Package: `pro.celikom.yandex.nativeclonelab`.
- Install mode: `UPDATE_EXISTING`.
- APK size: **72,593,446 bytes**.
- APK SHA-256: `309e8213f5f0322ff51562a7b1d12ad5cf8fc6e3cb95c90fe2d83d0dd29fb529`.
- Persistent owner signer SHA-256: `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- Immutable APK: https://celikom.com/releases/android/a1/24025659-309e8213f5f0322ff51562a7b1d12ad5cf8fc6e3cb95c90fe2d83d0dd29fb529.apk
- Public Stable APK: https://celikom.com/downloads/android/CELIKOM-Android-stable.apk
- OTA manifest: https://celikom.com/updates/android/a1-stable.json
- Product/source commit containing the A1-557 same-read fix: `042b24828f8fbcf1e30732bf32d76cd34acf0e94`.
- Exact owner-build source commit: `7ffaa64f048ed3b9f5fa6c4623a229e9d064a568`.

### Подтверждённая цепочка A1-557 / 100.31

- A1-557 code change: [042b248](https://github.com/manufact-test/nomusic/commit/042b24828f8fbcf1e30732bf32d76cd34acf0e94).
- Same-read regression tests: [4f468f3](https://github.com/manufact-test/nomusic/commit/4f468f389dd010c97077233f6da54aab4df56e14).
- A1-495 compatibility adjustment for the removed A1-556 probe: [cf626dc](https://github.com/manufact-test/nomusic/commit/cf626dcc27b58e3378726993ec825981623eca71).
- Owner-signed build [51817757913](https://github.com/manufact-test/nomusic/actions/runs/51817757913) — SUCCESS; both `validate-private-target-generators` and `build-and-deliver` jobs passed.
- Independent exact APK verification [51819513014](https://github.com/manufact-test/nomusic/actions/runs/51819513014) — SUCCESS.
- Protected owner approval [51819689663](https://github.com/manufact-test/nomusic/actions/runs/51819689663) — SUCCESS; exact SHA/version accepted. Это уже завершённое одобрение, повторять его нельзя.
- Floki root import/publication + exact public HTTPS verification [51824344961](https://github.com/manufact-test/nomusic/actions/runs/51824344961) — SUCCESS. Root подтвердил точный APK, owner marker, provenance, private receipt, public feed и APK bytes.
- Исправленная main-only автоматическая цепочка [51829695914](https://github.com/manufact-test/nomusic/actions/runs/51829695914) — SUCCESS. Она повторно подтвердила, что 100.31 уже принята Stable: `A1_497_STABLE_ALREADY_ACCEPTED`, `A1_497_PUBLIC_FEED_AND_ROOT_ACCEPTANCE_RECEIPT_PASS`, `A1_497_PUBLIC_HTTPS_FEED_BYTES_PASS`, `FLOKI_MAINTENANCE_OPERATION_OK`. Это idempotent verification, не повторная публикация.
- Общий CI [51829363478](https://github.com/manufact-test/nomusic/actions/runs/51829363478) — SUCCESS.
- Windows integration CI [51829363480](https://github.com/manufact-test/nomusic/actions/runs/51829363480) — SUCCESS.

**Не повторять** build, exact verify, owner approval, root publication или публикацию 100.31. Не пересобирать и не переподписывать APK.

## 2. Что именно переделано в A1-557 — важно понять до диагностики

Проблема была не в аудиоплеере. Она была в том, как две независимые части read-only ID-B доказательства передавали друг другу уже выбранный текущий MediaItem.

### Было до A1-557

- A1-513 уже получал выбранный renderer MediaItem и строил для него точное доказательство.
- При последующем ID-B bind в A1-512 код отдельно повторно запрашивал `currentExactSourceMediaItemWitness()`.
- Это был второй независимый read текущего состояния. Между чтениями выбранный MediaItem мог исчезнуть или измениться; в результате A1-512 мог не использовать тот же объект, который A1-513 только что проверил.
- Дополнительно существовал отдельный A1-556 FileInfo issuer source probe. Он больше не нужен в этой схеме.

### Стало в A1-557 / 100.31

- Один renderer read получает точный `selectedMediaItem`.
- A1-513 один раз классифицирует этот объект и возвращает готовый `A1513IdBMediaItemIdentity resolution`.
- Тот же самый объект и тот же самый результат передаются прямо в A1-512.
- A1-512 проверяет object identity и совпадение `Period`, `Source`, `Track`, `Wrapper`, `Album`, `selectedMediaItem` и `setterEpoch`.
- FileInfo issuer принимается только при доказанном exact same-Track issuer evidence.
- Второго `currentExactSourceMediaItemWitness()` внутри late-bind больше нет. Повторной классификации A1-513 в late-bind тоже нет.
- Старый отдельный маркер `A1_556_IDB_FILEINFO_ISSUER_SOURCE_MATCH` удалён. **Не требовать его в новой диагностике и не пытаться вернуть.**
- Новая отдельная диагностическая подсистема не добавлялась: используются существующие A1-512/A1-513/A1-548 записи.

### Что не менялось

- Строгие same-Track проверки сохранены. Никакого принятия по времени, title/artist, соседнему треку, MediaSession или newest-object fallback.
- Основной критерий ID-B `Track.default == creatorKey == setterId` не ослаблялся.
- ID-B остаётся отдельной read-only proof/diagnostic веткой. Это не подключение ID-B к production ID-A, кнопкам, статусам, UI или admin.
- Изменения A1-557 находятся в ID-B witness-коде и тестах; это не переделка playback/audio path.

## 3. Что нужно проверить на HONOR 50

Владелец сообщил, что 100.31 установлена и приложение работает. Это подтверждает общее состояние приложения со слов владельца, **но не доказывает корректность ID-B same-read join на реальных последовательных треках**.

Свежий TXT обязан содержать:

`WINDOW_BUILD_VERSION=V24025659`

### Один комбинированный тест — обычное воспроизведение + быстрые переходы

1. Открыть «Мою волну» и сначала дать **двум разным песням проиграть примерно по 60 секунд**. Это базовая проверка обычного воспроизведения.
2. Затем сделать **10–15 обычных переключений на следующие треки**. Каждый раз дождаться, пока новый трек действительно начнёт играть, и только после этого переходить дальше. Не нажимать Next серией, пока плеер ещё переключается.
3. Не ставить на паузу, не перематывать и не менять устройство во время этой сессии.
4. Полные песни ждать не нужно.
5. После последнего перехода, когда новый трек начал играть, сохранить **один свежий диагностический TXT** и прислать его в чат.

Это один объединённый проход: **2 песни примерно по минуте + 10–15 реальных быстрых переходов**. Не ограничиваться только двумя песнями и не превращать тест в бессмысленное быстрое нажатие Next. Такой сценарий проверяет и обычное воспроизведение, и передачу same-read доказательства между последовательными MediaItem. Отдельную новую диагностическую подсистему не включаем — используем существующий TXT.

Если первый трек возобновился с середины — это само по себе не ошибка. Важнее последующие переходы и соответствие каждого выбранного MediaItem своему Track.

Порядок реально звучавших песен/исполнителей желательно сохранить для сверки, но не нужно заранее присылать отдельный список: сначала анализируем сам TXT.

### Что читать в TXT

Главные записи:

- `A1_CURRENT_PERIOD_TRACK_ID_JOIN` — центральный результат A1-512:
  - `idb_confirmed`, `idb_id`, `idb_issuer_id`;
  - `idb_fileinfo_status`, `idb_fileinfo_id`, `idb_proof`, `idb_status`;
  - `media_item_status`, `setter_epoch`;
  - `period_token`, `source_token`, `track_token`, `wrapper_token`, `album_token`, `media_item_token`;
  - `creator_key`, `setter_id`, title/artist/album выбранного Track.
- `A1_513_IDB_CURRENT_PERIOD_MEDIAITEM` — исходная A1-513 классификация именно выбранного MediaItem.
- `A1_548_IDB_CANDIDATE_CONTEXT` — почему candidate/issuer принят или отклонён; unbound candidates сами по себе никогда не разрешают ID-B.
- Сводные A1-512/A1-513/A1-548 counters: join attempts, exact joins, unavailable MediaItem, issuer mismatch/conflict, duplicate suppression, evictions, rejected/incomplete evidence.

### Как трактовать результат

Для каждого принятого трека нужна одна непрерывная точная цепочка:

- тот же current Period и Source;
- тот же Track/Wrapper/Album;
- тот же выбранный MediaItem по object identity;
- тот же setter epoch;
- точный A1-513 resolution для этого же объекта;
- exact same-Track FileInfo issuer evidence;
- creator/setter/public ID equality без переноса значения с предыдущей песни.

Не считать повторные callback без выбранного MediaItem отдельными проваленными песнями. Не считать просто совпавший числовой ID доказательством. Не считать заполненные title/artist доказательством. Любое missing, mismatch, stale, conflicting или неполное доказательство остаётся rejected/incomplete.

После TXT — **только READ-ONLY анализ**. Подготовить короткий отчёт: сколько реальных выбранных MediaItem, сколько exact joins, какие отказы и почему, есть ли cross-track carryover, совпадают ли ID с реально звучавшими песнями. Отдельно отделить доказанные факты от гипотез.

После отчёта обязательно обсудить с владельцем, достаточно ли текущей same-read схемы или нужно менять подход. **Не выбирать и не внедрять следующий вариант самостоятельно.** Любые source changes требуют отдельного явного разрешения.

## 4. Абсолютные запреты — не нарушать

### ID-A — полностью заморожен

Не менять и не рефакторить:

- определение текущей песни, primary/public Track ID, song identity и matching;
- song substitution, production actions, song statuses и пользовательские кнопки;
- `publisherTrackIdForState()`, `publisherForAction()`, `windowVersionStatus()`, `canSuggestWindow()`, `canUploadWindow()`, `NativeWindowSongPresence`;
- поведение «Загрузить версию» и «Предложить песню».

ID-B нельзя подставлять в ID-A, production actions/statuses/buttons, UI, admin или API. Нельзя объявлять ID-B production-источником статуса.

### Аудио и остальные системы — полностью заморожены

Не менять:

- Playback, Start/Stop, «Мою волну», ExoPlayer, Media3, decoder, audio routing/output;
- GOLDEN audio baseline `24025620`;
- production FileInfo behavior, Update Center/OTA internals, authentication/accounts;
- backend, common API, admin panel, server, Windows app, browser extension, website/CMS;
- signing keys/certificates, Floki root consumer/infrastructure;
- отдельную A1-514 задачу first install.

A1-556 уже внесла узкое изменение в A1-513 read-only witness/classifier методы `StageBAudioEvidence.java` в публичной 100.30. A1-557 добавила same-read передачу в `ExitCallsiteWitness.java` и helper в `A1513IdBReadOnlyWitness.java`. Не отменять уже выпущенные изменения и не расширять эти файлы без отдельного разрешения.

## 5. Как работать с main и выпускать следующие версии — без старых ошибок

### Единственный источник продуктового кода

- Весь Android product code и tests — только в `main`.
- Не разрабатывать на `feature/android-main-update-center-20261220`, не переносить из неё продуктовый код и не сливать её в `main`. Старые approval runs из этой ветки — исторические; не повторять старую схему.
- В начале каждой сессии получать реальный текущий `main` HEAD и список последних commits. SHA из документа — история, не гарантия текущего HEAD.
- На момент подготовки этой передачи HEAD был `bb6590327b8abd6b0ab470e9fc26d0af7d02d9e4`; этот commit относится к отдельной website preview задаче. В нём есть независимая работа с `.github/deploy/floki-maintenance-request.sh`. **Не трогать и не откатывать website-файлы в рамках Android-задачи.** После документационных коммитов HEAD уже изменится — всегда проверять заново.

### Точная текущая цепочка нового Android Stable выпуска

1. Получить явное разрешение владельца на конкретную source-задачу и перечислить разрешённые файлы. Пока такого разрешения нет — никаких изменений.
2. Проверить актуальный Stable/versionCode, фактический `main` HEAD, рабочие изменения и параллельные Actions. Не перезаписывать чужие commits и не включать website/Windows/extension файлы.
3. Внести только согласованный diff прямо в `main`. Запустить source-only/JVM/Android compile и required CI gates. Проверить полный changed-file list, полный diff, `git diff --check`, ID-A/audio golden guards.
4. Owner-signed private build запускается штатным `.github/workflows/android-a1-497-owner-private.yml` с commit marker `[build-only-a1-497]`. Он создаёт приватный Actions artifact; это ещё не публичный релиз и не APK для ручной установки.
5. Зафиксировать точные build run ID/attempt, source commit, versionCode, package, signer, size/SHA. В `.github/release/android-a1-497-owner-stage.json` pin-ить именно этот успешный build. Push selector запускает `android-a1-497-owner-stage.yml`, который скачивает **этот же artifact** и независимо проверяет APK. После проверки bytes не менять и не пересобирать.
6. Для нового Stable создать точный schema-3 request в `.github/release/android-a1-497-promotion-request.json` **на main**: versionCode, SHA, build run, verify run, source commit, publish. Push в main запускает `android-a1-497-protected-promotion.yml`; он проверяет request и ждёт environment `android-stable-production`.
7. Единственное действие владельца — **Review deployments → Approve and deploy** для конкретного нового кандидата. После approval workflow записывает точный owner-approved marker в `.github/release/android-a1-customer-stable.json`. Не просить повторное одобрение.
8. После SUCCESS approval workflow **автоматически** запускается `.github/workflows/android-a1-497-root-promotion.yml` через `workflow_run`. Он берёт source/helper/root consumer из `main`, проверяет exact approval/build/verify ancestry, скачивает pinned APK и metadata, передаёт APK через ограниченный `receive-a1-apk`, затем вызывает штатный ограниченный `maintenance` payload по stdin.
9. Floki root сам проверяет owner marker, source ancestry, APK provenance, signer, package, version, SHA/size; импортирует **тот же APK без rebuild/re-sign**; проверяет private receipt и публичные OTA manifest/immutable/generic APK bytes по HTTPS.
10. Закрывать выпуск только по SUCCESS root run и подтверждённым markers `A1_497_STABLE_OWNER_APPROVED_HTTPS_VERIFIED`, `A1_497_PUBLIC_FEED_AND_ROOT_ACCEPTANCE_RECEIPT_PASS`, `A1_497_PUBLIC_HTTPS_FEED_BYTES_PASS`, `FLOKI_MAINTENANCE_OPERATION_OK`. Если уже стоит `A1_497_STABLE_ALREADY_ACCEPTED`, это идемпотентное подтверждение той же версии, не повод публиковать её снова.

### Запрещённые старые действия

- Не создавать новые Android promotion requests в feature branch.
- Не запускать root workflow вручную и не делать отдельный root dispatch: он стартует автоматически после успешного owner approval workflow.
- Не добавлять промежуточный Floki CI stage, если его нет в текущей цепочке workflow.
- Не использовать искусственный versionCode band `24025637–24025799`; transport helper уже исправлен на общий Android range.
- Не запускать повторную сборку вместо исправления точного упавшего этапа.
- При падении открыть logs именно failed job, исправить только его причину. Не повторять стадии со статусом SUCCESS.
- Не просить владельца делать SSH/ADB, вручную заливать APK, редактировать JSON или устанавливать private Actions artifact.
- Не менять `.github/deploy/floki-maintenance-request.sh` и website deployment в рамках Android-задачи.

## 6. Команда следующему чату

1. Прочитать этот документ, `docs/android/NEXT-CHAT.md`, APK ledger, standard release procedure, A1-556, A1-549 и A1-550.
2. Получить реальный текущий `main` HEAD. Убедиться, что website preview work сохранена и не затрагивается.
3. Подтвердить владельцу понимание A1-557 same-read схемы и абсолютных запретов.
4. **Остановиться и ждать один TXT от HONOR 50 с `WINDOW_BUILD_VERSION=V24025659`.**
5. После получения TXT — только read-only разбор. Никаких source edits/build/release, пока владелец не увидит анализ и отдельно не разрешит следующий шаг.

