# CELIKOM Android A1 — Yandex #170gpr semantic hook candidate matrix

> **Strategy scope:** this is supporting #170 host evidence, not the project north star. ChromaSync Clone 3.0.1 is the primary competitor reference. Use A1-CHROMASYNC-REFERENCE-LED-EXECUTION-PLAN-20261202.md to map its exact Chain/Factory/DataSource/Track-binding roles into #170. Do not select any class in this report as a hook merely because its local chain is proven; the exact ChromaSync-role equivalent, selected-item identity and pre-prepare timing must be established.
>

> **Standing owner authorization (02.12.2026):** repeat signed #170gpr acquisition, DEX analysis, CI/workflow creation and reruns, code changes and private APK builds are already authorized. No per-run approval is required. Old one-shot workflows remain disabled as historical records only. See [A1-OWNER-STANDING-AUTHORIZATION-20261202.md](A1-OWNER-STANDING-AUTHORIZATION-20261202.md).

Date: 02.12.2026 (latest CI #26 source/Factory/period trace)  
Repository: `manufact-test/nomusic`  
Branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`

## Latest retained-artifact follow-up — 02.12.2026

Detailed evidence: [A1-170GPR-CI26-POST-ARTIFACT-IDENTITY-ENGINE-TRACE-20261202.md](A1-170GPR-CI26-POST-ARTIFACT-IDENTITY-ENGINE-TRACE-20261202.md).

PROVEN:
- Lkc6.a switch: key 0 → Llc6; key 1 → Lyx6; default → Lkg8. Lal8 path selector 2 selects Lkg8.
- Lal8-created Lkc6 is the exact object stored in Lal8 field token 34b0 and passed into Lnro.
- The Lnro Factory result is the same Lm48 object passed into Lkro, forwarded through Lhro to Lttt, and used by the same Lttt field for open/read/close.
- Lyzt.y/U passes its exact Wzi parameter into Q9j.c; returned Lt9j is wrapped by Lwxo and reaches Lfxc setters/E1.
- Ltmi.i creates an Lv1j period before calling Lv1j.k prepare.

UNKNOWN / FAIL-CLOSED:
- The exact Wzi object returned by current-item M0 and supplied to Lyzt.y/U is not joined (0 witnesses). In Lro7.i1, M0 is called, but the later Lelz source uses Wzi from Lwzi.c(Uri), not the M0 result.
- Lal8.c builds a composite source with inner Q9j source, Lnro and Lvus; the active child is unknown.
- Runtime playback invocation, concrete selected Media3 adapter and strict decoder/renderer-facing prepare boundary are unknown.

No hook selected. ChromaSync Proxy remains dormant. BETA74 and BETA48 NAV68 remain untouched; no APK built.

## Previous signed #170gpr source/Factory/period trace — CI #26 initial interpretation (superseded)

[CI #26 / run #46870699309](https://github.com/manufact-test/nomusic/actions/runs/46870699309) — **SUCCESS**. Sanitized artifact `#15598775487`; analyzer commit `3d1afb732d946af65e34bdf30645fd5786f7de9b`. Five signed ARM64 splits, six DEX, 230,533 method bodies. Full evidence: [A1-170GPR-CI26-SOURCE-FACTORY-PERIOD-TRACE-20261202.md](A1-170GPR-CI26-SOURCE-FACTORY-PERIOD-TRACE-20261202.md).

Newly proven:
- `Lal8.c → Lm98.i(MIME) → Lq9j.c(Wzi) → Lt9j` static source-factory route; Media3 RTSP/HLS/SmoothStreaming/DASH factory class references and `Lxk8/Lwk8` wrappers found.
- `Lkc6.a()` delegates to `Le48.a() → Lm48` and constructs `Lkg8/Lyx6/Llc6` DataSource wrappers; packed-switch payload decoded.
- `Lnro.o` uses its stored `Le48` field to create `Lm48`, passes it into `Lkro`; `Ltmi.i` creates period before prepare.
- `Lkro.D → Lhro → Lttt` reaches same-field DataSource open/read/close.
- Current-item `M0()` and source setter share the same player engine delegate.

Still unknown:
- Same selected `Wzi` object from `M0()` to setter / `Lq9j.c`.
- Runtime active playback invocation.
- Whether `Lkc6` is the same DataSource Factory as the `Le48` stored by `Lal8` and passed to `Lnro`.
- Selected Factory/DataSource object identity and concrete selected Media3 adapter.
- Strict pre-decoder prepare boundary.

**Classification:** `STATIC_MIME_ROUTER_AND_LNRO_PERIOD_DATASOURCE_PATH_FOUND / SELECTED_ITEM_IDENTITY_UNKNOWN / ACTIVE_PLAYBACK_UNKNOWN / FACTORY_DATASOURCE_IDENTITY_UNKNOWN / PRE_DECODER_UNKNOWN`. No hook selected; Proxy dormant; BETA74 unchanged; no APK built and no owner phone touched.

Next: resolve `Lkc6` switch and factory identity; trace `Lm98.i → Lwk8/Lxk8`; join exact `Wzi` from `M0` to setter; inspect `Lfxc.E1/M1` and `Lwxo`; complete the selected-source-to-pre-decoder chain.

---

Repository: `manufact-test/nomusic`  
Branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`

## Previous player/source-setter checkpoint — CI #25 (superseded by CI #26)

The latest exact ARM64 signed audit is [CI #46851771485](https://github.com/manufact-test/nomusic/actions/runs/46851771485), sanitized artifact `#15589947437`. All five official splits and six DEX verified; 230,533 method bodies scanned. Analyzer/source commit: `7a12f1451016471ba2097e1b96f39a2cf8659076`.

New static evidence:

- Yandex-extended ExoPlayer source-taking methods: `R0(Lt9j;)`, `S0(Lt9j;)`, `V0(Lt9j;, J)`.
- `Lyzt.y(Lwzi;, J) → Lq9j.c(Lwzi;) → Lt9j → Lyzt.V0`; `Lyzt.U(Lwzi;) → Lq9j.c(Lwzi;) → Lt9j → Lyzt.S0`.
- `Lyzt.R0/S0/V0` wrap the Yandex source through `f1 → Lwxo` and delegate to `Lfxc`; `Lfxc.E1/M1` and the full `Lwxo` implementation remain to be inspected.
- Four concrete ExoPlayer implementations: `Lfxc`, `Lro7`, `Lwxc`, `Lyzt`.
- `M0() → Lwzi` current-item access exists, but same-object identity to the setter `Lwzi` is not proven. `Lwzi` is not Media3 `MediaItem`.
- `Lt9j`: 19 descendants; `Lv38`: 40 descendants; `Le48`: 17 Factory implementors and 33 `a() → Lm48` callsites.
- No Media3 `MediaSource` / `DataSource` hierarchy or direct source API call was established in the packaged DEX. The actual adapter and decoder prepare boundary remain UNKNOWN.
- Player-contract collection is bounded and incomplete: 1,601 calls, 1,200 retained, 401 overflow. Use targeted method/callsite filtering in the next audit.
- `Lo4y.c` has one direct static caller in `Llky.invokeSuspend` (ordinal 361); its `Lwzi` argument is returned by `Lo4y.d`. This is not runtime-selected-track proof.

**Classification:** PLAYER_SOURCE_SETTER_METHOD_PATH_FOUND / SELECTED_ITEM_IDENTITY_UNKNOWN / MEDIA_SOURCE_ADAPTER_UNKNOWN / DATA_SOURCE_OPEN_IDENTITY_UNKNOWN / DECODER_PREPARE_UNKNOWN. No hook selected; Proxy remains dormant; BETA74 unchanged; no APK built and no owner phone touched.

Next: capture `Lq9j.c`, `Lyzt.y/U/f1/R0/S0/V0`, `Lfxc.E1/M1`, `Lwxo`, and all `Lro7` delegators; join exact `M0()` object to the setter; trace the same Factory/source to DataSource open/read and decoder prepare; compare all five `Lnro.<init>` caller routes. Detailed report: [A1-170GPR-LO4Y-CALLER-FACTORY-PLAYER-TRACE-20261202.md](A1-170GPR-LO4Y-CALLER-FACTORY-PLAYER-TRACE-20261202.md).

---

## Latest owner-approved signed register audit — CI #46741896923

Owner approved one further exact ARM64 acquisition. All five publisher-signed splits for Yandex Music 2026.10.3 #170gpr (versionCode 24026531) were verified against the official signer; base APK SHA-256 remained 5ce6156efb40ae2c20db34eac6d7383568fdac5e4367137d8104320871b2716e. CI [#46741896923](https://github.com/manufact-test/nomusic/actions/runs/46741896923) completed SUCCESS. Only sanitized JSON artifact [#15538811922](https://github.com/manufact-test/nomusic/actions/runs/46741896923) was retained; original XAPK/APK/DEX bytes were deleted.

### Exact Factory-slot register map

| Direct caller | Lnro invoke ordinal | Factory argument word | Factory register |
|---|---:|---:|---:|
| Lal8.c | 212 | 2 | v13 |
| Lmro.c | 12 | 2 | v3 |
| Lo4y.a | 101 | 2 | v5 |
| Lo4y.b | 153 | 2 | v5 |
| Lo4y.c | 51 | 2 | v2 |

All five direct callers are profiled and all five Factory argument registers are captured. This establishes the constructor argument coordinates, not which caller is active.

### New Lo4y.a producer-return may-flow

The report's bounded producer-result CFG analysis observes the return of Lcq7.D flowing into Lnro.<init> argument word 2 inside Lo4y.a:
- Lcq7.D invoke ordinal 12: argument registers [v11,v12,v0,v14]; move-result-object register v14.
- A later move in the same method copies v14 to v5.
- Lnro.<init> invoke ordinal 101: argument registers [v3,v4,v5,v6,v7,v8,v9,v10]; Factory slot is v5.
- The bounded analysis reports the Lcq7.D result may-flow to Lnro.<init> argument word 2; search was not truncated. It also reports a separate Leyc.a argument use.

This upgrades Lo4y.a from a signature-shaped call to a concrete method-local CFG may-flow candidate. It does not prove a runtime call, cross-method same-object identity, selected Track/MediaItem, active player source, or pre-decoder use. Lcq7.D returns Lkq7; the full type/identity relation to Le48 is not independently established.

### Other routes — keep separate

- Lo4y.c: Lcq7.i0 wrapper-field projection may-flows to Lnro.<init> argument word 2 / register v2 at invoke ordinal 51, crossing a conditional branch.
- Lo4y.b: Luiq.<init> receives a Le48 parameter at explicit parameter index 2, invoke argument word 3 / register v7 (ordinal 62). No flow from that register to the later Lnro Factory slot v5 is proven.
- Lcq7.D itself calls Luiq.<init> at ordinal 114 with its Le48 parameter in register v13. Do not confuse this internal call with Lo4y.b's call.
- Lal8.c and Lmro.c have captured Factory-slot registers v13 and v3 respectively; their Factory origins remain unknown.

The analyzer now reports producer-return may-flow separately from wrapper-field projection (source d5ae707b1e15f62f7ffc97921274ad3fbcf4a169). Download-free CI [#46743675471](https://github.com/manufact-test/nomusic/actions/runs/46743675471) passed 20 semantic-candidate tests + 8 Factory/DataSource tests.

Status: MAY_FLOW_CANDIDATES_REQUIRE_IDENTITY_PROOF. No hook selected, no active Track identity, no decoder-prepare boundary, no continuous hook → Factory → DataSource → selected-source chain. Proxy remains dormant; no APK built; BETA74 unchanged. The historical one-time workflow is disabled. Further #170gpr downloads are covered by the standing owner authorization; no per-run approval is required.

## Next investigation after signed register audit

1. Trace the Lo4y.a → Lcq7.D return into the Le48 Factory contract and correlate the Lo4y.a Lwzi input to the exact selected Track/MediaItem. Use the retained register map and existing identity evidence; do not broaden the investigation without a concrete missing link.
2. Resolve the distinct Lo4y.b → Luiq.<init> and Lo4y.c → Lcq7.i0 paths, plus Lal8.c / Lmro.c, without assuming any route is active or irrelevant.
3. Establish whether Lnro is the active source-construction path and locate the actual pre-decoder boundary.
4. Prove the same Factory object flows into Lga4.d → Lha4 for the selected source.
5. Keep the two-level Proxy dormant until the continuous identity/pre-prepare chain is proven. Then run JVM and Android 13 gates before preparing one meaningful owner APK.

---
## Historical checkpoint: analyzer collection-gap correction before approved rerun (superseded)


Review of the retained one-time signed report [#15536305411](https://github.com/manufact-test/nomusic/actions/runs/46734993813) exposed an important distinction: all five direct `Lnro.<init>` caller bodies were profiled, but their direct constructor invoke-register coordinates were not retained. The earlier report has method-body summaries and selected may-flow events only; it cannot be retroactively expanded into exact register coordinates.

The analyzer was corrected in `c070a712b4203db1b37bccd55644f831a4e37ed7`:
- `Lnro.<init>`, `Lcq7.D` and `Luiq.<init>` are now included in the bounded callsite windows.
- Every captured invoke window records exact `argument_register_coordinates`.
- The classifier extracts the `Le48` constructor argument register (explicit parameter index 1 → invoke word 2) separately for each direct caller and lists missing callers.
- Alternate `Lo4y.a → Lcq7.D` and `Lo4y.b → Luiq.<init>` windows are captured; their value-flow/identity remains unproven.
- The `Lo4y.c` wrapper projection now records the sink argument register and invoke ordinal. A branch-crossing may-flow is still not a selected runtime call.

Download-free CI [#46739788641](https://github.com/manufact-test/nomusic/actions/runs/46739788641) passed: 19 semantic candidate tests + 8 Factory/DataSource tests. These are analyzer tests, not signed-target results.

No new #170gpr binary was downloaded. The exact signed acquisition in CI #46734993813 was one-time and is consumed; its artifact does not contain the new register coordinates, and the one-time workflow is disabled. A further exact signed input would require separate owner approval. No hook selection, Track/MediaItem identity, decoder prepare boundary or runtime source selection is proven. Keep Proxy dormant and BETA74 unchanged.

---

## Scope and reuse of the exact signed target

This continues the existing ChromaSync transfer investigation. It does not repeat the #120 comparison. The one-time exact ARM64 #170gpr re-fetch and its sanitized results are recorded below; BETA74 and the dormant Proxy runtime remain unchanged.

CI #59 verified the publisher-signed Yandex Music `2026.10.3 #170gpr`, versionCode `24026531`, package `ru.yandex.music`, APK SHA-256:

`5ce6156efb40ae2c20db34eac6d7383568fdac5e4367137d8104320871b2716e`

The same CI performed the signed ARM64 ↔ ARMv7 ABI DEX parity check. All six DEX entry names and all six DEX byte hashes were identical. Therefore the prior detailed ARMv7 static caller/register reports apply to the exact ARM64 #170gpr target. This is a byte-identity statement about DEX only; it is not runtime compatibility.

## ChromaSync mechanism recovered from the existing module audit

The module-side chain is now more specific than the earlier high-level summary:

- `Lc/pr;-><init>` prepares reflective host classes, methods and constructors. Its decoded class-name set includes the old #120 target classes.
- `Lc/rr;->b` registers three `Lc/mr` Chain interceptors (IDs 0/1/2) plus a separate `Lc/w9` player-path interceptor.
- `Lc/mr;->b` is the Factory-argument Chain handler. Its decoded strings include `dataSourceFactory` and `mediaItem`; it reads Chain arguments, resolves a source binding through `Lc/rr;->a`, and calls `Chain.proceed(args)` with the modified argument array.
- `Lc/pr;->a` creates the dynamic Proxy.
- `Lc/nr;->c` is the Factory Proxy handler and creates the DataSource-side proxy.
- `Lc/or;->c` implements DataSource/file operations. The existing method summary shows `RandomAccessFile.read/seek/length/close`, DataSpec-style range handling, EOF and URI construction.

This is module-side evidence. The three old obfuscated host method descriptors are still absent from #170gpr and must not be copied into it.

## Yandex #170gpr semantic candidates

The signed #170gpr evidence has three distinct levels:

1. **Factory construction — local register flow confirmed**
   - `Lcq7;->i0` is the source/factory wrapper builder.
   - It calls `Lcq7;->A`, the primary Factory producer.
   - The result of `Lcq7;->A` is stored into the primary `Le48;` field on `Lga4;` in one same-basic-block register witness.
   - This is a local factory-construction fact, not current Track identity.

2. **Factory → DataSource — local register flow confirmed**
   - `Lga4;` implements the `Le48;` Factory role.
   - `Lga4;->d` calls `Le48;->a()Lm48;`.
   - The returned `Lm48;` is passed to `Lha4;-><init>` in one same-basic-block argument witness.
   - `Lha4;` is the concrete `Lm48;` DataSource implementation; `Lv38;` is the inherited Reader role.
   - This proves the local Factory-to-DataSource construction edge, not which Track or player instance uses it.

3. **Potential Factory argument sink — five direct caller bodies profiled in exact signed ARM64 run**
   - `Lnro;-><init>` has an explicit `Le48;` parameter (zero-based explicit parameter index 1); the exact five callers are `Lal8;->c`, `Lmro;->c`, `Lo4y;->a`, `Lo4y;->b`, and `Lo4y;->c`.
   - The one-time signed ARM64 run #46734993813 profiled all five method bodies. `Lo4y;->c` remains the only observed `Lcq7.i0` wrapper-field may-flow to `Lnro;-><init>` argument word 2, crossing a conditional branch.
   - The other bodies reveal additional paths not covered by the `i0` projection: `Lo4y;->a` calls `Lcq7;->D`; `Lo4y;->b` calls `Luiq;-><init>`, whose signature accepts `Le48;` at explicit parameter index 2. The exact callsite argument registers and any flow from these calls into `Lnro;-><init>` remain unproven.
   - `Lal8;->c` and `Lmro;->c` are also direct callers but show no `Lcq7.i0` wrapper-field projection in the retained focused profiles.
   - Current classification is **MAY_FLOW_CANDIDATES_REQUIRE_IDENTITY_PROOF**. No callsite is selected; none is a confirmed hook point.

A separate lifecycle route exists:
- `Locv;->i0` also calls `Lcq7;->i0`.
- Its wrapper-field projection may flow across a branch to `Lero;-><init>` argument word 2.
- `Lero;` implements `Lemb;` and its constructor calls `Lga4;->c`.
- Keep this as a secondary lifecycle candidate, not as proof that it is the active player path.

## Mapping the three ChromaSync roles

| ChromaSync role | #170gpr candidate | Evidence status |
|---|---|---|
| Registration / target preparation | No direct Yandex-host registration analogue. Host-side factory setup begins around `Lcq7;->i0` / `Lcq7;->A`. | Module registration is confirmed; host equivalence is not |
| Chain handler replacing the Factory argument | `Lnro;-><init>`; five bodies profiled. `Lo4y.c` has an `i0` may-flow; `Lo4y.a/b` expose alternate Factory-shaped calls | May-flow only; exact argument-register identity and active Track path unproven |
| Child / player source-construction callsite | `Lal8.c`, `Lmro.c`, `Lo4y.a/b/c` → `Lnro.<init>`; `Lo4y.a → Lcq7.D`, `Lo4y.b → Luiq.<init>`, `Lo4y.c → Lcq7.i0` | All five bodies profiled; callsite/Track identity still unproven |

The host-side method names above are semantic candidates, not a one-to-one mapping to the old #120 descriptors.

## What remains unproven

- Whether `Lwzi;` is the exact selected current MediaItem/Track for the active queue item.
- Whether `Lnro;` is the active player MediaSource path rather than a secondary or unused source path.
- Whether `Lnro;-><init>` runs before decoder preparation in the selected playback path.
- Whether the `Le48;` value reaching that constructor is the exact Factory instance whose DataSource is later opened.
- Any continuous identity chain from ChromaSync-equivalent hook argument → Factory → DataSource → selected Track/MediaItem/queue item → decoder preparation.
- Runtime source replacement and playback.

The new `classify_semantic_hook_candidates` analyzer keeps these proof limits explicit. Its sanitized #170 fixture contains method signatures, callsite summaries and bounded evidence flags only; no APK or DEX bytes. The new CI workflow runs unit tests only and does not download publisher binaries.

## Next investigation

1. The bounded analyzer records exact `Lnro.<init>` argument-register coordinates and callsite windows for `Lo4y.a → Lcq7.D`, `Lo4y.b → Luiq.<init>`, and `Lo4y.c → Lcq7.i0`. Download-free CI #46739788641 passed; the corrected signed runs are recorded below. Further signed-source acquisition is covered by the standing owner authorization.
2. Resolve `Lal8.c` and `Lmro.c` as direct callers without an observed `i0` wrapper projection. Do not dismiss them.
3. Do not select `Lo4y.c` merely because it is the only observed `i0` wrapper-field may-flow; the alternate Factory-shaped paths remain unmodeled.
3. Resolve the semantic class/API ancestry of `Lnro;` / `Le93;` and `Lwzi;` without assuming they are Media3 types from obfuscated names.
4. Identify the actual prepare boundary and prove the same Track/MediaItem/queue identity across the complete source chain.
5. Keep the two-level Proxy dormant until those checks pass. No APK, phone test, PCM/AudioTrack, second player, or production branch change for this static mapping step.


## 13. Previous download-free checkpoint (historical; superseded)

The earlier download-free checkpoint had only the Lo4y.c focused may-flow profile and a complete five-caller census, but not the other four caller bodies. That state is superseded by the exact signed ARM64 five-caller profile in section 14 below. The earlier CI #46732542844 remains a successful no-download unit-test run.


## First exact signed ARM64 five-caller profile — CI #46734993813 (superseded by the register audit above)

- Exact Yandex Music `2026.10.3 #170gpr`, versionCode `24026531`, package `ru.yandex.music`, ABI `arm64-v8a`.
- Five signed splits verified against official signer SHA-256 `aca405ded8b25cb2e8c6da69425d2b4307d087c1276fc06ad5942731ccc51dba`.
- XAPK SHA-256 `90e276682b13771018ffca73ae5e27c02e5283b369178f9f87d8aa292b9ce8e3`; base APK SHA-256 `5ce6156efb40ae2c20db34eac6d7383568fdac5e4367137d8104320871b2716e`.
- All five `Lnro.<init>` caller bodies were profiled. The sanitized JSON report is GitHub Actions artifact [#15536305411](https://github.com/manufact-test/nomusic/actions/runs/46734993813), retained 30 days. No publisher APK/XAPK/DEX bytes were uploaded or committed.
- The report confirms only the `Lo4y.c` → `Lcq7.i0` wrapper-field may-flow into `Lnro.<init>` argument word 2. It also exposes `Lo4y.a → Lcq7.D` and `Lo4y.b → Luiq.<init>` as alternate Factory-shaped paths; their argument-register identity and relation to the `Lnro` constructor remain unproven.

**Historical limitation at that checkpoint:** its retained report did not include exact direct `Lnro.<init>` invoke-register coordinates. The owner-approved follow-up in CI #46741896923 supersedes that gap; the follow-up workflow is disabled as a historical one-shot pipeline. Further downloads are covered by the standing owner authorization. Keep the two-level Proxy dormant.


## Bounded follow-up — 02.12.2026 (retained artifact only)

The follow-up used only sanitized artifact `#15538811922` (ZIP SHA-256 `2f842890158b35ff4a6ab8a187f0d5952770d8f263a6a2594ff8c5b5627efd89`); no publisher APK/XAPK/DEX was downloaded again.

- **`Lo4y.a`:** `Lcq7.D` returns `Lkq7;`. Its result has a bounded method-local CFG may-flow to `Lnro.<init>` Factory argument word 2 / `v5` (invoke ordinals 12, 20, 101). The retained report does not include `Lkq7` hierarchy/interfaces, so `Lkq7 ↔ Le48` remains UNKNOWN. A separate `Lxq7.<init>(Lwzi;,Lkq7;)` consumer reads a `Ldl8;` field from `Lkq7` and calls `Ldl8.a()`; `Ldl8` implements `Le48` and returns `Lm48;`. This is not proof that `Lkq7` itself implements `Le48` or that it connects to `Lga4.d/Lha4`.
- **`Lo4y.c`:** `Lcq7.i0` creates a `Lga4` instance, stores `Le48` fields on it and passes it into a wrapper constructor. `Lo4y.c` later reads a wrapper field, casts it to `Lga4`, and has a branch-crossing may-flow into `Lnro.<init>` Factory slot `v2`. The wrapper constructor's parameter-to-field identity is not retained; a separate branch casts another field to `Le48`.
- **Local DataSource chain:** `Lga4.b/c → Lga4.d → Le48.a() → Lha4.<init>` is confirmed locally. The returned `Lm48;` reaches `Lha4` constructor argument word 3. This is not yet joined by object identity to the `Lga4` projected in `Lo4y.c` and passed to `Lnro`.
- **Track identity:** `Lwzi;` parameters in `Lo4y.a/c` are not traced to the exact `Lnro` first argument or to the selected Track/MediaItem/Descriptor/selection epoch. No active `Lnro` caller or pre-decoder boundary is proven.

| Candidate | Current verdict |
|---|---|
| `Lo4y.a` | Strong local producer-return may-flow; `Lkq7 ↔ Le48`, selected item and runtime call UNKNOWN |
| `Lo4y.c` | Stronger `Lga4` structural candidate with local `Lha4` path; wrapper identity and runtime call UNKNOWN |
| `Lo4y.b` | `Le48` reaches `Luiq.<init>` at `v7`; no flow to `Lnro` slot `v5` |
| `Lal8.c`, `Lmro.c` | Factory-slot coordinates only; origins UNKNOWN |

Do not merge `Lo4y.a` and `Lo4y.c`: they are distinct routes. No hook selected, no Proxy activation, no APK, no BETA74/runtime change. Full trace and exact register evidence are in [the architecture handoff](A1-CHROMASYNC-DATASOURCE-ARCHITECTURE-HANDOFF-20261201.md), section 18.


## Signed bounded gap audit — CI #46833517104 (historical snapshot; superseded by CI #46836625121)

All five publisher-signed ARM64 #170gpr splits verified. Only sanitized JSON artifact #15581795313 retained; no APK/XAPK/DEX binaries retained. See section 20 of the architecture handoff for exact evidence and limits.

### Type contracts

| Type | Contract | Result |
|---|---|---|
| `Lkq7;` | `Le48;` | ASSIGNABLE_BY_DEX_HIERARCHY |
| `Lga4;` | `Le48;` | ASSIGNABLE_BY_DEX_HIERARCHY |
| `Ldl8;` | `Le48;` | ASSIGNABLE_BY_DEX_HIERARCHY |

### Updated candidate matrix

| Candidate | Selected-item input | Factory route | Current assessment |
|---|---|---|---|
| `Lo4y.a` | `Lwzi` entry register v13; no local alias flow to `Lnro` first argument observed | `Lcq7.D → Lkq7 → Lnro` Factory slot v5; exact type compatibility now proven | Compatible Factory candidate; selected Track and active call UNKNOWN |
| `Lo4y.c` | `Lwzi` local CFG may-flows to `Lnro` first argument at ordinal 51 | Returned wrapper field cast to `Lga4` may-flows to Factory slot v2 at the same ordinal | At this earlier audit the constructor field join was pending; section below now confirms it. Active call remains UNKNOWN |
| `Lo4y.b` | Not joined | `Luiq.<init>` receives `Le48` in v7; no flow to `Lnro` slot v5 | Not selected |
| `Lal8.c`, `Lmro.c` | Not joined | Constructor slot coordinates only | Not selected |

### Additional evidence

- `Lcq7.i0` is directly called by `Lo4y.c` and `Locv.i0`.
- Its bounded window creates `Lga4`, moves it into a wrapper constructor argument, then returns that wrapper. The exact wrapper constructor field store was not in the retained report.
- `Lga4.b/c → Lga4.d → Lha4` is a confirmed local DataSource chain.
- `Lnro` direct superclass is `Le93;`; transitive MediaSource/prepare binding is still UNKNOWN.
- No hook selected, no runtime source selection proven, no pre-decoder boundary proven, Proxy dormant, BETA74 unchanged.

The old constructor-handoff analyzer stopped at an earlier branch before `Lga4` allocation. A branch-aware constructor/field analyzer is now unit-tested in CI #46834613515 and #46834832609 (28 + 16 tests, both SUCCESS), but has not yet been run against the signed source. A further signed acquisition is covered by the standing owner authorization; no per-run approval is required.

## Signed wrapper Factory-field join — CI #46836625121 (02.12.2026)

- Exact #170gpr ARM64 acquisition succeeded once; all five publisher-signed splits verified. Only sanitized JSON artifact #15582701564 retained. The one-shot workflow is now CONSUMED; DISABLED.
- Download-free preflight passed 28 real-caller + 16 Factory/DataSource tests.
- `Lcq7.i0` creates `Lga4`, passes it as constructor argument word 2 to the wrapper constructor (register `v2`), and returns that constructor receiver (`v4`) at ordinal 44.
- The exact wrapper constructor stores its Factory parameter (`v2`) onto `this` (`v0`) with `iput-object`. Opaque constructor token: `a27e854095ba3424ecbf`.
- `Lo4y.c` calls `Lcq7.i0` at ordinal 2, receives wrapper in `v8`, and reads the same field at ordinal 4. Producer and consumer field token match exactly: `7af6e64709b40e91beab`.
- The field is cast to `Lga4`; bounded method-local CFG may-flow reaches `Lnro.<init>` Factory argument word 2 / `v2` at ordinal 51. Separately, `Lo4y.c`'s `Lwzi` input register `v10` may-flows to the first constructor argument at the same callsite.

**SAME_RETURNED_WRAPPER_FIELD_SLOT_JOINED**

| Proof item | Result |
|---|---|
| Factory passed into returned wrapper constructor | Confirmed |
| Factory parameter stored on wrapper `this` | Confirmed |
| Exact field identity matches `Lo4y.c` read | Confirmed |
| Same field value may-flows to `Lnro` Factory slot | Confirmed |
| `Lwzi` input may-flows to same `Lnro` callsite | Confirmed |
| Active playback invocation / selected Track identity | UNKNOWN |
| Exact Factory → DataSource object identity | UNKNOWN |
| `MediaSource → prepare` / decoder boundary | UNKNOWN |

**Decision:** `Lo4y.c` is the strongest paired structural candidate, but it is not yet a selected hook. Next trace its callers and the origin of its `Lwzi` argument, then connect `Lnro` to `Lga4.d → Lha4` and the pre-decoder prepare boundary. This requires another signed-source acquisition, which is already covered by the standing owner authorization. Use a new repeatable/bounded workflow; do not ask for per-run approval. Proxy dormant; BETA74 unchanged.

## Signed caller + Factory + player-boundary continuation — 2026-12-02

CI #46847307089 / artifact #15587142396 verifies five official ARM64 splits and scans all six DEX.

- All five direct Lnro.<init> callers are confirmed: Lal8.c, Lmro.c, Lo4y.a, Lo4y.b, Lo4y.c. The three Lo4y.a/b/c paths all occur inside Llky.invokeSuspend; do not select one solely from the strongest local flow.
- URI provenance: Lw4y.z(Uri) → Lglz; the URI is nested in Lozi inside a Lwzi object. The relevant Llky field store/read is joined by exact identity token. This ties the path to a particular URI-bearing Yandex object, but does not yet prove current queue-item identity.
- **Exact Factory object use:** Lnro.<init> stores its Le48 argument; Lnro.o reads the exact same field (token 2edd230a807c98aeb9d3) and calls Le48.a on that object. The call returns Lm48.
- Lga4 implements Le48; Lga4.d calls Le48.a and constructs Lha4; Lha4 → Lm48 → Lv38 is the current Yandex-side read-source chain.
- Lnro → Le93 → Lt9j is the current Yandex-side source chain. Direct Media3 MediaSource / DataSource assignability was not established.
- Lgyi.T0 calls Android MediaController.TransportControls.prepare and play/prepare-from-URI/search/mediaId commands. This is not the decoder prepare boundary. No relevant setMediaSource chain has yet been proven.

**Decision remains NO-GO for hook selection.** Next trace Lt9j implementors to the actual Media3/ExoPlayer source adapter and Lv38 implementors to the DataSource contract; then join the exact source to the real player setter/decoder prepare. Prove selected Track/MediaItem identity and compare all five callers. No Proxy integration or APK yet. BETA74 and BETA48 NAV68 remain untouched.
