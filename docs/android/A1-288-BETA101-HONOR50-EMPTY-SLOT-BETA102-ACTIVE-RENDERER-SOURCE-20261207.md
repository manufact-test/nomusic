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
