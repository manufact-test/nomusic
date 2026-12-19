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

## HONOR 50 owner A1-477 acoustic re-test — 2026-12-19 (two real reports)

User installed signed v24025603 A1-477 and supplied *two separate* diagnostic exports:
- `CELIKOM-A1-Diagnostics-1797703340280.txt` (4,117 lines) — after Stop successfully converged to **original**.
- `CELIKOM-A1-Diagnostics-1797703423871.txt` (4,339 lines) — after subsequent Start and delayed convergence back to **CELIKOM**.
This addendum summarizes private logs without committing raw diagnostics, account data, URLs or track IDs.

### Exact user-heard test (source of truth for audio)
1. Open already installed Yandex clone, My Wave non-CELIKOM track correctly shown as absent; play three approved album tracks, including «2010»: **all CELIKOM**.
2. Tap **Stop**. Reopen approved «2010» and next two approved songs: **still CELIKOM for first three**. Skip several more songs, then same three: **all original**. Export diagnostic #1.
3. Tap **Start**. White «Перезапуск CELIKOM» helper displayed, Yandex home shown and playback paused, as intended. Resume selecting «2010» and next approved song: **still original**. After several extra song selections and repeated «2010»: **CELIKOM**; next two also CELIKOM. Export diagnostic #2.
Thus **both switches eventually succeed**, but P0 instant next-track convergence is **still NO-GO**. No regression in presence display or true Start helper was reported.

### Current-mode boundary facts — do not confuse historical durable sessions
- Latest Stop `STOP_TAP` wall **1797703276146**, then `STOP_CONTROL_COMMITTED` wall **1797703276149**, MAIN **PID 20728**, `mode=STOP enabled=NO owner_epoch=2 detail=NO_CURRENT_PLAYER_RESELECT`. The first diagnostic exported ~64 s later.
- That process's retained A1-477 source evidence includes **24 positive-read events after Stop** across 13 distinct source IDs; *all* are `KIND_UNKNOWN_PATCH_0`, none a provably CELIKOM URL. Three new exact selected sources include `SRC_17_SEL_6`, `SRC_19_SEL_7`, `SRC_21_SEL_8`, with `OPEN_STOP`, `READ_STOP`, `BIRTH_EPOCH_2`. This **does NOT mean original audio was proven**, because `UNKNOWN` may represent cache/reused or uncorrelated bytes; owner heard CELIKOM initially.
- Same first report retains **9** explicit `DTO_PATCH=APPLIED` plus **30** `FILEINFO_GRANT=UNAVAILABLE` entries in the latest mainline session. Since these span the before-Stop and after-Stop phases and have bounded gaps, do not claim a per-song total, but control-plane gating is visibly active.
- Latest Start `START_MODE_APPLIED` wall **1797703343995** from PID **20728**; helper PID **22256** acknowledges full restart; fresh MAIN PID **22309** appears in second report with mode START/owner enabled. This is a true process replacement, not a cosmetic page reload. User saw white helper and paused Yandex home.
- Fresh main report retains **32 `DTO_PATCH=APPLIED` and 32 `FILEINFO_GRANT=READY`**, **zero** `FILEINFO_GRANT=UNAVAILABLE` entries. Hence initial owner-heard original audio after Start **cannot be attributed simply to missing server grants throughout this new process**. A FileInfo patch still does **not** certify that the current player decoded or output its URL.
- A1-477 **owner-export flush now WORKS**: fresh PID **22309** records 24 durable first-positive-read events on 14 distinct DataSource IDs; new per-URL patch ordinals are preserved, all `origin=OWN_UI_EXPORT`. First exact joined selected sources `SRC_1_SEL_1`, `SRC_2_SEL_2`, `SRC_3_SEL_3` are `KIND_UNKNOWN_PATCH_0`; first exact positively patched URL reads are not among those. Other sources `SRC_4,5,7,8,10,13,14` are positively matched to a CELIKOM FileInfo patch (`PATCH_1..6`) but remain `SEL_-1 / JOIN_UNBOUND`. Their exact audible selected track / decoder join is **unproven**. Later exact selected sources 9 and 12 also remain UNKNOWN.
- **Critical missing link**: the exact player-selected current song is recorded for some source IDs, while positively patched byte reads are recorded for different, currently **unbound** source IDs. This may indicate separate parent/child layers, Yandex cache/reuse, or observer coverage limitations; do **not** claim it proves one mechanism. It directly explains why a successful `DTO_PATCH` cannot be used to call a particular selected song CELIKOM. Symmetric delayed mode adoption is **downstream of mode write / FileInfo request eligibility**, but cache is still a hypothesis, not a proven culprit.
- Both mainline session logs are bounded and omit spans (diagnostic session GAP); A1-477 24-read per-mode cap preserves selected-source sample, not the complete play history. All durable log entries use flush wall time, **not time of audio read**. Do not equate exact source ordinal to human track count or assume unique one-to-one mapping.

### Next safe code decision
**Do not rebuild GOLDEN or blindly mutate Exo player, active source, queue, Cipher, playback URLs, account, renderer or Start helper.** This experiment refutes the notion that merely restarting the process or setting `owner.enabled` is enough, and shows the most productive search is the **signed vendor's source-selection / existing media-cache boundary** between a prepared selected source and actual patched URL bytes. Specifically inspect whether the original signed Yandex client reuses **persisted** audio cache for repeated «2010» across restart; do not clear user downloads or broad app caches. An actual correction is warranted only with an exact owner-authorized and regression-gated invalidation/rebinding path for the first new selection (not speculative obfuscated method scans). If not identified, mark NO-GO with above evidence rather than producing another diagnostic-only version. One next experimental fix should be evaluated on the phone with the same exact A/B steps, including first three after Stop/Start.
