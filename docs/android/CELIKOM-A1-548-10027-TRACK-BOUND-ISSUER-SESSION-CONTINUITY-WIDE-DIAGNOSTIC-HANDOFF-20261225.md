# CELIKOM A1-548 — strict Track-bound issuer + wide ID-B / MediaSession continuity diagnostic

**Дата:** 25 декабря 2026 года.  
**Статус:** A1-548 diagnostic source is in main. The owner authorized the normal A1-497 Stable release chain up to protected GitHub approval. The next candidate is **100.28 / 24025656**; source/JVM and protected prebuild checks passed. No public release has occurred.

## 1. Public baseline and exact source state

- **PUBLIC STABLE remains CELIKOM 100.27 / versionCode 24025655**, package pro.celikom.yandex.nativeclonelab, install mode UPDATE_EXISTING.
- Public APK SHA-256: 09ff4eca3389496d4e90e3102fa5e0e5cf14210ddecadfe5b933c00b01c88620.
- A1-548 source/gate commit: dd354c27a126df7d74907afab815ea60117034f1. The next main commit is the standard owner-build trigger; its exact SHA and build run are recorded in the ledger after creation.
- A1-548 is source-only. The changes are not present in the public 100.27 APK.

## 2. Verification

- A1-548 Android source/JVM workflow [51770360033](https://github.com/manufact-test/nomusic/actions/runs/51770360033) — SUCCESS. Exact owner prebuild target-generator / protected GOLDEN validation [51770360005](https://github.com/manufact-test/nomusic/actions/runs/51770360005) — SUCCESS. Earlier A1-548 source/JVM workflow [51767141002](https://github.com/manufact-test/nomusic/actions/runs/51767141002) also passed:
  - downloaded and verified the pinned publisher-signed source XAPK;
  - generated the existing read-only source/Period/TCA targets;
  - compiled Android diagnostic Java source only, without building an APK;
  - compiled and ran pure-Java regression suites;
  - verified protected ID-A, status, admin and audio files.
- A1-547 source/JVM workflow [51767140854](https://github.com/manufact-test/nomusic/actions/runs/51767140854) — SUCCESS.
- Private target-generator validation [51767140916](https://github.com/manufact-test/nomusic/actions/runs/51767140916) — SUCCESS; build-and-deliver was SKIPPED.
- The A1-495 golden guard passed. Its test normalizer removes only the exact additive A1-548 read-only diagnostic blocks before comparing the protected behavior. The protected behavior itself was not weakened.
- StageBAudioEvidence.java was restored to and remains identical to the pre-A1-548 baseline. No APK, signing, Floki, OTA or release job was run.

## 3. What was found in the existing ID-B proof path

The FileInfo candidate ledger could retain an unscoped candidate and the older issuer decision could rely on temporal proximity. Temporal proximity is not proof that the FileInfo API argument belongs to the same in-memory Track object.

A1-548 makes the issuer rule fail-closed:

- an issuer is exact only when the evidence is bound to the same Track object reference used by the current source/Period chain;
- the FileInfo ID must equal the current creator key;
- unscoped, stale, conflicting or mismatched evidence remains diagnostic context and cannot authorize ID-B;
- no time-only, MediaSession, display metadata, surrogate or adjacent-track fallback is accepted.

The A1-512 late-bind path now requires the existing A1513 classifier to return the exact full result and exact same-Track FileInfo issuer evidence before it records the ID-B join. Recent unbound candidates are emitted only as a diagnostic count/sample.

## 4. Wider bounded ID-B evidence

A1530 now retains wider context instead of a single narrow point:

- up to 192 Period/source frames;
- up to 256 distinct Child lifecycle records;
- up to 192 MediaSession playback contexts;
- first and last creator/setter, selected MediaItem identity and metadata;
- selected-item changes within one Period;
- first/last selected DataSource and DataSource conflicts;
- source Track/Album object tokens;
- previous and next observed Period/source frame, including Track IDs where available and object tokens;
- Child wrapper/Child/parent/derived/descriptor/factory tokens plus pre-call/post-return proof statuses and reasons.

All collections are bounded. Summary counters expose evictions and duplicate suppression. Neighbor records are context only; they never provide an ID or confirm a join.

## 5. Previous-listening-session / mid-track hypothesis

The owner clarified that the song seen in the earlier test might not have been newly switched at all. It could already have been the current or paused song from an earlier listening session and simply have resumed at a mid-track position. The previous session's source is intentionally unspecified: no assumption is made about a computer, browser extension or phone.

A1-548 adds a read-only MediaSession playback snapshot, emitted from the existing setPlaybackState callback and current-session selection path. It records:

- playback state and active/selected flags;
- current position in milliseconds;
- last position update time and calculated age;
- playback speed and duration;
- MediaSession mediaId/title/artist/album;
- a privacy-safe session identity token and read status.

Event marker: A1_548_IDB_PLAYBACK_CONTEXT. It explicitly contains source_device=UNKNOWN and proof=SESSION_CONTEXT_ONLY_NOT_IDB.

This can show whether the currently observed MediaSession already held the same song at a mid-track position when the diagnostic observed it. It cannot prove which device originally created that state. That distinction must remain explicit in the final analysis.

## 6. Standard Stable release and runtime diagnostic

The owner explicitly authorized the normal A1-497 Stable release chain through the protected GitHub approval stage. The next candidate is **CELIKOM 100.28 / versionCode 24025656**, UPDATE_EXISTING over public 100.27 / 24025655.

1. Run the normal owner-signed build from main after source/JVM and prebuild gates pass.
2. Pin that exact successful build in `.github/release/android-a1-497-owner-stage.json`; independently verify the exact APK bytes, package, versionCode and persistent owner signer.
3. Pin the exact build and verify runs in `.github/release/android-a1-497-floki-stage.json`; run the isolated Floki CI stage. This is runner staging only, not root publication.
4. Prepare the exact promotion request on `feature/android-main-update-center-20261220` and start the protected promotion workflow.
5. Stop at GitHub environment `android-stable-production` and wait for **Review deployments → Approve and deploy**. Do not start root publication before owner approval. Do not manually download/install or send the Actions APK artifact; it is pipeline-internal only.
6. After approval and exact root publication, the public 100.28 update becomes available through the existing CELIKOM → Обновления button. Install only through that normal OTA path.
7. After OTA installation on HONOR 50, capture a fresh TXT containing `WINDOW_BUILD_VERSION=V24025656`. Preserve the existing playback/session state when beginning diagnostics; do not deliberately introduce a transfer from a computer, browser extension or another device.
8. Compare A1_548_IDB_PLAYBACK_CONTEXT against A1_530_IDB_PERIOD_EVIDENCE, A1_548_IDB_PERIOD_NEIGHBOR, A1_548_IDB_CHILD_CONTEXT and A1_548_IDB_CANDIDATE_CONTEXT. Report exact same-Track issuer result, full Period/Child/DataSource chain, whether MediaSession already held the song at mid-position, metadata/position alignment and every rejected/incomplete cause.

No ID-A, audio, UI, action, status, server, OTA internals or other protected component may be modified. The release workflow and source scope are governed by the standard A1-497 procedure.

## 7. Absolute protected boundaries

**Never modify ID-A:** current-song identity, primary Track ID, song selection/replacement, production actions/statuses, publisherTrackIdForState(), publisherForAction(), windowVersionStatus(), canSuggestWindow(), canUploadWindow(), NativeWindowSongPresence, or the “Загрузить версию” / “Предложить песню” buttons and statuses.

Also do not touch playback, Start/Stop, My Wave, ExoPlayer, Media3, decoder/audio pipeline, MAIN/GOLD baseline 24025620, production FileInfo, Update Center/OTA internals, auth/account, backend/API/admin/server, Windows, browser extension, website/CMS, signing keys, Floki/root/release infrastructure, or the separate A1-514 first-install project.

StageBAudioEvidence.java must remain unchanged. ID-B remains a diagnostic-only proof path and must not be connected to ID-A, production actions/statuses/buttons, UI, API, admin or Windows.

## 8. Main and release discipline

Product Android code is maintained on main. Do not blind-merge/cherry-pick, force-push, hard-reset, rewrite history, delete recovery branches or bump versionCode “while here”. Before any future commit, inspect the complete diff, changed-file list and tests. The owner must see the findings before any release decision.
