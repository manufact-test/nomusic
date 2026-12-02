# CELIKOM Windows — signed release and OTA cycle (updated 2 Dec 2026)

# CURRENT STATUS — public stable 0.24.77.0 / P-256 seq24 LIVE (2 Dec 2026)

- Canonical `.github/release/windows-customer-stable.json`: **0.24.77 / sequence 24**, SHA-256 `721959fffdc6981d270d0942ca908e5175c97f3b193cd1ff01fb55cb8beab480`, `owner_accepted=true`.
- Owner PC diagnostic `Вставленный текст(20261202-100521).txt` (generated 10:04:51 UTC) confirms AppVersion 0.24.77.0, NativeIntegration ACTIVE, NativeModuleMatchesApp=true, bridge enabled, signed in, Supervisor Healthy, previous 0.24.76/seq23, target 0.24.77/seq24, rollback attempts 0.
- Code HEAD read before the documentation-only handoff save: `2279fa34cb8e2ccc501bdd04eadf5c324a5594cb`; verify the live `main` HEAD before source work because this documentation update advances it.
- Next release for W202 is **0.24.78.0 / P-256 sequence 25**. Full evidence, exact scope and acceptance criteria: [W202](W202-NEXT-SESSION-0.24.78-CURRENT-TRACK-EXPIRED-URL-FIX-20261202.md).
- **Owner's W202 release authorization:** direct commit to `main`, no feature branch or PR. After targeted tests, full required CI and signed-candidate validation pass, promote the exact owner-build artifact to public stable. The owner will approve the protected production deployment. No separate owner-only install/test round is required for W202.
- Do not equate a push to `main` with public OTA. Updating `.github/release/windows-owner-build.json` triggers the signed owner-only candidate build. Public promotion remains a separate protected workflow and requires the owner's deployment approval plus public HTTPS/signature/hash verification.


**HISTORICAL RELEASE RECORD — 0.24.75 / P-256 seq22 (superseded by 0.24.76 / seq23):** Signed owner artifact [46311009882](https://github.com/manufact-test/nomusic/actions/runs/46311009882) was reused unchanged; [protected promotion 46312768005](https://github.com/manufact-test/nomusic/actions/runs/46312768005) succeeded, including public signed HTTPS/EXE verification. At the time of that release, the customer-stable record was 75/22 with SHA-256 `a23fd5555e7d2a287e28b99fd973fd75ede2490d1064b0abac5dfe5e1c7b4f5a`. The current record is now 77/24 as documented at the top.

**74 immutable prerequisite also LIVE:** [protected 74 run 46312180002](https://github.com/manufact-test/nomusic/actions/runs/46312180002) SUCCESS including public HTTPS verification. The previous missing signed immutable 74 record is now available. Both GitHub protected human approvals are done. No further GitHub approval needed for 74→75.

**OWNER-PC 74→75 OTA CONFIRMED SUCCESS (29 Nov 2026 21:59 UTC):** owner diagnostic `Вставленный текст(20261129-215924).txt`: `STABLE_UPDATE_BACKGROUND_CHECK_STARTED` 21:53:42, `STABLE_UPDATE_RECOVERY_BASE_READY` and `STABLE_UPDATE_DOWNLOADED_WAITING_FOR_SAFE_POINT` 21:54:12, setup after Yandex exit, new `AppVersion=0.24.75.0`, `StableRollbackPhase=Healthy`, `Previous=0.24.74.0/seq21`, `Target=0.24.75.0/seq22`, `StableRollbackAttempts=0`, `SignedIn=true`, `SUPERVISOR_TARGET_HEALTHY` 21:59:13. Transient 21:58:59 supervisor hash/native/bridge/payload failures cleared by 21:59:10–13 healthy. **POST-UPDATE NATIVE AND MUSIC SMOKE TEST PASSED:** a separate owner diagnostic exported 29 Nov 2026 22:00:49 UTC (`Вставленный текст(20261129-220055).txt`) confirms `NativeIntegration=ACTIVE`, `NativeModuleVersion=0.24.32`, `NativeModuleMatchesApp=true`, `BridgeStarted=true`, `Enabled=true`, `SignedIn=true`, `StableRollbackPhase=Healthy`, `StableRollbackAttempts=0`; owner listened and confirmed music works. The initial CHANGED/unknown values were transient during restart; stable state healthy. **Do not infer that long-term playback, VPN transitions or all future version upgrades are proven**: keep normal full-workday regression testing and report actual defects. Preserve historical older DPAPI recovery journal and no automatic rollback.

**Historical owner test procedure (completed 74→75):** Do NOT manually install 75. Start CELIKOM 74 with Yandex Music; background check begins ~2 min after GUI start and repeats ~30 min later; let background download stage without interrupting playback. Then close Yandex Music fully, quit CELIKOM from tray via **Exit** (window X only minimizes), relaunch at safe point. Check About/diagnostics for 0.24.75.0, saved session and native integration. If still 74, export fresh CELIKOM diagnostics, inspect `STABLE_UPDATE_BACKGROUND_CHECK_STARTED`, `STABLE_UPDATE_DOWNLOADED_WAITING_FOR_SAFE_POINT`, `STABLE_UPDATE_RECOVERY_BASE_DEFERRED`, `STABLE_UPDATE_CHECK_FAILED`, install/safe-point events. Do not delete journal or reinstall. Owner-74 signed manifest expires Dec 6, 2026.

**VPN→Next rare pause:** left unchanged by explicit owner decision. No blind Play/timers/W23 audio changes; user intent cannot be proven from W54.

## 0. Next coordinated fix batch — W202 (after public 0.24.77)

The next Windows task is **W202**: fix the current-track/prefetch race in the native resource adapter and make expired-current-source 403 recovery work only for the exact current Yandex entity. W55 proves that `getFileInfo` for prefetch track `42884423` can cancel the pending resolve for current track `27323613`. It also records an expired signed CELIKOM URL and `invalid_audio_token` 403 followed by a fast pause, but the diagnostic cannot attribute that resource or pause to the current decoder; no accepted `SOURCE_EXPIRED_NATIVE_403` recovery event was recorded. Do not overstate the evidence.

- Actual bundle entry: `windows-companion/w23/renderer-entry-w188.mjs` (selected by `windows-companion/w23/build.mjs`); do not patch only the older `renderer-entry.mjs`.
- Keep `route-source-reload-coordinator.mjs` as the shared gate for route/deferred/403 source reloads. Preserve Yandex position and pause state through the existing `QUALITY_CHANGE` path; no speculative Play/Pause/Seek or generic retry timers.
- Green status remains reserved for exact current decoder-source proof. Mapping, catalog status, HTTP 206 and route-source hold are not audible proof.
- Required tests and diagnostic acceptance criteria are listed in W202. Add any new test file to the W98 CI node-test command.

**W202 direct-main exception, explicitly authorized by owner:** commit the focused source/test/version changes directly to `main`; no PR or feature branch. Expected version is **0.24.78.0 / seq25**. Update owner-build JSON, GUI/Supervisor csproj versions, installer version and signed-release workflow defaults together. Verify the signed owner-build run, then dispatch the stable release workflow with the exact owner run reused and `publish_to_production=true`. The owner clicks **Review deployments → Approve and deploy**. Verify customer-stable JSON, public HTTPS manifest/signature/EXE hash, and actual owner-PC OTA **0.24.77 → 0.24.78**.

If direct push is rejected or any CI/signing/public verification fails, stop and report the exact blocker. Do not silently fall back to a PR, bypass protection or publish unverified bytes.

## Historical coordinated fix batch — W201 (0.24.77; superseded by W202)

**Historical only.** The following W201 scope and PR/owner-candidate workflow are retained for audit context; they are not the current task. Do not repeat W201 work.


The owner has finished collecting the current set of observations. The next chat is authorized to implement **exactly three Windows changes** in one coordinated batch:
1. Restore the missing top border on the “Связь с поддержкой” panel.
2. In the Windows-login auto-start state where CELIKOM is enabled but the native Yandex player is not connected, show plain white text: `Откройте Яндекс Музыку или нажмите Стоп → Старт для подключения.` Reuse the existing startup-awaiting-player state; do not alter or merge the separate existing “Выберите песню” state.
3. Prevent the same current track from being reloaded twice by overlapping route recovery and deferred source recovery. W55 diagnostic proves two successful reload paths for track `69125202` at 19:32:56.222Z and 19:32:58.069Z, with `PLAYER_ENGINE_FAST_PAUSE` between them. The owner heard a jerk/apparent rewind; the log does not prove a direct backward SEEK. Inspect the two code paths, coalesce duplicate recovery and preserve current position/state.

Full evidence, acceptance criteria, exclusions and exact owner handoff: [W201](W201-NEXT-SESSION-0.24.77-FIX-BATCH-20261130.md).

- Explicitly leave the rare **VPN enable + Next in the same instant** case untouched: owner agreed not to risk speculative audio changes without a safe proven cause.
- Create a feature branch from current `main`, add targeted tests, run required Windows CI, open one PR and give the owner the **Merge pull request** action. Do not merge on the owner's behalf.
- Expected next candidate identity: **0.24.77.0 / seq24**, after verifying every version/sequence surface.
- Main merge triggers the signed owner-only candidate build. Owner tests that exact artifact. Only after explicit owner acceptance, reuse the exact signed artifact for protected public stable promotion; owner separately clicks **Review deployments → Approve and deploy**. Then verify public 0.24.77/24 metadata, signature/hash over HTTPS, and real OTA **0.24.76 → 0.24.77**.

## 1. Owner-only test (normal development)
- Collect owner feedback, fix in a working branch, add targeted regression tests, verify required CI. Do not mix unrelated Android/extension/server edits. Merge normal PR to main.
- For a new owner candidate, bump version/strictly increasing sequence together in `.github/release/windows-owner-build.json`, GUI and Supervisor .csproj, Inno installer and signed workflow defaults. The main push changing owner-build JSON triggers one owner-only P-256 manifest-signed package build in `.github/workflows/windows-stable-signed-release.yml`. No protected production approval, no public feed update.
- Verify build success, record source commit, version, sequence, run ID, EXE SHA256 and artifact expiry. Deliver only the exact standalone EXE privately to owner (extract and verify if necessary; GitHub artifacts themselves are ZIP transport, not user deliverables). Never publish an unaccepted candidate just to give the owner a download.
- Owner installs/tests the candidate. Collect diagnostics and iterate with a new version if needed. Do not change customer-stable or promote until explicit owner acceptance. From 0.24.68 the signed artifact workflow requests 14-day retention; verify actual expiry against repository policy on the completed run. Keep signed manifest validity separate; verify it before promotion, or retain exact bytes in verified private storage. Do not silently rebuild or substitute an already accepted package.

## 2. Public release (only when owner explicitly accepts)
- Reuse the exact successful owner build, no second compilation. From main run [windows-stable-signed-release.yml](https://github.com/manufact-test/nomusic/actions/workflows/windows-stable-signed-release.yml) with accepted `version`, `sequence`, `reuse_owner_run_id`, blank `expires_at`, `publish_target=floki`, `publish_to_production=true`. Owner approves protected `windows-stable-production` deployment. Verify exact package hash, signed immutable/latest manifest, monotonic sequence and public HTTPS verification success. Check public stable record; never lower signed sequence or bypass signature/hash/PE checks.
- No need to promote every owner candidate: unaccepted iterations can be skipped. Verify actual updater from previous supported public version at safe point, including retained session/native module and absence of surprise downgrade; CI is not proof of real device OTA.
- **Owner-requested no-auto-rollback (PR #125):** from **0.24.71**, Supervisor never launches an older installer. Failed health or timeout records `ManualRecovery`; a later strictly newer signed release is permitted after re-verification of the installed image and retained setup, with failed sequence consumed and encrypted incident preserved. VPN or bridge outages must not change installed version. No user rollback UI. Old installed 68/69/70 still have old Supervisor: this change is **not retroactive**. Owner's 68 requires an independently verified, owner-approved one-time **signed 71 manual upgrade** before testing future 71→72 automatic OTA. A separately installed updater and any owner/admin manual rollback feature require separate design and approval; neither is implemented by PR #125. No automatic public promotion from main.

## 2a. Completed production 74→75 proof
- Prerequisite immutable 74 protected publication [46312180002](https://github.com/manufact-test/nomusic/actions/runs/46312180002) **SUCCESS**, followed by exact signed 75 [46312768005](https://github.com/manufact-test/nomusic/actions/runs/46312768005) **SUCCESS**. All human protected approvals and independent HTTPS/hash/signature verifications passed. No pending deployment gate.
- Owner-device 74→75 OTA **SUCCESS**, followed by native `ACTIVE` / `NativeModuleMatchesApp=true`, login retained and owner-confirmed music playback. Later field testing does not invalidate this verified milestone absent actual new evidence.

## 3. Real 74→75 OTA acceptance, historical context
- 74/21 was manually installed to recover from 71. [PR #144](https://github.com/manufact-test/nomusic/pull/144) repaired stale-LKG blocking discovery and synchronous previous setup download; now in owner-installed 74. 68→69 ManualRecovery retained. Old public 72/seq19 is superseded, owner-only 73/seq20 skipped. Real owner-PC download, safe-point installation, persisted login and native ACTIVE were subsequently CONFIRMED by the 21:59 and 22:00 diagnostics.
- The exact 74 immutable and signed public 75 now both passed production verification. [PR #145](https://github.com/manufact-test/nomusic/pull/145) tests [CI 46310641709](https://github.com/manufact-test/nomusic/actions/runs/46310641709), [Windows integration 46310641765](https://github.com/manufact-test/nomusic/actions/runs/46310641765), [isolated signed OTA 46310641722](https://github.com/manufact-test/nomusic/actions/runs/46310641722) passed; these tests supplemented the later successful owner-device 74→75 OTA. [OTA issue #123](https://github.com/manufact-test/nomusic/issues/123).
## 4. Speed and failure handling
- Floki customer feed promotion is asynchronous: mirror + customer timer caused the 72 verifier's original ~10m wait to finish before public latest moved. **Do not rerun signing/promotion when an isolated public verification retry suffices.** The bounded wait is increased to ~24m (96 × 15s; 35m job) in [PR #140](https://github.com/manufact-test/nomusic/pull/140). Always independently check public latest and full HTTPS EXE hash.
- Independent Linux and Windows checks run in parallel (PR #117). Guard on Floki checks every 30s with minimum 60s event age; recover only verified rejected dispatch chain/no active worker, preserve Android and protected deployment fences (PR #116/#117). If job fails at exactly 10m with zero steps, inspect runner evidence; do not blindly rerun or rebuild.
- If only promotion failed, reuse verified artifacts and rerun failed jobs after correcting cause. Reapprove protected deployment if required. Record observed timings; no guarantee every deployment will finish in seconds (HTTPS verification may poll).

## W202 implementation update — 2 December 2026

The W202 source changes are on `main`; see the implementation and root-cause record in [W202](W202-NEXT-SESSION-0.24.78-CURRENT-TRACK-EXPIRED-URL-FIX-20261202.md).

- W188 exact 5.129.0 compatibility candidate [46865392646](https://github.com/manufact-test/nomusic/actions/runs/46865392646): **SUCCESS**.
- Isolated Windows x64 build [46865392716](https://github.com/manufact-test/nomusic/actions/runs/46865392716): **SUCCESS**.
- The first W98/general CI run stopped before Windows compilation/tests on five pre-existing music-document final-newline lint errors. Those five files received only their missing final newline in `cebceb408dab49d69f05df4721d98cdb53838feb`. The next Windows-source/version push must run W98 again before release.
- Candidate version surfaces are now set to **0.24.78.0 / P-256 seq25** and the signed owner build [46866808820](https://github.com/manufact-test/nomusic/actions/runs/46866808820) succeeded. Public customer stable remains **0.24.77.0 / seq24** pending protected promotion.

## W202 verification and candidate — 2 December 2026

- W188 exact Yandex 5.129.0 compatibility: [46866030158](https://github.com/manufact-test/nomusic/actions/runs/46866030158) — SUCCESS.
- Full Windows W98 integration CI: [46866030013](https://github.com/manufact-test/nomusic/actions/runs/46866030013) — SUCCESS.
- General repository CI: [46866030003](https://github.com/manufact-test/nomusic/actions/runs/46866030003) — SUCCESS.
- Isolated Windows x64 build: [46866029938](https://github.com/manufact-test/nomusic/actions/runs/46866029938) — SUCCESS.
- Candidate version identity is now **0.24.78 / P-256 sequence 25** in owner-build, GUI, Supervisor, installer and signed-release workflow defaults.
- Public customer stable remains **0.24.77.0 / sequence 24** until protected promotion. The signed owner build and exact-artifact promotion remain separate; do not edit the customer-stable record manually.

## W202 signed candidate ready — 2 December 2026

CELIKOM **0.24.78 / P-256 sequence 25** has a successful signed owner build: [46866808820](https://github.com/manufact-test/nomusic/actions/runs/46866808820). The exact EXE SHA-256 is `baabda5ae8c4f9973fd3c0e4a0b51da1eceaaa7e4fef1758c1683e7499d9af28`; the P-256 manifest signatures and six-file Floki transfer were independently verified. Artifact IDs: stable `15596311239`, transfer `15596476077`.

Public customer stable is intentionally still **0.24.77 / sequence 24**. The push-triggered owner run skipped protected promotion because `publish_to_production=false`. The owner must run the signed stable release workflow with `reuse_owner_run_id=46866808820`, `publish_to_production=true`, version `0.24.78`, sequence `25`, target `floki`, then approve the protected `windows-stable-production` environment. The workflow will verify the public customer-stable OTA feed. Do not rebuild or manually edit the customer-stable record.
