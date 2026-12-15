# CELIKOM Android A1-405 — первое сообщение следующему чату / полное ДЗ
Дата передачи: 15.12.2026
Статус: P0 REGRESSION / NOT ACCEPTED

## 0. Начинай с выполнения, не с нового исследования

Продолжай текущую работу CELIKOM Android A1-405. Не начинай проект заново, не пересобирай историю веток и не трать чат на широкое самоизучение, повторные DEX-сканирования или новые планы исследований.

Твоя задача — исправить конкретную регрессию: CELIKOM перестал находить песни, а в разделе «Наши песни» исчезла подмена оригинального аудио. В этой передаче уже собраны симптомы, точные счётчики, исходные причины, изменённые файлы, CI и следующий список действий. Прочитай этот документ и два указанных supporting docs, затем выполняй ДЗ по порядку.

**Не объявляй задачу решённой по зелёной сборке.** Требуются реальная exact identity, рабочий FileInfo response join, восстановленная Stage B подмена и приёмка на HONOR 50.

## 1. Единственные рабочие координаты

- Репозиторий: manufact-test/nomusic
- Рабочая ветка: experiment/android-a1-405-combined-owner-honor50-20261214
- Кодовый checkpoint перед этим documentation update: 1f1b80398c9976bedaae938e9ea84f4388561b17
- После документационного коммита HEAD изменится только из-за docs. Получи live HEAD перед первым действием.
- Никаких новых веток, повторных merge, cherry-pick из исходных веток или параллельных APK.
- Song-status и Account / Passport P0 уже объединены. Passport P0 завершён и вне текущего объёма. Сохраняй его код без изменений; не расследуй и не переписывай его повторно.
- Frozen audio baseline: 3be79daffb46944b3a8fa7dd3f6cc72e7b61e261 — FROZEN.
- Package: pro.celikom.yandex.nativeclonelab.
- Owner signer SHA-256: 048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf.
- Последняя выданная версия: versionCode 24025542. Следующая корректная APK должна иметь более высокий versionCode, тот же package и owner signer, установка только UPDATE_EXISTING.

## 2. Что должно работать в итоге

1. My Wave и «Наши песни» распознают точную текущую песню, а не случайный или предыдущий Track.
2. Publisher Track ID связывается с exact текущим MediaItem, Track, Album, source, live PeriodID и той же MediaSession metadata revision.
3. CELIKOM корректно проверяет наличие своей версии и показывает правильный статус.
4. Для approved own track реально играет CELIKOM audio source вместо оригинального.
5. Если версии нет, grant недействителен или identity не доказана — оригинальное воспроизведение остаётся нетронутым, ложной подмены нет.
6. Быстрые переключения, pause/resume, background, screen lock/unlock и повторное открытие WebPanel не переносят старый ID/status.
7. Suggest/Upload остаются fail-closed без exact Publisher ID и допустимого статуса.

## 3. Что уже было сделано до этой регрессии

- Song-status и Android Account / Passport P0 объединены в этой ветке; повторный merge не нужен.
- Сохранены neutral identity-wait label и строгие Suggest/Upload gates.
- Сохранены exact MediaSession instance, metadata sequence, callback sequence, metadata callback sequence, revision и ownerEpoch checks.
- Добавлены exact FileInfo Request capture и strict PublisherFileInfoRevisionJoin.
- Добавлен signed MediaItem-session producer witness и source checks для Track/wrapper/Album/source/generation/live PeriodID.
- Добавлены positive/negative JVM tests semantic join.
- Владелец уже предоставил диагностический TXT, который выявил runtime regression. Не проси его повторно отправлять тот же файл и не проси ставить старую APK.

## 4. Что сломалось — конкретные подтверждённые симптомы

Источник: docs/android/A1-405-REGRESSION-DIAGNOSIS-20261215.md. Сырые owner TXT и приватные данные в Git не добавлять.

Owner report:
- ни одна песня не находится;
- CELIKOM показывает «невозможно найти песню / подождите или повторите»;
- My Wave не даёт ожидаемого результата;
- в «Наших песнях» пропала подмена оригинального аудио.

Счётчики из предоставленной диагностики:
- FILEINFO_CAPTURE / CAPTURED: 5.
- FILEINFO_REQUEST / TRACK_ID_CAPTURED: 5.
- FILEINFO_MEDIAITEM_FRAME / NO_EXACT_CALL_FRAME: 5 из 5.
- FILEINFO_BIND / NO_MATCH: 38.
- STRICT_JOIN_UNAVAILABLE: 4; STRICT_JOIN_STALE: 36.
- PRESENCE_DECISION / NO_EXACT_PUBLISHER_TRACK_ID: 7; ещё 2 пропуска NO_CURRENT_SNAPSHOT.
- AUDIO_FCK_PARSE_RESPONSE_HOOK / NO_MATCHING_METHOD: 5; export summary NOT_REGISTERED.
- AUDIO_FCK_RESPONSE_TRACK / REQUEST_TRACKID_UNSEEN: 10.
- AUDIO_FCK_RESPONSE_JOIN / RESPONSE_NOT_ELIGIBLE: 10.
- AUDIO_CHROMA120_MODE1_ORIGINAL_ROUTE / ORIGINAL_NON_OF6_RETURN: 8.
- Зафиксирован DEFERRED_CURRENT_SETTER_OR_PROOF_MISSING.

В diagnostics присутствуют и отдельные APPROVED / signed grant / audio range events. Не объявляй backend полностью неработающим: это не объясняет отсутствие exact identity и response correlation.

## 5. Причина A — producer MediaItem witness теряется до FileInfo

Текущий producer hook создаёт MediaItemProducerCallFrame и кладёт его в ThreadLocal stack только вокруг chain.proceed() внутри signed producer method. В finally frame удаляется.

Позднее rememberFileInfoRequestTrackId() пытается получить currentMediaItemProducerCallFrame(). Реальный FileInfo proxy вызов приходит после возврата producer method или на другом потоке. Владелец получил NO_EXACT_CALL_FRAME на всех пяти запросах.

Это не лечится ослаблением gate. Нельзя использовать время, title/artist, queue index, порядок событий, numeric ID, совпадение MediaSession ID, callback proximity или «первый подходящий» candidate.

Дополнительная narrow signed-original проверка в Actions #49564414129 прошла как запуск аудита, но её содержательный verdict отрицательный:
MEDIAITEM_FIELD_REGISTER_FLOW_NOT_PROVEN.
Аудит не подтвердил точный register/field handoff от producer MediaItem к shared metadata owner: нет direct producer call, точного receiver/owner match и field writer. Не называй этот workflow PASS доказательством identity — PASS означает только, что audit корректно отработал.

**Задача:** найти и реализовать только конкретную identity-preserving передачу, которую можно доказать по реальному коду и объектам. Если точного causal edge нет, результат должен оставаться UNAVAILABLE. Не подделывать MATCH ради появления статуса. Не повторять широкие аудиты: используй уже полученный отрицательный результат и точечно проверь только фактические методы/объекты, необходимые для реализации.

## 6. Причина B — FileInfo Request → Call → Response

Старая реализация сохраняла Retrofit Call, но runtime discovery parseResponse давал NO_MATCHING_METHOD. Поэтому Response не мог получить exact Request и десять наблюдений были REQUEST_TRACKID_UNSEEN / RESPONSE_NOT_ELIGIBLE.

### Что изменено в текущем коде

В коммитах 244fd6537525df1bb5c11c4b954cae82b95d6fce, 6c7b304d5b7f6d7f387a7c8a942950602e227f1c, fcedad86bec61c40216bc6a2fee82a6331371148, 514d8bb5eb0f05088f4d3183b94286bb408c1ea6 и bf2eb3839369ed33a079ab0e9b9f72e1154e68e9:
- FileInfoCallResponseCorrelation хранит отдельные weak identity links для Retrofit Call, raw OkHttp Call и Response.
- Разные точные delegate Call objects могут относиться к одному и тому же Request; конфликт возникает, если один и тот же Call/Response object пытаются привязать к разным Request.
- FckOkHttpCallContract выбирает exact сигнатуры и ограниченную delegate chain; не использует имена обфусцированных методов как критерий.
- Добавлены hooks OkHttpClient.newCall, raw OkHttp Call.enqueue/execute, callback onResponse, Retrofit Response constructor/body и export summary.
- Original Retrofit Response constructor вызывается ровно один раз; диагностическая обработка не должна вызывать оригинал повторно.
- Ошибки диагностических hooks изолированы protective/fail-safe обработкой.
- В последнем коммите bf2eb383 добавлены hooks Retrofit Call.enqueue/execute. Это важно: Retrofit proxy возвращает Call раньше, а raw OkHttp Call обычно создаётся позже внутри enqueue/execute. Request scope теперь должен охватывать именно этот execution boundary, чтобы OkHttpClient.newCall увидел исходный Request.
- Добавлен тест, моделирующий возврат из API proxy, последующий Retrofit execution, создание raw Call и response callback на другом потоке.

### Что ещё обязательно доказать

Не считай цепочку исправленной только потому, что JVM test зелёный. Проверь на реальном runtime:
1. exact FileInfo proxy Request → exact Retrofit Call/delegate;
2. поздний Retrofit enqueue/execute → scope содержит именно этот Request;
3. OkHttpClient.newCall → получен raw Call и он связан с тем же Request;
4. raw Call callback/execute → получен exact raw Response;
5. Retrofit Response constructor получает тот же raw Response и видит exact Request;
6. response join даёт REQUEST_TRACK_MATCH для реального FileInfo, а missing/conflict/stale остаются fail-closed.

Никаких join по URL, track ID, времени, порядку, тексту ответа или близости событий. Если конкретная runtime сигнатура не найдена, не объявляй hook зарегистрированным по одному лишь наличию класса. Логи должны отдельно показывать registration и реальные capture/link counters.

## 7. Что сделано в этом чате и текущие CI

### Последние кодовые изменения

- 244fd653 — отдельная correlation model и tests для Retrofit/OkHttp Call/Response.
- 6c7b304d — первоначальный response boundary, single-call constructor handling.
- fcedad86 — исправлена readiness tracking ошибка в OkHttp hooks.
- 514d8bb5 — fail-safe handling, exact Response mapping и constructor invocation ровно один раз.
- bf2eb383 — правильный scope вокруг Retrofit enqueue/execute, чтобы поздний OkHttp newCall получил exact Request.

### CI

- Actions #49565222754 — SUCCESS, test-only на bf2eb383:
  - 247 current-song/state/stale-action/version cases;
  - PublisherFileInfoRevisionJoin tests;
  - FileInfoCallResponseCorrelation tests;
  - FckOkHttpCallContract tests;
  - 90 trace/correlation/privacy/dedup/buffer cases;
  - 9 diagnostic policy checks;
  - 16 strict Track ID link cases;
  - 4 FileInfo proxy resolution cases;
  - embedded WebPanel A-B-A/Wave(12), reopen, restart, checking and fail-closed CTA scenarios;
  - retained A1-392 / A1-393 / A1-396 / A1-397 regressions.
- Actions #49564414129 — SUCCESS, Android source compile-only на 514d8bb5; BUILD SUCCESSFUL, без APK. В том же run содержательный audit verdict — MEDIAITEM_FIELD_REGISTER_FLOW_NOT_PROVEN.
- Actions #49565222855 — SUCCESS на bf2eb383: pinned XAPK проверен, семь ephemeral private targets сгенерированы, Android javac BUILD SUCCESSFUL, cleanup выполнен. Это compile-only, без APK.
- Actions #49565222922 — workflow validation SUCCESS, но build-and-deliver SKIPPED; artifacts пустые. APK не собиралась и не выдавалась.
- Промежуточный compile run #49564114144 на 6c7b304d завершился ошибкой компиляции; readiness variable была исправлена в fcedad86 и последующие source compile на 514d8bb5 прошли. Не возвращай старую ошибку.

Важно: название push workflow само по себе не означает выпуск APK. В #49565222922 build-and-deliver был SKIPPED. **15.12.2026 владелец дал постоянное разрешение на целевые диагностические/проверочные сборки при необходимости.** Нельзя выпускать бессмысленные версии; для A1-405 разрешена одна конкретная owner-test сборка актуального checkpoint после test/source PASS, UPDATE_EXISTING only. Release или публикация не разрешены.

## 8. Точное ДЗ следующему чату

### Этап 1 — зафиксировать готовую стартовую точку
1. Получить live HEAD.
2. Зафиксировать уже полученный SUCCESS Actions #49565222855 для bf2eb383: javac BUILD SUCCESSFUL, cleanup complete, NO APK. Повторять compile без изменения кода не нужно.
3. Если compile упал — исправить только конкретную compile ошибку, добавить тест и повторить source compile-only. Не запускать APK delivery.
4. Проверить, что private generated targets и build output удалены workflow cleanup.
5. Зафиксировать точный compile result в checkpoint doc.

### Этап 2 — закончить exact Request / Call / Response
1. Проверить actual hooks на Retrofit enqueue/execute и OkHttp newCall.
2. Убедиться, что request scope не теряется между API proxy return и поздним Call execution.
3. Убедиться, что raw Call и raw Response связываются по объектной identity.
4. Проверить Retrofit Response constructor/body получает тот же Request.
5. Добавить/сохранить negative cases: missing Call, different Response, duplicate/conflict, collected weak reference, method-not-found, wrong callback signature.
6. Добавить безопасные runtime counters для registration vs actual capture; никаких raw IDs или приватных данных.
7. Если runtime target не найден — зафиксировать NO_MATCH/UNAVAILABLE, не маскировать его под REGISTERED.

### Этап 3 — закрыть producer → async MediaItem witness
1. Использовать текущий результат MEDIAITEM_FIELD_REGISTER_FLOW_NOT_PROVEN и уже имеющиеся generated target/audit.
2. Не повторять broad DEX scan и не писать новое исследовательское ТЗ.
3. Точечно реализовать exact object handoff только если существует конкретный доказуемый original field/request path.
4. Handoff должен переживать producer return и другой поток, иметь bounded lifetime/weak identity, ownerEpoch и callSequence, а перед использованием повторно проверять current source, generation, live PeriodID, Track/wrapper/Album, selected MediaSession и revision.
5. Missing, collected, stale, conflicting или wrong-owner evidence всегда остаётся UNAVAILABLE.
6. Добавить integration test: producer returns → ThreadLocal cleared → later FileInfo call on another executor → exact MediaItem still resolves only through real handoff. Не ограничиваться ручным attachMediaItemWitness() на synthetic Request.

### Этап 4 — восстановить Stage B и аудиоподмену
1. Проследить точные условия DEFERRED_CURRENT_SETTER_OR_PROOF_MISSING.
2. Разобрать ORIGINAL_NON_OF6_RETURN и Mode0/Mode1/Mode2.
3. Исправить только недостающий current-source/identity join; не менять frozen audio pipeline.
4. Positive test: approved own track → exact Publisher ID → exact FileInfo Response → current source proof → CELIKOM source selected.
5. Negative test: no CELIKOM version / invalid grant / stale source → оригинальный source продолжает играть без ложной подмены.
6. Не считать APPROVED/grant/audio-range counters доказательством реальной подмены. Нужен фактический source handoff.

### Этап 5 — полный технический gate
- Java model/state/correlation/semantic tests.
- Producer async integration test.
- FileInfo Call/Response exact identity tests.
- Actual embedded WebPanel scenarios.
- A1-392, A1-393, A1-396, A1-397 retained regressions.
- Owner artifact/provenance/signer contracts.
- Android source compile-only с pinned signed original и ephemeral target cleanup.
- Полный module build/provenance/Redroid startup — только в существующем защищённом owner workflow по ранее данному разрешению на необходимую проверочную сборку.
- Никаких пустых и повторных APK: каждый запуск должен закрывать конкретный нерешённый runtime-вопрос, с зафиксированным checkpoint.

### Этап 6 — одна owner APK и HONOR 50 acceptance
Только когда этапы 1–5 действительно PASS:
1. Разрешение на обоснованную проверочную сборку уже получено владельцем 15.12.2026. Не переспрашивать разрешение на диагностический APK при конкретной необходимости; не создавать версию просто для отчёта.
2. Собрать ровно одну APK с versionCode выше 24025542, тем же package и owner signer, UPDATE_EXISTING only.
3. Проверить SHA-256, размер, signer, package, versionCode, provenance и один Actions artifact. Не создавать Release/Draft Release.
4. Владелец устанавливает её на существующий HONOR 50 только поверх установленной CELIKOM. Не удалять приложение, не очищать data/cache, не выходить из аккаунта и не менять Android accounts.
5. Проверить My Wave, «Наши песни», approved own track, track без версии, быстрые A-B-A переключения, pause/resume, background, lock/unlock и повторное открытие WebPanel.
6. Получить один полный diagnostic TXT и короткое подтверждение, что реально звучала CELIKOM версия, а не оригинал.
7. Только после этого фиксировать PASS. Redroid startup и JVM tests не заменяют HONOR 50 acceptance.

## 9. Жёсткие запреты

- Не создавать ветки и не повторять merge.
- Не трогать A1-404.
- Не переписывать Account / Passport P0.
- Не менять frozen audio baseline, MAINLINE-1, Cipher, decoder, AudioTrack, renderer/audio routing, Start/Stop/Restore.
- Не менять backend, оплату, Firebase/NAV17, permissions, package identity и owner signer.
- Не ослаблять Publisher ID semantic gate, source/PeriodID/generation/revision/ownerEpoch checks, ambiguity/prefetch/stale guards.
- Не использовать title/artist, queue index, time-window, order, numeric ID shape, MediaSession ID или callback proximity как identity.
- Не добавлять polling, новый observer, endpoint или второй current-song source.
- Не просить владельца повторно ставить старую APK #49520320141: она дала регрессию.
- Не коммитить owner TXT, raw track IDs, названия треков, object addresses, vendor binaries или private symbols.
- Не публиковать приложение и не создавать GitHub Release/Draft.

## 10. Текущий итог

A1-405 — NOT ACCEPTED. Code checkpoint `1f1b803` содержит bounded exact MediaItem producer handoff и strict FileInfo response patch gate. Test-only regressions #49570862711 и Android source compile-only #49570862801 — SUCCESS; owner validation #49570862963 — SUCCESS, build-and-deliver SKIPPED. Static audit по исходному field-register остаётся отрицательным. Runtime Request/Response join, фактическая CELIKOM audio replacement и HONOR 50 acceptance ещё не подтверждены. APK не выпускалась. Продолжать с реальной runtime-проверки; не повторять broad audit и не собирать APK без нового явного разрешения.


## 11. Latest implementation addendum — 15.12.2026

Code commit: `1f1b80398c9976bedaae938e9ea84f4388561b17`.

- Producer handoff: weak bounded registry stores the exact signed-producer MediaItem after successful return. A later callback resolves it only against the exact currently selected renderer MediaItem reference; all existing source/PeriodID/generation/ownerEpoch checks remain.
- FileInfo replacement: exact current-source join is now mandatory before the signed grant can patch the DTO.
- New async producer-return integration test and existing Call/Response execution-scope tests passed.
- Actions #49570862711: test-only regressions SUCCESS.
- Actions #49570862801: pinned-XAPK Android Java compile SUCCESS; narrow original field-register audit still returns `MEDIAITEM_FIELD_REGISTER_FLOW_NOT_PROVEN`; no APK.
- Actions #49570862963: owner validation SUCCESS; `build-and-deliver` SKIPPED.

The old Mode1/Mode0 diagnostic statuses were traced to separate read-only/deferred routes. They must not be bypassed to force Of6. The mainline FileInfo/Cipher replacement is the path to validate. A1-405 remains NOT ACCEPTED until real Request/Response/current-source joins and actual CELIKOM playback are confirmed on HONOR 50.


## 12. Уточнение разрешений владельца — 15.12.2026

**Постоянное правило для CELIKOM:** если для продолжения исправления объективно нужна диагностическая/проверочная APK, исполнитель вправе создать её без нового вопроса владельцу. Запрет касается бессмысленных сборок «абы было», параллельных версий без диагностической цели, повторных сборок того же неизменённого кода и преждевременной публикации.

Текущее решение: после Java/JVM/WebPanel и Android compile-only PASS для `1f1b803` требуется одна owner-test версия, потому что exact Request→Response и фактическую CELIKOM-подмену на HONOR 50 нельзя подтвердить компиляцией. Сборка допускается существующим owner workflow, с package `pro.celikom.yandex.nativeclonelab`, старым owner signer, `versionCode 24025543` (больше 24025542) и только `UPDATE_EXISTING`. До установки/акцепта статус A1-405 остаётся NOT ACCEPTED. Если сборка провалится — исправлять конкретную причину, а не выпускать череду бессмысленных APK.

Документировать source SHA, run ID, signer, SHA, размер и результат Redroid; предоставлять владельцу один итоговый artifact с понятным чек-листом. Не создавать Release/Draft, не публиковать, не удалять приложение/аккаунты и не менять frozen audio baseline.


## 13. АКТУАЛЬНОЕ СОСТОЯНИЕ: одна успешная диагностическая APK, 15.12.2026

**Эта секция заменяет прежние временные записи "APK не выпускалась".** Сборка для HONOR 50 теперь получена. Технический owner build PASS, но А1-405 всё ещё **NOT ACCEPTED**, пока на реальном телефоне не подтверждены поиск треков, Publisher Track ID, настоящая аудиоподмена и корректный fallback.

- Актуальный APK source commit: `b54bfaa7cd0a352aa8d080dc1b2eb96de7e10d20`.
- Android функциональные исправления: `1f1b803`, затем только узкие CI/упаковочные изменения. Замороженный аудиотракт, Account/Passport P0, A1-404 не менялись.
- Actions [#49589453723](https://github.com/manufact-test/nomusic/actions/runs/49589453723) — **SUCCESS**, build-and-deliver SUCCESS, Redroid Android 13 startup PASS, один Artifact `celikom-a1-405-honor50-apk`.
- Внутри ZIP: `CELIKOM-A1-405-HONOR50-20261214.apk`, README, provenance, SHA256SUMS.
- APK `versionCode 24025543`, package `pro.celikom.yandex.nativeclonelab`; signer SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`; APK SHA-256 `d99591f87e73396616b0dcbcec0cdf0762801cb6d40d4bc8c4d9370368b989e6`; размер **72007660 байт**; `UPDATE_EXISTING` only.
- Перед установкой сверить хэш с SHA256SUMS. НИКОГДА не удалять установленную CELIKOM, не очищать data/cache и не менять Android accounts.
- Проверить на единственном HONOR 50: My Wave, «Наши песни», собственную approved песню с фактически слышимой CELIKOM-версией, песню без версии с сохранением оригинального аудио, быстрый A-B-A, pause/resume, background, reopen WebPanel. Экспортировать один полный диагностический TXT и кратко указать фактическое звучание.
- Account / Passport P0 завершён и не требует повторного расследования. А1-404 не трогать.
- Владелец 15.12.2026 разрешил необходимые диагностические APK без повторного вопроса, но запретил пустые и параллельные сборки. Новую APK после этой создавать только при новой доказанной ошибке/исправлении, не просто ради очередного PASS.
- Полный технический checkpoint: `docs/android/A1-405-IMPLEMENTATION-CHECKPOINT-20261215.md`.
