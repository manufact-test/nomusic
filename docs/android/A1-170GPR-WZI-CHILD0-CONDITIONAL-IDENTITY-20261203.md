# CELIKOM Android A1 — Wzi child-0 conditional identity (2026-12-03)

## Scope and reproducibility

**North star:** ChromaSync Clone 3.0.1, one native Yandex Player, source-first. This is read-only static evidence, **not** HookSpec selection or an active audio replacement. No Android runtime, owner device, baseline, Proxy or APK was changed.

After verifying branch HEAD, the following already-retained sanitized artifacts were analyzed without acquiring the publisher package again:

- CI #46966328747 / artifact **#15654275911**: 132 methods, 4,254 instructions.
- CI #46958404338 / artifact **#15645969107**: 171 methods, 4,943 instructions.
- CI #29 / artifact **#15607792063**: caller/register/field and array-write origins.
- CI #26 / artifact **#15598775487**: earlier independent caller/Factory provenance cross-check.

Reproducible **offline** validator:
`tools/android-native-gate1/a1_retained_wzi_identity_gate.py`.
Workflow (retained artifacts only, **no XAPK/DEX acquisition**):
`.github/workflows/android-a1-offline-wzi-identity-gate.yml`.

The validator intentionally returns
`CONDITIONAL_WZI_IDENTITY_WITH_UNRESOLVED_RUNTIME_GATES`, not PASS/YES for current-track same-object identity.

## New structural proof — source child 0 is the item's exposed Wzi

### 1. Wzi passed into the inner Factory is conditional

`Lyzt.U/y` pass the exact setter parameter into `Lq9j.c(Wzi)`; the injected router is `Lal8.c(Wzi)`.

At `Lal8.c`:

- PC 160 calls `Lnzi.equals()`.
- PC 164 branches to PC 180 when the comparison is true. This path retains the original Wzi parameter in register v1.
- Otherwise PC 166 calls `Lwzi.a()` and PC 176 calls `Lezi.a()`. At PC 179 the *new* Wzi is placed into the same register v1.
- PC 180 calls `Lq9j.c(Wzi)` using v1 on both branches.

**Therefore unconditional setter-Wzi == Factory-input-Wzi is false as a general claim.** The current playback item's actual equals-branch is not witnessed by static data. Equal URI/title/Track ID would not prove Java same-object identity.

### 2. Factory source lands at array slot zero

Retained caller/array provenance for `Lal8.c` shows an `aput-object` with:

- source value from the exact return of `Lq9j.c(Wzi)`;
- array index origin `CONST_INT 0`;
- value register 2.

This array is passed to the constructor `Lgdj.<init>([Lt9j;)` at PC 456. Auxiliary `Lnro` and `Lvus` children can be added later; they are **not** the source at index zero.

### 3. Lgdj.e returns *child zero's* Wzi (not selected audio child)

The previously saved instruction stream for `Lgdj.e()Lwzi;` contains:

| PC | Evidence |
| --- | --- |
| 0 | Read stored `[Lt9j;` array |
| 5 | Load constant `0` |
| 6 | `aget-object` from this array at index zero into v1 |
| 8 | Invoke `Lt9j.e()` on exactly that v1 |
| 11–12 | Move the Wzi return into v1 and `return-object v1` |
| 13–15 | Separate empty-array/static-fallback path |

This **closes the static composite e() behavior**: for a nonempty array, the exposed Wzi is returned by source slot zero, regardless of which child period later supplies audio.

This is a critical distinction: `Lgdj.o()` constructs periods for all children; `Ledj.a()` subsequently routes selected TrackGroups/SampleStreams to a runtime child. **The Wzi shown by M0 does not by itself prove which DataSource is actively read.**

### 4. Optional Lqc5 wrapper preserves the source.e delegation

`Lal8.c` can return the composition directly or use a wrapper path:

`Lgdj → Lnc5 → Lqc5`

The saved code proves:

- PC 484 builds `Lnc5(Lt9j)` with the exact composite object, storing it in field token `0e9b264d69b021fd7365`.
- `Lqc5(Lnc5)` reads this same saved source and calls the inherited `Lwgz.<init>(Lt9j)`.
- `Lqc5` is a subclass of `Lwgz` and does not override `e()` in the retained method census.
- `Lwgz.<init>` writes its stored `Lt9j` field token `7368499ca32c334a98af`; `Lwgz.e()` reads the **same** field and invokes `Lt9j.e()`.

This closes the optional wrapper's static forwarding of child-zero MediaItem/Wzi. It is not proof of any runtime branch or audio read.

### 5. Setter-side wrapper to initial timeline and M0

The latest focused report proves `Lyzt.S0 → Lyzt.f1 → Lwxo → Lfxc.S0` at register level. `Lwxo.e` invokes `Lt9j.e` on its stored exact source.

In the initial (pre-callback) timeline path:

`Lwmi.<init>` calls `Lt9j.e()` at PC 48 and passes that Wzi to `Lvmi.<init>` at PC 56. `Lvmi.m` reads the same stored Wzi and fills the `Lg5v` holder. Through the retained static `Lexc/Lumi → Lavn` path, `Ls93.M0()` invokes `Lh5v.m` and reads `Lg5v.Wzi` at PC 24. `Lyzt.M0` returns this result.

**This is static continuity conditional on the selected playlist item and initial/post-prepare timeline state.** In particular, `Lwmi.G` may replace the timeline delegate later, and `Lavn.m` uses a dynamic child index.

## Exact current same-object decision

| Condition | Status |
| --- | --- |
| Setter parameter forwarded into `Lal8.c` | PROVEN |
| Inner Factory receives either exact original Wzi or newly allocated Wzi | PROVEN, branch-dependent |
| Inner Factory result put in composite source child 0 | PROVEN |
| Composite e() returns source child 0's Wzi | PROVEN for nonempty composite |
| Optional `Lqc5` wrapper delegates e() to stored composite | PROVEN statically |
| Initial Wzi enters `Lvmi` and a timeline Wzi is returned by M0 | PROVEN statically |
| Runtime equals branch for actual Track | UNKNOWN |
| Exact selected inner Factory/source.e instance in actual session | UNKNOWN |
| Same playback epoch/playlist item selected in `Lavn` | UNKNOWN |
| Post-prepare `Lwmi.G` delegate / M0 reference | UNKNOWN |
| **Current M0 Wzi `===` setter Wzi** | **UNKNOWN / NOT PROVEN** |
| Selected audio period/Factory first open/read | UNKNOWN |

**Important correction to prior handoff:** `Lzaj.f → Lz4j.Lglf → List.get → Lc0n.U/y` is a possible *setter-side list* producer and may matter for Track → queue item. However resolving `Lz4j.Lglf` alone is neither a proof nor a prerequisite for the static source.e → M0 continuity described here. The old handoff overstated that single edge as the decisive one.

To prove same-object **for the owner's specific current track**, the missing witnesses must bind one playback/selection epoch, the actual `Lnzi.equals` outcome, the chosen source's `e()` instance, the `Lavn` selected child and any post-prepare delegate. Static method-body coverage cannot produce these dynamic values on its own.

## Next bounded work / hard limits

1. Preserve the proven conditional Wzi identity and **do not claim a universal reference-equality guarantee**.
2. Keep the ChromaSync **Track → queue item → local-file** bridge independent. List/queue discovery can use `Lz4j.Lglf` writer/caller evidence when already available, but this is not the selected active DataSource proof.
3. Only after one-session identity is established, join `Lavn` selected timeline child → `Ledj.a` selected SampleStream child → concrete Factory/DataSource → first active open/read. Do not equate slot 0's displayed Wzi with selected audio child.
4. Any future evidence acquisition must be strictly bounded to missing runtime value/caller edges. **No new publisher download, broad DEX census, runtime patch, diagnostic APK, HookSpec or Proxy in the present pass.**
5. BETA74 remains baseline; BETA48 NAV68 archive is untouched. ChromaSync Clone 3.0.1 remains the architecture reference.


## Offline GitHub Actions validation — 2026-12-03

- Dedicated retained-artifact-only run [#46983725679](https://github.com/manufact-test/nomusic/actions/runs/46983725679) completed **SUCCESS** on code/workflow checkpoint `f07033ae73dbdffacb7b7d706748d1916906371f`.
- All steps passed: checkout, Python syntax, download of three **previously retained sanitized JSON artifacts**, fail-closed identity gate, and report upload. **No publisher APK/XAPK/DEX was fetched or analyzed** by this CI.
- Saved output artifact **#15661307456** (`celikom-a1-offline-wzi-identity-gate`) contains exactly one 951-byte sanitized `identity-gate.json`.
- The report confirms nine static source/Wzi edges, including child-0 source `e()` and optional wrapper delegation; it explicitly returns `same_object_M0_to_setter: UNKNOWN` and `hook_proxy_apk: NO_GO`.
- Earlier first attempt [#46983538059](https://github.com/manufact-test/nomusic/actions/runs/46983538059) failed because workflow expressions for the GitHub token were escaped as literals, causing artifact retrieval HTTP 401. Corrected in `f07033ae73dbdffacb7b7d706748d1916906371f`; do not repeat or mislabel the historical failure as an identity failure.

To rerun the gate using the already-retained local ZIPs (without contacting the publisher):

```bash
python3 tools/android-native-gate1/a1_retained_wzi_identity_gate.py   --latest celikom-artifact-15654275911.zip   --expanded celikom-artifact-15645969107.zip   --caller celikom-artifact-15607792063.zip   --out identity-gate.json
```

The command is purely offline. The fourth saved artifact #15598775487 was separately inspected for caller provenance and is not required as an input to the nine-edge validator.
