# CURRENT HANDOFF — CELIKOM Android A1 / A1-380

Дата: 11.12.2026

**Repository:** `manufact-test/nomusic`  
**Branch:** `experiment/android-a1-metrica-init-state-observer-arm13-20261112`  
**Owner-provided starting HEAD:** `6cc4905bbf27aa3e022387fe44b5fe1445d16b92`  
**Live branch HEAD:** `dfd72dd45dd1e42d6e5c085af69ffc6aa499e6e8`  
**Latest code HEAD:** `dfd72dd45dd1e42d6e5c085af69ffc6aa499e6e8`  
**Owner-accepted audio baseline:** `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261` — FROZEN.

The owner-provided HEAD `6cc4905...` is now four commits behind the live branch. Commits after it are A1-381 (MediaSession selection and draggable logo), two A1-381 follow-ups (atomic presence request generation and truthful playback label), and A1-382 (exact metadata-revision presence guard). These are live code changes, not docs-only commits. Recheck the branch before every write; never reset to `6cc4905...` or `e2a4396...`.

## Latest owner result

- The owner tested the A1-378 candidate. It is **NOT ACCEPTED** for the core identity/version-status and Stop/Restore behavior.
- The correct current song name is visible in the CELIKOM interface and Android shade, but CELIKOM still treats the song as unknown/not loaded.
- Suggest/Upload remain available for a song already present in CELIKOM and currently being tested. Duplicate recommendation/upload must be prevented.
- «Стоп» does not stop the replacement audio. «Вернуть оригинал» does not restore the original version.
- A1-381/A1-382 have not been accepted by the owner; they are source-level changes only. Do not ask the owner to reinstall A1-378. Do not create another APK until the remaining identity/Stop/Restore causes are fixed and tests/CI pass.

## Read first

1. `A1-380-OWNER-DIAGNOSTIC-TRACK-IDENTITY-STOP-RESTORE-LOGO-20261211.md` — current owner result, exact diagnostic evidence, task order and first-message text.
2. `A1-376-CURRENT-CODE-STATE-AND-OWNER-APK-HANDOFF-20261211.md` — code state, current A1-378 implementation and build/CI history, with A1-380 superseding addendum.
3. `A1-370-OWNER-REJECTED-A1-369-AUDIO-IDENTITY-PAUSE-NOTIFICATION-20261211.md` — earlier owner rejection and UI acceptance criteria.
4. `CELIKOM-A1-OPERATING-RULES-AND-ROADMAP-20261210.md` — mandatory architecture/safety rules; A1-380 is the latest addendum.
5. `A1-337-MAINLINE-1-MUSIC-AND-CONTROL-DISPATCH-MAP-20261210.md` — existing FileInfo and control-dispatch map.

## Diagnostic file

Full owner diagnostic is already in the owner's **private Library**: `CELIKOM-A1-Diagnostics-1797013354274.txt` (2,613 lines, ~236 KB). Retrieve it with Files search and `scope.surfaces=["library"]`. Do not ask for another upload. Do not commit the raw diagnostic to this public GitHub repository; the A1-380 document records the relevant evidence and line numbers.

## Current code / delivery status

- Live code HEAD is `dfd72dd45dd1e42d6e5c085af69ffc6aa499e6e8`; verify the live branch before further writes.
- A1-381 now prioritizes the actually playing MediaSession over a stale paused session, retries presence after owner-epoch cancellation, reports «Работает» only for confirmed Yandex `PLAYING`, and implements draggable/persisted logo placement (same circle size, default moved down 24dp). Owner verification is still pending.
- A1-382 resets version presence on every metadata revision, including same Track ID, so stale `none/approved` cannot enable actions for a newer revision. It also adds regression assertions for fresh-revision presence and stale-response rejection.
- A1-381 account/UI contract and native renderer JVM checks passed. The separate ARM13 clone-alone guest failed during Android guest boot; this is not a code PASS. The A1-378 owner-test workflow had no export marker, so no new owner APK was delivered.
- A1-382 was committed after those checks; its CI has not yet been confirmed. Do not treat it as CI-green.
- A1-378 owner APK remains an unpublished draft: [CELIKOM A1-378 owner test for HONOR 50](https://github.com/manufact-test/nomusic/releases/tag/untagged-ff2726f288d27d0ddccb). It was rejected for the failures above; it is not a product release.
- ARM13 remains `NO_GO`; do not relabel it PASS.
- Owner baseline `3be79da...` remains FROZEN.

## Next work — strict order

1. **One exact current-song identity.** A1-381 now selects the playing MediaSession rather than the most recently touched stale session. Still prove that its exact Track ID maps to the successful publisher setter and selected Period/SLOT_B/source. Trace the same Track ID + `NativeCurrentSong.Snapshot.revision` through presence, FileInfo, Resolve/cache/grant and current playback. Never reuse another correlation's grant.
2. **Version status and duplicate actions.** A1-382 now invalidates status on same-ID metadata revision changes; verify fresh presence is requested for the new revision and late old responses cannot unlock actions. Confirm the exact current Track ID returns the correct server status. If present, no Suggest/Upload; unknown/checking must remain fail-closed.
3. **Stop / Restore original.** Make both commands operate on the exact current publisher source/Period and confirm audible behavior on the device. Preserve PeriodID, SLOT_B, source-reference and owner-generation guards. Verify Start in the same one-track scenario; do not claim success from a button press alone.
4. **Floating CELIKOM logo.** A1-381 implements full-screen finger drag, persisted coordinates, and a default position 24dp lower without changing the circle size. Keep this implementation; owner/device verification remains pending. Do not redesign the logo.
5. Previously open acceptance criteria remain: «Работает» / «Пауза» / «Отключено» must be correct in panel and Android shade; current song must match in both; notification actions should remain compact and one-line. Dark Stop button color is already accepted; do not redesign it.

## Never change

- Do not redesign/restart MAINLINE-1 or alter the frozen audio baseline.
- Do not change global `main`, backend/server, package identity `pro.celikom.yandex.nativeclonelab`, owner account, signer, installer/lifecycle or production release configuration.
- Do not weaken PeriodID, SLOT_B, source-reference or owner-generation guards.
- Do not uninstall, clear app data or log out the owner account.
- No new APK until source-level cause is fixed, relevant tests pass, full CI passes and the owner is ready for one private UPDATE_EXISTING test.

## First action

The full Library diagnostic has been read and mapped against the previous code. Continue from live HEAD `dfd72dd...`, inspect the A1-381/A1-382 diffs, and finish the exact MediaSession-to-current-source identity link plus Stop/Restore. Keep PeriodID, SLOT_B, source-reference and owner-generation guards intact. No new APK.