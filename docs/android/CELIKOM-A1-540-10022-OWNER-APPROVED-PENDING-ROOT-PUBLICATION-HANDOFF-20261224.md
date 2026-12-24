> **ИСТОРИЧЕСКИЙ ДОКУМЕНТ (написан до выпуска).** CELIKOM 100.22 уже опубликована, Floki root 51638735198 SUCCESS, cleanup 51639361837 SUCCESS. Актуальная инструкция: [A1-540 PUBLISHED / HONOR 50](CELIKOM-A1-540-10022-PUBLISHED-OTA-READY-IDB-HONOR50-HANDOFF-20261224.md).

# CELIKOM A1-540 — 100.22 APPROVED, НЕ ОПУБЛИКОВАНО: STOP BEFORE ROOT PUBLICATION

**24.12.2026. Truthful current status:** GitHub protected owner approval **SUCCESS**. **Floki root publication NOT executed in this session.** Do not tell owner that OTA 100.22 is live. Current last confirmed public release is **100.21 / 24025649**; verify public HTTPS feed before claiming otherwise.

## Exact 100.22 immutable candidate

- Version: **100.22**, `versionCode=24025650`, package `pro.celikom.yandex.nativeclonelab`, UPDATE_EXISTING only.
- APK: `CELIKOM-A1-497-24025650-UPDATE-CENTER-OWNER-CANDIDATE.apk`.
- SHA256 **`6b9e838be65dd88ae11a14beefc7da52b6da4e1466ab2026c29bde444866bb69`**; exact size **72581158 bytes**; owner signer SHA256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- Build source `97a6efff60b81271378f0eee1fd159234e929757`, [source CI 51627954557](https://github.com/manufact-test/nomusic/actions/runs/51627954557) SUCCESS.
- [Owner-signed build 51627954516](https://github.com/manufact-test/nomusic/actions/runs/51627954516) SUCCESS attempt 1; private artifact **17786155838**, archive size **52703827**, ZIP SHA256 `35731651117ba0bf4ee9b1e05958ff9fcc9cb53cf6e3d632ee815c3d7410e912`, artifact name `celikom-a1-497-24025650-update-center-owner-test-private`.
- [Independent exact APK verification 51629254796](https://github.com/manufact-test/nomusic/actions/runs/51629254796) SUCCESS attempt 1, selector source commit `a7d854d4445ecf9d964d3019119e696230560142`. Verify artifact **17784928214**, archive size **465**, ZIP SHA256 `d7ae47aad7028ea56f3fb7ff4723d7d2852a5cc136b8076cdcbbc39117d275ae`, name `celikom-a1-497-24025650-exact-unpublished-ota-metadata`. JSON inside independently states version `100.22`, code `24025650`, size `72581158`.
- [Isolated Floki CI stage 51629394836](https://github.com/manufact-test/nomusic/actions/runs/51629394836) SUCCESS; **CI only**, not Floki root.
- First protected approval request **51629511528** stuck in GitHub queued, no pending deployments; replaced in isolated protected branch with same exact SHA and unmodified manual environment `android-stable-production`. Old run CANCELLED. Protected request commit `373b7e0fe795bd26be27f0087694cc468c656425`.
- [Protected owner approval 51636621556](https://github.com/manufact-test/nomusic/actions/runs/51636621556) SUCCESS **attempt 1**. GitHub approvals API returned `approved`, reviewer `manufact-test`, environment `android-stable-production`. GitHub wrote main `.github/release/android-a1-customer-stable.json`: `approved.version_code=24025650`, `approved.sha256=6b9e838be65dd88ae11a14beefc7da52b6da4e1466ab2026c29bde444866bb69`, `approved.source_run=51627954516`, `approved.approval_run=51636621556`, `owner_accepted=true`. **This approval is sufficient, DO NOT ask user to approve again.**

## Precisely what remains

**Root publication is outstanding.** `main:.github/deploy/floki-maintenance-request.sh` remains the safe no-op marker from A1-536 100.21; no Floki root maintenance run for 100.22 was initiated here. One attempted preparation of an updated privileged root payload was blocked in the current execution interface; it was **not committed**, and there was no production side effect. Do not retry by weakening safeguards or bypassing the block.

For a session with permitted, authorized Floki root deployment operations, follow `docs/android/CELIKOM-A1-497-STANDARD-ANDROID-RELEASE-PROCEDURE.md` and the previously successful **A1-536 100.21 exact root import/HTTPS/OTA** procedure ([root run 51622325139](https://github.com/manufact-test/nomusic/actions/runs/51622325139); previous one-shot root script at commit `9fa89b478e9184b4090a6db4293e6487587174c8`). Use exact 100.22 pins above and approval **attempt 1**, verify the root/private receipt, GitHub reviewer/environment, signed APK SHA and size, immutable generic APK and public HTTPS `a1-stable.json`, active `celikom-android-a1-497.timer`. Then **restore the temporary Floki maintenance request to safe no-op** and confirm cleanup CI SUCCESS. Never publish from CI runner or bypass root and owner approval.

Once 100.22 is actually live and verified by HTTPS, owner should perform **HONOR 50 in-app OTA** (Обновления → Проверить обновления → Скачать и установить), listen to multiple tracks in «Моей волне», and export fresh TXT. A1-537 ID-B source-locked Factory / original Track/Artist/Album / anti-shift is compiled but not yet proved on device.

## Non-negotiable safeguards

Do not change ID-A/current song, audio/Exo/Media3/decoder, statuses/buttons, FileInfo signer, Floki deploy logic, backend/admin, Windows, first-install A1-514, or the 100.21 published APK. Do not rebuild/replace this already verified candidate. Do not claim ID-B works until independent HONOR 50 selected current-track manual proof. Protected approval branch is only for approval, `main` for standard work.
