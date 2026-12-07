> **Порядок приватных APK:** согласование каждой тестовой сборки отменено. Не спрашивать владельца заново; самостоятельно выпускать после CI. См. A1-285. Архивные ограничения на отдельное разрешение ниже не действуют.

> **Follow-up handoff 06.12.2026:** The owner is now moving to a fresh BETA92 HONOR 50 diagnostic. The next chat must read [№272](A1-272-NEXT-CHAT-BETA92-WAIT-FRESH-HONOR50-DIAGNOSTICS-20261206.md) and wait; do not make source/CI/build/release changes before the complete new TXT arrives. This note supersedes the older "owner-phone next action" as the current developer handoff state; the APK receipt and original test instructions below remain historical evidence.

# A1-271 — BETA92 private owner APK delivered; wait for HONOR 50 diagnostics

Date: 2026-12-06

## Status (verified GitHub receipts)

- Current tested source commit (APK provenance): `c7fb1b66d5e6a4a830eba2acf3cf78b247e44fad`.
- Full non-export BETA92 native acceptance run: [#47687269084](https://github.com/manufact-test/nomusic/actions/runs/47687269084) — **SUCCESS**, JVM and native ARM13 publisher-first checks.
- Established push trigger `[export-beta-audio]` on a README-only commit `c7fb1b66` launched [owner export run #47691089009](https://github.com/manufact-test/nomusic/actions/runs/47691089009) — **SUCCESS**. JVM and native ARM13 succeeded; owner signer, UPDATE_EXISTING and private draft receipt passed.
- Owner signer provenance: `PERSISTENT_OWNER_SIGNER`; installed/apk certificate SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`; `owner_apk_signer_verified=true`; fresh-install authorization false; update mode `UPDATE_EXISTING`.
- BETA92 APK asset: `CELIKOM-A1-BETA92-HOST0-Y2025-HONOR50-20261206.apk`, 71,794,668 bytes, SHA-256 `3c7fe7c57afcd1945a103ed40dc0c6c857e9668de583fd2c0e73e27189fd0bf6`.
- Draft release ID `471476363`, tag `celikom-a1-owner-47691089009-1`, `draft=true`, `published_at=null`; source branch remains `experiment/android-a1-metrica-init-state-observer-arm13-20261112`. `main` is only the draft distribution envelope target, not APK source.
- [Private draft](https://github.com/manufact-test/nomusic/releases/tag/untagged-3a02a9d515b0b9625b34); [owner APK download](https://github.com/manufact-test/nomusic/releases/download/untagged-3a02a9d515b0b9625b34/CELIKOM-A1-BETA92-HOST0-Y2025-HONOR50-20261206.apk).
- Exactly four release assets verified: APK, `README-RU.txt`, `BUILD-PROVENANCE.json`, `SHA256SUMS.txt`. The workflow checked source SHA, branch, all sizes and GitHub asset digests before printing `CELIKOM_A1_PRIVATE_DRAFT_READY`.
- Source logic has not changed after BETA92's Timeline period-index fix; only source contracts, owner README, and documentation were updated to pass verified regressions and trigger export.

## Why this build exists

On HONOR 50, BETA91 received an owner grant and exact selected Child → Factory → nested Factory → DataSource chain, with S01–S08 same-selection, but `DATASOURCE_ARMED/AUDIO_OPEN/AUDIO_READ=NONE`, `CELIKOM_REPLACEMENT=NOT_CONNECTED`. PeriodID factory UID and current PlaybackInfo UID differed by reference. BETA92 permits a narrowly bounded, same-Timeline period-index fallback, while retaining exact period/ad fields, rechecking player/source/epoch identities and the strict selected-child observer.

**This remains an experimental hypothesis, not a confirmed audible repair.** Native CI returned `METRICA_READONLY_NATIVE_MAIN_75S_PASS_NOT_AUDIO` and `audio_or_account_tested=false`, so only an owner handset diagnostic and hearing the approved alternate can prove it.

## Owner-phone next action

1. Install BETA92 over BETA91 on HONOR 50; do not uninstall, clear data or perform fresh install.
- Архивное требование отдельного разрешения на тестовую APK отменено. Действуют только обязательные CI, постоянная подпись и приватный DRAFT.
3. Listen for the CELIKOM alternate for 20–30 seconds. Only if alternate sound really plays, then briefly check pause/resume, seek, Next/Prev.
4. Send complete exported `CELIKOM-A1-Diagnostics-*.txt`, whether audio works or fails.

## Next developer action (after diagnostic)

Read the entire TXT before modifying code. Pin the diagnostic marker and same first-open evidence; inspect `CURRENT_PERIOD_UID_INDEX`, `AUDIO_CHROMA120_MODE0_FACTORY_PLAYER_CURRENT`, `AUDIO_CHROMA120_MODE0_SELECTED_FIRST_OPEN`, `DATASOURCE_ARMED`, `AUDIO_OPEN`, `AUDIO_READ`, `ALT_OPEN_FAILURE`, `ALT_READ_FAILURE` and renderer current-period witness. Do not equate hook registration or generic decode with acoustic success.

Frozen: plan #204, #120/HOST0, persistent owner signer, `SOURCE_FIRST_BATCH_READ_ONLY=true`; exact owner Track/Album/edition and first-open source proof; no guessed NONZERO offset, no original/ALT mixing, no second player, no public release, no new signer or architecture. Do not restart competitor research (#248).
