# A1-332 — MAINLINE-1 unified read-only diagnostic implementation

> **Текущая передача работы:** сквозная карта FileInfo/Cipher, Player controls и diagnostic/export path обновлена в [A1-337](A1-337-MAINLINE-1-MUSIC-AND-CONTROL-DISPATCH-MAP-20261210.md); актуальная точка и следующие действия — в [NEXT-CHAT.md](NEXT-CHAT.md). Этот файл сохраняет исторические доказательства; его старые next-step/HEAD инструкции не переопределяют A1-337 и главный регламент.

> **Приоритет 10.12.2026:** текущие цели, порядок работ и правила определяет [CELIKOM-A1-OPERATING-RULES-AND-ROADMAP-20261210.md](CELIKOM-A1-OPERATING-RULES-AND-ROADMAP-20261210.md). Технические факты этого документа сохраняются как исторические доказательства, но старые предложения о немедленной APK/диагностике/удалении применять только если они не противоречат главному регламенту. Ручной PASS альбома остаётся принятым; повторять его без регрессии не нужно.

Date: 2026-12-10; branch `experiment/android-a1-metrica-init-state-observer-arm13-20261112`. Initial inspected HEAD `ba6d13f37e29ab350f85addb5f31abcd0db88bf9`. Owner-accepted audio checkpoint **unchanged**: `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261`.

**Purpose:** honor owner's rule: audit all runtime code before a single comprehensive phone diagnostic, then retire only proven unused code/test/CI. Do not iterate multiple partial owner APKs.

## Static and JVM/ARM13 facts

- A1-330 + A1-331: initial compiled Java source roots contained **29+28+3=60 classes**. New pure-observer `MainlineAuditSummary.java` adds one, so now **30+28+3=61 source-class candidates**. Real APK Dex inclusion is checked separately, not guessed from source.
- Baseline source/test/reflection census passed [run #48408357030](https://github.com/manufact-test/nomusic/actions/runs/48408357030), including JVM and ARM13. Another run #48408010713 passed JVM, but ARM13 failed before installation at guest boot (three exit 129), a separate **CI infrastructure problem**, not audio regression.
- Read-only trusted #120 DEX topology scanner `ci/a1_signed_120_cipher_callsite_audit.py` checks FileInfo field consumers, `SecretKeySpec`, `Cipher.init` and 1–3 intra-DEX call edges without exporting vendor symbols/bytes/keys. First run #48409264412 failed `GateError` because `aapt`/`apksigner` had not yet been installed. CI step moved **after** signer tool setup at `31f7a737`; [run #48413947675](https://github.com/manufact-test/nomusic/actions/runs/48413947675) has confirmed the signed static-audit **step SUCCESS**. Static adjacency is **never** proof of an exact per-track object lineage.
- Current diagnostics JVM tests passed at `21ef0450`, [run #48414717376](https://github.com/manufact-test/nomusic/actions/runs/48414717376). The current compiled-module class inventory `ci/a1_mainline_packaged_class_inventory.py` and its negative tests were added in `b7ed06975d4caace7386869495946e6a8bb03f89`. Its complete JVM/ARM13/actual Dex verdict must be checked before release.

## What is new in the unified diagnostic owner TXT

`MainlineAuditSummary` is a pure-Java bounded in-memory observer. Four new lines are appended only during explicit owner export:
- `MAINLINE_AUDIT_PROOF`: says **exact DTO→Cipher object identity is NOT PROVEN**, previous correlation is temporally suggested only. Source-first build flag separately shown.
- `MAINLINE_AUDIT_CORE`: actual DTO patches, marker Cipher init, first **correlated** Cipher passthrough event, global codec configure/start/flush, AudioTrack play/pause/flush/stop/release, temporal vs unbound events.
- `MAINLINE_AUDIT_CONTROL`: registered `MediaSession.setCallback` hooks, real setter calls, registered callback methods and **actual** callback invocations per action (play/pause/seek/next etc). Zero callback calls is absence of evidence at this hook, **not** audio failure.
- `MAINLINE_AUDIT_LEGACY`: actual renderer attach, Stage B Exo opens, observed Child callbacks, deferred Factory attempts, **returns of a Child different from original**, alternative Exo open and positive alternative Exo reads. Existing source batch, PCM, native #170 summary sections are preserved. **Original reads and alternate bytes are never conflated.**

Runtime calls inserted in `ExitCallsiteWitness` are observers only: no changed source URL, signed grant, playback key, Cipher transform, MediaCodec format, AudioTrack bytes, seek, owner session, or network conditions. The extra counters run on already-observed hook boundaries and explicit export, not on normal per-byte PCM reads. New JVM test `MainlineAuditSummaryTest` verifies count semantics, unbound/temporal separation, real vs registered callbacks, alternate child/read witnesses and privacy-safe output. CI compiles/runs it alongside the old session and correlation tests.

## Remaining proof and safety gates before single owner APK

1. Check [current CI #48414812398](https://github.com/manufact-test/nomusic/actions/runs/48414812398): JVM PASS; compiled-module Dex inventory, ARM13 boot/publisher-first and signer results still pending at documentation time. Verify `MainlineAuditSummary` and both Xposed entrypoints are actually packaged and #170-only G73 files remain excluded.
2. Read completed static DEX topology result. Do not interpret common marker key / exact same stack family / temporal proximity as per-track identity. Only wire an exact DTO→Cipher join if actual #120 object/callsite provenance permits it; otherwise mark `EXACT_JOIN_UNAVAILABLE` and preserve UNBOUND without guessing. No unnecessary audio changes.
3. Review gaps once at scope level (especially `MediaSession` versus actual controls and Metrica `EXC_OTHER`). Do not invent extra invasive hooks without signed #120 callsite evidence. Keep one bounded export.
4. Only then **one** user-facing, in-place owner-only diagnostic APK via existing signed [export-mainline-1] workflow. Run existing JVM, static, Gradle module compile, ARM13, signed private APK/draft gate. Do not erase app data, retest album or change VPN.
5. Owner one short capture: existing «Как в 2010-м», play → pause/resume → seek, optionally one Next/Previous, export TXT. Compare counters with current static source matrix.
6. Retire only provably unused dependency clusters, not whole mixed classes (`NativeOwnerControlPlane`, `NativeTrackIdBetaPolicy`, `NativeHookEntry`). Strong source-orphan candidates: `NativePcmProbe`, `NativeProductionFactoryProxyGate`, `NativeSourceInstanceFence`; all still **NOT** `UNUSED_PROVEN`. Remove associated tests and CI only with a proven deletion, separately gated.

**Status at this checkpoint:** static audit and runtime observer modifications done, source-correlation proof remains incomplete, 61-class compiled Dex and ARM13 verdict pending. No APK export or source removal claimed.


## Stable owner diagnostic marker

The single combined owner capture is tagged \`MAINLINE_1_COMPREHENSIVE_READONLY_AUDIT_20261210\` in the TXT. This replaces the old 2026-12-09 marker **for diagnostic identification only**; audio/grant/DTO/Cipher behavior is unchanged. The bounded Metrica unknown-site fingerprint \`METRICA_UNKNOWN_SITE\` is sampled for at most the first eight MUSIC_APP \`EXC_OTHER\` occurrences and contains only a hash of class+method, no raw message or stack trace.


## Explicit owner-export gate attempt

One owner draft export was requested at commit \`f271e76253b658b602851fea5fc902bf5ea197f0\` using [run #48415788877](https://github.com/manufact-test/nomusic/actions/runs/48415788877). Its JVM Stage B regression halted before ARM13/APK because **two tests still asserted the old 2026-12-09 diagnostic build label**. This is a stale diagnostic test fixture, not runtime audio evidence. Both assertions are updated to the 2026-12-10 comprehensive marker in the next commit. No owner APK was created from the failed run; repeating the gated build does not use up an owner capture.

## Comprehensive owner export attempt — source checkpoint 42fa716a

The single comprehensive export is requested at source commit `42fa716aaf6769a11b2cd6891d86dbac03cac3f3`, [workflow #48415996568](https://github.com/manufact-test/nomusic/actions/runs/48415996568). Full JVM job **PASS**. Native ARM13/signing/draft release are **IN PROGRESS** at this write; no download URL or acoustic PASS can be claimed. The prior `f271e762` attempt stopped at two outdated Stage B marker assertions before ARM13; corrected at 42fa. Intended draft asset `CELIKOM-A1-MAINLINE-1-COMPREHENSIVE-AUDIT-HONOR50-20261210.apk`; SHA256 and provenance from CI only after native success. Network/VPN unchanged and no album retest; no code deletions until complete owner TXT.

## Actual signed #120 DEX static topology result

Successful signed-XAPK audit run [#48413947675](https://github.com/manufact-test/nomusic/actions/runs/48413947675) examined **6 DEX files and 254,355 code bodies** (0 undecoded). Fixed-category role counts: FileInfo field 10, FileInfo method 1, SecretKeySpec constructors 21, Cipher.init 30, Cipher transform 29. One body referenced both FileInfo and a key constructor; 11 bodies referenced key constructor and Cipher.init. **No FileInfo→Cipher 1-, 2- or 3-hop same-DEX call-graph route** was found. This is an absence of an identified static direct path under that analyzer (not proof of impossibility); cross-DEX and runtime object identity were not established. Cipher→track remains UNBOUND/AMBIGUOUS without a proven carrier. No playback mutation.

## Single consolidated export checkpoint

Source checkpoint `c9cf53cc531cd7f7f4a1e360da35f31a6277e8c1`: [run #48416781371](https://github.com/manufact-test/nomusic/actions/runs/48416781371) JVM **PASS**, ARM13 pending. The previous #48415996568 was stopped by two *other* stale postlogin test marker assertions in a native CI stage (no owner APK). Both assertions were updated. A new complete active-test-tree old-marker scanner and regression tests were added and passed to prevent further one-by-one marker breaks. Comprehensive APK is still not generated; retain the owner-once requirement and post-runtime cleanup gate.
