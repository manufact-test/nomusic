# CURRENT HANDOFF — CELIKOM Android A1 / A1-380

Дата: 11.12.2026

**Repository:** `manufact-test/nomusic`  
**Branch:** `experiment/android-a1-metrica-init-state-observer-arm13-20261112`  
**Verified branch base before this docs-only handoff:** `1fdb4d8e7dde42ab61e1bf0a1e15046504114c7f`  
**Latest code HEAD:** `e2a4396a20598a80ef037b8529efad3f7bc43ccc`  
**Owner-accepted audio baseline:** `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261` — FROZEN.

The previously supplied branch HEAD `7de06ad58f647c7a29342e43a7d55a4b5cc4c03f` is an ancestor 27 commits behind the verified live branch base. The supplied code HEAD `39a0c86c317d6ddcf9aa96ca320eecccb168f1d3` is an ancestor 18 commits behind current code HEAD. The current code after `e2a4396...` has not changed in the docs-only commits. Recheck live HEAD before work; do not reset to the older references.

## Latest owner result

- The owner tested the A1-378 candidate. It is **NOT ACCEPTED** for the core identity/version-status and Stop/Restore behavior.
- The correct current song name is visible in the CELIKOM interface and Android shade, but CELIKOM still treats the song as unknown/not loaded.
- Suggest/Upload remain available for a song already present in CELIKOM and currently being tested. Duplicate recommendation/upload must be prevented.
- «Стоп» does not stop the replacement audio. «Вернуть оригинал» does not restore the original version.
- Do not ask the owner to reinstall the same APK. Do not create another APK until the causes are fixed and tests/CI pass.

## Read first

1. `A1-380-OWNER-DIAGNOSTIC-TRACK-IDENTITY-STOP-RESTORE-LOGO-20261211.md` — current owner result, exact diagnostic evidence, task order and first-message text.
2. `A1-376-CURRENT-CODE-STATE-AND-OWNER-APK-HANDOFF-20261211.md` — code state, current A1-378 implementation and build/CI history, with A1-380 superseding addendum.
3. `A1-370-OWNER-REJECTED-A1-369-AUDIO-IDENTITY-PAUSE-NOTIFICATION-20261211.md` — earlier owner rejection and UI acceptance criteria.
4. `CELIKOM-A1-OPERATING-RULES-AND-ROADMAP-20261210.md` — mandatory architecture/safety rules; A1-380 is the latest addendum.
5. `A1-337-MAINLINE-1-MUSIC-AND-CONTROL-DISPATCH-MAP-20261210.md` — existing FileInfo and control-dispatch map.

## Diagnostic file

Full owner diagnostic is already in the owner's **private Library**: `CELIKOM-A1-Diagnostics-1797013354274.txt` (2,613 lines, ~236 KB). Retrieve it with Files search and `scope.surfaces=["library"]`. Do not ask for another upload. Do not commit the raw diagnostic to this public GitHub repository; the A1-380 document records the relevant evidence and line numbers.

## Current code / delivery status

- Latest code HEAD remains `e2a4396a20598a80ef037b8529efad3f7bc43ccc`; later commits in the current branch base are docs/workflow only. Verify before changing code.
- A1-378 owner APK exists as an unpublished draft: [CELIKOM A1-378 owner test for HONOR 50](https://github.com/manufact-test/nomusic/releases/tag/untagged-ff2726f288d27d0ddccb). It has now been owner-tested and the result is a rejection for the failures above. It is not a product release.
- ARM13 remains `NO_GO`; do not relabel it PASS.
- Owner baseline `3be79da...` remains FROZEN.

## Next work — strict order

1. **One exact current-song identity.** Trace the same exact MediaSession Track ID + revision through `NativeCurrentSong.Snapshot`, version-status/presence, FileInfo request/response, Resolve/cache/grant, publisher setter and the selected current Period/source. A visible title or a matching FileInfo request alone is not proof of source identity.
2. **Version status and duplicate actions.** Fix the false `unknown/not loaded` state. If the exact current song is already present (including states where a new submission is not needed), hide and block Suggest/Upload in both UI and native handlers. Unknown/checking must not be presented as absent. Do not reuse a grant from another Track ID.
3. **Stop / Restore original.** Make both commands operate on the exact current publisher source/Period and confirm audible behavior on the device. Preserve PeriodID, SLOT_B, source-reference and owner-generation guards. Verify Start in the same one-track scenario; do not claim success from a button press alone.
4. **Floating CELIKOM logo.** Keep the current circle size exactly unchanged. Move only the default position down about 20–30 px. Allow finger drag anywhere on screen and persist the last manually chosen coordinates across Yandex close/reopen and app restart. If never moved, use the new default. The logo must appear automatically whenever Yandex is opened; tap behavior and visuals stay unchanged.
5. Previously open acceptance criteria remain: «Работает» / «Пауза» / «Отключено» must be correct in panel and Android shade; current song must match in both; notification actions should remain compact and one-line. Dark Stop button color is already accepted; do not redesign it.

## Never change

- Do not redesign/restart MAINLINE-1 or alter the frozen audio baseline.
- Do not change global `main`, backend/server, package identity `pro.celikom.yandex.nativeclonelab`, owner account, signer, installer/lifecycle or production release configuration.
- Do not weaken PeriodID, SLOT_B, source-reference or owner-generation guards.
- Do not uninstall, clear app data or log out the owner account.
- No new APK until source-level cause is fixed, relevant tests pass, full CI passes and the owner is ready for one private UPDATE_EXISTING test.

## First action

Retrieve and read the complete Library diagnostic, then map its events to the current source at `e2a4396...`. Start with exact Track ID/revision and source lineage; do not begin with cosmetic UI edits or a new APK.