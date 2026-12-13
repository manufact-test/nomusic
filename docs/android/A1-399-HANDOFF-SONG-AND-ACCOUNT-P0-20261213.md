# A1-399 — handoff: незавершённое исправление song correlation и AccountManager prompt

Дата: 13.12.2026  
Статус: **NOT READY FOR APK / P0 INCOMPLETE.** Это точка продолжения после первых изменений A1-398. A1-397 по-прежнему отклонена владельцем на HONOR 50.

## 1. Репозиторий и точный checkpoint

- GitHub: `manufact-test/nomusic`
- Рабочая ветка: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`
- Последний non-documentation checkpoint перед сохранением: `7377d6f94b424f17066ad61c3e14ee069af851c4`. После него в ветку записаны только handoff-документы; перед работой получить live HEAD.
- Последний runtime code commit: `3a3c1f33e590392cda2b3343ee3a6efca072f4b7`
- Runtime commit с явным prefetch proof: `c625d2442e6903663c2e320642067be73d95f6d0`
- Последний non-documentation commit — CI workflow indentation attempt: `7377d6f94b424f17066ad61c3e14ee069af851c4`.
- Последний функциональный runtime code commit A1-397: `a4b9b20d281bd6701e9227ded988ac5f501cd822`
- Frozen audio baseline: `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261` — FROZEN.

Перед любыми изменениями снова получить live branch HEAD. Не делать reset/rebase и не менять принятые архитектурные решения без доказательств.

## 2. Что уже сделано после A1-398

### 2.1. Song correlation

- В commit `e33f0968ed31b77a26ea9df96f0fbf80b6ac550b` добавлен Java regression для сценария: запрос текущей песни A после playback-state callback ошибочно классифицируется как prefetch следующей песни B.
- Стандартный JVM job на этом commit упал именно на assertion `current A request after playback-state callback must not bind to B by sequence alone` в `NativeCurrentSongTest.java:381`. Это воспроизвело дефект; прежние 7 + 7 + 3 Python tests перед этим прошли.
- В commit `c625d2442e6903663c2e320642067be73d95f6d0` в `PublisherFileInfoRevisionCorrelation.Request` добавлено поле `prefetchProven`.
- Старый overload `record(..., nowMs)` теперь выставляет `prefetchProven=false`; next-song claim пропускает только запросы с явным `prefetchProven=true`, current-song claim не принимает proven-prefetch.
- Тестовые фикстуры настоящего prefetch теперь явно передают `true`. Неоднозначный current-A сценарий оставлен с default false.
- JVM issuer/proxy contract job прошёл на commits `c625d244` и `3a3c1f3`; в нём прошли 7 + 7 + 3 Python tests и `NativeCurrentSongTest` с 159 cases. Это **только unit/static/JVM**, не доказательство реального поведения на HONOR 50.

### 2.2. AccountManager witness

- В commit `3a3c1f33e590392cda2b3343ee3a6efca072f4b7` добавлен read-only witness в существующий `installCloneAccountTypeBridge()`.
- Он перехватывает `AccountManager.getAuthToken(...)` и `getAuthTokenByFeatures(...)`, логирует API overload, clone requester package, Yandex caller package/class/method из ограниченного stack scan, account-type category, process и безопасную категорию flags.
- Оригинальный вызов проходит через `chain.proceed()`; нет подмены результата, токенов, аккаунтов, ownership, permissions или account type.
- В `clone_native_arm13_redroid_gate.py` добавлен bounded summary account witness и категории resumed Activity `ACCOUNT_GRANT` / `ACCOUNT_PICKER`.
- Добавлен тест-файл `test_a1_398_account_auth_token_witness.py`, но его выполнение и интеграция в обязательные CI workflow ещё не доказаны.
- **Фактических runtime событий нового witness пока нет.** Не утверждать, что точный requesting package/API/caller уже установлен.

## 3. Критические незавершённые места — не считать исправленными

### P0-B1. Production prefetch proof не подключён

В актуальном `ExitCallsiteWitness.java`:

- `rememberFileInfoRequestTrackId()` вызывается из issuer-handler path для `known.originalFileInfoApi`.
- После записи запрос вызывает `warmFileInfoGrantFromPublisherTrackId()`. Этот side effect прогревает grant/cache, но сам по себе **не доказывает**, что запрос относится к следующей песне.
- Единственный production вызов `recentFileInfoRequests.record(...)` около строки 5147 использует старый overload без boolean; значит, каждый реальный запрос получает `prefetchProven=false`.
- В production нет места, которое передаёт `prefetchProven=true`.

Следствие: новый guard безопасно запрещает ложную привязку, но реальный next-song prefetch сейчас не может пройти `claimForNextMetadata()`. Это не завершённое исправление 9 FileInfo requests / 1 bound.

Следующая работа:
1. Проследить реальный caller/call path оригинального FileInfo API и найти существующий, уже доказуемый признак именно next-song prefetch.
2. Передавать true только при доказанной принадлежности следующей песне. Не считать доказательством callback order, другой Track ID, название `FILEINFO_REQUEST_PREFETCH_CALL` или сам вызов warm-cache.
3. Если такого доказательства в доступном call path нет — оставить запрос unbound и документировать, какой конкретно источник доказательства отсутствует. Не добавлять новый Track ID source, observer, detector, polling или новый запрос к Яндексу.
4. Сохранить независимость FileInfo grant/cache prefetch и revision correlation.

### P0-B2. Native → WebPanel state consistency ещё не реализована

Проверка актуального кода показывает:

- `NativeCurrentSong.State` содержит revision, но не содержит `ownerEpoch` и монотонный `stateSequence`.
- `NativeCelikomWebPanel.publishSongState()` публикует title, Publisher Track ID, revision, status и canSuggest/canUpload, но не передаёт owner epoch/state sequence.
- JS `renderCurrentSong()` отбрасывает только меньшую revision. Защиты от запоздавшего состояния другого owner epoch или более старого snapshot той же revision нет.
- Предыдущий чат обсуждал такую защиту, но кодовые изменения не были записаны в GitHub. Не считать её сделанной.

Нужно сделать одну согласованную публикацию состояния, в которой title/artist, Publisher Track ID, metadata revision, owner epoch, versionStatus, canSuggest и canUpload относятся к одному snapshot. JS должен игнорировать устаревшие сообщения по owner epoch/revision/state sequence. Если Publisher Track ID не подтверждён для того же snapshot/owner epoch — показывать unknown/checking и держать обе кнопки disabled. Бизнес-правила `canSuggest()` / `canUpload()` не расширять и кнопки принудительно не включать.

### P0-A. Account access prompt пока не локализован

- Новый witness только добавлен в исходники; runtime trigger ещё не пойман.
- В CI clone main не прошёл стабильный startup/resumed gate, поэтому отсутствие события не является доказательством отсутствия вызова.
- Проверить, что `ACCOUNT_AUTH_TOKEN_REQUESTER` (package clone процесса) и `ACCOUNT_AUTH_TOKEN_CALLER_PACKAGE` (Yandex package из stack) действительно позволяют назвать Android requester и фактический Yandex caller без двусмысленности.
- При реальном появлении grant screen связать событие с API overload, caller class/method, process и категорией Activity.
- Если окно вызывается другим API, расширять только точечный read-only witness после доказательства, не blanket-hook всего AccountManager.
- Не удалять аккаунты, не очищать данные, не делать logout, не менять ownership/account type/permissions, не подменять токены и не отключать весь bridge.

## 4. UI и поведенческие регрессии

Проверить и исправить в существующей архитектуре:

- A → B → A.
- «Моя волна» → наши песни → «Моя волна» → наши песни.
- Не менее 12 последовательных переключений.
- Закрыть/открыть CELIKOM и отдельно полный перезапуск процесса.
- Поздние FileInfo и presence callbacks после смены песни/owner epoch.
- Реальный prefetch следующей песни и его привязку только к следующей metadata revision.
- Title/artist, Publisher Track ID, metadata revision, owner epoch, versionStatus, canSuggest/canUpload и обе кнопки должны совпадать.
- При unknown/checking/error обе кнопки disabled. Нельзя оставлять старое enabled состояние после смены owner/song.

Отдельные audio response/source join ошибки не смешивать с version-status UI.

## 5. CI: фактический статус на checkpoint

- `49144814291` — A1-394 на commit `e33f096`: JVM job FAIL на новом Java regression line 381. Это был намеренно добавленный воспроизводящий тест.
- `49145544019` — A1-394 на `c625d244`: JVM issuer/proxy job SUCCESS; native ARM13 job FAILURE.
- `49146178730` — A1-394 на `3a3c1f3`: JVM issuer/proxy job SUCCESS; native ARM13 job FAILURE.
- JVM job на `c625` и `3a3` прошёл 7 + 7 + 3 Python tests, `NativeCurrentSongTest` (159 cases) и дополнительные перечисленные в workflow suites. Это не заменяет native runtime gate.
- `49146178717` — clone-alone differential ARM13 FAILURE: 25 observations, 0 resumed observations, `native_clone_main_75s=false`, FCK response boundary `NO_GO`. Не считать PASS.
- `49146178787` — x64 full private module compile был **IN_PROGRESS** на момент последней проверки; перед продолжением получить итоговый статус.
- `49146244425` — latest account/diagnostic UI isolated workflow на HEAD `7377d6f` FAILURE: `IndentationError: unexpected indent` в inline Python contract, line 297. Предыдущий run `49146178734` на `3a3c1f3` упал с `IndexError: list index out of range` в том же contract. Последний indentation commit не исправил workflow.
- На `3a3c1f3` отдельные observer JVM regressions и read-only module compile прошли; это не product acceptance.
- A1-398 owner build-only был skipped. После A1-397 новая APK не собрана. Draft Release для новой версии не создан.

## 6. Обязательные запреты и критерий завершения

Не трогать:
- внутренний патч Яндекс Музыки;
- MAINLINE-1 и frozen audio baseline;
- decoder/Cipher/AudioTrack и audio response/source join;
- Start, Stop, «Вернуть оригинал»;
- backend/server endpoints;
- промокод;
- «Сохранить диагностику»;
- signer, package identity и способ UPDATE_EXISTING.

Не добавлять новые Track ID sources, generic observers, detectors, polling, альтернативные плееры или новые запросы к Яндексу.

**Не собирать APK сейчас.** Сначала:
1. закрыть production prefetch provenance gap;
2. реализовать atomic ownerEpoch/revision/stateSequence UI publication и fail-closed buttons;
3. получить доказательство реального account prompt trigger либо доказать на целевом runtime, что hook его ловит и prompt больше не вызывается;
4. исправить account CI contract;
5. получить успешные обязательные JVM/static, x64 compile и standard native ARM13 gates без suppression/manual exception;
6. пройти все поведенческие регрессии.

Только после этого — одна приватная UPDATE_EXISTING APK для HONOR 50 через существующий owner build-only workflow и приватный GitHub Draft Release. Product release не публиковать. В финале передать владельцу проверенную APK, SHA-256 и короткий сценарий приёмки.

## 7. Первое сообщение следующему чату — копировать целиком

Продолжаем разработку **CELIKOM Android A1**. Это прямое продолжение. Не начинай с нуля, не меняй архитектуру MAINLINE-1 и не пересматривай принятые решения без доказательств.

GitHub: `manufact-test/nomusic`  
Рабочая ветка: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`  
Checkpoint HEAD: `7377d6f94b424f17066ad61c3e14ee069af851c4`  
Последний runtime code commit: `3a3c1f33e590392cda2b3343ee3a6efca072f4b7`  
Frozen audio baseline: `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261`.

Сначала прочитай:
1. `docs/android/A1-399-HANDOFF-SONG-AND-ACCOUNT-P0-20261213.md`
2. `docs/android/A1-398-HONOR50-OWNER-REJECTED-A1-397-SONG-STATUS-AND-ACCOUNT-PROMPTS-20261213.md`
3. `docs/android/NEXT-CHAT.md`
4. `docs/android/A1-397-SONG-IDENTITY-AND-PRESENCE-CORRELATION-REPAIR-20261213.md` — только история.

**Цель — не закончить очередной диагностикой. Нужно исправить обе реальные проблемы, доказать исправление тестами и только после этого передать одну рабочую приватную UPDATE_EXISTING APK.**

P0-B song correlation:
- Уже доказано, что callback order и отличающийся Publisher Track ID не доказывают prefetch.
- Добавлен `prefetchProven`, но production `rememberFileInfoRequestTrackId()` вызывает `recentFileInfoRequests.record()` без boolean, то есть все реальные запросы сейчас false. Поэтому next-song claim в production не работает. Найди существующий точный call-site признак реального prefetch и передавай true только при доказательстве; не выдумывай эвристику. Если доказательства нет — оставляй запрос unbound и выясни, какой существующий source/call path нужен.
- Затем реализуй согласованную native/WebPanel публикацию по одному snapshot: title/artist, Publisher Track ID, revision, ownerEpoch, stateSequence, versionStatus и обе кнопки. Сейчас State не содержит ownerEpoch/stateSequence, а JS проверяет только revision. Это ещё не исправлено.
- Не сравнивай MediaSession Snapshot.id и Publisher Track ID напрямую.

P0-A account prompt:
- Добавлен read-only witness для `getAuthToken` и `getAuthTokenByFeatures`, но реальный runtime event не пойман. Проверь requester package и Yandex caller class/method; exact API/caller, вызывающий grant screen, пока не установлен.
- Latest account UI workflow #49146244425 всё ещё FAIL по IndentationError line 297; предыдущий #49146178734 падал IndexError. Почини workflow contract и включи тест `test_a1_398_account_auth_token_witness.py` в обязательный CI.
- Не отключай весь AccountManager bridge, не меняй account ownership/permissions/type, не подменяй токены, не удаляй аккаунты, не чисти данные и не выходи из сессии.

CI:
- JVM A1-394 на commits c625 и 3a3 прошёл; 159 current-song cases и другие suites PASS.
- Native ARM13 #49146178717 — NO_GO: 25 observations / 0 resumed, `native_clone_main_75s=false`, FCK response boundary NO_GO.
- x64 compile #49146178787 на момент handoff был IN_PROGRESS — сначала проверь итог.
- Account isolated #49146244425 FAIL. Никакой полный CI PASS пока не достигнут.

Обязательные регрессии: A→B→A; My Wave→our songs→My Wave→our songs; минимум 12 переключений; close/reopen; full process restart; late FileInfo/presence callbacks; настоящий next-song prefetch; точная согласованность названия/исполнителя/Publisher ID/revision/owner epoch/status/обеих кнопок. При unknown/checking/error обе кнопки disabled.

Не трогай патч Яндекс Музыки, MAINLINE-1, frozen audio baseline, Start/Stop/Restore, backend, промокод, «Сохранить диагностику», signer/package identity/UPDATE_EXISTING. Не добавляй новые Track ID sources, generic observers, detectors, polling, альтернативный player или новые запросы к Яндексу.

**APK пока не собирать.** После исправлений — обязательные поведенческие тесты, зелёные JVM/static + x64 compile + standard native ARM13 без suppression/manual exception. Только затем одна приватная UPDATE_EXISTING APK для HONOR 50 и private Draft Release. Product release не публиковать. В конце отдать владельцу APK, SHA-256 и короткую инструкцию проверки.


## Addendum A1-400 — новая передача: Android regression + current song UI (13.12.2026)

**Актуальное подробное ТЗ:** [A1-400 implementation spec](A1-400-IMPLEMENTATION-SPEC-ANDROID-REGRESSION-AND-SONG-UI-20261213.md).

На момент начала сохранения live HEAD был `a951291ecac50da3a5b2669e73a239eaf2666ff1`. Сравнение от `7377d6f94b424f17066ad61c3e14ee069af851c4` до `a951291ecac50da3a5b2669e73a239eaf2666ff1` показало шесть commits, затрагивающих только документацию; runtime application code не менялся. Сам A1-400 создан отдельным documentation commit `3a98017f0ecc4258dfbc744761fcd48ccff0d33b`.

**Основной объём следующей работы теперь сформулирован как две задачи:**
1. Android regression — найти достоверные GOOD/BAD версии по commit/build/device/API/ABI, определить first-bad commit и восстановить минимальный diff.
2. Current song → UI — подключить существующий CELIKOM consumer к уже существующему production event/state path и исправить согласованную публикацию песни/статуса/кнопок.

Не создавать новую систему диагностики, generic observers, detectors, polling, новые Track ID sources или дополнительные запросы к Яндексу. Не начинать третью задачу по переписыванию AccountManager: prompt из A1-399 остаётся safety/acceptance risk, проверяется только по существующим evidence.

Старый раздел «Первое сообщение следующему чату» выше сохраняется как исторический handoff A1-399. Для нового чата использовать полностью готовое сообщение из раздела 11 документа A1-400. Оно заменяет старую передачу по приоритету и объёму работ.

APK пока не собирать. Финальная цель — обе задачи исправлены, обязательные CI и реальные Android checks PASS, затем одна приватная UPDATE_EXISTING APK для HONOR 50 с проверенным SHA-256 и ссылками на provenance.
