# Historical snapshot — A1-556 / CELIKOM 100.30 PUBLIC STABLE

> **SUPERSEDED BY A1-557 / CELIKOM 100.31.** This file is now a historical snapshot of the 100.30 release only. The current Stable version, same-read ID-B change, HONOR 50 diagnostic instructions and release procedure are in [A1-557 handoff](CELIKOM-A1-557-10031-PUBLISHED-WAIT-HONOR50-IDB-SAME-READ-JOIN-DIAGNOSTIC-HANDOFF-20261225.md) and [NEXT-CHAT.md](NEXT-CHAT.md). Do not use this document's old `V24025658` diagnostic marker or old A1-556 probe as the current test contract. Its 100.30 technical history remains preserved below.


**Date:** 2026-12-25  
**Status:** CELIKOM 100.30 is publicly published and HTTPS-verified. HONOR 50 installation/runtime acceptance is not yet confirmed. The next chat must read the project documents, confirm the boundaries, and then WAIT for the owner's diagnostic TXT. No source changes, builds or releases are authorized by this handoff.

## 1. Current public release

- **PUBLIC STABLE:** CELIKOM **100.30 / Android versionCode 24025658**.
- Package: `pro.celikom.yandex.nativeclonelab`.
- Install mode: `UPDATE_EXISTING`.
- APK size: **72,593,446 bytes**.
- APK SHA-256: `8057637fb2dfd353dd7f165fbe3b5d5f995857bebed42796af3a70df37bfdcc4`.
- Persistent owner signer SHA-256: `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- Immutable APK: https://celikom.com/releases/android/a1/24025658-8057637fb2dfd353dd7f165fbe3b5d5f995857bebed42796af3a70df37bfdcc4.apk
- Public Stable APK: https://celikom.com/downloads/android/CELIKOM-Android-stable.apk
- OTA manifest: https://celikom.com/updates/android/a1-stable.json

**Publication is complete.** Do not rebuild, re-sign, request another approval, repeat root promotion, or create another version for this exact 100.30 candidate.

## 2. Verified release chain

Product/build source commit: `28301a0294aa3661562d6f3fddf52a1e604a5be3`.

- A1-556 source-only checks [51801254263](https://github.com/manufact-test/nomusic/actions/runs/51801254263) — SUCCESS.
- Signed Track-field ID-B and owner prebuild/JVM gates [51801254520](https://github.com/manufact-test/nomusic/actions/runs/51801254520) — SUCCESS.
- Owner-signed 100.30 build [51801254311](https://github.com/manufact-test/nomusic/actions/runs/51801254311) — SUCCESS.
- Independent exact APK verification [51806296281](https://github.com/manufact-test/nomusic/actions/runs/51806296281) — SUCCESS.
- Owner approval [51806904475](https://github.com/manufact-test/nomusic/actions/runs/51806904475) — SUCCESS; owner `manufact-test`, environment `android-stable-production`.
- Final Floki root import/publication and exact HTTPS verification [51810569984](https://github.com/manufact-test/nomusic/actions/runs/51810569984) — SUCCESS.
- Final maintenance cleanup / safe no-op [51810740369](https://github.com/manufact-test/nomusic/actions/runs/51810740369) — SUCCESS.

The final root log confirms:
- the exact approved 100.30 APK was imported without rebuilding or re-signing;
- root-origin private HTTPS receipt and source/approval ancestry were re-verified;
- the public Stable feed and both immutable and generic APK HTTPS routes were downloaded and matched to the exact expected bytes/SHA;
- the root publisher completed with `A1_556_10030_STABLE_PUBLICATION_COMPLETE_TIMER_ACTIVE`.

Several earlier root attempts in this same release cycle failed while the one-shot handoff was being corrected. They are superseded by final successful run **51810569984**. Do not rerun them or repeat any successful stage.

After publication, `.github/deploy/floki-maintenance-request.sh` was restored to a safe no-op. The follow-up maintenance workflow [51810740369](https://github.com/manufact-test/nomusic/actions/runs/51810740369) confirms `FLOKI_MAINTENANCE_OPERATION_OK`. No active root payload is to remain in `main`.

## 3. What A1-556 changes in 100.30

A1-556 builds on the A1-549 Child-before-Flow fix and the A1-550 signed-source investigation.

- CI derives a temporary `PrivateFileInfoTrackIdSourceTarget` accessor from the pinned publisher-signed XAPK. The target must be unique; its private field name is not written into repository source or logs.
- At runtime, the accessor reads the exact signed Track-owned String field from the exact selected source Track object.
- A FileInfo API issuer observation is bound to that exact Track object only if its ID equals the value read from that same Track field.
- An issuer already bound to another Track object, a missing/ambiguous field target, a nonnumeric value or a mismatch remains rejected. No time-window, title/artist, adjacency or newest-object fallback is introduced.
- The FileInfo issuer ID is a separate signed Track field/API key. It is **not automatically the public Yandex Track ID**. Keep it separate from `idb_id`, creator key and original setter ID.
- The public Track ID retains its own strict signed Track / creator / original setter proof. The previous public-ID equality rule remains in force; do not substitute the FileInfo field value for the public ID.

### Important source-file transparency

The 100.30 build commit modified `StageBAudioEvidence.java` in the A1-513 ID-B read-only witness/classifier methods: it stores the issuer ID separately, records unscoped FileInfo observations, binds them to the exact selected Track field, and passes the separate issuer ID into the ID-B resolver.

The reviewed patch is limited to ID-B evidence/classification methods. It does **not** change playback, decoder, routing, Start/Stop, or audio output behavior. However, earlier handoff notes treated this file as frozen. Do not hide that discrepancy, do not revert a change already included in the public 100.30 APK, and do not make further edits to `StageBAudioEvidence.java` in the next diagnostic stage. Any future modification there requires a new explicit owner authorization and a narrowly reviewed diff.

## 4. Required HONOR 50 diagnostic

**HONOR 50 installation of 100.30 is not yet confirmed.** The next diagnostic must contain:

`WINDOW_BUILD_VERSION=V24025658`

The owner should update the existing installation to 100.30 using the normal CELIKOM update path. The website's Mobile button is a public download route; seeing/downloading the APK is not proof that the phone is running 100.30. Do not uninstall, clear data, install a private Actions artifact, or ask the owner to perform ADB/SSH steps.

### One combined runtime pass — no repeated tiny tests

After 100.30 is running:

1. Play **10–15 different tracks consecutively** in one session.
2. Let each track run for about **30–60 seconds**, or until its natural transition. Full songs are not required.
3. Do not pause, seek, manually skip, or switch devices during this pass.
4. The first track may resume from an earlier saved position. Treat it as session context; assess the subsequent natural track transitions for stale-ID carryover.
5. Save **one diagnostic TXT after the final track has started and played briefly**. Keep the order of track titles/artists available for matching, but do not ask the owner to send a separate song list before the TXT is analyzed.

Do not request two isolated 60-second samples or a series of repeated one-track diagnostics. This single multi-track pass is intended to exercise the signed Track-field/FileInfo join and reveal stale IDs across consecutive Periods in one export.

### Markers and acceptance checks

Inspect at minimum:

- `A1_556_IDB_FILEINFO_ISSUER_SOURCE_MATCH`:
  - `issuer_id`
  - `track_field_id`
  - `issuer_matches_track_field`
  - `bind_status`
  - `source_status`
  - `track_token` / `wrapper_token`
- `A1_513_IDB_CURRENT_PERIOD_MEDIAITEM`:
  - `idb_complete`, `idb_id`, `creator_key_candidate`, `identity_status`, `candidate_id`
  - `idb_setter_id_source`, `fileinfo_issuer_id`
  - Period / Source / Track / Child / DataSource tokens and setter epoch.
- Exact Child birth and selected-Period creator/Flow proof from A1-549.
- Exact prepared Period/DataSource and exact issuer binding to the same selected Track object.
- Cross-track sequence: ensure an issuer/ID from the previous song is never accepted for the next selected Track.
- Rejected, incomplete, duplicate, expired, evicted and conflicting evidence; do not count repeated callbacks without a selected MediaItem as separate song failures.

A strong per-track result requires a complete exact current-Period chain and the FileInfo issuer bound to the exact Track field/object. `issuer_id` may differ from the public `idb_id` because it is a separate signed Track field; do not call that mismatch by itself a public-ID failure. Conversely, a title match or a numeric ID alone is not proof.

No result is accepted through MediaSession, UI/display metadata, title/artist matching, a time window, neighboring tracks, surrogate IDs, or a newest-object fallback. Keep all checks fail-closed.

## 5. Absolute protected boundaries

**ID-A is untouchable.** Do not change or refactor:
- current-song detection, primary/public Track ID, song identity or matching;
- song substitution, song actions, production statuses or user-facing buttons;
- `publisherTrackIdForState()`, `publisherForAction()`, `windowVersionStatus()`, `canSuggestWindow()`, `canUploadWindow()`, `NativeWindowSongPresence`;
- the existing behavior of «Загрузить версию» / «Предложить песню».

Also do not change:
- Playback, Start/Stop, «Моя волна», ExoPlayer, Media3, decoder, audio routing/output or the GOLDEN audio baseline `24025620`;
- production FileInfo behavior, general Update Center/OTA internals, authentication/accounts;
- backend, common API, admin panel, server, Windows, browser extension, website/CMS;
- signing keys/certificates, Floki root consumer/infrastructure or release workflow logic during this diagnostic-only phase;
- separate A1-514 first-launch/install project.

ID-B remains an independent diagnostic/public-ID research path. Never feed ID-B into ID-A, production actions, statuses, buttons, admin or another platform.

The 100.30 build contains the already-authorized A1-556 ID-B-only witness change described above. Preserve it as the current public baseline; do not widen it or opportunistically refactor neighboring code.

## 6. Main and release discipline — read before any future code work

- Product Android code, tests and versioned product commits are made **directly in `main`**.
- `feature/android-main-update-center-20261220` is only for the protected owner-approval/root-promotion request. Never develop product code there and never merge it back into `main`.
- At the start of every chat, fetch the **actual current** `main` HEAD and status. Never trust a stale SHA from a prior chat as the current branch head.
- Before editing, enumerate the exact allowed files and scope. No unrelated cleanup or speculative diagnostics.
- Check for concurrent Windows or other workflows before committing. If `main` moved, fetch and inspect the new HEAD and changed paths; do not blindly overwrite, merge, cherry-pick, reset, force-push or rewrite history.
- After changes, run the focused JVM/source tests and required full source gate. Review the complete changed-file list and full diff; verify protected files and ID-A/audio boundaries explicitly.
- Run one owner-signed build from the exact tested `main` commit. Pin independent APK verification and Floki staging to that exact build run/artifact/SHA. Do not rebuild or change APK bytes after verification/approval.
- Verify artifact identity from the actual GitHub workflow-run artifact collection and compare the downloaded archive digest to GitHub's artifact metadata. Never hand-transcribe a digest from memory; compare every character and validate the APK's own SHA/size separately.
- Owner approval is requested once at `android-stable-production`. After GitHub reports the approval and the exact marker is recorded, continue the root publication without asking the owner to approve again.
- Root publication must follow the A1-497 protected process, import the exact approved artifact without rebuild/re-sign, verify private receipt and public HTTPS manifest/APK bytes, then verify cleanup and timer state.
- If one stage fails, inspect that exact failed job/log and fix only its failing assertion. Do not repeat stages already SUCCESS, do not create an alternate private APK route, and do not ask the owner to run commands or repair CI.
- The owner action is only the protected GitHub **Review deployments → Approve and deploy** when a genuinely new release reaches that gate. All technical steps are the assistant's responsibility.
- After a successful root publication, record it once, restore/verify the maintenance request as safe no-op, and do not republish the same version.

## 7. Immediate instruction to the next chat

1. Read this document, `docs/android/NEXT-CHAT.md`, `docs/android/CELIKOM-ANDROID-APK-VERSION-CHANGELOG-ROLLBACK-LEDGER.md`, `docs/android/CELIKOM-A1-497-STANDARD-ANDROID-RELEASE-PROCEDURE.md`, and the A1-549/A1-550 source handoffs.
2. Verify current `main` HEAD and confirm public 100.30 details against the recorded release runs.
3. Confirm understanding of ID-A/audio/platform prohibitions and the exact A1-556 diagnostic markers.
4. **Then stop and wait for the owner's fresh HONOR 50 TXT with `WINDOW_BUILD_VERSION=V24025658`.**
5. After TXT arrives, perform READ-ONLY analysis only and provide a concise report: what is proven, what is still failing, whether any ID is stale/misaligned across tracks, and the one concrete next action. Do not change source or prepare another APK without a separate explicit owner instruction.
