# CELIKOM Android A1-405 — первое сообщение следующему чату / полное ДЗ
Дата: 15.12.2026

> **Это актуальное стартовое ТЗ.** Продолжай текущую работу, не начинай A1-405 заново. Единственная рабочая ветка уже содержит объединённые Song-status и Android Account / Passport P0. Повторный merge запрещён.

## 0. Что требуется от следующего чата

Твоя задача — довести A1-405 до технически проверенного кандидата и затем, только после отдельного разрешения владельца, до одной combined owner-signed APK для проверки на HONOR 50.

Не ограничивайся чтением документов и новой диагностикой. Сначала проверь актуальные GitHub HEAD и Actions, прочитай это ТЗ и supporting docs, затем продолжай конкретные незакрытые пункты ниже.

**Сейчас A1-405 НЕ ПРИНЯТА.** Точный Publisher Track ID по-прежнему не имеет полного доказательства для произвольных песен. Новая source-level связка MediaItem → source/Track → MediaSession revision реализована как fail-closed witness path, но ещё не подтверждена реальным runtime на HONOR 50. Отдельное доказательство семантики creator `tCa(String)` против FileInfo `@Query(trackId)` отсутствует.

## 1. Репозиторий, ветка и неизменяемые ограничения

- Repo: `manufact-test/nomusic` — https://github.com/manufact-test/nomusic
- Единственная рабочая ветка: `experiment/android-a1-405-combined-owner-honor50-20261214`
- Последний runtime/source commit: `6f110ceb14d3bb27f497bf7e14f6d40a994bf455`.
- Последний test-only checkpoint до generator changes: `de5b254fe74d2bcf5661f6ce42eeb8cc2b5b8309`.
- Generator code fix: `1f3552088bd685406d2f4768cc830f054fe67ea4`; generator test update: `49af1046d5181102af6e9c22651211e3a3ceba30`.
- Source/test checkpoint до docs-only handoff updates: `49af1046d5181102af6e9c22651211e3a3ceba30`. После него менялись только workflow SDK-root configuration и handoff docs; Android runtime не менялся. Перед началом работы обязательно получи live HEAD.
- Frozen audio baseline: `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261` — FROZEN.
- Package: `pro.celikom.yandex.nativeclonelab`.
- Owner signer SHA-256: `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- Source versionCode не ниже `24025542`; только `UPDATE_EXISTING`.
- Единственная имеющаяся combined diagnostic APK: Actions [#49347304331](https://github.com/manufact-test/nomusic/actions/runs/49347304331), attempt #2; SHA-256 `6205e15090a4989ea06c5697e840496db24bb17672b9bc294589f3dd80320298`. Она собрана до текущих source changes и **не является исправленной сборкой**.

### Жёсткие запреты

1. Не создавать новые ветки, не повторять merge, не трогать исходные ветки.
2. Не собирать, не подписывать, не экспортировать и не устанавливать APK без отдельного явного разрешения владельца. Текущий handoff такого разрешения не даёт.
3. Не запускать owner `build-and-deliver` / `workflow_dispatch`; на обычных push этот job должен оставаться SKIPPED.
4. Не делать uninstall, clear data/cache, logout, fresh install или изменение Android accounts. Когда сборка будет разрешена — только `UPDATE_EXISTING`.
5. Не менять frozen audio baseline, MAINLINE-1, Cipher, декодер, AudioTrack, renderer/audio routing, Start / Stop / Restore, Firebase/NAV17, backend, оплату, системные permissions и Account / Passport P0 implementation.
6. Не подменять Publisher ID значением MediaSession ID, title/artist, queue index, временем, первым кандидатом или одним callback.
7. Не ослаблять revision, ownerEpoch, selected-session, source-generation, PeriodID, ambiguity, prefetch и stale-response guards.
8. Не коммитить raw owner TXT, сырые track IDs, названия треков, object addresses, vendor binaries или приватные vendor symbols.

## 2. Исходная задача и доказанная проблема

У A1-405 две связанные, но разные части:

**A. Exact Publisher Track ID / My Wave.** Для части собственных песен в «Моей волне» не появляется Publisher Track ID, поэтому CELIKOM не может корректно проверить наличие версии. Пока ID не доказан, нижний статус должен оставаться нейтральным WAITING/unknown, а Suggest/Upload — fail-closed.

**B. Lifecycle / повторный поиск.** После background, pause, screen lock/unlock, возврата в приложение или повторного открытия WebPanel уже известная песня не должна снова запускать поиск и показывать бесконечное ожидание.

### Что показал третий HONOR 50 TXT

Источник: `A1-405-THIRD-HONOR50-OWNER-DIAGNOSIS-20261214.md`. Raw TXT `CELIKOM-A1-Diagnostics-1797270527092.txt` SHA-256 `59a4262aa79b96a4280280b8a15d0f018b62d39885ea273e0d6a884cf4fe3e47`; файл уже разобран, повторно просить его у владельца не нужно и в репозиторий его не добавлять.

- 16 последовательных revisions.
- Только 4 original FileInfo captures: rev2, rev4, rev8, rev10; все 4 успешно BOUND.
- Rev11–16 подряд не имеют FileInfo capture / BOUND; presence HTTP для них не стартовал.
- Rev4 ждала FileInfo 9003 мс; rev16 оставалась WAITING 11569 мс с `NO_EXACT_PUBLISHER_TRACK_ID`.
- 7 presence HTTP запросов стартовали и завершились; 3 callback применены, 4 stale callback корректно отброшены. Backend не является причиной отсутствия Publisher ID на rev11–16.
- Один и тот же MediaSession digest встречался у разных Publisher digest. MediaSession ID нельзя считать Publisher Track ID или использовать вместо него.
- Вывод: для ряда текущих playback revisions original FileInfo API вообще не вызывается в наблюдаемом hook path. Не объявляй кэш доказанной причиной: это TXT не доказывает.

Подробные результаты и таблица revisions — в THIRD-HONOR50 diagnosis. Не повторяй широкий 254k-method DEX scan: уже выполнены original FileInfo / prefetch audit и bounded MediaSession producer audit до depth 4.

## 3. Что уже сделано

### 3.1 Combined branch и Account / Passport P0

Song-status и Android Account / Passport P0 уже объединены в текущей ветке. Никакого повторного merge. Account / Passport код не переписывать; сохранить его и прогнать существующие регрессии. Положительное owner acceptance по устройству не объявлять без отдельного подтверждения.

### 3.2 Lifecycle fix для известной песни

Runtime changes уже внесены и проходят host/regression suite:

- Убран автоматический `refreshCustomerSongStatus(false)` из Activity resume.
- Убран повторный refresh из обновления diagnostic buttons, WebPanel `onPageFinished` и JS startup.
- Убран 15-секундный TTL для повторного использования уже подтверждённого статуса.
- In-flight request/callback проверяет exact MediaSession instance и metadata sequence.
- Временная suspension той же MediaSession сохраняет известную песню/ID/status, но блокирует CTA; повторная активация той же session не создаёт новую song revision.
- При выборе другой MediaSession, даже с похожими metadata, старая идентичность не переносится; реальные release/session switch инвалидируют pending requests.
- После process death не восстанавливать Publisher ID из disk persistence.

Это подтверждено кодом и regression tests, но после этих изменений нет нового owner runtime test на HONOR 50. Включи background/resume/panel reopen в будущую acceptance matrix.

### 3.3 Exact FileInfo Request path

- `rememberFileInfoRequestTrackId()` создаёт конкретный `PublisherFileInfoRevisionCorrelation.Request`.
- Тот же Request object проходит через proxy → Retrofit Call/delegate → exact OkHttp parseResponse → Response и затем в Stage B.
- Stage B принимает exact Request, не реконструирует его из raw String.
- Убраны time-window matching и unscoped raw-ID intake для этой correlation.
- State bounded и weak-reference based; потеря/конфликт identity остаётся fail-closed.

### 3.4 Selected MediaSession / metadata revision receipt

- Hook на `MediaController.getMetadata()` фиксирует controller token и сравнивает его с token выбранной active MediaSession через framework `Token.equals()`.
- Локальная metadata reference может использоваться только там, где конкретный объект действительно повторно передан внутри того же процесса в `MediaSession.setMetadata()`.
- Java reference identity через Binder/Parcel не требуется и не предполагается: Android 13 Parcel реконструирует MediaMetadata.
- После `setMetadata()` сохраняются exact metadataSequence, callbackSequence, metadataCallbackSequence и CELIKOM snapshot revision.
- Readback/receipt bounded, weak, TTL-limited; в trace нет raw IDs, названий, object addresses.

### 3.5 Новый exact MediaItem → source → MediaSession call-frame witness

Это основной новый source-level участок после предыдущего handoff:

1. Добавлен generator `android/native-yandex-hooklab/ci/a1_private_mediasession_mediaitem_edge_target.py`. Он извлекает единственный exact producer method по signed method token `612d87030ce047ac` и logical argument position 1 из pinned publisher-signed XAPK. Он должен проверить реальный formal type MediaItem и уникальность target. Из него генерируется ephemeral `PrivateMediaItemSessionProducerTarget.java`; этот private class не коммитится и удаляется после CI.
2. `ExitCallsiteWitness.installMediaItemSessionProducerWitness(loader)` hook'ает только сгенерированный exact method. На время его вызова в ThreadLocal держится exact MediaItem object, ownerEpoch и monotonic callSequence. Vendor args/result не меняются.
3. `NativeRendererStreamEvidence.observeSelectedMediaItemSameRead()` сохраняет witness только при exact same selected MediaItem, current original source setter/generation и успешной проверке текущего live PeriodID/queue slot. `currentExactSourceMediaItemWitness(expectedItem)` повторно проверяет live queue slot, PeriodID UID/index pair, holder period/source, exact MediaItem и source generation.
4. `StageBAudioEvidence.exactCurrentSourceIdentity(source,item)` связывает exact Track, wrapper, Album, original source и MediaItem через уникальные live references, creator birth, source setter ledger и original MediaItem link. Не используется title/artist/ID/time matching.
5. В FileInfo proxy текущий producer frame прикрепляется к тому же Request как weak MediaItem reference + ownerEpoch + callSequence. Другая MediaItem или callSequence для одного Request помечает conflict.
6. В `MediaSession.setMetadata()` hook source capture создаётся из текущего producer frame и записывается в metadata revision witness.
7. При построении join Context source capture повторно проверяется: exact same Request MediaItem object, ownerEpoch, callSequence, exact current MediaItem/source/Track chain, generation и live PeriodID. Несовпадение или потеря weak reference даёт UNAVAILABLE/STALE, не bind.

**Критически важно:** этот witness path теперь реализован в source, но его фактическая регистрация и непрерывность producer call frame ещё не подтверждены на HONOR 50. Если цепочка не наблюдается в runtime, результат должен остаться UNAVAILABLE. Не подменять отсутствие witness таймингом или эвристикой.

### 3.6 Отдельный semantic Publisher ID gate всё ещё закрыт

`PublisherFileInfoRevisionJoin.Candidate.creatorFileInfoSemanticProven` обязателен. Stage B пока передаёт `false`. Signed-original исследования не доказали, что creator `tCa(String)` для произвольного Track семантически равен FileInfo `@Query(trackId)` для того же Track/revision. Равенство двух числовых строк или форма ID не доказывает семантику.

**Даже если MediaItem/source/MediaSession witness успешно сработает, join останется UNAVAILABLE, пока этот отдельный gate не доказан.** Не менять флаг на true без прямого signed-original + same-object runtime evidence и positive FileInfo cross-check.

## 4. Последние проверки и текущий CI статус

- Test-only regression Actions [#49510949993](https://github.com/manufact-test/nomusic/actions/runs/49510949993) — **SUCCESS** на source/test checkpoint `de5b254`. Прошли Java state/correlation/privacy/12-transition tests, embedded WebPanel scenarios, retained A1-392/A1-393/A1-396/A1-397 regressions и A1-405 status/privacy/owner-artifact contracts.
- Owner generator validation [#49512183701](https://github.com/manufact-test/nomusic/actions/runs/49512183701) — **SUCCESS** на commit `49af104`: 16 TCA tests, 9 MediaItem target tests, 4 active-period target tests; `build-and-deliver` — SKIPPED.
- Более ранняя source compile-only [#49511304636](https://github.com/manufact-test/nomusic/actions/runs/49511304636) остановилась на слишком узкой проверке framework AndroidX MediaItem formal. Generator исправлен в `1f355208` и теперь требует точный signed-original Yandex MediaItem formal из producer audit.
- Промежуточный compile-only [#49512173033](https://github.com/manufact-test/nomusic/actions/runs/49512173033) выполнялся до обновления тестовых fixtures и упал на двух старых AndroidX-type tests. Тесты исправлены в `49af1046`.
- Source compile-only [#49512183664](https://github.com/manufact-test/nomusic/actions/runs/49512183664) **успешно проверил pinned XAPK и сгенерировал все шесть прежних private targets плюс новый MediaItem target**, но упал до javac: Gradle обнаружил разные пути в `ANDROID_HOME` и `ANDROID_SDK_ROOT`. Это environment setup failure, не Java source compile result.
- Исправлено в compile workflow commit `494189c9e22f981ab025790795605c413110c3c9` и owner workflow commit `3baf627675c065cfcf3c607b5bba631542cdd369`: оба используют один SDK root, полученный от `setup-android`.
- Новый source compile-only [#49513201373](https://github.com/manufact-test/nomusic/actions/runs/49513201373) запущен с исправленным SDK path; при обновлении handoff находится в queued/in progress. **Проверь его финальный результат первым действием.**
- Owner validation [#49513211231](https://github.com/manufact-test/nomusic/actions/runs/49513211231) выполняет только generator validation; `build-and-deliver` SKIPPED.

Ни один из этих runs не собирал APK. Owner `build-and-deliver` был SKIPPED. Redroid и HONOR 50 runtime acceptance после новых witness changes не проводились.

## 5. Что делать дальше — строго по порядку

### Этап A — закончить source compile-only gate

1. Открой актуальный source compile-only Actions [#49513201373](https://github.com/manufact-test/nomusic/actions/runs/49513201373).
2. Проверь, что pinned XAPK успешно проверен по размеру 45,961,661 bytes и SHA-256 `8e43be8900d28ee92c8e315ed07069568858bfd4a593757fba9d276bd0c54053`.
3. Убедись, что все шесть прежних private targets и новый `PrivateMediaItemSessionProducerTarget` сгенерированы из exact signed source.
4. Доведи только `:app:compileDebugJavaWithJavac`. Workflow специально запрещает assemble/APK/sign/upload и проверяет отсутствие APK output.
5. Если generator или compile падает — исправь только конкретную ошибку, повтори test-only / generator validation / compile-only. Не запускай owner build-and-deliver.

### Этап B — закрыть semantic creator/FileInfo gap

1. Продолжить только targeted audit известных `tCa(String)` creator callsites, FileInfo `@Query(trackId)` positive captures и exact Track/WrapperBirth/source chain. Не повторять общий 254,355-method scan.
2. Доказать, что creator key и annotated FileInfo query value относятся к одному exact original Track object и одной revision. Использовать positive FileInfo captures rev2/rev4/rev8/rev10 как cross-check.
3. Runtime comparison наружу — только `MATCH / DIFFERENT / UNAVAILABLE / AMBIGUOUS / STALE` и salted/opaque digests. Raw ID не экспортировать.
4. До прямого доказательства оставить `creatorFileInfoSemanticProven=false`. Если связи нет — документировать точное отсутствующее звено, не ослаблять gate.

### Этап C — укрепить regressions

Покрыть минимум:

- exact Request ↔ exact MediaItem ↔ same producer callSequence;
- другая MediaItem / другой callSequence / ownerEpoch mismatch / weak reference GC / conflict;
- source generation и PeriodID change между capture и revalidation;
- selected MediaSession token mismatch, metadataSequence/revision/callbackSequence mismatch;
- same MediaSession digest при разных Publisher IDs;
- 4 FileInfo positive captures и 6 подряд revisions без FileInfo;
- late FileInfo 9+ seconds, быстрые 4–6 смен треков, ambiguous candidates/sessions;
- prefetch без прямого positive proof;
- old HTTP callback after revision switch, ownerEpoch invalidation;
- suspension/resume той же session и реальный track/session switch;
- lifecycle background → resume, screen lock/unlock, повторное открытие WebPanel без лишнего presence refresh;
- Suggest/Upload остаются fail-closed до exact identity + fresh presence;
- Account / Passport P0 regressions и retained A1-392/A1-393/A1-396/A1-397.

### Этап D — APK и устройство только после разрешения

После обеих доказанных identity legs и полного technical PASS запроси отдельное разрешение владельца на один combined candidate APK. Не создавай промежуточную/параллельную APK.

Когда разрешение получено:
1. Один existing owner workflow, одна combined APK, owner signer, versionCode не ниже 24025542, package неизменен.
2. Проверить private target DEX inclusion (включая `PrivateMediaItemSessionProducerTarget`), signer, namespace, package/version, source commit, APK SHA-256 и размер.
3. Redroid Android 13 ARM gates и полный regression suite.
4. Передать одну APK с инструкцией `UPDATE_EXISTING`; не публиковать GitHub Release/Draft и не создавать вторую сборку.
5. На единственном HONOR 50 проверить My Wave 4–6 собственных песен подряд, быстрые/медленные переключения, песни без версии, отсутствие ложного approved, корректный none, отсутствие бесконечного WAITING, отсутствие повторного поиска после background/resume и повторного открытия панели, CTA locks, Account / Passport prompt, звук и Start/Stop/Restore.

Redroid PASS не заменяет HONOR 50 acceptance. A1-405 можно принять только после фактического owner PASS.

## 6. Критерии готовности

**Publisher ID:** для каждого bind доказаны exact Request, exact Track/wrapper/Album/source/MediaItem, source generation, live PeriodID, selected MediaSession token, metadataSequence/snapshot revision, ownerEpoch и creator/FileInfo semantic relation. Никакого bind по совпадению названия, времени или числового формата.

**UI/status:** известная песня не начинает новый поиск после resume/reopen; нет ложного approved/none; неизвестная identity остаётся нейтральной и блокирует CTA; старый callback не меняет новую revision.

**Регрессии:** audio baseline, A1-404, Account / Passport P0, A1-392/A1-393/A1-396/A1-397 и WebPanel проходят.

**Delivery:** только одна owner-signed combined APK, UPDATE_EXISTING, exact source commit + workflow + SHA-256 + signer, затем положительная проверка владельца на HONOR 50.

До выполнения всех пунктов статус остаётся **NOT ACCEPTED**.

## 7. Supporting documents — уже существующие доказательства

- `docs/android/A1-405-THIRD-HONOR50-OWNER-DIAGNOSIS-20261214.md` — полный разбор третьего owner TXT.
- `docs/android/A1-405-ORIGINAL-FILEINFO-PREFETCH-PROVENANCE-AUDIT-20261214.md` — почему FileInfo API, queue и Timeline Window не дают source proof.
- `docs/android/A1-405-SIGNED-SOURCE-TO-MEDIASESSION-PROOF-GAP-20261214.md` — signed producer audit, Binder/Parcel caveats и текущая реализация witness.
- `docs/android/A1-405-NEXT-PASS-EXACT-PUBLISHER-ID-IMPLEMENTATION-SPEC-20261214.md` — строгая схема exact Publisher ID join и тестовая матрица.
- `docs/android/A1-405-CURRENT-SONG-STATUS-LATENCY-SPEC-20261214.md` — lifecycle/status latency investigation.
- `docs/android/A1-405-ANDROID-ACCOUNT-PROMPT-P0-INVESTIGATION-AND-REPAIR-SPEC-20261214.md` — Account / Passport P0, который уже интегрирован и не должен переписываться.
- `docs/android/A1-405-COMBINED-APK-INTEGRATION-PLAN-20261214.md` — исторический план интеграции; merge уже завершён, не повторять.

**Начинай с проверки финального результата Actions #49511304636 и live HEAD. Не считай A1-405 исправленной только потому, что host tests зелёные.**
