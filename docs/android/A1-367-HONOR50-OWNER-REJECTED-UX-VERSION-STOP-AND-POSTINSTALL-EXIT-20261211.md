# A1-367 — HONOR 50 owner rejection of A1-366: do not call playback fixed

Date: 2026-12-11. Repo `manufact-test/nomusic`, branch `experiment/android-a1-metrica-init-state-observer-arm13-20261112`. Global `main` and frozen accepted audio baseline `3be79daffb46944b3a8fa7dd3f6cc72e7b61e261` must not be changed.

## Real user evidence and actions (owner screenshots 14:23–14:24; diagnostic CELIKOM-A1-Diagnostics-1796988251098.txt)

1. Android upload rights checkbox is detached/centered, file-pick tile and form spacing wrong, all action buttons seem dull. Screenshot shows detached checkbox above rights text and overgrown empty form.
2. Current song shown exactly by MediaSession, but despite actual approved substitution playing, version status is unknown/invalid; user could open Suggest/Upload and see fake Submit buttons rather than green existing-version result.
3. Stop and Restore original do nothing audible, while system messages announce "Запрошен оригинал". No immediate sound restore. This is a hard rejection, not UI-only.
4. App may forcibly close with "при обновлении приложение должно быть закрыто" 1.5–2 minutes **after successful APK installation and launch**, possibly without any button press. Do not ignore or misattribute it.

## Diagnostic hard evidence

- `CUSTOMER_CURRENT_SONG;IDENTITY;EXACT_TRACK_ID` multiple times, **song detection works**.
- `CUSTOMER_VERSION_STATUS;PRESENCE_FAILURE;INVALID_STATUS` multiple times; **server presence rejected client-side**.
- Concurrent `MAINLINE_PLAYBACK_TRACE;RESOLVE;APPROVED`, signed grant validated, range validated: **CELIKOM version exists** for current track; server resolve route is independent from presence route.
- `CUSTOMER_PUBLISHER_TRANSPORT;RESTORE;REPREPARE_REQUESTED` repeated, `MAINLINE_AUDIT_CONTROL ... PLAY_FROM_MEDIA_ID_4`. No source-switch or original acoustic proof. Dispatching MediaSession command is **not the original-audio switch**.
- Prior `EXIT_PROCESS_FAMILY USER_REQUESTED` lines are previous-process AndroidExitInfo, not a contemporaneous proof that update caused delayed closing. No updater origin from this diagnostic.
- Event export `WRITE_FAILURES_0`, `TAIL_DROPPED_EVENTS_0` for current bounded snapshot. Do not overstate completeness outside finite current-window events.

## Code root cause and narrow fixes saved

`NativeOwnerControlPlane.customerGet` calls successful callback with **empty-string error**, not null. The status reader in `ExitCallsiteWitness.refreshCustomerSongStatus` mistakenly required `error==null`, so a perfectly valid `{"status":"approved"}` could become `INVALID_STATUS` (fixed in commit `ecd97425`: accept null or empty error and parse actual JSON). This was the concrete reason duplicate green cards weren't shown.

`NativeCelikomWebPanel`: change forms to require a **verified** `none` before exposing actionable submit; for `pending` or `approved`, hide form/submit and show the actual existing-version green panel. Fail closed for unknown/checking, but let user open the read-only status panel. Fix Android CSS: direct-child 20px checkbox, flex rights row, file tile flex row, touch spacing, category-button accents; preserve untouched exact desktop extension CSS and current mobile top header. Remove fake Start/Restore operation notices from JS and Stop/Restore Toasts from Java. Static UI/JDK check passed on intermediate revision; full new-head Java/ARM CI must be confirmed before APK.

## Stop / Restore — unresolved major product issue

Desktop Chrome extension can `RELEASE_NOW` a separately created replacement <audio> element, leaving Yandex original audio running. A1 MAINLINE-1 substitutes content in publisher's **existing source**, so revoking owner grants blocks future substitution but does NOT change already-opened buffered data. `MediaSession.TransportControls.playFromMediaId` dispatch is verified in user diagnostic but **does not restore audible original**. Calling it repeatedly, or reintroducing pause/stop/blind seek, is not a fix. Need a precisely pinned and tested native same-song ORIGINAL source restoration boundary (publisher player/source/period) or equivalent safe original resume. Neither A1-366 nor current A1-367 code has passed that proof. Do not label it fixed, do not claim new test APK solves this.

## Delayed post-install app close — new issue, source not established

The old **separate** `pro.celikom.nativeprobe` app has `UpdateInstallReceiver` which intentionally `finishAndRemoveTask` after `PackageInstaller.STATUS_SUCCESS`, expected version verified. Previous owner explicitly accepted close *during* a genuinely successful update. **This is NOT automatically the reason** why the *new* `pro.celikom.yandex.nativeclonelab` launches and closes 1–2 minutes later. Current A1 clone is built from Yandex 2025 + CELIKOM native module; there is no evidence this old companion receiver is packaged in it.

Added bounded read-only diagnostics in `ExitCallsiteWitness`: `APP_INSTALL_WINDOW` (how recently APK installed, finite category) and `ACTIVITY_FINISH_CAUSE` (finite updater-shaped/vendor/CELIKOM/platform caller family). Never log raw stacks, installer paths or timestamps, never intercept/skip a genuine update or a normal Activity.finish. If the process is killed without Activity.finish, previous process exit should be read at next launch. **Root cause and actual removal of the delayed closure remain UNVERIFIED.**

## Mandatory next steps

- Confirm isolated UI + full Java compile + owner-only signed ARM13; verify **new** source SHA, signer exact existing `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`, `UPDATE_EXISTING`, draft APK and digest. A1-366 was rejected; never re-share as fixed.
- Resolve real publisher native audio original reprepare and prove source reading original bytes after Stop on HONOR 50 **before** claiming Start/Stop/Restore work. Don't trade away accepted no-lag playback.
- Reproduce/install-close issue with positive callsite/install-epoch evidence. Avoid attributing it to the old separate OTA callback without proof.
- On actual HONOR 50 owner test: verify form CSS, status `approved` and duplicate cards, admin-only diagnostic, shade, native sounds and post-install timeline. No fake submissions, uploads, support requests.

## Verified A1-367 private APK draft — 2026-12-11

Full signed export [run #48775446196](https://github.com/manufact-test/nomusic/actions/runs/48775446196) **completed SUCCESS for owner-only manual-test export**, source commit `a081217eaa65ba147a7aaf8b468b01cede69dd58`. Unpublished [DRAFT release](https://github.com/manufact-test/nomusic/releases/tag/untagged-7a4305ac597c079ccd59) tag `celikom-a1-367-owner-test-48775446196-1`, release ID `478105160`, APK asset ID `865191314`: `CELIKOM-A1-367-VERSION-FORMS-POSTINSTALL-DIAGNOSTIC-HONOR50-20261211.apk`, 71,946,220 bytes, SHA-256 `cda4c3e9480f918e79bb87f3064af0e4bad207e4e316c6efd76eaac3d392358f`. Asset set exactly APK, README-A1-367-RU.txt, A1-362-CI-RUNTIME-GATE.json (legacy internal name), BUILD-PROVENANCE.json, SHA256SUMS.txt. Signing cert `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf` verified same as owner's installed clone; `UPDATE_EXISTING` and disposable clone `INSTALLED` confirmed.

**Native truth:** `METRICA_READONLY_NATIVE_MAIN_NO_GO` persisted (not handset acceptance); explicit historical manual-test override `OWNER_APPROVED_A1_362_MANUAL_TEST_EXPORT_WITH_NATIVE_NO_GO` recorded. No acoustic original, post-install nonclosure, or UI screenshot verified on actual HONOR 50. User's A1-366 rejection remains VALID. Never call this output "full fix"; this is only read-only A1-367 diagnostics and concrete version/CSS/duplicate changes.
