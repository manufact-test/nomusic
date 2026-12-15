# CELIKOM Android A1-405 — первое сообщение следующему чату / полное ДЗ
Дата: 15.12.2026

> **Это актуальное стартовое ТЗ.** Продолжай текущую работу, не начинай A1-405 заново. Единственная рабочая ветка уже содержит объединённые Song-status и Android Account / Passport P0. Повторный merge запрещён.

## 0. Что требуется от следующего чата

Твоя задача — довести A1-405 до технически проверенного кандидата, провести owner runtime verification на HONOR 50 и закрыть оставшиеся acceptance items. По явному разрешению владельца от 15.12.2026 уже собрана и выдана одна combined owner-signed APK A1-405. Повторную/вторую APK не создавать без отдельной необходимости и нового согласования.

Не ограничивайся чтением документов и новой диагностикой. Сначала проверь актуальные GitHub HEAD и Actions, прочитай это ТЗ и supporting docs, затем продолжай конкретные незакрытые пункты ниже.

**Сейчас A1-405 НЕ ПРИНЯТА.** Source compile-only, полный test-only regression, combined Android module build, semantic join tests, owner signer verification и Redroid Android 13 startup gate прошли. Статический signed-original audit подтвердил FileInfo `@Query(trackId)`, но не доказал прямую static same-Track source relation. Вместо предположения добавлен строгий runtime semantic join: exact FileInfo Request ↔ exact producer MediaItem ↔ same original Track/wrapper/Album/source ↔ creator key ↔ same MediaSession metadata revision. Он компилируется и проходит unit tests, но ещё не подтверждён положительным runtime на HONOR 50. Одна owner-authorized APK уже собрана; теперь нужна проверка владельца на телефоне.

## 1. Репозиторий, ветка и неизменяемые ограничения

- Repo: `manufact-test/nomusic` — https://github.com/manufact-test/nomusic
- Единственная рабочая ветка: `experiment/android-a1-405-combined-owner-honor50-20261214`
- Последний source/test checkpoint: `fbe56332c0bd2ecb911c1c061336552b809be5f7`; последующие commits — documentation-only. Перед продолжением получи live HEAD.
- Последний runtime/source commit: `7b4d37a3a23fc06133042afe3b44106c7ace2680` (включает строгий creator/FileInfo semantic join). После него менялись только test fixtures/contracts и документация.
- Последний test-only / contract checkpoint: `fbe56332c0bd2ecb911c1c061336552b809be5f7`.
- Ранее внесённые generator fixes: `1f3552088bd685406d2f4768cc830f054fe67ea4`; generator test update: `49af1046d5181102af6e9c22651211e3a3ceba30`.
- Перед продолжением всегда проверь live HEAD; не откатывайся к старым checkpoint.
- Frozen audio baseline: `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261` — FROZEN.
- Package: `pro.celikom.yandex.nativeclonelab`.
- Owner signer SHA-256: `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- Source versionCode не ниже `24025542`; только `UPDATE_EXISTING`.
- Предыдущая combined APK из Actions [#49347304331](https://github.com/manufact-test/nomusic/actions/runs/49347304331), attempt #2, устарела и **не устанавливается**.
- Текущая единственная owner-approved combined APK: Actions [#49520320141](https://github.com/manufact-test/nomusic/actions/runs/49520320141), artifact `celikom-a1-405-honor50-apk`, APK SHA-256 `fa795953739e27ea91c515e19ff1cb6fd880e4f549260d2280dd844a44fdfabe`, размер 72,003,564 bytes. Package `pro.celikom.yandex.nativeclonelab`, versionCode `24025542`, install mode `UPDATE_EXISTING`, owner signer SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.

### Жёсткие запреты

1. Не создавать новые ветки, не повторять merge, не трогать исходные ветки.
2. Единственная owner-authorized сборка A1-405 уже выполнена по разрешению владельца от 15.12.2026: Actions #49520320141. Не создавать вторую/промежуточную APK и не запускать повторный `build-and-deliver` без нового отдельного согласования.
3. В текущем owner build workflow на обычных push без специального маркера `build-and-deliver` должен оставаться SKIPPED.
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

### 3.6 Creator / FileInfo semantic Publisher ID gate

Статический signed-original audit не доказал direct same-Track source path: результат `PUBLISHER_TRACKID_API_ANNOTATIONS_PRESENT_NOT_SOURCE_PROOF`, same-formal Track path = 0, branch-aware receiver = `CFG_ORIGINAL_TRACK_ALIAS_NOT_PROVEN`. Не повторять широкий DEX scan и не выдавать эту статическую находку за доказательство.

Вместо этого runtime gate теперь вычисляется только при полном exact join. `StageBAudioEvidence.publisherFileInfoCandidates()` может выставить `creatorFileInfoSemanticProven=true` только если exact FileInfo Request содержит тот же MediaItem из signed producer call frame, этот MediaItem независимо связан с exact creator Track/wrapper/Album/source, query value равен исходному `tCa(String)` key, а source generation, live PeriodID, ownerEpoch, metadata sequence, song revision и callback sequences совпадают. `PublisherFileInfoRevisionJoin.evaluate()` повторно требует semantic flag и exact Request→MediaItem identity.

Отсутствие/потеря/конфликт MediaItem, несовпадение ID, Track/source/revision или callSequence оставляет результат UNAVAILABLE/STALE. Это строгий runtime proof condition, но он ещё не наблюдался на HONOR 50. До positive owner device cross-check A1-405 остаётся NOT ACCEPTED.

## 4. Исторические CI checkpoints

> Исторические runs ниже сохранены для контекста. Актуальные результаты после semantic join implementation приведены в разделе 8.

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

### Этап A — source compile-only gate

Завершён на runtime/source checkpoint `7b4d37a3a23fc06133042afe3b44106c7ace2680`: Actions [#49516915117](https://github.com/manufact-test/nomusic/actions/runs/49516915117) — SUCCESS. Pinned XAPK проверен, все семь private targets сгенерированы, `:app:compileDebugJavaWithJavac` — BUILD SUCCESSFUL, ephemeral targets/build output удалены, APK/artifacts отсутствуют. Повторять compile-only нужно только после изменения Android runtime source.

### Этап B — creator / FileInfo semantic proof

1. Bounded static audit выполнен: [Actions #49515758750](https://github.com/manufact-test/nomusic/actions/runs/49515758750) — SUCCESS, но его честный verdict — `PUBLISHER_TRACKID_API_ANNOTATIONS_PRESENT_NOT_SOURCE_PROOF`. Не повторять общий 254,355-method scan.
2. На основе уже имеющегося exact Request→MediaItem→source capture добавлен runtime semantic join. Он требует same original Track/wrapper/Album/source/MediaItem, exact equality FileInfo query value ↔ creator `tCa(String)` key и same metadata revision/owner/source generation/PeriodID.
3. Java negative/positive tests и source contract обновлены; full test-only regression [#49517331330](https://github.com/manufact-test/nomusic/actions/runs/49517331330) — SUCCESS.
4. Следующий незакрытый proof — положительный owner runtime на HONOR 50 с уже выданной APK. Новая сборка для начала этой диагностики не нужна. До положительного runtime cross-check semantic gate не считается принятой; любые missing/conflict/stale cases должны оставаться fail-closed. Raw ID не экспортировать.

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

### Этап D — owner APK и проверка устройства

Одна combined owner-signed APK уже собрана по разрешению владельца: Actions [#49520320141](https://github.com/manufact-test/nomusic/actions/runs/49520320141). Все build gates, private target DEX inclusion, semantic join unit test, owner signer, package/version, SHA-256 и Redroid Android 13 startup gate прошли. Артефакт содержит ровно один APK; GitHub Release/Draft не создавался.

Теперь:
1. Использовать только artifact `celikom-a1-405-honor50-apk` из Actions #49520320141. Старую APK из #49347304331 не устанавливать.
2. Установить APK поверх существующей CELIKOM — строго `UPDATE_EXISTING`. Не удалять приложение, не очищать data/cache, не выходить из аккаунта и не менять Android accounts.
3. На единственном HONOR 50 проверить My Wave и 4–6 собственных песен подряд, быстрые/медленные переключения, песни без версии, отсутствие ложного approved, корректный none, отсутствие бесконечного WAITING, отсутствие повторного поиска после background/resume и повторного открытия панели, CTA locks, Account / Passport prompt и сохранность работы оригинальной Яндекс Музыки.
4. Не нажимать Start / Stop / Restore, Suggest, Upload, choose-file или submit во время диагностического прогона.
5. Экспортировать один полный diagnostic TXT и передать его вместе с короткими наблюдениями. Новая сборка не нужна, пока результаты этой APK не разобраны.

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
- `docs/android/A1-405-CREATOR-FILEINFO-SEMANTIC-AUDIT-20261215.md` — bounded signed-original audit result, exact runtime semantic gate and current proof status.
- `docs/android/A1-405-NEXT-PASS-EXACT-PUBLISHER-ID-IMPLEMENTATION-SPEC-20261214.md` — строгая схема exact Publisher ID join и тестовая матрица.
- `docs/android/A1-405-CURRENT-SONG-STATUS-LATENCY-SPEC-20261214.md` — lifecycle/status latency investigation.
- `docs/android/A1-405-ANDROID-ACCOUNT-PROMPT-P0-INVESTIGATION-AND-REPAIR-SPEC-20261214.md` — Account / Passport P0, который уже интегрирован и не должен переписываться.
- `docs/android/A1-405-COMBINED-APK-INTEGRATION-PLAN-20261214.md` — исторический план интеграции; merge уже завершён, не повторять.

**Начинай с проверки финального результата Actions #49513201373 и live HEAD. Не считай A1-405 исправленной только потому, что host tests зелёные.**


## 8. Live continuation checkpoint — 15.12.2026

- Last source/test checkpoint: `fbe56332c0bd2ecb911c1c061336552b809be5f7`; subsequent commits are documentation-only. Fetch live HEAD before continuing.
- Runtime/source checkpoint: `7b4d37a3a23fc06133042afe3b44106c7ace2680`; later commits update test fixtures/contracts and documentation only.
- Android source compile-only [#49516915117](https://github.com/manufact-test/nomusic/actions/runs/49516915117) — SUCCESS; all seven private targets generated, Java compile passed, no APK/artifacts.
- Full test-only regression [#49517331330](https://github.com/manufact-test/nomusic/actions/runs/49517331330) — SUCCESS.
- Owner generator validation [#49517330976](https://github.com/manufact-test/nomusic/actions/runs/49517330976) — SUCCESS; `build-and-deliver` SKIPPED.
- Bounded signed-original semantic audit [#49515758750](https://github.com/manufact-test/nomusic/actions/runs/49515758750) — SUCCESS as an audit run, but static verdict is `PUBLISHER_TRACKID_API_ANNOTATIONS_PRESENT_NOT_SOURCE_PROOF`.
- The runtime semantic join is now conditional on exact FileInfo Request→producer MediaItem→original Track/source/creator key→same metadata revision. It has regression coverage but no positive HONOR 50 runtime observation yet.
- Owner permission to build one combined A1-405 APK received on 15.12.2026.
- Owner build Actions [#49520320141](https://github.com/manufact-test/nomusic/actions/runs/49520320141) — SUCCESS. Both jobs and all 30 steps passed.
- The run generated all seven private targets, built the Android module, ran `PublisherFileInfoRevisionJoinTest` and the retained regression suite, packaged one owner-signed APK, installed/launched that exact APK on Redroid Android 13 ARM64, wiped the Redroid guest, verified provenance and uploaded one artifact.
- Artifact: `celikom-a1-405-honor50-apk`; artifact ID `16870110245`; one APK only; no GitHub Release/Draft.
- APK SHA-256: `fa795953739e27ea91c515e19ff1cb6fd880e4f549260d2280dd844a44fdfabe`; size 72,003,564 bytes; package `pro.celikom.yandex.nativeclonelab`; versionCode `24025542`; owner signer SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`; install mode `UPDATE_EXISTING`.
- Redroid verdict: `REDROID_ANDROID13_STARTUP_PASS_ACCOUNT_PROMPT_NOT_TESTED`. This is not HONOR 50 acceptance and does not prove the real Account / Passport prompt behavior or positive Publisher ID runtime bind.
- Build source commit: `6ce14798dfedf161b80528299efcfa6948f101f0`; live branch HEAD at start of documentation update: `6ce14798dfedf161b80528299efcfa6948f101f0`.
- No HONOR 50 install has yet been performed in this work. Owner must install the current artifact and return one complete diagnostic TXT plus observations.

**Current decision: build/host/Redroid gates PASS; positive Publisher ID runtime proof and HONOR 50 owner acceptance remain PENDING / NOT ACCEPTED.**