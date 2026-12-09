> **HISTORICAL HANDOFF — CURRENT OWNER PHONE-TRIAL STATE IS IN A1-313 AND NEXT-CHAT.md.** This document records the earlier disposable-clone loader/constructor investigation. Its old instruction to obtain a separate disposable login and its old “no owner APK” restriction are superseded by the explicit owner decision in A1-313. Do not follow those old next-action lines as current instructions. The owner has already received private BETA109 for UPDATE_EXISTING on the existing authenticated HONOR 50; wait for his private phone diagnostic and follow the current NEXT-CHAT.md.

> **HISTORICAL / SUPERSEDED FOR BETA112 (2026-12-09):** This document records the earlier BETA109/BETA110 read-only/source-first decision. The owner has since explicitly authorized the F_ckCensor-style FileInfo Response replacement + marker-key Cipher pass-through route for BETA112. Do not apply the old "no FileInfo mutation / no Cipher" restriction to this experiment, do not require the old Child → Factory → DataSource publisher-receipt path, and do not ask for permission again. Current implementation and status: `docs/android/A1-315-BETA112-FCK-FILEINFO-CIPHER-REQUEST-SCOPED-TRIAL-20261209.md` and `docs/android/NEXT-CHAT.md`. The GPL source-copy boundary remains: reproduce behavior independently; do not copy F_ckCensor source code.


# A1-312 — F_ckCensor #120 Retrofit Response witness: loader provenance and runtime handoff

Date: 2026-12-09 (runtime update to the 2026-12-08 handoff)  
Repository: `manufact-test/nomusic`  
Branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`  
Latest implementation checkpoint: `6b5ffec6737a359b6021b6c675e7b19c3808876a`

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

### 2.1 Runtime constructor compatibility

The first runtime pass resolved the exact `retrofit2.Response` class but found no constructor matching the assumed three-argument ABI. The failure was `NO_MATCHING_CONSTRUCTOR`, not a ClassLoader lookup failure.

The corrected contract now:
- accepts only the exact binary class name `retrofit2.Response`;
- returns every declared constructor of that exact class, without assuming the bundled Retrofit constructor signature;
- registers an API-102 hook for each declared constructor;
- inspects runtime arguments for the actual OkHttp Response, the `file-info` URL marker and the DTO argument.

This is an independently authored, class-scoped equivalent of the competitor's response-constructor boundary. It does not import competitor code and does not mutate the Response.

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
- identifies the raw OkHttp Response among the actual constructor arguments;
- classifies the DTO body into a bounded category;
- extracts the response Track ID only for comparison with the request-side observation;
- compares that ID with a recent Track ID observed at the exact original FileInfoApi invocation boundary;
- emits only finite categories and counts.

The request-side witness now also emits a bounded FileInfoApi invocation count and whether a numeric Track ID was retained. Request IDs remain SHA-256 digests in a bounded in-memory map (maximum 64 entries, 120-second window). Raw IDs, URLs, response content, account data and credentials are not logged or persisted.

The hook always calls `chain.proceed()` exactly once. It does not mutate the Response, DTO, URL, codec, key, server status or audio source. No cache/SQLite/SQL operation is performed.

A request/response Track-ID match proves only that the same Track ID appeared at both boundaries within the time window. It does not prove the currently selected Track/Album/Edition/MediaItem/Period/SLOT_B/Source/Generation identity, and it does not authorize a replacement.

## 3. Implementation history

| Commit | Change |
|---|---|
| `c3911bb9de3df21beddc8ef2e8d61b9af0dcc916` | Added exact Response constructor selection by binary parameter names and the initial API-102 constructor witness |
| `7042d40fd1cb307e632157c2d18ac5f2aac56c97` | Added loader-provenance attempts from the exact Retrofit proxy/handler path |
| `643757388b6f1938239e01aabdd2bddb62ece8a8` | Pinned the #120 disposable host and added FileInfoApi/Call loader resolution plus reason-coded failures |
| `cb802b2d3972e523a68663bc9e5d5e373da72f88` | Added the new bounded failure categories to the parser's accepted error vocabulary |
| `38ff63e23315f3060869a3c5f06bc0b79bd7c62e`–`6b5ffec6737a359b6021b6c675e7b19c3808876a` | Replaced the assumed three-argument constructor selector with exact-class/all-declared-constructor hooks; added runtime argument scanning, bounded FileInfoApi request/Track-ID evidence, parser fields and regressions |

## 4. CI evidence and current status

### 4.1 Previous run — parser defect, not runtime rejection

The run pair from commit `643757388b6f1938239e01aabdd2bddb62ece8a8`:
- `48162680911` — host0 publisher-first run;
- `48162680903` — disposable clone-alone run.

Both stopped at `test_fck_response_hook_failure_reason_is_bounded_and_pid_scoped`. The source emitted a new failure category, but the parser's `ERRORS` allowlist did not include it. The parser discarded the event, returning `NOT_SEEN` where the test expected `NO_HOOK`.

This was a parser/test vocabulary defect. The ARM13 runtime stage was not reached, so these runs are not evidence that the Response hook itself failed to register.

The separate renderer observer JVM regression passed (`48162680890`), and the #170 read-only module compile passed (`48162680751`).

### 4.2 Strict-constructor run pair — completed

The runs from the original handoff are complete:

- `48164013523` — SUCCESS; JVM job `147823861321` SUCCESS; ARM13 job `147824080755` SUCCESS.
- `48164013566` — SUCCESS; ARM13 job `147823861056` SUCCESS.

Their runtime summaries showed `fck_response_hook_status=NO_HOOK`, failure reason `NO_MATCHING_CONSTRUCTOR`, and zero FileInfo responses. The assumed standard three-argument constructor shape did not match the #120 runtime ABI.

### 4.3 All-constructor API-102 runtime pair — completed

The contract was changed to hook every declared constructor of the exact `retrofit2.Response` class and inspect actual constructor arguments. The request-side FileInfoApi witness also gained a bounded invocation count.

- Clone-alone ARM13: run `48167345553`, job `147835656481` — SUCCESS.
- HOST0 publisher-first ARM13: run `48167581938`; JVM job `147836510647` — SUCCESS; ARM13 job `147836835999` — SUCCESS.

Both corrected runtime summaries show:
- `fck_response_hook_status=REGISTERED`;
- `fck_response_hook_failure_reasons=[]`;
- `fck_file_info_request_count=0`;
- `fck_file_info_response_count=0`;
- no DTO body categories and no Track-ID match/unseen/absent events.

This proves that our API-102 Response hook registers in the disposable #120 Android 13 process in both clone-alone and publisher-first HOST0 arrangements. It does **not** prove an actual FileInfoApi request, Retrofit response, DTO, Track-ID correlation or audio replacement.

The current ARM13 harness deliberately performs no login and no audio playback. Its main-screen lifecycle pass does not trigger a FileInfoApi request. This is why the request/response counters remain zero; it is not evidence that the registered hook failed.

An intermediate run `48167345558` failed only because a static regression still expected the old constructor-test marker. The assertion was corrected in `6b5ffec6737a359b6021b6c675e7b19c3808876a`; the latest JVM and ARM13 runs above pass.

No `[export-beta-audio]` marker or workflow-dispatch export was used. No BETA109, owner APK or owner-device test was created.

## 5. Exact next steps

1. Do not rerun the completed constructor-registration workflows. The exact Response class and all-constructor API-102 hook are now proven to register in the disposable #120 Android 13 process.
2. The remaining immediate gap is the absence of a real FileInfoApi invocation. The current CI harness deliberately performs no login and no audio playback; its main-screen lifecycle test does not trigger get-file-info. Do not treat zero request/response counts as a hook-registration failure.
3. Establish a minimal, genuine, authorized playback-driven FileInfoApi request in a disposable test session. Do not synthesize a Response, fabricate a DTO, bypass authorization or convert server errors into success. If a real request cannot be triggered without an authenticated session, record that exact prerequisite rather than weakening the test.
4. Once a real invocation appears, verify that the request Track ID is captured, then observe the actual Retrofit response, DTO category and response Track ID. A match still does not prove current selected Track/Album/Edition/MediaItem/Period/SLOT_B/Source/Generation identity.
5. Only after a real response is observed, implement a minimal isolated DTO rewrite experiment that routes the approved local file through the existing CELIKOM authorized DataSource. Preserve all existing gates and the original renderer.
6. If the only way to make the response rewrite audible depends on the competitor's Cipher passthrough/sentinel-key behavior, stop at that exact dependency. Do not implement Cipher bypass, DRM/auth bypass, synthetic success, or cache/SQL mutation.
7. No BETA109, owner APK export or owner-device testing until the real authorized path reaches the original renderer and the required evidence exists.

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
