> **Delivery addendum / 28.12.2026:** после этой P0/P1 записи владелец явно разрешил выпуск приватной диагностической версии. **100.51 / 24025679 UPDATE_EXISTING построена**, owner [run #52270697657](https://github.com/manufact-test/nomusic/actions/runs/52270697657) **SUCCESS** (оба job); один APK 72 650 790 байт, SHA-256 `ce45ed00cc6a095ec3130ee2f6f256dbe088f93ec1b620e2911dff94d7e9eb22`, signer SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`, artifact ID `18039994235`, direct owner APK `CELIKOM-A1-585-10051-UPDATE_EXISTING.apk`. A1-562 [SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/52271091088), A1-563 [SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/52271091098). **Original s1 proof root cause remains unresolved; no HONOR 50 runtime PASS.** All earlier “no APK” statements below describe the P0/P1 checkpoint *before* this delivery. Stable, OTA and Floki unchanged.

# CELIKOM — A1-585 / 28.12.2026 — P0/P1 implementation, runtime root cause still open

Repository: `manufact-test/nomusic`, branch `main`.

## Safety and evidence

Original HONOR 50 100.50 / `24025678` diagnostic `CELIKOM-A1-Diagnostics-1798449894661.txt` showed s1 without preserved `A1_583_SOURCE_PROOF_CAPTURED`, while s2–s8 were captured; returning to the same song proved ID-B `1944608` and GET `PENDING`. Exact first-source cause **cannot** be determined due to the missing 499-event diagnostic segment; source identity, selected item, signed A1-513 and live owner have not yet been individually resolved for s1. No runtime PASS.

Code review identified a **separate deterministic fail-closed correctness gap**: in `NativeIdBStatusReadLatch.captureForStatus`, the MediaSession transition fence considered only the previously **captured** source. If actual played A never produced exact proof and B was the first captured source, B could become eligible against an old A session revision. This was *not* demonstrated to have occurred in the supplied HONOR 50 diagnostic; it is a reproducible latent case from the code. A1-583/584 fixes are retained.

## Code changes in main

Commits:
- `bf005baf5df698475450479f8ba6bf502519cbb0` — `NativeIdBStatusReadLatch.java` read-only observed-source generation fence, `NativeIdBStatusReadLatchTest.java` unproved A→B and A→B→C regressions, `ExitCallsiteWitness.java` status-only proof-gate stage/cause diagnostics and independent bounded `A1_585_STATUS_ARCHIVE`.
- `824540794ce27980936198fff48adc760a490cad` — moved A1-585 archive export into the existing A1-512 diagnostic export and restored Golden-sensitive `emitCustomerSongStatusTrace`. An attempted additional trace inside frozen `NativeCelikomBackgroundPresence` failed the strict A1-580 prebuild gate.
- `f5bc6d22389d227162970cd7073c27774ce79146` — **reverted** `NativeCelikomBackgroundPresence.java` byte-for-byte to pinned blob `bec5463f67627d6571bc234eb745d25abf85bc8a`; no protected status source change remains.
- `1def236aff41f1c97bebc6a176150878e37bb1be` — retained explicit `SOURCE_IDENTITY_UNAVAILABLE` and precise A1-513 resolution rejection status in critical read-only diagnostics.

The independent A1-585 archive preserves the earliest source/selected-item/capture events even if the bounded general session trace overflows, without raw HTTP credentials, private API payloads or user labels. Normal `CELIKOM_SONG_STATUS_TRACE` GET/response/WebView records still follow the existing protected trace and export path. This scoped work does **not** claim all seven P1 trace stages are losslessly archived: frozen protected background/status paths were not modified.

Audio core, ExoPlayer/PCM/Source/DataSource, ID-A, original exact ID-B detector A1-512/513/562, protected POST/Upload, `NativeCurrentSong`, `NativeWindowSongPresence`, WebPanel, backend/API, Windows, Extension, Floki, OTA and Stable remain unchanged. The owner gate prohibits modifying `NativeCelikomBackgroundPresence`, so no gate was weakened to force the change.

## CI, build and acceptance

Initial A1-562 source run [52268254112](https://github.com/manufact-test/nomusic/actions/runs/52268254112) failed historical Golden normalization due to a diagnostic insertion in `emitCustomerSongStatusTrace`; that insertion was removed, not whitelisted. A subsequent intermediate A1-580 prebuild gate failed when the protected Background source changed, and that file was fully restored; these failed runs are not PASS.

At commit `f5bc6d2`, owner-only prebuild validation [52268868969](https://github.com/manufact-test/nomusic/actions/runs/52268868969) **SUCCESS**, build job **SKIPPED**. At commit `1def236`, owner-only validation [52269271684](https://github.com/manufact-test/nomusic/actions/runs/52269271684) **SUCCESS**, build job **SKIPPED**.

Latest independent source-only checks were started:
- [A1-562 52269271756](https://github.com/manufact-test/nomusic/actions/runs/52269271756) — no PASS recorded at document creation.
- [A1-563 52269271668](https://github.com/manufact-test/nomusic/actions/runs/52269271668) — no PASS recorded at document creation.

No private Android 100.51 / `24025679` APK exists from this work, no signed APK hash, no `UPDATE_EXISTING` installer, no Stable/OTA/Floki publication. Do NOT report a build or runtime PASS.

## Open blockers / next allowed step

1. Confirm final A1-562/A1-563 CI results, including Golden audio, JVM/JS source proof, owner sign & account boundaries. If any FAIL, correct without weakening tests or protected code.
2. First s1 exact proof remains **unproven**. Only a new diagnostic containing the bounded A1-585 first-source events can settle whether failure was missing current Source, selected MediaItem, prepared/DataSource, A1-513 resolution, owner epoch, session revision or initial callback timing. Do not treat the identified unproved-A→B gap as proven root cause of original s1 failure.
3. Event-driven first-song proof completion and broad fast-switch runtime coverage remain incomplete. No arbitrary timers/retry storms, no session-title or publisher guesses, no new ID-B detector, no unsafe POST eligibility.
4. Only after root-cause implementation and mandatory CI success may a new **private 100.51 / 24025679 UPDATE_EXISTING** candidate be built with the pinned persistent signer. Real HONOR 50 runtime must still be validated after installation; no automatic runtime PASS.

See [A1-585 full TZ](CELIKOM-A1-585-10050-FIRST-TRACK-TRANSITION-IDB-FORENSICS-AND-IMPLEMENTATION-TZ-20261228.md) and [A1-584 handoff](CELIKOM-A1-584-10050-EXACT-IDB-SUGGEST-STATUS-HONOR50-HANDOFF-20261228.md).
