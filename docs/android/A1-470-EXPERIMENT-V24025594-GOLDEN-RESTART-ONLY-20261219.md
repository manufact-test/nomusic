# A1-470 — GOLDEN 24025593 / isolated private 24025594 own-process restart experiment

**Source base exact:** `8bd2a7cc278f32ded8a262bb14a4026bf42847b7`
**Isolated branch:** `experiment/android-a1-470-golden-24025593-stop-start-restart-20261219`
**GOLDEN protected:** `golden/android-a1-v24025593-audio-restored-20261219`

## Historical NO-GO, isolation
- Rejected A1-464/24025590 combined `audibleRequested` shadow gating and own-process restart; on HONOR 50 CELIKOM substitution did not play **even before Stop/Start**. Do not copy the shadow gate/NativeOwnerControlPlane change.
- A1-469/24025593, owner confirmed multitrack CELIKOM audio working, safe FileInfo original fallback by bounded identity snapshot.
- GOLDEN audio path (FileInfo patcher/fallback, Cipher, cache, source grants/bridge, decoder and vendor XAPK, Passport/backend) **byte-identical** to exact v24025593. A1-470 only changes `ExitCallsiteWitness` / `NativeCelikomWebPanel` for direct Start, and adds two own Java restart classes.

## Mechanics
- Stop: original future-grant disabling (unchanged); cancels one-shot own restart. No shadow gate.
- Direct Start from UI after explicit Stop: after backend `enabled`, commits `manual_stop=false` synchronously, requests registered non-exported `CelikomRestartTrampolineActivity` in `:celikom_restart`, one-shot token/UID/MAIN-PID verification; own launcher reopens main. Login/verify auto-Start cannot trigger it.
- Repeated Start while already active does nothing; no spontaneous restart after auth failure.
- Packaging builder only adds one own host Activity to outer clone base manifest and one own classesN.dex to final cloned host, member parity and signer verified. The embedded signed publisher `assets/lspatch/origin.apk` must not change.
- Private signed APK `versionCode=24025594`, original owner cert, `UPDATE_EXISTING` only. No public release, no Google Drive.

## Evidence and acceptance
Synthetic Android12 three-cycle helper restart from A1-464 previously PASS run 50483884162. This is not real HONOR 50 and not proof of CELIKOM audio.
Before button tests, user checks immediate multitrack CELIKOM sound including «Как в 2010-м», 3–4 next songs, repeat. **Any initial playback regression = immediate NO-GO.** After that Stop -> truly new track should be original; Start -> own restart -> genuinely new eligible track should be CELIKOM. Repeat cycles and verify queue/position/Next/Prev/account. Owner provides acoustic PASS/FAIL and diagnostics; CI never substitutes for audible verification.
Current 24025593 APK historically from Actions run 50494787239, SHA256 `58f67088c4f074f1935e9b727f724eff006504ae99248576ca9f64e7a9bba298`; Actions artifact retention finite, cannot claim permanent binary backup from this statement alone.
