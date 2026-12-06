# CELIKOM Android A1 №253 — BETA87 для HONOR 50: исправленная поздняя привязка issuer ticket, ждём owner TXT

**Дата:** 06.12.2026. **Продолжение:** главный утверждённый план №204, ограничения №229, реальная BETA86 диагностика и узкое исправление №252. **Это handoff, не новая архитектура и не новый план.**

## Фактически готовая приватная APK

- Репозиторий: `manufact-test/nomusic`, единственная рабочая ветка `experiment/android-a1-metrica-init-state-observer-arm13-20261112`.
- **Точный source commit BETA87 APK:** `fd0546cc1210dfd87adf8d9430dd8169ac09caef` (включает код исправления, регрессию и новые BETA87 маркеры). Не путать с более поздними документационными HEAD.
- [GitHub Actions owner APK #47640310042](https://github.com/manufact-test/nomusic/actions/runs/47640310042) — **SUCCESS, attempt 2**: JVM `jvm-issuer-proxy-contract` SUCCESS, native Android 13 ARM64/ARMv7 `actual-2025-own-lspatch2-disposable-native-arm13` SUCCESS, owner-only packaging SUCCESS. Первая попытка закончилась сбойным boot native guest `CONTAINER_ARM_ANDROID_TWO_CLEAN_BOOT_ATTEMPTS_FAILED` **до запуска плеера**; rerun failed jobs, без исправлений runtime под эту ошибку.
- Независимая [нативная проверка кодового checkpoint #47640059771](https://github.com/manufact-test/nomusic/actions/runs/47640059771) — **SUCCESS**; [JVM #47640059791](https://github.com/manufact-test/nomusic/actions/runs/47640059791) — **SUCCESS**.
- **Приватный неопубликованный GitHub draft**: release ID `471113720`, `draft=true`, [draft](https://github.com/manufact-test/nomusic/releases/tag/untagged-b7db322142edc19f678c). Использован существующий постоянный owner signer, install in place, #120/HOST0.
- **Прямая реальная APK:** [CELIKOM-A1-BETA87-HOST0-Y2025-HONOR50-20261206.apk](https://github.com/manufact-test/nomusic/releases/download/untagged-b7db322142edc19f678c/CELIKOM-A1-BETA87-HOST0-Y2025-HONOR50-20261206.apk). Размер `71778284` байт. **SHA256:** `d08c0508a53a251cb01467895f45a70fe7a8ecb8260d21b2faec111f977bfeb7` (подтверждено release API digest и CI sha256sum). В том же draft: `BUILD-PROVENANCE.json`, `README-RU.txt`, `SHA256SUMS.txt`.
- `native_launch_gate=METRICA_READONLY_NATIVE_MAIN_75S_PASS_NOT_AUDIO`; **ни CI, ни draft не доказывают подмену звука**.

## Почему именно BETA87

Реальный владелец отправил BETA86 TXT `CELIKOM-A1-Diagnostics-1796553614068.txt` (приватный файл, не коммитить); разбор в №252. Исходная selected source chain `S01–S08=SAME_SELECTION`, текущий creator/source/renderer/Exo open+read подтверждены, `SESSION_1_WARM_AT_PREPARE=MPEG_READY`, но `ISSUER_ASYNC_CREATOR_BOUND=NONE`, `SESSION_1_ID_PROVENANCE=ORIGINAL_CREATOR_KEY`; issuer `AlbumId` и `editionId` также не доказаны; ALT bytes не шли.

Конкретный кодовый разрыв: поздний **unscoped** оригинальный `FileInfoApi @Query(trackId)` мог приходить **после setter и first-open**. Старый `StageBAudioEvidence` сохранял ticket, но больше не сверял его с уже живым source; first-open дополнительно требовал предварительного `PublisherTrackIdLink`. Исправление проверяет тикет на имеющемся callback и/или first-open строго против того же подписанного original tCa constructor key, wrapper/Track/настоящего Album Java object, exact current Player Source и последнего успешного setter epoch, оригинального Flow и короткого 30-секундного окна. Чужой prefetch, иной ID, прошедший Next, stale callback — отказ. Кодовая фиксация `3d84b323d9b03116c43940b7fe30cbd4695a838f`, с дополнительными отрицательными JVM регрессиями, вошла в BETA87.

**Без ослабления допусков:** `SOURCE_FIRST_BATCH_READ_ONLY=true`; оригинальные #120/HOST0, Exo, persistent signer неизменны. ALT/grant/PCM/audio route не включены, codec не меняли, новые ID из названия или стороннего плеера не угадывали.

## Единственный ближайший шаг: владелец проверяет на HONOR 50

1. Установить **BETA87 поверх BETA86** без удаления приложения и данных.
2. Запустить `«Как в 2010-м»`, слушать 20–30 секунд.
3. **Пока музыка играет**, экспортировать полный диагностический TXT и отправить в следующий ответ этого чата.
4. После TXT выделить только свежую активную `NAV_V87_Y2025_ISSUER_LATE_CURRENT_SOURCE_READONLY` / `A1_BETA87_ISSUER_LATE_CURRENT_SOURCE_READONLY_20261206` MAIN часть из старого вращающегося журнала. Проверить `ISSUER_ASYNC_ID_OBSERVED`, `ISSUER_ASYNC_CREATOR_BOUND`, **`SESSION_1_ID_PROVENANCE`**, S01–S08, live PeriodID/SLOT_B, current setter/source generation, `WARM_AT_PREPARE`, `GRANT_ADMITTED/DECISION_ALTERNATE/DATASOURCE_ARMED/AUDIO_OPEN/AUDIO_READ`.
5. Если `SESSION_1_ID_PROVENANCE=ISSUER_ASYNC` — это только независимая issuer-TrackId привязка к source в read-only. Сразу двигаться по №204 к **независимым publisher AlbumId/editionId** и только после полного доказанного допуска — к уже имеющемуся deferred Factory→DataSource→original decoder. Если остаётся `ORIGINAL_CREATOR_KEY` — обозначить первый реальный отсутствующий join по текущей диагностике, не открывать новый конкурентный/общий DEX sweep, не выпускать серию бессодержательных APK.

## Прямые запреты

До получения новой BETA87 диагностики **не трогать исходники, CI, APK, коммиты и документацию**. Не переделывать архитектуру, #120/HOST0, постоянную подпись; не искать новые подписи и не исследовать заново ChromaSync (№248 закрыт). Не трогать `main`, Windows, backend, OTA, stable, пользователей. Не отключать read-only и не выдавать зелёную CI за подтверждение альтернативного аудио.

**Статус передачи:** BETA87 выдана владельцу, ждём его TXT. Реальная подмена разрешённой музыки ещё OPEN.
