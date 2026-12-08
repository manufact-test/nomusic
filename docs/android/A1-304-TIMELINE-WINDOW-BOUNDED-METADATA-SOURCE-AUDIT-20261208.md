# A1-304 — exact current Timeline Window bounded metadata-source audit

Date: 2026-12-08. Repository: `manufact-test/nomusic`.
Branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`.
Latest source/test checkpoint: `d2663e693309e675716b5840040e8f0007adc786`.
Signed scan and all final synthetic tests executed on `d2663e693309e675716b5840040e8f0007adc786`.
This is a direct continuation of A1-303 under the mandatory A1-299 competitor-led defect protocol. No product architecture or playback code was changed.

## 1. Why this bounded pass exists

A1-303 closed the ChromaSync comparison for the missing publisher-semantic receipt: ChromaSync has the queue/file-selection role, but `NO_EQUIVALENT_FOUND` for a Yandex publisher-certified AlbumId/editionId/original-duration receipt. It also recorded bounded negative evidence for the known Track/Album duration roles, exact request context and FileInfo/DownloadInfo DTOs.

The next narrow, already evidenced boundary was the original player's current Timeline Window. The live observer already resolves the current PeriodID → Timeline Period → Window → MediaItem. This audit asks only whether the exact signed Window object/population path exposes explicit publisher identity or duration metadata that can be joined to that same current source. It is not a general DEX scan.

## 2. Added private audit

Files:
- `android/native-yandex-hooklab/ci/a1_private_timeline_window_metadata_source.py`
- `android/native-yandex-hooklab/ci/test_a1_private_timeline_window_metadata_source.py`
- `.github/workflows/android-a1-timeline-window-metadata-audit.yml`

Exact target:
- Timeline owner: `Tva`
- Window object: `Tva$d`
- Exact abstract contract: `Tva.final(int, Tva$d, long): Tva$d`
- The audit follows only concrete implementations with the exact same method descriptor on types assignable to `Tva`; 13 concrete implementations were found in the pinned signed build.

The audit is bounded to:
- the exact Window class and its direct superclass;
- Window's declared fields and at most one hop into its directly held object types;
- explicit signed serialization annotations and explicitly named semantic fields;
- exact allowlisted direct getters for AlbumId, editionId, TrackId and duration;
- literal Bundle keys for those semantics, read/write only;
- direct field writes in the exact concrete Window population implementations and their direct Window helper methods;
- direct Track/Album model-call edges from those exact methods.

It does not recursively traverse arbitrary object graphs, infer semantics from numeric types, or treat a Window/MediaItem field as a publisher certificate by itself. The sanitized output contains counts/categories/verdict only; raw obfuscated names, values, identifiers, URLs, media and APK bytes are not exported. The exact already-pinned publisher-signed original XAPK is downloaded only into ephemeral CI storage, checked by its existing size/SHA-256 and 16-split signer gate, then removed.

## 3. Audit corrections

Three narrow corrections were made before relying on the result:

1. The initial combined exact-target-count error hid which target was duplicated/missing. The guard now reports signed DEX count, Window class-definition count and exact abstract-method declaration count separately.
2. Review found that the first getter filter admitted numeric duration types but accidentally excluded String-returning AlbumId/editionId/TrackId getters, despite those names being allowlisted. The filter now accepts the existing publisher ID types plus the explicit duration types. Regression tests cover String identity and numeric duration return types, while rejecting boolean.
3. The exact `Tva.final(...)` declaration is abstract and has no code body. The audit now resolves the concrete override hierarchy and requires the exact full descriptor, rather than looking for a code body on the abstract declaration or accepting a loose signature prefix. Synthetic tests cover assignability and exact descriptor matching.

## 4. Signed result — bounded negative

Dedicated workflow [#48045676686](https://github.com/manufact-test/nomusic/actions/runs/48045676686) completed **SUCCESS** on code SHA `d2663e69`:
- 8 synthetic contract tests: PASS, including exact override descriptor and hierarchy;
- pinned draft release metadata and private signed XAPK download/verification: PASS;
- exact Timeline Window scan: PASS;
- temporary signed research input cleanup: PASS.

Earlier dedicated run [#48045458651](https://github.com/manufact-test/nomusic/actions/runs/48045458651) also passed the signed scan with 7 tests; #48045676686 is the final stricter regression run.

Sanitized scan output:

```json
{
  "timeline_window_definition_count": 1,
  "timeline_window_field_count": 32,
  "timeline_window_field_type_categories": {
    "media_item": 2, "numeric": 8, "object": 6,
    "primitive": 3, "string": 13
  },
  "timeline_window_one_hop_type_count": 1,
  "timeline_window_one_hop_defined_type_count": 1,
  "timeline_window_signed_semantic_annotations": {},
  "timeline_window_named_identity_field_candidate_count": 0,
  "timeline_window_explicit_getter_candidates": {},
  "timeline_window_bundle_semantic_key_calls": {
    "album_id_read": 0, "album_id_write": 0,
    "edition_id_read": 0, "edition_id_write": 0,
    "duration_read": 0, "duration_write": 0,
    "track_id_read": 0, "track_id_write": 0
  },
  "exact_window_populator_declaration_count": 1,
  "exact_window_populator_concrete_implementation_count": 13,
  "exact_window_populator_direct_field_write_semantics": {},
  "exact_window_populator_track_album_method_calls": {
    "album_model": 0, "track_model": 0
  },
  "exact_window_populator_helper_track_album_method_calls": {
    "album_model": 0, "track_model": 0
  },
  "timeline_window_typed_track_album_edge_candidate": false,
  "raw_vendor_names_values_ids_urls_or_media_exported": false,
  "verdict": "NO_EXPLICIT_SEMANTIC_ID_OR_DURATION_IN_EXACT_TIMELINE_WINDOW_PATH"
}
```

**Interpretation:** this closes only the exact `Tva$d` Window + one-hop + exact population-method scope. It found no explicit semantic AlbumId, editionId, TrackId or duration source in that path. The presence of eight numeric fields is not duration evidence. This does not prove that the publisher has no such metadata elsewhere.

The companion existing issuer workflow [#48045677275](https://github.com/manufact-test/nomusic/actions/runs/48045677275) also completed the Timeline Window scan successfully, then failed later in its separate pre-existing synthetic AlbumId CFG test at `test_a1_albumid_cfg_formal_provenance.py:118` (`direct_diag["origin_categories"]` assertion). The same isolated failure appeared in [#48045460560](https://github.com/manufact-test/nomusic/actions/runs/48045460560). Keep that unrelated regression distinct from the successful Timeline audit.

## 5. Product state — unchanged

This is source research only:
- no APK or runtime playback code changed;
- no owner handset test was run;
- no BETA109 was created or exported;
- `SOURCE_FIRST_BATCH_READ_ONLY=true` remains unchanged;
- the valid publisher receipt producer is still missing;
- no actual sealed owner MP3, selected DataSource bytes, original Renderer consumption or audible replacement has been demonstrated.

Last owner-device fact remains BETA108 / HONOR 50 audible FAIL: original track played, `SOURCE_FIRST=NOT_CONNECTED`, `S08_RENDERER=MISSING`. Do not ask for another listening test yet.

## 6. Next action

1. The exact Window path is closed as a bounded negative result. Do not repeat this scan, broaden it into a general DEX census, or infer semantics from arbitrary numeric/object fields.
2. A1-297 and A1-303 have not established any concrete original publisher API/callsite that provides the missing semantic AlbumId + editionId + original duration for the exact same Track/Album/Source/setter generation. Do not continue adjacent-object scans or invent a source. Resume only if genuinely new original publisher source evidence appears; a candidate is not a receipt.
3. A1-299's ChromaSync publisher-receipt comparison is already closed as `NO_EQUIVALENT_FOUND`; do not repeat it. Preserve ORIGINAL fallback and product NO-GO until new evidence exists.

## 7. Required invariants

- One original Yandex #120/HOST0 player and the existing class-backed Child → Factory → DataSource path.
- Preserve owner signer and `UPDATE_EXISTING`.
- Keep `SOURCE_FIRST_BATCH_READ_ONLY=true` until the real publisher receipt, sealed current-selection file and selected original Renderer chain are proven.
- No second player/decoder, PCM/AudioTrack, auth/DRM/signature/Play Protect bypass, uninstall or data wipe.
- No BETA109, owner APK, listening request or public release until the complete live chain is proven.
- Do not touch Windows, `main`, backend, payment or Chrome Store.

**Final verdict:** `TIMELINE_WINDOW_SCOPE_CLOSED_NEGATIVE`; all 8 synthetic tests and the signed audit passed on `d2663e69`. No original publisher receipt producer is established. Product remains NO-GO / ORIGINAL fallback; no APK, BETA109 or owner listening request.

## 8. Follow-up A1-305 — bounded signed queue metadata candidate audit

After the Timeline Window negative, one concrete schema candidate was checked without using the remote Ynison service, OAuth, a new permission, or a live device: exact whitelisted queue identity labels in all six DEX files of the same pinned publisher-signed #120 XAPK. The scan exports only aggregate counts and checks whether those candidate fields are directly read or type-linked by the already-known original Track/Album/Source/Child/Factory source roles.

Files:
- `android/native-yandex-hooklab/ci/a1_private_signed_ynison_queue_metadata.py`
- `android/native-yandex-hooklab/ci/test_a1_private_signed_ynison_queue_metadata.py`
- the existing signed issuer workflow runs the test and audit against the exact pinned XAPK.

CI [#48053967456](https://github.com/manufact-test/nomusic/actions/runs/48053967456) — **SUCCESS** on audit code SHA `9a7ebb729511de035063a594bf2fb8e91dfdfea2`. The scanner was complete: six DEX, zero skipped large classes, zero malformed source methods.

Sanitized result:
- 190 classes contain at least one allowlisted identity-label candidate;
- exactly one class contains the `playableId + albumIdOptional` pair;
- a `durationMs` field candidate exists somewhere in the signed DEX set;
- **no `editionId` / `edition_id` field candidate exists**;
- zero classes contain the complete `trackId + albumId + editionId + durationMs` set;
- zero classes contain `playableId + albumIdOptional + editionId + durationMs`;
- zero direct candidate-field reads and zero candidate-type links from every already-known Track creator/continuation/flow/model, player source setter, descriptor builder/continuation, MediaSource, Child Factory or Child item role;
- no exact current Source generation or selected Period binding was established.

Verdict: `SIGNED_QUEUE_IDENTITY_INCOMPLETE_OR_NOT_LINKED_TO_SOURCE`.

**Interpretation:** the single queue metadata pair and the separate duration candidate are not a publisher receipt. The queue pair is not read or type-linked by the existing source roles, there is no editionId, and no same-generation Source binding exists. Do not feed these values to `onCertifiedOriginalSourceWithDuration`, do not add a queue hook, and do not treat this as a route to audio admission. The audit did not contact Ynison or use OAuth; the user's prior exclusion of live Ynison remains in force.

This closes that specific signed queue-label candidate. Combined with A1-297, A1-303 and the exact Window audit above, there is still no evidenced production publisher producer. Product state is unchanged: `SOURCE_FIRST_BATCH_READ_ONLY=true`, ORIGINAL fallback, no BETA109, no owner APK, no audio code change.

## 9. A1-305 follow-up — exact queue-pair parent/caller and versionId closure

The first A1-305 pass found one signed class carrying the explicit `playableId + albumIdOptional` field pair. Two further strictly bounded checks were run against that exact class and its direct references; no general DEX expansion was made.

### Exact pair, one-hop, parent and direct callers

CI [#48058747542](https://github.com/manufact-test/nomusic/actions/runs/48058747542) — **SUCCESS** on scanner SHA `04ffecee3215bd808c6fd9588a3f7efa6f48f892`.

Sanitized result:
- the pair class has 7 object, 13 primitive and 3 String fields;
- its two directly held defined object types contain no whitelisted identity labels;
- exactly one class has a field typed as the pair class; that parent contains only the same `playableId + albumIdOptional` semantic labels, no `trackId`, `albumId`, `editionId`, `durationMs` or `versionId`;
- the parent has no field-type or method-signature link to any already-known original Track/Album/Source/Child/Factory role and no callsite into those roles;
- the pair's 7 direct caller classes contain no additional identity labels beyond the same pair; no source-role field/signature/callsite links and no Media3 `MediaItem` / `MediaMetadata` field, signature or callsite links were found;
- zero scan anomalies; no raw vendor names or values were exported.

This is not a current Timeline MediaItem mapping and not a publisher receipt. The pair is not source-generation-bound.

### Explicit versionId candidate check

CI [#48059540737](https://github.com/manufact-test/nomusic/actions/runs/48059540737) — **SUCCESS** on scanner SHA `01ff79747eac95a9e4f11a991641e6766c9eabe5`.

The signed DEX string pool contains the token `versionId`, but there are **zero classes with a field/serialization candidate named `versionId`**, zero `versionId + durationMs` classes, zero `trackId + albumId + versionId + durationMs` classes, and zero `playableId + albumIdOptional + versionId + durationMs` classes. All known original Track/Album/Source/Child/Factory roles have zero reads of a `versionId` field and zero method-signature links to a `versionId` class.

Therefore `versionId` is not an evidenced substitute for the missing `editionId` in this signed build.

### Final A1-305 result

The signed queue-pair candidate is closed:
`SIGNED_QUEUE_IDENTITY_INCOMPLETE_OR_NOT_LINKED_TO_SOURCE`.

Combined with A1-297, A1-303 and the exact Window audit in A1-304, this still provides no concrete production producer for publisher-semantic AlbumId + editionId + original duration on the exact current original Track/Album/Source/setter generation. Do not connect this queue pair, the unrelated duration candidate, or the bare `versionId` string-pool token to the receipt bridge.

No live Ynison request, OAuth, new token, permission change, APK build, owner-device run or playback modification was performed; none was required for this bounded static audit. Product remains ORIGINAL fallback / NO-GO, with `SOURCE_FIRST_BATCH_READ_ONLY=true`.
