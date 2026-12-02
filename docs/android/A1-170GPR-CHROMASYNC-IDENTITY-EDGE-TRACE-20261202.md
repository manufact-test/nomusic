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
