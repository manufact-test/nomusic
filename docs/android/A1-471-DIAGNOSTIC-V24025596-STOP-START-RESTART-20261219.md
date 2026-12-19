# A1-471 v24025596 — focused diagnostic, no audio/Stop/Start behavior edits

Base: A1-470 v24025594 signed experiment (own process trampoline).
Preserved GOLDEN audio anchor: 8bd2a7cc278f32ded8a262bb14a4026bf42847b7 v24025593.
Branch: experiment/android-a1-471-switch-diagnostic-v24025596-20261219.

## Owner HONOR 50 observations on A1-470
- Initial CELIKOM substitution played normally across several songs.
- Stop eventually yielded original sound after several song/queue/search changes; earlier songs could retain CELIKOM.
- Start invoked a visible restart that left the app minimized; after several song changes CELIKOM eventually returned consistently.
- The user could not infer exact switching boundary.
- Provided diagnostics: CELIKOM-A1-Diagnostics-1797691369600.txt: the MAIN session dropped 1639 events / 347226 bytes, and neither exact Stop/Start actions nor restart trace were retained.
- Some captured FileInfo grants reuse cache, some DTO patched; no proven one-to-one audio/cipher association from earlier generic trace.

## A1-471 changes
1. New owner-only persistent private-file mode ledger `celikom_mode_switch_trace_v1.log`, exported as MODE_SWITCH_DURABLE_SECTION. UI/control events: PANEL_OPEN, START_TAP, START_MODE_APPLIED, STOP_TAP, STOP_CONTROL_COMMITTED, RESTART_GATE, RESTART_REQUEST, PROCESS_MODE_LOADED, plus wall/elapsed time, PID, owner epoch, generation, enabled and manual Stop. No account data, raw track IDs, song names or URLs.
2. Own helper Activity writes distinct OWN_HELPER lifecycle events to same persistent file: created, resumed, main PID verification, kill request, launcher start return, pause/stop, fallback and abort. Host DEX remains self-contained.
3. Session buffer keeps independent 96 KB priority FIFO of control changes and pivotal FileInfo events (grant, patch, cache hit, disabled prefetch), exported even if ordinary 256 KB prefix+tail drops the middle.
4. Existing FileInfo trace receives read-only `owner_enabled` and `owner_epoch` snapshots for the above decision stages. No disk I/O, network, player control, stream replacement or decoder changes from this instrumentation.
5. Existing GOLDEN audio files byte-identical to GOLDEN. Existing own restart mechanics retained, including the current app task behavior: this version **observes** foreground relaunch rather than changing it blind.

## Acceptance / diagnostic steps
Install v24025596 on top of current app, no app data deletion. Before touching buttons check original CELIKOM audio on 2010 and 3-4 songs. If first-run original substitution breaks, NO-GO and use signed GOLDEN recovery at higher versionCode.
For switching: play 2-3 songs; Stop; visit ~5 songs including one previously played and one searched; Start; return to app if minimized; visit ~5 songs with repeats. Export one diagnostic TXT **after** both transitions in the same install, and describe at least one concrete song that did/didn't switch. Do not equate signed CI to acoustic pass.

## Rollback
Signed GOLDEN original v24025593 is immutable. Higher-version v24025595 recovery from A1-470 cannot be installed over v24025596. A companion v24025597 recovery is required before user testing. No Store release.

## Owner HONOR 50 A1-471 acceptance results — 2026-12-19 (after APK delivery)

**Actual device:** initial CELIKOM substitution remains audible. Manual Stop needs approximately six/seven visited songs before original consistently takes over; Start needs about two/three visited songs before CELIKOM takes over. **P0 switching NOT ACCEPTED** (non-deterministic acoustic boundary). Do not advertise working instant or next-track switches.

**Raw diagnostic:** `CELIKOM-A1-Diagnostics-1797694684547.txt`, SHA256 `5b415f7c6dbf01d92e9718364ab1f0c0b9e0413bf66e80cef5c03589aae1d333`, 485806 bytes / 3884 lines. Preserved in personal Library `/CELIKOM/Android/Diagnostics/` for the next chat.

**Mode events verified:** Stop 16:35:14.412, control disabled 16:35:14.417 (epoch 1->2); Start 16:36:59.682, enabled by 16:37:00.123 (epoch 2->3), restart requested by 16:37:00.137. All durable mode events from same main PID `29126` without `OWN_HELPER` events; no verified process relaunch. Android exit summary additionally reports `JAVA_CRASH` from family `OTHER_CLONE` within 5 minutes, but family is NOT exact helper process identity, so cause unconfirmed.

**Priority ring worked:** 181 retained, 0 evicted; main log separately dropped 1675 events. Before Stop 7 observed DTO patches; Stop->Start 53 disabled prefetch events, 6 FileInfo requests all returning `FILEINFO_GRANT UNAVAILABLE`, **0 new DTO patches**; after Start 7 DTO patches / 8 requests. These are counts of recorded requests, NOT unique songs or proven audible stream selection. Therefore button control is correct but old queued/vendor-selected sources most likely outlive owner grant epoch; exact source and first audible open remain unproven.

**Next action:** Read [A1-472 forensics and executable handoff](A1-472-HONOR50-24025596-STOP-START-FORENSICS-AND-NEXT-CHAT-HANDOFF-20261219.md). Audit helper process startup/crash before changing code; add targeted per-track source lifecycle attribution; implement safe bounded transition without modifying GOLDEN audio; run private next-version CI and prepare higher-version GOLDEN recovery before testing.
