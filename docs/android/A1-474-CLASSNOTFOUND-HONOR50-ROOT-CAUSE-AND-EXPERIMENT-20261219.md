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

## Completed CI and verified signed files (2026-12-19)

**A1-474 trial 24025600:** GitHub Actions run [50513531155](https://github.com/manufact-test/nomusic/actions/runs/50513531155) both `validate-private-target-generators=SUCCESS` and `build-and-deliver=SUCCESS`. Provenance source `1760e7681bab1c7a54ab90a8a02cb1961dbb3d4c`; APK `CELIKOM-A1-474-24025600-STOP-START-RESTART-TEST.apk` size `72052774`, SHA256 `425a389c023c743bc5d68355083669f12e95ce82142f7aec9e8d69a095c16533`. Artifact 17319614333. Package `pro.celikom.yandex.nativeclonelab`, signer SHA256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`, installer mode `UPDATE_EXISTING`. Actual APK ZIP has `AndroidManifest.xml` UTF-16LE `android.app.Activity` and `:celikom_restart`; old `CelikomRestartTrampolineActivity` **absent from signed host manifest**. Embedded single Xposed module DEX contains `installOwnFrameworkRestartHelperHook`, `HELPER_ONCREATE_ACK`, `MAIN_PID_VERIFIED`. This checks packing only, **not HONOR 50 runtime**.

**GOLDEN recovery 24025601:** Independent recovery branch from pre-experiment v24025599: GitHub Actions run [50513624415](https://github.com/manufact-test/nomusic/actions/runs/50513624415) both jobs `SUCCESS`. Provenance source `258f0d32819af8bbdb2240ebc96fe1f6dddd1da1`; APK `CELIKOM-A1-474-RECOVERY-24025601-GOLDEN-RECOVERY.apk`, size `72028140`, SHA256 `436d726a41a93f048c3b0f8a5bf9c52b122e1a82b154727bb7fe173c2f654d64`. Artifact 17320332305. Signer and package match trial; `UPDATE_EXISTING`; original single `classes.dex`, no A1-474 helper. Exact protected audio sources verified unchanged from immutable GOLDEN.

Both ZIP artifacts passed CRC verification; both APKs passed CRC verification and CI signature/provenance checks. Neither app was installed or listened to in CI; `native_runtime_tested=false`. Do not describe Stop or Start as acoustically resolved until user retests actual HONOR 50.

## 2026-12-19 HONOR 50 phone acceptance update — helper restart PASS; audio convergence P0 OPEN

Actual installed A1-474 signed **v24025600** on HONOR 50. The owner supplied fresh diagnostic `CELIKOM-A1-Diagnostics-1797700060525.txt` (private Library `/CELIKOM/Android/Diagnostics/CELIKOM-A1-Diagnostics-1797700060525.txt`) and direct observation. At local Berlin 18:06:18 Start pressed in MAIN PID 29832; helper PID 3529 wrote `HELPER_ONCREATE_ACK`, `MAIN_PID_VERIFIED`, `MAIN_TERMINATION_REQUESTED`, `LAUNCHER_START_ACTIVITY_RETURNED`, and the next MAIN PID was **3715** at 18:06:21. Android recorded intentional SIGNALED exits, not JAVA_CRASH. Owner saw a white screen labelled «Перезапуск CELIKOM», then Yandex's **home** screen; the previous track was **paused**. Therefore the exact ClassNotFoundException failure and helper relaunch are **verified resolved on this phone**. This visible interruption is an open UX tradeoff.

Do **NOT** translate this into a Stop/Start audible PASS. Owner reported a *batch* of roughly 4–8 wrong-sounding tracks after Stop and approximately up to a dozen after Start before subsequent songs appeared consistently in the selected mode. This is an impression, NOT a measured fixed count; exact per-track audio source remains unproven. Last process's 110 retained priority events (no evictions), epoch1 Start: 17 FileInfo requests, 15 READY+DTO_PATCH APPLIED, 2 UNAVAILABLE. They are **new MAIN after Start**, not the preceding Stop PID's audio requests. General event buffer had 423 tail events dropped; 194 unbound playback trace events and 14 ambiguous Cipher associations. After true Start hard restart there is no surviving prior in-memory player; therefore explain initial post-Start wrong tracks through startup selection/grants or persisted cached assets only if bounded per-selection evidence confirms it. Stop still has `NO_CURRENT_PLAYER_RESELECT` and potential retained queue/source.

Authoritative next-chat implementation handoff: `docs/android/A1-475-HONOR50-24025600-SWITCH-CONVERGENCE-ROOT-EVIDENCE-AND-NEXT-CHAT-HANDOFF-20261219.md` on research branch `research/android-a1-475-switch-convergence-handoff-20261219`. Immutable GOLDEN 24025593 unchanged; signed v24025600 is **restart-verified experimental reference**, not full GOLDEN; recovery 24025601 exists. No new APK produced by the A1-475 documentation update.
