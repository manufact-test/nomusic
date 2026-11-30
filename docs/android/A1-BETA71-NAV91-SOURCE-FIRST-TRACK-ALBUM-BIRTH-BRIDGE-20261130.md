# CELIKOM Android A1 — BETA71 NAV91 exact Track/Album birth bridge (30 Nov 2026)

## Current repository checkpoint

- Repository: `manufact-test/nomusic`.
- Branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`.
- Exact Android code build source: `89832e9551c103b223fc59a0b4d473b577fe6cc3`.
- Subsequent branch commits add documentation and one comment to the CI workflow; no Android runtime/source code changed after this source commit.
- Main implementation commit: `8b03bbc5fb6f90fa13590b9f628d23e1f369e595`.
- Corrected implementation commit (removes classifier side effect): `e040c9a05a84067eaee003488bb624b56bf64ec5`.
- Final source/CI contract commit: `89832e9551c103b223fc59a0b4d473b577fe6cc3`.
- Build marker: `A1_BETA71_NAV91_TRACK_REUSE_ALBUM_BIRTH_BRIDGE_20261130`.
- Diagnostic marker: `NAV_V71_TRACK_REUSE_ALBUM_BIRTH_BRIDGE_READONLY`.

BETA71 NAV91 is a **read-only diagnostic change**. It does not create a player, replace a source, alter playback, change grants, or enable Stage A.

## Why this change was needed

BETA70 NAV90 already established the same Descriptor reference through the source-qualified Child, Factory Entry, Factory Return and first successful original Open callbacks. The remaining S02 failure was the constructor's missing Track/Album pair: the constructor context did not retain those references even though the exact selected tCa creator birth did.

The Track→Album registry can also become unavailable when the same Track object is reused with another Album. A global latest/first Album guess is not acceptable. BETA71 adds a narrow alternate proof, not a fallback guess.

## BETA71 change

1. **Exact successful setter tuple check.** `NativeSourceBatchTrace.hasUniqueSuccessfulTuple(track, album, source)` checks that exactly one successful, non-invalid setter epoch has the same live Track, Album and original Player Source references. It rejects duplicate exact tuples, a wrong Album, a wrong Source, or a competing live same-Source candidate whose Album reference was lost. It does not mutate evidence counters.
2. **Creator birth remains exact.** `StageBAudioEvidence.exactFlowCreatorBirthForLiveSource(wrapper)` accepts only one unconflicted original tCa creator birth with exact creator-owned Track+Album, exact same observed Track, the same live wrapper's Player Source and the unique successful setter tuple. It uses existing weak references only.
3. **No link-restoration side effect.** The helper scans the bounded wrapper-link list directly. It does not call `findByWrapper()`, because that helper can restore an evicted link and change the historical classifier result. This was caught by the existing NAV48 regression and corrected in commit `e040c9a...`.
4. **Explicit classification 21.** `FLOW_TRACK_REUSED_ALBUM` is emitted only when the exact creator birth pair is intact and the same original Player Source setter tuple uniquely identifies it, while the global Track→Album association is unavailable. The exact pair can then be returned to the existing read-only observer. Any duplicate wrapper, weak loss, source mismatch, conflicting Album or duplicate setter tuple fails closed.
5. **S02 alternate proof is named.** If and only if both constructor Track and Album references are absent, the exact source-qualified child callback may provide `EXACT_CHILD_FLOW_BIRTH`. The Descriptor must still be the same object at Child, Factory Entry, Factory Return and first successful original Open; constructor conflict, partial/lost references, wrong Descriptor/Album or incomplete chain remain rejected.
6. **S08 remains strict.** The same exact Track+Album+Source tuple must reach the already guarded current renderer callback, with the original PeriodID/SLOT_B/source, successful original Open, positive original read and full S02 chain. No latest-setter fallback or additional audio read is introduced.

## Regression coverage

- `NativeSourceBatchTraceTest`: exact child-birth bridge can satisfy S02 only when explicitly attested; missing child-birth proof remains MISSING; duplicate exact setter tuples and wrong Album/Source are rejected; S08 still requires the complete chain.
- `NativeRendererStreamEvidenceTest`: a reused Track with a second Album can recover only the exact creator birth pair when one successful original setter tuple matches; the pair reaches the same guarded renderer read; a duplicate exact setter epoch invalidates it.
- Existing NAV48 regression verifies that the classifier does not restore an evicted wrapper link as a side effect.
- Existing different-Album, wrong-Descriptor, duplicate-wrapper, wrong-source and stale-period cases remain fail-closed.

## CI status — completed (1 Dec 2026)

- Independent exact native renderer observer JVM workflow [#46509266545](https://github.com/manufact-test/nomusic/actions/runs/46509266545): **SUCCESS**, job `142167867036`, at implementation commit `e040c9a05a84067eaee003488bb624b56bf64ec5`; includes BETA71 regression and existing NAV48 tests.
- Full owner workflow [#46509404056](https://github.com/manufact-test/nomusic/actions/runs/46509404056): JVM issuer-proxy contract job `142168350390` **SUCCESS**; native Android13 ARM64/ARMv7 publisher-first job `142168528113` **SUCCESS** at source commit `89832e9551c103b223fc59a0b4d473b577fe6cc3`.
- The native private build/audit and 75-second publisher-first test passed. Owner-phone instruction packaging and unpublished owner APK draft-delivery steps were **SKIPPED**. No APK artifacts were returned.
- Therefore there is no verified BETA71 owner APK, owner signer/install-mode proof, APK SHA, or unpublished draft receipt. **BETA71 is not owner-installable based on this workflow. BETA70 remains the latest verified owner APK.**

## BETA71 Honor 50 diagnostic outcome (1 Dec 2026)

Private phone export `CELIKOM-A1-Diagnostics-1796073470357.txt` (188,573 bytes) was reviewed from the conversation upload and is not committed.

Two target sessions reuse the same Track Java reference but correspond to different successful setter Source and Album references. In both sessions S01/S03/S04/S05/S06/S07 are SAME_SELECTION; S02 and S08 are MISSING. Session 1 Source/Album weak refs are lost at export; session 2 refs are live. At selected-child capture, the exact Source join is ONE, another Source epoch for the same Track is present, and one setter Album reference is live.

The key scoped-child snapshot is:
- Constructor wrapper differs from the selected child wrapper.
- Constructor wrapper birth has NO_TRACK_SCOPE / NO_WRAPPER_SCOPE and OTHER_CREATOR_SCOPE.
- Selected child wrapper is EXACT_CREATOR_SCOPE and carries the SAME_SELECTED_REFERENCE Track.
- At selected child birth the Track is already in Flow but has no Track→Album association: FLOW_NO_ALBUM_13.
- No later Flow witness is recorded.
- Child Album is UNAVAILABLE / WRAPPER_TOKEN_ONLY; source-child Track+Album birth remains UNATTESTED.
- Descriptor is the same reference across Child, Factory Entry/Return and first successful original Open, but this structural continuity does not satisfy S02 by itself.

Captured audio counters show GRANT_ADMITTED=NONE, DECISION_ALTERNATE=NONE, DATASOURCE_ARMED=NONE, alternate AUDIO_OPEN/AUDIO_READ=NONE, CODEC_CONFIG_MPEG=NONE and CODEC_CONFIG_AAC=FEW. SOURCE_FIRST remains NOT_CONNECTED; SEEK remains NOT_VERIFIED. No alternate playback or acoustic success is claimed.

Full phone analysis and H140–H150 evidence matrix: [BETA71 Honor 50 result / BETA72 handoff](A1-BETA71-HONOR50-PHONE-RESULT-BETA72-HANDOFF-20261201.md).

## What remains unproven

- S02: selected Track+Album+Descriptor identity is still not established.
- S08: the full current guarded renderer chain is still missing.
- SOURCE_FIRST remains NOT_CONNECTED.
- Alternate seek remains NOT_VERIFIED.
- Stage A remains NO_GO.
- No BETA71 owner APK or phone package provenance/signature was verified by the owner export workflow.
- No alternate grant admission, alternate DataSource open/read or acoustic replacement is demonstrated.

BETA71 changes evidence only. Keep the original Yandex player and source chain untouched. No second player, PCM/AudioTrack playback, manual switching, source mutation, grant admission or mid-track replacement.

## Next action — BETA72 investigation

1. Start from the exact Android source commit `89832e9551c103b223fc59a0b4d473b577fe6cc3`; later documentation commits do not change Android code.
2. Audit whether the exact successful setter frame can safely supply the missing Album for its uniquely matching Track+original Player Source at the selected child callback. `pending(track, album, source)` already stores the exact tuple and `completed(true)` marks it successful. Current `sourceScopedChild` resolves a unique Source epoch when its child Album link is null, but still reports the child link as UNAVAILABLE rather than separately exposing the Album stored in that setter frame.
3. Treat this as a hypothesis, not a shortcut. Add a read-only exact-source-setter Album observation only if the audit supports it. Require exactly one successful non-invalid Track+Source match, a live Album ref, and exact child/MediaItem/source/wrapper/owner/configuration/Descriptor continuity. Duplicate live Track+Source epochs, weak-lost Album, wrong Track/Source, conflicting wrapper/anchor and Descriptor mismatch must fail closed. Never use latest/global Track→Album.
4. Add broad JVM regressions in one batch for exact unique tuple, different Source on reused Track, duplicate same-Source epochs, duplicate exact tuples, weak-lost Album, wrong Track/Source, and descriptor/child mismatch. Keep S02/S08 strict; do not promote a stage from aggregate counters.
5. If the read-only evidence and tests pass, run the full JVM + native ARM13 workflow. The previous owner workflow's APK packaging/draft steps were skipped, so explicitly use the authorized owner export path and verify persistent signer, UPDATE_EXISTING, APK SHA and unpublished draft receipt before giving an APK link.
6. Only after a verified owner package exists should the owner perform one controlled Honor 50 test and send one private TXT. Preserve BETA70 and all earlier owner drafts/releases. Raw phone TXT remains private.

Do not touch `main`, `stable`, Windows, OTA, backend, production or archives.
