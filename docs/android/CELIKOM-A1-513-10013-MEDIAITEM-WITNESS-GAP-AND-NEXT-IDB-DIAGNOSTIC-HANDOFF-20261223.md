> **ИСТОРИЧЕСКИЙ ДОКУМЕНТ — архитектура и acceptance criteria ID-B сохраняются, release-инструкции устарели.** Для текущего состояния и следующего задания использовать A1-559. Не выполнять старые инструкции об OTA/Stable/owner approval из этого документа: текущий ID-B цикл использует прямую выдачу приватного APK владельцу. Определения ID-A/ID-B и строгие критерии доказательства ниже остаются обязательными.

---

# CELIKOM A1-513 — диагностика 100.13: MediaItem witness отсутствует; следующее ДЗ по ID-B

## Published diagnostic OTA — 24.12.2026

**CELIKOM 100.14 / versionCode 24025642 is PUBLIC STABLE; HONOR 50 installation is pending.** Source build `1f7809b0a377b5e7cdd57c56c6a8867edd045b5e`, exact APK SHA `99283a9a820a4738bfa4c1791b97dbd0b4441de18968ac68939db06adce5e713`, size 72 564 774 bytes. Protected owner approval [51534301296](https://github.com/manufact-test/nomusic/actions/runs/51534301296), Floki root/HTTPS publication [51535894546](https://github.com/manufact-test/nomusic/actions/runs/51535894546), safe cleanup [51536459695](https://github.com/manufact-test/nomusic/actions/runs/51536459695) — SUCCESS.

**Next:** install only through CELIKOM Update Center, collect fresh My Wave diagnostics, verify exact ID + title/artist/album and the already identified setter/pre-fetch/seq/archive gaps. This is diagnostic work, **not** a confirmed ID-B solution, nor permission to touch admin. Details: [A1-515 handoff](CELIKOM-A1-515-10014-PUBLISHED-OTA-AND-IDB-RUNTIME-HANDOFF-20261224.md).

## Implementation status — 2026-12-24

Current implementation is on `main` at `b058e59646dd264d285c776b875e684ac5a256aa`.

- The isolated A1-513 read-only witness path is wired into the existing child, prepare, FileInfo-argument, producer and same-read Current Period observations.
- The ID-B child proof has a separate setter-ID-independent path. It validates the historical successful setter's exact object references, real Album link, child descriptor and wrapper. When the legacy publisher-ID bridge already supplies an exact proof, A1-513 reuses it instead of repeating the checks.
- Child birth is retained against its own historical setter epoch. It is not discarded merely because a later prefetch advanced the live epoch. The existing A1-512 birth path remains gated exactly as before.
- The final join still requires the exact Current Period/SLOT_B → Source → Track/creator → Wrapper/Album → child MediaItem chain. It does not use title, time, event order, neighbour tracks or the global MediaSession snapshot to establish identity.
- Title, artist and album are read only from the selected MediaItem after the object-reference chain is exact. A complete ID-B success is counted only when the public ID and all three metadata fields are present.
- The legacy setter-ID bridge, ID-A, playback/audio, FileInfo network flow, status logic, buttons, backend and admin code have not been changed. The current diff from the A1-513 integration base contains only the read-only ID-B observer, its tests and the source-contract test.
- A1-513 source-only contracts and JVM regressions: [51449995000](https://github.com/manufact-test/nomusic/actions/runs/51449995000) — SUCCESS.
- Android diagnostic-source compile against targets generated from the exact publisher-signed 100.13 XAPK, pure-Java regression suites, and protected ID-A/status/admin/audio file check: [51449995010](https://github.com/manufact-test/nomusic/actions/runs/51449995010) — SUCCESS.
- No public APK, OTA or administrative integration has been released. The installed product baseline remains 100.13 / `24025641`.

### Next steps

1. Prepare the next diagnostic build through the standard release procedure with a versionCode strictly greater than `24025641` (next available: `24025642`, subject to the final ledger and selector check).
2. Use the permanent owner signer and `UPDATE_EXISTING`; do not use the rejected A1-514 first-install package path.
3. Publish only through the protected owner-approval OTA flow. Do not send a manual APK or publish ID-B to the public/admin system.
4. Install through CELIKOM OTA on HONOR 50, collect a fresh My Wave diagnostic, and verify exact references, complete metadata, setter epochs, prefetch isolation and archive loss counts.
5. Continue the diagnostic cycle until every A1-513 completion criterion below is proven on the device. Do not open or modify the admin system before that point.

---


**Дата:** 23.12.2026  
**Репозиторий:** `manufact-test/nomusic`  
**Рабочая ветка:** исключительно `main`  
**Текущий Public Stable:** CELIKOM 100.13 / Android versionCode `24025641`  
**Устройство:** HONOR 50, установка 100.13 подтверждена новой диагностикой  
**Текущая задача:** закончить доказательство ID-B: публичный Yandex Track ID, title, artist и album должны принадлежать одному и тому же выбранному Track/MediaItem текущего Period/SLOT_B.  
**Админка:** закрыта. Никаких изменений или предварительной интеграции до полного runtime-доказательства ID-B и отдельного задания владельца.

## 1. Текущая точка и исходные документы

- HEAD `main` перед добавлением A1-513 documentation-only commits: `2141a1620bfe6936f2a942790ae44906b60574ee`. Этот SHA — историческая точка фиксации диагностики, не текущий HEAD.
- Product source опубликованной 100.13: `d8cb7829bfdd4d66fbe9e68d3ef3f18a9feeea1e`.
- Сравнение product source с текущим HEAD: 15 последующих коммитов; изменены release metadata/selectors, maintenance script и документация. Product source после 100.13 не менялся.
- Public Stable 100.13 / `24025641`: signed build [51413756255](https://github.com/manufact-test/nomusic/actions/runs/51413756255), SHA-256 `829b8e0bceeb6a0bad9571011eb0c9591bf8fc2f6784cfb07464bf406878aef2`; independent verification [51415086871](https://github.com/manufact-test/nomusic/actions/runs/51415086871), Floki stage [51415940968](https://github.com/manufact-test/nomusic/actions/runs/51415940968), protected owner approval [51416253923](https://github.com/manufact-test/nomusic/actions/runs/51416253923), root publication [51420487882](https://github.com/manufact-test/nomusic/actions/runs/51420487882), cleanup [51421445703](https://github.com/manufact-test/nomusic/actions/runs/51421445703) — все SUCCESS.
- Диагностика: `CELIKOM-A1-Diagnostics-1798055884723.txt`, 919 739 байт, 4 951 строка.
- Установка 100.13 подтверждена строкой `A1_481_FORENSIC;...;version_code=24025641`. Старое утверждение, что HONOR 50 всё ещё на 100.12, больше не актуально.

Обязательное чтение до любых изменений:

1. `README.md`.
2. `docs/android/NEXT-CHAT.md`.
3. Этот A1-513.
4. `docs/android/CELIKOM-A1-508-SECONDARY-PUBLIC-TRACK-ID-RESEARCH-AND-HANDOFF-20261223.md` — исходные определения ID-A / ID-B и жёсткие запреты. Разделы с определениями не перефразировать и не ослаблять.
5. `docs/android/CELIKOM-A1-512-10012-RUNTIME-ID-B-COVERAGE-AND-NEXT-DIAGNOSTIC-HANDOFF-20261223.md`.
6. `docs/android/CELIKOM-A1-511-CURRENT-PERIOD-TRACK-ID-READONLY-DIAGNOSTIC-HANDOFF-20261223.md`.
7. `docs/android/CELIKOM-A1-510-TRACK-ID-DIAGNOSTIC-CORRELATION-AND-HANDOFF-20261223.md`.
8. `docs/android/CELIKOM-A1-505-1006-FILEINFO-MEDIAITEM-STRICT-JOIN-AND-OTA-HANDOFF-20261222.md`.
9. `docs/android/CELIKOM-ANDROID-APK-VERSION-CHANGELOG-ROLLBACK-LEDGER.md`.
10. `docs/android/CELIKOM-A1-497-ROOT-ACTIVATION-AND-HONOR50-RELEASE-GATES-20261220.md`.
11. `docs/android/CELIKOM-A1-497-STANDARD-ANDROID-RELEASE-PROCEDURE.md`.

Работать только в актуальном `main`. Не откатывать ветку к старому product source commit и не подменять текущий HEAD старой точкой.

## 2. Жёсткое разделение ID-A и ID-B

Полное исходное ТЗ владельца находится в A1-508. Оно обязательно.

### ID-A — неприкосновенный существующий механизм

ID-A уже обслуживает определение текущей песни, проверку наличия версии CELIKOM, результаты «найдено / не найдено», общие статусы и условия доступности/показа/открытия/закрытия кнопок.

**ID-A нельзя менять вообще.** Не менять его источник, поля, методы, проверки, обработку, связи или потребителей. Не переподключать ID-A и не переводить его на ID-B. Не объединять ID-A и ID-B.

### ID-B — только дополнительный идентификатор для будущей админки

ID-B — отдельный публичный Yandex Track ID той же песни, которую выбрал CELIKOM. В будущем он нужен только:
- для передачи правильного публичного Yandex Track ID в административную цепочку;
- для двух внутренних зелёных отметок: внутри «Предложить песню» — уже предложена; внутри «Загрузить версию» — уже загружена.

ID-B **не** определяет песню, **не** проверяет наличие версии, **не** меняет общие статусы и **не** управляет доступностью/видимостью/открытием/закрытием кнопок.

Если ID-B отсутствует или не доказан, он остаётся UNKNOWN/NONE. Нельзя подставлять ID-A, внутренний MediaSession ID или ID соседнего/prefetched трека.

### Что запрещено трогать

- Весь существующий ID-A и код, который определяет песню, проверяет наличие версии, формирует общие статусы и управляет двумя кнопками.
- Song detection, Start/Stop, текущий UI, тексты и условия кнопок.
- Android audio patch, Player/ExoPlayer, decoder/codec, audio stream, playback state, My Wave, MediaSession и подмену.
- FileInfo network flow и `FILEINFO_STRICT_CURRENT_JOIN`, его session/revision/prefetch/producer guards. Не ослаблять strict join и не использовать его внутренние данные для backfill.
- API, backend, сервер, административную систему, административные запросы/ответы, UI админки и две зелёные отметки. Не открывать их для предварительной интеграции.
- Windows-клиент, MAIN/GOLD `24025620`, существующий OTA-механизм и подписанные исторические APK/SHA.
- Release infrastructure, selectors, approval guards и Floki scripts, кроме строго штатной процедуры выпуска следующей диагностической версии.

Разрешено читать эти участки для понимания границ, но не менять их. Разрешены только изолированные read-only ID-B diagnostic additions, связанные тесты и документация. Наблюдатель не должен менять объект, Source, Player, setter frame, аудио, сетевой запрос, playback или owner state.

## 3. Что доказала диагностика 100.13

### 3.1 Фактическое покрытие A1-512

Итоговая строка:

`A1_CURRENT_PERIOD_TRACK_ID_JOIN_COVERAGE`

Значения:
- `calls=96`
- `unique=19`
- `duplicate_suppressed=77`
- `cap_suppressed=0`
- `mediaitem_exact=0`
- `mediaitem_unavailable=96`
- `mediaitem_mismatch=0`
- `metadata_unavailable=0`
- `issuer_candidates_observed=19`
- `issuer_candidates_evicted=0`
- `issuer_candidates_expired=17`
- `idb_join_attempts=0`
- `idb_join_successes=0`
- `idb_join_evicted=0`
- `idb_join_expired=0`
- `issuer_key_mismatches=0`

Критический архив A1-512 содержит 127 событий, `dropped=0`. В нём сохранены все 19 уникальных `A1_CURRENT_PERIOD_TRACK_ID_JOIN` записей.

Итог по 19 уникальным join-записям:
- 13 — `EXACT_CURRENT_PERIOD_CREATOR_ID`;
- 6 — `SOURCE_SETTER_ID_UNAVAILABLE`;
- **все 19 имеют `media_item_token=NONE` и `media_item_status=MEDIAITEM_WITNESS_UNAVAILABLE`;**
- ни одной exact MediaItem связи и ни одного ID-B join success.

**13 exact Current Period → Source → Track/Wrapper/Album записей — это не 13 доказанных песен и не готовый ID-B.** Это только доказательство части object lineage и creator/setter ID. Без точного MediaItem и metadata от того же объекта нельзя утверждать, что ID принадлежит показанному названию/исполнителю.

`metadata_unavailable=0` в summary не означает, что metadata доказанно принадлежит Track. Snapshot metadata доступна, но это отдельное наблюдение, не доказательство exact object identity.

### 3.2 Почему нельзя использовать snapshot как название песни для candidate ID

В `A1_CURRENT_PERIOD_TRACK_ID_JOIN` title/artist/album записаны из глобального `CURRENT_CUSTOMER_SONG.snapshot()`, а candidate ID и object tokens приходят из другой цепочки.

Конкретные примеры из critical archive:

- Seq 5 и seq 6 имеют одинаковые Period/Source/Track/Wrapper/Album tokens и candidate `89113109`, но snapshot title меняется с «Юность» на «Трали-вали». В candidate events для «Трали-вали» наблюдается другой ID `1944608`.
- Seq 7: candidate `92503438`, а snapshot уже «Диалоги тет-а-тет»; candidate events для `92503438` содержат metadata «Нахуй».
- Seq 8: candidate `126944972`, snapshot «Модная музыка»; candidate metadata для этого ID — «Диалоги тет-а-тет».
- Seq 10: candidate `43556725`, snapshot «Куришь часто»; candidate metadata для этого ID — «Модная музыка».
- Seq 15/16: creator key `117341639` остаётся тем же, setter ID отсутствует, а snapshot переходит от «Can You Feel My Heart» к «ПРОШУ».
- Seq 17/18: creator key `124217648` остаётся тем же, setter ID отсутствует, а snapshot переходит от «ПРОШУ» к «Мои чувства».

Это прямое доказательство, что snapshot нельзя приклеивать к candidate ID. Не использовать предыдущую таблицу из 13 песен как verified mapping: в ней ID были сопоставлены с соседними snapshot metadata. Это сопоставление не доказано и не должно переноситься в код, тесты или админку.

### 3.3 Candidate events — полезные наблюдения, но не готовая привязка

В critical archive наблюдаются публично выглядящие creator candidates и FileInfo API/response candidates. Это помогает понять, где появляется числовой ID, но не доказывает его связь с текущим Period MediaItem.

Особенно важно:
- `FILEINFO_RESPONSE_URL` в этих наблюдениях имеет scope `REQUEST_TRACK_UNSEEN`; это не exact current-source proof.
- Для одного и того же видимого названия в candidate events встречаются разные ID. Например, «Как в 2010» наблюдается с `132465315` и `38788303`; «Легко ли быть молодым» — с `106040459` и `25218417`.
- Поэтому не строить mapping по title, artist, album, revision, времени, порядку или близости событий.
- Не повторять поиск ещё одного FileInfo request/response hook без новой гипотезы: сами эти events уже наблюдаются, но не дают exact MediaItem join.

## 4. Setter ID: что изменилось после 100.12

В A1-512 для 100.12 отдельно отмечался отказ на setter epoch 14. В диагностике 100.13 этот конкретный случай уже выглядит исправленным:

- Seq 13: `creator_key=43054703`, `setter_id=43054703`, `outcome=EXACT_CURRENT_PERIOD_CREATOR_ID`, `setter_epoch=14`.

**Не продолжать считать epoch 14 текущим незакрытым отказом.**

В 100.13 остаются шесть `SOURCE_SETTER_ID_UNAVAILABLE` записей, относящихся к setter epochs:
- epoch 3 — seq 1;
- epoch 12 — seq 11;
- epoch 16 — seq 15 и 16;
- epoch 17 — seq 17 и 18.

Нужно установить, почему creator key наблюдается, но ID отсутствует в выбранном successful setter frame для этих epochs. Не записывать ID в frame задним числом, не выбирать другой/последний frame и не ослаблять fail-closed.

## 5. Ограничения полноты общего диагностического файла

Файл начинается с `MAINLINE_DIAGNOSTIC_SESSION;origin=START;error=BOUNDED_PREFIX_AND_TAIL`.

Quality summary:
- prefix: 32 606 bytes;
- tail: 491 463 bytes;
- tail dropped: 184 568 bytes / 825 events;
- compacted: 170 events;
- truncated events: 0;
- total events: 3 270;
- total input: 720 019 bytes;
- session cap: 524 288 bytes;
- priority events: 289;
- priority dropped: 96.

Видимый основной журнал неполный: нельзя объявлять, что все playback callbacks и все переходы попали в TXT. При этом dedicated A1-512 critical archive содержит 127 событий и `dropped=0`, поэтому именно его coverage summary и archived join records — основной материал для текущего вывода.

Если следующая версия требует улучшить полноту, добавлять counters/archive только для ID-B диагностических событий. Не менять общий logger, audio logging, playback tracing или чужие диагностические подсистемы ради удобства.

## 6. Следующее ДЗ — закончить exact MediaItem correlation

Работать по порядку, без параллельных задач.

### Шаг 1. Воспроизвести результат и найти реальный разрыв в коде

Полностью разобрать новую диагностику и сверить с текущим `main`. Не пересказывать прежние выводы без проверки.

Проверить:
- `ExitCallsiteWitness.emitCurrentPeriodSourceTrackIdJoin(...)`;
- `StageBAudioEvidence.inspectCurrentPeriodSourceTrackId(...)`;
- `NativeSourceBatchTrace.inspectSuccessfulSetterForSourceReadOnly(...)`;
- `MediaItemProducerCallFrame` и путь регистрации producer witness;
- `OriginalMediaSourceItemLink`;
- `exactCurrentSourceIdentity(...)`;
- `uniqueOriginalMediaSourceItemLink(...)`;
- `AUDIO_ORIGINAL_MEDIAITEM_HOOK` — регистрации `SOURCE_ANCHOR` и `CHILD_DESCRIPTOR`;
- `AUDIO_CHROMA120_MODE0_EARLY_SOURCE_MEDIAITEM`, где записано `MODE0_EARLY_ITEM_NO_CURRENT_FACTORY_PLAYER_PERIOD`;
- descriptor constructor, builder, child source, factory, prepare и DataSource observer paths;
- issuer callback → setter ID assignment → successful setter frame.

Ответить на главный вопрос: **почему при 96 current-period join calls MediaItem witness отсутствует во всех 96 случаях, а `idb_join_attempts=0`?** Найти точную причину в коде и фактическом порядке объектов/callbacks. Не объявлять root cause по одному diagnostic marker.

### Шаг 2. Доказать или опровергнуть точную object chain

Нужна одна и та же цепочка, подтверждённая Java object-reference equality, а не временной близостью:

`current Period / selected SLOT_B → exact Source → original Track/creator → exact Wrapper/Album → exact MediaItem`

Для каждого звена установить:
- где объект создаётся;
- где именно он становится выбранным текущим объектом;
- где доступна ссылка на предыдущее/следующее звено;
- совпадает ли ссылка по reference equality;
- совпадает ли setter epoch и owner/session scope;
- не относится ли объект к prefetch, соседнему треку или предыдущему playback period.

Title/artist/album брать только с того же exact Track/MediaItem, чья связь с current Period/SLOT_B Source доказана. Глобальный snapshot остаётся отдельной диагностикой и никогда не используется для заполнения metadata конкретного candidate.

### Шаг 3. Разобрать setter epochs и event coverage

- Объяснить missing setter ID для epochs 3, 12, 16, 17.
- Проверить issuer async callback, точный момент присвоения ID, frame creation/retention и порядок вызовов.
- Проверить, почему 13 exact join outcomes не имеют MediaItem witness.
- Проверить deduplication, TTL/expiry, history retention и archive coverage. Не считать 77 duplicate-suppressed calls потерянными песнями без анализа ключа дедупликации.
- Проверить, что каждый реальный current Period/SLOT_B transition получает либо exact join, либо явный fail-closed outcome с причиной.

### Шаг 4. Добавить только минимальную read-only диагностику, если она действительно нужна

Владелец уже поручил продолжать итеративно: анализировать, добавлять недостающую read-only диагностику, собирать, публиковать штатным способом и повторять HONOR 50 runtime cycle до полного доказательства ID-B. Не останавливать работу повторным вопросом о разрешении на этот согласованный диагностический цикл.

Перед изменениями зафиксировать в отчёте:
- конкретную найденную причину отсутствия MediaItem witness;
- существующий callback/объект, в котором будет наблюдение;
- точные новые поля и identity tokens;
- как будет доказана одна и та же object chain;
- почему наблюдение не меняет ID-A, Player, Source, audio, playback, FileInfo strict join и UI.

Затем добавить только необходимые read-only поля/events в изолированную ID-B диагностическую цепочку. Предпочитать уже существующие callbacks и объекты. Новый hook допустим только если доказано, что существующих наблюдений недостаточно; он должен быть пассивным и не влиять на выполнение.

Запрещено:
- менять решение существующих методов;
- менять/дополнять исторические setter frames задним числом;
- менять Source, Track, Wrapper, MediaItem, Player или playback;
- делать вызовы Player/Exo ради диагностики;
- добавлять title/time/order/neighbor/prefetch fallback;
- менять FileInfo strict join или использовать его как замену MediaItem witness;
- превращать отсутствие доказательства в положительный ID-B.

### Шаг 5. Тесты и diff gate

Добавить/обновить только относящиеся к ID-B read-only diagnostics tests и source contracts.

Обязательные проверки:
- exact reference match для каждого звена chain;
- отсутствие MediaItem / конфликт ссылок / несколько возможных объектов → fail-closed;
- несовпадающий setter epoch → fail-closed;
- prefetch и следующий Track не могут перехватить candidate;
- задержанные callbacks и смена песни не переносят ID;
- global snapshot никогда не используется как metadata exact Track;
- ID-A regression tests остаются неизменными и PASS.

Перед commit проверить diff: только изолированная ID-B diagnostic implementation, соответствующие tests и документы. Отдельно доказать, что все запрещённые области не изменились.

## 7. Диагностический релиз и повторный HONOR 50 цикл

- Все продуктовые изменения, тесты и документы — только `main`.
- Следующий versionCode должен быть строго больше текущего Public Stable `24025641`. Минимально возможное следующее значение — `24025642`, но versionName, active pins, selectors и release contracts сначала сверить с APK ledger и workflow. Не назначать версию по догадке.
- Использовать существующий постоянный owner signer и `UPDATE_EXISTING`.
- Выполнить штатные source-only checks, owner-signed build, exact APK verification и isolated Floki CI stage.
- Продолжить по `CELIKOM-A1-497-STANDARD-ANDROID-RELEASE-PROCEDURE.md`: exact selectors, protected promotion, реальное owner approval, Floki root publication, проверка immutable APK + generic APK + stable manifest по HTTPS/SHA/size, cleanup maintenance script в no-op и проверка cleanup SUCCESS.
- Единственное действие владельца в GitHub — **Review deployments → Approve and deploy**. Не просить Run workflow, редактировать JSON/selectors, SSH, загружать APK или выполнять технические действия.
- После полной публикации владелец обновляет существующий CELIKOM на HONOR 50 только через **Обновления → Проверить обновления → Скачать и установить**. Не использовать ручной APK, uninstall или очистку данных.
- Владелец слушает свою My Wave как обычно и присылает свежий TXT. Не давать ему фиксированный список песен, не просить открывать ссылки, вручную собирать таблицы или вспоминать названия.
- Если exact chain всё ещё неполная — снова анализировать, исправлять только ID-B read-only diagnostic, выпускать следующую версию штатным путём и повторять цикл.

## 8. Критерий завершения — до любого разговора об админке

ID-B считается полностью готовым только когда на реальном HONOR 50 доказано всё:

1. Каждый наблюдаемый current Period/SLOT_B transition учтён: exact ID-B или явный fail-closed reason. Нет необъяснимых пропусков.
2. Для каждой успешной записи доказана одна и та же цепочка object references: Period → selected Source → original Track/creator → exact Wrapper/Album → exact MediaItem.
3. Public Yandex Track ID, title, artist и album принадлежат именно этому Track/MediaItem.
4. Prefetch, соседние треки, delayed callbacks, My Wave и повторные события не переносят ID/metadata между песнями.
5. Missing setter IDs объяснены и устранены либо имеют доказанный безопасный fail-closed исход без fallback.
6. Результат повторяем на HONOR 50 после штатного OTA.
7. Все source/JVM/regression checks PASS, а ID-A и всё текущее поведение не менялись.

**До выполнения всех семи пунктов запрещено подключать ID-B к админке, API, backend, UI или двум зелёным отметкам.**

Когда все пункты доказаны:
- прекратить изменения;
- не открывать admin/API/backend/UI для самостоятельной интеграции;
- подготовить владельцу точный отчёт о доказательствах, тестах и diff;
- сообщить: **«ID-B полностью готов. Теперь можно отдельно обсуждать административную интеграцию»**;
- ждать отдельного задания владельца о том, как именно подключать ID-B к админке.

## 9. Что не является задачей A1-513

- Неисправность аудио/декодера/кодека/Player/ExoPlayer.
- Исправление подмены или My Wave.
- Определение песни, статусы и условия кнопок.
- Изменение FileInfo network/strict join.
- Административная интеграция.
- UI/UX и Windows.
- Ручная проверка фиксированного списка песен.

Legacy marker `A1_481_FORENSIC_SUMMARY` с `UNPROVEN_NO_EXACT_CURRENT_DECODER_SOURCE_JOIN` сам по себе не означает поломку аудио и не даёт основания исследовать или менять audio pipeline.

**Текущее решение:** продолжать только A1-513 — найти причину отсутствия exact MediaItem witness и закончить доказательство ID-B. Не расширять задачу. Не ломать ID-A. Не лезть в админку.
