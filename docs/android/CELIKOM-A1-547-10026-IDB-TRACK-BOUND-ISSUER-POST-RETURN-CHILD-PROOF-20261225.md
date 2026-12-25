# CELIKOM A1-547 — ID-B exact-track issuer binding and post-return Child proof

Date: 2026-12-25  
Branch: `main`  
Source candidate commit: `3a1b3a85435b4626d32373e29800770804b95855`  
Release-preparation commit: `fdaa5b5feffa088dfafbcbaa4f61f52bf8a30811`  
Candidate VersionCode: `24025655`  
Public stable remains: CELIKOM 100.26 / VersionCode `24025654`.

## Current status

## Current release checkpoint — exact artifacts (2026-12-25)

- **Public Stable remains** CELIKOM 100.26 / `24025654`. A1-547 is a private **`24025655` / UI `100.27` candidate**, not published or device-tested.
- **Build source commit:** `1cee1ea8817d4715f58c7b3b6e196602671ed43a`, branch `main`, package `pro.celikom.yandex.nativeclonelab`, install mode `UPDATE_EXISTING`.
- **APK SHA-256:** `09ff4eca3389496d4e90e3102fa5e0e5cf14210ddecadfe5b933c00b01c88620`; persistent signer `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`.
- **Exact successful pipeline:** source/JVM [51751457878](https://github.com/manufact-test/nomusic/actions/runs/51751457878); owner signed build [51751457940](https://github.com/manufact-test/nomusic/actions/runs/51751457940); independent APK verification [51752304887](https://github.com/manufact-test/nomusic/actions/runs/51752304887); isolated Floki CI stage [51752401391](https://github.com/manufact-test/nomusic/actions/runs/51752401391).
- **Protected owner approval request:** [51752501626](https://github.com/manufact-test/nomusic/actions/runs/51752501626), preflight SUCCESS, production environment job WAITING for owner **Review deployments → Approve and deploy**. Do not manually approve, alter marker, or start a duplicate request.
- **After approval:** root promotion on protected branch is still required, followed by public exact SHA/HTTPS/feed checks, root cleanup/timer audit and owner-only HONOR 50 OTA acceptance. No ID-B correctness claim before fresh TXT `WINDOW_BUILD_VERSION=V24025655`.
- **Do not touch:** ID-A, detection/substitution/status/buttons, audio, production FileInfo, MAIN/GOLD `24025620`, Windows, support API/admin/server, website, auth, Update Center internals, A1-514 first-install. Read-only ID-B only.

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
