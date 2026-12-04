# CELIKOM Android A1 №228 — BETA76: проверка владельцем на HONOR 50, фактическое воспроизведение и точное продолжение

> **АКТУАЛЬНОЕ РЕШЕНИЕ ВЛАДЕЛЬЦА ПОСЛЕ HONOR/BETA76, 04.12 — [ПЕРЕДАЧА №229](A1-229-NEXT-CHAT-BETA76-SOURCE-FIRST-NO-SIGNING-20261204.md).** Одна #120/BETA76 APK реально установлена и работает на HONOR 50: штатный UI, авторизация, обычная музыка, живые mode0/1/2 и Exo open/read. Технический **HOST-0 запуск/совместные callbacks ПРИНЯТ как рабочая база**. **Не возвращаться к поиску подписей, иному host, #170 APK, переписыванию LSPatch и барьеру RELEASE-HOST для текущего приватного этапа.** Текущая задача — последовательная починка source-first → Album/Track/Child/Factory/DataSource → реальный ALT open/read → оригинальный декодер согласно №204. Подмена пока **НЕ работает**, `SOURCE_FIRST_BATCH_READ_ONLY=true`; не снимать guard без необходимых проверок. Публичный выпуск/правовая совместимость и собственный LSPatch — отдельные отложенные задачи **после рабочей музыки**, с решением владельца и средствами от пожертвований. Исторические указания ниже «HOST-0 OPEN/BLOCKED, не переходить к audio» относятся к периоду **до** приёмки BETA76 и больше не ограничивают эту музыку.


**Дата:** 04.12.2026. **Продолжение, не новый план.** Главный утверждённый план — [№204](A1-204-ONE-APK-120-BASE-170-REUSE-ROADMAP-20261204.md), сборка и CI — [№227](A1-227-BETA76-HOST0-ONE-APK-ANDROID13-OWNER-CHECK-20261204.md).

**Репозиторий:** `manufact-test/nomusic`.
**Единственная рабочая ветка:** `experiment/android-a1-metrica-init-state-observer-arm13-20261112`.
**Точная ревизия исходника проверенной APK:** `73c3ed3ae793aa42521b598f93891b31ba5fe99a` (это source BETA76, не обязательно актуальный HEAD ветки).
**Сборка:** `CELIKOM-A1-BETA76-HOST0-Y2025-HONOR50-20261204.apk`, SHA256 `64eb5191f6097029bc7664c0f5eeef2789ee2bd7622a85c3e10dac0910199bc8`.
**Доставка:** [приватный draft release](https://github.com/manufact-test/nomusic/releases/tag/untagged-77e7b50557f5d20933d9); [CI #47416624801](https://github.com/manufact-test/nomusic/actions/runs/47416624801) SUCCESS.
**Источник фактов о телефоне:** владелец лично установил BETA76 и прислал TXT `CELIKOM-A1-Diagnostics-1796417457222.txt` 04.12.2026; исходный диагностический TXT находится во вложении беседы владельца и **не коммитится**, чтобы исключить случайное раскрытие пользовательских данных.

## Что теперь ПОДТВЕРЖДЕНО, не перепутать с предыдущей CI-проверкой

Владелец на **реальном HONOR 50 / Android 13** подтвердил: BETA76 ставится, открывается, штатный интерфейс Яндекс.Музыки работает, учётная запись работает, **обычная музыка играет**. Базовый host/UI/playback больше **не является теоретическим**; не возвращаться к исследованию, можно ли вообще запустить #120, и не переключать базу на #170.

Диагностика конкретно показывает:
- `DIAGNOSTIC_BUILD=NAV_V76_Y2025_HOST0_NATIVE_INTEGRATION`, `DIAGNOSTIC_BETA_BUILD=A1_BETA76_HOST0_Y2025_NATIVE_INTEGRATION_TEST_20261204`; в накопленном логе встречается и прежний маркер V75 — при интерпретации смотреть АКТИВНЫЙ маркер V76.
- `AUDIO_CHROMA120_MODE2_ORIGINAL_PLAYER=ORIGINAL_EXO_PLAYER`: mode2 действительно достиг оригинального ExoPlayer.
- `AUDIO_CHROMA120_MODE1_ORIGINAL_ROUTE=ORIGINAL_NON_OF6_RETURN`: mode1 вызывается, но нужный original Of6 на этом возврате не подтверждён.
- `AUDIO_CHROMA120_MODE0_ORIGINAL_PREPARE`, `MODE0_ORIGINAL_CHILD`, `MODE0_PACKAGED_F_B0_ABI`, `MODE0_SELECTED_FIRST_OPEN`: mode0-участки реально вызываются с конкретными результатами, а не только `REGISTERED`.
- `AUDIO_STAGE_B_SUMMARY: EXO_OPEN_OK=MANY; EXO_READ_POSITIVE=MANY`: штатный аудиоисточник действительно открывается и читается; `CODEC_AUDIO_START`/`PLATFORM_AUDIOTRACK_PLAY` присутствуют, но это не доказательство альтернативной музыки.
- `OWNER_RESOLVE_APPROVED=ONE`, `SIGNED_AUDIO_READY=ONE`: локальная подготовка разрешённого альтернативного файла проходит, **однако** это ещё не означает, что он подан декодеру.

**Точная граница:** единая APK и реальный вызов ChromaSync-derived / Media3 / Exo компонентов в рабочем #120-процессе доказаны на HONOR, но **полный положительный исход интеграционной цепочки ещё НЕ доказан**; аудиоподмены нет. Не называть BETA76 «готовой CELIKOM с подменой». Техническую задачу HOST-0 считать *owner startup/playback acceptance пройденным; end-to-end связность компонентов пока OPEN*, не отменяя рабочую основу.

## Что НЕ работает и какие реальные сигналы для починки

1. **Packaged #120 ABI / загрузка нашего источника:** при разных вызовах `AUDIO_CHROMA120_MODE0_PACKAGED_F_B0_ABI` получены `MODE0_OWN_CLASS_PUBLISHER_CLASS_MISSING` и `MODE0_OWN_CLASS_PUBLISHER_LINKAGE_ERROR`. Это отдельные ошибки на границе original host loader / own module loader / `CC2`, `UC2`, `fB0`, `CC2$a` и собственных классов. `LinkageError` — категория исключения; **его точная внутренняя причина пока не установлена**. Нельзя объявлять диагноз «не тот класс» или «неверный DEX» без проверки.
   **Точка кода:** `android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/Native120Mode0Ir8ChildBridge.java`, метод `inspectPackagedSourceAbi`; нужны точные безопасные type/cause и соответствие реальной #120 ABI, включая собственную DEX-перепись ключевых методов.
2. **Track / реальный Album / Child:** `AUDIO_CHROMA120_MODE0_SETTER_CHILD_JOIN=REAL_TRACK_ALBUM_CONSTRUCTOR_MISSING`; есть также `SETTER_ALBUM_WRAPPER_TOKEN_ONLY` и `TCA_CREATOR_WRAPPER_ALBUM_LINK=NONE`. Нельзя подставлять wrapper-token как issuer AlbumId, нельзя привязывать prefetch/соседний Track. Использовать сохранённые результаты #120 Stage B, original Track/Album Flow и selected Child из №225–226.
3. **Original selected Factory/Period → actual first open:** `MODE0_FACTORY_PERIOD_ID_NO_ORIGINAL_FACTORY_LINK`, `MODE0_FIRST_OPEN_NO_EXACT_PREPREPARE_DATASOURCE`; `FIRST_OPEN_CANDIDATE_ACCEPTED=ONE` / `FIRST_OPEN_SETTER_MATCH=ONE` — частичный прогресс, но `FIRST_OPEN_DEFERRED_ARM_REJECTED=ONE`, `FIRST_OPEN_DEFERRED_ARM_ACCEPTED=NONE`. Доказать, что конкретный first-open DataSource связан именно с текущим selected Factory и настоящим PeriodID в пределах эпохи, не с глобальным / соседним.
4. **Аудиоподмена отсутствует:** `DATASOURCE_ARMED=NONE`, `AUDIO_OPEN=NONE`, `AUDIO_READ=NONE`, `DECISION_ALTERNATE=NONE`; `SOURCE_FIRST=NOT_CONNECTED`, `AUDIO_STAGE_B_STATUS=NOT_CONNECTED`. Текущий `SOURCE_FIRST_BATCH_READ_ONLY=true`; не отключать safety guard на основании того, что обычная музыка играет.
5. Вторичные исключения `METRICA_EXCEPTION` наблюдались, но это ещё не установленные причины отсутствия альтернативной музыки. Не подменять доказанные блокеры гипотезами.

## Как продолжать работу — утверждённый курс №204

**Цель владельца:** одна рабочая APK #120 с оригинальным интерфейсом/оригинальным декодером и реальным воспроизведением разрешённой версии «Как в 2010-м». Использовать сохранённые результаты изучения ChromaSync mode0/1/2 и #170 source-first **по смыслу и тестируемым контрактам**, не копировать слепо обфусцированные классы #170 и не начинать анализ конкурента заново. Никаких отдельных плееров, PCM-mix, новых архитектур или переписывания патча сейчас.

Непосредственная работа в **существующем HOST-0 / #120 runtime**:
1. Зафиксировать точный воспроизводимый источник `ClassNotFoundException` / `LinkageError` в `inspectPackagedSourceAbi` на проверенной модульной упаковке: original loader, own loader, `CelikomLocalFB0DataSource120`, `CelikomOriginalFB0Factory120`, `CelikomMode0SourceFirstChild120`. Исправлять реальную несовместимость, а не ослаблять проверки.
2. Довести соответствие original Track+настоящий Album+source epoch к selected original Child/Factory (№225–226); не принимать один wrapper token или filename за подтверждение.
3. Довести exact preprepare source → current original PeriodID → first `DataSource.open`, не смешивая prefetch/Next/stale и штатный источник с альтернативным.
4. Запустить существующие точные #120 JVM/Android регрессии, затем снова проверить в одной интегрированной APK. Только после доказанного соответствия источника, подписанного разрешения и готовности файла — отдельная следующая стадия безопасного включения и проверки **реального** alternate `open/read>0` в **том же** штатном декодере. Не заявлять успех без записи пользователя.
5. Сохранять `main`, backend, Windows, OTA, stable и BETA75 архивы без изменений, если отдельной задачи на них нет. Не публиковать частную лабораторную сборку как production.

**Важное исправление расшифровки голоса:** когда владелец сказал «кроме нашей админы», он имел в виду **«кроме нашей подмены песен»**. Никакой проблемы «админки» и новой задачи по админ-панели нет.

## Отложенная, НЕ текущая задача

Владелец сознательно выбрал **не тратить время сейчас на собственный форк LSPatch**. Сначала добиться реальной рабочей музыки, запустить проект и получить добровольные пожертвования. **После появления денег вернуться к владельцу с отдельным предложением** обсудить собственную поддерживаемую версию открытого LSPatch, сроки/стоимость/лицензию/риски. **Не начинать форк автоматически**, не обещать абсолютную защиту. Записано ранее в `NEXT-CHAT.md` коммитом `2982521f`.

## Передача следующему чату

Прочитать **№204 → №228 (этот документ) → №227 → №225/226**, смотреть фактические вызовы из owner TXT, не только REGISTERED. Сначала проверить актуальный HEAD ветки. **Не спрашивать пользователя повторно**, открывается ли BETA76 и играет ли штатная музыка: оба факта уже подтверждены. Не рапортовать о каждой мелочи; делать изменения и проверять, приходить с результатом. Главный незакрытый результат — реальная альтернативная песня в штатном плеере.
