> **CURRENT EXECUTION UPDATE (2026-12-09):** The active owner trial is now BETA114, not BETA112/BETA113. The current source commit is `5ceb6cf1c4b820b2e8e0c52a2aaa33abf05333fc`; delivery run [48300664989](https://github.com/manufact-test/nomusic/actions/runs/48300664989) has a successful JVM job and an in-progress native ARM13 job at the last check. No BETA114 APK has been verified for download yet. See [A1-317](A1-317-BETA114-CURRENT-STATE-20261209.md) and [NEXT-CHAT.md](NEXT-CHAT.md) before acting. The BETA112/BETA113 details below are historical execution records; do not follow their old next-action sections.

> **CURRENT EXECUTION UPDATE (2026-12-09):** The BETA112 diagnostic has been received. The response-constructor hook registered but observed no FileInfo Response; BETA113 adds independent `OkHttpCall.parseResponse` and `Response.body()` fallback hooks. The current build and the only remaining step (HONOR 50 playback of BETA113) are recorded in [A1-316](A1-316-BETA113-DIAGNOSTIC-RESPONSE-BOUNDARY-FIX-20261209.md) and `NEXT-CHAT.md`. The protocol below remains the execution contract; BETA112-specific status is historical.


# A1-299 — CELIKOM Android A1: mandatory competitor-led execution contract

Date: 2026-12-09 — execution contract; current owner trial BETA114 (see A1-317)  
Repository: `manufact-test/nomusic`  
Branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`

## 0. Решение владельца и тестовая установка

Владелец согласовал реализацию и проверку F_ckCensor-style FileInfo Response + marker-key Cipher. Повторно спрашивать разрешение не нужно.

Все акустические проверки проводятся на **одной существующей тестовой установке CELIKOM / Yandex Music** на HONOR 50 (Android 13), с основным аккаунтом. BETA112 и следующие APK устанавливаются обновлением поверх этой же установки (`UPDATE_EXISTING`). Второй экземпляр Яндекс Музыки не создаётся и не используется.

«Штатный Yandex player/decoder» — это аудиотракт внутри той же тестовой установки, не второе «оригинальное» приложение. GitHub Draft Release — статус черновика загрузки APK, не отдельная версия приложения.

BETA112 — активный путь. Повторять согласование не требуется. GPL исходники F_ckCensor, бинарники, обфусцированные идентификаторы/дескрипторы и ключи подписи не копировать; поведение воспроизводить самостоятельно. Правовая оценка готового продукта не блокирует текущую инженерную проверку.

## 1. Активная цепочка

**реальный FileInfo request TrackId → точная корреляция request/response → CELIKOM signed MP3 grant для того же TrackId → структурная замена FileInfo DTO URL/codec/key/bitrate → marker-key-only Cipher pass-through → штатный Yandex player/decoder в той же тестовой установке.**

Старый Child → Factory → DataSource source-first route заморожен. Его publisher-semantic receipt не является условием BETA112.

## 2. BETA112 implementation state (historical baseline; current trial is BETA114)

Реализовано:
- наблюдение точного TrackId из реального FileInfo request;
- Retrofit Response constructor interception и корреляция request/response;
- структурное распознавание FileInfo DTO;
- URL/codec/marker-key/bitrate rewrite;
- CELIKOM signed MP3 grant для точного TrackId;
- Cipher pass-through только для marker-key instance;
- штатный Yandex player/decoder и original-response fallback;
- request-scoped grant cache с независимыми записями для TrackId;
- coalescing повторного запроса того же TrackId;
- защита от stale completion и owner-epoch mismatch;
- TTL, bounded cache, Stop/Start cleanup и освобождение waiters;
- отдельный FileInfo executor и синхронизированный owner access-token refresh.

BETA112 response path не использует старый общий single-slot warm grant или global latest-prefetch counter.

## 3. Проверки и APK

Workflow run `48279908885` завершился **SUCCESS** на source commit `4605bcf527cdbc141530ae1061151578cff25bcc`.

Пройдены JVM issuer/proxy suite (6 tests), Android module compile, существующая owner-подпись, XAPK/DEX prerequisites, Android 13 ARM64+ARMv7 boot и native 75-second gate. APK, provenance и checksum assets собраны и проверены.

APK: `CELIKOM-A1-BETA112-FCK-FILEINFO-CIPHER-HONOR50-20261209.apk`  
Размер: 71,839,724 bytes  
SHA-256: `ae310174bea4f78eb48121f68e99479236b1e647a4ce682c449111e9531f9475`

GitHub Draft Release:  
https://github.com/manufact-test/nomusic/releases/tag/untagged-392c8f5a13437febd18a

Прямая загрузка:  
https://github.com/manufact-test/nomusic/releases/download/untagged-392c8f5a13437febd18a/CELIKOM-A1-BETA112-FCK-FILEINFO-CIPHER-HONOR50-20261209.apk

GitHub Draft — только черновой статус доставки. Он не означает наличие второй или отдельной версии Яндекс Музыки.

**Акустический успех не подтверждён:** телефон ещё не проверен этой APK.

## 4. Следующий шаг

1. Обновить BETA112 поверх единственной существующей тестовой установки на HONOR 50 (`UPDATE_EXISTING`).
2. Запустить «Как в 2010-м» с начала, послушать 20–30 секунд и сообщить, исходный или альтернативный звук слышен.
3. Если подмены нет — передать один TXT диагностики напрямую в чат; не загружать его в GitHub.

До получения диагностики код не менять и новую APK не собирать.

После диагностики: определить первый отказавший участок, сверить именно его с F_ckCensor, проверить текущий CELIKOM code, исправить конкретную причину, добавить регрессию, собрать и проверить следующую APK. Не начинать новый широкий аудит и не возвращать старую архитектуру по догадке.

## 5. Критерий результата

Принимается только реально слышимая альтернативная песня в штатном Yandex player/decoder внутри единственной тестовой установки на HONOR 50, без переноса grant на другой TrackId. Зелёный CI сам по себе не является доказательством звука.

## 6. Исторические материалы

A1-303 и A1-310–A1-314 — история исследования предыдущих границ и попыток. Их старые формулировки про publisher receipt, старые checkpoints и прежние варианты установки не являются текущими инструкциями и не должны создавать второй тестовый экземпляр приложения.
