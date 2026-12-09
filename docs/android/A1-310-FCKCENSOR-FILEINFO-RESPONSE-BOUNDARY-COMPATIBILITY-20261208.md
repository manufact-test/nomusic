# A1-310 — F_ckCensor file-info response boundary: exact #120 compatibility result

> **ARCHIVE ONLY — NOT A CURRENT BETA112 EXECUTION INSTRUCTION (2026-12-09):** The owner has already approved implementation and testing of the complete F_ckCensor-style FileInfo Response + marker-key Cipher behavior in CELIKOM. Earlier instructions in this file that prohibited FileInfo/DTO/URL replacement, Cipher pass-through, owner APK export, or required the old Child → Factory → DataSource / publisher-semantic receipt route are superseded for BETA112. Any old “stop”, “do not implement”, “no APK”, or “request another approval” instruction below describes a previous stage and is not a current blocker. This file is retained for historical evidence only. Current execution status and remaining work are defined by `docs/android/NEXT-CHAT.md`, `docs/android/A1-315-BETA112-FCK-FILEINFO-CIPHER-REQUEST-SCOPED-TRIAL-20261209.md`, and `docs/android/A1-299-COMPETITOR-LED-DEFECT-CLOSURE-PROTOCOL-20261207.md`. The agreed implementation is independent reproduction of behavior; GPL source, binaries, obfuscated identifiers and signing material are not copied.


Date: 2026-12-08  
Repository: `manufact-test/nomusic`  
Branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`  
Live branch tip before this result: `303c1f092d18005a1d6c7dfee5825c29b1a235d4`  
Latest code/test checkpoint remains: `fe16fdc4ec191901c608d241198b0fbd07556adb`

## Decision

**The previous conclusion was premature: the exact #120 response-constructor route has NOT been runtime-tested, so it must not be closed as incompatible. F_ckCensor's original module is a legacy Xposed API 82 module, while CELIKOM uses LibXposed API 102; direct drop-in compatibility is unproven and the module cannot be assumed to load unchanged. The central `retrofit2.Response` interception behavior can still be independently reimplemented with API 102 and must be tested in the existing disposable #120 clone. Do not port the competitor's Cipher pass-through, error rescue or cache/SQL mutations.**

No product code was changed, no APK was built/exported, and no owner device was touched. This is a bounded compatibility result, not an audio-success claim.

## 1. Exact competitor behavior inspected

Public source revision: `fcensor-data/F_ckCensorAndroid@9125d098abd2a050e64e85f972a600ff22499184`. The relevant module Java blobs match the source revision recorded inside the owner-supplied F_ckCensor module APK (`f1883e17...`):

- `Hook.java`: `a82aebbd9dad74224f5dd3c60ae17da88b742b9d`
- `FileInfoPatcher.java`: `6f700883d444f01b88899f8243fff8d144e31aa6`
- `ErrorRescue.java`: `b585bbd4d700e9392f62f5ba43421c5589fd157c`
- `CacheCleaner.java`: `f8aea7d9d3d462b0464c7651ff9412f94d3639ab`
- `CacheInsertFix.java`: `42b5693bedae99671bf81268cf364c7a3661e6e5`

The audio path is:

1. Hook the three-argument `retrofit2.Response` constructor.
2. Read its raw OkHttp response representation; continue only when its URL contains `file-info`.
3. Extract decimal `trackId` from the request URL query.
4. Look up `trackId → replacement URL`.
5. Mutate the already-parsed response body before the Retrofit caller receives it. The patcher finds a DTO structurally (HTTP URL list + codec string), then rewrites URL(s), codec, key and bitrate. It does not depend on Yandex's obfuscated DTO class name.
6. A separate Cipher hook recognizes the special 32-character marker key and passes the replacement MP3 bytes through unchanged.

This is after the Retrofit converter has produced the body object, but before the Yandex API caller receives the completed `Response`. It is not a Child/Factory/DataSource replacement.

## 2. What the signed Yandex #120 API actually supplies

The pinned publisher-signed 2025 host is `ru.yandex.music`, version code `24025542`, with the exact `2025.10.4 #120.1gpr` / `#120.1rur` version identities already recorded in the signed-source gate.

The existing signed-DEX work establishes:

- `FileInfoApi` has a Retrofit `trackId` request parameter plus codec/transport/quality and request/network metadata parameters.
- `DownloadInfoApi` also has a `trackId` parameter, with direct/preview/format options.
- The file-info response is `GetFileInfoDto` containing `downloadInfo: FileInfoDto`.
- `FileInfoDto` contains the audio URL/URL list, key, codec, quality, transport, bitrate and gain.
- `DownloadInfoDto` is a separate shape with link, codec, container, bitrate and gain.

The FileInfo/DownloadInfo API evidence does **not** provide the complete CELIKOM publisher receipt: no proven semantic AlbumId, editionId or original duration tied to the same current Track/Album/Source/generation.

## 3. Exact comparison with live CELIKOM

### NativeHookEntry / LibXposed

- LibXposed API 102 supports constructor hooks; the existing `NativeHookEntry` already hooks exact host constructors through `hook(constructor)`. The hook primitive itself is not the blocker. The exact #120 `retrofit2.Response` constructor has not yet been resolved and exercised by a live #120 hook.
- The live `HookSpec` is pinned to Yandex `2026.10.3 #170gpr`, version code `24026531`; it does not admit #120.
- Current `NativeHookEntry` hooks the #170 `sw7.y0(FileInfoDto, boolean)` / `sw7.z0(OldGetFileInfoDto, boolean)` conversion methods after the original call and records counts only.
- The separate #120 `ExitCallsiteWitness` already has an API-102 request-side witness: it hooks `Proxy.newProxyInstance` and the exact publisher Retrofit `InvocationHandler.invoke` for `FileInfoApi` / `DownloadInfoApi`, observing the annotated `trackId` argument without changing it.
- The #120 response-constructor boundary is still absent. This is the next experiment: independently hook the exact `retrofit2.Response(okhttp3.Response, Object, okhttp3.ResponseBody)` constructor in the disposable #120 clone, record only file-info response/body categories, and compare the response URL's Track ID with the existing request-side witness. No product mutation until this identity and local-DataSource join is proven.
- Debug and release both retain `ALLOW_SOURCE_MUTATION=false`.

Therefore the Response boundary remains an OPEN experiment, not a closed NO-GO. A read-only runtime witness is the first gate; after it passes, test whether the same response can be safely connected to the existing signed local DataSource path without Cipher bypass and with the full selected Track/Album/MediaItem/Period/SLOT_B/Generation checks.

### TrackId → selected Track / generation

F_ckCensor takes the Track ID from the request URL and performs a list lookup. Its inspected audio path does not join that ID to the exact selected Track object, Album, edition, Period/SLOT_B, current source or setter generation. It can therefore act on any matching file-info request, including a request that is not the currently audible item.

The signed #120 provenance work already established that the API annotates `trackId`, but the bounded caller/field analysis did not prove the same formal original Track field path (`same_formal_track_id_field_path_count=0`). A1-303 also records that there is no production caller supplying the full original publisher receipt. Do not repeat the closed DEX/MediaPlayer audits or promote the request parameter into same-source proof.

CELIKOM's existing #120 `Selected` contract intentionally requires all of the following together: exact Track, Album, edition object, queue item, Period, Child, Factory, generation, TrackId, AlbumId and editionId. A single TrackId parsed from an HTTP URL cannot construct or satisfy that contract.

### Local audio / Cipher boundary

F_ckCensor rewrites the response key to its marker and relies on its Cipher `init/update/doFinal` pass-through so a plaintext MP3 can traverse Yandex's normal network/decrypt pipeline.

CELIKOM's approved asset is a sealed local MP3. Reproducing this response-rewrite route for that plaintext asset would require the prohibited Cipher pass-through (or a separately proven, correctly encrypted source contract that does not exist here). Do not implement the marker key or any decrypt bypass.

The existing CELIKOM route is different: original Child → class-backed Factory → class-backed local `fB0` DataSource, with first-open selection, exact current identity, signed-file admission and ORIGINAL fallback. It does not need to mutate the Retrofit file-info response to read the local file. Its remaining blocker is still the missing full publisher receipt, not the lack of a Retrofit hook.

## 4. Errors and cache

- **ErrorRescue:** F_ckCensor intercepts an OkHttp error response for a mapped `file-info` request, changes its status to HTTP 200, and uses a ThreadLocal handoff so Gson receives a synthetic file-info JSON body. This can turn a publisher `no-rights`/error response into a successful-looking file-info result. It conflicts with CELIKOM's authorization boundary and ORIGINAL-on-error rule. Do not port it.
- **CacheCleaner:** it deletes stale `tracks_cache` and matching `tracks_cache_mirror` entries for mapped IDs so Yandex makes a new request and the Retrofit response hook gets a chance to run. This is a dependency of the competitor's network-response rewrite strategy, not proof that CELIKOM's class-backed local DataSource path needs database mutation.
- **CacheInsertFix:** it rewrites a matching `INSERT OR ABORT INTO tracks_cache` statement to `INSERT OR REPLACE`. This changes insertion semantics for the table, not just one replacement row. No corresponding #120 CELIKOM cache defect has been demonstrated.

Do not change Yandex SQLite rows or SQL behavior without a reproduced #120 defect and a narrowly scoped regression.

## 5. Verification and final state

The prior #120 source-first finite-first-open/local-seek code remains unchanged. Its focused JVM/module compile checks passed. The two ARM13 runs that were pending in A1-309 have now completed:

- `48131574511` — SUCCESS
- `48132026693` — SUCCESS

Both remain explicitly `METRICA_READONLY_NATIVE_MAIN_75S_PASS_NOT_AUDIO`; the logs state `stage_b_current_player_album_edition_attested=false`, `acoustic_product_proven=false`, `owner_phone_touched=false`, and `own_lab_apk_published=false`. They do not prove an audio replacement.

Final bounded verdict:

- `LIBXPOSED_API102_CONSTRUCTOR_HOOK_AVAILABLE=true`
- `EXACT_2025_#120_RETROFIT_RESPONSE_CONSTRUCTOR_RUNTIME_VERIFIED=false`
- `FCK_ORIGINAL_MODULE_DIRECTLY_COMPATIBLE_WITH_LIBXPOSED_API102=false` (legacy API 82; direct loading not proven)
- `FCK_RESPONSE_CONSTRUCTOR_RUNTIME_TESTED_ON_2025_#120=false` (OPEN, next experiment)
- `FCK_FULL_PLAINTEXT_MP3_CIPHER_PASSTHROUGH_ALLOWED=false`
- `REQUEST_TRACKID_BOUND_TO_CURRENT_SELECTED_TRACK_AND_GENERATION=false`
- `PLAINTEXT_MP3_RESPONSE_PATH_WITHOUT_CIPHER_BYPASS_PROVEN=false`
- `ERROR_RESCUE_AND_SQL_CACHE_PATCH_ADOPTED=false`
- `SOURCE_FIRST_BATCH_READ_ONLY=true`
- `ORIGINAL_FALLBACK_REQUIRED=true`
- `PRODUCT_NO_GO`

## 6. Next action

Next action: implement the exact #120 Retrofit `Response` constructor witness in the existing API-102 `ExitCallsiteWitness` lab module and run it only in the disposable #120 clone. It must observe actual `file-info` responses and the body DTO shape, then compare the response Track ID with the existing annotated request-side Track ID witness. Do not stop at compile-only registration or a counter that never fires. After runtime evidence, test a separately authored bridge to the existing signed local DataSource while preserving all current identity/generation/grant/SEALED/ORIGINAL gates. No Cipher passthrough, error rescue, cache/SQL mutation, BETA109 or owner APK. If the bridge cannot be proven, document the exact missing link.
