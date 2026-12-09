# A1-303 — publisher producer boundary, competitor comparison and sealed-file admission gate

> **ARCHIVE ONLY — NOT A CURRENT BETA112 EXECUTION INSTRUCTION (2026-12-09):** The owner has already approved implementation and testing of the complete F_ckCensor-style FileInfo Response + marker-key Cipher behavior in CELIKOM. Earlier instructions in this file that prohibited FileInfo/DTO/URL replacement, Cipher pass-through, owner APK export, or required the old Child → Factory → DataSource / publisher-semantic receipt route are superseded for BETA112. Any old “stop”, “do not implement”, “no APK”, or “request another approval” instruction below describes a previous stage and is not a current blocker. This file is retained for historical evidence only. Current execution status and remaining work are defined by `docs/android/NEXT-CHAT.md`, `docs/android/A1-315-BETA112-FCK-FILEINFO-CIPHER-REQUEST-SCOPED-TRIAL-20261209.md`, and `docs/android/A1-299-COMPETITOR-LED-DEFECT-CLOSURE-PROTOCOL-20261207.md`. The agreed implementation is independent reproduction of behavior; GPL source, binaries, obfuscated identifiers and signing material are not copied.

> Scope note: the NO_EQUIVALENT publisher-semantic receipt result below applies only to the earlier source-first Child/Factory/DataSource route. It is not a blocker or prerequisite for the approved BETA112 FileInfo/Cipher route.

Date: 2026-12-08. Repository: `manufact-test/nomusic`.
Branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`.
Starting handoff HEAD: `8185a1f6f27d3a2e9b992c7bc1c5308e2f83702c`.
Current branch HEAD at this checkpoint: `05bfc7df3d4e24bf0d052ec6676ff80952cad4cc`.

## 1. Competitor-led comparison result

Followed A1-299 against the concrete remaining blocker: the missing production producer for `NativeEarlySourceLifecycleBridge.onCertifiedOriginalSourceWithDuration(...)`.

The retained ChromaSync Clone 3.0.1 crosswalk (A1-248 and A1-CHROMASYNC crosswalk) proves its relevant queue/file mechanism:

- exact current playable/Chain argument and pending queue/weak-object context;
- source-key lookup to the associated local file and duration record;
- mode-0 construction and return of a Child with a replacement Factory;
- Factory Proxy → DataSource Proxy → local-file reader.

This is the equivalent for current-object/file selection. CELIKOM's live #120 Child-return/Factory path, exact current MediaItem/PeriodID/SLOT_B join, and worker-backed owner file store already implement the corresponding roles with stricter original-source and generation checks.

**NO_EQUIVALENT_FOUND for the missing publisher-semantic receipt.** ChromaSync's local queue/file registry does not certify Yandex publisher TrackId, semantic AlbumId, editionId or original duration. It cannot be used to mint the receipt. No competitor binary, obfuscated class, signer or bypass configuration was copied.

## 2. Bounded original-publisher evidence

The following exact, already-known paths were checked; this is not a general DEX census:

- The original FileInfo/DownloadInfo Retrofit proxy contract observes the publisher-annotated `trackId`. `NativeEarlySourceLifecycleBridge.onSourceBoundPublisherFileInfo(...)` explicitly requires the same original Track/Album/Source plus publisher TrackId, AlbumId and editionId; the Bridge comment records that the current FileInfo/DownloadInfo API only annotates trackId and that the method has no production caller until the other two values are proven.
- The known original Track/Album models and their exact source-role callsites (Track creator/Flow/model, Track continuation, player source setter, MediaSource, Child item/Factory, descriptor builder/continuation) produced no explicit duration field, signed semantic annotation, named getter, direct duration getter or duration read/call.
- The exact signed `qX8$d` source-request context and its `download2.o.for(...)` builder produced no explicit TrackId/AlbumId/editionId/duration semantic field, annotation, getter, Bundle key or Track/Album method path.
- The exact signed FileInfo/DownloadInfo response DTO set (GetFileInfoDto, FileInfoDto, DownloadInfoDto and the verified auxiliary response DTO) produced no explicit duration field, annotation, constructor parameter annotation, named getter or direct duration getter.

Private signed CI run [#48024762380](https://github.com/manufact-test/nomusic/actions/runs/48024762380) completed SUCCESS on functional audit SHA `7d84a91e6574f4d91d0c0d644caab993e434dfa4` (the current `05bfc7d` follow-up only pins/comments the exact auxiliary DTO in the bounded audit). Its sanitized outputs were:

- `NO_EXPLICIT_SEMANTIC_PRODUCER_IN_EXACT_REQUEST_CONTEXT`;
- `NO_EXPLICIT_DURATION_PRODUCER_IN_ORIGINAL_TRACK_ALBUM_MODELS`;
- `NO_EXPLICIT_DURATION_PRODUCER_IN_FILEINFO_DOWNLOADINFO_DTOS`.

These are bounded negative results for the named classes/callsites only. They do **not** prove that no publisher metadata exists elsewhere. Do not widen them into a general DEX sweep or reinterpret an arbitrary numeric field as duration.

## 3. SEALED_MP3_READY admission guard — resolved

The A1-302 review item said the result of `materializeNative120OwnerApprovedFile(...)` was not yet used as an admission precondition. That item is now resolved in source:

- Commit `8caf1e7139c57a981d3f4aaa94e261439576f37b` adds `if(!sealedFileReady)return;` before `bridge.offerAuthenticatedApprovedAudio(...)`.
- `ExitCallsiteWitness.materializeNative120OwnerApprovedFile(...)` returns true only for the exact `SEALED_MP3_READY` status.
- `test_a1_live_mode0_deferred_hook.py::test_sealed_mp3_ready_is_hard_precondition_before_offer` asserts materialization → rejection-on-false → offer ordering and rejects an offer inside the failed-materialization branch.
- CI #48024762380 ran this exact regression: **PASS**.

The independent store still verifies complete length, SHA-256, atomic move and read-only sealing. `SOURCE_FIRST_BATCH_READ_ONLY=true` remains unchanged, and `NativeEarlySourceLifecycleBridge.offerAuthenticatedApprovedAudio(...)` still rejects while that guard is active. This guard check is not an audio admission or proof of a real sealed file.

## 4. CI and product status

Run [#48024762380](https://github.com/manufact-test/nomusic/actions/runs/48024762380):

- JVM job SUCCESS; the sealed-file ordering regression passed.
- Native Android 13 ARM job SUCCESS; the exact product verdict remains `METRICA_READONLY_NATIVE_MAIN_75S_PASS_NOT_AUDIO`.
- `stage_b_current_player_album_edition_attested=false`.
- `acoustic_product_proven=false`.
- Owner handset untouched; no APK issued; no BETA109 created.

The live Child/Factory and exact current MediaItem identity gates remain source-wired. No valid full publisher receipt, actual sealed owner MP3 for the current selection, selected DataSource bytes or original Renderer consumption has been demonstrated. BETA108/HONOR 50 audible FAIL remains the last owner-device result.

## 5. Next bounded action

Do not repeat the ChromaSync queue/file comparison, the Of6/one-hop audit, the exact request-context audit, or the Track/Album/FileInfo duration audits.

The remaining gate is a real publisher-origin AlbumId + editionId producer, plus independently sourced original duration, bound to the exact same original Track/Album/Source/setter generation and the existing publisher TrackId. A new attempt is justified only by a concrete original publisher API/callsite that can provide those values for that exact source; do not promote a prefetch, constructor key, title, URI, local queue record, grant response or arbitrary numeric field.

If no such source is evidenced, preserve ORIGINAL and record the precise no-go. Do not remove `SOURCE_FIRST_BATCH_READ_ONLY=true`, do not create BETA109, do not build/export an owner APK, and do not touch Windows, `main`, backend, payment or Chrome Store.


## 6. Follow-up after A1-303 — exact Timeline Window scope (A1-304)

A1-304 extends the bounded publisher-provenance search to the exact current Timeline Window object and its concrete population overrides. The final strict signed #120 audit completed successfully in [CI #48045676686](https://github.com/manufact-test/nomusic/actions/runs/48045676686) on code SHA `d2663e69` and returned:

- one exact `Tva$d` Window definition, 32 fields and one directly held object type;
- one abstract `Tva.final(int, Tva$d, long): Tva$d` contract and 13 concrete implementations with the exact descriptor;
- zero explicit signed semantic annotations, named identity candidates, direct semantic getters or semantic Bundle-key reads/writes;
- zero direct Track/Album model-call edges from the exact population implementations/helpers;
- verdict: `NO_EXPLICIT_SEMANTIC_ID_OR_DURATION_IN_EXACT_TIMELINE_WINDOW_PATH`.

All 8 synthetic contract tests, exact signed XAPK verification, scan and cleanup passed. The companion existing issuer CFG workflow [#48045677275](https://github.com/manufact-test/nomusic/actions/runs/48045677275) ran the Window scan successfully and then failed in the separate pre-existing synthetic AlbumId CFG assertion at line 118; this is unrelated to the successful isolated Window audit.

This closes only the exact Window + one-hop + exact population-method scope. Combined with A1-297 and A1-303, no concrete, already-evidenced original publisher source remains for the required semantic AlbumId + editionId + original duration receipt. Do not start another adjacent-object or general DEX scan. Preserve ORIGINAL fallback until genuinely new original publisher source evidence appears. See `A1-304-TIMELINE-WINDOW-BOUNDED-METADATA-SOURCE-AUDIT-20261208.md` for the sanitized result and final stop condition.

## 7. Follow-up A1-305 — signed queue metadata candidate closed

The bounded signed queue metadata audit recorded in A1-304 section 8 completed in [CI #48053967456](https://github.com/manufact-test/nomusic/actions/runs/48053967456) — SUCCESS. Across the six exact signed DEX files it found one class with a `playableId + albumIdOptional` pair and a separate `durationMs` candidate, but **no editionId candidate**, no complete identity tuple, and zero direct field reads/type links from the existing original Track/Album/Source/Child/Factory roles. No current Source generation or selected Period binding was established.

This does not create a new publisher source path. Do not use the queue pair or the unbound duration candidate as a receipt. The scan was static only; no live Ynison request, OAuth, extra permission, APK, or playback change was used. The existing stop condition remains: preserve ORIGINAL fallback and `SOURCE_FIRST_BATCH_READ_ONLY=true`; resume only if concrete original publisher source evidence for the full receipt appears.

## 8. A1-305 final queue-pair and versionId follow-up

The exact signed queue metadata candidate discovered after A1-304 has now been traced one hop through its defined field types, sole incoming field owner, and all direct callers.

- [CI #48058747542](https://github.com/manufact-test/nomusic/actions/runs/48058747542) — SUCCESS. The single `playableId + albumIdOptional` class and its only parent have no TrackId/AlbumId/editionId/durationMs/versionId tuple. Seven direct caller classes have no source-role links and no Media3 MediaItem/MediaMetadata link.
- [CI #48059540737](https://github.com/manufact-test/nomusic/actions/runs/48059540737) — SUCCESS. The signed DEX string pool contains `versionId`, but zero classes contain a `versionId` field/serialization candidate; zero complete track/album/version/duration or playable/album/version/duration classes exist; all known original source roles have zero versionId reads/type links.

This closes the queue-pair candidate and the only whitelisted versionId alternative in this exact signed build. Do not map `playableId` to TrackId, `albumIdOptional` to a current-source AlbumId, or the bare `versionId` string-pool token to editionId. None is bound to the exact current MediaItem/SLOT_B/source setter generation.

No playback code changed; no live Ynison request, OAuth, token, new permission, APK or owner-device run was used. Keep ORIGINAL fallback and `SOURCE_FIRST_BATCH_READ_ONLY=true`.
