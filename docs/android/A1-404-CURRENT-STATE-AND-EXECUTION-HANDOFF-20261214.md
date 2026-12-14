# CELIKOM Android A1-404 — current state and execution handoff

Дата: 14.12.2026  
Статус: runtime fix implemented; Java/Python/ARM13/x64 technical gates PASS; Node + owner APK build gate pending; HONOR 50 owner acceptance OPEN.

## 1. Контрольные точки

- Repository: `manufact-test/nomusic`.
- Branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`.
- Runtime fix commit: `3b6590ac5693984e2ad8bf1c4ded2ee7cfded0be`.
- A1-392/393/397 + account UI contract update: `30e63d6a9d7df88eb62c533855c49593715f3c5f`.
- Static contract escaped-source fix: `2b427dc2e2e6dfe8691570ed53df95c22975c1f7`.
- Source HEAD before this handoff/build-trigger commit: `7a0c5fb3d7e204a899cc1d09a563fcafc02d7363`.
- A1-402 APK source commit: `6d7b68a121d858a32e0c8ddf81127d3d643f8c1e`.
- Runtime base before A1-404: `43b6bd2f0ddfb1b837e4924aa3833e3dfffea8ae`.
- Frozen audio baseline: `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261` — FROZEN.
- Package: `pro.celikom.yandex.nativeclonelab`.
- Persistent owner certificate SHA-256: `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.

## 2. Что исправлено

- Refreshing label теперь показывает checking, не старый NONE/PENDING/APPROVED.
- WebPanel получает `versionStatusRefreshing`; effective status синхронизирует label, duplicate panels и обе CTA.
- Owner epoch change очищает старые Publisher Track ID, signed-grant proof, обычный presence status/failure и refreshing.
- Presence begin/result/failure/signed-grant callbacks атомарно проверяют snapshot + expected ownerEpoch.
- MediaSession → revision → Publisher Track ID correlation и единый NativeCurrentSong source сохранены.
- Production runtime затронул только `NativeCurrentSong.java` и `NativeCelikomWebPanel.java`.
- Нет polling, нового observer, permissions, network requests, нового current-song source или изменений audio path.

## 3. Диагностика

Использован файл `CELIKOM-A1-Diagnostics-1797234297133.txt`; SHA-256 подтверждён: `d856a42820d207e0b505268f507d5b8dc4ac7c5a93db1233b2ac726311bbdc5c`.

Существующий diagnostic exporter изучен. Он не содержит полного event-level correlation между presence request/result и UI payload. Но source bug и ownerEpoch race подтверждены непосредственно кодом, а их инварианты покрыты тестами. Поэтому промежуточная Diagnostic APK не собиралась: она не дала бы нужного доказательства для уже установленной причины и добавила бы лишний owner loop. Если на A1-404 останется mismatch, добавить только целевую privacy-safe correlation.

## 4. CI результаты

- Java NativeCurrentSong: 206 PASS.
- A1-392: 7/7; A1-393: 8/8; A1-397: 7/7.
- Paired ARM13: 25/25 resumed observations, stable=true, stage_a=PASS.
- Clone-alone ARM13: 25/25 observations and 25/25 resumed observations, stable=true. Diagnostic-only verdict ожидаем, publisher app намеренно отсутствует.
- Full x64 private module compile: PASS, private class targets included.
- A1 #170 read-only module compile: PASS.
- Isolated account/diagnostic UI static contract: PASS.
- Node embedded WebPanel renderer: PASS in owner build attempt 49251828852; owner packaging was blocked afterward by the stale A1-396 output-version assertion.

Runs:
- Paired ARM13 + JVM/Python: https://github.com/manufact-test/nomusic/actions/runs/49247031621
- Clone-alone ARM13 successful retry, attempt 2: https://github.com/manufact-test/nomusic/actions/runs/49246442721
- Full x64 private module compile: https://github.com/manufact-test/nomusic/actions/runs/49246442735
- A1 #170 read-only module compile: https://github.com/manufact-test/nomusic/actions/runs/49246442867
- Isolated account/diagnostic UI contract: https://github.com/manufact-test/nomusic/actions/runs/49246840826

Node embedded WebPanel test PASS in owner build attempt 49251828852. That attempt stopped before packaging because retained A1-396 static contract still expected owner output version 402. The contract is now updated to A1-404 (version, marker, APK filename, acceptance-plan path); Passport/AccountManager runtime assertions were not changed. No APK or Draft was created. The existing owner build-only workflow will be rerun by the next [build-only-a1-404] commit.

## 5. Финальная сборка — следующий шаг

Use existing `.github/workflows/android-a1-388-owner-build-only.yml` with commit message marker `[build-only-a1-404]`.

That workflow:
1. Builds the module.
2. Runs Java, Node and Python regressions.
3. Verifies the pinned private XAPK.
4. Packages exactly one signed A1-404 owner-test APK.
5. Checks package, persistent owner signer, UPDATE_EXISTING, ABI and source provenance.
6. Downloads the release asset back and verifies SHA-256.
7. Creates only a private unpublished Draft.

Expected APK filename: `CELIKOM-A1-404-CURRENT-SONG-UI-HONOR50-20261214.apk`.

Do not claim APK ready until the owner build workflow completes successfully. Do not publish a product release.

## 6. HONOR 50 owner acceptance

Use `A1-404-HONOR50-UI-ACCEPTANCE-PLAN-RU-20261214.txt`.

Install only as UPDATE_EXISTING over the current CELIKOM; do not uninstall, clear data or logout. Test refreshing label/CTA/duplicate behavior, A→B→A, Wave, 12+ switches, panel reopen, background resume and full restart.

Owner acceptance remains OPEN until the owner reports real PASS on HONOR 50. CI PASS is not phone acceptance.

## 7. Scope guard

A separate historical P0 Android account-access prompt remains open in the project documentation. It is explicitly outside this A1-404 current-song UI request. Do not investigate or modify Passport/AccountManager, account ownership, Firebase/NAV17, system grants or permissions here. No account prompt code was changed.

Do not modify MAINLINE-1/frozen audio, Cipher/decoder/AudioTrack, Start/Stop/Restore, backend, package/signing identity or unrelated UI.


### Owner build attempt 1

- Workflow run: https://github.com/manufact-test/nomusic/actions/runs/49251828852
- Gradle module build: PASS.
- Java current-song tests: PASS.
- Node embedded WebPanel current-song status/CTA renderer: PASS.
- A1-392 and A1-393: PASS.
- Stop reason: retained A1-396 test expected `CELIKOM_A1_BUILD_OUTPUT_VERSION: '402'`, while the owner workflow correctly targets A1-404. This was a stale packaging-contract assertion, not a Passport/AccountManager runtime failure.
- Fixed only the static owner-delivery assertions in `test_a1_396_upper_level_song_identity_promo_passport.py`: version 404, marker, APK filename and acceptance-plan filename. Passport packaging tests and runtime code were left unchanged.
- APK packaging and Draft creation were not reached. No APK or release was created by this failed attempt.
