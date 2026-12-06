# CELIKOM Android A1 — №249: exact publisher TrackId across original source (not grant) — 06.12.2026

**Scope:** continue approved №204 on #120/HOST0 from №248. No competitor research, architecture change, network/backend change or new native diagnostic campaign.

## Code change

Current code checkpoint: `a30c6ae0129f48d2de4c34f9e19bc22d470159e0` on
`experiment/android-a1-metrica-init-state-observer-arm13-20261112`.

BETA84 owner TXT included `ISSUER_VALUE_OTHER_NUMERIC=FEW`,
`ISSUER_VALUE_TARGET_ALLOWLISTED=NONE`, and the only actual current
S01–S08 target chain was read-only. Source inspection located a real
lost-identity branch in
`StageBAudioEvidence.onPublisherAnnotatedTrackId`:
a publisher-annotated numeric `trackId` from the exact genuine
Retrofit interface, arriving without a thread-local Track, was
**discarded solely because it was not one of four hardcoded
owner-beta trial IDs**. The private title of the song and source
were never used to bridge the missing key.

A narrowly bounded correction now:
- preserves at most 16 simultaneous in-memory original publisher
  numeric IDs across concurrent FileInfo prefetches, with the
  existing 30-second source-creator timing checks;
- allows an **unlisted** publisher ID to become read-only
  Track+real Album+original Player Source identity *only* if its
  original signed tCa constructor key, exact original wrapper/Track,
  real Album birth/Flow and issuer-observed numeric key all agree
  in the same bounded window;
- refuses mismatched, missing or expired issuer evidence; does not
  fall back to a constructor-only unknown ID;
- retains the existing four-ID allowlist for owner trial prefetch,
  signing/grants and ALTERNATE admission. Unknown issuer IDs
  can **never** trigger owner prefetch or enable replacement.

A second source-first correctness defect was closed in
`NativeSourceBatchTrace.identified`: its previous same-epoch conflict
check compared only `target` (true/false). Two *different* genuine
publisher IDs outside the fixed BETA target list would both be
`false` and could accidentally retain one apparently valid original
source generation. The Frame now retains the exact publisher ID
only in memory and rejects any different ID observed in that
generation. Exact duplicate IDs remain idempotent. Export remains
privacy-safe and never prints IDs.

The corresponding synthetic `NativeSourceBatchTraceTest` verifies
duplicate ID acceptance, conflicting unknown ID revocation, and no
private publisher ID in TXT diagnostics.

This is a concrete source-identity code fix, **NOT** a claim that
the publisher `AlbumId` or `editionId` has been established.
An original Album Java object is not automatically an Album ID.

## Evidence

- Original device: BETA84 diagnostic TXT supplied in this chat; use
  the previously analyzed active BETA84 session, not accumulated
  previous processes.
- Existing JVM workflow
  [#47634021047](https://github.com/manufact-test/nomusic/actions/runs/47634021047):
  `jvm-issuer-proxy-contract` **SUCCESS**;
  `NativeRamilTrackOnlyLineageTest` verifies the exact unlisted
  publisher ID → original Track+Album → same Player Source route,
  wrong creator ID rejection, no issuer rejection, expired ticket
  rejection, 8 unrelated prefetch IDs, and zero promotion to
  allowlisted beta admission.
- Read-only scope validation
  [#47634021110](https://github.com/manufact-test/nomusic/actions/runs/47634021110):
  **SUCCESS**.
- Native Android13 workflow for code checkpoint `a30c6ae0129f48d2de4c34f9e19bc22d470159e0`:
  [#47634021047](https://github.com/manufact-test/nomusic/actions/runs/47634021047)
  **SUCCESS**, including `actual-2025-own-lspatch2-disposable-native-arm13`
  and `jvm-issuer-proxy-contract`. The no-product-export workflow produced
  no owner APK artifact; native build success is not acoustic replacement proof.
- No new owner APK or acoustic proof was produced in this change.

## Concrete next blocker — remain inside №204

1. On the existing original selected source/Period path, establish
   that the observed real signed `trackId` is the current selection
   *before* actual publisher prepare, not merely a valid queued
   prefetch request. Only existing exact creator/current source/
   `SLOT_B`/PeriodID identity evidence is admissible.
2. Establish independent issuer semantic `AlbumId` and distinct
   `editionId` (or explicitly keep NO-GO). Do not reinterpret
   a wrapper token, first numeric Album field, CELIKOM grant
   metadata or a public web search candidate as signed original IDs.
3. Only after these joins and the signed local file are genuinely
   proven, return to **the already implemented** #120 deferred
   Exo Factory → DataSource `open/read` mechanism. Do not launch
   more generalized diagnostics or replace this architecture.

**Hard guards unchanged:** `SOURCE_FIRST_BATCH_READ_ONLY=true`,
original #120/HOST0, persistent owner signing, existing source-first
admission and fallback, `main`, Windows, backend, OTA and stable.

**Current product result:** original audio continues to play;
alternate `DATASOURCE_ARMED/AUDIO_OPEN/AUDIO_READ` is not proven.
Do **not** release a BETA85 as “working alternate sound” based on
this read-only identity correction. Keep focus on №204.
