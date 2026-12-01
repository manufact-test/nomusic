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

## Confirmed cause of SETTER_ALBUM_WRAPPER_TOKEN_ONLY (01.12.2026)

The current source audit resolves the earlier argument-mapping question:

- `ExitCallsiteWitness.java` hooks the signed original Media3 setter `androidx.media3.exoplayer.d.e(Sl6,long)`. Its actual arguments are the original source and start position; it has no Album argument.
- The wrapper is retained from the exact `cA9.extends(...)` selection scope. `beginEarlyOriginalSourceSet(originalSource)` asks `earlyOriginalSourceEvidence.exact(scope.wrapper)` for a separate Track/Album evidence pair.
- The registered resolver is `STAGE_B_AUDIO::exactCreatorTrackAlbumOrBetaBeforeSourceSet`.
- That resolver first tries `exactCreatorTrackAlbumBeforeSourceSet(wrapper)`. If it fails, it tries `exactBetaCreatorWithoutAlbum(wrapper)`.
- The Beta-only method explicitly returns `{track, wrapper}` as a scope token and says not to treat the Wrapper as the original Album. `NativeRendererStreamEvidence` stores that second value in `frame.album`, then forwards it through `NativeEarlySourceLifecycleBridge.pending(...)` into `NativeSourceBatchTrace.pending(...)`.

Therefore `SETTER_ALBUM_WRAPPER_TOKEN_ONLY` is **not** a mis-mapped argument from the original Player setter and is not evidence that Yandex passed a Wrapper as Album. It is the intentional CELIKOM track-only Beta fallback being stored in a field named `album`.

The private BETA74 diagnostic supplies the exact reason the strict creator path falls back in both target sessions:

- `scopeAtBirth=13` / `FLOW_NO_ALBUM_13`: the exact selected Track was already in Flow when its Wrapper was created, but `findTrackAlbum(track)` had no Album link.
- The exact creator Track reference matches the selected Track; no later Flow witness supplies a real Album.
- `onNativeTrackWrapperCreated(...)` assigns `albumAtBirth` only for birth scopes 12 or 14. Scope 13 therefore has no `albumAtBirth`.
- `exactCreatorTrackAlbumBeforeSourceSet(...)` accepts only scopes 12/14 and requires a live, unchanged Album; it correctly rejects scope 13.
- `exactFlowCreatorBirthForLiveSource(...)` also requires non-null `albumAtBirth`, so it cannot upgrade this birth.
- `NativeTrackSourceLink.albumInstance` is initially populated from `findTrackAlbum(track)` and is therefore null at this birth. The current diagnostic has no later Flow witness that could populate it.

The runtime `TrackAlbumLink` registry is populated by the existing hooks for the signed Track constructors that accept an Album and the exact Track copy method that accepts an Album. The next question is whether the signed Track model has any other Album-field writer that runs after this scope-13 birth.

### New bounded signed-DEX check

Added [the read-only Track/Album identity audit workflow](https://github.com/manufact-test/nomusic/actions/workflows/a1-track-album-identity-static-audit.yml). It now runs two bounded signed-DEX checks: (1) every write to a Track-owned Album-typed field, separating constructor writers, the exact Track copy shape, and other writers; (2) the exact signed `lLb.if(dA9,QAa,Of6,gA9)` Child method and `exo.c.for(dA9,QAa,mu3,gA9)` Factory callsites, including whether the Child method directly invokes the Factory. The second census is specifically to determine whether `CHILD_ENTRY_RETURN` is the natural nested-call order or a genuine chronology mismatch. It emits counts/booleans only: no private field/method names or descriptors, media, URLs, account data, or audio. It verifies the pinned publisher-signed XAPK in ephemeral CI and exports no APK.

Workflow commits: `e1449ae3c49a7b93647901fa9c85f6fb2a59c10d`, `94270f240e0c389ee90d9efc2d20da7403d499a5`, `0b24378cc3ca58c82fca5654bb22b5a64380a327`, `d41bea1cddb1e904585248c8ae816ce2d224a917`, `903048483d2ed2a78967db1806ae755225170eac`. The workflow file and trigger are present on the A1 branch; its run result has not yet been confirmed here.

## Next engineering task — resolve the post-Flow Album writer question

1. Read both signed-DEX census results. If a non-constructor/non-copy Album writer exists, inspect its exact signed method and argument flow; determine whether it can attach the real Album to this exact Track before the original Player setter. Do not hook or trust it until the exact reference path is established.
2. Read the Child-to-Factory callsite result. The runtime Child hook is at entry to `lLb.if(...)`, before its unchanged `chain.proceed()`. The Factory hook records Entry before its own `chain.proceed()` and Return after it. If the signed Child method directly invokes the Factory, the actual nested order is Child Entry → Factory Entry → Factory Return → Child Return, which naturally classifies as `CHILD_ENTRY_RETURN`; then audit whether the S08 predicate is incorrectly requiring the reverse order. If there is no direct call edge, trace the exact intervening signed caller instead. Do not change the chronology predicate until this is proven.
3. If no other Album writer exists, treat the scope-13 Track as genuinely Album-less on this path. Stop trying to recover Album from that Track. Continue by tracing whether the exact selected Descriptor/MediaItem/source chain carries a separate real Album reference, with strict same-object joins and no title/latest/global lookup.
4. Add one consolidated bounded JVM regression batch for the proven argument provenance and negative cases (scope 13 token is never Album, real Album path remains distinct, wrong Track/Source/Wrapper, duplicate source epoch, weak-reference loss, conflicting Album and derived Child item). Keep this diagnostic-only unless exact Album and source lineage are proven.
5. Only after the complete identity chain is established, make one consolidated runtime change and run all required JVM + native Android 13 ARM13 CI gates. No one-hypothesis APK cycle.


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
