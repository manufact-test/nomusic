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

## VERIFIED BETA105 CI AND PRIVATE OWNER DELIVERY — 2026-12-07

- BETA105 source-code commit: `c4984c9e27fcc8be9fe941fb0753dd0d6c83583f` (descriptor lifetime + MODE1 current-source identity).
- Export-trigger commit and exact branch HEAD: `afb42a425b23dd8efb4b65ad219b8fcb8c575717`.
- GitHub Actions [#47847956784](https://github.com/manufact-test/nomusic/actions/runs/47847956784), attempt 1, COMPLETED SUCCESS. JVM issuer/proxy contract job PASS, including descriptor-lifetime and fail-closed regression. Own diagnostic module Gradle build: `BUILD SUCCESSFUL` (`assembleDebug`). Native Android 13 ARM64 + ARMv7 guest boot and publisher-first/clone-second 75-second run PASS. Persistent owner certificate verified: `same_own_signing_certificate=true`; one APK achieved; 16 publisher source splits verified.
- Native verdict is exactly `METRICA_READONLY_NATIVE_MAIN_75S_PASS_NOT_AUDIO`; `stage_a=NO_GO`; provenance explicitly records `acoustic_replacement_proven=false`. Native/runtime gate PASS is **not** evidence of audible ALT.
- Private owner-only DRAFT release ID `472472583`, tag `celikom-a1-owner-47847956784-1`, `draft=true`, target `main`, unpublished: https://github.com/manufact-test/nomusic/releases/tag/untagged-aeb6380c31087a2f89a2
- APK: [`CELIKOM-A1-BETA105-HOST0-Y2025-HONOR50-20261207.apk`](https://github.com/manufact-test/nomusic/releases/download/untagged-aeb6380c31087a2f89a2/CELIKOM-A1-BETA105-HOST0-Y2025-HONOR50-20261207.apk); 71,811,052 bytes; SHA-256 `068f14413617055daa4e01b69c466fa52c50e844d5ef9b8a84f3164ce73190ff`, matches the GitHub asset digest and build log. Install mode remains **UPDATE_EXISTING over BETA104**; do not uninstall or clear app data.
- DRAFT contains APK, README-RU.txt, BUILD-PROVENANCE.json and SHA256SUMS.txt. No public release was made.

## Next action — owner diagnostic only

Install/run BETA105 on HONOR 50 as an update over BETA104, test the same track «Как в 2010», note whether original or ALT is audible, and send the new private diagnostic TXT. Keep the TXT outside GitHub. Do not start BETA106, edit source, launch builds, commit, or change architecture before the TXT is analyzed.
