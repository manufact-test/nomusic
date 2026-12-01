# CELIKOM Android A1 — Yandex #170gpr semantic hook candidate matrix

Date: 01.12.2026 (exact ARM64 five-caller profile update)  
Repository: `manufact-test/nomusic`  
Branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`

## Analyzer collection-gap correction (01.12.2026)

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

1. The bounded analyzer now records exact `Lnro.<init>` argument-register coordinates and callsite windows for `Lo4y.a → Lcq7.D`, `Lo4y.b → Luiq.<init>`, and `Lo4y.c → Lcq7.i0`. Download-free CI #46739788641 passes. The old signed report lacks these coordinates; a corrected signed run requires separate owner approval because the one-time acquisition is consumed.
2. Resolve `Lal8.c` and `Lmro.c` as direct callers without an observed `i0` wrapper projection. Do not dismiss them.
3. Do not select `Lo4y.c` merely because it is the only observed `i0` wrapper-field may-flow; the alternate Factory-shaped paths remain unmodeled.
3. Resolve the semantic class/API ancestry of `Lnro;` / `Le93;` and `Lwzi;` without assuming they are Media3 types from obfuscated names.
4. Identify the actual prepare boundary and prove the same Track/MediaItem/queue identity across the complete source chain.
5. Keep the two-level Proxy dormant until those checks pass. No APK, phone test, PCM/AudioTrack, second player, or production branch change for this static mapping step.


## 13. Previous download-free checkpoint (historical; superseded)

The earlier download-free checkpoint had only the Lo4y.c focused may-flow profile and a complete five-caller census, but not the other four caller bodies. That state is superseded by the exact signed ARM64 five-caller profile in section 14 below. The earlier CI #46732542844 remains a successful no-download unit-test run.


## Exact signed ARM64 five-caller profile — CI #46734993813

- Exact Yandex Music `2026.10.3 #170gpr`, versionCode `24026531`, package `ru.yandex.music`, ABI `arm64-v8a`.
- Five signed splits verified against official signer SHA-256 `aca405ded8b25cb2e8c6da69425d2b4307d087c1276fc06ad5942731ccc51dba`.
- XAPK SHA-256 `90e276682b13771018ffca73ae5e27c02e5283b369178f9f87d8aa292b9ce8e3`; base APK SHA-256 `5ce6156efb40ae2c20db34eac6d7383568fdac5e4367137d8104320871b2716e`.
- All five `Lnro.<init>` caller bodies were profiled. The sanitized JSON report is GitHub Actions artifact [#15536305411](https://github.com/manufact-test/nomusic/actions/runs/46734993813), retained 30 days. No publisher APK/XAPK/DEX bytes were uploaded or committed.
- The report confirms only the `Lo4y.c` → `Lcq7.i0` wrapper-field may-flow into `Lnro.<init>` argument word 2. It also exposes `Lo4y.a → Lcq7.D` and `Lo4y.b → Luiq.<init>` as alternate Factory-shaped paths; their argument-register identity and relation to the `Lnro` constructor remain unproven.

**Important limitation:** the one-time re-fetch is consumed. The retained report does not include exact direct `Lnro.<init>` invoke-register coordinates for all five callers. Do not re-download #170gpr without separate owner approval. Keep the two-level Proxy dormant.
