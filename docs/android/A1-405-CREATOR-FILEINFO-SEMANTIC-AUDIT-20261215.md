# CELIKOM A1-405 — creator / FileInfo semantic proof audit

Date: 2026-12-15

Status: **RUNTIME REGRESSION CONFIRMED; EXACT PRODUCER WITNESS AND RESPONSE JOIN FAIL ON HONOR 50.**
A1-405 remains **NOT ACCEPTED**. The owner supplied a new diagnostic showing that the implemented runtime gate cannot receive the exact producer frame and that the FileInfo response cannot be linked to its Request.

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
3. Owner approval was received on 15.12.2026 and one combined owner-signed APK was built for `UPDATE_EXISTING`; do not create a second APK before reviewing this owner run.
4. On HONOR 50, collect privacy-safe evidence for positive FileInfo captures and revisions with no FileInfo capture. A positive bind must demonstrate exact request → producer MediaItem → original source/Track/Album/wrapper → creator key → same MediaSession metadata revision, with the same query/creator ID.
5. Verify missing/mismatched/conflicted/stale cases remain UNAVAILABLE/STALE and never bind.
6. Complete lifecycle, audio, Account / Passport P0 and device acceptance. Redroid/host PASS does not replace HONOR 50 owner acceptance.

One APK was built and installed only on the clean Redroid Android 13 test guest; no install, account change or acceptance on the owner's HONOR 50 has been performed.


## 7. Owner-approved combined APK build and Redroid gate — 2026-12-15

The owner explicitly approved one next combined A1-405 build in chat on 15.12.2026. The existing owner workflow was used; no second branch, merge, Release or Draft Release was created.

[Actions #49520320141](https://github.com/manufact-test/nomusic/actions/runs/49520320141) — **SUCCESS**. Both jobs and all 30 steps passed.

- Source/build commit: `6ce14798dfedf161b80528299efcfa6948f101f0`.
- All seven private targets generated from the pinned signed XAPK.
- Android module build succeeded; the owner build workflow additionally ran `PublisherFileInfoRevisionJoinTest` and the current-song / Account / Passport regression gates.
- One combined owner-signed APK packaged and verified; no second APK was generated.
- Package: `pro.celikom.yandex.nativeclonelab`; versionCode `24025542`; install mode `UPDATE_EXISTING`.
- Owner signer SHA-256: `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- APK: `CELIKOM-A1-405-HONOR50-20261214.apk`; size 72,003,564 bytes; SHA-256 `fa795953739e27ea91c515e19ff1cb6fd880e4f549260d2280dd844a44fdfabe`.
- Actions artifact: `celikom-a1-405-honor50-apk`, ID `16870110245`, one APK plus owner instructions/provenance/checksums.
- Redroid Android 13 ARM64 startup: `REDROID_ANDROID13_STARTUP_PASS_ACCOUNT_PROMPT_NOT_TESTED`; the exact owner-signed APK installed and launched, then the temporary guest was wiped.
- Redroid has no owner Android account, so Account / Passport prompt was explicitly **NOT TESTED**. This does not substitute for HONOR 50.
- The build report confirms `owner_phone_touched=false`, `native_runtime_tested=false`, `product_release=false`.

The owner must now install this artifact on the existing HONOR 50 CELIKOM using `UPDATE_EXISTING`, perform the bounded test in the included README and return one complete diagnostic TXT plus observations. A1-405 remains **NOT ACCEPTED** until positive exact Publisher ID runtime evidence and the full owner device acceptance matrix pass.


## 8. Owner runtime regression — 2026-12-15

The latest owner diagnostic supersedes the earlier "device proof pending" status. It shows that the source-level semantic gate compiled and passed synthetic logic tests but failed to receive the required identity evidence in the actual runtime.

Observed:
- 5 FileInfo captures / 5 exact TRACK_ID_CAPTURED events.
- All five FILEINFO_MEDIAITEM_FRAME events are NO_EXACT_CALL_FRAME.
- FILEINFO_BIND: 38 NO_MATCH, 4 STRICT_JOIN_UNAVAILABLE, 36 STRICT_JOIN_STALE.
- 7 presence checks skipped with NO_EXACT_PUBLISHER_TRACK_ID.
- 5 runtime parseResponse target attempts report NO_MATCHING_METHOD; export summary says NOT_REGISTERED.
- 10 response observations report REQUEST_TRACKID_UNSEEN / RESPONSE_NOT_ELIGIBLE.
- The owner reports no song recognition and missing original-audio replacement.

### Implementation defect

The MediaItem producer witness is stored in a ThreadLocal stack only for the duration of chain.proceed() in the producer method. The FileInfo proxy later calls currentMediaItemProducerCallFrame(). Once the producer method has returned, or when the FileInfo call runs on another thread, the frame is absent. The runtime evidence is 5/5 NO_EXACT_CALL_FRAME.

This is a producer-to-async-request propagation defect, not proof that the semantic gate is wrong. Keep the gate fail-closed and replace the ThreadLocal-only association with a proven exact source-level asynchronous identity handoff.

### Separate response defect

matchingParseResponseMethodsForInstance() does not find the actual runtime parseResponse method. Consequently the saved exact Call cannot associate the returned Response with the original Request. The response is observed but not eligible because its exact request is unknown. Find the concrete runtime Call/delegate/Response boundary and preserve identity; do not match by ID, URL or time.

### Test coverage defect

The positive test manually calls attachMediaItemWitness() on a synthetic Request. It tests the join after witness attachment, not the real producer-return → async FileInfo request lifecycle. Add a concurrency/integration test that exercises the real lifetime and a separate exact Call → Response test.

### Decision

Do not weaken hasExactMediaItemWitness(), creatorFileInfoSemanticProven, source/PeriodID/revision checks, or stale guards. Do not create another diagnostic APK. Repair both identity propagation and response correlation, verify Stage B audio replacement, run the complete regression suite, then obtain a new explicit owner approval for one corrected combined APK. Owner PASS on HONOR 50 remains mandatory.

---

## 9. Latest signed-original handoff audit — 15.12.2026

Narrow read-only audit in Actions #49564414129 ran against the pinned signed original and returned:
MEDIAITEM_FIELD_REGISTER_FLOW_NOT_PROVEN.

Important distinction:
- Workflow SUCCESS means the audit script and its bounded tests ran successfully.
- The semantic verdict is negative: no direct producer call was found; metadata field owner/receiver does not match the required shared metadata owner; no field writer was established; the producer-to-register flow is not proven.
- The five owner FileInfo captures remain 5/5 NO_EXACT_CALL_FRAME. Hook registration/OBSERVER_READY is not runtime identity evidence.
- The current producer ThreadLocal frame is removed when the producer method returns. It cannot be treated as an asynchronous handoff.

The next implementation must not weaken hasExactMediaItemWitness(), creatorFileInfoSemanticProven, source/PeriodID/revision/ownerEpoch checks or stale guards. Do not bind by ID shape, title/artist, queue, time, order or callback proximity. Use only a concrete exact source-level identity-preserving edge if one exists. If it cannot be proven, return UNAVAILABLE and report the blocker instead of manufacturing a MATCH.

This negative audit supersedes any reading of earlier wording that implied the runtime producer frame was already propagated into the later FileInfo Request. The semantic gate remains intentionally strict; its real runtime evidence path is not yet complete.


## 10. Latest audit rerun on current implementation checkpoint — 15.12.2026

The same bounded signed-original audit was rerun in Actions #49565222855 against code checkpoint bf2eb3839369ed33a079ab0e9b9f72e1154e68e9. Its result is unchanged:
MEDIAITEM_FIELD_REGISTER_FLOW_NOT_PROVEN.

The Android source compile in that run passed, but the semantic audit remains negative. Do not treat successful generation/compilation as proof of the producer → asynchronous FileInfo MediaItem identity handoff. The current ThreadLocal frame is still insufficient after producer return. Exact runtime evidence or a proven source-level handoff is still required; otherwise remain UNAVAILABLE.


## 11. Follow-up implementation — exact renderer-reference bridge, 15.12.2026

Code commit `1f1b80398c9976bedaae938e9ea84f4388561b17` adds a separate runtime identity path; it does not change the negative verdict of this static field/register audit.

- The signed producer hook retains its exact MediaItem argument in a bounded weak registry after the original producer method returns.
- A later FileInfo/MediaSession boundary asks the existing renderer witness for its currently selected exact MediaItem.
- The registry returns a producer witness only when the two references are the same Java object (`==`), with matching ownerEpoch and positive producer callSequence.
- The caller then revalidates the live SLOT_B/PeriodID, source generation and exact source tuple through the existing renderer/source join.
- Missing, collected, stale, different-object, wrong-owner or ambiguous evidence remains UNAVAILABLE.

This is not a newly discovered original metadata-field writer and must not be described as proof of the field-register flow. The narrow audit correctly remains `MEDIAITEM_FIELD_REGISTER_FLOW_NOT_PROVEN`. The new path is an explicit runtime reference bridge through the existing current renderer witness.

The producer-return/async-executor regression, Publisher FileInfo join suite, FileInfo Call/Response correlation suite, FckOkHttp contract suite and Android source compile passed in Actions #49570862711 and #49570862801. These are host/source results only. Actual runtime matching and audio replacement on HONOR 50 are still unverified; A1-405 remains NOT ACCEPTED.


## 13. Precise audit status at diagnostic APK handoff — 15.12.2026

Owner diagnostic APK `24025543` (source `b54bfaa7`) was signed, verified, started on Redroid and uploaded by successful Actions #49589453723. This is **not** a positive signed-original field-register audit and not a verified HONOR 50 song/audio test.

`MEDIAITEM_FIELD_REGISTER_FLOW_NOT_PROVEN` remains the correct **negative** verdict for the originally studied field/register route. The new `MediaItemProducerWitnessRegistry` supplies a different exact producer → independent-current-renderer MediaItem reference bridge; its host and Android build tests passed, **real live same-object handoff still unproven**.

No further broad signed-original scan should be run by default. Await the owner's new 24025543 TXT in the next chat; distinguish genuine `EXACT_PRODUCER_WITNESS_ATTACHED` runtime observations from registration, synthetic tests or old counters. If the bridge fails, isolate its exact ownerEpoch/PeriodID/generation/source/witness failure and fix narrowly without any inferred Track/ID match. A1-405 remains NOT ACCEPTED. Full instructions: `docs/android/A1-405-FIRST-MESSAGE-FOR-NEXT-CHAT-20261215.md`.
