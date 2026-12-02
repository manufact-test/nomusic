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
2. Whether `Lal8.c(Wzi)` passes that exact Wzi to the inner Factory or passes a reconstructed Wzi through `Lezi.a()`.
3. Which dynamic child index `Lgdj.o()` selects for the actual active playback period.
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

1. Check the actual branch HEAD and whether the follow-up CI run exists for the latest analyzer/test/workflow edits.
2. If the run exists, inspect its sanitized artifact even if validation is red. Do not redownload #170gpr or rerun a broad six-DEX scan.
3. Reconcile the observed `Lgdj.D` field operations and `Lgdj.o` array/index flow from the actual instruction report. Fix the validator to assert observed evidence, not force the expected field layout.
4. Continue only the exact identity edge needed to join the current-item Wzi, setter Wzi, dynamic selected child, and active Factory/DataSource. If static evidence cannot establish runtime selection, state UNKNOWN/NO-GO rather than guessing.
5. Keep the ChromaSync role crosswalk current. No implementation or APK until the selected binding and strict pre-decoder boundary are proven.

## Current code checkpoint

- Branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`.
- Analyzer and workflow follow-up commits are recorded in the live branch history; always verify the current HEAD before continuing.
- Android runtime baseline: BETA74 `1fab69ed64c83f393879b4d0fb94bf1b0eb79604`.
- BETA48 NAV68 positive archive: preserve untouched.


## Retained-artifact reconciliation and workflow repair — 2026-12-02

### Actions result

- Live HEAD before this documentation update was `0794022189a07b911f57f0d6f54c6eb1de9d02ec`.
- No focused identity-edge run exists after the follow-up analyzer/test commits. The latest relevant runs remain #46941196635, #46941711672 and #46942407530.
- All three have zero artifacts. The #46942407530 log confirms that the validator failed at the exact guessed `Lgdj.D` field-write assertion after the analyzer completed.
- The registered workflow and standalone focused workflow were both repaired. The registered validator now checks the observed `[Lh5v;` field read and object-array write rather than expecting an `INSTANCE_WRITE` of the array field. Both focused artifact upload steps now use `always()`. The standalone workflow no longer triggers on its own workflow-file-only edit.
- The repairs are not CI-confirmed. No new signed-source run was launched and no publisher package was re-downloaded.

### Evidence recovered from already-saved artifacts

CI #29 artifact #15607792063 and CI #26 artifact #15598775487 were downloaded and inspected. These are sanitized reports; the signed Yandex package was not downloaded again.

- `Lgdj.D`: reads the `[Lh5v;` field token `dc5305c26674600f22ed`; writes an element into that array. The index is produced by `Integer.intValue()`, and the value is parameter 2 (`Lh5v;`). This is an array-element write, not a field assignment.
- `Lgdj.o`: uses the same timeline-array field. It calls `Lh5v.b(Object)` on child timeline index 0, iterates with a dynamic index, calls `Lh5v.l(int)` on the timeline at that index, converts the returned object with `Lr9j.a(Object)`, then reads the child source from the `[Lt9j;` field at the same dynamic index and calls `Lt9j.o(...)`. The actual runtime index is not known.
- `Lal8.c`: the argument register passed to inner `Lq9j.c(Wzi)` merges the original method parameter and the return of `Lezi.a()`. The branch at PC 164 checks `Lnzi.equals()`: equality skips reconstruction and uses the original Wzi; the other path constructs a fresh Wzi through `Lezi.a()` and passes it to the Factory.
- `Lgdj.o` dynamic child selection is now statically understood more precisely, but it does not identify which child is selected in a real playback session.
- CI #26 still provides zero same-object witnesses from current-item `M0()` to the setter Wzi. The active child → first DataSource open/read and the strict pre-decoder boundary remain UNKNOWN.

Do not treat any of these static findings as runtime playback proof. Keep the ChromaSync queue/file identity bridge as a separate unresolved requirement.
