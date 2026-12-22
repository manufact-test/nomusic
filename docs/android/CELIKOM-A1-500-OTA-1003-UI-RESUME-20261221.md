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


## VERIFIED RELEASE PREPARATION — 21.12.2026 (owner approval pending)

- Integration PR [#161](https://github.com/manufact-test/nomusic/pull/161) MERGED into main at `ff2479563a5f544ffa3941e96250166311187922`.
- Exact updater/UI Java blob SHA IDs are identical between main and the trusted signing source branch: `NativeOwnerUpdateCenter.java` = `28f84e7e29022a51c976a028885296e05ecfa920`, `NativeCelikomWebPanel.java` = `d1158ac67ee338f21c5cf2bdcf82c6b1fd02dc82`.
- New signed build run [50866597603](https://github.com/manufact-test/nomusic/actions/runs/50866597603) SUCCESS, source commit `95b623c24d4970a8c7c3681fda54872bbd7b6610`, artifact ID `17467830479`, `celikom-a1-497-24025631-update-center-owner-test-private`; APK `CELIKOM-A1-497-24025631-UPDATE-CENTER-OWNER-CANDIDATE.apk`, 72,540,198 bytes, SHA-256 `04e42e27ebda0363f17115c2736833db17ded426e45e85deba1f98ef0dc92c8e`. Owner signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`, package `pro.celikom.yandex.nativeclonelab`, UPDATE_EXISTING, Android `24025631`, friendly `100.3`. No HONOR runtime test yet.
- Independent exact metadata verify [50868273252](https://github.com/manufact-test/nomusic/actions/runs/50868273252) SUCCESS, source commit `04ad1ab4d7cb120978b656d29780869668c62445`, metadata artifact ID `17465394711`. Private Floki data-only stage [50868405391](https://github.com/manufact-test/nomusic/actions/runs/50868405391) SUCCESS (no public promotion).
- Owner-protected GitHub approval request [50869681616](https://github.com/manufact-test/nomusic/actions/runs/50869681616) has preflight SUCCESS and environment `android-stable-production` in WAITING for owner **Review deployments → Approve and deploy**. The user must explicitly approve. Until then, stable 100.2 remains the only released version.
- After owner approval, verify approved main marker with code 24025631, exact SHA and approval run ID 50869681616. The existing `.github/deploy/floki-maintenance-request.sh` currently remains pinned to the historical 100.2 release. It MUST NOT be executed unchanged for 100.3. Reuse its last successful root-only authenticated protected Floki promotion method, changing only the exact 100.3 artifact identity, accepted baseline 24025630 / SHA `cfb34a7dbece92e046f07e763a4a623721f173342c6d9b2d397ae42e6d063d62`, and approval run. Verify new script's exact hashes/manifest, root consumer and protected gate before any main push / root publication. Never force release or bypass user approval.
- After root publication SUCCESS and independent HTTPS feed/APK SHA check, only then ask owner for HONOR 50 OTA **in-app button** 100.2 → 100.3. No manual APK; keep repeated My Wave loading issue OPEN pending fresh diagnostic.


## RELEASE CONFIRMED — 21.12.2026

**Android CELIKOM 100.3 / versionCode 24025631 published successfully on Floki.**

- Owner approval and marker: [50869681616](https://github.com/manufact-test/nomusic/actions/runs/50869681616) SUCCESS, `android-stable-production` owner-approved.
- Private signed APK: [50866597603](https://github.com/manufact-test/nomusic/actions/runs/50866597603) SUCCESS.
- Independent signature/package/version/metadata verify: [50868273252](https://github.com/manufact-test/nomusic/actions/runs/50868273252) SUCCESS.
- Exact immutable bytes private Floki spool: [50868405391](https://github.com/manufact-test/nomusic/actions/runs/50868405391) SUCCESS.
- Root publication PR [#162](https://github.com/manufact-test/nomusic/pull/162) MERGED into main at `aebb8decb3e328341802efc1a73b8981068b82b6`; only 26 exact version/size/SHA and approval identity lines changed in the previously accepted protected release script.
- Root-only Floki protected maintenance: [50871304696](https://github.com/manufact-test/nomusic/actions/runs/50871304696), **SUCCESS**. Root log explicitly reported:
  - `A1_497_ROOT_PRIVATE_OWNER_STAGED_HTTPS_VERIFIED 24025631 04e42e27ebda0363f17115c2736833db17ded426e45e85deba1f98ef0dc92c8e`
  - `A1_497_ROOT_ORIGIN_PRIVATE_HTTPS_RECEIPT_REVERIFIED 24025631 04e42e27ebda0363f17115c2736833db17ded426e45e85deba1f98ef0dc92c8e`
  - `A1_497_STABLE_OWNER_APPROVED_HTTPS_VERIFIED 24025631 04e42e27ebda0363f17115c2736833db17ded426e45e85deba1f98ef0dc92c8e`
  - **`A1_500_STABLE_PROMOTION_100_3_PASS`**
- Public OTA: `https://celikom.com/updates/android/a1-stable.json`; exact APK `https://celikom.com/releases/android/a1/24025631-04e42e27ebda0363f17115c2736833db17ded426e45e85deba1f98ef0dc92c8e.apk`; generic stable `https://celikom.com/downloads/android/CELIKOM-Android-stable.apk`. All public locations and expected immutable hashes verified by the protected Floki root script as documented above.
- New APK SHA-256: `04e42e27ebda0363f17115c2736833db17ded426e45e85deba1f98ef0dc92c8e`; size 72,540,198 bytes; `pro.celikom.yandex.nativeclonelab`; original owner signer unchanged.
- **Not yet confirmed:** installation and all three UI states on HONOR 50, real OTA from installed 100.2 to 100.3, cached second installer attempt and current song/account preservation. User must test by **in-app Обновления → Проверить обновления → Скачать и установить**, never a standalone APK. After update, expect footer `Версия CELIKOM 100.3`, no progress bar when latest, progress during download only, simple installer text; re-open installer from a previously completed downloaded update without re-downloading when needed.
- If user experiences regression, preserve diagnosis and do not claim device-side success until user verifies. Keep My Wave repeated-loading observation OPEN.
