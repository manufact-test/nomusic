# CELIKOM Android — A1-550 ID-B Track-bound FileInfo handoff

> **SUPERSEDED CURRENT STATUS (2026-12-25):** This document records the A1-550 signed-source investigation/design. Its exact Track-field approach was carried into A1-556 on `main` and is included in public CELIKOM **100.30 / 24025658**. The prior statement that no main integration or APK publication was authorized is historical and has been superseded by the owner's later explicit authorization and completed release. Do not resume work on the old feature branch. Current device test, release facts and boundaries are in [A1-556 handoff](CELIKOM-A1-556-10030-PUBLISHED-WAIT-HONOR50-IDB-DIAGNOSTIC-HANDOFF-20261225.md). Wait for the HONOR 50 TXT with `WINDOW_BUILD_VERSION=V24025658`; no code changes/build/release before a separate explicit authorization.

Date: 2026-12-25  
Branch: `feature/android-a1-550-idb-track-bound-fileinfo-20261225`  
Base: `main` (no merge, no release)

## Current boundary

- Keep the A1-549 Child-before-Flow fix. Do not rework it.
- Do not change audio routing, Stop/Start, ID-A, Windows, extension, admin or status contracts.
- Do not build or publish an APK until the exact issuer-to-selected-source relation is proven.

## Evidence from the 100.29 diagnostic

The selected source and its ID-B child/prepared-period references are observed. Child birth is stored with exact parent/derived MediaItem references, descriptor, factory, source, Track, wrapper, album token and setter epoch.

The unresolved part is the FileInfo issuer association:

- The FileInfo API argument can be observed and can be bound to a TCA creator Track reference.
- The current selected source may have a different Track reference / creator key.
- The current code scans all retained wrapper births for a matching string ID. That can record issuer evidence against a TCA Track object without proving that it is the Track object attached to the selected source.
- The selected renderer MediaItem is the Child-derived item. The source anchor separately retains the original parent item. These are allowed to be different objects and are already linked by the exact Child birth record.
- The MediaItemSession producer hook retained three producer items in the supplied run, but none was proven to be the selected derived item. The FileInfo request consequently reported `NO_EXACT_PRODUCER_WITNESS`.

The fail-closed join must remain fail-closed. Do not promote IDs by title/artist/album equality, adjacency, timing, a latest-object fallback, or a guessed parent/derived equivalence.

## A1-550 code changes

- Extracted the ID-B child-binding ledger from `NativeSourceBatchTrace` into `A1513IdBReadOnlyWitness`, keyed by exact frame identity.
- Added regression checks for stable duplicate bindings, conflicting bindings, and cross-frame isolation.
- Added signed-XAPK provenance checks for FileInfo/DownloadInfo `trackId` arguments.
- Added signed-source ancestry, FileInfo identity DTO, MediaSession producer, and narrow MediaItem handoff audits.
- All work remains on this feature branch. No APK is built by these diagnostics.

## A1-553/A1-554 results

- The signed-source producer audit found a MediaItem identity edge into the MediaItemSession producer path, but no Track identity edge and no MediaMetadata identity edge. Verdict: `PRODUCER_CANDIDATE_REQUIRES_SAME_OBJECT_RUNTIME_JOIN`.
- The narrow MediaItem handoff audit did not prove that the target method reads the expected first field from its exact MediaItem formal, nor that the nested object is the producer's shared metadata owner. The metadata-owner shortcut is therefore rejected.
- The existing producer frames remain diagnostic only. They are not promoted to current-source identity based on title, timing, or a guessed shared owner.

## A1-556 implementation

- The signed FileInfo provenance scan now selects a Track-owned String field only when exactly one candidate is traced through the signed source-creator path.
- CI generates a temporary `PrivateFileInfoTrackIdSourceTarget` accessor from the pinned publisher-signed XAPK. The private field name is never emitted into logs or retained as a repository source file.
- At runtime, the accessor reads that exact field from the exact selected source Track object. An unscoped FileInfo API ID is bound to that Track only when the values are identical.
- The FileInfo issuer ID is kept separate from the public Track ID. The public ID still has its own signed-original Track / creator-key checks.
- If the generated field target is unavailable, the value is non-numeric, the issuer differs, or the same issuer ID is already bound to another Track reference, ID-B remains fail-closed.
- The same exact Track-field check runs both when the FileInfo request arrives and when a later selected Period is observed, so a prefetch can be reconciled to its Track without a time-window or adjacent-song guess.

## Private owner candidate 100.30 / 24025658

- Public rollback baseline is CELIKOM 100.29 / versionCode 24025657. The next candidate is 100.30 / 24025658; 24025657 must never be reused because it is already public.
- The standard owner-signed build remains `UPDATE_EXISTING` only. It must not enable fresh install, touch ID-A/audio, or publish a customer update by itself.
- The owner build re-runs the signed-XAPK Track-field provenance generator before Gradle compilation, requires exactly one available field target, checks that `PrivateFileInfoTrackIdSourceTarget` is present in the compiled module DEX, then removes the generated source file.
- The 100.30 candidate must pass the full A1-497 protected-scope prebuild gate, independent APK signature/hash verification, and the isolated Floki owner stage. Stop at the `android-stable-production` GitHub approval gate; no approval or publication is performed by the build step.

## Next verification

1. Confirm the generated accessor is available and the field candidate count is exactly one.
2. Confirm Java compilation and the new binding / cross-Track / split-ID regression tests pass.
3. In the next device diagnostic, inspect `A1_556_IDB_FILEINFO_ISSUER_SOURCE_MATCH` and `fileinfo_issuer_id` on `A1_513_IDB_CURRENT_PERIOD_MEDIAITEM`.
4. A successful result must show an exact field/issuer match on the selected Track, exact Child birth, exact prepared Period/DataSource, and `idb_complete=YES`.


## Release gate

A release candidate is not ready until the same selected Period/Source/Track/wrapper/album/setter epoch has:
- one exact Child birth,
- one exact prepared Period/DataSource,
- one FileInfo issuer bound to the same source Track reference,
- an exact parent/derived MediaItem relation for the FileInfo request,
- and a passing full ID-B resolution.

No main merge or APK publication is authorized by this handoff.
