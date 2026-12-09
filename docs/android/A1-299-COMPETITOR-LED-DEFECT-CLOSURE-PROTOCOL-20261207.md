# A1-299 — CELIKOM Android A1: mandatory competitor-led execution contract

Date: 2026-12-09 — current authority for BETA112  
Repository: `manufact-test/nomusic`  
Branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`

## 0. Binding owner decision

The owner approved the F_ckCensor-style FileInfo Response + marker-key Cipher experiment and private owner-only APK trial after technical gates pass. No further permission request is required.

BETA112 is the active path. Reproduce the competitor's behavior independently in CELIKOM. Do not copy GPL source, competitor binaries, obfuscated identifiers/descriptors or signing material. Later legal review of the finished product is separate and does not block this engineering experiment.

Active path:

**real FileInfo request TrackId → exact request/response correlation → CELIKOM signed MP3 grant for the same TrackId → structural FileInfo DTO URL/codec/key/bitrate rewrite → marker-key-only Cipher byte pass-through → existing Yandex player/decoder.**

The old Child → Factory → DataSource source-first route is frozen. Its publisher-semantic receipt is not a prerequisite for BETA112.

## 1. Mandatory competitor-led work cycle

For every concrete defect:

**observe exact failure → inspect the corresponding competitor mechanism → compare with live CELIKOM code → implement the smallest equivalent correction → add regression → run JVM/build/native gates → deliver owner APK when gates pass → verify audible behavior.**

Do not replace implementation with repeated status reports, broad audits, speculative architectures or diagnostic counters.

## 2. BETA112 implementation state

Implemented:
- exact FileInfo request TrackId observation;
- Retrofit Response constructor interception and request/response correlation;
- structural FileInfo DTO detection and URL/codec/marker-key/bitrate rewrite;
- exact TrackId CELIKOM signed MP3 grant;
- marker-key-scoped Cipher pass-through;
- original Yandex player/decoder and original-response fallback;
- request-scoped FileInfo grant cache with independent entries per TrackId;
- same-TrackId prefetch coalescing;
- stale completion and owner-epoch protection;
- TTL, bounded cache size, Stop/Start cleanup and waiter release;
- dedicated FileInfo executor and synchronized owner access-token refresh.

The FileInfo response path no longer uses the old global single-slot warm grant or global latest-prefetch counter.

## 3. Confirmed verification

Workflow run `48277334846`:
- JVM issuer/proxy suite — SUCCESS (6 tests, including FileInfoGrantCacheTest);
- Android module compile — SUCCESS;
- owner signer / preceding prerequisite checks — SUCCESS.

The ARM13/native job was still in progress at the last checkpoint. The export preflight and APK packaging were not run because this was a non-export validation run. No APK/acoustic success is claimed.

Current exact status and next action are maintained in:
- `docs/android/NEXT-CHAT.md`;
- `docs/android/A1-315-BETA112-FCK-FILEINFO-CIPHER-REQUEST-SCOPED-TRIAL-20261209.md`.

## 4. Remaining execution

1. Finish the current ARM13/native gate and inspect its final conclusion.
2. If PASS, run the already-authorized `[export-beta-audio]` trigger. Do not ask for approval again.
3. Confirm BETA112 export preflight, existing owner signer, private unpublished DRAFT APK, README-RU, BUILD-PROVENANCE and SHA256SUMS.
4. Deliver for UPDATE_EXISTING on HONOR 50.
5. Accept only audible alternate audio in the original Yandex player, with original fallback and correct Next/TrackId behavior.

If the phone result fails, return to the exact failed stage and inspect the corresponding competitor behavior before changing code. Do not revive the source-first publisher-receipt blocker for BETA112.

## 5. Historical source-first findings

A1-303 and the ChromaSync source-first investigations document a separate earlier architecture. Their publisher-semantic receipt findings apply only to that route and do not block the current BETA112 FileInfo/Cipher experiment. Those documents remain historical evidence, not current execution instructions.


## 6. BETA112 owner-only export result — 2026-12-09

The approved export was completed successfully in workflow run `48279908885`, source commit `4605bcf527cdbc141530ae1061151578cff25bcc`.

BETA112 preflight, JVM suite, Android module compile, existing owner signer, private XAPK/DEX checks, ARM13 boot and native 75-second gate passed. The private unpublished Draft Release was created and all four assets (APK, README-RU, BUILD-PROVENANCE, SHA256SUMS) were validated. Private build material and signing keys were cleaned from the runner.

Release: https://github.com/manufact-test/nomusic/releases/tag/untagged-392c8f5a13437febd18a

APK SHA-256: `ae310174bea4f78eb48121f68e99479236b1e647a4ce682c449111e9531f9475`.

No acoustic success is claimed. Next is owner UPDATE_EXISTING install on HONOR 50 and playback of `Как в 2010-м`. Preserve app data/account and original Yandex Music. If no replacement, obtain one private TXT diagnostic and compare the exact failing stage against F_ckCensor.
