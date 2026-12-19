# A1-464 — shadow Stop / manual Start restart — controlled owner private candidate

Date: 2026-12-19. Experimental branch only:
`experiment/android-a1-trampoline-feasibility-20261219` from immutable GOLDEN
`09d8a1e3c445b060bcab94e392a094c506823627`.
Original `integration/android-a1-main-app-fixes-20261219` and
`recovery/android-a1-v24025588-golden-source-20261219` must stay identical to GOLDEN.

## What was implemented

1. **Stop:** persists manual_stop, sets `NativeOwnerControlPlane.audibleRequested=false`; signed grant producer/cache and authenticated backend keep running. Incoming original FileInfo response is returned **unmodified** because `grantForFileInfoResponse` refuses when audibleRequested false. No Player.stop, seek, new player, vendor Dex patch, or spoofed grant. Stops still affect *new sources*, not already-prepared decoder buffers.
2. **Shadow prefetch:** on Activity resume (including manual Stop), if owner session exists, `autoStartOwnerIfSession` can verify with server and activate existing backend, but audible gate remains false. Original publisher FileInfo TrackId request can be prewarmed by existing 3-worker grant cache. No acceptance granted solely from stored refresh token.
3. **Manual Start:** `startFromOwnerTap` is separate from auto-start after login/verify. Only a **direct tap** arms one-shot restart, and only after `control.audibleEnabled()` confirms actual server-verified activation. A stale/cancelled intent cannot trigger restart; Stop cancels token and in-flight manual request.
4. **Restart:** `CelikomOwnedRestartRequest` requests a NONEXPORTED Activity in own process `:celikom_restart`, requires foreground main and exact clone package; `CelikomRestartTrampolineActivity` checks once-only prefs token, own UID, and exact original main PID, kills **only** that main PID, stays in foreground and relaunches original launcher. Manual Open fallback on OEM rejection. It does not kill Passport or other processes.
5. **Packaging:** ONLY with `CELIKOM_A1_RESTART_TRIAL=1`, exact experiment GitHub branch, `CELIKOM_A1_BUILD_ONLY=1`, `versionCode>24025589`, and `ALLOW_FRESH_INSTALL=0`. APKEditor changes only outer clone base manifest to append owned Activity. One isolated standalone own-host DEX generated with Android SDK is added to the **final combined cloned outer APK**, never the signed vendor XAPK nor `assets/lspatch/origin.apk`. Zipalign and original persistent owner signer verify all existing source members (except regenerated own APK signature metadata) byte-identical.
6. **Version** `24025590`, expected same package `pro.celikom.yandex.nativeclonelab` and original installed owner cert SHA256. One owner-private test-only APK, no public release, no store publication.

## Actual checks so far

- Isolated synthetic Android 12 new-process cold restart [CI 50480541872](https://github.com/manufact-test/nomusic/actions/runs/50480541872) **PASS**; synthetic only.
- Original publisher signed 16-split process topology [CI 50479822079](https://github.com/manufact-test/nomusic/actions/runs/50479822079) **PASS**; three media-named services all main process.
- Experiment own host Activity DEX compile and additive ZIP+manifest verification [CI 50480158061](https://github.com/manufact-test/nomusic/actions/runs/50480158061) **PASS**.
- A1-464 static safety regressions + legacy media/UI source tests [CI 50482284097](https://github.com/manufact-test/nomusic/actions/runs/50482284097) **PASS**; build job skipped until explicit trigger.
- Full real publisher-derived source module, merged signed owner package and actual Yandex runtime **NOT YET PROVEN** when this candidate build was queued.

## Required acceptance, no false GO
Candidate build may only be called **structurally signed** after full module build, 16-split parity, original signed vendor origin byte parity, own host dex+manifest signed component, exact package/version, exact persistent cert, UPDATE_EXISTING, and current status/identity regression. Even all structural PASS does NOT prove queue/position preservation, successful LSPatch initialization in helper process, repeated NEW FileInfo for same stop-prefetched song, selected signed DTO patch, or audio on HONOR 50.

If any build/compatibility check fails: **do not publish or deliver** a candidate; inspect named failure and repair in experiment only. No fallback to Force Stop/ExoPlayer/seek/new player, no GOLDEN mutation or account reset. On HONOR50: do not uninstall or clear app data; if Android requests uninstall instead of update, refuse.

## Current ownership
Product P0 remains **OPEN** until user acoustically confirms original after Stop and CELIKOM after Start on first eligible new FileInfo while queue/position/auth survive, preferably with bounded causal events. No automatic production promotion.

## Runtime and signed packaging fixes proved during implementation (2026-12-19)

- **Actual Android 12 repeated Start:** [synthetic 2-cycle multi-DEX foreground helper #50483181071](https://github.com/manufact-test/nomusic/actions/runs/50483181071) **SUCCESS**: fresh helper PID, fresh MAIN PID and retained state on each explicit Start. A 3-cycle stress initially reported `MAIN_PID_OR_LAUNCH_SEQUENCE_NOT_CHANGED`, but synthetic-only bounded log exposed two `MAIN_READY` on the **same old PID before any Start** (launcher + explicit `am start`). Old verifier incorrectly treated those as successive restarts. Changed `verify_log.py` to anchor every cycle to `START_CLICK`, `HELPER_CREATED`, verified original PID, `MAIN_RELAUNCH_REQUESTED`, and the first new `MAIN_READY`; third-cycle new run [#50483884162](https://github.com/manufact-test/nomusic/actions/runs/50483884162) was pending at edit time.
- **Native helper safety:** helper self-exit is now permitted only if `Application.getProcessName()==package+":celikom_restart"`; abort under a misregistered Activity **cannot kill MAIN**. Launcher reuses top via `FLAG_ACTIVITY_SINGLE_TOP`. Stop/failed auth clears the one-shot Start intent; a later login cannot trigger surprise restart. Mode `manual_stop` is persisted via synchronous commit before MAIN death.
- **Real private build first gate:** full 16-split pinned XAPK + real CELIKOM Java module compiled and Passport/legacy source checks passed before private build failed at an incorrectly escaped shell continuation in DEX compile. Fixed.
- **Concrete real package fault and root-cause test:** full clone packaging then failed `A1_463_OWN_DEX_ADDITIVE_REJECTED` after existing Passport and account source parity passed. Reproduced on privately stored, SHA-verified GOLDEN APK with **6587** source entries: writing a live source `ZipInfo` directly to a destination mutates its `header_offset` in Python `zipfile`, and re-reading its original source then fails `BadZipFile`. Fixed by `copy.copy(info)` when calling `writestr`; verified on the same 72MB GOLDEN: **6587 of 6587 original entry content bytes unchanged**, one own classes2.dex added, no CRC errors. Regression via a synthetic **nonseekable / bit-3 ZIP data descriptor** fixture is CI [#50483762334](https://github.com/manufact-test/nomusic/actions/runs/50483762334) **SUCCESS**. This does not itself prove owner-signed output or Yandex runtime.
- **Current corrected FULL private candidate build** [#50483789481](https://github.com/manufact-test/nomusic/actions/runs/50483789481), source commit `a74d75f942fb304a43d97d0bf3f6d11b3366bfdc`, running after passing prebuild safety checks. It is the only candidate to release if all mandatory signed/host/vendor parity and same-cert UPDATE_EXISTING gates pass; earlier attempts must not be delivered.
- No HONOR50 owner audio PASS until the person installs the correctly signed v24025590 as an **update only**, checks Stop ORIGINAL at fresh FileInfo, Start cold own-process restart, subsequent CELIKOM audible, repeat Stop/Start, queue/position/account, and sends bounded diagnostics.
