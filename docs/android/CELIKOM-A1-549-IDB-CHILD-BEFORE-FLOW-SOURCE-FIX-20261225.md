# CELIKOM A1-549 — ID-B child-before-Flow binding (source-only)

**Date:** 2026-12-25  
**Status:** Source fix committed to `main`; runtime acceptance is not yet established. Public Stable remains **100.28 / versionCode 24025656**. No APK was built or published in A1-549.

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
- `android-a1-497-owner-update-check`: run **51781551909** — success.
- `android-a1-511-current-period-track-id-jvm`: run **51781551927** — success.
- `android-a1-497-owner-private`: run **51781551849** — validation success; build-and-deliver was skipped. No APK/release was produced.

## Outstanding runtime check

The source fix is not yet device-accepted. A new candidate build and a fresh HONOR 50 diagnostic are required to establish runtime behavior.

The 100.28 diagnostic also contains two public-ID candidates that must be correlated carefully:
- `79071659`: FileInfo API argument, snapshot 19, «Наступит ночь».
- `89382845`: TCA creator constructor key, snapshot 20, «Лампочки».
- The selected-Period ID-B read still reports candidate `79071659` alongside snapshot 20 / «Лампочки».

Treat this as a **potential stale-ID correlation**, not as a proven correction. On the next diagnostic, inspect the exact track-bound issuer result for the selected Track. Do not relax issuer/creator/setter ID equality to force a pass. If the issuer ID differs, investigate the candidate source selection as a separate blocker.

## Next release constraints

- Do not rebuild or republish 100.28 / 24025656.
- Any next candidate must use a versionCode strictly greater than 24025656 and the standard Android release procedure.
- The existing A1-548 owner builder is pinned to 100.28 / 24025656; do not trigger it unchanged for this source fix.
- Do not promote to public Stable / Floki without the owner's final approval.

## Hard boundaries

Do not modify `StageBAudioEvidence.java`, ID-A, audio/decoder/playback core, Windows, Extension, Android UI/API, or unrelated update-center behavior as part of this A1-549 ID-B task. Any further source change must stay narrowly scoped to the proven ID-B blocker and retain the fail-closed checks above.
