# A1-289 — BETA102 HONOR 50: NEXT_SOURCE attaches; BETA103 exact subsequent read gate

07.12.2026. Project `manufact-test/nomusic`, `experiment/android-a1-metrica-init-state-observer-arm13-20261112`; BETA102 last handoff `b73925967d576f31cd0ef92d48e1b4b1f7b003e4`.
Private HONOR 50 diagnostic `CELIKOM-A1-Diagnostics-1796649236631.txt` must **not** enter GitHub.

## Confirmed BETA102, audible fail
Owner hears original, not ALT. `DIAGNOSTIC_BUILD=NAV_V102_Y2025_FOLLOWUP_RENDERER_SOURCE_READONLY`; 29 379 positive ALT reads, one open/close, no ALT I/O failure. B99 all sampled reads NO_CURRENT_SLOT, B100 all same current owner ALT DataSource, B101 owner SampleStream EMPTY, next successful setter keeps original Track+Album Java refs but changes source. New B102: `FOLLOWUP_ATTACH_NEXT_SOURCE=ONE`, `FOLLOWUP_ATTACH_OLD_ALT_SOURCE/OTHER_SOURCE/UNAVAILABLE=NONE`, all `FOLLOWUP_STARTED_NON_EOS_*=NONE`. Source batch SESSION_1 S01–S07 SAME_SELECTION, S08 MISSING; SESSION_2 S05 setter and S06 prepare same, S07/S08 missing; `SOURCE_FIRST=NOT_CONNECTED`. Renderer elsewhere observed started non-EOS results, but this log does **not** relate them to exact B102 NEXT_SOURCE attached stream.

## BETA103 bounded read-only next step
In existing signed `onAttach` after exact current B102 NEXT_SOURCE observer, preserve weak (renderer, SampleStream, Player engine, holder) anchored to the same committed setter epoch, **never** confer admission. In existing `onRendererTypeStateRead` collect at most 64 callbacks after this attach and separate unmatched renderer from exact renderer+SampleStream; distinguish ENABLED vs STARTED, non-sample, -4 with EOS true/unknown/false and current slot/PeriodID. Expose read-only detach, different-stream reattach, Next/supersede before observed STARTED/non-EOS. No source-to-audio promotion and no added hooks.

Preserve Y2025 #120/HOST0, SOURCE_FIRST_BATCH_READ_ONLY=true, original full gates, one native player, no Windows/main change. Regression test exact NEXT_SOURCE with ENABLED, -3, EOS unknown and -4 false, OTHER renderer, subsequent generation clearing. Gate JVM and native Android13 ARM64/ARMv7, owner permanent signature and UPDATE_EXISTING. Export only a private unpublished DRAFT per A1-285 after all PASS.

## State
BETA103 source revision and CI receipt will be added only after verification. No assertion of audible replacement until owner listening/TXT.
