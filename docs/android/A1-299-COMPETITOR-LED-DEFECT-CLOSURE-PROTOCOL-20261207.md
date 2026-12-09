> **CURRENT EXECUTION UPDATE (2026-12-09):** BETA117 has been tested on the owner's HONOR 50 and produced no audible replacement. The current blocker is the FileInfo response-time grant lookup, not the Response constructor registration. See [A1-320](A1-320-BETA117-HONOR50-DIAGNOSTIC-FILEINFO-GRANT-CACHE-20261209.md) and [NEXT-CHAT.md](NEXT-CHAT.md). The BETA115/BETA112 execution details retained below are historical.

# A1-299 — CELIKOM Android A1: mandatory competitor-led execution contract

Date: 2026-12-09 — current execution checkpoint BETA117  
Repository: manufact-test/nomusic  
Branch: experiment/android-a1-metrica-init-state-observer-arm13-20261112

## 0. Owner decision and test installation

The owner has already approved the FileInfo Response + marker-key Cipher experiment based on the F_ckCensor behavior. Do not ask for the same permission again.

All acoustic checks use **one existing CELIKOM / Yandex Music installation** on HONOR 50 (Android 13), already authorized with the owner's main account. Owner APKs are installed in place using UPDATE_EXISTING. Never create or use a second Yandex Music installation.

“Stock Yandex player/decoder” means the audio path inside that same test installation. A GitHub Draft Release is only an unpublished APK delivery envelope, not another application or installation.

BETA117 was delivered and tested. No alternate audio was heard. Its exact diagnostic and the next engineering task are recorded in A1-320. Do not wait for the owner to repeat the same diagnostic.

## 1. Active experiment

The agreed isolated chain is:

**real FileInfo request TrackId → correlated successful Retrofit FileInfo Response → CELIKOM signed MP3 grant for the same TrackId → structural FileInfo DTO URL/codec/key/bitrate rewrite → marker-key-only Cipher pass-through → Yandex player/decoder in the same single test installation.**

The old Child → Factory → DataSource source-first route is not part of this isolated experiment. Do not re-enable or combine it by assumption.

## 2. BETA117 result and current failure boundary

BETA117 source: 810c6330dec465f1ba8f8dc3c05ecdfceb3ac11c.  
Build run: [48325549314 — SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/48325549314).  
APK: [CELIKOM-A1-BETA117-FCK-FILEINFO-CIPHER-HONOR50-20261209.apk](https://github.com/manufact-test/nomusic/releases/download/untagged-94c39da80a4e1f6ae271/CELIKOM-A1-BETA117-FCK-FILEINFO-CIPHER-HONOR50-20261209.apk).  
SHA-256: 85957a430c4948e41704fa5b5174ce7ef6e4a3b3e401da26edd33cdbb2016821.  
Draft Release: https://github.com/manufact-test/nomusic/releases/tag/untagged-94c39da80a4e1f6ae271 — unpublished.

The owner diagnostic confirms:

- real FileInfo request observed and TrackId recorded;
- Response constructor hook registered and observing actual responses;
- HTTP 2xx and request/response TrackId match;
- a FileInfo-shaped response body was found;
- response-time grant lookup returned OWNER_GRANT / PENDING_OR_UNAVAILABLE;
- DTO replacement remained zero;
- Cipher marker initialization and passthrough remained zero because the DTO was not patched.

NO_CURRENT_SOURCE was recorded for the FileInfo-shaped response, but the current response code continues to the grant lookup whenever the response is otherwise eligible. It is not the present DTO-patch blocker.

**BETA117 correction:** the change from NativeFileInfoReplacementPolicy.allowsTrackId(key) to NativeGrantContract.isExactTrackId(key) was a semantic no-op. The wrapper already returned that exact method in the parent commit. The creator-prefetch call existed before BETA117. Do not describe BETA117 as a functional creator-prefetch fix.

The current known failure boundary is the FileInfoGrantCache lookup at response time. The exact reason the grant is absent is not yet proven. Shared PREFETCH/resolve/grant counters cannot be attributed specifically to the FileInfo cache. See A1-320 for the event-by-event evidence and source locations.

## 3. Mandatory execution protocol

1. Start from the live branch tip. Read the actual HEAD and inspect the diff; never reset the branch to an older source checkpoint or discard changes.
2. Read the latest owner diagnostic before changing code. Do not ask for a diagnostic that has already been supplied and analyzed.
3. Name the first proven failing boundary from the evidence. Separate confirmed facts from hypotheses.
4. If a concrete defect is visible in the live CELIKOM code, make the smallest correction and add a focused regression. Do not broaden the change.
5. If the cause is not established after one or two targeted attempts, stop speculative implementation and compare that exact boundary with the working competitor behavior documented in A1-310/A1-312. Reproduce only the missing mechanism independently.
6. Do not use a green CI run, hook registration, response observation, grant resolution, DTO patch, APK delivery or Cipher hook registration as acoustic proof.
7. After a focused fix and regression pass, build the next owner APK. Verify the exact artifact, signer, checksum and unpublished Draft Release before sending its link.
8. Only the audible alternate audio on HONOR 50 in the one existing installation is acceptance.

## 4. Current next task — close the response-time grant miss

Trace the existing chain, without creating a new audio architecture:

- StageBAudioEvidence.java: exact original TCA creator prefetch.
- ExitCallsiteWitness.java: real FileInfo request-side prefetch and Response handling.
- NativeOwnerControlPlane.java: asynchronous CELIKOM resolve, signed grant/Range validation, response-time lookup and bounded wait.
- FileInfoGrantCache.java: exact TrackId and owner-epoch cache, pending coalescing, completion and invalidation.

Determine whether the creator key and FileInfo request/response key are the same, whether prefetch starts, whether resolve finishes before the Response, whether validation passes, and whether the cache accepts and retains the grant. Distinguish no pending entry from a pending timeout and from a completed-but-invalid/stale entry.

Add only minimal privacy-safe diagnostic categories. Never log raw TrackIds, signed URLs, access tokens, account data or audio payload. Do not block the main thread or increase the timeout without evidence.

If a specific defect is confirmed, fix it and test it. If the path remains unclear after one or two targeted attempts, compare the exact prefetch/response timing with F_ckCensor and independently port the missing behavior. Do not repeat broad static audits or unrelated renderer work.

Do not evaluate Cipher as the current failure until a real DTO patch and marker-key initialization are observed. The Cipher path has not yet been reached.

## 5. Historical BETA112 baseline

BETA112 introduced the request-scoped FileInfo grant cache:

- one cache and pending request per exact TrackId;
- same-TrackId requests coalesced;
- different TrackIds do not supersede each other;
- completion accepted only for the current pending token;
- owner epoch, TTL and bounded cache limits;
- Stop/Start clears cache and releases waiters;
- separate FileInfo executor;
- response lookup waits up to three seconds for a pending grant on a non-main thread.

BETA112 source commit: 4605bcf527cdbc141530ae1061151578cff25bcc. Its original implementation and test history remain in A1-315. BETA115/BETA116 response-boundary changes remain in A1-318/A1-319 as historical checkpoints.

## 6. Hard invariants

- One existing HONOR 50 installation only; UPDATE_EXISTING only.
- No uninstall, app-data clear, sign-out, re-authorization or second Yandex Music copy.
- No publication of GitHub Draft Releases.
- No GPL source/binary/obfuscated-identifier/signing-material copying from F_ckCensor.
- No synthetic HTTP success or bypass of publisher authorization/error semantics.
- No SQLite/cache/SQL mutation without a separately reproduced defect and narrow regression.
- Keep original-response fallback for all ineligible, stale, unapproved or failed cases.
- Do not revive the old Child → Factory → DataSource route in this isolated experiment.
- Do not claim “fixed”, “ready” or “works” until the artifact is verified; do not claim acoustic success until the owner actually hears the alternate audio.

## 7. Reference documents

- NEXT-CHAT.md — canonical live handoff.
- A1-320 — current BETA117 owner diagnostic and FileInfo grant-cache task.
- A1-310 — F_ckCensor FileInfo response-boundary behavior.
- A1-312 — response loader and runtime history.
- A1-315 through A1-319 — historical BETA112–BETA116 implementation and diagnostic records.
