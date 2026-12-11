# A1-365 — guarded publisher transport, live version-status route, one private owner-test

Date: 2026-12-11. Branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`.
Entry HEAD `0a79d519b37da6fb03a6e6deb8deff544f973ec3`.
Owner-accepted frozen audio `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261` — untouched.
Repair source `f6c126971f710085f6e58e28e6a625cae970c171`.
Owner-approved single draft build source `1381e075d24f68fff48e0c4eb00440ced2468739`; run [#48738662153](https://github.com/manufact-test/nomusic/actions/runs/48738662153) (runtime conclusion pending at document creation).

## Key owner rejection

A1-363 APK is REJECTED and is not to be handed over. Stop/Restore previously both called owner `control.stop()`, revoking future CELIKOM grants only while already buffered alternative audio could continue. Android notification duplicate text and version status UNKNOWN; UI previously patched but not handset-tested.

## Actual repair code, not claimed phone PASS

1. New `NativePublisherTransport.java`: selects only the exact active publisher `MediaSession` with matching observed current Yandex track ID. `Stop` revokes future CELIKOM grants and then dispatches publisher `pause()` (or `stop()` if pause unavailable) only when that action is explicitly advertised by `PlaybackState`. This asks publisher to stop audible playback now; whether the publisher actually obeys is not yet proven on HONOR 50.
2. `Restore` is separate. First revoke CELIKOM grants, then only if `MediaSession` advertises `ACTION_PLAY_FROM_MEDIA_ID`, and the session's current exact `MEDIA_ID` equals pinned current-song ID, dispatch `playFromMediaId(rawMediaId,null)`. **This is a request for publisher reprepare, NOT proof of original bytes on phone.** Never use blind skip/seek, anonymous media keys, cached prefetch, or source/decoder patch. If no exact supported action is available, show the user that he must restart the song in Yandex.
3. `NativeCelikomWebPanel`: Restore feedback describes request honestly, avoids duplicate notices. Existing extension DOM/CSS and own mobile overrides retained. Start/Stop remains a single stateful toggle.
4. `NativeCelikomNotification`: removed duplicate BigText song block. Existing setOngoing(false), soundless low-importance channel, state-based cancellation and exact-track action gate unchanged.
5. Tests: `.github/workflows/android-a1-account-ui-security-contract.yml` asserts stop/restore separation, publisher exact-song gates, no skip/seek, notification dismissal/one song line. Isolated run [#48738454406](https://github.com/manufact-test/nomusic/actions/runs/48738454406) and [#48738551271](https://github.com/manufact-test/nomusic/actions/runs/48738551271) **PASS** for their respective commits.

## Live deployed API evidence

Read-only CI [#48738572797](https://github.com/manufact-test/nomusic/actions/runs/48738572797): unauthenticated GET to actual `https://api.celikom.com/api/v1/tracks/version-status?service=yandex&track_id=1` returns **401**; nonexistent control route returns **404**. Hence the deployed presence endpoint is distinguishable and requires authentication, consistent with `server/src/Application.php` and extension's `auth-broker.ts`. NO user account/track, credential, upload, ticket or data was sent. **This does not prove authenticated 200/none/pending/approved on owner phone.** Preserve fail-closed UNKNOWN and all rights/entitlement gates until device authenticated request is tested. Do not deploy server without owner authorization.

## CI/private APK contract

The owner already authorized one new private install-over-existing APK. A1-365 owner workflow has `[export-mainline-1]` and `[owner-approved-a1-362-test]` tokens with existing signer, package identity and `UPDATE_EXISTING` only. GitHub run [#48738662153](https://github.com/manufact-test/nomusic/actions/runs/48738662153) must pass JVM/scoped compile, native gate or recorded manual exception, persistent signer, and draft/provenance checks before a download exists. The workflow retains historical A1-362 file naming; **distinguish this source by `BUILD-PROVENANCE.json` source_commit `1381e075...` and unique run ID/tag, NEVER by filename**. Do not provide rejected old run #48668332616. Global `main` code untouched; delivery-only draft target `main` is metadata, not merge.

## Owner HONOR 50 one-song smoke, only after APK exists

Install atop same existing CELIKOM clone without uninstall/clear data/logout/duplicate Yandex.
Use a single known song: Start -> audible CELIKOM, Stop -> Yandex playback paused; resume -> note whether remaining cached CELIKOM returns; Return original -> observe whether Yandex requests re-open and real original audio. Check C panel Start/Stop label, rounded corners, font size, version-status and retry; compare song to native Yandex and CELIKOM shade, then Next once. Check shade swipe/dismiss, no duplicate title, action gating, support form/keyboard and report preview WITHOUT sending real request/upload/suggestion. Account remains untouched. CI SUCCESS is not device GO. Log any unsafe or unsupported Restore as explicit NO_GO, never manufacture success.

## Remaining uncertainties

- `playFromMediaId` availability and true publisher source reprepare on actual HONOR 50 **UNPROVEN**. The Android media controller API accepts a request but does not acknowledge acoustic success; no automated unit test may substitute a real device.
- Server authenticated `version-status` response and reason for earlier UNKNOWN on phone **UNPROVEN**. 401/404 negative control narrows deployment issue; handset read-only diagnostics are needed.
- Device UI parity and notification teardown on HONOR 50 **UNPROVEN**.
- No new APK existed at this document's creation. Check workflow status before changing that fact.

No production server deploy, billing, payments, account reset, audio baseline, source admission, FileInfo, Cipher, Codec, AudioTrack, or global `main` changes.
