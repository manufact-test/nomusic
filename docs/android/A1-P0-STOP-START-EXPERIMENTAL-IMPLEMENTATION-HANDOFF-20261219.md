# CELIKOM Android P0 Stop/Start — experimental code handoff (19 Dec 2026)

**Branch:** `experiment/android-a1-stop-start-p0-20261219` only. Base `67fb08d16c7b825914a04d6244e573a1d69ad635`. Main `integration/android-a1-main-app-fixes-20261219` was NOT edited. NO APK assembled, signed, distributed or published.

## Fix candidate: option 3 — exact current-publisher source reselect (source-level candidate, not acoustic PASS)

User explicitly permits the currently playing track to restart or position to change. Reuse an existing verified publisher MediaSession callback rather than guessing obfuscated ExoPlayer methods. Explicit user Start:
1. Capture the selected MediaSession song snapshot, set owner intent Start; reject older start/stop requests.
2. Asynchronously authorize the same session via `NativeOwnerControlPlane.start()`, require active subscription and a fresh signed/approved CELIKOM grant for **the exact publisher Track ID**, not a guessed MediaSession ID. Stop and account change retain existing epoch-based revocations.
3. Arm a new `PublisherStartAttempt` BEFORE dispatch, and issue one verified `NativePublisherTransport.prepareReselect(...).dispatchOnce()` through advertised `MediaSession.TransportControls.playFromMediaId` or `prepareFromMediaId`. Position restore is optional for Start, but remains strict for explicit Restore. The old NEXT_ONLY Start UI wiring never called this existing pathway.
4. Only claim source-level evidence if the **matching** publisher callback is observed, a **new** FileInfo request occurs after callback, the response from this owner epoch gets signed CELIKOM `DTO_PATCH`, a **first** DataSource.open uses the SAME signed CELIKOM URL, and a fresh source generation is actually selected in current player Period/queue after that patch. `NativeP0StartReloadCausalGate` rejects every incomplete prefix, notably original Stop-era prefetched FileInfo.
5. The existing original/alternate codec separation, decoder byte safety, server grant validation, account and origin permissions are untouched. Stop still gives original on a subsequent source; it clears grants/owner session and cancels all pending Start verification. A fresh Start never rewrites an already opened AAC decoder in place.
6. Repeated Start while activation is pending is coalesced, never leaves an infinite in-flight flag, and an obsolete request cannot dispatch or certify a source after newer intent. This isn't a claim that audible audio has switched.

## Why not ship the V1/V2 source-first shortcuts

- V1: current `NativeOwnerControlPlane.stop()` invalidates owner epoch, signed grants, owner store. Keeping a Stop-era grant is **not** authorized across Stop/account changes. Without an attested independent future Track/Album/Edition/Session and first-open boundary, decoupled preparation cannot prove playback choice.
- V2: `Native120LiveChildFactory120` / current signed Child/Factory require live original selected Period/queue and exact issuer Edition; `deferredBindings` are cleared on Stop. Existing original-first-open and dormant dual-candidate fixture cannot authorize prepared future files or retain decoded MP3 under an old owner. Skipping those guards would create misbinding/codec risk.
- V3: the supported current-track publisher MediaSession reselect is now **implemented**, not just discussed. It fails closed if Yandex reuses cached original FileInfo without a new signed patch. That outcome is specifically what the HONOR 50 diagnostic is expected to reveal.

## Runtime commits (all already in experimental branch)

- `5d6379c816b81af0867860822a5c501a903a8d80`: `NativePublisherTransport.java` — `prepareReselect` allows position-optional exact publisher source reload.
- `f076a1f2f39f3dc440adfb140379b7fce932833a`: new `NativeP0StartReloadCausalGate.java` — fail-closed signed-source chain.
- `6a63870291719c264a030cf0e2b3f7dd4e6e623e`: `ExitCallsiteWitness.java` — explicit Start reconnects pending signer and reselect.
- `bfd8bb3422105be05b68d0327d1dd7ad2d197939`: `ExitCallsiteWitness.java` — new FileInfo/DTO/first-open correlation.
- `102a0adb3e4aa7d955b30ce65c02f29f0dd115ba`: `ExitCallsiteWitness.java` — causal verification + arm-before-dispatch.
- `ec3a4e647130ea09725f766dc3b768a1c3591f2e`: `ExitCallsiteWitness.java` — repeated Start/Stop intent fence.
- `5da2202cf5958f96ec9aec7755bc4181292e2b5b`: `ExitCallsiteWitness.java` — coalesced activation no longer loses latest Start.

**Do NOT blindly overwrite `ExitCallsiteWitness.java` in main**: main chat is actively editing the mobile UI. Apply a three-file selective diff with conflicts resolved, or cherry-pick the runtime commits in order after the gate class is present, preserving all independent mobile edits. No merge or APK is permitted from this experimental chat.

## Tests and CI

- JVM decision model: **11 PASS**, [CI run 50403370483](https://github.com/manufact-test/nomusic/actions/runs/50403370483).
- Real-source connection/revocation contracts: **9 PASS** (including repeated Start during in-flight activation), and 11 JVM tests **PASS** on the latest tested sources in [run 50403971379](https://github.com/manufact-test/nomusic/actions/runs/50403971379). Earlier base run [50403523707](https://github.com/manufact-test/nomusic/actions/runs/50403523707) was also green. Includes cached-original negative, account change, Stop race, duplicate Start, no signed first-open, fresh selected source and no seek requirement.
- Android `:app:compileDebugJavaWithJavac` (NO assemble/APK) **PASS** on first implementation in [full CI #50403245618](https://github.com/manufact-test/nomusic/actions/runs/50403245618), **PASS** in [lean CI #50403688329](https://github.com/manufact-test/nomusic/actions/runs/50403688329), and Java compile step **PASS on the final runtime commit `5da2202`** in [lean CI #50403807282](https://github.com/manufact-test/nomusic/actions/runs/50403807282). No APK assembled.
- Historical `test_a1_437_next_track_controls.py` enforces the **now rescinded** NEXT_ONLY product restriction and frozen old `NativePublisherTransport.java` blob. It is not a valid passing gate for this explicitly authorized P0 experiment; keep that historic test untouched and validate the new P0 suite.

## Exact HONOR 50 check for the main chat

On a PRIVATE UPDATE_EXISTING APK compiled by the main chat only, preserving package/signature and without publication:
1. Sign in, ensure eligible owner+verified approved version, Start, play the known approved CELIKOM track and confirm by ear.
2. Press Stop. Allow the Yandex original audio to continue until the next original source (mid-song switch not required). Queue several original songs so their FileInfo is prefetched.
3. Press Start while one Stop-prefetched original plays. Listen to the current track after reselect or the following track. **The expected result is CELIKOM MP3 actually audible**, not just mode=enabled, fresh grant or a `FRESH_SIGNED_SOURCE_CHAIN...` log.
4. In diagnostics inspect: `START_GRANT_WAIT/GRANT_READY`, `START_FRESH_RELOAD`, `FILEINFO_REQUEST`, `DTO_PATCH/APPLIED`, `A1_451_ORIGINAL_FILEINFO_URL/FIRST_OPEN` and `CUSTOMER_PUBLISHER_TRANSPORT/START`. Any failure category in `FRESH_CELIKOM_RELOAD_NOT_VERIFIED_...` specifies exactly which link is missing; no sensitive URL/token/track/user ID is emitted.
5. Repeat Stop→Start three times, fast Next / another account / expired grant / no version / VPN / offline. No accidental CELIKOM after Stop, no original while accepted signed reselect active, no mixed decoder bytes, no endless reprepare, no UI-only false success.

**P0 remains OPEN until acoustic confirmation on HONOR 50.** If the supported MediaSession reselect does not produce a new FileInfo, report `CACHED_ORIGINAL_FILEINFO_NOT_REFRESHED` and exact source diagnostic; further hardware-directed redesign should start from that causal break, not another generic static source audit.
