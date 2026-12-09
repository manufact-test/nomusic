# CELIKOM Android A1 — NEXT CHAT / CURRENT HANDOFF

**Актуально: 9 декабря 2026. Это единственная текущая точка входа. Старые handoff — история, не новые указания.**

Repository: `manufact-test/nomusic`  
Branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`  
BETA112 APK source commit: `4605bcf527cdbc141530ae1061151578cff25bcc`  

## 1. Единственная тестовая установка — не путать с двумя приложениями

На HONOR 50 (Android 13) используется **одна существующая тестовая установка CELIKOM / Yandex Music**, уже авторизованная основным аккаунтом. Это единственная установка, на которой выполняются все акустические проверки.

- BETA112 — обновление этой же существующей установки через `UPDATE_EXISTING`.
- Не создавать и не устанавливать вторую копию Яндекс Музыки.
- Не описывать тест так, будто есть отдельное «оригинальное» приложение и вторая отдельная версия.
- Когда в технических разделах сказано «штатный Yandex player/decoder», имеется в виду штатный аудиотракт внутри **этой же единственной тестовой установки**, а не второе приложение.
- GitHub Draft Release — только статус черновика загрузки APK. Это не отдельное приложение, не отдельная сборка Яндекс Музыки и не второй тестовый контур.

Не удалять приложение, не очищать данные, не выходить из основного аккаунта, не переавторизовываться и не менять тестовую установку.

## 2. Зафиксированное решение владельца

**Всё согласовано. Повторно спрашивать разрешение на реализацию и проверку F_ckCensor-style FileInfo Response + marker-key Cipher не нужно.**

Цель — воспроизвести поведение конкурента в CELIKOM и проверить реальную подмену звука на единственной тестовой установке HONOR 50.

Активная цепочка:

**реальный FileInfo request TrackId → отдельный CELIKOM signed MP3 grant для этого TrackId → успешный Retrofit FileInfo Response → структурная замена URL/codec/key/bitrate в DTO → marker-key-only Cipher pass-through → штатный Yandex player/decoder в той же установке.**

Старый Child → Factory → DataSource source-first путь заморожен и не является условием BETA112. Не возвращаться к нему и не требовать его publisher-semantic receipt для этой проверки.

Реализация самостоятельная. Не копировать GPL исходники F_ckCensor, бинарники, обфусцированные идентификаторы/дескрипторы или ключи подписи. Отдельная правовая оценка готового продукта будет после технического подтверждения и не блокирует текущий эксперимент.

## 3. Что реализовано в BETA112

- Перехват реального FileInfo API request и точного TrackId.
- Retrofit Response constructor hook и корреляция ответа с исходным запросом.
- Структурное распознавание FileInfo DTO.
- Замена URL/codec/marker-key/bitrate.
- CELIKOM signed MP3 grant для того же точного TrackId.
- Cipher pass-through только для экземпляра, инициализированного CELIKOM marker key.
- Продолжение через штатный Yandex player/decoder в той же тестовой установке.
- Original-response fallback, если подходящей замены нет.
- Старый Child/Factory/DataSource replacement route в BETA112 отключён.

### Request-scoped grant cache

Исправлен прежний дефект общего `latestPrefetch`: запрос другого TrackId больше не вытесняет ожидающий grant текущего трека.

- Независимые cache/pending entries по каждому TrackId.
- Дубликаты одного TrackId объединяются с уже выполняющимся запросом.
- Разные TrackId не отменяют и не вытесняют друг друга.
- Completion-token защищает от устаревшего ответа.
- Owner epoch и TTL проверяются.
- Stop/Start очищает grants и освобождает ожидающих.
- Лимиты: 64 готовых grants и 32 pending entries.
- Отдельный FileInfo executor на трёх потоках; обновление access token синхронизировано.

Основные файлы:
- `FileInfoGrantCache.java`
- `NativeOwnerControlPlane.java`
- `ExitCallsiteWitness.java`
- `NativeFileInfoReplacementPolicy.java`
- `CelikoFileInfoResponsePatcher.java`
- `CelikoCipherPassthrough.java`

## 4. Сборка BETA112 и проверки

Export workflow run **48279908885** завершился **SUCCESS**. APK собрана из source commit `4605bcf527cdbc141530ae1061151578cff25bcc`.

Пройдены:
- BETA112 FileInfo + Cipher preflight;
- JVM issuer/proxy contract — 6 тестов PASS, включая FileInfoGrantCache;
- Android module compile;
- проверка существующей owner-подписи и XAPK/DEX prerequisites;
- Android 13 ARM64 + ARMv7 guest boot;
- no-suppression native ARM13 publisher-first 75-second gate;
- упаковка APK, provenance и SHA256;
- проверка состава и контрольных сумм загруженных файлов;
- очистка временных build artifacts и signing material после сборки.

### APK

GitHub Draft Release (черновик доставки APK):  
https://github.com/manufact-test/nomusic/releases/tag/untagged-392c8f5a13437febd18a

Прямая загрузка:  
https://github.com/manufact-test/nomusic/releases/download/untagged-392c8f5a13437febd18a/CELIKOM-A1-BETA112-FCK-FILEINFO-CIPHER-HONOR50-20261209.apk

Файл: `CELIKOM-A1-BETA112-FCK-FILEINFO-CIPHER-HONOR50-20261209.apk`  
Размер: 71,839,724 bytes  
SHA-256: `ae310174bea4f78eb48121f68e99479236b1e647a4ce682c449111e9531f9475`

В черновике также находятся `README-RU.txt`, `BUILD-PROVENANCE.json` и `SHA256SUMS.txt`. APK использует прежнюю owner-подпись.

Примечание: README-RU asset внутри уже созданного BETA112 Draft — снимок, собранный до этой правки терминологии. Для текущих инструкций по единственной тестовой установке использовать этот `NEXT-CHAT.md` и обновлённый исходный `android/native-yandex-hooklab/device-host0-trial/README-RU.txt` в ветке. Бинарник APK не менялся.

**Важно: акустическая подмена пока НЕ подтверждена.** CI проверил сборку, упаковку и запуск тестовой среды, но не тестировал звук на телефоне. `acoustic_replacement_proven=false`.

## 5. Следующее действие — результат с HONOR 50

1. Установить BETA112 через `UPDATE_EXISTING` поверх **той же единственной существующей тестовой установки** на HONOR 50.
2. Не удалять приложение, не очищать данные, не выходить из основного аккаунта, не переавторизовываться и не ставить вторую копию Яндекс Музыки.
3. Запустить «Как в 2010-м» с самого начала и послушать 20–30 секунд.
4. Сообщить, что реально звучит: исходный трек или альтернативный звук CELIKOM.
5. Если подмены нет — сохранить один TXT диагностики из этой же тестовой установки и отправить его непосредственно в следующий чат. Не загружать диагностику в GitHub.

## 6. Задача следующего чата после получения TXT

До получения диагностики код не менять и новую APK не собирать.

После получения:
1. Разобрать TXT и определить первый реально отказавший участок цепочки.
2. Сверить именно этот участок с соответствующей реализацией F_ckCensor.
3. Проверить актуальный CELIKOM code на текущей ветке, не старые snapshots.
4. Исправить конкретную причину, добавить необходимую регрессию и пройти сборку.
5. Выдать следующую APK для обновления той же тестовой установки.

Не начинать новый широкий аудит, не возвращать старую архитектуру по догадке, не присылать диагностические APK ради счётчиков и не объявлять успех по одному зелёному CI.

## 7. Критерий успеха

Успех — альтернативный трек реально звучит в штатном Yandex player/decoder **внутри единственной тестовой установки на HONOR 50**, а grants не переносятся на другой TrackId. До этого момента результат считается непроверенным.

## 8. Что читать следующему чату

Сначала и обязательно:
1. Этот файл: `docs/android/NEXT-CHAT.md`.
2. `docs/android/A1-315-BETA112-FCK-FILEINFO-CIPHER-REQUEST-SCOPED-TRIAL-20261209.md`.
3. `docs/android/A1-299-COMPETITOR-LED-DEFECT-CLOSURE-PROTOCOL-20261207.md`.

A1-303 и документы A1-310–A1-314 — исторические материалы. Они не отменяют текущее решение BETA112 и не описывают второй тестовый экземпляр приложения.
