# CELIKOM Android A1 — №243: BETA82, HONOR 50, WAIT OWNER DIAGNOSTICS — 05.12.2026

> **СТОП В НОВОМ ЧАТЕ. До нового полного BETA82 TXT от владельца — только прочитать этот документ и связанные документы, подтвердить готовность. НИКАКИХ исходников, коммитов, CI, сборок, экспериментов, анализа нового патча или иных действий.**

## 1. Контрольная точка

- Репозиторий: `manufact-test/nomusic`.
- Рабочая ветка: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`; `main` не менять.
- **Исходный коммит, из которого действительно собрана BETA82 APK:** `1ba368b523b9b45bb586ff88d90ab41b7840dedb`.
- **Проверенный HEAD перед этой документационной передачей:** `c4b6b6fb25f7a566d488ce1259ba8b17acafb05d`. Этот новый №243 создаёт отдельный **только документационный** коммит. Не путать новый HEAD с исходным коммитом APK. Не проверять/изменять HEAD до получения BETA82 TXT.
- **BETA82 native Android 13 ARM64/ARMv7 + JVM + signed Lo96 ABI + 75s publisher-first + permanent owner signer:** [CI #47527240678, attempt 2 — completed SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/47527240678). Ранние неуспехи были из-за устаревших build-marker тестов, порядка Android tools и неудачного старта guest; не возвращаться к этим уже исправленным проблемам без новых фактов.
- Приватный GitHub **draft owner-only** release: https://github.com/manufact-test/nomusic/releases/tag/untagged-eccba5ab88cccddaac12.
- **Прямая APK:** https://github.com/manufact-test/nomusic/releases/download/untagged-eccba5ab88cccddaac12/CELIKOM-A1-BETA82-HOST0-Y2025-HONOR50-20261205.apk
- Имя: `CELIKOM-A1-BETA82-HOST0-Y2025-HONOR50-20261205.apk`; размер `71,774,188` bytes; SHA256 `0f4128e142d1174f2bf51ee50ae2c2f0a377d492ada7d072b6ecd30d04e423cb`.
- Release `target_commitish=main` — это только механизм размещения приватного draft, **исходники и выпуск main не изменяли**.
- **BETA82 ожидает проверки на физическом HONOR 50**. Слышанная альтернатива и оригинальный декодер ещё **НЕ подтверждены**. Зеленый CI доказывает build/boot/structural gates, **не подмену музыки**.

## 2. Главная документация — только читать, ничего не менять

1. **№243 — этот актуальный STOP / next-chat handoff**.
2. **№242** — [`A1-242-BETA82-DIRECT-LO96-TARGET-STREAM-SIGNED-ABI-OWNER-TEST-20261205.md`](A1-242-BETA82-DIRECT-LO96-TARGET-STREAM-SIGNED-ABI-OWNER-TEST-20261205.md) — **текущий точный результат работы, BETA82 изменения, подтвержденные CI, APK/sha, ограничения**. Не принять исторический ранний CI #47526657344 за финальный: финальный успешный CI #47527240678 attempt 2.
3. **№241** — предыдущая передача/разбор BETA81 с целевым HONOR 50 TXT (посмотреть актуальный документ по номеру 241 в `docs/android/`).
4. **№240** — историческая BETA81 диагностика без подтвержденного целевого ID; после неё был другой BETA81 TXT с положительным exact target (№242). Не смешивать два запуска.
5. **№239** — предыдущий режим ожидания BETA81; он **устарел**, BETA81 уже проверяли.
6. **№204** — [главный утверждённый план `A1-204-ONE-APK-120-BASE-170-REUSE-ROADMAP-20261204.md`](A1-204-ONE-APK-120-BASE-170-REUSE-ROADMAP-20261204.md). Выполнять по очереди, **не заменять новым планом**. Его исторические pre-BETA76 HOST-0 ограничения уточнены в №229: HOST-0 native/UI/обычная музыка уже приняты.
7. **№229** — [`A1-229-NEXT-CHAT-BETA76-SOURCE-FIRST-NO-SIGNING-20261204.md`](A1-229-NEXT-CHAT-BETA76-SOURCE-FIRST-NO-SIGNING-20261204.md) — сохраняемые приоритеты, **никаких новых host/signature обходов, #170 APK, переписывания архитектуры**.
8. По необходимости после TXT: №238 (BETA80 разбор), №235–237 (история BETA79/BETA80), не использовать накопленные старые данные как новые.

## 3. Что технически установлено

- База: **одна #120/HOST0 APK**, активная штатная музыка, реальная авторизация и режимы mode0/1/2, текущий persistent owner signer.
- Вторая, актуальная BETA81 диагностика `CELIKOM-A1-Diagnostics-1796476822183.txt` подтвердила target `TARGET_2010=ONE_SESSION`; target S01–S08=`SAME_SELECTION`, `S08_CURRENT_TRACK_ALBUM_SOURCE_CHAIN=PASS`, `CURRENT_CREATOR_SOURCE_JOIN=EXACT_CURRENT_TARGET_SOURCE_GENERATION`. Более ранняя BETA81 `1796475561106` имела `NO_EXACT_TARGET_ID` — это **другая** сессия; не переписывать её результаты.
- На BETA81 HOLDER original live period был **прямой `Lo96`** (`LIVE_PERIOD_DIRECT_LO96=MANY`); прежний `Lup1` adapter-путь не мог доказать `SampleStream`. `BUFFER_EOS_ACCESS=NO_HOOK`: `-4` не доказывает non-EOS.
- В BETA82 signed DEX CFG verifier доказывает **статически** точную передачу holder `LR29[]` через `Lo96.case → wh6.case`, не аудио. Добавлен read-only `NativeRendererStreamEvidence` наблюдатель на **существующем** original renderer callback: exact current target source-batch, selected same period, current PeriodID/SLOT_B, same stream Java reference in holder array, fail-closed revalidation.
- **Новые BETA82 TXT ключи:** `DIRECT_LO96_TARGET_STREAM_EOS_UNKNOWN`, `DIRECT_LO96_TARGET_STREAM_NON_EOS`, `DIRECT_LO96_TARGET_STREAM_DIFFERENT`, `DIRECT_LO96_TARGET_STREAM_UNAVAILABLE`, `DIRECT_LO96_TARGET_STREAM_NOT_SELECTED`, `DIRECT_LO96_TARGET_STREAM_NOT_ATTESTED`. Статус `NON_EOS` нельзя выдумывать из `EOS_UNKNOWN`.
- **`SOURCE_FIRST_BATCH_READ_ONLY=true` — строго сохранять.** Не подключать ALT, не создавать второй player/decoder, не менять источник/ByteRoute/PCM. `DATASOURCE_ARMED`, `AUDIO_OPEN`, `AUDIO_READ` alternative отсутствуют в доказательствах; слышимого результата ещё нет. Дополнительно остаётся `WARM_AT_PREPARE=PENDING` (в BETA81), поэтому и pre-prepare readiness/атомарность аудиобайтов пока не доказаны.
- Никаких правок Windows, backend, FlokiNET, OTA/stable/main.

## 4. Чего НЕ делать до следующего сообщения владельца

**Владелец устанавливает BETA82 поверх BETA81 на HONOR 50 и сам отправит полный TXT**. До этого:
- Не анализировать репозиторий, исходники, Android ABI и не придумывать новые исправления или задачи.
- Не делать коммитов, даже документальных; не запускать workflows, CI, сборки и новые тестовые версии.
- Не проверять HEAD, не открывать новые направления, не просить старые BETA80/BETA81 TXT заново.
- Не снимать `SOURCE_FIRST_BATCH_READ_ONLY` и admission/identity guards, не менять #120/HOST0/подпись.
- Не объявлять рабочую альтернативную музыку по статическим/JVM/native CI тестам.
- **Разрешено только ознакомиться с №243, №242, №204, №229 и релевантными историческими документами и подтвердить готовность получить файл.**

## 5. Только когда владелец отправит BETA82 TXT

1. Прочитать **весь** файл. Установить маркеры `NAV_V82_Y2025_HOST_DIRECT_LO96_CURRENT_TARGET_STREAM_READONLY` / `A1_BETA82_HOST_DIRECT_LO96_CURRENT_TARGET_STREAM_READONLY_20261205`, время/session, конкретный selected Track и source/setter generation. Отделить новый main-process BETA82 от накопленных BETA81/BETA80/BETA79.
2. Проверить `TARGET_2010`, S01–S08, `CURRENT_CREATOR_SOURCE_JOIN`, `FIRST_OPEN_REOPEN_CONTRACT`, current `Lo96` period + original `SLOT_B`/`PeriodID`; и **все шесть `DIRECT_LO96_TARGET_STREAM_*`**. Сравнить статический факт передачи holder массива с *фактическим live renderer stream* в том же выбранном эпизоде. Идентификатор кандидата `132465315` сам по себе не подтверждает издательские метаданные.
3. Различать `EOS_UNKNOWN`, `NON_EOS` и `DIFFERENT/UNAVAILABLE/NOT_SELECTED/NOT_ATTESTED` без переинтерпретации. `BUFFER_EOS_ACCESS=NO_HOOK` не обходить догадками.
4. Определить ровно **первый оставшийся реальный разрыв** по №204. Только после этого, по конкретным фактам BETA82, работать в текущей ветке, с тестами/CI и приватной beta; без изменения архитектуры и без ненужного пересборочного цикла.
5. **Успешная подмена** только когда правильная альтернативная песня реально слышна на HONOR 50 через original выбранный decoder и подтверждена владельцем.

**Передача закончена.** Следующее действие ассистента в новом чате: **только прочитать документы и ответить «ознакомился, жду BETA82 TXT»**. До файла не делать больше ничего.
