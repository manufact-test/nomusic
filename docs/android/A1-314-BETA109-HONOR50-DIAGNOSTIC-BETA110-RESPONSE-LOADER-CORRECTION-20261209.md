# A1-314 — BETA109 HONOR 50 diagnostic and BETA110 Response loader correction

> **ARCHIVE ONLY — NOT A CURRENT BETA112 EXECUTION INSTRUCTION (2026-12-09):** The owner has already approved implementation and testing of the complete F_ckCensor-style FileInfo Response + marker-key Cipher behavior in CELIKOM. Earlier instructions in this file that prohibited FileInfo/DTO/URL replacement, Cipher pass-through, owner APK export, or required the old Child → Factory → DataSource / publisher-semantic receipt route are superseded for BETA112. Any old “stop”, “do not implement”, “no APK”, or “request another approval” instruction below describes a previous stage and is not a current blocker. This file is retained for historical evidence only. Current execution status and remaining work are defined by `docs/android/NEXT-CHAT.md`, `docs/android/A1-315-BETA112-FCK-FILEINFO-CIPHER-REQUEST-SCOPED-TRIAL-20261209.md`, and `docs/android/A1-299-COMPETITOR-LED-DEFECT-CLOSURE-PROTOCOL-20261207.md`. The agreed implementation is independent reproduction of behavior; GPL source, binaries, obfuscated identifiers and signing material are not copied.


Date: 2026-12-09  
Repository: `manufact-test/nomusic`  
Branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`  
Source recovery commit: `19b2089c6204bee0ecfb118195f157a044772455`  
Latest code checkpoint: `0a1dfc18f8417d81bc4a38009897a8842a7ef5cb` (code tree restored exactly; later branch commits are documentation/recovery only)

## 1. Owner phone trial result

BETA109 was tested on HONOR 50 / Android 13 with the existing Yandex account. The owner reported no audible replacement. The diagnostic TXT was analyzed in-session and is intentionally not committed to the repository.

Confirmed runtime facts:

- CELIKOM owner resolve was approved and the signed MPEG asset was ready.
- `GRANT_ADMITTED=NONE`, `DATASOURCE_ARMED=NONE`, and alternate output writes were absent.
- The original first-open returned normally: `ORIGINAL_OPEN_RETURNED`.
- Three FileInfo API request observations were recorded, but no `AUDIO_FCK_RESPONSE` or response-join events appeared in the retained TXT.
- `AUDIO_TRACKID_BETA`: `ISSUER_VALUE_TARGET_ALLOWLISTED=NONE`, `ISSUER_ASYNC_CREATOR_BOUND=NONE`, `EXACT_BETA_CREATOR=NONE`. The observed request IDs did not establish a join to the selected target source.
- `A1_SOURCE_BATCH` showed the same selection identity across S01–S08, but `SOURCE_FIRST=NOT_CONNECTED`.
- First-open admission failed at `MODE0_FIRST_OPEN_SELECTED_CHILD_LATE_DATASOURCE_EXACT_FACTORY_NO_ISSUER_EDITION`.
- Publisher period gate: `MODE0_FACTORY_PLAYER_CURRENT_UID_DIFFERENT`.
- UID relation: `UID_FACTORY_ABSENT_PLAYER_PRESENT_INTS_SAME_SAME_CHILD_REF`.

This is an admission/identity failure before the local DataSource is armed, not a local MP3 download or decoder failure.

The TXT begins with `LOG_TRIMMED KEEP_LAST_32KB`. Startup hook-registration events may have been trimmed, so the absence of response events proves no response was observed in the retained log, but does not by itself prove the constructor hook was never registered.

## 2. F_ckCensor comparison and concrete CELIKOM defect

F_ckCensor hooks the Retrofit Response boundary from the application loader and its response path is independent of the exact request proxy handler loader.

BETA109's CELIKOM Response witness had a global early exit: after the first successful `retrofit2.Response` registration, it stopped trying the other candidate loaders. If a split/child loader resolved a different Response class from the one used to construct the actual network response, the hook could be registered but never observe the real response.

## 3. BETA110 source correction

The source now:

- tries the app loader, FileInfoApi loader, Retrofit Call return loader, concrete handler loader, method return loader and requested proxy loader;
- does not stop after the first successful loader registration;
- deduplicates by actual `Class<?>` identity, so parent-delegated duplicate candidates are not hooked twice;
- marks the host-pin and registration state volatile for cross-callback visibility;
- writes a stable Response-hook registration status and response-observation category during explicit diagnostic export, so circular-log rotation cannot erase the current status.

The Response hook remains strictly read-only. It does not modify Response/DTO/body/URL/codec/key/status/cache/SQL/Cipher and does not create or authorize a grant.

Core implementation commit: `b28c1ab3e27256594ca611dcb270f9ecf02e59dd`.  
Source recovery baseline: commit `19b2089c6204bee0ecfb118195f157a044772455`; the source tree is restored to code checkpoint `0a1dfc18f8417d81bc4a38009897a8842a7ef5cb`.

## 4. Remaining publisher-semantic blocker

`NativeEarlySourceLifecycleBridge.onCertifiedOriginalSourceWithDuration` is the only method that can create `certifiedPublisherSource`. There is no production caller in the current live path that supplies the complete original publisher evidence tuple:

- publisher TrackId;
- semantic AlbumId;
- editionId;
- original duration;
- all bound to the same original Track/Album/Source/setter generation.

The FileInfo response boundary provides TrackId/file-info correlation, but it does not supply the missing semantic AlbumId, editionId or original duration. The BETA110 Response observer therefore cannot mint the missing publisher receipt.

F_ckCensor's working path mutates the FileInfo DTO/URL and uses Cipher pass-through. That is outside the approved CELIKOM design and must not be copied. Do not fabricate a publisher receipt from the CELIKOM grant, weaken identity gates, or create a diagnostic-only owner APK.

**Recovery note:** interim commits `8c2c1fa`–`a4c1a8b` attempted a source-pinned TrackId + CELIKOM owner-grant admission path. That still did not provide the original Yandex semantic AlbumId, editionId and original duration; it changed the accepted publisher-receipt contract. Those source changes were reverted in `19b2089c6204bee0ecfb118195f157a044772455`. The code tree is restored to `0a1dfc`; do not revive the interim path.

## 5. CI state

On source recovery baseline `19b2089c6204bee0ecfb118195f157a044772455` (code checkpoint `0a1dfc18f8417d81bc4a38009897a8842a7ef5cb`):

- BETA110 Response-loader/JVM issuer-proxy contract: SUCCESS (run `48260021836`, job `148151248172`).
- Native renderer observer JVM regressions: SUCCESS (run `48260021795`).
- Source-first Proxy original-fallback JVM: SUCCESS (run `48260021862`).
- Exact native identity models: SUCCESS (run `48260021826`).
- Signed-shape #120 source JVM: SUCCESS (run `48260021789`).
- #170 read-only module compile: SUCCESS (run `48260021758`).
- Exact Yandex #120 source-first ABI JVM: SUCCESS (run `48260021958`).
- ARM13 HOST0 / clone-alone differential: IN PROGRESS (runs `48260021836` and `48260021848`).
- x64 full private module compile: IN PROGRESS (run `48260021856`).
- Separate Media3 decoded-PCM lab: IN PROGRESS (run `48260021898`); not product acceptance.
- No BETA110 owner APK was exported.

The previous `562120...` compile issue (static export reading instance state) was corrected in the `0a1dfc...` code checkpoint.

CI success is not acoustic proof.

## 6. Next step

Wait for the current CI jobs, then continue only with a concrete producer for the original Yandex publisher-semantic tuple. If no such producer exists in the current playback/API flow, preserve the fail-closed gates and request an explicit owner decision before changing the identity contract. Do not request a new Yandex account, clear data, reinstall, log out or reauthorize.

The only acceptance criterion remains an audible replacement in the original Yandex Music player on the owner's HONOR 50.
