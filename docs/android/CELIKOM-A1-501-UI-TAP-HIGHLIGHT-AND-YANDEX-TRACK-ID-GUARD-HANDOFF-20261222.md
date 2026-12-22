# CELIKOM A1-501 — 100.4 published; post-OTA regression diagnosed

**Updated:** 22.12.2026  
**Public stable:** CELIKOM **100.4** / Android `versionCode 24025632`  
**Status:** Floki publication SUCCESS; 100.4 is now confirmed installed by the owner's diagnostic. A post-OTA ID/status regression is documented in A1-502.

## POST-OTA FOLLOW-UP — 22.12.2026: 100.4 installed; ID/status regression found

The previous “HONOR 50 OTA pending” status below is superseded. The owner supplied `CELIKOM-A1-Diagnostics-1797925304534.txt`; it records build marker `A1501_UI_TRACK_ID_GUARD_20261222` and `V24025632`, confirming that 100.4 is running on the device.

The diagnostic confirms the regression described in the A1-502 handoff:

- Exact publisher-ID tracks can still return `APPROVED`.
- Metadata-only tracks are observed as `METADATA_WITH_ALBUM`, but the visible payload becomes `UNKNOWN` / `CTA_S0_U0`.
- On one metadata-only track, the metadata resolver returns `NOT_INDEXED`; a status-only fallback then returns `NONE` and is applied, but that fallback may be keyed by the short internal ID `93` and does not validate it as a public Yandex ID. `windowVersionStatus()` still reports `UNKNOWN`.
- The cause is the new public-ID early return in `NativeCelikomWebPanel.windowVersionStatus()`. It discards status already resolved from metadata when the selected song has no verified long public ID.
- Keep the public-ID guard for proposal actions and links. Never submit or link `93`. Roll back only the status-display short-circuit and separate internal MediaSession ID from public Publisher Track ID.

**Next work:** read `docs/android/CELIKOM-A1-502-POST-1004-ID-REGRESSION-AND-UI-BATCH-HANDOFF-20261222.md`. It contains the full diagnosis, exact code areas, all three collected UI tasks, regression tests and release workflow. No code/build/release change was made during this documentation handoff.

## Exact release identity

- Source commit: `a2b260d6c3bc195617a18d089a689bd2a292fffa`, branch `feature/android-main-update-center-20261220`.
- PR [#163](https://github.com/manufact-test/nomusic/pull/163) merged into `main`; merge commit `7738e40cf43cae24dbceefdd17d1f58d020fdb6f`.
- Owner build [50903954984](https://github.com/manufact-test/nomusic/actions/runs/50903954984) SUCCESS; build artifact `17482452250`.
- Independent exact APK verification [50906241284](https://github.com/manufact-test/nomusic/actions/runs/50906241284) SUCCESS; verified manifest artifact `17483930479`.
- Protected owner approval [50906531850](https://github.com/manufact-test/nomusic/actions/runs/50906531850) SUCCESS; reviewer `manufact-test`; environment `android-stable-production`.
- Floki root publication [50998848655](https://github.com/manufact-test/nomusic/actions/runs/50998848655) SUCCESS. Final log markers: `A1_497_ROOT_ORIGIN_PRIVATE_HTTPS_RECEIPT_REVERIFIED 24025632`, `A1_497_GITHUB_OWNER_DEPLOYMENT_APPROVAL_INDEPENDENTLY_VERIFIED 50906531850`, `A1_497_STABLE_OWNER_APPROVED_HTTPS_VERIFIED 24025632`, `A1_501_STABLE_PROMOTION_100_4_PASS`.
- APK: `CELIKOM-A1-497-24025632-UPDATE-CENTER-OWNER-CANDIDATE.apk`; size **72,540,198 bytes**; SHA-256 **`b495fe8277d6b7dc5e75c09ae2311b9fc8e806114f07135fd23375e473bcf3d2`**.
- Package: `pro.celikom.yandex.nativeclonelab`; persistent owner signer SHA-256 `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`; install mode `UPDATE_EXISTING`.
- Floki independently rechecked the root-owned private HTTPS receipt, the actual GitHub deployment approval, public stable manifest/feed and exact immutable + generic APK bytes. This is a real server publication, not merely a GitHub artifact or runner spool.
- The one-time Floki maintenance request was restored to the previously reviewed safe no-op after successful publication. No pending root operation remains.

## A1-501 changes included in 100.4

1. **Blue Android/WebView tap flash removed globally** with `-webkit-tap-highlight-color: transparent`; existing focus-visible feedback and button behavior are retained.
2. **Short numeric MediaSession IDs are rejected as public Yandex track IDs.** The value `93` must not become a `/track/93` suggestion or link.
3. The guard applies to the current-state ID, metadata fallback, visible catalogue status and proposal action. If a valid public Yandex ID cannot be verified, CELIKOM keeps the detected title/artist but fails closed instead of submitting a misleading ID/link.
4. Existing 100.3 updater UX remains: resume/reuse an already downloaded APK after interrupted installation, keep progress hidden before an active download, show the full-width green progress while downloading, and use plain-language installation copy.

## Frozen scope

No intended changes to the audio/playback core, My Wave, Stop/Start implementation, account/session logic, upload behavior, server/API, website/admin panel, Windows build or MAIN/GOLD `24025620`. Do not infer that the audio path was runtime-tested by CI.

## Historical pre-OTA checklist — superseded by the 22.12.2026 diagnostic

At publication time, the last pre-release diagnostic showed `V24025631` / CELIKOM 100.3. This was superseded by the later owner diagnostic, which confirms `V24025632` / CELIKOM 100.4 is installed.

1. On the existing HONOR 50 installation, open CELIKOM → **Обновления** → **Проверить обновления** → **Скачать и установить**.
2. Confirm the app reports/opens as **100.4**, the account remains connected, and existing data is present. Do not uninstall CELIKOM, clear data or install a standalone APK.
3. Tap buttons, links, inputs, selectors, checkboxes and expandable sections. Confirm the blue tap flash is gone while normal focus feedback and actions still work.
4. Re-test the exact song that previously produced ID `93`. Its title and artist should remain correct. A proposal must either use a verified public Yandex ID whose link opens that exact track, or remain unavailable rather than sending `93`.
5. Test another known track with a normal long public Yandex ID to ensure valid proposals still work.
6. Briefly test playback and Stop/Start. This is a regression smoke test only, not evidence that A1-501 changed or fixed audio behavior.
7. If any failure occurs, capture a fresh CELIKOM diagnostic TXT and the relevant screen. Diagnose the first failing stage before changing code.

## Evidence limits / open items

- Build provenance explicitly records `native_runtime_tested=false` and `audio_tested=false`. A successful signed build and server publication do not prove device OTA or live audio behavior.
- Repeated My Wave loading remains an open question; it is not proven fixed or reproduced by this release.
- The original 100.4 OTA acceptance checklist was pending at publication time. The later diagnostic confirms the update reached the device; the ID/status regression is now tracked in A1-502.
- Do not send a standalone APK. The only requested phone delivery is the built-in stable update button.

## Next-chat instruction

Read this document first, then `docs/android/NEXT-CHAT.md`, the version ledger, and the historical A1-497 distribution handoff. The immediate task is to wait for the owner's in-app OTA result and inspect any diagnostics/screenshots. Do not create another build, change the stable feed or touch the audio core without new evidence and explicit scope.
