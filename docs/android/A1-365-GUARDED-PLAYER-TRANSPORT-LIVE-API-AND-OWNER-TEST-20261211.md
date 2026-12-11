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

## Final exported owner APK — verified CI outcome (2026-12-11)

Owner-authorized run [#48738824828](https://github.com/manufact-test/nomusic/actions/runs/48738824828) completed **SUCCESS**; JVM and module compilation passed and it produced a distinct GitHub **unpublished DRAFT** release [celikom-a1-362-owner-test-48738824828-1](https://github.com/manufact-test/nomusic/releases/tag/untagged-f9ca3b772fbc12d9e847). This is **new A1-365 source**, despite unchanged historical `A1-362` naming inside workflow and APK. Release ID `477846724`; APK asset ID `864352218`, name `CELIKOM-A1-362-NOW-PLAYING-SHADE-OWNER-TEST-HONOR50-20261211.apk`, size **71,942,124 bytes**, SHA-256 `a5020352fa9a5e0ebaded4b53dc425a6d05ae9e850f054d8e9e085cf51bdc2c5`. It includes `BUILD-PROVENANCE.json` and `SHA256SUMS.txt`; CI verified five expected assets and SHA. SOURCE COMMIT (NOT tag/main): `95fc4163ffec5df586828c99df535d897777a7a1`; additional subsequent commits are docs only.

**Crucial distinction:** native clone installed in disposable Android13; **NO_GO** remains (`METRICA_READONLY_NATIVE_MAIN_NO_GO`, main activity 0/25 resumed, no fatal crash/exit observed). The workflow explicitly used the previously owner-approved MANUAL TEST override; its SUCCESS means export/guard-compliant private owner diagnostic APK, **not** native runtime PASS. Package `pro.celikom.yandex.nativeclonelab`; installed and owner signing certificate SHA-256 pinned `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`; `owner_apk_signer_verified=true`; mode `UPDATE_EXISTING`. No HONOR testing performed; acceptance **PENDING**. Never suggest the historical A1-363 APK as replacement.

Owner should install this new APK **on top of the installed app** (no uninstall/clear data/logout), and first test the limited steps in this document. Never claim restored original, status presence, UI parity, shade or sound without owner feedback. No changes were made to global main code; the draft's `target_commitish=main` is distribution metadata only.
