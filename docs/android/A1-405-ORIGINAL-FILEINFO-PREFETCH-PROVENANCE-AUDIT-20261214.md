# CELIKOM Android A1-405 — original FileInfo / next-song prefetch provenance audit

Date: 2026-12-14  
Scope: read-only static analysis of the already-authorized publisher-signed Yandex Music 2025.10.4 #120.1gpr input. No CELIKOM runtime, audio route, owner APK, account flow, or device state was changed.

## Repository checkpoints

- Main A1 branch before this audit documentation: `0c40f37cc2decd8bdf1a42f19614f0be728442cf`.
- Last runtime code commit remains: `dc18f1abe78b271b1f92d14fe7b6b73da4435abd`.
- Account / Passport branch remains separate at: `3b191e646089c6a532b149b1ed30c79b60e8f921`.
- Audit workflow: [#49305133013](https://github.com/manufact-test/nomusic/actions/runs/49305133013) — **SUCCESS**.
- The workflow downloaded the exact previously authorized signed XAPK, verified its pinned size/hash and 16 signed splits, then removed the temporary input. It exported no vendor binary and produced no artifact.

## Exact results

### 1. Original FileInfo API boundary

The existing runtime hook identifies the exact original Retrofit `FileInfoApi` proxy and its annotated `trackId` argument. The proxy interception occurs in `InvocationHandler.invoke` before the original handler proceeds.

The signed-original audit found:

- FileInfo and DownloadInfo each expose one annotated `trackId` interface method.
- Both declaring methods are abstract interface methods; no concrete original method body exists at that interface boundary.
- Each API method has one direct caller, but same-method Track proximity is zero.
- The exact intermediate field writer has one match and receives a formal String; its 21 upstream call paths do not prove an unchanged formal Track receiver.
- `same_formal_track_id_field_path_count=0`.
- `direct_original_api_method_interception_proven=false`.
- `direct_proven_current_source_track_album_edition=false`.
- Verdict: `PUBLISHER_TRACKID_API_ANNOTATIONS_PRESENT_NOT_SOURCE_PROOF`.

Therefore the API annotation proves the semantic request parameter, not whether a request belongs to the currently selected song or a queued/prefetched song.

### 2. Ynison queue structure

The signed queue scan found structural labels including `currentPlayableIndex`, `playableList`, `trackInfo`, `trackSourceKey`, `playerQueue`, `playerState`, and `waveQueue`.

However:

- the queue-pair class contains `playableId` and `albumIdOptional`, not a complete Track/Album/Edition/duration receipt;
- the `PLAYABLE_TO_TRACK_INFO` type link count is zero;
- no queue consumer class was shown to call both an existing source role and a MediaItem role;
- all source-role field reads and type links were zero;
- `exact_original_source_generation_binding_proven=false`;
- `current_selected_period_binding_proven=false`;
- `runtime_publisher_receipt_proven=false`;
- verdict: `SIGNED_QUEUE_IDENTITY_INCOMPLETE_OR_NOT_LINKED_TO_SOURCE`.

Queue structure and a current-playable index are not proof that the FileInfo request's Publisher ID belongs to the selected current Track.

### 3. Exact current Timeline Window

The signed Timeline Window audit found one definition and 13 concrete implementations of the exact population method, but:

- no named semantic identity fields;
- no Track ID / Album ID / Edition ID / duration Bundle reads or writes;
- no explicit identity getters;
- zero direct Track-model or Album-model calls in the exact population method and its inspected helpers;
- verdict: `NO_EXPLICIT_SEMANTIC_ID_OR_DURATION_IN_EXACT_TIMELINE_WINDOW_PATH`.

### 4. Track / Album / Edition and FileInfo DTO identity

The remaining signed-original scans also completed successfully:

- no semantic Track ID, Album ID, or Edition ID constructor annotations;
- no current playback generation proof;
- no Track version or Edition semantic field candidate;
- no FileInfo DTO identity annotation candidate;
- no signed publisher receipt tied to the current selected source.

The Album ID callsite scan found annotated API parameters, but its upstream producer paths remained branch-unproven or unrelated object fields; it did not establish the selected current Album. No Edition ID API parameter was found.

### 5. Original playback preparation and DataSpec

The audit confirmed the shape of one original Period prepare contract and the semantic byte-offset field in the original DataSpec. It did **not** establish current Track/Album/Edition identity, observe a live original prepare, or install an alternate/native byte route. These results do not authorize any change to the audio path.

## Decision for A1-405

Keep `rememberFileInfoRequestTrackId()` recording `prefetchProven=false`.

Do not promote a request to the next metadata revision based on:

- `FileInfoApi` method identity or the `trackId` annotation alone;
- queue labels or `currentPlayableIndex` alone;
- callback order, timing, title, artist, or a single pending candidate;
- an unproven Track/Album object-field path.

The existing proxy invocation is the earliest currently proven dynamic boundary where the exact annotated request argument is available. The API interface itself is abstract. The signed-original call graph, queue model, and Timeline Window scans did not provide a safe earlier current/next-song join.

Consequently, no safe runtime change to bind Publisher ID earlier was identified under the current constraints (one MediaSession song source; no new observer, second song source, endpoint, or polling). The upstream Publisher ID availability delay remains unresolved. The neutral identity-wait label and fail-closed CTA guards remain the correct behavior while the exact ID is absent.

## Runtime / release status

- No runtime Java, Node, Python product logic, audio path, or Android package was changed by this audit.
- No branch integration was performed.
- No APK was built or delivered.
- No private Draft Release was created.
- A1-405 remains **NOT ACCEPTED** pending a safe, evidence-backed solution and the required HONOR 50 regressions.

Next work may resume only if new direct callsite evidence becomes available within the existing source, or if the owner explicitly changes the constraints. Until then, preserve the current fail-closed behavior rather than inventing prefetch provenance.
