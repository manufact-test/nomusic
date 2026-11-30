# CELIKOM Android A1 — BETA71 NAV91 exact Track/Album birth bridge (30 Nov 2026)

## Current repository checkpoint

- Repository: `manufact-test/nomusic`.
- Branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`.
- Current branch head (documentation-only): `e0d14f64a9b5af09d31e9b2167428637c5e1f20f`.
- Exact Android code build source: `89832e9551c103b223fc59a0b4d473b577fe6cc3`.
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

## CI status at this checkpoint

- Independent exact native renderer observer JVM workflow [#46509266545](https://github.com/manufact-test/nomusic/actions/runs/46509266545): **SUCCESS** at implementation commit `e040c9a...`; includes `BETA71_TRACK_REUSE_ALBUM_BIRTH_BRIDGE_PASS` and the full `NativeRendererStreamEvidenceTest`.
- Full owner workflow [#46509404056](https://github.com/manufact-test/nomusic/actions/runs/46509404056): JVM issuer-proxy contract job **SUCCESS** (all Stage B, owner artifact, PCM boundary, NAV61 and codec gates passed). Native ARM13 job `142168528113` is **IN_PROGRESS** at current source head `89832e9...`.
- The earlier intermediate runs on `8b03bbc`, `e684933` and `7cfc6b7` failed due to subsequently corrected test-marker, local-variable, artifact-name and classifier-side-effect issues. They are not the current checkpoint.
- No BETA71 owner APK has been exported or phone-tested yet. Do not call BETA71 owner-ready until the full owner workflow passes and the owner APK/draft assets are verified.

## What remains unproven

- `SOURCE_FIRST=NOT_CONNECTED`.
- Alternate seek = `NOT_VERIFIED`.
- Stage A = `NO_GO`.
- Current live Track/Album edition is not proven by a successful CI build.
- No acoustic replacement or real-phone playback result is claimed.

BETA71 changes evidence only. Keep the original Yandex player and source chain untouched. No second player, PCM/AudioTrack playback, manual switching, source mutation, grant admission or mid-track replacement.

## Next action

1. Wait for the native ARM13 job in [owner workflow #46509404056](https://github.com/manufact-test/nomusic/actions/runs/46509404056).
2. If the full owner workflow passes, run the existing owner export path with `export_diagnostic_apk=true` (or the workflow's explicit `[export-beta-audio]` push condition) and verify signer, UPDATE_EXISTING, artifact SHA and unpublished draft receipt.
3. Only then install BETA71 over the previous verified BETA70 without clearing data and collect one private Honor 50 diagnostics TXT. Keep the raw TXT private; do not upload it to GitHub.

Preserve BETA69/BETA70 owner drafts and all prior releases. Do not touch `main`, `stable`, Windows, OTA, backend, production or archives.
