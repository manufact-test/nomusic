> **ВНИМАНИЕ — ОБЯЗАТЕЛЬНЫЙ ПРИОРИТЕТ ВЛАДЕЛЬЦА (04.12.2026): ЗАДАЧА №1 / HOST-0 — OPEN, BLOCKING.** [Критерии в начале главного плана №204](A1-204-ONE-APK-120-BASE-170-REUSE-ROADMAP-20261204.md). Сначала одна интегрированная #120/BETA75 APK, допустимая подпись и установка без обхода защит, фактический запуск Android 13 и подтверждение совместной работы всех необходимых компонентов. До подтверждения HOST-0 PASS **никаких переходов к AlbumId/editionId, развитию аудиоцепочки, подмене или любым другим задачам**, независимо от старых инструкций ниже. Исторический LSPatch2 запуск и зелёные тесты не закрывают HOST-0. Все наработки сохраняются. Работать только над закрытием задачи №1; при реальном блокере сообщить владельцу, не подменять задачу другой. Это уточнение владельца к №204, не новый план.

# CELIKOM Android A1 — №210: фактическая проверка хоста #120 в рамках УЖЕ утверждённого плана №204

**04.12.2026. Только установленные факты.** Целевая ветка `experiment/android-a1-metrica-init-state-observer-arm13-20261112`. Это инженерная переоценка HOST-0, **не новая APK, не запуск альтернативной песни и не разрешение обходить защиту**.

## 1. Два разных утверждения, которые ошибочно смешивали

**Технический in-process host #120 существует и уже запускался.** На Honor владельца полный CELIKOM BETA75 / Yandex 2025.10.4 #120 работал, показывал наш диагностический UI; лог `A1-BETA75-OWNER-DEVICE-DIAGNOSTIC-20261203.md` подтверждает `EXO_OPEN_OK=MANY`, `EXO_READ_POSITIVE=MANY` именно у штатного Yandex/Exo. Native ARM13 проверил 25/25/75с и co-install, CI `#47161374786`. Это гораздо сильнее предположений о невозможности запуска. Реальный владелец подтверждал прослушивание штатных песен; лог не доказывает конкретную подмену.

**Но этот host исторически собран из publisher-signed source с LSPatch sigBypassLevel=2.** Поэтому HOST-0 как условие *разрешённого релизного способа без publisher-signature compatibility bypass* остаётся NO-GO. Путать технический запуск с релизной допустимостью нельзя; но и говорить «непонятно, можно ли подключить наш код к работающему #120» после BETA75 неправильно. Запрос владельца: **не повторять бесконечные host/startup и синтетические source тесты**, пока не получен результат в том же работающем runtime.

Контроль без bypass уже был: publisher-signed #120 original 75с PASS, same-package independent own signer без преобразования DEX/resources/Manifest и без LSPatch MAIN `JAVA_CRASH/ILLEGAL_STATE` с marker `SIGNATURE`; собственный SourceStamp не исправил (ARM13 CI `#43171090649` и `#43173312016`). Не повторять эти A/B без независимой новой гипотезы. Публичный Android MediaBrowser IPC `CONNECTION_REJECTED` в чистой ARM13 среде, не даёт внутренний DataSource; Activity embedding не поддержан в оригинальном манифесте (#43177629249/#43178136217).

## 2. Живой клиент уже перехватывает native DataSource

В текущем исходнике **самой BETA75**:
`android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/ExitCallsiteWitness.java`

- `onPackageLoaded` скоупится только на `pro.celikom.yandex.nativeclonelab`; работающие хуки уже регистрируются в host, не в отдельном плеере.
- Строгое `RetryingBalancingDataSource$b.for()` возвращает настоящий publisher source; `STAGE_B_AUDIO.onExoNestedSourceInstanceCreated` связывает factory+source **как наблюдение**, не подмену.
- Строгие `RetryingBalancingDataSource.if(UC2)`, `read(byte[],int,int)`, `close()` уже перехвачены через LibXposed в **реальном #120**. Обычная ветка выполняет `chain.proceed()` и штатный декодер действительно получает оригинальные байты (owner `EXO_READ_POSITIVE=MANY`). Реальный `UC2` `position`/`length` разбирается здесь же.
- Есть путь `NativeExoAlternateByteRoute.openIfApproved/readIfApproved/closeIfApproved`, использующий **этот же экземпляр** штатного source и запрещающий смешивание байтов. Но его присутствие в коде не означает, что он был допущен и выполнен.
- `SOURCE_FIRST_BATCH_READ_ONLY=true`; при startup `NATIVE_EARLY_ADMISSION.enableSourceBatchReadOnly()`. Доказанные owner's `GRANT_ADMITTED=NONE`, `DECISION_ALTERNATE=NONE`, `DATASOURCE_ARMED=NONE`, `AUDIO_OPEN/READ=NONE`, `SOURCE_FIRST=NOT_CONNECTED`. Значит реальные альтернативные байты **не запускались**. Нельзя снять guard до корректного source/album ownership и назвать эксперимент success.
- `S02_DESCRIPTOR=MISSING`, `S08_RENDERER=MISSING`, `ALBUM=WRAPPER_TOKEN_ONLY`, несовпадающие/пустые MediaItem identity в BETA75 запрещают точное сопоставление активного Track/Album/edition → DataSource→ decoder.

**Техническое уточнение к этапам №204, а не новый приоритет:** новое `authorized-integration/src/CelikomLocalFB0DataSource120.java` и `CelikomOriginalFB0Factory120.java` — отдельный **staged** альтернативный путь. 60 JVM checks не доказывают, что он вообще понадобится внутри уже хукнутого `RetryingBalancingDataSource`. Не создавать третью архитектуру: сопоставить этот уже работающий Exo-хук с mode 0/1/2 конкурента; адаптировать Factory/DataSource слой и `fB0` только в рамках **одной** #120 цепочки. Существующий observer не является заменой полного механизма конкурента.

## 3. Единственная главная задача сейчас

**Собрать и интегрировать подтверждённую цепочку конкурента в ЭТУ ЖЕ #120/BETA75 host линию, переиспользуя #170-наработки, без нового независимого плеера:** real selected Track+Album+edition+queue → real selected child / factory / exact native `RetryingBalancingDataSource` → `UC2` first open / positive read → активный renderer в рамках **одного** playback. Требовать реальное `==` object/selection lineage, не wrapper token, не guessed track IDs, не prefetch. Пока этой связи нет, переход к alternate будет ещё одной фиктивной сборкой.

Следующий код должен объединять **существующий runtime bridge**, найденные mode 0/1/2 и staged #120-слой, если каждый из них требуется для реальной source-first цепочки, вместо произвольного отказа от ранее утверждённого механизма. Сначала устранить фактическое `S02/S08` и Album gap на настоящем selected source; потом предъявить *внутри хоста* безопасную атомарную source-first admission с существующими approved audio files и fail-closed. Можно переиспользовать проверенный #120 staged code только там, где он структурно нужен. Это цель реальной сборки/подмены, НЕ permission обойти подписи, Passport/DRM или Play Protect.

**Стоп-лист, пока не выполнено:** новые #170 эксперименты ради самих экспериментов, отдельная полировка JVM fB0 без его интеграции, новая чистая APK со своим плеером, повторное сканирование всей DEX и все startup-only CI как замена runtime proof; не выдавать owner APK без слышимой подмены. HOST native startup отдельно PASS; current selected-track bridge, committed alternate bytes и безопасность/допустимость релизного host остаются NO-GO.

Оригинальный Яндекс у владельца, `main`, backend, Windows/OTA/stable, BETA75 archive, release draft, пользовательские данные не менять. Никаких контактов с Яндексом от имени владельца. Сверка: №204 и №209 — приоритет переопределён **только для статуса технического запуска и порядка работы**, а не для фактов об отсутствии альтернативной музыки.

## 4. ПОВТОРНАЯ СВЕРКА С НАСТОЯЩИМ ФАЙЛОМ ВЛАДЕЛЬЦА (из Library, не по пересказу)

Найден и повторно прочитан оригинальный `CELIKOM-A1-Diagnostics-1796322504145.txt` (2135 строк, 169934 байта). Он конкретизирует узкое место:

- `FIRST_OPEN_CANDIDATE_ACCEPTED=ONE`, `FIRST_OPEN_SETTER_MATCH=ONE`, `FIRST_OPEN_PLAYER_SOURCE_BINDING_MATCH=ONE`, `AUDIO_EXO_FACTORY_NESTED_LINK=EXACT_BOUND` — штатные **DataSource birth / первый open / selected player-source setter уже совпадали по реальным объектам** хотя бы однажды. Это не просто «generic hook внедрён».
- `FIRST_OPEN_DEFERRED_ARM_CALLED=ONE`, `FIRST_OPEN_DEFERRED_ARM_REJECTED=ONE` — в BETA75 попытка полного admission отсекается read-only и отсутствующей точной аттестацией, **не** неработающей фабрикой.
- `SESSION_1_SOURCE_CHILD_DESCRIPTOR_CTOR_AT_CHILD=CONSTRUCTED`; `SESSION_1_SOURCE_CHILD_DESCRIPTOR_CTOR_WRAPPER=DIFFERENT_REF`; `SESSION_1_SOURCE_FACTORY_DESCRIPTOR_BUILDER=NOT_YET_SEEN`, `SESSION_1_SOURCE_DESCRIPTOR_BUILDER_AFTER_CHILD=MISSING`; `S02_DESCRIPTOR=MISSING`. Значит проблема конкретно в подтверждении **constructor QAa -> selected creator Track+real Album**; factory/child уже видят **тот же descriptor object** (`FIRST_OPEN_DESCRIPTOR_CHILD=SAME_REF`, `FIRST_OPEN_DESCRIPTOR_FACTORY=SAME_REF`). Нельзя считать `QAa` конструкторским `tCa` автоматически тем же selected wrapper.
- `SOURCE_CHILD_SETTER_ALBUM_BRIDGE=SETTER_ALBUM_WRAPPER_TOKEN_ONLY`; `SOURCE_CHILD_LINK_ALBUM=UNAVAILABLE`; `FIRST_OPEN_ALBUM=UNAVAILABLE`; `S08_GUARDED_RENDERER_CALLBACKS=NONE`, `S08_RENDERER=MISSING`. Прямо объясняет, почему выпустить любую включённую «подмену на выбранную песню» сейчас нельзя без риска неверной композиции/смешивания.
- `SOURCE_EXO_OPEN_CALLBACKS=MANY`, `SOURCE_EXO_POSITIVE_READ_CALLBACKS=MANY`: реальный штатный decode flow существует и успешно читается.

**Инженерное уточнение в рамках №204:** первая техническая точка уже решена — *наша собственная APK запускает #120 Yandex и наши хуки внутри него* (но исторический LSPatch bypass недопустим как необдуманная product-база). Следующая **одна** работа — получить настоящий Album/edition/selected Track provenance на `QAa/iLb` в существующей BETA75 цепочке и подтвердить renderer; живую связь именно прежнего оригинального DataSource наблюдали, **но это не доказывает полноценный Factory/DataSource replacement по схеме ChromaSync**. Не отвергать #120 `fB0`/Factory адаптер по одному этому наблюдению; встроить или исключить его только по проверенной роли в единой цепочке. Снять read-only флаг в текущем виде нельзя. Никаких последующих release/PCM/test задачи до этого подтверждения.
