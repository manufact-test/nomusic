# CELIKOM A1-526 — 100.18 / 24025646: signed private owner approval; NO PUBLIC DEPLOY

**Дата:** 24.12.2026. **Разработка:** только `main`. **Protected approval:** только `feature/android-main-update-center-20261220`. **Публичная Stable:** CELIKOM **100.17 / 24025645**, подписанная 100.18 **ещё НЕ опубликована и НЕ установлена на HONOR 50**.

## Цель и подтверждённая причина

Свежий HONOR 50 диагностический TXT `CELIKOM-A1-Diagnostics-1798109484051.txt` дал `WINDOW_BUILD_VERSION=V24025645` и подтвердил A1-522 parent Source fix: `CHILD_BIRTH_STORED_DISTINCT_SOURCE_PARENT_EXACT_CONTEXT`. Но полный ID-B/current song не доказан, 0 exact complete в 100.17. У текущего read-only ID-B контроллера остаётся отказ `ORIGINAL_CHILD_FACTORY_NOT_UNIQUE_IN_NESTED_FACTORY`.

A1-525 — строго диагностический read-only код без изменения прежнего predicate `NativeExoFactoryProductWitness.uniquelyReferencesOriginalChildFactory`: категории строгой ссылки Nested↔Child включают класс/загрузчик, `CC2$a` typed field, количество полей, `==` и null. Событие `A1_525_IDB_FACTORY_FIELD_PROBE.reason` экспортирует только короткий суффикс, чтобы `safeDiagnosticToken()` не обрезал 64-символьным лимитом полезный ответ. JVM/Python regression, source check и prebuild успешно пройдены. Никаких audio, ID-A, status/CTA/admin/FileInfo strict join и first-install изменений.

## Единственный финальный подписанный кандидат

- Candidate versionName `100.18`, versionCode `24025646`, package `pro.celikom.yandex.nativeclonelab`, update `UPDATE_EXISTING`, owner signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- **Source commit:** `34eb4008fff9ac29374d060dc1309e03f660e3b7`. Signed owner build [51571808859](https://github.com/manufact-test/nomusic/actions/runs/51571808859) attempt 1, both jobs SUCCESS.
- **APK file:** `CELIKOM-A1-497-24025646-UPDATE-CENTER-OWNER-CANDIDATE.apk`. **APK SHA-256:** `08009250c902a5047e4bf6cc50a2fc16a7ecd5b1825a683c88e16685ab58363b`.
- Build artifact ID `17761234298`; artifact name `celikom-a1-497-24025646-update-center-owner-test-private`; ZIP size `52,691,714` bytes; ZIP digest `2afc9d7d4091510435b2dc67f9550339707942aad3de8d47d7eb9cdbb67c7a68`.
- Independent verify [51573171157](https://github.com/manufact-test/nomusic/actions/runs/51573171157) SUCCESS: artifact ID `17762439103`; name `celikom-a1-497-24025646-exact-unpublished-ota-metadata`; ZIP size `464`; ZIP digest `147a79bd3f130d8ceae4551647a9343a8a825d0004787a59161d843f18f43c82`. Actual APK size must be derived from exact build provenance/verified manifest, NOT ZIP size.
- Isolated Floki CI [51573307362](https://github.com/manufact-test/nomusic/actions/runs/51573307362) SUCCESS: `A1_497_PRIVATE_SPOOL_READY 24025646 08009250c902a5047e4bf6cc50a2fc16a7ecd5b1825a683c88e16685ab58363b`. This is not root receipt or public release.
- **Do not promote** initial build [51571202721](https://github.com/manufact-test/nomusic/actions/runs/51571202721) from `3f2b4383b2a2988e4d9ad6ccf6d005c188037462`, signed but bad truncated diagnostic export. Only final source/run above.

## Protected owner approval

Exact promotion request on protected branch commit `ca24e8ac0ac802c6fbe9f91d11c28a95d0370ca1`:
```json
{"schema":2,"channel":"stable","version_code":24025646,
 "sha256":"08009250c902a5047e4bf6cc50a2fc16a7ecd5b1825a683c88e16685ab58363b",
 "source_run":51571808859,"source_commit":"34eb4008fff9ac29374d060dc1309e03f660e3b7",
 "baseline_version_code":24025630,
 "baseline_source_commit":"8b5f42e511df79c76ae6a33ea94d54d17fd93b5b",
 "ota_test_after_promotion":true,"publish":true}
```
Protected run [51573464874](https://github.com/manufact-test/nomusic/actions/runs/51573464874) must verify preflight SUCCESS and then WAIT FOR OWNER. Only user action: **Review deployments → Approve and deploy** in environment `android-stable-production`, then write `нажал`. Before approval no public change or editing `.github/release/android-a1-customer-stable.json`.

## After owner approves

Verify protected run both jobs SUCCESS and `main:.github/release/android-a1-customer-stable.json` pinned `approved.version_code=24025646`, exact sha/source_run=51571808859, owner_accepted true. Use strict one-time root publisher from [A1-497 standard procedure](CELIKOM-A1-497-STANDARD-ANDROID-RELEASE-PROCEDURE.md) and prior working 100.17 script `.github/deploy/floki-maintenance-request.sh` from commit `3ddd4a29e78ccd0c00f84f69f58fa3c9711087d8`, substitute **all** exact build/verify/approval commit/artifact IDs, sizes/digests and SHA; no arbitrary SSH or guessed artifact size. Verify signed owner/private receipts, independent GitHub deployment approval, public immutable APK, generic stable APK, stable manifest via HTTPS, root timer active. Immediately clean temporary maintenance to no-op and verify separate cleanup SUCCESS.

After publication, owner upgrades existing HONOR 50 only in CELIKOM → Обновления → Скачать и установить. Collect fresh TXT from 10–15 «Моя волна» selections, prove `A1_525_IDB_FACTORY_FIELD_PROBE.reason` and full exact ID-B selected/current `Period→MediaItem`, public ID/title/artist/album; check no adjacent prefetch. Any future fixes read-only only until separate owner authorization for admin integration. **Never change ID-A, statuses/buttons/CTA, FileInfo strict join, audio MAIN/GOLD, Windows, server/admin/API, A1-514.**
