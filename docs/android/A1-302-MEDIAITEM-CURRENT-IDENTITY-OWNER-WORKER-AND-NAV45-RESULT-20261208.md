# A1-302 — exact current MediaItem join, owner-file worker outcome and bounded publisher metadata result

Date: 2026-12-08. Repository: `manufact-test/nomusic`.
Branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`.
Code HEAD verified before this documentation checkpoint: `850468b2dfef1ba14b12e45df1b2ba4074c9460c`.
This is a direct continuation of A1-300/A1-301, under A1-299 and the unchanged A1-204 plan.

## 1. What changed after A1-301

### Exact Child Of6 → current Timeline/Source MediaItem identity

The live #120 mode-0 Child-return path remains connected through `Native120LiveChildFactory120.prepare(...)` as described in A1-301. This checkpoint tightens the identity gate used by its `Selected` provider and file worker:

- `NativeRendererStreamEvidence.exactCurrentOriginalMediaItemForPeriod(...)` / `exactCurrentOriginalMediaItemStatus(...)` now require the exact original Source setter tuple from `exactOriginalSetterGenerationAtMode0`, including immutable generation.
- The check joins the exact original Period and same live SLOT_B holder with PlaybackInfo/holder PeriodID (UID plus both integer components), resolves the current Timeline Period → Window → MediaItem, and requires reference identity with BOTH the expected Child Of6 and the original Source's MediaItem.
- It re-resolves the Timeline Period/Window after the first read and rechecks setter, engine, holder, Timeline and PeriodID identity. A Next or Timeline mutation during observation fails closed with a finite internal reason.
- `Native120LiveChildFactory120.DeferredBinding` now retains the exact Child MediaItem. Both `Selected` evaluation and the owner-file worker re-run the current MediaItem identity gate; stale source, queue, period, generation or different item cannot inherit the binding.
- The same invocation-scoped `OriginalChildCallProof` must identify the exact `derivedOf6` passed to the live Child hook (`signedProof.item == derivedOf6`), with its descriptor and original setter tuple/generation. The static regression guards this exact edge.
- If the exact returned Child and installed Factory cannot be proven, the live hook returns the original Child. The original callback still runs exactly once.

Relevant code commits include `d0d51291` (current MediaItem gate), `251a7215` (Timeline re-read), `a51e3111` (immutable setter tuple), `445f153e` (same-call proof item identity) and `850468b2` (static proof identity regression).

### Owner-approved file worker: status and reachability

The existing `NativeOwnerControlPlane.requestForCertifiedSource(...)` network executor now calls the existing `ExitCallsiteWitness.materializeNative120OwnerApprovedFile(...)` bridge. The worker path:

- requires the exact original Track/Album/Source setter generation and an acceptable signed grant (TrackId, AlbumId, editionId, original duration, grant version, approved/entitled flags, expiry and MP3 MIME);
- independently requires the current authenticated owner session ID; a missing/ambiguous session is a fail-closed result;
- resolves exactly one live deferred Child/Factory binding and checks `LiveSelection.current()`, original Track/Album/Child/Factory refs, generation, publisher IDs and the same current MediaItem before first-open;
- waits only on the network worker for a short bounded window; it never downloads from the Child/Factory/DataSource/read/decoder callback;
- uses the existing `Native120OwnerApprovedFileStore.download(...)` and returns finite internal statuses such as `SEALED_MP3_READY`, `CURRENT_OWNER_SESSION_ID_MISSING`, `FIRST_OPEN_BEAT_FILE_READY`, `NEXT_OR_SOURCE_GENERATION_CHANGED` or `FILE_STORE_REJECTED_OR_CANCELLED`. A status is not itself proof that the worker ran or that a file was sealed.

**Post-check correction — SEALED_MP3_READY guard now implemented:** after this A1-302 checkpoint, commit `8caf1e7139c57a981d3f4aaa94e261439576f37b` added `if(!sealedFileReady)return;` before `bridge.offerAuthenticatedApprovedAudio(...)` in `NativeOwnerControlPlane.requestForCertifiedSource(...)`. The static regression `test_a1_live_mode0_deferred_hook.py::test_sealed_mp3_ready_is_hard_precondition_before_offer` asserts the materialize → reject-on-false → offer ordering and passed in CI [#48024762380](https://github.com/manufact-test/nomusic/actions/runs/48024762380). The store still requires complete length, SHA-256, atomic move and read-only sealing. This closes the code-review item, but does NOT prove a real worker run or a sealed file for the current publisher selection. `SOURCE_FIRST_BATCH_READ_ONLY=true` remains unchanged; do not remove it.

The worker is implemented and connected to the certified-source request path, **but the live production publisher-identity producer is still missing**. In the inspected live hook/owner-control path, no caller was found that supplies an independently publisher-certified original `TrackId + AlbumId + editionId + duration` to `NativeEarlySourceLifecycleBridge.onCertifiedOriginalSourceWithDuration(...)`. Without that receipt, the certified-source requester is not reached with a valid triple, `Selected` remains null and the source-first path must preserve ORIGINAL. No successful worker materialization or sealed MP3 was demonstrated in this checkpoint.

## 2. Bounded signed #120 MediaItem metadata audit

Added private CI-only `a1_private_selected_mediaitem_metadata_identity.py`. It reuses the already pinned publisher-signed 2025 #120 XAPK and its verified 16 signed splits. Scope is deliberately limited to the exact `Of6` definition plus directly held one-hop object types; it checks signed semantic annotations, direct getter candidates, explicit field-name candidates and literal Bundle read/write keys for AlbumId, editionId, duration and TrackId. It exports no raw vendor names, values or media.

Run [#48014691211](https://github.com/manufact-test/nomusic/actions/runs/48014691211) produced:

```text
of6_definition_count=1
of6_instance_field_count=14
of6_field_type_categories={object:7,string:7}
one_hop_type_count=6
one_hop_defined_type_count=6
one_hop_signed_semantic_annotations={}
direct_getter_candidates={}
named_identity_field_candidate_count=0
one_hop_bundle_semantic_key_calls={
  album_id_read:0, album_id_write:0,
  edition_id_read:0, edition_id_write:0,
  duration_read:0, duration_write:0,
  track_id_read:0, track_id_write:0
}
verdict=NO_SEMANTIC_ALBUM_EDITION_DURATION_IN_OF6_OR_ONE_HOP
```

This is a bounded negative result for `Of6` and its six immediate object types only. It does **not** prove that publisher semantics do not exist elsewhere in the original player/request/Track/Album provenance chain. Do not widen this into a general DEX census.

## 3. Verification and exact product status

Workflow [#48014691211](https://github.com/manufact-test/nomusic/actions/runs/48014691211), on code HEAD `850468b2`, completed successfully:

- `jvm-issuer-proxy-contract`: **SUCCESS**. The new static live-hook regression ran 4/4 tests successfully; `NativeRendererStreamEvidenceTest` reported `PASS`, including the exact current MediaItem join fixtures.
- `actual-2025-own-lspatch2-disposable-native-arm13`: **SUCCESS**. The publisher-first/clone-second read-only ARM13 75-second harness completed without uncaught exception/illegal state.
- Its product verdict is explicitly `METRICA_READONLY_NATIVE_MAIN_75S_PASS_NOT_AUDIO`; `stage_a=NO_GO`; `stage_b_current_player_album_edition_attested=false`; `stage_b_registered_hooks_are_not_audio_replacement=true`; `acoustic_product_proven=false`.
- Owner handset was not touched. Owner-phone test instructions and private APK draft/export steps were **skipped** by the gate. No APK artifact was published and no BETA109 was created.

The successful CI validates source/JVM/static/native harness behavior only. It does not demonstrate a live replacement Child on HONOR 50, a sealed local MP3, active selected DataSource bytes, original Renderer/SampleStream consumption or audible alternate music. BETA108/HONOR 50 audible FAIL remains the last owner-device fact: original AAC played, `SOURCE_FIRST=NOT_CONNECTED`, `S08_RENDERER=MISSING`; the earlier 29,379 producer reads were not selected renderer audio.

> **Latest follow-up:** see [A1-303](A1-303-ISSUER-PRODUCER-BOUNDARY-COMPETITOR-RESULT-AND-SEALED-FILE-GATE-20261208.md) for the competitor-led issuer-producer boundary, exact request-context/Track-Album/FileInfo duration audit results, and CI #48024762380. It supersedes the stale guard-review paragraph above and records that the SEALED_MP3_READY admission precondition is now present and tested.

## 4. One next bounded task

Find and wire the **real publisher-origin producer** for `onCertifiedOriginalSourceWithDuration` using independently proven original TrackId, semantic AlbumId, editionId and original duration on the exact same original Track/Album/Source/generation. Start from the already inspected #120 original Track/Album setter, source and request provenance; ask one precise question per pass. Do not infer fields from title, URI, server grant, local queue, Child/Of6 layout or ChromaSync. The NAV45 result narrows the search: the values are not semantically exposed on Of6 or its immediate object graph.

Once the producer exists, prove in order:
1. the original publisher receipt is minted before original Period prepare is sealed and matches the exact source generation;
2. `certifiedCurrentQueueAtFirstOpen` returns the same current PeriodID/SLOT_B and the exact Child Of6 == Timeline MediaItem == Source MediaItem;
3. the current authenticated owner worker obtains exactly one live selection before first-open and produces a sealed MP3 through `Native120OwnerApprovedFileStore`;
4. the installed class-backed Factory reaches its DataSource and local audio bytes, with original DataSpec/range/listener/seek/EOF/close behavior and full ORIGINAL fallback on missing/late issuer/file or Next;
5. the same current Period/SampleStream reaches the original Renderer/decoder and the owner confirms the alternate track is audible.

Apply A1-299's defect loop: ChromaSync remains the permanent technical reference; compare only the corresponding queue/file or source-identity role for a concrete systemic blocker. ChromaSync cannot supply publisher-semantic Yandex AlbumId/editionId. No broad scans, no more than 1–2 own-only attempts, no diagnostic APK.

## 5. Hard constraints

- One original Yandex #120/HOST0 player; existing class-backed Child → Factory → DataSource path only.
- Keep `SOURCE_FIRST_BATCH_READ_ONLY=true`; no alternate admission while publisher receipt, sealed file and active original renderer chain are unproven.
- Preserve owner signer and `UPDATE_EXISTING`.
- No PCM/AudioTrack, second player, second decoder, signature changes, auth/DRM/Play Protect bypass, uninstall or data wipe.
- No BETA109, no owner APK, no publication and no listening request until the actual live Factory/file/renderer chain is proven.
- Do not touch Windows, `main`, backend, payment or Chrome Store.

**Current verdict: LIVE_MODE0_FACTORY_RETURN_SOURCE_WIRED; EXACT_CURRENT_MEDIAITEM_IDENTITY_GATED; OWNER_WORKER_PATH_CODED_BUT_NOT_REACHED_WITH_CERTIFIED_ISSUER; NAV45_NO_SEMANTIC_IDS_IN_OF6_OR_ONE_HOP; NATIVE_ARM13_HARNESS_PASS_NOT_AUDIO; PRODUCT NO-GO.**
