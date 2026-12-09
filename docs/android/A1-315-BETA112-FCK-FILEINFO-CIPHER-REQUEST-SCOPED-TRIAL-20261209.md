> **CURRENT STATUS UPDATE (2026-12-09):** This document records the BETA112 baseline. The BETA112 phone diagnostic has since been received and its exact response-boundary failure was addressed in BETA113. Current APK, diagnostic result, BETA113 code changes, CI status and next HONOR 50 test are documented in [A1-316](A1-316-BETA113-DIAGNOSTIC-RESPONSE-BOUNDARY-FIX-20261209.md) and `NEXT-CHAT.md`. Do not treat the BETA112 APK or its old "next action" section as current.


# A1-315 — BETA112 F_ckCensor FileInfo + Cipher request-scoped trial

Date: 2026-12-09  
Repository: `manufact-test/nomusic`  
Branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`  
BETA112 APK source commit: `4605bcf527cdbc141530ae1061151578cff25bcc`

## 1. Зафиксированное решение владельца

Владелец согласовал реализацию и проверку F_ckCensor-style FileInfo Response + marker-key Cipher в CELIKOM. Повторно спрашивать разрешение не нужно.

Эксперимент проводится на **одной существующей тестовой установке CELIKOM / Yandex Music** на HONOR 50 (Android 13), уже авторизованной основным аккаунтом. BETA112 обновляет эту же установку через `UPDATE_EXISTING`. Второй экземпляр Яндекс Музыки не устанавливается и для сравнения не используется.

Термин «штатный Yandex player/decoder» означает аудиотракт внутри этой же тестовой установки, а не отдельное «оригинальное» приложение. GitHub Draft Release — только статус черновика доставки APK.

Реализация самостоятельная: не копировать GPL исходники F_ckCensor, бинарники, обфусцированные идентификаторы/дескрипторы или ключи подписи. Правовая оценка готового продукта проводится после технического подтверждения и не блокирует текущую проверку.

## 2. Активная цепочка BETA112

1. Наблюдение реального Yandex FileInfo API request и точного числового TrackId.
2. Получение CELIKOM signed MP3 grant для этого TrackId и текущей owner session.
3. Корреляция успешного Retrofit FileInfo Response с исходным request TrackId.
4. Структурное распознавание FileInfo DTO, включая обфусцированные формы DTO.
5. Замена audio URL, codec, marker key и bitrate.
6. Пропуск MP3 bytes только для Cipher instance, инициализированного CELIKOM marker key.
7. Продолжение через штатный Yandex player/decoder в той же единственной тестовой установке.

Старый Child → Factory → DataSource source-first route заморожен и отключён для этого эксперимента. Его publisher-semantic receipt не является условием BETA112.

## 3. Request-scoped grant cache

Прежний BETA112 prefetch использовал общий `warmGrant`, `warmingId`, `warmingLatch` и глобальный `latestPrefetch`. Запрос TrackId B мог вытеснить pending-запрос TrackId A, из-за чего response boundary терял действующий grant для A.

Исправление находится в `FileInfoGrantCache.java` и подключено в `NativeOwnerControlPlane.java` / `ExitCallsiteWitness.java`.

Реализовано:
- независимый cache и pending request для каждого точного TrackId;
- одинаковые TrackId объединяются в один выполняющийся запрос;
- разные TrackId не вытесняют и не отменяют друг друга;
- completion принимается только для актуального pending token этого TrackId;
- устаревший completion не удаляет и не перезаписывает новый запрос;
- owner epoch привязан к каждой записи;
- Stop/Start очищает grants и освобождает ожидающих;
- TTL grant — 30 секунд; пределы — 64 grants и 32 pending requests;
- отдельный трёхпоточный FileInfo executor;
- синхронизированное обновление owner access token;
- response boundary ожидает до 3 секунд grant для точного TrackId, затем повторно проверяет signed grant и MP3 type.

Старый source-first warm-grant state отделён. BETA112 response lookup не читает общий warm grant или глобальное поколение prefetch.

## 4. Проверки и результат экспорта

Workflow run `48279908885` завершился **SUCCESS** на source commit `4605bcf527cdbc141530ae1061151578cff25bcc`.

Пройдены:
- FileInfo/Cipher preflight;
- JVM issuer/proxy contract — 6 тестов PASS, включая `FileInfoGrantCacheTest`;
- Android module compile;
- проверка прежней owner-подписи и XAPK/DEX prerequisites;
- Android 13 ARM64 + ARMv7 guest boot;
- no-suppression native ARM13 publisher-first 75-second gate;
- сборка APK, provenance, SHA256 и проверка состава delivery assets;
- очистка временных build artifacts и signing material.

APK:
`CELIKOM-A1-BETA112-FCK-FILEINFO-CIPHER-HONOR50-20261209.apk`

Размер: 71,839,724 bytes.  
SHA-256: `ae310174bea4f78eb48121f68e99479236b1e647a4ce682c449111e9531f9475`.

GitHub Draft Release:
https://github.com/manufact-test/nomusic/releases/tag/untagged-392c8f5a13437febd18a

Прямая загрузка APK:
https://github.com/manufact-test/nomusic/releases/download/untagged-392c8f5a13437febd18a/CELIKOM-A1-BETA112-FCK-FILEINFO-CIPHER-HONOR50-20261209.apk

В черновике находятся APK, `README-RU.txt`, `BUILD-PROVENANCE.json`, `SHA256SUMS.txt`. Использована прежняя owner-подпись.

**Акустический результат пока UNPROVEN.** CI не тестировал звук на HONOR 50 и не менял установленное приложение.

## 5. Проверка на HONOR 50 — единственная установка

1. Установить APK через `UPDATE_EXISTING` поверх существующей тестовой установки CELIKOM / Yandex Music.
2. Не устанавливать вторую копию Яндекс Музыки.
3. Не удалять приложение, не очищать данные, не выходить из основного аккаунта и не переавторизовываться.
4. Запустить «Как в 2010-м» с начала и послушать 20–30 секунд.
5. Сообщить, звучит исходный трек или альтернативный звук CELIKOM.

Если подмена не сработала, сохранить один TXT диагностики из этой же установки и отправить напрямую в чат. Не загружать TXT в GitHub.

## 6. Следующий инженерный шаг

До получения TXT диагностики код не менять и новую APK не собирать.

После получения:
- определить первый отказавший участок;
- сопоставить этот участок с соответствующей реализацией F_ckCensor;
- проверить актуальный CELIKOM code;
- исправить конкретную причину и добавить регрессию;
- пройти проверки и подготовить следующую APK для обновления той же установки.

Не возвращать старый source-first маршрут по догадке и не объявлять успех по зелёному CI.

## 7. Критерий завершения

Только реально слышимая альтернативная песня в штатном Yandex player/decoder внутри единственной тестовой установки на HONOR 50 подтверждает акустическую подмену. Дополнительно нужно убедиться, что grant не переносится на другой TrackId.
