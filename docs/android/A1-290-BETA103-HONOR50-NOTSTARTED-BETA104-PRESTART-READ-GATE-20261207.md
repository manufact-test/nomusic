# A1-290 — HONOR 50 BETA103 original audible; BETA104 prestart read gate

07.12.2026. Project manufact-test/nomusic, branch experiment/android-a1-metrica-init-state-observer-arm13-20261112. Private HONOR 50 TXT stays outside Git.

## Observed owner BETA103
Owner reports original song; no audible ALT. BETA103 marker confirmed. ALT OPEN/READ/CLOSE 1 / 29 379 / 1 with no ALT failures. B99 NO_CURRENT_SLOT, B100 SAME_ALT_DATASOURCE, B101 owner STREAMS_EMPTY all persist during ALT reads. Subsequent original setter commits SAME_TRACK/ALBUM other Source. B102 sees exact NEXT_SOURCE attach. B103 exact next renderer+stream callbacks FEW, **all NOT_STARTED**, OTHER_RENDERER NONE; STARTED_NO_SAMPLE/EOS_UNKNOWN/EOS_TRUE/NON_EOS all NONE. DETACH/REATTACH/SUPERSEDE before STARTED NONE. Global CODEC_CONFIG_AAC and STARTED non-EOS callbacks exist, but **not attributed to exact NEXT_SOURCE**. SESSION_1 S01–S07 SAME_SELECTION, S08 MISSING; SESSION_2 S05/S06 SAME_SELECTION, S07/S08 MISSING; SOURCE_FIRST NOT_CONNECTED. So ALT bytes from first Source never proved to reach playing decoder.

## Narrow BETA104 read-only extension
Do not promote B103 NEXT_SOURCE attach into active audio. Only for the existing verified NEXT_SOURCE renderer+SampleStream in original read callback when state != 2, classify state 0/1/other; results -3/-5/-4 by EOS; revalidate original owner Player, current SLOT_B + exact PeriodID + holder stream and original period Source reference (NEXT/OLD_ALT/OTHER/UNAVAILABLE). 64-callback total budget, existing generation invalidation, no additional hook or alternate admission. Add synthetic regression for exact enabled -3, state0 -4 non-EOS and swapped original period source; ensure all remain non-S08.

Preserve Y2025 #120/HOST0, SOURCE_FIRST_BATCH_READ_ONLY=true, existing original byte/decoder/PCM policies, permanent owner signing and UPDATE_EXISTING. No Windows/main/backend changes, no public release. Keep private phone TXT outside git. After source CI/JVM + Android #170 compile + native ARM13 + signer complete PASS, only an unpublished owner DRAFT is allowed under A1-285. **At document creation BETA104 is source work, not an exported or audibly verified APK.**
