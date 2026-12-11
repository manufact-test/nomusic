# CURRENT HANDOFF — CELIKOM Android A1 / A1-384

Дата: 12.12.2026

**Repository:** `manufact-test/nomusic`  
**Branch:** `experiment/android-a1-metrica-init-state-observer-arm13-20261112`  
**Latest Android code HEAD:** `3768627767812a278d109e36bed2b25491ac5fec`  
**Latest CI/test source commit:** `0a94e33ba1f73cf3845a3cfd4fcaea75a905b0a0`  
**Branch/documentation HEAD before this handoff update:** `9b7dfdad38360553085bf24ac0fbf006fb1beb16`  
**Owner-accepted audio baseline:** `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261` — FROZEN.

## Main instruction — finish and deliver the APK

Continue A1-384 from the existing code. Do not restart the investigation, redesign MAINLINE-1, or change accepted decisions without concrete evidence. The owner explicitly asked to stop cycling through broad diagnostics and receive a working private UPDATE_EXISTING APK.

The next chat's first action is to refresh the live branch HEAD and inspect the existing CI runs below. Do not launch duplicate workflows while the relevant run is queued or running.

Read:
1. `docs/android/A1-384-IMPLEMENTATION-AND-OWNER-APK-STATUS-20261211.md`
2. `docs/android/A1-384-HONOR50-OWNER-MANUAL-TEST-RU.txt`
3. `docs/android/A1-383-CODE-FIRST-STOP-RESTORE-EXACT-IDENTITY-OWNER-APK-HANDOFF-20261211.md`
4. `docs/android/A1-380-OWNER-DIAGNOSTIC-TRACK-IDENTITY-STOP-RESTORE-LOGO-20261211.md`
5. `docs/android/A1-376-CURRENT-CODE-STATE-AND-OWNER-APK-HANDOFF-20261211.md`
6. `docs/android/CELIKOM-A1-OPERATING-RULES-AND-ROADMAP-20261210.md`
7. `docs/android/A1-337-MAINLINE-1-MUSIC-AND-CONTROL-DISPATCH-MAP-20261210.md`

## Owner result and scope

A1-378 was rejected and must not be reinstalled. The owner reported:
- Correct song title in CELIKOM and Android shade, but the app still says unknown.
- Suggest/Upload offered a duplicate for a song already in CELIKOM.
- Stop did not stop replacement playback.
- Restore original did not restore original Yandex audio.

The full diagnostic is already in the owner's private Library and its relevant findings are recorded in A1-380. Do not ask for it again or begin a new broad diagnostic cycle.

## Code changes already committed

- A1-381/A1-382 remain in place, including playing-MediaSession selection and metadata-revision identity.
- `2cf8a29bf1f4732d482b2946fd99c5cbd586895e` — A1-384 implementation: grant-to-revision binding, native duplicate guards at Suggest/Upload boundaries, monotonic approved/pending state, exact-session Stop, Restore request plus guarded source reprepare/retry, and regression tests.
- `0aa269009067a27b90c4fe7c43214830056f4edd` — old-revision grant is invalidated and re-resolved when the same Track ID arrives with a new metadata revision.
- `3768627767812a278d109e36bed2b25491ac5fec` — Start/Stop/Restore additionally require the exact current metadata snapshot revision; stale commands are not sent.
- `0a94e33ba1f73cf3845a3cfd4fcaea75a905b0a0` — fixed the owner-delivery test assertion to require the actual A1-384 APK filename.
- `ba2bb69a013900733b998a3d4f58c57225dedfca` and `8137dec922b4efa8060bcc090ced16ca482cac50` — CI contract requires exact-session Pause/Stop and guarded Restore rather than prohibiting real Stop.
- Documentation/package prep is in the preceding commits; no APK has been exported yet.

## CI state at this handoff snapshot

All run IDs below must be refreshed before acting because they may finish after this note.

- A1 #170 read-only module compile #426: PASS (run `48873498085`, source `0a94e33...`).
- Account/diagnostic UI isolated check #94: PASS (run `48873237504`).
- Native renderer observer JVM regressions #810: PASS (run `48873237513`).
- A1-384 owner-test workflow #1444: IN PROGRESS (run `48873498103`, source `0a94e33...`). Its `jvm-issuer-proxy-contract` job passed; its `actual-2025-own-lspatch2-disposable-native-arm13` job was still running at the last check.
- x64 full private module compile #140: QUEUED (run `48873498498`, source `0a94e33...`).
- Previous A1-384 workflow #1443 failed on a stale test assertion expecting the old `A1-384-STOP-START-PRESENCE` APK filename. Commit `0a94e33...` corrected that assertion; #1444 is the rerun.
- Previous clone-alone ARM13 differential run #888 failed its no-suppression fresh Android13 differential step. Do not call ARM13 PASS. The current #1444 ARM13 stage is still in progress in this snapshot.
- No owner APK has been delivered.

## Exact next actions

1. Refresh branch HEAD and the status of #1444, #140, and the latest relevant checks.
2. Let already-running/queued workflows finish; do not create duplicate runs.
3. If #1444 fails, inspect only the actual failing step/log. Fix that concrete blocker in the existing code/test/pipeline, then rerun the minimum necessary workflow. Do not turn this into another general diagnostic project.
4. Let x64 compile complete. Confirm mandatory compile, DEX, source-safety, signer and UPDATE_EXISTING gates. Do not claim APK readiness from the read-only compile alone.
5. If ARM13 remains NO_GO, use only the already-supported explicit owner-test exception if its exact acceptance conditions pass. Preserve the honest status `NO_GO_MANUAL_OWNER_TEST`; never rename it PASS or bypass a failed mandatory gate.
6. When the pipeline permits, export exactly one private A1-384 UPDATE_EXISTING APK for HONOR 50, with SHA256, provenance, runtime-gate report and `README-A1-384-RU.txt`. Verify the artifact and its signer before handing it to the owner.
7. Give the owner the actual APK, checksum, install-over-existing instruction and test notes. Do not finish with another “research needed” document.

## Owner testing — no time or track-count limit

The five-step sequence in the owner README is a quick initial smoke test, not a five-minute deadline and not a restriction to one song. The owner may test as many tracks and for as long as he wants, including pause/resume, seeking, track changes, Stop, Restore, Start, background/foreground transitions and reconnection. Do not impose a time limit or tell him that further testing is forbidden. A short first pass is only a convenient way to catch the main regressions quickly.

Do not require the owner to replay the full album before delivering the APK. Do not change VPN/mobile-network conditions, ask for the already-reviewed diagnostic again, uninstall, clear app data, or install A1-378.

Preserve frozen baseline `3be79da...`, MAINLINE-1 architecture, package identity, signer, account and backend. No public release.
