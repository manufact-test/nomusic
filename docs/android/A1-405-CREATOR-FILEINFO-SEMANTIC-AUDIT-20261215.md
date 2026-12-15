# CELIKOM A1-405 — creator / FileInfo semantic proof audit

Date: 2026-12-15

Status: **SOURCE-LEVEL RUNTIME GATE IMPLEMENTED; OWNER DEVICE PROOF PENDING.**
A1-405 remains **NOT ACCEPTED**. No APK was built, signed, exported, installed or uploaded.

## 1. Scope and immutable original

The targeted audit used only the pre-existing owner-authorized publisher-signed original XAPK:

- Asset: `yandex-music-2025-10-4-120-1gpr.xapk`
- Size: `45,961,661` bytes
- SHA-256: `8e43be8900d28ee92c8e315ed07069568858bfd4a593757fba9d276bd0c54053`

The archive was verified in Actions and erased from the runner after the audit. No vendor binary or raw owner diagnostic was committed.

## 2. Bounded signed-original FileInfo audit

Read-only workflow: [Actions #49515758750](https://github.com/manufact-test/nomusic/actions/runs/49515758750) — **SUCCESS**.

The audit confirms that the original signed API exposes a FileInfo method annotated with `@Query(trackId)`. It does **not** prove the semantic source of that query value:

- FileInfo annotated entrypoint is declared on an interface; its declaring owner has no concrete body.
- One original caller is found, but same-method Track proximity is zero.
- Direct original API method interception is not proven.
- The exact intermediate field writer receives a formal String; no directly typed Track caller is found at that writer.
- The bounded upstream search finds 21 inbound paths and one Track-typed parameter on a source-creator path, but no same-formal Track-to-query path.
- The branch-aware receiver check returns `CFG_ORIGINAL_TRACK_ALIAS_NOT_PROVEN`.
- No direct proof of the same original live source or active generation is produced by this static audit.

Safe verdict:

`PUBLISHER_TRACKID_API_ANNOTATIONS_PRESENT_NOT_SOURCE_PROOF`

This is a genuine negative result. Do not reinterpret the presence of the annotation, a String field, a Track-typed parameter, or matching numeric text as static semantic proof.

## 3. Runtime semantic join added

The source now has a stricter, positive-only runtime semantic gate. It does not rely on callback timing, title/artist, queue position, ID shape, or proximity.

A candidate can set `creatorFileInfoSemanticProven=true` only when all of the following hold together:

1. The exact original FileInfo proxy invocation supplies the annotated `trackId` value to the same `Request` object that continues through the proxy/Call/Response path.
2. That Request carries the exact MediaItem weak reference, ownerEpoch and monotonic callSequence captured from the signed-original MediaItem-session producer call frame. Missing, collected, mismatched, conflicting or wrong-epoch witnesses fail closed.
3. The exact MediaItem is the same object independently linked to the creator wrapper, original Track, Album and original source.
4. The creator birth is exact and non-conflicted, and the FileInfo query value equals that creator's original `tCa(String)` constructor key.
5. The same current source capture proves exact Track/wrapper/Album/source/MediaItem identity, source generation and live PeriodID.
6. Owner epoch, metadata sequence, song revision, callback sequence and metadata callback sequence all match the same selected MediaSession revision.

Implementation points:

- `PublisherFileInfoRevisionJoin.hasExactMediaItemWitness()` validates the request's exact MediaItem reference, conflict flag, owner epoch and positive producer callSequence.
- `StageBAudioEvidence.publisherFileInfoCandidates()` computes the semantic flag from the complete same-object/current-revision chain; it no longer passes a hardcoded false or grants proof from the creator string alone.
- `PublisherFileInfoRevisionJoin.evaluate()` independently requires both the semantic flag and the exact request-to-candidate MediaItem witness before returning MATCH.
- Existing source, Track, Album, wrapper, PeriodID, source-generation, owner, revision, selected-session, ambiguity, prefetch and stale-response guards remain in force.

This establishes a strict runtime proof condition. It is not yet an owner-device observation: until a real HONOR 50 run produces a positive exact FileInfo join under this gate, the feature remains unaccepted.

## 4. Regression coverage

New Java tests cover:

- Positive join with the exact same producer MediaItem.
- Missing MediaItem witness.
- Different MediaItem reference.
- Conflicting second MediaItem.
- Wrong ownerEpoch.
- Zero producer callSequence.
- Existing semantic-false, stale revision, source identity, ambiguity, suspension and weak-session cases.

The Python source contract now asserts the complete creator/FileInfo same-object and same-revision proof conditions.

[Actions #49517331330](https://github.com/manufact-test/nomusic/actions/runs/49517331330) — **SUCCESS**:
- Java model and regression compilation.
- State, correlation, privacy and 12-transition diagnostics.
- Embedded WebPanel scenarios.
- Retained A1-392 / A1-393 / A1-396 / A1-397 regressions.
- A1-405 status, privacy and owner-artifact contracts.

## 5. Android source compile-only

[Actions #49516915117](https://github.com/manufact-test/nomusic/actions/runs/49516915117) — **SUCCESS** on runtime/source checkpoint `7b4d37a3a23fc06133042afe3b44106c7ace2680`.

- Pinned XAPK verified.
- All seven private targets generated from the signed original.
- `:app:compileDebugJavaWithJavac` — `BUILD SUCCESSFUL`.
- Ephemeral generated targets and build output removed.
- No APK output and no workflow artifacts.

The last source/test checkpoint is `fbe56332c0bd2ecb911c1c061336552b809be5f7`. The Java runtime source did not change after the compile checkpoint; subsequent commits updated documentation only. Fetch the live branch HEAD before continuing.

Owner validation [Actions #49517330976](https://github.com/manufact-test/nomusic/actions/runs/49517330976) — **SUCCESS**; `build-and-deliver` — **SKIPPED**.

## 6. Remaining acceptance work

1. Preserve the semantic gate exactly as implemented; do not make it permissive to force a MATCH.
2. Continue full technical regression and verify the current source/test HEAD.
3. Only after separate explicit owner permission may one combined owner-signed APK be built for `UPDATE_EXISTING`.
4. On HONOR 50, collect privacy-safe evidence for positive FileInfo captures and revisions with no FileInfo capture. A positive bind must demonstrate exact request → producer MediaItem → original source/Track/Album/wrapper → creator key → same MediaSession metadata revision, with the same query/creator ID.
5. Verify missing/mismatched/conflicted/stale cases remain UNAVAILABLE/STALE and never bind.
6. Complete lifecycle, audio, Account / Passport P0 and device acceptance. Redroid/host PASS does not replace HONOR 50 owner acceptance.

No APK, install, account change or device acceptance was performed in this work.
