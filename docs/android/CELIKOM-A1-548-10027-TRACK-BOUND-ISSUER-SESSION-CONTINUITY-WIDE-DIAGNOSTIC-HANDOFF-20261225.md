# CELIKOM A1-548 — strict Track-bound issuer + wide ID-B / MediaSession continuity diagnostic

**Дата:** 25 декабря 2026 года.  
**Статус:** source-only diagnostic patch committed to main. Android source compile, pure-Java regression suites and protected ID-A/status/admin/audio checks passed. **No APK was built; no versionCode bump, Floki, OTA or public release.**

## 1. Public baseline and exact source state

- **PUBLIC STABLE remains CELIKOM 100.27 / versionCode 24025655**, package pro.celikom.yandex.nativeclonelab, install mode UPDATE_EXISTING.
- Public APK SHA-256: 09ff4eca3389496d4e90e3102fa5e0e5cf14210ddecadfe5b933c00b01c88620.
- Current main HEAD: 52ab5daf3231a17029a2ec4a59b983e3c7e64f0e.
- A1-548 is source-only. The changes are not present in the public 100.27 APK.

## 2. Verification

- A1-548 Android source/JVM workflow [51767141002](https://github.com/manufact-test/nomusic/actions/runs/51767141002) — SUCCESS:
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

## 6. Runtime test required — not yet performed

No new APK exists yet, and no A1-548 runtime result has been collected on HONOR 50. The original mid-track observation is therefore **not yet explained**.

Only after the owner explicitly approves preparing a private diagnostic candidate:

1. Build an UPDATE_EXISTING private candidate using the standard release procedure. Do not publish it.
2. Install it on HONOR 50 and capture a fresh TXT with the candidate's actual WINDOW_BUILD_VERSION.
3. Do not deliberately introduce a computer/extension transfer. Leave the current playback state as it is when the diagnostic begins, so the existing MediaSession state/position can be captured without assumptions about its origin.
4. Then run the normal ID-B test sequence and send the TXT.
5. Compare A1_548_IDB_PLAYBACK_CONTEXT against A1_530_IDB_PERIOD_EVIDENCE, A1_548_IDB_PERIOD_NEIGHBOR, A1_548_IDB_CHILD_CONTEXT and A1_548_IDB_CANDIDATE_CONTEXT.
6. Report separately: exact same-Track issuer result; full Period/Child/DataSource chain; whether the MediaSession already held the song at mid-position; whether metadata/position align; and all rejected/incomplete causes.

Stop after that report and wait for the owner's explicit decision. Do not promote, publish, run Floki or perform OTA without approval.

## 7. Absolute protected boundaries

**Never modify ID-A:** current-song identity, primary Track ID, song selection/replacement, production actions/statuses, publisherTrackIdForState(), publisherForAction(), windowVersionStatus(), canSuggestWindow(), canUploadWindow(), NativeWindowSongPresence, or the “Загрузить версию” / “Предложить песню” buttons and statuses.

Also do not touch playback, Start/Stop, My Wave, ExoPlayer, Media3, decoder/audio pipeline, MAIN/GOLD baseline 24025620, production FileInfo, Update Center/OTA internals, auth/account, backend/API/admin/server, Windows, browser extension, website/CMS, signing keys, Floki/root/release infrastructure, or the separate A1-514 first-install project.

StageBAudioEvidence.java must remain unchanged. ID-B remains a diagnostic-only proof path and must not be connected to ID-A, production actions/statuses/buttons, UI, API, admin or Windows.

## 8. Main and release discipline

Product Android code is maintained on main. Do not blind-merge/cherry-pick, force-push, hard-reset, rewrite history, delete recovery branches or bump versionCode “while here”. Before any future commit, inspect the complete diff, changed-file list and tests. The owner must see the findings before any release decision.
