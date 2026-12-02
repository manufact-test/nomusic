# CELIKOM Android A1 — signed #170gpr source, Factory, DataSource and period trace (CI #26)

Дата: 02.12.2026  
Repository: `manufact-test/nomusic`  
Branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`

## Latest post-artifact interpretation

The detailed follow-up in [A1-170GPR-CI26-POST-ARTIFACT-IDENTITY-ENGINE-TRACE-20261202.md](A1-170GPR-CI26-POST-ARTIFACT-IDENTITY-ENGINE-TRACE-20261202.md) supersedes earlier uncertainty about the Lkc6 switch mapping, the Lal8-created Factory identity, and the static Lnro Factory-to-DataSource I/O identity. It does not prove active playback, selected Wzi identity, a concrete selected Media3 adapter, or the strict decoder-facing prepare boundary.

## 1. Original CI #26 evidence record (see latest interpretation above)

- Analyzer/source commit: `3d1afb732d946af65e34bdf30645fd5786f7de9b`.
- Workflow [CI #26 / run #46870699309](https://github.com/manufact-test/nomusic/actions/runs/46870699309) — **SUCCESS**.
- Sanitized artifact ID: `15598775487`, name `celikom-a1-yandex-170gpr-source-adapter-boundary`.
- Target: Yandex Music `2026.10.3 #170gpr`, versionCode `24026531`, package `ru.yandex.music`, ABI `arm64-v8a`.
- All five official ARM64 splits and all six DEX verified; publisher signature and pinned base APK hash verified.
- Full direct-invoke caller census completed across `230,533` defined method bodies.
- Focused trace retained `1,655` methods and `9,130` callsites with zero focused method/callsite overflow. The packed-switch payload in `Lkc6.a()` was decoded directly from the signed DEX.
- Only sanitized JSON was retained. Publisher APK/XAPK/DEX inputs were deleted after the run. No APK was built, no CELIKOM runtime code changed, and the Honor 50 was not touched.

## 2. New evidence: MIME-to-source factory route

### `Lal8.c(Wzi) → Lm98.i(MIME) → Q9j.c(Wzi) → Lt9j`

- `Lal8.c(Lwzi;) → Lt9j` derives a MIME/router integer through `Lxkw.Q(Uri, String) → int`, calls its stored `Lm98.i(int) → Lq9j` factory registry, then calls `Lq9j.c(Lwzi;) → Lt9j`.
- The same returned inner `Lq9j` factory object is proven at the `Lm98.i` lookup and the subsequent source-construction call.
- `Lm98.i(int)` contains class references for Media3 RTSP, HLS, SmoothStreaming and DASH source factories. It constructs reflection-backed `Lxk8` / `Lwk8` factory wrappers and configures the resulting `Lq9j` factory.
- This proves a static MIME-driven Yandex source-factory route. It does **not** prove which branch is used in live playback or that the resulting source is the one currently selected by the player.
- `Lal8.c` also contains a direct `Lnro.<init>` call (ordinal 212). Its `Le48` argument comes from the exact stored `Lal8` field token `34b0edd5cc75db7adc6a`; its `Lwzi` argument traces to `Lwzi.d(String)`. Do not assume this is the same `Lwzi` object passed through the inner `Q9j.c(Wzi)` call or returned by current-item `M0()`.
- `Lgdj` maintains a keyed child-source map (`Lh5v[]`), stores child entries by key and later looks them up while creating a child period through `Lt9j.o()`. This is a composite-source/child-period route, not selected-item identity proof.

## 3. New evidence: DataSource factory decorators

### `Lkc6.a() → Le48.a() → Lm48`

- `Lkc6.a() → Lm48` calls its delegate `Le48.a() → Lm48`, then returns one of three wrapper implementations: `Lkg8`, `Lyx6`, or `Llc6`.
- The selection is controlled by an integer field and a decoded packed switch with keys `0` and `1` plus a default branch. One constructor path writes selector value `2`. Post-artifact analysis resolves key 0 → Llc6, key 1 → Lyx6, default → Lkg8. The Lal8 constructor path writes selector 2, therefore selects Lkg8. See the post-artifact follow-up report for the PC/block proof.
- `Lkg8` is a Context-aware scheme-handling wrapper around `Lm48`; its open path checks URI schemes and includes reflective/custom-scheme branches.
- `Lyx6` wraps `Lm48` with a connectivity gate and can raise Yandex `NoConnectionDataSourceException`; its read path delegates to `Lv38.read`.
- `Llc6` wraps `Lm48` and a cache/file component `Lirs`; its open/read/close body includes `FileInputStream`, URI and position state, and fallback/delegation to `Lm48` / `Lv38`. This is a concrete local-file/cache wrapper candidate.
- `Lal8.<init>` constructs a `Lkc6(Context)` object, but the audit has **not** joined that object by identity to the separate `Le48` field `34b0...` passed from `Lal8.c` into `Lnro.<init>`. Keep these two factory references separate until proven identical.
- A separate wrapper route also exists: `Lga4` implements `Le48` and constructs `Lha4`; `Lha4` implements Yandex `Lm48` / `Lv38` and delegates through stored `Lm48` fields. The factory-result-to-`Lha4` delegate-field join is proven locally, but it is not joined to the selected player source.
- `Lya4.a()` constructs `Lza4` from `Lk27`; retain this as another factory candidate, not as the proven active playback factory.

## 4. New evidence: `Lnro` → MediaPeriod → DataSource open/read/close

This is the strongest newly joined source/period path in CI #26:

1. `Lnro.o(Lr9j;, Lud8;, long) → Lv1j` reads the exact `Le48` field stored by `Lnro.<init>` (opaque field token `2edd230a807c98aeb9d3`) and calls `Le48.a() → Lm48`.
2. The returned `Lm48` is passed into the `Lkro` period constructor. `Lkro` implements the Yandex `Lv1j` period contract.
3. `Ltmi.i()` calls `Lt9j.o()` to create the period and then invokes `Lv1j.k(Loader, long)`. The create-period-before-prepare ordering is proven.
4. `Lkro.D()` passes its stored `Lm48` to `Lhro.<init>`; `Lhro` constructs `Lttt(Lm48)`.
5. `Lttt` uses the same stored `Lm48` field for open (`Lm48.b(Uri)`), read (`Lv38.read(byte[], int, int)`) and close (`Lm48.close()`). The same-field open/read/close join is proven inside `Lttt`.

The report flags `lnro_branch_factory_to_datasource_open_read_close_proven=true` and `lnro_branch_period_prepare_boundary_proven=true`.

**Important limit:** this proves a static Yandex `Lnro` source-to-period/DataSource route, but it does not prove that this is the source object selected by the active player. The strict `pre_decoder_prepare_boundary_proven` flag remains **false**. Do not treat the descriptive `decoder_facing_prepare_boundary_status` string as a substitute for that strict proof flag.

## 5. Player identity: one important join, one critical gap

- `same_player_engine_delegate_for_m0_and_source_setter=true`: current-item `M0()` and source-setter methods are now tied to the same player engine delegate.
- `lyzt_same_engine_delegate_proven=true`.
- However, `m0_to_setter_identity_witnesses=0`, `same_player_receiver_witnesses=0`, and `selected_item_identity_proven=false`.
- Current-item `M0()` call observations: 24; setter callsites: 11.
- Same Java `Lwzi` object from `M0()` to `Lyzt.y/U` and then `Lq9j.c` remains **UNKNOWN**. URI/name equality is not a substitute.
- Active playback invocation remains unproven.

## 6. Strict proof matrix after CI #26

| Question | Status |
|---|---|
| Five signed ARM64 splits and six DEX verified | **PROVEN** |
| Complete direct-invoke caller census | **PROVEN** |
| MIME-driven `Lm98.i → Lq9j.c(Wzi) → Lt9j` static route | **PROVEN** |
| `Lkc6` delegate factory plus three DataSource wrapper candidates | **PROVEN** |
| Exact `Lnro` stored Factory field → `Le48.a() → Lm48` | **PROVEN** |
| `Lnro` period creation → `Ltmi` prepare ordering | **PROVEN** |
| Same `Lm48` field used by `Lttt` open/read/close | **PROVEN** |
| Same current-item `Wzi` from `M0()` reaches source setter | **UNKNOWN** |
| `Lkc6` object is the same DataSource Factory passed into the selected `Lnro` | **UNKNOWN** |
| Selected player source joins to the traced `Lnro` Factory/DataSource object | **UNKNOWN** |
| Runtime active playback invocation | **UNKNOWN** |
| Concrete selected Media3 `MediaSource` / DataSource adapter identity | **UNKNOWN** |
| Strict pre-decoder prepare boundary | **UNKNOWN** |
| Source-first hook selected | **NO** |

Machine proof flags: `active_yandex_q9j_router_factory_proven=true`, `lal8_inner_factory_to_source_call_proven=true`, `lnro_branch_factory_to_datasource_open_read_close_proven=true`, `lnro_branch_period_prepare_boundary_proven=true`; while `selected_track_or_mediaitem_identity_proven=false`, `factory_to_datasource_identity_proven=false`, `active_playback_invocation_proven=false`, `media3_source_adapter_found=false`, `pre_decoder_prepare_boundary_proven=false`, and `hook_callsite_selected=false`.

## 7. Next bounded work — continue from this artifact

1. Reuse artifact `#15598775487`; do not restart the same signed-source acquisition.
2. Resolve the `Lkc6` packed-switch targets to the exact `Lkg8/Lyx6/Llc6` constructors and trace the selector value. Then prove or reject the identity join between the `Lkc6` instance created by `Lal8.<init>` and the `Le48` field `34b0...` passed to `Lnro.<init>`.
3. Follow the `Lal8.c` MIME route through `Lm98.i`, `Lwk8/Lxk8`, and the actual Media3 factory creation. Keep the `Lwzi.d(String)` origin at the `Lnro` call separate from the `Wzi` input to `Q9j.c`.
4. Join the exact `Lwzi` object across current-item `M0()`, `Lyzt.y/U`, and `Lq9j.c`. The shared engine delegate is now proven, but selected-item identity is not.
5. Inspect `Lfxc.E1/M1`, the full `Lwxo` hierarchy and `Lro7` delegators to find what the engine actually receives.
6. Complete the selected-source → Factory → DataSource → period → strict pre-decoder prepare chain. Only after that chain is proven may a source-first hook be selected and the dormant ChromaSync Proxy adapted.

## 8. Preservation

- Runtime baseline BETA74 remains unchanged: `1fab69ed64c83f393879b4d0fb94bf1b0eb79604`.
- Preserve the positive BETA48 NAV68 archive untouched.
- No APK built, no runtime implementation changed, no owner phone touched, no public release.
- Standing owner authorization from 02.12.2026 remains in force. Do not ask for routine per-step approval.


## Post-artifact addendum — exact Factory identity and engine input

The retained artifact #15598775487 was re-opened and analyzed without re-downloading the signed package or repeating CI #26.

- Lkc6.a switch mapping is resolved: key 0 → Llc6; key 1 → Lyx6; default → Lkg8. Lal8's constructor path sets selector 2, so it selects Lkg8.
- The Lkc6 instance created in Lal8.<init> is the same object stored in Lal8 field token 34b0edd5cc75db7adc6a and passed into Lnro.<init>. Lnro then stores that same Factory in field token 2edd230a807c98aeb9d3.
- Lnro.o's Lm48 result is the same object passed into Lkro, stored in Lkro field 1e726b9e10f1e6ed5e8c, passed through Lhro to Lttt, stored in Lttt field 056ba86940970650e899, and used by that field for open/read/close.
- Lyzt.y/U → Q9j.c(Wzi) → Lt9j → Lwxo → Lfxc.R0/S0/V0 → E1 is statically traced. E1 updates internal Lh5v/Lvqm timeline state. M1 is a Looper/thread guard.
- Lal8.c creates a composite source array containing the inner Q9j.c result, Lnro and Lvus. The active child and live branch remain unknown.
- Current-item M0 returns a Wzi from the internal timeline, but no same-object witness reaches the Wzi parameter of Lyzt.y/U.
- Ltmi.i creates an Lv1j period and then calls Lv1j.k. Period-create-before-prepare is proven; strict decoder/renderer-facing prepare remains unknown.

Updated scoped flags:
- static_lal8_lkc6_lnro_factory_identity_proven=true
- static_lnro_factory_to_datasource_io_identity_proven=true
- static_period_create_before_prepare_proven=true
- selected_track_or_mediaitem_identity_proven=false
- active_playback_invocation_proven=false
- active_composite_child_proven=false
- concrete_selected_media3_adapter_found=false
- strict_pre_decoder_prepare_boundary_proven=false
- hook_callsite_selected=false

The broad selected_factory_to_datasource_identity_proven flag remains false: the proven static Lnro path has not been joined to the active player-selected source. No hook is selected; Proxy remains dormant; BETA74 and BETA48 NAV68 are untouched; no APK was built.
