# CELIKOM A1-405 — owner evidence for unified 24025562 (HONOR 50, 17.12.2026)

**Status:** STATUS CASES OBSERVED; NOT ACCEPTED. **Audio runtime:** not asserted audible by this screenshot+TXT report. **Code scope:** evidence record only, no source changes.

## Source and retention

Owner provided one raw diagnostic TXT and three original screenshots to the conversation. The raw TXT **must remain outside Git**, because it may contain account/device telemetry. These sources are retained as conversation attachments; this document preserves the bounded, privacy-safe findings for handoff.

- Raw filename: `CELIKOM-A1-Diagnostics-1797491768867.txt`
- Raw SHA-256: `6d724acbd9034f3ef5cebc045f5197c5454c6dfb864890902da676c3790c917a`; length 350895 bytes, 3143 lines. SHA identifies the owner's source file but is not a storage location.
- Original screenshots: `Screenshot_20261217_101530.webp` (Dima Bilan My Wave), `Screenshot_20261217_101550.webp` (approved «Как в 2010»), `Screenshot_20261217_101606.webp` («Хлоп-хлоп»). All provided in same owner turn. Do not copy them into Git.
- The diagnostic includes `WINDOW_BUILD_VERSION` reason `V24025562` (e.g. lines 554, 760, 953, 1095), establishing version.
- Diagnostics were generated with bounded prefix/tail capture; session reported `TAIL_DROPPED_EVENTS_0` and `TRUNCATED_EVENTS_0` (file line 1157).

## Owner-visible outcomes, screenshot-verified

1. **«На берегу неба» — Дима Билан («Моя волна»)**: “Песня пока не найдена в каталоге CELIKOM”. Both **Загрузить версию** and **Предложить песню** disabled. Owner expects the extension-style “version absent -> upload/suggest enabled” experience, but current result cannot prove Yandex Publisher Track ID, so no honest `NONE` or actionable ID is available.
2. **«Как в 2010» — Татем, Ямыч Восточный Округ**: “Версия песни CELIKOM доступна для подмены”, both CTAs correctly disabled. No explicit owner auditory confirmation in this new message.
3. **«Хлоп-Хлоп» — Птаха, GUF**: “Песня пока не найдена в каталоге CELIKOM”, both CTAs disabled even though the catalog previously recorded approved Yandex service_track_id `42498648` with title `Хлоп-Хлоп`, artist `GUF, Птаха`, album `Город дорог`, duration `163360` ms.

## Exact diagnostic results (no guessing)

- Owner's latest displayed «Хлоп-хлоп» corresponds to **revision 5, corr=36**, `WINDOW_IDENTITY_AUDIT=METADATA_WITH_ALBUM`, actual `duration_ms=163360`.
- Its `METADATA_FIELD_AUDIT` result is `K42498648_T1_A0_L1_D1_E0` (file line 1117). Thus the Android title, album and duration match the saved known-catalog reference, **artist does not**. Screenshot displays `Птаха, GUF`; saved catalog artist is `GUF, Птаха`. This is a proved artist-order mismatch, **not** absence of album. `METADATA_HTTP_RESULT=UNKNOWN`, `reason=NOT_INDEXED` (line 1118); `WINDOW_STATUS_APPLY=APPLIED`; `CTA_S0_U0` (line 1122).
- The approved control «Как в 2010» corresponds to **revision 4, corr=30**, `duration_ms=177240`, `METADATA_HTTP_RESULT=APPROVED`, `WINDOW_MATCHED_ID=VERIFIED`, `WINDOW_STATUS_APPLY=APPLIED`, `CTA_S0_U0` (file lines 953–980). This confirms the metadata resolution path can return a trusted catalogue ID. It does NOT prove the audio is audible from status alone.
- Earlier unmatched songs in this log are **rev 2 / corr=17 / duration_ms=242980** (twice) and **rev 3 / corr=24 / duration_ms=208690**, both `METADATA_WITH_ALBUM` → `HTTP JSON RESPONSE` → `UNKNOWN/NOT_INDEXED` → `APPLIED` → `CTA_S0_U0` (lines 604–661 and 765–787). The TXT intentionally does **not** expose raw titles, so exact mapping of rev 2 vs rev 3 to visible Bilan screenshot must not be asserted.
- `METADATA_FIELD_AUDIT=K42498648_T0_A0_L0_D0_E0` on these earlier unrelated songs is **not** their own mismatch diagnosis: the same historical «Хлоп-хлоп» reference is used as a comparator on every NOT_INDEXED metadata response.
- Owner's complaint is correct: My Wave track with no CELIKOM version is currently indistinguishable from an unindexed metadata mismatch; `NOT_INDEXED` is an unverified **UNKNOWN**, not a true **NONE**. UI text changed in 24025562, but CTA behavior remains blocked by the required verified ID contract.

## Architecture cause and guardrails

- Android `NativeWindowSongPresence` currently gets the chosen MediaSession metadata, then `server/src/Application/TrackUploadStatusService.php::resolveMetadata` matches `HEX(title)`, `HEX(artist)`, `HEX(album)`, and duration within ±1500ms, only against **already indexed tracks**. Missing row returns `UNKNOWN/NOT_INDEXED`.
- `state(service,trackId)` can return `NONE` if a **verified publisher service_track_id** exists but no active replacement; the extension uses an authoritative Yandex track ID. Android metadata fallback has no such ID for a truly absent catalogue row.
- Confirmed in server source: `TrackRequestService::submit` accepts a validated Yandex `track_id` and can create a pending request even when `tracks` lacks that row; `UploadService::upload` calls `LibraryManagementService::addTrack` after validation to create a missing `tracks` record when uploading. The server already supports the extension-style future workflow for absent songs once a **verified current Yandex track_id** is supplied. Therefore **do not alter production DB/server to solve My Wave**; fix trustworthy Android identity acquisition first.
- For «Хлоп-хлоп» server's saved artist order disagrees with the MediaSession artist order; the exact four-field lookup cannot match.
- No local/variant-3 alias index, no reverse-order or lowercasing artist guess, no fake known-track shortcut, no MediaSession song.id as Publisher ID; NEVER convert `NOT_INDEXED` to `NONE` or unlock CTA without a verified catalogue ID. Do not change audio/source setter/renderer/FileInfo/Cipher/Account/Passport/A1-404/production server/DB/payment/original Yandex.
- Next technical decision requires proof of a **status-only authoritative current-publisher ID** (same strength as extension's verified ID) or an explicitly approved separate catalog metadata normalization process. Existing FileInfo request's publisher ID cannot be assumed to belong to the MediaSession revision: diagnostic repeatedly shows `FILEINFO_BIND ... STRICT_JOIN_STALE` / `NO_UNIQUE_CURRENT_REVISION_CANDIDATE`.
- Do not ask the owner to repeat the three-song experiment or install another diagnostic-only APK: the needed evidence is here. Audit options against existing source and integration tests before any single next APK.

**Owner requested:** two status problems together, one testing pass, no audio regression.


## Owner correction and status-only implementation (17.12.2026)

The owner correctly challenged the assumption that a new song-identity source was needed. Source inspection established that the existing CELIKOM screen already receives the current song from the selected active Yandex MediaSession:

- `ExitCallsiteWitness.currentSongMetadata()` reads `METADATA_KEY_MEDIA_ID`, `METADATA_KEY_MEDIA_URI`, `TITLE`, `ARTIST`, `ALBUM`, and `DURATION`.
- `NativeCurrentSong.Metadata.from()` validates the ID/URI through `NativeYandexTrackLink.trackId()`; the resulting `Snapshot.id` and the metadata are the exact current-song data already displayed by the CELIKOM panel.
- `NativeCelikomWebPanel.publishSongState()` sends those existing values to the same UI. No second detector or new data source is required.
- The previous status gate used a separate exact Publisher ID or strict metadata-resolved catalogue ID and did not use the already-present current-song ID when metadata lookup returned NOT_INDEXED. That was the unnecessary split the owner identified.

**Status-only correction:** keep the existing precedence and known-good behavior: (1) exact source-bound Publisher ID, if present; otherwise (2) strict four-field metadata resolver. A unique metadata result keeps its verified catalogue ID and status, so «Как в 2010» APPROVED is not bypassed. Only a definitive `NOT_INDEXED` result triggers a status GET using the canonical current-song ID already in the active snapshot. Only an exact `NONE` response enables the existing Suggest/Upload CTAs. Ambiguous metadata, HTTP errors, stale revisions, account changes and older callbacks remain fail-closed. The fallback is status/action-only; it is not used for audio grants, FileInfo prefetch, source setter, renderer, reselect or playback.

- Source implementation commit: `98fc50ef8b533cddca74d1d71cc0a5b39c618c28`.
- Test/contract commit: `dc6a9ad0597c8c3bdeb8d632c917c58f8cdba55f`.
- Test-only workflow [50003000516](https://github.com/manufact-test/nomusic/actions/runs/50003000516): **SUCCESS** — PHP status contract, Java state tests, WebPanel renderer, HTTP→Java Presence/CTA→embedded JS integration, retained A1-392/393/396/397 and privacy/owner-artifact contracts.
- Android source compile workflow [50002197569](https://github.com/manufact-test/nomusic/actions/runs/50002197569): **SUCCESS**. **Owner APK 24025563 was built successfully** in workflow [50003206896](https://github.com/manufact-test/nomusic/actions/runs/50003206896), artifact 17092189410; HONOR 50 runtime acceptance remains pending.
- No audio/source-setter/FileInfo/Cipher/renderer/Account/Passport/production server/DB changes.


## Owner APK 24025563 build record

- Workflow [50003206896](https://github.com/manufact-test/nomusic/actions/runs/50003206896): SUCCESS; exactly one APK in artifact `17092189410`.
- Direct APK SHA-256: `101961d91b1965d739239dc8026968586344a0e84030490a9d272244d31374c3`; size 72,019,948 bytes.
- Package `pro.celikom.yandex.nativeclonelab`; versionCode 24025563; owner signer SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`; UPDATE_EXISTING over 24025562.
- Build provenance explicitly says `audio_tested=false`, `native_runtime_tested=false`, `product_release=false`. Redroid guest APEX/infra failure occurred before install; owner phone test is still required.


## Owner result after the 24025563 candidate (17.12.2026)

The owner reports that after receiving the 24025563 candidate:
1. An ordinary song with no CELIKOM version in «Моя волна» correctly shows NONE and enables Suggest/Upload.
2. An already-approved CELIKOM song found in «Моя волна» / «Наши песни» is correctly recognized and keeps both actions disabled.
3. «Хлоп-Хлоп — Птаха, GUF» still shows «Версия песни CELIKOM ещё не загружена» with both Suggest and Upload enabled. The supplied screenshot shows the incorrect NONE state. The screenshot has no visible build marker; by conversation sequence this is the owner result after delivery of 24025563. No new diagnostic TXT from this candidate is attached yet.

This is the exact false-positive risk introduced by using `NativeYandexTrackLink.trackId(songId)` as the status/action fallback after metadata `NOT_INDEXED`: the fallback is enough for the owner's ordinary missing My Wave song, but on «Хлоп-Хлоп» the strict metadata resolver misses the known approved row because of the artist-order mismatch already proven above. The screenshot's NONE/active-CTA state is consistent with the fallback result; exact request/response is not trace-confirmed without a new diagnostic.

**Do not press Suggest or Upload for «Хлоп-Хлоп» in the current candidate.** The fallback ID is passed to the existing action path and could create an incorrect/duplicate request or upload association.

Next fix is narrowly scoped to the existing status metadata resolver: after raw + NFC/NFD exact variants return NOT_INDEXED, try one additional exact query with only the order of exactly two non-empty comma-separated artist components reversed (`Птаха, GUF` → `GUF, Птаха`). Preserve exact title, album, duration and case. The server still enforces exact four-field match and one unique catalogue row. If it returns approved `42498648`, use the verified server ID and close both CTAs; if it returns NOT_INDEXED, keep the current ID fallback so the missing My Wave scenario continues to work. Ambiguous, conflicting, stale and network-error results remain fail-closed. No production server/DB change, no broad permutations, no synthetic success fixture, no audio changes.
