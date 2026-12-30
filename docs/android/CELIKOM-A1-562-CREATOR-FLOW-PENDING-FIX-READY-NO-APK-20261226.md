# CELIKOM Android — A1-562 pending Creator→Flow wait correction (source only)

**Status:** source correction is committed to `main`; source/JVM, Android diagnostic-source compile, prebuild and protected-scope checks all pass. **No new APK was built, no version code was allocated, and no release was performed.** The 100.37 HONOR 50 diagnostic is reviewed; ID-B runtime acceptance remains pending.

## Current baseline

- Repository: `manufact-test/nomusic`, branch `main`.
- Public Stable remains **100.31 / versionCode 24025659**. Do not modify it.
- Current private HONOR 50 test candidate remains **100.37 / versionCode 24025665**. Its diagnostic exposed the first-track issue described below.
- Source fix commit: `1fd19932a75be92a308365763a334d01d8888b8d`.
- Changed source files only:
  - `StageBAudioEvidence.java`
  - `ExitCallsiteWitness.java`
  - `A1513IdBReadOnlyWitnessTest.java`

## What the 100.37 diagnostic proved

For the first pending source:

- Source token: `BEC5F18`; Track token: `D2DFD71`; Album token: `6338756`.
- The first positive read had `owner_selection=MATCH` and `data_source_relation=SAME`; the actual read and linked DataSource were both `C1F327B`.
- Its creator status was `TRACK_FLOW_NOT_OBSERVED`; the original creator ID and setter ID were not available yet.
- A1-562 stored the pending read, then the bounded wake-up rejected it with `PENDING_SOURCE_CREATOR_BIRTH_NOT_EXACT` at 14 ms, 11 ms and 73 ms. The record was discarded before the later same-Track Flow event could be considered.
- The native Track Flow hook was registered in the diagnostic. Aggregate same-Track Flow events exist, but those aggregate counters do not prove that the first Track had already emitted. The correct behavior is to wait for that exact Track, not borrow another track's event or ID.

This was not a wrong DataSource or wrong owner. The first read was already tied to the correct live source; the pending retry treated a not-yet-arrived Flow confirmation as a permanent Creator-birth failure.

## What changed

1. The pending proof now separates stable Creator-birth identity from delayed Flow confirmation.
2. It waits only when the birth is otherwise exact, the birth scope is 12, and the same Track's later Flow emission has not yet been observed.
3. `ExitCallsiteWitness` now treats only that exact status as transient. It keeps the original pending tuple and lets the existing one-second wake-up check again.
4. Once the same Track enters Flow, the normal signed original Track metadata and all existing Source/DataSource/owner/setter-epoch checks continue.
5. Every other case remains fail-closed: missing/conflicted birth, wrong scope, changed object, missing Flow after the later-emission flag, DataSource mismatch, owner mismatch, setter conflict, weak-reference loss and TTL expiry are not converted into waiting.
6. Existing bounds are unchanged: maximum 16 weak-reference pending records and 90-second TTL. No new scheduler or broad diagnostic collection was added.

The immediate proof path was not relaxed. Only the already-created A1-562 pending retry gained this narrowly scoped wait state.

## Verification

| Check | Result |
|---|---|
| Source-only A1-562 contracts, A1-513 witness compile/JVM regressions and A1-530 forensic ledger — run [51948215168](https://github.com/manufact-test/nomusic/actions/runs/51948215168) | **SUCCESS** |
| A1-511 Android diagnostic Java compile, pure-Java regression suites, full-scope prebuild gate and protected-scope check — run [51948215137](https://github.com/manufact-test/nomusic/actions/runs/51948215137) | **SUCCESS** |
| Owner-private prebuild/generator and protected gates — run [51948215255](https://github.com/manufact-test/nomusic/actions/runs/51948215255) | **SUCCESS** |
| Owner-private `build-and-deliver` job in run 51948215255 | **SKIPPED** — no build marker was used |

The full Android diagnostic-source compile passed. It was a source compile only; no APK packaging or signing took place. Protected ID-A, status/admin and audio files were verified untouched.

## Release boundary and next action

- No new APK exists from this correction.
- No version bump or next-candidate version allocation has been made.
- No `[build-only-a1-497]` marker was used.
- No public Stable, OTA, Floki, approval, promotion or publication was started.
- **Next action is owner review of this source correction.** Only after explicit approval should the next private candidate's version guards be updated and the owner-signed private APK be built and independently verified. Do not start a public release as part of that private test cycle.

After the owner approves and receives the next private candidate, the single runtime check is: install over 100.37 without uninstalling or clearing data, start «Моя волна», let the first random song play for about 60 seconds, then switch 10–15 songs and send one diagnostic. Do not ask the owner to run ADB or perform GitHub/CI steps.

## Protected scope

Do not touch ID-A, GOLDEN 24025620, ExoPlayer/Media3, decoder/PCM/Cipher, playback/queue, Stop/Start, «Моя волна» logic, production FileInfo/API behavior, UI/server logic, OTA/Windows/extension/site/Floki, signing infrastructure or A1-514 first-install infrastructure. The correction remains isolated to the read-only ID-B pending proof path.
