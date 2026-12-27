# CELIKOM A1-578 — Suggest correlation and authoritative admin-state mapping

**Date:** 27 December 2026  
**Repository:** `manufact-test/nomusic`  
**Work branch:** `fix/android-a1-577-suggest-receipt-identity-20261227`  
**Release status:** source-only; no APK, Stable, OTA or public publication.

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

## Validation and release hold

Run source-only Android Java compilation and the existing WebPanel, ID-A and ID-B regressions.
Do not build an APK, change versionCode, merge to public Stable, run OTA or publish.
Runtime confirmation on HONOR 50 remains required before declaring the problems fixed.
