> Актуальный порядок A1-285: новое разрешение для каждой приватной тестовой APK не запрашивать; CI и DRAFT выполнять автономно. Старые требования согласования ниже отменены; публичный релиз и изменение подписи по-прежнему запрещены.

# CELIKOM Android A1 №256 — передача следующему чату: сразу начать пункты №255, BETA87 уже проверена

**Дата:** 06.12.2026. **Рабочая ветка:** `experiment/android-a1-metrica-init-state-observer-arm13-20261112`, repo `manufact-test/nomusic`.
**Контрольный HEAD перед передачей:** `e6d3660fefccefdfcc7a2e9326f9b7c97cc51343`. Перед изменениями проверить фактический HEAD; документационный коммит №256 будет новее.
**Главный план неизменен:** [№204](A1-204-ONE-APK-120-BASE-170-REUSE-ROADMAP-20261204.md); [ограничения №229](A1-229-NEXT-CHAT-BETA76-SOURCE-FIRST-NO-SIGNING-20261204.md); [единый рабочий чек-лист №255](A1-255-PRE-ALT-OWNER-TRIAL-CHECKLIST-EXISTING-SOURCE-20261206.md); [реальная BETA87 диагностика №254](A1-254-BETA87-HONOR50-TARGET-ISSUER-NO-JOIN-STOP-UNFOUNDED-BETA88-20261206.md); [конкурент №248 ЗАКРЫТ](A1-248-COMPETITOR-IDENTITY-BRIDGE-BOUNDED-CHECKPOINT-20261206.md).

## САМОЕ ВАЖНОЕ: НЕМЕДЛЕННО НАЧАТЬ РАБОТУ

Владелец уже прислал и проверил **BETA87 HONOR 50 TXT** `CELIKOM-A1-Diagnostics-1796555852996.txt`. **НЕ ждать повторного TXT, никаких просьб «сначала установи и пришли диагностику».** Теперь задача — последовательно выполнять **пункты 1–7 №255**, а не перезапускать прежние гипотезы и гонять новые APK ради счётчиков.

**Первое техническое действие нового чата — пункт 1 №255: по текущим исходникам составить реальные условия и первый блокирующий guard ALT.** Проанализировать `SOURCE_FIRST_BATCH_READ_ONLY`, проверку semantic `trackId/albumId/editionId`, точный текущий source/queue/Period/generation, signed grant/файл, factory/admission/first-open. Отделить необходимые проверки выбранного воспроизведения и одобренного файла от потенциально избыточной метадаты. Затем **не останавливаться на отчёте**, а сразу выполнить №255.2 (current live object ↔ exactly one selected source ↔ approved local file) и №255.3 (где реально включить existing deferred selector).

## Уже доказано и ещё не доказано

- HONOR BETA87: `S01–S08=SAME_SELECTION`, source current creator/setter/Album Java reference/Child/Factory/Exo first open/read/renderer живы. `SESSION_1_WARM_AT_PREPARE=MPEG_READY`. `SIGNED_AUDIO_READY=ONE`.
- Глобально `ISSUER_ASYNC_CREATOR_BOUND=ONE`, но **selected** `SESSION_1_ID_PROVENANCE=ORIGINAL_CREATOR_KEY`, `ISSUER_VALUE_TARGET_ALLOWLISTED=NONE`. Независимый issuer-selected `TrackId + AlbumId + editionId` НЕ доказан. Не считать Java Album ref издательским AlbumId.
- `GRANT_ADMITTED`, `DECISION_ALTERNATE`, `DATASOURCE_ARMED`, `AUDIO_OPEN` и `AUDIO_READ` альтернативного аудио = `NONE`; `SOURCE_FIRST=NOT_CONNECTED`. Пока **нет акустически подтверждённой подмены**.
- `Native120SourceFirstAdapter` пока имеет заголовок `NOT installed in a hook`; это обязательно проверить. Рабочие компоненты `NativeDeferredDataSourceFactory`, `NativeProxyDataSourceFactory`, `NativeGrantContract`, `StageBAudioEvidence`, `NativeSourceBatchTrace`, `Native120Mode0Ir8ChildBridge`. Нужно понять реальную установку селектора, не объявлять её выполненной только по наличию класса.

## Как исполнять №255

1. **Аудит gate (код):** где именно стоит каждый запрет и какой из них первый реальный; различить original source identity, permission/owner asset и publisher semantic contract.
2. **Текущая цепочка:** сопоставить source, `CURRENT_MEDIAITEM_SOURCE`, `SLOT_B`, `PeriodID`, setter epoch, Child→Factory→nested DataSource с **ровно одним** разрешённым локальным файлом. Никаких названий песен/глобальных счётчиков как подмены identity.
3. **Встроить ранее созданные компоненты по правильному вызову:** проверить точный ABI, original Exo factory/current owner, первый DataSource.open; выбор ORIGINAL/ALT атомарный до первого чтения; без второго PCM-плеера.
4. **Grant и локальный файл:** check approved/signed, actual license/consent, SHA/length/MIME/expiry/ranges/seek; если без publisher semantic edition нельзя гарантировать однозначность файла — честный NO-GO. Backend `BETA_ALBUM/BETA_EDITION` — это локальные trial tokens, **не** issuer IDs.
5. **Только при доказанной безопасной идентичности и правах** оценить ограниченную owner-only пробу для одной selected source generation. Не снимать все guards и не менять права/DRM; решать, можно ли заменить только избыточные ID guards более сильными проверенными связями.
6. Negative regressions: prefetch/другая edition/Next/Prev/seek/stale setter/Period/EOF/non-mixing/fallback.
7. Только после реальной технической правки и CI собрать **одну** приватную APK на #120/HOST0 с существующим постоянным signer для HONOR 50; проверить **реальные ALT open/read и услышанный звук**. Если пока не достигнут пункт 4 — не тратить APK на новую диагностику.

## Запреты и границы

Никаких новых подписей/host, #170 APK, повторного сканирования ChromaSync или общих DEX, `main`/Windows/backend/OTA/stable, фальшивых издательских ID или «успешной музыки» по зелёному CI. `SOURCE_FIRST_BATCH_READ_ONLY=true` до доказанного ограниченного допуска. Главный план №204 не редактировать.

**Статус передачи:** №255 и этот handoff только документы. В текущем чате **не сделаны** новые source code changes, тесты, CI или BETA88. Следующий чат **начинает разработку сразу с проверки актуального HEAD и чтения источников пункта №255.1**; двигаться по списку без постоянных промежуточных докладов и без ожидания нового owner TXT.
