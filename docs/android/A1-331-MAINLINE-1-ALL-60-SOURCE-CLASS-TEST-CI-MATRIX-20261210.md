# A1-331 — MAINLINE-1 full compiled source-root audit: 60 Java classes

> **Текущая передача работы:** сквозная карта FileInfo/Cipher, Player controls и diagnostic/export path обновлена в [A1-337](A1-337-MAINLINE-1-MUSIC-AND-CONTROL-DISPATCH-MAP-20261210.md); актуальная точка и следующие действия — в [NEXT-CHAT.md](NEXT-CHAT.md). Этот файл сохраняет исторические доказательства; его старые next-step/HEAD инструкции не переопределяют A1-337 и главный регламент.

> **Приоритет 10.12.2026:** текущие цели, порядок работ и правила определяет [CELIKOM-A1-OPERATING-RULES-AND-ROADMAP-20261210.md](CELIKOM-A1-OPERATING-RULES-AND-ROADMAP-20261210.md). Технические факты этого документа сохраняются как исторические доказательства, но старые предложения о немедленной APK/диагностике/удалении применять только если они не противоречат главному регламенту. Ручной PASS альбома остаётся принятым; повторять его без регрессии не нужно.

Date: 2026-12-10. Branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`. Initial owner-audio baseline: `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261`. Source reference checkpoint: `d1e131bbf1a58db36d99948c74276969fb5a2619`.

**All classifications below are conservative and static. No source was removed and no user APK was built.** Primary 29-class matrix is in [A1-330](A1-330-MAINLINE-1-RUNTIME-DEPENDENCY-INVENTORY-20261210.md). This document completes the omitted second and third source roots, and separates branch source references from the owner phone's actual runtime.

## Build inclusion scope verified

Current `exit-callsite-witness-module/app/build.gradle.kts` compiles source roots:
- `pro.celikom.a1exitwitness`: **29** Java files (main class plus 28 support).
- `pro.celikom.yandex.nativehooklab`: **28** Java files; second declared LibXposed entrypoint `NativeHookEntry`.
- Authorized class-backed #120 integration: **3** Java source files `CelikomMode0SourceFirstChild120`, `CelikomOriginalFB0Factory120`, `CelikomLocalFB0DataSource120`.
- #170-only `CelikomLocalG73DataSource170` and `CelikomOriginalG73Factory170` explicitly excluded at build and JavaCompile stages.

**Total: 60 source-class candidates included by Gradle rules.** SourceSet analysis is not the final Dex/apk proof; inspect built APK before claiming effective removal/non-inclusion.

A repository-wide read-only enumerator, `ci/a1_mainline_runtime_inventory.py`, scans all git-tracked sources/config for 60 class names and records production files, tests, CI and potential reflection/string references. It explicitly never sets `UNUSED_PROVEN=true`. Four new regression tests were added and run with the existing JVM suite; [CI run 48408357030](https://github.com/manufact-test/nomusic/actions/runs/48408357030) passed the JVM job, including the expanded **29+28+3=60** inventory. ARM13 verdict must be checked separately.

## Second entrypoint / nativehooklab: 28 files

`production` is the number of **other tracked production files** mentioning the class, *not* a count of runtime invocations. The grouping is preliminary and does not permit deletion.

| Java class | Production-reference files | Preliminary classification |
|---|---:|---|
| `HookSpec` | 4 | #170GPR version gate; OBSERVABILITY/LEGACY_CANDIDATE |
| `Native120OwnerApprovedFileStore` | 2 | #120 source-first file store; LEGACY_CANDIDATE |
| `Native120SourceFirstAdapter` | 5 | #120 source-first adapter; LEGACY_CANDIDATE |
| `Native120WholeFileRangeMap` | 1 | Range reader support for old #120 route; LEGACY_CANDIDATE |
| `NativeActiveChildSelectionWitness` | 3 | Selected Child read-only observer; OBSERVABILITY/LEGACY_CANDIDATE |
| `NativeAuthorizedLocalAssetStore` | 1 | Old local-asset source route; LEGACY_CANDIDATE |
| `NativeCurrentSourceIdentityWitness` | 5 | Original source selected/current observer; OBSERVABILITY/LEGACY_CANDIDATE |
| `NativeDataSpecRangeReader` | 3 | DataSpec/data reader support; LEGACY_CANDIDATE |
| `NativeDeferredDataSourceFactory` | 4 | Old source/Factory path; LEGACY_CANDIDATE |
| `NativeEventOrderProbe` | 1 | Event order observer; OBSERVABILITY |
| `NativeExactTransferListenerBridge` | 1 | Old transfer/listener bridge; LEGACY_CANDIDATE |
| `NativeFactorySourceLineageWitness` | 2 | Original factory/source lineage; OBSERVABILITY/LEGACY_CANDIDATE |
| `NativeGrantContract` | **14** | **ACTIVE_REQUIRED shared grant validation**; never delete globally |
| `NativeHookEntry` | 4 | Second LibXposed entrypoint, pinned #170; OBSERVABILITY/LEGACY_CANDIDATE |
| `NativeKc6ReadWitness` | 3 | Original read observer; OBSERVABILITY |
| `NativeOriginalSelectedChildFactory` | 1 | Legacy Child factory source; LEGACY_CANDIDATE |
| `NativeOuterTimelineIndexWitness` | 1 | Original timeline read-only observer; OBSERVABILITY |
| `NativeOwnerConstructionWitness` | 1 | Owner constructor observer; OBSERVABILITY |
| `NativePlaybackStateProbe` | 1 | Read-only playback state witness; OBSERVABILITY |
| `NativePrePrepareAdmission` | 2 | Original source preprepare gate; LEGACY_CANDIDATE |
| `NativeProductionFactoryProxyGate` | **0** | HIGH-CONFIDENCE ORPHAN CANDIDATE; tests/config refs exist |
| `NativeProxyDataSourceFactory` | **14** | Shared DataSource factory support; LEGACY_CANDIDATE (multiple callers) |
| `NativeReaderExecutionWitness` | 1 | #170 reader observer; OBSERVABILITY |
| `NativeReplacementLifecycle` | 2 | Legacy lifecycle state machine; LEGACY_CANDIDATE |
| `NativeSourceDispatchWitness` | 1 | #170 source dispatch witness; OBSERVABILITY |
| `NativeSourceGate` | 7 | Legacy source path gate; LEGACY_CANDIDATE |
| `NativeSourceInstanceFence` | **0** | HIGH-CONFIDENCE ORPHAN CANDIDATE; tests/config refs exist |
| `NativeTrackIdentityGate` | 2 | Legacy exact-track admission; LEGACY_CANDIDATE |

**#170 specifics:** `HookSpec` locks runtime to Yandex `2026.10.3 #170gpr`, version code `24026531`. The current owner host is #120, and A1-329 reported `attach YES; target NO`. That means target hooks have not been verified to execute, not that `NativeHookEntry` is uninstalled or harmless. The first `Application.attach` hook is installed before host-version gating. Do not remove until that registration and shared references are accounted for.

## Authorized #120 integrations: 3 files

| Class | Production-reference files | Preliminary classification |
|---|---:|---|
| `CelikomLocalFB0DataSource120` | 2 | LEGACY_CANDIDATE: owned alternate DataSource support, not current FileInfo/Cipher replacement |
| `CelikomMode0SourceFirstChild120` | 2 | LEGACY_CANDIDATE: old mode-0 Child↔factory |
| `CelikomOriginalFB0Factory120` | 2 | LEGACY_CANDIDATE: old Factory |

All three remain linked through source-first helpers and have CI regression tests. Static presence is not runtime playback proof.

## Strong orphan candidates (not yet UNUSED_PROVEN)

1. `NativePcmProbe` — 0 production-reference files; 2 test files and 2 configuration paths. Historical BETA48 tone probe. The current module includes its source in the app.
2. `NativeProductionFactoryProxyGate` — 0 production-reference files; 1 test file and 3 configuration paths.
3. `NativeSourceInstanceFence` — 0 production-reference files; 2 test files and 2 configuration paths.

**Do not delete these classes/tests/CI yet.** Confirm there is no reflective use, manifest/entrypoint registration, dynamic loader or runtime entry and verify actual APK Dex inclusion. Mere zero references/counters are insufficient under owner instructions.

## Correlation: avoid the false “exact chain” claim

The previous A1-328 report says two sequences reached `AudioTrack.play` under unique 30-second candidates. That was a useful **temporal diagnostic association**, not a proven object-identity handoff. A1-329 proved why it can fail when three successful DTO patches overlap. The **audio itself is independently owner-confirmed**; we are trying to improve the trace, not to change successful decoding.

The exact `FileInfoPlaybackCorrelation.bindCipher(cipher)` function sees a `Cipher` object and a shared CELIKOM marker key; it **does not receive an exact DTO/TrackId reference**. All DTO rewrites install the same `CelikoCipherPassthrough.markerKey()` string. Hence neither marker-key equality nor a single “recent patch” can identify the originating track when multiple pending files are patched. An honest exact join requires an independently proven shared producer/callsite/object relationship at the signed #120 host boundary. The current available source is not enough to assert that relationship. Check existing signed #120 DEX/trusted owner CI analysis before designing the new hook; never change key, DTO URL, Cipher transform, decoder routing or output solely to make diagnostic correlation easy.

## Complete one-APK read-only diagnostic gate — before issuing any new owner APK

- **Stage one, no owner APK:** Source plus signed #120 callsite/DEX lineage analysis for the producer object holding FileInfo key, potential transfer into Cipher/key creation, and actual player control dispatch. If no shared object or trustworthy invariant emerges, record `EXACT_JOIN_BLOCKED` rather than guessing; determine whether runtime-only class/stack-shape probing can establish a concrete linkage safely.
- **Stage two, code one complete package:** In a single change set, add only verified low-volume observer hooks and explicit `REGISTERED / ENTERED / EXACT_LINK_PROVEN / UNBOUND / AMBIGUOUS` counters, the actual control invocation path, consolidated existing legacy cluster gate/read/write state, optional privacy-safe Metrica fingerprint, and export quality. Reuse A1-329's working diagnostics. No audio mutation and no hot-path file IO. Every observer must fail open for Yandex and fail closed for claims.
- **Stage three, gated APK:** JVM/static, module compile, owner signer and ARM13 before a single private **in-place** APK, not a series of diagnostic fragments. Keep file-info/Cipher/Codec/AudioTrack behavior byte-for-byte unchanged. No VPN changes.
- **Stage four, one short owner capture** on existing HONOR 50: “Как в 2010-м”, play, pause/resume, seek, optional Next/Previous, export TXT. Do **not** retest full album.
- **Stage five, cleanup:** Only after source+tests+runtime support `UNUSED_PROVEN`; remove entire dependent class/test/CI clusters with regression and ARM13 checks. No class in this matrix is currently classified `UNUSED_PROVEN`.

**Current state: static source/test/CI inventory finished and JVM checked; signed DEX object/callsite carrier audit, one comprehensive diagnostic APK, owner capture, runtime-proof cleanup remain OPEN.**

## CI-only signed DEX provenance preflight and infrastructure note

Checkpoint `86c87c87f8e4fecea4ad4d981ea43f845f432b86` adds `ci/a1_signed_120_cipher_callsite_audit.py` plus 3 synthetic instruction/graph tests; existing ARM13 workflow reads only the previously authorized pinned signed #120 XAPK to collect **fixed-category counts** for FileInfo field readers, SecretKeySpec constructors and Cipher.init callsites. This is read-only, no vendor symbols/URLs/keys dumped and no APK export. Intra-DEX graph reachability is only a static candidate; a DTO→Cipher object-identity relationship remains UNPROVEN until runtime lineage is established. JVM for [run 48409264412](https://github.com/manufact-test/nomusic/actions/runs/48409264412) is PASS; the signed-XAPK ARM13 preflight is not yet a confirmed result.

Earlier [run 48408010713](https://github.com/manufact-test/nomusic/actions/runs/48408010713) passed JVM but failed ARM13 redroid guest boot three times with `GUEST_EXITED_BEFORE_BOOT`, exit 129, before installing publisher app or testing audio. Classify `CI_INFRA_BOOT_FAILURE`, not audio regression and not a passed native gate. Other ARM13 runs have separate verdicts; never promote an in-progress run to PASS.
