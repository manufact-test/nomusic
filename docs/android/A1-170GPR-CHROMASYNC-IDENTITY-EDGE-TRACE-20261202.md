# CELIKOM Android A1 — bounded ChromaSync identity-edge trace (#170gpr, 2026-12-02)

## Purpose

This pass adds a bounded, instruction-level static trace for the remaining ChromaSync → Yandex #170 identity/source edges. It is not a new broad DEX census and does not select a hook. The ChromaSync Clone 3.0.1 reference and the existing #170 crosswalk remain the project north star.

## Implementation added

- Analyzer: `android/native-yandex-hooklab/audit_native_170gpr_chromasync_identity_edges_arm64.py`.
- Tests: `android/native-yandex-hooklab/tests/test_native_170gpr_chromasync_identity_edges.py`.
- CI: `.github/workflows/android-a1-170gpr-chromasync-identity-edge-trace.yml`.
- The registered signed-source workflow also gained a dedicated `focused-chromasync-identity-edge` job, gated by the `[chromasync-edge]` trigger commit. The pre-existing Lo4y job is skipped for this trigger to avoid repeating its broad trace.
- The analyzer is pinned to the already-audited publisher-signed Yandex Music 2026.10.3 #170gpr ARM64 package (versionCode 24026531). It verifies all five official splits, parses the six DEX files, and emits only sanitized class/method/instruction evidence. It does not emit URLs, media, private strings, publisher binaries or DEX bytes.
- The focused pass traces selected methods around `Lal8.c`, `Lezi.a`, `Lm98.i`, `Lyzt.U`, `Ls93.M0`, `Lgdj.o/D`, plus the exact `Lh5v` timeline interface implementors.

## What the first two signed runs established

Runs:
- [#46941196635](https://github.com/manufact-test/nomusic/actions/runs/46941196635) — new focused workflow, run 1.
- [#46941711672](https://github.com/manufact-test/nomusic/actions/runs/46941711672) — new focused workflow, run 2.
- [#46942407530](https://github.com/manufact-test/nomusic/actions/runs/46942407530) — registered signed-source workflow, run 31; focused job executed, broad Lo4y job was skipped as intended.

For all three runs, the following stages succeeded:
- Python compile and the six focused unit tests in the first two runs;
- acquisition of the pinned publisher package;
- verification of all five signed ARM64 splits;
- parse of all six DEX files;
- focused trace completed and wrote its sanitized JSON report.

The focused analyzer reported:
- `signed_split_count = 5`;
- `signed_dex_count = 6`;
- `focused_method_count = 112`;
- `focused_instruction_count = 2198`;
- `timeline_implementor_count = 13`.

**Important CI status:** all three workflow runs are still marked FAILURE because the final report validator asserted a specific `Lgdj.D` field write with type `[Lh5v;` and role `INSTANCE_WRITE`. That assertion did not match the emitted trace. This is a validator assumption failure after the analyzer completed; it is not evidence that the publisher download, signature verification, DEX parsing or trace execution failed. Do not mark the focused CI green yet.

The failed runs did not retain the report because artifact upload was originally conditioned on job success. A later workflow edit changed the validator to print a sanitized router-shape summary and changed report upload to `if: always()`, so the next run should retain the JSON even if a subsequent assertion fails.

## Follow-up code edits after those runs

After run #46942407530:
- The brittle exact `Lgdj.D` field-write assertion was removed.
- The workflow now prints the observed `Lgdj.D` field operations and array operations in `Lgdj.o` / `Lal8.c`, using sanitized descriptors only.
- The first follow-up edit was incomplete: the standalone workflow still had a success-only upload, and the registered workflow still had both the obsolete field-write assertion and a success-only upload. Both workflows were corrected after live inspection; the registered validator now expects an `[Lh5v;` field read plus an array-element write, and both artifact steps use `always()`. The repair commits are `be42842601811ddb12d6d6a3ccb65cbeac4311b4` and `2a49fbbba1741d19a4ddbcedfd03de88d1b78886`; no signed-source rerun was triggered.
- The DEX field-opcode table was completed through `0x6D` (including the final two static field write opcodes).
- A unit test was added for `0x6C` and `0x6D`.

These follow-up edits are present in the current branch checkpoint, but **their CI validation is not yet confirmed**. Verify the live branch and latest workflow runs before relying on them.

## What this trace does not prove

The analyzer is static. Its successful execution is not proof of runtime playback selection.

Still open:
1. Same-object identity from current-item `Ls93.M0()` Wzi to the Wzi passed into the source setter.
2. Which side of the proven `Lnzi.equals()` branch `Lal8.c(Wzi)` takes for the current Track: original Wzi or reconstructed Wzi through `Lezi.a()`.
3. Which child actually supplies the current audio stream after `Lgdj.o()` fans out all child periods and `Ledj.a()` routes `MediaPeriod.selectTracks`.
4. Which exact child Factory is selected at runtime and which DataSource instance receives the first active open/read.
5. The selected Track/queue/local-file binding equivalent to ChromaSync's `rr.a` / `tm` / `qr` / `ly` identity bridge.
6. A continuous active selected-source → DataSource → MediaPeriod → SampleStream/Extractor → audio Renderer → DecoderInputBuffer boundary.

Therefore:
- No hook is selected.
- No ChromaSync Proxy is activated.
- No owner APK is built.
- No Android runtime code is changed.
- No owner phone is touched.
- BETA74 remains the runtime baseline; archived BETA48 NAV68 remains untouched.

## Next bounded action

1. The latest focused run #46949911106 is SUCCESS; its sanitized artifact #15641324900 has been inspected. Do not repeat the signed-source acquisition or broad six-DEX scan.
2. `Lgdj.o()` is a fan-out builder for all child periods; the later `Ledj.a()` `selectTracks` path maps group/stream identity to child index. The exact runtime child remains UNKNOWN.
3. Continue only the missing joins: current-item M0 Wzi → setter Wzi; conditional setter Wzi → inner Factory input; runtime TrackGroup/SampleStream → child; selected child → first active Factory/DataSource open/read.
4. Keep the ChromaSync queue/file identity bridge and strict selected-stream → decoder boundary as explicit open requirements. Do not guess or select a HookSpec.
5. Keep the ChromaSync role crosswalk current. No implementation or APK until the selected binding and strict pre-decoder boundary are proven.

## Current code checkpoint

- Branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`.
- Analyzer and workflow follow-up commits are recorded in the live branch history; always verify the current HEAD before continuing.
- Android runtime baseline: BETA74 `1fab69ed64c83f393879b4d0fb94bf1b0eb79604`.
- BETA48 NAV68 positive archive: preserve untouched.


## Retained-artifact reconciliation and workflow repair — 2026-12-02

### Actions result

- Live branch HEAD at the initial verification was `0794022189a07b911f57f0d6f54c6eb1de9d02ec`.
- After the original three red runs, three later focused runs succeeded: #46948783902, #46948801854 and #46949911106. The latest #46949911106 produced artifact #15641324900.
- The original runs #46941196635, #46941711672 and #46942407530 have zero artifacts; the #46942407530 log confirms the obsolete `Lgdj.D` field-write assertion failed after the analyzer completed.
- The latest successful #469499 run passed the analyzer/test/validator path and retained sanitized JSON. It ran before the final workflow-hardening commits.
- The registered workflow and standalone focused workflow were then repaired: the validator checks the observed `[Lh5v;` field read plus array-element write, and both artifact upload steps use `always()`. The standalone workflow no longer self-triggers on a workflow-only edit. These later workflow edits are not yet CI-confirmed.
- The #469499 Actions job had already executed its configured signed-source acquisition. This continuation did not manually download the publisher package or launch another signed-source run.

### Evidence recovered from already-saved artifacts

CI #29 artifact #15607792063, CI #26 artifact #15598775487 and focused artifact #15641324900 were downloaded and inspected. Only sanitized reports were retrieved by this continuation; the #469499 workflow itself had performed its configured signed-source acquisition before artifact retrieval.

- `Lgdj.D`: reads the `[Lh5v;` field token `dc5305c26674600f22ed`; at PC 73 it writes an element into that array. The index comes from `Integer.intValue()` at PC 69; the value is parameter 2 (`Lh5v;`).
- `Lgdj.o()`: iterates the entire `[Lt9j;` source array, resolves each corresponding timeline child, calls `Lt9j.o(...)` for every child, stores every returned `Lv1j` period and constructs one `Ledj` composite period. It does not choose one active child.
- `Ledj.a()`: the CI #29 callsite summary shows child-period `Lv1j.a([Liyc;[Z[Ltuq;[ZJ)J` calls at a dynamic index, matching `MediaPeriod.selectTracks`. `Ledj.e()` populates a HashMap mapping composite/wrapper `Lajv` TrackGroups to underlying child `Lajv` TrackGroups; `Ledj.a()` maps the selected group back to the child group. An IdentityHashMap maps SampleStream object identity to child index.
- `Lal8.c()`: the argument register passed to inner `Lq9j.c(Wzi)` merges the original method parameter and the return of `Lezi.a()`. At PC 164, `if-nez` on `Lnzi.equals()` either jumps to PC 180 and preserves the original Wzi or falls through to `Lwzi.a() → Lezi.a()` and passes a fresh Wzi.
- CI #26 still provides zero same-object witnesses from current-item `M0()` to setter Wzi.

The static child/TrackGroup/SampleStream routing mechanism is identified, but the actual child supplying the current audio stream remains UNKNOWN. The active child → first Factory/DataSource open/read, ChromaSync queue/file identity bridge and strict selected-stream → decoder boundary remain open.

## Latest successful focused trace and composite-period selection — 2026-12-02

### Run and artifact

- Focused run #46949911106 completed **SUCCESS** on head `729c1fe9f0738e110f02dd021f86bc5337d87b5a`.
- Sanitized artifact #15641324900 was downloaded and parsed. It contains 112 method traces / 2,198 instructions across six DEX and 13 timeline implementors; five signed splits were verified.
- The run's Actions job performed its configured signed-source acquisition before the artifact was retrieved. No additional package download or new run was initiated by this continuation.
- Subsequent workflow-hardening commits `be42842601811ddb12d6d6a3ccb65cbeac4311b4` and `2a49fbbba1741d19a4ddbcedfd03de88d1b78886` correct the D-field/array-write validator and make both focused uploads use `always()`. The four new structural assertions were replayed against artifact #15641324900 and all passed; the workflow edits themselves are not yet CI-confirmed.

### Corrected child-selection model

- The new raw trace confirms that `Lgdj.o()` loops from child index 0 to the length of the `[Lt9j;` source array, resolves each child timeline's period identifier and calls `Lt9j.o(...)` for every child. It stores all returned `Lv1j` periods and constructs one `Ledj` composite period.
- Thus `Lgdj.o()` does **not** choose one active child. It constructs the full child-period set.
- The retained CI #29 callsite summary shows the later `Ledj.a()` method calling `Lv1j.a([Liyc;[Z[Ltuq;[ZJ)J` on child periods at a dynamic index. This is the `MediaPeriod.selectTracks` stage.
- `Ledj.e()` populates `HashMap` field token `e9e861e12f5a01b44cef` with composite/wrapper `Lajv` TrackGroup → underlying child `Lajv` TrackGroup mappings. `Ledj.a()` looks up the selected group object returned by `Liyc.o()` to map it back to the child group. An `IdentityHashMap` field token `c921a6d9531ab5f4af41` maps SampleStream object identity to child index.
- The static routing algorithm is proven. The runtime TrackGroup/SampleStream that selects the current audio child is not present in the static artifact; actual child remains UNKNOWN.

The current-item M0 → setter same-object edge, active child → first Factory/DataSource open/read, ChromaSync queue/file identity bridge and strict selected-stream → decoder boundary remain unresolved.


## Latest successful expanded trace: engine → composite timeline → current-item Wzi — 2026-12-02

### CI and artifact

- Focused signed run [#46958404338](https://github.com/manufact-test/nomusic/actions/runs/46958404338) completed **SUCCESS** on source head `7f33b2a63c8917cd8222e8bddab4ff71f9b4a34b`.
- Sanitized artifact: `#15645969107`, `celikom-a1-yandex-170gpr-chromasync-identity-edge-trace`.
- 10/10 focused unit tests passed; all five publisher-signed ARM64 splits verified; all six DEX parsed.
- Expanded trace: 171 selected methods / 4,943 instructions; 13 timeline implementors. The report identifies `Lfxc` as a concrete `Lc0n` implementor and `Lexc` as a concrete `Laaj` implementor.
- No publisher APK/XAPK/DEX was retained; owner phone untouched; CELIKOM runtime unchanged.

### Newly joined static object path

The expanded report #15645969107 was reconciled with the already-saved CI #29 callsite/field-origin artifact #15607792063. Together they prove this static path:

1. `Lyzt.M0()` reads its `Lfxc` engine field and invokes `Ls93.M0()` on that same receiver. `Lro7.M0()` reaches the same engine through its `Lyzt` delegate.
2. `Ls93.M0()` calls the `Lc0n.W()Lh5v;` interface method on the engine. `Lc0n.W` is an interface declaration, not a concrete method body. The concrete implementation for `Lfxc` is `Lfxc.W()`.
3. `Lfxc.W()` reads the engine's `Lvqm` field (field identity token `496dcb27f4676cd40d92`) and then reads the `Lh5v` field from that `Lvqm` object (token `9cb4472c83ec13c3c060`).
4. `Lfxc.H()` creates a `Lavn` composite timeline and passes that exact new object to `Lvqm.i(Lh5v)`. `Lvqm.i` passes the argument to `Lvqm.<init>`, which stores it in the `Lh5v` field `9cb4472c83ec13c3c060`. `Lfxc.K1` writes the returned `Lvqm` into the same engine field `496dcb27f4676cd40d92` that `Lfxc.W()` reads.
5. `Lfxc.k1()` creates `Liaj` wrappers; `Liaj.<init>` creates and stores `Lwmi`. It then creates `Lexc`, whose constructor stores that exact `Lwmi` and reads its `Lumi` field (token `b876c9daf4082e121f5b`) into `Lexc`'s `Lh5v` field (token `8c6df165014b02f63537`). `Lexc.a()` returns that same field.
6. `Lfxc.k1()` adds `Lexc` wrappers to the engine's `ArrayList` field (token `b55473303d3aad854cd8`). `Lfxc.H()` passes that same list field to `Lavn.<init>(ArrayList, Lbns)`. The constructor iterates the `Laaj` children, calls `Laaj.a()`, and stores each returned `Lh5v` child in its child array. `Lexc` is a concrete `Laaj` implementor, so the list includes the `Lumi` timelines exposed by the source wrappers.
7. `Lavn.m()` computes a child index through `Lxkw.d([IIZZ)I` (which uses binary search over the composite mapping array), reads the `Lh5v` child at that dynamic index, and invokes `Lh5v.m(...)` with the same `Lg5v` holder. `Lumi.m()` delegates to its stored `Lh5v` child; the initial `Lwmi` construction creates `Lvmi` from its Wzi. `Lvmi.m()` reads its Wzi field (token `61d363fdedd8fd0c449f`) and passes it to `Lg5v.b()`; `Lg5v.b()` writes the incoming Wzi to token `34322aa1892b4c1e932f`, which `Ls93.M0()` reads after the child call.

This closes the **static engine → Lavn composite timeline → child-dispatch → Wzi-holder path**. It is materially stronger than the previous isolated `Ls93.M0` and `Lwmi/Lumi` candidates.

### Remaining limits — still NO-GO

- `Lavn.m()` chooses a child by a dynamic period/mapping index. The artifact does not identify which `Lexc/Lumi` child is selected for the owner's current Track/session.
- `Lwgz.D → Lwmi.G` can replace the `Lumi` delegate after source preparation; the active post-callback delegate for the selected child is not proven.
- The Wzi passed to `Lyzt.U()` comes from its own method parameter via `Lro7.U()`; no same-object witness connects that setter parameter to the Wzi returned by `Ls93.M0()`. Keep `M0 Wzi → setter Wzi` **UNKNOWN**.
- `Lal8.c(Wzi)` may pass either the original Wzi or a reconstructed Wzi from `Lezi.a()`; the branch taken for the current Track remains unknown.
- `Ledj.a()` still resolves the active MediaPeriod child from runtime TrackGroup/SampleStream identity. That selected child is not joined to the `Lavn.m()` timeline child or to its active Factory.
- Active child Factory → first DataSource instance/open/read, ChromaSync Track/queue/local-file identity bridge, and strict selected-stream → renderer/decoder boundary remain unproven.

No HookSpec is selected, no Proxy is activated, no APK is built, and no Android runtime code is changed. BETA74 remains the runtime baseline; preserve BETA48 NAV68 untouched.

## Latest successful setter/source-wrapper identity trace — 2026-12-02

### Reproducible CI evidence

- Focused signed run [#46966328747](https://github.com/manufact-test/nomusic/actions/runs/46966328747) completed **SUCCESS** on code checkpoint `b71728827516c9f8ec491db2b948db63bb3740aa`.
- Sanitized artifact: `#15654275911`, `celikom-a1-yandex-170gpr-chromasync-identity-edge-trace`.
- CI: **14/14 unit tests passed**; all five publisher-signed ARM64 splits verified; all six DEX parsed.
- Focused coverage: **132 methods / 4,254 instructions / 13 timeline implementors**. This is a bounded trace, not a broad DEX census.
- The run uploaded only the sanitized JSON artifact. Publisher APK/XAPK/DEX were not retained or uploaded; owner phone untouched; CELIKOM runtime unchanged.

### Newly proven setter-source object continuity

The retained trace now gives an exact register-level join through the player setter:

1. `Lyzt.S0(Lt9j)` invokes `Lyzt.f1(Lt9j, Class) → Lwxo`.
2. The call's `move-result-object` writes the returned `Lwxo` into register v2.
3. `Lyzt.S0` reads its `Lfxc` engine field and calls `Lfxc.S0(Lt9j)` with that same v2 register. Thus the exact wrapper returned by `f1` is the object passed into the concrete engine setter; this is a same-object witness, not merely a matching type or nearby call.
4. `Lwxo.<init>` stores the exact incoming `Lt9j` in its field. `Lwxo.e()`, `Lwxo.s()` and `Lwxo.o(...)` each read that same field and delegate to the corresponding method on the stored `Lt9j`.
5. Therefore the setter's `Lwxo` is a transparent source wrapper around one exact `Lt9j` source object, and the same wrapper object reaches `Lfxc.S0`.

The same bounded artifact re-traces the surrounding composition:
- `Lfxc.k1()` builds `Liaj → Lwmi → Lexc` wrappers; `Lexc.<init>` stores the exact `Lwmi` and its `Lumi` timeline, and `Lexc.a()` returns that stored timeline.
- The `Lavn(ArrayList, Lbns)` constructor calls `Laaj.a()` on each wrapper and stores the returned `Lh5v` timeline children.
- `Lavn.m()` still resolves a dynamic child index. This artifact does not identify which child supplies the owner's current Track.

### What this closes — and what it does not

**Closed:** the setter-side source object is now continuous from `Lyzt.S0`'s wrapper construction into the same `Lfxc.S0` call, and the wrapper delegates to its exact stored `Lt9j`.

**Still UNKNOWN / NO-GO:**
- same-object identity between the current-item `M0()` Wzi and the Wzi passed into `Lyzt.y/U`;
- which `Lavn` timeline child is active for the owner's current Track, including any post-prepare `Lwmi.G` delegate replacement;
- which `Ledj` MediaPeriod child is selected by runtime TrackGroup/SampleStream identity, and its join to the active Factory/DataSource first open/read;
- ChromaSync-equivalent selected Track → queue item → local-file identity binding;
- strict selected-stream → renderer/decoder boundary.

No HookSpec was selected, no Proxy was activated, no APK was built and no Android runtime code changed. BETA74 remains the runtime baseline; archived BETA48 NAV68 remains untouched.


## Retained-artifact reconciliation: exact M0 → setter identity gap — 2026-12-03

### Scope and inputs

This is a narrow re-analysis of the already-retained sanitized artifacts only. No publisher Yandex package was downloaded again, no six-DEX census was rerun, and no Android/CELIKOM runtime was changed.

- Latest setter/source trace: artifact **#15654275911** (CI #46966328747).
- Expanded current-item/timeline trace: artifact **#15645969107**.
- Caller/register/field-origin census: artifact **#15607792063**.
- Earlier caller/Factory provenance cross-check: artifact **#15598775487**.

### Getter side — current-item Wzi

The latest register trace establishes:

1. `Lyzt.M0()Lwzi;` reads its `Lfxc` engine field and calls `Ls93.M0()Lwzi;` at PC 2; the returned object is moved into v0 and returned.
2. `Ls93.M0()` asks the engine timeline for the current child, then calls `Lh5v.m(ILg5v;J)Lg5v;`. The returned `Lg5v` is moved into v4.
3. At PC 24, `Ls93.M0()` reads the `Lwzi` instance field from that returned `Lg5v` holder and returns it.

Thus the getter result is the Wzi stored in the holder returned by the current timeline-child lookup. The dynamic `Lavn.m()` child index remains runtime-dependent.

### Setter side — Wzi parameter

The retained traces establish the other side independently:

- `Lro7.U(Wzi)` forwards its parameter unchanged to `Lyzt.U(Wzi)` at PC 9.
- `Lro7.y(Wzi,long)` forwards its parameter unchanged to `Lyzt.y(Wzi,long)` at PC 9.
- `Lyzt.U/y` pass that same parameter register into `Lq9j.c(Wzi)` at PC 5. The returned `Lt9j` then flows into `Lyzt.S0` or `Lyzt.V0`.

This proves parameter continuity from the `Lro7` entry method to the Yandex source router. It does **not** prove where the entry parameter was obtained.

### Exact missing caller/register edge

The #156077 caller census gives:

- Current-item M0 callsites: **24**.
- Setter callsites: **11**.
- Intersection of caller method identities: **0**.
- `m0_to_setter_identity_witnesses`: **0**.
- `same_player_receiver_witnesses`: **0**.

The only M0-produced Wzi field token found by the retained field-flow pass is `b7701b6578ebddcacf57`, written by `Lhln.<init>` from `Liln.M0()`. No setter-consumed field token matches it; `setter_consumed_field_tokens` is empty. This is not a same-object bridge.

A second setter-side route is visible in `Lzaj.f(Lc0n;Lz4j;)`:

1. It reads the `Lglf` list field of `Lz4j` (field identity token `65f9cc194d319589d19c`).
2. At callsite ordinals 15 and 29, `List.get(index)` returns an object.
3. The result is cast/typed as `Wzi` and passed at PC 34 to `Lc0n.U(Wzi)`, and at PC 62 to `Lc0n.y(Wzi,long)`.
4. The receiver of those interface calls is method parameter 0 (`Lc0n`); the retained evidence does not establish that its runtime implementation is `Lyzt`.

**The precise unresolved edge is therefore the origin of the elements in `Lz4j.Lglf` and the caller/dispatch edge into `Lzaj.f`.** The retained artifacts do not contain the constructor/field-writer chain for this `Lz4j` list or a caller record for `Lzaj.f`. The direct `Lro7.U/y` wrappers also have no recorded in-DEX callers in the retained Wzi callsite census; their upstream entry is outside the saved direct-call evidence.

### Minimal next trace — bounded, not executed

The saved JSON is sufficient to locate the missing edge but does not contain the publisher DEX instructions needed to resolve it. The original signed DEX was not retained in the artifacts. Because the instruction is **not to download Yandex again**, no new signed-source acquisition was started.

If the already-downloaded signed DEX becomes available without another acquisition, the only required trace is:

1. The constructor and writes of `Lz4j.Lglf`, plus list `add/set` sites that populate it.
2. The direct, method-handle/`invoke-custom`, or callback caller that enters `Lzaj.f`.
3. The exact list-element register at PC 34/62 back to its producer; compare that origin with the Wzi returned by `Lyzt.M0`/the `Lg5v` holder.
4. Only if that route does not explain `Lro7.U/y`, resolve the external/public ExoPlayer entrypoint that supplies their Wzi parameter.

Do not broaden this into another six-DEX census. Do not infer identity from equal type, URI, title, or matching field shapes. If the origin is a new/reconstructed Wzi, record that as a negative identity result.

### Gate status

- Current-item M0 → Wzi holder: **STATICALLY PROVEN**.
- Setter Wzi parameter → `Lq9j.c`: **STATICALLY PROVEN**.
- M0 Wzi and setter Wzi are the same object: **UNKNOWN / NOT PROVEN**.
- Selected `Lavn` timeline child and selected `Ledj` MediaPeriod child joined to the active Factory/DataSource first open/read: **UNKNOWN**.
- ChromaSync Track → queue item → local-file identity: **OPEN / MANDATORY**.

No HookSpec selected, Proxy activated, APK built, Android runtime changed, or owner phone touched. BETA74 remains baseline; BETA48 NAV68 remains untouched.
