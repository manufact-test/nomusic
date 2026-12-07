# A1-296 — Source-first: independent issuer + original currently selected PeriodID/SLOT_B join

> **Execution-policy update 2026-12-07:** this document records a source-only current-queue witness, not a connected product route. Follow [A1-299](A1-299-COMPETITOR-LED-DEFECT-CLOSURE-PROTOCOL-20261207.md) for the next systemic defect: compare the exact live Child/Factory responsibility with ChromaSync's mode-0 and queue/file bridge. The competitor cannot supply publisher AlbumId/editionId; keep that issuer proof independent.


Date: 2026-12-07. Direct continuation of A1-295, A1-294 and unchanged roadmap A1-204. Branch `experiment/android-a1-metrica-init-state-observer-arm13-20261112`. No new BETA APK, no public export.

## Problem, from real BETA108 on HONOR 50

Owner reported **no alternate audible sound**. The previously delivered BETA108 has `SOURCE_FIRST=NOT_CONNECTED`, `S08_RENDERER=MISSING`; 29,379 ALT producer reads and an AAC decoder are NOT proof of selected alternate audio. The live mode0 Child hook still invokes the coordinator with null selection dependencies and returns the original child. Old source/Track+Album setter/coroutine identity proof alone cannot identify the actually selected Period/queue or issuer's semantic AlbumId/editionId.

## Source changes (no runtime audio switching)

1. `NativeRendererStreamEvidence.exactCurrentOriginalQueueHolderForPeriod(period,source)` now returns the **exact original live SLOT_B holder** only if the period is the exact original period of the source, the PlaybackInfo PeriodID UID+both ints match that holder, and a completed/current publisher setter exists for that same source. Rejects no attached slot, multiple live holder candidates, stale/different PeriodID, other source, sibling/preparing prefetch period or different Next source. Re-checks all references immediately before returning. **Never** promotes this holder to selected issuer identity or audio authority by itself.
2. `NativeEarlySourceLifecycleBridge.certifiedCurrentQueueAtFirstOpen(generation,track,album,source,period,renderer)` intersects the original **independently certified publisher TrackId+AlbumId+editionId+duration receipt** (A1-295), unique original period at preprepare and actual current SLOT_B/PeriodID from the renderer. It also checks **the renderer's separate successful original setter epoch and identical Track/Album/Source refs**; different generations with the same Java Source cannot match. Avoids nested early↔renderer locks. Returns an immutable `CertifiedCurrentOriginalQueue` witness, **not** a `Native120SourceFirstAdapter.Selected`, signed local file or any source admission. A future LiveSelection provider must recompute the witness on each current()/read; a snapshot cannot be retained across Next.
3. `NativeRendererStreamEvidenceTest` verifies negative cases: no setter, unattached queue, prefetch sibling, wrong source, changed PlaybackInfo ID, detached slot, Next; plus missing publisher certification/preprepare and independent issuer epoch mismatch even when the Java Source ref is the same. A positive synthetic fixture shows all proofs intersect only for the same current period.

## Scope of actual proof and remaining work

- BETA108 still **plays original**; source proof code is not wired into the live mode0 Child/Factory. The owner has not received a new APK, and the new witness does NOT claim acoustic replacement.
- Even this exact current queue witness cannot fabricate original semantic AlbumId/editionId: `onCertifiedOriginalSourceWithDuration` still has no authenticated production issuer source providing those fields. Previous signed #120 scans A1-218/220/221/222 and owner BETA87 A1-254 are negative; no guesses, backend placeholders, wrappers, MediaItem titles or nearby queue IDs.
- Missing next production links: independently proven original semantic album/edition+duration on the selected source, safely materialized owner-signed private MPEG in `Native120OwnerApprovedFileStore`, exact current `Selected`/LiveSelection and **real** class-backed deferred `Ir8→CC2$a→fB0` installation at the original hook. The live coordinator currently receives null dependencies and falls back. Until those are present, keep `SOURCE_FIRST_BATCH_READ_ONLY=true`; the A1-295 CI gate blocks another known-noop private DRAFT.
- Do not touch `main`, Windows, backend, Chrome Store, owner signing, #120/HOST0 architecture or second-player/PCM. No private diagnostic TXT in the repository.

## Verification

- Source commits `3429dfdc5f3fea51b6e471c769e22359d8346b6f` (queue holder), `f3fb4482debd1f35f31478c27bbf08b65be62dae` (negative queue tests), `64e441fd122a88772c202996889debe11d3e5143` (issuer+queue intersection), `cd5555f1690de7fe26723f4756f8c59eb222441d` (combined test), `3217a85ce9591fe690c034d9c682f8009636f92d` (cross-source setter epoch), `b9c490f37cc9ac25cffd605048c795c9eab7d5fc` (epoch regression).
- Renderer JVM complete: [run #47894795608](https://github.com/manufact-test/nomusic/actions/runs/47894795608), **SUCCESS**. This run covers the combined issuer/queue test before its final epoch regression; final JVM should also be checked at [run #47894795608](https://github.com/manufact-test/nomusic/actions/runs/47894795608) for any overlapping/canceled jobs and the later [run #47894795652](https://github.com/manufact-test/nomusic/actions/runs/47894795652) main JVM+native status. A CI pass is NOT original-player acoustic proof.
