# A1-315 — BETA112 F_ckCensor FileInfo + Cipher request-scoped owner trial

Date: 2026-12-09  
Repository: `manufact-test/nomusic`  
Branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`  
BETA112 code checkpoint: `c81ebc810928af1334602784713886b8c713edce`  
Documentation checkpoint before this update: `e343934d41b9c47abe1489d6a6ca52d981509f10`

## 1. Binding owner decision

The owner has approved the complete F_ckCensor-style FileInfo Response + marker-key Cipher behavior experiment in CELIKOM. This is the selected implementation path for BETA112. The owner has also approved building and delivering a private owner-only APK for UPDATE_EXISTING after the technical CI/build gates pass.

No further approval request is required for FileInfo Response/DTO URL and field replacement, marker-key-scoped Cipher pass-through, independent implementation of the competitor behavior, or private BETA112 APK export and HONOR 50 playback verification.

The work is to reproduce behavior independently in CELIKOM, not to copy GPL source code, competitor binaries, obfuscated identifiers/descriptors or signing material. The later legal review of the finished product is separate and does not block this technical experiment.

## 2. Selected BETA112 playback path

1. Observe the actual Yandex FileInfo API request and capture its exact numeric TrackId.
2. Resolve a CELIKOM signed MP3 grant for that exact TrackId and current owner session.
3. Correlate the real successful Retrofit FileInfo Response with the recent original request TrackId.
4. Structurally identify the FileInfo DTO, including obfuscated DTO shapes.
5. Replace the audio URL list/URL, codec, marker key and bitrate with the CELIKOM MP3 values.
6. Only the Cipher instance initialized with the CELIKOM marker key passes the corresponding MP3 bytes through unchanged. Unrelated Cipher instances retain their original behavior.
7. Continue through the existing Yandex player/decoder. No second player is introduced.

The old Child → Factory → DataSource source-first route is frozen and disabled for this isolated BETA112 experiment. Its publisher-semantic receipt requirement is not a prerequisite for testing this route.

## 3. What is already present in source

- FileInfo request-side TrackId observation and bounded request ledger.
- Retrofit Response constructor interception across the relevant classloader candidates.
- Response status/body checks and exact recent-request TrackId correlation.
- Structural FileInfo DTO detection and response patching.
- Exact TrackId signed-grant policy and MP3 URL verification.
- Marker-key Cipher init/update/doFinal hook path.
- Original Yandex playback pipeline and original-response fallback.
- JVM regression coverage for proxy shape, response constructor selection, DTO rewrite, signed grant and Cipher overload shapes.

Main files:
- `android/native-yandex-hooklab/exit-callsite-witness-module/app/src/main/java/pro/celikom/a1exitwitness/ExitCallsiteWitness.java`
- `.../NativeOwnerControlPlane.java`
- `.../NativeFileInfoReplacementPolicy.java`
- `.../CelikoFileInfoResponsePatcher.java`
- `.../CelikoCipherPassthrough.java`
- `android/native-yandex-hooklab/ci/test_a1_issuer_proxy_contract.py`

## 4. Concrete defect found before the next owner APK

The current `NativeOwnerControlPlane` FileInfo prefetch path uses a single shared `WarmGrant`, `warmingId`, `warmingLatch` and global `latestPrefetch`.

A request for TrackId B can increment the global prefetch generation while TrackId A is still pending. A's task then sees itself as superseded. The single `warmingId/latch` can also be overwritten by B. The FileInfo response for A can therefore miss its own grant even though the request was valid. Rapid Next or adjacent FileInfo requests expose this race.

This is the only concrete source blocker currently identified for the next BETA112 phone trial. It is not a reason to return to the old source-first architecture.

## 5. Required source correction

Create a dedicated per-TrackId cache for the BETA112 FileInfo response path. Keep the legacy source-first warm-grant state separate if it remains in the source tree.

Required semantics:
- independent pending entry and signed-grant entry for each exact TrackId;
- same-TrackId prefetch deduplication;
- different TrackIds never supersede one another;
- owner epoch/session and TTL bound every entry;
- exact TrackId, signed grant, expiry, MP3 MIME/range revalidated at response boundary;
- stale completion cannot remove or overwrite a newer pending request/grant for the same TrackId;
- stop/owner epoch change clears grants and releases pending waiters;
- no shared global latest-prefetch counter across different TrackIds.

Connect both the FileInfo request hook and response-miss fallback to the new per-TrackId prefetch method. The response boundary must read only the grant for its exact TrackId.

## 6. Required regressions

Extend `test_a1_issuer_proxy_contract.py` with a JVM test for:
- two different TrackIds resolving and retaining independent grants;
- duplicate prefetch for one TrackId being coalesced;
- stale completion after clear/restart not publishing or removing the new entry;
- owner epoch mismatch rejection;
- TTL expiry;
- clear releasing all pending latches.

Extend the BETA112 export preflight wiring assertion to require the per-TrackId method/cache to be connected from the FileInfo request and response paths. The export preflight must not be skipped on the owner-export run.

## 7. Confirmed CI state — run 48269109452

Run `48269109452` completed SUCCESS on source checkpoint `c81ebc810928af1334602784713886b8c713edce`.

- JVM issuer/proxy contract job: SUCCESS.
- FileInfo Response/DTO patch, signed-grant policy and Cipher pass-through regressions inside that harness: SUCCESS.
- ARM13 native clone startup / 75-second gate: SUCCESS.
- BETA112 static FileInfo/Cipher wiring preflight: SKIPPED because owner export was not requested in that run.
- Russian owner instructions and private APK draft release: SKIPPED.
- Workflow artifacts: none.

Therefore this run confirms the existing JVM contracts and ARM13 smoke gate, but it did not create an owner APK and did not prove audible replacement.

## 8. Remaining work to issue the next BETA112

1. Implement the dedicated per-TrackId FileInfo grant cache and wire it into request/response paths.
2. Add and pass the concurrency/stale-completion JVM regressions.
3. Run all relevant A1 JVM regressions and the BETA112 static wiring preflight.
4. Run the full ARM13/native and persistent owner signer/build gates with the already-authorized owner-export trigger.
5. Verify the private unpublished DRAFT contains the APK, README-RU, BUILD-PROVENANCE and SHA256SUMS, and that provenance points to the exact source commit.
6. Deliver that APK for UPDATE_EXISTING on the owner's HONOR 50.

No new Yandex account, uninstall, data wipe, logout, reauthorization, publisher app replacement or fresh install is needed.

## 9. Phone acceptance

On HONOR 50 / Android 13 with the existing Yandex account:
- install CELIKOM BETA112 over the current CELIKOM installation;
- test `Как в 2010-м`;
- verify the replacement is audible in the original Yandex player;
- verify a normal non-replacement track remains original and Next does not leave a stale replacement attached to the wrong TrackId.

If the phone result fails, inspect the first failing stage in the actual trace and compare that exact responsibility with F_ckCensor. Do not switch architectures or ask again whether the selected mechanism is allowed.

## 10. Completion boundary

The experiment is technically confirmed only when the intended alternate audio is audible in the original Yandex player on HONOR 50. After that result, the owner and developer can decide which parts to retain, refactor or replace. No premature architecture rewrite is part of this BETA112 task.
