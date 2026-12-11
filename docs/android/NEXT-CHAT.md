# CURRENT HANDOFF — CELIKOM Android A1 / A1-383

Дата: 11.12.2026

**Repository:** `manufact-test/nomusic`  
**Branch:** `experiment/android-a1-metrica-init-state-observer-arm13-20261112`  
**Latest Android code HEAD:** `dfd72dd45dd1e42d6e5c085af69ffc6aa499e6e8`  
**Last verified branch HEAD before the A1-383 handoff docs:** `ab8886241823261cb09f5dd31019ea960f423afb`  
**Owner-accepted audio baseline:** `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261` — FROZEN.

The live branch now contains A1-381/A1-382 source changes plus documentation/CI-contract commits. Check the actual branch HEAD before every write. Do not reset to the owner-provided older starting point `6cc4905...` or to `e2a4396...`.

## Main instruction for the next chat

**Read `docs/android/A1-383-CODE-FIRST-STOP-RESTORE-EXACT-IDENTITY-OWNER-APK-HANDOFF-20261211.md` first and follow it.**

The owner does not need another diagnosis-only cycle. Continue the existing implementation, fix the exact identity/presence and Stop/Restore defects, pass focused tests and required gates, then produce one private UPDATE_EXISTING owner-test APK when eligible. Do not build another diagnostic APK or ask the owner to reinstall the rejected A1-378.

## Latest owner result

A1-378 was rejected:
- Correct song name is visible in CELIKOM and Android shade, but the app says unknown/not loaded.
- Suggest/Upload remain available for a track already present in CELIKOM.
- Stop does not stop replacement audio.
- Restore original does not restore original Yandex audio.

The exact diagnostic evidence is already documented. Do not ask for another upload.

## Read in this order

1. `A1-383-CODE-FIRST-STOP-RESTORE-EXACT-IDENTITY-OWNER-APK-HANDOFF-20261211.md` — current execution plan, scope, gates and definition of done.
2. `A1-380-OWNER-DIAGNOSTIC-TRACK-IDENTITY-STOP-RESTORE-LOGO-20261211.md` — confirmed owner evidence and diagnostic line references.
3. `A1-376-CURRENT-CODE-STATE-AND-OWNER-APK-HANDOFF-20261211.md` — historical A1-378 implementation and build provenance.
4. `CELIKOM-A1-OPERATING-RULES-AND-ROADMAP-20261210.md` — mandatory architecture/safety rules.
5. `A1-337-MAINLINE-1-MUSIC-AND-CONTROL-DISPATCH-MAP-20261210.md` — existing music/control dispatch map.

## Diagnostic file

The full owner diagnostic is in the owner's private Library:
`CELIKOM-A1-Diagnostics-1797013354274.txt` (2,613 lines, ~236 KB).

Use Files search with `scope.surfaces=["library"]` only if a specific line must be checked. Do not ask the owner to upload it again. Do not commit the raw diagnostic to this public repository.

## Code changes already made — keep them

- A1-381 (`0dfa398...`): select the actually playing MediaSession over a stale paused session; draggable/persisted floating logo with unchanged size and default position 24dp lower.
- A1-381 follow-up (`b1bba27...`): atomic presence request generation and stale/cancelled request protection.
- A1-381 follow-up (`9d487a1...`): report «Работает» only for confirmed Yandex PLAYING.
- A1-382 (`dfd72dd...`): reset version presence for every metadata revision, even if numeric Track ID is unchanged; stale older-revision results must not enable actions.
- CI-contract update (`53c5e247...`): enforce the exact metadata-revision presence rule.

These are source changes, not owner acceptance and not proof that the full MediaSession → FileInfo/Resolve → publisher source chain is fixed. Do not revert or duplicate them.

## Validation / delivery state at last check

- Local JDK 21 regression tests for A1-382 passed: 56 current-song/revision cases and 16 strict Yandex Track ID link cases.
- Account/diagnostic UI CI for the A1-382 code/contract passed: run #89 (`48860998436`).
- A1-381 account/UI, read-only compile and renderer observer JVM checks have passing runs.
- A1-382 full private x64 module compile run #135 (`48860470472`) was queued.
- Targeted publisher-first ARM13 owner-test run #1437 (`48860471343`) was still in progress; check the live result before relying on it.
- ARM13 remains **NO_GO** unless a later run proves otherwise. Never relabel a failure as PASS.
- A1-378 owner APK was rejected. No newer owner APK has been delivered.

Queued/in-progress means not passed. The owner APK must not be built until the concrete source fixes and focused tests are ready. If the existing workflow explicitly allows a manual private owner-test exception while ARM13 remains NO_GO, label it honestly as `NO_GO_MANUAL_OWNER_TEST`; never bypass compile, signer, DEX or source-safety failures.

## What the next chat must deliver

Not another diagnostic report. It must:
1. bind exact Yandex Track ID **and** `NativeCurrentSong.Snapshot.revision` across presence, FileInfo, Resolve/cache/grant and current publisher source/Period;
2. fix real FileInfo response recognition/eligibility and block duplicate Suggest/Upload in both UI and native handlers;
3. make Stop, Restore original and Start operate on the exact current source while preserving PeriodID, SLOT_B, source-reference and owner-generation guards;
4. pass focused tests and the required build/CI/DEX/signing checks;
5. produce one unpublished private UPDATE_EXISTING APK with provenance, SHA-256 and concise Russian test instructions;
6. get the owner's focused audible confirmation.

The owner should not be asked to replay the full album, change VPN/network settings, resend the diagnostic, or reinstall A1-378. If a genuine blocker remains, report the exact file/method, failing test or gate, and the smallest next code change — then continue implementation.

No product release, no global `main`, no backend changes, no package/signer/account/lifecycle changes. Preserve frozen baseline `3be79da...`.
