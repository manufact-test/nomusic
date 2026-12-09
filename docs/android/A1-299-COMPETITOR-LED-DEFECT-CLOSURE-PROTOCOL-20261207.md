> **CURRENT EXECUTION UPDATE (2026-12-09 — BETA119):** BETA119 has been built and delivered for the single existing HONOR 50 installation. The new BETA119 owner diagnostic is pending. The next chat must read [A1-322](A1-322-BETA119-HONOR50-OWNER-TRIAL-NEXT-DIAGNOSTIC-20261209.md) and [NEXT-CHAT.md](NEXT-CHAT.md), then wait for the BETA119 TXT. Do not change code or build another APK before that diagnostic arrives. The BETA117 diagnostic and its response-time grant-cache miss remain historical evidence in [A1-320](A1-320-BETA117-HONOR50-DIAGNOSTIC-FILEINFO-GRANT-CACHE-20261209.md). BETA119 replays recent exact TCA creator keys after owner activation and adds privacy-safe FileInfo grant-path outcome markers; this does not prove a grant hit, DTO patch, Cipher marker-key path or audible replacement. Full BETA119 artifact/build details are in A1-322.

# A1-299 — CELIKOM Android A1: mandatory competitor-led execution contract

Date: 2026-12-09 — current execution handoff BETA119; BETA117 details below are historical  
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

## 2. BETA117 historical result and failure boundary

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

At the BETA117 checkpoint, the known failure boundary was the FileInfoGrantCache lookup at response time. The exact reason the grant was absent was not proven; BETA119 is the targeted follow-up now awaiting owner diagnostics. Shared PREFETCH/resolve/grant counters cannot be attributed specifically to the FileInfo cache. See A1-320 for the event-by-event evidence and source locations.

## 3. Mandatory execution protocol

1. Start from the live branch tip. Read the actual HEAD and inspect the diff; never reset the branch to an older source checkpoint or discard changes.
2. Read the latest owner diagnostic before changing code. Do not ask for a diagnostic that has already been supplied and analyzed.
3. Name the first proven failing boundary from the evidence. Separate confirmed facts from hypotheses.
4. If a concrete defect is visible in the live CELIKOM code, make the smallest correction and add a focused regression. Do not broaden the change.
5. If the cause is not established after one or two targeted attempts, stop speculative implementation and compare that exact boundary with the working competitor behavior documented in A1-310/A1-312. Reproduce only the missing mechanism independently.
6. Do not use a green CI run, hook registration, response observation, grant resolution, DTO patch, APK delivery or Cipher hook registration as acoustic proof.
7. After a focused fix and regression pass, build the next owner APK. Verify the exact artifact, signer, checksum and unpublished Draft Release before sending its link.
8. Only the audible alternate audio on HONOR 50 in the one existing installation is acceptance.

## 4. Current next action — wait for BETA119 owner diagnostic

**BETA119 has been delivered. The owner diagnostic is pending. Do not change code, start another speculative attempt or build another APK before receiving the new BETA119 TXT.**

BETA119 targets a timing gap in which the exact original TCA creator can be observed before the authenticated owner-prefetch callback is bound or before CELIKOM owner activation completes. Exact, non-conflicted creator keys are retained in the bounded weak wrapper-birth ledger. When owner activation reports `enabled`, the existing Stage B component replays at most eight recent eligible keys (exact TCA creator-owner scope, live wrapper reference, not conflicted, no older than 120 seconds) through the existing authenticated FileInfo grant prefetch callback.

The BETA119 change also adds privacy-safe finite markers for:
- direct creator prefetch and missing callback;
- creator-key replayed / replay empty after owner activation;
- request-side prefetch call, owner missing, started, joined, cache hit or rejected;
- CELIKOM resolve approved / not found / rejected / error;
- grant parse, signed-grant and Range validation;
- FileInfoGrantCache completion accepted / rejected;
- Response cache hit, pending found, wait completed / timeout / interrupted, no pending, main-thread no-wait, owner changed, grant rejected and final cache miss.

After the owner sends the new BETA119 TXT:
1. Read the diagnostic fully. Do not ask for the already analyzed BETA117 file again.
2. Identify the first proven failing boundary from the markers above. Distinguish missing callback/replay from request-key mismatch, resolve rejection, validation failure, cache completion failure, response timing and main-thread no-wait.
3. Keep facts separate from hypotheses. Choose only a narrow action justified by the first proven failure.
4. If a concrete defect is visible in live CELIKOM code, make the smallest fix and add a focused regression. If one or two targeted attempts do not establish the cause, compare that exact mechanism with F_ckCensor using A1-310/A1-312 and independently implement only the missing behavior.
5. Do not investigate Cipher as the current blocker until the diagnostic proves a real DTO patch and marker-key initialization. Acceptance remains audible alternate audio on HONOR 50.

See [A1-322](A1-322-BETA119-HONOR50-OWNER-TRIAL-NEXT-DIAGNOSTIC-20261209.md) for the exact BETA119 source commits, APK, checksum, CI results and diagnostic interpretation checklist. The BETA119 README is `android/native-yandex-hooklab/device-host0-trial/README-RU.txt`.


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
- A1-320 — historical BETA117 owner diagnostic and FileInfo grant-cache miss; current BETA119 trial is in A1-322.
- A1-310 — F_ckCensor FileInfo response-boundary behavior.
- A1-312 — response loader and runtime history.
- A1-315 through A1-319 — historical BETA112–BETA116 implementation and diagnostic records.
