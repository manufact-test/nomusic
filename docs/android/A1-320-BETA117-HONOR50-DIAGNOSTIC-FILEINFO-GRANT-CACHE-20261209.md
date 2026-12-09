# A1-320 — BETA117 HONOR 50 diagnostic: FileInfo grant-cache miss

> **HISTORICAL CHECKPOINT:** This report records the BETA117 owner diagnostic only. The subsequent BETA119 owner trial and the pending new diagnostic are documented in [A1-322](A1-322-BETA119-HONOR50-OWNER-TRIAL-NEXT-DIAGNOSTIC-20261209.md) and the canonical [NEXT-CHAT.md](NEXT-CHAT.md). The BETA117 TXT was already received and analyzed; do not request it again.

Date: 2026-12-09  
Repository: manufact-test/nomusic  
Branch: experiment/android-a1-metrica-init-state-observer-arm13-20261112  
BETA117 source commit: 810c6330dec465f1ba8f8dc3c05ecdfceb3ac11c  
Branch tip when this report was prepared: 88d8c20f10458e8d1e48af5569386ee45162ddde (documentation/retry commit after the BETA117 source checkpoint).

## 1. Current result

The owner tested BETA117 on the single existing CELIKOM / Yandex Music installation on HONOR 50, Android 13. **No audible CELIKOM replacement was heard.**

The owner diagnostic was supplied directly in chat as:

CELIKOM-A1-Diagnostics-1796828422019.txt

The diagnostic itself is not committed to GitHub. Its relevant evidence is recorded below so the next chat does not need to ask the owner to send the same file again.

## 2. BETA117 source change — important correction

BETA117 was described as a creator-prefetch timing fix. Inspection of the actual commit diff and both sides of the changed call shows that this was **not a behavioral change**.

The only source-line change in StageBAudioEvidence.java changed:

- Before: NativeFileInfoReplacementPolicy.allowsTrackId(key)
- After: NativeGrantContract.isExactTrackId(key)

But NativeFileInfoReplacementPolicy.allowsTrackId(trackId) already returned NativeGrantContract.isExactTrackId(trackId) in the parent commit a90304fa3d87ce7fcd191aefe35efa1a9723f830. The two expressions are semantically identical.

The other BETA117 changes updated static-test expectations and the diagnostic build marker. The creator-prefetch call itself already existed before BETA117.

**Do not describe BETA117 as having fixed or newly enabled creator prefetch. Do not repeat this no-op edit.** Treat BETA117 as the current tested source checkpoint, but do not assume it changed runtime behavior relative to its parent.

## 3. Verified BETA117 delivery

The original BETA117 build completed successfully:

- Workflow: [48325549314 — SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/48325549314)
- Source commit: 810c6330dec465f1ba8f8dc3c05ecdfceb3ac11c
- APK: CELIKOM-A1-BETA117-FCK-FILEINFO-CIPHER-HONOR50-20261209.apk
- Size: 71,843,820 bytes
- SHA-256: 85957a430c4948e41704fa5b5174ce7ef6e4a3b3e401da26edd33cdbb2016821
- [Download BETA117 APK](https://github.com/manufact-test/nomusic/releases/download/untagged-94c39da80a4e1f6ae271/CELIKOM-A1-BETA117-FCK-FILEINFO-CIPHER-HONOR50-20261209.apk)
- [Unpublished Draft Release](https://github.com/manufact-test/nomusic/releases/tag/untagged-94c39da80a4e1f6ae271)
- Draft Release ID: 475355893
- Tag: celikom-a1-owner-48325549314-2
- The release is a private/unpublished delivery draft, not a second application or installation.

A later retry, [48328909630](https://github.com/manufact-test/nomusic/actions/runs/48328909630), ran on documentation HEAD 88d8c20. Its JVM job passed, but the native job failed at “Boot fresh native ARM64 plus ARMv7 Android13 guest”; the 75-second stage and delivery steps were skipped. This retry did not produce a new APK and does not invalidate the already verified BETA117 asset from run 48325549314.

## 4. Exact BETA117 diagnostic findings

The file begins with LOG_TRIMMED KEEP_LAST_32KB. The retained diagnostic still contains the relevant response events and final summary. Do not interpret missing early events as proof that a hook was never registered.

### 4.1 FileInfo request and Response boundary

Confirmed events:

- AUDIO_FCK_REQUEST / FILE_INFO_API / TRACK_ID_RECORDED.
- AUDIO_FCK_RESPONSE_HOOK / EXPORT_SUMMARY / REGISTERED.
- AUDIO_FCK_RESPONSE_OBSERVATIONS / EXPORT_SUMMARY / FEW.
- The Response constructor hook observed actual responses.

The first observed constructor candidate was not the FileInfo DTO:

- BODY_CLASS_QU8 / BODY_OTHER.
- HTTP_STATUS = HTTP_2XX.
- Response TrackId matched a recent FileInfo request.
- Join result = RESPONSE_NOT_ELIGIBLE.

A later constructor candidate did contain the FileInfo-shaped object:

- Response constructor category = FILEINFO_SHAPE.
- Body class = BODY_CLASS_MUSICBACKENDRESPONSE.
- HTTP_STATUS = HTTP_2XX.
- Response TrackId = REQUEST_TRACKID_MATCH.
- Join result = NO_CURRENT_SOURCE.

Important: NO_CURRENT_SOURCE is not the reason the DTO patch was skipped in this code path. processFckFileInfoResponse() records the join result, but after that it returns only when the response is not eligible or the body is null. For an eligible response it proceeds to grantForFileInfoResponse(trackId), even when the source join is NO_CURRENT_SOURCE. Do not waste the next attempt trying to repair the old source-first join unless new evidence shows a separate blocker.

### 4.2 The actual stopping point

For the FileInfo-shaped, 2xx, request-correlated response, the diagnostic then records:

- AUDIO_FCK_REPLACEMENT / OWNER_GRANT / PENDING_OR_UNAVAILABLE.
- AUDIO_FCK_FILEINFO_REPLACEMENT = NONE.
- AUDIO_FCK_FILEINFO_REPLACEMENT_MISSES = FEW.

Therefore the response boundary is reached, but the response-time CELIKOM grant lookup returns no usable grant. The DTO patcher is not reached for this response.

### 4.3 Cipher is downstream and not yet diagnosed as broken

The diagnostic records:

- Cipher hook = REGISTERED.
- Cipher init hooks = 6.
- Cipher transform hooks = 12.
- Cipher marker init = NONE.
- Cipher passthrough = NONE.
- Cipher unsupported = NONE.

Because the FileInfo DTO was not patched with the marker key, the marker-key Cipher path was never entered. Do not label Cipher as the current defect or start changing its implementation before DTO replacement is observed.

### 4.4 Shared grant counters are not proof of a FileInfo cache hit

The summary also contains nonzero generic counters such as PREFETCH_STARTED, SIGNED_MPEG_READY, OWNER_RESOLVE_APPROVED, OWNER_SIGNED_GRANT_VALID and OWNER_AUDIO_RANGE_VALID. It also contains OWNER_RESOLVE_NOT_FOUND events.

These counters are shared by existing owner/source-first and FileInfo grant code. They do not prove that the FileInfoGrantCache contains a valid grant for the exact TrackId used by the observed Response at the time the Response is processed.

Other relevant summary values:

- ISSUER_VALUE_TARGET_ALLOWLISTED = NONE.
- ISSUER_VALUE_OTHER_NUMERIC = FEW.
- ISSUER_ASYNC_CREATOR_BOUND = ONE.
- ORIGINAL_CREATOR_KEY_CONFIRMED = FEW.
- EXACT_BETA_CREATOR = NONE.

There is no dedicated event proving that the exact original TCA creator key used for prefetch equals the TrackId from the observed FileInfo Response, nor that its FileInfo cache entry completed before the response arrived.

Do not infer a successful FileInfo prefetch from the shared generic counters.

## 5. Live code path to inspect — this is the current task

The relevant implementation is already present. Trace this exact path; do not invent another audio architecture.

1. Creator-side prefetch:
   - StageBAudioEvidence.java, around the fromExactTcaCreator block near lines 1698–1708.
   - It calls ownerTrackPrefetch.warm(key) using the exact original TCA creator key.
   - The BETA117 direct-call rewrite described in section 2 was a no-op.

2. Real FileInfo request-side prefetch:
   - ExitCallsiteWitness.java, around lines 4337–4349.
   - After rememberFileInfoRequestTrackId() succeeds, it calls warmFileInfoGrantFromPublisherTrackId() with the actual FileInfo API request argument.

3. Grant acquisition and asynchronous resolve:
   - NativeOwnerControlPlane.java, around lines 157–216.
   - It acquires a per-TrackId FileInfoGrantCache entry, starts the asynchronous CELIKOM resolve, validates the response/grant and audio Range, then completes the cache entry.

4. Response-time grant lookup:
   - NativeOwnerControlPlane.java, around lines 225–250.
   - It checks the exact TrackId cache entry. If no cached grant exists and the callback is not on the main thread, it waits up to three seconds for a pending request, then checks the cache again.

5. DTO rewrite:
   - ExitCallsiteWitness.java, around lines 4786–4813.
   - If grantForFileInfoResponse() returns null, the code emits OWNER_GRANT / PENDING_OR_UNAVAILABLE, starts or joins a prefetch, and returns without patching the current DTO.

6. Cache semantics:
   - FileInfoGrantCache.java, around lines 68–148.
   - The cache is keyed by exact TrackId and owner epoch; pending work is coalesced per TrackId; successful completion stores the grant and releases waiters.

## 6. Exact next action

The known failure boundary is the response-time FileInfo grant lookup. The exact reason the grant is unavailable is **not yet proven**. Plausible causes that must be separated by evidence:

- Creator-side prefetch never ran for the target creator key.
- Creator key and FileInfo request/response TrackId differ.
- Request-side prefetch started too late for the response.
- A pending request existed but exceeded the three-second wait.
- CELIKOM resolve returned not-found or an ineligible response for this exact TrackId.
- Grant parsing, signature/expiry/MP3 validation or Range validation rejected it.
- Cache completion was rejected, or the entry was invalidated by owner epoch/TTL/cleanup.
- The response callback ran on a thread where the wait is intentionally skipped.

First inspect the live implementation and existing tests. Add only the minimum privacy-safe diagnostic evidence needed to distinguish these outcomes. Suitable finite categories include:

- creator prefetch accepted/rejected and reason;
- creator key equals the actual FileInfo request key: MATCH / MISMATCH / NOT_OBSERVED;
- request-side prefetch started / coalesced / cache already valid;
- resolve approved / not found / rejected;
- grant parse and signed-grant validation result;
- Range validation result;
- cache completion accepted / rejected;
- response cache hit / pending found / wait completed / wait timed out / no pending / invalidated.

Never log raw TrackIds, signed URLs, access tokens, account data or audio payload. Compare keys in memory and emit only finite outcomes or a privacy-safe digest if strictly necessary. Do not block the main thread and do not increase the wait timeout by guesswork.

If source inspection reveals a definite defect, fix that defect and add a focused regression. If one or two targeted attempts do not establish or close the cause, compare this exact prefetch/response timing boundary with the F_ckCensor implementation described in A1-310 and A1-312, then independently reproduce only the missing behavior. Do not start a broad competitor re-audit or create another architecture.

After the grant is actually available at the response boundary, verify DTO patch counters. Only after a real DTO patch is observed should the marker-key Cipher path be evaluated. Then build a new owner APK and provide the actual download link as soon as the verified artifact exists.

## 7. Invariants

- Continue from the live branch tip; never reset to an older checkpoint or discard existing work.
- BETA117 source checkpoint is 810c6330dec465f1ba8f8dc3c05ecdfceb3ac11c. Documentation commits may sit above it.
- The owner already approved the FileInfo Response + marker-key Cipher experiment. Do not ask for the same approval again.
- Use only the one existing CELIKOM / Yandex Music installation on HONOR 50; UPDATE_EXISTING only.
- Do not uninstall, clear app data, sign out, re-authorize or install a second Yandex Music copy.
- Do not publish the Draft Release.
- Do not claim acoustic success from CI, hook registration, response observation, grant resolution, DTO patching or Cipher hook registration. Acceptance requires audible alternate audio on HONOR 50.
- Do not revive the old Child → Factory → DataSource route for this isolated experiment.
- Do not copy GPL source, binaries, obfuscated identifiers or signing material from the competitor.
- Do not change auth/error semantics, synthesize HTTP success, or mutate SQLite/cache/SQL without a separately reproduced defect and narrow regression.

## 8. Required context

- NEXT-CHAT.md — canonical current handoff.
- A1-299-COMPETITOR-LED-DEFECT-CLOSURE-PROTOCOL-20261207.md — execution contract.
- A1-310-FCKCENSOR-FILEINFO-RESPONSE-BOUNDARY-COMPATIBILITY-20261208.md — competitor behavior and boundaries.
- A1-312-FCKCENSOR-RESPONSE-LOADER-CORRELATION-HANDOFF-20261208.md — response hook/runtime history.
- A1-319-BETA116-HTTP-STATUS-FALLBACK-OWNER-TRIAL-20261209.md — prior status fallback history only.
- android/native-yandex-hooklab/device-host0-trial/README-RU.txt — this path now contains BETA119 owner instructions; do not treat it as the historical BETA117 install guide.
