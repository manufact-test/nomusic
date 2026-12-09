# A1-311 — F_ckCensor #120 Retrofit Response boundary, independent API-102 witness

> **ARCHIVE ONLY — NOT A CURRENT BETA112 EXECUTION INSTRUCTION (2026-12-09):** The owner has already approved implementation and testing of the complete F_ckCensor-style FileInfo Response + marker-key Cipher behavior in CELIKOM. Earlier instructions in this file that prohibited FileInfo/DTO/URL replacement, Cipher pass-through, owner APK export, or required the old Child → Factory → DataSource / publisher-semantic receipt route are superseded for BETA112. Any old “stop”, “do not implement”, “no APK”, or “request another approval” instruction below describes a previous stage and is not a current blocker. This file is retained for historical evidence only. Current execution status and remaining work are defined by `docs/android/NEXT-CHAT.md`, `docs/android/A1-315-BETA112-FCK-FILEINFO-CIPHER-REQUEST-SCOPED-TRIAL-20261209.md`, and `docs/android/A1-299-COMPETITOR-LED-DEFECT-CLOSURE-PROTOCOL-20261207.md`. The agreed implementation is independent reproduction of behavior; GPL source, binaries, obfuscated identifiers and signing material are not copied.


Date: 2026-12-08  
Repository: `manufact-test/nomusic`  
Branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`  
Code commit: `a78941fb2f20c9280900a839f0269555444214a4`  
Parser/test commit: `82718cc9e90f8dc506d24bfbfc5bd2152edda078`

## Why this experiment exists

A1-310 was a static comparison only. It prematurely treated the F_ckCensor response path as closed. That was incorrect: the exact #120 Retrofit Response boundary had not been runtime-tested.

The original F_ckCensor module is built against legacy Xposed API 82 (`IXposedHookLoadPackage`, `XC_MethodHook`, `de.robv.android.xposed:api:82`). CELIKOM uses LibXposed API 102 (`XposedModule`, `io.github.libxposed:api:102.0.0`). Directly dropping the original module into CELIKOM's API-102 module is not established. The behavior-level hook is therefore being independently implemented in the existing CELIKOM #120 disposable-clone witness, without copying competitor source.

## Implemented

In `android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/ExitCallsiteWitness.java`:

1. Reuse the already-existing request-side witness for publisher `FileInfoApi` / `DownloadInfoApi` Retrofit proxies. It hooks `Proxy.newProxyInstance` and the concrete `InvocationHandler.invoke`, preserving the original handler call exactly once.
2. For the pinned 2025 #120 disposable clone only, resolve the exact constructor:
   `retrofit2.Response(okhttp3.Response, Object, okhttp3.ResponseBody)`.
3. Register an API-102 constructor hook before attachBaseContext, with a retry after attach if the Retrofit classes were not yet available.
4. In the hook, inspect only responses whose raw OkHttp representation contains `file-info`. Record finite categories for the body DTO (`GetFileInfoDto`, `FileInfoDto`, null, other) and whether the response URL's Track ID matches a recent Track ID seen at the original `FileInfoApi` request boundary.
5. The request/response Track IDs are compared as SHA-256 digests held in a bounded in-memory map with a 120-second window. Raw IDs, URLs, response contents and credentials are not logged or persisted.

The hook always calls `chain.proceed()` exactly once. It does not mutate the Response, DTO, URL, codec, key, server status, cache, database or audio source.

The parser in `ci/a1_metrica_witness_private_parser.py` now exports the bounded response-hook status, response count, body categories and recent request-TrackId match counts. A focused parser regression covers body-present/null/other, missing Track ID, PID isolation and the fact that hook registration is not audio proof.

## Verification so far

- API-102 lab module build: `Build scoped module privately without uploading binary artifacts` — SUCCESS in workflow run `48154818879`. The built module is private CI input only.
- Issuer proxy + parser JVM job: SUCCESS in workflow run `48154977977`.
- Disposable #120 clone runtime runs `48154818879` and `48154977977` were still in progress at the time of this document. Their final hook-registration and response-event fields must be read before claiming runtime success.
- A separate clone-alone attempt `48154977991` failed before installing the publisher APK because the ARM guest exited during binder boot. It is an infrastructure failure, not a negative result for the Response hook.

## Evidence boundary

A recent request-TrackId match proves only that the same Track ID was observed at the request boundary within the bounded time window. It does NOT prove that the request belongs to the currently selected Track/Album/MediaItem/Period/SLOT_B/Generation, and it does not authorize an alternate source.

The experiment is a read-only runtime witness. It is not a response mutation and does not prove that the competitor's full audio pipeline can be adopted.

## Hard restrictions retained

- No GPL source copied into CELIKOM.
- No competitor LSPatch app or competitor signing/repackaging mechanism.
- No Cipher passthrough, DRM/auth bypass or plaintext-MP3 marker key.
- No synthetic success for server errors.
- No SQLite/cache mutation or SQL rewrite.
- `SOURCE_FIRST_BATCH_READ_ONLY`, exact identity/generation checks, signed grant, `SEALED_MP3_READY`, and ORIGINAL fallback remain unchanged.
- No BETA109 and no owner APK. No owner handset touched.

## Next step

Finish the disposable #120 clone runs. If the exact constructor registers, determine whether a real `file-info` response is observed and whether its body category and request-TrackId correlation match the expected #120 contract. Then assess a separately authored bridge to the existing signed local DataSource without weakening any CELIKOM gate. Do not treat a registration-only result or a recent TrackId match as a working replacement.


---

## A1-312 follow-up — later implementation and corrected runtime status (2026-12-08)

This section supersedes the earlier "Verification so far" and "Next step" status above. The original A1-311 implementation was iterated after its first ARM13 attempt returned `NO_HOOK`.

- `c3911bb9de3df21beddc8ef2e8d61b9af0dcc916`: added an independently authored exact Response constructor selector using binary parameter type names; initial runtime attempt still did not register the hook.
- `7042d40fd1cb307e632157c2d18ac5f2aac56c97`: added loader-provenance attempts from the concrete Retrofit proxy/handler and method types.
- `643757388b6f1938239e01aabdd2bddb62ece8a8`: pinned the experiment to the exact disposable #120 host (versionCode `24025542`), added `FileInfoApi` and `retrofit2.Call` loader resolution, and reason-coded hook failures.
- `cb802b2d3972e523a68663bc9e5d5e373da72f88`: fixed the parser allowlist so `RESPONSE_CLASS_MISSING`, `CLASS_LOOKUP_FAILED`, `NO_MATCHING_CONSTRUCTOR` and `HOOK_REGISTRATION_FAILED` are retained rather than discarded. This corrected a failing test that had reported `NOT_SEEN` instead of `NO_HOOK`.

The failed runs `48162680911` and `48162680903` did **not** produce a valid negative runtime result: both stopped at the parser regression before the ARM13 test stage. The new runs `48164013523` (host0 publisher-first) and `48164013566` (clone-alone) were started from the corrected checkpoint. At the time of this addendum, their ARM13 jobs were still in progress; poll them and inspect the final bounded output before claiming hook registration or response observation.

The API-102 hook remains read-only: it continues the original constructor exactly once and does not mutate response data. Hook registration or request/response Track-ID correlation is not proof of selected-source identity and is not audio replacement. Read A1-312 for the current implementation details and next actions.
