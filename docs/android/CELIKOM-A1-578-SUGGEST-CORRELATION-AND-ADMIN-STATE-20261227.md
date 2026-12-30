# CELIKOM A1-578 — Suggest correlation and authoritative admin-state mapping

**Date:** 27 December 2026  
**Repository:** `manufact-test/nomusic`  
**Merged to:** `main` via [PR #176](https://github.com/manufact-test/nomusic/pull/176); APK application-source commit `220af7c610578eae9b0b65e23e2aa6e69614155b`. The only later code/test commit is `787d2e25f39ae775c13747fd18beda0835abae44` (A1-563 test guard only); subsequent main updates are documentation-only. No runtime source changed after the APK source commit.  
**Release status:** private owner-signed APK 100.44 / 24025672 built; no Stable, OTA or public publication; HONOR 50 runtime pending.

## Scope

This task covers the three remaining Android Suggest problems:
1. Some songs appear to accept Suggest while others fail or lose the active request.
2. A song can display a successful Suggest result even though no POST was made for that song.
3. The app's proposal state can disagree with the actual server/admin queue.

## Diagnostic evidence

Reviewed the complete owner-provided HONOR 50 diagnostic
`CELIKOM-A1-Diagnostics-1798388712953.txt` and both screenshots.

- `Нахуй — Зануда`: exact ID-B `1944608`; the log records a completed Suggest POST and a server-confirmed pending response.
- `Бывшая`: exact ID-B `113994077`; a Suggest ID-B wait starts, but the request later ends as `STALE_IDENTITY` after the current song changes. No POST is recorded for that attempt. This cancellation is correct and must remain fail-closed.
- `Жулики — Не будите спящих`: the log records exact current-source ID-B proof `148827378`, but no Suggest POST for this song. The screenshot nevertheless displays a successful proposal card. The UI/native response path had no per-click correlation token, allowing a delayed response to be mistaken for the currently active request.
- The API contract `docs/api/TRACK-CONTRIBUTION-STATE.md` defines HTTP 409 `track_pending` as pending audio, not a pending Suggest proposal. The previous client mapping incorrectly converted it to the proposal-pending UI state.
- The same API contract distinguishes proposal `request_status=pending` from terminal `request_status=reviewed`. The client previously folded reviewed duplicates into pending and did not block a second submit from the reviewed state.

## Changes

1. Each Suggest click carries a unique request token and the current UI identity tuple.
2. Native dispatch verifies that the clicked UI identity still matches the current native snapshot and current ID-A action identity before starting the existing exact ID-B wait. A mismatch fails closed; no ID-B proof is weakened.
3. Native POST-stage and result callbacks echo the same token and identity. WebView ignores stale stage/result callbacks without clearing a newer request's busy state.
4. Response states are separated:
   - `track_request_submitted`: new server-confirmed proposal;
   - `track_pending`: existing pending proposal;
   - `track_reviewed`: reviewed/closed proposal;
   - `track_audio_pending`: audio version pending, not a proposal receipt;
   - `track_already_approved`: approved audio, not a proposal receipt.
5. Only actual proposal states are stored as Suggest receipts. Audio-pending/approved responses trigger a fresh ID-B status read instead of creating a proposal receipt.
6. A reviewed proposal is shown as `Предложение рассмотрено` and the form does not offer a duplicate submit.

## Protected boundaries

Do not change:
- ID-A detection, identity binding or action gates.
- ID-B resolver, proof latch, Source/Period/Holder binding or exact-current-song confirmation.
- ExoPlayer/Media3, Source/Period/DataSource, FileInfo, decoder, PCM, AudioTrack, playback queue or switching.
- Backend, API, database or admin panel.
- Upload, Windows, Chrome Extension, website/FlokiNET, OTA/Update Center, signing keys/certificates or public Stable.

No backend/API contract changes are part of this task.

## Latest source-only validation after APK build

- A1-563 run [52160245796 — SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/52160245796) passed on the test-only commit; latest repeat [52161106976 — SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/52161106976) also passed after the documentation update.
- Owner workflow [52161107006 — validation SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/52161107006); `build-and-deliver` SKIPPED, so no replacement APK was created.
- It passed Android diagnostic Java-source compilation, ID-A/WebPanel/ID-B contribution regressions, pure-Java regression suites and protected ID-A/status/admin/audio boundary checks.
- Previous run 52160108995 on parent commit `a2ecf181...` failed only because its test still expected old versionCode `24025671`. The test expectation was updated in test-only commit `787d2e25...`; the authoritative rerun above is PASS.
- Owner workflow [52160108882](https://github.com/manufact-test/nomusic/actions/runs/52160108882) passed validation but skipped `build-and-deliver`; it produced no replacement APK. The valid APK remains the one from build 52158702279 below.
- No Android runtime or playback test was performed by these CI runs.

## Validation and private APK 100.44

Owner-private build [52158702279 — SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/52158702279); both required jobs succeeded. Source/JVM, Android module compile, WebPanel/current-song, ID-A/ID-B, Upload source contracts, GOLDEN integrity and signed package/provenance checks passed.

- APK: `CELIKOM-A1-497-24025672-UPDATE-CENTER-OWNER-CANDIDATE.apk`
- versionCode: `24025672`; internal version: **100.44**
- APK SHA-256: `f6c23f76d35673af4e93f176c2c1e85629acfb1f662cdae14ecd3e07dd1bd385`
- Size: **72,638,502 bytes**
- Owner signer fingerprint: `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`
- Install mode: `UPDATE_EXISTING` over 100.43; `first_install_authorized=false`; `product_release=false`.
- Artifact ID: `17995613039`.

This is package-only. `native_runtime_tested=false` and `audio_tested=false`; no HONOR 50 runtime or playback test has occurred. Install over 100.43 without uninstalling or clearing data, exercise the Suggest cases described in the README, and return the full diagnostic TXT. Do not call the issues fixed until runtime evidence confirms them. No Stable, OTA, Floki or public publication.
