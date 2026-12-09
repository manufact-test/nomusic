> **CURRENT EXECUTION UPDATE (2026-12-09):** The active owner trial is BETA115, built from source commit `9816d011a96d50e5e4c74033c79a0b2e78080f9f`; delivery run [48310207363](https://github.com/manufact-test/nomusic/actions/runs/48310207363) completed SUCCESS and the verified owner APK is in an unpublished Draft Release. The owner-phone result and diagnostic TXT are still pending. Current instructions: [A1-318](A1-318-BETA115-FCK-FILEINFO-CIPHER-OWNER-TRIAL-20261209.md) and [NEXT-CHAT.md](NEXT-CHAT.md). BETA112–BETA114 implementation and failure details below are historical evidence, not current next steps.


# A1-299 — CELIKOM Android A1: mandatory competitor-led execution contract

Date: 2026-12-09 — execution contract; current owner trial BETA115 (see A1-318)  
Repository: `manufact-test/nomusic`  
Branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`

## 0. Решение владельца и тестовая установка

Владелец согласовал реализацию и проверку F_ckCensor-style FileInfo Response + marker-key Cipher. Повторно спрашивать разрешение не нужно.

Все акустические проверки проводятся на **одной существующей тестовой установке CELIKOM / Yandex Music** на HONOR 50 (Android 13), с основным аккаунтом. BETA112 и следующие APK устанавливаются обновлением поверх этой же установки (`UPDATE_EXISTING`). Второй экземпляр Яндекс Музыки не создаётся и не используется.

«Штатный Yandex player/decoder» — это аудиотракт внутри той же тестовой установки, не второе «оригинальное» приложение. GitHub Draft Release — статус черновика загрузки APK, не отдельная версия приложения.

BETA115 — текущая owner trial-сборка. Согласованный эксперимент FileInfo Response + marker-key Cipher активен; актуальная доставка и ожидающая телефонная проверка описаны в A1-318. Повторять согласование не требуется. GPL исходники F_ckCensor, бинарники, обфусцированные идентификаторы/дескрипторы и ключи подписи не копировать; поведение воспроизводить самостоятельно. Правовая оценка готового продукта не блокирует текущую инженерную проверку.

## 1. Активная цепочка

**реальный FileInfo request TrackId → точная корреляция request/response → CELIKOM signed MP3 grant для того же TrackId → структурная замена FileInfo DTO URL/codec/key/bitrate → marker-key-only Cipher pass-through → штатный Yandex player/decoder в той же тестовой установке.**

Старый Child → Factory → DataSource source-first route заморожен. Его publisher-semantic receipt не является условием BETA112.

## 2. BETA112 implementation state (historical baseline; current trial is BETA115)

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

## 4. Следующий шаг — текущий BETA115 owner test

1. Владелец обновляет BETA115 поверх единственной существующей тестовой установки на HONOR 50 (`UPDATE_EXISTING`); не удалять приложение и не очищать данные.
2. Запускает «Как в 2010-м» с начала и слушает 20–30 секунд.
3. Сообщает, исходный или альтернативный звук слышен. Если подмены нет — экспортирует один TXT из этой же установки и отправляет напрямую в чат; не загружать TXT в GitHub.

**До получения и разбора TXT код не менять, новый workflow не запускать и следующую APK не собирать.**

После получения TXT: определить первый доказанный отказавший участок, сверить именно его с соответствующей границей F_ckCensor и живым CELIKOM кодом, внести минимальное исправление и регрессию, затем собрать и проверить следующую APK. Не начинать широкий аудит и не возвращать старую архитектуру по догадке.

## 5. Критерий результата

Принимается только реально слышимая альтернативная песня в штатном Yandex player/decoder внутри единственной тестовой установки на HONOR 50, без переноса grant на другой TrackId. Зелёный CI сам по себе не является доказательством звука.

## 6. Исторические материалы

A1-303 и A1-310–A1-314 — история исследования предыдущих границ и попыток. Их старые формулировки про publisher receipt, старые checkpoints и прежние варианты установки не являются текущими инструкциями и не должны создавать второй тестовый экземпляр приложения.
