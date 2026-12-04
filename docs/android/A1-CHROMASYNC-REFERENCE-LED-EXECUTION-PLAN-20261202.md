# CELIKOM Android A1 — ChromaSync reference-led execution plan

> **АКТУАЛЬНЫЙ ПРИОРИТЕТ 04.12.2026 — #120 INTEGRATION, #170 ТОЛЬКО REFERENCE.** [План №204](A1-204-ONE-APK-120-BASE-170-REUSE-ROADMAP-20261204.md), [первое сообщение №205](A1-205-NEXT-CHAT-START-120-20261204.md) **заменяют все ниже расположенные “next steps #170” в этом историческом документе**. Использовать восстановленные ChromaSync Chain mode 0/1/2, собственные #170 identity/read/fallback regressions и точный verified #120.1gpr ABI. **Встроенный competitor origin.apk — отдельно подписанный сторонний clone**, а не издательский оригинал. BETA75 legacy host SIG level2 означает только ранее наблюдавшийся запуск, не готовую production архитектуру/аудио. Не переносить классы #170 напрямую в #120; не публиковать APK без HOST-0/19 proof gates.

> **PRIORITY UPDATE 2026-12-03 — authoritative 19-task PRE-APK gate:** [A1-CHROMASYNC-19-TASK-PRE-APK-RELEASE-GATE-20261203.md](A1-CHROMASYNC-19-TASK-PRE-APK-RELEASE-GATE-20261203.md). This older 2026-12-02 analysis plan remains **historical research evidence**. The latest owner BETA75 NAV95 is confirmed READ-ONLY, not an audio test. Complete all 19 gates and tests before supplying any new owner APK; do not solicit another BETA75 diagnostic. Keep three ChromaSync Chain roles correct and preserve proven static #170 source edges. This gate overrides any older “test next” instruction. See [A1-BETA75-OWNER-DEVICE-DIAGNOSTIC-20261203.md](A1-BETA75-OWNER-DEVICE-DIAGNOSTIC-20261203.md).


Date: 2026-12-02  
Repository: manufact-test/nomusic  
Branch: experiment/android-a1-metrica-init-state-observer-arm13-20261112

## 0. Non-negotiable project north star

**ChromaSync Clone 3.0.1 is the primary competitor/reference for CELIKOM Android A1.** The owner has explicitly reaffirmed that the competitor is the working reference and that CELIKOM must reproduce its relevant source-replacement behavior. CELIKOM is not a greenfield attempt to invent a different audio architecture.

The work on Yandex internals is subordinate to this objective: recover how ChromaSync intercepts the host's source construction and maps the selected original Track/queue item to a replacement file, then identify the version-correct equivalent in CELIKOM's Yandex host and independently implement the same behavior.

Do not let the investigation drift into open-ended class-chain archaeology. Every new Yandex audit must answer which concrete ChromaSync role it maps, or close a specifically documented identity gap needed by that role.

### Evidence wording

The owner identifies ChromaSync as the working competitor. Separately, our retained independent lab evidence proves that the exact outer ChromaSync APK installs and maintains a stable native MAIN/Activity on Android 13 for the measured windows (including the 75-second 25/25 same-PID test). Those CI checks did **not** themselves test audible replacement, login or every playback control. Keep the owner's competitor reference and the narrower scope of our own CI evidence distinct. Do not spend another phase re-proving the competitor's launch.

## 1. ChromaSync mechanism already recovered

Reference artifact: owner-supplied ChromaSync-Clone-3.0.1.apk, SHA-256 4e6edb1c471f6b3715ae4c0a35f0bd898b0daaa87f3f8fb3ba0b20d1638b53d.

The outer APK contains:
- LSPatch metaloader and loader assets;
- embedded assets/lspatch/origin.apk containing the independently renamed native Yandex 2025 host;
- embedded LibXposed module app.mywave.injector 3.0.1 / versionCode 52;
- module scope targeting app.chromasync.yamclone.

The recovered module-side behavior is a **two-level source replacement**, not a second player. The exact mode/argument semantics are now recorded in [A1-CHROMASYNC-TO-YANDEX170-EXACT-CHAIN-CROSSWALK-20261202.md](A1-CHROMASYNC-TO-YANDEX170-EXACT-CHAIN-CROSSWALK-20261202.md):

1. Lc/pr.<init> prepares reflected host classes, methods, constructors and the EXO_PLAYER enum.
2. Lc/rr.b registers the same Lc/mr Chain handler in modes 0/1/2 plus a separate Lc/w9 player-path hook.
3. Mode 2: LVN7.if(LaC7;)LAA4$d; reads args[0] and returns EXO_PLAYER for a matched binding; otherwise Chain.proceed().
4. Mode 1: LOxa.goto(LyEa;)Object reads args[0], substitutes qr.b and calls Chain.proceed(args).
5. Mode 0: LlLb.if(LdA9;LQAa;LOf6;LgA9;)LIr8; reads args[0] and args[2], creates a Factory Proxy and returns a rebuilt child/source object; it does not call Chain.proceed(args) on this branch.
6. Lc/pr.a creates dynamic proxies. Lc/nr is the Factory Proxy handler; it creates a DataSource-side proxy implementing the embedded host DataSource interface.
7. Lc/or implements DataSource/file operations backed by RandomAccessFile, including DataSpec range/position, bounded reads, EOF, seek/open position and close.
8. The identity/materialization bridge is separate: Lc/tm stores operation/file state; Lc/qr binds a File to a donor/source object and duration; Lc/ly carries queue item and donor/local Track/playable metadata; Lc/rr.a resolves the current playable/queue binding; Lc/w9 is a separate coroutine/player-path URI-from-file hook.

**Do not conflate the two replacement operations:** Chain.proceed(args) is the mode-1 MediaItem-like argument replacement. The mode-0 Factory Proxy is inserted into a reconstructed LIr8 child/source object.

Detailed prior evidence:
- A1-CHROMASYNC-DATASOURCE-ARCHITECTURE-HANDOFF-20261201.md, sections 3, 8 and 12.
- ANDROID-A1-CHROMASYNC-APK-OFFLINE-COMPARISON-20261111.md.
- ANDROID-A1-UPLOADED-CHROMASYNC-RESEARCH-AND-TESTS-20261111.md.
- ANDROID-A1-CHROMASYNC-FULL-VS-NESTED-75S-LIVE-20261111.md.
- ANDROID-A1-CHROMASYNC-NATIVE-WINDOW-UI-WITNESS-20261111.md.

## 2. Version boundary: never copy #120 obfuscated names into #170

ChromaSync embeds a renamed/re-signed Yandex 2025.10.4 #120.1rur host. CELIKOM's current research target is publisher-signed Yandex 2026.10.3 #170gpr, versionCode 24026531.

The three ChromaSync hook descriptors above are #120 host targets. They are not valid #170 HookSpec entries. The module's registration and Chain logic are the reference; the old obfuscated host descriptors are only fingerprints for semantic mapping.

The outer ChromaSync configuration contains sigBypassLevel=2. This is not an approved CELIKOM implementation detail. Do not copy signature bypass, publisher-signature spoofing, Passport/DRM/auth evasion, or Play Protect weakening. Implement only an independent, permitted equivalent of the source-replacement behavior.

## 3. #170gpr role crosswalk — current evidence

| ChromaSync role | #170gpr evidence/candidate | Current status |
|---|---|---|
| Player-type gate: return EXO_PLAYER for a matched item | #170 already uses the native Yandex ExoPlayer engine; Lyzt and Lfxc own the current-item/source-setter path. No separate enum hook is established or needed. | NO_EQUIVALENT_FOUND |
| MediaItem-like argument replacement | Lyzt.y/U(Wzi) pass Wzi into the injected Lal8.c router; the returned Lt9j reaches the same Lfxc player setter. Wzi is a Yandex model, not Media3 MediaItem; M0-return → setter-Wzi same-object witnesses remain 0. | CANDIDATE_NEEDS_IDENTITY |
| Child source construction with replacement Factory | Lal8.c(Wzi) resolves URI/MIME to an inner Q9j Factory and builds a composite. Its inner Factory result is child slot 0; Lnro and Lvus are separate children; Lgdj.o() iterates all child sources and creates all child periods in one Ledj composite; later Ledj.a() routes MediaPeriod.selectTracks using TrackGroup/SampleStream identity. | CANDIDATE_NEEDS_IDENTITY |
| Factory → DataSource Proxy contract | #170 uses Yandex Le48 Factory → Lm48 DataSource → Lv38 Reader, not a publisher-defined Media3 DataSource.Factory contract. Static Lnro/Lkg8/Lkro/Lhro/Lttt and separate Lga4.d/Lha4 paths exist, but the active selected instance is not joined. | CANDIDATE_NEEDS_IDENTITY |
| Selected Track/file/queue binding | M0/current-item and source setters share an engine, but exact Wzi object identity is not joined; no ChromaSync-equivalent queue-item → selected Wzi → local file binding is proven. | UNKNOWN_MISSING_EVIDENCE |
| Strict active pre-decoder point | The setter is upstream of source preparation, but active composite child, selected DataSource and Extractor/SampleStream/Renderer/DecoderInputBuffer chain are not joined. | UNKNOWN_MISSING_EVIDENCE |

### Important #170 findings to preserve

- Lyzt uses the same Lfxc player engine for current-item M0() and source-setter methods.
- Lyzt.y/U pass their exact Wzi method parameter into Q9j.c(Wzi), then the returned source is wrapped and passed to the player setter.
- The exact Wzi returned by M0() has not been joined by object identity to the setter Wzi.
- Lal8 is the provider-resolved Q9j router injected into Lyzt.
- Lxkw.Q(uri,mime) → Lm98.i(selector) is statically traced. URI/MIME selector mapping is already documented; do not repeat it.
- In Lal8.c, the inner Q9j Factory result is stored at Lgdj child array slot 0. Lnro and Lvus are separate composite children; their indices are not yet established.
- Lgdj.a(Wzi) and Lgdj.g(Wzi) forward to child 0. Lgdj.o() fans out period creation across all children; Ledj.a() later performs TrackGroup/SampleStream routing. Do not infer the active audio child from the Wzi forwarding methods.
- Lal8's own Lkc6 object is stored in field token 34b0... and passed to Lnro and Lvus. Its selector mapping is key 0→Llc6, key 1→Lyx6, default→Lkg8; constructor selector 2 therefore returns Lkg8.
- The static Lnro branch stores its exact Le48, calls Le48.a() to obtain Lm48, and forwards that same object through Lkro/Lhro/Lttt; the same Lttt field is used for open/read/close. Lgdj active child selection is still unknown.
- Lga4.d → Le48.a → Lha4 is a separate local Factory/DataSource candidate, especially associated with the Lo4y.c structural path. Do not merge it with Lal8's Lkc6 → Lkg8 branch.
- Lnro is a Yandex custom Lt9j source abstraction. Its direct Media3 MediaSource assignability and the actual Media3 adapter remain unproven.
- Lwmi.G may replace the Lumi delegate and writes the gate read by Lwmi.g(Wzi); the post-prepare delegate remains open. This is secondary unless needed to close the selected source identity path.

## 4. Completed bounded competitor-to-host crosswalk — 02.12.2026

The requested target-role mapping is complete and recorded with exact module instruction evidence in [A1-CHROMASYNC-TO-YANDEX170-EXACT-CHAIN-CROSSWALK-20261202.md](A1-CHROMASYNC-TO-YANDEX170-EXACT-CHAIN-CROSSWALK-20261202.md).

Confirmed:
- The three Chain modes and exact #120 targets are recovered.
- Argument positions are mode-specific: LVN7 args[0]; LOxa args[0]; LlLb args[0] plus args[2].
- The only Chain.proceed(args) call is in the LOxa MediaItem-like replacement branch. The LlLb Factory branch constructs/returns a replacement child/source object containing the Factory Proxy.
- ChromaSync's selected Track/file/queue binding is separate from the Proxy handlers and is resolved through the current playable/queue context.
- The strongest #170 candidate is Lyzt.y/U → Lal8.c(Wzi) → the selected inner Q9j.c(Wzi), not Lnro.<init> or Lga4.d by name.

**Decision: NO-GO for Proxy activation and owner APK.** The exact current-item M0 Wzi → setter Wzi identity is still missing (0 same-object witnesses); Ledj.a's runtime TrackGroup/SampleStream selection and the selected child's exact Factory/DataSource are unresolved; the strict active selected-stream → decoder chain is not joined.

Next bounded work is limited to those missing edges using the retained #170 artifacts. Do not repeat URI/MIME selector, Lkg8, Lnro, Lga4 or general Yandex class-chain passes. If identity and active-child/Factory are proven, adapt the dormant Proxy to the exact Le48/Lm48/La58 contract, then run JVM + Android 13 ARM13 gates and prepare one private owner APK. Until then: no code activation and no APK.

## 5. Implementation gate after target proof

The CELIKOM two-level Proxy scaffold already exists:
- android/native-yandex-hooklab/app/src/main/java/pro/celikom/yandex/nativehooklab/NativeProxyDataSourceFactory.java
- JVM contract tests: android/native-yandex-hooklab/tests/src/NativeProxyDataSourceFactoryTest.java
- prior Proxy JVM CI #46720036619: SUCCESS, 22 assertions.

The scaffold is intentionally dormant. Do not connect it to NativeHookEntry/HookSpec until the real #170 hook targets, argument positions, DataSpec adapter and selected Track/file binding are proven.

After the crosswalk is GO:
1. adapt the existing Factory Proxy and DataSource Proxy to exact #170 interfaces;
2. implement a strict binding resolver using current Track/MediaItem/Album/edition/queue generation identity;
3. preserve original DataSpec semantics, range, EOF, seek, close and transfer-listener lifecycle;
4. fail closed to the entire original source for that playback if the replacement is unavailable/stale;
5. run JVM tests and a focused ARM13 gate;
6. prepare one meaningful private owner APK only after those gates.

No second player, WebView, custom decoder, PCM/AudioTrack, late mixing, manual clock/seek, weakened identity checks, signature bypass, Passport/DRM evasion or Play Protect weakening.

## 6. Preserved state and hard boundaries

- Repository: manufact-test/nomusic.
- Branch: experiment/android-a1-metrica-init-state-observer-arm13-20261112.
- Android runtime baseline: BETA74 1fab69ed64c83f393879b4d0fb94bf1b0eb79604.
- Preserve archived acoustic-positive BETA48 NAV68 untouched.
- Latest no-download schema CI #46904434382: SUCCESS, 65 tests.
- CI #29 source/renderer artifact #15607792063 is already retained; do not redownload the package or rerun broad DEX analysis.
- The signed-source acquisition authorization in A1-OWNER-STANDING-AUTHORIZATION-20261202.md is standing; do not ask for routine approval again.
- ChromaSync Proxy remains dormant until exact target and identity proof.
- No APK built in this checkpoint; no owner phone touched; no runtime source changed.
- No uninstall/fresh install, data clearing, public APK/release, main/stable merge, production deployment, Windows/OTA/backend changes.
- Keep the official Yandex app and Play Protect intact.
- Do not copy the competitor APK, proprietary module code, signer or security-bypass configuration into CELIKOM. The competitor is a behavioral/architectural reference, not a binary to redistribute.

## 7. Required continuity rule for every future chat

Before doing technical work:
1. read NEXT-CHAT.md;
2. read this document;
3. read the ChromaSync architecture handoff and source-first rule;
4. verify the live branch HEAD;
5. state the next bounded deliverable in terms of a ChromaSync role being mapped to a #170 host counterpart.

The project has one north star: **independently reproduce ChromaSync's source-first replacement behavior inside CELIKOM's single native Yandex player.** All other analysis is supporting work.

## 8. Latest bounded result — setter/source wrapper continuity (2026-12-02)

- Successful focused signed CI: [#46966328747](https://github.com/manufact-test/nomusic/actions/runs/46966328747), sanitized artifact `#15654275911`.
- 14/14 unit tests passed; five publisher-signed ARM64 splits verified; six DEX parsed; 132 methods / 4,254 instructions / 13 timeline implementors.
- New same-object proof: `Lyzt.S0` calls `Lyzt.f1 → Lwxo`; the returned Lwxo is moved into v2 and that same v2 is passed to `Lfxc.S0`. `Lwxo` stores the exact `Lt9j` and its `e/s/o` methods delegate to that stored object.
- This closes setter-side source wrapper continuity. It does **not** close current-item M0 Wzi → setter Wzi identity, active `Lavn` child selection, runtime `Ledj` child → active Factory/DataSource, ChromaSync queue/file binding or strict pre-decoder routing.
- Decision remains **NO-GO** for HookSpec/Proxy/APK. No runtime source changed; BETA74 remains baseline; BETA48 NAV68 and the owner's phone remain untouched.

### Next bounded deliverable

Do not repeat the successful wrapper trace. Use the retained artifacts to prove the exact current-item M0 Wzi → setter Wzi object edge. If the static artifacts cannot establish it, report the exact missing caller/register edge and identify the smallest focused trace needed. Only after that, join the runtime-selected `Lavn`/ `Ledj` child to its active Factory/DataSource. Do not start implementation or build an APK before those identity gates pass.
