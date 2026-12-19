# A1-465 — HONOR 50 owner report: A1-464 private v24025590 FAIL — no audible CELIKOM substitution

**Date:** 2026-12-19. Source: direct HONOR 50 owner report and diagnostic
`CELIKOM-A1-Diagnostics-1797682463132.txt` (3232 lines). This is actual owner runtime data,
not a synthetic Android12 lifecycle test. **Verdict: OWNER FAIL / AUDIO P0 OPEN.**

## User-observed behavior (do not rewrite as PASS)

- Fresh install/update of private `24025590` into existing CELIKOM clone; when Start initially appeared ON, **original Yandex sound only**, no CELIKOM substitution.
- Owner pressed Stop, then Start; Yandex appears to start/reopen, **but CELIKOM audio was absent BEFORE any button action**. No assertion that Stop/Start worked.
- Do not ask owner to repeat the identical button ritual as a solution. Do not equate signed CI success with audio compatibility.

## Evidence from attached bounded diagnostics

The file explicitly identifies `V24025590` on lines 614, 768 and 926.
The main Yandex hooks are registered on lines 64-106; `MAINLINE_OWNER_AUTO_START;ENABLED`
line 312, `ALREADY_ENABLED` lines 531, 554. The backend **was enabled**;
this is **not** audio-route evidence.

Signed grants DO exist:
- `PREFETCH REQUESTED/STARTED`, `RESOLVE APPROVED`, `SIGNED_GRANT VALIDATED`,
  `AUDIO_RANGE VALIDATED`, `GRANT_CACHE COMPLETE_ACCEPTED` lines 359-402
  and again 565-613, 681-694, 849-877.
- These grants do not prove an original response was patched or a new audio
  stream was attached; several are for prefetch/probed other tracks.

**Critical missing result**:
- `AUDIO_FCK_FILEINFO_REPLACEMENT;EXPORT_SUMMARY;NONE` line 1146,
  `FILEINFO_REPLACEMENT_MISSES;FEW` line 1150.
- `MAINLINE_AUDIT_CORE; ... DTO_PATCH_0 ...` line 1284.
- `AUDIO_STAGE_B_STATUS;CELIKOM_REPLACEMENT;NOT_CONNECTED` line 1611.
- `AUDIO_MAINLINE_1_LEGACY_COUNTERS;GRANT_ADMITTED;NONE`,
  `DECISION_ALTERNATE;NONE`, `DATASOURCE_ARMED;NONE`,
  `AUDIO_OPEN;NONE`, `AUDIO_READ;NONE` lines 1239-1244.
- Original FileInfo correlation: `REQUEST_TRACK_UNSEEN` and
  `NO_CURRENT_SOURCE` lines 465-480; `RESPONSE_GRANT LOOKUP` but
  `NO_PENDING_START_RESOLVE`, second `RESOLVE NOT_FOUND`,
  `FILEINFO_GRANT UNAVAILABLE`, original DTO retained lines 481-494.
- Repeated UI exact `FileInfo` binding `NO_MATCH` is read-only UI identity
  evidence, **not automatically an audio DTO veto**, as implementation expressly says.
  Status `APPROVED` lines 636-641 is **STATUS_ONLY / CATALOGUE_STATUS_ONLY**:
  it cannot prove the music playback audio is substituted.

Manual button and process restart:
- `CUSTOMER_PUBLISHER_TRANSPORT;STOP` lines 649, 960, 963.
- `START` lines 800, 1068.
- `OWN_FOREGROUND_RESTART;OWN_FOREGROUND_RESTART_REQUESTED`
  lines 818, 1086. These represent accepted **request** only, not verified
  helper termination / new MAIN PID / new FileInfo.
- Android `ApplicationExitInfo` reports **two** `JAVA_CRASH` events in
  `OTHER_CLONE` auxiliary process (lines 1118-1123) and `MAIN OTHER OLDER`
  (1124-1126); helper crash is a plausible hypothesis, **not yet proven**.
  No helper PID, exact uncaught stack trace, or relaunch causal chain included.

## What this tells us, and what it does NOT

- We have an actual real-device **NO-GO** for A1-464 as working Start/Stop.
  Authentication / network / catalog availability are not the core blocker;
  the selected original FileInfo response never obtained a usable exact grant.
- Current diagnostics do **not** establish that the isolated own-process
  helper actually succeeded or caused same-song fresh FileInfo after Start.
- We cannot claim that the new shadow gate alone caused the failure or that
  GOLDEN would reproduce it on this same track; no side-by-side GOLDEN audio
  trace was supplied. The fresh installed v24025590 no-substitution is still
  definitive owner failure for the new candidate.
- Synthetic three-round Android12 helper PASS and signed APK parity PASS
  remain valid **structural** test results, but are insufficient for P0.

## Safety decisions / next practical work

1. **Reject v24025590 as release/functional answer.** Do not reuse as
   owner-accepted, do not merge experiment into GOLDEN.
2. Keep `integration/android-a1-main-app-fixes-20261219` and
   `recovery/android-a1-v24025588-golden-source-20261219`
   byte-identical to GOLDEN `09d8a1e3c445b060bcab94e392a094c506823627`.
3. If an installable rollback is necessary, rebuild the **exact working GOLDEN
   source** with *newer* same-signed versionCode (greater than 24025590)
   using `UPDATE_EXISTING`; no uninstall, no clearing data. This is a
   separate baseline recovery action and must pass full parity and owner test.
   Do **not** suggest installing lower versionCode 24025588 over 24025590.
4. Any future controlled-restart trial must first prove **audible CELIKOM**
   on the initial ON state without relying on restart, then prove signed
   FileInfo DTO PATCH for the first eligible source after restart, then
   demonstrate original Stop, return to CELIKOM Start and account/queue state.
5. The current diagnostic alone is insufficient to fix the verified
   FileInfo-grant correlation; avoid restarting old large reverse-engineering
   searches blindly. Require a small causal reproduction within the
   experiment if further work is authorized.
