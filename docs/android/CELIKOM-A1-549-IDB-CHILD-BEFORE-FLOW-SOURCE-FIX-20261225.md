# CELIKOM A1-549 — ID-B child-before-Flow source fix and private 100.29 candidate

**Date:** 2026-12-25  
**Status:** A1-549 source fix is committed to `main`; runtime acceptance is not yet established. A private owner-signed **100.29 / versionCode 24025657** candidate has been built, independently verified and staged in isolated Floki CI. Public Stable remains **100.28 / 24025656**; no owner approval, root publication or OTA installation of 100.29 has occurred.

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

The source fix is not yet device-accepted. The 100.29 candidate is now built and privately verified; a fresh HONOR 50 diagnostic is still required after an owner-approved in-app OTA.

The 100.28 diagnostic also contains two public-ID candidates that must be correlated carefully:
- `79071659`: FileInfo API argument, snapshot 19, «Наступит ночь».
- `89382845`: TCA creator constructor key, snapshot 20, «Лампочки».
- The selected-Period ID-B read still reports candidate `79071659` alongside snapshot 20 / «Лампочки».

Treat this as a **potential stale-ID correlation**, not as a proven correction. On the next diagnostic, inspect the exact track-bound issuer result for the selected Track. Do not relax issuer/creator/setter ID equality to force a pass. If the issuer ID differs, investigate the candidate source selection as a separate blocker.

## Private 100.29 candidate — build and non-public verification

- Product source fix commit: `015cd68976155868d8d33c5d07a8467984409604`. Candidate build source commit: `b08750b9fc09c3b93da5795b337fcb9ff40041cb`.
- Candidate: CELIKOM release label **100.29**, Android `versionCode=24025657`, package `pro.celikom.yandex.nativeclonelab`, `UPDATE_EXISTING`.
- APK: **72,593,446 bytes**, SHA-256 `37b2d0656b64703063c0f86fd5c91638f1f271384cb936ad4d6c71fa042cf1f4`. Owner signer remains `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- Source-only checks [51783857810](https://github.com/manufact-test/nomusic/actions/runs/51783857810) — SUCCESS. Owner-signed build [51783857826](https://github.com/manufact-test/nomusic/actions/runs/51783857826) — SUCCESS. Independent exact APK verification [51784879538](https://github.com/manufact-test/nomusic/actions/runs/51784879538) — SUCCESS. Isolated Floki CI stage [51785677482](https://github.com/manufact-test/nomusic/actions/runs/51785677482) — SUCCESS; log marker `A1_497_PRIVATE_SPOOL_READY`.
- First Floki attempt [51784980829](https://github.com/manufact-test/nomusic/actions/runs/51784980829) stopped with `A1_497_RUNNER_SPOOL_FULL` on `celikom-floki-ci02`. A read-only inventory showed the retry runner `celikom-floki-ci01` had four existing spool entries (three older version folders and the receipts directory); no old data was deleted. Retry on ci01 staged the exact 100.29 candidate successfully.
- Exact unpublished OTA metadata was independently validated: `versionCode=24025657`, `versionName=100.29`, `minSdk=28`, exact SHA/size, package and signer. The immutable URL in that manifest is not live/public yet.
- **Protected promotion request is pending owner review:** [run 51786300520](https://github.com/manufact-test/nomusic/actions/runs/51786300520) passed preflight and is waiting at `android-stable-production`. No owner approval, root publication or public feed change has occurred. Public Stable remains 100.28 / 24025656. The candidate README explicitly forbids manual APK installation; 100.29 will appear in the in-app Update Center only after owner approval and root publication.
- Do not rebuild or re-sign this exact candidate. If the owner approves public promotion, continue only through the protected approval and root-publication steps in the standard procedure. Otherwise leave the candidate private.

## Next release constraints

- Do not rebuild or republish 100.28 / 24025656.
- The prepared private candidate is 100.29 / 24025657. Do not rebuild/re-sign it or promote it publicly without the owner's final approval.
- The A1-549 owner builder is pinned to 100.29 / 24025657. Do not trigger it unchanged again or rebuild/re-sign this exact candidate.
- Do not promote to public Stable or run Floki root publication without the owner's final approval. The isolated CI Floki stage has already passed.

## Hard boundaries

Do not modify `StageBAudioEvidence.java`, ID-A, audio/decoder/playback core, Windows, Extension, Android UI/API, or unrelated update-center behavior as part of this A1-549 ID-B task. Any further source change must stay narrowly scoped to the proven ID-B blocker and retain the fail-closed checks above.
