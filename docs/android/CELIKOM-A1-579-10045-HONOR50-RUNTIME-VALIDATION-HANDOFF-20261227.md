# CELIKOM A1-579 — 100.45 / 24025673 — HONOR 50 runtime handoff

**Status:** private APK built and verified; waiting for owner runtime test.  
**Repository:** `manufact-test/nomusic`, branch `main`.  
**Build run:** [52168807598 — SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/52168807598).  
**Artifact ID:** `17999692049`.

## 1. Source and build

- A1-579 source fix commit: `788419ebc6dbbd3a82194e0dbfafd95a33a1274b`.
- Version-gate/config commit: `a7b1d3dc865c19408da38adc1bc0322a9faa30b7`.
- Final build/source HEAD: `6cc44963adb8da95af317ae3cac6a7e8baaca8ed`.
- A1-562 source-only run [52168108195 — SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/52168108195).
- A1-563 source-only run [52168108201 — SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/52168108201).
- Owner workflow validation and `build-and-deliver` both SUCCESS.
- Android module compile, current-song/status/identity regressions, isolated Java/Python/static gates, Upload source contract, GOLDEN integrity, signed helper+DEX/source provenance, package and signature checks all PASS.
- First-install authorization step was SKIPPED.

## 2. APK facts

- File: `CELIKOM-A1-497-24025673-UPDATE-CENTER-OWNER-CANDIDATE.apk`.
- Internal CELIKOM version: **100.45**.
- Android versionCode: **24025673**.
- Package: `pro.celikom.yandex.nativeclonelab`.
- Upstream versionName: `2025.10.4 #120.1gpr`.
- Size: **72,638,502 bytes**.
- APK SHA-256: `5a01b3f80e97441cc4a1d26329ed84c5e676cfa7f3b84bbeae612ed6693368e8`.
- Install mode: `UPDATE_EXISTING` over **100.44**.
- `first_install_authorized=false`; `product_release=false`.
- Owner signer SHA-256: `048d76e1c4447fa4f3ac976c45d5a0f8427c087fa665c4fca88ce5caa068f9bf`; verified and exactly matches the signer from 100.44.
- Artifact ZIP SHA-256: `c415f5e371c74a606caf3907601603615f38a0983ff9367ce81920e631264c54`.
- `native_runtime_tested=false`; `audio_tested=false`.
- Public Stable remains **100.31 / 24025659**. No Stable, OTA, Floki, website or public catalogue publication occurred.

## 3. A1-579 scope

Opening Suggest refreshes the existing server contribution state using the exact current ID-B. A server `pending` or `reviewed` request is shown without a local receipt. Unknown/error remains fail-closed. A late response for song A must not affect song B. Discovering a request on form open must not issue Suggest POST.

For a confirmed `status=none`, `request_status=none`, `can_suggest=true`, the ordinary send button remains available under the existing ID-A/ID-B checks. The Upload implementation is unchanged.

## 4. Owner test on HONOR 50

Install the APK from the chat **over the existing 100.44**. Do not uninstall CELIKOM and do not clear application data. Do not use fresh-install instructions.

1. Choose an ordinary song after switching tracks, when its exact ID-B is already available.
2. Select a song that is already in the admin review queue but has never been suggested from this HONOR 50. Open Suggest and wait. Expected: **«Предложение уже на проверке»**, no submit button, and zero Suggest POSTs.
3. For a song with `request_status=reviewed`, expected: **«Предложение рассмотрено»**, no repeat submission.
4. For a song with confirmed `none/none` and `can_suggest=true`, verify the normal submit button is available. **Do not press it in this task**; the own-send/album-transition behavior is a separate task.
5. Switch from song A to B while the status read is in flight. A late response for A must not alter B.
6. Check that Upload remains available and unchanged.

After testing, send the complete HONOR 50 diagnostic TXT. Do not claim runtime PASS from CI alone.

## 5. Explicit task order and boundaries

- Next separate task: the mark disappearing after the owner's own submission and transition to an album.
- Last task: the first song at app startup that can remain on «Проверяем…».
- Do not combine either with A1-579.
- Do not change ID-A gates, ID-B resolver/proof criteria, GOLDEN audio core, backend/API/database/admin, Upload implementation, Windows, Chrome Extension, website/Floki, OTA/Update Center, signer/secrets or fresh-install behavior.
- Do not build another APK or publish Stable/OTA/Floki/public releases without separate owner authorization.
