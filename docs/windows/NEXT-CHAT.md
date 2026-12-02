
# CELIKOM Windows — next chat handoff

## Current handoff update — 2 December 2026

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

## Technical root causes and completed fixes

1. **Current-track/prefetch race:** file-info request IDs had been treated as current-track identity. The adapter now tracks per-track resolver generations and uses the actual Yandex current entity exposed by `playerSourceRefresh.currentTrackId()`. A prefetch for another song does not cancel the current song's pending resolve.
2. **Missing expired-403 diagnostic:** renderer `report()` rejected digits in event names, silently dropping `SOURCE_EXPIRED_NATIVE_403`. The host also did not observe the renderer callback result. Numeric event codes are accepted and dispatch success/failure is recorded.
3. **Recovery coalescing/dedupe:** the 403 is recorded before scheduling; same-track pending recovery is coalesced; the expired grant is refreshed for the exact current track; completed route restores are not invalidated. Recovery uses the existing `QUALITY_CHANGE` path and does not issue blind playback restarts.
4. **Status integrity:** assignment/mapping is not treated as decoder proof. Green source verification still requires the host's confirmed current decoder URL evidence.

Read these before further code changes:
1. `docs/windows/NEXT-CHAT.md`
2. `docs/windows/RELEASE-CYCLE.md`
3. `docs/windows/W202-NEXT-SESSION-0.24.78-CURRENT-TRACK-EXPIRED-URL-FIX-20261202.md`

Always verify the live `main` HEAD before acting; documentation and music-library commits may advance the branch independently.
