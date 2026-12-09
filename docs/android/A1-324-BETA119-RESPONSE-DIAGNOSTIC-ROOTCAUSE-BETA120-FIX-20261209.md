# CELIKOM Android A1 — BETA119 response diagnostic root cause and BETA120 fix

**Date:** 9 December 2026  
**Repository:** `manufact-test/nomusic`  
**Branch:** `experiment/android-a1-metrica-init-state-observer-arm13-20261112`  
**BETA119 code/build checkpoint:** `743a5c1132b2f3bdfbd5a7f837398456eaf733c6`  
**BETA120 source marker:** `A1_BETA120_FCK_FILEINFO_RESPONSE_PREFETCH_WAIT_20261209`

## 1. BETA119 owner diagnostic

Received and read the complete owner TXT:

- `CELIKOM-A1-Diagnostics-1796832429570.txt`
- 214,015 bytes; 2,624 lines.
- This is the BETA119 diagnostic. Do not request the already analyzed BETA117 TXT again.

Confirmed observations:

- The Retrofit Response constructor hook is registered and observes real HTTP 2xx responses.
- Some observed response bodies are `QU8` and are not eligible FileInfo DTO responses.
- Other observed responses have body class `MusicBackendResponse`, are recognized as `FILEINFO_SHAPE`, and have a matching request TrackId. The FileInfo response path is therefore reached.
- The response-time grant lookup reports `NO_PENDING` followed by `CACHE_MISS` for one path.
- A second path finds a pending request, waits, then still reports `CACHE_MISS`; its CELIKOM Resolve outcome is `NOT_FOUND`.
- Later Resolve attempts report approved, signed grant validation and Range validation pass, and FileInfoGrantCache completion is accepted. These completions occur after the earlier response cache misses in the ordered trace; no subsequent response-time cache hit or DTO replacement is recorded.
- DTO replacement count remains zero. Cipher marker-key passthrough remains zero because the DTO replacement stage was not reached.

Important interpretation:

- `NO_CURRENT_SOURCE` is the read-only selected-source join result. It is not the gate that stops FileInfo replacement: eligible responses continue into the owner grant lookup.
- The unregistered Parse Response and Response Body getter hooks are not the first stopping point. The registered Response constructor hook observes the eligible FileInfo-shaped response.
- Do not diagnose this as an authorization/session failure alone: the log contains accepted grant-cache completions, but not at the response boundary where the DTO needs the grant.

## 2. First proven failure in BETA119

The defect was in the ordering of `NativeOwnerControlPlane.grantForFileInfoResponse()` and `ExitCallsiteWitness.processFckFileInfoResponse()`.

Before BETA120:

1. The Response constructor reached the exact FileInfo response.
2. `grantForFileInfoResponse(trackId)` checked the cache.
3. If there was no pending request, it returned `null` after recording `FILEINFO_RESPONSE_NO_PENDING` and `FILEINFO_RESPONSE_CACHE_MISS`.
4. Only after that return, `processFckFileInfoResponse()` started `warmFileInfoGrantFromPublisherTrackId(trackId)`.
5. That new Resolve could only warm a later response; it was already too late to patch the current DTO.

This is the concrete response-boundary ordering defect. The separate case where an existing pending Resolve completed with `NOT_FOUND` remains a valid fail-closed outcome; no unsigned or unapproved replacement may be substituted.

## 3. Competitor comparison

Reviewed the current project handoffs:

- `A1-299-COMPETITOR-LED-DEFECT-CLOSURE-PROTOCOL-20261207.md`
- `A1-312-FCKCENSOR-RESPONSE-LOADER-CORRELATION-HANDOFF-20261208.md`
- `A1-310-FCKCENSOR-FILEINFO-RESPONSE-BOUNDARY-COMPATIBILITY-20261208.md`

The relevant F_ckCensor behavior is a Response-constructor-boundary FileInfo rewrite using the exact response TrackId and an already available replacement mapping. CELIKOM already has its own Response constructor observation and DTO patcher. The missing CELIKOM behavior was ensuring its own signed grant resolve is started before the response path gives up when no pending request exists.

No competitor source, binary, obfuscated identifier or signature material was copied. The change below uses CELIKOM's own signed Resolve contract and cache.

## 4. BETA120 targeted change

Changed only the response-time grant availability sequence:

- `grantForFileInfoResponse(publisherTrackId)` still checks the exact TrackId and current owner epoch.
- If the grant is absent and no pending request exists, it starts `warmFileInfoGrantFromPublisherTrackId(publisherTrackId)` for that exact response TrackId before returning.
- It re-reads the pending slot and waits up to 3 seconds on a non-main thread only.
- Android's main thread is never blocked; it starts the prefetch and returns without waiting.
- After the wait/start, it re-reads the exact TrackId grant cache.
- Removed the old late prefetch from `processFckFileInfoResponse()`; the only response-side prefetch now happens inside the grant lookup, before the current response is abandoned.
- If Resolve is not found, grant validation fails, Range validation fails, the wait times out, or the owner epoch changes, the original DTO remains untouched.

No changes were made to Cipher marker-key behavior, the retired Child → Factory → DataSource route, the source-first admission gates, the signed grant contract or the single HONOR 50 test-installation rule.

## 5. Regression coverage

- Extended `FileInfoGrantCacheTest` with a successful asynchronous completion/wait regression.
- Extended `test_a1_issuer_proxy_contract.py` to assert that the exact-ID prefetch is started inside `grantForFileInfoResponse()` before its pending wait, and that no late prefetch remains in `processFckFileInfoResponse()`.
- Updated the BETA120 owner artifact name, build marker and existing static checks to match the new owner trial.

## 6. CI state at document creation

- Main BETA120 workflow run: [48358786906](https://github.com/manufact-test/nomusic/actions/runs/48358786906).
- JVM issuer/response/cache/DTO/owner-export contract job: **SUCCESS**.
- Disposable native ARM13 job: **IN PROGRESS** at the time this document was written.
- Separate renderer-observer JVM workflow for the BETA120 marker: [48358584007](https://github.com/manufact-test/nomusic/actions/runs/48358584007) — **SUCCESS**.
- No BETA120 APK has been declared ready or delivered yet.
- Green CI, successful native clone launch, hook registration, Resolve approval or cache completion are not acoustic proof.

## 7. Next action

1. Wait for the ARM13 job in run 48358786906 to finish.
2. If all required gates pass, run the BETA120 owner-only export path and verify the exact APK, provenance and SHA-256. Keep any GitHub Draft Release unpublished.
3. Deliver BETA120 for `UPDATE_EXISTING` on the one existing HONOR 50 (Android 13) installation only. Do not uninstall, clear data, sign out, create another Yandex Music installation or request another account.
4. Ask for the new BETA120 TXT only after the owner has tested it.
5. In that TXT, first check whether the response boundary now records a grant cache hit after the response-side prefetch/wait, then whether `AUDIO_FCK_FILEINFO_REPLACEMENT` increments.
6. Only after an actual DTO replacement is confirmed may Cipher marker-key passthrough be investigated. Acceptance still requires audible alternate audio on HONOR 50.
