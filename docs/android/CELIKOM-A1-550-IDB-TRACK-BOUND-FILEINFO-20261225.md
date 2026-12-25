# CELIKOM Android — A1-550 ID-B Track-bound FileInfo handoff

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

## Next investigation

1. Read the A1-553/A1-554 signed-source audit results.
2. Trace the FileInfo argument to the exact TCA creator wrapper and compare that wrapper/Track reference to the wrapper/Track/source tuple used by the selected Period.
3. Trace the MediaItemSession producer object through the exact parent-to-derived Child relation; determine why the retained producer items do not match the selected source item.
4. Add bounded diagnostics that report object-reference relations and finite failure reasons, not raw private member names or IDs.
5. Only change the runtime join after the signed source and runtime object evidence agree. Preserve the existing strict session, revision, owner-epoch, Period and DataSource checks.

## Release gate

A release candidate is not ready until the same selected Period/Source/Track/wrapper/album/setter epoch has:
- one exact Child birth,
- one exact prepared Period/DataSource,
- one FileInfo issuer bound to the same source Track reference,
- an exact parent/derived MediaItem relation for the FileInfo request,
- and a passing full ID-B resolution.

No main merge or APK publication is authorized by this handoff.
