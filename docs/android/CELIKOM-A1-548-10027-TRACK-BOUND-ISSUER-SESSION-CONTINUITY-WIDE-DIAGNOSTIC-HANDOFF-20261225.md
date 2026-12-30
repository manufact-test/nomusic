# CELIKOM A1-548 — strict Track-bound issuer + wide ID-B / MediaSession continuity diagnostic

**Дата:** 25 декабря 2026 года.  
**Статус:** A1-548 source is in main. CELIKOM 100.28 / 24025656 is PUBLIC STABLE and confirmed running on HONOR 50. Diagnostic `CELIKOM-A1-Diagnostics-1798197400680.txt` was received and analyzed: the strict A1-513 ID-B current-Period chain is exact on all 9 selected MediaItems; no unscoped issuer or conflicts were observed. End-to-end decoder-source join remains unproven, and no source-code changes are authorized by this diagnostic.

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
- StageBAudioEvidence.java remains byte-identical to the protected pre-A1-548 baseline. The exact 100.28 APK was signed, verified, staged, imported by the root consumer and published without rebuilding or re-signing. Public APK and OTA feed were fetched over HTTPS and matched the exact size/SHA. The subsequent HONOR 50 runtime diagnostic is recorded in §6.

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

**HONOR 50 100.28 diagnostic — received and analyzed**

- File: `CELIKOM-A1-Diagnostics-1798197400680.txt`. Runtime marker: `WINDOW_BUILD_VERSION=V24025656`. This was the first launch after the version update (`launch_ordinal_since_update=1`), with no mode switch.
- **A1-513 strict ID-B coverage:** 59 join attempts; 9 selected MediaItem reads; **9 complete exact chains**; 50 attempts where no selected MediaItem was available. All 10 observed FileInfo issuer records were Track-bound; unscoped issuer count 0; issuer conflicts 0.
- The 50 unavailable attempts are not 50 different failed tracks. The 9 observed Period frames each had an initial exact selected MediaItem/Child/prepared DataSource chain. Eight frames later had repeated callbacks without a selected MediaItem; the final frame had one exact read and no later repeat. A1-530 retained all 9 frames and 20 Child context events without eviction.
- Exact selected source tracks, in observed order:
  1. `27323573` — «Было давно» / GUF.
  2. `50163052` — «Крылья» / SLIMUS, Ай-Q. Its original source-setter ID was unavailable; the ID-B result used the exact Track-bound FileInfo issuer fallback.
  3. `126567045` — «Стирай» / Филипп Киркоров, Олег Майами.
  4. `148003537` — «Любовь это когда» / Татем.
  5. `134013630` — «В холодном воздухе» / BAbyBoi, Полина Урсу.
  6. `109070388` — «МУСОРА» / Джарахов, SQWOZ BAB, Красное Дерево.
  7. `113994094` — «Скорость» / DИАСПОРА, Птаха.
  8. `112217623` — «только ты никогда не узнаешь» / тринадцать карат.
  9. `123721342` — «Наступит ночь» / Бьянка, FADE031.
- For all 9 complete results, the same-Track FileInfo issuer, original Track/source identity, Period, selected MediaItem, original Child, descriptor and prepared DataSource chain matched. Producer-frame and nested-factory evidence were not observed; these are not required by the existing ID-B core gate (`producer_exact=NO`, `factory_chain_status=NOT_REQUIRED_FOR_IDB_CORE`).
- The earlier 100.27 diagnostic had 10 exact chains from 11 selected reads, including one `EXACT_FILEINFO_API_ARGUMENT_WITHIN_CREATOR_WINDOW` result and one unscoped issuer record. In 100.28 all 9 selected reads are strict `EXACT_FILEINFO_API_ARGUMENT_FOR_SAME_TRACK_REFERENCE`; unscoped issuers and conflicts are zero. The current sample has fewer selected tracks (9 vs 11), so compare the gate quality, not raw success totals.
- MediaSession context began with no selected/active session and ended PLAYING on «Наступит ночь» at **2,885 / 101,550 ms**. This does not support a pre-existing mid-track resume in this run. `source_device=UNKNOWN`; MediaSession remains context only, not ID-B proof.
- **Unjoined candidate:** the exact current Period/Track/Child/DataSource chain for «Наступит ночь» identifies `123721342`. A later TCA constructor/FileInfo API candidate `1944596` appeared under the same MediaSession snapshot and display metadata, but it has no matching current Period/Child/DataSource chain in this TXT. Keep `1944596` unjoined; do not replace `123721342` by title/artist matching or temporal proximity.
- **Parallel observer gap:** `A1_548_IDB_CANDIDATE_CONTEXT` was not emitted. The older A1-512 `A1_CURRENT_PERIOD_TRACK_ID_JOIN` path reports `MEDIAITEM_WITNESS_UNAVAILABLE` and `idb_confirmed=NO` because its separate current-witness read did not return the selected MediaItem. This does not negate the independent A1-513 exact results, which classify the selected MediaItem supplied by the renderer callback.
- **Decoder source remains unproven:** `A1_481_FORENSIC_SUMMARY` is `UNPROVEN_NO_EXACT_CURRENT_DECODER_SOURCE_JOIN`. The NATIVE_170GPR observer attached but found no target/metadata/playback state; its source-dispatch and reader counters are zero. This is not an ID-B chain failure, but it prevents claiming that the decoded audio bytes were independently joined to the same Track.
- **Conclusion:** the A1-548 strict ID-B core passed for all 9 selected Periods observed on 100.28. This is not full end-to-end decoder acceptance, and the second candidate `1944596` remains unresolved. No ID-B → ID-A/UI/API/admin integration is permitted.

**Next safe step — no new APK is needed now:**

- If another runtime sample is required, keep one song playing for 30–60 seconds without switching tracks, then export a fresh TXT. This specifically tests whether the selected MediaItem remains available on repeated reads and whether `1944596` ever receives its own exact current-Period chain.
- Do not reinstall 100.28, repeat owner approval, rebuild or rerun root publication.
- Any source-code follow-up (for example, a read-only A1-549 change to emit candidate context from the exact selected MediaItem already supplied by the same renderer callback) requires the owner's separate explicit permission. Until then, source code and tests remain unchanged.


## 7. Absolute protected boundaries

**Never modify ID-A:** current-song identity, primary Track ID, song selection/replacement, production actions/statuses, publisherTrackIdForState(), publisherForAction(), windowVersionStatus(), canSuggestWindow(), canUploadWindow(), NativeWindowSongPresence, or the “Загрузить версию” / “Предложить песню” buttons and statuses.

Also do not touch playback, Start/Stop, My Wave, ExoPlayer, Media3, decoder/audio pipeline, MAIN/GOLD baseline 24025620, production FileInfo, Update Center/OTA internals, auth/account, backend/API/admin/server, Windows, browser extension, website/CMS, signing keys, Floki/root/release infrastructure, or the separate A1-514 first-install project.

StageBAudioEvidence.java must remain unchanged. ID-B remains a diagnostic-only proof path and must not be connected to ID-A, production actions/statuses/buttons, UI, API, admin or Windows.

## 8. Main and release discipline

Product Android code is maintained on main. Do not blind-merge/cherry-pick, force-push, hard-reset, rewrite history, delete recovery branches or bump versionCode “while here”. Before any future commit, inspect the complete diff, changed-file list and tests. The owner must see the findings before any release decision.
