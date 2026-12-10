# CELIKOM Android A1 — A1-341: короткий путь к одной диагностической APK

Дата: 10 декабря 2026  
Репозиторий: `manufact-test/nomusic`  
Ветка: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`  
Последний кодовый checkpoint / инициатор owner-export: `9e691b709e37772e0f91a13342847a021f918029`  
Owner-accepted audio baseline: `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261`  
Основной регламент: `CELIKOM-A1-OPERATING-RULES-AND-ROADMAP-20261210.md`.

## Почему переключились с глубокой статики

Владелец подтвердил ручной PASS подборки 10–20 песен, включая «Ау» и «Метамфетамир», вместе с pause/resume, seek, next/previous. До запуска около недели; больше не тратить чаты на бесконечные вложенные графы без практического результата. Отдельная статическая карта A1-340 сохранена, но нерешённые opaque interface / exact DTO→Cipher identity не являются основанием менять рабочий путь или заставлять заново гонять весь альбом.

Цикл: **один комплексный read-only APK → один короткий owner TXT → подтверждённая cleanup-классификация → очистка только доказанно мёртвого → существующая веб-админка**.

## Реально сделано

1. `NativeSourceBatchTrace.java`: добавлены чистые read-only `classifyExactIssuerForCurrentOriginalSource` (включая distinct `CURRENT_SETTER_WRAPPER_TOKEN_NOT_ALBUM`) и `classifyCurrentSourceIssuerRelation`. Не меняют `Frame`, `identified`, grant или выбранный source.
2. `StageBAudioEvidence.java`: добавлены `classifyConfirmedOriginalFileInfoJoinReason` и `classifyConfirmedFileInfoCurrentSourceId`. Проверки creator key, issuer ticket freshness, weak refs, точного Track+Album, source link и current setter дают конечные reason codes, без raw TrackId.
3. `ExitCallsiteWitness.java`: только на **eligible + request-matched FileInfo response** после прежнего `onConfirmedOriginalFileInfoResponse` добавлены `ORIGINAL_SOURCE_ID_RELATION` и `ORIGINAL_SOURCE_JOIN_REASON` через существующий bounded `emitFileInfoCorrelation`. Эти результаты **не участвуют в DTO patch gate**; grant, patch, Cipher, codec, AudioTrack и воспроизведение не изменены.
4. `NativeSourceBatchTraceTest.java`: проверены exact issuer relation, чужой response ID, wrapper-token vs real Album и отсутствие изменения trace при чтении diagnosis.
5. CI: первый export run [#48571034125](https://github.com/manufact-test/nomusic/actions/runs/48571034125) упал на устаревшей границе отдельного теста приватной доставки: его extraction включал следующую static-only job и ложно находил `--clobber`. Исправлен только test boundary в `ci/test_owner_phone_diagnostic_artifact.py`; все security assertions сохранены.
6. Повторный export run [#48571206740](https://github.com/manufact-test/nomusic/actions/runs/48571206740) инициирован. **JVM job SUCCESS**, native ARM13 и private draft/owner signer на момент этой записи ещё НЕ подтверждены. Не выдавать APK как готовую до полного CI PASS, SHA, signer и GitHub draft receipt.

## Правила owner-проверки

- Только UPDATE_EXISTING, тот же signer на HONOR 50 / Android 13. Без uninstall, reset данных, замены VPN, сети, второго Yandex Music или публикации.
- **Только одна короткая сессия:** известный CELIKOM-трек (например «Ау») → play → pause/resume → одна перемотка → Next/Previous при необходимости → один TXT export. Не повторять весь альбом.
- Проверять `ORIGINAL_SOURCE_ID_RELATION`, `ORIGINAL_SOURCE_JOIN_REASON`, `FILEINFO_GRANT`, `DTO_PATCH`, общий playback/control/export summary и dropped/write-fail. `NOT_JOINED` не является patch blocker; прежний `DTO_PATCH=0` объяснялся Resolve NOT_FOUND/no grant.
- Сохранить owner TXT и доказать, что новые read-only события ничего не сломали.

## После owner TXT — не затягивать

- Сохранить активную цепочку FileInfo/grant/DTO/Cipher/Exo/Codec/AudioTrack.
- Три staged-excluded класса `NativePcmProbe`, `NativeProductionFactoryProxyGate`, `NativeSourceInstanceFence` уже отсутствуют в APK, но `retire_proof=false`: исходники/тесты физически не удалять до доказанной безопасности.
- Для cleanup нужна короткая матрица: ACTIVE_REQUIRED / ACTIVE_SUPPORT / OBSERVABILITY / LEGACY_CANDIDATE / UNUSED_PROVEN. Удалять только `UNUSED_PROVEN` с тестами/CI.
- Затем приступить к `server/src/Admin/AdminPanel.php`. Это существующая админка, не Android NativeOwnerControlPlane. Не создавать дубль системы entitlement.

Ни публикации, ни аудиомодификаций, ни установки в рамках A1-341 не выполнялось.
