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


## 2026-12-15 AOSP Android 13 Binder/Parcel identity addendum

This addendum supersedes the earlier suggestion that the Java identity of a MediaMetadata object must remain identical from MediaController.getMetadata() through MediaSession.setMetadata(). That requirement is impossible across the framework Binder/Parcel boundary. It does **not** remove the requirement to prove the exact selected session, metadata revision, source generation/PeriodID, and same Track identity.

### AOSP version and source scope

The framework paths below were checked against the Android 13 AOSP tag android-13.0.0_r1, not inferred from current mainline:

- [MediaController.java](https://github.com/aosp-mirror/platform_frameworks_base/blob/android-13.0.0_r1/media/java/android/media/session/MediaController.java#L102)
- [MediaSession.java](https://github.com/aosp-mirror/platform_frameworks_base/blob/android-13.0.0_r1/media/java/android/media/session/MediaSession.java#L195)
- [MediaMetadata.java](https://github.com/aosp-mirror/platform_frameworks_base/blob/android-13.0.0_r1/media/java/android/media/MediaMetadata.java#L429)
- [ISessionController.aidl](https://github.com/aosp-mirror/platform_frameworks_base/blob/android-13.0.0_r1/media/java/android/media/session/ISessionController.aidl#L72)
- [ISession.aidl](https://github.com/aosp-mirror/platform_frameworks_base/blob/android-13.0.0_r1/media/java/android/media/session/ISession.aidl#L44)
- [MediaSessionRecord.java](https://github.com/aosp-mirror/platform_frameworks_base/blob/android-13.0.0_r1/services/core/java/com/android/server/media/MediaSessionRecord.java#L976)
- [Parcel.java](https://github.com/aosp-mirror/platform_frameworks_base/blob/android-13.0.0_r1/core/java/android/os/Parcel.java#L135)
- [MediaMetadataCompat.java](https://github.com/aosp-mirror/platform_frameworks_support/blob/androidx-media-release/media/src/main/java/android/support/v4/media/MediaMetadataCompat.java#L380)

Official API references: [MediaController](https://developer.android.com/reference/android/media/session/MediaController), [MediaSession](https://developer.android.com/reference/android/media/session/MediaSession), [MediaSession.Token](https://developer.android.com/reference/android/media/session/MediaSession.Token), [Parcel](https://developer.android.com/reference/android/os/Parcel), [IBinder](https://developer.android.com/reference/android/os/IBinder).

### Confirmed framework behavior

1. **The controller is constructed from a session token.** Android 13 MediaController(Context, MediaSession.Token) stores token.getBinder() in mSessionBinder and the token in mToken. getSessionToken() returns that token. getMetadata() calls mSessionBinder.getMetadata().

2. **The owning MediaSession exposes the matching token.** The Android 13 MediaSession constructor obtains its session Binder from MediaSessionManager.createSession(), creates mSessionToken = new Token(Process.myUid(), mBinder.getController()), then creates its controller from that token. MediaSession.getSessionToken() returns the token.

3. **Metadata is copied before it is sent to the system service.** MediaSession.setMetadata() creates a new MediaMetadata.Builder(metadata).setBitmapDimensionLimit(...).build() result and sends that result through ISession.setMetadata(in MediaMetadata, ...).

4. **The service copies and stores metadata.** MediaSessionRecord.setMetadata() creates another MediaMetadata.Builder(metadata).build() copy and stores it under mLock. MediaSessionRecord.getMetadata() returns the stored metadata under the same lock. ISessionController.getMetadata() returns a MediaMetadata Parcelable to the controller.

5. **MediaMetadata Java reference identity does not cross Binder/Parcel.** Android 13 MediaMetadata.writeToParcel() writes its Bundle and bitmap-dimension limit; CREATOR.createFromParcel() calls new MediaMetadata(in). A receiving process therefore gets a reconstructed object, not the sender's Java object reference. The Parcel documentation describes Parcelable reconstruction through a Creator. The setter-side Builder copies are an additional reason not to expect reference identity between the original setter argument and the system-server copy.

6. **Session identity does survive as a Binder endpoint.** MediaSession.Token writes the creator UID and mBinder.asBinder() using writeStrongBinder(). Its Parcel constructor reconstructs the interface using ISessionController.Stub.asInterface(in.readStrongBinder()). Android 13 Token.equals() compares UID and mBinder.asBinder() equality. Therefore use the framework-defined session-token comparison:
   controller.getSessionToken().equals(selectedSession.getSessionToken()).
   Do not compare Token wrapper objects with ==, and do not use hashCode() alone. This is Binder-session identity, not metadata-content equality.

7. **MediaMetadataCompat has a local-cache exception, not cross-Parcel identity.** fromMediaMetadata() creates a compat wrapper through a Parcel round-trip and then stores the original framework object in mMetadataFwk. getMediaMetadata() returns that cached object while the same compat wrapper remains local. writeToParcel() writes only the Bundle; the Parcel constructor restores the Bundle but not mMetadataFwk. After unparceling, getMediaMetadata() creates a new framework MediaMetadata. Do not generalize the local cache into cross-process identity preservation.

### Consequences for A1-405

- A MediaMetadata == comparison is valid only when both references are observed in the same app-process segment and no Parcel reconstruction occurred between them. If a getMetadata() result is stored locally and that exact reference is later passed as the MediaSession.setMetadata() argument, a weak pending reference plus == can prove that **local reuse**. It cannot prove identity with the original metadata object in the system service.
- The selected-controller proof must use MediaController.getSessionToken().equals(selectedSession.getSessionToken()), plus the existing exact MediaSession receiver/reference and ownerEpoch checks. A same-UID controller for a different Binder endpoint must fail.
- The exact CELIKOM metadata revision remains anchored by the existing installReadOnlyCurrentSongMetadata() hook on the selected MediaSession.setMetadata() receiver: that hook captures the setter invocation, advances the per-session metadataSequence, and publishes the CELIKOM snapshot revision. The witness must preserve that exact sequence/revision link.
- If a getMetadata() readback is used as an intermediate value, capture the controller token and metadataSequence before and after the synchronous getter. Accept the readback only if the token belongs to the selected session and the sequence/session/owner remain unchanged. If the returned object is later reused locally in setMetadata(), compare the live references with ==. If it was reconstructed again, report UNAVAILABLE; do not replace the missing reference join with content equality, title, artist, mediaId, queue index, or time proximity.
- This framework result proves neither the original selected Track/MediaItem nor the source generation/PeriodID. The exact depth-3 MediaItem edge and source-side identity chain still need their own join.

### Minimal read-only per-revision join

The existing PublisherFileInfoRevisionCorrelation.Request is the correct handoff object. Preserve its query ID in memory, digest key, weak MediaSession reference, ownerEpoch, metadataSequence, songRevision, callbackSequence, metadataCallbackSequence, and prefetchProven=false.

The current proxy order is wrong for exact correlation: it calls STAGE_B_AUDIO.onPublisherAnnotatedTrackId(raw) before rememberFileInfoRequestTrackId() creates the Request. Stage B therefore receives an unscoped string and relies on a time-window matcher. Change only this handoff so the exact Request is created first and the same Request object is passed to Stage B (for example, onPublisherAnnotatedTrackId(Request request)). Do not create a second independently reconstructed request.

The join must require all of the following:

- request.sessionRef.get() is live and is the exact selected MediaSession instance; its ownerEpoch, songRevision, and metadataSequence still match the request and current snapshot.
- Any controller used by the metadata writer path has a session token equal to that selected session's token. A different token is a hard mismatch even if UID and metadata values match.
- callbackSequence and metadataCallbackSequence are retained and checked using the existing stale-callback/revision policy. Do not discard them or replace them with a time window.
- request.prefetchProven == false is **not** proof that the request is current. It means only that prefetch has not been proven. A current-source role must independently be established from the existing selected-source/generation/PeriodID witness. A request proven to be prefetch cannot authorize the current song.
- The exact query trackId equals the exact creator tCa(String) key in memory. This string comparison is necessary but not sufficient.
- The WrapperBirth Track, wrapper, Album and source references are the same live object chain selected by the source witness; source generation and live PeriodID are unchanged.
- There is exactly one candidate. Any ambiguity, duplicate-ID collision on a different Track object, missing weak reference, stale revision, session switch or generation/PeriodID switch yields no bind.
- Revalidate the session, token, ownerEpoch, revision, callback sequences, source generation/PeriodID and object chain immediately before and after any candidate bind. Until both identity legs are proven, keep the existing fail-closed behavior.

Pseudocode (names are illustrative; adapt to the existing types rather than adding parallel state):

~~~java
void onControllerGetMetadataAfter(
        MediaController controller, MediaMetadata result, ReadbackContext context) {
    MediaSession selected = context.selectedSessionRef.get();
    if (selected == null || controller == null || result == null) return;

    MediaSession.Token controllerToken = controller.getSessionToken();
    if (!controllerToken.equals(selected.getSessionToken())) {
        emit(SESSION_MISMATCH);
        return;
    }

    if (context.metadataSequenceBefore != currentMetadataSequence(selected)
            || context.ownerEpoch != currentOwnerEpoch(selected)) {
        emit(STALE);
        return;
    }

    // Bounded, weak, in-memory evidence for this exact returned object.
    rememberWeakReadback(result, selected, controllerToken,
            context.ownerEpoch, context.metadataSequenceBefore,
            context.songRevision, context.callbackSequence,
            context.metadataCallbackSequence);
}

void onSetMetadataBefore(MediaSession session, MediaMetadata candidate) {
    ReadbackWitness readback = pendingReadbackFor(session);
    if (readback == null) return;

    MediaSession readbackSession = readback.sessionRef.get();
    MediaMetadata returned = readback.metadataRef.get();
    if (readbackSession == null || returned == null || readbackSession != session) {
        emit(UNAVAILABLE);
        return;
    }

    if (!readback.controllerToken.equals(session.getSessionToken())
            || readback.metadataSequence != currentMetadataSequence(session)
            || readback.ownerEpoch != currentOwnerEpoch(session)) {
        emit(STALE);
        return;
    }

    if (returned != candidate) {
        emit(UNAVAILABLE); // No local same-reference handoff was observed.
        return;
    }

    emit(LOCAL_READBACK_REUSE_PROVEN);
    // Existing setMetadata hook now records its own new metadataSequence
    // and publishes the CELIKOM snapshot revision.
}

void onPublisherAnnotatedTrackId(Request request) {
    if (request == null) return;

    MediaSession requestSession = request.sessionRef.get();
    if (requestSession == null || requestSession != selectedSession) return;

    WrapperBirth birth = findExactWrapperBirthForSelectedSource();
    if (birth == null || !birth.hasLiveTrackWrapperAlbumSource()) return;

    if (!request.matchesCurrentOwnerRevisionAndCallbacks()
            || request.prefetchProven
            || !selectedSource.hasCurrentGenerationAndPeriodId()) {
        return;
    }

    if (!request.trackId.equals(birth.tCaTrackId)
            || !birth.sameTrackWrapperAlbumSourceAs(selectedSource)
            || !isUniqueCandidate(request, birth)) {
        return;
    }

    if (!revalidateExactRequestAndSource(request, birth)) return;

    noteExactIssuerTicketAtSelectedSource(request, birth);
    // Diagnostic outcome only. No Publisher ID binding until both proof legs pass.
}
~~~

The implementation should reuse WrapperBirth, noteExactIssuerTicketAtSelectedSource() and issuerTicketMatchesCreator only after removing the unscoped/time-window matching semantics. Export only per-revision MATCH / DIFFERENT / UNAVAILABLE / AMBIGUOUS / STALE / PREFETCH outcomes with salted or opaque digests and opaque per-process identity tokens. Never export raw IDs, private vendor symbols, object addresses, or account data.

### Required tests

| Case | Expected result |
|---|---|
| Same selected session token, exact live Track/wrapper/Album/source chain, same generation/PeriodID, matching query/creator ID and current revision | MATCH |
| Different controller token, even with same UID and identical metadata contents | REJECT |
| Same token wrapper reconstructed from Parcel but same underlying Binder endpoint | Session token equality passes |
| MediaMetadata Parcel round-trip creates a new Java object with identical contents | == join fails; no fabricated identity proof |
| MediaMetadataCompat stays local after fromMediaMetadata() | Cached framework object may match locally |
| MediaMetadataCompat is parceled/unparceled before getMediaMetadata() | New framework object; local identity join unavailable |
| prefetchProven=true | REJECT |
| prefetchProven=false without positive current-source/generation proof | UNAVAILABLE; do not infer current |
| Stale ownerEpoch, metadataSequence, songRevision, callbackSequence or metadataCallbackSequence | REJECT |
| Same metadata digest/title/artist but different session, Track object or source generation | REJECT |
| Same publisher string reused by a different Track object or later generation | REJECT |
| Source generation or live PeriodID changes between capture and revalidation | REJECT |
| Multiple candidate WrapperBirth/source matches | AMBIGUOUS; no bind |
| Request's weak session or any required weak source/Track reference is GC'd | UNAVAILABLE |
| Request arrives before WrapperBirth, or WrapperBirth arrives before Request | Join only when both exact records exist; no timestamp-based association |
| Temporary suspension with same session/source/revision | Preserve pending exact request; defer bind until revalidation after resume |
| Session release, process death, owner switch or real track change | Drop pending join; no restoration from disk |

### APK/runtime evidence blocker

The restored six private read-only target generators are present in owner-build commit 2c679e09b3d2b2dd86f87410c86994bbf6f829bc. Actions [#49408895819](https://github.com/manufact-test/nomusic/actions/runs/49408895819) passed the generator unit tests (16 TCA-generator tests and 4 active-period-target tests), but build-and-deliver was SKIPPED. Actual signed-XAPK target generation, APK DEX inclusion and package checks therefore remain unverified.

The current owner diagnostic still reports AUDIO_NATIVE_TCA_CREATOR_HOOK=NO_HOOK and missing original-source/Period hooks. The new Request-to-Stage-B join and controller-token witness are not runtime-proven. Obtaining that runtime evidence requires a build containing the witness, while the current owner instruction prohibits an intermediate APK. This is a real blocker, not a reason to infer success from static tests.

Until the owner explicitly decides whether to permit one temporary diagnostic APK or to approve a single combined candidate APK containing the witness, continue only with source review and host/unit tests. Do not run build-and-deliver, create any APK, or weaken the proof gates.

**Decision:** Publisher Track ID remains **UNPROVEN / NOT BOUND**; A1-405 remains **NOT ACCEPTED**. This addendum is research/design only; it changes no Android runtime code and does not authorize an APK build.


## 2026-12-15 implementation and bounded depth-4 follow-up

The source implementation now contains a read-only metadata/session receipt, but it does not close the source identity gap and does not authorize Publisher Track ID binding.

### Exact metadata/session receipt now implemented in source

- `ExitCallsiteWitness.installReadOnlyCurrentSongMetadata()` hooks `MediaController.getMetadata()` and the existing `MediaSession.setMetadata()` hook.
- At controller readback, the runtime compares `controller.getSessionToken()` with the currently selected active `MediaSession.getSessionToken()` using Android framework `Token.equals()`. The capture is retained only while the same selected session, ownerEpoch, metadataSequence, metadataCallbackSequence and CELIKOM snapshot revision remain current.
- At `setMetadata()`, the runtime accepts a receipt only if the receiver is the same MediaSession instance and the exact local `MediaMetadata` reference returned by `getMetadata()` is the setter argument. It does not compare metadata content as identity and does not require Java reference identity across Binder/Parcel.
- After the setter call, the hook records the new metadataSequence, metadataCallbackSequence, callbackSequence and CELIKOM snapshot revision. Bind-time lookup revalidates those values against the same exact Request and selected session.
- Witnesses are weak, bounded in memory, TTL-limited for cleanup, and emit finite diagnostic enums only. No raw track IDs, object addresses, titles or artists are exported.
- JVM helper tests cover Token.equals() Binder semantics, same-process metadata reference reuse, Parcel-clone rejection, session mismatch, owner/metadata/revision/callback mismatch, and missing metadata references.

This proves only the selected-session metadata leg when the exact local readback/setter handoff is observed. It does **not** prove that the selected MediaItem/source belongs to that MediaSession.

### Separate creator/FileInfo semantic gate

`PublisherFileInfoRevisionJoin.Candidate` now has `creatorFileInfoSemanticProven`. The current Stage B candidate builder explicitly supplies `false`. This is intentional: the signed-original audits still do not establish that the `tCa(String)` creator key is semantically the FileInfo `@Query(trackId)` value for the same Track/revision. The join returns UNAVAILABLE while this flag is false, even if the remaining object links match.

### Bounded depth-4 audit result

Actions [#49500018284](https://github.com/manufact-test/nomusic/actions/runs/49500018284) completed SUCCESS after following the known depth-3 MediaItem edge by one additional bounded hop. No depth-4 frontier was found. The known edge remains caller token `ba2e9f9cf849929d` → callee token `612d87030ce047ac`, argument position 1. The downstream field-value call reaches `c9b4a0f46919f22b`, which has no Track/source-role calls, object-return edges, object-store edges or PeriodID proof. The verdict remains `PRODUCER_CANDIDATE_REQUIRES_SAME_OBJECT_RUNTIME_JOIN`; exact source-to-MediaSession proof remains false. Do not repeat the broad DEX scan.

### Current gates

- Exact FileInfo Request object propagation through proxy → Retrofit Call/delegate → parseResponse → Response is implemented with bounded weak identity links; no callback-time window is used.
- Stage B accepts the same Request object and no longer promotes FileInfo identity from an unscoped raw String.
- `PublisherFileInfoRevisionJoin.Context` currently has metadata/session proof from the new receipt but keeps `sourceMediaItemProven=false` and `sourcePeriodLive=false`; source references remain null.
- `creatorFileInfoSemanticProven=false` independently blocks the join.
- The exact Request join therefore remains UNAVAILABLE and no Publisher Track ID is bound.

Test-only Actions [#49501866285](https://github.com/manufact-test/nomusic/actions/runs/49501866285) passed all host Java, WebPanel, retained A1-392/A1-393/A1-396/A1-397 and A1-405 contract checks. Owner build-only Actions [#49501866323](https://github.com/manufact-test/nomusic/actions/runs/49501866323) passed private-target-generator validation but skipped `build-and-deliver`; no artifact or APK was produced. The Android runtime hooks are not yet runtime-validated on HONOR 50.

**Decision:** keep Publisher Track ID **UNPROVEN / NOT BOUND** and A1-405 **NOT ACCEPTED**. The next valid step is to close both remaining identity legs with exact evidence. No APK build is authorized by these source/unit results.



## 2026-12-15 source implementation follow-up — MediaItem producer call frame and exact Request join

This addendum records source changes made after the prior audit-only conclusion. It does **not** convert the signed static audit into proof that the runtime hook has executed on HONOR 50.

### Exact signed producer target

- New generator: `android/native-yandex-hooklab/ci/a1_private_mediasession_mediaitem_edge_target.py`.
- It resolves only the known signed-original method token `612d87030ce047ac` and logical argument position 1 from the already pinned 2025.10.4 #120.1gpr signed XAPK.
- It validates the exact formal parameter as MediaItem, rejects missing/ambiguous targets, and generates a temporary `PrivateMediaItemSessionProducerTarget.java`. It does not export original method/field names or the XAPK.
- The generator is wired into the owner build and source compile-only workflows. The generated source is removed after each job. The owner build's package gate now expects this target in DEX, but no APK packaging job has been authorized or run.

### Runtime witness path added

1. `NativeRendererStreamEvidence.observeSelectedMediaItemSameRead()` captures a weak witness only when the selected MediaItem is the exact same reference as the original source MediaItem and the current original source setter generation, live queue slot, PeriodID UID/index pair and holder/source links pass.
2. `currentExactSourceMediaItemWitness(expectedItem)` revalidates that exact tuple; it does not use equals(), media ID, title, artist or time.
3. `StageBAudioEvidence.exactCurrentSourceIdentity(source,item)` links exact Track/wrapper/Album/source/MediaItem through unique weak references, creator birth, source setter ledger and original MediaItem link.
4. The generated producer method hook holds an exact MediaItem + ownerEpoch + callSequence in a ThreadLocal for the duration of the original method. It never changes vendor arguments or result.
5. The exact FileInfo Request can attach that same producer-frame MediaItem reference, ownerEpoch and callSequence. Conflicting MediaItem/callSequence observations poison the witness.
6. The existing `MediaSession.setMetadata()` hook captures the source identity from that same producer frame and stores it with the metadata revision receipt.
7. Before a join can use the source leg, `revalidateCurrentSourceJoinCapture()` requires exact Request MediaItem identity, ownerEpoch and callSequence equality with the metadata/source capture and revalidates the live current source/generation/PeriodID again.

This design is intentionally conservative: if FileInfo request, producer method and metadata setter do not occur within the same exact call frame, the source leg is unavailable and no binding occurs.

### Independent creator/FileInfo semantic proof remains missing

`PublisherFileInfoRevisionJoin.Candidate.creatorFileInfoSemanticProven` remains false in the Stage B candidate builder. Existing signed-original work established the FileInfo annotation and creator `tCa(String)` origin categories, but did not prove that the creator key is the same semantic Publisher Track ID as FileInfo `@Query(trackId)` for the same arbitrary Track/revision. The numeric shape or string equality alone is insufficient. The join must remain UNAVAILABLE until this semantic relation is proven and cross-checked against positive FileInfo captures.

### Verification status

- Test-only Actions [#49510949993](https://github.com/manufact-test/nomusic/actions/runs/49510949993) — SUCCESS.
- Owner generator validation [#49511304455](https://github.com/manufact-test/nomusic/actions/runs/49511304455) — SUCCESS; `build-and-deliver` SKIPPED.
- Source compile-only [#49511304636](https://github.com/manufact-test/nomusic/actions/runs/49511304636) — at the time of this addendum, check the final status in Actions. The earlier #49510651727 failure was due to the generator's missing abstract access-flag constant and was corrected in `4f4fec5`.
- No APK, no DEX package proof, no Redroid install, no HONOR 50 runtime proof.

**Decision:** source-level MediaItem/source/session witness path is implemented but not device-validated; creator/FileInfo semantic gate is still false; Publisher Track ID remains **UNPROVEN / NOT BOUND**; A1-405 remains **NOT ACCEPTED**. No APK is authorized by this source/test work.


## 2026-12-15.2 exact signed MediaItem formal and latest compile-only attempt

The initial generator draft required a framework AndroidX MediaItem descriptor and was too narrow for the signed producer edge. The exact producer audit categorizes the formal as the signed Yandex MediaItem type. The generator now imports that exact descriptor from `a1_405_signed_mediasession_source_producer_audit.ITEM` and rejects every other formal. No generic Object/assignable fallback is allowed.

- Generator fix: `1f3552088bd685406d2f4768cc830f054fe67ea4`.
- Updated tests: `49af1046d5181102af6e9c22651211e3a3ceba30`.
- Owner generator validation [#49512183701](https://github.com/manufact-test/nomusic/actions/runs/49512183701) — SUCCESS (16 + 9 + 4 tests); `build-and-deliver` SKIPPED.
- Source compile-only [#49512183664](https://github.com/manufact-test/nomusic/actions/runs/49512183664) was running the pinned-XAPK target generation stage at this update. It must complete exact target generation and Android Java compile before claiming source compile PASS.
- The previous #49512173033 test failure was due stale AndroidX-type test fixtures and was corrected in #49af; the earlier #49511304636 generator failure correctly exposed the initial wrong descriptor expectation.

**Current decision remains unchanged:** no APK, no DEX package proof, no device runtime validation, no Publisher Track ID bind. The independent creator/FileInfo semantic proof remains false.


## 2026-12-15.3 source compile-only outcome and SDK path correction

The exact signed target generation stage has now completed successfully in Actions [#49512183664](https://github.com/manufact-test/nomusic/actions/runs/49512183664): all six existing ephemeral private targets and the new MediaItem producer target were generated from the pinned signed XAPK. The run then failed before javac because Gradle saw different `ANDROID_HOME` and `ANDROID_SDK_ROOT` values.

Both workflows were corrected to use the single SDK root exported by `setup-android`:

- Source compile-only workflow commit: `494189c9e22f981ab025790795605c413110c3c9`.
- Owner build workflow commit: `3baf627675c065cfcf3c607b5bba631542cdd369`.
- Verification run: [#49513201373](https://github.com/manufact-test/nomusic/actions/runs/49513201373).

The owner build workflow's actual APK job remains SKIPPED. No Java compile PASS, APK, DEX package proof, Redroid install or HONOR 50 runtime proof is claimed until #49513201373 completes.

The generator now resolves the exact signed Yandex MediaItem formal, not the AndroidX framework MediaItem type. This is target identification only; it does not close the independent creator/FileInfo semantic proof.


## 2026-12-15.4 targeted creator / FileInfo semantic audit and runtime join

This section supersedes the earlier "Independent creator/FileInfo semantic proof remains missing" implementation status above. The static audit remains negative; the source now contains a stricter runtime proof condition that must still be observed on HONOR 50.

### Bounded static audit result

Read-only workflow [#49515758750](https://github.com/manufact-test/nomusic/actions/runs/49515758750) completed successfully against the pinned signed original. It confirms the FileInfo `@Query(trackId)` annotation but returns:

- `PUBLISHER_TRACKID_API_ANNOTATIONS_PRESENT_NOT_SOURCE_PROOF`.
- One annotated FileInfo entrypoint declared on an interface; no concrete body in that declaring owner.
- One original caller, zero same-method Track proximity.
- 21 bounded inbound paths to the exact intermediate String field writer.
- A Track-typed parameter exists on a source-creator path, but no same-formal Track-to-query path.
- Branch-aware receiver result: `CFG_ORIGINAL_TRACK_ALIAS_NOT_PROVEN`.
- Direct original API method interception, same original live source and active generation are not statically proven.

No broad DEX scan was repeated. This result is not reinterpreted as static semantic proof.

### Runtime semantic join implemented

The existing signed MediaItem producer call-frame and source-capture chain already carries the exact FileInfo Request MediaItem reference, ownerEpoch and callSequence, and revalidates it against the exact MediaSession metadata/source capture. That witness is now consumed by the semantic gate rather than left unused.

- `PublisherFileInfoRevisionJoin.hasExactMediaItemWitness()` requires the same MediaItem object, no conflict, matching ownerEpoch and a positive producer callSequence.
- `StageBAudioEvidence.publisherFileInfoCandidates()` sets `creatorFileInfoSemanticProven` only if the exact FileInfo request MediaItem is the same item independently linked to the exact creator Track/wrapper/Album/source, the query value equals the creator `tCa(String)` key, and the same current source/MediaSession revision tokens all match.
- `PublisherFileInfoRevisionJoin.evaluate()` independently requires both the semantic flag and exact Request-to-candidate MediaItem identity before returning MATCH.
- Any missing/collected/mismatched/conflicted MediaItem, owner mismatch, zero callSequence, ID mismatch, source/generation/PeriodID mismatch, stale revision, or ambiguous candidate remains fail-closed.

This is a runtime semantic proof condition, not yet a runtime proof observation. The flag is not accepted merely because the source compiles.

### Regression and source verification

- Test-only regression [#49517331330](https://github.com/manufact-test/nomusic/actions/runs/49517331330) — SUCCESS. It includes positive exact MediaItem and negative missing/different/conflicted/wrong-owner/zero-callSequence cases, plus existing revision/source/ambiguity/suspension regressions and source contracts.
- Source compile-only [#49516915117](https://github.com/manufact-test/nomusic/actions/runs/49516915117) — SUCCESS on source checkpoint `7b4d37a3a23fc06133042afe3b44106c7ace2680`. All seven private targets generated from pinned XAPK; `:app:compileDebugJavaWithJavac` BUILD SUCCESSFUL; ephemeral targets/build output removed; no APK or workflow artifacts.
- Owner validation [#49517330976](https://github.com/manufact-test/nomusic/actions/runs/49517330976) — SUCCESS; `build-and-deliver` SKIPPED.
- Last source/test checkpoint: `fbe56332c0bd2ecb911c1c061336552b809be5f7`; subsequent commits are documentation-only. Fetch the live branch HEAD before continuing.

### Decision

Source compile and host regressions are green. The static audit did not establish a direct source-level same-Track path; the new runtime semantic join requires an exact same-object/current-revision witness. It still needs a positive owner runtime observation on HONOR 50 after separate explicit permission for one combined APK.

No APK was built, signed, exported, installed or uploaded. No account state was changed. A1-405 remains **NOT ACCEPTED** until the exact runtime join and the full owner device acceptance matrix pass.


## 2026-12-15.5 owner-approved combined A1-405 build and Redroid validation

The owner clarified that the next A1-405 APK is the single main combined build for the only HONOR 50, not a separate throwaway diagnostic build, and explicitly approved it in chat. That approval was used to run the existing owner workflow exactly once.

[Actions #49520320141](https://github.com/manufact-test/nomusic/actions/runs/49520320141) — **SUCCESS**:
- All seven private targets generated from the pinned publisher-signed original.
- Current Android module assembled successfully.
- `PublisherFileInfoRevisionJoinTest` passed inside the owner build job, including exact same MediaItem positive join and missing/different/conflicted/wrong-owner/zero-callSequence negative cases.
- Current-song and Account / Passport regression gates passed.
- Exactly one combined APK was packaged and owner-signed.
- Exact APK installed and launched on a clean Redroid Android 13 ARM64 guest; startup gate passed.
- Temporary Redroid guest wiped.
- Provenance and one-artifact verification passed; artifact uploaded.
- No GitHub Release/Draft Release, no owner phone install, no account changes.

Build provenance:
- Source/build commit: `6ce14798dfedf161b80528299efcfa6948f101f0`.
- Artifact: `celikom-a1-405-honor50-apk`, ID `16870110245`.
- APK filename: `CELIKOM-A1-405-HONOR50-20261214.apk`.
- Package: `pro.celikom.yandex.nativeclonelab`.
- VersionCode: `24025542`; install mode: `UPDATE_EXISTING`.
- Size: `72,003,564` bytes.
- APK SHA-256: `fa795953739e27ea91c515e19ff1cb6fd880e4f549260d2280dd844a44fdfabe`.
- Persistent owner signer SHA-256: `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- Redroid verdict: `REDROID_ANDROID13_STARTUP_PASS_ACCOUNT_PROMPT_NOT_TESTED`.

The exact APK and owner-test README are in the single Actions artifact. The README instructs `UPDATE_EXISTING` only and explicitly forbids uninstall, clear data/cache, logout, Android account changes, or accepting any system Account / Passport prompt.

**Current decision:** source/runtime semantic gate compiles and its logic tests pass; the APK is ready for owner testing. The semantic join has not yet been positively observed on the owner's HONOR 50. Redroid did not have an owner account, so Account / Passport prompt behavior remains untested there. A1-405 remains **NOT ACCEPTED** until the owner returns the HONOR 50 diagnostic TXT and confirms the device acceptance matrix.


---

## 2026-12-15.6 — owner runtime falsifies the synchronous producer-frame assumption

The latest owner TXT shows five exact FileInfo requests, each with FILEINFO_MEDIAITEM_FRAME=NO_EXACT_CALL_FRAME. This is not a failure of hook registration: MEDIAITEM_SESSION_PRODUCER reports OBSERVER_READY. It is a failure of identity propagation at the time the later FileInfo request is captured.

The source stores MediaItemProducerCallFrame in ThreadLocal<ArrayDeque<...>> only while the signed producer method executes chain.proceed(); finally removes the frame. rememberFileInfoRequestTrackId() later reads currentMediaItemProducerCallFrame(). That design only works if FileInfo invocation occurs synchronously within the producer method on the same thread. The actual runtime does not satisfy this assumption for the five observed captures.

The same ThreadLocal is read in the MediaSession.setMetadata() hook. The next source pass must independently prove that sourceJoinCapture is present at the actual metadata setter and linked to the selected current revision. Hook registration/OBSERVER_READY is not proof of successful capture.

**Required correction:** trace the exact pinned signed-original producer and async handoff. Propagate only the exact MediaItem object and producer sequence through a proven original source-level edge, with bounded weak identity state, ownerEpoch and current source/PeriodID/revision revalidation. No time, title, artist, queue, numeric ID or callback-order fallback. If the causal edge cannot be proven, return UNAVAILABLE.

## 2026-12-15.7 — exact FileInfo response association also fails

The same owner TXT records five parseResponse hook attempts as NO_MATCHING_METHOD and export summary AUDIO_FCK_PARSE_RESPONSE_HOOK=NOT_REGISTERED. Ten response observations are REQUEST_TRACKID_UNSEEN / RESPONSE_NOT_ELIGIBLE. The existing code stores a weak exact Call reference, but runtime parseResponse target discovery fails to identify the actual concrete method. As a result, the Request cannot be attached to the Response.

The next pass must inspect the actual concrete Call/delegate/classloader and use a verified exact response boundary. Do not correlate by URL, track ID, time, order or response text. Add exact Request→Call→Response tests including method-not-found and conflict cases.

## 2026-12-15.8 — test gap and product impact

PublisherFileInfoRevisionJoinTest manually attaches a known MediaItem witness to a synthetic Request. This verifies the join predicate when evidence is already present, but not the real asynchronous lifecycle that supplies that evidence. Add an integration test that returns from the producer method, clears ThreadLocal, then invokes FileInfo later and/or from another executor. It must prove the new exact handoff or fail closed.

The owner reports all songs failing recognition and loss of audio replacement. The diagnostic records 8 ORIGINAL_NON_OF6_RETURN events and DEFERRED_CURRENT_SETTER_OR_PROOF_MISSING. It also contains some APPROVED/signed-grant/audio-range counters; therefore do not diagnose the backend as universally dead. Separate the identity failure, response-link failure and Stage B current-source failure.

A1-405 remains **NOT ACCEPTED**. Current owner APK #49520320141 is a runtime regression despite successful build and Redroid startup. Preserve frozen audio and Account / Passport P0. A new APK requires both exact identity chains fixed, Stage B replacement verified, full regression PASS and new explicit owner approval.