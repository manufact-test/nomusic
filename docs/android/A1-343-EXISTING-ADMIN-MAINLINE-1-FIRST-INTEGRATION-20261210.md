# A1-343 — существующая веб-админка: первый подтверждённый контракт MAINLINE-1

Дата: 10 декабря 2026  
Репозиторий: `manufact-test/nomusic`, ветка `experiment/android-a1-metrica-init-state-observer-arm13-20261112`  
Предшествующая проверка реального Android: [A1-342](A1-342-MAINLINE-1-COMPREHENSIVE-OWNER-TXT-RESULT-AND-RELEASE-CLEANUP-20261210.md)  
UI/test code checkpoint: `d363e708fe71234a5840976136fdbc4a5165b341`  
[Isolated PHP CI #48578383345 — SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/48578383345).

## Реально связанная существующая архитектура

Не создавать новую админку. Реально существуют:
- `server/src/Admin/AdminPanel.php`: owner/moderator/viewer, CSRF, private audio preview, moderation/approval, requests/reports, incidents, audit, billing (feature gated), support, promo; owner-only `/admin/native-identity` и `/admin/metadata`; owner/moderator `/admin/audio-gain`.
- `server/src/Admin/NativeIdentityService.php`: отдельно сохранённые `service_album_id` и `service_edition_id`, требует оба при изменении, разрешает оба null, проверяет exact original TrackId и audit before/after. Это **подтверждение metadata**; оно не обязательно для текущего MAINLINE-1 signed FileInfo route.
- `server/src/Admin/MetadataService.php`: исправление только title/artist label без изменения TrackId/audio/state.
- `server/src/Admin/AudioGainService.php`: per-replacement `gain_db`, optimistic guard, audit.
- `server/src/Admin/ModerationService.php`: ручное `approve/disable/reactivate`, 1 active replacement per TrackId, права подтверждаются, audit и version changes.
- `server/src/Repositories/PdoCatalogRepository.php::findActive`: exact `service='yandex'`, exact `service_track_id`, approved active, not disabled; returns version, gain, album and edition *if present*, local asset reference.
- `server/src/Application/ResolveService.php::resolve`: exact request TrackId → active catalogue and local storage/MIME → expires + signed audio URL, approval and access; response contains nullable `album_id`/`edition_id`, gain and version. `found=false` can mean missing approved active row, unsupported requested format, nonlocal storage or missing asset; owner diagnostic `NOT_FOUND` alone cannot distinguish these causes.
- `server/src/Application.php`: routes `/api/v1/resolve`, `/api/v1/audio/{id}`, `/api/v1/replacement-catalog`, `/api/v1/entitlement` and existing admin. AudioAccessService/EntitlementService guard session access as configured.
- Android `NativeFileInfoReplacementPolicy`: exact publisher TrackId + signed grant + MIME MP3 / Range validation, **does not require a nonempty native Album/Edition pair** for working FileInfo/DTO patch. Stage B original-source identity is read-only attribution, not patch eligibility.

## Actual bug fixed — admin copy contradicted audio runtime

Before:
- “Неполная — подмена запрещена”
- “Без обоих значений Android A1 оставляет оригинал.”

These are false for **MAINLINE-1 FileInfo path**. The latest owner TXT has `DTO_PATCH APPLIED` despite `ORIGINAL_SOURCE_JOIN=NOT_JOINED`, and the Android/Resolve source permits nullable native album/edition identity.

Fixed **only the admin displayed guidance**, without changing any backend or Android checks:
- “Неполная — уточните данные”
- “Для Android A1 FileInfo-путь проверяет точный Track ID и подписанный grant; эти поля дополнительно подтверждают альбом и издание.”

Exact inputs still require a valid complete pair **if owner elects to save identity**, and clearing them is allowed. No forged identity, no auto approval.

Changed `server/src/Admin/AdminPanel.php` in commit `efc83e45147a81bd4626b15946bdea359862d62e`, added regression to existing `server/tests/android-a1-native-identity.php` in `d363e708fe71234a5840976136fdbc4a5165b341`. Isolated PHP syntax tests, exact identity/resolve SQLite assertions and catalogue test in [CI #48578383345](https://github.com/manufact-test/nomusic/actions/runs/48578383345) all **PASS**.

## Release-priority next steps

1. **Do not launch a new APK.** Android audio and diagnostic baseline remain untouched.
2. Admin UI is now truthful about native identity; deployment of this UI was **not performed**. Next work should reconcile optional/native identity labels, what the owner sees for approved active versions, whether the actual catalogue has replacement rows for songs that returned `NOT_FOUND`, and safe visibility of Resolve/catalog status without raw tokens.
3. The current UI additionally states that an absolute duration mismatch of more than 1.5 s prevents replacement. This may refer to a different browser-extension policy; the signed Android `NativeFileInfoReplacementPolicy` does **not** make this comparison. Verify the cross-client product rule before changing the duration warning; do not make a blanket claim that every client ignores the threshold.
4. Keep billing/trial/entitlement in the **existing** services; no parallel owner or subscription system.

Safety: no production database accessed, no client APK rebuilt, no deployed website changes, no app audio changed. Everything is Git source + isolated CI proof.
