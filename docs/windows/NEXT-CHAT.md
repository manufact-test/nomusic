## Current release handoff — 2 December 2026

The W202 fixes and regression tests are committed to `main`. Do not repeat the source investigation or re-run old experiments.

- Latest release source/version commit: `bdc4b9d60ca118305c74bb0acce4299e9a25325c`.
- Candidate: **0.24.78.0 / P-256 sequence 25**.
- Signed owner build: [46866808820](https://github.com/manufact-test/nomusic/actions/runs/46866808820) — SUCCESS.
- Stable artifact ID: `15596311239`; Floki transfer artifact ID: `15596476077`.
- EXE SHA-256: `baabda5ae8c4f9973fd3c0e4a0b51da1eceaaa7e4fef1758c1683e7499d9af28`.
- Both P-256 manifest signatures and the six-file transfer were independently verified.
- W188 exact Yandex 5.129.0 compatibility, full Windows W98, general CI and Windows x64 build all passed. See the W202 document for exact run IDs and root-cause analysis.

### Remaining release action

Public stable is still **0.24.77 / sequence 24**. No production deployment has been run yet.

The owner must open [the signed stable release workflow](https://github.com/manufact-test/nomusic/actions/workflows/windows-stable-signed-release.yml) and run it with:
- `version=0.24.78`
- `sequence=25`
- `reuse_owner_run_id=46866808820`
- `publish_target=floki`
- `publish_to_production=true`
- leave `expires_at` empty.

Approve the protected `windows-stable-production` environment. The workflow will re-use the exact signed artifact, promote it and verify the public customer-stable feed. Do not rebuild or modify `.github/release/windows-customer-stable.json` manually.

After the protected deployment succeeds, verify the live manifest/signature and obtain real-PC OTA confirmation from 0.24.77 to 0.24.78: sign-in preserved, NativeIntegration ACTIVE, Supervisor Healthy, no rollback, music continues without forced close. The real-PC behavior cannot be certified from CI alone.

---

# CELIKOM Windows — NEXT CHAT (2 Dec 2026)

## Current baseline

- Scope: **CELIKOM Windows only**. Repository `manufact-test/nomusic`, target branch `main`.
- Public customer stable: **0.24.77.0 / P-256 sequence 24**. Canonical record `.github/release/windows-customer-stable.json`; EXE SHA-256 `721959fffdc6981d270d0942ca908e5175c97f3b193cd1ff01fb55cb8beab480`.
- Owner PC diagnostic `Вставленный текст(20261202-100521).txt` (generated 2026-12-02 10:04:51 UTC) confirms AppVersion 0.24.77.0, NativeIntegration ACTIVE, bridge enabled, signed in, Supervisor Healthy, rollback attempts 0.
- Code HEAD read before the documentation-only handoff save: `2279fa34cb8e2ccc501bdd04eadf5c324a5594cb`. The handoff save adds docs commits, so **verify actual `main` HEAD before source work**.
- Full current task, diagnostic evidence, required tests, scope exclusions and owner release authorization: [W202](W202-NEXT-SESSION-0.24.78-CURRENT-TRACK-EXPIRED-URL-FIX-20261202.md).
- Release mechanics and current stable status: [RELEASE-CYCLE](RELEASE-CYCLE.md).
- W201 is historical and superseded by W202. Do not repeat W201 work or follow its old PR/candidate-test instructions for this task.

## W202 status — source fixes and signed candidate complete

The two W202 source defects are fixed and covered by regressions. Do not repeat the investigation:

- Per-track resolver generations and the actual Yandex current entity prevent a prefetch from cancelling the current track's pending resolve.
- Numeric renderer diagnostics now retain `SOURCE_EXPIRED_NATIVE_403`; same-track recovery coalesces, the exact current grant is refreshed, and the existing `QUALITY_CHANGE` route is used without blind playback restarts.
- Green source status still requires confirmed current-decoder URL evidence.

## Critical implementation orientation

- Actual W23 build entry is `windows-companion/w23/renderer-entry-w188.mjs`, bundled by `windows-companion/w23/build.mjs`. Do not patch only the older `renderer-entry.mjs`.
- Source fixes and regressions are committed to `main`; source/version commit is `bdc4b9d60ca118305c74bb0acce4299e9a25325c`. Always verify the live branch HEAD because music-library documentation commits may advance it independently.
- Owner explicitly authorized direct commits to `main`, no branch and no PR. The full Windows W98, W188, general CI and Windows x64 checks passed.
- Candidate surfaces are already updated to **0.24.78.0 / P-256 sequence 25**. Signed owner build [46866808820](https://github.com/manufact-test/nomusic/actions/runs/46866808820) succeeded; artifacts `15596311239` (stable) and `15596476077` (Floki transfer) were independently inspected and P-256 signatures verified.
- Remaining action is protected production promotion, not another build or manual candidate installation. Run the signed stable release workflow with `version=0.24.78`, `sequence=25`, `reuse_owner_run_id=46866808820`, `publish_target=floki`, `publish_to_production=true`; then approve `windows-stable-production`.
- After promotion, verify the live public HTTPS manifest/signature/EXE SHA and the workflow's public customer-stable OTA verification. Then obtain owner-PC OTA confirmation **0.24.77 → 0.24.78**: session retained, NativeIntegration ACTIVE, Supervisor Healthy, no rollback, music uninterrupted without forced close. Do not claim release complete before both public verification and real-PC confirmation.
