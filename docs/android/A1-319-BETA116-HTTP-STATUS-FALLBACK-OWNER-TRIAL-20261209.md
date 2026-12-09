> **SUPERSEDED (2026-12-09):** BETA116 is historical. The owner has tested BETA117 and supplied the diagnostic; the current failure boundary and next task are recorded in [A1-320](A1-320-BETA117-HONOR50-DIAGNOSTIC-FILEINFO-GRANT-CACHE-20261209.md) and [NEXT-CHAT.md](NEXT-CHAT.md). Do not follow the BETA116 owner-test instructions below.

# A1-319 — BETA116 HTTP-status fallback and HONOR 50 owner trial

Date: 2026-12-09  
Repository: `manufact-test/nomusic`  
Branch: `experiment/android-a1-metrica-init-state-observer-arm13-20261112`  
Source commit: `c82148b0535837c0aef452717698fa52d1486f6d`

## 1. BETA115 diagnostic — exact failing boundary

The owner supplied the BETA115 TXT directly in chat; the diagnostic itself was not uploaded to GitHub.

The FileInfo Response constructor hook was firing. The diagnostic showed:

- `BODY_CLASS_QU8` / `BODY_OTHER` for one constructor response.
- `BODY_CLASS_MUSICBACKENDRESPONSE` / `FILEINFO_SHAPE` for the response containing the FileInfo-shaped object.
- `REQUEST_TRACKID_MATCH`: the response TrackId matched a recent real FileInfo request.
- `HTTP_STATUS=HTTP_UNKNOWN`.
- `RESPONSE_NOT_ELIGIBLE`.

Therefore the request/response correlation and structural FileInfo discovery were already present. The response was rejected at the successful-HTTP-status gate before DTO replacement.

## 2. Competitor comparison and smallest correction

F_ckCensor's response hook uses the raw Retrofit constructor argument through `String.valueOf(p.args[0])` and reads the parsed body from `p.args[1]`. It relies on the stable OkHttp Response string representation for the request URL and TrackId.

CELIKOM previously attempted only reflective `code()` access in `originalResponseHttpCode`; if reflection failed, it returned `-1` and reported `HTTP_UNKNOWN`. It did not use the raw response string as a fallback.

BETA116 now:

1. Tries the original `code()` method first, with accessible reflection.
2. If that is unavailable, parses the three-digit `code=NNN` field from the raw OkHttp Response string.
3. Keeps the existing 2xx eligibility check, real request TrackId correlation, signed CELIKOM grant requirement, DTO patcher and marker-key-only Cipher behavior unchanged.

Changed files:

- `FckResponseConstructorContract.java` — added `originalHttpCode(Object)`.
- `ExitCallsiteWitness.java` — delegates `originalResponseHttpCode` to that helper.
- `FckResponseConstructorContractTest.java` — covers 200, 206, 403, missing status and null response.
- BETA116 owner APK output name, README, workflow and delivery-contract test were aligned to BETA116.

## 3. Verification

Local Java 17 contract check:

- `FCK_RESPONSE_HTTP_STATUS_FALLBACK_PASS`.

GitHub Actions [run 48319714271 — SUCCESS](https://github.com/manufact-test/nomusic/actions/runs/48319714271), source commit `c82148b0535837c0aef452717698fa52d1486f6d`:

- JVM issuer/proxy and Retrofit response-boundary contracts — SUCCESS.
- Owner diagnostic/export and BETA116 delivery contract — SUCCESS.
- Native ARM13 publisher-first 75-second test — SUCCESS.
- Existing persistent owner signer and single-APK update-existing delivery gate — SUCCESS.

These checks do **not** prove audible replacement. The workflow did not test the owner's account or phone; acoustic result remains unconfirmed until the HONOR 50 playback test.

## 4. Verified BETA116 APK and draft delivery

- APK: `CELIKOM-A1-BETA116-FCK-FILEINFO-CIPHER-HONOR50-20261209.apk`
- Size: `71,843,820` bytes.
- SHA-256: `d0f3b7c49564a408a1f4aae5c0be26fc160aeb5557aab94a8005ded12c3e297c`
- [Download BETA116 APK](https://github.com/manufact-test/nomusic/releases/download/untagged-131eaa6d2ddfaf8d8af6/CELIKOM-A1-BETA116-FCK-FILEINFO-CIPHER-HONOR50-20261209.apk)
- [Unpublished GitHub Draft Release](https://github.com/manufact-test/nomusic/releases/tag/untagged-131eaa6d2ddfaf8d8af6)
- Draft Release ID: `475303727`.
- Tag: `celikom-a1-owner-48319714271-1`.
- `draft=true`, target `main`; it was not published.
- The release contains APK, README-RU.txt, BUILD-PROVENANCE.json and SHA256SUMS.txt. GitHub reports the APK asset digest as `sha256:d0f3b7c49564a408a1f4aae5c0be26fc160aeb5557aab94a8005ded12c3e297c`.

## 5. Next owner action

Use the single existing CELIKOM / Yandex Music installation on HONOR 50 (Android 13). Install BETA116 as an in-place update only.

- Do not uninstall, clear app data, sign out, re-authorize or install a second Yandex Music copy.
- Play `Как в 2010-м` (Восточный округ — Тотемы и Ямыч) from the beginning and listen for 20–30 seconds.
- Report whether the original track or CELIKOM alternate audio is heard.
- If the alternate audio is not heard, export one TXT from that same installation and send it directly in chat. Do not upload the owner's TXT to GitHub.

Do not claim audio success from hook registration, DTO mutation, CI or APK delivery. The success criterion remains audible alternate audio on the owner's phone.
