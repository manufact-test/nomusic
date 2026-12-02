# CELIKOM Android A1 — ChromaSync reference-led execution plan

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

The recovered module-side behavior is a **two-level source replacement**, not a second player:

1. Lc/pr.<init> prepares reflected host classes, methods and constructors.
2. Lc/rr.b registers three Lc/mr LibXposed Chain interceptors and a separate Lc/w9 player-path interceptor.
3. The same Lc/mr.b Chain handler is installed on three reflected host methods:
   - LVN7.if(LaC7;)LAA4$d;
   - LOxa.goto(LyEa;)Ljava/lang/Object;
   - LlLb.if(LdA9;LQAa;LOf6;LgA9;)LIr8.
4. Lc/mr.b reads Chain arguments, recognizes dataSourceFactory and mediaItem, resolves the source binding through Lc/rr.a, changes the argument array and calls Chain.proceed(args).
5. Lc/pr.a creates dynamic proxies.
6. Lc/nr.c is the Factory Proxy handler; it returns a DataSource-side proxy when the host requests a DataSource.
7. Lc/or.c implements DataSource/file operations backed by RandomAccessFile, including DataSpec position/length, bounded reads, EOF, seek/open position and close.
8. The file/identity bridge is separate from the proxies:
   - Lc/tm: final/partial file, opaque handle and operation ID;
   - Lc/qr: real File, original Track and duration;
   - Lc/ly: donor Track, local ID, modified Track and queue-item relationship;
   - Lc/w9: separate player-path interception / URI-from-file path.

Do not reduce the competitor mechanism to Factory Proxy alone. It consists of hook registration/target preparation, Chain argument replacement, Factory Proxy, DataSource Proxy, and selected-track/file/queue identity binding.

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
| Module registration / reflected target preparation | No direct Yandex-host equivalent expected; ChromaSync performs this in its own module (Lc/pr, Lc/rr) | Module-side behavior known; CELIKOM registration target must be independently designed after host target selection |
| Chain method receiving mediaItem and dataSourceFactory, replacing argument before proceed | Lnro.<init> callers and source construction around Lo4y.a/b/c, Lal8.c, Lmro.c; Lcq7.i0 / Lcq7.A Factory construction | Structural candidates only; none is a selected Chain-equivalent hook |
| Factory contract | Le48; Lga4 implements Le48; separate active-router Lkc6 implements Le48 | Host Factory roles proven; exact Chain target and selected instance still unresolved |
| DataSource contract / reader | Lm48 DataSource; Lv38 inherited Reader; Lha4 is a concrete Lm48 implementation on the Lga4.d → Le48.a → Lha4 path | Local Factory→DataSource chain proven for that route; active selected playback identity not proven |
| Router / source composition | Lyzt has injected Lal8 Q9j router; Lal8.c → Lxkw.Q → Lm98.i → inner Q9j.c(Wzi) | Static router/selector path proven; actual Factory branch for current audio not proven |
| Composite child selection | Lgdj receives inner Q9j result at child array slot 0 plus Lnro and Lvus; Lgdj.a/g(Wzi) forward to slot 0; Lgdj.o() resolves a dynamic child index for period creation | Wzi capability/update path to child 0 proven; active playback child selected by o() remains unknown |
| Alternate-file source I/O | Lal8-stored Lkc6 has selector 2 → Lkg8; static Lnro → Lkg8 → Lkro → Lhro → Lttt open/read/close chain | Static child branch and same-delegate I/O proven; not proof that this is the current audible child |
| Selected Track/file/queue binding | Existing Yandex Track/Wzi/queue and CELIKOM identity evidence; ChromaSync Lc/qr, Lc/ly, Lc/tm are the reference roles | Exact current M0() Wzi → setter Wzi identity remains unknown; source binding not connected |
| Strict pre-decoder point | MediaPeriod/renderer/sample-stream evidence exists in older #120/#170 investigations | Current #170 selected source → actual DataSource → pre-decoder boundary not proven |

### Important #170 findings to preserve

- Lyzt uses the same Lfxc player engine for current-item M0() and source-setter methods.
- Lyzt.y/U pass their exact Wzi method parameter into Q9j.c(Wzi), then the returned source is wrapped and passed to the player setter.
- The exact Wzi returned by M0() has not been joined by object identity to the setter Wzi.
- Lal8 is the provider-resolved Q9j router injected into Lyzt.
- Lxkw.Q(uri,mime) → Lm98.i(selector) is statically traced. URI/MIME selector mapping is already documented; do not repeat it.
- In Lal8.c, the inner Q9j Factory result is stored at Lgdj child array slot 0. Lnro and Lvus are separate composite children; their indices are not yet established.
- Lgdj.a(Wzi) and Lgdj.g(Wzi) forward to child 0. Lgdj.o() selects a child dynamically from timeline/period identity. Do not infer the playback child from the Wzi forwarding methods.
- Lal8's own Lkc6 object is stored in field token 34b0... and passed to Lnro and Lvus. Its selector mapping is key 0→Llc6, key 1→Lyx6, default→Lkg8; constructor selector 2 therefore returns Lkg8.
- The static Lnro branch stores its exact Le48, calls Le48.a() to obtain Lm48, and forwards that same object through Lkro/Lhro/Lttt; the same Lttt field is used for open/read/close. Lgdj active child selection is still unknown.
- Lga4.d → Le48.a → Lha4 is a separate local Factory/DataSource candidate, especially associated with the Lo4y.c structural path. Do not merge it with Lal8's Lkc6 → Lkg8 branch.
- Lnro is a Yandex custom Lt9j source abstraction. Its direct Media3 MediaSource assignability and the actual Media3 adapter remain unproven.
- Lwmi.G may replace the Lumi delegate and writes the gate read by Lwmi.g(Wzi); the post-prepare delegate remains open. This is secondary unless needed to close the selected source identity path.

## 4. Immediate next work — one bounded competitor-to-host mapping pass

Do **not** begin with another broad Yandex class search. Start from the known ChromaSync module behavior and map its exact roles into #170.

### Deliverable A — ChromaSync target semantics

For each of the three #120 targets:
- LVN7.if(LaC7;)LAA4$d;
- LOxa.goto(LyEa;)Ljava/lang/Object;
- LlLb.if(LdA9;LQAa;LOf6;LgA9;)LIr8;

recover from the retained module/host audit:
1. reflected target class and exact method descriptor;
2. which argument positions contain the original MediaItem and DataSource.Factory (or the semantic equivalents);
3. which of the three Chain registrations uses the target;
4. what Lc/mr.b changes and what remains unchanged before Chain.proceed(args);
5. how Lc/rr.a resolves the selected-track/file binding;
6. how the separate Lc/w9 player-path hook relates to those three Chain targets.

If any semantic mapping is not in the retained report, identify the exact missing evidence. Do not invent an argument index.

### Deliverable B — exact #170 counterparts

Compare the three #120 target roles with #170 by parameter/return contract, call graph, Factory creation and pre-prepare timing. Use the existing sanitized #170 artifacts first:
- CI #26 artifact #15598775487;
- CI #29 artifact #15607792063;
- prior signed artifact #15582701564 / #15538811922 where relevant.

Do not download Yandex again or rerun the broad six-DEX scan just to recover already-retained facts. Standing owner authorization permits a new bounded signed-source workflow if the retained evidence genuinely lacks the exact method body/field/register needed.

The output must be a strict crosswalk table with one of:
- PROVEN_EQUIVALENT;
- CANDIDATE_NEEDS_IDENTITY;
- NO_EQUIVALENT_FOUND;
- UNKNOWN_MISSING_EVIDENCE.

Every row must cite an exact method/callsite/field/CFG witness and say why it is before source/decoder preparation. Lnro.<init> is not automatically the Chain hook. Lal8.c is not automatically the Chain hook. Lga4.d is a Factory→DataSource path, not automatically the hook.

### Deliverable C — decision, not another endless chain

At the end of this bounded pass, make one explicit decision:
1. GO: an exact #170 pre-prepare Factory argument interception point and selected Track/source identity are proven; proceed to adapt the dormant two-level Proxy and run JVM + Android 13 gates; or
2. NO-GO: state the precise missing host contract or identity edge and stop that branch; or
3. ALTERNATE EXACT TARGET: a different #170 method is better matched to one of the three ChromaSync roles, with evidence.

Do not report "we found another chain" without closing one of the crosswalk rows. No repeated broad searches, no unrelated Lwmi/renderer census unless it is the missing edge in a selected row.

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
