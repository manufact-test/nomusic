# CELIKOM Android — A1-562 / 100.37 private APK issued; HONOR 50 runtime pending

**State:** implementation, source checks, Android build and private APK delivery are complete. Runtime acceptance is deliberately pending until the user tests the APK on HONOR 50 and sends a new diagnostic.

## Source and release identity

- Repository: `manufact-test/nomusic`
- Branch: `main`
- Final build commit: `482279db66740b63b6f79c2436c230be101b8754`
- CELIKOM candidate: **100.37**
- Android versionCode: **24025665**
- Public Stable remains **100.31 / 24025659**. No public Stable, OTA, Floki, approval, promotion or release was performed.

## What was fixed

100.36 showed that the first positive Source/DataSource read for «Минутная слабость» was correct, but the original signed Track ID was not yet available. The pending retry depended on a later exact renderer callback; without that callback the record expired. The next song's ID 75371594 belongs to «Плачь и смотри» and was not reused.

The 100.35 diagnostic/transfer confirms a later signed Track read approximately 10.606 seconds after the first positive read with the same Source/Wrapper/Track/Album/DataSource/owner-holder/setter-epoch tuple. The retained record does not preserve a reliable callback name, so none is invented.

Implemented in ID-B only:

- A bounded one-second read-only wake-up rechecks the original signed Track object for up to 90 seconds without waiting for another renderer callback.
- Pending is capped at 16 weak-reference records with a 90-second TTL.
- Before and after reading, the implementation revalidates Source, Wrapper, Track, Album, the actual DataSource object, owner holder and setter epoch.
- A1-512 join now stores the actual DataSource object and compares it again when the join is consumed. A different DataSource cannot consume the late proof.
- Reason-coded diagnostics identify pending expiry, eviction, weak-reference loss and identity/owner/DataSource refusal.
- MediaSession snapshots, MediaItem, production FileInfo responses and neighboring-song IDs are not late-proof authorities.

## Protected scope

Only the ID-B witness/read-only path and its associated source/JVM checks were changed. ID-A, GOLDEN 24025620, ExoPlayer/Media3, decoder/PCM/Cipher, original playback and queue, Stop/Start, «Моя волна», production FileInfo/APIs, UI/server logic, OTA, Windows, extension, website/Floki and A1-514 first-install infrastructure were not changed.

## Checks

| Check | Result |
|---|---|
| Owner update/source check — run `51941991001` | SUCCESS |
| A1-511 Android compile/JVM/protected-scope — run `51941513164` | SUCCESS |
| Owner-private build — run `51941991015` | SUCCESS |
| A1-495 protected baseline normalization | SUCCESS |
| A1-513 witness compile and JVM regressions | SUCCESS |
| A1-530 comprehensive ID-B forensic ledger JVM tests | SUCCESS |
| A1-480 GOLDEN audio-core integrity | SUCCESS |
| Android module Gradle build | SUCCESS |
| A1-477 signed helper/DEX/source provenance | SUCCESS |
| APK package/signature/version/SHA verification and artifact upload | SUCCESS |

The final commit used the existing `[build-only-a1-497]` marker. The first-install authorization step was skipped.

## Private APK

- Workflow: `.github/workflows/android-a1-497-owner-private.yml`
- Run ID: `51941991015`
- Artifact ID: `17909622501`
- Artifact name: `celikom-a1-497-24025665-update-center-owner-test-private`
- Artifact ZIP SHA-256: `7bee4c656a3430511b77b683535a66761a0577ed09c34a41aa22cdfef349511d`
- APK filename: `CELIKOM-A1-497-24025665-UPDATE-CENTER-OWNER-CANDIDATE.apk`
- Package: `pro.celikom.yandex.nativeclonelab`
- versionCode: `24025665`
- upstream Yandex versionName: `2025.10.4 #120.1gpr`
- Size: `72,609,830` bytes
- APK SHA-256: `c83250e2774e8fd4498eff40a5e1fffe7371f4b04ba5291a7e1437bab405036e`
- Owner signer SHA-256: `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`
- Signature: APK Signature Scheme v3 verified; exactly one signer.
- Provenance: `install_mode=UPDATE_EXISTING`, `first_install_authorized=false`, `product_release=false`, `distribution_only=true`, `owner_signer_verified=true`.
- All entries in `SHA256SUMS.txt` matched the extracted artifact locally.

The Android `versionName` remains the upstream Yandex label; CELIKOM 100.37 is mapped to Android versionCode 24025665.

## Runtime test still required

The build is package-only. `BUILD-PROVENANCE.json` correctly records `native_runtime_tested=false` and `audio_tested=false`; Redroid guest runtime was not tested because of an APEX infrastructure failure.

User action:

1. Download the APK from the direct file link in the chat.
2. Install it **over 100.36**. Do not uninstall the app and do not clear data.
3. Start «Мою волну» and let the first random song play for approximately 60 seconds.
4. Switch 10–15 songs.
5. Send the resulting diagnostic.

Do not declare ID-B runtime acceptance until that diagnostic is reviewed. Do not ask the user to run ADB or perform GitHub/CI actions. No Stable/OTA/Floki/approval/promotion/public release.
