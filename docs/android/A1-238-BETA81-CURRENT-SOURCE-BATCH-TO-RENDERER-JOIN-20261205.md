# A1-238 — BETA80 diagnosis and BETA81 exact current source-batch → renderer join

## Контрольная точка

- Repository: `manufact-test/nomusic`
- Branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`
- Parent HEAD before this change: `7c553bb2b04993da99b80888b62aef83087dc3e3`
- Base remains #120 / HOST0 / one APK / persistent owner signer.
- `SOURCE_FIRST_BATCH_READ_ONLY=true` remains mandatory.
- No changes to `main`, Windows, backend, OTA or stable.

## BETA80 diagnosis: what is proven

Owner diagnostic: `CELIKOM-A1-Diagnostics-1796469697324.txt`.

For the one target source-batch selection (`TARGET_PUBLISHER_TRACK_ID=132465315`):

- S01–S07 are correlated to one selection.
- Track→Album→Child is proven by `EXACT_CHILD_FLOW_BIRTH`.
- Descriptor, Child, Factory, first DataSource open, opened instance and nested Factory birth/open are exact reference matches.
- `S02_CONSTRUCTOR_TRACK_ALBUM_LINEAGE=PASS`.
- `PERIOD_EXPLICIT_EPOCH_SOURCE_MATCH=ONE`.
- First positive read occurred within 250 ms, before later reopens.
- `ORIGINAL_OPEN_COUNT=REPEATED`, but `ORIGINAL_REOPEN_INSTANCE=SAME_INSTANCE`, `ORIGINAL_LENGTH_RELATION=SAME`, request/open lengths are positive, and positions are reported as `MIXED`.

Not proven:

- `CURRENT_CREATOR_EXACT_TUPLE=MISSING`
- `CURRENT_CREATOR_SOURCE_CALLBACKS=NONE`
- `S08_CURRENT_TRACK_ALBUM_SOURCE_CHAIN=MISSING`
- No alternate grant/decision/armed DataSource/audio open/read or accepted PCM.
- `PERIOD_ADAPTER_RENDERER_STREAM_UNAVAILABLE=MANY`; no exact selected renderer SampleStream/decoder proof yet.
- `BUFFER_EOS_ACCESS=NO_HOOK`; a non-EOS renderer buffer is not yet proven.

The global BETA80 `MODE0_CHILD_FACTORY_DIFFERS_FROM_ACTIVE_EXO_NESTED_FACTORY` event is not assigned to the target selection: the target source-batch's own first-open factory relation and nested Factory birth/open are exact. The global event can belong to a different Child/track; the separate `SETTER_NOT_TARGET_TRACK` observation is not target evidence.

## Exact remaining BETA80 break

The current Creator/S08 observer was called only when the same guarded renderer read also supplied a late Flow-derived Track+Album pair. BETA80 had current-period/source observations, but the same read cohort included `PLAYER_PERIOD_EOS_UNKNOWN_LATE_FLOW_NO_LINK`; the target source batch already retained the exact Track+Album+Source tuple, but the observer did not reuse that exact current-generation source tuple.

The previous S08 check also rejected every repeated `open()` even when the first positive read had already happened and every reopen used the same DataSource object with the same positive request/open lengths. BETA80's `MIXED` reopen positions are consistent with movement/seek and do not by themselves imply a new DataSource.

## BETA81 changes

Added a read-only `NativeSourceBatchTrace.exactCurrentTargetTrackAlbumForSource(generation, source)` resolver. It returns Track+Album only when all of the following hold:

- The source is the exact source reference of the latest successful setter generation.
- The selection is identified as the target publisher Track ID.
- There is exactly one successful live source epoch for that source.
- S02 constructor/Child lineage passed.
- Child, Factory and first-open Album references match.
- Factory and opened DataSource references match.
- The first open is uniquely observed and a positive read happened before any reopen.
- If reopens occur, every reopen is on the same DataSource instance with stable positive request/open lengths; capped, different-instance, mixed-length or unknown-range reopens fail closed.
- The exact Period epoch is present.
- Nested Factory birth/open are exact.
- Child→Factory invocation chronology is the required `CHILD_ENTRY_RETURN`.

The existing guarded renderer callback still requires current PeriodID, current SLOT_B, exact active original source, source-to-wrapper link and the existing post-read rechecks. If late Flow provides no Album in that same read, the two existing read-only observers may resolve the target tuple from the exact current source batch. A conflicting Flow tuple, old generation, repeated source, weakly lost identity or incomplete lineage is rejected.

No new hook, no additional renderer read, no latest-setter fallback, no source mutation, no alternate audio route and no guard relaxation. The new status is `CURRENT_CREATOR_SOURCE_JOIN`; `FIRST_OPEN_REOPEN_CONTRACT` reports the explicit safe-reopen decision.

## BETA81 owner test

Install BETA81 over BETA80 without uninstalling or clearing data. Play the target track **«Как в 2010-м»**, Track ID `132465315`, for 20–30 seconds and export the complete diagnostic while it is playing.

Expected evidence if the source join is reached:

- `CURRENT_CREATOR_SOURCE_JOIN=EXACT_CURRENT_TARGET_SOURCE_GENERATION`
- `CURRENT_CREATOR_EXACT_TUPLE=SAME_TRACK_ALBUM_SOURCE`
- `FIRST_OPEN_REOPEN_CONTRACT=PASS`
- `S08_CURRENT_TRACK_ALBUM_SOURCE_CHAIN=PASS`
- `S08_RENDERER=SAME_SELECTION`

S08 is only current Track/Album/Source correlation. It is not proof of selected SampleStream, alternate DataSource, decoder delivery or audible replacement. The next blocker remains exact active renderer/SampleStream and the original decoder path.

## CI / delivery

The BETA81 workflow retains the existing JVM, Android 13 ARM64/ARMv7, 75-second publisher-first and persistent signer gates. Owner APK export is still opt-in through the existing `[export-beta-audio]` commit convention and is delivered only as a private draft after all gates pass. Do not treat CI startup as audio acceptance.


## Confirmed BETA81 build and owner handoff — 05.12.2026

**Final verified source commit / HEAD before documentation-only checkpoint:** `e2535119d6136d9058e1ea0b354ecc2d3eec6306`.

- Workflow [#47519294247](https://github.com/manufact-test/nomusic/actions/runs/47519294247), attempt 1: **SUCCESS**, including JVM and Android 13 native ARM64/ARMv7 with the 75-second side-by-side publisher-first gate.
- Owner-only draft release: https://github.com/manufact-test/nomusic/releases/tag/untagged-6ac050290de5558621aa
- Exact BETA81 APK: https://github.com/manufact-test/nomusic/releases/download/untagged-6ac050290de5558621aa/CELIKOM-A1-BETA81-HOST0-Y2025-HONOR50-20261205.apk
- Asset size: `71,774,188` bytes. Checksums and provenance are packaged as release assets `SHA256SUMS.txt` and `BUILD-PROVENANCE.json`.
- Packaging, private draft delivery, 75-second test and cleanup completed **SUCCESS**. This is native startup/coexistence acceptance, **not** replacement proof.
- Audio confirmation on HONOR 50: **PENDING OWNER BETA81 TXT**. No BETA81 owner diagnostic had arrived at this checkpoint.
- All source, test, workflow and README changes are committed. The **next action is documentation reading only** until owner diagnostic arrives.
- Control song established in earlier handoff: Рамиль — «Ау», album `38902809`, track `144530503`. Separate `132465315` is the candidate ID used for the “Как в 2010” target diagnostic path; do not infer confirmed publisher metadata from a synthetic/diagnostic ID.

**New authoritative handoff:** [№239 — BETA81, wait for owner diagnostics](A1-239-NEXT-CHAT-BETA81-HONOR50-WAIT-OWNER-DIAGNOSTICS-20261205.md). Follow #239 over the old BETA80 wait instructions in #237. Do not start implementation or CI before fresh BETA81 TXT.
