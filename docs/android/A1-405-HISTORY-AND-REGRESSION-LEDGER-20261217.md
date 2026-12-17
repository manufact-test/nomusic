# CELIKOM Android A1-405 — история задач и регрессий

**Актуальность:** 17.12.2026  
**Назначение:** исторический журнал решений и ошибок. Это не инструкция к выполнению. Текущее ДЗ находится в [A1-405-NEXT-CHAT-HANDOFF-20261217.md](A1-405-NEXT-CHAT-HANDOFF-20261217.md).

Репозиторий: manufact-test/nomusic  
Рабочая ветка: experiment/android-a1-405-combined-owner-honor50-20261214  
Аудиоконтрольная source/build точка для owner-positive 24025560: `167e17cdcb20733646a058f15686eac5a43fce28`. Status-only source commit для последующего 24025563: `98fc50ef8b533cddca74d1d71cc0a5b39c618c28`. Сравнение этих точек показывает только status-related Java (`NativeWindowSongPresence`, `NativeCelikomWebPanel`), status tests/workflow и docs; audio source paths не менялись. После `98fc50e` дальнейшие изменения кода были только в status tests/workflow; остальные commits — docs. Перед работой проверить live HEAD.

## 1. Разделение задач — не смешивать

### A1-405 Account / Passport P0
Отдельная P0-работа по системному Android Account / Passport access prompt. Исправления и проверки уже объединены в текущую рабочую ветку. Считать этот контур закрытым в рамках текущего ДЗ и не переделывать. Не менять SyncAdapter, Authenticator, account flow, permissions, package/signer или Passport.

### A1-404 current-song UI / кнопки
Отдельная параллельная работа. Не перетаскивать её задачи в A1-405 и не переписывать кнопки/current-song UI под видом исправления статуса. Для текущей задачи разрешён только узкий статусный consumer и его безопасные CTA-решения.

### A1-405 song status
Текущий статусный вопрос: для некоторых уже отображаемых песен нет подтверждённого каталожного ID, поэтому сервер возвращает UNKNOWN / NOT_INDEXED. В частности, контрольный кейс — «Хлоп-Хлоп» (GUF, Птаха), Yandex track ID 42498648. Это отдельная status-only задача, а не повод менять музыкальный движок.

### A1-405 audio substitution
После owner FAIL на 24025559 появился отдельный P0 по аудиоподмене. Последняя сборка 24025560 содержит новую попытку привязать grant/reselect к Publisher ID точного текущего source setter. 17.12.2026 владелец уточнил, что последняя APK вернула слышимую подмену; позднее найденный пользовательский документ «Диагностический отчёт и план» прямо называет 24025560 и HONOR 50. Слышимое аудио восстановлено по owner report, но полного сценарного acceptance (оригиналы, A→B→A, pause/seek) в доступной доказательной базе нет.

## 2. История статусного поиска

### 15–16 декабря: от exact Publisher ID к metadata resolver

1. **Вариант 1 — точный Publisher Track ID.** Этот путь уже существовал: статусный запрос по подтверждённому Publisher ID с защитой revision и ownerEpoch. Он оказался недостаточным для песен, у которых в текущем состоянии не было exact Publisher ID. MediaSession ID не является автоматически Publisher/service_track_id.

2. **Вариант 2 — metadata lookup.** Владелец разрешил отдельный status-only поиск по уже отображаемой композиции. Серверный resolver ищет в существующем каталоге по четырём полям: title, artist, album и duration. Требуются точное совпадение первых трёх полей, допуск по длительности ±1500 мс и ровно одна строка каталога. Только тогда возвращается проверенный service_track_id и статус. Ноль или несколько совпадений дают UNKNOWN, а не NONE.

3. **Вариант 3 — status-alias index.** Только резервная идея. Не реализована и не разрешена к самостоятельному запуску.

### Что именно произошло с альбомом

- Коммит **4eef95a5dda1**: в NativeCelikomWebPanel.refreshWindowSongStatus() добавили передачу state.song.album в NativeWindowSongPresence.observe(). Это изменение статусного вызова: оно передаёт уже имеющееся поле album в metadata observer. Оно само по себе не доказывает, что MediaSession действительно предоставил непустой и правильный album.
- С этого момента статусный resolver получает title, artist, album и durationMs. Поэтому повторно «добавлять album в observe» без проверки фактического значения нельзя.
- Коммит **63d4aec1ab28**: MediaSession displayed ID оставлен UI identity, но metadata lookup разрешён и при неканоническом displayed ID. Это не разрешает использовать этот ID как service_track_id.
- Коммит **83823fe37d2d**: статусный слой получил одного владельца состояния, один metadata read, safety-only отношение к signed grants и HTTP trace context.
- Коммит **7d698b494d71**: добавлены только канонические Unicode NFC/NFD и whitespace-варианты. Все четыре поля сохраняются; title-only или fuzzy matching не добавлялись.

### Неудачная попытка с порядком исполнителей

В одном из промежуточных экспериментов metadata resolver расширяли несколькими перестановками исполнителей и изменениями регистра/формы записи. Для «Хлоп-Хлоп» добавили локальный fixture, который искусственно возвращал ID 42498648 для варианта «Птаха, Guf».

В коммите **c549351a34fd** широкую нормализацию и синтетический fixture удалили. Это было правильно: fake response не доказывает наличие строки в production-каталоге. Старый эксперимент целиком не возвращать.

**Новое owner evidence от 17.12.2026 уточнило конкретный runtime tuple:** Android `Птаха, GUF`, каталог `GUF, Птаха`; title/album/duration совпадают (`T1_A0_L1_D1_E0`). Это теперь позволяет рассматривать отдельный, узкий вариант: один дополнительный exact lookup с обратным порядком ровно двух comma-separated artist components. Это не разрешение на прежние permutations/case folding/fuzzy matching и не основание для синтетического PASS.

## 3. Что доказали owner diagnostics по статусу

### APK 24025553

- В диагностике было 11 metadata responses: 5 APPROVED и 6 UNKNOWN / NOT_INDEXED.
- HTTP JSON, callback delivery и применение статуса прошли. Следовательно, это не общий сетевой сбой и не потерянный callback.
- Сервер вернул NOT_INDEXED для шести запросов. Это означает, что текущий metadata tuple не дал уникального совпадения в resolver, а не доказывает NONE.

### APK 24025557

- Шесть status-only metadata queries: четыре APPROVED и два UNKNOWN / NOT_INDEXED.
- corr=106 владелец связал с «Хлоп-Хлоп» — GUF, Птаха, Yandex album 62048 / track 42498648.
- HTTP, JSON, callback и WINDOW_STATUS_APPLY прошли; серверный результат остался NOT_INDEXED.
- Диагностика обезличена: в ней есть digest, а не фактические title/artist/album/duration. Поэтому по одному TXT нельзя утверждать, какое именно поле не совпало.

### Известная запись каталога для контрольного трека

В сохранённой read-only проверке каталога зафиксирована запись:
- service_track_id: 42498648;
- title: «Хлоп-Хлоп»;
- artist: GUF, Птаха;
- album: «Город дорог»;
- duration_ms: 163360;
- статус в той проверке: approved.

Это известная сторона сравнения. Вторая сторона — фактический tuple, отправленный Android для corr=106. Пока точное сравнение этих двух сторон документально не завершено. Нельзя объявлять причиной «нехватку альбома» только потому, что когда-то поле album добавляли в вызов observer.

## 4. История аудиоподмены и регрессий

### 15 декабря: восстановление MAINLINE-1

- Owner FAIL на 24025545 показал, что аудиоподмена не работает.
- Коммиты **5f1469468e1d**, **4837020e77ca** и **886b36b81908** восстанавливали независимость принятого MAINLINE-1 audio path от строгой status/UI корреляции:
  - аудио-регистрация FileInfo request и grant warm-up не должны зависеть от успешного MediaItem/status witness;
  - аудио grant cache не должен инвалидироваться из-за неизвестной UI revision;
  - audio warm-up должен происходить до потенциально неудачной status/UI корреляции.
- Владелец сообщил, что на **24025546** слышимая CELIKOM-подмена вернулась. Это последнее явно зафиксированное положительное owner-подтверждение звука в доступной истории. Статусы и CTA при этом оставались незавершёнными.

### Status-only итерации после 24025546

24025548–24025557 развивали статусный вариант 2: allowlist, обработку успешного HTTP-ответа, metadata lookup, trace, pending request normalization и защиту от ложных NONE. Это не следует путать с аудио acceptance.

### 24025558 → 24025559

- Для 24025558 зафиксирована runtime-регрессия статусного resolver fan-out.
- Коммит **c549351a34fd** откатил расширенную status metadata resolver логику к поведению 24025557; сборка 24025559 вернула прежнее статусное поведение.
- Владелец затем сообщил, что на 24025559 аудиоподмена отсутствует.
- Сравнение APK 24025557 и 24025559 показало одинаковое содержимое всех девяти извлечённых файлов внутреннего CELIKOM module APK, включая dex и ресурсы. Это не объясняет runtime FAIL и не доказывает, что установка/кэш виноваты.
- Важная коррекция старой документации: семь DTO_PATCH событий в диагностике 24025557 не являются owner PASS по слышимой подмене. 24025557 нельзя называть доказанной audio-good версией. 24025559 тоже не является audio-good rollback.

### Frozen baseline и граница доказательств

Frozen source baseline: **3be79daffb46944b3a8fa7dd3f6cc72e7b61e261**. Не делать checkout всей ветки на этот commit: в текущей ветке также находятся status-only и Account/Passport исправления. Это техническая точка сравнения, а не разрешение на полный reset.

Не считать доказательством слышимой подмены:
- DTO_PATCH;
- APPROVED или signed grant;
- AUDIO_RANGE;
- Cipher passthrough;
- Codec start / AudioTrack play;
- зелёный CI или успешную сборку.

Решающее доказательство — реальный звук CELIKOM на HONOR 50.

## 5. Последнее изменение аудиокода и APK 24025560

После handoff от 16.12 были сделаны отдельные source changes:

- **160d0a9f349d** — добавлен accessor currentExactPublisherTrackIdForSource(): Publisher TrackID берётся из lineage точного текущего original source setter. MediaSession ID не подставляется.
- **b32cf275ac08** — разрешено использовать точный ID текущего source setter для grant prefetch до полной player/Period attestation; при этом требуются актуальное setter lineage, generation, живой source object и валидный exact TrackID. Для source-reload ticket остаются более строгие проверки.
- **140cc3f3ac46** — owner stop/reselect, fresh source reload и creator prefetch переключены на exactPublisherTrackId из текущего source setter, а не на pinned MediaSession ID.
- **f7c04bee9cc** — добавлен нужный import/validator.
- **167e17cdcb20** — build-only commit для одной APK 24025560.

Проверки/артефакт:
- Native renderer observer JVM gate: run **49910380970 SUCCESS**.
- Owner build: run **49910527115 SUCCESS**.
- Artifact: **17049009862**, celikom-a1-405-honor50-apk, размер архива 52,150,108 bytes.
- versionCode 24025560; package pro.celikom.yandex.nativeclonelab; UPDATE_EXISTING; owner signer SHA-256 048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf.
- Build workflow явно фиксирует native_runtime_tested=false. Это собранный owner candidate, не runtime PASS. SHA-256 самой APK в доступной записи пока не зафиксирован; не выдумывать его.

## 6. Текущая доказательная картина

1. Последний известный положительный owner audio result — 24025546.
2. 24025559 получил owner FAIL по слышимой подмене.
3. 24025560 — owner сообщил, что последняя версия восстановила слышимую подмену; найденный документ указывает именно номер 24025560 и HONOR 50. Audio frozen, полной матрицы оригиналов и переключений пока нет.
4. Status problem #2 остаётся открытой: для «Хлоп-Хлоп» resolver возвращал NOT_INDEXED, хотя отдельная read-only запись каталога для ID 42498648 известна.
5. Фактический Android tuple, отправленный в corr=106, пока не сопоставлен с каталожной записью по каждому полю.
6. Album уже передаётся в status observer с 4eef95a5; это не подтверждает корректность/непустоту значения album в runtime.
7. Variant 3 не начинался и не разрешён.

## 7. Запреты, вытекающие из истории

- Не откатывать всю ветку на frozen baseline или на APK 24025557/24025559.
- Не считать 24025557/24025559 подтверждёнными рабочими аудиоверсиями.
- Не менять audio/FileInfo/Cipher/renderer/source setter/grant cache ради статусной задачи.
- Не менять A1-404 current-song UI/buttons, Account/Passport, Windows/extension, package/signer, original Yandex installation.
- Не подменять MediaSession ID значением service_track_id / Publisher ID.
- Не убирать album или duration из строгого metadata match.
- Не переходить на title-only, fuzzy, artist-order/case guessing или фиктивные ответы теста.
- NOT_INDEXED/UNKNOWN не превращать в NONE; не открывать CTA без verified catalogue ID.
- Не менять production server/DB, не запускать deploy, SQL writes или migrations.
- Не собирать серию промежуточных APK; не просить владельца многократно переустанавливать приложение.
- Raw owner TXT, токены и приватные данные не коммитить.

**Текущее исполняемое ДЗ — только в A1-405-NEXT-CHAT-HANDOFF-20261217.md.**


## 8. Краткая карта версий — чтобы не спутать назначение APK

| Версия | Что проверялось / что известно | Как трактовать |
|---|---|---|
| 24025545 | Owner FAIL по аудиоподмене и статусам. | Не принимать. |
| 24025546 | Владелец явно сообщил, что слышимая CELIKOM-подмена вернулась; статус и CTA ещё не работали. | Последний явно записанный owner audio PASS. |
| 24025548–24025553 | Последовательные status-only итерации варианта 2: metadata lookup, HTTP/allowlist/empty-error handling, интеграционные gates, canonical metadata и pending request normalization. | Не считать аудио acceptance. 24025553 получил owner FAIL по статусам: 5 APPROVED / 6 UNKNOWN. |
| 24025554 | Убрана попытка передавать numeric MediaSession song.id в exact catalogue endpoint после подтверждения, что endpoint ожидает service_track_id. | MediaSession ID остаётся UI identity; для статуса нужен verified catalogue ID. |
| 24025555–24025557 | Последующие status-only исправления/проверки. На 24025557: 4 APPROVED / 2 UNKNOWN; corr=106 владелец связал с «Хлоп-Хлоп». | Owner FAIL по статусному кейсу; DTO_PATCH не доказывает аудио. |
| 24025558 | Runtime-регрессия status resolver fan-out. | Не использовать как рабочую базу. |
| 24025559 | Status resolver откатан к поведению 24025557. Владелец сообщил отсутствие слышимой аудиоподмены. | Это status rollback, не audio recovery. |
| 24025560 | Exact source-setter Publisher ID для grant prefetch и owner reselect; build #49910527115 SUCCESS. | 17.12 владелец сообщил о возврате слышимой подмены на HONOR 50. Аудиокод заморожен. Остальные runtime-сценарии и статусы ещё не приняты. |

## 9. Документационная консолидация 17.12.2026

В текущей ветке добавлены:
- A1-405-HISTORY-AND-REGRESSION-LEDGER-20261217.md — этот исторический журнал;
- A1-405-NEXT-CHAT-HANDOFF-20261217.md — единственное текущее исполняемое ДЗ;
- docs/android/NEXT-CHAT.md и docs/android/README.md обновлены как entrypoints;
- старые handoff/variant/audit документы сохранены, но помечены как исторические или superseded;
- owner acceptance guide обновлён на 24025560.

В рамках этой консолидации продуктовый код, Android module, audio path, status logic, сервер, БД, Account/Passport и APK не изменялись. Все commits после source/build commit 167e17cdcb20 в этой консолидации — документационные.

## 10. Уточнение владельца 17.12.2026 — приоритет над прежним PENDING

- Владелец сообщил: «Наша последняя версия вернула нам музыку назад, которая пропала. Всё, других не было». Последующая после сборки 24025560 пользовательская сводка «Диагностический отчёт и план» явно называет 24025560 и HONOR 50 и сообщает о возвращении слышимой аудиоподмены.
- Это **owner-positive audible restoration**, а не подтверждение всех сценариев acceptance. Не спрашивать снова, была ли установлена 24025560, и не собирать новую APK для перепроверки восстановленного звука.
- Теперь **freeze audio path** и продолжать только доказательный status-only анализ «Хлоп-Хлоп»: фактический Android tuple title/artist/album/duration против read-only каталога. Не применять предложения о fuzzy / дефисах / регистре / title-only из неканонических аналитических материалов, не переписывать UNKNOWN/NOT_INDEXED в NONE.
- Raw TXT и личные данные в Git не добавлялись; полного owner diagnostic tuple для corr=106 пока нет.

## 11. Уточнение владельца: две статусные проблемы в одной owner-проверке

17.12.2026 владелец уточнил, что необходимо одной APK проверить **оба случая**: (A) «Хлоп-хлоп» — уже одобренная каталожная композиция не определяется; (B) «Моя волна» — песня без CELIKOM-версии ошибочно выглядит как сбой определения.

- Ранее отдельно запущенная 24025561 содержит только поле-сравнение «Хлоп-хлоп» и **не предназначена для установки владельцем**.
- Цель объединённой APK — 24025562. В `NativeWindowSongPresence` добавлены классификатор статуса без Publisher identity (`statusInputAudit`) и честная неошибочная подпись для серверного `NOT_INDEXED`: «Песня пока не найдена в каталоге CELIKOM». `UNKNOWN` остаётся `UNKNOWN`; это не доказанное `NONE` и не разблокировка CTA.
- В `NativeCelikomWebPanel` добавлен event `WINDOW_IDENTITY_AUDIT`: перечислимые причины `EXACT_PUBLISHER` / `METADATA_WITH_ALBUM` / `METADATA_EMPTY_ALBUM` / missing field / no song / signed out. Он сопоставляется по revision/corr с уже существующим `METADATA_HTTP_RESULT` и прежним `METADATA_FIELD_AUDIT` по «Хлоп-хлоп».
- Android audio source, FileInfo, Cipher, renderer, Account/Passport, A1-404, сервер и БД не менялись. Ни один `NOT_INDEXED` не переопределён как `NONE`, никакие artist-order/case guess и fake ID не возвращены.
- Owner test ровно один: одна одобренная песня для контроля звука → «Хлоп-хлоп» → обычная «Моя волна» → один диагностический экспорт и два наблюдения. Acceptance guide обновлён.
- CI для общего status logic после новых тестов #49927952945 SUCCESS; workflow version/contract gate #49928129314 SUCCESS. Полную Android source compile и итоговую owner APK 24025562 считать подтверждёнными только по фактическим результатам workflow. Сборка — не owner runtime PASS.


## 12. Owner test 24025562 (HONOR 50, 17.12.2026) — exact causes

- New canonical source: `A1-405-OWNER-24025562-TWO-CASE-EVIDENCE-20261217.md`. Original diagnostic and screenshots are kept in the conversation, **not copied to Git**. Diagnostic SHA-256 `6d724acbd9034f3ef5cebc045f5197c5454c6dfb864890902da676c3790c917a`.
- Owner tested all three screenshots in one 24025562 install. `WINDOW_BUILD_VERSION=V24025562` confirmed in TXT. No explicit new audible-audio PASS, although approved status of control was confirmed.
- «Хлоп-хлоп» revision 5, corr 36: `K42498648_T1_A0_L1_D1_E0` and actual duration 163360 ms. Title and album match the recorded approved catalog row; artist differs: Android `Птаха, GUF`, catalog `GUF, Птаха`. This directly explains exact metadata `UNKNOWN/NOT_INDEXED`. **Do NOT reintroduce 3393fb91 artist permutations/fuzzy/case/synthetic fixture**. No album re-plumbing needed.
- «Как в 2010» revision 4, corr 30 returns `APPROVED`, `WINDOW_MATCHED_ID VERIFIED`, `CTA_S0_U0` — status pipeline is working for uniquely catalogued metadata.
- My Wave «На берегу неба», Dima Bilan (screenshot): `NOT_INDEXED`, CTA buttons disabled. Unindexed song cannot produce a verified `service_track_id` from strict catalogue-only metadata search; `UNKNOWN` cannot be rebranded as `NONE` or actionable. A status-only authoritative publisher ID is needed like in extension; MediaSession UI ID and detached FileInfo prefetch are not sufficient. Raw title logs do not tie exact rev 2 vs rev 3 to the screenshot, so do not claim that mapping.
- 24025562 status UX changed the text but did not solve the action ID problem. Freeze audio. No owner APK/test series until an independently proven safe ID channel is designed. No prod DB/server changes.


## 10. Owner correction — reuse the already displayed current-song data (17.12.2026)

The owner challenged the previous direction to search for another identity source. Source inspection confirms the CELIKOM panel already receives the correct song from the selected active Yandex MediaSession:

- `ExitCallsiteWitness.currentSongMetadata()` reads the existing `MEDIA_ID` / `MEDIA_URI`, title, artist, album and duration.
- `NativeCurrentSong.Metadata.from()` validates the ID/URI through `NativeYandexTrackLink.trackId()`; the resulting snapshot ID and metadata are what the panel already displays.
- `NativeCelikomWebPanel.publishSongState()` sends those same values to the UI. No new song detector, additional metadata reader or identity acquisition chain is required.

The previous status/button gate ignored that already-present ID when no exact Publisher ID was bound, then relied on strict metadata resolution. Corrected behavior is deliberately **metadata-first** to preserve known catalogue matches such as «Как в 2010» APPROVED: exact source-bound Publisher ID first; otherwise exact four-field metadata resolver; only on definitive `NOT_INDEXED` use the canonical current-song ID from the same snapshot for the existing exact status endpoint. Only an exact `NONE` enables Suggest/Upload. Ambiguous/network failures and stale callbacks stay closed. The fallback is status/action-only and must never be used in audio grants, FileInfo prefetch, source setter, renderer, reselect or playback.

Implementation:
- Source commit `98fc50ef8b533cddca74d1d71cc0a5b39c618c28`.
- Regression/contract commit `dc6a9ad0597c8c3bdeb8d632c917c58f8cdba55f`.
- Test-only HTTP → Java Presence/CTA → embedded JS workflow [50003000516](https://github.com/manufact-test/nomusic/actions/runs/50003000516) **SUCCESS**; all Java, renderer, integration and retained A1-392/393/396/397 checks passed.
- Android source compile [50002197569](https://github.com/manufact-test/nomusic/actions/runs/50002197569) **SUCCESS**. Next owner APK 24025563 is not yet built.
- No audio/source-setter/FileInfo/Cipher/renderer/Account/Passport/production server/DB changes.

This owner correction supersedes the earlier blanket rule in sections 2 and 8 that MediaSession ID must never be used by status/action logic. The historical reason for not using it as an unconditional first-choice remains valid; the new narrow NOT_INDEXED-only fallback is the explicit exception.


## 11. Owner APK 24025563 — build complete (17.12.2026)

- Workflow [50003206896](https://github.com/manufact-test/nomusic/actions/runs/50003206896) SUCCESS; artifact 17092189410 contains exactly one APK.
- APK SHA-256 `101961d91b1965d739239dc8026968586344a0e84030490a9d272244d31374c3`, size 72,019,948 bytes; package `pro.celikom.yandex.nativeclonelab`; versionCode 24025563; owner signer SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- UPDATE_EXISTING over 24025562. Direct APK extracted in current conversation at `/mnt/data/CELIKOM-A1-405-HONOR50-24025563.apk`.
- Test-only [50003000516](https://github.com/manufact-test/nomusic/actions/runs/50003000516) PASS; source compile [50002197569](https://github.com/manufact-test/nomusic/actions/runs/50002197569) PASS. Build workflow SUCCESS. Redroid failed before install due guest APEX/infra; owner runtime status acceptance pending. Audio not retested; no audio source changes.
- Owner check: «Как в 2010» remains APPROVED/CTAs disabled; «Хлоп-Хлоп» resolves approved/CTAs disabled; Dima Bilan My Wave resolves NONE/CTAs enabled. One pass, one diagnostic only if a result differs.


## 12. Owner test after APK 24025563 — one false NONE remains (17.12.2026)

Owner's follow-up screenshot/report after the 24025563 candidate:
- An ordinary song absent from CELIKOM in «Моя волна» now correctly shows NONE and enables Suggest/Upload.
- An already-approved CELIKOM song found through «Моя волна» / «Наши песни» remains recognized; buttons stay disabled.
- «Хлоп-Хлоп — Птаха, GUF» incorrectly shows «Версия песни CELIKOM ещё не загружена» and both buttons are enabled, despite the known approved catalogue row. Screenshot does not display a build marker; by conversation sequence it follows delivery of 24025563. No fresh 24025563 diagnostic TXT has been uploaded.

This outcome is consistent with the new 24025563 fallback in `NativeWindowSongPresence.applyMetadata()`: after strict metadata `NOT_INDEXED`, it calls `NativeYandexTrackLink.trackId(songId)` and performs an exact status GET; `publisherForStatus()` then exposes that fallback ID to the CTA/action path. This preserves the My Wave missing-song scenario but can return NONE for a song whose approved catalogue row was missed by metadata matching. The screenshot confirms the incorrect UI state; without a new diagnostic, the exact fallback HTTP response is not independently trace-confirmed.

The 24025562 owner diagnostic already proves why the metadata path misses «Хлоп-Хлоп»: `K42498648_T1_A0_L1_D1_E0` — title, album and duration match; only artist order differs (`Птаха, GUF` vs `GUF, Птаха`). Catalogue reference: service_track_id `42498648`, historical status approved.

**Next narrow fix:** before the existing current-ID fallback, add one sequential exact metadata candidate that reverses exactly two non-empty comma-separated artist components. Keep title, album and duration unchanged; preserve case/punctuation; keep the server's exact four-field and unique-row contract. If it returns unique `42498648 / approved`, keep CTAs closed. If it returns NOT_INDEXED, retain the current fallback so ordinary My Wave missing songs keep working. Ambiguous/conflicting IDs, HTTP failures and stale callbacks stay fail-closed. No server/DB changes.

Do NOT restore the old broad artist permutation/case experiment or its fake fixture. Do not remove the fallback wholesale, because the owner confirms the My Wave missing-song case now works. Test both outcomes in one suite. No audio, FileInfo, Cipher, source setter, renderer, reselect, playback, Account/Passport, A1-404 or production data changes.

**Safety:** until corrected, do not click Suggest/Upload for «Хлоп-Хлоп» in the current candidate; the false NONE can pass the fallback ID into the action path.

## 13. 24025564 status-only candidate — build/provenance (17.12.2026)
## Final owner APK 24025564 — one status-only update (17.12.2026)

- Build source commit: `833aa35583d81e4e4e683382c74763c2ca451594` (build trigger only after CI and Android source compile passed).
- Actions workflow [50013456404](https://github.com/manufact-test/nomusic/actions/runs/50013456404) — **SUCCESS**.
- Exactly one APK in Actions artifact `celikom-a1-405-honor50-apk` (ID `17095639272`).
- VersionCode `24025564`, package `pro.celikom.yandex.nativeclonelab`.
- SHA-256 APK `43f4fb4df581b41d3643d7136466f8aeb1a55d37442164104650b42dfe3414ef`; 72,019,948 bytes.
- Persistent owner signer SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf` verified against installed signer.
- `UPDATE_EXISTING` over 24025563, no clearing, uninstall, sign-out, or new package.
- Build, signing, source tests, A1-405 status integration, A1-392/393/396/397 and privacy gates all passed.
- Actual HONOR 50 owner runtime pass **PENDING**. Not proof of audible audio acceptance for 24025564; owner-confirmed audio remains last at 24025560.
- The owner should check one batch: «Как в 2010» APPROVED; My Wave absent NONE; «Хлоп-Хлоп» APPROVED; known own song in My Wave APPROVED. One diagnostic only if the result differs.
- Generalized matching covers safely reversible comma-separated two/three artist credit order, not arbitrary renamed title/artist aliases; do not claim universal coverage until owner/catalogue evidence supports it.
- No production API/DB, audio, FileInfo, Cipher, source setter, renderer, MediaSession producer, JS UI, Account/Passport, payment/release changes.

## 14. Owner FAIL на 24025564 — false NONE / duplicate-submission risk (17.12.2026)

**Внимание: этот раздел и новое [актуальное ДЗ](A1-405-NEXT-CHAT-HANDOFF-20261217.md) отменяют прежний план «чинить только Хлоп-Хлоп».** Детальный privacy-safe разбор raw диагностического файла и скриншотов: [A1-405-OWNER-24025564-FALSE-NONE-EVIDENCE-20261217.md](A1-405-OWNER-24025564-FALSE-NONE-EVIDENCE-20261217.md).

- Build `24025564` GitHub Actions PASS, owner runtime **status FAIL**. «Хлоп-Хлоп» исправилась. Но владелец предъявил ещё две уже существующие песни с ложным NONE и доступными обеими CTA: «Сверху видно всё (feat. TanDem Foundation)» — GUF, Tandem Foundation («Моя волна») и «Кокаин 2025 (Remastered)» — Не будите спящих (альбом «Олд клаб»). Утверждение «уже есть в каталоге» необходимо подтвердить read-only service_track_id и активным replacement.
- `CELIKOM-A1-Diagnostics-1797498458839.txt` содержит `V24025564`, доказанный `corr184/rev23: NOT_INDEXED → numeric fallback exact NONE → CTA_S1_U1`, повтор при refresh. Несколько других ревизий APPROVED/CTA_S0_U0, включая `corr194/rev25` (163360 мс). Диагностика обезличена и потеряла 2242 события: нельзя однозначно назвать rev23 одной из двух песен или доказать конкретный сырой MediaSession ID.
- Дефект в принципе допуска действий: metadata НЕ нашло точный tuple, затем NONE по одному numeric ID принят как подтверждённое отсутствие всей текущей песни. `WINDOW_MATCHED_ID=VERIFIED` само по себе не доказывает canonical ID; server `state` и POST duplicate guards keyed по track_id. Реальных POST-дублей в данных пока нет.
- **Новое ДЗ единое:** сначала доказать read-only каталожные различия для двух новых кейсов, потом минимально исправить общий status matching+action guard; никаких hardcoded имён, fuzzy/title-only/безусловного удаления feat/remastered, регрессий A1-392/393/396/397, звука, My Wave missing NONE/CTA_S1_U1. Общее закрытие всех кнопок не считается приемлемым итогом. Аудио/MediaSession/FileInfo/Cipher/source/playback/Frozen baseline НЕ трогать. Продакшен API/DB не менять. Никакой новой APK до PASS.
