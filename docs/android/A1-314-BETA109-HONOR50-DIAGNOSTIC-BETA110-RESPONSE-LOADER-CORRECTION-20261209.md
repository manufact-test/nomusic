# A1-314 — BETA109 HONOR 50 diagnostic and BETA110 Response loader correction

Date: 2026-12-09  
Repository: `manufact-test/nomusic`  
Branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`  
Latest code checkpoint: `0a1dfc18f8417d81bc4a38009897a8842a7ef5cb`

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
Current branch HEAD: `562120cc496e6b10d2c9afe1a4b850a301e58e70`.

## 4. Remaining publisher-semantic blocker

`NativeEarlySourceLifecycleBridge.onCertifiedOriginalSourceWithDuration` is the only method that can create `certifiedPublisherSource`. There is no production caller in the current live path that supplies the complete original publisher evidence tuple:

- publisher TrackId;
- semantic AlbumId;
- editionId;
- original duration;
- all bound to the same original Track/Album/Source/setter generation.

The FileInfo response boundary provides TrackId/file-info correlation, but it does not supply the missing semantic AlbumId, editionId or original duration. The BETA110 Response observer therefore cannot mint the missing publisher receipt.

F_ckCensor's working path mutates the FileInfo DTO/URL and uses Cipher pass-through. That is outside the approved CELIKOM design and must not be copied. Do not fabricate a publisher receipt from the CELIKOM grant, weaken identity gates, or create a diagnostic-only owner APK.

## 5. CI state

On current HEAD `562120cc496e6b10d2c9afe1a4b850a301e58e70`:

- JVM issuer-proxy/Response-loader contract: SUCCESS on `0a1dfc18f8417d81bc4a38009897a8842a7ef5cb`.
- Native renderer observer JVM regressions: SUCCESS on the same code checkpoint.
- #170 read-only module compile: SUCCESS; owner-update skipped.
- ARM13 HOST0 native run: IN PROGRESS at handoff.
- Clone-alone differential ARM13 and x64 full private module compile: IN PROGRESS at handoff.
- The previous checkpoint `562120...` exposed a compile error because the export method was static while reading instance state; fixed in `0a1dfc...`.
- No BETA110 owner APK was exported.

CI success is not acoustic proof.

## 6. Next step

Wait for the current CI jobs, then continue only with a concrete producer for the original Yandex publisher-semantic tuple. If no such producer exists in the current playback/API flow, preserve the fail-closed gates and request an explicit owner decision before changing the identity contract. Do not request a new Yandex account, clear data, reinstall, log out or reauthorize.

The only acceptance criterion remains an audible replacement in the original Yandex Music player on the owner's HONOR 50.
