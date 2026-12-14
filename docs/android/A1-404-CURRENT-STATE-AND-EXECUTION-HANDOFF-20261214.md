# CELIKOM Android A1-404 — current state and execution handoff

Дата: 14.12.2026  
Статус: A1-404 runtime fix и технические gates PASS; подписанная APK выдана; owner retest PARTIAL / NOT ACCEPTED из-за задержки статуса native songs; A1-405 follow-up подготовлен.

## 1. Контрольные точки

- Repository: `manufact-test/nomusic`.
- Branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`.
- Runtime fix commit: `3b6590ac5693984e2ad8bf1c4ded2ee7cfded0be`.
- A1-392/393/397 + account UI contract update: `30e63d6a9d7df88eb62c533855c49593715f3c5f`.
- Static contract escaped-source fix: `2b427dc2e2e6dfe8691570ed53df95c22975c1f7`.
- APK source commit: `18b398f991f1c45063c3a344f60556b51e70ed81`.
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
- Node embedded WebPanel renderer: PASS in owner build attempt 49252609069. The first owner attempt 49251828852 had stopped on a stale A1-396 output-version assertion; that static test contract was updated to 404 without changing Passport/AccountManager runtime code.

Runs:
- Paired ARM13 + JVM/Python: https://github.com/manufact-test/nomusic/actions/runs/49247031621
- Clone-alone ARM13 successful retry, attempt 2: https://github.com/manufact-test/nomusic/actions/runs/49246442721
- Full x64 private module compile: https://github.com/manufact-test/nomusic/actions/runs/49246442735
- A1 #170 read-only module compile: https://github.com/manufact-test/nomusic/actions/runs/49246442867
- Isolated account/diagnostic UI contract: https://github.com/manufact-test/nomusic/actions/runs/49246840826

Owner build attempt 1 (49251828852) passed Node but stopped before packaging on a stale A1-396 static expectation for output version 402. The test contract was corrected to A1-404 only; Passport/AccountManager runtime assertions and code were untouched. Owner build attempt 2 (49252609069) completed SUCCESS and produced the final APK described below.

## 5. Финальная APK — готова

- File: `CELIKOM-A1-404-CURRENT-SONG-UI-HONOR50-20261214.apk`
- Direct download: https://github.com/manufact-test/nomusic/releases/download/untagged-11c07f457e0985ef0d92/CELIKOM-A1-404-CURRENT-SONG-UI-HONOR50-20261214.apk
- SHA-256: `b6766b76f079fa68dbc2b817477d99d6a509b4d2750c85ed78cdcb317aae7f11`
- Size: 71,978,988 bytes.
- Package: `pro.celikom.yandex.nativeclonelab`.
- Version code: `24025542`.
- Install mode: `UPDATE_EXISTING`.
- Persistent owner signer: `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- APK source commit: `18b398f991f1c45063c3a344f60556b51e70ed81`.
- Owner build run: https://github.com/manufact-test/nomusic/actions/runs/49252609069
- Draft release: https://github.com/manufact-test/nomusic/releases/tag/untagged-11c07f457e0985ef0d92
- Provenance: https://github.com/manufact-test/nomusic/releases/download/untagged-11c07f457e0985ef0d92/BUILD-PROVENANCE.json
- SHA256SUMS: https://github.com/manufact-test/nomusic/releases/download/untagged-11c07f457e0985ef0d92/SHA256SUMS.txt
- Russian acceptance instructions attached to release: https://github.com/manufact-test/nomusic/releases/download/untagged-11c07f457e0985ef0d92/README-A1-404-RU.txt

Checks passed: exactly one APK (`output_count=1`, `single_apk_structural=true`); 16 native libraries and 16 source splits; all signed loader ABIs page-aligned; `NATIVE120_OWN_F_B0_PACKAGED_DEX_METHOD_ABI_PASS_NO_PUBLISHER_PATCH`; package, version, source provenance and persistent signer verified; downloaded-back APK SHA-256 matches.

Draft is unpublished and `product_release=false`. This is an owner-test package only: `native_runtime_tested=false`, `audio_tested=false`, `owner_phone_touched=false`. Do not claim HONOR 50 acceptance until the owner tests it.

## 6. HONOR 50 owner acceptance

Use `A1-404-HONOR50-UI-ACCEPTANCE-PLAN-RU-20261214.txt`.

Install only as UPDATE_EXISTING over the current CELIKOM; do not uninstall, clear data or logout. Test refreshing label/CTA/duplicate behavior, A→B→A, Wave, 12+ switches, panel reopen, background resume and full restart.

Owner acceptance remains OPEN until the owner reports real PASS on HONOR 50. CI PASS and APK packaging do not equal phone acceptance.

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


## 8. Финальная owner-test передача

Owner build run 49252609069 completed SUCCESS. Node embedded WebPanel test passed, and the final A1-404 APK was packaged and verified. Exactly one APK is present in the private unpublished Draft.

APK: https://github.com/manufact-test/nomusic/releases/download/untagged-11c07f457e0985ef0d92/CELIKOM-A1-404-CURRENT-SONG-UI-HONOR50-20261214.apk

SHA-256: `b6766b76f079fa68dbc2b817477d99d6a509b4d2750c85ed78cdcb317aae7f11`

Draft: https://github.com/manufact-test/nomusic/releases/tag/untagged-11c07f457e0985ef0d92

The downloaded-back asset SHA was checked against the locally built APK and the release `SHA256SUMS.txt`; exact match. The owner must now install UPDATE_EXISTING and perform the HONOR 50 acceptance checklist. Until that report arrives, status is READY FOR OWNER TEST / NOT ACCEPTED.


## 7. Фактический owner retest и новый диагностический TXT (14.12.2026)

Owner сообщил после установки A1-404:

- My Wave работала стабильно в его наблюдении; неправильных состояний не заметил.
- На собственных песнях title/artist обычно определяются, но нижний CELIKOM status обновляется нестабильно и иногда до ~10 секунд после начала воспроизведения.
- В части случаев отображается наличие версии CELIKOM (APPROVED); в других — неопределённое/ошибочное состояние.
- CTA по наблюдению владельца остаются fail-closed и не включаются при неопределённом статусе.
- После последовательного прослушивания нескольких собственных песен состояние иногда стабилизируется; переход с My Wave может снова сопровождаться задержкой.

Owner acceptance: PARTIAL / NOT ACCEPTED. Не считать полную ручную матрицу пройденной.

Новый diagnostic TXT:
- File: CELIKOM-A1-Diagnostics-1797242061490.txt
- Size: 297,224 bytes; 3,185 lines.
- SHA-256: 1919a5541774d7da3e269e88d56b477fc50b2181d2fa9824970b8bbe44af4392
- Файл прочитан полностью. Raw diagnostic не коммитить в публичный GitHub.

Ключевые counters:
- CUSTOMER_CURRENT_SONG: 221 total; 210 EXACT_TRACK_ID; 10 UNKNOWN; 1 OBSERVER_READY.
- CUSTOMER_VERSION_STATUS: 20 PRESENCE_OK; 14 NONE; 6 APPROVED; no PENDING/failure in this export.
- FileInfo capture: 15; bound-to-current-revision: 12.
- DiagnosticSessionBuffer: 150,817 input bytes / 262,144 cap; no dropped/truncated events.
- Нет event-level correlation между song identity, Publisher Track ID, revision, ownerEpoch, stateSequence, presence request lifecycle и WebPanel payload. MAINLINE_PLAYBACK_TRACE seq — audio correlation sequence, не NativeCurrentSong stateSequence.

Source-level hypotheses и конкретный план privacy-safe diagnostic instrumentation описаны в A1-404 spec section 18 и новом A1-405 spec. Главный риск: FileInfo request, captured before new metadata callback, не может быть привязан к next song без exact prefetchProven=true; текущая proxy capture path записывает false. Это может объяснять ожидание следующего exact request, но пока не доказано. Не ослаблять guards.

Дополнительно проверяемые задержки:
- shared customerNetwork fixed pool (2 threads);
- access()/auth refresh и HttpsURLConnection connect/read timing;
- main-thread callback;
- WebPanel ui.post/evaluateJavascript/render timing.

Next: A1-405 targeted diagnostic only, then minimal measured fix and final signed owner APK. Preserve the A1-404 private Draft and never delete it while preparing the diagnostic build.
