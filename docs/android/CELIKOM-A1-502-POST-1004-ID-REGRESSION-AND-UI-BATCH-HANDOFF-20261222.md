## LATEST STATUS — 22.12.2026: A1-502 100.5 published; device OTA acceptance pending

**Current public stable:** CELIKOM 100.5 / Android `24025633`  
**Previous device-confirmed version:** 100.4 / `24025632`  
**A1-502 source commit:** `c83d2b92354864b0d25ffac4d9133618ef79851e` on `feature/android-main-update-center-20261220`.

### Exact release evidence

- Signed APK SHA-256: `228011d33a77e5da0b2c325b465b4fef47f6d1dfb09031df7ad137c5ca742f11`; size **72,540,198 bytes**; package `pro.celikom.yandex.nativeclonelab`; existing owner signer; `UPDATE_EXISTING`.
- Source build [51038818535](https://github.com/manufact-test/nomusic/actions/runs/51038818535) SUCCESS; independent exact-APK verification [51040365286](https://github.com/manufact-test/nomusic/actions/runs/51040365286) SUCCESS.
- Protected owner approval [51046670525](https://github.com/manufact-test/nomusic/actions/runs/51046670525), attempt 2, SUCCESS; reviewer `manufact-test`, environment `android-stable-production`.
- Floki root publication [51051181979](https://github.com/manufact-test/nomusic/actions/runs/51051181979), attempt 2, SUCCESS. Root independently checked approval event, exact request/source/SHA, root-origin private HTTPS receipt, signer and APK bytes. Root verifier was updated from installed blob `dcd5420d5470c254f584adefdb50863847f83422` to reviewed `ce57d9fec770cf58ce6482ca0a4ccd7336eb77a8` because the former rejected friendly manifest versionName `100.5`.
- Published stable JSON, immutable APK and generic APK were externally fetched over HTTPS by the Floki root script and matched exact SHA/size. Final log marker: `A1_502_1005_STABLE_PUBLICATION_AND_EXTERNAL_HTTPS_SHA_VERIFIED`.
- The first root attempt found that CI02's isolated spool was not the Floki root spool. The same unchanged signed artifact was staged on CI01; no rebuild or re-sign was performed. Root precheck then passed.
- Floki maintenance request restored to safe no-op; commit `984bdfb6be7f7793a9e5b2b68e844a82697221b2`, run [51051862687](https://github.com/manufact-test/nomusic/actions/runs/51051862687) SUCCESS.

### Current state and next step

- Stable feed: `https://celikom.com/updates/android/a1-stable.json`.
- Stable APK SHA is `228011d33a77e5da0b2c325b465b4fef47f6d1dfb09031df7ad137c5ca742f11`; size 72,540,198 bytes.
- The user has **not yet confirmed the HONOR 50 OTA**. The device was last confirmed on 100.4 / `24025632`. Test only through the existing app: CELIKOM → Обновления → Проверить обновления → Скачать и установить. No separate APK, manual install, uninstall or data clearing.
- After OTA, verify app version/account/data, the song previously represented by internal ID `93`, metadata-only/unindexed song title and artist, proposal/public Yandex link ID, update-ready message, footer label, and collapsed notification actions. Keep audio/runtime claims pending until actually tested.
- All three UI changes and the ID/status correction are in this batch. Strict FileInfo producer/revision correlation, audio engine, decoders, Stop/Start, My Wave, source switching, MAIN/GOLD `24025620`, and Windows pipeline remain protected.
- Source remains on `feature/android-main-update-center-20261220`; no merge into `main` has been made. Wait for device acceptance before source closeout or another build.

---

# CELIKOM A1-502 — post-100.4 ID regression and Android UI batch handoff

**Date:** 22.12.2026  
**Repository:** `manufact-test/nomusic`  
**Current public stable:** CELIKOM **100.4** / Android `versionCode 24025632`  
**Installed device build:** confirmed by diagnostic marker `A1501_UI_TRACK_ID_GUARD_20261222` and `V24025632`  
**Status:** regression diagnosed from the owner's diagnostic; source correction and the three collected UI changes are next. No code change or new APK was made in this handoff.

## Read first

1. This document.
2. `docs/android/NEXT-CHAT.md`.
3. `docs/android/CELIKOM-A1-501-UI-TAP-HIGHLIGHT-AND-YANDEX-TRACK-ID-GUARD-HANDOFF-20261222.md`.
4. `docs/android/CELIKOM-ANDROID-APK-VERSION-CHANGELOG-ROLLBACK-LEDGER.md`.
5. `docs/android/CELIKOM-A1-497-ANDROID-UPDATE-CENTER-AND-SITE-DISTRIBUTION-HANDOFF-20261220.md`.

Owner diagnostic: `CELIKOM-A1-Diagnostics-1797925304534.txt` (22.12.2026). Attach/read the original TXT as well as this summary when continuing in a new chat.

## Current release baseline

- CELIKOM 100.4 / Android `24025632` is already published to the stable feed.
- Exact signed APK SHA-256: `b495fe8277d6b7dc5e75c09ae2311b9fc8e806114f07135fd23375e473bcf3d2`; size 72,540,198 bytes.
- Persistent owner signer and package are unchanged.
- PR #163 is merged to `main` at `7738e40cf43cae24dbceefdd17d1f58d020fdb6f`.
- Current repository `main` before this documentation update: `9f08622f13176197d872945d4bcdd62be6998c90`.
- The new diagnostic confirms that the device is running 100.4; the earlier A1-501 statement that HONOR 50 OTA was still pending is superseded.

## 1. Regression: songs without a CELIKOM catalogue version become UNKNOWN

### What the diagnostic proves

- The build marker is `A1501_UI_TRACK_ID_GUARD_20261222`; the captured app version is `V24025632`.
- A track with an exact publisher track ID still reaches `WINDOW_IDENTITY_AUDIT=EXACT_TRACK_ID` and `WINDOW_STATUS_PAYLOAD=APPROVED`. The exact-ID path is not universally broken.
- For metadata-only tracks, the audit reports `METADATA_WITH_ALBUM`, while `publisher_digest=NONE`; the UI payload becomes `UNKNOWN` with `CTA_S0_U0`.
- Most importantly, one metadata-only path reports `METADATA_HTTP_RESULT=UNKNOWN / NOT_INDEXED`, then `METADATA_RESOLUTION=UNKNOWN / NOT_INDEXED`. The fallback status-only request subsequently returns `WINDOW_EXACT_RESULT=NONE`, `WINDOW_MATCHED_ID=VERIFIED`, and `WINDOW_STATUS_APPLY=APPLIED / STATUS_ONLY`. However, that fallback can be keyed by the short internal MediaSession ID `93`; it does not prove that `93` is a public Yandex catalogue ID. The metadata resolver's `NOT_INDEXED` result is the relevant catalogue fact. The UI payload nevertheless remains `UNKNOWN`.
- The diagnostic hashes IDs, so it does not print the raw `93`; the owner reported that this is the short internal/phone ID, not the real public Yandex catalogue Track ID.
- Separate audio/source-bound events show `PRESENCE_DECISION=SKIPPED / NO_EXACT_PUBLISHER_TRACK_ID` and `FILEINFO_BIND=STRICT_JOIN_UNAVAILABLE/STALE`. Do not loosen those joins or treat them as proof that the status UI should say the song is unidentified.

### Root cause in current source

In `NativeCelikomWebPanel.java`:

- `isPublicYandexTrackId()` accepts only 5–24 digit public IDs.
- `publisherTrackIdForState()` and `publisherForAction()` reject a short token such as `93`. That protection is necessary for proposal IDs and links.
- However, `windowVersionStatus()` also has an early return: if the status-side ID is not a 5–24 digit public ID, it returns `checking/unknown` before merging the already resolved `NativeWindowSongPresence.View`.
- This short-circuit discards the status resolver's result entirely. A definitive metadata `NOT_INDEXED` result should be represented as “no CELIKOM version”; the later exact fallback `NONE` may be keyed by `93` and must not be used to establish a public ID. That is why a song whose title/artist/album/duration are available can be shown as “песня не определена” or as an unknown version state.

In `NativeWindowSongPresence.java`:

- The status resolver can match the displayed title, artist, album and duration without an exact publisher ID.
- After `not_indexed`, the current fallback path derives `currentTrackFallbackId` from the MediaSession song ID and queries it as an exact ID. The low-level `NativeYandexTrackLink.trackId()` accepts short numeric values, including `93`; it does not by itself prove that the value is a public Yandex catalogue ID.
- Do not use the internal MediaSession ID as a substitute for the publisher Track ID.

### Required correction

1. Roll back the **status-display short-circuit only** in `windowVersionStatus()`, restoring the prior status merge so a valid metadata result is not discarded merely because there is no public Track ID.
2. Do **not** remove the public-ID guard from proposal/action/link generation. Keep `publisherForAction()` and all outbound proposal/link paths fail-closed. Never send `93` as a Yandex catalogue Track ID and never build `/track/93`.
3. Separate these identities explicitly:
   - MediaSession/internal song ID (may be `93`; used only to pin the currently displayed song/revision).
   - Metadata-resolved catalogue identity/status.
   - Exact source-bound public Yandex Publisher Track ID (required for proposal submission and public Yandex links).
4. Audit whether the real long ID is available from the exact current MediaSession `mediaUri`, the matching original stream URL, or the exact FileInfo request/response. Bind it only to the same song revision using existing producer-witness/revision-correlation evidence. Do not infer it from title alone, callback order, timestamps or a neighbouring/prefetched track.
5. If metadata lookup definitively returns `NOT_INDEXED` and no valid public ID exists, preserve the displayed song metadata and represent the catalogue result as “no CELIKOM version”. Do not issue an exact-ID fallback query with a short internal token such as `93`. For actions, inspect the real server/API contract: use a verified long public ID if required; only add a metadata-based submission path if the API explicitly supports it and the exact current revision can be pinned. Never substitute `93`.
6. Inspect `NativeCurrentSong.Metadata.from()`: it parses both `mediaId` and `mediaUri` and rejects them if the extracted IDs disagree. Check whether a short internal `mediaId` can mask or discard a real long ID in `mediaUri`; preserve the two values separately if the source evidence supports that distinction.

Do not “fix” this by simply allowing every numeric value through the public-ID validator. The goal is to restore song/status recognition without reintroducing the wrong-performer `/track/93` bug.

## 2. Collected UI correction batch

Implement all three items together with the ID/status correction.

### Task 1 — installation-ready message

File: `NativeOwnerUpdateCenter.java`.

Current message:
`Обновление готово. Завершите установку в появившемся окне.`

Improve wording, punctuation, typography and wrapping. It must read naturally in Russian, fit narrow Android widths, and must not leave an awkward final word/fragment alone on a new line. Preserve the existing ready/retry/install behavior and the retained DownloadManager file.

### Task 2 — version footer

File: `NativeCelikomWebPanel.java`, method `appVersionFooter()`.

Current footer is `Версия CELIKOM 100.4`. Remove the redundant word `Версия`; display the compact form `CELIKOM 100.4`, matching the desktop presentation. Keep the actual version dynamically bound to `displayVersion()`.

### Task 3 — notification shade actions visible immediately

File: `NativeCelikomNotification.java`.

When `Предложить` and/or `Загрузить` are available, show the corresponding action(s) immediately in the collapsed notification in Android's notification shade. The user must not have to expand the notification with another tap to reveal them.

- Keep the existing availability/security checks: show only actions that are actually allowed for the current song/revision/session.
- If an action is unavailable, omit that button entirely.
- `Загрузить` remains conditional on `canUpload()`.
- Inspect the current `Notification.Builder.addAction()` implementation and implement a supported compact/collapsed presentation (MediaStyle compact actions or an appropriate custom collapsed view only if compatible). Verify the real collapsed view on HONOR 50; do not assume the builder's expanded action row is visible while collapsed.
- Preserve PendingIntent identity, current-song pinning, owner/session checks and existing action destinations.

## 3. Required regression tests

Add focused tests before building:

- MediaSession/internal ID `93` + valid displayed metadata + metadata resolver `NOT_INDEXED` → song remains identified and status is “no CELIKOM version”, not UNKNOWN.
- The same case never emits `93` as `publisherTrackId`, proposal payload ID or public Yandex URL.
- A real long public ID from a verified source remains usable and resolves to the exact same Yandex track.
- Exact-ID `APPROVED/PENDING`, signed-grant precedence and stale-revision protections remain unchanged.
- Ambiguous/conflicting metadata remains fail-closed; do not invent a Track ID.
- Suggest/Upload remain hidden when their action predicates are false; when available, each is visible without expanding the notification; Upload is shown only when `canUpload()` is true.
- OTA message wrapping is checked at narrow phone widths; footer shows `CELIKOM 100.4` without `Версия`.
- Existing updater resume/reuse, package/signer verification and install permission flow remain unchanged.

## 4. Frozen scope — do not touch

- MAINLINE-1/audio engine, decoder, source switching, playback/cache, Stop/Start internals, My Wave and audio grants.
- Server/API/catalogue schema, accounts/session, upload moderation, website/admin panel, Windows build.
- MAIN/GOLD `24025620`.
- Do not weaken FileInfo producer witnesses or strict revision joins to force an ID match.
- Do not change the public stable feed before the complete source/test/signing/approval gates.

## 5. Release and owner workflow

- Work in the established **Main** release flow. The owner signs in Main through the existing **«нот»** workflow; do not invent a different signing path.
- Current stable is 100.4 / `24025632`. If a new release is required, the next monotonic candidate is expected to be 100.5 / `24025633`; verify the version ledger and every workflow/source pin before assigning it. Never reuse or downgrade `24025632`.
- Implement the full approved batch together, run focused and shared native regressions, review the exact diff, then prepare the signed release.
- Continue through the established protected GitHub owner approval → Floki publication → independent HTTPS/hash verification.
- The phone test is **only** the built-in CELIKOM → Обновления → Проверить обновления → Скачать и установить flow on the existing installation.
- Never send a standalone APK, never ask the owner to install an APK manually, never uninstall CELIKOM or clear its data for this test.

## First actions for the next chat

1. Read the five documents listed at the top and inspect the original diagnostic TXT.
2. Reproduce the status regression in a focused test and trace the exact `93` source; distinguish internal ID from real catalogue ID.
3. Apply the minimal status-only rollback while retaining the public action/link guard.
4. Implement UI tasks 1–3 in the same batch, then run all required tests.
5. Report the exact source changes and test evidence. Do not announce success until the owner completes the in-app OTA and verifies the collapsed notification on HONOR 50.
