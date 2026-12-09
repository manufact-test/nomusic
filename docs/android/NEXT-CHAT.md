# CELIKOM Android A1 — NEXT CHAT / CURRENT HANDOFF

**Актуально: 9 декабря 2026. Текущая тестовая сборка — BETA113.**  
BETA112 — предыдущий телефонный тест; его TXT разобран, исправление внесено и новая APK собрана.

Repository: `manufact-test/nomusic`  
Branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`  
BETA113 source commit: `6e84c9d65e28185cb002741801287ee87c8f84bb`  
BETA112 source commit: `4605bcf527cdbc141530ae1061151578cff25bcc`

## 1. Единственная тестовая установка

На HONOR 50 (Android 13) используется **одна существующая тестовая установка CELIKOM / Yandex Music**, уже авторизованная основным аккаунтом. Все акустические проверки выполняются только на ней.

- BETA113 устанавливается обновлением этой же установки через `UPDATE_EXISTING`.
- Не создавать и не устанавливать вторую копию Яндекс Музыки.
- Не удалять приложение, не очищать данные, не выходить из основного аккаунта и не переавторизовываться.
- «Штатный Yandex player/decoder» означает аудиотракт внутри этой же тестовой установки.
- GitHub Draft Release — только черновик доставки APK, не отдельное приложение и не второй тестовый контур.

## 2. Что показала диагностика BETA112

Получен и разобран файл `CELIKOM-A1-Diagnostics-1796813015895.txt` (2436 строк).

Ключевые факты:
- Реальный FileInfo request наблюдался: `AUDIO_FCK_REQUEST / FILE_INFO_API / TRACK_ID_RECORDED`.
- Response constructor hook был зарегистрирован.
- При этом `AUDIO_FCK_RESPONSE_OBSERVATIONS=NONE`: ни одного реального FileInfo Response hook не увидел.
- `AUDIO_FCK_FILEINFO_REPLACEMENT=NONE`: DTO не был заменён.
- Cipher hook был зарегистрирован, но `AUDIO_FCK_CIPHER_MARKER_INIT=NONE` и `AUDIO_FCK_CIPHER_PASSTHROUGH=NONE`: до marker-key пути исполнение не дошло.
- Владелец/grant counters содержали успешные approved MPEG/signed-audio/range события; response boundary не получил DTO, в котором можно было бы применить grant.

**Точная точка отказа BETA112 — после FileInfo request/grant и до изменения DTO: зарегистрированный Response constructor hook не наблюдал реальный ответ.** Это не доказательство неисправности Cipher: Cipher не был достигнут.

## 3. Что изменено в BETA113

Сохраняется конкурентная цепочка:

**реальный FileInfo request TrackId → CELIKOM signed MP3 grant для этого TrackId → успешный Retrofit FileInfo Response → структурная замена URL/codec/key/bitrate → marker-key-only Cipher pass-through → штатный Yandex player/decoder в той же установке.**

В дополнение к constructor hook добавлены две резервные точки:
- точный ABI-перехват `retrofit2.OkHttpCall.parseResponse(okhttp3.Response)`, возвращающий `retrofit2.Response`;
- перехват `retrofit2.Response.body()` перед передачей DTO вызывающему коду.

Raw request URL берётся из `raw.request().url()`, а не только из `toString()`. Для выбора parseResponse используется самостоятельный ABI contract helper `FckOkHttpCallContract.java` и JVM regression test.

Диагностика BETA113 дополнена статусами регистрации обеих новых точек, числом их вызовов, FileInfo replacement и Cipher marker/pass-through. Это позволит отличить регистрацию hook от фактического вызова и от реальной замены.

Старый Child → Factory → DataSource replacement route остаётся отключённым для этого эксперимента. Не возвращаться к нему по догадке.

## 4. BETA113 APK и CI

Workflow run `48290950005` завершился **SUCCESS**; оба job завершились успешно:
- `jvm-issuer-proxy-contract`
- `actual-2025-own-lspatch2-disposable-native-arm13`

Пройдены JVM issuer/proxy contracts, Android module compile, owner-signature/XAPK prerequisites, exact DEX target checks, Android 13 ARM64 + ARMv7 guest boot, no-suppression publisher-first 75-second runtime gate, packaging и SHA-256 verification.

**Граница доказательств:** итоговый runtime verdict — `METRICA_READONLY_NATIVE_MAIN_75S_PASS_NOT_AUDIO`; `owner_handset_touched=false`, `acoustic_product_proven=false`. CI подтвердил сборку/упаковку/ограниченную runtime-проверку, но НЕ акустическую подмену. Слышимость не подтверждена до проверки на HONOR 50.

GitHub Draft Release:  
https://github.com/manufact-test/nomusic/releases/tag/untagged-19c8717e0fd45379b326

Прямая загрузка APK:  
https://github.com/manufact-test/nomusic/releases/download/untagged-19c8717e0fd45379b326/CELIKOM-A1-BETA113-FCK-FILEINFO-CIPHER-HONOR50-20261209.apk

Файл: `CELIKOM-A1-BETA113-FCK-FILEINFO-CIPHER-HONOR50-20261209.apk`  
Размер: 71,843,820 bytes  
SHA-256: `fb6e9f892e78c9ba33f2f38afd1379d1404a21df22968727c5ba02d323c47068`

В черновике также находятся `README-RU.txt`, `BUILD-PROVENANCE.json` и `SHA256SUMS.txt`. Сохраняется прежняя owner-подпись. Релиз не опубликован.

## 5. Следующее действие — BETA113 на HONOR 50

1. Установить BETA113 через `UPDATE_EXISTING` поверх **той же единственной существующей тестовой установки**.
2. Не удалять приложение, не очищать данные, не выходить из основного аккаунта и не устанавливать вторую копию.
3. Запустить контрольный трек «Как в 2010-м» с начала и послушать 20–30 секунд.
4. Сообщить, что реально звучит: исходный трек или альтернативный звук CELIKOM.
5. Если подмены нет — экспортировать один TXT диагностики из этой же установки и отправить его непосредственно в чат. Не загружать TXT в GitHub.

## 6. Задача после TXT BETA113

После получения нового TXT:
1. Проверить статусы `AUDIO_FCK_PARSE_RESPONSE_HOOK` и `AUDIO_FCK_RESPONSE_BODY_HOOK`.
2. Проверить фактические вызовы `AUDIO_FCK_PARSE_RESPONSE` и `AUDIO_FCK_RESPONSE_BODY_GETTER`.
3. Установить, был ли найден FileInfo URL, извлечён ли тот же TrackId, получен ли grant и изменён ли DTO.
4. Только затем разбирать marker-key init/pass-through и дальнейший playback.
5. Сверить конкретную отказавшую границу с source-level поведением F_ckCensor; воспроизводить поведение самостоятельно, не копировать GPL source/binaries/identifiers/signing material.
6. Исправить только подтверждённый дефект, добавить regression и собрать следующую APK.

Не объявлять успех по регистрации hook, зелёному CI или факту изменения DTO. Критерий — слышимая альтернативная песня в единственной тестовой установке на HONOR 50.

## 7. Что читать следующему чату

Сначала:
1. Этот файл: `docs/android/NEXT-CHAT.md`.
2. `docs/android/A1-316-BETA113-DIAGNOSTIC-RESPONSE-BOUNDARY-FIX-20261209.md`.
3. `docs/android/A1-315-BETA112-FCK-FILEINFO-CIPHER-REQUEST-SCOPED-TRIAL-20261209.md` — baseline BETA112.
4. `docs/android/A1-299-COMPETITOR-LED-DEFECT-CLOSURE-PROTOCOL-20261207.md` — execution contract.
5. `docs/android/A1-310`–`A1-312` и `A1-FCKCENSOR-ANDROID-MODULE-REWORK-HANDOFF-20261208.md` — только для source-level competitor comparison и истории границы.

Не начинать новый широкий аудит, не возвращать старый source-first маршрут по догадке и не собирать диагностические APK вместо исправления подтверждённой причины.
