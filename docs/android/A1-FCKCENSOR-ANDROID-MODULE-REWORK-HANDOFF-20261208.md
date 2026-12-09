# CELIKOM Android A1 — F_ckCensor behavioral reference and module rework handoff

> **ARCHIVE ONLY — NOT A CURRENT BETA112 EXECUTION INSTRUCTION (2026-12-09):** The owner has already approved implementation and testing of the complete F_ckCensor-style FileInfo Response + marker-key Cipher behavior in CELIKOM. Earlier instructions in this file that prohibited FileInfo/DTO/URL replacement, Cipher pass-through, owner APK export, or required the old Child → Factory → DataSource / publisher-semantic receipt route are superseded for BETA112. Any old “stop”, “do not implement”, “no APK”, or “request another approval” instruction below describes a previous stage and is not a current blocker. This file is retained for historical evidence only. Current execution status and remaining work are defined by `docs/android/NEXT-CHAT.md`, `docs/android/A1-315-BETA112-FCK-FILEINFO-CIPHER-REQUEST-SCOPED-TRIAL-20261209.md`, and `docs/android/A1-299-COMPETITOR-LED-DEFECT-CLOSURE-PROTOCOL-20261207.md`. The agreed implementation is independent reproduction of behavior; GPL source, binaries, obfuscated identifiers and signing material are not copied.


Date: 2026-12-08  
Repository: `manufact-test/nomusic`  
Working branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`  
Latest API-102 Response witness checkpoint: `cb802b2d3972e523a68663bc9e5d5e373da72f88`  
Branch HEAD before this documentation update: `014c7aac6e78242de7ed220103590d305fc73710`

**Purpose:** give the CELIKOM lead developer one bounded, source-linked description of the newly inspected F_ckCensor Android implementation and the proposed technical experiment for CELIKOM's own module. This is a research/task handoff, not a claim that the new approach works in CELIKOM.

## 1. Reference revision and evidence boundary

Public source repository: [fcensor-data/F_ckCensorAndroid](https://github.com/fcensor-data/F_ckCensorAndroid)  
Inspected `main` commit: [`9125d098abd2a050e64e85f972a600ff22499184`](https://github.com/fcensor-data/F_ckCensorAndroid/commit/9125d098abd2a050e64e85f972a600ff22499184), dated 2026-12-04.

At that revision:
- Android wrapper app: `app.fckcensor.android`, version `0.1.4`, versionCode `5`.
- Embedded Xposed module: `app.fckcensor.module`, version `0.1.3`, versionCode `4`.
- Module compile dependency: `de.robv.android.xposed:api:82` via `compileOnly`.
- Repository license: GPL-3.0.
- README says the Android wrapper patches the installed/selected Yandex Music APK using LSPatch, embeds the module, signs the patched package with its own key, and requires replacing the installed Yandex app/re-authentication.

**Evidence limitation:** the owner-supplied APK and this public source commit have not been proven byte-for-byte/build-for-build identical in this handoff. Treat APK observations and source-code observations as separate evidence. Do not claim source-to-binary parity without a hash/build comparison.

## 2. What the inspected competitor module actually does

The relevant entrypoint is `module/src/main/java/app/fckcensor/module/Hook.java`. It loads into `ru.yandex.music`; audio/network hooks are installed in the main process. The inspected module uses several cooperating mechanisms:

### 2.1. Audio file-info response rewrite

Relevant source:
- [Hook.java](https://github.com/fcensor-data/F_ckCensorAndroid/blob/9125d098abd2a050e64e85f972a600ff22499184/module/src/main/java/app/fckcensor/module/Hook.java)
- [FileInfoPatcher.java](https://github.com/fcensor-data/F_ckCensorAndroid/blob/9125d098abd2a050e64e85f972a600ff22499184/module/src/main/java/app/fckcensor/module/FileInfoPatcher.java)
- [ReplacementList.java](https://github.com/fcensor-data/F_ckCensorAndroid/blob/9125d098abd2a050e64e85f972a600ff22499184/module/src/main/java/app/fckcensor/module/ReplacementList.java)

Observed behavior:
1. It hooks constructors of `retrofit2.Response` (three-argument constructor shapes).
2. It inspects the response/request representation for a `file-info` request and extracts `trackId`.
3. It checks a replacement map loaded from `list_v2.json`.
4. For a matching response it recursively searches the response body for a file-info-like object, then rewrites URL/URL list, codec, key and bitrate fields.
5. The replacement map is loaded from a local cache first and refreshed from the network on a recurring interval. The parser supports storage templates, explicit track records, source ordering and version constraints.

This is a **network-response interception strategy**. It is not the same mechanism as CELIKOM's current Child → Factory → DataSource path.

### 2.2. Cipher handling paired with the response rewrite

The same `Hook.java` hooks `javax.crypto.Cipher.init`, `update` and `doFinal`. It recognizes a special key marker associated with replacement file-info and makes the corresponding cipher operation pass bytes through unchanged.

This is a critical part of the competitor's audio path, not an optional cosmetic hook. It must not be copied or casually enabled in CELIKOM. The current A1 execution contract prohibits weakening DRM/authentication boundaries. First determine whether an equivalent CELIKOM path can use the existing authorized local-file/DataSource mechanism without a cipher bypass. If the only route depends on the competitor's sentinel-key/pass-through behavior, stop at that exact blocker and escalate it; do not silently override the current A1 rules.

### 2.3. Error response rescue

Relevant source:
- [ErrorRescue.java](https://github.com/fcensor-data/F_ckCensorAndroid/blob/9125d098abd2a050e64e85f972a600ff22499184/module/src/main/java/app/fckcensor/module/ErrorRescue.java)
- [JsonHook.java](https://github.com/fcensor-data/F_ckCensorAndroid/blob/9125d098abd2a050e64e85f972a600ff22499184/module/src/main/java/app/fckcensor/module/JsonHook.java)

For a failed file-info request belonging to a mapped replacement, the module changes the response status and supplies a synthesized response body to the Gson parsing boundary. A thread-local handoff connects the error-response hook to the JSON reader hook.

This is a separate behavior from rewriting a successful response. It needs its own failure-path analysis and must not turn unrelated Yandex errors into successes.

### 2.4. Metadata JSON rewriting

Relevant source:
- [JsonHook.java](https://github.com/fcensor-data/F_ckCensorAndroid/blob/9125d098abd2a050e64e85f972a600ff22499184/module/src/main/java/app/fckcensor/module/JsonHook.java)
- [JsonPatcher.java](https://github.com/fcensor-data/F_ckCensorAndroid/blob/9125d098abd2a050e85f972a600ff22499184/module/src/main/java/app/fckcensor/module/JsonPatcher.java)
- [ArtistPatcher.java](https://github.com/fcensor-data/F_ckCensorAndroid/blob/9125d098abd2a050e85f972a600ff22499184/module/src/main/java/app/fckcensor/module/ArtistPatcher.java)
- [Meta.java](https://github.com/fcensor-data/F_ckCensorAndroid/blob/9125d098abd2a050e64e85f972a600ff22499184/module/src/main/java/app/fckcensor/module/Meta.java)

The module hooks Gson's `JsonReader(Reader)` boundary and modifies selected API JSON before Yandex parses it. The patcher handles track, album and artist metadata and also contains search, collection/likes and artist-profile insertion logic.

This is a broad product feature set. It is **not required to prove audio substitution** and should stay out of the first CELIKOM experiment.

### 2.5. Cache consistency and database conflict handling

Relevant source:
- [CacheCleaner.java](https://github.com/fcensor-data/F_ckCensorAndroid/blob/9125d098abd2a050e64e85f972a600ff22499184/module/src/main/java/app/fckcensor/module/CacheCleaner.java)
- [CacheInsertFix.java](https://github.com/fcensor-data/F_ckCensorAndroid/blob/9125d098abd2a050e64e85f972a600ff22499184/module/src/main/java/app/fckcensor/module/CacheInsertFix.java)

Observed behavior:
- `CacheCleaner` removes stale Yandex `tracks_cache` entries for mapped track IDs and clears the matching `tracks_cache_mirror` entries, so a cached original file-info response does not continue to win.
- `CacheInsertFix` changes a narrowly matched `INSERT OR ABORT INTO tracks_cache` statement to `INSERT OR REPLACE` to avoid a reported unique-constraint crash.

These are plausible supporting mechanisms, not proven CELIKOM requirements. Do not mutate Yandex databases or SQL behavior until the exact #120 schema, callsite, transaction semantics and regression are established.

### 2.6. Wrapper / patcher — explicitly not the target of this task

Relevant source:
- [README.md](https://github.com/fcensor-data/F_ckCensorAndroid/blob/9125d098abd2a050e64e85f972a600ff22499184/README.md)
- [Patcher.java](https://github.com/fcensor-data/F_ckCensorAndroid/blob/9125d098abd2a050e64e85f972a600ff22499184/app/src/main/java/app/fckcensor/android/Patcher.java)

The separate Android wrapper collects Yandex APK/splits, runs LSPatch with signature compatibility enabled, embeds the module and signs the result with a locally generated key. This workflow changes the app signature and requires replacing the installed Yandex Music package. It is not the CELIKOM module refactor target. Do not copy the wrapper, its signing flow, LSPatch configuration or its package-install workflow into CELIKOM.

## 3. CELIKOM's current module baseline — do not mistake it for the competitor

Current CELIKOM module:
`android/native-yandex-hooklab/`

Key files:
- `app/build.gradle.kts`
- `app/src/main/AndroidManifest.xml`
- `app/src/main/resources/META-INF/xposed/{java_init.list,module.prop,scope.list}`
- `app/src/main/java/pro/celikom/yandex/nativehooklab/NativeHookEntry.java`
- `app/src/main/java/pro/celikom/yandex/nativehooklab/HookSpec.java`
- `NativeSourceDispatchWitness.java`
- `NativeCurrentSourceIdentityWitness.java`
- `NativeActiveChildSelectionWitness.java`
- `NativeOriginalSelectedChildFactory.java`
- `NativeProductionFactoryProxyGate.java`
- `NativeProxyDataSourceFactory.java`
- `NativeDeferredDataSourceFactory.java`
- `NativeDataSpecRangeReader.java`
- `Native120SourceFirstAdapter.java`
- `Native120OwnerApprovedFileStore.java`
- `NativeAuthorizedLocalAssetStore.java`
- `NativeGrantContract.java`
- `NativePrePrepareAdmission.java`
- `NativeReplacementLifecycle.java`
- related tests under `android/native-yandex-hooklab/tests/` and `android/native-yandex-hooklab/authorized-integration/tests/`.

Verified baseline facts:
- CELIKOM uses `compileOnly("io.github.libxposed:api:102.0.0")`; LibXposed API is Apache-2.0.
- Debug and release both set `ALLOW_SOURCE_MUTATION=false`.
- Current module is a read-only observer/witness. It records exact Yandex lifecycle/source identities and has the existing source-first/DataSource research components, but it does not currently implement F_ckCensor's Retrofit response rewrite, Gson metadata rewrite, Cipher pass-through, Yandex cache cleanup or SQL insertion rewrite.
- Its Xposed scope is `ru.yandex.music`; entrypoint is `pro.celikom.yandex.nativehooklab.NativeHookEntry`.

Do not replace this baseline with a copy of the competitor module.

## 4. Proposed CELIKOM experiment for the lead developer

The goal is to test whether the **response-boundary observation** from F_ckCensor can solve a concrete missing link in CELIKOM while preserving the original Yandex player and all current identity/admission rules.

1. Fetch the live CELIKOM branch HEAD and inspect the current `NativeHookEntry` and exact #120 runtime ABI. Do not assume the previous handoff SHA is still the live tip.
2. Compare the competitor's functional stages with CELIKOM separately:
   - identify the exact `get-file-info` request and response boundary in the supported Yandex #120 build;
   - prove how the request's Track ID is tied to the exact currently selected Track/MediaItem/Source and setter generation;
   - establish the concrete response DTO and URL/codec/key fields using exact signed #120 evidence;
   - determine whether the response boundary can feed CELIKOM's existing authorized local-file/DataSource path without adding a second player or bypassing the original renderer.
3. Start with a **read-only response-boundary witness**. Record only privacy-safe event categories and object-identity relationships; do not log account data, URLs, credentials, file contents or tokens.
4. Only if the exact boundary is proven, create a small isolated experiment for one explicitly approved replacement. Keep it separate from the accepted A1 path until the original renderer actually consumes the replacement bytes.
5. Preserve every existing A1 invariant: exact Track/Album/MediaItem/Period/SLOT_B/source-generation checks; publisher receipt requirements; signed grant; sealed owner-file admission; DataSpec range/seek/EOF/close behavior; ORIGINAL fallback; Next and stale-generation fencing.
6. Do not turn unrelated errors into successful responses. Do not patch artist/search/likes/account metadata in the first audio experiment.
7. Treat cache cleanup and SQL insertion handling as separate follow-up candidates. First prove an actual stale-cache or unique-constraint defect in the current Yandex #120 build; then add the narrowest regression-backed fix.
8. Do not implement the competitor's sentinel-key/Cipher pass-through path under the current A1 contract. If the response rewrite cannot work without that behavior, stop and report the exact dependency and why the existing authorized DataSource route cannot serve it.
9. Do not build/export BETA109 or an owner APK merely to test hooks. An owner APK is permitted only after the actual route reaches the original selected Renderer under the full A1 admission contract. Product acceptance still requires the owner to hear the intended replacement in the original Yandex player, with seek/Next/original fallback intact.

### Explicit exclusions

- No source-code copying, porting or translation from F_ckCensor's GPL repository.
- No copying of its class names, source layout, comments, constants, magic key, hook implementation or LSPatch wrapper.
- No adoption of Xposed API 82 in place of CELIKOM's LibXposed API 102.
- No LSPatch signature bypass, re-signing flow, Yandex package replacement or user re-login workflow.
- No weakening of `ALLOW_SOURCE_MUTATION=false`, `SOURCE_FIRST_BATCH_READ_ONLY=true`, publisher identity, signed-grant or sealed-file gates without an explicit new owner decision and evidence.
- No changes to Windows, backend, payment, Chrome Store or accepted product architecture.

The current A1-299 competitor-led execution contract remains authoritative. This handoff supplements it; it does not override it.

## 5. License boundary for this technical experiment

F_ckCensorAndroid's inspected repository is GPL-3.0. CELIKOM's current module has a separate LibXposed API 102 compile-only dependency (Apache-2.0). Do not copy GPL source into CELIKOM. A behavior-level technical experiment does not, by itself, settle whether a future implementation is legally independent or a derivative/combined work. That question is explicitly deferred to the post-mobile legal review gate:
`A1-POST-MOBILE-GPL-REVIEW-AND-MANUAL-SOURCE-COPY-GATE.md`.

## 6. Required handoff result

Return with:
- exact #120 response/request hook ABI and evidence;
- a short comparison of the matching F_ckCensor stage and CELIKOM's current stage;
- the one concrete mismatch, if any;
- minimal independently authored code change only after that mismatch is proven;
- focused positive/negative regressions and relevant CI result;
- exact statement of what is and is not proven.

Do not return with another broad audit or a report in place of the experiment. If the exact response-boundary route is incompatible with the current A1 gates, preserve ORIGINAL behavior and report that single blocker.


## 7. Exact #120 compatibility result — A1-310

See `A1-310-FCKCENSOR-FILEINFO-RESPONSE-BOUNDARY-COMPATIBILITY-20261208.md`.

The original F_ckCensor module is built against legacy Xposed API 82, whereas CELIKOM uses LibXposed API 102; direct module drop-in is unproven. The exact #120 Retrofit `Response` constructor hook is now independently implemented in the API-102 `ExitCallsiteWitness` lab module, paired with the existing request-side `FileInfoApi` / `DownloadInfoApi` witness. Module compilation and JVM/parser tests passed; the disposable #120 clone runtime result remains pending. See A1-311. The Cipher passthrough, synthetic error rescue and SQLite mutations remain prohibited and are not adopted.

The existing #120 Child → class-backed Factory → local `fB0` DataSource route remains unchanged. Do not close the F_ckCensor response route until the bounded runtime experiment above is completed. Product status remains NO-GO until a safe end-to-end route and selected Renderer consumption are proven.


## 7. Current execution checkpoint — A1-312 (2026-12-08)

The original proposal above has now been implemented as a read-only API-102 experiment. The current implementation and handoff are in `A1-312-FCKCENSOR-RESPONSE-LOADER-CORRELATION-HANDOFF-20261208.md`.

Latest implementation checkpoint: `cb802b2d3972e523a68663bc9e5d5e373da72f88`.

Key refinement since the first attempt:
- The Response constructor is selected by exact binary parameter type names, not cross-loader `Class` identity.
- Hook registration is attempted only for the pinned disposable #120 host, versionCode `24025542`.
- Loader provenance is taken from the exact `FileInfoApi` interface, `retrofit2.Call` return type, concrete Retrofit handler, API method return type and proxy loader.
- The parser now accepts the finite reason codes for lookup/registration failures. The previous false `NOT_SEEN` regression was fixed.

Current runs after the parser correction:
- `48164013523` — host0 publisher-first ARM13; JVM job `147823861321` SUCCESS, ARM13 job `147824080755` IN PROGRESS at last check.
- `48164013566` — disposable clone-alone ARM13; job `147823861056` IN PROGRESS at last check.

The preceding runs `48162680911` and `48162680903` failed at the parser regression before reaching the ARM13 runtime test. Do not interpret them as a negative result for the Response hook.

The current push did not request diagnostic APK export. No owner APK, BETA109 or owner-handset test is authorized. Poll the two active runs and continue from their actual runtime evidence.

All original exclusions remain in force: no GPL copying, no LSPatch wrapper/re-signing, no Cipher passthrough, no synthetic error rescue, no cache/SQL mutation, and no weakening of CELIKOM identity/source/generation/signed-grant/sealed-file gates.
