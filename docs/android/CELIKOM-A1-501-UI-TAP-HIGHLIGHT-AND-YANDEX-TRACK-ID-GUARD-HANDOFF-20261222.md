# CELIKOM A1-501 — UI tap highlight and Yandex track ID guard

**Date:** 22.12.2026  
**Candidate:** CELIKOM 100.4 / Android `versionCode 24025632`  
**Status:** source changes prepared; owner-signed candidate and device OTA verification are pending.

## Baseline

- Current stable before this task: CELIKOM 100.3 / Android `24025631`.
- Latest device diagnostic supplied during this task reports `V24025631` and marker `A1499_UI_20261221`.
- The user confirms the current-song title and artist are correct, but one submitted suggestion displayed Yandex track ID `93`; its generated Yandex Music link opened a different performer.
- Existing owner signer, package and update feed remain unchanged. The next candidate is an in-place update only; do not uninstall, clear app data or install a private APK manually.

## A1-501 changes

1. **Tap highlight:** apply `-webkit-tap-highlight-color: transparent` globally to all WebView elements. Existing focus-visible styling and control behavior remain intact.
2. **Public Yandex ID guard:** a short numeric MediaSession token such as `93` must not be exposed as a public `/track/{id}` key. The customer panel now accepts only 5–24 digit public IDs for status/action submission. It applies the guard both to the current-state ID and to the metadata-status fallback.
3. **Fail closed:** if the metadata resolver supplies a valid public ID, that ID remains usable. If no valid ID can be verified, CELIKOM keeps the detected title/artist but does not submit a proposal with the short ID or create a misleading link.
4. **OTA UX retained:** resumable DownloadManager reuse, hidden progress before active download, and plain-language install copy are already present in 100.3 and must remain unchanged.

## Explicitly unchanged

- Audio playback/replacement core, My Wave, Stop/Start implementation, account/session logic, upload behavior, server/API, website/admin panel, Windows build and MAIN/GOLD `24025620`.
- No backend link-format workaround: the root issue is the identifier passed into the suggestion record, not the admin link template.

## Validation required before release

- Source-scope gate remains based on accepted `24025620` source and must pass on `feature/android-main-update-center-20261220`.
- Owner build must produce exactly one persistent-owner-signed APK at `24025632`, verify the package/signer and `UPDATE_EXISTING` contract, and retain a private build artifact only.
- Protected owner approval and Floki root publication are separate steps. Do not change the public stable feed until the exact candidate SHA and approval are verified.
- The user must receive the update through CELIKOM → Обновления. Do not send a standalone APK for manual installation.

## User acceptance checklist

1. Update from the installed 100.3 through the in-app **Обновления** button. Confirm the footer shows **100.4**, the account remains connected and existing data is present.
2. Tap buttons, links, inputs, selectors, checkboxes and expandable sections. The blue tap flash should be gone; focus-visible feedback should still work.
3. Re-test the same song that previously produced ID `93`. Title and artist must remain correct. A suggestion must either use a long, verified Yandex ID whose link opens that exact track, or remain unavailable rather than sending `93`.
4. Test another known track with a normal long Yandex ID; its suggestion and link should still work.
5. Check the existing updater behavior: progress is hidden before a download starts; after an interrupted install, the already downloaded file can be reused; install wording remains plain and understandable.
6. Do a short normal playback and Stop/Start smoke test. No broader audio behavior is claimed as changed by A1-501.

## Version and release safety

- 100.3 / 24025631 remains the current stable release until the new candidate passes all checks and the protected promotion is approved.
- 100.4 / 24025632 is the next monotonic candidate. Never downgrade an installed package or change the persistent signer.
- The in-app OTA is the only requested delivery path for the user's phone.
