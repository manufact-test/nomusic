# A1-284 — BETA99 HONOR 50: positive ALT read cannot see renderer-attached SLOT_B; BETA100 owner SLOT_B readonly reason
Date: 2026-12-07. Repo `manufact-test/nomusic`, branch `experiment/android-a1-metrica-init-state-observer-arm13-20261112`.
Private owner diagnostic: `CELIKOM-A1-Diagnostics-1796642042679.txt` (filename only; NEVER commit the TXT).

## Actual BETA99 owner evidence (NOT an audible success)
HONOR 50 owner reports **alternate sound NOT heard** after BETA99. Diagnostic build `A1_BETA99_2010_OWNER_ALT_READ_TIME_SOURCE_READONLY_NATIVE_EXO_TRIAL_20261207`, quality `WRITE_FAILURES_0_CONTEXT_BUFFERED_111_CONTEXT_MISSING_0_CONTEXT_PENDING_0_FILTERED_0`. Rotated local logs exist, so prefer bounded summary and explicit ordered audio trace.

- Original source `SESSION_1`: S01–S07 SAME_SELECTION, S08 MISSING. Current child and original source/factory/nested DataSource refs SAME, setter epoch SAME/LATEST; original first open `ORIGINAL_OPEN_RETURNED`, spec WHOLE_START, `UID_PARENT_PAIR=MODE0_UID_PAIR_CURRENT_SECOND_EXACT_FACTORY_CHILD_READONLY`, `ARM_GATE=ARMED`.
- `DATASOURCE_ARMED=ONE`, `AUDIO_OPEN=ONE`, `AUDIO_READ=SEQ_40_COUNT_29379`, `ALT_CLOSE=ONE`, ALT failures NONE. **This proves that the alternative source returned positive reads, not that selected renderer consumed them.**
- `B99_ALT_READ_PROBES=MANY` (15 geometric probes on reads 1..16384), `B99_ALT_READ_NO_CURRENT_SLOT=MANY`; **every other B99 outcome NONE** including SAME_CURRENT_DATASOURCE, DIFFERENT_CURRENT_DATASOURCE, PERIOD_MISSING, SOURCE_UNLINKED and PROBE_UNAVAILABLE.
- Current renderer later has SLOT_B attach and -4 sample observations, but exact target S08 remains MISSING; `LIVE_PERIOD_OTHER_SOURCE_OTHER=MANY`, `B98_PRESTART_MINUS3_ALT_NO_ROUTE_CURRENT=ONE`, `B98_PRESTART_MINUS3_ALT_DATASOURCE_UNRESOLVED=FEW`; `SOURCE_FIRST=NOT_CONNECTED`. Codec AAC aggregates do not identify the decoder fed by the ALT source.
- Audio ordered trace `ALT_CLOSE SEQ_29419`; current renderer witnesses occur later `SEQ_29427+`. **Neither `NO_CURRENT_SLOT` nor the ordering alone proves a different source, prefetch, or the real selected decoder.**

## Exact discovered limitation in BETA99 code
`NativeRendererStreamEvidence.onB99PositiveAlternateRead` looked for current SLOT_B only among weak `liveQueueLinks` recorded when renderer attach was witnessed. At ALT read with no such current link, it unconditionally classified `NO_CURRENT_SLOT`. That is NOT equivalent to checking the original Player's current engine queue pointer: it may be absent, present before attach, stale/other, or simply not yet observed.

## BETA100 source-only change
- New BETA100 diagnostic **never changes selected audio routing/guards, always read-only**, and only runs at B99's existing 15 positive-read probes when B99 sees NO_CURRENT_SLOT. Commit introducing the logic/tests: `c52899c650c30879dc29c810fccd42b66907c886`.
- Resolve only the source-owned original publisher Player engine recorded after the successful original source setter in the current epoch; inspect its exact `engine.queue.SLOT_B` via already-known fields (no new hooks). Distinguish no attach history vs unmatched attach, no engine vs no owner slot, different current PeriodID, missing/other current original source, unavailable Stage B source, same/different exact ALT DataSource, slot/source changed after callback. Recheck exact PeriodID/source and owner epoch; no IDs, bytes, PCM or second player. `B100_NO_SLOT_*` outputs do **not** become B99 SAME_CURRENT, S08 or SOURCE_FIRST.
- Synthetic tests cover an exact owner-slot ALT DataSource match without renderer attach (still NO AUDIO PASS), owner slot absent, other source and changed PeriodID. Preserve negative Next/seek/current-source discipline.
- Coherent prospective BETA100 build markers, APK output filename and workflow/test expectations updated in source commit `1f529f97ec57a8af9459459f70d63c7060713c9e` (source CI on this SHA must be checked; DO NOT assume CI PASS yet).
- BETA99 positive ALT-reading code and BETA99 owner one-time DRAFT export remain untouched historically. BETA99 permission used by [Actions #47804249200](https://github.com/manufact-test/nomusic/actions/runs/47804249200); old private DRAFT ID `472171518` remains unpublished.

## STOP / NEXT
BETA100 is **SOURCE ONLY**, **no new owner export approved**. No `[export-beta-audio]`, no new APK or DRAFT, no publication, no FRESH_INSTALL, no account/app data loss. Await final exact BETA100 CI; if PASS, an **additional explicit single-use owner authorization** is required before one private unpublished owner-only BETA100 DRAFT export. Persistent owner signer + UPDATE_EXISTING only. Test on HONOR 50 only after owner consent and signed artifact verification, then check `B100_NO_SLOT_*`, `B99_ALT_READ_*`, selected renderer, S08, SOURCE_FIRST, original `AUDIO_OPEN/READ` and acoustic result. Do not infer success from the new counters. Keep #120/HOST0, A1-204, `SOURCE_FIRST_BATCH_READ_ONLY=true`; no architecture change, no #170 APK, no Windows changes.


## Owner's BETA100 export authorization and exact run (2026-12-07)
Owner explicit: **«разрешаю делай»** for one BETA100 private, unpublished owner-only DRAFT APK export. This authorizes **one attempt only** and supersedes the earlier "NO BETA100 authorization" note above. Source+consent commit `bcbbf616ddc3fe61a89b584c29e5982af159096f` (README-only change; no audio code change) contains exactly one `[export-beta-audio]` marker. The one authorized GitHub Actions run is [#47809645827](https://github.com/manufact-test/nomusic/actions/runs/47809645827) attempt 1; JVM gate PASS, native ARM13 and private draft delivery **not yet verified at record time**. No second export/rerun without new owner authorization. Verify its final conclusion, PERSISTENT_OWNER_SIGNER, UPDATE_EXISTING, draft status and actual asset SHA before any APK download link; acoustic swap remains unverified.


## BETA100 owner export attempted; native boot gate failed — NO APK (2026-12-07)
The ONE separately owner-authorized push [Actions #47809645827](https://github.com/manufact-test/nomusic/actions/runs/47809645827), source `bcbbf616ddc3fe61a89b584c29e5982af159096f`, completed **FAILURE**. `jvm-issuer-proxy-contract` PASS; native guest Android13 **failed before boot twice**:
```
NATIVE_ARM13_GUEST_BOOT_ATTEMPT_FAILED attempt=1 reason=GUEST_EXITED_BEFORE_BOOT guest_exit_code=129 log_signal=ANDROID_BOOT_LOG_UNCLASSIFIED issuer_apk_installed=false
NATIVE_ARM13_GUEST_BOOT_ATTEMPT_FAILED attempt=2 reason=GUEST_EXITED_BEFORE_BOOT guest_exit_code=129 log_signal=ANDROID_BOOT_LOG_UNCLASSIFIED issuer_apk_installed=false
CONTAINER_ARM_ANDROID_TWO_CLEAN_BOOT_ATTEMPTS_FAILED owner_phone_touched=false vendor_apk_installed=false
```
Fail-closed gating skipped signer/phone APK delivery; **NO BETA100 DRAFT and NO BETA100 APK**. No acoustic result. Prior same-source CI run #47808853272 successfully booted the identical ARM13 guest script on a different runner, so this may be CI host instability; precise root cause not demonstrated. Existing #47808853342 native trial status should be checked independently for useful CI evidence, not treated as an export. **DO NOT run new `[export-beta-audio]`, rerun failed job, use `workflow_dispatch export_diagnostic_apk=true`, or publish without a new explicit owner permission.** No workarounds by bypassing ARM13 or signing gates. Investigate guest startup separately if repeated.
