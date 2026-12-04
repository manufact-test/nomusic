# CELIKOM Android A1 — №210: HOST #120 уже выполняет наши хуки; узкое место — НЕ голый запуск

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

**Ключевая корректировка приоритета:** новое `authorized-integration/src/CelikomLocalFB0DataSource120.java` и `CelikomOriginalFB0Factory120.java` — отдельный **staged** альтернативный путь. 60 JVM checks не доказывают, что он вообще понадобится внутри уже хукнутого `RetryingBalancingDataSource`. НЕ создавать третью архитектуру. Перед переносом staged adapter нужно доказать, что существующий Exo хуковый путь недостаточен и какая точная callback/identity связь отсутствует.

## 3. Единственная главная задача сейчас

**Не писать ещё один source adapter; собрать первый настоящий end-to-end witness НА ЭТОЙ же #120/BETA75 host линии:** real selected Track+Album+edition+queue → real selected child / factory / exact native `RetryingBalancingDataSource` → `UC2` first open / positive read → активный renderer в рамках **одного** playback. Требовать реальное `==` object/selection lineage, не wrapper token, не guessed track IDs, не prefetch. Пока этой связи нет, переход к alternate будет ещё одной фиктивной сборкой.

Следующий код должен жить только в **существующем runtime bridge**, если это действительно единственная native точка для текущего проигрывания. Сначала устранить фактическое `S02/S08` и Album gap на настоящем selected source; потом предъявить *внутри хоста* безопасную атомарную source-first admission с существующими approved audio files и fail-closed. Можно переиспользовать проверенный #120 staged code только там, где он структурно нужен. Это цель реальной сборки/подмены, НЕ permission обойти подписи, Passport/DRM или Play Protect.

**Стоп-лист, пока не выполнено:** новые #170 эксперименты, полировка JVM fB0, новая чистая APK со своим плеером, повторное сканирование всей DEX и все startup-only CI как замена runtime proof; не выдавать owner APK без слышимой подмены. HOST native startup отдельно PASS; current selected-track bridge, committed alternate bytes и безопасность/допустимость релизного host остаются NO-GO.

Оригинальный Яндекс у владельца, `main`, backend, Windows/OTA/stable, BETA75 archive, release draft, пользовательские данные не менять. Никаких контактов с Яндексом от имени владельца. Сверка: №204 и №209 — приоритет переопределён **только для статуса технического запуска и порядка работы**, а не для фактов об отсутствии альтернативной музыки.
