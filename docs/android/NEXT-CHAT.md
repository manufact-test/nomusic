# CELIKOM Android A1 — NEXT CHAT / CURRENT HANDOFF

**Актуально: 9 декабря 2026. BETA117 проверена владельцем на HONOR 50 — слышимой подмены нет. Последняя диагностика уже разобрана. Текущая задача — закрыть отказ выдачи FileInfo grant на response boundary.**

Repository: manufact-test/nomusic  
Branch: experiment/android-a1-metrica-init-state-observer-arm13-20261112  
BETA117 code source commit: 810c6330dec465f1ba8f8dc3c05ecdfceb3ac11c  
Branch tip before this documentation refresh: 88d8c20f10458e8d1e48af5569386ee45162ddde. Handoff documentation commits sit above the code checkpoint. Read the actual live branch tip before changing code; do not reset the branch.

## 1. Current owner result

The owner installed BETA117 as an update to the one existing CELIKOM / Yandex Music installation on HONOR 50 (Android 13). No alternate audio was heard.

The owner diagnostic CELIKOM-A1-Diagnostics-1796828422019.txt has already been received and analyzed. It is not committed to GitHub. Do not ask the owner to resend the same diagnostic.

Full evidence and exact next steps: [A1-320 — BETA117 diagnostic and FileInfo grant-cache miss](A1-320-BETA117-HONOR50-DIAGNOSTIC-FILEINFO-GRANT-CACHE-20261209.md).

## 2. BETA117 artifact and CI

- Build run: [48325549314 — SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/48325549314).
- Source: 810c6330dec465f1ba8f8dc3c05ecdfceb3ac11c.
- APK: [Download BETA117](https://github.com/manufact-test/nomusic/releases/download/untagged-94c39da80a4e1f6ae271/CELIKOM-A1-BETA117-FCK-FILEINFO-CIPHER-HONOR50-20261209.apk).
- SHA-256: 85957a430c4948e41704fa5b5174ce7ef6e4a3b3e401da26edd33cdbb2016821.
- Unpublished Draft Release: https://github.com/manufact-test/nomusic/releases/tag/untagged-94c39da80a4e1f6ae271 (ID 475355893).

Retry run [48328909630](https://github.com/manufact-test/nomusic/actions/runs/48328909630) failed during Android 13 guest boot; its JVM job passed and its delivery steps were skipped. The earlier verified BETA117 APK from run 48325549314 remains the actual delivered artifact.

## 3. Important correction — BETA117 did not change runtime behavior

The source diff changed NativeFileInfoReplacementPolicy.allowsTrackId(key) to NativeGrantContract.isExactTrackId(key). The former already delegated directly to the latter in the parent commit. This was a semantic no-op, not a functional creator-prefetch fix. The prefetch call already existed before BETA117. Do not claim it was fixed or repeat this edit.

## 4. Exact diagnostic result

- Real FileInfo request observed; TrackId recorded.
- Response constructor hook registered and observed actual responses.
- HTTP 2xx and request/response TrackId match confirmed.
- One constructor candidate was unrelated BODY_CLASS_QU8 and correctly rejected.
- Another response contained FILEINFO_SHAPE / BODY_CLASS_MUSICBACKENDRESPONSE, was 2xx and TrackId-correlated, but the response-time lookup returned OWNER_GRANT / PENDING_OR_UNAVAILABLE.
- NO_CURRENT_SOURCE was recorded, but it is not the current patch blocker: the eligible-response path continues to grantForFileInfoResponse() even when the source join is absent.
- DTO replacement count remained zero.
- Cipher hooks were registered and called, but marker-key init and passthrough were zero because the DTO was never patched. Cipher is not yet diagnosed as broken.
- Generic owner resolve/grant counters are shared with the old source-first path and do not prove a FileInfoGrantCache hit for the exact response TrackId.

## 5. Next action — no broad rewrite

Trace the existing chain end to end:

1. StageBAudioEvidence.java — exact original TCA creator prefetch.
2. ExitCallsiteWitness.java — real FileInfo request-side prefetch.
3. NativeOwnerControlPlane.java — asynchronous resolve, grant validation, Range validation and response-time cache lookup.
4. FileInfoGrantCache.java — exact TrackId/owner-epoch pending and completion behavior.
5. ExitCallsiteWitness.java — response grant lookup and DTO patch.

Determine why a valid grant is not available in the cache for the same TrackId at response time. Distinguish creator-key mismatch, prefetch not started, request too late, pending timeout, resolve rejection, validation failure, cache completion rejection, owner-epoch/TTL invalidation and main-thread no-wait behavior.

Add only the minimum privacy-safe diagnostic categories needed to distinguish these states. Never log raw TrackIds, signed URLs, tokens, account data or audio payload. Do not block the main thread or increase timeouts without evidence.

If a concrete code defect is visible, fix it and add a focused regression. If one or two targeted attempts do not close the problem, compare this exact prefetch/response timing boundary with F_ckCensor using A1-310 and A1-312, then independently implement only the missing mechanism. Do not invent another architecture.

Only after the response-time grant is actually available should the DTO patch be tested. Only after a real DTO patch should the marker-key Cipher path be evaluated. Then build the next owner APK.

## 6. Mandatory rules

- Continue from live HEAD; do not reset or discard existing work.
- Do not ask for the already approved FileInfo Response + marker-key Cipher permission again.
- Use only the one existing HONOR 50 installation; UPDATE_EXISTING only.
- No second Yandex Music install, no uninstall, no data wipe, no sign-out or re-authorization.
- Keep the Draft Release unpublished.
- Do not call CI, hook registration, grant resolution, DTO patching or Cipher hook registration acoustic proof. Only audible alternate audio on HONOR 50 is acceptance.
- Do not revive the old Child → Factory → DataSource route for this isolated experiment.
- Do not copy GPL code, binaries, obfuscated identifiers or signing material.
- Follow A1-299: concrete defect → minimal fix + regression; if the cause is not clear after one or two targeted attempts → compare the exact competitor mechanism. No speculative work.

## 7. Required reading

1. This file: docs/android/NEXT-CHAT.md.
2. docs/android/A1-320-BETA117-HONOR50-DIAGNOSTIC-FILEINFO-GRANT-CACHE-20261209.md.
3. docs/android/A1-299-COMPETITOR-LED-DEFECT-CLOSURE-PROTOCOL-20261207.md.
4. docs/android/A1-312-FCKCENSOR-RESPONSE-LOADER-CORRELATION-HANDOFF-20261208.md.
5. docs/android/A1-310-FCKCENSOR-FILEINFO-RESPONSE-BOUNDARY-COMPATIBILITY-20261208.md.
6. android/native-yandex-hooklab/device-host0-trial/README-RU.txt.
7. A1-319 BETA116 report — historical only.

First message for the next chat: [A1-321](A1-321-FIRST-MESSAGE-FOR-NEXT-CHAT-BETA117-GRANT-CACHE-FIX-20261209.md).
