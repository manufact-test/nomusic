# A1-479 / v24025604 — single-APK Stop + Start process-mode experiment

**FINAL STATUS (updated 19.12.2026):** signed CI **PASS**, HONOR 50 **ACOUSTIC NO-GO**. Stop and Start restart + early bootstrap worked, but first-track sound remains delayed. No release or auto-publish. Read [A1-479-HONOR50-24025604-ACOUSTIC-NO-GO-20261219.md](A1-479-HONOR50-24025604-ACOUSTIC-NO-GO-20261219.md), then [A1-480 next-chat executable handoff](A1-480-SINGLE-YANDEX-PLAYER-STOP-START-HANDOFF-20261219.md). The owner **rejects a second player**, keep the single native Yandex player.

## Goal

Keep the existing Yandex player, media session, queue, user data and GOLDEN FileInfo/Cipher replacement. Make explicit STOP restart a fresh process in original mode. Make explicit START restart a fresh process with a one-shot, recently server-authorized CELIKOM mode established BEFORE original `Application.onCreate`; fresh per-track CELIKOM signed grants are still required. Test first three tracks after each toggle and the repeated choice of "2010" acoustically on HONOR 50.

## Source and independent rollback

- Branch: `experiment/android-a1-479-early-mode-bootstrap-v24025604-20261219`
- A1-478 exact base: `9e6a8368dc8958ba25e91a69d39a7fe65ea398b1`; installed v24025603 NO-GO.
- Approved audio GOLDEN: `8bd2a7cc278f32ded8a262bb14a4026bf42847b7` v24025593. Leave untouched; never force-push.
- Exact branch diff: https://github.com/manufact-test/nomusic/compare/9e6a8368dc8958ba25e91a69d39a7fe65ea398b1...experiment/android-a1-479-early-mode-bootstrap-v24025604-20261219
- Permanent ledger: [CELIKOM-ANDROID-APK-VERSION-CHANGELOG-ROLLBACK-LEDGER.md](CELIKOM-ANDROID-APK-VERSION-CHANGELOG-ROLLBACK-LEDGER.md).

## Modified mechanisms (explicit audit)

1. `CelikomOwnedRestartRequest`: one helper request handles START or STOP; persist `manual_stop`, `mode_generation`, fresh nonce, mode and timestamp using `commit()` before launcher. START requests still require successful server-authorized `control.enabled()`.
2. **Actual** A1-474 framework helper in `ExitCallsiteWitness.onOwnFrameworkHelperCreated / performOwnFrameworkHelperRestart`: ensure nonce + UID/PID identity + mode + generation + TTL before killing own MAIN. Existing one-shot helper consumed-token and watchdog are preserved. Host `CelikomRestartTrampolineActivity` gets equivalent safety but does NOT replace the actual framework helper.
3. `ExitCallsiteWitness.observeApplicationOnCreate`: only in own MAIN process, before original `Application.onCreate`, check persisted request/helper consumed/nonce/generation/TTL, consume bootstrapped token atomically, read persisted manual STOP mode, then optionally bootstrap START. No network, vendor player/cache/queue calls from hook.
4. `NativeOwnerControlPlane`: local `bootstrapAfterAuthorizedRestart` opens existing bridge after a one-off recently authorized START. It is not a permanent entitlement. At Activity resume, `recheckBootstrappedStart` uses worker to check the original config/session/`auth/activate`; failure or 20s deadline disables CELIKOM. Grants still require fresh server-backed `resolve`, trackId, signed/expiry/range validation. A1-479 does **not** pre-approve any audio URL at boot.
5. `ExitCallsiteWitness.stop()` buttons: invalidate own epoch, Stop persistent mode, restore own mutated DTO if present, invoke the **existing** own helper to restart; do not invoke Yandex stop/seek/player internals.
6. `CelikomModeBootstrapLease`: pure JVM testable one-time gate. No grant creation, no persistent long-lived permission, no fake audio proof.

No modifications to `CelikoFileInfoResponsePatcher`, `CelikoCipherPassthrough`, `NativeFileInfoReplacementPolicy`, `FileInfoGrantCache`, user Yandex cache, vendor XAPK, playback state, queue or server. `SOURCE_FIRST_BATCH_READ_ONLY = true` remains.

## Real constraints (not hidden)

- Early `Instrumentation.callApplicationOnCreate` is earlier than activity resume but **not necessarily earlier than every Android ContentProvider**. If the Yandex app prepares a selected source in a provider, first-track lag can survive.
- The fresh exact-track FileInfo grant is asynchronous and the main thread does not block. Early owner permission may eliminate the observed activation window but **cannot logically guarantee** every first track has an approved CELIKOM file at the first response. Only phone tests can accept or reject.
- STOP now **intentionally restarts** the app and may interrupt the current track. It does not damage the queue/disk cache, but original playback resume behavior after restart must be checked on the actual device.
- START bootstrap has a maximum 20s bounded authority and still requires the encrypted app-private session and freshly signed audio grants. If server recheck fails, CELIKOM switches OFF; next normal authorization follows existing retry logic.
- Do not market, ship or publicly release based on CI green. This remains user-authorized private UPDATE_EXISTING only.

## Pre-APK gates

1. JVM tests: `CelikomModeBootstrapLeaseTest` covering START/STOP, invalid nonce, old generation, consumed/unused/replay, TTL, PID, no-session.
2. Source tests: `test_a1_479_mode_bootstrap_contract.py` comparing protected GOLDEN files byte-for-byte, enumerating exact changed files, asserting both restart and actual framework helper checks.
3. A1-478 original-DTO restore JVM, first Exo-read witness JVM, own host helper manifest/Dex, publisher/owner signing, original XAPK pinned hash, UI/status contracts.
4. Private signed `24025604` APK built by `.github/workflows/android-a1-479-early-mode-bootstrap-private.yml`; same owner persistent signer and `UPDATE_EXISTING` only. Artifacts include SHA256SUMS + BUILD-PROVENANCE.
5. HONOR 50: no-buttons baseline and 2010 reselect; Stop→first 3 new songs original; Start→first 3 new songs CELIKOM; 2010 both modes; fast transitions, no silence/403/loop and queue remains functional. Log acoustic GO only on first-hand owner report.

## Rollback

**Clean source rollback:** new branch from `9e6a8368dc8958ba25e91a69d39a7fe65ea398b1` for pre-experiment A1-478, or from `8bd2a7cc278f32ded8a262bb14a4026bf42847b7` for true audio GOLDEN. Do not copy just the UI or change the version number. Signing identity and user-data-preserving install order must be considered separately; older versionCode may not install over newer without an owner-authorized recovery procedure. Never uninstall or clear user data to force downgrade.

**Revert list for A1-479** (compare to A1-478): `ExitCallsiteWitness.java`, `NativeOwnerControlPlane.java`, `CelikomOwnedRestartRequest.java`, `CelikomRestartTrampolineActivity.java`, `CelikomModeBootstrapLease.java`; packer version allowlist, CI and tests are A1-479-specific. The existing GOLDEN replacement files are not changed.

## Version acceptance receipt

Version: `24025604`. Build source SHA: `d46c52eb596ace7f8b0ddcede789cf4580443a0a`. Workflow run: [50528025076](https://github.com/manufact-test/nomusic/actions/runs/50528025076), completed **success**. Artifact ID `17325534246`, APK `CELIKOM-A1-479-24025604-EARLY-STOP-START.apk`. APK SHA256 `693e4e7e807e11ca9a6691d50982f9fe88210da1aca63cd8801946414c1c13fe`. Private persistent owner signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`. Install mode **UPDATE_EXISTING**.

**HONOR 50 verdict: NO-GO**, from owner diagnosis `CELIKOM-A1-Diagnostics-1797708484878.txt`: Stop original only after many songs; Start CELIKOM only after many songs; "2010" worse. Fresh STOP and START MAIN processes verified; early `OWNER_BOOTSTRAP=EARLY_START_READY` and `SERVER_RECHECK=VERIFIED`; neither sufficient for selected audible source. See linked acoustic report.

**No new APK produced by the 19.12.2026 handoff/documentation update.** Further changes require a **new version row** in the [per-version rollback ledger](CELIKOM-ANDROID-APK-VERSION-CHANGELOG-ROLLBACK-LEDGER.md), before any next signed build, preserving both the exact APK commit and the full `base→head` diff. Do not copy the failed `24025604` source paths as a proven fix.
