# CELIKOM A1-549 — ID-B child-before-Flow source fix and public 100.29 release

> **SUPERSEDED CURRENT STATUS (2026-12-25):** A1-549 was included in the later A1-556 work. Public Stable is now CELIKOM **100.30 / 24025658**, published and HTTPS-verified. A1-556 adds the exact signed Track-field FileInfo issuer binding. HONOR 50 runtime acceptance is pending; wait for a fresh TXT with `WINDOW_BUILD_VERSION=V24025658`. The current test and all current prohibitions are in [A1-556 handoff](CELIKOM-A1-556-10030-PUBLISHED-WAIT-HONOR50-IDB-DIAGNOSTIC-HANDOFF-20261225.md) and `NEXT-CHAT.md`. This file remains the historical record of the A1-549 Child-before-Flow fix; do not treat its 100.29 installation instructions as current.

**Date:** 2026-12-25  
**Status:** A1-549 source fix is committed to `main`. CELIKOM **100.29 / versionCode 24025657 is PUBLIC STABLE** after owner approval and exact no-rebuild Floki root publication. Runtime acceptance on HONOR 50 is still pending; the owner has not yet confirmed the in-app OTA installation.

The owner explicitly authorized the ID-B source follow-up in the current conversation.

## Diagnostic evidence

Input diagnostic: `CELIKOM-A1-Diagnostics-1798198517352.txt` (HONOR 50, CELIKOM 100.28 / V24025656).

- 18 read attempts were **not** 18 separate track failures: one read had a selected MediaItem and returned `NO_EXACT_CHILD_BIRTH`; the other 17 callbacks had no selected MediaItem.
- At the Child callback, `sourceChildTrackAlbumBirth=UNATTESTED` because the same Track's later Flow emission had not yet been observed.
- The exact original Source setter tuple and the unique Child/Descriptor references were already available.
- The selected-Period path later performs its own live creator/Flow check. The missing piece was preserving the exact Child call as a provisional ID-B record until that later check.

## A1-549 source change

- Added an ID-B-only, weak per-Frame binding ledger inside the existing A1-513 read-only section of `NativeSourceBatchTrace.java`. No new fields were added to the frozen Frame/audio state.
- `sourceSetterAlbumBridgeForA1513IdB` records `EXACT_SOURCE_SETTER_CHILD_BINDING` only after the exact setter wrapper, Track, Album and Source references, child link/input album relation, unique Child and exact Descriptor have been checked.
- A1-518 accepts that record as a **provisional** Child anchor when the Child callback precedes Flow.
- The full A1-513 source-factory chain requires the recorded binding. The selected-Period resolver still has to pass its live creator/Flow check and all exact MediaItem, Child, Factory, DataSource, Period and track-bound issuer checks. ID equality is not relaxed.
- The audio pre-open gate remains unchanged and still requires exact Flow birth. No playback behavior, ID-A, audio core or `StageBAudioEvidence.java` was changed.

## Commits and validation

- Final source commit: `015cd68976155868d8d33c5d07a8467984409604`
- Supporting source commit: `3d38279557c6314f3084bea37ec63363c5bbc2e2`
- Earlier source/JVM validation: owner update-check [51781551909](https://github.com/manufact-test/nomusic/actions/runs/51781551909) — success; A1-511 current-period Track-ID JVM [51781551927](https://github.com/manufact-test/nomusic/actions/runs/51781551927) — success.
- Earlier owner-private run [51781551849](https://github.com/manufact-test/nomusic/actions/runs/51781551849) was validation-only and skipped the build; it is superseded by the A1-549 candidate build and verification recorded below.

## Outstanding runtime check

The source fix is not yet device-accepted. Public 100.29 is available in the in-app Update Center. After the owner installs it through the app, a fresh HONOR 50 diagnostic is required.

The 100.28 diagnostic also contains two public-ID candidates that must be correlated carefully:
- `79071659`: FileInfo API argument, snapshot 19, «Наступит ночь».
- `89382845`: TCA creator constructor key, snapshot 20, «Лампочки».
- The selected-Period ID-B read still reports candidate `79071659` alongside snapshot 20 / «Лампочки».

Treat this as a **potential stale-ID correlation**, not as a proven correction. On the next diagnostic, inspect the exact track-bound issuer result for the selected Track. Do not relax issuer/creator/setter ID equality to force a pass. If the issuer ID differs, investigate the candidate source selection as a separate blocker.

## CELIKOM 100.29 — owner-approved public Stable release

- Product source fix commit: `015cd68976155868d8d33c5d07a8467984409604`. Exact candidate build source commit: `b08750b9fc09c3b93da5795b337fcb9ff40041cb`.
- Public candidate: CELIKOM **100.29**, Android `versionCode=24025657`, package `pro.celikom.yandex.nativeclonelab`, `UPDATE_EXISTING`.
- APK: **72,593,446 bytes**, SHA-256 `37b2d0656b64703063c0f86fd5c91638f1f271384cb936ad4d6c71fa042cf1f4`. Owner signer: `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- Validation: source-only [51783857810](https://github.com/manufact-test/nomusic/actions/runs/51783857810), owner-signed build [51783857826](https://github.com/manufact-test/nomusic/actions/runs/51783857826), independent exact APK verification [51784879538](https://github.com/manufact-test/nomusic/actions/runs/51784879538), isolated Floki CI stage [51785677482](https://github.com/manufact-test/nomusic/actions/runs/51785677482) — all SUCCESS.
- Owner approval [51786300520](https://github.com/manufact-test/nomusic/actions/runs/51786300520) — SUCCESS. Exact no-rebuild root publication [51787259654](https://github.com/manufact-test/nomusic/actions/runs/51787259654) — SUCCESS. The root publisher imported the exact approved APK; no rebuild or re-sign occurred after approval.
- Root log confirms exact signed metadata, authenticated owner receipt, trusted approval/source ancestry, public stable feed and root acceptance receipt. Root markers include `A1_497_PUBLIC_FEED_AND_ROOT_ACCEPTANCE_RECEIPT_PASS`, `A1_497_PUBLIC_HTTPS_FEED_BYTES_PASS` and `FLOKI_MAINTENANCE_OPERATION_OK`.
- Independent public HTTPS audit [51787560218](https://github.com/manufact-test/nomusic/actions/runs/51787560218) — SUCCESS: manifest matched exact 100.29 metadata, and both immutable and generic APK routes returned HTTP 200 with exact size **72,593,446** and SHA-256 `37b2d0656b64703063c0f86fd5c91638f1f271384cb936ad4d6c71fa042cf1f4`.
- Read-only Floki audit [51787568622](https://github.com/manufact-test/nomusic/actions/runs/51787568622) — SUCCESS: root-origin receipt for 100.29 exists with `https_verified=true`; 100.29 spool folder is absent; `celikom-android-a1-497.timer` is active. Three older retired spool folders (24025622–24025624) remain intentionally retained and were not deleted.
- **Public URLs:** [OTA manifest](https://celikom.com/updates/android/a1-stable.json), [generic Stable APK](https://celikom.com/downloads/android/CELIKOM-Android-stable.apk), [immutable 100.29 APK](https://celikom.com/releases/android/a1/24025657-37b2d0656b64703063c0f86fd5c91638f1f271384cb936ad4d6c71fa042cf1f4.apk).
- **HONOR 50:** 100.29 installation is not yet confirmed. Install only through the in-app Update Center, then export a fresh diagnostic with `WINDOW_BUILD_VERSION=V24025657`. No manual APK installation, uninstall or data clearing.

## Current release and next step

- CELIKOM 100.29 / 24025657 is already public Stable. Do not rebuild, re-sign, re-approve or repeat Floki root publication.
- The previous public version 100.28 / 24025656 is superseded.
- The only remaining A1-549 gate is HONOR 50 runtime acceptance: in-app OTA to 100.29, then a fresh diagnostic TXT with `WINDOW_BUILD_VERSION=V24025657`.
- Do not manually install the APK, uninstall the app or clear data.
- Any further source changes require a separate explicit owner authorization after reviewing the runtime diagnostic.

## Hard boundaries

Do not modify `StageBAudioEvidence.java`, ID-A, audio/decoder/playback core, Windows, Extension, Android UI/API, or unrelated update-center behavior as part of this A1-549 ID-B task. Any further source change must stay narrowly scoped to the proven ID-B blocker and retain the fail-closed checks above.
