# CELIKOM A1-511 — Current Period Source → Creator Track ID: read-only diagnostic

**Дата:** 23.12.2026  
**Репозиторий:** `manufact-test/nomusic`  
**Рабочая ветка:** `main`  
**Baseline на HONOR 50:** CELIKOM 100.11 / versionCode `24025639`

## 1. Цель

Продолжить исходную задачу ID-A / ID-B из A1-508 без изменения её границ.

Нужно установить, можно ли получить публичный Yandex Track ID именно для композиции, выбранной текущим Player Period, используя существующие связи объектов.

Это отдельная read-only диагностика ID-B. Она не используется для определения песни, статусов, кнопок, аудио или административной системы.

## 2. Причина предыдущего смещения

A1-510 показал, что TCA constructor candidate и MediaSession snapshot могли наблюдаться рядом по времени, но не были связаны одним и тем же Track object. Следующий Track мог быть создан заранее, пока snapshot ещё описывал предыдущую композицию.

Поэтому:
- TCA constructor ID сам по себе не доказывает текущую композицию;
- MediaSession title/id не являются источником атрибуции публичного Track ID;
- последний созданный setter нельзя автоматически считать setter-ом текущего Period;
- FileInfo response с `REQUEST_TRACK_UNSEEN` не является подтверждением.

## 3. Реализованная read-only цепочка

### 3.1 NativeSourceBatchTrace

Добавлен `inspectSuccessfulSetterForSourceReadOnly(...)`.

Он просматривает ограниченную историю успешных setter frames и ищет единственную запись, у которой одновременно совпадают:
- исходный Track object;
- исходный Player Source object;
- точный TrackWrapper;
- исходный Album object либо точный wrapper-token, который реально был передан setter-у.

Он возвращает ID только при наличии успешного frame, идентифицированного публичного Track ID и единственного совпадения. Повторные успешные frames для одного Track + Source дают отказ `MULTIPLE_SUCCESSFUL_SETTERS_FOR_SOURCE`.

Метод не изменяет frame, counters, admission, S01–S08 или аудио. Он не выбирает последний frame.

### 3.2 StageBAudioEvidence

Добавлен `inspectCurrentPeriodSourceTrackId(source)`.

Проверки:
1. У Source существует ровно один не конфликтующий `NativeTrackSourceLink`.
2. Wrapper и Track существуют и совпадают по Java reference с уникальным tCa creator birth.
3. Creator birth принадлежит точному creator owner и имеет допустимую Flow scope (12/13/14).
4. Track действительно наблюдался в оригинальном Flow; для scope 12 требуется подтверждённый поздний Flow.
5. Если creator birth и Source link содержат Album, ссылки должны совпадать.
6. Constructor key должен иметь форму публичного Track ID.
7. Для этого же Source должен существовать ровно один успешный historical setter frame.
8. ID setter frame обязан быть равен tCa creator constructor key.

Только после всех проверок возвращается `EXACT_CURRENT_PERIOD_CREATOR_ID` и candidate ID. При любом расхождении candidate остаётся пустым, а в событии записывается причина отказа.

Путь не требует MediaItem и не вызывает существующий `FILEINFO_STRICT_CURRENT_JOIN`.

### 3.3 NativeRendererStreamEvidence

Существующий `CurrentPeriodSourceProbe` теперь получает пару `period, source`.

Оба значения передаются из уже наблюдаемого `ActivePeriodSourceRead`. Callback вызывается только внутри прежнего строгого `exactCurrentSourceRead`, после уже существующих проверок:
- current PeriodID;
- выбранный SLOT_B;
- source match;
- текущий holder всё ещё содержит исходный Source.

Новых hooks, reflection reads, Player calls или Source mutations не добавлено. Существующие проверки и ветвления не ослаблены.

### 3.4 ExitCallsiteWitness

Добавлено owner-only bounded diagnostic event:

`A1_CURRENT_PERIOD_TRACK_ID_JOIN`

Событие содержит:
- build marker и последовательный номер;
- outcome/reason;
- candidate ID только при полном exact join;
- creator key и setter ID для сравнения;
- непрозрачные identity tokens Period / Source / Track / Wrapper / Album;
- creator scope и setter epoch;
- owner_epoch;
- snapshot revision, snapshot_id, title, artist, album;
- elapsed timestamp.

Snapshot записывается как отдельное contemporaneous observation. Он не участвует в выборе ID.

Лимит — 192 уникальные записи на процесс. Дедупликация включает identity tokens, outcome, candidate, revision и owner_epoch.

## 4. Regression tests

Добавлены проверки:
- исторический Source setter возвращает ID текущего Source даже после создания следующего prefetched Track;
- wrapper-token не принимается за независимый Album;
- track-only creator допускается только при точном wrapper-token setter frame;
- два успешных setter frames для одного Track + Source дают fail-closed;
- несовпадение creator key и setter ID не выдаёт candidate.

Тесты находятся в:
- `tests/src/pro/celikom/a1exitwitness/NativeSourceBatchTraceTest.java`;
- `tests/src/pro/celikom/a1exitwitness/NativeRamilTrackOnlyLineageTest.java`.

## 5. Жёсткие ограничения

Не менять:
- ID-A и существующий основной механизм;
- определение песни и проверку наличия CELIKOM версии;
- общие статусы «есть» / «нет»;
- условия доступности, открытия и закрытия кнопок;
- Android audio patch;
- FileInfo strict join и его проверки;
- API, административную систему и две внутренние зелёные отметки.

Не объединять ID-A и ID-B. Не использовать новый ID-B в UI или админке до последнего этапа исходного ТЗ.

Диагностика не меняет Player Source, MediaItem, audio stream, playback state, network request или owner state.

## 6. Проверка на HONOR 50

Владельцу **не выдаётся фиксированный список песен**. Предыдущие ручные ссылки и таблицы уже проверялись; повторять их не нужно.

После отдельного диагностического выпуска владелец просто слушает свою «Мою волну» как обычно. Никаких названий заранее вспоминать не требуется.

После сессии нужна новая диагностика с build marker:

`A1_511_CURRENT_PERIOD_SOURCE_CREATOR_ID_20261223`

Анализировать:
- все `A1_CURRENT_PERIOD_TRACK_ID_JOIN` по seq и observed_at_ms;
- `period_token`, `source_token`, `track_token`, `wrapper_token`;
- creator key против setter ID;
- setter_epoch против snapshot revision/id/title;
- outcome и причины отказа;
- owner_epoch и границы сессии.

Успех — повторяемый `EXACT_CURRENT_PERIOD_CREATOR_ID`, в котором candidate ID подтверждён точной связью текущего Period Source, оригинального Track creator и успешного setter frame. Одного совпадения с названием недостаточно.

## 7. Проверка и выпуск

A1-511 product source commit: `5292c1e44441ef8c0eff691fc784604a8a1b2008`.  
A1-511 compile/JVM workflow commit: `25fda6e7f1d993a12310b3f5a18d29e910ec1b80`.  
Dedicated source-validation run: `51332845750` — **SUCCESS**.

### CELIKOM 100.12 / versionCode 24025640 — signed, approved and publicly published

- Version-specific prebuild gate, exact A1-511 source/test allowlist and main version allowlists passed.
- Source-only run `51347026026` — **SUCCESS**: exact prebuild gate, existing source contracts, JVM regressions and A1-511 tests PASS.
- Owner-private validation run `51346773195` — **SUCCESS**: exact full-diff gate, private target generators and protected source checks PASS; `build-and-deliver` was skipped on ordinary push as designed.
- Separate A1-511 compile/JVM run `51332845750` — **SUCCESS**.
- Owner-signed build [51347432977](https://github.com/manufact-test/nomusic/actions/runs/51347432977) — **SUCCESS**. CELIKOM 100.12 / versionCode `24025640`; package `pro.celikom.yandex.nativeclonelab`; `UPDATE_EXISTING`; APK size **72 548 390 bytes**; SHA-256 `a632e56bc48ff298d10232e7998f544bc0c1aeb50be0178c2975a251b3d01aa3`; owner signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- Exact independent APK verification [51349214812](https://github.com/manufact-test/nomusic/actions/runs/51349214812) — **SUCCESS**.
- Isolated Floki CI staging [51349427596](https://github.com/manufact-test/nomusic/actions/runs/51349427596) — **SUCCESS**; exact private candidate staged.
- Protected owner approval [51349643309](https://github.com/manufact-test/nomusic/actions/runs/51349643309) — **SUCCESS**. The real deployment approval was independently rechecked by the root consumer.
- Floki root publication [51351663141](https://github.com/manufact-test/nomusic/actions/runs/51351663141) — **SUCCESS**. Root matched the mirror to current GitHub `main`, matched the installed root consumer to the reviewed source, reverified the owner-only HTTPS receipt, independently checked the GitHub approval, published the immutable APK, generic APK and stable feed, verified public HTTPS bytes and restored the active timer.
- Root log confirmations: `A1_497_ROOT_ORIGIN_PRIVATE_HTTPS_RECEIPT_REVERIFIED`, `A1_497_GITHUB_OWNER_DEPLOYMENT_APPROVAL_INDEPENDENTLY_VERIFIED`, `A1_497_STABLE_OWNER_APPROVED_HTTPS_VERIFIED`, `A1_511_10012_ROOT_PUBLICATION_AND_TIMER_RESTORE_COMPLETE`.
- Public manifest: `https://celikom.com/updates/android/a1-stable.json`.
- Immutable APK: `https://celikom.com/releases/android/a1/24025640-a632e56bc48ff298d10232e7998f544bc0c1aeb50be0178c2975a251b3d01aa3.apk`.
- Generic APK: `https://celikom.com/downloads/android/CELIKOM-Android-stable.apk`.
- Public Stable is now **100.12 / 24025640**. The previous HONOR 50 installation remains 100.11 until the owner performs the in-app OTA.
- Post-publication cleanup [51352527761](https://github.com/manufact-test/nomusic/actions/runs/51352527761) — **SUCCESS**; `.github/deploy/floki-maintenance-request.sh` restored to safe no-op in commit `17f705a057045bba7bf2adceb73f9da78960a56d`. No pending root operation.

### Результат runtime QA 100.12 — диагностика получена; ID-B не закрыт

Файл \`CELIKOM-A1-Diagnostics-1798023091581.txt\` подтвердил \`version_code=24025640\` и содержит A1-511 current-period events.

- Сессия помечена \`BOUNDED_PREFIX_AND_TAIL\`; это не полный непрерывный журнал.
- Видно 14 строк \`A1_CURRENT_PERIOD_TRACK_ID_JOIN\`, seq 2–15: 13 \`EXACT_CURRENT_PERIOD_CREATOR_ID\` и одна \`SOURCE_SETTER_ID_UNAVAILABLE\`.
- Две пары строк повторяют те же object tokens; 13 exact строк нельзя считать 13 разными песнями.
- Для seq 2/3 и seq 4/5 snapshot title меняется при неизменных Period/Source/Track/Wrapper/Album tokens и candidate ID.
- В коде \`emitCurrentPeriodSourceTrackIdJoin(...)\` candidate берётся из exact source/creator/setter identity, но title/artist/album берутся из отдельного \`CURRENT_CUSTOMER_SONG.snapshot()\`. Snapshot metadata не доказывает название песни для candidate.
- Seq 13: creator key \`23162188\`, scope 14, setter epoch 14; exact successful setter frame найден, но \`identified/originalPublisherId\` отсутствует. Нужен разбор, почему issuer ID не прикрепился к frame.
- Видимые seq 1 и revision 9 отсутствуют; сначала проверить bounded export/deduplication и полноту observer callbacks.

Полный разбор и следующий диагностический цикл — [A1-512](CELIKOM-A1-512-10012-RUNTIME-ID-B-COVERAGE-AND-NEXT-DIAGNOSTIC-HANDOFF-20261223.md).

**Вывод:** A1-511 показал рабочие exact object-reference связи на части наблюдений, но полнота ID-B и правильное соответствие ID ↔ metadata конкретной песни ещё не доказаны. Никакой административной интеграции пока нет. ID-A, song detection, общие статусы, кнопки, audio/player/patch и FileInfo strict join не менять.