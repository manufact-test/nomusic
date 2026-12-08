# A1-307 — exact signed 2025 MediaPlayer source/prepare callsite audit

Date: 2026-12-08. Repository: `manufact-test/nomusic`.
Branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`.
Latest code/test checkpoint: `d16f50486256a99d0bfdd4075907b9e8fe0a8e9e`.
Final isolated signed-audit workflow: [#48107967066](https://github.com/manufact-test/nomusic/actions/runs/48107967066) — **SUCCESS**.

This is a read-only continuation of A1-306, justified by a genuinely new exact public Android media API/callsite in the pinned 2025 publisher build. No product playback code, source architecture, permissions, authorization, APK or owner-device state was changed.

## 1. Scope and implementation

Updated:
- `android/native-yandex-hooklab/ci/a1_private_2025_audio_entrypoints.py`
- `android/native-yandex-hooklab/ci/test_a1_private_2025_audio_entrypoints.py`

Existing isolated workflow:
- `.github/workflows/android-a1-2025-audio-entrypoints-readonly.yml`

The audit uses only the already pinned 2025.10.4 publisher-signed XAPK, verifies its existing exact size/SHA-256 and 16-split signer gate, and keeps raw DEX names, descriptors and values inside ephemeral CI memory. The report exports finite API roles, parameter/source categories, bounded callsite counts and explicit non-proof flags.

The scan covered six signed DEX files, decoded 254,355 code bodies and had zero undecoded bodies. The final workflow ran **27 synthetic tests — PASS**, performed the signed input verification and audit, and removed the temporary input. Intermediate syntax-only failures during development were corrected before the final run; #48107967066 is the final successful run on the code/test checkpoint above.

## 2. Exact MediaPlayer path — new candidate, not a receipt

The signed build contains:
- exactly one `MediaPlayer.setDataSource(Context, Uri)` callsite;
- that same method body also invokes `prepare` and `start`, and has `reset` / `seekTo` lifecycle references;
- the MediaPlayer receiver is traced to an instance-object field;
- the Uri argument is traced to an **invoke-return-object**, not a direct allocation;
- the caller's formal parameters are one generic object category and its return is a generic object category;
- the same method body contains no direct MediaCodec or AudioTrack API invocation.

Across the bounded MediaPlayer API scan there are seven callsite rows: one source setter, one prepare and five output/lifecycle invocations. The exact source setter and prepare/start references co-occur in one method. The remaining output operations include separate pause/release/stop methods.

Sanitized core result:

```json
{
  "exact_media_player_callsite_count_bounded": 7,
  "api_role_categories": [
    "ANDROID_MEDIA_PLAYER_OUTPUT",
    "ANDROID_MEDIA_PLAYER_PREPARE",
    "ANDROID_MEDIA_PLAYER_SOURCE"
  ],
  "source_setter": {
    "source_overload_category": "CONTEXT_URI",
    "source_argument_origin_category": "INVOKE_RETURN_OBJECT",
    "receiver_origin_category": "INSTANCE_OBJECT_FIELD",
    "caller_parameter_type_categories": {"OTHER_OBJECT": 1},
    "caller_return_type_category": "RETURNS_OTHER_OBJECT",
    "same_method_public_steps": [
      "PREPARE", "RESET", "SEEK_TO", "SET_SOURCE", "START"
    ],
    "same_method_has_source_and_prepare": true,
    "same_method_has_start": true,
    "same_method_has_codec_or_audio_output": false
  },
  "real_player_execution_proven": false,
  "same_original_track_album_source_setter_generation_proven": false,
  "publisher_semantic_receipt_proven": false
}
```

**Interpretation:** this is a concrete original-publisher MediaPlayer source/prepare/start callsite worth one exact follow-up. It is not proof that the callsite handles the selected music Track, the original #120 player, or the current source generation. The Uri producer is still unknown. Do not treat a Uri, generic object or method co-occurrence as TrackId, AlbumId, editionId or original duration.

## 3. Exact MediaExtractor path — bounded negative

The same audit found three `MediaExtractor.setDataSource` callsites, one for each of:
- FileDescriptor + offset + length;
- FileDescriptor;
- MediaDataSource.

For the single exact MediaDataSource overload:
- its argument is a direct newly allocated MediaDataSource object;
- exactly one constructor call was identified; its one parameter is a generic object category;
- one concrete source class definition has one generic object field, plus `readAt` and `getSize` method bodies;
- no direct Track or Album model calls or allowlisted Track/Album semantic-name candidates occur in those reader methods;
- the direct incoming callsite count to the exact sink-configurator method is zero.

Verdict: `EXACT_MEDIA_EXTRACTOR_PATH_NOT_DIRECTLY_LINKED_TO_TRACK_ALBUM`. It does not provide the missing publisher receipt and does not establish a selected source or live playback.

The scan also found Android MediaCodec and AudioTrack API references, but no Media3 or legacy ExoPlayer DataSource/Player API references. These are static references only, not evidence that any of those routes is active for the selected track.

## 4. Final CI and product status

Final workflow [#48107967066](https://github.com/manufact-test/nomusic/actions/runs/48107967066) — **SUCCESS**:
- exact pinned publisher input and signer verification: PASS;
- synthetic contract tests: 27 PASS;
- six signed DEX scanned;
- 254,355 code bodies decoded, zero undecoded;
- sanitized MediaExtractor and MediaPlayer callsite reports produced;
- temporary original input removed.

No owner APK, BETA109, runtime hook, permission, authorization or playback change was made. No user handset was touched. No actual player execution, selected current Track, source generation, publisher-semantic receipt, sealed owner file, original Renderer consumption or audible replacement is proven.

Product state is unchanged:
- `SOURCE_FIRST_BATCH_READ_ONLY=true`;
- publisher ORIGINAL fallback remains mandatory;
- product remains NO-GO;
- BETA108 / HONOR 50 audible FAIL remains the last device result;
- no BETA109, owner APK or listening request.

## 5. One permitted next action

Follow **only the exact invoke-return-object that supplies the Uri argument** to the single `MediaPlayer.setDataSource(Context, Uri)` callsite.

The next bounded audit may identify:
1. the exact producer method's return descriptor category and formal parameter categories;
2. whether that exact producer method has a defined body in the pinned signed DEX;
3. direct Track/Album model calls or explicit whitelisted semantic identity/duration annotations inside that producer body;
4. if required, at most its direct incoming caller edge — no recursive graph walk.

Keep all private class/method names and raw descriptors in memory; export only finite categories and counts. Add synthetic regressions and run the isolated signed workflow. Do not widen this into a general DEX sweep, infer semantics from Uri/title/numeric fields, or follow unrelated MediaPlayer methods.

If the exact Uri producer does not expose a directly evidenced original Track/Album semantic source, stop this branch as a bounded negative. Do not invent a receipt or promote the MediaPlayer path into the #120 source-first chain.

## 6. Required invariants

- One original Yandex #120/HOST0 player and the existing class-backed Child → Factory → DataSource path.
- Preserve exact Period/SLOT_B/MediaItem identity and setter-generation gates from A1-306.
- Keep `SOURCE_FIRST_BATCH_READ_ONLY=true`, ORIGINAL fallback and product NO-GO.
- Preserve owner signer and `UPDATE_EXISTING`.
- No second player/decoder, PCM/AudioTrack implementation, auth/DRM/signature/Play Protect bypass, permission expansion or new token.
- No BETA109, owner APK, listening request or public release until the complete publisher receipt → sealed file → selected original Renderer chain is proven.
- Do not touch Windows, `main`, backend, payment or Chrome Store.

**Final verdict:** `EXACT_2025_MEDIAPLAYER_SOURCE_PREPARE_CALLSITE_FOUND_URI_PRODUCER_UNRESOLVED`. This is a new bounded investigation lead, not a publisher receipt and not a product GO.
