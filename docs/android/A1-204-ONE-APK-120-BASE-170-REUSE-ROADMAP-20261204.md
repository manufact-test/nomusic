# CELIKOM Android A1 — ПЛАН №204: единая APK на совместимой #120 с переносом результатов #170

> **УТОЧНЕНИЕ К ИСХОДНОМУ ПЛАНУ №204 (04.12), НЕ СМЕНА КУРСА:** [Точный анализ HOST #120 и уже живых хуков](A1-210-HOST120-REAL-RUNTIME-REASSESSMENT-20261204.md). Нельзя больше писать, что «техническая возможность работы с нативным #120-клиентом не найдена»: **BETA75 реально работала на HONOR, есть EXO_OPEN/READ=MANY и существующий native source hook**. Не путать это с **разрешённым для релиза** host без LSPatch level2 — тот NO-GO. Работать внутри уже запускающегося BETA75 #120 host: восстановленные ChromaSync Chain mode 0/1/2, existing runtime bridge, #170 guards и подготовленный #120 `fB0` adapter адаптировать в **одну** цепочку. Проверить selected Track+реальный Album/edition→Factory→DataSource→активный decoder; не делать автономную ветку вместо интеграции. Не выдавать неподтверждённую APK.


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

| Этап | Что делаем | Проверяемый результат |
|---|---|---|
| **1. Зафиксировать базу** | Заморозить #170 без удаления; **не сбрасывать текущую ветку** на BETA75 (потеряются результаты). Читать исторический BETA75 исходник `2317ddbe90917c05e18697d36817a758f55a6fd6` как baseline, не как нынешний HEAD. Зафиксировать *точный* issuer-signed #120 variant, сверить package/version/certificate, BETA75 signer и ChromaSync #120 contracts. Выделить независимый #120 adapter/test-scope в рабочей ветке, архивы не менять | Матрица provenance из трёх источников (publisher #120; BETA75 clone; third-party ChromaSync #120) с SHA/signers/ABI и отдельные тестовые исходники #120 |
| **2. Использовать уже запускающийся #120 host и одновременно учитывать релизный барьер** | Техническая база существует: BETA75 запущена на HONOR, original Exo `open/read` и собственные in-process хуки наблюдались. Поэтому **не начинать host с нуля и не блокировать работу над переносом ChromaSync в этот один runtime**. Отдельно, перед любым распространением/релизом, требуется допустимый путь интеграции без чужого сертификата, signature spoof/LSPatch level2 и обхода auth/DRM/Play Protect. Не писать Яндексу от владельца. | **TECHNICAL #120 HOST PASS (исторический BETA75)**. **RELEASE-HOST NO-GO** до допустимого основания/технического пути. Ни то ни другое не является доказательством звучащей замены |
| **3. Воссоздать точный reference crosswalk #120** | Не исследовать конкурента заново: использовать уже найденные LibXposed Chain роли mode 2 player gate `LVN7.if`, mode 1 source/media item `LOxa.goto`, mode 0 child/Factory `LlLb.if` и их exact class-loader contracts. Сопоставить со **строго той #120 сборкой**, выбранной в этапе 1; семантическая совместимость RUR/GPR сама по себе не доказывает runtime | Доказан current selected item/child и exact точки создания Factory без догадок |
| **4. Адаптировать Track→file→Factory→DataSource** | Сделать **#120-совместимый** источник на интерфейсах `LCC2$a/LCC2/LUC2`, используя поведение и защищённые инварианты #170, но не #170 names `Le48/Lm48/a58/g73`. Подключать только к точному current Track/Album/edition и действительному файлу. Не копировать бинарник модуля ChromaSync | JVM/source/ABI tests на точной #120 форме, original fallback без смешивания, корректный selected source |
| **5. Доказать single-decoder playback** | В существующем #120 native host подтвердить именно одну цепочку selected Track → child → Factory→DataSource `open/read>0` → selected SampleStream/decoder; проверить codec/container, duration, current track metadata, seek, pause/resume, Next, repeat, фон | Positive ALTERNATE read **на том же** decoder stream, нет separate player и чужого prefetch; реальное звуковое доказательство |
| **6. Прогнать регрессии и 19 release gates** | Переназначить исторические #170-ориентированные 19 пунктов на **#120** в отдельной evidence-матрице (см. §4). Выполнить ARM13 MAIN/auth/UI/selected source/decoder + fault cases; зелёная JVM не заменяет native audio | Ни одного OPEN/PARTIAL по обязательным критериям, можно переходить к owner APK |
| **7. Выдать единственную owner APK** | Только после GO: одна приватная подписанная APK для Honor 50, не module-only; exact SHA256/Signer/package, способ установки без потери данных, user-visible diagnostic; проверка «Как в 2010-м» пользователем | Установка/обновление, стабильный native MAIN, слышимая правильная альтернативная песня, корректная пауза/Next/seek/фон |

**Порядок №204 сохраняется:** работать по уже запускающемуся #120, интегрируя в один путь конкурента mode 0/1/2 и #170 результаты; адаптер/тесты — часть этой работы, не самостоятельная замена продукта. **Недопустимость старой signature-compat реализации — отдельный обязательный барьер для релиза**, не доказательство отсутствия работающей #120 базы. Сборку не объявлять готовой без sound/controls и без разрешённого релизного способа. При необходимости отдельный согласованный продукт без оригинального UI — **новый scope**, не выдавать его самовольно за A1.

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
