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

Therefore the earlier class-name references are not proof that one of those Media3 factory classes is present, instantiated, or selected at runtime. Do not carry forward an exact MIME selector table unless the raw signed instructions and actual class-object origin prove it.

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
| Concrete selected Media3 source adapter | **NOT FOUND** |
| Static Lnro branch period/DataSource chain | **PROVEN locally** |
| Static Lnro branch is active composite child | **UNKNOWN** |
| Strict renderer/decoder-facing pre-prepare boundary | **UNKNOWN** |
| Source-first hook selected | **NO** |

## 7. Next work

1. Fix the workflow summary validator's nonexistent `focused_trace.dynamic_owners` lookup. Prefer a schema test and an explicit allowlist of report fields. Do not make the job green by suppressing the entire validation step.
2. Reuse artifact #15607792063 for the next analysis. Do not download the same signed package again or rerun the broad six-DEX scan until the retained report is exhausted.
3. Trace the `Llky.invokeSuspend → Lo4y.d → Lo4y.c` coroutine state and the origin of `Ljgv`/its `Lw010` field. Prove or reject selected-current-Track identity.
4. Resolve the class-object origin and MIME/provider selection in `Lm98.i` and `Lal8.c`, using the retained raw traces. Treat AndroidX Media3 class references as unresolved until a concrete loaded/defined adapter is found.
5. Continue the exact M0-return → setter-Wzi reference join.
6. Keep the static `Lnro` branch separate from the active selected source; find the first strict renderer/decoder-facing boundary only with an exact identity/value-flow chain.
7. No hook selection and no APK until the selected Track/Wzi → setter → Factory → DataSource → pre-decoder chain is proven.

## 8. Preservation

- Runtime baseline BETA74 unchanged: `1fab69ed64c83f393879b4d0fb94bf1b0eb79604`.
- Preserve BETA48 NAV68 archive untouched.
- No APK built, no owner phone touched, no runtime code changed.
- Publisher binaries were not uploaded/committed and were deleted from the ephemeral CI workspace.
- Standing owner authorization remains in force. Do not ask for routine approval.
- ChromaSync Proxy remains dormant.
