> **SUPERSEDED 26.12.2026 BY A1-562 / 100.34 FIRST-READ ID-B TZ.** Этот документ — только историческая диагностика 100.32. Больше не выполнять инструкции ждать 100.32/100.33, проверять «Багаж», согласовывать build или запускать Stable promotion. Актуальное полное ТЗ: `docs/android/CELIKOM-A1-562-10034-FIRST-READ-IDB-FUNCTIONAL-FIX-TZ-HANDOFF-20261226.md`. PUBLIC 100.31 оставлена, PRIVATE 100.34 установлена и диагностирована; next task — безопасный ID-B functional first-read и прямая выдача PRIVATE APK 100.35 при доступной версии.

---

# CELIKOM A1-559 — 100.32 HONOR 50: результат ID-B same-read и точное следующее задание

**Дата:** 25.12.2026  
**Репозиторий:** `manufact-test/nomusic`  
**Рабочая ветка:** только `main`  
**HEAD main до этого documentation-only обновления:** `b8946002ec4f1c5cbc15a5e20322f0c0998380ac`  
**Последний product/source build:** `4cac2b704693d4b02055400b698cb1af9e8a2601`  
**Кодовая правка A1-558:** `e7601e79bccbcf04315a1d146dbad30324284edd`

> Это единственная текущая передача. Она supersedes прежние указания «ждать диагностику 100.31» и «исправить Environment / ждать Approve and deploy для 100.32». Не продолжать старый approval flow. В текущем цикле ID-B владелец получает только приватный APK, устанавливает его вручную и присылает TXT. Публичная Stable-публикация не выполняется.

## 1. Текущие версии — не путать PUBLIC STABLE и PRIVATE TEST APK

### Публичная версия

- **PUBLIC STABLE:** CELIKOM **100.31 / versionCode 24025659**.
- Package: `pro.celikom.yandex.nativeclonelab`.
- SHA-256: `309e8213f5f0322ff51562a7b1d12ad5cf8fc6e3cb95c90fe2d83d0dd29fb529`.
- Это последняя публичная версия. Не менять её, не перепубликовывать и не заменять в Stable feed.

### Версия, установленная владельцем для текущего теста

- **PRIVATE TEST APK:** CELIKOM **100.32 / versionCode 24025660**.
- Install mode: `UPDATE_EXISTING` only. Это обновление уже установленного приложения, не first install.
- APK size: **72,593,446 bytes**.
- APK SHA-256: `06b584fee355f14ab727e412696ddc993d6dfc3f3b445c0055c48f7daf9b5842`.
- Owner signer SHA-256: `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- Owner signer, package, manifest и точные APK bytes были независимо проверены.
- Owner build: [51838709377](https://github.com/manufact-test/nomusic/actions/runs/51838709377), SUCCESS, attempt 1; private artifact ID `17869463133`.
- Exact APK verification: [51839755995](https://github.com/manufact-test/nomusic/actions/runs/51839755995), SUCCESS; verification artifact ID `17869339098`.
- Source/JVM checks: [51838709274](https://github.com/manufact-test/nomusic/actions/runs/51838709274) и [51838709465](https://github.com/manufact-test/nomusic/actions/runs/51838709465), SUCCESS.
- **HONOR 50 installation is confirmed by the new diagnostic marker `WINDOW_BUILD_VERSION=V24025660`.** Следовательно, 100.32 уже запускалась на устройстве.
- 100.32 **не является PUBLIC STABLE**. Не существует подтверждённого факта её публикации в Stable feed/OTA.

## 2. Диагностические файлы и сравнение

### Предыдущий sample — 100.31

- File: `CELIKOM-A1-Diagnostics-1798225207500.txt`.
- Marker: `WINDOW_BUILD_VERSION=V24025659`.
- Size: 1,175,051 bytes.
- SHA-256: `07dcd6b7419f51d7b194797c5cfe4851cb82c223ccef7025b873eac2f4f82c3f`.
- A1-513 coverage: `join_attempts=101`, `exact_chains=15`, `complete_successes=15`, `selected_reads=15`.
- A1-512 current-period join: 15 unique Periods, **0** `idb_confirmed=YES`; в старом пути были `MEDIAITEM_WITNESS_UNAVAILABLE` и `MEDIAITEM_TRACK_REFERENCE_MISMATCH`.
- Вывод: A1-513 уже умел получать 15 точных ID-B цепочек, но старый A1-512 не мог присоединить доказательство, потому что повторно читал/сопоставлял MediaItem отдельно.

### Текущий sample — 100.32

- File: `CELIKOM-A1-Diagnostics-1798229799926.txt`.
- Marker: `WINDOW_BUILD_VERSION=V24025660`.
- Size: 1,104,038 bytes.
- SHA-256: `68dbd71e4a81d916af4d704fcacf34e60fa4fb88854940144d6f87d6f46d8175`.

**Основные строки покрытия:**

`A1_513_IDB_READONLY_COVERAGE`:
- `join_attempts=79`
- `exact_chains=10`
- `complete_successes=10`
- `join_rejected_or_metadata_incomplete=69`
- `child_births_observed=11`
- `prepared_periods_observed=11`
- `issuer_evidence_observed=21`
- `issuer_track_bound_observed=10`
- `issuer_unscoped_observed=11`
- `issuer_unscoped_rejected=0`
- `issuer_track_conflicts=0`
- `conflicts=0`
- Все capacity/saturation flags — false.

`A1_530_IDB_AUDIT_SUMMARY`:
- `reads=79`, `selected_reads=11`
- `child_events=22`, `child_retained=22`, `child_evicted=0`
- `selected_ds_events=11`
- `retained_frames=11`, `evicted_frames=0`
- `graph_scan_inaccessible=0`.

`A1_530_IDB_GATE_HISTOGRAM`:
- `EXACT=10`
- `NO_EXACT_ISSUER_EVIDENCE=1`
- `SELECTED_MEDIAITEM_UNAVAILABLE=68`.

В A1-512 `A1_CURRENT_PERIOD_TRACK_ID_JOIN` записано 48 строк, но они относятся к **11 уникальным Period**. 18 строк `idb_confirmed=YES` — это live/critical-archive copies, то есть **10 уникальных успешных join**, а не 18 разных песен. Число уникальных Period — 11; из них 10 exact и один fail-closed.

**Не считать 68 `SELECTED_MEDIAITEM_UNAVAILABLE` как 68 неудачных песен.** Это повторные callbacks после того, как выбранный MediaItem уже отсутствует в текущем чтении. В каждом из 10 успешных Period есть первоначальное exact selected-MediaItem чтение; повторные callbacks не создают новую песню и не отменяют уже записанное exact proof.

## 3. Десять уникальных exact ID-B результатов 100.32

Для каждого из этих десяти Period в диагностике есть exact A1-513 resolution, совпадающий creator/setter/public Track ID, FileInfo issuer, привязанный к тому же Track reference/Track field, и точная цепочка object references. Original signed source Track metadata присутствует и относится к этому exact Track.

| Public Track ID | Original source Track title | Artist |
|---|---|---|
| `67304889` | Ананасовый сироп | Natan, Ганвест |
| `105428640` | Тают | КАМАС |
| `131869443` | Прости за любовь | ТРАВМА |
| `158884817` | Войди | Плахой, Друг Кондуктора |
| `123155070` | Я буду е***ь | Moreart, Harddope, IHI |
| `134447816` | Черный Benz | Татем |
| `144998587` | СВЕТЛАНА! | NEXTIME |
| `77509342` | Девочка | Vnuk, Лёша Свик |
| `17198666` | Не забуду | Птаха |
| `94973319` | Любовь, удар, нокаут | domiNo |

У всех десяти в `A1_530_IDB_PERIOD_EVIDENCE`:
- `first_gate=EXACT`;
- `a1537_source_id_matches_creator_setter=YES`;
- exact setter ID и exact Track-bound FileInfo issuer;
- original source Track metadata complete.

Это не mapping по title/time/order. Это результат точной объектной цепочки и same-read resolution.

## 4. Единственный неполный Period — «Багаж»

Первый frame:
- Period epoch: `1`.
- Track title в source context: «Багаж».
- Candidate ID: `146575031`.
- `setter_id=NONE`.
- `source_setter_frame_status=SOURCE_SETTER_ID_UNAVAILABLE`.
- `issuer_status=NO_EXACT_TRACK_BOUND_FILEINFO_API_ARGUMENT`.
- `A1_513` outcome: `NO_EXACT_ISSUER_EVIDENCE`.
- Child birth и selected Period evidence наблюдались; отдельный точный FileInfo API argument для `146575031` в TXT не найден.
- Единственное наблюдение ID `146575031` — TCA creator constructor candidate. Сам по себе этот candidate **не разрешает ID-B**.

**Правильное поведение — оставить ID-B UNKNOWN/NONE.** Не подставлять этот candidate, ID-A, MediaSession ID, FileInfo ID соседней песни или любой другой fallback.

Следующая задача — read-only выяснить, почему для самого первого Period не было exact Track-bound FileInfo issuer/setter evidence: запрос действительно не происходил до начала наблюдения, callback не был захвачен или есть конкретный дефект observer timing. Не объявлять root cause по одному отсутствующему event. Если FileInfo issuer реально не существует для этого периода, fail-closed является правильным результатом; не нужно «чинить» отсутствие доказательства за счёт ослабления gate.

## 5. Важное исправление прежней ошибочной интерпретации

В предыдущем ответе было заявлено, что ID-B якобы указывает на следующую песню. **Это утверждение не доказано и не должно переноситься в код или дальнейшие решения.**

Причина ошибки: сравнивались ID-B source metadata и `snapshot_title` из `CURRENT_CUSTOMER_SONG`. Это отдельный ID-A/global snapshot, который в отдельных событиях обновляется позже. Он не является источником metadata для ID-B.

В самом audit:
- `metadata_relation=INSUFFICIENT` и `metadata_proof=UNATTRIBUTED_UNTIL_FULL_IDB_GATE` относятся к предварительному сравнению snapshot;
- `a1542_display_matches_previous_source_title` явно не является доказательством identity;
- `A1_548_IDB_PERIOD_NEIGHBOR` — только контекст соседних Period, не identity proof;
- `A1_548_IDB_CANDIDATE_CONTEXT` с `DIAGNOSTIC_ONLY_UNBOUND` не может авторизовать ID-B.

Для ID-B использовать exact A1-513 resolution, source Track metadata и same-read object chain. Не использовать snapshot/title/time/order/neighbor/prefetch для связывания ID.

## 6. Что именно сделал A1-558 — это продолжение исходного плана, не новая архитектура

Код A1-558:
- В renderer path A1-513 один раз получает выбранный MediaItem и exact resolution.
- Тот же selected MediaItem и та же resolution передаются в A1-512.
- `StageBAudioEvidence.isExactA1513IdBResolutionForCurrentPeriod(...)` проверяет тот же Period, Source, Track, Wrapper, Album, selected MediaItem, original parent/child, descriptor, prepared DataSource, setterEpoch и exact issuer evidence.
- Selected derived child не приравнивается к отдельному original parent MediaItem.
- FileInfo issuer ID остаётся отдельным от public Track ID. **Не возвращать ошибочное требование, что issuer ID обязан численно равняться public Track ID.** Public Track ID подтверждается своей creator/setter/original Track связью; issuer должен быть привязан к exact Track field/reference.
- Regression tests в `A1513IdBReadOnlyWitnessTest.java` и `ci/test_a1_498_ota_diagnostics.py` покрывают same-read resolution и отказ при несовпадении Period/Source/Track/Wrapper/Album/MediaItem/parent/child/descriptor/DataSource/setterEpoch/issuer.

100.32 runtime evidence подтверждает, что эта связка сработала для десяти уникальных Period. **Не переписывать A1-558 и не заменять её другой архитектурой.**

### Отдельный участок для проверки — не менять вслепую

В `ExitCallsiteWitness.java` остаётся отдельный FileInfo callback путь:
- FileInfo API hook вызывает `reconcileA1512LateIdBForLiveCurrentSource()`;
- эта функция вызывает `NATIVE_RENDERER_EVIDENCE.currentExactSourceMediaItemWitness()`, затем повторно классифицирует сохранённый renderer witness;
- этот вызов находится вне основного `emitCurrentPeriodSourceTrackIdJoin(...)` renderer path и вне тела `tryBindA1512LateIdBForCurrentSource(...)`.

Следующий чат обязан выяснить read-only:
1. Может ли этот отдельный callback path сам записать успешный ID-B join, либо он только повторно валидирует уже сохранённый renderer witness и fail-closed при отсутствии exact tuple.
2. Есть ли в 100.32 diagnostic успешные joins, созданные именно им. Десять успешных join совпадают по Period/Source/Track/MediaItem/ID с renderer `A1_CURRENT_PERIOD_TRACK_ID_JOIN`; timestamps совпадают в 9 случаях и отличаются на 1 ms в одном. Это не доказывает, что reconcile path создавал joins.
3. Соответствует ли этот отдельный путь исходному требованию same-read.

**Не удалять этот путь, не переносить код и не менять архитектуру без конкретного доказательства и отдельного согласования с владельцем.** Не путать наличие функции с доказательством, что именно она создала 10 успешных join.

## 7. Полноценное ДЗ следующему чату

Работать строго по порядку.

### Этап A — восстановить исходное ТЗ и текущее состояние

1. Прочитать этот A1-559, `NEXT-CHAT.md`, A1-508, A1-512, A1-513, A1-550, A1-556, A1-557, A1-558, APK ledger.
2. Получить фактический текущий HEAD `main`; не использовать SHA из старого чата как текущий.
3. Проверить, что product source остаётся на A1-558, а после build commit нет неучтённых Android product-code изменений.
4. Посмотреть exact A1-558 diff и существующие regression tests. Не переписывать то, что уже работает.
5. Пересчитать вышеуказанные diagnostic counts из файла `CELIKOM-A1-Diagnostics-1798229799926.txt`, если TXT доступен в текущем контексте. Не опираться на ошибочное предыдущее текстовое заключение.

### Этап B — read-only закрыть единственный открытый вопрос

1. Проследить первый Period «Багаж» / epoch 1: TCA candidate `146575031`, setter NONE, FileInfo issuer evidence отсутствует.
2. Проверить фактический порядок событий: source Track/creator birth, successful setter frame, FileInfo API argument, selected renderer Period, prepared DataSource и момент включения diagnostic hooks.
3. Установить, был ли FileInfo API argument реально вызван для `146575031` до/после старта наблюдения. Отсутствие event в TXT не доказывает, что вызова не было.
4. Если issuer не поступал — оставить этот ID-B UNKNOWN; это корректный fail-closed. Не добавлять fallback.
5. Проверить отдельный `reconcileA1512LateIdBForLiveCurrentSource()` путь из раздела 6. Не удалять его без доказательства.
6. Подтвердить, что десять exact результатов действительно проходят исходные acceptance criteria A1-508/A1-513 и что нет доказанного cross-track carryover. Не использовать global snapshot как эталон ID-B.
7. Подготовить короткий итог: что доказано, что осталось неизвестным, нужен ли вообще новый APK.

### Этап C — решение до изменений

- Если A1-558 выполняет исходное ТЗ, десять issuer-backed Period подтверждены, а единственный первый Period корректно fail-closed без issuer — **не писать новый код и не собирать новый APK**. Доложить владельцу, что ID-B core доказан в пределах имеющихся issuer-backed событий, с одним корректно UNKNOWN Period. Остановиться и ждать отдельного задания на административную интеграцию.
- Если найден конкретный дефект в уже согласованной ID-B read-only реализации — сначала показать точную причину, affected method/file, доказательство из TXT и минимальный план исправления. Не предлагать новую архитектуру.
- В рамках прежнего согласованного ID-B scope можно исправлять только узкий доказанный дефект после фиксации root cause и тестов. Любое изменение архитектуры, ID-A, production FileInfo, аудио или защищённых компонентов сначала остановить и согласовать с владельцем.
- Не создавать дополнительные диагностические подсистемы. Сначала использовать уже существующие события и тесты.

### Этап D — если и только если нужен новый APK

Следующая private diagnostic версия, если исправление действительно потребуется:
- ожидаемый следующий candidate: **100.33 / versionCode 24025661**;
- перед использованием обязательно проверить APK ledger, фактический main, owner builder allowlist и version guards;
- package тот же; install mode `UPDATE_EXISTING`;
- permanent owner signer тот же;
- source/JVM + Android compile gates, затем один owner-signed private build, затем независимая проверка exact APK package/version/signer/size/SHA;
- отдать владельцу **непосредственно APK для скачивания**. Владелец устанавливает его вручную поверх установленной версии и присылает один TXT с `WINDOW_BUILD_VERSION=V24025661`.

**В этом диагностическом цикле ЗАПРЕЩЕНО:**
- менять Stable manifest или generic Stable APK;
- менять promotion request/owner marker для публикации;
- запускать protected promotion, ждать `android-stable-production`, просить владельца нажимать Approve;
- запускать Floki root, менять сайт или OTA feed;
- использовать GitHub Environment как обязательный шаг для выдачи тестового APK.

Нужны сборка и независимая проверка exact APK, а не публичная публикация.

## 8. Что категорически запрещено трогать

### ID-A — полностью заморожен

Не менять:
- определение текущей песни и primary/public Track ID;
- matching, song substitution и production actions;
- общие статусы, кнопки и их условия;
- `publisherTrackIdForState()`;
- `publisherForAction()`;
- `windowVersionStatus()`;
- `canSuggestWindow()`;
- `canUploadWindow()`;
- `NativeCurrentSong`;
- `NativeWindowSongPresence`;
- `NativeYandexTrackLink` и ID-A consumers.

ID-B не должен влиять на ID-A ни прямо, ни через общий state.

### Аудиоядро — полностью заморожено

Не менять:
- Playback, Start/Stop, «Мою волну»;
- ExoPlayer, Media3, decoder/codec;
- audio routing/output, renderer, playback state;
- GOLDEN baseline `24025620`.

### Остальные запрещённые области

Не менять:
- production FileInfo network flow, его запросы/ответы, grants и strict joins;
- Update Center/OTA internals;
- auth, accounts, backend/API, server, admin;
- Windows, browser extension;
- website/CMS и `.github/deploy/floki-maintenance-request.sh`;
- signing keys, Floki/root infrastructure и release workflows;
- отдельный A1-514 first-install project;
- любые unrelated project changes.

### Правила ID-B

- ID-B — независимая read-only система доказательств.
- Не подключать ID-B к ID-A, UI, кнопкам, actions, statuses, API или админке.
- Не использовать MediaSession, display snapshot, title/time/order/neighbor/prefetch или surrogate ID как fallback.
- Не приравнивать FileInfo issuer ID к public Track ID. Их связь доказывается exact Track field/reference, а не обязательным числовым равенством.
- Не восстанавливать удалённый A1-556 отдельный probe.
- Не требовать producer frame как обязательное условие ID-B core: в A1-558 это `NOT_REQUIRED_FOR_IDB_CORE`.

## 9. Работа с Git и APK — обязательный процесс

- Все Android product changes/tests — только в `main`.
- Перед любым изменением получить реальный текущий HEAD.
- Не использовать `feature/android-main-update-center-20261220` для разработки и не сливать её в main.
- Не делать blind cherry-pick/merge, force push, hard reset или history rewrite.
- Не менять больше файлов, чем необходимо для подтверждённого ID-B дефекта.
- Текущий release request [51840140981](https://github.com/manufact-test/nomusic/actions/runs/51840140981) не создал pending deployment. **Он не является ожидающим owner approval и не должен перезапускаться.** Не просить владельца менять GitHub Environment.
- Текущий процесс для ID-B — private APK only. Публичная публикация возможна только по отдельному будущему указанию владельца после завершения ID-B.

## 10. Условие остановки

Сначала завершить read-only анализ и сообщить владельцу конкретный результат. Не запускать новый тестовый цикл и не собирать APK, если код менять не требуется.

Если ID-B core полностью удовлетворяет исходному ТЗ, доложить доказательства и остановиться. Административную интеграцию не начинать: ждать отдельного задания владельца.

Если требуется узкое исправление, выполнить его только в согласованной ID-B read-only области, доказать тестами, проверить полный diff и только после этого собрать приватный APK. Владелец сам устанавливает APK. Публичного релиза в этом цикле нет.
