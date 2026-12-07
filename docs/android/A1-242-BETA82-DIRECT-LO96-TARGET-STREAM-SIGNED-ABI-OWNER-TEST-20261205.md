> Актуальный порядок A1-285: новое разрешение для каждой приватной тестовой APK не запрашивать; CI и DRAFT выполнять автономно. Старые требования согласования ниже отменены; публичный релиз и изменение подписи по-прежнему запрещены.

# CELIKOM Android A1 — №242: BETA82 direct Lo96 target SampleStream identity, signed DEX proof

**Дата:** 05.12.2026. **Продолжение:** №204, №238–241. Ни один этап не начинать с нуля.

## Основание

Новый HONOR 50 BETA81 TXT `CELIKOM-A1-Diagnostics-1796476822183.txt` подтверждает target `TARGET_2010=ONE_SESSION`; target S01–S08=`SAME_SELECTION`, `S08_CURRENT_TRACK_ALBUM_SOURCE_CHAIN=PASS`, `CURRENT_CREATOR_SOURCE_JOIN=EXACT_CURRENT_TARGET_SOURCE_GENERATION`. Более ранний BETA81 TXT `1796475561106` имел `NO_EXACT_TARGET_ID` — это отдельный запуск, не действительный статус последнего target.

На BETA81 текущий Original Holder при аудио read наблюдался как прямой `Lo96` (`LIVE_PERIOD_DIRECT_LO96=MANY`); прежний `Lup1`-only `PERIOD_ADAPTER_RENDERER_STREAM_UNAVAILABLE=MANY` поэтому не мог доказать выбранный SampleStream. `BUFFER_EOS_ACCESS=NO_HOOK`: результат Renderer `-4` не равен доказательству НЕ-EOS или альтернативных байт.

## BETA82 — внесено в существующую #120/HOST0 ветку

**Исходный release-candidate commit:** `c1f3f437d7d63694be88bd5f947b9f8e23ee32ed` (`experiment/android-a1-metrica-init-state-observer-arm13-20261112`). Не менять `main`.

1. Расширен `android/native-yandex-hooklab/ci/holder_stream_origin_exact.py`: fail-closed CFG-доказательство того, что подписанный `Lo96.case` передаёт *тот же входящий* holder `LR29[]` в native child `wh6.case`, без подмены на другой массив. Старое `Lup1` доказательство сохранено. Исходный vendor XAPK остаётся приватным/неизменённым; никаких сырьевых полей/контента/URL в отчёте. **Signed static CI [#47526299304](https://github.com/manufact-test/nomusic/actions/runs/47526299304) SUCCESS.**
2. `NativeRendererStreamEvidence.java`: отдельный read-only direct `Lo96` witness на **существующем** `TYPE1 STATE2 -4` callback. Нужно одновременно: точный holder `Lo96` и прежние select+attach Java references, same original Source, current PeriodID, live SLOT_B, отсутствие другого Stream в `LR29[]`, единственное вхождение того же Renderer stream в holder array, повторная проверка стабильности. Никаких новых аудио-хуков.
3. `NativeEarlySourceLifecycleBridge.java`: только read-only `hasExactReadOnlyCurrentTargetSource` для того же текущего successful setter/source-batch epoch; нет новой выдачи grant. `ExitCallsiteWitness.java` подключает данный target predicate к Renderer-модели. Это не меняет ни источник, ни `DataSource`, ни `AudioTrack`.
4. Новые диагностические категории `DIRECT_LO96_TARGET_STREAM_EOS_UNKNOWN`, `DIRECT_LO96_TARGET_STREAM_NON_EOS`, `DIRECT_LO96_TARGET_STREAM_DIFFERENT`, `DIRECT_LO96_TARGET_STREAM_UNAVAILABLE`, `DIRECT_LO96_TARGET_STREAM_NOT_SELECTED`, `DIRECT_LO96_TARGET_STREAM_NOT_ATTESTED`. Без исходных ID/URL/названий или приватных Java-объектов. Unknown EOS не объявлять non-EOS.
5. Расширен `NativeRendererStreamEvidenceTest.java`: same-target stream/EOS separation, wrong target ID, changed holder stream после attach, отсутствующая history select. **JVM CI [#47526501462](https://github.com/manufact-test/nomusic/actions/runs/47526501462) SUCCESS** для изменённого runtime кода, до версионной смены маркера.
6. Версия зафиксирована как `NAV_V82_Y2025_HOST_DIRECT_LO96_CURRENT_TARGET_STREAM_READONLY` / `A1_BETA82_HOST_DIRECT_LO96_CURRENT_TARGET_STREAM_READONLY_20261205`, APK имя `CELIKOM-A1-BETA82-HOST0-Y2025-HONOR50-20261205.apk`. Сохранена opt-in приватная draft доставка лишь после всех JVM/ARM64/ARMv7/75s publisher-first/persistent signer gates. На последнем этапе добавлена повторная signed Lo96 ABI проверка в full workflow. **Новый [CI #47526657344](https://github.com/manufact-test/nomusic/actions/runs/47526657344) запущен**; его результат и APK пока не утверждать до проверки workflow и release receipt.

## Важные ограничения

- `SOURCE_FIRST_BATCH_READ_ONLY=true` — **не выключен**. `GRANT_ADMITTED`, `DECISION_ALTERNATE`, `DATASOURCE_ARMED`, `AUDIO_OPEN`, `AUDIO_READ` не могут выдавать честный GO в этом режиме.
- Отсутствие `NON_EOS` при `EOS_UNKNOWN` не является ошибкой witness: `BUFFER_EOS_ACCESS=NO_HOOK` пока остаётся отдельной преградой.
- Даже положительный `DIRECT_LO96_TARGET_STREAM_EOS_UNKNOWN` означает **только reference correlation** current target source→holder stream→Renderer, а не оригинальный декодер фактически принял альтернативный MP3 или услышан правильный звук.
Архивное требование отдельного разрешения на тестовую APK отменено. Выпускать приватные DRAFT самостоятельно после CI, не менять подпись.
- Не менять #120/HOST0, persistent owner signing, одну APK, существующие гейты, Windows/backend/OTA/stable/main. Не возвращаться к #170 и поиску новых подписей.

## Когда будет подтверждена готовая BETA82 APK

Только после всех CI-gates и приватного **draft** release: установить поверх BETA81 на HONOR 50 *без удаления приложения и данных*. Проверить обычный звук и целевой трек «Как в 2010-м» 20–30 секунд, экспортировать новый полный TXT **во время воспроизведения**. Сравнить (1) target S01–S08, (2) direct Lo96 buckets, (3) original Source/PeriodID/SLOT_B + EOS, (4) no-go альтернативного источника.

**Текущая цель:** измерить exact direct source→selected stream, не пытаться включать ALT вслепую. Переход к настоящему source-first/decoder — только после доказанного соответствия и последующих контролируемых проверок.

## Подтверждённый финальный BETA82 — 05.12.2026

**Исходный release-candidate commit:** `1ba368b523b9b45bb586ff88d90ab41b7840dedb`; предыдущие идентификаторы в документе — история разработки, а не версия новой APK.

- **[Full native Android13/ARM64+ARMv7 CI #47527240678, attempt 2 — SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/47527240678)**. JVM + точный подписанный `Lo96` ABI proof + full publisher-first 75s coexistence/native owner signing gates завершились успешно. Подтверждение — completed/success для обеих jobs.
- Первый полный прогон BETA82 выявил устаревшие BETA81 build-marker fixture assertions; их обновили без изменения алгоритмов. Другая попытка упёрлась в недостающие Android signing-tools на раннем этапе нового ABI proof; порядок исправлен. Run #47527240678 attempt 1 прошёл до гостя, но тот дважды завершился до загрузки Android (`guest_exit_code=129`, до установки APK). Селективный повтор того же job, **attempt 2**, прошёл полностью; не менять Android оригинал или guard для обхода случайного сбоя гостя.
- Приватный **draft** release подтверждён: [CELIKOM A1 BETA82 owner-only](https://github.com/manufact-test/nomusic/releases/tag/untagged-eccba5ab88cccddaac12). Это distribution-only release target metadata `main` при исходном коде на текущей экспериментальной ветке, НЕ изменение исходников `main`.
- **[Прямая BETA82 APK](https://github.com/manufact-test/nomusic/releases/download/untagged-eccba5ab88cccddaac12/CELIKOM-A1-BETA82-HOST0-Y2025-HONOR50-20261205.apk)** — 71,774,188 bytes, GitHub asset digest SHA256 `0f4128e142d1174f2bf51ee50ae2c2f0a377d492ada7d072b6ecd30d04e423cb`. В этом же draft доступны `BUILD-PROVENANCE.json`, `SHA256SUMS.txt`, `README-RU.txt` и APK. Permanent owner signer сохранён.
- CI зелёный = только сборка, запуск и структурные проверки; **не доказательство слышимой альтернативной музыки**. `SOURCE_FIRST_BATCH_READ_ONLY=true`; оригинальный звук ожидаем.

**Следующее действие владельца:** обновить BETA81 → BETA82 поверх без очистки данных. В приложении включить «Как в 2010-м» на 20–30 секунд, выгрузить полный `CELIKOM-A1-Diagnostics-*.txt` во время воспроизведения. Потом сравнить именно BETA82 main-process `TARGET_2010`, `SESSION_1_S08_RENDERER`, `DIRECT_LO96_TARGET_STREAM_EOS_UNKNOWN/NON_EOS/DIFFERENT/UNAVAILABLE/NOT_SELECTED/NOT_ATTESTED`. Без owner TXT не объявлять связь direct `Lo96` live на телефоне. Следующий инженерный шаг только по результату этой проверки — exact stream/decoder и readiness at prepare; ни звук, ни source gate пока не разблокированы.
