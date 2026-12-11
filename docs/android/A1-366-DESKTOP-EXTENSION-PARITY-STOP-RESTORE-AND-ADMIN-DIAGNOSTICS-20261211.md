# A1-366 — desktop extension parity, safe non-pausing Stop/Restore, two-admin diagnostic checks

Date: 2026-12-11. Repo `manufact-test/nomusic`, branch `experiment/android-a1-metrica-init-state-observer-arm13-20261112`.
Audio MAINLINE-1 frozen baseline `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261` **untouched**. Global `main` code **untouched**.

## Exact owner UI contract from 11 December screenshot

Keep **existing Android first header row**: X close + green dot/CELIKOM/status. Below it, reproduce desktop `extension/popup/popup.html` and `extension/popup/popup.css`: Start and Stop as **two separate adjacent buttons**, then Return original, Upload version, Suggest song, promo/access, current track/version status, account, support, diagnostics (admin only).

Root cause of prior divergence: native `NativeCelikomWebPanel.open()` deliberately removed the canonical Stop node, MOBILE_CSS set `.primary-actions{grid-template-columns:1fr!important}`, NATIVE_JS mutated one action between Start/Stop, hid/disabled Upload/Suggest on UNKNOWN and appended a noncanonical “Повторить проверку версии” button. A1-366 reverses those decisions. Original CSS remains byte-identical to extension CSS; mobile override keeps touch sizing, rounded native WebView and existing X header. Native upload and suggest buttons now stay visible and clickable, opening correct forms after sign-in/song detection. No upload/suggestion POST can occur before a fresh `none` status and song pin/duration/rights checks. Pending/approved displays duplicates and blocks resend. This is intentionally fail-closed when status UNKNOWN.

## Playback control

Prior “Stop” called `MediaSession.TransportControls.pause()`, pausing Yandex while already buffered substituted bytes could continue after CELIKOM grants were revoked. **Wrong product semantics.** A1-366 changes `NativePublisherTransport.stop()` to the same **exact pinned publisher same-song original reprepare** route as Restore, *after* grant revocation. No `pause()`, `stop()`, blind queue skip/seek, guessed ID or new audio hooks; `MediaSession` must match exact active publisher track and advertise `ACTION_PLAY_FROM_MEDIA_ID`, or both `ACTION_PREPARE_FROM_MEDIA_ID` and `ACTION_PLAY`. Otherwise explicit fallback: user must restart current song in Yandex. These calls are **publisher requests, not proof of actual original bytes or continuity**; real HONOR 50 listening test required. The same source can remain buffered until publisher reprepare actually happens; do not claim acoustic PASS.

## Diagnosis and privacy

Original `NativeDiagnosticAccess` has exactly **two legacy SHA-256 email allowlist entries**; this is *not* based on arbitrary locally entered account email. Native control independently fetches authenticated `GET /api/v1/auth/me` (active user id + matching email hash), fails closed on network/session failure, and rechecks immediately at export. In A1-366 the UI hides “Сохранить диагностику” on sign-out/account email change, rechecks after sign-in and only delivers initial admin visibility **after WebView's page is ready**. Ordinary users still see the CELIKOM floating entry, but not admin TXT export.

Read-only version status endpoint verified to exist; `invalid_status` label is shortened to “Не удалось уточнить наличие версии CELIKOM” (not falsely “none”). Additional finite-code diagnostic events `PRESENCE_FAILURE` or `PRESENCE_OK` help understand device behavior without track identifiers, email, tokens or response bodies. No user request/upload/support ticket sent in tests.

## Build and verification

- Isolated Android UI + JDK diagnostic policy workflow [#48767813202](https://github.com/manufact-test/nomusic/actions/runs/48767813202) **SUCCESS** on source `0559e4cb4d5125255656e328c341da5b351c14d3` (CSS parity, two-button DOM, JS syntax, native server re-check, contributor guards).
- Full module compile #48767813218 and x64 checks were **in progress/queued** as of this doc; inspect fresh run output before calling build compiled.
- Packaging workflow changed **delivery filename only** to `CELIKOM-A1-366-EXTENSION-PARITY-HONOR50-OWNER-TEST-20261211.apk`, with `README-A1-366-RU.txt` copied from `docs/android/A1-366-OWNER-HONOR50-TEST-INSTRUCTIONS-RU.txt`. The native signed build input remains named A1-362 inside legacy build script; signed binary unchanged by rename. Existing persistent owner signer and `UPDATE_EXISTING` mandatory.
- Owner authorizes **one private replacement APK**, no production release. Export requires exact [export-mainline-1] [owner-approved-a1-362-test] marker; the latter is the legacy explicit manual-arm13-NO_GO exception and **must not** be represented as runtime PASS. Release is draft only; source SHA, signer, digest, gate and 5 assets must be verified before sending owner link.

## Owner's test

Install APK **over existing HONOR 50 CELIKOM clone**, no uninstall/data clearing/account reset. Check both separate Start/Stop, Yandex uninterrupted original after Stop/Restore, version status, Upload/Suggest open panels and permission gates, account, support, floating panel stability, shade. “Сохранить диагностику” should appear for only the two verified admin users and only as a button inside popup; ordinary signed-in accounts must not see it. No actual support/suggestion/upload POST without owner explicit intent. See `A1-366-OWNER-HONOR50-TEST-INSTRUCTIONS-RU.txt`. Sound, source reprepare, notification and authenticated API remain **HONOR 50 UNVERIFIED** until owner reports.
