# CELIKOM Android A1 — #170gpr caller, Factory and player-boundary trace (2026-12-02)

## Latest post-artifact follow-up — 02.12.2026

See [A1-170GPR-CI26-POST-ARTIFACT-IDENTITY-ENGINE-TRACE-20261202.md](A1-170GPR-CI26-POST-ARTIFACT-IDENTITY-ENGINE-TRACE-20261202.md).

- Lkc6 switch resolved: key 0 → Llc6, key 1 → Lyx6, default → Lkg8; Lal8 path selector 2 selects Lkg8.
- Exact Lkc6 identity from Lal8.<init> through Lal8 field token 34b0 to Lnro.<init> is PROVEN.
- Exact static Lnro Factory result → Lkro field → Lhro → Lttt field → open/read/close identity is PROVEN.
- Lyzt.y/U → Q9j.c(Wzi) → Lt9j → Lwxo → Lfxc setters → E1 is statically traced. Lwxo is a Yandex source wrapper; E1 builds internal Lh5v/Lvqm timeline state.
- Lal8.c creates a composite containing the inner factory source, Lnro and Lvus; active child remains unknown.
- M0 returns current Wzi from the timeline, but the same Java reference is not joined to the setter Wzi. Active playback, concrete selected Media3 adapter and strict decoder prepare remain unknown.
- No hook selected; Proxy dormant; BETA74 unchanged; no APK built and owner phone untouched.

## Previous signed #170gpr Factory/DataSource/period follow-up — CI #26 (superseded by post-artifact analysis)

See the complete, self-contained report: [A1-170GPR-CI26-SOURCE-FACTORY-PERIOD-TRACE-20261202.md](A1-170GPR-CI26-SOURCE-FACTORY-PERIOD-TRACE-20261202.md).

- Workflow [CI #26 / run #46870699309](https://github.com/manufact-test/nomusic/actions/runs/46870699309) — **SUCCESS**; sanitized artifact `#15598775487`; analyzer commit `3d1afb732d946af65e34bdf30645fd5786f7de9b`.
- Five signed ARM64 splits and six DEX verified; 230,533 method bodies scanned; focused trace had 1,655 methods / 9,130 callsites and zero overflow.
- New: `Lal8.c → Lm98.i(MIME) → Q9j.c(Wzi) → Lt9j`; three `Lkc6` DataSource wrapper candidates; `Lnro.o → Le48.a → Lm48 → Lkro → Lhro → Lttt` same-field open/read/close; `Ltmi` period creation followed by prepare; shared engine delegate for current-item `M0` and source setter.
- Still UNKNOWN: same selected `Wzi` object, active playback invocation, identity between `Lkc6` and the `Le48` passed to `Lnro`, selected Factory/DataSource identity, concrete selected Media3 adapter and strict pre-decoder prepare. No hook selected.
- Runtime baseline BETA74 unchanged; no APK built; owner phone untouched; publisher binaries deleted.



## Previous checkpoint — CI #46851771485 (superseded by CI #26) (02.12.2026)

- Analyzer/source commit: `7a12f1451016471ba2097e1b96f39a2cf8659076`.
- Workflow: [CI #46851771485](https://github.com/manufact-test/nomusic/actions/runs/46851771485) — **SUCCESS**. Sanitized artifact: [#15589947437](https://github.com/manufact-test/nomusic/actions/runs/46851771485).
- Target: Yandex Music `2026.10.3 #170gpr`, versionCode `24026531`, package `ru.yandex.music`, ABI `arm64-v8a`; five signed splits and all six DEX verified.
- Official signer SHA-256: `aca405ded8b25cb2e8c6da69425d2b4307d087c1276fc06ad5942731ccc51dba`.
- Base APK SHA-256: `5ce6156efb40ae2c20db34eac6d7383568fdac5e4367137d8104320871b2716e`.
- XAPK SHA-256: `90e276682b13771018ffca73ae5e27c02e5283b369178f9f87d8aa292b9ce8e3`.
- Coverage: 230,533 defined method bodies across six DEX; direct-invoke caller census complete. Method-handle and invoke-custom scan completed; the scanned method-handle and call-site tables contained zero entries.

### A. The Yandex-extended ExoPlayer source setter contract is now visible

The signed DEX contains the `androidx.media3.exoplayer.ExoPlayer` interface and four concrete implementations: `Lfxc`, `Lro7`, `Lwxc`, and `Lyzt`. Its source-taking methods are:

- `R0(Lt9j;)`
- `S0(Lt9j;)`
- `V0(Lt9j;, long)`

These methods accept the Yandex source abstraction `Lt9j`, not a proven Media3 `MediaSource` descriptor.

The strongest conversion path found in method bodies:

1. `Lyzt.y(Lwzi;, J)` calls `Lq9j.c(Lwzi;) → Lt9j`.
2. It passes the returned source to `Lyzt.V0(Lt9j;, J)`.
3. `Lyzt.U(Lwzi;)` follows the same conversion and calls `S0(Lt9j;)`.
4. `Lyzt.R0/S0/V0` call `f1`, which constructs `Lwxo` from the Yandex source and related arguments.
5. The calls delegate through `Lfxc.R0/S0/V0`; those methods call `Lfxc.E1` after building a singleton source list.
6. `Lro7` delegates its corresponding `R0/S0/V0/U/y` methods to `Lyzt`.

This is a concrete static Yandex-source-to-player-setter route. It is not yet proof of a runtime-selected source or decoder preparation. The `Lfxc.E1/M1` bodies and complete `Lwxo` implementation/engine relationship were not retained and are the immediate next inspection targets.

### B. The source wrapper is still Yandex-side

- `Lt9j` has 19 assignable descendants, including `Lnro` and `Lwxo`.
- `Lnro → Le93 → Lt9j`.
- `Lwxo` directly extends `Lt9j` and `Ljhk`; it is not proven to implement Media3 `MediaSource`.
- The DEX hierarchy census found no assignable implementation for the scanned Media3 `MediaSource` or ExoPlayer2 `MediaSource` descriptors; the class definition for the Media3 `MediaSource` descriptor was not present in the scanned DEX.
- Public Media3/ExoPlayer2 source API callsites collected by this audit: **0**.

This does not prove that no adapter exists in a dependency or runtime-loaded component. It means this signed-DEX pass did not establish the adapter. Do not mark the MediaSource boundary complete.

### C. Current-item model and source conversion are related, but identity is still open

- `Lwzi` is a Yandex model class with direct parent `Object`; it is not assignable to Media3 or ExoPlayer2 `MediaItem`.
- The player-side `M0() → Lwzi` current-item accessor exists. The audit retained 39 caller observations around current-item access and forwarding.
- The `Lyzt.y/U` methods accept `Lwzi` and convert it through `Lq9j.c`; however, the same Java object reference returned by `M0()` has not been joined to the exact `Lwzi` passed to those setters.
- `Lq9j.c(Lwzi;) → Lt9j` has six callsites in the signed DEX. Their callers must be compared; do not assume one path is the only active path.
- `Lo4y.c` remains a static candidate: its one direct invoke caller is `Llky.invokeSuspend`, ordinal 361; the `Lwzi` argument is returned by `Lo4y.d(Ljgv;) → Lwzi`. Static provenance is not proof of runtime branch execution or selected queue identity.

### D. Factory/DataSource census and bounded-output limitation

- `Le48` has 17 assignable Factory implementors.
- The audit saw 33 `Le48.a() → Lm48` callsites with no Factory-call overflow.
- The previously proven exact field join remains valid: `Lnro.<init>` stores its `Le48` parameter, `Lnro.o` reads that exact field (opaque field token `2edd230a807c98aeb9d3`) and calls `Le48.a`.
- The Yandex `Lv38` reader/source hierarchy has 40 descendants. `Lha4 → Lm48 → Lv38` remains a local wrapper chain.
- However, this audit did not establish assignability to the scanned Media3 `DataSource` descriptor or the same selected Factory/source object through the actual first open/read. The proof flag `factory_to_datasource_identity_proven` remains false.
- The broad player-contract collector counted 1,601 calls, retained 1,200 and overflowed 401. Its sample is incomplete. A targeted, signature-filtered capture is required before using absence from the sample as evidence.

### E. Proof status after this run

| Question | Status |
|---|---|
| Five signed ARM64 splits and six DEX verified | **PROVEN** |
| Complete direct-invoke caller census | **PROVEN** |
| Yandex ExoPlayer source-taking contract `R0/S0/V0` accepts `Lt9j` | **PROVEN** |
| Static `Lwzi → Lq9j.c → Lt9j → Lyzt.V0/S0` method path | **PROVEN** |
| Same `Wzi` from current-item `M0()` reaches that setter | **UNKNOWN** |
| Runtime invocation / active playback path | **UNKNOWN** |
| Concrete Media3 `MediaSource` adapter | **UNKNOWN** |
| Concrete Media3 `DataSource` contract and first open/read | **UNKNOWN** |
| Same selected Factory/source object through DataSource | **UNKNOWN** |
| Decoder-facing prepare/period boundary | **UNKNOWN** |
| Source-first hook selected | **NO** |

`proof_limits` remains fail-closed for active playback invocation, selected Track/MediaItem identity, Media3 source adapter, Factory→DataSource identity, pre-decoder prepare and hook selection.

### F. Preservation and next inspection

The run retained only sanitized JSON. Binary inputs were deleted after analysis; no publisher APK/XAPK or DEX bytes were uploaded; CELIKOM runtime was unchanged; the Honor 50 was not touched; no APK was built.

Next, extend the bounded audit to retain `Lq9j.c`, `Lyzt.y/U/f1/R0/S0/V0`, `Lfxc.E1/M1`, all relevant `Lro7` delegators, and the full `Lwxo` hierarchy/method bodies. Then join the exact `Wzi` object between `M0()` and the source setter, trace `Le48/Lm48/Lha4/Lv38` to actual open/read/close, and identify the decoder prepare boundary. Keep ChromaSync Proxy dormant until the complete same-object chain is proven.


## Previous checkpoint: caller, Factory and URI provenance (CI #46847307089)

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


## Post-artifact correction to CI #26 status

The earlier CI #26 summary above was written before the retained JSON was used to complete the joins. Its statements that the Lkc6 switch mapping and Lkc6-to-Lal8/ Lnro identity were unresolved are superseded.

The static Lal8 → Lnro Factory identity and the Lnro Factory-result-to-DataSource open/read/close identity are now proven. This does not promote the Lnro branch to an active playback path: Lal8.c constructs a composite source with multiple children, and the selected child is unknown.

The source setter path is also traced through Lwxo and Lfxc.E1. The M0 → setter same-Wzi object identity remains unproven (zero witnesses); no concrete selected Media3 adapter or strict decoder-facing prepare boundary has been found. Do not select a hook.


## Media3 Factory/Q9j census and dynamic composite dispatch

The retained artifact's Q9j implementor census includes the RTSP, HLS, SmoothStreaming and DASH Media3 Factory classes referenced by Lm98.i. Lwk8/Lxk8 are reflective Lf5u providers; Lal8 is the top-level Q9j provider injected into Lyzt, while Lm98.i resolves the inner MIME-specific Q9j provider.

Lal8.c then builds a composite source containing the inner Q9j source, Lnro and Lvus. Lgdj.o chooses a child by dynamic timeline key/index. The artifact does not join that index to the Lnro/Lvus array slots, so neither the concrete selected factory nor the active composite child is proven. The MediaSource instance created by a selected factory remains untraced.


## Additional direct setter caller audit

The artifact also exposes:
- Livc.c allocates a new Wzi, calls Q9j.c on a branch-crossed Media3 Factory/Lmro receiver set, then passes the returned Lt9j to public ExoPlayer.R0.
- Lro7.i1 calls Ls93.M0 on the shared engine, but its later Lelz.<init> Wzi argument comes from Lwzi.c(Uri), whose Uri comes from Lw4y.A/Lglz. It then passes Lelz to Lyzt.V0. This is not the M0 result object.
- Lf41.F and Lfv.invoke pass Ly9j.A(Llaj) results to public ExoPlayer V0/S0; the Ly9j.A implementation body was not retained.
- Leec.invokeSuspend passes an Lt9j from field token 10b63c40205d5321b902 to Lyzt.V0; reaching definition unresolved.

These are distinct static source-entry routes, not proof of active runtime invocation. They reinforce that the player accepts multiple Lt9j source constructions; do not assume one Q9j.c route covers every item.
