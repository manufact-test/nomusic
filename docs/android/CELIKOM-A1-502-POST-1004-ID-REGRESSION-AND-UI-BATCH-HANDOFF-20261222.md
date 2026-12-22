# CELIKOM A1-502 — post-100.4 ID regression and Android UI batch handoff

**Date:** 22.12.2026  
**Repository:** `manufact-test/nomusic`  
**Current public stable:** CELIKOM **100.4** / Android `versionCode 24025632`  
**Installed device build:** confirmed by diagnostic marker `A1501_UI_TRACK_ID_GUARD_20261222` and `V24025632`  
**Status:** source correction and all three collected UI changes are implemented in draft PR #164. PR checks are running; no merge, APK build/signing, feed update or publication has been performed.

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
- Current repository `main` base for A1-502 PR #164: `36416d223caff30e6d2ece77716ebdf91af4a069`.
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

Previous message:
`Обновление готово. Завершите установку в появившемся окне.`

Implemented in PR #164:
`Обновление готово. Подтвердите установку в окне Android.`

The non-breaking spaces keep `в окне Android` together. Existing ready/retry/install behavior and the retained DownloadManager file remain unchanged.

### Task 2 — version footer

File: `NativeCelikomWebPanel.java`, method `appVersionFooter()`.

Previous footer was `Версия CELIKOM 100.4`. PR #164 changes it to `CELIKOM 100.4`, with the actual version still dynamically bound to `displayVersion()`.

### Task 3 — notification shade actions visible immediately

File: `NativeCelikomNotification.java`.

When `Предложить` and/or `Загрузить` are available, show the corresponding action(s) immediately in the collapsed notification in Android's notification shade. The user must not have to expand the notification with another tap to reveal them.

- Keep the existing availability/security checks: show only actions that are actually allowed for the current song/revision/session.
- If an action is unavailable, omit that button entirely.
- `Загрузить` remains conditional on `canUpload()`.
- PR #164 uses `Notification.MediaStyle.setShowActionsInCompactView()` for the actions that are actually added. Verify the real collapsed view on HONOR 50; do not assume the builder's expanded action row is visible while collapsed.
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

## 5. Frozen scope — do not touch

- MAINLINE-1/audio engine, decoder, source switching, playback/cache, Stop/Start internals, My Wave and audio grants.
- Server/API/catalogue schema, accounts/session, upload moderation, website/admin panel, Windows build.
- MAIN/GOLD `24025620`.
- Do not weaken FileInfo producer witnesses or strict revision joins to force an ID match.
- Do not change the public stable feed before the complete source/test/signing/approval gates.

## 6. Release and owner workflow

- Work in the established **Main** release flow. The owner signs in Main through the existing **«нот»** workflow; do not invent a different signing path.
- Current stable is 100.4 / `24025632`. If a new release is required, the next monotonic candidate is expected to be 100.5 / `24025633`; verify the version ledger and every workflow/source pin before assigning it. Never reuse or downgrade `24025632`.
- Implement the full approved batch together, run focused and shared native regressions, review the exact diff, then prepare the signed release.
- Continue through the established protected GitHub owner approval → Floki publication → independent HTTPS/hash verification.
- The phone test is **only** the built-in CELIKOM → Обновления → Проверить обновления → Скачать и установить flow on the existing installation.
- Never send a standalone APK, never ask the owner to install an APK manually, never uninstall CELIKOM or clear its data for this test.

## 4. Implementation state — PR #164 (draft, unmerged)

Branch: `fix/a1-502-public-yandex-id-ui-batch-20261222`  
PR: [#164](https://github.com/manufact-test/nomusic/pull/164)  
Base: `main` at `36416d223caff30e6d2ece77716ebdf91af4a069`.

Implemented source behavior:
- `MediaSession` ID and public Yandex Track ID are separate fields. A raw numeric `MEDIA_ID` (including `93`) is an internal snapshot key only; a public ID is extracted from a canonical Yandex URI or an independently verified source-bound ID.
- Metadata `NOT_INDEXED` produces catalogue `NONE` without any fallback query using the MediaSession ID. It does not create a public link or authorize a proposal.
- Existing FileInfo/revision joins remain strict. Conflicting canonical public URI IDs fail closed.
- The outbound request boundary in `NativeOwnerControlPlane` also requires a public ID for suggestions and song-support reports; the current-song support path reads `State.publicTrackId()` for the exact snapshot instead of sending `song.id`.
- Diagnostic `MEDIA_URI_IDENTITY` reports only a bounded source category (no raw ID, URL or media data).
- Notification actions use MediaStyle compact indexes; unavailable PendingIntents are omitted.
- OTA ready copy and compact app-version footer are updated.

Changed source/test files: `NativeYandexTrackLink`, `NativeCurrentSong`, `NativeWindowSongPresence`, `NativeCelikomWebPanel`, `NativeCelikomNotification`, `NativeOwnerUpdateCenter`, `NativeOwnerControlPlane`, `ExitCallsiteWitness`, focused Java tests and source-contract tests.

Verification status at head `ec02b992b41af7b62f50b880119143d28f01f0ac`:
- **Android source-only checks passed:** 16 strict Yandex Track ID link cases; 254 current-song/state cases; 209 metadata-first presence/status cases; all seven Python source-contract suites passed. No APK was assembled.
- Windows integration CI (no installer) is still running.
- Generic CI has one unrelated failure in `Verify Windows-only Floki stale-dispatch recovery guard`: `test_runner_guard_install_uses_private_creation_umask_only` finds `chmod` in the existing Floki maintenance workflow. That workflow/script is not changed by this PR; do not broaden A1-502 to edit it.
- No APK build, signing, owner approval, Floki publication, merge or HONOR 50 device test has been run for this PR.
- Stable 100.4 / `24025632` and MAIN/GOLD `24025620` remain untouched. `24025633` / 100.5 is only the next candidate, not an assigned build.

## First actions for the next chat

1. Read this handoff, `NEXT-CHAT.md`, the version ledger and the A1-497 OTA workflow handoff.
2. Inspect PR #164 and wait for its checks; fix only concrete failures within the approved ID/UI scope.
3. Review the diff to confirm no earlier unaccepted work was removed and no audio/server/OTA release path was changed.
4. Do not merge or build without the owner's explicit approval. If approved later, use the established owner signing and in-app OTA flow.
5. After a later approved build is installed on HONOR 50, verify that the real public Yandex ID reaches admin, that `93` is never sent or linked, and that notification actions are visible while collapsed.
