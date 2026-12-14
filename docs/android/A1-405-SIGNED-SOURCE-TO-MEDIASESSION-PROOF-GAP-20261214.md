# CELIKOM A1-405 — signed source → MediaSession revision: exact proof gap (14.12.2026)

## Scope and input
Read-only source-level continuation on combined branch at `a00b3018dd3dc29ca5d866a62453426058b00b18`. No re-merge. The third HONOR 50 diagnostic remains primary evidence: 16 revisions, only four original FileInfo captures and four successful binds; revisions 11–16 lack FileInfo entirely; rev16 waited 11569 ms. Existing audit `A1-405-ORIGINAL-FILEINFO-PREFETCH-PROVENANCE-AUDIT-20261214.md` is not overwritten or reinterpreted. No private TXT or raw IDs are committed.

## Newly inspected existing code paths
1. `ExitCallsiteWitness.java:5168–5340`: `rememberFileInfoRequestTrackId()` gets an exact annotated original FileInfo ID, with `prefetchProven=false`; `bindPendingFileInfoRequestTrackId()` uses active MediaSession reference, metadata sequence/callback sequence, revision and ownerEpoch. It cannot bind an ID when original FileInfo is never invoked. All four actual captures bound in the owner trace.
2. `StageBAudioEvidence.java:801–849, 1028–1120`: the original creator Track/Album/wrapper and original `tCa(String)` key are available under strict weak-reference and source continuity gates. `exactPublisherTrackIdForCreatorOrBeta()` does **not** make an unrestricted general Track ID claim. When an original issuer `@Query(trackId)` ticket is absent, its creator-key-only fallback is constrained by `NativeTrackIdBetaPolicy.allows()`, original Flow, and conflict/stale-ticket checks. Expanding it to arbitrary catalog songs would require **new signed-original semantic evidence**, not merely a numeric constructor key.
3. `NativeRendererStreamEvidence.java:1150–1325, 4100–4300`: successful original setter retains `Track/Album/Source/generation`; source and selected SLOT_B/PeriodID identity can be checked. `exactCurrentOriginalMediaItemForPeriod()` verifies the original Timeline Window item is the same object as the selected source's MediaItem under an unchanged holder/PeriodID. This proves *original Exo source continuity*, not an Android MediaSession metadata-revision association.
4. `NativeEarlySourceLifecycleBridge.java:349–369, 419–491, 1150–1180`: `currentPublisherTrackIdForUi()` may return an original source candidate only after successful setter, confirmed current source, generation and conflict checks. The registered callback `setCurrentSongUiRefresh()` schedules/republishes existing state, but it does not bind source candidate to a particular `NativeCurrentSong.Snapshot`.
5. `ExitCallsiteWitness.java:9429–9566, 9603–9755, 9899+`: the Android MediaSession hook independently captures `MediaMetadata`/active session, advances metadata revisions and selects a session. The presence query reads `CURRENT_CUSTOMER_SONG.publisherTrackIdForRevision`, **not** the native source-only candidate. No examined code establishes a direct causal `selected original Track/Source/generation → Android MediaSession.setMetadata() → Snapshot.revision` witness.

## Two independent blockers
**A. Selection-to-revision join missing.** A verified current Exo original source is *not automatically* the Android MediaSession song the UI has selected at that instant. Playback/source and MediaSession callbacks can advance independently. A later source setter, stale metadata, repeated mediaId, parallel active sessions and ownerEpoch changes must all fail closed unless one original, identity-preserving producer path links the two. The owner trace supplies a counterexample to mediaId aliasing: rev2 and rev8 have the same MediaSession digest but different exact Publisher digests.

**B. Generic semantic Publisher ID missing without FileInfo.** An original numeric `tCa(String)` creator argument or native Track object by itself is not a universally validated `FileInfoApi @Query(trackId)` ID. Current Stage B deliberately limits constructor-only promotion; an unscoped issuer ticket is also not selected-source proof. Both blockers must be closed before a general no-FileInfo early bind can safely call `setPublisherTrackId()`.

## Next bounded investigation (not another general log sweep)
1. **Signed-original MediaSession producer path:** identify the concrete original method that builds `android.media.MediaMetadata` and calls `MediaSession.setMetadata`. Trace the exact original Track object or selected MediaItem reference from the same producer back to the *actual* selected source setter and live PeriodID. Reject mere concurrent callbacks, queue index, title/artist, mediaId numeric equality, timing or the existence of a registered hook.
2. **Signed-original semantic key path:** find a direct identity-preserving writer/receiver path from the same concrete Track object to both creator `tCa(String)` argument and the annotated FileInfo `trackId` callsite. The previous formal-argument and queue/Window scans found no sufficient path. Require real runtime `MATCH/DIFFERENT/UNAVAILABLE` checks on those revisions where FileInfo does appear; no raw identity export.
3. If both are proved, design a single read-only provenance receipt `{originalTrackRef, sourceRef, sourceGeneration, currentPeriodId, activeSessionRef, metadataSequence, snapshotRevision, ownerEpoch, publisherTrackId}`, with source/session/epoch revalidation immediately before and after the existing `setPublisherTrackId()` and normal presence refresh. Reject conflicting candidates, source changes and stale callbacks. Keep FileInfo fallback.
4. Only then add 16-revision replay/6 no-FileInfo/4 FileInfo/9s late/repeated MediaSession ID/ownerEpoch/multiple-session/stale HTTP regressions; run full technical gates and **one** signed HONOR 50 APK.

## Decision / current delivery
**Source-level fix NOT PROVEN / A1-405 NOT ACCEPTED.** This pass changed no Java, source, audio, account, CI, backend, package or signer. No APK was built or published. The last owner diagnostic APK remains the one from Actions #49347304331 (attempt #2), not an accepted fix. Building another owner APK before the two independent joins are proven would not address the 11–16 missing-ID failures and could create wrong-track statuses or approvals.

Protected: frozen audio `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261`, Account/Passport P0, single combined branch and original FileInfo fallback.

## Signed-original MediaSession producer audit completed — 14.12.2026

- **CI:** [Actions #49358465287](https://github.com/manufact-test/nomusic/actions/runs/49358465287), attempt #1 SUCCESS; source `9bb7b654b0d495afc417c1dfd3c95950ea9e7d9d`.
- Private read-only audit file: `android/native-yandex-hooklab/ci/a1_405_signed_mediasession_source_producer_audit.py`; workflow `.github/workflows/android-a1-405-signed-mediasession-producer-audit.yml`.
- Signed original XAPK checked against pinned size/hash and 16 original signed splits; ephemeral input erased; no raw identity/binary exported. 254,355 signed DEX methods examined.
- **Direct signed `MediaSession.setMetadata()` calls:** six calls across five concrete producer methods. No producer had a formal signed Track or MediaItem reference, a Track field read, a Track or MediaItem method call, a recognized source-role call, or a `MediaMetadata.Builder.putString()` call in that SAME direct producer method.
- **One-hop callers:** 12 original callsites; zero Track formals, zero MediaItem formals and zero known native source-role owners. This is negative evidence ONLY at depth 0–1, not proof that the producer has no Track ancestor through more hops.
- **Conclusion:** no signed-original identity-preserving `current Source/Track/generation/PeriodID → selected MediaSession.setMetadata → revision` link found. Exact per-song Publisher identity is NOT PROVEN. The separate arbitrary `tCa(String)` vs annotated FileInfo trackId semantic proof is also still absent for non-allowlisted songs. `currentPublisherTrackIdForUi()` may not be used for `setPublisherTrackId()` without both proofs.
- First run [#49358243330](https://github.com/manufact-test/nomusic/actions/runs/49358243330) failed due too-small static parser method guard (200,000); guard raised to 800,000 (actual 254,355). Successful run proves **audit executed**, not an Android fix. No Java/Node/Python product logic, runtime, audio, account/passport, package/signing, owner APK, releases or branch merges changed.
- **Next narrow source question:** inspect only original concrete producers and their first **two or more** upstream hops, maintaining exact receiver/argument/field aliasing across branches to the specific original Track/MediaItem and actual selected source; then separately validate the general original trackId creator-key semantic relation with FileInfo positive references. Typed proximity/call graph alone is insufficient and cannot authorize binding. A1-405 remains **NOT ACCEPTED**.


## Follow-up audit: MediaMetadata field owner and three-hop identity path — 14.12.2026

- **Runtime/source checkpoint:** `c27dda9e748a18367239f4b87671072a18d00f2d`.
- **CI:** [Actions #49384712084](https://github.com/manufact-test/nomusic/actions/runs/49384712084), SUCCESS. This is a read-only static audit; it did not build or change an Android APK.
- Signed original XAPK was again verified against the pinned size/hash. The bounded scan covered 254,355 signed DEX methods. No raw original identity, original method/field names, or binary was exported.
- Six direct `MediaSession.setMetadata()` calls remain across five concrete producer methods.
- The extended upstream walk now reaches **three hops**. It finds one typed `MEDIA_ITEM` identity edge at depth 3, with the MediaItem passed as a formal argument to a concrete callee. The audit verdict is `PRODUCER_CANDIDATE_REQUIRES_SAME_OBJECT_RUNTIME_JOIN`.
- This is stronger than the prior depth-0/1 negative result, but it does **not** prove that this exact MediaItem is the object selected by the active original source setter/PeriodID at the time of the selected Android MediaSession metadata revision.
- The five direct producer methods read one shared `MediaMetadata` object field. The follow-up found **1 metadata field**, **5 producer field reads**, **7 writer methods**, and **10 writer sites**. All seven writer method traces completed, but none exposed a typed Track/MediaItem/source identity origin for the value being written. The writer-call upstream walk found no common typed identity edge at depth 1 or 2.
- No generic `tCa(String)` creator-key → annotated FileInfo `@Query(trackId)` semantic join was found. The four positive FileInfo captures from the owner diagnostic remain the only validated runtime examples; they do not justify promotion for arbitrary no-FileInfo songs.
- Therefore both proof gaps remain open:
  1. Same exact original MediaItem/Track and selected source generation/PeriodID → same MediaMetadata object/field → same selected MediaSession `setMetadata()` revision → CELIKOM snapshot revision.
  2. The same original Track object → creator `tCa(String)` value and the FileInfo `@Query(trackId)` value, with positive-capture comparison.

### Next bounded pass

1. Start from the one typed depth-3 `MEDIA_ITEM` edge and the one discovered MediaMetadata field; do not repeat the broad 254k-method scan.
2. Follow the exact object receiver and value written at the MediaMetadata field writer sites. Trace caller arguments, object fields, branch joins and return values until the same MediaItem/Track object is either connected to the selected original source setter/PeriodID or conclusively not connected.
3. Prove the MediaMetadata field instance used by the producer is the same instance passed to the exact `MediaSession.setMetadata()` call and associated with the metadata sequence/snapshot revision observed by CELIKOM. Mere temporal proximity, title/artist, mediaId equality, queue index or concurrent callbacks are not a join.
4. Separately test creator `tCa(String)` against annotated FileInfo `@Query(trackId)` using the positive FileInfo captures (MATCH / DIFFERENT / UNAVAILABLE only; salted/opaque digests only). Do not generalize a constructor string into Publisher Track ID without semantic proof.
5. If static analysis cannot prove object identity, add a narrowly scoped read-only runtime witness using opaque per-process object tokens and exact source/session/metadata/revision generations. Revalidate the same references immediately before and after any candidate bind. Do not export raw IDs or object identities.
6. Only after both joins are proven may a provenance receipt authorize the existing exact `setPublisherTrackId()` path. Keep the original FileInfo hook as fallback and preserve all revision, ownerEpoch, session, generation and stale-callback guards.

**Decision:** Publisher Track ID source proof remains **NOT PROVEN**; A1-405 remains **NOT ACCEPTED**. No owner APK, release, branch merge, audio, Account/Passport or package/signer change was made by this audit.


## Follow-up audit: exact MediaMetadata writer framework value sources — 15.12.2026

- **CI:** [Actions #49400835112](https://github.com/manufact-test/nomusic/actions/runs/49400835112), SUCCESS.
- **Audit source commit:** `afc533f912ab3f65cd9b3536caf857b42ac42ed6`; this commit changes only the read-only audit script. The following code/test checkpoint is `f0df773af9a97da6a8859e88f635ed10e8babaf5`, whose only code-side change is a workflow-comment trigger. Later commits on the branch update only the handoff/evidence documentation. Android runtime remains unchanged since `c27dda9e748a18367239f4b87671072a18d00f2d`.
- The audit again checked 254,355 signed DEX methods and six direct `MediaSession.setMetadata()` calls across five producer methods. The one typed `MEDIA_ITEM` identity edge at upstream depth 3 remains a candidate only; it is not joined to the selected source setter, source generation, live PeriodID or selected MediaSession metadata revision.
- The one discovered MediaMetadata object field has five producer reads, seven writer methods and ten write sites. The extended trace now exposes exact framework callee symbols on writer value paths:
  - `android.media.session.MediaController.getMetadata()`;
  - `android.os.Parcelable.Creator.createFromParcel()`.
  These identify the immediate value-return sources, not the original selected Track/MediaItem or source.
- Four same-receiver field joins were observed. None establishes a unique final writer or a dominating write (`unique_final_writer_for_read=false`, `write_dominates_read=false`); the written values contain no typed Track/MediaItem/source identity. Writer caller walks at upstream depths 1 and 2 found no common typed identity edge.
- No same-method join was found between creator `tCa(String)`, FileInfo `@Query(trackId)`, and media ID. The separate arbitrary-song semantic Publisher ID proof remains unavailable.
- The workflow securely retrieved the already authorized original XAPK, verified its pinned size/hash, ran the bounded read-only audit and erased the ephemeral archive. No raw original identity, original method/field names or binary were exported. No Java/runtime/audio/account/package/signer changes and no APK build or release occurred.

### Next exact investigation

1. Start from the one depth-3 typed `MEDIA_ITEM` edge and the one MediaMetadata field; do not repeat the broad scan.
2. Resolve the exact `MediaController` object whose `getMetadata()` return value reaches the writer field. Prove which selected MediaSession that controller represents, and whether the same returned MediaMetadata object is the one passed to the specific `MediaSession.setMetadata()` call and CELIKOM metadata sequence/revision.
3. Continue the depth-3 MediaItem object path back to the actual original source setter, source generation and live PeriodID. The controller/metadata path and source path must meet on the same object or another exact identity-preserving reference; temporal proximity and matching display metadata do not count.
4. Keep the creator `tCa(String)` versus FileInfo `@Query(trackId)` semantic question separate. Require a positive same-track proof; do not promote a numeric string by shape alone.
5. If static analysis cannot prove these joins, design only a narrowly scoped read-only runtime witness with opaque per-process object tokens and exact source/session/metadata/revision generations. Revalidate exact references immediately before and after any candidate bind.
6. Until both joins are proven, do not call the existing `setPublisherTrackId()` path from the source candidate. Preserve the original FileInfo fallback and all revision, ownerEpoch, session, generation and stale-callback guards.

**Decision:** the audit and its CI passed, but Publisher Track ID source proof remains **NOT PROVEN** and A1-405 remains **NOT ACCEPTED**. No APK was built.
