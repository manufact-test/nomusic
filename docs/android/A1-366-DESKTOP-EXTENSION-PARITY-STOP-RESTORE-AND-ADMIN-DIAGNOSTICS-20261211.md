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

## Verified A1-366 private owner APK draft — 2026-12-11

Owner-authorized full CI [run #48768336159](https://github.com/manufact-test/nomusic/actions/runs/48768336159) **SUCCESS for guarded private export** from exact source `02e4b0208b578e320d1a8aa95aade9c938b6fdd7`, after strict JVM contract and native build. Release [celikom-a1-366-owner-test-48768336159-1](https://github.com/manufact-test/nomusic/releases/tag/untagged-9f8ca6b2762ba0b17943) created as **DRAFT**, release ID `478056518`, not a product publication. New APK asset ID `865021798`: `CELIKOM-A1-366-EXTENSION-PARITY-HONOR50-OWNER-TEST-20261211.apk`, size **71,942,124 bytes**, SHA-256 `57c2d1e5727d323a26185154cb9b4e6b83df04bebe0387fe47bec38b4ce3e08e`. Assets include A1-366 README, runtime-gate JSON (retains historical A1-362 internal name), BUILD-PROVENANCE.json and SHA256SUMS.txt. CI verified exact five-asset set, SHA-256 against local bundle and provenance source_commit.

**Native truth:** automated `METRICA_READONLY_NATIVE_MAIN_NO_GO` persisted: 0/25 foreground resumed observations, no observed fatal/exit; thus owner-approved **manual phone test override** `OWNER_APPROVED_A1_362_MANUAL_TEST_EXPORT_WITH_NATIVE_NO_GO` was recorded. This workflow SUCCESS must **NOT** be interpreted as runtime PASS or acoustic proof. Disposable clone installed; `owner_apk_signer_verified=true`; signer cert SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`, matches expected existing installed signature, package `pro.celikom.yandex.nativeclonelab`, install **UPDATE_EXISTING** (no fresh install). No account reset, real HONOR 50 use, uploads, support requests or music assertions performed.

**Owner HANDSET acceptance remains PENDING.** Focus: two adjacent Start/Stop, no Yandex pause, real original after Stop/Restore, authenticated version presence and working Suggest/Upload forms, two-admin diagnostic only, popup/shade stability. Never redistribute historical rejected A1-363 or A1-365 APK.
