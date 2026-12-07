# A1-289 — BETA102 HONOR 50: NEXT_SOURCE attaches; BETA103 exact subsequent read gate

07.12.2026. Project `manufact-test/nomusic`, `experiment/android-a1-metrica-init-state-observer-arm13-20261112`; BETA102 last handoff `b73925967d576f31cd0ef92d48e1b4b1f7b003e4`.
Private HONOR 50 diagnostic `CELIKOM-A1-Diagnostics-1796649236631.txt` must **not** enter GitHub.

## Confirmed BETA102, audible fail
Owner hears original, not ALT. `DIAGNOSTIC_BUILD=NAV_V102_Y2025_FOLLOWUP_RENDERER_SOURCE_READONLY`; 29 379 positive ALT reads, one open/close, no ALT I/O failure. B99 all sampled reads NO_CURRENT_SLOT, B100 all same current owner ALT DataSource, B101 owner SampleStream EMPTY, next successful setter keeps original Track+Album Java refs but changes source. New B102: `FOLLOWUP_ATTACH_NEXT_SOURCE=ONE`, `FOLLOWUP_ATTACH_OLD_ALT_SOURCE/OTHER_SOURCE/UNAVAILABLE=NONE`, all `FOLLOWUP_STARTED_NON_EOS_*=NONE`. Source batch SESSION_1 S01–S07 SAME_SELECTION, S08 MISSING; SESSION_2 S05 setter and S06 prepare same, S07/S08 missing; `SOURCE_FIRST=NOT_CONNECTED`. Renderer elsewhere observed started non-EOS results, but this log does **not** relate them to exact B102 NEXT_SOURCE attached stream.

## BETA103 bounded read-only next step
In existing signed `onAttach` after exact current B102 NEXT_SOURCE observer, preserve weak (renderer, SampleStream, Player engine, holder) anchored to the same committed setter epoch, **never** confer admission. In existing `onRendererTypeStateRead` collect at most 64 callbacks after this attach and separate unmatched renderer from exact renderer+SampleStream; distinguish ENABLED vs STARTED, non-sample, -4 with EOS true/unknown/false and current slot/PeriodID. Expose read-only detach, different-stream reattach, Next/supersede before observed STARTED/non-EOS. No source-to-audio promotion and no added hooks.

Preserve Y2025 #120/HOST0, SOURCE_FIRST_BATCH_READ_ONLY=true, original full gates, one native player, no Windows/main change. Regression test exact NEXT_SOURCE with ENABLED, -3, EOS unknown and -4 false, OTHER renderer, subsequent generation clearing. Gate JVM and native Android13 ARM64/ARMv7, owner permanent signature and UPDATE_EXISTING. Export only a private unpublished DRAFT per A1-285 after all PASS.

## State
BETA103 source revision and CI receipt are verified below. APK delivered in an unpublished private DRAFT. **Next chat must wait for fresh HONOR 50 BETA103 TXT and owner listening report; make no changes, builds, or commits until diagnostic arrives.** No assertion of audible replacement until owner confirmation.

## VERIFIED BETA103 PRIVATE OWNER DELIVERY — 2026-12-07

- BETA103 source code commit `872747226176c4ce366545dc3809ff3d9a80da84`; exact export-trigger/source HEAD `67763ce1f055545a283f6747dd8358eb273c34ef`.
- Renderer JVM Actions [#47828812987](https://github.com/manufact-test/nomusic/actions/runs/47828812987) PASS; Android #170 compile [#47828813100](https://github.com/manufact-test/nomusic/actions/runs/47828813100) PASS; control source native ARM13 [#47828812984](https://github.com/manufact-test/nomusic/actions/runs/47828812984) SUCCESS.
- **Owner APK delivery**: [#47829235287](https://github.com/manufact-test/nomusic/actions/runs/47829235287), attempt 1, COMPLETED SUCCESS, including ARM13 boot, genuine 75s publisher-first/clone test, signature verification, private DRAFT delivery. Native verdict `METRICA_READONLY_NATIVE_MAIN_75S_PASS_NOT_AUDIO` is a runtime gate only; **no audible ALT proof**.
- Private unpublished DRAFT release ID **`472342332`** (`draft=true`, `published_at=null`). Four verified assets: APK, README-RU.txt, BUILD-PROVENANCE.json, SHA256SUMS.txt.
- APK: [`CELIKOM-A1-BETA103-HOST0-Y2025-HONOR50-20261207.apk`](https://github.com/manufact-test/nomusic/releases/download/untagged-0ecf655cc9789d12ff0f/CELIKOM-A1-BETA103-HOST0-Y2025-HONOR50-20261207.apk); 71,806,956 bytes; SHA-256 `c8cf7cfaba1dc3261bf4f3a062b20dfd952d4e62a2b4f50d0177f97e5d7ea28e` matches GitHub asset digest and build log. Persistent owner certificate verified (`same_own_signing_certificate=true`); safe **UPDATE_EXISTING** required without uninstall/data deletion. Private GitHub access required for the download.
- **Next:** Owner installs BETA103 over BETA102 on HONOR 50, plays «Как в 2010-м» from 0:00 without seek or Next, listens 20–30 seconds, sends a new **private** TXT and states whether original or ALT sounded. Compare `B103_*` against B102 NEXT_SOURCE attach, B101 EMPTY, B100 SAME_ALT, B99 NO_CURRENT_SLOT, S08 and SOURCE_FIRST. Source/renderer routing remains unchanged; do not claim audible success before phone confirmation.
