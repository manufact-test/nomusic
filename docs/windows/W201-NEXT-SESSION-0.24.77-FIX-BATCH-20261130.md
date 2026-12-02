# W201 — CELIKOM Windows 0.24.77: next coordinated fix batch (30 Nov 2026)

**Status:** planning/handoff only. No W201 code changes, version bump, build, merge, or publication have been made.

## Current baseline

- Repository: `manufact-test/nomusic`, branch `main`.
- Current public stable: **0.24.76.0 / P-256 sequence 23**.
- Exact customer-stable record: SHA-256 `a6387511fe7a59d7f91dc30fbbe02fa70cff1c0e8b45ae55877af4119bcd42d7`, `.github/release/windows-customer-stable.json`.
- Signed public release run [46422299600](https://github.com/manufact-test/nomusic/actions/runs/46422299600) completed successfully after owner approval. Protected Floki stage and public HTTPS verification succeeded.
- PR [#146](https://github.com/manufact-test/nomusic/pull/146) merged as code commit `e0ddc437e5e61453a9e07027c262020b01ffb64e`. Owner 0.24.76 build run [46419878708](https://github.com/manufact-test/nomusic/actions/runs/46419878708) succeeded; owner-approved public promotion reused that exact signed artifact.
- Latest owner diagnostic: `Вставленный текст(20261130-193336).txt`, generated 2026-11-30 19:33:14 UTC, AppVersion 0.24.76.0, NativeIntegration ACTIVE, BridgeStarted, Enabled, SignedIn, Supervisor Healthy, rollback attempts 0.
- Next candidate, if all three fixes pass, is expected to be **0.24.77.0 / sequence 24**. Verify every version/sequence surface against current main before changing anything.

## Exactly three requested fixes

### 1. Restore the missing top border on “Связь с поддержкой”

- Owner screenshot: `image(20261130-183652).png`.
- The support/contact panel has left, right and bottom border but no top border.
- Restore only the missing top edge, matching the existing panel border thickness, color, radius and spacing. No redesign or unrelated UI changes.

### 2. Add the short Yandex startup hint in the compact window

Show this exact text:

`Откройте Яндекс Музыку или нажмите Стоп → Старт для подключения.`

Requirements:
- Plain, ordinary **white text**. No green highlight, badge, colored background, border, or decorative treatment.
- Show only in the specific Windows-login auto-start state where CELIKOM is enabled/running but the native Yandex player has not connected yet.
- Inspect and reuse the existing startup-awaiting-player state (currently identified as `_autorunAwaitingNativePlayer`, if still present); do not invent a second connection detector or change auto-start/Start/Stop behavior.
- Hide the hint once the native Yandex player connects.
- Keep the existing “Выберите песню” / choose-track state separate and unchanged. That existing prompt applies when Yandex is already connected but no track is selected. Do not replace, merge, or regress it.

### 3. Prevent duplicate source reload after route recovery

Owner heard the last song jerk and appear to jump backwards. The latest W55 log provides direct evidence of two successful reload paths for the same track, but does **not** prove an explicit backward SEEK command.

Diagnostic: `Вставленный текст(20261130-193336).txt`, track `69125202`:

- `19:32:55.293Z` — `NATIVE_CURRENT_SOURCE_REVALIDATE`
- `19:32:55.294Z` — `NATIVE_REPLACEMENT_SOURCE_RELOAD`
- `19:32:55.296Z` — `NATIVE_ROUTE_RECOVERY_RESUMED`
- `19:32:56.222Z` — `NATIVE_REPLACEMENT_SOURCE_RELOAD_OK`
- `19:32:57.139Z` — `SOURCE_DEFERRED_PROMOTED` and `SOURCE_RECOVERY_SCHEDULED`
- `19:32:57.559Z` — `PLAYER_ENGINE_FAST_PAUSE`
- `19:32:58.060Z` — `SOURCE_RECOVERY_RETRY`
- `19:32:58.061Z` — `SOURCE_RECOVERY_GRANTED`
- `19:32:58.069Z` — `SOURCE_RECOVERY_RELOAD_OK`

This proves a route-recovery reload and a deferred-source-recovery reload both succeeded for track `69125202` about 1.85 seconds apart. The suspected cause is overlapping recovery paths; inspect the actual call sites before choosing the fix.

Target behavior:
- Coalesce/serialize route revalidation and deferred source recovery for the same current track and recovery epoch.
- If the current source was already successfully reloaded by route recovery, the deferred retry must recognize that and not reload it again.
- A stale retry must not act on a track that is no longer current.
- Preserve playback position and the existing Yandex playback state; do not issue speculative Play, Pause, Seek, or reload commands.
- Add regression tests for overlapping route/deferred recovery, already-restored current source, and track change while a retry is pending.
- If a safe deduplication cannot be established from the code, stop and report the blocker rather than risk working audio.

## Explicitly out of scope

- **VPN enabled + Next pressed in the same instant:** owner explicitly agreed not to change this rare race because a safe causal fix has not been established. Do not add forced Play, generic timers, or speculative audio recovery.
- Do not change the existing “Выберите песню” prompt.
- Do not redesign playback, replace the Yandex player, change the native audio adapter, alter Yandex original files, or change account/DPAPI state, Supervisor rollback policy, or public updater logic.
- Scope is **CELIKOM Windows only**.

## Required implementation and merge workflow

1. Read `docs/windows/NEXT-CHAT.md`, `docs/windows/RELEASE-CYCLE.md`, this W201, and inspect the current `main` code/tests for all three exact areas.
2. Start a fresh working branch from current `main`. Do not edit or push code directly to `main`.
3. Implement the three fixes as one coordinated batch, with targeted tests. Keep the diff limited to these items.
4. Run all relevant Windows unit/integration tests and required CI. Do not claim success while any required check is pending or failing.
5. Open one PR targeting `main`, provide the owner the PR link and the GitHub **Merge pull request** action. **Do not merge on the owner's behalf**; wait for the owner to click.
6. The expected release identity is **0.24.77.0 / sequence 24**, but verify all project version surfaces and signing workflow inputs before setting it. The PR/main merge should trigger the signed **owner-only** candidate build via the normal `windows-owner-build.json` path. Verify the exact run, EXE, SHA-256, P-256 manifest signature and expiry.
7. Owner installs and checks the candidate. Only after explicit owner acceptance, reuse the exact signed artifact in the protected stable release workflow. The owner must separately click **Review deployments → Approve and deploy** for public production. A merge to `main` alone does not update the customer feed.
8. Verify `.github/release/windows-customer-stable.json` is 0.24.77 / seq24, verify public manifest and EXE hashes/signature over HTTPS, then test actual OTA **0.24.76 → 0.24.77** on the owner PC. Confirm session, NativeIntegration ACTIVE, Supervisor Healthy, no rollback and working music.

## Owner-facing summary

Only these three changes are requested: **support panel top border; short white Yandex startup hint for auto-start awaiting the player; prevent the same track from being reloaded twice by overlapping route/deferred recovery.** No other fixes are authorized in this batch.
