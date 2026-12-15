# CELIKOM Android A1-405 — первое сообщение следующему чату / полное ДЗ
Дата: 15.12.2026, обновлено после owner diagnostic

> **Продолжай текущую работу. Не начинай A1-405 с нуля.** Song-status и Android Account / Passport P0 уже объединены в одной рабочей ветке. Повторный merge запрещён. Последняя APK дала подтверждённую runtime-регрессию: поиск песен не работает, а подмена оригинального аудио исчезла. Твоя задача — исправить регрессию, доказать восстановление обеих функций и только после этого готовить следующую единственную combined APK.

## 0. Главная цель CELIKOM A1-405

Нужно довести до рабочего состояния весь основной сценарий, а не только добиться зелёной сборки:

1. **Распознавание песни и Publisher Track ID.** CELIKOM должен получать точную идентичность текущей песни в My Wave и сценарии «Наши песни», корректно проверять наличие версии и показывать правильный статус.
2. **Подмена оригинального аудио.** Для собственной песни с одобренной CELIKOM-версией должна работать подмена оригинального аудиопотока на CELIKOM source. Если версии нет или доказательство не получено, оригинальное воспроизведение должно оставаться безопасным и неизменённым.
3. **Стабильность статуса.** Pause/resume, background, screen lock/unlock, быстрые переходы и повторное открытие WebPanel не должны сбрасывать подтверждённую идентичность, запускать лишний поиск или переносить статус старой песни.
4. **Android Account / Passport P0.** Сохранить уже интегрированное исправление повторяющегося системного Account / Passport окна и отдельно подтвердить, что оно не регрессировало.

Финальная цель — одна проверенная combined owner-signed APK для существующего HONOR 50. Не публиковать приложение и не создавать GitHub Release/Draft.

## 1. Репозиторий и неизменяемые ограничения

- Repo: https://github.com/manufact-test/nomusic
- Единственная рабочая ветка: experiment/android-a1-405-combined-owner-honor50-20261214
- Live HEAD перед этой документационной передачей: 2b0fd7bb49716991e4a8d3ee60b8f6b0c030be89. Это documentation-only HEAD; перед любым действием получи новый live HEAD.
- Последний runtime/source commit: 7b4d37a3a23fc06133042afe7b441? **Не используй этот сокращённый/непроверенный SHA из handoff как команду.** Проверь полный SHA через GitHub. Из предыдущей source audit записи: 7b4d37a3a23fc06133042afe7b441?; полный точный runtime commit должен быть подтверждён live GitHub перед изменением.
- Последний test/contract checkpoint: fbe56332c0bd2ecb911c1c061336552b809be5f7.
- Owner build workflow run #49520320141 запускался с commit 6ce14798dfedf161b80528299efcfa6948f101f0.
- Frozen audio baseline: 3be79daffb46944b3a8fa7dd3f6cc72e7b61e261 — FROZEN.
- Package: pro.celikom.yandex.nativeclonelab.
- Owner signer SHA-256: 048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf.
- Последняя выданная APK имеет versionCode 24025542. Следующая корректирующая версия должна быть выше, с тем же package и owner signer, установка только UPDATE_EXISTING.

### Текущая APK — НЕ ИСПОЛЬЗОВАТЬ КАК РЕЗУЛЬТАТ

Owner build Actions #49520320141: https://github.com/manufact-test/nomusic/actions/runs/49520320141

- Artifact: celikom-a1-405-honor50-apk, ID 16870110245.
- APK SHA-256: fa795953739e27ea91c515e19ff1cb6fd880e4f549260d2280dd844a44fdfabe.
- Size: 72,003,564 bytes.
- Package/versionCode: pro.celikom.yandex.nativeclonelab / 24025542.
- Owner signer SHA-256: 048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf.
- Build and Redroid Android 13 ARM64 startup passed, but this artifact is now associated with a confirmed owner runtime regression. Do not reissue it, do not ask the owner to reinstall it and do not claim product acceptance.

Previous owner approval was used for this build. A new APK may be built only once after the source fix and all gates pass, with a new explicit owner approval. No intermediate or parallel APKs.

### Запреты

1. Не создавать новые ветки, не повторять merge и не трогать исходные ветки.
2. Не менять frozen audio baseline, MAINLINE-1, Cipher, decoder, AudioTrack, renderer/audio routing, Start / Stop / Restore.
3. Не переписывать Account / Passport P0 implementation; сохранить и прогнать его регрессии.
4. Не менять backend, оплату, Firebase/NAV17, системные permissions, package identity или owner signer.
5. Не делать uninstall, clear data/cache, logout, fresh install или изменение Android accounts. Следующая установка — только UPDATE_EXISTING.
6. Не коммитить raw owner TXT, сырые track IDs, названия треков, object addresses, vendor binaries или приватные vendor symbols.
7. Обычные push не должны запускать owner build-and-deliver; сборка только через существующий защищённый workflow после явного разрешения.

## 2. Что уже сделано до регрессии

### 2.1 Combined branch

- Song-status и Android Account / Passport P0 уже объединены в текущей ветке.
- Повторный merge не нужен.
- Существующие account hooks и source code должны сохраниться без переписывания.
- Frozen audio baseline остаётся неизменным.

### 2.2 Song-status lifecycle

В source уже внесены изменения:
- убран автоматический повторный refresh при Activity resume;
- убраны повторные refresh из diagnostic buttons, WebPanel onPageFinished и JS startup;
- убран 15-секундный TTL для повторного использования уже подтверждённого статуса;
- in-flight request/callback проверяет exact MediaSession instance и metadata sequence;
- suspension той же MediaSession сохраняет известную песню/ID/status, но блокирует CTA;
- новая MediaSession не наследует старую идентичность;
- process death не восстанавливает Publisher ID из disk persistence.

Это прошло host regression, но нужно повторно проверить после исправления.

### 2.3 Exact FileInfo Request и MediaSession revision

- Original FileInfo proxy capture создаёт конкретный PublisherFileInfoRevisionCorrelation.Request.
- Request проходит через proxy и Retrofit Call/Response correlation.
- MediaSession hooks фиксируют выбранную active session, metadata sequence, callback sequence, metadata callback sequence и revision.
- Stage B использует exact Request object, а не реконструкцию из raw String.
- Добавлены exact MediaItem/source/Track/Album/creator semantic gates.
- Missing/conflict/stale cases должны оставаться fail-closed.

### 2.4 Signed MediaItem producer witness

- Добавлен generator exact signed-original MediaItem producer target из pinned publisher-signed XAPK.
- Hook installMediaItemSessionProducerWitness() создаёт MediaItemProducerCallFrame с MediaItem, ownerEpoch и callSequence.
- Source evidence проверяет exact MediaItem, original source, Track/wrapper/Album, generation и live PeriodID.
- PublisherFileInfoRevisionJoin требует same-object MediaItem witness и same metadata revision.
- Строгий join компилируется и имеет positive/negative JVM tests.

Но runtime на HONOR 50 показал, что фактическая передача witness не работает. Это теперь P0 blocker, см. раздел 4.

## 3. Какие проверки уже проходили и почему этого оказалось недостаточно

- Bounded signed-original audit Actions #49515758750: SUCCESS как audit, но verdict PUBLISHER_TRACKID_API_ANNOTATIONS_PRESENT_NOT_SOURCE_PROOF. Статический audit не доказал прямой same-Track source relation.
- Full test-only regression Actions #49517331330: SUCCESS.
- Source compile-only Actions #49516915117: SUCCESS; семь private targets сгенерированы, javac BUILD SUCCESSFUL.
- Owner validation Actions #49517330976: SUCCESS; build-and-deliver SKIPPED.
- Combined owner build Actions #49520320141: SUCCESS; одна APK собрана и подписана.
- Redroid Android 13 ARM64 startup: REDROID_ANDROID13_STARTUP_PASS_ACCOUNT_PROMPT_NOT_TESTED.

Это доказывает компиляцию, host tests, упаковку, подпись и startup. **Это не доказывает поиск песен, exact Publisher ID binding, FileInfo response join или реальную подмену аудио.** Старые positive tests вручную прикрепляли MediaItem к synthetic Request и не воспроизводили реальную асинхронную последовательность producer → FileInfo.

## 4. Что сломалось — подтверждённая runtime-регрессия

Полный разбор: docs/android/A1-405-REGRESSION-DIAGNOSIS-20261215.md

Owner report:
- все песни перестали находиться;
- My Wave не проходит проверку;
- в «Наших песнях» пропала подмена оригинального аудио.

В новом owner TXT:
- 5 FILEINFO_CAPTURE и 5 FILEINFO_REQUEST / TRACK_ID_CAPTURED;
- 5 из 5 FILEINFO_MEDIAITEM_FRAME = NO_EXACT_CALL_FRAME;
- FILEINFO_BIND: 38 NO_MATCH / NO_UNIQUE_CURRENT_REVISION_CANDIDATE;
- 4 STRICT_JOIN_UNAVAILABLE и 36 STRICT_JOIN_STALE;
- 7 presence checks пропущены из-за NO_EXACT_PUBLISHER_TRACK_ID;
- последний OWNER_EXPORT_SNAPSHOT — WAITING / NO_EXACT_PUBLISHER_TRACK_ID после 18.459 секунд;
- 5 AUDIO_FCK_PARSE_RESPONSE_HOOK / NO_MATCHING_METHOD; export summary показывает NOT_REGISTERED;
- 10 response observations получили REQUEST_TRACKID_UNSEEN и RESPONSE_NOT_ELIGIBLE;
- 8 Mode1 observations вернули ORIGINAL_NON_OF6_RETURN;
- есть DEFERRED_CURRENT_SETTER_OR_PROOF_MISSING.

В агрегатах также есть отдельные APPROVED / signed grant / audio range events. Не объявляй backend полностью неработающим: проблема в доказательстве и связывании exact current identity, Request, Response и audio source.

### 4.1 Ошибка A — ThreadLocal producer frame не переживает async boundary

В ExitCallsiteWitness.java:
- mediaItemProducerCallStack — ThreadLocal<ArrayDeque<MediaItemProducerCallFrame>>;
- installMediaItemSessionProducerWitness() помещает frame только на время chain.proceed() и удаляет его в finally;
- rememberFileInfoRequestTrackId() позднее вызывает currentMediaItemProducerCallFrame();
- когда FileInfo proxy вызывается после возврата producer method или с другого потока, frame отсутствует;
- все пять реальных FileInfo capture получили NO_EXACT_CALL_FRAME.

Это ключевая ошибка: ThreadLocal не является способом переноса identity через асинхронную работу. Нужно найти точный signed-original causal edge и сделать explicit, bounded, weak-reference identity handoff, который реально переживает async boundary. Не использовать время, title/artist, очередь, порядок, numeric ID или один callback.

Тот же ThreadLocal читается в MediaSession.setMetadata(). Проверь отдельно, что metadata setter witness также не теряется после producer return.

### 4.2 Ошибка B — Call → Response exact link не работает

- После FileInfo proxy сохраняется exact Call instance.
- matchingParseResponseMethodsForInstance() не находит runtime parseResponse method.
- Поэтому exact Request не прикрепляется к Response.
- На реальном runtime 10 response observations не находят Request: REQUEST_TRACKID_UNSEEN / RESPONSE_NOT_ELIGIBLE.

Найди реальный concrete Call/delegate/Response path и правильный exact hook boundary. Сохраняй Request → Call → Response identity. Не сопоставляй по URL, raw ID, времени, порядку или близости событий.

### 4.3 Подмена аудио

Строгий semantic gate и response join сейчас не дают достаточного доказательства для current source. В TXT видны ORIGINAL_NON_OF6_RETURN и DEFERRED_CURRENT_SETTER_OR_PROOF_MISSING. Разбери, как именно эти blockers приводят к отказу Stage B, и проверь Mode0/Mode1/Mode2 и current source setter.

Не обходи semantic gate ради появления подмены. Нужно доказать exact current source и вернуть рабочую подмену без изменения замороженного audio pipeline.

### 4.4 Почему тесты пропустили это

PublisherFileInfoRevisionJoinTest вручную вызывает attachMediaItemWitness() для заранее известного MediaItem. Он проверяет join logic, когда witness уже есть, но не проверяет, может ли реальный async runtime передать его от producer к FileInfo request.

Добавь интеграционный тест, который:
- запускает producer method;
- завершает chain.proceed() и очищает ThreadLocal;
- вызывает FileInfo request позднее и с другого executor/thread;
- проверяет exact identity handoff;
- проверяет missing/different/conflicted/stale/owner mismatch/source-generation/PeriodID cases;
- доказывает, что никакой неверный candidate не получает MATCH.

Отдельно тестируй реальный exact Call → Response handoff и method-not-found.

## 5. Что нужно сделать следующему чату — точное ДЗ

### Этап A — контрольная точка

1. Получить live HEAD единственной ветки.
2. Прочитать этот документ и supporting docs из раздела 8.
3. Проверить commit history, runtime/source commit, test checkpoint и build workflow.
4. Не создавать новую ветку и не повторять merge.
5. Не просить владельца снова ставить старую APK или присылать уже полученный TXT.

### Этап B — исправить Producer → FileInfo / MediaSession witness

1. На pinned signed-original XAPK повторно проследить точный producer method и реальную async цепочку.
2. Установить, где original code сохраняет и передаёт конкретный MediaItem или request object.
3. Реализовать explicit identity handoff, переживающий реальный async boundary. Bounded/weak, exact object identity, ownerEpoch, producer callSequence.
4. Повторно проверять selected MediaSession, metadata revision, Track/wrapper/Album/source, source generation и live PeriodID.
5. Если causal edge не найден — оставить UNAVAILABLE. Не делать unsafe fallback.
6. Добавить тест на producer return → delayed FileInfo invocation и на другой поток.

### Этап C — исправить FileInfo Call → Response

1. Разобрать concrete runtime Call class и delegate chain.
2. Понять, почему matchingParseResponseMethodsForInstance() возвращает пустой список.
3. Найти точный response boundary, где тот же Call возвращает конкретный Response.
4. Сохранить exact Request → Call → Response object identity.
5. Добавить positive/negative tests на exact response, другой response, missing request, conflict, weak-reference collection и method-not-found.
6. Добиться, чтобы реальный FileInfo response был REQUEST_TRACK_MATCH, а не REQUEST_TRACKID_UNSEEN, при этом stale/conflict cases продолжали отвергаться.

### Этап D — восстановить Stage B и подмену

1. Проследить current source setter и точные условия DEFERRED_CURRENT_SETTER_OR_PROOF_MISSING.
2. Разобрать ORIGINAL_NON_OF6_RETURN и переходы Mode0/Mode1/Mode2.
3. Подтвердить positive path: approved current own song → exact Publisher ID → exact FileInfo response/source join → CELIKOM source selected → фактическая подмена оригинального аудио.
4. Подтвердить negative path: no version / invalid grant / stale source → оригинальный playback остаётся рабочим, ложной подмены нет.
5. Не менять MAINLINE-1, frozen baseline, Cipher, decoder, AudioTrack, renderer, routing, Start/Stop/Restore.

### Этап E — полная регрессия

Обязательны:
- Java state/correlation/semantic join и async integration tests;
- Node / embedded WebPanel tests;
- Python source contracts и generator tests;
- A1-392 / A1-393 / A1-396 / A1-397 retained regressions;
- Account / Passport P0 tests;
- full Android module compile;
- x64 и ARM13 gates, paired/clone-alone Redroid where available;
- privacy/diagnostic contracts;
- owner signer/package/version/provenance checks.

Ни один PASS host/Redroid не считать доказательством реальной подмены на HONOR 50.

### Этап F — следующая единственная APK

1. Сначала закрыть этапы B–E.
2. Проверить, что обычный push не запускает owner build.
3. Получить новое явное разрешение владельца на один следующий combined owner build: прежнее разрешение уже использовано для #49520320141.
4. Запустить существующий защищённый workflow ровно один раз. Не создавать диагностическую/промежуточную/параллельную APK.
5. Проверить exact source commit, package, versionCode выше 24025542, owner signer, ABI, SHA-256, размер, artifact provenance и Redroid Android 13 startup.
6. Не создавать GitHub Release/Draft и не публиковать приложение.

### Этап G — проверка владельцем на HONOR 50

У владельца один HONOR 50; не требовать второй телефон. После выпуска новой APK дать прямую ссылку на Actions artifact и коротко объяснить, куда нажать. Установка только UPDATE_EXISTING.

До этой проверки:
- не удалять CELIKOM;
- не очищать data/cache;
- не выходить из аккаунта;
- не менять Android accounts;
- не удалять и не переустанавливать оригинальную Яндекс Музыку.

Проверить:
1. My Wave: 4–6 собственных песен подряд, включая те, которые раньше зависали.
2. «Наши песни»: точное определение песни и фактическая подмена оригинального аудио на CELIKOM version.
3. Песня без CELIKOM version: корректный none/original playback, без ложного approved.
4. Быстрые A → B → A, медленные переключения, pause ≥10 секунд → next.
5. My Wave ↔ «Наши песни».
6. Pause/resume, background/foreground, screen lock/unlock, повторное открытие WebPanel.
7. Отсутствие повторного поиска уже подтверждённой песни и отсутствия бесконечного WAITING при наличии точного ID.
8. Suggest/Upload закрыты без точного ID и допустимого статуса.
9. Account / Passport prompt: не должно быть неожиданного повторного системного окна. Если оно появляется — не нажимать «Разрешить»/«Подтвердить», остановить сценарий и зафиксировать.
10. Оригинальная Яндекс Музыка не должна терять обычное воспроизведение.

Во время диагностического прогона не нажимать Start / Stop / Restore, Suggest, Upload, choose-file или submit. После сценария экспортировать один TXT и приложить короткие наблюдения.

## 6. Критерии готовности

**Song identity:** реальный async witness работает; exact Publisher Track ID привязывается к правильной текущей ревизии; response join точный; нет false bind.

**Audio:** подмена собственной approved песни реально слышна и подтверждена runtime; без approved версии оригинальный поток работает; нет случайного переключения на чужой источник.

**Lifecycle:** быстрые переходы, пауза, background/resume, lock/unlock и WebPanel reopen не теряют подтверждённую identity и не переносят старый status.

**Safety:** все CTA остаются fail-closed; stale/conflict/missing evidence не приводит к MATCH.

**Account / Passport:** интегрированный P0 не регрессировал; owner acceptance получен на HONOR 50.

**Delivery:** одна combined APK, same package/signer, UPDATE_EXISTING, точный provenance и owner PASS.

До всех пунктов статус **NOT ACCEPTED**.

## 7. Что запрещено как «быстрый фикс»

- Убирать hasExactMediaItemWitness() или semantic gate.
- Прикреплять MediaItem по времени, ближайшему callback, queue index, title/artist, media ID или первому кандидату.
- Использовать MediaSession ID вместо Publisher Track ID.
- Считать HTTP 2xx или APPROVED grant достаточным доказательством exact current source.
- Связывать Response с Request по URL/track ID/time.
- Включать prefetchProven=true без доказанного original prefetch callsite.
- Добавлять polling, новый observer, endpoint или второй source of truth.
- Менять frozen audio path или Account / Passport P0.
- Просить владельца снова тестировать старую сломанную APK.

## 8. Supporting documents

1. docs/android/A1-405-REGRESSION-DIAGNOSIS-20261215.md — новый точный разбор регрессии.
2. docs/android/A1-405-CREATOR-FILEINFO-SEMANTIC-AUDIT-20261215.md — статический аудит и runtime semantic gate.
3. docs/android/A1-405-SIGNED-SOURCE-TO-MEDIASESSION-PROOF-GAP-20261214.md — signed producer/source proof и async handoff gap.
4. docs/android/A1-405-NEXT-PASS-EXACT-PUBLISHER-ID-IMPLEMENTATION-SPEC-20261214.md — предыдущая exact Publisher ID implementation spec; использовать с учётом новой регрессии.
5. docs/android/A1-405-THIRD-HONOR50-OWNER-DIAGNOSIS-20261214.md — предыдущая диагностика 16 revisions.
6. docs/android/A1-405-OWNER-DIAGNOSTIC-ANALYSIS-20261214.md — накопленный диагностический журнал, дополнен новой регрессией.
7. docs/android/A1-405-ANDROID-ACCOUNT-PROMPT-P0-INVESTIGATION-AND-REPAIR-SPEC-20261214.md — отдельная Account / Passport P0.
8. docs/android/A1-405-POST-COMBINED-HONOR50-RETEST-PLAN-RU-20261214.txt — новый план проверки после исправления.

**Начинай с source investigation двух провалившихся identity chains. Не начинай с новой APK и не проси владельца снова тестировать текущую.**