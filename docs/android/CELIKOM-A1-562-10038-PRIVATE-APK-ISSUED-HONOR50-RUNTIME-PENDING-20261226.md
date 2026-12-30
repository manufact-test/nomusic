# CELIKOM Android — A1-562 / 100.38 private APK issued; HONOR 50 first-song ID-B PASS

**Status:** the narrow Creator→Flow ID-B correction is built into a private owner-signed APK and delivered to the owner. The new HONOR 50 diagnostic confirms CELIKOM 100.38 and **A1-562 first-song ID-B runtime PASS**. This is not a public release. Public Stable remains 100.31 / versionCode 24025659. The separate Source→Decoder→Audio Output forensic link remains UNPROVEN because the existing forensic journal does not observe that chain; this is not evidence that playback or ID-B failed.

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

## HONOR 50 runtime result — 26.12.2026

Diagnostic: `CELIKOM-A1-Diagnostics-1798290127456.txt`.

- `WINDOW_BUILD_VERSION=V24025666` confirms the installed runtime is CELIKOM 100.38.
- First random song: «Девочка» — Kerry Force.
- The first positive read preceded Creator Flow. A1-562 retained the pending same-Track proof and accepted the later original Flow confirmation about three seconds later.
- Exact public ID-B `56016655` was tied to the same Source and DataSource; the first A1-512 same-read ID-B join was confirmed.
- A1-513 exact chains: 19/19. A1-512 joins/binds: 25/25. Join refusals, ID mismatches and issuer conflicts: 0.
- 118 additional callbacks without MediaItem are repeated/unavailable callbacks, not 118 unique failed songs or Periods.
- **A1-562 first-song ID-B: PASS for this diagnostic sample.** This closes the 100.38 first-song acceptance check; do not ask for the same diagnostic again.

### Separate decoder forensic gap

The file still reports decoder/source linkage as UNPROVEN. This is a known instrumentation gap, not a negative runtime finding: `NativeA1481ForensicJournal` writes startup/mode/UI snapshots and hardcodes its UNPROVEN verdicts; it does not observe the current Source inside decoder or AudioTrack callbacks. Existing `NativeRendererStreamEvidence` does not prove exact current Source → decoder → output identity. Keep this as the separate optional forensic task in the new handoff.

## What this build contains

- A1-562 now separates exact Creator-birth identity from delayed same-Track Flow confirmation.
- It waits only when the Creator birth is otherwise exact, scope-at-birth is 12, and the same Track's later original Flow emission has not yet been observed.
- Only `PENDING_SOURCE_CREATOR_FLOW_NOT_YET_EMITTED` is transient. Identity/owner/DataSource conflicts remain fail-closed.
- The pending cap (16 weak-reference records), one-second wake-up and 90-second TTL are unchanged.
- Build-time Android compile, JVM regressions, prebuild gates, current-song/status checks, A1-405 static gates, audio-core integrity, helper/DEX provenance, APK signature/package/version and artifact-delivery checks passed.

## Next-chat operating instructions

- The old diagnostic-wait handoff is superseded. Read [the post-100.38 decoder forensic and ID-B contribution UI handoff](CELIKOM-A1-562-10038-POST-DIAGNOSTIC-IDB-UI-AND-DECODER-FORENSIC-HANDOFF-20261226.md).
- The next chat must finish only two tasks: bounded optional read-only decoder forensic research, and Android ID-B contribution status integration for the WebPanel and notification shade using the existing API v2 contract.
- Windows and extension already provide the v2 behavior and are the reference clients. Do not rewrite them without a proven defect.
- Keep ID-A/action gates and audio behavior unchanged. Do not touch admin/server/API. The admin Track ID/Yandex link correction is the separate third task and must wait for the owner's instruction.
- No APK, version bump, Stable/OTA/Floki/publication or owner-private build. Complete source-only work/tests and stop for owner review.

## Release boundary and protected scope

- **No public Stable, OTA, Floki, approval, promotion or publication was run.**
- Public Stable 100.31 / 24025659 remains unchanged.
- Runtime acceptance for A1-562 first-song ID-B is PASS on the diagnostic sample described above. The separate exact Source→Decoder→Audio Output forensic link remains UNPROVEN and is not a reason to reopen A1-562.
- Do not touch ID-A, GOLDEN 24025620, ExoPlayer/Media3, decoder/PCM/Cipher, playback/queue, production FileInfo/API, UI/status/admin, Windows, browser extension, OTA or Floki.
