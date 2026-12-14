# CELIKOM Android A1-405 — current state and execution handoff

Дата: 14.12.2026.
Статус на 14.12.2026: диагностическая APK A1-405 проверена владельцем на HONOR 50; новый TXT разобран; подтверждён дефект подписи при отсутствии Publisher Track ID и измерена задержка его привязки. Исправление A1-405 ещё не внесено; финальной APK нет; приёмка OPEN / NOT ACCEPTED. Следующий чат должен перейти к минимальному исправлению, а не повторять уже выполненную диагностику.

## 1. Repo / baseline

- Repository: manufact-test/nomusic.
- Branch: experiment/android-a1-metrica-init-state-observer-arm13-20261112.
- Branch HEAD before this documentation update: d10e08351cb45da188ca345ab8f633d1063feae5.
- A1-404 runtime fix: 3b6590ac5693984e2ad8bf1c4ded2ee7cfded0be.
- A1-404 APK source: 18b398f991f1c45063c3a344f60556b51e70ed81.
- A1-404 base runtime: 43b6bd2f0ddfb1b837e4924aa3833e3dfffea8ae.
- A1-402 APK source: 6d7b68a121d858a32e0c8ddf81127d3d643f8c1e.
- Frozen audio baseline: 3be79daffb46944b3a8fa7dd3f6cc72e7b61e261 — FROZEN.
- Package: pro.celikom.yandex.nativeclonelab.
- Owner signer: 048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf.
- A1-404 source versionCode: 24025542.
- A1-404 install mode: UPDATE_EXISTING.

## 2. A1-404 artifact — preserve

- APK: https://github.com/manufact-test/nomusic/releases/download/untagged-11c07f457e0985ef0d92/CELIKOM-A1-404-CURRENT-SONG-UI-HONOR50-20261214.apk
- SHA-256: b6766b76f079fa68dbc2b817477d99d6a509b4d2750c85ed78cdcb317aae7f11
- Private unpublished Draft: https://github.com/manufact-test/nomusic/releases/tag/untagged-11c07f457e0985ef0d92
- Owner build: https://github.com/manufact-test/nomusic/actions/runs/49252609069
- The Draft must not be deleted or replaced by A1-405 diagnostic cleanup.

## 3. Owner result after A1-404

My Wave looked stable during the owner's test. Native songs remained inconsistent: some showed CELIKOM APPROVED, others an unknown/unresolved status. CTA remained disabled when status was unknown, according to the owner. Status could change after playback had already started, sometimes around ten seconds. Consecutive native songs could eventually stabilize; switching back from My Wave could reintroduce the delay.

This is PARTIAL / NOT ACCEPTED. Do not claim all old acceptance matrix items passed.

## 4. Предыдущая диагностика A1-404 (исторические данные; актуальная диагностика A1-405 приведена ниже)

File: CELIKOM-A1-Diagnostics-1797242061490.txt  
SHA-256: 1919a5541774d7da3e269e88d56b477fc50b2181d2fa9824970b8bbe44af4392  
Size: 297,224 bytes; 3,185 lines.

Counters:
- CUSTOMER_CURRENT_SONG: 221; 210 EXACT_TRACK_ID; 10 UNKNOWN; 1 OBSERVER_READY.
- CUSTOMER_VERSION_STATUS: 20 PRESENCE_OK; 14 NONE; 6 APPROVED; no PENDING/failure in this export.
- FileInfo requests captured: 15; bound to current revision: 12.
- MAINLINE session buffer: 150,817 input bytes / 262,144 cap; zero dropped/truncated.
- No request-start, revision/ownerEpoch/stateSequence, status callback latency or UI render correlation.

The TXT's MAINLINE_PLAYBACK_TRACE seq belongs to audio/FileInfo correlation, not NativeCurrentSong.stateSequence. Audio-specific NO_CURRENT_SOURCE/NO_CREATOR_KEY_MATCH/CURRENT_READ_NO_EXACT_SETTER are not proof of a current-song UI identity failure. Do not touch audio based on them.

Raw diagnostic is not in public GitHub. Search Files for the exact filename and verify the SHA if available in the next chat. Do not ask the owner to regenerate/re-upload the same file if attached.

## 5. Историческая гипотеза об идентификации (частично подтверждена диагностикой A1-405)

FileInfo request capture always uses prefetchProven=false. Next-song binding requires prefetchProven=true. Current-song binding requires exact metadata sequence/revision. A request captured before the next MediaSession metadata callback may therefore remain unbound and the UI may wait for a later exact request. This is plausible but not proven.

Presence query is also on a shared customerNetwork pool of two threads; access() can refresh auth; request() has 3,000 ms connect and 3,500 ms read timeouts; customerReply posts to main. WebPanel adds UI-handler/evaluateJavascript queue stages. Measure these stages before changing them.

## 6. Исторический план этапов A1-405 до получения диагностики владельца (этапы выполнены)

1. Verify live branch HEAD and source checkpoints.
2. Read A1-405 spec and diagnostic plan.
3. Inspect DiagnosticSessionBuffer/DiagnosticFileSnapshot/NativeDiagnosticAccess and current exporter.
4. Add privacy-safe trace to existing callbacks only:
   - song snapshot;
   - Publisher ID capture/bind and reason;
   - presence refresh decision and request lifecycle;
   - customerNetwork queue, auth refresh, HTTP and main callback timing;
   - stale callback drop reason;
   - WebPanel payload/evaluateJavascript/JS render acknowledgement if safe.
5. Use elapsedRealtime, finite reason codes and ephemeral per-process salted ID digests. Never log raw IDs, title/artist, email, account ID, token, credentials, full URL/query, response body or audio.
6. Keep bounded trace and test redaction/capacity. No new observer, polling, endpoint, request or permission.
7. Build a private A1-405 diagnostic APK using same package/signer and UPDATE_EXISTING.
8. Adapt owner workflow/export helper first: current workflow hardcodes version 404 and deletes A1-404 owner-test Drafts. Separate A1-405 diagnostic tag and cleanup prefix; preserve A1-404 Draft.
9. Verify APK package/signer/ABI/provenance/SHA; download back and recheck. Create only a private unpublished Draft.
10. Owner performs the diagnostic sequence from A1-405-HONOR50-DIAGNOSTIC-TEST-PLAN-RU-20261214.txt and returns one TXT.
11. Analyze exact timeline, then make the smallest measured fix.
12. Run full regression/CI and build one final signed A1-405 owner APK.
13. Do not mark accepted until real HONOR 50 PASS.

## 7. Relevant source files

- ExitCallsiteWitness.java — MediaSession selection, FileInfo request capture/binding, refreshCustomerSongStatus, diagnostic emit.
- NativeCurrentSong.java — immutable State, PublisherFileInfoRevisionCorrelation, identity/ownerEpoch/status.
- NativeCelikomWebPanel.java — publishSongState, UI queue, embedded JS renderer and Bridge.
- NativeOwnerControlPlane.java — customerNetwork, customerGet, access/auth refresh, request timeouts, customerReply.
- DiagnosticSessionBuffer.java — bounded 256 KiB session trace.
- DiagnosticFileSnapshot.java — bounded file snapshot.
- NativeDiagnosticAccess.java — diagnostic export authorization; preserve.
- tests/webpanel-current-song.test.mjs — actual embedded renderer tests.
- NativeCurrentSongTest.java — Java state tests.
- owner_phone_diagnostic_artifact.py and test_owner_build_only_artifact.py — output naming/build-only contract.
- .github/workflows/android-a1-388-owner-build-only.yml — currently hardcoded A1-404 workflow; adapt without deleting A1-404 Draft.

## 8. Required final result

One final signed A1-405 owner-test APK, package pro.celikom.yandex.nativeclonelab, persistent signer 048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf, UPDATE_EXISTING, one APK asset, SHA-256 verified locally and after download-back, source provenance and ABI verified, private unpublished Draft.

Owner acceptance remains OPEN until real PASS on HONOR 50.


## A1-405 implementation and diagnostic APK delivery — 2026-12-14

### Current state

- Phase A repository verification completed. Branch at diagnostic build source: `1bc3b0a98cda6605593ce429b9496f0970a74243`.
- A1-404 runtime fix `3b6590ac5693984e2ad8bf1c4ded2ee7cfded0be`, A1-404 APK source `18b398f991f1c45063c3a344f60556b51e70ed81`, and frozen audio baseline `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261` remain in ancestry. No audio, decoder, AudioTrack, renderer, creator-join, Passport, AccountManager, Firebase, permission or payment implementation files were changed by A1-405 instrumentation.
- Runtime instrumentation commit: `ddc35febdd2ec9c767dca37304200efa3f4c54b6`.
- Isolated A1-405 diagnostic build workflow and artifact support: `d9f240867e9296e1ad8d19b0d3e4ac0da02ce017`; follow-up commits update legacy CI contracts and source inventory without changing the trace semantics.
- Diagnostic workflow run: [49273374111](https://github.com/manufact-test/nomusic/actions/runs/49273374111) — SUCCESS.
- Private unpublished Draft: https://github.com/manufact-test/nomusic/releases/tag/untagged-61ecdb4a58f3d7e4f91e
- APK: https://github.com/manufact-test/nomusic/releases/download/untagged-61ecdb4a58f3d7e4f91e/CELIKOM-A1-405-STATUS-LATENCY-DIAGNOSTIC-HONOR50-20261214.apk
- APK SHA-256: `624d169ce876856d01075bb505a55b2d73851bc9efb8925272a88c124d77abed`
- APK size: 71,983,084 bytes.
- Package: `pro.celikom.yandex.nativeclonelab`; source versionCode `24025542` (equal to A1-404); owner signer SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- Packaging checks passed: one APK output, 16 source splits, 16 native libraries, all signed loader ABIs page-aligned, signer verified, source provenance recorded, downloaded-back asset SHA verified. Install mode is `UPDATE_EXISTING`; fresh install is not authorized.
- A1-404 Draft `celikom-a1-404-owner-test-49252609069-1` was independently checked after A1-405 delivery and remains present as an unpublished Draft. A1-405 uses a separate tag prefix and has no cleanup command capable of deleting the A1-404 Draft.

### Diagnostic-only scope

A1-405 adds privacy-safe elapsed-time trace events for MediaSession snapshots, FileInfo capture/bind, presence decision/request/callback, network queue and worker, auth refresh, HTTP, main callback, stale callback rejection, WebPanel queue/payload and the existing evaluateJavascript completion callback. MediaSession and Publisher Track IDs are represented only by process-salted digests. No raw track IDs, titles, artists, account identifiers, email, tokens, URLs, response bodies or audio are logged.

The exact FileInfo prefetch proof and revision/ownerEpoch/stateSequence checks remain unchanged. The diagnostic build does not claim that the latency is fixed. No blind runtime optimization has been made.

### CI evidence

Passed in the A1-405 workflow: Gradle Android module build; NativeCurrentSong regression suite; Publisher Track ID proxy tests; 25 current-song trace/correlation/privacy/buffer cases; embedded Node WebPanel A-B-A/Wave(12), reopen, restart, checking and fail-closed CTA scenarios; A1-392/A1-393/A1-396/A1-397 regression guards; owner APK packaging guards; A1-405 privacy/build contract; source inventory and MAINLINE protection checks. A1-394 CI also completed successfully.

### Next required action — owner diagnostic on HONOR 50

Install the diagnostic APK as an update over the existing CELIKOM/A1-404 installation. Do not uninstall, clear data/cache, log out or authorize a fresh install. Follow `A1-405-HONOR50-DIAGNOSTIC-TEST-PLAN-RU-20261214.txt`, perform at least 12 My Wave/native transitions, record playback-start-to-status-settled time and CTA/label state, then export and provide one complete diagnostic TXT.

Do not start Phase E runtime optimization until the new owner TXT is correlated and the slow stage is identified, unless a concrete static defect is proven. Do not mark A1-405 accepted until the owner reports PASS on the HONOR 50.


## 9. Последнее обновление после проверки владельца на HONOR 50 — 14.12.2026

### Текущий статус

- Диагностическая APK A1-405 собрана, подписана, проверена и установлена владельцем поверх A1-404.
- Владелец выполнил реальную проверку и сообщил о повторяемых проблемах при быстром переключении, переходе «Моя волна» → собственная песня и переходе после паузы.
- Новый диагностический TXT изучен полностью как файл; внутри него есть потеря части потока из-за переполнения диагностического буфера.
- Подтверждён дефект подписи: отсутствие точного Publisher Track ID отображается общим сообщением «Повторите проверку», хотя запрос к серверу ещё не выполнялся.
- Измеренная задержка находится до запуска запроса, на этапе получения/привязки Publisher Track ID. Сам запрос после привязки быстрый.
- Исправление A1-405 частично внесено: нейтральная подпись ожидания точного Publisher ID и ограниченная дедупликация диагностических событий закоммичены в `dc18f1abe78b271b1f92d14fe7b6b73da4435abd`; отдельный test-only CI добавлен в `2f721af663b99f166ca2bcf3672d771d7e1fe106`. Реальное ускорение получения/привязки Publisher ID пока НЕ доказано и НЕ исправлено. Финальной APK нет. Owner acceptance OPEN / NOT ACCEPTED.

### Контрольные точки

- HEAD ветки до этого документационного обновления: 20200b3ac684e038c3643d88edeca48e45ae8a33.
- Код диагностической сборки: 1bc3b0a98cda6605593ce429b9496f0970a74243.
- Коммит трассировки: ddc35febdd2ec9c767dca37304200efa3f4c54b6.
- Диагностическая APK: https://github.com/manufact-test/nomusic/releases/download/untagged-61ecdb4a58f3d7e4f91e/CELIKOM-A1-405-STATUS-LATENCY-DIAGNOSTIC-HONOR50-20261214.apk
- SHA-256 APK: 624d169ce876856d01075bb505a55b2d73851bc9efb8925272a88c124d77abed
- Размер APK: 71 983 084 байта.
- Сборка: https://github.com/manufact-test/nomusic/actions/runs/49273374111
- Закрытый неопубликованный Draft: https://github.com/manufact-test/nomusic/releases/tag/untagged-61ecdb4a58f3d7e4f91e
- Пакет: pro.celikom.yandex.nativeclonelab.
- VersionCode: 24025542.
- Подпись владельца: 048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf.
- A1-404 Draft и APK сохранить без изменений.

### Новый диагностический TXT

- CELIKOM-A1-Diagnostics-1797248553951.txt
- SHA-256: 3a9dd1b1f86f9b58294c6052c7877acb7c634c6ea845251625085aca46528067
- 411 288 байт, 2 928 строк.
- Внутренний буфер потерял 568 692 байта и 2 458 событий. Подробный разбор, счётчики, временные интервалы и точные выводы: A1-405-OWNER-DIAGNOSTIC-ANALYSIS-20261214.md.
- Не просить владельца заново генерировать этот же файл. Важные выводы уже зафиксированы в документе разбора.

### Что делать следующему чату

1. Прочитать новый документ разбора, этот handoff и обновлённую спецификацию.
2. Внести исправление подписи отсутствующего Publisher ID: ожидание определения песни не должно выглядеть как ошибка API.
3. Разобрать точную точку вызова originalFileInfoApi и найти доказуемый способ раньше привязать Publisher ID к текущей ревизии. Не ставить prefetchProven=true без фактического доказательства и не ослаблять проверки последовательности.
4. Проверить, что после появления точного ID проверка запускается для последней песни, а ответы старых песен отбрасываются.
5. Сократить повторные диагностические записи, чтобы тест из 12+ переключений сохранялся без потери событий.
6. Пройти быстрые переключения A→B→A, «Моя волна» → собственная песня, пауза → ожидание → следующая песня; сохранить блокировку кнопок до точной идентификации.
7. Прогнать полный набор регрессий, собрать одну финальную подписанную APK A1-405 и передать владельцу для проверки на HONOR 50.

### Строгий статус

Не объявлять работу исправленной по одному только исправлению подписи. Нужно устранить задержку получения/привязки идентификатора, сохранить fail-closed кнопки, пройти регрессии и получить реальный PASS владельца на HONOR 50.


## 10. Обязательная интеграция отдельной P0 Account / Passport перед общей APK — 14.12.2026

Пользователь передал завершённую отдельную задачу по повторяющемуся Android Account / Passport access окну. Это обязательная часть той же итоговой owner APK для HONOR 50; отдельную APK для неё НЕ собирать и не передавать.

### Подтверждённая отдельная ветка

- Repository: `manufact-test/nomusic`.
- Account prompt branch: `experiment/android-a1-account-prompt-p0-20261214`.
- Последний документационный HEAD account branch: `3b191e646089c6a532b149b1ed30c79b60e8f921`.
- Runtime fix: `c63ef6c375f4d98fce5b797c96ae11eab860d00f` — PackageManager launcher Activity resolution.
- Workflow/provenance fix: `3431a19067b25d1a194f9221d2139397252a14eb`.
- Android 13 Redroid install/startup: CI run `49285578454`, attempt 2 — PASS.
- Root cause was traced to Android Authenticator / SyncAdapter / SyncManager. Account type and sync authority are separated into clone-owned namespace; PackageManager activity resolution, activity permission, foreign-package filtering and provenance parsing were fixed.
- Redroid proves boot/install/resolve/launch/process/resumed foreground only. Clean Redroid has no owner account, therefore it cannot prove disappearance of the real account grant prompt. Account prompt owner acceptance on HONOR 50 remains OPEN.

### Текущая ветка и интеграционные риски

- Current-song/status branch HEAD: `2f721af663b99f166ca2bcf3672d771d7e1fe106`.
- Account prompt branch HEAD: `3b191e646089c6a532b149b1ed30c79b60e8f921`.
- Общая исходная база обеих веток: `7a0c5fb3d7e204a899cc1d09a563fcafc02d7363`.
- Ветки разошлись: account branch содержит 75 коммитов поверх базы, current branch — 15. Не выполнять blind merge и не перезаписывать один набор файлов другим.
- Подтверждённые конфликтующие файлы: `owner_phone_diagnostic_artifact.py` и `test_owner_build_only_artifact.py`.
- Обе задачи используют идентификатор A1-405 / `CELIKOM_A1_BUILD_OUTPUT_VERSION=405`, но для разных функций. В итоговой ветке нужен один однозначно названный combined owner-test artifact, не два отдельных файла.
- Current branch добавил flavor `diagnostic/final`; account branch требует в build report `passport_sync_config_trial_only=true` и `independent_clone_owned_account_type_trial_only=true`. При объединении сохранить account fail-closed gate и ввести единый combined flavor/output.
- В общей сборке обязательны: `CELIKOM_A1_RESOURCE_NAMESPACE_TRIAL=1`, `CELIKOM_A1_PASSPORT_SYNC_TRIAL=1`, `CELIKOM_A1_OWN_ACCOUNT_TYPE_TRIAL=1`; значение `OWN_ACCOUNT_TYPE_TRIAL=0` из status-only workflow для combined APK недопустимо.
- Сохранить current-branch source version monotonic guard `CELIKOM_A1_SOURCE_VERSION_CODE` и persistent owner signer / UPDATE_EXISTING.

### Обязательный порядок интеграции перед APK

1. Повторно проверить live HEAD обеих веток и их commit ancestry непосредственно перед merge.
2. Создать отдельную integration branch от актуальной current-song/status ветки; исходные две ветки оставить нетронутыми.
3. Перенести account branch целиком с сохранением истории, разрешая конфликты вручную. Не терять account workflows, audit scripts, Redroid install/resume gate, documentation, owner signer/provenance checks.
4. Объединить exporter и tests: один combined A1-405 owner APK; account trial report flags обязательны; отдельная status-only diagnostic APK не выпускается.
5. Объединить build gates: account/authenticator/SyncAdapter/source audit + Redroid install/startup/resumed checks; current-song Java model and trace tests; embedded WebPanel Node tests; A1-392/393/396/397; privacy/buffer and owner signer/provenance checks; x64 compile and ARM13 paired/clone-alone gates where applicable.
6. Проверить source versionCode, package `pro.celikom.yandex.nativeclonelab`, owner signer SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`, ABI, UPDATE_EXISTING, no fresh install, no data reset, no logout.
7. Собрать и передать ровно одну APK. Redroid startup PASS не подменяет HONOR 50 account-prompt acceptance и не считается финальной приёмкой.

Никакой финальной APK не собирать из одной ветки до завершения этой интеграции. Не создавать отдельный Draft/отдельную APK для account prompt. Существующие A1-404 и прежние Draft не удалять и не заменять.
