# CELIKOM A1-473 — common source lifetime vs additional Start helper failure (19 Dec 2026)

This is source research ONLY, not a build or a claim that Stop/Start is fixed.
Source branch: `experiment/android-a1-472-switch-restart-forensics-v24025598-20261219`; A1-472 live phone diagnosis: `docs/android/A1-473-HONOR50-24025598-LIVE-TEST-FORENSICS-AND-NEXT-STEPS-20261219.md`.
Raw source report: Library `/CELIKOM/Android/Diagnostics/CELIKOM-A1-Diagnostics-1797697153376.txt`.

## Answer to owner question

The *shared* likely issue with Stop and Start is already prepared audio / playlist / Exo source objects: exact rules for newly requested FileInfo change immediately, but the live renderer is not guaranteed to re-request a source for the same or revisited song. This is a hypothesis strongly consistent with observed *per-song mixed audible sound*; source lifetime is not yet demonstrated per song.

Separately, Start requests an own-process restart, but it does not finish successfully: latest MAIN PID 13154 persists; RESTART_WATCHDOG=HELPER_NO_ONCREATE_ACK; exact `:celikom_restart` PID 15028 exited JAVA_CRASH within 90 seconds of a request. Without Java crash stack, do NOT attribute the crash to a single Android class or toolchain problem.

The Stop path itself does **not** call restart helper: inspect `ExitCallsiteWitness.java` Stop/Start dispatcher. This is why fixing only the Start helper cannot alone prove that Stop switches the next *new* audible source.

## Additional exact code inspection in this research iteration

- `CelikomOwnedRestartRequest.java`: `startActivity(helper)` returns `OWN_FOREGROUND_RESTART_REQUESTED` immediately. Three-second watchdog separately checks durable `helper_ack_token`, showing no onCreate ACK on real phone.
- `CelikomRestartTrampolineActivity.java`: ACK is saved only after `super.onCreate`; before that the Android process has to initialize its Application and instantiate the activity. Consequently the missing ACK bounds the failure, **not** its root cause.
- `ci/a1_463_host_trampoline_manifest.py`: adds a single unexported activity in private `:celikom_restart` but intentionally leaves the existing `<application>` declaration unchanged. A remote activity is *not* an independent application bootstrap. No intervention in vendor app startup until an exact logcat crash is known.
- Signed v24025598 outer APK ZIP has `classes.dex` and an added `classes2.dex`; CI verified `CelikomRestartTrampolineActivity` in the additional DEX and own-host activity in manifest. Therefore the helper class is packaged, but runtime load success is **not** proven.
- `NativeRendererStreamEvidence.java` already contains read-only current-holder/current-period/timeline/source and exact MediaItem-reference comparisons (`observeSelectedMediaItemSameRead`, `exactCurrentOriginalMediaItemStatus`), as well as read and first-open witnesses. Their export is mostly **aggregated bands** via `exportLines()`; aggregated `FIRST_OPEN_SETTER_ACCEPTED=MANY` or read counters cannot distinguish playback source for each specific Stop/Start song. Reuse these proven identities for bounded per-selection events before introducing any new reflection target.

## Minimal next evidence needed

**Helper crash:** after connecting HONOR 50 to a debugging PC, reproduce **one** explicit Stop → Start, then capture the crash buffer promptly with `adb logcat -b crash -d -v threadtime > celikom-restart-crash.txt`. The output is stored on the PC only; inspect/redact any sensitive exception strings before sharing. Match the timestamp/process `pro.celikom.yandex.nativeclonelab:celikom_restart` or exact PID. Do not clear the log buffer, clear app data, uninstall, change account, or disable helper safety checks.

**Shared Stop/Start issue:** need per *actual selected new source* a bounded read-only correlation of current owner mode/epoch, selected source lineage (old/new at mode boundary), first data-source open, first successful audio read and a finite Original/CELIKOM/Unknown enum. Do not store track IDs, URLs, audio, PCM, or raw user metadata; do not mutate Exo, request stream reselect, or clear caches merely to improve logs.

**Seek latency:** separate timestamp from UI select to actual successful first read, avoid blaming network metadata retries without matching time/selection identity.

## Release gate

- GOLDEN 24025593 untouched; emergency 24025599 previously signed/passed CI.
- v24025598 is acoustic NO-GO from owner live test. No new APK/CI launched in this research branch and no claims of a fix.
- Do not do a behavior-changing restart or source/queue patch until exact failing stack or read/source lifetime proof has narrowed the risk.
