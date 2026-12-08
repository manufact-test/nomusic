# A1-306 — exact Period-bound Selected identity and latest signed Track-model closure

Date: 2026-12-08. Repository: `manufact-test/nomusic`.
Branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`.
Latest code/test checkpoint: `bfe2459c795e5aaa16a365516862a03ab4145a9b`.

This is a direct continuation of A1-302/A1-303/A1-304 and the A1-299/A1-204 workflow. No new player, source architecture, permission, authorization path, APK, or owner-device test was introduced.

## 1. Concrete gap found in the existing current-selection join

The existing `CertifiedCurrentOriginalQueue` already contains the exact original Period object, current SLOT_B holder, publisher receipt, original Track/Album/Source and setter generation. The selected provider checked that queue proof and the exact Child Of6 == current Timeline MediaItem == original Source MediaItem join.

However, `Native120SourceFirstAdapter.Selected` retained only the holder in `queueItem`; it discarded the exact `period` object. `DeferredResult.refresh(...)` reuses a cached Selected whenever `Selected.same(...)` returns true. Because that equality did not include Period identity, a same-holder/same-item repeat within the same source generation could reuse a Selected created for a different Period object. The owner worker also rechecked the current MediaItem but did not explicitly compare its Selected's retained period/holder/receipt against a fresh CertifiedCurrentOriginalQueue witness.

This was a real missing edge in the already-existing join, not a new identity source and not an issuer-receipt solution.

## 2. Narrow code correction

- `Native120SourceFirstAdapter.Selected` now requires and retains a non-null exact `period` object.
- `Selected.same(...)` now compares `period` by Java reference identity in addition to Track, Album, publisher receipt/edition object, queue holder, Child, Factory, generation and semantic IDs.
- `Native120LiveChildFactory120.prepare(...)` passes `q.period` into the Selected constructor.
- The owner-file network worker now obtains a fresh `CertifiedCurrentOriginalQueue` witness for the candidate current Period, checks exact Track/Album/Source/generation, and compares Selected.period, Selected.queueItem and Selected.editionObject with the witnessed Period, SLOT_B holder and publisher receipt.
- After the exact MediaItem join it obtains a second queue witness and requires the same Period, holder and publisher receipt before accepting the worker candidate.
- The existing first-open provider still recomputes its proof on every current() call. No stale Period or holder is allowed to inherit a prior Selected.

Files changed:
- `android/native-yandex-hooklab/app/src/main/java/pro/celikom/yandex/nativehooklab/Native120SourceFirstAdapter.java`
- `android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/Native120LiveChildFactory120.java`
- Exact #120 adapter, class-backed Factory, range-map, owner-file-store and integration JVM fixtures/tests.

Regression:
- `Native120SourceFirstAdapterTest` now includes the explicit negative case: same Track, Album, holder, Child, Factory, generation and semantic IDs but a different Period object must keep the entire publisher ORIGINAL.
- All existing fixtures now pass an explicit Period object.

Relevant code/test commits:
- `66240bda0f098dc3e5ac774b134eff24fd53f0e9` — Selected retains Period and includes it in equality.
- `53ef84ce7ab1daff0ad9725d8de3f7ce130cc252` — owner worker revalidates exact Period/SLOT_B/receipt around the MediaItem join.
- `41ec40bf72b7dbe4336f67aaa7afb7cffc285081` — exact adapter Period regression.
- `84fa113e9cc5f20de8463c4bbad9c7852586d75b`, `1aae3f1b95d8d085df4f225e80ae9c3695358dec`, `3ddf5a24eb4f83ef20ad1ceb2d87fcfacc7a70be`, `bfe2459c795e5aaa16a365516862a03ab4145a9b` — integration/range-map/owner-store fixtures updated to explicit Period identity.

## 3. Verification

- Exact Yandex #120 source-first ABI JVM [#48067098834](https://github.com/manufact-test/nomusic/actions/runs/48067098834) — **SUCCESS**, `NATIVE120_EXACT_ABI_SOURCE_FIRST_PASS checks=47`. This includes the different-Period negative regression.
- Signed-shape class-backed #120 JVM and owned module compile [#48067451670](https://github.com/manufact-test/nomusic/actions/runs/48067451670) — **SUCCESS** on latest code/test checkpoint `bfe2459c`:
  - class-backed fB0 JVM: 31 checks;
  - staged class Factory JVM: 37 checks;
  - whole-file UC2 range map JVM: 16 checks;
  - owner-signed local asset store JVM: 47 checks;
  - actual CELIKOM diagnostic module compile: SUCCESS.
- The source/adapter checks are JVM/static and module-compile evidence only. They are not a publisher-host playback test, a real owner-file materialization, a selected Renderer read or audible replacement.

## 4. Latest bounded signed Track/Album model result

Signed issuer CI [#48064001277](https://github.com/manufact-test/nomusic/actions/runs/48064001277) and companion [#48063955397](https://github.com/manufact-test/nomusic/actions/runs/48063955397) — **SUCCESS**.

Sanitized findings from the exact pinned signed #120:
- Track and Album model definitions were each resolved once.
- Candidate numeric fields and zero-argument numeric methods exist, but there are no whitelisted semantic field annotations or getter shapes establishing TrackId, AlbumId, editionId or original duration.
- The signed API contains AlbumId-annotated parameter methods, but the upstream must-origin paths remain unresolved: 9 `CFG_ORIGINAL_ALBUM_ID_PROVENANCE_NOT_ESTABLISHED`, 1 `CFG_UNSUPPORTED_BOUNDARY`.
- No independent edition annotation/candidate or same-original-selected Track/Album/edition proof was established.
- The exact FileInfo/DownloadInfo DTO audit found no identity annotation candidate beyond the already-known TrackId route.
- Verdicts remain `WHITELISTED_SIGNED_ACCESSOR_CANDIDATES_ONLY` and `NO_FILEINFO_IDENTITY_ANNOTATION_CANDIDATE`, not a production receipt.

Do not infer semantics from arbitrary numeric fields/getters or continue adjacent scans. This closes the named candidate pass only.

## 5. Product state and next boundary

The exact Period/SLOT_B/MediaItem/Track/Album/Source/Child/Factory join is now explicitly retained and revalidated in the existing source-first path. The separate production issuer producer is still missing: no proven original publisher callsite supplies publisher TrackId + semantic AlbumId + editionId + original duration on that same original Track/Album/Source/setter generation.

Therefore:
- `SOURCE_FIRST_BATCH_READ_ONLY=true`;
- ORIGINAL fallback remains mandatory;
- no real SEALED_MP3_READY worker result is claimed;
- no selected original DataSource bytes or Renderer/decoder consumption is proven;
- BETA108 / HONOR 50 audible FAIL remains the last owner-device fact;
- no BETA109, owner APK, listening request or public release.

**Next work must not repeat the closed queue, Window, Of6, FileInfo/DownloadInfo, Track/Album model or AlbumId CFG scans.** Continue only from genuinely new exact original publisher API/callsite evidence for the missing semantic receipt. If no such evidence exists, keep the product NO-GO rather than inventing a producer or loosening the identity gates.

## 6. Hard invariants

- One original Yandex #120/HOST0 player and the existing class-backed Child → Factory → DataSource path.
- Keep `SOURCE_FIRST_BATCH_READ_ONLY=true` until the real issuer receipt, sealed current-selection file and selected original Renderer chain are proven.
- Preserve owner signer and `UPDATE_EXISTING`.
- No second player/decoder, PCM/AudioTrack, auth/DRM/signature/Play Protect bypass, permission expansion or new token export.
- No BETA109, owner APK, owner listening request or public release from these static/JVM results.
- Do not touch Windows, `main`, backend, payment or Chrome Store.

**Final verdict:** `EXACT_PERIOD_AND_SLOT_SELECTION_BOUND`; JVM and owned-module compile gates pass; `PUBLISHER_SEMANTIC_RECEIPT_PRODUCER_MISSING`; product remains ORIGINAL fallback / NO-GO.
