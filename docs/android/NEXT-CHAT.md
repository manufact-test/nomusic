# CELIKOM Android A1 — Next Chat

Repository: `manufact-test/nomusic`  
Branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`  
Latest implementation checkpoint: `cb802b2d3972e523a68663bc9e5d5e373da72f88`  
Current branch tip is the documentation handoff commit following that implementation checkpoint. Always fetch the live HEAD before editing; do not reset or discard later commits.

## Read first

1. `docs/android/A1-312-FCKCENSOR-RESPONSE-LOADER-CORRELATION-HANDOFF-20261208.md`
2. `docs/android/A1-311-FCKCENSOR-RETROFIT-RESPONSE-API102-RUNTIME-WITNESS-20261208.md`
3. `docs/android/A1-310-FCKCENSOR-FILEINFO-RESPONSE-BOUNDARY-COMPATIBILITY-20261208.md`
4. `docs/android/A1-FCKCENSOR-ANDROID-MODULE-REWORK-HANDOFF-20261208.md`
5. `docs/android/CELIKOM-COMPETITOR-ANDROID-RESEARCH-DOSSIER-20261208.md` (sections 5–7)
6. `docs/android/A1-299-COMPETITOR-LED-DEFECT-CLOSURE-PROTOCOL-20261207.md`

## Current objective

Continue the F_ckCensor-led experiment. We are deliberately testing the competitor's **Retrofit get-file-info response-boundary approach** in our own LibXposed API-102 module. Do not prematurely close this direction because the first hook attempt failed. The immediate task is to finish the current disposable #120 ARM13 runs, obtain a runtime witness for the Response constructor, and then continue toward a minimal isolated replacement experiment that feeds the existing authorized local DataSource.

The actual product goal remains audible substitution of one approved local audio file in the original Yandex player. A registered hook alone is not product success.

## Current implementation state

- The independent API-102 Response-constructor witness is in `android/native-yandex-hooklab/exit-callsite-witness-module/...`, principally `ExitCallsiteWitness.java` and `FckResponseConstructorContract.java`.
- It selects the exact `retrofit2.Response(okhttp3.Response, Object, okhttp3.ResponseBody)` constructor by binary parameter type names, avoiding cross-classloader `Class` identity assumptions.
- It is armed only for the disposable Yandex #120 host with package versionCode `24025542` in the main process.
- Loader resolution now tries the exact `FileInfoApi` interface loader, its `retrofit2.Call` return-type loader, the concrete Retrofit invocation-handler loader, the exact API method return loader, and the proxy loader.
- The hook observes only `file-info` responses, categorizes the DTO body and compares response Track ID with a recent request-side Track ID. Request IDs are held only as bounded in-memory SHA-256 digests (64 entries, 120-second window).
- The constructor is always continued unchanged exactly once. No Response/DTO/URL/codec/key/status mutation is implemented yet.
- Parser failure categories are now allowlisted. The previous false `NOT_SEEN` test failure was fixed in `cb802b2d3972e523a68663bc9e5d5e373da72f88`.

## Latest CI state at handoff

The parser/contract correction is committed. Current runs:

- Host0 publisher-first ARM13 run: `48164013523`; JVM job `147823861321` = SUCCESS; ARM13 job `147824080755` = IN PROGRESS.
- Disposable clone-alone ARM13 run: `48164013566`; ARM13 job `147823861056` = IN PROGRESS.
- At the last status check, both ARM13 jobs had passed the earlier source/build/test gates and were still working through private #120 XAPK / own observer preparation. Poll the existing runs; do not assume they have completed and do not start duplicate runs unnecessarily.

Previous attempt `643757388b6f1938239e01aabdd2bddb62ece8a8` triggered runs `48162680911` and `48162680903`. Both ARM13 jobs stopped at the parser regression: the new failure codes were absent from the parser's `ERRORS` allowlist, so the event was discarded and the test saw `NOT_SEEN` instead of `NO_HOOK`. This was a parser/test defect, **not** a runtime NO_HOOK result. The corrected allowlist is in the current checkpoint. The #170 read-only module compile and renderer JVM regression from that attempt passed.

The current push did not contain `[export-beta-audio]` and did not request workflow-dispatch export. Owner-phone APK packaging/draft-release steps must remain skipped. Do not create BETA109 or export an owner APK.

## Exact next actions

1. Poll runs `48164013523` and `48164013566` to completion. Inspect the final job logs and the privacy-safe parser output fields:
   - `fck_response_hook_status`
   - `fck_response_hook_failure_reasons`
   - `fck_file_info_response_count`
   - `fck_file_info_response_body_categories`
   - `fck_response_request_trackid_match_count`
   - `fck_response_request_trackid_unseen_count`
   - `fck_response_trackid_absent_count`
2. Distinguish hook registration from an actual `file-info` response event. If no hook registered, use the exact failure reason and loader provenance to correct the implementation; do not make broad speculative loader changes.
3. If the hook registers but no response event appears, trace the actual #120 FileInfoApi call path in the disposable clone and determine whether the selected request is made during the test window.
4. If a response is observed, confirm its body category and request/response Track-ID correlation. This correlation alone does not prove current selected Track/Album/Edition/MediaItem/Period/SLOT_B/Generation identity.
5. Continue toward a small isolated response-rewrite experiment only after the real boundary and DTO are observed. Try to feed the already-authorized local file through the existing CELIKOM DataSource path; do not replace the original player or create a parallel player.
6. If the only way to make the competitor's response rewrite audible depends on its Cipher passthrough/sentinel-key behavior, stop at that exact dependency. Do not implement Cipher bypass or DRM/auth bypass; report the concrete technical dependency, not a generic NO-GO.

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
