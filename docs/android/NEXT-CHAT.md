# CURRENT HANDOFF — CELIKOM Android A1 / A1-384

Дата: 11.12.2026

**Repository:** `manufact-test/nomusic`  
**Branch:** `experiment/android-a1-metrica-init-state-observer-arm13-20261112`  
**Latest Android code HEAD:** `3768627767812a278d109e36bed2b25491ac5fec`  
**Branch HEAD:** check the live branch ref before every write; this handoff snapshot was prepared from `0a94e33ba1f73cf3845a3cfd4fcaea75a905b0a0`.  
**Owner-accepted audio baseline:** `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261` — FROZEN.

## Main instruction

Continue A1-384 from the current code. Do not restart the investigation, redesign MAINLINE-1, or change accepted decisions without concrete evidence. The owner explicitly asked to stop cycling through broad diagnostics and deliver a working private update APK.

Read:
1. `docs/android/A1-384-IMPLEMENTATION-AND-OWNER-APK-STATUS-20261211.md`
2. `docs/android/A1-383-CODE-FIRST-STOP-RESTORE-EXACT-IDENTITY-OWNER-APK-HANDOFF-20261211.md`
3. `docs/android/A1-380-OWNER-DIAGNOSTIC-TRACK-IDENTITY-STOP-RESTORE-LOGO-20261211.md`
4. `docs/android/A1-376-CURRENT-CODE-STATE-AND-OWNER-APK-HANDOFF-20261211.md`
5. `docs/android/CELIKOM-A1-OPERATING-RULES-AND-ROADMAP-20261210.md`
6. `docs/android/A1-337-MAINLINE-1-MUSIC-AND-CONTROL-DISPATCH-MAP-20261210.md`

## Owner result

A1-378 was rejected and must not be reinstalled. The owner reported:
- Correct song title in CELIKOM and Android shade, but the app still says unknown.
- Suggest/Upload offered a duplicate for a song already in CELIKOM.
- Stop did not stop replacement playback.
- Restore original did not restore original Yandex audio.

The full diagnostic is already in the owner's private Library and its relevant findings are recorded in A1-380. Do not ask for it again or begin a new broad diagnostic cycle.

## Code changes already committed

- A1-381/A1-382 remain in place, including playing-MediaSession selection and metadata-revision identity.
- `2cf8a29bf1f4732d482b2946fd99c5cbd586895e` — A1-384 implementation: grant-to-revision binding, native duplicate guards at Suggest/Upload boundaries, monotonic approved/pending state, exact-session Stop, Restore request plus guarded source reprepare/retry, and regression tests.
- `0aa269009067a27b90c4fe7c43214830056f4edd` — old-revision grant is invalidated and re-resolved when the same Track ID arrives with a new metadata revision.
- `3768627767812a278d109e36bed2b25491ac5fec` — playback commands additionally require the exact current metadata snapshot revision.
- `0a94e33ba1f73cf3845a3cfd4fcaea75a905b0a0` — owner APK delivery test expects the A1-384 filename.
- `ba2bb69a013900733b998a3d4f58c57225dedfca` and `8137dec922b4efa8060bcc090ced16ca482cac50` — CI contract now requires exact-session Pause/Stop and guarded Restore rather than prohibiting real Stop.
- `790b89231cf51be5a848c699f0f8ba2ef6e1f0cc` — private owner-test packaging renamed to A1-384 with focused Russian instructions. No APK has been exported yet.

## CI state at last verified check

- Account/UI security contract #94: PASS.
- Renderer observer JVM regression #810: PASS.
- A1 #170 read-only module compile #426: PASS.
- Targeted ARM13 owner-test #1444: in progress on the latest code. Previous #1437 was NO_GO; do not call ARM13 PASS unless a later run actually passes.
- x64 full private module compile #140: queued.
- No owner APK has been delivered. The A1-384 package workflow must retain signer, DEX, source-safety and UPDATE_EXISTING gates.
- FileInfo response recognition remains strict; no arbitrary HTTP 200 or unknown DTO is accepted. Duplicate blocking uses the exact-revision verified grant path.

## What remains

1. Confirm latest code compiles and required tests, DEX and signer checks pass.
2. Validate the FileInfo/Resolve grant path still uses strict response recognition; do not accept arbitrary HTTP 200 or unknown DTOs.
3. Confirm exact-session Stop, Restore original and Start/Resume behavior through the existing guarded MAINLINE-1 path. Do not weaken Track ID, setter generation, PeriodID, SLOT_B, source reference or owner-generation checks.
4. Only after mandatory gates pass, use the existing pipeline for one private A1-384 UPDATE_EXISTING APK with SHA256, provenance and `README-A1-384-RU.txt`.
5. If ARM13 remains NO_GO, use only the already-supported explicit owner-test exception if its exact acceptance conditions pass. Label it `NO_GO_MANUAL_OWNER_TEST`; never convert it to PASS or claim audio proven.

## Owner's focused test

One track only:
1. Confirm the song is recognized and duplicate Suggest/Upload are unavailable.
2. Play replacement and press Stop.
3. Press Restore original and confirm the original is audible.
4. Press Start/Resume and confirm replacement starts again.

Do not ask to replay the full album, change VPN/mobile network, resend diagnostics, uninstall, clear app data, or install A1-378. Preserve frozen baseline `3be79da...`, MAINLINE-1 architecture, package identity, signer, account and backend. No public release.
