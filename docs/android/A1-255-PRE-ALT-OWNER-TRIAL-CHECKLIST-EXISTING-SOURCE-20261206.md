# CELIKOM Android A1 №255 — единый чек-лист перед первой ограниченной попыткой ALT в штатном декодере

**Решение владельца 06.12.2026:** перед следующей попыткой собрать и выполнить **один конечный список** проверок, вместо новой череды BETA с очередным диагностическим счётчиком. Смысл предложения: отличить нашу избыточную проверку publisher IDs от действительно необходимых условий текущего Source и испытать уже существующий код подмены на **одном проверенном владельцем разрешённом файле**. Это уточнение реализации в рамках **неизменного главного плана №204**, не новая архитектура и не немедленное разрешение выключить все guards.

## Точка старта (НЕ повторять)

- Источник: владелец, BETA87 HONOR 50, №254, активный MAIN `NAV_V87_Y2025_ISSUER_LATE_CURRENT_SOURCE_READONLY`.
- Уже наблюдаем: `S01–S08=SAME_SELECTION`, exact creator / selected Track+Album Java object / successful setter / Player Source / Child / nested Factory / original positive DataSource open/read / renderer. `WARM_AT_PREPARE=MPEG_READY`, signed local file готов.
- НЕТ: `SESSION_1_ID_PROVENANCE=ISSUER_ASYNC` (вместо этого `ORIGINAL_CREATOR_KEY`), independently issuer-selected `AlbumId/editionId`, `GRANT_ADMITTED`, `DECISION_ALTERNATE`, `DATASOURCE_ARMED`, `ALT AUDIO_OPEN/READ`. Глобальный `ISSUER_ASYNC_CREATOR_BOUND=ONE` — не текущий selected proof.
- Проведённый сравнительный анализ конкурента уже ЗАКРЫТ №248: его полезный принцип — exact current playback object + queue + file registry/generation; **никаких новых** ChromaSync/Dex/подписей.
- `SOURCE_FIRST_BATCH_READ_ONLY=true`; не превращать снятие этого флага в единственное «исправление».

## Выполнять строго по порядку — начальные задачи

- [ ] **1. Разложить нашу защиту по реальным условиям исполнения.** По исходникам отметить, **какой конкретно guard останавливает ALT**: глобальный READ_ONLY; Selected/semantic `trackId, albumId, editionId`; original source/queue/generation; подписанный grant/local asset; clock/range; factory selector. Разделить: (A) фактическая идентичность live source, (B) разрешение на **конкретный** local file и права, (C) дополнительные issuer semantic proofs для продукта. Не принимать успешную диагностику S01–S08 за автоматический admission. Существующий `Native120SourceFirstAdapter.Selected` явно требует **все три ID и editionObject**; его контракт нельзя «ослабить одним флагом».
- [ ] **2. Сопоставить только фактический текущий объект, как у конкурента по смыслу.** Использовать уже существующие `CURRENT_MEDIAITEM_SOURCE`, `LIVE_QUEUE_SLOT_B`, `PLAYER_PERIOD_AT_AUDIO_READ`, успешный source setter epoch, `S01–S08`, source-qualified Child→Factory→nested DataSource и original first-open. Доказать, что **одна конкретная выбранная queue/Period/source generation** сопоставляется **одному** local file, **до первого open**, а не по названию трека, индексу, глобальному issuer-счётчику или чужому prefetch. Отдельно признать отсутствие independent issuer AlbumId/editionId, если оно сохраняется.
- [ ] **3. Проверить, где реально встроить существующий ALT selector.** Не начинать новый плеер/переделку. Известная `Native120SourceFirstAdapter` — `NOT installed in a hook` (комментарий в классе): определить её реальный путь установки или уже используемую альтернативную `Native120Mode0Ir8ChildBridge`/original `fB0/CC2` ABI цепочку. Сверить, где впервые создаётся DataSource, как работает `NativeDeferredDataSourceFactory` и является ли nested Exo Factory активным owner. Подтвердить точное первое `open`, местоположение проверки `DataSpec` и одноразовый pinned выбор ORIGINAL/ALT. `MODE0_FIRST_OPEN_DATASOURCE_NOT_PRESENT_AT_PREPREPARE` сам по себе не значит, что deferred first-open невозможен; но несовпадение Factory тоже нельзя игнорировать.
- [ ] **4. До пробного звука подтвердить файл и границы допуска.** Существующий оригинально разрешённый owner signed asset: hash/length/MIME/expiry/entitlement, app-private file, корректный Range/seek, без чужих source IDs и without title-only matching. Проверить один конкретный **selected playback object ↔ owner asset** на этой машине. Если без independently verified semantic metadata эту привязку нельзя доказать даже для одной песни, честно зафиксировать **NO-GO** и не подменять publisher AlbumId/editionId серверными `BETA_ALBUM/BETA_EDITION`.
- [ ] **5. Спроектировать одну изолированную owner-only попытку** *только после пунктов 1–4*. При наличии достаточной идентичности/разрешения — экспериментальная конфигурация только для одной selected source generation и одного одобренного файла. Можно оценить, допустимо ли заменить **только избыточное требование полного issuer AlbumId/editionId** более сильным доказательством **конкретного live selection + локального grant**, без spoof/fake issuer metadata, bypass auth/DRM или всего read-only без контроля. Никакого глобального «всем ALT» и никаких изменений для пользователей. Если безопасного разделения в текущем API нет — сначала точечно исправить контракт, **не** включать fallback/подмену вслепую.
- [ ] **6. Негативные JVM/Android-контрактные тесты перед APK.** Неверный трек/соседний prefetch; Next/Prev или изменившийся setter epoch; stale queue/Period; два одинаковых trackId в разных edition; чужой файл; истёкший grant; seek/partial-range/EOF; original/ALT atomic first-open; никакого двойного старта и смешения байтов. Использовать текущие регрессии, дописать лишь минимально необходимые. Fail closed → целый ORIGINAL при отсутствии строгого допуска **до** выбора ALT; после выбора ALT нельзя незаметно примешать ORIGINAL.
- [ ] **7. Только после настоящего содержательного изменения — ОДНА приватная APK владельцу.** Существующие #120/HOST0 + persistent owner signer, install поверх BETA87 без очистки, CI JVM + native ARM13, provenance и sha256. На HONOR 50 проверить сначала точный тестовый трек, фактические `DATASOURCE_ARMED/AUDIO_OPEN/AUDIO_READ` и звук **в оригинальном Exo decoder**, затем pause/seek/Next/Prev и возврат к оригинальному треку. Разделять логические счётчики original Exo и actual ALT bytes, а phone sound — отдельное acceptance. При успехе усилить финальные guards до пользовательской схемы. При неуспехе одна конкретная недостающая связь, без нового общего исследования.

## Неизменные ограничения

- **№204 остаётся главным планом, №229 и №254 — исходные факты.** Это подзадача №204, не новый маршрут и не отмена необходимых проверок. Если отсутствие реального issuer AlbumId/editionId критично для доказательства прав/правильного файла — **NO-GO**, нельзя предположить его.
- Не включать ALT на чужих песнях, не декодировать параллельным PCM/AudioTrack, не обходить права/DRM/авторизацию/подписи, не менять publisher source APK. Не трогать main, Windows, backend, OTA, stable, пользователей. Конкурентный общий audit №248 не повторять.
- **Текущий статус:** только документированный чек-лист. Исходники/READ_ONLY/CI/APK по этому решению не изменены. Следующий шаг при фактической работе — **пункт 1**, не сразу BETA88.

## Где проверять в существующем коде

- `android/native-yandex-hooklab/app/src/main/java/pro/celikom/yandex/nativehooklab/Native120SourceFirstAdapter.java`: `Selected` и `createWithVerifiedSourceSelector` / `approvedSignedAsset`; header explicitly `NOT installed in a hook`.
- `.../NativeDeferredDataSourceFactory.java`: единственный выбор во время первого реального `open`.
- `.../NativeProxyDataSourceFactory.java`: локальная bound source, range + atomic local commit.
- `.../NativeGrantContract.java`: строгая подпись/album/edition/expiry.
- `android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/StageBAudioEvidence.java`, `NativeSourceBatchTrace.java`, `Native120Mode0Ir8ChildBridge.java`.
- Документы №248, №253, №254 и неизменный №204.


## Прогресс исполнения 06.12.2026 — техническая сверка №257

См. [№257 — проверенные первые блокирующие guards, live hook/ABI и NO-GO для owner ALT](A1-257-SOURCE-FIRST-OWNER-TRIAL-GATE-AUDIT-NO-GO-20261206.md).

- **№255.1 выполнен как source audit:** первое безусловное блокирование — `SOURCE_FIRST_BATCH_READ_ONLY=true` в live admission; дополнительно selected semantic тройка, editionObject, factory/asset/expiry и ABI.
- **№255.2–4 проверены, но НЕ ЗАКРЫТЫ:** original source/queue/Child/Factory/first open живые; не доказаны independent issuer selected identity, одно-однозначный app-private approved file и реально установленный #120 class-backed replacement Factory/selector.
- **№255.5 NO-GO сейчас:** нельзя безопасно запускать ALT на одном selected объекте только за счёт снятия флага.
- **№255.6 частичное конкретное исправление:** committed ALT cursor RuntimeException → IOException без fallback в оригинальные байты; негативная Java регрессия PASS в CI run 47644851962. Полная negative-suite/ARM13 не закрыта.
- **№255.7 не запускать:** содержательной source→file→decoder интеграции пока нет; новой APK пользователю не выдавалось.

№204, ограничения №229, существующий signer/host и оригинальная BETA87 сохранены. Это отсечка на основе **кода**, не запрос новой диагностики.


## Продолжение №258 — код и source-only регрессии

[№258 — native120 class-backed first-open и строгий original UC2 whole-file map](A1-258-NATIVE120-CLASSBACKED-FIRSTOPEN-WHOLEFILE-UC2-20261206.md).

**Реально сделано:** предкоммитный Factory fallback при source/mapper failure, отдельный signed full-file MP3 UC2 map (zero offset/zero position/unbounded request only), fallback Mode0 child к строгому мапперу и app-private file Uri **только после** exact signed selected proof. Негативные JVM-тесты для Next/edition/stale/partial/offset/seek/кривого signed file и отсутствие смешения. [CI #47646584116](https://github.com/manufact-test/nomusic/actions/runs/47646584116) SUCCESS. Нет реального issuer-selected identity/one-to-one local file/active selected hook/seek translation → **№255.2–5 всё ещё OPEN/NO-GO, APK не собирать**. `SOURCE_FIRST_BATCH_READ_ONLY=true` сохранён.


## Продолжение №259 — поздний owner grant на настоящем первом open

[№259](A1-259-MODE0-LATE-GRANT-BEFORE-FIRSTOPEN-CLASSBACKED-20261206.md): обнаружена и исправлена преждевременная проверка `SignedAsset` на `Mode0 Child`, конфликтовавшая с уже существующим deferred first-open Factory. На этапе Child теперь требуется **строгая identity**, signed asset — **только на первом open** с текущим SHA/length/expiry/selection; позднее появление файла ДО open допускается, после open ORIGINAL уже не переключается. Негативные JVM-тесты и compile-only **реального собственного Android-модуля** PASS — [CI #47647053596](https://github.com/manufact-test/nomusic/actions/runs/47647053596). В live hook `Selected/LiveSelection` всё ещё null, HTTPS `WarmGrant` не является app-private file, полноценной seek translation нет → **№255.2–5 OPEN/NO-GO для звука**, APK не делали. `SOURCE_FIRST_BATCH_READ_ONLY=true` сохранён.


## Продолжение №260 — signed owner file → исходная #120 Factory (JVM, НЕ продукт)

[№260](A1-260-OWNER-SIGNED-LOCAL-MPEG-STORE-NATIVE120-20261206.md). Добавлены один app-private SHA256/ETag-verified signed MPEG asset store с точной owner/issuer/source scope и negative races, 34 JVM проверки. Интеграционный synthetic `Ir8→deferred CC2→fB0` уже получает байты из реально материализованного файла, 44 проверки. [CI #47648059899](https://github.com/manufact-test/nomusic/actions/runs/47648059899) — **SUCCESS двух jobs**, включая compile-only настоящего Android-модуля. Но **реальный owner backend source scope→download→first-open hook ещё НЕ подключён**, issuer AlbumId/editionId и pre-open queue/Period proof не подтверждены: `№255.2–5` частично/NO-GO, `SOURCE_FIRST_BATCH_READ_ONLY=true`, **новой APK нет**.


## Продолжение №261 — selected issuer identity можно проверить на first open, не требовать её раньше

[№261](A1-261-DEFER-ISSUER-QUEUE-TO-FIRSTOPEN-OWNER-FILE-RACE-20261206.md): отдельный безопасный `chooseDeferredIdentityAtOriginalChild` → `prepareDeferredIdentity` → source-bound fully verified `Selected` на **первом original CC2.open**. До этого сохранён exact original Ir8/Track/Source/Factory/generation, но не выдумывается issuer AlbumId/edition/queue. Нет selection или grant → весь ORIGINAL; Next/stale source → отказ. Исправлен race двух owner-file загрузок с повторно использованным Selected, подписанный файл можно обновлять по новому grant без восстановления старого cursor. `asDeferredSourceView` даёт готовое разделение original source identity и CELIKOM signed file admission. [CI №47651597287](https://github.com/manufact-test/nomusic/actions/runs/47651597287) **оба jobs PASS** (JVM owner 47 проверок, MODE0 54; Android-owned module compile-only SUCCESS). **Живой issuer producer + owner request/hook всё ещё НЕ подключены; READ_ONLY=true, APK нет.**


## №262 — ограниченная owner-only проба настоящего Exo decoder, не issuer triple product

[№262](A1-262-BETA88-ONE-OWNER-2010-NATIVE-FIRSTOPEN-TRIAL-20261206.md): в **исходном живом** `RetryingBalancingDataSource.if(UC2)` добавлена допустимость только 1 owner-signed allowlisted песни с точной выбранной original Timeline/PeriodID/Child→Factory→Source и нулевым whole-file first-open. Исходный `SOURCE_FIRST_BATCH_READ_ONLY=true` не снимается глобально; PCM и остальные песни остаются Original. Существующий native `NativeExoAlternateByteRoute` читает signed HTTPS CELIKOM file в самом original Exo, без второго плеера; это не app-private `Native120OwnerApprovedFileStore`, он пока не live. Original-opened source permanently cannot upgrade (weak ledgers). Подпись, Auth и DRM не обходить. CI JVM PASS, **native ARM13 и owner private draft ещё нужно подтвердить**. BETA88 — только приватная проверка звука на HONOR 50, не массовый release. Отсутствующие issuer album/edition остаются TODO, не фабриковать из trial tags.


## Фактическая передача BETA88 на телефон — 06.12.2026

[№262](A1-262-BETA88-ONE-OWNER-2010-NATIVE-FIRSTOPEN-TRIAL-20261206.md): **owner private APK построена после green JVM и native ARM13**, [Actions #47654948240](https://github.com/manufact-test/nomusic/actions/runs/47654948240), source commit `355dbe427cec5da7a88a57bc82761179b7bae16a`, private draft id `471216183`. [Прямая APK](https://github.com/manufact-test/nomusic/releases/download/untagged-0c9f82c45fe7fd1bba88/CELIKOM-A1-BETA88-HOST0-Y2025-HONOR50-20261206.apk), SHA256 `8f0bc0eed35b216015c6fe7e0befa0555b5f53b94f29a79f6f4bd497002694be`. Это этап **№255.7 — APK готова для owner phone trial**, но **№255.5/6 (настоящие ALT open/read/audio, Next/Prev/seek) НЕ выполнены, нужен HONOR 50 и diagnostic TXT**. Не считать текущий ARM13 запуск доказательством звучащей ALT; владельческие publisher album/edition IDs остаются неподтверждёнными.
