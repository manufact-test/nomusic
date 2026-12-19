# CELIKOM A1-474 — HONOR 50 direct AndroidRuntime proof and isolated helper restart experiment

Date 2026-12-19. Source: actual owner ADB crash log `/CELIKOM/Android/Diagnostics/celikom-restart-crash-20261219.txt` in Library, archived raw UTF-16LE. The owner captured this at **19:46:39 on 19 December 2026**, PID **26661**.

## Proven root cause (not hypothesis)

`FATAL EXCEPTION: main`, process `pro.celikom.yandex.nativeclonelab:celikom_restart`, PID 26661.

`Unable to instantiate activity .../pro.celikom.a1exitwitness.CelikomRestartTrampolineActivity` because `ClassNotFoundException`. Android's `AppComponentFactory.instantiateActivity` used `DexPathList` referring **only** to the inner extracted LSPatch **`cache/lspatch/origin/4207095844.apk`**. The previously added host `classes2.dex` in the outer signed clone is **not visible** to that original component ClassLoader.

Therefore CI's `HOST_ACTIVITY_AND_DEX_VERIFIED` claimed only packaging, never phone ClassLoader compatibility. This proves Start's auxiliary restart crash. It does NOT prove root cause of mixed audio tracks after either Stop or Start.

## Branch-only fix trial

GitHub branch: `experiment/android-a1-474-framework-activity-restart-v24025600-20261219`. Preserve GOLDEN 24025593 exact signed audio; no publisher/origin DEX changes, no accounts or preferences reset.

- Host manifest: one nonexported `android.app.Activity` in `:celikom_restart`. The Android framework's Activity class is visible from the boot classpath even when Android uses LSPatch's inner origin ClassLoader.
- MAIN Start request targets precisely that manifest component, not the unresolvable outer-only helper class.
- On `onPackageLoaded` in exact helper process, hook only the base `Activity.onCreate(Bundle)` of `android.app.Activity`; preserve `chain.proceed()`, require exact runtime class and process. Skip *all* Yandex/Passport/audio hooks in auxiliary process. The hook's behavior is located inside the already loaded owner module, not external Activity class from outer host DEX.
- Validate one-shot nonce, persisted authorized token, origin MAIN PID/UID/name exactly, then and only then terminate that MAIN PID, re-launch own package launcher and terminate only the verified helper. Never kill a process if the main identity is ambiguous, grant missing, module injection absent or any check fails.
- Log `HELPER_ONCREATE_ACK`, `MAIN_PID_VERIFIED`, `MAIN_TERMINATION_REQUESTED`, `LAUNCHER_START_ACTIVITY_RETURNED`. Retain watchdog and helper historical exit reasons.
- Old `CelikomRestartTrampolineActivity` owner source/extra DEX remain inert/unused; builder's prior additive provenance gate remains intact but is **not** considered proof of launch.

## Important limits / acceptance

This is an experimental *fix to the observed ClassNotFoundException mechanism*. **Phone success not established by static tests or CI**. An LSPatch module may fail to initialize in the new helper process; if it fails, framework Activity may display without performing the restart (watchdog emits `HELPER_NO_ONCREATE_ACK`). Separate Java crash may still happen during Application initialization. Do not claim solved until phone logs show `HELPER_ONCREATE_ACK`, verified original-main PID, owner process PID changes, and actual audio.

Stop and Start's shared per-song mismatch remains separate and unresolved; adding a fresh successful process on Start might clean stale sources, but does not solve Stop in itself. Do not equate DONE with switching live sources. Owner previously reported seconds-long seeking delays, root cause not yet measured.

## Safety and fallback

A1-474 24025600 should be signed with **same owner cert** and UPDATE_EXISTING only. No uninstall, no cleaning app data, no store publication. Before owner installs 24025600, verify **higher** 24025601 fallback built from prior `recovery/android-a1-472-failsafe-golden-24025599-20261219` with GOLDEN-audio bytes unchanged and no A1-474 restart experiment. Branch: `recovery/android-a1-474-failsafe-golden-24025601-20261219`. Signed APK verified by CI before delivery.

A1-474 signed build workflow: `.github/workflows/android-a1-474-framework-restart-private.yml`; fallback workflow `.github/workflows/android-a1-474-golden-recovery-private.yml`.

## Next owner test

1. Install only signed 24025600 **over existing**, do not clear data, after confirming the 24025601 failsafe.
2. Before pressing anything, confirm initial approved CELIKOM audio on «2010» and other titles. If startup sound regressions, install 24025601 and mark NO-GO.
3. Press Stop; listen on several new/revisited songs (original vs CELIKOM); then Start; look for actual visible relaunch. Check genuine audio, including «2010» and previously mixed tracks.
4. Export CELIKOM diagnosis. ADB crash log only if actual system crash recurs; no more repeated full setup for owner.

The experimental process/classloader fix is *independent* from the shared Stop/Start source-lifetime hypothesis.
