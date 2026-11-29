# CELIKOM Android A1 — NEXT CHAT

Репозиторий: `manufact-test/nomusic`
Ветка: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`
Дата: 2026-11-29.

## Текущее состояние

**BETA46 NAV66 — приватный диагностический APK собран, CI SUCCESS; звук на Honor 50 не подтверждён.** BETA45 NAV65 — по устройству NOT_CONNECTED, проблема не исправлена.

- BETA46 source commit: `ec428fa4655c673689689b33e428382bb28ac954`; маркер `A1_TRACKID_BETA46_NAV66_SELECTED_ITEM_BLANK_REASON_20261129`.
- [Прямой BETA46 APK](https://github.com/manufact-test/nomusic/releases/download/untagged-eab3678a4e875d431849/CELIKOM-A1-RAMIL-AU-BETA46-HONOR50-20261129.apk) (71 618 540 байт), SHA-256 `df8b435d0cb0e53d3e3035800f9830e2ea9ed54bc5af10bb924836bd3fe56659`. [Черновик GitHub release](https://github.com/manufact-test/nomusic/releases/tag/untagged-eab3678a4e875d431849) `celikom-a1-owner-46276711962-1`, private draft, source provenance в составе, подписан тем же owner signer. CI [owner + ARM13 #46276711962](https://github.com/manufact-test/nomusic/actions/runs/46276711962) SUCCESS; JVM [#46276538378](https://github.com/manufact-test/nomusic/actions/runs/46276538378) SUCCESS; differential ARM [#46276421790](https://github.com/manufact-test/nomusic/actions/runs/46276421790) SUCCESS.
- Изменения BETA46: сохранён полный bounded-line экспорт и loss counters из предыдущего коммита, добавлены 3 enum-группы `PLAYER_MEDIAITEM_ID_BLANK_SELECTED_ONLY`, `_SOURCE_ONLY`, `_BOTH`, не записываются значения ID. Авторизация/подпись/route не ослаблены; **акустического исправления нет**. Для телефона: установка поверх BETA45, тот же трек, проверить звук, сразу TXT.
- Собственный Media3 MPEG-on-AAC тест: [CI #46275831166](https://github.com/manufact-test/nomusic/actions/runs/46275831166) SUCCESS, `A1_TRANSPORT_MPEG_ON_AAC_URI_PCM_PASS`, 8 корректных 1000 Hz PCM-окон, оригинальный AAC не прочитан; это исключает общий MIME-блокер **для собственного Media3**, не доказывает чужой playback.


- Исходный commit BETA45: `22976e770340e08c609d8017ec8109a0ff6df4b3`.
- Маркер: `A1_TRACKID_BETA45_NAV65_GENERATION_WAIT_DIAGNOSTIC_20261129`.
- [Скачать приватный APK](https://github.com/manufact-test/nomusic/releases/download/untagged-1ef89f9642596238dbbc/CELIKOM-A1-RAMIL-AU-BETA45-HONOR50-20261129.apk) (71614444 байт); SHA-256 `37f57d7deefc3310779ad6575b4b9e2e22f23d3b1a2488b13c0b644d55c90315`.
- CI SUCCESS: [owner export #46267385234](https://github.com/manufact-test/nomusic/actions/runs/46267385234), [JVM #46267385121](https://github.com/manufact-test/nomusic/actions/runs/46267385121), [ARM #46267385128](https://github.com/manufact-test/nomusic/actions/runs/46267385128). ARM gate подтверждает запуск, не звук.
- BETA45: исправлено ожидание разрешения при смене поколения setter/lifecycle; добавлен регрессионный тест и признаки PREPARE_WAIT_SUPERSEDED / DEFERRED_PENDING_AT_EXPORT. Связь этой гонки с NO_GO не доказана. Авторизация и правила допуска не ослаблены.

## Последний результат телефона (BETA45)

BETA45: `CELIKOM-A1-Diagnostics-1795961017463.txt`, точный маркер NAV65, ordered trace DROPPED_EVENTS=0. Повтор BETA44: один arm/open, 30 771 положительный read, close, второй arm/open отсутствует, ALT_EOF=NONE, ошибок альтернативного транспорта нет. После AAC start/AudioTrack play снова 8 OTHER_SOURCE_OTHER и ни одного EXACT; 12 NOT_SAMPLE, 12 PERIOD_UNVERIFIED. PREPARE_WAIT_SUPERSEDED=NONE, DEFERRED_PENDING_AT_EXPORT=ONE. Гонка BETA45 в этом логе не подтверждена как причина отказа; новый дефект собственного кода не установлен. Снимок не содержит подтверждения PCM или логического элемента. Не выпускать очередную версию лишь ради диагностических счётчиков.

BETA44: `CELIKOM-A1-Diagnostics-1795958214717.txt`, маркер NAV64 (стр. 674), ordered trace 761–828, DROPPED_EVENTS=0. Один arm/open, 30 771 положительный read, close, ALT_EOF=NONE, второго arm/open нет; ошибок открытия/чтения нет. После AAC start и AudioTrack play восемь наблюдений LIVE_PERIOD_OTHER_SOURCE_OTHER, EXACT=NONE. Это несовпадение наблюдавшихся объектов, не доказательство идентичности логического трека или декодированного PCM. EOS буфера неизвестен. Пользователь подтвердил отсутствие подмены.

## Не повторять

- BETA40–43: descriptor/factory/first-open и транспорт — слышимой подмены нет. Исправления транспорта: `113136a34d4f1b5c5767046eeb23c037561e3203`, `874ee133f1bcf2efb284f952c4ca7eb47f78a6b9`.
- BETA44: резерв наблюдения исправил слепую зону лимита, повторное расширение без новых данных не обосновано.
- Собственный Media3 lab: CI #46251741669 (368/368 PCM), #46254232573 (48/48), #46254758188 (9/9), #46263784489 (completedReadAheadThenPlayOrDiscard). Закрытый предварительно загруженный поток может как воспроизводиться без повторного open/read, так и быть отброшен. Это доказано на собственных AAC, не на стороннем плеере.
- Подробная история BETA43–44 сохранена в прежнем handoff: `e9fc7399735341e508d96e240dd2df436ef02534`.

## Следующий этап

1. После установки BETA46 на Honor 50 сверить точный NAV66-маркер, звук, `PLAYER_MEDIAITEM_ID_BLANK_SELECTED_ONLY/_SOURCE_ONLY/_BOTH`, `LIVE_RENDERER_ALT_SOURCE_*`, потери экспорта. Не трактовать отсутствие наблюдений как отсутствие операции. Не выпускать BETA47 без проверенной причины.
2. Проверять жизненный цикл выбранного элемента и реальный PCM на собственном Media3 или документированно разрешённой интеграции. Не обходить защиту стороннего приложения, не ослаблять авторизацию, подпись, identity/grant. Не повторять NAV55–65 без нового основания.
3. После новой диагностики исправлять только проверяемый дефект собственного кода; перед выпуском — те же JVM/ARM/подпись/гранты, и отдельно проверка звука на телефоне. Без разрешённого интерфейса PCM третьего приложения остаётся неподтверждённым.
4. Windows, main, stable/OTA не трогать. Документацию вести кратко, не дублировать историю. Не просить повторно уже приложенный TXT.

## Дополнительная задача — ускорить Android CI

**Baseline по Actions (не оценки):** BETA44 owner export 11:57, BETA45 11:50; JVM BETA45 12 с, differential ARM 6:59. Owner ARM job 11:18; Gradle 54+23+11 с, подготовка гостя ~22 с, native gate ~4:04, последний этап генерации и сборки ~3:17, упаковка/доставка ~4 с. Run start совпал с created, очередь между JVM и ARM ~7 с. Runner hosted; перенос Windows guard не нужен. Gradle cache BETA45 read-only и MISS. Источники: CI IDs выше.

**Изменения CI (без изменения продукта):** `1da709b7f2de4723e8f18b1b33bbef255ac68a32` — собственный Media3 lab: daemon в пределах одного job, кэш только `modules-2/files-2.1`, build cache выключен, все JVM/PCM тесты сохранены ([#46271455187](https://github.com/manufact-test/nomusic/actions/runs/46271455187)). `976a761f247a72cdd2388c3c188d38404f7a7df1` — owner workflow: точный ключ публичных Gradle зависимостей, сохранение только ДО private inputs, отключено общее Gradle cache и build cache; gates/компиляции не изменены ([#46271581331](https://github.com/manufact-test/nomusic/actions/runs/46271581331)). Оба CI SUCCESS: owner 11:46 (было 11:50), lab 6:36 (было 5:30). Оба cold cache MISS → SAVE; ускорение не доказано. Owner export skipped. Warm hit/замеры на следующем плановом CI. Следом сравнить cold/warm и фактический cache hit, не кэшировать private targets и подписанные APK. Отдельно проверить доказанную избыточность промежуточного compile без удаления исходного pre-input gate и финальной проверки; не запускать дубли только для документации.

- Согласовать с Windows/Floki: PR #116 и #117 уже merged в main. Guard обновлён (30 с, Windows-only, не трогает Android/unknown или активных Worker); #117 распараллелил независимые Windows/Linux проверки. Не повторять эту работу и не переносить Windows guard на Android вслепую. Проверить актуальное состояние shared runners отдельно.
- Основной workflow: `.github/workflows/android-a1-metrica-init-state-observer-arm13.yml`. Проверить оставшиеся дубли и параллелизм с сохранением всех gates.
- Убрать доказанные повторы, использовать проверяемые кэши публичных SDK/Gradle/toolchain с корректными ключами, повторно использовать неизменные проверенные артефакты только при совпадении provenance. Не кэшировать ключи, приватные APK, данные аккаунтов и сгенерированные private targets. Не убирать обязательные проверки подписи, безопасности, изоляции и реального запуска ради скорости; доставка только после всех обязательных gates.
- Сравнивать реальные timings и cache hit, не уменьшать timeout ради цифр. Не запускать повторную тяжёлую сборку ради документации.
- Диагностика BETA45 и исправление продукта остаются первыми по приоритету; оптимизацию выполнять параллельно только когда не мешает им. Изменять Android CI в рабочей ветке, общую инфраструктуру/main — отдельным согласованным PR; Windows релизы не трогать.

## Задача 3 — качество диагностики

Ревизия BETA45 и исходников выполнена: `NativeTrackIdBetaPolicy.java` (mark/orderedDiagnosticSummary/diagnosticSummary), `ExitCallsiteWitness.java` (saveDiagnosticReportToDownloads/appendLocalDiagnosticEvent/emit). 2 137 валидных строк, 1 361 повторов, оба журнала имеют LOG_TRIMMED; Passport 944/957 повторов. Ordered trace: 79 runs, 30 879 событий, 0 drops/разрывов; это лишь выбранные enum из одного процесса. Лимит 192 runs, счётчики buckets, разные моменты экспорта summaries, отсутствие correlation и монотонного времени. Ошибки записи подавляются; четыре категории сознательно не пишутся в локальный TXT. Нельзя считать отсутствие записи отсутствием операции.

- Добавлен автономный `docs/android/tools/diagnostic_quality.py` (commit `0f6b7005d2da4b0aa95455a9633073f15b98aa28`): 4/4 self-tests, проверен на BETA45, только агрегаты, без сети и передачи TXT в репозиторий. Не запускает APK. Проверяет целостность выбранного trace, потери, повторы и ограничения экспорта.
- Следующая штатная версия собственного кода: единая bounded-схема событий с локальными эфемерными идентификаторами операций, порядком и монотонным относительным временем; каждому begin — конечный outcome/reason (успех, отказ, отмена, ошибка либо pending на момент снимка). Не привязывать к ID аккаунта, трека, токену, URL или данным стороннего приложения. Снимать согласованный snapshot, явно различать skipped/filtered/dropped/write_failed/not_observed; точные агрегаты и счётчики потерь, сжатие повторов без потери значимых переходов. Проверить synthetic concurrent operations, overflow, фильтрацию, экспорт под нагрузкой, отсутствие секретов. Только собственный код или разрешённые интерфейсы; не менять admission/grant/authorization и не расширять наблюдение сторонних внутренних механизмов.
- Подготовлен независимый Java-core `docs/android/tools/OperationTrace.java` и `OperationTraceTest.java` (`f4d7cbfa25f5e3f8c25ac44d5745ab72b0923bf4`): process-local begin/end, причина, pending, точные totals, bounded history, отдельные счётчики overflow/filter/write/unknown, согласованный immutable snapshot; API не принимает пользовательские строки. Host-only [CI #46273085705](https://github.com/manufact-test/nomusic/actions/runs/46273085705): success.
- Core не интегрирован в runtime; новый APK не выпускался. Для следующей обоснованной версии требуется подключение к собственным операциям и экспорт с проверкой реальных причин и полноты; сам core не доказывает PCM/поведение стороннего плеера. Не запускать отдельные APK ради диагностики.
