# A1-315 — BETA112 F_ckCensor FileInfo + Cipher request-scoped owner trial

Date: 2026-12-09  
Repository: `manufact-test/nomusic`  
Branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`  
Current code/test checkpoint: `3bcc7415d320727f15cc588cf06c78c6109b5ed3`

## 1. Binding owner decision

The owner has approved the complete F_ckCensor-style FileInfo Response + marker-key Cipher behavior experiment in CELIKOM and the private owner-only APK trial after technical gates pass. No further permission request is required.

The selected behavior is independently reproduced in CELIKOM; GPL source, competitor binaries, obfuscated identifiers/descriptors and signing material are not copied. The later legal review of the finished product is separate and does not block this technical experiment.

## 2. Active BETA112 route

1. Observe the actual Yandex FileInfo API request and exact numeric TrackId.
2. Resolve a CELIKOM signed MP3 grant for that exact TrackId/current owner session.
3. Correlate the real successful Retrofit FileInfo Response with its original request TrackId.
4. Structurally identify the FileInfo DTO, including obfuscated DTO shapes.
5. Replace the audio URL, codec, marker key and bitrate.
6. Pass MP3 bytes through only for the Cipher instance initialized with the CELIKOM marker key.
7. Continue through the existing Yandex player/decoder. No second player.

The old Child → Factory → DataSource source-first route is frozen and disabled for this experiment. Its publisher-semantic receipt is not a prerequisite for BETA112.

## 3. Implemented FileInfo request-scoped cache correction

The previous BETA112 prefetch used one shared `warmGrant`, `warmingId`, `warmingLatch` and global `latestPrefetch`. A request for TrackId B could supersede a pending request for TrackId A. The response boundary could then miss A's valid grant.

This defect is now corrected in `FileInfoGrantCache.java` and wired into `NativeOwnerControlPlane.java` / `ExitCallsiteWitness.java`.

Implemented semantics:
- independent cached grant and pending request per exact TrackId;
- duplicate requests for the same TrackId join the existing pending request;
- different TrackIds never supersede each other;
- completion is accepted only for the exact pending token currently registered for that TrackId;
- a stale completion cannot remove or overwrite a newer request;
- owner epoch is bound to each pending/grant entry;
- stale older-epoch reads/acquires cannot evict newer-epoch state;
- Stop/Start clears all grants and releases waiters;
- grant TTL is 30 seconds; cache is bounded to 64 grants and 32 pending requests;
- dedicated three-thread FileInfo executor is separate from the legacy single-thread worker;
- owner access-token refresh is synchronized across resolve workers;
- response boundary waits up to 3 seconds for the exact TrackId pending grant, then revalidates the signed grant and MP3 type.

The legacy source-first warm-grant state remains separate. BETA112 response lookup no longer reads its single shared warm grant or global prefetch generation.

## 4. JVM regression coverage

New test:
`android/native-yandex-hooklab/tests/src/pro/celikom/a1exitwitness/FileInfoGrantCacheTest.java`

Included in:
`android/native-yandex-hooklab/ci/test_a1_issuer_proxy_contract.py`

Covered:
- independent simultaneous TrackIds;
- same-TrackId request coalescing;
- stale completion after clear/restart;
- owner-epoch mismatch and protection of the new epoch's grant;
- TTL expiry;
- clear releasing all pending waiters.

Workflow run `48277334846`, source/test checkpoint `3bcc7415d320727f15cc588cf06c78c6109b5ed3`:
- JVM issuer/proxy contract — SUCCESS (6 tests, including the new cache contract);
- Android module private compile — SUCCESS;
- owner signer and prior prerequisite tests — SUCCESS.

## 5. Remaining technical gate and APK state

The same run's ARM13/native job `148210700640` was still in progress at the last checkpoint, on step 17/27 (exact Push target generation and read-only observer rebuild). Remaining work includes the signer/DEX checks, Android 13 ARM64+ARMv7 guest boot and native 75-second gate.

The BETA112 export preflight and owner APK packaging were not run in this non-export workflow. No new BETA112 APK has been produced by run `48277334846`; no phone acoustic result exists yet.

## 6. Required next actions

1. Finish run `48277334846` ARM13/native job and inspect its exact conclusion.
2. On full PASS, run the already-authorized `[export-beta-audio]` trigger. Do not ask the owner again.
3. Confirm BETA112 static preflight executes and passes.
4. Confirm private unpublished DRAFT contains APK, README-RU, BUILD-PROVENANCE and SHA256SUMS, with provenance for the exact source commit.
5. Deliver APK for UPDATE_EXISTING on HONOR 50.

## 7. HONOR 50 acceptance

Use the existing HONOR 50 / Android 13 and existing Yandex account. Update CELIKOM in place. Do not uninstall, wipe app data, logout, reauthorize or replace the original Yandex app.

Test `Как в 2010-м`, an ordinary original track and Next. Acceptance requires audible replacement in the original Yandex player with no stale grant crossing to another TrackId.

If it fails, inspect the first actual failing stage and compare that exact responsibility with F_ckCensor. Do not switch architectures or ask again whether the selected mechanism is allowed.

## 8. Completion boundary

The experiment is technically confirmed only when the intended alternate audio is audible in the original Yandex player on HONOR 50. Only after that should the owner decide what to retain, refactor or replace.


## 9. Owner APK export completed — 2026-12-09

Workflow run `48279908885` completed SUCCESS on source commit `4605bcf527cdbc141530ae1061151578cff25bcc`.

BETA112 FileInfo/Cipher preflight, JVM contract, module compile, owner signer and private XAPK/DEX prerequisites, ARM13 boot, no-suppression native 75s gate, private release creation and cleanup all passed.

Private unpublished Draft Release: https://github.com/manufact-test/nomusic/releases/tag/untagged-392c8f5a13437febd18a

APK: `CELIKOM-A1-BETA112-FCK-FILEINFO-CIPHER-HONOR50-20261209.apk`, 71,839,724 bytes. GitHub asset SHA-256: `ae310174bea4f78eb48121f68e99479236b1e647a4ce682c449111e9531f9475`.

The release includes APK, `README-RU.txt`, `BUILD-PROVENANCE.json`, and `SHA256SUMS.txt`. Workflow verified the draft flag, target `main`, exact asset set, sizes, digests and provenance source commit. The APK uses the existing owner signature.

**Acoustic replacement remains UNPROVEN.** CI did not touch the owner handset. Next: install by UPDATE_EXISTING on HONOR 50, preserve app data/account and original Yandex Music, play `Как в 2010-м` from the beginning for 20–30 seconds, then report original vs alternate sound. If no replacement, send one private TXT diagnostic; do not upload it to GitHub.
