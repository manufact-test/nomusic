# CELIKOM Android A1 — Yandex #170gpr semantic hook candidate matrix

Date: 01.12.2026  
Repository: `manufact-test/nomusic`  
Branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`

## Scope and reuse of the exact signed target

This continues the existing ChromaSync transfer investigation. It does not repeat the #120 comparison, does not download #170gpr again, and does not change BETA74 or the dormant Proxy runtime.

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

3. **Potential Factory argument sink — all five callers now enumerated**
   - `Lnro;-><init>` has an explicit `Le48;` parameter (zero-based explicit parameter index 1).
   - The already completed signed six-DEX direct-call census found exactly five callers: `Lal8;->c`, `Lmro;->c`, `Lo4y;->a`, `Lo4y;->b`, and `Lo4y;->c`.
   - The retained focused method-body report contains a wrapper-field may-flow only for `Lo4y;->c`, crossing a conditional branch to constructor argument word 2. The other four caller bodies were not in that old report.
   - Therefore the current classification is **INCOMPLETE_CALLER_CENSUS_NOT_SELECTED**. `Lo4y;->c` is an observed may-flow candidate, not a selected callsite or confirmed hook point.
   - The no-download analyzer/test update now includes all five caller methods in its focus set and refuses to select any callsite until all five method bodies are profiled. A synthetic full-census test then still requires selected Track/MediaItem identity proof.

A separate lifecycle route exists:
- `Locv;->i0` also calls `Lcq7;->i0`.
- Its wrapper-field projection may flow across a branch to `Lero;-><init>` argument word 2.
- `Lero;` implements `Lemb;` and its constructor calls `Lga4;->c`.
- Keep this as a secondary lifecycle candidate, not as proof that it is the active player path.

## Mapping the three ChromaSync roles

| ChromaSync role | #170gpr candidate | Evidence status |
|---|---|---|
| Registration / target preparation | No direct Yandex-host registration analogue. Host-side factory setup begins around `Lcq7;->i0` / `Lcq7;->A`. | Module registration is confirmed; host equivalence is not |
| Chain handler replacing the Factory argument | `Lnro;-><init>`; five direct callers, only `Lo4y;->c` has a retained may-flow profile | Incomplete caller-body census; no callsite selected |
| Child / player source-construction callsite | `Lal8.c`, `Lmro.c`, `Lo4y.a/b/c` → `Lnro.<init>`; secondary `Locv.i0 → Lero.<init>` | Five callers enumerated; four bodies still unprofiled |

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

1. The direct-caller census is already complete: five callers of `Lnro.<init>` are recorded. The next required evidence is the four missing caller bodies: `Lal8.c`, `Lmro.c`, `Lo4y.a`, and `Lo4y.b`. The no-download analyzer now targets all five, but the prior signed CI report did not retain those four bodies.
2. Do not select `Lo4y.c` merely because it is the only retained may-flow. Profile all five and then trace the caller path back to the selected queue item.
3. Resolve the semantic class/API ancestry of `Lnro;` / `Le93;` and `Lwzi;` without assuming they are Media3 types from obfuscated names.
4. Identify the actual prepare boundary and prove the same Track/MediaItem/queue identity across the complete source chain.
5. Keep the two-level Proxy dormant until those checks pass. No APK, phone test, PCM/AudioTrack, second player, or production branch change for this static mapping step.


## Caller-census checkpoint (01.12.2026)

The signed six-DEX scan in run #42819113120 already found the complete direct caller list for `Lnro.<init>`:

- `Lal8;->c`
- `Lmro;->c`
- `Lo4y;->a`
- `Lo4y;->b`
- `Lo4y;->c`

Only `Lo4y;->c` was included in the focused method-body profiles retained in the previous CI log. Its Factory-field projection may reach `Lnro.<init>` argument word 2 across a branch. The other four bodies are not available in the retained report. The repository update therefore expands the method focus to all five and makes the classifier fail closed while any caller remains unprofiled. The unit test also verifies that even a complete synthetic five-caller profile does not select a hook without identity proof. Download-free CI [#46732542844](https://github.com/manufact-test/nomusic/actions/runs/46732542844) passed: 16 caller-candidate tests and 8 Factory/DataSource tests.

**No new #170gpr download was performed for this update.** The signed source bodies for the four missing methods remain the sole blocker to a real callsite decision. The old run retained no APK/DEX artifact. Further inspection requires either explicit owner authorization for one exact-hash re-fetch or the already-verified package supplied as an input. No runtime, Proxy wiring or APK was changed.
