# A1-402 — текущая точка, дополнительные тесты и полное ТЗ на завершение CELIKOM Android A1

Дата обновления: 14.12.2026.
Статус: **PARTIAL / CI PRE-FLIGHT IN PROGRESS / OWNER REJECTED PREVIOUS APK / NO NEW APK**.
Это новая актуальная передача. A1-401 сохраняется как исторический текст с устаревшими SHA/CI.

## 0. Коротко, что произошло после A1-401

- Никакой перестройки MAINLINE-1: frozen audio baseline 3be79daffb46944b3a8fa7dd3f6cc72e7b61e261.
- Исправлен опасный автоматический запрос POST_NOTIFICATIONS при Android 13 activity resume; есть независимые paired ARM13 25/25 PASS и новый clone-alone 25/25 PASS. Это **startup/coexistence**, НЕ проверка пользовательской музыки, AccountManager или audio Stage A.
- Налажена durable current-song identity передача: FileInfo request TTL 120 s больше не должен стирать уже подтверждённый Publisher Track ID из State/WebPanel.
- Runtime последним изменён в 43b6bd2 (точная identity обязательна для обеих CTA). Далее идут только модельные/CI тесты.
- Добавлено исполнение реального embedded NATIVE_JS renderCurrentSong, с дополнительными 12 переключениями, Wave, reopen, fresh restart.
- К моменту этого handoff: JVM на 5b67779 — PASS, последние paired/x64/clone runs на нём ещё требуют финального verdict. **APK не выпускалась.**

## 1. Репозиторий и контрольные SHA

- GitHub: https://github.com/manufact-test/nomusic
- Branch: experiment/android-a1-metrica-init-state-observer-arm13-20261112
- Live code/test HEAD до записи A1-402: 5b67779d0ec179093635f97a30236ebaf60de66a
- Last production runtime code: 43b6bd2f0ddfb1b837e4924aa3833e3dfffea8ae
- Latest song durable identity: 517147c9bbf8d9fcb7c472e23d9f50b75a89cf52
- Android permission lifecycle fix: 8bf7deacfbab089a590f76ef12f1995ba7c8546d
- Existing fixes to preserve: f37774e, 8995ea8, c7a2fbf
- Test-only checkpoints: a2924faa948929c5c4ddbce73606aa00626ce8ef; ded7f040a6fcfd548dca090ec9f2d7148464eee0; 5b67779d0ec179093635f97a30236ebaf60de66a
- Frozen audio: 3be79daffb46944b3a8fa7dd3f6cc72e7b61e261 — NEVER CHANGE.

Подтверждён compare 43b6bd2 → 5b67779: изменялись ТОЛЬКО NativeCurrentSongTest.java, test_a1_397_song_identity_correlation.py и новый webpanel-current-song.test.mjs. Production source не изменился. После записи этого документа HEAD будет новее: сначала fetch branch ref, затем compare.

## 2. Обязательные документы — точные пути

Новый основной документ: docs/android/A1-402-PARTIAL-TESTS-CI-AND-FINAL-EXECUTION-HANDOFF-20261214.md.
Первое сообщение: docs/android/A1-402-FIRST-MESSAGE-FOR-NEXT-CHAT-20261214.md.
Ручной план: docs/android/A1-402-HONOR50-ACCEPTANCE-PLAN-RU-20261214.txt.
Индекс: docs/android/NEXT-CHAT.md.

Первичные ТЗ и результаты пользователя:
- docs/android/A1-401-CURRENT-STATE-AND-EXECUTION-HANDOFF-20261213.md
- docs/android/A1-400-IMPLEMENTATION-SPEC-ANDROID-REGRESSION-AND-SONG-UI-20261213.md
- docs/android/A1-399-HANDOFF-SONG-AND-ACCOUNT-P0-20261213.md
- docs/android/A1-398-HONOR50-OWNER-REJECTED-A1-397-SONG-STATUS-AND-ACCOUNT-PROMPTS-20261213.md
- docs/android/A1-397-SONG-IDENTITY-AND-PRESENCE-CORRELATION-REPAIR-20261213.md
- docs/android/A1-397-HONOR50-OWNER-MANUAL-TEST-RU.txt
- docs/android/A1-396-UPPER-LEVEL-SONG-IDENTITY-PROMO-AND-PASSPORT-HANDOFF-20261213.md
- docs/android/A1-394-FILEINFO-STATUS-RESTORE-HANDOFF-20261213.md
- docs/android/A1-393-PRESENCE-STATE-UI-STABILITY-HANDOFF-20261213.md
- docs/android/A1-392-FILEINFO-PUBLISHER-ID-STATUS-BUTTONS-HANDOFF-20261213.md

Историческая Android forensic / Firebase / NAV17:
- docs/android/ANDROID-A1-METRICA-INIT-STATE-OBSERVER-20261112.md
- docs/android/ANDROID-A1-FIREBASE-PROVIDER-NAMESPACE-HANDOFF-20261113.md
- docs/android/ANDROID-A1-NATIVE-STARTUP-25X25-20261113.md
- docs/android/ANDROID-A1-OWNER-ONBOARDING-CRASH-TRIAGE-20261113.md
- docs/android/ANDROID-A1-NAV17-PASSPORT-PROVIDER-AUTHORITY-FIX-20261114.md
- docs/android/NEXT-CHAT-ANDROID-A1-METRICA-NOSUPPRESSION-ARM13-20261112.md

Старые документы НЕ переписывать задним числом. Любое расхождение закрывать новыми фактическими receipts с SHA/run/job.

## 3. Задача 1 — Android 13 startup/coexistence: доказательства и границы

### Уже сделано
До изменения были NO_GO: #49161981773 на 20cda8e и более ранний #48630847986 на 4ffe74f (25 observations / 0 resumed; без crash). #48666419494 на 7cc27a2 — тоже native NO_GO. Не путать с Android guest boot failure #48517441240 и compile failure #48636615988.

Коммит 44774d9 (A1-362) ранее включил цепочку onActivityResumed() → NativeCelikomNotification.ensurePermission() → activity.requestPermissions(POST_NOTIFICATIONS). На Android 13 это потенциальный системный foreground-disrupting prompt. Коммит 8bf7deacfbab089a590f76ef12f1995ba7c8546d удалил auto request, оставив уведомление только с уже выданным разрешением. Наличие этого механизма в BAD-коде и отсутствие после фикса проверены; его точное причинное влияние на все исторические NO_GO не следует преувеличивать, особенно при старых loader/module NOT_SEEN — Android runtime причинность надо читать по полным logs.

Paired original-first native ARM13:
- #49165088601 @ 8bf7dea — SUCCESS, original stable, cloned beside original, 25/25, entry/pipeline/FCK registrations, permanent owner signer, UPDATE_EXISTING.
- #49168239711 @ 8fac6c6 — SUCCESS, аналогичный paired gate.
- #49169235820 @ 6ed7377 — SUCCESS paired; native_clone_main_75s=true, publisher stable before and after, owner signer PERSISTENT_OWNER_SIGNER, verified=true, FCK response boundary PASS. Stage A=NO_GO обозначает, что реальная аудиоподмена вне этой проверки и НЕ принята.
- #49173073481 @ ded7f04 — SUCCESS clone-alone differential 25/25, FCK PASS, publisher intentionally absent, signer disposable; НЕ paired/product approval.
- #49173073502 @ ded7f04 — итог SUCCESS: JVM SUCCESS; paired native job 151268380502 SUCCESS, 25/25 resumed, original publisher stable, permanent owner signer verified, UPDATE_EXISTING, FCK PASS, Stage A audio NO_GO. Артефактов APK нет.
- #49174332336 @ 5b67779 — JVM job SUCCESS; paired native на момент записи документа IN_PROGRESS.
- #49174332196 @ 5b67779 — clone-alone IN_PROGRESS.
- #49174332245 @ 5b67779 — x64 full module compile QUEUED; не называть PASS.
- #49174332256 @ 5b67779 — SUCCESS: read-only module compile; owner-update job SKIPPED. Это НЕ финальная owner APK и не x64 full private module compile.
- #49174332217 @ 5b67779 — private owner APK workflow SKIPPED (не запускали экспорт); APK нет.

Все актуальные run IDs:
https://github.com/manufact-test/nomusic/actions/runs/49174332336
https://github.com/manufact-test/nomusic/actions/runs/49174332196
https://github.com/manufact-test/nomusic/actions/runs/49174332245
https://github.com/manufact-test/nomusic/actions/runs/49174332256
https://github.com/manufact-test/nomusic/actions/runs/49173073502
https://github.com/manufact-test/nomusic/actions/runs/49173073481
https://github.com/manufact-test/nomusic/actions/runs/49169235820

### Что осталось
1. Сверить окончательные status/conclusion каждого run, его head_sha, отдельные jobs/steps/logs/artifacts и запретить неверный PASS от пропущенного native job.
2. Для NO_GO выяснить категорию: guest boot/compile/own module loader/lifecycle/crash/account permission/other. Не делать общий rollback.
3. Проверить paired original-first + clone-alone отдельно, отличать permanent owner signer от disposable diagnostic.
4. Полный x64 compile и isolated account UI/security suite должны пройти на точном актуальном code SHA.
5. ARM13 startup НЕ доказывает отсутствие системного AccountManager prompt на HONOR 50; не переписывать Passport/AccountManager наугад и не запускать обходы Android grants.

## 4. Задача 2 — Current song → WebPanel: реально существующая цепочка

Yandex MediaSession setMetadata / setActive / setPlaybackState (read-only);
ExitCallsiteWitness.publishCurrentCustomerMediaSession();
existing FileInfo proxy argument Query(trackId), rememberFileInfoRequestTrackId(), recentFileInfoRequests.record(), bindPendingFileInfoRequestTrackId();
NativeCurrentSong.State (immutable current song + bound Publisher Track ID + revision + ownerEpoch + stateSequence);
NativeOwnerControlPlane currentPublisherTrackIdForRevision(), presence/grant checks;
refreshCustomerSongStatus() → existing tracks/version-status?service=yandex&track_id=<Publisher ID>;
NativeCelikomWebPanel.publishSongState() → actual embedded NATIVE_JS renderCurrentSong() → title/status/canSuggest/canUpload.

### Исправления в source
- f37774e: current A после playback callback связывается по metadataCallbackSequence, а не по общему callbackSequence.
- 8995ea8 + c7a2fbf: immutable owner-scoped state, revision+epoch+sequence guards, сброс чужого Publisher Track ID и signed approval.
- 517147c9: краткоживущий FileInfo request TTL (120 s) больше не стирает уже привязанный state Publisher Track ID; WebPanel берёт identity из текущего state, а не из expiring registry.
- 43b6bd2: обе song CTA fail-closed без exact Publisher ID; MediaSession ID не подменяет Publisher ID.
- Production prefetch provenance НЕ доказана: текущий record() использует legacy overload prefetchProven=false. Ambiguous B prefetch остаётся непривязанным, пока нет реального точного признака. Не выводить признак из имени метода, timing, другого trackId или cache warm-up.

### Дополнительные тесты A1-402
Коммиты a2924faa/ded7f040: исполняется actual Java-embedded NATIVE_JS-функция renderCurrentSong (распаковывается из NativeCelikomWebPanel.java), не просто статика.
Коммит 5b67779d: +3 группы поведенческих сценариев в existing webpanel-current-song.test.mjs:
- 12 реальных последовательных вызовов рендера A → Wave B → C → A, у каждого revision/stateSequence/ownerEpoch/versionStatus и late old callback (не смешивать с phone testing!);
- закрытие / новый WebPanel renderer / единый B snapshot;
- процесс рестартован / нет старой ID / оба CTA остаются disabled до новой exact ID + NONE.
Также +2 статических safety tests существующего production source: нет requestPermissions() в onActivityResumed/NativeCelikomNotification, а публикация gated by POST_NOTIFICATIONS grant и NotificationManager.areNotificationsEnabled.

В workflow #49174332336 JVM job 151272226605 = SUCCESS, тесты A1-397 7/7 PASS, Java NativeCurrentSongTest 190 PASS. Эти тесты НЕ являются runtime доказательством работающего FileInfo на HONOR 50 или фактического отсутствия AccountManager prompt.

### Что осталось
1. Проверить production FileInfo request mapping на реальном источнике, не только модельные helper tests. Зафиксировать точный current ID→revision→owner scope→presence→WebPanel data.
2. Подтвердить, что даже при 9 request / 1 binding, описанных в A1-398, отсутствие корреляции приводит к безопасному unknown, а не ложной версии или доступной кнопке.
3. Пройти реальные A→B→A, Wave→our→Wave→our, минимум 12 переходов, reopen и FULL app restart. Сравнить title/artist/versionStatus/CTA каждой текущей песни; late requests не должны портить новую.
4. Оставить fail-closed при unknown/checking/error, не выдавать NONE/approved без реального доказательства.
5. Если найдётся конкретный failing production path — один узкий логический commit+regression test; НЕ добавлять другой ID источник, generic observer, новые запросы Яндекса или polling.

## 5. Отдельный safety risk: AccountManager prompt

A1-398 владелец наблюдал системные account-access запросы. Witness фиксировал активность bridge, включая QUERY/CONSTRUCTOR STOCK_TO_OWN и отказы CLONE_OWN add account. Но точное место Android grant prompt не доказано. Важное различие: устранение POST_NOTIFICATIONS auto request относится к уведомлению, НЕ автоматически устраняет AccountManager/account-access prompts.

Не изменять system account type, account ownership, Passport/provider, permission grants, tokens или signer без отдельного конкретного runtime evidence. При повторном запросе на HONOR 50 — owner acceptance FAIL; не обходить security, не просить владельца предоставлять неизвестный доступ.

## 6. Пошаговое следующее выполнение (НЕ только диагностика)

**Этап A: live state**
- Получить текущий branch HEAD и compare от 5b67779 / 43b6bd2.
- Проверить complete runs #49174332336, #49174332196, #49174332245, #49174332256, #49173073502; собирать job-level reports, не обобщённый зелёный значок.
- При red найти точную проблему, исправить минимально и повторить тот же gate.

**Этап B: source + behavior**
- Пройти точную top-level native/current song event chain из раздела 4.
- Добавить/исправить только конкретный failing case, если есть; existing test harness уже проверяет JS напрямую.
- Не трогать архитектуру, frozen audio, Start/Stop/Restore, промокод, диагностику, backend.

**Этап C: технический acceptance preflight**
- JVM/static/security PASS на текущем source SHA.
- x64 full private module compile PASS на том же source SHA.
- native ARM13 paired original-first: 25/25 foreground/resumed, original stable, FCK hooks, permanent owner signer, UPDATE_EXISTING, no bypass/suppression.
- clone-alone differential отдельно PASS и не заменяет paired.
- Проверить отличия CI от реального HONOR 50 (Android API/ROM/account state).
- Ни one skipped native, ни Stage A NO_GO по аудио не выдавать за успешное воспроизведение.

**Этап D: одна приватная APK**
Только после зелёного технического preflight, использовать исключительно существующий owner build-only .github/workflows/android-a1-388-owner-build-only.yml. Ровно одна owner-test APK, не промежуточная diagnostic. Убедиться в exact package pro.celikom.yandex.nativeclonelab, UPDATE_EXISTING, permanent certificate SHA-256 048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf и соответствии установленной версии, ABI, reproducible artifact SHA and source provenance. Выпустить только приватный unpublished GitHub Draft Release, скачать APK обратно и проверить SHA-256. Никакого продукта в публичный релиз и никакого ухода в новую ветку.

**Этап E: ручной HONOR 50 owner acceptance**
Пользователь не может подтвердить phone behaviors до APK; поэтому разграничить technical CI PASS (до сборки) и owner PASS (после установки этой одной APK). Прогнать docs/android/A1-402-HONOR50-ACCEPTANCE-PLAN-RU-20261214.txt. До результатов владельца честно писать OWNER NOT TESTED; после FAIL не объявлять проект исправленным.

## 7. Запреты
- Не менять MAINLINE-1/audio, включая Cipher, decoder, playback pipeline, frozen baseline, source join, Start/Stop/Restore.
- Не менять package, signer, owner account, Passport, Firebase/NAV17 и Metrica resource route без exact evidence.
- Не добавлять Track ID угадывание, generic observer, polling, вторые music sources, новые backend endpoints, диагностические APK.
- Не делать uninstall, data reset, logout, неизвестные системные permission prompts или обходы Android security.
- Не публиковать public/product Release.

## 8. Что является PASS, а что пока НЕ является

| Часть | Фактически есть | Ещё требуется |
| --- | --- | --- |
| Android paired startup | #49165088601 / #49168239711 / #49169235820 SUCCESS; 25/25 | Финальный paired #49174332336, затем phone acceptance |
| Android clone-alone | #49173073481 SUCCESS 25/25, disposable signer | Финальный #49174332196, не заменять paired |
| Current song model | 190 Java cases + 7 Python/Node A1-397 suite PASS | Реальные song transitions и WebPanel на HONOR 50 |
| Android 13 notification auto permission | Source fix 8bf7dea + 2 новые static safety checks PASS | Phone: отсутствие нежелательных системных окон |
| AccountManager prompt | Исторические owner evidence в A1-398 | Проверка на HONOR 50; это отдельный риск |
| x64 current HEAD | Ожидается #49174332245 | Подтверждённый compile success |
| APK | Не создавалась, private owner run SKIPPED | После полного technical preflight: one signed UPDATE_EXISTING APK, checksum и Draft |
| Owner acceptance | A1-397 отвергнута | A1-402 phone acceptance для одной новой APK |

Полный текст для следующего чата сохранён отдельно: docs/android/A1-402-FIRST-MESSAGE-FOR-NEXT-CHAT-20261214.md.
