# CELIKOM Android A1 — signed #170gpr CI #29 source/renderer boundary trace

Дата: 02.12.2026  
Repository: `manufact-test/nomusic`  
Branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`  
Analyzer/workflow checkpoint: `f82806de9301d02e78405e58017486840fcd6196`

## 1. Run and artifact

- Workflow: [CI #29 / run #46887870068](https://github.com/manufact-test/nomusic/actions/runs/46887870068).
- Final workflow conclusion: **FAILURE**, isolated to the report-summary validation step.
- Sanitized artifact: ID `15607792063`, name `celikom-a1-yandex-170gpr-source-renderer-boundary`, 30-day retention.
- Target: Yandex Music `2026.10.3 #170gpr`, versionCode `24026531`, package `ru.yandex.music`, ABI `arm64-v8a`.
- Publisher signature verified; all five official ARM64 splits and all six DEX were scanned.
- Base APK SHA-256: `5ce6156efb40ae2c20db34eac6d7383568fdac5e4367137d8104320871b2716e`.
- Official signer SHA-256: `aca405ded8b25cb2e8c6da69425d2b4307d087c1276fc06ad5942731ccc51dba`.
- All 230,533 defined method bodies scanned; direct-invoke caller census complete.
- Focused trace: 2,027 methods, 11,100 callsites, zero method/callsite/constructor-field/primitive-field overflow.
- Eight raw instruction traces retained: `Lal8.c` (295 instructions), `Lm98.i` (87), `Loxc.N` (256), `Loxc.j` (1,263), `Loxc.v` (654), `Loxc.y0` (551), `Lwmi.<init>` (35), `Lxkw.Q` (49).

### Why the workflow is red

The steps below completed successfully:
- Python analyzer compile and focused tests.
- One-time download and verification of all five signed ARM64 splits.
- Six-DEX scan and sanitized report generation.
- Artifact upload (#15607792063).
- Deletion of ephemeral publisher inputs and assertion that no publisher APK/XAPK/DEX was retained.

The only failing step was `Validate sanitized report and print concise census`. Its summary script attempted to read `focused["dynamic_owners"]`, but the JSON schema has no `focused_trace.dynamic_owners` field. The job log ends with `KeyError: 'dynamic_owners'`. This is a workflow/report-schema bug, not a DEX parser failure or failed source acquisition. The artifact was uploaded before cleanup.

The report itself states:
- `publisher_apk_or_xapk_uploaded=false`
- `publisher_dex_bytes_uploaded=false`
- `owner_phone_touched=false`
- `celikom_runtime_changed=false`
- `binary_inputs_deleted_after_audit=true`
- `only_sanitized_json_retained=true`

The JSON inside the ZIP is approximately 54.4 MB uncompressed. Parse targeted keys; do not dump the full report into CI logs or chat.

## 2. New direct caller and Wzi origin for Lo4y.c

Target method:
`Lo4y.c(Lxfs;, Ljgv;, Lwzi;)Lnro;`

- Static and final; 55 instructions.
- Wzi is explicit parameter index 2, entry register `v10`.
- Complete direct-invoke census found exactly one direct caller across the six signed DEX: `Llky.invokeSuspend`, `INVOKE_STATIC`, invoke ordinal 361.
- At that callsite the Wzi argument is register `v1`, argument word 2.
- Its origin is the return of `Lo4y.d(Ljgv;)Lwzi;` at ordinal 359 in the same `Llky.invokeSuspend` body, with no branch crossed between the producer and this call argument.

This improves the previous state: the caller and immediate Wzi producer are now statically joined. It does **not** prove that the coroutine executes in active playback.

### Lo4y.d and Ljgv

- `Lo4y.d` is static/final, accepts `Ljgv`, returns `Lwzi`, and has 74 instructions.
- It reads `Ljgv` field token `0c1d60bff73fbd19f75e`, type `Lw010;`.
- The same field token is written by `Ljgv.<init>` from constructor parameter index 3. This proves the local constructor-field/read join.
- `Lo4y.d` contains Wzi URI-conversion paths through `Lwzi.c(Uri)` and a direct Wzi constructor path. The returned Wzi is therefore a derived/constructed value in this method, not proof of reference identity with the original Track or the current-item `M0()` result.
- `Lo4y.d` has four direct callsites in `Llky.invokeSuspend` at ordinals 332, 344, 359 and 366.
- Their `Ljgv` argument origins include `Lk77.w(...)` return values and the coroutine continuation parameter; these origins cross branches.
- `Ljgv` and `Lwzi` are not assignable to AndroidX Media3 `MediaItem` or ExoPlayer 2 `MediaItem` in the scanned hierarchy.

Machine flags:
- `direct_invoke_caller_census_complete=true`
- `direct_invoke_caller_count=1`
- `selected_current_track_identity_proven=false`
- `active_playback_invocation_proven=false`
- `all_coroutine_runtime_dispatch_proven=false`

## 3. Lwmi source wrapper — what the new raw trace actually establishes

The report retains the complete focused body for `Lwmi.<init>(Lt9j;, boolean)` plus its related methods.

- `Lwmi` extends `Lwgz`; `Lwgz` is in the Yandex `Lt9j` source hierarchy.
- Constructor calls `Lwgz.<init>(Lt9j)`, then reads the wrapped source methods `Lt9j.r()`, `Lt9j.s()` and `Lt9j.e()`.
- It constructs and stores internal `Lumi` timeline state and `Lvmi` Wzi-related state.
- `Lwmi.a(Wzi)` reads the inherited `Lt9j` source field and delegates to `Lt9j.a(Wzi)`.
- `Lwmi.g(Wzi)` updates internal state and delegates to `Lt9j.g(Wzi)`.
- `Lwmi.o(...)` delegates to `Lwmi.I(...)`, returning `Lv1j`; `Lwmi.t(Lv1j)` delegates to the wrapped source.

This confirms a concrete Yandex source wrapper and its internal timeline/period-facing methods. It does not prove that this instance is the active source or that the full `Lwmi → Lumi → Lexc/Lavn → Ls93.M0` same-object chain is joined. Do not describe that entire chain as proven without a same-field/value-flow witness.

## 4. Factory routing and the Media3 boundary

The signed report confirms:
- `active_yandex_q9j_router_factory_proven=true`: the top-level Yandex `Q9j` router provider injected into `Lyzt` is established statically.
- `lal8_inner_factory_to_source_call_proven=true`: the inner MIME-selected `Q9j.c(Wzi)` source call in `Lal8.c` is established statically.
- `Lal8.c`, `Lm98.i` and `Lxkw.Q` are included as raw instruction traces for targeted follow-up.

However:
- The AndroidX Media3 DASH, HLS, RTSP and SmoothStreaming Factory class references have `class_defined=false` in all six scanned DEX.
- Media3 `MediaSource`, `MediaSource.Factory`, `DataSource` and `DataSource.Factory` contracts are not defined in the scanned publisher DEX set.
- `media3_source_adapter_found=false`.
- The package does define the Yandex-extended ExoPlayer API and four implementations, as well as Yandex source/DataSource hierarchies: 19 Yandex MediaSource descendants, 40 Yandex DataSource descendants and 17 Yandex DataSource.Factory descendants.

The original class-name references alone were not proof of runtime selection. The post-artifact review in §9 now proves the static MIME selector → integer → class-object mapping for the Lal8.c → Lxkw.Q → Lm98.i path. This still does not prove that the selected class is loaded or used by the active player at runtime.

## 5. M0, source setter, period and DataSource status

The CI #29 report preserves the previous engine join:
- Current-item `M0()` and source setter methods use the same player engine delegate: `same_player_engine_delegate_for_m0_and_source_setter=true`.
- `Lyzt` uses that same engine delegate.
- Current-item M0 callsites: 24; source-setter callsites: 11.
- Same-object M0-return → setter-Wzi witnesses: 0. `selected_track_or_mediaitem_identity_proven=false`.

The static `Lnro` branch remains a separate proof:
- `Lnro.o` uses its constructor-stored `Le48` Factory field and creates an `Lv1j` period.
- `Ltmi.i` creates the period and then invokes period-level prepare.
- The Lnro branch's Factory/period/DataSource path flags remain true locally.
- The report also says `factory_to_datasource_identity_proven=false` at the broader selected-source level: the static Lnro branch is not joined to the active player-selected composite child.
- `pre_decoder_prepare_boundary_proven=false`. The descriptive period-boundary string is not a strict renderer/decoder proof.

Do not merge these separate chains into one end-to-end runtime proof.

## 6. Strict proof matrix

| Question | Status |
|---|---|
| Signed package, five ARM64 splits, six DEX | **PROVEN** |
| Full direct-invoke caller census | **PROVEN** |
| `Lo4y.c` one direct caller and immediate Wzi producer `Lo4y.d` | **PROVEN statically** |
| Runtime coroutine dispatch / active invocation | **UNKNOWN** |
| `Ljgv/Lw010` is selected current Track | **UNKNOWN** |
| Same Wzi reference from M0 to setter | **UNKNOWN** |
| Same player engine delegate for M0 and setter | **PROVEN** |
| Top-level Yandex Q9j router injection | **PROVEN statically** |
| Lal8 inner factory lookup → Q9j.c source call | **PROVEN statically** |
| Lal8.c → Lxkw.Q → Lm98.i MIME/class selector mapping | **PROVEN statically** |
| Local Lwmi → Lvmi → Lg5v → Ls93.M0 Wzi value-flow candidate | **PROVEN statically; active object identity UNKNOWN** |
| Concrete selected Media3 source adapter | **NOT FOUND** |
| Static Lnro branch period/DataSource chain | **PROVEN locally** |
| Static Lnro branch is active composite child | **UNKNOWN** |
| Strict renderer/decoder-facing pre-prepare boundary | **UNKNOWN** |
| Source-first hook selected | **NO** |

## 7. Next work

1. Continue from sanitized artifact #15607792063. Do not download the signed package again or repeat the broad six-DEX scan.
2. Trace the URI-present path Lxkw.P(uri), then join its selector value to the already proven Lm98.i(int) class-object mapping.
3. Resolve whether the Lh5v object returned by Lc0n.W() can be the exact Lvmi instance created by the relevant Lwmi wrapper. Follow the Lumi timeline/composite registration and require a same-object witness before calling this active.
4. Continue the exact current-item M0-return → source-setter Wzi reference join. The same player engine delegate is proven; the same Wzi reference is not.
5. Join the selected Factory object to the actual DataSource and active composite child; locate a strict renderer/decoder-facing prepare boundary only through exact identity/value flow.
6. Do not select a hook or build an APK until selected Track/Wzi → setter → Factory → DataSource → pre-decoder boundary is proven. Keep the static Lnro branch separate from the active selected source.
7. Do not carry forward the unsupported Ls4q.r decoder-hook claim; the retained artifact has no such method in its focused Ls4q census.

## 8. Preservation

- Runtime baseline BETA74 unchanged: `1fab69ed64c83f393879b4d0fb94bf1b0eb79604`.
- Preserve BETA48 NAV68 archive untouched.
- No APK built, no owner phone touched, no runtime code changed.
- Publisher binaries were not uploaded/committed and were deleted from the ephemeral CI workspace.
- Standing owner authorization remains in force. Do not ask for routine approval.
- ChromaSync Proxy remains dormant.


## 9. Post-artifact review and CI follow-up (2026-12-02)

### Static MIME-to-Factory selector

The retained raw DEX trace resolves the static selector path:

- Lal8.c calls Lxkw.Q(Uri, String) at ordinal 25; its integer return is passed directly to Lm98.i(int) at ordinal 47.
- Lxkw.Q first uses Lxkw.P(uri) when the URI is non-null. Its MIME fallback maps:
  - application/dash+xml → 0
  - application/vnd.ms-sstr+xml → 1
  - application/x-mpegURL → 2
  - application/x-rtsp → 3
  - unrecognized/default → 4
- Lm98.i maps 0 → DashMediaSource.Factory, 1 → SsMediaSource.Factory, 2 → HlsMediaSource.Factory, 3 → RtspMediaSource.Factory; 4 uses a separate generic fallback path. The explicit Class objects pass through Class.asSubclass(Lq9j.class).
- This proves the static MIME/class selector, not active runtime Factory selection. The URI-present Lxkw.P(uri) path still needs its scheme/extension mapping traced. The four AndroidX Media3 Factory class definitions remain absent from the six scanned DEX; class references do not prove a loaded or selected adapter.

### Wzi value flow into M0

- Lwmi.<init> obtains Wzi from Lt9j.e() and passes it to Lvmi.<init>(Wzi); Lvmi extends Lh5v and stores the value in field token 61d363fdedd8fd0c449f.
- Lvmi.m reads that field and passes the value to Lg5v.b. Lg5v.b writes the argument into its Wzi field token 34322aa1892b4c1e932f.
- Ls93.M0 invokes Lh5v.m on the object returned by Lc0n.W(), then reads the same Lg5v field token and returns it.
- This is a concrete static value-flow path through a Lvmi implementation. It does **not** prove that Lc0n.W() returns the exact Lvmi created by the Lwmi wrapper, or that the wrapper is the active composite child. The two Wzi field tokens differ; the value crosses the method argument and is then stored in Lg5v.

### Correction

A previous message attributed a decoder-facing method/signature to Ls4q.r. That claim is withdrawn: in the retained report's focused census, Ls4q has i() and y(float, float), not r(). Do not rely on either previously stated signature or treat Ls4q as a selected decoder hook without separate evidence.

### Workflow repair and green validation

- The original CI #29 failure remains historical: the report-summary step tried to read nonexistent focused_trace.dynamic_owners.
- The current summary uses android/native-yandex-hooklab/report_schema.py and fails closed on missing emitted fields or wrong types. A dedicated no-download workflow was added at .github/workflows/android-a1-renderer-schema-tests.yml.
- First test run [#46903980914](https://github.com/manufact-test/nomusic/actions/runs/46903980914) failed only because a redundant grep self-check matched its own literal in the workflow; the four test groups had already passed. The self-check was removed.
- Latest no-download run [#46904434382](https://github.com/manufact-test/nomusic/actions/runs/46904434382) — **SUCCESS**: analyzer/schema compile plus 17 + 28 + 16 + 4 = **65 tests passed**.
- The signed-source workflow has not been rerun. No new publisher package was downloaded for this follow-up, no APK was built, and the Android runtime/owner phone were untouched.
- Analyzer/workflow code checkpoint before the documentation-only handoff commits: a290971a1414ddc66b377c951999e0c0a0b1c359. Fetch the live branch HEAD before new work.

---

## Post-report addendum — 2026-12-02

Further static evidence was recovered from the same existing artifact #15607792063. Read the companion report:

- docs/android/A1-170GPR-LIVC-SETTER-IDENTITY-DATASOURCE-ADDENDUM-20261202.md

Important updates to the initial conclusions:

- A direct Livc.c source-setter path is now proven: Lq9j.c(Wzi) returns Lt9j, and that exact return is passed to ExoPlayer.R0.
- The Lwmi/Lumi path is joined into the Lavn composite returned by Lc0n.W. Lc0n.W does not return Lvmi directly.
- Lt9j.s() defaults to null, and no concrete override exists among the 19 scanned Lt9j descendants, so Lwmi initially creates Lvmi from Lt9j.e(). The Lwgz.D → Lwmi.G callback can later replace Lumi and write the gate read by Lwmi.g(Wzi); the post-prepare delegate remains open.
- The Lga4 → Lha4 DataSource path and Lha4.read byte boundary are established as a concrete candidate; the exact lazy-provider identity and decoder-facing boundary remain open.

All prior restrictions remain in force: no APK download/full DEX rerun, no runtime changes, no hook selection, no ChromaSync activation.

## Factory/Wzi identity and MediaPeriod follow-up — 2026-12-02

The earlier statements that the same Wzi reference from current-item M0() to the Livc.c setter was unknown remain correct for that upstream join. They are superseded only for the narrower, now-proven path **from the Wzi argument passed to Livc.c's Factory call through the concrete Source and initial Lvmi**.

The companion addendum sections 8–9 now establish:

- DASH → Lp28, SmoothStreaming → Lllt, HLS → Lf7f, RTSP → Lgpq, fallback Lmro → Lnro.
- Each concrete Source stores the Factory-input Wzi and its e() method returns that same field. The initial Lwmi constructor takes the Lt9j.s()==null path and creates Lvmi from that exact e() result.
- Lc0n.W() returns the Lavn composite, not Lvmi directly. Lavn contains the Lumi child reference created through Lwmi; Lwmi.G can later replace Lumi after a source timeline callback.
- The Factory-specific source paths are traced to MediaPeriod return type Lv1j: HLS→Lw6f, Smooth→Lklt, DASH→Ll28, RTSP→Lepq/Ldpq, fallback→Lkro.
- The remaining DataSource identity gap is Lndu.getValue() versus Livc's Lga4 constructor parameter. The MediaPeriod→SampleStream→Renderer/Decoder boundary is not present in the artifact.

Keep these distinctions:
- Factory-input Wzi → Source.e() → initial Lvmi: **PROVEN**.
- Upstream selected Track/current-item M0() → Livc.c Wzi construction: **OPEN**.
- DataSource Factory value → concrete Lga4 instance: **OPEN**.
- Post-prepare Lumi delegate and renderer/decoder boundary: **OPEN**.

## Second-artifact correction — active Lal8 route and DataSource distinction

The additional already-saved artifact celikom-a1-yandex-170gpr-source-factory-period.zip closes the active router/URI selector path and refines the earlier DataSource conclusion:

- The injected router is Lal8, held by Lyzt on the same Lfxc engine used by the M0/current-item and source-setter paths.
- Lal8.c uses Lxkw.Q(uri, mime) → Lm98.i(selector) → the inner Factory.c(Wzi). Lxkw.Q computes the URI selector with P(uri) when present and lets recognized MIME strings override it. The URI scheme/extension/query mapping is now statically traced.
- Lal8 stores one exact Lkc6 object in field 34b0... and passes it to both Lnro and Lvus composite children. Lkc6.a() maps key 0→Llc6, key 1→Lyx6, default→Lkg8; Lal8's constructor writes selector 2, so the static Lnro/Lvus child path returns Lkg8.
- The active Lal8.c inner Factory call may receive either the Wzi parameter or a newly reconstructed Wzi returned by Lezi.a(); the branch is not retained. The M0 current-item → Lyzt.U setter Wzi identity remains unknown.
- Lal8.c separately constructs an Lnro child; this is not the selected inner Factory result. The static Lnro → Lkro → MediaPeriod.prepare and Lga4 → Lha4 read proof must not be treated as proof of the active main source.
- The static Lnro branch is joined by identity through Lnro.o → Lkg8/Lm48 → Lkro → Lhro → Lttt, whose same stored Lm48 field is used for open/read/close; Ltmi.i creates the Lv1j period before invoking its period-level prepare.
- This is not proof that Lnro is the active Lgdj child. The inner Q9j Factory result is child array slot 0; Lnro and Lvus are separate children with unresolved indices, and Lgdj.o selects by a dynamic child key/index.
- The Lm98 Le48 field passed to reflective Lwk8 is not yet identity-joined to Lal8's Lkc6 field. The concrete selected Media3 provider/Source adapter remains unknown.
- The active selected child → DataSource open/read → MediaPeriod.prepare join, SampleStream/Extractor, audio Renderer and DecoderInputBuffer remain open.

See A1-170GPR-ACTIVE-LAL8-ROUTER-DATASOURCE-TRACE-20261202.md for the controlling active-route checkpoint. Do not select a hook or build an APK.


## Correction — Lkc6 selector and Lal8 composite scope

The earlier interpretation that Lal8's selector-2 Lkc6 path returns Llc6 was incorrect. The retained packed-switch proof is:
- key 0 → Llc6
- key 1 → Lyx6
- default → Lkg8
- Lal8's Lkc6(Context) constructor writes selector 2, so it returns Lkg8.

The same Lal8-created Lkc6 is stored in Lal8 field 34b0... and passed to both Lnro and Lvus children. The static Lnro Factory→DataSource→Lkro/Lhro/Lttt open/read/close chain is proven, but active Lgdj child selection remains unknown. Lga4→Lha4 is a separate Lo4y.c provenance route. See A1-170GPR-ACTIVE-LAL8-ROUTER-DATASOURCE-TRACE-20261202.md for the reconciled chain.


## 10. ChromaSync identity-edge reconciliation from this retained artifact — 2026-12-02

This section records the additional data-flow analysis performed on artifact #15607792063. CI #26 artifact #15598775487 was also inspected for the current-item/setter witness count. The later focused Actions run #46949911106 performed its configured signed-source acquisition before its sanitized artifact was retrieved; no separate publisher-package download was performed by this artifact analysis.

### `Lgdj.D`: array element, not field assignment

- The field access is a read of `Lgdj` field token `dc5305c26674600f22ed`, descriptor `[Lh5v;`.
- The separate array-write record identifies that field as the array origin, uses an index returned by `Integer.intValue()`, and writes method parameter 2 (`Lh5v;`) as the element value.
- This is the exact reason the identity-edge validator's old `INSTANCE_WRITE` assertion was false. The proper structural witness is field `INSTANCE_READ` + object-array element `WRITE`.

### `Lgdj.o`: all child periods → one `Ledj` composite

- The raw trace from artifact #15641324900 shows `Lgdj.o()` reading the `[Lt9j;` source array, taking its length, allocating a child-period array and initializing the loop index to 0.
- It reads timeline child 0 from the `[Lh5v;` field and calls `Lh5v.b(Object)` with the object key from the incoming `Lr9j` parameter.
- For every child index, it calls `Lh5v.l(int)` on that timeline child, converts the returned identifier with `Lr9j.a(Object)`, reads the corresponding `[Lt9j;` source at the same index and invokes `Lt9j.o(Lr9j;Lud8;J)`.
- It stores every returned child period, increments the index and loops. After the loop it constructs one `Ledj` composite period. `Lgdj.o()` is therefore a fan-out builder; it does not choose one active child.

### `Ledj.a`: runtime TrackGroup/SampleStream routing point

- The retained CI #29 callsite summary shows `Ledj.a([Liyc;[Z[Ltuq;[ZJ)J` invoking `Lv1j.a([Liyc;[Z[Ltuq;[ZJ)J` on child periods at a dynamic index. This matches MediaPeriod `selectTracks`.
- `Ledj.e()` populates `HashMap` field token `e9e861e12f5a01b44cef` with composite/wrapper `Lajv` TrackGroup → underlying child `Lajv` TrackGroup mappings. `Ledj.a()` looks up the selected group object returned by `Liyc.o()` to map it back to the child group.
- Field token `c921a6d9531ab5f4af41` is an `IdentityHashMap` keyed by SampleStream object identity and stores/retrieves child indexes.
- The actual child that supplies the current audio stream therefore depends on runtime TrackGroup/selection and SampleStream objects. The static mechanism is identified, but the current Track's child remains UNKNOWN.

### `Lal8.c`: conditional Wzi identity

- The `Lezi.a()` method returns a fresh `Lwzi` allocation.
- The inner `Lq9j.c(Wzi)` call argument register merges two origins: the original `Lal8.c` parameter and the fresh `Lezi.a()` result.
- The branch at PC 164 uses the result of `Lnzi.equals()`. The equal path jumps to the Factory call and preserves the original Wzi; the other path executes reconstruction and passes the new Wzi.
- No evidence identifies which branch executes for the current audio Track.

### Current-item and active DataSource limits

- CI #26 artifact #15598775487 shows `Lyzt.U` and `Lyzt.y` receive Wzi from their own caller parameters, while `Ls93.M0` callsites are separate. Same-object M0-return → setter-Wzi witnesses remain 0.
- The dynamic `Lgdj.o` source index is not joined to an actual active playback invocation.
- The active child Factory and the exact DataSource instance receiving the first real open/read remain UNKNOWN. The static Lnro → Lkg8 → Lkro/Lhro/Lttt chain is not a substitute for this missing active-child join.
- The ChromaSync Track/queue/local-file bridge and strict pre-decoder boundary remain unproven in #170.


## 11. Selection-stage correction from focused artifact #15641324900 — 2026-12-02

The new focused trace resolves the ambiguity in the previous description: `Lgdj.o()` is not a one-child selector.

- It iterates over the entire `[Lt9j;` source array, resolves the corresponding timeline child for each index, calls `Lt9j.o(...)` for every child and stores all returned `Lv1j` child periods.
- It then constructs one `Ledj` composite period from the complete child-period array.
- The later `Ledj.a()` callsite summary from this CI #29 artifact shows child-period `Lv1j.a([Liyc;[Z[Ltuq;[ZJ)J` calls at a dynamic index. This matches MediaPeriod `selectTracks`.
- The `HashMap` field token `e9e861e12f5a01b44cef` maps composite/wrapper `Lajv` TrackGroup objects to the underlying child `Lajv` TrackGroup objects. The `IdentityHashMap` field token `c921a6d9531ab5f4af41` maps SampleStream object identity to child index.
- The runtime-selected child is therefore determined at `Ledj.a()` from the actual TrackGroup/selection and SampleStream objects. The current active audio child's index remains UNKNOWN.

This is a static pre-decoder selection point, not proof of an active stream reaching a specific DataSource or decoder. The queue/file identity bridge and first active open/read remain open.


## Engine → composite timeline → Wzi identity reconciliation from focused run #469584 — 2026-12-02

The earlier CI #29 artifact #15607792063 already contained the required callsite-origin and field-identity evidence. The new bounded signed trace [#46958404338](https://github.com/manufact-test/nomusic/actions/runs/46958404338), artifact #15645969107, now retains the exact instruction bodies in a reproducible 171-method/4,943-instruction report. It passed 10 unit tests, verified all five publisher-signed ARM64 splits and parsed all six DEX.

### Joined path

- `Lyzt.M0()` reads its `Lfxc` field and invokes `Ls93.M0()` on that receiver; `Lro7.M0()` reaches the same engine through its `Lyzt` delegate.
- `Ls93.M0()` invokes interface `Lc0n.W()Lh5v;`. The concrete `Lfxc` implementation is `Lfxc.W()`; the new report lists `Lfxc` among concrete `Lc0n` implementors.
- `Lfxc.W()` reads `Lfxc → Lvqm` field token `496dcb27f4676cd40d92`, then `Lvqm → Lh5v` token `9cb4472c83ec13c3c060`.
- `Lfxc.H()` allocates `Lavn` and passes that exact allocation to `Lvqm.i(Lh5v)`. `Lvqm.i` constructs a new `Lvqm` with that parameter; `Lvqm.<init>` stores it in token `9cb4472c83ec13c3c060`. `Lfxc.K1` writes the returned `Lvqm` into token `496dcb27f4676cd40d92`, which is the field read by `Lfxc.W()`.
- `Lfxc.k1()` builds `Liaj → Lwmi → Lexc` wrappers and adds `Lexc` to engine ArrayList field token `b55473303d3aad854cd8`. `Lfxc.H()` passes that same list to `Lavn.<init>`.
- `Lexc.<init>` stores the exact `Lwmi` and reads its `Lumi` field token `b876c9daf4082e121f5b` into `Lexc` field token `8c6df165014b02f63537`; `Lexc.a()` returns that same field. The new report identifies `Lexc` as a concrete `Laaj` implementor.
- The ArrayList overload of `Lavn.<init>` iterates the `Laaj` wrappers, calls `Laaj.a()`, and stores returned `Lh5v` children into its timeline array.
- `Lavn.m()` calls `Lxkw.d([IIZZ)I` to resolve a child index from the composite mapping array, then invokes `Lh5v.m(...)` on the child at that dynamic index. `Lumi.m()` delegates to its stored child; `Lvmi.m()` reads Wzi field token `61d363fdedd8fd0c449f`, passes the value to `Lg5v.b()`, and `Lg5v.b()` writes it to token `34322aa1892b4c1e932f`. `Ls93.M0()` reads that same `Lg5v` Wzi field after the child call.

This proves the static current-item getter's engine/timeline/child-dispatch route. It does **not** prove which `Lavn` child is selected for the owner's current Track/session.

### Do not overstate the result

- `Lavn.m()` uses a dynamic child index; selected `Lexc/Lumi` child remains UNKNOWN.
- `Lwgz.D → Lwmi.G` can replace the `Lumi` delegate after preparation; the active post-callback delegate remains UNKNOWN.
- `Lyzt.U()` receives Wzi through its own parameter from `Lro7.U()`. No same-object witness joins that parameter to the Wzi returned by `Ls93.M0()`.
- `Ledj.a()` still resolves the selected MediaPeriod child from runtime TrackGroup/SampleStream identity. That child is not joined to the `Lavn.m()` child or the active Factory.
- Active child Factory → first DataSource instance/open/read, ChromaSync queue/file identity bridge, and strict pre-decoder boundary remain UNKNOWN.

The overall decision remains **NO-GO** for HookSpec/Proxy/APK. No runtime source, BETA74 baseline, BETA48 NAV68 archive or owner device was changed.

## Setter-side source wrapper identity — successful focused run #46966328747

The latest bounded signed trace [#46966328747](https://github.com/manufact-test/nomusic/actions/runs/46966328747), sanitized artifact `#15654275911`, passed **14 unit tests**, verified five publisher-signed ARM64 splits and parsed all six DEX. It traced 132 methods / 4,254 instructions / 13 timeline implementors.

New register-level evidence:
- `Lyzt.S0(Lt9j)` invokes `Lyzt.f1(Lt9j, Class) → Lwxo`.
- The returned `Lwxo` is moved into v2, then the same v2 is passed as the argument to `Lfxc.S0(Lt9j)`. This closes the setter-side same-object edge from wrapper construction to the concrete player engine.
- `Lwxo.<init>` stores the exact `Lt9j`; `Lwxo.e/s/o` read that same field and delegate to the stored source. This is a transparent source wrapper, not proof of the active child selected for playback.
- The artifact also re-traces `Lfxc.k1 → Liaj → Lwmi → Lexc`, `Lexc`'s stored `Lumi` timeline, and `Lavn`'s collection of `Laaj.a()` timeline children.

This closes the **setter-side wrapper/source continuity** only. It does not join current-item M0 Wzi to setter Wzi, identify the dynamic active `Lavn` child, identify the selected `Ledj` MediaPeriod child and its first active Factory/DataSource open/read, establish the ChromaSync queue/file identity bridge, or prove the strict selected-stream → renderer/decoder boundary. Overall status remains **NO-GO** for HookSpec/Proxy/APK. BETA74 and archived BETA48 NAV68 are unchanged; no owner device or runtime source was touched.
