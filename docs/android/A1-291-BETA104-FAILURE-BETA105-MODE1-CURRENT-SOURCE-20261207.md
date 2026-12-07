# A1-291 — BETA104 HONOR50 failure → BETA105 MODE1 current-source identity (2026-12-07)

## BETA104 diagnostic result

Owner confirmed no audible replacement; original Yandex track remained audible.

The TXT CELIKOM-A1-Diagnostics-1796653457902.txt confirms:
- ALT DataSource opened and returned 29,379 positive reads.
- B101: owner renderer streams were empty during those ALT reads.
- B102: a later NEXT_SOURCE attach was observed.
- B103/B104: exact NEXT_SOURCE renderer+SampleStream callbacks were only NOT_STARTED; B104 saw state 1 and pre-start -3. No STARTED non-EOS read was proven.
- S08_RENDERER is MISSING; SOURCE_FIRST is NOT_CONNECTED.
- AAC codec config/audio start remained present; MPEG codec config was NONE. No acoustic replacement proof.
- Target source batch had multiple setter epochs: Track and Album references were reused, Source references were not. SESSION_1 reached S01–S07; SESSION_2 had S01/S05/S06 but no complete child/factory/open chain. Current creator/source join rejected SETTER_EPOCH_NOT_TARGET.

## Confirmed descriptor-lifetime defect

The first-open attempt captured the exact descriptor (SAME_REF), but the successful-open callback later reported the descriptor unavailable. StageBAudioEvidence.markSourceTouched() released firstOpenDescriptorPin at open-attempt entry, before the original open() returned. That could drop the only strong reference while the weak source-batch lineage still needed it.

BETA105 now keeps the descriptor pinned through the exact pending/committed DataSource lifetime and releases it only on that source's close/failure or descriptor rebind. A sibling product cannot release the committed source's pin.

## BETA105 read-only MODE1 witness

BETA104 showed the active current renderer source was not connected to the Mode0 child source chain. The Mode1 route had only recorded Of6 returns, discarding the identity of non-Of6 returns. BETA105 now:
- retains a bounded weak identity list for all original Mode1 returns, including non-Of6;
- compares the active current-period Source against those returns by object identity at the existing strict current PeriodID/SLOT_B renderer read;
- emits only finite relation enums (SAME_CURRENT_PERIOD_SOURCE_OF6, SAME_CURRENT_PERIOD_SOURCE_NON_OF6, DIFFERENT, NOT_SEEN, WEAK_HISTORY_LOST, SATURATED, AMBIGUOUS).

No new hook, no source replacement, no admission/grant change, no codec change, no PCM/AudioTrack path. SOURCE_FIRST_BATCH_READ_ONLY=true remains unchanged. This is diagnostic only and cannot claim audible ALT.

## BETA105 verification gates

- Stage B Java fail-closed regression: descriptor remains pinned through open and is released for the exact pending/committed source at close/failure.
- Mode1 identity regression: exact reference match, non-match, null and unseen history.
- Native renderer JVM regression and static source audit.
- Android #170 read-only module compile.
- Native Android 13 ARM64/ARMv7 and clone-alone differential.
- Existing persistent owner signer; UPDATE_EXISTING only.
- Private owner-only DRAFT export only after all gates pass. Public release remains forbidden.

## Next action

Install the private BETA105 APK over BETA104 on HONOR 50, play the same target track, note whether original or ALT is audible, and send the new private diagnostic TXT. Do not start BETA106 or change source architecture before that TXT.
