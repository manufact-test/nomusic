# A1-288 — HONOR 50 BETA101 empty stream; BETA102 follow-up renderer source

07.12.2026. Project CELIKOM Android A1 `manufact-test/nomusic`, `experiment/android-a1-metrica-init-state-observer-arm13-20261112`. Previous handoff HEAD: `883a77c6127103f7872df53444947d177074e632`.
Private HONOR 50 diagnostic `CELIKOM-A1-Diagnostics-1796647487123.txt` is never stored in git.

## Exact owner evidence BETA101
Owner hears original song, not ALT. `AUDIO_READ=29 379`, ALT open and close once, errors NONE. Source-batch SESSION_1 S01–S07 SAME_SELECTION, S08 MISSING; SOURCE_FIRST NOT_CONNECTED. B99 15/15 NO_CURRENT_SLOT; B100 15/15 SAME_ALT_DATASOURCE; **B101 15/15 OWNER_STREAMS_EMPTY**, so selected owner Player's current SLOT_B has no SampleStream at all during these ALT-positive reads. Subsequently setter changes source object even though Track and Album references are identical. B101 NEXT_SETTER_AFTER_ALT_ATTEMPT, TRACK_ALBUM_SAME, SOURCE_OTHER, OLD_SLOT_UNAVAILABLE, COMMITTED all ONE. This does not prove which new source is audible; no direct renderer attribution.

## BETA102 exact no-hook observation
- Preserve previous B99/B100/B101 unchanged. The actual verified ALT source is remembered only with **weak references** and the **current successful original setter epoch**.
- A later setter can become a follow-up witness ONLY after same signed original Track+Album, different original Source reference and a successful setter. Invalidate automatically on any Next/replay/new generation.
- From the *existing* signed engine-holder/renderer attach callback and started non-EOS original read callback (only `-4`, `endOfStream==false`), compare the exact current PeriodID + holder SampleStream member + source owned by the original Player's engine with the prior ALT source and newly committed source. Report `B102_FOLLOWUP_ATTACH_*`, `B102_FOLLOWUP_STARTED_NON_EOS_*`. Never claim PCM/audible or change any admission/routing.
- Add JVM regression tests for next source attach+started, unrelated source, and stale generation. Respect `SOURCE_FIRST_BATCH_READ_ONLY=true`; no new hook registration.

## Gates / next step
BETA102 must pass renderer JVM, main JVM, Android #170 compile, real native ARM13, permanent owner signature + UPDATE_EXISTING. Export only a private unpublished DRAFT, no fresh-install or public release. Keep private phone TXT out of git. Once owner runs BETA102 over BETA101 and sends new TXT plus listening result, decide if audible fallback actually follows the new source or another engine. **BETA102 itself is read-only diagnostic, not an audio fix.**

## VERIFIED BETA102 PRIVATE OWNER DELIVERY — 2026-12-07

- BETA102 code commit: `f8b43fce57ef809fe89a94255d8c28ae66ee7560`; exact export-trigger/source HEAD: `089045f54effae04a55225d322a8050b35f480fe`.
- Renderer JVM [#47823702409](https://github.com/manufact-test/nomusic/actions/runs/47823702409) PASS; Android #170 compile [#47823702213](https://github.com/manufact-test/nomusic/actions/runs/47823702213) PASS; source native ARM13 [#47823702189](https://github.com/manufact-test/nomusic/actions/runs/47823702189), attempt 2, SUCCESS.
- **Owner APK delivery**: [#47823910941](https://github.com/manufact-test/nomusic/actions/runs/47823910941), attempt 2, COMPLETED SUCCESS, including ARM13 boot, true 75s publisher-first/clone test, signature verification, private DRAFT delivery. Native verdict `METRICA_READONLY_NATIVE_MAIN_75S_PASS_NOT_AUDIO` is a runtime gate only; **no audible ALT proof**.
- Private unpublished DRAFT release ID **`472312209`** (`draft=true`, `published_at=null`). Four verified assets: APK, README-RU.txt, BUILD-PROVENANCE.json, SHA256SUMS.txt.
- APK: [`CELIKOM-A1-BETA102-HOST0-Y2025-HONOR50-20261207.apk`](https://github.com/manufact-test/nomusic/releases/download/untagged-6873b37d1c368747b26a/CELIKOM-A1-BETA102-HOST0-Y2025-HONOR50-20261207.apk); 71,806,956 bytes; SHA-256 `1333b160ca0df1eddb5519969d71336e703c3c7f34b40b24dffe75b9684f5d8b` matches GitHub asset digest. Persistent owner certificate verified (`same_own_signing_certificate=true`); safe **UPDATE_EXISTING** required without uninstall/data deletion. Private GitHub access required for the download.
- Initial native runs failed Redroid guest boot **before** installing publisher APK (exit 129, Binder/host problem). The two successful independent retries (source and private export) are authoritative; do not label source code as failed.
- **Next:** Owner installs BETA102 over BETA101 on HONOR 50, plays «Как в 2010-м» from 0:00 without seek or Next, listens 20–30 seconds, sends a new **private** TXT and states whether original or ALT sounded. Compare `B102_FOLLOWUP_*` against B101 EMPTY, B100 SAME_ALT, B99 NO_CURRENT_SLOT, S08 and SOURCE_FIRST. Source/renderer routing remains unchanged, and no audible alternate substitution has been proven.
