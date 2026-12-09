# A1-299 — CELIKOM Android A1: mandatory competitor-led execution contract

Date: 2026-12-09 — current authority for BETA112  
Repository: `manufact-test/nomusic`  
Branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`

## 0. Binding owner decision

The owner has approved the F_ckCensor-style FileInfo Response + marker-key Cipher behavior experiment in CELIKOM and approved a private owner-only APK for UPDATE_EXISTING after the technical gates pass. **No further permission request is required.**

BETA112 is the active path. Reproduce the competitor's behavior independently in CELIKOM; do not copy GPL source, competitor binaries, obfuscated identifiers/descriptors or signing material. The later legal review of the finished product is separate from this engineering experiment and is not a reason to stop the implementation.

The active path is:

**real FileInfo request TrackId → exact request/response correlation → CELIKOM signed MP3 grant for the same TrackId → structural FileInfo DTO URL/codec/key/bitrate rewrite → marker-key-only Cipher byte pass-through → existing Yandex player/decoder.**

The old Child → Factory → DataSource source-first route is frozen for this isolated BETA112 experiment. Its publisher-semantic receipt is not a prerequisite for testing this route.

## 1. Competitor-led execution rule

F_ckCensor is the primary behavioral reference for the current BETA112 FileInfo/Cipher path. The competitor is a standing technical reference, not a last resort.

For each concrete defect:

**observe the exact failure → inspect the corresponding competitor mechanism → compare it with live CELIKOM code → implement the smallest equivalent correction → add a regression → run CI/build → deliver the owner APK when gates pass → verify audible behavior.**

Do not replace implementation with repeated status reports, broad audits, speculative architectures or diagnostic counters.

## 2. Current implementation boundary

BETA112 independently implements:
- the actual FileInfo API request TrackId observation;
- Retrofit Response constructor interception and request/response correlation;
- successful response/body checks;
- structural recognition of FileInfo DTOs;
- exact TrackId signed CELIKOM MP3 grant;
- URL/codec/marker-key/bitrate replacement;
- marker-key-scoped Cipher pass-through;
- original Yandex playback pipeline and original-response fallback.

Do not force this response path through the old Child/Factory/DataSource architecture. Do not revive the old publisher-semantic receipt blocker for this BETA112 trial.

## 3. Current source defect and required correction

The current `NativeOwnerControlPlane` prefetch implementation has one shared `warmGrant`, `warmingId`, `warmingLatch` and global `latestPrefetch`. A request for another TrackId can supersede an in-flight prefetch, while the shared ID/latch can be overwritten.

Before the next owner APK:
- add a dedicated per-TrackId grant cache and pending latch/token for BETA112;
- deduplicate repeated prefetches for the same TrackId;
- allow different TrackIds to complete independently;
- bind every grant to owner epoch/session, exact TrackId and TTL;
- prevent stale completion from replacing/removing a newer request;
- clear grants and release waiters on stop/owner-epoch change;
- preserve signed-grant, expiry, MP3 MIME/range validation and original fallback.

Keep this BETA112 cache separate from the historical source-first warm-grant state if that code remains.

## 4. Verification and APK delivery

Required regressions:
- independent simultaneous/rapid TrackIds;
- same-TrackId deduplication;
- stale completion after restart;
- owner epoch mismatch;
- TTL expiry;
- clear releases waiters;
- existing Retrofit Response, DTO patch, signed-grant and Cipher tests.

Then run the full relevant JVM suite, the BETA112 static wiring preflight, ARM13/native gate, existing owner signer and APK packaging gate. The owner-export trigger is already authorized; do not ask for it again.

A private owner APK is ready only when the workflow creates the unpublished DRAFT with APK, README-RU, BUILD-PROVENANCE and SHA256SUMS. A successful CI run without those assets is not APK delivery.

The last run `48269109452` passed the JVM issuer/proxy contracts and ARM13 75-second gate, but the BETA112 export preflight and APK/release steps were skipped. It produced no workflow artifacts and no owner APK.

## 5. Owner-device acceptance

Use the existing HONOR 50 / Android 13 and existing Yandex account. Install CELIKOM through UPDATE_EXISTING with the existing signer. No uninstall, data wipe, logout, reauthorization or publisher-app replacement.

Acceptance is audible alternate audio in the original Yandex player, with normal tracks remaining original and Next not carrying a stale grant to another TrackId. CI and hook registration are not acoustic proof.

## 6. Historical source-first findings

A1-303 and the ChromaSync source-first investigations document a separate earlier architecture. Their publisher-semantic receipt findings apply to that source-first route only; they do not block the current BETA112 FileInfo/Cipher experiment. Those documents remain useful as historical evidence, not current execution instructions.

## 7. Current handoff authority

For the current status, exact code checkpoint, remaining work and next action, use:
- `docs/android/NEXT-CHAT.md`;
- `docs/android/A1-315-BETA112-FCK-FILEINFO-CIPHER-REQUEST-SCOPED-TRIAL-20261209.md`.

Older A1-310–A1-314, A1-303 and prior source-first handoffs are archived evidence. They cannot override the owner's current BETA112 decision.
