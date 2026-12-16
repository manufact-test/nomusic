> **CURRENT ENTRYPOINT — 17.12.2026:** do not follow the historical instructions below as current work orders. The authoritative handoff is [A1-405-NEXT-CHAT-HANDOFF-20261217.md](A1-405-NEXT-CHAT-HANDOFF-20261217.md); the consolidated task/regression history is [A1-405-HISTORY-AND-REGRESSION-LEDGER-20261217.md](A1-405-HISTORY-AND-REGRESSION-LEDGER-20261217.md). This 16.12 audio-restore handoff is historical; its planned 24025560 recovery candidate was later built. Current owner runtime acceptance is not recorded. Verify the live branch HEAD before acting.

---

# CELIKOM Android A1-405 — обязательное восстановление аудиоподмены перед продолжением статусов

**Дата:** 16.12.2026  
**Статус:** P0 AUDIO REGRESSION / NOT ACCEPTED / NO NEW APK YET  
**Репозиторий:** `manufact-test/nomusic`  
**Единственная рабочая ветка:** `experiment/android-a1-405-combined-owner-honor50-20261214`  
**HEAD на момент создания handoff:** `17066ff1a81ac2b4ca1296540b43deebca3e313b`.  
**Последний non-documentation source commit:** `a7b0fcac690fa427666ff9b01c20a82f75c87082`; последующие изменения ветки для этой передачи — только документация. Перед началом работы проверить live HEAD и clean state.  
**Последний source commit owner APK 24025559:** `a7b0fcac690fa427666ff9b01c20a82f75c87082`

> Это единственное актуальное ДЗ следующему чату. Сначала восстановить аудиоподмену от сохранённого frozen audio baseline. К статусам вернуться только после реального подтверждения звука. Не начинать новый статусный эксперимент и не собирать APK до доказанной правки и проверок.

## 0. Первое сообщение следующему чату — выполнить буквально

Продолжаем CELIKOM Android A1-405. Владелец сообщил, что после установки 24025559 статусы вернулись к прежнему поведению, но **наших песен в воспроизведении нет — аудиоподмена не работает**. Это P0-регрессия. Предыдущий чат ошибочно считал 24025557 последней рабочей версией аудио; это утверждение не подтверждено владельческой проверкой звука. Не повторяй эту ошибку.

Сейчас задача не в косметике статусов. Нужно восстановить исходный рабочий аудиотракт из сохранённого baseline `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261`, сохранив отдельно новые status-only функции и уже исправленный Android Account / Passport P0. **Не откатывай всю ветку целиком** и не удаляй новые функции без раздельного анализа: в общих файлах смешаны аудио, статус и Account/Passport.

Сначала прочитай:
1. Этот документ целиком.
2. `docs/android/A1-405-REGRESSION-DIAGNOSIS-20261215.md` — особенно разделы 3–7 и обновлённый addendum 16.12.
3. `docs/android/A1-405-IMPLEMENTATION-CHECKPOINT-20261215.md` — историю source changes после frozen baseline.
4. `docs/android/A1-405-RECOVERY-24025559-ROLLBACK-STATUS-ONLY-20261216.md` — историческая попытка возврата status-only; в нём исправлены ошибочные выводы.
5. `docs/android/A1-405-STATUS-ONLY-THREE-VARIANTS-20261216.md` — статусная работа приостановлена; вариант 3 не начинать.

Не проси владельца повторно объяснять историю и не начинай широкий аудит всего приложения. Не проси его устанавливать несколько промежуточных APK.

## 1. Что сейчас установлено

### 1.1. Owner report

После APK 24025559 пользователь сообщил:
- статусные подписи ведут себя как до последней попытки;
- собственной музыки CELIKOM нет;
- подмена наших песен не работает.

Это **OWNER FAIL по аудиоподмене**. Ни один CI, DTO patch, signed grant, Cipher callback или codec counter не может заменить реальное подтверждение звука владельцем на HONOR 50.

### 1.2. Важное исправление ошибочной предыдущей передачи

**24025557 нельзя считать последней подтверждённой рабочей версией аудио.**

- Диагностика 24025557 (`CELIKOM-A1-Diagnostics-1797433281114.txt`) содержит 7 `AUDIO_FCK_REPLACEMENT / FILEINFO_DTO / PATCHED`.
- Это только факт изменения FileInfo DTO. Он не доказывает, что CELIKOM audio bytes дошли до текущего выбранного источника и были реально услышаны.
- В найденном контексте нет явного owner PASS, что полная песня CELIKOM была слышно подменена в 24025557.
- Аналогично, 24025554 подтверждала распознавание некоторых песен, но не содержит явного подтверждения слышимой подмены.
- Старое утверждение в recovery handoff «24025557 owner-confirmed retained working replacement behavior» было неверным и должно считаться отменённым.

Не использовать 24025557 или 24025559 как доказанный audio rollback baseline.

### 1.3. Сравнение APK 24025557 и 24025559

Оба owner APK были скачаны и сравнены напрямую.

- В каждой внешней APK по 6587 ZIP entries.
- Между ними отличаются только 5 outer entries: `AndroidManifest.xml`, три signing/manifest entries в `META-INF` и вложенный `assets/lspatch/modules/pro.celikom.a1exitwitness.apk`.
- Бинарные SHA вложенного module APK различаются, но после извлечения **все 9 внутренних entries имеют одинаковые SHA-256**, включая `classes.dex`, `classes2.dex`, `classes3.dex`, module manifest и resources.
- `assets/lspatch/origin.apk`, loader и остальные outer entries идентичны.

Следовательно, по содержимому вложенного CELIKOM-модуля 24025559 не содержит нового изменения аудиокода относительно 24025557. Различие ZIP-контейнера module APK не является доказательством изменения классов. Это **не доказывает**, что проблема только в состоянии установки/кэше: runtime-причина ещё не закрыта. Не списывать owner FAIL на установку без доказательств.

### 1.4. Что показывает диагностика 24025559

Файл: `CELIKOM-A1-Diagnostics-1797453109165.txt`, в нём явно зафиксирован `V24025559`.

Санитизированные счётчики:
- `AUDIO_FCK_ORIGINAL_SOURCE_WITNESS / UNAVAILABLE` — 4.
- `AUDIO_FCK_RESPONSE_TRACK / REQUEST_TRACKID_UNSEEN` — 4.
- `AUDIO_FCK_RESPONSE_JOIN`: `RESPONSE_NOT_ELIGIBLE` — 2; `NO_CURRENT_SOURCE` — 2.
- `FILEINFO_BIND`: `NO_UNIQUE_CURRENT_REVISION_CANDIDATE` — 29; `STRICT_JOIN_UNAVAILABLE` — 2; `STRICT_JOIN_STALE` — 7.
- `AUDIO_FCK_REPLACEMENT / FILEINFO_DTO / PATCHED` — 2.
- `AUDIO_CHROMA120_MODE1_ORIGINAL_ROUTE / ORIGINAL_NON_OF6_RETURN` — 8.
- `AUDIO_CHROMA120_MODE0_STAGED_COUPLING / DEFERRED_NOT_ELIGIBLE` — 1.
- `AUDIO_EXO_FIRST_OPEN_CURRENT_SOURCE_GATE / CURRENT_CHILD_PERIOD_FACTORY_NOT_ATTESTED` — 1.
- `AUDIO_EXO_FIRST_OPEN_ARM_GATE / CURRENT_SOURCE_NOT_ATTESTED` — 1.
- `AUDIO_STAGE_B_STATUS / CELIKOM_REPLACEMENT / NOT_CONNECTED` — 1.
- Retrofit Call/parse-response hook discovery также имеет `NO_MATCHING_METHOD`.

В нескольких корреляциях есть `APPROVED`, signed grant и валидный audio range; одна correlation также содержит Cipher passthrough, codec start и AudioTrack play. **Это не доказывает подмену текущего выбранного трека**: exact current-source / request-response binding остаётся недоступным или stale, а альтернативный OF6 route не выбран. Нельзя объявлять звук восстановленным по этим событиям.

Важно: файл `CELIKOM-A1-Diagnostics-1797450053965.txt` относится к **V24025558**, а не к 24025559. Не смешивать их счётчики.

## 2. Канонический audio baseline

**Frozen audio source baseline:**  
`3be79daffb46944b3a8fa7dd3f6cc72e7b61e261`

Это сохранённая в проектной документации принятая точка исходного аудиомеханизма, к которой отсылает `A1-405-REGRESSION-DIAGNOSIS-20261215.md`. Восстановление нужно вести от неё, а не придумывать новый плеер/decoder/AudioTrack и не продолжать наращивать experimental hooks.

Не путать:
- `3be79da...` — frozen audio source baseline для восстановления текущего A1-405.
- BETA48 NAV68 — отдельная архивная positive acoustic checkpoint: владелец услышал короткий beep на «Ау», но это **не подтверждение полной замены песни**. Архивная ветка `archive/android-a1-beta48-nav68-acoustic-positive-20261129`, commit `33393707d7272c3c0065be87a17e3240716010a1`. Её не менять и не использовать вместо frozen A1-405 baseline.
- Не считать APK 24025557/24025559 owner-accepted audio releases.

## 3. Где искать регрессию

Сравнить текущий HEAD с `3be79da...` и отдельно проследить коммиты, которые добавляли или меняли audio-critical paths. Уже известные изменённые/добавленные после baseline файлы:

- `ExitCallsiteWitness.java` — большие изменения producer/MediaItem witness, FileInfo request/response hooks, strict joins, first-open и source binding.
- `FckOkHttpCallContract.java`, `FileInfoCallResponseCorrelation.java`, `FileInfoPlaybackCorrelation.java`, `MediaItemProducerWitnessRegistry.java` — новые/изменённые experimental FileInfo Call/Response и producer-correlation механизмы.
- `NativeEarlySourceLifecycleBridge.java`, `NativeRendererStreamEvidence.java`, `NativeSourceBatchTrace.java`, `StageBAudioEvidence.java` — source setter, selected Period, renderer, Mode0/Mode1/first-open evidence и admission.
- `NativeOwnerControlPlane.java` — смешанный файл: audio grants/control plane вместе с новыми Account/Passport и customer status функциями.
- `NativeCurrentSong.java`, `NativeCelikomWebPanel.java` — смешанные current-song/UI/status/action функции; не откатывать целиком.
- `NativePcmProbe.java`, `NativeTrackIdBetaPolicy.java` — проверить точные изменения относительно baseline.
- `NativeWindowSongPresence.java` и status-only HTTP/JS/tests — статусный слой; сам по себе не является разрешением менять аудио.

Это карта областей для diff, **не готовый список файлов для слепого checkout**. Сначала получить фактический `git diff 3be79da...HEAD` и историю каждого файла. Найти первый commit, после которого владелец перестал слышать замену, насколько это позволяет имеющаяся история и диагностика. Сопоставить его с owner-reported FAIL и реальными runtime gates.

## 4. Обязательное направление исправления

### Этап A — контрольная карта и точное выделение audio scope

1. Проверить branch HEAD, clean working tree и происхождение owner APK 24025559.
2. Составить список всех audio-critical методов/блоков, которые отличаются от `3be79da...`.
3. Разделить изменения на:
   - audio path / FileInfo grant / original source / factory / DataSource / Period / renderer / decoder;
   - status-only UI/request/result/CTA;
   - Android Account / Passport P0;
   - build/diagnostic-only.
4. Не менять файлы, пока не составлена таблица «baseline → текущий код → причина изменения → влияние на audio → решение».
5. Использовать owner TXT 24025559 и сохранённую регрессионную документацию; не коммитить raw TXT.

### Этап B — восстановить исходный аудиомеханизм

1. Вернуть audio-critical логику к точному поведению `3be79da...` минимальными scoped changes.
2. Не откатывать всю ветку или весь module целиком: это может удалить status-only UI и завершённый Account/Passport P0.
3. В общих файлах (`ExitCallsiteWitness`, `NativeOwnerControlPlane`, `NativeCelikomWebPanel`, `NativeCurrentSong`) восстанавливать только audio-owned методы/связи; отдельно сохранять status/UI и Account/Passport изменения.
4. Не сохранять экспериментальные изменения producer→async MediaItem / FileInfo Request→Call→Response / Mode0/Mode1/first-open, если diff показывает, что они заменили или обошли baseline audio path и не доказали корректную работу. Не ослаблять safety guards наугад: восстановить baseline, а не «заставить» gate пройти.
5. Восстановить исходную последовательность:
   - точная выбранная песня/оригинальный source;
   - существующий grant и FileInfo response path;
   - исходный source/Factory/DataSource route;
   - текущий selected Period/renderer;
   - фактическое чтение CELIKOM audio bytes.
6. Не подменять отсутствие точного witness догадками по ID/title/artist/queue/order/time; не брать sibling/prefetch source.
7. Не создавать второй player, новый decoder, AudioTrack sink, PCM injection, polling или новый Yandex detector.
8. Не менять frozen baseline commit, архивную BETA48 ветку, vendor XAPK, production server/DB, платежи или original Yandex installation.

### Этап C — проверки до APK

1. Запустить существующие audio baseline/source tests и релевантные regression tests.
2. Добавить тесты, которые проверяют восстановленные baseline contracts на фактическом пути, а не только счётчики или текстовые markers.
3. Проверить, что status-only слой остаётся отдельным и не меняет audio path.
4. Проверить, что Account/Passport P0 не регрессировал.
5. Проверить diff: аудиокод должен соответствовать baseline там, где это было восстановлено; новые status-only/Account изменения должны быть перечислены отдельно.
6. Android compile + полный test gate должны пройти. CI PASS не является доказательством слышимой подмены.
7. Если восстановление не компилируется или точный audio diff не понятен — остановиться и обновить документацию, не собирать диагностическую APK.

### Этап D — одна recovery APK

Только после этапов A–C:
- одна APK с `versionCode > 24025559` (ожидаемый следующий — 24025560, если установлен 24025559);
- тот же package `pro.celikom.yandex.nativeclonelab`;
- тот же owner signer SHA256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`;
- только `UPDATE_EXISTING`, без удаления приложения и очистки данных;
- проверить source commit, artifact, SHA-256, package, versionCode, signer и прямой APK файл;
- не публиковать release.

### Этап E — owner acceptance на HONOR 50

Проверка должна подтвердить именно слышимую подмену:
1. Известная approved песня CELIKOM в «Наших песнях» — звучит наша версия.
2. Та же/другая известная approved песня CELIKOM через «Мою волну» — звучит наша версия.
3. Песня без CELIKOM-версии — продолжает играть оригинал.
4. Переключение A→B→A, pause/resume и seek не возвращают старый фрагмент/оригинал и не ломают звук.
5. Статусы могут оставаться частично нерешёнными на этом этапе; не расширять задачу до status alias.
6. После результата владельца обновить документацию. Только после реального audio PASS можно возобновлять variant 2 status-only работу.

Не объявлять PASS по DTO_PATCH, signed grant, AUDIO_RANGE, Cipher passthrough, Codec start, AudioTrack play или статусу «Сервис включён». Нужен фактический звук CELIKOM на телефоне.

## 5. Жёсткие ограничения

- Только существующая ветка `experiment/android-a1-405-combined-owner-honor50-20261214`.
- Не создавать новую ветку, PR, merge, rebase или cherry-pick.
- Не откатывать всю ветку на `3be79da...` целиком.
- Не менять архивную BETA48 ветку и frozen baseline commit.
- Не менять Windows/Chrome extension, original Yandex app/XAPK, server/DB, payments, production catalogue.
- Не трогать Android Account / Passport P0, кроме обязательных тестов на отсутствие регрессии.
- Не менять статусный resolver ради восстановления аудио; variant 3 не начинать.
- Не отключать ownerEpoch/revision/Period/source/stale/ambiguity safety guards наугад.
- Не считать 24025557/24025559 подтверждёнными audio-good versions.
- Не выпускать промежуточные APK и не просить владельца многократно устанавливать сборки.
- Не просить удалять CELIKOM, очищать данные, выходить из аккаунта или переустанавливать оригинальный Яндекс.
- Не писать «исправлено», пока владелец не подтвердил звук.

## 6. Что считать завершением этого этапа

AUDIO RESTORE закрывается только после:
- доказанного source diff/rollback к frozen audio baseline;
- успешных regression/compile/test gates;
- одной проверенной owner APK;
- реальной слышимой подмены на HONOR 50 в обоих режимах;
- нормального original playback для песен без версии;
- сохранности Account/Passport P0.

До этого: **AUDIO RESTORE IN PROGRESS / OWNER ACCEPTANCE PENDING**. Статусная задача A1-405 приостановлена, variant 3 не начинать.
