# CELIKOM Android A1 — #170gpr caller, Factory and player-boundary trace (2026-12-02)

## Scope and evidence

- Repository: manufact-test/nomusic
- Branch: experiment/android-a1-metrica-init-state-observer-arm13-20261112
- Source HEAD before this documentation update: 94685655af53d1dbad44fdabbe4ca42d14d4c13a
- Signed-source CI: #46847307089, sanitized artifact #15587142396. Five official ARM64 splits verified; all six DEX scanned.
- URI/coroutine provenance CI: #46845783246, artifact #15587715150.
- Wrapper/Factory-field provenance CI: #46836625121, artifact #15582701564.
- Audits are static, read-only analyses of the signed #170gpr source. No Android runtime/source implementation was changed. No APK was built or installed; no phone or production state was touched.

## Findings

### 1. The five direct Lnro.<init> callers

All five previously identified callers remain confirmed:

- Lal8.c
- Lmro.c
- Lo4y.a
- Lo4y.b
- Lo4y.c

They do not represent one identical local construction path. In particular, Lo4y.a uses Lcq7.D; Lo4y.c uses Lcq7.i0 and the returned-wrapper Factory field; Lo4y.b has an additional Luiq construction path. The two other callers require their own argument-origin interpretation. Do not select Lo4y.c merely because its field join is the strongest one already proven.

The coroutine Llky.invokeSuspend contains calls to Lo4y.b, Lo4y.c, and Lo4y.a in the same method. This confirms that the three are alternative/related branches in one larger flow, not isolated examples.

### 2. Track/URI provenance is more specific, but not yet selected-item proof

- Lk77.w is a generic coroutine-context helper with 963 direct callers. Seven relevant callsites are in Llky.invokeSuspend; its callable argument is a Function2 lambda. It is not itself a track repository.
- The relevant coroutine lambda Loac receives data from a parsed Lglz object.
- Lw4y.z(Uri) creates Lglz. Its four direct callers include Llky.invokeSuspend and Locv.i0.
- The URI is read from a Lozi field nested inside a Lwzi object held by the caller. Locv.i0 creates the Llky coroutine with the parsed Lglz.
- The Llky field used by the lambda constructor is joined to its constructor store and invokeSuspend read by exact field-identity token.
- The coroutine lambda then resolves the parsed object through a Yandex Plus Lumen repository path and returns the model used downstream.

This is evidence that the source path is tied to a specific URI-bearing Lwzi model, not an arbitrary constant. It still does not prove that this object is the currently selected queue Track/MediaItem, the active player item, or the right item across Next/Previous and queue-generation changes. Lwzi and Lw010 are Yandex-side abstractions, not direct Media3 MediaItem types.

### 3. Exact Factory-object identity through Lnro

This is the strongest new source-side proof:

1. Lnro.<init> stores its Le48 Factory parameter in an instance field.
2. The constructor store and later field read match by exact opaque field-identity token: 2edd230a807c98aeb9d3.
3. Method Lnro.o reads that exact stored field.
4. It invokes Le48.a on the value read from that field.
5. The call returns Lm48.

Therefore the Factory object passed into the Lnro constructor is not merely type-compatible: the exact stored object is subsequently used as the receiver of the Factory interface call.

Related implementation evidence:

- Lga4 implements Le48.
- Lga4.d calls Le48.a and constructs Lha4.
- Lha4 extends Lm48; Lm48 extends Lv38.
- Lnro extends Le93; Le93 extends Lt9j.

### 4. Do not misidentify the player boundary

The current hierarchy is expressed through Yandex-side abstractions:

- Source side: Lnro → Le93 → Lt9j
- Read/source side: Lha4 → Lm48 → Lv38

The audit did not establish direct assignability of these classes to Media3 MediaSource / DataSource or ExoPlayer2 equivalents. This does not disprove an adapter; it means the adapter has not yet been traced.

A method named prepare was found in Lgyi.T0, but its callee is Android MediaController.TransportControls.prepare(). The same method calls play, playFromUri, prepareFromUri, playFromSearch, prepareFromSearch, and prepareFromMediaId. This is a media-session transport-control path, not proof of ExoPlayer decoder preparation.

No relevant direct setMediaSource call was established. The other prepare hits were unrelated platform/database/capture methods. Do not treat Lgyi.T0 as the required decoder boundary.

## Current decision

- Exact Lnro Factory field store/read/use: PROVEN.
- Factory interface call to Lm48: PROVEN.
- Lga4.d → Lha4 local wrapper construction: PROVEN.
- Lnro/Le93/Lt9j to actual Media3 MediaSource adapter: UNKNOWN.
- Lha4/Lm48/Lv38 to actual Media3 DataSource contract: UNKNOWN.
- Selected current Track/MediaItem identity and queue generation: UNKNOWN.
- Actual player source setter and decoder prepare boundary: UNKNOWN.
- Source-first hook selected: NO.
- ChromaSync Proxy integration: NOT STARTED.
- Runtime APK: NOT BUILT.

## Next bounded work

1. Trace Lt9j and its implementors to the concrete Media3/ExoPlayer MediaSource adapter. Find where the custom Yandex source becomes a real Media3 source or equivalent.
2. Trace Lv38 and its implementors to the actual DataSource contract, including open/read/close and URI/range/seek behavior.
3. Find the real player-side setter (setMediaSource, setMediaItem(s), or an equivalent adapter method) and the decoder-facing prepare; join the exact source object across that boundary.
4. Compare the complete argument/return flows for all five Lnro.<init> callers. Choose a common hook only if it covers the actual playback paths.
5. Prove Lwzi corresponds to the currently selected item and remains correct across Play/Pause/Next/Previous/seek; do not infer this from URI presence alone.
6. Once the source-first boundary is proven, implement ChromaSync Proxy there, run JVM and Android 13 ARM13 tests, then build one private Honor 50 APK.

## Preservation

- BETA74 remains the Android runtime baseline.
- BETA48 NAV68 remains archived and untouched.
- No PCM/AudioTrack path, second player, own decoder, late mixing, or manual seek synchronization.
- The owner standing authorization dated 2026-12-02 permits repeat signed-source downloads, CI/workflows, Android code/test changes, ChromaSync integration, and private APK builds without per-run approval. Continue to avoid user-data deletion, phone reinstall, public APK publication, and production changes.
