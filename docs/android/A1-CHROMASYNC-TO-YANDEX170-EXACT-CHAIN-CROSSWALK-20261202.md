# CELIKOM Android A1 — exact ChromaSync #120 Chain semantics → Yandex #170 crosswalk

> **04.12.2026: ВАЖНО — ЭТО ИСТОРИЧЕСКАЯ КАРТА #120→#170, А НЕ ПЛАН ЦЕЛЕВОЙ ВЕРСИИ.** Теперь целевая база — совместимая #120 с известными тремя ChromaSync hook roles и source-first контрактом. Результаты #170 переносятся **семантически** (identity, гонки, DataSpec, fallback), не бинарно, не по class names. См. [единый план №204](A1-204-ONE-APK-120-BASE-170-REUSE-ROADMAP-20261204.md). `#170` signed host по-прежнему не запускается в no-bypass independent signer A/B, `#120` BETA75 исторически использовала LSPatch signature-compat level2; ни одно само по себе не закрывает разрешённый native host.


Date: 2026-12-02  
Repository: \`manufact-test/nomusic\`  
Branch: \`experiment/android-a1-metrica-init-state-observer-arm13-20261112\`  
Branch HEAD before this documentation update: \`a83972fceb9ab212f6551422075d467485bd8c39\`

## Decision

**NO-GO for activating the Proxy or preparing an owner APK in this pass.**

The ChromaSync module-side semantics are now recovered down to the three registration modes and argument positions. The best #170 source-first integration candidate is the existing player setter path:

\`Lyzt.y/U(Wzi) → Lal8.c(Wzi) → selected inner Q9j.c(Wzi) → Lt9j → Lwxo → Lfxc source setter\`.

That path is statically established, but the exact current-item Wzi identity and the active composite child/Factory/DataSource are not. Selecting or patching a Factory now would risk replacing a non-selected source. Keep the existing Proxy dormant.

## 1. Evidence used

- Owner-supplied ChromaSync Clone 3.0.1: SHA-256 \`4e6edb1c471f6b3715ae4c0a35f0bd898b0daaa87f3f8fb3ba0b20d1638b53d\`.
- Embedded host: Yandex 2025.10.4 #120.1rur, six DEX; embedded origin SHA-256 \`d54e58c6b7720a2d161758f41ce8d3c08d7d5cc6e9587b3976383ee2f829905b\`.
- ChromaSync module static-audit workflow run \`46688062136\`, job \`142787453989\`. Its retained job log contains the module DEX instruction traces and the embedded-host cross-reference JSON. The cross-reference identifies the exact child MediaItem method and the Factory method.
- Signed Yandex #170gpr evidence: run \`46887870068\`, sanitized artifact \`15607792063\`; all five official ARM64 splits and six DEX were verified. No package re-download or broad DEX scan was needed for this crosswalk.
- Required continuity documents: \`NEXT-CHAT.md\`, \`A1-CHROMASYNC-REFERENCE-LED-EXECUTION-PLAN-20261202.md\`, \`A1-CHROMASYNC-DATASOURCE-ARCHITECTURE-HANDOFF-20261201.md\`, \`A1-170GPR-ACTIVE-LAL8-ROUTER-DATASOURCE-TRACE-20261202.md\`, \`A1-170GPR-CI29-SOURCE-RENDERER-BOUNDARY-TRACE-20261202.md\`, and \`A1-OWNER-STANDING-AUTHORIZATION-20261202.md\`.

## 2. Exact ChromaSync reflection and registration

\`Lc/pr.<init>\` prepares the reflected #120 host contract:

- \`pr.q\` = \`LVN7.if(LaC7;)LAA4$d;\`
- \`pr.r\` = \`LOxa.goto(LyEa;)Ljava/lang/Object;\`
- \`pr.u\` = a one-element reflected-method list containing \`LlLb.if(LdA9;LQAa;LOf6;LgA9;)LIr8;\`
- \`pr.s\` = \`AA4$d.EXO_PLAYER\`
- \`pr.i\` = DataSource interface \`LCC2;\`
- \`pr.j\` = DataSource.Factory interface \`LCC2$a;\`

\`Lc/rr.b\` registers the same \`Lc/mr\` Chain handler with three mode values:

| Mode | Registration source | Exact #120 target |
|---:|---|---|
| 0 | \`pr.u\` list, loop index 0 | \`LlLb.if(LdA9;LQAa;LOf6;LgA9;)LIr8;\` |
| 1 | \`pr.r\`, explicit value 1 | \`LOxa.goto(LyEa;)Ljava/lang/Object;\` |
| 2 | \`pr.q\`, explicit value 2 | \`LVN7.if(LaC7;)LAA4$d;\` |

The \`Lc/mr.b\` packed-switch has keys 0 and 1; the default branch is mode 2. The switch targets are respectively the Factory/source-construction branch, the single-argument replacement branch, and the player-type branch. These descriptors belong to embedded #120 only; never copy them into a #170 HookSpec.

## 3. Three Chain targets — exact behavior

| Target / mode | Arguments read | Bound behavior | Unmatched behavior |
|---|---|---|---|
| \`LVN7.if(LaC7;)LAA4$d;\` / 2 | \`args[0]\` (\`LaC7\`) | \`Lc/rr.a\` resolves the current playable/source binding. If matched, handler returns the prepared \`EXO_PLAYER\` enum (\`pr.s\`) rather than the original result. | \`Chain.proceed()\` |
| \`LOxa.goto(LyEa;)Object\` / 1 | \`args[0]\` (\`LyEa\`) | Resolves the binding; on match, reads \`qr.b\`, creates a one-element replacement argument array and calls \`Chain.proceed(args)\`. This is the explicit single-argument MediaItem-like/source-object replacement. | Original call via \`Chain.proceed()\` |
| \`LlLb.if(LdA9;LQAa;LOf6;LgA9;)LIr8;\` / 0 | \`args[0]\` as lookup key in \`rr.c\`; \`args[2]\` as the \`Of6\` entry carrying the \`mediaItem\` / \`dataSourceFactory\` context | On match, creates \`Lc/nr\` Factory Proxy implementing \`LCC2$a\`, then reflectively constructs the replacement child/source object for the target's \`LIr8\` return contract with the proxy in its constructor graph. | \`Chain.proceed()\` |

**Important correction to earlier summaries:** the sole \`Chain.proceed(Object[])\` call in \`Lc/mr.b\` is in mode 1, the \`LOxa.goto\` branch. The mode-0 \`LlLb.if\` Factory branch does **not** call \`Chain.proceed(args)\` after creating the Factory Proxy: if the binding is absent it calls plain \`proceed()\`; if present it creates and returns a replacement child/source object. Do not describe the Factory and MediaItem operations as one shared argument-array mutation.

The embedded-host cross-reference confirms:

- \`LlLb.if(LdA9;LQAa;LOf6;LgA9;)LIr8;\` is the exact child MediaItem/source method.
- The same signature also exists as \`LlLb.for\`; the module explicitly reflects \`if\`, not \`for\`.
- The host's separate Factory method is \`Lcom/yandex/music/shared/player/download2/exo/c.for(LdA9;LQAa;Lmu3;LgA9;)LOr2$a;\`. This is supporting host evidence, not a fourth Chain target.
- \`LIr8\` constructor accepts \`LOf6\` and \`LCC2$a\` among its parameters, consistent with constructing a child source with the replacement Factory.

## 4. Factory Proxy → DataSource Proxy → RandomAccessFile

- \`Lc/pr.a(Class, InvocationHandler)\` creates the dynamic Proxy.
- \`Lc/nr\` is the Factory Proxy handler. Its host Factory interface is \`LCC2$a\`; its \`for()LCC2;\` call creates and returns a DataSource Proxy.
- \`Lc/nr\` creates \`Lc/g1\` from \`qr.a\` (the local File), creates \`Lc/or\`, and asks \`pr.a\` for a Proxy implementing \`LCC2\`.
- \`Lc/or\` is the DataSource Proxy handler. It handles open/DataSpec, read, close, URI, response headers and transfer-listener operations. The embedded #120 DataSpec contract is \`LUC2\`; read is inherited through \`LvC2\`.
- \`Lc/g1\` owns the \`RandomAccessFile\` state. The retained instructions show file length, seek, bounded \`read(byte[], offset, length)\`, remaining-range accounting, EOF, invalid-range/URI checks and close.

This is a genuine two-level Proxy: Factory invocation produces a fresh DataSource Proxy, which reads the bound local file with range/seek semantics. It is not a second player or a decoder path.

## 5. Track → local file → queue identity bridge

The identity/materialization bridge is separate from the two Proxy handlers:

- \`Lc/tm\` stores \`operationId\`, \`opaqueHandle\`, \`partialFile\`, \`finalFile\`, ticket expiry and cache generation.
- \`Lc/qr\` stores \`file\`, a donor/source object and duration.
- \`Lc/ly\` stores the queue item, donor/local playable objects, donor/modified Track objects, target/local IDs, titles, queue class/mode metadata and a weak reference to the modified object.
- \`Lc/rr.a(Object, pr)\` checks the current \`playable\` ThreadLocal, searches the pending \`Lc/ne\` queue records, resolves weak references in \`Lc/me\`, checks the stored object against the current Chain argument, removes the matched queue record, then resolves the source key through \`rr.b\` to an \`Lc/qr\` (File + donor object + duration).
- The separate \`Lc/w9\` player-path interceptor is registered on the bounded coroutine \`invokeSuspend(Object)\` method set prepared in \`pr.t\` (including the \`TAa\` / \`UAa\` candidates). It uses Chain \`thisObject\`/arguments, resolves the local-file binding, builds a \`Uri.fromFile(qr.a)\` item/source object and updates the separate \`rr.c\` source map.

Thus the competitor does not bind by title alone. It carries object references and queue context alongside IDs and file state. Do not collapse \`tm\`, \`qr\`, \`ly\`, \`rr.a\` and \`w9\` into the Factory Proxy.

## 6. #120 → #170 role crosswalk

| ChromaSync role | Exact #170 evidence / candidate | Status |
|---|---|---|
| Player-type gate: return \`EXO_PLAYER\` for a matched item | #170 already uses the native Yandex ExoPlayer engine: \`Lyzt\` delegates to \`Lfxc\`; current-item and source-setter paths share that engine. No separate equivalent enum hook is established or needed. | **NO_EQUIVALENT_FOUND** (native player route already exists) |
| MediaItem-like replacement before source creation | \`Lyzt.y(Wzi,long)\` / \`Lyzt.U(Wzi)\` pass their exact Wzi parameter into the injected \`Lal8.c(Wzi)\` router. The returned \`Lt9j\` is wrapped by \`Lyzt.f1 → Lwxo\`; \`Lyzt.S0\` passes that exact returned Lwxo register to \`Lfxc.S0\`. \`Lwxo.e/s/o\` delegate to the exact stored Lt9j. Wzi is a Yandex model, not Media3 MediaItem. M0-return → setter-Wzi same-object witnesses remain 0. | **CANDIDATE_NEEDS_IDENTITY** |
| Child source construction with replacement Factory | \`Lal8.c(Wzi)\` resolves URI/MIME → \`Lm98.i\` → inner \`Q9j.c(Wzi)\`, then builds a composite. Inner Factory result is child slot 0; \`Lnro\` and \`Lvus\` are separate children. \`Lgdj.o()\` iterates every child source and creates every child period inside one Ledj composite; actual TrackGroup/SampleStream routing occurs later in Ledj.a() (MediaPeriod selectTracks). | **CANDIDATE_NEEDS_IDENTITY** |
| Factory → DataSource Proxy contract | #170 uses Yandex \`Le48\` Factory → \`Lm48\` DataSource → \`Lv38\` Reader contracts, not publisher-defined Media3 \`DataSource.Factory\` / \`DataSource\` contracts. Static \`Lnro → Lkg8 → Lkro/Lhro/Lttt\` and separate \`Lga4.d → Le48.a → Lha4\` paths exist, but the active selected Factory/DataSource instance is not joined. | **CANDIDATE_NEEDS_IDENTITY** |
| Selected Track/file/queue binding | \`Lyzt\` M0/current-item and source setter share an engine, but exact Wzi reference identity is not joined. The #170 artifacts do not provide a ChromaSync-equivalent queue-item → selected Wzi → local file binding. | **UNKNOWN_MISSING_EVIDENCE** |
| Strict active pre-decoder boundary | Source setter is upstream of source preparation; \`Ltmi.i\` proves period creation before period-level prepare, and \`Lha4.read\` is a DataSource byte boundary. The active composite child, selected DataSource and Extractor/SampleStream/Renderer/DecoderInputBuffer chain are not joined. | **UNKNOWN_MISSING_EVIDENCE** |

### Best #170 integration candidate

Use the source-first path \`Lyzt.y/U → Lal8.c(Wzi) → selected inner Q9j.c(Wzi)\` as the leading candidate, not \`Lnro.<init>\` or \`Lga4.d\` by name.

- \`Lyzt.y/U\` is the best player/source-setter entry because it receives Wzi and routes the returned native source to the same Lfxc engine.
- \`Lal8.c\` is the best current router/source-construction candidate because it selects the inner Factory family and builds the source composition.
- \`Lgdj.o()\` creates periods for all children; it does not identify the active audio child. Ledj.a() later maps wrapper TrackGroups back to child TrackGroups and tracks SampleStream identity. The inner Factory, \`Lnro\` and \`Lvus\` must remain distinct until the selected child is proven.
- \`Livc.c\` is a separate direct Wzi → Factory → ExoPlayer.R0 path; it constructs a Wzi locally and is not joined to the current selected Track. Do not merge it with the injected \`Lal8\` route.
- \`Lo4y.c → Lnro\` and \`Lga4.d → Lha4\` remain separate static candidates, not proof of the active setter source.

## 7. Why this is NO-GO now

Do not activate the Proxy or build an APK until all of these are closed:

1. Exact same-object identity from current-item \`M0()\` Wzi to the Wzi passed into \`Lyzt.y/U\` (currently zero witnesses).
2. The runtime/dynamic \`Lgdj.o()\` TrackGroup/SampleStream selection in Ledj.a() joined to the actual child source and its exact Factory/DataSource.
3. The selected \`Le48\` Factory joined to the exact \`Lm48\` instance used for first open/read on that playback.
4. A strict active source → DataSource → pre-decoder path, not merely a static period or byte-read branch.

The existing \`NativeProxyDataSourceFactory\` remains dormant. It already provides a generic two-level Proxy scaffold and prior JVM contract tests (22 assertions), but its current layout has not been validated against the exact #170 \`Le48/Lm48/La58\` contract and selected-item resolver. After a GO, adapt that scaffold to the exact Yandex contracts, run JVM + Android 13 ARM13 gates, then prepare one private owner APK.

## 8. Preservation

- BETA74 remains runtime baseline: \`1fab69ed64c83f393879b4d0fb94bf1b0eb79604\`.
- BETA48 NAV68 remains the archived positive version and is untouched.
- No Android runtime source changed; no Proxy activation; no APK built; no owner phone touched.
- No second player, PCM/AudioTrack, WebView, late substitution, signature bypass, \`sigBypassLevel=2\`, Passport/DRM/auth evasion or Play Protect weakening.
- Official Yandex on the owner's phone remains untouched.
- Standing owner authorization covers routine static analysis, signed-source acquisition, CI and private builds; no repeat permission request is needed.

## 9. Successful setter-side wrapper identity trace — 2026-12-02

Focused signed CI [#46966328747](https://github.com/manufact-test/nomusic/actions/runs/46966328747) passed 14/14 unit tests, verified five signed ARM64 splits and parsed six DEX. Sanitized artifact `#15654275911` contains 132 selected methods / 4,254 instructions / 13 timeline implementors.

New exact edge:
- `Lyzt.S0` calls `Lyzt.f1(Lt9j, Class) → Lwxo`; Dalvik `move-result-object` places the returned object in v2.
- The next concrete setter call `Lfxc.S0(Lt9j)` receives that same v2. This proves same-object continuity of the wrapper from its construction to the engine setter.
- `Lwxo.<init>` stores the exact `Lt9j`; `Lwxo.e/s/o` read that field and delegate to the stored source. This confirms the wrapper preserves one exact source object.

This strengthens the MediaItem-like/source-setter row from a type-level path to an exact **setter-side wrapper identity** path. It does not prove that the Wzi returned by current-item `M0()` is the same Wzi passed into `Lyzt.y/U`, nor does it identify the dynamic active `Lavn` timeline child or active `Ledj` child/Factory/DataSource.

Decision remains **NO-GO**. Keep the Proxy dormant. Next proof must join current-item Wzi → setter Wzi and then the runtime-selected child → its first active Factory/DataSource open/read; do not repeat already-closed wrapper, URI/MIME, Lkg8, Lnro or Lga4 passes.
