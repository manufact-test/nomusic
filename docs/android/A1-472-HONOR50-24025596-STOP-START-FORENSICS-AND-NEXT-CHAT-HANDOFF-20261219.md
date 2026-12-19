# CELIKOM Android A1-472 — HONOR 50 v24025596 Stop/Start forensics and executable handoff

Date: 2026-12-19. Status: **OWNER ACOUSTIC INTERMITTENT; CONTROL-STATE TRANSITION PROVEN; ACTUAL AUDIO SWITCH BOUNDARY UNPROVEN; RESTART NOT CONFIRMED**. This document contains evidence and a task for the NEXT chat. **No code changes or APK made for A1-472 in this handoff.**

## Immutable source / delivery landmarks

- Repo **`manufact-test/nomusic`**, private GitHub, NOT Google Drive.
- **GOLDEN v24025593:** commit `8bd2a7cc278f32ded8a262bb14a4026bf42847b7`; branch `golden/android-a1-v24025593-audio-restored-20261219`. Owner-confirmed initial multitrack CELIKOM sound including «2010» after A1-469 FileInfo DTO safe original fallback.
- Last owner-tested **A1-471 v24025596** branch `experiment/android-a1-471-switch-diagnostic-v24025596-20261219`, private signed Actions run [50501983827](https://github.com/manufact-test/nomusic/actions/runs/50501983827), artifact ID `17315154771` (`celikom-a1-471-24025596-restart-private`). Tests + build PASS, HONOR 50 Stop/Start audibly delayed.
- Parent A1-470 v24025594 branch `experiment/android-a1-470-golden-24025593-stop-start-restart-20261219`; introduced one-shot own-process restart only on explicit Start after Stop.
- **Emergency rollback GOLDEN audio:** signed UPDATE_EXISTING **v24025597** (not a functional Stop/Start fix), Actions run [50501427698](https://github.com/manufact-test/nomusic/actions/runs/50501427698), artifact ID `17314409608`, source branch `recovery/android-a1-471-failsafe-golden-24025597-20261219`. Do not install a lower version over 24025596 or over future v24025598. Future experiment MUST prepare a separate recovery **v24025599** first.
- Owner phone HONOR 50 / Android 12. Do not uninstall, reset data, break account/Passport, touch backend/song files, publish or merge into GOLDEN/integration.

## Raw diagnostic preserved for next chat

- File **`CELIKOM-A1-Diagnostics-1797694684547.txt`**, bytes **485806**, lines **3884**.
- SHA256 **`5b415f7c6dbf01d92e9718364ab1f0c0b9e0413bf66e80cef5c03589aae1d333`**.
- Persistent CELIKOM personal Library **`/CELIKOM/Android/Diagnostics/CELIKOM-A1-Diagnostics-1797694684547.txt`**. Read it directly via Files and verify checksum before interpreting. Also attached in current CELIKOM Project conversation.
- Main session original lines **1–1544**, priority section **1545–1727**, durable mode file **1729–1748**, export/aggregate follow. The priority section repeats selected earlier events deliberately and is not additional independent playback requests.
- Original MAIN ring lost **1675 events / 342528 bytes** (line 391). Added priority ring preserved **all 181 records / 27332 bytes, 0 drops** (lines 1545, 1728); durable file snapshot `OK` (1746–47). Do NOT treat middle gap as complete temporal evidence.
- Device auditory report (owner, not automated): initial CELIKOM substitutions stable; after **Stop**, approximately 6–7 songs still sounded CELIKOM before gradual original takeover; after **Start**, approximately 2–3 songs before CELIKOM was heard reliably again. Count is subjective, not equal to FileInfo requests.

## Reconstructed exact controls (new durable file; timestamps local Berlin)

| Event | Time | Control / PID evidence |
| --- | --- | --- |
| App mode loaded | before 16:34:05 | `PROCESS_MODE_LOADED mode=START enabled=NO epoch=0 pid=29126` |
| Stop pressed | **16:35:14.412** | `STOP_TAP mode=START enabled=YES owner_epoch=1 intent_generation=0` (line 1737) |
| Stop committed | **16:35:14.417** | `STOP_CONTROL_COMMITTED mode=STOP enabled=NO owner_epoch=2 intent_generation=1` (1738), only 5 ms later |
| Start pressed | **16:36:59.682** | `START_TAP mode=STOP enabled=NO epoch=2 intent_generation=1` (1740), **105.27 s** after Stop |
| Start-mode intent | 16:36:59.683 | `START_MODE_APPLIED mode=START enabled=NO ... RESTART_PENDING` (1741) |
| Start authorized | **16:37:00.123** | `RESTART_GATE enabled=YES owner_epoch=3 PERSISTED_AND_AUTHORIZED` (1742) |
| Restart requested | **16:37:00.137** | `RESTART_REQUEST ... OWN_FOREGROUND_RESTART_REQUESTED` (1743); **startActivity returned**, nothing more |
| Further panel openings | 16:37:03, 16:38:01 | Same **PID 29126**, `epoch=3`, no new PROCESS_MODE_LOADED (1744–45) |

**Confirmed 1 — control plane is not stuck**:
- Priority trace **before Stop:** 10 FILEINFO_REQUEST, 7 FILEINFO_GRANT READY, 7 DTO_PATCH APPLIED; 3 grants UNAVAILABLE. Owner `enabled=YES epoch=1`. Lines ~1550–1604.
- **Between Stop and Start:** 53 `PREFETCH OWNER_DISABLED`, 6 `FILEINFO_REQUEST TRACK_ID_CAPTURED` with `enabled=NO epoch=2`; **all 6 resulting FILEINFO_GRANT UNAVAILABLE; 0 new DTO_PATCH APPLIED**. Priority ~1605–1676.
- **After Start:** 8 FILEINFO_REQUEST, 7 FILEINFO_GRANT READY, 7 `DTO_PATCH APPLIED`; 1 UNAVAILABLE. Owner `enabled=YES epoch=3`. Priority ~1677–1726.
- These are distinct **request/response observations**, NOT a count of distinct songs, NOT a proof of which track hit the audio sink. Other export summary counts may include events outside this priority selection and must not be conflated.

**Confirmed 2 — Start restart not verified, likely failed/aborted**:
- After `OWN_FOREGROUND_RESTART_REQUESTED`, PID remains **29126** and `owner_epoch=3` is never reset; durable file has **no `origin=OWN_HELPER` lifecycle records** despite A1-471 instrumenting helper onCreate/onResume/restartOnce; no evidence of verified main kill/launcher relaunch. Other Activity transitions are visible but are **not a process restart**.
- Export lines **1533–1538** include Android `PREVIOUS_PROCESS_EXIT JAVA_CRASH`, family `OTHER_CLONE`, `WITHIN_FIVE_MINUTES`. `OTHER_CLONE` in current code means **any process other than MAIN or PASSPORT**, not a proven `:celikom_restart` identity; could be helper, needs explicit processName/timestamp/PID correlation. Other exit reasons `USER_REQUESTED` do not establish this Start killed main.
- Main `CelikomOwnedRestartRequest.requestAfterExplicitAuthorizedStart` returns `OWN_FOREGROUND_RESTART_REQUESTED` immediately after `activity.startActivity(helper)`, so this enum is not an acknowledgement from the helper. Suspect helper process crash before onCreate, manifest/classloader/Android app initialization, or helper early-abort/failed file write. **Do not assume which without evidence.**

**Confirmed 3 — where the Stop delay probably lives, with appropriate uncertainty**:
- Stop increments owner epoch/clears grant cache and stops future grants. No new DTO patch is observed in the disabled interval.
- Stop intentionally **does not reset player, currently selected source, preloaded queue, MediaPeriod, DataSource, decoder** (`ExitCallsiteWitness.NativeCelikomWebPanel.Commands.stop` says `NEXT_TRACK_ONLY_PLAYER_UNTOUCHED`).
- `CelikoFileInfoResponsePatcher` modifies FileInfo DTO in place; v24025593 bounded snapshot restore of already patched DTO runs only if a relevant old DTO **re-enters** the response handler with null/invalid grant or before repatch. It does NOT revoke a preloaded vendor playback source or clear existing vendor media cache on Stop.
- Therefore lingering previously prepared CELIKOM streams / queue / vendor source cache is strongest explanation; **not proven precisely** because log has no sound-by-track ground truth and `MAINLINE_AUDIT_PROOF` at 1922 still says `EXACT_DTO_CIPHER_JOIN_UNPROVEN_TEMPORAL_ONLY`. Do **not** blame the signed grant cache (already disabled/cleared) or claim 6 songs all individually patched after Stop.
- Start enabled grants and new DTO patches but stale ORIGINAL-prepared paths may similarly linger. The second direction was subjectively quicker.

## Concrete A1-472 implementation work — do this, not another abstract search

1. **Work only in new branch off current A1-471 v24025596.** Read this handoff plus `A1-468-...TRACK-CACHE-DIAGNOSIS`, `A1-469-...FILEINFO-ORIGINAL-FALLBACK`, `A1-470-EXPERIMENT...`, `A1-471-DIAGNOSTIC...`. Compare code to GOLDEN and reject any mutation of its audio source, FileInfo, Cipher, grant logic, Passport. Preserve exact baseline audio, no `audibleRequested` / forced PCM / blind vendor player.stop()/reselect. A1-464 v24025590 broke initial audio: DO NOT REPEAT.
2. **P0 fix or rigorously isolate helper crash**: scope `ApplicationExitInfo.getProcessName()` to exact own `:celikom_restart`, log sanitized PID, reason and age matched to `RESTART_REQUEST` (no stack trace/credentials). Inspect packaged signed manifest+outer DEX for actual Process/Activity/class load, early process app bootstrap and task behavior. Get real helper CREATED/RESUMED/MAIN_PID_VERIFIED/MAIN_TERMINATION_REQUESTED/LAUNCHER_START... or a precise failure enum. Prove a new MAIN PID and reloaded persisted Stop flag and owner session. An Activity recreation alone is FAIL. Preserve safe one-shot/UID/PID checks, never terminate an unverified process. Fix foreground return/task minimization only after identifying helper failure; owner disliked app being left minimized.
3. **P0 Stop fresh-source acoustic reliability**: Instrument **read-only, bounded per-track selected playback generation** across a Stop epoch: privacy-safe correlation/hash, whether FileInfo DTO was fresh/reused and original/CELIKOM URL classification **without URLs**, whether patch/restore happened, exact first playback-source open/read and selected output, selected period/queue freshness; tie to owner-intent generation and first audible candidate. Distinguish vendor-preselected, cached and new FileInfo request. Do NOT equate `DTO_PATCH`, MediaSession metadata, or codec.play with actual sound. Use existing read-only hooks; no giant new investigation of old failed native playback routes.
4. **Implement minimal controlled transition after evidence**, not a UI-only switch: a safe targeted invalidation of **verified** CELIKOM-selected preloaded source on Stop / original-selected cache on Start, OR if source-level transition cannot be verified without touching vendor internals, use tested own-process restart on explicit control **both ways**, accepting a visible restart only with good foreground UX. The previous Start-only restart is demonstrably insufficient and apparently does not complete on v24025596. Avoid blanket cache wipes, app-data deletion, or unverified component calls; avoid new ‘shadow authorization’ gates that break first play. If hypothesis cannot be proven from available source evidence, preserve audio and deliver an honest NO-GO diagnostic prototype instead of claiming fix.
5. Preserve A1-471 **priority and durable mode logs** (181/0 evicted in this test); make each transition row include request intent, helper actual result, PID, incoming target generation. Consider privacy-safe instrumented `RESTORE_ATTEMPT / SAME_DTO / NO_KNOWN_SNAPSHOT` counters, but no raw publisher IDs/tokens.
6. Source-diff/parity tests + JVM / Android compilation + signed outer-DEX/manifest/installer validation. Build private owner APK **v24025598** (greater than installed 24025596, and existing recovery 24025597). **Before owner installation, build a higher version v24025599** exact-GOLDEN recovery with existing signer for update-in-place. Verify `UPDATE_EXISTING`, cert, SHA256, APK artifacts. Do not ship public APK or claim audible PASS from CI.
7. HONOR 50 acceptance: cold first-play CELIKOM 2010 and 3–4 fresh/repeat songs; signed-in & original Yandex no-version playback; Stop -> next genuinely uncached eligible track must be original (or explicit documented single controlled process transition) and stay original 5+ tracks including Prev/return; Start -> CELIKOM on next genuinely uncached approved track and stay 5+ including repeats; 2–3 full cycles, test UI foreground/back stack/audio continuation and account. A test failure is NO-GO; recovery v24025599; preserve diagnostics and send exact audio observations to user.

## Expected deliverables for next chat

- Implement and test a **working concrete correction** rather than just report possibilities; do not make silent changes to GOLDEN.
- Commit source, tests, docs to isolated GitHub branch; provide signed private v24025598 direct APK (not ZIP where possible), higher-version signed recovery first, and exact build/signature/CI evidence.
- Compact Russian report: why lag occurred (confirmed vs suspected), what changed, test result, owner verification steps. No fake confirmations.

## Why this matters

A1-471 shows the control toggle itself works immediately. Remaining failures are **acoustic source lifecycle** and **unverified/crashing restart helper**, not an incorrect button wiring. Handle them separately and preserve the original approved CELIKOM audio.
