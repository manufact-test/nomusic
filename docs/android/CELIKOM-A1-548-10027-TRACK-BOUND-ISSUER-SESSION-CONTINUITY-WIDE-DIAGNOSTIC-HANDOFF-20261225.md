# CELIKOM A1-548 — strict Track-bound issuer + wide ID-B / MediaSession continuity diagnostic

**Дата:** 25 декабря 2026 года.  
**Статус:** A1-548 source is in main. CELIKOM 100.28 / 24025656 is now PUBLIC STABLE. Owner-signed build, independent exact APK verification, isolated Floki CI staging, protected owner approval, Floki root publication and public HTTPS byte verification all passed. **HONOR 50 installation and ID-B runtime acceptance are still pending.**

## 1. Public baseline and exact source state

- **PUBLIC STABLE is CELIKOM 100.28 / versionCode 24025656**, package `pro.celikom.yandex.nativeclonelab`, install mode `UPDATE_EXISTING`.
- Public APK SHA-256: `3d13d89fb98f3d7d6b6454ee71b0234eaa75cd5c07a898be022c60d8dc8c03c5`.
- A1-548 source/gate commit: dd354c27a126df7d74907afab815ea60117034f1. Signed candidate build source commit: af692b4608e2bc54f64c51e8eb8769c6d1061107. Current release selectors and exact stage records are in main.
- The A1-548 source changes are included in the published 100.28 candidate. Public 100.27 is superseded.

## 2. Verification

- A1-548 source/JVM [51770360033](https://github.com/manufact-test/nomusic/actions/runs/51770360033) and exact Android diagnostic compile/JVM [51770594489](https://github.com/manufact-test/nomusic/actions/runs/51770594489) — SUCCESS. Owner build [51770647141](https://github.com/manufact-test/nomusic/actions/runs/51770647141), exact APK verify [51771623975](https://github.com/manufact-test/nomusic/actions/runs/51771623975), and isolated Floki CI stage [51771753547](https://github.com/manufact-test/nomusic/actions/runs/51771753547) — SUCCESS. Earlier A1-548 source/JVM workflow [51767141002](https://github.com/manufact-test/nomusic/actions/runs/51767141002) also passed:
  - downloaded and verified the pinned publisher-signed source XAPK;
  - generated the existing read-only source/Period/TCA targets;
  - compiled Android diagnostic Java source only, without building an APK;
  - compiled and ran pure-Java regression suites;
  - verified protected ID-A, status, admin and audio files.
- A1-547 source/JVM workflow [51767140854](https://github.com/manufact-test/nomusic/actions/runs/51767140854) — SUCCESS.
- Private target-generator validation [51767140916](https://github.com/manufact-test/nomusic/actions/runs/51767140916) — SUCCESS; build-and-deliver was SKIPPED.
- The A1-495 golden guard passed. Its test normalizer removes only the exact additive A1-548 read-only diagnostic blocks before comparing the protected behavior. The protected behavior itself was not weakened.
- StageBAudioEvidence.java remains byte-identical to the protected pre-A1-548 baseline. The exact 100.28 APK was signed, verified, staged, imported by the root consumer and published without rebuilding or re-signing. Public APK and OTA feed were fetched over HTTPS and matched the exact size/SHA. No HONOR 50 installation or runtime result is claimed yet.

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

The owner authorized the normal A1-497 Stable release chain through protected GitHub approval. **CELIKOM 100.28 / versionCode 24025656 is now PUBLIC STABLE**, as an `UPDATE_EXISTING` update over 100.27 / 24025655.

**Completed successfully:**

1. Owner-signed build [51770647141](https://github.com/manufact-test/nomusic/actions/runs/51770647141), source commit `af692b4608e2bc54f64c51e8eb8769c6d1061107`, attempt 1.
2. Independent exact APK verification [51771623975](https://github.com/manufact-test/nomusic/actions/runs/51771623975).
3. Isolated Floki CI staging [51771753547](https://github.com/manufact-test/nomusic/actions/runs/51771753547), retry attempt 2 on `celikom-floki-ci01`. The first attempt on `celikom-floki-ci02` safely stopped at `SPOOL_FULL`; the same exact candidate succeeded on the other standard runner.
4. Protected owner approval [51772397475](https://github.com/manufact-test/nomusic/actions/runs/51772397475) — SUCCESS; exact versionCode/SHA/source/build identity accepted.
5. Final Floki root promotion [51774621049](https://github.com/manufact-test/nomusic/actions/runs/51774621049) — SUCCESS, with no rebuild/re-sign. Logs confirm:
   - `A1_497_ROOT_PRIVATE_OWNER_STAGED_HTTPS_VERIFIED`;
   - `A1_497_ROOT_ORIGIN_PRIVATE_HTTPS_RECEIPT_REVERIFIED`;
   - `A1_497_APPROVED_SOURCE_AND_BASELINE_VERIFIED_FROM_TRUSTED_MAIN_MIRROR`;
   - `A1_497_STABLE_OWNER_APPROVED_HTTPS_VERIFIED`;
   - `A1_497_PUBLIC_FEED_AND_ROOT_ACCEPTANCE_RECEIPT_PASS`;
   - `A1_497_PUBLIC_HTTPS_FEED_BYTES_PASS`.

**Exact public release identity:**

- Package: `pro.celikom.yandex.nativeclonelab`
- Version: `100.28` / versionCode `24025656`
- Install mode: `UPDATE_EXISTING`
- APK size: **72,589,350 bytes**
- APK SHA-256: `3d13d89fb98f3d7d6b6454ee71b0234eaa75cd5c07a898be022c60d8dc8c03c5`
- Owner signer SHA-256: `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`
- Stable feed: https://celikom.com/updates/android/a1-stable.json
- Generic Stable APK: https://celikom.com/downloads/android/CELIKOM-Android-stable.apk
- Immutable APK: https://celikom.com/releases/android/a1/24025656-3d13d89fb98f3d7d6b6454ee71b0234eaa75cd5c07a898be022c60d8dc8c03c5.apk

The final root workflow downloaded the already-approved exact artifacts, verified their digests, transferred the APK through restricted intake, imported it with the installed root consumer, and verified the public APK/feed bytes over HTTPS. Do not repeat owner approval, build, verification or root promotion for 100.28.

**Post-release device acceptance — pending:**

- 100.28 is published, but the owner has not yet confirmed its installation on HONOR 50.
- Use only the normal in-app CELIKOM → «Обновления» OTA route. Do not manually install the Actions artifact, uninstall the app or clear data.
- After installation, capture a fresh TXT containing `WINDOW_BUILD_VERSION=V24025656`.
- Preserve the existing playback/session state. Do not deliberately introduce a transfer from a computer, browser extension or another device.
- Compare `A1_548_IDB_PLAYBACK_CONTEXT` against `A1_530_IDB_PERIOD_EVIDENCE`, `A1_548_IDB_PERIOD_NEIGHBOR`, `A1_548_IDB_CHILD_CONTEXT` and `A1_548_IDB_CANDIDATE_CONTEXT`. Report exact same-Track issuer result, full Period/Child/DataSource chain, whether MediaSession already held the song at mid-position, metadata/position alignment and every rejected/incomplete cause.
- Remote read-only audit workflow [51775188962](https://github.com/manufact-test/nomusic/actions/runs/51775188962) reports SUCCESS. Its job detail/output was not exposed through the connected GitHub view, so do **not** claim a separately observed `celikom-android-a1-497.timer=active` state from that run. The root publisher EXIT cleanup starts the timer; direct timer-state evidence remains a separate audit item.

## 7. Absolute protected boundaries

**Never modify ID-A:** current-song identity, primary Track ID, song selection/replacement, production actions/statuses, publisherTrackIdForState(), publisherForAction(), windowVersionStatus(), canSuggestWindow(), canUploadWindow(), NativeWindowSongPresence, or the “Загрузить версию” / “Предложить песню” buttons and statuses.

Also do not touch playback, Start/Stop, My Wave, ExoPlayer, Media3, decoder/audio pipeline, MAIN/GOLD baseline 24025620, production FileInfo, Update Center/OTA internals, auth/account, backend/API/admin/server, Windows, browser extension, website/CMS, signing keys, Floki/root/release infrastructure, or the separate A1-514 first-install project.

StageBAudioEvidence.java must remain unchanged. ID-B remains a diagnostic-only proof path and must not be connected to ID-A, production actions/statuses/buttons, UI, API, admin or Windows.

## 8. Main and release discipline

Product Android code is maintained on main. Do not blind-merge/cherry-pick, force-push, hard-reset, rewrite history, delete recovery branches or bump versionCode “while here”. Before any future commit, inspect the complete diff, changed-file list and tests. The owner must see the findings before any release decision.
