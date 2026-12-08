# A1-312 — F_ckCensor #120 Retrofit Response witness: loader provenance and runtime handoff

Date: 2026-12-08  
Repository: `manufact-test/nomusic`  
Branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`  
Latest implementation checkpoint: `cb802b2d3972e523a68663bc9e5d5e373da72f88`

## 1. Purpose

Continue the F_ckCensor-led direction rather than closing it after static analysis. The target is to test the competitor's get-file-info response-boundary strategy in our own CELIKOM LibXposed API-102 module, then determine whether it can be connected to the existing authorized local DataSource and original Yandex renderer.

This is an independently authored CELIKOM experiment. It does not copy or translate F_ckCensor GPL code, and it does not import the competitor's API-82 module or LSPatch wrapper.

## 2. Current implementation

Primary source:
`android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/ExitCallsiteWitness.java`

Constructor contract:
`android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/FckResponseConstructorContract.java`

Parser and regressions:
- `android/native-yandex-hooklab/ci/a1_metrica_witness_private_parser.py`
- `android/native-yandex-hooklab/ci/test_a1_metrica_witness_private_parser.py`
- `android/native-yandex-hooklab/ci/test_a1_issuer_proxy_contract.py`

### 2.1 Exact constructor matching

The independent contract selects the three-argument constructor whose binary parameter names are exactly:

`retrofit2.Response(okhttp3.Response, java.lang.Object, okhttp3.ResponseBody)`

This avoids relying on cross-classloader `Class` object identity for the OkHttp parameter classes. It rejects wrong arity, wrong raw-response type, wrong body type and unrelated classes.

### 2.2 Exact #120 scope

The hook is gated to:
- namespaced disposable-clone package `pro.celikom.yandex.nativeclonelab` (the clone contains the pinned Yandex #120 app build; it is not the owner's installed `ru.yandex.music` package);
- the clone's main process;
- the pinned 2025 #120 build with versionCode `24025542`;
- the disposable clone runtime only.

It is not enabled for #170 or the owner's installed Yandex app.

### 2.3 Loader provenance

The first runtime attempt used a loader that did not result in hook registration. The follow-up now resolves the Retrofit class through loaders derived from the exact FileInfo API path:

1. `FileInfoApi` interface classloader;
2. `retrofit2.Call` return-type classloader from that API;
3. concrete Retrofit invocation-handler classloader;
4. exact publisher API method return-type classloader;
5. requested proxy classloader.

The hook reports a finite reason category for class lookup or constructor registration failure. It does not silently treat an unavailable loader as success.

### 2.4 Read-only response witness

For a matching `file-info` response, the witness:
- classifies the response body into a bounded DTO category;
- extracts the response Track ID only for comparison with the request-side observation;
- compares that ID with a recent Track ID observed at the exact original FileInfoApi invocation boundary;
- emits only finite categories and counts.

Request IDs are retained as SHA-256 digests in a bounded in-memory map (maximum 64 entries, 120-second window). Raw IDs, URLs, response content, account data and credentials are not logged or persisted.

The hook always calls `chain.proceed()` exactly once. It does not mutate the Response, DTO, URL, codec, key, server status or audio source. No cache/SQLite/SQL operation is performed.

A request/response Track-ID match proves only that the same Track ID appeared at both boundaries within the time window. It does not prove the currently selected Track/Album/Edition/MediaItem/Period/SLOT_B/Source/Generation identity, and it does not authorize a replacement.

## 3. Implementation history

| Commit | Change |
|---|---|
| `c3911bb9de3df21beddc8ef2e8d61b9af0dcc916` | Added exact Response constructor selection by binary parameter names and the initial API-102 constructor witness |
| `7042d40fd1cb307e632157c2d18ac5f2aac56c97` | Added loader-provenance attempts from the exact Retrofit proxy/handler path |
| `643757388b6f1938239e01aabdd2bddb62ece8a8` | Pinned the #120 disposable host and added FileInfoApi/Call loader resolution plus reason-coded failures |
| `cb802b2d3972e523a68663bc9e5d5e373da72f88` | Added the new bounded failure categories to the parser's accepted error vocabulary |

## 4. CI evidence and current status

### 4.1 Previous run — parser defect, not runtime rejection

The run pair from commit `643757388b6f1938239e01aabdd2bddb62ece8a8`:
- `48162680911` — host0 publisher-first run;
- `48162680903` — disposable clone-alone run.

Both stopped at `test_fck_response_hook_failure_reason_is_bounded_and_pid_scoped`. The source emitted a new failure category, but the parser's `ERRORS` allowlist did not include it. The parser discarded the event, returning `NOT_SEEN` where the test expected `NO_HOOK`.

This was a parser/test vocabulary defect. The ARM13 runtime stage was not reached, so these runs are not evidence that the Response hook itself failed to register.

The separate renderer observer JVM regression passed (`48162680890`), and the #170 read-only module compile passed (`48162680751`).

### 4.2 Corrected run pair

After the allowlist fix in `cb802b2d3972e523a68663bc9e5d5e373da72f88`, GitHub started:

- `48164013523` — host0 publisher-first ARM13. JVM contract job `147823861321` completed SUCCESS; ARM13 job `147824080755` was IN PROGRESS at the last status check.
- `48164013566` — disposable clone-alone ARM13. ARM13 job `147823861056` was IN PROGRESS at the last status check.

At the last status check, the corrected runs had passed the parser/contract gates and were progressing through private #120 XAPK/observer preparation. They had not yet supplied a final ARM13 runtime verdict. Re-check the actual run/job status and final logs before drawing conclusions.

The current push did not include `[export-beta-audio]` and no workflow-dispatch export was requested. Owner APK packaging and draft-release steps must remain skipped. No BETA109 has been created and no owner handset has been used.

## 5. Exact next steps

1. Poll runs `48164013523` and `48164013566` to completion. Do not start duplicate runs while they are active.
2. Read the bounded parser output from the completed job logs. Capture these fields:
   - `fck_response_hook_status`;
   - `fck_response_hook_failure_reasons`;
   - `fck_file_info_response_count`;
   - `fck_file_info_response_body_categories`;
   - `fck_response_request_trackid_match_count`;
   - `fck_response_request_trackid_unseen_count`;
   - `fck_response_trackid_absent_count`.
3. If status is `NO_HOOK`, use the exact failure reason and loader origin to correct the precise failed step. Do not repeat the old context-loader approach or broaden hooks speculatively.
4. If status is `REGISTERED` but response count is zero, establish whether the test window actually triggered FileInfoApi/get-file-info; trace the exact #120 request path in the disposable clone.
5. If a response is observed, verify DTO category and request/response Track-ID correlation. Then continue the experiment toward an isolated response rewrite that supplies the approved local file through CELIKOM's existing authorized local DataSource.
6. Preserve the original player/renderer. Do not create a second player.
7. If the response rewrite requires the competitor's Cipher passthrough/sentinel-key behavior, stop at that exact dependency. Do not implement Cipher bypass. Report the concrete data/decoder dependency and investigate whether the existing authorized DataSource can provide the bytes without it.
8. Do not call the direction closed merely because a first hook attempt failed. Continue through exact failure correction and a real isolated playback experiment, within the stated safety and architecture constraints.

## 6. Hard invariants

- No GPL source copying or translation from F_ckCensor.
- No API-82 module adoption, LSPatch wrapper, signature bypass, re-signing or Yandex package replacement.
- No Cipher passthrough, DRM/auth bypass or plaintext-MP3 sentinel key.
- No synthetic success for no-rights or other server errors.
- No SQLite/cache mutation or SQL rewrite without a separately proven #120 defect and regression.
- Keep exact Track/Album/Edition/MediaItem/Period/SLOT_B/Source/Generation checks.
- Keep `SOURCE_FIRST_BATCH_READ_ONLY`, signed grant, `SEALED_MP3_READY`, DataSpec range/seek/EOF/close behavior, stale-generation fencing, Next and ORIGINAL fallback unchanged.
- No BETA109, owner APK export or owner-device testing until a real authorized path reaches the original renderer and the required evidence exists.

## 7. Working rule

**Working competitor → exact #120 boundary → our own API-102 implementation → disposable clone runtime → actual response evidence → isolated replacement experiment → original-player audio proof.**

The next chat must continue from the live branch tip and these exact run IDs. Do not restart the research from zero, and do not substitute another theoretical compatibility report for the pending runtime work.
