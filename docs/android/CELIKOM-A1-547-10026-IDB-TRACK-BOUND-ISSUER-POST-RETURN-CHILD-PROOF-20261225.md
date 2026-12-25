# CELIKOM A1-547 — ID-B exact-track issuer binding and post-return Child proof

Date: 2026-12-25  
Branch: `main`  
Source candidate commit: `3a1b3a85435b4626d32373e29800770804b95855`  
Release-preparation commit: `fdaa5b5feffa088dfafbcbaa4f61f52bf8a30811`  
Candidate VersionCode: `24025655`  
Public stable remains: CELIKOM 100.26 / VersionCode `24025654`.

## Current status

## Current release checkpoint — 100.27 public and device acceptance pending (2026-12-25)

- **PUBLIC STABLE: CELIKOM 100.27 / `24025655`**, package `pro.celikom.yandex.nativeclonelab`, `UPDATE_EXISTING`; APK size 72,585,254 bytes; SHA-256 `09ff4eca3389496d4e90e3102fa5e0e5cf14210ddecadfe5b933c00b01c88620`; persistent owner signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- Public URLs: [Stable feed](https://celikom.com/updates/android/a1-stable.json), [Stable APK](https://celikom.com/downloads/android/CELIKOM-Android-stable.apk).
- **All SUCCESS:** source/JVM [51751457878](https://github.com/manufact-test/nomusic/actions/runs/51751457878); signed build [51751457940](https://github.com/manufact-test/nomusic/actions/runs/51751457940); exact APK verify [51752304887](https://github.com/manufact-test/nomusic/actions/runs/51752304887); isolated Floki stage [51752401391](https://github.com/manufact-test/nomusic/actions/runs/51752401391); protected owner approval [51752501626](https://github.com/manufact-test/nomusic/actions/runs/51752501626); Floki root publication and public HTTPS APK/feed verification [51757838058](https://github.com/manufact-test/nomusic/actions/runs/51757838058). No rebuild or re-sign after approval.
- Approval marker on main pins version 24025655, exact APK SHA, source run 51751457940 and owner approval run 51752501626. Root validated trusted main mirror `9edb0c2360c5b4758ea5757e8b531a0720eda26f`, exact metadata and public bytes.
- **NEXT: POST-RELEASE / HONOR 50 DEVICE ACCEPTANCE.** Use CELIKOM → Обновления → Проверить обновления → Скачать и установить. Do not manually install the APK, uninstall CELIKOM, or clear app data. After OTA, test login and Start/Stop, then «Моя волна» across several different tracks; send a fresh TXT with `WINDOW_BUILD_VERSION=V24025655`.
- Not yet proven: installation on HONOR 50, runtime behavior on device, `idb_complete=YES`, or exact ID-B on consecutive real tracks. HTTPS publication is not device acceptance.
- **Do not touch:** ID-A, song detection/substitution/status/buttons, audio/ExoPlayer/Media3/decoder, MAIN/GOLD `24025620`, production FileInfo, Update Center internals, auth/account, API/server/admin, Windows, extension, website/CMS, signing/Floki infrastructure, A1-514. ID-B remains read-only. Wait for fresh phone TXT before further code/build/release work.

---

## A1-547 changes

1. FileInfo issuer evidence can be retained against the exact in-memory Track object discovered from a unique original creator WrapperBirth. The association is by object identity, not by a broad timestamp window.
2. When the original successful source setter does not expose its publisher ID, ID-B may use the exact Track-bound FileInfo issuer only after the existing source-setter tuple and all same-period/source/child/prepared-DataSource references are proven.
3. The ID-B Child proof gets a post-return retry when the historical setter tuple is still exact. The retry occurs before the legacy current-generation gate and does not change that gate.
4. Diagnostics now expose the ID-B setter source and source-setter frame status, plus pre-call/post-return Child proof phase and exact object tokens.

## Acceptance remains strict

The only accepted result is still the exact equality:

`Track.default == creatorKey == setterId`

The original signed Track metadata must also agree. Missing, conflicting, stale, or mismatched evidence remains rejected/incomplete. No MediaSession, UI, display-metadata, surrogate, adjacent-track, or time-only fallback is introduced.

## Protected scope

ID-A, song detection, playback, ExoPlayer/Media3, audio, substitution, production statuses/actions, Update Center/OTA, authentication, API/server/admin, Windows, browser extension, website/CMS, signing/Floki infrastructure, MAIN/GOLD baseline `24025620`, and separate A1-514 first-install work remain untouched.

ID-B remains read-only. No UI/API/admin integration is authorized by this source change.

## Validation

- A1-544 core ID-B witness compile/JVM checks: PASS (run `51692118769`).
- A1-545 source-only checks, including protected A1-495 audio baseline normalization: PASS (run `51692118715`).
- Private target-generator/full-diff validation for the release-preparation commit: in progress at handoff.
- Candidate build, independent APK verification, owner approval, Floki-root promotion, and HONOR 50 OTA acceptance remain separate required stages.

## Next action

Wait for the private owner workflow to finish. The owner must review and approve the protected deployment. After approval, complete the standard A1-497 release procedure, verify the exact public APK/feed bytes, then install through OTA on HONOR 50 and capture a fresh diagnostic TXT with several consecutive tracks.

Do not publish, promote, or integrate ID-B before the owner approval and device acceptance.
