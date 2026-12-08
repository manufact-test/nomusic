# A1-308 — exact MediaPlayer Uri producer audit: bounded negative

Date: 2026-12-08. Repository: \`manufact-test/nomusic\`.
Branch: \`experiment/android-a1-metrica-init-state-observer-arm13-20261112\`.
Code/test checkpoint: \`86bfacc3d2f1cdf658a1a96501186a8f34b85f53\`.
Final isolated signed workflow: [#48112461265](https://github.com/manufact-test/nomusic/actions/runs/48112461265) — **SUCCESS**.

This is the narrowly scoped continuation explicitly permitted by A1-307. It follows only the invoke-return-object supplying the Uri argument to the one exact signed-2025 \`MediaPlayer.setDataSource(Context, Uri)\` callsite. It does not broaden into other MediaPlayer/MediaExtractor paths, a recursive call graph, or a general DEX investigation.

## 1. Implementation and safety boundary

Updated only:
- \`android/native-yandex-hooklab/ci/a1_private_2025_audio_entrypoints.py\`
- \`android/native-yandex-hooklab/ci/test_a1_private_2025_audio_entrypoints.py\`

The audit:
- resolves the exact invoke immediately producing the setter's Uri argument, following only straight-line move-object aliases and check-cast;
- fails closed across branches, unrelated writes or unresolved result origins;
- resolves the exact referenced method signature and its single signed-Dex body;
- reports only return/parameter type categories, direct Track/Album call/field counts and allowlisted semantic identifier categories;
- inspects only the known direct caller containing that producer invoke, and only when producer-body evidence is insufficient;
- does not scan additional incoming callers or recursively follow any method;
- keeps all private method/class names, raw descriptors, literal strings and raw argument values inside ephemeral CI.

No playback code, Child → Factory → DataSource architecture, permissions, authorization, DRM, owner APK, user device or product state was changed.

## 2. Exact producer result

The exact producer method reference was resolved and exactly one body definition was found.

Sanitized signature result:

~~~json
{
  "exact_source_setter_callsite_count": 1,
  "uri_producer_return_type_category": "OTHER_OBJECT",
  "uri_producer_formal_parameter_type_categories": {
    "OTHER_OBJECT": 2
  },
  "uri_producer_definition_count": 1,
  "uri_producer_body_inspected": true
}
~~~

The method is therefore **not declared to return Android Uri**; its declared return category is generic object. Its two formal parameters are both generic object categories. The returned object is the exact value flowing into the Uri argument slot of the MediaPlayer setter.

Direct body inspection:

| Evidence | Result |
|---|---:|
| Direct original Track model calls | 0 |
| Direct original Album model calls | 0 |
| Track/Album field references | 0 |
| Allowlisted semantic identifier candidates | 0 |

No TrackId, AlbumId, editionId, original duration or equivalent explicit semantic identity candidate was found in the producer body.

## 3. One permitted incoming caller edge

Because the producer body did not expose a Track/Album semantic source, the audit inspected the one known direct incoming caller: the exact method containing the producer invoke whose result reaches the MediaPlayer Uri slot.

Sanitized result:

~~~json
{
  "known_direct_incoming_caller_body_inspected": true,
  "known_direct_incoming_caller_formal_parameter_type_categories": {
    "OTHER_OBJECT": 1
  },
  "known_direct_incoming_caller_direct_track_model_calls": 0,
  "known_direct_incoming_caller_direct_album_model_calls": 0,
  "known_direct_incoming_caller_direct_track_album_field_references": 0,
  "known_direct_incoming_caller_semantic_identifier_candidate_categories": {},
  "producer_actual_argument_expected_type_categories": {
    "OTHER_OBJECT": 2
  },
  "producer_actual_argument_origin_categories": {
    "FLOW_BOUNDARY_UNRESOLVED": 1,
    "NEW_OTHER_OBJECT": 1
  },
  "additional_incoming_callers_scanned": false
}
~~~

The caller body contains no direct Track/Album model calls, Track/Album field references or allowlisted semantic identifier candidates. The producer's two generic-object arguments resolve only to:
- one newly created generic object;
- one argument whose straight-line origin reaches a flow boundary and remains unresolved.

The unresolved category is retained as unresolved; it is not reinterpreted as a Track, Album or semantic identifier. No other incoming callers were searched, as required by the one-hop limit.

## 4. Verdict

~~~json
{
  "track_or_album_or_semantic_candidate_present": false,
  "same_original_track_album_source_setter_generation_proven": false,
  "publisher_semantic_receipt_proven": false,
  "verdict": "EXACT_URI_PRODUCER_AND_KNOWN_CALLER_NO_TRACK_ALBUM_SEMANTIC_LINK"
}
~~~

This is a **bounded negative result**: the exact producer and its known direct caller provide no proven connection to the original Track/Album or the required semantic identifiers. The one unresolved argument origin means the audit does not claim that every possible upstream relationship is mathematically excluded; it establishes that no usable publisher-origin link or receipt was found within the explicitly permitted scope.

A URI, generic object, method co-occurrence or unresolved flow category cannot be promoted into TrackId, AlbumId, editionId or original duration.

## 5. CI result

Workflow [#48112461265](https://github.com/manufact-test/nomusic/actions/runs/48112461265) — **SUCCESS**:
- synthetic regressions: **30 PASS**;
- exact pinned publisher input and 16-split signer verification: PASS;
- six signed DEX files scanned;
- 254,355 code bodies decoded, zero undecoded;
- exact producer body and known direct caller audit completed;
- private input and temporary verification data removed.

The earlier A1-307 workflow remains the source/prepare callsite audit: [#48107967066](https://github.com/manufact-test/nomusic/actions/runs/48107967066).

## 6. Product state and stopping rule

A1-308 closes the only follow-up authorized by A1-307. Do not continue into another MediaPlayer/MediaExtractor route, scan additional incoming callers, or widen to a general DEX sweep without new concrete publisher-origin evidence.

Unchanged:
- one original Yandex #120/HOST0 player;
- existing Child → Factory → DataSource architecture;
- exact Period/SLOT_B/MediaItem identity gates;
- \`SOURCE_FIRST_BATCH_READ_ONLY=true\`;
- ORIGINAL fallback;
- no BETA109;
- no owner APK build or delivery;
- no repeat listening request;
- product remains NO-GO until a complete publisher semantic receipt, sealed owner file and selected original Renderer chain are proven.

**Final verdict:** \`EXACT_URI_PRODUCER_AND_KNOWN_CALLER_NO_TRACK_ALBUM_SEMANTIC_LINK\`. The new MediaPlayer path does not close the issuer producer blocker.
