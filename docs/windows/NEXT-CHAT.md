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

## Immediate task — W202

Fix two related Windows playback defects:
1. A Yandex single `getFileInfo` prefetch can currently be mistaken for a real current-track change and cancel the actual current track's pending CELIKOM resolve. Separate current-player identity from arbitrary file-info requests.
2. W55 observed an expired signed CELIKOM audio URL followed by HTTP 403 `invalid_audio_token` and a fast pause. The diagnostic does not prove that resource belonged to the current decoder; it also contains no accepted `SOURCE_EXPIRED_NATIVE_403` recovery event. Trace the existing exact-current 403 recovery path, fix why it did not record/recover when appropriate, and never reload for a prefetched or stale track.

Preserve the current decoder-proof requirement for green status. Mapping, catalog status, HTTP 206 and route source hold are not proof of audible replacement.

## Critical implementation orientation

- Actual W23 build entry is `windows-companion/w23/renderer-entry-w188.mjs`, bundled by `windows-companion/w23/build.mjs`. Do not patch only the older `renderer-entry.mjs`.
- Read W202 and RELEASE-CYCLE first. Inspect current `main` code/tests; do not restart completed research.
- Owner explicitly authorized direct commit to `main`, no branch and no PR. Run targeted tests and all required CI before release.
- Expected next release: **0.24.78.0 / sequence 25**. Verify and update every version surface, including `windows-owner-build.json`, GUI/Supervisor csproj files, Inno installer and signed-release workflow defaults.
- Push the owner-build identity update to `main`, verify the signed owner-build run, then promote that exact artifact through the protected stable-release workflow. Owner will approve the production deployment. No separate owner-only install/test round is required for this batch.
- Verify public HTTPS manifest/signature/EXE hash and actual OTA **0.24.77 → 0.24.78** on the owner PC. Do not claim completion until the installed version and playback are confirmed.
