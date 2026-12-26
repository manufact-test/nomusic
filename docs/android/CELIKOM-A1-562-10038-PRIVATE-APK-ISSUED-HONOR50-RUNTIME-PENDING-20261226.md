# CELIKOM Android — A1-562 / 100.38 private APK issued; HONOR 50 runtime pending

**Status:** the narrow Creator→Flow ID-B correction is built into a private owner-signed APK and delivered to the owner. **This is not a public release.** Public Stable remains 100.31 / versionCode 24025659. Device installation/runtime has not yet been confirmed by the new HONOR 50 diagnostic. Next chat must wait for the TXT and analyze it before changing code or building anything else.

## Exact APK

- File: `CELIKOM-A1-497-24025666-UPDATE-CENTER-OWNER-CANDIDATE.apk`
- Product label: CELIKOM 100.38
- Package: `pro.celikom.yandex.nativeclonelab`
- versionCode: `24025666`
- Upstream Yandex versionName: `2025.10.4 #120.1gpr`
- Size: **72,609,830 bytes**
- SHA-256: `1408d3e30b803eb1b7e2c3bfe966fa0b0adaa1b44fa3d28c3d90c2dc7e7f6706`
- Owner signer SHA-256: `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`
- Build provenance: `owner_signer_verified=true`, `install_mode=UPDATE_EXISTING`, `first_install_authorized=false`, `product_release=false`, `distribution_only=true`.
- APK Signature/package/version verification and final provenance gates passed in the owner-private workflow. The extracted artifact APK SHA-256 was independently recomputed and matches the embedded `SHA256SUMS.txt`.

## Build provenance

- Repository: `manufact-test/nomusic`, branch `main`.
- Product/source commit used by the build: `932e1396da0f8c0a3cf7d011d7e4bdcf29f2f601`.
- A1-562 Creator→Flow source fix: `1fd19932a75be92a308365763a334d01d8888b8d`.
- Main HEAD at the end of the build/configuration phase (before later documentation-only commits): `288e7f741e0233ff216cd8c7a8756f3931a51c08`. The later documentation commits did not change the APK's product source. Always fetch the actual current `main` HEAD before any new work.
- Owner-private build run: [51949667138](https://github.com/manufact-test/nomusic/actions/runs/51949667138) — **SUCCESS**, both validation and `build-and-deliver`.
- Owner update-check / 100.38 prebuild run: [51949962113](https://github.com/manufact-test/nomusic/actions/runs/51949962113) — **SUCCESS**.
- Actions artifact: `celikom-a1-497-24025666-update-center-owner-test-private.zip`, ID `17912294881`, 52,733,011 bytes, SHA-256 `906e9dc0a534c104bd2958093c4c7440cd31fff834cf39b69151086b05f50c2c`.
- Build mode: `PACKAGE_ONLY_NO_EMULATOR_RUNTIME_TEST`. Redroid guest runtime was not tested due the recorded APEX infrastructure failure.

## Installation and required runtime check

1. Install 100.38 **over the existing 100.37 installation** using the normal Android package installer.
2. Do not uninstall CELIKOM and do not clear application data.
3. Open «Моя волна» and let the first random song play for about 60 seconds.
4. Switch 10–15 tracks.
5. Send the resulting CELIKOM diagnostic TXT for review.

**Current handoff state:** the APK has been delivered, but the owner has not yet supplied the diagnostic confirming which version is running. The next chat must wait for the TXT and verify `WINDOW_BUILD_VERSION=V24025666` before analysis. No source changes, new APK build, Stable/OTA/Floki/publication until the diagnostic is reviewed and the owner gives a separate decision.

No ADB, GitHub actions or technical setup is required from the owner.

## What this build contains

- A1-562 now separates exact Creator-birth identity from delayed same-Track Flow confirmation.
- It waits only when the Creator birth is otherwise exact, scope-at-birth is 12, and the same Track's later original Flow emission has not yet been observed.
- Only `PENDING_SOURCE_CREATOR_FLOW_NOT_YET_EMITTED` is transient. Identity/owner/DataSource conflicts remain fail-closed.
- The pending cap (16 weak-reference records), one-second wake-up and 90-second TTL are unchanged.
- Build-time Android compile, JVM regressions, prebuild gates, current-song/status checks, A1-405 static gates, audio-core integrity, helper/DEX provenance, APK signature/package/version and artifact-delivery checks passed.

## Next-chat operating instructions

- Read [the current A1-562 diagnostic-wait and APK rules](CELIKOM-A1-562-10038-NEXT-CHAT-DIAGNOSTIC-WAIT-AND-APK-RULES-20261226.md) before acting.
- Wait for the owner’s diagnostic TXT. Do not start a new source fix, version bump or APK build before the diagnostic has been reviewed and the owner has separately decided what to do next.
- Check the exact running build first: `WINDOW_BUILD_VERSION=V24025666`. If absent or different, stop and report that the diagnostic does not establish a 100.38 runtime result.
- For any future APK, use only the documented main-only private owner workflow, keep `UPDATE_EXISTING`, persistent owner signer and all prebuild gates. The user receives the actual APK directly in chat, never an Actions ZIP or a request to operate GitHub/ADB.

## Release boundary and protected scope

- **No public Stable, OTA, Floki, approval, promotion or publication was run.**
- Public Stable 100.31 / 24025659 remains unchanged.
- Runtime acceptance is still pending. Do not claim ID-B is fixed until the new HONOR 50 diagnostic proves the first-song late same-Track Flow and signed ID-B join.
- Do not touch ID-A, GOLDEN 24025620, ExoPlayer/Media3, decoder/PCM/Cipher, playback/queue, production FileInfo/API, UI/status/admin, Windows, browser extension, OTA or Floki.
