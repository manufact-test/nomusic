# CELIKOM A1-500 — Android 100.3 / 24025631 — OTA UX/resume candidate

Date: 2026-12-21. Candidate preparation, not a completed release.

## Three owner-requested improvements

1. After an interrupted Android installer, reuse the existing DownloadManager download on the next tap. The app persists the system download ID scoped to the exact versionCode and SHA-256, offers **«Установить обновление»** for a completed download, and checks file size, SHA-256, package, versionCode and pinned owner signing certificate using the existing ApkVerifier on *every* install attempt. Missing/failed/corrupted downloads are discarded, not trusted or installed.
2. Wide mint progress bar should show only during active downloads. Fix CSS specificity for the `hidden` attribute and hide progress during checking, verifying, installing, ready and latest states.
3. Replace internal text `APK проверена. Подтвердите установку в Android.` with **«Обновление готово. Завершите установку в появившемся окне.»**

## Source and release boundary

- Baseline: main `ab352b38c558b42a0ac0b880b2c9364652bf0e21`, CELIKOM 100.2 / Android 24025630.
- Candidate: `feature/android-a1-500-ota-1003-20261221`, Android 24025631 / user-facing 100.3.
- Only native Android update center, embedded panel, focused tests and new-version signing/release pinning can change. Audio core, My Wave, Stop/Start, MAIN/GOLD 24025620, account, Windows, server and website remain untouched.
- The previous 100.2 signed APK, existing public stable feed and prior release branch remain immutable pending independently validated new approval.

## Strict next gates

1. Run isolated Android Java compile, JS syntax/UI and secure-download tests; review GitHub CI.
2. Build exactly one new signed UPDATE_EXISTING 24025631 APK in private GitHub Actions, confirm signer/package/version/SHA and golden audio scope.
3. Independently validate the signed artifact; stage only its immutable data to Floki.
4. Merge the reviewed UI changes into **main**; make protected owner approval through `android-stable-production` in GitHub **Review deployments → Approve and deploy**. Root publisher independently verifies the same signed bytes before changing stable.
5. The owner performs real OTA 100.2 → 100.3 **only via the in-app button** on HONOR 50, with an interrupted-installer retry check. No manual APK.
6. Keep repeated My Wave loading issue OPEN until new diagnostics actually prove its cause or resolution.

This source checkpoint does **not** by itself claim CI PASS, build, approval, Floki publication or HONOR 50 runtime verification.

## Build branch safety

The existing Floki root consumer pins the prior audited release source branch `feature/android-main-update-center-20261220`. For 100.3, the signing/staging/approval source remains this existing branch, extended with new commits without rewriting history. The integration PR #161 originates from `feature/android-a1-500-ota-1003-20261221` and is merged into main after checks; signed source is compared to the same updater/UI code. No loosening of the root source-branch security pin is permitted.

## Source safety validation 21.12.2026

- Isolated native updater compile and update UI source tests PASS on candidate source commit `c643f3288173872fc71a6196ade5500de284c8a3`.
- GitHub `android-a1-497-owner-private.yml` validation run [50866150206](https://github.com/manufact-test/nomusic/actions/runs/50866150206) completed SUCCESS; signed build job skipped until explicitly triggered by the following owner-private build-only commit.
- `android-a1-496-update-center-check.yml` run 50866150192 and `android-a1-497-owner-update-check.yml` run 50866150474 completed SUCCESS.
- No public promotion is authorized by source-test success. This next push triggers **private signed build only**, never Floki publication.
