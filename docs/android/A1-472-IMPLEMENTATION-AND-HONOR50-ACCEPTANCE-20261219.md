# CELIKOM A1-472 — bounded Stop/Start restart forensics, owner v24025598

2026-12-19. Source base: A1-471 `experiment/android-a1-471-switch-diagnostic-v24025596-20261219`. Preserve exact GOLDEN v24025593 `8bd2a7cc278f32ded8a262bb14a4026bf42847b7`.

## HONOR 50 evidence and safety decision

- In A1-471 v24025596 Stop commits grant disable immediately, and zero subsequent DTO patch events are retained between Stop and Start. Start re-enables grants, seven DTO patches after Start. Audio switching still lags approximately 6–7 / 2–3 selected songs.
- `startActivity(helper)` only returned, not proof helper ever ran. Same MAIN PID 29126 remained; no OWN_HELPER durable records. A JAVA_CRASH of `OTHER_CLONE` was seen, but OTHER_CLONE is not exact helper.
- A1-472 cannot safely infer which old queued vendor playback source was heard. No verified source invalidation call exists in this handoff. **Do not force player.stop, reselect, purge vendor cache, copy audibleRequested or alter golden decoder, Cipher or FileInfo.**
- Therefore this branch implements a **NO-GO restart forensics diagnostic** rather than making an unsupported claim of an acoustic Stop/Start fix. Existing Stop/Start functional semantics remain intact.

## Minimal changes, no audio-path source mutation

1. `CelikomOwnedRestartRequest`: persist own exact helper request time and MAIN PID, clear old acknowledgement; after an explicit Start launch request, a three-second non-destructive watchdog emits `RESTART_WATCHDOG` with `HELPER_NO_ONCREATE_ACK` vs `HELPER_ACK_MAIN_STILL_ALIVE` *only if old MAIN still lives*. It cannot cause a restart, stop a player, toggle a grant or clear account data.
2. `CelikomRestartTrampolineActivity`: if and only if running in `:celikom_restart`, commit `helper_ack_token` at onCreate and emit `HELPER_ONCREATE_ACK`. Existing one-shot PID/UID checks and termination conditions are unchanged.
3. `ExitCallsiteWitness.capturePreviousProcessExits`: scan bounded last 12 app exit records, identify exactly `pro.celikom.yandex.nativeclonelab:celikom_restart`, report only sanitized PID, reason enum and time-bucket correlation to latest explicit request; retain previous first-four general exit categories. No stack, token, song ID, URL, credentials.
4. `ci/owner_2025_lspatch2_namespaced_clone_arm13.py`: exact branch/version allowlist retains A1-471 v24025596 and grants only A1-472 v24025598 (UPDATE_EXISTING).
5. `ci/test_a1_472_restart_forensics_contract.py`: exact GOLDEN protected audio-file byte-parity and new helper attribution contracts.
6. Dedicated private-owner CI workflow `.github/workflows/android-a1-472-switch-restart-private.yml`, with synthetic JVM, compile, manifests, signed outer DEX and package provenance gates.

## Emergency high-version rollback must exist before device trial

Branch `recovery/android-a1-472-failsafe-golden-24025599-20261219` derived from approved A1-471 v24025597 exact-GOLDEN-audio failsafe. Dedicated signed workflow `.github/workflows/android-a1-472-golden-recovery-private.yml`; v24025599 built with the same owner signer, install mode UPDATE_EXISTING, without sound code changes. Do not rely on a queued or failed workflow as a finished APK.

## Decision matrix after owner diagnostics

- `RESTART_WATCHDOG=HELPER_NO_ONCREATE_ACK` + exact `OWN_HELPER_EXIT_REASON=JAVA_CRASH/INIT_FAILURE` aligned in time: helper process startup path likely failed before our Activity onCreate. Need exact device logcat or targeted isolated process bootstrap correction; never assume vendor queue explanation alone.
- `HELPER_ONCREATE_ACK` + `MAIN_PID_REJECTED` or `ABORT_*`: own helper reached onCreate but failed a safety gate. Inspect exact enums; do not bypass identity or one-shot.
- `HELPER_ONCREATE_ACK`, `MAIN_PID_VERIFIED`, `MAIN_TERMINATION_REQUESTED`, `LAUNCHER_START_ACTIVITY_RETURNED`, new `PROCESS_MODE_LOADED` on different PID: verified controlled restart, then compare acoustic source switching. No sound proof without listening.
- `RESTART_WATCHDOG=HELPER_ACK_MAIN_STILL_ALIVE`: reached onCreate but main never exited within bounded window; correlate subsequent helper events or exact process exit.
- No helper crash and no ack: launch may be rejected or delayed by Android; no claim of root cause.

## HONOR 50 owner acceptance (if both signed APK artifacts pass)

Install 24025598 **over** existing app (never uninstall/clear data). If v24025599 recovery has not completed PASS and been inspected, **do not deploy experimental APK**.

1. Before buttons: first play «Как в 2010-м», 3–4 fresh approved songs, previous track and a no-CELIKOM-version track. Confirm no silence and normal original fallback.
2. Stop; select 5+ new/repeated songs and record the real sound, not only UI. Start; select 5+ new/repeated songs, observe whether application minimizes/restarts, and check account stays signed in.
3. Export diagnostics after both transitions in same session. Exact fields: `RESTART_WATCHDOG`, `OWN_HELPER_EXIT_IDENTITY`, `OWN_HELPER_EXIT_REASON`, `OWN_HELPER_EXIT_REQUEST_JOIN`, `HELPER_ONCREATE_ACK`, `MAIN_PID_VERIFIED`, `MAIN_TERMINATION_REQUESTED`, `LAUNCHER_START_ACTIVITY_RETURNED`, `PROCESS_MODE_LOADED` PID changes, owner Stop flag and FileInfo grants. Note which songs were fresh vs repeated.
4. If initial audible CELIKOM regresses, account resets, app crashes, or switching remains unpredictable, **NO-GO**; restore with verified 24025599 in-place. No public release, no integration/GOLDEN merge.

**Status:** source changes committed, sound fix NOT CLAIMED, CI and owner runtime independently required.
