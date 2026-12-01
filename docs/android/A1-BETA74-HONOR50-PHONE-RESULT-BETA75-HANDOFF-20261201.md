# CELIKOM Android A1 — BETA74 NAV94 Honor 50 result / BETA75 handoff

Date: 01.12.2026

## Baseline and input

- Repository: `manufact-test/nomusic`.
- Working branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`.
- Source baseline: `1fab69ed64c83f393879b4d0fb94bf1b0eb79604` (BETA74 source/export checkpoint).
- Branch HEAD before this documentation-only handoff: `1b7263ecb166b65fc15e02c172152b0624824162`; that commit only updated documentation and has the source baseline above as its parent.
- Owner phone: Honor 50, Android 13. The diagnostic was produced after the BETA74 NAV94 update over BETA73.
- Private owner diagnostic: `CELIKOM-A1-Diagnostics-1796119480164.txt`. It was reviewed from the conversation upload and MUST remain private; do not add the raw TXT to Git.
- Target selection: “Как в 2010” (Татем / Ямыч Восточный округ), two target sessions.

## Phone result

Both target sessions report the same strict stage pattern:

| Stage | Session 1 | Session 2 |
|---|---|---|
| S01 FILEINFO | SAME_SELECTION | SAME_SELECTION |
| S02 DESCRIPTOR | MISSING | MISSING |
| S03 FACTORY | SAME_SELECTION | SAME_SELECTION |
| S04 CHILD SOURCE | SAME_SELECTION | SAME_SELECTION |
| S05 PLAYER SETTER | SAME_SELECTION | SAME_SELECTION |
| S06 PERIOD/PREPARE | SAME_SELECTION | SAME_SELECTION |
| S07 DATASOURCE OPEN | SAME_SELECTION | SAME_SELECTION |
| S08 RENDERER | MISSING | MISSING |

Further exact observations:

- Source-qualified Child callbacks: ONE in each session.
- Source-qualified Exo open and positive-read callbacks: MANY in each session.
- Child input Album remains `WRAPPER_TOKEN_ONLY`; `SOURCE_CHILD_LINK_ALBUM=UNAVAILABLE`.
- `SOURCE_CHILD_TRACK_ALBUM_BIRTH=UNATTESTED` in both sessions.
- `SOURCE_CHILD_SETTER_ALBUM_BRIDGE=SETTER_ALBUM_WRAPPER_TOKEN_ONLY` in both sessions.
- `S02_CONSTRUCTOR_TRACK_ALBUM_LINEAGE=CONSTRUCTOR_TRACK_ALBUM_UNAVAILABLE` in both sessions.
- Child → Factory Descriptor identity and Factory → first Open Descriptor identity are SAME_REF. First Open outer Factory relation and Open DataSource instance relation are also SAME_REF. However the first-open Album is UNAVAILABLE.
- Factory callback chronology is `CHILD_ENTRY_RETURN` in both sessions: the Child callback was observed before Factory Entry, then Factory Return. This is not the `ENTRY_CHILD_RETURN` order required by the current S08 chain.
- `CURRENT_CREATOR_EXACT_TUPLE=MISSING`; current creator Source/Album evidence is missing and current creator callbacks are NONE.
- `S08_CURRENT_TRACK_ALBUM_SOURCE_CHAIN=MISSING`.
- Global verdict remains `SOURCE_FIRST=NOT_CONNECTED`. No source-first audio substitution or seek success was demonstrated.

The diagnostic contains an early `AUDIO_ORIGINAL_CHILD_SETTER_ALBUM_BRIDGE=SETTER_NOT_TARGET_TRACK` event from a non-target invocation. Do not treat it as the target-session result. The two target session records both give `SETTER_ALBUM_WRAPPER_TOKEN_ONLY`.

## What BETA74 did establish

BETA73 had compared the Source anchor's parent MediaItem with the distinct derived MediaItem delivered to the original Child callback. BETA74 removed that incorrect parent/child reference-equality assumption by pinning the exact Child MediaItem, Wrapper and Descriptor inside the active original Child coroutine capture.

The new phone result shows that this earlier identity mismatch is no longer the current reported bridge failure: the bridge now reaches the successful-setter Album comparison and reports the more specific `SETTER_ALBUM_WRAPPER_TOKEN_ONLY` reason.

This is still read-only diagnostic evidence. It does not prove that the correct Album is known, does not promote S02/S08 and does not connect SOURCE_FIRST.

## Code audit performed

Inspected on the current branch:

- `StageBAudioEvidence.java`
  - `onOriginalChildSetterAlbumBridge(...)` validates the active Child coroutine, exact creator tuple, Source anchor, owner/configuration, Child identity and Track/Source/Descriptor link.
  - It then passes `exactAlbumForLink(link)`, the Child Album/token, and the captured successful setter Wrapper/Album into `NativeSourceBatchTrace.sourceSetterAlbumBridge(...)`.
  - `exactAlbumForLink(link)` returns only a consistent exact reference from `link.albumInstance`, `exactCreatorTrackAlbumBeforeSourceSet(wrapper)`, or `exactOriginalTrackAlbumForWrapper(wrapper)`; conflicting references return null.
  - `exactFlowCreatorBirthForLiveSource(wrapper)` is deliberately strict and requires a unique, live, source-linked creator birth plus a unique successful Track+Album+Source tuple.
- `NativeSourceBatchTrace.java`
  - `sourceSetterAlbumBridge(...)` first requires one exact successful target Track+Source setter epoch and matching setter/Child Wrapper. It then rejects `setterAlbum == setterWrapper` as `SETTER_ALBUM_WRAPPER_TOKEN_ONLY`.
  - The current result therefore means the captured successful setter Album reference itself is the Wrapper token. It is not safe to relabel that token as a real Album.
  - `constructorLineageStatus(...)` requires either exact Track+Album references from the Descriptor constructor or an independently attested exact Child Track/Album birth. Current phone evidence satisfies neither, hence `CONSTRUCTOR_TRACK_ALBUM_UNAVAILABLE`.
  - `sourceS08ChainStatus(...)` remains fail-closed and requires the complete S02 chain, exact creator Track+Album+Source tuple, Period epoch, first Open/positive Read, nested factory birth/open and `ENTRY_CHILD_RETURN` chronology.
- BETA74's direct/fallback derived-Child identity tests and static guard remain part of the existing CI baseline. Do not remove them.

## Next engineering task — one consolidated read-only investigation

1. Trace the exact original Player setter hook and the caller that supplies the arguments to `NativeSourceBatchTrace.pending(epoch, wrapper, track, album, source)`. Establish where the captured `album` argument comes from and why it is reference-identical to the Wrapper on both target sessions. Verify argument mapping against the signed/original method signature and runtime callback; do not assume the hook argument is a real Album just because it is named Album.
2. Trace the creation and assignment of `NativeTrackSourceLink.albumInstance`, `exactCreatorTrackAlbumBeforeSourceSet`, and `exactOriginalTrackAlbumForWrapper`. Determine whether a genuine Album reference exists at the exact selected Track+Source+Wrapper epoch. Keep all joins reference-based and fail-closed.
3. Separately determine why `exactFlowCreatorBirthForLiveSource(wrapper)` cannot attest the Child Track+Album birth in these sessions. Do not promote later creator observations into birth-time evidence.
4. Audit the signed Factory Entry hook placement and the Child callback placement. Explain the observed `CHILD_ENTRY_RETURN` chronology before considering any code change. Do not loosen the S08 `ENTRY_CHILD_RETURN` requirement to make the test pass.
5. Add/adjust bounded JVM tests for the proven argument/identity cases and negative cases (wrong Track/Source/Wrapper, duplicate source epoch, weak-reference loss, conflicting Album, and derived Child item). Keep this diagnostic-only unless the exact real Album and constructor/birth lineage are proven.
6. Only after the full hypothesis is established, make one consolidated source change and run all required JVM + native Android 13 ARM13 CI gates. Do not request another owner APK for each small hypothesis. Issue one new owner APK only after the complete gate passes.

## Hard constraints

- No separate player, PCM/AudioTrack output, equalizer path, audio routing mutation, grant, prepare/decode workaround, or mid-track replacement.
- Do not infer identity by title, latest playing item, publisher ID alone, or “last seen” Track/Album.
- Do not promote S02/S08 from read-only observations without their complete exact-reference chain.
- Keep `SOURCE_FIRST=NOT_CONNECTED` until genuinely proven.
- Do not upload the private phone TXT to Git.
- Preserve BETA72 draft `464042823`, BETA73 draft `464465520`, and BETA74 draft `464547390`; none may be published.
- No source merge to `main`; do not touch Windows, stable, OTA, backend, production, or the BETA48 archive.
- Do not uninstall or clear app data on the Honor 50. Current owner install is BETA74 NAV94 over BETA73.

## BETA74 delivery reference

- Export workflow [#46616813744](https://github.com/manufact-test/nomusic/actions/runs/46616813744): SUCCESS, JVM + native Android 13 ARM13.
- Private owner-only draft release [464547390](https://github.com/manufact-test/nomusic/releases/tag/untagged-f2992942a72da569422b): keep draft; do not publish.
- APK [CELIKOM-A1-2010-BETA74-NAV94-HONOR50-20261201.apk](https://github.com/manufact-test/nomusic/releases/download/untagged-f2992942a72da569422b/CELIKOM-A1-2010-BETA74-NAV94-HONOR50-20261201.apk).
- APK SHA256: `e4ba176e4aa5efcfd28a8d24be7a918b816beb273a1e749448fac5238caefa7f`.
- Persistent owner signer SHA256: `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`; UPDATE_EXISTING only.
