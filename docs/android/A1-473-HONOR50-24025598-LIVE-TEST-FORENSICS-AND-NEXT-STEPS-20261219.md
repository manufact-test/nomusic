# CELIKOM A1-473 — HONOR 50 owner live test of v24025598: exact helper crash and mixed audio source behavior

**Status 2026-12-19:** **A1-472 v24025598 is acoustic NO-GO**. This report is documentation-only; no APK or native audio changes. Previous GOLDEN `24025593` (`8bd2a7cc278f32ded8a262bb14a4026bf42847b7`) remains immutable. Private higher-version failsafe `24025599` completed CI successfully.

Evidence source: Library `/CELIKOM/Android/Diagnostics/CELIKOM-A1-Diagnostics-1797697153376.txt` (owner's raw export, 3927 lines), plus chronological owner spoken observations in A1-473 live-test chat. Source APK workflow `50507174793`, signed experimental build at `f8c1fe89b850e8eee16731bfafaaeb25e13e94ca`; failsafe workflow `50506967877`.

## What the owner actually heard

- Before the last controlled run: song «2010» initially played original while others played CELIKOM; after browsing it played CELIKOM. After Stop some other songs returned to original but «2010» remained CELIKOM until revisited.
- Last run: «2010» plus two other approved songs initially played CELIKOM. On Stop the first next song played original but initially sought/loaded with delay (~3 seconds by owner's estimate). Later songs alternated original/CELIKOM even with Stop selected; a revisit of «2010» eventually switched to original.
- Start displayed a white flash and return to Yandex, not an intact reopened CELIKOM overlay. Some songs still played original after Start, others CELIKOM; revisiting «2010» after additional skips eventually restored CELIKOM. Do **not** substitute UI status/DTO counters for acoustic proof.
- Suspected track-level source/object lifetime and cache reuse, rather than a fixed N-songs delay. Hypothesis only; exact selected live source and first read *for each observed track and mode* are not proven.

## Exact last run from durable control log

Local Berlin/CET times from `wall_ms`, process 13154:
- 17:13:36 `PROCESS_MODE_LOADED` START preference. 17:14:23.524 `STOP_TAP`; 17:14:23.528 `STOP_CONTROL_COMMITTED` mode STOP, `enabled=NO`, `owner_epoch=2`.
- 17:17:00.746 `START_TAP`; 17:17:01.159 `RESTART_GATE=PERSISTED_AND_AUTHORIZED`; 17:17:01.174 `RESTART_REQUEST=OWN_FOREGROUND_RESTART_REQUESTED`.
- 17:17:04.173 `RESTART_WATCHDOG=HELPER_NO_ONCREATE_ACK`, **same main PID 13154**; 17:19:12 subsequent `PANEL_OPEN` still PID 13154. No `OWN_HELPER` `HELPER_ONCREATE_ACK`, `MAIN_PID_VERIFIED`, `MAIN_TERMINATION_REQUESTED`, or `LAUNCHER_START_ACTIVITY_RETURNED` recorded. `startActivity()` return is not restart completion.
- Two earlier v24025598 explicit Start sequences, PIDs 6286 and 9664, also produced `HELPER_NO_ONCREATE_ACK`. Other MAIN `PROCESS_MODE_LOADED` show PIDs 9664/12429/13154 at different starts; no proof these transitions were caused by helper.
- Android `ApplicationExitInfo` identifies `pro.celikom.yandex.nativeclonelab:celikom_restart` **exactly** as `OWN_RESTART_HELPER`, exited `JAVA_CRASH`, PID **15028**; `OWN_HELPER_EXIT_REQUEST_JOIN=EXIT_WITHIN_90S_OF_REQUEST`. This is a bounded time correlation, **not an exception stack trace or nonce-matched proof**. Crash occurs before our Activity onCreate acknowledgement or at least before it can persist.
- Exact crash root cause (class loader vs app Application vs missing class vs OEM) is **NOT YET PROVEN**. Next action is obtain sanitized AndroidRuntime FATAL EXCEPTION for the exact `:celikom_restart` PID from a device-side `adb logcat -b crash` after a single reproduction. Do not guess root cause or disable PID/UID safety.

## New requests vs audio heard: control-plane proof

Priority section `MAINLINE_SWITCH_PRIORITY_SECTION=BEGIN_RETAINED_205_EVICTED_0` is complete despite general diagnostic gap; main generic buffer lost 2831 events.

For the latest `owner_epoch=2` Stop interval:
- 8 distinct `FILEINFO_REQUEST` correlations; **8 `FILEINFO_GRANT=UNAVAILABLE`**; **0 `DTO_PATCH=APPLIED`**.
- 49 `PREFETCH=OWNER_DISABLED` priority events. Buttons actively revoke new owner grants; the owner still heard CELIKOM on some preloaded/revisited songs. The old audio stream/source therefore remains plausible, but exact binding is not observed.

For latest `owner_epoch=3` after Start:
- 14 distinct FileInfo requests; **12 `FILEINFO_GRANT=READY` and 12 `DTO_PATCH=APPLIED`**, 2 `FILEINFO_GRANT=UNAVAILABLE`. Mixed source readiness itself can produce original tracks, and DTO patch does not prove which stream the player reads.
- In the retained session, `CODEC_CONFIG=MPEG_UNIQUE_RECENT_CIPHER` appears alongside `CODEC_CONFIG=AAC_NO_RECENT_CIPHER` for different correlations. This shows distinct decoder paths during START mode, not a fully track-attributed acoustic verdict.
- Existing `FIRST_READ_PROOF_MATCHED=MANY` and `FIRST_OPEN_SETTER_ACCEPTED=MANY` are aggregate values, not per-song Stop vs Start selected read verdicts.

## Safe next steps: two **independent** defects

1. **Fix helper startup from exact AndroidRuntime crash**. Outer host manifest+extra DEX CI PASS already, but Android may load an application/Activity via a different classloader. Treat all such explanations as hypotheses until actual crash trace. Add a minimal, fail-closed verified correction in separate A1-473 branch, if and only if root cause is proven. Preserve origin account, signer, media code and GOLDEN; prove real PID change and foreground restore on HONOR 50.
2. **Prove retained selected source, separately from restart**. Reuse existing signed read-only source / first-open / positive-first-read witnesses rather than redoing Cipher/FileInfo, and log a bounded finite `selected original vs CELIKOM` enum per *actual new selection* with opaque locally generated correlation, owner mode epoch, prior/prepared-generation and actual first read. No track IDs, URLs, audio content, credentials, raw crash stacks in persistent owner exports. Do not infer audible audio from DTO_PATCH, ready grant or MediaSession status.
3. No blind vendor player.stop, seek, queue purge or MediaItem rewrite. Explicitly identify whether revisiting the same title uses a reused or new source. If a truly safe next-track boundary/refresh cannot be proven, document NO-GO and do not claim Stop switch fixed.
4. UI seek delay around three seconds remains unverified mechanistically. Potential caching/source reprepare or metadata retries require timing-correlated evidence. No causal claim from this report alone.
5. Owner test v24025598 verdict: **NO-GO** for predictable Stop/Start. No new signed candidate until the above proof gates. Recovery `24025599` is available only as signed in-place version with exact GOLDEN audio; do not uninstall or clear data.

## Safeguards

- Do not modify GOLDEN branch or commit.
- No `audibleRequested` v24025590, no Cipher/FileInfo/decoder rewrite, no forced playback controls or account reset.
- Separate cause of helper JAVA_CRASH from source retention. Treat slow seek as separate performance signal.
- On next iteration report CI, actual signed APK hash, version and owner phone result separately. No success claim without owner listening.
