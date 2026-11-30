# CELIKOM Windows — NEXT CHAT (30 Nov 2026)

## Current baseline — public stable 0.24.76.0

- Scope: **CELIKOM Windows only**. Repository `manufact-test/nomusic`, branch `main`.
- Public customer stable is **0.24.76.0 / P-256 sequence 23**. Customer record: `.github/release/windows-customer-stable.json`; EXE SHA-256: `a6387511fe7a59d7f91dc30fbbe02fa70cff1c0e8b45ae55877af4119bcd42d7`.
- PR [#146](https://github.com/manufact-test/nomusic/pull/146) is merged. Owner candidate run [46419878708](https://github.com/manufact-test/nomusic/actions/runs/46419878708) succeeded. Owner-approved protected public release [46422299600](https://github.com/manufact-test/nomusic/actions/runs/46422299600) completed successfully; Floki stage and public HTTPS verification passed.
- Owner is already testing 0.24.76. Latest diagnostic `Вставленный текст(20261130-193336).txt`: AppVersion 0.24.76.0, NativeIntegration ACTIVE, BridgeStarted, Enabled, SignedIn, Supervisor Healthy, rollback attempts 0.
- Detailed exact task/evidence/release instructions: [W201](W201-NEXT-SESSION-0.24.77-FIX-BATCH-20261130.md). Release mechanics: [RELEASE-CYCLE](RELEASE-CYCLE.md). Historical 0.24.76 workday batch: [W200](W200-02476-WORKDAY-FIELD-BATCH-20261130.md).

## Next work — exactly three fixes

1. **UI:** restore the missing top border on the “Связь с поддержкой” panel. Match the existing border; do not redesign the panel.
2. **Startup hint:** in the Windows-login auto-start state where CELIKOM is enabled but the native Yandex player has not connected, show this exact text in plain white with no green highlight, badge, background or border:
   `Откройте Яндекс Музыку или нажмите Стоп → Старт для подключения.`
   Reuse the existing startup-awaiting-player state (identified as `_autorunAwaitingNativePlayer`, verify it still exists). Keep the existing “Выберите песню” state separate and unchanged; it applies after Yandex is connected but no track is selected.
3. **Duplicate source reload:** latest W55 diagnostic shows two successful reload paths for the same track `69125202` after route recovery:
   - `19:32:55.293Z` current-source revalidation / replacement reload;
   - `19:32:56.222Z` `NATIVE_REPLACEMENT_SOURCE_RELOAD_OK`;
   - `19:32:57.139Z` deferred source recovery scheduled;
   - `19:32:57.559Z` `PLAYER_ENGINE_FAST_PAUSE`;
   - `19:32:58.069Z` `SOURCE_RECOVERY_RELOAD_OK`.
   Inspect both code paths and coalesce them so a source already restored by route recovery is not reloaded again by deferred recovery. Reject stale retries after track change. Preserve position and player state. Do not send speculative Play/Pause/Seek commands. The log proves two reload successes, not an explicit backward SEEK; owner heard a jerk and apparent rewind.

## Work rules

- Read [W201](W201-NEXT-SESSION-0.24.77-FIX-BATCH-20261130.md) and [RELEASE-CYCLE](RELEASE-CYCLE.md) first; inspect current `main` code/tests before editing.
- Do not touch anything outside the three fixes. No broad playback refactor, no new player, no changes to Yandex original files, native audio adapter, account/DPAPI state, Supervisor rollback, or updater behavior.
- **Explicitly out of scope:** rare race where the owner enables VPN and presses Next in the same instant. Owner agreed not to fix it without a safe, proven cause. No forced Play, generic timers or speculative recovery.
- Create a fresh working branch from current `main`; implement all three as one small coordinated batch, add targeted tests, and run required Windows CI. Do not push code directly to `main`.
- Expected next candidate identity is **0.24.77.0 / sequence 24**; verify all version surfaces before bumping.
- Open one PR to `main` and give the owner the **Merge pull request** button. **Do not merge for the owner.**
- After owner clicks merge, verify main and the signed owner-only candidate build. Owner tests that exact candidate.
- For actual customer OTA, main merge is not enough: after explicit owner acceptance, reuse the exact signed artifact in the protected stable release and ask the owner to click **Review deployments → Approve and deploy**. Verify customer stable record, public HTTPS/signature/hash, then test real OTA **0.24.76 → 0.24.77** on the owner's PC.
- Never claim complete until checks pass and owner confirms the actual install/playback. Do not automatically publish or roll back.

## Previous completed baseline

- 0.24.76 / seq23 fixes from PR #146: manual GUI launch no longer inherits Windows-login auto-resume timer; startup/button/tray provenance and per-track authenticated catalog status diagnostics were added. Preserve this working behavior.
- Real owner OTA 74→75 and 75→76 release processes are documented in [RELEASE-CYCLE](RELEASE-CYCLE.md). Keep them as historical proofs; do not repeat or rebuild those versions.
