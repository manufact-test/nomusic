# CELIKOM Android A1-477 — HONOR 50 v24025602: exact first-read evidence and targeted export repair

**Date:** 2026-12-19. **Status:** A1-477 private diagnostic export correction; **P0 Stop/Start audible convergence remains NO-GO without phone re-test**.

## Input and proven control boundaries

User provided local/private diagnostic `CELIKOM-A1-Diagnostics-1797702216222.txt` (3,931 lines). Never commit its raw contents or user private information into GitHub.

Recent actual v24025602 attempt:
- Main process PID **14746** loads mode/start; at `1797702097303` Stop UI tap, then `1797702097308` `STOP_CONTROL_COMMITTED; enabled=NO; owner_epoch=2; NO_CURRENT_PLAYER_RESELECT`.
- At `1797702143241` Start UI tap, `START_MODE_APPLIED`; `RESTART_GATE=PERSISTED_AND_AUTHORIZED`. Helper PID **17459** records `HELPER_ONCREATE_ACK`, `MAIN_PID_VERIFIED`, `MAIN_TERMINATION_REQUESTED`, `LAUNCHER_START_ACTIVITY_RETURNED`. New main PID **17532** starts `1797702145565` with persisted `mode=START`. **This confirms the existing full Start restart again; leave helper unchanged.**
- The prior durable source proof was saved on the Stop and Start UI boundaries (96 read/open events; exactly 48 positive-read events). Before Stop: 24 positive reads with 22 `KIND_UNKNOWN` and two `KIND_CELIKOM` on unbound alternate sources. Between Stop and Start: **24 positive reads** from sources 14–17, all `OPEN_STOP`, `READ_STOP`, `owner_epoch=2`, `KIND_UNKNOWN`; selected sources 14/17 have `BIRTH_EPOCH_2` and `JOIN_EXACT`. In the **retained** subset, none has `KIND_CELIKOM` after Stop, and no selected object with `BIRTH_EPOCH_1` was seen opening/reading in Stop mode.
- This is evidence against the simplistic explanation that *every* post-Stop wrong song comes from an old selected DataSource. **`KIND_UNKNOWN` never means proven original**, and the witness was capped. Need owner hearing + exact source identities to diagnose remaining tracks.
- New main process post-Start has nine `DTO_PATCH=APPLIED` in its bounded audit, but no exact DTO→decoder correlation.
- A few early real Exo `open()` events explicitly report `CURRENT_CHILD_PERIOD_FACTORY_NOT_ATTESTED` / `CURRENT_SOURCE_NOT_ATTESTED`; later one selected child reports `DEFERRED_ADMISSION_REJECTED` (see original diagnostics around lines 389–394 and 512–520). These are not safe authorizations for forcing source replacement. The existing native alternate route's aggregate counters show **ALT_EXO_OPEN_0** and **ALT_EXO_READ_0**. Do not retry the old unproven alternate admission or put `stop()`/`seek()` into the playback path. A1-476's first positive read strings were truncated in hot event output; their full in-RAM copy was NOT flushed when owner exported, because A1-476 flushed only on Stop/Start taps. This is a **proven instrumentation defect** which blocks proving wrong-first-songs after Start.

## Exactly what A1-477 changed

Branch: `experiment/android-a1-477-source-read-export-v24025603-20261219`.

1. At authorized owner `exportDiagnosticReport` on the **UI thread**, before `saveDiagnosticReportToDownloads`, persist bounded RAM `ModeTransitionSourceReadWitness.drainForModeBoundary()` into the already-existing durable private mode trace, using origin `OWN_UI_EXPORT`. No audio callback performs disk I/O. Old pre-Start source read witness survives a real PID restart via the established UI mode-boundary flush; new post-Start source read witness now survives through export.
2. Restrict duplicate source opens to **three open/positive-read pairs per exact DataSource, setter generation and mode epoch**. Previously 48-event/epoch limit could be exhausted by repeated opens for one source. Preserve up to three reopens, and reset on new selection generation or mode epoch. No player/decoder reads are altered.
3. For an exact UC2 URI matched to a successfully patched CELIKOM FileInfo URL, record a **process-local ordinal of that FileInfo patch and patch epoch** in the diagnostic. No raw track ID, URL, token or bytes are written. `UNKNOWN` still means unresolved source identity and cannot prove Yandex original.
4. Existing GOLDEN byte-compare tests, A1-474 framework helper tests, independent JVM witness tests, owner-only version/signature/update-only packer and new source-export test gate the build. No Cipher, AudioTrack, FileInfo response patcher, account, original vendor code, queue mutation, seek, native stop or restart helper changes.

## Safe versioning and fallback without creating another GOLDEN

**Experiment versionCode 24025603** intentionally equals the already saved signed, higher-number **GOLDEN Recovery 24025603** and exceeds installed experiment 24025602. Both use the same persistent owner signing identity and package. This avoids creating another recovery APK and should permit reinstalling the previous same-versionCode recovery over the experiment as an update, subject to the HONOR 50 installer's normal policy. Do not equate the different files because versionCode matches: distinguish them by artifact name, build commit and APK SHA-256. Do not overwrite or rename the historical recovery archive. **No new GOLDEN was built.**

## Phone-owner test and next real repair

If CI creates a signed A1-477 APK, install it over 24025602 without clearing data, verify the existing full Start restart, listen to ~5–10 fresh selected songs after each Stop and Start and record *actual audio* per selection. Export diagnostic **after Start** to capture `A1_476_DURABLE_SOURCE_READ;origin=OWN_UI_EXPORT`. Correlate source selection generation, birth/open/read owner epochs, exact owner patch ordinal and the owner's observed correct/wrong audio. This should distinguish stale source reuse, new unknown vendor stream and fileinfo patched actual byte consumption.

**NO-GO** to a speculative intervention in previously prepared sources until a specific selection+open+first-positive-read+owner-heard-sound mismatch is demonstrable. The user's immediate goal is audible Stop/Start convergence; an approved build-only diagnostic repair alone does not achieve that.

## Verified signed build — A1-477 experimental owner APK

- Both GitHub Actions jobs **SUCCESS**: [run 50519533892](https://github.com/manufact-test/nomusic/actions/runs/50519533892), signed private owner-only artifact [17322811012](https://github.com/manufact-test/nomusic/actions/runs/50519533892/artifacts/17322811012).
- Build source commit: `d3de00c3eb0edb69568c563c54f5d9a6aa537dc9`; the later commits in this documentation are not a different APK.
- Signed update-existing only APK filename: `CELIKOM-A1-477-24025603-STOP-START-RESTART-TEST.apk`.
- Size: **72,056,870 bytes**. APK SHA-256: `e66c25cc82d39b0d7e516d14462ee23e440d8df899b91a84dbe7952cbef73674`. ZIP archive digest `2e20d14c6cd4a4a86fbb5381a697747ef4e45d53131cc650b6df7650d3aba886`.
- Verified build provenance: `source_version_code=24025603`, package `pro.celikom.yandex.nativeclonelab`, signer SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`, owner signer verified and `UPDATE_EXISTING`. Native runtime and actual owner hearing **NOT TESTED**.
- Independent inspection of delivered APK found embedded LSPatch module `assets/lspatch/modules/pro.celikom.a1exitwitness.apk`, with `classes3.dex` containing the witness, `OWN_UI_EXPORT`, `A1_476_DURABLE_SOURCE_READ`, `PATCH_EPOCH_`, export hook and the unchanged Start helper. This is presence evidence, **not acoustic confirmation**.
- A1-477 is NOT a new GOLDEN and NOT a confirmed audible repair. Historical GOLDEN 24025593 (commit `8bd2a7cc278f32ded8a262bb14a4026bf42847b7`) and previous v24025600 working full-restart experiment remain untouched. Existing signed Recovery 24025603 unchanged.
