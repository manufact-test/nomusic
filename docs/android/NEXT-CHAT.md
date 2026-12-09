# CELIKOM Android A1 — NEXT CHAT / CURRENT HANDOFF

**Актуально: 9 декабря 2026. BETA119 диагностика получена и разобрана. Найден конкретный response-boundary дефект; BETA120 targeted fix уже в ветке. JVM-проверки BETA120 прошли; disposable native ARM13 gate ещё выполняется. BETA120 APK пока НЕ собрана/НЕ передана владельцу.**

Repository: manufact-test/nomusic  
Branch: experiment/android-a1-metrica-init-state-observer-arm13-20261112

## 1. Текущая точка

- Последний подтверждённый акустический результат отсутствует: ни BETA119, ни предыдущие APK не доказали реальную подмену звука.
- BETA119 code/build checkpoint: `743a5c1132b2f3bdfbd5a7f837398456eaf733c6`.
- BETA119 TXT получен: `CELIKOM-A1-Diagnostics-1796832429570.txt`, полностью прочитан (214,015 bytes; 2,624 lines). Повторно его не просить.
- BETA119 diagnostic root cause и BETA120 fix: [A1-324](A1-324-BETA119-RESPONSE-DIAGNOSTIC-ROOTCAUSE-BETA120-FIX-20261209.md).
- BETA119 historical owner handoff: [A1-322](A1-322-BETA119-HONOR50-OWNER-TRIAL-NEXT-DIAGNOSTIC-20261209.md).
- BETA117 historical diagnostic: [A1-320](A1-320-BETA117-HONOR50-DIAGNOSTIC-FILEINFO-GRANT-CACHE-20261209.md).

## 2. BETA119 — что доказала диагностика

- Retrofit Response constructor hook зарегистрирован и наблюдает реальные HTTP 2xx.
- Для части ответов body class = `MusicBackendResponse`, форма распознана как `FILEINFO_SHAPE`, request/response TrackId совпадает. Значит, FileInfo response path реально достигается.
- Response-time grant lookup выдавал `NO_PENDING → CACHE_MISS`; в другом случае pending найден, ожидание завершилось, но Resolve дал `NOT_FOUND`, после чего снова cache miss.
- Позднее несколько Resolve завершились успешно, grant прошёл signed grant и Range validation, FileInfoGrantCache принял completion. Но эти completion не дали response-time cache hit на уже обработанном ответе.
- DTO replacement count = 0; Cipher marker-key passthrough = 0.
- `NO_CURRENT_SOURCE` — не причина отказа DTO patch: это read-only source join, после которого eligible response всё равно идёт к grant lookup.
- Parse Response и Response Body getter hooks не зарегистрированы, но это не первый отказавший участок: Response constructor hook уже наблюдает eligible FileInfo-shaped Response.

## 3. Найденная ошибка и BETA120 fix

В BETA119 `grantForFileInfoResponse()` при отсутствии pending-запроса возвращал `null`. Новый Resolve запускался только после возврата — в `processFckFileInfoResponse()`. Поэтому он мог прогреть кэш лишь для следующего Response, но не для текущего DTO.

BETA120 меняет только этот порядок:

- При cache miss и отсутствии pending запускается signed Resolve для точного TrackId текущего Response.
- Метод повторно получает pending и ждёт до 3 секунд только на фоне.
- Android main thread никогда не блокируется.
- После ожидания кэш перечитывается для того же TrackId.
- Поздний prefetch после отказа от текущего DTO удалён.
- Если Resolve не найден, grant невалиден, Range не подтверждён или ожидание не завершилось — исходный DTO остаётся нетронутым.

Это самостоятельная реализация CELIKOM на основе собственного signed Resolve. GPL-код/бинарники/обфусцированные идентификаторы F_ckCensor не копировались.

**Cipher, старый Child → Factory → DataSource маршрут и source-first admission gates не менялись.**

## 4. BETA120 code/CI state

- BETA120 marker: `A1_BETA120_FCK_FILEINFO_RESPONSE_PREFETCH_WAIT_20261209`.
- Owner README: `android/native-yandex-hooklab/device-host0-trial/README-RU.txt`.
- Main workflow run: [48358786906](https://github.com/manufact-test/nomusic/actions/runs/48358786906).
  - JVM issuer/response/cache/DTO/owner-export contract job: **SUCCESS**.
  - Disposable native ARM13 job: **IN PROGRESS** at last check.
- Renderer observer JVM workflow: [48358584007](https://github.com/manufact-test/nomusic/actions/runs/48358584007) — **SUCCESS**.
- BETA120 APK ещё не экспортирована. Не объявлять её готовой до завершения ARM13 и проверки APK/provenance/SHA-256.

BETA119 historical APK remains available:
- [Download BETA119](https://github.com/manufact-test/nomusic/releases/download/untagged-ef5d37a66e9c303d908b/CELIKOM-A1-BETA119-FCK-FILEINFO-PREFETCH-REPLAY-HONOR50-20261209.apk)
- SHA-256: `004ffac51e73254d1921b4991e8f1974369815c7bb85e9b633f7b35b0ce8f5`.
- Its Draft Release must remain unpublished.

## 5. Immediate next action

1. Check completion of ARM13 job in run 48358786906.
2. If all required gates pass, export BETA120 through the existing owner-only workflow. Verify exact APK name, build provenance and SHA-256. Keep GitHub Draft Release unpublished.
3. Give owner the APK for `UPDATE_EXISTING` on the one existing HONOR 50 (Android 13) installation.
4. Do not uninstall, clear data, sign out, create another Yandex Music installation or request another account.
5. After owner playback, read the new BETA120 TXT completely. First inspect response-side prefetch, pending wait, response cache hit/miss, then DTO replacement count.
6. Only after an actual DTO replacement is observed proceed to Cipher marker-key passthrough.
7. Acceptance is audible alternate audio on HONOR 50. Green CI, hook registration, Resolve approval or cache completion are not acceptance.

## 6. Required reading

1. This file: `docs/android/NEXT-CHAT.md`.
2. [A1-324 — BETA119 response root cause and BETA120 fix](A1-324-BETA119-RESPONSE-DIAGNOSTIC-ROOTCAUSE-BETA120-FIX-20261209.md).
3. [A1-322 — BETA119 owner trial](A1-322-BETA119-HONOR50-OWNER-TRIAL-NEXT-DIAGNOSTIC-20261209.md).
4. [A1-320 — BETA117 diagnostic](A1-320-BETA117-HONOR50-DIAGNOSTIC-FILEINFO-GRANT-CACHE-20261209.md).
5. [A1-299 — competitor-led defect closure protocol](A1-299-COMPETITOR-LED-DEFECT-CLOSURE-PROTOCOL-20261207.md).
6. [A1-312 — F_ckCensor response loader/correlation handoff](A1-312-FCKCENSOR-RESPONSE-LOADER-CORRELATION-HANDOFF-20261208.md).
7. [A1-310 — F_ckCensor FileInfo response-boundary compatibility](A1-310-FCKCENSOR-FILEINFO-RESPONSE-BOUNDARY-COMPATIBILITY-20261208.md).
8. [BETA120 device README](../../android/native-yandex-hooklab/device-host0-trial/README-RU.txt).

Do not restart the project, do not roll back, and do not ask for the BETA119 diagnostic again.
