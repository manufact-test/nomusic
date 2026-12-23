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

A1-511 source commit: `5292c1e44441ef8c0eff691fc784604a8a1b2008`.  
A1-511 compile/JVM workflow commit: `25fda6e7f1d993a12310b3f5a18d29e910ec1b80`.

После source commit два старых workflow, предназначенных для выпуска/проверки именно 100.11, остановились на authorization gates:
- run `51329057200`: `A1_497_UNAUTHORIZED_ANDROID_CHANGES` — диагностические файлы A1-511 не входят в allowlist прежнего 100.11 prebuild gate;
- run `51329057302`: `A1-488 mandatory EXACT full-diff evidence gate` остановил owner-private workflow; `build-and-deliver` был skipped.

Это не результат компиляции A1-511. APK не создавался. Старые release gates не менять и не ослаблять.

Для A1-511 добавлен отдельный workflow:
`.github/workflows/android-a1-511-current-period-track-id-jvm.yml`.

Он выполняет:
- compile-only task `:app:compileDebugJavaWithJavac`;
- JVM regression tests для `NativeSourceBatchTraceTest`, `NativeRamilTrackOnlyLineageTest` и `NativeRendererStreamEvidenceTest`;
- проверку, что защищённые ID-A/status/admin/audio файлы не менялись.

Workflow использует `ubuntu-24.04-arm`, чтобы исполнять pinned ARM AAPT2. Первый run `51330407567` использовал x64 runner и остановился до компиляции. Второй run `51330680170` дошёл до Gradle compile, но остановился на отсутствующем ephemeral `PrivateMediaItemSessionProducerTarget`; штатная генерация private targets ещё не была включена. Третий run `51331448259` остановился при чтении draft XAPK release asset: read-only token не видит этот private draft release. Workflow настроен на `contents: write` только для чтения закреплённого draft asset; в нём нет команд записи в репозиторий или публикации. В workflow включена та же read-only generation chain и обязательная очистка ephemeral source files. Эти сбои относятся к настройке validation workflow, а не являются результатом проверки нового join-кода. Workflow не выполняет `assembleDebug`, не создаёт APK и не публикует OTA.

После PASS отдельной A1-511 проверки диагностическая сборка может быть подготовлена штатной процедурой A1-497. VersionCode должен быть выше `24025639`. Единственное действие владельца — **Review deployments → Approve and deploy**. До этого Public Stable и установленная 100.11 не меняются.

