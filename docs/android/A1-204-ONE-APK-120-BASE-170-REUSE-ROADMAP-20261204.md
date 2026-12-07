# CELIKOM Android A1 — ПЛАН №204: единая APK на совместимой #120 с переносом результатов #170

> **A1-298 (07.12):** исправлен конкретный дефект DEX-декодера в наших статических проверках: `const/4` 11n хранит регистр и literal в двух разных nibble, а общий helper ошибочно читал их как один номер регистра. Исправление внесено в AlbumId и TrackId CFG; дополнительно уточнены wide writes, чтобы не сохранять устаревший Track alias в верхнем регистре. Добавлены синтетические регрессии. [A1-298](A1-298-DEX-REGISTER-DECODER-CONST4-WIDE-ALIAS-REPAIR-20261207.md). Подписанный CI ещё ожидается: прошлый результат 9 invalid пока не считать устранённым, BETA109 не выпускать.

> **A1-297 (07.12):** подписанный оригинальный #120 аудит `@albumId` по ровно 10 исходным API callsites [#47897099127](https://github.com/manufact-test/nomusic/actions/runs/47897099127) технически **SUCCESS**, но **НЕ** подтвердил semantic AlbumId выбранного Source: одно direct поле `OTHER_OWNER_NOT_SOURCE_BOUND`, 9 CFG путей `CFG_WRITE_REGISTER_INVALID` означают границу нашего анализатора (НЕ подтверждённое отсутствие ID). EditionId остаётся неподтверждённым. Не превращать source-only queue/issuer proof в аудио admission, не выпускать BETA109. [A1-297](A1-297-SIGNED-ALBUMID-ANNOTATED-CALLSITE-CFG-PROVENANCE-20261207.md).

> **A1-296 (07.12):** добавлен независимый источник доказательства текущей очереди `PlaybackInfo PeriodID → SLOT_B → exact original MediaPeriod/Source` с защитой от Next/prefetch и двух разных поколений setter. Он пересекается с независимым publisher-certified `TrackId+AlbumId+editionId+duration` только после исходного prepare и только для того же Source/Track/Album. [A1-296](A1-296-SOURCE-FIRST-EXACT-ISSUER-CURRENT-PERIOD-QUEUE-JOIN-20261207.md). **Это НЕ аудиоподмена**: issuer semantic ID production producer ещё не подключён, owner file-store не материализован под текущую очередь, live Child still null-selected → ORIGINAL. Сохранить запрет на очередную бессмысленную APK.

> **07.12, продолжение после BETA108 — source-only, без новой APK.** В [A1-295](A1-295-BETA108-FAIL-FIRSTOPEN-CERTIFIED-ISSUER-BRIDGE-20261207.md) устранён конкретный внутренний API-разрыв: подтверждённый издателем selected Source теперь можно передать в callback **после** создания реального returned Ir8 и установленной Factory, с проверкой на первом DataSource.open. Полученные издательские TrackID/AlbumID/editionID/duration сохраняются только после строгой original-source certification и отзываются по Next. Java/class-backed regression PASS. **НО** production issuer AlbumID+editionID/queue callback ещё отсутствует, реальный Child hook пока вызывает нулевой coordinator и отдаёт ORIGINAL, поэтому приватный export теперь заблокирован до его исправления. Не выдавать source-only/API PASS за слышимую подмену.

> **АКТУАЛЬНО ПОСЛЕ HONOR 50 BETA108 / 07.12.2026 — ПОДМЕНЫ НЕТ.** Реальная BETA108 подтвердила, что отдельный Child-call proof стал частично рабочим (`B108_CHILD_CALL_PROOF_ACCEPTED=FEW`), но `S08_RENDERER=MISSING`, `SOURCE_FIRST=NOT_CONNECTED`, `B99_ALT_READ_NO_CURRENT_SLOT=MANY`, декодер AAC и только 29 379 ALT producer reads, не подмена. **КОНКРЕТНЫЙ СТАТИЧЕСКИЙ БЛОКЕР:** `ExitCallsiteWitness` вызывает `CelikomMode0SourceFirstChild120.chooseAtOriginalChild(...,null,null,null,null)`, который по контракту всегда возвращает оригинальный Child. В существующей `NativeEarlySourceLifecycleBridge.onSourceBoundPublisherFileInfo` отсутствует production caller с независимым AlbumId/editionId издателя. Следующая разработка должна подключить существующий класс-совместимый Factory/DataSource через real selected Track+Album+edition+queue/current PeriodID и signed approved asset, а не исправлять очередную coroutine identity. **Не отдавать очередную APK, пока источник действительно не переключается.** Разбор: [A1-294](A1-294-BETA108-HONOR50-FAIL-REAL-FACTORY-SOURCE-FIRST-GAP-20261207.md).

> **АКТУАЛЬНОЕ РЕШЕНИЕ ВЛАДЕЛЬЦА ПОСЛЕ HONOR/BETA76, 04.12 — [ПЕРЕДАЧА №229](A1-229-NEXT-CHAT-BETA76-SOURCE-FIRST-NO-SIGNING-20261204.md).** Одна #120/BETA76 APK реально установлена и работает на HONOR 50: штатный UI, авторизация, обычная музыка, живые mode0/1/2 и Exo open/read. Технический **HOST-0 запуск/совместные callbacks ПРИНЯТ как рабочая база**. **Не возвращаться к поиску подписей, иному host, #170 APK, переписыванию LSPatch и барьеру RELEASE-HOST для текущего приватного этапа.** Текущая задача — последовательная починка source-first → Album/Track/Child/Factory/DataSource → реальный ALT open/read → оригинальный декодер согласно №204. Подмена пока **НЕ работает**, `SOURCE_FIRST_BATCH_READ_ONLY=true`; не снимать guard без необходимых проверок. Публичный выпуск/правовая совместимость и собственный LSPatch — отдельные отложенные задачи **после рабочей музыки**, с решением владельца и средствами от пожертвований. Исторические указания ниже «HOST-0 OPEN/BLOCKED, не переходить к audio» относятся к периоду **до** приёмки BETA76 и больше не ограничивают эту музыку.


> **АКТУАЛЬНО ПОСЛЕ HONOR 50, 04.12.2026 — BETA76 ПРОВЕРЕНА ВЛАДЕЛЬЦЕМ.** [Новая передача №228](A1-228-BETA76-HONOR50-OWNER-PLAYBACK-ACCEPTANCE-NEXT-20261204.md). Владелец установил BETA76 на HONOR 50: штатный UI, авторизация и **обычная музыка работают**. Диагностика V76 подтверждает реальные вызовы mode 0/1/2, `EXO_OPEN_OK/EXO_READ_POSITIVE=MANY`, `OWNER_RESOLVE_APPROVED=ONE`, но **подмена песен не работает**: `SOURCE_FIRST=NOT_CONNECTED`, `DATASOURCE_ARMED/AUDIO_OPEN/AUDIO_READ=NONE`. Точные видимые проблемы: `MODE0_OWN_CLASS_PUBLISHER_CLASS_MISSING` / `MODE0_OWN_CLASS_PUBLISHER_LINKAGE_ERROR` (точная причина исключения ещё не установлена), `REAL_TRACK_ALBUM_CONSTRUCTOR_MISSING`, `MODE0_FIRST_OPEN_NO_EXACT_PREPREPARE_DATASOURCE`, `FIRST_OPEN_DEFERRED_ARM_REJECTED`. **HOST-0 запуск/штатный звук подтверждены на настоящем телефоне; полная source-first связность остаётся OPEN.** Продолжать в существующей #120, исправлять указанные связи, пользоваться всеми результатами ChromaSync/#170 по плану №204, без новой архитектуры, без собственного LSPatch сейчас. Не путать ошибку распознавания голоса «админы» с реальной задачей: владелец сказал «подмены песен». Старые утверждения «owner acceptance ещё не получена» ниже относятся к состоянию ДО этой проверки и здесь обновлены. 


> **ФАКТ ПОСЛЕ РЕАЛЬНОЙ ИНТЕГРАЦИИ, 04.12 — BETA76 HOST-0:** [Подробности №227](A1-227-BETA76-HOST0-ONE-APK-ANDROID13-OWNER-CHECK-20261204.md). **Одна APK уже собрана и приватно доставлена в GitHub draft**. [Native ARM13 CI #47416624801](https://github.com/manufact-test/nomusic/actions/runs/47416624801) SUCCESS: 75c publisher-main и наша CELIKOM-main, подписано постоянным собственным owner signer (UPDATE_EXISTING), одна APK, исходное приложение сохраняется; внутри ОДНОГО процесса CELIKOM все original mode0/1/2, 6 Media3, 8 Exo source, 12 Track hook имеют REGISTERED. Технический startup+registration этап пройден. **Статус задачи №1 пока OPEN**: необходимо подтвердить на HONOR 50 реальную работу интерфейса, авторизацию/обычное воспроизведение и вызовы компонентов (регистрация ≠ выполнение). Тестовая BETA76 НЕ является подтверждением альтернативного звука и не закрывает RELEASE-HOST. Не переходить к AlbumId/аудиоподмене до owner acceptance.

> **04.12 — ТЕХНИЧЕСКИЙ HOST-0, УТОЧНЕНИЕ ВЛАДЕЛЬЦА.** Использовать **наш уже существующий BETA75/#120 host и проверенную в предыдущей лаборатории схему LSPatch level2** для PRIVATЕ тестирования единой APK и работы нашего модуля; не отказывать себе в техническом восстановлении из-за прежнего внутреннего запрета level2 и не начинать всё заново. Это **не подтверждение прав на публичное распространение или подлинной подписи издателя**; RELEASE-HOST остаётся отдельной необходимой проверкой. Главная и единственная текущая задача — доказать, что все нужные CELIKOM компоненты в одной установленной APK работают в общем #120 runtime. До этого не переходить к audio/AlbumId/edition и другим задачам.

## ОБЯЗАТЕЛЬНЫЙ БЛОКИРУЮЩИЙ ЭТАП: ЗАДАЧА №1 — HOST-0 / единая запускающаяся #120 APK

**ИСТОРИЧЕСКАЯ ПОСТАНОВКА ДО ПРИЁМКИ BETA76 (см. №229). Технический запуск и живые callbacks в одной APK уже подтверждены на HONOR 50; теперь восстановление source-first и аудио — текущая задача.** Это уточнение порядка исполнения утверждённого №204, не новый план и не смена архитектуры. Имеющиеся результаты сохранить. Пока задача №1 не закрыта доказательствами, **запрещено переходить к любым последующим задачам, даже если они перечислены в старых документах и уже частично реализованы.** Эта инструкция имеет приоритет над прежними handoff, checkpoint, списками 19 gates и текстами о параллельной работе.

Критерии закрытия задачи №1 (обязательны все):
1. Собрана **одна** интегрированная CELIKOM APK на совместимой базе #120/BETA75, а не отдельные модули, тестовый адаптер или два приложения. Использовать уже сделанные наработки, не начинать #170 или архитектуру заново.
2. Для **технического HOST-0** собрать и проверить собственноручно подписанную единую APK, используя уже работающую приватную тестовую базу BETA75/LSPatch2. Отдельно помечать **RELEASE-HOST NO-GO** до допустимой схемы публичного выпуска; нельзя представлять нашу подпись как publisher, отключать auth/DRM/Play Protect или распространять publisher APK.
3. Именно эта интегрированная APK реально установлена и запущена на Android 13: штатный UI, CELIKOM и все необходимые уже реализованные компоненты запускаются и работают **совместно в одном runtime**. Проверка actual runtime-взаимодействия компонентов и обычного штатного воспроизведения, а не только их регистрации, компиляции или присутствия в сборке. Подтверждение результатами конкретной сборки и проверками на Android.
4. Зафиксированы точная ревизия исходников, идентификатор единой интегрированной сборки и проверяемые результаты реальной совместной работы компонентов. Только после этого технический HOST-0 становится PASS. RELEASE-HOST остаётся отдельным обязательным барьером до распространения.

**ИСТОРИЧЕСКИЙ БАРЬЕР ДО ПРИЁМКИ BETA76 — СНЯТ ДЛЯ ТЕХНИЧЕСКОЙ РАЗРАБОТКИ МУЗЫКИ:** сейчас прямо разрешено продолжать работу над selected Track/Album/edition → original Child/Factory → first open/read → audio по №204/№229. Допустимы только изменения и тесты, непосредственно необходимые для сборки, разрешённого запуска и проверки совместной работы уже имеющихся компонентов в одной APK. Не путать выполнение первой задачи с полной готовностью музыкальной подмены. Не выдавать неподтверждённую пользовательскую сборку. Не отключать read-only guard ради демонстрации запуска.

**Исторические факты до BETA76:** BETA75 запускалась на HONOR. [#47409928528](https://github.com/manufact-test/nomusic/actions/runs/47409928528) SUCCESS: одна APK, основное окно и отдельные исходные хуки на Android13. Но **реальная совместная работа всех компонентов в одном runtime ещё не доказана**. Исторический LSPatch2 допустим только как приватная исследовательская база. Технический HOST-0 OPEN; RELEASE-HOST NO-GO.

Если для допустимой интеграции требуется недоступное разрешение/официальный интерфейс или есть иной реальный внешний блокер, зафиксировать его и обратиться к владельцу только по существу. Не связываться с третьими сторонами от его имени без разрешения. **Не обходить блокер переходом к следующей задаче.**

---

> **УТОЧНЕНИЕ К ИСХОДНОМУ ПЛАНУ №204 (04.12), НЕ СМЕНА КУРСА:** [Точный анализ HOST #120 и уже живых хуков](A1-210-HOST120-REAL-RUNTIME-REASSESSMENT-20261204.md). Нельзя больше писать, что «техническая возможность работы с нативным #120-клиентом не найдена»: **BETA75 реально работала на HONOR, есть EXO_OPEN/READ=MANY и существующий native source hook**. Не путать это с **разрешённым для релиза** host без LSPatch level2 — тот NO-GO. Использовать существующие результаты BETA75 #120, ChromaSync mode 0/1/2, runtime bridge, #170 guards и #120 `fB0` adapter для единой интегрированной сборки в рамках задачи №1. Сначала подтвердить допустимый запуск и совместную работу. Проверки selected Track+реальный Album/edition→Factory→DataSource→активный decoder относятся к последующим задачам и заблокированы до HOST-0 PASS. Не выдавать неподтверждённую APK.


> **Проверено повторно 04.12.2026.** Это действующий план, не рабочая APK. Для нового чата: [A1-205-NEXT-CHAT-START-120-20261204.md](A1-205-NEXT-CHAT-START-120-20261204.md).

**Дата решения:** 04.12.2026  
**Репозиторий:** `manufact-test/nomusic`  
**Единственная рабочая ветка:** `experiment/android-a1-metrica-init-state-observer-arm13-20261112`  
**HEAD перед фиксацией решения:** `43bb5f68ef44ef092101b433f3e82f59d02b00f8`  
**Режим:** переориентация приоритета, **НЕ** подтверждение работающей аудиоподмены и **НЕ** разрешение обходить защиту/подпись.

## 0. Решение владельца и исправление прежней ошибки

Владелец требует **ОДНУ рабочую CELIKOM APK**: полноценный штатный интерфейс Яндекс.Музыки, запуск, авторизация, обычное управление и реальная подмена разрешённым аудиофайлом трека **«Как в 2010-м»** прямо внутри **того же самого штатного декодера/плеера**, без собственного второго плеера, PCM, AudioTrack, мнимых счётчиков или смешивания звука. Цель не менялась.

**Переход разработки на #170 был решением ассистента, а не требованием владельца.** Ошибочный порядок: сначала писать и постоянно доводить механизм #170, не подтвердив, что модифицированный #170 действительно запускается в разрешённой конфигурации. Это не оправдывает отбрасывание недель исследований; результаты #170 нужно перенести **по смыслу и тестируемым контрактам** на совместимую основу #120, не по обфусцированным именам классов.

**Новый приоритет:** #120/reference-first → единая работающая версия; #170 **заморожена как источник архитектуры, алгоритмов, регрессий и фактов**, а не выбрана целевой APK. Не начинать анализ ChromaSync с нуля, не забывать #170 evidence, не уничтожать текущую ветку и архивы.

## 1. Что реально есть (не путать три разных доказательства)

| Компонент | Проверено | Не доказано |
|---|---|---|
| BETA74/BETA75, legacy Yandex 2025.10.4 **#120** | Собранная CELIKOM MAIN/UI на ARM13; BETA75 native MAIN держался 75 секунд и APK сохранена в закрытом draft; у владельца ранее был запуск BETA75 | BETA75 `SOURCE_FIRST=NOT_CONNECTED`, `DATASOURCE_ARMED=NONE`, **нет подтверждённой альтернативной музыки**. Исторический хост использовал **LSPatch signature-compat level 2**; запуск ≠ допустимая производственная конфигурация |
| ChromaSync Clone 3.0.1, embedded **сторонний переподписанный/переименованный** Yandex **#120.1rur** | Внешняя APK держала foreground MAIN 75 секунд; из DEX восстановлены 3 роли Chain, две Proxy-ступени Factory→DataSource, `RandomAccessFile`, bridge queue/Track/file. Отдельный **publisher-signed #120.1gpr** сопоставлен: 35/35 candidate classes present, 286/304 common bodies byte-identical, 18 changed bodies traced | Вложенный `origin.apk` **НЕ подтверждён как издательски подписанный original**; 75-секундный запуск конкурента **не доказывает слышимую подмену** и не разрешает переносить его binary/host в CELIKOM |
| Экспериментальный issuer Yandex 2026.10.3 **#170gpr** | Разобраны selected source/queue/Factory/period/SampleStream и написаны source-first guards и JVM/Android module regressions. Independently signed original-package client на ARM13 в no-bypass A/B сам завершается `EXIT_SELF`, издательски подписанный original запускается | Нет разрешённого работающего модифицированного native MAIN, реального selected replacement→decoder/PCM, собранной функциональной #170 APK. Это **не** доказательство, что ошибка запуска точно вызвана одним конкретным signature check |

**Причина разных классов:** ChromaSync использует 2025 #120-based отдельно подписанный host, а разработка #170 целилась в signed Yandex 2026 #170. Нельзя считать вложенный `origin.apk` конкурента официально подписанным Яндексом: сравниваемый доверенный publisher-signed source — отдельный #120.1gpr.  В #170 только 3 из 35 старых candidate classes, старые три HookSpec target signatures отсутствуют. При этом роли Factory/DataSource сохраняются: `#120 LCC2$a → LCC2` ↔ `#170 Le48 → Lm48`. **Контракты и алгоритмы переносятся, старые/новые class descriptors механически не смешиваются.**

Факты: [#120→#170 exact role crosswalk](A1-CHROMASYNC-TO-YANDEX170-EXACT-CHAIN-CROSSWALK-20261202.md), [ChromaSync DataSource архитектура](A1-CHROMASYNC-DATASOURCE-ARCHITECTURE-HANDOFF-20261201.md), [BETA75 receipt](A1-BETA75-NAV95-Y2025-OWNER-RELEASE-20261203.md), [#202–203](A1-202-203-READ-VERIFIER-RACE-AND-ISSUER-SDK-20261204.md).

## 2. Сохраняемые и переносимые результаты #170

Переносить **поведение и проверенные регрессии**, адаптировав к exact #120 interfaces; source не должен зависеть от имён #170:

1. **Правильный playing Track:** selected Track/queue generation/Album/edition и original-object identity, а не заголовок, первый видимый трек, URI или prefetch. Любая неоднозначность → не подменять.
2. **Единая source-first цепочка:** actual selected owner → current item → selected child/source → конкретный Factory → конкретный DataSource → selected period/SampleStream → decoder. Renderer и prefetch не приравнивать к current.
3. **Сертифицированный локальный файл:** exact signed owner grant и Track/Album/edition, SHA/length/MIME/codec/expiry, только полный и доступный asset; незавершённый download не открывать.
4. **Точный open/read:** DataSpec offsets, ranges, bounded reads, EOF/truncation, read/seek/close, transfer listeners, URI, реальный один file cursor; `NO_TRANSFER_EVENTS` оставлять только там, где их выдаёт оригинальный BaseDataSource. `Lg73`-subclass — только #170-специфичная ABI-идея, **не** класс для прямой вставки в #120.
5. **Атомарная source ownership:** deferred Factory выбирает ORIGINAL либо ALTERNATE **один раз до первого успешного open**, не переключает их внутри одного decoded stream; fallback на original допускается только до коммита альтернативного источника.
6. **Гонки:** Stop, Next, pause/resume, seek, смена queue, callback-reentrancy внутри verifier/DataSpec/listener, stale URI/bytes, closed file/early EOF; один decoder не получает потерянные/перемешанные байты. Использовать уже существующие синтетические тесты #170 как шаблон, не считать их тестами #120.

Сохраняются `NativeProxyDataSourceFactory`, `NativeDeferredDataSourceFactory`, binding/asset-store, regression tests и read-only identity observers как **исходная база адаптации**. Не считать их автоматически совместимыми с #120 или живым Yandex.

## 3. Пошаговый порядок работ — выполнять последовательно

**Обязательное предварительное условие:** текущая задача №1 — HOST-0, описанная в начале документа. Историческая нумерация этапов в таблице сохранена, но подготовка базы не подменяет задачу №1. До HOST-0 PASS таблица ниже является backlog, а не разрешением исполнять следующие этапы. Этап 2 выполняется первым с использованием уже подготовленной базы; этапы 3–7 заблокированы.

| Этап | Что делаем | Проверяемый результат |
|---|---|---|
| **1. Зафиксировать базу** | Заморозить #170 без удаления; **не сбрасывать текущую ветку** на BETA75 (потеряются результаты). Читать исторический BETA75 исходник `2317ddbe90917c05e18697d36817a758f55a6fd6` как baseline, не как нынешний HEAD. Зафиксировать *точный* issuer-signed #120 variant, сверить package/version/certificate, BETA75 signer и ChromaSync #120 contracts. Выделить независимый #120 adapter/test-scope в рабочей ветке, архивы не менять | Матрица provenance из трёх источников (publisher #120; BETA75 clone; third-party ChromaSync #120) с SHA/signers/ABI и отдельные тестовые исходники #120 |
| **2. ЗАДАЧА №1 — HOST-0: единая #120 APK (ТЕКУЩАЯ / BLOCKING)** | Использовать подтверждённую историческую базу BETA75 и уже реализованные компоненты. Собрать одну интегрированную APK, проверить допустимый способ установки и запуска без обхода издательской подписи и реальную совместную работу компонентов в одном Android 13 runtime. Не начинать host с нуля; не писать Яндексу от владельца. | Исторический TECHNICAL HOST PASS не закрывает задачу. HOST-0 PASS только при выполнении всех критериев в начале №204. Сейчас **OPEN / BLOCKING**; этапы 3–7 запрещены до закрытия. |
| **3. Воссоздать точный reference crosswalk #120** | Не исследовать конкурента заново: использовать уже найденные LibXposed Chain роли mode 2 player gate `LVN7.if`, mode 1 source/media item `LOxa.goto`, mode 0 child/Factory `LlLb.if` и их exact class-loader contracts. Сопоставить со **строго той #120 сборкой**, выбранной в этапе 1; семантическая совместимость RUR/GPR сама по себе не доказывает runtime | Доказан current selected item/child и exact точки создания Factory без догадок |
| **4. Адаптировать Track→file→Factory→DataSource** | Сделать **#120-совместимый** источник на интерфейсах `LCC2$a/LCC2/LUC2`, используя поведение и защищённые инварианты #170, но не #170 names `Le48/Lm48/a58/g73`. Подключать только к точному current Track/Album/edition и действительному файлу. Не копировать бинарник модуля ChromaSync | JVM/source/ABI tests на точной #120 форме, original fallback без смешивания, корректный selected source |
| **5. Доказать single-decoder playback** | В существующем #120 native host подтвердить именно одну цепочку selected Track → child → Factory→DataSource `open/read>0` → selected SampleStream/decoder; проверить codec/container, duration, current track metadata, seek, pause/resume, Next, repeat, фон | Positive ALTERNATE read **на том же** decoder stream, нет separate player и чужого prefetch; реальное звуковое доказательство |
| **6. Прогнать регрессии и 19 release gates** | Переназначить исторические #170-ориентированные 19 пунктов на **#120** в отдельной evidence-матрице (см. §4). Выполнить ARM13 MAIN/auth/UI/selected source/decoder + fault cases; зелёная JVM не заменяет native audio | Ни одного OPEN/PARTIAL по обязательным критериям, можно переходить к owner APK |
| **7. Выдать единственную owner APK** | Только после GO: одна приватная подписанная APK для Honor 50, не module-only; exact SHA256/Signer/package, способ установки без потери данных, user-visible diagnostic; проверка «Как в 2010-м» пользователем | Установка/обновление, стабильный native MAIN, слышимая правильная альтернативная песня, корректная пауза/Next/seek/фон |

**Порядок №204:** единственная активная задача — HOST-0, единая APK с допустимым запуском и доказанной совместной работой. Исторический запуск #120/BETA75 сохраняется как факт, но старый signature-compat не закрывает задачу №1. Никаких последующих работ до HOST-0 PASS. Сборку не объявлять готовой без sound/controls и без разрешённого релизного способа. При необходимости отдельный согласованный продукт без оригинального UI — **новый scope**, не выдавать его самовольно за A1.

## 3a. Обязательная защита от ложных выводов

- **75 секунд MAIN ≠ слышимая подмена:** BETA75 и ChromaSync отдельно запускались, но наши CI не подтвердили альтернативное аудио в выбранном декодере, полноценную авторизацию и все экраны UI.
- **Три разных бинарных исходника:** `ChromaSync assets/lspatch/origin.apk` — third-party re-signed/renamed #120; verified issuer-signed #120.1gpr — отдельный baseline; BETA75 — отдельный, подписанный владельцем CELIKOM clone. Нельзя считать их одним publisher APK.
- **Синтетический source-first ≠ production:** Java/JVM #170 тесты не подключены к настоящему #120 decoder. Классы #170 `Lg73/Le48/Lm48` не вставлять в #120.
- **Backend-файл готов ≠ Album/source подтверждены:** в BETA75 `SIGNED_AUDIO_READY=ONE`, `OWNER_AUDIO_RANGE_VALID=ONE`, но `S02/S08=MISSING`, `ALBUM=WRAPPER_TOKEN_ONLY`, `GRANT_ADMITTED=NONE`, `DATASOURCE_ARMED=NONE`, `AUDIO_OPEN/READ=NONE`, `SOURCE_FIRST=NOT_CONNECTED`. [Реальная диагностика](A1-BETA75-OWNER-DEVICE-DIAGNOSTIC-20261203.md).
- **Исторический LSPatch level2 ≠ разрешённый релизный host.** Без подтверждённого допустимого native UI/decoder интеграционного способа APK всё ещё NO-GO.

## 4. Соответствие исходным 19 release gates

Источник: [19-task gate 03.12](A1-CHROMASYNC-19-TASK-PRE-APK-RELEASE-GATE-20261203.md), исторический #170 gate архивно сохраняется. Эти 19 номеров **не закрываются** автоматически при смене целевой версии. Вести новую матрицу pass evidence для #120:

- №1–3: три роли ChromaSync и точные runtime точки #120.
- №4–8: текущий Track/Album/edition, selected child/period/stream, linked Factory/DataSource/decoder, локальный файл.
- №9–11: production Factory/DataSource и корректные bytes/DataSpec/seek/listeners.
- №12–14: реальное включение на выбранном потоке, целый fallback, Pause/Next/seek/repeat.
- №15–19: убрать read-only блокировку **только после точных доказательств**, допустить файл, подтвердить `DATASOURCE_ARMED`, `AUDIO_OPEN/READ>0`, `SOURCE_FIRST=CONNECTED` и услышанную целевую песню.

Отдельно **HOST-0 разделять на два доказательства:** техническая BETA75 #120 работает на HONOR и внутри неё читаются оригинальные Exo bytes (**TECHNICAL HOST PASS**); релизная допустимая форма без старого LSPatch signature level2 **RELEASE HOST OPEN / NO-GO**. Один APK, воспроизводящий альтернативный источник в выбранном декодере, пока не предъявлен.

## 5. Что запрещено повторять и что не трогать

- Не продолжать #170 как основную APK, не запускать бесконечные исправления тамошних synthetic bugs ради отчёта, не начинать поиск механизмов ChromaSync заново, не переносить obfuscated descriptors #170↔#120 напрямую.
- Не использовать второй player, собственный decoder, PCM/AudioTrack, WebView-обманку, ручной fake playback, подмену UI вместо реального звука.
- Не обходить/подменять publisher signature, source stamp, auth, DRM, Play Protect и не копировать vendor/ChromaSync binary как готовое решение; исторический bypass level2 оставить только в read-only evidence.
- Не трогать `main`, backend, Windows, OTA, stable, official publisher binaries, BETA48/NAV68, BETA74/75 draft/owner archive; не публиковать приватные APK, не удалять user data и не делать uninstall на Honor 50.
- Не отправлять внешние письма, в частности Яндексу, от имени владельца без его отдельного согласия.

## 6. Коммуникация и критерий завершения

Владелец **не хочет промежуточных отчётов через несколько минут**. Проводить необходимые tool/workflow шаги без остановок и повторяющихся «зелёных JVM, но APK нет» как результата. Отвечать по делу при реальной необходимости (внешний блокер/изменение scope) либо с реальным deliverable. Не обещать фоновой работы, которой нет.

**Реальный результат:** единственная проверенная CELIKOM A1 native APK с working UI/playback + правильная source-first подмена «Как в 2010-м» в штатном декодере. До этого — NO-GO, не маскировать его под done.
