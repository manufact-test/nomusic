# CELIKOM Android A1 — Next Chat

> **CURRENT STATE / OWNER DECISION 2026-12-09 — A1-313 SUPERSEDES THE PREVIOUS PHONE-TEST BAN.** The owner explicitly authorized a private in-place BETA109 trial on his already authenticated HONOR 50 with the EXISTING main Yandex Music account. **Do not request a new Yandex ID, disposable authenticated CI account, CI secrets, a login reset, device wipe, uninstall or re-authentication.** Use only UPDATE_EXISTING with the pinned persistent signer; never touch the original publisher app or its account/data. The owner will test the APK, listen and provide a private diagnostic TXT. The old instruction below to avoid any owner APK before proven playback is superseded for this explicit guarded owner trial; acoustic replacement is still NOT VERIFIED. Full checkpoint: [A1-313](A1-313-HONOR50-BETA109-FCK-RESPONSE-PHONE-TRIAL-20261209.md). Code SHA `c9913c9a823f5c2d9a333938d4ec96fc66b09acf`, Actions run `48178392306` SUCCESS, BETA109 owner-only unpublished DRAFT release ID `474436700`. Release: https://github.com/manufact-test/nomusic/releases/tag/untagged-3905eec84660bcfa1140 .\n\n
Repository: `manufact-test/nomusic`  
Branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`  
Latest implementation checkpoint: `6b5ffec6737a359b6021b6c675e7b19c3808876a`  
Current branch tip is the documentation update following that implementation checkpoint. Always fetch the live HEAD before editing; do not reset or discard later commits.

## Read first

1. `docs/android/A1-312-FCKCENSOR-RESPONSE-LOADER-CORRELATION-HANDOFF-20261208.md`
2. `docs/android/A1-311-FCKCENSOR-RETROFIT-RESPONSE-API102-RUNTIME-WITNESS-20261208.md`
3. `docs/android/A1-310-FCKCENSOR-FILEINFO-RESPONSE-BOUNDARY-COMPATIBILITY-20261208.md`
4. `docs/android/A1-FCKCENSOR-ANDROID-MODULE-REWORK-HANDOFF-20261208.md`
5. `docs/android/CELIKOM-COMPETITOR-ANDROID-RESEARCH-DOSSIER-20261208.md` (sections 5–7)
6. `docs/android/A1-299-COMPETITOR-LED-DEFECT-CLOSURE-PROTOCOL-20261207.md`

## Current objective

Continue the F_ckCensor-led experiment. We are deliberately testing the competitor's **Retrofit get-file-info response-boundary approach** in our own LibXposed API-102 module. The Response constructor registration phase is now complete and verified on Android 13. The immediate task is to obtain a genuine, authorized playback-driven FileInfoApi invocation and response in a disposable #120 session, then continue toward a minimal isolated replacement experiment that feeds the existing authorized local DataSource.

The actual product goal remains audible substitution of one approved local audio file in the original Yandex player. A registered hook alone is not product success.

The current CI harness performs no login and no audio playback, so it produces zero FileInfoApi requests and zero Retrofit responses. Do not fake this missing runtime event.

## Current implementation state

- The independent API-102 Response-constructor witness is in `android/native-yandex-hooklab/exit-callsite-witness-module/...`, principally `ExitCallsiteWitness.java` and `FckResponseConstructorContract.java`.
- It resolves the exact `retrofit2.Response` class from FileInfoApi/Call/handler-derived loaders and hooks every declared constructor. It no longer assumes one Retrofit constructor ABI; this fixes the runtime `NO_MATCHING_CONSTRUCTOR` defect.
- It is armed only for the disposable Yandex #120 host with package versionCode `24025542` in the main process.
- Loader resolution now tries the exact `FileInfoApi` interface loader, its `retrofit2.Call` return-type loader, the concrete Retrofit invocation-handler loader, the exact API method return loader, and the proxy loader.
- The constructor callback scans its actual arguments for the OkHttp Response whose representation contains `file-info`, identifies the DTO argument by its runtime type, and compares response Track ID with the exact FileInfoApi invocation's Track ID.
- A bounded `AUDIO_FCK_REQUEST` witness now records FileInfoApi invocation count and whether a numeric Track ID was retained. Raw IDs remain only as SHA-256 digests (64 entries, 120-second window); raw URLs and response data are never logged.
- The constructor is always continued unchanged exactly once. No Response/DTO/URL/codec/key/status mutation is implemented yet.
- Parser failure categories and the new bounded FileInfoApi request event are allowlisted and covered by JVM/Python regressions. The previous false `NOT_SEEN` test failure was fixed in `cb802b2d3972e523a68663bc9e5d5e373da72f88`.

## Latest CI state — 2026-12-09

### Previous strict-constructor run pair

The two runs supplied at the start of this continuation are now complete:

- `48164013523` — SUCCESS; JVM job `147823861321` SUCCESS; ARM13 job `147824080755` SUCCESS.
- `48164013566` — SUCCESS; ARM13 job `147823861056` SUCCESS.

Both ran the earlier strict three-argument selector. Their privacy-safe runtime summaries showed `fck_response_hook_status=NO_HOOK`, failure reason `NO_MATCHING_CONSTRUCTOR`, and zero FileInfo responses. This was the actual runtime constructor-selection defect.

### Corrected all-constructor runtime runs

After changing the selector to the exact `retrofit2.Response` class plus all its declared constructors, and adding bounded request-side invocation evidence:

- Clone-alone ARM13: run `48167345553`, job `147835656481` — SUCCESS.
- HOST0 publisher-first ARM13: run `48167581938`; JVM job `147836510647` — SUCCESS; ARM13 job `147836835999` — SUCCESS.

Both corrected runtime summaries show:

- `fck_response_hook_status=REGISTERED`;
- `fck_response_hook_failure_reasons=[]`;
- `fck_file_info_request_count=0`;
- `fck_file_info_response_count=0`;
- no DTO categories and no Track-ID match/unseen/absent events.

The corrected API-102 Response hook therefore registers in the disposable #120 Android 13 clone under both clone-alone and publisher-first HOST0 test arrangements. It has **not** yet observed a real FileInfoApi invocation or response.

The current ARM13 harness deliberately performs no login and no audio playback. Its main-screen lifecycle pass cannot be treated as evidence of a FileInfo response, DTO, Track-ID correlation or audible replacement. The next test must trigger a genuine authorized playback-driven FileInfoApi call; do not fabricate a response or synthetic success.

An intermediate run `48167345558` failed only because a static regression still expected the previous test marker. That expectation was corrected in `6b5ffec6737a359b6021b6c675e7b19c3808876a`; the latest JVM and ARM13 runs above pass.

No `[export-beta-audio]` marker or workflow-dispatch export was used. No BETA109, owner APK, owner-phone installation or owner-device test was created.

## Exact next actions

1. Do not rerun the completed constructor-registration workflows. The exact Response class and all-constructor hook are now proven to register in the disposable #120 Android 13 process.
2. The remaining immediate gap is that the current CI harness performs no login and no audio playback, so it never invokes FileInfoApi: request count and response count are both zero. Establish a minimal, genuine, authorized playback-driven request in a disposable test session. Do not synthesize a Response, invent a successful DTO, or bypass authorization.
3. Once a real FileInfoApi invocation appears, verify that the request Track ID is captured, then observe the actual Retrofit response, DTO category and response Track ID. A match still does not prove current selected Track/Album/Edition/MediaItem/Period/SLOT_B/Generation identity.
4. Only after a real response is observed, implement a minimal isolated DTO rewrite experiment that routes the approved local file through the existing CELIKOM authorized DataSource. Preserve all original identity, signed-grant, SEALED_MP3_READY, first-open, Next, seek and ORIGINAL fallback gates.
5. If the only way to make the response rewrite audible depends on the competitor's Cipher passthrough/sentinel-key behavior, stop at that exact dependency. Do not implement Cipher bypass, DRM/auth bypass, synthetic success, or cache/SQL mutation.
6. Do not create BETA109, export an owner APK, or request an owner-device test until the real authorized path reaches the original renderer.

## Non-negotiable invariants

- No GPL source copying or translation from F_ckCensor.
- No competitor LSPatch wrapper, re-signing or package-replacement workflow.
- No Cipher passthrough, DRM/auth bypass, synthetic success for server errors, SQLite/cache mutation or SQL rewrite.
- Preserve exact Track/Album/MediaItem/Period/SLOT_B/Source/Generation identity.
- Preserve `SOURCE_FIRST_BATCH_READ_ONLY`, signed grant, `SEALED_MP3_READY`, DataSpec range/seek/EOF/close behavior, stale-generation fencing, Next and ORIGINAL fallback.
- Do not weaken existing gates to make a test appear green.
- No BETA109, no owner APK and no owner handset test until a real authorized source path is proven in the original renderer.

## Working method

Continue competitor-led and implementation-first:

**Inspect the working competitor behavior → identify the exact corresponding #120 boundary → implement our own smallest API-102 equivalent → run the disposable clone → inspect the actual failure/output → iterate.**

Do not repeat the already completed static compatibility report as a substitute for testing. Do not send progress reports instead of doing the work. Return to the user only with a concrete runtime result or one precisely evidenced blocker.
